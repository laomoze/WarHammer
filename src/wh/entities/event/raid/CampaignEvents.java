package wh.entities.event.raid;

import arc.Core;
import arc.math.Mathf;
import arc.math.Rand;
import arc.util.Strings;
import arc.util.Time;
import mindustry.content.Items;
import mindustry.gen.Groups;
import mindustry.type.ItemStack;
import wh.content.WHBlocks;
import wh.content.WHItems;
import wh.content.WHPlanets;
import wh.content.WHUnitTypes;
import wh.core.WHSettings;
import wh.entities.AirborneSpawner;
import wh.entities.Spawner;

import static mindustry.Vars.spawner;
import static mindustry.Vars.state;

final class CampaignEvents {
    private static final String nextEventTick = "wh-campaign-next-event-tick";
    private static final String lastEventWave = "wh-campaign-last-event-wave";
    private static final String bombardmentStarted = "wh-campaign-bombardment-started";
    private static final String rotationIndex = "wh-campaign-event-rotation";
    private static final float preparationTime = 3f * Time.toMinutes;
    private static final float eventInterval = 8f * Time.toMinutes;
    private static final int firstWave = 3, waveInterval = 6;
    private static final float reinforcementWarning = 25f;
    private static final float attackWarning = 20f;
    private static final float supplyWarning = 15f;
    private static final CampaignEvent[] rotation = CampaignEvent.values();
    private static final Rand random = new Rand();
    private static double nextCheck;

    private CampaignEvents() {
    }

    static void reset() {
        nextCheck = 0d;
    }

    static void update() {
        if (!allowed() || state.tick < nextCheck) return;
        nextCheck = state.tick + 10f * Time.toSeconds;

        var tags = state.rules.tags;
        if (!tags.containsKey(nextEventTick)) {
            tags.put(nextEventTick, Double.toString(state.tick + preparationTime));
            return;
        }
        double due = Strings.parseFloat(tags.get(nextEventTick), 0f);
        if (state.tick < due || RaidEvents.busy()) return;

        if (state.rules.waves) {
            int lastWave = Strings.parseInt(tags.get(lastEventWave, "0"), 0);
            if (state.wave < firstWave || (lastWave > 0 && state.wave - lastWave < waveInterval)) return;
            if (state.rules.winWave > 0 && state.wave >= state.rules.winWave) return;
            if (spawner != null && spawner.isSpawning()) return;
        }

        int next = Math.floorMod(Core.settings.getInt(rotationIndex, 0), rotation.length);
        for (int offset = 0; offset < rotation.length; offset++) {
            int index = (next + offset) % rotation.length;
            CampaignEvent event = rotation[index];
            // 给预警和进场留出时间。
            if (state.rules.waves && state.rules.waveTimer && state.wavetime < event.secondsBeforeWave * Time.toSeconds)
                return;
            if (!start(event)) continue;

            tags.put(nextEventTick, Double.toString(state.tick + eventInterval));
            if (state.rules.waves) tags.put(lastEventWave, Integer.toString(state.wave));
            // 下个区块接着轮换。
            Core.settings.put(rotationIndex, (index + 1) % rotation.length);
            return;
        }
    }

    private static boolean start(CampaignEvent event) {
        String key = "wh-campaign-" + event.name();
        return switch (event) {
            case supply -> startSupply(key);
            case reinforcements -> startReinforcements();
            case bombardment -> startBombardment(key);
            case airborne -> RaidEvents.requestAirborne(key, attackWarning, RaidConfig.campaignAirborneDuration,
                    RaidConfig.campaignAirborneBasePods, RaidConfig.campaignAirbornePodInterval,
                    RaidConfig.campaignAirborneLoadouts(), RaidConfig.campaignAirborneSpread);
            case airStrike -> startAirStrike(key);
        };
    }

    private static boolean startBombardment(String key) {
        boolean first = !state.rules.tags.containsKey(bombardmentStarted);
        var mortar = RaidConfig.bombardmentShell("lightMortar");
        var shell = mortar;
        int shots = 2;
        float damageScale = 1f;
        if (!first) {
            int threat = ThreatLevel.campaignStrikeLevel(state.rules.defaultTeam);
            var unlocked = RaidConfig.campaignBombardmentShells(threat);
            if (unlocked.size > 0) shell = unlocked.get(random.nextInt(unlocked.size));
            float progress = (threat - 1) / 9f;
            shots = Mathf.round(Mathf.lerp(3f, 5f, progress));
            damageScale = Mathf.lerp(1f, 1.3f, progress);
        }
        if (!requestBombardment(key, shell, shots, damageScale)) {
            // 大范围弹药找不到安全瞄点时，试试轻迫击炮。
            if (shell == mortar || !requestBombardment(key, mortar, shots, damageScale)) return false;
        }
        state.rules.tags.put(bombardmentStarted, "true");
        return true;
    }

    private static boolean requestBombardment(String key, RaidConfig.Shell shell, int shots, float damageScale) {
        if (shell == null) return false;
        return RaidEvents.requestBombardment(key, attackWarning, RaidConfig.campaignBombardmentDuration,
                shell.bullet.get().damage * damageScale, 1f, shots, RaidConfig.campaignBombardmentSpread, "", shell.name);
    }

    private static boolean startReinforcements() {
        var defender = state.rules.defaultTeam;
        var info = state.getSector().info;
        int budget = InvasionThreat.sample(defender).budget;
        var units = InvasionRoster.campaignUnits(budget, remainingCapacity(0), defender,
                item -> InvasionThreat.productionPerMinute(info, item), random);
        return WarpInvasion.requestCampaign(units, reinforcementWarning * Time.toSeconds, random);
    }

    private static boolean startAirStrike(String key) {
        int threat = ThreatLevel.campaignStrikeLevel(state.rules.defaultTeam);
        if (threat < 4) return false;
        var aircraft = threat >= 7 && random.nextInt(3) == 0 ? WHUnitTypes.airRaiderB :
                random.nextBoolean() ? WHUnitTypes.airRaiderS : WHUnitTypes.airRaiderM;
        int count = threat >= 7 && aircraft != WHUnitTypes.airRaiderB ? 2 : 1;
        return RaidEvents.requestAirStrike(key, attackWarning, RaidConfig.defaultAirStrikeDuration,
                aircraft, count, Mathf.lerp(0.45f, 0.75f, (threat - 4) / 6f), "");
    }

    private static boolean startSupply(String key) {
        var core = state.rules.defaultTeam.core();
        var box = WHBlocks.armoredContainer;
        var cargo = ItemStack.with(Items.silicon, 120, Items.graphite, 100, WHItems.uranium, 60);
        for (int attempt = 0; attempt < 60; attempt++) {
            int dx = random.nextInt(37) - 18, dy = random.nextInt(37) - 18;
            int distance = dx * dx + dy * dy;
            if (distance < 7 * 7 || distance > 18 * 18) continue;
            if (RaidEvents.requestLostSupply(key, supplyWarning, core.tileX() + dx, core.tileY() + dy, box, "", cargo))
                return true;
        }
        return false;
    }

    static int remainingCapacity(int ownReservedWarps) {
        var enemy = state.rules.waveTeam;
        if (!RaidEvents.isEnemyTeam(enemy)) return 0;
        int pending = 0;
        for (var entity : Groups.sync) {
            if (entity instanceof AirborneSpawner pod && pod.team == enemy) pending += pod.pendingUnits();
            else if (entity instanceof Spawner warp && warp.team == enemy) pending++;
        }
        return Math.max(0, RaidEvents.automaticUnitLimit - enemy.data().unitCount - pending + ownReservedWarps);
    }

    static boolean allowed() {
        return inUncapturedKarvex() && Core.settings.getBool(WHSettings.campaignEventsKey, true) && WHItems.uranium.unlockedHost();
    }

    private static boolean inUncapturedKarvex() {
        if (!RaidEvents.canRun() || !state.isCampaign() || state.rules.pvp ||
                !RaidEvents.isEnemyTeam(state.rules.waveTeam) || state.rules.defaultTeam.core() == null) return false;
        var sector = state.getSector();
        return sector != null && sector.planet == WHPlanets.karvex && !sector.isCaptured() && !sector.info.wasCaptured;
    }

    private enum CampaignEvent {
        supply(0), reinforcements(35), bombardment(40), airborne(40), airStrike(40);

        final int secondsBeforeWave;

        CampaignEvent(int secondsBeforeWave) {
            this.secondsBeforeWave = secondsBeforeWave;
        }
    }
}

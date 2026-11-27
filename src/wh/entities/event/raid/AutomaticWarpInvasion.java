package wh.entities.event.raid;

import arc.Core;
import arc.func.Floatf;
import arc.math.Rand;
import arc.util.Strings;
import arc.util.Time;
import mindustry.gen.Groups;
import mindustry.type.Item;
import wh.content.WHPlanets;
import wh.core.WHSettings;
import wh.entities.AirborneSpawner;
import wh.entities.Spawner;
import wh.entities.event.objective.WarpInvasionObjective;

import static mindustry.Vars.*;

final class AutomaticWarpInvasion {
    private static final String lastAutomaticWave = "wh-last-automatic-warp-wave";
    private static final int firstWave = 6, waveInterval = 5;
    private static final float automaticWarning = 25f * Time.toSeconds;
    private static double nextCheck;
    private static final Rand random = new Rand();

    static void reset() {
        nextCheck = 0d;
    }

    static void update() {
        if (!allowed() || state.tick < nextCheck) return;
        nextCheck = state.tick + 10f * Time.toSeconds;
        if (state.wave < firstWave || RaidEvents.busy() || WarpInvasionObjective.hasMapSchedule()) return;
        int lastWave = Strings.parseInt(state.rules.tags.get(lastAutomaticWave, "0"), 0);
        if (state.wave - lastWave < waveInterval || (state.rules.waveTimer && state.wavetime < automaticWarning + 8f * Time.toSeconds))
            return;

        var sector = state.getSector();
        if (sector.preset != null && sector.preset.captureWave > 0 && state.wave >= sector.preset.captureWave) return;
        var defender = state.rules.defaultTeam;
        if (defender.core() == null) return;

        Floatf<Item> production = item -> InvasionThreat.productionPerMinute(sector.info, item);
        var threat = InvasionThreat.sample(defender, production);
        var plan = InvasionRoster.plan(threat.budget, Math.min(12, remainingCapacity()), defender, production, random);
        if (plan.units.length == 0) return;
        boolean accepted = WarpInvasionObjective.request(plan.units, plan.arrivals, automaticWarning, true);
        if (!accepted) {
            for (int index = 0; index < plan.arrivals.length; index++) {
                if (plan.arrivals[index] == InvasionArrival.groundDrop)
                    plan.arrivals[index] = InvasionArrival.groundWarp;
            }
            accepted = WarpInvasionObjective.request(plan.units, plan.arrivals, automaticWarning, true);
        }
        if (accepted) {
            state.rules.tags.put(lastAutomaticWave, Integer.toString(state.wave));
        }
    }

    static int remainingCapacity() {
        return remainingCapacity(0);
    }

    static int remainingCapacity(int ownReservedWarps) {
        var enemy = state.rules.waveTeam;
        if (enemy == null) return 0;
        int pending = 0;
        for (var entity : Groups.all) {
            if (entity instanceof AirborneSpawner pod && pod.team == enemy) pending += pod.pendingUnits();
            else if (entity instanceof Spawner warp && warp.team == enemy) pending++;
        }
        return Math.max(0, 36 - enemy.data().unitCount - pending + ownReservedWarps);
    }

    static boolean allowed() {
        if (headless || !RaidEvents.canRun() || net.server() || !Core.settings.getBool(WHSettings.autoWarpInvasionKey, false) ||
                !state.isCampaign() || state.rules.pvp || !state.rules.waves) return false;
        var sector = state.getSector();
        return sector != null && sector.planet == WHPlanets.karvex && !sector.isCaptured() && !sector.info.wasCaptured;
    }
}

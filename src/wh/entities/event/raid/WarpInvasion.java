package wh.entities.event.raid;

import arc.math.Angles;
import arc.math.Mathf;
import arc.math.Rand;
import arc.struct.OrderedMap;
import arc.struct.Seq;
import arc.util.Time;
import mindustry.content.Blocks;
import mindustry.content.Fx;
import mindustry.content.StatusEffects;
import mindustry.entities.Units;
import mindustry.game.Team;
import mindustry.gen.Call;
import mindustry.gen.Groups;
import mindustry.gen.Unit;
import mindustry.type.UnitType;
import mindustry.world.Tile;
import wh.entities.AirborneSpawner;
import wh.entities.Spawner;
import wh.entities.event.raid.ui.RaidWarningHud;
import wh.util.WHUtils;
import wh.util.struct.SeqF;

import java.util.Arrays;

import static mindustry.Vars.*;

public final class WarpInvasion implements RaidEvent {
    private static final float warpShieldFraction = 0.30f, maxWarpShield = 6000f;

    UnitType unit;
    float warning = 20f * Time.toSeconds;

    private float remaining = -1f;
    private int landing = -1;
    private Team spawnTeam;
    private boolean automatic;
    private int[] landingTiles;
    private UnitType[] units;
    private InvasionArrival[] arrivals;
    // 用 ID 找回存档或同步的折跃实体。
    private int[] warpSpawnerIds;
    private transient boolean deploymentSucceeded;
    private transient boolean presented;
    private transient Spawner[] warpSpawners;

    public int landingCount() {
        if (landingTiles != null) return landingTiles.length;
        return landing < 0 ? 0 : 1;
    }

    public Tile landingTile(int index) {
        if (index < 0 || index >= landingCount()) return null;
        return world.tile(landingTiles == null ? landing : landingTiles[index]);
    }

    public InvasionArrival arrival(int index) {
        if (arrivals != null && index >= 0 && index < arrivals.length && arrivals[index] != null) {
            return arrivals[index];
        }
        return warpArrival(landingUnit(index));
    }

    public UnitType landingUnit(int index) {
        return units != null && index >= 0 && index < units.length ? units[index] : unit;
    }

    public boolean mixedArrival() {
        for (int index = 1; index < landingCount(); index++) {
            if (arrival(index) != arrival(0)) return true;
        }
        return false;
    }

    public boolean hasReinforcements() {
        return landingCount() > 0 && arrival(0) == InvasionArrival.reinforcement;
    }

    public float deploymentRotation(int index) {
        return deploymentRotation(landingTile(index));
    }

    private float deploymentRotation(Tile tile) {
        if (tile == null) return 0f;
        Tile entry = world.tile(landing);
        if (entry != null && entry != tile) {
            return Angles.angle(entry.worldx(), entry.worldy(), tile.worldx(), tile.worldy());
        }
        var core = state.rules.defaultTeam.core();
        return core == null ? 0f : Angles.angle(tile.worldx(), tile.worldy(), core.x, core.y);
    }

    public float warning() {
        return warning;
    }

    static boolean request(UnitType type, int count, float warningTicks, boolean automatic) {
        if (type == null || count <= 0 || count > RaidEvents.maxInvasionUnits) return false;
        UnitType[] units = new UnitType[count];
        InvasionArrival[] arrivals = new InvasionArrival[units.length];
        Arrays.fill(units, type);
        Arrays.fill(arrivals, warpArrival(type));
        return request(units, arrivals, warningTicks, automatic);
    }

    static boolean request(UnitType[] units, InvasionArrival[] arrivals, float warningTicks, boolean automatic) {
        if (!RaidEvents.canRun() || spawner == null) return false;
        if (units == null || arrivals == null || units.length == 0 || units.length > RaidEvents.maxInvasionUnits ||
                units.length != arrivals.length || !Float.isFinite(warningTicks)) return false;
        if (RaidEvents.busy() || (automatic && !RaidEvents.automaticWarpAllowed())) return false;

        Team enemy = state.rules.waveTeam;
        for (int index = 0; index < units.length; index++) {
            InvasionArrival mode = arrivals[index];
            if (!validDeployment(enemy, units[index]) || mode == null ||
                    mode == InvasionArrival.reinforcement || !mode.supports(units[index])) {
                return false;
            }
        }

        InvasionPlacement placement = new InvasionPlacement();
        for (int pass = 0; pass < 2; pass++) {
            boolean useFallback = pass == 1;
            for (Tile entry : spawner.getSpawns()) {
                if (entry == null || entry.overlay() != Blocks.spawn) continue;
                int[] tiles = planLandings(units, arrivals, entry, useFallback, placement);
                if (tiles == null) continue;
                begin(units, arrivals, warningTicks, automatic, entry, tiles);
                return true;
            }
        }
        return false;
    }

    static boolean requestCampaign(UnitType[] units, float warningTicks, Rand random) {
        if (!RaidEvents.canRun() || RaidEvents.busy() || !RaidEvents.automaticWarpAllowed()) return false;
        if (units == null || units.length == 0 || units.length > RaidEvents.maxInvasionUnits ||
                !Float.isFinite(warningTicks) || random == null) return false;
        for (UnitType type : units) {
            if (!validDeployment(state.rules.waveTeam, type)) return false;
        }
        Seq<Tile> entries = campaignEntries(state.rules.waveTeam);
        if (entries.isEmpty()) return false;

        InvasionPlacement placement = new InvasionPlacement();
        int firstEntry = random.nextInt(entries.size);
        int minimumCount = Math.min(2, units.length);
        // 所有入口都放不下，再缩编。
        for (int count = units.length; count >= minimumCount; count--) {
            InvasionArrival[] arrivals = campaignArrivals(units, count);
            for (int index = 0; index < entries.size; index++) {
                Tile entry = entries.get((firstEntry + index) % entries.size);
                int[] tiles = planCampaignLandings(units, arrivals, entry, placement, random);
                if (tiles == null) continue;
                begin(Arrays.copyOf(units, count), arrivals, warningTicks, true, entry, tiles);
                return true;
            }
        }
        return false;
    }

    private static Seq<Tile> campaignEntries(Team enemy) {
        SeqF<Tile> entries = new SeqF<>();
        for (var core : enemy.cores()) {
            if (core.isValid()) entries.add(core.tile);
        }
        if (spawner == null) return entries;
        for (Tile tile : spawner.getSpawns()) {
            if (tile.overlay() == Blocks.spawn) entries.addUnique(tile);
        }
        return entries;
    }

    private static InvasionArrival[] campaignArrivals(UnitType[] units, int count) {
        int percent = Mathf.clamp(RaidConfig.conventionalEntryPercent, 0, 100);
        int conventionalCount = Math.round(count * (percent / 100f));
        InvasionArrival[] arrivals = new InvasionArrival[count];
        Arrays.fill(arrivals, 0, conventionalCount, InvasionArrival.reinforcement);
        for (int index = conventionalCount; index < count; index++) {
            arrivals[index] = warpArrival(units[index]);
        }
        return arrivals;
    }

    private static InvasionArrival warpArrival(UnitType type) {
        return type != null && type.flying ? InvasionArrival.airWarp : InvasionArrival.groundWarp;
    }

    private static int[] planCampaignLandings(UnitType[] units, InvasionArrival[] arrivals, Tile entry,
                                              InvasionPlacement placement, Rand random) {
        placement.clearReservations();
        int[] tiles = new int[arrivals.length];
        for (int index = 0; index < tiles.length; index++) {
            UnitType type = units[index];
            InvasionArrival arrival = arrivals[index];
            Tile tile = arrival == InvasionArrival.reinforcement ? placement.findReinforcement(type, entry) :
                    placement.findRandomWarp(type, arrival, entry, random);
            if (tile == null) return null;
            tiles[index] = tile.pos();
        }
        return tiles;
    }

    private static void begin(UnitType[] units, InvasionArrival[] arrivals, float warningTicks, boolean automatic,
                              Tile entry, int[] tiles) {
        WarpInvasion invasion = new WarpInvasion();
        invasion.unit = units[0];
        invasion.units = units.clone();
        invasion.arrivals = arrivals.clone();
        invasion.automatic = automatic;
        invasion.warning = warningTicks;
        invasion.landing = entry.pos();
        invasion.landingTiles = tiles;
        invasion.start(state.rules.waveTeam);
        RaidEvents.beginInvasion(invasion);
    }

    private static int[] planLandings(UnitType[] units, InvasionArrival[] arrivals, Tile entry,
                                      boolean useFallback, InvasionPlacement placement) {
        placement.clearReservations();
        int[] tiles = new int[units.length];
        Arrays.fill(tiles, -1);
        for (int index = 0; index < units.length; index++) {
            InvasionArrival mode = arrivals[index];
            if (mode == InvasionArrival.groundDrop) {
                int sharedLanding = findPodWithRoom(units, arrivals, tiles, index, placement);
                if (sharedLanding != -1) {
                    tiles[index] = sharedLanding;
                    continue;
                }
            }
            boolean perimeter = switch (mode) {
                case groundWarp, reinforcement -> useFallback;
                case airWarp -> !useFallback;
                case groundDrop -> true;
            };
            Tile tile = placement.find(units[index], mode, entry, perimeter);
            if (tile == null) return null;
            tiles[index] = tile.pos();
        }
        return tiles;
    }

    private static int findPodWithRoom(UnitType[] units, InvasionArrival[] arrivals, int[] tiles, int unitIndex,
                                       InvasionPlacement placement) {
        var groundDrop = InvasionArrival.groundDrop;
        UnitType type = units[unitIndex];
        float requiredSize = InvasionPlacement.size(type, groundDrop);
        for (int previous = 0; previous < unitIndex; previous++) {
            if (arrivals[previous] != groundDrop || InvasionPlacement.size(units[previous], groundDrop) < requiredSize) {
                continue;
            }
            int podLanding = tiles[previous];
            int cargoCount = 0;
            for (int index = 0; index < unitIndex; index++) {
                if (tiles[index] == podLanding && arrivals[index] == groundDrop) cargoCount++;
            }
            if (cargoCount < RaidConfig.airbornePodCapacity && placement.valid(type, world.tile(podLanding), groundDrop)) {
                return podLanding;
            }
        }
        return -1;
    }

    public boolean warningActive() {
        return remaining >= 0f;
    }

    public float remaining() {
        return remaining;
    }

    public Team spawnTeam() {
        return spawnTeam;
    }

    /**
     * 主机完成部署或取消后返回 true。
     */
    @Override
    public boolean update() {
        if (!headless && !presented) {
            presented = true;
            RaidWarningHud.invasion(this);
        }
        boolean client = net.client();
        boolean allowed = client || !automatic || RaidEvents.automaticWarpAllowed();
        boolean prepared = allowed && prepareWarpSpawners();
        remaining = Math.max(0f, remaining - Time.delta);
        if (client || (prepared && remaining > 0f)) return false;

        deploymentSucceeded = prepared && deploy();
        finish(deploymentSucceeded);
        return true;
    }

    @Override
    public void cancel() {
        finish(false);
    }

    void finish(boolean succeeded) {
        if (succeeded && net.client()) {
            showSyncedWarpArrivals();
        } else if (succeeded) {
            releaseWarpSpawners();
        } else {
            cancelWarpSpawners();
        }
        remaining = -1f;
    }

    private void showSyncedWarpArrivals() {
        // 结束包可能比实体快照先到。
        for (int index = 0; index < landingCount(); index++) {
            if (!arrival(index).isWarp()) continue;
            Tile tile = landingTile(index);
            UnitType type = landingUnit(index);
            if (tile == null || type == null || spawnTeam == null) continue;
            Spawner.arrivalEffect(type, spawnTeam, tile.worldx(), tile.worldy(), deploymentRotation(index));
            if (warpSpawnerIds == null || index >= warpSpawnerIds.length || warpSpawnerIds[index] < 0) continue;
            int id = warpSpawnerIds[index];
            if (Groups.sync.getByID(id) instanceof Spawner warp) {
                warp.fadeTrails();
                warp.remove();
            } else {
                netClient.addRemovedEntity(id);
            }
        }
        warpSpawners = null;
        warpSpawnerIds = null;
    }

    boolean succeeded() {
        return deploymentSucceeded;
    }

    private boolean deploy() {
        Tile entry = world.tile(landing);
        if (entry == null || landingTiles == null || spawnTeam == null) return false;
        boolean campaignReinforcements = automatic;
        if (!isDeploymentEntry(entry, campaignReinforcements)) return false;
        int count = landingTiles.length;
        if ((units != null && units.length != count) || (arrivals != null && arrivals.length != count)) return false;

        // 整批验证通过后再生成。
        InvasionPlacement placement = new InvasionPlacement();
        OrderedMap<Tile, Seq<UnitType>> cargoByLanding = new OrderedMap<>();
        int reservedWarpCount = 0;
        for (int index = 0; index < count; index++) {
            UnitType type = landingUnit(index);
            InvasionArrival mode = arrivals == null ? arrival(index) : arrivals[index];
            Tile tile = landingTile(index);
            if (tile == null || !validDeployment(spawnTeam, type) || !placement.valid(type, tile, mode)) return false;
            if (campaignReinforcements && !world.isInMapArea(tile.x, tile.y)) return false;
            if (!Units.canCreate(spawnTeam, type)) return false;

            if (mode == InvasionArrival.groundDrop) {
                Seq<UnitType> cargo = cargoByLanding.get(tile, SeqF::new);
                if (cargo.size >= RaidConfig.airbornePodCapacity) return false;
                cargo.add(type);
            } else if (mode.isWarp()) {
                reservedWarpCount++;
            }
        }
        if (automatic && count > RaidEvents.automaticInvasionCapacity(reservedWarpCount)) return false;

        spawnReinforcements();
        for (var drop : cargoByLanding) {
            Tile tile = drop.key;
            AirborneSpawner pod = new AirborneSpawner();
            pod.init(spawnTeam, tile, deploymentRotation(tile), 90f, drop.value.toArray(UnitType.class));
            pod.dropImpactDamage = 0f;
            pod.add();
        }
        return true;
    }

    private boolean isDeploymentEntry(Tile entry, boolean campaignReinforcements) {
        if (entry.overlay() == Blocks.spawn) return true;
        return campaignReinforcements && spawnTeam.cores().contains(core -> core.tile == entry && core.isValid());
    }

    private void spawnReinforcements() {
        for (int index = 0; index < landingCount(); index++) {
            if (arrival(index) != InvasionArrival.reinforcement) continue;
            Tile tile = landingTile(index);
            UnitType type = landingUnit(index);
            if (tile == null || type == null) continue;
            Unit reinforcement = type.create(spawnTeam);
            reinforcement.set(tile.worldx(), tile.worldy());
            var core = state.rules.defaultTeam.core();
            WHUtils.setSpawnRotation(reinforcement, core == null ? 0f : tile.angleTo(core));
            reinforcement.add();
            Units.notifyUnitSpawn(reinforcement);
            Call.effect(Fx.unitSpawn, reinforcement.x, reinforcement.y, reinforcement.rotation, spawnTeam.color);
        }
    }

    private boolean prepareWarpSpawners() {
        boolean client = net.client();
        if (warpSpawnerIds == null) {
            if (client) return false;
            warpSpawnerIds = new int[landingCount()];
            Arrays.fill(warpSpawnerIds, -1);
        }
        if (warpSpawners == null || warpSpawners.length != warpSpawnerIds.length) {
            warpSpawners = new Spawner[warpSpawnerIds.length];
        }
        for (int index = 0; index < landingCount(); index++) {
            if (!arrival(index).isWarp()) continue;
            if (index >= warpSpawnerIds.length) return false;
            UnitType type = landingUnit(index);
            Tile tile = landingTile(index);
            if (type == null || tile == null) return false;
            Spawner entity = findOrCreateWarpSpawner(index, type, tile, client);
            if (entity == null) {
                if (client) continue;
                return false;
            }
            if (!entity.isAdded() || entity.type != type || entity.team != spawnTeam) return false;
            if (warpSpawners[index] != entity) {
                // 新建或从存档、联机快照找回时接一次生成回调。
                entity.onSpawned(this::applyWarpShield);
                entity.spawnLocked = true;
                warpSpawners[index] = entity;
            }
        }
        return true;
    }

    private Spawner findOrCreateWarpSpawner(int index, UnitType type, Tile tile, boolean client) {
        Spawner cached = warpSpawners[index];
        if (cached != null) return cached;

        int savedId = warpSpawnerIds[index];
        if (savedId >= 0) {
            var synced = Groups.sync.getByID(savedId);
            return synced instanceof Spawner found ? found : null;
        }
        if (client) return null;

        Spawner warp = new Spawner().init(type, spawnTeam, tile, deploymentRotation(index), Math.max(1f, warning), false);
        warp.time(Math.max(0f, warp.lifetime - remaining));
        warp.spawnLocked = true;
        warp.add();
        warpSpawnerIds[index] = warp.id();
        return warp;
    }

    private void applyWarpShield(Unit unit) {
        int waveIndex = Math.max(0, state.wave - 1);
        float matchingShield = -1f;
        double totalShield = 0d, totalUnits = 0d;
        for (var group : state.rules.spawns) {
            Team waveTeam = group.team == null ? state.rules.waveTeam : group.team;
            if (group.type == null || group.type.flying != unit.type.flying || group.effect == StatusEffects.boss ||
                    waveTeam != unit.team || !group.canSpawn(landing)) {
                continue;
            }
            int count = group.getSpawned(waveIndex);
            float shield = group.getShield(waveIndex);
            if (count <= 0 || !Float.isFinite(shield)) continue;
            if (group.type == unit.type) matchingShield = Math.max(matchingShield, shield);
            totalShield += (double) shield * count;
            totalUnits += count;
        }
        // 没有同兵种时，使用同类空军或陆军的平均波次盾。
        float waveShield = matchingShield;
        if (waveShield < 0f) {
            waveShield = totalUnits > 0d ? (float) (totalShield / totalUnits) : 0f;
        }
        float baseShield = Math.min(unit.maxHealth * warpShieldFraction, maxWarpShield);
        unit.shield = Math.max(unit.shield, Math.max(baseShield, waveShield));
    }

    private void releaseWarpSpawners() {
        if (warpSpawners == null) return;
        for (Spawner entity : warpSpawners) {
            if (entity == null || !entity.isAdded()) continue;
            entity.time(Math.max(entity.time, entity.lifetime));
            entity.spawnLocked = false;
        }
        warpSpawners = null;
        warpSpawnerIds = null;
    }

    private void cancelWarpSpawners() {
        if (warpSpawnerIds != null) {
            for (int id : warpSpawnerIds) {
                if (id < 0) continue;
                if (net.client()) netClient.addRemovedEntity(id);
                var entity = Groups.sync.getByID(id);
                if (entity instanceof Spawner warp && warp.isAdded()) {
                    warp.remove();
                }
            }
        }
        if (warpSpawners != null) {
            for (Spawner entity : warpSpawners) {
                if (entity != null && entity.isAdded()) entity.remove();
            }
        }
        warpSpawners = null;
        warpSpawnerIds = null;
    }

    private static boolean validDeployment(Team team, UnitType type) {
        return !state.rules.pvp && team == state.rules.waveTeam && RaidEvents.isEnemyTeam(team) && state.rules.defaultTeam.core() != null && type != null &&
                !type.isBanned() && type.supportsEnv(state.rules.env);
    }

    private void start(Team team) {
        spawnTeam = team;
        presented = false;
        deploymentSucceeded = false;
        remaining = Float.isFinite(warning) ? Mathf.clamp(warning, Time.toSeconds, 300f * Time.toSeconds) : 20f * Time.toSeconds;
        warning = remaining;
        warpSpawnerIds = null;
        warpSpawners = null;
        prepareWarpSpawners();
    }
}

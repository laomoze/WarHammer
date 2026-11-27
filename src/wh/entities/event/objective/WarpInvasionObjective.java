package wh.entities.event.objective;

import arc.math.Angles;
import arc.math.Mathf;
import arc.util.Time;
import mindustry.content.Blocks;
import mindustry.entities.Units;
import mindustry.game.MapObjectives.MapObjective;
import mindustry.game.MapObjectives.Second;
import mindustry.game.Team;
import mindustry.gen.Call;
import mindustry.io.JsonIO;
import mindustry.type.UnitType;
import mindustry.world.Tile;
import wh.entities.AirborneSpawner;
import wh.entities.Spawner;
import wh.entities.event.mapmarker.InvasionIndicator;
import wh.entities.event.raid.InvasionArrival;
import wh.entities.event.raid.InvasionPlacement;
import wh.entities.event.raid.RaidEvents;
import wh.entities.event.ui.RaidWarningHud;

import static mindustry.Vars.*;

public class WarpInvasionObjective extends MapObjective {
    private static final String managedPacket = "wh-warp-invasion-state";
    private static final int maxGroup = 12;

    public int wave = 5;
    public UnitType unit;
    public @Second float warning = 20f * Time.toSeconds;

    private float remaining = -1f;
    private int landing = -1;
    private Team spawnTeam;
    private boolean managed, automatic;
    private int[] landingTiles;
    private UnitType[] units;
    private InvasionArrival[] arrivals;
    /**
     * Entity IDs are saved with the objective and resolved after world entities have loaded.
     */
    private int[] warpSpawnerIds;
    private boolean deploymentSucceeded;
    private transient boolean presented;
    private transient Spawner[] warpSpawners;

    public WarpInvasionObjective() {
        ensureIndicator();
    }

    private void ensureIndicator() {
        if (markers != null) {
            for (var marker : markers) if (marker instanceof InvasionIndicator) return;
        }
        InvasionIndicator marker = new InvasionIndicator();
        marker.world = marker.minimap = 1;
        int count = markers == null ? 0 : markers.length;
        markers = markers == null ? new mindustry.game.MapObjectives.ObjectiveMarker[1] : java.util.Arrays.copyOf(markers, count + 1);
        markers[count] = marker;
    }

    public int landingCount() {
        return landingTiles == null ? landing < 0 ? 0 : 1 : landingTiles.length;
    }

    public Tile landingTile(int index) {
        return index < 0 || index >= landingCount() ? null : world.tile(landingTiles == null ? landing : landingTiles[index]);
    }

    public InvasionArrival arrival(int index) {
        if (arrivals != null && index >= 0 && index < arrivals.length && arrivals[index] != null)
            return arrivals[index];
        UnitType type = units != null && index >= 0 && index < units.length ? units[index] : unit;
        return type != null && type.flying ? InvasionArrival.airWarp : InvasionArrival.groundWarp;
    }

    public UnitType landingUnit(int index) {
        return units != null && index >= 0 && index < units.length ? units[index] : unit;
    }

    /**
     * Entry-to-landing heading; a landing on the entry itself faces the defending core.
     */
    public float deploymentRotation(int index) {
        Tile tile = landingTile(index), entry = world.tile(landing);
        if (tile == null) return 0f;
        if (entry != null && entry != tile)
            return Angles.angle(entry.worldx(), entry.worldy(), tile.worldx(), tile.worldy());
        var core = state.rules.defaultTeam.core();
        return core == null ? 0f : Angles.angle(tile.worldx(), tile.worldy(), core.x, core.y);
    }

    public static void load() {
        if (!headless) {
            netClient.addPacketHandler(managedPacket, WarpInvasionObjective::receiveManaged);
        }
    }

    public static boolean active() {
        return state.rules.objectives.all.contains(objective -> objective instanceof WarpInvasionObjective invasion && invasion.warningActive());
    }

    public static boolean hasMapSchedule() {
        return state.rules.objectives.all.contains(objective -> objective instanceof WarpInvasionObjective invasion &&
                !invasion.managed && !invasion.isCompleted());
    }

    public static boolean request(UnitType type, int count, float warningTicks, boolean automatic) {
        if (type == null || count <= 0 || count > maxGroup) return false;
        UnitType[] units = new UnitType[count];
        InvasionArrival[] arrivals = new InvasionArrival[units.length];
        java.util.Arrays.fill(units, type);
        java.util.Arrays.fill(arrivals, type.flying ? InvasionArrival.airWarp : InvasionArrival.groundWarp);
        return request(units, arrivals, warningTicks, automatic);
    }

    public static boolean request(UnitType[] units, InvasionArrival[] arrivals, float warningTicks, boolean automatic) {
        if (!RaidEvents.canRun() || spawner == null || units == null || arrivals == null || units.length == 0 ||
                units.length > maxGroup || units.length != arrivals.length || !Float.isFinite(warningTicks) || RaidEvents.busy() ||
                (automatic && !RaidEvents.automaticWarpAllowed())) return false;
        Team enemy = state.rules.waveTeam;
        for (int index = 0; index < units.length; index++) {
            if (!validDeployment(enemy, units[index]) || arrivals[index] == null || !arrivals[index].supports(units[index]))
                return false;
        }
        Tile entry = null;
        int[] tiles = null;
        InvasionPlacement placement = new InvasionPlacement();
        for (int pass = 0; pass < (automatic ? 2 : 1) && tiles == null; pass++) {
            for (Tile candidate : spawner.getSpawns()) {
                if (candidate == null || candidate.overlay() != Blocks.spawn) continue;
                tiles = planLandings(units, arrivals, candidate, automatic && pass == 0, placement);
                if (tiles != null) {
                    entry = candidate;
                    break;
                }
            }
        }
        if (tiles == null) return false;

        WarpInvasionObjective invasion = managedObjective();
        if (invasion == null) {
            invasion = new WarpInvasionObjective();
            invasion.managed = true;
            state.rules.objectives.add(invasion);
        }
        invasion.unit = units[0];
        invasion.units = units.clone();
        invasion.arrivals = arrivals.clone();
        invasion.automatic = automatic;
        invasion.warning = warningTicks;
        invasion.landing = entry.pos();
        invasion.landingTiles = tiles;
        invasion.start(enemy);
        invasion.syncManaged();
        return true;
    }

    private static WarpInvasionObjective managedObjective() {
        for (MapObjective objective : state.rules.objectives.all) {
            if (objective instanceof WarpInvasionObjective invasion && invasion.managed) return invasion;
        }
        return null;
    }

    private static int[] planLandings(UnitType[] units, InvasionArrival[] arrivals, Tile entry, boolean perimeter, InvasionPlacement placement) {
        placement.clearReservations();
        int[] tiles = new int[units.length];
        java.util.Arrays.fill(tiles, -1);
        for (int index = 0; index < units.length; index++) {
            if (arrivals[index] == InvasionArrival.groundDrop) {
                for (int previous = 0; previous < index; previous++) {
                    if (arrivals[previous] != InvasionArrival.groundDrop ||
                            InvasionPlacement.size(units[previous], arrivals[previous]) < InvasionPlacement.size(units[index], arrivals[index]))
                        continue;
                    int cargo = 0;
                    for (int check = 0; check < index; check++)
                        if (tiles[check] == tiles[previous] && arrivals[check] == InvasionArrival.groundDrop) cargo++;
                    if (cargo < 4 && placement.valid(units[index], world.tile(tiles[previous]), arrivals[index])) {
                        tiles[index] = tiles[previous];
                        break;
                    }
                }
                if (tiles[index] != -1) continue;
            }
            Tile tile = placement.find(units[index], arrivals[index], entry, perimeter);
            if (tile == null) return null;
            tiles[index] = tile.pos();
        }
        return tiles;
    }

    public boolean warningActive() {
        return remaining >= 0f && !isCompleted();
    }

    public float remaining() {
        return remaining;
    }

    public Team spawnTeam() {
        return spawnTeam;
    }

    @Override
    public boolean update() {
        if (!state.isPlaying() || state.isEditor() || state.gameOver || state.afterGameOver) return false;
        ensureIndicator();
        if (warningActive() && !headless && !presented) {
            presented = true;
            RaidWarningHud.invasion(this);
        }
        if (managed) return updateManaged();
        if (net.client()) {
            if (warningActive()) {
                prepareWarpSpawners();
                remaining = Math.max(0f, remaining - Time.delta);
                if (remaining <= 0f) releaseWarpSpawners();
            }
            return false;
        }
        if (!RaidEvents.automaticWarpAllowed()) {
            if (!warningActive()) return false;
            cancelWarpSpawners();
            remaining = -1f;
            return true;
        }
        if (remaining < 0f) {
            if (state.wave <= Math.max(1, wave) || RaidEvents.busy()) return false;
            Team enemy = state.rules.waveTeam;
            if (!canDeploy(enemy) || spawner == null) return true;
            Tile entry = spawner.getSpawns().find(this::usable);
            if (entry == null) return true;

            landing = entry.pos();
            start(enemy);
            return false;
        }

        if (!prepareWarpSpawners()) {
            cancelWarpSpawners();
            remaining = -1f;
            return true;
        }
        remaining = Math.max(0f, remaining - Time.delta);
        if (remaining > 0f) return false;
        Tile entry = world.tile(landing);
        if (usable(entry) && spawner != null && canDeploy(spawnTeam) && Units.canCreate(spawnTeam, unit)) {
            releaseWarpSpawners();
        } else cancelWarpSpawners();
        return true;
    }

    private boolean updateManaged() {
        if (!warningActive()) return false;
        boolean permitted = !automatic || RaidEvents.automaticWarpAllowed();
        boolean prepared = prepareWarpSpawners();
        remaining = Math.max(0f, remaining - Time.delta);
        if (net.client()) {
            if (remaining <= 0f) releaseWarpSpawners();
            return false;
        }
        permitted &= prepared;
        if (permitted && remaining > 0f) return false;

        deploymentSucceeded = permitted && deploy();
        if (!deploymentSucceeded) cancelWarpSpawners();
        remaining = -1f;
        landingTiles = null;
        units = null;
        arrivals = null;
        syncManaged();
        return false;
    }

    private boolean deploy() {
        Tile entry = world.tile(landing);
        if (spawner == null || entry == null || entry.overlay() != Blocks.spawn || landingTiles == null) return false;
        if (units == null) {
            units = new UnitType[landingTiles.length];
            java.util.Arrays.fill(units, unit);
        }
        if (arrivals == null) {
            arrivals = new InvasionArrival[units.length];
            for (int index = 0; index < units.length; index++) {
                arrivals[index] = units[index] != null && units[index].flying ? InvasionArrival.airWarp : InvasionArrival.groundWarp;
            }
        }
        if (units.length != landingTiles.length || arrivals.length != units.length) return false;
        int reservedWarps = 0;
        for (InvasionArrival arrival : arrivals) if (arrival != InvasionArrival.groundDrop) reservedWarps++;
        if (automatic && units.length > RaidEvents.automaticInvasionCapacity(reservedWarps)) return false;
        InvasionPlacement placement = new InvasionPlacement();
        for (int index = 0; index < units.length; index++) {
            if (!validDeployment(spawnTeam, units[index]) || !placement.valid(units[index], world.tile(landingTiles[index]), arrivals[index]) ||
                    !Units.canCreate(spawnTeam, units[index])) return false;
        }
        for (int index = 0; index < units.length; index++) {
            UnitType type = units[index];
            Tile tile = world.tile(landingTiles[index]);
            float rotation = deploymentRotation(index);
            if (arrivals[index] == InvasionArrival.groundDrop) {
                boolean handled = false;
                for (int previous = 0; previous < index; previous++) {
                    if (arrivals[previous] == InvasionArrival.groundDrop && landingTiles[previous] == landingTiles[index])
                        handled = true;
                }
                if (handled) continue;
                arc.struct.Seq<UnitType> cargo = new arc.struct.Seq<>();
                for (int next = index; next < units.length; next++) {
                    if (arrivals[next] == InvasionArrival.groundDrop && landingTiles[next] == landingTiles[index])
                        cargo.add(units[next]);
                }
                if (cargo.size > 4) return false;
                AirborneSpawner pod = new AirborneSpawner();
                pod.init(spawnTeam, tile, rotation, 90f, cargo.toArray(UnitType.class));
                pod.dropImpactDamage = 0f;
                pod.add();
            }
        }
        releaseWarpSpawners();
        return true;
    }

    /**
     * Use the real entity for its full wind-up, trails, flight-in and final spawn.
     */
    private boolean prepareWarpSpawners() {
        if (warpSpawnerIds == null) {
            if (net.client()) return false;
            warpSpawnerIds = new int[landingCount()];
            java.util.Arrays.fill(warpSpawnerIds, -1);
        }
        if (warpSpawners == null || warpSpawners.length != warpSpawnerIds.length)
            warpSpawners = new Spawner[warpSpawnerIds.length];
        for (int index = 0; index < landingCount(); index++) {
            if (arrival(index) == InvasionArrival.groundDrop) continue;
            if (index >= warpSpawnerIds.length) return false;
            UnitType type = landingUnit(index);
            Tile tile = landingTile(index);
            if (type == null || tile == null) return false;
            Spawner entity = warpSpawners[index];
            if (entity == null) {
                if (warpSpawnerIds[index] < 0) {
                    if (net.client()) continue;
                    entity = new Spawner().init(type, spawnTeam, tile, deploymentRotation(index), Math.max(1f, warning), false);
                    entity.time(Math.max(0f, entity.lifetime - remaining));
                    entity.spawnLocked = true;
                    entity.add();
                    warpSpawnerIds[index] = entity.id();
                } else {
                    var synced = mindustry.gen.Groups.sync.getByID(warpSpawnerIds[index]);
                    if (synced instanceof Spawner found) entity = found;
                    if (entity == null) {
                        if (net.client()) continue;
                        return false;
                    }
                }
                warpSpawners[index] = entity;
            }
            if (!entity.isAdded() || entity.type != type || entity.team != spawnTeam) return false;
            entity.spawnLocked = true;
        }
        return true;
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
                var entity = mindustry.gen.Groups.sync.getByID(id);
                if (entity instanceof Spawner warp && warp.isAdded()) warp.remove();
            }
        }
        if (warpSpawners != null) {
            for (Spawner entity : warpSpawners) if (entity != null && entity.isAdded()) entity.remove();
        }
        warpSpawners = null;
        warpSpawnerIds = null;
    }

    private boolean canDeploy(Team team) {
        return state.rules.waves && validDeployment(team, unit);
    }

    private static boolean validDeployment(Team team, UnitType type) {
        return !state.rules.pvp && team != null && team != Team.derelict && team == state.rules.waveTeam &&
                team != state.rules.defaultTeam && state.rules.defaultTeam.core() != null && type != null &&
                !type.isBanned() && type.supportsEnv(state.rules.env);
    }

    private boolean usable(Tile tile) {
        return tile != null && tile.overlay() == Blocks.spawn &&
                new InvasionPlacement().valid(unit, tile, unit != null && unit.flying ? InvasionArrival.airWarp : InvasionArrival.groundWarp);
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

    private void syncManaged() {
        if (net.server()) Call.clientPacketReliable(managedPacket, JsonIO.write(this));
    }

    private static void receiveManaged(String message) {
        if (!net.client() || !state.isGame()) return;
        WarpInvasionObjective snapshot = JsonIO.read(WarpInvasionObjective.class, message);
        if (!snapshot.managed) return;
        WarpInvasionObjective current = managedObjective();
        if (current == null) {
            state.rules.objectives.add(snapshot);
        } else {
            if (snapshot.remaining > 0f && current.remaining < 0f) {
                current.presented = false;
                current.warpSpawners = null;
            }
            if (snapshot.remaining < 0f && current.remaining >= 0f) {
                if (snapshot.deploymentSucceeded) current.releaseWarpSpawners();
                else current.cancelWarpSpawners();
            }
            current.deploymentSucceeded = snapshot.deploymentSucceeded;
            current.remaining = snapshot.remaining;
            current.spawnTeam = snapshot.spawnTeam;
            current.unit = snapshot.unit;
            current.units = snapshot.units;
            current.arrivals = snapshot.arrivals;
            current.warpSpawnerIds = snapshot.warpSpawnerIds;
            current.warning = snapshot.warning;
            current.landing = snapshot.landing;
            current.landingTiles = snapshot.landingTiles;
            current.automatic = snapshot.automatic;
            current.ensureIndicator();
        }
    }
}

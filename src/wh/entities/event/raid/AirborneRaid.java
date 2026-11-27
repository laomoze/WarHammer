package wh.entities.event.raid;

import arc.Core;
import arc.math.Angles;
import arc.math.Mathf;
import arc.math.geom.Geometry;
import arc.math.geom.Vec2;
import arc.struct.Seq;
import mindustry.Vars;
import mindustry.game.Team;
import mindustry.gen.Building;
import mindustry.type.UnitType;
import mindustry.world.Tile;
import mindustry.world.meta.BlockFlag;
import wh.entities.AirborneSpawner;
import wh.net.WHCall;
import wh.util.WHUtils;
import wh.util.WeightedRandom;
import wh.util.struct.WeightedOption;

import java.util.concurrent.atomic.AtomicReference;

import static mindustry.Vars.state;
import static mindustry.Vars.tilesize;

final class AirborneRaid extends RaidTask {
    private final float count, inaccuracy;
    private int raidCounter, plannedSpawns;
    private final float intervalSeconds;
    private final Seq<UnitType[]> loadouts = new Seq<>();
    private final Vec2 source = new Vec2();
    private final Vec2 target = new Vec2();

    AirborneRaid(String key, float warning, float duration, String requestFlag, float count, float interval, Seq<UnitType[]> loadouts, float inaccuracy) {
        super(key, warning, duration, requestFlag);
        this.count = count;
        this.intervalSeconds = Math.max(0f, interval);
        for (UnitType[] group : loadouts) this.loadouts.add(group.clone());
        this.inaccuracy = inaccuracy;
    }

    @Override
    protected void strike(float elapsed, float duration) {
        float interval = plannedSpawns <= 1 ? 0f : Math.min(intervalSeconds, duration / (plannedSpawns - 1));
        int due = interval <= 0.0001f || elapsed >= duration ? plannedSpawns :
                Math.min(plannedSpawns, Mathf.floor(elapsed / interval) + 1);
        while (raidCounter < due) {
            createAirborneSpawner(raidCounter++);
        }
    }

    @Override
    protected void showAlert(String timerKey, float alertSeconds) {
        updatePosition();
        raidCounter = 0;
        float threatScale = ThreatLevel.getThreatScale(state.rules.defaultTeam) / 3f;
        plannedSpawns = count > 0f ? Mathf.clamp(Mathf.round(count * threatScale), 1, 128) : 0;
        WHCall.warnHudPacket(timerKey, "Airborne", alertSeconds, inaccuracy, source.x, source.y, target.x, target.y);
    }

    private void updatePosition() {
        if (Vars.spawner != null) {
            var spawns = Vars.spawner.getSpawns();
            if (spawns != null && !spawns.isEmpty()) {
                Tile tile = spawns.random();
                source.set(tile.worldx(), tile.worldy());
            } else {
                source.set(Vars.world.unitWidth() * 0.5f, Vars.world.unitHeight() * 0.5f);
            }
        } else {
            source.set(Vars.world.unitWidth() * 0.5f, Vars.world.unitHeight() * 0.5f);
        }

        float wx = Mathf.random(0f, Vars.world.unitWidth());
        float wy = Mathf.random(0f, Vars.world.unitHeight());

        AtomicReference<BlockFlag> targetFlag = new AtomicReference<>(BlockFlag.factory);
        WeightedRandom.random(
                new WeightedOption(3f, () -> targetFlag.set(BlockFlag.turret)),
                new WeightedOption(2f, () -> targetFlag.set(BlockFlag.drill)),
                new WeightedOption(1f, () -> targetFlag.set(BlockFlag.core))
        );

        Building building = Geometry.findClosest(wx, wy, Vars.indexer.getEnemy(state.rules.waveTeam, targetFlag.get()));
        if (building == null) {
            Team def = state.rules.defaultTeam;
            building = def == null ? null : def.core();
        }
        if (building != null) {
            target.set(building.x, building.y);
        } else {
            target.set(Vars.world.unitWidth() * 0.5f, Vars.world.unitHeight() * 0.5f);
        }

    }

    @Override
    protected void showLabel() {
        WHCall.alertToastTable(2, -1, Core.bundle.format("wh.raid.started.airborne", (int) (target.x / tilesize), (int) (target.y / tilesize)));
    }

    private void createAirborneSpawner(int spawnIndex) {
        Team spawnTeam = state.rules.waveTeam;
        if (spawnTeam == null) spawnTeam = state.rules.defaultTeam;
        if (spawnTeam == null) return;

        UnitType[] loadout = loadouts.get(spawnIndex % loadouts.size);
        for (UnitType type : loadout) {
            if (type.isBanned() || !type.supportsEnv(state.rules.env)) return;
        }

        float spread = inaccuracy * tilesize;
        Vec2 dropPosition = new Vec2();
        if (!WHUtils.snapToSpawnPosition(loadout, target.x, target.y, spread, dropPosition)) return;
        float rot = Angles.angle(source.x, source.y, dropPosition.x, dropPosition.y);

        AirborneSpawner spawner = new AirborneSpawner();
        spawner.init(spawnTeam, dropPosition, rot, 90f, loadout);
        spawner.add();
    }

}

package wh.entities.event.raid;

import arc.Core;
import arc.math.Angles;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.struct.Seq;
import mindustry.Vars;
import mindustry.content.Blocks;
import mindustry.type.UnitType;
import mindustry.world.Tile;
import wh.entities.AirborneSpawner;
import wh.net.WHCall;
import wh.net.packet.WarnHUDPacket;
import wh.util.struct.SeqF;

import static mindustry.Vars.state;
import static mindustry.Vars.tilesize;

final class AirborneRaid extends RaidTask {
    private final float basePodCount;
    private final float scatterTiles;
    private final float intervalSeconds;
    private final SeqF<UnitType[]> loadouts = new SeqF<>();
    private final Vec2 entryPosition = new Vec2();
    private int plannedSpawns;
    private int raidCounter;
    private Tile target;

    AirborneRaid(String key, float warning, float duration, String requestFlag, float basePodCount,
                 float intervalSeconds, Seq<UnitType[]> loadouts, float scatterTiles) {
        super(key, warning, duration, requestFlag);
        this.basePodCount = basePodCount;
        this.intervalSeconds = Math.max(0f, intervalSeconds);
        this.scatterTiles = scatterTiles;
        for (UnitType[] loadout : loadouts) {
            this.loadouts.add(loadout.clone());
        }
    }

    @Override
    protected void strike(float elapsed, float duration) {
        // 间隔过长时缩短，确保最后一舱在空降阶段内投放。
        float dropInterval = plannedSpawns <= 1 ? 0f : Math.min(intervalSeconds, duration / (plannedSpawns - 1));
        int podsDue;
        if (dropInterval <= 0.0001f || elapsed >= duration) {
            podsDue = plannedSpawns;
        } else {
            podsDue = Math.min(plannedSpawns, Mathf.floor(elapsed / dropInterval) + 1);
        }
        if (raidCounter >= podsDue) return;

        InvasionPlacement placement = new InvasionPlacement();
        while (raidCounter < podsDue) {
            int podIndex = raidCounter++;
            launchPod(podIndex, placement);
        }
    }

    @Override
    protected WarnHUDPacket warningPacket(String timerKey, float alertSeconds) {
        return new WarnHUDPacket(timerKey, "Airborne", alertSeconds, scatterTiles,
                entryPosition.x, entryPosition.y, target.worldx(), target.worldy(), attacker);
    }

    @Override
    boolean plan() {
        InvasionPlacement placement = new InvasionPlacement();
        boolean hasWaveEntry = false;
        if (Vars.spawner != null) {
            for (Tile waveEntry : Vars.spawner.getSpawns()) {
                if (waveEntry == null || waveEntry.overlay() != Blocks.spawn) {
                    continue;
                }
                hasWaveEntry = true;
                if (planFrom(waveEntry, placement)) {
                    return true;
                }
            }
        }
        if (hasWaveEntry) return false;

        int width = Vars.world.width();
        int height = Vars.world.height();
        return planFrom(Vars.world.tile(0, height / 2), placement) ||
                planFrom(Vars.world.tile(width - 1, height / 2), placement) ||
                planFrom(Vars.world.tile(width / 2, 0), placement) ||
                planFrom(Vars.world.tile(width / 2, height - 1), placement);
    }

    private boolean planFrom(Tile entry, InvasionPlacement placement) {
        if (entry == null) return false;
        target = placement.findDrop(loadouts.first(), entry);
        if (target == null) return false;
        entryPosition.set(entry.worldx(), entry.worldy());
        return true;
    }

    @Override
    protected void beginStrike() {
        prepareSpawns();
        WHCall.alertToastTable(2, -1, Core.bundle.format("wh.raid.started.airborne", target.x, target.y));
    }

    void prepareSpawns() {
        float threatScale = ThreatLevel.getThreatScale(state.rules.defaultTeam) / RaidConfig.airborneThreatScaleDivisor;
        plannedSpawns = Mathf.clamp(Mathf.round(basePodCount * threatScale), 1, RaidConfig.maxAirbornePods);
    }

    private void launchPod(int podIndex, InvasionPlacement placement) {
        UnitType[] loadout = loadouts.get(podIndex % loadouts.size);
        for (UnitType type : loadout) {
            if (type.isBanned() || !type.supportsEnv(state.rules.env)) {
                return;
            }
        }

        Tile landingTile = placement.scatteredDrop(loadout, target, scatterTiles * tilesize);
        if (landingTile == null) {
            landingTile = placement.scatteredDrop(loadout, target, 0f);
        }
        if (landingTile == null) {
            landingTile = placement.findDrop(loadout, Vars.world.tileWorld(entryPosition.x, entryPosition.y));
        }
        if (landingTile == null) return;

        float heading = Angles.angle(entryPosition.x, entryPosition.y, landingTile.worldx(), landingTile.worldy());
        boolean landingAtEntry = landingTile.worldx() == entryPosition.x && landingTile.worldy() == entryPosition.y;
        if (landingAtEntry) {
            var defenderCore = state.rules.defaultTeam.core();
            if (defenderCore != null) {
                heading = landingTile.angleTo(defenderCore);
            }
        }

        AirborneSpawner pod = new AirborneSpawner();
        pod.init(attacker, landingTile, heading, 90f, loadout);
        pod.add();
    }

}

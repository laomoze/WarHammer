package wh.entities.event.raid;

import arc.Core;
import arc.math.Mathf;
import arc.math.geom.Geometry;
import arc.math.geom.Vec2;
import mindustry.gen.Building;
import mindustry.type.UnitType;
import mindustry.world.Tile;
import wh.entities.world.entities.AirRaiderUnitType;
import wh.gen.AirRaiderAI;
import wh.net.WHCall;
import wh.net.packet.WarnHUDPacket;

import static mindustry.Vars.*;

final class AirStrike extends RaidTask {
    private final UnitType aircraftType;
    private final int aircraftCount;
    private final float damageScale;
    private final Vec2 approachReference = new Vec2();
    private final Vec2 targetPosition = new Vec2();
    private final Vec2 strafeStart = new Vec2();
    private Building targetBuilding;
    private boolean strafing;
    private float bombRadius;
    private int launched;

    AirStrike(String key, float warning, float duration, String requestFlag, UnitType aircraftType, int aircraftCount, float damageScale) {
        super(key, warning, duration, requestFlag);
        this.aircraftType = aircraftType;
        this.aircraftCount = aircraftCount;
        this.damageScale = damageScale;
    }

    @Override
    boolean plan() {
        if (!(aircraftType.create(attacker) instanceof AirRaiderUnitType sampleAircraft)) return false;
        var aircraftAI = sampleAircraft.controller();
        if (!(aircraftAI instanceof AirRaiderAI.Strafe || aircraftAI instanceof AirRaiderAI.Missile
                || aircraftAI instanceof AirRaiderAI.Bomb)) return false;
        if (aircraftType.weapons.isEmpty() || aircraftType.weapons.contains(weapon -> !(weapon instanceof AirRaiderUnitType.ARWeapon)
                || !RaidConfig.airStrikeBullet(weapon.bullet))) return false;

        strafing = aircraftAI instanceof AirRaiderAI.Strafe;
        if (aircraftAI instanceof AirRaiderAI.Bomb) {
            bombRadius = RaidTargeting.impactRadius(aircraftType.weapons.first().bullet)
                    + Mathf.dst(AirRaiderUnitType.bombSpreadForward, AirRaiderUnitType.bombSpreadSide);
        }
        targetBuilding = RaidTargeting.focus(state.rules.defaultTeam, 24f * tilesize, null, Math.max(12f * tilesize, bombRadius));
        if (targetBuilding == null) return false;
        targetPosition.set(targetBuilding);
        chooseApproachDirection();
        if (!strafing) return true;

        strafeStart.set(approachReference).sub(targetPosition).limit(24f * tilesize).add(targetPosition);
        return !strafeStart.within(targetPosition, tilesize);
    }

    private void chooseApproachDirection() {
        Tile nearestWaveSpawn = spawner == null ? null :
                Geometry.findClosest(targetPosition.x, targetPosition.y, spawner.getSpawns());
        if (nearestWaveSpawn != null && !targetPosition.within(nearestWaveSpawn, 12f * tilesize)) {
            approachReference.set(nearestWaveSpawn);
            return;
        }

        float oppositeEdgeX = targetPosition.x < world.unitWidth() / 2f ? world.unitWidth() - tilesize : 0f;
        approachReference.set(oppositeEdgeX, targetPosition.y);
    }

    @Override
    protected WarnHUDPacket warningPacket(String key, float seconds) {
        WarnHUDPacket packet = new WarnHUDPacket(key, "AirStrike", seconds, bombRadius / tilesize,
                approachReference.x, approachReference.y, targetPosition.x, targetPosition.y, attacker);
        packet.count = aircraftCount;
        packet.aircraft = aircraftType.name;
        return packet;
    }

    @Override
    protected void beginStrike() {
        if (isLaunchStillValid()) {
            WHCall.alertToastTable(3, -1, Core.bundle.format("wh.raid.started.airStrike",
                    targetBuilding.tileX(), targetBuilding.tileY()));
        }
    }

    @Override
    protected void strike(float elapsed, float duration) {
        int due = Math.min(aircraftCount, 1 + Mathf.floor(elapsed / duration * (aircraftCount - 1) + 0.0001f));
        if (launched >= due) return;

        // 有飞机要起飞时再检查落点。加速跨过多个批次时只检查一次。
        if (!isLaunchStillValid()) {
            launched = aircraftCount;
            return;
        }
        while (launched < due) {
            launched++;
            launchAircraft();
        }
    }

    @Override
    protected boolean strikeComplete() {
        return launched >= aircraftCount;
    }

    private void launchAircraft() {
        if (!(aircraftType.create(attacker) instanceof AirRaiderUnitType aircraft)) return;
        aircraft.strikeDamageScale = damageScale;
        aircraft.hostileStrike = true;
        aircraft.fadeInTime = Math.min(aircraft.fadeInTime, 45f);

        Vec2 attackStart = strafing ? strafeStart : targetPosition;
        Vec2 attackEnd = strafing ? targetPosition : null;
        float approachAngle = approachReference.angleTo(targetPosition);
        if (AirRaidFlight.prepare(aircraft, attackStart, attackEnd, approachAngle, 0f, 0f)) {
            AirRaidFlight.launch(aircraft);
        }
    }

    private boolean isLaunchStillValid() {
        return targetBuilding.isValid() && targetBuilding.team == state.rules.defaultTeam &&
                RaidTargeting.outsideProtected(state.rules.defaultTeam, targetPosition.x, targetPosition.y, Math.max(12f * tilesize, bombRadius)) &&
                !aircraftType.isBanned() && aircraftType.supportsEnv(state.rules.env);
    }
}

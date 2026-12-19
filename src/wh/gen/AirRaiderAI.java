package wh.gen;

import arc.math.geom.Vec2;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.entities.bullet.BulletType;
import mindustry.entities.units.AIController;
import mindustry.entities.units.WeaponMount;
import mindustry.gen.Unit;
import wh.entities.world.entities.AirRaiderUnitType;

public abstract class AirRaiderAI extends AIController {
    public void setRoute(AirRaiderUnitType plane, Vec2 attackStart, Vec2 attackEnd, Vec2 exitPoint) {
        plane.aiTargetPos.set(attackStart);
        plane.aiStartPos.set(attackStart);
        plane.aiEndPos.set(attackEnd);
        plane.aiExtendPos.set(exitPoint);
    }

    @Override
    public boolean isLogicControllable() {
        return false;
    }

    @Override
    public void updateUnit() {
        if (!(unit instanceof AirRaiderUnitType plane)) return;
        updateVisuals();
        stopShooting();
        boolean shouldRetreat = !plane.end &&
                (!plane.hasRoute() || plane.time + plane.fadeOutTime >= plane.lifetime);
        if (shouldRetreat) plane.retreat();

        if (plane.end) {
            if (flyTo(plane.aiExtendPos, 8f)) unit.moveAt(Tmp.v1.trns(unit.rotation, unit.speed()));
        }else{
            attack(plane);
        }
    }

    protected abstract void attack(AirRaiderUnitType plane);

    protected boolean flyTo(Vec2 destination, float arrivalRadius) {
        float stoppingDistance = Math.max(arrivalRadius, unit.vel.len() * Time.delta);
        if (unit.within(destination, stoppingDistance)) return true;

        unit.moveAt(Tmp.v1.set(destination).sub(unit).setLength(unit.speed()));
        unit.lookAt(destination);
        return false;
    }

    protected void aimAt(WeaponMount mount, Vec2 position) {
        mount.aimX = position.x;
        mount.aimY = position.y;
        mount.rotate = mount.shoot = true;
    }

    public static class Strafe extends AirRaiderAI {
        @Override
        protected void attack(AirRaiderUnitType plane) {
            if (!plane.aiIsStrafing) {
                plane.aiIsStrafing = flyTo(plane.aiStartPos, 12f);
                if (!plane.aiIsStrafing) return;
            }
            Vec2 attackDirection = Tmp.v2.set(plane.aiEndPos).sub(plane.aiStartPos);
            if (attackDirection.dot(plane.aiEndPos.x - unit.x, plane.aiEndPos.y - unit.y) <= 0f) {
                plane.retreat();
                return;
            }
            unit.lookAt(attackDirection.angle());
            unit.moveAt(attackDirection.setLength(unit.speed()));
            Vec2 aimPoint = attackDirection.setLength(120f).add(unit);
            for (WeaponMount mount : unit.mounts) aimAt(mount, aimPoint);
        }
    }

    public static class Missile extends AirRaiderAI {
        @Override
        protected void attack(AirRaiderUnitType plane) {
            if (flyTo(plane.aiTargetPos, 32f)) {
                plane.retreat();
            } else {
                for (WeaponMount mount : unit.mounts) {
                    if (mount.totalShots == 0 && unit.within(plane.aiTargetPos, mount.weapon.range())) {
                        aimAt(mount, plane.aiTargetPos);
                    }
                }
            }
        }

        public void fired(AirRaiderUnitType plane) {
            // 沿用旧档的阶段位，读档后不重复发射。
            plane.aiIsStrafing = true;
        }

        @Override
        public void afterRead(Unit unit) {
            if (unit instanceof AirRaiderUnitType plane && plane.aiIsStrafing) plane.retreat();
        }
    }

    public static class Transport extends AirRaiderAI {
        @Override
        protected void attack(AirRaiderUnitType plane) {
            flyTo(plane.aiTargetPos, 10f);
        }

        @Override
        public void afterRead(Unit unit) {
            // 补给事件不续档，存档里的飞机只退场。
            if (unit instanceof AirRaiderUnitType plane) plane.retreat();
        }
    }

    public static class Recon extends AirRaiderAI {
        @Override
        protected void attack(AirRaiderUnitType plane) {
            if (!flyTo(plane.aiTargetPos, 16f)) return;
            plane.aiIsStrafing = true;
            plane.retreat();
        }

        @Override
        public void afterRead(Unit unit) {
            if (unit instanceof AirRaiderUnitType plane) plane.retreat();
        }
    }

    public static class Bomb extends AirRaiderAI {
        @Override
        protected void attack(AirRaiderUnitType plane) {
            Vec2 targetPosition = plane.aiTargetPos;
            Vec2 flightDirection = Tmp.v2.set(plane.aiExtendPos).sub(targetPosition).nor();
            float distancePastTarget = flightDirection.dot(targetPosition.x - unit.x, targetPosition.y - unit.y);
            if (distancePastTarget <= 0f || unit.mounts.length == 0) {
                plane.retreat();
                return;
            }

            unit.lookAt(flightDirection.angle());
            unit.moveAt(Tmp.v1.set(flightDirection).scl(unit.speed()));

            // 炸弹继承机速，按阻力衰减后的飞行距离提前投弹。
            WeaponMount mount = unit.mounts[0];
            if (mount.totalShots > 0) return;
            BulletType bomb = mount.weapon.bullet;
            float lead = bomb.range;
            if (bomb.keepVelocity && bomb.speed > 0f) {
                lead *= 1f + unit.vel.dot(flightDirection) / bomb.speed;
            }
            if (distancePastTarget <= lead) aimAt(mount, targetPosition);
        }

        @Override
        public void afterRead(Unit unit) {
            if (unit instanceof AirRaiderUnitType plane && plane.aiIsStrafing) plane.retreat();
        }

        public void fired(AirRaiderUnitType plane) {
            plane.aiIsStrafing = true;
            plane.retreat();
        }
    }
}

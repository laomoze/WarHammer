package wh.entities;

import arc.math.Angles;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.util.Time;
import mindustry.ai.types.MissileAI;
import mindustry.entities.Predict;
import mindustry.entities.Units;
import mindustry.gen.*;
import mindustry.world.blocks.defense.turrets.Turret.TurretBuild;
import wh.entities.world.entities.DamnationMissile;

import static mindustry.Vars.world;

public class DamnationAI extends MissileAI {
    private final DamnationMissile type;
    private final Vec2 aim = new Vec2();
    private TurretBuild turret;
    private boolean launched, independent;
    private float bestScore;

    public DamnationAI(DamnationMissile type) {
        this.type = type;
    }

    @Override
    public void updateUnit() {
        TimedKillc missile = (TimedKillc) unit;
        if (!launched) {
            launched = true;
            missile.lifetime(Mathf.dst(world.unitWidth(), world.unitHeight()) / type.startSpeed + type.missileAccelTime);
            if (shooter instanceof BlockUnitc block && block.tile() instanceof TurretBuild build) turret = build;
        }

        if (unit.x <= 0f || unit.y <= 0f || unit.x >= world.unitWidth() || unit.y >= world.unitHeight()) {
            unit.hasTarget = true;
            unit.kill();
            return;
        }

        // 脱离平台后，即使飞回射程内也不再接收瞄准指令。
        if (!independent && (turret == null || !turret.isValid() || turret.team != unit.team
                || !unit.within(turret, turret.range()))) {
            independent = true;
            turret = null;
            target = null;
            timer.reset(timerTarget, type.searchInterval);
        }

        boolean manual = !independent && (turret.controlled() || turret.logicControlled());
        if (manual) {
            target = null;
            if (turret.controlled()) aim.set(shooter.aimX, shooter.aimY);
            else aim.set(turret.targetPos);
        } else if (!independent && turret.target instanceof Teamc enemy && !Units.invalidateTarget(enemy, unit, Float.MAX_VALUE)) {
            target = enemy;
        } else if (target != null && Units.invalidateTarget(target, unit, independent ? type.searchRange : Float.MAX_VALUE)) {
            target = null;
        }

        if (independent && target == null && timer.get(timerTarget, type.searchInterval)) {
            bestScore = -1f;
            WHUnits.nearbyEnemies(unit.team, unit.x, unit.y, type.searchRange, enemy -> {
                if (enemy.dead || enemy.isMissile() || !enemy.targetable(unit.team) || enemy.inFogTo(unit.team)) return;
                float turn = Angles.angleDist(unit.rotation, unit.angleTo(enemy));
                float score = enemy.maxHealth * enemy.hitSize / (type.distanceBias + unit.dst(enemy) + turn * type.turnCost);
                if (score > bestScore) {
                    bestScore = score;
                    target = enemy;
                }
            });
            if (target == null) {
                target = Units.findEnemyTile(unit.team, unit.x, unit.y, type.searchRange, build -> !build.block.underBullets);
            }
        }

        float speed = Mathf.lerp(type.startSpeed, type.speed, Mathf.clamp(missile.time() / type.missileAccelTime));
        if (manual || target != null) {
            float size = target instanceof Unit enemy ? enemy.hitSize : target instanceof Building build ? build.hitSize() : 0f;
            if (unit.within(manual ? aim : target, (type.hitSize + size) / 2f)) {
                unit.hasTarget = true;
                unit.kill();
                return;
            }
            if (!manual) aim.set(Predict.intercept(unit, target, 0f, 0f, false, speed));
            float angle = unit.angleTo(aim);
            float turn = type.rotateSpeed + type.closeTurn * (1f - Mathf.clamp(unit.dst(aim) / type.closeRange));
            speed *= 1f - 0.48f * Mathf.curve(Angles.angleDist(unit.rotation, angle), 12f, 95f);
            unit.rotation = Angles.moveToward(unit.rotation, angle, turn * Time.delta);
        }
        unit.moveAt(vec.trns(unit.rotation, speed));
    }
}

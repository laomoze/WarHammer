package wh.ai;

import arc.func.Boolf;
import arc.math.Angles;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.util.Time;
import mindustry.ai.types.FlyingAI;
import mindustry.game.Team;
import mindustry.gen.Building;
import mindustry.gen.Teamc;
import mindustry.gen.Unit;
import mindustry.world.meta.BlockFlag;
import mindustry.world.meta.BlockStatus;
import wh.entities.WHUnits;

import static mindustry.Vars.indexer;

public class WHFlyingAI extends FlyingAI {
    private final TargetSpread targets = new TargetSpread();
    private final Vec2 push = new Vec2();
    private final Boolf<Unit> neighbor = this::separate;
    private int neighbors;
    private float phase, offset, checkTime, slotX, slotY;
    private int lastTarget;

    @Override
    public void init() {
        offset = Mathf.randomSeed(unit.id, -1f, 1f);
        phase = Mathf.randomSeed(unit.id) * 32f * Mathf.pi;
        checkTime = Mathf.mod(unit.id, 12);
        lastTarget = -1;
        push.setZero();
        turningAway = false;
    }

    Teamc mainTarget() {
        return target;
    }

    @Override
    public Teamc findMainTarget(float x, float y, float range, boolean air, boolean ground) {
        Teamc first = super.findMainTarget(x, y, range, air, ground);
        return targets.main(unit, first, x, y, range, air, ground);
    }

    @Override
    public Teamc findTarget(float x, float y, float range, boolean air, boolean ground) {
        if (targets.usable(unit, target, x, y, range, air, ground)) return target;
        return targets.mount(unit, target(x, y, range, air, ground), x, y, range, air, ground);
    }

    @Override
    public Teamc targetFlagActive(float x, float y, BlockFlag flag, boolean enemy) {
        if (!enemy || unit.team == Team.derelict) return super.targetFlagActive(x, y, flag, enemy);
        Building best = null;
        float bestScore = Float.POSITIVE_INFINITY;
        var buildings = indexer.getEnemy(unit.team, flag);
        if (buildings.size > 1) targets.count(unit, null);
        for (Building build : buildings) {
            if (!build.block.targetable || (build.status() == BlockStatus.noInput && (build.items == null || !build.items.any())))
                continue;
            if (buildings.size == 1) return build;
            float score = build.dst(x, y) + Math.min(240f, targets.load(build) * 60f);
            if (score < bestScore) {
                bestScore = score;
                best = build;
            }
        }
        return best;
    }

    @Override
    public void updateMovement() {
        if (target == null || !unit.hasWeapons()) {
            lastTarget = -1;
            super.updateMovement();
            return;
        }
        unloadPayloads();
        if (lastTarget != target.id()) {
            lastTarget = target.id();
            if (!unit.type.circleTarget) {
                // 角度和距离分别取值，别让整队挤在一条弧线上。
                float angle = unit.angleTo(target) + 180f + offset * 65f;
                float distance = unit.range() * (0.64f + 0.24f * Mathf.randomSeed(unit.id));
                slotX = Angles.trnsx(angle, distance);
                slotY = Angles.trnsy(angle, distance);
            }
            turningAway = false;
        }

        if ((checkTime -= Time.delta) <= 0f) {
            neighbors = 0;
            push.setZero();
            float radius = unit.hitSize * 1.6f;
            WHUnits.nearbyCheck(unit.team, unit.x - radius, unit.y - radius, radius * 2f, radius * 2f, neighbor);
            checkTime = neighbors == 0 ? 20f : 12f;
            push.limit(1f);
        }

        if (unit.type.circleTarget) {
            phase += Time.delta;
            float radius = unit.type.circleTargetRadius;
            if (unit.type.omniMovement) radius += Mathf.absin(phase, 8f, 100f);
            circleAttack(radius);
        } else {
            float speed = prefSpeed();
            vec.set(slotX, slotY).add(target).sub(unit);
            vec.scl(0.08f).limit(speed).mulAdd(push, speed * 0.65f).limit(speed);
            unit.movePref(vec);
            unit.lookAt(target);
        }
    }

    private boolean separate(Unit other) {
        if (other == unit || other.dead || other.collisionLayer() != unit.collisionLayer()) return false;
        float space = (unit.hitSize + other.hitSize) * 0.75f;
        float dx = unit.x - other.x, dy = unit.y - other.y;
        float distance = dx * dx + dy * dy;
        if (distance >= space * space) return false;
        if (distance < 0.001f) {
            push.add(Mathf.cosDeg(unit.id * 137.5f), Mathf.sinDeg(unit.id * 137.5f));
        } else {
            float weight = 1f / Mathf.sqrt(distance) - 1f / space;
            push.add(dx * weight, dy * weight);
        }
        return ++neighbors >= 16;
    }

    @Override
    public void circleAttack(float radius) {
        if (target == null) return;
        vec.set(target).sub(unit);
        float distance = vec.len();
        if (target instanceof Unit other && other.collisionLayer() == unit.collisionLayer()) {
            if (distance < other.physicSize() + 30f) turningAway = true;
            if (distance > unit.type.circleTargetRadius * 0.5f + other.physicSize()) turningAway = false;
        } else {
            turningAway = false;
        }

        if (turningAway) {
            vec.scl(-1f);
        } else if (distance < radius && !unit.vel.isZero() && Angles.angleDist(vec.angle(), unit.rotation) > 70f) {
            vec.set(unit.vel);
        } else {
            vec.rotate(offset * Mathf.clamp(distance / radius) * 15f);
        }
        vec.nor().mulAdd(push, 0.55f);
        if (unit.type.omniMovement && !unit.vel.isZero()) {
            vec.setAngle(Angles.moveToward(unit.vel.angle(), vec.angle(), 6f * Time.delta));
        }
        unit.movePref(vec.setLength(prefSpeed()));
    }
}

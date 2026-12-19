package wh.ai;

import arc.Events;
import arc.struct.IntIntMap;
import mindustry.entities.Units;
import mindustry.game.EventType.WorldLoadEvent;
import mindustry.game.Team;
import mindustry.gen.Building;
import mindustry.gen.Teamc;
import mindustry.gen.Unit;
import wh.entities.WHUnits;

import static mindustry.Vars.state;

class TargetSpread {
    // 同一帧里，附近的单位共用统计。选完马上记账，不等下一帧。
    private static final IntIntMap counts = new IntIntMap();
    private static long tick = -1;
    private static Team team;
    private static float centerX, centerY;
    private static int focus, available;
    private int own = -1;
    private int skipped = -1;

    static {
        Events.on(WorldLoadEvent.class, event -> tick = -1);
    }

    private static Teamc current(Unit unit) {
        if (unit.controller() instanceof WHGroundAI ground) return ground.mainTarget();
        if (unit.controller() instanceof WHFlyingAI flying) return flying.mainTarget();
        return null;
    }

    void count(Unit unit, Unit enemy) {
        Teamc previous = current(unit);
        own = previous == null ? -1 : previous.id();
        int id = enemy == null ? -1 : enemy.id;
        if (tick == state.updateId && team == unit.team && focus == id && unit.within(centerX, centerY, 60f)) return;

        tick = state.updateId;
        team = unit.team;
        centerX = unit.x;
        centerY = unit.y;
        focus = id;
        available = 0;
        counts.clear();
        WHUnits.nearby(team, centerX, centerY, 120f, other -> {
            if (other.dead) return;
            if (other.controller() instanceof WHGroundAI || other.controller() instanceof WHFlyingAI) {
                if (enemy != null && (!other.type.targetGround || !enemy.checkTarget(other.type.targetAir, other.type.targetGround)
                        || !other.within(enemy, other.range() + enemy.hitSize / 2f))) return;
                available++;
                Teamc main = current(other);
                if (main != null) counts.increment(main.id());
                return;
            }
            if (enemy != null) return;
            for (var mount : other.mounts) {
                if (mount.target == null || mount.target.team() == team) continue;
                counts.increment(mount.target.id());
                break;
            }
        });
    }

    int load(Teamc target) {
        return target == null ? 0 : Math.max(0, counts.get(target.id()) - (own == target.id() ? 1 : 0));
    }

    Teamc main(Unit unit, Teamc first, float x, float y, float range, boolean air, boolean ground) {
        skipped = -1;
        if (Units.invalidateTarget(first, unit.team, x, y, range)) {
            if (tick == state.updateId && team == unit.team && unit.within(centerX, centerY, 60f)) {
                Teamc previous = current(unit);
                if (previous != first) tick = -1;
            }
            return first;
        }
        Unit small = ground && first instanceof Unit enemy && enemy.hitSize <= 16f ? enemy : null;
        count(unit, small);
        Teamc chosen = choose(unit, first, x, y, range, air, ground);
        int share = Math.max(1, (available + 2) / 3);
        if (small != null && chosen == first && load(first) >= share) {
            Building core = unit.closestEnemyCore();
            if (core != null && !unit.within(core, range) && Units.closestEnemy(unit.team, x, y, range,
                    other -> other != small && other.checkTarget(air, ground)) == null) {
                skipped = small.id;
                chosen = core;
            }
        }
        if (chosen != null && own != chosen.id()) {
            if (own != -1 && counts.get(own) > 0) counts.increment(own, -1);
            own = chosen.id();
            counts.increment(own);
        }
        return chosen;
    }

    Teamc mount(Unit unit, Teamc first, float x, float y, float range, boolean air, boolean ground) {
        if (first == null) return null;
        if (first.id() == skipped) {
            return Units.closestTarget(unit.team, x, y, range, enemy -> enemy.id != skipped && enemy.checkTarget(air, ground),
                    build -> ground && (unit.type.targetUnderBlocks || !build.block.underBullets));
        }
        count(unit, null);
        return choose(unit, first, x, y, range, air, ground);
    }

    private Teamc choose(Unit unit, Teamc first, float x, float y, float range, boolean air, boolean ground) {
        int load = load(first);
        if (load == 0 || Units.invalidateTarget(first, unit.team, x, y, range)) return first;

        Teamc other = Units.closestTarget(unit.team, x, y, range,
                enemy -> enemy.id != skipped && enemy.checkTarget(air, ground) && load(enemy) < load,
                build -> ground && (unit.type.targetUnderBlocks || !build.block.underBullets) && load(build) < load);
        return other == null ? first : other;
    }

    boolean usable(Unit unit, Teamc target, float x, float y, float range, boolean air, boolean ground) {
        if (Units.invalidateTarget(target, unit.team, x, y, range)) return false;
        if (target instanceof Unit enemy) return enemy.checkTarget(air, ground) && !enemy.inFogTo(unit.team);
        return ground && target instanceof Building build && build.block.targetable && build.isDiscovered(unit.team)
                && (unit.type.targetUnderBlocks || !build.block.underBullets);
    }
}

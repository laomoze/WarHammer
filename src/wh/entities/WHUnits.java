package wh.entities;

import arc.func.Boolf;
import arc.func.Cons;
import arc.math.Mathf;
import arc.math.geom.QuadTree;
import arc.math.geom.Rect;
import arc.util.Nullable;
import mindustry.game.Team;
import mindustry.gen.*;

import static mindustry.Vars.state;

public final class WHUnits {
    private static final Rect hitbox = new Rect();

    private WHUnits() {
    }

    public static void nearbyBullets(float x, float y, float width, float height, Cons<Bullet> cons) {
        BulletGrid.nearby(x, y, width, height, cons);
    }

    @SuppressWarnings("unchecked")
    public static void nearby(float x, float y, float width, float height, Cons<Unit> cons) {
        if (Groups.unit.isEmpty()) return;
        QuadTree<Unit> tree = Groups.unit.tree();
        intersect(tree, x, y, width, height, cons, null);
    }

    public static void nearby(Rect rect, Cons<Unit> cons) {
        nearby(rect.x, rect.y, rect.width, rect.height, cons);
    }

    @SuppressWarnings("unchecked")
    public static boolean nearbyCheck(float x, float y, float width, float height, Boolf<Unit> check) {
        if (Groups.unit.isEmpty()) return false;
        QuadTree<Unit> tree = Groups.unit.tree();
        return intersect(tree, x, y, width, height, null, check);
    }

    public static boolean nearbyCheck(Team team, float x, float y, float width, float height, Boolf<Unit> check) {
        var tree = team.data().unitTree;
        return tree != null && intersect(tree, x, y, width, height, null, check);
    }

    public static void nearby(@Nullable Team team, float x, float y, float width, float height, Cons<Unit> cons) {
        if (team == null) {
            nearbyEnemies(null, x, y, width, height, cons);
            return;
        }
        var tree = team.data().unitTree;
        if (tree != null) intersect(tree, x, y, width, height, cons, null);
    }

    public static void nearby(@Nullable Team team, float x, float y, float radius, Cons<Unit> cons) {
        nearby(team, x - radius, y - radius, radius * 2f, radius * 2f, unit -> {
            if (within(unit, x, y, radius)) cons.get(unit);
        });
    }

    public static void nearbyEnemies(@Nullable Team team, float x, float y, float width, float height, Cons<Unit> cons) {
        var teams = state.teams.present;
        for (int index = 0; index < teams.size; index++) {
            var other = teams.items[index];
            if (other.team == team || other.unitTree == null) continue;
            intersect(other.unitTree, x, y, width, height, cons, null);
        }
    }

    public static void nearbyEnemies(Team team, float x, float y, float radius, Cons<Unit> cons) {
        nearbyEnemies(team, x - radius, y - radius, radius * 2f, radius * 2f, unit -> {
            if (within(unit, x, y, radius)) cons.get(unit);
        });
    }

    public static void nearbyEnemies(Team team, Rect rect, Cons<Unit> cons) {
        nearbyEnemies(team, rect.x, rect.y, rect.width, rect.height, cons);
    }

    private static boolean intersect(QuadTree<Unit> tree, float x, float y, float width, float height, Cons<Unit> cons, Boolf<Unit> check) {
        if (tree.totalObjects == 0) return false;
        if (tree.getClass() != QuadTree.class || !tree.bounds.overlaps(x, y, width, height)) {
            if (check != null) return tree.intersect(x, y, width, height, check);
            tree.intersect(x, y, width, height, cons);
            return false;
        }
        return scan(tree, x, y, x + width, y + height, cons, check);
    }

    private static boolean scan(QuadTree<Unit> tree, float x, float y, float right, float top, Cons<Unit> cons, Boolf<Unit> check) {
        if (!tree.leaf) {
            // 已经和父节点相交，只需判断查询框跨过了哪条中线。
            Rect split = tree.topRight.bounds;
            if (top > split.y) {
                if (x < split.x && tree.topLeft.totalObjects > 0 && scan(tree.topLeft, x, y, right, top, cons, check))
                    return true;
                if (right > split.x && tree.topRight.totalObjects > 0 && scan(tree.topRight, x, y, right, top, cons, check))
                    return true;
            }
            if (y < split.y) {
                if (x < split.x && tree.botLeft.totalObjects > 0 && scan(tree.botLeft, x, y, right, top, cons, check))
                    return true;
                if (right > split.x && tree.botRight.totalObjects > 0 && scan(tree.botRight, x, y, right, top, cons, check))
                    return true;
            }
        }

        var objects = tree.objects;
        Object[] items = objects.items;
        for (int index = 0; index < objects.size; index++) {
            Unit unit = (Unit) items[index];
            if (!overlaps(unit, x, y, right, top)) continue;
            if (check == null) cons.get(unit);
            else if (check.get(unit)) return true;
        }
        return false;
    }

    private static boolean standard(Unit unit) {
        // 只认原版类本身，子类可能像 CMoonUnit 一样改过碰撞箱。
        var type = unit.getClass();
        if (type == UnitEntity.class || type == TankUnit.class) return true;
        // 混编时一次做完这几个比较，少走分支。
        return type == MechUnit.class | type == LegsUnit.class | type == PayloadUnit.class;
    }

    private static boolean within(Unit unit, float x, float y, float radius) {
        float range = radius + unit.hitSize / 2f;
        return standard(unit) ? Mathf.within(unit.x, unit.y, x, y, range) : unit.within(x, y, range);
    }

    private static boolean overlaps(Unit unit, float x, float y, float right, float top) {
        if (standard(unit)) {
            float size = unit.hitSize;
            float left = unit.x - size / 2f;
            if (!(left < right && left + size > x)) return false;
            float bottom = unit.y - size / 2f;
            return bottom < top && bottom + size > y;
        }
        unit.hitbox(hitbox);
        return hitbox.x < right && hitbox.x + hitbox.width > x && hitbox.y < top && hitbox.y + hitbox.height > y;
    }
}

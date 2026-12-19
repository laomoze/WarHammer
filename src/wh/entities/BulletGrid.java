package wh.entities;

import arc.Events;
import arc.func.Boolf;
import arc.func.Cons;
import arc.math.Mathf;
import arc.math.geom.Point2;
import arc.math.geom.QuadTree;
import arc.math.geom.Rect;
import arc.struct.Seq;
import arc.util.Nullable;
import arc.util.pooling.Pool;
import arc.util.pooling.Pools;
import mindustry.game.EventType.ResetEvent;
import mindustry.game.EventType.WorldLoadEvent;
import mindustry.gen.Bullet;
import mindustry.gen.Groups;

import java.util.Arrays;

import static mindustry.Vars.state;

/**
 * 子弹查询共用原版四叉树，密集的建筑护盾按格复用候选子弹。
 */
public final class BulletGrid {
    private static final int size = 64, maxWidth = 32, minQueries = 8, maxBullets = 256;
    private static final int sampleInterval = 16;
    private static final Cell[] cells = new Cell[512];
    private static final Pool<Closest> closestPool = Pools.get(Closest.class, Closest::new);
    private static final Rect box = new Rect();
    private static long gridUntil;

    static {
        Events.on(ResetEvent.class, event -> clear());
        Events.on(WorldLoadEvent.class, event -> clear());
    }

    private BulletGrid() {
    }

    private static void clear() {
        Arrays.fill(cells, null);
        gridUntil = 1;
    }

    @SuppressWarnings("unchecked")
    public static void nearby(float x, float y, float width, float height, Cons<Bullet> cons) {
        if (Groups.bullet.isEmpty()) return;
        QuadTree<Bullet> tree = Groups.bullet.tree();
        if (tree.totalObjects == 0) return;
        if (tree.getClass() != QuadTree.class || !tree.bounds.overlaps(x, y, width, height)) {
            tree.intersect(x, y, width, height, cons);
            return;
        }
        scan(tree, x, y, x + width, y + height, cons);
    }

    private static void scan(QuadTree<Bullet> tree, float x, float y, float right, float top, Cons<Bullet> cons) {
        if (!tree.leaf) {
            Rect split = tree.topRight.bounds;
            if (top > split.y) {
                if (x < split.x && tree.topLeft.totalObjects > 0) scan(tree.topLeft, x, y, right, top, cons);
                if (right > split.x && tree.topRight.totalObjects > 0) scan(tree.topRight, x, y, right, top, cons);
            }
            if (y < split.y) {
                if (x < split.x && tree.botLeft.totalObjects > 0) scan(tree.botLeft, x, y, right, top, cons);
                if (right > split.x && tree.botRight.totalObjects > 0) scan(tree.botRight, x, y, right, top, cons);
            }
        }

        var objects = tree.objects;
        Object[] items = objects.items;
        for (int index = 0; index < objects.size; index++) {
            Bullet bullet = (Bullet) items[index];
            if (overlaps(bullet, x, y, right, top)) cons.get(bullet);
        }
    }

    private static boolean overlaps(Bullet bullet, float x, float y, float right, float top) {
        if (bullet.getClass() == Bullet.class) {
            float size = bullet.hitSize;
            float left = bullet.x - size / 2f;
            if (!(left < right && left + size > x)) return false;
            float bottom = bullet.y - size / 2f;
            return bottom < top && bottom + size > y;
        }
        bullet.hitbox(box);
        return box.x < right && box.x + box.width > x && box.y < top && box.y + box.height > y;
    }

    public static @Nullable Bullet closest(float x, float y, float range, Boolf<Bullet> filter) {
        Closest closest = closestPool.obtain();
        closest.x = x;
        closest.y = y;
        closest.best = Float.MAX_VALUE;
        closest.filter = filter;
        try {
            nearby(x - range, y - range, range * 2f, range * 2f, closest);
            return closest.result;
        } finally {
            closest.result = null;
            closest.filter = null;
            closestPool.free(closest);
        }
    }

    private static class Closest implements Cons<Bullet> {
        float x, y, best;
        Boolf<Bullet> filter;
        Bullet result;

        @Override
        public void get(Bullet bullet) {
            float distance = bullet.dst2(x, y);
            // 和 Seq.min 一样，距离相同时取后一个。
            if (distance <= best && filter.get(bullet)) {
                best = distance;
                result = bullet;
            }
        }
    }

    /**
     * 只用于建筑更新时不会移动子弹的护盾。
     */
    @SuppressWarnings("unchecked")
    public static void nearbyShield(float x, float y, float width, float height, Cons<Bullet> cons) {
        if (width > maxWidth || height > maxWidth) {
            nearby(x, y, width, height, cons);
            return;
        }
        if (Groups.bullet.isEmpty()) return;
        QuadTree<Bullet> tree = Groups.bullet.tree();
        // 没有密集护盾时，每 16 帧才统计一次。
        if (tree.totalObjects < 256 || state == null || (state.updateId > gridUntil && state.updateId % sampleInterval != 0) ||
                width <= 0f || height <= 0f || tree.getClass() != QuadTree.class ||
                !tree.bounds.overlaps(x, y, width, height)) {
            tree.intersect(x, y, width, height, cons);
            return;
        }

        int col = Mathf.floor(x / size), row = Mathf.floor(y / size);
        int slot = (Point2.pack(col, row) * 0x9E3779B9) >>> 23;
        Cell cell = cells[slot];
        if (cell == null) cells[slot] = cell = new Cell();
        if (cell.reading) {
            nearby(x, y, width, height, cons);
            return;
        }
        boolean same = cell.tree == tree && cell.col == col && cell.row == row;
        if (!same || cell.tick != state.updateId) {
            // 只在上一帧查得多的格子上建索引。
            if (!same) cell.retry = 0;
            cell.active = same && cell.tick + 1 == state.updateId && cell.queries >= minQueries && state.updateId >= cell.retry;
            cell.queries = 0;
            cell.tree = tree;
            cell.tick = state.updateId;
            cell.col = col;
            cell.row = row;
            cell.bullets.clear();
            cell.bounds.clear();
            if (cell.active) {
                cell.collect(tree, col * size, row * size);
                // 候选太多时，直接查树更省，过一会儿再试。
                if (cell.bullets.size >= maxBullets) {
                    cell.active = false;
                    cell.retry = state.updateId + sampleInterval;
                }
            }
        }
        if (++cell.queries == minQueries && state.updateId >= cell.retry) gridUntil = state.updateId + 1;
        if (!cell.active) {
            scan(tree, x, y, x + width, y + height, cons);
            return;
        }

        if (cell.bullets.isEmpty()) return;
        cell.reading = true;
        try {
            for (int index = 0; index < cell.bullets.size; index++) {
                Bullet bullet = cell.bullets.items[index];
                if (overlaps(bullet, x, y, x + width, y + height) && cell.bounds.items[index].overlaps(x, y, width, height))
                    cons.get(bullet);
            }
        } finally {
            cell.reading = false;
        }
    }

    private static class Cell {
        final Seq<Bullet> bullets = new Seq<>(Bullet.class);
        final Seq<Rect> bounds = new Seq<>(Rect.class);
        QuadTree<Bullet> tree;
        long tick, retry;
        int col, row, queries;
        boolean active, reading;

        void collect(QuadTree<Bullet> node, float x, float y) {
            // 按查询框左下角分格，右边和上边也要留出完整查询宽度。
            if (bullets.size >= maxBullets || node.totalObjects == 0 || !node.bounds.overlaps(x, y, size + maxWidth, size + maxWidth))
                return;
            if (!node.leaf) {
                collect(node.topLeft, x, y);
                collect(node.topRight, x, y);
                collect(node.botLeft, x, y);
                collect(node.botRight, x, y);
            }
            for (int index = 0; index < node.objects.size && bullets.size < maxBullets; index++) {
                Bullet bullet = node.objects.get(index);
                if (overlaps(bullet, x, y, x + size + maxWidth, y + size + maxWidth)) {
                    bullets.add(bullet);
                    bounds.add(node.bounds);
                }
            }
        }
    }
}

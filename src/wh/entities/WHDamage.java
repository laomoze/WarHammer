//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package wh.entities;

import arc.func.Boolf;
import arc.func.Cons;
import arc.math.Mathf;
import arc.math.geom.Geometry;
import arc.math.geom.Intersector;
import arc.math.geom.Rect;
import arc.math.geom.Vec2;
import arc.struct.IntSet;
import arc.util.Tmp;
import arc.util.pooling.Pool;
import arc.util.pooling.Pools;
import mindustry.Vars;
import mindustry.ai.types.MissileAI;
import mindustry.core.World;
import mindustry.entities.Damage;
import mindustry.entities.Effect;
import mindustry.entities.Units;
import mindustry.game.Team;
import mindustry.gen.*;
import mindustry.world.Tile;
import wh.util.struct.FloatSeqF;
import wh.util.struct.SeqF;

import static mindustry.Vars.tilesize;
import static mindustry.Vars.world;

public final class WHDamage {
    private static final Rect rect = new Rect();
    private static final Rect hitrect = new Rect();
    private static final Vec2 tr = new Vec2();
    private static final Vec2 seg1 = new Vec2();
    private static final Vec2 seg2 = new Vec2();
    private static final IntSet collidedBlocks = new IntSet();
    private static final SeqF<Damage.Collided> collided = new SeqF<>();
    private static final Pool<Damage.Collided> collidePool = Pools.get(Damage.Collided.class, Damage.Collided::new);
    private static final FloatSeqF distances = new FloatSeqF();
    private static Tile furthest;

    private static Building tmpBuilding;
    private static Unit tmpUnit;
    private static float tmpFloat;
    private static boolean check;

    private WHDamage() {
    }

    public static void trueEachBlock(float wx, float wy, float range, Cons<Building> cons) {
        int tx = World.toTile(wx), ty = World.toTile(wy);
        // 索引按建筑半径筛选，留出方形建筑的角，再检查最近的占地格。
        float pad = Vars.maxBlockSize * tilesize * (Mathf.sqrt2 - 1f) / 2f;
        Vars.indexer.allBuildings(wx, wy, range + pad, build -> {
            int left = build.tileX() + build.block.sizeOffset;
            int bottom = build.tileY() + build.block.sizeOffset;
            int x = Mathf.clamp(tx, left, left + build.block.size - 1);
            int y = Mathf.clamp(ty, bottom, bottom + build.block.size - 1);
            if (Mathf.within(x * tilesize, y * tilesize, wx, wy, range)) cons.get(build);
        });
    }

    public static void allNearbyEnemies(Team team, float x, float y, float radius, Cons<Healthc> cons) {
        WHUnits.nearbyEnemies(team, x, y, radius, unit -> {
            if (!unit.dead) cons.get(unit);
        });
        trueEachBlock(x, y, radius, build -> {
            if (build.team != team && !build.dead && build.block != null) cons.get(build);
        });
    }

    public static boolean checkForTargets(Team team, float x, float y, float radius) {
        if (WHUnits.nearbyCheck(x - radius, y - radius, radius * 2f, radius * 2f, unit ->
                unit.team != team && !unit.dead && unit.within(x, y, radius + unit.hitSize / 2f))) return true;

        check = false;
        trueEachBlock(x, y, radius, build -> {
            if (build.team != team && !build.dead && build.block != null) check = true;
        });
        return check;
    }

    public static Teamc bestTarget(Team team, float cx, float cy, float x, float y, float range, Boolf<Unit> unitPred, Boolf<Building> tilePred, Units.Sortf sort) {
        if (team == Team.derelict) {
            return null;
        } else {
            Unit unit = findEnemyUnit(team, cx, cy, x, y, range, unitPred, sort);
            return (Teamc)(unit != null ? unit : findEnemyTile(team, cx, cy, x, y, range, tilePred));
        }
    }

    public static Unit findEnemyUnit(Team team, float cx, float cy, float x, float y, float range, Boolf<Unit> pred, Units.Sortf unitSort) {
        tmpUnit = null;
        tmpFloat = Float.NEGATIVE_INFINITY;
        WHUnits.nearbyEnemies(team, cx, cy, range, unit -> {
            if (unit.dead) return;
            float cost = unitSort.cost(unit, x, y);
            if (tmpFloat < cost && pred.get(unit)) {
                tmpUnit = unit;
                tmpFloat = cost;
            }
        });
        return tmpUnit;
    }

    public static Building findEnemyTile(Team team, float cx, float cy, float x, float y, float range, Boolf<Building> pred) {
        tmpBuilding = null;
        tmpFloat = 0.0F;
        trueEachBlock(cx, cy, range, (b) -> {
            if (b.team() != team && (b.team() != Team.derelict || Vars.state.rules.coreCapture) && pred.get(b)) {
                float dist = b.dst(x, y) - b.hitSize() / 2.0F;
                if (tmpBuilding == null || dist < tmpFloat && b.block.priority >= tmpBuilding.block.priority || b.block.priority > tmpBuilding.block.priority) {
                    tmpBuilding = b;
                    tmpFloat = dist;
                }
            }

        });
        return tmpBuilding;
    }

    public static void collideLine(Bullet hitter, Team team, Effect effect, float x, float y, float angle, float length, boolean large, boolean laser){
        if (hitter.damage <= 0f) return;
        if(laser) length = findLaserLength(hitter, angle, length);
        tr.trnsExact(angle, length);

        if(hitter.type.collidesGround){
            collidedBlocks.clear();
            seg1.set(x, y);
            seg2.set(seg1).add(tr);
            World.raycastEachWorld(x, y, seg2.x, seg2.y, (cx, cy) -> {
                for (int i = -1; i < Geometry.d4.length; i++) {
                    int tx = i < 0 ? cx : cx + Geometry.d4[i].x;
                    int ty = i < 0 ? cy : cy + Geometry.d4[i].y;
                    Tile tile = world.tile(tx, ty);
                    if (tile == null || tile.build == null) continue;
                    Building build = tile.build;
                    if (collidedBlocks.contains(build.pos())) continue;
                    if (i >= 0 && !large && !Intersector.intersectSegmentRectangle(seg1, seg2, tile.getBounds(Tmp.r1)))
                        continue;
                    collidedBlocks.add(build.pos());

                    float health = build.health;
                    if (build.team != team && build.collide(hitter)) {
                        build.collision(hitter);
                        hitter.type.hit(hitter, build.x, build.y);
                    }
                    if (hitter.type.testCollision(hitter, build)) {
                        hitter.type.hitTile(hitter, build, tx * tilesize, ty * tilesize, health, false);
                    }
                    if (hitter.damage <= 0f) return true;
                }
                return false;
            });
        }
        if (hitter.damage > 0f) collideUnits(hitter, team, effect, x, y, false, -1);
    }

    public static void missileCollideLine(Bullet hitter, Team team, Effect effect, float x, float y, float angle, float length, boolean large, boolean laser, int pierceCap) {
        if (hitter.damage <= 0f) return;
        if (pierceCap > 0) {
            length = findPierceLength(hitter, pierceCap, length);
        } else if (laser) {
            length = Damage.findLaserLength(hitter, length);
        }
        tr.trnsExact(angle, length);
        collideUnits(hitter, team, effect, x, y, true, pierceCap);
    }

    private static void collideUnits(Bullet hitter, Team team, Effect effect, float x, float y, boolean missiles, int pierceCap) {
        float x2 = x + tr.x, y2 = y + tr.y;
        rect.setPosition(x, y).setSize(tr.x, tr.y).normalize().grow(6f);
        WHUnits.nearbyEnemies(team, rect, unit -> {
            if (missiles && (!(unit.controller() instanceof MissileAI) || !unit.hittable())) return;
            if (!unit.checkTarget(hitter.type.collidesAir, hitter.type.collidesGround)) return;
            unit.hitbox(hitrect);
            Vec2 point = Geometry.raycastRect(x, y, x2, y2, hitrect.grow(6f));
            if (point != null) collided.add(collidePool.obtain().set(point.x, point.y, unit));
        });

        // 普通射线按单位中心排序，拦截导弹按接触点排序。
        if (collided.size > 1) collided.sort(hit -> missiles ? hitter.dst2(hit.x, hit.y) : hit.target.dst2(hitter));
        int count = pierceCap > 0 ? Math.min(pierceCap, collided.size) : collided.size;
        for (int i = 0; i < count && hitter.damage > 0f; i++) {
            Damage.Collided hit = collided.get(i);
            Unit unit = (Unit) hit.target;
            effect.at(hit.x, hit.y);
            unit.collision(hitter, hit.x, hit.y);
            hitter.collision(unit, hit.x, hit.y);
        }
        collidePool.freeAll(collided);
        collided.clear();
    }

    public static float findLaserLength(float x, float y, float angle, Team team, float length) {
        Tmp.v1.trns(angle, length);
        furthest = null;
        boolean found = World.raycast(World.toTile(x), World.toTile(y), World.toTile(x + Tmp.v1.x), World.toTile(y + Tmp.v1.y), (tx, ty) -> {
            return (furthest = Vars.world.tile(tx, ty)) != null && furthest.team() != team && furthest.block().absorbLasers;
        });
        return found && furthest != null ? Math.max(6.0F, Mathf.dst(x, y, furthest.worldx(), furthest.worldy())) : length;
    }

    public static float findLaserLength(Bullet b, float angle, float length){
        Tmp.v1.trnsExact(angle, length);

        furthest = null;

        boolean found = World.raycast(b.tileX(), b.tileY(), World.toTile(b.x + Tmp.v1.x), World.toTile(b.y + Tmp.v1.y),
                (x, y) -> (furthest = world.tile(x, y)) != null && furthest.team() != b.team && furthest.block().absorbLasers);

        return found && furthest != null ? Math.max(6f, b.dst(furthest.worldx(), furthest.worldy())) : length;
    }

    public static float findPierceLength(Bullet b, int pierceCap, float length) {
        if (pierceCap <= 0 && !b.type.laserAbsorb) return length;
        tr.trnsExact(b.rotation(), length);
        tmpFloat = Float.POSITIVE_INFINITY;
        distances.clear();
        World.raycast(b.tileX(), b.tileY(), World.toTile(b.x + tr.x), World.toTile(b.y + tr.y), (x, y) -> {
            Building build = world.build(x, y);
            if (build == null || build.team == b.team || !build.collide(b) || !b.checkUnderBuild(build, x * tilesize, y * tilesize))
                return false;
            boolean absorb = b.type.laserAbsorb && build.absorbLasers();
            if (pierceCap > 0 || absorb) {
                float dst = b.dst(x * tilesize, y * tilesize) - tilesize;
                if (pierceCap > 0) distances.add(dst);
                if (absorb) tmpFloat = dst;
            }
            return absorb;
        });
        if (pierceCap <= 0) return Math.min(length, tmpFloat);

        rect.setPosition(b.x, b.y).setSize(tr.x, tr.y).normalize().grow(3f);
        WHUnits.nearbyEnemies(b.team, rect, unit -> {
            if (!unit.checkTarget(b.type.collidesAir, b.type.collidesGround) || !unit.hittable()) return;
            unit.hitbox(hitrect);
            if (Intersector.intersectSegmentRectangle(b.x, b.y, b.x + tr.x, b.y + tr.y, hitrect)) {
                distances.add(b.dst(unit) - unit.hitSize());
            }
        });
        if (distances.size < pierceCap) return Math.min(length, tmpFloat);
        return Math.min(Math.max(6f, distances.selectRanked(pierceCap)), tmpFloat);
    }
}

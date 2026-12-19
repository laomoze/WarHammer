package wh.entities;

import arc.func.Cons;
import arc.graphics.Color;
import arc.math.Angles;
import arc.math.Mathf;
import arc.math.Rand;
import arc.math.geom.Geometry.Raycaster;
import arc.struct.FloatSeq;
import arc.struct.IntSet;
import arc.util.pooling.Pool;
import arc.util.pooling.Pools;
import mindustry.content.Bullets;
import mindustry.core.World;
import mindustry.entities.bullet.BulletType;
import mindustry.game.Team;
import mindustry.gen.Building;
import mindustry.gen.Bullet;
import mindustry.gen.Unit;
import wh.content.WHFx;
import wh.util.struct.FloatSeqF;

import static mindustry.Vars.tilesize;
import static mindustry.Vars.world;

public final class WHLightning {
    private static final Pool<WHLightning> pool = Pools.get(WHLightning.class, WHLightning::new);
    private static final int maxChain = 8;
    private static final float hitRange = 30f;
    private static int lastSeed;

    private final Rand random = new Rand();
    private final IntSet hit = new IntSet(maxChain);
    private Team team;
    private BulletType type;
    private Unit furthest;
    private float startX, startY, maxDst;
    private int blockX, blockY;

    private final Cons<Unit> findTarget = unit -> {
        if (hit.contains(unit.id) || (type != null && !unit.checkTarget(type.collidesAir, type.collidesGround))) return;
        float dst = unit.dst2(startX, startY);
        if (furthest == null || dst > maxDst) {
            furthest = unit;
            maxDst = dst;
        }
    };

    private final Raycaster insulated = (tx, ty) -> {
        Building build = world.build(tx, ty);
        if (build == null || build.team == team || !build.isInsulated()) return false;
        blockX = tx;
        blockY = ty;
        return true;
    };

    private WHLightning() {
    }

    public static void create(BulletType bulletCreated, Team team, Color color, float damage, float x, float y, float targetAngle, int length) {
        pool.obtain().createLightningInternal(null, bulletCreated, team, color, damage, x, y, targetAngle, length);
    }

    public static void create(Team team, Color color, float damage, float x, float y, float targetAngle, int length) {
        create(Bullets.damageLightning, team, color, damage, x, y, targetAngle, length);
    }

    public static void create(Bullet bullet, Color color, float damage, float x, float y, float targetAngle, int length) {
        BulletType hitCreate = bullet.type.lightningType == null ? Bullets.damageLightning : bullet.type.lightningType;
        pool.obtain().createLightningInternal(bullet.type, hitCreate, bullet.team, color, damage * bullet.damageMultiplier(), x, y, targetAngle, length);
    }

    private void createLightningInternal(BulletType type, BulletType hitCreate, Team team, Color color, float damage, float x, float y, float rotation, int length) {
        this.team = team;
        this.type = type;
        random.setSeed(lastSeed++);
        hit.clear();
        int steps = length / 2;
        int pierceCap = type == null ? -1 : type.pierceCap;
        FloatSeq lines = steps > 0 && WHFx.lightningBolt.shouldCreate() ? new FloatSeqF(steps * 2) : null;
        int fromX = 0, fromY = 0;

        for (int i = 0; i < steps; i++) {
            hitCreate.create(null, team, x, y, rotation, damage, 1f, 1f, null);

            float px = x + Mathf.range(3f), py = y + Mathf.range(3f);
            int tx = World.toTile(px), ty = World.toTile(py);
            if (i > 0 && World.raycast(fromX, fromY, tx, ty, insulated)) {
                if (lines != null) lines.add(blockX * tilesize, blockY * tilesize);
                break;
            }
            if (lines != null) lines.add(px, py);
            fromX = tx;
            fromY = ty;
            if (pierceCap > 0 && hit.size >= pierceCap) break;
            if (lines == null && i == steps - 1) break;

            furthest = null;
            if (hit.size < maxChain) {
                startX = x;
                startY = y;
                WHUnits.nearbyEnemies(team, x - hitRange / 2f, y - hitRange / 2f, hitRange, hitRange, findTarget);
            }

            if (furthest != null && furthest.within(x, y, hitRange * 2f)) {
                hit.add(furthest.id);
                x = furthest.x;
                y = furthest.y;
            } else {
                rotation += random.range(20f);
                x += Angles.trnsx(rotation, hitRange / 2f);
                y += Angles.trnsy(rotation, hitRange / 2f);
            }
        }

        if (lines != null) WHFx.lightningBolt.at(x, y, rotation, color, lines);
        furthest = null;
        this.type = null;
        pool.free(this);
    }
}

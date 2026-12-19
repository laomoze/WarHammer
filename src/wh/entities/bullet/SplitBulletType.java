package wh.entities.bullet;

import arc.math.Angles;
import arc.math.Mathf;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.entities.Effect;
import mindustry.entities.bullet.BulletType;
import mindustry.entities.effect.MultiEffect;
import mindustry.gen.Bullet;
import wh.content.WHFx;

import static mindustry.Vars.headless;

public class SplitBulletType extends StrikeRound {
    private static final Effect clusterEffect = new MultiEffect(
            WHFx.hitSpark(25f, null, 7, 24f, 1.2f, 6f), Fx.unitWreck);

    public float splitTime = 0.55f;
    public Effect splitEffect = Fx.shootSmokeMissile;

    public SplitBulletType(float speed, float damage, String sprite) {
        super(speed, damage, sprite);
    }

    @Override
    public void update(Bullet bullet) {
        super.update(bullet);
        if (!canSplit(bullet, bullet.fin(), splitTime)) return;

        splitEffect.at(bullet.x, bullet.y, bullet.rotation(), effectTint(bullet, hitColor));
        if (fragBullet instanceof BallisticFlight) {
            splitCluster(bullet, bullet.aimX, bullet.aimY, 0f, splashDamageRadius,
                    bullet.lifetime * bullet.fout());
        } else {
            createFrags(bullet, bullet.x, bullet.y);
            finishSplit(bullet);
        }
    }

    static boolean canSplit(Bullet bullet, float progress, float splitTime) {
        return bullet.frags == 0 && bullet.type.fragBullet != null && bullet.type.fragBullets > 0 && progress >= splitTime;
    }

    static void splitCluster(Bullet bullet, float targetX, float targetY, float height, float spread, float remaining) {
        spawnCluster(bullet, targetX, targetY, height, spread, Math.max(20f, remaining));
        if (!headless) {
            BallisticFlight.drawPosition(bullet, Tmp.v5);
            clusterEffect.at(Tmp.v5.x, Tmp.v5.y, bullet.rotation(), tint(bullet));
        }
        finishSplit(bullet);
    }

    static void spawnCluster(Bullet bullet, float targetX, float targetY, float height, float spread, float duration) {
        BulletType type = bullet.type, frag = type.fragBullet;
        int count = type.fragBullets;
        float damageScale = bullet.damage / Math.max(0.0001f, type.damage * bullet.damageMultiplier());
        float arc = height > 0f ? 0f : ((BallisticFlight) frag).arcHeight();
        boolean mortar = type instanceof MatalosShell;

        bullet.frags++;
        for (int i = 0; i < count; i++) {
            float angle = bullet.rotation(), radius = 0f, lifeScale;
            if (mortar) {
                // 一发落在中心，其余分区散开。飞行时间只影响速度，不改变落点。
                long seed = bullet.id * 31L + i;
                if (i > 0) {
                    angle += (i + Mathf.randomSeed(seed, -0.18f, 0.18f)) * 360f / (count - 1);
                    radius = spread * Mathf.randomSeed(seed + 11L, 0.76f, 1f);
                }
                float speed = Mathf.randomSeed(seed + 23L, type.fragVelocityMin, type.fragVelocityMax);
                lifeScale = duration / (frag.lifetime * speed);
            } else {
                angle += i * 137.5f;
                if (i > 0) radius = spread * Mathf.sqrt(i / (float) (count - 1));
                lifeScale = duration * (0.88f + i * 0.045f) / frag.lifetime;
            }
            float x = Mathf.clamp(targetX + Angles.trnsx(angle, radius), 0f, Vars.world.unitWidth() - Vars.tilesize);
            float y = Mathf.clamp(targetY + Angles.trnsy(angle, radius), 0f, Vars.world.unitHeight() - Vars.tilesize);
            var flight = new BallisticFlight.Flight(bullet.x, bullet.y, x, y, height, arc);
            if (bullet.mover instanceof BallisticFlight.Flight parent && parent.lift != null) {
                // 分裂弹接着母弹的下落速度飞，不在半空重新起步。
                flight.lift = parent.lift;
                float fallSpeed = 4f * parent.apex * (1f - 2f * parent.progress) / bullet.lifetime;
                flight.startSlope = fallSpeed * lifeScale * frag.lifetime;
            }
            frag.create(bullet.owner, bullet.shooter, bullet.team, bullet.x, bullet.y, angle,
                    frag.damage * damageScale, 1f, lifeScale, null, flight, x, y, null);
        }

    }

    private static void finishSplit(Bullet bullet) {
        bullet.hit = true;
        bullet.remove();
    }
}

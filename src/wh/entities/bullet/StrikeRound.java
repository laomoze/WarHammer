package wh.entities.bullet;

import arc.graphics.Color;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.content.Fx;
import mindustry.entities.Units;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import mindustry.gen.Teamc;
import mindustry.graphics.Drawf;

public class StrikeRound extends RaidBullet {
    public Interp motionInterp = Interp.linear;

    public StrikeRound(float speed, float damage, String sprite) {
        super(speed, damage, sprite);
        useVanillaSplash = true;
        critChance = 0f;
        teamColor = true;
        lifetime = 60f;
        keepVelocity = false;
        collides = collidesTiles = collideFloor = collidesAir = false;
        fragOnAbsorb = false;
        scaledSplashDamage = true;
        splashDamagePierce = false;
        despawnEffect = Fx.none;
        hitShake = despawnShake = 0f;
        trailLength = 24;
        trailWidth = 3.6f;
        trailInterval = 2f;
        trailEffect = Fx.disperseTrail;
        trailRotation = true;
        trailInterp = progress -> 0.8f;
    }

    static Color tint(Bullet bullet) {
        return Tmp.c4.set(bullet.team.color).lerp(Color.white, 0.3f);
    }

    // 父类从弹种读取颜色和溅射伤害，只在本次命中时传入覆盖值。
    static void hitWithShotValues(Bullet bullet, float shotSplash, Color color, Runnable parentHit) {
        BulletType type = bullet.type;
        if (bullet.absorbed) return;
        Color hitColor = type.hitColor;
        float splashDamage = type.splashDamage;
        type.hitColor = color.cpy();
        // 父类会再乘一次伤害倍率。
        float multiplier = bullet.damageMultiplier();
        type.splashDamage = multiplier > 0f ? shotSplash / multiplier : 0f;
        try {
            parentHit.run();
        } finally {
            type.hitColor = hitColor;
            type.splashDamage = splashDamage;
        }
    }

    @Override
    public void hit(Bullet bullet, float x, float y) {
        hit(bullet, x, y, true);
    }

    @Override
    public void init(Bullet bullet) {
        super.init(bullet);
        if (bullet.aimX < 0f && bullet.aimY < 0f) {
            bullet.aimX = bullet.x + bullet.vel.x * bullet.lifetime;
            bullet.aimY = bullet.y + bullet.vel.y * bullet.lifetime;
        }
        bullet.vel.setZero();
    }

    @Override
    public void update(Bullet bullet) {
        if (!(bullet.mover instanceof BallisticFlight.Flight)) {
            float progress = motionInterp.apply(Math.min(1f, (bullet.time + Time.delta) / bullet.lifetime));
            bullet.set(Mathf.lerp(bullet.originX, bullet.aimX, progress), Mathf.lerp(bullet.originY, bullet.aimY, progress));
        }
        super.update(bullet);
    }

    @Override
    public void hit(Bullet bullet, float x, float y, boolean direct) {
        hitWithShotValues(bullet, bullet.damage, effectTint(bullet, hitColor), () -> super.hit(bullet, x, y, direct));
    }

    @Override
    public void createFrags(Bullet bullet, float x, float y) {
        if (fragBullet == null || bullet.frags > 0 || (bullet.absorbed && !fragOnAbsorb)) return;
        super.createFrags(bullet, x, y);
    }

    public static class Missile extends CritMissileBulletType {
        public float splitTime = 0.68f;
        public float clusterRadius = 48f;

        public Missile(float speed, float damage, String sprite) {
            super(speed, damage, sprite);
            useVanillaSplash = true;
            critChance = 0f;
            drawTeamColor = true;
            lifetime = 60f;
            keepVelocity = false;
            collides = collidesTiles = collideFloor = collidesAir = false;
            reflectable = false;
            despawnHit = true;
            despawnEffect = Fx.none;
            fragOnAbsorb = false;
            scaledSplashDamage = true;
            trailLength = 22;
            trailWidth = 2.2f;
            trailEffect = Fx.missileTrailShort;
            trailInterval = 4f;
            trailRotation = false;
            trailParam = 3f;
            homingPower = 0.075f;
            homingRange = 24f;
            homingDelay = 8f;
            flameLength = 21f;
            flameWidth = 3.5f;
            lengthOffset = 9f;
            lengthInterp = Interp.one;
        }

        @Override
        public void init(Bullet bullet) {
            super.init(bullet);
            bullet.aimX = bullet.x + bullet.vel.x * bullet.lifetime;
            bullet.aimY = bullet.y + bullet.vel.y * bullet.lifetime;
            bullet.vel.rotate(14f);
            bullet.lifetime *= 1.12f;
        }

        @Override
        public void updateHoming(Bullet bullet) {
            if (bullet.time < homingDelay) return;
            float aimX = bullet.aimX, aimY = bullet.aimY;
            Teamc target = Units.closestTarget(bullet.team, aimX, aimY, homingRange,
                    unit -> !unit.isFlying() && unit.within(aimX, aimY, homingRange),
                    build -> build.within(aimX, aimY, homingRange));
            float x = target == null ? aimX : target.x();
            float y = target == null ? aimY : target.y();
            bullet.vel.setAngle(Angles.moveToward(bullet.rotation(), bullet.angleTo(x, y), homingPower * 50f * Time.delta));
            if (bullet.within(x, y, bullet.vel.len() * Time.delta + 2f)) {
                bullet.set(x, y);
                bullet.vel.setZero();
                bullet.time = bullet.lifetime;
            }
        }

        @Override
        public void update(Bullet bullet) {
            if (fragBullet instanceof BallisticFlight && SplitBulletType.canSplit(bullet, bullet.fin(), splitTime)) {
                SplitBulletType.splitCluster(bullet, bullet.aimX, bullet.aimY, 0f, clusterRadius, bullet.lifetime * bullet.fout());
                return;
            }
            super.update(bullet);
        }

        @Override
        protected void drawBody(Bullet bullet) {
            drawTrail(bullet);
            RaidBullet.drawBody(this, bullet, bullet.x, bullet.y, bullet.rotation(), 1f, true);
        }

        @Override
        public void drawLight(Bullet bullet) {
            drawTintedLight(bullet);
        }

        @Override
        public void hit(Bullet bullet, float x, float y) {
            hit(bullet, x, y, true);
        }

        @Override
        public void hit(Bullet bullet, float x, float y, boolean direct) {
            hitWithShotValues(bullet, bullet.damage, tint(bullet), () -> super.hit(bullet, x, y, direct));
        }

        @Override
        public void removed(Bullet bullet) {
            fadeTrail(bullet, tint(bullet));
            super.removed(bullet);
        }
    }

    public static class Plasma extends MultiTrailBulletType {
        public Plasma(float speed, float damage, String sprite) {
            super(speed, damage, sprite);
        }

        @Override
        public void draw(Bullet bullet) {
            drawTrail(bullet);
            RaidBullet.drawBody(this, bullet, bullet.x, bullet.y, bullet.rotation(), 1f, teamColor);
        }

        @Override
        public void drawLight(Bullet bullet) {
            Drawf.light(bullet, lightRadius, effectTint(bullet, lightColor), lightOpacity);
        }

        @Override
        public void hit(Bullet bullet, float x, float y, boolean direct) {
            hitWithShotValues(bullet, bullet.damage, effectTint(bullet, hitColor), () -> super.hit(bullet, x, y, direct));
        }

        @Override
        public void removed(Bullet bullet) {
            fadeTrail(bullet, effectTint(bullet, trailColor));
            super.removed(bullet);
        }
    }

    public static class Demolition extends TrailFadeBulletType {
        public Demolition(float speed, float damage, String sprite) {
            super(speed, damage, sprite);
        }

        @Override
        public void draw(Bullet bullet) {
            drawTrail(bullet);
            RaidBullet.drawBody(this, bullet, bullet.x, bullet.y, bullet.rotation(), 1f, teamColor);
        }

        @Override
        public void drawLight(Bullet bullet) {
            Drawf.light(bullet, lightRadius, effectTint(bullet, lightColor), lightOpacity);
        }

        @Override
        public void hit(Bullet bullet, float x, float y, boolean direct) {
            hitWithShotValues(bullet, bullet.damage, effectTint(bullet, hitColor), () -> super.hit(bullet, x, y, direct));
        }

        @Override
        public void removed(Bullet bullet) {
            fadeTrail(bullet, effectTint(bullet, trailColor));
            super.removed(bullet);
        }
    }

    static void fadeTrail(Bullet bullet, Color color) {
        if (bullet.trail == null) return;
        Fx.trailFade.at(bullet.x, bullet.y, bullet.type.trailWidth, color, bullet.trail.copy());
        bullet.trail = null;
    }

    private static void drawTintedLight(Bullet bullet) {
        BulletType type = bullet.type;
        if (type.lightRadius > 0f && type.lightOpacity > 0f) {
            Drawf.light(bullet.x, bullet.y, type.lightRadius, tint(bullet), type.lightOpacity);
        }
    }
}

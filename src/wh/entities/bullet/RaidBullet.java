package wh.entities.bullet;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.math.Mathf;
import arc.util.Nullable;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.content.Fx;
import mindustry.entities.Effect;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.gen.Bullet;
import mindustry.gen.Sounds;
import mindustry.graphics.Drawf;
import wh.graphics.WHBulletBloom;
import wh.graphics.trail.TrailF;

import static mindustry.Vars.headless;

public class RaidBullet extends CritBulletType {
    public Boolean randomTrail = false;
    public Boolean teamColor = false;
    public Effect hitAccent = Fx.none;
    public Effect trailFadeEffect = Fx.trailFade;
    public float tracerRandRange = 10f;
    public float tracerUpdateInterval = 3f;

    public RaidBullet() {
        this(8f, 1f);
    }

    public RaidBullet(float speed, float damage) {
        this(speed, damage, "missile-large");
    }

    public RaidBullet(float speed, float damage, String sprite) {
        super(speed, damage, sprite);
        lifetime = 120f;

        splashDamageRadius = 80f;

        splashDamagePierce = true;
        collides = false;
        collidesGround = true;
        collideFloor = true;
        collidesAir = true;

        hittable = true;
        reflectable = false;
        absorbable = true;
        despawnHit = true;

        trailLength = 14;
        trailChance = 0.075f;
        trailParam = 6;
        drawSize = 120f;
        hitShake = despawnShake = 16f;

        shrinkX = shrinkY = 0;
        height = 75f;
        width = 20f;

        hitSound = Sounds.explosion;
    }

    @Override
    public @Nullable Bullet create(Bullet parent, float x, float y, float angle, float velocityScale, float lifetimeScale) {
        if (!(parent.type instanceof RaidBullet))
            return super.create(parent, x, y, angle, velocityScale, lifetimeScale);
        Object crit = parent.data == null ? Boolean.FALSE : parent.data;
        return create(parent.owner, parent.shooter, parent.team, x, y, angle, -1f, velocityScale, lifetimeScale, crit, null, -1f, -1f, null);
    }

    @Override
    public void updateTrailEffects(Bullet b) {
        if (trailChance > 0) {
            if (Mathf.chanceDelta(trailChance)) {
                trailEffect.at(b.x, b.y, trailRotation ? b.rotation() : trailParam, effectTint(b, trailColor));
            }
        }

        if (trailInterval > 0f) {
            if (b.timer(0, trailInterval)) {
                trailEffect.at(b.x, b.y, trailRotation ? b.rotation() : trailParam, effectTint(b, trailColor));
            }
        }
    }

    @Deprecated
    public void updateTrail(Bullet b) {
        if (!headless && trailLength > 0) {
            if (b.trail == null) {
                b.trail = new TrailF(trailLength);
            }
            b.trail.length = trailLength;
            if (randomTrail && b.timer(1, tracerUpdateInterval)) {
                b.trail.update(
                        b.x + Mathf.random(-tracerRandRange, tracerRandRange),
                        b.y + Mathf.random(-tracerRandRange, tracerRandRange),
                        trailInterp.apply(b.fin())
                );
            } else {
                b.trail.update(b.x, b.y, trailInterp.apply(b.fin()) * (1f + (trailSinMag > 0 ? Mathf.absin(Time.time, trailSinScl, trailSinMag) : 0f)));
            }
        }
    }

    protected Color effectTint(Bullet bullet, Color fallback) {
        return teamColor ? Tmp.c4.set(bullet.team.color).lerp(Color.white, 0.3f) : fallback;
    }

    @Override
    public void hit(Bullet bullet, float x, float y, boolean direct) {
        super.hit(bullet, x, y, direct);
        if (!headless && hitAccent != Fx.none) {
            hitAccent.at(x, y, bullet.rotation(), effectTint(bullet, hitColor));
        }
    }

    @Override
    public void drawTrail(Bullet bullet) {
        if (trailLength <= 0 || bullet.trail == null) return;
        float layer = Draw.z();
        Draw.z(layer - 0.0001f);
        bullet.trail.draw(effectTint(bullet, trailColor), trailWidth);
        Draw.z(layer);
    }

    @Override
    public void removed(Bullet bullet) {
        if (trailLength > 0 && bullet.trail != null && bullet.trail.size() > 0) {
            trailFadeEffect.at(bullet.x, bullet.y, trailWidth, effectTint(bullet, trailColor), bullet.trail.copy());
            bullet.trail = null;
        }
        super.removed(bullet);
    }

    @Override
    public void drawLight(Bullet bullet) {
        if (lightRadius > 0f && lightOpacity > 0f) {
            Drawf.light(bullet, lightRadius, effectTint(bullet, lightColor), lightOpacity);
        }
    }

    @Override
    public void draw(Bullet b) {
        drawTrail(b);
        drawShell(b, b.x, b.y, b.rotation());
        WHBulletBloom.body(this, b, teamColor ? b.team.color : backColor, WHBulletBloom.bodyIntensity);
        WHBulletBloom.trail(b, trailWidth, effectTint(b, trailColor));
    }

    protected void drawShell(Bullet b, float x, float y, float rotation) {
        drawBody(this, b, x, y, rotation, 1f, teamColor);
    }

    public static void drawBody(BasicBulletType type, Bullet b, float x, float y, float rotation, float scale, boolean teamColor) {
        float shrink = type.shrinkInterp.apply(b.fout());
        float height = type.height * ((1f - type.shrinkY) + type.shrinkY * shrink) * scale;
        float width = type.width * ((1f - type.shrinkX) + type.shrinkX * shrink) * scale;
        float offset = -90f + type.rotationOffset;
        if (type.spin != 0f) offset += Mathf.randomSeed(b.id, 360f) + b.time * type.spin;
        Color mix = Tmp.c1.set(type.mixColorFrom).lerp(type.mixColorTo, b.fin());
        Draw.mixcol(mix, mix.a);
        if (type.backRegion.found()) {
            Draw.color(teamColor ? b.team.color : type.backColor);
            Draw.rect(type.backRegion, x, y, width, height, rotation + offset);
        }
        Draw.color(teamColor ? Tmp.c2.set(b.team.color).lerp(Color.white, 0.65f) : type.frontColor);
        Draw.rect(type.frontRegion, x, y, width, height, rotation + offset);
        Draw.reset();
    }
}

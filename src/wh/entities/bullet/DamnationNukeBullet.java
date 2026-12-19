package wh.entities.bullet;

import arc.graphics.Color;
import mindustry.content.Fx;
import mindustry.content.StatusEffects;
import mindustry.entities.Damage;
import mindustry.entities.Effect;
import mindustry.entities.bullet.BulletType;
import mindustry.entities.effect.MultiEffect;
import mindustry.gen.Bullet;
import mindustry.gen.Sounds;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import wh.content.WHFx;
import wh.content.WHStatusEffects;
import wh.graphics.WHPal;

import static mindustry.Vars.tilesize;

public class DamnationNukeBullet extends BulletType {
    public final float waveInterval = 18f;
    public final int waveCount = 5;
    public float waveDamage = 5200f;
    public Effect waveEffect;

    public DamnationNukeBullet(Color tint) {
        speed = damage = lightOpacity = 0f;
        lifetime = (waveCount + 1) * waveInterval;
        collides = hittable = absorbable = keepVelocity = false;
        setDefaults = fragOnDespawn = fragOnAbsorb = false;
        despawnEffect = Fx.none;
        splashDamage = 52000f;
        splashDamageRadius = 36f * tilesize;
        status = WHStatusEffects.radiation;
        statusDuration = 900f;
        suppressionRange = splashDamageRadius;
        suppressionDuration = 480f;
        suppressColor = tint;
        hitColor = tint;
        hitShake = 27f;
        hitSound = Sounds.explosionTitan;
        hitSoundPitch = 0.69f;
        hitSoundPitchRange = 0.035f;
        float size = splashDamageRadius / 3f;
        hitEffect = WHFx.nuclearExplosion(size);
        waveEffect = WHFx.nuclearWave(splashDamageRadius);

        fragBullets = 16;
        fragSpread = 360f / fragBullets;
        fragRandomSpread = fragSpread * 0.78f;
        fragOffsetMin = 0f;
        fragOffsetMax = size * 0.06f;
        fragVelocityMin = 0.48f;
        fragVelocityMax = 1.12f;
        fragLifeMin = 0.44f;
        fragLifeMax = 1.15f;
        fragBullet = new CritBulletType(splashDamageRadius / 52f, 2200f, "shell") {{
            critMultiplier = 1.5f;
            keepVelocity = false;
            despawnHit = true;
            despawnEffect = Fx.none;
            trailRotation = true;
            trailInterval = 4f;
            trailEffect = WHFx.hitSparkAng(22f, null, Color.white, 6, 32f, 24f, 1.9f, 16f)
                    .baseRotation(180f).layer(Layer.bullet);
            bloomTrailIntensity = 0.32f;
            collides = collidesTiles = false;
            lifetime = 52f;
            backColor = trailColor = hitColor = lightColor = WHPal.ShootOrange;
            frontColor = WHPal.ShootOrangeLight;
            width = 10f;
            height = 17f;
            shrinkY = 0.35f;
            trailLength = 16;
            trailWidth = 3.6f;
            splashDamage = damage;
            splashDamageRadius = 10f * tilesize;
            status = WHStatusEffects.radiation;
            statusDuration = 240f;
            hitShake = 2.5f;
            hitSound = Sounds.explosionDull;
            hitSoundVolume = 0.32f;
            hitEffect = new MultiEffect(WHFx.fragImpact(splashDamageRadius, hitColor, frontColor),
                    WHFx.sharpBlast(18f, hitColor, frontColor, splashDamageRadius * 0.92f).layer(Layer.bullet),
                    WHFx.hitSpark(36f, frontColor, 24, splashDamageRadius * 1.5f, 2.3f, 23f).layer(layer),
                    WHFx.hitPoly(48f, Pal.stoneGray, Pal.darkishGray, 9, splashDamageRadius, 5f, 5, 90f).layer(Layer.blockOver),
                    WHFx.square(42f, hitColor, 10, splashDamageRadius * 1.35f, 3.5f).startDelay(5f).layer(layer));
        }};
    }

    @Override
    public void init(Bullet bullet) {
        super.init(bullet);
        hit(bullet);
        Damage.status(bullet.team, bullet.x, bullet.y, splashDamageRadius / 2f, StatusEffects.disarmed, 90f, collidesAir, collidesGround);
        waveEffect.at(bullet.x, bullet.y, 1.35f, hitColor);
        bullet.fdata = 1f;
    }

    @Override
    public void update(Bullet bullet) {
        while (bullet.fdata <= waveCount && bullet.time >= bullet.fdata * waveInterval) {
            float strength = 1f - (bullet.fdata - 1f) * 0.15f;
            waveEffect.at(bullet.x, bullet.y, strength, hitColor);
            Sounds.explosionDull.at(bullet.x, bullet.y, 0.72f + bullet.fdata * 0.04f, 0.85f * strength);
            Effect.shake(9f * strength, 10f, bullet);
            Damage.damage(bullet.team, bullet.x, bullet.y, splashDamageRadius, waveDamage * strength * bullet.damageMultiplier(),
                    splashDamagePierce, collidesAir, collidesGround, scaledSplashDamage, bullet, armorMultiplier);
            bullet.fdata++;
        }
    }
}

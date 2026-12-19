package wh.entities.bullet;

import arc.graphics.Color;
import arc.graphics.g2d.Fill;
import arc.math.Mathf;
import arc.util.Tmp;
import mindustry.entities.Effect;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.entities.bullet.BulletType;
import mindustry.entities.effect.MultiEffect;
import mindustry.gen.Bullet;
import mindustry.gen.Sounds;
import mindustry.graphics.Drawf;
import wh.content.WHFx;
import wh.graphics.WHPal;

import static wh.core.WarHammerMod.name;

public class IronShell extends CritBulletType {
    public int shieldHits = 100;
    public BulletType shardBullet;
    public int shards;
    public float shardSpread = 82f;

    public IronShell(float speed, float damage, Color tint) {
        super(speed, damage, name("pierce"));
        width = 32f;
        height = 76f;
        shrinkY = 0f;
        frontColor = tint.cpy().lerp(Color.white, 0.32f);
        hitSize = 12f;
        collidesAir = false;
        reflectable = false;
        critMultiplier = 1.15f;
        backColor = trailColor = lightColor = hitColor = tint;
        trailWidth = 5.5f;
        bloomTrailIntensity = 0.48f;
        trailLength = 16;
        trailRotation = true;
        trailInterval = 3f;
        trailEffect = WHFx.smokeTrail;
        lightRadius = 36f;
        lightOpacity = 0.28f;
        fragOffsetMin = hitSize;
        fragOffsetMax = width * 0.75f;
        fragVelocityMin = 0.5f;
        fragVelocityMax = 2f;
        fragLifeMin = 0.5f;
        fragOnDespawn = fragOnAbsorb = false;
        shellEffects(this, width, height);
        hitSound = Sounds.explosionArtilleryShockBig;
        hitShake = 11f;
    }

    public static void shellEffects(BasicBulletType shell, float width, float height) {
        Effect flash = new Effect(36f, 280f, effect -> {
            float fade = effect.fout();
            float length = shell.height * (1f + 0.7f * effect.finpow());
            float near = shell.width * 0.45f * fade, far = shell.width * (0.65f + 0.14f * effect.fin());
            float cos = Mathf.cosDeg(effect.rotation), sin = Mathf.sinDeg(effect.rotation);
            float endX = effect.x + cos * length, endY = effect.y + sin * length;
            float startColor = Tmp.c1.set(WHPal.ShootOrange).a(0.92f * fade).toFloatBits();
            float endColor = Tmp.c1.a(0f).toFloatBits();
            Fill.quad(effect.x - sin * near, effect.y + cos * near, startColor,
                    endX - sin * far, endY + cos * far, endColor,
                    endX + sin * far, endY - cos * far, endColor,
                    effect.x + sin * near, effect.y - cos * near, startColor);
            Drawf.light(effect.x, effect.y, length * 0.5f, WHPal.ShootOrange, 0.4f * fade);
        });
        shell.shootEffect = new MultiEffect(flash, WHFx.shoot3DWave(26f, WHPal.ShootOrange, width * 2.3f, 7f),
                WHFx.hitSparkAng(34f, WHPal.ShootOrange, WHPal.ShootOrangeLight, 18, height * 2f, 18f, 2f, 22f));
        shell.smokeEffect = WHFx.shellDust(56f, height * 0.64f, 18);
    }

    @Override
    public void hit(Bullet bullet) {
        hit(bullet, bullet.x, bullet.y);
    }

    @Override
    public void createFrags(Bullet bullet, float x, float y) {
        if (bullet.frags != 0 || bullet.absorbed) return;
        super.createFrags(bullet, x, y);
    }

    @Override
    public void despawned(Bullet bullet) {
        if (!bullet.absorbed && bullet.time >= bullet.lifetime) hit(bullet);
    }

    @Override
    public void removed(Bullet bullet) {
        super.removed(bullet);
        createShards(bullet, shardBullet, shards, shardSpread);
    }

    public static void createShards(Bullet bullet, BulletType shardBullet, int shards, float shardSpread) {
        if (bullet.frags != 0 || bullet.hit || shardBullet == null) return;
        for (int index = 0; index < shards; index++) {
            float angle = bullet.rotation() + Mathf.range(shardSpread / 2f);
            shardBullet.create(bullet, bullet.x, bullet.y, angle, Mathf.random(0.55f, 1f), Mathf.random(0.5f, 1f));
        }
    }
}

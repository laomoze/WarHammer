package wh.graphics;

import arc.graphics.Color;
import arc.graphics.g2d.TextureRegion;
import arc.math.Angles;
import arc.math.Mathf;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.entities.bullet.BulletType;
import mindustry.entities.bullet.ContinuousLaserBulletType;
import mindustry.entities.bullet.LaserBulletType;
import mindustry.entities.bullet.PointLaserBulletType;
import mindustry.gen.Bullet;
import wh.entities.bullet.MultiTrailBulletType;
import wh.entities.bullet.laser.DoomLaserBulletType;
import wh.entities.bullet.laser.LightingPointLaserBulletType;
import wh.entities.bullet.laser.PointLaserBeamBulletType;

/**
 * Explicit bloom helpers for mod BulletType.draw implementations.
 */
public final class WHBulletBloom {
    public static float bodyIntensity = 0.45f;
    public static float trailIntensity = 0.3f;
    public static float beamIntensity = 0.5f;
    public static float beamWidthScale = 0.35f;
    public static float flareIntensity = 0.08f;
    public static float flareLengthScale = 1.35f;
    public static float flareWidthScale = 0.12f;
    public static float flareMinPixels = 4f;

    private WHBulletBloom() {
    }

    /**
     * Call once at the end of a mod bullet's draw method.
     */
    public static void draw(BulletType type, Bullet bullet) {
        if (type == null || bullet == null || !enabled()) return;
        if (type instanceof MultiTrailBulletType) return;
        if (type instanceof DoomLaserBulletType doom) {
            laser(bullet, doom.currentLength(bullet), doom.width, doom.hitColor);
            trail(bullet, doom.width / 3.5f, doom.trailColor);
        } else if (type instanceof PointLaserBeamBulletType point &&
                bullet instanceof PointLaserBeamBulletType.PointLaserBeamBullet data) {
            beam(data.startX, data.startY,
                    data.startX + Angles.trnsx(bullet.rotation(), data.currentLength),
                    data.startY + Angles.trnsy(bullet.rotation(), data.currentLength),
                    point.width * beamWidthScale, point.hitColor, beamIntensity * bullet.fout());
        } else if (type instanceof LightingPointLaserBulletType point &&
                bullet instanceof LightingPointLaserBulletType.PLBullet data) {
            beam(bullet.x, bullet.y, Mathf.lerp(bullet.x, bullet.aimX, data.chargeTimer),
                    Mathf.lerp(bullet.y, bullet.aimY, data.chargeTimer), point.width * beamWidthScale,
                    point.hitColor, beamIntensity * bullet.fout());
        } else if (type instanceof PointLaserBulletType point) {
            beam(bullet.x, bullet.y, bullet.aimX, bullet.aimY,
                    3f * bullet.fslope(), point.color, beamIntensity * bullet.fout());
        } else if (type instanceof ContinuousLaserBulletType continuous) {
            laser(bullet, continuous.currentLength(bullet), continuous.width, continuous.hitColor);
        } else if (type instanceof LaserBulletType laser) {
            laser(bullet, Math.max(0f, bullet.fdata) * Mathf.curve(bullet.fin(), 0f, 0.2f),
                    laser.width, laser.hitColor);
        } else if (type instanceof BasicBulletType basic) {
            body(basic, bullet);
            trail(bullet, basic.trailWidth, basic.trailColor);
        }
    }

    public static void body(BasicBulletType type, Bullet bullet) {
        body(type, bullet, bodyIntensity);
    }

    public static void body(BasicBulletType type, Bullet bullet, float intensity) {
        if (type == null || bullet == null || !enabled()) return;
        TextureRegion region = type.backRegion;
        if (region == null || !region.found()) region = type.frontRegion;
        if (region == null || !region.found()) return;
        float fade = bullet.fout();
        float shrink = type.shrinkInterp.apply(fade);
        float width = type.width * (1f - type.shrinkX + type.shrinkX * shrink);
        float height = type.height * (1f - type.shrinkY + type.shrinkY * shrink);
        float rotation = bullet.rotation() - 90f + type.rotationOffset +
                (type.spin == 0f ? 0f : Mathf.randomSeed(bullet.id, 360f) + bullet.time * type.spin);
        WHEffectBloom.regionSized(region, bullet.x, bullet.y, width, height, rotation,
                type.backColor, intensity * fade);
        float size = Math.max(Math.abs(width), Math.abs(height));
        if (WHEffectBloom.largeEnoughForFlare(size, flareMinPixels)) {
            WHEffectBloom.horizontalFlare(bullet.x, bullet.y, size * flareLengthScale,
                    size * flareWidthScale, type.backColor, flareIntensity * fade);
        }
    }

    public static void trail(Bullet bullet, float width, Color color) {
        trail(bullet, width, color, trailIntensity);
    }

    public static void trail(Bullet bullet, float width, Color color, float intensity) {
        if (bullet == null || bullet.trail == null || !enabled()) return;
        WHEffectBloom.trail(bullet.trail, bullet.x, bullet.y,
                bullet.type == null ? 0f : bullet.type.drawSize, width,
                color, intensity * bullet.fout());
    }

    public static void laser(Bullet bullet, float length, float width, Color color) {
        if (bullet == null || length <= 0f || width <= 0f || !enabled()) return;
        beamAngle(bullet.x, bullet.y, bullet.rotation(), length, width, color, bullet.fout());
    }

    public static void beam(float x, float y, float x2, float y2, float width, Color color, float intensity) {
        if (width <= 0f || !enabled()) return;
        WHEffectBloom.energyLine(x, y, x2, y2, width, color, intensity);
    }

    private static void beamAngle(float x, float y, float angle, float length, float width, Color color, float fade) {
        WHEffectBloom.energyLine(x, y, x + Angles.trnsx(angle, length), y + Angles.trnsy(angle, length),
                width * beamWidthScale, color, beamIntensity * fade);
    }

    private static boolean enabled() {
        return WHEffectBloom.enabled(1f);
    }
}

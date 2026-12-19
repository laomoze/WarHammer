package wh.graphics;

import arc.graphics.Color;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import wh.entities.bullet.CritBulletType;
import wh.entities.bullet.MultiTrailBulletType;
import wh.entities.bullet.laser.DoomLaserBulletType;

/**
 * Explicit bloom helpers for mod BulletType.draw implementations.
 */
public final class WHBulletBloom {
    public static float bodyIntensity = 0.45f;
    public static float trailIntensity = 0.3f;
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
            trail(bullet, doom.width / 3.5f, doom.trailColor);
        } else if (type instanceof BasicBulletType basic) {
            body(basic, bullet);
            trail(bullet, basic.trailWidth, basic.trailColor);
        }
    }

    public static void body(BasicBulletType type, Bullet bullet) {
        body(type, bullet, bodyIntensity);
    }

    public static void body(BasicBulletType type, Bullet bullet, float intensity) {
        if (type != null) body(type, bullet, type.backColor, intensity);
    }

    public static void body(BasicBulletType type, Bullet bullet, Color color, float intensity) {
        bodyAt(type, bullet, bullet.x, bullet.y, bullet.rotation(), 1f, color, intensity);
    }

    /**
     * Draws the body bloom at a projected position, used by high-arc bullets.
     */
    public static void bodyAt(BasicBulletType type, Bullet bullet, float x, float y,
                              float rotation, float scale, Color color, float intensity) {
        if (type == null || bullet == null || !enabled()) return;
        TextureRegion region = type.backRegion;
        if (region == null || !region.found()) region = type.frontRegion;
        if (region == null || !region.found()) return;
        float fade = bullet.fout();
        float shrink = type.shrinkInterp.apply(fade);
        float width = type.width * (1f - type.shrinkX + type.shrinkX * shrink) * scale;
        float height = type.height * (1f - type.shrinkY + type.shrinkY * shrink) * scale;
        float drawRotation = rotation - 90f + type.rotationOffset +
                (type.spin == 0f ? 0f : Mathf.randomSeed(bullet.id, 360f) + bullet.time * type.spin);
        WHEffectBloom.regionSized(region, x, y, width, height, drawRotation,
                color, intensity * fade);
        float size = Math.max(Math.abs(width), Math.abs(height));
        if (WHEffectBloom.largeEnoughForFlare(size, flareMinPixels)) {
            WHEffectBloom.horizontalFlare(x, y, size * flareLengthScale,
                    size * flareWidthScale, color, flareIntensity * fade);
        }
    }

    public static void trail(Bullet bullet, float width, Color color) {
        if (bullet != null && bullet.type instanceof CritBulletType type && type.bloomTrailIntensity > 0f) {
            WHEffectBloom.trail(bullet.trail, bullet.x, bullet.y, type.drawSize, width * 1.9f, color, type.bloomTrailIntensity);
            return;
        }
        trail(bullet, width, color, trailIntensity);
    }

    public static void trail(Bullet bullet, float width, Color color, float intensity) {
        if (bullet == null || bullet.trail == null || !enabled()) return;
        WHEffectBloom.trail(bullet.trail, bullet.x, bullet.y,
                bullet.type == null ? 0f : bullet.type.drawSize, width,
                color, intensity * bullet.fout());
    }

    public static void beam(float x, float y, float x2, float y2, float width, Color color, float intensity) {
        if (width <= 0f || !enabled()) return;
        WHEffectBloom.energyLine(x, y, x2, y2, width, color, intensity);
    }

    private static boolean enabled() {
        return WHEffectBloom.enabled(1f);
    }
}

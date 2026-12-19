package wh.graphics;

import arc.Core;
import arc.graphics.Blending;
import arc.graphics.Color;
import arc.graphics.Gl;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.graphics.gl.Shader;
import arc.math.Mathf;
import arc.util.Tmp;
import arc.util.pooling.Pool;
import arc.util.pooling.Pools;

public final class LocalGlow {
    private static final Blending glow = new Blending(Gl.oneMinusDstColor, Gl.oneMinusSrcAlpha, Gl.one, Gl.oneMinusSrcAlpha);
    private static final Pool<GlowRequest> requests = Pools.get(GlowRequest.class, GlowRequest::new);

    private LocalGlow() {
    }

    public static void halo(float x, float y, float radius, Color color, float intensity) {
        if (radius <= 0f) return;
        submit(Core.atlas.white(), x, y, radius * 2f, radius * 2f, 0f, color, intensity * WHEffectBloom.strength(), 0);
    }

    public static void flare(float x, float y, float angle, float length, float width, Color color, float intensity) {
        float strength = intensity * WHEffectBloom.strength();
        if (strength <= 0.001f || length <= 0f || width <= 0f) return;
        submit(Core.atlas.white(), x, y, length * 2f, width * 6f, angle, color, strength, 1);
    }

    public static void heat(TextureRegion region, float x, float y, float rotation, Color color, float intensity) {
        heat(region, x, y, rotation, color, intensity, 1f, 1f);
    }

    public static void heat(TextureRegion region, float x, float y, float rotation, Color color, float intensity,
                            float scaleX, float scaleY) {
        if (region == null || !region.found()) return;
        submit(region, x, y, region.width * region.scl() * scaleX, region.height * region.scl() * scaleY, rotation, color, intensity, 2);
    }

    private static void submit(TextureRegion region, float x, float y, float width, float height, float rotation,
                               Color color, float intensity, int mode) {
        if (WHShaders.localGlow == null || intensity <= 0.001f || Math.abs(width) <= 0.001f || Math.abs(height) <= 0.001f)
            return;
        if (!WHEffectBloom.visible(x, y, x, y, (Math.abs(width) + Math.abs(height)) / 2f)) return;
        GlowRequest request = requests.obtain();
        request.region = region;
        request.x = x;
        request.y = y;
        request.width = width;
        request.height = height;
        request.rotation = rotation;
        request.color = Tmp.c4.set(color).a(color.a * Mathf.clamp(intensity)).toFloatBits();
        request.mode = mode;
        Draw.draw(Draw.z(), request);
    }

    private static final class GlowRequest implements Runnable {
        TextureRegion region;
        float x, y, width, height, rotation, color;
        int mode;

        @Override
        public void run() {
            Shader previousShader = Draw.getShader();
            Blending previousBlend = Draw.getBlend();
            float previousColor = Draw.getColorPacked();
            float previousXScale = Draw.xscl, previousYScale = Draw.yscl;
            try {
                Draw.shader(WHShaders.localGlow);
                WHShaders.localGlow.setRegion(region, mode);
                Draw.blend(glow);
                Draw.color(color);
                Draw.scl(1f, 1f);
                Draw.rect(region, x, y, width, height, rotation);
            } finally {
                Draw.shader(previousShader);
                Draw.blend(previousBlend);
                Draw.color(previousColor);
                Draw.scl(previousXScale, previousYScale);
                region = null;
                requests.free(this);
            }
        }
    }
}

package wh.graphics;

import arc.Core;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.gl.Shader;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.util.Tmp;
import mindustry.graphics.Trail;

/**
 * Stores a normal Trail and shades six samples inside its bounds.
 */
public class WHFlameTrail extends Trail {
    public static final Color[] defaultColors = {
            Color.valueOf("7a1e0c"), Color.valueOf("f6470f"), Color.valueOf("ff8621"),
            Color.valueOf("ffc044"), Color.valueOf("ffefa7")
    };
    /**
     * Five colors, from the coolest outer edge to the hottest core.
     */
    public Color[] colors = defaultColors;
    public int seed;
    /**
     * Progress through the residual flame after the bullet is removed.
     */
    public float fade;
    private final float[] samples = new float[24];
    private float originX, originY;
    private boolean started;

    public WHFlameTrail(int length) {
        super(length);
    }

    @Override
    public void clear() {
        super.clear();
        started = false;
        lastX = lastY = lastAngle = -1f;
        lastW = counter = fade = 0f;
    }

    @Override
    public void update(float x, float y, float width) {
        if (!started) {
            originX = x;
            originY = y;
            started = true;
        }
        super.update(x, y, width);
    }

    @Override
    public WHFlameTrail copy() {
        WHFlameTrail out = new WHFlameTrail(length);
        out.points.addAll(points);
        out.lastX = lastX;
        out.lastY = lastY;
        out.lastAngle = lastAngle;
        out.lastW = lastW;
        out.counter = counter;
        out.originX = originX;
        out.originY = originY;
        out.started = started;
        out.colors = colors;
        out.seed = seed;
        out.fade = fade;
        return out;
    }

    @Override
    public void drawCap(Color color, float width) {
        // The shader tapers both ends of the ribbon.
    }

    @Override
    public void draw(Color color, float width) {
        float remaining = 1f - fade;
        float opacity = color.a * remaining;
        if (size() == 0 || width <= 0f || opacity <= 0.004f) return;
        if (WHShaders.flameTrail == null) {
            super.draw(Tmp.c1.set(color).a(opacity), width * (1f - 0.55f * fade));
            return;
        }
        Draw.draw(Draw.z(), () -> {
            int count = size();
            if (count == 0) return;
            // Keep the noise direction tied to the original path as its oldest samples disappear.
            float dx = lastX - points.items[0], dy = lastY - points.items[1];
            float distance = Mathf.len(dx, dy);
            float axisX = distance > 0.001f ? dx / distance : 1f;
            float axisY = distance > 0.001f ? dy / distance : 0f;
            float start = count >= length ? counter : 0f;
            start = Mathf.lerp(start, count, fade * 0.82f);
            float left = Float.MAX_VALUE, bottom = left, right = -left, top = -left;
            for (int i = 0; i < 6; i++) {
                float along = i / 5f;
                float position = Mathf.lerp(start, count, along);
                int a = Math.min(count - 1, (int) position), b = Math.min(count, a + 1);
                float f = position - a;
                float x = Mathf.lerp(points.items[a * 3], b == count ? lastX : points.items[b * 3], f);
                float y = Mathf.lerp(points.items[a * 3 + 1], b == count ? lastY : points.items[b * 3 + 1], f);
                float w = Mathf.lerp(points.items[a * 3 + 2], b == count ? lastW : points.items[b * 3 + 2], f);
                float radius = width * w * (0.16f + along * (1.62f - 0.72f * along)) * (1f - 0.28f * fade);
                float density = Interp.smooth.apply(Mathf.clamp(along * 3.6f));
                samples[i * 4] = x * 2f;
                samples[i * 4 + 1] = y * 2f;
                samples[i * 4 + 2] = radius * 2f;
                samples[i * 4 + 3] = density;
                float u = (x - lastX) * axisX + (y - lastY) * axisY;
                float v = (y - lastY) * axisX - (x - lastX) * axisY;
                float bounds = radius * 1.4f + 2.2f;
                left = Math.min(left, u - bounds);
                right = Math.max(right, u + bounds);
                bottom = Math.min(bottom, v - bounds);
                top = Math.max(top, v + bounds);
            }
            float u = (left + right) * 0.5f, v = (bottom + top) * 0.5f;
            Shader previous = Draw.getShader();
            WHShaders.flameTrail.samples = samples;
            WHShaders.flameTrail.colors = colors;
            WHShaders.flameTrail.seed = seed;
            WHShaders.flameTrail.originX = originX * 2f;
            WHShaders.flameTrail.originY = originY * 2f;
            WHShaders.flameTrail.axisX = axisX;
            WHShaders.flameTrail.axisY = axisY;
            Draw.shader(WHShaders.flameTrail);
            float packed = Draw.getColorPacked();
            try {
                Draw.color(1f, 1f, 1f, opacity);
                Draw.rect(Core.atlas.white(), lastX + u * axisX - v * axisY, lastY + u * axisY + v * axisX,
                        right - left, top - bottom, Angles.angle(axisX, axisY));
            } finally {
                Draw.shader(previous);
                Draw.color(packed);
            }
        });
    }
}

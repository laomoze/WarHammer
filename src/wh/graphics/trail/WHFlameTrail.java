package wh.graphics.trail;

import arc.Core;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.gl.Shader;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.util.Tmp;
import mindustry.entities.Effect;
import mindustry.graphics.Layer;
import wh.graphics.WHEffectBloom;
import wh.graphics.WHShaders;

/**
 * Stores a normal Trail and shades six samples inside its bounds.
 */
public class WHFlameTrail extends TrailF {
    public static final Effect fadeEffect = new Effect(25f, 256f, e -> {
        if (!(e.data instanceof WHFlameTrail trail)) return;
        e.lifetime = Math.max(10f, trail.length * 1.4f);
        trail.fade = Mathf.clamp(e.fin(Interp.pow2Out));
        trail.draw(e.color, e.rotation);
        WHEffectBloom.trail(trail, e.x, e.y, 256f, e.rotation, e.color, 0.34f);
    }).layer(Layer.bullet - 0.0001f);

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
        out.queue.set(queue);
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
            int first = queue.index(0);
            float dx = lastX - points.items[first], dy = lastY - points.items[first + 1];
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
                int from = queue.index(a), to = b == count ? from : queue.index(b);
                float x = Mathf.lerp(points.items[from], b == count ? lastX : points.items[to], f);
                float y = Mathf.lerp(points.items[from + 1], b == count ? lastY : points.items[to + 1], f);
                float w = Mathf.lerp(points.items[from + 2], b == count ? lastW : points.items[to + 2], f);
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

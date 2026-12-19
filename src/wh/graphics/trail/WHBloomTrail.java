package wh.graphics.trail;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.math.Mathf;

/**
 * A normal Trail with a lower-detail drawing path for the blurred Bloom buffer.
 */
public class WHBloomTrail extends TrailF {
    public WHBloomTrail(int length) {
        super(length);
    }

    public void drawBloom(Color color, float width) {
        int count = size();
        if (count == 0) return;

        Draw.color(color);
        float[] data = points.items;
        int first = queue.index(0);
        float x1 = data[first], y1 = data[first + 1], w1 = data[first + 2];
        if (count > 1 && count >= length - 1) {
            int second = queue.index(1);
            x1 = Mathf.lerp(x1, data[second], counter);
            y1 = Mathf.lerp(y1, data[second + 1], counter);
            w1 = Mathf.lerp(w1, data[second + 2], counter);
        }
        float previousNX = 0f, previousNY = 0f;
        boolean hasNormal = false;
        for (int i = 0; i < count; ) {
            // Do not bridge a zero-width point, which may be a break in the trail.
            int next = Math.min(i + 2, count);
            if (i + 1 < count && data[queue.index(i + 1) + 2] <= 0.001f) next = i + 1;
            int offset = next == count ? 0 : queue.index(next);
            float x2 = next == count ? lastX : data[offset];
            float y2 = next == count ? lastY : data[offset + 1];
            float w2 = next == count ? lastW : data[offset + 2];
            float dx = x2 - x1, dy = y2 - y1;
            float distance = Mathf.len(dx, dy);
            if (w1 > 0.001f && w2 > 0.001f && distance > 0.0001f) {
                float nx = -dy / distance, ny = dx / distance;
                if (!hasNormal) {
                    previousNX = nx;
                    previousNY = ny;
                }
                float firstWidth = width * i / count * w1;
                float secondWidth = width * next / count * w2;
                Fill.quad(x1 - previousNX * firstWidth, y1 - previousNY * firstWidth,
                        x1 + previousNX * firstWidth, y1 + previousNY * firstWidth,
                        x2 + nx * secondWidth, y2 + ny * secondWidth,
                        x2 - nx * secondWidth, y2 - ny * secondWidth);
                previousNX = nx;
                previousNY = ny;
                hasNormal = true;
            } else {
                hasNormal = false;
            }
            i = next;
            x1 = x2;
            y1 = y2;
            w1 = w2;
        }
        Draw.reset();
    }
}

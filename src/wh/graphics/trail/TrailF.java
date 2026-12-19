package wh.graphics.trail;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.math.Angles;
import arc.math.Mathf;
import arc.util.Time;
import mindustry.graphics.Trail;
import wh.util.struct.FloatQueueF;

public class TrailF extends Trail {
    protected final FloatQueueF queue;

    public TrailF(int length) {
        this(length, 3);
    }

    protected TrailF(int length, int stride) {
        super(0);
        this.length = length;
        queue = new FloatQueueF(length + 1, stride);
        points = queue.values;
    }

    @Override
    public TrailF copy() {
        TrailF out = new TrailF(length);
        out.queue.set(queue);
        out.lastX = lastX;
        out.lastY = lastY;
        out.lastAngle = lastAngle;
        return out;
    }

    @Override
    public void clear() {
        queue.clear();
    }

    @Override
    public int size() {
        return queue.size();
    }

    @Override
    public void shorten() {
        int count = (int) (counter += Time.delta);
        counter -= count;
        if (count > 0) queue.removeFirst(Math.min(count, size()));
    }

    protected int updateCount() {
        int count = (int) (counter += Time.delta);
        counter -= count;
        // 原版在尾端多留一个点，用于两帧之间的插值。
        if (count > 0) {
            int remove = size() + count - length - 1;
            if (remove > 0) queue.removeFirst(Math.min(remove, size()));
        }
        return count;
    }

    @Override
    public void update(float x, float y, float width) {
        int count = updateCount();
        if (count > 0) {
            if (count == 1 || lastX == -1f) {
                queue.add(x, y, width);
            } else {
                for (int i = 0; i < count; i++) {
                    float progress = (i + 1f) / count;
                    queue.add(Mathf.lerp(lastX, x, progress), Mathf.lerp(lastY, y, progress), Mathf.lerp(lastW, width, progress));
                }
            }
        }
        lastAngle = -Angles.angleRad(x, y, lastX, lastY);
        lastX = x;
        lastY = y;
        lastW = width;
    }

    @Override
    public void drawCap(Color color, float width) {
        int count = size();
        if (count == 0) return;
        int last = queue.index(count - 1);
        float[] items = points.items;
        float scale = items[last + 2];
        if (scale <= 0.001f) return;
        float diameter = scale * width / count * (count - 1) * 2f;
        Draw.color(color);
        Draw.rect("hcircle", items[last], items[last + 1], diameter, diameter, -Mathf.radDeg * lastAngle + 180f);
        Draw.reset();
    }

    @Override
    public void draw(Color color, float width) {
        int count = size();
        if (count == 0) return;
        Draw.color(color);
        float[] items = points.items;
        float angle = lastAngle;
        float step = width / count;
        for (int i = 0; i < count; i++) {
            int start = queue.index(i);
            float x1 = items[start], y1 = items[start + 1], w1 = items[start + 2];
            float x2 = lastX, y2 = lastY, w2 = lastW;
            if (i + 1 < count) {
                int end = queue.index(i + 1);
                x2 = items[end];
                y2 = items[end + 1];
                w2 = items[end + 2];
                if (i == 0 && count >= length - 1) {
                    x1 = Mathf.lerp(x1, x2, counter);
                    y1 = Mathf.lerp(y1, y2, counter);
                    w1 = Mathf.lerp(w1, w2, counter);
                }
            }
            if (w1 <= 0.001f || w2 <= 0.001f) continue;
            float z2 = -Angles.angleRad(x1, y1, x2, y2);
            float z1 = i == 0 ? z2 : angle;
            float cx = Mathf.sin(z1) * i * step * w1, cy = Mathf.cos(z1) * i * step * w1;
            float nx = Mathf.sin(z2) * (i + 1) * step * w2, ny = Mathf.cos(z2) * (i + 1) * step * w2;
            Fill.quad(x1 - cx, y1 - cy, x1 + cx, y1 + cy, x2 + nx, y2 + ny, x2 - nx, y2 - ny);
            angle = z2;
        }
        Draw.reset();
    }
}

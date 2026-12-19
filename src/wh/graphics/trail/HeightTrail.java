package wh.graphics.trail;

import arc.Core;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.util.Time;
import arc.util.Tmp;
import wh.util.WHUtils;

/**
 * 保存地面坐标和高度，镜头移动后重新投影尾迹。
 */
public class HeightTrail extends TrailF {
    private float lastHeight;
    public Vec2 lift;

    public HeightTrail(int length) {
        super(length, 4);
    }

    public static Vec2 project(float x, float y, float height, Vec2 out) {
        return project(x, y, height, out, null);
    }

    public static Vec2 project(float x, float y, float height, Vec2 out, Vec2 lift) {
        if (lift != null) return out.set(x, y).mulAdd(lift, height);
        // 高度也向右偏移一点，让纵向射击时的弹体和地面阴影分开。
        out.set(x + height * 0.18f, y + height * 0.65f);
        if (Core.camera != null) WHUtils.getParallaxFrom(out, Core.camera.position, height, 0.00115f);
        return out;
    }

    public static float scale(float height) {
        return 1f + Math.max(0f, height) * 0.00115f;
    }

    @Override
    public void update(float x, float y, float width) {
        update(x, y, 0f, width);
    }

    public void update(float x, float y, float height, float width) {
        float previous = counter;
        int samples = (int) (counter += Time.delta);
        counter -= samples;
        if (samples > 0 && length > 0) {
            // 加速时只算留得下的样本，按原来的时间比例插值。
            int added = Math.min(samples, length);
            int remove = size() - (length - added);
            if (remove > 0) queue.removeFirst(remove);
            for (int i = samples - added; i < samples; i++) {
                if (lastX == -1f) {
                    queue.add(x, y, height, width);
                } else {
                    float progress = (i + 1f - previous) / Time.delta;
                    queue.add(Mathf.lerp(lastX, x, progress), Mathf.lerp(lastY, y, progress),
                            Mathf.lerp(lastHeight, height, progress), Mathf.lerp(lastW, width, progress));
                }
            }
        }
        lastX = x;
        lastY = y;
        lastHeight = height;
        lastW = width;
    }

    @Override
    public void clear() {
        super.clear();
        counter = lastHeight = 0f;
        lastX = lastY = -1f;
    }

    @Override
    public HeightTrail copy() {
        HeightTrail copy = new HeightTrail(length);
        copy.queue.set(queue);
        copy.lastX = lastX;
        copy.lastY = lastY;
        copy.lastHeight = lastHeight;
        copy.lift = lift;
        copy.lastW = lastW;
        copy.counter = counter;
        return copy;
    }

    @Override
    public void draw(Color color, float width) {
        int count = size();
        if (count < 2) return;
        Draw.color(color);
        float[] items = points.items;
        int first = queue.index(0);
        project(items[first], items[first + 1], items[first + 2], Tmp.v3, lift);
        float edgeX = 0f, edgeY = 0f;
        for (int i = 1; i <= count; i++) {
            // 最后一段接到弹体，弯道两侧共用上一段的边。
            int index = i == count ? -1 : queue.index(i);
            float height = i == count ? lastHeight : items[index + 2];
            float weight = i == count ? lastW : items[index + 3];
            if (i == count) project(lastX, lastY, height, Tmp.v4, lift);
            else project(items[index], items[index + 1], height, Tmp.v4, lift);
            if (i == 1 && count >= length) Tmp.v3.lerp(Tmp.v4, counter);
            float dx = Tmp.v4.x - Tmp.v3.x, dy = Tmp.v4.y - Tmp.v3.y;
            float distance = Mathf.len(dx, dy);
            if (distance < 0.001f) continue;
            float radius = width * weight * scale(height) * Mathf.clamp((i - counter) / (count - 1f));
            float nextX = -dy * radius / distance, nextY = dx * radius / distance;
            Fill.quad(Tmp.v3.x - edgeX, Tmp.v3.y - edgeY, Tmp.v3.x + edgeX, Tmp.v3.y + edgeY,
                    Tmp.v4.x + nextX, Tmp.v4.y + nextY, Tmp.v4.x - nextX, Tmp.v4.y - nextY);
            Tmp.v3.set(Tmp.v4);
            edgeX = nextX;
            edgeY = nextY;
        }
        Draw.reset();
    }

    @Override
    public void drawCap(Color color, float width) {
        if (size() == 0) return;
        project(lastX, lastY, lastHeight, Tmp.v3, lift);
        Draw.color(color);
        Fill.circle(Tmp.v3.x, Tmp.v3.y, width * lastW * scale(lastHeight));
        Draw.reset();
    }
}

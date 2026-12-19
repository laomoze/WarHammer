package wh.graphics.render;

import arc.graphics.Blending;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.util.Tmp;
import mindustry.graphics.Drawf;
import mindustry.graphics.Pal;
import wh.entities.RiftSpawner;
import wh.graphics.WHEffectBloom;

/**
 * 裂口本体和贴着舰体的亮边。
 */
public final class RiftRender {
    private static final Color riftDark = Color.valueOf("0b0b11");
    private static final float openTime = 55f, openOverTime = 6f, flareLead = 12f, flareRiseTime = 14f;
    private static final int points = 24;
    private static final Edge first = new Edge(), second = new Edge();

    private static class Edge {
        float x, y, inX, inY, lipX, lipY, outX, outY;
        float deep, inner, lip, stone, hot;
    }

    public static void drawRift(RiftSpawner rift, float layer, float start, float hit, float close, float snap) {
        float time = rift.time();
        float open = Mathf.curve(time, Math.max(start, hit - openTime), hit + openOverTime);
        float alpha = open * (1f - snap);
        if (alpha <= 0f) return;

        Draw.z(layer - 0.24f);
        float x = rift.x, y = rift.y;
        Drawf.light(x, y, rift.type.hitSize * 2f * alpha, rift.team.color, 0.35f);
        float radius = rift.type.hitSize * Interp.pow2Out.apply(open) * (1f - snap * snap);
        float width = (0.14f + 0.56f * open * open) * (1f - Interp.pow3Out.apply(close));
        float split = Mathf.curve(time, hit - flareLead, hit + flareRiseTime) * (1f - close);
        float phase = time * 2.4f;
        float seed = Mathf.randomSeed(rift.id, 360f);
        float angle = rift.rotation + 90f;
        float backX = Angles.trnsx(rift.rotation, -radius * width * 0.22f);
        float backY = Angles.trnsy(rift.rotation, -radius * width * 0.22f);
        Color tint = Tmp.c2.set(Pal.lightOrange).lerp(rift.team.color, 0.20f);
        float dark = Tmp.c1.set(riftDark).a(alpha).toFloatBits();
        float clear = Tmp.c1.set(tint).a(0f).toFloatBits();

        // 每次只连相邻两点，从内到外依次画深处、断面和外焰。
        Edge prev = first, next = second;
        for (int i = 0; i <= points; i++) {
            int point = i % points;
            long key = rift.id * 31L + point * 11L;
            float dir = point * (360f / points) + Mathf.randomSeed(key, -5f, 5f);
            float rough = 1f + 0.15f * Mathf.sinDeg(dir * 3f + seed) + Mathf.randomSeed(key + 1, -0.10f, 0.10f);
            float along = Mathf.cosDeg(dir), across = Mathf.sinDeg(dir);
            float bend = 0.13f * Mathf.sinDeg(dir * 2f + seed) + 0.07f * Mathf.sinDeg(dir * 5f - phase);
            float pinch = 1f - close * (0.54f + 0.36f * along);
            float dx = along * radius * rough;
            float dy = (across * rough + bend) * radius * width * pinch;
            next.x = x + Angles.trnsx(angle, dx, dy);
            next.y = y + Angles.trnsy(angle, dx, dy);

            float fire = Mathf.clamp(0.47f + 0.61f * Mathf.sinDeg(dir * 2f - phase)
                    + 0.34f * Mathf.sinDeg(dir * 5f + phase * 0.7f));
            float lit = Mathf.clamp(0.30f - 0.45f * across + 0.40f * fire);
            float depth = Mathf.randomSeed(key + 2, 0.52f, 0.72f);
            float spread = 1.045f + (0.11f + 0.13f * split) * fire + Mathf.randomSeed(key + 3, 0f, 0.09f);
            next.inX = Mathf.lerp(x, next.x, depth) + backX;
            next.inY = Mathf.lerp(y, next.y, depth) + backY;
            next.lipX = Mathf.lerp(next.inX, next.x, 0.14f + 0.20f * lit);
            next.lipY = Mathf.lerp(next.inY, next.y, 0.14f + 0.20f * lit);
            next.outX = Mathf.lerp(x, next.x, spread);
            next.outY = Mathf.lerp(y, next.y, spread);
            next.deep = Tmp.c1.set(riftDark).lerp(tint, 0.025f + 0.20f * lit * fire).a(alpha).toFloatBits();
            next.inner = Tmp.c1.set(riftDark).lerp(tint, 0.16f + 0.46f * lit).a(alpha).toFloatBits();
            next.lip = Tmp.c1.set(riftDark).lerp(tint, 0.08f + 0.20f * lit).a(alpha).toFloatBits();
            next.stone = Tmp.c1.set(riftDark).lerp(tint, 0.06f + 0.17f * fire).a(alpha).toFloatBits();
            next.hot = Tmp.c1.set(tint).lerp(Pal.lighterOrange, 0.10f + 0.78f * fire)
                    .a(alpha * (0.23f + 0.77f * fire * fire)).toFloatBits();

            if (i > 0) {
                Fill.quad(x + backX, y + backY, dark, prev.inX, prev.inY, prev.deep,
                        next.inX, next.inY, next.deep, next.inX, next.inY, next.deep);
                Fill.quad(prev.inX, prev.inY, prev.inner, prev.lipX, prev.lipY, prev.lip,
                        next.lipX, next.lipY, next.lip, next.inX, next.inY, next.inner);
                Fill.quad(prev.lipX, prev.lipY, prev.lip, prev.x, prev.y, prev.stone,
                        next.x, next.y, next.stone, next.lipX, next.lipY, next.lip);
                Fill.quad(prev.x, prev.y, prev.hot, prev.outX, prev.outY, clear,
                        next.outX, next.outY, clear, next.x, next.y, next.hot);
            }
            Edge swap = prev;
            prev = next;
            next = swap;
        }
    }

    public static void drawSeam(RiftSpawner rift, float strength) {
        float half = WarpUnitRender.width(rift.type) * 0.56f;
        float stroke = Mathf.clamp(half * 0.046f, 0.85f, 5f);
        float side = rift.rotation + 90f;
        int count = Mathf.clamp(Mathf.ceil(half / 6f), 6, 18);
        float step = 2f * half / count;
        float lastX = rift.x - Angles.trnsx(side, half);
        float lastY = rift.y - Angles.trnsy(side, half);
        float phase = rift.time() * 17f + rift.id;
        Draw.blend(Blending.additive);
        for (int i = 1; i <= count; i++) {
            float along = step * i - half;
            float taper = Mathf.sinDeg(180f * (i - 0.5f) / count);
            float depth = Mathf.sinDeg(phase + i * 137f) * stroke * taper;
            float px = rift.x + Angles.trnsx(side, along, depth);
            float py = rift.y + Angles.trnsy(side, along, depth);
            float light = (0.64f + 0.34f * Mathf.sinDeg(phase - i * 72f)) * taper * strength;
            float width = stroke * (0.35f + 0.65f * light);
            Draw.color(Pal.lightOrange, Color.white, light);
            Draw.alpha(light);
            Lines.stroke(width);
            Lines.line(lastX, lastY, px, py, false);
            WHEffectBloom.energyLine(lastX, lastY, px, py, width * 1.6f, Pal.lightOrange, light);
            lastX = px;
            lastY = py;
        }
        Draw.blend();
        Draw.color();
    }
}

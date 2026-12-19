package wh.graphics;

import arc.Core;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.struct.FloatSeq;
import mindustry.Vars;
import mindustry.entities.Effect.EffectContainer;
import wh.core.WHSettings;

public final class WHLines {
    private WHLines() {
    }

    public static int circleVertices(float radius) {
        int sides = Lines.circleVertices(radius);
        if (Vars.renderer == null) return sides;

        float pixels = radius * Vars.renderer.getDisplayScale();
        if (pixels <= 0f) return sides;
        return Math.min(sides, Math.max(11, Mathf.ceil(Mathf.pi * Mathf.sqrt(pixels))));
    }

    public static void circle(float x, float y, float radius) {
        float width = Lines.getStroke();
        if (radius <= 0f || width <= 0f) return;
        int sides = circleVertices(radius);
        float step = 360f / sides;
        float half = width / (2f * Mathf.cosDeg(step / 2f));
        float inner = radius - half, outer = radius + half;
        float innerX = x + inner, outerX = x + outer, innerY = y, outerY = y;
        for (int i = 1; i <= sides; i++) {
            float angle = step * i;
            float cos = Mathf.cosDeg(angle), sin = Mathf.sinDeg(angle);
            float nextInnerX = x + inner * cos, nextInnerY = y + inner * sin;
            float nextOuterX = x + outer * cos, nextOuterY = y + outer * sin;
            Fill.quad(innerX, innerY, nextInnerX, nextInnerY, nextOuterX, nextOuterY, outerX, outerY);
            innerX = nextInnerX;
            innerY = nextInnerY;
            outerX = nextOuterX;
            outerY = nextOuterY;
        }
    }

    public static void basicLaser(float x, float y, float x2, float y2, float stroke, float circleScl) {
        Lines.stroke(stroke);
        Lines.line(x, y, x2, y2, false);
        Fill.circle(x, y, stroke * circleScl);
        Fill.circle(x2, y2, stroke * circleScl);
        Lines.stroke(1f);
    }

    public static void basicLaser(float x, float y, float x2, float y2, float stroke) {
        basicLaser(x, y, x2, y2, stroke, 0.95f);
    }

    public static void drawLightning(FloatSeq lines, float width, EffectContainer e) {
        if (lines.size < 2 || width <= 0f || e.fout() <= 0f) return;
        float fade = e.fout(), size = width * fade;
        float detail = WHSettings.regularEffectScale() * WHEffectBudget.particleScale();
        boolean full = WHSettings.effectEnabled() && detail >= 0.5f && fade > 0.35f
                && Vars.renderer != null && size * Vars.renderer.getDisplayScale() > 1f;
        float flash = 1f - Mathf.curve(e.fin(), 0f, 0.2f) + Mathf.slope(Mathf.curve(e.fin(), 0.22f, 0.48f)) * 0.75f;
        float stroke = size * (0.58f + flash * 0.18f);
        float[] points = lines.items;
        if (full) {
            TextureRegion glow = Core.atlas.find("circle-shadow");
            Lines.stroke(Math.min(width, 5f) * (2f + 4f * fade + flash));
            Draw.color(e.color.r, e.color.g, e.color.b, (0.25f + flash * 0.25f) * fade);
            for (int i = 2; i < lines.size; i += 2) {
                float x = points[i - 2], y = points[i - 1];
                if (x == points[i] && y == points[i + 1]) continue;
                Lines.line(glow, x, y, points[i], points[i + 1], true);
            }
        }

        Draw.color(e.color, Color.white, fade * (0.65f + flash * 0.35f));
        Lines.stroke(stroke);
        float radius = stroke * 0.5f;
        float x = points[0], y = points[1];
        for (int i = 2; i < lines.size; i += 2) {
            float nextX = points[i], nextY = points[i + 1];
            if (x == nextX && y == nextY) continue;
            Lines.line(x, y, nextX, nextY, false);
            // 每个节点只补一个圆，首尾也能平滑收口。
            Fill.circle(x, y, radius);
            x = nextX;
            y = nextY;
        }
        Fill.circle(x, y, radius);
    }
}

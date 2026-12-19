package wh.graphics;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Angles;
import arc.math.Mathf;
import arc.math.geom.Geometry;
import arc.math.geom.Vec2;
import mindustry.graphics.Layer;
import wh.util.struct.FloatSeqF;

public final class WHFill {
    private static final FloatSeqF points = new FloatSeqF(16);
    private static final Vec2 v1 = new Vec2();
    private static final Color from = new Color(), to = new Color();

    private WHFill() {
    }

    public static void poly(float x, float y, int sides, float radius, float rotation) {
        if (sides < 3 || radius == 0f) return;
        if (sides <= 4) {
            Fill.poly(x, y, sides, radius, rotation);
            return;
        }

        // 从第一个顶点展开，每两个三角形合成一个四边形。
        float step = 360f / sides;
        float firstX = x + Angles.trnsx(rotation, radius), firstY = y + Angles.trnsy(rotation, radius);
        float prevX = x + Angles.trnsx(rotation + step, radius), prevY = y + Angles.trnsy(rotation + step, radius);
        for (int i = 2; i < sides; i += 2) {
            float angle = rotation + step * i;
            float midX = x + Angles.trnsx(angle, radius), midY = y + Angles.trnsy(angle, radius);
            if (i == sides - 1) {
                Fill.tri(firstX, firstY, prevX, prevY, midX, midY);
                break;
            }
            float nextAngle = rotation + step * (i + 1);
            float nextX = x + Angles.trnsx(nextAngle, radius), nextY = y + Angles.trnsy(nextAngle, radius);
            Fill.quad(firstX, firstY, prevX, prevY, midX, midY, nextX, nextY);
            prevX = nextX;
            prevY = nextY;
        }
    }

    public static void tri(float x, float y, float width, float length, float angle) {
        float wx = Angles.trnsx(angle + 90.0F, width);
        float wy = Angles.trnsy(angle + 90.0F, width);
        Fill.tri(
                x + wx, y + wy,
                x - wx, y - wy,
                Angles.trnsx(angle, length) + x, Angles.trnsy(angle, length) + y);
    }

    public static void fillOctagon(float x, float y, float range, float f, Color color) {

        float r = Math.max(0f, Mathf.clamp(2f - f * 2f) * range / 2 - 0.2f - f),
                w = Mathf.clamp(0.5f - f) * range;
        Draw.color(color);
        Draw.z(Layer.flyingUnitLow - 1);
        Draw.alpha(0.5f * Mathf.curve(f, 0, 0.4f));
        points.clear();
        for (int i = 0; i < 4; i++) {
            points.add(x + Geometry.d4(i).x * r + Geometry.d4(i).y * w,
                    y + Geometry.d4(i).y * r - Geometry.d4(i).x * w);
            if (f < 0.5f) {
                points.add(x + Geometry.d4(i).x * r - Geometry.d4(i).y * w,
                        y + Geometry.d4(i).y * r + Geometry.d4(i).x * w);
            }
        }
        Fill.poly(points);

        Draw.color(color, Color.white, 0.1f);
        Draw.alpha(1 - f);
        Lines.stroke(3.5f * Mathf.curve(1 - f, 0f, 0.3f));
        Lines.polyline(points, true);
    }

    public static void fillCirclePercentFade(float centerX, float centerY, float x, float y, float rad, float percent, float angle, float aScl, float start, float end) {
        float p = Mathf.clamp(percent);
        if (p <= 0f || rad <= 0f) return;

        int sides = WHLines.circleVertices(rad);

        float space = 360.0F / (float) sides;
        float len = 2 * rad * Mathf.sinDeg(space / 2);

        int i;

        for (i = 0; i < sides * p - 1; ++i) {
            float a = space * (float) i + angle;
            float cos = Mathf.cosDeg(a);
            float sin = Mathf.sinDeg(a);
            float cos2 = Mathf.cosDeg(a + space);
            float sin2 = Mathf.sinDeg(a + space);
            Draw.alpha(fadePercent(i / (sides * p), start, end) * aScl);
            Fill.tri(x + rad * cos, y + rad * sin, x + rad * cos2, y + rad * sin2, centerX, centerY);
        }

        float a = space * i + angle;
        float cos = Mathf.cosDeg(a);
        float sin = Mathf.sinDeg(a);
        float cos2 = Mathf.cosDeg(a + space);
        float sin2 = Mathf.sinDeg(a + space);
        float f = sides * p - i;
        v1.trns(a, 0, len * (f - 1));
        Draw.alpha(fadePercent(i / (sides * p), start, end) * aScl);
        Fill.tri(x + rad * cos, y + rad * sin, x + rad * cos2 + v1.x, y + rad * sin2 + v1.y, centerX, centerY);
    }

    private static float fadePercent(float progress, float start, float end) {
        return start <= end ? Mathf.curve(progress, start, end) : 1f - Mathf.curve(progress, end, start);
    }

    public static void shockWave(float x, float y, float rad, float width, float percent, Color color) {
        shockWave(x, y, rad, width, percent, 0, from.set(color).a(0.03f), to.set(color).a(0.8f));
    }

    public static void shockWave(float x, float y, float rad, float width, float percent, float angle, Color colorFrom, Color colorTo) {
        float p = Mathf.clamp(percent);
        if (p < 0f || rad < 0f) return;

        float currentRad = rad * p;
        if (currentRad <= 0.001f) return;

        float thickness = Math.min(Math.abs(width), currentRad);
        float currentInnerRad = Math.max(0f, currentRad - thickness);

        int sides = Math.max(20, WHLines.circleVertices(currentRad));
        float space = 360.0F / sides;
        float c1 = colorFrom.toFloatBits();
        float c2 = colorTo.toFloatBits();

        float cos = Mathf.cosDeg(angle), sin = Mathf.sinDeg(angle);
        for (int i = 1; i <= sides; i++) {
            float a = space * i + angle;
            float cos2 = Mathf.cosDeg(a), sin2 = Mathf.sinDeg(a);

            Fill.quad(
                    x + currentInnerRad * cos, y + currentInnerRad * sin, c1,
                    x + currentRad * cos, y + currentRad * sin, c2,
                    x + currentRad * cos2, y + currentRad * sin2, c2,
                    x + currentInnerRad * cos2, y + currentInnerRad * sin2, c1
            );
            cos = cos2;
            sin = sin2;
        }
    }
}

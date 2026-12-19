package wh.entities.event.raid.ui;

import arc.Core;
import arc.graphics.Blending;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.graphics.g2d.TextureRegion;
import arc.math.Angles;
import arc.math.Mathf;
import arc.scene.ui.layout.Scl;
import arc.util.Align;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.game.Team;
import mindustry.graphics.Drawf;
import mindustry.graphics.Lod;
import wh.content.WHContent;
import wh.util.WHUtils;

import java.util.Arrays;

import static mindustry.Vars.renderer;
import static wh.ui.hologram.HologramPalette.*;

final class RaidMapSeal {
    private static final float radius = 56f;
    private static final Color engraving = brass.cpy().lerp(Color.white, 0.42f);

    private RaidMapSeal() {
    }

    static void drawAnchor(float x, float y, float scale, Team team, boolean bombardment, boolean worldView, float alpha) {
        Draw.color(team.color, alpha);
        float radius = 2f * scale;
        if (bombardment) {
            radius *= 1.5f;
            if (worldView && Lod.l2) {
                Draw.alpha(Lod.alpha2 * alpha);
                Lines.stroke(1.25f * scale);
                Lines.poly(x, y, 4, 8f * scale);
                Draw.alpha(alpha);
            }
        }
        Fill.square(x, y, radius, 45f);
    }

    static boolean worldView() {
        // 小地图不跟随世界相机，不计算视差。
        return Arrays.equals(Draw.proj().val, Core.camera.mat.val);
    }

    static void draw(float x, float y, float scale, Team team, float fraction, TextureRegion eventIcon, TextureRegion crest,
                     boolean bombardment, boolean raised, boolean worldView, String label, float ticks, float alpha) {
        float radius = RaidMapSeal.radius * scale;
        if (worldView && raised) {
            // 视差只用于悬浮环；实际落点和散布圈留在地面。
            float depth = Math.min(renderer.getDisplayScale(), 3.2f) / 50f;
            float height = 14f;
            var center = WHUtils.getParallaxFrom(Tmp.v1.set(x, y), Core.camera.position, height, depth);
            float ringRadius = radius * (1f + height * depth);
            // 限制近景偏移，避免悬浮环离落点太远。
            center.sub(x, y).limit(ringRadius * 0.48f).add(x, y);
            if (Lod.l2) {
                Draw.color(team.color, 0.35f * Lod.alpha2 * alpha);
                Lines.stroke(0.9f * scale);
                Lines.line(x - radius, y, center.x - ringRadius, center.y, false);
                Lines.line(x + radius, y, center.x + ringRadius, center.y, false);
            }
            x = center.x;
            y = center.y;
            radius = ringRadius;
        } else if (worldView) {
            var center = WHUtils.getParallaxFrom(Tmp.v1.set(x, y), Core.camera.position, 2f);
            x = center.x;
            y = center.y;
        }
        float stroke = 4.2f * scale;
        float heading = (Time.time * (bombardment ? -0.52f : 0.52f)) % 360f;
        Blending previous = Draw.getBlend();
        Draw.blend(Blending.additive);
        if (worldView && Lod.l1) {
            Draw.color(team.color, (0.14f + Mathf.absin(20f, 0.12f)) * Lod.alpha1 * alpha);
            Lines.stroke(stroke * 2.4f);
            drawRing(x, y, radius, heading, bombardment);
        }
        Draw.color(team.color, alertStripe, 0.34f);
        Draw.alpha(0.90f * alpha);
        Lines.stroke(stroke);
        drawRing(x, y, radius, heading, bombardment);
        if (worldView && Lod.l1) {
            Draw.color(team.color, 0.85f * Lod.alpha1 * alpha);
            Lines.stroke(0.8f * scale);
            drawOuterMarks(x, y, radius, heading);
        }
        Draw.blend(previous);

        if (worldView && raised) {
            float size = RaidMapSeal.radius * scale;
            drawIcon(crest, x - radius * 0.78f, y + radius * 0.73f, size * 0.54f, Color.white, alpha);
            if (Lod.l2) drawIcon(eventIcon, x + radius * 0.78f, y + radius * 0.73f,
                    size * 0.76f, team.color, Lod.alpha2 * alpha);
        } else {
            drawIcon(crest, x - radius * 1.18f, y + radius * 1.18f, radius * 0.62f, Color.white, alpha);
            if (!worldView || Lod.l2) drawIcon(eventIcon, x + radius * 1.23f, y + radius * 1.23f,
                    radius * 0.95f, team.color, (worldView ? Lod.alpha2 : 1f) * alpha);
        }
        if (!worldView || !Lod.l2) return;

        if (fraction > 0f) {
            float halfBar = radius * 0.36f;
            float barY = y - radius * 0.70f;
            Draw.color(recess, 0.9f * Lod.alpha2 * alpha);
            Lines.stroke(stroke);
            Lines.line(x - halfBar, barY, x + halfBar, barY, false);
            Draw.color(brass, Lod.alpha2 * alpha);
            Lines.stroke(stroke * 0.49f);
            Lines.line(x - halfBar, barY, x - halfBar + 2f * halfBar * fraction, barY, false);
        }
        if (label != null) {
            Drawf.text(label, x, y - radius * 1.3f, Tmp.c1.set(ticks <= 180f ? warning : engraving).a(Lod.alpha2 * alpha), 2f * Scl.scl(scale), Align.center);
        }
    }

    private static void drawIcon(TextureRegion region, float x, float y, float size, Color tint, float alpha) {
        if (!WHContent.hasRegion(region)) return;
        Draw.color(tint, alpha);
        Draw.rect(region, x, y, size, size);
    }

    private static void drawRing(float x, float y, float radius, float heading, boolean bombardment) {
        for (int quadrant = 0; quadrant < 4; quadrant++) {
            float angle = heading + 90f * quadrant;
            // Lines.arc 的段数是按整圆传入的，实际段数会乘弧长比例。
            Lines.arc(x, y, radius, bombardment ? 0.145f : 0.178f, angle, 256);
            float notch = angle + (bombardment ? 66f : 78f);
            Lines.lineAngle(x + Angles.trnsx(notch, radius * 0.93f), y + Angles.trnsy(notch, radius * 0.93f), notch, radius * 0.14f, false);
        }
    }

    private static void drawOuterMarks(float x, float y, float radius, float heading) {
        for (int quadrant = 0; quadrant < 4; quadrant++) {
            float angle = heading + 90f * quadrant;
            for (int tick = 0; tick < 3; tick++) {
                float tickAngle = angle + 16f + tick * 8f;
                Lines.lineAngle(x + Angles.trnsx(tickAngle, radius * 1.10f),
                        y + Angles.trnsy(tickAngle, radius * 1.10f), tickAngle, radius * (tick == 1 ? 0.11f : 0.06f), false);
            }
            float pointer = angle + 76f;
            Lines.poly(x + Angles.trnsx(pointer, radius * 1.16f),
                    y + Angles.trnsy(pointer, radius * 1.16f), 3, radius * 0.055f, pointer + 180f);
        }
    }

}

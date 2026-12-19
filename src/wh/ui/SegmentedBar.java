package wh.ui;

import arc.func.Floatp;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.NinePatch;
import arc.graphics.g2d.ScissorStack;
import arc.math.Mathf;
import arc.math.geom.Rect;
import arc.scene.Element;
import arc.scene.style.NinePatchDrawable;
import arc.scene.ui.layout.Scl;
import mindustry.gen.Tex;

public class SegmentedBar extends Element {
    private static final Rect scissor = new Rect();
    private final int segments;
    private final Floatp fraction;
    public float segmentSpacing = 3f;
    public float segmentSlant = 0.65f;

    public SegmentedBar(int segments, Color color, Floatp fraction) {
        this.segments = Math.max(1, segments);
        this.fraction = fraction;
        setColor(color);
    }

    @Override
    public void draw() {
        if (width <= 0f || height <= 0f) return;
        float alpha = parentAlpha * color.a;
        Draw.colorl(0.1f);
        Draw.alpha(alpha);
        if (Tex.bar instanceof NinePatchDrawable drawable) {
            // 条太矮时缩短上下边，避免叠在一起。
            NinePatch patch = drawable.getPatch();
            float scale = Math.min(1f, height / patch.getTotalHeight());
            patch.draw(x, y, 0f, 0f, width / scale, height / scale, scale, scale, 0f);
        } else {
            Tex.bar.draw(x, y, width, height);
        }

        float fill = Mathf.clamp(fraction.get());
        float gap = Math.min(Scl.scl(segmentSpacing), width / segments);
        float segment = (width - gap * (segments - 1)) / segments;
        float slant = Mathf.clamp(segmentSlant * height, 0f, segment) / 2f;
        Draw.color(color, alpha * 0.24f);
        drawSegments(segment, gap, slant);
        Draw.color(color, alpha);
        if (fill > 0f && ScissorStack.push(scissor.set(x, y, width * fill, height))) {
            drawSegments(segment, gap, slant);
            ScissorStack.pop();
        }
        Draw.reset();
    }

    private void drawSegments(float segmentWidth, float gap, float slant) {
        for (int index = 0; index < segments; index++) {
            float left = x + index * (segmentWidth + gap);
            float right = left + segmentWidth;
            Fill.quad(index == 0 ? x : left - slant, y, left + slant, y + height,
                    index == segments - 1 ? x + width : right + slant, y + height, right - slant, y);
        }
    }
}

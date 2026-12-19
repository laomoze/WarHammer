package wh.graphics;

import arc.Core;
import arc.Events;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.graphics.gl.Shader;
import arc.math.Mathf;
import mindustry.game.EventType.Trigger;
import mindustry.graphics.Layer;

public class FlameShader extends Shader {
    private static final float loopTime = 240f;
    private static final float layer = Layer.effect + 0.015f;

    public FlameShader() {
        super(WHShaders.mv("alphacutV"), WHShaders.mf("whFlame"));
        Events.run(Trigger.draw, () -> Draw.drawRange(layer, () -> Draw.shader(this), Draw::shader));
    }

    public static void draw(float x, float y, float size, float time, int seed) {
        draw(x, y, size, time, seed, 1f, false);
    }

    public static void draw(float x, float y, float size, float time, int seed, float alpha, boolean plasma) {
        if (WHShaders.flame == null || size <= 0f || alpha <= 0f) return;
        Draw.z(layer);
        Draw.color(Mathf.randomSeed(seed), (time % loopTime) / loopTime, plasma ? 1f : 0f, alpha);
        Draw.rect(Core.atlas.white(), x, y + size * 0.17f, size, size);
        Draw.color();
    }

    @Override
    public void apply() {
        TextureRegion region = Core.atlas.white();
        setUniformf("u_region", region.u, region.v, region.u2, region.v2);
        setUniformf("u_loopTime", loopTime);
    }
}

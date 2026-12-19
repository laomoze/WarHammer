package wh.graphics;

import arc.Events;
import arc.graphics.Blending;
import arc.graphics.Color;
import arc.graphics.Gl;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.gl.FrameBuffer;
import arc.graphics.gl.Shader;
import mindustry.Vars;
import mindustry.game.EventType.DisposeEvent;
import mindustry.game.EventType.Trigger;
import mindustry.graphics.Layer;
import wh.content.WHContent;
import wh.core.WHSettings;
import wh.graphics.render.CarrierDebugHud;

import static arc.Core.graphics;
import static arc.Core.settings;

public class MainRenderer{
    public static MainRenderer renderer;
    private static final Blending premultiplied = new Blending(Gl.one, Gl.oneMinusSrcAlpha, Gl.one, Gl.oneMinusSrcAlpha);

    public FrameBuffer buffer = new FrameBuffer();
    public FrameBuffer buffer2 = new FrameBuffer();
    public int width, height;
    private boolean shieldQueued, pixelate;
    private final Runnable beginDistortion = this::beginDistortion;
    private final Runnable endDistortion = this::endDistortion;
    private final Shader[] passes = new Shader[3];
    private int passCount;

    private final float[] holes = new float[WHShaders.maxHoles * 4];
    private final float[] strengths = new float[WHShaders.maxHoles];
    private final float[] alphas = new float[WHShaders.maxHoles];
    private int holeCount;
    private float holeScale;

    protected MainRenderer(){
        Events.run(Trigger.draw, this::draw);
        Events.on(DisposeEvent.class, event -> {
            buffer.dispose();
            buffer2.dispose();
        });
        WHEffectBloom.init();
    }

    public static void init() {
        if (Vars.headless || renderer != null) return;
        renderer = new MainRenderer();
        if (WHShaders.holeShader == null) WHShaders.createHoleShader();
    }

    public void draw(){
        WHEffectBloom.beginFrame();
        width = graphics.getWidth();
        height = graphics.getHeight();
        shieldQueued = false;
        pixelate = settings.getBool("pixelate");
        if (pixelate) {
            holeCount = 0;
        } else {
            Draw.draw(Layer.floor - 8f, beginDistortion);
            Draw.draw(Layer.effect + 0.03f, endDistortion);
        }
        if (WHSettings.carrierDebugHud()) CarrierDebugHud.draw();
    }

    public static float shieldLayer() {
        // 同一帧的护盾共用一次全屏绘制。
        if (renderer != null && !renderer.shieldQueued) {
            renderer.shieldQueued = true;
            renderer.drawShader(WHShaders.hexagonalShield, WHContent.HEXAGONAL_SHIELD, 1f);
        }
        return WHContent.HEXAGONAL_SHIELD;
    }

    public void drawShader(Shader shader, float layer, float range){
        if (shader == null) return;
        Draw.drawRange(layer, range, () -> {
            buffer2.resize(width, height);
            buffer2.begin(Color.clear);
        }, () -> {
            buffer2.end();
            buffer2.blit(shader);
        });
    }

    // 缓冲里的颜色已经乘过透明度，合成时不能再乘一次。
    public static void blitPremultiplied(FrameBuffer source, Shader shader) {
        Blending previousBlending = Draw.getBlend();
        Draw.flush();
        premultiplied.apply();
        try {
            source.blit(shader);
        } finally {
            previousBlending.apply();
        }
    }

    public static void addShockCircle(float x, float y, float r, float lifetime){
        if (WHShaders.convex != null) addShockCircle(x, y, r, lifetime, WHShaders.convex.strength);
    }

    public static void addShockCircle(float x, float y, float r, float lifetime, float strength){
        if (WHShaders.convex == null) return;
        float scaledStrength = strength * distortionScale();
        if (scaledStrength > 0.0001f) WHShaders.convex.add(x, y, r, lifetime, scaledStrength);
    }

    public static void addShockRect(float x, float y, float length, float width, float angle, float lifetime){
        if (WHShaders.convexRect != null)
            addShockRect(x, y, length, width, angle, lifetime, WHShaders.convexRect.strength);
    }

    public static void addShockRect(float x, float y, float length, float width, float angle, float lifetime, float strength){
        if (WHShaders.convexRect == null) return;
        float scaledStrength = strength * distortionScale();
        if (scaledStrength > 0.0001f)
            WHShaders.convexRect.addRect(x, y, length, width, angle, lifetime, scaledStrength);
    }

    private static float distortionScale() {
        if(Vars.headless || !WHSettings.distortionEnabled()) return 0f;
        return WHSettings.distortionStrengthScale();
    }

    public static void addBlackHole(float x, float y, float inRadius, float outRadius, float alpha){
        addBlackHole(x, y, inRadius, outRadius, alpha, 1f);
    }

    public static void addBlackHole(float x, float y, float inRadius, float outRadius){
        addBlackHole(x, y, inRadius, outRadius, 1f, 1f);
    }

    public static void addBlackHole(float x, float y, float inRadius, float outRadius, float alpha, float strength){
        if (renderer == null || renderer.pixelate || inRadius > outRadius || outRadius <= 0f) return;
        renderer.addHole(x, y, inRadius, outRadius, alpha, strength);
    }

    private void addHole(float x, float y, float inRadius, float outRadius, float alpha, float strength) {
        if (holeCount >= WHShaders.maxHoles) return;
        if (holeCount == 0) holeScale = distortionScale();

        int offset = holeCount * 4;
        holes[offset] = x;
        holes[offset + 1] = y;
        holes[offset + 2] = inRadius;
        holes[offset + 3] = outRadius;
        strengths[holeCount] = Math.max(strength, 0.0001f) * holeScale;
        alphas[holeCount++] = alpha;
    }

    private void beginDistortion() {
        passCount = 0;
        if (buffer.isBound()) return;

        if (holeCount > 0 && holeScale > 0f && WHShaders.holeShader != null) {
            if (holeCount > WHShaders.MaxCont) WHShaders.createHoleShader(holeCount);
            var shader = WHShaders.holeShader;
            shader.count = Math.min(holeCount, WHShaders.MaxCont);
            shader.blackHoles = holes;
            shader.blackHoleStrengths = strengths;
            passes[passCount++] = shader;
        }
        if (WHShaders.convex != null && WHShaders.convex.hasVisible()) passes[passCount++] = WHShaders.convex;
        if (WHShaders.convexRect != null && WHShaders.convexRect.hasVisible())
            passes[passCount++] = WHShaders.convexRect;
        if (passCount == 0) return;

        buffer.resize(width, height);
        if (passCount > 1) buffer2.resize(width, height);
        buffer.begin(Color.clear);
    }

    private void endDistortion() {
        if (passCount > 0) {
            if (!buffer.isBound()) {
                holeCount = 0;
                return;
            }
            buffer.end();
            // 两张图交替读写，最后一步直接画到屏幕。
            FrameBuffer source = buffer;
            for (int index = 0; index < passCount - 1; index++) {
                FrameBuffer target = source == buffer ? buffer2 : buffer;
                target.begin(Color.clear);
                blitPremultiplied(source, passes[index]);
                target.end();
                source = target;
            }
            blitPremultiplied(source, passes[passCount - 1]);
        }

        if (holeCount == 0) return;
        for (int index = 0; index < holeCount; index++) {
            int offset = index * 4;
            Draw.color(Color.black, alphas[index]);
            Fill.circle(holes[offset], holes[offset + 1], holes[offset + 2] * 1.5f);
        }
        Draw.color();
        holeCount = 0;
    }
}

package wh.graphics.render;

import arc.Core;
import arc.Events;
import arc.graphics.Blending;
import arc.graphics.Color;
import arc.graphics.GL20;
import arc.graphics.g2d.*;
import arc.graphics.gl.FrameBuffer;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.util.Tmp;
import arc.util.pooling.Pool;
import arc.util.pooling.Pools;
import mindustry.entities.Effect;
import mindustry.entities.Effect.EffectContainer;
import mindustry.game.EventType.DisposeEvent;
import mindustry.game.EventType.ResetEvent;
import mindustry.gen.Unit;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import mindustry.type.UnitType;
import mindustry.world.blocks.environment.Floor;
import mindustry.world.blocks.payloads.UnitPayload;
import wh.content.WHContent;
import wh.content.WHFx;
import wh.graphics.*;
import wh.util.WHUtils;

import static mindustry.Vars.world;

/**
 * 单位折跃、载荷裁切和线性拉伸。
 */
public final class WarpUnitRender {
    public static final float warpChargeTime = 12f;
    private static final float arrivalTime = 40f, arrivalShockTime = 21f, arrivalFlashTime = 9f;
    private static final float departureTime = 52f, departureLaunchTime = 8f, departureFlashTime = 8f;
    private static final float departureGateHold = 13f, departureGateEnd = 32f;
    private static final float riftRingTime = 70f, riftRingOpen = 12f, riftRingHold = 29f;
    private static final float riftImpactTime = 35f, riftFlashTime = 11f, riftEmberTime = 18f, riftSnapTime = 25f;
    private static final float riftSnapFlashTime = 7f, gateFlashTime = 15f;
    private static final float seamTime = 19f;
    private static FrameBuffer buffer;
    private static SpriteBatch batch;
    private static final TextureRegion slice = new TextureRegion();
    private static final TextureRegion shadow = new TextureRegion();
    private static final Pool<Request> requests = Pools.get(Request.class, Request::new);
    private static final Blending premultiplied = new Blending(GL20.GL_ONE, GL20.GL_ONE_MINUS_SRC_ALPHA,
            GL20.GL_ONE, GL20.GL_ONE_MINUS_SRC_ALPHA);

    private WarpUnitRender() {
    }

    static {
        Events.on(ResetEvent.class, event -> {
            if (buffer != null) {
                buffer.dispose();
                buffer = null;
            }
        });
        Events.on(DisposeEvent.class, event -> {
            if (buffer != null) {
                buffer.dispose();
                buffer = null;
            }
            if (batch != null) {
                batch.dispose();
                batch = null;
            }
        });
    }

    public static float length(UnitType type) {
        return type.fullIcon == null ? type.hitSize : Math.max(type.hitSize, type.fullIcon.height * type.fullIcon.scl());
    }

    public static float width(UnitType type) {
        return type.fullIcon == null ? type.hitSize : Math.max(type.hitSize, type.fullIcon.width * type.fullIcon.scl());
    }

    /**
     * gateOffset 是裂口相对舰体中心的前向距离，按拉伸后的尺寸计算。
     */
    public static void draw(UnitPayload payload, float x, float y, float rotation, float stretch, float gateOffset) {
        Unit unit = payload.unit;
        float halfHull = length(unit.type) * 0.5f;
        float exhaust = unit.type.flying && !unit.type.engines.isEmpty() ? halfHull * 1.2f : 0f;
        float captureHeight = 2f * halfHull + exhaust;
        float stretchedHeight = captureHeight * stretch;
        float nose = halfHull * stretch;

        // 从前端到后端，只画已经穿过裂口的部分。
        float visible = Mathf.clamp((nose - gateOffset) / stretchedHeight);
        if (visible <= 0f) return;

        float z = Draw.z();
        drawShadow(unit, x, y, rotation, stretch, gateOffset);
        Draw.z(z);

        Request request = requests.obtain();
        request.unit = unit;
        request.x = x;
        request.y = y;
        request.rotation = rotation;
        request.z = z;
        request.width = width(unit.type) * 1.12f;
        request.height = captureHeight;
        request.halfHull = halfHull;
        request.visible = visible;
        request.visibleHeight = stretchedHeight * visible;
        request.middle = nose - request.visibleHeight * 0.5f;
        Draw.draw(z, request);
    }

    private static void drawShadow(Unit unit, float x, float y, float rotation, float stretch, float gateOffset) {
        UnitType type = unit.type;
        TextureRegion region = type.shadowRegion;
        float height = (region != null && region.found() ? region.height * region.scl() : length(type)) * stretch;
        float visible = Mathf.clamp(0.5f - gateOffset / height);
        if (visible <= 0f) return;

        // 阴影单独投到地图上，沿同一裂口裁切，避免把地面阴影画进舰体纹理。
        float middle = height * (1f - visible) * 0.5f;
        float sx = x + Angles.trnsx(rotation, middle);
        float sy = y + Angles.trnsy(rotation, middle);
        float z = Draw.z();
        if (type.flying || type.shadowElevation > 0f) {
            Draw.z(Math.min(Layer.darkness, z - 1f));
            float elevation = Mathf.clamp(unit.elevation, type.shadowElevation, 1f) * type.shadowElevationScl;
            float px = sx + UnitType.shadowTX * elevation;
            float py = sy + UnitType.shadowTY * elevation;
            Floor floor = world.floorWorld(px, py);
            if (floor != null && floor.canShadow && region != null && region.found()) {
                shadow.set(region);
                shadow.v2 = Mathf.lerp(region.v, region.v2, visible);
                Draw.color(Pal.shadow);
                Draw.rect(shadow, px, py, region.width * region.scl(), height * visible, rotation - 90f);
            }
        }
        if (type.drawSoftShadow && type.softShadowRegion != null && type.softShadowRegion.found()) {
            Draw.z(Math.min(z - 0.18f, Layer.bullet - 1f));
            type.drawSoftShadow(sx, sy, rotation, visible);
        }
        Draw.color();
    }

    private static class Request implements Runnable {
        Unit unit;
        float x, y, rotation, z, width, height, halfHull, visible, middle, visibleHeight;

        @Override
        public void run() {
            try {
                FrameBuffer buffer = capture(unit, x, y, z, width, height, halfHull);
                slice.set(buffer.getTexture());
                // 缓冲纹理的 V 轴朝上，舰艏在 V=1。
                slice.v = 1f;
                slice.v2 = 1f - visible;
                Blending blend = Draw.getBlend();
                float scaleX = Draw.xscl, scaleY = Draw.yscl;
                Draw.reset();
                Draw.blend(premultiplied);
                Draw.rect(slice, x + Angles.trnsx(rotation, middle), y + Angles.trnsy(rotation, middle),
                        width, visibleHeight, rotation - 90f);
                Draw.flush();
                Draw.blend(blend);
                Draw.scl(scaleX, scaleY);
            } finally {
                unit = null;
                requests.free(this);
            }
        }
    }

    private static FrameBuffer capture(Unit unit, float x, float y, float z, float width, float height, float halfHull) {
        UnitType type = unit.type;
        int pixelsX = Mathf.clamp(Mathf.ceil(width * 2f), 64, 1024);
        int pixelsY = Mathf.clamp(Mathf.ceil(height * 2f), 64, 1536);
        Draw.flush();
        if (batch == null) batch = new SpriteBatch();
        if (buffer == null) {
            buffer = new FrameBuffer(pixelsX, pixelsY);
        } else if (buffer.getWidth() < pixelsX || buffer.getHeight() < pixelsY) {
            // 缓冲按需增大，复用到下一次重置。
            buffer.resize(Math.max(pixelsX, buffer.getWidth()), Math.max(pixelsY, buffer.getHeight()));
        }
        Batch previous = Core.batch;
        float scaleX = Draw.xscl, scaleY = Draw.yscl;
        float color = Draw.getColorPacked(), mix = Draw.getMixColorPacked();
        float stroke = Lines.getStroke();
        float oldX = unit.x, oldY = unit.y, oldRotation = unit.rotation;
        float oldVX = unit.vel.x, oldVY = unit.vel.y;
        boolean softShadow = type.drawSoftShadow;
        float shadowAlpha = unit.shadowAlpha;
        float drownTime = unit.drownTime;

        buffer.begin(Color.clear);
        try {
            Core.batch = batch;
            // 主画面正在输出，载荷另排一次图层，保留炮口、引擎和舰体的遮挡。
            Draw.sort(true);
            Draw.blend();
            Draw.proj(x - width / 2f, y + halfHull - height, width, height);
            Draw.reset();
            unit.set(x, y);
            WHUtils.setSpawnRotation(unit, 90f);
            unit.vel.rotate(90f - oldRotation);
            Draw.z(z);
            type.drawSoftShadow = false;
            // 保留载荷单位的高度，让引擎按正常顺序绘制。
            type.draw(unit);
            Draw.flush();
        } finally {
            Core.batch = previous;
            type.drawSoftShadow = softShadow;
            unit.shadowAlpha = shadowAlpha;
            unit.drownTime = drownTime;
            unit.set(oldX, oldY);
            WHUtils.setSpawnRotation(unit, oldRotation);
            unit.vel.set(oldVX, oldVY);
            buffer.end();
            Draw.color(color);
            Draw.mixcol(mix);
            Draw.scl(scaleX, scaleY);
            Lines.stroke(stroke);
            Draw.z(z);
        }
        return buffer;
    }

    public static final Effect charge = new WHEffect(warpChargeTime, 2000f, e -> {
        if (!(e.data instanceof UnitType type)) return;
        float size = Math.max(type.hitSize, width(type) * 0.75f);
        float tail = Math.max(length(type), size);
        float pull = e.fin() * e.fin();
        Draw.z((type.flying ? type.flyingLayer : type.groundLayer) - 0.16f);
        Draw.color(e.color, Color.white, 0.52f);
        int sparks = e.particles(e.id, 11);
        for (int i = 0; i < sparks; i++) {
            long seed = e.id * 31L + i * 7L;
            float side = size * Mathf.randomSeed(seed, -1.35f, 1.35f) * (1f - pull);
            float front = tail * Mathf.randomSeed(seed + 1, -2.35f, 0.62f) * (1f - pull);
            float px = e.x + Angles.trnsx(e.rotation, front, side);
            float py = e.y + Angles.trnsy(e.rotation, front, side);
            float angle = Angles.angle(px, py, e.x, e.y);
            Draw.alpha(0.36f + 0.56f * pull);
            WHFill.tri(px, py, Math.max(0.9f, size * 0.018f) * (0.6f + pull), size * 0.52f * e.fin(), angle + 180f);
        }
        Draw.reset();
    });

    // 抵达时先亮起一道短闪光，再把冲击波和四向箭头推向外侧。
    public static final Effect arrival = new WHEffect(arrivalTime, 2000f, e -> {
        if (!(e.data instanceof UnitType type)) return;
        float layer = type.flying ? type.flyingLayer : type.groundLayer;
        float size = Math.max(type.hitSize, width(type) * 0.75f);
        float wave = Mathf.curve(e.time, 0f, arrivalShockTime);
        float spread = Interp.pow3Out.apply(wave);
        float flash = 1f - Mathf.curve(e.time, 0f, arrivalFlashTime);

        if (wave < 1f) {
            Draw.z(layer - 0.04f);
            Draw.color(e.color, Color.white, (1f - wave) * 0.8f);
            Draw.alpha(1f - wave);
            Lines.stroke(Mathf.clamp(size * 0.09f, 1.5f, 8f) * (1f - wave));
            WHLines.circle(e.x, e.y, size * (0.45f + 1.82f * spread));
        }

        if (flash > 0f) {
            float hull = length(type);
            Draw.z(layer - 0.13f);
            Draw.color(e.color, Color.white, 0.5f + 0.42f * flash);
            Draw.alpha(flash);
            WHFill.tri(e.x, e.y, size * 0.58f * flash, hull * (0.7f + 1.65f * flash), e.rotation + 180f);
            WHFill.tri(e.x, e.y, size * 0.58f * flash, hull * (0.42f + 0.88f * flash), e.rotation);

            Draw.z(layer + 0.05f);
            Draw.color(Color.white);
            Draw.alpha(flash);
            WHFill.tri(e.x, e.y, size * 0.24f * flash, size * (0.48f + flash), e.rotation + 90f);
            WHFill.tri(e.x, e.y, size * 0.24f * flash, size * (0.48f + flash), e.rotation - 90f);
            Drawf.light(e.x, e.y, size * (1.4f + 2.6f * flash), e.color, flash);
        }

        // 贴图尖端朝上，沿用旧版的径向角减 90°，让箭头始终朝外。
        TextureRegion arrow = WHContent.pointerRegion;
        float fade = e.fout();
        float distance = size * (1.03f + 1.65f * spread);
        float arrowSize = Mathf.clamp(size * 0.85f, 14f, 64f) * (0.65f + 0.35f * fade);
        Draw.z(layer + 0.04f);
        Draw.color(e.color, Color.white, 0.52f + 0.38f * flash);
        Draw.alpha(fade);
        for (int i = 0; i < 4; i++) {
            float angle = e.rotation + i * 90f;
            float ax = e.x + Angles.trnsx(angle, distance), ay = e.y + Angles.trnsy(angle, distance);
            Draw.rect(arrow, ax, ay, arrowSize * arrow.width / arrow.height, arrowSize, angle - 90f);
        }
        Draw.reset();
    });

    public static void arrive(float x, float y, float rotation, Color color, UnitType type) {
        if (!arrival.shouldCreate() || world.isGenerating()) return;
        arrival.at(x, y, rotation, color, type);
        MainRenderer.addShockCircle(x, y, Math.max(type.hitSize * 2f, width(type)), arrivalShockTime, 1.45f);
        Effect.shake(Mathf.clamp(type.hitSize / 13f, 2.5f, 10f), arrivalShockTime, x, y);
    }

    public static void leave(Unit unit) {
        if (!departure.shouldCreate() || world.isGenerating()) return;
        float layer = unit.isFlying() ? unit.type.flyingLayer : unit.type.groundLayer;
        departure.at(unit.x, unit.y, unit.rotation, unit.team.color, new Departure(unit.type, layer));
        MainRenderer.addShockCircle(unit.x, unit.y, Math.max(unit.hitSize * 2f, width(unit.type)), arrivalShockTime, 1.3f);
        Effect.shake(Mathf.clamp(unit.hitSize / 16f, 2f, 8f), arrivalShockTime, unit.x, unit.y);
    }

    private static class Departure {
        final UnitType type;
        final float layer;

        Departure(UnitType type, float layer) {
            this.type = type;
            this.layer = layer;
        }
    }

    public static final Effect riftOpen = new WHEffect(riftRingTime, 2400f, e -> {
        if (!(e.data instanceof UnitType type)) return;
        float open = Mathf.curve(e.time, 0f, riftRingOpen) * (1f - Mathf.curve(e.time, riftRingHold, riftRingTime));
        float layer = type.flying ? type.flyingLayer : type.groundLayer;
        drawRing(e, e.x, e.y, width(type) * 0.62f, layer, open, 0f);
    });

    public static final Effect riftImpact = new WHEffect(riftImpactTime, 2400f, e -> {
        if (!(e.data instanceof UnitType type)) return;
        float size = width(type) * 0.62f;
        float layer = type.flying ? type.flyingLayer : type.groundLayer;
        float flash = 1f - Mathf.curve(e.time, 0f, riftFlashTime);
        if (flash > 0f) {
            Draw.z(layer + 0.055f);
            Draw.color(e.color, Color.white, 0.7f);
            Draw.alpha(flash);
            float stroke = Mathf.clamp(size * 0.06f, 1f, 10f) * flash;
            WHFill.tri(e.x, e.y, stroke, size * 1.35f, e.rotation + 90f);
            WHFill.tri(e.x, e.y, stroke, size * 1.35f, e.rotation - 90f);
        }
        drawImpact(e, e.x, e.y, size, layer, e.time);
    });

    public static final Effect riftEmber = WHFx.square(riftEmberTime, Pal.lightOrange, 6, 20, 5)
            .layer(Layer.flyingUnit + 0.06f);
    public static final Effect riftSeam = WHFx.hitSparkAng(seamTime, Pal.lightOrange, Pal.lighterOrange, 3, 30, 65f, 1.5f, 10)
            .layer(Layer.flyingUnit + 0.07f);
    public static final Effect riftTrail = WHFx.trailCircleHitSpark(riftSnapTime, Pal.lightOrange, 8, 50, 1.3f, 6f)
            .layer(Layer.flyingUnit + 0.06f);

    public static final Effect riftClose = new WHEffect(riftSnapFlashTime, 2400f, e -> {
        if (!(e.data instanceof UnitType type)) return;
        float flash = e.fout();
        float stroke = Mathf.clamp(type.hitSize * 0.025f, 0.8f, 5f) * flash;
        Draw.z((type.flying ? type.flyingLayer : type.groundLayer) + 0.06f);
        Draw.color(Pal.lightOrange, Color.white, flash * 0.85f);
        Draw.alpha(flash);
        WHFill.tri(e.x, e.y, stroke, type.hitSize * 0.94f * flash, e.rotation + 90f);
        WHFill.tri(e.x, e.y, stroke, type.hitSize * 0.71f * flash, e.rotation - 90f);
    });

    public static final Effect departure = new WHEffect(departureTime, 2400f, e -> {
        if (!(e.data instanceof Departure data)) return;
        float length = length(data.type);
        float size = width(data.type) * 0.62f;
        float gateX = e.x + Angles.trnsx(e.rotation, length * 0.55f);
        float gateY = e.y + Angles.trnsy(e.rotation, length * 0.55f);
        float pull = Mathf.curve(e.time, 0f, departureLaunchTime);
        float open = pull * (1f - Mathf.curve(e.time, departureGateHold, departureGateEnd));

        // 光束在起点短暂聚拢，随后加速拉长，经过裂口时压成一条亮线。
        float flash = 1f - Mathf.curve(e.time, departureLaunchTime, departureLaunchTime + departureFlashTime);
        if (flash > 0f) {
            float travel = length * 0.55f * pull * pull;
            float px = e.x + Angles.trnsx(e.rotation, travel), py = e.y + Angles.trnsy(e.rotation, travel);
            float stroke = size * (0.07f + 0.42f * (1f - pull)) * flash;
            float tail = length * (0.55f + 1.65f * pull) * flash;
            float tip = length * (0.25f + 0.65f * pull) * flash;
            Draw.z(data.layer + 0.01f);
            Draw.color(e.color, Color.white, 0.35f + 0.42f * pull);
            Draw.alpha(flash);
            WHFill.tri(px, py, stroke, tail, e.rotation + 180f);
            WHFill.tri(px, py, stroke, tip, e.rotation);
            Draw.color(Color.white);
            Draw.alpha(flash * flash);
            WHFill.tri(px, py, stroke * 0.35f, tail * 0.82f, e.rotation + 180f);
            WHFill.tri(px, py, stroke * 0.35f, tip * 0.7f, e.rotation);
            Drawf.light(px, py, size * (1.8f + 1.4f * pull), e.color, flash);
        }
        float impact = e.time - departureLaunchTime;
        float light = impact < 0f ? 0f : 1f - Mathf.clamp(impact / gateFlashTime);
        drawRing(e, gateX, gateY, size, data.layer, open, light);
        drawExit(e, gateX, gateY, size, data.layer, open, light);
        drawImpact(e, gateX, gateY, size, data.layer, impact);
    });

    private static void drawRing(EffectContainer effect, float x, float y, float size, float layer, float open, float flash) {
        if (open <= 0.001f) return;
        // 外圈绕裂口旋转。远半圈在舰体后，近半圈在舰体前。
        float radius = size * (1.42f + 0.2f * (1f - open) + 0.16f * flash);
        float tilt = 0.24f + Mathf.sinDeg(effect.time * 2.3f) * 0.15f;
        float ringAngle = effect.rotation + 90f + Mathf.sinDeg(effect.time * 1.6f) * 24f;
        float stroke = Mathf.clamp(size * 0.02f, 1.3f, 5.2f) * open;
        for (int i = 0; i < 36; i++) {
            int part = i % 12;
            if (part >= 9) continue;
            float angle = i * 10f + effect.time * 2.6f;
            boolean front = Mathf.sinDeg(angle + 5f) > 0f;
            Draw.z(layer + (front ? 0.025f : -0.16f));
            Lines.stroke(stroke * Mathf.sinDeg((part + 0.5f) * 20f));
            Draw.color(effect.color, Color.white, part == 4 ? 0.4f : 0.12f);
            Draw.alpha(open * (front ? 0.82f : 0.40f));
            Tmp.v1.trns(ringAngle, radius * Mathf.cosDeg(angle), radius * tilt * Mathf.sinDeg(angle));
            Tmp.v2.trns(ringAngle, radius * Mathf.cosDeg(angle + 10f), radius * tilt * Mathf.sinDeg(angle + 10f));
            Lines.line(x + Tmp.v1.x, y + Tmp.v1.y, x + Tmp.v2.x, y + Tmp.v2.y, false);
        }
    }

    private static void drawExit(EffectContainer effect, float x, float y, float size, float layer, float open, float flash) {
        if (open <= 0.001f) return;
        float side = effect.rotation + 90f;
        Color tint = effect.color;
        // 裂口沿舰宽打开，白亮的边缘只在穿越的一小段时间出现。
        float half = size * open * (0.93f + 0.32f * flash);
        float width = Mathf.clamp(size * 0.024f, 1f, 7f) * open;
        Draw.z(layer - 0.04f);
        Draw.color(tint);
        Draw.alpha(open * (0.30f + 0.58f * flash));
        WHFill.tri(x, y, width * (1f + 6f * flash), half, side);
        WHFill.tri(x, y, width * (1f + 6f * flash), half, side + 180f);
        LocalGlow.flare(x, y, side, half, width * (1.6f + 3f * flash), tint, open * (0.22f + 0.65f * flash));

        Draw.z(layer + 0.055f);
        Draw.color(tint, Color.white, 0.2f + 0.8f * flash);
        Draw.alpha(open * (0.48f + 0.52f * flash));
        float lastX = x + Angles.trnsx(side, -half);
        float lastY = y + Angles.trnsy(side, -half);
        for (int i = 1; i <= 12; i++) {
            float offset = half * (i / 6f - 1f);
            float edge = Mathf.sinDeg(i * 15f);
            float jitter = Mathf.sinDeg(effect.time * 43f + i * 140f) * width * (0.2f + flash) * edge;
            float px = x + Angles.trnsx(side, offset, jitter);
            float py = y + Angles.trnsy(side, offset, jitter);
            Lines.stroke(width * (0.2f + 1.3f * flash) * Mathf.sinDeg((i - 0.5f) * 15f));
            Lines.line(lastX, lastY, px, py, false);
            lastX = px;
            lastY = py;
        }
    }

    private static void drawImpact(EffectContainer effect, float x, float y, float size, float layer, float impact) {
        if (impact < 0f || impact >= riftImpactTime) return;
        float side = effect.rotation + 90f;
        Color tint = effect.color;
        float flash = 1f - Mathf.clamp(impact / gateFlashTime);
        float fin = impact / riftImpactTime;
        float fade = 1f - fin;
        float spread = 1f - fade * fade * fade;

        // 烟尘压在舰体下面，从裂口向两端散开。
        Draw.z(layer - 0.08f);
        Draw.color(Color.darkGray, tint, fade * 0.34f);
        int smoke = Mathf.clamp((int) (size * 0.14f), 3, 14);
        for (int i = 0; i < smoke; i++) {
            long seed = effect.id * 17L + i * 5;
            float offset = size * Mathf.randomSeed(seed, -1f, 1f) * (0.65f + spread * 0.62f);
            float push = size * Mathf.randomSeed(seed + 1, -0.16f, 0.36f) * spread;
            Draw.alpha(fade * spread * 0.72f);
            Fill.circle(x + Angles.trnsx(side, offset, push), y + Angles.trnsy(side, offset, push),
                    size * Mathf.randomSeed(seed + 2, 0.035f, 0.105f) * (0.28f + spread));
        }

        Draw.z(layer + 0.065f);
        Draw.color(tint, Color.white, 0.22f + 0.55f * flash);
        Draw.alpha(fade * fade);
        Lines.stroke(Mathf.clamp(size * 0.032f, 1f, 9f) * fade * fade);
        Lines.ellipse(56, x, y, size * (0.7f + spread * 1.7f), size * (0.08f + spread * 0.62f), side);

        Drawf.light(x, y, size * 2.8f * fade, tint, 0.7f * fade);
    }
}

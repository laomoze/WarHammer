package wh.graphics;

import arc.Core;
import arc.Events;
import arc.graphics.Blending;
import arc.graphics.Camera;
import arc.graphics.Color;
import arc.graphics.Gl;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.graphics.g2d.TextureRegion;
import arc.graphics.gl.FrameBuffer;
import arc.graphics.gl.Shader;
import arc.math.Angles;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.struct.FloatSeq;
import arc.util.Log;
import arc.util.Tmp;
import arc.util.pooling.Pool;
import arc.util.pooling.Pools;
import mindustry.Vars;
import mindustry.game.EventType;
import mindustry.graphics.Layer;
import mindustry.graphics.Trail;
import wh.core.WHSettings;
import wh.graphics.trail.TrailEffect.CTrail;
import wh.graphics.trail.WHBloomTrail;
import wh.util.struct.SeqF;
import wh.util.struct.Vec2Seq;

public final class WHEffectBloom {
    public static float blurRadius = 2.15f;
    public static float compositeStrength = 0.82f;
    public static float coreStrength = 0.06f;
    public static float coreWhiteness = 0.05f;
    public static float bloomCompression = 0.8f;
    public static float ringSoftness = 1.5f;
    public static float coneElevation = 6f, coneNearScale = 1.15f, coneHeight = 0.22f;
    public static float coneMaxPerspective = 0.45f, coneParallaxLimit = 0.15f;
    public static float coneSideIntensity = 0.55f;
    public static float lineGlowWidthScale = 5f, lineGlowCorePower = 5f, lineGlowHalo = 0.3f;
    public static int resolutionScale = 2;
    /**
     * Screen-space trail width in pixels at which Bloom fades in fully.
     */
    public static float trailBloomFullPixels = 3f, trailBloomMinPixels = 1f;
    private static final SeqF<Source> sources = new SeqF<>();
    private static final SeqF<WHBeam.DrawRequest> beams = new SeqF<>();
    private static final Pool<Source> pool = Pools.get(Source.class, Source::new);
    // 底色越亮，能补的光越少。保留场景原来的透明度。
    private static final Blending screen = new Blending(Gl.oneMinusDstColor, Gl.one, Gl.zero, Gl.one);
    private static FrameBuffer source, blurred;
    private static BlurShader shader;
    private static ShapeShader shapeShader;
    private static boolean shapeShaderFailed;
    private static boolean failed;
    private static boolean frameReady, hasCamera, hasEnergyLines, hasDepthRings, hasFlares;
    private static float frameStrength, viewLeft, viewRight, viewBottom, viewTop, viewPadding;
    private static float worldToScreen = 1f;
    private static final int coneTableSize = 128, coneTableMask = coneTableSize - 1;
    private static final float[] coneCos = new float[coneTableSize + 1];
    private static final float[] coneSin = new float[coneTableSize + 1];
    private static final float[] coneShade = new float[coneTableSize];

    static {
        for (int i = 0; i < coneTableSize; i++) {
            float angle = i * 360f / coneTableSize;
            coneCos[i] = Mathf.cosDeg(angle);
            coneSin[i] = Mathf.sinDeg(angle);
            coneShade[i] = 0.65f + 0.2f * coneSin[i] + 0.15f * Mathf.cosDeg(angle * 2f);
        }
        coneCos[coneTableSize] = coneCos[0];
        coneSin[coneTableSize] = coneSin[0];
    }

    private WHEffectBloom() {
    }

    public static void init() {
        if (!Vars.headless) {
            Events.run(EventType.Trigger.update, WHEffectBudget::beginUpdate);
            Events.run(EventType.Trigger.draw,
                    () -> Draw.draw(Layer.overlayUI - 0.01f, WHEffectBloom::render));
            Events.on(EventType.DisposeEvent.class, event -> dispose());
        }
    }

    public static void beginFrame() {
        WHEffectBudget.beginRender();
        frameReady = true;
        frameStrength = !Vars.headless && WHSettings.effectBloomEnabled() ? WHSettings.effectBloomStrength() : 0f;
        Camera camera = Core.camera;
        hasCamera = camera != null && Core.graphics != null;
        if (hasCamera) {
            worldToScreen = Core.graphics.getWidth() / Math.max(camera.width, 0.001f);
            viewLeft = camera.position.x - camera.width / 2f;
            viewRight = camera.position.x + camera.width / 2f;
            viewBottom = camera.position.y - camera.height / 2f;
            viewTop = camera.position.y + camera.height / 2f;
            viewPadding = Math.max(1f, blurRadius * 2f) * Math.max(1, resolutionScale) * camera.width /
                    Math.max(1, Core.graphics.getWidth());
        }
    }

    public static void circle(float x, float y, float radius, Color color, float intensity) {
        if (radius <= 0f || !enabled(intensity) || !visible(x, y, x, y, radius)) return;
        Source s = pool.obtain();
        s.x = x;
        s.y = y;
        s.x2 = x;
        s.y2 = y;
        s.size = radius;
        s.kind = 0;
        s.budgetKind = WHEffectBudget.Kind.CORE;
        s.color.set(color).a(color.a * Math.min(intensity, 1f));
        submit(s);
    }

    public static void line(float x, float y, float x2, float y2, float width, Color color, float intensity) {
        if (width <= 0f || !enabled(intensity) || !visible(x, y, x2, y2, width)) return;
        Source s = pool.obtain();
        s.x = x;
        s.y = y;
        s.x2 = x2;
        s.y2 = y2;
        s.size = width;
        s.kind = 1;
        s.budgetKind = WHEffectBudget.Kind.PARTICLE;
        s.color.set(color).a(color.a * Math.min(intensity, 1f));
        submit(s);
    }

    public static void region(TextureRegion region, float x, float y, float rotation, float scaleX, float scaleY,
                              Color color, float intensity) {
        if (region == null || !region.found() || !enabled(intensity)) return;
        float width = region.width * region.scl() * scaleX;
        float height = region.height * region.scl() * scaleY;
        regionSized(region, x, y, width, height, rotation, color, intensity);
    }

    public static void regionSized(TextureRegion region, float x, float y, float width, float height, float rotation,
                                   Color color, float intensity) {
        if (region == null || !region.found() || width == 0f || height == 0f || !enabled(intensity)) return;
        if (!visible(x, y, x, y, Math.abs(width) + Math.abs(height))) return;
        Source s = pool.obtain();
        s.x = x;
        s.y = y;
        s.rotation = rotation;
        s.kind = 2;
        s.region = region;
        s.budgetKind = WHEffectBudget.Kind.CORE;
        s.x2 = width;
        s.y2 = height;
        s.color.set(color).a(color.a * Math.min(intensity, 1f));
        submit(s);
    }

    public static void ring(float x, float y, float radius, float width, Color color, float intensity) {
        width *= Math.max(0f, ringSoftness);
        if (radius <= 0f || width <= 0f || !enabled(intensity) || !visible(x, y, x, y, radius + width)) return;
        Source s = pool.obtain();
        s.x = x;
        s.y = y;
        s.size = radius;
        s.x2 = width;
        s.kind = 3;
        s.budgetKind = WHEffectBudget.Kind.RING;
        s.color.set(color).a(color.a * Math.min(intensity, 1f));
        submit(s);
    }

    public static void pseudo3dRing(float x, float y, float radius, float width, float yScale, float rotation,
                                    Color color, float intensity) {
        if (radius <= 0f || width <= 0f || !enabled(intensity) || !visible(x, y, x, y, radius + width)) return;
        Source s = pool.obtain();
        s.x = x;
        s.y = y;
        s.size = radius;
        s.x2 = width;
        s.y2 = yScale;
        s.rotation = rotation;
        s.kind = 5;
        s.budgetKind = WHEffectBudget.Kind.RING;
        s.color.set(color).a(color.a * Math.min(intensity, 1f));
        submit(s);
    }

    public static void depthRing(float x, float y, float radius, float width, Color color, float intensity) {
        depthRing(x, y, radius, width, color, intensity, Float.floatToIntBits(x) ^ Float.floatToIntBits(y));
    }

    public static void depthRing(float x, float y, float radius, float width, Color color, float intensity, int seed) {
        if (radius <= 0f || width <= 0f || !enabled(intensity)) return;
        ring(x, y, radius, width, color, intensity);
        if (coneSideIntensity <= 0f) return;
        float scale = Math.max(1.05f, coneNearScale) * (1f + Math.max(0f, coneMaxPerspective));
        if (!visible(x, y, x, y, radius * (scale + (scale - 1f) * 0.85f) + width)) return;
        Source s = pool.obtain();
        s.x = x;
        s.y = y;
        s.size = radius;
        s.kind = 8;
        s.seed = seed;
        s.budgetKind = WHEffectBudget.Kind.RING;
        s.color.set(color).a(color.a * Math.min(intensity, 1f));
        submit(s);
        hasDepthRings = true;
    }

    public static void energyLine(float x, float y, float x2, float y2, float width, Color color, float intensity) {
        if (width <= 0f || !enabled(intensity) || !visible(x, y, x2, y2, width * lineGlowWidthScale)) return;
        Source s = pool.obtain();
        s.x = x;
        s.y = y;
        s.x2 = x2;
        s.y2 = y2;
        s.size = width;
        s.kind = 7;
        s.budgetKind = WHEffectBudget.Kind.CORE;
        s.color.set(color).a(color.a * Math.min(intensity, 1f));
        submit(s);
        hasEnergyLines = true;
    }

    public static void polyline(Vec2Seq points, float width, Color color, float intensity,
                                float progress, float fadePoints) {
        if (points == null || points.size() < 2 || width <= 0f || !enabled(intensity)) return;
        float minX = Float.POSITIVE_INFINITY, minY = Float.POSITIVE_INFINITY;
        float maxX = Float.NEGATIVE_INFINITY, maxY = Float.NEGATIVE_INFINITY;
        FloatSeq coordinates = points.coordinates();
        for (int i = 0; i < points.size(); i++) {
            float x = coordinates.items[i * 2], y = coordinates.items[i * 2 + 1];
            minX = Math.min(minX, x);
            minY = Math.min(minY, y);
            maxX = Math.max(maxX, x);
            maxY = Math.max(maxY, y);
        }
        if (!visible(minX, minY, maxX, maxY, width)) return;
        Source s = pool.obtain();
        s.kind = 10;
        s.budgetKind = WHEffectBudget.Kind.PARTICLE;
        s.points = points;
        s.size = width;
        s.progress = Mathf.clamp(progress);
        s.fadePoints = Math.max(0.001f, fadePoints);
        s.color.set(color).a(color.a * Math.min(intensity, 1f));
        submit(s);
    }

    public static void horizontalFlare(float x, float y, float halfLength, float width, Color color, float intensity) {
        if (halfLength <= 0f || width <= 0f || !enabled(intensity) ||
                !visible(x, y, x, y, halfLength + width)) return;
        Source s = pool.obtain();
        s.x = x;
        s.y = y;
        s.x2 = halfLength;
        s.size = width;
        s.kind = 9;
        s.budgetKind = WHEffectBudget.Kind.FLARE;
        s.color.set(color).a(color.a * Math.min(intensity, 1f));
        submit(s);
        hasFlares = true;
    }

    static boolean largeEnoughForFlare(float size, float minimumPixels) {
        return !hasCamera || size * worldToScreen >= minimumPixels;
    }

    public static void trail(Trail trail, float x, float y, float extent, float width, Color color, float intensity) {
        if (trail == null || trail.size() == 0 || width <= 0f || !enabled(intensity) ||
                !visible(x, y, x, y, extent + width)) return;
        if (hasCamera) {
            float pixels = width * 2f * worldToScreen;
            float range = Math.max(0.001f, trailBloomFullPixels - trailBloomMinPixels);
            intensity *= Mathf.clamp((pixels - trailBloomMinPixels) / range);
            if (!enabled(intensity)) return;
        }
        Source s = pool.obtain();
        s.kind = 4;
        s.trail = trail;
        if (trail instanceof CTrail curved) curved.bloomWidth = width;
        s.size = width;
        s.budgetKind = WHEffectBudget.Kind.TRAIL;
        s.color.set(color).a(color.a * Math.min(intensity, 1f));
        submit(s);
    }

    static void beam(WHBeam.DrawRequest beam, float intensity) {
        if (!enabled(intensity)) return;
        WHEffectBudget.addBloom(WHEffectBudget.Kind.PARTICLE);
        beam.bloom = Math.min(intensity, 1f);
        beam.references++;
        beams.add(beam);
    }

    static boolean visible(float x, float y, float x2, float y2, float extent) {
        if (!frameReady || !hasCamera) return true;
        float margin = extent + viewPadding;
        return Math.max(x, x2) + margin >= viewLeft && Math.min(x, x2) - margin <= viewRight &&
                Math.max(y, y2) + margin >= viewBottom && Math.min(y, y2) - margin <= viewTop;
    }

    static boolean enabled(float intensity) {
        return !failed && intensity > 0.001f && strength() > 0f;
    }

    static float strength() {
        if (frameReady) return frameStrength;
        return !Vars.headless && WHSettings.effectBloomEnabled() ? WHSettings.effectBloomStrength() : 0f;
    }

    private static void submit(Source source) {
        WHEffectBudget.addBloom(source.budgetKind);
        sources.add(source);
    }

    private static void render() {
        if (sources.isEmpty() && beams.isEmpty()) return;
        try {
            if (WHEffectBudget.limitBloom()) {
                sources.removeAll(s -> {
                    if (WHEffectBudget.keepBloom(s.budgetKind)) return false;
                    s.free();
                    return true;
                });
                beams.removeAll(beam -> {
                    if (WHEffectBudget.keepBloom(WHEffectBudget.Kind.PARTICLE)) return false;
                    beam.release();
                    return true;
                });
                if (sources.isEmpty() && beams.isEmpty()) return;
            }
            if (shader == null) {
                shader = new BlurShader();
                source = new FrameBuffer();
                blurred = new FrameBuffer();
            }
            if (shapeShader == null && !shapeShaderFailed && hasEnergyLines) {
                try {
                    shapeShader = new ShapeShader();
                } catch (Throwable t) {
                    shapeShaderFailed = true;
                    Log.err("Failed to load WH shape glow shader.", t);
                }
            }
            int scale = Math.max(1, resolutionScale);
            int width = Math.max(1, Core.graphics.getWidth() / scale);
            int height = Math.max(1, Core.graphics.getHeight() / scale);
            source.resize(width, height);
            blurred.resize(width, height);
            Blending previous = Draw.getBlend();
            float previousColor = Draw.getColorPacked();
            float previousStroke = Lines.getStroke();
            float previousXScale = Draw.xscl, previousYScale = Draw.yscl;
            float previousMix = Draw.getMixColorPacked();
            Shader previousShader = Draw.getShader();
            try {
                source.begin(Color.clear);
                // 先按透明度混合光源，避免模糊前就把颜色叠成白色。
                Draw.blend(Blending.normal);
                Draw.scl(1f, 1f);
                boolean drawingShapes = false;
                for (Source s : sources) {
                    if (s.kind == 8 || s.kind == 9) continue;
                    boolean shape = s.kind == 7 && shapeShader != null;
                    if (shape != drawingShapes) {
                        if (shape) {
                            shapeShader.region = Core.atlas.white();
                            shapeShader.set(Math.max(1f, lineGlowCorePower), Math.max(0f, lineGlowHalo));
                            Draw.shader(shapeShader);
                        } else {
                            Draw.shader(previousShader);
                            Draw.mixcol(previousMix);
                        }
                        drawingShapes = shape;
                    }
                    Draw.color(s.color);
                    if (s.kind == 1) {
                        Lines.stroke(s.size);
                        Lines.line(s.x, s.y, s.x2, s.y2);
                    } else if (s.kind == 2) {
                        Draw.rect(s.region, s.x, s.y, s.x2, s.y2, s.rotation);
                    } else if (s.kind == 3) {
                        Lines.stroke(s.x2);
                        WHLines.circle(s.x, s.y, s.size);
                    } else if (s.kind == 4) {
                        if (s.trail instanceof WHBloomTrail bloomTrail) {
                            bloomTrail.drawBloom(s.color, s.size);
                        } else {
                            if (s.trail instanceof CTrail curved) curved.bloomWidth = 0f;
                            s.trail.draw(s.color, s.size);
                        }
                    } else if (s.kind == 5) {
                        Drawn.pseudo3dRing(s.x, s.y, s.size, s.x2, s.y2, s.rotation, s.color, s.color);
                    } else if (s.kind == 7) {
                        drawShape(s);
                    } else if (s.kind == 10) {
                        drawPolyline(s);
                    } else {
                        Fill.circle(s.x, s.y, s.size);
                    }
                }
                if (drawingShapes) {
                    Draw.shader(previousShader);
                    Draw.mixcol(previousMix);
                }
                WHBeam.render(beams, true);
                if (hasDepthRings || hasFlares) {
                    for (Source s : sources) {
                        if (s.kind == 8) drawDepthRing(s);
                        else if (s.kind == 9) drawHorizontalFlare(s);
                    }
                }
                source.end();
                Gl.disable(Gl.blend);
                blurred.begin(Color.clear);
                source.getTexture().bind(1);
                // 两遍模糊完成后再压一次亮度，保住外圈的颜色。
                shader.set(blurRadius / width, 0f, 1f, 0f, 0f, 0f);
                source.blit(shader);
                blurred.end();
                screen.apply();
                float intensity = strength();
                source.getTexture().bind(1);
                shader.set(0f, blurRadius / height, compositeStrength * intensity,
                        coreStrength * intensity, Math.max(0f, Math.min(coreWhiteness, 1f)),
                        Math.max(0f, bloomCompression));
                blurred.blit(shader);
            } finally {
                if (blurred.isBound()) blurred.end();
                if (source.isBound()) source.end();
                Draw.blend(previous);
                previous.apply();
                Draw.color(previousColor);
                Lines.stroke(previousStroke);
                Draw.scl(previousXScale, previousYScale);
                Draw.shader(previousShader);
                Draw.mixcol(previousMix);
            }
        } catch (Throwable t) {
            failed = true;
            Log.err("Failed to render WH effect bloom.", t);
        } finally {
            for (Source s : sources) s.free();
            sources.clear();
            for (int i = 0; i < beams.size; i++) beams.get(i).release();
            beams.clear();
            hasEnergyLines = false;
            hasDepthRings = false;
            hasFlares = false;
        }
    }

    private static void drawDepthRing(Source s) {
        Camera camera = Core.camera;
        float perspective = camera == null || Vars.renderer == null ? 0f :
                Math.min(Math.max(0f, coneMaxPerspective),
                        Math.max(0f, coneElevation) * Vars.renderer.getDisplayScale() / 50f);
        float headScale = 1f + perspective;
        float topRadius = s.size * Math.max(1.05f, coneNearScale) * headScale;
        float dx = camera == null ? 0f : (s.x - camera.position.x) * perspective;
        float dy = camera == null ? 0f : (s.y - camera.position.y) * perspective;
        float distance = Mathf.len(dx, dy);
        float limit = s.size * Math.max(0f, coneParallaxLimit);
        if (distance > limit && distance > 0f) {
            dx *= limit / distance;
            dy *= limit / distance;
        }
        // Positive height raises the larger opening. Both rings share the
        // DoomLaser projection; nesting prevents the side from folding over.
        dy += s.size * Math.max(0f, coneHeight) * headScale;
        distance = Mathf.len(dx, dy);
        limit = (topRadius - s.size) * 0.85f;
        if (distance > limit && distance > 0f) {
            dx *= limit / distance;
            dy *= limit / distance;
        }
        float topX = s.x + dx, topY = s.y + dy;
        float pixels = topRadius * worldToScreen / Math.max(1, resolutionScale);
        int step = pixels > 160f ? 1 : pixels > 60f ? 2 : pixels > 24f ? 4 : 8;
        int phase = s.seed & coneTableMask;
        float alpha = s.color.a * Math.max(0f, coneSideIntensity);
        float transparent = coneColor(s, 0f);
        float bottomX = s.x + coneCos[0] * s.size, bottomY = s.y + coneSin[0] * s.size;
        float raisedX = topX + coneCos[0] * topRadius, raisedY = topY + coneSin[0] * topRadius;
        float bottomColor = coneColor(s, alpha * coneShade[phase]);
        for (int i = 0; i < coneTableSize; i += step) {
            int next = i + step;
            float nextBottomX = s.x + coneCos[next] * s.size, nextBottomY = s.y + coneSin[next] * s.size;
            float nextRaisedX = topX + coneCos[next] * topRadius, nextRaisedY = topY + coneSin[next] * topRadius;
            float nextColor = coneColor(s, alpha * coneShade[(next + phase) & coneTableMask]);
            // Shared positions and colors join the whole side without wedges
            // or stacked rings. The raised edge fades to zero.
            Fill.quad(bottomX, bottomY, bottomColor, nextBottomX, nextBottomY, nextColor,
                    nextRaisedX, nextRaisedY, transparent, raisedX, raisedY, transparent);
            bottomX = nextBottomX;
            bottomY = nextBottomY;
            bottomColor = nextColor;
            raisedX = nextRaisedX;
            raisedY = nextRaisedY;
        }
    }

    private static float coneColor(Source s, float alpha) {
        return Color.toFloatBits(s.color.r, s.color.g, s.color.b, Mathf.clamp(alpha));
    }

    private static void drawHorizontalFlare(Source s) {
        float center = s.color.toFloatBits();
        float clear = Color.toFloatBits(s.color.r, s.color.g, s.color.b, 0f);
        float halfWidth = s.size * 0.5f;
        Fill.quad(s.x, s.y - halfWidth, center, s.x, s.y + halfWidth, center,
                s.x + s.x2, s.y, clear, s.x + s.x2, s.y, clear);
        Fill.quad(s.x, s.y + halfWidth, center, s.x, s.y - halfWidth, center,
                s.x - s.x2, s.y, clear, s.x - s.x2, s.y, clear);
    }

    private static void drawShape(Source s) {
        if (shapeShader == null) {
            Lines.stroke(s.size);
            Lines.line(s.x, s.y, s.x2, s.y2);
            return;
        }
        TextureRegion white = Core.atlas.white();
        float length = Mathf.dst(s.x, s.y, s.x2, s.y2);
        float halfWidth = s.size * Math.max(1f, lineGlowWidthScale);
        float halfLength = length * 0.5f + halfWidth;
        float end = length * 0.5f / Math.max(halfLength, 0.001f);
        int packedEnd = Math.round(Mathf.clamp(end) * 65535f);
        Draw.mixcol(Color.toFloatBits((packedEnd >> 8) / 255f, (packedEnd & 255) / 255f, 0f, 1f));
        Draw.rect(white, (s.x + s.x2) * 0.5f, (s.y + s.y2) * 0.5f,
                halfLength * 2f, halfWidth * 2f, Angles.angle(s.x, s.y, s.x2, s.y2));
    }

    private static void drawPolyline(Source s) {
        int segments = s.points.size() - 1;
        float shown = s.progress * segments;
        int complete = Math.min((int) shown, segments);
        float partial = shown - complete;
        for (int i = 0; i < complete; i++) {
            float alpha = 1f - Mathf.clamp((shown - i - 1f) / s.fadePoints);
            if (alpha <= 0.001f) continue;
            Vec2 from = s.points.setVec2(i, Tmp.v1);
            Vec2 to = s.points.setVec2(i + 1, Tmp.v2);
            Draw.color(s.color);
            Draw.alpha(s.color.a * alpha);
            Lines.stroke(s.size * alpha);
            Lines.line(from.x, from.y, to.x, to.y, false);
        }
        if (complete < segments && partial > 0.001f) {
            Vec2 from = s.points.setVec2(complete, Tmp.v1);
            Vec2 to = s.points.setVec2(complete + 1, Tmp.v2);
            float alpha = 1f - Mathf.clamp((shown - complete - 1f) / s.fadePoints);
            Draw.color(s.color);
            Draw.alpha(s.color.a * alpha);
            Lines.stroke(s.size * alpha);
            Lines.line(from.x, from.y, Mathf.lerp(from.x, to.x, partial),
                    Mathf.lerp(from.y, to.y, partial), false);
        }
    }

    private static void dispose() {
        WHBeam.dispose();
        if (source != null) source.dispose();
        if (blurred != null) blurred.dispose();
        if (shader != null) shader.dispose();
        if (shapeShader != null) shapeShader.dispose();
    }

    private static class Source {
        float x, y, x2, y2, size, rotation;
        float progress, fadePoints;
        int kind, seed;
        WHEffectBudget.Kind budgetKind = WHEffectBudget.Kind.PARTICLE;
        TextureRegion region;
        Trail trail;
        Vec2Seq points;
        final Color color = new Color();

        void free() {
            if (trail instanceof CTrail curved) curved.bloomWidth = 0f;
            region = null;
            trail = null;
            points = null;
            pool.free(this);
        }
    }

    private static class BlurShader extends Shader {
        float x, y, strength, core, whiteness, compression;

        BlurShader() {
            super(Core.files.internal("shaders/screenspace.vert"), WHShaders.mf("whBloom"));
        }

        void set(float x, float y, float strength, float core, float whiteness, float compression) {
            this.x = x;
            this.y = y;
            this.strength = strength;
            this.core = core;
            this.whiteness = whiteness;
            this.compression = compression;
        }

        @Override
        public void apply() {
            setUniformf("u_step", x, y);
            setUniformf("u_strength", strength);
            setUniformi("u_core", 1);
            setUniformf("u_coreStrength", core);
            setUniformf("u_coreWhiteness", whiteness);
            setUniformf("u_compression", compression);
        }
    }

    private static class ShapeShader extends Shader {
        TextureRegion region;
        float y, z;

        ShapeShader() {
            super(WHShaders.mv("alphacutV"), WHShaders.mf("whShapeGlow"));
        }

        void set(float y, float z) {
            this.y = y;
            this.z = z;
        }

        @Override
        public void apply() {
            setUniformf("u_region", region.u, region.v, region.u2, region.v2);
            setUniformf("u_shape", 0f, y, z, 0f);
        }
    }
}

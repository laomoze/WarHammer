//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package wh.content;

import arc.Core;
import arc.graphics.Blending;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.graphics.g2d.TextureRegion;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.Rand;
import arc.math.geom.*;
import arc.struct.FloatSeq;
import arc.util.Structs;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.entities.Effect;
import mindustry.entities.effect.MultiEffect;
import mindustry.gen.Building;
import mindustry.gen.Unit;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import mindustry.type.UnitType;
import mindustry.type.UnitType.UnitEngine;
import mindustry.world.Block;
import wh.core.WHSettings;
import wh.entities.abilities.PcShieldArcAbility;
import wh.graphics.*;
import wh.graphics.trail.TrailEffect;
import wh.util.WHUtils;
import wh.util.struct.Vec2Seq;

import static arc.graphics.g2d.Draw.*;
import static arc.graphics.g2d.Lines.*;
import static arc.math.Angles.randLenVectors;
import static arc.math.Interp.pow2Out;
import static mindustry.Vars.state;
import static mindustry.Vars.tilesize;
import static wh.entities.Spawner.delaySpawnTime;
import static wh.graphics.WHLines.circle;
import static wh.graphics.WHLines.circleVertices;

public final class WHFx {

    public static float explosionBloomRingIntensity = 0.26f;
    public static float explosionBloomFlashIntensity = 0.36f;
    public static float explosionBloomFlashRadius = 0.2f;
    public static float explosionBloomFlashDuration = 0.2f;
    public static float explosionBloomRingPulse = 0.3f;
    public static float sparkBloomIntensity = 0.24f;
    public static float ringBloomIntensity = 0.26f;
    public static float explosionLineBloomIntensity = 0.42f;
    public static float shoot3DWaveBloomIntensity = 0.4f;
    public static float explosionRingTriangleLength = 1.5f, explosionRingTriangleWidth = 0.3f;
    public static int explosionRingTriangleCount = 6;
    public static final float EFFECT_MASK = Layer.effect + 0.0001f;
    public static final float EFFECT_BOTTOM = Layer.bullet - 0.11f;
    private static final Vec2 v = new Vec2();
    public static final float lightningAlign = 0.5F;
    public static final Rand rand = new Rand();
    public static final Rand rand1 = new Rand();
    public static final Rand rand2 = new Rand();
    public static final Vec2 v7 = new Vec2();
    public static final Vec2 v8 = new Vec2();
    public static final Vec2 v9 = new Vec2();
    public static final Vec3 v31 = new Vec3();
    public static final int[] oneArr = new int[]{1};
    public static final Bezier<Vec2> Bezier = new Bezier<>();
    //保留
    public static Effect healReceiveCircle;
    public static Effect healSendCircle;

    public static Effect spawnWave;
    public static Effect spawnGround;

    public static Effect shuttle;
    public static Effect shuttleDark;
    public static Effect shuttleLerp;
    public static Effect lightningHitSmall;
    public static Effect lightningHitLarge;
    public static Effect lightningFade;

    public static Effect hitSparkHuge;
    public static Effect hitSparkLarge;
    public static Effect hugeSmoke;
    public static Effect hugeSmokeGray;
    public static Effect smokeTrail;

    public static Effect lightningSpark;
    public static Effect chainLightningFade;
    public static Effect chainLightningFadeReversed;
    public static Effect lightningBolt;
    public static Effect posLightning;

    public static Effect attackWarningRange;
    public static Effect attackWarningPos;

    public static Effect PlasmaFireSmoke;
    public static Effect PlasmaFireBurn;
    public static Effect shareDamage;
    public static Effect tentacleCoronaHeat;

    public static Effect spawn;
    public static Effect jumpTrail;
    public static Effect jumpIn;
    public static Effect jumpTrailOut;
    public static Effect airDropOut;
    public static Effect AirDropLandDust;
    public static Effect groundEffect;
    public static Effect BeamLaserGroundEffect;

    public static Effect air7Explode;
    public static Effect tank3sMissileTrailSmoke;
    public static Effect tank3sExplosionSmoke;
    public static Effect promethiunmRectorExplosion;
    public static Effect GeminiPhaseEffect;
    public static Effect testEffect;
    public static Effect supplyDrop;

    private WHFx() {
    }

    @FunctionalInterface
    public interface EffectParam {
        void draw(long id, float x, float y, float rotation, float fin);
    }

    @FunctionalInterface
    public interface FloatPairConsumer {
        void get(float x, float y);
    }

    @FunctionalInterface
    public interface HeightVectorConsumer {
        void get(float x, float y, float height);
    }

    public static float fslope(float fin) {
        return (0.5f - Math.abs(fin - 0.5f)) * 2f;
    }

    public static final Effect boolSelector = new WHEffect(0, 0, e -> {
    });

    public static float fout(float fin, float margin) {
        return fin >= 1 - margin ? 1 - (fin - (1 - margin)) / margin : 1;
    }

    public static void drawHeightSpark(long seed, int amount, float baseX, float baseY, float radius, float rotation, float spread, float heightRange, float heightScale, FloatPairConsumer drawer) {
        rand.setSeed(seed);
        randLenVectors(seed, amount, radius, rotation, spread, (x, y) -> {
            float height = rand.random(0f, heightRange) * heightScale;
            Tmp.v1.set(baseX, baseY).add(x, y + height);
            WHUtils.getParallaxFrom(Tmp.v1, Core.camera.position, height);
            drawer.get(Tmp.v1.x, Tmp.v1.y);
        });
    }

    public static void eachHeightVector(long seed, int amount, float radius, float rotation, float spread, float heightRange, float heightScale, HeightVectorConsumer cons) {
        rand.setSeed(seed);
        randLenVectors(seed, amount, radius, rotation, spread, (x, y) -> cons.get(x, y, rand.random(0f, heightRange) * heightScale));
    }

    public static void eachHeightVector2(long seed, int amount, float minLength, float length, float heightRange, float heightScale, HeightVectorConsumer cons) {
        rand.setSeed(seed);
        randLenVectors(seed, amount, minLength, length, (x, y) -> cons.get(x, y, rand.random(0f, heightRange) * heightScale));
    }

    public static void drawHeightCircles(long seed, int amount, float baseX, float baseY, float radius, float rotation, float spread, float heightRange, float heightScale, HeightVectorConsumer drawer) {
        eachHeightVector(seed, amount, radius, rotation, spread, heightRange, heightScale, (x, y, height) -> {
            Tmp.v1.set(baseX, baseY).add(x, y + height);
            WHUtils.getParallaxFrom(Tmp.v1, Core.camera.position, height);
            drawer.get(Tmp.v1.x, Tmp.v1.y, height);
        });
    }

    public static void drawHeightArcBurst(long seed, int amount, float baseX, float baseY, float radius, float rotation, float spread, float arcDegrees, float stroke, float heightRange, float heightScale, float progress) {
        if (amount <= 0 || radius <= 0.001f || stroke <= 0.001f || progress <= 0f) return;

        rand.setSeed(seed);
        float clampProgress = Mathf.clamp(progress);
        float sweep = Math.max(18f, arcDegrees);
        float tilt = 0.32f;
        float gap = sweep * 0.5f;
        int samples = Math.max(10, Mathf.ceil(sweep / 8f));

        for (int i = 0; i < amount; i++) {
            float baseAngle = rotation + rand.range(spread * 0.5f);
            float ringRadius = radius * rand.random(0.85f, 1f);
            float arcHeight = rand.random(heightRange * 0.4f, heightRange) * heightScale * clampProgress;
            float ringCos = Mathf.cosDeg(baseAngle);
            float ringSin = Mathf.sinDeg(baseAngle);
            float normalCos = Mathf.cosDeg(baseAngle - 90f);
            float normalSin = Mathf.sinDeg(baseAngle - 90f);

            for (int sides : Mathf.signs) {
                float arcCenter = baseAngle + sides * gap;
                float startAngle = arcCenter - sweep * 0.5f;
                float prevX = 0f;
                float prevY = 0f;
                boolean hasPrev = false;

                for (int j = 1; j <= samples; j++) {
                    float fin = j / (float) samples;
                    float angle = startAngle + sweep * fin;
                    float mid = Mathf.sinDeg(fin * 180f);
                    float ex = ringRadius * Mathf.cosDeg(angle);
                    float ey = ringRadius * Mathf.sinDeg(angle) * tilt;
                    float lift = mid * arcHeight;
                    float worldX = baseX + ex * ringCos - ey * ringSin + normalCos * lift;
                    float worldY = baseY + ex * ringSin + ey * ringCos + normalSin * lift;

                    Tmp.v1.set(worldX, worldY);
                    WHUtils.getParallaxFrom(Tmp.v1, Core.camera.position, lift * 0.12f);
                    if (hasPrev) {
                        Lines.stroke(stroke * (0.45f + mid * 0.55f));
                        Lines.line(prevX, prevY, Tmp.v1.x, Tmp.v1.y, false);
                    }

                    prevX = Tmp.v1.x;
                    prevY = Tmp.v1.y;
                    hasPrev = true;
                }
            }
        }
    }

    public static Effect arcBurst3D(float lifetime, Color color, int amount, float radius, float stroke, float arcDegrees, float heightRange) {
        return new WHEffect(lifetime, radius * 3f, e -> {
            Color tint = color == null ? e.color : color;
            color(tint);
            float fin = e.fin(Interp.pow3Out);
            float fout = e.fout(Interp.pow2Out);
            drawHeightArcBurst(e.id, e.particles(e.id, amount), e.x, e.y, radius * fin, e.rotation, 360f, arcDegrees,
                    stroke * fout * Mathf.curve(e.fin(), 0, 0.3f), heightRange, 1f, fin);
            Draw.reset();
        });
    }

    public static Effect tentacleCorona(float lifetime, float length, float width, int rays, float spinSpeed, Color glowColor, Color coreColor) {
        return new TentacleEffect(lifetime, length, width, rays, spinSpeed, glowColor, coreColor).followParent(true).rotWithParent(true);
    }

    public static Effect square(float lifetime, Color color, int num, float range, float size) {
        return new WHEffect(lifetime, (e) -> {
            Color tint = color == null ? e.color : color;
            color(tint);
            rand.setSeed(e.id);
            int intensity = WHSettings.detailCount(num, 1);
           /* randLenVectors(e.id, intensity, range * e.finpow(), (x, y) -> {
                float s = Mathf.curve(e.fin(), 0f, 0.1f) * e.fout(Interp.pow3In) * (size + rand.range(size / 3.0F));
                Fill.square(e.x + x, e.y + y, s, 45.0F);
                Drawf.light(e.x + x, e.y + y, s * 2.25F, tint, 0.7F);
            });*/
            drawHeightCircles(e.id, e.particles(e.id, intensity), e.x, e.y, e.finpow() * range, e.rotation, 360f, range * 0.02f, e.finpow(), (x, y, height) -> {
                float s = Mathf.curve(e.fin(), 0f, 0.1f) * e.fout(Interp.pow3In) * (size + rand.range(size / 3.0F));
                Fill.square(x, y, s, 45.0F);
                Drawf.light(x, y, s * 2.25F, tint, 0.7F);
            });
        }).budget(WHEffectBudget.Kind.SPARK);
    }

    public static Effect squareIn(float lifetime, Color color, int num, float range, float size) {
        return new WHEffect(lifetime, (e) -> {
            color(color);
            rand.setSeed(e.id);
            int intensity = WHSettings.detailCount(num, 1);
            drawHeightCircles(e.id, e.particles(e.id, intensity), e.x, e.y, e.fout(Interp.pow2In) * range * tilesize, e.rotation, 360f,
                    range * 0.02f, e.fout(), (x, y, height) -> {
                        float s = Mathf.curve(e.fin(), 0f, 0.1f) * e.fout(Interp.smooth) * (size + rand.range(size / 3.0F));
                        Fill.square(x, y, s, 45.0F);
                        Drawf.light(x, y, s * 2.25F, color, 0.7F);
                    });
        }).budget(WHEffectBudget.Kind.SPARK);
    }

    public static Effect tri(float lifetime, Color color, int num, float range, float size) {
        return new WHEffect(lifetime, (e) -> {
            color(color);
            rand.setSeed(e.id);
            int intensity = WHSettings.detailCount(num, 1);
          /*  randLenVectors(e.id, intensity, range * e.finpow(), (x, y) -> {
                float s = e.fout(Interp.pow3In) * (size + rand.range(size / 3.0F));
                float randN = rand.random(180f);
                Fill.poly(e.x + x, e.y + y, 3, e.fout() * 8.0F * rand.random(0.8F, 1.2F), e.rotation + randN * e.fin());
                Drawf.light(e.x + x, e.y + y, s * 2.25F, color, 0.7F);
            });*/
            drawHeightCircles(e.id, e.particles(e.id, intensity), e.x, e.y, e.finpow() * range, e.rotation, 360f, range * 0.02f, e.finpow(), (x, y, height) -> {
                float s = e.fout(Interp.pow3In) * (size + rand.range(size / 3.0F));
                float randN = rand.random(180f);
                Fill.poly(x, y, 3, e.fout() * 8.0F * rand.random(0.8F, 1.2F), e.rotation + randN * e.fin());
                Drawf.light(x, y, s * 2.25F, color, 0.7F);
            });
        }).budget(WHEffectBudget.Kind.SPARK);
    }

    public static Effect hitSpark(float lifetime, Color color, int num, float range, float stroke, float length) {
        return new WHEffect(lifetime, (e) -> {
            Color tint = color == null ? e.color : color;
            // 和直接用特效 ID 的粒子分开取种，避免轨迹重合。
            long seed = 0x1_0000_0000L + e.id;
            int intensity = WHSettings.detailCount(num, 1);
            color(tint, Color.white, e.fout() * 0.3F);

            stroke(e.fout() * stroke);
            drawHeightSpark(seed, e.particles(seed, intensity), e.x, e.y, e.finpow() * range, e.rotation, 360f, range * 0.02f, e.finpow(), (sx, sy) -> {
                float ang = Angles.angle(e.x, e.y, sx, sy);
                float sparkLength = e.fout() * length * 0.85F + length * 0.15F;
                lineAngle(sx, sy, ang, sparkLength);
            });
        }).budget(WHEffectBudget.Kind.SPARK);
    }

    public static Effect hitSparkAng(float lifetime, Color color, Color colorTo, int num, float range, float angle, float stroke, float length) {
        return new WHEffect(lifetime, (e) -> {
            Color tint = color == null ? e.color : color;
            rand.setSeed(e.id);
            int intensity = WHSettings.detailCount(num, 1);
            color(tint, colorTo, e.fout());
            stroke(e.fout() * stroke * rand.random(0.5f, 1.25f));
            drawHeightSpark(e.id + 114, e.particles(e.id + 114, intensity), e.x, e.y, e.finpow() * range, e.rotation, angle, range * 0.05f, e.finpow(), (sx, sy) -> {
                float ang = Angles.angle(e.x, e.y, sx, sy) + 180f;
                float sparkLength = (e.fout(Interp.pow3Out) * Mathf.curve(e.fin(pow2Out), 0, 0.3f) * length * 0.85F + length * 0.15F) * rand.random(0.5f, 1.5f);
                lineAngle(sx, sy, ang, sparkLength);
            });
        }).budget(WHEffectBudget.Kind.SPARK);
    }

    public static Effect hitCircle(float lifetime, Color color, Color to, int num, float range, float size) {
        return new WHEffect(lifetime, (e) -> {
            Color tint = color == null ? e.color : color;
            rand.setSeed(e.id);
            int intensity = WHSettings.detailCount(num, 1);
            color(tint, to, e.fout() * 0.3F);
           /* randLenVectors(e.id, intensity, e.finpow() * range, e.rotation, 360.0F, (x, y) -> {
                Fill.circle(e.x + x, e.y + y, e.fout() * size * rand.random(0.5f, 1.5f));
            });*/

            drawHeightCircles(e.id, e.particles(e.id, intensity), e.x, e.y, e.finpow() * range, e.rotation, 360f, range * 0.02f, e.finpow(), (x, y, height) -> {
                Fill.circle(/*e.x +*/ x, /*e.y +*/ y, e.fout() * size * rand.random(0.5f, 1.5f));
            });
        });
    }


    public static Effect hitPoly(float lifetime, Color color, Color to, int num, float range, float size, int sides, float rotation) {
        return new WHEffect(lifetime, (e) -> {
            int intensity = WHSettings.detailCount(num, 2);
            rand.setSeed(e.id);
            float rot = rand.random(rotation * 1.5f);
            color(color, to, e.fout() * 0.3F);
           /* randLenVectors(e.id, intensity, e.finpow() * range, e.rotation, 360.0F, (x, y) -> {
                WHFill.poly(e.x + x, e.y + y, sides, e.fout() * size * 0.85F, (rot + rotation) * Mathf.curve(e.fin(), 0, 0.5f));
            });*/
            drawHeightCircles(e.id, e.particles(e.id, intensity), e.x, e.y, e.finpow() * range, e.rotation, 360f, range * 0.02f, e.finpow(), (x, y, height) -> {
                WHFill.poly(x, y, sides, e.fout() * size * 0.85F, (rot + rotation) * Mathf.curve(e.fin(), 0, 0.5f));
            });
        });
    }

    public static TrailEffect trailHitSpark(float lifetime, Color color, int num, float range, float stroke, float length) {
        return trailHitSpark(lifetime, color, num, range, stroke, length, true);
    }

    public static TrailEffect trailCircleHitSpark(float lifetime, Color color, int num, float range, float stroke, float length) {
        return trailHitSpark(lifetime, color, num, range, stroke, length, false);
    }

    private static TrailEffect trailHitSpark(float lifetime, Color color, int num, float range, float stroke, float length, boolean tri) {
        int intensity = WHSettings.detailCount(num, 3);
        return new TrailEffect(lifetime, range * 2, color, color, intensity, (int) length, stroke).trailUpdater((e, trail, x, y, width, len, index) -> {
            if (trail.lengthScale < 0f) {
                // 原来的方向和高度各自从同一个种子开始取随机数。
                long seed = e.id * 2L + index * 45L;
                rand.setSeed(seed);
                trail.angleOffset = rand.range(360f);
                trail.lengthScale = rand.nextFloat();
                rand.setSeed(seed);
                trail.heightScale = rand.nextFloat();
            }
            float radius = e.fin(Interp.pow3Out) * range;
            float height = 60f * (tri ? e.fin(pow2Out) : e.fin()) * trail.heightScale;
            Tmp.v1.trns(e.rotation + trail.angleOffset, radius * trail.lengthScale);
            trail.length = (int) (len * e.fout(0.06f));
            trail.update(x + Tmp.v1.x, y + Tmp.v1.y, height, width * e.fout() * e.fout(0.15f));
        }).drawTri(tri).budget(WHEffectBudget.Kind.TRAIL);
    }

    public static TrailEffect trailDeathSiphon(float lifetime, Color color, float width, int length) {
        return new TrailEffect(lifetime, 1000f, color, color, 1, length, width).layer(Layer.effect + 0.01f).trailUpdater((e, trail, x, y, w, len, index) -> {
            if (!(e.data instanceof Building target) || !target.isAdded()) return;

            float tx = target.x;
            float ty = target.y;
            float dst = Mathf.dst(x, y, tx, ty);
            float pathProgress = e.fin(Interp.smooth);
            float widthProgress = Interp.slope.apply(pathProgress);

            rand.setSeed(e.id);
            float angle = Angles.angle(x, y, tx, ty);
            float bend = Mathf.clamp(dst * 0.2f, tilesize * 5, tilesize * 8) * rand.random(0.5f, 1f) * Mathf.sign(rand.random(0, 1f) > 0.5f);

            Bezier.set(
                    Tmp.v1.set(x, y),
                    Tmp.v2.set((x + tx) * 0.5f + Angles.trnsx(angle + 90f, bend), (y + ty) * 0.5f + Angles.trnsy(angle + 90f, bend)),
                    Tmp.v3.set(tx, ty)
            );


            Bezier.valueAt(Tmp.v4, pathProgress);
            trail.length = (int) (Mathf.curve(e.fin(), 0, 0.25f) * Mathf.curve(e.fout(), 0, 0.1f) * length);
            trail.update(Tmp.v4.x, Tmp.v4.y, 0f, w * widthProgress);
        }).trailDrawer((e, trail) -> {
            trail.draw(color, trail.width());
            trail.drawCap(color, trail.width());
        });
    }

    public static TrailEffect trailBezier(float lifetime, Color color, int num, float range, float stroke, float length, boolean in) {
        int intensity = WHSettings.detailCount(num, 1);
        return new TrailEffect(lifetime, range * 2, color, color, intensity, (int) length, stroke).trailUpdater((e, trail, x, y, width, len, index) -> {
            long id = e.id + index;
            rand.setSeed(id);

            float pathProgress = in ? e.fout(Interp.smooth) : e.fin(Interp.smooth);

            eachHeightVector(e.id + id, 1, pathProgress * range, e.rotation, 360f, 60 * e.fin(), 1f, (vx, vy, height) -> {
                float tx = x + vx;
                float ty = y + vy;

                float angle = Angles.angle(x, y, tx, ty);
                float bend = Mathf.clamp(range * 0.2f, tilesize * 5, tilesize * 8) * rand.random(0.5f, 1f) * Mathf.sign(rand.random(0, 1f) > 0.5f);

                Bezier.set(
                        Tmp.v1.set(x, y),
                        Tmp.v2.set((x + tx) * 0.5f + Angles.trnsx(angle + 90f, bend),
                                (y + ty) * 0.5f + Angles.trnsy(angle + 90f, bend)),
                        Tmp.v3.set(tx, ty)
                );

                Bezier.valueAt(Tmp.v4, pathProgress);

                trail.length = (int) (Mathf.curve(pathProgress, 0f, 0.25f) * Mathf.curve(pathProgress, 0f, 0.1f) * length);
                trail.update(Tmp.v4.x, Tmp.v4.y, height, Interp.slope.apply(pathProgress) * stroke);
                trail.drawWidth = width * pathProgress;
            });
        }).trailDrawer((e, trail) -> {
            trail.draw(color, trail.drawWidth);
            trail.drawCap(color, trail.drawWidth);
        });
    }


    public static TrailEffect trailLighting(float lifetime, Color color, int num, float range, float lightingLength, float stroke, float length, boolean in) {
        int turns = Math.max(1, Mathf.ceil(range / Math.max(1f, lightingLength)) - 1);
        return trailLighting(lifetime, color, num, range, turns, lightingLength * 0.7f, stroke, length, in);
    }

    // turns 不含起终点，amplitude 是折点离中心线的最大距离。
    public static TrailEffect trailLighting(float lifetime, Color color, int num, float range, int turns, float amplitude, float stroke, float length, boolean in) {
        int links = Math.max(0, turns) + 1;
        float spread = Math.abs(amplitude);
        int intensity = WHSettings.detailCount(num, 1);
        TrailEffect lightning = new TrailEffect(lifetime, (range + spread) * 2f, Color.white, color, intensity, (int) length, stroke);
        lightning.colorInterp(time -> 0.2f + 0.8f * time).budget(WHEffectBudget.Kind.TRAIL);
        lightning.bloomIntensity = 0.24f;
        return lightning.trailUpdater((e, trail, x, y, width, len, index) -> {
            if (range <= 0f || e.lifetime <= 0f) return;
            if (trail.path == null) trail.path = new Vec2Seq(links + 1);
            if (!trail.path.any()) {
                rand.setSeed(e.id * 31L + index);
                float angle = rand.random(360f);
                float step = range * rand.random(0.7f, 1f) / links;
                float cos = Mathf.cosDeg(angle), sin = Mathf.sinDeg(angle);
                trail.travel = (1f - Math.min(len / e.lifetime, 0.35f)) * rand.random(0.86f, 1f);
                trail.path.add(0f, 0f);
                for (int part = 1; part < links; part++) {
                    float distance = (part + rand.range(0.22f)) * step;
                    float side = rand.range(spread);
                    trail.path.add(cos * distance - sin * side, sin * distance + cos * side);
                }
                trail.path.add(cos * step * links, sin * step * links);
            }

            if (trail.travel == 0f) {
                trail.shorten();
                return;
            }
            float progress = Mathf.clamp(e.fin() / trail.travel);
            float point = (in ? 1f - progress : progress) * links;
            int from = Math.min((int) point, links - 1);
            trail.path.setVec2(from, Tmp.v1);
            trail.path.setVec2(from + 1, Tmp.v2);
            Tmp.v1.lerp(Tmp.v2, point - from);
            trail.update(x + Tmp.v1.x, y + Tmp.v1.y, e.fout(0.4f));
            if (progress >= 1f) trail.travel = 0f;
        });
    }


    public static Effect smoothColorRect(float lifetime, Color out, float rad) {
        return new WHEffect(lifetime, rad * 2, e -> {
            blend(Blending.additive);
            float radius = e.fin(Interp.pow3Out) * rad;
            Fill.light(e.x, e.y, 4, radius, 45f, Color.clear, Tmp.c1.set(out).a(e.fout(Interp.pow5Out)));
            color(out);
            stroke(radius * 2.0F + 0.2F);
            Lines.square(e.x, e.y, radius, 90f);
            blend();
        }).layer(WHFx.EFFECT_MASK);
    }

    public static Effect smoothColorCircle(float lifetime, Color out, float rad) {
        return (new WHEffect(lifetime, rad * 2.0F, (e) -> {
            blend(Blending.additive);
            float radius = e.fin(Interp.pow3Out) * rad;
            Fill.light(e.x, e.y, circleVertices(radius), radius, Color.clear, Tmp.c1.set(out).a(e.fout(Interp.pow5Out)));
            Drawf.light(e.x, e.y, radius * 1.3F, out, 0.7F * e.fout(0.23F));
            blend();
        })).layer(WHFx.EFFECT_MASK);
    }

    public static Effect instTrail(Color color, float angle, boolean random) {
        return new WHEffect(30, e -> {
            float length = random ? Mathf.randomSeedRange(e.id, 15) : 8f;
            float width = 10f * e.fout();
            for (int sign : angle == 0 ? oneArr : Mathf.signs) {
                float rotation = e.rotation + 180f + sign * angle;
                for (int layer = 0; layer < 2; layer++) {
                    float scale = layer == 0 ? 1f : 0.5f;
                    color(color, Color.white, layer == 0 ? 0f : 0.15f);
                    WHFill.tri(e.x, e.y, width * scale, 30f + length * scale, rotation);
                    if (angle == 0) WHFill.tri(e.x, e.y, width * scale, 10f * scale, rotation + 180f);
                    else Fill.circle(e.x, e.y, width * scale / 1.75f);
                }
            }
        }).followParent(true);
    }

    public static Effect explosionSmokeEffect(float lifetime, Color color, float range, int amount, float size) {
        return new WHEffect(lifetime, 180.0F, (e) -> {
            Color tint = color == null ? e.color : color;
            int intensity = WHSettings.detailCount(amount, 1);
            color(tint);
            rand.setSeed(e.id);
            Drawf.light(e.x, e.y, e.fout() * 90.0F, tint, 0.7F);
            Fill.circle(e.x, e.y, e.fout() * 8.0F);
            drawHeightCircles(e.id + 1, e.particles(e.id + 1, intensity / 2), e.x, e.y, 1.0F + range * e.finpow(), e.rotation, 360f, range * 0.125f, e.fin(), (sx, sy, height) -> {
                Fill.circle(sx, sy, e.fout() * size * (1f + height * 0.025f));
            });
            color(Color.gray, 0.8f);
            drawHeightCircles(e.id, e.particles(e.id, intensity), e.x, e.y, 2 + range * 0.7f * e.finpow(), e.rotation, 360f, range * 0.175f, e.fin(), (sx, sy, height) -> {
                Fill.circle(sx, sy, e.fout() * size + 0.5F + height * size * 0.02f);
            });
        }).budget(WHEffectBudget.Kind.SMOKE);
    }

    public static Effect shootLineSmall(Color color) {
        return new WHEffect(37.0F, (e) -> {
            color(color, Color.white, e.fout() * 0.7F);
            randLenVectors(e.id, e.particles(e.id, 4), 8.0F + 32.0F * e.fin(), e.rotation, 22.0F, (x, y) -> {
                stroke(1.25F * e.fout(0.2F));
                float ang = Mathf.angle(x, y), len = e.fout() * 6.0F + 3.0F;
                lineAngle(e.x + x, e.y + y, ang, len);
                WHEffectBloom.line(e.x + x, e.y + y, e.x + x + Angles.trnsx(ang, len),
                        e.y + y + Angles.trnsy(ang, len), Lines.getStroke(), color, sparkBloomIntensity * e.fout());
                Drawf.light(e.x + x, e.y + y, e.fout() * 13.0F + 3.0F, color, 0.7F);
            });
        }).budget(WHEffectBudget.Kind.SPARK);
    }

    public static Effect shoot3DWave(float lifetime, Color color, float range, float width) {
        return new WHEffect(lifetime, e -> {
            float rad = range * e.fin(Interp.pow2Out);
            float w = width * e.fout(Interp.pow3Out);
            WHEffectBloom.pseudo3dRing(e.x, e.y, rad, w, 0.28f, e.rotation + 90f,
                    color, shoot3DWaveBloomIntensity * e.fout(Interp.pow2Out));
            Drawn.pseudo3dRing(e.x, e.y, rad, w, 0.28f, e.rotation + 90f, Tmp.c1.set(color).a(0.75f));
        });
    }

    public static Effect shootCircleSmall(Color color) {
        return new WHEffect(30, e -> {
            color(color, Color.white, e.fout() * 0.75f);
            rand.setSeed(e.id);
            randLenVectors(e.id, e.particles(e.id, 3), 3 + 23 * e.fin(), e.rotation, 22, (x, y) -> {
                Fill.circle(e.x + x, e.y + y, e.fout() * rand.random(1.5f, 3.2f));
                Drawf.light(e.x + x, e.y + y, e.fout() * 4.5f, color, 0.7f);
            });
        });
    }

    public static Effect shuttle(float lifetime, Color color, Color bottomColor, Boolean drawBottom, float length, float rotation) {
        return new WHEffect(lifetime, length * 1.5f, (e) -> {
            float len, ang;
            if (e.data instanceof Float) {
                len = (Float) e.data;
                ang = e.rotation;
            } else {
                len = length;
                ang = rotation == -1f ? Mathf.randomSeed(e.id, 0, 360) : rotation;
            }

            color(color);
            Drawf.light(e.x, e.y, e.fout() * len, color, 0.7f);
            float fout = e.fout(Interp.exp10Out);
            for (int i : Mathf.signs) {
                WHFill.tri(e.x, e.y, len / 14 * fout * (Mathf.absin(0.8f, 0.07f) + 1), len * 2 * Interp.swingOut.apply(Mathf.curve(e.fin(), 0, 0.7f)) * (Mathf.absin(0.8f, 0.12f) + 1) * e.fout(0.2f), ang + i * 90);
            }


           /* z(drawBottom ? EFFECT_BOTTOM : Layer.effect);
            for(int i : Mathf.signs){
                WHFill.tri(e.x, e.y, len / 14 * fout * (Mathf.absin(0.8f, 0.07f) + 1),
                len * 2 * Interp.swingOut.apply(Mathf.curve(e.fin(), 0, 0.7f)) * (Mathf.absin(0.8f, 0.12f) + 1) * e.fout(0.2f),
                ang + i * 90);
            }*/


            if (drawBottom) {
                color(bottomColor);
                z(EFFECT_MASK);
                for (int i : Mathf.signs) {
                    WHFill.tri(e.x, e.y, (len * 0.7f) / 14 * fout * (Mathf.absin(0.8f, 0.07f) + 1), len * 2 * 0.7f * Interp.swingOut.apply(Mathf.curve(e.fin(), 0, 0.7f)) * (Mathf.absin(0.8f, 0.12f) + 1) * e.fout(0.2f), ang + i * 90);
                }
                z(EFFECT_BOTTOM);
                for (int i : Mathf.signs) {
                    WHFill.tri(e.x, e.y, (len * 0.7f) / 14 * fout * (Mathf.absin(0.8f, 0.07f) + 1), len * 2 * 0.7f * Interp.swingOut.apply(Mathf.curve(e.fin(), 0, 0.7f)) * (Mathf.absin(0.8f, 0.12f) + 1) * e.fout(0.2f), ang + i * 90);
                }
            }

        }).layer(Layer.effect - 1f);
    }

    public static Effect shuttleLerp(float lifetime, float length) {
        return new WHEffect(lifetime, length > 0f ? length * 5.5f : 800f, e -> {
            float len = length > 0f ? length : e.data instanceof Float value ? value : 0f;
            if (len <= 0f) return;
            float progress = e.fin(Interp.circleOut);
            float pulse = Mathf.curve(e.fin(Interp.pow5In), 0f, 0.07f) * e.fout(0.4f);
            float width = Mathf.clamp(len / 8f, 8f, 25f) * (pulse + e.fout(0.2f) * 2f) / 3.5f;
            color(e.color);
            v.trns(e.rotation - 90f, (len + Mathf.randomSeed(e.id, 0f, len)) * progress);
            for (int side : Mathf.signs) {
                WHFill.tri(e.x + v.x, e.y + v.y, width, len * 1.75f * progress, e.rotation + 90f + side * 90f);
            }
        });
    }

    public static Effect instRotation(float lifetime, Color color, float size, float rotateAngle, boolean rotate) {
        return new WHEffect(lifetime, size * 1.6f, e -> {
            rand.setSeed(e.id);
            float ang = rotate ? rand.random(0, 180f) * e.fin(Interp.smooth) + rotateAngle : rotateAngle;
            Draw.color(color);
            for (int i = 0; i < 4; i++) {
                Drawf.tri(e.x, e.y, size / 15f, size * e.fout(), i * 90 + ang);
            }

            Draw.color();
            float scale = 0.4f;
            for (int i = 0; i < 4; i++) {
                Drawf.tri(e.x, e.y, scale * size / 15f, scale * size * e.fout(), i * 90 + ang);
            }

            Drawf.light(e.x, e.y, size * 1.1f, color, e.fout());
        });
    }

    public static Effect instRotation2(float lifetime, Color color, float size, float xScl, float yScl, float rotateAngle, boolean rotate) {
        return new WHEffect(lifetime, size * 1.6f, e -> {
            rand.setSeed(e.id);
            float ang = rotate ? rand.random(0, 180f) * e.fin(Interp.smooth) + rotateAngle : rotateAngle;
            Draw.color(color);
            for (int i = 0; i < 4; i++) {
                if (i == 1 || i == 3) {
                    Drawf.tri(e.x, e.y, size / 15f, size * e.fout() * xScl, i * 90 + ang);
                } else {
                    Drawf.tri(e.x, e.y, size / 15f, size * e.fout() * yScl, i * 90 + ang);
                }
            }

            Draw.color();
            float scale = 0.4f;
            for (int i = 0; i < 4; i++) {
                if (i == 1 || i == 3) {
                    Drawf.tri(e.x, e.y, scale * size / 15f, scale * size * e.fout() * xScl, i * 90 + ang);
                } else {
                    Drawf.tri(e.x, e.y, scale * size / 15f, scale * size * e.fout() * yScl, i * 90 + ang);
                }
            }

            Drawf.light(e.x, e.y, size * 1.1f, color, e.fout());
        });
    }

    public static Effect instBombSize(Color color, int num, float size) {
        return new WHEffect(22.0F, size * 1.5F, (e) -> {
            Color tint = color == null ? e.color : color;
            color(tint);
            stroke(e.fout() * 4);
            circle(e.x, e.y, 4 + e.finpow() * size / 4);
            Drawf.light(e.x, e.y, e.fout() * size, tint, 0.7f);

            int i;
            for (i = 0; i < num; ++i) {
                WHFill.tri(e.x, e.y, size / 12, size * e.fout(), (float) (i * 90 + 45));
            }

            color();
            for (i = 0; i < num; ++i) {
                WHFill.tri(e.x, e.y, size / 26, size / 2.5f * e.fout(), (float) (i * 90 + 45));
            }

        });
    }


    public static Effect instHit(Color color, boolean square, int num, float size) {
        return new WHEffect(20, size * 1.5F, (e) -> {
            Color tint = color == null ? e.color : color;
            rand.setSeed(e.id);

            for (int i = 0; i < 2; ++i) {
                color(tint, Color.white, i == 0 ? 0f : 0.25f);
                float m = i == 0 ? 1.0f : 0.5f;

                for (int j = 0; j < num; ++j) {
                    float rot = e.rotation + rand.range(size);
                    float w = 15 * e.fout() * m;
                    WHFill.tri(e.x, e.y, w, (size + rand.range(size * 0.6f)) * m, rot);
                    WHFill.tri(e.x, e.y, w, size * 0.3F * m, rot + 180);
                }
            }

            e.scaled(12, (c) -> {
                color(tint, Color.white, 0.25f);
                stroke(c.fout() * 2.0F + 0.2F);
                circle(e.x, e.y, c.fin() * size * 1.1F);
            });

            if (square) e.scaled(18, (c) -> {
                color(tint);
                int intensity = WHSettings.detailCount((int) size, 4);
                randLenVectors(e.id, e.particles(e.id, intensity), 8.0F + e.fin() * size * 1.25f, e.rotation, 60.0f, (x, y) -> {
                    Fill.square(e.x + x, e.y + y, c.fout() * 3, 45);
                });
            });

            Drawf.light(e.x, e.y, e.fout() * size, tint, 0.7F);
        });
    }

    public static Effect blast(Color color, float range) {
        float lifetime = Mathf.clamp(range * 1.5F, 90.0F, 600.0F);
        return new WHEffect(lifetime, range * 2.5F, (e) -> {
            color(color);
            Drawf.light(e.x, e.y, e.fout() * range, color, 0.7F);
            e.scaled(lifetime / 3.0F, (t) -> {
                stroke(3.0F * t.fout());
                circle(e.x, e.y, 8.0F + t.fin(Interp.circleOut) * range * 1.35F);
            });
            e.scaled(lifetime / 2.0F, (t) -> {
                Fill.circle(t.x, t.y, t.fout() * 8.0F);
                randLenVectors(t.id + 1, e.particles(t.id + 1, (int) (range / 13.0F)), 2.0F + range * 0.75F * t.finpow(), (x, y) -> {
                    Fill.circle(t.x + x, t.y + y, t.fout(Interp.pow2Out) * Mathf.clamp(range / 15.0F, 3.0F, 14.0F));
                    Drawf.light(t.x + x, t.y + y, t.fout(Interp.pow2Out) * Mathf.clamp(range / 15.0F, 3.0F, 14.0F), color, 0.5F);
                });
            });
            z(99.999F);
            color(Color.gray);
            alpha(0.85F);
            float intensity = WHSettings.detailCount((int) Mathf.clamp(range / 10.0F, 5.0F, 25.0F), 4);

            for (int i = 0; i < 4; ++i) {
                rand.setSeed(((long) e.id << 1) + i);
                float lenScl = rand.random(0.4F, 1.0F);
                int fi = i;
                e.scaled(e.lifetime * lenScl, (eIn) -> {
                    randLenVectors(eIn.id + fi - 1, eIn.fin(Interp.pow10Out), e.particles(eIn.id + fi - 1, (int) (intensity / 2.5F)), 8.0F * intensity, (x, y, in, out) -> {
                        float fout = eIn.fout(Interp.pow5Out) * rand.random(0.5F, 1.0F);
                        Fill.circle(eIn.x + x, eIn.y + y, fout * (2.0F + intensity) * 1.8F);
                    });
                });
            }

        });
    }

    public static Effect sharpBlast(float lifetime, Color colorExternal, Color colorInternal, float range) {
        return new WHEffect(lifetime, range * 2.0F, (e) -> {
            Color tint = colorExternal == null ? e.color : colorExternal;
            randLenVectors(e.id, e.particles(e.id, (int) Mathf.clamp(range / 8.0F, 4.0F, 18.0F)), range / 8.0F, range * (1.0F + e.fout(Interp.pow2OutInverse)) / 2.0F, (x, y) -> {
                float angle = Mathf.angle(x, y);
                float width = e.foutpowdown() * rand.random(range / 6.0F, range / 3.0F) / 2.0F * e.fout();
                rand.setSeed(e.id);
                float length = rand.random(range / 2.0F, range * 1.1F) * e.fout();
                color(tint);
                WHFill.tri(e.x + x, e.y + y, width, range / 3.0F * e.fout(Interp.pow2In), angle - 180.0F);
                WHFill.tri(e.x + x, e.y + y, width, length, angle);
                color(colorInternal);
                width *= e.fout();
                WHFill.tri(e.x + x, e.y + y, width / 2.0F, range / 3.0F * e.fout(Interp.pow2In) * 0.9F * e.fout(), angle - 180.0F);
                WHFill.tri(e.x + x, e.y + y, width / 2.0F, length / 1.5F * e.fout(), angle);
            });
        });
    }

    public static Effect crossBlastArrow45(float lifetime, Color color, Color to, float width, float length, float arrowStartLen, float range) {
        return new WHEffect(lifetime, (e) -> {
            color(color, to, e.fout());
            Drawf.light(e.x, e.y, e.fout() * 70.0F, e.color, 0.7F);
            e.scaled(lifetime / 3, (ix) -> {
                stroke(1.35F * ix.fout());
                circle(e.x, e.y, range * ix.finpow());
            });
            rand.setSeed(e.id);
            float randL = rand.random(length) + 0.1f * length;
            float f = Mathf.curve(e.fin(), 0, 0.08f);

            for (int i = 0; i < 4; ++i) {
                Tmp.v1.trns(45 + i * 90, arrowStartLen);
                Drawn.arrow(e.x + Tmp.v1.x, e.y + Tmp.v1.y, width * (e.fout() * 3f + 1) / 4 * e.fout(Interp.pow3In), (length + randL) * f * e.fout(Interp.pow3), -randL / 6f * f, (float) (i * 90 + 45));
            }
        }).budget(WHEffectBudget.Kind.CORE);
    }

    public static Effect crossBlast(Color color, float size, float rotate) {
        return new WHEffect(Mathf.clamp(size / 3.0F, 35.0F, 240.0F), size * 2.0F, (e) -> {
            color(color, Color.white, e.fout() * 0.55F);
            Drawf.light(e.x, e.y, e.fout() * size, color, 0.7F);
            e.scaled(10.0F, (ix) -> {
                stroke(1.35F * ix.fout());
                circle(e.x, e.y, size * 0.7F * ix.finpow());
            });
            rand.setSeed(e.id);
            float sizeDiv = size / 1.5F;
            float randL = rand.random(sizeDiv);

            for (int i = 0; i < 4; ++i) {
                WHFill.tri(e.x, e.y, size / 20.0F * (e.fout() * 3.0F + 1.0F) / 4.0F * (e.fout(Interp.pow3In) + 0.5F) / 1.5F, (sizeDiv + randL) * Mathf.curve(e.fin(), 0.0F, 0.05F) * e.fout(Interp.pow3), (float) (i * 90) + rotate);
            }

        }).budget(WHEffectBudget.Kind.CORE);
    }

    public static Effect plasmaShoot(float lifetime, Color color, float size, int amount) {
        return new WHEffect(lifetime, e -> {
            rand.setSeed(e.id);
            color(color);
            randLenVectors(e.id, e.particles(e.id, amount), size * 0.85f * Mathf.curve(e.fin(), 0, 0.08f), size * 0.15f * rand.random(0.5f, 1.3f) * e.finpow(), (x, y) -> {
                Fill.circle(e.x + x, e.y + y, Mathf.curve(e.fin(), 0, 0.08f) * e.fout() * 5 * rand.random(0.5f, 1.3f));
            });
        });
    }

    public static Effect plasmaShock(float lifetime, Color color, float radius) {
        return new WHEffect(lifetime, radius * 3f, e -> {
            float spread = e.fin(Interp.pow3Out);
            float fade = e.fout(Interp.pow2Out);
            float flash = 1f - Mathf.curve(e.fin(), 0.08f, 0.42f);
            float wave = radius * e.fin(Interp.pow2Out);
            WHFill.shockWave(e.x, e.y, wave, radius * 0.18f * e.fout(), 1f, 0f,
                    Tmp.c1.set(color).a(0f), Tmp.c2.set(color).a(0.92f * e.fout()));
            WHEffectBloom.ring(e.x, e.y, wave, radius * 0.075f * e.fout(), color, fade);
            int count = e.particles(e.id, WHSettings.detailCount(8, 4));
            rand1.setSeed(e.id);
            for (int p = 0; p < count; p++) {
                float angle = e.rotation + (p + rand1.range(0.35f)) * 360f / count;
                float reach = radius * rand1.random(0.58f, 1.12f);
                float age = Mathf.clamp(e.fin() * rand1.random(1f, 1.55f));
                float thickness = radius * rand1.random(0.018f, 0.04f) * (1f - age);
                float head = reach * Interp.pow3Out.apply(Mathf.curve(age, 0f, 0.68f));
                float tail = reach * age * age;
                if (head <= tail) continue;
                float x = e.x + Angles.trnsx(angle, head);
                float y = e.y + Angles.trnsy(angle, head);
                Draw.color(WHPal.SkyBlueF, color, age);
                WHFill.tri(x, y, thickness, head - tail, angle + 180f);
                Fill.circle(x, y, thickness);
            }
            Draw.color();
            LocalGlow.halo(e.x, e.y, radius * (0.65f + spread), color, fade);
            LocalGlow.flare(e.x, e.y, 0f, radius * 1.6f, radius * 0.09f, WHPal.SkyBlueF, flash);
            WHEffectBloom.circle(e.x, e.y, radius * (0.12f + 0.22f * spread), color, fade);
            WHFill.shockWave(e.x, e.y, wave, radius * 0.026f * fade, 1f, 0f,
                    Tmp.c1.set(color).a(0f), Tmp.c2.set(WHPal.SkyBlueF).a(fade));
            Drawf.light(e.x, e.y, radius * 1.6f, color, fade);
        }).layer(Layer.bullet);
    }

    public static Effect plasmaBlast(float lifetime, Color color, int particles, float blastRadius) {
        return plasmaBlast(lifetime, color, particles, blastRadius, (int) Mathf.clamp(blastRadius / 5f, 8f, 12f));
    }

    public static Effect plasmaBlast(float lifetime, Color color, int particles, float blastRadius, int triangles) {
        return new WHEffect(lifetime, e -> {
            Color tint = color == null ? e.color : color;
            int particleCount = WHSettings.detailCount(particles, 4);

            color(tint);
            e.scaled(lifetime * 0.7f, a -> {
                rand.setSeed(a.id);
                randLenVectors(a.id + 999, e.particles(a.id + 999, particleCount * 3), blastRadius * 0.7f * Mathf.curve(a.fin(), 0, 0.08f), blastRadius * 0.3f * rand.random(0.8f, 1.2f) * a.finpow(), (x, y) -> {
                    Fill.circle(a.x + x, a.y + y, Mathf.curve(a.fin(), 0, 0.08f) * a.fout(Interp.pow10Out) * 4 * rand.random(0.7f, 1.6f));
                });
            });

            rand.setSeed(e.id);

            randLenVectors(e.id + 114514, e.particles(e.id + 114514, particleCount), blastRadius * rand.random(0.4f, 1) * e.fin(), (x, y) -> {
                float fout = e.fout(Interp.pow5Out);
                Fill.circle(e.x + x, e.y + y, 12 * rand.random(0.7f, 1f) * fout);
            });

          /*  e.scaled(lifetime * 0.6f, i -> {
                randLenVectors(i.id, particleCount, 1f + Mathf.randomSeed(i.id, 0.5f, 1) * blastRadius * 0.85f * i.finpow(), (x, y) -> {
                    WHFill.poly(i.x + x, i.y + y, 6, rand.random(0.5f, 1f) * blastRadius / 10 * i.fout(), rand.random(360) * i.fout() + 60f);
                });
            });*/
            e.scaled(lifetime, i -> {
                float intensity = 0.25f;
                color(tint);
                Fill.circle(i.x, i.y, intensity * blastRadius * i.fout(Interp.pow3Out));
                float scl = 0.3f * blastRadius;
                rand2.setSeed(i.id);
                float fade = i.fout(Interp.circleOut);
                float widthScale = i.foutpowdown();
                float backLength = scl / 3f * fade;
                int count = e.particles(i.id, triangles);
                rand1.setSeed(i.id);
                // 尖刺多时分区随机，避免几根叠成一根。
                boolean spread = triangles > 12;
                float start = spread ? rand1.random(360f) : 0f;
                for (int index = 0; index < count; index++) {
                    float angle = spread ? start + (index + rand1.range(0.28f)) * 360f / count : rand1.random(360f);
                    float dist = scl / 3f + rand1.random(scl * (1f + fade) / 1.5f);
                    float x = i.x + Angles.trnsx(angle, dist), y = i.y + Angles.trnsy(angle, dist);
                    float width = widthScale * rand2.random(scl / 6f, scl / 3f);
                    float length = rand2.random(scl, scl * 2f) * fade;
                    color(tint);
                    WHFill.tri(x, y, width, backLength, angle - 180f);
                    WHFill.tri(x, y, width, length, angle);
                    color(Color.black);
                    width *= i.fout() * 0.5f;
                    WHFill.tri(x, y, width, backLength * 0.9f * i.fout(), angle - 180f);
                    WHFill.tri(x, y, width, length / 1.5f * i.fout(), angle);
                }
                color(Pal.coalBlack);
                Fill.circle(i.x, i.y, intensity * blastRadius * 0.6f * i.fout(Interp.pow3Out));
            });
            Drawf.light(e.x, e.y, blastRadius * 0.64f, tint, 0.5f * e.fout());
        });
    }


    public static Effect fragImpact(float radius, Color tint, Color hot) {
        return new MultiEffect(
                generalExplosion(15f, tint, radius * 0.72f, 6, true).layer(Layer.bullet),
                circleOut(22f, tint, radius * 1.18f).startDelay(4f).layer(Layer.bullet),
                square(32f, hot, 6, radius * 1.18f, Mathf.clamp(radius * 0.08f, 2f, 3.6f)).layer(Layer.bullet));
    }

    public static Effect vortexRift(float lifetime, float radius) {
        Color edge = WHPal.SkyBlueF, blue = WHPal.SkyBlue;
        Color dark = blue.cpy().lerp(Color.black, 0.88f);
        return new WHEffect(lifetime, radius * 2.8f, hit -> {
            float split = Interp.pow3Out.apply(Mathf.curve(hit.fin(), 0f, 0.21f));
            float fade = hit.fout(0.62f);
            float length = radius * split * hit.fout(0.32f);
            float angle = hit.rotation + Mathf.randomSeed(hit.id, -18f, 18f);
            float width = radius * 0.21f * split * fade * fade;
            float stroke = Mathf.clamp(radius * 0.045f, 2f, 4f) * fade;
            float inner = Tmp.c1.set(dark).a(fade).toFloatBits();
            float outer = Tmp.c2.set(blue).lerp(dark, 0.48f).a(fade).toFloatBits();

            // 两侧沿同一条折线撕开，收尾时先合拢再消失。
            for (int side : Mathf.signs) {
                rand1.setSeed(hit.id);
                Tmp.v1.trns(angle, -length).add(hit.x, hit.y);
                Tmp.v2.set(Tmp.v1);
                for (int part = 1; part <= 12; part++) {
                    float along = part / 6f - 1f;
                    float taper = 1f - Math.abs(along);
                    float offset = rand1.range(0.075f) * length * taper;
                    float gap = width * taper * rand1.random(0.52f, 1.38f);
                    Tmp.v3.trns(angle, along * length, offset).add(hit.x, hit.y);
                    Tmp.v4.trns(angle, along * length, offset + gap * side).add(hit.x, hit.y);
                    Fill.quad(Tmp.v1.x, Tmp.v1.y, inner, Tmp.v2.x, Tmp.v2.y, outer,
                            Tmp.v4.x, Tmp.v4.y, outer, Tmp.v3.x, Tmp.v3.y, inner);
                    Draw.color(blue, edge, taper);
                    Lines.stroke(stroke * (0.5f + taper));
                    Lines.line(Tmp.v2.x, Tmp.v2.y, Tmp.v4.x, Tmp.v4.y, false);
                    if (radius > 100f) {
                        WHEffectBloom.line(Tmp.v2.x, Tmp.v2.y, Tmp.v4.x, Tmp.v4.y, stroke * 2f, blue, fade * 0.62f);
                    }
                    Tmp.v1.set(Tmp.v3);
                    Tmp.v2.set(Tmp.v4);
                }
            }

            rand2.setSeed(hit.id + 71L);
            int count = hit.particles(hit.id, WHSettings.detailCount(12, 6));
            for (int part = 0; part < count; part++) {
                int side = part % 2 == 0 ? 1 : -1;
                float dist = rand2.random(0.24f, 0.76f) * radius * hit.fin(Interp.pow2Out);
                float along = rand2.range(0.78f) * length - side * dist * 0.42f;
                float size = rand2.random(0.045f, 0.095f) * radius * hit.fout();
                Tmp.v1.trns(angle, along, side * dist).add(hit.x, hit.y);
                float turn = angle + side * rand2.random(92f, 128f);
                Draw.color(blue, edge, hit.fout());
                Drawf.tri(Tmp.v1.x, Tmp.v1.y, size, size * 2.5f, turn);
                Draw.color(dark);
                Drawf.tri(Tmp.v1.x, Tmp.v1.y, size, size * 1.6f, turn + 180f);
            }
            Drawf.light(hit.x, hit.y, radius, blue, fade * 0.75f);
        }).budget(WHEffectBudget.Kind.CORE);
    }

    public static Effect plasmaBurst(float radius) {
        Color blue = WHPal.SkyBlue, hot = WHPal.SkyBlueF;
        Color deep = blue.cpy().lerp(Pal.coalBlack, 0.62f);
        float layer = Layer.bullet;
        return new MultiEffect(
                new WHEffect(90, radius * 2.5f, blast -> {
                    float spread = blast.fin(Interp.pow3Out);
                    float fade = blast.fout(Interp.pow2In);
                    z(EFFECT_MASK);
                    Fill.light(blast.x, blast.y, 40, radius * spread, Tmp.c1.set(deep).a(fade * 0.84f), Color.clear);
                    z(layer);
                    Drawf.light(blast.x, blast.y, radius * 0.76f, blue, fade * 0.56f);
                    LocalGlow.flare(blast.x, blast.y, blast.rotation, radius * (0.32f + spread * 0.56f),
                            radius * 0.07f, hot, blast.foutpowdown() * 0.6f);
                    blast.scaled(31f, wa -> {
                        z(EFFECT_MASK + 0.0005f);
                        float front = radius * 1.24f * wa.fin(Interp.pow2Out);
                        float strength = wa.fout(0.65f);
                        float width = Math.min(front * 0.8f, radius * 0.24f * strength);
                        float crest = front - width * 0.12f;
                        if (width <= 0f) return;
                        Color rim = Tmp.c2.set(blue).a(strength * 0.74f);
                        Color edge = Tmp.c3.set(hot).a(strength);
                        WHFill.shockWave(wa.x, wa.y, crest, width * 0.88f, 1f, 0f, Tmp.c1.set(blue).a(0f), rim);
                        WHFill.shockWave(wa.x, wa.y, front, width * 0.12f, 1f, 0f, rim, edge);
                    });
                }).budget(WHEffectBudget.Kind.EXPLOSION).layer(layer),
                trailLighting(120, blue, 5, radius * 1.2f, 40, 2.7f, 9f, false).layer(layer),
                hitSpark(76f, hot, 38, radius * 1.17f, 2.4f, 23f).layer(layer),
                square(94f, blue, 36, radius, 6f).layer(layer));
    }

    public static Effect crescentShockWave(float lifetime, Color tint, float radius, float... angles) {
        int amount = angles.length == 0 ? 2 : angles.length;
        return crescentShockWave(lifetime, amount, lifetime * 0.13f / amount, tint, radius, angles);
    }

    // 每片单独计时，最后一片播完再结束整个特效。
    public static Effect crescentShockWave(float lifetime, int amount, float interval, Color tint, float radius, float... angles) {
        if (amount <= 0 || lifetime <= 0f) return Fx.none;
        float gap = Math.max(0f, interval);
        float[] directions = angles.clone();
        // 单片直接包住爆心，多片才分开各自的圆心。
        float curveScale = amount == 1 ? 1f : Math.min(0.46f, 2f / amount);
        return new WHEffect(lifetime + gap * (amount - 1), radius * 3.8f, e -> {
            Color color = tint == null ? e.color : tint;
            for (int wave = 0; wave < amount; wave++) {
                float time = (e.time - gap * wave) / lifetime;
                if (time < 0f) break;
                if (time >= 1f) continue;
                boolean wide = wave % 2 == 0;
                float angle = directions.length == 0 ? e.rotation + 360f * wave / amount : directions[wave % directions.length];
                float spread = Interp.pow3Out.apply(Mathf.curve(time, 0f, 0.74f));
                float rise = Interp.smooth.apply(Mathf.curve(time, 0.18f, 0.72f));
                float fade = Mathf.curve(time, 0f, 0.12f) * (1f - Mathf.curve(time, 0.66f, 1f));
                float size = radius * (0.14f + (wide ? 0.94f : 0.8f) * spread);
                float curveRadius = size * curveScale * (wide ? 1f : 0.94f);
                float offset = size - curveRadius;
                float x = e.x + Mathf.cosDeg(angle) * offset, y = e.y + Mathf.sinDeg(angle) * offset;
                float arc = 180f * Mathf.curve(time, 0f, 0.18f) * (1f - 0.35f * Mathf.curve(time, 0.76f, 1f));
                float width = amount == 1 ? 0.082f : wide ? 0.145f : 0.12f;
                drawCrescent(x, y, curveRadius, angle, arc, radius * width, color, fade, rise, wide, true, amount == 1 ? 0.62f : 1f, 0f);
            }
        }).budget(WHEffectBudget.Kind.CORE).layer(EFFECT_MASK + 0.001f);
    }

    public static Effect orbitCrescent(float lifetime, Color tint, float radius) {
        return orbitCrescent(lifetime, tint, radius, true);
    }

    public static Effect orbitCrescent(float lifetime, Color tint, float radius, boolean highCenter) {
        if (lifetime <= 0f) return Fx.none;
        return new WHEffect(lifetime, radius * 2.8f, e -> {
            float fade = Mathf.curve(e.fin(), 0f, 0.08f) * e.fout(0.14f);
            float phase = (highCenter ? 1f : -1f) * (360f * e.fin() - 90f);
            float size = e.data instanceof Float scale ? radius * scale : radius;
            drawCrescent(e.x, e.y, size, e.rotation, 168f, size * 0.12f,
                    tint == null ? e.color : tint, fade * 0.86f, 0f, highCenter, false, 0.4f, phase);
        }).layer(Layer.bullet);
    }

    public static Effect spiralCrescent(float lifetime, Color tint, float radius) {
        return spiralCrescent(lifetime, tint, radius, false);
    }

    public static Effect spiralCrescent(float lifetime, Color tint, float radius, boolean highCenter) {
        if (lifetime <= 0f) return Fx.none;
        return new WHEffect(lifetime, radius * 2.8f, e -> {
            float time = e.fin();
            float fade = Mathf.curve(time, 0f, 0.12f) * e.fout(0.24f);
            float size = radius * e.fout(Interp.pow2Out);
            float turn = 85f * time + 105f * time * time;
            float arc = 138f * Interp.sineOut.apply(Mathf.curve(time, 0f, 0.45f));
            drawCrescent(e.x, e.y, size, e.rotation, arc, size * 0.09f,
                    tint == null ? e.color : tint, fade, 0f, highCenter, false, 0.4f, highCenter ? turn : -turn);
        }).layer(Layer.bullet);
    }

    private static void drawCrescent(float x, float y, float radius, float turn, float arc, float width,
                                     Color color, float fade, float rise, boolean highCenter, boolean shockWave, float depth, float phase) {
        if (fade <= 0f || radius <= 0f || arc <= 0f) return;
        int segments = Mathf.clamp(Mathf.ceil(circleVertices(radius) * arc / 360f), 8, 36);
        segments += segments % 2;
        float start = phase - arc * 0.5f, step = arc / segments;
        float cos = Mathf.cosDeg(turn), sin = Mathf.sinDeg(turn);
        float depthCos = depth * cos, depthSin = depth * sin;
        float lift = 0f, scale = 0f, shadow = 0f;
        if (rise > 0f) {
            float span = Math.max(0.001f, 1f - Mathf.cosDeg(arc * 0.5f));
            if (highCenter) {
                scale = rise * 0.58f * depth / span;
                lift = scale * (span - 1f);
            } else {
                scale = -rise * Math.min(0.2f / span, 1.5f);
                lift = rise * 0.32f - scale;
            }
            shadow = Tmp.c1.set(Color.black).a(0.28f * rise * fade).toFloatBits();
        }
        float lastX = 0f, lastY = 0f, lastInnerX = 0f, lastInnerY = 0f;
        float clear = Tmp.c1.set(color).a(0f).toFloatBits();
        float rim = Tmp.c1.a(fade * 0.9f).toFloatBits();
        float bright = Tmp.c1.lerp(Color.white, shockWave ? 0.58f : 0.26f).a(fade).toFloatBits();
        float layer = Draw.z(), currentLayer = layer;
        float lastDepth = 0f;
        float thickness = width * fade;
        for (int index = 0; index <= segments; index++) {
            float part = (float) index / segments;
            float angle = start + index * step;
            float forward = Mathf.cosDeg(angle), side = Mathf.sinDeg(angle);
            float dx = forward * depthCos - side * sin, dy = forward * depthSin + side * cos;
            float groundX = x + dx * radius, groundY = y + dy * radius;
            float px = groundX, py = groundY, height = 0f;
            float taper = Mathf.sinDeg(part * 180f);
            if (rise > 0f) {
                height = lift + scale * forward;
                float dist = radius / (1f - height * 0.2f);
                Tmp.v5.set(x + dx * dist, y + dy * dist);
                if (Core.camera != null)
                    WHUtils.getParallaxFrom(Tmp.v5, Core.camera.position, radius * height, 0.00028f);
                px = Tmp.v5.x;
                py = Tmp.v5.y;
            } else if (!shockWave) {
                taper *= (0.82f + 0.38f * forward) * Mathf.lerp(0.64f, 1.36f, highCenter ? part : 1f - part);
                float nextLayer = forward + lastDepth >= 0f ? EFFECT_MASK + 0.001f : EFFECT_BOTTOM - 0.001f;
                if (index > 0 && nextLayer != currentLayer) {
                    Draw.z(nextLayer);
                    currentLayer = nextLayer;
                }
                lastDepth = forward;
            }
            float size = thickness * taper * (0.8f + height * 0.46f);
            float nx = (forward * cos - side * depthSin) * size, ny = (forward * sin + side * depthCos) * size;
            float innerX = px - nx * (1f + height), innerY = py - ny * (1f + height);
            float edgeX = px - nx * 0.44f, edgeY = py - ny * 0.44f;
            float outerX = px + nx * 0.32f, outerY = py + ny * 0.32f;
            if (rise > 0f) {
                // 投影留在原来的弧线上，亮边继续抬升。
                float backX = groundX - nx * 0.68f, backY = groundY - ny * 0.68f;
                if (index > 0) {
                    Fill.quad(lastInnerX, lastInnerY, clear, lastX, lastY, shadow, groundX, groundY, shadow, backX, backY, clear);
                }
                lastX = groundX;
                lastY = groundY;
                lastInnerX = backX;
                lastInnerY = backY;
            }
            if (index > 0) {
                Fill.quad(Tmp.v1.x, Tmp.v1.y, clear, Tmp.v2.x, Tmp.v2.y, rim, edgeX, edgeY, rim, innerX, innerY, clear);
                Fill.quad(Tmp.v2.x, Tmp.v2.y, rim, Tmp.v3.x, Tmp.v3.y, bright, px, py, bright, edgeX, edgeY, rim);
                Fill.quad(Tmp.v3.x, Tmp.v3.y, bright, Tmp.v4.x, Tmp.v4.y, clear, outerX, outerY, clear, px, py, bright);
            }
            Tmp.v1.set(innerX, innerY);
            Tmp.v2.set(edgeX, edgeY);
            Tmp.v3.set(px, py);
            Tmp.v4.set(outerX, outerY);
        }
        if (currentLayer != layer) Draw.z(layer);
    }

    public static Effect goldenPillar(float lifetime, float radius) {
        Color gold = Color.valueOf("ffbf60"), light = Color.valueOf("fff4b5");
        return new WHEffect(lifetime, radius * 7f, e -> {
            float time = e.fin();
            float fade = Mathf.curve(time, 0f, 0.08f) * (1f - Mathf.curve(time, 0.62f, 1f));
            float size = radius * (0.6f + 0.4f * Interp.pow3Out.apply(time));
            float top = e.y + radius * 3.4f;
            LocalGlow.halo(e.x, e.y, size * 1.8f, gold, fade);
            LocalGlow.halo(e.x, e.y, size * 0.78f, light, fade);
            LocalGlow.flare(e.x, (e.y + top) * 0.5f, 90f, radius * 1.9f, radius * 0.14f, gold, fade);
            color(light);
            Draw.alpha(fade);
            Lines.stroke(radius * 0.045f * fade);
            Lines.line(e.x, e.y, e.x, top, false);
            WHEffectBloom.line(e.x, e.y, e.x, top, radius * 0.12f, gold, fade);

            int segments = Mathf.clamp(circleVertices(size), 20, 42);
            for (int band = 0; band < 2; band++) {
                float turn = time * 290f + band * 165f;
                float lastX = 0f, lastY = 0f;
                for (int index = 0; index <= segments; index++) {
                    float part = (float) index / segments;
                    float angle = turn + part * 285f;
                    float dx = Mathf.cosDeg(angle) * size * (0.87f + band * 0.13f);
                    float x = e.x + dx;
                    float y = e.y + size * (Mathf.sinDeg(angle) * 0.48f + part * 0.53f + band * 0.39f - 0.3f)
                            + dx * (band == 0 ? -0.24f : 0.38f);
                    float power = Mathf.sinDeg(part * 180f) * fade;
                    if (index > 0) {
                        color(gold, Color.white, power);
                        Draw.alpha(power);
                        Lines.stroke(size * 0.052f * power);
                        Lines.line(lastX, lastY, x, y);
                    }
                    lastX = x;
                    lastY = y;
                }
            }
            rand.setSeed(e.id);
            color(light);
            for (int index = 0; index < 14; index++) {
                float rise = (time + rand.random(1f)) % 1f;
                float x = e.x + rand.range(size);
                float y = e.y + radius * rise * 2.6f;
                Draw.alpha(fade * Mathf.sinDeg(rise * 180f));
                Fill.circle(x, y, radius * rand.random(0.012f, 0.038f));
            }
        }).budget(WHEffectBudget.Kind.CORE);
    }

    public static Effect nuclearWave(float radius) {
        return new WHEffect(42f, radius * 2.5f, wave -> {
            float force = wave.rotation;
            float travelTime = force > 1f ? 15f : 21f;
            float progress = Mathf.curve(wave.fin(), 0f, travelTime / wave.lifetime);
            float front = radius * Interp.pow2Out.apply(progress);
            if (progress > 0f && progress < 1f) {
                float fade = Mathf.clamp(force * (1f - Mathf.curve(progress, 0.48f, 1f)));
                float width = Math.min(front * 0.65f, radius * (0.28f - 0.15f * progress) * force);
                float crest = front - width * 0.14f;
                Color clear = Tmp.c1.set(WHPal.ShootOrange).a(0f);
                Color dust = Tmp.c2.set(WHPal.ShootOrange).a(fade * 0.77f);
                Color light = Tmp.c3.set(WHPal.ShootOrangeLight).a(fade * 0.93f);
                WHFill.shockWave(wave.x, wave.y, crest, width * 0.86f, 1f, 0f, clear, dust);
                WHFill.shockWave(wave.x, wave.y, front, width * 0.14f, 1f, 0f, dust, light);

                rand1.setSeed(wave.id);
                int sections = WHSettings.detailCount(14, 8);
                color(WHPal.ShootOrangeLight, WHPal.ShootOrange, progress);
                for (int part = 0; part < sections; part++) {
                    float angle = 360f * part / sections + rand1.range(9f);
                    float edge = crest + width * rand1.random(-0.18f, 0.24f);
                    float arc = rand1.random(0.027f, 0.058f);
                    float shine = fade * rand1.random(0.55f, 1f);
                    Draw.alpha(shine);
                    stroke(width * 0.22f * shine);
                    Lines.arc(wave.x, wave.y, edge, arc, angle, 84);
                }
            }

            // 尘土被波推起，波过去后再落下。
            rand1.setSeed(wave.id);
            int dust = wave.particles(wave.id + 31L, (int) (WHSettings.detailCount(96, 36) * force));
            for (int part = 0; part < dust; part++) {
                float angle = rand1.random(360f);
                float delay = rand1.random(1f, travelTime * 0.8f);
                float age = (wave.time - delay) / rand1.random(8f, 23f);
                float width = rand1.random(3f, 8.5f) * force;
                if (age <= 0f || age >= 1f) continue;
                float distance = radius * Interp.pow2Out.apply(delay / travelTime);
                float push = Math.min(radius - distance, width * 8f) * Interp.pow3Out.apply(age);
                Tmp.v1.trns(angle, distance + push).add(wave.x, wave.y);
                Color ground = Vars.world.floorWorld(Tmp.v1.x, Tmp.v1.y).mapColor;
                color(Pal.lightishGray, ground, age);
                Draw.alpha((1f - age) * 0.82f);
                float size = width * (0.72f + age) * (1f - age);
                Fill.poly(Tmp.v1.x, Tmp.v1.y, 5, size, angle + age * 40f);
                stroke(size * 0.44f);
                Lines.lineAngle(Tmp.v1.x, Tmp.v1.y, angle + 180f, size * 2.1f, false);
            }
            Draw.z(Layer.groundUnit - 1f);

            rand1.setSeed(wave.id + 79L);
            int stones = wave.particles(wave.id, (int) (WHSettings.detailCount(38, 16) * force));
            for (int part = 0; part < stones; part++) {
                float angle = rand1.random(360f);
                float delay = rand1.random(2f, 12f);
                float age = (wave.time - delay) / rand1.random(14f, 29f);
                float size = rand1.random(3f, 9f) * force;
                float kick = radius * rand1.random(0.1f, 0.24f);
                if (age <= 0f || age >= 1f) continue;
                float distance = radius * Interp.pow2Out.apply(delay / travelTime) + kick * Interp.pow3Out.apply(age);
                Tmp.v1.trns(angle, distance).add(wave.x, wave.y);
                Color ground = Vars.world.floorWorld(Tmp.v1.x, Tmp.v1.y).mapColor;
                color(WHPal.ShootOrange, ground, age);
                Draw.alpha(1f - age);
                Fill.poly(Tmp.v1.x, Tmp.v1.y, 4, size * (1f - age), angle + 50f * age);
            }
        }).budget(WHEffectBudget.Kind.EXPLOSION).layer(Layer.bullet);
    }

    public static Effect nuclearExplosion(float size) {
        Color heat = WHPal.ShootOrange, fire = Pal.slagOrange;
        Effect scorch = new WHEffect(294f, size * 4.5f, blast -> {
            float age = blast.time;
            float front = Interp.pow3Out.apply(Mathf.clamp(age / 25f));
            float shade = 0.82f * (1f - Mathf.curve(age, 172f, blast.lifetime));
            Fill.light(blast.x, blast.y, 42, size * (0.48f + 1.74f * front), Tmp.c1.set(Color.black).a(shade), Color.clear);
        }).budget(WHEffectBudget.Kind.EXPLOSION).layer(Layer.scorch + 0.1f);
        TrailEffect embers = trailCircleHitSpark(78f, heat, 26, size * 2.45f, 2.3f, 11f);
        embers.bloomIntensity = 0.26f;

        return new MultiEffect(
                scorch,
                impactCracks(size * 2.65f),
                instRotation(16f, WHPal.ShootOrangeLight, size * 2.8f, 30f, true).layer(Layer.bullet),
                sharpBlast(23f, fire, WHPal.ShootOrangeLight, size * 1.65f).layer(Layer.bullet),
                circleOut(28f, heat, size * 3.25f, 28, 0.92f).startDelay(3f).layer(Layer.bullet),
                arcBurst3D(42f, heat, 10, size * 2.7f, 8f, 26f, 22f).startDelay(5f).layer(Layer.bullet),
                embers.layer(Layer.bullet),
                new WHEffect(236f, size * 6f, smoke -> {
                    float age = smoke.time;
                    float spread = Interp.pow3Out.apply(Mathf.curve(age, 0f, 138f));
                    float fade = 1f - Mathf.curve(age, 125f, smoke.lifetime);
                    TextureRegion puff = Core.atlas.find("circle-shadow");
                    float diameter = size * 5.4f * spread;
                    color(Pal.coalBlack, 0.86f * fade);
                    Draw.rect(puff, smoke.x, smoke.y, diameter, diameter);

                    rand1.setSeed(smoke.id);
                    int count = Math.max(14, smoke.particles(smoke.id, WHSettings.detailCount(30, 16)));
                    float start = rand1.random(360f);
                    for (int part = 0; part < count; part++) {
                        float angle = start + (part + rand1.range(0.28f)) * 360f / count + 14f * spread;
                        float reach = size * rand1.random(1.24f, 1.62f) * spread;
                        float width = size * rand1.random(1.48f, 1.92f) * spread;
                        Tmp.v1.trns(angle, reach).add(smoke.x, smoke.y);
                        color(Pal.coalBlack, Pal.stoneGray, rand1.random(0.12f, 0.58f) * spread);
                        Draw.alpha(fade * rand1.random(0.68f, 0.9f));
                        Draw.rect(puff, Tmp.v1.x, Tmp.v1.y, width, width);
                    }

                    // 火球从中心冷却，外沿最后熄灭。
                    float glow = 1f - Mathf.curve(age, 90f, 155f);
                    if (glow <= 0f) return;
                    float radius = size * (0.18f + 0.68f * Interp.pow3Out.apply(Mathf.clamp(age / 16f))
                            + 0.46f * Interp.pow2Out.apply(Mathf.clamp(age / 90f)));
                    float hole = Mathf.curve(age, 22f, 120f);
                    float crest = radius * (0.34f + 0.33f * hole);
                    float thickness = radius * (1.48f - 0.42f * hole);
                    Color hot = Tmp.c2.set(WHPal.ShootOrangeLight).lerp(fire, Mathf.curve(age, 6f, 34f))
                            .lerp(Pal.darkFlame, Mathf.curve(age, 34f, 96f));
                    Fill.light(smoke.x, smoke.y, 36, radius * 1.24f, Tmp.c1.set(hot).a(glow * (1f - hole)), Color.clear);
                    int flames = Math.max(12, smoke.particles(smoke.id + 1L, WHSettings.detailCount(22, 12)));
                    rand1.setSeed(smoke.id + 1L);
                    for (int part = 0; part < flames; part++) {
                        float angle = start + (part + rand1.range(0.22f)) * 360f / flames - hole * 18f;
                        float width = thickness * rand1.random(0.86f, 1.18f);
                        Tmp.v1.trns(angle, crest + width * rand1.range(0.12f)).add(smoke.x, smoke.y);
                        color(hot, fire, rand1.random(0.12f, 0.56f));
                        Draw.alpha(glow * rand1.random(0.32f, 0.56f));
                        Draw.rect(puff, Tmp.v1.x, Tmp.v1.y, width, width);
                    }
                }).budget(WHEffectBudget.Kind.SMOKE),
                new WHEffect(16f, size * 5f, flash -> {
                    float spread = flash.fin(Interp.pow3Out);
                    float fade = flash.fout(Interp.pow2Out);
                    float radius = size * (0.33f + 1.23f * spread);
                    Color hot = Tmp.c1.set(WHPal.ShootOrangeLight).a(fade);
                    Fill.light(flash.x, flash.y, 36, radius, hot, Color.clear);
                    Drawf.light(flash.x, flash.y, size * 2.4f, heat, flash.fout() * 0.72f);
                }).budget(WHEffectBudget.Kind.CORE).layer(Layer.bullet),
                hitPoly(108f, Pal.stoneGray, Pal.darkishGray, 42, size * 1.86f, 8f, 5, 75f).layer(Layer.blockOver),
                hitSpark(48f, WHPal.ShootOrangeLight, 168, size * 3.55f, 3.2f, 56f).layer(Layer.bullet),
                hitSpark(72f, fire, 72, size * 2.8f, 2.4f, 28f).startDelay(8f).layer(Layer.bullet),
                square(76f, heat, 48, size * 2.28f, 4f).startDelay(9f).layer(Layer.bullet));
    }

    public static Effect impactCracks(float radius) {
        return new WHEffect(148f, radius * 2.5f, effect -> {
            color(Pal.coalBlack, Color.black, 0.68f);
            Draw.alpha(0.94f * effect.fout(0.6f));
            rand1.setSeed(effect.id);
            float start = rand1.random(360f);
            for (int ray = 0; ray < 11; ray++) {
                rand1.setSeed(effect.id * 31L + ray);
                float angle = start + ray * (360f / 11f) + rand1.range(13f);
                float offset = ray % 3 == 0 ? rand1.random(0.36f, 0.52f) : rand1.random(0.08f, 0.29f);
                float age = effect.time - offset * 16f;
                if (age <= 0f) continue;
                int parts = rand1.random(4, 7);
                float grow = parts * Interp.pow2Out.apply(Mathf.clamp(age / rand1.random(10f, 18f)));
                float length = radius * (rand1.random(0.74f, 1.04f) - offset) / parts;
                float width = radius * rand1.random(0.016f, 0.031f) * (1f + 0.45f * Mathf.clamp(1f - age / 18f));
                Tmp.v1.trns(angle + rand1.range(26f), radius * offset).add(effect.x, effect.y);
                // 每段只长一次，后面的裂缝沿着前一段的末端继续走。
                for (int part = 0; part < grow; part++) {
                    float progress = Math.min(1f, grow - part);
                    float turn = angle + rand1.range(39f);
                    Tmp.v2.trns(turn, length * rand1.random(0.62f, 1.34f) * progress).add(Tmp.v1);
                    float thick = width * (1f - (float) part / parts);
                    stroke(thick);
                    line(Tmp.v1.x, Tmp.v1.y, Tmp.v2.x, Tmp.v2.y, false);
                    if (part > 0) Fill.circle(Tmp.v1.x, Tmp.v1.y, thick * 0.55f);
                    if (part == 2 || part == parts - 2) {
                        float side = turn + (rand1.chance(0.5f) ? 62f : -62f);
                        WHFill.tri(Tmp.v1.x, Tmp.v1.y, thick * 0.32f, length * progress * rand1.random(0.6f, 1.4f), side);
                    }
                    Tmp.v1.set(Tmp.v2);
                }
            }
        }).layer(Layer.debris);
    }

    public static Effect generalExplosion(float lifetime, Color color, float size, int amount, boolean smooth) {
        return new WHEffect(lifetime * 2.5f, e -> {
            Color tint = color == null ? e.color : color;
            int detailAmount = WHSettings.detailCount(amount, 4);

            color(tint);
            rand.setSeed(e.id);

            e.scaled(lifetime, i -> {
                float ringWidth = Mathf.clamp(size * 0.032f, 3f, 9f) * i.fout();
                float ringRadius = i.fin(Interp.circleOut) * size;
                float radius = (smooth ? 0f : 3f) + ringRadius;
                float flash = explosionBloomFlashDuration <= 0f ? 0f :
                        Mathf.clamp(1f - i.fin() / explosionBloomFlashDuration);
                Drawn.explosionRing(e.x, e.y, radius, ringWidth, tint, false,
                        explosionBloomRingIntensity * i.fout(Interp.pow2Out) * (1f + explosionBloomRingPulse * flash),
                        size * explosionBloomFlashRadius * flash, explosionBloomFlashIntensity * flash, e.id);
                if (smooth && WHSettings.effectEnabled()) {
                    WHFill.shockWave(e.x, e.y, size, size * 0.55f * i.fout(Interp.pow2Out), i.fin(Interp.circleOut), tint);
                }
                Drawn.ringTriangles(e.x, e.y, radius, i.fout(), e.id,
                        radius * explosionRingTriangleLength, radius * explosionRingTriangleWidth,
                        e.particles(e.id, WHSettings.detailCount(explosionRingTriangleCount, 1)));
            });

            float layer = Draw.z();
            if (layer == Layer.bullet) Draw.z(Layer.blockOver);
            color(Color.gray);
            drawHeightCircles(e.id, detailAmount / 2, e.x, e.y, 2f + size * 0.85f * e.finpow(),
                    e.rotation, 360f, size * 0.1f, e.fin(), (sx, sy, height) -> {
                        Fill.circle(sx, sy, e.fout() * (Math.max(size / 8, 6) + 0.5f) * (1f + height * 0.01f));
                    });
            Draw.z(layer);

            Draw.color(tint, Color.gray, e.fin());
            e.scaled(lifetime, e1 -> {
                stroke(2 * e1.fout());
                drawHeightSpark(e1.id + 1, e.particles(e1.id + 1, (int) (detailAmount * 1.5f)), e1.x, e1.y, 1f + Mathf.randomSeed(e1.id, 0.5f, 1) * size * 0.85f * e1.finpow(), e1.rotation, 360f, size * 0.11f, e1.finpow(), (sx, sy) -> {
                    float ang = Angles.angle(e1.x, e1.y, sx, sy);
                    lineAngle(sx, sy, ang, e1.fout() * Math.max(size / 8, 10) * Mathf.randomSeed(e1.id, 0.3f, 1.2f));
                });
                Drawf.light(e1.x, e1.y, size * 1.5f, tint, 0.8f * e1.fout());
            });
        }).budget(WHEffectBudget.Kind.EXPLOSION);
    }

    public static Effect mortarImpact(float radius) {
        Effect eruption = new WHEffect(87f, radius * 8f, e -> {
            e.scaled(15f, flash -> {
                float fade = flash.fout(Interp.pow2Out);
                LocalGlow.halo(e.x, e.y, radius * 2f, e.color, 0.95f * fade);
                color(e.color, Color.white, 0.8f);
                Draw.alpha(fade);
                Fill.circle(e.x, e.y, radius * (0.25f + flash.fin()) * fade);
            });

            int clouds = e.particles(e.id + 19L, 9);
            for (int i = 0; i < clouds; i++) {
                long seed = e.id + i * 109L;
                float delay = Mathf.randomSeed(seed + 1L, 1f, 10f);
                float age = (e.time - delay) / Mathf.randomSeed(seed + 2L, 51f, 77f);
                if (age < 0f || age >= 1f) continue;

                float rise = radius * Mathf.randomSeed(seed + 3L, 1.1f, 2.5f) * Interp.pow2Out.apply(age);
                float drift = radius * Mathf.randomSeed(seed + 4L, -0.65f, 0.65f) * age;
                float size = radius * Mathf.randomSeed(seed + 5L, 0.16f, 0.35f) * (1f + age);
                float fade = Mathf.curve(age, 0f, 0.12f) * (1f - age);
                color(Color.darkGray, Pal.stoneGray, 0.12f + 0.25f * age);
                Draw.alpha(0.82f * fade);
                Fill.circle(e.x + drift, e.y + rise, size);
            }

            int debris = e.particles(e.id, 16);
            for (int i = 0; i < debris; i++) {
                long seed = e.id + i * 73L;
                float age = e.time / Mathf.randomSeed(seed, 26f, 51f);
                if (age >= 1f) continue;

                float distance = radius * Mathf.randomSeed(seed + 1L, -2f, 2f);
                float height = radius * Mathf.randomSeed(seed + 2L, 0.9f, 2.8f);
                float x = e.x + distance * age;
                float y = e.y + 4f * height * age * (1f - age);
                float heading = Angles.angle(distance, 4f * height * (1f - 2f * age));
                float fade = 1f - age;
                color(e.color, Color.white, 0.65f * fade);
                stroke(2f * fade);
                Lines.lineAngle(x, y, heading + 180f, (7f + radius * 0.32f) * fade);
                Fill.circle(x, y, 2.4f * fade);
            }
        });
        return new MultiEffect(shellDust(71f, radius * 1.85f, 15), eruption);
    }

    public static Effect shellDust(float duration, float spread, int particles) {
        return new WHEffect(duration, spread * 4f, e -> {
            float fade = e.fout();
            e.scaled(10f, flash -> {
                color(e.color, Color.white, 0.5f);
                Draw.alpha(flash.fout());
                Fill.circle(e.x, e.y, spread * 0.19f * flash.fout());
            });

            color(e.color, Pal.stoneGray, 0.78f);
            Draw.alpha(0.77f * fade);
            Angles.randLenVectors(e.id, e.particles(e.id, particles), spread * e.fin(Interp.pow3Out), (x, y) -> {
                float rise = (spread - Mathf.len(x, y)) * e.fin() * 0.34f;
                float size = (spread * 0.14f + rise * 0.6f) * Mathf.curve(e.fin(), 0f, 0.13f);
                Fill.circle(e.x + x, e.y + y * 0.58f + rise, size);
            });
        });
    }

    public static Effect fireBombImpact(float radius) {
        Effect fire = new WHEffect(105f, radius * 5f, e -> {
            e.scaled(17f, flash -> {
                float fade = flash.fout(Interp.pow2In);
                LocalGlow.halo(e.x, e.y, radius * 1.65f, WHPal.ShootOrange, fade);
                WHEffectBloom.circle(e.x, e.y, radius * 0.3f, Pal.lightOrange, fade);
            });

            int count = e.particles(e.id, Mathf.clamp(Mathf.round(radius / tilesize), 4, 14));
            rand1.setSeed(e.id);
            for (int index = 0; index < count; index++) {
                float angle = e.rotation + index * 360f / count + rand1.range(22f);
                float age = e.time - rand1.random(8f);
                float life = rand1.random(60f, 97f);
                float distance = rand1.random(0.14f, 0.76f) * radius;
                float size = tilesize * rand1.random(0.85f, 1.15f);
                if (age <= 0f || age >= life) continue;
                float fade = Mathf.curve(age, 0f, 6f) * (1f - Mathf.curve(age, life * 0.44f, life));
                Tmp.v1.trns(angle, distance * Interp.pow3Out.apply(Mathf.curve(age, 0f, 16f))).add(e.x, e.y);
                float x = Tmp.v1.x, y = Tmp.v1.y;
                if (WHShaders.flame != null) {
                    FlameShader.draw(x, y, size * (0.6f + fade * 0.4f), age, e.id + index, fade, false);
                }
                WHEffectBloom.circle(x, y, size * 0.16f, Pal.slagOrange, 0.64f * fade);
            }
        });
        return new MultiEffect(fire, hitSpark(42f, WHPal.ShootOrange, 12, radius * 1.2f, 1.6f, 13f));
    }

    public static Effect line45Explosion(Color from, Color to, float size) {
        return new WHEffect(60f, size * 3.5f, e -> {
            Color tint = from == null ? e.color : from;
            WHEffectBloom.circle(e.x, e.y, size * 0.12f * e.fout(), tint, e.fout() * 0.55f);
            rand.setSeed(e.id);
            color(tint, to, e.finpow());
            stroke(Mathf.clamp(Math.max(1, size / 20), 1, 3) * e.fout());
            float radius = rand.random(size, size * 1.2f) * e.finpow();
            float length = rand.random(size * 0.08f) * e.foutpowdown() + rand.random(size * 0.15f, size * 0.5f) * e.fin();
            spikes(e.x, e.y, radius, length, 4, 45);
            for (int i = 0; i < 4; i++) {
                float angle = 45f + i * 90f;
                WHEffectBloom.energyLine(e.x + Angles.trnsx(angle, radius), e.y + Angles.trnsy(angle, radius),
                        e.x + Angles.trnsx(angle, radius + length), e.y + Angles.trnsy(angle, radius + length),
                        Lines.getStroke(), Draw.getColor(), explosionLineBloomIntensity * e.fout());
            }
            randLenVectors(e.id, e.particles(e.id, 4), 4f + e.fin() * 8f, (x, y) -> {
                color(tint, to, e.finpow());
                Fill.square(e.x + x, e.y + y, 0.5f + e.fout() * 6f, 45);
            });
        });
    }

    public static Effect airAsh(float lifetime, Color color, float range, float start, float pin, float width, int amount) {
/*         new MultiEffect(
        new WHEffect(lifetime, e -> {
            float fee = e.time < e.lifetime / 2 ? e.fin() * 2 : e.fout() * 2;
            for(int a : Mathf.signs){
                for(int i = 0; i < amount; i++){
                    float dx = WHUtils.dx(e.x, range * e.fin() + start, (e.time * 8 + i) * a + Mathf.randomSeed(e.id, -10, 10)),
                    dy = WHUtils.dy(e.y, range * e.fin() + start, (e.time * 8 + i) * a + Mathf.randomSeed(e.id, -10, 10));
                    color(color);
                    Fill.circle(dx, dy, (width * i / amount + 0.2f) * fee);
                }
            }
        }),
        new WHEffect(lifetime, e -> {
            float fee = e.time < e.lifetime / 2 ? e.fin() * 2 : e.fout() * 2;
            for(int a : Mathf.signs){
                for(int i = 0; i < amount; i++){
                    float dx = WHUtils.dx(e.x, (range - pin) * e.fin() + start, (e.time * 8 + i) * a + Mathf.randomSeed(e.id, -10, 10) + 120),
                    dy = WHUtils.dy(e.y, (range - pin) * e.fin() + start, (e.time * 8 + i) * a + Mathf.randomSeed(e.id, -10, 10) + 120);
                    color(color);
                    Fill.circle(dx, dy, (width * i / amount + 0.2f) * fee);
                }
            }
        }),
        new WHEffect(lifetime, e -> {
            float fee = e.time < e.lifetime / 2 ? e.fin() * 2 : e.fout() * 2;
            for(int a : Mathf.signs){
                for(int i = 0; i < amount; i++){
                    float dx = WHUtils.dx(e.x, (range - pin * 2) * e.fin() + start, (e.time * 8 + i) * a + Mathf.randomSeed(e.id, -10, 10) + 240),
                    dy = WHUtils.dy(e.y, (range - pin * 2) * e.fin() + start, (e.time * 8 + i) * a + Mathf.randomSeed(e.id, -10, 10) + 240);
                    color(color);
                    Fill.circle(dx, dy, (width * i / amount + 0.2f) * fee);
                }
            }
        })
        )*/
        ;
        return new MultiEffect(new TrailEffect(lifetime, range * 2, color, color, amount, 20, width).trailUpdater((e, trail, x, y, w, len, index) -> {
            rand.setSeed(e.id);
            color(color);
            float fee = e.time < e.lifetime / 2 ? e.fin() * 2 : e.fout() * 2;
            Draw.z(Layer.bullet + 0.01f);
            float random = rand.random(0f, 0.5f), offset = ((float) index / amount) * 360, r = Mathf.sign(rand.random(0, 1f) > 0.5f);
            float dx = WHUtils.dx(x, range * e.fin(Interp.smooth) + start, r * e.time * 6 + offset + random * 90), dy = WHUtils.dy(y, range * e.fin(Interp.smooth) + start, r * e.time * 6 + offset + random * 90);
            trail.length = (int) (fee * len);
            trail.update(dx, dy, e.fout(), w * fee);
        }), new TrailEffect(lifetime, range * 2, color, color, amount, 15, width).trailUpdater((e, trail, x, y, w, len, index) -> {
            rand.setSeed(e.id);
            color(color);
            float fee = e.time < e.lifetime / 2 ? e.fin() * 2 : e.fout() * 2;
            Draw.z(Layer.bullet + 0.01f);
            float random = rand.random(0f, 0.5f), offset = ((float) index / amount) * 360, r = Mathf.sign(rand.random(0, 1f) > 0.5f);
            float dx = WHUtils.dx(x, (range - pin) * e.fin(Interp.smooth) + start, r * e.time * 4 + offset + random * 90 + 120), dy = WHUtils.dy(y, (range - pin) * e.fin(Interp.smooth) + start, r * e.time * 4 + offset + random * 90 + 120);
            trail.length = (int) (fee * len);
            trail.update(dx, dy, e.fout(), w * fee);
        }), new TrailEffect(lifetime, range * 2, color, color, amount, 20, width).trailUpdater((e, trail, x, y, w, len, index) -> {
            rand.setSeed(e.id);
            color(color);
            float fee = e.time < e.lifetime / 2 ? e.fin() * 2 : e.fout() * 2;
            Draw.z(Layer.bullet + 0.01f);
            float random = rand.random(0f, 0.5f), offset = ((float) index / amount) * 360, r = Mathf.sign(rand.random(0, 1f) > 0.5f);
            float dx = WHUtils.dx(x, (range - pin * 2) * e.fin(Interp.smooth) + start, r * e.time * 2 + offset + random * 90 + 240), dy = WHUtils.dy(y, (range - pin * 2) * e.fin(Interp.smooth) + start, r * e.time * 2 + offset + random * 90 + 240);
            trail.length = (int) (fee * len);
            trail.update(dx, dy, e.fout(), w * fee);
        }));
    }


    public static Effect instShoot(Color color, Color colorInner) {
        return new WHEffect(24, e -> {
            e.scaled(10, (b) -> {
                color(Color.white, color, b.fin());
                stroke(b.fout() * 3.0F + 0.2F);
                circle(b.x, b.y, b.fin() * 50.0F);
            });
            color(color);

            for (int i : Mathf.signs) {
                WHFill.tri(e.x, e.y, 8 * e.fout(), 85, e.rotation + 90 * i);
                WHFill.tri(e.x, e.y, 8 * e.fout(), 50, 90 + 90 * i);
            }

            color(colorInner);

            for (int i : Mathf.signs) {
                WHFill.tri(e.x, e.y, 5 * e.fout(), 48, e.rotation + 90 * i);
                WHFill.tri(e.x, e.y, 5 * e.fout(), 29, 90 + 90 * i);
            }
        });
    }


    public static Effect subEffect(float lifetime, float radius, int num, float childLifetime, Interp spreadOutInterp, EffectParam drawer) {
        return new WHEffect(lifetime, Mathf.clamp(radius * 2f, 300, 1000), e -> {
            rand.setSeed(e.id);
            float finT = e.lifetime * e.fin(spreadOutInterp);

            for (int s = 0; s < num; s++) {
                float sBegin = rand.random(e.lifetime - childLifetime);
                float fin = (finT - sBegin) / childLifetime;

                if (fin < 0 || fin > 1) continue;

                float fout = 1 - fin;

                rand2.setSeed(e.id + s);
                float theta = rand2.random(0f, Mathf.PI2);
                v.set(Mathf.cos(theta), Mathf.sin(theta)).scl(radius * sBegin / (e.lifetime - childLifetime));

                Tmp.c1.set(e.color).lerp(Color.white, fout * 0.5f);
                color(Tmp.c1);
                drawer.draw(e.id + s + 9999, e.x + v.x, e.y + v.y, Mathf.radiansToDegrees * theta, fin);
            }
        });
    }

    public static Effect multipRings(float baseLifetime, Color color, float radius, float amount) {
        return new MultiEffect(new WHEffect(baseLifetime, radius * 2f, e -> {
            color(color);
            stroke(2f * e.fout());
            float height = 150f;
            for (int i = 0; i < amount; i++) {
                float yOffset = height * i * e.fin(Interp.pow2Out) / amount;
                randLenVectors(e.id, e.particles(e.id, 1), yOffset, 90, 0, (x, y) -> {
                    circle(x + e.x, y + e.y, radius * 1.2f);
                });
            }
        }), WHFx.subEffect(baseLifetime, radius, 15, 60f, Interp.pow3Out, (id, x, y, rotation, fin) -> {
            float height = 120f;
            float yOffset = height * fin;
            color(color);
            Tmp.v1.trns(90, yOffset);
            rand.random(id);
            float r = rand.random(0.5f, 2f), fout = 1 - fin;
            stroke(3f * Mathf.curve(fin, 0, 0.2f) * WHFx.fout(fin, 0.85f));
            randLenVectors(id, 2, radius * rand.random(1) * fout, (a, b) -> {
                lineAngle(a + x, Tmp.v1.y + b + y, 90, 12 * Interp.pow10Out.apply(fin) * r);
            });
            Tmp.v2.trns(90, height * fout);
            randLenVectors(id, 2, radius * rand.random(1) * fin, (c, d) -> {
                lineAngle(x + c, Tmp.v2.y + d + y, 90, 12 * Interp.pow2Out.apply(fin) * r);
            });
        }));
    }

    public static Effect arcSmelt(float lifetime, Color color, float radius, float amount) {
        return new WHEffect(lifetime, radius * 2f, e -> {
            float flameRadiusScl = 3f, flameRadiusMag = 0.3f, circleStroke = 1.5f;
            blend(Blending.additive);
            color(color, color, e.fin());

            stroke(circleStroke * e.fout(Interp.pow2Out));
            circle(e.x, e.y, radius / 3);
            color(color);
            float si = Mathf.absin(flameRadiusScl, flameRadiusMag);
            Fill.circle(e.x, e.y, 1.8f * e.finpow() + si);

            blend();
            reset();
            rand2.setSeed(e.id);
            e.scaled(lifetime, (e2) -> {
                for (int s = 0; s < amount; s++) {
                    float progress = e2.fin() - s * 2f / amount;
                    if (progress < 0 || progress > 1) return;

                    randLenVectors(e2.id + s, e.particles(e2.id + s, 1), radius * e.foutpow(), (x, y) -> {
                        Tmp.v1.trns(Mathf.angle(x, y), 1 - progress);
                        color(color);
                        stroke(e2.fout(Interp.pow2Out) * 1.5f);
                        lineAngle(e2.x + Tmp.v1.x + x, e2.y + Tmp.v1.y + y, Mathf.angle(x, y), 5 * e2.fout(Interp.pow2Out) * Mathf.randomSeed(e2.id, 1.5f));

                    });
                }
            });

        });
    }

    public static Effect hexagonSpread(Color color, float sizeMin, float sizeMax) {
        return new WHEffect(30f, sizeMax * 2f, e -> {
            color(color);
            if (e.id % 2 == 0) {
                stroke(1.5f * e.fout(Interp.pow3Out));
                poly(e.x, e.y, 6, Mathf.randomSeed(e.id, sizeMin, sizeMax) * e.fin(Interp.pow2Out) + 3, 60);
            } else {
                Fill.square(e.x, e.y, Mathf.randomSeed(e.id, sizeMin * 0.5f, sizeMin * 0.8f) * e.fout(Interp.pow2Out), 45);
            }
        });
    }

    public static Effect hexagonSmoke(float lifetime, Color color, float stroke, float size, float range) {
        {
            return new WHEffect(lifetime, e -> {
                rand.setSeed(e.id);
                int intensity = WHSettings.detailCount(5, 1);
                randLenVectors(e.id, e.particles(e.id, intensity), range + e.fin() * 18f, (x, y) -> {
                    color(color);
                    Fill.circle(e.x + x, e.y + y, size / 2 * 0.75f * e.fout(Interp.pow2Out) * Mathf.curve(e.fin(), 0, 0.1f));
                    poly(e.x + x, e.y + y, 6, size * e.fout(Interp.pow2Out) * Mathf.curve(e.fin(), 0, 0.1f), 60);
                    Drawf.light(e.x + x, e.y + y, size, color, 0.5f);
                    color();
                });
            });
        }
    }

    public static Effect hexagonWave(float lifetime, Color color, float stroke, Interp fin, float size) {

        return new WHEffect(lifetime, e -> {
            z(Layer.effect);
            rand.setSeed(e.id);
            color(color);
            stroke(stroke * e.fout(Interp.pow2Out));
            poly(e.x, e.y, 6, size * e.fin(fin), 60);
            color();
        });
    }

    public static Effect linePolyOut(float lifetime, Color color, float size, float stroke, int sides, float angle) {
        return new WHEffect(lifetime, (e) -> {
            color(color);
            stroke(e.fout() * stroke);
            poly(e.x, e.y, sides, size * e.fin(Interp.pow3Out), angle);
        });
    }

    public static Effect lineCircleOut(float lifetime, Color color, float size, float stroke) {
        return new WHEffect(lifetime, (e) -> {
            color(color);
            stroke(e.fout() * stroke);
            circle(e.x, e.y, e.fin(Interp.pow2Out) * size);
            WHEffectBloom.ring(e.x, e.y, e.fin(Interp.pow2Out) * size, e.fout() * stroke, color, ringBloomIntensity * e.fout());
        });
    }

    public static Effect lineCircleOut(float lifetime, float size, float stroke) {
        return new WHEffect(lifetime, (e) -> {
            color(e.color);
            stroke(e.fout() * stroke);
            circle(e.x, e.y, e.fin(Interp.pow2Out) * size);
            WHEffectBloom.ring(e.x, e.y, e.fin(Interp.pow2Out) * size, e.fout() * stroke, e.color, ringBloomIntensity * e.fout());
        });
    }

    public static Effect lineCircleIn(float lifetime, Color color, float size, float stroke) {
        return new WHEffect(lifetime, (e) -> {
            color(color);
            stroke(e.fin() * stroke);
            circle(e.x, e.y, e.fout(Interp.pow2Out) * size);
        });
    }

    public static Effect circleOut(float lifetime, float radius, float thick) {
        return new WHEffect(lifetime, radius * 2.0F, (e) -> {
            color(e.color, Color.white, e.fout() * 0.7F);
            stroke(thick * e.fout());
            circle(e.x, e.y, radius * e.fin(Interp.pow3Out));
            WHEffectBloom.ring(e.x, e.y, radius * e.fin(Interp.pow3Out), thick * e.fout(), e.color, ringBloomIntensity * e.fout());
        });
    }

    public static Effect circleOut(float lifetime, Color color, float range) {
        return circleOut(lifetime, color, range, (int) Mathf.clamp(range / 12f, 24, 66f), 1f);
    }

    public static Effect circleOut(float lifetime, Color color, float range, int spikes, float spikeScale) {
        return new WHEffect(lifetime, range * 1.5F, (e) -> {
            rand.setSeed(e.id);
            color(Color.white, color, Mathf.lerp(0.6f, 1f, e.fin()));
            float circleRad = e.fin(Interp.circleOut) * range;
            stroke(Mathf.clamp(range / 24.0F, 4.0F, 20.0F) * e.fout());
            circle(e.x, e.y, circleRad);
            WHEffectBloom.depthRing(e.x, e.y, circleRad, Lines.getStroke(), color, ringBloomIntensity * e.fout(), e.id);
            Drawn.ringTriangles(e.x, e.y, circleRad, e.fout(), e.id,
                    circleRad * explosionRingTriangleLength, circleRad * explosionRingTriangleWidth,
                    e.particles(e.id, WHSettings.detailCount(explosionRingTriangleCount, 1)));

            int intensity = e.particles(e.id, WHSettings.detailCount(spikes, Math.min(7, spikes)));
            for (int i = 0; i < intensity; ++i) {
                Tmp.v1.set(1, 0).setToRandomDirection(rand).scl(circleRad);
                float width = rand.random(circleRad / 16f, circleRad / 12f) * e.fout() * spikeScale;
                float length = rand.random(circleRad / 4f, circleRad / 1.5f) * (1f + e.fin()) * 0.5f * spikeScale;
                WHFill.tri(e.x + Tmp.v1.x, e.y + Tmp.v1.y, width, length, Tmp.v1.angle() - 180f);
            }
        });
    }

    public static Effect circleOut(Color color, float range) {
        return new WHEffect(Mathf.clamp(range / 2.0F, 45.0F, 360.0F), range * 1.5F, (e) -> {
            Color tint = color == null ? e.color : color;
            rand.setSeed(e.id);
            color(Color.white, tint, e.fin() + 0.6F);
            float circleRad = e.fin(Interp.circleOut) * range;
            stroke(Mathf.clamp(range / 24.0F, 4.0F, 20.0F) * e.fout());
            circle(e.x, e.y, circleRad);
            WHEffectBloom.depthRing(e.x, e.y, circleRad, Lines.getStroke(), tint, ringBloomIntensity * e.fout(), e.id);
            Drawn.ringTriangles(e.x, e.y, circleRad, e.fout(), e.id,
                    circleRad * explosionRingTriangleLength, circleRad * explosionRingTriangleWidth,
                    e.particles(e.id, WHSettings.detailCount(explosionRingTriangleCount, 1)));

            int intensity = e.particles(
                    e.id, WHSettings.detailCount((int) Mathf.clamp(range / 12.0F, 9.0F, 60.0F), 7));
            for (int i = 0; i < intensity; ++i) {
                Tmp.v1.set(1, 0).setToRandomDirection(rand).scl(circleRad);
                WHFill.tri(e.x + Tmp.v1.x, e.y + Tmp.v1.y, rand.random(circleRad / 16.0F, circleRad / 12.0F) * e.fout(), rand.random(circleRad / 4.0F, circleRad / 1.5F) * (1.0F + e.fin()) / 2.0F, Tmp.v1.angle() - 180.0F);
            }

        });
    }

    public static Effect spreadOutSpark(float lifetime, float radius, int sparks, int sparkSpikes, float sparkLifetime, float sparkSize, float sparkLength, Interp spreadOutInterp) {
        return new WHEffect(lifetime, radius * 2f, e -> {
            rand.setSeed(e.id);
            float finT = e.lifetime * e.fin(spreadOutInterp);

            for (int s = 0; s < sparks; s++) {
                float sBegin = rand.random(e.lifetime - sparkLifetime);
                float fin = (finT - sBegin) / sparkLifetime;

                if (fin < 0 || fin > 1) continue;


                float fout = 1 - fin, fslope = (0.5f - Math.abs(fin - 0.5f)) * 2f;

                rand2.setSeed(e.id + s);
                v.setToRandomDirection(rand2).scl(radius * sBegin / (e.lifetime - sparkLifetime));

                Tmp.c1.set(e.color).lerp(Color.white, fout * 0.7f);
                color(Tmp.c1);
                stroke(1.2f * Mathf.curve(fout, 0, 0.22f));
                int intensity = WHSettings.detailCount(sparkSpikes, 0);
                if (intensity <= 0) return;
                randLenVectors(e.id + s + 1, e.particles(e.id + s + 1, intensity), sparkSize * fin, (x, y) -> {
                    lineAngle(e.x + x + v.x, e.y + y + v.y, Mathf.angle(x, y), fslope * sparkLength + 2);
                    Drawf.light(e.x + x + v.x, e.y + y + v.y, fin * sparkLength * fslope * 1.3f, Tmp.c1, 0.7f);
                });
            }
        });
    }

    public static Effect railShoot(float lifetime, Color color, float length, float width, float spacing) {
        return new WHEffect(lifetime, length * 2f, e -> {
            TextureRegion arrowRegion = WHContent.arrowRegion;

            color(color);

            float railF = Mathf.curve(e.fin(Interp.pow2Out), 0f, 0.25f) * Mathf.curve(e.fout(Interp.pow4Out), 0f, 0.3f) * e.fin();

            for (int i = 0; i <= length / spacing; i++) {
                Tmp.v1.trns(e.rotation, i * spacing);
                float f = Interp.pow3Out.apply(Mathf.clamp((e.fin() * length - i * spacing) / spacing)) * (0.6f + railF * 0.4f);
                Draw.rect(arrowRegion, e.x + Tmp.v1.x, e.y + Tmp.v1.y, arrowRegion.width * scl * f, arrowRegion.height * scl * f, e.rotation - 90);
            }

            Tmp.v1.trns(e.rotation, 0f, (2 - railF) * tilesize * 1.4f);

            stroke(railF * 2f);
            for (int i : Mathf.signs) {
                lineAngle(e.x + Tmp.v1.x * i, e.y + Tmp.v1.y * i, e.rotation, length * (0.75f + railF / 4f) * Mathf.curve(e.fout(Interp.pow5Out), 0f, 0.1f));
            }
        }).followParent(true);
    }

    public static Effect shootLine(float range, float angleRange) {
        return new WHEffect(37f, e -> {
            rand.setSeed(e.id);

            int num = Mathf.clamp((int) range / 6, 6, 20);
            float thick = Mathf.clamp(0.75f, 1, range / 22f * rand.random(0.5f, 1f));
            color(e.color, Color.white, e.fout() * 0.7f);

            WHUtils.randLenVectors(e.id, e.particles(e.id, num), 4 + (range * 1.2f) * e.fin(), range * 0.15f * e.fin(), e.rotation, angleRange, (x, y) -> {
                stroke(thick * e.fout(0.32f));
                float ang = Mathf.angle(x, y), len = (e.fslope() + e.fin()) * 0.5f * (range * rand.random(0.1f, 0.3f) + rand.random(2f)) + rand.random(2f);
                lineAngle(e.x + x, e.y + y, ang, len);
                WHEffectBloom.line(e.x + x, e.y + y, e.x + x + Angles.trnsx(ang, len),
                        e.y + y + Angles.trnsy(ang, len), Lines.getStroke(), e.color, sparkBloomIntensity * e.fout());
                Drawf.light(e.x + x, e.y + y, e.fslope() * (range * 0.5f + 14f) + 3, e.color, 0.7f);
            });
        }).budget(WHEffectBudget.Kind.SPARK);
    }


    public static Effect convergeSpinLines(float lifetime, Color color, int lineCount, float startLength, float endLength, float baseStroke, float ang, float angleShiftStrength) {
        return new WHEffect(lifetime, (startLength + endLength) * 2f + 64f, e -> {
            float fout = e.fout(Interp.smooth);
            int lines = Math.max(1, lineCount);
            float beamLen = Mathf.lerp(startLength, endLength, Mathf.curve(e.fin(), 0, 0.65f));
            float sideOffsetBase = 2;

            Draw.blend(Blending.additive);
            for (int i = 0; i < lines; i++) {
                float data = i * (360f / lines);
                float sin = Mathf.sinDeg(data + e.time * (angleShiftStrength * (1.6f - fout)));
                float side = sin * (startLength * 0.4f * fout + sideOffsetBase);

                float startX = e.x + Angles.trnsx(e.rotation, 0f, side);
                float startY = e.y + Angles.trnsy(e.rotation, 0f, side);
                float orbitAngle = e.rotation + (sin * ang) * fout;

                float tipX = startX + Angles.trnsx(orbitAngle, beamLen);
                float tipY = startY + Angles.trnsy(orbitAngle, beamLen);

                float startHalf = baseStroke * (0.2f * fout + 0.3f);
                float endHalf = baseStroke * (0.5f * fout + 0.5f);
                float sx = Angles.trnsx(orbitAngle + 90f, startHalf);
                float sy = Angles.trnsy(orbitAngle + 90f, startHalf);
                float tx = Angles.trnsx(orbitAngle + 90f, endHalf);
                float ty = Angles.trnsy(orbitAngle + 90f, endHalf);
                float cStart = Tmp.c1.set(color).toFloatBits();
                float cEnd = Tmp.c2.set(color).a(0f).toFloatBits();

                Draw.z(Layer.effect);

                Fill.quad(startX + sx, startY + sy, cStart, tipX + tx, tipY + ty, cEnd, tipX - tx, tipY - ty, cEnd, startX - sx, startY - sy, cStart);

                Drawf.light(startX, startY, tipX, tipY, baseStroke * 0.9f * fout, color, 0.35f);
            }
            Draw.blend();
        });
    }


    public static Effect genericCharge(float lifetime, Color color, float size, float range) {
        return new WHEffect(lifetime, e -> {
            color(color);
            stroke(size / 7f * e.fin());
            randLenVectors(e.id, e.particles(e.id, 15), 3f + 60f * e.fout(), e.rotation, range, (x, y) -> {
                lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), e.fslope() * size * 0.48f + size / 4f);
                Drawf.light(e.x + x, e.y + y, e.fout(0.25f) * size, color, 0.7f);
            });
            color(color);
            Fill.circle(e.x, e.y, size * Interp.pow3Out.apply(e.fin()));

        });
    }

    public static Effect genericChargeCircle(float lifetime, Color color, float size, float range) {
        return new WHEffect(lifetime, e -> {
            z(Layer.effect);
            color(color);
            stroke(size / 7f * e.fin());
            rand.setSeed(e.id);
            randLenVectors(e.id, e.particles(e.id, rand.random(2, 5) + rand.random(0, 5) + 3), 3f + range * e.fout() * rand.random(0.6f, 1), (x, y) -> {
                Fill.circle(e.x + x, e.y + y, e.fin() * size * 0.35f);
                color(color, Color.white, 0.7f);
                Fill.circle(e.x + x, e.y + y, e.fin() * size * 0.23f);
            });
            z(EFFECT_MASK);
            color(color);
            Fill.circle(e.x, e.y, size * Interp.pow3Out.apply(e.fin()));
            color(color, Color.white, 0.7f);
            Fill.circle(e.x, e.y, size * 0.7f * Interp.pow3Out.apply(e.fin()));
        });
    }

    public static final Effect arcShieldBreak = new WHEffect(40, e -> {
        stroke(3 * e.fout(), e.color);
        if (e.data instanceof Unit u) {
            PcShieldArcAbility ab = (PcShieldArcAbility) Structs.find(u.abilities, a -> a instanceof PcShieldArcAbility);
            if (ab != null) {
                Vec2 pos = Tmp.v1.set(ab.x, ab.y).rotate(u.rotation - 90f).add(u);
                arc(pos.x, pos.y, ab.radius + ab.width / 2, ab.angle / 360f, u.rotation + ab.angleOffset - ab.angle / 2f);
                arc(pos.x, pos.y, ab.radius - ab.width / 2, ab.angle / 360f, u.rotation + ab.angleOffset - ab.angle / 2f);
                for (int i : Mathf.signs) {
                    float px = pos.x + Angles.trnsx(u.rotation + ab.angleOffset - ab.angle / 2f * i, ab.radius + ab.width / 2), py = pos.y + Angles.trnsy(u.rotation + ab.angleOffset - ab.angle / 2f * i, ab.radius + ab.width / 2), px1 = pos.x + Angles.trnsx(u.rotation + ab.angleOffset - ab.angle / 2f * i, ab.radius - ab.width / 2), py1 = pos.y + Angles.trnsy(u.rotation + ab.angleOffset - ab.angle / 2f * i, ab.radius - ab.width / 2);
                    line(px, py, px1, py1);
                }
            }
        }
    });

    public static Effect triSpread(float lifetime, Color color, int amount, float width, float range) {
        return new WHEffect(lifetime, e -> {
            color(color);
            rand.setSeed(e.id);
            float fin = Mathf.curve(e.fin(), 0, rand.random(0.1f, 0.2f));
            randLenVectors(e.id, e.particles(e.id, amount), range * rand.random(0.5f) * fin + range * rand.random(0.5f, 1f) * e.fin(Interp.pow3Out), (x, y) -> {
                for (int s : Mathf.signs) {
                    Drawf.tri(e.x + x, e.y + y, e.fout() * width * fin, e.fout(0.9f) * width * 4 * fin, Mathf.angle(x, y) + s * 90f);
                }
            });
        });
    }


    public static Effect trailCharge(float lifetime, Color color, float length, float width, float range, int amount) {
        return new TrailEffect(lifetime, 1000, color, color, amount, (int) length, width).trailUpdater((e, trail, x, y, w, len, index) -> {
            rand.setSeed(e.id + index);
            float fee = e.time < e.lifetime / 2 ? e.fin() * 2 : e.fout() * 2;
            z(Layer.bullet + 0.01f);
            float random = rand.random(0f, 0.5f);
            float offset = ((float) index / amount) * 360f;
            float speed = rand.random(0.8f, 1.5f);
            float angle = e.time * 4f * speed + offset + rand.random(360f);
            float radius = range * e.fout(Interp.pow2In) + random * range;
            trail.length = (int) (fee * len);
            eachHeightVector(e.id + index * 31L, 1, radius, angle, 0f, rand.random(10f, 30f) * e.fout(), 1f, (vx, vy, height) -> {
                trail.update(x + vx, y + vy, height, w * fee);
            });
        });
    }

    public static Effect trailCharge2(float lifetime, Color color, float length, float width, float range, int amount) {
        return new TrailEffect(lifetime, 500 + range, color, color, amount, (int) length, width).trailUpdater((e, trail, x, y, w, len, index) -> {
            rand.setSeed(e.id + index);
            float rand1 = rand.random(0.5f, 1f);
            float cur = Mathf.curve(e.fin(), 0, 0.15f);
            Draw.z(Layer.effect);
            eachHeightVector(e.id + index * 47L, 1, range * rand1 * e.fout(), e.rotation, 360f, 15f * e.fin(), 1f, (x1, y1, height) -> {
                trail.length = (int) (cur * len);
                trail.update(x1 + x, y1 + y, height, w * e.fout());
            });
        });
    }

    public static Effect sineTrail(float lifetime, Color color, float length, float moveLen, float width, float scl, float mag) {
        return new TrailEffect(lifetime, 1000f, color, color, 1, (int) length, width).trailUpdater((e, trail, x, y, w, len, index) -> {
            rand.setSeed(e.id + index * 1145L);
            float fee = e.time < e.lifetime / 2f ? e.fin() * 2f : e.fout() * 2f;
            float phase = rand.random(Mathf.PI2);
            float amplitudeScale = rand.random(0.75f, 1.25f);
            float wave = Mathf.sin(e.time, amplitudeScale * scl + phase, mag * rand.random(0.2f, 1) * Mathf.sign(rand.random(0, 1) > 0.5f));

            Tmp.v3.trns(e.rotation, rand.random(0.5f, 1.5f) * moveLen * e.fin());
            Tmp.v4.trns(e.rotation + 90f, wave);
            trail.length = Math.max(1, (int) (fee * len * rand.random(0.5f, 1f)));
            trail.update(x + Tmp.v3.x + Tmp.v4.x, y + Tmp.v3.y + Tmp.v4.y, e.fout(), w * fee);
        }).trailDrawer((e, trail) -> {
            trail.draw(color, trail.width());
            trail.drawCap(color, trail.width());
        }).budget(WHEffectBudget.Kind.TRAIL);
    }

    public static Effect fillCircle(float lifetime, Color color, float size, Interp inp) {
        return new WHEffect(lifetime, e -> {
            z(Layer.effect);
            color(color);
            Fill.circle(e.x, e.y, size * e.fout(inp));
            color(Color.white);
            Fill.circle(e.x, e.y, size * 0.5f * e.fout(inp));
        });
    }

    //好几把怪
    public static Effect circleLightning(float lifetime, Color color, float lightingLifetime, int points, float size) {
        Effect[] effects = new Effect[Mathf.ceil(lifetime / lightingLifetime)];
        for (int a = 0; a < effects.length; a++) {
            float sizeOffset = Mathf.curve((float) a / effects.length, 0, 1f);
            float timeOffset = a * lightingLifetime;
            effects[a] = new WHEffect(lightingLifetime, 300f, e -> {
                float angleStep = 360f / points;
                stroke(2.5f * e.fout());
                color(color, Color.white, 0.3f * e.fout());
                beginLine();
                rand.setSeed(e.id + 99999);

                float firstX = 0, firstY = 0;
                for (int i = 0; i <= points; i++) {
                    float angle = i * angleStep;
                    float nx = e.x + Angles.trnsx(angle, size * sizeOffset);
                    float ny = e.y + Angles.trnsy(angle, size * sizeOffset);

                    if (i == 0) {
                        firstX = nx;
                        firstY = ny;
                    }

                    if (i > 0) {
                        Tmp.v1.setToRandomDirection(rand).scl(size * 0.2f);
                        linePoint(nx + Tmp.v1.x, ny + Tmp.v1.y);
                    } else {
                        linePoint(nx, ny);
                    }
                }
                linePoint(firstX, firstY);
                endLine();
            }).startDelay(timeOffset);
        }
        return new MultiEffect(effects).followParent(false).rotWithParent(false);
    }


    public static Effect warningRange(TextureRegion region, float lifetime, float range) {
        return new WHEffect(lifetime, 2000f, e -> {
            if (region == null) return;
            rand.setSeed(e.id);
            color(e.color);
            float fin = Mathf.curve(e.fin(Interp.pow2Out), 0, 0.3f);
            float fout = e.fout(Interp.pow10Out);
            stroke(4 * fin * Mathf.curve(fout, 0.9f, 1));
            for (int i = 1; i < 5; i++) {
                float a = rand.random(0, 90), b = rand.random(20, 40);
                arc(e.x, e.y, range + Interp.pow5In.apply(i / 4f) * 0.2f * range + i * 0.15f * range * fout, (b + i * 10) / 360f, a + Time.time % 360 * i);
                arc(e.x, e.y, range + Interp.pow5In.apply(i / 4f) * 0.2f * range + i * 0.15f * range * fout, (b + i * 10) / 360f, a - Time.time % 360 * i + 180);
            }
            alpha(1 * fin * fout);
            stroke(6 * fin * Mathf.curve(fout, 0.5f, 1));
            TextureRegion arrowRegion = WHContent.arrowRegion;
            for (int i = 0; i < 4; i++) {
                float ran = 360 * e.fout(Interp.pow3In);
                float angle = i * 90;
                Tmp.v1.trns(angle + ran, range + range * e.fout(Interp.pow2Out)).add(e.x, e.y);
                Draw.rect(arrowRegion, Tmp.v1.x, Tmp.v1.y, fin * range, fin * range, angle + ran + 90);
            }
            for (int i = 1; i < 4; i++) {
                float progress = Mathf.curve(e.fin(), (i - 1) / 3f, i / 3f);
                float angle = 120f * i;
                Drawn.arcProcess(e.x, e.y, range * 0.7f, 0.2f, angle, 150, progress);
            }
            Drawn.circlePercentFlip(e.x, e.y, range + Mathf.sin(Time.time, 0.3f), Time.time, 20f);
            Draw.rect(region, e.x, e.y, 0.9f * range, 0.9f * range, 0);
        });
    }

    public static Effect diffuse(float lifetime, Color color, int size) {
        return new WHEffect(lifetime, e -> {
            float f = e.fout();
            if (f < 1e-4f) return;
            float r = Math.max(0f, Mathf.clamp(2f - f * 2f) * size * tilesize / 2f - f - 0.2f), w = Mathf.clamp(0.5f - f) * size * tilesize;
            stroke(3f * f, color);
            beginLine();
            for (int i = 0; i < 4; i++) {
                linePoint(e.x + Geometry.d4(i).x * r + Geometry.d4(i).y * w, e.y + Geometry.d4(i).y * r - Geometry.d4(i).x * w);
                if (f < 0.5f)
                    linePoint(e.x + Geometry.d4(i).x * r - Geometry.d4(i).y * w, e.y + Geometry.d4(i).y * r + Geometry.d4(i).x * w);
            }
            endLine(true);
        });
    }

    static {
        smokeTrail = new WHEffect(70, 300, e -> {
            color(e.color, 0.8f * e.fout());
            rand.setSeed(e.id);
            randLenVectors(e.id, e.particles(e.id, 2), 2 + 10 * rand.random(1, 2) * e.fin(), (x, y) -> {
                Fill.circle(e.x + x, e.y + y, 5 * Mathf.curve(e.fin(), 0, 0.1f) * rand.random(0.5f, 1f) * e.fout());
            });
        }).budget(WHEffectBudget.Kind.SMOKE);

        hugeSmokeGray = new WHEffect(40f, e -> {
            Draw.color(Color.gray, Color.darkGray, e.fin());
            randLenVectors(e.id, e.particles(e.id, 6), 2.0F + 19.0F * e.finpow(), (x, y) -> Fill.circle(e.x + x / 2.0F, e.y + y / 2.0F, e.fout() * 2f));
            e.scaled(25f, i -> randLenVectors(e.id, e.particles(e.id, 6), 2.0F + 19.0F * i.finpow(), (x, y) -> Fill.circle(e.x + x, e.y + y, i.fout() * 4.0F)));
        }).budget(WHEffectBudget.Kind.SMOKE);

        hugeSmoke = new WHEffect(40f, e -> {
            Draw.color(e.color);
            randLenVectors(e.id, e.particles(e.id, 6), 2.0F + 19.0F * e.finpow(), (x, y) -> Fill.circle(e.x + x / 2.0F, e.y + y / 2.0F, e.fout() * 2f));
            e.scaled(25f, i -> randLenVectors(e.id, e.particles(e.id, 6), 2.0F + 19.0F * i.finpow(), (x, y) -> Fill.circle(e.x + x, e.y + y, i.fout() * 4.0F)));
        }).budget(WHEffectBudget.Kind.SMOKE);

        hitSparkLarge = new WHEffect(40.0F, (e) -> {
            color(e.color, Color.white, e.fout() * 0.3F);
            stroke(e.fout() * 1.6F);
            rand.setSeed(e.id);
            randLenVectors(e.id, e.particles(e.id, 18), e.finpow() * 27.0F, (x, y) -> {
                float ang = Mathf.angle(x, y);
                float length = e.fout() * (float) rand.random(4, 8) + 2.0F;
                lineAngle(e.x + x, e.y + y, ang, length);
                WHEffectBloom.line(e.x + x, e.y + y, e.x + x + Angles.trnsx(ang, length),
                        e.y + y + Angles.trnsy(ang, length), e.fout() * 1.6f, e.color, e.fout() * 0.55f);
            });
        }).budget(WHEffectBudget.Kind.SPARK);

        hitSparkHuge = new WHEffect(70.0F, (e) -> {
            color(e.color, Color.white, e.fout() * 0.3F);
            stroke(e.fout() * 1.6F);
            rand.setSeed(e.id);
            randLenVectors(e.id, e.particles(e.id, 26), e.finpow() * 65.0F, (x, y) -> {
                float ang = Mathf.angle(x, y);
                float length = e.fout() * (float) rand.random(6, 9) + 3.0F;
                lineAngle(e.x + x, e.y + y, ang, length);
                WHEffectBloom.line(e.x + x, e.y + y, e.x + x + Angles.trnsx(ang, length),
                        e.y + y + Angles.trnsy(ang, length), e.fout() * 1.6f, e.color, e.fout() * 0.55f);
            });
        }).budget(WHEffectBudget.Kind.SPARK);

        lightningSpark = new WHEffect(Fx.chainLightning.lifetime, (e) -> {
            color(Color.white, e.color, e.fin() + 0.25F);
            stroke(0.65F + e.fout());
            randLenVectors(e.id, e.particles(e.id, 3), e.fin() * e.rotation + 6.0F, (x, y) -> {
                float angle = Mathf.angle(x, y), length = e.fout() * 4.0F + 2.0F;
                lineAngle(e.x + x, e.y + y, angle, length);
                WHEffectBloom.line(e.x + x, e.y + y, e.x + x + Angles.trnsx(angle, length),
                        e.y + y + Angles.trnsy(angle, length), 0.65f + e.fout(), e.color, e.fout() * 0.5f);
            });
            Fill.circle(e.x, e.y, 2.5F * e.fout());
        });

        air7Explode = (new WHEffect(360, 1300f, (e) -> {
            float rad = 130;
            rand.setSeed(e.id);
            color(Color.white, e.color, e.fin() + 0.6f);
            float circleRad1 = e.fin(Interp.circleOut) * rad * 3;
            float circleRad2 = e.fin(Interp.circleOut) * rad * 1.5f;
            Lines.stroke(12f * e.fout());
            WHLines.circle(e.x, e.y, circleRad1);

            for (int i = 0; i < 24; ++i) {
                Tmp.v1.set(1, 0).setToRandomDirection(rand).scl(circleRad1);
                WHFill.tri(e.x + Tmp.v1.x, e.y + Tmp.v1.y, rand.random(circleRad1 / 16.0F, circleRad1 / 12.0F) * e.fout(), rand.random(circleRad1 / 6, circleRad1 / 3) * (1.0F + e.fin()) / 2.0F, Tmp.v1.angle() - 180.0F);
            }

            blend(Blending.additive);
            z(Layer.effect);
            Fill.light(e.x, e.y, circleVertices(circleRad2), circleRad2, Color.clear, Tmp.c1.set(getColor()).a(e.fout(Interp.pow10Out)));
            blend();
            z(EFFECT_MASK);
            e.scaled(180, (a) -> {
                color(Color.white, a.color, a.fin() + 0.4F);
                Fill.circle(a.x, a.y, rad * a.fout());
                stroke(18.0F * a.fout());
                circle(a.x, a.y, a.fin(Interp.circleOut) * rad * 1.1f);
                randLenVectors(a.id, e.particles(a.id, (int) (rad / 4f)), rad / 6f, rad * (1 + a.fout(Interp.circleOut)) / 1.5f, (x, y) -> {
                    float angle = Mathf.angle(x, y);
                    float width = a.foutpowdown() * rand.random(rad / 6.0F, rad / 3.0F);
                    float length = rand.random(rad / 2f, rad * 1.5f) * a.fout(Interp.circleOut);
                    color(a.color);
                    WHFill.tri(a.x + x, a.y + y, width, rad / 3 * a.fout(Interp.circleOut), angle - 180);
                    WHFill.tri(a.x + x, a.y + y, width, length, angle);
                    color(Color.black);
                    width *= a.fout();
                    WHFill.tri(a.x + x, a.y + y, width / 2, rad / 3 * a.fout(Interp.circleOut) * 0.9f * a.fout(), angle - 180.0F);
                    WHFill.tri(a.x + x, a.y + y, width / 2, length / 1.5F * a.fout(), angle);
                });
                color(Pal.coalBlack);
                Fill.circle(a.x, a.y, rad * a.fout() * 0.75f);
            });
            Drawf.light(e.x, e.y, rad * e.fout(Interp.circleOut) * 4.0F, e.color, 0.7F);

            e.scaled(180, c -> {
                Draw.color(c.color);
                rand.setSeed(c.id);
                float s = rand.random(1f) > 0.5f ? 1 : -1;
                float rand1 = rand.random(1f);
                float rand2 = rand.random(180, 360);
                float cur = Mathf.curve(c.fin(), 0, 0.2f) * Mathf.curve(c.fout(), 0, 0.05f);
                Draw.z(Layer.effect);
                randLenVectors(c.id, e.particles(c.id, 60), rand1 * cur * circleRad1, rand2 * c.fin() * s, circleRad1, rand1 * rad * 3.5f / 32f, (x, y) -> {
                    Fill.circle(c.x + x, c.y + y, c.fout(Interp.pow3Out) * 6 * cur);
                });
            });

        })).layer(Layer.effect + 0.001f);


        lightningBolt = new Effect(Fx.lightning.lifetime * 1.5f, Fx.lightning.clip, e -> {
            if (e.data instanceof FloatSeq lines) WHLines.drawLightning(lines, 3f, e);
        });

        posLightning = (new WHEffect(PositionLightning.lifetime, 1500, e -> {
            if (e.data instanceof Vec2Seq lines) WHLines.drawLightning(lines.coordinates(), e.rotation, e);
        })).layer(Layer.effect - 0.001f);

        attackWarningPos = new WHEffect(120f, 2000f, e -> {
            if (!(e.data instanceof Position)) return;

            e.lifetime = e.rotation;
            Position pos = e.data();

            color(e.color);
            TextureRegion arrowRegion = WHContent.arrowRegion;
            float scl = e.fout(0.1f);
            stroke(2 * scl);
            line(pos.getX(), pos.getY(), e.x, e.y);
            Fill.circle(pos.getX(), pos.getY(), getStroke());
            Fill.circle(e.x, e.y, getStroke());
            Tmp.v1.set(e.x, e.y).sub(pos).scl(e.fin(Interp.pow2In)).add(pos);
            Draw.rect(arrowRegion, Tmp.v1.x, Tmp.v1.y, arrowRegion.width * scl * Draw.scl, arrowRegion.height * scl * Draw.scl, pos.angleTo(e.x, e.y) - 90f);
        });

        attackWarningRange = new WHEffect(240f, 2000f, e -> {
            color(e.color);
            stroke(2 * e.fout());
            circle(e.x, e.y, e.rotation);

            for (float i = 0.75f; i < 1.5f; i += 0.25f) {
                spikes(e.x, e.y, e.rotation / i, e.rotation / 10f, 4, e.time);
                spikes(e.x, e.y, e.rotation / i / 1.5f, e.rotation / 12f, 4, -e.time * 1.25f);
            }

            TextureRegion arrowRegion = WHContent.arrowRegion;
            float scl = e.fout(0.1f);

            for (int l = 0; l < 4; l++) {
                float angle = 90 * l;
                float regSize = e.rotation / 150f;
                for (int i = 0; i < 4; i++) {
                    Tmp.v1.trns(angle, (i - 4) * tilesize * e.rotation / tilesize / 4);
                    float f = (100 - (Time.time - 25 * i) % 100) / 100;

                    Draw.rect(arrowRegion, e.x + Tmp.v1.x, e.y + Tmp.v1.y, arrowRegion.width * regSize * f * scl, arrowRegion.height * regSize * f * scl, angle - 90);
                }
            }

        });
        spawnWave = new WHEffect(60f, e -> {
            stroke(3 * e.fout(), e.color);
            circle(e.x, e.y, e.rotation * e.finpow());
        });
        spawnGround = new WHEffect(60f, e -> {
            color(e.color, Pal.gray, e.fin());
            randLenVectors(e.id, e.particles(e.id, (int) (e.rotation * 1.35f)), e.rotation * tilesize / 1.125f * e.fin(), (x, y) -> Fill.square(e.x + x, e.y + y, e.rotation * e.fout(), 45));
        });

        shuttle = new WHEffect(70f, 800f, e -> {
            if (!(e.data instanceof Float)) return;
            float len = e.data();

            color(e.color, Color.white, e.fout() * 0.3f);
            stroke(e.fout() * 2.2F);

            randLenVectors(e.id, e.particles(e.id, (int) Mathf.clamp(len / 12, 10, 40)), e.finpow() * len, e.rotation, 360f, (x, y) -> {
                float ang = Mathf.angle(x, y);
                lineAngle(e.x + x, e.y + y, ang, e.fout() * len * 0.15f + len * 0.025f);
            });

            float fout = e.fout(Interp.exp10Out);
            for (int i : Mathf.signs) {
                WHFill.tri(e.x, e.y, len / 17f * fout * (Mathf.absin(0.8f, 0.07f) + 1), len * 3f * Interp.swingOut.apply(Mathf.curve(e.fin(), 0, 0.7f)) * (Mathf.absin(0.8f, 0.12f) + 1) * e.fout(0.2f), e.rotation + 90 + i * 90);
            }
        });

        shuttleDark = new WHEffect(70f, 800f, e -> {
            if (!(e.data instanceof Float)) return;
            float len = e.data();

            color(e.color, Color.white, e.fout() * 0.3f);
            stroke(e.fout() * 2.2F);

            randLenVectors(e.id, e.particles(e.id, (int) Mathf.clamp(len / 12, 10, 40)), e.finpow() * len, e.rotation, 360f, (x, y) -> {
                float ang = Mathf.angle(x, y);
                lineAngle(e.x + x, e.y + y, ang, e.fout() * len * 0.15f + len * 0.025f);
            });

            float fout = e.fout(Interp.exp10Out);
            for (int i : Mathf.signs) {
                WHFill.tri(e.x, e.y, len / 17f * fout * (Mathf.absin(0.8f, 0.07f) + 1), len * 3f * Interp.swingOut.apply(Mathf.curve(e.fin(), 0, 0.7f)) * (Mathf.absin(0.8f, 0.12f) + 1) * e.fout(0.2f), e.rotation + 90 + i * 90);
            }

            float len1 = len * 0.66f;
            z(EFFECT_MASK);
            color(Color.black);
            for (int i : Mathf.signs) {
                WHFill.tri(e.x, e.y, len1 / 17f * fout * (Mathf.absin(0.8f, 0.07f) + 1), len1 * 3f * Interp.swingOut.apply(Mathf.curve(e.fin(), 0, 0.7f)) * (Mathf.absin(0.8f, 0.12f) + 1) * e.fout(0.2f), e.rotation + 90 + i * 90);
            }

            z(EFFECT_BOTTOM);
            for (int i : Mathf.signs) {
                WHFill.tri(e.x, e.y, len1 / 17f * fout * (Mathf.absin(0.8f, 0.07f) + 1), len1 * 3f * Interp.swingOut.apply(Mathf.curve(e.fin(), 0, 0.7f)) * (Mathf.absin(0.8f, 0.12f) + 1) * e.fout(0.2f), e.rotation + 90 + i * 90);
            }
        }).layer(Layer.effect - 1f);

        shuttleLerp = shuttleLerp(180f, 0f);
        lightningHitSmall = new WHEffect(Fx.chainLightning.lifetime, (e) -> {
            color(Color.white, e.color, e.fin() + 0.25F);
            e.scaled(7.0F, (s) -> {
                stroke(0.5F + s.fout());
                circle(e.x, e.y, s.fin() * (e.rotation + 12.0F));
            });
            stroke(0.75F + e.fout());
            randLenVectors(e.id, e.particles(e.id, 6), e.fin() * e.rotation + 7.0F, (x, y) -> {
                lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), e.fout() * 4.0F + 2.0F);
            });
            Fill.circle(e.x, e.y, 2.5F * e.fout());
        });
        lightningHitLarge = new WHEffect(50, 180, (e) -> {
            color(e.color);
            Drawf.light(e.x, e.y, e.fout() * 90.0F, e.color, 0.7F);
            e.scaled(25.0F, (t) -> {
                stroke(3.0F * t.fout());
                circle(e.x, e.y, 3.0F + t.fin(Interp.pow3Out) * 60);
            });
            Fill.circle(e.x, e.y, e.fout() * 8.0F);
            randLenVectors((e.id + 1), e.particles((e.id + 1), 4), 1.0F + 60.0F * e.finpow(), (x, y) -> {
                Fill.circle(e.x + x, e.y + y, e.fout() * 5.0F);
            });
            color(Color.gray);
            randLenVectors(e.id, e.particles(e.id, 8), 2.0F + 30.0F * e.finpow(), (x, y) -> {
                Fill.circle(e.x + x, e.y + y, e.fout() * 4.0F + 0.5F);
            });
        });
        lightningFade = (new WHEffect(PositionLightning.lifetime, 1200.0f, e -> {
            if (!(e.data instanceof Vec2Seq)) return;
            Vec2Seq points = e.data();

            int size = points.size();
            e.lifetime = size < 2 ? 0 : 1000;
            int strokeOffset = (int) e.rotation;
            if (strokeOffset > 0 && size > strokeOffset + 1) {
                points.removeRange(0, size - strokeOffset - 1);
            }
            if (!state.isPaused() && points.any()) points.removeFirst();

            size = points.size();
            if (size < 2) return;

            // 最后一对数是线宽和淡出偏移，不是路径上的点。
            Vec2 data = points.setVec2(size - 1, Tmp.v1);
            float stroke = data.x, fadeOffset = data.y;
            color(e.color);
            Vec2 from = points.setVec2(0, Tmp.v1);
            for (int i = 1; i < size - 1; i++) {
                stroke(Mathf.clamp((i + fadeOffset / 2f) / size * (strokeOffset - (size - i)) / strokeOffset) * stroke);
                Vec2 to = points.setVec2(i, Tmp.v2);
                line(from.x, from.y, to.x, to.y, false);
                Fill.circle(from.x, from.y, getStroke() / 2);
                from.set(to);
            }
            Fill.circle(from.x, from.y, getStroke() / 2);
        })).layer(Layer.effect - 0.001f);

        PlasmaFireSmoke = (new WHEffect(25, (e) -> {
            color(Color.gray);
            randLenVectors(e.id, e.particles(e.id, 2), 2.0F + e.fin() * 7.0F, (x, y) -> {
                WHFill.poly(e.x + x, e.y + y, 6, 0.2F + e.fout() * 4f, 45);
            });
        }));


        PlasmaFireBurn = (new WHEffect(25, (e) -> {
            color(WHPal.SkyBlue, Color.gray, e.fin() * 0.75F);
            randLenVectors(e.id, e.particles(e.id, 2), 2.0F + e.fin() * 7.0F, (x, y) -> {
                WHFill.poly(e.x + x, e.y + y, 6, 0.2F + e.fout() * 4f, 45);
            });
        }));


        shareDamage = new WHEffect(45f, e -> {
            if (!(e.data instanceof Float f)) return;
            Draw.color(e.color);
            Draw.alpha(f * e.fout());
            Fill.square(e.x, e.y, e.rotation);
        });

        chainLightningFade = new WHEffect(240f, 500f, e -> {
            if (!WHSettings.effectEnabled()) return;
            if (!(e.data instanceof Position)) return;
            Position p = e.data();
            float tx = p.getX(), ty = p.getY(), dst = Mathf.dst(e.x, e.y, tx, ty);
            Tmp.v1.set(p).sub(e.x, e.y).nor();

            e.lifetime = dst * 0.3f;
            float normx = Tmp.v1.x, normy = Tmp.v1.y;
            float range = e.rotation;
            int links = Mathf.ceil(dst / range);
            float spacing = dst / links;

            stroke(2.5f * Mathf.curve(e.fout(), 0, 0.7f));
            color(e.color, Color.white, e.fout() * 0.6f);

            beginLine();

            Fill.circle(e.x, e.y, getStroke() / 2);
            linePoint(e.x, e.y);

            rand.setSeed(e.id);

            float fin = Mathf.curve(e.fin(), 0, lightningAlign);
            int i;
            float nx = e.x, ny = e.y;
            for (i = 0; i < (int) (links * fin); i++) {
                if (i == links - 1) {
                    nx = tx;
                    ny = ty;
                } else {
                    float len = (i + 1) * spacing;
                    Tmp.v1.setToRandomDirection(rand).scl(range / 2f);
                    nx = e.x + normx * len + Tmp.v1.x;
                    ny = e.y + normy * len + Tmp.v1.y;
                }

                linePoint(nx, ny);
            }

            if (i < links) {
                float f = Mathf.clamp(fin * links % 1);
                float len = (i + 1) * spacing;
                Tmp.v1.setToRandomDirection(rand).scl(range / 2f);
                Tmp.v2.set(nx, ny);
                if (i == links - 1) Tmp.v2.lerp(tx, ty, f);
                else Tmp.v2.lerp(e.x + (normx * len + Tmp.v1.x), e.y + (normy * len + Tmp.v1.y), f);

                linePoint(Tmp.v2.x, Tmp.v2.y);
                Fill.circle(Tmp.v2.x, Tmp.v2.y, getStroke() / 2);
            }

            endLine();
        }).followParent(false);


        /* {@link EffectContainer} as Target.*/
        chainLightningFadeReversed = new WHEffect(240f, 500f, e -> {
            if (!WHSettings.effectEnabled()) return;
            if (!(e.data instanceof Position)) return;
            Position p = e.data();
            float tx = e.x, ty = e.y, dst = Mathf.dst(p.getX(), p.getY(), tx, ty);
            Tmp.v1.set(e.x, e.y).sub(p).nor();

            e.lifetime = dst * 0.3f;
            float normx = Tmp.v1.x, normy = Tmp.v1.y;
            float range = e.rotation;
            int links = Mathf.ceil(dst / range);
            float spacing = dst / links;

            stroke(2.5f * Mathf.curve(e.fout(), 0, 0.7f));
            color(e.color, Color.white, e.fout() * 0.6f);

            beginLine();

            Fill.circle(p.getX(), p.getY(), getStroke() / 2);
            linePoint(p);

            rand.setSeed(e.id);

            float fin = Mathf.curve(e.fin(), 0, lightningAlign);
            int i;
            float nx = p.getX(), ny = p.getY();
            for (i = 0; i < (int) (links * fin); i++) {
                if (i == links - 1) {
                    nx = tx;
                    ny = ty;
                } else {
                    float len = (i + 1) * spacing;
                    Tmp.v1.setToRandomDirection(rand).scl(range / 2f);
                    nx = p.getX() + normx * len + Tmp.v1.x;
                    ny = p.getY() + normy * len + Tmp.v1.y;
                }

                linePoint(nx, ny);
            }

            if (i < links) {
                float f = Mathf.clamp(fin * links % 1);
                float len = (i + 1) * spacing;
                Tmp.v1.setToRandomDirection(rand).scl(range / 2f);
                Tmp.v2.set(nx, ny);
                if (i == links - 1) Tmp.v2.lerp(tx, ty, f);
                else Tmp.v2.lerp(p.getX() + (normx * len + Tmp.v1.x), p.getY() + (normy * len + Tmp.v1.y), f);

                linePoint(Tmp.v2.x, Tmp.v2.y);
                Fill.circle(Tmp.v2.x, Tmp.v2.y, getStroke() / 2);
            }

            endLine();
        }).followParent(false);

        healReceiveCircle = new WHEffect(11.0F, (e) -> {
            color(e.color);
            stroke(e.fout() * 1.667F);
            circle(e.x, e.y, 2.0F + e.finpow() * 7.0F);
        });

        healSendCircle = new WHEffect(22.0F, (e) -> {
            color(e.color);
            stroke(e.fout() * 2.0F);
            circle(e.x, e.y, e.finpow() * e.rotation);
        });

        jumpTrailOut = new WHEffect(120f, 200, e -> {
            if (!(e.data instanceof UnitType)) return;
            UnitType type = e.data();
            color(type.engineColor == null ? e.color : type.engineColor);

            if (type.engineLayer > 0) z(type.engineLayer);
            else z((type.lowAltitude ? Layer.flyingUnitLow : Layer.flyingUnit) - 0.001f);

            Tmp.v2.trns(e.rotation, 2300);

            for (int index = 0; index < type.engines.size; index++) {
                UnitEngine engine = type.engines.get(index);

                if (Angles.angleDist(engine.rotation, -90) > 75) return;
                float ang = Mathf.slerp(engine.rotation, -90, 0.75f);

                //noinspection SuspiciousNameCombination
                Tmp.v1.trns(e.rotation, engine.y, -engine.x).add(Tmp.v2);

                rand.setSeed(e.id);
                e.scaled(80, i -> {
                    WHFill.tri(i.x + Tmp.v1.x, i.y + Tmp.v1.y, engine.radius * 3f * i.fout(Interp.slowFast), 2300 + rand.range(120), i.rotation + ang - 90);
                    Fill.circle(i.x + Tmp.v1.x, i.y + Tmp.v1.y, engine.radius * 3f * i.fout(Interp.slowFast));
                });

                randLenVectors(e.id + index, e.particles(e.id + index, 42), 2330, e.rotation + ang - 90, 0f, (x, y) -> lineAngle(e.x + x + Tmp.v1.x, e.y + y + Tmp.v1.y, Mathf.angle(x, y), e.fout() * 60));
            }
        });

        tank3sMissileTrailSmoke = new WHEffect(180f, 300f, b -> {
            float intensity = 2f;
            color(b.color, 0.4f);
            rand.setSeed(b.id);
            float lenScl = rand.random(0.5f, 1f);
            b.scaled(b.lifetime * lenScl, e -> {
                randLenVectors(e.id, e.fin(Interp.pow10Out), b.particles(e.id, (int) (intensity * 2)), 10f * intensity, (x, y, in, out) -> {
                    float fout = e.fout(Interp.pow5Out) * rand.random(0.5f, 1f);
                    float rad = 4 * intensity * fout;
                    Fill.circle(e.x + x, e.y + y, rad);
                    Drawf.light(e.x + x, e.y + y, rad * 2.5f, b.color, 0.5f);
                });
            });
        }).layer(Layer.bullet - 0.5f);

        tank3sExplosionSmoke = new WHEffect(180f, 300f, b -> {
            float intensity = 2f;
            color(b.color, 0.7f);
            for (int i = 0; i < 4; i++) {
                rand.setSeed(b.id * 2 + i);
                float lenScl = rand.random(0.5f, 1f);
                int fi = i;
                b.scaled(b.lifetime * lenScl, e -> {
                    randLenVectors(e.id + fi - 1, e.fin(Interp.pow10Out), b.particles(e.id + fi - 1, (int) (intensity)), 15f * intensity, (x, y, in, out) -> {
                        float fout = e.fout(Interp.pow5Out) * rand.random(0.5f, 1f);
                        float rad = fout * ((2f + intensity) * 2.35f);

                        Fill.circle(e.x + x, e.y + y, rad);
                        Drawf.light(e.x + x, e.y + y, rad * 2.5f, b.color, 0.5f);
                    });
                });
            }
        });

        testEffect = new WHEffect(200, 300f, e -> {
            rand.setSeed(e.id);
            float rrot = 90f + (rand.random(15f, 180f - 15f) * (rand.nextFloat() >= 0.5f ? 1 : -1));
            float exLength = rand.random(8f, 25f);

            Tmp.c1.set(e.color).a(e.fout(30f / e.lifetime));
            color(Tmp.c1);
            blend(Blending.additive);

            float fin = Mathf.curve(e.fin(), 0f, 5f / e.lifetime);
            Drawn.draw3D(e.x, e.y, rand.range(40f), rrot, -e.rotation + 90f, fs -> {
                for (int i = 0; i < 16; i++) {
                    float f1 = (i / 16f);
                    float f2 = ((i + 1) / 16f);

                    float rot = f1 * 180f * fin;
                    float nrot = f2 * 180f * fin;
                    float width1 = f1 * 17f;
                    float width2 = f2 * 17f;

                    for (int j = 0; j < 2; j++) {
                        float r = j == 0 ? rot : nrot;
                        float w = j == 0 ? width1 : width2;
                        float ex = pow2Out.apply(Mathf.slope(j == 0 ? f1 : f2)) * exLength;
                        for (int k = 0; k < 2; k++) {
                            int sign = j == 0 ? k : 1 - k;
                            Vec2 v = Tmp.v1.trns(r, 30f + w * -sign).add(0, ex);
                            fs.add(v.x, v.y);
                        }
                    }
                }
            });
            blend();
        });

        promethiunmRectorExplosion = new WHEffect(30, 500f, b -> {
            float intensity = WHSettings.detailCount(8, 1);
            float baseLifetime = 25f + intensity * 11f;
            b.lifetime = 50f + intensity * 65f;
            Color color = Color.valueOf("DEDEDE70");

            color(color);
            alpha(0.7f);
            for (int i = 0; i < 3; i++) {
                rand.setSeed(b.id * 2 + i);
                float lenScl = rand.random(0.4f, 1f);
                int fi = i;
                b.scaled(b.lifetime * lenScl, e -> {
                    randLenVectors(e.id + fi - 1, e.fin(Interp.pow10Out), b.particles(e.id + fi - 1, (int) (2.9f * intensity)), 22f * intensity, (x, y, in, out) -> {
                        float fout = e.fout(Interp.pow5Out) * rand.random(0.5f, 1f);
                        float rad = fout * ((2f + intensity) * 2.35f);

                        Fill.circle(e.x + x, e.y + y, rad);
                        Drawf.light(e.x + x, e.y + y, rad * 2.5f, Pal.reactorPurple, 0.5f);
                    });
                });
            }

            b.scaled(200 + intensity * 2f, i -> {
                color(Pal.lighterOrange, color, i.fout(Interp.pow3In));
                stroke((2f * i.fout()));
                stroke((3.1f + intensity / 5f) * i.fout());
                float rad = 180 * i.fin(Interp.circleOut);
                circle(i.x, i.y, rad);
                Drawf.light(i.x, i.y, i.fin() * 14f * 2f * intensity, Color.white, 0.9f * i.fout());
                rand.setSeed(i.id);
                for (int a = 0; (float) a < Mathf.clamp(rad / 12.0F, 9.0F, 60.0F); ++a) {
                    Tmp.v1.set(1.0F, 0.0F).setToRandomDirection(rand).scl(rad);
                    WHFill.tri(i.x + Tmp.v1.x, i.y + Tmp.v1.y, rand.random(rad / 16f, rad / 12f) * i.fout(), rand.random(rad / 4.0F, rad / 1.5F) * (1.0F + i.fin()) / 2.0F, Tmp.v1.angle() - 180.0F);
                }
            });

            b.scaled(baseLifetime, e -> {
                color(Pal.lighterOrange, Pal.gray, e.fout(Interp.pow3In));
                z(Layer.effect + 0.001f);
                randLenVectors(e.id + 1, e.finpow() + 0.001f, b.particles(e.id + 1, (int) (8 * intensity)), 28f * intensity, (x, y, in, out) -> {
                    lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), 1f + out * 4 * (4f + intensity));
                    Drawf.light(e.x + x, e.y + y, (out * 4 * (3f + intensity)) * 3.5f, getColor(), 0.8f);
                });
            });
        });

        GeminiPhaseEffect = new WHEffect(240, e -> {
            color(Pal.lightishGray, Pal.gray, e.fout(Interp.pow3In));
            alpha(0.7f * e.fout());
            float range = 220;
            e.scaled(120 * 0.5f, a -> {
                rand.setSeed(a.id);
                randLenVectors(a.id + 999, e.particles(a.id + 999, 60), 120 * 0.3f * a.fin(), range * 0.8f * rand.random(0.8f, 1.2f) * a.finpow(), (x, y) -> {
                    Fill.circle(a.x + x, a.y + y, Mathf.curve(a.fin(), 0, 0.08f) * a.fout(Interp.pow10Out) * 12 * rand.random(0.7f, 1.6f));
                });
            });
            e.scaled(120 * 0.75f, a -> {
                rand.setSeed(a.id + 9999);
                randLenVectors(a.id + 999, e.particles(a.id + 999, 60), 120 * 0.7f * a.fin(), range * 0.6f * rand.random(0.8f, 1.2f) * a.finpow(), (x, y) -> {
                    Fill.circle(a.x + x, a.y + y, Mathf.curve(a.fin(), 0, 0.08f) * a.fout(Interp.pow10Out) * 9 * rand.random(0.7f, 1.6f));
                });
            });
            rand.setSeed(e.id);
            randLenVectors(e.id + 999, e.particles(e.id + 999, 60), 120 * 0.7f * Mathf.curve(e.fin(), 0, 0.85f), range * 0.4f * rand.random(0.8f, 1.2f) * e.finpow(), (x, y) -> {
                Fill.circle(e.x + x, e.y + y, Mathf.curve(e.fin(), 0, 0.08f) * e.fout(Interp.pow10Out) * 6 * rand.random(0.7f, 1.6f));
            });

        });

        spawn = new WHEffect(100f, e -> {
            TextureRegion pointerRegion = WHContent.pointerRegion;

            color(e.color);

            for (int j = 1; j <= 3; j++) {
                for (int i = 0; i < 4; i++) {
                    float length = e.rotation * 3f + tilesize;
                    float x = Angles.trnsx(i * 90, -length), y = Angles.trnsy(i * 90, -length);
                    e.scaled(30 * j, k -> {
                        float signSize = e.rotation / tilesize / 3f * scl * k.fout();
                        Draw.rect(pointerRegion, e.x + x * k.finpow(), e.y + y * k.finpow(), pointerRegion.width * signSize, pointerRegion.height * signSize, Angles.angle(x, y) - 90);
                        Drawf.light(e.x + x, e.y + y, e.fout() * signSize * pointerRegion.height, e.color, 0.7f);
                    });
                }
            }
        });

        jumpTrail = new WHEffect(120f, 5000, e -> {
            if (!(e.data instanceof UnitType)) return;

            UnitType type = e.data();

            color(type.engineColor == null ? e.color : type.engineColor);

            if (type.engineLayer > 0) z(type.engineLayer);
            else Draw.z(type.flyingLayer > 110 ? Layer.effect : type.flyingLayer + 1);
            /*z((type.lowAltitude ? Layer.flyingUnitLow : Layer.flyingUnit) - 0.001f);*/

            for (int index = 0; index < type.engines.size; index++) {

                UnitEngine engine = type.engines.get(index);

                /*  if(Angles.angleDist(engine.rotation, -90) > 75) return;*/
                float ang = Mathf.slerp(engine.rotation, -90, 1);

                //noinspection SuspiciousNameCombination
                Tmp.v1.trns(e.rotation, engine.y, -engine.x);

                WHFill.tri(e.x + Tmp.v1.x, e.y + Tmp.v1.y, engine.radius * 1.5f * e.fout(Interp.slowFast), 1500 * engine.radius / (type.engineSize + 4), e.rotation + ang - 90);
                Fill.circle(e.x + Tmp.v1.x, e.y + Tmp.v1.y, engine.radius * 1.5f * e.fout(Interp.slowFast));

                e.scaled(30, i -> {
                    WHFill.tri(i.x + Tmp.v1.x, i.y + Tmp.v1.y, engine.radius * 1.5f * i.fout(Interp.slowFast), 1500 * engine.radius / (type.engineSize + 4) * e.fout(), i.rotation + ang - 90);
                    Fill.circle(i.x + Tmp.v1.x, i.y + Tmp.v1.y, engine.radius * 1.5f * i.fout(Interp.slowFast));
                });

                randLenVectors(e.id + index, e.particles(e.id + index, 22), 400 * engine.radius / (type.engineSize + 4), e.rotation + ang - 90, 0f, (x, y) -> lineAngle(e.x + x + Tmp.v1.x, e.y + y + Tmp.v1.y, Mathf.angle(x, y), e.fout() * 60));
            }

            color();
            alpha(e.fout(Interp.pow3In));
            mixcol(e.color, 1);
            Draw.z(type.flyingLayer > 110 ? Layer.effect : type.flyingLayer - 1);
            Draw.rect(type.fullIcon, e.x, e.y, type.fullIcon.width * e.fout(Interp.pow2Out) * scl * 1.2f, type.fullIcon.height * e.fout(Interp.pow2Out) * scl * 1.2f, e.rotation - 90f);
            reset();
        });

        jumpIn = new WHEffect(delaySpawnTime, 4000f, e -> {
            if (!(e.data instanceof UnitType)) return;

            UnitType type = e.data();

            Tmp.v1.trns(e.rotation, -1500).add(e.x, e.y);
            Tmp.v2.trns(e.rotation, 1500 * e.fin()).add(Tmp.v1);

            alpha(0.5f + 0.5f * e.fin());
            Draw.z(type.flyingLayer > 110 ? Layer.effect : type.flyingLayer + 1);

            color(type.engineColor == null ? e.color : type.engineColor);

            for (int index = 0; index < type.engines.size; index++) {
                UnitEngine engine = type.engines.get(index);

                /*   if(Angles.angleDist(engine.rotation, -90) > 75) return;*/
                float ang = Mathf.slerp(engine.rotation, -90, 1);

                //noinspection SuspiciousNameCombination
                Tmp.v3.trns(e.rotation, engine.y, -engine.x).add(Tmp.v2);

                WHFill.tri(Tmp.v3.x, Tmp.v3.y, engine.radius * 1.5f, 1500 * e.fin() * engine.radius / (type.engineSize + 4), e.rotation + ang - 90);
                Fill.circle(Tmp.v3.x, Tmp.v3.y, engine.radius * 1.5f * e.fout(Interp.slowFast));
            }

            color();
            alpha(0.5f + 0.5f * e.fin());
            Draw.z(Layer.flyingUnit + 0.01f);
            Draw.rect(type.fullIcon, Tmp.v2.x, Tmp.v2.y, type.fullIcon.width * scl * 1.2f, type.fullIcon.height * scl * 1.2f, e.rotation - 90f);
        });

        airDropOut = new WHEffect(111f, e -> {
            if (e.data instanceof UnitType type) {
                drawAirDrop(e, type.fullIcon, type.hitSize, e.rotation - 90f,
                        type.engineColor == null ? e.color : type.engineColor, type.engineColorInner);
            }
        });

        AirDropLandDust = new WHEffect(70f, e -> {
            color(e.color, e.fout(0.1f));
            rand.setSeed(e.id);
            Tmp.v1.trns(e.rotation, e.finpow() * 100 * rand.random(0.2f, 1f));
            Fill.circle(e.x + Tmp.v1.x, e.y + Tmp.v1.y, 8f * rand.random(0.6f, 1f) * e.fout(0.2f));
        }).layer(Layer.groundUnit + 1f);

        groundEffect = new WHEffect(300, e -> {
            z(Layer.blockUnder);
            color(Pal.lighterOrange, e.color, e.fout());
            rand.setSeed(e.id);
            float range = rand.random(0.2f, 1f);
            randLenVectors(e.id, e.particles(e.id, (int) (3f * rand.random(1f))),
                    20, (x, y) -> {
                        Fill.circle(e.x + x, e.y + y, 20 * range * Mathf.curve(e.fin(), 0, 0.15f) * e.fout(Interp.pow5Out));
                    });
        });

        BeamLaserGroundEffect = new WHEffect(90, e -> {
            z(Layer.effect);
            rand.setSeed(e.id);
            float range = e.data();
            float radius = range * rand.random(0.6f, 1f) * 0.1f;
            Color tint = Tmp.c2.set(e.color).lerp(Color.red, 0.1f).lerp(Pal.meltdownHit, 0.1f);
            float spiralAngle = e.time * 0.6f;
            float fade = e.fout(Interp.pow2Out);
            randLenVectors(e.id, e.particles(e.id, (int) (3f * rand.random(1f))), -range * rand.random(0.3f), -60, radius, (x, y) -> {
                color(e.color, tint, e.fout());
                float spiralRadius = e.finpow() * 25 * rand.random(0.3f, 1f);
                Tmp.v1.trns(e.rotation + spiralAngle * (rand.random(1) > 0.5f ? 1 : -1), spiralRadius);
                Tmp.v2.setToRandomDirection(rand).scl(5f * e.fout());

                Fill.circle(e.x + Tmp.v1.x + Tmp.v2.x, e.y + Tmp.v1.y + Tmp.v2.y, 6f * rand.random(0.6f, 1f) * fade);

                color(Color.black);
                Fill.circle(e.x + Tmp.v1.x + Tmp.v2.x, e.y + Tmp.v1.y + Tmp.v2.y, 3.5f * rand.random(0.6f, 1f) * fade);
                color(e.color, tint, e.fout());
                stroke(fade * 1.5f);
                float rot = e.rotation + 90 + rand.random(-30f, 30f);
                v.trns(rot, rand.random(e.fin() * 15f));
                lineAngle(e.x + v.x, e.y + v.y, rot, 8 * e.fout(Interp.pow2Out) * Mathf.randomSeed(e.id + 999, 1.5f));
                randLenVectors(e.id, e.fin(), e.particles(e.id, (int) (5f * rand.random(1f))), -30f, (x1, y1, fin, fout) -> {
                    z(Layer.effect + 0.001f);
                    color(Color.gray);
                    alpha((0.5f - Math.abs(fin - 0.5f)) * 2f);
                    Fill.circle(e.x + x1, e.y + y1, 0.5f + fout * 12f);
                });
            });
        });
        supplyDrop = new Effect(48f, 480f, e -> {
            if (e.data instanceof Block box) {
                drawAirDrop(e, box.fullIcon, box.size * tilesize, 0f, e.color, Color.white);
            }
        });
    }

    // 单位和补给仓共用落点、投影和四角引擎光；仓体落地时转正。
    private static void drawAirDrop(Effect.EffectContainer e, TextureRegion icon, float size, float rotation, Color engine, Color inner) {
        float height = e.fout(Interp.pow2In);
        rotation += e.fout(Interp.smooth) * Mathf.randomSeedRange(e.id, 25f);
        float scale = (height * 1.1f + 1f) * icon.scl();
        float width = icon.width * scale, length = icon.height * scale;

        Drawf.shadow(e.x, e.y, size, 1f);
        z(Layer.effect + 0.001f);
        Fill.light(e.x, e.y, 10, (10f + size / 2f) * e.fout(), Tmp.c2.set(Pal.engine).a(height), Tmp.c1.set(Pal.engine).a(0f));

        z(Layer.flyingUnit - 1f);
        // 引擎光贴在贴图四角，随宽高、角度一起变化。
        float glow = Math.min(width, length) * (0.15f + Mathf.absin(Time.time, 2f, 0.04f)) * e.fout();
        for (int x : Mathf.signs) {
            for (int y : Mathf.signs) {
                Tmp.v2.trns(rotation, x * width / 2f, y * length / 2f);
                color(engine);
                Fill.circle(e.x + Tmp.v2.x, e.y + Tmp.v2.y, glow);
                color(inner);
                Fill.circle(e.x + Tmp.v2.x, e.y + Tmp.v2.y, glow / 2f);
            }
        }

        Tmp.v1.trns(225f, height * 300f);
        z(Layer.flyingUnit + 1f);
        color(0f, 0f, 0f, 0.5f * e.fin(Interp.pow4In) * Mathf.curve(e.fin(), 0f, 0.13f));
        Draw.rect(icon, e.x + Tmp.v1.x, e.y + Tmp.v1.y, width, length, rotation);

        z(Layer.weather - 1f);
        color();
        Draw.alpha(Mathf.curve(e.fin(), 0f, 0.1f));
        Draw.rect(icon, e.x, e.y, width, length, rotation);
        reset();
    }

}


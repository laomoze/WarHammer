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
import wh.core.WHSettings;
import wh.entities.abilities.PcShieldArcAbility;
import wh.graphics.*;
import wh.util.WHUtils;
import wh.util.struct.Vec2Seq;

import static arc.graphics.g2d.Draw.*;
import static arc.graphics.g2d.Lines.*;
import static arc.math.Angles.randLenVectors;
import static arc.math.Interp.pow2Out;
import static arc.math.Interp.pow5Out;
import static mindustry.Vars.state;
import static mindustry.Vars.tilesize;
import static wh.entities.Spawner.delaySpawnTime;

public final class WHFx {
    public static float explosionBloomRingIntensity = 0.5f;
    public static float explosionBloomFlashIntensity = 0.7f;
    public static float explosionBloomFlashRadius = 0.2f;
    public static float explosionBloomFlashDuration = 0.2f;
    public static float explosionBloomRingPulse = 0.3f;
    public static float sparkBloomIntensity = 0.5f;
    public static float ringBloomIntensity = 0.45f;
    public static float explosionLineBloomIntensity = 0.8f;
    public static float shoot3DWaveBloomIntensity = 0.95f;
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
            Tmp.v2.set(baseX, baseY);
            Tmp.v1.set(baseX, baseY).add(x, y + height);
            WHUtils.getParallaxFrom(Tmp.v2, Core.camera.position, 0f);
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

        for (int i = 0; i < amount; i++) {
            float baseAngle = rotation + rand.range(spread * 0.5f);
            float ringRadius = radius * rand.random(0.85f, 1f);
            float arcHeight = rand.random(heightRange * 0.4f, heightRange) * heightScale * clampProgress;
            float sweep = Math.max(18f, arcDegrees);
            float tilt = 0.32f;
            float gap = sweep * 0.5f;
            int samples = Math.max(10, Mathf.ceil(sweep / 8f));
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
            color(color);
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
            color(color);
            rand.setSeed(e.id);
            int intensity = WHSettings.detailCount(num, 1);
           /* randLenVectors(e.id, intensity, range * e.finpow(), (x, y) -> {
                float s = Mathf.curve(e.fin(), 0f, 0.1f) * e.fout(Interp.pow3In) * (size + rand.range(size / 3.0F));
                Fill.square(e.x + x, e.y + y, s, 45.0F);
                Drawf.light(e.x + x, e.y + y, s * 2.25F, color, 0.7F);
            });*/
            drawHeightCircles(e.id, e.particles(e.id, intensity), e.x, e.y, e.finpow() * range, e.rotation, 360f, range * 0.02f, e.finpow(), (x, y, height) -> {
                float s = Mathf.curve(e.fin(), 0f, 0.1f) * e.fout(Interp.pow3In) * (size + rand.range(size / 3.0F));
                Fill.square(x, y, s, 45.0F);
                Drawf.light(x, y, s * 2.25F, color, 0.7F);
            });
        });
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
        });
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
        });
    }

    public static Effect hitSpark(float lifetime, Color color, int num, float range, float stroke, float length) {
        return new WHEffect(lifetime, (e) -> {
            Color tint = color == null ? e.color : color;
            rand.setSeed(e.id);
            int intensity = WHSettings.detailCount(num, 1);
            color(tint, Color.white, e.fout() * 0.3F);

            stroke(e.fout() * stroke);
            drawHeightSpark(e.id + 1, e.particles(e.id + 1, intensity), e.x, e.y, e.finpow() * range, e.rotation, 360f, range * 0.02f, e.finpow(), (sx, sy) -> {
                float ang = Angles.angle(e.x, e.y, sx, sy);
                float sparkLength = e.fout() * length * 0.85F + length * 0.15F;
                lineAngle(sx, sy, ang, sparkLength);
                WHEffectBloom.line(sx, sy, sx + Angles.trnsx(ang, sparkLength), sy + Angles.trnsy(ang, sparkLength),
                        e.fout() * stroke, tint, sparkBloomIntensity * e.fout());
            });
        });
    }

    public static Effect hitSparkAng(float lifetime, Color color, Color colorTo, int num, float range, float angle, float stroke, float length) {
        return new WHEffect(lifetime, (e) -> {
            rand.setSeed(e.id);
            int intensity = WHSettings.detailCount(num, 1);
            color(color, colorTo, e.fout());
            stroke(e.fout() * stroke * rand.random(0.5f, 1.25f));
            drawHeightSpark(e.id + 114, e.particles(e.id + 114, intensity), e.x, e.y, e.finpow() * range, e.rotation, angle, range * 0.05f, e.finpow(), (sx, sy) -> {
                float ang = Angles.angle(e.x, e.y, sx, sy) + 180f;
                float sparkLength = (e.fout(Interp.pow3Out) * Mathf.curve(e.fin(pow2Out), 0, 0.3f) * length * 0.85F + length * 0.15F) * rand.random(0.5f, 1.5f);
                lineAngle(sx, sy, ang, sparkLength);
                WHEffectBloom.line(sx, sy, sx + Angles.trnsx(ang, sparkLength), sy + Angles.trnsy(ang, sparkLength),
                        Lines.getStroke(), Draw.getColor(), sparkBloomIntensity * e.fout());
            });
        });
    }

    public static Effect hitCircle(float lifetime, Color color, Color to, int num, float range, float size) {
        return new WHEffect(lifetime, (e) -> {
            rand.setSeed(e.id);
            int intensity = WHSettings.detailCount(num, 1);
            color(color, to, e.fout() * 0.3F);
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
                Fill.poly(e.x + x, e.y + y, sides, e.fout() * size * 0.85F, (rot + rotation) * Mathf.curve(e.fin(), 0, 0.5f));
            });*/
            drawHeightCircles(e.id, e.particles(e.id, intensity), e.x, e.y, e.finpow() * range, e.rotation, 360f, range * 0.02f, e.finpow(), (x, y, height) -> {
                Fill.poly(x, y, sides, e.fout() * size * 0.85F, (rot + rotation) * Mathf.curve(e.fin(), 0, 0.5f));
            });
        });
    }

    public static TrailEffect trailHitSpark(float lifetime, Color color, int num, float range, float stroke, float length) {
        int intensity = WHSettings.detailCount(num, 3);
        return new TrailEffect(lifetime, range * 2, color, color, intensity, (int) length, stroke).trailUpdater((e, trail, x, y, width, len, index) -> {
            long id = e.id + index * 45L;
            rand.setSeed(id);
            eachHeightVector(e.id + id, 1, e.fin(Interp.pow3Out) * range, e.rotation, 360f, 60 * e.fin(pow2Out), 1f, (vx, vy, height) -> {
                trail.length = (int) (len * WHFx.fout(e.fin(), 0.06f));
                trail.update(x + vx, y + vy, height, width * e.fout() * WHFx.fout(e.fin(), 0.15f));
                trail.drawCap(e.color, width * e.fout() * WHFx.fout(e.fin(), 0.15f));
            });
        }).drawTri(true);
    }


    public static TrailEffect trailCircleHitSpark(float lifetime, Color color, int num, float range, float stroke, float length) {
        int intensity = WHSettings.detailCount(num, 3);
        return new TrailEffect(lifetime, range * 2, color, color, intensity, (int) length, stroke).trailUpdater((e, trail, x, y, width, len, index) -> {
            long id = e.id + index * 45L;
            rand.setSeed(id);
            eachHeightVector(e.id + id, 1, e.fin(Interp.pow3Out) * range, e.rotation, 360f, 60 * e.fin(), 1f, (vx, vy, height) -> {
                trail.length = (int) (len * WHFx.fout(e.fin(), 0.06f));
                trail.update(x + vx, y + vy, height, width * e.fout() * WHFx.fout(e.fin(), 0.15f));
                trail.drawCap(e.color, width * e.fout() * WHFx.fout(e.fin(), 0.15f));
            });
        });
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
            trail.draw(color, w * widthProgress);
            trail.drawCap(color, w * widthProgress);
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
                trail.draw(color, width * pathProgress);
                trail.drawCap(color, width * pathProgress);
            });
        });
    }


    public static TrailEffect trailLighting(float lifetime, Color color, int num, float range, float lightingLength, float stroke, float length, boolean in) {
        int intensity = WHSettings.detailCount(num, 1);
        return new TrailEffect(lifetime, range * 2, color, color, intensity, (int) length, stroke).trailUpdater((e, trail, x, y, width, len, index) -> {
            long id = e.id + index;
            float pathProgress = in ? e.fout(Interp.pow3Out) : e.fin(Interp.pow3Out);
            float pathProgress2 = in ? e.fout(Interp.pow10Out) : e.fin(Interp.pow10Out);

            eachHeightVector2(id, 1, range * 0.7f, range, 60 * (1 - pathProgress), 1f, (vx, vy, height) -> {
                float tx = x + vx;
                float ty = y + vy;
                float dst = Mathf.dst(e.x, e.y, tx, ty);

                Tmp.v1.set(tx, ty).sub(e.x, e.y);
                if (Tmp.v1.isZero()) return;
                Tmp.v1.nor();

                float normx = Tmp.v1.x, normy = Tmp.v1.y;
                int links = Math.max(Mathf.ceil(dst / lightingLength), 1);
                float spacing = dst / links;

                float scaled = pathProgress * links;
                int from = Math.min((int) scaled, links - 1);
                int to = from + 1;
                float fromX = e.x, fromY = e.y, toX = e.x, toY = e.y;

                rand.setSeed(id);
                for (int i = 1; i <= links; i++) {
                    float pointX, pointY;
                    if (i == links) {
                        pointX = tx;
                        pointY = ty;
                    } else {
                        float le = i * spacing;
                        Tmp.v2.setToRandomDirection(rand).scl(Mathf.clamp(range / 15f, 10f, 20f));
                        pointX = e.x + normx * le + Tmp.v2.x;
                        pointY = e.y + normy * le + Tmp.v2.y;
                    }
                    if (i == from) {
                        fromX = pointX;
                        fromY = pointY;
                    }
                    if (i == to) {
                        toX = pointX;
                        toY = pointY;
                    }
                }

                float progress = scaled - from;
                float currentX = Mathf.lerp(fromX, toX, progress);
                float currentY = Mathf.lerp(fromY, toY, progress);

                trail.update(currentX, currentY, height, stroke * pathProgress);
                trail.length = (int) (Mathf.curve(pathProgress2, 0f, 0.15f) * Mathf.curve(pathProgress2, 0f, 0.1f) * length);

                Draw.color(e.color);
                trail.draw(e.color, stroke * pathProgress2);
                trail.drawCap(e.color, stroke * pathProgress2);

            });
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
            for (int j : angle == 0 ? oneArr : Mathf.signs) {
                for (int i = 0; i < 2; ++i) {
                    color(i == 0 ? color : color.cpy().lerp(Color.white, 0.15f));
                    float m = i == 0 ? 1 : 0.5f;
                    float rot = e.rotation + 180;
                    float w = 10 * e.fout() * m;
                    Drawn.tri(e.x, e.y, w, 30 + (random ? Mathf.randomSeedRange(e.id, 15) : 8) * m, rot + j * angle);
                    if (angle == 0) Drawn.tri(e.x, e.y, w, 10.0F * m, rot + 180.0F + j * angle);
                    else Fill.circle(e.x, e.y, w / 1.75f);
                }
            }
        }).followParent(true);
    }

    public static Effect explosionSmokeEffect(float lifetime, Color color, float range, int amount, float size) {
        return new WHEffect(lifetime, 180.0F, (e) -> {
            int intensity = WHSettings.detailCount(amount, 1);
            color(color);
            rand.setSeed(e.id);
            Drawf.light(e.x, e.y, e.fout() * 90.0F, color, 0.7F);
            Fill.circle(e.x, e.y, e.fout() * 8.0F);
            drawHeightCircles(e.id + 1, e.particles(e.id + 1, intensity / 2), e.x, e.y, 1.0F + range * e.finpow(), e.rotation, 360f, range * 0.125f, e.fin(), (sx, sy, height) -> {
                Fill.circle(sx, sy, e.fout() * size * (1f + height * 0.025f));
            });
            color(Color.gray, 0.8f);
            drawHeightCircles(e.id, e.particles(e.id, intensity), e.x, e.y, 2 + range * 0.7f * e.finpow(), e.rotation, 360f, range * 0.175f, e.fin(), (sx, sy, height) -> {
                Fill.circle(sx, sy, e.fout() * size + 0.5F + height * size * 0.02f);
            });
        });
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
        });
    }

    public static Effect shoot3DWave(float lifetime, Color color, float range, float width) {
        return new WHEffect(lifetime, e -> {
            float rad = range * e.fin(Interp.pow2Out);
            float w = width * e.fout(Interp.pow3Out);
            WHEffectBloom.pseudo3dRing(e.x, e.y, rad, w, 0.28f, e.rotation + 90f,
                    color, shoot3DWaveBloomIntensity * e.fout(Interp.pow2Out));
            Drawn.pseudo3dRing(e.x, e.y, rad, w, 0.28f, e.rotation + 90f, Tmp.c1.set(color.cpy()).a(0.75f));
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
                Drawn.tri(e.x, e.y, len / 14 * fout * (Mathf.absin(0.8f, 0.07f) + 1), len * 2 * Interp.swingOut.apply(Mathf.curve(e.fin(), 0, 0.7f)) * (Mathf.absin(0.8f, 0.12f) + 1) * e.fout(0.2f), ang + i * 90);
            }


           /* z(drawBottom ? EFFECT_BOTTOM : Layer.effect);
            for(int i : Mathf.signs){
                Drawn.tri(e.x, e.y, len / 14 * fout * (Mathf.absin(0.8f, 0.07f) + 1),
                len * 2 * Interp.swingOut.apply(Mathf.curve(e.fin(), 0, 0.7f)) * (Mathf.absin(0.8f, 0.12f) + 1) * e.fout(0.2f),
                ang + i * 90);
            }*/


            if (drawBottom) {
                color(bottomColor);
                z(EFFECT_MASK);
                for (int i : Mathf.signs) {
                    Drawn.tri(e.x, e.y, (len * 0.7f) / 14 * fout * (Mathf.absin(0.8f, 0.07f) + 1), len * 2 * 0.7f * Interp.swingOut.apply(Mathf.curve(e.fin(), 0, 0.7f)) * (Mathf.absin(0.8f, 0.12f) + 1) * e.fout(0.2f), ang + i * 90);
                }
                z(EFFECT_BOTTOM);
                for (int i : Mathf.signs) {
                    Drawn.tri(e.x, e.y, (len * 0.7f) / 14 * fout * (Mathf.absin(0.8f, 0.07f) + 1), len * 2 * 0.7f * Interp.swingOut.apply(Mathf.curve(e.fin(), 0, 0.7f)) * (Mathf.absin(0.8f, 0.12f) + 1) * e.fout(0.2f), ang + i * 90);
                }
            }

        }).layer(Layer.effect - 1f);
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
            color(color);
            stroke(e.fout() * 4);
            circle(e.x, e.y, 4 + e.finpow() * size / 4);
            Drawf.light(e.x, e.y, e.fout() * size, color, 0.7f);

            int i;
            for (i = 0; i < num; ++i) {
                Drawn.tri(e.x, e.y, size / 12, size * e.fout(), (float) (i * 90 + 45));
            }

            color();
            for (i = 0; i < num; ++i) {
                Drawn.tri(e.x, e.y, size / 26, size / 2.5f * e.fout(), (float) (i * 90 + 45));
            }

        });
    }


    public static Effect instHit(Color color, boolean square, int num, float size) {
        return new WHEffect(20, size * 1.5F, (e) -> {
            rand.setSeed(e.id);

            for (int i = 0; i < 2; ++i) {
                color(i == 0 ? color : color.cpy().lerp(Color.white, 0.25f));
                float m = i == 0 ? 1.0f : 0.5f;

                for (int j = 0; j < num; ++j) {
                    float rot = e.rotation + rand.range(size);
                    float w = 15 * e.fout() * m;
                    Drawn.tri(e.x, e.y, w, (size + rand.range(size * 0.6f)) * m, rot);
                    Drawn.tri(e.x, e.y, w, size * 0.3F * m, rot + 180);
                }
            }

            e.scaled(12, (c) -> {
                color(color.cpy().lerp(Color.white, 0.25F));
                stroke(c.fout() * 2.0F + 0.2F);
                circle(e.x, e.y, c.fin() * size * 1.1F);
            });

            if (square) e.scaled(18, (c) -> {
                color(color);
                int intensity = WHSettings.detailCount((int) size, 4);
                randLenVectors(e.id, e.particles(e.id, intensity), 8.0F + e.fin() * size * 1.25f, e.rotation, 60.0f, (x, y) -> {
                    Fill.square(e.x + x, e.y + y, c.fout() * 3, 45);
                });
            });

            Drawf.light(e.x, e.y, e.fout() * size, color, 0.7F);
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
            randLenVectors(e.id, e.particles(e.id, (int) Mathf.clamp(range / 8.0F, 4.0F, 18.0F)), range / 8.0F, range * (1.0F + e.fout(Interp.pow2OutInverse)) / 2.0F, (x, y) -> {
                float angle = Mathf.angle(x, y);
                float width = e.foutpowdown() * rand.random(range / 6.0F, range / 3.0F) / 2.0F * e.fout();
                rand.setSeed(e.id);
                float length = rand.random(range / 2.0F, range * 1.1F) * e.fout();
                color(colorExternal);
                Drawn.tri(e.x + x, e.y + y, width, range / 3.0F * e.fout(Interp.pow2In), angle - 180.0F);
                Drawn.tri(e.x + x, e.y + y, width, length, angle);
                color(colorInternal);
                width *= e.fout();
                Drawn.tri(e.x + x, e.y + y, width / 2.0F, range / 3.0F * e.fout(Interp.pow2In) * 0.9F * e.fout(), angle - 180.0F);
                Drawn.tri(e.x + x, e.y + y, width / 2.0F, length / 1.5F * e.fout(), angle);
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
                Drawn.tri(e.x, e.y, size / 20.0F * (e.fout() * 3.0F + 1.0F) / 4.0F * (e.fout(Interp.pow3In) + 0.5F) / 1.5F, (sizeDiv + randL) * Mathf.curve(e.fin(), 0.0F, 0.05F) * e.fout(Interp.pow3), (float) (i * 90) + rotate);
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

    public static Effect plasmaBlast(float lifetime, Color color, int particles, float blastRadius) {
        return new WHEffect(lifetime, e -> {
            int particleCount = WHSettings.detailCount(particles, 4);

            color(color);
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
                    Fill.poly(i.x + x, i.y + y, 6, rand.random(0.5f, 1f) * blastRadius / 10 * i.fout(), rand.random(360) * i.fout() + 60f);
                });
            });*/
            e.scaled(lifetime, i -> {
                float intensity = 0.25f;
                color(color);
                Fill.circle(i.x, i.y, intensity * blastRadius * i.fout(Interp.pow3Out));
                float scl = 0.3f * blastRadius;
                Rand rand = new Rand(i.id);
                randLenVectors(i.id, e.particles(i.id, 8), scl / 3, scl * (1.0F + i.fout(Interp.circleOut)) / 1.5f, (x, y) -> {
                    float angle = Mathf.angle(x, y);
                    float width = i.foutpowdown() * rand.random(scl / 6.0F, scl / 3.0F);
                    float length = rand.random(scl, scl * 2) * i.fout(Interp.circleOut);
                    color(color);
                    Drawn.tri(i.x + x, i.y + y, width, scl / 3.0F * i.fout(Interp.circleOut), angle - 180);
                    Drawn.tri(i.x + x, i.y + y, width, length, angle);
                    color(Color.black);
                    width *= i.fout();
                    Drawn.tri(i.x + x, i.y + y, width / 2.0F, scl / 3.0F * i.fout(Interp.circleOut) * 0.9F * i.fout(), angle - 180);
                    Drawn.tri(i.x + x, i.y + y, width / 2.0F, length / 1.5F * i.fout(), angle);
                });
                color(Pal.coalBlack.cpy());
                Fill.circle(i.x, i.y, intensity * blastRadius * 0.6f * i.fout(Interp.pow3Out));
            });
            Drawf.light(e.x, e.y, blastRadius, color, 0.8f * e.fout());
        });
    }


    private static final Color nuclearSmokeDark = WHPal.ShootOrange.cpy().lerp(Pal.coalBlack, 0.15f).lerp(Color.darkGray, 0.7f);
    private static final Color nuclearSmokeLight = WHPal.ShootOrange.cpy().lerp(Pal.slagOrange, 0.35f);
    public static volatile float nuclearCapScale = 1f, nuclearParticleScale = 1f, nuclearHeightScale = 0.8f;

    /**
     * A nuclear blast with a ground dust front and a rising, projected mushroom cloud.
     */
    public static Effect nuclearExplosion(float size) {
        return new WHEffect(600, 2000, e -> {
            float time = e.fin(pow2Out);
            float cooling = Mathf.curve(time, 0.62f, 0.9f);
            float rise = Interp.pow2Out.apply(Mathf.curve(time, 0f, 0.4f));
            rand1.setSeed(e.id);

            e.scaled(120, flash -> {
                float fade = flash.fout(Interp.pow2In);
                float burst = flash.fin(Interp.pow3Out);
                color(Pal.lightOrange, Color.white, fade);
                Fill.circle(e.x, e.y, size * (0.15f + 0.5f * burst) * fade);
                Drawn.tri(e.x, e.y, 25 * fade, 1000 * burst * fade, 0f);
                Drawn.tri(e.x, e.y, 25 * fade, 1000 * burst * fade, 180f);
                WHEffectBloom.circle(e.x, e.y, size * burst, Pal.lightOrange, fade);
                WHEffectBloom.horizontalFlare(e.x, e.y, 2000 * burst, size * 0.14f * fade, Pal.lightOrange, fade);
                Drawf.light(e.x, e.y, size * 3.5f, Pal.lightOrange, fade);
            });

            // Staggered particle ages form an expanding front without spawning effect entities.
            e.scaled(400, dust -> {
                float dustFade = Mathf.clamp(dust.fout() / 0.58f);
                int count = e.particles(e.id, WHSettings.detailCount(500, 50));
                rand1.setSeed(e.id);
                Draw.z(EFFECT_BOTTOM);
                for (int p = 0; p < count; p++) {
                    float angle = rand1.random(360f);
                    float birth = rand1.random(0f, 80f);
                    float speed = rand1.random(0.8f, 1.35f);
                    float radius = size * rand1.random(0.035f, 0.085f);
                    float shade = rand1.random(0.1f, 0.65f);
                    float age = Mathf.clamp((dust.time - birth) / 180f);
                    if (dust.time < birth || age >= 1f) continue;
                    float distance = size * (0.12f + age * 1.8f * speed);
                    color(Color.gray, Color.white, shade);
                    Draw.alpha(0.65f * dustFade * Mathf.clamp(age * 8f) * (1f - age));
                    Fill.circle(e.x + Mathf.cosDeg(angle) * distance, e.y + Mathf.sinDeg(angle) * distance,
                            radius * (0.4f + age * 0.6f));
                }
            });

            int baseCount = e.particles(e.id, WHSettings.detailCount(70, 16));
            rand1.setSeed(e.id);
            randLenVectors(e.id, baseCount, size * 0.08f * rise, size * 0.62f * rise, (x, y) -> {
                float radius = size * rand1.random(0.10f, 0.18f) * rise * e.fout(pow5Out);
                float shade = rand1.random(0.1f, 0.65f);
                color(Color.gray, Color.lightGray, shade);
                Draw.alpha(WHFx.fout(e.finpow(), 0.5f) * 0.8f);
                Draw.z(EFFECT_BOTTOM);
                nuclearCloudCircle(e.x, e.y, x, y, size * rand1.random(0f, 0.4f) * rise, radius, size);
            });

            int stemCount = e.particles(e.id, WHSettings.detailCount(40, 8));
            int[] stemIndex = {0};
            rand1.setSeed(e.id);
            randLenVectors(e.id, stemCount, size * 0.03f, size * 0.13f, (x, y) -> {
                float level = (stemIndex[0]++ + rand1.random(0.2f, 0.8f)) / stemCount * 0.9f;
                float height = size * 3.2f * nuclearHeightScale * rise * level;
                float radius = size * rand1.random(0.14f, 0.2f) * (0.5f + rise * 0.5f);
                float shade = rand1.random(0.05f, 0.55f);
                color(Tmp.c1.set(nuclearSmokeDark).lerp(nuclearSmokeLight, shade)
                        .lerp(Tmp.c2.set(Color.gray).lerp(Color.white, shade), cooling));
                Draw.alpha(WHFx.fout(e.finpow(), 0.2f) * 0.7f);
                Draw.z(EFFECT_BOTTOM);
                nuclearCloudCircle(e.x, e.y, x, y, height, radius, size);
            });

            int ringCount = e.particles(e.id, WHSettings.detailCount(50, 10));
            rand1.setSeed(e.id);
            for (int p = 0; p < ringCount; p++) {
                float angle = p * 360f / Math.max(ringCount, 1) + rand1.range(6f);
                float ringRadius = size * rand1.random(0.4f, 0.55f) * rise;
                float radius = size * rand1.random(0.07f, 0.12f) * rise;
                float shade = rand1.random(0.1f, 0.7f);
                color(Tmp.c1.set(nuclearSmokeDark).lerp(nuclearSmokeLight, shade)
                        .lerp(Tmp.c2.set(Color.gray).lerp(Color.white, shade), cooling));
                Draw.alpha(WHFx.fout(e.finpow(), 0.2f) * 0.8f);
                Draw.z(Layer.effect);
                nuclearCloudCircle(e.x, e.y, Mathf.cosDeg(angle) * ringRadius,
                        Mathf.sinDeg(angle) * ringRadius, size * 1.6f * nuclearHeightScale * rise, radius, size);
            }

            int capCount = e.particles(e.id, WHSettings.detailCount(100, 50));
            rand1.setSeed(e.id);
            for (int p = 0; p < capCount; p++) {
                float angle = p * 360f / Math.max(capCount, 1) + rand1.range(12f);
                float spread = p % 4 == 0 ? rand1.random(0f, 0.5f) : rand1.random(0.5f, 1f);
                float x = Mathf.cosDeg(angle) * size * 0.85f * nuclearCapScale * spread * rise;
                float depth = Mathf.sinDeg(angle) * size * 0.85f * nuclearCapScale * spread * rise;
                float heightFraction = rand1.random(1f);
                heightFraction *= heightFraction;
                float height = size * rise * nuclearHeightScale * (2.7f + (0.52f + 0.4f * (1f - spread)) * heightFraction);
                float radius = size * rand1.random(0.14f, 0.22f) * nuclearParticleScale * (0.35f + rise * 0.65f);
                float shade = rand1.random(0.05f, 0.85f);
                color(Tmp.c1.set(nuclearSmokeDark).lerp(nuclearSmokeLight, shade)
                        .lerp(Tmp.c2.set(Color.gray).lerp(Color.white, shade), cooling));
                Draw.alpha(WHFx.fout(e.finpow(), 0.3f) * 0.5f);
                Draw.z(EFFECT_MASK);
                nuclearCloudCircle(e.x, e.y, x, depth, height, radius, size);
            }
        });
    }

    private static void nuclearCloudCircle(float x, float y, float offsetX, float depth, float height, float radius, float size) {
        nuclearCloudPosition(x, y, offsetX, depth, height, size);
        Fill.circle(Tmp.v2.x, Tmp.v2.y, radius);
    }

    private static void nuclearCloudPosition(float x, float y, float offsetX, float depth, float height, float size) {
        float px = x + offsetX, py = y + depth;
        if (Core.camera != null) {
            Tmp.v2.set(x, y);
            float displayScale = Vars.renderer == null ? 4f : Vars.renderer.getDisplayScale();
            WHUtils.getParallaxFrom(Tmp.v2, Core.camera.position, height * 0.03f, displayScale / 50f);
            float dx = Tmp.v2.x - x, dy = Tmp.v2.y - y;
            float distance = Mathf.len(dx, dy), limit = size * 1.8f * Mathf.clamp(height / (size * 4f));
            float scale = distance > limit && distance > 0f ? limit / distance : 1f;
            px += dx * scale;
            py += dy * scale;
        }
        Tmp.v2.set(px, py);
    }

    public static Effect generalExplosion(float lifetime, Color color, float size, int amount, boolean smooth) {
        return new MultiEffect(new WHEffect(lifetime * 2.5f, e -> {
            int detailAmount = WHSettings.detailCount(amount, 4);

            color(color);
            rand.setSeed(e.id);

            e.scaled(lifetime, i -> {
                float ringWidth = 3f * i.fout(Interp.pow2Out);
                float ringRadius = i.fin(Interp.circleOut) * size;
                float radius = (smooth ? 0f : 3f) + ringRadius;
                float flash = explosionBloomFlashDuration <= 0f ? 0f :
                        Mathf.clamp(1f - i.fin() / explosionBloomFlashDuration);
                Drawn.explosionRing(e.x, e.y, radius, ringWidth, color, smooth,
                        explosionBloomRingIntensity * i.fout(Interp.pow2Out) * (1f + explosionBloomRingPulse * flash),
                        size * explosionBloomFlashRadius * flash, explosionBloomFlashIntensity * flash, e.id);
                if (smooth && WHSettings.effectEnabled()) {
                    Draw.blend(Blending.additive);
                    Drawn.shockWave(e.x, e.y, size, size * 0.55f * i.fout(Interp.pow2Out), i.fin(Interp.circleOut), color);
                    Draw.blend();
                }
                Drawn.ringTriangles(e.x, e.y, radius, i.fout(), e.id,
                        radius * explosionRingTriangleLength, radius * explosionRingTriangleWidth,
                        e.particles(e.id, WHSettings.detailCount(explosionRingTriangleCount, 1)));
            });

            color(Color.gray);
            drawHeightCircles(e.id, detailAmount / 2, e.x, e.y, 2f + size * 0.85f * e.finpow(),
                    e.rotation, 360f, size * 0.1f, e.fin(), (sx, sy, height) -> {
                        Fill.circle(sx, sy, e.fout() * (Math.max(size / 8, 6) + 0.5f) * (1f + height * 0.01f));
                    });

            Draw.color(Pal.lighterOrange, Color.gray.cpy(), e.fout());
            e.scaled(lifetime, e1 -> {
                stroke(2 * e1.fout());
                drawHeightSpark(e1.id + 1, e.particles(e1.id + 1, (int) (detailAmount * 1.5f)), e1.x, e1.y, 1f + Mathf.randomSeed(e1.id, 0.5f, 1) * size * 0.85f * e1.finpow(), e1.rotation, 360f, size * 0.11f, e1.finpow(), (sx, sy) -> {
                    float ang = Angles.angle(e1.x, e1.y, sx, sy);
                    lineAngle(sx, sy, ang, e1.fout() * Math.max(size / 8, 10) * Mathf.randomSeed(e1.id, 0.3f, 1.2f));
                });
                Drawf.light(e1.x, e1.y, size * 1.5f, Pal.lighterOrange, 0.8f * e1.fout());
            });
        })
        /*new TrailEffect(lifetime, size * 2, Pal.lighterOrange, Color.gray, amount, 20, 1.5f)
        .trailUpdater((e, trail, x, y, width, len, index) -> {
            long id = (long)(e.id + index * 999999L + Mathf.randomSeed(e.id, 99999));
            rand.setSeed(e.id + id);
            randLenVectors(e.id + id, 1, e.finpow() * size, e.rotation, 360, (x1, y1) -> {
                trail.length = (int)(e.fout() * len * Mathf.randomSeed(e.id + id, 0.7f, 2f));
                trail.update(x + x1, y + y1, Mathf.randomSeed(e.id, 0.5f, 1) * width * e.fout());
            });
        }).drawTri(true).layer(Layer.effect)*/);
    }

    public static Effect line45Explosion(Color from, Color to, float size) {
        return new WHEffect(60f, e -> {
            WHEffectBloom.circle(e.x, e.y, size * 0.12f * e.fout(), from, e.fout() * 0.55f);
            rand.setSeed(e.id);
            color(from, to, e.finpow());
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
                color(from, to, e.finpow());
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
                Drawn.tri(e.x, e.y, 8 * e.fout(), 85, e.rotation + 90 * i);
                Drawn.tri(e.x, e.y, 8 * e.fout(), 50, 90 + 90 * i);
            }

            color(colorInner);

            for (int i : Mathf.signs) {
                Drawn.tri(e.x, e.y, 5 * e.fout(), 48, e.rotation + 90 * i);
                Drawn.tri(e.x, e.y, 5 * e.fout(), 29, 90 + 90 * i);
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
                    float timeOffset = s * lifetime * 2 / amount;
                    float progress = (e2.time - timeOffset) / lifetime;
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
        return new WHEffect(lifetime, range * 1.5F, (e) -> {
            rand.setSeed(e.id);
            color(Color.white, color.cpy(), e.fin() + 0.6F);
            float circleRad = e.fin(Interp.circleOut) * range;
            stroke(Mathf.clamp(range / 24.0F, 4.0F, 20.0F) * e.fout());
            circle(e.x, e.y, circleRad);
            WHEffectBloom.depthRing(e.x, e.y, circleRad, Lines.getStroke(), color, ringBloomIntensity * e.fout(), e.id);
            Drawn.ringTriangles(e.x, e.y, circleRad, e.fout(), e.id,
                    circleRad * explosionRingTriangleLength, circleRad * explosionRingTriangleWidth,
                    e.particles(e.id, WHSettings.detailCount(explosionRingTriangleCount, 1)));

            int intensity = e.particles(
                    e.id, WHSettings.detailCount((int) Mathf.clamp(range / 12.0F, 9.0F, 60.0F), 7));
            for (int i = 0; i < intensity; ++i) {
                Tmp.v1.set(1, 0).setToRandomDirection(rand).scl(circleRad);
                Drawn.tri(e.x + Tmp.v1.x, e.y + Tmp.v1.y, rand.random(circleRad / 16.0F, circleRad / 12.0F) * e.fout(), rand.random(circleRad / 4.0F, circleRad / 1.5F) * (1.0F + e.fin()) / 2.0F, Tmp.v1.angle() - 180.0F);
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
                Drawn.tri(e.x + Tmp.v1.x, e.y + Tmp.v1.y, rand.random(circleRad / 16.0F, circleRad / 12.0F) * e.fout(), rand.random(circleRad / 4.0F, circleRad / 1.5F) * (1.0F + e.fin()) / 2.0F, Tmp.v1.angle() - 180.0F);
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
        });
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
                color(color.cpy().lerp(Color.white, 0.7f));
                Fill.circle(e.x + x, e.y + y, e.fin() * size * 0.23f);
            });
            z(EFFECT_MASK);
            color(color);
            Fill.circle(e.x, e.y, size * Interp.pow3Out.apply(e.fin()));
            color(color.cpy().lerp(Color.white, 0.7f));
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
                    Drawf.tri(e.x + x, e.y + y, e.fout() * width * fin, fout(e.fin(), 0.9f) * width * 4 * fin, Mathf.angle(x, y) + s * 90f);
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

            z(Layer.effect);

            Tmp.v3.trns(e.rotation, rand.random(0.5f, 1.5f) * moveLen * e.fin());
            Tmp.v4.trns(e.rotation + 90f, wave);

            trail.length = Math.max(1, (int) (fee * len * rand.random(0.5f, 1f)));
            trail.update(x + Tmp.v3.x + Tmp.v4.x, y + Tmp.v3.y + Tmp.v4.y, e.fout(), w * fee);
            trail.draw(color, w * fee);
            trail.drawCap(color, w * fee);
        });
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
                color(color, color.cpy().lerp(Color.white, 0.3f), e.fout());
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
        });

        hugeSmokeGray = new WHEffect(40f, e -> {
            Draw.color(Color.gray, Color.darkGray, e.fin());
            randLenVectors(e.id, e.particles(e.id, 6), 2.0F + 19.0F * e.finpow(), (x, y) -> Fill.circle(e.x + x / 2.0F, e.y + y / 2.0F, e.fout() * 2f));
            e.scaled(25f, i -> randLenVectors(e.id, e.particles(e.id, 6), 2.0F + 19.0F * i.finpow(), (x, y) -> Fill.circle(e.x + x, e.y + y, i.fout() * 4.0F)));
        });

        hugeSmoke = new WHEffect(40f, e -> {
            Draw.color(e.color);
            randLenVectors(e.id, e.particles(e.id, 6), 2.0F + 19.0F * e.finpow(), (x, y) -> Fill.circle(e.x + x / 2.0F, e.y + y / 2.0F, e.fout() * 2f));
            e.scaled(25f, i -> randLenVectors(e.id, e.particles(e.id, 6), 2.0F + 19.0F * i.finpow(), (x, y) -> Fill.circle(e.x + x, e.y + y, i.fout() * 4.0F)));
        });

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
        });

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
        });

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
            Lines.circle(e.x, e.y, circleRad1);

            for (int i = 0; i < 24; ++i) {
                Tmp.v1.set(1, 0).setToRandomDirection(rand).scl(circleRad1);
                Drawn.tri(e.x + Tmp.v1.x, e.y + Tmp.v1.y, rand.random(circleRad1 / 16.0F, circleRad1 / 12.0F) * e.fout(), rand.random(circleRad1 / 6, circleRad1 / 3) * (1.0F + e.fin()) / 2.0F, Tmp.v1.angle() - 180.0F);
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
                    Drawn.tri(a.x + x, a.y + y, width, rad / 3 * a.fout(Interp.circleOut), angle - 180);
                    Drawn.tri(a.x + x, a.y + y, width, length, angle);
                    color(Color.black);
                    width *= a.fout();
                    Drawn.tri(a.x + x, a.y + y, width / 2, rad / 3 * a.fout(Interp.circleOut) * 0.9f * a.fout(), angle - 180.0F);
                    Drawn.tri(a.x + x, a.y + y, width / 2, length / 1.5F * a.fout(), angle);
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


        posLightning = (new WHEffect(PositionLightning.lifetime, 1500, e -> {
            if (!(e.data instanceof Vec2Seq)) return;
            Vec2Seq lines = e.data();

            color(e.color, Color.white, e.fout() * 0.6f);

            stroke(e.rotation * e.fout());

            Fill.circle(lines.firstTmp().x, lines.firstTmp().y, getStroke() / 2f);

            for (int i = 0; i < lines.size() - 1; i++) {
                Vec2 cur = lines.setVec2(i, Tmp.v1);
                Vec2 next = lines.setVec2(i + 1, Tmp.v2);

                line(cur.x, cur.y, next.x, next.y, false);
                Fill.circle(next.x, next.y, getStroke() / 2f);
            }
        })).layer(Layer.effect - 0.001f);

        attackWarningPos = new WHEffect(120f, 2000f, e -> {
            if (!(e.data instanceof Position)) return;

            e.lifetime = e.rotation;
            Position pos = e.data();

            color(e.color);
            TextureRegion arrowRegion = WHContent.arrowRegion;
            float scl = Mathf.curve(e.fout(), 0f, 0.1f);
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
            float scl = Mathf.curve(e.fout(), 0f, 0.1f);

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
                Drawn.tri(e.x, e.y, len / 17f * fout * (Mathf.absin(0.8f, 0.07f) + 1), len * 3f * Interp.swingOut.apply(Mathf.curve(e.fin(), 0, 0.7f)) * (Mathf.absin(0.8f, 0.12f) + 1) * e.fout(0.2f), e.rotation + 90 + i * 90);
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
                Drawn.tri(e.x, e.y, len / 17f * fout * (Mathf.absin(0.8f, 0.07f) + 1), len * 3f * Interp.swingOut.apply(Mathf.curve(e.fin(), 0, 0.7f)) * (Mathf.absin(0.8f, 0.12f) + 1) * e.fout(0.2f), e.rotation + 90 + i * 90);
            }

            float len1 = len * 0.66f;
            z(EFFECT_MASK);
            color(Color.black);
            for (int i : Mathf.signs) {
                Drawn.tri(e.x, e.y, len1 / 17f * fout * (Mathf.absin(0.8f, 0.07f) + 1), len1 * 3f * Interp.swingOut.apply(Mathf.curve(e.fin(), 0, 0.7f)) * (Mathf.absin(0.8f, 0.12f) + 1) * e.fout(0.2f), e.rotation + 90 + i * 90);
            }

            z(EFFECT_BOTTOM);
            for (int i : Mathf.signs) {
                Drawn.tri(e.x, e.y, len1 / 17f * fout * (Mathf.absin(0.8f, 0.07f) + 1), len1 * 3f * Interp.swingOut.apply(Mathf.curve(e.fin(), 0, 0.7f)) * (Mathf.absin(0.8f, 0.12f) + 1) * e.fout(0.2f), e.rotation + 90 + i * 90);
            }
        }).layer(Layer.effect - 1f);

        shuttleLerp = new WHEffect(180f, 800f, e -> {
            if (!(e.data instanceof Float)) return;
            float f = Mathf.curve(e.fin(Interp.pow5In), 0f, 0.07f) * Mathf.curve(e.fout(), 0f, 0.4f);
            float len = e.data();

            color(e.color);
            v.trns(e.rotation - 90, (len + Mathf.randomSeed(e.id, 0, len)) * e.fin(Interp.circleOut));
            for (int i : Mathf.signs)
                Drawn.tri(e.x + v.x, e.y + v.y, Mathf.clamp(len / 8, 8, 25) * (f + e.fout(0.2f) * 2f) / 3.5f, len * 1.75f * e.fin(Interp.circleOut), e.rotation + 90 + i * 90);
        });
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

            e.lifetime = points.size() < 2 ? 0 : 1000;
            int strokeOffset = (int) e.rotation;


            if (points.size() > strokeOffset + 1 && strokeOffset > 0 && points.size() > 2) {
                points.removeRange(0, points.size() - strokeOffset - 1);
            }

            if (!state.isPaused() && points.any()) {
                points.remove(0);
            }

            if (points.size() < 2) return;

            Vec2 data = points.peekTmp(); //x -> stroke, y -> fadeOffset;
            float stroke = data.x;
            float fadeOffset = data.y;

            color(e.color);
            for (int i = 1; i < points.size() - 1; i++) {
//				Draw.alpha(Mathf.clamp((float)(i + fadeOffset - e.time) / points.size()));
                stroke(Mathf.clamp((i + fadeOffset / 2f) / points.size() * (strokeOffset - (points.size() - i)) / strokeOffset) * stroke);
                Vec2 from = points.setVec2(i - 1, Tmp.v1);
                Vec2 to = points.setVec2(i, Tmp.v2);
                line(from.x, from.y, to.x, to.y, false);
                Fill.circle(from.x, from.y, getStroke() / 2);
            }

            Vec2 last = points.tmpVec2(points.size() - 2);
            Fill.circle(last.x, last.y, getStroke() / 2);
        })).layer(Layer.effect - 0.001f);

        PlasmaFireSmoke = (new WHEffect(25, (e) -> {
            color(Color.gray);
            randLenVectors(e.id, e.particles(e.id, 2), 2.0F + e.fin() * 7.0F, (x, y) -> {
                Fill.poly(e.x + x, e.y + y, 6, 0.2F + e.fout() * 4f, 45);
            });
        }));


        PlasmaFireBurn = (new WHEffect(25, (e) -> {
            color(WHPal.SkyBlue, Color.gray, e.fin() * 0.75F);
            randLenVectors(e.id, e.particles(e.id, 2), 2.0F + e.fin() * 7.0F, (x, y) -> {
                Fill.poly(e.x + x, e.y + y, 6, 0.2F + e.fout() * 4f, 45);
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
                    Drawn.tri(i.x + Tmp.v1.x, i.y + Tmp.v1.y, engine.radius * 3f * i.fout(Interp.slowFast), 2300 + rand.range(120), i.rotation + ang - 90);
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

            Tmp.c1.set(e.color).a(Mathf.clamp((e.lifetime - e.time) / 30f));
            color(Tmp.c1);
            blend(Blending.additive);

            float fin = Mathf.clamp(e.time / 5f);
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
                    Drawn.tri(i.x + Tmp.v1.x, i.y + Tmp.v1.y, rand.random(rad / 16f, rad / 12f) * i.fout(), rand.random(rad / 4.0F, rad / 1.5F) * (1.0F + i.fin()) / 2.0F, Tmp.v1.angle() - 180.0F);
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

                Drawn.tri(e.x + Tmp.v1.x, e.y + Tmp.v1.y, engine.radius * 1.5f * e.fout(Interp.slowFast), 1500 * engine.radius / (type.engineSize + 4), e.rotation + ang - 90);
                Fill.circle(e.x + Tmp.v1.x, e.y + Tmp.v1.y, engine.radius * 1.5f * e.fout(Interp.slowFast));

                e.scaled(30, i -> {
                    Drawn.tri(i.x + Tmp.v1.x, i.y + Tmp.v1.y, engine.radius * 1.5f * i.fout(Interp.slowFast), 1500 * engine.radius / (type.engineSize + 4) * e.fout(), i.rotation + ang - 90);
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

                Drawn.tri(Tmp.v3.x, Tmp.v3.y, engine.radius * 1.5f, 1500 * e.fin() * engine.radius / (type.engineSize + 4), e.rotation + ang - 90);
                Fill.circle(Tmp.v3.x, Tmp.v3.y, engine.radius * 1.5f * e.fout(Interp.slowFast));
            }

            color();
            alpha(0.5f + 0.5f * e.fin());
            Draw.z(Layer.flyingUnit + 0.01f);
            Draw.rect(type.fullIcon, Tmp.v2.x, Tmp.v2.y, type.fullIcon.width * scl * 1.2f, type.fullIcon.height * scl * 1.2f, e.rotation - 90f);
        });

        airDropOut = new WHEffect(111f, e -> {
            if (!(e.data instanceof UnitType)) return;
            UnitType type = e.data();

            float fin = e.fin(Interp.pow4In) * Mathf.curve(e.fin(), 0, 0.13f);
            float rotation = e.rotation - 90f + e.fout(Interp.smooth) * (Mathf.randomSeedRange(e.id, 25f));
            float fout = e.fout(Interp.pow2In);
            float scale = fout * 1.1f + 1f;

            scale *= type.fullIcon.scl();
            float rw = type.fullIcon.width * scale, rh = type.fullIcon.height * scale;

            Drawf.shadow(e.x, e.y, type.hitSize, 1);

            z(Layer.effect + 0.001f);
            Draw.alpha(0.4f + 0.6f * e.fin());
            Fill.light(e.x, e.y, 10, (10f + type.hitSize / 2) * e.fout(), Tmp.c2.set(Pal.engine).a(fout), Tmp.c1.set(Pal.engine).a(0f));
            for (int i = 0; i < 4; i++) {
                z(Layer.flyingUnit - 1);
                Tmp.v2.trns((i) * 90 + rotation + 45, type.hitSize * scale + 20f);
                float rad = type.hitSize * e.fout();
                float scl = Mathf.absin(Time.time, 2f, type.hitSize / 8f) * e.fout();
                color(type.engineColor == null ? e.color : type.engineColor);
                Fill.circle(e.x + Tmp.v2.x, e.y + Tmp.v2.y, rad * 0.4f + scl);
                color(type.engineColorInner);
                Fill.circle(e.x + Tmp.v2.x, e.y + Tmp.v2.y, rad * 0.2f + scl);
            }

            z(Layer.weather - 1);
            color();
            Draw.alpha(Mathf.curve(e.fin(), 0, 0.1f));
            Draw.rect(type.fullIcon, e.x, e.y, rw, rh, rotation);

            Tmp.v1.trns(225f, fout * 300f);
            z(Layer.flyingUnit + 1);
            color(0, 0, 0, 0.5f * fin);
            Draw.rect(type.fullIcon, e.x + Tmp.v1.x, e.y + Tmp.v1.y, rw, rh, rotation);

            z(Layer.weather - 1);
            color(Color.gray, 0.8f * e.fout());

            reset();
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
            randLenVectors(e.id, e.particles(e.id, (int) (3f * rand.random(1f))), -range * rand.random(0.3f), -60, radius, (x, y) -> {
                color(e.color, e.color.cpy().lerp(Color.red, 0.1f).lerp(Pal.meltdownHit, 0.1f), e.fout());
                float spiralAngle = e.time * 0.6f;
                float spiralRadius = e.finpow() * 25 * rand.random(0.3f, 1f);
                Tmp.v1.trns(e.rotation + spiralAngle * (rand.random(1) > 0.5f ? 1 : -1), spiralRadius);
                Tmp.v2.setToRandomDirection(rand).scl(5f * e.fout());

                Fill.circle(e.x + Tmp.v1.x + Tmp.v2.x, e.y + Tmp.v1.y + Tmp.v2.y, 6f * rand.random(0.6f, 1f) * e.fout(Interp.pow2Out));

                color(Color.black);
                Fill.circle(e.x + Tmp.v1.x + Tmp.v2.x, e.y + Tmp.v1.y + Tmp.v2.y, 3.5f * rand.random(0.6f, 1f) * e.fout(Interp.pow2Out));
                color(e.color, e.color.cpy().lerp(Color.red, 0.1f).lerp(Pal.meltdownHit, 0.1f), e.fout());
                stroke(e.fout(Interp.pow2Out) * 1.5f);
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
    }

}


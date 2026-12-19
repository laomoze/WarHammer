package wh.graphics;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.Rand;
import arc.util.Nullable;
import arc.util.Time;
import arc.util.pooling.Pools;
import mindustry.entities.Effect;
import mindustry.gen.Bullet;
import mindustry.gen.EffectState;
import mindustry.gen.Posc;
import mindustry.gen.Rotc;
import mindustry.world.blocks.RotBlock;
import wh.core.WHSettings;

import java.util.Arrays;

public class TentacleEffect extends Effect{
    private static final Rand rand = new Rand();
    private static final float minGrowth = 0.0001f;

    public int rays = 1;
    public float length = 40f;
    public float width = 8f;
    public float spinSpeed = 0.3f;
    public int minSegments = 8, maxSegments = 12;
    public float minLenMul = 1f, maxLenMul = 1.5f;
    public float minWidthMul = 1f, maxWidthMul = 1.5f;

    public float angleDrag = 0.2f;
    public float angularVelocityInherit = 0.1f;
    public float minAngularVelocity = 2.8f, maxAngularVelocity = 4.8f;
    public float strandDelay = 0.018f;
    public float initialAngleStepMin = 5f, initialAngleStepMax = 11f;
    public float initialAngleJitter = 15f;
    public float orbitSpeedMin = 1f, orbitSpeedMax = 2f;

    public @Nullable Color colorFrom;
    public @Nullable Color colorTo;
    public getTentacleEffect get = effect -> {
    };

    public interface getTentacleEffect{
        void get(TentacleEffect effect);
    }

    public TentacleEffect(float lifetime, float length, float width, int rays, float spinSpeed, Color colorFrom, Color colorTo){
        this.lifetime = lifetime;
        this.length = length;
        this.width = width;
        this.rays = Math.max(1, rays);
        this.spinSpeed = spinSpeed;
        this.colorFrom = colorFrom;
        this.colorTo = colorTo;
        this.clip = 500 + length * maxLenMul;
    }

    public TentacleEffect layer(float layer){
        this.layer = layer;
        return this;
    }

    public TentacleEffect get(getTentacleEffect get){
        this.get = get;
        return this;
    }

    @Override
    protected void add(float x, float y, float rotation, Color color, Object data){
        if(!WHSettings.effectEnabled()) return;

        TentacleState entity = Pools.obtain(TentacleState.class, TentacleState::new);
        entity.effect = this;
        entity.rotation = baseRotation + rotation;
        entity.lifetime = lifetime;
        entity.set(x, y);
        entity.color.set(color);
        entity.data = entity;
        entity.source = data;
        if (followParent && data instanceof Posc parent) {
            entity.parent = parent;
            entity.rotWithParent = rotWithParent && (parent instanceof Rotc || parent instanceof RotBlock);
        }

        get.get(this);
        entity.startRotation = entity.sourceRotation();
        entity.count = Math.max(1, rays);
        if (entity.strands.length < entity.count) {
            entity.strands = Arrays.copyOf(entity.strands, entity.count);
        }

        for (int i = 0; i < entity.count; i++) {
            rand.setSeed(entity.id + i * 131L);
            StrandState strand = entity.strands[i];
            if (strand == null) strand = entity.strands[i] = new StrandState();

            int segments = Math.max(1, rand.random(minSegments, maxSegments));
            strand.segments = segments;
            if (strand.angles == null || strand.angles.length < segments) {
                strand.angles = new float[segments];
                strand.speeds = new float[segments];
                strand.edges = new float[(segments + 1) * 4];
            }
            strand.segmentLength = length * rand.random(minLenMul, maxLenMul) / segments;
            strand.rootWidth = width * rand.random(minWidthMul, maxWidthMul);
            strand.halfWidth = 0f;
            float root = entity.rotation + rand.random(-30f, 30f) + rand.random(0f, 360f);
            float step = rand.random(initialAngleStepMin, initialAngleStepMax);
            float speed = rand.random(minAngularVelocity, maxAngularVelocity);
            int sign = rand.random(0, 1) == 0 ? 1 : -1;
            int orbitSign = rand.random(0, 1) == 0 ? 1 : -1;
            strand.orbitSpeed = rand.random(orbitSpeedMin, orbitSpeedMax) * orbitSign;

            for (int j = 0; j < segments; j++) {
                float jitter = j == 0 ? 0f : rand.random(-initialAngleJitter, initialAngleJitter);
                strand.angles[j] = root + sign * step * j + jitter;
                strand.speeds[j] = speed * sign * (j == 0 ? 1f : -(j + 1f) / segments);
            }
        }

        entity.add();
    }

    @Override
    public void render(EffectContainer effect) {
        if (!WHSettings.effectEnabled() || !(effect.data instanceof TentacleState entity)) return;

        Draw.color(colorFrom == null ? effect.color : colorFrom,
                colorTo == null ? effect.color : colorTo, effect.fin());
        for (int i = 0; i < entity.count; i++) {
            StrandState strand = entity.strands[i];
            if (strand.halfWidth <= minGrowth) continue;

            float[] edge = strand.edges;
            for (int j = 0; j < strand.segments * 4; j += 4) {
                Fill.quad(edge[j], edge[j + 1], edge[j + 2], edge[j + 3],
                        edge[j + 6], edge[j + 7], edge[j + 4], edge[j + 5]);
            }
            Fill.circle(effect.x, effect.y, strand.halfWidth);
        }
    }

    private static class StrandState{
        int segments;
        float[] angles, speeds, edges;
        float segmentLength, rootWidth, halfWidth, orbitSpeed;
    }

    private static class TentacleState extends EffectState {
        Object source;
        float startRotation;
        int count;
        StrandState[] strands = new StrandState[1];

        float sourceRotation() {
            if (source instanceof Rotc rot) return rot.rotation();
            if (source instanceof RotBlock block) return block.buildRotation();
            if (source instanceof Bullet bullet) return bullet.rotation();
            return rotation;
        }

        @Override
        public void reset() {
            super.reset();
            source = null;
        }

        @Override
        public void update() {
            super.update();
            if (!isAdded() || !WHSettings.effectEnabled()) return;

            TentacleEffect tentacle = (TentacleEffect) effect;
            float fin = fin();
            float fade = Interp.pow2Out.apply(1f - fin) * Mathf.curve(fin, 0f, 0.1f);
            float rotationOffset = sourceRotation() - startRotation;
            float delta = Time.delta;
            float drag = Mathf.clamp(tentacle.angleDrag);
            float damping = Mathf.pow(1f - drag, delta);
            float delay = tentacle.strandDelay * tentacle.spinSpeed;
            // 大步长下也按衰减后的时间传递角速度。
            float transfer = tentacle.angularVelocityInherit * (drag > 0f ? (1f - damping) / drag : delta);
            float turn = fade * delta;

            for (int i = 0; i < count; i++) {
                StrandState strand = strands[i];
                float growth = Mathf.clamp(fade - i * delay);
                strand.halfWidth = growth > minGrowth ? strand.rootWidth * fade * 0.5f : 0f;
                if (strand.halfWidth <= minGrowth) continue;

                float orbit = strand.orbitSpeed * tentacle.spinSpeed * turn;
                float step = strand.segmentLength * growth;
                float widthStep = strand.halfWidth / strand.segments;
                float px = x, py = y, head = 0f, previousSpeed = 0f;
                float[] edge = strand.edges;
                for (int j = 0; j < strand.segments; j++) {
                    float speed = strand.speeds[j];
                    float velocity = speed + previousSpeed * transfer;
                    previousSpeed = speed;
                    strand.speeds[j] = velocity * damping;
                    strand.angles[j] += velocity * turn + orbit;
                    if (j == 0) head = strand.angles[0];

                    float angle = Mathf.lerp(head, strand.angles[j], fade) + rotationOffset;
                    float cos = Mathf.cosDeg(angle), sin = Mathf.sinDeg(angle);
                    if (j == 0) {
                        edge[0] = x + sin * strand.halfWidth;
                        edge[1] = y - cos * strand.halfWidth;
                        edge[2] = x - sin * strand.halfWidth;
                        edge[3] = y + cos * strand.halfWidth;
                    }

                    px += cos * step;
                    py += sin * step;
                    float half = (strand.segments - j - 1) * widthStep;
                    int index = (j + 1) * 4;
                    edge[index] = px + sin * half;
                    edge[index + 1] = py - cos * half;
                    edge[index + 2] = px - sin * half;
                    edge[index + 3] = py + cos * half;
                }
            }
        }
    }
}

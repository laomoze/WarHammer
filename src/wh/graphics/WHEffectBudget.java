package wh.graphics;

import arc.math.Mathf;
import arc.math.geom.Point2;
import arc.struct.IntIntMap;
import mindustry.Vars;

import java.util.Arrays;

/**
 * Global per-frame budget for dense effects.
 *
 * <p>Particle requests are registered explicitly by visible effect renderers.
 * No entity groups are scanned.</p>
 */
public final class WHEffectBudget {
    public enum Kind {
        /**
         * Must remain visible, e.g. impact waves and important beams.
         */
        CORE(1f, true, 0),
        PARTICLE(1f, false, 0),
        TRAIL(1.25f, false, 5),
        FLARE(1.5f, false, 0),
        RING(2f, false, 0),
        SPARK(1f, false, 20),
        SMOKE(1f, false, 8),
        EXPLOSION(1f, false, 5);

        final float cost;
        final boolean mandatory;
        private final int limit;
        private final IntIntMap active;

        Kind(float cost, boolean mandatory, int limit) {
            this.cost = cost;
            this.mandatory = mandatory;
            this.limit = limit;
            active = limit > 0 ? new IntIntMap() : null;
        }

        public boolean tryAdd(int cell) {
            if (active == null) return true;
            int count = active.get(cell);
            if (count >= limit) return false;
            active.put(cell, count + 1);
            return true;
        }

        public void release(int cell) {
            if (active == null) return;
            int previous = active.increment(cell, -1);
            if (previous <= 1) active.remove(cell);
        }
    }

    /**
     * Particle request load at which the per-frame detail multiplier starts falling.
     */
    public static float targetParticlesPerFrame = 3000;
    /**
     * Lowest detail multiplier allowed when requests exceed the target.
     */
    public static float minParticleScale = 0.1f;
    /**
     * 每帧装饰泛光的总额度，核心光源始终保留。
     */
    public static float maxEffectLoadPerFrame = 400;
    private static float particleLoad;
    private static float particleScale = 1f;
    private static float particleLoadEstimate;
    private static float bloomLoad;
    private static float bloomLimit;
    private static float bloomRemaining;
    private static final float[] bloomProgress = new float[Kind.values().length];
    private static boolean frameReady;

    private WHEffectBudget() {
    }

    // 按出生点划分 8×8 格区域，移动或缩放镜头不改变归属。
    public static int cell(float x, float y) {
        float size = Vars.tilesize * 8f;
        return Point2.pack(Mathf.floor(x / size), Mathf.floor(y / size));
    }

    private static float zoomScale() {
        return Vars.renderer == null ? 1f : Mathf.clamp(Vars.renderer.getDisplayScale() / 4f, 0.25f, 1f);
    }

    /**
     * Starts a simulation/update pass and chooses the scale for new effects.
     */
    public static void beginUpdate() {
        float target = Math.max(1f, targetParticlesPerFrame);
        float minimum = Math.max(0.1f, Math.min(1f, minParticleScale));
        particleLoadEstimate = particleLoadEstimate * 0.65f + particleLoad * 0.35f;
        particleScale = Math.max(minimum, zoomScale() * target / Math.max(target, particleLoadEstimate));
        particleLoad = 0f;
        frameReady = true;
    }

    /**
     * Starts the Bloom draw pass; particle scales are already fixed per effect.
     */
    public static void beginRender() {
        bloomLoad = 0f;
        frameReady = true;
    }

    /**
     * Returns the particle count for an effect's fixed spawn-time scale.
     */
    public static int particles(long seed, int requested, Kind kind, float scale) {
        if (requested <= 0 || kind == null || Vars.headless) return 0;
        if (!frameReady || kind.mandatory) return requested;
        particleLoad += requested * kind.cost;
        if (scale >= 1f) return requested;
        if (scale <= 0f) return 0;

        // 只有不足一个粒子的余量才需要按种子取舍。
        float scaled = requested * scale;
        int allowed = (int) scaled;
        float fraction = scaled - allowed;
        if (fraction > 0f && stableFraction(seed) < fraction) allowed++;
        return Math.min(requested, allowed);
    }

    private static float stableFraction(long seed) {
        seed ^= seed >>> 33;
        seed *= 0xff51afd7ed558ccdL;
        seed ^= seed >>> 33;
        seed *= 0xc4ceb9fe1a85ec53L;
        seed ^= seed >>> 33;
        return (seed >>> 40) * (1f / 16777216f);
    }

    static void addBloom(Kind kind) {
        if (!kind.mandatory) bloomLoad += kind.cost;
    }

    static boolean limitBloom() {
        bloomLimit = Math.max(0f, maxEffectLoadPerFrame) * zoomScale();
        bloomRemaining = bloomLimit;
        if (bloomLoad <= bloomRemaining) return false;
        Arrays.fill(bloomProgress, bloomLoad * 0.5f);
        return true;
    }

    static boolean keepBloom(Kind kind) {
        if (kind.mandatory) return true;
        if (bloomRemaining < kind.cost) return false;

        // 各类按同一比例均匀抽取，避免排在后面的特效全部消失。
        int index = kind.ordinal();
        bloomProgress[index] += bloomLimit;
        if (bloomProgress[index] < bloomLoad) return false;
        bloomProgress[index] -= bloomLoad;
        bloomRemaining -= kind.cost;
        return true;
    }

    public static float particleLoad() {
        return particleLoad;
    }

    public static float particleScale() {
        return particleScale;
    }

    static float spawnScale() {
        return particleScale;
    }

}

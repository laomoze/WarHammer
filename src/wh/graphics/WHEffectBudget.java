package wh.graphics;

import mindustry.Vars;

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
        CORE(1f, true),
        PARTICLE(1f, false),
        TRAIL(1.25f, false),
        FLARE(1.5f, false),
        RING(2f, false);

        final float cost;
        final boolean mandatory;

        Kind(float cost, boolean mandatory) {
            this.cost = cost;
            this.mandatory = mandatory;
        }
    }

    /**
     * Particle request load at which the per-frame detail multiplier starts falling.
     */
    public static float targetParticlesPerFrame = 2000;
    /**
     * Lowest detail multiplier allowed when requests exceed the target.
     */
    public static float minParticleScale = 0.1f;
    /**
     * Weighted per-frame Bloom source target; flares and rings consume more.
     */
    public static float maxEffectLoadPerFrame = 500;
    /**
     * Decorative Bloom sources retain this minimum strength under saturation.
     */
    public static float minBloomScale = 0.35f;
    private static float particleLoad;
    private static float particleScale = 1f;
    private static float particleLoadEstimate;
    private static float bloomLoad;
    private static float bloomScaleValue = 1f;
    private static float bloomLoadEstimate;
    private static boolean frameReady;

    private WHEffectBudget() {
    }

    /**
     * Starts a simulation/update pass and chooses the scale for new effects.
     */
    public static void beginUpdate() {
        float target = Math.max(1f, targetParticlesPerFrame);
        float minimum = Math.max(0.1f, Math.min(1f, minParticleScale));
        particleLoadEstimate = particleLoadEstimate * 0.65f + particleLoad * 0.35f;
        particleScale = Math.max(minimum, Math.min(1f, target / Math.max(target, particleLoadEstimate)));
        particleLoad = 0f;
        frameReady = true;
    }

    /**
     * Starts the Bloom draw pass; particle scales are already fixed per effect.
     */
    public static void beginRender() {
        float bloomTarget = Math.max(1f, maxEffectLoadPerFrame);
        float bloomMinimum = Math.max(0.1f, Math.min(1f, minBloomScale));
        bloomLoadEstimate = bloomLoadEstimate * 0.65f + bloomLoad * 0.35f;
        bloomScaleValue = Math.max(bloomMinimum, Math.min(1f, bloomTarget / Math.max(bloomTarget, bloomLoadEstimate)));
        bloomLoad = 0f;
        frameReady = true;
    }

    /**
     * Returns the particle count for an effect's fixed spawn-time scale.
     */
    public static int particles(long seed, int requested, Kind kind, float scale) {
        if (requested <= 0 || kind == null || Vars.headless) return 0;
        if (!frameReady || kind.mandatory) return requested;
        int allowed = scaledCount(seed, requested, scale);
        particleLoad += requested * kind.cost;
        return Math.min(requested, Math.max(0, allowed));
    }

    private static float stableFraction(long seed) {
        seed ^= seed >>> 33;
        seed *= 0xff51afd7ed558ccdL;
        seed ^= seed >>> 33;
        seed *= 0xc4ceb9fe1a85ec53L;
        seed ^= seed >>> 33;
        return (seed >>> 40) * (1f / 16777216f);
    }

    private static int scaledCount(long seed, int requested, float scale) {
        float scaled = requested * Math.max(0f, Math.min(1f, scale));
        int allowed = (int) scaled;
        if (stableFraction(seed) < scaled - allowed) allowed++;
        return Math.min(requested, Math.max(0, allowed));
    }

    /**
     * Returns a Bloom multiplier for a source. This is separate from the
     * EffectState budget because one Effect may submit several light sources.
     */
    public static float bloomScale(float load, Kind kind) {
        if (kind == null || !frameReady) return 1f;
        if (kind.mandatory) {
            bloomLoad += Math.max(0f, load) * kind.cost;
            return 1f;
        }
        bloomLoad += Math.max(0f, load) * kind.cost;
        return bloomScaleValue;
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

package wh.graphics;

import arc.func.Cons;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.util.pooling.Pools;
import mindustry.entities.Effect;
import mindustry.gen.EffectState;
import mindustry.gen.Posc;

/**
 * Effect that assigns a priority to particles drawn by its renderer.
 */
public class WHEffect extends Effect {
    public WHEffectBudget.Kind budgetKind = WHEffectBudget.Kind.PARTICLE;
    private final Cons<? super WHContainer> whRenderer;

    public WHEffect(float life, float clipSize, Cons<? super WHContainer> renderer) {
        super(life, clipSize, e -> {
        });
        whRenderer = renderer;
    }

    public WHEffect(float life, Cons<? super WHContainer> renderer) {
        this(life, 50f, renderer);
    }

    public WHEffect() {
        super();
        whRenderer = e -> {
        };
    }

    @Override
    protected void add(float x, float y, float rotation, Color color, Object data) {
        int cell = WHEffectBudget.cell(x, y);
        if (!budgetKind.tryAdd(cell)) return;

        WHEffectState entity = WHEffectState.create();
        entity.cell = cell;
        entity.effect = this;
        entity.rotation = baseRotation + rotation;
        entity.particleScale = WHEffectBudget.spawnScale();
        entity.particleKind = budgetKind;
        entity.data = data;
        entity.lifetime = lifetime;
        entity.set(x, y);
        entity.color.set(color);
        if (followParent && data instanceof Posc parent) {
            entity.parent = parent;
            entity.rotWithParent = rotWithParent;
        }
        entity.add();
    }

    public WHEffect budget(WHEffectBudget.Kind kind) {
        budgetKind = kind == null ? WHEffectBudget.Kind.PARTICLE : kind;
        return this;
    }

    @Override
    public void render(EffectContainer container) {
        WHContainer effectContainer = new WHContainer();
        effectContainer.set(container.id, container.color, container.time, container.lifetime,
                container.rotation, container.x, container.y, container.data);
        effectContainer.particleKind = budgetKind;
        whRenderer.get(effectContainer);
        container.lifetime = effectContainer.lifetime;
    }

    public static class WHEffectState extends EffectState {
        private int cell;
        float particleScale;
        WHEffectBudget.Kind particleKind;
        private final WHContainer container = new WHContainer();

        public static WHEffectState create() {
            return Pools.obtain(WHEffectState.class, WHEffectState::new);
        }

        @Override
        public void reset() {
            if (particleKind != null) particleKind.release(cell);
            particleKind = null;
            super.reset();
        }

        @Override
        public void draw() {
            if (!(effect instanceof WHEffect whEffect)) {
                super.draw();
                return;
            }
            container.set(id, color, time, lifetime, rotation, x, y, data);
            container.particleScale = particleScale;
            container.particleKind = particleKind;
            Draw.z(whEffect.layer);
            Draw.reset();
            try {
                whEffect.whRenderer.get(container);
                lifetime = container.lifetime;
            } finally {
                Draw.reset();
            }
        }
    }

    public static class WHContainer extends EffectContainer {
        private float particleScale = 1f;
        private WHEffectBudget.Kind particleKind = WHEffectBudget.Kind.PARTICLE;

        public int particles(long seed, int amount) {
            return WHEffectBudget.particles(seed, amount, particleKind, particleScale);
        }
    }
}

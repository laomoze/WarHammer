package wh.graphics.trail;

import arc.Core;
import arc.func.Cons2;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.util.Nullable;
import arc.util.Tmp;
import arc.util.pooling.Pool;
import arc.util.pooling.Pools;
import mindustry.Vars;
import mindustry.entities.Effect;
import mindustry.gen.Bullet;
import mindustry.gen.EffectState;
import mindustry.gen.Posc;
import mindustry.gen.Rotc;
import mindustry.world.blocks.RotBlock;
import wh.core.WHSettings;
import wh.graphics.WHEffectBloom;
import wh.graphics.WHEffectBudget;
import wh.graphics.WHFill;
import wh.util.WHUtils;
import wh.util.struct.FloatSeqF;
import wh.util.struct.Vec2Seq;

public class TrailEffect extends Effect {
    /**
     * How many trails to create.
     */
    public int amount = 10;
    /**
     * How many points long each trail is.
     */
    public int length = 10;
    /**
     * Radius of the trail.
     */
    public float width = 1;
    public float bloomIntensity = 0.3f;

    public @Nullable Color colorFrom;
    /**
     * If null, uses effect color.
     */
    public @Nullable Color colorTo;

    public Interp ColorInterp = Interp.linear;

    /**
     * Custom trail movement function
     */
    public TrailUpdater trailUpdater = (e, trail, x, y, width, length, index) -> {
    };

    public Boolean drawTri = false;
    public boolean defaultDraw = true;
    private WHEffectBudget.Kind budgetKind = WHEffectBudget.Kind.PARTICLE;
    private @Nullable Cons2<EffectContainer, CTrail> trailDrawer;

    // CTrail 会读取当前特效的 drawTri，不能跨特效共用。
    private final Pool<TrailData> trailPool = new Pool<TrailData>(2, 16) {
        @Override
        protected TrailData newObject() {
            return new TrailData();
        }
    };

    public TrailEffect(float lifetime, float clipSize) {
        this.lifetime = lifetime;
        this.clip = clipSize;
    }


    public TrailEffect(float lifetime, float clipSize, int amount) {
        this(lifetime, clipSize);
        this.amount = amount;
    }


    public TrailEffect(float lifetime, float clipSize, int amount, int length, float width) {
        this(lifetime, clipSize, amount);
        this.length = length;
        this.width = width;
        this.colorFrom = null;
        this.colorTo = null;
    }

    public TrailEffect(float lifetime, float clipSize, Color colorFrom, Color colorTo, int amount, int length, float width) {
        this(lifetime, clipSize, amount);
        this.length = length;
        this.width = width;
        this.colorFrom = colorFrom;
        this.colorTo = colorTo;
    }

    public TrailEffect trailUpdater(TrailUpdater updater) {
        this.trailUpdater = updater;
        return this;
    }

    public TrailEffect budget(WHEffectBudget.Kind kind) {
        budgetKind = kind == null ? WHEffectBudget.Kind.PARTICLE : kind;
        return this;
    }

    public TrailEffect layer(float l) {
        layer = l;
        return this;
    }

    public TrailEffect startDelay(float d) {
        startDelay = d;
        return this;
    }

    public TrailEffect colorInterp(Interp e) {
        ColorInterp = e;
        return this;
    }

    public TrailEffect drawTri(boolean b) {
        drawTri = b;
        return this;
    }

    /**
     * 关闭默认绘制时仍然保留泛光。
     */
    public TrailEffect defaultDraw(boolean enabled) {
        defaultDraw = enabled;
        return this;
    }

    public TrailEffect trailDrawer(Cons2<EffectContainer, CTrail> drawer) {
        trailDrawer = drawer;
        return defaultDraw(false);
    }

    protected void updateTrails(TrailEffectState state) {
        if (!WHSettings.effectEnabled()) return;
        if (length <= 0 || width <= 0) return;
        if (!(state.data instanceof TrailData data)) return;

        if (data.manualBulletFollow) updateBulletFollow(state, data);
        if (state.fout() <= 0.025f) {
            for (CTrail trail : data.trails) trail.clear();
            return;
        }

        float trailWidth = Mathf.curve(state.fin(), 0f, 0.1f) * width;
        data.container.set(state.id, state.color, state.time, state.lifetime, state.rotation, state.x, state.y, data.sourceData);
        for (int i = 0; i < data.trails.length; i++) {
            trailUpdater.update(data.container, data.trails[i], state.x, state.y, trailWidth, length, i);
        }
    }

    @Override
    public void render(EffectContainer e) {
        if (!WHSettings.effectEnabled()) return;
        if (length <= 0 || width <= 0) return;
        if (!(e.data instanceof TrailData data)) return;

        float l = e.fin(ColorInterp);
        if (colorFrom != null || colorTo != null) {
            Tmp.c1.set(colorFrom == null ? e.color : colorFrom).lerp(colorTo == null ? e.color : colorTo, l);
        } else {
            Tmp.c1.set(e.color);
        }

        float bloom = bloomIntensity * e.fout();
        for (CTrail trail : data.trails) {
            WHEffectBloom.trail(trail, e.x, e.y, clip, width, Tmp.c1, bloom);
            if (defaultDraw) {
                trail.draw(Tmp.c1, width);
                trail.drawCap(Tmp.c1, width);
            }
        }

        if (!defaultDraw && trailDrawer != null) {
            data.container.set(e.id, e.color, e.time, e.lifetime, e.rotation, e.x, e.y, data.sourceData);
            for (CTrail trail : data.trails) trailDrawer.get(data.container, trail);
        }
    }

    public interface TrailUpdater {
        void update(EffectContainer e, CTrail trail, float x, float y, float width, float length, int index);
    }

    @Override
    protected void add(float x, float y, float rotation, Color color, Object data) {
        if (!WHSettings.effectEnabled()) return;
        int cell = WHEffectBudget.cell(x, y);
        if (!budgetKind.tryAdd(cell)) return;

        TrailEffectState entity = TrailEffectState.create();
        entity.effect = this;
        entity.rotation = baseRotation + rotation;
        entity.lifetime = lifetime;
        entity.set(x, y);
        entity.color.set(color);

        TrailData trailData = trailPool.obtain();
        trailData.cell = cell;
        trailData.kind = budgetKind;
        if (trailData.trails == null || trailData.trails.length != amount) {
            trailData.trails = new CTrail[amount];
            for (int i = 0; i < amount; i++) trailData.trails[i] = new CTrail(length);
        } else {
            for (CTrail trail : trailData.trails) trail.length = length;
        }
        trailData.sourceData = data;
        entity.data = trailData;

        if (followParent && data instanceof Bullet bullet) {
            trailData.manualBulletFollow = true;
            trailData.sourceEntityId = bullet.id;
            entity.offsetX = x - bullet.x;
            entity.offsetY = y - bullet.y;
            entity.rotWithParent = rotWithParent;
            if (rotWithParent) {
                float sourceRot = bullet.rotation();
                entity.offsetPos = -sourceRot;
                entity.offsetRot = entity.rotation - sourceRot;
            }
        } else if (followParent && data instanceof Posc parent) {
            entity.parent = parent;
            entity.rotWithParent = rotWithParent && (parent instanceof Rotc || parent instanceof RotBlock);
        }
        entity.add();
    }

    private void updateBulletFollow(TrailEffectState state, TrailData data) {
        // 子弹被回收后可能换了 ID，拖尾应停在原地。
        if (!(data.sourceData instanceof Bullet bullet) || !bullet.isAdded() || bullet.id != data.sourceEntityId)
            return;
        if (state.rotWithParent) {
            float sourceRot = bullet.rotation();
            state.x = bullet.x + Angles.trnsx(sourceRot + state.offsetPos, state.offsetX, state.offsetY);
            state.y = bullet.y + Angles.trnsy(sourceRot + state.offsetPos, state.offsetX, state.offsetY);
            state.rotation = sourceRot + state.offsetRot;
        } else {
            state.x = bullet.x + state.offsetX;
            state.y = bullet.y + state.offsetY;
        }
    }

    private static class TrailData implements Pool.Poolable {
        int cell;
        WHEffectBudget.Kind kind;
        CTrail[] trails;
        final EffectContainer container = new EffectContainer();
        Object sourceData;
        boolean manualBulletFollow;
        int sourceEntityId;

        @Override
        public void reset() {
            kind.release(cell);
            sourceData = null;
            container.data = null;
            container.color = null;
            manualBulletFollow = false;
            sourceEntityId = -1;
            for (CTrail trail : trails) trail.reset();
        }
    }

    public static class TrailEffectState extends EffectState {
        public static TrailEffectState create() {
            return Pools.obtain(TrailEffectState.class, TrailEffectState::new);
        }

        @Override
        public void reset() {
            // 等引擎回收实体后再还给池，同帧的泛光还会用到拖尾。
            if (effect instanceof TrailEffect trail && data instanceof TrailData trailData) {
                trail.trailPool.free(trailData);
            }
            super.reset();
        }

        @Override
        public void update() {
            super.update();
            if (effect instanceof TrailEffect trail && isAdded()) {
                trail.updateTrails(this);
            }
        }
    }

    public class CTrail extends TrailF {
        public float lastZ = 0f;
        public float drawWidth;
        public float angleOffset, lengthScale = -1f, heightScale;
        public @Nullable Vec2Seq path;
        public float travel;
        public float bloomWidth;
        private FloatSeqF vertices;
        private int cachedCount;
        private float cachedWidth, cachedZ, cameraX, cameraY, cameraScale;
        private float capX, capY, capAngle, capScale;

        public CTrail(int length) {
            super(length, 4);
        }

        private void reset() {
            clear();
            lastX = lastY = lastAngle = -1f;
            lastZ = lastW = counter = drawWidth = bloomWidth = 0f;
            capScale = 0f;
            cachedCount = 0;
            angleOffset = heightScale = travel = 0f;
            lengthScale = -1f;
            if (path != null) path.coordinates().clear();
        }

        @Override
        public CTrail copy() {
            CTrail out = new CTrail(length);
            out.queue.set(queue);
            out.lastX = lastX;
            out.lastY = lastY;
            out.lastZ = lastZ;
            out.lastW = lastW;
            out.lastAngle = lastAngle;
            out.counter = counter;
            return out;
        }

        @Override
        public void update(float x, float y, float width) {
            update(x, y, 0f, width);
        }

        public void update(float x, float y, float z, float width) {
            cachedCount = 0;
            capScale = 0f;
            int count = updateCount();
            if (count > 0) {
                if (count == 1 || lastX == -1f) {
                    queue.add(x, y, z, width);
                } else {
                    for (int i = 0; i < count; i++) {
                        float f = (i + 1f) / count;
                        queue.add(
                                Mathf.lerp(lastX, x, f),
                                Mathf.lerp(lastY, y, f),
                                Mathf.lerp(lastZ, z, f),
                                Mathf.lerp(lastW, width, f)
                        );
                    }
                }
            }

            if (lastX != -1f && lastY != -1f) {
                float dx = x - lastX, dy = y - lastY;
                if (dx * dx + dy * dy > 0.0001f) {
                    lastAngle = Mathf.atan2(dy, dx);
                }
            }

            lastX = x;
            lastY = y;
            lastZ = z;
            lastW = width;
        }


        @Override
        public void draw(Color color, float width) {
            int count = size();
            if (count < 2) return;

            Draw.color(color);
            Vec2 camera = Core.camera.position;
            float displayScale = Vars.renderer == null ? 4f : Vars.renderer.getDisplayScale();
            float scale = displayScale / 50f;
            // 泛光只换颜色，直接重用普通绘制算好的四边形。
            if (cachedCount == count && cachedWidth == width && cachedZ == lastZ &&
                    cameraX == camera.x && cameraY == camera.y && cameraScale == scale) {
                float[] coords = vertices.items;
                for (int i = 0; i < vertices.size; i += 8) {
                    Fill.quad(coords[i], coords[i + 1], coords[i + 2], coords[i + 3],
                            coords[i + 4], coords[i + 5], coords[i + 6], coords[i + 7]);
                }
                Draw.reset();
                return;
            }
            cachedCount = 0;
            capScale = 0f;
            boolean cache = bloomWidth > 0f && width == bloomWidth;
            if (cache) {
                if (vertices == null) vertices = new FloatSeqF((length + 1) * 8);
                vertices.clear();
                cachedCount = count;
                cachedWidth = width;
                cachedZ = lastZ;
                cameraX = camera.x;
                cameraY = camera.y;
                cameraScale = scale;
            }
            float[] items = points.items;
            float lastAngle = this.lastAngle;
            float step = 1f / count;
            float cx = 0f, cy = 0f;
            boolean connected = false;
            int start = queue.index(0);
            float w2 = items[start + 3];
            Tmp.v2.set(items[start], items[start + 1]);
            if (items[start + 2] > 0f) WHUtils.getParallaxFrom(Tmp.v2, camera, items[start + 2] / 32f, scale);

            for (int i = 0; i < count; i++) {
                // 上一段的终点就是这一段的起点，只投影新点。
                Tmp.v1.set(Tmp.v2);
                float w1 = w2;
                float height;
                if (i + 1 < count) {
                    int end = queue.index(i + 1);
                    Tmp.v2.set(items[end], items[end + 1]);
                    height = items[end + 2];
                    w2 = items[end + 3];
                } else {
                    Tmp.v2.set(lastX, lastY);
                    height = lastZ;
                    w2 = lastW;
                }
                if (height > 0f) WHUtils.getParallaxFrom(Tmp.v2, camera, height / 32f, scale);
                if (w1 <= 0.001f || w2 <= 0.001f || Tmp.v1.dst2(Tmp.v2) < 0.025f) {
                    connected = false;
                    continue;
                }

                if (!connected && i > 0) {
                    float startRadius = i * step * w1 * width;
                    cx = Mathf.sin(lastAngle) * startRadius;
                    cy = Mathf.cos(lastAngle) * startRadius;
                }
                lastAngle = -Angles.angleRad(Tmp.v1.x, Tmp.v1.y, Tmp.v2.x, Tmp.v2.y);
                // 只记实际画出的终点，跳过的短段不移动端帽。
                capX = Tmp.v2.x;
                capY = Tmp.v2.y;
                capAngle = -lastAngle;
                capScale = (i + 1f) * step * w2;
                float radius = capScale * width;
                float nx = Mathf.sin(lastAngle) * radius, ny = Mathf.cos(lastAngle) * radius;
                float x1 = Tmp.v1.x - cx, y1 = Tmp.v1.y - cy;
                float x2 = Tmp.v1.x + cx, y2 = Tmp.v1.y + cy;
                float x3 = Tmp.v2.x + nx, y3 = Tmp.v2.y + ny;
                float x4 = Tmp.v2.x - nx, y4 = Tmp.v2.y - ny;
                Fill.quad(x1, y1, x2, y2, x3, y3, x4, y4);
                if (cache) {
                    vertices.add(x1, y1, x2, y2);
                    vertices.add(x3, y3, x4, y4);
                }
                cx = nx;
                cy = ny;
                connected = true;
            }
            Draw.reset();
        }

        @Override
        public void drawCap(Color color, float width) {
            float radius = capScale * width;
            if (size() < 2 || radius <= 0f) return;

            Draw.color(color);
            if (!drawTri) {
                Fill.circle(capX, capY, radius);
            } else {
                float angle = capAngle * Mathf.radDeg;
                WHFill.tri(capX, capY, radius, radius * 4.2f, angle);
                WHFill.tri(capX, capY, radius, radius, angle + 180f);
            }

            Draw.reset();
        }

    }
}

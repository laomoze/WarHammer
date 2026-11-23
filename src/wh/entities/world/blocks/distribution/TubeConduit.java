package wh.entities.world.blocks.distribution;

import arc.Core;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.math.geom.Geometry;
import arc.math.geom.Point2;
import arc.util.Eachable;
import arc.util.Tmp;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.entities.TargetPriority;
import mindustry.entities.units.BuildPlan;
import mindustry.gen.Building;
import mindustry.graphics.BuildingCacheLayer;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.type.Liquid;
import mindustry.world.Tile;
import mindustry.world.blocks.liquid.Conduit;
import wh.util.WHUtils;

import static mindustry.Vars.renderer;
import static mindustry.type.Liquid.animationFrames;

public class TubeConduit extends Conduit {
    static final float rotatePad = 6, hpad = rotatePad / 2f / 4f;
    static final float[][] rotateOffsets = {{hpad, hpad}, {-hpad, hpad}, {-hpad, -hpad}, {hpad, -hpad}};

    public TubeConduit(String name) {
        super(name);
        rotate = true;
        solid = false;
        floating = true;
        underBullets = true;
        conveyorPlacement = true;
        noUpdateDisabled = true;
        canOverdrive = false;
        noSideBlend = true;
        priority = TargetPriority.transport;
        botColor = Color.valueOf("393A40ff");

        drawCached = false;
        drawDynamic = true;
        buildingCacheLayer = BuildingCacheLayer.normal;
    }

    static final byte[][] tileMap = {
            {},
            {0, 2}, {1, 3}, {0, 1},
            {0, 2}, {0, 2}, {1, 2},
            {0, 1, 2}, {1, 3}, {0, 3},
            {1, 3}, {0, 1, 3}, {2, 3},
            {0, 2, 3}, {1, 2, 3}, {0, 1, 2, 3}
    };

    public TextureRegion[][] topRegion;
    public TextureRegion[] capRegion;
    public TextureRegion editorRegion;
    public TextureRegion coverRegion;
    public TextureRegion[] arrowRegion = new TextureRegion[5];
    private TextureRegion[][] bottomSlices;
    private TextureRegion[] connectionTops;
    public float coverLength = 10f;
    public float connectionScale = 1.08f;
    public boolean drawCover = false;
    public boolean drawArrow = false;

    @Override
    public void load() {
        super.load();
        editorRegion = Core.atlas.find(name + "-full");
        coverRegion = Core.atlas.find(name + "-cover");

        topRegion = WHUtils.splitLayers2(name + "-top", 32, 512, 64);
        capRegion = new TextureRegion[]{topRegion[1][0], topRegion[1][1]};

        botRegions = new TextureRegion[5];
        for (int i = 0; i < 5; i++) {
            botRegions[i] = Core.atlas.find("conduit-bottom-" + i);
        }
        bottomSlices = new TextureRegion[botRegions.length][SliceMode.values().length];
        for (int i = 0; i < botRegions.length; i++) {
            for (SliceMode mode : SliceMode.values()) {
                bottomSlices[i][mode.ordinal()] = mode == SliceMode.none ? botRegions[i] :
                        connectionHalf(botRegions[i], mode == SliceMode.top ? 0 : 2);
            }
        }
        connectionTops = new TextureRegion[4];
        for (int dir = 0; dir < 4; dir++) {
            connectionTops[dir] = connectionHalf(topRegion[0][1 << dir], dir);
        }
        for (int i = 0; i < 5; i++) {
            arrowRegion[i] = Core.atlas.find(name + "-arrow-" + i);
        }

        rotateRegions = new TextureRegion[4][2][animationFrames];

        if (renderer != null) {
            float pad = rotatePad;
            var frames = renderer.getFluidFrames();

            for (int rot = 0; rot < 4; rot++) {
                for (int fluid = 0; fluid < 2; fluid++) {
                    for (int frame = 0; frame < animationFrames; frame++) {
                        TextureRegion base = frames[fluid][frame];
                        TextureRegion result = new TextureRegion();
                        result.set(base);

                        if (rot == 0) {
                            result.setX(result.getX() + pad);
                            result.setHeight(result.height - pad);
                        } else if (rot == 1) {
                            result.setWidth(result.width - pad);
                            result.setHeight(result.height - pad);
                        } else if (rot == 2) {
                            result.setWidth(result.width - pad);
                            result.setY(result.getY() + pad);
                        } else {
                            result.setX(result.getX() + pad);
                            result.setY(result.getY() + pad);
                        }

                        rotateRegions[rot][fluid][frame] = result;
                    }
                }
            }
        }

    }

    // Direction points to the neighbor; keep the half facing back towards this pipe.
    // Set both UV boundaries directly: setX/setY move only one boundary and can collapse a half-region.
    static TextureRegion connectionHalf(TextureRegion source, int direction) {
        TextureRegion half = new TextureRegion(source);
        float midU = (source.u + source.u2) * 0.5f;
        float midV = (source.v + source.v2) * 0.5f;
        switch (direction) {
            case 0:
                half.u2 = midU;
                break;
            case 1:
                half.v = midV;
                break;
            case 2:
                half.u = midU;
                break;
            case 3:
                half.v2 = midV;
                break;
            default:
                throw new IllegalArgumentException("Invalid connection direction: " + direction);
        }
        half.width = (direction & 1) == 0 ? source.width / 2 : source.width;
        half.height = (direction & 1) == 0 ? source.height : source.height / 2;
        return half;
    }

    @Override
    public TextureRegion[] icons() {
        return new TextureRegion[]{editorRegion};
    }

    @Override
    public void drawPlanRegion(BuildPlan plan, Eachable<BuildPlan> list) {
        int[] bits = getTiling(plan, list);

        if (bits == null) return;

        BuildPlan[] directionals = new BuildPlan[4];
        list.each(other -> {
            if (other.breaking || other == plan) return;

            int i = 0;
            for (Point2 point : Geometry.d4) {
                int x = plan.x + point.x, y = plan.y + point.y;
                if (x >= other.x - (other.block.size - 1) / 2 && x <= other.x + (other.block.size / 2) && y >= other.y - (other.block.size - 1) / 2 && y <= other.y + (other.block.size / 2)) {
                    if ((other.block instanceof Conduit ? (plan.rotation == i || (other.rotation + 2) % 4 == i) : !noSideBlend && ((plan.rotation == i && other.block.hasLiquids) || (plan.rotation != i && other.block.outputsLiquid)))) {
                        directionals[i] = other;
                    }
                }
                i++;
            }
        });

        int mask = 1 << plan.rotation;
        for (int rel = 0; rel < 4; rel++) {
            if ((bits[3] & (1 << rel)) != 0) {
                mask |= 1 << Mathf.mod(plan.rotation - rel, 4);
            }
        }
        Draw.rect(topRegion[0][mask], plan.drawx(), plan.drawy(), 0);

        Draw.scl(bits[1], bits[2]);
        Draw.color(botColor);
        Draw.alpha(0.5f);
        Draw.rect(botRegions[bits[0]], plan.drawx(), plan.drawy(), plan.rotation * 90);
        Draw.color();
        if (drawArrow) Draw.rect(arrowRegion[bits[0]], plan.drawx(), plan.drawy(), plan.rotation * 90);
        Draw.scl();

        for (byte i : tileMap[mask]) {
            if (directionals[i] == null || (directionals[i].block instanceof Conduit ? (directionals[i].rotation + 2) % 4 == plan.rotation : ((plan.rotation == i && !directionals[i].block.hasLiquids) || (plan.rotation != i && !directionals[i].block.outputsLiquid)))) {
                int id = i == 0 || i == 3 ? 1 : 0;
                Draw.rect(capRegion[id], plan.drawx(), plan.drawy(), i == 0 || i == 2 ? 0 : -90);
            }
        }
    }


    public class TubeConduitBuild extends ConduitBuild {
        public int tiling = 0;
        private int endMask;

        public boolean shouldDrawCover;

        @Override
        public void drawCached() {
        }

        @Override
        public void created() {
            super.created();
            if (!drawCover) return;
            boolean hasCover = false;
            for (int r = 1; r <= coverLength; r++) {
                Tile other = tile.nearby(Geometry.d4(rotation + 2).x * r, Geometry.d4(rotation + 2).y * r);
                if (other != null && other.build != this && other.build instanceof TubeConduitBuild b && b.rotation == rotation
                        && b.block.name.equals(block.name) && b.shouldDrawCover && !b.backCapped && !b.capped) {
                    float dist = Math.max(Math.abs(b.tileX() - tile.x), Math.abs(b.tileY() - tile.y));
                    if (dist >= coverLength - 0.1f) {
                        shouldDrawCover = true;
                        return;
                    }
                }
            }
            for (int r = 1; r <= coverLength; r++) {
                Tile backCap = tile.nearby(Geometry.d4(rotation + 2).x * r, Geometry.d4(rotation + 2).y * r);
                if (!hasCover && (backCap != null && backCap.build != this && backCap.build instanceof TubeConduitBuild a
                        && a.block.name.equals(block.name) && a.rotation == rotation && (a.capped || a.backCapped || a.blendbits == 1 || a.blendbits == 3))) {
                    float dist = Math.max(Math.abs(a.tileX() - tile.x), Math.abs(a.tileY() - tile.y));
                    if (dist >= coverLength - 0.1f) {
                        hasCover = true;
                    }
                }
            }
            shouldDrawCover = hasCover;
        }

        public boolean valid(int i) {
            Building b = nearby(i);
            return b != null && (b instanceof TubeConduitBuild ?
                    b.front() == this : b.block.hasLiquids || b.block.outputsLiquid);
        }

        public boolean isEnd(int i) {
            Building b = nearby(i);
            return (!valid(i) && (b == null ? null : b.block) != block) || (b instanceof ConduitBuild &&
                    ((b.rotation + 2) % 4 == rotation || (b.front() != this && back() == b)));
        }


        @Override
        public void draw() {
            int r = this.rotation;

            Draw.z(Layer.blockUnder);
            for (int i = 0; i < 4; i++) {
                if ((blending & (1 << i)) != 0) {
                    int dir = Mathf.mod(r - i, 4);
                    float oldConnectionScaleX = Draw.xscl, oldConnectionScaleY = Draw.yscl;
                    Draw.scl(connectionScale, 1f);
                    // dir points towards the neighbor; use the half facing back towards this tile.
                    drawAt(x + Geometry.d4x(dir) * mindustry.Vars.tilesize * 0.75f, y + Geometry.d4y(dir) * mindustry.Vars.tilesize * 0.75f, 0, dir, SliceMode.top, false);
                    Draw.scl(oldConnectionScaleX, oldConnectionScaleY);
                }
            }

            float oldX = Draw.xscl, oldY = Draw.yscl;
            Draw.scl(xscl, yscl);
            Draw.z(Layer.block - 0.1f);
            drawAt(x, y, blendbits, r, SliceMode.none, false);
            Draw.scl(oldX, oldY);

            Draw.color();
            Draw.z(Layer.block - 0.002f);
            for (int i = 0; i < 4; i++) {
                if ((blending & (1 << i)) != 0) {
                    int dir = Mathf.mod(r - i, 4);
                    float connectionX = x + Geometry.d4x(dir) * mindustry.Vars.tilesize * 0.75f;
                    float connectionY = y + Geometry.d4y(dir) * mindustry.Vars.tilesize * 0.75f;
                    float connectionScaleX = Geometry.d4x(dir) == 0 ? 1f : connectionScale;
                    float connectionScaleY = Geometry.d4y(dir) == 0 ? 1f : connectionScale;
                    float oldConnectionScaleX = Draw.xscl, oldConnectionScaleY = Draw.yscl;
                    Draw.scl(connectionScaleX, connectionScaleY);
                    Draw.rect(connectionTops[dir], connectionX, connectionY, 0f);
                    Draw.scl(oldConnectionScaleX, oldConnectionScaleY);
                }
            }
            Draw.color();
            Draw.z(capped || backCapped ? Layer.block - 0.003f : Layer.block + 0.001f);
            float oldTopScaleX = Draw.xscl, oldTopScaleY = Draw.yscl;
            Draw.scl(1.017f, 1.017f);
            Draw.rect(topRegion[0][tiling], x, y, 0);
            Draw.scl(oldTopScaleX, oldTopScaleY);

            if (drawArrow) {
                Draw.z(Layer.block + 0.001f);
                Draw.rect(sliced(arrowRegion[blendbits], SliceMode.none), x, y, rotation * 90f);
            }

            byte[] placementId = tileMap[tiling];
            Draw.scl(1.01f, 1.01f);
            Draw.z(Layer.block + 0.002f);

            if (drawCover && shouldDrawCover && blendbits != 3 && blendbits != 1) {
                for (byte i : placementId) {
                    Draw.rect(coverRegion, x, y, i == 0 || i == 2 ? 0 : -90);
                }
            }
            Draw.scl();

            for (byte i : placementId) {
                if ((endMask & (1 << i)) != 0) {
                    int id = i == 0 || i == 3 ? 1 : 0;
                    Draw.rect(capRegion[id], x, y, i == 0 || i == 2 ? 0 : -90);
                }
            }
            Draw.reset();
        }
        @Override
        protected void drawAt(float x, float y, int bits, int rotation, SliceMode slice, boolean glowing) {
            float angle = rotation * 90f;
            Draw.color(botColor);
            Draw.rect(bottomSlices[bits][slice.ordinal()], x, y, angle);

            if (smoothLiquid < 1f / 255f) return;

            int offset = yscl == -1 ? 3 : 0;

            Liquid liquid = liquids.current();
            int frame = liquid.getAnimationFrame();
            int gas = liquid.gas ? 1 : 0;
            float ox = 0f, oy = 0f;
            int wrapRot = (rotation + offset) % 4;
            TextureRegion liquidr = bits == 1 && padCorners ? rotateRegions[wrapRot][gas][frame] : renderer.fluidFrames[gas][frame];

            if (bits == 1 && padCorners) {
                ox = rotateOffsets[wrapRot][0];
                oy = rotateOffsets[wrapRot][1];
            }

            //the drawing state machine sure was a great design choice with no downsides or hidden behavior!!!
            float sx = Draw.xscl, sy = Draw.yscl;
            Draw.scl(1f, 1f);
            if (slice == SliceMode.none) {
                Drawf.liquid(liquidr, x + ox, y + oy, smoothLiquid, liquid.color.write(Tmp.c1).a(1f));
            } else {
                Drawf.liquid(sliced(liquidr, slice), x + ox, y + oy, smoothLiquid, liquid.color.write(Tmp.c1).a(1f), angle);
            }
            Draw.scl(sx, sy);

            /* Draw.rect(topRegion[0][tiling], x, y, 0);*/
        }

        private int liquidBuildingBlendMask(int connected) {
            int result = 0;
            for (int rel = 0; rel < 4; rel++) {
                int realDir = Mathf.mod(rotation - rel, 4);
                Building other = nearby(realDir);
                if (other != null && other.team == team && other.block.hasLiquids &&
                        (!other.block.squareSprite || (!(other.block instanceof Conduit) &&
                                (rel == 0 || (connected & (1 << rel)) != 0)))) {
                    result |= 1 << rel;
                }
            }
            return result;
        }

        @Override
        public void onProximityUpdate() {
            noSleep();
            int[] bits = buildBlending(tile, rotation, null, true);
            blendbits = bits[0];
            xscl = bits[1];
            yscl = bits[2];
            blending = bits[4] | liquidBuildingBlendMask(bits[3]);

            int mask = 1 << rotation;

            // bits[3] uses relative directions; convert each relative bit back to absolute.
            for (int rel = 0; rel < 4; rel++) {
                if ((bits[3] & (1 << rel)) != 0) {
                    mask |= 1 << Mathf.mod(rotation - rel, 4);
                }
            }

            tiling = mask;
            endMask = 0;
            for (byte dir : tileMap[tiling]) {
                if (isEnd(dir)) endMask |= 1 << dir;
            }
            Building next = front(), prev = back();
            capped = next == null || next.team != team || !next.block.hasLiquids;
            backCapped = blendbits == 0 && (prev == null || prev.team != team || !prev.block.hasLiquids);
        }

        @Override
        public void write(Writes write) {
            super.write(write);
            write.bool(shouldDrawCover);
        }

        @Override
        public void read(Reads read, byte revision) {
            super.read(read, revision);
            shouldDrawCover = read.bool();
        }
    }
}

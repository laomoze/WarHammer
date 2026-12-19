package wh.entities.world.blocks.distribution;

import arc.Core;
import arc.func.Boolf;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.math.geom.Geometry;
import arc.math.geom.Point2;
import arc.struct.Seq;
import arc.util.Eachable;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.entities.units.BuildPlan;
import mindustry.gen.Building;
import mindustry.graphics.Layer;
import mindustry.input.Placement;
import mindustry.type.Item;
import mindustry.world.Block;
import mindustry.world.blocks.distribution.*;

import static mindustry.Vars.*;
import static wh.core.WarHammerMod.name;

public class CoverdConveyor extends Conveyor {
    public TextureRegion[][] CoRegions;
    public TextureRegion[] coverdRegions;
    public TextureRegion capRegion;

    public CoverdConveyor(String name){
        super(name);
        buildType = CoConveyorBuild::new;
        drawCached = false;
    }

    @Override
    public void load(){
        super.load();
        CoRegions = new TextureRegion[5][8];
        coverdRegions = new TextureRegion[5];
        for(int i = 0; i < 5; i++){
            for(int j = 0; j < 8; j++){
                CoRegions[i][j] = Core.atlas.find(name("dust-bottom-" + i + "-" + j));
            }
        }

        for(int i = 0; i < 5; i++){
            coverdRegions[i] = Core.atlas.find(name + "-cover-" + i);
        }
        capRegion = Core.atlas.find(name + "-cap");
    }

    @Override
    public void drawPlanRegion(BuildPlan plan, Eachable<BuildPlan> list){
        int[] bits = getTiling(plan, list);

        if(bits == null) return;
        Draw.scl(bits[1], bits[2]);
        TextureRegion region = CoRegions[bits[0]][0];
        TextureRegion coverRegion = coverdRegions[bits[0]];
        Draw.rect(region, plan.drawx(), plan.drawy(), plan.rotation * 90);
        Draw.rect(coverRegion, plan.drawx(), plan.drawy(), plan.rotation * 90);
    }

    @Override
    public void handlePlacementLine(Seq<BuildPlan> plans){
        if(bridgeReplacement == null) return;
        boolean hasJunctionReplacement = junctionReplacement != null;
        if (bridgeReplacement instanceof DuctBridge bridge)
            Placement.calculateBridges(plans, bridge, hasJunctionReplacement, b -> b instanceof Duct || b instanceof CoverdConveyor);
        if (bridgeReplacement instanceof ItemBridge bridge)
            Placement.calculateBridges(plans, bridge, hasJunctionReplacement, b -> b instanceof CoverdConveyor);
    }

    @Override
    public TextureRegion[] icons(){
        return new TextureRegion[]{Core.atlas.find(name)};
    }

    @Override
    public Block getReplacement(BuildPlan req, Seq<BuildPlan> plans){
        if(junctionReplacement == null) return this;

        Boolf<Point2> cont = p -> plans.contains(o -> o.x == req.x + p.x && o.y == req.y + p.y && (req.block instanceof CoverdConveyor || req.block instanceof Junction));
        return cont.get(Geometry.d4(req.rotation)) &&
        cont.get(Geometry.d4(req.rotation - 2)) &&
        req.tile() != null &&
        req.tile().block() instanceof CoverdConveyor &&
        Mathf.mod(req.tile().build.rotation - req.rotation, 2) == 1 ? junctionReplacement : this;
    }

    public class CoConveyorBuild extends ConveyorBuild {
        public boolean capped, backCapped = false;
        public boolean cacheValid;

        @Override
        public void draw(){
            int frame = enabled && clogHeat <= 0.5f ? (int)(((Time.time * speed * 2 * timeScale * efficiency)) % 8) : 0;

            Draw.z(Layer.blockUnder);
            //draw extra ducts facing this one for tiling purposes
            for(int i = 0; i < 4; i++){
                if((blending & (1 << i)) != 0){
                    int dir = rotation - i;
                    float rot = i == 0 ? rotation * 90 : (dir) * 90;
                    Draw.rect(sliced(CoRegions[0][frame], i != 0 ? SliceMode.bottom : SliceMode.top), x + Geometry.d4x(dir) * tilesize * 0.75f, y + Geometry.d4y(dir) * tilesize * 0.75f, rot);
                    Draw.rect(sliced(coverdRegions[0], i != 0 ? SliceMode.bottom : SliceMode.top), x + Geometry.d4x(dir) * tilesize * 0.75f, y + Geometry.d4y(dir) * tilesize * 0.75f, rot);
                }
            }

            Draw.z(Layer.block - 0.11f);

            Draw.rect(CoRegions[blendbits][frame], x, y, tilesize * blendsclx, tilesize * blendscly, rotation * 90);

            Draw.z(Layer.block);
            Draw.rect(coverdRegions[blendbits], x, y, tilesize * blendsclx, tilesize * blendscly, rotation * 90);

            Draw.z(Layer.block - 0.1f);
            float layer = Layer.block - 0.1f, wwidth = world.unitWidth(), wheight = world.unitHeight(), scaling = 0.01f;

            for(int i = 0; i < len; i++){
                Item item = ids[i];
                Tmp.v1.trns(rotation * 90, tilesize, 0);
                Tmp.v2.trns(rotation * 90, -tilesize / 2f, xs[i] * tilesize / 2f);

                float
                ix = (x + Tmp.v1.x * ys[i] + Tmp.v2.x),
                iy = (y + Tmp.v1.y * ys[i] + Tmp.v2.y);

                //keep draw position deterministic.
                Draw.z(layer + (ix / wwidth + iy / wheight) * scaling);
                Draw.rect(item.fullIcon, ix, iy, itemSize, itemSize);
            }
            Draw.z(Layer.block - 0.101f);
            if(capped && capRegion.found()) Draw.rect(capRegion, x, y, rotdeg());
            if(backCapped && capRegion.found()) Draw.rect(capRegion, x, y, rotdeg() + 180);
        }

        @Override
        public void payloadDraw(){
            Draw.rect(block.fullIcon, x, y);
        }

        @Override
        public void drawCracks(){
            Draw.z(Layer.block - 0.15f);
            super.drawCracks();
        }

        @Override
        public void onProximityUpdate(){
            int prevBlendbits = blendbits;
            int prevBlendsclx = blendsclx;
            int prevBlendscly = blendscly;
            int prevBlending = blending;
            boolean prevCapped = capped;
            boolean prevBackCapped = backCapped;

            super.onProximityUpdate();
            Building prev = back();
            capped = next == null || next.team != team;
            backCapped = blendbits == 0 && (prev == null || prev.team != team);

            if (!cacheValid || prevBlendbits != blendbits || prevBlendsclx != blendsclx || prevBlendscly != blendscly
                    || prevBlending != blending || prevCapped != capped || prevBackCapped != backCapped) {
                recache();
                cacheValid = true;
            }
        }
    }
}

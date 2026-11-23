package wh.entities.world.drawer.part;

import arc.graphics.g2d.Draw;
import mindustry.entities.part.DrawPart;
import mindustry.entities.part.RegionPart;
import wh.graphics.LocalGlow;
import wh.graphics.WHEffectBloom;

/**
 * Adds shader heat to the existing region after its part transform is applied.
 */
public class ShaderHeatRegionPart extends RegionPart {
    public float shaderHeatAlpha = 0.35f;

    public ShaderHeatRegionPart(String suffix) {
        super(suffix);
        children.add(new DrawPart() {
            @Override
            public void draw(PartParams params) {
                float z = Draw.z();
                Draw.z(turretShading ? turretHeatLayer : z + heatLayerOffset);
                float sign = (params.sideOverride == 1 ? -1f : 1f) * params.sideMultiplier;
                float glow = heatProgress.getClamp(params, clampProgress) * shaderHeatAlpha;
                LocalGlow.heat(heat, params.x, params.y, params.rotation - 90f, heatColor,
                        glow,
                        Draw.xscl * sign, Draw.yscl);
                WHEffectBloom.region(heat, params.x, params.y, params.rotation - 90f,
                        Draw.xscl * sign, Draw.yscl, heatColor, glow);
                Draw.z(z);
            }
        });
    }
}

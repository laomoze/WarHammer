package wh.maps.filters;

import arc.math.Mathf;
import mindustry.content.Blocks;
import mindustry.gen.Iconc;
import mindustry.maps.filters.FilterOption;
import mindustry.maps.filters.GenerateFilter;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.blocks.environment.Floor;
import mindustry.world.blocks.environment.OreBlock;
import wh.util.struct.IntSeqF;

import static mindustry.maps.filters.FilterOption.oresFloorsOptional;
import static wh.maps.filters.WHFilterOptions.*;

public class RuinGenerateFilter extends GenerateFilter {
    public Block replaceOverlay = Blocks.metalTiles1;
    public RuinStep[] steps = RuinStep.defaults();

    public float scl = 40f, threshold = 0.5f, octaves = 3f, falloff = 0.5f, tilt = 0f;
    public float distortScl = 10f, distortMag = 5f;

    private transient Block[] floors, walls;

    @Override
    public FilterOption[] options() {
        return new FilterOption[]{
                new BlockOption("replace", () -> replaceOverlay, b -> replaceOverlay = b, oresFloorsOptional),
                new StepsEditOption(this),
                new SliderOption("scale", () -> scl, f -> scl = f, 1f, 500f),
                new SliderOption("threshold", () -> threshold, f -> threshold = f, 0f, 1f),
                new SliderOption("octaves", () -> octaves, f -> octaves = f, 1f, 10f),
                new SliderOption("falloff", () -> falloff, f -> falloff = f, 0f, 1f),
                new SliderOption("tilt", () -> tilt, f -> tilt = f, -4f, 4f),
                new SliderOption("distort-scale", () -> distortScl, f -> distortScl = f, 1f, 20f),
                new SliderOption("distort-mag", () -> distortMag, f -> distortMag = f, 0.1f, 10f)
        };
    }

    @Override
    public char icon() {
        return Iconc.blockStoneWall;
    }

    @Override
    public void apply(GenerateInput in) {
        if (floors == null || (in.x == 0 && in.y == 0) || floors.length != in.width * in.height) {
            computeMap(in);
        }

        int index = in.x + in.y * in.width;
        if (floors[index] instanceof Floor floor) {
            in.floor = floor;
            if (!floor.hasSurface() && in.overlay instanceof OreBlock ore && ore.needsSurface) {
                in.overlay = Blocks.air;
            }
        }

        Block wall = walls[index];
        if (wall != null && !in.block.synthetic() && !wall.synthetic()) in.block = wall;
        if (index == floors.length - 1) floors = walls = null;
    }

    private void computeMap(GenerateInput in) {
        int width = in.width, height = in.height;
        // 只记录需要改的格子，空值保留原地形。
        floors = new Block[width * height];
        walls = new Block[width * height];
        if (steps == null || steps.length == 0) return;

        IntSeqF centers = new IntSeqF();
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Tile tile = in.tile(x, y);
                if (tile != null && tile.overlay() == replaceOverlay) centers.add(x + y * width);
            }
        }
        if (centers.isEmpty()) return;

        // 采样坐标与当前正在写入的格子分开。
        GenerateInput sample = new GenerateInput();
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (noise(x, y + x * tilt, scl, 1f, octaves, falloff) > threshold) continue;

                Block floor = null, wall = null;
                for (RuinStep step : steps) {
                    for (int i = 0; i < centers.size; i++) {
                        int center = centers.get(i);
                        if (!step.matches(center % width, center / width, x, y)) continue;

                        if (step.preservesFloor()) floor = null;
                        else if (step.hasFloor()) floor = step.floor;
                        if (step.removesWall()) wall = Blocks.air;
                        else if (step.hasWall()) wall = step.wall;
                        break;
                    }
                }
                if (floor == null && wall == null) continue;

                sample.x = x;
                sample.y = y;
                int ox = Mathf.clamp((int) (x + noise(sample, distortScl, distortMag / 2f)), 0, width - 1);
                int oy = Mathf.clamp((int) (y + noise(1, sample, distortScl, distortMag / 2f)), 0, height - 1);
                int index = ox + oy * width;
                if (floor != null) floors[index] = floor;
                if (wall != null) walls[index] = wall;
            }
        }
    }
}


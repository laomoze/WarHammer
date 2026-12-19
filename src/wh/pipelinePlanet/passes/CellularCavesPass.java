package wh.pipelinePlanet.passes;

import arc.math.Mathf;
import arc.struct.GridBits;
import arc.util.Structs;
import mindustry.content.Blocks;
import mindustry.world.Block;
import mindustry.world.Tile;
import wh.pipelinePlanet.core.GenContext;
import wh.pipelinePlanet.core.GenPass;

/**
 * 中文说明：细胞自动机洞穴阶段，塑造空腔与破碎结构。
 */
public class CellularCavesPass implements GenPass{
    private final int iterations;
    private final int birthLimit;
    private final int deathLimit;
    private final int radius;
    private final Block fallbackWall;

    public CellularCavesPass(){
        this(4, 16, 16, 3);
    }

    public CellularCavesPass(int iterations){
        this(iterations, 16, 16, 3);
    }

    public CellularCavesPass(int iterations, Block fallbackWall) {
        this(iterations, 16, 16, 3, fallbackWall);
    }

    public CellularCavesPass(int iterations, int birthLimit, int deathLimit, int radius){
        this(iterations, birthLimit, deathLimit, radius, Blocks.stoneWall);
    }

    private CellularCavesPass(int iterations, int birthLimit, int deathLimit, int radius, Block fallbackWall) {
        this.iterations = Math.max(1, iterations);
        this.birthLimit = birthLimit;
        this.deathLimit = deathLimit;
        this.radius = Math.max(1, radius);
        this.fallbackWall = fallbackWall;
    }

    @Override
    public String name(){
        return "CellularCavesPass";
    }

    @Override
    public void apply(GenContext ctx){
        GridBits read = new GridBits(ctx.width(), ctx.height());
        GridBits write = new GridBits(ctx.width(), ctx.height());

        for(Tile tile : ctx.tiles){
            read.set(tile.x, tile.y, !tile.block().isAir());
        }

        for(int i = 0; i < iterations; i++){
            for(Tile tile : ctx.tiles){
                int x = tile.x, y = tile.y;
                int alive = 0;

                for(int cx = -radius; cx <= radius; cx++){
                    for(int cy = -radius; cy <= radius; cy++){
                        if((cx == 0 && cy == 0) || !Mathf.within(cx, cy, radius)) continue;
                        if(!Structs.inBounds(x + cx, y + cy, ctx.width(), ctx.height()) || read.get(x + cx, y + cy)){
                            alive++;
                        }
                    }
                }

                if(read.get(x, y)){
                    write.set(x, y, alive >= deathLimit);
                }else{
                    write.set(x, y, alive > birthLimit);
                }
            }

            read.set(write);
        }

        for(Tile tile : ctx.tiles){
            if (read.get(tile.x, tile.y) && !tile.floor().isLiquid) {
                Block wall = tile.block().isStatic() ? tile.block() : tile.floor().wall;
                tile.setBlock(wall == null || wall == Blocks.air ? fallbackWall : wall);
            }else{
                tile.setBlock(Blocks.air);
            }
        }
    }
}

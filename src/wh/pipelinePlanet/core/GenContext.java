package wh.pipelinePlanet.core;

import arc.math.Rand;
import arc.struct.Seq;
import mindustry.type.Sector;
import mindustry.world.Tile;
import mindustry.world.Tiles;
import wh.pipelinePlanet.data.RoomAnchor;
import wh.util.struct.SeqF;

/**
 * 中文说明：单次地图生成上下文，封装 tiles、sector、随机源与房间锚点。
 */
public class GenContext{
    public final Tiles tiles;
    public final Sector sector;
    public final Rand rand;
    public final GenConfig cfg;
    public final int seed;
    public final int baseSeed;

    public RoomAnchor spawnRoom;
    public RoomAnchor industryRoom;
    public final SeqF<RoomAnchor> enemyRooms = new SeqF<>();
    public final SeqF<RoomAnchor> outpostRooms = new SeqF<>();
    public final Seq<Tile> mainRoute = new Seq<>();
    public final SeqF<RoomAnchor> allRooms = new SeqF<>();

    public GenContext(Tiles tiles, Sector sector, Rand rand, GenConfig cfg, int seed, int baseSeed){
        this.tiles = tiles;
        this.sector = sector;
        this.rand = rand;
        this.cfg = cfg;
        this.seed = seed;
        this.baseSeed = baseSeed;
    }

    public int width(){
        return tiles.width;
    }

    public int height(){
        return tiles.height;
    }
}

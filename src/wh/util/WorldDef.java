package wh.util;

import arc.func.Boolf;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.struct.Seq;
import mindustry.gen.Building;
import mindustry.world.Tile;
import wh.util.struct.SeqF;

import static mindustry.Vars.world;

public class WorldDef {

    public static boolean toBlock(Building block, Building other) {
        return !other.block.rotate || other.relativeTo(block) == other.rotation;
    }

    /**
     * 只检查有没有合适的格子，范围与 Geometry.circle 一致。
     */
    public static boolean anyTile(int x, int y, int range, Boolf<Tile> filter) {
        if (range <= 0) return false;
        int minX = Math.max(0, x - range), maxX = Math.min(world.width() - 1, x + range);
        int minY = Math.max(0, y - range), maxY = Math.min(world.height() - 1, y + range);
        for (int ty = minY; ty <= maxY; ty++) {
            for (int tx = minX; tx <= maxX; tx++) {
                if (!Mathf.within(tx - x, ty - y, range)) continue;
                Tile tile = world.tile(tx, ty);
                if (tile != null && filter.get(tile)) return true;
            }
        }
        return false;
    }

    public static Seq<Tile> getAreaTile(Vec2 pos, int width, int height) {
        return getAreaTile(pos, width, height, new SeqF<>());
    }

    public static Seq<Tile> getAreaTile(Vec2 pos, int width, int height, Seq<Tile> tilesGet) {
        tilesGet.clear();
        int dx = (int) pos.x;
        int dy = (int) pos.y;
        for (int ix = 0; ix < width; ix++) {
            for (int iy = 0; iy < height; iy++) {
                Tile other = world.tile(ix + dx + 1, iy + dy + 1);
                if (other != null) tilesGet.add(other);
            }
        }
        return tilesGet;
    }

    public static <T> Seq<T> listItem(Seq<T> array) {
        return listItem(array, new SeqF<>(array.size));
    }

    public static <T> Seq<T> listItem(Seq<T> array, SeqF<T> result) {
        result.set(array);
        return result.distinct();
    }
}

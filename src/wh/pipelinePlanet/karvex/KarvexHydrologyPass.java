package wh.pipelinePlanet.karvex;

import arc.math.geom.Geometry;
import arc.struct.GridBits;
import arc.struct.Seq;
import arc.math.Rand;
import mindustry.content.Blocks;
import mindustry.content.Liquids;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.Tiles;
import mindustry.world.blocks.production.Drill;
import mindustry.world.meta.Attribute;
import wh.pipelinePlanet.core.GenContext;
import wh.pipelinePlanet.core.GenPass;
import wh.pipelinePlanet.data.RoomAnchor;

import static mindustry.Vars.world;
import static wh.content.WHBlocksEnvironment.*;

public class KarvexHydrologyPass implements GenPass{
    @Override
    public String name(){
        return getClass().getSimpleName();
    }

    @Override
    public void apply(GenContext ctx){
        for(Tile tile : ctx.tiles){
            Block floor = tile.floor();
            if (!floor.asFloor().isLiquid) continue;
            if (floor == radiationWater || floor == radiationWaterDeep || floor == mineralSandRadiationWater || floor == radiationSandWater) {
                tile.setFloor(radiationSand.asFloor());
            } else if (floor == effluent || floor == effluentDeep || floor == mineralSandEffluentWater || tile.floor().liquidDrop == Liquids.water) {
                tile.setFloor(mineralSandFloor.asFloor());
            }
        }
        if (ctx.spawnRoom == null || ctx.enemyRooms.isEmpty()) return;
        RoomAnchor spawn = ctx.spawnRoom, end = ctx.enemyRooms.first();
        Rand rand = new Rand(ctx.seed * 127L + ctx.sector.id);
        boolean vertical = Math.abs(spawn.x - end.x) > Math.abs(spawn.y - end.y);
        int width = vertical ? ctx.width() : ctx.height(), length = vertical ? ctx.height() : ctx.width();
        int axis = width / 2 + rand.range(width / 11), radius = Math.max(2, Math.min(4, width / 100));
        int crossing = length / 2, nearest = width;
        for (Tile tile : ctx.mainRoute) {
            int distance = Math.abs((vertical ? tile.x : tile.y) - axis);
            if (distance < nearest) {
                crossing = vertical ? tile.y : tile.x;
                nearest = distance;
            }
        }
        int reach = length / 4;
        int start = Math.max(3, crossing - reach), stop = Math.min(length - 4, crossing + reach);
        Seq<RoomAnchor> rooms = new Seq<>();
        rooms.addAll(ctx.allRooms).addAll(ctx.outpostRooms);
        for (RoomAnchor room : rooms) {
            int across = vertical ? room.x : room.y, along = vertical ? room.y : room.x;
            if (Math.abs(across - axis) > radius + room.radius + 6) continue;
            if (along < crossing) start = Math.max(start, along + room.radius + 6);
            else stop = Math.min(stop, along - room.radius - 6);
        }
        if (stop - start >= 38) canal(ctx.tiles, vertical, axis, start, stop, radius, crossing);
    }

    static void canal(Tiles tiles, boolean vertical, int axis, int start, int end, int radius, int... bridges) {
        int shallow = Math.max(1, radius / 3);
        for (int along = start; along <= end; along++) {
            int distance = Integer.MAX_VALUE;
            for (int bridge : bridges) distance = Math.min(distance, Math.abs(along - bridge));
            int bank = distance <= 8 ? 7 : 4;
            for (int offset = -radius - bank; offset <= radius + bank; offset++) {
                int x = vertical ? axis + offset : along, y = vertical ? along : axis + offset;
                Tile tile = tiles.get(x, y);
                if (tile == null || tile.build != null || tile.overlay() != Blocks.air || world.getDarkness(x, y) > 0
                        || tile.floor().isLiquid || tile.floor().attributes.get(Attribute.steam) > 0f || tile.floor().attributes.get(Attribute.heat) > 0f)
                    continue;
                int edge = Math.max(Math.abs(offset) - radius, 3 - Math.min(along - start, end - along));
                Block floor;
                if (distance <= 5) {
                    floor = distance == 5 ? metalTile2 : distance == 4 ? metalTile1 : darkMetalFloor2;
                } else if (edge <= 0) {
                    floor = edge <= -shallow ? effluentDeep : effluent;
                } else if (edge == 1 || edge == 4) {
                    floor = along % 12 < 2 ? metalTile2 : metalTile1;
                } else {
                    floor = darkMetalFloor1;
                }
                tile.setBlock(Blocks.air);
                tile.setFloor(floor.asFloor());
            }
        }
    }

    // 同一排建筑共用地基，保留钻头、泵和地热机脚下的资源。
    static void pave(Tiles tiles) {
        pave(tiles, null);
    }

    static void pave(Tiles tiles, GridBits street) {
        GridBits plate = new GridBits(tiles.width, tiles.height);
        for (Tile tile : tiles) {
            if (tile.build == null || !tile.isCenter()) continue;
            int size = tile.block().size, pad = size >= 3 ? 4 : 2;
            int left = tile.x - (size - 1) / 2, bottom = tile.y - (size - 1) / 2;
            int right = Math.min(tiles.width, (left + size + pad + 2) / 3 * 3);
            int top = Math.min(tiles.height, (bottom + size + pad + 2) / 3 * 3);
            for (int col = Math.max(0, (left - pad) / 3 * 3); col < right; col++) {
                for (int row = Math.max(0, (bottom - pad) / 3 * 3); row < top; row++) plate.set(col, row);
            }
        }
        for (Tile tile : tiles) {
            int col = tile.x, row = tile.y;
            if (!plate.get(col, row) || tile.block().isStatic() || tile.floor().isLiquid
                    || tile.floor().itemDrop != null && (street == null || tile.build == null || tile.block() instanceof Drill)
                    || tile.overlay() != Blocks.air || tile.floor().attributes.get(Attribute.heat) > 0f || tile.floor().attributes.get(Attribute.steam) > 0f)
                continue;
            boolean edge = false;
            for (int dir = 0; dir < 4; dir++) {
                int nextX = col + Geometry.d4x(dir) * 2, nextY = row + Geometry.d4y(dir) * 2;
                if (!tiles.in(nextX, nextY) || !plate.get(nextX, nextY)) edge = true;
            }
            boolean lane = street != null && street.get(col, row);
            tile.setFloor((lane ? darkMetalFloor2 : edge ? darkMetalFloor1 : metalTile10).asFloor());
        }
    }

    static boolean paved(Block floor) {
        return floor == darkMetalFloor1 || floor == darkMetalFloor2 || floor == metalTile1 || floor == metalTile2 || floor == metalTile10;
    }
}

package wh.pipelinePlanet.passes;

import arc.math.*;
import arc.struct.*;
import arc.util.noise.Simplex;
import mindustry.ai.*;
import mindustry.content.*;
import mindustry.world.*;
import wh.pipelinePlanet.core.*;
import wh.pipelinePlanet.data.*;

/**
 * 中文说明：连通阶段：打通出生与敌点，保证路径可达。
 */
public class ConnectivityPass implements GenPass{
    @Override
    public String name(){
        return "ConnectivityPass";
    }

    @Override
    public void apply(GenContext ctx){
        if(ctx.spawnRoom == null) return;
        if(ctx.enemyRooms.isEmpty()) return;

        RoomAnchor spawn = ctx.spawnRoom;
        RoomAnchor end = ctx.enemyRooms.first();
        erase(ctx, spawn.x, spawn.y, 18);
        Seq<Tile> path = ctx.mainRoute;
        int legs = ctx.rand.random(3, 4);
        int lastX = spawn.x, lastY = spawn.y;
        int side = ctx.rand.chance(0.5f) ? 1 : -1;
        float angle = Angles.angle(spawn.x, spawn.y, end.x, end.y);
        for (int leg = 1; leg <= legs; leg++) {
            float fraction = leg / (float) legs;
            float offset = leg == legs ? 0f : side * ctx.rand.random(ctx.width() * 0.045f, ctx.width() * 0.13f);
            int x = Mathf.clamp(Math.round(Mathf.lerp(spawn.x, end.x, fraction) + Angles.trnsx(angle + 90f, offset)), 28, ctx.width() - 29);
            int y = Mathf.clamp(Math.round(Mathf.lerp(spawn.y, end.y, fraction) + Angles.trnsy(angle + 90f, offset)), 28, ctx.height() - 29);
            path.addAll(Astar.pathfind(lastX, lastY, x, y,
                    tile -> 1f + (tile.solid() ? 2.5f : 0f) + Simplex.noise2d(ctx.seed, 2, 0.5, 0.036, tile.x, tile.y) * 1.5f,
                    tile -> true));
            lastX = x;
            lastY = y;
            side = -side;
        }
        for(Tile tile : path){
            int radius = 5 + (int) (Simplex.noise2d(ctx.seed + 43, 2, 0.5, 0.033, tile.x, tile.y) * 5f);
            erase(ctx, tile.x, tile.y, radius);
        }
        carveBasins(ctx, path);
        carveOpenRooms(ctx, path);
        if (ctx.sector.hasEnemyBase()) {
            for (RoomAnchor room : ctx.outpostRooms) {
                if (Mathf.within(room.x, room.y, spawn.x, spawn.y, 65f)
                        || Mathf.within(room.x, room.y, end.x, end.y, 42f)) continue;
                if (ctx.industryRoom == null || room.radius > ctx.industryRoom.radius) ctx.industryRoom = room;
            }
            if (ctx.industryRoom != null) {
                RoomAnchor room = ctx.industryRoom;
                room.radius = 21;
                erase(ctx, room.x, room.y, 18);
            }
        }
        erase(ctx, end.x, end.y, 19);
    }

    private void carveBasins(GenContext ctx, Seq<Tile> path){
        if(path == null || path.isEmpty()) return;

        int segments = 3;
        for(int i = 1; i <= segments; i++){
            int index = Mathf.clamp((int)((path.size - 1f) * (i / (segments + 1f))), 0, path.size - 1);
            Tile pivot = path.get(index);
            int radius = ctx.rand.random(12, 17);
            erase(ctx, pivot.x, pivot.y, radius);
        }
    }

    private void carveOpenRooms(GenContext ctx, Seq<Tile> path){
        if(path == null || path.size < 12) return;

        boolean attack = ctx.sector.hasEnemyBase();
        int rooms = attack ? ctx.rand.random(4, ctx.sector.threat >= 0.6f ? 6 : 5) : 2;
        int side = ctx.rand.chance(0.5f) ? 1 : -1;
        for(int i = 0; i < rooms; i++){
            int idx = Mathf.clamp((int) (path.size * (0.26f + 0.55f * i / (rooms - 1) + ctx.rand.range(0.025f))), 4, path.size - 5);
            Tile anchor = path.get(idx);
            Tile before = path.get(idx - 4), after = path.get(idx + 4);
            float angle = Angles.angle(before.x, before.y, after.x, after.y) + 90f;
            int offset = ctx.rand.random(22, 36) * side;
            int rx = Mathf.clamp(Math.round(anchor.x + Angles.trnsx(angle, offset)), 24, ctx.width() - 25);
            int ry = Mathf.clamp(Math.round(anchor.y + Angles.trnsy(angle, offset)), 24, ctx.height() - 25);
            side = -side;

            int corridorRadius = ctx.rand.random(4, 6);
            int roomRadius = attack ? ctx.rand.random(14, 21) : ctx.rand.random(13, 19);
            carveLine(ctx, anchor.x, anchor.y, rx, ry, corridorRadius);
            for (int y = ry - roomRadius; y <= ry + roomRadius; y++) {
                for (int x = rx - roomRadius; x <= rx + roomRadius; x++) {
                    float edge = Simplex.noise2d(ctx.seed + 52, 2, 0.55, 0.10, x, y);
                    Tile tile = ctx.tiles.get(x, y);
                    if (tile != null && Mathf.within(x, y, rx, ry, roomRadius * Mathf.lerp(0.83f, 1.12f, edge))) {
                        tile.setBlock(Blocks.air);
                    }
                }
            }
            if (attack && !Mathf.within(rx, ry, ctx.spawnRoom.x, ctx.spawnRoom.y, 32f)
                    && !Mathf.within(rx, ry, ctx.enemyRooms.first().x, ctx.enemyRooms.first().y, 29f)
                    && !ctx.outpostRooms.contains(room -> Mathf.within(rx, ry, room.x, room.y, 20f))) {
                ctx.outpostRooms.add(new RoomAnchor(rx, ry, roomRadius));
            }
            if (i % 2 == 0) {
                Tile exit = path.get(Math.min(path.size - 1, idx + ctx.rand.random(18, 29)));
                carveLine(ctx, rx, ry, exit.x, exit.y, 4);
            }
        }
    }

    private void carveLine(GenContext ctx, int x1, int y1, int x2, int y2, int radius){
        int steps = Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1));
        if(steps <= 0){
            erase(ctx, x1, y1, radius);
            return;
        }

        for(int i = 0; i <= steps; i++){
            float t = i / (float)steps;
            int x = Math.round(Mathf.lerp(x1, x2, t));
            int y = Math.round(Mathf.lerp(y1, y2, t));
            erase(ctx, x, y, radius);
        }
    }

    private void erase(GenContext ctx, int cx, int cy, int radius){
        for(int x = -radius; x <= radius; x++){
            for(int y = -radius; y <= radius; y++){
                int wx = cx + x, wy = cy + y;
                if(!ctx.tiles.in(wx, wy)) continue;
                if(!Mathf.within(x, y, radius)) continue;
                ctx.tiles.getn(wx, wy).setBlock(Blocks.air);
            }
        }
    }
}

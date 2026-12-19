package wh.pipelinePlanet.karvex;

import arc.math.Angles;
import arc.math.Mathf;
import arc.math.geom.Geometry;
import arc.math.geom.Point2;
import arc.math.geom.Vec2;
import arc.struct.GridBits;
import arc.struct.Seq;
import arc.util.Log;
import mindustry.ai.Astar;
import mindustry.content.Blocks;
import mindustry.content.Items;
import mindustry.game.*;
import mindustry.game.Schematic.Stile;
import mindustry.type.Item;
import mindustry.type.UnitType;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.blocks.defense.turrets.ItemTurret.ItemTurretBuild;
import mindustry.world.blocks.production.Drill;
import mindustry.world.blocks.storage.CoreBlock;
import mindustry.world.blocks.storage.CoreBlock.CoreBuild;
import mindustry.world.meta.Attribute;
import wh.content.WHBlocks;
import wh.content.WHBlocksEnvironment;
import wh.content.WHItems;
import wh.content.WHUnitTypes;
import wh.pipelinePlanet.core.GenContext;
import wh.pipelinePlanet.core.GenPass;
import wh.pipelinePlanet.data.RoomAnchor;

import static mindustry.Vars.*;

/**
 * Finalizes core placement, spawn markers and rules.
 */
public class KarvexFinalizePass implements GenPass{
    private final Schematic preferredLoadout;
    private final Schematic enemyFort, enemyOutpost, enemyBattery;

    public KarvexFinalizePass(){
        this(null);
    }

    public KarvexFinalizePass(Schematic preferredLoadout){
        this(preferredLoadout, null, null, null);
    }

    public KarvexFinalizePass(Schematic preferredLoadout, Schematic enemyFort, Schematic enemyOutpost, Schematic enemyBattery) {
        this.preferredLoadout = preferredLoadout;
        this.enemyFort = enemyFort;
        this.enemyOutpost = enemyOutpost;
        this.enemyBattery = enemyBattery;
    }

    @Override
    public String name(){
        return "KarvexFinalizePass";
    }

    @Override
    public void apply(GenContext ctx){
        if(ctx.spawnRoom == null) return;

        sanitizeCoreZones(ctx);
        placePlayerCore(ctx.spawnRoom.x, ctx.spawnRoom.y);
        boolean attack = ctx.sector.hasEnemyBase() && placeEnemyBase(ctx);
        if (!attack) restoreEnemySpawns(ctx);
        KarvexHydrologyPass.pave(ctx.tiles);
        applyRules(ctx, attack);
    }

    private void sanitizeCoreZones(GenContext ctx){
        sanitizeArea(ctx, ctx.spawnRoom.x, ctx.spawnRoom.y, 15, false);
        for(int i = 0; i < ctx.enemyRooms.size; i++){
            RoomAnchor enemy = ctx.enemyRooms.get(i);
            sanitizeArea(ctx, enemy.x, enemy.y, 8, ctx.sector.hasEnemyBase());
        }
    }

    private void sanitizeArea(GenContext ctx, int cx, int cy, int radius, boolean keepOre) {
        int r2 = radius * radius;

        for(int ox = -radius; ox <= radius; ox++){
            for(int oy = -radius; oy <= radius; oy++){
                if(ox * ox + oy * oy > r2) continue;

                Tile tile = ctx.tiles.get(cx + ox, cy + oy);
                if(tile == null) continue;

                tile.setBlock(Blocks.air);
                if (!keepOre || tile.overlay().itemDrop == null) tile.setOverlay(Blocks.air);

                if(!tile.floor().hasSurface() || tile.floor().isLiquid){
                    tile.setFloor(findNearbyLand(ctx, tile.x, tile.y, 10).asFloor());
                }
            }
        }
    }

    private void placePlayerCore(int x, int y){
        Team team = defaultTeam();

        Schematic loadout = preferredLoadout;
        if (loadout == null && universe != null) loadout = universe.getLastLoadout();
        if (tryPlaceSchematic(loadout, x, y, team)) {
            addLaunchResources(x, y);
            return;
        }

        Tile tile = world.tile(x, y);
        tile.setBlock(WHBlocks.strongholdCore, team);
        state.teams.registerCore((CoreBuild) tile.build);
        addLaunchResources(x, y);
    }

    private void restoreEnemySpawns(GenContext ctx){
        for(int i = 0; i < ctx.enemyRooms.size; i++){
            RoomAnchor enemy = ctx.enemyRooms.get(i);
            Tile tile = ctx.tiles.get(enemy.x, enemy.y);
            if(tile == null) continue;

            tile.setBlock(Blocks.air);
            if(tile.floor().isLiquid || !tile.floor().hasSurface()){
                tile.setFloor(findNearbyLand(ctx, tile.x, tile.y, 8).asFloor());
            }
            tile.setOverlay(Blocks.spawn);
        }
    }

    private boolean placeEnemyBase(GenContext ctx) {
        if (!isKarvexSchematic(enemyFort) || !enemyFort.hasCore() || ctx.enemyRooms.isEmpty()) {
            Log.warn("Karvex sector @ has no usable enemy core schematic", ctx.sector.id);
            return false;
        }

        RoomAnchor enemy = ctx.enemyRooms.first(), spawn = ctx.spawnRoom;
        Team team = state.rules.waveTeam;
        float angle = Angles.angle(enemy.x, enemy.y, spawn.x, spawn.y);
        int rotation = Mathf.mod(Mathf.round((angle - 90f) / 90f), 4);
        Schematic fort = Schematics.rotate(enemyFort, rotation);
        Stile core = fort.tiles.find(tile -> tile.block instanceof CoreBlock);
        int dx = Math.round(Angles.trnsx(angle, 14f)), dy = Math.round(Angles.trnsy(angle, 14f));
        sanitizeArea(ctx, enemy.x, enemy.y, 18, true);
        preparePower(ctx, fort, enemy.x - core.x, enemy.y - core.y);
        Schematics.placeLoadout(fort, enemy.x, enemy.y, team, false);
        Tile center = ctx.tiles.getn(enemy.x, enemy.y);
        if (!(center.build instanceof CoreBuild)) return false;
        CoreBuild build = (CoreBuild) center.build;
        build.items.add(WHItems.manganese, 75);
        build.commandPos = new Vec2((enemy.x + dx) * tilesize, (enemy.y + dy) * tilesize);
        KarvexIndustry.place(ctx, fort, build, enemy.x - core.x, enemy.y - core.y, rotation);
        fillTurrets(ctx, fort, enemy.x - core.x, enemy.y - core.y);

        CoreBuild player = defaultTeam().core();
        Tile rally = ctx.tiles.getn(enemy.x + dx, enemy.y + dy);
        Seq<Tile> route = Astar.pathfind(rally, player.tile, tile -> 1f,
                tile -> tile.build == player || (!tile.solid() && !tile.floor().isDeep()));
        GridBits road = new GridBits(ctx.width(), ctx.height());
        road.set(rally.x, rally.y);
        for (Tile tile : route) {
            road.set(tile.x, tile.y);
            for (Point2 side : Geometry.d4) {
                int x = tile.x + side.x, y = tile.y + side.y;
                if (ctx.tiles.in(x, y)) road.set(x, y);
            }
        }
        boolean industry = ctx.industryRoom != null && KarvexIndustry.expand(ctx, ctx.industryRoom, road);
        for (int i = 0; i < ctx.outpostRooms.size; i++) {
            RoomAnchor room = ctx.outpostRooms.get(i);
            if (industry && room == ctx.industryRoom) continue;
            boolean mine = placeOutpost(ctx, room, road, enemyOutpost);
            if (!mine || room.radius >= 16) {
                placeOutpost(ctx, room, road, enemyBattery);
            }
        }
        KarvexIndustry.defend(ctx, enemy, road);
        for (RoomAnchor room : ctx.outpostRooms) KarvexIndustry.defend(ctx, room, road);
        return true;
    }

    private boolean placeOutpost(GenContext ctx, RoomAnchor room, GridBits road, Schematic schematic) {
        if (!isKarvexSchematic(schematic) || schematic.hasCore()) return false;

        Tile entrance = ctx.mainRoute.min(tile -> Mathf.dst2(room.x, room.y, tile.x, tile.y));
        if (entrance == null) return false;
        int facing = Mathf.mod(Mathf.round((Angles.angle(room.x, room.y, entrance.x, entrance.y) - 90f) / 90f), 4);
        int bestX = 0, bestY = 0, bestRotation = 0, bestScore = Integer.MIN_VALUE;
        Seq<Tile> footprint = new Seq<>();
        // 优先贴着矿脉，围墙朝向谷口。
        for (int turn = 0; turn < 4; turn++) {
            int rotation = (facing + turn) % 4;
            Schematic outpost = Schematics.rotate(schematic, rotation);
            int range = room.radius - 7;
            for (int ox = -range; ox <= range; ox++) {
                for (int oy = -range; oy <= range; oy++) {
                    if (ox * ox + oy * oy > range * range) continue;
                    int x = room.x + ox, y = room.y + oy;
                    int left = x - outpost.width / 2, bottom = y - outpost.height / 2;
                    int score = -Math.max(Math.abs(ox), Math.abs(oy)) - Math.min(turn, 4 - turn) * 3;
                    boolean fits = true;
                    for (Stile part : outpost.tiles) {
                        Tile target = ctx.tiles.get(left + part.x, bottom + part.y);
                        if (target == null || target.getLinkedTilesAs(part.block, footprint).size != part.block.size * part.block.size
                                || footprint.contains(link -> link.block() != Blocks.air || !link.floor().hasSurface()
                                || link.floor().isLiquid || road.get(link.x, link.y))) {
                            fits = false;
                            break;
                        }
                        if (part.block instanceof Drill drill) {
                            int ore = footprint.count(link -> link.drop() == WHItems.manganese && drill.canMine(link));
                            if (ore < 2 || 2 * ore <= footprint.count(link -> drill.canMine(link))) {
                                fits = false;
                                break;
                            }
                            score += 10 * ore;
                        } else if (part.block == WHBlocks.ventDistiller) {
                            score += 2 * footprint.count(link -> link.floor().attributes.get(Attribute.steam) > 0f);
                            score -= 4 * footprint.count(link -> link.drop() != null);
                        } else {
                            score -= 2 * footprint.count(link -> link.drop() != null || link.floor() == WHBlocksEnvironment.oreSalt);
                        }
                    }
                    if (!fits || score <= bestScore) continue;
                    bestScore = score;
                    bestX = x;
                    bestY = y;
                    bestRotation = rotation;
                }
            }
        }
        if (bestScore == Integer.MIN_VALUE) return false;
        Schematic outpost = Schematics.rotate(schematic, bestRotation);
        int left = bestX - outpost.width / 2, bottom = bestY - outpost.height / 2;
        preparePower(ctx, outpost, left, bottom);
        Schematics.place(outpost, bestX, bestY, state.rules.waveTeam);
        fillTurrets(ctx, outpost, left, bottom);
        return true;
    }

    private void preparePower(GenContext ctx, Schematic schematic, int left, int bottom) {
        for (Stile part : schematic.tiles) {
            if (part.block != WHBlocks.ventDistiller) continue;
            ctx.tiles.getn(left + part.x, bottom + part.y).getLinkedTilesAs(part.block, tile -> {
                if (tile.floor().attributes.get(Attribute.steam) == 0f) {
                    tile.setFloor(WHBlocksEnvironment.manganeseVent.asFloor());
                }
                tile.setOverlay(Blocks.air);
            });
        }
    }

    private void fillTurrets(GenContext ctx, Schematic schematic, int left, int bottom) {
        for (Stile part : schematic.tiles) {
            Tile tile = ctx.tiles.getn(left + part.x, bottom + part.y);
            if (!(tile.build instanceof ItemTurretBuild turret)) continue;
            Item ammo = turret.acceptItem(null, WHItems.manganese) ? WHItems.manganese : Items.graphite;
            while (turret.acceptItem(null, ammo)) turret.handleItem(null, ammo);
        }
    }

    private void applyRules(GenContext ctx, boolean attack) {
        Rules rules = state.rules;
        rules.env = ctx.sector.planet.defaultEnv;
        rules.placeRangeCheck = true;
        rules.enemyCoreBuildRadius = 600f;
        float difficulty = Mathf.clamp(ctx.sector.threat);
        rules.attackMode = attack;
        rules.waves = true;
        rules.wavesSpawnAtCores = attack;
        rules.winWave = attack ? 0 : 10 + 5 * (int) Math.max(difficulty * 10f, 1f);
        rules.waveSpacing = 60f * Mathf.lerp(105f, 60f, difficulty);
        rules.spawns = Seq.with(
                wave(WHUnitTypes.M1, 0, 1, 2, 5, 6f),
                wave(WHUnitTypes.airA1, 2, 3, 1, 4, 3f),
                wave(WHUnitTypes.M2, 5, 2, 1, 5, 4f),
                wave(WHUnitTypes.airA2, 10, 4, 1, 3, 3f),
                wave(WHUnitTypes.M3, 13, 3, 1, 4, 4f)
        );
        if (difficulty >= 0.65f) rules.spawns.add(wave(WHUnitTypes.tankA1, 22, 8, 1, 2, 4f));
    }

    private SpawnGroup wave(UnitType type, int begin, int spacing, int amount, int max, float scaling) {
        SpawnGroup group = new SpawnGroup(type);
        group.begin = begin;
        group.spacing = spacing;
        group.unitAmount = amount;
        group.max = max;
        group.unitScaling = scaling;
        return group;
    }

    private Team defaultTeam(){
        return state != null && state.rules != null && state.rules.defaultTeam != null ? state.rules.defaultTeam : Team.sharded;
    }

    private boolean tryPlaceSchematic(Schematic loadout, int x, int y, Team team){
        if (!isKarvexSchematic(loadout) || !loadout.hasCore()) return false;
        try{
            Schematics.placeLoadout(loadout, x, y, team);
            return true;
        } catch (RuntimeException error) {
            Log.warn("Failed to place core at (@, @): @", x, y, error);
            return false;
        }
    }

    private boolean isKarvexSchematic(Schematic schematic) {
        return schematic != null && WHBlocks.strongholdCore.minfo.mod != null
                && !schematic.tiles.contains(part -> part.block.minfo.mod != WHBlocks.strongholdCore.minfo.mod);
    }

    private void addLaunchResources(int x, int y){
        if(universe == null || world == null) return;

        Tile center = world.tile(x, y);
        if(center != null && center.build != null){
            center.build.items.add(universe.getLaunchResources());
        }
    }

    private Block findNearbyLand(GenContext ctx, int x, int y, int radius){
        for(int r = 1; r <= radius; r++){
            for(int ox = -r; ox <= r; ox++){
                for(int oy = -r; oy <= r; oy++){
                    Tile near = ctx.tiles.get(x + ox, y + oy);
                    if(near == null) continue;
                    if(near.floor().hasSurface() && !near.floor().isLiquid){
                        return near.floor();
                    }
                }
            }
        }
        return WHBlocksEnvironment.defaultMineralFloor();
    }
}

package wh.pipelinePlanet.karvex;

import arc.math.Angles;
import arc.math.Mathf;
import arc.math.Rand;
import arc.struct.Seq;
import arc.util.noise.Simplex;
import mindustry.content.Blocks;
import mindustry.content.Items;
import mindustry.game.Rules;
import mindustry.game.Team;
import mindustry.type.ItemStack;
import mindustry.type.Sector;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.Tiles;
import wh.content.WHBlocks;
import wh.content.WHItems;
import wh.content.WHPlanets;
import wh.pipelinePlanet.core.GenConfig;
import wh.pipelinePlanet.core.GenContext;
import wh.pipelinePlanet.data.RoomAnchor;
import wh.pipelinePlanet.karvex.KarvexBasePlan.Post;
import wh.pipelinePlanet.karvex.KarvexBasePlan.Role;
import wh.pipelinePlanet.karvex.KarvexBasePlan.Zone;
import wh.pipelinePlanet.karvex.KarvexLines.Options;

import static wh.content.WHBlocksEnvironment.*;

public class KarvexCanalMap {
    public static Rules rules() {
        Rules rules = new Rules();
        rules.planet = WHPlanets.karvex;
        rules.env = rules.planet.defaultEnv;
        rules.attackMode = true;
        rules.waves = rules.wavesSpawnAtCores = false;
        rules.enemyCoreBuildRadius = 160f;
        rules.coreCapture = rules.fog = false;
        rules.loadout = ItemStack.list(WHItems.manganese, 850, WHItems.chromium, 450, Items.graphite, 280, Items.silicon, 180);
        rules.teams.get(Team.crux).infiniteResources = false;
        rules.teams.get(Team.crux).fillItems = false;
        return rules;
    }

    static boolean empty(Tiles tiles) {
        for (Tile tile : tiles) {
            if (tile.block() != Blocks.air || tile.overlay() != Blocks.air || tile.floor() != Blocks.stone)
                return false;
        }
        return true;
    }

    public static KarvexBasePlan generate(Tiles tiles, Sector sector, int seed, int bases) {
        return generate(tiles, sector, seed, bases, false);
    }

    public static KarvexBasePlan generate(Tiles tiles, Sector sector, int seed, int bases, boolean warp) {
        int minimum = warp ? Math.max(440, 280 + bases * 40) : 280 + bases * 40;
        if (bases < 2 || bases > 4 || Math.min(tiles.width, tiles.height) < minimum || !empty(tiles)) {
            throw new IllegalArgumentException("Expected a large blank stone map");
        }
        Rand rand = new Rand(seed);
        GenContext ctx = new GenContext(tiles, sector, rand, new GenConfig(), seed, 2);
        boolean vertical = rand.chance(0.5), reverse = rand.chance(0.5);
        int width = vertical ? tiles.width : tiles.height, length = vertical ? tiles.height : tiles.width;
        int axis = width / 2 + rand.range(width / 15), radius = rand.random(2, 4);
        int inlet = rand.random(length / 3, length * 3 / 5);
        int startWater = rand.chance(0.5) ? 3 : length - inlet - 4, stopWater = startWater + inlet;
        int bridge = startWater + rand.random(inlet / 3, inlet * 2 / 3);
        Seq<Zone> areas = new Seq<>();
        int split = reverse ? 2 : bases - 1;
        for (int bank = 0; bank < 2; bank++) {
            int start = bank == 0 ? 6 : axis + radius + 8, end = bank == 0 ? axis - radius - 8 : width - 7;
            int count = bank == 0 ? split : bases + 1 - split;
            int bottom = 5;
            for (int index = 0; index < count; index++) {
                int top = length - 6;
                if (index < count - 1) {
                    top = length * (index + 1) / count + rand.range(length / (count * 12));
                    if (count == 2) top += (bank == 0 ? 1 : -1) * length / 10;
                }
                int across = (start + end) / 2 + rand.range((end - start) / 9);
                int along = (top + bottom) / 2 + rand.range((top - bottom) / 14);
                int reach = Math.min(index == 0 ? 90 : 80, Math.min(across - start, end - across));
                int depth = Math.min(95, Math.min(along - bottom, top - along) - 3);
                if (warp && top - bottom >= 120 && end - start >= 120) {
                    across = Mathf.clamp(across, start + 60, end - 60);
                    along = Mathf.clamp(along, bottom + 60, top - 60);
                    reach = Math.max(60, reach);
                    depth = Math.max(60, depth);
                }
                int x = vertical ? across : along, y = vertical ? along : across;
                int wide = vertical ? reach : depth, high = vertical ? depth : reach;
                RoomAnchor room = new RoomAnchor(x, y, 15);
                ctx.allRooms.add(room);
                if (bank == (reverse ? 0 : 1) && index == 0) {
                    ctx.spawnRoom = room;
                } else {
                    ctx.enemyRooms.add(room);
                    areas.add(new Zone(Role.auto, x - wide, y - high, x + wide, y + high));
                }
                bottom = top;
            }
        }

        if (warp) {
            Seq<Zone> sites = areas.select(area -> Math.min(area.right - area.left, area.top - area.bottom) >= 116);
            if (sites.size < 2) throw new IllegalArgumentException("No room for two warp districts");
            Zone yard = sites.max(area -> Math.min(area.right - area.left, area.top - area.bottom));
            yard.warp = yard.gate = true;
            sites.remove(yard);
            sites.max(area -> Math.abs((vertical ? area.left : area.bottom) - (vertical ? yard.left : yard.bottom))).warp = true;
        }

        // 只在主厂区之外选哨位，优先守进攻路线和侧翼，不给哨站放核心。
        Seq<Zone> posts = new Seq<>();
        for (int index = 0; index < bases + 2; index++) {
            int wide = rand.random(22, 30), high = rand.random(22, 28);
            Zone best = null;
            float score = Float.MAX_VALUE;
            for (int attempt = 0; attempt < 260; attempt++) {
                int x = rand.random(wide + 5, tiles.width - wide - 6), y = rand.random(high + 5, tiles.height - high - 6);
                int along = vertical ? y : x;
                if (Math.abs((vertical ? x : y) - axis) < (vertical ? wide : high) + radius + 5 && along > startWater - 32 && along < stopWater + 32)
                    continue;
                Zone bounds = new Zone(Role.outpost, x - wide - 4, y - high - 4, x + wide + 4, y + high + 4);
                if (areas.contains(bounds::overlaps) || posts.contains(bounds::overlaps)) continue;
                float player = Mathf.dst(x, y, ctx.spawnRoom.x, ctx.spawnRoom.y);
                if (player < 84f) continue;
                float nearest = Float.MAX_VALUE;
                for (RoomAnchor room : ctx.enemyRooms) nearest = Math.min(nearest, Mathf.dst(x, y, room.x, room.y));
                float cost = player * 0.48f + Math.abs(nearest - 115f) + rand.random(18f);
                if (cost >= score) continue;
                best = new Zone(Role.outpost, x - wide, y - high, x + wide, y + high);
                score = cost;
            }
            if (best == null) continue;
            posts.add(best);
            ctx.allRooms.add(new RoomAnchor(best.left + wide, best.bottom + high, 7));
        }

        // 厂区靠陆路连通，不再拿河道切分每座基地。
        for (Tile tile : tiles) {
            int x = tile.x, y = tile.y;
            // 大尺度定岩层，小尺度只打碎交界处，厂区内不撒随机石头。
            float crack = Simplex.noise2d(seed + 23, 3, 0.62, 1f / 13f, x, y) - 0.5f;
            float chip = Simplex.noise2d(seed + 37, 2, 0.55, 1f / 6f, x, y) - 0.5f;
            float rock = Simplex.noise2d(seed, 3, 0.62, 1f / 62f, x + crack * 10f, y + chip * 6f);
            float sand = Simplex.noise2d(seed + 11, 3, 0.6, 1f / 76f, x + chip * 7f, y - crack * 10f);
            float edge = rock + crack * 0.21f + chip * 0.12f;
            int offset = (vertical ? x : y) - axis, pos = vertical ? y : x;
            Block floor = sand > 0.73f ? quartzSand : sand < 0.375f ? mineralSand
                    : edge < 0.235f ? chromiteStone : edge < 0.39f ? (crack > 0.10f ? darkRockCraters : darkRock)
                    : edge > 0.748f ? manganeseStone : sand < 0.426f ? darkMineralSandstone : trachyte;
            boolean port = pos >= startWater - 4 && pos <= stopWater + 4;
            float bend = (Simplex.noise2d(seed + 47, 2, 0.6, 1f / 115f, pos, 0) - 0.5f) * 92f;
            boolean open = Math.abs(offset - bend) < 8 + edge * 15 || port && Math.abs(offset) <= radius + 9;
            for (RoomAnchor room : ctx.allRooms) {
                int dx = Math.abs(x - room.x), dy = Math.abs(y - room.y);
                int along = vertical ? dy : dx;
                boolean dock = offset * (vertical ? x - room.x : y - room.y) <= 0;
                if (dock && along < 7 + edge * 15 || Math.abs(offset) < 36 && along < 11) open = true;
                int limit = room == ctx.spawnRoom ? 43 : room.radius == 7 ? 25 : 54;
                float dist = Math.max(dx, dy) + Math.min(dx, dy) * 0.26f;
                if (dist < limit * (0.75f + edge * 0.55f) || dist < limit * 0.82f) open = true;
            }
            tile.setFloor(floor.asFloor());
            if (!open && edge * 0.62f + sand * 0.38f < 0.596f) {
                tile.setBlock(floor.asFloor().wall == Blocks.air ? darkRockWall : floor.asFloor().wall);
            }
        }
        KarvexHydrologyPass.canal(tiles, vertical, axis, startWater, stopWater, radius, bridge);
        new KarvexMapValidationPass().apply(ctx);
        for (RoomAnchor room : ctx.enemyRooms) {
            int phase = rand.random(359);
            for (int index : new int[]{0, 4}) {
                int angle = phase + index * 45, reach = rand.random(26, 34);
                int x = room.x + Math.round(Angles.trnsx(angle, reach)), y = room.y + Math.round(Angles.trnsy(angle, reach));
                Block field = index == 0 ? quartzSand : mineralSand;
                int size = rand.random(5, 7);
                for (int dx = -size; dx <= size; dx++)
                    for (int dy = -size; dy <= size; dy++) {
                        Tile near = tiles.get(x + dx, y + dy);
                        if (near == null || near.block() != Blocks.air || near.floor().isLiquid || KarvexHydrologyPass.paved(near.floor()))
                            continue;
                        if (size > 1 && Math.abs(dx) + Math.abs(dy) > size * 1.4f + rand.range(2)) continue;
                        near.setFloor(field.asFloor());
                    }
            }
            // 沉淀池靠生产区，外侧的泵井留给重炮和化工厂。
            int side = room.x < ctx.spawnRoom.x ? 1 : -1;
            int height = rand.random(8, 12), shift = (rand.chance(0.5) ? 1 : -1) * rand.random(11, 15);
            boolean horizontal = Math.abs(room.x - ctx.spawnRoom.x) >= Math.abs(room.y - ctx.spawnRoom.y);
            int front = room.y < ctx.spawnRoom.y ? 1 : -1;
            for (int offset : new int[]{0, -9, 9, -17, 17, -25, 25}) {
                int x = room.x + (horizontal ? side * 23 : shift + offset);
                int y = room.y + (horizontal ? shift + offset : front * 23);
                if (!basin(tiles, x, y, horizontal ? 4 : height, horizontal ? height : 4, effluent)) continue;
                // 油泵和污水泵分居机组两端，管线不用穿过核心。
                for (int sign : new int[]{1, -1}) {
                    if (basin(tiles, x + (horizontal ? sign * 12 : 0), y + (horizontal ? 0 : sign * 12),
                            horizontal ? 2 : height, horizontal ? height : 2, oilMineralSandWater)) break;
                }
                break;
            }
            int oilY = room.y - shift, fuelY = room.y + (rand.chance(0.5) ? 1 : -1) * rand.random(9, 16);
            for (int offset : new int[]{0, 8, -8, 16, -16}) {
                if (basin(tiles, room.x - side * 19, oilY + offset, 4, 4, oilMineralSandWater)) break;
            }
            for (int offset : new int[]{0, 8, -8, 16, -16}) {
                if (basin(tiles, room.x + side * 37, fuelY + offset, 2, 4, promethium)) break;
            }
            // 背面的矿区用一排回水井，不让污水管横穿整座基地。
            for (int offset : new int[]{0, -7, 7}) {
                int col = room.x + (horizontal ? -side * 30 : -shift + offset);
                int row = room.y + (horizontal ? -shift + offset : -front * 30);
                if (basin(tiles, col, row, horizontal ? 2 : 8, horizontal ? 8 : 2, effluent)) break;
            }
        }
        KarvexOrePass ores = new KarvexOrePass();
        ores.apply(ctx, 0.047f);
        var profiles = KarvexLayout.load();
        Rand layoutRand = new Rand(seed * 71L + 19L);
        for (Zone area : areas)
            area.style = KarvexLayout.choose(profiles, tiles, area, ctx.spawnRoom.x, ctx.spawnRoom.y, layoutRand);
        for (Zone post : posts)
            post.style = KarvexLayout.choose(profiles, tiles, post, ctx.spawnRoom.x, ctx.spawnRoom.y, layoutRand);
        for (int index = 0; index < areas.size; index++) {
            Zone area = areas.get(index);
            RoomAnchor room = ctx.enemyRooms.get(index);
            for (Block ore : new Block[]{manganeseOre, chromiumOre, graphiticOre}) {
                ores.ensureDeposit(ctx, rand, room.x, room.y, 26, ore, 5);
            }
            // 塑钢和锰钢都吃铬，先在油井旁留出两台大钻的矿量。
            int rear = room.x < ctx.spawnRoom.x ? -1 : 1;
            for (int side : new int[]{-1, 1}) {
                ores.seam(ctx, rand, room.x + rear * 19, room.y + side * 16, chromiumOre, rand.range(20f), 16);
            }
            // 先按样本找矿区，再沿地层生长。矿脉的走向不再绕着核心转。
            int wide = (area.right - area.left) / 2, high = (area.top - area.bottom) / 2;
            Block[] veins = {uraniumOre, chromiumOre, Blocks.oreTungsten, graphiticOre, manganeseOre, molybdenumOre,
                    cobaltOre, vibraniumOre, Blocks.oreTungsten, graphiticOre, uraniumOre, manganeseOre, chromiumOre, molybdenumOre};
            int count = area.warp ? veins.length * 2 : Math.max(8, wide * high / 580);
            Seq<Tile> deposits = new Seq<>();
            for (int band = 0; band < count; band++) {
                Block ore = area.warp ? veins[band % veins.length] : band == 0 || band == 4 ? uraniumOre : band == 2 ? Blocks.oreTungsten
                        : band % 5 == 3 ? graphiticOre : band % 2 == 0 ? manganeseOre : chromiumOre;
                Tile best = null;
                int score = Integer.MIN_VALUE;
                for (int attempt = 0; attempt < 64; attempt++) {
                    int col = rand.random(area.left + 8, area.right - 8), row = rand.random(area.bottom + 8, area.top - 8);
                    Tile site = tiles.getn(col, row);
                    if (Math.abs(col - room.x) < 14 && Math.abs(row - room.y) < 13 || !ores.canPlaceOre(ctx, site)
                            || deposits.contains(other -> Math.abs(other.x - col) < 13 && Math.abs(other.y - row) < 13))
                        continue;
                    int distance = Math.max(Math.abs(col - room.x), Math.abs(row - room.y));
                    int value = rand.random(20) - Math.max(0, distance - (area.warp ? 55 : 39)) * 3;
                    if (area.style != null) {
                        value += area.style.at(col, row, KarvexLayout.mine) * 4 - area.style.at(col, row, KarvexLayout.factory) * 3;
                        if (band < 4) value += area.style.at(col, row, KarvexLayout.fire) * 2;
                    }
                    for (int dx = -3; dx <= 3; dx += 3)
                        for (int dy = -3; dy <= 3; dy += 3) {
                            Tile other = tiles.getn(col + dx, row + dy);
                            if (other.overlay() == ore) value += 5;
                            else if (!ores.canPlaceOre(ctx, other)) value -= 4;
                        }
                    if (value > score) {
                        best = site;
                        score = value;
                    }
                }
                if (best == null) continue;
                deposits.add(best);
                float angle = Simplex.noise2d(seed + 83, 2, 0.55, 1f / 85f, best.x, best.y) * 270f + rand.range(14f);
                ores.seam(ctx, rand, best.x, best.y, ore, angle, rand.random(13, 23));
            }
        }
        Rand fuelRand = new Rand(seed * 97L + 31L);
        for (Zone area : areas) {
            int midX = (area.left + area.right) / 2, midY = (area.bottom + area.top) / 2;
            int wide = (area.right - area.left) / 2, high = (area.top - area.bottom) / 2;
            for (int side : new int[]{-1, 1}) {
                int reach = side < 0 ? fuelRand.random(27, 36) : fuelRand.random(41, 53);
                int col = midX + (wide > high ? side * Math.min(wide - 10, reach) : fuelRand.range(19));
                int row = midY + (wide > high ? fuelRand.range(19) : side * Math.min(high - 10, reach));
                ores.seam(ctx, fuelRand, col, row, uraniumOre, (wide > high ? 90 : 0) + fuelRand.range(15f), 21);
                ores.ensureDeposit(ctx, fuelRand, col, row, 9, uraniumOre, 5);
            }
        }
        // 河岸留给泵站，开阔地做双矿工坊，近路用小关口拦截。
        Seq<Zone> available = posts.copy();
        for (Post type : Post.values()) {
            if (available.isEmpty()) break;
            Zone selected = available.min(zone -> {
                int col = (zone.left + zone.right) / 2, row = (zone.bottom + zone.top) / 2;
                int along = vertical ? row : col;
                if (type == Post.pump)
                    return Math.abs((vertical ? col : row) - axis) + Math.max(0, Math.max(startWater - along, along - stopWater));
                if (type == Post.foundry) return -(zone.right - zone.left) * (zone.top - zone.bottom);
                float distance = Mathf.dst(col, row, ctx.spawnRoom.x, ctx.spawnRoom.y);
                return type == Post.battery ? -distance : distance;
            });
            selected.post = type;
            available.remove(selected);
        }
        for (Zone post : posts) {
            preparePost(ctx, ores, layoutRand, post);
            areas.add(post);
        }
        starter(tiles, tiles.getn(ctx.spawnRoom.x, ctx.spawnRoom.y));
        Options options = new Options();
        options.industrial = true;
        KarvexBasePlan plan = new KarvexBasePlan(tiles, areas, seed, options, Team.crux);
        plan.apply(Team.crux);
        ruins(tiles, areas, plan, layoutRand);
        KarvexHydrologyPass.pave(tiles, plan.street);
        return plan;
    }

    private static void starter(Tiles tiles, Tile core) {
        KarvexBasePlan start = new KarvexBasePlan(tiles, new Seq<>(), 0);
        start.add(core, WHBlocks.strongholdCore, 0);
        for (int side : new int[]{-1, 1}) {
            int row = side < 0 ? -1 : 2;
            start.add(core.nearby(-7, side < 0 ? -2 : 3), WHBlocks.siliconMixFurnace, 0);
            start.add(core.nearby(7, row), WHBlocks.manganeseSteelFurnace, 0);
            for (int col = 2; col <= 5; col++) start.add(core.nearby(-col, row), WHBlocks.steelDust, 0);
            for (int col = 3; col <= 6; col++) start.add(core.nearby(col, row), WHBlocks.steelDust, 2);
            startMine(start, core.nearby(-10, side < 0 ? -2 : 2), quartzSand);
            startMine(start, core.nearby(-7, side < 0 ? -5 : 5), graphiticOre);
            startMine(start, core.nearby(9, row), chromiumOre);
            startMine(start, core.nearby(7, row + side * 2), manganeseOre);
        }
        startMine(start, core.nearby(0, -8), uraniumOre);
        start.add(core.nearby(3, -8), WHBlocks.decayGenerator, 0);
        start.add(core.nearby(-3, -8), WHBlocks.decayGenerator, 0);
        start.add(core.nearby(0, -4), WHBlocks.compositeNode, 0);
        start.add(core.nearby(3, -4), WHBlocks.midBattery, 0);
        for (var part : start.parts) {
            tiles.getn(part.x, part.y).getLinkedTilesAs(part.block, tile -> {
                if (tile.block().isStatic()) tile.setBlock(Blocks.air);
                if (tile.floor().isLiquid) tile.setFloor(darkRock.asFloor());
            });
        }
        start.apply(Team.sharded);
    }

    private static void startMine(KarvexBasePlan start, Tile site, Block ore) {
        Block drill = ore == uraniumOre ? WHBlocks.lavaDrill : WHBlocks.electronicPneumaticDrill;
        site.getLinkedTilesAs(drill, tile -> {
            if (ore == quartzSand) tile.setFloor(ore.asFloor());
            tile.setOverlay(ore == quartzSand ? Blocks.air : ore);
        });
        start.add(site, drill, 0);
    }

    private static void ruins(Tiles tiles, Seq<Zone> areas, KarvexBasePlan plan, Rand rand) {
        Block[] pieces = {decorativeBlock4, decorativeBlock7, decorativeFrame, decorativeBlock9, decorativeBlock11};
        for (Zone area : areas) {
            int target = area.role == Role.outpost ? 1 : 4;
            for (int attempt = 0; attempt < 120 && target > 0; attempt++) {
                int col = rand.random(area.left + 3, area.right - 3), row = rand.random(area.bottom + 3, area.top - 3);
                Tile site = tiles.getn(col, row);
                int near = Integer.MAX_VALUE;
                for (var part : plan.parts) {
                    near = Math.min(near, Math.abs(part.x - col) + Math.abs(part.y - row));
                    if (near < 8) break;
                }
                if (near < 8 || near > 17) continue;
                Block piece = pieces[rand.random(pieces.length - 1)];
                if (!site.getLinkedTilesAs(piece, new Seq<>()).contains(tile -> tile.block() != Blocks.air || tile.drop() != null
                        || tile.floor().isLiquid || tile.overlay() != Blocks.air || plan.street.get(tile.x, tile.y))) {
                    site.setBlock(piece, Team.derelict);
                    if (site.build != null) site.build.health *= rand.random(0.25f, 0.65f);
                    target--;
                }
            }
        }
    }

    private static void preparePost(GenContext ctx, KarvexOrePass ores, Rand rand, Zone area) {
        int midX = (area.left + area.right) / 2, midY = (area.bottom + area.top) / 2;
        int aimX = ctx.spawnRoom.x - midX, aimY = ctx.spawnRoom.y - midY;
        boolean horizontal = Math.abs(aimX) > Math.abs(aimY);
        int front = (horizontal ? aimX : aimY) < 0 ? -1 : 1;
        int wing = rand.chance(0.5) ? 1 : -1;
        Post type = area.post;
        // 后排先找能放下整台铀钻的矿位，喷口只用于净水。
        int back = type == Post.gate ? 5 : type == Post.foundry ? 9 : 7;
        int fuelX = midX - (horizontal ? front * back : wing * 2);
        int fuelY = midY - (horizontal ? wing * 2 : front * back);
        if (type == Post.pump || type == Post.foundry || type == Post.battery) {
            int col = midX - (horizontal ? front * 7 : wing * 10);
            int row = midY - (horizontal ? wing * 10 : front * 7);
            basin(ctx.tiles, col, row, 2, 2, oilMineralSandWater);
        }
        if (type == Post.pump || type == Post.flame) {
            boolean pump = type == Post.pump;
            for (int offset : new int[]{0, 3, -3, 6, -6}) {
                int col = midX + (horizontal ? front * (3 + offset) : wing * 4);
                int row = midY + (horizontal ? wing * 4 : front * (3 + offset));
                if (basin(ctx.tiles, col, row, pump && !horizontal ? 10 : 2, pump && horizontal ? 10 : 4, pump ? effluent : promethium))
                    break;
            }
        }
        Rand fuel = new Rand(ctx.seed * 113L + midX * 31L + midY);
        ores.seam(ctx, fuel, fuelX, fuelY, uraniumOre, (horizontal ? 90 : 0) + fuel.range(22f), 16);
        ores.ensureDeposit(ctx, fuel, fuelX, fuelY, 6, uraniumOre, 4);
        int deposits = type == Post.foundry ? 4 : type == Post.battery ? 3 : type == Post.gate ? 1 : 2;
        for (int index = 0; index < deposits; index++) {
            int across = index % 2 == 0 ? -7 : 7, depth = index < 2 ? 0 : 11;
            Block ore = index % 2 == 0 ? chromiumOre : manganeseOre;
            if (type == Post.gate) {
                across = rand.range(2);
                ore = rand.chance(0.5) ? manganeseOre : graphiticOre;
            } else if (type == Post.battery) {
                across = index == 2 ? rand.range(4) : across * wing;
                ore = index == 0 ? uraniumOre : index == 1 ? Blocks.oreTungsten : chromiumOre;
            } else if (type == Post.pump || type == Post.flame) {
                across = -wing * (index == 0 ? 6 : 11);
                depth = index == 0 ? -1 : 7;
                ore = index == 0 ? uraniumOre : manganeseOre;
            } else if (type == Post.flank) {
                across = index == 0 ? -5 : 5;
                depth = index == 0 ? -1 : 4;
                ore = index == 0 ? Blocks.oreTungsten : uraniumOre;
            }
            int col = midX + (horizontal ? front * depth : across);
            int row = midY + (horizontal ? across : front * depth);
            float angle = (horizontal ? 0 : 90) + rand.range(28f);
            ores.seam(ctx, rand, col, row, ore, angle, rand.random(13, 20));
            ores.ensureDeposit(ctx, rand, col, row, 4, ore, 4);
        }
    }

    private static boolean basin(Tiles tiles, int x, int y, int width, int height, Block liquid) {
        int left = x - width / 2, bottom = y - height / 2;
        for (int col = -2; col < width + 2; col++)
            for (int row = -2; row < height + 2; row++) {
                Tile tile = tiles.get(left + col, bottom + row);
                if (tile == null || tile.block() != Blocks.air || tile.floor().isLiquid || tile.floor() == darkRockVent || tile.floor() == darkMagmaRock)
                    return false;
            }
        for (int col = -2; col < width + 2; col++)
            for (int row = -2; row < height + 2; row++) {
                boolean edge = col < 0 || row < 0 || col >= width || row >= height;
                Tile tile = tiles.getn(left + col, bottom + row);
                tile.setFloor((edge ? metalTile10 : liquid).asFloor());
                if (tile.overlay().itemDrop != null) tile.setOverlay(Blocks.air);
            }
        return true;
    }
}

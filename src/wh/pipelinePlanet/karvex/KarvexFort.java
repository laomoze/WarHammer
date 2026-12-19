package wh.pipelinePlanet.karvex;

import arc.math.Rand;
import arc.math.geom.Geometry;
import arc.math.geom.Point2;
import arc.struct.*;
import mindustry.content.Blocks;
import mindustry.content.Items;
import mindustry.content.Liquids;
import mindustry.game.Schematic.Stile;
import mindustry.type.Item;
import mindustry.world.Block;
import mindustry.world.Edges;
import mindustry.world.Tile;
import mindustry.world.blocks.defense.ForceProjector;
import mindustry.world.blocks.defense.Wall;
import mindustry.world.blocks.defense.turrets.BaseTurret;
import mindustry.world.blocks.defense.turrets.ItemTurret;
import mindustry.world.blocks.defense.turrets.Turret;
import mindustry.world.blocks.distribution.Conveyor;
import mindustry.world.blocks.distribution.ItemBridge;
import mindustry.world.blocks.distribution.StackConveyor;
import mindustry.world.blocks.power.ConsumeGenerator;
import mindustry.world.blocks.power.PowerNode;
import mindustry.world.blocks.power.ThermalGenerator;
import mindustry.world.blocks.production.AttributeCrafter;
import mindustry.world.blocks.production.Drill;
import mindustry.world.blocks.production.GenericCrafter;
import mindustry.world.blocks.production.Pump;
import mindustry.world.blocks.storage.CoreBlock;
import mindustry.world.blocks.units.UnitFactory;
import mindustry.world.meta.Attribute;
import wh.content.WHBlocks;
import wh.content.WHItems;
import wh.content.WHLiquids;
import wh.entities.world.blocks.production.Quarry;
import wh.pipelinePlanet.karvex.KarvexBasePlan.Post;
import wh.pipelinePlanet.karvex.KarvexBasePlan.Role;
import wh.pipelinePlanet.karvex.KarvexBasePlan.Zone;
import wh.pipelinePlanet.karvex.KarvexLines.Bus;
import wh.pipelinePlanet.karvex.KarvexLines.Options;

import static mindustry.Vars.tilesize;

class KarvexFort {
    final KarvexBasePlan plan;
    final Options options;
    final int startPart;
    int dockRow;
    final Seq<Tile> pools = new Seq<>();
    final ObjectMap<Item, Seq<Tile>> mines = new ObjectMap<>();
    final Block belt, stack, pipe;
    private final Quarry quarry = (Quarry) WHBlocks.MechanicalQuarry;
    final Seq<Tile> land = new Seq<>(), vents = new Seq<>(), fields = new Seq<>();
    final GridBits drillPads;
    private final Seq<Stile> walls = new Seq<>();

    KarvexFort(KarvexBasePlan plan, Options options) {
        this.plan = plan;
        startPart = plan.parts.size;
        this.options = options;
        drillPads = new GridBits(plan.tiles.width, plan.tiles.height);
        belt = options.belts.find(options.allowed::contains);
        stack = options.stacks.find(options.allowed::contains);
        pipe = plan.lines.pipe;
    }

    void build(Zone area, long seed) {
        int midX = (area.left + area.right) / 2, midY = (area.bottom + area.top) / 2;
        Tile center = plan.tiles.get(midX, midY);
        if (center == null) return;
        if (area.warp) {
            KarvexWarp yard = new KarvexWarp(this, center, seed, area.gate);
            float supply = yard.build();
            for (int row = area.bottom; row <= area.top; row++)
                for (int col = area.left; col <= area.right; col++) {
                    Tile tile = plan.tiles.get(col, row);
                    if (tile.floor().liquidDrop != null) pools.add(tile);
                    if (!plan.free(tile)) continue;
                    land.add(tile);
                    if (tile.drop() != null) mines.get(tile.drop(), Seq::new).add(tile);
                }
            new KarvexFront(this, center).build(false, null, supply - load());
            airDefense();
            boostDrills();
            plan.reserve(area, false);
            power(center, new Seq<>(), area, supply);
            finish(area, center, false);
            return;
        }
        boolean occupied = false;
        Seq<Tile> heat = new Seq<>();
        for (int row = area.bottom; row <= area.top; row++)
            for (int col = area.left; col <= area.right; col++) {
                Tile tile = plan.tiles.get(col, row);
                if (tile == null) continue;
                if (plan.zones[tile.array()] != area) continue;
                if (tile.block() instanceof CoreBlock) occupied = true;
                if (tile.floor().liquidDrop != null) pools.add(tile);
                if (tile.floor().attributes.get(Attribute.steam) > 0f && fits(tile, WHBlocks.ventDistiller)
                        && WHBlocks.ventDistiller.sumAttribute(Attribute.steam, tile.x, tile.y) >= 9f) {
                    plan.add(tile, WHBlocks.ventDistiller, 0);
                    plan.registerVent(tile);
                    vents.add(tile);
                    plan.vents++;
                    continue;
                }
                if (plan.free(tile)) {
                    land.add(tile);
                    if (tile.floor().attributes.get(Attribute.heat) > 0f) heat.add(tile);
                }
            }

        Rand rand = new Rand(seed);
        for (int index = land.size - 1; index > 0; index--) land.swap(index, rand.random(index));
        land.sort(tile -> Math.abs(tile.x - midX) + Math.abs(tile.y - midY));
        for (Tile tile : land) {
            Item drop = tile.drop();
            if (drop != null) mines.get(drop, Seq::new).add(tile);
        }
        if (options.industrial) drillRows();
        boolean tanks = false;
        if (!occupied && options.tanks && (area.role == Role.armor || area.role == Role.auto) && !plan.tanks
                && plan.siliconRows > 0 && plan.steelRows > 0 && plan.alloyLines > 0
                && plan.graphite && plan.chromium && options.allowed.contains(WHBlocks.armorRouter)
                && plan.parts.contains(part -> part.block == WHBlocks.psychicConverter) && vents.size >= 7 && belt != null
                && options.allowed.contains(WHBlocks.lowResistanceConduit) && options.allowed.contains(WHBlocks.lowResistanceBridge)
                && options.allowed.contains(WHBlocks.steelPump) && (plan.modules.contains(zone -> zone.recipe.outputs.containsKey(Items.plastanium)) || pools.contains(tile -> tile.floor().liquidDrop == Liquids.oil))
                && pools.contains(tile -> tile.floor().liquidDrop == WHLiquids.orePromethium)) {
            KarvexArsenal arsenal = new KarvexArsenal(this);
            for (Tile tile : land) {
                if (plan.distance(tile, center) > 3) break;
                int mark = plan.parts.size;
                if (arsenal.build(tile)) {
                    plan.core = center = tile;
                    tanks = plan.tanks = true;
                    break;
                }
                plan.rollback(mark);
            }
        }
        boolean post = area.role == Role.outpost;
        boolean large = !post && (options.industrial || Math.min(area.right - area.left, area.top - area.bottom) >= 80);
        if (!occupied && !tanks && !post) {
            for (Tile tile : land) {
                if (plan.distance(tile, center) > 16) break;
                int mark = plan.parts.size;
                if (hub(tile)) {
                    plan.core = tile;
                    break;
                }
                plan.rollback(mark);
            }
        }
        boolean inbound = false;
        if (plan.core != null && !tanks) {
            center = plan.core;
            if (options.industrial) {
                for (int offset = -36; offset <= 36; offset++)
                    for (int lane = 0; lane < 3; lane++) {
                        Tile along = center.nearby(offset, lane), across = center.nearby(8 + lane, offset);
                        if (plan.inside(along)) plan.street.set(along.x, along.y);
                        if (plan.inside(across)) plan.street.set(across.x, across.y);
                    }
            }
            inbound = (options.industrial || plan.style != null) && belt != null && trunk(center);
        }
        float oilPower = options.industrial ? oilPlant(post) : 0f;
        if (plan.core != null && !tanks) {
            KarvexWorks works = new KarvexWorks(this);
            works.build(center, area.role != Role.basic);
            var choices = KarvexWorkshop.recipes();
            for (Zone district : plan.districts) {
                if (!area.contains(district)) continue;
                plan.reserve(district, false);
                if (choices.contains(district.recipe, true) && new KarvexWorkshop(this, works, district, district.recipe).build())
                    plan.failedDistricts--;
            }
            if (!inbound) {
                plan.graphite |= connectMine(Items.graphite, center);
                plan.chromium |= connectMine(WHItems.chromium, center);
            }
            if (area.role != Role.alloy && area.role != Role.armor) {
                choices.sort(recipe -> recipe.outputs.containsKey(Items.plastanium) && options.industrial ? -1
                        : recipe.outputs.containsKey(Items.silicon) ? 0 : recipe.outputs.containsKey(WHItems.manganeseSteel) ? 1
                        : recipe.outputs.containsKey(Items.plastanium) ? 2 : recipe.block.size + 3);
                if (options.industrial) KarvexWorkshop.park(this, works, area, choices);
                for (var recipe : choices) {
                    var product = recipe.outputs.keys().next();
                    if (plan.districts.contains(zone -> zone.recipe.outputs.containsKey(product))
                            || plan.modules.contains(zone -> (!options.industrial || area.contains(zone)) && zone.recipe.outputs.containsKey(product))
                            || product instanceof Item item && mines.containsKey(item)) continue;
                    if (!new KarvexWorkshop(this, works, area, recipe).build() || plan.style == null) continue;
                    Zone group = plan.modules.peek();
                    int col = (group.left + group.right) / 2, row = (group.bottom + group.top) / 2;
                    if (!options.industrial && plan.style.at(col, row, KarvexLayout.used) >= 6 && (product == Items.silicon || product == WHItems.manganeseSteel)) {
                        new KarvexWorkshop(this, works, area, recipe).build();
                    }
                }
                if (options.industrial) {
                    for (var recipe : choices) {
                        if (recipe.block != WHBlocks.siliconMixFurnace && recipe.block != WHBlocks.manganeseSteelFurnace)
                            continue;
                        Zone group = plan.modules.find(zone -> area.contains(zone) && zone.recipe == recipe);
                        if (group == null || plan.districts.contains(zone -> zone.recipe == recipe)) continue;
                        int left = Math.max(area.left, group.left - 17), bottom = Math.max(area.bottom, group.bottom - 17);
                        int right = Math.min(area.right, group.right + 17), top = Math.min(area.top, group.top + 17);
                        new KarvexWorkshop(this, works, new Zone(Role.auto, left, bottom, right, top), recipe).build();
                    }
                }
            }
        }
        if (pipe != null && options.allowed.contains(WHBlocks.steelPump) && options.allowed.contains(WHBlocks.armorFluidRouter)) {
            for (Tile tile : pools) {
                if (tile.floor().liquidDrop != WHLiquids.orePromethium) continue;
                int mark = plan.parts.size;
                if (flame(tile, tile.x < center.x ? -1 : 1)) continue;
                plan.rollback(mark);
            }
        }
        if (!large && !post && belt != null && options.allowed.contains(WHBlocks.armorRouter)) {
            for (Item item : new Item[]{WHItems.chromium, WHItems.manganese}) {
                IntIntMap scores = new IntIntMap();
                Seq<Tile> sites = new Seq<>();
                for (Tile tile : land) {
                    if (tile.drop() != item) continue;
                    int count = coverage(tile, item, quarry.areaSize);
                    if (count < 24) continue;
                    sites.add(tile);
                    scores.put(tile.array(), count + (fields.contains(other -> other.x == tile.x) ? 18 : 0));
                }
                sites.sort(tile -> -scores.get(tile.array(), 0));
                for (Tile site : sites) {
                    if (fields.contains(other -> Math.abs(other.x - site.x) < 11 && Math.abs(other.y - site.y) < 11)
                            || coverage(site, item, quarry.areaSize) < 24) continue;
                    int mark = plan.parts.size;
                    if (battery(site, item, site.y < center.y ? -1 : 1)) {
                        fields.add(site);
                        int side = site.y < center.y ? -1 : 1;
                        int rich = coverage(site, item, quarry.areaSize);
                        flank(site, side, 1, Math.min(6, 3 + rich / 20));
                        if (rich >= 45) flank(site, side, -1, Math.min(6, rich / 15));
                        plan.joins++;
                    } else plan.rollback(mark);
                }
            }
        }
        for (Tile field : fields) {
            for (int dx = -5; dx <= 5; dx++)
                for (int dy = -5; dy <= 5; dy++) plan.zones[field.nearby(dx, dy).array()] = null;
        }
        // 无热区要给铀钻和两排衰变机组留位置。
        boolean expand = options.industrial || heat.any() || vents.contains(tile -> plan.layout[tile.array()].block == WHBlocks.ventDistiller);
        if (expand && options.allowed.contains(WHBlocks.armorJunction)) {
            int axis = center.y;
            for (Tile left : fields) {
                int dir = left.y < axis ? 1 : -1;
                Tile right = fields.min(tile -> tile.x - left.x >= 19 && tile.x - left.x <= 51
                                && Math.abs(tile.y - left.y) <= 10 && tile.drop() != left.drop() && (axis - tile.y) * dir >= 20,
                        tile -> tile.x - left.x + Math.abs(tile.y - left.y) * 2);
                if (right == null) continue;
                if (!fits(left.nearby(0, dir * 7), quarry) || !fits(right.nearby(0, dir * 7), quarry)) continue;
                int mark = plan.parts.size;
                search:
                for (int count = Math.min(6, (right.x - left.x - 4) / 3); count >= 3; count--) {
                    for (int gap = 10; gap <= 17; gap++) {
                        if (crossbar(left, right, dir, gap, count)) break search;
                        plan.rollback(mark);
                    }
                }
            }
        }
        for (Tile top : fields) {
            if (top.y < center.y) continue;
            Tile bottom = fields.min(tile -> tile.x == top.x && tile.y < top.y - 22 && tile.drop() != top.drop(), tile -> top.y - tile.y);
            if (bottom == null) continue;
            int mark = plan.parts.size;
            if (!steel(top, bottom)) plan.rollback(mark);
        }
        for (int index = startPart, end = plan.parts.size; index < end; index++) {
            Stile part = plan.parts.get(index);
            if (part.block == quarry && plan.supply(plan.tiles.getn(part.x, part.y))) plan.cooled++;
        }
        float fuelPower = 0f;
        Seq<Tile> pads = new Seq<>();
        if (options.industrial) {
            int mark = plan.parts.size, wallMark = walls.size;
            int ready = Math.min(20, land.count(tile -> tile.overlay().itemDrop != null && plan.free(tile)) / 16);
            float extra = post ? (area.post == Post.foundry || area.post == Post.battery ? 6000f : 3800f) : 6500f + ready * 1200f;
            fuelPower = oilPower + fuel(center, (load() + extra) * 1.2f - oilPower, true);
            // 小站先试排，等炮和冷却接完再按实耗确定机组数。
            if (post) {
                for (int index = mark; index < plan.parts.size; index++) {
                    Stile part = plan.parts.get(index);
                    plan.tiles.getn(part.x, part.y).getLinkedTilesAs(part.block, tile -> pads.add(tile));
                }
                plan.rollback(mark);
                walls.truncate(wallMark);
                for (Tile tile : pads) plan.reserved.set(tile.x, tile.y);
            }
        }
        if ((large || post || options.industrial) && belt != null && options.allowed.contains(WHBlocks.armorRouter)) {
            new KarvexFront(this, center).build(!expand, post ? area.post : null, fuelPower / 1.2f - load());
        }
        if (plan.core != null) {
            airDefense();
            if (!tanks) haul(center, expand);
        }
        if ((post || plan.style != null && plan.core != null) && !tanks && pipe != null && vents.any()) coolGuns();
        if (options.industrial && pipe != null) boostDrills();
        for (Tile tile : pads) plan.reserved.set(tile.x, tile.y, false);
        power(center, heat, area, post ? oilPower : fuelPower);
        if (!options.industrial) for (Zone module : plan.modules) {
            if (area.contains(module)) frame(module.left, module.bottom, module.right, module.top);
        }
        if (options.industrial && plan.core != null && !tanks) {
            frame(center.x - 5, center.y - 5, center.x + 4, center.y + 9);
        } else if (plan.core != null && !tanks) {
            // 出兵口已经留空。墙沿硅炉、核心和部队工厂分段，遇到管带就让行。
            for (int col : new int[]{-10, -4, 4}) {
                for (int row = -7; row <= 7; row += 2) wall(center, col, row);
            }
            for (int col = -10; col <= 4; col += 2) {
                wall(center, col, -7);
                wall(center, col, 7);
                if (col < -4) wall(center, col, 0);
            }
        }
        finish(area, center, post);
    }

    private void finish(Zone area, Tile center, boolean post) {
        if (options.industrial) straighten(area);
        for (Stile wall : walls) {
            Tile tile = plan.tiles.get(wall.x, wall.y);
            plan.add(tile, wall.block, 0);
            plan.walls++;
        }
        if (!options.industrial && (fields.any() || plan.core != null || post && plan.parts.size > startPart))
            perimeter(area, center);
        for (int index = startPart; index < plan.parts.size; index++) {
            Stile part = plan.parts.get(index);
            if (part.block instanceof Drill || part.block == quarry) plan.drills++;
            if (part.block instanceof BaseTurret) plan.guns++;
            if (KarvexRecipes.get().factories.containsKey(part.block)) plan.factories++;

        }
    }

    // 核心左侧给空军供料，右侧三条回仓带可以直行，也可以一起转向矿区。
    private boolean trunk(Tile core) {
        int[] scores = new int[3], lengths = new int[3];
        for (int turn = -1; turn <= 1; turn++) {
            int score = 0;
            for (int step = 3; step <= 46; step++) {
                int col = turn == 0 ? step : Math.min(step, 10), row = turn * (step - col);
                boolean free = true;
                for (int lane = 0; lane < 3; lane++) {
                    Tile pad = step <= 10 || turn == 0 ? core.nearby(col, lane) : core.nearby(8 + lane, row + 1 + turn);
                    if (!plan.free(pad)) free = false;
                }
                if (!free) break;
                int axis = step == col ? KarvexLayout.horizontal : KarvexLayout.vertical;
                score += 1 + (plan.style == null ? 0 : plan.style.at(core.x + col, core.y + row, axis));
                if (options.industrial && turn == 0) score += 3;
                if (step >= 21) {
                    scores[turn + 1] = score;
                    lengths[turn + 1] = step;
                }
            }
        }
        for (int attempt = 0; attempt < 3; attempt++) {
            int best = scores[1] >= scores[0] ? 1 : 0;
            if (scores[2] > scores[best]) best = 2;
            if (scores[best] == 0) break;
            scores[best] = 0;
            int turn = best - 1;
            for (int end = lengths[best]; end >= 21; end -= 12) {
                int mark = plan.parts.size;
                if (!dock(core.nearby(3, -1))) return false;
                Tile[] ports = new Tile[3];
                for (int lane = 0; lane < 3; lane++) {
                    int corner = turn == 0 ? end : 9 + turn * (1 - lane);
                    for (int col = 3; col <= corner; col++) plan.add(core.nearby(col, lane), belt, 2);
                    int stop = turn == 0 ? lane : 1 + turn * (end - 9);
                    for (int row = lane; row != stop; ) {
                        row += turn;
                        plan.add(core.nearby(corner, row), belt, turn > 0 ? 3 : 1);
                    }
                    ports[lane] = core.nearby(corner, stop);
                }
                if (connectMine(Items.graphite, ports[1], 52) && connectMine(WHItems.chromium, ports[0], 52)
                        && connectMine(WHItems.manganese, ports[2], 52)) {
                    dockRow = -1;
                    plan.graphite = plan.chromium = true;
                    return true;
                }
                plan.rollback(mark);
            }
        }
        return false;
    }

    void collect(Tile core) {
        Tile dock = core.nearby(3, dockRow);
        int mark = plan.parts.size;
        if (!dock(dock)) return;
        Seq<Tile> trunk = Seq.with(dock);
        for (int index = startPart; index < mark; index++) {
            Stile part = plan.parts.get(index);
            boolean gate = part.block == WHBlocks.basicOverflowGate;
            if (!gate && part.block != WHBlocks.psychicConverter && part.block != WHBlocks.heavyCuttingDrill
                    && part.block != WHBlocks.plastaniumCompressor) continue;
            Tile source = plan.tiles.getn(part.x, part.y);
            IntIntMap ports = new IntIntMap();
            Point2[] edges = Edges.getEdges(part.block.size), inside = Edges.getInsideEdges(part.block.size);
            for (int edge = 0; edge < edges.length; edge++) {
                if (gate && edges[edge].x != 0) continue;
                Tile port = source.nearby(edges[edge]);
                if (plan.free(port)) ports.put(port.array(), port.relativeTo(source.nearby(inside[edge])));
            }
            if (ports.size == 0) continue;
            bridge(trunk, ports);
        }
        if (trunk.size == 1) plan.rollback(mark);
    }

    boolean dock(Tile dock) {
        if (dock == null || !options.allowed.contains(WHBlocks.lowResistanceBridge)) return false;
        Stile part = plan.layout[dock.array()];
        return part == null ? place(dock, WHBlocks.lowResistanceBridge, 0) : part.block == WHBlocks.lowResistanceBridge && part.config == null;
    }

    // 厂区的成品沿街走直带，进核心前才合到回仓桥上。
    boolean returnLine(Tile source, Tile dock, Item product) {
        Tile core = plan.core;
        int dx = source.x - core.x, dy = source.y - core.y;
        boolean west = dx <= -12 && Math.abs(dy) < 24;
        int dir = west ? 2 : dy > 0 ? 1 : 3;
        int start = west ? 7 : dir == 1 ? 3 : 1;
        int length = west ? -dx : Math.abs(dy);
        if (length < start + 5 || length > 40 || !west && Math.abs(dx - 9) > 22) return false;
        int mark = plan.parts.size;
        int stepX = Geometry.d4x(dir), stepY = Geometry.d4y(dir);
        for (int index = 0; index < 3; index++) {
            int lane = (west ? dy > 1 : dx > 9) ? 2 - index : index;
            Tile port = core.nearby(west ? -start : 8 + lane, west ? lane : stepY * start);
            if (!plan.free(port)) continue;
            Tile end = port;
            boolean clear = true;
            for (int step = start; step < length; step++) {
                end = end.nearby(dir);
                if (!place(end, belt, (dir + 2) % 4)) {
                    clear = false;
                    break;
                }
                for (int edge : new int[]{-1, 1}) {
                    Tile side = end.nearby(stepY * edge, stepX * edge);
                    Stile other = side == null ? null : plan.layout[side.array()];
                    if (other != null && (other.block instanceof Drill || other.block instanceof GenericCrafter
                            || other.block == WHBlocks.armorRouter || other.block == WHBlocks.steelUnloader))
                        clear = false;
                }
                if (!clear) break;
            }
            if (clear && plan.lines.connect(source, new Bus(end, product, plan.lines.capacity), plan.lines.capacity)) {
                IntIntMap ports = new IntIntMap();
                ports.put(port.array(), dir);
                if (bridge(Seq.with(dock), ports)) return true;
            }
            plan.rollback(mark);
        }
        return false;
    }

    boolean bridge(Seq<Tile> trunk, IntIntMap ports) {
        Tile dock = trunk.first();
        ItemBridge bridge = (ItemBridge) WHBlocks.lowResistanceBridge;
        // 从回仓干线反向找桥位，分支共用已有桥，转弯只占一个格子。
        Seq<Tile> queue = trunk.copy();
        IntIntMap next = new IntIntMap();
        Tile end = null;
        search:
        for (int cursor = 0; cursor < queue.size && cursor < 900; cursor++) {
            Tile target = queue.get(cursor);
            for (int dir = 0; dir < 4; dir++) {
                if (target == dock && dir == 2) continue;
                for (int length = bridge.range; length > 0; length--) {
                    Tile tile = target.nearby(Geometry.d4x(dir) * length, Geometry.d4y(dir) * length);
                    if (!plan.free(tile) || next.containsKey(tile.array())) continue;
                    if (ports.get(tile.array(), -1) == (dir + 2) % 4) continue;
                    // 中继桥挨着卸载器也会收货，不能从中间工段偷料。
                    if (!ports.containsKey(tile.array())) {
                        boolean clear = true;
                        for (int side = 0; side < 4; side++) {
                            Tile near = tile.nearby(side);
                            Stile part = near == null ? null : plan.layout[near.array()];
                            if (part != null && (part.block instanceof Drill || part.block instanceof GenericCrafter
                                    || part.block == WHBlocks.basicUnloader || part.block == WHBlocks.steelUnloader
                                    || part.block == WHBlocks.armorRouter || part.block == WHBlocks.trackDriverPoint)) {
                                clear = false;
                                break;
                            }
                        }
                        if (!clear) continue;
                    }
                    next.put(tile.array(), target.array());
                    if (ports.containsKey(tile.array())) {
                        end = tile;
                        break search;
                    }
                    queue.add(tile);
                }
            }
        }
        if (end == null) return false;
        while (end != dock && plan.free(end)) {
            Tile target = plan.tiles.geti(next.get(end.array(), -1));
            plan.add(end, bridge, 0);
            plan.parts.peek().config = new Point2(target.x - end.x, target.y - end.y);
            trunk.add(end);
            end = target;
        }

        return true;
    }

    private void haul(Tile core, boolean expand) {
        Tile dock = core.nearby(3, dockRow);
        ItemBridge bridge = (ItemBridge) WHBlocks.lowResistanceBridge;
        if (fields.isEmpty() || dock == null || plan.layout[dock.array()] == null || plan.layout[dock.array()].block != bridge)
            return;
        for (int side : new int[]{-1, 1}) {
            int mark = plan.parts.size;
            Tile port = null;
            for (int step = bridge.range; step >= 12; step--) {
                Tile site = dock.nearby(0, step * side);
                if (!place(site, bridge, 0)) continue;
                plan.parts.peek().config = new Point2(0, -step * side);
                port = site;
                break;
            }
            if (port == null) continue;
            Bus bus = new Bus(port, fields.first().drop(), plan.lines.capacity);
            // 只并入回仓带。炮排有独立采石场，不和核心抢弹药。
            for (Tile field : fields) {
                if ((field.y - core.y) * side < 15 || bus.left < 2f) continue;
                int before = plan.parts.size;
                Tile mine = field.nearby(0, -side * 7);
                if (!place(mine, quarry, side == 1 ? 1 : 3)) continue;
                if (!plan.lines.connect(mine, bus, 2f)) plan.rollback(before);
            }
            // 余矿就近并入回仓干线，不挤占工厂的原料口。
            if (expand) for (Item item : new Item[]{Items.tungsten, WHItems.oreSand, Items.sand, Items.graphite}) {
                if (bus.left < 1f) break;
                connectMine(item, port, 36, bus);
            }
            if (bus.taps.isEmpty()) plan.rollback(mark);
        }
    }

    private boolean hub(Tile site) {
        if (belt == null || !place(site, WHBlocks.strongholdCore, 0)) return false;
        boolean air = options.industrial && plan.cores.size % 2 == 1;
        for (int side : new int[]{-1, 1}) {
            if (side > 0 && options.industrial && options.allowed.contains(WHBlocks.lowResistanceConduit)) {
                int mark = plan.parts.size;
                if (new KarvexArsenal(this).aircraft(site)) continue;
                plan.rollback(mark);
            }
            int row = side < 0 ? -2 : 3;
            Block factory = air && side < 0 ? WHBlocks.airFactory : WHBlocks.groundFactory;
            var recipe = ((UnitFactory) factory).plans.first();
            for (int offset = -1; offset <= 1; offset++) {
                if (!place(site.nearby(offset, row), WHBlocks.basicUnloader, 0)) return false;
                plan.parts.peek().config = recipe.requirements[offset + 1].item;
            }
            Tile at = site.nearby(0, row + side * 2);
            if (!place(at, factory, side < 0 ? 3 : 1)) return false;
            plan.parts.peek().config = 0;
            for (int step = 2; step <= 6; step++) {
                for (int offset = -1; offset <= 1; offset++)
                    if (!plan.free(at.nearby(offset, side * step))) return false;
            }
        }
        for (int offset = -1; offset <= 1; offset++) {
            for (int row = 6; row <= 10; row++) {
                plan.zones[site.nearby(offset, -row).array()] = null;
                plan.zones[site.nearby(offset, row + 1).array()] = null;
            }
        }
        return true;
    }


    // 同一条矿脉先找能并排落下的钻位，中间留一格出矿或走加速液。
    private void drillRows() {
        GridBits taken = new GridBits(plan.tiles.width, plan.tiles.height);
        for (var entry : mines) {
            taken.clear();
            Item item = entry.key;
            int size = item == Items.sand || item == WHItems.oreSand ? WHBlocks.sandExcavator.size : WHBlocks.lavaDrill.size;
            int pitch = size + 1, min = size == 4 ? 12 : 6;
            IntIntMap counts = new IntIntMap();
            Seq<Tile> sites = new Seq<>();
            for (Tile tile : entry.value) {
                int count = coverage(tile, item, size);
                if (count < min) continue;
                counts.put(tile.array(), count);
                sites.add(tile);
            }
            sites.sort(tile -> -counts.get(tile.array(), 0));
            for (Tile tile : sites) {
                if (taken.get(tile.x, tile.y)) continue;
                int best = 0, axis = -1;
                for (int dir = 0; dir < 2; dir++) {
                    int score = 0;
                    for (int step : new int[]{-pitch, pitch}) {
                        Tile next = tile.nearby(Geometry.d4x(dir) * step, Geometry.d4y(dir) * step);
                        if (next != null && !taken.get(next.x, next.y)) score += counts.get(next.array(), 0);
                    }
                    if (score > best) {
                        best = score;
                        axis = dir;
                    }
                }
                if (axis < 0) continue;
                for (int step = -pitch; step <= pitch; step += pitch) {
                    Tile pad = tile.nearby(Geometry.d4x(axis) * step, Geometry.d4y(axis) * step);
                    if (pad == null || taken.get(pad.x, pad.y) || !counts.containsKey(pad.array())) continue;
                    drillPads.set(pad.x, pad.y);
                    for (int dx = -size; dx <= size; dx++)
                        for (int dy = -size; dy <= size; dy++) {
                            if (plan.tiles.in(pad.x + dx, pad.y + dy)) taken.set(pad.x + dx, pad.y + dy);
                        }
                }
            }
        }
    }

    int coverage(Tile tile, Item item, int size) {
        int count = 0, start = -(size - 1) / 2;
        for (int dx = start; dx < start + size; dx++) {
            for (int dy = start; dy < start + size; dy++) {
                Tile pad = tile.nearby(dx, dy);
                if (!plan.inside(pad) || plan.layout[pad.array()] != null || pad.block() != Blocks.air) return 0;
                Item drop = size == quarry.areaSize ? pad.overlay().itemDrop : pad.drop();
                if (drop == item) count++;
                else if (drop != null && !drop.lowPriority) return 0;
            }
        }
        return count;
    }

    boolean connectMine(Item item, Tile target) {
        return connectMine(item, target, 48);
    }

    boolean connectMine(Item item, Tile target, int range) {
        return connectMine(item, target, range, new Bus(target, item, plan.lines.capacity));
    }

    boolean connectMine(Item item, Tile target, int range, Bus bus) {
        Seq<Tile> ore = mines.get(item);
        if (ore == null) return false;
        Seq<Tile> sites = ore.select(tile -> plan.distance(tile, target) < range && plan.free(tile)
                && (!options.industrial || plan.core == null || Math.max(Math.abs(tile.x - plan.core.x), Math.abs(tile.y - plan.core.y)) <= 55));
        if (options.industrial) {
            IntIntMap scores = new IntIntMap();
            int size = item == Items.sand ? WHBlocks.sandExcavator.size : WHBlocks.lavaDrill.size;
            for (Tile tile : sites) {
                int offset = Math.min(Math.abs(tile.x - target.x), Math.abs(tile.y - target.y));
                int score = plan.distance(tile, target) - 2 * coverage(tile, item, size);
                if (drillPads.get(tile.x, tile.y)) score -= 15;
                if (offset <= 1) score -= 5;
                scores.put(tile.array(), score);
            }
            sites.sort(tile -> scores.get(tile.array(), 0));
        } else sites.sort(tile -> plan.distance(tile, target));
        int attempts = 0;
        for (Block block : new Block[]{WHBlocks.lavaDrill, WHBlocks.sandExcavator, WHBlocks.electronicPneumaticDrill}) {
            Drill drill = (Drill) block;
            if ((item == Items.sand && block == WHBlocks.lavaDrill) || item.hardness > drill.tier) continue;
            int min = block.size == 4 ? 12 : block.size == 3 ? 6 : 1;
            for (Tile tile : sites) {
                int count = coverage(tile, item, block.size);
                if (count < min || !drill.canMine(tile) || !place(tile, block, 0)) continue;
                int mark = plan.parts.size - 1;
                float rate = count * 60f / drill.getDrillTime(item);
                if ((options.industrial || bus.taps.isEmpty() || rate <= bus.left) && plan.lines.connect(tile, bus, rate))
                    return true;
                if (++attempts >= 10) {
                    plan.rollback(mark);
                    return false;
                }
                plan.rollback(mark);
            }
        }
        return false;
    }


    private boolean battery(Tile site, Item item, int side) {
        // 同一片矿从两面采，先汇流再打包。卸载器只放在装货端之后。
        if (!place(site.nearby(-7, 0), quarry, 0) || !place(site.nearby(0, side * 7), quarry, side < 0 ? 1 : 3))
            return false;
        int outward = side > 0 ? 1 : 3;
        for (int row = 2; row < 9; row++) if (!place(site.nearby(-7, side * row), belt, outward)) return false;
        boolean packed = stack != null && options.packLong;
        for (int offset = -7; offset <= 8; offset++) {
            boolean tap = offset >= -6 && offset % 2 == 0;
            Block block = packed && offset >= 0 ? stack : tap ? WHBlocks.armorRouter : belt;
            if (!place(site.nearby(offset, side * 9), block, 0)) return false;
            if (!tap) continue;
            if (!place(site.nearby(offset, side * 10), block == stack ? WHBlocks.steelUnloader : belt, outward))
                return false;
            if (block == stack) plan.parts.peek().config = item;
            if (!place(site.nearby(offset, side > 0 ? 11 : -12), item == WHItems.chromium ? WHBlocks.AutoGun : WHBlocks.Crush, 0))
                return false;
        }
        for (int offset = -8; offset <= 10; offset += 2) wall(site, offset, side > 0 ? 13 : -14);
        for (int row = 9; row < 13; row += 2) {
            wall(site, -9, side > 0 ? row : -row - 1);
            wall(site, 10, side > 0 ? row : -row - 1);
        }
        return true;
    }

    private void flank(Tile field, int side, int face, int count) {
        // 侧翼与正面共用一个矿场，短支路在炮排背后取弹。
        Block gun = field.drop() == WHItems.chromium ? WHBlocks.AutoGun : WHBlocks.Crush;
        for (; count >= 3; count--) {
            int mark = plan.parts.size;
            int first = 1 - count / 2 * gun.size;
            int last = first + (count - 1) * gun.size;
            boolean ok = face < 0 || place(field.nearby(7, 0), quarry, 2);
            for (int row = first; row <= last && ok; row++) {
                boolean tap = (row - first) % gun.size == 0;
                int dir = row == first || row == last ? (face < 0 ? 2 : 0) : row > 0 ? 1 : 3;
                ok = place(field.nearby(face * 9, side * row), row == 0 || tap && row != first && row != last ? WHBlocks.armorRouter : belt,
                        side < 0 && dir % 2 == 1 ? 4 - dir : dir);
                if (tap && ok) ok = place(field.nearby(face * 10, side * row), belt, face < 0 ? 2 : 0)
                        && place(field.nearby(face < 0 ? -12 : 11, side * row - (side < 0 ? 1 : 0)), gun, 0);
            }
            if (ok) {
                for (int row = first - 1; row <= last + 2; row += 2)
                    wall(field, face < 0 ? -14 : 13, side * row - (side < 0 ? 1 : 0));
                plan.joins++;
                return;
            }
            plan.rollback(mark);
        }
    }

    private boolean crossbar(Tile left, Tile right, int dir, int gap, int count) {
        int width = right.x - left.x;
        int height = Math.max(left.y * dir, right.y * dir) + gap;
        int turn = dir > 0 ? 1 : 3;
        if (!place(left.nearby(0, dir * 7), quarry, (turn + 2) % 4)
                || !place(right.nearby(0, dir * 7), quarry, (turn + 2) % 4)) return false;
        for (int row = left.y * dir + 9; row < height; row++)
            if (!place(plan.tiles.get(left.x, row * dir), belt, turn)) return false;
        for (int row = right.y * dir + 9; row <= height; row++)
            if (!place(plan.tiles.get(right.x, row * dir), belt, turn)) return false;

        // 两条反向原料带隔三格分料，成品从炉后汇到一条炮排上。
        int first = (width - (count - 1) * 3) / 2, last = first + (count - 1) * 3;
        Tile start = plan.tiles.get(left.x, height * dir);
        if (start == null) return false;
        for (int col = 0; col <= width; col++) {
            boolean tap = col >= first && col <= last && (col - first) % 3 == 0;
            boolean back = col > first && col <= last + 1 && (col - first) % 3 == 1;
            if (col <= last && !place(start.nearby(col, 0), tap && col != last ? WHBlocks.armorRouter : belt, col == last ? turn : 0))
                return false;
            if (col > first || tap) {
                Block block = tap ? WHBlocks.armorJunction : back && col > first + 1 ? WHBlocks.armorRouter : belt;
                if (!place(start.nearby(col, dir), block, col == first + 1 ? turn : 2)) return false;
            }
            if ((tap || back) && !place(start.nearby(col, 2 * dir), belt, turn)) return false;
            if (tap && !place(start.nearby(col, dir > 0 ? 3 : -4), WHBlocks.manganeseSteelFurnace, 0)) return false;
        }
        int end = last + 1;
        for (int col = first; col <= end; col++) {
            boolean tap = (end - col) % WHBlocks.Blade.size == 0;
            if (!place(start.nearby(col, dir * 5), tap && col != end ? WHBlocks.armorRouter : belt, col == end ? turn : 0))
                return false;
            if (tap && (!place(start.nearby(col, dir * 6), belt, turn)
                    || !place(start.nearby(col, dir * 8), col == end ? WHBlocks.SSWord : WHBlocks.Blade, 0)))
                return false;
        }
        for (int col = first - 2; col <= end + 2; col += 2) wall(start, col, dir > 0 ? 10 : -11);
        for (int row = 2; row < 10; row += 2) {
            wall(start, first - 3, dir > 0 ? row : -row - 1);
            wall(start, end + 2, dir > 0 ? row : -row - 1);
        }
        plan.joins += count;
        return true;
    }

    private boolean steel(Tile top, Tile bottom) {
        // 两端各加一座同场采石机，锰、铬分两排进炉，成品直接送炮。
        if (!place(top.nearby(0, -7), quarry, 1) || !place(bottom.nearby(0, 7), quarry, 3)) return false;
        int row = (top.y + bottom.y) / 2;
        for (int side : new int[]{-1, 1}) {
            int col = top.x + side;
            Tile furnace = plan.tiles.get(col + (side < 0 ? -1 : 0), row);
            if (!place(furnace, WHBlocks.manganeseSteelFurnace, 0)) return false;
            if (!place(plan.tiles.get(col + 3 * side, row), side < 0 ? WHBlocks.Blade : WHBlocks.SSWord, 0))
                return false;
            for (int line = bottom.y + 9; line < row; line++)
                if (!place(plan.tiles.get(col, line), belt, 1)) return false;
            for (int line = top.y - 9; line > row + 1; line--)
                if (!place(plan.tiles.get(col, line), belt, 3)) return false;
        }
        for (int offset = -2; offset <= 2; offset += 2) {
            wall(top, -7, row - top.y + offset);
            wall(top, 6, row - top.y + offset);
        }
        return true;
    }

    private boolean flame(Tile pump, int side) {
        for (int dx = 0; dx < 2; dx++)
            for (int dy = 0; dy < 2; dy++) {
                Tile pad = pump.nearby(dx, dy);
                if (!plan.inside(pad) || pad.block() != Blocks.air || plan.layout[pad.array()] != null
                        || pad.floor().liquidDrop != WHLiquids.orePromethium || pad.overlay() != Blocks.air)
                    return false;
            }
        plan.add(pump, WHBlocks.steelPump, 0);
        int col = side < 0 ? -1 : 2;
        for (int row = -3; row <= 3; row++) {
            if (!place(pump.nearby(col, row), row == 0 ? WHBlocks.armorFluidRouter : pipe, row < 0 ? 3 : 1))
                return false;
        }
        for (int row : new int[]{-4, 4}) {
            if (!place(pump.nearby(col, row), pipe, side > 0 ? 0 : 2) || !place(pump.nearby(col + 3 * side, row), WHBlocks.RoaringFlame, 0))
                return false;
        }
        for (int row = -7; row < 7; row += 2) wall(pump, col + (side < 0 ? -7 : 6), row);
        plan.supplied += 2;
        return true;
    }

    void frame(int left, int bottom, int right, int top) {
        Tile corner = plan.tiles.get(left, bottom);
        if (corner == null) return;
        int width = right - left + 1, height = top - bottom + 1;
        for (int col = -2; col < width; col += 2) {
            wall(corner, col, -2);
            wall(corner, col, height);
        }
        for (int row = -2; row <= height + 1; row += 2) {
            wall(corner, -2, Math.min(row, height));
            wall(corner, width, Math.min(row, height));
        }
    }

    void wall(Tile site, int dx, int dy) {
        Tile tile = site.nearby(dx, dy);
        if (tile == null) return;
        if (options.industrial) {
            walls.add(new Stile(WHBlocks.largeImprovedSteelWall, tile.x, tile.y, null, (byte) 0));
            if (plan.core != null) for (int col = 0; col < 2; col++)
                for (int row = 0; row < 2; row++) {
                    Tile near = tile.nearby(col, row);
                    if (plan.inside(near) && !plan.street.get(near.x, near.y)) plan.divider.set(near.x, near.y);
                }
            return;
        }
        if (fits(tile, WHBlocks.largeImprovedSteelWall)) {
            tile.getLinkedTilesAs(WHBlocks.largeImprovedSteelWall, near -> plan.boundary.set(near.x, near.y));
            walls.add(new Stile(WHBlocks.largeImprovedSteelWall, tile.x, tile.y, null, (byte) 0));
        } else {
            for (int col = 0; col < 2; col++)
                for (int row = 0; row < 2; row++) {
                    Tile near = tile.nearby(col, row);
                    if (!plan.free(near)) continue;
                    plan.boundary.set(near.x, near.y);
                    walls.add(new Stile(WHBlocks.improvedSteelWall, near.x, near.y, null, (byte) 0));
                }
        }
    }

    // 墙先按整段算，穿墙的带子和管道只占自己的格子，不把整段切碎。
    private void straighten(Zone area) {
        int width = area.right - area.left + 1, height = area.top - area.bottom + 1;
        GridBits frame = new GridBits(width, height), solid = new GridBits(width, height);
        GridBits used = new GridBits(width, height), fill = new GridBits(width, height);
        for (Stile wall : walls) {
            int left = wall.x - area.left, bottom = wall.y - area.bottom;
            for (int col = left; col <= left + 1; col++)
                for (int row = bottom; row <= bottom + 1; row++) {
                    if (col >= 0 && row >= 0 && col < width && row < height) frame.set(col, row);
                }
        }
        walls.clear();
        for (int row = 0; row < height; row++)
            for (int col = 0; col < width; col++) {
                Tile tile = plan.tiles.get(area.left + col, area.bottom + row);
                if (tile == null) continue;
                Stile part = plan.layout[tile.array()];
                if (part != null) used.set(col, row);
                if (part != null && part.block.size >= 2) solid.set(col, row);
            }
        // 两侧有成排建筑或墙基才填窄缝。独立矿点、长管和电塔不单独圈墙。
        for (int axis = 0; axis < 2; axis++) {
            int span = axis == 0 ? width : height, depth = axis == 0 ? height : width;
            GridBits slots = new GridBits(width, height);
            for (int row = 0; row < depth; row++) {
                int last = -10, edge = -10;
                for (int col = 0; col < span; col++) {
                    int dx = axis == 0 ? col : row, dy = axis == 0 ? row : col;
                    boolean wall = frame.get(dx, dy);
                    if (wall) {
                        if (col - edge <= 7) for (int step = edge + 1; step < col; step++) {
                            fill.set(axis == 0 ? step : row, axis == 0 ? row : step);
                        }
                        edge = col;
                        fill.set(dx, dy);
                    }
                    if (!wall && !used.get(dx, dy) && !solid.get(dx, dy)) continue;
                    if (!area.warp && col - last > 1 && col - last <= 4) {
                        int prevX = axis == 0 ? last : row, prevY = axis == 0 ? row : last;
                        boolean divider = wall || frame.get(prevX, prevY);
                        boolean machine = solid.get(dx, dy) || solid.get(prevX, prevY);
                        if (divider || machine || col - last == 2) {
                            for (int step = last + 1; step < col; step++)
                                slots.set(axis == 0 ? step : row, axis == 0 ? row : step);
                        }
                    }
                    last = col;
                }
            }
            for (int row = 0; row < height; row++)
                for (int col = 0; col < width; col++) {
                    if (!slots.get(col, row)) continue;
                    int dx = axis, dy = 1 - axis;
                    if (slots.get(col + dx, row + dy) || slots.get(col - dx, row - dy)
                            || frame.get(col + dx, row + dy) || frame.get(col - dx, row - dy)) fill.set(col, row);
                }
        }
        for (int row = 0; row < height; row++)
            for (int col = 0; col < width; col++) {
                if (!fill.get(col, row)) continue;
                Tile tile = plan.tiles.get(area.left + col, area.bottom + row);
                if (!plan.free(tile) || plan.street.get(tile.x, tile.y)) fill.set(col, row, false);
            }
        for (int row = 0; row < height; row++)
            for (int col = 0; col < width; col++) {
                if (!fill.get(col, row)) continue;
                Tile tile = plan.tiles.getn(area.left + col, area.bottom + row);
                if (!plan.free(tile)) continue;
                boolean big = fill.get(col + 1, row) && fill.get(col, row + 1) && fill.get(col + 1, row + 1)
                        && fits(tile, WHBlocks.largeImprovedSteelWall);
                plan.add(tile, big ? WHBlocks.largeImprovedSteelWall : WHBlocks.improvedSteelWall, 0);
                plan.walls++;
            }
    }

    private void airDefense() {
        Seq<Stile> guns = new Seq<>(), targets = new Seq<>();
        for (int index = startPart; index < plan.parts.size; index++) {
            Stile part = plan.parts.get(index);
            if (part.block == WHBlocks.AutoGun || part.block == WHBlocks.Crush) guns.add(part);
            if (part.block instanceof CoreBlock || part.block instanceof ThermalGenerator || part.block == WHBlocks.heavyCuttingDrill
                    || KarvexRecipes.get().factories.containsKey(part.block)) targets.add(part);
        }
        Drill drill = (Drill) WHBlocks.electronicPneumaticDrill;
        Seq<Tile> sites = land.select(tile -> (tile.drop() == WHItems.chromium || tile.drop() == WHItems.manganese)
                && (!options.industrial || Math.max(Math.abs(tile.x - plan.core.x), Math.abs(tile.y - plan.core.y)) <= 50)
                && drill.canMine(tile) && coverage(tile, tile.drop(), drill.size) >= 3);
        for (Stile target : targets) {
            Tile site = plan.tiles.getn(target.x, target.y);
            if (guns.contains(gun -> {
                ItemTurret turret = (ItemTurret) gun.block;
                Item ammo = turret == WHBlocks.AutoGun ? WHItems.chromium : WHItems.manganese;
                var bullet = turret.ammoTypes.get(ammo);
                return turret.targetAir && bullet != null && bullet.collidesAir && site.within(plan.tiles.getn(gun.x, gun.y), turret.range + bullet.rangeChange - 8f);
            })) continue;
            sites.sort(tile -> plan.distance(tile, site));
            for (Tile tile : sites) {
                ItemTurret gun = (ItemTurret) (tile.drop() == WHItems.chromium ? WHBlocks.AutoGun : WHBlocks.Crush);
                var bullet = gun.ammoTypes.get(tile.drop());
                if (!gun.targetAir || bullet == null || !bullet.collidesAir || !tile.within(site, gun.range + bullet.rangeChange - 16f))
                    continue;
                int mark = plan.parts.size;
                if (!place(tile, drill, 0)) continue;
                boolean horizontal = Math.abs(site.x - tile.x) < Math.abs(site.y - tile.y);
                for (int axis = 0; axis < 2; axis++) {
                    int dx = horizontal ? 2 : 0, dy = horizontal ? 0 : 2;
                    if (place(tile.nearby(dx, dy), gun, 0) && place(tile.nearby(-dx, -dy), gun, 0)) {
                        guns.add(plan.parts.get(mark + 1), plan.parts.get(mark + 2));
                        break;
                    }
                    plan.rollback(mark + 1);
                    horizontal = !horizontal;
                }
                if (plan.parts.size == mark + 3) break;
                plan.rollback(mark);
            }
        }
    }

    private void perimeter(Zone area, Tile center) {
        int left = Math.max(0, area.left), bottom = Math.max(0, area.bottom);
        int right = Math.min(plan.tiles.width - 1, area.right), top = Math.min(plan.tiles.height - 1, area.top);
        int width = right - left + 3, height = top - bottom + 3;
        boolean post = area.role == Role.outpost;
        GridBits occupied = new GridBits(width, height), outside = new GridBits(width, height);
        for (int index = startPart; index < plan.parts.size; index++) {
            Stile part = plan.parts.get(index);
            if (part.block instanceof Wall || part.block == WHBlocks.compositeNode || part.block == pipe) continue;
            int size = part.block.size;
            int col = part.x - left + 1 - (size - 1) / 2, row = part.y - bottom + 1 - (size - 1) / 2;
            int margin = post ? 1 : part.block instanceof BaseTurret ? 2 : 3;
            int pitch = post ? 2 : 3;
            int minX = Math.max(1, (col - margin) / pitch * pitch), minY = Math.max(1, (row - margin) / pitch * pitch);
            int maxX = Math.min(width - 2, (col + size + margin + pitch - 2) / pitch * pitch);
            int maxY = Math.min(height - 2, (row + size + margin + pitch - 2) / pitch * pitch);
            for (int dx = minX; dx <= maxX; dx++) for (int dy = minY; dy <= maxY; dy++) occupied.set(dx, dy);
        }
        // 相邻工段共用一面外墙，窄凹口不再跟着单条管线拐弯。
        int gap = post ? 5 : 7;
        for (int row = 1; row < height - 1; row++) {
            int last = -width;
            for (int col = 1; col < width - 1; col++) {
                if (!occupied.get(col, row)) continue;
                if (col - last <= gap) for (int fill = last + 1; fill < col; fill++) occupied.set(fill, row);
                last = col;
            }
        }
        for (int col = 1; col < width - 1; col++) {
            int last = -height;
            for (int row = 1; row < height - 1; row++) {
                if (!occupied.get(col, row)) continue;
                if (row - last <= gap) for (int fill = last + 1; fill < row; fill++) occupied.set(col, fill);
                last = row;
            }
        }
        if (post) {
            // 只补两格短台阶，长边之间的空地留给地形。
            GridBits before = new GridBits(width, height);
            before.set(occupied);
            for (int col = 4; col < width - 3; col += 2)
                for (int row = 4; row < height - 3; row += 2) {
                    if (before.get(col, row)) continue;
                    for (int dir = 0; dir < 4; dir++) {
                        int dx = 2 * Geometry.d4x(dir) + 2 * Geometry.d4x((dir + 1) % 4);
                        int dy = 2 * Geometry.d4y(dir) + 2 * Geometry.d4y((dir + 1) % 4);
                        if (!before.get(col + dx, row) || !before.get(col, row + dy) || !before.get(col + dx, row + dy))
                            continue;
                        if (before.get(col - dx, row + dy) || before.get(col + dx, row - dy)) continue;
                        for (int stepX = 0; stepX <= 2; stepX++)
                            for (int stepY = 0; stepY <= 2; stepY++) {
                                occupied.set(col + stepX * dx / 2, row + stepY * dy / 2);
                            }
                        break;
                    }
                }
        }
        IntSeq queue = new IntSeq();
        outside.set(0, 0);
        queue.add(0);
        for (int index = 0; index < queue.size; index++) {
            int pos = queue.get(index);
            for (int dir = 0; dir < 4; dir++) {
                int col = pos % width + Geometry.d4x(dir), row = pos / width + Geometry.d4y(dir);
                if (col < 0 || row < 0 || col >= width || row >= height || outside.get(col, row) || occupied.get(col, row))
                    continue;
                outside.set(col, row);
                queue.add(col + row * width);
            }
        }
        int thickness = post ? 1 : 2;
        GridBits edge = new GridBits(width, height);
        for (int index = 0; index < queue.size; index++) {
            int pos = queue.get(index);
            for (int dx = -thickness; dx <= thickness; dx++)
                for (int dy = -thickness; dy <= thickness; dy++) {
                    int col = pos % width + dx, row = pos / width + dy;
                    if (col < 1 || row < 1 || col >= width - 1 || row >= height - 1 || outside.get(col, row)) continue;
                    Tile tile = plan.tiles.getn(left + col - 1, bottom + row - 1);
                    if (plan.free(tile)) edge.set(col, row);
                }
        }
        for (int row = 1; row < height - 1; row++)
            for (int col = 1; col < width - 1; col++) {
                if (!edge.get(col, row)) continue;
                Tile tile = plan.tiles.getn(left + col - 1, bottom + row - 1);
                if (!plan.free(tile)) continue;
                boolean large = edge.get(col + 1, row) && edge.get(col, row + 1) && edge.get(col + 1, row + 1)
                        && fits(tile, WHBlocks.largeImprovedSteelWall);
                boolean gate = large && plan.core != null && Math.abs(tile.x - center.x) <= 1 && Math.abs(tile.y - center.y) > 8
                        && (outside.get(col, row - 1) || outside.get(col, row + 2));
                plan.add(tile, gate ? WHBlocks.heavySteelDoor : large ? WHBlocks.largeImprovedSteelWall : WHBlocks.improvedSteelWall, 0);
                plan.walls++;
            }
        // 采石场只保护有矿的格子，边角的无矿空格可以补墙。
        Seq<Tile> check = land.copy();
        for (int index = 0; index < check.size; index++) {
            Tile tile = check.get(index);
            if (plan.layout[tile.array()] != null || tile.block() != Blocks.air || plan.boundary.get(tile.x, tile.y))
                continue;
            if (!plan.free(tile) && (tile.drop() != null || !fields.contains(field -> Math.abs(field.x - tile.x) <= 5 && Math.abs(field.y - tile.y) <= 5)))
                continue;
            for (int dir = 0; dir < 2; dir++) {
                Tile first = tile.nearby(dir), next = tile.nearby(dir + 2);
                if (first == null || next == null) continue;
                Stile before = plan.layout[first.array()], after = plan.layout[next.array()];
                if (before == null || after == null || !(before.block instanceof Wall) || !(after.block instanceof Wall))
                    continue;
                plan.add(tile, WHBlocks.improvedSteelWall, 0);
                plan.walls++;
                for (int side = 0; side < 4; side++) {
                    Tile near = tile.nearby(side);
                    if (plan.free(near)) check.add(near);
                }
                break;
            }
        }
    }

    Tile pad(Tile pump, int dir, int col, int row, int size) {
        int across = col + (size - 1) / 2;
        int along = dir < 2 ? row + (size - 1) / 2 : 1 - row - size / 2;
        return dir % 2 == 0 ? pump.nearby(along, across) : pump.nearby(across, along);
    }

    boolean intake(Tile site, boolean oil) {
        if (site == null) return false;
        Pump pump = (Pump) WHBlocks.steelPump;
        float flow = 0f;
        for (int col = 0; col < pump.size; col++)
            for (int row = 0; row < pump.size; row++) {
                Tile tile = site.nearby(col, row);
                if (!plan.inside(tile) || plan.layout[tile.array()] != null || plan.reserved.get(tile.x, tile.y)
                        || tile.block() != Blocks.air || tile.floor().liquidDrop != (oil ? Liquids.oil : WHLiquids.swageWater))
                    return false;
                flow += tile.floor().liquidMultiplier * pump.pumpAmount * 60f;
            }
        return flow >= (oil ? 10f : 75f);
    }

    // 离心机直接向两侧供煤；净水器贴两台涡轮，不走跨厂长管。
    private float oilPlant(boolean post) {
        if (pipe == null || !options.allowed.contains(WHBlocks.steelPump)) return 0f;
        ConsumeGenerator burner = (ConsumeGenerator) WHBlocks.combustionGenerator;
        ConsumeGenerator turbo = (ConsumeGenerator) WHBlocks.turboGenerator;
        float power = 0f;
        int built = 0;
        for (boolean wet : new boolean[]{true, false}) {
            if (wet && (post || !mines.containsKey(Items.graphite))) continue;
            for (Tile oil : pools) {
                if (!intake(oil, true)) continue;
                for (int dir = 0; dir < 4; dir++) {
                    Tile water = pad(oil, dir, 0, 11, 2);
                    if (wet && !intake(water, false)) continue;
                    int mark = plan.parts.size;
                    plan.add(oil, WHBlocks.steelPump, 0);
                    boolean ready = place(pad(oil, dir, 0, 2, 2), WHBlocks.coalCentrifuge, 0)
                            && place(pad(oil, dir, -2, 2, 2), burner, 0) && place(pad(oil, dir, 2, 2, 2), burner, 0);
                    if (ready && wet) {
                        Tile filter = pad(oil, dir, -1, 7, 3);
                        plan.add(water, WHBlocks.steelPump, 0);
                        ready = place(pad(oil, dir, -2, 4, 3), turbo, 0) && place(pad(oil, dir, 1, 4, 3), turbo, 0)
                                && place(filter, WHBlocks.waterPurifier, 0) && place(pad(oil, dir, 0, 10, 1), pipe, (dir + 2) % 4)
                                && connectMine(Items.graphite, filter, 38);
                    } else if (ready) {
                        ready = place(pad(oil, dir, 0, 4, 2), burner, 0);
                    }
                    if (ready && built == 0) {
                        ready = place(pad(oil, dir, -5, 2, 3), WHBlocks.midBattery, 0)
                                || place(pad(oil, dir, 4, 2, 3), WHBlocks.midBattery, 0);
                    }
                    if (!ready) {
                        plan.rollback(mark);
                        continue;
                    }
                    Tile first = pad(oil, dir, -2, 2, 2), last = pad(oil, dir, 2, wet ? 8 : 4, 2);
                    frame(Math.min(first.x, last.x), Math.min(first.y, last.y), Math.max(first.x, last.x) + 1, Math.max(first.y, last.y) + 1);
                    power += 60f * (wet ? 2 * (turbo.powerProduction + burner.powerProduction) : 3 * burner.powerProduction);
                    if (++built >= (post ? 1 : 2)) return power;
                    break;
                }
            }
            if (built > 0) break;
        }
        return power;
    }

    private boolean reactors(Tile mine, Drill drill, Block generator, int axis, int pairs, boolean battery) {
        if (!place(mine, drill, 0)) return false;
        for (int index = 0; index < pairs; index++) {
            int side = index % 2 == 0 ? 1 : -1;
            int col = (side > 0 ? 3 : -2) + index / 2 * 2 * side;
            int left = side > 0 ? col : col - 1;
            Tile tap = axis == 0 ? mine.nearby(col, 0) : mine.nearby(0, col);
            if (!place(tap, WHBlocks.armorRouter, 0)) return false;
            for (int row : new int[]{1, -2}) {
                if (!place(axis == 0 ? mine.nearby(left, row) : mine.nearby(row, left), generator, 0)) return false;
            }
            if (index >= 2 && !place(axis == 0 ? mine.nearby(col - side, 0) : mine.nearby(0, col - side), belt, side > 0 ? axis : axis + 2))
                return false;
        }
        if (!battery) return true;
        for (int shift : new int[]{-3, 4}) {
            if (place(axis == 0 ? mine.nearby(0, shift) : mine.nearby(shift, 0), WHBlocks.midBattery, 0)) return true;
        }
        return false;
    }

    float load() {
        float demand = 0f;
        for (int index = startPart; index < plan.parts.size; index++) {
            Block block = plan.parts.get(index).block;
            if (block.consPower != null && !block.consPower.buffered) demand += block.consPower.usage * 60f;
        }
        return demand;
    }

    private float fuel(Tile center, float need, boolean start) {
        if (need <= 0f || belt == null || !options.allowed.contains(WHBlocks.armorRouter)) return 0f;
        Drill drill = (Drill) WHBlocks.lavaDrill;
        ConsumeGenerator generator = (ConsumeGenerator) WHBlocks.decayGenerator;
        float pair = generator.powerProduction * 120f * WHItems.uranium.radioactivity;
        float drillLoad = drill.consPower.usage * 60f * 1.2f;
        float supply = 0f;
        Seq<Tile> sites = land.select(tile -> tile.drop() == WHItems.uranium && drill.canMine(tile) && plan.free(tile)
                && (!options.industrial || Math.max(Math.abs(tile.x - center.x), Math.abs(tile.y - center.y)) <= 58));
        IntIntMap scores = new IntIntMap();
        for (Tile site : sites) {
            int count = coverage(site, WHItems.uranium, drill.size);
            int value = count * 10 - plan.distance(center, site);
            if (drillPads.get(site.x, site.y)) value += 22;
            if (plan.style != null) value += plan.style.at(site.x, site.y, KarvexLayout.mine) * 2;
            scores.put(site.array(), value);
        }
        sites.sort(tile -> -scores.get(tile.array(), 0));
        // 富铀矿优先双排机房。两排共用外墙，电池靠外，钻头之间留一格走矿渣。
        if (options.industrial && plan.core != null) {
            for (Tile site : sites) {
                int wanted = (int) Math.ceil((need - supply + 2 * drillLoad) / (2 * pair));
                if (wanted < 4) break;
                if (!drillPads.get(site.x, site.y) || !fits(site, drill)) continue;
                int mark = plan.parts.size;
                for (int axis = 0; axis < 2; axis++) {
                    Tile next = site.nearby(axis == 1 ? 5 : 0, axis == 0 ? 5 : 0);
                    if (next == null || !drillPads.get(next.x, next.y) || next.drop() != WHItems.uranium) continue;
                    int count = Math.min(coverage(site, WHItems.uranium, drill.size), coverage(next, WHItems.uranium, drill.size));
                    int pairs = Math.min(6, Math.min(wanted, (int) (count * generator.itemDuration / drill.getDrillTime(WHItems.uranium) / 2.4f)));
                    if (pairs < 4) continue;
                    if (!reactors(site, drill, generator, axis, pairs, start) || !reactors(next, drill, generator, axis, pairs, false)) {
                        plan.rollback(mark);
                        continue;
                    }
                    int back = 1 + pairs / 2 * 2, front = 2 + (pairs + 1) / 2 * 2;
                    frame(site.x - (axis == 0 ? back : 2), site.y - (axis == 0 ? 2 : back),
                            next.x + (axis == 0 ? front : 2), next.y + (axis == 0 ? 2 : front));
                    supply += 2 * pairs * pair;
                    need += 2 * drillLoad;
                    break;
                }
            }
        }
        for (Tile site : sites) {
            if (supply >= need) break;
            int count = coverage(site, WHItems.uranium, drill.size);
            int available = (int) (count * generator.itemDuration / drill.getDrillTime(WHItems.uranium) / 2.4f);
            int wanted = (int) Math.ceil((need - supply + drillLoad) / pair);
            int mark = plan.parts.size;
            int first = Math.abs(site.x - center.x) > Math.abs(site.y - center.y) ? 1 : 0;
            boolean placed = false;
            for (int pairs = Math.min(6, Math.min(wanted, available)); pairs > 0 && !placed; pairs--) {
                for (int axis : new int[]{first, 1 - first}) {
                    if (reactors(site, drill, generator, axis, pairs, start)) {
                        if (options.industrial) {
                            int back = 1 + pairs / 2 * 2, front = 2 + (pairs + 1) / 2 * 2;
                            frame(site.x - (axis == 0 ? back : 2), site.y - (axis == 0 ? 2 : back),
                                    site.x + (axis == 0 ? front : 2), site.y + (axis == 0 ? 2 : front));
                        }
                        supply += pairs * pair;
                        need += drillLoad;
                        placed = true;
                        break;
                    }
                    plan.rollback(mark);
                }
            }
        }
        return supply;
    }

    private void boostDrills() {
        Seq<Tile> drills = new Seq<>();
        for (int index = startPart; index < plan.parts.size; index++) {
            Stile part = plan.parts.get(index);
            if (part.block == WHBlocks.lavaDrill) drills.add(plan.tiles.getn(part.x, part.y));
        }
        Drill digger = (Drill) WHBlocks.sandExcavator;
        GenericCrafter furnace = (GenericCrafter) WHBlocks.scrapFurance;
        Seq<Tile> sand = mines.get(WHItems.oreSand, Seq::new).select(tile -> fits(tile, digger)
                && (plan.core == null || Math.max(Math.abs(tile.x - plan.core.x), Math.abs(tile.y - plan.core.y)) <= 54)
                && coverage(tile, WHItems.oreSand, digger.size) >= 5);
        // 一台熔炉供一组钻头，按未加速的采砂量算，避免循环依赖。
        var recipe = KarvexRecipes.get().factories.get(furnace).first();
        float input = recipe.inputs.get(WHItems.oreSand, 0f);
        float output = recipe.outputs.get(Liquids.slag, 0f);
        while (drills.any() && sand.any()) {
            Tile target = drills.remove(0);
            sand.sort(tile -> plan.distance(tile, target) - (drillPads.get(tile.x, tile.y) ? 6 : 0));
            int tries = 0;
            Bus bus = null;
            search:
            for (Tile site : sand) {
                if (tries >= 5) break;
                if (plan.distance(site, target) > 28) continue;
                if (!fits(site, digger) || touches(site, digger, null)) continue;
                int count = coverage(site, WHItems.oreSand, digger.size);
                float rate = count * 60f / digger.getDrillTime(WHItems.oreSand);
                float flow = output * Math.min(1f, rate / input);
                int first = site.absoluteRelativeTo(target.x, target.y);
                for (int turn : new int[]{0, 1, 3, 2}) {
                    int dir = (first + turn) % 4, shift = dir < 2 ? 2 : 3;
                    Tile forge = site.nearby(Geometry.d4x(dir) * shift, Geometry.d4y(dir) * shift);
                    if (!fits(forge, furnace)) continue;
                    int mark = plan.parts.size;
                    plan.add(site, digger, 0);
                    plan.add(forge, furnace, 0);
                    Bus source = new Bus(forge, null, flow);
                    source.liquid = Liquids.slag;
                    if (plan.lines.connect(target, source, 10f)) {
                        bus = source;
                        plan.cooled++;
                        break search;
                    }
                    plan.rollback(mark);
                    if (++tries >= 5) break;
                }
            }
            if (bus == null) continue;
            Tile source = bus.target;
            drills.sort(tile -> plan.distance(tile, source));
            for (int index = 0; index < drills.size && index < 5 && bus.left >= 10f; index++) {
                Tile next = drills.get(index);
                if (plan.distance(next, source) > 30) break;
                if (plan.lines.connect(next, bus, 10f)) {
                    drills.remove(index--);
                    plan.cooled++;
                }
            }
        }
        for (int index = startPart, end = plan.parts.size; index < end; index++) {
            Stile part = plan.parts.get(index);
            if (part.block != digger && part.block != WHBlocks.electronicPneumaticDrill) continue;
            Tile mine = plan.tiles.getn(part.x, part.y);
            if (pools.contains(tile -> tile.floor().liquidDrop == WHLiquids.swageWater && plan.distance(tile, mine) <= 24)
                    && plan.supply(mine)) plan.cooled++;
        }
    }

    private void coolGuns() {
        Seq<Tile> guns = new Seq<>();
        for (int index = startPart; index < plan.parts.size; index++) {
            Stile part = plan.parts.get(index);
            if (part.block instanceof Turret gun && gun.coolant != null && gun.coolant.consumes(Liquids.water)) {
                guns.add(plan.tiles.getn(part.x, part.y));
            }
        }
        var tower = (AttributeCrafter) WHBlocks.purificationTower;
        for (Tile source : vents) {
            if (plan.layout[source.array()].block != WHBlocks.ventDistiller) continue;
            float flow = tower.outputLiquid.amount * 60f;
            Bus bus = new Bus(source, null, flow);
            bus.liquid = Liquids.water;
            int weight = plan.core == null ? 1 : 5;
            guns.sort(tile -> plan.distance(source, tile) - plan.layout[tile.array()].block.size * weight);
            int attempts = 0;
            for (int index = 0; index < guns.size && attempts < 10 && bus.left > 0f; index++) {
                Tile target = guns.get(index);
                Turret gun = (Turret) plan.layout[target.array()].block;
                float demand = gun.coolant.amount * 60f;
                if (demand > bus.left || plan.distance(source, target) > 40) continue;
                attempts++;
                if (!plan.lines.connect(target, bus, demand)) continue;
                guns.remove(index--);
                plan.cooled++;
            }
            if (bus.left < flow) {
                plan.replace(plan.layout[source.array()], tower);
                plan.vents--;
            }
        }
    }

    private void protect(Zone area, float spare) {
        ForceProjector shield = (ForceProjector) WHBlocks.ionShield;
        Block battery = WHBlocks.midBattery;
        int cells = (int) Math.ceil(load() * 45f / battery.consPower.capacity);
        Seq<Tile> targets = Seq.with(plan.core), covered = new Seq<>();
        for (Zone block : plan.modules) {
            if (area.contains(block))
                targets.add(plan.tiles.getn((block.left + block.right) / 2, (block.bottom + block.top) / 2));
        }
        for (int index = startPart; index < plan.parts.size; index++) {
            Stile part = plan.parts.get(index);
            if (part.block == battery) cells--;
            if (!(part.block instanceof ConsumeGenerator || part.block instanceof BaseTurret)) continue;
            Tile tile = plan.tiles.getn(part.x, part.y);
            if (!targets.contains(other -> plan.distance(tile, other) < 14)) targets.add(tile);
        }
        // 先找厂房、机组和炮排背后的整条空档，再按护盾覆盖和应急蓄电量配设备。
        for (Tile target : targets) {
            if (covered.contains(tile -> tile.within(target, shield.radius * 0.78f))) continue;
            Tile best = null;
            int length = 0, axis = 0, score = Integer.MIN_VALUE;
            for (int dir = 0; dir < 2; dir++) {
                for (int row = -11; row <= 11; row++) {
                    int run = 0;
                    for (int col = -13; col <= 13; col++) {
                        Tile tile = target.nearby(dir == 0 ? col : row, dir == 0 ? row : col);
                        if (!fits(tile, shield)) {
                            run = 0;
                            continue;
                        }
                        int count = Math.min(5, 1 + run++ / 3);
                        if (count < 2) continue;
                        int mid = col - 3 * (count - 1) / 2;
                        int value = count * 9 - 2 * Math.abs(mid) - Math.abs(row);
                        for (int step = 0; step < count; step++)
                            for (int side : new int[]{-2, 2}) {
                                Tile edge = tile.nearby(dir == 0 ? -3 * step : side, dir == 0 ? side : -3 * step);
                                if (edge == null) continue;
                                if (plan.divider.get(edge.x, edge.y)) value += 4;
                                if (plan.layout[edge.array()] != null) value += 2;
                            }
                        if (value <= score) continue;
                        score = value;
                        axis = dir;
                        length = count;
                        best = tile;
                    }
                }
            }
            if (best == null) continue;
            int dx = Geometry.d4x(axis) * 3, dy = Geometry.d4y(axis) * 3;
            Seq<Block> row = new Seq<>();
            float left = spare;
            float cost = shield.consPower.usage * 60f;
            if (cost <= left) {
                row.add(shield);
                left -= cost;
            }
            Block guard = WHBlocks.wrapProjector;
            if (guard.consPower.usage * 60f <= left) {
                row.add(guard);
                left -= guard.consPower.usage * 60f;
            }
            if (row.size + Math.max(0, cells) < 2) continue;
            spare = left;
            int amount = Math.min(length - row.size, Math.max(0, cells));
            for (int index = 0; index < amount; index++) row.add(battery);
            cells -= amount;
            Tile first = best.nearby(-dx * (row.size - 1), -dy * (row.size - 1));
            for (int index = 0; index < row.size; index++) {
                Tile pad = first.nearby(dx * index, dy * index);
                plan.add(pad, row.get(index), 0);
                if (row.get(index) == shield) covered.add(pad);
            }
            frame(first.x - 1, first.y - 1, best.x + 1, best.y + 1);
        }
    }

    private void power(Tile center, Seq<Tile> heat, Zone area, float supply) {
        boolean post = area.role == Role.outpost;
        float demand = load();
        if (!options.industrial) {
            ThermalGenerator vent = (ThermalGenerator) WHBlocks.ventDistiller, thermal = (ThermalGenerator) WHBlocks.T2thermalGenerator;
            for (Tile tile : vents) {
                if (plan.layout[tile.array()].block != vent) continue;
                supply += vent.powerProduction * 60f * vent.sumAttribute(vent.attribute, tile.x, tile.y);
            }
            if (plan.style != null) {
                // 同一片地热先排成整行，缺电时再用边角的散位。
                int[] weight = new int[thermal.size * thermal.size];
                for (Tile tile : heat) {
                    if (fits(tile, thermal)) weight[tile.x % thermal.size + tile.y % thermal.size * thermal.size]++;
                }
                int best = 0;
                for (int index = 1; index < weight.length; index++) if (weight[index] > weight[best]) best = index;
                int grid = best;
                heat.sort(tile -> -thermal.sumAttribute(thermal.attribute, tile.x, tile.y)
                        + (tile.x % thermal.size + tile.y % thermal.size * thermal.size == grid ? -0.5f : 0f));
            } else heat.sort(tile -> -thermal.sumAttribute(thermal.attribute, tile.x, tile.y));
            for (Tile tile : heat) {
                if (supply >= demand * 1.2f) break;
                float sum = thermal.sumAttribute(thermal.attribute, tile.x, tile.y);
                if (sum <= thermal.minEfficiency || !place(tile, thermal, 0)) continue;
                supply += sum * thermal.powerProduction * 60f;
            }
        }
        float reserve = options.industrial && !post ? 1250f * (2 + plan.modules.count(area::contains)) : 0f;
        if (supply < demand * 1.2f + reserve) {
            supply += fuel(center, demand * 1.2f + reserve - supply, supply == 0f);
            demand = load();
        }
        if (options.industrial && !post && plan.core != null && !area.warp) {
            protect(area, Math.max(0f, supply / 1.1f - demand));
            demand = load();
        }
        plan.powerUse += demand;
        plan.powerMade += supply;
        if (supply < demand) plan.missing++;
        Seq<Tile> nodes = new Seq<>();
        Seq<Stile> buildings = new Seq<Stile>().addAll(plan.parts, startPart, plan.parts.size - startPart);
        buildings.sort(part -> Math.abs(part.x - center.x) + Math.abs(part.y - center.y));
        for (Stile part : buildings) {
            if (!part.block.hasPower || part.block == WHBlocks.powerNode) continue;
            Tile target = plan.tiles.getn(part.x, part.y);
            if (nodes.contains(node -> plan.distance(node, target) <= 11)) continue;
            Tile site = null;
            int best = Integer.MAX_VALUE;
            for (int dx = -9; dx <= 9; dx++) {
                for (int dy = -9; dy <= 9; dy++) {
                    Tile tile = target.nearby(dx, dy);
                    if (tile == null || !fits(tile, WHBlocks.compositeNode)) continue;
                    int col = Math.abs(tile.x - center.x) % 12, row = Math.abs(tile.y - center.y) % 12;
                    int cost = plan.distance(tile, target) + (col == 0 ? 0 : 12 + Math.min(col, 12 - col))
                            + (row == 0 ? 0 : 12 + Math.min(row, 12 - row));
                    if (post) {
                        cost = plan.distance(tile, target) + plan.distance(tile, center) / 2;
                        for (Point2 edge : Edges.getEdges(WHBlocks.compositeNode.size)) {
                            Tile near = tile.nearby(edge);
                            if (near != null && plan.layout[near.array()] != null) cost -= 6;
                        }
                        if (nodes.contains(node -> node.x == tile.x || node.y == tile.y)) cost -= 4;
                    }
                    if (cost >= best) continue;
                    best = cost;
                    site = tile;
                }
            }
            if (site == null) continue;
            Tile next = site;
            Tile near = nodes.min(node -> node.dst2(next));
            if (near != null) {
                while (!near.within(site, 22 * tilesize)) {
                    // 矿场挡住直线时，从塔的覆盖圈里找能接上下一段的空位。
                    Tile relay = null;
                    float min = near.dst2(site);
                    for (int dx = -22; dx <= 22; dx++)
                        for (int dy = -22; dy <= 22; dy++) {
                            if (dx * dx + dy * dy > 22 * 22) continue;
                            Tile tile = near.nearby(dx, dy);
                            if (tile == null || Math.abs(tile.x - site.x) < 2 && Math.abs(tile.y - site.y) < 2)
                                continue;
                            float cost = tile.dst2(site) + (dx == 0 || dy == 0 ? 0f : tilesize * tilesize * 24f);
                            if (cost >= min || !fits(tile, WHBlocks.compositeNode)) continue;
                            relay = tile;
                            min = cost;
                        }
                    if (relay == null) {
                        // 隔山没有普通塔位时，才用远距离输电塔跨过去。
                        PowerNode tower = (PowerNode) WHBlocks.armorPowerTower;
                        Tile bridge = null;
                        float bestGap = Float.MAX_VALUE;
                        for (Tile pad : land) {
                            if (!near.within(pad, tower.laserRange * tilesize) || !site.within(pad, tower.laserRange * tilesize))
                                continue;
                            float gap = Math.min(pad.dst2(near), pad.dst2(site));
                            if (gap >= bestGap || Math.abs(pad.x - site.x) <= 2 && Math.abs(pad.y - site.y) <= 2 || !fits(pad, tower))
                                continue;
                            bestGap = gap;
                            bridge = pad;
                        }
                        if (bridge != null) plan.add(bridge, tower, 0);
                        break;
                    }
                    plan.add(relay, WHBlocks.compositeNode, 0);
                    nodes.add(relay);
                    near = relay;
                }
            }
            plan.add(site, WHBlocks.compositeNode, 0);
            nodes.add(site);
        }
    }

    boolean fits(Tile tile, Block block) {
        if (tile == null) return false;
        int start = -(block.size - 1) / 2;
        for (int dx = start; dx < start + block.size; dx++) {
            for (int dy = start; dy < start + block.size; dy++) {
                Tile near = tile.nearby(dx, dy);
                if (!plan.free(near)) return false;
                if (options.industrial && block.size > 1 && !(block instanceof Wall) && !(block instanceof PowerNode)
                        && (plan.street.get(near.x, near.y) || plan.divider.get(near.x, near.y))) return false;
            }
        }
        return true;
    }

    // 钻头会向所有相邻出口卸货，不能蹭到别的矿线。
    boolean touches(Tile tile, Block block, Tile own) {
        Stile source = own == null ? null : plan.layout[own.array()];
        for (Point2 edge : Edges.getEdges(block.size)) {
            Tile near = tile.nearby(edge);
            if (near == null) continue;
            Stile part = plan.layout[near.array()];
            if (part == null || part == source) continue;
            if (block instanceof GenericCrafter && (part.block == WHBlocks.basicUnloader || part.block == WHBlocks.steelUnloader))
                return true;
            if (part.block instanceof Conveyor || part.block instanceof StackConveyor || part.block == WHBlocks.armorRouter)
                return true;
            if (block == WHBlocks.trackDriverPoint) {
                if (source == null || source.block instanceof Conveyor) {
                    if (part.block == WHBlocks.trackDriverPoint && part.config != null) return true;
                } else if (part.block instanceof Drill || part.block instanceof GenericCrafter || part.block == WHBlocks.trackDriverPoint)
                    return true;
            } else if (part.block == WHBlocks.trackDriverPoint && part.config != null) return true;
        }
        return false;
    }

    boolean place(Tile tile, Block block, int rotation) {
        if (!fits(tile, block)) return false;
        if (block instanceof Drill && touches(tile, block, null)) return false;
        plan.add(tile, block, rotation);
        return true;
    }
}

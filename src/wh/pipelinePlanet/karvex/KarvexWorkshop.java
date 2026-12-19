package wh.pipelinePlanet.karvex;

import arc.math.geom.Geometry;
import arc.struct.IntIntMap;
import arc.struct.Seq;
import mindustry.content.Items;
import mindustry.ctype.UnlockableContent;
import mindustry.type.Item;
import mindustry.type.Liquid;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.blocks.production.AttributeCrafter;
import mindustry.world.blocks.production.Drill;
import mindustry.world.blocks.production.GenericCrafter;
import mindustry.world.blocks.production.Pump;
import wh.content.WHBlocks;
import wh.content.WHItems;
import wh.pipelinePlanet.core.RecipeBook.Recipe;
import wh.pipelinePlanet.karvex.KarvexBasePlan.Zone;
import wh.pipelinePlanet.karvex.KarvexLines.Bus;

class KarvexWorkshop {
    private final KarvexFort fort;
    private final KarvexBasePlan plan;
    private final KarvexWorks works;
    private final Zone area;
    private final Recipe recipe;
    private final Block factory;
    private final Item product;
    private final Seq<UnlockableContent> inputs = new Seq<>();
    private Tile origin;
    private int direction;

    KarvexWorkshop(KarvexFort fort, KarvexWorks works, Zone area, Recipe recipe) {
        this.fort = fort;
        plan = fort.plan;
        this.works = works;
        this.area = area;
        this.recipe = recipe;
        factory = recipe.block;
        product = (Item) recipe.outputs.keys().next();
        for (var input : recipe.inputs) inputs.add(input.key);
        inputs.sort(input -> input instanceof Liquid ? 1f : -recipe.inputs.get(input, 0f));
    }

    static Seq<Recipe> recipes() {
        Seq<Recipe> choices = new Seq<>();
        for (var list : KarvexRecipes.get().factories.values())
            for (Recipe recipe : list) {
                if (!recipe.supported || recipe.block.size < 2 || recipe.block instanceof AttributeCrafter || recipe.heat > 0f
                        || recipe.heatOutput > 0f || recipe.psychic > 0f || recipe.outputs.size != 1 || !(recipe.outputs.keys().next() instanceof Item)
                        || recipe.inputs.size < 1 || recipe.inputs.size > 2) continue;
                int solids = 0, liquids = 0;
                for (var input : recipe.inputs) {
                    if (input.key instanceof Item) solids++;
                    if (input.key instanceof Liquid) liquids++;
                }
                if (liquids <= 1 && solids + liquids == recipe.inputs.size) choices.add(recipe);
            }
        choices.sort(recipe -> recipe.block.id);
        return choices;
    }

    // 先分配沿街地块。进料看矿和泵，出料看核心；两块相邻的厂房共用两格隔墙。
    static void park(KarvexFort fort, KarvexWorks works, Zone area, Seq<Recipe> choices) {
        KarvexBasePlan plan = fort.plan;
        Tile core = plan.core;
        Seq<Zone> plots = new Seq<>();
        for (Recipe job : choices) {
            var product = job.outputs.keys().next();
            if (!(product instanceof Item item) || fort.mines.containsKey(item)
                    || plots.contains(plot -> plot.recipe.outputs.containsKey(item)) || plan.districts.contains(zone -> zone.recipe.outputs.containsKey(item)))
                continue;
            Seq<Seq<Tile>> sources = new Seq<>();
            int size = job.block.size, reach = size + 1 + job.inputs.size;
            int count = size == 2 ? 4 : 3;
            boolean wet = false;
            float rate = job.outputs.get(item, 0f);
            for (var input : job.inputs) {
                Seq<Tile> nearby = new Seq<>();
                if (input.key instanceof Item raw) {
                    Seq<Tile> ore = fort.mines.get(raw);
                    if (ore == null) break;
                    rate = Math.max(rate, input.value);
                    count = Math.min(count, 2 + ore.size / 65);
                    for (Tile tile : ore) {
                        if (plan.distance(core, tile) > 69 || !plan.free(tile) || nearby.contains(other -> plan.distance(other, tile) < 7))
                            continue;
                        if (fort.coverage(tile, raw, 3) >= 5) nearby.add(tile);
                    }
                } else {
                    wet = true;
                    for (Tile tile : fort.pools)
                        if (tile.floor().liquidDrop == input.key && plan.layout[tile.array()] == null) nearby.add(tile);
                }
                if (nearby.isEmpty()) break;
                sources.add(nearby);
            }
            if (sources.size != job.inputs.size) continue;
            count = Math.min(count, Math.max(2, (int) (plan.lines.capacity / rate)));
            int span = count * (size + 1) + 1;
            int best = Integer.MAX_VALUE;
            Zone choice = null;
            for (int lines = 2; lines >= 1; lines--) {
                int depth = reach * lines + 1 + (lines == 2 && job.outputs.get(item, 0f) * count * 2 > plan.lines.capacity ? 1 : 0);
                for (int axis = 0; axis < 2; axis++)
                    for (int side : new int[]{-1, 1}) {
                        int wide = axis == 0 ? span : depth, high = axis == 0 ? depth : span;
                        for (int pos = -39; pos + span <= 42; pos++) {
                            int left = core.x + (axis == 0 ? pos : side < 0 ? 6 - wide : 13);
                            int bottom = core.y + (axis == 1 ? pos : side < 0 ? -2 - high : 5);
                            int right = left + wide - 1, top = bottom + high - 1;
                            if (left < area.left + 2 || bottom < area.bottom + 2 || right > area.right - 2 || top > area.top - 2)
                                continue;
                            int cost = lines == 1 ? 55 : 0;
                            boolean open = true;
                            for (int col = left; col <= right && open; col++)
                                for (int row = bottom; row <= top; row++) {
                                    Tile tile = plan.tiles.getn(col, row);
                                    if (!plan.free(tile) || plan.street.get(col, row) || plan.divider.get(col, row)) {
                                        open = false;
                                        break;
                                    }
                                    if (tile.overlay().itemDrop != null) cost += 2;
                                }
                            if (!open) continue;
                            for (Zone other : plots) {
                                int gapX = Math.max(other.left - right, left - other.right) - 1;
                                int gapY = Math.max(other.bottom - top, bottom - other.top) - 1;
                                if (Math.max(gapX, gapY) < 2) open = false;
                                if (Math.max(gapX, gapY) == 2 && Math.min(gapX, gapY) <= -5) cost -= 32;
                            }
                            if (!open) continue;
                            int midX = (left + right) / 2, midY = (bottom + top) / 2;
                            cost += (Math.abs(midX - core.x) + Math.abs(midY - core.y)) * 2;
                            if (plan.style != null) cost -= 3 * plan.style.at(midX, midY, KarvexLayout.factory);
                            int feed = Integer.MAX_VALUE;
                            for (int end = 0; end < 2; end++) {
                                Tile head = plan.tiles.getn(axis == 0 ? end == 0 ? left : right : midX, axis == 1 ? end == 0 ? bottom : top : midY);
                                int distance = plan.distance(head, core);
                                for (Seq<Tile> source : sources) {
                                    int nearest = Integer.MAX_VALUE;
                                    for (Tile tile : source) nearest = Math.min(nearest, plan.distance(head, tile));
                                    distance += nearest * (wet && source.first().floor().isLiquid ? 4 : 2);
                                }
                                feed = Math.min(feed, distance);
                            }
                            if (cost + feed >= best) continue;
                            best = cost + feed;
                            choice = new Zone(job, left, bottom, right, top);
                        }
                    }
            }
            if (choice == null) continue;
            plots.add(choice);
            plan.reserve(choice, true);
        }
        for (Zone plot : plots) {
            plan.reserve(plot, false);
            new KarvexWorkshop(fort, works, plot, plot.recipe).build();
        }
    }

    boolean build() {
        var allowed = fort.options.allowed;
        if (fort.belt == null || !allowed.contains(WHBlocks.armorRouter)) return false;
        if (inputs.peek() instanceof Liquid && (fort.pipe == null || !allowed.contains(WHBlocks.steelPump)
                || !allowed.contains(WHBlocks.armorFluidRouter))) return false;
        if (inputs.size == 2 && !allowed.contains(inputs.peek() instanceof Liquid ? WHBlocks.mixedFluidJunction : WHBlocks.armorJunction))
            return false;
        Tile core = plan.core;
        boolean plot = fort.options.industrial && area.recipe != null && !plan.districts.contains(area, true);
        int width = area.right - area.left + 1, height = area.top - area.bottom + 1;
        int reach = factory.size + 1 + inputs.size, pitch = factory.size + 1;
        if (Math.min(width, height) < Math.min(2 * pitch + 1, reach + 1)) return false;
        Tile target = plan.tiles.getn(Math.max(area.left, Math.min(area.right, core.x)), Math.max(area.bottom, Math.min(area.top, core.y)));
        Seq<Tile> sources = new Seq<>();
        float capacity = plan.lines.capacity, rate = recipe.outputs.get(product, 0f);
        int length = 4, rows = 2;
        for (var input : inputs) {
            float demand = recipe.inputs.get(input, 0f);
            if (input instanceof Item item) {
                Seq<Tile> sites = fort.mines.get(item);
                if (sites == null) return false;
                Seq<Tile> ore = sites.select(plan::free);
                if (ore.isEmpty()) return false;
                sources.add(ore.min(tile -> plan.distance(tile, target)));
                if (ore.size < 85) rows = 1;
                length = Math.min(length, 2 + ore.size / 65);
                rate = Math.max(rate, demand);
            } else {
                Seq<Tile> pool = fort.pools.select(tile -> tile.floor().liquidDrop == input && plan.layout[tile.array()] == null);
                Pump pump = (Pump) WHBlocks.steelPump;
                if (pool.size < pump.size * pump.size) return false;
                sources.add(pool.min(tile -> plan.distance(tile, target)));
                if (pool.size < 3 * pump.size * pump.size) rows = 1;
                length = Math.min(length, (int) (pump.pumpAmount * 60f * pump.size * pump.size / demand));
            }
        }
        length = Math.min(length, Math.max(2, (int) (capacity / rate)));
        // 先按矩形占地筛空位，避开矿脉。每个方向、每个象限只给一个候选实际寻路。
        int[][] cost = new int[width + 1][height + 1];
        for (int col = 0; col < width; col++)
            for (int row = 0; row < height; row++) {
                Tile tile = plan.tiles.get(area.left + col, area.bottom + row);
                boolean blocked = !plan.free(tile) || fort.options.industrial && area.recipe == null
                        && (plan.street.get(tile.x, tile.y) || plan.divider.get(tile.x, tile.y));
                if (!blocked && fort.options.industrial) {
                    // 最外排是进料带。它不能贴着别人的钻头、出料口和分流器。
                    for (int dir = 0; dir < 4; dir++) {
                        Tile near = tile.nearby(dir);
                        if (near == null) continue;
                        var part = plan.layout[near.array()];
                        if (part != null && (part.block instanceof Drill || part.block instanceof GenericCrafter
                                || part.block == WHBlocks.armorRouter || part.block == WHBlocks.steelUnloader || part.block == WHBlocks.basicUnloader)) {
                            blocked = true;
                            break;
                        }
                    }
                }
                int weight = blocked ? 10000 : tile.drop() == null ? 0 : 1;
                cost[col + 1][row + 1] = cost[col][row + 1] + cost[col + 1][row] - cost[col][row] + weight;
            }
        for (int lines = rows; lines >= 1; lines--)
            for (int count = length; count >= 2; count--) {
                boolean separate = lines == 2 && recipe.outputs.get(product, 0f) * count * lines > capacity;
                int span = count * pitch + 1, back = lines == 1 ? 0 : reach + (separate ? 1 : 0), depth = back + reach + 1;
                Tile[] sites = new Tile[32];
                int[] scores = new int[32];
                for (int dir = 0; dir < 4; dir++) {
                    int dx = Geometry.d4x(dir), dy = Geometry.d4y(dir);
                    int wide = dx == 0 ? depth : span, high = dx == 0 ? span : depth;
                    for (int col = 0; col + wide <= width; col++)
                        for (int row = 0; row + high <= height; row++) {
                            int ore = cost[col + wide][row + high] - cost[col][row + high] - cost[col + wide][row] + cost[col][row];
                            if (ore >= 10000) continue;
                            int startX = area.left + col + (dx < 0 ? span - 1 : dy > 0 ? reach : dy < 0 ? back : 0);
                            int startY = area.bottom + row + (dy < 0 ? span - 1 : dx < 0 ? reach : dx > 0 ? back : 0);
                            Tile site = plan.tiles.getn(startX, startY);
                            int score = plan.distance(site, core) + ore * 2;
                            if (plot) {
                                int across = core.x + 9, along = core.y + 1;
                                if (Math.abs(area.left - across) == 4 || Math.abs(area.right - across) == 4) {
                                    score += Math.min(Math.abs(area.left + col - across), Math.abs(area.left + col + wide - 1 - across)) * 24;
                                }
                                if (Math.abs(area.bottom - along) == 4 || Math.abs(area.top - along) == 4) {
                                    score += Math.min(Math.abs(area.bottom + row - along), Math.abs(area.bottom + row + high - 1 - along)) * 24;
                                }
                            }
                            for (int lane = 0; lane < inputs.size; lane++) {
                                Tile source = sources.get(lane);
                                int weight = inputs.get(lane) instanceof Liquid ? 4 : 1;
                                score += weight * plan.distance(site.nearby(-dy * reach, dx * reach), source);
                                if (lines == 2)
                                    score += weight * plan.distance(site.nearby(dy * back, -dx * back), source);
                            }
                            if (site.x == core.x + 3 || site.y == core.y) score -= 7;
                            boolean aligned = false;
                            if (fort.options.industrial) {
                                int left = area.left + col, bottom = area.bottom + row;
                                int road = Math.min(Math.abs(Math.abs(left - core.x - 9) - 4), Math.abs(Math.abs(left + wide - core.x - 10) - 4));
                                road = Math.min(road, Math.min(Math.abs(Math.abs(bottom - core.y - 1) - 4), Math.abs(Math.abs(bottom + high - core.y - 2) - 4)));
                                int gap = Math.min(35, road * 3);
                                for (Zone group : plan.modules) {
                                    if (!area.overlaps(group)) continue;
                                    int xGap = Math.max(left - group.right - 1, group.left - left - wide);
                                    int yGap = Math.max(bottom - group.top - 1, group.bottom - bottom - high);
                                    int align = xGap > yGap ? Math.min(Math.abs(bottom - group.bottom), Math.abs(bottom + high - 1 - group.top))
                                            : Math.min(Math.abs(left - group.left), Math.abs(left + wide - 1 - group.right));
                                    int distance = Math.abs(Math.max(xGap, yGap) - 2) + Math.max(0, Math.min(xGap, yGap));
                                    // 两个街区共用两格隔墙。先试齐边、能接成整排的空位。
                                    boolean shared = Math.max(xGap, yGap) == 2 && Math.min(xGap, yGap) <= -4 && align == 0;
                                    if (shared) aligned = true;
                                    int penalty = Math.min(18, align * 5) + distance;
                                    if (group.recipe == recipe) penalty -= 14;
                                    if (shared) penalty -= 8;
                                    gap = Math.min(gap, penalty);
                                }
                                score += gap * 5;
                                int midX = left + wide / 2, midY = bottom + high / 2;
                                score += (Math.abs(midX - core.x) + Math.abs(midY - core.y)) * 2;
                                if (plan.style != null) {
                                    int axis = dx == 0 ? KarvexLayout.vertical : KarvexLayout.horizontal;
                                    score -= plan.style.at(midX, midY, KarvexLayout.factory) * 5 + plan.style.at(site.x, site.y, axis) * 3;
                                    score += plan.style.at(midX, midY, KarvexLayout.fire) * 2;
                                }
                            }
                            if (dx * (site.x - core.x) + dy * (site.y - core.y) < 0) score += 12;
                            int slot = dir * 4 + (site.x > target.x ? 2 : 0) + (site.y > target.y ? 1 : 0);
                            if (aligned) slot += 16;
                            if (sites[slot] != null && score >= scores[slot]) continue;
                            scores[slot] = score;
                            sites[slot] = site;
                        }
                }
                for (int attempt = 0; attempt < 10; attempt++) {
                    int best = -1;
                    for (int index = sites.length - 1; index >= 0; index--) {
                        if (index == 15 && best >= 16 && attempt < 4) break;
                        if (sites[index] != null && (best < 0 || scores[index] < scores[best])) best = index;
                    }
                    if (best < 0) break;
                    origin = sites[best];
                    sites[best] = null;
                    direction = best % 16 / 4;
                    int mark = plan.parts.size, joins = plan.joins;
                    if (place(count, lines, separate)) {
                        Tile first = at(0, -back), last = at(span - 1, reach);
                        Zone module = new Zone(recipe, first.x, first.y, last.x, last.y);
                        plan.modules.add(module);
                        if (fort.options.industrial) fort.frame(module.left, module.bottom, module.right, module.top);
                        plan.grouped += count * lines;
                        if (product == Items.silicon) plan.siliconRows += lines;
                        if (product == WHItems.manganeseSteel) plan.steelRows += lines;
                        if (rate * count > capacity) plan.slow += lines;
                        return true;
                    }
                    plan.rollback(mark);
                    plan.joins = joins;
                }
            }
        return false;
    }

    private Tile at(int col, int row) {
        int dx = Geometry.d4x(direction), dy = Geometry.d4y(direction);
        return origin.nearby(col * dx - row * dy, col * dy + row * dx);
    }

    private boolean place(int count, int lines, boolean separate) {
        int size = factory.size, pitch = size + 1, end = count * pitch;
        if (fort.options.industrial) {
            for (int line = 0; line < lines; line++) {
                int side = line == 0 ? 1 : -1, middle = separate ? -line : 0;
                int outward = (direction + (side > 0 ? 1 : 3)) % 4;
                int row = middle + side * (1 + (outward < 2 ? (size - 1) / 2 : size / 2));
                for (int col = 2; col <= end; col += pitch) {
                    int along = col + (direction < 2 ? (size - 1) / 2 : size / 2);
                    if (fort.touches(at(along, row), factory, null)) return false;
                }
            }
        }
        for (int line = 0; line < lines; line++) {
            int side = line == 0 ? 1 : -1, middle = separate ? -line : 0;
            int outward = (direction + (side > 0 ? 1 : 3)) % 4, inward = (outward + 2) % 4;
            if (line == 0 || separate) {
                for (int col = 1; col <= end; col++) plan.add(at(col, middle), fort.belt, (direction + 2) % 4);
            }
            // 两排厂面对同一条成品带。厂间的一格给定向卸料和电节点，不铺空走廊。
            for (int col = 2; col <= end; col += pitch) {
                int along = col + (direction < 2 ? (size - 1) / 2 : size / 2);
                int row = middle + side * (1 + (outward < 2 ? (size - 1) / 2 : size / 2));
                if (!fort.place(at(along, row), factory, 0)) return false;
                if (recipe.index >= 0) plan.parts.peek().config = recipe.index;
                if (col > 2) {
                    plan.add(at(col - 1, middle + side), WHBlocks.steelUnloader, 0);
                    plan.parts.peek().config = product;
                    if (col == 2 + pitch && line == 0) plan.add(at(col - 1, middle + side * 2), WHBlocks.powerNode, 0);
                }
            }
            int branch = middle + side * (size + 1), inner = branch + side, outer = inner + side;
            boolean both = inputs.size == 2, wet = inputs.peek() instanceof Liquid;
            Block cross = wet ? WHBlocks.mixedFluidJunction : WHBlocks.armorJunction;
            Block main = !both && wet ? fort.pipe : fort.belt;
            for (int col = 0; col <= end; col++) {
                boolean first = col >= 2 && (col - 2) % pitch == 0;
                boolean second = both && col > 0 && col % pitch == 0;
                int last = end - size + 1;
                if (fort.options.industrial && both && first && col < last) {
                    Tile outside = at(col, outer + side);
                    if (outside != null && plan.layout[outside.array()] != null) return false;
                }
                if (first) plan.add(at(col, branch), main, inward);
                if (col <= last) {
                    Block block = second ? cross : first && col < last ? (main == fort.pipe ? WHBlocks.armorFluidRouter : WHBlocks.armorRouter) : main;
                    plan.add(at(col, inner), block, col == last ? inward : direction);
                }
                if (!both) continue;
                Block feed = wet ? fort.pipe : fort.belt;
                if (second) {
                    plan.add(at(col, branch), feed, inward);
                    if (col == end) plan.add(at(col, inner), feed, inward);
                }
                Block block = first && col < last ? cross : second && col < end ? (wet ? WHBlocks.armorFluidRouter : WHBlocks.armorRouter) : feed;
                plan.add(at(col, outer), block, col == end ? inward : direction);
            }
        }
        for (int line = 0; line < lines; line++) {
            int side = line == 0 ? 1 : -1, middle = separate ? -line : 0;
            if (line == 0 || separate) {
                if (fort.options.allowed.contains(WHBlocks.lowResistanceBridge)) {
                    Tile dock = plan.core.nearby(3, fort.dockRow);
                    if (!fort.dock(dock)) return false;
                    if (!fort.options.industrial || !fort.returnLine(at(1, middle), dock, product)) {
                        IntIntMap ports = new IntIntMap();
                        ports.put(at(0, middle).array(), direction);
                        if (!fort.bridge(Seq.with(dock), ports)) return false;
                    }
                } else if (!plan.lines.connect(at(1, middle), new Bus(plan.core, product, plan.lines.capacity), plan.lines.capacity))
                    return false;
            }
            for (int lane = 0; lane < inputs.size; lane++) {
                Tile head = at(0, middle + side * (size + 2 + lane));
                var input = inputs.get(lane);
                float need = recipe.inputs.get(input, 0f) * count;
                if (input instanceof Liquid liquid) {
                    if (!works.pump(head, fort.pools, liquid, need)) return false;
                } else {
                    Bus bus = new Bus(head, (Item) input, plan.lines.capacity);
                    if (!fort.connectMine(bus.item, head, 64, bus)) return false;
                    for (int extra = 0; extra < 3 && plan.lines.capacity - bus.left < need && bus.left > 1f; extra++) {
                        if (!fort.connectMine(bus.item, head, 48, bus)) break;
                    }
                    // 近端吃光原料时，宁可少建一对，也别让末端一直空转。
                    if (fort.options.industrial && plan.lines.capacity - bus.left < need * 0.65f) return false;
                }
            }
        }
        return true;
    }
}

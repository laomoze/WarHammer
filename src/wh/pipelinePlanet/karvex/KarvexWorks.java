package wh.pipelinePlanet.karvex;

import arc.math.geom.Geometry;
import arc.math.geom.Point2;
import arc.struct.ObjectMap;
import arc.struct.Seq;
import mindustry.content.Items;
import mindustry.content.Liquids;
import mindustry.type.Item;
import mindustry.type.Liquid;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.blocks.distribution.MassDriver;
import mindustry.world.blocks.production.Drill;
import mindustry.world.blocks.production.Pump;
import mindustry.world.meta.Attribute;
import wh.content.WHBlocks;
import wh.content.WHItems;
import wh.content.WHLiquids;
import wh.entities.world.Psy.PsychicAttributeBlock;
import wh.pipelinePlanet.core.RecipeBook.Plan;
import wh.pipelinePlanet.core.RecipeBook.Recipe;
import wh.pipelinePlanet.karvex.KarvexLines.Bus;

class KarvexWorks {
    private final KarvexFort fort;
    private final KarvexBasePlan plan;
    private final KarvexRecipes recipes = KarvexRecipes.get();
    private final ObjectMap<Item, Seq<Tile>> mines;
    private final Seq<Tile> steam = new Seq<>(), water = new Seq<>(), oil = new Seq<>(), hot = new Seq<>();
    private final MassDriver driver = (MassDriver) WHBlocks.trackDriverPoint;
    private Tile origin;
    private int side;

    KarvexWorks(KarvexFort fort) {
        this.fort = fort;
        plan = fort.plan;
        mines = fort.mines;
        for (Tile tile : fort.land) {
            if (tile.floor().attributes.get(Attribute.heat) > 0f) hot.add(tile);
        }
        for (Tile tile : fort.vents) steam.add(tile);
        for (Tile tile : fort.pools) {
            if (plan.zones[tile.array()] == null) continue;
            if (tile.floor().liquidDrop == WHLiquids.swageWater) water.add(tile);
            if (tile.floor().liquidDrop == Liquids.oil) oil.add(tile);
        }
    }

    void build(Tile core, boolean alloy) {
        if (fort.belt == null || fort.pipe == null) {
            if (fort.options.psychic) psychic(core);
            return;
        }
        if (alloy && mines.containsKey(WHItems.molybdenum) && fort.options.alloy) {
            plan.failedLines++;
            Plan chain = recipes.plan(WHItems.molybdenumAlloy, 2f, product -> product instanceof Item item && mines.containsKey(item),
                    choice -> choice.block == WHBlocks.moSurgeSmelter || choice.block == WHBlocks.largeArmorSmelter
                            || choice.block == WHBlocks.carbideCrucible || choice.block == WHBlocks.manganeseSteelFurnace
                            || choice.block == WHBlocks.scrapFurance || choice.block == WHBlocks.slagHeatMaker);
            if (chain != null && chain.count(chain.choices.get(WHItems.molybdenumAlloy)) == 2) smelt(core, chain);
        }
        if (fort.options.psychic) psychic(core);
        fort.collect(core);
        if (origin != null) {
            for (int col : new int[]{-15, -4, 2, 8, 16}) {
                for (int row = -7; row < 7; row += 2) fort.wall(origin, col, row);
            }
            for (int col = -15; col <= 16; col += 2) {
                int edge = col < -4 ? 4 : col < 8 ? 8 : 6;
                fort.wall(origin, col, edge);
                fort.wall(origin, col, -edge - 1);
            }
        }
    }

    private void smelt(Tile core, Plan chain) {
        Seq<Tile> ore = mines.get(WHItems.molybdenum);
        int meanX = (int) (ore.sumf(tile -> tile.x) / ore.size), meanY = (int) (ore.sumf(tile -> tile.y) / ore.size);
        int targetX = meanX + (meanX > core.x ? -20 : 20);
        Seq<Tile> sites = fort.land.select(tile -> Math.abs(tile.x - targetX) <= 8 && Math.abs(tile.y - meanY) <= 8);
        sites.sort(tile -> Math.abs(tile.x - targetX) + Math.abs(tile.y - meanY));
        int attempts = 0;
        for (Tile site : sites) {
            if (attempts++ >= 32) break;
            boolean open = true;
            for (int col = -8; col <= 10; col++) {
                if (!plan.free(site.nearby(col, 0))) {
                    open = false;
                    break;
                }
            }
            if (!open) continue;
            int mark = plan.parts.size;
            origin = site;
            if (pair(chain)) {
                plan.failedLines--;
                plan.alloyLines++;

                break;
            }
            plan.rollback(mark);
            origin = null;
        }
    }

    private Tile at(int col, int row, Block block) {
        return origin.nearby(col, side * row - (side < 0 && block.size % 2 == 0 ? 1 : 0));
    }

    private boolean put(int col, int row, Block block) {
        return fort.place(at(col, row, block), block, 0);
    }

    private boolean pair(Plan chain) {
        if (!fort.options.allowed.contains(WHBlocks.armorRouter)) return false;
        Block slag = chain.choices.get(Liquids.slag).block;
        // 同类炉子隔一格，共用中间的卸料、分流线。热源必须贴坩埚。
        for (side = -1; side <= 1; side += 2) {
            int inward = side > 0 ? 3 : 1;
            if (!put(-13, 1, slag) || !fort.place(origin.nearby(-11, side), fort.pipe, 0)
                    || !put(-9, 2, WHBlocks.slagHeatMaker) || !put(-6, 2, chain.choices.get(Items.carbide).block)
                    || !put(-1, 2, chain.choices.get(WHItems.armorAlloy).block)
                    || !put(-1, 6, chain.choices.get(WHItems.manganeseSteel).block)
                    || !put(6, 2, chain.choices.get(WHItems.molybdenumAlloy).block)
                    || !put(5, 5, slag) || !fort.place(origin.nearby(6, side * 4), fort.pipe, inward)
                    || !put(13, 3, WHBlocks.Colossus)) return false;
            if (!put(-1, 5, WHBlocks.steelUnloader)) return false;
            plan.parts.peek().config = WHItems.manganeseSteel;
            if (!put(0, 5, WHBlocks.steelUnloader)) return false;
            plan.parts.peek().config = WHItems.chromium;
            if (!fort.place(origin.nearby(1, side * 5), fort.belt, inward)) return false;
            for (int col : new int[]{-11, -4, 3}) if (!put(col, 3, WHBlocks.powerNode)) return false;
        }
        if (!line(-5, -2, Items.carbide) || !line(1, 5, WHItems.armorAlloy) || !line(7, 11, WHItems.molybdenumAlloy))
            return false;
        for (int col : new int[]{-7, -6, 6}) {
            if (!fort.place(origin.nearby(col, 0), WHBlocks.steelUnloader, 0)) return false;
            plan.parts.peek().config = col == -7 ? Items.graphite : col == -6 ? Items.tungsten : WHItems.molybdenum;
        }
        Seq<Bus> inputs = new Seq<>();
        for (side = -1; side <= 1; side += 2) {
            if (!feed(inputs, 5, 7, 9, WHItems.oreSand) || !feed(inputs, -13, 3, 6, WHItems.oreSand)
                    || !feed(inputs, -1, 8, 9, WHItems.manganese) || !feed(inputs, 1, 6, 9, WHItems.chromium)
                    || !feed(inputs, side > 0 ? -5 : -7, 4, 6, side > 0 ? Items.tungsten : Items.graphite))
                return false;
        }
        side = 1;
        if (!feed(inputs, 7, 4, 9, WHItems.molybdenum)) return false;
        for (int index = inputs.size - 1; index >= 0; index--) {
            Bus input = inputs.get(index);
            Tile end = input.target;
            if (input.item != WHItems.molybdenum && fort.connectMine(input.item, end, 24)) continue;
            Tile inlet = end.nearby(0, end.y > origin.y ? 1 : -2);
            if (!send(inlet, input.item, end)) return false;
        }
        return true;
    }

    private boolean line(int from, int to, Item item) {
        if (!fort.place(origin.nearby(from, 0), WHBlocks.steelUnloader, 0)) return false;
        plan.parts.peek().config = item;
        boolean overflow = item == WHItems.molybdenumAlloy && fort.options.allowed.contains(WHBlocks.basicOverflowGate) && fort.options.allowed.contains(WHBlocks.lowResistanceBridge);
        for (int col = from + 1; col < to - 1; col++) {
            Block block = overflow && col == to - 2 ? WHBlocks.basicOverflowGate : fort.belt;
            if (!fort.place(origin.nearby(col, 0), block, 0)) return false;
        }
        return fort.place(origin.nearby(to - 1, 0), WHBlocks.armorRouter, 0)
                && fort.place(origin.nearby(to - 1, 1), fort.belt, 0) && fort.place(origin.nearby(to - 1, -1), fort.belt, 0);
    }

    private boolean feed(Seq<Bus> inputs, int col, int first, int last, Item item) {
        for (int row = first; row <= last; row++) {
            if (!fort.place(origin.nearby(col, side * row), fort.belt, side > 0 ? 3 : 1)) return false;
        }
        inputs.add(new Bus(origin.nearby(col, side * last), item, plan.lines.capacity));
        return true;
    }

    private boolean send(Tile inlet, Item item) {
        return send(inlet, item, null);
    }

    private boolean send(Tile inlet, Item item, Tile outlet) {
        Seq<Tile> sites = mines.get(item);
        if (inlet == null || sites == null || fort.touches(inlet, driver, outlet) || !fort.place(inlet, driver, 0))
            return false;
        Drill drill = (Drill) (item == WHItems.molybdenum ? WHBlocks.heavyCuttingDrill : item == WHItems.oreSand
                || item == Items.graphite ? WHBlocks.sandExcavator : WHBlocks.lavaDrill);
        Seq<Tile> pads = sites.select(tile -> tile.within(inlet, driver.range + 24f) && plan.free(tile) && drill.canMine(tile)
                && fort.coverage(tile, item, drill.size) >= (drill.size == 3 ? 8 : 12));
        pads.sort(tile -> plan.distance(tile, inlet) + Math.abs(tile.y - inlet.y) * 0.25f - fort.coverage(tile, item, drill.size));
        int attempts = 0;
        for (Tile pad : pads) {
            if (!fort.place(pad, drill, 0)) continue;
            int mark = plan.parts.size - 1;
            for (int dir = 0; dir < 4; dir++) {
                int shift = dir < 2 ? drill.size / 2 + 1 : (drill.size - 1) / 2 + 2;
                Tile from = pad.nearby(Geometry.d4x(dir) * shift, Geometry.d4y(dir) * shift);
                if (from == null || !from.within(inlet, driver.range) || fort.touches(from, driver, pad) || !fort.place(from, driver, 0))
                    continue;
                plan.parts.peek().config = new Point2(inlet.x - from.x, inlet.y - from.y);
                if (item != WHItems.molybdenum || cool(pad, drill)) return true;
                break;
            }
            plan.rollback(mark);
            if (++attempts >= (item == WHItems.molybdenum ? 5 : 12)) break;
        }
        return false;
    }

    private boolean cool(Tile pad, Drill drill) {
        Recipe drillUse = new Recipe(drill, -1, 60f, drill.consumers, null, null);
        float demand = drillUse.inputs.get(Liquids.water, 0f);
        Tile spring = steam.min(tile -> plan.layout[tile.array()].block == WHBlocks.ventDistiller && plan.distance(tile, pad) <= 18,
                tile -> plan.distance(tile, pad));
        boolean pump = fort.options.allowed.contains(WHBlocks.steelPump) && water.contains(tile -> plan.distance(tile, pad) < 20);
        Seq<Tile> graphite = mines.get(Items.graphite), chrome = mines.get(WHItems.chromium);
        boolean advanced = pump && oil.contains(tile -> plan.distance(tile, pad) <= 18) && chrome != null
                && chrome.contains(tile -> plan.distance(tile, pad) <= 24);
        boolean local = graphite != null && graphite.contains(tile -> plan.distance(tile, pad) <= 22);
        Seq<Recipe> choices = recipes.products.get(Liquids.water);
        if (choices == null) return false;
        Seq<Recipe> filters = choices.select(recipe -> recipe.supported && recipe.outputs.get(Liquids.water, 0f) >= demand
                && (recipe.block == WHBlocks.purificationTower && spring != null
                || recipe.block == WHBlocks.waterPurifier && pump && graphite != null
                || recipe.block == WHBlocks.T2WaterPurifier && advanced));
        filters.sort(recipe -> recipe.block == WHBlocks.purificationTower ? 0 : recipe.block == WHBlocks.waterPurifier && !local && advanced ? 25
                : recipe.block.size * recipe.block.size);
        for (Recipe recipe : filters) {
            int mark = plan.parts.size;
            if (filter(pad, spring, recipe, demand)) return true;
            plan.rollback(mark);
        }
        return false;
    }

    private boolean filter(Tile pad, Tile spring, Recipe recipe, float demand) {
        Tile source = spring;
        if (recipe.block != WHBlocks.purificationTower) {
            source = fort.land.min(tile -> plan.distance(tile, pad) <= 12 && fort.fits(tile, recipe.block),
                    tile -> plan.distance(tile, pad) + (tile.x == pad.x || tile.y == pad.y ? 0 : 4));
            if (source == null || !fort.place(source, recipe.block, 0)) return false;
            float flow = recipe.inputs.get(WHLiquids.swageWater, 0f);
            if (!pump(source, water, WHLiquids.swageWater, flow)) return false;
            if (recipe.inputs.containsKey(Items.graphite)) {
                Tile filter = source;
                boolean close = mines.get(Items.graphite).contains(tile -> plan.distance(tile, filter) <= 14);
                boolean fed = close && fort.connectMine(Items.graphite, source);
                for (int dir = 0; dir < 4 && !fed; dir++) {
                    int gap = dir < 2 ? recipe.block.size / 2 + 1 : (recipe.block.size - 1) / 2 + driver.size;
                    Tile inlet = source.nearby(Geometry.d4x(dir) * gap, Geometry.d4y(dir) * gap);
                    int mark = plan.parts.size;
                    fed = send(inlet, Items.graphite);
                    if (!fed) plan.rollback(mark);
                }
                if (!fed) return false;
            } else {
                Tile filter = source;
                Recipe plastic = recipes.select(Items.plastanium, recipe.inputs.get(Items.plastanium, 0f), choice -> choice.block == WHBlocks.plastaniumCompressor);
                if (plastic == null) return false;
                Tile press = null;
                for (int dir = 0; dir < 4; dir++) {
                    int gap = dir < 2 ? recipe.block.size / 2 + (plastic.block.size + 1) / 2 : (recipe.block.size - 1) / 2 + plastic.block.size / 2 + 1;
                    Tile site = filter.nearby(Geometry.d4x(dir) * gap, Geometry.d4y(dir) * gap);
                    if (site != null && !fort.touches(site, plastic.block, null) && fort.place(site, plastic.block, 0)) {
                        press = site;
                        break;
                    }
                }
                if (press == null || !fort.connectMine(WHItems.chromium, press)
                        || !pump(press, oil, Liquids.oil, plastic.inputs.get(Liquids.oil, 0f))) return false;
            }
        }
        if (!plan.lines.connect(pad, new Bus(source, null, recipe.outputs.get(Liquids.water, 0f)), demand))
            return false;
        if (recipe.block == WHBlocks.purificationTower) {
            plan.replace(plan.layout[source.array()], recipe.block);
            plan.vents--;
        }
        return true;
    }

    boolean pump(Tile source, Seq<Tile> pool, Liquid liquid, float demand) {
        Pump pump = (Pump) WHBlocks.steelPump;
        for (int count = 0; demand > 0.001f && count < 4; count++) {
            Tile pad = pool.min(tile -> plan.distance(tile, source) < 24 && tile.getLinkedTilesAs(pump, new Seq<>()).count(near ->
                    near.floor().liquidDrop == liquid && near.build == null && plan.layout[near.array()] == null
                            && plan.inside(near) && !plan.boundary.get(near.x, near.y)) == pump.size * pump.size, tile -> plan.distance(tile, source));
            if (pad == null) return false;
            plan.add(pad, pump, 0);
            float flow = 60f * pump.pumpAmount * pump.size * pump.size;
            if (!plan.lines.connect(source, new Bus(pad, null, flow), Math.min(flow, demand))) return false;
            demand -= flow;
        }
        return demand <= 0.001f;
    }

    private void psychic(Tile core) {
        PsychicAttributeBlock collector = (PsychicAttributeBlock) WHBlocks.psychicCollector;
        Recipe recipe = recipes.select(WHItems.cobalt, 1f, choice -> choice.block == WHBlocks.psychicConverter && choice.psychic > 0f);
        if (recipe == null) return;
        for (Tile site : hot) {
            int mark = plan.parts.size;
            int dir = site.x < core.x ? 1 : -1;
            for (int row : new int[]{0, 4}) {
                Tile pad = site.nearby(0, row);
                if (pad == null || collector.sumAttribute(collector.attribute, pad.x, pad.y) * collector.generationRate < recipe.psychic
                        || !fort.place(pad, collector, 0) || !fort.place(pad.nearby(dir * 2, 0), WHBlocks.psyNode, dir > 0 ? 0 : 2)
                        || !fort.place(pad.nearby(dir * 4, 0), recipe.block, 0)) break;
                plan.parts.peek().config = recipe.index;
                if (!fort.place(pad.nearby(dir > 0 ? 6 : -7, 0), WHBlocks.armoredContainer, 0)) break;
                if (row == 4) return;
            }
            plan.rollback(mark);
        }
    }
}

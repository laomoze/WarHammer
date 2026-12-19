package wh.pipelinePlanet.karvex;

import arc.math.Rand;
import arc.math.geom.Geometry;
import arc.math.geom.Point2;
import arc.struct.*;
import mindustry.content.Blocks;
import mindustry.game.Schematic.Stile;
import mindustry.type.Item;
import mindustry.world.Block;
import mindustry.world.Edges;
import mindustry.world.Tile;
import mindustry.world.blocks.distribution.ItemBridge;
import mindustry.world.blocks.logic.LogicBlock;
import mindustry.world.blocks.logic.LogicBlock.LogicLink;
import mindustry.world.blocks.power.PowerGenerator;
import mindustry.world.blocks.power.ThermalGenerator;
import mindustry.world.blocks.production.Drill;
import mindustry.world.blocks.production.GenericCrafter;
import mindustry.world.blocks.production.Pump;
import wh.content.WHItems;
import wh.content.WHUnitTypes;
import wh.entities.world.blocks.production.MultiCrafter;

import static wh.content.WHBlocks.*;
import static wh.content.WHBlocksEnvironment.*;

class KarvexWarp {
    private final KarvexFort fort;
    private final KarvexBasePlan plan;
    private final Tile center;
    private final int turn;
    private final Seq<Link> links = new Seq<>();
    private final Rand rand;
    private final boolean gate;
    private final OrderedMap<Tile, Block> deposits = new OrderedMap<>();
    private int offsetX, offsetY;

    private static class Link {
        Tile from, to;
        final boolean liquid;
        final int direction;

        Link(Tile from, Tile to, boolean liquid, int direction) {
            this.from = from;
            this.to = to;
            this.liquid = liquid;
            this.direction = direction;
        }
    }

    KarvexWarp(KarvexFort fort, Tile center, long seed, boolean gate) {
        this.fort = fort;
        this.plan = fort.plan;
        this.center = center;
        this.gate = gate;
        rand = new Rand(seed);
        turn = (int) seed & 3;
    }

    private boolean inside(Tile tile) {
        return plan.inside(tile);
    }

    float build() {
        var recipes = KarvexRecipes.get();
        var order = recipes.factories.get(energyWarpGate).find(recipe -> recipe.outputs.containsKey(WHUnitTypes.airB7));
        if (order == null) throw new IllegalStateException("Missing T7 warp plan");
        plan.core = put(0, 0, T3strongholdCore);
        if (gate) {
            put(-2, 0, energyWarpGate);
            plan.parts.peek().config = order.index;
        }
        // 两岸共用核心库存，铸甲区供装甲，港区只做折跃和本地中间件。
        put(-3, -8, remoteVault);
        put(-3, -6, steelUnloader);
        plan.parts.peek().config = WHItems.chromium;
        put(-3, -5, AutoGun);
        Tile relay = at(-20, -8);
        clearPad(relay, psyNode);
        plan.add(relay, psyNode, turn);
        for (Tile site : new Tile[]{at(-22, -8), at(-20, -12)}) {
            clearPad(site, psychicCollector);
            ground(site, psychicCollector, darkMagmaRock);
            plan.add(site, psychicCollector, 0);
        }
        float ceramic = order.inputs.get(WHItems.refineCeramite, 0f) / 2f;
        float cast = recipes.factories.get(ceramiteSteelFoundry).first().outputs.get(WHItems.ceramite, 0f);
        wing(ceramic > cast);
        excavate();
        links.sort(link -> link.direction >= 0 ? -1000 : plan.distance(link.from, link.to));
        for (Link link : links) {
            if (!route(link, false) && !route(link, true)) {
                throw new IllegalStateException("No route from " + plan.layout[link.from.array()].block + " to " + plan.layout[link.to.array()].block);
            }
        }
        // 炮线最后铺，不能在出料口旁再接一台钻头或路由器。
        for (int index = fort.startPart; index < plan.parts.size; index++) {
            Stile part = plan.parts.get(index);
            Tile site = plan.tiles.getn(part.x, part.y);
            for (Point2 edge : Edges.getEdges(part.block.size)) {
                Tile port = site.nearby(edge);
                if (plan.free(port)) plan.reserved.set(port.x, port.y);
            }
        }
        plan.siliconRows++;
        plan.steelRows++;
        plan.alloyLines++;
        plan.chromium = plan.graphite = true;
        float supply = 0f;
        float start = fort.load() - (gate ? energyWarpGate.consPower.usage * 60f : 0f);
        for (int index = fort.startPart; index < plan.parts.size; index++) {
            Stile part = plan.parts.get(index);
            if (part.block instanceof PowerGenerator generator) supply += generator.powerProduction * 60f;
            if (part.block instanceof ItemBridge && part.config == null) start -= part.block.consPower.usage * 60f;
        }
        // 冷启动不计反应堆出力。地热沿几处热区分组布置，给炮排留余量。
        ThermalGenerator thermal = (ThermalGenerator) T2thermalGenerator;
        float base = 0f, target = Math.max(start * 0.86f, fort.load() * 1.22f + 12000f - supply);
        for (int[] patch : new int[][]{{-39, -22}, {31, -32}, {35, 6}, {-39, -40}, {5, 42}, {-40, 34}}) {
            if (base >= target) break;
            int shift = rand.range(3);
            for (int row = 0; row < 4 && base < target; row++) {
                for (int col = 0; col < (row == 3 ? 3 : 5); col++) {
                    Tile site = at(patch[0] + shift + col * 3, patch[1] + row * 3);
                    if (!fort.fits(site, thermal) || site.drop() != null) continue;
                    ground(site, thermal, darkMagmaRock);
                    plan.add(site, thermal, 0);
                    base += thermal.powerProduction * thermal.sumAttribute(thermal.attribute, site.x, site.y) * 60f;
                }
            }
        }
        return supply + base;
    }

    private void district(int left, int bottom) {
        offsetX = left;
        offsetY = bottom;
    }

    private void divider(int left, int row, int length) {
        for (int col = 0; col < length; col += 2) {
            Tile tile = at(left + col, row);
            fort.wall(tile, 0, 0);
        }
    }

    private void wing(boolean moreCeramic) {
        if (!gate) {
            district(-51, 6);
            items(steel(1, 1), plan.core);
            district(-14, 5);
            items(steel(8, -1), plan.core);
        }
        district(gate ? -24 : -25, gate ? 6 : 8);
        Tile alloy = steel(1, 1);
        int coldX = rand.random(-49, -46);
        district(coldX, gate ? -6 : -9);
        Tile cobalt = mine(3, 25, cobaltOre), water = put(4, 25, purificationTower);
        Tile cold = put(1, 25, cryofluidMixer), coolant = put(2, 25, cryofluidMixer);
        items(cobalt, cold, coolant);
        liquid(water, cold, coolant);
        Tile vibranium = mine(1, 19, vibraniumOre), nitrogen = put(2, 19, LiquidNitrogenPlant);
        Tile air = put(3, 19, atmosphericSeparator);
        liquid(cold, vibranium);
        liquid(coolant, nitrogen);
        liquid(air, nitrogen);
        Tile airHeat = heater(3, 16, 1);
        Tile[] mills = {put(1, 13, ADMill), put(2, 13, ADMill)};
        liquid(water, cobalt);
        int hotX = gate ? -25 : -21;
        district(hotX, 3);
        Tile tungsten = mine(6, 19, Blocks.oreTungsten), moly = mine(8, 25, molybdenumOre);
        Tile slag = put(4, 19, slagExtractor), hot = put(5, 19, slagExtractor);
        Tile extra = put(3, 13, promethiumRefinery), lower = put(2, 7, slagExtractor);
        district(gate ? -13 : -12, gate ? -2 : -7);
        Tile melt = put(8, 19, slagExtractor);
        items(tungsten, slag, hot, melt);
        liquid(slag, airHeat);
        Tile ore = mine(8, 7, molybdenumOre), metal = mine(3, 7, Blocks.oreTungsten);
        Tile tower = put(8, 1, purificationTower);
        liquid(tower, tungsten, moly, ore);
        Tile crystal = put(7, 4, crystalEngraver), laser = put(7, 12, laserEngraver);
        Tile chipMetal = put(7, 19, moSurgeSmelter);
        liquid(melt, chipMetal, heater(7, 16, 3), heater(7, 9, 1));
        district(-15, gate ? -8 : -6);
        Tile steam = put(1, 1, purificationTower);
        Tile chrome = mine(3, 1, chromiumOre), plastic = put(4, 1, plastaniumCompressor), resin = put(5, 1, plastaniumCompressor);
        liquid(steam, metal, chrome);
        Tile oil = pump(6, 1, oilMineralSandWater);
        liquid(oil, plastic, resin);
        items(chrome, plastic, resin, plan.core);
        items(ore, crystal, chipMetal);
        items(alloy, chipMetal);
        items(chipMetal, laser);
        items(crystal, laser);
        items(laser, plan.core);
        items(metal, lower);
        Tile fluid = put(2, 1, promethiumRefinery);
        liquid(extra, laser);
        district(hotX, 3);
        for (int index = 0; index < 3; index++) {
            int col = 4 + index;
            Tile furnace = put(col + 1, 25, moSurgeSmelter);
            Tile foundry = put(col, 7, ceramiteSteelFoundry), refine = put(col, 13, ceramiteRefinery);
            items(moly, furnace);
            items(alloy, furnace);
            liquid(index == 0 ? slag : hot, furnace);
            items(furnace, refine);
            items(index == 2 ? resin : plastic, foundry);
            items(metal, foundry);
            items(foundry, refine);
            liquid(index == 2 ? extra : fluid, refine);
            liquid(index == 0 ? slag : hot, heater(col, 16, 3));
            liquid(lower, heater(col, 10, 1));
            if (index < 2) {
                Tile mill = mills[index];
                items(vibranium, mill);
                liquid(nitrogen, mill);
                items(refine, mill);
                items(mill, plan.core);
            } else {
                if (moreCeramic) {
                    Tile spare = put(7, 7, ceramiteSteelFoundry);
                    items(tungsten, spare);
                    items(resin, spare);
                    items(spare, refine);
                }
                items(refine, plan.core);
            }
        }
        divider(hotX + 21, 6, 20);
        divider(coldX + 4, gate ? 2 : 0, 14);
        district(gate ? -31 : -24, gate ? -14 : -12);
        fuel(fluid, extra, metal, resin, crystal, chrome, steam);
        divider(offsetX + 6, offsetY - 14, 16);
        divider(offsetX + 26, offsetY - 26, 12);
    }

    private Tile steel(int start, int step) {
        divider(offsetX + Math.min(start, start + step * 3) * 6, offsetY + 27, 20);
        int mill = start + step, inner = mill + step, end = inner + step;
        Tile manganese = mine(start, 45, manganeseOre), chrome = mine(mill, 45, chromiumOre);
        Tile carbon = mine(inner, 45, graphiticOre), tungsten = mine(end, 45, Blocks.oreTungsten);
        Tile steel = put(mill, 39, T2ManganeseSteelFurnace), armor = put(mill, 31, largeArmorSmelter);
        liquid(put(start, 39, purificationTower), manganese, chrome, steel);
        liquid(put(end, 39, purificationTower), carbon, tungsten);
        items(manganese, steel);
        items(chrome, steel, armor);
        items(steel, armor);
        Tile slag = put(inner, 39, slagExtractor);
        items(tungsten, slag);
        for (int col : new int[]{inner, end}) {
            Tile carbide = put(col, 31, carbideCrucible);
            liquid(slag, heater(col, 34, 3));
            items(carbon, carbide);
            items(tungsten, carbide);
            items(carbide, armor);
        }
        return armor;
    }

    private void fuel(Tile fluid, Tile extra, Tile metal, Tile resin, Tile crystal, Tile chrome, Tile steam) {
        boolean impact = gate;
        Tile reactor = put(1, -5, impact ? T2impactReactor : promethiunmRector), cell = put(1, -11, sealedPromethiumMill);
        Tile first = put(2, -5, promethiumRefinery), second = put(3, -5, impact ? promethiumRefinery : promethiunmRector);
        Tile source = pump(4, -5, promethium), ceramic = put(5, -5, ceramiteSteelFoundry);
        Tile fuel = put(6, -5, combustibleCrafter), powder = put(7, -11, combustibleCrafter);
        Tile glass = put(7, -5, arcKiln), manganese = mine(8, -5, manganeseOre), sand = mine(8, -11, mineralSand);
        liquid(steam, manganese, sand);
        items(manganese, glass);
        items(sand, glass, fuel, powder);
        items(chrome, fuel, powder);
        items(glass, crystal);
        items(powder, crystal);
        items(metal, ceramic);
        items(resin, ceramic);
        items(ceramic, cell);
        items(fuel, cell);
        liquid(source, first, fluid, extra);
        liquid(first, reactor);
        liquid(fluid, cell);

        Tile carbon = mine(1, -23, graphiticOre), graphite = mine(7, -17, graphiticOre);
        Tile quartz = mine(2, -23, quartzSand), silica = mine(3, -23, quartzSand);
        Tile uranium = mine(4, -23, uraniumOre), heavy = mine(5, -23, uraniumOre);
        if (impact) {
            items(cell, reactor);
            liquid(source, second);
            liquid(second, reactor);
        } else {
            liquid(first, second);
            items(uranium, reactor, second);
            items(cell, put(4, -29, decayGenerator), put(5, -29, decayGenerator));
            // 铀比精炼液先到。用普通处理器看本机液位，断冷却先停堆。
            Tile control = put(2, -8, juniorProcessor);
            Seq<LogicLink> reactors = new Seq<>();
            for (Tile target : new Tile[]{reactor, second}) {
                reactors.add(new LogicLink(target.x - control.x, target.y - control.y, "reactor" + (reactors.size + 1), true));
            }
            plan.parts.peek().config = LogicBlock.compress("getlink unit 0\nsensor fill unit @totalLiquids\nop greaterThan ready fill 10\ncontrol enabled unit ready 0 0 0\n"
                    + "getlink unit 1\nsensor fill unit @totalLiquids\nop greaterThan ready fill 10\ncontrol enabled unit ready 0 0 0", reactors);
        }
        Tile pure = put(6, -23, purificationTower), water = put(8, -17, purificationTower);
        Tile extraSand = mine(2, -29, quartzSand);
        liquid(put(1, -29, purificationTower), carbon, quartz, silica, extraSand);
        liquid(pure, uranium, heavy);
        liquid(water, graphite);
        Tile[] silicon = new Tile[5];
        for (int index = 0; index < silicon.length; index++) {
            silicon[index] = index < 3 ? put(index + 1, -17, siliconMixFurnace) : put(index == 3 ? 3 : 6, -29, siliconMixFurnace);
            items(index < 2 ? carbon : graphite, silicon[index]);
            items(index < 2 ? quartz : index == 4 ? extraSand : silica, silicon[index]);
        }
        Tile[] gas = new Tile[3];
        for (int index = 0; index < 3; index++) {
            gas[index] = put(index + 4, -17, electrolyzer);
            liquid(index == 0 ? pure : water, gas[index]);
        }
        for (int index = 0; index < 5; index++) {
            Tile product = put(index + 2, -11, entanglementSynthesizer);
            items(index < 2 ? uranium : heavy, product);
            items(silicon[index], product);
            links.add(new Link(gas[index / 2], product, true, (turn + 1) % 4));
            if (index == 0) {
                items(product, first);
                if (impact) items(product, second);
            } else if (index == 1) items(product, fluid, extra);
            else if (index == 2) items(product, cell);
            else items(product, plan.core);
        }
        Tile cracking = put(7, -23, crackingGenerator), well = pump(8, -23, promethium);
        for (int index = 0; index < gas.length; index++) {
            Tile target = index == 0 ? fuel : index == 1 ? powder : cracking;
            links.add(new Link(gas[index], target, true, (turn + 3) % 4));
        }
        liquid(well, cracking);
        for (int col = 7; col <= 8; col++) {
            Tile small = put(col, -28, smallPromethiumReactor);
            liquid(well, small);
            items(uranium, small);
        }
    }

    private Tile at(int col, int row) {
        int dx = Geometry.d4x(turn), dy = Geometry.d4y(turn);
        return center.nearby(col * dx - row * dy, col * dy + row * dx);
    }

    private Tile put(int col, int row, Block block) {
        int dx = Geometry.d4x(turn), dy = Geometry.d4y(turn);
        Tile anchor = at(offsetX + col * 6, offsetY + row);
        Tile tile = block.size % 2 == 1 ? anchor : anchor.nearby(Math.min(0, dx - dy), Math.min(0, dy + dx));
        clearPad(tile, block);
        plan.add(tile, block, block == electrolyzer ? turn : 0);
        if (block == purificationTower) ground(tile, block, darkRockVent);
        if (block == slagExtractor) ground(tile, block, darkMagmaRock);
        if (block == cryofluidMixer) plan.parts.peek().config = 0;
        return tile;
    }

    private void clearPad(Tile tile, Block block) {
        int reach = block.size / 2 + 3;
        for (int dx = -reach; dx <= reach; dx++)
            for (int dy = -reach; dy <= reach; dy++) {
                Tile near = tile.nearby(dx, dy);
                if (!inside(near) || plan.layout[near.array()] != null) continue;
                if (Math.abs(dx) + Math.abs(dy) > reach * 2 - rand.random(3)) continue;
                if (near.block().isStatic()) near.setBlock(Blocks.air);
                if (near.floor().isLiquid && Math.max(Math.abs(dx), Math.abs(dy)) <= reach - 2)
                    near.setFloor(darkRock.asFloor());
            }
        tile.getLinkedTilesAs(block, near -> {
            if (near.block().isStatic()) near.setBlock(Blocks.air);
            if (near.floor().isLiquid) near.setFloor(darkRock.asFloor());
            if (!plan.free(near))
                throw new IllegalStateException("Occupied " + block + " at " + tile.x + "," + tile.y + ": " + plan.layout[near.array()]);
        });
    }

    private void ground(Tile tile, Block block, Block floor) {
        tile.getLinkedTilesAs(block, near -> {
            near.setOverlay(Blocks.air);
            near.setFloor(floor.asFloor());
        });
    }

    private Tile heater(int col, int row, int direction) {
        Tile tile = put(col, row, slagHeatMaker);
        plan.parts.peek().rotation = (byte) ((turn + direction) % 4);
        return tile;
    }

    private Tile mine(int col, int row, Block ore) {
        Tile target = at(offsetX + col * 6, offsetY + row);
        deposits.put(target, ore);
        return target;
    }

    private void excavate() {
        ObjectMap<Tile, Tile> sites = new ObjectMap<>();
        Seq<Tile> pads = new Seq<>();
        ObjectMap<Item, Seq<Tile>> veins = new ObjectMap<>();
        var area = plan.zones[center.array()];
        for (int col = area.left; col <= area.right; col++)
            for (int row = area.bottom; row <= area.top; row++) {
                Tile tile = plan.tiles.getn(col, row);
                if (plan.free(tile) && tile.drop() != null) veins.get(tile.drop(), Seq::new).add(tile);
            }
        for (var entry : deposits) {
            Tile target = entry.key;
            Block ore = entry.value;
            Item item = ore.asFloor().itemDrop;
            Drill drill = (Drill) (ore == vibraniumOre ? highEnergyDrill : heavyCuttingDrill);
            Tile best = null;
            int score = Integer.MAX_VALUE;
            // 先找整块露天矿，零碎矿只在生成新地图时沿矿脉补齐。
            Seq<Tile> choices = veins.get(item, Seq::new);
            for (int pass = 0; pass < 2 && best == null; pass++) {
                if (pass == 1) {
                    choices = new Seq<>();
                    for (int dx = -28; dx <= 28; dx++)
                        for (int dy = -28; dy <= 28; dy++) {
                            Tile tile = target.nearby(dx, dy);
                            if (plan.free(tile) && tile.drop() == null) choices.add(tile);
                        }
                }
                for (Tile tile : choices) {
                    int distance = plan.distance(tile, target);
                    if (distance >= score || !fort.fits(tile, drill)) continue;
                    int covered = 0;
                    boolean clear = true;
                    for (Tile pad : tile.getLinkedTilesAs(drill, pads)) {
                        if (pad.drop() == item) covered++;
                        else if (pad.drop() != null || KarvexHydrologyPass.paved(pad.floor())) clear = false;
                    }
                    if (!clear || pass == 0 && covered < drill.size * drill.size / 2) continue;
                    int radius = drill.size / 2 + 2;
                    for (int dx = -radius; dx <= radius && clear; dx++)
                        for (int dy = -radius; dy <= radius; dy++) {
                            Tile near = tile.nearby(dx, dy);
                            if (!inside(near) || plan.layout[near.array()] != null) {
                                clear = false;
                                break;
                            }
                        }
                    int cost = distance + (drill.size * drill.size - covered) * 4;
                    if (!clear || cost >= score) continue;
                    best = tile;
                    score = cost;
                }
            }
            if (best == null) throw new IllegalStateException("No deposit for " + item);
            if (ore == mineralSand || ore == quartzSand) ground(best, drill, ore);
            else {
                KarvexOrePass.deposit(best, ore, rand, 11, 3, tile -> plan.free(tile) && tile.drop() == null && !KarvexHydrologyPass.paved(tile.floor()));
                best.getLinkedTilesAs(drill, tile -> tile.setOverlay(ore));
            }
            clearPad(best, drill);
            plan.add(best, drill, 0);
            sites.put(target, best);
        }
        for (Link link : links) {
            if (!link.liquid) link.from = sites.get(link.from, link.from);
            else link.to = sites.get(link.to, link.to);
        }
    }

    private Tile pump(int col, int row, Block floor) {
        Tile tile = put(col, row, steelPump);
        ground(tile, steelPump, floor);
        return tile;
    }

    private void items(Tile source, Tile... targets) {
        for (Tile target : targets) links.add(new Link(source, target, false, -1));
    }

    private void liquid(Tile source, Tile... targets) {
        for (Tile target : targets) links.add(new Link(source, target, true, -1));
    }

    private static class Step {
        final Tile tile;
        final Step next;
        final int cost, score;

        Step(Tile tile, Step next, int cost, int score) {
            this.tile = tile;
            this.next = next;
            this.cost = cost;
            this.score = score;
        }
    }

    private boolean clear(Tile tile, Stile owner, boolean liquid, boolean end, boolean cut) {
        if (!plan.free(tile) && !(cut && inside(tile) && tile.block().isStatic() && !tile.floor().isLiquid
                && plan.layout[tile.array()] == null)) return false;
        for (int dir = 0; dir < 4; dir++) {
            Stile near = plan.layout[tile.nearby(dir).array()];
            if (near == null || near == owner) continue;
            Block block = near.block;
            if (block == (liquid ? lowResistanceConduit : lowResistanceBridge)) {
                if (end != (near.config == null)) return false;
            } else if (block == (liquid ? steelConduit : steelDust)) {
                if (end) return false;
            } else if (end) {
                if (liquid ? block.hasLiquids : block.hasItems) return false;
            } else if (block instanceof GenericCrafter factory) {
                if (liquid ? factory.outputLiquids != null : factory.outputItems != null) return false;
            } else if (liquid ? block instanceof Pump || block instanceof MultiCrafter : block instanceof Drill)
                return false;
        }
        return true;
    }

    // 从收料端反推桥位。第一段不能朝向出料厂，末段不能挡住接收口。
    private boolean route(Link link, boolean cut) {
        ItemBridge bridge = (ItemBridge) (link.liquid ? lowResistanceConduit : lowResistanceBridge);
        IntIntMap inputs = new IntIntMap(), outputs = new IntIntMap(), costs = new IntIntMap();
        PQueue<Step> queue = new PQueue<>(128, (first, second) -> Integer.compare(first.score, second.score));
        for (Tile pad : new Tile[]{link.from, link.to}) {
            Stile owner = plan.layout[pad.array()];
            Point2[] edges = Edges.getEdges(owner.block.size), inner = Edges.getInsideEdges(owner.block.size);
            for (int index = 0; index < edges.length; index++) {
                Tile port = pad.nearby(edges[index]);
                int dir = port.relativeTo(pad.nearby(inner[index]));
                Stile existing = plan.layout[port.array()];
                boolean merge = pad == plan.core && existing != null && existing.block == bridge && existing.config == null;
                if (!merge && !clear(port, owner, link.liquid, pad == link.to, false)) continue;
                if (pad == link.from) {
                    if (link.direction < 0 || link.direction == (dir + 2) % 4) inputs.put(port.array(), dir);
                } else {
                    outputs.put(port.array(), dir);
                    queue.add(new Step(port, null, 0, plan.distance(port, link.from)));
                }
            }
        }
        int limit = cut ? 24000 : 1600;
        while (!queue.empty() && inputs.size > 0 && limit-- > 0) {
            Step step = queue.poll();
            Tile to = step.tile;
            if (step.cost > costs.get(to.array(), 0)) continue;
            for (int dir = 0; dir < 4; dir++) {
                if (outputs.get(to.array(), -1) == dir) continue;
                for (int span = 1; span <= bridge.range; span++) {
                    Tile from = to.nearby(Geometry.d4x(dir) * span, Geometry.d4y(dir) * span);
                    if (!inside(from)) break;
                    int pos = from.array();
                    if (outputs.containsKey(pos)) continue;
                    if (inputs.containsKey(pos)) {
                        if (inputs.get(pos, -1) == (dir + 2) % 4) continue;
                        if (step.next == null && plan.free(to) && span <= 4 && inputs.get(pos, -1) == dir && outputs.get(to.array(), -1) == (dir + 2) % 4
                                && straight(from, to, (dir + 2) % 4, link.liquid)) return true;
                        for (Step path = step; path != null; path = path.next) {
                            if (from.block().isStatic()) from.setBlock(Blocks.air);
                            plan.add(from, bridge, 0);
                            plan.parts.peek().config = new Point2(path.tile.x - from.x, path.tile.y - from.y);
                            from = path.tile;
                        }
                        if (plan.free(from)) plan.add(from, bridge, 0);
                        return true;
                    }
                    int cost = step.cost + span + 6 + (from.block().isStatic() ? 18 : 0);
                    if (cost >= costs.get(pos, Integer.MAX_VALUE) || !clear(from, null, link.liquid, false, cut)) continue;
                    costs.put(pos, cost);
                    queue.add(new Step(from, step, cost, cost + plan.distance(from, link.from) * 2));
                }
            }
        }
        return false;
    }

    private boolean straight(Tile from, Tile to, int dir, boolean liquid) {
        for (Tile tile = from.nearby(dir); tile != to; tile = tile.nearby(dir)) {
            if (!clear(tile, null, liquid, false, false)) return false;
        }
        for (Tile tile = from; tile != to.nearby(dir); tile = tile.nearby(dir))
            plan.add(tile, liquid ? steelConduit : steelDust, dir);
        return true;
    }
}

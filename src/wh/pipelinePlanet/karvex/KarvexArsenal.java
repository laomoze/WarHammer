package wh.pipelinePlanet.karvex;

import arc.math.geom.Geometry;
import arc.math.geom.Point2;
import arc.struct.IntIntMap;
import arc.struct.Seq;
import mindustry.content.Items;
import mindustry.content.Liquids;
import mindustry.type.Item;
import mindustry.type.Liquid;
import mindustry.world.Block;
import mindustry.world.Edges;
import mindustry.world.Tile;
import mindustry.world.blocks.distribution.ItemBridge;
import mindustry.world.blocks.production.Drill;
import mindustry.world.blocks.units.UnitFactory;
import wh.content.WHBlocks;
import wh.content.WHItems;
import wh.content.WHLiquids;
import wh.content.WHUnitTypes;
import wh.entities.world.blocks.unit.MultReconstructor;

class KarvexArsenal {
    private final KarvexFort fort;
    private final KarvexBasePlan plan;
    private final ItemBridge belt = (ItemBridge) WHBlocks.lowResistanceBridge, pipe = (ItemBridge) WHBlocks.lowResistanceConduit;
    private Tile core;

    KarvexArsenal(KarvexFort fort) {
        this.fort = fort;
        plan = fort.plan;
    }

    boolean aircraft(Tile site) {
        core = site;
        UnitFactory factory = (UnitFactory) WHBlocks.airFactory;
        MultReconstructor module = (MultReconstructor) WHBlocks.t2Module;
        int recipe = factory.plans.indexOf(choice -> choice.unit == WHUnitTypes.airB1);
        var upgrade = module.upgradeCosts.keys().toSeq().find(pair -> pair[0] == WHUnitTypes.airB1 && pair[1] == WHUnitTypes.airB2);
        if (recipe < 0 || upgrade == null || factory.plans.get(recipe).requirements.length != 3 || module.upgradeCosts.get(upgrade).length != 3)
            return false;
        if (!fort.place(at(0, 5), factory, 1)) return false;
        plan.parts.peek().config = recipe;
        if (!fort.place(at(0, 8), module, 1) || !fort.place(at(3, 8), WHBlocks.electrolyzer, 3)) return false;
        // 机身直送改装器，三路材料从核心左侧绕入；电解槽朝左出氢。
        for (int lane = 0; lane < 3; lane++) {
            if (!unload(lane - 1, 3, factory.plans.get(recipe).requirements[lane].item)
                    || !unload(-2, lane - 1, module.upgradeCosts.get(upgrade)[lane].item)) return false;
            int left = lane - 5, top = 9 - lane;
            for (int col = -3; col > left; col--) if (!fort.place(at(col, lane - 1), fort.belt, 2)) return false;
            for (int row = lane - 1; row < top; row++) if (!fort.place(at(left, row), fort.belt, 1)) return false;
            for (int col = left; col <= -2; col++) if (!fort.place(at(col, top), fort.belt, 0)) return false;
        }
        if (!fort.options.industrial) return water(at(3, 8));
        if (!fort.options.allowed.contains(WHBlocks.steelPump)) return false;
        for (Tile pool : fort.pools) {
            if (!fort.intake(pool, false)) continue;
            for (int dir = 0; dir < 4; dir++) {
                Tile filter = fort.pad(pool, dir, 0, 2, 3);
                int mark = plan.parts.size;
                if (!fort.place(filter, WHBlocks.waterPurifier, 0)) continue;
                plan.add(pool, WHBlocks.steelPump, 0);
                if (fort.connectMine(Items.graphite, filter) && link(filter, at(3, 8), pipe)) return true;
                plan.rollback(mark);
            }
        }
        return false;
    }

    boolean build(Tile site) {
        core = site;
        UnitFactory factory = (UnitFactory) WHBlocks.tankFactory;
        MultReconstructor module = (MultReconstructor) WHBlocks.t5Module;
        int recipe = factory.plans.indexOf(choice -> choice.unit == WHUnitTypes.tankA1);
        var upgrade = module.upgradeCosts.keys().toSeq().find(pair -> pair[0] == WHUnitTypes.tankA1 && pair[1] == WHUnitTypes.tankA2);
        if (recipe < 0 || upgrade == null || factory.plans.get(recipe).requirements.length != 4 || module.upgradeCosts.get(upgrade).length != 4)
            return false;
        if (!fort.place(core, WHBlocks.T3strongholdCore, 0) || !put(8, 0, factory) || !put(16, 0, module)) return false;
        plan.parts.get(plan.parts.size - 2).config = recipe;
        for (int col = 21; col <= 29; col++)
            for (int row = -4; row <= 4; row++) if (!plan.free(at(col, row))) return false;
        // 坦克厂正对改装器，中间不能隔一格。四种升级材料沿外侧平行绕入。
        for (int lane = 0; lane < 4; lane++) {
            if (!unload(4, lane - 2, factory.plans.get(recipe).requirements[lane].item)
                    || !unload(1 - lane, 4, module.upgradeCosts.get(upgrade)[lane].item)) return false;
            int top = 6 + lane, end = 13 + lane;
            for (int row = 5; row < top; row++) if (!fort.place(at(1 - lane, row), fort.belt, 1)) return false;
            for (int col = 1 - lane; col < end; col++) if (!fort.place(at(col, top), fort.belt, 0)) return false;
            for (int row = top; row >= 5; row--) if (!fort.place(at(end, row), fort.belt, 3)) return false;
        }
        if (!put(10, -5, WHBlocks.promethiumRefinery) || !put(6, -5, WHBlocks.atmosphericSeparator)
                || !fort.place(at(6, -8), WHBlocks.decayHeater, 1)) return false;
        for (int col : new int[]{13, 19}) {
            if (!put(col, -6, WHBlocks.LiquidNitrogenPlant) || !put(col + 3, -6, WHBlocks.cryofluidMixer)) return false;
            plan.parts.peek().config = 0;
            if (!put(col, -8, WHBlocks.atmosphericSeparator) || !fort.place(at(col, -11), WHBlocks.decayHeater, 1))
                return false;
        }
        boolean shared = plan.modules.contains(zone -> zone.recipe.outputs.containsKey(Items.plastanium));
        for (int col : new int[]{-10, -14}) {
            if (!put(col, 5, WHBlocks.ceramiteSteelFoundry) || !shared && !put(col, 8, WHBlocks.plastaniumCompressor)
                    || !put(col, -5, WHBlocks.entanglementSynthesizer) || !put(col, -8, WHBlocks.electrolyzer))
                return false;
        }
        if (!put(-3, 0, belt)) return false;
        for (int lane = 0; lane < 2; lane++) {
            if (!unload(-3, lane + 2, shared ? Items.plastanium : WHItems.chromium) || !unload(-3, -lane - 1, Items.silicon)
                    || !unload(2 - lane * 2, -3, WHItems.cobalt)) return false;
        }
        if (!unload(-2, -3, WHItems.entanglement)) return false;
        for (int lane = 0; lane < 2; lane++) {
            int col = -10 - lane * 4;
            if (!link(at(-3, lane + 2), at(col, shared ? 5 : 8), belt) || !link(at(-3, -lane - 1), at(col, -5), belt)
                    || !link(at(2 - lane * 2, -3), at(16 + lane * 6, -6), belt)
                    || !link(at(col, 5), at(-3, 0), belt) || !link(at(col, -5), at(-3, 0), belt)) return false;
        }
        if (!link(at(-2, -3), at(10, -5), belt) || !pump(WHLiquids.orePromethium, at(10, -5))) return false;
        for (int col : new int[]{6, 13, 19}) {
            Tile heater = at(col, col == 6 ? -8 : -11);
            if (!water(heater) || !mine(WHItems.uranium, heater)) return false;
        }
        for (int lane = 0; lane < 2; lane++) {
            int col = -10 - lane * 4;
            if (!water(at(16 + lane * 6, -6)) || !water(at(col, -8)) || !shared && !pump(Liquids.oil, at(col, 8))
                    || !mine(Items.tungsten, at(col, 5)) || !mine(WHItems.uranium, at(col, -5))) return false;
        }
        for (int col = 21; col <= 29; col++)
            for (int row = -4; row <= 4; row++) plan.zones[at(col, row).array()] = null;
        for (int col = -17; col <= 22; col += 2) {
            fort.wall(core, col, 10);
            fort.wall(core, col, -14);
        }
        for (int col = -16; col < -7; col += 2) fort.wall(core, col, 0);
        for (int col : new int[]{-17, -8, 3}) for (int row = -12; row < 10; row += 2) fort.wall(core, col, row);
        return true;
    }

    private Tile at(int col, int row) {
        return core.nearby(col, row);
    }

    private boolean put(int col, int row, Block block) {
        return fort.place(at(col, row), block, 0);
    }

    private boolean unload(int col, int row, Item item) {
        if (!put(col, row, WHBlocks.steelUnloader)) return false;
        plan.parts.peek().config = item;
        return true;
    }

    private boolean mine(Item item, Tile target) {
        Drill drill = (Drill) WHBlocks.lavaDrill;
        Tile site = fort.land.min(tile -> tile.drop() == item && drill.canMine(tile) && fort.coverage(tile, item, drill.size) >= 12
                && !fort.touches(tile, drill, null), tile -> plan.distance(tile, target) - fort.coverage(tile, item, drill.size));
        return site != null && fort.place(site, drill, 0) && link(site, target, belt);
    }

    private boolean water(Tile target) {
        Tile vent = fort.vents.min(tile -> plan.layout[tile.array()].block == WHBlocks.ventDistiller, tile -> plan.distance(tile, target));
        if (vent == null || !link(vent, target, pipe)) return false;
        plan.replace(plan.layout[vent.array()], WHBlocks.purificationTower);
        plan.vents--;
        return true;
    }

    private boolean pump(Liquid liquid, Tile target) {
        Block pump = WHBlocks.steelPump;
        Tile site = fort.pools.min(tile -> tile.floor().liquidDrop == liquid && tile.getLinkedTilesAs(pump, new Seq<>()).count(near ->
                near.floor().liquidDrop == liquid && plan.inside(near) && plan.layout[near.array()] == null && near.build == null
                        && !plan.boundary.get(near.x, near.y)) == pump.size * pump.size, tile -> plan.distance(tile, target));
        if (site == null) return false;
        plan.add(site, pump, 0);
        return link(site, target, pipe);
    }

    private boolean exit(Tile tile) {
        return tile.x >= core.x + 21 && tile.x <= core.x + 29 && Math.abs(tile.y - core.y) <= 4;
    }

    private boolean link(Tile source, Tile target, ItemBridge bridge) {
        Seq<Tile> queue = new Seq<>();
        IntIntMap next = new IntIntMap(), inputs = new IntIntMap(), outputs = new IntIntMap();
        for (Tile pad : new Tile[]{source, target}) {
            Block block = plan.layout[pad.array()].block;
            if (block == bridge) {
                queue.add(pad);
                continue;
            }
            Point2[] edges = Edges.getEdges(block.size), inside = Edges.getInsideEdges(block.size);
            for (int index = 0; index < edges.length; index++) {
                Tile port = pad.nearby(edges[index]);
                if (!plan.free(port) || exit(port)) continue;
                if (bridge == pipe && block == WHBlocks.waterPurifier && !clear(port)) continue;
                int dir = port.relativeTo(pad.nearby(inside[index]));
                if (pad == source) {
                    inputs.put(port.array(), dir);
                } else {
                    outputs.put(port.array(), dir);
                    queue.add(port);
                }
            }
        }
        if (inputs.size == 0) return false;
        // 从接收端逆推，避开与桥方向相反的进出口。
        for (int cursor = 0; cursor < queue.size && cursor < 3200; cursor++) {
            Tile to = queue.get(cursor);
            for (int dir = 0; dir < 4; dir++) {
                if (outputs.get(to.array(), -1) == dir || to == target && dir == 0) continue;
                for (int step = bridge.range; step > 0; step--) {
                    Tile from = to.nearby(Geometry.d4x(dir) * step, Geometry.d4y(dir) * step);
                    if (!plan.free(from) || exit(from) || outputs.containsKey(from.array()) || next.containsKey(from.array()))
                        continue;
                    if (bridge == pipe && fort.options.industrial && !inputs.containsKey(from.array()) && !clear(from))
                        continue;
                    if (inputs.get(from.array(), -1) == (dir + 2) % 4) continue;
                    next.put(from.array(), to.array());
                    if (inputs.containsKey(from.array())) {
                        while (next.containsKey(from.array())) {
                            Tile end = plan.tiles.geti(next.get(from.array(), -1));
                            plan.add(from, bridge, 0);
                            plan.parts.peek().config = new Point2(end.x - from.x, end.y - from.y);
                            from = end;
                        }
                        if (from != target) plan.add(from, bridge, 0);
                        return true;
                    }
                    queue.add(from);
                }
            }
        }
        return false;
    }

    private boolean clear(Tile port) {
        for (int side = 0; side < 4; side++) {
            Tile near = port.nearby(side);
            if (near == null || !plan.inside(near) || near.floor().liquidDrop != null) return false;
            var part = plan.layout[near.array()];
            if (part != null && part.block == WHBlocks.steelPump) return false;
        }
        return true;
    }
}

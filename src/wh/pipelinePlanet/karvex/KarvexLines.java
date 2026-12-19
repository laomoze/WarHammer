package wh.pipelinePlanet.karvex;

import arc.math.geom.Geometry;
import arc.math.geom.Point2;
import arc.struct.IntIntMap;
import arc.struct.ObjectSet;
import arc.struct.PQueue;
import arc.struct.Seq;
import mindustry.game.Schematic.Stile;
import mindustry.type.Item;
import mindustry.type.Liquid;
import mindustry.world.Block;
import mindustry.world.Edges;
import mindustry.world.Tile;
import mindustry.world.blocks.defense.turrets.ItemTurret;
import mindustry.world.blocks.distribution.Conveyor;
import mindustry.world.blocks.distribution.StackConveyor;
import mindustry.world.blocks.liquid.Conduit;
import mindustry.world.blocks.production.Drill;
import mindustry.world.blocks.production.GenericCrafter;
import mindustry.world.blocks.production.Pump;
import mindustry.world.meta.Attribute;
import wh.content.WHBlocks;
import wh.pipelinePlanet.karvex.KarvexBasePlan.Role;

public class KarvexLines {
    public static class Options {
        public final Seq<Block> belts = Seq.with(WHBlocks.basicDust, WHBlocks.steelDust, WHBlocks.armorDust);
        public final Seq<Block> stacks = Seq.with(WHBlocks.ceramiteConveyor, WHBlocks.armorCoverStackBelt);
        public final Seq<Block> pipes = Seq.with(WHBlocks.lightConduit, WHBlocks.steelConduit);
        public final Seq<Block> pumps = Seq.with(WHBlocks.basicPump, WHBlocks.steelPump, WHBlocks.gravityPump);
        public final Seq<Block> fittings = Seq.with(WHBlocks.armorRouter, WHBlocks.armorJunction, WHBlocks.armorFluidJunction, WHBlocks.mixedFluidJunction, WHBlocks.armorFluidRouter, WHBlocks.lowResistanceBridge, WHBlocks.basicOverflowGate, WHBlocks.lowResistanceConduit);
        public final Seq<Seq<Block>> groups = Seq.with(belts, stacks, pipes, pumps, fittings);
        public final ObjectSet<Block> allowed = new ObjectSet<>();
        public boolean packLong = true, alloy = true, psychic = true, tanks;
        boolean industrial;

        public Options() {
            for (Seq<Block> group : groups) allowed.addAll(group);
        }
    }

    static class Bus {
        final Tile target;
        final Item item;
        final ObjectSet<Tile> taps = new ObjectSet<>();
        float left, demand;
        Liquid liquid;
        Tile inlet;
        Bus parent;

        Bus(Tile target, Item item, float left) {
            this.target = target;
            this.item = item;
            this.left = left;
        }
    }

    private static class Step {
        final Tile tile;
        final Step prev;
        final int dir, cost, score, length;

        Step(Tile tile, Step prev, int dir, int cost, Tile target) {
            this.tile = tile;
            this.prev = prev;
            this.dir = dir;
            this.cost = cost;
            length = prev == null ? 0 : prev.length + 1;
            score = cost + 8 * (Math.abs(tile.x - target.x) + Math.abs(tile.y - target.y));
        }
    }

    private final KarvexBasePlan plan;
    private final Options options;
    private final Conveyor belt;
    private final StackConveyor stack;
    final Block pipe;
    final Seq<Pump> pumps = new Seq<>();
    final float capacity;
    private final PQueue<Step> queue = new PQueue<>(128, (first, second) -> Integer.compare(first.score, second.score));
    private final IntIntMap costs = new IntIntMap();
    final IntIntMap fronts = new IntIntMap();
    private final ObjectSet<Tile> reserved = new ObjectSet<>();

    KarvexLines(KarvexBasePlan plan, Options options) {
        this.plan = plan;
        this.options = options;
        belt = (Conveyor) options.belts.find(options.allowed::contains);
        stack = (StackConveyor) options.stacks.find(options.allowed::contains);
        pipe = options.pipes.find(options.allowed::contains);
        for (Block block : options.pumps) if (options.allowed.contains(block)) pumps.add((Pump) block);
        capacity = belt != null ? belt.displayedSpeed : stack == null ? 0f : stack.speed * stack.itemCapacity * 60f;
    }

    boolean hasBelt() {
        return belt != null || stack != null;
    }

    boolean connect(Tile mine, Bus bus, float amount) {
        Seq<Tile> route = find(mine, bus, null, null);
        if (route == null) return false;
        lay(route, bus, amount);
        return true;
    }

    boolean connectPair(Tile mine, Bus chrome, Tile other, Bus metal) {
        Seq<Tile> first = find(mine, chrome, null, null);
        if (first == null) return false;
        Seq<Tile> second = find(other, metal, first, null);
        if (second == null) return false;
        reserve(second);
        lay(first, chrome, plan.rate(mine, chrome.item));
        reserve(null);
        lay(second, metal, plan.rate(other, metal.item));
        return true;
    }

    boolean feed(Bus supply, Tile gun, float demand) {
        if (!hasBelt()) return false;
        Bus outlet = new Bus(gun, supply.item, demand);
        Seq<Tile> route = find(supply.target, outlet, null, supply);
        if (route == null) return false;
        if (supply.taps.contains(route.first())) {
            Tile tap = route.first();
            plan.layout[tap.array()].block = WHBlocks.armorRouter;
            Tile side = tap.nearby((tap.relativeTo(route.get(1)) + 2) % 4);
            if (side != null) plan.unload.set(side.x, side.y);
            plan.joins++;
        }
        lay(route, outlet, demand);
        if (supply.inlet == null && route.size > 2) supply.inlet = route.get(1);
        supply.taps.addAll(outlet.taps);
        supply.demand += demand;
        return true;
    }

    boolean reinforce(Bus extra, Bus supply) {
        if (belt == null || supply.inlet == null) return false;
        Stile part = plan.layout[supply.inlet.array()];
        if (part.block != belt && part.block != stack) return false;
        Bus input = new Bus(supply.inlet, supply.item, 0f);
        input.taps.add(supply.inlet);
        if (!connect(extra.target, input, extra.left)) return false;
        extra.parent = supply;
        supply.left += extra.left;
        return true;
    }

    private void reserve(Seq<Tile> route) {
        reserved.clear();
        if (route != null) reserved.addAll(route);
    }

    // 从钻头边缘找干线，液体按反方向铺。方向也算状态，直走比反复拐弯便宜。
    private Seq<Tile> find(Tile mine, Bus bus, Seq<Tile> first, Bus supply) {
        boolean fluid = bus.item == null, packetOnly = !fluid && belt == null;
        Stile source = plan.layout[mine.array()], target = plan.layout[bus.target.array()];
        Tile gun = fluid ? mine : bus.target;
        int face = fluid && source.block instanceof ItemTurret ? -1 : fronts.get(gun.array(), -1);
        int rear = face < 0 ? 0 : ((fluid ? source : target).block.size - (face < 2 ? 1 : 0)) / 2;
        queue.clear();
        costs.clear();
        reserve(first);
        Point2[] edges = Edges.getEdges(source.block.size), inside = Edges.getInsideEdges(source.block.size);
        for (int index = 0; index < edges.length; index++) {
            Tile start = mine.nearby(inside[index]), next = mine.nearby(edges[index]);
            if (next == null) continue;
            int dir = start.relativeTo(next);
            if (!fluid && source.block instanceof Conveyor && dir != source.rotation) continue;
            if (fluid && source.block instanceof Conduit && dir == source.rotation) continue;
            queue.add(new Step(start, null, dir, 0, bus.target));
        }
        // 炮弹从同一条干线侧分，不能把打包带中段切成路由器。
        if (supply != null && belt != null && options.allowed.contains(WHBlocks.armorRouter)) {
            for (Tile tap : supply.taps) {
                Stile part = plan.layout[tap.array()];
                if (part.block != belt) continue;
                Tile back = tap.nearby((part.rotation + 2) % 4), front = tap.nearby(part.rotation);
                if (back == null || front == null) continue;
                Stile before = plan.layout[back.array()], after = plan.layout[front.array()];
                if (before == null || before.block != belt || before.rotation != part.rotation || after == null)
                    continue;
                if (!(after.block instanceof ItemTurret) && (after.block != belt || after.rotation != part.rotation))
                    continue;
                for (int side = 1; side <= 3; side += 2) {
                    int dir = (part.rotation + side) % 4;
                    Tile opposite = tap.nearby((dir + 2) % 4);
                    if (opposite != null && (plan.layout[opposite.array()] != null || opposite.build != null)) continue;
                    queue.add(new Step(tap, null, dir, 0, bus.target));
                }
            }
        }
        int limit = 6000, distance = Math.abs(mine.x - bus.target.x) + Math.abs(mine.y - bus.target.y);
        int maxLength = distance + Math.min(10, distance / 2 + 3);
        boolean compact = fluid && plan.zones[mine.array()] != null && plan.zones[mine.array()].role == Role.outpost;
        if (compact) maxLength = Math.min(16, distance + 1);
        while (!queue.empty() && limit-- > 0) {
            Step step = queue.poll();
            Tile tile = step.tile;
            if (step.cost > costs.get(tile.array() * 4 + step.dir, Integer.MAX_VALUE)) continue;
            boolean crossing = step.prev != null && plan.layout[tile.array()] != null;
            direction:
            for (int dir = 0; dir < 4; dir++) {
                boolean turn = dir != step.dir;
                if (turn && (step.prev == null || crossing || (dir + 2) % 4 == step.dir)) continue;
                if (turn && !fluid && belt == WHBlocks.armorDust && plan.layout[step.prev.tile.array()] != null)
                    continue;
                Tile next = tile.nearby(dir);
                if (next == null) continue;
                Stile part = plan.layout[next.array()];
                if (bus.taps.contains(next) ? canJoin(part, dir, fluid) : part == target) {
                    if (!fluid && face >= 0 && dir != face) continue;
                    if (!fluid && part == target && part.block instanceof Conveyor && (dir + 2) % 4 == part.rotation)
                        continue;
                    if (part == target && part.block == WHBlocks.lowResistanceBridge && part.config instanceof Point2 link
                            && Geometry.d4x(dir) * link.x + Geometry.d4y(dir) * link.y < 0) continue;
                    if (crossing || (step.prev == null && supply == null)) continue;
                    if (step.prev != null && packetOnly && (turn || step.prev.prev == null || !clearTail(tile, step.prev.tile, next)))
                        continue;
                    Seq<Tile> route = Seq.with(next);
                    for (Step back = step; back != null; back = back.prev) route.add(back.tile);
                    return route.reverse();
                }
                // 炮位正面留给墙，横向补给线只能走炮排后面。
                if (face >= 0 && plan.zones[next.array()] == plan.zones[gun.array()]
                        && (next.x - gun.x) * Geometry.d4x(face) + (next.y - gun.y) * Geometry.d4y(face) >= -rear)
                    continue;
                if (step.length >= maxLength || reserved.contains(next) || (!fluid && plan.unload.get(next.x, next.y)))
                    continue;
                if (packetOnly && first != null && next.relativeTo(first.get(first.size - 2)) != -1) continue;
                if (part == null) {
                    if (!plan.free(next) || next.floor().attributes.get(Attribute.steam) > 0f) continue;
                } else if (packetOnly || crossing || junction(next, dir, fluid) == null) {
                    continue;
                }
                int cost = step.cost + 10 + (turn ? 46 : 0) + (part == null ? 0 : 24);
                if (options.industrial) {
                    if (plan.street.get(next.x, next.y) && !turn) cost -= 2;
                    if (plan.divider.get(next.x, next.y)) cost += turn ? 35 : 9;
                }
                if (next.overlay().itemDrop != null) cost += 5;
                if (compact && turn) cost -= 30;
                if (plan.style != null) {
                    int axis = dir % 2 == 0 ? KarvexLayout.horizontal : KarvexLayout.vertical;
                    cost += (9 - plan.style.at(next.x, next.y, axis)) / 3;
                }
                int key = next.array() * 4 + dir;
                if (cost - 2 >= costs.get(key, Integer.MAX_VALUE)) continue;
                for (Step back = step.prev; back != null; back = back.prev) {
                    if (back.tile == next) continue direction;
                }
                boolean blocked = false, parallel = false;
                for (int side = 0; side < 4; side++) {
                    Tile near = next.nearby(side);
                    if (near == null) continue;
                    Stile other = plan.layout[near.array()];
                    if (other != null && other != source && other != target) {
                        // 蒸馏机向四周排水，旁边的油管也会被灌满。
                        if (fluid && (other.block instanceof Pump || other.block == WHBlocks.armorFluidRouter || other.block == WHBlocks.lowResistanceConduit
                                || other.block.outputsLiquid && !(other.block instanceof Conduit))) blocked = true;
                        if (!fluid && (other.block instanceof Drill || other.block instanceof GenericCrafter || other.block == WHBlocks.trackDriverPoint
                                || other.block == WHBlocks.basicUnloader || other.block == WHBlocks.steelUnloader || other.block == WHBlocks.armorRouter))
                            blocked = true;
                        // 交叉器后面一旦接了带子，对面的分流器也会往这条带子送货。
                        if (!fluid && other.block == WHBlocks.armorJunction) {
                            Tile across = near.nearby(side);
                            Stile feeder = across == null ? null : plan.layout[across.array()];
                            if (feeder != null && feeder.block == WHBlocks.armorRouter) blocked = true;
                        }
                        if (blocked) break;
                    }
                    if (other != null && side % 2 != dir % 2 && other.rotation % 2 == dir % 2
                            && (other.block instanceof Conveyor || other.block instanceof StackConveyor || other.block instanceof Conduit))
                        parallel = true;
                }
                if (blocked) continue;
                if (parallel) cost -= 2;
                if (compact) {
                    for (int side = 0; side < 4; side++) {
                        Tile near = next.nearby(side);
                        if (near != null && plan.layout[near.array()] != null) {
                            cost -= 4;
                            break;
                        }
                    }
                }
                if (cost >= costs.get(key, Integer.MAX_VALUE)) continue;
                costs.put(key, cost);
                queue.add(new Step(next, step, dir, cost, bus.target));
            }
        }
        return null;
    }

    private boolean canJoin(Stile part, int dir, boolean fluid) {
        if (fluid) return part.block == pipe && options.allowed.contains(WHBlocks.armorFluidRouter);
        return belt != null && (part.block == belt || part.block == stack) && (dir + 2) % 4 != part.rotation;
    }

    private Block junction(Tile tile, int dir, boolean fluid) {
        Stile part = plan.layout[tile.array()];
        boolean otherFluid = part.block instanceof Conduit;
        if ((!otherFluid && !(part.block instanceof Conveyor)) || dir % 2 == part.rotation % 2) return null;
        Tile back = tile.nearby((part.rotation + 2) % 4), front = tile.nearby(part.rotation);
        if (back == null || front == null) return null;
        Stile before = plan.layout[back.array()], after = plan.layout[front.array()];
        if (before == null || after == null || before.block != part.block || before.rotation != part.rotation || after.block != part.block)
            return null;
        Block cross = crossingBlock(fluid, otherFluid);
        return options.allowed.contains(cross) ? cross : null;
    }

    private Block crossingBlock(boolean fluid, boolean otherFluid) {
        return fluid != otherFluid ? WHBlocks.mixedFluidJunction : fluid ? WHBlocks.armorFluidJunction : WHBlocks.armorJunction;
    }

    private boolean clearTail(Tile tile, Tile back, Tile front) {
        for (int side = 0; side < 4; side++) {
            Tile near = tile.nearby(side);
            if (near == null || near == back || near == front) continue;
            Stile other = plan.layout[near.array()];
            if (other != null || reserved.contains(near) || near.build != null) return false;
        }
        return true;
    }

    private void lay(Seq<Tile> route, Bus bus, float amount) {
        boolean fluid = bus.item == null;
        int last = route.size - 2, load = -1, end = -1;
        if (!fluid && belt == null) {
            load = 1;
            end = last;
        }
        if (bus.taps.contains(route.peek())) {
            if (fluid) plan.replace(plan.layout[route.peek().array()], WHBlocks.armorFluidRouter);
            plan.joins++;
        }
        for (int index = 1; index <= last; index++) {
            Tile tile = route.get(index);
            int dir = tile.relativeTo(route.get(index + (fluid ? -1 : 1)));
            Stile old = plan.layout[tile.array()];
            if (old != null) {
                plan.replace(old, crossingBlock(fluid, old.block instanceof Conduit));
                continue;
            }
            boolean packed = index >= load && index <= end;
            plan.add(tile, fluid ? pipe : packed ? stack : belt, dir);
            if (index == end) {
                // 尾端会朝两侧卸货，后放的仓库也不能贴过来。
                for (int side = 1; side <= 3; side += 2) {
                    Tile near = tile.nearby((dir + side) % 4);
                    if (near != null) plan.unload.set(near.x, near.y);
                }
            }
            if (!packed || index == load) bus.taps.add(tile);
        }
        bus.left -= amount;
    }
}

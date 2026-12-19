package wh.pipelinePlanet.karvex;

import arc.math.Mathf;
import arc.math.geom.Geometry;
import arc.math.geom.Point2;
import arc.math.geom.Vec2;
import arc.struct.GridBits;
import arc.struct.Seq;
import mindustry.ai.Astar;
import mindustry.content.Blocks;
import mindustry.content.Items;
import mindustry.game.Team;
import mindustry.game.Schematic;
import mindustry.game.Schematic.Stile;
import mindustry.gen.Building;
import mindustry.type.Item;
import mindustry.type.ItemStack;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.blocks.defense.turrets.ItemTurret;
import mindustry.world.blocks.defense.turrets.ItemTurret.ItemTurretBuild;
import mindustry.world.blocks.power.PowerNode;
import mindustry.world.blocks.production.Drill;
import mindustry.world.blocks.storage.CoreBlock.CoreBuild;
import mindustry.world.blocks.units.UnitFactory;
import mindustry.world.blocks.units.UnitFactory.UnitFactoryBuild;
import mindustry.world.blocks.units.UnitFactory.UnitPlan;
import wh.content.WHBlocks;
import wh.content.WHBlocksEnvironment;
import wh.content.WHItems;
import wh.pipelinePlanet.core.GenContext;
import wh.pipelinePlanet.data.RoomAnchor;

import static mindustry.Vars.state;
import static mindustry.Vars.tilesize;

class KarvexIndustry {
    static boolean expand(GenContext ctx, RoomAnchor room, GridBits road) {
        Team team = state.rules.waveTeam;
        Tile center = ctx.tiles.getn(room.x, room.y);
        for (int dx = -6; dx <= 6; dx++) {
            for (int dy = -7; dy <= 7; dy++) {
                Tile tile = center.nearby(dx, dy);
                if (tile == null || tile.build != null || tile.floor().isLiquid || !tile.floor().hasSurface()
                        || road.get(tile.x, tile.y) || tile.solid()) return false;
            }
        }

        // 两排工厂共用核心仓库，东西进料，南北出兵。
        center.setBlock(WHBlocks.strongholdCore, team);
        CoreBuild core = (CoreBuild) center.build;
        state.teams.registerCore(core);
        Tile entrance = ctx.mainRoute.min(tile -> Mathf.dst2(tile.x, tile.y, room.x, room.y));
        core.commandPos = new Vec2(entrance.worldx(), entrance.worldy());
        Item[] inputs = {Items.graphite, Items.silicon, WHItems.chromium};
        UnitPlan plan = ((UnitFactory) WHBlocks.groundFactory).plans.first();
        for (ItemStack stack : plan.requirements) {
            if (stack.item != WHItems.chromium)
                core.items.add(stack.item, Mathf.ceil(stack.amount * 16f * state.rules.unitCost(team)));
        }
        Tile generator = center.nearby(5, 4);
        generator.getLinkedTilesAs(WHBlocks.ventDistiller, tile -> {
            tile.setFloor(WHBlocksEnvironment.chromiteVent.asFloor());
            tile.setOverlay(Blocks.air);
        });
        generator.setBlock(WHBlocks.ventDistiller, team);
        Building last = null;
        for (int side = -1; side <= 1; side += 2) {
            int row = side < 0 ? -2 : 3;
            for (int offset = -1; offset <= 1; offset++) {
                Tile loader = center.nearby(offset, row);
                loader.setBlock(WHBlocks.basicUnloader, team);
                loader.build.configureAny(inputs[offset + 1]);
            }
            Tile factory = center.nearby(0, row + side * 2);
            factory.setBlock(WHBlocks.groundFactory, team, side < 0 ? 3 : 1);
            factory.build.configureAny(0);
            ((UnitFactoryBuild) factory.build).commandPos = core.commandPos.cpy();
            Tile exit = factory.nearby(0, side * 3);
            for (Tile step : Astar.pathfind(exit, entrance, tile -> 1f, tile -> !tile.solid() && !tile.floor().isDeep())) {
                road.set(step.x, step.y);
            }
            for (int distance = 2; distance <= 7; distance++) {
                for (int offset = -1; offset <= 1; offset++) {
                    road.set(factory.x + offset, factory.y + distance * side);
                }
            }
            Tile tower = center.nearby(side < 0 ? -5 : 4, -3);
            tower.setBlock(WHBlocks.t2PowerNode, team);
            Building node = tower.build;
            if (last != null) node.configureAny(last.pos());
            else node.configureAny(generator.pos());
            node.configureAny(factory.pos());
            last = node;
            int edge = side < 0 ? -2 : 3;
            Tile loader = center.nearby(edge, 2);
            loader.setBlock(WHBlocks.basicUnloader, team);
            loader.build.configureAny(WHItems.manganese);
            center.nearby(edge + side, 2).setBlock(WHBlocks.Spike, team);
        }

        for (int side = -1; side <= 1; side += 2) {
            Tile port = center.nearby(side < 0 ? -2 : 3, 0);
            Building node = center.nearby(side < 0 ? -5 : 4, -3).build;
            Item item = side < 0 ? WHItems.chromium : WHItems.manganese;
            int amount = 0;
            for (ItemStack stack : plan.requirements) {
                if (stack.item == item) amount = Mathf.ceil(2f * stack.amount * state.rules.unitCost(team)
                        * state.rules.unitBuildSpeed(team) * ((Drill) WHBlocks.electronicPneumaticDrill).getDrillTime(item) / plan.time);
            }
            mineVein(ctx, port, node, item, side, Math.max(amount, side < 0 ? 12 : 16), road);
        }
        return true;
    }

    private static void mineVein(GenContext ctx, Tile port, Building node, Item item, int side, int needed, GridBits road) {
        Drill drill = (Drill) WHBlocks.electronicPneumaticDrill;
        Seq<Tile> pads = new Seq<>(), footprint = new Seq<>(), belts = new Seq<>();
        for (int distance = 3; distance <= 14; distance++) {
            for (int offset = -11; offset <= 11; offset++) {
                Tile pad = port.nearby(distance * side, offset);
                if (pad == null || pad.getLinkedTilesAs(drill, footprint).size != 4) continue;
                if (footprint.contains(tile -> tile.block() != Blocks.air || tile.floor().isLiquid || road.get(tile.x, tile.y)))
                    continue;
                if (footprint.count(tile -> tile.drop() == item && drill.canMine(tile)) >= 3) pads.add(pad);
            }
        }
        pads.sort(pad -> Mathf.dst(port.x, port.y, pad.x, pad.y) - 5f * pad.getLinkedTilesAs(drill, footprint).count(tile -> tile.drop() == item));
        belts.add(port);
        for (Tile pad : pads) {
            pad.getLinkedTilesAs(drill, footprint);
            if (footprint.contains(tile -> tile.block() != Blocks.air)) continue;
            if (!node.within(pad.worldx(), pad.worldy(), 17f * tilesize)) continue;
            Tile join = belts.min(tile -> Mathf.dst2(tile.x, tile.y, pad.x, pad.y));
            Tile edge = footprint.min(tile -> Mathf.dst2(tile.x, tile.y, join.x, join.y));
            Seq<Tile> path = Astar.pathfind(join, edge, tile -> tile.drop() == item ? 3f : 1f,
                    tile -> tile == edge || (tile.block() == Blocks.air && tile.floor().hasSurface() && !tile.floor().isLiquid
                            && !road.get(tile.x, tile.y) && !footprint.contains(tile, true) && Mathf.within(tile.x, tile.y, port.x, port.y, 19f)));
            if (path.isEmpty() || path.size > 24) continue;
            if (port.block() == Blocks.air) port.setBlock(WHBlocks.basicDust, node.team, side < 0 ? 0 : 2);
            Tile previous = join;
            for (Tile belt : path) {
                if (belt == edge) break;
                belt.setBlock(WHBlocks.basicDust, node.team, belt.relativeTo(previous));
                belts.add(belt);
                previous = belt;
            }
            needed -= footprint.count(tile -> tile.drop() == item);
            pad.setBlock(drill, node.team);
            node.configureAny(pad.pos());
            if (needed <= 0) break;
        }
    }

    static void defend(GenContext ctx, RoomAnchor room, GridBits road) {
        Team team = state.rules.waveTeam;
        int radius = room.radius + 3;
        GridBits inside = new GridBits(ctx.width(), ctx.height());
        Seq<Tile> border = new Seq<>();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                Tile tile = ctx.tiles.get(room.x + dx, room.y + dy);
                if (tile == null || tile.team() != team || tile.build == null) continue;
                for (int ox = -3; ox <= 3; ox++) {
                    for (int oy = -3; oy <= 3; oy++) {
                        if (Math.abs(ox) + Math.abs(oy) > 5) continue;
                        Tile near = tile.nearby(ox, oy);
                        if (near == null || inside.get(near.x, near.y)) continue;
                        inside.set(near.x, near.y);
                        border.add(near);
                    }
                }
            }
        }
        // 按建筑外缘围墙，山体和出兵道不盖墙。
        Seq<Tile> guns = new Seq<>();
        for (Tile tile : border) {
            if (tile.block() != Blocks.air || tile.floor().isLiquid || road.get(tile.x, tile.y)) continue;
            for (Point2 side : Geometry.d4) {
                Tile outside = tile.nearby(side);
                if (outside == null || inside.get(outside.x, outside.y) || outside.solid()) continue;
                tile.setBlock(WHBlocks.primarySteelWall, team);
                Tile gun = tile.nearby(-side.x, -side.y);
                if (gun == null || gun.block() != Blocks.air || !gun.floor().hasSurface() || gun.floor().isLiquid
                        || road.get(gun.x, gun.y) || guns.contains(other -> Mathf.within(other.x, other.y, gun.x, gun.y, 7f)))
                    break;
                gun.setBlock(WHBlocks.Spike, team);
                ItemTurretBuild turret = (ItemTurretBuild) gun.build;
                while (turret.acceptItem(null, WHItems.manganese)) turret.handleItem(null, WHItems.manganese);
                guns.add(gun);
                break;
            }
        }
    }

    static void place(GenContext ctx, Schematic fort, CoreBuild core, int left, int bottom, int rotation) {
        Seq<Building> nodes = new Seq<>();
        for (Stile part : fort.tiles) {
            if (!(part.block instanceof PowerNode)) continue;
            Building node = ctx.tiles.getn(left + part.x, bottom + part.y).build;
            if (part.config instanceof Point2[] links) {
                for (Point2 link : links) {
                    int pos = Point2.pack(node.tileX() + link.x, node.tileY() + link.y);
                    if (!node.power.links.contains(pos)) node.configureAny(pos);
                }
            }
            nodes.add(node);
        }

        float chromeDemand = 0f, ammoDemand = 0f;
        float threat = Mathf.clamp(ctx.sector.threat);
        for (Stile part : fort.tiles) {
            Building build = ctx.tiles.getn(left + part.x, bottom + part.y).build;
            if (build instanceof UnitFactoryBuild factory && factory.currentPlan >= 0) {
                factory.commandPos = core.commandPos.cpy();
                UnitPlan plan = ((UnitFactory) part.block).plans.get(factory.currentPlan);
                for (ItemStack stack : plan.requirements) {
                    float cost = stack.amount * state.rules.unitCost(core.team);
                    if (stack.item == WHItems.chromium) {
                        chromeDemand += cost * state.rules.unitBuildSpeed(core.team) / plan.time;
                    } else {
                        core.items.add(stack.item, Mathf.ceil(cost * Mathf.lerp(8f, 16f, threat)));
                    }
                }
            } else if (part.block instanceof ItemTurret turret && turret.ammoTypes.containsKey(WHItems.manganese)) {
                float ammoPerBurst = turret.ammoPerShot * (turret.consumeAmmoOnce ? 1 : turret.shoot.shots);
                ammoDemand += ammoPerBurst / (turret.reload * turret.ammoTypes.get(WHItems.manganese).ammoMultiplier);
            }
        }

        // 炮塔不是一直开火，按威胁等级预留 35% 到 55% 的持续供弹量。
        ammoDemand *= Mathf.lerp(0.35f, 0.55f, threat);

        for (Stile part : fort.tiles) {
            if (part.block != WHBlocks.basicDust) continue;
            int x = left + part.x, y = bottom + part.y;
            // 随蓝图旋转，左侧输送线供工厂，右侧供炮塔。
            boolean chrome = part.rotation == rotation;
            placeMine(ctx, part, ctx.tiles.getn(x, y), nodes, chrome ? WHItems.chromium : WHItems.manganese,
                    chrome ? WHBlocksEnvironment.chromiumOre : WHBlocksEnvironment.manganeseOre, chrome ? chromeDemand : ammoDemand);
        }
    }

    private static void placeMine(GenContext ctx, Stile portPart, Tile port, Seq<Building> nodes, Item item, Block ore, float demand) {
        Drill drill = (Drill) WHBlocks.electronicPneumaticDrill;
        int needed = Mathf.ceil(demand * drill.getDrillTime(item));
        Point2 in = Geometry.d4[portPart.rotation], side = Geometry.d4[(portPart.rotation + 1) % 4];
        Seq<Tile> pads = new Seq<>(4);
        Seq<Tile> footprint = new Seq<>(4);
        for (int row = 0; row < 2; row++) {
            for (int offset = -2; offset <= 1; offset += 3) {
                int x = port.x - in.x * (2 + row * 2) + side.x * offset + Math.min(0, -in.x) + Math.min(0, side.x);
                int y = port.y - in.y * (2 + row * 2) + side.y * offset + Math.min(0, -in.y) + Math.min(0, side.y);
                Tile pad = ctx.tiles.get(x, y);
                if (pad == null) continue;
                pad.getLinkedTilesAs(drill, footprint);
                if (footprint.size != drill.size * drill.size || footprint.contains(tile -> tile.block() != Blocks.air
                        || tile.floor().isLiquid || !tile.floor().hasSurface())) continue;
                int length = (port.x - pad.x) * in.x + (port.y - pad.y) * in.y + Math.max(0, -in.x - in.y);
                boolean connected = true;
                for (int distance = 1; distance <= length; distance++) {
                    Tile belt = ctx.tiles.get(port.x - in.x * distance, port.y - in.y * distance);
                    if (belt == null || belt.block() != Blocks.air || !belt.floor().hasSurface() || belt.floor().isLiquid) {
                        connected = false;
                        break;
                    }
                }
                if (connected) pads.add(pad);
            }
        }
        pads.sort(pad -> -pad.getLinkedTilesAs(drill, footprint).count(tile -> tile.drop() == item));

        int supplied = 0, length = 0;
        for (Tile pad : pads) {
            pad.getLinkedTilesAs(drill, footprint);
            int oreTiles = footprint.count(tile -> tile.drop() == item);
            // 先用已有矿，主堡缺产量时只沿钻机的排布补矿。
            int target = Mathf.clamp(needed - supplied, 2, drill.size * drill.size);
            for (Tile tile : footprint) {
                if (oreTiles >= target) break;
                if (tile.drop() == null && tile.floor() != WHBlocksEnvironment.oreSalt) {
                    tile.setOverlay(ore);
                    oreTiles++;
                }
            }
            if (oreTiles < 2 || 2 * oreTiles <= footprint.count(tile -> drill.canMine(tile))) continue;
            supplied += oreTiles;
            int along = (port.x - pad.x) * in.x + (port.y - pad.y) * in.y;
            length = Math.max(length, along + Math.max(0, -in.x - in.y));
            pad.setBlock(drill, port.team());
            Building node = nodes.min(candidate -> ((PowerNode) candidate.block).linkValid(candidate, pad.build)
                    ? candidate.dst2(pad.build) : Float.POSITIVE_INFINITY);
            if (node != null && ((PowerNode) node.block).linkValid(node, pad.build) && !node.power.links.contains(pad.pos()))
                node.configureAny(pad.pos());
            if (supplied >= needed) break;
        }
        for (int distance = 1; distance <= length; distance++) {
            Tile belt = ctx.tiles.getn(port.x - in.x * distance, port.y - in.y * distance);
            if (belt.block() != Blocks.air) break;
            belt.setBlock(WHBlocks.basicDust, port.team(), portPart.rotation);
        }
    }
}

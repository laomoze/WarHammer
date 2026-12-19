package wh.pipelinePlanet.karvex;

import arc.math.Rand;
import arc.math.geom.Geometry;
import arc.math.geom.Point2;
import arc.struct.GridBits;
import arc.struct.IntMap;
import arc.struct.IntSeq;
import arc.struct.Seq;
import mindustry.content.Blocks;
import mindustry.content.Liquids;
import mindustry.game.Schematic.Stile;
import mindustry.game.Team;
import mindustry.type.Item;
import mindustry.type.Liquid;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.Tiles;
import mindustry.world.blocks.defense.turrets.ItemTurret;
import mindustry.world.blocks.defense.turrets.LiquidTurret;
import mindustry.world.blocks.defense.turrets.Turret;
import mindustry.world.blocks.power.PowerNode;
import mindustry.world.blocks.power.ThermalGenerator;
import mindustry.world.blocks.production.Drill;
import mindustry.world.blocks.production.Pump;
import mindustry.world.blocks.storage.CoreBlock;

import mindustry.world.meta.Attribute;
import wh.content.WHBlocks;
import wh.content.WHItems;
import wh.content.WHLiquids;
import wh.pipelinePlanet.core.RecipeBook.Recipe;
import wh.pipelinePlanet.karvex.KarvexLines.Bus;
import wh.pipelinePlanet.karvex.KarvexLines.Options;

public class KarvexBasePlan {
    public enum Mode {auto, mine, factory, defense, wall, district}

    public enum Role {auto, basic, alloy, armor, outpost}

    enum Post {pump, foundry, gate, battery, flame, flank}

    public static class Zone {
        public final int left, bottom, right, top;
        public final Mode mode;
        public final Role role;
        public final int count;
        public final Block turret;
        public final Recipe recipe;
        KarvexLayout style;
        boolean warp, gate;
        Post post = Post.gate;

        public Zone(Mode mode, int x1, int y1, int x2, int y2) {
            this(mode, x1, y1, x2, y2, -1, null);
        }

        public Zone(Role role, int x1, int y1, int x2, int y2) {
            this(Mode.auto, x1, y1, x2, y2, -1, null, role, null);
        }

        public Zone(Mode mode, int x1, int y1, int x2, int y2, int count, Block turret) {
            this(mode, x1, y1, x2, y2, count, turret, Role.auto, null);
        }

        public Zone(Recipe recipe, int x1, int y1, int x2, int y2) {
            this(Mode.district, x1, y1, x2, y2, -1, null, Role.auto, recipe);
        }

        boolean contains(Zone other) {
            return left <= other.left && bottom <= other.bottom && right >= other.right && top >= other.top;
        }

        boolean overlaps(Zone other) {
            return left <= other.right && bottom <= other.top && right >= other.left && top >= other.bottom;
        }

        private Zone(Mode mode, int x1, int y1, int x2, int y2, int count, Block turret, Role role, Recipe recipe) {
            this.recipe = recipe;
            this.role = role;
            this.mode = mode;
            this.count = count;
            this.turret = turret;
            left = Math.min(x1, x2);
            bottom = Math.min(y1, y2);
            right = Math.max(x1, x2);
            top = Math.max(y1, y2);
        }
    }

    public final Seq<Stile> parts = new Seq<>();
    public int drills, factories, walls, vents, skipped, joins, cooled;
    public int guns, wired, missing, supplied, slow;
    public Tile core;
    public final Seq<Tile> cores = new Seq<>();
    final Seq<Tile> fronts = new Seq<>();
    private Zone active;
    KarvexLayout style;
    public float powerUse, powerMade;
    public int alloyLines, failedLines;
    public int grouped, failedDistricts;
    public final Seq<Zone> modules = new Seq<>();
    final GridBits reserved, street, divider;
    final Seq<Zone> districts = new Seq<>();
    int siliconRows, steelRows;
    boolean graphite, chromium;
    public boolean tanks;
    private final Seq<Stile> changed = new Seq<>();
    private final Seq<Block> previous = new Seq<>();
    private final IntSeq marks = new IntSeq();
    final Tiles tiles;
    final Stile[] layout;
    final GridBits unload;
    final GridBits boundary;
    final Zone[] zones;
    final KarvexLines lines;
    private final Seq<Bus> water = new Seq<>();
    private final Seq<Tile> targets = new Seq<>();
    private final Rand rand;
    private final Drill drill = (Drill) WHBlocks.electronicPneumaticDrill;

    public KarvexBasePlan(Tiles tiles, Seq<Zone> areas, long seed) {
        this(tiles, areas, seed, new Options());
    }

    public KarvexBasePlan(Tiles tiles, Seq<Zone> areas, long seed, Options options) {
        this(tiles, areas, seed, options, Team.crux);
    }

    public KarvexBasePlan(Tiles tiles, Seq<Zone> areas, long seed, Options options, Team team) {
        this.tiles = tiles;
        rand = new Rand(seed);
        layout = new Stile[tiles.width * tiles.height];
        unload = new GridBits(tiles.width, tiles.height);
        lines = new KarvexLines(this, options);
        boundary = new GridBits(tiles.width, tiles.height);
        zones = new Zone[tiles.width * tiles.height];
        Seq<Zone> defenses = new Seq<>();
        reserved = new GridBits(tiles.width, tiles.height);
        street = new GridBits(tiles.width, tiles.height);
        divider = new GridBits(tiles.width, tiles.height);
        districts.addAll(areas.select(area -> area.mode == Mode.district));
        failedDistricts = districts.size;
        if (districts.any()) areas = areas.select(area -> area.mode != Mode.district);
        for (Zone area : areas) {
            if (area.mode == Mode.defense) defenses.add(area);
            for (int x = area.left; x <= area.right; x++) {
                for (int y = area.bottom; y <= area.top; y++) {
                    Tile tile = tiles.get(x, y);
                    if (tile == null) continue;
                    if (area.mode != Mode.wall) zones[tile.array()] = area;
                    else if (x == area.left || x == area.right || y == area.bottom || y == area.top) boundary.set(x, y);
                }
            }
        }
        boolean forts = areas.any() && lines.hasBelt() && !areas.contains(area -> area.mode != Mode.auto
                || area.right - area.left < 42 || area.top - area.bottom < 42);
        if (forts) {
            for (Tile tile : tiles) {
                if (tile.overlay() == Blocks.spawn || tile.isCenter() && tile.block() instanceof CoreBlock
                        && tile.team() != team && tile.team() != Team.derelict) fronts.add(tile);
                if (zones[tile.array()] != null && tile.build != null && tile.team() == team) {
                    forts = false;
                    break;
                }
            }
        }
        if (forts) {
            Seq<Zone> order = areas.copy();
            Seq<Zone> accepted = new Seq<>();
            for (Zone zone : districts) {
                if (zone.recipe == null || zone.left < 0 || zone.bottom < 0 || zone.right >= tiles.width || zone.top >= tiles.height
                        || areas.count(owner -> owner.contains(zone) && owner.role != Role.armor && owner.role != Role.outpost) != 1
                        || areas.count(owner -> owner.overlaps(zone)) != 1 || accepted.contains(zone::overlaps))
                    continue;
                accepted.add(zone);
                reserve(zone, true);
            }
            districts.set(accepted);
            order.sort(area -> area.role == Role.armor ? 2 : area.role == Role.alloy ? 1 : 0);
            for (Zone area : order) {
                active = area;
                style = area.style;
                core = null;
                water.clear();
                new KarvexFort(this, options).build(area, rand.nextLong());
                if (core != null) cores.add(core);
            }
            if (cores.any() && siliconRows == 0) missing++;
            if (cores.any() && steelRows == 0) missing++;
            if (cores.any() && !graphite) missing++;
            if (cores.any() && !chromium) missing++;
            active = null;
            style = null;
            core = cores.isEmpty() ? null : cores.first();
            return;
        }
        Seq<Tile> ore = new Seq<>(), works = new Seq<>(), existing = new Seq<>();
        Seq<Bus> ammo = new Seq<>();
        boolean industry = areas.contains(area -> area.mode == Mode.auto || area.mode == Mode.factory || area.mode == Mode.mine);
        GridBits checked = new GridBits(tiles.width, tiles.height);
        for (Tile tile : tiles) {
            Zone zone = zones[tile.array()];
            if (zone == null) continue;
            Mode mode = zone.mode;
            Block block = tile.block();
            if (tile.build != null && tile.isCenter() && tile.team() == team && block.minfo.mod == WHBlocks.Spike.minfo.mod) {
                if (block instanceof Turret || block == drill || block instanceof Pump || block == WHBlocks.ventDistiller) {
                    Stile part = new Stile(block, tile.x, tile.y, null, (byte) tile.build.rotation);
                    tile.getLinkedTilesAs(block, near -> layout[near.array()] = part);
                    if (block instanceof Turret && (mode == Mode.defense || mode == Mode.auto)) existing.add(tile);
                    if (block == drill) {
                        Item item = null;
                        int most = 0;
                        Seq<Tile> pads = tile.getLinkedTiles(new Seq<>());
                        for (Tile near : pads) {
                            if (!drill.canMine(near)) continue;
                            Item drop = near.drop();
                            int count = pads.count(pad -> pad.drop() == drop);
                            if (item == null || (item.lowPriority && !drop.lowPriority) || (item.lowPriority == drop.lowPriority
                                    && (count > most || (count == most && drop.id > item.id)))) {
                                item = drop;
                                most = count;
                            }
                        }
                        if (item != null) ammo.add(new Bus(tile, item, rate(tile, item)));
                    }
                    if (block instanceof Pump pump) registerPump(tile, pump);
                    if (block == WHBlocks.ventDistiller) registerVent(tile);
                }
            }
            if (!free(tile)) continue;
            if (tile.floor().attributes.get(Attribute.steam) > 0f
                    && fits(tile, WHBlocks.ventDistiller, mode) && WHBlocks.ventDistiller.sumAttribute(Attribute.steam, tile.x, tile.y) >= 9f) {
                add(tile, WHBlocks.ventDistiller, 0);
                registerVent(tile);
                vents++;
                continue;
            }
            if (mode != Mode.factory && tile.overlay().itemDrop != null) {
                if (!drill.canMine(tile)) {
                    skipped++;
                    continue;
                }
                for (int dx = 0; dx < drill.size; dx++) {
                    for (int dy = 0; dy < drill.size; dy++) {
                        Tile pad = tile.nearby(-dx, -dy);
                        if (pad == null || checked.get(pad.x, pad.y)) continue;
                        checked.set(pad.x, pad.y);
                        ore.add(pad);
                    }
                }
            }
            if (mode == Mode.factory) works.add(tile);
        }

        for (Seq<Tile> list : Seq.with(ore, works)) {
            for (int index = list.size - 1; index > 0; index--) list.swap(index, rand.random(index));
        }
        Seq<Tile> mines = new Seq<>();
        Seq<Tile> manganese = new Seq<>(), chromium = new Seq<>();
        IntMap<Item> kinds = new IntMap<>();
        int gridX = rand.random(4), gridY = rand.random(4);
        // 同样多的矿，优先排成行，给并行的带和管留空。
        ore.sort(tile -> (tile.x % 5 == gridX ? 0 : 1) + (tile.y % 5 == gridY ? 0 : 1));
        GridBits spacing = new GridBits(tiles.width, tiles.height);
        for (int coverage = 4; coverage >= 1; coverage--) {
            for (Tile tile : ore) {
                if (spacing.get(tile.x, tile.y) || !fits(tile, drill, Mode.mine)) continue;
                Item item = null;
                int count = 0;
                for (int dx = 0; dx < 2; dx++) {
                    for (int dy = 0; dy < 2; dy++) {
                        Tile near = tile.nearby(dx, dy);
                        if (near.overlay().itemDrop == null || !drill.canMine(near)) continue;
                        if (item == null) item = near.drop();
                        if (near.drop() == item) count++;
                        else count -= 4;
                    }
                }
                if (count != coverage) continue;
                for (int dx = -4; dx <= 4; dx++) {
                    for (int dy = -4; dy <= 4; dy++) {
                        Tile near = tile.nearby(dx, dy);
                        if (near != null) spacing.set(near.x, near.y);
                    }
                }
                add(tile, drill, 0);
                kinds.put(tile.array(), item);
                ammo.add(new Bus(tile, item, rate(tile, item)));
                if (item == WHItems.manganese) manganese.add(tile);
                if (item == WHItems.chromium) chromium.add(tile);
                mines.add(tile);
            }
        }
        // 先接锰铬冶炼线，剩余矿机按矿种汇入仓库。
        Seq<Bus> buses = new Seq<>();
        GridBits connected = new GridBits(tiles.width, tiles.height);
        KarvexDefense defense = new KarvexDefense(this, ammo, connected);
        defense.wire(existing);

        for (Tile mine : chromium) {
            if (!industry || !lines.hasBelt()) break;
            if (connected.get(mine.x, mine.y)) continue;
            Tile other = manganese.min(tile -> !connected.get(tile.x, tile.y), tile -> distance(tile, mine));
            if (other == null || distance(mine, other) > 64) continue;
            boolean horizontal = Math.abs(mine.x - other.x) >= Math.abs(mine.y - other.y);
            int centerX = (mine.x + other.x) / 2, centerY = (mine.y + other.y) / 2;
            Tile row = targets.min(tile -> distance(tile, mine) + distance(tile, other));
            int alignX = horizontal && row != null && Math.abs(row.x - centerX) < 10 ? row.x : centerX;
            int alignY = !horizontal && row != null && Math.abs(row.y - centerY) < 10 ? row.y : centerY;
            Tile site = works.min(tile -> distance(tile, mine) <= 80 && fits(tile, WHBlocks.manganeseSteelFurnace, Mode.factory),
                    tile -> Math.abs(tile.x - alignX) * (horizontal ? 5 : 1) + Math.abs(tile.y - alignY) * (horizontal ? 1 : 5));
            if (works.isEmpty()) {
                Tile center = tiles.getn(alignX, alignY);
                site = fits(center, WHBlocks.manganeseSteelFurnace, Mode.factory) ? center : siteNear(center, WHBlocks.manganeseSteelFurnace, Mode.factory);
            }
            if (site == null || distance(site, mine) > 80 || distance(site, other) > 80) continue;
            int mark = parts.size;
            add(site, WHBlocks.manganeseSteelFurnace, 0);
            Tile output = null;
            for (int side : new int[]{1, 3, 0, 2}) {
                Point2 dir = Geometry.d4[(side + (horizontal ? 0 : 1)) % 4];
                Tile pad = site.nearby(dir.x * 2, dir.y * 2);
                if (!fits(pad, WHBlocks.armoredContainer, Mode.factory)) continue;
                output = pad;
                break;
            }
            if (output == null) {
                rollback(mark);
                continue;
            }
            add(output, WHBlocks.armoredContainer, 0);
            Bus chrome = new Bus(site, WHItems.chromium, 2f), metal = new Bus(site, WHItems.manganese, 1f);
            if (!lines.connectPair(mine, chrome, other, metal)) {
                rollback(mark);
                continue;
            }
            buses.add(chrome, metal);
            targets.add(site);
            connected.set(mine.x, mine.y);
            connected.set(other.x, other.y);
            factories++;
            if (factories >= 8) break;
        }
        defense.place(defenses, existing);
        for (Tile mine : mines) {
            if (connected.get(mine.x, mine.y)) continue;
            if (!industry || zones[mine.array()].mode == Mode.defense) continue;
            if (!lines.hasBelt()) {
                skipped++;
                continue;
            }
            Item item = kinds.get(mine.array());
            float amount = rate(mine, item);
            Bus bus = buses.min(line -> line.item == item && line.left > 0f && distance(line.target, mine) <=
                            (layout[line.target.array()].block == WHBlocks.armoredContainer ? 24 : 64),
                    line -> distance(line.target, mine) + (layout[line.target.array()].block == WHBlocks.armoredContainer ? 32 : 0));
            if (bus != null && lines.connect(mine, bus, amount)) {
                connected.set(mine.x, mine.y);
                continue;
            }
            Tile store = siteNear(mine, WHBlocks.armoredContainer, Mode.mine);
            int mark = parts.size;
            if (store != null) {
                add(store, WHBlocks.armoredContainer, 0);
                Bus storage = new Bus(store, item, lines.capacity);
                if (lines.connect(mine, storage, amount)) {
                    buses.add(storage);
                    connected.set(mine.x, mine.y);
                    continue;
                }
                rollback(mark);
            }
            skipped++;
        }
        for (Tile mine : mines) {
            if (!connected.get(mine.x, mine.y)) mine.getLinkedTilesAs(drill, near -> layout[near.array()] = null);
        }
        parts.removeAll(part -> part.block == drill && !connected.get(part.x, part.y));
        mines.removeAll(tile -> !connected.get(tile.x, tile.y));
        drills = mines.size;
        targets.addAll(mines);
        GridBits boosted = new GridBits(tiles.width, tiles.height);
        for (Tile mine : mines) {
            if (!supply(mine)) continue;
            boosted.set(mine.x, mine.y);
            cooled++;
        }
        defense.checkRates(boosted, drill.liquidBoostIntensity);
        Seq<Tile> towers = new Seq<>();
        Block node = WHBlocks.powerNode;
        for (Tile target : targets) {
            if (towers.contains(tower -> distance(tower, target) <= 5)) continue;
            Tile tower = siteNear(target, node, zones[target.array()].mode);
            if (tower == null) continue;
            add(tower, node, 0);
            towers.add(tower);
        }
        for (Tile tile : tiles) {
            if (!boundary.get(tile.x, tile.y) || layout[tile.array()] != null || tile.block() != Blocks.air || tile.floor().isLiquid
                    || !tile.floor().hasSurface() || tile.overlay() == Blocks.spawn) continue;
            add(tile, WHBlocks.primarySteelWall, 0);
            walls++;
        }
    }


    boolean inside(Tile tile) {
        return tile != null && zones[tile.array()] != null && (active == null || zones[tile.array()] == active);
    }

    void reserve(Zone zone, boolean value) {
        for (int col = zone.left; col <= zone.right; col++)
            for (int row = zone.bottom; row <= zone.top; row++) reserved.set(col, row, value);
    }

    boolean free(Tile tile) {
        return inside(tile) && !reserved.get(tile.x, tile.y) && tile.block() == Blocks.air && tile.floor().hasSurface()
                && !tile.floor().isLiquid && tile.overlay() != Blocks.spawn && layout[tile.array()] == null && !boundary.get(tile.x, tile.y);
    }

    boolean fits(Tile tile, Block block, Mode mode) {
        if (tile == null) return false;
        int start = -(block.size - 1) / 2;
        for (int dx = start; dx < start + block.size; dx++) {
            for (int dy = start; dy < start + block.size; dy++) {
                Tile near = tile.nearby(dx, dy);
                if (!free(near)) return false;
                Mode selected = zones[near.array()].mode;
                if (mode == Mode.factory && zones[tile.array()].mode == Mode.factory && selected != Mode.factory)
                    return false;
                if (selected != mode && selected != Mode.auto && !(block == drill && selected == Mode.defense))
                    return false;
                if (unload.get(near.x, near.y) && (block == WHBlocks.armoredContainer || block == WHBlocks.manganeseSteelFurnace || block instanceof ItemTurret))
                    return false;
                if (block != drill && near.overlay().itemDrop != null) return false;
                if (block != WHBlocks.ventDistiller && near.floor().attributes.get(Attribute.steam) > 0f) return false;
            }
        }
        return true;
    }

    int distance(Tile first, Tile second) {
        return Math.abs(first.x - second.x) + Math.abs(first.y - second.y);
    }

    private Tile siteNear(Tile origin, Block block, Mode mode) {
        int start = rand.random(3);
        for (int radius = block == WHBlocks.armoredContainer ? 4 : 3; radius <= 9; radius++) {
            for (int turn = 0; turn < 4; turn++) {
                Point2 dir = Geometry.d4[(start + turn) % 4];
                for (int step = 0; step <= radius * 2; step++) {
                    int offset = step % 2 == 0 ? step / 2 : -(step + 1) / 2;
                    Tile tile = origin.nearby(dir.x * radius - dir.y * offset, dir.y * radius + dir.x * offset);
                    if (fits(tile, block, mode)) return tile;
                }
            }
        }
        return null;
    }

    float rate(Tile mine, Item item) {
        int count = 0;
        for (int dx = 0; dx < drill.size; dx++) {
            for (int dy = 0; dy < drill.size; dy++) {
                if (mine.nearby(dx, dy).drop() == item) count++;
            }
        }
        return count * 60f / drill.getDrillTime(item);
    }

    void registerVent(Tile tile) {
        ThermalGenerator vent = (ThermalGenerator) WHBlocks.ventDistiller;
        float sum = vent.sumAttribute(Attribute.steam, tile.x, tile.y);
        if (sum < vent.minEfficiency) return;
        Bus source = new Bus(tile, null, vent.outputLiquid.amount * sum * 60f);
        source.liquid = vent.outputLiquid.liquid;
        water.add(source);
    }

    private Bus registerPump(Tile tile, Pump pump) {
        Bus source = new Bus(tile, null, 0f);
        for (Tile pad : tile.getLinkedTilesAs(pump, new Seq<>())) {
            Liquid liquid = pad.floor().liquidDrop;
            if (liquid == null) continue;
            if (source.liquid != null && source.liquid != liquid) return null;
            source.liquid = liquid;
            source.left += pump.pumpAmount * pad.floor().liquidMultiplier * 60f;
        }
        if (source.liquid != null) water.add(source);
        return source;
    }

    private float need(Block block, Liquid liquid) {
        if (liquid == null) return 0f;
        if (block == WHBlocks.MechanicalQuarry) return liquid == WHLiquids.swageWater ? 10f : 0f;
        if (block == drill) return liquid == WHLiquids.swageWater ? 5f : 0f;
        if (block == WHBlocks.sandExcavator)
            return liquid == WHLiquids.swageWater ? 30f : liquid == Liquids.water ? 15f : 0f;
        if (block == WHBlocks.lavaDrill) return liquid == Liquids.slag ? 10f : 0f;
        if (block instanceof LiquidTurret gun) {
            var bullet = gun.ammoTypes.get(liquid);
            if (bullet == null) return 0f;
            return 60f * (gun.consumeAmmoOnce ? 1 : gun.shoot.shots) / (gun.reload * bullet.ammoMultiplier);
        }
        if (block instanceof Turret gun && gun.coolant != null && gun.coolant.consumes(liquid))
            return gun.coolant.amount * 60f;
        return 0f;
    }

    boolean supply(Tile target) {
        if (lines.pipe == null) return false;
        Block block = layout[target.array()].block;
        Bus source = water.min(line -> layout[line.target.array()].block != WHBlocks.purificationTower
                && distance(line.target, target) <= 48 && need(block, line.liquid) > 0f
                && line.left + 0.001f >= need(block, line.liquid), line -> distance(line.target, target));
        if (source != null && lines.connect(target, source, need(block, source.liquid))) return true;
        for (Pump pump : lines.pumps) {
            Tile shore = pumpSite(target, pump, block);
            if (shore == null) continue;
            int mark = parts.size;
            add(shore, pump, 0);
            Bus supply = registerPump(shore, pump);
            if (lines.connect(target, supply, need(block, supply.liquid))) {
                if (pump.hasPower) targets.add(shore);
                return true;
            }
            water.pop();
            rollback(mark);
        }
        return false;
    }

    private Tile pumpSite(Tile mine, Pump pump, Block consumer) {
        int start = -(pump.size - 1) / 2;
        for (int radius = 1; radius <= 24; radius++) {
            for (Point2 dir : Geometry.d4) {
                edge:
                for (int offset = -radius; offset < radius; offset++) {
                    Tile site = mine.nearby(dir.x * radius - dir.y * offset, dir.y * radius + dir.x * offset);
                    if (site == null || need(consumer, site.floor().liquidDrop) <= 0f) continue;
                    Liquid liquid = site.floor().liquidDrop;
                    float amount = 0f;
                    for (int dx = start; dx < start + pump.size; dx++) {
                        for (int dy = start; dy < start + pump.size; dy++) {
                            Tile tile = site.nearby(dx, dy);
                            if (!inside(tile) || boundary.get(tile.x, tile.y) || layout[tile.array()] != null
                                    || tile.block() != Blocks.air || tile.overlay() != Blocks.air || tile.floor().liquidDrop != liquid)
                                continue edge;
                            amount += pump.pumpAmount * tile.floor().liquidMultiplier * 60f;
                        }
                    }
                    if (amount + 0.001f >= need(consumer, liquid)) return site;
                }
            }
        }
        return null;
    }

    void add(Tile tile, Block block, int rotation) {
        Stile part = new Stile(block, tile.x, tile.y, null, (byte) rotation);
        parts.add(part);
        tile.getLinkedTilesAs(block, near -> layout[near.array()] = part);
    }

    void replace(Stile part, Block block) {
        marks.add(parts.size);
        changed.add(part);
        previous.add(part.block);
        part.block = block;
    }

    void rollback(int mark) {
        while (marks.size > 0 && marks.peek() > mark) {
            marks.pop();
            Stile part = changed.pop();
            if (part.block == WHBlocks.purificationTower) vents++;
            part.block = previous.pop();
        }
        while (parts.size > mark) {
            Stile part = parts.pop();
            tiles.getn(part.x, part.y).getLinkedTilesAs(part.block, near -> layout[near.array()] = null);
        }
    }

    public void apply(Team team) {
        Seq<Tile> nodes = new Seq<>();
        for (Stile part : parts) {
            Tile tile = tiles.getn(part.x, part.y);
            tile.setBlock(part.block, team, part.rotation);
            // 没有喷口和地热时，靠启动电池带起第一批铀矿。
            if (part.block == WHBlocks.midBattery && tile.build != null) tile.build.power.status = 1f;
            if (part.config != null && tile.build != null) tile.build.configureAny(part.config);
            if (part.block instanceof PowerNode) nodes.add(tile);
        }
        // 地编里电网还没重建，按已选连线合并分组，避免存出一张满连网。
        int[] group = new int[nodes.size];
        Seq<Point2> links = new Seq<>();
        for (int index = 0; index < nodes.size; index++) {
            group[index] = index;
            Tile node = nodes.get(index);
            PowerNode block = (PowerNode) node.block();
            for (int next = index + 1; next < nodes.size; next++) {
                Tile other = nodes.get(next);
                if (block.linkValid(node.build, other.build) && !PowerNode.insulated(node, other))
                    links.add(new Point2(index, next));
            }
        }
        links.sort(link -> {
            Tile from = nodes.get(link.x), to = nodes.get(link.y);
            return distance(from, to) + (from.x == to.x || from.y == to.y ? 0 : 10);
        });
        for (Point2 link : links) {
            int first = group[link.x], second = group[link.y];
            if (first == second) continue;
            Tile from = nodes.get(link.x), to = nodes.get(link.y);
            if (!from.build.power.links.contains(to.pos())) {
                if (from.build.power.links.size >= ((PowerNode) from.block()).maxNodes
                        || to.build.power.links.size >= ((PowerNode) to.block()).maxNodes) continue;
                from.build.configureAny(to.pos());
            }
            for (int index = 0; index < nodes.size; index++) if (group[index] == second) group[index] = first;
        }
        for (Stile part : parts) {
            Tile tile = tiles.getn(part.x, part.y);
            if (tile.build == null || tile.build.power == null || part.block instanceof PowerNode || tile.build.power.links.size > 0)
                continue;
            Tile node = nodes.min(other -> ((PowerNode) other.block()).linkValid(other.build, tile.build)
                            && other.build.power.links.size < ((PowerNode) other.block()).maxNodes && !PowerNode.insulated(other, tile),
                    other -> distance(tile, other) + (other.x == tile.x || other.y == tile.y ? 0 : 3));
            if (node != null) node.build.configureAny(tile.pos());
        }
    }
}

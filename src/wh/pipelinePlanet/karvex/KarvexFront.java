package wh.pipelinePlanet.karvex;

import arc.math.geom.Geometry;
import arc.struct.IntIntMap;
import arc.struct.Seq;
import mindustry.content.Blocks;
import mindustry.content.Items;
import mindustry.type.Item;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.blocks.defense.turrets.BaseTurret;
import mindustry.world.blocks.defense.turrets.ItemTurret;
import mindustry.world.blocks.power.ThermalGenerator;
import mindustry.world.blocks.production.Drill;
import mindustry.world.blocks.production.GenericCrafter;
import wh.content.WHBlocks;
import wh.content.WHItems;
import wh.content.WHLiquids;
import wh.pipelinePlanet.karvex.KarvexBasePlan.Post;
import wh.pipelinePlanet.karvex.KarvexLines.Bus;

import static mindustry.Vars.tilesize;

class KarvexFront {
    private final KarvexFort fort;
    private final KarvexBasePlan plan;
    private final Tile center, enemy;
    private final Seq<Tile> rows = new Seq<>(), airCover = new Seq<>(), frontGuns = new Seq<>();
    private final Seq<Tile> shields = new Seq<>();
    private float powerLeft;
    private boolean cold;
    private Post type;
    private final Seq<Block> guns = Seq.with(WHBlocks.HeavyHammer, WHBlocks.Torch, WHBlocks.Prevent,
            WHBlocks.AutoGun, WHBlocks.Crush, WHBlocks.Spike);
    private Tile origin;
    private int face;

    KarvexFront(KarvexFort fort, Tile center) {
        this.fort = fort;
        this.plan = fort.plan;
        this.center = center;
        Tile front = plan.fronts.min(tile -> plan.distance(center, tile));
        enemy = front == null ? plan.tiles.getn(plan.tiles.width / 2, plan.tiles.height / 2) : front;
    }

    void build(boolean cold, Post type, float spare) {
        this.type = type;
        boolean post = type != null;
        this.cold = cold;
        float potential = spare;
        if (!fort.options.industrial) {
            ThermalGenerator thermal = (ThermalGenerator) WHBlocks.T2thermalGenerator;
            potential = 0f;
            for (Tile tile : fort.land) {
                if (plan.free(tile))
                    potential += tile.floor().attributes.get(thermal.attribute) * thermal.powerProduction * 60f * 0.24f;
            }
        }
        powerLeft = Math.min(post ? 2400f : 18000f, potential);
        if (fort.options.industrial && !post) powerLeft = Math.max(0f, powerLeft - 6500f);
        int aimX = enemy.x - center.x, aimY = enemy.y - center.y;
        int main = Math.abs(aimX) > Math.abs(aimY) ? aimX < 0 ? 2 : 0 : aimY < 0 ? 3 : 1;
        if (type == Post.foundry) foundry();
        if (!cold && fort.options.allowed.contains(WHBlocks.steelPump)) waterGuns(main);
        if (!post && fort.options.industrial) {
            frontage(main, true);
            frontage((main + 1) % 4, false);
            frontage((main + 3) % 4, false);
        }
        IntIntMap scores = new IntIntMap();
        Seq<Tile> sites = new Seq<>();
        Drill drill = (Drill) WHBlocks.lavaDrill;
        for (Tile tile : fort.land) {
            Item item = tile.drop();
            if (item != WHItems.chromium && item != WHItems.manganese && item != Items.graphite && item != Items.tungsten
                    && (item != WHItems.uranium || cold)) continue;
            if (!plan.free(tile) || !drill.canMine(tile)) continue;
            if (fort.options.industrial && !post && Math.max(Math.abs(tile.x - center.x), Math.abs(tile.y - center.y)) > 46)
                continue;
            int count = fort.coverage(tile, item, drill.size);
            if (count < 9) continue;
            int near = plan.distance(center, tile);
            if (post && near > (type == Post.gate ? 7 : type == Post.foundry ? 21 : 16)) continue;
            int exposure = plan.distance(center, enemy) - plan.distance(tile, enemy);
            int across = main % 2 == 0 ? tile.x - center.x : tile.y - center.y;
            int aligned = Math.abs(across) % 12;
            if (!post && fort.options.industrial && exposure < -18 && Math.abs(across) > 32 && item != WHItems.uranium)
                continue;
            int priority = item == WHItems.uranium || item == Items.tungsten ? 26 : 0;
            if (fort.drillPads.get(tile.x, tile.y)) priority += 28;
            if (post) {
                priority -= near * 4;
                if (type == Post.battery && (item == Items.tungsten || item == WHItems.uranium)) priority += 42;
                if (type == Post.flank && item == Items.tungsten) priority += 36;
            }
            if (plan.style != null) {
                priority += plan.style.at(tile.x, tile.y, KarvexLayout.fire) * 5 - plan.style.at(tile.x, tile.y, KarvexLayout.factory) * 3;
            }
            scores.put(tile.array(), count * 5 + Math.min(32, exposure) - near / 2 + priority - Math.min(aligned, 12 - aligned) * 9);
            sites.add(tile);
        }
        sites.sort(tile -> -scores.get(tile.array(), 0));
        int limit = !post ? Integer.MAX_VALUE : type == Post.battery ? 3 : type == Post.flank || type == Post.foundry ? 2 : 1;
        for (Tile site : sites) {
            if (rows.size >= limit) break;
            if (!plan.free(site) || fort.coverage(site, site.drop(), drill.size) < 9) continue;
            int depth = plan.distance(center, enemy) - plan.distance(site, enemy);
            // 长射程铀炮从第二线越过近防射击，前方矿点交给固守、机炮和液体炮。
            boolean artillery = site.drop() == WHItems.uranium && depth > 18;
            int gap = depth > 12 ? 10 : depth > -16 ? 13 : 18;
            int spacing = plan.style == null ? gap : gap + 2 - plan.style.at(site.x, site.y, KarvexLayout.fire) / 2;
            if (rows.contains(other -> plan.distance(other, site) < (post ? 9 : spacing))) continue;
            int side = main % 2 == 0 ? site.y < center.y ? 3 : 1 : site.x < center.x ? 2 : 0;
            int flank = Math.abs(main % 2 == 0 ? site.y - center.y : site.x - center.x);
            int first = flank > 28 && depth < 12 ? side : main;
            if (!post && fort.options.industrial && depth < 0 && flank < 24 && site.drop() != WHItems.uranium) continue;
            if (type == Post.flank || type == Post.battery && rows.size >= 2) first = rows.isEmpty() ? main : side;
            int mark = plan.parts.size;
            if (!fort.place(site, drill, 0)) continue;
            boolean built = false;
            int back = (main + 2) % 4;
            int[] directions = !post && fort.options.industrial ? new int[]{first, first == main ? side : main}
                    : artillery ? new int[]{back, side, (side + 2) % 4, main}
                    : new int[]{first, first == main ? side : main, (side + 2) % 4, back};
            for (int dir : directions) {
                face = dir;
                int shift = dir < 2 ? 3 : 2;
                origin = site.nearby(Geometry.d4x(dir) * shift, Geometry.d4y(dir) * shift);
                if (origin == null || !plan.free(origin)) continue;
                if (line(site.drop(), depth, false)) {
                    rows.add(site);
                    for (int index = mark + 1; index < plan.parts.size; index++) {
                        var part = plan.parts.get(index);
                        if (part.block == WHBlocks.Torch) airCover.add(site);
                    }
                    support(site, depth, post);
                    plan.joins++;
                    built = true;
                    break;
                }
                plan.rollback(mark + 1);
            }
            if (!built) plan.rollback(mark);
        }
    }

    // 先定一面能连排的火力线，按炮口前沿对齐。矿不在炮后面时，另接供弹带。
    private void frontage(int dir, boolean main) {
        face = dir;
        int dx = Geometry.d4x(dir), dy = Geometry.d4y(dir);
        int width = main ? 39 : 30, best = 0, range = 0;
        for (int depth = 31; depth <= 43; depth++) {
            Tile edge = center.nearby(dx * depth, dy * depth);
            if (edge == null) continue;
            origin = edge;
            int score = 0, clear = 0;
            for (int col = -width; col <= width; col++) {
                boolean open = true;
                for (int row = -5; row <= 2; row++) {
                    Tile tile = at(col, row, 1);
                    if (!plan.free(tile) || plan.divider.get(tile.x, tile.y) || plan.street.get(tile.x, tile.y)) {
                        open = false;
                        break;
                    }
                }
                clear = open ? clear + 1 : 0;
                if (clear >= 6) {
                    Tile tile = at(col, 0, 1);
                    score += 5 + (plan.style == null ? 0 : plan.style.at(tile.x, tile.y, KarvexLayout.fire));
                }
            }
            if (score <= best) continue;
            range = depth;
            best = score;
        }
        if (range == 0) return;
        int pitch = main ? 20 : 16;
        for (int offset = -width + pitch / 2; offset <= width; offset += pitch) {
            int alongX = Math.abs(dy) * offset, alongY = Math.abs(dx) * offset;
            Tile edge = center.nearby(dx * range + alongX, dy * range + alongY);
            if (edge == null || rows.contains(other -> plan.distance(edge, other) < 12)) continue;
            Seq<Item> ammo = new Seq<>();
            IntIntMap cost = new IntIntMap();
            for (Item item : new Item[]{WHItems.chromium, WHItems.manganese, Items.graphite, Items.tungsten, WHItems.uranium}) {
                Seq<Tile> ore = fort.mines.get(item);
                if (ore == null) continue;
                int nearest = 38;
                for (Tile site : ore) {
                    int distance = plan.distance(site, edge);
                    if (distance >= nearest || !plan.free(site) || fort.coverage(site, item, 4) < 10) continue;
                    nearest = distance;
                }
                if (nearest == 38) continue;
                ammo.add(item);
                cost.put(item.id, nearest - (main && (item == Items.tungsten || item == WHItems.chromium) ? 8 : 0));
            }
            ammo.sort(item -> cost.get(item.id, 0));
            int mark = plan.parts.size;
            search:
            for (Item item : ammo) {
                int rank = item == WHItems.chromium || item == WHItems.uranium || item == Items.tungsten ? 4 : 2;
                for (int shift : new int[]{0, -4, 4}) {
                    origin = edge.nearby(Math.abs(dy) * shift - dx * (rank + 1), Math.abs(dx) * shift - dy * (rank + 1));
                    if (!plan.free(origin) || plan.street.get(origin.x, origin.y)) continue;
                    if (line(item, main ? range : 10, true)) {
                        rows.add(origin);
                        plan.joins++;
                        break search;
                    }
                    plan.rollback(mark);
                }
            }
        }
    }

    // 两台钻共用四格宽的进料面。两炉各吃一对料带，成品直接送到两侧炮位。
    private void foundry() {
        Drill drill = (Drill) WHBlocks.lavaDrill;
        Seq<Tile> sites = fort.land.select(tile -> tile.drop() == WHItems.chromium && fort.coverage(tile, WHItems.chromium, 4) >= 10);
        sites.sort(tile -> plan.distance(tile, center) - fort.coverage(tile, WHItems.chromium, 4) * 3);
        int groups = 0;
        for (Tile chrome : sites) {
            if (fort.coverage(chrome, WHItems.chromium, 4) < 10) continue;
            for (int dir = 0; dir < 4; dir++) {
                int dx = Geometry.d4x(dir), dy = Geometry.d4y(dir);
                for (int gap = 9; gap <= 19; gap++) {
                    Tile manganese = chrome.nearby(dx * gap, dy * gap);
                    if (manganese == null || manganese.drop() != WHItems.manganese || fort.coverage(manganese, WHItems.manganese, 4) < 8)
                        continue;
                    int mark = plan.parts.size;
                    Tile low = dir < 2 ? chrome : manganese;
                    if (pair(low, dir % 2, gap, drill)) {
                        plan.joins += 2;
                        groups++;
                        break;
                    }
                    plan.rollback(mark);
                }
                if (groups >= 2) return;
                if (!plan.free(chrome)) break;
            }
        }
    }

    private boolean pair(Tile low, int dir, int gap, Drill drill) {
        face = dir;
        origin = low;
        if (!fort.place(low, drill, 0) || !fort.place(at(-1, gap - 1, 4), drill, 0)) return false;
        int middle = gap / 2;
        for (int side : new int[]{-1, 1}) {
            int col = side < 0 ? -1 : 1;
            if (!fort.place(at(col, middle, 2), WHBlocks.manganeseSteelFurnace, 0)) return false;
            if (!fort.place(at(side < 0 ? -4 : 3, middle, 3), side < 0 ? WHBlocks.Blade : WHBlocks.SSWord, 0))
                return false;
            int lane = side < 0 ? 0 : 1;
            for (int row = 3; row < gap - 1; row++) {
                if (row == middle || row == middle + 1) continue;
                if (!fort.place(at(lane, row, 1), fort.belt, row < middle ? dir : dir + 2)) return false;
            }
        }
        return true;
    }

    // 泵直接贴着炮的进液面，靠外侧用射程更长的漩涡，窄口留给洪流。
    private void waterGuns(int main) {
        Seq<Tile> placed = new Seq<>();
        for (Tile pump : fort.pools) {
            if (pump.floor().liquidDrop != WHLiquids.swageWater || plan.distance(pump, center) > 55) continue;
            if (placed.contains(other -> plan.distance(pump, other) < 6)) continue;
            boolean valid = true;
            for (int dx = 0; dx < 2; dx++)
                for (int dy = 0; dy < 2; dy++) {
                    Tile pad = pump.nearby(dx, dy);
                    if (!plan.inside(pad) || pad.block() != Blocks.air || plan.layout[pad.array()] != null
                            || pad.floor().liquidDrop != WHLiquids.swageWater || plan.boundary.get(pad.x, pad.y))
                        valid = false;
                }
            if (!valid) continue;
            for (int dir : new int[]{main, (main + 1) % 4, (main + 3) % 4}) {
                Block gun = placed.isEmpty() && dir == main ? WHBlocks.Vortex : WHBlocks.Torrent;
                int offset = dir < 2 ? 2 + (gun.size - 1) / 2 : 1 + gun.size / 2;
                Tile target = pump.nearby(Geometry.d4x(dir) * offset, Geometry.d4y(dir) * offset);
                if (!fort.place(target, gun, 0)) continue;
                plan.add(pump, WHBlocks.steelPump, 0);
                plan.supplied++;
                placed.add(pump);
                break;
            }
            if (placed.size >= 2) return;
        }
    }

    // col 沿供弹带递增，row 从带子往迎敌面数。偶数建筑也从同一条边对齐。
    private Tile at(int col, int row, int size) {
        int along = col + (size - 1) / 2;
        int out = row + (face < 2 ? (size - 1) / 2 : size / 2);
        return origin.nearby(face % 2 == 0 ? Geometry.d4x(face) * out : along,
                face % 2 == 0 ? along : Geometry.d4y(face) * out);
    }

    // 近防贴外墙，远射和拦截压在钻头两侧，留出正面整条供弹带。
    private void support(Tile site, int depth, boolean post) {
        boolean exposed = depth > 10 || post;
        int side = face % 2 == 0 ? Integer.compare(site.y, center.y) : Integer.compare(site.x, center.x);
        if (side == 0) side = 1;
        for (int wing : new int[]{side, -side}) {
            Block gun;
            if (wing != side) {
                if (!exposed && rows.size % 3 != 0) continue;
                gun = frontGuns.contains(other -> other.within(site, 18 * tilesize)) ? WHBlocks.Ray : WHBlocks.Lcarus;
            } else if ((site.drop() == WHItems.uranium || site.drop() == Items.tungsten)
                    && !shields.contains(other -> other.within(site, ((BaseTurret) WHBlocks.Deflection).range * 0.8f))) {
                gun = WHBlocks.Deflection;
            } else if (exposed && !frontGuns.contains(other -> other.within(site, ((BaseTurret) WHBlocks.Viper).range * 0.58f))) {
                gun = WHBlocks.Viper;
            } else if (!exposed && plan.distance(site, center) < 42) {
                gun = WHBlocks.Lcarus;
            } else {
                gun = WHBlocks.Laser;
            }
            if (cold || powerLeft < gun.consPower.usage * 60f) continue;
            int col = wing < 0 ? -1 - gun.size : 3;
            Tile pad = at(col, -gun.size, gun.size);
            if (!fort.place(pad, gun, 0)) continue;
            powerLeft -= gun.consPower.usage * 60f;
            if (gun == WHBlocks.Deflection) shields.add(pad);
            else if (gun != WHBlocks.Ray) frontGuns.add(pad);
        }
    }

    private boolean line(Item item, int depth, boolean remote) {
        int span = depth > 12 ? 10 : depth > -16 ? 7 : 5;
        if (type != null) {
            int width = 0;
            for (int col = -8; col <= 8; col++) {
                Tile tile = at(col, -2, 1);
                if (tile != null && tile.drop() == item) width++;
            }
            span = Math.min(10, 4 + width / 3);
            if (type == Post.battery || type == Post.flank && rows.isEmpty()) span += 2;
            if (type == Post.foundry || type == Post.flame) span -= 2;
        }
        if (plan.style != null) span += plan.style.at(origin.x, origin.y, KarvexLayout.fire) / 2 - 1;
        span = Math.max(4, Math.min(span, 12));
        int left = 0, right = 0;
        while (left > -span && plan.free(at(left - 1, 0, 1))) left--;
        while (right < span && plan.free(at(right + 1, 0, 1))) right++;
        if (right - left < 4) return false;
        int first = right + 1, last = left - 1, count = 0, heavy = 0;
        int rank = item == WHItems.chromium || item == WHItems.uranium || item == Items.tungsten ? 4 : 2;
        IntIntMap branches = new IntIntMap();
        int start = 0, stop = 0;
        int mark = plan.parts.size;
        for (int col = left; col <= right; ) {
            Block pick = null;
            int best = -1, branch = 0;
            for (Block gun : guns) {
                if (!((ItemTurret) gun).ammoTypes.containsKey(item) || col + gun.size > right + 1) continue;
                if (gun.size == 4 && heavy >= (depth > 12 ? 2 : 1) && item != Items.tungsten && item != WHItems.uranium)
                    continue;
                int tap = Math.max(col + (gun.size - 1) / 2, last + 2);
                if (tap >= col + gun.size || !fort.fits(at(col, 2 + rank - gun.size, gun.size), gun)) continue;
                int row = 1 + rank - gun.size;
                while (row > 0 && plan.free(at(tap, row, 1))) row--;
                if (row > 0) continue;
                ItemTurret turret = (ItemTurret) gun;
                var ammo = turret.ammoTypes.get(item);
                boolean air = turret.targetAir && ammo.collidesAir;
                boolean ground = turret.targetGround && ammo.collidesGround;
                if (!air && !ground) continue;
                int score = (int) ((turret.range + ammo.rangeChange) / tilesize);
                if (gun == WHBlocks.Torch)
                    score += count == 0 && !airCover.contains(other -> other.within(origin, turret.range * 0.75f)) ? 52 : -18;
                if (gun == WHBlocks.Torch && plan.style != null)
                    score += plan.style.at(origin.x, origin.y, KarvexLayout.air) * 3;
                if (gun == WHBlocks.HeavyHammer) score += type == Post.battery ? 32 : depth < 24 ? 14 : 4;
                if (gun == WHBlocks.Torch && (type == Post.flank || type == Post.pump)) score += 24;
                if (gun == WHBlocks.Prevent) score += depth > 12 ? 10 : 0;
                if (gun == WHBlocks.Spike) score += Math.abs(col) >= span - 2 ? 5 : -16;
                if (count > 0 && gun == plan.parts.peek().block) score -= gun.size == 4 ? 24 : 4;
                if (score > best) {
                    best = score;
                    pick = gun;
                    branch = tap;
                }
            }
            if (pick == null) {
                if (count > 0) break;
                col++;
                continue;
            }
            if (count == 0) start = col;
            stop = col + pick.size;
            last = branch;
            branches.put(last, 1 + rank - pick.size);
            first = Math.min(first, last);
            plan.add(at(col, 2 + rank - pick.size, pick.size), pick, 0);
            if (pick.size == 4) heavy++;
            count++;
            col += pick.size;
            if (count == (depth > 12 ? 8 : depth > -16 ? 6 : 4)) break;
        }
        if (count < 2 && heavy == 0) return false;
        int step = face % 2 == 0 ? 1 : 0;
        int end = plan.parts.size;
        // 中间的分流口保留，长炮排才用打包干线。装包格不能被卸载器抽取。
        boolean pack = fort.options.packLong && fort.stack != null && count >= 4;
        int leftLoad = branches.get(-1, 0) == 0 ? -1 : -2;
        int rightLoad = branches.get(1, 0) == 0 ? 1 : 2;
        for (int col = Math.min(first, 0); col <= Math.max(last, 0); col++) {
            int branch = branches.get(col, 0);
            boolean tap = branch > 0;
            int dir = col < 0 ? step + 2 : step;
            boolean packed = pack && (col <= leftLoad && leftLoad - first >= 5 || col >= rightLoad && last - rightLoad >= 5);
            if (packed) {
                if (!fort.place(at(col, 0, 1), fort.stack, dir)) return false;
                if (tap) {
                    if (!fort.place(at(col, 1, 1), WHBlocks.steelUnloader, face)) return false;
                    plan.parts.peek().config = item;
                    for (int row = 2; row <= branch; row++)
                        if (!fort.place(at(col, row, 1), fort.belt, face)) return false;
                }
                continue;
            }
            boolean split = col == 0 && first < 0 && last > 0 || tap && (col > first && col < last || col == 0 && first != last);
            for (int row = 1; row <= branch; row++) if (!fort.place(at(col, row, 1), fort.belt, face)) return false;
            if (tap && !split && (col == first && col <= 0 || col == last && col >= 0)) dir = face;
            if (col == 0 && !tap && last < 0) dir = step + 2;
            if (tap && (col == first && col > 0 && last > col || col == last && col < 0 && first < col)) split = true;
            if (!fort.place(at(col, 0, 1), split ? WHBlocks.armorRouter : fort.belt, dir)) return false;
        }
        // 供弹支路不能贴着别的钻头，侧面卸进来的异矿会堵死整排炮。
        var mine = remote ? null : plan.parts.get(mark - 1);
        for (int index = end; index < plan.parts.size; index++) {
            var part = plan.parts.get(index);
            Tile tile = plan.tiles.getn(part.x, part.y);
            for (int dir = 0; dir < 4; dir++) {
                Tile near = tile.nearby(dir);
                if (near == null) continue;
                var other = plan.layout[near.array()];
                if (other != null && other != mine && (other.block instanceof Drill || other.block instanceof GenericCrafter))
                    return false;
            }
        }
        if (remote) {
            Bus supply = new Bus(origin, item, plan.lines.capacity);
            if (!fort.connectMine(item, origin, 38, supply)) return false;
            float rate = plan.lines.capacity - supply.left;
            if (rate < count * 0.18f || pack && rate < fort.stack.itemCapacity / 24f) return false;
        }
        // 整排共用一面直墙，不能按每门炮的中心分别补墙。
        for (int col = start; col < stop; col += 2) {
            Tile wall = at(col, rank + 2, 2);
            if (wall != null) fort.wall(wall, 0, 0);
        }
        if (fort.options.industrial) {
            for (int col : new int[]{start - 2, stop}) {
                for (int row = rank + 2; row >= 0; row -= 2) {
                    Tile wall = at(col, row, 2);
                    if (wall != null) fort.wall(wall, 0, 0);
                }
            }
        }
        return true;
    }
}

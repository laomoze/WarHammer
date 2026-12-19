package wh.pipelinePlanet.karvex;

import arc.math.Mathf;
import arc.math.geom.Geometry;
import arc.struct.GridBits;
import arc.struct.Seq;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.blocks.defense.turrets.ItemTurret;
import mindustry.world.blocks.defense.turrets.LiquidTurret;
import mindustry.world.blocks.defense.turrets.Turret;
import wh.content.WHBlocks;
import wh.content.WHItems;
import wh.pipelinePlanet.karvex.KarvexBasePlan.Mode;
import wh.pipelinePlanet.karvex.KarvexBasePlan.Zone;
import wh.pipelinePlanet.karvex.KarvexLines.Bus;

class KarvexDefense {
    private final KarvexBasePlan plan;
    private final Seq<Bus> ammo;
    private final GridBits connected;
    private final Seq<Tile> cooling = new Seq<>();
    private final Seq<Bus> feeds = new Seq<>();

    KarvexDefense(KarvexBasePlan plan, Seq<Bus> ammo, GridBits connected) {
        this.plan = plan;
        this.ammo = ammo;
        this.connected = connected;
    }

    void wire(Seq<Tile> existing) {
        for (Tile tile : existing) {
            if (tile.block() instanceof ItemTurret || tile.block() instanceof LiquidTurret) {
                if (feed(tile)) plan.wired++;
                else plan.missing++;
            } else if (tile.block() instanceof Turret gun && gun.coolant != null) {
                cooling.add(tile);
            }
        }
    }


    void place(Seq<Zone> areas, Seq<Tile> existing) {
        for (Zone area : areas) {
            if (area.count == 0) continue;
            boolean horizontal = area.right - area.left >= area.top - area.bottom;
            int length = horizontal ? area.right - area.left + 1 : area.top - area.bottom + 1;
            int total = area.count > 0 ? area.count : Mathf.clamp((length + 7) / 9, 1, 12);
            int count = total - existing.count(tile -> plan.zones[tile.array()] == area);
            if (count <= 0) continue;
            int centerX = (area.left + area.right) / 2, centerY = (area.bottom + area.top) / 2;
            Tile center = plan.tiles.getn(centerX, centerY);
            Bus nearest = ammo.min(line -> plan.distance(line.target, center));
            int baseX = nearest == null ? plan.tiles.width / 2 : nearest.target.x;
            int baseY = nearest == null ? plan.tiles.height / 2 : nearest.target.y;

            int face = horizontal ? (centerY >= baseY ? 1 : 3) : (centerX >= baseX ? 0 : 2);
            int size = area.turret == null ? 2 : area.turret.size;
            int columns = Math.min(count, Math.max(1, length / (size + 1)));
            int stride = Math.min(size + 2, length / columns);
            for (int index = 0; index < count; index++) {
                int row = index / columns;
                int width = Math.min(columns, count - row * columns);
                int offset = (2 * (index % columns) - width + 1) * stride / 2;
                Tile anchor = plan.tiles.get(horizontal ? centerX + offset : centerX, horizontal ? centerY : centerY + offset);
                Bus local = ammo.min(line -> plan.distance(line.target, anchor));
                Block block = area.turret == null ? choose(local, index) : area.turret;
                boolean placed = false;
                for (int shift = 0; shift < 7 && !placed; shift++) {
                    int along = offset + (shift % 2 == 0 ? shift / 2 : -(shift + 1) / 2);
                    int inset = 1 + row * (size + 3);
                    int low = (block.size - 1) / 2, high = block.size / 2;
                    int x = horizontal ? centerX + along : face == 0 ? area.right - high - inset : area.left + low + inset;
                    int y = !horizontal ? centerY + along : face == 1 ? area.top - high - inset : area.bottom + low + inset;
                    Tile site = plan.tiles.get(x, y);
                    placed = placeGun(site, area, block, face);
                    if (!placed && area.turret == null && block != WHBlocks.Spike)
                        placed = placeGun(site, area, WHBlocks.Spike, face);
                }
                if (!placed) plan.missing++;
            }
        }
        if (areas.isEmpty()) {
            GridBits covered = new GridBits(plan.tiles.width, plan.tiles.height);
            for (Bus source : ammo) {
                Tile mine = source.target;
                Zone area = plan.zones[mine.array()];
                if (area.mode != Mode.auto || connected.get(mine.x, mine.y) || covered.get(mine.x, mine.y)) continue;
                int face = Math.abs(mine.x - plan.tiles.width / 2) > Math.abs(mine.y - plan.tiles.height / 2)
                        ? (mine.x > plan.tiles.width / 2 ? 0 : 2) : (mine.y > plan.tiles.height / 2 ? 1 : 3);
                for (int index = 0; index < 3; index++) {
                    int dir = (face + (index == 2 ? 3 : index)) % 4;
                    Tile tile = mine.nearby(Geometry.d4x(dir) * 7, Geometry.d4y(dir) * 7);
                    if (!placeGun(tile, area, WHBlocks.Spike, dir)) continue;
                    Geometry.circle(mine.x, mine.y, plan.tiles.width, plan.tiles.height, 16, covered::set);
                    break;
                }
            }
        }
        // 先让每座炮都有弹，再把附近空闲的同种矿机接到装货端。
        for (Bus line : ammo) {
            if (line.demand <= line.left || line.inlet == null) continue;
            Seq<Bus> extra = ammo.select(other -> other.item == line.item && !connected.get(other.target.x, other.target.y)
                    && plan.distance(other.target, line.target) <= 18);
            extra.sort(other -> plan.distance(other.target, line.inlet));
            for (Bus other : extra) {
                if (plan.lines.reinforce(other, line)) connected.set(other.target.x, other.target.y);
                if (line.demand <= line.left) break;
            }
        }
        for (Tile gun : cooling) if (plan.supply(gun)) plan.supplied++;
    }

    void checkRates(GridBits boosted, float boost) {
        for (Bus line : ammo) {
            if (!boosted.get(line.target.x, line.target.y)) continue;
            Bus main = line.parent == null ? line : line.parent;
            main.left += plan.rate(line.target, line.item) * (boost * boost - 1f);
        }
        plan.slow = feeds.count(line -> line.demand > line.left);
    }

    private Block choose(Bus nearest, int index) {
        if (nearest == null || index % 5 == 4) return WHBlocks.Torrent;
        if (index % 3 == 1) return WHBlocks.Spike;
        return nearest.item == WHItems.chromium ? WHBlocks.AutoGun : WHBlocks.Crush;
    }

    private boolean placeGun(Tile tile, Zone area, Block block, int face) {
        if (!plan.fits(tile, block, area.mode)) return false;
        int low = (block.size - 1) / 2, high = block.size / 2;
        for (int dx = -low; dx <= high; dx++) {
            for (int dy = -low; dy <= high; dy++) {
                if (plan.zones[tile.nearby(dx, dy).array()] != area) return false;
            }
        }
        int mark = plan.parts.size;
        plan.add(tile, block, 0);
        plan.lines.fronts.put(tile.array(), face);
        if (!feed(tile)) {
            plan.lines.fronts.remove(tile.array(), -1);
            plan.rollback(mark);
            return false;
        }
        plan.guns++;
        // 先留出迎敌面，墙仍由最后一轮统一铺。
        int depth = face < 2 ? high + 1 : low + 1;
        for (int offset = -low - 1; offset <= high + 1; offset++) {
            Tile wall = tile.nearby(face % 2 == 0 ? Geometry.d4x(face) * depth : offset,
                    face % 2 == 1 ? Geometry.d4y(face) * depth : offset);
            if (plan.free(wall) && plan.zones[wall.array()] == area) plan.boundary.set(wall.x, wall.y);
        }
        return true;
    }

    private boolean feed(Tile tile) {
        Block block = plan.layout[tile.array()].block;
        if (block instanceof LiquidTurret) {
            if (!plan.supply(tile)) return false;
            plan.supplied++;
            return true;
        }
        if (!(block instanceof ItemTurret gun) || !plan.lines.hasBelt()) return false;
        Seq<Bus> nearby = ammo.select(line -> gun.ammoTypes.containsKey(line.item) && plan.distance(line.target, tile) <= 80);
        nearby.sort(line -> plan.distance(line.target, tile) + (connected.get(line.target.x, line.target.y) && line.demand == 0f ? 48f : 0f)
                + line.demand / Math.max(0.1f, line.left) * 3f);
        for (int index = 0; index < Math.min(6, nearby.size); index++) {
            Bus line = nearby.get(index);
            var bullet = gun.ammoTypes.get(line.item);
            float demand = 60f * gun.ammoPerShot * (gun.consumeAmmoOnce ? 1 : gun.shoot.shots) * bullet.reloadMultiplier / (gun.reload * bullet.ammoMultiplier);
            if (!plan.lines.feed(line, tile, demand)) continue;
            connected.set(line.target.x, line.target.y);
            feeds.add(line);
            if (gun.coolant != null) cooling.add(tile);
            return true;
        }
        return false;
    }
}

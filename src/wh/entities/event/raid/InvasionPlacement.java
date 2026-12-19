package wh.entities.event.raid;

import arc.func.Boolf;
import arc.math.Mathf;
import arc.math.Rand;
import arc.math.geom.Position;
import arc.math.geom.Vec2;
import arc.struct.ObjectMap;
import mindustry.game.Team;
import mindustry.gen.Building;
import mindustry.type.UnitType;
import mindustry.world.Tile;
import wh.util.WHUtils;
import wh.util.struct.IntSeqF;
import wh.util.struct.SeqF;

import static mindustry.Vars.*;

public final class InvasionPlacement {
    private static final float podRadius = 72f;
    private static final float podExitOffset = 34f;
    private final ObjectMap<UnitType, Boolf<Tile>> terrain = new ObjectMap<>();
    private final ObjectMap<UnitType, boolean[]> routes = new ObjectMap<>();
    private final IntSeqF occupied = new IntSeqF();
    private final SeqF<Float> sizes = new SeqF<>();
    private Tile fringeEntry;
    private Building fringeFocus;
    private float fringeDx, fringeDy, fringeEdge;

    public void clearReservations() {
        occupied.clear();
        sizes.clear();
    }

    public boolean valid(UnitType type, Tile tile, InvasionArrival arrival) {
        if (type == null || arrival == null || !arrival.supports(type) || tile == null) return false;
        float footprint = size(type, arrival);
        if (!protectedClearance(state.rules.defaultTeam, tile.worldx(), tile.worldy(), footprint / 2f)) return false;
        Boolf<Tile> accepts = type.flying ? null : terrain.get(type, () -> WHUtils.ableToSpawn(type));
        if (!WHUtils.hasClearSpawnFootprint(tile, footprint, accepts)) return false;
        return type.flying || routes.get(type, () -> connected(type, accepts))[tile.array()];
    }

    private boolean available(UnitType type, Tile tile, InvasionArrival arrival) {
        if (!valid(type, tile, arrival)) return false;
        float radius = size(type, arrival) / 2f;
        for (int index = 0; index < occupied.size; index++) {
            Tile previous = world.tile(occupied.get(index));
            if (previous.within(tile.worldx(), tile.worldy(), radius + sizes.get(index) + tilesize)) return false;
        }
        return true;
    }

    public Tile find(UnitType type, InvasionArrival arrival, Tile entry, boolean perimeter) {
        if (entry == null || type == null || arrival == null) return null;
        Tile center = preferredCenter(entry, arrival, perimeter);
        float radius = size(type, arrival) / 2f;
        Tile best = closest(center, arrival == InvasionArrival.groundDrop ? 18 : 12, center,
                tile -> (!perimeter || onOuterSide(tile, radius)) && available(type, tile, arrival));
        return reserve(best, radius);
    }

    Tile findReinforcement(UnitType type, Tile entry) {
        var arrival = InvasionArrival.reinforcement;
        Tile tile = closest(entry, 24, entry, candidate ->
                world.isInMapArea(candidate.x, candidate.y) &&
                        candidate.within(entry, 24f * tilesize) && available(type, candidate, arrival));
        return reserve(tile, size(type, arrival) / 2f);
    }

    Tile findRandomWarp(UnitType type, InvasionArrival arrival, Tile entry, Rand random) {
        for (int attempt = 0; attempt < 160; attempt++) {
            Tile tile = world.tile(random.nextInt(world.width()), random.nextInt(world.height()));
            if (tile != null && world.isInMapArea(tile.x, tile.y) &&
                    !tile.within(entry, 24f * tilesize) && available(type, tile, arrival)) {
                return reserve(tile, size(type, arrival) / 2f);
            }
        }
        return null;
    }

    private Tile reserve(Tile tile, float radius) {
        if (tile != null) {
            occupied.add(tile.pos());
            sizes.add(radius);
        }
        return tile;
    }

    Tile findDrop(UnitType[] cargo, Tile entry) {
        Tile center = preferredCenter(entry, InvasionArrival.groundDrop, true);
        float clearance = 0f;
        for (UnitType type : cargo) clearance = Math.max(clearance, size(type, InvasionArrival.groundDrop) / 2f);
        float radius = clearance;
        return closest(center, 18, center, tile -> onOuterSide(tile, radius) && validDrop(cargo, tile));
    }

    Tile scatteredDrop(UnitType[] cargo, Tile center, float range) {
        if (range <= 0f) return validDrop(cargo, center) ? center : null;
        float aimRange = Math.min(range, Mathf.dst(world.unitWidth(), world.unitHeight()));
        Vec2 aim = new Vec2().trns(Mathf.random(360f), aimRange * Mathf.sqrt(Mathf.random())).add(center.worldx(), center.worldy());
        int limit = Mathf.ceil(Math.min(range / tilesize, Math.max(world.width(), world.height())));
        return closest(center, limit, aim, tile -> tile.within(center, range) && validDrop(cargo, tile));
    }

    private static Tile closest(Tile center, int limit, Position aim, Boolf<Tile> valid) {
        Tile best = null;
        float bestDistance = Float.POSITIVE_INFINITY;
        for (int x = Math.max(0, center.x - limit); x <= Math.min(world.width() - 1, center.x + limit); x++) {
            for (int y = Math.max(0, center.y - limit); y <= Math.min(world.height() - 1, center.y + limit); y++) {
                Tile tile = world.tile(x, y);
                if (tile == null) continue;
                float distance = tile.dst2(aim);
                if (distance < bestDistance && valid.get(tile)) {
                    best = tile;
                    bestDistance = distance;
                }
            }
        }
        return best;
    }

    private boolean validDrop(UnitType[] cargo, Tile candidate) {
        for (UnitType type : cargo) if (!valid(type, candidate, InvasionArrival.groundDrop)) return false;
        return true;
    }

    private boolean onOuterSide(Tile candidate, float radius) {
        return fringeFocus == null ||
                (candidate.worldx() - fringeFocus.x) * fringeDx + (candidate.worldy() - fringeFocus.y) * fringeDy >=
                        fringeEdge + Math.max(4f * tilesize, radius);
    }

    private Tile preferredCenter(Tile entry, InvasionArrival arrival, boolean perimeter) {
        if (!perimeter) return entry;
        computeFringe(entry);
        if (fringeFocus == null) return entry;
        float offset = fringeEdge + (arrival == InvasionArrival.airWarp ? 20f : 12f) * tilesize;
        float side = arrival == InvasionArrival.airWarp ? 9f * tilesize : 0f;
        float centerX = fringeFocus.x + fringeDx * offset, centerY = fringeFocus.y + fringeDy * offset;
        Tile flank = world.tileWorld(centerX - fringeDy * side, centerY + fringeDx * side);
        if (flank == null) flank = world.tileWorld(centerX + fringeDy * side, centerY - fringeDx * side);
        return flank == null ? entry : flank;
    }

    private void computeFringe(Tile entry) {
        if (fringeEntry == entry) return;
        fringeEntry = entry;
        Building closest = fringeFocus = RaidTargeting.focus(state.rules.defaultTeam, 24f * tilesize, entry, 14f * tilesize);
        if (closest == null) closest = fringeFocus = state.rules.defaultTeam.core();
        if (closest == null) return;
        float distance = closest.dst(entry);
        if (distance < 1f) {
            fringeFocus = null;
            return;
        }
        float dx = fringeDx = (entry.worldx() - closest.x) / distance, dy = fringeDy = (entry.worldy() - closest.y) / distance;
        float projection = (Math.abs(dx) + Math.abs(dy)) * tilesize / 2f;
        float edge = closest.block.size * projection;
        for (Building building : state.rules.defaultTeam.data().buildings) {
            if (!building.isValid() || !building.within(closest, 24f * tilesize)) continue;
            edge = Math.max(edge, (building.x - closest.x) * dx + (building.y - closest.y) * dy + building.block.size * projection);
        }
        fringeEdge = edge;
    }

    private boolean[] connected(UnitType type, Boolf<Tile> accepts) {
        int width = world.width(), height = world.height(), stride = width + 1;
        // 用障碍前缀和查询整块机位，寻路时不用逐格扫。
        int[] blocked = new int[stride * (height + 1)];
        for (int y = 0; y < height; y++) {
            int row = 0;
            for (int x = 0; x < width; x++) {
                Tile tile = world.tile(x, y);
                boolean breakable = tile.build != null && tile.team() == state.rules.defaultTeam &&
                        !tile.floor().solid && !tile.floor().isDeep() && !tile.overlay().solid;
                if (tile.floor().damages() || (!breakable && !accepts.get(tile))) row++;
                blocked[(y + 1) * stride + x + 1] = blocked[y * stride + x + 1] + row;
            }
        }
        int radius = WHUtils.spawnFootprintRadius(type.hitSize);
        boolean[] visited = new boolean[width * height];
        IntSeqF queue = new IntSeqF();
        for (Building core : state.rules.defaultTeam.cores()) {
            queue.add(core.tile.array());
            visited[core.tile.array()] = true;
        }
        for (int index = 0; index < queue.size; index++) {
            int position = queue.get(index);
            Tile tile = world.tile(position % width, position / width);
            for (int direction = 0; direction < 4; direction++) {
                Tile neighbor = tile.nearby(direction);
                if (neighbor == null || visited[neighbor.array()]) continue;
                int x1 = neighbor.x - radius, y1 = neighbor.y - radius;
                int x2 = neighbor.x + radius + 1, y2 = neighbor.y + radius + 1;
                if (x1 < 0 || y1 < 0 || x2 > width || y2 > height ||
                        blocked[y2 * stride + x2] - blocked[y1 * stride + x2] -
                                blocked[y2 * stride + x1] + blocked[y1 * stride + x1] != 0) continue;
                visited[neighbor.array()] = true;
                queue.add(neighbor.array());
            }
        }
        return visited;
    }

    public static float size(UnitType type, InvasionArrival arrival) {
        return arrival == InvasionArrival.groundDrop ? 2f * Math.max(podRadius,
                podExitOffset + type.hitSize / 2f + Math.max(3f * tilesize, type.hitSize)) : type.hitSize;
    }

    public static boolean protectedClearance(Team defender, float x, float y, float radius) {
        return RaidTargeting.outsideProtected(defender, x, y, 14f * tilesize + radius);
    }
}

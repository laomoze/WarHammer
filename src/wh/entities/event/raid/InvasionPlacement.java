package wh.entities.event.raid;

import arc.func.Boolf;
import arc.math.Mathf;
import arc.struct.IntSeq;
import arc.struct.ObjectMap;
import arc.struct.Seq;
import mindustry.gen.Building;
import mindustry.type.UnitType;
import mindustry.world.Tile;
import wh.util.WHUtils;

import static mindustry.Vars.*;

public final class InvasionPlacement {
    private final ObjectMap<UnitType, Boolf<Tile>> terrain = new ObjectMap<>();
    private final ObjectMap<UnitType, boolean[]> routes = new ObjectMap<>();
    private final IntSeq occupied = new IntSeq();
    private final Seq<Float> sizes = new Seq<>();
    private Tile fringeEntry, fringeCenter;
    private Building fringeFocus;
    private float fringeDx, fringeDy, fringeEdge;

    public void clearReservations() {
        occupied.clear();
        sizes.clear();
    }

    public boolean valid(UnitType type, Tile tile, InvasionArrival arrival) {
        if (type == null || arrival == null || !arrival.supports(type) || tile == null) return false;
        if (!RaidTargeting.outsideProtected(state.rules.defaultTeam, tile.worldx(), tile.worldy(),
                14f * tilesize + size(type, arrival) / 2f)) return false;
        Boolf<Tile> accepts = terrain.get(type, () -> WHUtils.ableToSpawn(type));
        int radius = Math.max(0, Mathf.ceil((size(type, arrival) - tilesize) / (2f * tilesize)));
        for (int offsetX = -radius; offsetX <= radius; offsetX++) {
            for (int offsetY = -radius; offsetY <= radius; offsetY++) {
                Tile neighbor = world.tile(tile.x + offsetX, tile.y + offsetY);
                if (neighbor == null || neighbor.build != null) return false;
                if (!type.flying && (neighbor.solid() || neighbor.floor().damages() || !accepts.get(neighbor)))
                    return false;
            }
        }
        return type.flying || routes.get(type, () -> connected(type, accepts))[tile.array()];
    }

    public boolean reserve(UnitType type, Tile tile, InvasionArrival arrival) {
        if (!available(type, tile, arrival)) return false;
        occupied.add(tile.pos());
        sizes.add(size(type, arrival) / 2f);
        return true;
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
        Tile center = perimeter ? fringe(entry) : entry;
        Tile best = null;
        float bestDistance = Float.POSITIVE_INFINITY;
        for (int offsetX = -12; offsetX <= 12; offsetX++) {
            for (int offsetY = -12; offsetY <= 12; offsetY++) {
                Tile candidate = world.tile(center.x + offsetX, center.y + offsetY);
                if (candidate == null) continue;
                if (perimeter && fringeFocus != null &&
                        (candidate.worldx() - fringeFocus.x) * fringeDx + (candidate.worldy() - fringeFocus.y) * fringeDy <
                                fringeEdge + Math.max(4f * tilesize, size(type, arrival) / 2f)) continue;
                float distance = candidate.dst2(center);
                if (distance >= bestDistance || !available(type, candidate, arrival)) continue;
                best = candidate;
                bestDistance = distance;
            }
        }
        return best != null && reserve(type, best, arrival) ? best : null;
    }

    private Tile fringe(Tile entry) {
        if (fringeEntry == entry) return fringeCenter;
        fringeEntry = entry;
        Building closest = fringeFocus = RaidTargeting.focus(state.rules.defaultTeam, 24f * tilesize, entry, 14f * tilesize);
        if (closest == null) return fringeCenter = entry;
        float distance = closest.dst(entry);
        if (distance < 1f) {
            fringeFocus = null;
            return fringeCenter = entry;
        }
        float dx = fringeDx = (entry.worldx() - closest.x) / distance, dy = fringeDy = (entry.worldy() - closest.y) / distance;
        float projection = (Math.abs(dx) + Math.abs(dy)) * tilesize / 2f;
        float edge = closest.block.size * projection;
        for (Building building : state.rules.defaultTeam.data().buildings) {
            if (!building.isValid() || !building.within(closest, 24f * tilesize)) continue;
            edge = Math.max(edge, (building.x - closest.x) * dx + (building.y - closest.y) * dy + building.block.size * projection);
        }
        fringeEdge = edge;
        float offset = Math.min(distance, edge + 12f * tilesize);
        Tile tile = world.tileWorld(closest.x + (entry.worldx() - closest.x) / distance * offset,
                closest.y + (entry.worldy() - closest.y) / distance * offset);
        return fringeCenter = tile == null ? entry : tile;
    }

    private boolean[] connected(UnitType type, Boolf<Tile> accepts) {
        int width = world.width(), height = world.height(), stride = width + 1;
        // Summed-area obstacles make each full-footprint path check constant-time.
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
        int radius = Math.max(0, Mathf.ceil((type.hitSize - tilesize) / (2f * tilesize)));
        boolean[] visited = new boolean[width * height];
        IntSeq queue = new IntSeq();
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
        return arrival == InvasionArrival.groundDrop ? Math.max(128f, type.hitSize + 96f) : type.hitSize;
    }
}

package wh.pipelinePlanet.karvex;

import arc.files.Fi;
import arc.math.Rand;
import arc.struct.Seq;
import arc.util.Log;
import mindustry.Vars;
import mindustry.content.Blocks;
import mindustry.world.Tile;
import mindustry.world.Tiles;
import wh.core.WarHammerMod;
import wh.pipelinePlanet.karvex.KarvexBasePlan.Role;
import wh.pipelinePlanet.karvex.KarvexBasePlan.Zone;

class KarvexLayout {
    static final int mine = 0, factory = 1, fire = 2, horizontal = 3, vertical = 4, used = 5, air = 6;
    private final int centerX, centerY, side;
    private final byte[] cells;

    private KarvexLayout(int centerX, int centerY, int side) {
        this.centerX = centerX;
        this.centerY = centerY;
        this.side = side;
        cells = new byte[side * side * 7];
    }

    int at(int col, int row, int kind) {
        int offset = side * 9 / 2;
        int localX = col - centerX + offset, localY = row - centerY + offset;
        if (localX < 0 || localY < 0 || localX >= side * 9 || localY >= side * 9) return 0;
        return cells[(localY / 9 * side + localX / 9) * 7 + kind];
    }

    static Seq<String> load() {
        Seq<String> profiles = new Seq<>();
        var mod = Vars.mods == null ? null : Vars.mods.getMod(WarHammerMod.class);
        if (mod == null || mod.root == null) return profiles;
        Fi file = mod.root.child("karvex-layout.txt");
        if (!file.exists()) file = mod.root.child("assets").child("karvex-layout.txt");
        if (file.exists()) {
            for (String line : file.readString("UTF-8").split("\\r?\\n")) {
                if ((line.length() == 13 * 13 * 7 || line.length() == 5 * 5 * 7) && line.matches("[0-9]+"))
                    profiles.add(line);
            }
        }
        if (profiles.isEmpty()) Log.warn("K 星布局模型不可用，改用普通选址。");
        return profiles;
    }

    static KarvexLayout choose(Seq<String> profiles, Tiles tiles, Zone zone, int playerX, int playerY, Rand rand) {
        int centerX = (zone.left + zone.right) / 2, centerY = (zone.bottom + zone.top) / 2;
        int side = zone.role == Role.outpost ? 5 : 13, half = side / 2;
        int[] open = new int[side * side], ores = new int[side * side];
        for (int index = 0; index < open.length; index++) {
            int col = centerX + (index % side - half) * 9, row = centerY + (index / side - half) * 9;
            for (int dx = -3; dx <= 3; dx += 3)
                for (int dy = -3; dy <= 3; dy += 3) {
                    Tile tile = tiles.get(col + dx, row + dy);
                    if (tile == null || tile.x < zone.left || tile.x > zone.right || tile.y < zone.bottom || tile.y > zone.top
                            || tile.block() != Blocks.air || tile.floor().isLiquid || !tile.floor().hasSurface())
                        continue;
                    open[index]++;
                    if (tile.overlay().itemDrop != null) ores[index]++;
                }
        }
        int aimX = playerX - centerX, aimY = playerY - centerY;
        int distance = Math.max(1, Math.abs(aimX) + Math.abs(aimY));
        KarvexLayout best = null;
        String selected = null;
        int bestScore = Integer.MIN_VALUE;
        // 同一份样本转四个方向。山里放不下的厂区扣分，火力优先朝来路。
        for (String profile : profiles) {
            if (profile.length() != side * side * 7) continue;
            for (int turn = 0; turn < 4; turn++) {
                KarvexLayout layout = new KarvexLayout(centerX, centerY, side);
                int score = rand.random(side * side * 5);
                for (int index = 0; index < open.length; index++) {
                    int col = index % side - half, row = index / side - half;
                    int dx = turn == 0 ? col : turn == 1 ? row : turn == 2 ? -col : -row;
                    int dy = turn == 0 ? row : turn == 1 ? -col : turn == 2 ? -row : col;
                    int start = ((dy + half) * side + dx + half) * 7, base = index * 7;
                    for (int kind = 0; kind < 7; kind++) {
                        int from = kind;
                        if (turn % 2 == 1 && (kind == horizontal || kind == vertical))
                            from = kind == horizontal ? vertical : horizontal;
                        layout.cells[base + kind] = (byte) (profile.charAt(start + from) - '0');
                    }
                    int approach = (col * aimX + row * aimY) * 6 / (distance * half);
                    score += (open[index] - 6) * layout.cells[base + used] + approach * layout.cells[base + fire]
                            + ores[index] * (layout.cells[base + mine] * 2 - layout.cells[base + factory]);
                }
                if (score > bestScore) {
                    best = layout;
                    selected = profile;
                    bestScore = score;
                }
            }
        }
        if (selected != null && profiles.count(line -> line.length() == side * side * 7) > 1) profiles.remove(selected);
        return best;
    }
}

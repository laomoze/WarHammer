package wh.pipelinePlanet.karvex;

import arc.func.Boolf;
import arc.math.Mathf;
import arc.math.Rand;
import arc.math.geom.Vec3;
import arc.struct.Seq;
import arc.util.noise.Simplex;
import mindustry.content.Blocks;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.blocks.production.Drill;
import mindustry.world.meta.Attribute;
import wh.content.WHBlocks;
import wh.pipelinePlanet.core.GenContext;
import wh.pipelinePlanet.core.GenPass;
import wh.pipelinePlanet.data.RoomAnchor;

import static wh.content.WHBlocksEnvironment.*;

public class KarvexOrePass implements GenPass {
    @Override
    public String name() {
        return getClass().getSimpleName();
    }

    @Override
    public void apply(GenContext ctx) {
        apply(ctx, 0f);
    }

    void apply(GenContext ctx, float threshold) {
        Rand rand = new Rand(ctx.seed * 31L + ctx.sector.id);
        Seq<Block> ores = Seq.with(manganeseOre, chromiumOre, graphiticOre);
        Vec3 center = ctx.sector.tile.v;
        float poles = Math.abs(center.y);
        float carbon = Simplex.noise3d(ctx.seed, 2, 0.5, 1, center.x, center.y, center.z);
        float metal = Simplex.noise3d(ctx.seed, 2, 0.5, 1, center.x + 1, center.y, center.z);
        float rare = Simplex.noise3d(ctx.seed, 2, 0.5, 1, center.x + 2, center.y, center.z);
        if (carbon * 0.5f + poles > 0.38f) ores.add(Blocks.oreCoal);
        if (metal * 0.5f + poles > 0.58f) ores.add(cobaltOre);
        if (rare * 0.5f + poles > 0.78f) ores.add(uraniumOre);
        if (metal * 0.5f + poles > 0.90f) ores.add(Blocks.oreTungsten, molybdenumOre);

        float[] limits = new float[ores.size];
        for (int index = 0; index < ores.size; index++) {
            float limit = 0.37f + rand.random(-0.075f, 0.005f) - Math.min(index, 3) * 0.008f + poles * 0.04f;
            limits[index] = threshold + (index < 3 ? Math.min(0.36f, limit) : Math.min(0.385f, limit));
        }

        // 和赛普罗一样，先用大尺度噪声圈出矿带，再用另一层切出矿脉。
        for (Tile tile : ctx.tiles) {
            if (!canPlaceOre(ctx, tile)) continue;
            int x = tile.x - 4, y = tile.y + 23;
            if (tile.drop() == null && noise(ctx, x + 431, y, 2, 82) > 0.775f) {
                tile.setFloor(oreSalt.asFloor());
                continue;
            }
            for (int index = ores.size - 1; index >= 0; index--) {
                int offset = index * 999;
                if (Math.abs(0.5f - noise(ctx, x, y + offset, 2, 40 + index * 2)) <= 0.22f + index * 0.01f) continue;
                Block ore = ores.get(index);
                float limit = limits[index] - (matchesTerrain(tile.floor(), ore) ? 0.018f : 0f);
                if (Math.abs(0.5f - noise(ctx, x, y - offset, 1, 30 + index * 4)) > limit) {
                    tile.setOverlay(ore);
                    break;
                }
            }
        }

        if (ctx.spawnRoom != null) {
            for (int index = 0; index < 3; index++) {
                ensureDeposit(ctx, rand, ctx.spawnRoom.x, ctx.spawnRoom.y, 30, ores.get(index), 3);
            }
        }
        for (RoomAnchor room : ctx.outpostRooms) {
            if (room == ctx.industryRoom) {
                ensureDeposit(ctx, rand, room.x - 11, room.y, 6, chromiumOre, 5);
                ensureDeposit(ctx, rand, room.x + 11, room.y, 6, manganeseOre, 5);
            } else {
                ensureDeposit(ctx, rand, room.x, room.y, 6, manganeseOre, 3);
            }
        }
        for (Block ore : ores) {
            if (ore.itemDrop.hardness <= ((Drill) WHBlocks.electronicPneumaticDrill).tier) continue;
            ensureDeposit(ctx, rand, ctx.width() / 2, ctx.height() / 2, ctx.width() / 2, ore, WHBlocks.heavyCuttingDrill.size);
        }
    }

    private float noise(GenContext ctx, int x, int y, int octaves, int scale) {
        Vec3 point = ctx.sector.rect.project(x, y).scl(5f);
        return Simplex.noise3d(ctx.seed, octaves, 0.7, 1f / scale, point.x, point.y, point.z);
    }

    // 先找现成的钻位，缺矿时优先沿已有的矿边补，不覆盖别的资源。
    void ensureDeposit(GenContext ctx, Rand rand, int cx, int cy, int range, Block ore, int size) {
        Tile best = null;
        float bestScore = -1f;
        int low = -(size - 1) / 2, high = size / 2;
        for (int dx = -range; dx <= range; dx++) {
            for (int dy = -range; dy <= range; dy++) {
                if (dx * dx + dy * dy > range * range) continue;
                Tile tile = ctx.tiles.get(cx + dx, cy + dy);
                if (tile == null || (tile.overlay() != ore && (bestScore >= 1f || !canPlaceOre(ctx, tile)))) continue;
                int count = 0, space = 0;
                for (int rx = low; rx <= high; rx++) {
                    for (int ry = low; ry <= high; ry++) {
                        Tile near = ctx.tiles.get(tile.x + rx, tile.y + ry);
                        if (near != null && near.overlay() == ore) count++;
                        else if (canPlaceOre(ctx, near)) space++;
                    }
                }
                if (count == size * size) return;
                if (count + space < size * size) continue;
                float score = count + rand.nextFloat();
                if (score > bestScore) {
                    best = tile;
                    bestScore = score;
                }
            }
        }
        if (best != null) deposit(best, ore, rand, rand.random(12, 17), high + 1, tile -> canPlaceOre(ctx, tile));
    }

    public static void deposit(Tile start, Block ore, Rand rand, int length, int width, Boolf<Tile> allowed) {
        if (start == null || length <= 0 || width <= 0) return;
        int seed = rand.nextInt(), span = Math.max(length / 2, width);
        float angle = rand.random(Mathf.PI), cos = Mathf.cos(angle), sin = Mathf.sin(angle);
        for (int dx = -span; dx <= span; dx++) {
            for (int dy = -span; dy <= span; dy++) {
                Tile tile = start.nearby(dx, dy);
                if (tile == null || !allowed.get(tile)) continue;
                if (Math.abs(dx) >= width || Math.abs(dy) >= width) {
                    float along = (dx * cos + dy * sin) / span;
                    float across = (dy * cos - dx * sin) / width;
                    float edge = Simplex.noise2d(seed, 2, 0.6, 0.13, tile.x, tile.y);
                    if (along * along + across * across > edge * 2f) continue;
                }
                if (ore == oreSalt) {
                    if (tile.drop() == null) tile.setFloor(ore.asFloor());
                } else if (tile.floor() != oreSalt) {
                    tile.setOverlay(ore);
                }
            }
        }
    }

    void seam(GenContext ctx, Rand rand, int x, int y, Block ore, float angle, int length) {
        float cos = Mathf.cosDeg(angle), sin = Mathf.sinDeg(angle);
        int seed = rand.nextInt(), half = length / 2;
        for (int dx = -half - 4; dx <= half + 4; dx++)
            for (int dy = -half - 4; dy <= half + 4; dy++) {
                Tile tile = ctx.tiles.get(x + dx, y + dy);
                if (!canPlaceOre(ctx, tile)) continue;
                float along = dx * cos + dy * sin, across = dy * cos - dx * sin;
                float edge = Simplex.noise2d(seed, 2, 0.55, 0.15, tile.x, tile.y);
                float bend = Simplex.noise2d(seed + 7, 2, 0.5, 0.1, along, 12f) * 5f - 2.5f;
                float width = 1.8f + edge * 3.2f - 2.6f * Math.abs(along) / half;
                // 矿心容得下两台并排的大钻，矿梢顺着岩层收细。
                int longSide = Math.abs(cos) >= Math.abs(sin) ? dx : dy;
                int shortSide = Math.abs(cos) >= Math.abs(sin) ? dy : dx;
                if (Math.abs(along) < half + edge * 2f && Math.abs(across - bend) <= width
                        || longSide >= -4 && longSide <= 4 && shortSide >= -1 && shortSide <= 2) tile.setOverlay(ore);
        }
    }

    boolean canPlaceOre(GenContext ctx, Tile tile) {
        return tile != null && tile.block() == Blocks.air && tile.overlay() == Blocks.air
                && tile.floor() != oreSalt && !KarvexHydrologyPass.paved(tile.floor()) && tile.floor().hasSurface() && !tile.floor().isLiquid
                && tile.floor().attributes.get(Attribute.steam) == 0f && tile.floor().attributes.get(Attribute.heat) <= 0f
                && (ctx.spawnRoom == null || !Mathf.within(tile.x, tile.y, ctx.spawnRoom.x, ctx.spawnRoom.y, Math.max(15, ctx.spawnRoom.radius)));
    }

    private boolean matchesTerrain(Block floor, Block ore) {
        if (ore == manganeseOre) return floor == manganeseFloor || floor == manganeseStone;
        if (ore == chromiumOre) return floor == chromiteFloor || floor == chromiteFloorDark || floor == chromiteStone;
        if (ore == cobaltOre) return floor == cobaltFloor || floor == cobaltStone;
        if (ore == graphiticOre || ore == Blocks.oreCoal) {
            return floor == oreShale || floor == oreShale1 || floor == oreShale2 || floor == darkRock
                    || floor == darkMineralSandstone || floor == darkMineralFloor || floor == mineralSandFloor;
        }
        if (ore == uraniumOre)
            return floor == radiationSand || floor == radiationRockFloor || floor == radiationCraters;
        return floor == darkRock || floor == darkRockCraters || floor == radiationRockFloor;
    }
}

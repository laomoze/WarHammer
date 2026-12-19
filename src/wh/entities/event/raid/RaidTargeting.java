package wh.entities.event.raid;

import arc.math.Mathf;
import arc.math.geom.Position;
import arc.struct.Seq;
import mindustry.entities.bullet.BulletType;
import mindustry.game.Team;
import mindustry.gen.Building;
import mindustry.world.Block;
import mindustry.world.blocks.power.ImpactReactor;
import mindustry.world.blocks.power.NuclearReactor;
import mindustry.world.blocks.power.VariableReactor;
import mindustry.world.meta.BlockFlag;
import wh.entities.bullet.Ballistic;
import wh.entities.bullet.SplitBulletType;
import wh.entities.bullet.StrikeRound;
import wh.util.struct.SeqF;

import static mindustry.Vars.tilesize;
import static mindustry.Vars.world;

final class RaidTargeting {
    private static final float scoreTolerance = 0.001f;

    private RaidTargeting() {
    }

    static Building focus(Team defender, float range, Position entry) {
        return focus(defender, range, entry, 0f);
    }

    static Building focus(Team defender, float range, Position entry, float clearance) {
        if (defender == null) return null;

        var protectedBlocks = new SeqF<Building>(false);
        protectedBlocks.addAll(defender.cores());
        for (var entryByType : defender.data().buildingTypes) {
            if (isReactor(entryByType.key)) protectedBlocks.addAll(entryByType.value);
        }

        // 候选建筑只检查一次。远离建筑群的空地图不参与前缀和。
        var candidates = new SeqF<Building>(false);
        int minX = world.width(), minY = world.height(), maxX = 0, maxY = 0;
        for (Building building : defender.data().buildings) {
            if (building == null || building.team != defender || !building.isValid() || weight(building) <= 0f)
                continue;
            if (!outsideProtected(protectedBlocks, building, clearance)) continue;
            candidates.add(building);
            minX = Math.min(minX, building.tileX());
            minY = Math.min(minY, building.tileY());
            maxX = Math.max(maxX, building.tileX());
            maxY = Math.max(maxY, building.tileY());
        }
        if (candidates.isEmpty()) return null;
        int width = maxX - minX + 1, height = maxY - minY + 1, stride = width + 1;
        float[] density = buildDensityTable(candidates, width, height, minX, minY);
        int radiusTiles = Mathf.clamp(Mathf.ceil(range / tilesize), 8, 32);
        Building bestCluster = null;
        float highestScore = -1f;
        for (Building building : candidates) {
            int x = building.tileX() - minX, y = building.tileY() - minY;
            int left = Math.max(0, x - radiusTiles);
            int bottom = Math.max(0, y - radiusTiles);
            int right = Math.min(width, x + radiusTiles + 1);
            int top = Math.min(height, y + radiusTiles + 1);
            float clusterScore = density[top * stride + right] - density[bottom * stride + right]
                    - density[top * stride + left] + density[bottom * stride + left];
            boolean denserCluster = clusterScore > highestScore + scoreTolerance;
            boolean tiedScore = Math.abs(clusterScore - highestScore) <= scoreTolerance;
            if (denserCluster || (tiedScore && bestCluster != null && winsTie(building, bestCluster, entry))) {
                bestCluster = building;
                highestScore = clusterScore;
            }
        }
        if (bestCluster == null || entry != null) return bestCluster;
        return nearestToClusterCenter(candidates, bestCluster, radiusTiles);
    }

    // 用二维前缀和计算每个候选点周围的建筑权重。
    private static float[] buildDensityTable(Seq<Building> candidates, int width, int height, int minX, int minY) {
        int stride = width + 1;
        float[] density = new float[stride * (height + 1)];
        for (Building building : candidates) {
            density[(building.tileY() - minY + 1) * stride + building.tileX() - minX + 1] += weight(building);
        }
        for (int y = 1; y <= height; y++) {
            float rowTotal = 0f;
            for (int x = 1; x <= width; x++) {
                rowTotal += density[y * stride + x];
                density[y * stride + x] = density[(y - 1) * stride + x] + rowTotal;
            }
        }
        return density;
    }

    private static boolean winsTie(Building candidate, Building current, Position entry) {
        if (entry == null) return candidate.pos() < current.pos();
        return candidate.dst2(entry) < current.dst2(entry);
    }

    // 没指定进场方向时，选离建筑群加权中心最近的目标。
    private static Building nearestToClusterCenter(Seq<Building> candidates, Building cluster, int radiusTiles) {
        float totalWeight = 0f;
        float centerX = 0f;
        float centerY = 0f;
        for (Building building : candidates) {
            if (!withinCluster(building, cluster, radiusTiles)) continue;
            float buildingWeight = weight(building);
            totalWeight += buildingWeight;
            centerX += building.x * buildingWeight;
            centerY += building.y * buildingWeight;
        }
        centerX /= totalWeight;
        centerY /= totalWeight;
        Building target = cluster;
        for (Building building : candidates) {
            if (!withinCluster(building, cluster, radiusTiles)) continue;
            if (building.dst2(centerX, centerY) < target.dst2(centerX, centerY)) {
                target = building;
            }
        }
        return target;
    }

    private static boolean withinCluster(Building building, Building cluster, int radiusTiles) {
        return Math.abs(building.tileX() - cluster.tileX()) <= radiusTiles
                && Math.abs(building.tileY() - cluster.tileY()) <= radiusTiles;
    }

    private static boolean outsideProtected(Seq<Building> protectedBlocks, Building target, float clearance) {
        for (Building block : protectedBlocks) {
            if (tooClose(block, target.x, target.y, clearance)) return false;
        }
        return true;
    }

    // 保护距离从建筑边缘算，整个落点范围都要避开核心和反应堆。
    static boolean outsideProtected(Team defender, float x, float y, float clearance) {
        if (defender == null) return true;
        for (Building core : defender.cores()) {
            if (tooClose(core, x, y, clearance)) {
                return false;
            }
        }
        for (var buildingsByType : defender.data().buildingTypes) {
            if (!isReactor(buildingsByType.key)) {
                continue;
            }
            for (Building reactor : buildingsByType.value) {
                if (tooClose(reactor, x, y, clearance)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean tooClose(Building building, float x, float y, float clearance) {
        if (!building.isValid()) return false;
        float halfSize = building.block.size * tilesize / 2f;
        float edgeDistanceX = Math.max(0f, Math.abs(x - building.x) - halfSize);
        float edgeDistanceY = Math.max(0f, Math.abs(y - building.y) - halfSize);
        return edgeDistanceX * edgeDistanceX + edgeDistanceY * edgeDistanceY <= clearance * clearance;
    }

    private static boolean isReactor(Block block) {
        return block.flags.contains(BlockFlag.reactor) || block instanceof NuclearReactor ||
                block instanceof ImpactReactor || block instanceof VariableReactor;
    }

    static float impactRadius(BulletType bullet) {
        return impactRadius(bullet, 0);
    }

    private static float impactRadius(BulletType bullet, int depth) {
        float radius = Math.max(bullet.hitSize / 2f, bullet.splashDamageRadius);
        if (bullet instanceof StrikeRound.Missile missile) radius += missile.homingRange;
        if (depth < 4 && bullet.fragBullet != null && bullet.fragBullets > 0) {
            BulletType fragment = bullet.fragBullet;
            if (bullet instanceof Ballistic shell) {
                return Math.max(radius, shell.clusterRadius + impactRadius(fragment, depth + 1));
            }
            if (bullet instanceof StrikeRound.Missile missile) {
                return Math.max(radius, missile.clusterRadius + impactRadius(fragment, depth + 1));
            }
            if (bullet instanceof SplitBulletType) {
                return Math.max(radius, bullet.splashDamageRadius + impactRadius(fragment, depth + 1));
            }
            float fragmentTravel = fragment.speed * fragment.lifetime * Math.max(bullet.fragLifeMin, bullet.fragLifeMax) *
                    Math.max(bullet.fragVelocityMin, bullet.fragVelocityMax);
            radius = Math.max(radius, bullet.fragOffsetMax + fragmentTravel + impactRadius(fragment, depth + 1));
        }
        return radius;
    }

    private static float weight(Building building) {
        var block = building.block;
        if (block.flags.contains(BlockFlag.core) || isReactor(block)) return 0f;
        if (InvasionThreat.buildingPoints(block) > 0f) return 3f * block.size;
        if (block.flags.contains(BlockFlag.storage) || block.flags.contains(BlockFlag.battery) || block.flags.contains(BlockFlag.repair)) {
            return 2f * block.size;
        }
        return 0f;
    }
}

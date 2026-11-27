package wh.entities.event.raid;

import arc.math.Mathf;
import arc.math.geom.Position;
import mindustry.entities.bullet.BulletType;
import mindustry.game.Team;
import mindustry.gen.Building;
import mindustry.world.Block;
import mindustry.world.blocks.power.ImpactReactor;
import mindustry.world.blocks.power.NuclearReactor;
import mindustry.world.blocks.power.VariableReactor;
import mindustry.world.meta.BlockFlag;

import static mindustry.Vars.tilesize;
import static mindustry.Vars.world;

/**
 * Scores one snapshot of the defending team's combat and production clusters per event plan.
 */
final class RaidTargeting {
    private RaidTargeting() {
    }

    static Building focus(Team defender, float range, Position entry) {
        return focus(defender, range, entry, 0f);
    }

    static Building focus(Team defender, float range, Position entry, float clearance) {
        if (defender == null) return null;
        int width = world.width(), height = world.height(), stride = width + 1;
        float[] density = new float[stride * (height + 1)];
        for (Building building : defender.data().buildings) {
            if (eligible(building, defender, clearance))
                density[(building.tileY() + 1) * stride + building.tileX() + 1] += weight(building);
        }
        for (int y = 1; y <= height; y++) {
            float row = 0f;
            for (int x = 1; x <= width; x++) {
                row += density[y * stride + x];
                density[y * stride + x] = density[(y - 1) * stride + x] + row;
            }
        }
        int radius = Mathf.clamp(Mathf.ceil(range / tilesize), 8, 32);
        Building best = null;
        float bestScore = -1f;
        for (Building building : defender.data().buildings) {
            if (!eligible(building, defender, clearance)) continue;
            int x1 = Math.max(0, building.tileX() - radius), y1 = Math.max(0, building.tileY() - radius);
            int x2 = Math.min(width, building.tileX() + radius + 1), y2 = Math.min(height, building.tileY() + radius + 1);
            float score = density[y2 * stride + x2] - density[y1 * stride + x2] - density[y2 * stride + x1] + density[y1 * stride + x1];
            if (score > bestScore + 0.001f || (Math.abs(score - bestScore) <= 0.001f && best != null &&
                    (entry == null ? building.pos() < best.pos() : building.dst2(entry) < best.dst2(entry)))) {
                best = building;
                bestScore = score;
            }
        }
        if (best == null || entry != null) return best;

        // A whole cluster can fit inside several equal-score windows. Aim near its centre,
        // rather than letting building iteration order pick the corner of a dense factory district.
        float mass = 0f, centerX = 0f, centerY = 0f;
        for (Building building : defender.data().buildings) {
            if (!eligible(building, defender, clearance) || Math.abs(building.tileX() - best.tileX()) > radius ||
                    Math.abs(building.tileY() - best.tileY()) > radius) continue;
            float weight = weight(building);
            mass += weight;
            centerX += building.x * weight;
            centerY += building.y * weight;
        }
        centerX /= mass;
        centerY /= mass;
        Building target = best;
        for (Building building : defender.data().buildings) {
            if (eligible(building, defender, clearance) && Math.abs(building.tileX() - best.tileX()) <= radius &&
                    Math.abs(building.tileY() - best.tileY()) <= radius && building.dst2(centerX, centerY) < target.dst2(centerX, centerY))
                target = building;
        }
        return target;
    }

    private static boolean eligible(Building building, Team defender, float clearance) {
        if (building == null || building.team != defender || !building.isValid() || weight(building) <= 0f)
            return false;
        return outsideProtected(defender, building.x, building.y, clearance);
    }

    /**
     * Keep the whole impact/spawn footprint away from defending cores and reactors.
     */
    static boolean outsideProtected(Team defender, float x, float y, float clearance) {
        if (defender == null) return true;
        for (Building core : defender.cores()) {
            if (tooClose(core, x, y, clearance)) return false;
        }
        for (var entry : defender.data().buildingTypes) {
            if (!isReactor(entry.key)) continue;
            for (Building reactor : entry.value) {
                if (tooClose(reactor, x, y, clearance)) return false;
            }
        }
        return true;
    }

    private static boolean tooClose(Building building, float x, float y, float clearance) {
        if (!building.isValid()) return false;
        float halfSize = building.block.size * tilesize / 2f;
        float dx = Math.max(0f, Math.abs(x - building.x) - halfSize);
        float dy = Math.max(0f, Math.abs(y - building.y) - halfSize);
        return dx * dx + dy * dy <= clearance * clearance;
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
        if (depth < 4 && bullet.fragBullet != null && bullet.fragBullets > 0) {
            BulletType fragment = bullet.fragBullet;
            float travel = fragment.speed * fragment.lifetime * Math.max(bullet.fragLifeMin, bullet.fragLifeMax) *
                    Math.max(bullet.fragVelocityMin, bullet.fragVelocityMax);
            radius = Math.max(radius, bullet.fragOffsetMax + travel + impactRadius(fragment, depth + 1));
        }
        return radius;
    }

    private static float weight(Building building) {
        var block = building.block;
        if (block.flags.contains(BlockFlag.core) || isReactor(block)) return 0f;
        float priority = InvasionThreat.buildingPoints(block) > 0f ? 3f :
                block.flags.contains(BlockFlag.storage) || block.flags.contains(BlockFlag.battery) || block.flags.contains(BlockFlag.repair) ? 2f :
                        0f;
        return priority * block.size;
    }
}

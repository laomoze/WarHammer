package wh.entities.bullet;

import arc.math.Mathf;
import arc.struct.ObjectFloatMap;
import arc.util.Log;
import mindustry.entities.bullet.*;
import mindustry.entities.pattern.ShootBarrel;
import mindustry.world.blocks.defense.turrets.ItemTurret;
import mindustry.world.blocks.defense.turrets.LiquidTurret;
import mindustry.world.blocks.defense.turrets.PowerTurret;
import mindustry.world.blocks.defense.turrets.Turret;
import wh.core.WarHammerMod;
import wh.entities.bullet.laser.ChainLightingBulletType;
import wh.entities.bullet.laser.DelayedPointBulletType;
import wh.entities.bullet.laser.PositionLightningBulletType;
import wh.entities.world.blocks.defense.turrets.BulletDefenseTurret;
import wh.entities.world.blocks.defense.turrets.EnhancedPowerTurret;
import wh.entities.world.blocks.defense.turrets.HeatTurret;

import static mindustry.Vars.content;

public final class TurretBulletRange {
    // 最多计算一分钟的飞行，超出或不可达时沿用弹种寿命。
    private static final int maxLifetimeTicks = 3600;

    private TurretBulletRange() {
    }

    public static void initialize() {
        // 共用弹种取最远射程，让最远的炮塔也能打到目标。
        ObjectFloatMap<BulletType> ammoRanges = new ObjectFloatMap<>();
        ObjectFloatMap<BulletType> travelRanges = new ObjectFloatMap<>();
        for (var block : content.blocks()) {
            if (block instanceof Turret turret && belongsToWarHammer(turret)) {
                collectAmmoRanges(turret, ammoRanges, travelRanges);
            }
        }
        for (var ammo : ammoRanges) {
            BulletType bullet = ammo.key;
            float lifetime = lifetimeForRange(travelRanges.get(bullet, ammo.value), bullet.speed, bullet.accel, bullet.drag);
            if (Float.isFinite(lifetime)) {
                // 普通弹整帧移动，向下取整以免补上最后一整步。
                bullet.lifetime = bullet.scaleLife ? lifetime : Mathf.floor(lifetime);
                bullet.range = ammo.value;
            } else {
                Log.warn("Could not calculate turret lifetime for bullet @ at range @.", bullet.id, ammo.value);
            }
        }
    }

    private static void collectAmmoRanges(Turret turret, ObjectFloatMap<BulletType> ranges, ObjectFloatMap<BulletType> travel) {
        if (turret instanceof PowerTurret power) {
            collectRootAmmo(power.shootType, turret, ranges, travel);
        }
        if (turret instanceof ItemTurret item) {
            for (BulletType ammo : item.ammoTypes.values()) {
                collectRootAmmo(ammo, turret, ranges, travel);
            }
        }
        if (turret instanceof LiquidTurret liquid) {
            for (BulletType ammo : liquid.ammoTypes.values()) {
                collectRootAmmo(ammo, turret, ranges, travel);
            }
        }
        if (turret instanceof EnhancedPowerTurret enhanced) {
            collectRootAmmo(enhanced.shootType, turret, ranges, travel);
            collectRootAmmo(enhanced.enhancedBullet, turret, ranges, travel);
        }
        if (turret instanceof HeatTurret heat) {
            for (BulletType ammo : heat.stageEnhancedBullets) {
                collectRootAmmo(ammo, turret, ranges, travel);
            }
        }
        if (turret instanceof BulletDefenseTurret defense) {
            collectRootAmmo(defense.interceptor, turret, ranges, travel);
        }
    }

    private static void collectRootAmmo(BulletType ammo, Turret turret, ObjectFloatMap<BulletType> ranges, ObjectFloatMap<BulletType> travel) {
        if (ammo == null) return;
        float range = turret.range + ammo.rangeChange;
        if (Float.isFinite(range) && range > 0f) {
            float muzzle = Float.isFinite(turret.shootY) ? turret.shootY : 0f;
            if (turret.shoot instanceof ShootBarrel pattern && pattern.barrels.length >= 3) {
                float barrelY = pattern.barrels[1];
                for (int i = 4; i < pattern.barrels.length; i += 3) {
                    barrelY = Math.min(barrelY, pattern.barrels[i]);
                }
                muzzle += barrelY;
            }
            // scaleLife 炮塔开火时已经按炮口到目标的距离缩放寿命。
            float distance = ammo.scaleLife ? range : Math.max(1f, range - muzzle);
            collectProjectiles(ammo, range, distance, ranges, travel);
        }
    }

    private static void collectProjectiles(BulletType bullet, float range, float distance,
                                           ObjectFloatMap<BulletType> ranges, ObjectFloatMap<BulletType> travel) {
        if (bullet instanceof MultiBulletType multi) {
            for (BulletType member : multi.bullets) {
                collectProjectiles(member, range, distance, ranges, travel);
            }
        } else if (hasTravelTime(bullet)) {
            ranges.put(bullet, Math.max(range, ranges.get(bullet, 0f)));
            travel.put(bullet, Math.max(distance, travel.get(bullet, 0f)));
        }
    }

    private static boolean belongsToWarHammer(Turret turret) {
        return turret.minfo.mod != null && WarHammerMod.ModName.equals(turret.minfo.mod.name);
    }

    private static boolean hasTravelTime(BulletType bullet) {
        return bullet != null && bullet.speed > 0f && !bullet.instantDisappear && !bullet.laserBullet
                && bullet.spawnUnit == null
                && !(bullet instanceof ContinuousBulletType || bullet instanceof LaserBulletType
                || bullet instanceof PointLaserBulletType || bullet instanceof RailBulletType
                || bullet instanceof SapBulletType || bullet instanceof ShrapnelBulletType
                || bullet instanceof LightningBulletType || bullet instanceof PointBulletType
                || bullet instanceof ChainLightingBulletType || bullet instanceof DelayedPointBulletType
                || bullet instanceof PositionLightningBulletType);
    }

    /**
     * 按原版每次更新 1 tick 的速度估算飞行时间。
     * 帧步长变化和自定义改速会影响实际飞行距离。
     * 返回 NaN 时沿用弹种原先的寿命。
     */
    static float lifetimeForRange(float distance, float initialSpeed, float acceleration, float drag) {
        if (!Float.isFinite(distance) || distance <= 0f || !Float.isFinite(initialSpeed) || initialSpeed <= 0f
                || !Float.isFinite(acceleration) || !Float.isFinite(drag)) {
            return Float.NaN;
        }
        if (acceleration == 0f) {
            double ticks = 1d + travelTimeWithoutAcceleration(distance, initialSpeed, drag);
            return ticks <= maxLifetimeTicks ? roundTicks(ticks) : Float.NaN;
        }

        // 首帧只计时并加速，第二帧才开始移动。
        float speed = Math.abs(initialSpeed + acceleration);
        float speedRetention = Math.max(1f - drag, 0f);
        double traveled = 0d;
        for (int ticks = 1; ticks < maxLifetimeTicks && speed > 0f && Float.isFinite(speed); ticks++) {
            if (traveled + speed >= distance) {
                return roundTicks(ticks + (distance - traveled) / speed);
            }
            traveled += speed;

            float speedAfterDrag = speed * speedRetention;
            // 原版把速度向量缩到零后，setLength 无法继续加速。
            if (speedAfterDrag == 0f) {
                break;
            }
            speed = Math.abs(speedAfterDrag + acceleration);
        }
        return Float.NaN;
    }

    private static double travelTimeWithoutAcceleration(float distance, float speed, float drag) {
        if (drag == 0f) return (double) distance / speed;
        if (drag >= 1f) return distance <= speed ? (double) distance / speed : Double.NaN;

        // 等比数列的路程公式可直接反解，不需要二分。
        double distanceRatio = (double) distance * drag / speed;
        if (distanceRatio >= 1d) return Double.NaN;
        return Math.log1p(-distanceRatio) / Math.log1p(-drag);
    }

    private static float roundTicks(double ticks) {
        return Math.round(ticks * 100d) / 100f;
    }
}

package wh.entities.bullet;

import arc.math.Mathf;
import mindustry.entities.Units;
import mindustry.gen.Bullet;
import mindustry.gen.Teamc;

@FunctionalInterface
public interface BallisticTargeting {
    Teamc find(Bullet bullet);

    static BallisticTargeting halfRange(float radius) {
        return bullet -> {
            BallisticFlight.Flight flight = (BallisticFlight.Flight) bullet.mover;
            float dx = flight.targetX - flight.startX, dy = flight.targetY - flight.startY;
            float range = Mathf.len(dx, dy);
            if (range < 0.001f) return null;
            // 搜索点随弹体前移，最多前探半程；到终点后不再扫向射程外。
            float offset = Math.min(range * 0.5f, Mathf.dst(bullet.x, bullet.y, flight.targetX, flight.targetY));
            return findAt(bullet, bullet.x + dx / range * offset, bullet.y + dy / range * offset, radius);
        };
    }

    static BallisticTargeting point(float x, float y, float radius) {
        return bullet -> findAt(bullet, x, y, radius);
    }

    static BallisticTargeting aimPoint(float radius) {
        return bullet -> {
            BallisticFlight.Flight flight = (BallisticFlight.Flight) bullet.mover;
            // 飞过一半才修正落点，搜索中心始终是预定落点。
            if (flight.progress < 0.5f) return null;
            return findAt(bullet, flight.targetX, flight.targetY, radius);
        };
    }

    static Teamc findAt(Bullet bullet, float x, float y, float radius) {
        return Units.closestTarget(bullet.team, x, y, radius,
                unit -> unit.isValid() && unit.checkTarget(bullet.type.collidesAir, bullet.type.collidesGround),
                build -> bullet.type.collidesGround && build.isValid());
    }
}

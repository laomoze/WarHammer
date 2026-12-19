package wh.entities.event.raid;

import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.util.Nullable;
import arc.util.Tmp;
import mindustry.content.Fx;
import mindustry.gen.Call;
import wh.entities.world.entities.AirRaiderUnitType;
import wh.gen.AirRaiderAI;
import wh.util.WHUtils;

import static mindustry.Vars.*;

public final class AirRaidFlight {
    private AirRaidFlight() {
    }

    public static boolean prepare(AirRaiderUnitType plane, Vec2 attackStart, @Nullable Vec2 attackEnd,
                                  float approachAngle, float angleSpread, float lateralSpread) {
        if (net.client() || !(plane.controller() instanceof AirRaiderAI ai)) return false;

        if ((attackEnd != null) != (ai instanceof AirRaiderAI.Strafe)) return false;

        Vec2 entryPoint = Tmp.v1;
        if (!findEntryPoint(plane, attackStart, attackEnd, approachAngle, angleSpread, lateralSpread, entryPoint))
            return false;

        plane.set(entryPoint);
        float heading = entryPoint.angleTo(attackStart);
        WHUtils.setSpawnRotation(plane, heading);
        plane.vel.set(attackStart).sub(entryPoint).setLength(plane.speed());

        Vec2 routeEnd = attackEnd == null ? attackStart : attackEnd;
        Vec2 exitPoint = Tmp.v3.set(plane.vel).scl(plane.fadeOutTime + 90f).add(routeEnd);
        ai.setRoute(plane, attackStart, routeEnd, exitPoint);
        return true;
    }

    private static boolean findEntryPoint(AirRaiderUnitType plane, Vec2 attackStart, @Nullable Vec2 attackEnd,
                                          float approachAngle, float angleSpread,
                                          float lateralSpread, Vec2 entryPoint) {
        Vec2 fallbackPoint = Tmp.v2;

        for (int attempt = 0; attempt < 6; attempt++) {
            float distance = Mathf.random(60f, 90f) * tilesize;
            if (attackEnd != null) {
                entryPoint.set(attackStart).sub(attackEnd).nor().scl(distance).add(attackStart);
            } else {
                entryPoint.trns(approachAngle + Mathf.range(angleSpread), -distance).add(attackStart);
                entryPoint.add(Tmp.v3.trns(approachAngle + 90f, Mathf.range(lateralSpread) * tilesize));
            }

            if (world.tileWorld(entryPoint.x, entryPoint.y) != null) return true;
            if (attempt == 0) fallbackPoint.set(entryPoint);
        }

        // 小地图上，无边界限制的飞机可以从图外进场。
        if (plane.type.bounded) return false;
        entryPoint.set(fallbackPoint);
        return true;
    }

    public static void launch(AirRaiderUnitType plane) {
        if (net.client()) return;
        plane.add();
        Call.effect(Fx.unitSpawn, plane.x, plane.y, plane.rotation, plane.team.color);
    }
}

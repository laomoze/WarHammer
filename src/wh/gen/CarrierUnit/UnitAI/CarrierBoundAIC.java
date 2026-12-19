package wh.gen.CarrierUnit.UnitAI;

import arc.math.geom.Vec2;

/**
 * 能从航母起飞和回收的飞行控制器。
 */
public interface CarrierBoundAIC {
    void setCarrier(int carrierId, int runwayIndex);

    CarrierBoundAIC beginTakeoff(Vec2 from, Vec2 to, float duration, float speedMultiplier);

    boolean isLanding();

    boolean isReturning();

    boolean canRecoverNow();
}

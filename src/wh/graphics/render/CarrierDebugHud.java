package wh.graphics.render;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.util.Strings;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.gen.Unit;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import wh.entities.WHUnits;
import wh.gen.CarrierUnit.CarrierHostc;
import wh.gen.CarrierUnit.CarrierRuntime;
import wh.gen.CarrierUnit.UnitAI.CarrierFighterAI;
import wh.graphics.Drawn;

import static arc.Core.camera;

public final class CarrierDebugHud {
    private static final Vec2 hudTail = new Vec2();
    private static final Vec2 hudReverse = new Vec2();
    private static final Vec2 hudFront = new Vec2();
    private static final Vec2 hudLaunch = new Vec2();
    private static final Vec2 hudTakeoffFrom = new Vec2();
    private static final Vec2 hudTakeoffTo = new Vec2();

    private CarrierDebugHud() {
    }

    public static void draw() {
        if (Vars.state == null || !Vars.state.isGame()) return;

        float previousZ = Draw.z();
        Draw.z(Layer.flyingUnit + 2f);
        WHUnits.nearby(camera.bounds(Tmp.r1).grow(48f), CarrierDebugHud::drawFighter);
        Draw.z(previousZ);
    }

    private static void drawFighter(Unit fighter) {
        if (!(fighter.controller() instanceof CarrierFighterAI ai)) return;
        CarrierHostc carrier = ai.carrierDebug();
        if (carrier == null || carrier.carrierType() == null) return;

        int runway = carrier.clampRunway(ai.runwayIndex());
        carrier.recoveryPoint(runway, hudTail);
        carrier.runwayFrontPoint(runway, hudFront);
        carrier.launchExitPoint(runway, hudLaunch);

        Color stateColor = ai.isLanding() ? Pal.accent : Pal.power;
        float textY = fighter.y + fighter.hitSize;
        float takeoff = ai.debugTakeoffTimer();
        String stage = "r" + runway + " " + ai.debugStage() + " rc " + ai.debugRecallReason() +
                " dT " + Strings.fixed(fighter.dst(hudTail), 0) + " p " + Strings.fixed(ai.debugOrbitAngleError(), 0) +
                " o" + Mathf.num(ai.debugInOrbitBand()) + " e" + Mathf.num(ai.debugInEntryWindow()) + " c" + Mathf.num(ai.debugClaimBlocked());
        String fire = "v " + Strings.fixed(fighter.vel.len(), 2) + " rot " + Strings.fixed(fighter.rotation, 0) +
                " tk " + Strings.fixed(takeoff, 1) + " rg " + Strings.fixed(ai.debugRecallGraceTimer(), 1) +
                " nt " + Strings.fixed(ai.debugNoTargetTimer(), 1) + " t" + Mathf.num(ai.debugWeaponHasTarget()) +
                " s" + Mathf.num(ai.debugWeaponAllowShoot()) + " f" + Mathf.num(ai.debugWeaponAllowFire());
        Drawn.overlayText(stage, fighter.x, textY + 14f, 0f, stateColor, false);
        Drawn.overlayText(fire, fighter.x, textY + 6f, 0f, Color.white, false);

        Lines.stroke(1.2f, stateColor);
        Lines.line(fighter.x, fighter.y, hudTail.x, hudTail.y);
        Drawf.dashLine(Pal.heal, hudFront.x, hudFront.y, hudLaunch.x, hudLaunch.y);
        Draw.color(Pal.heal);
        Fill.circle(hudFront.x, hudFront.y, 2f);
        Fill.circle(hudLaunch.x, hudLaunch.y, 2.6f);

        if (takeoff > 0f) {
            ai.debugTakeoffFrom(hudTakeoffFrom);
            ai.debugTakeoffTo(hudTakeoffTo);
            Drawf.dashLine(Pal.place, hudTakeoffFrom.x, hudTakeoffFrom.y, hudTakeoffTo.x, hudTakeoffTo.y);
            Draw.color(Pal.place);
            Fill.circle(hudTakeoffFrom.x, hudTakeoffFrom.y, 1.8f);
            Fill.circle(hudTakeoffTo.x, hudTakeoffTo.y, 2.2f);
        }
        if (ai.isReturning() && carrier instanceof CarrierRuntime runtime) {
            runtime.recoveryReversePoint(runway, hudReverse);
            if (Float.isFinite(hudReverse.x) && Float.isFinite(hudReverse.y)) {
                Drawf.dashLine(Pal.place, hudTail.x, hudTail.y, hudReverse.x, hudReverse.y);
                Draw.color(Pal.place);
                Fill.circle(hudReverse.x, hudReverse.y, 1.8f);
            }
        }
        Draw.color(Color.scarlet);
        Fill.circle(hudTail.x, hudTail.y, 2.2f);
        Draw.reset();
    }
}

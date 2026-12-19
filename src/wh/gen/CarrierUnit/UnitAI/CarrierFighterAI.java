package wh.gen.CarrierUnit.UnitAI;

import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.geom.Position;
import arc.math.geom.Vec2;
import arc.util.Nullable;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.ai.types.FlyingAI;
import mindustry.ai.types.GroundAI;
import mindustry.entities.Predict;
import mindustry.entities.Sized;
import mindustry.entities.UnitSorts;
import mindustry.entities.Units;
import mindustry.entities.units.UnitController;
import mindustry.entities.units.WeaponMount;
import mindustry.gen.Groups;
import mindustry.gen.Teamc;
import mindustry.gen.Unit;
import mindustry.type.Weapon;
import wh.entities.world.entities.CarrierUnitType;
import wh.gen.CarrierFighterUnit;
import wh.gen.CarrierFighterUnit.FlightState;
import wh.gen.CarrierUnit.CarrierHostc;

public class CarrierFighterAI extends FlyingAI implements CarrierBoundAIC {
    private static final float eps = 0.001f;
    private static final float landingAngleThreshold = 14f;

    private long engageTick = -1;
    private Teamc engageTarget;

    protected FlightState flight;
    protected final Vec2 takeoffDir = new Vec2();
    protected final Vec2 takeoffMove = new Vec2();
    protected final Vec2 recoveryMove = new Vec2();
    // 申请进场时，航母也会用 Tmp 算跑道坐标。
    private final Vec2 hold = new Vec2(), touch = new Vec2(), front = new Vec2();
    protected final Vec2 focusPoint = new Vec2();
    protected float takeoffCruiseSpeed = 0f;
    protected float noTargetTimer = 0f;
    protected float missingCarrierTimer = 0f;

    protected float debugOrbitAngleError = 0f;
    protected boolean debugInOrbitBand = false;
    protected boolean debugInEntryWindow = false;
    protected boolean debugClaimBlocked = false;
    protected boolean debugWeaponHasTarget = false;
    protected boolean debugWeaponAllowShoot = false;
    protected boolean debugWeaponAllowFire = false;
    protected String debugRecallReason = "none";

    protected boolean isRemoteClientUnit() {
        return unit != null && Vars.net.client() && !unit.isLocal();
    }

    public CarrierFighterAI() {
    }

    public CarrierFighterAI(Unit unit) {
        unit(unit);
    }

    @Override
    public void unit(Unit unit) {
        if (this.unit == unit) return;
        flight = unit instanceof CarrierFighterUnit fighter ? fighter.flight : new FlightState();
        super.unit(unit);
    }

    public int carrierId() {
        return flight.carrierId;
    }

    @Override
    public void setCarrier(int carrierId, int runwayIndex) {
        // 绑定只更新归属，读档后的起降进度仍由实体持有。
        flight.carrierId = carrierId;
        flight.runway = Math.max(runwayIndex, 0);
    }

    public void clearCarrier() {
        flight.clear();
    }

    @Override
    public CarrierFighterAI beginTakeoff(Vec2 from, Vec2 to, float duration, float speedMultiplier) {
        CarrierHostc carrier = carrier();

        if (from != null) {
            flight.takeoffFrom.set(from);
        } else if (carrier != null) {
            carrier.runwayFrontPoint(flight.runway, flight.takeoffFrom);
        } else if (unit != null) {
            flight.takeoffFrom.set(unit.x, unit.y);
        } else {
            flight.takeoffFrom.setZero();
        }

        if (to != null) {
            flight.takeoffTo.set(to);
        } else if (carrier != null) {
            carrier.launchExitPoint(flight.runway, flight.takeoffTo);
        } else if (unit != null) {
            Tmp.v1.trns(unit.rotation, Math.max(unit.hitSize * 2f, 28f));
            flight.takeoffTo.set(unit.x + Tmp.v1.x, unit.y + Tmp.v1.y);
        } else {
            flight.takeoffTo.setZero();
        }

        sanitizeTakeoffPoints(carrier);
        flight.takeoffDuration = Math.max(duration, 1f);
        flight.takeoffTimer = flight.takeoffDuration;
        flight.takeoffSpeedMultiplier = Math.max(speedMultiplier, 1f);
        noTargetTimer = 0f;
        flight.returning = false;
        resetRecoveryState();
        flight.landingDuration = 1f;
        flight.recallGraceTimer = Math.max(90f, flight.takeoffDuration * 0.6f);

        refreshTakeoffDirection(carrier);
        float base = unit == null ? 1f : Math.max(prefSpeed(), Math.max(unit.type == null ? 0f : unit.type.speed, 0.1f));
        takeoffCruiseSpeed = Math.max(base * flight.takeoffSpeedMultiplier, 1f);

        if (unit != null) {
            unit.vel.set(takeoffDir).scl(takeoffCruiseSpeed * 0.35f);
            unit.rotation = takeoffDir.angle();
            if (unit.type.flying) {
                unit.elevation = Math.max(unit.elevation, 0.32f);
            }
        }

        return this;
    }

    public boolean isLanding() {
        return flight.landing;
    }

    @Override
    public boolean canRecoverNow() {
        if (!flight.returning || !flight.landing) return false;
        return flight.landingTimer <= Math.max(Time.delta * 1.5f, 1f);
    }

    @Override
    public boolean isReturning() {
        return flight.returning;
    }

    public int runwayIndex() {
        return flight.runway;
    }

    public @Nullable CarrierHostc carrierDebug() {
        return carrier();
    }

    public float debugOrbitAngleError() {
        return debugOrbitAngleError;
    }

    public boolean debugInOrbitBand() {
        return debugInOrbitBand;
    }

    public boolean debugInEntryWindow() {
        return debugInEntryWindow;
    }

    public boolean debugClaimBlocked() {
        return debugClaimBlocked;
    }

    public String debugStage() {
        if (flight.takeoffTimer > eps) return "takeoff";
        if (flight.returning) {
            if (flight.landingTimer > eps) return "landing";
            if (flight.landing) return "final";
            return "return";
        }
        return "combat";
    }

    public float debugTakeoffTimer() {
        return flight.takeoffTimer;
    }

    public float debugRecallGraceTimer() {
        return flight.recallGraceTimer;
    }

    public float debugNoTargetTimer() {
        return noTargetTimer;
    }

    public String debugRecallReason() {
        return debugRecallReason;
    }

    public boolean debugWeaponHasTarget() {
        return debugWeaponHasTarget;
    }

    public boolean debugWeaponAllowShoot() {
        return debugWeaponAllowShoot;
    }

    public boolean debugWeaponAllowFire() {
        return debugWeaponAllowFire;
    }

    public void debugTakeoffFrom(Vec2 out) {
        if (out != null) out.set(flight.takeoffFrom);
    }

    public void debugTakeoffTo(Vec2 out) {
        if (out != null) out.set(flight.takeoffTo);
    }

    @Override
    public void updateMovement() {
        if (isRemoteClientUnit()) return;

        CarrierHostc carrier = carrier();
        CarrierUnitType type = carrier == null ? null : carrier.carrierType();
        if (carrier == null || type == null) {
            if (waitForCarrier()) return;
            if (switchToDefaultController()) return;
            resetRecoveryState();
            flight.returning = false;
            super.updateMovement();
            return;
        }

        prepareCarrierContext(carrier);
        if (updateTakeoff(carrier)) return;
        if (updateRecall(carrier, type)) return;
        updateCombatMovement(carrier, type);
    }

    @Override
    public void updateWeapons() {
        if (isRemoteClientUnit()) {
            stopShooting();
            return;
        }

        CarrierHostc carrier = carrier();
        CarrierUnitType type = carrier == null ? null : carrier.carrierType();
        resetWeaponDebug();

        if (carrier == null || type == null) {
            if (flight.carrierId >= 0) {
                stopShooting();
                return;
            }
            if (switchToDefaultController()) return;
            super.updateWeapons();
            return;
        }

        if (flight.takeoffTimer > eps || flight.returning) {
            stopShooting();
            return;
        }

        Teamc engage = acquireEngageTarget(carrier, type);
        if (engage == null) {
            clearWeaponTargets();
            return;
        }

        target = engage;
        debugWeaponHasTarget = true;
        unit.isShooting = false;
        float rotation = unit.rotation - 90f;
        boolean allowShoot = shouldShoot();
        boolean allowFire = shouldFire();
        debugWeaponAllowShoot = allowShoot;
        debugWeaponAllowFire = allowFire;

        for (WeaponMount mount : unit.mounts) {
            updateWeaponMount(carrier, type, mount, engage, rotation, allowShoot, allowFire);
        }
    }

    protected boolean waitForCarrier() {
        if (flight.carrierId < 0) return false;

        missingCarrierTimer += Time.delta;
        if (missingCarrierTimer >= 180f) return false;

        stopShooting();
        unit.vel.scl(0.96f);

        return true;
    }

    protected void prepareCarrierContext(CarrierHostc carrier) {
        missingCarrierTimer = 0f;
        flight.runway = carrier.clampRunway(flight.runway);
        if (unit.team != carrier.team()) {
            unit.team = carrier.team();
        }

        Tmp.v4.set(unit.x, unit.y);
        if (!invalidCarrierPoint(Tmp.v4, carrier)) return;

        carrier.runwayFrontPoint(flight.runway, Tmp.v4);
        if (invalidCarrierPoint(Tmp.v4, carrier)) {
            Tmp.v4.set(carrier.x(), carrier.y());
        }
        unit.set(Tmp.v4.x, Tmp.v4.y);
        unit.vel.setZero();
    }

    protected boolean updateTakeoff(CarrierHostc carrier) {
        if (flight.takeoffTimer <= eps) return false;

        debugRecallReason = "takeoff";
        sanitizeTakeoffPoints(carrier);
        refreshTakeoffDirection(carrier);

        float linear = Mathf.clamp(1f - flight.takeoffTimer / flight.takeoffDuration, 0f, 1f);
        float progress = Interp.pow2Out.apply(linear);
        float baseSpeed = Math.max(takeoffCruiseSpeed, Math.max(prefSpeed(), 0.1f));
        float speed = baseSpeed * Mathf.lerp(0.35f, 1f, progress);
        takeoffMove.set(takeoffDir).scl(speed);
        unit.moveAt(takeoffMove);
        unit.vel.set(takeoffMove);
        unit.lookAt(unit.x + takeoffDir.x * 12f, unit.y + takeoffDir.y * 12f);

        if (unit.type.flying) {
            float liftProgress = Mathf.curve(linear, 0.6f, 1f);
            float elev = Mathf.clamp(Interp.sineOut.apply(liftProgress), 0f, 1f);
            unit.elevation = Math.max(elev, 0.3f);
        }

        flight.takeoffTimer = Math.max(0f, flight.takeoffTimer - Time.delta);
        if (flight.takeoffTimer <= eps) {
            flight.takeoffTimer = 0f;
            if (unit.type.flying) {
                unit.elevation = 1f;
            }
            unit.vel.set(takeoffDir).scl(Math.max(baseSpeed, 0.1f));
        }


        return true;
    }

    protected boolean updateRecall(CarrierHostc carrier, CarrierUnitType type) {
        flight.recallGraceTimer = Math.max(0f, flight.recallGraceTimer - Time.delta);
        if (!flight.returning && flight.recallGraceTimer <= eps && carrier.shouldRecallFighter(unit)) {
            flight.returning = true;
            debugRecallReason = "recall";
        }
        if (!flight.returning) return false;

        updateReturn(carrier, type);

        return true;
    }

    protected void updateCombatMovement(CarrierHostc carrier, CarrierUnitType type) {
        resetRecoveryState();
        debugRecallReason = "none";
        carrier.releaseRecoveryClaim(unit);

        Teamc engage = acquireEngageTarget(carrier, type);
        if (engage != null) {
            noTargetTimer = 0f;
            moveToEngage(engage, type);
        } else if (carrier.focusPosition(focusPoint)) {
            noTargetTimer = 0f;
            moveToFocus(type);
        } else {
            noTargetTimer += Time.delta;
            orbitAroundCarrier(carrier, type);
        }
    }

    protected void moveToEngage(Teamc engage, CarrierUnitType type) {
        target = engage;
        float attackDistance = Math.max(24f, unit.range() * Mathf.clamp(type.fighterAttackDistanceFactor, 0.25f, 1f));
        if (unit.hasWeapons()) {
            float circleLength = unit.type.circleTargetRadius > eps ? unit.type.circleTargetRadius : attackDistance;
            circleAttack(Math.max(circleLength, 24f));
        } else {
            moveTo(engage, attackDistance, type.fighterOrbitSmoothing);
        }
        unit.lookAt(engage);
    }

    protected void moveToFocus(CarrierUnitType type) {
        target = null;
        float focusRadius = Math.max(unit.hitSize * 4f, Math.max(type.fighterOrbitRadius * 0.4f, 40f));
        circlePoint(focusPoint, orbitRadius(focusRadius, Math.max(unit.hitSize, 6f), 120f));
        unit.lookAt(focusPoint);
    }

    protected void orbitAroundCarrier(CarrierHostc carrier, CarrierUnitType type) {
        target = null;
        float orbitRadius = Math.max(type.fighterOrbitRadius * 0.8f, 60f) + unit.hitSize;
        orbitRadius = orbitRadius(orbitRadius, Math.max(unit.hitSize * 1.2f, 7f), 150f);
        circlePoint(carrier, orbitRadius);
        unit.lookAt(carrier);
    }

    protected float orbitRadius(float base, float amplitude, float timeScale) {
        float seed = Mathf.randomSeed(unit.id * 61L + flight.runway * 17L, 0f, 360f);
        float drift = Mathf.sin(Time.time + seed, timeScale, amplitude * 0.5f);
        return Math.max(unit.hitSize * 1.5f, base + drift);
    }

    protected void resetWeaponDebug() {
        debugWeaponHasTarget = false;
        debugWeaponAllowShoot = false;
        debugWeaponAllowFire = false;
    }

    protected void clearWeaponTargets() {
        target = null;
        unit.isShooting = false;
        for (WeaponMount mount : unit.mounts) {
            mount.target = null;
            mount.rotate = false;
            mount.shoot = false;
        }
    }

    protected void updateWeaponMount(CarrierHostc carrier, CarrierUnitType type, WeaponMount mount, Teamc engage, float rotation, boolean allowShoot, boolean allowFire) {
        Weapon weapon = mount.weapon;
        if (weapon == null || weapon.noAttack || weapon.bullet == null) return;
        if (!weapon.aiControllable) {
            mount.rotate = false;
            mount.shoot = false;
            return;
        }

        float mountX = unit.x + Angles.trnsx(rotation, weapon.x, weapon.y);
        float mountY = unit.y + Angles.trnsy(rotation, weapon.x, weapon.y);
        Teamc mountTarget = resolveWeaponTarget(carrier, type, weapon, engage, mountX, mountY);
        mount.target = mountTarget;
        if (mountTarget == null) {
            mount.rotate = false;
            mount.shoot = false;
            return;
        }

        Vec2 intercept = Predict.intercept(unit, mountTarget, weapon.bullet);
        if (intercept == null) {
            Tmp.v2.set(mountTarget);
            intercept = Tmp.v2;
        }
        mount.aimX = intercept.x;
        mount.aimY = intercept.y;

        boolean shoot = allowShoot &&
                mountTarget.within(mountX, mountY, weapon.range() + (mountTarget instanceof Sized sized ? sized.hitSize() / 2f : 0f));
        mount.rotate = shoot;
        mount.shoot = allowFire && shoot;
        unit.isShooting |= mount.shoot;

        if (shoot) {
            unit.aimX = mount.aimX;
            unit.aimY = mount.aimY;
        }
    }

    protected @Nullable Teamc resolveWeaponTarget(CarrierHostc carrier, CarrierUnitType type, Weapon weapon, @Nullable Teamc engage, float x, float y) {
        if (weapon == null || weapon.bullet == null) return null;

        float range = Math.max(weapon.range(), 1f);
        boolean air = weapon.bullet.collidesAir;
        boolean groundUnits = weapon.bullet.collidesGround;
        boolean buildings = weapon.bullet.collidesGround || weapon.bullet.collidesTiles;

        if (weaponTargetUsable(engage, range + 80f, air, groundUnits, buildings) && targetWithinCarrierRange(carrier, engage, type)) {
            return engage;
        }

        Teamc local = Units.bestTarget(
                unit.team, x, y, Math.max(range * 1.1f, 80f),
                u -> u.checkTarget(air, groundUnits),
                b -> buildings,
                UnitSorts.closest
        );
        return targetWithinCarrierRange(carrier, local, type) ? local : null;
    }

    protected boolean weaponTargetUsable(@Nullable Teamc target, float range, boolean air, boolean groundUnits, boolean buildings) {
        return target != null &&
                weaponTargetAccepts(target, air, groundUnits, buildings) &&
                !Units.invalidateTarget(target, unit.team, unit.x, unit.y, range);
    }

    protected boolean weaponTargetAccepts(@Nullable Teamc target, boolean air, boolean groundUnits, boolean buildings) {
        if (target == null) return false;
        if (target instanceof Unit u) {
            return u.checkTarget(air, groundUnits);
        }
        return buildings;
    }

    protected void resetRecoveryState() {
        flight.landing = false;
        flight.landingTimer = 0f;
    }

    protected boolean switchToDefaultController() {
        if (unit == null || unit.type == null) return false;

        UnitController next = unit.type.createController(unit);
        if (next == null || next instanceof CarrierBoundAIC) {
            next = unit.type.flying ? new FlyingAI() : new GroundAI();
        }

        flight.clear();
        unit.controller(next);
        return true;
    }

    protected @Nullable Teamc acquireEngageTarget(CarrierHostc carrier, CarrierUnitType type) {
        // 武器和移动都要用这个目标，一帧只查一次，没找到也记下来。
        if (engageTick != Vars.state.updateId) {
            engageTick = Vars.state.updateId;
            engageTarget = findEngageTarget(carrier, type);
        }
        return engageTarget;
    }

    protected @Nullable Teamc findEngageTarget(CarrierHostc carrier, CarrierUnitType type) {
        boolean targetAir = unit.type == null || unit.type.targetAir;
        boolean targetGround = unit.type != null && unit.type.targetGround;
        float lockRange = lockRangeForEngage(type);
        Teamc lock = carrier.lockedTarget();
        if (!targetUsable(lock, lockRange, targetAir, targetGround)) {
            lock = null;
        }
        if (!targetWithinCarrierRange(carrier, lock, type)) {
            lock = null;
        }

        float localRange = Math.max(Math.max(unit.range() * 2f, type.fighterOrbitRadius * 1.25f), 220f);
        Teamc local = Units.bestTarget(
                unit.team, unit.x, unit.y, localRange,
                u -> u.checkTarget(targetAir, targetGround),
                b -> targetGround,
                UnitSorts.closest
        );
        if (!targetWithinCarrierRange(carrier, local, type)) {
            local = null;
        }

        if (local == null) return lock;
        if (lock == null) return local;
        return unit.dst2(local) + 80f * 80f < unit.dst2(lock) ? local : lock;
    }

    protected float lockRangeForEngage(CarrierUnitType type) {
        return Math.max(unit.range() + 120f, type.maxFighterDistance * 1.7f);
    }

    protected boolean targetModeAccepts(@Nullable Teamc target, boolean targetAir, boolean targetGround) {
        if (target == null) return false;
        if (target instanceof Unit u) {
            return u.checkTarget(targetAir, targetGround);
        }
        return targetGround;
    }

    protected boolean targetUsable(@Nullable Teamc target, float range, boolean targetAir, boolean targetGround) {
        return target != null &&
                targetModeAccepts(target, targetAir, targetGround) &&
                !Units.invalidateTarget(target, unit.team, unit.x, unit.y, range);
    }

    protected boolean targetWithinCarrierRange(CarrierHostc carrier, @Nullable Teamc target, CarrierUnitType type) {
        if (target == null || carrier == null || type == null) return false;
        float range = Math.max(type.maxFighterDistance * 1.1f, Math.max(unit.range(), type.fighterOrbitRadius));
        return target.within(carrier, range);
    }

    protected boolean invalidCarrierPoint(Vec2 point, @Nullable CarrierHostc carrier) {
        if (point == null || !Float.isFinite(point.x) || !Float.isFinite(point.y)) return true;
        return carrier != null && point.within(0f, 0f, 8f) && !carrier.within(0f, 0f, 80f);
    }

    protected float recoverySpeed(CarrierUnitType type) {
        return Math.max(prefSpeed() * Mathf.clamp(type.recoveryMoveSpeedFactor, 0.6f, 1.6f), prefSpeed() * 0.95f);
    }

    protected float landingApproachRadius(CarrierUnitType type) {
        return Math.max(type.landingApproachRadius, unit.hitSize * 1.6f);
    }

    protected void moveAtSpeed(Position target, float speed) {
        if (target == null) return;
        recoveryMove.set(target).sub(unit);
        if (recoveryMove.len2() < 0.0001f) return;
        recoveryMove.setLength(speed);
        unit.approach(recoveryMove);
    }

    protected void approachElevation(float target, float amount) {
        if (unit.type.flying) {
            unit.elevation = Mathf.approachDelta(unit.elevation, target, amount);
        }
    }

    protected void sanitizeTakeoffPoints(@Nullable CarrierHostc carrier) {
        if (unit == null) return;

        if (carrier != null && invalidCarrierPoint(flight.takeoffFrom, carrier)) {
            carrier.runwayFrontPoint(flight.runway, flight.takeoffFrom);
        }
        if (invalidCarrierPoint(flight.takeoffFrom, carrier)) {
            flight.takeoffFrom.set(unit.x, unit.y);
        }

        boolean invalidTo = invalidCarrierPoint(flight.takeoffTo, carrier) || flight.takeoffTo.dst2(flight.takeoffFrom) < 1f;
        if (carrier != null && invalidTo) {
            carrier.launchExitPoint(flight.runway, flight.takeoffTo);
            invalidTo = invalidCarrierPoint(flight.takeoffTo, carrier) || flight.takeoffTo.dst2(flight.takeoffFrom) < 1f;
        }

        if (invalidTo) {
            Tmp.v2.set(takeoffDir);
            if (Tmp.v2.len2() < 0.0001f) {
                Tmp.v2.trns(unit.rotation, Math.max(unit.hitSize * 2f, 28f));
            } else {
                Tmp.v2.setLength(Math.max(unit.hitSize * 2f, 28f));
            }
            flight.takeoffTo.set(flight.takeoffFrom).add(Tmp.v2);
        }
    }

    protected void refreshTakeoffDirection(@Nullable CarrierHostc carrier) {
        takeoffDir.set(flight.takeoffTo).sub(flight.takeoffFrom);
        if (takeoffDir.len2() < 0.0001f && carrier != null) {
            carrier.runwayFrontPoint(flight.runway, Tmp.v1);
            carrier.launchExitPoint(flight.runway, Tmp.v2);
            takeoffDir.set(Tmp.v2).sub(Tmp.v1);
        }
        if (takeoffDir.len2() < 0.0001f) {
            Tmp.v2.trns(unit.rotation, 1f);
            takeoffDir.set(Tmp.v2);
        }
        if (takeoffDir.len2() < 0.0001f) {
            takeoffDir.set(0f, 1f);
        }
        takeoffDir.nor();
    }

    protected void beginLanding(CarrierUnitType type, Vec2 point, float runwayAngle) {
        flight.landingDuration = Math.max(type.landingDuration, 8f);
        flight.landingTimer = flight.landingDuration;
        flight.landingAngle = runwayAngle;
        flight.landingTo.set(point);
        flight.landing = true;
        unit.vel.scl(0.2f);
    }

    protected void updateLanding(CarrierHostc carrier, CarrierUnitType type) {
        if (flight.landingTimer <= eps) return;

        carrier.recoveryPoint(flight.runway, Tmp.v4);
        if (!invalidCarrierPoint(Tmp.v4, carrier)) {
            flight.landingTo.set(Tmp.v4);
            carrier.runwayFrontPoint(flight.runway, Tmp.v2);
            if (!invalidCarrierPoint(Tmp.v2, carrier)) {
                flight.landingAngle = Angles.angle(flight.landingTo.x, flight.landingTo.y, Tmp.v2.x, Tmp.v2.y);
            }
        }

        float duration = Math.max(flight.landingDuration, 1f);
        float linear = Mathf.clamp(1f - flight.landingTimer / duration, 0f, 1f);
        float progress = Interp.sineOut.apply(linear);
        float remaining = Math.max(flight.landingTimer, Time.delta);
        float distance = unit.dst(flight.landingTo);
        float minSpeed = Math.max(prefSpeed() * 0.22f, 0.8f);
        float maxSpeed = Math.max(recoverySpeed(type) * 1.2f, prefSpeed());
        float desiredSpeed = Mathf.clamp(distance / remaining, minSpeed, maxSpeed);
        moveAtSpeed(flight.landingTo, desiredSpeed);

        float turnRate = Math.max(type.recoveryTurnRate, 1f);
        float noseToTouch = unit.angleTo(flight.landingTo);
        float align = Mathf.curve(progress, 0.3f, 1f);
        float blend = Mathf.lerp(20f, 120f, align);
        float targetAngle = Angles.moveToward(noseToTouch, flight.landingAngle, blend);
        unit.rotation = Angles.moveToward(unit.rotation, targetAngle, turnRate * Mathf.lerp(3.6f, 5.6f, align) * Time.delta);

        if (unit.type.flying) {
            float down = Mathf.lerp(0.04f, 0.16f, progress);
            unit.elevation = Mathf.approachDelta(unit.elevation, 0.03f, down);
        }

        float touchdownRadius = recoveryTouchdownRadius(type);
        if (unit.within(flight.landingTo.x, flight.landingTo.y, touchdownRadius)) {
            unit.rotation = flight.landingAngle;
            flight.landingTimer = 0f;
        } else {
            flight.landingTimer = Math.max(flight.landingTimer - Time.delta, 0f);
        }

        // 接地或降落计时用尽后，交给航母检查能否回收。
        if (flight.landingTimer <= eps) {
            unit.set(flight.landingTo.x, flight.landingTo.y);
            unit.vel.setZero();
            if (unit.type.flying) {
                unit.elevation = 0.03f;
            }
            if (!carrier.tryRecoverFighter(unit)) {
                flight.landing = false;
                carrier.releaseRecoveryClaim(unit);
            }
        }
    }

    protected void updateReturnOrbit(CarrierHostc carrier, float orbitRadius, float elevation, float elevationRate) {
        target = carrier;
        circlePoint(touch, orbitRadius);
        approachElevation(elevation, elevationRate);
    }

    protected void joinReturnOrbit(float orbitRadius, float elevation, float elevationRate) {
        target = carrier();
        approachReturnOrbit(hold, orbitRadius);
        approachElevation(elevation, elevationRate);
    }

    protected void circlePoint(Position point, float circleLength) {
        circlePoint(point, circleLength, vec);
        if (vec.isNaN() || vec.isInfinite() || vec.isZero()) return;
        unit.movePref(vec);
    }

    protected void circlePoint(Position point, float circleLength, Vec2 out) {
        if (point == null) return;

        out.set(point).sub(unit);
        float dst = out.len();
        if (dst <= 0.001f) {
            out.trns(unit.rotation, prefSpeed());
            return;
        }

        if (dst < circleLength) {
            out.rotate((circleLength - dst) / Math.max(circleLength, 0.001f) * 180f);
        }

        if (unit.type.omniMovement && unit.vel.len2() > 0.0001f) {
            out.setAngle(Angles.moveToward(unit.vel().angle(), out.angle(), 8f));
        }

        out.setLength(prefSpeed());
    }

    protected void approachReturnOrbit(Position point, float orbitRadius) {
        if (point == null) return;
        circlePoint(point, orbitRadius);
        unit.rotation = Angles.moveToward(unit.rotation, vec.angle(), Math.max(unit.type.rotateSpeed * 2f, 4f) * Time.delta);
    }

    protected void enterRecoveryPoint(Position point, float speed, float turnRate, float elevation, float elevationRate) {
        if (point == null) return;

        moveAtSpeed(point, speed);
        unit.rotation = Angles.moveToward(unit.rotation, unit.angleTo(point), turnRate * 3.2f * Time.delta);
        approachElevation(elevation, elevationRate);
    }

    protected float blendedRecoveryAngle(float noseToRecovery, float runwayAngle, float distToRecovery, float finalAlignRadius, float landingStart) {
        float span = Math.max(finalAlignRadius - landingStart, 0.001f);
        float progress = 1f - Mathf.clamp((distToRecovery - landingStart) / span, 0f, 1f);
        progress = Interp.sine.apply(progress);
        return Angles.moveToward(noseToRecovery, runwayAngle, Angles.angleDist(noseToRecovery, runwayAngle) * progress);
    }

    protected boolean holdForRecoveryClaim(CarrierHostc carrier, float orbitRadius) {
        // 跑道没放行就继续盘旋，下次靠近再试。
        flight.landing = true;
        if (carrier.allowRecoveryApproach(unit)) return false;

        flight.landing = false;
        updateReturnOrbit(carrier, orbitRadius, 1f, 0.05f);
        return true;
    }

    protected void updateCircleStyleReturnLoiter(CarrierHostc carrier, float orbitRadius) {
        target = carrier;
        circlePoint(hold, orbitRadius);
        approachElevation(0.55f, 0.06f);
    }

    protected float recoveryTouchdownRadius(CarrierUnitType type) {
        if (type == null) return Math.max(unit.hitSize * 0.4f, 3.5f);
        return Math.max(3.5f, Math.max(type.slotSpacing() * 0.18f, unit.hitSize * 0.4f));
    }

    protected void updateRunwayPoints(CarrierHostc carrier, Vec2 hold, Vec2 touch, Vec2 front) {
        carrier.runwayQueueInsertPoint(flight.runway, hold);
        carrier.recoveryPoint(flight.runway, touch);
        carrier.runwayFrontPoint(flight.runway, front);

        if (invalidCarrierPoint(hold, carrier)) hold.set(touch);
        if (invalidCarrierPoint(touch, carrier)) touch.set(hold);
        if (invalidCarrierPoint(touch, carrier)) touch.set(carrier.x(), carrier.y());
        if (invalidCarrierPoint(front, carrier)) front.set(carrier.x(), carrier.y());
    }

    protected void updateReturn(CarrierHostc carrier, CarrierUnitType type) {
        // hold 是盘旋参考点，touch 是接地点，front 用来计算跑道朝向。
        updateRunwayPoints(carrier, hold, touch, front);

        float runwayAngle = Angles.angle(touch.x, touch.y, front.x, front.y);
        float approach = landingApproachRadius(type);
        float turnRate = Math.max(type.recoveryTurnRate, 1f);
        float landingStart = Math.max(type.recoverRadius * 0.52f, Math.max(approach * 0.48f, unit.hitSize * 1.05f));
        float speed = recoverySpeed(type);
        // 按飞机 ID 错开盘旋半径，避免叠在一起。
        float radiusBase = Math.max(
                Mathf.dst(touch.x, touch.y, hold.x, hold.y),
                Math.max(type.recoverRadius * 1.7f, approach * 1.2f)
        );
        float radiusJitter = Mathf.randomSeed(unit.id, -approach * 0.35f, approach * 0.35f);
        float orbitRadius = Math.max(unit.hitSize * 4f, radiusBase + radiusJitter);
        float orbitBand = Math.max(unit.hitSize * 1.5f, approach * 0.45f);

        if (flight.landingTimer > eps) {
            updateLanding(carrier, type);
            return;
        }

        float distToRecovery = unit.dst(touch);
        float noseToRecovery = unit.angleTo(touch);
        float orbitEntryAngle = Angles.angle(touch.x, touch.y, hold.x, hold.y);
        float orbitPhaseAngle = Angles.angle(touch.x, touch.y, unit.x, unit.y);
        float orbitAngleError = Angles.angleDist(orbitPhaseAngle, orbitEntryAngle);
        boolean inOrbitBand = Math.abs(distToRecovery - orbitRadius) <= orbitBand;
        boolean inEntryWindow = orbitAngleError <= 58f;
        boolean nearRecovery = distToRecovery <= Math.max(orbitRadius + orbitBand * 1.5f, approach * 1.35f);
        float finalAlignRadius = Math.max(landingStart * 1.4f, unit.hitSize * 2.8f);
        boolean commitRecovery = distToRecovery <= finalAlignRadius;

        debugOrbitAngleError = orbitAngleError;
        debugInOrbitBand = inOrbitBand;
        debugInEntryWindow = inEntryWindow;
        debugClaimBlocked = false;

        if (flight.landing || commitRecovery) {
            if (!flight.landing && holdForRecoveryClaim(carrier, orbitRadius)) {
                debugClaimBlocked = true;
                return;
            }

            flight.landing = true;
            // 越接近接地点，机头越贴近跑道朝向。
            float targetAngle = blendedRecoveryAngle(noseToRecovery, runwayAngle, distToRecovery, finalAlignRadius, landingStart);
            float targetRunwayError = Angles.angleDist(targetAngle, runwayAngle);
            float alignSpan = Math.max(finalAlignRadius - landingStart, 0.001f);
            float alignProgress = 1f - Mathf.clamp((distToRecovery - landingStart) / alignSpan, 0f, 1f);
            alignProgress = Interp.sine.apply(alignProgress);
            moveAtSpeed(touch, speed);
            unit.rotation = Angles.moveToward(unit.rotation, targetAngle, turnRate * Mathf.lerp(3.4f, 5.6f, alignProgress) * Time.delta);
            approachElevation(0.24f, 0.08f);

            if (distToRecovery <= landingStart && targetRunwayError <= landingAngleThreshold) {
                beginLanding(type, touch, runwayAngle);
            }
            return;
        }

        if (nearRecovery && inEntryWindow) {
            target = carrier;
            enterRecoveryPoint(touch, speed, turnRate, 0.38f, 0.07f);
            return;
        }

        if (!inOrbitBand) {
            joinReturnOrbit(orbitRadius, 0.62f, 0.06f);
        } else {
            updateCircleStyleReturnLoiter(carrier, orbitRadius);
        }
    }

    protected CarrierHostc carrier() {
        int hostId = carrierId();
        if (hostId < 0) return null;

        Unit owner = Groups.unit.getByID(hostId);
        if (!(owner instanceof CarrierHostc carrier)) return null;
        return owner.isAdded() && !owner.dead() ? carrier : null;
    }
}

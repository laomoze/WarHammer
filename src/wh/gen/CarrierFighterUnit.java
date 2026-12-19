package wh.gen;

import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.util.Time;
import arc.util.Tmp;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.entities.Effect;
import mindustry.entities.units.WeaponMount;
import mindustry.game.Team;
import mindustry.gen.Bullet;
import mindustry.gen.Groups;
import mindustry.gen.Hitboxc;
import mindustry.gen.UnitEntity;
import mindustry.io.TypeIO;
import wh.gen.CarrierUnit.CarrierRuntime;

public class CarrierFighterUnit extends UnitEntity {
    public static final float dodgeChance = 0.25f;
    public static final float dodgeCooldown = 20;
    public static final float dodgeBoostDuration = 120;
    public static final float dodgeBoostMultiplier = 1.45f;
    public static final float dodgeBoostAccel = 0.22f;
    public static final float dodgeImpulseScale = 1.65f;
    public static final float dodgeIFrameDuration = 5f;

    public float dodgeCooldownTimer = 0f;
    public float dodgeBoostTimer = 0f;
    public float dodgeIFrameTimer = 0f;

    public final FlightState flight = new FlightState();

    // 专用舰载机把飞行状态保存在实体上，普通舰载机由控制器临时持有。
    public static class FlightState {
        public int carrierId = -1;
        public int runway = 0;
        public boolean returning = false;
        public boolean landing = false;
        public float takeoffTimer = 0f;
        public float takeoffDuration = 1f;
        public float takeoffSpeedMultiplier = 1.2f;
        public float recallGraceTimer = 0f;
        public float landingTimer = 0f;
        public float landingDuration = 1f;
        public float landingAngle = 0f;
        public final Vec2 takeoffFrom = new Vec2();
        public final Vec2 takeoffTo = new Vec2();
        public final Vec2 landingTo = new Vec2();

        public void clear() {
            carrierId = -1;
            runway = 0;
            returning = false;
            landing = false;
            takeoffTimer = 0f;
            takeoffDuration = 1f;
            takeoffSpeedMultiplier = 1.2f;
            recallGraceTimer = 0f;
            landingTimer = 0f;
            landingDuration = 1f;
            landingAngle = 0f;
            takeoffFrom.setZero();
            takeoffTo.setZero();
            landingTo.setZero();
        }
    }

    @Override
    public int classId() {
        return EntityRegister.getId(CarrierFighterUnit.class);
    }

    @Override
    public void unloaded() {
        super.unloaded();
        // 原版卸载会换实体 ID，在空名单用新 ID 登记。
        if (flight.carrierId >= 0 && Groups.unit.getByID(flight.carrierId) instanceof CarrierRuntime carrier) {
            carrier.registerAirborneFighter(this);
        }
    }

    @Override
    public void update() {
        super.update();

        dodgeCooldownTimer = Math.max(0f, dodgeCooldownTimer - Time.delta);
        dodgeIFrameTimer = Math.max(0f, dodgeIFrameTimer - Time.delta);

        if (dodgeBoostTimer > 0f) {
            dodgeBoostTimer = Math.max(0f, dodgeBoostTimer - Time.delta);

            float boostedMaxSpeed = Math.max(type.speed * dodgeBoostMultiplier, type.speed + 0.1f);
            vel.add(Tmp.v2.trns(rotation, dodgeBoostAccel * Time.delta));
            vel.limit(boostedMaxSpeed);
        }
    }

    @Override
    public void collision(Hitboxc other, float x, float y) {
        if (other instanceof Bullet bullet && shouldDodge(bullet)) {
            performDodge(bullet);
            dodgeIFrameTimer = Math.max(dodgeIFrameTimer, dodgeIFrameDuration);
            return;
        }
        super.collision(other, x, y);
    }

    @Override
    public void rawDamage(float amount) {
        if (dodgeIFrameTimer > 0f) {
            amount *= 0.1f;
        }
        super.rawDamage(amount);
    }

    @Override
    public float mass() {
        return this.hitSize * (float) Math.PI * 50;
    }

    @Override
    public boolean targetable(Team targeter) {
        return hasOffensiveWeapon() && super.targetable(targeter);
    }

    @Override
    public boolean checkTarget(boolean targetAir, boolean targetGround) {
        return hasOffensiveWeapon() && super.checkTarget(targetAir, targetGround);
    }

    @Override
    public void write(Writes write) {
        super.write(write);
        writeCarrierState(write);
    }

    @Override
    public void read(Reads read) {
        super.read(read);
        readCarrierState(read);
    }

    @Override
    public void writeSync(Writes write) {
        super.writeSync(write);
        writeCarrierState(write);
    }

    @Override
    public void readSync(Reads read) {
        super.readSync(read);
        readCarrierState(read);
    }

    protected boolean shouldDodge(Bullet bullet) {
        if (bullet == null || bullet.team == team) return false;
        if (bullet.type == null || !bullet.type.hittable) return false;
        if (dodgeCooldownTimer > 0f) return false;
        return Mathf.chance(dodgeChance);
    }

    protected void performDodge(Bullet bullet) {
        Vec2 dodgeDir = Tmp.v1.set(bullet.vel);
        if (dodgeDir.len2() < 0.0001f) {
            dodgeDir.trns(rotation, 1f);
        }

        dodgeDir.rotate(Mathf.chance(0.5f) ? 90f : -90f).nor();
        float impulse = Math.max(type.speed * dodgeImpulseScale, 0.9f);
        vel.add(dodgeDir.scl(impulse));

        dodgeCooldownTimer = dodgeCooldown;
        dodgeBoostTimer = Math.max(dodgeBoostTimer, dodgeBoostDuration);
        Effect.shake(0.6f, 0.8f, x, y);
    }

    protected boolean hasOffensiveWeapon() {
        if (mounts == null || mounts.length == 0) return false;
        for (WeaponMount mount : mounts) {
            if (mount == null || mount.weapon == null) continue;
            if (mount.weapon.noAttack) continue;
            if (mount.weapon.bullet == null) continue;
            return true;
        }
        return false;
    }

    // 存档和联机快照共用这段格式，不能改字段顺序。
    protected void writeCarrierState(Writes write) {
        write.i(flight.carrierId);
        write.i(flight.runway);
        write.bool(flight.returning);
        write.bool(flight.landing);
        write.f(flight.takeoffTimer);
        write.f(flight.takeoffDuration);
        write.f(flight.takeoffSpeedMultiplier);
        write.f(flight.recallGraceTimer);
        write.f(flight.landingTimer);
        write.f(flight.landingDuration);
        write.f(flight.landingAngle);
        TypeIO.writeVec2(write, flight.takeoffFrom);
        TypeIO.writeVec2(write, flight.takeoffTo);
        TypeIO.writeVec2(write, flight.landingTo);
    }

    protected void readCarrierState(Reads read) {
        flight.carrierId = read.i();
        flight.runway = Math.max(read.i(), 0);
        flight.returning = read.bool();
        flight.landing = read.bool();
        flight.takeoffTimer = Math.max(read.f(), 0f);
        flight.takeoffDuration = Math.max(read.f(), 1f);
        flight.takeoffSpeedMultiplier = Math.max(read.f(), 1f);
        flight.recallGraceTimer = Math.max(read.f(), 0f);
        flight.landingTimer = Math.max(read.f(), 0f);
        flight.landingDuration = Math.max(read.f(), 1f);
        flight.landingAngle = read.f();
        TypeIO.readVec2(read, flight.takeoffFrom);
        TypeIO.readVec2(read, flight.takeoffTo);
        TypeIO.readVec2(read, flight.landingTo);
    }
}

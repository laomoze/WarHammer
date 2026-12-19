package wh.net.packet;

import arc.Events;
import arc.math.Mathf;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.entities.Effect;
import mindustry.entities.bullet.BulletType;
import mindustry.game.EventType.BulletCreateEvent;
import mindustry.game.Team;
import mindustry.gen.Bullet;
import mindustry.gen.Groups;
import mindustry.gen.Unit;
import mindustry.io.TypeIO;
import mindustry.net.Packet;
import mindustry.type.UnitType;
import mindustry.type.Weapon;
import mindustry.world.Block;
import wh.entities.bullet.BallisticFlight;
import wh.entities.bullet.CritBulletType;
import wh.entities.world.blocks.defense.AirRaider;
import wh.entities.world.entities.AirRaiderUnitType.ARWeapon;

import static mindustry.Vars.content;
import static mindustry.Vars.headless;

public class AirRaidShotPacket extends Packet {
    private static final short blockShot = -1, bombardmentShot = -2;
    private UnitType type;
    private Block block;
    private BulletType bombardment;
    private Team team;
    private int unitId, weaponIndex;
    private float x, y, angle, speed, lifetime, aimX, aimY, damage;
    private boolean crit;
    private byte[] data = NODATA;

    public AirRaidShotPacket() {
    }

    public AirRaidShotPacket(Unit unit, int weaponIndex, Bullet shot) {
        setShot(shot);
        type = unit.type;
        unitId = unit.id;
        this.weaponIndex = weaponIndex;
    }

    public AirRaidShotPacket(AirRaider block, Bullet shot) {
        setShot(shot);
        this.block = block;
    }

    public AirRaidShotPacket(Bullet shot) {
        bombardment = content.bullet(shot.type.id);
        setShot(shot);
    }

    private void setShot(Bullet shot) {
        team = shot.team;
        x = shot.x;
        y = shot.y;
        angle = shot.rotation();
        speed = shot.vel.len();
        lifetime = shot.lifetime;
        aimX = shot.aimX;
        aimY = shot.aimY;
        damage = shot.damage;
        crit = shot.type instanceof CritBulletType critType && critType.isCrit(shot);
    }

    @Override
    public void write(Writes write) {
        if (type != null) {
            write.s(type.id);
        } else if (block != null) {
            write.s(blockShot);
            TypeIO.writeBlock(write, block);
        } else {
            write.s(bombardmentShot);
            write.s(bombardment.id);
        }
        TypeIO.writeTeam(write, team);
        write.i(unitId);
        write.b(weaponIndex);
        write.f(x);
        write.f(y);
        write.f(angle);
        write.f(speed);
        write.f(lifetime);
        write.f(aimX);
        write.f(aimY);
        write.f(damage);
        write.bool(crit);
    }

    @Override
    public void read(Reads read, int length) {
        data = read.b(length);
    }

    @Override
    public void handled() {
        BAIS.setBytes(data);
        short typeId = READ.s();
        if (typeId == blockShot) block = TypeIO.readBlock(READ);
        else if (typeId == bombardmentShot) bombardment = content.bullet(READ.s());
        else type = content.unit(typeId);
        team = TypeIO.readTeam(READ);
        unitId = READ.i();
        weaponIndex = READ.ub();
        x = READ.f();
        y = READ.f();
        angle = READ.f();
        speed = READ.f();
        lifetime = READ.f();
        aimX = READ.f();
        aimY = READ.f();
        damage = READ.f();
        crit = READ.bool();
    }

    @Override
    public boolean allow(boolean server) {
        return !server;
    }

    @Override
    public void handleClient() {
        Weapon weapon = type != null && weaponIndex < type.weapons.size ? type.weapons.get(weaponIndex) : null;
        AirRaider raider = block instanceof AirRaider other ? other : null;
        BulletType bullet = bombardment;
        if (raider != null) bullet = raider.bulletType();
        if (weapon instanceof ARWeapon) bullet = weapon.bullet;
        if (bullet == null) return;
        Object critData = bullet instanceof CritBulletType ? (crit ? "crit" : Boolean.FALSE) : null;
        // 弹道在 init() 就确定了，不能等创建完再补寿命和落点。
        Bullet shot = bullet.create(null, team, x, y, angle, -1f, 1f,
                lifetime / Math.max(0.0001f, bullet.lifetime), critData, null, aimX, aimY);
        if (shot == null) return;
        if (!(bullet instanceof BallisticFlight)) {
            shot.initVel(angle, speed);
            shot.aimX = aimX;
            shot.aimY = aimY;
        }
        shot.lifetime = lifetime;
        shot.damage = damage;
        if (bombardment != null) {
            Events.fire(new BulletCreateEvent().set(shot));
            if (!headless && bullet.speed > 0f) bullet.shootEffect.at(x, y, angle, team.color);
            return;
        }
        if (weapon == null) return;

        // 开火包可能早于飞机快照。
        Unit unit = Groups.unit.getByID(unitId);
        if (unit != null && unit.type != type) unit = null;
        shot.owner = shot.shooter = unit;
        if (headless) return;

        if (unit != null && weaponIndex < unit.mounts.length) {
            var mount = unit.mounts[weaponIndex];
            mount.recoil = mount.heat = 1f;
        }
        bullet.shootEffect.at(x, y, angle, bullet.hitColor, unit);
        bullet.smokeEffect.at(x, y, angle, bullet.hitColor, unit);
        weapon.shootSound.at(x, y, Mathf.random(weapon.soundPitchMin, weapon.soundPitchMax), weapon.shootSoundVolume);
        Effect.shake(weapon.shake, weapon.shake, x, y);
    }
}

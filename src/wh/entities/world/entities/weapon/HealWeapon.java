package wh.entities.world.entities.weapon;

import arc.math.Angles;
import arc.util.Time;
import mindustry.entities.Predict;
import mindustry.entities.Sized;
import mindustry.entities.Units;
import mindustry.entities.units.WeaponMount;
import mindustry.gen.Building;
import mindustry.gen.Teamc;
import mindustry.gen.Unit;
import mindustry.type.Weapon;

public class HealWeapon extends Weapon{
    public HealWeapon(String name){
        super(name);
    }

    {
        targetInterval = 60f;
        targetSwitchInterval = 70f;
    }

    @Override
    protected Teamc findTarget(Unit unit, float x, float y, float range, boolean air, boolean ground){
        Building damagedBuilding = Units.findAllyTile(unit.team, x, y, range, Building::damaged);
        if(damagedBuilding != null) return damagedBuilding;
        else return super.findTarget(unit, x, y, range, air, ground);
    }

    @Override
    protected boolean checkTarget(Unit unit, Teamc target, float x, float y, float range){
        if (target instanceof Building building && building.team == unit.team) {
            return !building.isValid() || !building.damaged() || !building.within(x, y, range);
        }
        return super.checkTarget(unit, target, x, y, range);
    }

    @Override
    public void update(Unit unit, WeaponMount mount) {
        // Player-controlled mounts use manual aim; AI can also aim them at friendly buildings.
        if (!unit.isPlayer() && (controllable || !autoTarget)) {
            float mx = unit.x + Angles.trnsx(unit.rotation - 90f, x, y);
            float my = unit.y + Angles.trnsy(unit.rotation - 90f, x, y);
            if((mount.retarget -= Time.delta) <= 0f){
                mount.target = findTarget(unit, mx, my, bullet.range, bullet.collidesAir, bullet.collidesGround);
                mount.retarget = mount.target == null ? targetInterval : targetSwitchInterval;
            }
            if (mount.target != null && checkTarget(unit, mount.target, mx, my, bullet.range)) {
                mount.target = null;
            }

            var target = mount.target;
            mount.shoot = mount.rotate = target != null && unit.canShoot() && target.within(mx, my,
                    bullet.range + Math.abs(shootY) + (target instanceof Sized sized ? sized.hitSize() / 2f : 0f));
            if (target != null) {
                var aim = predictTarget ? Predict.intercept(unit, target, bullet) : target;
                mount.aimX = aim.getX();
                mount.aimY = aim.getY();
            }
        }
        super.update(unit, mount);
    }
}

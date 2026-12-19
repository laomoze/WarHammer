package wh.entities.world.entities.weapon;

import mindustry.entities.Units;
import mindustry.gen.Teamc;
import mindustry.gen.Unit;
import mindustry.type.Weapon;

public class MinRangeWeapon extends Weapon{
    public float minRange = 100f;

    public MinRangeWeapon(String name){
        super(name);
        controllable = false;
        autoTarget = true;
    }

    @Override
    protected Teamc findTarget(Unit unit, float x, float y, float range, boolean air, boolean ground) {
        return Units.closestTarget(unit.team, x, y, range + Math.abs(shootY),
                u -> u.checkTarget(air, ground) && !u.within(x, y, minRange),
                b -> ground && !b.within(x, y, minRange) && (unit.type.targetUnderBlocks || !b.block.underBullets));
    }

    @Override
    protected boolean checkTarget(Unit unit, Teamc target, float x, float y, float range) {
        return target.within(x, y, minRange) || super.checkTarget(unit, target, x, y, range);
    }

    public float minRange(){
        return minRange;
    }
}

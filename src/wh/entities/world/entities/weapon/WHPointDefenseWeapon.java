package wh.entities.world.entities.weapon;

import mindustry.gen.Teamc;
import mindustry.gen.Unit;
import mindustry.type.weapons.PointDefenseWeapon;
import wh.entities.BulletGrid;

public class WHPointDefenseWeapon extends PointDefenseWeapon {
    public WHPointDefenseWeapon() {
    }

    public WHPointDefenseWeapon(String name) {
        super(name);
    }

    @Override
    protected Teamc findTarget(Unit unit, float x, float y, float range, boolean air, boolean ground) {
        return BulletGrid.closest(x, y, range, bullet -> bullet.team != unit.team && bullet.type().hittable);
    }
}

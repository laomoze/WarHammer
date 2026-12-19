package wh.entities.world.entities.weapon;

import arc.Core;
import arc.scene.ui.layout.Table;
import arc.util.Strings;
import mindustry.entities.Units;
import mindustry.gen.*;
import mindustry.type.UnitType;
import mindustry.type.Weapon;
import mindustry.world.meta.Stat;
import mindustry.world.meta.StatUnit;
import wh.entities.bullet.HealCone;

public class HealConeWeapon extends Weapon{
    public boolean targetUnits = true;
    public boolean targetBuildings = true;

    public HealConeWeapon(String name){
        this.name = name;
        shootSound = Sounds.loopPulse;
        cooldownTime = 180;
        shoot.firstShotDelay = 60;
        autoTarget = continuous = true;
        controllable = false;
    }

    @Override
    public float dps(){
        return 0f;
    }

    @Override
    public void addStats(UnitType u, Table t){
        super.addStats(u, t);
        t.row();
        if(bullet instanceof HealCone b && b.healAmount > 0){
            t.add("[lightgray]" + Core.bundle.format("wh-bullet.secondHealAmount", Strings.autoFixed(b.healAmount, 2)));
            t.row();
        }
        int healTime = (int)(100 / bullet.healPercent);
        int reloadNeed = (int)(healTime / (bullet.lifetime / 60));
        int reloadRest = (int)(reloadNeed * reload / 60);
        t.add("[lightgray]" + Stat.repairTime.localized() + ": " + "[white]" + (1.5f * (healTime + reloadRest) / (mirror ? 2 : 1)) + " " + StatUnit.seconds.localized());
    }

    @Override
    protected Teamc findTarget(Unit unit, float x, float y, float range, boolean air, boolean ground){
        Unit out;
        if(targetUnits){
            out = Units.closest(unit.team, x, y, range, u -> u != unit && u.damaged());
            if(out != null || !targetBuildings) return out;
        }
        return targetBuildings ? Units.findAllyTile(unit.team, x, y, range, Building::damaged) : null;
    }

    @Override
    protected boolean checkTarget(Unit unit, Teamc target, float x, float y, float range){
        return !(target instanceof Healthc health) || !health.isValid() || !health.damaged() ||
                target.team() != unit.team || !target.within(unit, range + unit.hitSize / 2);
    }
}

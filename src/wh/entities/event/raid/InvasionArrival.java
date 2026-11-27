package wh.entities.event.raid;

import mindustry.type.UnitType;

public enum InvasionArrival {
    airWarp, groundWarp, groundDrop;

    public boolean supports(UnitType unit) {
        return unit != null && (this == airWarp ? unit.flying : !unit.flying);
    }
}

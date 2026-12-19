package wh.entities.event.raid;

import mindustry.type.UnitType;

public enum InvasionArrival {
    airWarp, groundWarp, groundDrop, reinforcement;

    public boolean supports(UnitType unit) {
        return unit != null && (this == reinforcement || (this == airWarp ? unit.flying : !unit.flying));
    }

    boolean isWarp() {
        return this == airWarp || this == groundWarp;
    }
}

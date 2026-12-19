package wh.content;

import mindustry.game.MapObjectives;
import wh.entities.event.objective.JumpInTriggerObjective;
import wh.entities.event.objective.TriggerObjective;
import wh.entities.event.raid.RaidEventObjective;
import wh.entities.event.raid.ui.InvasionIndicator;
import wh.entities.event.raid.ui.RaidIndicator;

/**
 * Registers custom objective types used by WARHAMMER event logic.
 */
public final class WHObjectiveRegistry{
    private static boolean loaded = false;

    private WHObjectiveRegistry(){
    }

    public static void load(){
        if(loaded) return;
        loaded = true;

        MapObjectives.registerMarker(RaidIndicator::new);
        MapObjectives.registerMarker(InvasionIndicator::new);
        MapObjectives.registerObjective(TriggerObjective::new);
        MapObjectives.registerObjective(JumpInTriggerObjective::new);
        MapObjectives.registerObjective(RaidEventObjective::new);
    }
}

package wh.entities.event.objective;

import arc.util.Time;
import mindustry.game.MapObjectives;
import mindustry.logic.LMarkerControl;
import wh.entities.event.mapmarker.RaidIndicator;
import wh.entities.event.raid.RaidShell;

import static mindustry.Vars.state;

/**
 * Dedicated raid-event timer objective (same timer semantics as TriggerObjective).
 */
public class RaidEventObjective extends MapObjectives.MapObjective{
    public enum Kind {raid, airborne, bombardment}

    public @MapObjectives.Second float duration = 60f * 10f;
    public String key = "raid-event";
    public Kind kind = Kind.raid;
    public RaidShell shell;

    protected boolean triggered = false;
    protected float countup;

    public RaidEventObjective(String key){
        this.key = key;
        ensureRaidIndicator();
    }

    public RaidEventObjective(){
        ensureRaidIndicator();
    }

    @Override
    public boolean update(){
        if(!triggered) return false;

        if(countup <= duration){
            countup += Time.delta;
        }else{
            triggered = false;
        }
        return false;
    }

    public void trigger(float duration){
        ensureRaidIndicator();
        this.duration = Math.max(1f, duration);
        countup = 0f;
        triggered = true;
        resetMarker();
    }

    public void trigger(float duration, float delaySec){
        trigger(duration);
    }

    public void finish(){
        countup = duration;
        triggered = false;
        resetMarker();
    }

    public float getCountup(){
        return countup;
    }

    @Override
    public boolean qualified(){
        return triggered;
    }

    public static RaidEventObjective obtain(String key){
        final RaidEventObjective[] objective = {find(key)};

        if(objective[0] == null){
            objective[0] = new RaidEventObjective(key);
            state.rules.objectives.all.add(objective[0]);
        }else{
            objective[0].key = key;
            objective[0].ensureRaidIndicator();
        }
        return objective[0];
    }

    public static RaidEventObjective find(String key){
        if (state == null || state.rules == null) return null;
        for (var objective : state.rules.objectives.all) {
            if (objective instanceof RaidEventObjective raid && java.util.Objects.equals(raid.key, key)) return raid;
        }
        return null;
    }

    public RaidIndicator raidIndicator(){
        if(markers == null || markers.length == 0) return null;
        for(MapObjectives.ObjectiveMarker marker : markers){
            if(marker instanceof RaidIndicator raidIndicator){
                return raidIndicator;
            }
        }
        return null;
    }

    private void resetMarker(){
        RaidIndicator marker = raidIndicator();
        if(marker != null){
            marker.clear();
        }
    }

    private void ensureRaidIndicator(){
        RaidIndicator existing = raidIndicator();
        if(existing == null){
            existing = new RaidIndicator(key);
        }
        existing.timerName = key;
        existing.control(LMarkerControl.minimap, 1, 0, 0);
        existing.control(LMarkerControl.world, 1, 0, 0);

        // Keep only the raid indicator to avoid duplicate icons.
        markers = new MapObjectives.ObjectiveMarker[]{existing};
    }
}

package wh.entities.event.objective;

import arc.util.Time;
import mindustry.game.MapObjectives;
import mindustry.game.Team;

import java.util.Objects;

import static mindustry.Vars.state;

/**
 * One-shot timer objective that can be triggered by logic code.
 */
public class TriggerObjective extends MapObjectives.MapObjective{
    public @MapObjectives.Second float duration = 60f * 10f;
    public String timer = "event-timer";
    /** optional start delay (seconds) before the timer actually begins. */
    public @MapObjectives.Second float delay = 0f;

    public Team spawnTeam;

    protected boolean triggered = false;
    protected float countup;
    protected float delayTicks;

    public TriggerObjective(String timer){
        this.timer = timer;
    }

    public TriggerObjective(){
    }

    @Override
    public boolean update(){
        if(!triggered) return false;

        if(delayTicks > 0f){
            delayTicks -= Time.delta;
            return false;
        }

        if(countup <= duration){
            countup += Time.delta;
        }else{
            triggered = false;
        }
        return false;
    }

    public void trigger(float duration){
        trigger(duration, 0f);
    }

    public void trigger(float duration, float delaySec){
        trigger(duration, delaySec, null);
    }

    public void trigger(float duration, float delaySec, Team spawnTeam) {
        this.spawnTeam = spawnTeam;
        this.duration = Math.max(1f, duration);
        this.delay = Math.max(0f, delaySec);
        countup = 0f;
        triggered = true;
        delayTicks = this.delay * Time.toSeconds;
    }

    public void finish(){
        countup = duration;
        triggered = false;
    }

    public float getCountup(){
        return countup;
    }

    @Override
    public boolean qualified(){
        return triggered;
    }

    public static TriggerObjective obtain(String timer){
        final TriggerObjective[] objective = {find(timer)};

        if(objective[0] == null){
            objective[0] = new TriggerObjective(timer);
            state.rules.objectives.all.add(objective[0]);
        }else{
            objective[0].timer = timer;
        }
        return objective[0];
    }

    public static TriggerObjective find(String timer){
        final TriggerObjective[] objective = {null};
        state.rules.objectives.each(mapObjective -> {
            if(mapObjective instanceof TriggerObjective triggerObjective && Objects.equals(triggerObjective.timer, timer)){
                objective[0] = triggerObjective;
            }
        });
        return objective[0];
    }

}

package wh.entities.event.raid;

import arc.util.Time;
import mindustry.game.MapObjectives;
import wh.entities.event.raid.ui.RaidIndicator;

import java.util.Objects;

import static mindustry.Vars.state;

public class RaidEventObjective extends MapObjectives.MapObjective {
    public enum Kind {raid, airborne, bombardment, airStrike, lostSupply, recon}

    public @MapObjectives.Second float duration = 60f * 10f;
    public String key = "raid-event";
    public Kind kind = Kind.raid;
    public String shell;

    protected boolean triggered = false;
    protected float countup;
    // 空投补给不续档，读档时不恢复它的旧预警。
    private transient boolean supplyActive;

    public RaidEventObjective(String key) {
        this.key = key;
        ensureRaidIndicator();
    }

    public RaidEventObjective() {
        ensureRaidIndicator();
    }

    @Override
    public boolean update() {
        if (!state.isPaused() && qualified()) {
            if (countup <= duration) countup += Time.delta;
            else finish();
        }
        return false;
    }

    public void trigger(float duration) {
        resetMarker();
        ensureRaidIndicator();
        this.duration = Math.max(1f, duration);
        countup = 0f;
        triggered = true;
        supplyActive = kind == Kind.lostSupply;
    }

    public void finish() {
        countup = duration;
        triggered = false;
        supplyActive = false;
        resetMarker();
    }

    public float remaining() {
        return Math.max(0f, duration - countup);
    }

    @Override
    public boolean qualified() {
        return triggered && (kind != Kind.lostSupply || supplyActive);
    }

    public static RaidEventObjective obtain(String key) {
        RaidEventObjective objective = find(key);
        if (objective == null) {
            objective = new RaidEventObjective(key);
            state.rules.objectives.add(objective);
        }
        return objective;
    }

    public static RaidEventObjective find(String key) {
        if (state == null || state.rules == null) return null;
        for (var objective : state.rules.objectives.all) {
            if (objective instanceof RaidEventObjective raid && Objects.equals(raid.key, key)) return raid;
        }
        return null;
    }

    public RaidIndicator raidIndicator() {
        if (markers == null) return null;
        for (MapObjectives.ObjectiveMarker marker : markers) {
            if (marker instanceof RaidIndicator raidIndicator) return raidIndicator;
        }
        return null;
    }

    private void resetMarker() {
        RaidIndicator marker = raidIndicator();
        if (marker != null) {
            marker.clear();
        }
    }

    private void ensureRaidIndicator() {
        RaidIndicator existing = raidIndicator();
        if (existing == null || existing.fadingOut()) {
            existing = new RaidIndicator(key);
        }
        existing.timerName = key;
        existing.world = existing.minimap = 1;

        // 只留事件标记，避免和旧标记叠画。
        markers = new MapObjectives.ObjectiveMarker[]{existing};
    }
}

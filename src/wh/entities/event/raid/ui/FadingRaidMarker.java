package wh.entities.event.raid.ui;

import arc.math.Interp;
import arc.util.Time;
import mindustry.game.MapObjectives;

import static mindustry.Vars.state;

public abstract class FadingRaidMarker extends MapObjectives.PosMarker {
    private int id = -1;
    private transient float fade;
    private transient boolean fadingOut;

    protected void showMarker() {
        fade = 0f;
        fadingOut = false;
    }

    protected void attachMarker() {
        if (state.markers.get(id) == this) return;
        id = Integer.MIN_VALUE;
        while (state.markers.has(id)) id++;
        state.markers.add(id, this);
    }

    protected void hideMarker() {
        if (fadingOut()) return;
        fadingOut = true;
        attachMarker();
    }

    public boolean fadingOut() {
        return fadingOut;
    }

    public void update() {
        if (fadingOut) {
            fade = Math.max(0f, fade - Time.delta / 90f);
            if (fade <= 0f) removeMarker();
        } else {
            fade = Math.min(1f, fade + Time.delta / 90f);
        }
    }

    public float opacity() {
        return Interp.smooth.apply(fade);
    }

    protected void removeMarker() {
        if (state.markers.get(id) == this) state.markers.remove(id);
    }
}

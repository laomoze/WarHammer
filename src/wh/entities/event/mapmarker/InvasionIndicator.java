package wh.entities.event.mapmarker;

import arc.Core;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Lines;
import arc.math.Mathf;
import arc.util.Align;
import mindustry.game.MapObjectives;
import mindustry.graphics.Layer;
import mindustry.world.Tile;
import wh.entities.event.objective.WarpInvasionObjective;

import static mindustry.Vars.state;

/**
 * Draws saved deployment points directly; presentation never selects new landings.
 */
public class InvasionIndicator extends RaidIndicator {
    private transient WarpInvasionObjective owner;

    @Override
    public void draw(float scaleFactor) {
        if (!visible()) return;
        teamID = owner.spawnTeam().id;
        for (int index = 0; index < owner.landingCount(); index++) {
            Tile tile = owner.landingTile(index);
            if (tile == null) continue;
            boolean shared = false;
            for (int previous = 0; previous < index; previous++) {
                if (owner.landingTile(previous) == tile && owner.arrival(previous) == owner.arrival(index))
                    shared = true;
            }
            if (shared) continue;
            target.set(tile.worldx(), tile.worldy());
            pos.set(target);
            style = switch (owner.arrival(index)) {
                case airWarp -> Style.airWarp;
                case groundWarp -> Style.groundWarp;
                case groundDrop -> Style.groundDrop;
            };
            radius = style == Style.groundDrop ? 24f : 8f;
            super.draw();
        }
        float pixelsPerUnit = pixelsPerUnit();
        if (pixelsPerUnit < 0.35f) return;
        for (var arrival : wh.entities.event.raid.InvasionArrival.values()) {
            float x = 0f, y = 0f;
            int count = 0;
            for (int index = 0; index < owner.landingCount(); index++) {
                Tile tile = owner.landingTile(index);
                if (tile == null || owner.arrival(index) != arrival) continue;
                x += tile.worldx();
                y += tile.worldy();
                count++;
            }
            if (count == 0) continue;
            x /= count;
            y /= count;
            float dx = Math.max(64f, 48f / pixelsPerUnit);
            float dy = switch (arrival) {
                case groundWarp -> -38f;
                case groundDrop -> -24f;
                case airWarp -> 38f;
            };
            Draw.z(Layer.overlayUI);
            Draw.color(owner.spawnTeam().color);
            Lines.stroke(Math.max(1.5f, 1.6f / pixelsPerUnit));
            Lines.line(x, y, x + dx * 0.5f, y + dy);
            Lines.line(x + dx * 0.5f, y + dy, x + dx, y + dy);
            String key = switch (arrival) {
                case airWarp -> "wh.raid.marker.air";
                case groundWarp -> "wh.raid.marker.ground";
                case groundDrop -> "wh.raid.marker.drop";
            };
            drawLabel(Core.bundle.get(key) + " ×" + count,
                    x + dx, y + dy + 9f, Align.left, owner.spawnTeam().color);
            Draw.reset();
        }
    }

    @Override
    protected boolean visible() {
        if (state == null || state.rules == null) return false;
        if (owner == null || !state.rules.objectives.all.contains(owner, true)) {
            owner = null;
            for (MapObjectives.MapObjective objective : state.rules.objectives.all) {
                if (!(objective instanceof WarpInvasionObjective invasion) || invasion.markers == null) continue;
                for (MapObjectives.ObjectiveMarker marker : invasion.markers) {
                    if (marker == this) owner = invasion;
                }
            }
        }
        return owner != null && owner.warningActive() && owner.spawnTeam() != null;
    }

    @Override
    public float progress() {
        return owner == null ? 0f : Mathf.clamp(1f - owner.remaining() / Math.max(1f, owner.warning));
    }

    @Override
    public float remaining() {
        return owner == null ? 0f : Math.max(0f, owner.remaining());
    }
}

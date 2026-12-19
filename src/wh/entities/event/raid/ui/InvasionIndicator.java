package wh.entities.event.raid.ui;

import arc.Core;
import arc.graphics.g2d.Draw;
import arc.math.Mathf;
import arc.util.Time;
import mindustry.game.Team;
import mindustry.graphics.Lod;
import mindustry.world.Tile;
import wh.content.WHContent;
import wh.entities.event.raid.InvasionArrival;
import wh.entities.event.raid.RaidEvents;
import wh.entities.event.raid.WarpInvasion;

import static mindustry.Vars.state;

public class InvasionIndicator extends FadingRaidMarker {
    private transient WarpInvasion owner;
    private static final InvasionArrival[] modes = InvasionArrival.values();

    @Override
    public void update() {
        if (owner == null) {
            removeMarker();
            return;
        }
        if (!owner.warningActive()) hideMarker();
        super.update();
    }

    @Override
    public void draw(float scaleFactor) {
        if (owner == null) return;
        float alpha = opacity();
        if (alpha <= 0f || owner.spawnTeam() == null) return;
        Team team = owner.spawnTeam();
        boolean worldView = RaidMapSeal.worldView();
        Draw.z(drawLayer);
        for (int index = 0; index < owner.landingCount(); index++) {
            Tile tile = owner.landingTile(index);
            if (tile == null) continue;
            RaidMapSeal.drawAnchor(tile.worldx(), tile.worldy(), scaleFactor, team, false, worldView, alpha);
        }
        for (InvasionArrival mode : modes) {
            float centerX = 0f, centerY = 0f;
            int count = 0;
            for (int index = 0; index < owner.landingCount(); index++) {
                Tile tile = owner.landingTile(index);
                if (tile == null || owner.arrival(index) != mode) continue;
                centerX += tile.worldx();
                centerY += tile.worldy();
                count++;
            }
            if (count == 0) continue;
            centerX /= count;
            centerY /= count;
            Tile anchor = null;
            for (int index = 0; index < owner.landingCount(); index++) {
                Tile tile = owner.landingTile(index);
                if (tile != null && owner.arrival(index) == mode && (anchor == null || tile.dst2(centerX, centerY) < anchor.dst2(centerX, centerY)))
                    anchor = tile;
            }
            drawInsignia(owner, mode, anchor, scaleFactor, count, team, worldView, alpha);
        }
        Draw.reset();
    }

    private void drawInsignia(WarpInvasion owner, InvasionArrival mode, Tile anchor, float scale, int count, Team team, boolean worldView, float alpha) {
        if (anchor == null) return;
        float x = anchor.worldx(), y = anchor.worldy();
        String label = null;
        float ticks = Math.max(0f, owner.remaining());
        if (worldView && Lod.l2) {
            label = Core.bundle.get("wh.raid.warning.title." + mode.name()) + " ×" + count + "  ·  " +
                    Mathf.ceil(ticks / Time.toSeconds) + "s";
        }
        RaidMapSeal.draw(x, y, scale, team, Mathf.clamp(ticks / Math.max(1f, owner.warning())),
                mode == InvasionArrival.groundDrop ? WHContent.airborne : WHContent.fleet,
                RaidTeamIcon.region(team), false, false, worldView, label, ticks, alpha);
    }

    public static void sync(boolean active) {
        var markers = state.markers;
        var existing = markers.worldMarkers.find(marker -> marker instanceof InvasionIndicator indicator && !indicator.fadingOut());
        if (existing instanceof InvasionIndicator indicator) {
            if (!active) {
                // 读档时尚未绑定事件的旧标记直接清掉。
                if (indicator.owner == null) indicator.removeMarker();
                else indicator.hideMarker();
            } else indicator.owner = RaidEvents.invasion();
            return;
        }
        if (!active) return;
        InvasionIndicator indicator = new InvasionIndicator();
        indicator.owner = RaidEvents.invasion();
        indicator.showMarker();
        indicator.world = indicator.minimap = 1;
        indicator.attachMarker();
    }
}

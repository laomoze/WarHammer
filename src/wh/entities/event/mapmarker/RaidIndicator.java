package wh.entities.event.mapmarker;

import arc.Core;
import arc.graphics.Color;
import arc.graphics.g2d.*;
import arc.math.Mat;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.util.Align;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.game.MapObjectives;
import mindustry.game.Team;
import mindustry.ui.Fonts;
import wh.content.WHContent;
import wh.entities.event.objective.RaidEventObjective;

import static mindustry.Vars.state;

/**
 * Tactical impact footprint. Geometry stays readable on the world and minimap.
 */
public class RaidIndicator extends MapObjectives.PosMarker{
    public enum Style {bombardment, airborne, airWarp, groundWarp, groundDrop}

    public Vec2 source = new Vec2();
    public Vec2 target = new Vec2();
    public int teamID = Team.crux.id;
    public int icon = 0;
    public float radius = 50f;
    public String timerName = "event-timer";
    public boolean enabled = false;
    public Style style = Style.bombardment;

    public RaidIndicator(String name){
        timerName = name;
    }

    public RaidIndicator(){
    }

    public TextureRegion icon(){
        if (style == Style.airWarp || style == Style.groundWarp) return WHContent.fleet;
        if (style == Style.airborne || style == Style.groundDrop) return WHContent.airborne;
        return switch(icon){
            case 0 -> WHContent.objective;
            case 1 -> WHContent.fleet;
            case 2 -> WHContent.airborne;
            case 3 -> WHContent.strafeRegion;
            case 4 -> WHContent.missileRegion;
            case 5 -> WHContent.bombRegion;
            default -> WHContent.bombard;
        };
    }

    public RaidIndicator init(int teamID, int icon, float radius, String timerName){
        this.teamID = teamID;
        this.icon = icon;
        this.radius = radius;
        this.timerName = timerName;
        this.enabled = true;
        this.style = icon == 2 ? Style.airborne : Style.bombardment;
        return this;
    }

    public RaidIndicator setPosition(Vec2 source, Vec2 target){
        this.source.set(source);
        this.target.set(target);
        this.pos.set(target);
        return this;
    }

    public void clear(){
        enabled = false;
    }

    @Override
    public void draw(float scaleFactor){
        if (!visible()) return;
        draw();
        if (style == Style.bombardment || style == Style.airborne) drawArrow();
    }

    public void draw(){
        if (!visible()) return;

        Team team = Team.get(teamID);
        float extent = Math.max(radius, 6f);
        float fin = progress();
        float pixels = pixelsPerUnit();
        float stroke = Math.max(2.4f, 1.8f / pixels);
        Draw.z(drawLayer);
        Draw.color(team.color);
        Draw.alpha(0.07f);
        if (style == Style.bombardment || style == Style.airborne) Fill.circle(target.x, target.y, radius);
        Draw.color(team.color);
        Lines.stroke(stroke);
        switch (style) {
            case bombardment, airborne -> {
                if (radius > 0f) {
                    for (int segment = 0; segment < 32; segment++) {
                        float start = segment * 360f / 32f;
                        Tmp.v1.trns(start, radius).add(target);
                        Tmp.v2.trns(start + 6f, radius).add(target);
                        Lines.line(Tmp.v1.x, Tmp.v1.y, Tmp.v2.x, Tmp.v2.y);
                    }
                }
                if (style == Style.bombardment) {
                    brackets(target.x, target.y, Math.min(18f, extent * 0.5f), 7f);
                    Lines.line(target.x - 5f, target.y, target.x + 5f, target.y);
                    Lines.line(target.x, target.y - 5f, target.x, target.y + 5f);
                }
            }
            case airWarp, groundWarp, groundDrop -> {
                // The existing WH textures identify deployment; no replacement pictograms.
            }
        }
        if (style != Style.bombardment) {
            float size = Math.max(style == Style.groundDrop || style == Style.airborne ? 32f : 22f, 14f / pixels);
            drawIcon(icon(), size, team.color);
        }
        // Countdown is a short linear lock indicator, never a second giant ring.
        float bar = Math.min(22f, extent);
        float y = target.y - Math.min(28f, extent + 7f);
        Lines.stroke(stroke);
        Draw.color(team.color);
        Draw.alpha(0.25f);
        Lines.line(target.x - bar, y, target.x + bar, y);
        Draw.color(team.color, Color.white, 0.35f);
        Lines.line(target.x - bar, y, target.x - bar + bar * 2f * fin, y);
        drawLabel(Mathf.ceil(remaining() / Time.toSeconds) + "s", target.x, y - 8f / pixels, Align.center, team.color);
        Draw.reset();
    }

    public void drawArrow(){
        if (!visible() || source.dst2(target) < 1f) return;
        float angle = target.angleTo(source);
        float end = Math.min(source.dst(target), Math.max(radius, 12f) + 60f);
        Draw.z(drawLayer);
        Draw.color(Team.get(teamID).color);
        Draw.alpha(0.6f);
        Lines.stroke(Math.max(2.2f, 1.5f / pixelsPerUnit()));
        for (float distance = Math.max(radius, 12f) + 10f; distance < end; distance += 12f) {
            Tmp.v1.trns(angle, distance).add(target);
            Lines.lineAngle(Tmp.v1.x, Tmp.v1.y, angle, 5f);
        }
        Draw.reset();
    }

    public float progress(){
        RaidEventObjective objective = state == null ? null : RaidEventObjective.find(timerName);
        return objective == null ? 0f : Mathf.clamp(objective.getCountup() / Math.max(1f, objective.duration));
    }

    public float remaining() {
        RaidEventObjective objective = state == null ? null : RaidEventObjective.find(timerName);
        return objective == null ? 0f : Math.max(0f, objective.duration - objective.getCountup());
    }

    /**
     * Keep labels legible in world view and restore the shared font after drawing.
     */
    protected static void drawLabel(String text, float x, float y, int alignment, Color color) {
        float pixels = pixelsPerUnit();
        Font font = Fonts.outline;
        if (font == null || pixels < 0.35f) return;
        float scaleX = font.getData().scaleX, scaleY = font.getData().scaleY;
        Color previous = font.getColor();
        float r = previous.r, g = previous.g, b = previous.b, a = previous.a;
        boolean integer = font.usesIntegerPositions();
        font.setUseIntegerPositions(false);
        font.getData().setScale(Mathf.clamp(0.65f / pixels, 0.25f, 1.5f));
        font.setColor(color);
        font.draw(text, x, y, 0f, alignment, false);
        font.getData().setScale(scaleX, scaleY);
        font.getColor().set(r, g, b, a);
        font.setUseIntegerPositions(integer);
    }

    public float scale() {
        return 1f;
    }

    protected boolean visible() {
        if (!enabled || state == null || state.rules == null) return false;
        RaidEventObjective objective = RaidEventObjective.find(timerName);
        return objective != null && objective.qualified();
    }

    protected static float pixelsPerUnit() {
        return Math.max(0.01f, Math.abs(Draw.proj().val[Mat.M00] * Draw.trans().val[Mat.M00]) * Core.graphics.getWidth() / 2f);
    }

    private void drawIcon(TextureRegion region, float size, Color tint) {
        if (!WHContent.hasRegion(region)) return;
        Draw.color(tint);
        Draw.rect(region, target.x, target.y, size, size);
    }

    private static void brackets(float x, float y, float radius, float length) {
        for (int horizontal : Mathf.signs) {
            for (int vertical : Mathf.signs) {
                float cx = x + horizontal * radius, cy = y + vertical * radius;
                Lines.line(cx, cy, cx - horizontal * length, cy);
                Lines.line(cx, cy, cx, cy - vertical * length);
            }
        }
    }
}

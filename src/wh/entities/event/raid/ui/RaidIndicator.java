package wh.entities.event.raid.ui;

import arc.Core;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.game.Team;
import mindustry.gen.Icon;
import mindustry.graphics.Lod;
import wh.content.WHContent;
import wh.entities.event.raid.RaidConfig;
import wh.entities.event.raid.RaidEventObjective;

import static mindustry.Vars.headless;

public class RaidIndicator extends FadingRaidMarker {
    public Vec2 source = new Vec2();
    public Vec2 target = new Vec2();
    public int teamID = Team.crux.id;
    public float radius = 50f;
    public String timerName = "event-timer";
    public boolean enabled = false;
    public transient float[] impactPoints;
    private transient RaidEventObjective.Kind kind;
    private transient String shell;
    private transient float duration, ticks;

    public RaidIndicator(String name) {
        timerName = name;
    }

    public RaidIndicator() {
    }

    public void show(Team team, float radius, float sx, float sy, float tx, float ty) {
        this.teamID = team.id;
        this.radius = radius;
        source.set(sx, sy);
        target.set(tx, ty);
        pos.set(target);
        RaidEventObjective objective = RaidEventObjective.find(timerName);
        if (objective != null) {
            kind = objective.kind;
            shell = objective.shell;
            duration = objective.duration;
            ticks = objective.remaining();
        }
        enabled = true;
        showMarker();
    }

    public void clear() {
        if (!enabled) return;
        enabled = false;
        if (!headless) hideMarker();
    }

    @Override
    public void update() {
        RaidEventObjective objective = RaidEventObjective.find(timerName);
        if (enabled) {
            if (objective == null || !objective.qualified()) clear();
            else {
                kind = objective.kind;
                shell = objective.shell;
                duration = objective.duration;
                ticks = objective.remaining();
            }
        }
        if (kind == null || !enabled && !fadingOut()) {
            removeMarker();
            return;
        }
        super.update();
    }

    @Override
    public void draw(float scaleFactor) {
        if (kind == null || !enabled && !fadingOut()) return;
        float alpha = opacity();
        if (alpha <= 0f) return;

        boolean supply = kind == RaidEventObjective.Kind.lostSupply;
        Team team = supply ? Team.get(teamID) : RaidTeamIcon.displayTeam(Team.get(teamID));
        boolean airStrike = kind == RaidEventObjective.Kind.airStrike;
        boolean reconnaissance = kind == RaidEventObjective.Kind.recon;
        boolean bombardment = kind == RaidEventObjective.Kind.bombardment || kind == RaidEventObjective.Kind.raid;
        boolean worldView = RaidMapSeal.worldView();
        Draw.z(drawLayer);
        if (radius > 0f) {
            Draw.color(team.color, 0.055f * alpha);
            Fill.circle(target.x, target.y, radius);
            Draw.alpha(0.74f * alpha);
            Lines.stroke(1.5f * scaleFactor);
            Lines.dashCircle(target.x, target.y, radius);
        }
        if (bombardment && impactPoints != null) {
            Draw.color(team.color, 0.85f * alpha);
            Lines.stroke(1.4f * scaleFactor);
            for (int i = 0; i + 1 < impactPoints.length; i += 2) {
                float x = impactPoints[i], y = impactPoints[i + 1];
                float size = 4f * scaleFactor;
                Lines.line(x - size, y, x + size, y);
                Lines.line(x, y - size, x, y + size);
            }
        }
        float fraction = 0f;
        String title = null;
        if (worldView && Lod.l2) {
            String name = kind == RaidEventObjective.Kind.raid ? "bombardment" : kind.name();
            title = shell != null ? RaidConfig.shellTitle(shell, ".hostile") : Core.bundle.get("wh.raid.warning.title." + name);
            title += "  ·  " + Mathf.ceil(ticks / Time.toSeconds) + "s";
            fraction = Mathf.clamp(ticks / Math.max(1f, duration));
        }
        TextureRegion icon = supply ? Icon.box.getRegion() : airStrike || reconnaissance ? WHContent.strafeRegion :
                bombardment ? WHContent.bombard : WHContent.airborne;
        if (airStrike && (icon == null || !icon.found())) icon = Icon.commandAttack.getRegion();
        RaidMapSeal.draw(target.x, target.y, scaleFactor, team, fraction, icon, supply ? null : RaidTeamIcon.region(team),
                bombardment, bombardment || airStrike || reconnaissance, worldView, title, ticks, alpha);
        RaidMapSeal.drawAnchor(target.x, target.y, scaleFactor, team, bombardment, worldView, alpha);
        drawDirection(scaleFactor, team, airStrike, alpha);
        Draw.reset();
    }

    private void drawDirection(float scaleFactor, Team team, boolean airStrike, float alpha) {
        if (source.dst2(target) < 1f) return;
        float angle = target.angleTo(source);
        float end = airStrike ? source.dst(target) : Math.min(source.dst(target), Math.max(radius, 12f) + 60f);
        Draw.color(team.color);
        Draw.alpha(0.6f * alpha);
        Lines.stroke(2.2f * scaleFactor);
        float start = Math.max(radius, 12f) + 10f;
        if (end > start) {
            Tmp.v1.trns(angle, start).add(target);
            Tmp.v2.trns(angle, end).add(target);
            Lines.dashLine(Tmp.v1.x, Tmp.v1.y, Tmp.v2.x, Tmp.v2.y, Math.max(1, Mathf.round((end - start) / 6f)));
        }
    }
}

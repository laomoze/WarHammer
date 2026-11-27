package wh.entities.event.ui;

import arc.Core;
import arc.math.Mathf;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.game.Team;
import mindustry.gen.Sounds;
import wh.content.WHContent;
import wh.entities.event.mapmarker.RaidIndicator;
import wh.entities.event.objective.RaidEventObjective;
import wh.entities.event.objective.WarpInvasionObjective;
import wh.entities.event.raid.InvasionArrival;
import wh.entities.event.raid.RaidShell;

import static mindustry.Vars.state;
import static mindustry.Vars.tilesize;

public final class RaidWarningHud {
    private RaidWarningHud() {
    }

    public static void clientAlertHud(String timerName, String text, float time, float range, float sx, float sy, float tx, float ty) {
        if (state == null || state.rules == null) {
            return;
        }
        if (!(Float.isFinite(time) && Float.isFinite(range) && Float.isFinite(sx) && Float.isFinite(sy) && Float.isFinite(tx) && Float.isFinite(ty))) {
            return;
        }

        Team markerTeam = state.rules.waveTeam != null ? state.rules.waveTeam : Team.crux;
        float markerTicks = Math.max(1f, Math.max(0f, time) * Time.toSeconds);
        float markerRadius = Math.max(0f, range) * tilesize;

        String timerKey = timerName == null ? "" : timerName.trim();
        if (time < 0f) {
            RaidEventObjective objective = RaidEventObjective.find(timerKey);
            if (objective != null) objective.finish();
            return;
        }
        if (!timerKey.isEmpty()) {
            RaidEventObjective objective = RaidEventObjective.obtain(timerKey);
            objective.shell = RaidShell.fromAlert(text);
            objective.kind = "Airborne".equalsIgnoreCase(text) ? RaidEventObjective.Kind.airborne :
                    "Bombardment".equalsIgnoreCase(text) || objective.shell != null ? RaidEventObjective.Kind.bombardment : RaidEventObjective.Kind.raid;
            objective.trigger(markerTicks);

            RaidIndicator indicator = objective.raidIndicator();
            if (indicator != null) {
                indicator
                        .init(markerTeam.id, resolveHudIcon(text), markerRadius, timerKey)
                        .setPosition(Tmp.v2.set(sx, sy), Tmp.v3.set(tx, ty));
            }
            if (!Vars.headless) {
                var kind = objective.kind == RaidEventObjective.Kind.airborne ? RaidWarningBanner.Kind.airborne : RaidWarningBanner.Kind.bombardment;
                String heading = objective.shell == null ? Core.bundle.get("wh.raid.warning.title." + kind.name()) : objective.shell.title(".hostile");
                String detail = Core.bundle.format(Vars.mobile ? "wh.raid.warning.target.mobile" : "wh.raid.warning.target",
                        (int) (tx / tilesize), (int) (ty / tilesize), Mathf.round(Math.max(0f, range)));
                RaidWarningBanner.show(kind, indicator == null ? WHContent.bombard : indicator.icon(), heading, detail, markerTeam.color, markerTicks,
                        () -> objective.duration - objective.getCountup(), objective::qualified);
                Sounds.uiChat.play();
            }
        }
    }

    public static void invasion(WarpInvasionObjective objective) {
        int air = 0, ground = 0, drop = 0;
        for (int index = 0; index < objective.landingCount(); index++) {
            InvasionArrival arrival = objective.arrival(index);
            if (arrival == InvasionArrival.airWarp) air++;
            else if (arrival == InvasionArrival.groundDrop) drop++;
            else ground++;
        }
        String arrival = air > 0 && ground == 0 && drop == 0 ? "airWarp" :
                ground > 0 && air == 0 && drop == 0 ? "groundWarp" : drop > 0 && air == 0 && ground == 0 ? "groundDrop" : "invasion";
        RaidWarningBanner.show(RaidWarningBanner.Kind.invasion, drop > 0 && air == 0 && ground == 0 ? WHContent.airborne : WHContent.fleet,
                Core.bundle.get("wh.raid.warning.title." + arrival),
                Core.bundle.format(Vars.mobile ? "wh.raid.warning.forces.mobile" : "wh.raid.warning.forces", air, ground, drop), objective.spawnTeam().color,
                objective.warning, objective::remaining, objective::warningActive);
    }

    private static int resolveHudIcon(String text) {
        if (text == null) return -1;
        String t = text.trim();
        if (t.equalsIgnoreCase("Airborne")) return 2;
        if (t.equalsIgnoreCase("Raid")) return -1;
        return -1;
    }
}

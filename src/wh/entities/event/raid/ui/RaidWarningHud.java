package wh.entities.event.raid.ui;

import arc.Core;
import arc.math.Mathf;
import arc.util.Time;
import mindustry.Vars;
import mindustry.game.Team;
import mindustry.gen.Sounds;
import wh.entities.event.raid.InvasionArrival;
import wh.entities.event.raid.RaidConfig;
import wh.entities.event.raid.RaidEventObjective;
import wh.entities.event.raid.WarpInvasion;
import wh.net.packet.WarnHUDPacket;

import static mindustry.Vars.state;
import static mindustry.Vars.tilesize;

public final class RaidWarningHud {
    private RaidWarningHud() {
    }

    public static void clientAlertHud(WarnHUDPacket packet) {
        String timerName = packet.name, text = packet.text;
        float time = packet.time, range = packet.range;
        float sx = packet.sourceX, sy = packet.sourceY, tx = packet.targetX, ty = packet.targetY;
        Team attacker = packet.teamID < 0 ? null : Team.get(packet.teamID);
        if (state == null || state.rules == null || !Float.isFinite(time) || !Float.isFinite(range)
                || !Float.isFinite(sx) || !Float.isFinite(sy) || !Float.isFinite(tx) || !Float.isFinite(ty)) return;

        String timerKey = timerName == null ? "" : timerName.trim();
        if (timerKey.isEmpty()) return;
        if (time < 0f) {
            RaidEventObjective objective = RaidEventObjective.find(timerKey);
            if (objective != null) objective.finish();
            return;
        }
        RaidEventObjective objective = RaidEventObjective.obtain(timerKey);
        objective.shell = RaidConfig.shellFromAlert(text);
        if ("SupplyDrop".equalsIgnoreCase(text) || "LostSupply".equalsIgnoreCase(text)) {
            objective.kind = RaidEventObjective.Kind.lostSupply;
        } else if ("Recon".equalsIgnoreCase(text)) {
            objective.kind = RaidEventObjective.Kind.recon;
        } else if ("AirStrike".equalsIgnoreCase(text)) {
            objective.kind = RaidEventObjective.Kind.airStrike;
        } else if ("Airborne".equalsIgnoreCase(text)) {
            objective.kind = RaidEventObjective.Kind.airborne;
        } else {
            objective.kind = objective.shell != null || "Bombardment".equalsIgnoreCase(text)
                    ? RaidEventObjective.Kind.bombardment : RaidEventObjective.Kind.raid;
        }

        float ticks = Math.max(1f, time * Time.toSeconds);
        objective.trigger(ticks);
        Team team = objective.kind == RaidEventObjective.Kind.lostSupply ? state.rules.defaultTeam
                : RaidTeamIcon.displayTeam(attacker == null ? state.rules.waveTeam : attacker);
        RaidIndicator indicator = objective.raidIndicator();
        if (indicator != null) {
            indicator.show(team, Math.max(0f, range) * tilesize, sx, sy, tx, ty);
            indicator.impactPoints = packet.impactPoints;
        }
        if (Vars.headless) return;

        var kind = switch (objective.kind) {
            case airStrike -> RaidWarningBanner.Kind.airStrike;
            case lostSupply -> RaidWarningBanner.Kind.lostSupply;
            case airborne -> RaidWarningBanner.Kind.airborne;
            case recon -> RaidWarningBanner.Kind.recon;
            default -> RaidWarningBanner.Kind.bombardment;
        };
        String heading = objective.shell == null ? Core.bundle.get("wh.raid.warning.title." + kind.name())
                : RaidConfig.shellTitle(objective.shell, ".hostile");
        String detailKey = switch (kind) {
            case airStrike -> range > 0f ? "wh.raid.warning.target.bombing" : "wh.raid.warning.target.airStrike";
            case lostSupply, recon -> "wh.raid.warning.target." + kind.name();
            default -> Vars.mobile ? "wh.raid.warning.target.mobile" : "wh.raid.warning.target";
        };
        String detail = Core.bundle.format(detailKey, (int) (tx / tilesize), (int) (ty / tilesize), Mathf.round(Math.max(0f, range)));
        if (packet.count > 0) {
            if (kind == RaidWarningBanner.Kind.airStrike) {
                var aircraft = Vars.content.unit(packet.aircraft);
                if (aircraft != null) detail += " · " + aircraft.localizedName + " ×" + packet.count;
            } else if (kind == RaidWarningBanner.Kind.bombardment) {
                detail += " · " + Core.bundle.format("wh.raid.warning.shell-count", packet.count);
            }
        }
        RaidWarningBanner.show(kind, team, heading, detail, ticks, objective::remaining, objective::qualified);
        Sounds.uiChat.play();
    }

    public static void invasion(WarpInvasion objective) {
        int air = 0, ground = 0, drop = 0, reinforcements = 0;
        for (int index = 0; index < objective.landingCount(); index++) {
            InvasionArrival arrival = objective.arrival(index);
            if (arrival == InvasionArrival.airWarp) air++;
            else if (arrival == InvasionArrival.groundDrop) drop++;
            else if (arrival == InvasionArrival.reinforcement) reinforcements++;
            else ground++;
        }
        String arrival = reinforcements > 0 ? "reinforcement" : air > 0 && ground == 0 && drop == 0 ? "airWarp" :
                ground > 0 && air == 0 && drop == 0 ? "groundWarp" : drop > 0 && air == 0 && ground == 0 ? "groundDrop" : "mixedInvasion";
        StringBuilder forces = new StringBuilder();
        if (reinforcements > 0) appendForce(forces, "reinforcement", reinforcements);
        if (air > 0) appendForce(forces, "air", air);
        if (ground > 0) appendForce(forces, "ground", ground);
        if (drop > 0) appendForce(forces, "drop", drop);
        boolean dropOnly = drop > 0 && air == 0 && ground == 0 && reinforcements == 0;
        var kind = reinforcements > 0 ? RaidWarningBanner.Kind.reinforcement :
                dropOnly ? RaidWarningBanner.Kind.airborne : RaidWarningBanner.Kind.invasion;
        RaidWarningBanner.show(kind,
                objective.spawnTeam(),
                Core.bundle.get("wh.raid.warning.title." + arrival),
                forces.toString(),
                objective.warning(), objective::remaining, objective::warningActive);
    }

    private static void appendForce(StringBuilder text, String kind, int count) {
        if (text.length() > 0) text.append(" / ");
        text.append(Core.bundle.get("wh.raid.marker." + kind)).append(" ×").append(count);
    }

}

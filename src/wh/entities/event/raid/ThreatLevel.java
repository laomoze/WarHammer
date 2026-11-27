package wh.entities.event.raid;

import arc.math.Mathf;
import mindustry.game.Team;

public final class ThreatLevel {
    private ThreatLevel() {
    }

    public static int getTeamThreat(Team team) {
        if (team == null) return 1;

        return level(InvasionThreat.sample(team).total);
    }

    static int level(float score) {
        return Float.isFinite(score) ? Mathf.clamp(1 + Mathf.floor(score / 10f), 1, 10) : 1;
    }

    public static float getThreatScale(Team team) {
        return Mathf.sqrt(getTeamThreat(team));
    }
}

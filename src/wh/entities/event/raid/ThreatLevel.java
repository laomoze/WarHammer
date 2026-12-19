package wh.entities.event.raid;

import arc.math.Mathf;
import mindustry.game.Team;

import static mindustry.Vars.state;

public final class ThreatLevel {
    private static final float campaignFullStrength = 70f;
    private static final int endlessReferenceWave = 40;

    private ThreatLevel() {
    }

    public static int getTeamThreat(Team team) {
        if (team == null) return 1;

        return level(InvasionThreat.sample(team).total);
    }

    static int campaignStrikeLevel(Team team) {
        float strength = Mathf.clamp(InvasionThreat.sample(team).total / campaignFullStrength);
        float waveProgress = 1f;
        if (state.rules.waves) {
            int lastWave = state.rules.winWave > 1 ? state.rules.winWave : endlessReferenceWave;
            waveProgress = Mathf.clamp((state.wave - 1f) / (lastWave - 1f));
        }
        return level(100f * strength * Mathf.lerp(0.8f, 1f, waveProgress));
    }

    static int level(float score) {
        return Float.isFinite(score) ? Mathf.clamp(1 + Mathf.floor(score / 10f), 1, 10) : 1;
    }

    public static float getThreatScale(Team team) {
        return Mathf.sqrt(getTeamThreat(team));
    }
}

package wh.entities.event.raid;

import arc.util.Time;
import mindustry.game.Team;
import mindustry.net.NetConnection;
import wh.net.WHCall;
import wh.net.packet.WarnHUDPacket;

import static mindustry.Vars.state;

abstract class RaidTask implements RaidEvent {
    protected final Team attacker;
    private final boolean hostile;
    private final String eventKey;
    private final String requestFlag;
    private final float warningSeconds;
    private final float strikeSeconds;
    private float elapsed;
    private boolean warningShown;
    private boolean strikeStarted;

    RaidTask(String key, float warning, float duration, String requestFlag) {
        this(key, warning, duration, requestFlag, true);
    }

    RaidTask(String key, float warning, float duration, String requestFlag, boolean hostile) {
        this.hostile = hostile;
        attacker = hostile ? state.rules.waveTeam : state.rules.defaultTeam;
        eventKey = key;
        this.requestFlag = requestFlag;
        warningSeconds = Math.max(0f, warning);
        strikeSeconds = Math.max(0.001f, duration);
    }

    abstract boolean plan();

    @Override
    public final boolean update() {
        if (shouldCancel()) {
            cancel();
            return true;
        }

        if (!warningShown) {
            WHCall.warnHudPacket(warningPacket(eventKey, warningSeconds));
            warningShown = true;
        }
        elapsed += Time.delta / Time.toSeconds;
        if (elapsed < warningSeconds) return false;

        if (!strikeStarted) {
            beginStrike();
            strikeStarted = true;
        }
        float strikeElapsed = Math.min(elapsed - warningSeconds, strikeSeconds);
        strike(strikeElapsed, strikeSeconds);
        if (!strikeComplete() && elapsed < warningSeconds + strikeSeconds) return false;

        clearWarning();
        if (!requestFlag.isEmpty()) {
            state.rules.objectiveFlags.remove(requestFlag);
        }
        return true;
    }

    @Override
    public final void cancel() {
        canceled();
        if (warningShown) clearWarning();
    }

    private boolean shouldCancel() {
        Team currentTeam = hostile ? state.rules.waveTeam : state.rules.defaultTeam;
        boolean invalidAttacker = attacker != currentTeam || (hostile && !RaidEvents.isEnemyTeam(attacker));
        boolean requestWithdrawn = !requestFlag.isEmpty() && !state.rules.objectiveFlags.contains(requestFlag);
        return invalidAttacker || requestWithdrawn;
    }

    private void clearWarning() {
        WHCall.warnHudPacket(eventKey, "", -1f, 0f, 0f, 0f, 0f, 0f);
    }

    void syncWarning(NetConnection connection) {
        float secondsLeft = warningSeconds - elapsed;
        if (warningShown && secondsLeft > 0f) {
            connection.send(warningPacket(eventKey, secondsLeft), true);
        }
    }

    protected abstract WarnHUDPacket warningPacket(String timerKey, float seconds);

    protected abstract void beginStrike();

    protected abstract void strike(float elapsed, float duration);

    protected boolean strikeComplete() {
        return false;
    }

    protected void canceled() {
    }
}

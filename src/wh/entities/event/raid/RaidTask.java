package wh.entities.event.raid;

import arc.util.Time;
import wh.net.WHCall;

import static mindustry.Vars.state;

abstract class RaidTask {
    private final String key;
    private final String requestFlag;
    private final float warning, duration;
    private float elapsed;
    private boolean warned, striking;

    RaidTask(String key, float warning, float duration, String requestFlag) {
        this.key = key;
        this.requestFlag = requestFlag;
        this.warning = Math.max(0f, warning);
        this.duration = Math.max(0.001f, duration);
    }

    final boolean update() {
        if (!requestFlag.isEmpty() && !state.rules.objectiveFlags.contains(requestFlag)) {
            if (warned) finishWarning();
            return true;
        }
        if (!warned) {
            showAlert(key, warning);
            warned = true;
        }
        elapsed += Time.delta / Time.toSeconds;
        if (elapsed < warning) return false;
        if (!striking) {
            showLabel();
            striking = true;
        }
        strike(Math.min(elapsed - warning, duration), duration);
        if (elapsed < warning + duration) return false;

        finishWarning();
        if (!requestFlag.isEmpty()) state.rules.objectiveFlags.remove(requestFlag);
        return true;
    }

    private void finishWarning() {
        WHCall.warnHudPacket(key, "", -1f, 0f, 0f, 0f, 0f, 0f);
    }

    protected abstract void showAlert(String timerKey, float seconds);

    protected abstract void showLabel();

    protected abstract void strike(float elapsed, float duration);
}

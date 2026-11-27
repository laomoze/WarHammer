package wh.entities.event.logic;

import mindustry.logic.LExecutor;
import mindustry.logic.LVar;
import wh.entities.event.raid.RaidEvents;

import static mindustry.Vars.state;

abstract class RaidLogicAdapter implements LExecutor.LInstruction {
    private final LVar flag, timer, alertTime, raidTime;
    private boolean oneShotSubmitted;

    RaidLogicAdapter(LVar flag, LVar timer, LVar alertTime, LVar raidTime) {
        this.flag = flag;
        this.timer = timer;
        this.alertTime = alertTime;
        this.raidTime = raidTime;
    }

    static boolean worldProcessor(LExecutor executor) {
        return RaidEvents.canRun() && executor.privileged && executor.build != null && executor.build.block.privileged && executor.build.isValid();
    }

    @Override
    public final void run(LExecutor executor) {
        if (!worldProcessor(executor)) return;
        String request = flagKey(flag);
        if (request.isEmpty() ? oneShotSubmitted : !state.rules.objectiveFlags.contains(request)) return;
        String key = key(timer);
        if (!RaidEvents.canRequest(key)) return;
        float warning = alertTime.numf(), duration = raidTime.numf();
        if (!Float.isFinite(warning) || !Float.isFinite(duration)) return;
        if (submit(key, warning, duration, request) && request.isEmpty()) oneShotSubmitted = true;
    }

    abstract boolean submit(String key, float warning, float duration, String request);

    static String flagKey(LVar value) {
        String flag = key(value);
        return flag.equalsIgnoreCase("null") || flag.equalsIgnoreCase("@null") ? "" : flag;
    }

    private static String key(LVar value) {
        if (value == null) return "";
        Object raw = value.obj();
        return raw instanceof String text ? text.trim() : value.name == null ? "" : value.name.trim();
    }
}

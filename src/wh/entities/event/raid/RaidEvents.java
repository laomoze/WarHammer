package wh.entities.event.raid;

import arc.struct.Seq;
import arc.util.Time;
import mindustry.game.Rules;
import mindustry.type.UnitType;
import wh.entities.event.objective.WarpInvasionObjective;

import static mindustry.Vars.net;
import static mindustry.Vars.state;

public final class RaidEvents {
    private static RaidTask active;
    private static Rules currentRules;

    private RaidEvents() {
    }

    public static boolean canRun() {
        return net != null && !net.client() && state != null && state.isPlaying() && !state.isEditor() &&
                !state.gameOver && !state.afterGameOver;
    }

    public static void reset() {
        active = null;
        currentRules = null;
        AutomaticWarpInvasion.reset();
    }

    public static void update() {
        if (!canRun()) return;
        syncWorld();
        if (active != null && active.update()) active = null;
        AutomaticWarpInvasion.update();
    }

    public static boolean automaticWarpAllowed() {
        return AutomaticWarpInvasion.allowed();
    }

    public static int automaticInvasionCapacity() {
        return AutomaticWarpInvasion.remainingCapacity();
    }

    /**
     * Revalidate an existing group without counting its own waiting warp entities twice.
     */
    public static int automaticInvasionCapacity(int ownReservedWarps) {
        return AutomaticWarpInvasion.remainingCapacity(Math.max(0, ownReservedWarps));
    }

    public static boolean requestWarp(UnitType unit, int count, float warningSeconds) {
        return WarpInvasionObjective.request(unit, count, warningSeconds * Time.toSeconds, false);
    }

    public static boolean requestInvasion(UnitType[] units, InvasionArrival[] arrivals, float warningSeconds) {
        return WarpInvasionObjective.request(units, arrivals, warningSeconds * Time.toSeconds, false);
    }

    public static boolean requestInvasion(UnitType unit, int count, InvasionArrival arrival, float warningSeconds) {
        if (unit == null || arrival == null || count <= 0 || count > 12) return false;
        UnitType[] units = new UnitType[count];
        InvasionArrival[] arrivals = new InvasionArrival[count];
        java.util.Arrays.fill(units, unit);
        java.util.Arrays.fill(arrivals, arrival);
        return requestInvasion(units, arrivals, warningSeconds);
    }

    public static boolean canRequest(String key) {
        return canRun() && key != null && !key.trim().isEmpty() && !busy();
    }

    public static boolean busy() {
        return state != null && ((currentRules == state.rules && active != null) || WarpInvasionObjective.active());
    }

    public static boolean requestBombardment(String key, float warning, float duration, float damage, float speed, int count, float inaccuracy) {
        return requestBombardment(key, warning, duration, damage, speed, count, inaccuracy, "");
    }

    public static boolean requestBombardment(String key, float warning, float duration, float damage, float speed, int count, float inaccuracy, String requestFlag) {
        if (!canStart(key, warning, duration, requestFlag) ||
                !Float.isFinite(damage) || !Float.isFinite(speed) || !Float.isFinite(inaccuracy) || (damage < 0f && damage != -1f) ||
                speed <= 0f || count <= 0 || count > 128 || inaccuracy < 0f) return false;
        syncWorld();
        Bombardment raid = new Bombardment(key.trim(), warning, duration, requestFlag, damage, speed, count, inaccuracy);
        if (!raid.plan()) return false;
        active = raid;
        return true;
    }

    public static boolean requestAirborne(String key, float warning, float duration, float count, float interval, Seq<UnitType[]> loadouts, float inaccuracy) {
        return requestAirborne(key, warning, duration, count, interval, loadouts, inaccuracy, "");
    }

    public static boolean requestAirborne(String key, float warning, float duration, float count, float interval, Seq<UnitType[]> loadouts, float inaccuracy, String requestFlag) {
        if (!canStart(key, warning, duration, requestFlag) || !Float.isFinite(count) || !Float.isFinite(interval) ||
                !Float.isFinite(inaccuracy) || count <= 0f || count > 128f || interval < 0f || inaccuracy < 0f ||
                loadouts == null || loadouts.isEmpty() || loadouts.contains(group -> group == null || group.length == 0 ||
                group.length > 4 || arc.util.Structs.contains(group, type -> type == null || type.flying || type.isBanned() ||
                !type.supportsEnv(state.rules.env)))) return false;
        syncWorld();
        active = new AirborneRaid(key.trim(), warning, duration, requestFlag, count, interval, loadouts, inaccuracy);
        return true;
    }

    private static boolean canStart(String key, float warning, float duration, String requestFlag) {
        return Float.isFinite(warning) && Float.isFinite(duration) && warning >= 0f && duration > 0f && canRequest(key) && requestFlag != null &&
                (requestFlag.isEmpty() || state.rules.objectiveFlags.contains(requestFlag));
    }

    private static void syncWorld() {
        if (currentRules == state.rules) return;
        reset();
        currentRules = state.rules;
    }
}

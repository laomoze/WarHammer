package wh.entities.event.raid;

import arc.Events;
import arc.struct.Seq;
import arc.util.Time;
import mindustry.content.Items;
import mindustry.game.EventType.GameOverEvent;
import mindustry.game.EventType.PlayerJoin;
import mindustry.game.EventType.ResetEvent;
import mindustry.game.EventType.SectorCaptureEvent;
import mindustry.game.Team;
import mindustry.gen.Call;
import mindustry.io.JsonIO;
import mindustry.io.SaveFileReader.CustomChunk;
import mindustry.io.SaveVersion;
import mindustry.type.ItemStack;
import mindustry.type.UnitType;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.Tiles;
import mindustry.world.blocks.storage.CoreBlock;
import mindustry.world.blocks.storage.StorageBlock;
import wh.content.WHBlocks;
import wh.entities.event.raid.ui.FadingRaidMarker;
import wh.entities.event.raid.ui.InvasionIndicator;
import wh.entities.event.raid.ui.RaidIndicator;
import wh.util.struct.SeqF;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Arrays;

import static mindustry.Vars.*;

public final class RaidEvents {
    public static final int maxInvasionUnits = RaidConfig.maxInvasionUnits;
    public static final int automaticUnitLimit = RaidConfig.automaticUnitLimit;
    private static final String invasionPacket = "wh-warp-invasion-state";
    private static RaidEvent active;
    private static Tiles currentTiles;

    private RaidEvents() {
    }

    public static boolean canRun() {
        return net != null && !net.client() && state != null && state.isPlaying() && !state.isEditor() &&
                !state.gameOver && !state.afterGameOver;
    }

    public static boolean isEnemyTeam(Team team) {
        return team != null && team != Team.derelict && team != state.rules.defaultTeam;
    }

    public static void load() {
        SaveVersion.addCustomChunk("wh-warp-invasion", new CustomChunk() {
            @Override
            public boolean shouldWrite() {
                return invasion() != null;
            }

            @Override
            public void write(DataOutput out) throws IOException {
                out.writeUTF(JsonIO.write(invasion()));
            }

            @Override
            public void read(DataInput in) throws IOException {
                syncWorld();
                setActive(JsonIO.read(WarpInvasion.class, in.readUTF()));
            }
        });
        Events.on(PlayerJoin.class, event -> {
            if (net.server() && active instanceof RaidTask task && currentTiles == world.tiles && event.player.con != null) {
                task.syncWarning(event.player.con);
            }
        });
        Events.on(ResetEvent.class, event -> reset());
        Events.on(GameOverEvent.class, event -> cancelActiveEvent());
        Events.on(SectorCaptureEvent.class, event -> {
            if (event.sector == state.getSector()) cancelActiveEvent();
        });
    }

    public static void loadClient() {
        if (netClient != null) netClient.addPacketHandler(invasionPacket, RaidEvents::receiveInvasion);
    }

    public static void reset() {
        active = null;
        currentTiles = null;
        CampaignEvents.reset();
    }

    public static void update() {
        if (net == null || state == null || !state.isPlaying() || state.isEditor()) return;
        syncWorld();
        if (!headless) {
            // 先更新全局标记，倒序遍历方便淡出完成时直接移除。
            for (int i = state.markers.worldMarkers.size - 1; i >= 0; i--) {
                if (state.markers.worldMarkers.get(i) instanceof FadingRaidMarker marker) marker.update();
            }
            for (var objective : state.rules.objectives.all) {
                if (!(objective instanceof RaidEventObjective raid)) continue;
                RaidIndicator marker = raid.raidIndicator();
                // 淡出的标记已经交给全局列表，避免在这里更新两次。
                if (marker != null && !marker.fadingOut()) marker.update();
            }
        }
        if (state.gameOver || state.afterGameOver) {
            cancelActiveEvent();
            return;
        }
        updateActiveEvent();
        if (!net.client()) CampaignEvents.update();
    }

    private static void cancelActiveEvent() {
        if (active == null) return;
        boolean warp = active instanceof WarpInvasion;
        active.cancel();
        if (net.server() && warp) Call.clientPacketReliable(invasionPacket, "canceled");
        setActive(null);
    }

    private static void updateActiveEvent() {
        RaidEvent running = active;
        // 客户端推进折跃预警，部署结果由主机发来。
        if (running == null || (net.client() && !(running instanceof WarpInvasion))) return;
        if (!running.update()) return;

        if (net.server() && running instanceof WarpInvasion warp) {
            Call.clientPacketReliable(invasionPacket, warp.succeeded() ? "deployed" : "canceled");
        }
        setActive(null);
    }

    public static WarpInvasion invasion() {
        if (state == null || world == null || currentTiles != world.tiles) return null;
        return active instanceof WarpInvasion warp ? warp : null;
    }

    static void beginInvasion(WarpInvasion task) {
        setActive(task);
        if (net.server()) Call.clientPacketReliable(invasionPacket, JsonIO.write(task));
    }

    private static void setActive(RaidEvent event) {
        active = event;
        if (!headless) InvasionIndicator.sync(event instanceof WarpInvasion);
    }

    private static void receiveInvasion(String message) {
        if (!net.client() || !state.isGame()) return;
        syncWorld();
        if (message.equals("deployed") || message.equals("canceled")) {
            WarpInvasion warp = invasion();
            if (warp == null) return;
            warp.finish(message.equals("deployed"));
            setActive(null);
        } else {
            setActive(JsonIO.read(WarpInvasion.class, message));
        }
    }

    public static boolean automaticWarpAllowed() {
        return CampaignEvents.allowed();
    }

    public static int automaticInvasionCapacity() {
        return CampaignEvents.remainingCapacity(0);
    }

    // 本批已占用的折跃名额要加回，避免重复扣除。
    public static int automaticInvasionCapacity(int ownReservedWarps) {
        return CampaignEvents.remainingCapacity(Math.max(0, ownReservedWarps));
    }

    public static boolean requestWarp(UnitType unit, int count, float warningSeconds) {
        return WarpInvasion.request(unit, count, warningSeconds * Time.toSeconds, false);
    }

    public static boolean requestInvasion(UnitType[] units, InvasionArrival[] arrivals, float warningSeconds) {
        return WarpInvasion.request(units, arrivals, warningSeconds * Time.toSeconds, false);
    }

    public static boolean requestInvasion(UnitType unit, int count, InvasionArrival arrival, float warningSeconds) {
        if (unit == null || arrival == null || count <= 0 || count > maxInvasionUnits) return false;
        UnitType[] units = new UnitType[count];
        InvasionArrival[] arrivals = new InvasionArrival[count];
        Arrays.fill(units, unit);
        Arrays.fill(arrivals, arrival);
        return requestInvasion(units, arrivals, warningSeconds);
    }

    public static boolean canRequest(String key) {
        return canRun() && key != null && !key.trim().isEmpty() && !busy();
    }

    public static boolean busy() {
        if (state == null || !state.isGame()) return false;
        syncWorld();
        return active != null;
    }

    public static boolean requestBombardment(String key, float warning, float duration, float damage, float speed, int count, float inaccuracy) {
        return requestBombardment(key, warning, duration, damage, speed, count, inaccuracy, "");
    }

    public static boolean requestBombardment(String key, float warning, float duration, float damage, float speed, int count, float inaccuracy, String requestFlag) {
        return requestBombardment(key, warning, duration, damage, speed, count, inaccuracy, requestFlag, RaidConfig.automaticShell);
    }

    public static boolean requestBombardment(String key, float warning, float duration, float damage, float speed, int count, float inaccuracy, String requestFlag, String shellName) {
        if (!canStart(key, warning, duration, requestFlag) ||
                !Float.isFinite(damage) || !Float.isFinite(speed) || !Float.isFinite(inaccuracy) || (damage < 0f && damage != -1f) ||
                speed <= 0f || count <= 0 || count > RaidConfig.maxBombardmentShots || inaccuracy < 0f) return false;
        RaidConfig.Shell shell = null;
        if (!RaidConfig.automaticShell.equalsIgnoreCase(shellName)) {
            shell = RaidConfig.bombardmentShell(shellName);
            if (shell == null) return false;
        }
        return start(new Bombardment(key.trim(), warning, duration, requestFlag, damage, speed, count, inaccuracy, shell));
    }

    public static boolean requestAirborne(String key, float warning, float duration, float count, float interval, Seq<UnitType[]> loadouts, float inaccuracy) {
        return requestAirborne(key, warning, duration, count, interval, loadouts, inaccuracy, "");
    }

    public static boolean requestAirborne(String key, float warning, float duration, float count, float interval, Seq<UnitType[]> loadouts, float inaccuracy, String requestFlag) {
        if (!canStart(key, warning, duration, requestFlag) || !Float.isFinite(count) || !Float.isFinite(interval) ||
                !Float.isFinite(inaccuracy) || count <= 0f || count > RaidConfig.maxAirbornePods ||
                interval < 0f || inaccuracy < 0f || !validAirborneLoadouts(loadouts)) return false;
        return start(new AirborneRaid(key.trim(), warning, duration, requestFlag, count, interval, loadouts, inaccuracy));
    }

    public static boolean requestAirStrike(String key, float warning, UnitType type, int count) {
        return requestAirStrike(key, warning, type, count, "");
    }

    public static boolean requestAirStrike(String key, float warning, UnitType type, int count, String requestFlag) {
        return requestAirStrike(key, warning, RaidConfig.defaultAirStrikeDuration, type, count, 1f, requestFlag);
    }

    public static boolean requestAirStrike(String key, float warning, float duration, UnitType type, int count,
                                           float damageScale, String requestFlag) {
        if (!canStart(key, warning, duration, requestFlag) || !Float.isFinite(damageScale) || damageScale < 0f
                || count < 1 || count > RaidConfig.maxStrikeAircraft || type == null ||
                !type.flying || type.isBanned() || !type.supportsEnv(state.rules.env)) return false;
        return start(new AirStrike(key.trim(), warning, duration, requestFlag, type, count, damageScale));
    }

    static boolean validAirborneLoadouts(Seq<UnitType[]> loadouts) {
        if (loadouts == null || loadouts.isEmpty()) return false;
        for (UnitType[] group : loadouts) {
            if (group == null || group.length == 0 || group.length > RaidConfig.airbornePodCapacity) return false;
            for (UnitType type : group) {
                if (type == null || type.flying || type.isBanned() || !type.supportsEnv(state.rules.env)) return false;
            }
        }
        return true;
    }

    /**
     * 在指定格坐标投放补给。
     */
    public static boolean requestLostSupply(String key, float warning, int x, int y) {
        return requestLostSupply(key, warning, x, y, "");
    }

    public static boolean requestLostSupply(String key, float warning, int x, int y, String requestFlag) {
        return requestLostSupply(key, warning, x, y, WHBlocks.armoredContainer, requestFlag);
    }

    public static boolean requestLostSupply(String key, float warning, int x, int y, Block box, String requestFlag) {
        return requestLostSupply(key, warning, x, y, box, requestFlag, ItemStack.empty);
    }

    /**
     * 货物留空时使用默认补给。
     */
    public static boolean requestLostSupply(String key, float warning, int x, int y, Block box, String requestFlag, ItemStack... items) {
        if (!Float.isFinite(warning) || warning < 0f || !canRequest(key) || state.rules.defaultTeam == null ||
                state.rules.defaultTeam == Team.derelict || requestFlag == null ||
                (!requestFlag.isEmpty() && !state.rules.objectiveFlags.contains(requestFlag)) ||
                !(box instanceof StorageBlock) || box instanceof CoreBlock || !box.hasItems || box.itemCapacity <= 0 ||
                items == null) return false;

        if (items.length == 0) items = ItemStack.with(Items.silicon, 120, Items.graphite, 100);
        SeqF<ItemStack> cargo = new SeqF<>(items.length);
        for (ItemStack stack : items) {
            if (stack == null || stack.item == null || stack.amount <= 0) return false;
            ItemStack same = cargo.find(other -> other.item == stack.item);
            if (same == null) cargo.add(new ItemStack(stack.item, stack.amount));
            else same.amount = (int) Math.min(Integer.MAX_VALUE, (long) same.amount + stack.amount);
        }
        Tile tile = world.tile(x, y);
        if (!start(new SupplyDrop(key.trim(), warning, tile, box, cargo.toArray(ItemStack.class)))) return false;
        // 补给不续档，接单即消费标记。
        if (!requestFlag.isEmpty()) state.rules.objectiveFlags.remove(requestFlag);
        return true;
    }

    private static boolean start(RaidTask task) {
        if (!task.plan()) return false;
        setActive(task);
        return true;
    }

    private static boolean canStart(String key, float warning, float duration, String requestFlag) {
        return Float.isFinite(warning) && Float.isFinite(duration) && warning >= 0f && duration > 0f && canRequest(key) &&
                isEnemyTeam(state.rules.waveTeam) && requestFlag != null &&
                (requestFlag.isEmpty() || state.rules.objectiveFlags.contains(requestFlag));
    }

    private static void syncWorld() {
        if (currentTiles == world.tiles) return;
        reset();
        currentTiles = world.tiles;
        setActive(null);
    }
}

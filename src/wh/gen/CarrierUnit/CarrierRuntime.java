package wh.gen.CarrierUnit;

import arc.Events;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.struct.*;
import arc.util.*;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.Vars;
import mindustry.ai.types.CommandAI;
import mindustry.content.Fx;
import mindustry.core.World;
import mindustry.entities.EntityGroup;
import mindustry.entities.UnitSorts;
import mindustry.entities.Units;
import mindustry.entities.units.WeaponMount;
import mindustry.game.EventType.PayloadDropEvent;
import mindustry.game.EventType.PickupEvent;
import mindustry.gen.*;
import mindustry.type.UnitType;
import mindustry.world.blocks.payloads.Payload;
import mindustry.world.blocks.payloads.UnitPayload;
import wh.entities.world.entities.CarrierUnitType;
import wh.gen.CarrierFighterUnit;
import wh.gen.CarrierUnit.UnitAI.CarrierBoundAIC;
import wh.gen.CarrierUnit.UnitAI.CarrierFighterAI;
import wh.gen.EntityRegister;
import wh.util.struct.IntSeqF;
import wh.util.struct.QueueF;
import wh.util.struct.SeqF;

public class CarrierRuntime extends CarrierUnit implements CarrierHostc{
    private static final String recoverPacket = "wh-carrier-recover";
    private static final float eps = 0.001f;
    private static final float targetRangeBase = 300f;
    private static final float targetRangeCarrierScale = 1.7f;
    private static final float mountRangeFloor = 60f;
    private static final float mountRangePadding = 240f;
    private static final float focusEnemyProbeRange = 40f;
    private static final float focusMinDistance = 28f;
    private static final int intervalClaimCleanup = 0;
    private static final int intervalDeckPrune = 1;

    public static class RunwayPayloadState{
        public boolean positioned;
        public final Vec2 current = new Vec2();
        public final Vec2 target = new Vec2();

        public void snap(){
            current.set(target);
        }

        public void update(float alpha) {
            float amount = Mathf.clamp(alpha, 0f, 1f);
            current.x = Mathf.lerpDelta(current.x, target.x, amount);
            current.y = Mathf.lerpDelta(current.y, target.y, amount);
        }
    }

    // deck 是甲板队列；airborne 只记在空飞机的 ID。
    // recoveryClaim 只记获准进场的飞机，其他飞机自行盘旋。
    public static class RunwayLane{
        public int runway;
        public final QueueF<UnitPayload> deck = new QueueF<>();
        public final IntSeqF airborne = new IntSeqF();
        public float launchReload = 0f;
        public float rearmReload = 0f;
        public int recoveryClaim = -1;
        public boolean launching = false;

        public RunwayLane(int runway){
            this.runway = runway;
        }
    }

    public boolean deckInitialized = false;
    public IntFloatMap sortieTimers = new IntFloatMap();
    public IntFloatMap deckRefitTimers = new IntFloatMap();
    public transient IntFloatMap deckHealTimers = new IntFloatMap();
    public transient RunwayLane[] lanes = new RunwayLane[0];
    // 无法分配机位的载荷仍保留在航母上。
    public transient SeqF<Payload> overflow = new SeqF<>();
    public transient ObjectMap<UnitPayload, RunwayPayloadState> payloadStates = new ObjectMap<>();
    public transient Interval runtimeIntervals = new Interval(2);
    public transient boolean deckDirty = true;
    private transient int deckPayloadCount;
    private transient boolean restoreAirborne;
    public transient boolean visualAnchorValid = false;
    public transient float visualAnchorX = 0f;
    public transient float visualAnchorY = 0f;
    public transient float visualAnchorRot = 0f;

    private final transient Vec2 runwayScratch = new Vec2();
    private final transient IntSeqF staleIdsScratch = new IntSeqF();
    private final transient IntSet uniqueIdsScratch = new IntSet();
    private final transient ObjectSet<UnitPayload> livePayloadsScratch = new ObjectSet<>();
    private transient long targetScanTick = -1;
    private transient Teamc scanTarget;

    public static void load() {
        if (Vars.netClient == null) return;
        Vars.netClient.addPacketHandler(recoverPacket, data -> {
            int id = Strings.parseInt(data, -1);
            if (id < 0) return;

            // 移除通知可能先于旧快照到达，即使没见过这架飞机也要记下旧 ID。
            Vars.netClient.addRemovedEntity(id);
            if (Groups.unit.getByID(id) instanceof CarrierFighterUnit fighter) {
                Units.unitDespawn(fighter);
            }
        });
    }

    protected boolean authoritative() {
        return !Vars.net.client();
    }

    @Override
    public int classId(){
        return EntityRegister.getId(getClass());
    }

    @Override
    public float mass() {
        return 114514;
    }

    @Override
    public void setType(UnitType type) {
        boolean typeChanged = this.type != type;
        super.setType(type);
        if (!typeChanged) return;
        deckInitialized = false;
        sortieTimers.clear();
        deckRefitTimers.clear();
        deckHealTimers.clear();
        resetTransientState();
        // 已在飞的战机仍属于这艘船，换机型后重新分配跑道。
        restoreAirborne = isAdded();
        if (authoritative()) {
            trimPayloadsToDeckCapacity();
        } else {
            deckDirty = true;
        }
    }

    @Override
    public void update(){
        super.update();

        CarrierUnitType ctype = carrierType();
        if(ctype == null) return;

        ensureLanes();
        updateVisualAnchor();
        if (authoritative()) {
            trimPayloadsToDeckCapacity();
            if (!deckInitialized) {
                initializeDeck(ctype);
                deckInitialized = true;
            }
        }
        ensureDeckQueuesSynced();

        if (authoritative()) {
            if (restoreAirborne) restoreAirborneFighters();
            updateAirborneState();
            updateDeckMaintenance(ctype);
            updateRearm(ctype);
            if (runtimeIntervals.get(intervalClaimCleanup, 12f)) {
                cleanupStaleRecoveryClaims();
            }
            updateRunwayLaunchState(ctype);
        }

        updatePayloadVisuals(ctype);
    }

    protected void resetTransientState() {
        deckHealTimers.clear();
        lanes = new RunwayLane[0];
        overflow.clear();
        payloadStates.clear();
        targetScanTick = -1;
        scanTarget = null;
        runtimeIntervals = new Interval(2);
        deckDirty = true;
        restoreAirborne = false;
        visualAnchorValid = false;
        visualAnchorX = 0f;
        visualAnchorY = 0f;
        visualAnchorRot = 0f;
        staleIdsScratch.clear();
        uniqueIdsScratch.clear();
        livePayloadsScratch.clear();
    }

    protected void ensureLanes() {
        int runways = runwayCount();
        if (lanes.length != runways) {
            RunwayLane[] rebuilt = new RunwayLane[runways];
            for (int i = 0; i < runways; i++) {
                rebuilt[i] = i < lanes.length && lanes[i] != null ? lanes[i] : new RunwayLane(i);
                rebuilt[i].runway = i;
            }
            lanes = rebuilt;
            deckDirty = true;
        }
    }

    protected RunwayLane laneForRunway(int runway) {
        ensureLanes();
        return lanes[clampRunway(runway)];
    }

    protected void initializeDeck(CarrierUnitType ctype) {
        ensureDeckQueuesSynced();
        if (!payloads.isEmpty() || !ctype.hasAnyFighterType()) return;

        for (int runway = 0; runway < runwayCount(); runway++) {
            for (int i = 0; i < runwayCapacity(runway); i++) {
                createDeckFighter(ctype, runway, false);
            }
        }
    }

    @Override
    public void addPayload(Payload payload) {
        super.addPayload(payload);
        deckDirty = true;
    }

    @Override
    public void payloads(Seq<Payload> payloads) {
        super.payloads(payloads);
        deckDirty = true;
    }

    protected void ensureDeckQueuesSynced() {
        ensureLanes();
        // 死亡载荷和逻辑弹出的载荷都可能绕过甲板队列。
        if (deckDirty || deckPayloadCount != payloads.size) rebuildRunwayDecksFromPayloadStorage();
    }

    protected void rebuildRunwayDecksFromPayloadStorage() {
        ensureLanes();
        overflow.clear();
        for (RunwayLane lane : lanes) {
            lane.deck.clear();
        }

        livePayloadsScratch.clear();
        for(Payload payload : payloads) {
            if (payload instanceof UnitPayload up && up.unit != null) {
                int runway = chooseRunwayForPayloadFighter(up.unit);
                if (runway >= 0) {
                    bindFighter(up.unit, runway);
                    lanes[runway].deck.addLast(up);
                    livePayloadsScratch.add(up);
                    continue;
                }
            }
            overflow.add(payload);
        }
        var states = payloadStates.entries();
        while (states.hasNext()) {
            if (!livePayloadsScratch.contains(states.next().key)) states.remove();
        }
        deckPayloadCount = payloads.size;
        deckDirty = false;
    }

    protected int chooseRunwayForPayloadFighter(Unit fighter) {
        int runway = ownsFighter(fighter) ? fighterRunway(fighter) : 0;
        if (lanes[runway].deck.size < runwayCapacity(runway)) {
            return runway;
        }
        for (int i = 0; i < lanes.length; i++) {
            if (lanes[i].deck.size < runwayCapacity(i)) return i;
        }
        return -1;
    }

    protected void syncPayloadStorageFromRunwayDecks() {
        if (!authoritative()) return;
        payloads.clear();
        for (RunwayLane lane : lanes) {
            for (UnitPayload payload : lane.deck) {
                payloads.add(payload);
            }
        }
        payloads.addAll(overflow);
        deckPayloadCount = payloads.size;
        deckDirty = false;
        trimPayloadsToDeckCapacity();
    }

    protected void trimPayloadsToDeckCapacity() {
        if (!authoritative()) return;
        while (payloads.size > deckSlotCount() && !payloads.isEmpty()) {
            Payload removed = payloads.pop();
            removePayloadFromDeckCollections(removed);
            if (removed instanceof UnitPayload up) {
                payloadStates.remove(up);
                if (up.unit != null) {
                    deckRefitTimers.remove(up.unit.id, 0f);
                    deckHealTimers.remove(up.unit.id, 0f);
                }
            }
            removed.remove();
            deckDirty = true;
        }
    }

    protected void removePayloadFromDeckCollections(Payload payload) {
        overflow.remove(payload, true);
        if (payload instanceof UnitPayload up) {
            for (RunwayLane lane : lanes) {
                lane.deck.remove(up, true);
            }
        }
    }

    protected void bindFighter(Unit fighter, int runway) {
        if (fighter == null) return;

        int r = clampRunway(runway);
        fighter.team = team;
        if (!(fighter.controller() instanceof CarrierBoundAIC)) {
            fighter.controller(new CarrierFighterAI());
        }
        if (fighter.controller() instanceof CarrierBoundAIC ai) ai.setCarrier(id, r);
    }

    protected void clearFighterBinding(Unit fighter) {
        if (fighter instanceof CarrierFighterUnit data) {
            data.flight.clear();
        } else if (fighter.controller() instanceof CarrierFighterAI ai) {
            ai.clearCarrier();
        } else if (fighter.controller() instanceof CarrierBoundAIC ai) {
            ai.setCarrier(-1, 0);
        }
    }

    @Override
    public boolean ownsFighter(Unit fighter) {
        if (fighter == null) return false;
        if (fighter instanceof CarrierFighterUnit data) {
            return data.flight.carrierId == id;
        }
        return fighter.controller() instanceof CarrierFighterAI ai && ai.carrierId() == id;
    }

    @Override
    public int fighterRunway(Unit fighter) {
        if (fighter instanceof CarrierFighterUnit data && data.flight.carrierId == id) {
            return clampRunway(data.flight.runway);
        }
        if (fighter.controller() instanceof CarrierFighterAI ai && ai.carrierId() == id) {
            return clampRunway(ai.runwayIndex());
        }
        return 0;
    }

    @Override
    public float fighterSortieTime(Unit fighter) {
        return fighter == null ? 0f : sortieTimers.get(fighter.id, 0f);
    }

    public int storedFighterCountInRunway(int runway) {
        ensureDeckQueuesSynced();
        return laneForRunway(runway).deck.size;
    }

    public int assignedFighterCountInRunway(int runway) {
        RunwayLane lane = laneForRunway(runway);
        return lane.deck.size + lane.airborne.size;
    }

    @Override
    public void deckSlotWorld(int runway, int localSlot, Vec2 out){
        if (out == null) return;

        CarrierUnitType ctype = carrierType();
        if (ctype == null) {
            out.set(x, y);
            return;
        }

        if (ctype.runways.any()) {
            int resolvedRunway = clampRunway(runway);
            int resolvedLocal = Mathf.clamp(localSlot, 0, Math.max(runwayCapacity(resolvedRunway) - 1, 0));
            runwayFrontPoint(resolvedRunway, out);
            float spacing = ctype.runwaySlotSpacing(resolvedRunway);
            Vec2 forward = runwayForwardVector(resolvedRunway, runwayScratch);
            out.sub(forward.x * resolvedLocal * spacing, forward.y * resolvedLocal * spacing);
            return;
        }

        out.set(x, y);
    }

    @Override
    public int deckRunwayForPayload(Payload payload) {
        ensureDeckQueuesSynced();
        if (!(payload instanceof UnitPayload up)) return -1;
        for (RunwayLane lane : lanes) {
            if (lane.deck.contains(up, true)) return lane.runway;
        }
        return -1;
    }

    @Override
    public int deckLocalSlotForPayload(Payload payload) {
        int runway = deckRunwayForPayload(payload);
        return runway < 0 ? -1 : lanes[runway].deck.indexOf((UnitPayload) payload, true);
    }

    @Override
    public void deckSlotWorldVisual(Payload payload, int runway, int localSlot, Vec2 out) {
        if (out == null) return;

        if (runway < 0 || localSlot < 0) {
            out.set(x, y);
            return;
        }

        RunwayPayloadState state = payload instanceof UnitPayload up ? payloadStates.get(up) : null;
        if (state != null) {
            out.set(state.current);
        } else {
            deckSlotWorld(runway, localSlot, out);
        }
    }

    @Override
    public float deckRefitRemaining(int fighterId) {
        return fighterId < 0 ? 0f : Math.abs(deckRefitTimers.get(fighterId, 0f));
    }

    @Override
    public boolean deckRefitShowsConstruct(int fighterId) {
        return fighterId >= 0 && deckRefitTimers.get(fighterId, 0f) > eps;
    }

    @Override
    public void runwayFrontPoint(int runway, Vec2 out) {
        if (out == null) return;

        CarrierUnitType ctype = carrierType();
        if(ctype == null){
            out.set(this);
            return;
        }

        if(ctype.runways.any()){
            CarrierUnitType.Runway def = ctype.runways.get(clampRunway(runway));
            float rot = rotation - 90f;
            out.set(Angles.trnsx(rot, def.x, def.y) + x, Angles.trnsy(rot, def.x, def.y) + y);
            return;
        }

        deckSlotWorld(runway, 0, out);
    }

    public void runwayBackPoint(int runway, Vec2 out) {
        if (out == null) return;
        runwayFrontPoint(runway, out);
        Vec2 forward = runwayForwardVector(runway, runwayScratch);
        out.sub(forward.x * runwayDeckDepth(runway), forward.y * runwayDeckDepth(runway));
    }

    public float runwayDeckDepth(int runway){
        CarrierUnitType ctype = carrierType();
        if (ctype == null) return 0f;
        return Math.max(runwayCapacity(runway) - 1, 0) * ctype.runwaySlotSpacing(runway);
    }

    public Vec2 runwayForwardVector(int runway, Vec2 out){
        if(out == null) out = Tmp.v1;

        CarrierUnitType ctype = carrierType();
        if(ctype != null && ctype.runways.any()){
            CarrierUnitType.Runway def = ctype.runways.get(clampRunway(runway));
            float baseRot = rotation - 90f;
            float angle = Float.isNaN(def.angle) ? baseRot : baseRot + def.angle;
            out.set(Angles.trnsx(angle, 0f, 1f), Angles.trnsy(angle, 0f, 1f));
        }else{
            out.trns(rotation - 90f, 1f);
        }

        if(out.len2() < 0.001f) {
            out.set(0f, 1f);
        }
        return out.nor();
    }

    @Override
    public void launchExitPoint(int runway, Vec2 out) {
        if (out == null) return;
        runwayFrontPoint(runway, out);
        Vec2 forward = runwayForwardVector(runway, runwayScratch);
        float offset = Math.max(carrierType() == null ? 0f : carrierType().runwayLaunchOffset(runway), 0f);
        out.add(forward.x * offset, forward.y * offset);
    }

    @Override
    public void recoveryPoint(int runway, Vec2 out) {
        if (out == null) return;

        CarrierUnitType ctype = carrierType();
        if (ctype == null) {
            out.set(this);
            return;
        }

        deckSlotWorld(runway, Math.max(runwayCapacity(runway) - 1, 0), out);
        Vec2 forward = runwayForwardVector(runway, runwayScratch);
        out.sub(forward.x * Math.abs(ctype.runwayRecoverOffset(runway)), forward.y * Math.abs(ctype.runwayRecoverOffset(runway)));
        if(invalidLaunchPoint(out)) {
            runwayBackPoint(runway, out);
        }
        if (invalidLaunchPoint(out)){
            out.set(x, y);
        }
    }

    public void recoveryReversePoint(int runway, Vec2 out) {
        recoveryReversePoint(runway, 0f, out);
    }

    public Vec2 recoveryReversePoint(int runway, float distance, Vec2 out){
        if(out == null) out = Tmp.v1;

        recoveryPoint(runway, Tmp.v1);
        runwayFrontPoint(runway, Tmp.v2);
        if (invalidLaunchPoint(Tmp.v1)) return out.set(x, y);

        float len = Math.max(distance, 0f);
        if(len <= 0.001f){
            CarrierUnitType ctype = carrierType();
            len = ctype == null ? 48f : Math.max(48f, Math.max(ctype.landingApproachRadius * 2.35f, ctype.recoverRadius * 2.7f));
        }

        Tmp.v3.set(Tmp.v1).sub(Tmp.v2);
        if (Tmp.v3.len2() < 0.0001f){
            runwayForwardVector(runway, Tmp.v3).scl(-1f);
        } else {
            Tmp.v3.nor();
        }
        return out.set(Tmp.v1.x + Tmp.v3.x * len, Tmp.v1.y + Tmp.v3.y * len);
    }

    @Override
    public void runwayQueueInsertPoint(int runway, Vec2 out) {
        CarrierUnitType ctype = carrierType();
        float distance = ctype == null ? 48f : Math.max(
                ctype.runwaySlotSpacing(runway) * 1.5f,
                Math.max(ctype.landingApproachRadius * 1.75f, ctype.recoverRadius * 2.1f)
        );
        recoveryReversePoint(runway, distance, out);
    }

    protected float commandTargetCheckRange(@Nullable CarrierUnitType ctype) {
        return ctype == null ? Math.max(type.range, targetRangeBase) : Math.max(type.range, ctype.maxFighterDistance * targetRangeCarrierScale);
    }

    protected float mountTargetCheckRange(@Nullable CarrierUnitType ctype) {
        return ctype == null ? (Math.max(type.range, mountRangeFloor) + mountRangePadding) : Math.max(type.range, ctype.maxFighterDistance * targetRangeCarrierScale);
    }

    protected float bestTargetScanRange(@Nullable CarrierUnitType ctype) {
        return ctype == null ? Math.max(type.range, targetRangeBase) : Math.max(type.range, ctype.maxFighterDistance);
    }

    protected @Nullable Teamc commandAttackTarget(float checkRange) {
        if (!(controller() instanceof CommandAI ai)) return null;
        Teamc target = ai.attackTarget;
        return Units.invalidateTarget(target, this, checkRange) ? null : target;
    }

    protected @Nullable Teamc mountAttackTarget(float checkRange) {
        if (mounts == null) return null;
        for (WeaponMount mount : mounts) {
            Teamc target = mount.target;
            if (!Units.invalidateTarget(target, this, checkRange)) return target;
        }
        return null;
    }

    /**
     * 同一帧的舰载机共用航母的主动索敌结果，手动指令仍优先。
     */
    protected @Nullable Teamc bestTargetInRange() {
        float range = bestTargetScanRange(carrierType());
        if (targetScanTick != Vars.state.updateId) {
            targetScanTick = Vars.state.updateId;
            scanTarget = Units.bestTarget(team, x, y, range, u -> u.checkTarget(true, true), b -> true, UnitSorts.weakest);
        }
        return scanTarget;
    }

    protected @Nullable Teamc focusEnemyNearCommandPos(CommandAI ai) {
        if (ai.targetPos == null || !Float.isFinite(ai.targetPos.x) || !Float.isFinite(ai.targetPos.y)) return null;
        float minFocus = Math.max(hitSize * 0.8f, focusMinDistance);
        if (ai.targetPos.within(x, y, minFocus)) return null;

        Teamc pointEnemy = Units.bestEnemy(team, ai.targetPos.x, ai.targetPos.y, focusEnemyProbeRange, u -> u.checkTarget(true, true), UnitSorts.weakest);
        if (pointEnemy != null) return pointEnemy;

        Building tile = Vars.world == null ? null : Vars.world.buildWorld(ai.targetPos.x, ai.targetPos.y);
        return tile != null && tile.team != team && tile.isValid() ? tile : null;
    }

    @Override
    public @Nullable Teamc lockedTarget(){
        CarrierUnitType ctype = carrierType();
        Teamc attack = commandAttackTarget(commandTargetCheckRange(ctype));
        if (attack != null) return attack;

        Teamc mount = mountAttackTarget(mountTargetCheckRange(ctype));
        if (mount != null) return mount;

        return bestTargetInRange();
    }

    @Override
    public boolean focusPosition(Vec2 out){
        if(out == null) return false;

        CarrierUnitType ctype = carrierType();
        float focusRange = commandTargetCheckRange(ctype);
        if(controller() instanceof CommandAI ai){
            Teamc attack = ai.attackTarget;
            if (!Units.invalidateTarget(attack, this, focusRange)) {
                out.set(attack);
                return true;
            }

            Teamc pointEnemy = focusEnemyNearCommandPos(ai);
            if (pointEnemy != null) {
                out.set(pointEnemy);
                return true;
            }
        }

        Teamc mount = mountAttackTarget(focusRange);
        if (mount != null) {
            out.set(mount);
            return true;
        }

        Teamc scan = bestTargetInRange();
        if (scan != null) {
            out.set(scan);
            return true;
        }
        return false;
    }

    @Override
    public boolean shouldRecallFighter(Unit fighter){
        CarrierUnitType ctype = carrierType();
        if(ctype == null || fighter == null) return true;
        if (ctype.sortieDuration > 0f && fighterSortieTime(fighter) >= ctype.sortieDuration) return true;
        if (fighter.healthf() <= Mathf.clamp(ctype.recallHealthf, 0f, 1f)) return true;
        return false;
    }

    protected boolean canRunwayRecoverToDeck(int runway) {
        return payloads.size < deckSlotCount() && storedFighterCountInRunway(runway) < runwayCapacity(runway);
    }

    @Override
    public void releaseRecoveryClaim(Unit fighter) {
        if (fighter == null) return;
        for (RunwayLane lane : lanes) {
            if (lane.recoveryClaim == fighter.id) {
                lane.recoveryClaim = -1;
            }
        }
    }

    protected void cleanupStaleRecoveryClaims() {
        CarrierUnitType ctype = carrierType();
        if(ctype == null) return;
        if (!ctype.oneByOneRecovery) {
            for (RunwayLane lane : lanes) lane.recoveryClaim = -1;
            return;
        }

        for (RunwayLane lane : lanes) {
            int claim = lane.recoveryClaim;
            if(claim < 0) continue;

            Unit fighter = Groups.unit.getByID(claim);
            if (fighter == null || fighter.dead() || !ownsFighter(fighter) || isFighterStoredOnDeck(claim) || fighterRunway(fighter) != lane.runway) {
                lane.recoveryClaim = -1;
                continue;
            }
            if (!(fighter.controller() instanceof CarrierBoundAIC ai) || (!ai.isReturning() && !ai.isLanding())) {
                lane.recoveryClaim = -1;
                continue;
            }

            runwayQueueInsertPoint(lane.runway, Tmp.v1);
            float radius = Math.max(ctype.recoverRadius * 4f, ctype.landingApproachRadius * 3f);
            // 飞机飞离等待区后也要释放许可，以免堵住跑道。
            if (!fighter.within(Tmp.v1, radius)) {
                lane.recoveryClaim = -1;
            }
        }
    }

    @Override
    public boolean allowRecoveryApproach(Unit fighter) {
        if (!authoritative() || fighter == null || fighter.dead()) return false;
        CarrierUnitType ctype = carrierType();
        if (ctype == null || !ownsFighter(fighter)) return false;

        int runway = fighterRunway(fighter);
        if (!canRunwayRecoverToDeck(runway)) return false;
        if (!ctype.oneByOneRecovery) return true;

        cleanupStaleRecoveryClaims();
        RunwayLane lane = laneForRunway(runway);
        if (lane.recoveryClaim < 0 || lane.recoveryClaim == fighter.id) {
            lane.recoveryClaim = fighter.id;
            return true;
        }
        return false;
    }

    protected float recoveryTouchdownRadius(Unit fighter, CarrierUnitType ctype, int runway) {
        if (fighter == null || ctype == null) return 0f;
        return Math.max(3.5f, Math.max(ctype.runwaySlotSpacing(runway) * 0.18f, fighter.hitSize * 0.4f));
    }

    protected boolean isNearRecoveryTouchdown(Unit fighter, int runway, float radius) {
        if (fighter == null) return false;
        recoveryPoint(runway, Tmp.v4);
        return !invalidLaunchPoint(Tmp.v4) && fighter.within(Tmp.v4.x, Tmp.v4.y, radius);
    }

    @Override
    public boolean tryRecoverFighter(Unit fighter) {
        if (!authoritative() || fighter == null || !fighter.isValid() || fighter.dead()) return false;
        CarrierUnitType ctype = carrierType();
        if (ctype == null || !ownsFighter(fighter)) return false;

        int runway = fighterRunway(fighter);
        if (!canRunwayRecoverToDeck(runway)) return false;
        if (!isNearRecoveryTouchdown(fighter, runway, recoveryTouchdownRadius(fighter, ctype, runway))) return false;
        if (fighter.controller() instanceof CarrierBoundAIC ai && !ai.canRecoverNow()) return false;

        recoverFighterToDeck(fighter, runway);
        return true;
    }

    protected void recoverFighterToDeck(Unit fighter, int runway) {
        if (fighter.isAdded()) {
            fighter.team.data().updateCount(fighter.type, 1);
        }
        fighter.vel.setZero();
        if (fighter.trail != null) {
            fighter.trail.clear();
        }
        if (Vars.net.server()) {
            // 甲板由原版载荷快照同步。这里只通知客户端删掉旧 ID，重新起飞时会换 ID。
            Call.clientPacketReliable(recoverPacket, Integer.toString(fighter.id));
            Units.unitDespawn(fighter);
        } else {
            fighter.remove();
        }
        bindFighter(fighter, runway);
        sortieTimers.remove(fighter.id, 0f);
        deckHealTimers.remove(fighter.id, 0f);

        float refit = Math.max(carrierType() == null ? 0f : carrierType().recoverRefitTime, 0f);
        if (refit > eps) {
            deckRefitTimers.put(fighter.id, -refit);
        } else {
            deckRefitTimers.remove(fighter.id, 0f);
        }

        removeAirborneFighter(fighter.id);

        UnitPayload payload = new UnitPayload(fighter);
        laneForRunway(runway).deck.addLast(payload);
        seedPayloadVisualPosition(payload, runway, true);
        syncPayloadStorageFromRunwayDecks();

        Fx.unitPickup.at(fighter);
        Events.fire(new PickupEvent(this, fighter));
    }

    protected void updateAirborneState() {
        for (RunwayLane lane : lanes) {
            uniqueIdsScratch.clear();
            for (int i = lane.airborne.size - 1; i >= 0; i--) {
                int fighterId = lane.airborne.get(i);
                if (uniqueIdsScratch.contains(fighterId)) {
                    lane.airborne.removeIndex(i);
                    continue;
                }
                uniqueIdsScratch.add(fighterId);

                Unit fighter = Groups.unit.getByID(fighterId);
                if (fighter == null || fighter.dead() || isFighterStoredOnDeck(fighterId) || !ownsFighter(fighter)) {
                    lane.airborne.removeIndex(i);
                    sortieTimers.remove(fighterId, 0f);
                    continue;
                }

                int runway = fighterRunway(fighter);
                if (runway != lane.runway) {
                    lane.airborne.removeIndex(i);
                    addAirborneFighter(runway, fighterId);
                    continue;
                }

                if (fighter.team != team || !(fighter.controller() instanceof CarrierBoundAIC) ||
                        (fighter instanceof CarrierFighterUnit data && data.flight.runway != runway))
                    bindFighter(fighter, runway);
                sortieTimers.put(fighterId, sortieTimers.get(fighterId, 0f) + Time.delta);
            }
        }
    }

    private void restoreAirborneFighters() {
        restoreAirborne = false;
        // 兼容旧档里缺少跑道名单的战机。平时起飞和卸载时直接登记。
        for (Unit fighter : Groups.unit) {
            if (fighter != this) registerAirborneFighter(fighter);
        }
    }

    public void registerAirborneFighter(Unit fighter) {
        if (!authoritative() || !fighter.isAdded() || fighter.dead() || !ownsFighter(fighter)) return;
        addAirborneFighter(fighterRunway(fighter), fighter.id);
    }

    private void removeAirborneFighter(int fighterId) {
        for (RunwayLane lane : lanes) {
            if (lane.recoveryClaim == fighterId) lane.recoveryClaim = -1;
            for (int i = lane.airborne.size - 1; i >= 0; i--) {
                if (lane.airborne.get(i) == fighterId) lane.airborne.removeIndex(i);
            }
        }
    }

    protected void addAirborneFighter(int runway, int fighterId) {
        RunwayLane lane = laneForRunway(runway);
        if (!lane.airborne.contains(fighterId)) lane.airborne.add(fighterId);
    }

    protected boolean isFighterStoredOnDeck(int fighterId) {
        if (fighterId < 0) return false;
        for (Payload payload : payloads) {
            if (payload instanceof UnitPayload up && up.unit != null && up.unit.id == fighterId) {
                return true;
            }
        }
        return false;
    }

    protected void updateDeckMaintenance(CarrierUnitType ctype){
        IntSet live = uniqueIdsScratch;
        live.clear();

        boolean allowHeal = ctype.recoverHealFraction > 0.0001f;
        float healInterval = allowHeal ? Math.max(ctype.recoverHealInterval, 1f) : 1f;
        float healFraction = allowHeal ? Mathf.clamp(ctype.recoverHealFraction, 0f, 1f) : 0f;

        for(Payload payload : payloads){
            if(!(payload instanceof UnitPayload up) || up.unit == null) continue;
            Unit fighter = up.unit;
            live.add(fighter.id);

            float refit = Math.abs(deckRefitTimers.get(fighter.id, 0f));
            if (refit > eps) {
                float next = Math.max(0f, refit - Time.delta);
                float sign = deckRefitTimers.get(fighter.id, 0f) >= 0f ? 1f : -1f;
                if (next <= eps) {
                    deckRefitTimers.remove(fighter.id, 0f);
                } else {
                    deckRefitTimers.put(fighter.id, sign * next);
                }
            }

            if (!allowHeal || fighter.health >= fighter.maxHealth - eps || Math.abs(deckRefitTimers.get(fighter.id, 0f)) > eps) {
                deckHealTimers.remove(fighter.id, 0f);
                continue;
            }

            float timer = deckHealTimers.get(fighter.id, healInterval) - Time.delta;
            if (timer <= 0f) {
                fighter.heal(Math.max(fighter.maxHealth * healFraction, 1f));
                timer = healInterval;
            }
            deckHealTimers.put(fighter.id, timer);
        }

        if (runtimeIntervals.get(intervalDeckPrune, 25f)) {
            pruneTimerEntries(deckRefitTimers, live);
            pruneTimerEntries(deckHealTimers, live);
        }
    }

    protected void pruneTimerEntries(IntFloatMap map, IntSet live) {
        staleIdsScratch.clear();
        for (IntFloatMap.Entry entry : map) {
            if (!live.contains(entry.key)) {
                staleIdsScratch.add(entry.key);
            }
        }
        for (int i = 0; i < staleIdsScratch.size; i++) {
            map.remove(staleIdsScratch.get(i), 0f);
        }
    }

    protected void updateRearm(CarrierUnitType ctype) {
        for (int runway = 0; runway < runwayCount(); runway++) {
            RunwayLane lane = laneForRunway(runway);
            lane.rearmReload = Math.max(lane.rearmReload - Time.delta, 0f);
            if (lane.airborne.size > 0) continue;
            if (lane.deck.size >= runwayCapacity(runway)) continue;
            if (payloads.size >= deckSlotCount()) continue;
            if (lane.rearmReload > eps) continue;
            if (createDeckFighter(ctype, runway, true)) {
                lane.rearmReload = Math.max(ctype.rearmInterval, 1f);
            }
        }
    }

    protected boolean createDeckFighter(CarrierUnitType ctype, int runway, boolean construct) {
        if (!authoritative()) return false;
        int r = clampRunway(runway);
        UnitType fighterType = ctype.runwayFighterType(r);
        if (fighterType == null) return false;
        if (storedFighterCountInRunway(r) >= runwayCapacity(r) || payloads.size >= deckSlotCount()) return false;

        Unit fighter = fighterType.create(team);
        fighter.team.data().updateCount(fighter.type, 1);
        bindFighter(fighter, r);

        float refit = construct ? Math.max(ctype.recoverRefitTime, 0f) : 0f;
        if (refit > eps) {
            deckRefitTimers.put(fighter.id, refit);
        } else {
            deckRefitTimers.remove(fighter.id, 0f);
        }
        deckHealTimers.remove(fighter.id, 0f);

        UnitPayload payload = new UnitPayload(fighter);
        laneForRunway(r).deck.addLast(payload);
        seedPayloadVisualPosition(payload, r, construct);
        syncPayloadStorageFromRunwayDecks();
        return true;
    }

    protected void seedPayloadVisualPosition(UnitPayload payload, int runway, boolean construct) {
        if (payload == null) return;
        RunwayPayloadState state = payloadStates.get(payload, RunwayPayloadState::new);
        state.positioned = true;
        Vec2 start = state.current;
        if (construct) {
            recoveryPoint(runway, start);
        } else {
            deckSlotWorld(runway, laneForRunway(runway).deck.size - 1, start);
        }
        if (invalidLaunchPoint(start)) {
            runwayQueueInsertPoint(runway, start);
        }
        if (invalidLaunchPoint(start)) {
            start.set(x, y);
        }
    }

    protected void updateRunwayLaunchState(CarrierUnitType ctype) {
        for(int runway = 0; runway < runwayCount(); runway++){
            RunwayLane lane = laneForRunway(runway);
            lane.launchReload = Math.max(lane.launchReload - Time.delta, 0f);

            if (!lane.launching) {
                lane.launching = lane.deck.size >= runwayCapacity(runway) && runwayStoredFightersReady(runway);
            }
            if (!lane.launching) continue;
            if (lane.deck.isEmpty()) {
                lane.launching = false;
                lane.launchReload = 0f;
                continue;
            }
            if (runwayLaunchBlocked(runway) || lane.launchReload > eps) continue;

            UnitPayload payload = frontPayloadInRunway(runway);
            if (payload == null) {
                lane.launching = false;
                continue;
            }
            if (!launchStateReady(payload, runway, ctype)) continue;

            int localSlot = lane.deck.indexOf(payload, true);
            if (launchFighter(payload, runway, localSlot, ctype)) {
                removeLaunchedPayload(runway, payload);
                lane.launching = !lane.deck.isEmpty();
                lane.launchReload = lane.launching ? Math.max(ctype.launchInterval, 1f) : 0f;
            }
        }
    }

    protected boolean runwayStoredFightersReady(int runway) {
        CarrierUnitType ctype = carrierType();
        if (ctype == null) return false;
        if (laneForRunway(runway).deck.size < runwayCapacity(runway)) return false;

        for (UnitPayload payload : laneForRunway(runway).deck) {
            if (payload == null || payload.unit == null) return false;
            if (Math.abs(deckRefitTimers.get(payload.unit.id, 0f)) > eps) return false;
            if (ctype.launchRequireFullHealth && payload.unit.health < payload.unit.maxHealth - eps) return false;
        }
        return true;
    }

    protected boolean runwayLaunchBlocked(int runway) {
        RunwayLane lane = laneForRunway(runway);
        if (lane.recoveryClaim >= 0) return true;
        for (int i = 0; i < lane.airborne.size; i++) {
            Unit fighter = Groups.unit.getByID(lane.airborne.get(i));
            if (fighter != null && fighter.controller() instanceof CarrierBoundAIC ai && (ai.isReturning() || ai.isLanding())) {
                return true;
            }
        }
        return false;
    }

    protected @Nullable UnitPayload frontPayloadInRunway(int runway) {
        Queue<UnitPayload> deck = laneForRunway(runway).deck;
        while (!deck.isEmpty()) {
            UnitPayload payload = deck.first();
            if (payload == null || payload.unit == null) {
                deck.removeFirst();
                continue;
            }
            return payload;
        }
        return null;
    }

    protected boolean launchStateReady(UnitPayload payload, int runway, CarrierUnitType ctype){
        if(payload == null || ctype == null) return false;
        Queue<UnitPayload> deck = laneForRunway(runway).deck;
        if (deck.isEmpty() || deck.first() != payload) return false;

        RunwayPayloadState state = payloadStates.get(payload);
        if (state == null) return false;

        runwayFrontPoint(runway, Tmp.v4);
        float threshold = Math.max(3f, ctype.runwaySlotSpacing(runway) * 0.22f);
        return state.current.dst2(Tmp.v4) <= threshold * threshold * 5.76f;
    }

    protected boolean launchFighter(UnitPayload payload, int runway, int launchLocalSlot, CarrierUnitType ctype) {
        Unit fighter = payload.unit;
        if (fighter == null || fighter.type == null) return false;

        runwayForwardVector(runway, Tmp.v3);
        resolveLaunchStartPoint(runway, launchLocalSlot, Tmp.v1);
        launchExitPoint(runway, Tmp.v2);
        if (invalidLaunchPoint(Tmp.v2) || Tmp.v2.dst2(Tmp.v1) < 1f) {
            Tmp.v2.set(Tmp.v1).mulAdd(Tmp.v3, Math.max(fighter.hitSize * 2.8f, 36f));
        }

        float launchAngle = Angles.angle(Tmp.v1.x, Tmp.v1.y, Tmp.v2.x, Tmp.v2.y);
        float launchVelocity = Math.max(fighter.type.speed * Math.max(ctype.takeoffSpeedMultiplier, 1f) * 0.6f, 1.2f);
        if (!fighter.type.flying && !fighter.canPass(World.toTile(Tmp.v1.x), World.toTile(Tmp.v1.y))) return false;

        fighter.set(Tmp.v1.x, Tmp.v1.y);
        if (fighter.trail != null) fighter.trail.clear();
        fighter.rotation(launchAngle);
        if(fighter.type.flying){
            fighter.elevation = Math.max(fighter.elevation, 0.32f);
        }
        int oldId = fighter.id;
        fighter.id = EntityGroup.nextId();
        if (oldId != fighter.id) {
            sortieTimers.remove(oldId, 0f);
            deckRefitTimers.remove(oldId, 0f);
            deckHealTimers.remove(oldId, 0f);
            removeAirborneFighter(oldId);
        }
        if (!fighter.isAdded()) {
            fighter.team.data().updateCount(fighter.type, -1);
        }

        bindFighter(fighter, runway);
        fighter.add();
        fighter.unloaded();
        fighter.vel.set(Tmp.v3).scl(launchVelocity);

        if(fighter.controller() instanceof CarrierBoundAIC ai) {
            ai.beginTakeoff(Tmp.v1, Tmp.v2, ctype.takeoffDuration, ctype.takeoffSpeedMultiplier);
        }
        if (ctype.takeoffEffect != null) {
            ctype.takeoffEffect.at(Tmp.v1.x, Tmp.v1.y, launchAngle);
        }
        Fx.unitDrop.at(Tmp.v1.x, Tmp.v1.y, launchAngle);

        addAirborneFighter(runway, fighter.id);
        sortieTimers.put(fighter.id, 0f);
        Events.fire(new PayloadDropEvent(this, fighter));
        return true;
    }

    protected void resolveLaunchStartPoint(int runway, int launchLocalSlot, Vec2 out) {
        runwayFrontPoint(runway, out);
        if (invalidLaunchPoint(out) && launchLocalSlot >= 0) {
            deckSlotWorld(runway, launchLocalSlot, out);
        }
        if(invalidLaunchPoint(out)) {
            out.set(x, y);
        }
    }

    protected void removeLaunchedPayload(int runway, UnitPayload payload) {
        if (!authoritative()) return;
        laneForRunway(runway).deck.remove(payload, true);
        payloads.remove(payload, true);
        payloadStates.remove(payload);
        if (payload.unit != null) {
            deckRefitTimers.remove(payload.unit.id, 0f);
            deckHealTimers.remove(payload.unit.id, 0f);
        }
        syncPayloadStorageFromRunwayDecks();
    }

    protected void updateVisualAnchor() {
        if (!visualAnchorValid) {
            visualAnchorValid = true;
            visualAnchorX = x;
            visualAnchorY = y;
            visualAnchorRot = rotation;
            return;
        }

        float dx = x - visualAnchorX;
        float dy = y - visualAnchorY;
        float drot = Mathf.mod(rotation - visualAnchorRot + 180f, 360f) - 180f;
        boolean moved = Math.abs(dx) > eps || Math.abs(dy) > eps;
        boolean rotated = Math.abs(drot) > 0.001f;

        if (moved || rotated) {
            for (RunwayPayloadState state : payloadStates.values()) {
                state.current.sub(visualAnchorX, visualAnchorY).rotate(drot).add(x, y);
            }
        }

        visualAnchorX = x;
        visualAnchorY = y;
        visualAnchorRot = rotation;
    }

    protected void updatePayloadVisuals(CarrierUnitType ctype) {
        float smooth = Mathf.clamp(ctype.deckVisualSmoothing, 0.02f, 0.95f);
        float queueSpeed = Mathf.clamp(ctype.queueMoveSpeed, 0.02f, 3f);
        float follow = Mathf.clamp(smooth * queueSpeed, 0.0025f, 0.18f);

        for (int runway = 0; runway < runwayCount(); runway++) {
            int localSlot = 0;
            for (UnitPayload payload : laneForRunway(runway).deck) {
                if (payload == null) continue;
                RunwayPayloadState state = payloadStates.get(payload, RunwayPayloadState::new);
                deckSlotWorld(runway, localSlot, state.target);
                if (!state.positioned) {
                    state.snap();
                    state.positioned = true;
                }

                // 补充和返舰都从接地点滑入机位，只有新造的飞机画建造遮罩。
                float remaining = payload.unit == null ? 0f : deckRefitRemaining(payload.unit.id);
                if (remaining > eps) {
                    recoveryPoint(runway, Tmp.v4);
                    if (!invalidLaunchPoint(Tmp.v4)) {
                        float total = Math.max(ctype.recoverRefitTime, 1f);
                        float progress = 1f - Mathf.clamp(remaining / total, 0f, 1f);
                        progress = Interp.sineOut.apply(progress);
                        state.current.set(Tmp.v4).lerp(state.target, progress);
                    } else if (invalidLaunchPoint(state.current)) {
                        state.snap();
                    } else {
                        state.update(follow);
                    }
                } else if (invalidLaunchPoint(state.current)) {
                    state.snap();
                } else {
                    state.update(follow);
                }

                localSlot++;
            }
        }
    }

    @Override
    public void remove() {
        if (authoritative()) {
            if (restoreAirborne) restoreAirborneFighters();
            for (RunwayLane lane : lanes) {
                for (int i = 0; i < lane.airborne.size; i++) {
                    Unit fighter = Groups.unit.getByID(lane.airborne.get(i));
                    if (fighter != null && ownsFighter(fighter)) {
                        clearFighterBinding(fighter);
                        fighter.kill();
                    }
                }
            }

            for (Payload payload : payloads){
                if (payload instanceof UnitPayload up && up.unit != null && ownsFighter(up.unit)) {
                    clearFighterBinding(up.unit);
                    up.unit.kill();
                }
            }
        }

        sortieTimers.clear();
        deckRefitTimers.clear();
        deckHealTimers.clear();
        resetTransientState();
        super.remove();
    }

    protected void writeIntFloatMap(Writes write, IntFloatMap map) {
        write.i(map.size);
        for (IntFloatMap.Entry entry : map) {
            write.i(entry.key);
            write.f(entry.value);
        }
    }

    protected void readIntFloatMap(Reads read, IntFloatMap map) {
        map.clear();
        int size = read.i();
        for (int i = 0; i < size; i++) {
            int key = read.i();
            float value = read.f();
            if (Math.abs(value) > eps) {
                map.put(key, value);
            }
        }
    }

    protected void writeState(Writes write) {
        write.bool(deckInitialized);
        writeIntFloatMap(write, sortieTimers);
        writeIntFloatMap(write, deckRefitTimers);
        write.i(runwayCount());
        for (int runway = 0; runway < runwayCount(); runway++) {
            RunwayLane lane = laneForRunway(runway);
            write.f(lane.launchReload);
            write.f(lane.rearmReload);
            write.bool(lane.launching);
            write.i(lane.recoveryClaim);
            write.i(lane.airborne.size);
            for (int i = 0; i < lane.airborne.size; i++) {
                write.i(lane.airborne.get(i));
            }
        }
    }

    protected void readState(Reads read) {
        readState(read, true);
    }

    protected void readState(Reads read, boolean full) {
        deckInitialized = read.bool();
        readIntFloatMap(read, sortieTimers);
        readIntFloatMap(read, deckRefitTimers);
        deckHealTimers.clear();
        if (full) {
            resetTransientState();
            restoreAirborne = true;
        }
        ensureLanes();
        for (RunwayLane lane : lanes) {
            lane.airborne.clear();
            lane.launchReload = 0f;
            lane.rearmReload = 0f;
            lane.launching = false;
            lane.recoveryClaim = -1;
        }

        int runways = read.i();
        for (int runway = 0; runway < runways; runway++) {
            float launchReload = read.f();
            float rearmReload = read.f();
            boolean launching = read.bool();
            int claim = read.i();
            int airborne = read.i();

            RunwayLane lane = runway < lanes.length ? lanes[runway] : null;
            if (lane != null) {
                lane.launchReload = Math.max(launchReload, 0f);
                lane.rearmReload = Math.max(rearmReload, 0f);
                lane.launching = launching;
                lane.recoveryClaim = claim;
                lane.airborne.clear();
            }

            for (int i = 0; i < airborne; i++) {
                int fighterId = read.i();
                if (lane != null) {
                    lane.airborne.add(fighterId);
                }
            }
        }
        deckDirty = true;
        if (!full) {
            overflow.clear();
        }
    }

    @Override
    public void read(Reads read) {
        super.read(read);
        readState(read);
    }

    @Override
    public void write(Writes write) {
        super.write(write);
        writeState(write);
    }

    @Override
    public void readSync(Reads read) {
        super.readSync(read);
        readState(read, false);
        // 原版载荷只写 Unit.write，不带实体 ID；补上甲板飞机编号才能接上整备计时。
        for (Payload payload : payloads) {
            if (payload instanceof UnitPayload up) up.unit.id = read.i();
        }
    }

    @Override
    public void writeSync(Writes write) {
        super.writeSync(write);
        writeState(write);
        for (Payload payload : payloads) {
            if (payload instanceof UnitPayload up) write.i(up.unit.id);
        }
    }
}

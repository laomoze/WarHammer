package wh.entities.world.entities;

import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Angles;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.struct.Seq;
import arc.util.Tmp;
import mindustry.content.Fx;
import mindustry.content.UnitTypes;
import mindustry.entities.Effect;
import mindustry.gen.Payloadc;
import mindustry.gen.Unit;
import mindustry.type.UnitType;
import mindustry.world.blocks.payloads.Payload;
import mindustry.world.blocks.payloads.UnitPayload;
import wh.gen.CarrierPayloadUnit;
import wh.gen.CarrierUnit.CarrierHostc;
import wh.util.struct.SeqF;

import java.util.Arrays;

public class CarrierUnitType extends WHUnitType{
    private static final float refitEps = 0.001f;
    private static final float directionEps2 = 0.0001f;

    public static class Runway{
        // 相对航母中心的本地坐标。
        public float x, y;
        public int capacity;
        // 未指定时使用航母的 fighterType。
        public UnitType fighterType;
        // 角度相对航母朝向，NaN 表示同向。
        public float angle = Float.NaN;
        // 非正值沿用航母的机位间距。
        public float spacing = -1f;
        // NaN 沿用航母的起飞偏移。
        public float launchForwardOffset = Float.NaN;
        // NaN 沿用航母的回收偏移。
        public float recoverRearOffset = Float.NaN;
        // 关闭后仍可起降，只隐藏甲板上的载荷模型。
        public boolean drawPayloadLayer = true;
        public float payloadLayerOffset = Float.NaN;

        public Runway(float x, float y, int capacity){
            this.x = x;
            this.y = y;
            this.capacity = Math.max(capacity, 1);
        }

        public Runway(float x, float y, int capacity, boolean drawPayloadLayer){
            this(x, y, capacity);
            this.drawPayloadLayer = drawPayloadLayer;
        }

        public Runway(float x, float y, int capacity, boolean drawPayloadLayer, float payloadLayerOffset) {
            this(x, y, capacity, drawPayloadLayer);
            this.payloadLayerOffset = payloadLayerOffset;
        }

        public Runway(float x, float y, int capacity, UnitType fighterType) {
            this(x, y, capacity);
            this.fighterType = fighterType;
        }

        public Runway(float x, float y, int capacity, float angle){
            this(x, y, capacity);
            this.angle = angle;
        }

        public Runway(float x, float y, int capacity, float angle, UnitType fighterType) {
            this(x, y, capacity, angle);
            this.fighterType = fighterType;
        }

        public Runway(float x, float y, int capacity, UnitType fighterType, boolean drawPayloadLayer) {
            this(x, y, capacity, drawPayloadLayer);
            this.fighterType = fighterType;
        }

        public Runway(float x, float y, int capacity, float angle, boolean drawPayloadLayer){
            this(x, y, capacity, angle);
            this.drawPayloadLayer = drawPayloadLayer;
        }

        public Runway(float x, float y, int capacity, float angle, boolean drawPayloadLayer, float payloadLayerOffset) {
            this(x, y, capacity, angle, drawPayloadLayer);
            this.payloadLayerOffset = payloadLayerOffset;
        }

        public Runway(float x, float y, int capacity, float angle, UnitType fighterType, boolean drawPayloadLayer) {
            this(x, y, capacity, angle, drawPayloadLayer);
            this.fighterType = fighterType;
        }

        public Runway(float x, float y, int capacity, float angle, UnitType fighterType, boolean drawPayloadLayer, float payloadLayerOffset) {
            this(x, y, capacity, angle, fighterType, drawPayloadLayer);
            this.payloadLayerOffset = payloadLayerOffset;
        }

        public Runway(float x, float y, int capacity, UnitType fighterType, float launchForwardOffset, float recoverRearOffset, boolean drawPayloadLayer) {
            this(x, y, capacity, drawPayloadLayer);
            this.fighterType = fighterType;
            this.launchForwardOffset = launchForwardOffset;
            this.recoverRearOffset = recoverRearOffset;
        }
    }

    public UnitType fighterType = UnitTypes.flare;
    public final SeqF<Runway> runways = new SeqF<>();

    public int initialFighterCount = 8;
    public int maxDeployedFighters = 8;

    // 非正值时按舰载机尺寸计算机位间距。
    public float runwaySpacing = -1f;
    public float runwaySpacingMultiplier = 1f;

    public float launchForwardOffset = 42f;
    public float recoverRearOffset = -42f;
    public float recoverRadius = 24f;

    public float launchInterval = 45f;
    public boolean launchRequireFullHealth = true;
    public float recoverCheckInterval = 10f;
    public float sortieDuration = 20f * 60f;
    public float regroupDelayOnLoss = 5f * 60f;
    public float rearmInterval = 2f * 60f;
    public boolean regroupOnAnyLoss = true;
    public float takeoffDuration = 45f;
    public float takeoffSpeedMultiplier = 1.25f;
    public Effect takeoffEffect = Fx.unitSpawn;
    public float landingDuration = 50f;
    public float landingApproachRadius = 22f;
    // 开启后每条跑道一次只放行一架返航飞机。
    public boolean oneByOneRecovery = true;
    public float recoveryMoveSpeedFactor = 1.05f;
    public float recoveryHoldRadius = 1.35f;
    public float recoveryTurnRate = 2f;
    public float recoverRefitTime = 90f;
    public float recoverHealInterval = 45f;
    // 每次恢复的生命比例。
    public float recoverHealFraction = 0.12f;
    public float idleReturnDelay = 4f * 60f;
    public float recallHealthf = 0.15f;
    public float maxFighterDistance = 360f;

    public float fighterOrbitRadius = 90f;
    public float fighterOrbitSmoothing = 70f;
    public float fighterAttackDistanceFactor = 0.8f;
    public float deckVisualSmoothing = 0.6f;
    public float queueMoveSpeed = 0.1f;
    // 负值会把甲板载荷画在航母主体下方。
    public float payloadLayerOffset = 0.1f;

    public CarrierUnitType(String name){
        super(name);
        constructor = CarrierPayloadUnit::new;
    }

    public CarrierUnitType runway(float x, float y, int capacity){
        runways.add(new Runway(x, y, capacity));
        return this;
    }

    public CarrierUnitType runway(float x, float y, int capacity, float angle){
        runways.add(new Runway(x, y, capacity, angle));
        return this;
    }

    public CarrierUnitType runway(float x, float y, int capacity, UnitType fighterType) {
        runways.add(new Runway(x, y, capacity, fighterType));
        return this;
    }

    public CarrierUnitType runway(float x, float y, int capacity, float angle, UnitType fighterType) {
        runways.add(new Runway(x, y, capacity, angle, fighterType));
        return this;
    }

    public CarrierUnitType runway(float x, float y, int capacity, boolean drawPayloadLayer){
        runways.add(new Runway(x, y, capacity, drawPayloadLayer));
        return this;
    }

    public CarrierUnitType runway(float x, float y, int capacity, boolean drawPayloadLayer, float payloadLayerOffset) {
        runways.add(new Runway(x, y, capacity, drawPayloadLayer, payloadLayerOffset));
        return this;
    }

    public CarrierUnitType runway(float x, float y, int capacity, UnitType fighterType, float launchForwardOffset, float recoverRearOffset, boolean drawPayloadLayer) {
        runways.add(new Runway(x, y, capacity, fighterType, launchForwardOffset, recoverRearOffset, drawPayloadLayer));
        return this;
    }

    public CarrierUnitType runway(float x, float y, int capacity, UnitType fighterType, boolean drawPayloadLayer) {
        runways.add(new Runway(x, y, capacity, fighterType, drawPayloadLayer));
        return this;
    }

    public CarrierUnitType runway(float x, float y, int capacity, float angle, boolean drawPayloadLayer){
        runways.add(new Runway(x, y, capacity, angle, drawPayloadLayer));
        return this;
    }

    public CarrierUnitType runway(float x, float y, int capacity, float angle, boolean drawPayloadLayer, float payloadLayerOffset) {
        runways.add(new Runway(x, y, capacity, angle, drawPayloadLayer, payloadLayerOffset));
        return this;
    }

    public CarrierUnitType runway(float x, float y, int capacity, float angle, UnitType fighterType, boolean drawPayloadLayer) {
        runways.add(new Runway(x, y, capacity, angle, fighterType, drawPayloadLayer));
        return this;
    }

    public CarrierUnitType runway(float x, float y, int capacity, float angle, UnitType fighterType, boolean drawPayloadLayer, float payloadLayerOffset) {
        runways.add(new Runway(x, y, capacity, angle, fighterType, drawPayloadLayer, payloadLayerOffset));
        return this;
    }

    public CarrierUnitType runwayFighter(int runway, UnitType fighterType) {
        if (!runways.any()) return this;
        int idx = Mathf.clamp(runway, 0, runways.size - 1);
        Runway def = runways.get(idx);
        if (def != null) {
            def.fighterType = fighterType;
        }
        return this;
    }

    public CarrierUnitType setRunwaySpacing(int runway, float spacing) {
        Runway def = runwayDef(runway);
        if (def != null) {
            def.spacing = spacing;
        }
        return this;
    }

    public CarrierUnitType setRunwayLaunchOffset(int runway, float offset) {
        Runway def = runwayDef(runway);
        if (def != null) {
            def.launchForwardOffset = offset;
        }
        return this;
    }

    public CarrierUnitType setRunwayRecoverOffset(int runway, float offset) {
        Runway def = runwayDef(runway);
        if (def != null) {
            def.recoverRearOffset = offset;
        }
        return this;
    }

    public CarrierUnitType setRunwayPayloadLayerOffset(int runway, float offset) {
        Runway def = runwayDef(runway);
        if (def != null) {
            def.payloadLayerOffset = offset;
        }
        return this;
    }

    public CarrierUnitType clearRunways(){
        runways.clear();
        return this;
    }

    protected Runway runwayDef(int runway) {
        if (!runways.any()) return null;
        int idx = Mathf.clamp(runway, 0, runways.size - 1);
        return runways.get(idx);
    }

    public UnitType runwayFighterType(int runway) {
        Runway def = runwayDef(runway);
        if (def != null && def.fighterType != null) {
            return def.fighterType;
        }
        return fighterType;
    }

    public float runwaySlotSpacing(int runway) {
        Runway def = runwayDef(runway);
        if (def != null && def.spacing > 0f) {
            return def.spacing;
        }
        return slotSpacing();
    }

    public float runwayLaunchOffset(int runway) {
        Runway def = runwayDef(runway);
        if (def != null && Float.isFinite(def.launchForwardOffset)) {
            return def.launchForwardOffset;
        }
        return launchForwardOffset;
    }

    public float runwayRecoverOffset(int runway) {
        Runway def = runwayDef(runway);
        if (def != null && Float.isFinite(def.recoverRearOffset)) {
            return def.recoverRearOffset;
        }
        return recoverRearOffset;
    }

    public float runwayPayloadLayerOffset(int runway) {
        Runway def = runwayDef(runway);
        if (def != null && Float.isFinite(def.payloadLayerOffset)) {
            return def.payloadLayerOffset;
        }
        return payloadLayerOffset;
    }

    public boolean hasAnyFighterType() {
        if (fighterType != null) return true;
        for (Runway runway : runways) {
            if (runway != null && runway.fighterType != null) {
                return true;
            }
        }
        return false;
    }

    public float slotSpacing(){
        UnitType spacingType = fighterType;
        if (spacingType == null && runways.any()) {
            float maxHit = -1f;
            for (int i = 0; i < runways.size; i++) {
                UnitType type = runwayFighterType(i);
                if (type != null && type.hitSize > maxHit) {
                    maxHit = type.hitSize;
                    spacingType = type;
                }
            }
        }

        float base = runwaySpacing > 0f ? runwaySpacing : (spacingType == null ? 10f : spacingType.hitSize * 1.5f);
        return Math.max(2f, base * Mathf.clamp(runwaySpacingMultiplier, 0.2f, 5f));
    }

    public int deckCapacity(){
        if(runways.any()){
            int count = 0;
            for(Runway runway : runways){
                count += Math.max(runway.capacity, 1);
            }
            return Math.max(count, 1);
        }
        return 0;
    }

    protected int runwayCountForDeck(){
        return runways.any() ? Math.max(runways.size, 1) : 1;
    }

    protected boolean runwayDrawPayloadLayer(int runway){
        if(!runways.any()) return true;
        int idx = Mathf.clamp(runway, 0, runways.size - 1);
        Runway def = runways.get(idx);
        return def == null || def.drawPayloadLayer;
    }

    protected boolean invalidCarrierPoint(Unit unit, Vec2 point){
        if(point == null || !Float.isFinite(point.x) || !Float.isFinite(point.y)) return true;
        return point.within(0f, 0f, 8f) && !unit.within(0f, 0f, 80f);
    }

    protected boolean shouldDrawConstructPreview(CarrierHostc carrier, UnitPayload payload) {
        if (payload == null || payload.unit == null) return false;
        if (!carrier.deckRefitShowsConstruct(payload.unit.id)) return false;
        return carrier.deckRefitRemaining(payload.unit.id) > refitEps;
    }

    protected float resolvePayloadRotation(Unit unit, Vec2 from, Vec2 to) {
        return resolvePayloadRotation(unit, from, to, unit.rotation());
    }

    protected float resolvePayloadRotation(Unit unit, Vec2 from, Vec2 to, float fallbackRotation) {
        if (!invalidCarrierPoint(unit, from) && !invalidCarrierPoint(unit, to) && from.dst2(to) > directionEps2) {
            return Angles.angle(from.x, from.y, to.x, to.y);
        }
        return fallbackRotation;
    }

    protected float runwayPayloadRotation(Unit unit, CarrierHostc carrier, int runway) {
        carrier.recoveryPoint(runway, Tmp.v4);
        carrier.runwayFrontPoint(runway, Tmp.v5);
        return resolvePayloadRotation(unit, Tmp.v4, Tmp.v5, unit.rotation() - 90f);
    }

    protected void drawRunwayConstructPreview(Unit unit, CarrierHostc carrier, Payload payload, UnitPayload up, int runway, int localSlot, float remain) {
        float total = Math.max(Math.max(recoverRefitTime, refitEps), remain);
        float progress = Mathf.clamp(1f - remain / total, 0f, 1f);

        carrier.deckSlotWorldVisual(payload, runway, localSlot, Tmp.v2);
        if (invalidCarrierPoint(unit, Tmp.v2)) {
            carrier.recoveryPoint(runway, Tmp.v2);
        }
        if (invalidCarrierPoint(unit, Tmp.v2)) {
            Tmp.v2.set(unit.x, unit.y);
        }
        float rot = runwayPayloadRotation(unit, carrier, runway) - 90f;
        TextureRegion icon = up.unit.type.fullIcon;
        if (icon != null) {
            Draw.alpha(progress);
            Draw.rect(icon, Tmp.v2.x, Tmp.v2.y, rot);
            Draw.alpha(1f);
        }
    }

    protected void drawRunwayPayload(Unit unit, CarrierHostc carrier, Payload payload, int runway, int localSlot) {
        carrier.deckSlotWorldVisual(payload, runway, localSlot, Tmp.v1);
        if (invalidCarrierPoint(unit, Tmp.v1)) {
            carrier.recoveryPoint(runway, Tmp.v1);
        }
        if (invalidCarrierPoint(unit, Tmp.v1)) {
            Tmp.v1.set(unit.x, unit.y);
        }

        float payloadRotation = runwayPayloadRotation(unit, carrier, runway);
        payload.set(Tmp.v1.x, Tmp.v1.y, payloadRotation);
        if (payload instanceof UnitPayload up && up.unit != null && up.unit.trail != null) {
            up.unit.trail.clear();
        }
        payload.draw();
    }

    @Override
    public <T extends Unit&Payloadc> void drawPayload(T unit){
        if(!(unit instanceof CarrierHostc carrier)) return;
        if(!unit.hasPayload()) return;

        float prev = Draw.z();

        Seq<Payload> payloads = unit.payloads();
        int payloadCount = payloads.size;
        int runwayCount = runwayCountForDeck();
        Payload[] constructPayloadCache = new Payload[Math.max(runwayCount, 1)];
        int[] constructLocalSlotCache = new int[Math.max(runwayCount, 1)];
        int[] payloadLocalSlotCache = new int[Math.max(payloadCount, 1)];
        int[] payloadRunwayCache = new int[Math.max(payloadCount, 1)];
        Arrays.fill(constructLocalSlotCache, -1);
        Arrays.fill(payloadLocalSlotCache, -1);
        Arrays.fill(payloadRunwayCache, 0);

        // 每条跑道只画一个建造投影，优先选择槽位靠后的载荷。
        for(int i = 0; i < payloadCount; i++){
            Payload payload = payloads.get(i);
            if(payload == null) continue;

            int runway = carrier.deckRunwayForPayload(payload);
            runway = runway >= 0 ? carrier.clampRunway(runway) : 0;
            int localSlot = carrier.deckLocalSlotForPayload(payload);
            payloadLocalSlotCache[i] = localSlot;
            payloadRunwayCache[i] = runway;

            if(!(payload instanceof UnitPayload up) || up.unit == null) continue;
            if (!shouldDrawConstructPreview(carrier, up)) continue;

            if (localSlot >= 0 && localSlot >= constructLocalSlotCache[runway]) {
                constructLocalSlotCache[runway] = localSlot;
                constructPayloadCache[runway] = payload;
            } else if (localSlot < 0 && constructPayloadCache[runway] == null) {
                constructPayloadCache[runway] = payload;
            }
        }

        for(int i = 0; i < payloadCount; i++){
            Payload payload = payloads.get(i);
            if(payload == null) continue;

            int localSlot = payloadLocalSlotCache[i];
            int runway = payloadRunwayCache[i];
            if (!runwayDrawPayloadLayer(runway)) continue;

            Draw.z(prev + runwayPayloadLayerOffset(runway));

            if(payload instanceof UnitPayload up && up.unit != null){
                if (shouldDrawConstructPreview(carrier, up)) {
                    if(constructPayloadCache[runway] == payload){
                        float remain = carrier.deckRefitRemaining(up.unit.id);
                        drawRunwayConstructPreview(unit, carrier, payload, up, runway, localSlot, remain);
                    }
                    continue;
                }
            }

            drawRunwayPayload(unit, carrier, payload, runway, localSlot);
        }

        Draw.z(prev);
    }
}

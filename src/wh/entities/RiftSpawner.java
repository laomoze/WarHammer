package wh.entities;

import arc.Events;
import arc.func.Cons;
import arc.graphics.g2d.Draw;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.geom.Position;
import arc.math.geom.Vec2;
import arc.struct.Seq;
import arc.util.Interval;
import arc.util.Nullable;
import arc.util.Time;
import arc.util.Tmp;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.Vars;
import mindustry.ai.types.CommandAI;
import mindustry.audio.SoundLoop;
import mindustry.content.StatusEffects;
import mindustry.content.UnitTypes;
import mindustry.entities.Effect;
import mindustry.entities.Units;
import mindustry.entities.units.StatusEntry;
import mindustry.game.EventType;
import mindustry.game.Team;
import mindustry.gen.*;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import mindustry.graphics.Trail;
import mindustry.io.TypeIO;
import mindustry.type.StatusEffect;
import mindustry.type.UnitType;
import mindustry.ui.Fonts;
import mindustry.world.blocks.payloads.UnitPayload;
import wh.content.WHFx;
import wh.core.WHSettings;
import wh.gen.EntityRegister;
import wh.graphics.Drawn;
import wh.graphics.MainRenderer;
import wh.graphics.render.RiftRender;
import wh.graphics.render.WarpUnitRender;
import wh.graphics.trail.TrailF;
import wh.util.WHUtils;
import wh.util.struct.SeqF;

import java.nio.FloatBuffer;

import static mindustry.Vars.headless;

public class RiftSpawner extends WHBaseEntity implements Syncc, Timedc, Rotc{
    public static final float riftTime = 240f;
    private static final float ringLead = 16f;
    private static final float minMoveTime = 20f, maxMoveTime = 44f, moveTimePerSize = 0.13f;
    private static final float closeTime = 26f, maxCloseShare = 0.25f, snapAt = 0.62f;
    private static final float emberInterval = 5f, shakeTime = 28f;
    private static final float impactTime = 14f, syncGrace = 60f;

    public Team team = Team.derelict;
    public UnitType type = UnitTypes.alpha;
    public float lifetime = 600;
    public float surviveTime, surviveLifetime = 3000f;
    public float rotation;

    public double flagToApply = Double.NaN;
    /** Negative value means keep UnitType default shield. */
    public float shieldToApply = -1f;
    /** Forward offset for jump-out icon, as a multiple of hitSize. */
    public float emergeForward = 0.25f;
    /** Initial velocity multiplier based on unit type speed. */
    public float spawnInitialSpeed = 0.7f;

    public StatusEntry statusEntry = new StatusEntry().set(StatusEffects.none, 0);

    public Interval timer = new Interval();
    public float trailProgress = Mathf.random(360f);
    public float trailProgress2 = Mathf.random(360f);

    public long lastUpdated, updateSpacing;

    public SoundLoop soundLoop;
    public Unit toSpawn;
    public Vec2 commandPos = new Vec2(Float.NaN, Float.NaN);
    public @Nullable Cons<Unit> onSpawned;

    public final SeqF<Trail> trails = SeqF.with(new TrailF(30), new TrailF(50), new TrailF(70));
    public final SeqF<Trail> trails2 = SeqF.with(new TrailF(13), new TrailF(9));
    public float trailWidth = 3;

    private boolean effectTriggered = false;
    private float time = 0;
    private transient float effectTime;
    private transient UnitPayload previewPayload;

    @Override
    public float clipSize(){
        return drawSize + 500f;
    }

    public RiftSpawner init(UnitType type, Team team, Position pos, float rotation, float lifetime){
        setType(type);
        this.lifetime = lifetime;
        this.rotation = rotation;
        this.team = team;
        this.onSpawned = null;
        this.previewPayload = null;
        set(pos);
        return this;
    }

    public RiftSpawner setStatus(StatusEffect status, float statusDuration){
        statusEntry.effect = status;
        statusEntry.time = statusDuration;
        return this;
    }

    public RiftSpawner setFlagToApply(double flagToApply){
        this.flagToApply = flagToApply;
        return this;
    }

    public RiftSpawner setShieldToApply(float shieldToApply){
        this.shieldToApply = shieldToApply;
        return this;
    }

    public RiftSpawner onSpawned(@Nullable Cons<Unit> callback) {
        this.onSpawned = callback;
        return this;
    }

    @Override
    public void add(){
        super.add();
        Groups.sync.add(this);
        WHFx.spawnWave.at(x, y, drawSize * 1.1f, team.color);
    }

    @Override
    public void remove(){
        super.remove();
        effectTriggered = false;
        onSpawned = null;
        Groups.sync.remove(this);

        if(Vars.net.client()){
            Vars.netClient.addRemovedEntity(id());
        }

        if(soundLoop != null) soundLoop.update(x, y, false);
    }

    @Override
    public void update(){
        boolean client = Vars.net.client();
        if (!effectTriggered && (client ? surviveTime > 0f : !canCreate())) {
            surviveTime += Time.delta;
            if (surviveTime > surviveLifetime) remove();
            return;
        }

        time += Time.delta;
        surviveTime = 0f;
        float start = riftStart();
        float close = closeStart(start);
        if (!headless) {
            updateTrails(start, close);
            updateEffects(start, moveStart(start, close), close);
        }
        if (!client && time >= close && !effectTriggered) {
            dump();
            toSpawn.apply(StatusEffects.slow, WHFx.jumpTrail.lifetime);
            effectTriggered = true;
        }
        if (time > lifetime && (!client || effectTriggered || time > lifetime + syncGrace)) remove();
    }

    private void updateTrails(float start, float close) {
        if (time < start) {
            float progress = time / Math.max(start, 1f);
            float shrink = (Interp.pow3.apply(1f - progress) * 7f + 1f) / 8f;
            float offset = Interp.swing.apply(progress) * Interp.swingOut.apply(1f - progress) * drawSize / 3f * fout();
            float width = (2f * (1f - Mathf.curve(progress, 0.75f, 1f)) + 1f) / 3f;
            float phase = Mathf.randomSeed(id, 360f);
            trailProgress += Time.delta * (0.75f + Interp.pow4In.apply(progress) * 2.4f);
            for (int i = 0; i < trails.size; i++) {
                float scale = 1f + 0.5f * i;
                float angle = trailProgress * (i + 1) * 1.5f + i * 360f / trails.size + phase;
                float radius = ((progress + 1f) * scale + Mathf.sinDeg(trailProgress * scale)) * drawSize * 0.5f * shrink;
                Tmp.v1.trns(angle, radius, offset).add(this);
                trails.get(i).update(Tmp.v1.x, Tmp.v1.y, width);
            }
            return;
        }

        float fade = 1f - Mathf.curve(time, close, lifetime);
        float progress = Mathf.curve(time, start, lifetime);
        float radius = type.hitSize * (1.45f - progress * 0.72f) * fade;
        float width = fade * Mathf.curve(progress, 0f, 0.17f);
        trailProgress2 += Time.delta * (1.2f + 2.4f * progress);
        for (int i = 0; i < trails2.size; i++) {
            float angle = trailProgress2 + i * 180f;
            Tmp.v1.trns(rotation + 90f, Mathf.cosDeg(angle) * radius, Mathf.sinDeg(angle) * radius * 0.66f).add(this);
            trails2.get(i).update(Tmp.v1.x, Tmp.v1.y, width);
        }
    }

    private void updateEffects(float start, float hit, float close) {
        // 联机同步可能把时间往回拨，已经播过的特效别再放一遍。
        if (time <= effectTime) return;
        float lastTime = effectTime;
        effectTime = time;
        float open = Math.max(start, hit - ringLead);
        if (time <= open) return;
        if (time >= close) {
            float snap = Mathf.lerp(close, lifetime, snapAt);
            if (lastTime <= snap && time > snap && time <= lifetime) {
                WarpUnitRender.riftClose.at(x, y, rotation, team.color, type);
                for (int sign : Mathf.signs) {
                    Tmp.v1.trns(rotation + 90f, sign * type.hitSize * 0.66f).add(this);
                    WarpUnitRender.riftTrail.at(Tmp.v1.x, Tmp.v1.y, rotation, Pal.lightOrange);
                }
            }
            return;
        }

        if (lastTime <= open) WarpUnitRender.riftOpen.at(x, y, rotation, team.color, type);
        if (lastTime <= hit && time > hit) {
            WarpUnitRender.riftImpact.at(x, y, rotation, team.color, type);
            MainRenderer.addShockRect(x, y, type.hitSize * 2.1f, type.hitSize * 0.8f, rotation + 90f, impactTime, 0.75f);
            Effect.shake(Mathf.clamp(type.hitSize / 16f, 1f, 10f), shakeTime, x, y);
        }
        if (!WHSettings.effectEnabled() || !timer.get(emberInterval)) return;

        if (seamStrength(Mathf.curve(time, hit, close)) > 0f) {
            float width = WarpUnitRender.width(type);
            int count = Mathf.clamp(Mathf.ceil(width / 32f), 1, 6);
            for (int i = 0; i < count; i++) {
                float offset = width * ((i + Mathf.random()) / count - 0.5f);
                Tmp.v1.trns(rotation + 90f, offset).add(this);
                WarpUnitRender.riftSeam.at(Tmp.v1.x, Tmp.v1.y, rotation, team.color);
            }
        }
        long seed = id * 31L + (long) (time / emberInterval);
        float along = type.hitSize * Mathf.randomSeed(seed, -0.48f, 0.48f);
        float depth = type.hitSize * Mathf.randomSeed(seed + 1, 0.045f, 0.16f);
        Tmp.v1.trns(rotation + 90f, along, depth).add(this);
        WarpUnitRender.riftEmber.at(Tmp.v1.x, Tmp.v1.y, rotation, team.color, type);
    }

    private void drawJumPOut(float progress) {
        if (effectTriggered || time >= lifetime || progress <= 0f) return;
        if (previewPayload == null || previewPayload.unit.type != type || previewPayload.unit.team != team) {
            previewPayload = new UnitPayload(type.create(team));
            WHUtils.setSpawnRotation(previewPayload.unit, rotation);
            previewPayload.unit.vel.trns(rotation, Math.max(0f, spawnInitialSpeed) * Math.max(0.1f, type.speed));
        }
        float forward = jumpOutForwardOffset(progress);
        Draw.z(type.flying ? type.flyingLayer : type.groundLayer);
        WarpUnitRender.draw(previewPayload, x + Angles.trnsx(rotation, forward), y + Angles.trnsy(rotation, forward),
                rotation, jumpOutStretch(progress), -forward);
    }

    private float jumpOutStretch(float progress) {
        return 1f + 0.4f * (1f - progress);
    }

    private float jumpOutForwardOffset(float progress) {
        float length = WarpUnitRender.length(type);
        // 舰艏从裂口起步，匀速移动到实际生成位置。
        return Mathf.lerp(-length * 0.7f, length * (0.5f + emergeForward), progress);
    }

    private float seamStrength(float progress) {
        if (progress <= 0f || progress >= 1f || effectTriggered) return 0f;
        float half = WarpUnitRender.length(type) * 0.5f * jumpOutStretch(progress);
        float inside = half - Math.abs(jumpOutForwardOffset(progress));
        return Mathf.clamp(inside / (half * 0.3f));
    }

    private float riftStart() {
        return Math.max(0f, lifetime - riftTime);
    }

    private float closeStart(float start) {
        return lifetime - Math.min(closeTime, (lifetime - start) * maxCloseShare);
    }

    private float moveStart(float start, float close) {
        // 大单位留出更多穿越时间，小单位快速通过。
        float moveTime = Mathf.clamp(minMoveTime + type.hitSize * moveTimePerSize, minMoveTime, maxMoveTime);
        return Math.max(start, close - moveTime);
    }


    public void dump(){
        if (Vars.net.client()) return;
        toSpawn = previewPayload != null && previewPayload.unit.type == type && previewPayload.unit.team == team
                ? previewPayload.unit : type.create(team);
        float offset = jumpOutForwardOffset(1f);
        Tmp.v1.trns(rotation(), offset);
        toSpawn.set(Tmp.v1.x + x, Tmp.v1.y + y);
        WHUtils.setSpawnRotation(toSpawn, rotation());
        float initialSpeed = Math.max(0f, spawnInitialSpeed) * Math.max(0.1f, toSpawn.type.speed);
        toSpawn.vel.trns(rotation(), initialSpeed);

        if(!Double.isNaN(flagToApply)){
            toSpawn.flag(flagToApply);
        }
        if(shieldToApply >= 0f){
            toSpawn.shield = shieldToApply;
        }
        toSpawn.add();

        toSpawn.apply(StatusEffects.unmoving, 120f);
        toSpawn.apply(statusEntry.effect, statusEntry.time);

        if(commandPos != null && !commandPos.isNaN()){
            if(toSpawn.isCommandable()){
                toSpawn.command().commandPosition(commandPos);
            }else{
                CommandAI ai = new CommandAI();
                ai.commandPosition(commandPos);
                toSpawn.controller(ai);
            }
        }

        if (onSpawned != null) {
            onSpawned.get(toSpawn);
        }

        Events.fire(new EventType.UnitCreateEvent(toSpawn, null));
    }

    public boolean canCreate(){
        return Units.canCreate(team, type) || team == Vars.state.rules.waveTeam;
    }

    @Override
    public void draw(){
        boolean can = effectTriggered || (Vars.net.client() ? surviveTime <= 0f : canCreate());

        Drawf.light(x, y, clipSize() * fout(), team.color, 0.72f);
        if(can){
            float layer = type.flying ? type.flyingLayer : type.groundLayer;
            float start = riftStart();
            float closeAt = closeStart(start);
            float hit = moveStart(start, closeAt);
            float close = Mathf.curve(time, closeAt, lifetime);
            float snap = Mathf.curve(close, snapAt, 1f);
            float progress = Mathf.curve(time, hit, closeAt);
            RiftRender.drawRift(this, layer, start, hit, close, snap);
            drawJumPOut(progress);
            float strength = seamStrength(progress);
            if (strength > 0f && WHSettings.effectEnabled() && WarpUnitRender.riftSeam.shouldCreate()) {
                Draw.z(layer + 0.064f);
                RiftRender.drawSeam(this, strength);
            }

            Draw.z(layer - 0.12f);
            Seq<Trail> active = time < start ? trails : trails2;
            float width = time < start ? trailWidth * Interp.pow5Out.apply(1f - time / Math.max(start, 1f))
                    : trailWidth * 0.48f * (1f - snap);
            for (int i = 0; i < active.size; i++) {
                Trail trail = active.get(i);
                trail.drawCap(team.color, width);
                trail.draw(team.color, width);
            }

            float remaining = start - time;
            if (remaining > 0f) {
                Drawn.overlayText(Fonts.tech, String.valueOf(Mathf.ceil(remaining / Time.toSeconds)),
                        x, y, 0f, 0f, Mathf.clamp(type.hitSize / 12, 0.15f, 0.6f), team.color, false, true);
            }
        }else{
            Draw.z(Layer.effect);
            Draw.color(Pal.ammo);

            float s = Mathf.clamp(drawSize / 4f, 12f, 20f);
            Draw.rect(Icon.warning.getRegion(), x, y, s, s);
        }
        Draw.reset();
    }


    @Override
    public void write(Writes write){
        super.write(write);
        write.bool(effectTriggered);
        write.f(lifetime);
        write.f(time);
        write.f(rotation);
        write.f(surviveTime);
        write.d(flagToApply);
        TypeIO.writeUnitType(write, type);
        TypeIO.writeTeam(write, team);
        TypeIO.writeStatus(write, statusEntry);
        TypeIO.writeVec2(write, commandPos);
    }

    @Override
    public void read(Reads read){
        super.read(read);
        effectTriggered = read.bool();
        lifetime = read.f();
        time = read.f();
        rotation = read.f();
        surviveTime = read.f();
        flagToApply = read.d();

        setType(TypeIO.readUnitType(read));
        team = TypeIO.readTeam(read);
        statusEntry = TypeIO.readStatus(read);
        commandPos = TypeIO.readVec2(read);
        effectTime = time;

        afterRead();
    }

    @Override
    public boolean serialize(){
        return true;
    }

    @Override
    public int classId(){
        return EntityRegister.getId(RiftSpawner.class);
    }

    @Override
    public void snapSync(){
    }

    @Override
    public void snapInterpolation(){
    }

    @Override
    public void readSync(Reads read){
        x = read.f();
        y = read.f();
        effectTriggered = read.bool();
        lifetime = read.f();
        time = read.f();
        rotation = read.f();
        surviveTime = read.f();

        setType(TypeIO.readUnitType(read));
        team = TypeIO.readTeam(read);
        commandPos = TypeIO.readVec2(read);
        if (!isAdded()) effectTime = time;

        afterSync();
    }

    @Override
    public void writeSync(Writes write){
        write.f(x);
        write.f(y);
        write.bool(effectTriggered);
        write.f(lifetime);
        write.f(time);
        write.f(rotation);
        write.f(surviveTime);

        TypeIO.writeUnitType(write, type);
        TypeIO.writeTeam(write, team);
        TypeIO.writeVec2(write, commandPos);
    }

    @Override
    public void readSyncManual(FloatBuffer floatBuffer){
    }

    @Override
    public void writeSyncManual(FloatBuffer floatBuffer){
    }

    @Override
    public void afterSync(){
    }

    @Override
    public void handleSyncHidden(){
    }

    @Override
    public void interpolate(){
    }

    @Override
    public boolean isSyncHidden(Team team) {
        return false;
    }

    @Override
    public long lastUpdated(){
        return lastUpdated;
    }

    @Override
    public void lastUpdated(long l){
        lastUpdated = l;
    }

    @Override
    public long updateSpacing(){
        return updateSpacing;
    }

    @Override
    public void updateSpacing(long l){
        updateSpacing = l;
    }

    @Override
    public float fin(){
        return time / lifetime;
    }

    @Override
    public float time(){
        return time;
    }

    @Override
    public void time(float v){
        time = v;
    }

    @Override
    public float lifetime(){
        return lifetime;
    }

    @Override
    public void lifetime(float v){
        lifetime = v;
    }

    @Override
    public float rotation(){
        return rotation;
    }

    @Override
    public void rotation(float v){
        rotation = v;
    }

    @Override
    public Building buildOn(){
        return Vars.world.buildWorld(x, y);
    }

    public void setType(UnitType type){
        this.type = type;
        drawSize = type.hitSize;
        trailWidth = Mathf.clamp(drawSize / 15f, 1.25f, 4f);
    }
}


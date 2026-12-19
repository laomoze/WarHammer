package wh.entities;

import arc.Events;
import arc.func.Cons;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.geom.Position;
import arc.math.geom.Vec2;
import arc.util.Interval;
import arc.util.Nullable;
import arc.util.Time;
import arc.util.Tmp;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.Vars;
import mindustry.ai.types.CommandAI;
import mindustry.audio.SoundLoop;
import mindustry.content.Fx;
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
import mindustry.world.blocks.environment.Floor;
import wh.content.WHContent;
import wh.content.WHFx;
import wh.gen.EntityRegister;
import wh.graphics.Drawn;
import wh.graphics.render.WarpUnitRender;
import wh.graphics.trail.TrailF;
import wh.util.WHUtils;
import wh.util.struct.SeqF;

import java.nio.FloatBuffer;

import static mindustry.Vars.headless;
import static mindustry.Vars.tilesize;

public class Spawner extends WHBaseEntity implements Syncc, Timedc, Rotc{
    public Team team = Team.derelict;
    public UnitType type = UnitTypes.alpha;
    public float time = 0, lifetime;
    public float surviveTime, surviveLifetime = 3000f;
    public float rotation;

    public double flagToApply = Double.NaN;
    // 负值表示保留机型的默认护盾。
    public float shieldToApply = -1f;

    public StatusEntry statusEntry = new StatusEntry().set(StatusEffects.none, 0);

    public Interval timer = new Interval();

    public float trailProgress = Mathf.random(360);

    public long lastUpdated, updateSpacing;

    public SoundLoop soundLoop;
    public Unit toSpawn;
    public Vec2 commandPos = new Vec2(Float.NaN, Float.NaN);
    public @Nullable Cons<Unit> onSpawned;
    // 入侵倒计时照常走。等主机确认整批落点都能部署，再让预备的单位生成。
    public transient boolean spawnLocked;

    public final SeqF<Trail> trails = SeqF.with(new TrailF(30), new TrailF(50), new TrailF(70));
    public float trailWidth = 3f;

    public static final float delaySpawnTime = WarpUnitRender.warpChargeTime;

    public boolean airdrop;
    public float airDropTime = 110f;
    public boolean effectTriggered;

    @Override
    public float clipSize(){
        return drawSize + 500;
    }

    public Spawner init(UnitType type, Team team, Position pos, float rotation, float lifetime, boolean airdrop){
        this.type = type;
        this.airdrop = airdrop;
        this.lifetime = lifetime;
        this.rotation = rotation;
        this.team = team;
        this.drawSize = type.hitSize;
        this.onSpawned = null;
        time = surviveTime = 0f;
        effectTriggered = spawnLocked = false;
        toSpawn = null;
        trails.each(Trail::clear);
        trailWidth = Mathf.clamp(drawSize / 15f, 1.25f, 4f);
        set(pos);

        return this;
    }

    public Spawner setStatus(StatusEffect status, float statusDuration){
        statusEntry.effect = status;
        statusEntry.time = statusDuration;

        return this;
    }

    public Spawner setFlagToApply(double flagToApply){
        this.flagToApply = flagToApply;
        return this;
    }

    public Spawner setFlagToApply(long flagToApply){
        this.flagToApply = Double.longBitsToDouble(flagToApply);
        return this;
    }

    public Spawner setShieldToApply(float shieldToApply){
        this.shieldToApply = shieldToApply;
        return this;
    }

    public Spawner onSpawned(@Nullable Cons<Unit> callback) {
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
        if(canCreate()) {
            time = spawnLocked ? Math.min(lifetime, time + Time.delta) : time + Time.delta;
            surviveTime = 0;
            if(!headless){
                trailProgress += Time.delta * (0.45f + fin(Interp.pow3In) * 2f);
                for(int i = 0; i < trails.size; i++){

                  /*  float x= ((fin() + 1) / 2 * drawSize * (1 + 0.5f * i) + Mathf.sinDeg(trailProgress * (1 + 0.5f * i)) * drawSize / 2) * (fout(Interp.pow3) * 7 + 1) / 8,
                    y = (fout(Interp.swing) * fout(Interp.swingOut) * drawSize / 3 * fout()) + this.y;
                    Tmp.v1.trns(trailProgress * (i + 1) * 1.5f + i * 360f / trails.size + Mathf.randomSeed(id, 360),
                    ((fin() + 1) / 2 * drawSize * (1 + 0.5f * i) + Mathf.sinDeg(trailProgress * (1 + 0.5f * i)) * drawSize / 2) * (fout(Interp.pow3) * 7 + 1) / 8,
                    fin(Interp.swing) * fout(Interp.swingOut) * drawSize / 3 * fout()).add(this);*/

                    Trail trail = trails.get(i);
                    float angle = (i + 1) * 360f / trails.size + Mathf.randomSeed(id, 360);

                    WHUtils.superEllipse((360 + angle) * fin(Interp.smooth), ((2 + 0.4f * (i + 1)) * drawSize / 4 * (i + 1)) * fout() * Mathf.curve(fin(), 0, 0.05f), x, y,
                    45, Tmp.v1);

                    trail.update(Tmp.v1.x, Tmp.v1.y, (fout(0.25f) * 2 + 1) / 3);
                }
            }
            Floor floor = Vars.world.floorWorld(x, y);
            if(floor != null && Mathf.chance(0.2f) && airdrop && time >= lifetime - airDropTime){
                WHFx.AirDropLandDust.at(x, y, Mathf.range(360f), floor.mapColor.cpy().mul(1f + Mathf.range(0.25f)));
            }
            if(airdrop && !type.flying && time >= lifetime - airDropTime && !effectTriggered){
                WHFx.airDropOut.at(x, y, rotation(), team.color, type);
                effectTriggered = true;
            }
        }else surviveTime += Time.delta;

        if(surviveTime > surviveLifetime) remove();

        if (time > lifetime - delaySpawnTime && !effectTriggered && (!airdrop || type.flying)) {
            if (!airdrop) WarpUnitRender.charge.at(x, y, rotation(), team.color, type);
            if (type.flying) jumpIn();
            effectTriggered = true;
        }
        if (time > lifetime && !spawnLocked) {
            dump();
            effect();
            remove();
        }
    }

    public void jumpIn(){
        WHFx.jumpIn.at(x, y, rotation(), team.color, type);
    }

    public void effect(){
        if (!type.flying) {
            toSpawn.apply(StatusEffects.slow, WHFx.jumpTrail.lifetime);
        }
        if (airdrop) {
            Effect.shake(type.hitSize / 3f, type.hitSize / 4f, toSpawn);
            if (type.flying) {
                WHFx.jumpTrail.at(toSpawn.x, toSpawn.y, rotation(), team.color, type);
            } else {
                Fx.unitSpawn.at(toSpawn.x, toSpawn.y, rotation(), type);
                WHFx.spawn.at(toSpawn.x, toSpawn.y, type.hitSize, team.color);
            }
        } else {
            arrivalEffect(type, team, toSpawn.x, toSpawn.y, rotation());
        }
        fadeTrails();
    }

    public static void arrivalEffect(UnitType type, Team team, float x, float y, float rotation) {
        WarpUnitRender.arrive(x, y, rotation, team.color, type);
    }

    public void fadeTrails() {
        if(!headless){
            for(int i = 0; i < trails.size; i++){
                Trail trail = trails.get(i);
                Fx.trailFade.at(x, y, trailWidth, team.color, trail.copy());
            }
        }
    }

    public void dump(){
        toSpawn = type.create(team);
        toSpawn.set(x, y);
        WHUtils.setSpawnRotation(toSpawn, rotation());
        if(shieldToApply >= 0f){
            toSpawn.shield = shieldToApply;
        }
        if(!Double.isNaN(flagToApply)){
            toSpawn.flag(flagToApply);
        }
        if(!Vars.net.client()) toSpawn.add();
        toSpawn.apply(StatusEffects.unmoving, 120);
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
        if (type == null || team == null) return false;
        return Units.canCreate(team, type) || team == Vars.state.rules.waveTeam;
    }

    @Override
    public void draw(){
        /* if(type.health > 8000 && team != Vars.player.team()) ;*/
        TextureRegion pointerRegion = WHContent.pointerRegion, arrowRegion = WHContent.arrowRegion;

        Drawf.light(x, y, clipSize() * fout(), team.color, 0.7f);
        Draw.z(Layer.effect - 1f);

        boolean can = canCreate();

        float regSize = WHUtils.regSize(type);
        Draw.color(can ? team.color : Tmp.c1.set(team.color).lerp(Pal.ammo, Mathf.absin(Time.time * Drawn.sinScl, 8f, 0.3f) + 0.1f));

        for(int i = -4; i <= 4; i++){
            if(i == 0) continue;
            Tmp.v1.trns(rotation, i * tilesize * 2);
            float f = (100 - (Time.time - 12.5f * i) % 100) / 100;
            Draw.rect(arrowRegion, x + Tmp.v1.x, y + Tmp.v1.y, arrowRegion.width * (regSize / 2f + Draw.scl) * f, arrowRegion.height * (regSize / 2f + Draw.scl) * f, rotation() - 90);
        }

        if(can){
            trails.each(t -> {
                t.drawCap(team.color, trailWidth);
                t.draw(team.color, trailWidth);
            });
        }

        if(can)
            Drawn.overlayText(Fonts.tech, String.valueOf(Mathf.ceil((lifetime - time) / 60f)), x, y, 0, 0, 0.25f, team.color, false, true);
        else{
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

        type = TypeIO.readUnitType(read);
        team = TypeIO.readTeam(read);
        statusEntry = TypeIO.readStatus(read);

        commandPos = TypeIO.readVec2(read);

        afterRead();
    }

    @Override
    public boolean serialize(){
        return true;
    }

    @Override
    public int classId(){
        return EntityRegister.getId(Spawner.class);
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
        boolean triggered = read.bool();
        lifetime = read.f();
        time = read.f();
        rotation = read.f();
        surviveTime = read.f();

        type = TypeIO.readUnitType(read);
        team = TypeIO.readTeam(read);
        // 客户端还没播入场特效时，不能被主机标记跳过。
        if (!type.flying) effectTriggered = triggered;
        commandPos = TypeIO.readVec2(read);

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
    public void afterSync() {
        restoreVisualSize();
    }

    @Override
    public void afterRead() {
        restoreVisualSize();
    }

    private void restoreVisualSize() {
        drawSize = type.hitSize;
        trailWidth = Mathf.clamp(drawSize / 15f, 1.25f, 4f);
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
    }
}

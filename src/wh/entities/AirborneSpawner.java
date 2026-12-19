package wh.entities;

import arc.Events;
import arc.func.Boolf;
import arc.func.Cons;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.graphics.g2d.TextureRegion;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.Rand;
import arc.math.geom.Geometry;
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
import mindustry.content.Fx;
import mindustry.content.StatusEffects;
import mindustry.content.UnitTypes;
import mindustry.core.World;
import mindustry.entities.Damage;
import mindustry.entities.Effect;
import mindustry.entities.Units;
import mindustry.entities.effect.MultiEffect;
import mindustry.entities.units.StatusEntry;
import mindustry.game.EventType;
import mindustry.game.Team;
import mindustry.gen.*;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.io.TypeIO;
import mindustry.type.StatusEffect;
import mindustry.type.UnitType;
import mindustry.world.Tile;
import mindustry.world.blocks.environment.Floor;
import mindustry.world.blocks.power.VariableReactor;
import mindustry.world.meta.BlockFlag;
import wh.content.WHContent;
import wh.content.WHFx;
import wh.content.WHUnitTypes;
import wh.entities.event.raid.InvasionPlacement;
import wh.entities.world.blocks.unit.AirBorne.AirborneUnitCallBlock;
import wh.gen.EntityRegister;
import wh.util.WHUtils;
import wh.util.struct.SeqF;

import java.nio.FloatBuffer;

import static arc.graphics.g2d.Draw.z;
import static mindustry.Vars.tilesize;
import static wh.content.WHFx.rand;

public class AirborneSpawner extends WHBaseEntity implements Syncc, Timedc, Rotc{
    public Team team = Team.derelict;
    public UnitType type = UnitTypes.alpha;
    public final SeqF<UnitType> spawnSeq = SeqF.with(WHUnitTypes.M4A, WHUnitTypes.M4B, WHUnitTypes.M4C, WHUnitTypes.M4D);
    public final SeqF<Unit> spawnedUnits = new SeqF<>();
    public float lifetime = 80;
    public float surviveTime, surviveLifetime = 300;
    public float rotation = 0;
    public float size = 6;
    public final int MAX_SPAWN_COUNT = 4;

    public double flagToApply = Double.NaN;
    // 负值表示保留机型的默认护盾。
    public float shieldToApply = -1f;

    public StatusEntry statusEntry = new StatusEntry().set(StatusEffects.none, 0);

    public Interval timer = new Interval();

    public long lastUpdated, updateSpacing;

    public SoundLoop soundLoop;
    public Unit toSpawn;
    public Vec2 commandPos = new Vec2(Float.NaN, Float.NaN);
    public @Nullable Cons<Unit> onSpawned;

    public float landingProgress1 = 0.7f, landingProgress2 = 0.85f;

    public float dropStartHeight = 800;
    public float dropImpactDamage = 1500;
    public Effect dropImpactDamageEffect = new MultiEffect(Fx.titanExplosionLarge, Fx.titanSmoke);
    public float dropImpactRadius = 72f;
    public float podSizeScale = 1.3f;

    // 右上和左下的推进器特效。
    public float thrusterLength = 53 / 4f, thrusterOffset = 10;
    public float thrusterSpacing = 14f;
    public float thrusterSize = 8;

    public TextureRegion dropPodRegion = WHContent.dropPod;
    public TextureRegion dropPodTeamRegion = WHContent.dropPodTeam;
    public TextureRegion thruster1Region = WHContent.dropPodSide1;
    public TextureRegion thruster1RegionTeam = WHContent.dropPodSideTeam1;
    public TextureRegion thruster2Region = WHContent.dropPodSide2;
    public TextureRegion thruster2RegionTeam = WHContent.dropPodSideTeam2;

    private boolean hasDropImpact = false;
    private boolean hasCreatUnits = false;
    private boolean beaconSync, impactPresented;
    private final DropFlame flame = new DropFlame();
    private float time = 0;

    @Override
    public float clipSize(){
        return drawSize + 1000;
    }

    public AirborneSpawner init(Team team, Position pos, float rotation, float lifetime, UnitType... type){
        this.lifetime = lifetime;
        this.rotation = rotation;
        this.team = team;
        setSpawnSeq(type);
        spawnedUnits.clear();
        hasDropImpact = false;
        hasCreatUnits = false;
        impactPresented = false;
        time = 0f;
        surviveTime = 0f;
        toSpawn = null;
        onSpawned = null;
        set(pos);

        return this;
    }

    public AirborneSpawner init(Team team, Position pos, float lifetime, UnitType... type){
        return init(team, pos, 0f, lifetime, type);
    }

    public AirborneSpawner init(Team team, Position pos, float lifetime){
        return init(team, pos, 0f, lifetime, type);
    }

    public AirborneSpawner setSpawnSeq(UnitType... units){
        spawnSeq.clear();
        if(units != null){
            for(UnitType unit : units){
                if(unit != null) spawnSeq.add(unit);
            }
        }
        if(spawnSeq.isEmpty()){
            spawnSeq.add(type == null ? UnitTypes.alpha : type);
        }
        spawnSeq.truncate(MAX_SPAWN_COUNT);
        return this;
    }

    public AirborneSpawner setStatus(StatusEffect status, float statusDuration){
        statusEntry.effect = status;
        statusEntry.time = statusDuration;

        return this;
    }

    public AirborneSpawner setFlagToApply(double flagToApply){
        this.flagToApply = flagToApply;
        return this;
    }

    public AirborneSpawner setFlagToApply(long flagToApply){
        this.flagToApply = Double.longBitsToDouble(flagToApply);
        return this;
    }

    public AirborneSpawner setShieldToApply(float shieldToApply){
        this.shieldToApply = shieldToApply;
        return this;
    }

    public AirborneSpawner onSpawned(@Nullable Cons<Unit> callback) {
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
        spawnedUnits.clear();
        onSpawned = null;
        Groups.sync.remove(this);

        if(Vars.net.client()){
            Vars.netClient.addRemovedEntity(id());
        }

        if(soundLoop != null) soundLoop.update(x, y, false);
    }

    @Override
    public void update(){
        if (Vars.net.client() && beaconSync && !hasCreatUnits && Time.timeSinceMillis(lastUpdated) > 8000L) {
            remove();
            return;
        }
        if (canCreate() || beaconDrop() || beaconSync) {
            time += Time.delta;
            surviveTime = 0;
            updateDropPod();
        }else surviveTime += Time.delta;

        if(surviveTime > surviveLifetime) remove();
    }

    private void updateDropPod(){
        float progress = Mathf.clamp(fin(), 0f, 1f);
        Floor floor = Vars.world.floorWorld(x, y);

        if(floor != null && Mathf.chanceDelta(0.15f) && progress <= landingProgress1){
            WHFx.AirDropLandDust.at(x, y, Mathf.range(360f), floor.mapColor.cpy().mul(1f + Mathf.range(0.25f)));
        }

        if(Mathf.chanceDelta(0.25) && progress <= landingProgress1){
            float descend = Interp.pow3Out.apply(Mathf.curve(fin(), 0f, landingProgress1));
            float f = 1 - descend;
            float podY = f * dropStartHeight;
            rand.setSeed(id);
            Tmp.v1.trns(rand.random(360), rand.random(3, 10));
            WHFx.hugeSmokeGray.at(x + Tmp.v1.x, y + Tmp.v1.y + podY, Mathf.random(360f), 1f + Mathf.range(0.25f));
        }

        if(progress >= landingProgress1 && !hasDropImpact){
            if (Vars.net.client() && beaconSync) {
                time = lifetime * landingProgress1;
                return;
            }
            if (!safeEnemyDeployment()) {
                remove();
                return;
            }
            if (beaconDrop() && !Vars.net.client()) {
                if (!timer.get(20f) || !findBeaconLanding(x, y, 6f * tilesize, x, y)) {
                    time = Math.min(time, lifetime * landingProgress1);
                    return;
                }
                SeqF<Building> buildings = new SeqF<>();
                if (!safeEnemyDeployment() || !landingFootprint(buildings)) {
                    time = lifetime * landingProgress1;
                    return;
                }
                for (Building building : buildings) {
                    if (building.isValid()) building.kill();
                }
            }
            triggerDropImpact();
        }

        if(progress >= landingProgress2 && !hasCreatUnits){
            if (Vars.net.client() && beaconSync) {
                time = lifetime * landingProgress2;
                return;
            }
            if (!safeEnemyDeployment()) {
                remove();
                return;
            }
            if (beaconDrop() && !Vars.net.client()) {
                Vec2[] exits = timer.get(20f) && canDeployBeaconCargo() ? beaconExits() : null;
                if (exits == null) {
                    // 留在开舱阶段，下次再查，不能只生成有空位的几架。
                    time = lifetime * landingProgress2;
                    return;
                }
                spawnFromThrusters(exits);
            } else {
                spawnFromThrusters(null);
            }
        }

        if(time > lifetime){
            remove();
        }
    }

    // 现有存档里只有信标舱带这个编组标记，沿用它区分事件空投。
    private boolean beaconDrop() {
        return !Double.isNaN(flagToApply);
    }

    public boolean findBeaconLanding(float centerX, float centerY, float range, float preferX, float preferY) {
        float oldX = x, oldY = y;
        float[] best = {Float.POSITIVE_INFINITY};
        Vec2 landing = new Vec2();
        Geometry.circle(World.toTile(centerX), World.toTile(centerY), Vars.world.width(), Vars.world.height(),
                Mathf.ceil(range / tilesize) + 1, (tx, ty) -> {
                    Tile tile = Vars.world.tile(tx, ty);
                    float distance = tile.dst2(preferX, preferY);
                    if (distance >= best[0] || !tile.within(centerX, centerY, range)) return;
                    set(tile.worldx(), tile.worldy());
                    if (!landingFootprint(null) || beaconExits() == null) return;
                    best[0] = distance;
                    landing.set(x, y);
                });
        boolean found = Float.isFinite(best[0]);
        set(found ? landing.x : oldX, found ? landing.y : oldY);
        return found;
    }

    private boolean landingFootprint(@Nullable Seq<Building> buildings) {
        float half = size * tilesize / 2f;
        for (int tx = World.toTile(x - half); tx <= World.toTile(x + half); tx++) {
            for (int ty = World.toTile(y - half); ty <= World.toTile(y + half); ty++) {
                Tile tile = Vars.world.tile(tx, ty);
                if (tile == null || tile.floor().solid || tile.floor().isDeep() || tile.floor().damages() || tile.overlay().solid)
                    return false;
                Building build = tile.build;
                if (build == null) {
                    if (tile.solid()) return false;
                } else {
                    if (build.block.flags.contains(BlockFlag.core) || build.block.flags.contains(BlockFlag.reactor) ||
                            build.block instanceof VariableReactor || build.block instanceof AirborneUnitCallBlock)
                        return false;
                    if (buildings != null && !buildings.contains(build, true)) buildings.add(build);
                }
            }
        }
        return true;
    }

    private @Nullable Vec2[] beaconExits() {
        Vec2[] exits = new Vec2[spawnSeq.size];
        Vec2 point = new Vec2();
        for (int i = 0; i < spawnSeq.size; i++) {
            UnitType unit = spawnSeq.get(i);
            float half = Math.max(tilesize, unit.hitSize) / 2f;
            thrusterSpawnPosition(i, spawnSeq.size, point);
            Boolf<Tile> terrain = unit.flying ? null : WHUtils.ableToSpawn(unit);
            int index = i;
            float[] best = {Float.POSITIVE_INFINITY};
            Geometry.circle(World.toTile(point.x), World.toTile(point.y), Vars.world.width(), Vars.world.height(),
                    Math.max(8, Mathf.ceil(unit.hitSize / tilesize)), (tx, ty) -> {
                        Tile tile = Vars.world.tile(tx, ty);
                        float distance = tile.dst2(point.x, point.y);
                        if (distance >= best[0] || !WHUtils.hasClearSpawnFootprint(tile, unit.hitSize, terrain)) return;
                        // 先为整舱留位，避免两架单位挤在同一片空地。
                        for (int n = 0; n < index; n++) {
                            float spacing = half + Math.max(tilesize, spawnSeq.get(n).hitSize) / 2f;
                            if (Math.abs(exits[n].x - tile.worldx()) < spacing && Math.abs(exits[n].y - tile.worldy()) < spacing)
                                return;
                        }
                        if (Units.anyEntities(tile.worldx() - half, tile.worldy() - half, half * 2f, half * 2f,
                                other -> !other.dead() && (unit.flying ? other.isFlying() : other.isGrounded())))
                            return;
                        best[0] = distance;
                        if (exits[index] == null) exits[index] = new Vec2();
                        exits[index].set(tile.worldx(), tile.worldy());
                    });
            if (exits[i] == null) return null;
        }
        return exits;
    }

    private boolean canDeployBeaconCargo() {
        int slots = 0;
        for (UnitType unit : spawnSeq) {
            if (!canCreateType(unit)) return false;
            if (unit.useUnitCap) slots++;
        }
        return slots == 0 || slots <= Units.getCap(team) - team.data().unitCount;
    }

    private boolean safeEnemyDeployment() {
        if (Vars.net.client() || team != Vars.state.rules.waveTeam || team == Vars.state.rules.defaultTeam) return true;
        float clearance = dropImpactRadius;
        Vec2 exit = new Vec2();
        for (int index = 0; index < spawnSeq.size; index++) {
            UnitType unit = spawnSeq.get(index);
            thrusterSpawnPosition(index, spawnSeq.size, exit);
            clearance = Math.max(clearance, exit.dst(x, y) + Math.max(tilesize * 3f, unit.hitSize) + unit.hitSize / 2f);
        }
        return InvasionPlacement.protectedClearance(Vars.state.rules.defaultTeam, x, y, clearance);
    }

    private void triggerDropImpact(){
        hasDropImpact = true;
        impactPresented = true;
        dropImpactDamageEffect.at(x, y, team.color);
        if (!Vars.net.client() && dropImpactDamage > 0f)
            Damage.damage(team, x, y, dropImpactRadius, dropImpactDamage, false, false, true);
        Effect.shake(Math.max(drawSize / 2f, 6f), Math.max(drawSize / 3f, 4f), this);
        WHFx.spawn.at(x, y, Math.max(drawSize, dropImpactRadius * 0.5f), team.color);
    }

    @Override
    public void draw(){
        drawDropPod();
        Draw.reset();
    }

    private void drawDropPod(){

        rand.setSeed(id);
        float descend = Interp.pow3Out.apply(Mathf.curve(fin(), 0f, landingProgress1));
        float f = 1 - descend;
        float podY = f * dropStartHeight;
        float deploy = Mathf.curve(fin(), landingProgress1, landingProgress2);
        float alphaOut = (1 - Mathf.curve(fin(), landingProgress2, 1f)) * (!canCreate() ? surviveTime / surviveLifetime : 1);
        // 开舱前先转到部署朝向。
        float rot = rotation() + (1f - descend) * rand.random(45f);

        Draw.z(Layer.blockUnder);
        Drawf.shadow(x, y, size * tilesize, descend);
        float strength = f * (0.95f + Mathf.absin(2f, 0.1f));
        float offset = (size - 4) * 2f;

        Draw.z(Layer.effect);
        for(int i = 0; i < 4; i++){
            Tmp.v1.trns(i * 90 + rot + 45, 1f);
            Tmp.v1.setLength((size * tilesize / 2f) + strength * 2f + offset);
            Draw.color(team.color);
            Fill.circle(Tmp.v1.x + x, Tmp.v1.y + podY + y, thrusterSize * strength);

            Tmp.v1.setLength((size * tilesize / 2f) + strength * 0.5f + offset);
            Draw.color(Color.white);
            Fill.circle(Tmp.v1.x + x, Tmp.v1.y + podY + y, thrusterSize / 2 * strength);
        }

        Tmp.v2.trns(90, podY);

        Drawf.light(x + Tmp.v3.x, y + Tmp.v3.y, drawSize * 2 * Math.max(fout(), 0.25f), team.color, 0.7f);

        Tmp.v3.trns(225f, f * 200);
        z(Layer.flyingUnit + 1);
        Draw.color(0, 0, 0, 0.5f * descend);
        Draw.rect(dropPodRegion, x + Tmp.v3.x, y + Tmp.v3.y, rot - 90f);

        Draw.z(Layer.weather - 0.01f);

        if(deploy > 0f){
            Draw.color();
            drawThrusters(1 - deploy, alphaOut, podY, rot);
        }

        Draw.color();
        Draw.alpha(alphaOut);
        Drawf.spinSprite(dropPodRegion, x, y + Tmp.v2.y, rot - 90f);

        if(dropPodTeamRegion.found()){
            Draw.color(team.color);
            Draw.alpha(alphaOut);
            Drawf.spinSprite(dropPodTeamRegion, x, y + Tmp.v2.y, rot - 90f);
        }

        flame.y = podY;
        flame.draw(this);
    }

    public void drawThrusters(float frame, float alpha, float podY, float rot){
        float length = -thrusterLength * frame;
        for(int i = 0; i < 4; i++){
            var reg = i >= 2 ? thruster2Region : thruster1Region;
            var regTeam = i >= 2 ? thruster2RegionTeam : thruster1RegionTeam;
            Tmp.v1.trns(i * 90f + rot, length);
            float dx = Tmp.v1.x, dy = Tmp.v1.y;
            Draw.alpha(alpha);
            Draw.rect(reg, x + dx, y + podY + dy, i * 90 + rot);
            Draw.color(team.color);
            Draw.alpha(alpha);
            Draw.rect(regTeam, x + dx, y + podY + dy, i * 90 + rot);
            Draw.reset();
        }
    }

    public class DropFlame{
        public float baseLength = 0;
        public float maxLength = 40;
        public int divisions = 12;
        public int startParticles = 5;
        public int particlesMultiple = 3;
        float radius = 4;
        public float x, y;

        //length, radius,pan,alpha
        public float[] lengthradiusPans = {
        1.25f, 1f, 0.32f, 0.5f,
        1.05f, 1f, 0.28f, 0.58f,
        0.8f, 0.9f, 0.22f, 0.66f,
        0.65f, 0.8f, 0.2f, 0.78f,
        0.5f, 0.7f, 0.15f, 0.84f,
        0.4f, 0.6f, 0.1f, 0.9f,
        0.3f, 0.2f, 0.05f, 1f,
        };

        public void draw(AirborneSpawner drop){
            float sin = Mathf.absin(Time.time, 2f, 0.1f);
            Color color = team.color;
            float baseRotation = 90;
            float ex = drop.x + x, ey = drop.y + y;
            float realLength;
            realLength = (baseLength + Math.abs((maxLength - baseLength)) * Mathf.curve(fin(), 0, 0.25f)) *
            (1 - Mathf.curve(fin(), landingProgress1, landingProgress2 - 0.1f));

            for(int i = 0; i < lengthradiusPans.length / 4; i++){
                float alphaWave = Mathf.absin(4f, i * 0.55f) * 0.25f + 0.66f;
                float baseAlpha = lengthradiusPans[i * 4 + 3];
                Draw.color(color.cpy().a(baseAlpha * alphaWave));
                Drawf.flame(ex, ey,
                divisions,
                baseRotation,
                realLength * lengthradiusPans[i * 4] * (1f - sin),
                radius * lengthradiusPans[i * 4 + 1] * (1f + sin),
                lengthradiusPans[i * 4 + 2]
                );
            }

            float particleLife = 120;
            float particleLen = 7.5f;
            Rand rand = WHUtils.rand((long)(drop.id + 99999 + x + y));

            float progress = Mathf.clamp((realLength - baseLength) / (maxLength - baseLength), 0, 1);
            int particlesMult = (int)(1 + particlesMultiple * progress);

            float base = (Time.time / particleLife);
            for(int i = 0; i < startParticles * particlesMult; i++){
                float fin = (rand.random(1f) + base) % 1f, fout = 1f - fin, fslope = WHFx.fslope(fin);
                float len = rand.random(particleLen * 0.7f, particleLen * 1.3f) * Mathf.curve(fin, 0.2f, 0.9f);
                float centerDeg = rand.random(Mathf.pi);
                Tmp.v2.trns(baseRotation, Interp.pow3In.apply(fin) * rand.random(0, realLength) + rand.range(11),
                (((rand.random(0, radius) * (fout + 1) / 2 + 2) / (3 * fin / 7 + 1.3f) - 1) + rand.random(-radius, radius)) * Mathf.cos(centerDeg));
                float angle = Mathf.slerp(baseRotation, baseRotation - centerDeg * 5f, Interp.pow2Out.apply(fin));
                Tmp.v2.add(ex, ey);

                Draw.color(color.cpy(), Color.white, fin * 0.7f);
                Lines.stroke(Mathf.curve(fslope, 0, 0.42f) * 1.4f * Mathf.curve(fin, 0, 0.6f));
                Lines.lineAngleCenter(Tmp.v2.x, Tmp.v2.y, angle, len);

            }
        }
    }

    private void spawnFromThrusters(@Nullable Vec2[] exits) {
        hasCreatUnits = true;
        spawnedUnits.clear();
        if (Vars.net.client()) return;

        for(int i = 0; i < spawnSeq.size; i++){
            UnitType unitType = spawnSeq.get(i);
            if(!canCreateType(unitType)) continue;

            Vec2 spawnPos = exits == null ? thrusterSpawnPosition(i, spawnSeq.size, new Vec2()) : exits[i];
            if (exits == null && !WHUtils.snapToSpawnPosition(unitType, spawnPos.x, spawnPos.y, Math.max(tilesize * 3f, unitType.hitSize), spawnPos))
                continue;
            Unit spawned = spawnUnit(unitType, spawnPos.x, spawnPos.y, rotation());

            spawnedUnits.add(spawned);
            Call.spawnEffect(spawned.x, spawned.y, rotation(), unitType);
            Call.effect(WHFx.spawn, spawned.x, spawned.y, unitType.hitSize, team.color);
        }
    }

    private Vec2 thrusterSpawnPosition(int index, int total, Vec2 out){
        int side = index & 1;
        float sideAngle = rotation() + (side == 0 ? 45f : 225f);
        float distance = thrusterOffset + thrusterLength;

        out.trns(sideAngle, distance).add(x, y);

        float perSide = (total + 1f) / 2f;
        float lane = index / 2f;
        float laneCenter = (perSide - 1f) * 0.5f;
        float laneOffset = (lane - laneCenter) * thrusterSpacing;
        Tmp.v2.trns(rotation() + 90f, laneOffset);
        out.add(Tmp.v2);
        return out;
    }

    private Unit spawnUnit(UnitType unitType, float spawnX, float spawnY, float spawnRotation){
        Unit spawned = unitType.create(team);
        spawned.set(spawnX, spawnY);
        WHUtils.setSpawnRotation(spawned, spawnRotation);
        if(shieldToApply >= 0f){
            spawned.shield = shieldToApply;
        }
        if(!Double.isNaN(flagToApply)){
            spawned.flag(flagToApply);
        }
        if(!Vars.net.client()) spawned.add();
        spawned.apply(StatusEffects.unmoving, 120f);
        spawned.apply(statusEntry.effect, statusEntry.time);
        if(commandPos != null && !commandPos.isNaN()){
            if(spawned.isCommandable()){
                spawned.command().commandPosition(commandPos);
            }else{
                CommandAI ai = new CommandAI();
                ai.commandPosition(commandPos);
                spawned.controller(ai);
            }
        }

        if (onSpawned != null) {
            onSpawned.get(spawned);
        }

        toSpawn = spawned;
        Events.fire(new EventType.UnitCreateEvent(spawned, null));
        return spawned;
    }

    public boolean canCreate(){
        if(Vars.state == null || Vars.state.rules == null) return false;
        if(team == Vars.state.rules.waveTeam) return true;
        if(spawnSeq.isEmpty()) return Units.canCreate(team, type);

        for(UnitType unitType : spawnSeq){
            if(unitType != null && Units.canCreate(team, unitType)){
                return true;
            }
        }
        return false;
    }

    // 还没出舱的单位也占自动入侵额度。
    public int pendingUnits() {
        return hasCreatUnits ? 0 : spawnSeq.size;
    }

    private boolean canCreateType(UnitType unitType) {
        if (unitType == null || Vars.state == null || Vars.state.rules == null || unitType.isBanned() ||
                !unitType.supportsEnv(Vars.state.rules.env)) return false;
        return team == Vars.state.rules.waveTeam || Units.canCreate(team, unitType);
    }

    @Override
    public void write(Writes write){
        super.write(write);
        write.bool(hasDropImpact);
        write.bool(hasCreatUnits);
        write.f(lifetime);
        write.f(time);
        write.f(rotation);
        write.f(surviveTime);
        write.d(flagToApply);
        TypeIO.writeUnitType(write, type);
        TypeIO.writeTeam(write, team);
        TypeIO.writeStatus(write, statusEntry);

        TypeIO.writeVec2(write, commandPos);
        write.f(dropStartHeight);
        write.f(dropImpactDamage);
        write.f(dropImpactRadius);
        write.f(podSizeScale);
        write.f(thrusterLength);
        write.f(thrusterOffset);
        write.f(thrusterSpacing);
        write.i(spawnSeq.size);
        for(UnitType unitType : spawnSeq){
            TypeIO.writeUnitType(write, unitType);
        }
    }

    @Override
    public void read(Reads read){
        super.read(read);
        hasDropImpact = read.bool();
        hasCreatUnits = read.bool();
        lifetime = read.f();
        time = read.f();
        rotation = read.f();
        surviveTime = read.f();
        flagToApply = read.d();

        type = TypeIO.readUnitType(read);
        team = TypeIO.readTeam(read);
        statusEntry = TypeIO.readStatus(read);

        commandPos = TypeIO.readVec2(read);
        dropStartHeight = read.f();
        dropImpactDamage = read.f();
        dropImpactRadius = read.f();
        podSizeScale = read.f();
        thrusterLength = read.f();
        thrusterOffset = read.f();
        thrusterSpacing = read.f();
        spawnSeq.clear();
        int size = read.i();
        for(int i = 0; i < size; i++){
            UnitType unitType = TypeIO.readUnitType(read);
            if(unitType != null) spawnSeq.add(unitType);
        }
        if(spawnSeq.isEmpty() && type != null){
            spawnSeq.add(type);
        }
        refreshPrimaryType();

        afterRead();
    }

    @Override
    public boolean serialize(){
        return true;
    }

    @Override
    public int classId(){
        return EntityRegister.getId(AirborneSpawner.class);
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
        hasDropImpact = read.bool();
        hasCreatUnits = read.bool();
        beaconSync = read.bool(); // 沿用旧快照的空位，客户端等主机确认落地和开舱。
        lastUpdated = Time.millis();
        lifetime = read.f();
        time = read.f();
        rotation = read.f();
        surviveTime = read.f();

        type = TypeIO.readUnitType(read);
        team = TypeIO.readTeam(read);
        spawnSeq.clear();
        int size = read.i();
        for(int i = 0; i < size; i++){
            UnitType unitType = TypeIO.readUnitType(read);
            if(unitType != null) spawnSeq.add(unitType);
        }
        if(spawnSeq.isEmpty() && type != null){
            spawnSeq.add(type);
        }
        commandPos = TypeIO.readVec2(read);
        refreshPrimaryType();

        if (beaconSync && hasDropImpact && !impactPresented && isAdded()) triggerDropImpact();
        afterSync();
    }

    @Override
    public void writeSync(Writes write){
        write.f(x);
        write.f(y);
        write.bool(hasDropImpact);
        write.bool(hasCreatUnits);
        write.bool(beaconDrop());
        write.f(lifetime);
        write.f(time);
        write.f(rotation);
        write.f(surviveTime);

        TypeIO.writeUnitType(write, type);
        TypeIO.writeTeam(write, team);
        write.i(spawnSeq.size);
        for(UnitType unitType : spawnSeq){
            TypeIO.writeUnitType(write, unitType);
        }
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

    private void refreshPrimaryType(){
        if(spawnSeq.isEmpty()){
            type = type == null ? UnitTypes.alpha : type;
            spawnSeq.add(type);
            return;
        }

        UnitType first = spawnSeq.first();
        if(first == null){
            type = type == null ? UnitTypes.alpha : type;
            spawnSeq.set(0, type);
        }else{
            type = first;
        }
    }
}

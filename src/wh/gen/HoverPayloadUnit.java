package wh.gen;

import arc.Events;
import arc.audio.Sound;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.math.Angles;
import arc.math.Mathf;
import arc.scene.ui.layout.Table;
import arc.struct.Seq;
import arc.util.Time;
import arc.util.Tmp;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.io.TypeIO;
import mindustry.Vars;
import mindustry.content.Blocks;
import mindustry.content.Fx;
import mindustry.core.World;
import mindustry.entities.EntityGroup;
import mindustry.entities.Units;
import mindustry.game.EventType.PayloadDropEvent;
import mindustry.game.EventType.PickupEvent;
import mindustry.gen.*;
import mindustry.graphics.Layer;
import mindustry.graphics.Trail;
import mindustry.world.Build;
import mindustry.world.Tile;
import mindustry.world.blocks.environment.Floor;
import mindustry.world.blocks.payloads.BuildPayload;
import mindustry.world.blocks.payloads.Payload;
import mindustry.world.blocks.payloads.UnitPayload;
import wh.graphics.trail.TrailF;
import wh.util.struct.SeqF;

import static mindustry.Vars.world;

public class HoverPayloadUnit extends ElevationMoveUnit implements Payloadc, WaterMovec{
    public Seq<Payload> payloads = new SeqF<>();
    public float LandSpeedMultiplier = 0.7f;
    protected transient Trail tleft = new TrailF(1);
    protected transient Color trailColor = Blocks.water.mapColor.cpy().mul(1.5F);
    protected transient Trail tright = new TrailF(1);

    @Override
    public int classId(){
        return EntityRegister.getId(HoverPayloadUnit.class);
    }

    @Override
    public Seq<Payload> payloads(){
        return payloads;
    }

    @Override
    public boolean canDropPayload() {
        if (payloads.isEmpty()) return false;

        Payload payload = payloads.peek();
        Tile on = tileOn();

        if (on != null && on.build != null && on.build.team == team && on.build.acceptPayload(on.build, payload))
            return true;

        if (payload instanceof BuildPayload b) {
            Building tile = b.build;
            int tx = World.toTile(x - tile.block.offset), ty = World.toTile(y - tile.block.offset);
            on = Vars.world.tile(tx, ty);
            return on != null && Build.validPlace(tile.block, tile.team, tx, ty, tile.rotation, false);
        } else if (payload instanceof UnitPayload p) {
            return canDropUnit(p.unit, x, y);
        }
        return false;
    }

    @Override
    public void payloads(Seq<Payload> payloads){
        this.payloads = payloads;
    }

    @Override
    public boolean canPickup(Building build){
        return false;
    }

    @Override
    public boolean canPickup(Unit unit){
        return type.pickupUnits && payloadUsed() + unit.hitSize * unit.hitSize <= type.payloadCapacity + 0.001F && unit.team == team() && unit.isAI();
    }

    @Override
    public boolean canPickupPayload(Payload pay){
        return payloadUsed() + pay.size() * pay.size() <= type.payloadCapacity + 0.001F && (type.pickupUnits || !(pay instanceof UnitPayload));
    }

    @Override
    public boolean dropBlock(BuildPayload payload){
        return false;
    }

    @Override
    public boolean dropLastPayload(){
        if (payloads.isEmpty() || !tryDropPayload(payloads.peek())) return false;
        payloads.pop();
        return true;
    }

    private boolean canDropUnit(Unit unit, float dropX, float dropY) {
        return unit.canPass(World.toTile(dropX), World.toTile(dropY)) &&
                Units.count(x, y, unit.physicSize(), other -> other.isGrounded() && other.hitSize > 14f) <= 1;
    }

    @Override
    public boolean dropUnit(UnitPayload payload){
        Unit u = payload.unit;
        Tmp.v1.rnd(Mathf.random(2f));
        float dropX = x + Tmp.v1.x, dropY = y + Tmp.v1.y;
        if (!canDropUnit(u, dropX, dropY)) return false;
        Fx.unitDrop.at(this);
        if(Vars.net.client()) return true;
        u.set(dropX, dropY);
        u.rotation(rotation);
        u.id = EntityGroup.nextId();
        if(!u.isAdded()) u.team.data().updateCount(u.type, -1);
        u.add();
        u.unloaded();
        Events.fire(new PayloadDropEvent(this, u));
        return true;
    }

    public boolean hasPayload(){
        return payloads.size > 0;
    }

    @Override
    public boolean tryDropPayload(Payload payload){
        Tile on = tileOn();
        if(Vars.net.client() && payload instanceof UnitPayload u){
            Vars.netClient.clearRemovedEntity(u.unit.id);
        }
        if(on != null && on.build != null && on.build.team == team && on.build.acceptPayload(on.build, payload)){
            Fx.unitDrop.at(on.build);
            on.build.handlePayload(on.build, payload);
            return true;
        }
        if(payload instanceof BuildPayload b){
            return dropBlock(b);
        }else if(payload instanceof UnitPayload p){
            return dropUnit(p);
        }
        return false;
    }

    public float payloadUsed(){
        return payloads.sumf(p -> p.size() * p.size());
    }

    public void addPayload(Payload load){
        payloads.add(load);
    }

    public void contentInfo(Table table, float itemSize, float width){
        table.clear();
        table.top().left();
        float pad = 0;
        int items = payloads.size;
        if(itemSize * items + pad * items > width){
            pad = (width - (itemSize) * items) / items;
        }
        for(Payload p : payloads){
            table.image(p.icon()).size(itemSize).padRight(pad);
        }
    }

    @Override
    public void destroy(){
        if(Vars.state.rules.unitPayloadsExplode) payloads.each(Payload::destroyed);
        super.destroy();
    }

    @Override
    public void pickup(Building tile){
        // 只允许主动拾取单位。
    }

    @Override
    public void pickup(Unit unit){
        if(unit.isAdded()) unit.team.data().updateCount(unit.type, 1);
        unit.remove();
        addPayload(new UnitPayload(unit));
        Fx.unitPickup.at(unit);
        if(Vars.net.client()){
            Vars.netClient.clearRemovedEntity(unit.id);
        }
        Events.fire(new PickupEvent(this, unit));
    }

    @Override
    public void playPayloadDropSound(Payload payload) {
        Sound dropSound =
                payload.size() <= 12f ? Sounds.payloadDrop1 :
                        payload.size() <= 20f ? Sounds.payloadDrop2 :
                                Sounds.payloadDrop3;
        dropSound.at(self(), Mathf.random(0.9f, 1.1f));
    }

    public boolean onLiquid(){
        Tile tile = tileOn();
        return tile != null && tile.floor().isLiquid;
    }

    @Override
    public void add(){
        super.add();
        tleft.clear();
        tright.clear();
    }

    @Override
    public void draw(){
        super.draw();
        drawTrail();
    }

    public void drawTrail(){
        float z = Draw.z();
        Draw.z(Layer.debris);
        Tile tile = tileOn();
        Floor floor = tile == null ? Blocks.air.asFloor() : tile.floor();
        Color color = Tmp.c1.set(floor.mapColor.equals(Color.black) ? Blocks.water.mapColor : floor.mapColor).mul(1.5F);
        trailColor.lerp(color, Mathf.clamp(Time.delta * 0.04F));
        tleft.draw(trailColor, type.trailScl);
        tright.draw(trailColor, type.trailScl);
        Draw.z(z);
    }

    @Override
    public float floorSpeedMultiplier(){
        Floor on = isFlying() || type.hovering ? Blocks.air.asFloor() : floorOn();
        float liquidSpeed = onLiquid() ? 1 : LandSpeedMultiplier;
        return (float)Math.pow(on.speedMultiplier, type.floorMultiplier) * liquidSpeed * speedMultiplier;
    }

    @Override
    public void update(){
        super.update();

        boolean showTrail = !isFlying() && onLiquid();
        for(int i = 0; i < 2; i++){
            Trail t = i == 0 ? tleft : tright;
            t.length = type.trailLength;
            int sign = i == 0 ? -1 : 1;
            float cx = Angles.trnsx(rotation - 90, type.waveTrailX * sign, type.waveTrailY) + x;
            float cy = Angles.trnsy(rotation - 90, type.waveTrailX * sign, type.waveTrailY) + y;
            t.update(cx, cy, showTrail && world.floorWorld(cx, cy).isLiquid ? 1 : 0);
        }
    }

    @Override
    public void read(Reads read){
        super.read(read);

        int count = read.i();
        payloads.clear();
        for (int i = 0; i < count; i++) {
            Payload payload = TypeIO.readPayload(read);
            if (payload != null) payloads.add(payload);
        }
    }

    @Override
    public void write(Writes write){
        super.write(write);
        write.i(payloads.size);
        for (Payload payload : payloads) TypeIO.writePayload(write, payload);
    }
}

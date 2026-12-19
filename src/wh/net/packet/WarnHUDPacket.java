package wh.net.packet;

import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.game.Team;
import mindustry.net.Packet;
import wh.entities.event.raid.ui.RaidWarningHud;

public class WarnHUDPacket extends Packet{
    public String name;
    public String text;
    public float time;
    public float range;
    public float sourceX;
    public float sourceY;
    public float targetX;
    public float targetY;
    public int teamID = -1;
    public int count;
    public String aircraft = "";
    public float[] impactPoints = {};

    private byte[] data = NODATA;

    public WarnHUDPacket() {
    }

    public WarnHUDPacket(String name, String text, float time, float range, float sx, float sy, float tx, float ty, Team attacker) {
        this.name = name == null ? "" : name;
        this.text = text == null ? "" : text;
        this.time = time;
        this.range = range;
        sourceX = sx;
        sourceY = sy;
        targetX = tx;
        targetY = ty;
        teamID = attacker == null ? -1 : attacker.id;
    }

    @Override
    public void write(Writes write){
        write.str(name);
        write.str(text);
        write.f(time);
        write.f(range);
        write.f(sourceX);
        write.f(sourceY);
        write.f(targetX);
        write.f(targetY);
        write.s(teamID);
        write.s(count);
        write.str(aircraft);
        write.s(impactPoints.length);
        for (float point : impactPoints) write.f(point);
    }

    @Override
    public void read(Reads read, int length){
        data = read.b(length);
    }

    @Override
    public void handled(){
        BAIS.setBytes(data);
        name = READ.str();
        text = READ.str();
        time = READ.f();
        range = READ.f();
        sourceX = READ.f();
        sourceY = READ.f();
        targetX = READ.f();
        targetY = READ.f();
        teamID = BAIS.available() >= 2 ? READ.s() : -1;
        if (BAIS.available() > 0) {
            count = READ.us();
            aircraft = READ.str();
            impactPoints = new float[READ.us()];
            for (int i = 0; i < impactPoints.length; i++) impactPoints[i] = READ.f();
        }
    }

    @Override
    public boolean allow(boolean server) {
        return !server;
    }

    @Override
    public void handleClient(){
        RaidWarningHud.clientAlertHud(this);
    }

}

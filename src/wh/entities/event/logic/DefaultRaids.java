package wh.entities.event.logic;

import arc.scene.ui.layout.Table;
import mindustry.logic.LAssembler;
import mindustry.logic.LCategory;
import mindustry.logic.LExecutor;
import mindustry.logic.LStatement;
import wh.entities.event.raid.RaidEvents;

/**
 * WH parser (prefixed to avoid mod conflicts):
 * wh-defaultraids <flag> <timer> <alertTime> <raidTime> <bulletDamage> <bulletSpeed> <bulletCount> <inaccuracy>
 */
public class DefaultRaids extends LStatement{
    public String flag = "turret";
    public String timer = "event-timer";
    public String alertTime = "30";
    public String raidTime = "5";
    public String bulletDamage = "-1";
    public String bulletSpeed = "1";
    public String bulletCount = "2";
    public String inaccuracy = "10";

    public DefaultRaids(String[] tokens){
        if(tokens.length > 1) flag = tokens[1];
        if(tokens.length > 2) timer = tokens[2];
        if(tokens.length > 3) alertTime = tokens[3];
        if(tokens.length > 4) raidTime = tokens[4];
        if(tokens.length > 5) bulletDamage = tokens[5];
        if(tokens.length > 6) bulletSpeed = tokens[6];
        if(tokens.length > 7) bulletCount = tokens[7];
        if(tokens.length > 8) inaccuracy = tokens[8];
    }

    public DefaultRaids(){
    }


    @Override
    public void build(Table table){
        table.table(t -> {
            t.add("Executor Flag: ");
            fields(t, flag, str -> flag = str).width(180f);
        }).left().row();

        table.table(t -> {
            t.add("Timer Name: ");
            fields(t, timer, str -> timer = str).width(180f);
        }).left().row();

        table.table(t -> {
            t.add("Alert(s): ");
            fields(t, alertTime, str -> alertTime = str);
            t.add(" Raid(s): ");
            fields(t, raidTime, str -> raidTime = str);
        }).left().row();

        table.table(t -> {
            t.add("Bullet Damage: ");
            fields(t, bulletDamage, str -> bulletDamage = str);
        }).left().row();

        table.table(t -> {
            t.add("Bullet Speed: ");
            fields(t, bulletSpeed, str -> bulletSpeed = str);
        }).left().row();

        table.table(t -> {
            t.add("Raid Count: ");
            fields(t, bulletCount, str -> bulletCount = str);
        }).left().row();

        table.table(t -> {
            t.add("Inaccuracy Radius(tiles): ");
            fields(t, inaccuracy, str -> inaccuracy = str);
        }).left();
    }

    @Override
    public boolean privileged(){
        return true;
    }

    @Override
    public LCategory category(){
        return WHLogicStatements.autoTriggerCategory;
    }

    @Override
    public void write(StringBuilder builder){
        builder.append("wh-defaultraids").append(" ")
        .append(flag).append(" ").append(timer).append(" ")
        .append(alertTime).append(" ").append(raidTime).append(" ")
        .append(bulletDamage).append(" ").append(bulletSpeed).append(" ")
        .append(bulletCount).append(" ").append(inaccuracy);
    }

    @Override
    public LExecutor.LInstruction build(LAssembler builder){
        var damage = builder.var(bulletDamage);
        var speed = builder.var(bulletSpeed);
        var count = builder.var(bulletCount);
        var spread = builder.var(inaccuracy);
        return new RaidLogicAdapter(builder.var(flag), builder.var(timer), builder.var(alertTime), builder.var(raidTime)) {
            @Override
            boolean submit(String key, float warning, float duration, String request) {
                return RaidEvents.requestBombardment(key, warning, duration, damage.numf(), speed.numf(), count.numi(), spread.numf(), request);
            }
        };
    }
}

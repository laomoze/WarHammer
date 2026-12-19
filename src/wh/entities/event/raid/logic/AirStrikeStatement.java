package wh.entities.event.raid.logic;

import arc.scene.ui.layout.Table;
import mindustry.logic.LAssembler;
import mindustry.logic.LCategory;
import mindustry.logic.LExecutor;
import mindustry.type.UnitType;
import wh.content.WHUnitTypes;
import wh.entities.event.logic.WHLogicStatements;
import wh.entities.event.raid.RaidConfig;
import wh.entities.event.raid.RaidEvents;
import wh.util.struct.SeqF;

public class AirStrikeStatement extends RaidStatement {
    public String flag = "\"air-strike-request\"", timer = "\"air-strike\"", warning = "20";
    public String unit = RaidConfig.defaultAirStrikeUnit;
    public String count = RaidConfig.defaultAirStrikeCount;
    public String duration = Float.toString(RaidConfig.defaultAirStrikeDuration), damage = "1";

    public AirStrikeStatement() {
    }

    public AirStrikeStatement(String[] tokens) {
        if (tokens.length > 1) flag = tokens[1];
        if (tokens.length > 2) timer = tokens[2];
        if (tokens.length > 3) unit = tokens[3];
        if (tokens.length > 4) count = tokens[4];
        if (tokens.length > 5) warning = tokens[5];
        if (tokens.length > 6) duration = tokens[6];
        if (tokens.length > 7) damage = tokens[7];
    }

    @Override
    public boolean privileged() {
        return true;
    }

    @Override
    public LCategory category() {
        return WHLogicStatements.autoTriggerCategory;
    }

    @Override
    public void build(Table table) {
        table.add("@wh.raid.logic.request");
        fields(table, flag, text -> flag = text).width(165f);
        table.row();
        table.add("@wh.raid.logic.timer");
        fields(table, timer, text -> timer = text).width(165f);
        table.row();
        table.add("@wh.raid.logic.planes");
        table.table(row -> {
            pickField(row, "aircraft", unit, text -> unit = text, 155f, (button, selected) ->
                    showContentPicker(button, SeqF.with(WHUnitTypes.airRaiderS, WHUnitTypes.airRaiderM, WHUnitTypes.airRaiderB),
                            null, selected));
            fields(row, count, text -> count = text).width(58f);
        }).left();
        table.row();
        table.add("@wh.raid.logic.warning");
        fields(table, warning, text -> warning = text);
        table.row();
        table.add("@wh.raid.logic.launch-duration");
        fields(table, duration, text -> duration = text);
        table.row();
        table.add("@wh.raid.logic.damage-scale");
        fields(table, damage, text -> damage = text);
    }

    @Override
    public void write(StringBuilder builder) {
        builder.append("wh-air-strike ").append(flag).append(' ').append(timer).append(' ')
                .append(unit).append(' ').append(count).append(' ').append(warning)
                .append(' ').append(duration).append(' ').append(damage);
    }

    @Override
    public LExecutor.LInstruction build(LAssembler assembler) {
        var type = assembler.var(unit);
        var amount = assembler.var(count);
        var scale = assembler.var(damage);
        return new RaidLogicAdapter(assembler.var(flag), assembler.var(timer), assembler.var(warning), assembler.var(duration)) {
            @Override
            boolean submit(String key, float warning, float duration, String request) {
                return type.obj() instanceof UnitType unit
                        && RaidEvents.requestAirStrike(key, warning, duration, unit, amount.numi(), scale.numf(), request);
            }
        };
    }
}

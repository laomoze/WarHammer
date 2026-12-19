package wh.entities.event.raid.logic;

import arc.scene.ui.layout.Table;
import mindustry.Vars;
import mindustry.logic.LAssembler;
import mindustry.logic.LCategory;
import mindustry.logic.LExecutor;
import mindustry.type.UnitType;
import mindustry.ui.Styles;
import wh.entities.event.logic.WHLogicStatements;
import wh.entities.event.raid.InvasionArrival;
import wh.entities.event.raid.RaidConfig;
import wh.entities.event.raid.RaidEvents;

import static mindustry.Vars.state;

public class DefaultWarpInvasion extends RaidStatement {
    public String flag = "\"warp-request\"", warning = "25";
    public String unit = RaidConfig.defaultWarpUnit;
    public String count = RaidConfig.defaultWarpCount;
    public String arrival = "\"warp\"";

    public DefaultWarpInvasion() {
    }

    public DefaultWarpInvasion(String[] tokens) {
        if (tokens.length > 1) flag = tokens[1];
        if (tokens.length > 2) unit = tokens[2];
        if (tokens.length > 3) count = tokens[3];
        if (tokens.length > 4) warning = tokens[4];
        if (tokens.length > 5 && tokens[5] != null && !tokens[5].trim().isEmpty()) arrival = tokens[5];
    }

    @Override
    public void build(Table table) {
        table.add("Request flag: ");
        fields(table, flag, text -> flag = text).width(165f);
        table.row();
        table.add("@wh.raid.logic.unit-count");
        table.table(row -> {
            pickField(row, "warp-unit", unit, text -> unit = text, 155f, (button, selected) ->
                    showContentPicker(button, Vars.content.units().select(type -> !type.internal && !type.isHidden()),
                            null, selected));
            fields(row, count, text -> count = text).width(58f);
        }).left();
        table.row();
        table.add("Warning (s): ");
        fields(table, warning, text -> warning = text);
        table.row();
        table.add("@wh.raid.logic.arrival");
        pickField(table, "arrival", arrival, text -> arrival = text, 125f, (button, selected) ->
                showSelectTable(button, (list, hide) -> {
                    for (String mode : new String[]{"warp", "drop"}) {
                        var option = list.button("@wh.raid.logic.arrival." + mode, Styles.logict, () -> {
                            selected.get("\"" + mode + "\"");
                            hide.run();
                        }).growX().height(34f).get();
                        option.name = "wh-raid-arrival-" + mode;
                        list.row();
                    }
                }));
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
    public void write(StringBuilder builder) {
        builder.append("wh-default-warp ").append(flag).append(' ').append(unit).append(' ').append(count).append(' ').append(warning).append(' ').append(arrival);
    }

    @Override
    public LExecutor.LInstruction build(LAssembler assembler) {
        var flagVar = assembler.var(flag);
        var unitVar = assembler.var(unit);
        var countVar = assembler.var(count);
        var warningVar = assembler.var(warning);
        var arrivalVar = assembler.var(arrival);
        return executor -> {
            if (!RaidLogicAdapter.worldProcessor(executor)) return;
            String request = RaidLogicAdapter.flagKey(flagVar);
            if (request.isEmpty() || !state.rules.objectiveFlags.contains(request)) return;
            if (unitVar.obj() instanceof UnitType type) {
                String mode = RaidLogicAdapter.flagKey(arrivalVar);
                InvasionArrival route = mode.equalsIgnoreCase("drop") ? InvasionArrival.groundDrop :
                        mode.equalsIgnoreCase("warp") ? type.flying ? InvasionArrival.airWarp : InvasionArrival.groundWarp : null;
                if (RaidEvents.requestInvasion(type, countVar.numi(), route, warningVar.numf()))
                    state.rules.objectiveFlags.remove(request);
            }
        };
    }
}

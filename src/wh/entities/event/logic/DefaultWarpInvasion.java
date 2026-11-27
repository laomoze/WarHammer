package wh.entities.event.logic;

import arc.scene.ui.layout.Table;
import mindustry.logic.LAssembler;
import mindustry.logic.LCategory;
import mindustry.logic.LExecutor;
import mindustry.logic.LStatement;
import mindustry.type.UnitType;
import wh.entities.event.raid.InvasionArrival;
import wh.entities.event.raid.RaidEvents;

import static mindustry.Vars.state;

public class DefaultWarpInvasion extends LStatement {
    public String flag = "\"warp-request\"", unit = "@wh-m1", count = "1", warning = "25";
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
        table.add("Unit / count: ");
        fields(table, unit, text -> unit = text).width(108f);
        fields(table, count, text -> count = text);
        table.row();
        table.add("Warning (s): ");
        fields(table, warning, text -> warning = text);
        table.row();
        table.add("Arrival (warp / drop): ");
        fields(table, arrival, text -> arrival = text);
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

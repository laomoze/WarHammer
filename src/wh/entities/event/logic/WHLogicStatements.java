package wh.entities.event.logic;

import arc.func.Func;
import arc.func.Prov;
import mindustry.gen.LogicIO;
import mindustry.graphics.Pal;
import mindustry.logic.LAssembler;
import mindustry.logic.LCategory;
import mindustry.logic.LStatement;
import wh.entities.event.logic.actionLogic.ActionStatements;
import wh.entities.event.raid.logic.*;

public class WHLogicStatements{
    public static LCategory autoTriggerCategory;

    public static void load(){
        autoTriggerCategory = new LCategory("wh-autotrigger", Pal.surge.cpy().lerp(Pal.gray, 0.25f));

        registerStatement("wh-defaultraids", DefaultRaids::new, DefaultRaids::new);
        registerStatement("wh-raidcontrol", RaidControl::new, RaidControl::new);
        registerStatement("defaultairraid", DefaultAirborneRaid::new, DefaultAirborneRaid::new);
        registerStatement("wh-default-warp", DefaultWarpInvasion::new, DefaultWarpInvasion::new);
        registerStatement("wh-air-strike", AirStrikeStatement::new, AirStrikeStatement::new);
        registerStatement("wh-lost-supply", LostSupplyStatement::new, LostSupplyStatement::new);

        registerStatement("wh-raid-unit", WHRaidUnitStatement::new, WHRaidUnitStatement::new);

        // 保留旧版写出的指令别名，已有地图还能读取。
        LAssembler.customParsers.put("wh-default-airborn", DefaultAirborneRaid::new);
        ActionStatements.load();
    }

    public static void registerStatement(String name, Func<String[], LStatement> parser, Prov<LStatement> provider){
        LAssembler.customParsers.put(name, parser);
        LogicIO.allStatements.addUnique(provider);
    }
}

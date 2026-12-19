package wh.entities.abilities;

import mindustry.gen.Unit;

/**
 * 在能力初始化时向 WHEvents 登记范围，回调时再按自身范围判断。
 */
public interface AllyDeathListener{
    void onAllyDeath(Unit unit, Unit deadAlly);
}

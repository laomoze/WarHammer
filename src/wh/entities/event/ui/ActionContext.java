package wh.entities.event.ui;

import mindustry.Vars;
import wh.entities.event.logic.actionLogic.CutsceneControl;

/**
 * 事件动作的共享上下文。
 * 当前仅维护一个全局过场 UI 实例。
 */
public final class ActionContext{
    public static final CutsceneControl cutscene = new CutsceneControl();
    // 专服只更新剧情逻辑，不创建界面控件。
    public static final WHCutsceneUI cutsceneUI = Vars.headless ? null : new WHCutsceneUI();

    private ActionContext(){
    }
}

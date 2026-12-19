package wh.ui.hologram;

import arc.Core;
import arc.Events;
import arc.func.Boolp;
import arc.func.Cons;
import arc.math.Interp;
import arc.scene.actions.Actions;
import arc.scene.event.Touchable;
import arc.scene.ui.layout.Cell;
import arc.scene.ui.layout.Scl;
import arc.scene.ui.layout.Table;
import mindustry.Vars;
import mindustry.game.EventType.ResetEvent;
import mindustry.game.EventType.WorldLoadEvent;

public final class HologramNotice extends Table {
    public static final float enterDuration = 0.24f, exitDuration = 0.4f;
    private static int worldVersion;

    static {
        Events.on(ResetEvent.class, event -> worldVersion++);
        Events.on(WorldLoadEvent.class, event -> worldVersion++);
    }

    private final Table card;
    private final Cell<Table> slot;
    private final float preferredWidth, mobileWidth;
    private Cons<Boolean> reflow;
    private boolean configured, compact, portrait, closing;
    private float lastWidth = -1f, lastHeight = -1f, lastScale = -1f;

    public HologramNotice(Table card, float preferredWidth, float mobileWidth) {
        this.card = card;
        this.preferredWidth = preferredWidth;
        this.mobileWidth = mobileWidth;
        setFillParent(true);
        top();
        touchable = Touchable.childrenOnly;
        card.color.a = 0f;
        card.actions(Actions.fadeIn(enterDuration, Interp.fade));
        slot = add(card);
    }

    public void reflow(Cons<Boolean> reflow) {
        this.reflow = reflow;
        configured = false;
    }

    public void hold(float seconds) {
        actions(Actions.delay(enterDuration + seconds, Actions.run(this::dismiss)));
    }

    // 进场动画播到一半时，点击也要能收起。
    public void dismiss() {
        if (closing) return;
        closing = true;
        card.touchable = Touchable.disabled;
        card.clearActions();
        card.actions(Actions.sequence(Actions.fadeOut(exitDuration, Interp.fade), Actions.remove(this)));
    }

    public void mount(Boolp active) {
        int version = worldVersion;
        update(() -> {
            if (version != worldVersion || !Vars.state.isGame()) remove();
            else if (active != null && !active.get()) dismiss();
        });
        visible(() -> Vars.ui == null || Vars.ui.hudfrag == null || Vars.ui.hudfrag.shown);
        if (Vars.ui != null && Vars.ui.hudGroup != null) Vars.ui.hudGroup.addChild(this);
        else Core.scene.add(this);
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        if (parent == null) return;
        validate();
        float scale = Scl.scl(), uiWidth = getWidth() / scale, uiHeight = getHeight() / scale;
        boolean vertical = getHeight() > getWidth();
        float width = Vars.mobile ? Math.min(mobileWidth, uiWidth * (vertical ? 0.88f : 0.7f)) : preferredWidth;
        float availableWidth = Math.max(1f, Math.min(width, uiWidth - 28f));
        boolean narrow = Vars.mobile ? availableWidth < 270f : uiWidth < 560f;
        if (!configured || compact != narrow || portrait != vertical || scale != lastScale) {
            compact = narrow;
            portrait = vertical;
            if (reflow != null) reflow.get(compact);
            configured = true;
            invalidateHierarchy();
        }
        if (lastWidth != getWidth() || lastHeight != getHeight() || lastScale != scale) {
            slot.width(availableWidth);
            marginLeft(14f).marginRight(14f).marginBottom(12f);
            lastWidth = getWidth();
            lastHeight = getHeight();
            lastScale = scale;
            invalidateHierarchy();
        }
        // 父容器已经扣除了刘海和系统栏占用的区域。
        float top = Math.min(Vars.mobile ? (portrait ? 68f : 44f) : 86f,
                Math.max(12f, uiHeight - card.getPrefHeight() / scale - 12f));
        if (Math.abs(getMarginTop() / scale - top) > 0.5f) {
            marginTop(top);
            invalidateHierarchy();
        }
        card.translation.y = Scl.scl(10f) * (1f - card.color.a);
    }
}

package wh.ui;

import arc.func.Cons;
import arc.math.Interp;
import arc.math.Mathf;
import arc.scene.event.Touchable;
import arc.scene.ui.layout.Cell;
import arc.scene.ui.layout.Scl;
import arc.scene.ui.layout.Table;
import mindustry.Vars;

/**
 * Shared safe-area layout and motion for HUD notification cards.
 */
public final class HologramNotice extends Table {
    public static final float enterDuration = 0.24f, exitDuration = 0.4f;
    private final Table card;
    private final Cell<Table> slot;
    private final float preferredWidth, mobileWidth;
    private Cons<Boolean> reflow;
    private boolean configured, compact, portrait, closing;
    private float age, exitTime, exitAlpha, hold = -1f;
    private float lastWidth = -1f, lastHeight = -1f, lastScale = -1f;

    public HologramNotice(Table card, float preferredWidth, float mobileWidth) {
        this.card = card;
        this.preferredWidth = preferredWidth;
        this.mobileWidth = mobileWidth;
        setFillParent(true);
        top();
        touchable = Touchable.childrenOnly;
        card.color.a = 0f;
        slot = add(card);
    }

    public void reflow(Cons<Boolean> reflow) {
        this.reflow = reflow;
        configured = false;
    }

    public void hold(float seconds) {
        hold = seconds;
    }

    /**
     * Both timeout and input use the same exit, including a click during entry.
     */
    public void dismiss() {
        if (closing) return;
        closing = true;
        exitAlpha = card.color.a;
        card.touchable = Touchable.disabled;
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
        // The parent already excludes Scene's safe insets (notch / system bars).
        float top = Math.min(Vars.mobile ? (portrait ? 68f : 44f) : 86f,
                Math.max(12f, uiHeight - card.getPrefHeight() / scale - 12f));
        if (Math.abs(getMarginTop() / scale - top) > 0.5f) {
            marginTop(top);
            invalidateHierarchy();
        }
        age += delta;
        if (!closing && hold >= 0f && age >= enterDuration + hold) dismiss();
        if (closing) {
            exitTime += delta;
            card.color.a = exitAlpha * (1f - Interp.fade.apply(Mathf.clamp(exitTime / exitDuration)));
        } else {
            card.color.a = Interp.fade.apply(Mathf.clamp(age / enterDuration));
        }
        card.translation.y = Scl.scl(10f) * (1f - card.color.a);
        if (closing && exitTime >= exitDuration) remove();
    }
}

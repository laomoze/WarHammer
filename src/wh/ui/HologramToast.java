package wh.ui;

import arc.Core;
import arc.audio.Sound;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.scene.event.Touchable;
import arc.scene.style.Drawable;
import arc.scene.ui.Label;
import arc.scene.ui.layout.Scl;
import arc.scene.ui.layout.Table;
import mindustry.Vars;
import mindustry.game.Rules;
import mindustry.gen.Icon;
import mindustry.ui.Styles;
import wh.entities.event.objective.WHObjectiveUI;

import static wh.ui.HologramPalette.muted;
import static wh.ui.HologramPalette.signal;

/**
 * A dismissible HUD message sharing the briefing panel's holographic surface.
 */
public final class HologramToast {
    private HologramToast() {
    }

    public static float duration() {
        return HologramNotice.enterDuration + (Vars.mobile ? 5f : 4f) + HologramNotice.exitDuration;
    }

    public static void show(Drawable icon, String text, Sound sound, Color iconColor) {
        if (Vars.headless || Core.scene == null || !Vars.state.isGame()) return;
        Rules rules = Vars.state.rules;
        Table card = new Table() {
            private final Color shade = new Color();

            @Override
            protected void drawBackground(float x, float y) {
                WHObjectiveUI.drawGlass(x, y, x + width, y + height, Scl.scl(9f), parentAlpha * color.a, shade, false);
                Draw.reset();
            }
        };
        card.name = "wh-hologram-toast-card";
        card.touchable = Touchable.enabled;
        HologramNotice root = new HologramNotice(card, 520f, 320f);
        root.name = "wh-hologram-toast";
        root.hold(Vars.mobile ? 5f : 4f);
        card.clicked(root::dismiss);
        root.reflow(compact -> {
            card.clearChildren();
            if (Vars.mobile) {
                card.margin(5f, 10f, 5f, 8f);
                if (icon != null && !compact) {
                    var image = card.image(icon).size(24f).padRight(9f).get();
                    image.name = "wh-hologram-toast-icon";
                    image.setColor(iconColor == null ? signal : iconColor);
                }
                Label message = card.add(text == null ? "" : text).fontScale(compact ? 0.88f : 0.92f).color(signal).left().growX().minWidth(0f).get();
                message.name = "wh-hologram-toast-message";
                message.setWrap(true);
                addClose(card, root, 16f, 48f);
                return;
            }
            card.margin(8f, 16f, 16f, 16f);
            Label channel = card.add(Core.bundle.get("wh.toast.channel")).fontScale(0.82f).color(muted).left().growX().minWidth(0f).get();
            channel.setEllipsis(true);
            addClose(card, root, 20f, 40f);
            card.row();
            card.table(body -> {
                if (icon != null) {
                    var image = body.image(icon).size(compact ? 40f : 44f).padRight(compact ? 12f : 16f).top().get();
                    image.name = "wh-hologram-toast-icon";
                    image.setColor(iconColor == null ? signal : iconColor);
                }
                Label message = body.add(text == null ? "" : text).fontScale(1.12f).color(signal).left().growX().minWidth(0f).get();
                message.name = "wh-hologram-toast-message";
                message.setWrap(true);
            }).colspan(2).growX().minWidth(0f).padTop(2f);
        });
        root.update(() -> {
            if (Vars.state.rules != rules || !Vars.state.isGame()) {
                root.remove();
                return;
            }
        });
        root.visible(() -> Vars.ui == null || Vars.ui.hudfrag == null || Vars.ui.hudfrag.shown);
        if (Vars.ui != null && Vars.ui.hudGroup != null) Vars.ui.hudGroup.addChild(root);
        else Core.scene.add(root);
        if (sound != null) sound.play();
    }

    private static void addClose(Table card, HologramNotice root, float iconSize, float touchSize) {
        var close = card.button(Icon.cancel, Styles.emptyi, iconSize, root::dismiss).size(touchSize).padLeft(Vars.mobile ? 2f : 8f).get();
        close.name = "wh-hologram-toast-close";
        close.getImage().setColor(signal);
        close.addListener(new arc.scene.ui.Tooltip(table -> table.add(Core.bundle.get("wh.toast.dismiss"))));
    }
}

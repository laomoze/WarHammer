package wh.entities.event.ui;

import arc.Core;
import arc.func.Boolp;
import arc.func.Floatp;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.scene.event.Touchable;
import arc.scene.ui.Label;
import arc.scene.ui.layout.Scl;
import arc.scene.ui.layout.Table;
import arc.util.Strings;
import mindustry.Vars;
import mindustry.game.Rules;
import mindustry.gen.Icon;
import mindustry.ui.Styles;
import wh.content.WHContent;
import wh.core.WarHammerMod;
import wh.entities.event.objective.WHObjectiveUI;
import wh.ui.HologramNotice;

import static wh.ui.HologramPalette.*;

/**
 * A game HUD warning independent of cutscene text, curtains and action queues.
 */
public final class RaidWarningBanner {
    public enum Kind {bombardment, invasion, airborne}

    private static Table mounted;

    private RaidWarningBanner() {
    }

    public static void show(Kind kind, TextureRegion icon, String heading, String detail, Color tint, float duration, Floatp remaining, Boolp active) {
        if (Vars.headless || Core.scene == null) return;
        if (mounted != null) mounted.remove();
        Rules rules = Vars.state.rules;
        Table card = new Table() {
            private final Color shade = new Color();

            @Override
            protected void drawBackground(float x, float y) {
                float alpha = parentAlpha * color.a;
                float u = Scl.scl(1f), top = y + height;
                WHObjectiveUI.drawGlass(x, y, x + width, top, 10f * u, alpha, shade, false);
                if (!Vars.mobile) {
                    Draw.color(phosphor, 0.2f * alpha);
                    Lines.stroke(u);
                    Lines.line(x + 16f * u, top - 54f * u, x + width - 16f * u, top - 54f * u);
                }
                float fraction = Mathf.clamp(remaining.get() / Math.max(1f, duration));
                Draw.color(tint, 0.22f * alpha);
                Fill.rect(x + width / 2f, y + 9f * u, width - 28f * u, 3f * u);
                Draw.color(tint, 0.85f * alpha);
                Fill.rect(x + 14f * u + (width - 28f * u) * fraction / 2f, y + 9f * u,
                        (width - 28f * u) * fraction, 3f * u);
                Draw.reset();
            }
        };
        card.name = "wh-raid-warning-card";
        card.touchable = Touchable.enabled;
        HologramNotice root = new HologramNotice(card, 580f, 360f);
        root.name = "wh-raid-warning";
        card.clicked(root::dismiss);
        root.reflow(compact -> {
            card.clearChildren();
            if (Vars.mobile) {
                card.margin(4f, 10f, 15f, 8f);
                card.table(header -> {
                    if (!compact) header.image(WHContent.safeRegion(icon)).size(24f).color(tint).padRight(8f);
                    Label title = header.add(heading).fontScale(compact ? 0.88f : 0.94f).color(signal).left().growX().minWidth(0f).get();
                    title.name = "wh-raid-warning-heading";
                    title.setWrap(true);
                    var close = header.button(Icon.cancel, Styles.emptyi, 16f, root::dismiss).size(48f).padLeft(2f).get();
                    close.name = "wh-raid-warning-close";
                    close.getImage().setColor(signal);
                }).growX().minWidth(0f);
                card.row();
                card.table(footer -> {
                    Label subtitle = footer.add(detail).fontScale(0.8f).color(muted).left().growX().minWidth(0f).get();
                    subtitle.name = "wh-raid-warning-detail";
                    subtitle.setWrap(true);
                    Label timer = footer.add("").fontScale(1f).color(signal).width(64f).padLeft(8f).right().get();
                    updateTimer(timer, remaining, tint);
                }).growX().minWidth(0f).padTop(1f);
                return;
            }
            card.margin(8f, 16f, 20f, 16f);
            card.table(channel -> {
                TextureRegion seal = Core.atlas.find(WarHammerMod.name("team-mankind"));
                channel.image(WHContent.safeRegion(seal)).size(22f).color(signal).padRight(8f);
                Label label = channel.add(Core.bundle.get("wh.raid.warning.channel")).color(muted).fontScale(0.8f).left().growX().minWidth(0f).get();
                label.setEllipsis(true);
                if (!compact)
                    channel.add(Core.bundle.get("wh.raid.warning.priority")).color(tint).fontScale(0.8f).padRight(8f);
                var close = channel.button(Icon.cancel, Styles.emptyi, 20f, root::dismiss).size(40f).get();
                close.name = "wh-raid-warning-close";
                close.getImage().setColor(signal);
                close.addListener(new arc.scene.ui.Tooltip(table -> table.add(Core.bundle.get("wh.raid.warning.dismiss"))));
            }).colspan(3).growX().minWidth(0f).padBottom(12f);
            card.row();
            card.image(WHContent.safeRegion(icon)).size(compact ? 40f : 48f).color(tint).padRight(compact ? 12f : 16f).top();
            card.table(labels -> {
                Label title = labels.add(heading).color(signal).left().growX().minWidth(0f).get();
                title.name = "wh-raid-warning-heading";
                title.setFontScale(1.12f);
                title.setWrap(true);
                labels.row();
                Label subtitle = labels.add(detail).color(muted).left().growX().minWidth(0f).padTop(5f).get();
                subtitle.name = "wh-raid-warning-detail";
                subtitle.setFontScale(0.95f);
                subtitle.setWrap(true);
            }).colspan(compact ? 2 : 1).minWidth(0f).growX();
            if (compact) {
                card.row();
                card.add(Core.bundle.get("wh.raid.warning.priority")).fontScale(0.8f).color(tint).left().colspan(2).padTop(10f);
            }
            card.table(clock -> {
                if (!compact)
                    clock.add(Core.bundle.get("wh.raid.warning.clock." + kind.name())).fontScale(0.8f).color(muted).row();
                Label timer = clock.add("").color(signal).padTop(3f).get();
                timer.setFontScale(1.25f);
                updateTimer(timer, remaining, tint);
            }).width(88f).padLeft(compact ? 8f : 16f).padTop(compact ? 8f : 0f).right();
        });
        root.update(() -> {
            if (Vars.state.rules != rules || !Vars.state.isGame()) {
                root.remove();
                if (mounted == root) mounted = null;
                return;
            }
            if (!active.get()) root.dismiss();
        });
        root.visible(() -> Vars.ui == null || Vars.ui.hudfrag == null || Vars.ui.hudfrag.shown);
        if (Vars.ui != null && Vars.ui.hudGroup != null) Vars.ui.hudGroup.addChild(root);
        else Core.scene.add(root);
        mounted = root;
    }

    private static void updateTimer(Label timer, Floatp remaining, Color tint) {
        timer.name = "wh-raid-warning-timer";
        timer.update(() -> {
            timer.setText(Strings.fixed(Math.max(0f, remaining.get()) / 60f, 1) + "s");
            timer.setColor(remaining.get() <= 180f ? tint : signal);
        });
    }
}

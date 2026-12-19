package wh.entities.event.raid.ui;

import arc.Core;
import arc.func.Boolp;
import arc.func.Floatp;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.TextureRegion;
import arc.scene.event.Touchable;
import arc.scene.style.Drawable;
import arc.scene.style.TextureRegionDrawable;
import arc.scene.ui.Label;
import arc.scene.ui.Tooltip;
import arc.scene.ui.layout.Scl;
import arc.scene.ui.layout.Table;
import arc.util.Strings;
import mindustry.Vars;
import mindustry.game.Team;
import mindustry.gen.Icon;
import mindustry.ui.Styles;
import wh.content.WHContent;
import wh.entities.event.objective.WHObjectiveUI;
import wh.entities.event.objective.WHObjectiveUI.SignalLabel;
import wh.ui.SegmentedBar;
import wh.ui.hologram.HologramNotice;

import static wh.ui.hologram.HologramPalette.*;

public final class RaidWarningBanner {
    public enum Kind {bombardment, invasion, reinforcement, airborne, airStrike, lostSupply, recon}

    private static HologramNotice mounted;

    private RaidWarningBanner() {
    }

    public static void show(Kind kind, Team team, String heading, String detail, float duration, Floatp remaining, Boolp active) {
        if (Vars.headless || Core.scene == null) return;
        if (mounted != null) mounted.remove();
        var previousToast = Core.scene.find("wh-hologram-toast");
        if (previousToast != null) previousToast.remove();
        Drawable icon = eventIcon(kind);
        Color tint = (kind == Kind.lostSupply ? team : RaidTeamIcon.displayTeam(team)).color;
        Color countdownTint = phosphor.cpy().a(0.8f);
        Table card = new Table() {
            private final Color shade = new Color();

            @Override
            protected void drawBackground(float x, float y) {
                float alpha = parentAlpha * color.a;
                float u = Scl.scl(1f), top = y + height;
                WHObjectiveUI.drawGlass(x, y, x + width, top, 10f * u, alpha, shade, false);
                float header = (Vars.mobile ? 48f : 52f) * u;
                Draw.color(glassTop, 0.55f * alpha);
                Fill.crect(x + 4f * u, top - header, width - 12f * u, header - 4f * u);
                Draw.color(phosphor, 0.035f * alpha);
                for (float sy = y + 17f * u; sy < top - header; sy += 5f * u) {
                    Fill.crect(x + 7f * u, sy, width - 17f * u, u);
                }
                Draw.color(divider, alpha);
                Fill.crect(x + 12f * u, top - header, width - 28f * u, u);
                Draw.color(tint, 0.85f * alpha);
                Fill.crect(x + 7f * u, y + 17f * u, 3f * u, height - header - 24f * u);
                Draw.reset();
            }
        };
        card.name = "wh-raid-warning-card";
        card.touchable = Touchable.enabled;
        HologramNotice root = new HologramNotice(card, 580f, 340f);
        root.name = "wh-raid-warning";
        card.clicked(root::dismiss);
        root.reflow(compact -> {
            card.clearChildren();
            boolean mobile = Vars.mobile;
            card.margin(0f, mobile ? 12f : 18f, 8f, mobile ? 12f : 18f);
            card.table(channel -> {
                var symbol = channel.image(icon).size(mobile ? 36f : 44f).color(tint).padRight(mobile ? 8f : 14f).get();
                symbol.name = "wh-raid-warning-icon";
                Label label = channel.add(new SignalLabel(Core.bundle.get("wh.raid.warning.category." + kind.name()), mobile ? 0.8f : 0.92f, signal))
                        .left().growX().minWidth(0f).get();
                label.setEllipsis(true);
                if (mobile) {
                    Label timer = channel.add(new SignalLabel("", 1.08f, signal)).width(64f).right().padLeft(4f).get();
                    updateTimer(timer, remaining);
                }
                var close = channel.button(Icon.cancel, Styles.emptyi, mobile ? 16f : 18f, root::dismiss)
                        .size(mobile ? 48f : 38f).get();
                close.name = "wh-raid-warning-close";
                close.getImage().setColor(muted);
                close.addListener(new Tooltip(table -> table.add(Core.bundle.get("wh.raid.warning.dismiss"))));
            }).height(mobile ? 48f : 52f).growX().minWidth(0f).padBottom(mobile ? 6f : 10f);
            card.row();
            card.table(body -> {
                body.table(labels -> {
                    Label title = labels.add(new SignalLabel(heading, mobile ? 0.94f : 1.18f, signal)).left().growX().minWidth(0f).get();
                    title.name = "wh-raid-warning-heading";
                    title.setWrap(true);
                    labels.row();
                    Label subtitle = labels.add(detail).color(muted).left().growX().minWidth(0f).padTop(5f).get();
                    subtitle.name = "wh-raid-warning-detail";
                    subtitle.setFontScale(mobile ? 0.78f : 0.86f);
                    subtitle.setWrap(true);
                }).growX().minWidth(0f).top();
                if (mobile) return;
                if (compact) {
                    body.row();
                    body.add(Core.bundle.get("wh.raid.warning.clock." + kind.name())).fontScale(0.72f).color(muted)
                            .left().padTop(5f);
                    body.row();
                }
                body.table(clock -> {
                    if (!compact)
                        clock.add(Core.bundle.get("wh.raid.warning.clock." + kind.name())).fontScale(0.8f).color(muted).row();
                    Label timer = clock.add(new SignalLabel("", 1.5f, signal)).padTop(3f).get();
                    updateTimer(timer, remaining);
                }).width(92f).padLeft(compact ? 0f : 14f).right();
            }).growX().minWidth(0f);
            card.row();
            SegmentedBar countdown = new SegmentedBar(8, countdownTint,
                    () -> remaining.get() / Math.max(1f, duration));
            countdown.name = "wh-raid-warning-progress";
            countdown.segmentSpacing = 6f;
            countdown.touchable = Touchable.disabled;
            card.add(countdown).growX().height(8f).padTop(8f).padLeft(mobile ? 6f : 0f).padRight(mobile ? 6f : 0f);
        });
        root.mount(active);
        mounted = root;
    }

    private static Drawable eventIcon(Kind kind) {
        TextureRegion region;
        Drawable fallback;
        switch (kind) {
            case lostSupply:
                return Icon.box;
            case bombardment:
                region = WHContent.bombard;
                fallback = Icon.commandAttack;
                break;
            case invasion:
            case reinforcement:
                region = WHContent.fleet;
                fallback = Icon.units;
                break;
            case airborne:
                region = WHContent.airborne;
                fallback = Icon.downOpen;
                break;
            default:
                region = WHContent.strafeRegion;
                fallback = Icon.commandAttack;
        }
        return region == null || !region.found() ? fallback : new TextureRegionDrawable(region);
    }

    private static void updateTimer(Label timer, Floatp remaining) {
        timer.name = "wh-raid-warning-timer";
        timer.update(new Runnable() {
            private int lastTenth = -1;

            @Override
            public void run() {
                float ticks = Math.max(0f, remaining.get());
                int tenth = (int) (ticks / 6f);
                if (tenth != lastTenth) {
                    lastTenth = tenth;
                    timer.setText(Strings.fixed(tenth / 10f, 1) + "s");
                }
                Color tint = ticks <= 180f ? warning : signal;
                if (!timer.color.equals(tint)) timer.setColor(tint);
            }
        });
    }
}

package wh.entities.event.objective;

import arc.Core;
import arc.func.Floatp;
import arc.func.Prov;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.graphics.g2d.TextureRegion;
import arc.input.KeyCode;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.scene.Element;
import arc.scene.event.InputEvent;
import arc.scene.event.InputListener;
import arc.scene.event.Touchable;
import arc.scene.style.TextureRegionDrawable;
import arc.scene.ui.Image;
import arc.scene.ui.Label;
import arc.scene.ui.ScrollPane;
import arc.scene.ui.ScrollPane.ScrollPaneStyle;
import arc.scene.ui.layout.Cell;
import arc.scene.ui.layout.Scl;
import arc.scene.ui.layout.Stack;
import arc.scene.ui.layout.Table;
import arc.struct.Seq;
import arc.util.Align;
import arc.util.Reflect;
import arc.util.Time;
import mindustry.content.Weathers;
import mindustry.core.UI;
import mindustry.game.MapObjectives.*;
import mindustry.game.Rules;
import mindustry.game.Team;
import mindustry.gen.Groups;
import mindustry.gen.Icon;
import mindustry.gen.WeatherState;
import mindustry.graphics.Pal;
import mindustry.type.Sector;
import mindustry.type.Weather;
import mindustry.type.Weather.WeatherEntry;
import mindustry.type.weather.RainWeather;
import mindustry.ui.Bar;
import mindustry.ui.Styles;
import wh.content.WHContent;
import wh.content.WHWeathers;
import wh.core.WarHammerMod;

import static mindustry.Vars.*;
import static wh.ui.HologramPalette.*;

public final class WHObjectiveUI{
    private static final float[] glassRim = new float[12], glowRim = new float[12];
    private static final float projectorHeight = 34f, projectionGap = 18f, projectionInset = 38f, projectionEnd = 6f;
    private static final float screenMargin = 8f, snapDistance = 19f;

    private enum Side {friendly, hostile, neutral}

    private static Panel panel;
    private static float nextMount;

    private WHObjectiveUI(){
    }

    public static void ensureMounted(){
        if (headless || state == null || !state.isGame() || state.isEditor() || ui == null || ui.hudGroup == null)
            return;
        if (panel != null && panel.isDescendantOf(ui.hudGroup) && panel.anchor.isDescendantOf(ui.hudGroup)) return;
        if (Time.globalTime < nextMount) return;
        if (panel != null) {
            panel.legacyText.visible = true;
            panel.remove();
            panel = null;
        }
        nextMount = Time.globalTime + 30f;
        Element element = ui.hudGroup.find("statustable");
        if (!(element instanceof Table statusTable)) return;
        Element nativeStatus = statusTable.find("status");
        if (!(nativeStatus instanceof Table status)) return;
        Label legacyText = null;
        for (Element child : status.getChildren()) {
            if (child instanceof Label label) {
                legacyText = label;
                break;
            }
        }
        if (legacyText == null) return;

        Panel briefing = new Panel(statusTable, legacyText);
        panel = briefing;
        ui.hudGroup.addChild(briefing);
        briefing.visible(() -> state.isGame() && !state.isEditor() && ui.hudfrag != null && ui.hudfrag.shown());
    }

    static final class Panel extends Table {
        private final Seq<MapObjective> objectives = new Seq<>(), nextObjectives = new Seq<>();
        private final Seq<MapObjective> newEvents = new Seq<>();
        private final Seq<EventNotice> notices = new Seq<>(2);
        private final Seq<MapObjective> allTasks = new Seq<>(), nextTasks = new Seq<>();
        private final Seq<WeatherState> activeWeather = new Seq<>(), nextWeather = new Seq<>();
        private final Table anchor, content = new Table();
        private final Projection frame = new Projection(content);
        private final Table tasks = new Table(), rows = new Table(), events = new Table(), statusRows = new Table(), forecastRows = new Table();
        private final Label legacyText;
        private final Vec2 anchorPosition = new Vec2();
        private final DetailPlate detail = new DetailPlate();
        private final Table detailRows = new Table(), detailEvents = new Table();
        private final ScrollPane detailPane;
        private final Cell<Table> frameCell, tasksCell, eventsCell, forecastCell;
        private final Cell<Table> contentCell;
        private final Cell<ScrollPane> scrollCell, statusCell;
        private Rules rules;
        private WeatherEntry forecast;
        private String mission = "";
        private String sectorName = "";
        private float refresh, forecastStart, forecastMinDuration, forecastMaxDuration;
        private float lastLeft = -1f, lastTop = -1f, lastWidth = -1f, lastScrollHeight = -1f, lastStatusHeight = -1f;
        private float homeLeft, homeTop, maxLeft, maxTop, floatingX, floatingY, opening;
        private boolean floating, expanded = true, hostForecast;

        Panel(Table anchor, Label legacyText) {
            this.anchor = anchor;
            this.legacyText = legacyText;
            name = "wh-objective-panel";
            setFillParent(true);
            top().left();
            touchable = Touchable.childrenOnly;
            frame.touchable = Touchable.childrenOnly;
            frameCell = add((Table) null).left().top();
            content.setTransform(true);

            frame.table(header -> {
                header.touchable = Touchable.enabled;
                header.margin(0f, 9f, 3f, 16f);
                header.image(briefingSeal()).size(22f).color(brass).padRight(12f);
                Label title = header.add(new SignalLabel(() -> Core.bundle.get("wh.hud.briefing"), 1f, signal)).minWidth(0f).growX().left().get();
                title.setEllipsis(true);
                Label sector = header.label(() -> sectorName).fontScale(0.74f).color(muted)
                        .width(88f).padRight(6f).right().get();
                sector.setEllipsis(true);
                sector.setAlignment(Align.right);
                Table grip = header.table(slot -> slot.image(icon(Icon.move.getRegion())).size(18f).color(muted)).size(31f).get();
                TextureRegionDrawable up = icon(Icon.upOpen.getRegion()), down = icon(Icon.downOpen.getRegion());
                Table toggle = header.table().size(31f).get();
                Image arrow = toggle.image(up).size(18f).color(signal).get();
                header.addListener(new InputListener() {
                    private float downX, downY, initialLeft, initialTop;
                    private int activePointer = -1;
                    private boolean moving;

                    @Override
                    public boolean touchDown(InputEvent event, float x, float y, int pointer, KeyCode button) {
                        if (activePointer != -1 || button != KeyCode.mouseLeft) return false;
                        activePointer = pointer;
                        downX = event.stageX;
                        downY = event.stageY;
                        initialLeft = lastLeft;
                        initialTop = lastTop;
                        moving = false;
                        return true;
                    }

                    @Override
                    public void touchDragged(InputEvent event, float x, float y, int pointer) {
                        if (pointer != activePointer) return;
                        float offsetX = (event.stageX - downX) / Scl.scl(1f);
                        float offsetY = (downY - event.stageY) / Scl.scl(1f);
                        if (!moving && Math.max(Math.abs(offsetX), Math.abs(offsetY)) < 5f) return;
                        moving = true;
                        moveWindow(initialLeft + offsetX, initialTop + offsetY, false);
                    }

                    @Override
                    public void touchUp(InputEvent event, float x, float y, int pointer, KeyCode button) {
                        if (pointer != activePointer) return;
                        activePointer = -1;
                        if (event.isTouchFocusCancel()) return;
                        if (moving) {
                            moveWindow(initialLeft + (event.stageX - downX) / Scl.scl(1f),
                                    initialTop + (downY - event.stageY) / Scl.scl(1f), true);
                        } else if (x >= 0 && y >= 0 && x < header.getWidth() && y < header.getHeight()
                                && (x < grip.x || x >= grip.x + grip.getWidth())) {
                            expanded = !expanded;
                            arrow.setDrawable(expanded ? up : down);
                            if (!expanded) {
                                closeDetail();
                                Core.scene.unfocus(content);
                            }
                        }
                    }
                });
            }).height(projectorHeight).growX().row();

            tasks.margin(2f, 11f, 3f, 11f).top().left();
            section(tasks, Icon.ok, "wh.hud.objectives");
            rows.top().left().margin(1f, 0f, 3f, 0f);
            ScrollPaneStyle style = new ScrollPaneStyle();
            style.vScroll = new TextureRegionDrawable(Core.atlas.white()).tint(taskBorder);
            style.vScroll.setMinWidth(3f);
            style.vScrollKnob = new TextureRegionDrawable(Core.atlas.white()).tint(muted);
            style.vScrollKnob.setMinWidth(3f);
            style.vScrollKnob.setMinHeight(12f);
            ScrollPane pane = new ScrollPane(rows, style);
            pane.setScrollingDisabled(true, false);
            pane.setOverscroll(false, false);
            pane.setFadeScrollBars(false);
            pane.exited(() -> Core.scene.unfocus(pane));
            scrollCell = tasks.add(pane).growX().top();
            tasksCell = content.add((Table) null).growX();
            content.row();

            events.top().left().margin(0f, 11f, 2f, 11f);
            section(events, Icon.warning, "wh.hud.events");
            statusRows.top().left();
            ScrollPane statusPane = new ScrollPane(statusRows, style);
            statusPane.setScrollingDisabled(true, false);
            statusPane.setOverscroll(false, false);
            statusPane.setFadeScrollBars(false);
            statusPane.exited(() -> Core.scene.unfocus(statusPane));
            statusCell = events.add(statusPane).growX();
            eventsCell = content.add((Table) null).growX();
            content.row();
            detail.top().left().margin(3f, 12f, 10f, 12f);
            detail.table(header -> {
                header.image(icon(Icon.list.getRegion())).size(16f).color(brass).padRight(9f);
                header.add(new SignalLabel(Core.bundle.get("wh.hud.task-list"), 1f, signal)).growX().left();
                header.button(icon(Icon.cancel.getRegion()), Styles.clearNonei, 14f, this::closeDetail).size(36f, 30f);
            }).height(33f).growX().padBottom(9f).row();
            detailRows.top().left();
            detailEvents.top().left();
            detailPane = new ScrollPane(detailRows, style);
            detailPane.setScrollingDisabled(true, false);
            detailPane.setOverscroll(false, false);
            detailPane.setFadeScrollBars(false);
            detailPane.exited(() -> Core.scene.unfocus(detailPane));
            detail.add(detailPane).grow();

            forecastRows.top().left().margin(0f, 11f, 6f, 11f);
            forecastCell = content.add((Table) null).growX();
            contentCell = frame.add(content).growX().padTop(projectionGap).padLeft(projectionInset).padRight(projectionEnd);
        }

        @Override
        public void act(float delta) {
            super.act(delta);
            if (parent == null || !anchor.isDescendantOf(parent) || !state.isGame() || state.isEditor()) return;
            refresh -= delta;
            if (refresh <= 0f || rules != state.rules) {
                refresh = 0.2f;
                refreshRows();
            }
            updateNotices(delta);
            if (frame.parent != this) return;

            anchor.localToAscendantCoordinates(parent, anchorPosition.setZero());
            float scale = Scl.scl(1f);
            float height = parent.getHeight() / scale;
            float screenWidth = parent.getWidth() / scale;
            homeLeft = Math.max(screenMargin, anchorPosition.x / scale);
            homeTop = Mathf.clamp(height - anchorPosition.y / scale + 3f, screenMargin, Math.max(screenMargin, height - 218f));
            float width = Math.max(0f, Math.min(332f, screenWidth - homeLeft - screenMargin));
            if (width != lastWidth) {
                lastWidth = width;
                frameCell.width(width);
                invalidateHierarchy();
            }

            float gap = height - homeTop < 365f ? 12f : projectionGap;
            float weatherHeight = forecastCell.get() == null ? 0f : forecastRows.getPrefHeight() / scale;
            float room = Math.max(0f, height - homeTop - projectorHeight - gap - screenMargin - weatherHeight);
            boolean hasTasks = tasksCell.get() != null;
            boolean hasEvents = eventsCell.get() != null;
            float available = Math.max(0f, room - (hasTasks ? 28f : 0f) - (hasEvents ? 23f : 0f));
            float preferredStatus = hasEvents ? statusRows.getPrefHeight() / scale : 0f;
            float taskMinimum = hasTasks ? Math.min(mission.isEmpty() ? 46f : 66f, rows.getPrefHeight() / scale) : 0f;
            float statusHeight = Math.min(preferredStatus, Math.max(0f, available - taskMinimum));
            float scrollHeight = Math.max(0f, Math.min(184f, available - statusHeight));
            if (scrollHeight != lastScrollHeight) {
                lastScrollHeight = scrollHeight;
                scrollCell.maxHeight(Math.max(1f, scrollHeight));
                tasks.invalidateHierarchy();
            }
            if (statusHeight != lastStatusHeight) {
                lastStatusHeight = statusHeight;
                statusCell.maxHeight(Math.max(1f, statusHeight));
                content.invalidateHierarchy();
            }

            opening = Mathf.approach(opening, expanded ? 1f : 0f, delta * 5f);
            frame.reveal = Interp.pow3Out.apply(opening);
            boolean showContent = opening > 0f;
            if ((contentCell.get() != null) != showContent) {
                contentCell.setElement(showContent ? content : null);
                frame.invalidateHierarchy();
            }
            float visibleGap = gap * frame.reveal;
            if (frame.gap != visibleGap) {
                frame.gap = visibleGap;
                contentCell.padTop(visibleGap);
                frame.invalidateHierarchy();
            }
            content.touchable = expanded && opening >= 1f ? Touchable.childrenOnly : Touchable.disabled;
            float bodyHeight = showContent ? content.getPrefHeight() / scale * frame.reveal : 0f;
            maxLeft = Math.max(screenMargin, screenWidth - width - screenMargin);
            maxTop = Math.max(screenMargin, height - projectorHeight - visibleGap - bodyHeight - screenMargin);
            float left = floating ? Mathf.lerp(screenMargin, maxLeft, floatingX) : Mathf.clamp(homeLeft, screenMargin, maxLeft);
            float top = floating ? Mathf.lerp(screenMargin, maxTop, floatingY) : Mathf.clamp(homeTop, screenMargin, maxTop);
            boolean dockRight = left + width / 2f > screenWidth / 2f;
            float inset = Math.min(projectionInset, Math.max(projectionEnd, width - 236f));
            if (frame.dockRight != dockRight || frame.inset != inset) {
                frame.dockRight = dockRight;
                frame.inset = inset;
                contentCell.padLeft(dockRight ? projectionEnd : inset).padRight(dockRight ? inset : projectionEnd);
                frame.invalidateHierarchy();
            }
            if (left != lastLeft || top != lastTop) {
                lastLeft = left;
                lastTop = top;
                marginLeft(left).marginTop(top);
                invalidateHierarchy();
            }
        }

        @Override
        public void layout() {
            super.layout();
            if (detail.parent == this) placeDetail();
            if (notices.any()) placeNotices();
        }

        private void updateNotices(float delta) {
            for (int index = notices.size - 1; index >= 0; index--) {
                EventNotice notice = notices.get(index);
                notice.age += delta;
                if (notice.age >= 5f || !objectives.contains(notice.objective, true)) {
                    notice.remove();
                    notices.remove(index);
                }
            }
            if (notices.any()) placeNotices();
        }

        private void placeNotices() {
            float edge = Scl.scl(12f);
            float width = Math.min(Scl.scl(270f), getWidth() - edge * 2f);
            float height = Scl.scl(49f), pitch = height + Scl.scl(6f);
            anchor.localToAscendantCoordinates(parent, anchorPosition.setZero());
            float top = Math.min(getHeight() * 0.54f + height, anchorPosition.y - edge);
            for (int index = 0; index < notices.size; index++) {
                EventNotice notice = notices.get(index);
                float reveal = Interp.pow3Out.apply(Mathf.clamp(notice.age / 0.28f));
                notice.color.a = reveal * Mathf.clamp((5f - notice.age) / 0.45f);
                float bottom = top - height - index * pitch;
                boolean coversBriefing = frame.parent == this && edge < frame.x + frame.getWidth()
                        && edge + width > frame.x && bottom < frame.y + frame.getHeight() && bottom + height > frame.y;
                boolean coversHeader = coversBriefing && bottom + height > frame.y + frame.getHeight() - Scl.scl(projectorHeight);
                notice.visible = detail.parent != this && bottom >= edge && width >= Scl.scl(200f)
                        && !coversHeader && (!coversBriefing || index == 0);
                if (notice.visible) notice.setBounds(edge * reveal, bottom, width, height);
            }
        }

        private void placeDetail() {
            float edge = Scl.scl(screenMargin), gutter = Scl.scl(12f);
            float screenWidth = getWidth(), screenHeight = getHeight();
            float width = Math.min(Scl.scl(360f), Math.max(1f, screenWidth - edge * 2f));
            float right = frame.x + frame.getWidth() + gutter, left = frame.x - gutter;
            float leftRoom = left - edge, rightRoom = screenWidth - edge - right;
            boolean detailOverlaps = Math.max(leftRoom, rightRoom) < Math.min(width, Scl.scl(316f));
            float detailX;
            float top = frame.y + frame.getHeight();
            float height = Math.min(Math.min(detail.getPrefHeight(), Scl.scl(404f)), Math.max(1f, screenHeight - edge * 2f));
            if (!detailOverlaps) {
                boolean onRight = rightRoom >= leftRoom;
                width = Math.min(width, onRight ? rightRoom : leftRoom);
                detailX = onRight ? right : left - width;
            } else {
                detailX = frame.dockRight ? frame.x + frame.getWidth() - width : frame.x;
            }
            if (top - edge >= Scl.scl(205f)) height = Math.min(height, top - edge);
            frame.visible = !detailOverlaps;
            detail.setBounds(Mathf.clamp(detailX, edge, Math.max(edge, screenWidth - edge - width)),
                    Mathf.clamp(top - height, edge, Math.max(edge, screenHeight - edge - height)), width, height);
        }

        private void moveWindow(float left, float top, boolean snap) {
            boolean nearVerticalEdge = top <= screenMargin + snapDistance || top >= maxTop - snapDistance;
            if (snap && !nearVerticalEdge && Math.abs(left - homeLeft) <= snapDistance && Math.abs(top - homeTop) <= snapDistance) {
                floating = false;
                return;
            }
            floating = true;
            floatingX = dockOffset(left, maxLeft, snap);
            floatingY = dockOffset(top, maxTop, snap);
        }

        private float dockOffset(float position, float limit, boolean snap) {
            if (limit <= screenMargin || (snap && position <= screenMargin + snapDistance)) return 0f;
            if (snap && position >= limit - snapDistance) return 1f;
            return Mathf.clamp((position - screenMargin) / (limit - screenMargin));
        }

        private void refreshRows() {
            nextObjectives.clear();
            nextTasks.clear();
            for (MapObjective objective : state.rules.objectives.all) {
                if (objective == null || objective.hidden) continue;
                if (!isEvent(objective)) nextTasks.add(objective);
                if (!objective.isCompleted() && (objective instanceof WarpInvasionObjective invasion ? invasion.warningActive() : objective.qualified())) {
                    nextObjectives.add(objective);
                }
            }
            nextWeather.clear();
            for (WeatherState current : Groups.weather) {
                if (current.weather != null && current.life > 0f) nextWeather.add(current);
            }
            boolean canForecast = net == null || !net.client();
            boolean hasSchedule = false;
            WeatherEntry upcoming = null;
            for (WeatherEntry entry : state.rules.weather) {
                if (entry.weather == null || entry.always) continue;
                hasSchedule = true;
                if (canForecast && Float.isFinite(entry.cooldown) &&
                        (upcoming == null || startsIn(entry) < startsIn(upcoming))) upcoming = entry;
            }
            if (upcoming != null) {
                forecastStart = startsIn(upcoming);
                forecastMinDuration = Math.max(0f, Math.min(upcoming.minDuration, upcoming.maxDuration));
                forecastMaxDuration = Math.max(0f, Math.max(upcoming.minDuration, upcoming.maxDuration));
            }
            String nextMission = state.rules.mission == null ? "" : state.rules.mission;
            boolean unavailable = hasSchedule && !canForecast;
            boolean sameWorld = rules == state.rules;
            boolean sameList = mission.equals(nextMission) && objectives.equals(nextObjectives) && allTasks.equals(nextTasks);
            if (sameWorld && sameList && activeWeather.equals(nextWeather) && forecast == upcoming && hostForecast == unavailable)
                return;
            newEvents.clear();
            if (!sameWorld) {
                closeDetail();
                for (EventNotice notice : notices) notice.remove();
                notices.clear();
            } else {
                for (MapObjective objective : nextObjectives) {
                    if (isEvent(objective) && !objectives.contains(objective, true)) newEvents.add(objective);
                }
            }

            rules = state.rules;
            Sector sector = rules.sector;
            sectorName = sector != null ? sector.name()
                    : state.map == null ? "" : state.map.plainName();
            mission = nextMission;
            objectives.set(nextObjectives);
            allTasks.set(nextTasks);
            activeWeather.set(nextWeather);
            forecast = upcoming;
            hostForecast = unavailable;
            boolean replacesStatus = !mission.isEmpty() || objectives.any() || allTasks.any();
            boolean visible = replacesStatus || activeWeather.any() || forecast != null || hostForecast;
            if (frameCell.get() == null && visible) opening = 0f;
            if (!visible) closeDetail();
            else if (!sameList && detail.parent == this) rebuildDetail();
            frameCell.setElement(visible ? frame : null);
            legacyText.visible = !replacesStatus;
            rows.clearChildren();
            statusRows.clearChildren();
            boolean hasActiveTasks = objectives.contains(objective -> !isEvent(objective));
            tasksCell.setElement(!mission.isEmpty() || allTasks.any() ? tasks : null);
            if (!mission.isEmpty() || (!hasActiveTasks && allTasks.any())) {
                Label description = new SignalLabel(mission.isEmpty() ? Core.bundle.get("wh.hud.task-list") : UI.formatIcons(mission), 0.92f, signal);
                description.setWrap(true);
                if (hasActiveTasks) {
                    rows.add(description).growX().left().padBottom(4f).row();
                } else {
                    rows.table(line -> {
                        line.add(description).growX().left();
                        if (allTasks.any()) detailsArrow(line);
                    }).growX().padBottom(4f).get().clicked(() -> openDetail(false));
                    rows.row();
                }
            }
            for (MapObjective objective : objectives) {
                if (!isEvent(objective)) addObjective(objective, false);
            }
            boolean hasEvents = objectives.contains(WHObjectiveUI::isEvent);
            eventsCell.setElement(hasEvents ? events : null);
            if (hasEvents) {
                for (MapObjective objective : objectives) {
                    if (isEvent(objective)) addObjective(objective, false);
                }
            }
            forecastRows.clearChildren();
            boolean hasWeather = activeWeather.any() || forecast != null || hostForecast;
            forecastCell.setElement(hasWeather ? forecastRows : null);
            if (hasWeather) {
                section(forecastRows, Icon.cloud, "wh.hud.weather-forecast");
                for (WeatherState current : activeWeather) addCurrentWeather(current);
                if (forecast != null) addForecast(forecast);
                if (hostForecast) {
                    forecastRows.add(new SignalLabel(() -> Core.bundle.get("wh.hud.forecast-host"), 0.78f, muted))
                            .growX().left().row();
                }
            }
            invalidateHierarchy();
        }

        private void section(Table table, TextureRegionDrawable symbol, String key) {
            boolean alerts = key.equals("wh.hud.events");
            boolean weather = key.equals("wh.hud.weather-forecast");
            table.table(new TextureRegionDrawable(Core.atlas.white()).tint(alerts ? alertBand : weather ? weatherBack : recess), line -> {
                line.image().color(alerts ? alertStripe : weather ? muted : brass).size(2f, 14f).padRight(6f);
                line.image(icon(symbol.getRegion())).color(alerts ? warning : muted).size(12f).padRight(6f);
                line.add(new SignalLabel(() -> Core.bundle.get(key), 0.87f, signal)).growX().left();
            }).growX().height(20f).padBottom(1f).row();
        }

        private void addCurrentWeather(WeatherState current) {
            boolean continuous = rules.weather.contains(entry -> entry.weather == current.weather && entry.always);
            forecastRows.table(new TextureRegionDrawable(Core.atlas.white()).tint(weatherBack), line -> {
                line.margin(0f, 7f, 0f, 7f);
                line.image(icon(weatherIcon(current.weather).getRegion())).size(15f).color(muted).padRight(7f);
                Label title = new SignalLabel(() -> current.weather.localizedName, 0.78f, muted);
                title.setEllipsis(true);
                line.add(title).minWidth(0).growX().left();
                line.add(new SignalLabel(continuous ? () -> Core.bundle.get("wh.hud.continuous")
                        : () -> Core.bundle.format("wh.hud.time-left", time(current.life)), 0.76f, muted)).padLeft(8f).right();
            }).height(19f).growX().row();
        }

        private void addForecast(WeatherEntry upcoming) {
            forecastRows.table(new TextureRegionDrawable(Core.atlas.white()).tint(glassTop), line -> {
                line.margin(1f, 7f, 1f, 7f);
                line.image(icon(weatherIcon(upcoming.weather).getRegion())).size(17f).color(signal).padRight(7f);
                Label title = new SignalLabel(() -> upcoming.weather.localizedName, 0.88f, signal);
                title.setEllipsis(true);
                line.add(title).minWidth(0f).growX().left().padRight(6f);
                line.table(times -> {
                    times.add(new SignalLabel(() -> Core.bundle.format("wh.hud.forecast-start", time(forecastStart)), 0.78f, signal))
                            .height(15f).right().row();
                    times.add(new SignalLabel(() -> {
                        String min = time(forecastMinDuration), max = time(forecastMaxDuration);
                        String duration = min.equals(max) ? min : min + "–" + max;
                        return Core.bundle.format("wh.hud.forecast-duration", duration);
                    }, 0.72f, muted)).height(14f).right();
                }).right();
            }).growX().height(32f).padTop(1f).row();
        }

        private TextureRegionDrawable weatherIcon(Weather weather) {
            if (weather == WHWeathers.warpStorm) return Icon.cloudFlash;
            if (weather instanceof RainWeather) return Icon.rain;
            if (weather == WHWeathers.radiationSandstorm || weather == Weathers.sandstorm || weather == Weathers.sporestorm) {
                return Icon.cloudWind;
            }
            return Icon.cloud;
        }

        private float startsIn(WeatherEntry entry) {
            float start = Math.max(0f, entry.cooldown);
            // The cooldown already includes the current storm's duration.
            for (WeatherState current : nextWeather) {
                if (current.weather == entry.weather) start = Math.max(start, current.life);
            }
            return start;
        }

        private void detailsArrow(Table row) {
            row.image(icon(Icon.rightOpen.getRegion())).size(9f).color(muted).padLeft(4f).padRight(5f);
        }

        private void openDetail(boolean focusEvents) {
            if (detail.parent != this) {
                rebuildDetail();
                addChild(detail);
                detail.toFront();
            }
            placeDetail();
            detail.validate();
            detailPane.validate();
            detailRows.validate();
            if (focusEvents && detailEvents.parent == detailRows) {
                detailPane.setScrollY(detailRows.getHeight() - detailEvents.y - detailEvents.getHeight());
            } else {
                detailPane.setScrollY(0f);
            }
            detailPane.updateVisualScroll();
        }

        private void rebuildDetail() {
            detailRows.clearChildren();
            detailEvents.clearChildren();
            section(detailRows, Icon.ok, "wh.hud.objectives");
            if (!mission.isEmpty()) {
                Label description = new SignalLabel(UI.formatIcons(mission), 0.92f, signal);
                description.setWrap(true);
                detailRows.add(description).growX().left().padBottom(6f).row();
            }
            if (allTasks.isEmpty() && mission.isEmpty()) {
                detailRows.add(new SignalLabel(Core.bundle.get("wh.hud.no-objectives"), 0.83f, muted)).growX().left().padBottom(6f).row();
            }
            for (MapObjective objective : allTasks) addObjective(objective, true);
            if (objectives.contains(WHObjectiveUI::isEvent)) {
                section(detailEvents, Icon.warning, "wh.hud.events");
                for (MapObjective objective : objectives) {
                    if (isEvent(objective)) addObjective(objective, true);
                }
                detailRows.add(detailEvents).growX().padTop(4f).row();
            }
            detail.invalidateHierarchy();
        }

        private Side side(Team team) {
            Team viewer = player == null ? rules.defaultTeam : player.team();
            if (team == null || team == Team.derelict || viewer == null) return Side.neutral;
            return team == viewer ? Side.friendly : Side.hostile;
        }

        private void closeDetail() {
            if (detail.parent != this) return;
            Core.scene.unfocus(detail);
            detail.remove();
            frame.visible = true;
        }

        private void addObjective(MapObjective objective, boolean detailed) {
            if (objective instanceof WarpInvasionObjective invasion) {
                event(objective, WHContent.fleet, Icon.units, invasion::spawnTeam,
                        "wh.hud.warp-invasion", "wh.hud.allied-warp-invasion", "wh.hud.hostile-warp-invasion", null, invasion::remaining, detailed);
            } else if (objective instanceof RaidEventObjective raid) {
                var indicator = raid.raidIndicator();
                Prov<Team> source = () -> indicator != null && indicator.enabled ? Team.get(indicator.teamID) : rules.waveTeam;
                Floatp remaining = () -> raid.duration - raid.getCountup();
                switch (raid.kind) {
                    case airborne -> event(objective, WHContent.airborne, Icon.downOpen, source,
                            "wh.hud.airborne", "wh.hud.allied-airborne", "wh.hud.hostile-airborne", null, remaining, detailed);
                    case bombardment -> event(objective, WHContent.bombard, Icon.commandAttack, source,
                            "wh.hud.bombardment", "wh.hud.allied-bombardment", "wh.hud.hostile-bombardment", null, remaining, detailed);
                    case raid -> event(objective, Icon.commandAttack.getRegion(), Icon.warning, source,
                            "wh.hud.neutral-raid", "wh.hud.allied-raid", "wh.hud.raid", null, remaining, detailed);
                }
            } else if (objective instanceof JumpInTriggerObjective jump) {
                event(objective, WHContent.fleet, Icon.units, () -> jump.spawnTeam,
                        "wh.hud.warp-in", "wh.hud.reinforcements", "wh.hud.hostile-jump", null,
                        () -> jump.duration - jump.getCountup() + jump.delayTicks, detailed);
            } else if (objective instanceof TriggerObjective trigger) {
                event(objective, Icon.commandAttack.getRegion(), Icon.warning, () -> trigger.spawnTeam,
                        "wh.hud.neutral-raid", "wh.hud.allied-raid", "wh.hud.raid", "wh.hud.event-timer",
                        () -> trigger.duration - trigger.getCountup() + trigger.delayTicks, detailed);
            } else if (objective instanceof TimerObjective timer) {
                Floatp duration = () -> timer.duration * state.rules.objectiveTimerMultiplier;
                Floatp elapsed = () -> Reflect.get(timer, "countup");
                task(objective, Icon.refresh.getRegion(), () -> Core.bundle.get("wh.hud.objective-timer"),
                        () -> UI.formatTime(elapsed.get()) + "/" + UI.formatTime(duration.get()),
                        () -> elapsed.get() / Math.max(1f, duration.get()), detailed);
            } else if (objective instanceof CoreItemObjective collect) {
                progress(objective, collect.item.fullIcon, "wh.hud.collect", collect.item.localizedName,
                        () -> state.stats.coreItemCount.get(collect.item), collect.amount, detailed);
            } else if (objective instanceof ItemObjective stock) {
                progress(objective, stock.item.fullIcon, "wh.hud.stock", stock.item.localizedName,
                        () -> state.rules.defaultTeam.items().get(stock.item), stock.amount, detailed);
            } else if (objective instanceof BuildCountObjective build) {
                progress(objective, build.block.fullIcon, "wh.hud.build", build.block.localizedName,
                        () -> state.stats.placedBlockCount.get(build.block, 0), build.count, detailed);
            } else if (objective instanceof UnitCountObjective units) {
                progress(objective, units.unit.fullIcon, "wh.hud.build", units.unit.localizedName,
                        () -> state.rules.defaultTeam.data().countType(units.unit), units.count, detailed);
            } else if (objective instanceof DestroyUnitsObjective destroy) {
                progress(objective, Icon.units.getRegion(), "wh.hud.destroy", Core.bundle.get("wh.hud.enemy-units"),
                        () -> state.stats.enemyUnitsDestroyed, destroy.count, detailed);
            } else if (objective instanceof DestroyBlocksObjective destroy) {
                progress(objective, destroy.block.fullIcon, "wh.hud.destroy", destroy.block.localizedName, destroy::progress, destroy.positions.length, detailed);
            } else {
                TextureRegion symbol = Icon.info.getRegion();
                if (objective instanceof ResearchObjective research) symbol = research.content.fullIcon;
                if (objective instanceof ProduceObjective produce) symbol = produce.content.fullIcon;
                if (objective instanceof DestroyBlockObjective destroy) symbol = destroy.block.fullIcon;
                if (objective instanceof CommandModeObjective) symbol = Icon.units.getRegion();
                if (objective instanceof DestroyCoreObjective) symbol = Icon.effect.getRegion();
                task(objective, symbol, () -> {
                    String title = objective.text();
                    return title == null || title.isEmpty() ? objective.typeName() : UI.formatIcons(title);
                }, null, () -> Mathf.num(objective.isCompleted()), detailed);
            }
        }

        private void progress(MapObjective objective, TextureRegion region, String key, String subject, Floatp value, int total, boolean detailed) {
            String title = Core.bundle.format(key, subject);
            task(objective, region, () -> title, () -> Math.max(0, (int) value.get()) + "/" + total,
                    () -> value.get() / Math.max(1, total), detailed);
        }

        private void task(MapObjective objective, TextureRegion symbol, Prov<CharSequence> title,
                          Prov<CharSequence> value, Floatp fraction, boolean detailed) {
            Table entry = new TaskCard();
            entry.margin(3f);
            Bar bar = new Bar(() -> "", () -> objective.isCompleted() ? taskBorder : taskFill, fraction);
            Table labels = new Table();
            TextureRegionDrawable pending = icon(Icon.cancel.getRegion()), complete = icon(Icon.ok.getRegion());
            Image mark = labels.image(pending).size(10f).padLeft(7f).padRight(7f).get();
            mark.setColor(muted);
            mark.update(() -> {
                boolean done = objective.isCompleted();
                mark.setDrawable(done ? complete : pending);
                mark.setColor(done ? Pal.heal : muted);
            });
            boolean generic = detailed && symbol == Icon.info.getRegion();
            float iconSlot = detailed ? 22f : 28f;
            float inset = generic ? 3f : 0f;
            labels.image(icon(symbol)).size(iconSlot - inset * 2f).color(generic ? muted : Color.white)
                    .padLeft(inset).padRight(8f + inset);
            Label label = labels.add(new SignalLabel(title, 0.88f, signal)).growX().left().get();
            label.setEllipsis(true);
            label.setAlignment(Align.left);
            if (value != null) labels.add(new SignalLabel(value, 0.86f, signal)).padLeft(7f).padRight(7f);
            else if (detailed)
                labels.add(new SignalLabel(() -> objective.isCompleted() ? Core.bundle.get("wh.hud.task-complete") : "", 0.8f, muted))
                        .padLeft(7f).padRight(7f);
            else labels.add().width(7f);
            if (!detailed) {
                detailsArrow(labels);
                entry.clicked(() -> openDetail(false));
            }
            entry.add(new Stack(bar, labels)).growX().height(40f).row();
            if (detailed) {
                String notes = objective.details();
                if (notes != null && !notes.trim().isEmpty()) {
                    Label description = new SignalLabel(UI.formatIcons(notes), 0.82f, muted);
                    description.setWrap(true);
                    entry.add(description).growX().pad(4f, 8f, 4f, 8f).left().row();
                }
                if (!objective.isCompleted() && !objective.qualified()) {
                    entry.add(new SignalLabel(Core.bundle.get("wh.hud.task-pending"), 0.78f, muted))
                            .growX().pad(2f, 8f, 3f, 8f).left().row();
                }
            }
            (detailed ? detailRows : rows).add(entry).growX().padBottom(5f).row();
        }

        private void event(MapObjective objective, TextureRegion symbol, TextureRegionDrawable fallback, Prov<Team> source,
                           String neutral, String allied, String hostile, String unassigned, Floatp remaining, boolean detailed) {
            EventStrip entry = new EventStrip(detailed);
            entry.margin(1f, 7f, 3f, 7f);
            TextureRegionDrawable assignedIcon = icon(symbol == null || !symbol.found() ? fallback.getRegion() : symbol);
            TextureRegionDrawable timerIcon = icon(Icon.refresh.getRegion());
            boolean warp = objective instanceof JumpInTriggerObjective || objective instanceof WarpInvasionObjective;
            float iconSize = detailed ? 20f : 15f, iconExtra = warp ? (detailed ? 4f : 3f) : 0f;
            Image type = entry.image(assignedIcon).size(iconSize + iconExtra).padRight((detailed ? 19f : 7f) - iconExtra).get();
            Label title = new SignalLabel(Core.bundle.get(neutral), 0.85f, signal);
            title.setEllipsis(true);
            Label timer = new SignalLabel(() -> time(remaining.get()), 0.88f, signal);
            if (detailed) {
                entry.table(labels -> {
                    labels.add(title).growX().left().row();
                    labels.add(new SignalLabel(() -> Core.bundle.get(switch (side(source.get())) {
                        case friendly -> "wh.hud.side-friendly";
                        case hostile -> "wh.hud.side-hostile";
                        case neutral -> "wh.hud.side-neutral";
                    }), 0.73f, muted)).growX().left();
                }).growX();
                entry.add(timer).minWidth(46f).padLeft(8f).padRight(4f).right();
            } else {
                entry.add(title).growX().left();
                entry.add(timer).padLeft(8f).right();
                detailsArrow(entry);
                entry.clicked(() -> openDetail(true));
            }
            String neutralTitle = Core.bundle.get(neutral);
            String alliedTitle = Core.bundle.get(allied);
            String hostileTitle = Core.bundle.get(hostile);
            String unassignedTitle = unassigned == null ? neutralTitle : Core.bundle.get(unassigned);
            Prov<CharSequence> eventTitle = () -> {
                Team team = source.get();
                if (objective instanceof RaidEventObjective raid && raid.kind == RaidEventObjective.Kind.bombardment && raid.shell != null) {
                    return raid.shell.title(detailed ? "" : switch (side(team)) {
                        case friendly -> ".allied";
                        case hostile -> ".hostile";
                        case neutral -> "";
                    });
                }
                if (detailed) return team == null ? unassignedTitle : neutralTitle;
                return switch (side(team)) {
                    case hostile -> hostileTitle;
                    case friendly -> alliedTitle;
                    case neutral -> team == null ? unassignedTitle : neutralTitle;
                };
            };
            title.setText(eventTitle);
            if (!detailed && visible && newEvents.contains(objective, true)) {
                if (notices.size == 2) notices.pop().remove();
                EventNotice notice = new EventNotice(objective, eventTitle, remaining, source,
                        unassigned == null ? assignedIcon : timerIcon, assignedIcon, warp, () -> openDetail(true));
                notices.insert(0, notice);
                addChild(notice);
            }
            entry.update(() -> {
                Team team = source.get();
                Side side = side(team);
                boolean friendly = side == Side.friendly, enemy = side == Side.hostile;
                entry.hostile = enemy;
                type.setDrawable(team == null && unassigned != null ? timerIcon : assignedIcon);
                Color tint = enemy ? warning : friendly ? signal : muted;
                type.setColor(tint);
                title.setColor(side == Side.neutral ? muted : signal);
                timer.setColor(tint);
            });
            (detailed ? detailEvents : statusRows).add(entry).growX().height(detailed ? 39f : 22f).padBottom(detailed ? 4f : 1f).row();
        }

        private final class EventNotice extends Table {
            private final MapObjective objective;
            private final Color shade = new Color();
            private Color tint = muted;
            private float age;

            EventNotice(MapObjective objective, Prov<CharSequence> title, Floatp remaining, Prov<Team> source,
                        TextureRegionDrawable unassignedIcon, TextureRegionDrawable assignedIcon, boolean warp, Runnable open) {
                this.objective = objective;
                name = "wh-event-notice";
                color.a = 0f;
                touchable = Touchable.enabled;
                margin(5f, 6f, 5f, 0f);
                Image badge = image(assignedIcon).size(warp ? 28f : 18f).padLeft(warp ? 7f : 12f).padRight(warp ? 18f : 23f).get();
                table(labels -> {
                    Label heading = new SignalLabel(title, 0.93f, signal);
                    heading.setEllipsis(true);
                    labels.add(heading).growX().left().row();
                    Label message = new SignalLabel(() -> Core.bundle.format("wh.hud.event-notice-eta", time(remaining.get())), 0.81f, Color.white);
                    message.setEllipsis(true);
                    labels.add(message).growX().left();
                }).growX();
                detailsArrow(this);
                update(() -> {
                    Team team = source.get();
                    tint = switch (side(team)) {
                        case friendly -> signal;
                        case hostile -> warning;
                        case neutral -> muted;
                    };
                    badge.setDrawable(team == null ? unassignedIcon : assignedIcon);
                    badge.setColor(tint);
                });
                clicked(() -> {
                    notices.remove(this, true);
                    remove();
                    open.run();
                });
            }

            @Override
            protected void drawBackground(float x, float y) {
                float width = getWidth(), height = getHeight(), scale = Scl.scl(1f);
                float alpha = color.a * parentAlpha;
                float near = shade.set(noticeGlass).a(0.76f * alpha).toFloatBits();
                float far = shade.set(noticeGlassEdge).a(0.56f * alpha).toFloatBits();
                Fill.quad(x, y, near, x, y + height, near, x + width, y + height, far, x + width, y, far);

                float facet = shade.set(noticeShade).a(0.59f * alpha).toFloatBits();
                float fade = shade.a(0f).toFloatBits();
                Fill.quad(x + width * 0.44f, y, facet, x + width * 0.30f, y + height, facet,
                        x + width * 0.56f, y + height, fade, x + width * 0.70f, y, fade);
                float softFacet = shade.a(0.34f * alpha).toFloatBits();
                Fill.quad(x + width * 0.76f, y, softFacet, x + width * 0.62f, y + height, softFacet,
                        x + width * 0.82f, y + height, fade, x + width * 0.96f, y, fade);
                Draw.color(noticeShade, 0.32f * alpha);
                float dock = 48f * scale, slant = 9f * scale;
                Fill.quad(x, y, x + dock - slant, y, x + dock, y + height, x, y + height);
                Draw.color(tint, 0.28f * alpha);
                Lines.stroke(scale);
                Lines.line(x + dock - slant, y + scale, x + dock, y + height - scale, false);
                Fill.crect(x, y, width, scale);
                Draw.color(tint, 0.76f * alpha);
                Fill.crect(x, y + height - 2f * scale, 18f * scale, 2f * scale);
                Draw.reset();
            }
        }

    }

    private static final class SignalLabel extends Label {
        private final Color glow = new Color();

        SignalLabel(CharSequence text, float scale, Color color) {
            super(text, Styles.outlineLabel);
            setFontScale(scale);
            setColor(color);
        }

        SignalLabel(Prov<CharSequence> text, float scale, Color color) {
            this("", scale, color);
            setText(text);
        }

        @Override
        public void draw() {
            if (color.equals(signal) || color.equals(warning)) {
                validate();
                float offset = Math.max(1f, Math.round(Scl.scl(1f)));
                var cache = getFontCache();
                float alpha = color.a * parentAlpha;
                glow.set(color.equals(warning) ? warning : phosphor);
                cache.tint(glow.a(alpha * 0.08f));
                cache.setPosition(x - offset, y - offset);
                cache.draw();
                cache.setPosition(x - offset, y + offset);
                cache.draw();
                cache.setPosition(x + offset, y - offset);
                cache.draw();
                cache.setPosition(x + offset, y + offset);
                cache.draw();
                cache.tint(glow.a(alpha * 0.17f));
                cache.setPosition(x - offset, y);
                cache.draw();
                cache.setPosition(x + offset, y);
                cache.draw();
                cache.setPosition(x, y - offset);
                cache.draw();
                cache.setPosition(x, y + offset);
                cache.draw();
            }
            super.draw();
        }
    }

    private static final class EventStrip extends Table {
        private final boolean detailed;
        private boolean hostile;

        EventStrip(boolean detailed) {
            this.detailed = detailed;
        }

        @Override
        protected void drawBackground(float x, float y) {
            float width = getWidth(), height = getHeight(), scale = Scl.scl(1f);
            Draw.color(hostile ? alertBack : taskBack, 0.94f * parentAlpha);
            Fill.crect(x, y, width, height);
            if (detailed) {
                Draw.color(hostile ? alertIconBack : eventIconBack, parentAlpha);
                Fill.quad(x, y, x, y + height, x + 33f * scale, y + height, x + 41f * scale, y);
            }
            Draw.color(hostile ? alertStripe : divider, parentAlpha);
            Fill.crect(x, y + height - scale, width, scale);
            float band = (hostile ? 4f : 1f) * scale;
            Draw.color(hostile ? alertBand : divider, parentAlpha);
            Fill.crect(x, y, width, band);
            if (hostile) {
                Draw.color(alertStripe, parentAlpha);
                for (float offset = -band; offset < width; offset += 8f * scale) {
                    float end = offset + 4f * scale;
                    Fill.quad(x + Mathf.clamp(offset, 0f, width), y,
                            x + Mathf.clamp(offset + band, 0f, width), y + band,
                            x + Mathf.clamp(end + band, 0f, width), y + band,
                            x + Mathf.clamp(end, 0f, width), y);
                }
            }
            Draw.reset();
        }
    }

    private static final class TaskCard extends Table {
        @Override
        protected void drawBackground(float x, float y) {
            float scale = Scl.scl(1f);
            Draw.color(taskBorder, 0.94f * parentAlpha);
            rounded(x, y, getWidth(), getHeight(), 5f * scale);
            Draw.color(taskBack, 0.98f * parentAlpha);
            rounded(x + scale, y + scale, getWidth() - 2f * scale, getHeight() - 2f * scale, 4f * scale);
            Draw.reset();
        }

        private void rounded(float x, float y, float width, float height, float radius) {
            Fill.crect(x + radius, y, width - 2f * radius, height);
            Fill.crect(x, y + radius, radius, height - 2f * radius);
            Fill.crect(x + width - radius, y + radius, radius, height - 2f * radius);
            Fill.arc(x + width - radius, y + height - radius, radius, 0.25f, 0f, 16);
            Fill.arc(x + radius, y + height - radius, radius, 0.25f, 90f, 16);
            Fill.arc(x + radius, y + radius, radius, 0.25f, 180f, 16);
            Fill.arc(x + width - radius, y + radius, radius, 0.25f, 270f, 16);
        }
    }

    private static final class DetailPlate extends Table {
        private final Color shade = new Color();

        @Override
        protected void drawBackground(float x, float y) {
            float scale = Scl.scl(1f), top = y + getHeight(), right = x + getWidth();
            float seam = top - 39f * scale;
            drawGlass(x, y, right, seam, Math.min(12f * scale, getHeight() / 8f), parentAlpha, shade, false);
            drawHousing(x, seam, right, top, scale, parentAlpha);
            Draw.color(brass, 0.85f * parentAlpha);
            Fill.crect(x + 6f * scale, seam, right - x - 12f * scale, scale);
            Draw.reset();
        }
    }

    private static void drawHousing(float left, float bottom, float right, float top, float scale, float alpha) {
        float bevel = 9f * scale;
        Draw.color(recess, alpha);
        Fill.crect(left, bottom + bevel, right - left, top - bottom - bevel * 2f);
        Fill.quad(left, top - bevel, left + bevel, top, right - bevel, top, right, top - bevel);
        Fill.quad(left, bottom + bevel, right, bottom + bevel, right - bevel, bottom, left + bevel, bottom);
        Draw.color(steel, alpha);
        Fill.crect(left + bevel, bottom + 3f * scale, right - left - bevel * 2f, top - bottom - 6f * scale);
        Draw.color(steelEdge, alpha);
        Fill.crect(left + bevel, top - 3f * scale, right - left - bevel * 2f, 2f * scale);
        Fill.crect(left + bevel, bottom + 3f * scale, right - left - bevel * 2f, scale);
    }

    /**
     * Shared holographic surface for the briefing panel and dismissible raid warnings.
     */
    public static void drawGlass(float left, float bottom, float right, float top, float cut, float alpha, Color shade, boolean dockRight) {
        if (top <= bottom || right <= left) return;
        float dock = dockRight ? right : left, outer = dockRight ? left : right;
        float corner = dockRight ? outer + cut : outer - cut;
        float nearTop = shade.set(glassTop).a(0.96f * alpha).toFloatBits();
        float farTop = shade.set(glass).a(0.93f * alpha).toFloatBits();
        float base = shade.a(0.88f * alpha).toFloatBits();
        Fill.quad(dock, bottom, base, dock, top, nearTop, corner, top, farTop, corner, bottom, base);
        Fill.quad(corner, bottom, base, corner, top, farTop, outer, top - cut, farTop, outer, bottom + cut, base);

        float scale = Scl.scl(1f);
        float spread = Math.min(7f * scale, (top - bottom) * 0.5f);
        float bright = shade.set(phosphor).a(0.38f * alpha).toFloatBits(), fade = shade.a(0f).toFloatBits();
        setGlassRim(glassRim, dock, outer, corner, top, bottom, cut, 0f, dockRight);
        setGlassRim(glowRim, dock, outer, corner, top, bottom, cut, spread, dockRight);
        for (int index = 0; index < glassRim.length; index += 2) {
            int next = (index + 2) % glassRim.length;
            Fill.quad(glassRim[index], glassRim[index + 1], bright, glowRim[index], glowRim[index + 1], fade,
                    glowRim[next], glowRim[next + 1], fade, glassRim[next], glassRim[next + 1], bright);
        }
        Lines.stroke(3.25f * scale, shade.set(phosphor).a(0.88f * alpha));
        Lines.polyline(glassRim, glassRim.length, true);
        Lines.stroke(1.1f * scale, shade.set(signal).a(0.82f * alpha));
        Lines.polyline(glassRim, glassRim.length, true);
    }

    private static void setGlassRim(float[] points, float dock, float outer, float corner, float top, float bottom,
                                    float cut, float pad, boolean dockRight) {
        float horizontal = dockRight ? -pad : pad, diagonal = pad * 0.414214f;
        float tip = corner + (dockRight ? -diagonal : diagonal);
        points[0] = dock - horizontal;
        points[1] = bottom - pad;
        points[2] = dock - horizontal;
        points[3] = top + pad;
        points[4] = tip;
        points[5] = top + pad;
        points[6] = outer + horizontal;
        points[7] = top - cut + diagonal;
        points[8] = outer + horizontal;
        points[9] = bottom + cut - diagonal;
        points[10] = tip;
        points[11] = bottom - pad;
    }

    private static boolean isEvent(MapObjective objective) {
        return objective instanceof TriggerObjective || objective instanceof JumpInTriggerObjective ||
                objective instanceof RaidEventObjective || objective instanceof WarpInvasionObjective;
    }

    private static TextureRegionDrawable icon(TextureRegion region) {
        return new TextureRegionDrawable(region == null ? Icon.ok.getRegion() : region);
    }

    private static TextureRegionDrawable briefingSeal() {
        TextureRegion seal = Core.atlas.find(WarHammerMod.name("team-mankind"));
        return icon(seal.found() ? seal : Icon.list.getRegion());
    }

    private static String time(float ticks) {
        return Float.isFinite(ticks) ? UI.formatTime((float) Math.ceil(Math.max(0f, ticks) / 60f) * 60f)
                : Core.bundle.get("wh.hud.continuous");
    }

    private static final class Projection extends Table {
        private final Table surface;
        private final Color light = new Color();
        private float reveal, gap, inset;
        private boolean dockRight;

        Projection(Table surface) {
            this.surface = surface;
        }

        @Override
        public void draw() {
            validate();
            if (surface.parent == this) {
                surface.setOrigin(Align.top);
                surface.setScale(1f, reveal);
                surface.color.a = reveal;
            }
            super.draw();
        }

        @Override
        protected void drawBackground(float x, float y) {
            float scale = Scl.scl(1f), alpha = parentAlpha;
            float right = x + getWidth(), top = y + getHeight(), seam = top - projectorHeight * scale;
            float dock = dockRight ? right : x, inward = dockRight ? -scale : scale;
            boolean hasMount = inset >= 26f;
            float lensX = Math.round(dock + inward * Math.min(inset - 2f, hasMount ? 29f : 10f));
            float lensY = Math.round(seam - (hasMount ? 6f : 2f) * scale * reveal);
            if (surface.parent == this && reveal > 0f) {
                float panelLeft = x + surface.x, panelRight = panelLeft + surface.getWidth();
                float panelTop = y + surface.y + surface.getHeight();
                float bodyHeight = surface.getHeight() * reveal, bottom = panelTop - bodyHeight;
                float edgeAlpha = reveal * alpha, cut = Math.min(13f * scale, bodyHeight / 2f);
                float paneDock = dockRight ? panelRight : panelLeft;
                float paneEnd = (dockRight ? panelLeft : panelRight) + (dockRight ? cut : -cut);
                float source = light.set(phosphor).a(0.61f * edgeAlpha).toFloatBits();
                float near = light.a(0.18f * edgeAlpha).toFloatBits();
                float far = light.a(0.02f * edgeAlpha).toFloatBits();
                Fill.quad(lensX, lensY, source, lensX, lensY, source, paneEnd, panelTop, far, paneDock, panelTop, near);
                Fill.quad(lensX, lensY, source, lensX, lensY, source, paneDock, panelTop, near, paneDock, bottom, far);
                drawGlass(panelLeft, bottom, panelRight, panelTop, cut, edgeAlpha, light, dockRight);
            }

            drawHousing(x, seam, right, top, scale, alpha);
            if (hasMount && reveal > 0f) {
                float caseEnd = Math.min(inset - 4f, 27f);
                float inside = Math.round(dock + inward * caseEnd), outside = Math.round(dock + inward * 5f);
                float left = Math.min(inside, outside), width = Math.abs(inside - outside);
                float base = Math.round(seam - 23f * scale * reveal);
                float lip = Math.round(seam - 10f * scale * reveal);
                float step = Math.max(1f, Math.round(3f * scale));
                Draw.color(recess, alpha);
                Fill.crect(left, lip, width, seam + step - lip);
                Fill.crect(left + (dockRight ? step : 0f), base, width - step, lip - base);
                if (lip - base > step * 2f) {
                    Draw.color(steel, alpha);
                    Fill.crect(left + step, base + step, width - step * 2f, lip - base - step);
                    Draw.color(brass, 0.68f * alpha * reveal);
                    Fill.crect(left + step, base + step, width - step * 2f, scale);
                }
            }
            Draw.color(recess, alpha);
            Fill.rect(lensX - inward * 2f, lensY, 10f * scale, 6f * scale);
            Draw.color(phosphor, (0.10f + 0.23f * reveal) * alpha);
            Fill.rect(lensX - inward, lensY, 7f * scale, 4f * scale);
            Draw.color(signal, (0.36f + 0.64f * reveal) * alpha);
            Fill.rect(lensX, lensY, 4f * scale, 2f * scale);
            Lines.stroke(scale);
            Draw.reset();
        }
    }
}

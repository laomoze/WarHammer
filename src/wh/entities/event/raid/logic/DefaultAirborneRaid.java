package wh.entities.event.raid.logic;

import arc.func.Cons;
import arc.graphics.g2d.TextureRegion;
import arc.scene.style.Drawable;
import arc.scene.style.TextureRegionDrawable;
import arc.scene.ui.Label;
import arc.scene.ui.ScrollPane;
import arc.scene.ui.TextButton;
import arc.scene.ui.TextField;
import arc.scene.ui.layout.Table;
import arc.struct.Seq;
import mindustry.Vars;
import mindustry.ctype.ContentType;
import mindustry.gen.Icon;
import mindustry.logic.LAssembler;
import mindustry.logic.LCategory;
import mindustry.logic.LExecutor;
import mindustry.logic.LStatement;
import mindustry.type.UnitType;
import mindustry.ui.Styles;
import mindustry.ui.dialogs.BaseDialog;
import wh.entities.event.logic.WHLogicStatements;
import wh.entities.event.logic.actionLogic.ActionLogicSupport;
import wh.entities.event.raid.RaidConfig;
import wh.entities.event.raid.RaidEvents;
import wh.ui.UIUtils;
import wh.util.struct.SeqF;

/**
 * 默认空降袭击逻辑：
 * defaultairraid <flag> <timer> <alertTime> <raidTime> <spawnerCount> <spawnerInterval> <spawnUnits> <inaccuracy>
 * <p>
 * spawnUnits 格式：
 * - 单舱地面编组： "@wh-m1,@wh-m2"
 * - 多舱地面编组： "@wh-m1;@wh-m2,@wh-m1"
 * 每个 ';' 分段对应一舱，按顺序循环；空军通过折跃入场。
 */
public class DefaultAirborneRaid extends LStatement {
    private static final int maxUnitsPerGroup = RaidConfig.airbornePodCapacity;

    public String flag = "turret";
    public String timer = "air-born-timer";
    public String alertTime = "30";
    public String raidTime = "5";
    public String spawnerCount = RaidConfig.defaultAirbornePodCount;
    public String spawnerInterval = "0.8";
    public String spawnUnits = RaidConfig.defaultAirborneUnits;
    public String inaccuracy = "30";

    public DefaultAirborneRaid(String[] tokens) {
        if (tokens.length > 1) flag = tokens[1];
        if (tokens.length > 2) timer = tokens[2];
        if (tokens.length > 3) alertTime = tokens[3];
        if (tokens.length > 4) raidTime = tokens[4];
        if (tokens.length > 5) spawnerCount = tokens[5];
        if (tokens.length > 6) spawnerInterval = tokens[6];
        if (tokens.length > 7) spawnUnits = tokens[7];
        if (tokens.length > 8) inaccuracy = tokens[8];
    }

    public DefaultAirborneRaid() {
    }

    @Override
    public void build(Table table) {
        rebuild(table);
    }

    private void rebuild(Table table) {
        table.clearChildren();

        table.table(t -> {
            t.add("Executor Flag: ");
            fields(t, flag, str -> flag = str).width(180f);
        }).left().row();

        table.table(t -> {
            t.add("Timer Name: ");
            fields(t, timer, str -> timer = str).width(180f);
        }).left().row();

        table.table(t -> {
            t.add("Alert(s): ");
            fields(t, alertTime, str -> alertTime = str);
            t.add(" Raid(s): ");
            fields(t, raidTime, str -> raidTime = str);
        }).left().row();

        table.table(t -> {
            t.add("Spawner Count: ");
            fields(t, spawnerCount, str -> spawnerCount = str);
        }).left().row();

        table.table(t -> {
            t.add("Spawner Interval(s): ");
            fields(t, spawnerInterval, str -> spawnerInterval = str);
        }).left().row();

        table.table(t -> {
            t.add("Spawner Units(groups): ");
            TextField unitsField = new TextField(spawnUnits == null ? "" : spawnUnits);
            unitsField.setMessageText("@alpha,@beta;@gamma");
            unitsField.changed(() -> spawnUnits = unitsField.getText() == null ? "" : unitsField.getText().trim());
            t.add(unitsField).width(250f).height(40f).pad(2f);
            TextButton pick = new TextButton("pick", Styles.logict);
            pick.clicked(() -> showUnitPicker(unit -> {
                appendSpawnUnit("@" + unit.name);
                rebuild(table);
            }));
            t.add(pick).size(64f, 32f).padLeft(2f);
            TextButton detail = new TextButton("detail", Styles.logict);
            detail.clicked(() -> showSpawnUnitsDetailDialog(table));
            t.add(detail).size(74f, 32f).padLeft(2f);
        }).left().row();

        table.table(t -> {
            t.add("Drop Inaccuracy Radius(tiles): ");
            fields(t, inaccuracy, str -> inaccuracy = str);
        }).left().row();

    }

    private void showUnitPicker(Cons<UnitType> onSelect) {
        Seq<UnitType> all = Vars.content.units();
        if (all == null || all.isEmpty()) return;

        Seq<UnitType> visible = all.select(unit -> unit != null && !unit.internal && !unit.isHidden());
        if (visible.isEmpty()) {
            visible = all.select(unit -> unit != null && !unit.internal);
        }
        if (visible.isEmpty()) return;
        final Seq<UnitType> pickUnits = visible;

        BaseDialog dialog = new BaseDialog("pick unit");
        dialog.cont.table(root -> {
            root.left().top();

            TextField search = new TextField("");
            search.setMessageText("search unit...");
            root.add(search).growX().height(34f).padBottom(4f).row();

            Table list = new Table();
            list.left().top();
            list.defaults().growX().pad(1f);

            UIUtils.bindContentSearch(search, list, pickUnits, unit -> {
                list.button(b -> {
                    b.left();
                    TextureRegion iconRegion = unit.fullIcon == null ? unit.uiIcon : unit.fullIcon;
                    Drawable icon = iconRegion != null && iconRegion.found() ? new TextureRegionDrawable(iconRegion) : Icon.units;
                    b.image(icon).size(18f).padRight(6f);
                    String display = unit.localizedName == null ? unit.name : unit.localizedName;
                    Label label = new Label(compactLabelText(display));
                    label.setFontScale(1.05f);
                    b.add(label).left().growX();
                }, Styles.logicTogglet, () -> {
                    onSelect.get(unit);
                    dialog.hide();
                }).growX().height(34f);
                list.row();
            });

            ScrollPane pane = new ScrollPane(list, Styles.smallPane);
            pane.setScrollingDisabled(true, false);
            pane.setFadeScrollBars(false);
            root.add(pane).width(Vars.mobile ? 360f : 320f).maxHeight(Vars.mobile ? 420f : 300f).left();
        });

        dialog.buttons.defaults().size(120f, 54f);
        dialog.buttons.button("@cancel", dialog::hide);
        dialog.show();
    }

    private String compactLabelText(String text) {
        if (text == null) return "";
        String out = text.trim();
        if (out.length() <= 20) return out;
        return out.substring(0, 19) + "...";
    }

    private void appendSpawnUnit(String token) {
        if (token == null || token.trim().isEmpty()) return;
        String out = token.trim();
        String current = spawnUnits == null ? "" : spawnUnits.trim();
        if (current.isEmpty()) {
            spawnUnits = out;
            return;
        }

        String[] groups = current.split(";");
        String lastGroup = groups.length == 0 ? "" : groups[groups.length - 1].trim();
        int count = rawUnitCount(lastGroup);

        if (current.endsWith(";") || lastGroup.isEmpty()) {
            spawnUnits = current + out;
        } else if (count >= maxUnitsPerGroup) {
            spawnUnits = current + ";" + out;
        } else {
            spawnUnits = current + "," + out;
        }
    }

    private void showSpawnUnitsDetailDialog(Table owner) {
        BaseDialog dialog = new BaseDialog("spawnUnits detail");
        final String[] lastRaw = {null};
        final Runnable[] refresh = {null};

        dialog.cont.pane(root -> {
            refresh[0] = () -> {
                root.clearChildren();
                root.left().top();
                root.defaults().left().pad(2f);

                String raw = spawnUnits == null ? "" : spawnUnits.trim();
                lastRaw[0] = raw;

                root.add("raw: " + (raw.isEmpty() ? "(empty)" : raw)).wrap().width(Vars.mobile ? 420f : 340f).left().row();
                root.table(btns -> {
                    btns.left();
                    btns.defaults().size(118f, 32f).padRight(4f);
                    btns.button("append pick", Styles.logict, () -> showUnitPicker(unit -> {
                        appendSpawnUnit("@" + unit.name);
                        if (owner != null) rebuild(owner);
                        if (refresh[0] != null) refresh[0].run();
                    }));
                    btns.button("new group", Styles.logict, () -> showUnitPicker(unit -> {
                        appendSpawnUnitAsNewGroup("@" + unit.name);
                        if (owner != null) rebuild(owner);
                        if (refresh[0] != null) refresh[0].run();
                    }));
                    btns.button("clear", Styles.logict, () -> {
                        spawnUnits = "";
                        if (owner != null) rebuild(owner);
                        if (refresh[0] != null) refresh[0].run();
                    });
                }).left().row();
                root.row();

                if (raw.isEmpty()) {
                    root.add("groups: 0").left().row();
                    return;
                }

                String[] groups = raw.split(";");
                root.add("groups: " + groups.length + ", max " + maxUnitsPerGroup + " units/group").left().row();
                root.row();

                for (int i = 0; i < groups.length; i++) {
                    String group = groups[i] == null ? "" : groups[i].trim();
                    Seq<UnitType> parsed = parseGroupUnits(group);
                    int rawCount = rawUnitCount(group);

                    StringBuilder names = new StringBuilder();
                    for (int j = 0; j < parsed.size; j++) {
                        UnitType unit = parsed.get(j);
                        if (j > 0) names.append(", ");
                        names.append(unit == null ? "null" : (unit.localizedName == null ? unit.name : unit.localizedName));
                    }
                    if (parsed.isEmpty()) {
                        names.append("(empty)");
                    }

                    int groupIndex = i;
                    root.table(line -> {
                        line.left();
                        for (UnitType type : parsed) {
                            if (type == null) continue;
                            TextureRegion iconRegion = type.fullIcon == null ? type.uiIcon : type.fullIcon;
                            Drawable icon = iconRegion != null && iconRegion.found() ? new TextureRegionDrawable(iconRegion) : Icon.units;
                            line.image(icon).size(26f).padRight(3f);
                        }
                        line.add((groupIndex + 1) + ". " + names + " (" + parsed.size + "/" + maxUnitsPerGroup + ")")
                                .wrap().width(Vars.mobile ? 370f : 290f).left();
                        TextButton addToGroup = new TextButton("+", Styles.logict);
                        addToGroup.clicked(() -> showUnitPicker(unit -> {
                            appendSpawnUnitToGroup(groupIndex, "@" + unit.name);
                            if (owner != null) rebuild(owner);
                            if (refresh[0] != null) refresh[0].run();
                        }));
                        addToGroup.setDisabled(parsed.size >= maxUnitsPerGroup);
                        line.add(addToGroup).size(30f, 30f).padLeft(4f);
                    }).left().row();
                    if (rawCount > maxUnitsPerGroup) {
                        root.add("   truncated to first " + maxUnitsPerGroup + " units").left().row();
                    }
                }
            };

            refresh[0].run();
            root.update(() -> {
                String now = spawnUnits == null ? "" : spawnUnits.trim();
                if (lastRaw[0] == null || !lastRaw[0].equals(now)) {
                    if (refresh[0] != null) refresh[0].run();
                }
            });
        }).width(Vars.mobile ? 460f : 380f).maxHeight(Vars.mobile ? 420f : 300f);

        dialog.buttons.defaults().size(120f, 54f);
        dialog.buttons.button("@ok", dialog::hide);
        dialog.show();
    }

    private void appendSpawnUnitAsNewGroup(String token) {
        if (token == null || token.trim().isEmpty()) return;
        String out = token.trim();
        String current = spawnUnits == null ? "" : spawnUnits.trim();
        if (current.isEmpty()) {
            spawnUnits = out;
            return;
        }

        while (current.endsWith(";")) {
            current = current.substring(0, current.length() - 1).trim();
        }
        if (current.isEmpty()) {
            spawnUnits = out;
        } else {
            spawnUnits = current + ";" + out;
        }
    }

    private void appendSpawnUnitToGroup(int groupIndex, String token) {
        if (token == null || token.trim().isEmpty()) return;
        if (groupIndex < 0) return;

        String out = token.trim();
        String raw = spawnUnits == null ? "" : spawnUnits.trim();
        String[] split = raw.isEmpty() ? new String[0] : raw.split(";", -1);
        SeqF<String> groups = new SeqF<>();
        for (String group : split) {
            groups.add(group == null ? "" : group.trim());
        }

        while (groups.size <= groupIndex) {
            groups.add("");
        }

        String target = groups.get(groupIndex);
        if (rawUnitCount(target) >= maxUnitsPerGroup) {
            return;
        }

        if (target.isEmpty()) {
            groups.set(groupIndex, out);
        } else {
            groups.set(groupIndex, target + "," + out);
        }

        int lastNonEmpty = -1;
        for (int i = 0; i < groups.size; i++) {
            String g = groups.get(i);
            if (g != null && !g.trim().isEmpty()) lastNonEmpty = i;
        }
        if (lastNonEmpty < 0) {
            spawnUnits = "";
            return;
        }

        StringBuilder rebuilt = new StringBuilder();
        for (int i = 0; i <= lastNonEmpty; i++) {
            if (i > 0) rebuilt.append(";");
            String group = groups.get(i);
            rebuilt.append(group == null ? "" : group.trim());
        }
        spawnUnits = rebuilt.toString();
    }

    private Seq<UnitType> parseGroupUnits(String groupRaw) {
        SeqF<UnitType> parsed = new SeqF<>();
        String text = groupRaw == null ? "" : groupRaw.trim();
        if (text.isEmpty()) return parsed;

        String[] tokens = text.split("[,|\\s]+");
        for (String token : tokens) {
            if (token == null || token.trim().isEmpty()) continue;
            parsed.add(parseUnitTypeToken(token));
            if (parsed.size >= maxUnitsPerGroup) break;
        }
        return parsed;
    }

    private int rawUnitCount(String groupRaw) {
        String text = groupRaw == null ? "" : groupRaw.trim();
        if (text.isEmpty()) return 0;
        int count = 0;
        String[] tokens = text.split("[,|\\s]+");
        for (String token : tokens) {
            if (token != null && !token.trim().isEmpty()) count++;
        }
        return count;
    }

    private UnitType parseUnitTypeToken(String token) {
        String text = token == null ? "" : token.trim();
        if (text.isEmpty()) return RaidConfig.legacyAirborneFallback();
        if (text.startsWith("@")) text = text.substring(1);

        UnitType byName = Vars.content.getByName(ContentType.unit, text);
        if (byName != null) return byName;

        Seq<UnitType> all = Vars.content.units();
        for (UnitType unit : all) {
            if (unit == null) continue;
            if (unit.name != null && unit.name.equalsIgnoreCase(text)) return unit;
        }
        return RaidConfig.legacyAirborneFallback();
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
        builder.append("defaultairraid").append(" ")
                .append(flag).append(" ").append(timer).append(" ")
                .append(alertTime).append(" ").append(raidTime).append(" ")
                .append(spawnerCount).append(" ").append(spawnerInterval).append(" ")
                .append(spawnUnits).append(" ").append(inaccuracy);
    }

    @Override
    public LExecutor.LInstruction build(LAssembler builder) {
        var count = builder.var(spawnerCount);
        var interval = builder.var(spawnerInterval);
        var units = builder.var(spawnUnits);
        var spread = builder.var(inaccuracy);
        return new RaidLogicAdapter(builder.var(flag), builder.var(timer), builder.var(alertTime), builder.var(raidTime)) {
            @Override
            boolean submit(String key, float warning, float duration, String request) {
                return RaidEvents.requestAirborne(key, warning, duration, count.numf(), interval.numf(),
                        parseSpawnerGroups(ActionLogicSupport.valueText(units)), spread.numf(), request);
            }
        };
    }

    private Seq<UnitType[]> parseSpawnerGroups(String raw) {
        SeqF<UnitType[]> loadouts = new SeqF<>();
        String text = raw == null ? "" : raw.trim();
        for (String group : text.split(";", -1)) {
            String groupText = group.trim();
            if (groupText.isEmpty()) continue;

            SeqF<UnitType> cargo = new SeqF<>();
            for (String token : groupText.split("[,|\\s]+")) {
                if (token.isEmpty()) continue;
                cargo.add(parseUnitTypeToken(token));
                if (cargo.size == maxUnitsPerGroup) {
                    loadouts.add((UnitType[]) cargo.toArray(UnitType.class));
                    cargo.clear();
                }
            }
            if (!cargo.isEmpty()) {
                loadouts.add((UnitType[]) cargo.toArray(UnitType.class));
            }
        }

        if (loadouts.isEmpty()) {
            loadouts.add(new UnitType[]{RaidConfig.legacyAirborneFallback()});
        }
        return loadouts;
    }
}

package wh.entities.event.raid.logic;

import arc.Core;
import arc.func.Cons;
import arc.func.Cons2;
import arc.scene.ui.Button;
import arc.scene.ui.ScrollPane;
import arc.scene.ui.TextButton;
import arc.scene.ui.TextField;
import arc.scene.ui.layout.Table;
import arc.struct.Seq;
import mindustry.ctype.UnlockableContent;
import mindustry.game.Team;
import mindustry.logic.LStatement;
import mindustry.ui.Styles;
import wh.ui.UIUtils;

abstract class RaidStatement extends LStatement {
    protected void pickField(Table row, String name, String value, Cons<String> setter, float width,
                             Cons2<Button, Cons<String>> showPicker) {
        TextField input = fields(row, value, setter).width(width).get();
        input.setProgrammaticChangeEvents(true);
        TextButton button = new TextButton("@wh.raid.logic.pick", Styles.logict);
        button.getLabel().setWrap(false);
        button.margin(0f, 8f, 0f, 8f);
        button.name = "wh-raid-pick-" + name;
        button.clicked(() -> showPicker.get(button, input::setText));
        row.add(button).minWidth(64f).height(38f);
    }

    protected void showTeamPicker(Button button, Cons<Team> selected) {
        showSelectTable(button, (list, hide) -> {
            for (Team team : Team.baseTeams) {
                Button option = list.button(row -> {
                    row.left();
                    row.image().size(14f).color(team.color).padRight(6f);
                    row.add(team.name);
                }, Styles.logicTogglet, () -> {
                    selected.get(team);
                    hide.run();
                }).minWidth(145f).growX().height(34f).get();
                option.name = "wh-raid-team-" + team.name;
                list.row();
            }
        });
    }

    protected <T extends UnlockableContent> void showContentPicker(Button button, Seq<T> contents,
                                                                   String defaultLabel, Cons<String> selected) {
        showSelectTable(button, (popup, hide) -> {
            popup.left();
            if (defaultLabel != null) {
                popup.button(defaultLabel, Styles.logict, () -> {
                    selected.get("null");
                    hide.run();
                }).growX().height(34f).row();
            }
            TextField search = new TextField("");
            search.setMessageText(Core.bundle.get("wh.raid.logic.search"));
            popup.add(search).growX().height(34f).padBottom(4f).row();
            Table list = new Table();
            list.top().left();
            UIUtils.bindContentSearch(search, list, contents, content -> {
                Button option = list.button(row -> {
                    row.left();
                    if (content.uiIcon != null && content.uiIcon.found())
                        row.image(content.uiIcon).size(22f).padRight(6f);
                    row.add(content.localizedName).left().growX();
                }, Styles.logicTogglet, () -> {
                    selected.get("@" + content.name);
                    hide.run();
                }).growX().height(34f).get();
                option.name = "wh-raid-content-" + content.name;
                list.row();
            });
            ScrollPane pane = new ScrollPane(list, Styles.smallPane);
            pane.setScrollingDisabled(true, false);
            popup.add(pane).width(250f).maxHeight(245f);
        });
    }
}

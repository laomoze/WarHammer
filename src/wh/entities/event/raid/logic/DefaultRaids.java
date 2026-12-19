package wh.entities.event.raid.logic;

import arc.Core;
import arc.scene.ui.TextButton;
import arc.scene.ui.layout.Table;
import mindustry.logic.LAssembler;
import mindustry.logic.LCategory;
import mindustry.logic.LExecutor;
import mindustry.logic.LStatement;
import mindustry.ui.Styles;
import mindustry.ui.dialogs.BaseDialog;
import wh.entities.event.logic.WHLogicStatements;
import wh.entities.event.raid.RaidConfig;
import wh.entities.event.raid.RaidEvents;

/**
 * 炮击地图指令：
 * wh-defaultraids <flag> <timer> <alertTime> <raidTime> <bulletDamage> <bulletSpeed> <bulletCount> <inaccuracy> [shell]
 */
public class DefaultRaids extends LStatement {
    public String flag = "turret";
    public String timer = "event-timer";
    public String alertTime = "30";
    public String raidTime = "2.5";
    public String bulletDamage = "-1";
    public String bulletSpeed = "1";
    public String bulletCount = RaidConfig.defaultBombardmentCount;
    public String inaccuracy = "10";
    public String shell = RaidConfig.automaticShell;

    public DefaultRaids(String[] tokens) {
        if (tokens.length > 1) flag = tokens[1];
        if (tokens.length > 2) timer = tokens[2];
        if (tokens.length > 3) alertTime = tokens[3];
        if (tokens.length > 4) raidTime = tokens[4];
        if (tokens.length > 5) bulletDamage = tokens[5];
        if (tokens.length > 6) bulletSpeed = tokens[6];
        if (tokens.length > 7) bulletCount = tokens[7];
        if (tokens.length > 8) inaccuracy = tokens[8];
        // 原版逻辑解析器复用参数数组，旧指令省略弹种时，这一格可能留着其他指令的参数。
        if (tokens.length > 9) {
            for (String name : RaidConfig.bombardmentShellNames()) {
                if (name.equalsIgnoreCase(tokens[9])) {
                    shell = name;
                    break;
                }
            }
        }
    }

    public DefaultRaids() {
    }


    @Override
    public void build(Table table) {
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
            t.add("Bullet Damage: ");
            fields(t, bulletDamage, str -> bulletDamage = str);
        }).left().row();

        table.table(t -> {
            t.add("Bullet Speed: ");
            fields(t, bulletSpeed, str -> bulletSpeed = str);
        }).left().row();

        table.table(t -> {
            t.add("Raid Count: ");
            fields(t, bulletCount, str -> bulletCount = str);
        }).left().row();

        table.table(t -> {
            t.add("Inaccuracy Radius(tiles): ");
            fields(t, inaccuracy, str -> inaccuracy = str);
        }).left().row();

        table.table(row -> {
            row.add("@wh.raid.logic.shell").padRight(8f);
            TextButton button = new TextButton(shellLabel(shell), Styles.logict);
            button.name = "wh-bombardment-shell";
            button.clicked(() -> chooseShell(button));
            row.add(button).minWidth(130f);
        }).left().row();
    }

    private void chooseShell(TextButton button) {
        BaseDialog dialog = new BaseDialog("@wh.raid.logic.shell");
        dialog.cont.pane(list -> {
            addShellChoice(list, dialog, button, RaidConfig.automaticShell);
            for (String name : RaidConfig.bombardmentShellNames()) {
                addShellChoice(list, dialog, button, name);
            }
        }).width(260f).maxHeight(340f);
        dialog.addCloseButton();
        dialog.show();
    }

    private void addShellChoice(Table list, BaseDialog dialog, TextButton button, String name) {
        TextButton option = list.button(shellLabel(name), Styles.defaultt, () -> {
            shell = name;
            button.setText(shellLabel(name));
            dialog.hide();
        }).growX().height(42f).get();
        option.name = "wh-shell-" + name;
        list.row();
    }

    private static String shellLabel(String name) {
        return RaidConfig.automaticShell.equalsIgnoreCase(name)
                ? Core.bundle.get("wh.raid.logic.shell.auto")
                : RaidConfig.shellTitle(name, "");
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
        builder.append("wh-defaultraids").append(" ")
                .append(flag).append(" ").append(timer).append(" ")
                .append(alertTime).append(" ").append(raidTime).append(" ")
                .append(bulletDamage).append(" ").append(bulletSpeed).append(" ")
                .append(bulletCount).append(" ").append(inaccuracy);
        if (!RaidConfig.automaticShell.equalsIgnoreCase(shell)) builder.append(" ").append(shell);
    }

    @Override
    public LExecutor.LInstruction build(LAssembler builder) {
        var damage = builder.var(bulletDamage);
        var speed = builder.var(bulletSpeed);
        var count = builder.var(bulletCount);
        var spread = builder.var(inaccuracy);
        String shellName = shell;
        return new RaidLogicAdapter(builder.var(flag), builder.var(timer), builder.var(alertTime), builder.var(raidTime)) {
            @Override
            boolean submit(String key, float warning, float duration, String request) {
                return RaidEvents.requestBombardment(key, warning, duration, damage.numf(), speed.numf(),
                        count.numi(), spread.numf(), request, shellName);
            }
        };
    }
}

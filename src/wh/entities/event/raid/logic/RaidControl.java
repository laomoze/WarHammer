package wh.entities.event.raid.logic;

import arc.func.Cons;
import arc.math.Mathf;
import arc.scene.ui.Button;
import arc.scene.ui.ScrollPane;
import arc.scene.ui.layout.Table;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.entities.bullet.BulletType;
import mindustry.game.Team;
import mindustry.logic.LAssembler;
import mindustry.logic.LCategory;
import mindustry.logic.LExecutor;
import mindustry.logic.LVar;
import mindustry.ui.Styles;
import wh.entities.event.logic.WHLogicStatements;
import wh.entities.event.logic.actionLogic.BusLogicInstruction;
import wh.entities.event.raid.Bombardment;
import wh.entities.event.raid.RaidConfig;
import wh.net.WHCall;

import static mindustry.Vars.state;
import static mindustry.Vars.tilesize;

/**
 * 按类型发起事件的地图指令：
 * wh-raidcontrol <flag> <timer> <alertTime> <raidTime> <team> <type> <count> <sourceX> <sourceY> <targetX> <targetY> <inaccuracy>
 */
public class RaidControl extends RaidStatement {
    public String flag = "flag";
    public String timer = "event-timer";
    public String alertTime = "10";
    public String raidTime = "2.5";
    public String team = "@sharded";
    public String type = "1";
    public String count = RaidConfig.defaultLegacyBombardmentCount;
    public String sourceX = "sx";
    public String sourceY = "sy";
    public String targetX = "tx";
    public String targetY = "ty";
    public String inaccuracy = "0";

    public RaidControl(String[] tokens) {
        if (tokens.length > 1) flag = tokens[1];
        if (tokens.length > 2) timer = tokens[2];
        if (tokens.length > 3) alertTime = tokens[3];
        if (tokens.length > 4) raidTime = tokens[4];
        if (tokens.length > 5) team = tokens[5];
        if (tokens.length > 6) type = tokens[6];
        if (tokens.length > 7) count = tokens[7];
        if (tokens.length > 8) sourceX = tokens[8];
        if (tokens.length > 9) sourceY = tokens[9];
        if (tokens.length > 10) targetX = tokens[10];
        if (tokens.length > 11) targetY = tokens[11];
        if (tokens.length > 12) inaccuracy = tokens[12];
    }

    public RaidControl() {
    }

    @Override
    public void build(Table table) {
        float width = 170f;

        table.table(t -> {
            t.add("Objective Flag: ");
            fields(t, flag, str -> flag = str).width(width);
        }).left().row();

        table.table(t -> {
            t.add("Timer Name: ");
            fields(t, timer, str -> timer = str).width(width);
        }).left().row();

        table.table(t -> {
            t.add("Alert Time(s): ");
            fields(t, alertTime, str -> alertTime = str).width(width);
        }).left().row();

        table.table(t -> {
            t.add("Raid Time(s): ");
            fields(t, raidTime, str -> raidTime = str).width(width);
        }).left().row();

        table.table(t -> {
            t.add("@wh.raid.logic.source-team").padRight(6f);
            pickField(t, "team", team, str -> team = str, 180f,
                    (button, selected) -> showTeamPicker(button, choice -> selected.get("@" + choice.name)));
        }).left().row();

        table.table(t -> {
            t.add("@wh.raid.logic.shell").padRight(6f);
            pickField(t, "shell", type, str -> type = str, 180f, this::showShellPicker);
        }).left().row();

        table.table(t -> {
            t.add("Raid Count: ");
            fields(t, count, str -> count = str).width(width);
        }).left().row();

        table.table(t -> {
            t.add("Inaccuracy(tiles): ");
            fields(t, inaccuracy, str -> inaccuracy = str).width(width);
        }).left().row();

        table.table(t -> {
            t.add("Source Position(tile): ");
            fields(t, sourceX, str -> sourceX = str).width(76f);
            t.add(", ");
            fields(t, sourceY, str -> sourceY = str).width(76f);
        }).left().row();

        table.table(t -> {
            t.add("Target Position(tile): ");
            fields(t, targetX, str -> targetX = str).width(76f);
            t.add(", ");
            fields(t, targetY, str -> targetY = str).width(76f);
        }).left();
    }

    private void showShellPicker(Button button, Cons<String> selected) {
        showSelectTable(button, (popup, hide) -> {
            Table list = new Table();
            list.top().left();
            for (String name : RaidConfig.bombardmentShellNames()) {
                var option = list.button(RaidConfig.shellTitle(name, ""), Styles.logict, () -> {
                    selected.get("\"" + name + "\"");
                    hide.run();
                }).growX().height(34f).get();
                option.name = "wh-raid-control-shell-" + name;
                list.row();
            }
            ScrollPane pane = new ScrollPane(list, Styles.smallPane);
            pane.setScrollingDisabled(true, false);
            popup.add(pane).width(250f).maxHeight(270f);
        });
    }

    @Override
    public LExecutor.LInstruction build(LAssembler builder) {
        return new RaidControlInstruction(
                builder.var(flag), builder.var(timer), builder.var(alertTime), builder.var(raidTime), builder.var(team),
                builder.var(type), builder.var(count), builder.var(sourceX), builder.var(sourceY), builder.var(targetX),
                builder.var(targetY), builder.var(inaccuracy)
        );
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
        builder.append("wh-raidcontrol").append(" ").append(flag).append(" ").append(timer).append(" ")
                .append(alertTime).append(" ").append(raidTime).append(" ")
                .append(team).append(" ").append(type).append(" ").append(count).append(" ")
                .append(sourceX).append(" ").append(sourceY).append(" ").append(targetX).append(" ").append(targetY).append(" ")
                .append(inaccuracy);
    }

    public static class RaidControlInstruction extends BusLogicInstruction {
        public LVar flag;
        public LVar timer;
        public LVar alertTime;
        public LVar raidTime;
        public LVar team;
        public LVar type;
        public LVar count;
        public LVar sourceX;
        public LVar sourceY;
        public LVar targetX;
        public LVar targetY;
        public LVar inaccuracy;

        public int raidCounter = 0;
        public float curTime = 0f;
        public boolean alertShown = false;

        public RaidControlInstruction(
                LVar flag, LVar timer, LVar alertTime, LVar raidTime, LVar team, LVar type, LVar count,
                LVar sourceX, LVar sourceY, LVar targetX, LVar targetY, LVar inaccuracy
        ) {
            this.flag = flag;
            this.timer = timer;
            this.alertTime = alertTime;
            this.raidTime = raidTime;
            this.team = team;
            this.type = type;
            this.count = count;
            this.sourceX = sourceX;
            this.sourceY = sourceY;
            this.targetX = targetX;
            this.targetY = targetY;
            this.inaccuracy = inaccuracy;
        }

        @Override
        protected boolean canStart(LExecutor executor) {
            if (!RaidLogicAdapter.worldProcessor(executor)) return false;
            String request = RaidLogicAdapter.flagKey(flag);
            return (request.isEmpty() || state.rules.objectiveFlags.contains(request))
                    && bulletType() != null && shootTeam() != null
                    && Float.isFinite(alertTime.numf()) && Float.isFinite(raidTime.numf())
                    && Float.isFinite(sourceX.numf()) && Float.isFinite(sourceY.numf())
                    && Float.isFinite(targetX.numf()) && Float.isFinite(targetY.numf())
                    && Float.isFinite(inaccuracy.numf());
        }

        @Override
        protected boolean canUpdate() {
            return !state.isPaused();
        }

        @Override
        protected boolean updateAction() {
            String request = RaidLogicAdapter.flagKey(flag);
            if (!RaidLogicAdapter.worldProcessor(executor()) || !request.isEmpty() && !state.rules.objectiveFlags.contains(request)) {
                reset();
                return true;
            }

            float alert = Math.max(0f, alertTime.numf());
            float raid = Math.max(0.001f, raidTime.numf());
            float total = alert + raid;
            curTime = Math.min(total, curTime + Time.delta / Time.toSeconds);

            if (!alertShown) {
                showAlert(alert);
            }

            if (curTime >= alert) {
                int shots = Math.max(0, count.numi());
                int due = curTime >= total ? shots : Mathf.round((curTime - alert) / raid * shots);
                while (raidCounter < due) {
                    raidCounter++;
                    createBullet();
                }
            }

            if (curTime < total) return false;
            if (!request.isEmpty()) state.rules.objectiveFlags.remove(request);
            reset();
            return true;
        }

        @Override
        protected void cancelAction() {
            reset();
        }

        private void reset() {
            if (alertShown) WHCall.warnHudPacket(RaidLogicAdapter.flagKey(timer), "", -1f, 0f, 0f, 0f, 0f, 0f);
            curTime = 0f;
            raidCounter = 0;
            alertShown = false;
        }

        private void showAlert(float alertSeconds) {
            var bullet = bulletType();
            if (bullet == null) return;
            alertShown = true;
            raidCounter = 0;

            String timerKey = RaidLogicAdapter.flagKey(timer);
            float sx = sourceX.numf() * tilesize;
            float sy = sourceY.numf() * tilesize;
            float tx = targetX.numf() * tilesize;
            float ty = targetY.numf() * tilesize;
            if (bullet.speed == 0f) {
                sx = tx;
                sy = ty;
            }
            WHCall.warnHudPacket(timerKey, RaidConfig.bombardmentAlert(bullet), alertSeconds,
                    inaccuracy.numf(), sx, sy, tx, ty, shootTeam());
        }

        private Team shootTeam() {
            Team configured = team.team();
            return configured == null ? state.rules.waveTeam : configured;
        }

        private void createBullet() {
            BulletType bullet = bulletType();
            Team shootTeam = shootTeam();
            if (bullet == null || shootTeam == null) {
                return;
            }

            float spread = Math.max(0f, inaccuracy.numf()) * tilesize;
            Tmp.v1.trns(Mathf.random(360f), Mathf.sqrt(Mathf.random()) * spread);

            float sx = sourceX.numf() * tilesize;
            float sy = sourceY.numf() * tilesize;
            float tx = Mathf.clamp(targetX.numf() * tilesize + Tmp.v1.x, 0f, Vars.world.unitWidth() - tilesize);
            float ty = Mathf.clamp(targetY.numf() * tilesize + Tmp.v1.y, 0f, Vars.world.unitHeight() - tilesize);
            Bombardment.launchShell(bullet, shootTeam, sx, sy, tx, ty, -1f, 1f);
        }

        private BulletType bulletType() {
            if (type.obj() instanceof String name) return RaidConfig.bombardmentBullet(name.trim());
            int typeId = type.numi();
            if (typeId >= 10000) return Vars.content.bullet(typeId - 10000);
            return RaidConfig.legacyBombardmentBullet(typeId);
        }
    }
}

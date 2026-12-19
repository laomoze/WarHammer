package wh.entities.world.blocks.defense;

import arc.Core;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Mathf;
import arc.math.geom.Point2;
import arc.math.geom.Vec2;
import arc.scene.ui.layout.Scl;
import arc.scene.ui.layout.Table;
import arc.util.*;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.content.StatusEffects;
import mindustry.core.NetServer;
import mindustry.core.World;
import mindustry.entities.units.StatusEntry;
import mindustry.game.Team;
import mindustry.gen.*;
import mindustry.graphics.Drawf;
import mindustry.graphics.Pal;
import mindustry.io.TypeIO;
import mindustry.logic.Ranged;
import mindustry.type.Item;
import mindustry.type.ItemStack;
import mindustry.type.UnitType;
import mindustry.ui.Bar;
import mindustry.ui.Styles;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.meta.Stat;
import mindustry.world.meta.StatValues;
import wh.content.WHFx;
import wh.content.WHItems;
import wh.entities.event.raid.AirRaidFlight;
import wh.entities.world.entities.AirRaiderUnitType;
import wh.ui.UIUtils;
import wh.util.struct.IntSeqF;
import wh.util.struct.SeqF;

import static mindustry.Vars.*;
import static wh.core.WarHammerMod.name;

public class AirRaiderCallBlock extends Block{
    public int maxMount = 5;
    public float range = 1500f, starfRange = 600f;
    public float reloadTime = 600f, delayTime = 240f;
    public float spawnAngleSpread = 15f, spawnLateralSpread = 8f;
    public StatusEntry statusEntry = new StatusEntry().set(StatusEffects.none, 0f);

    public final SeqF<AttackModeUnitPlan> plans = new SeqF<>();

    public AirRaiderCallBlock(String name){
        super(name);
        size = 3;
        hasPower = hasItems = update = configurable = solid = sync = true;
        itemCapacity = 50;
        copyConfig = false;

        config(int[].class, (AirRaiderUnitBuild build, int[] order) -> {
            if (!net.client()) build.commandAll(order);
        });
    }

    public void addPlan(int id, String key, UnitType unit, int cost, boolean twoPoints) {
        // 编号用于读档和同步。可以调整显示顺序，但不能重用编号。
        if (id < 0 || id >= 255 || plan(id) != null || unit == null || cost < 1) {
            throw new IllegalArgumentException("Invalid air raid plan: " + key);
        }
        plans.add(new AttackModeUnitPlan(id, key, unit, ItemStack.with(WHItems.sealedPromethium, cost), twoPoints));
    }

    private @Nullable AttackModeUnitPlan plan(int id) {
        for (AttackModeUnitPlan plan : plans) {
            if (plan.id == id) return plan;
        }
        return null;
    }

    @Override
    public void setBars(){
        super.setBars();
        addBar("reload", (AirRaiderUnitBuild build) -> new Bar(
                () -> Core.bundle.get(build.canSpawn ? "bar.wh-airraid-launch" : "bar.wh-reload"),
                () -> Pal.ammo,
                () -> build.canSpawn ? Mathf.clamp(1f - build.delay / delayTime) : Mathf.clamp(build.reload / reloadTime)
        ));
        addBar("team-builds", (AirRaiderUnitBuild build) -> new Bar(
                () -> Core.bundle.get("bar.wh-amount") + " " + count(build.team) + " / " + maxMount,
                () -> Pal.accent,
                () -> maxMount <= 0 ? 1f : Mathf.clamp((float) count(build.team) / maxMount)
        ));
    }

    private int count(Team team) {
        return team.data().getBuildings(this).size;
    }

    @Override
    public boolean canPlaceOn(Tile tile, Team team, int rotation){
        return (team == Team.derelict || maxMount <= 0 || count(team) < maxMount) && super.canPlaceOn(tile, team, rotation);
    }

    @Override
    public void setStats(){
        super.setStats();
        for (AttackModeUnitPlan plan : plans) {
            stats.add(Stat.ammo, StatValues.items(plan.requirements));
            stats.add(Stat.unitType, StatValues.content(plan.unit));
            stats.add(Stat.weapons, StatValues.weapons(plan.unit, plan.unit.weapons));
        }
    }

    public static class AttackModeUnitPlan{
        public final int id;
        public final String key;
        public final UnitType unit;
        public final ItemStack[] requirements;
        public final boolean twoPoints;

        AttackModeUnitPlan(int id, String key, UnitType unit, ItemStack[] requirements, boolean twoPoints) {
            this.id = id;
            this.key = key;
            this.unit = unit;
            this.requirements = requirements;
            this.twoPoints = twoPoints;
        }
    }

    public class AirRaiderUnitBuild extends Building implements Ranged{
        public @Nullable AttackModeUnitPlan currentPlan;
        public boolean canSpawn;
        public float delay, reload;
        protected final Vec2 firstTarget = new Vec2(), secondaryTarget = new Vec2();
        private final SeqF<AirRaiderUnitType> spawnedUnits = new SeqF<>();
        private final IntSeqF readUnits = new IntSeqF();

        // 选点留在本地，点出击才把航线发给主机。
        private @Nullable AttackModeUnitPlan selectedPlan;
        // 0：选完或未选；1：选目标/起点；2：选终点。
        private int selecting;
        private @Nullable Runnable closePicker;
        private final Vec2 selectedFirst = new Vec2(), selectedSecond = new Vec2();

        @Override
        public void created() {
            firstTarget.set(this);
            secondaryTarget.set(this);
        }

        @Override
        public float range(){
            return range;
        }

        @Override
        public boolean acceptItem(Building source, Item item) {
            return item == WHItems.sealedPromethium && items.get(item) < getMaximumAccepted(item);
        }

        private boolean validTargets(AttackModeUnitPlan plan, Vec2 first, Vec2 second) {
            return plan != null && validPoint(first) && !first.within(this, 1f) && within(first, range) &&
                    (!plan.twoPoints || validPoint(second) && !second.within(first, 1f) && second.within(first, starfRange));
        }

        private boolean validPoint(Vec2 pos) {
            return Float.isFinite(pos.x) && Float.isFinite(pos.y) && world.tileWorld(pos.x, pos.y) != null;
        }

        private void selectTargets(Table table, AttackModeUnitPlan plan) {
            selectedPlan = plan;
            selecting = 1;
            selectedFirst.set(this);
            selectedSecond.set(this);
            if (plan.twoPoints) {
                closePicker = UIUtils.selectTwoPos(table, this::confirmFirst, (first, second) -> {
                    Tile tile = world.tile(second.x, second.y);
                    if (tile == null || !validTargets(plan, selectedFirst, Tmp.v1.set(tile.worldx(), tile.worldy()))) {
                        ui.showInfoToast(Core.bundle.get("wh-airraid-invalid-second"), 2f);
                        return false;
                    }
                    selectedSecond.set(tile.worldx(), tile.worldy());
                    selecting = 0;
                    closePicker = null;
                    return true;
                }, () -> control.input.config.getSelected() == this);
            }else{
                closePicker = UIUtils.selectPos(table, this::confirmFirst, () -> control.input.config.getSelected() == this);
            }
        }

        private boolean confirmFirst(Point2 pos) {
            if (canSpawn) return false;
            Tile tile = world.tile(pos.x, pos.y);
            if (tile == null || !within(tile.worldx(), tile.worldy(), range) || within(tile.worldx(), tile.worldy(), 1f)) {
                ui.showInfoToast(Core.bundle.get("wh-airraid-invalid-first"), 2f);
                return false;
            }
            selectedFirst.set(tile.worldx(), tile.worldy());
            selectedSecond.set(selectedFirst);
            selecting = selectedPlan.twoPoints ? 2 : 0;
            if (selecting == 0) closePicker = null;
            return true;
        }

        @Override
        public void onConfigureClosed() {
            if (closePicker != null) {
                closePicker.run();
                closePicker = null;
            }
            selecting = 0;
            selectedPlan = null;
        }

        @Override
        public void updateTableAlign(Table table) {
            super.updateTableAlign(table);
            table.keepInStage();
            if (canSpawn && selecting != 0) onConfigureClosed();
        }

        @Override
        public void buildConfiguration(Table table) {
            onConfigureClosed();
            if (net.client()) Call.requestBlockSnapshot(pos());
            float screenWidth = Core.scene.getWidth() / Scl.scl(1f);
            float screenHeight = Core.scene.getHeight() / Scl.scl(1f);
            table.background(Tex.paneSolid);
            var panel = table.table().width(Math.min(292f, screenWidth - 16f)).get();
            panel.margin(12f);
            panel.table(header -> {
                header.image(Icon.modeAttack).size(18f).padRight(8f);
                header.add("@wh-airraid-panel").growX().left();
            }).growX().padBottom(8f).row();
            panel.image(Tex.whiteui).color(Pal.gray).height(1f).growX().padBottom(8f).row();
            panel.table(header -> {
                header.add("@wh-airraid-mode").fontScale(0.85f).color(Color.lightGray).growX().left().padLeft(10f);
                header.add("@wh-airraid-fuel").fontScale(0.85f).color(Color.lightGray).padRight(12f);
            }).growX().padBottom(5f).row();

            var list = panel.pane(rows -> {
                rows.defaults().height(40f).growX().padBottom(4f);
                for (AttackModeUnitPlan plan : plans) {
                    var icon = Core.atlas.find(name(plan.key), plan.unit.uiIcon);
                    ItemStack fuel = plan.requirements[0];
                    rows.button(Core.bundle.get("wh-" + plan.key), Styles.togglet, () -> selectTargets(table, plan))
                            .disabled(b -> canSpawn || selecting != 0)
                            .checked(b -> (canSpawn ? currentPlan : selectedPlan) == plan)
                            .with(b -> {
                                var label = b.getLabel();
                                b.clearChildren();
                                b.margin(0f);
                                b.image(icon).size(24f).pad(0f, 8f, 0f, 8f);
                                b.add(label).growX().left().labelAlign(Align.left).wrapLabel(true);
                                b.image(fuel.item.uiIcon).size(18f).padLeft(8f);
                                b.add(Integer.toString(fuel.amount)).width(30f).labelAlign(Align.right).pad(0f, 4f, 0f, 12f);
                            }).row();
                }
            }).maxHeight(Mathf.clamp(screenHeight - 154f, 48f, 176f)).growX().get();
            list.setScrollingDisabled(true, false);
            list.setOverscroll(false, false);
            if (net.client()) {
                var refresh = new Interval(1);
                // 快照可能丢包，面板打开时定期向主机补查。
                list.update(() -> {
                    if (control.input.config.getSelected() == this && refresh.get(60f))
                        Call.requestBlockSnapshot(pos());
                });
            }
            panel.row();
            panel.label(() -> {
                if (!canSpawn && selecting == 1) {
                    return Core.bundle.get(selectedPlan.twoPoints ? "wh-airraid-pick-first" : "wh-airraid-pick-target");
                }
                if (!canSpawn && selecting == 2) return Core.bundle.get("wh-airraid-pick-second");
                String reason = launchBlocked(selectedPlan, selectedFirst, selectedSecond);
                return reason == null ? Core.bundle.format("wh-airraid-ready", Core.bundle.get("wh-" + selectedPlan.key)) : Core.bundle.get(reason);
            }).growX().height(34f).wrapLabel(true).labelAlign(Align.left).padLeft(4f).row();
            panel.table(actions -> {
                actions.button("@wh-airraid-launch", Styles.defaultt, () -> {
                    if (selecting != 0 || !canLaunch(selectedPlan, selectedFirst, selectedSecond)) return;
                    configure(new int[]{selectedPlan.id,
                            Point2.pack(World.toTile(selectedFirst.x), World.toTile(selectedFirst.y)),
                            Point2.pack(World.toTile(selectedSecond.x), World.toTile(selectedSecond.y))});
                }).height(38f).growX().disabled(b -> selecting != 0 || !canLaunch(selectedPlan, selectedFirst, selectedSecond));
                actions.button("@cancel", Icon.cancel, Styles.defaultt, 14f, this::onConfigureClosed).size(88f, 38f).padLeft(6f)
                        .disabled(b -> selectedPlan == null || canSpawn);
            }).growX();
        }

        @Override
        public void drawConfigure(){
            Drawf.dashCircle(x, y, range, team.color);
            AttackModeUnitPlan plan = canSpawn ? currentPlan : selectedPlan;
            Vec2 first = canSpawn ? firstTarget : selectedFirst, second = canSpawn ? secondaryTarget : selectedSecond;
            boolean pickingEnd = !canSpawn && selecting == 2;
            if (!pickingEnd && ((!canSpawn && selecting != 0) || !validTargets(plan, first, second))) return;
            Drawf.target(first.x, first.y, 8f, team.color);
            if (plan.twoPoints) {
                Drawf.text(Core.bundle.get("wh-airraid-first"), first.x, first.y + 16f, Color.white);
                if (pickingEnd) {
                    Drawf.dashCircle(first.x, first.y, starfRange, team.color);
                } else {
                    drawStrafeFrame(first, second);
                    Drawf.dashLine(team.color, first.x, first.y, second.x, second.y);
                    Drawf.arrow(first.x, first.y, second.x, second.y, first.dst(second) / 2f, 6f, team.color);
                    Drawf.target(second.x, second.y, 8f, team.color);
                    Drawf.text(Core.bundle.get("wh-airraid-second"), second.x, second.y + 16f, Color.white);
                }
            }
        }

        private void drawStrafeFrame(Vec2 first, Vec2 second) {
            // 渐变框标示扫射方向，不表示命中范围。
            Vec2 along = Tmp.v1.set(second).sub(first).setLength(12f);
            Vec2 side = Tmp.v2.set(-along.y, along.x).setLength(20f);
            float x1 = first.x - along.x, y1 = first.y - along.y;
            float x2 = second.x + along.x, y2 = second.y + along.y;
            float edge = Tmp.c1.set(team.color).a(0.32f).toFloatBits();
            float clear = Tmp.c1.a(0f).toFloatBits();
            Fill.quad(x1, y1, clear, x2, y2, clear,
                    x2 + side.x, y2 + side.y, edge, x1 + side.x, y1 + side.y, edge);
            Fill.quad(x1 - side.x, y1 - side.y, edge, x2 - side.x, y2 - side.y, edge,
                    x2, y2, clear, x1, y1, clear);

            Lines.stroke(0.85f, team.color);
            Draw.alpha(0.65f);
            Lines.beginLine();
            Lines.linePoint(x1 - side.x, y1 - side.y);
            Lines.linePoint(x2 - side.x, y2 - side.y);
            Lines.linePoint(x2 + side.x, y2 + side.y);
            Lines.linePoint(x1 + side.x, y1 + side.y);
            Lines.endLine(true);
            Draw.reset();
        }

        private @Nullable String launchBlocked(@Nullable AttackModeUnitPlan plan, Vec2 first, Vec2 second) {
            if (!isValid() || !enabled || !isAdded()) return "wh-airraid-disabled";
            if (canSpawn) return "bar.wh-airraid-launch";
            if (plan == null || !validTargets(plan, first, second)) return "wh-select-targets";
            if (power != null && !(power.status >= 0.99f)) return "wh-airraid-no-power";
            if (!(reload >= reloadTime)) return "wh-airraid-reloading";
            if (!items.has(plan.requirements)) return "wh-airraid-no-fuel";
            return null;
        }

        private boolean canLaunch(@Nullable AttackModeUnitPlan plan, Vec2 first, Vec2 second) {
            return launchBlocked(plan, first, second) == null;
        }

        private void commandAll(int[] order) {
            if (order.length != 3) return;
            var plan = plan(order[0]);
            if(plan == null) return;
            Tile first = world.tile(order[1]), second = plan.twoPoints ? world.tile(order[2]) : first;
            if (first == null || second == null) return;
            Vec2 start = new Vec2(first.worldx(), first.worldy()), end = new Vec2(second.worldx(), second.worldy());
            if (!canLaunch(plan, start, end)) return;

            // 每座指挥部都由主机检查队伍、距离和材料。
            indexer.eachBlock(team, start.x, start.y, range,
                    b -> b.block == block && b instanceof AirRaiderUnitBuild build && build.canLaunch(plan, start, end),
                    b -> {
                        AirRaiderUnitBuild build = (AirRaiderUnitBuild) b;
                        build.items.remove(plan.requirements);
                        build.currentPlan = plan;
                        build.firstTarget.set(start);
                        build.secondaryTarget.set(end);
                        build.reload = build.delay = 0f;
                        build.canSpawn = true;
                        if (net.server()) NetServer.syncBuilding(build);
                    });
            Call.effect(WHFx.attackWarningRange, start.x, start.y, 80f, team.color);
        }

        @Override
        public void updateTile() {
            if (net.client()) {
                // 客户端只更新显示，扣料和起飞都由主机处理。
                if (canSpawn) delay = Math.min(delayTime, delay + Time.delta);
                else reload = Math.min(reloadTime, reload + edelta());
                return;
            }
            if (!readUnits.isEmpty()) {
                for (int i = 0; i < readUnits.size; i++) {
                    if (Groups.unit.getByID(readUnits.get(i)) instanceof AirRaiderUnitType plane && plane.team == team) {
                        spawnedUnits.addUnique(plane);
                    }
                }
                readUnits.clear();
            }
            // 离场前可能还有延迟发射，先保留飞机引用。
            spawnedUnits.removeAll(plane -> !plane.isAdded());
            if (canSpawn) {
                delay += Time.delta;
                if (delay >= delayTime) {
                    canSpawn = false;
                    if (validTargets(currentPlan, firstTarget, secondaryTarget)) spawnRaiderUnit();
                    if (net.server()) NetServer.syncBuilding(this);
                }
            } else {
                if (reload < reloadTime) {
                    reload = Math.min(reloadTime, reload + edelta());
                    if (net.server() && reload >= reloadTime) NetServer.syncBuilding(this);
                }
            }
        }

        private void spawnRaiderUnit() {
            if (!(currentPlan.unit.create(team) instanceof AirRaiderUnitType plane)) return;
            Vec2 second = currentPlan.twoPoints ? secondaryTarget : null;
            if (!AirRaidFlight.prepare(plane, firstTarget, second, angleTo(firstTarget), spawnAngleSpread, spawnLateralSpread))
                return;
            plane.apply(statusEntry.effect, statusEntry.time);
            AirRaidFlight.launch(plane);
            spawnedUnits.add(plane);
        }

        private void cancel() {
            canSpawn = false;
            delay = 0f;
            for (AirRaiderUnitType plane : spawnedUnits) plane.abort();
            for (int i = 0; i < readUnits.size; i++) {
                if (Groups.unit.getByID(readUnits.get(i)) instanceof AirRaiderUnitType plane && plane.team == team)
                    plane.abort();
            }
            spawnedUnits.clear();
            readUnits.clear();
        }

        @Override
        public void onRemoved() {
            if (!net.client()) cancel();
            super.onRemoved();
        }

        @Override
        public void changeTeam(Team next, boolean updatePower) {
            if (next != team && !net.client()) cancel();
            super.changeTeam(next, updatePower);
        }

        // 保留 v1 的字段顺序。航线由飞机自己续档，建筑不重发命令。
        @Override
        public byte version(){
            return 1;
        }

        @Override
        public void read(Reads read, byte revision) {
            super.read(read, revision);
            canSpawn = read.bool();
            delay = read.f();
            reload = read.f();
            read.f(); // 旧升温
            read.f(); // 旧绘制进度
            int count = read.ub();
            read.i(); // 旧飞机总数
            readUnits.clear();
            for (int i = 0; i < count; i++) readUnits.add(read.i());
            TypeIO.readVec2(read, firstTarget);
            TypeIO.readVec2(read, secondaryTarget);
            read.f(); // 旧离场点 X
            read.f(); // 旧离场点 Y
            currentPlan = plan(read.ub());
        }

        @Override
        public void write(Writes write){
            super.write(write);
            write.bool(canSpawn);
            write.f(delay);
            write.f(reload);
            write.f(0f);
            write.f(0f);
            int total = !readUnits.isEmpty() ? readUnits.size : spawnedUnits.size;
            int count = Math.min(total, 255);
            write.b(count);
            write.i(total);
            for (int i = 0; i < count; i++) write.i(!readUnits.isEmpty() ? readUnits.get(i) : spawnedUnits.get(i).id);
            TypeIO.writeVec2(write, firstTarget);
            TypeIO.writeVec2(write, secondaryTarget);
            write.f(0f);
            write.f(0f);
            write.b(currentPlan == null ? 255 : currentPlan.id);
        }
    }
}

package wh.entities.world.blocks.unit.AirBorne;

import arc.Core;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Lines;
import arc.math.Mathf;
import arc.math.geom.Point2;
import arc.math.geom.Vec2;
import arc.scene.style.TextureRegionDrawable;
import arc.scene.ui.Button;
import arc.scene.ui.Image;
import arc.scene.ui.ScrollPane;
import arc.scene.ui.layout.Scl;
import arc.scene.ui.layout.Table;
import arc.struct.IntIntMap;
import arc.struct.IntSeq;
import arc.struct.Seq;
import arc.util.*;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.Vars;
import mindustry.content.Items;
import mindustry.content.StatusEffects;
import mindustry.core.NetServer;
import mindustry.core.UI;
import mindustry.ctype.UnlockableContent;
import mindustry.entities.Units;
import mindustry.game.Team;
import mindustry.gen.Building;
import mindustry.gen.Icon;
import mindustry.gen.Tex;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import mindustry.io.TypeIO;
import mindustry.logic.LAccess;
import mindustry.type.*;
import mindustry.ui.Bar;
import mindustry.ui.Styles;
import mindustry.ui.dialogs.BaseDialog;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.meta.*;
import mindustry.world.modules.ItemModule;
import wh.entities.AirborneSpawner;
import wh.entities.WorldRegister;
import wh.ui.UIUtils;
import wh.util.struct.IntSeqF;
import wh.util.struct.SeqF;

import java.util.Arrays;

import static mindustry.Vars.tilesize;

public class AirborneUnitCallBlock extends Block{
    public boolean useCoreItems = true;
    public final int GROUP_AMOUNT = 4;

    public SeqF<UnitSpacePlan> plans = new SeqF<>();

    public float reload = 60f * 45f;
    public float dropLifetime = 180;
    public float range = 600;
    public float spawnRadius = 90;

    public int maxSpawnCount = 3;
    public int maxBoostItemsPerUnit = 20;
    public int buffThresholdItems = 24;
    public int maxSpawnersPerWave = 12;
    public float spawnerInterval = 120;

    public Item boostItem = Items.phaseFabric;
    public float shieldPerBoostItem = 20f;
    public StatusEffect boostStatus = StatusEffects.none;
    public float boostStatusDuration = 60f * 10f;

    protected int[] capacities = {};

    public AirborneUnitCallBlock(String name){
        super(name);
        update = true;
        sync = true;
        configurable = true;
        saveConfig = true;
        clearOnDoubleTap = true;
        logicConfigurable = true;
        copyConfig = true;

        acceptsItems = true;
        hasPower = true;
        hasItems = true;
        separateItemCapacity = true;
        itemCapacity = 120;
        unloadable = true;
        solid = true;
        commandable = true;
        envEnabled = Env.any;
        group = BlockGroup.units;

        config(Integer.class, AirborneUnitCallBuild::setPlan);
        config(UnitType.class, (AirborneUnitCallBuild build, UnitType type) -> {
            int next = plans.indexOf(p -> p.unit == type);
            build.setPlan(next);
        });
        // 旧蓝图及地图里的配置仍可能是字符串。
        config(String.class, (AirborneUnitCallBuild build, String data) -> build.applyGroupConfig(data));
        config(int[].class, (AirborneUnitCallBuild build, int[] data) -> build.applyGroupConfig(data));
        config(Boolean.class, (AirborneUnitCallBuild build, Boolean confirmDeploy) -> {
            if(Boolean.TRUE.equals(confirmDeploy)){
                build.executeConfirmDeploy();
            }
        });
        config(Point2.class, (AirborneUnitCallBuild build, Point2 data) -> build.setAmountAndBoost(data.x, data.y));
        config(Vec2.class, (AirborneUnitCallBuild build, Vec2 pos) -> build.setSpawnPos(pos));
        configClear((AirborneUnitCallBuild build) -> build.commandPos = null);
    }

    public void addPlan(UnitType unit, int space, ItemStack... requirements){
        plans.add(new UnitSpacePlan(unit, space, requirements));
    }

    public int maxCapacityLimit(){
        return Math.max(1, maxSpawnCount * GROUP_AMOUNT);
    }

    @Override
    public void init(){
        super.init();

        capacities = new int[Vars.content.items().size];
        for(UnitSpacePlan plan : plans){
            for(ItemStack stack : plan.requirements){
                int max = Math.max(1, stack.amount) * Math.max(1, maxSpawnCount);
                capacities[stack.item.id] = Math.max(capacities[stack.item.id], max);
            }
        }
        if(boostItem != null){
            capacities[boostItem.id] = Math.max(capacities[boostItem.id], Math.max(1, maxBoostItemsPerUnit) * Math.max(1, maxSpawnCount));
        }

        clipSize = Math.max(clipSize, range + spawnRadius + 32f);
    }

    @Override
    public void getPlanConfigs(Seq<UnlockableContent> options){
        for(UnitSpacePlan plan : plans){
            if(!plan.unit.isBanned()){
                options.add(plan.unit);
            }
        }
    }

    @Override
    public void setStats(){
        super.setStats();
        stats.add(Stat.range, range / tilesize, StatUnit.blocks);
        stats.add(Stat.reload, reload / 60f, StatUnit.seconds);
        stats.add(Stat.maxUnits, maxCapacityLimit(), StatUnit.none);
        stats.add(Stat.booster, table -> {
            table.left();
            table.add("[lightgray]" + Core.bundle.get("wh-airborne-amount") + ": " + maxSpawnCount + " x " + GROUP_AMOUNT + " = " + maxCapacityLimit()).left().row();
            table.add("[lightgray]" + Core.bundle.get("wh-airborne-spawn-interval") + ": " +
            Strings.autoFixed(spawnerInterval / 60f, 2) + "s").left().row();
            if(boostItem != null){
                table.add(Core.bundle.get("wh-airborne-boost") + ": " + boostItem.localizedName).left().row();
                table.add("[lightgray]+" + shieldPerBoostItem + " shield / item, " +
                Core.bundle.get("wh-airborne-buff-threshold") + ": " + buffThresholdItems).left().row();
                table.add("[lightgray]" + Core.bundle.get("wh-airborne-max-boost") + ": " + maxBoostItemsPerUnit).left().row();
                if(boostStatus != null && boostStatus != StatusEffects.none){
                    table.add("[lightgray]buff: " + boostStatus.localizedName +
                    " (" + Strings.autoFixed(boostStatusDuration / 60f, 1) + "s)").left();
                }else{
                    table.add("[lightgray]buff: none").left();
                }
            }
        });
        stats.add(Stat.output, table -> {
            table.left();
            table.defaults().left().growX().pad(4f);
            table.row();
            for(UnitSpacePlan plan : plans){
                table.table(Styles.grayPanel, panel -> {
                    panel.left().top();
                    panel.defaults().left().top();
                    panel.margin(6f);
                    panel.image(plan.unit.uiIcon).size(40f).pad(6f).top();
                    panel.table(info -> {
                        info.left();
                        info.add(plan.unit.localizedName).left().row();
                        info.add("[lightgray]" + Core.bundle.get("wh-airborne-space") + ": " + plan.space).left();
                        info.row();
                        int maxCount = Math.max(1, (maxSpawnCount * GROUP_AMOUNT) / Math.max(1, plan.space));
                        info.add("[lightgray]" + Core.bundle.get("wh-airborne-max-count") + ": " + maxCount).left();
                    }).growX().left().top().pad(4f);
                    panel.table(cost -> {
                        cost.left();
                        for(ItemStack stack : plan.requirements){
                            cost.add(StatValues.stack(stack.item, stack.amount, true)).pad(3f);
                        }
                        if(boostItem != null){
                            cost.add(StatValues.stack(boostItem, 1, true)).pad(3f);
                        }
                    }).left().top().padRight(6f).padLeft(8f);
                }).left().growX().fillX().minWidth(460f).pad(4f);
                table.row();
            }
        });
    }

    @Override
    public void setBars(){
        super.setBars();

        addBar("progress", (AirborneUnitCallBuild build) -> new Bar("bar.progress", Pal.ammo, build::progress));
        addBar("capacity", (AirborneUnitCallBuild build) -> new Bar(
        () -> Core.bundle.get("bar.wh-capacity") + ": " + build.usedCapacity + "/" + build.capacityLimit(),
        () -> Pal.techBlue,
        () -> build.capacityLimit() <= 0 ? 0f : Mathf.clamp((float)build.usedCapacity / build.capacityLimit())
        ));
    }

    @Override
    public boolean canPlaceOn(Tile tile, Team team, int rotation){
        if(WorldRegister.blockCount(this) > 0){
            if (!Vars.headless && Vars.renderer != null) {
                drawPlaceText(Core.bundle.get("wh-airborne-only-one"), tile.x, tile.y, false);
            }
            return false;
        }
        return super.canPlaceOn(tile, team, rotation);
    }

    public static class UnitSpacePlan{
        public UnitType unit;
        public int space;
        public ItemStack[] requirements;

        public UnitSpacePlan(UnitType unit, int space, ItemStack[] requirements){
            this.unit = unit;
            this.space = Math.max(1, space);
            this.requirements = requirements == null ? ItemStack.empty : requirements;
        }
    }

    public class AirborneUnitCallBuild extends Building{
        public Vec2 spawnPos = new Vec2();
        public @Nullable Vec2 commandPos;

        public float warmup;
        public float buildProgress;
        public boolean needConfirmDeploy = true;

        public int currentPlan = -1;
        public SeqF<IntSeq> activeGroups = new SeqF<>();
        public SeqF<IntSeq> pendingGroups = new SeqF<>();
        public int editingGroup = 0;
        public int spawnAmount = 1;
        public int boostItemsPerUnit = 0;
        public int pendingSpawnAmount = 1;
        public int pendingBoostItemsPerUnit = 0;

        public int activeCapacity;
        public int usedCapacity;
        public long spawnFlag;

        protected final SeqF<PendingCapacity> pendingCaps = new SeqF<>();

        @Override
        public void add(){
            if(!added){
                WorldRegister.registerBuild(this);
            }
            super.add();
        }

        @Override
        public void remove(){
            if(added){
                WorldRegister.unregisterBuild(this);
            }
            super.remove();
        }

        @Override
        public void created(){
            super.created();
            if(currentPlan == -1){
                currentPlan = defaultPlan();
            }
            ensureGroupRows(activeGroups, spawnAmount);
            if(activeGroups.get(0).isEmpty()){
                activeGroups.get(0).add(currentPlan);
            }
            for(int i = 1; i < activeGroups.size; i++){
                if(activeGroups.get(i).isEmpty()){
                    activeGroups.get(i).add(activeGroups.get(0).get(0));
                }
            }
            copyGroups(activeGroups, pendingGroups);
            pendingSpawnAmount = spawnAmount;
            pendingBoostItemsPerUnit = boostItemsPerUnit;
            editingGroup = Mathf.clamp(editingGroup, 0, Math.max(0, pendingGroups.size - 1));
            if(spawnPos == null || spawnPos.isNaN()){
                spawnPos = new Vec2(x, y);
            }
            clampSpawnPos();
            if(spawnFlag == 0L){
                spawnFlag = composeSpawnFlag();
            }
        }

        public int defaultPlan(){
            int next = plans.indexOf(p -> p.unit.unlockedNow() && !p.unit.isBanned());
            if(next == -1) next = plans.indexOf(p -> !p.unit.isBanned());
            if(next == -1 && !plans.isEmpty()) next = 0;
            return next;
        }

        public UnitSpacePlan plan(){
            if(currentPlan < 0 || currentPlan >= plans.size) return null;
            return plans.get(currentPlan);
        }

        public UnitType unit(){
            UnitSpacePlan p = plan();
            return p == null ? null : p.unit;
        }

        public void setPlan(int next){
            if(isPlanLocked()) return;

            if(next < 0 || next >= plans.size){
                currentPlan = defaultPlan();
            }else{
                currentPlan = next;
            }
            ensureGroupRows(activeGroups, spawnAmount);
            for(int i = 0; i < activeGroups.size; i++){
                IntSeq group = activeGroups.get(i);
                group.clear();
                group.add(currentPlan);
            }
            copyGroups(activeGroups, pendingGroups);
            pendingSpawnAmount = spawnAmount;
            pendingBoostItemsPerUnit = boostItemsPerUnit;
            editingGroup = 0;
            buildProgress = 0f;
            needConfirmDeploy = false;
        }

        public void applyGroupConfig(String data){
            if(isPlanLocked()) return;
            int targetAmount = spawnAmount;
            int targetBoost = boostItemsPerUnit;
            String groupData = data;

            if(data != null){
                int split = data.indexOf('|');
                if(split >= 0){
                    String header = data.substring(0, split).trim();
                    groupData = data.substring(split + 1);
                    String[] values = header.split(",");
                    if(values.length > 0){
                        targetAmount = Mathf.clamp(Strings.parseInt(values[0], spawnAmount), 1, Math.max(1, maxSpawnCount));
                    }
                    if(values.length > 1){
                        targetBoost = Mathf.clamp(Strings.parseInt(values[1], boostItemsPerUnit), 0, Math.max(0, maxBoostItemsPerUnit));
                    }
                }
            }

            applyGroupConfig(targetAmount, targetBoost, parseGroups(groupData));
        }

        public void applyGroupConfig(int[] data) {
            if (isPlanLocked() || data.length < 2) return;
            int amount = data[0], boost = data[1];
            if (amount < 1 || amount > Math.max(1, maxSpawnCount) || boost < 0 || boost > Math.max(0, maxBoostItemsPerUnit) ||
                    data.length - 2 != (long) amount * GROUP_AMOUNT) return;

            SeqF<IntSeq> groups = new SeqF<>();
            int index = 2;
            for (int i = 0; i < amount; i++) {
                IntSeqF group = new IntSeqF();
                for (int j = 0; j < GROUP_AMOUNT; j++) {
                    int plan = data[index++];
                    if (plan == -1) continue;
                    if (plan < 0 || plan >= plans.size) return;
                    group.add(plan);
                }
                groups.add(group);
            }
            applyGroupConfig(amount, boost, groups);
        }

        private void applyGroupConfig(int amount, int boost, Seq<IntSeq> groups) {
            spawnAmount = amount;
            boostItemsPerUnit = boost;
            activeGroups.clear();
            activeGroups.addAll(groups);
            int parsedRows = activeGroups.size;
            ensureGroupRows(activeGroups, spawnAmount);
            if(spawnAmount > parsedRows){
                seedNewGroups(activeGroups, parsedRows, spawnAmount);
            }
            syncCurrentPlanFromActive();
            copyGroups(activeGroups, pendingGroups);
            pendingSpawnAmount = spawnAmount;
            pendingBoostItemsPerUnit = boostItemsPerUnit;
            editingGroup = Mathf.clamp(editingGroup, 0, Math.max(0, pendingGroups.size - 1));
            buildProgress = 0f;
            needConfirmDeploy = false;
        }

        public Seq<IntSeq> parseGroups(String data){
            return AirborneGroupCodec.parseGroups(data, plans.size, GROUP_AMOUNT);
        }

        public void ensureGroupRows(Seq<IntSeq> groups, int rows){
            AirborneGroupCodec.ensureRows(groups, rows, plans.size, GROUP_AMOUNT);
        }

        public void copyGroups(Seq<IntSeq> source, Seq<IntSeq> target){
            AirborneGroupCodec.copyGroups(source, target);
        }

        public void seedNewGroups(Seq<IntSeq> groups, int oldRows, int newRows){
            ensureGroupRows(groups, newRows);
            if(newRows <= oldRows) return;

            IntSeq template = null;
            for(int i = 0; i < Math.min(oldRows, groups.size); i++){
                IntSeq candidate = groups.get(i);
                if(candidate != null && !candidate.isEmpty()){
                    template = candidate;
                    break;
                }
            }

            int fallback = (currentPlan >= 0 && currentPlan < plans.size) ? currentPlan : defaultPlan();

            for(int g = oldRows; g < newRows && g < groups.size; g++){
                IntSeq target = groups.get(g);
                if(target == null || !target.isEmpty()) continue;

                if(template != null){
                    int used = 0;
                    for(int i = 0; i < template.size; i++){
                        int idx = template.get(i);
                        if(idx < 0 || idx >= plans.size) continue;
                        int span = Math.max(1, plans.get(idx).space);
                        if(used + span > GROUP_AMOUNT) break;
                        target.add(idx);
                        used += span;
                        if(used >= GROUP_AMOUNT) break;
                    }
                }

                if(target.isEmpty() && fallback >= 0){
                    target.add(fallback);
                }
            }
        }

        public void setAmountAndBoost(int amount, int boost){
            int oldAmount = spawnAmount;
            spawnAmount = Mathf.clamp(amount, 1, Math.max(1, maxSpawnCount));
            boostItemsPerUnit = Mathf.clamp(boost, 0, Math.max(0, maxBoostItemsPerUnit));
            seedNewGroups(activeGroups, oldAmount, spawnAmount);
            if(activeGroups.isEmpty()){
                activeGroups.add(new IntSeqF());
            }
            syncCurrentPlanFromActive();
            copyGroups(activeGroups, pendingGroups);
            pendingSpawnAmount = spawnAmount;
            pendingBoostItemsPerUnit = boostItemsPerUnit;
            ensureGroupRows(pendingGroups, pendingSpawnAmount);
            editingGroup = Mathf.clamp(editingGroup, 0, Math.max(0, pendingGroups.size - 1));
            buildProgress = 0f;
            needConfirmDeploy = false;
        }

        public int capacityLimit(){
            // 容量条用方块的总上限，不随所选舱数变化。
            return Math.max(1, maxCapacityLimit());
        }

        public int configuredCapacity(Seq<IntSeq> groups, int groupAmount){
            return AirborneGroupLogic.configuredCapacity(groups, groupAmount, plans, GROUP_AMOUNT, -1);
        }

        public void setSpawnPos(Vec2 pos){
            if(pos == null) return;
            spawnPos.set(pos);
            clampSpawnPos();
        }

        @Override
        public Vec2 getCommandPosition(){
            return commandPos;
        }

        @Override
        public void onCommand(Vec2 target){
            if(target == null){
                commandPos = null;
            }else{
                commandPos = target.cpy();
            }
        }

        public boolean hasCommandPos(){
            return commandPos != null && !commandPos.isNaN();
        }

        @Override
        public Object config(){
            return groupConfig(spawnAmount, boostItemsPerUnit, activeGroups);
        }

        @Override
        public Object senseObject(LAccess sensor){
            if(sensor == LAccess.config){
                return unit();
            }
            return super.senseObject(sensor);
        }

        @Override
        public int getMaximumAccepted(Item item){
            if(item.id < 0 || item.id >= capacities.length) return 0;
            return capacities[item.id];
        }

        @Override
        public boolean acceptItem(Building source, Item item){
            if(useCoreItems && team.data().hasCore()) return false;
            return itemNeeded(item) && items.get(item) < getMaximumAccepted(item);
        }

        public boolean itemNeeded(Item item){
            if(boostItem == item) return true;
            for(UnitSpacePlan p : plans){
                for(ItemStack stack : p.requirements){
                    if(stack.item == item) return true;
                }
            }
            return false;
        }

        public ItemModule realItems(){
            return useCoreItems && team.data().hasCore() ? team.core().items : items;
        }

        @Override
        public void updateTile(){
            super.updateTile();
            clampSpawnPos();
            normalizeCurrentPlan();
            validateGroups();
            updateDisplayedCapacity();
            updateBuildProgressState();
        }

        public void validateGroups(){
            pendingSpawnAmount = Mathf.clamp(pendingSpawnAmount, 1, Math.max(1, maxSpawnCount));
            pendingBoostItemsPerUnit = Mathf.clamp(pendingBoostItemsPerUnit, 0, Math.max(0, maxBoostItemsPerUnit));
            ensureGroupRows(activeGroups, spawnAmount);
            ensureGroupRows(pendingGroups, pendingSpawnAmount);

            if(activeGroups.isEmpty()){
                activeGroups.add(new IntSeqF());
            }
            syncCurrentPlanFromActive();

            ensurePendingDraft();
            editingGroup = Mathf.clamp(editingGroup, 0, Math.max(0, pendingSpawnAmount - 1));
        }

        private void normalizeCurrentPlan(){
            // -1 表示未选兵种。
            if(currentPlan < -1 || currentPlan >= plans.size){
                currentPlan = defaultPlan();
            }
        }

        private void ensurePendingDraft(){
            if(pendingGroups.isEmpty()){
                copyGroups(activeGroups, pendingGroups);
            }
        }

        private void syncCurrentPlanFromActive(){
            int next = -1;
            for(IntSeq group : activeGroups){
                if(group == null || group.isEmpty()) continue;
                int idx = group.get(0);
                if(idx >= 0 && idx < plans.size){
                    next = idx;
                    break;
                }
            }
            currentPlan = next;
        }

        private void updateDisplayedCapacity(){
            updatePendingCapacity();
            // 容量条只统计草稿里的编组。
            activeCapacity = 0;
            usedCapacity = configuredCapacity(pendingGroups, pendingSpawnAmount);
        }

        private void updateBuildProgressState(){
            float targetWarmup = efficiency > 0.001f && power.status > 0.5f ? 1f : 0f;
            warmup = Mathf.lerpDelta(warmup, targetWarmup, targetWarmup > 0f ? 0.02f : 0.08f);
            if(currentPlan == -1 || plan() == null){
                buildProgress = 0f;
                return;
            }
            if(needConfirmDeploy){
                buildProgress = 1f;
                return;
            }
            if(warmup > 0.999f){
                buildProgress += edelta() / Math.max(1f, reload);
            }
            if(buildProgress >= 1f){
                buildProgress = 1f;
                needConfirmDeploy = true;
            }
            buildProgress = Mathf.clamp(buildProgress, 0f, 1f);
        }

        public boolean isPlanLocked(){
            return buildProgress > 0.001f && buildProgress < 0.999f;
        }

        public int spawnWave(int request){
            if (Vars.net.client() || activeGroups.isEmpty()) return 0;
            IntSeq firstGroup = activeGroups.first();
            int fallback = fallbackPlan(firstGroup);
            int requestGroups = Math.max(1, request);
            int scheduledWaveCount = 0;
            int reservedUnitCap = 0;
            int spawned = 0;
            for(int groupIndex = 0; groupIndex < requestGroups; groupIndex++){
                IntSeq group = groupIndex < activeGroups.size ? activeGroups.get(groupIndex) : null;
                if(!hasConfiguredLead(group, firstGroup, fallback)){
                    continue;
                }
                PreparedGroupSpawn prepared = prepareGroupSpawn(group, firstGroup, fallback, reservedUnitCap, scheduledWaveCount);
                if(prepared == null) break;
                AirborneSpawner spawner = prepareDrop(prepared, randomDropPos());
                if (spawner == null) break;
                realItems().remove(prepared.cost);
                scheduleGroupSpawn(spawner, prepared, scheduledWaveCount);
                addPendingCapacity(spawner, prepared.space, spawnerInterval * scheduledWaveCount);
                spawned += prepared.units;
                scheduledWaveCount++;
                reservedUnitCap += prepared.capReserved;
            }
            return spawned;
        }

        private int fallbackPlan(@Nullable IntSeq firstGroup){
            return (firstGroup != null && !firstGroup.isEmpty()) ? firstGroup.get(0) : -1;
        }

        public IntIntMap collectRequests(Seq<IntSeq> groups, int requestGroups){
            return AirborneGroupLogic.collectRequests(groups, requestGroups, plans, GROUP_AMOUNT, -1);
        }

        private boolean hasConfiguredLead(@Nullable IntSeq group, @Nullable IntSeq firstGroup, int fallback){
            for(int slot = 0; slot < GROUP_AMOUNT; slot++){
                int idx = slotLeadPlan(group, slot, firstGroup, fallback);
                if(idx >= 0 && idx < plans.size){
                    return true;
                }
            }
            return false;
        }

        public int slotLeadPlan(@Nullable IntSeq group, int slot, @Nullable IntSeq firstGroup, int fallback){
            return AirborneGroupLogic.slotLeadPlan(group, slot, firstGroup, fallback, plans, GROUP_AMOUNT);
        }

        public float unitCostMultiplier(){
            return Vars.state == null || Vars.state.rules == null ? 1f : Vars.state.rules.unitCost(team);
        }

        private void addPlanCost(ItemSeq cost, UnitSpacePlan plan, int count, float unitCost) {
            // 强化材料按单个单位取整后再合计。
            for(ItemStack stack : plan.requirements){
                int amount = Mathf.ceil(stack.amount * unitCost);
                if (amount > 0) cost.add(stack.item, amount * count);
            }
        }

        public @Nullable PreparedGroupSpawn prepareGroupSpawn(@Nullable IntSeq group, @Nullable IntSeq firstGroup, int fallback, int reservedUnitCap, int scheduledWaveCount){
            if(scheduledWaveCount >= maxSpawnersPerWave) return null;

            SeqF<UnitType> loadout = new SeqF<>();
            ItemSeq cost = new ItemSeq();
            float unitCost = unitCostMultiplier();
            int space = 0;
            int capReserved = 0;
            int pendingUsed = pendingCapacity();

            for(int slot = 0; slot < GROUP_AMOUNT; slot++){
                int idx = slotLeadPlan(group, slot, firstGroup, fallback);
                if(idx < 0 || idx >= plans.size) continue;

                UnitSpacePlan plan = plans.get(idx);
                if (plan.unit == null || plan.unit.isBanned() || !plan.unit.supportsEnv(Vars.state.rules.env))
                    return null;
                if(!Units.canCreate(team, plan.unit)) return null;

                loadout.add(plan.unit);
                addPlanCost(cost, plan, 1, unitCost);
                space += Math.max(1, plan.space);
                if(plan.unit.useUnitCap){
                    capReserved++;
                }
            }

            if(loadout.isEmpty()) return null;
            if(space > Math.max(0, capacityLimit() - pendingUsed)) return null;
            if(capReserved > 0 && remainingUnitCap() - reservedUnitCap < capReserved) return null;

            // 主机扣料以已确认的编组为准，本地草稿不参与。
            if (boostItem != null && boostItemsPerUnit > 0) {
                cost.add(boostItem, boostItemsPerUnit * loadout.size);
            }
            if (!realItems().has(cost)) return null;

            return new PreparedGroupSpawn(loadout.toArray(UnitType.class), cost, space, loadout.size, capReserved);
        }

        private @Nullable AirborneSpawner prepareDrop(PreparedGroupSpawn prepared, Vec2 preferred) {
            Vec2 center = spawnPos == null ? new Vec2(x, y) : spawnPos;
            Vec2 target = hasCommandPos() ? commandPos : null;
            float rotation = target == null ? angleTo(preferred) : preferred.angleTo(target);
            AirborneSpawner spawner = new AirborneSpawner().init(team, preferred, rotation, dropLifetime, prepared.loadout);
            if (!spawner.findBeaconLanding(center.x, center.y, Math.max(tilesize, spawnRadius), preferred.x, preferred.y))
                return null;
            if (target != null) spawner.commandPos.set(target);
            return spawner;
        }

        private void scheduleGroupSpawn(AirborneSpawner spawner, PreparedGroupSpawn prepared, int waveIndex) {
            float extraShieldPerUnit = extraShieldPerUnit();
            boolean applyBuff = shouldApplyBuff(prepared.units);
            Team spawnTeam = team;
            Runnable spawnTask = () -> {
                if (Vars.net.client() || !isValid() || team != spawnTeam) return;
                spawner.setFlagToApply(spawnFlag);
                if(extraShieldPerUnit > 0f){
                    spawner.setShieldToApply(extraShieldPerUnit);
                }
                if(applyBuff && boostStatus != null && boostStatus != StatusEffects.none){
                    spawner.setStatus(boostStatus, boostStatusDuration);
                }
                spawner.add();
            };

            if(spawnerInterval > 0.001f){
                Time.run(spawnerInterval * waveIndex, spawnTask);
            }else{
                spawnTask.run();
            }
        }

        public float extraShieldPerUnit(){
            return extraShieldPerUnit(boostItemsPerUnit);
        }

        public float extraShieldPerUnit(int boostPerUnit){
            if(boostItem == null || boostPerUnit <= 0 || shieldPerBoostItem <= 0f) return 0f;
            return boostPerUnit * shieldPerBoostItem;
        }

        public boolean shouldApplyBuff(int spawnedUnits){
            return shouldApplyBuff(spawnedUnits, boostItemsPerUnit);
        }

        public boolean shouldApplyBuff(int spawnedUnits, int boostPerUnit){
            if(boostItem == null || boostPerUnit <= 0) return false;
            return boostPerUnit * spawnedUnits >= buffThresholdItems;
        }

        public Vec2 randomDropPos(){
            Vec2 center = spawnPos == null ? new Vec2(x, y) : spawnPos;
            Tmp.v1.trns(Mathf.random(360f), Mathf.random(Math.max(0f, spawnRadius)));
            float wx = Mathf.clamp(center.x + Tmp.v1.x, 0f, Vars.world.unitWidth());
            float wy = Mathf.clamp(center.y + Tmp.v1.y, 0f, Vars.world.unitHeight());
            return new Vec2(wx, wy);
        }

        public void clampSpawnPos(){
            if(spawnPos == null){
                spawnPos = new Vec2(x, y);
                return;
            }
            if(spawnPos.isNaN()){
                spawnPos.set(x, y);
            }
            if(spawnPos.dst(this) > range){
                spawnPos.sub(this).setLength(range).add(this);
            }
        }

        private void addPendingCapacity(AirborneSpawner pod, int amount, float delay) {
            PendingCapacity p = new PendingCapacity();
            p.pod = pod;
            p.amount = Math.max(0, amount);
            p.expire = Time.time + Math.max(0f, delay) + dropLifetime + 40f;
            pendingCaps.add(p);
        }

        public void updatePendingCapacity(){
            for(int i = pendingCaps.size - 1; i >= 0; i--){
                PendingCapacity p = pendingCaps.get(i);
                if (p.pod.isAdded() && p.pod.pendingUnits() > 0) continue;
                if(p.amount <= 0 || Time.time >= p.expire){
                    pendingCaps.remove(i);
                }
            }
        }

        public int pendingCapacity(){
            int sum = 0;
            for(PendingCapacity p : pendingCaps){
                sum += p.amount;
            }
            return sum;
        }

        public long composeSpawnFlag(){
            long base = 0x4152424fL;
            long xPart = ((long)tileX() & 0xffffL) << 32;
            long yPart = ((long)tileY() & 0xffffL) << 16;
            long idPart = id & 0xffffL;
            return base ^ xPart ^ yPart ^ idPart;
        }

        @Override
        public void drawConfigure(){
            super.drawConfigure();

            Drawf.dashCircle(x, y, range, team.color);

            Vec2 target = spawnPos == null ? new Vec2(x, y) : spawnPos;
            Drawf.dashCircle(target.x, target.y, spawnRadius, team.color);

            Draw.color(Pal.gray);
            Lines.stroke(3f);
            Lines.line(x, y, target.x, target.y);
            Draw.color(team.color);
            Lines.stroke(1f);
            Lines.line(x, y, target.x, target.y);
            Drawf.square(target.x, target.y, 8f, 45f);

            if(hasCommandPos()){
                Drawf.square(commandPos.x, commandPos.y, 8f, 45f);
            }
            Draw.reset();
        }

        @Override
        public void drawSelect(){
            super.drawSelect();
            Drawf.dashCircle(x, y, range, team.color);
        }

        @Override
        public void draw(){
            super.draw();

            if(warmup > 0.01f){
                Draw.z(Layer.effect);
                Draw.color(team.color, Color.white, Mathf.absin(Time.time, 10f, 0.3f));
                Lines.stroke(1.5f * warmup);
                Lines.square(x, y, block.size * tilesize * 0.5f + 4f, Time.time);
                Draw.reset();
            }
        }

        public IntSeq pendingGroup(int groupIndex){
            ensureGroupRows(pendingGroups, pendingSpawnAmount);
            int idx = Mathf.clamp(groupIndex, 0, Math.max(0, pendingGroups.size - 1));
            return pendingGroups.get(idx);
        }

        public int groupUsedSlots(IntSeq group){
            return AirborneGroupLogic.groupUsedSlots(group, plans, GROUP_AMOUNT);
        }

        public int entryAtVisualSlot(IntSeq group, int slot){
            return AirborneGroupLogic.entryAtVisualSlot(group, slot, plans, GROUP_AMOUNT);
        }

        public void appendPendingUnit(int groupIndex, int planIndex){
            if(isPlanLocked()) return;
            if(planIndex < 0 || planIndex >= plans.size) return;
            IntSeq group = pendingGroup(groupIndex);
            UnitSpacePlan targetPlan = plans.get(planIndex);
            int space = Math.max(1, targetPlan.space);
            if(groupUsedSlots(group) + space > GROUP_AMOUNT) return;
            if (targetPlan.unit == null || targetPlan.unit.isBanned() || !targetPlan.unit.supportsEnv(Vars.state.rules.env))
                return;
            group.add(planIndex);
        }

        public void removePendingAt(int groupIndex, int visualSlot){
            if(isPlanLocked()) return;
            IntSeq group = pendingGroup(groupIndex);
            int entry = entryAtVisualSlot(group, visualSlot);
            if(entry < 0 || entry >= group.size) return;
            group.removeIndex(entry);
        }

        // 配置格式：舱数、强化量、每舱的兵种编号；-1 表示未手动编入单位。
        private int[] groupConfig(int amount, int boost, Seq<IntSeq> groups) {
            int[] data = new int[2 + amount * GROUP_AMOUNT];
            data[0] = amount;
            data[1] = boost;
            int index = 2;
            for (int i = 0; i < amount; i++) {
                IntSeq group = i < groups.size ? groups.get(i) : null;
                for (int j = 0; j < GROUP_AMOUNT; j++) {
                    data[index++] = group != null && j < group.size ? group.get(j) : -1;
                }
            }
            return data;
        }

        // 有未应用的改动时先提交编组；编组一致时才确认投放。
        public void onConfirmPressed(){
            if(isPlanLocked()) return;
            if(!pendingEqualsActive()){
                if (pendingGroup(0).isEmpty()) {
                    showConfirmBlocked(Core.bundle.get("wh-airborne-first-pod"));
                    return;
                }
                configure(groupConfig(pendingSpawnAmount, pendingBoostItemsPerUnit, pendingGroups));
            } else if (needConfirmDeploy) {
                String reason = spawnBlockedReason();
                if (reason == null) configure(Boolean.TRUE);
                else showConfirmBlocked(reason);
            }
        }

        // 主机逐舱校验和扣料。
        public void executeConfirmDeploy(){
            if (Vars.net.client() || isPlanLocked() || !needConfirmDeploy) return;
            if (spawnWave(spawnAmount) > 0) {
                resetSpawnAmountAfterDeploy();
                buildProgress = 0f;
                needConfirmDeploy = false;
                if (Vars.net.server()) NetServer.syncBuilding(this);
            }else{
                showConfirmBlocked(spawnBlockedReason());
            }
        }

        public void resetSpawnAmountAfterDeploy(){
            ensureGroupRows(activeGroups, Math.max(1, spawnAmount));
            if(activeGroups.isEmpty()){
                activeGroups.add(new IntSeqF());
            }
            syncCurrentPlanFromActive();

            copyGroups(activeGroups, pendingGroups);
            pendingSpawnAmount = spawnAmount;
            pendingBoostItemsPerUnit = boostItemsPerUnit;
            ensureGroupRows(pendingGroups, pendingSpawnAmount);
            editingGroup = Mathf.clamp(editingGroup, 0, Math.max(0, pendingGroups.size - 1));
        }

        public @Nullable String spawnBlockedReason(){
            IntSeq firstGroup = activeGroups.isEmpty() ? null : activeGroups.first();
            int fallback = fallbackPlan(firstGroup);
            for (int i = 0; i < spawnAmount; i++) {
                IntSeq group = i < activeGroups.size ? activeGroups.get(i) : null;
                if (!hasConfiguredLead(group, firstGroup, fallback)) continue;
                // 只预检第一舱，后续舱缺料不影响前面投放。
                PreparedGroupSpawn prepared = prepareGroupSpawn(group, firstGroup, fallback, 0, 0);
                if (prepared == null) return Core.bundle.get("wh-airborne-fail-generic");
                // 选点的显示只做提示，主机扣料前仍会独立检查。
                if (!Vars.net.client() && prepareDrop(prepared, spawnPos == null ? new Vec2(x, y) : spawnPos) == null) {
                    return Core.bundle.get("wh-airborne-fail-terrain");
                }
                return null;
            }
            return Core.bundle.get("wh-airborne-fail-no-unit");
        }

        public void showConfirmBlocked(String message){
            if(message == null || message.isEmpty()) return;
            if(Vars.headless || Vars.ui == null) return;
            Vars.ui.showInfoToast(message, 2.8f);
        }

        public int remainingUnitCap(){
            if(Vars.state == null || Vars.state.rules == null) return 0;
            int cap = Units.getCap(team);
            return cap == Integer.MAX_VALUE ? cap : Math.max(0, cap - team.data().unitCount);
        }

        @Override
        public void buildConfiguration(Table table){
            if (Vars.mobile || Core.scene.getWidth() / Scl.scl(1f) < 560f) {
                table.button("@wh-airborne-configure", Icon.list, () -> {
                    BaseDialog dialog = new BaseDialog(Core.bundle.get("wh-airborne-configure"));
                    dialog.cont.add(configurationPanel(table, dialog)).width(panelWidth());
                    dialog.addCloseButton();
                    dialog.show();
                }).height(44f);
            } else {
                table.add(configurationPanel(table, null)).width(panelWidth());
            }
        }

        @Override
        public void updateTableAlign(Table table) {
            super.updateTableAlign(table);
            table.keepInStage();
        }

        private float panelWidth() {
            return Math.min(420f, Core.scene.getWidth() / Scl.scl(1f) - 24f);
        }

        private Table configurationPanel(Table table, @Nullable BaseDialog dialog) {
            validateGroups();
            Table root = new Table(Tex.paneSolid);
            root.margin(8f).defaults().growX().padBottom(4f);
            root.table(head -> {
                head.label(() -> Core.bundle.format("wh-airborne-edit-pod", editingGroup + 1, pendingSpawnAmount))
                        .color(Pal.accent).growX().left();
                head.button(Icon.left, Styles.flati, () -> editingGroup--).size(38f)
                        .disabled(b -> editingGroup <= 0);
                head.button(Icon.right, Styles.flati, () -> editingGroup++).size(38f)
                        .disabled(b -> editingGroup >= pendingSpawnAmount - 1);
            }).row();

            // 暗色兵种从第一舱继承。
            root.table(slots -> {
                slots.defaults().size(46f).pad(2f);
                for (int i = 0; i < GROUP_AMOUNT; i++) {
                    int slot = i;
                    Button button = new Button(Styles.black3);
                    Image icon = button.image(Icon.cancel).size(32f).scaling(Scaling.fit).get();
                    button.update(() -> {
                        IntSeq group = pendingGroups.get(editingGroup);
                        int entry = entryAtVisualSlot(group, slot);
                        IntSeq first = pendingGroups.first();
                        int index = slotLeadPlan(group, slot, first, fallbackPlan(first));
                        var region = index >= 0 ? plans.get(index).unit.uiIcon : (entry >= 0 ? Icon.lock : Icon.cancel).getRegion();
                        if (((TextureRegionDrawable) icon.getDrawable()).getRegion() != region)
                            icon.setDrawable(region);
                        icon.setColor(entry < 0 || index < 0 ? Color.gray : Color.white);
                        button.setDisabled(isPlanLocked() || entry < 0);
                    });
                    button.clicked(() -> removePendingAt(editingGroup, slot));
                    slots.add(button);
                }
            }).row();
            root.add("@wh-airborne-slot-hint").color(Color.lightGray).left().row();

            root.label(() -> Core.bundle.format("wh-airborne-pods", pendingSpawnAmount)).left().row();
            if (maxSpawnCount > 1) {
                var slider = root.slider(1f, maxSpawnCount, 1f, pendingSpawnAmount, value -> {
                    int oldAmount = pendingSpawnAmount;
                    pendingSpawnAmount = Mathf.round(value);
                    seedNewGroups(pendingGroups, oldAmount, pendingSpawnAmount);
                    editingGroup = Math.min(editingGroup, pendingSpawnAmount - 1);
                }).growX().get();
                slider.update(() -> {
                    slider.setDisabled(isPlanLocked());
                    if (!slider.isDragging()) slider.setValue(pendingSpawnAmount, false);
                });
                root.row();
            }
            if (boostItem != null && maxBoostItemsPerUnit > 0) {
                root.table(boost -> {
                    boost.image(boostItem.uiIcon).size(20f).padRight(6f);
                    boost.label(() -> Core.bundle.format("wh-airborne-boost-per-unit", pendingBoostItemsPerUnit,
                            Strings.autoFixed(extraShieldPerUnit(pendingBoostItemsPerUnit), 0))).left().growX();
                }).row();
                var slider = root.slider(0f, maxBoostItemsPerUnit, 1f, pendingBoostItemsPerUnit,
                        value -> pendingBoostItemsPerUnit = Mathf.round(value)).growX().get();
                slider.update(() -> {
                    slider.setDisabled(isPlanLocked());
                    if (!slider.isDragging()) slider.setValue(pendingBoostItemsPerUnit, false);
                });
                root.row();
            }

            Table list = new Table();
            int[] counts = new int[plans.size];
            // 这里只统计本舱手动编入的单位。
            list.update(() -> {
                Arrays.fill(counts, 0);
                IntSeq group = pendingGroups.get(editingGroup);
                for (int i = 0; i < group.size; i++) counts[group.get(i)]++;
            });
            for(int i = 0; i < plans.size; i++){
                int index = i;
                UnitSpacePlan plan = plans.get(i);
                if (plan.unit == null) continue;
                int space = Math.max(1, plan.space);
                list.button(row -> row.stack(
                                new UIUtils.PlanBackBar(
                                        () -> Pal.techBlue,
                                        () -> plan.unit.localizedName + " [lightgray]×" + counts[index],
                                        () -> counts[index] * space / (float) GROUP_AMOUNT
                                ),
                                new Table(icon -> icon.left().image(plan.unit.uiIcon).size(32f).scaling(Scaling.fit).padLeft(8f)),
                                new Table(info -> {
                                    info.right();
                                    info.add(Core.bundle.format("wh-airborne-plan-space", space)).color(Color.lightGray);
                                    info.image(Icon.add).size(18f).padLeft(6f).padRight(6f);
                                })
                        ).grow(), Styles.cleart, () -> appendPendingUnit(editingGroup, index))
                        .height(38f).growX().padBottom(2f).disabled(b -> isPlanLocked() || plan.unit.isBanned() ||
                                !plan.unit.supportsEnv(Vars.state.rules.env) ||
                                groupUsedSlots(pendingGroups.get(editingGroup)) + space > GROUP_AMOUNT).row();
            }
            float maxHeight = Mathf.clamp(Core.scene.getHeight() / Scl.scl(1f) - (dialog == null ? 480f : 380f), 80f, 232f);
            ScrollPane pane = root.pane(list).maxHeight(maxHeight).get();
            pane.setScrollingDisabled(true, false);
            pane.setOverscroll(false, false);
            root.row();
            root.label(() -> {
                if (isPlanLocked()) return Core.bundle.format("wh-airborne-loading", Mathf.round(buildProgress * 100f));
                if (!pendingEqualsActive()) return Core.bundle.get("wh-airborne-plan-ready");
                return Core.bundle.get(needConfirmDeploy ? "wh-airborne-ready" : "wh-airborne-await-load");
            }).color(Color.lightGray).left().row();
            root.table(actions -> {
                actions.button(Icon.info, Styles.flati, this::openDetailDialog).size(44f);
                actions.button("@wh-airborne-select-pos", Icon.move, () -> {
                    if (dialog != null) dialog.hide();
                    UIUtils.selectPos(table, pos -> {
                        Vec2 worldPos = new Vec2(pos.x * tilesize + tilesize / 2f, pos.y * tilesize + tilesize / 2f);
                        if (worldPos.dst(this) > range) worldPos.sub(this).setLength(range).add(this);
                        if (isValid()) configure(worldPos);
                    });
                }).height(42f).growX().disabled(b -> isPlanLocked());
                actions.button("@wh-airborne-apply", Icon.ok, this::onConfirmPressed).height(42f).growX()
                        .update(b -> b.setText(Core.bundle.get(pendingEqualsActive() ? "wh-airborne-deploy" : "wh-airborne-apply")))
                        .disabled(b -> isPlanLocked() || (pendingEqualsActive() ? !needConfirmDeploy : pendingGroups.first().isEmpty()));
            }).row();
            return root;
        }

        public void openDetailDialog(){
            BaseDialog dialog = new BaseDialog(Core.bundle.get("wh-airborne-detail"));
            float width = panelWidth();
            float height = Core.scene.getHeight() / Scl.scl(1f) - 160f;
            ScrollPane pane = dialog.cont.pane(createDetailContent(width)).width(width).maxHeight(height).get();
            pane.setScrollingDisabled(true, false);
            pane.setOverscroll(false, false);
            dialog.addCloseButton();
            dialog.show();
        }

        public Table createDetailContent(float contentWidth){
            Table detailContent = new Table();
            detailContent.left().top().margin(8f).defaults().growX().left().padBottom(5f);
            IntIntMap requests = collectRequests(pendingGroups, pendingSpawnAmount);
            ItemSeq cost = new ItemSeq();
            int total = 0;
            float unitCost = unitCostMultiplier();
            for (int i = 0; i < plans.size; i++) {
                int count = requests.get(i, 0);
                if (count <= 0) continue;
                UnitSpacePlan plan = plans.get(i);
                total += count;
                addPlanCost(cost, plan, count, unitCost);
                detailContent.table(row -> {
                    row.image(plan.unit.uiIcon).size(26f).scaling(Scaling.fit).padRight(6f);
                    row.add(plan.unit.localizedName).growX().left();
                    row.add("×" + count).color(Pal.accent);
                }).row();
            }

            if (boostItem != null && pendingBoostItemsPerUnit > 0) {
                cost.add(boostItem, total * pendingBoostItemsPerUnit);
            }
            detailContent.add("@wh-airborne-cost").color(Pal.accent).row();
            detailContent.add("@wh-airborne-cost-hint").color(Color.lightGray).row();
            for (ItemStack stack : cost) {
                detailContent.table(row -> {
                    row.image(stack.item.uiIcon).size(22f).padRight(6f);
                    row.add(stack.item.localizedName).growX().left();
                    row.label(() -> (realItems().has(stack.item, stack.amount) ? "[white]" : "[scarlet]") +
                            UI.formatAmount(realItems().get(stack.item)) + " / " + UI.formatAmount(stack.amount));
                }).row();
            }
            if (cost.total == 0) detailContent.add("—").row();

            if (boostItem != null && boostStatus != null && boostStatus != StatusEffects.none && pendingBoostItemsPerUnit > 0) {
                detailContent.labelWrap(Core.bundle.format("wh-airborne-status-rule", boostStatus.localizedName,
                        Strings.autoFixed(boostStatusDuration / 60f, 1), buffThresholdItems)).width(contentWidth - 28f).row();
            }
            return detailContent;
        }

        public boolean pendingEqualsActive(){
            if(pendingSpawnAmount != spawnAmount) return false;
            if(pendingBoostItemsPerUnit != boostItemsPerUnit) return false;
            return pendingGroupsEqualActive();
        }

        public boolean pendingGroupsEqualActive(){
            ensureGroupRows(activeGroups, spawnAmount);
            ensureGroupRows(pendingGroups, pendingSpawnAmount);
            if(pendingSpawnAmount != spawnAmount) return false;
            if(pendingGroups.size != activeGroups.size) return false;
            for(int g = 0; g < pendingGroups.size; g++){
                IntSeq p = pendingGroups.get(g), a = activeGroups.get(g);
                if(p.size != a.size) return false;
                for(int i = 0; i < p.size; i++){
                    if(p.get(i) != a.get(i)) return false;
                }
            }
            return true;
        }

        @Override
        public float warmup(){
            return warmup;
        }

        @Override
        public float progress(){
            return buildProgress;
        }

        @Override
        public byte version(){
            return 4;
        }

        @Override
        public void write(Writes write){
            super.write(write);
            write.f(warmup);
            write.f(buildProgress);
            write.bool(needConfirmDeploy);
            write.s(currentPlan);
            write.s(spawnAmount);
            write.s(boostItemsPerUnit);
            TypeIO.writeVec2(write, spawnPos);
            TypeIO.writeVecNullable(write, commandPos);
            write.i(activeCapacity);
            write.i(usedCapacity);
            write.l(spawnFlag);
            write.s(pendingCaps.size);
            for(PendingCapacity p : pendingCaps){
                write.f(Math.max(0f, p.expire - Time.time));
                write.i(p.amount);
            }
            ensureGroupRows(activeGroups, spawnAmount);
            write.b(activeGroups.size);
            for(IntSeq group : activeGroups){
                write.b(group.size);
                for(int i = 0; i < group.size; i++){
                    write.s(group.get(i));
                }
            }
        }

        @Override
        public void read(Reads read, byte revision){
            boolean preservePendingDraft = !pendingEqualsActive();
            int pendingAmountSnapshot = pendingSpawnAmount;
            int pendingBoostSnapshot = pendingBoostItemsPerUnit;
            int pendingEditGroupSnapshot = editingGroup;
            SeqF<IntSeq> pendingSnapshot = new SeqF<>();
            copyGroups(pendingGroups, pendingSnapshot);

            super.read(read, revision);
            warmup = read.f();
            buildProgress = read.f();
            needConfirmDeploy = revision >= 4 ? read.bool() : buildProgress >= 0.999f;
            currentPlan = read.s();
            spawnAmount = read.s();
            boostItemsPerUnit = read.s();
            spawnPos = TypeIO.readVec2(read);
            commandPos = TypeIO.readVecNullable(read);
            activeCapacity = read.i();
            usedCapacity = read.i();
            spawnFlag = read.l();
            readPendingCapacities(read);
            readActiveGroups(read, revision);
            restoreLoadedState();
            restorePendingDraftAfterRead(
                    preservePendingDraft,
                    pendingAmountSnapshot,
                    pendingBoostSnapshot,
                    pendingEditGroupSnapshot,
                    pendingSnapshot
            );
        }

        private void readPendingCapacities(Reads read){
            pendingCaps.clear();
            int pending = read.s();
            for(int i = 0; i < pending; i++){
                PendingCapacity p = new PendingCapacity();
                p.expire = Time.time + read.f();
                p.amount = read.i();
                pendingCaps.add(p);
            }
        }

        private void readActiveGroups(Reads read, byte revision){
            activeGroups.clear();
            pendingGroups.clear();
            if(revision >= 3){
                int rows = read.b();
                for(int r = 0; r < rows; r++){
                    activeGroups.add(readGroup(read));
                }
                return;
            }
            if(revision >= 2){
                activeGroups.add(readGroup(read));
            }
        }

        private IntSeq readGroup(Reads read){
            IntSeqF group = new IntSeqF();
            int size = read.b();
            for(int i = 0; i < size; i++){
                int idx = read.s();
                if(idx >= 0 && idx < plans.size && group.size < GROUP_AMOUNT){
                    group.add(idx);
                }
            }
            return group;
        }

        private void restoreLoadedState(){
            if(spawnPos == null) spawnPos = new Vec2(x, y);
            if(spawnFlag == 0L) spawnFlag = composeSpawnFlag();
            spawnAmount = Mathf.clamp(spawnAmount, 1, Math.max(1, maxSpawnCount));
            boostItemsPerUnit = Mathf.clamp(boostItemsPerUnit, 0, Math.max(0, maxBoostItemsPerUnit));
            normalizeCurrentPlan();
            ensureGroupRows(activeGroups, spawnAmount);
            if(activeGroups.isEmpty()){
                activeGroups.add(new IntSeqF());
            }
            syncCurrentPlanFromActive();
            clampSpawnPos();
            // 如果读档时还在等确认，投放准备进度从零开始。
            if (needConfirmDeploy) {
                buildProgress = 0f;
            }
        }

        private void syncPendingFromActive() {
            copyGroups(activeGroups, pendingGroups);
            pendingSpawnAmount = spawnAmount;
            pendingBoostItemsPerUnit = boostItemsPerUnit;
            editingGroup = Mathf.clamp(editingGroup, 0, Math.max(0, pendingSpawnAmount - 1));
        }

        private void restorePendingDraftAfterRead(boolean preservePendingDraft, int pendingAmountSnapshot, int pendingBoostSnapshot, int pendingEditGroupSnapshot, Seq<IntSeq> pendingSnapshot) {
            if (!preservePendingDraft) {
                syncPendingFromActive();
                return;
            }

            pendingSpawnAmount = Mathf.clamp(pendingAmountSnapshot, 1, Math.max(1, maxSpawnCount));
            pendingBoostItemsPerUnit = Mathf.clamp(pendingBoostSnapshot, 0, Math.max(0, maxBoostItemsPerUnit));
            copyGroups(pendingSnapshot, pendingGroups);
            ensureGroupRows(pendingGroups, pendingSpawnAmount);
            ensurePendingDraft();
            editingGroup = Mathf.clamp(pendingEditGroupSnapshot, 0, Math.max(0, pendingSpawnAmount - 1));

            if (pendingEqualsActive()) {
                syncPendingFromActive();
            }
        }
    }

    public static class PendingCapacity{
        public AirborneSpawner pod;
        public float expire;
        public int amount;
    }

    public static class PreparedGroupSpawn{
        public final UnitType[] loadout;
        public final ItemSeq cost;
        public final int space;
        public final int units;
        public final int capReserved;

        public PreparedGroupSpawn(UnitType[] loadout, ItemSeq cost, int space, int units, int capReserved) {
            this.loadout = loadout;
            this.cost = cost;
            this.space = space;
            this.units = units;
            this.capReserved = capReserved;
        }
    }
}


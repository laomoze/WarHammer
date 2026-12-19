package wh.pipelinePlanet.core;

import arc.func.Boolf;
import arc.math.Mathf;
import arc.struct.ObjectFloatMap;
import arc.struct.ObjectMap;
import arc.struct.ObjectSet;
import arc.struct.Seq;
import mindustry.ctype.UnlockableContent;
import mindustry.type.ItemStack;
import mindustry.type.LiquidStack;
import mindustry.world.Block;
import mindustry.world.blocks.heat.HeatProducer;
import mindustry.world.blocks.production.GenericCrafter;
import mindustry.world.blocks.production.HeatCrafter;
import mindustry.world.blocks.units.UnitFactory;
import mindustry.world.consumers.*;

public class RecipeBook {
    public static class Recipe {
        public final Block block;
        public final int index;
        public final ObjectFloatMap<UnlockableContent> inputs = new ObjectFloatMap<>(), outputs = new ObjectFloatMap<>();
        public float power, heat, heatOutput, psychic;
        public boolean supported = true;

        public Recipe(Block block, int index, float time, Consume[] consumes, ItemStack[] items, LiquidStack[] liquids) {
            this.block = block;
            this.index = index;
            // 物品按批次，液体和电按帧，统一换算成每秒。
            float cycles = time > 0f ? 60f / time : 0f;
            for (Consume consume : consumes) {
                if (consume.optional || consume.booster) continue;
                if (consume instanceof ConsumeItems input) {
                    for (ItemStack stack : input.items) inputs.increment(stack.item, 0f, stack.amount * cycles);
                } else if (consume instanceof ConsumeLiquid input) {
                    inputs.increment(input.liquid, 0f, input.amount * 60f);
                } else if (consume instanceof ConsumeLiquids input) {
                    for (LiquidStack stack : input.liquids) inputs.increment(stack.liquid, 0f, stack.amount * 60f);
                } else if (consume instanceof ConsumePower input) {
                    if (!input.buffered) power += input.usage * 60f;
                } else if (!(block instanceof UnitFactory && consume instanceof ConsumeItemDynamic)) {
                    supported = false;
                }
            }
            if (items != null) for (ItemStack stack : items) outputs.increment(stack.item, 0f, stack.amount * cycles);
            if (liquids != null)
                for (LiquidStack stack : liquids) outputs.increment(stack.liquid, 0f, stack.amount * 60f);
        }

        public int count(UnlockableContent product, float demand) {
            float rate = outputs.get(product, 0f);
            return rate <= 0f || demand <= 0f ? 0 : Math.max(2, Mathf.ceil(demand / rate - 0.0001f));
        }
    }

    public static class Plan {
        public final ObjectFloatMap<UnlockableContent> raw = new ObjectFloatMap<>();
        public final ObjectFloatMap<Recipe> loads = new ObjectFloatMap<>();
        public final ObjectMap<UnlockableContent, Recipe> choices = new ObjectMap<>();
        public float power, psychic;

        public int count(Recipe recipe) {
            float load = loads.get(recipe, 0f);
            return load <= 0f ? 0 : Math.max(2, Mathf.ceil(load - 0.0001f));
        }
    }

    public final ObjectMap<UnlockableContent, Seq<Recipe>> products = new ObjectMap<>();
    public final ObjectMap<Block, Seq<Recipe>> factories = new ObjectMap<>();
    public final Seq<Recipe> heaters = new Seq<>();

    public void scan(Iterable<Block> blocks, Boolf<Block> allowed) {
        products.clear();
        factories.clear();
        heaters.clear();
        for (Block block : blocks) if (allowed.get(block)) read(block);
    }

    protected void read(Block block) {
        if (block instanceof GenericCrafter factory) {
            Recipe recipe = new Recipe(block, -1, factory.craftTime, block.consumers, factory.outputItems, factory.outputLiquids);
            if (block instanceof HeatCrafter hot) recipe.heat = hot.heatRequirement;
            if (block instanceof HeatProducer heater) recipe.heatOutput = heater.heatOutput;
            add(recipe);
        } else if (block instanceof UnitFactory factory) {
            for (int index = 0; index < factory.plans.size; index++) {
                var plan = factory.plans.get(index);
                Recipe recipe = new Recipe(block, index, plan.time, block.consumers, null, null);
                for (ItemStack stack : plan.requirements)
                    recipe.inputs.increment(stack.item, 0f, stack.amount * 60f / plan.time);
                recipe.outputs.put(plan.unit, 60f / plan.time);
                add(recipe);
            }
        }
    }

    protected void add(Recipe recipe) {
        factories.get(recipe.block, Seq::new).add(recipe);
        if (recipe.heatOutput > 0f) heaters.add(recipe);
        for (var output : recipe.outputs) products.get(output.key, Seq::new).add(recipe);
    }

    public Plan plan(UnlockableContent product, float demand, Boolf<UnlockableContent> raw, Boolf<Recipe> allowed) {
        Plan plan = new Plan();
        if (!(demand > 0f) || !Float.isFinite(demand) || !expand(plan, product, demand, raw, allowed, new ObjectSet<>()))
            return null;
        for (var entry : plan.loads) {
            plan.power += entry.key.power * plan.count(entry.key);
            plan.psychic += entry.key.psychic * entry.value;
        }
        return plan;
    }

    private boolean expand(Plan plan, UnlockableContent product, float demand, Boolf<UnlockableContent> raw,
                           Boolf<Recipe> allowed, ObjectSet<UnlockableContent> path) {
        if (raw.get(product)) {
            plan.raw.increment(product, 0f, demand);
            return true;
        }
        if (!path.add(product)) return false;
        Recipe recipe = plan.choices.get(product);
        if (recipe == null) recipe = select(product, demand, allowed);
        if (recipe == null) return false;
        plan.choices.put(product, recipe);
        float load = demand / recipe.outputs.get(product, 0f);
        int before = plan.count(recipe);
        plan.loads.increment(recipe, 0f, load);
        for (var input : recipe.inputs) {
            if (!expand(plan, input.key, input.value * load, raw, allowed, path)) return false;
        }
        // 热源要贴着炉子，不能像物品那样跨区合并。
        int extra = plan.count(recipe) - before;
        float heat = recipe.heat;
        if (heat > 0f && extra > 0) {
            Recipe heater = heaters.min(choice -> choice.supported && allowed.get(choice) && choice.heatOutput >= heat,
                    choice -> choice.block.size * choice.block.size + choice.power * 0.0001f);
            if (heater == null) return false;
            plan.loads.increment(heater, 0f, extra);
            for (var input : heater.inputs) {
                if (!expand(plan, input.key, input.value * extra, raw, allowed, path)) return false;
            }
        }
        path.remove(product);
        return true;
    }

    public Recipe select(UnlockableContent product, float demand, Boolf<Recipe> available) {
        Seq<Recipe> choices = products.get(product);
        if (choices == null || demand <= 0f) return null;
        return choices.min(recipe -> recipe.supported && available.get(recipe) && recipe.outputs.get(product, 0f) > 0f, recipe -> {
            int count = recipe.count(product, demand), size = recipe.block.size;
            int cols = columns(count, size), rows = (count + cols - 1) / cols;
            return (cols * size + 2) * (rows * size + 2) + count * recipe.power * 0.0001f;
        });
    }

    public static int columns(int count, int size) {
        if (count <= 0) return 0;
        int best = 1;
        long score = Long.MAX_VALUE;
        for (int rows = 1; rows <= count / rows; rows++) {
            int cols = 1 + (count - 1) / rows;
            long width = (long) cols * size + 2, height = (long) rows * size + 2;
            long cost = width * height;
            if (cost <= score) {
                best = cols;
                score = cost;
            }
        }
        return best;
    }
}

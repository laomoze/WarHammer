package wh.pipelinePlanet.karvex;

import arc.struct.Seq;
import mindustry.Vars;
import mindustry.type.UnitType;
import mindustry.world.Block;
import mindustry.world.blocks.units.UnitFactory;
import mindustry.world.consumers.Consume;
import mindustry.world.consumers.ConsumeItemDynamic;
import mindustry.world.meta.BuildVisibility;
import wh.content.WHBlocks;
import wh.entities.world.Psy.PsychicMultiCrafterBlock.PsychicCraftPlan;
import wh.entities.world.Psy.PsychicUnitFactory.PsychicUnitPlan;
import wh.entities.world.blocks.production.MultiCrafter;
import wh.entities.world.blocks.unit.MultReconstructor;
import wh.entities.world.blocks.unit.UnitCallBlock;
import wh.pipelinePlanet.core.RecipeBook;

public class KarvexRecipes extends RecipeBook {
    private static KarvexRecipes cached;
    private static Block marker;

    public static KarvexRecipes get() {
        if (cached == null || marker != WHBlocks.siliconMixFurnace) {
            marker = WHBlocks.siliconMixFurnace;
            cached = new KarvexRecipes();
            cached.scan(Vars.content.blocks(), block -> block != WHBlocks.converter && block.minfo.mod == marker.minfo.mod
                    && block.buildVisibility != BuildVisibility.sandboxOnly && block.buildVisibility != BuildVisibility.editorOnly);
        }
        return cached;
    }

    public Plan unitPlan(UnitType unit) {
        return plan(unit, 1f, product -> !(product instanceof UnitType), recipe -> true);
    }

    @Override
    protected void read(Block block) {
        if (block instanceof UnitCallBlock gate) {
            for (int index = 0; index < gate.plans.size; index++) {
                var plan = gate.plans.get(index);
                Recipe recipe = new Recipe(block, index, plan.time, block.consumers, null, null);
                float rate = 60f / plan.time;
                for (var stack : plan.requirements) recipe.inputs.increment(stack.item, 0f, stack.amount * rate);
                recipe.outputs.put(plan.unit, rate);
                add(recipe);
            }
        } else if (block instanceof MultReconstructor module) {
            // 改装器按载荷选配方，不能把各分支的材料加到一起。
            Seq<Consume> fixed = new Seq<>();
            for (Consume input : block.consumers) if (!(input instanceof ConsumeItemDynamic)) fixed.add(input);
            Consume[] inputs = fixed.toArray(Consume.class);
            for (var upgrade : module.upgradeCosts) {
                Recipe recipe = new Recipe(block, -1, module.constructTime, inputs, null, null);
                float rate = 60f / module.constructTime;
                recipe.inputs.put(upgrade.key[0], rate);
                for (var stack : upgrade.value) recipe.inputs.increment(stack.item, 0f, stack.amount * rate);
                recipe.outputs.put(upgrade.key[1], rate);
                add(recipe);
            }
        } else if (block instanceof MultiCrafter factory) {
            for (int index = 0; index < factory.craftPlans.size; index++) {
                var plan = factory.craftPlans.get(index);
                Recipe recipe = new Recipe(block, index, plan.craftTime, plan.consumers, plan.outputItems, plan.outputLiquids);
                recipe.heat = plan.heatRequirement;
                recipe.heatOutput = plan.heatOutput;
                if (plan instanceof PsychicCraftPlan psy) recipe.psychic = psy.psychicCost * 60f / plan.craftTime;
                add(recipe);
            }
        } else {
            super.read(block);
            if (block instanceof UnitFactory factory && factories.containsKey(block)) {
                for (Recipe recipe : factories.get(block)) {
                    if (factory.plans.get(recipe.index) instanceof PsychicUnitPlan plan)
                        recipe.psychic = plan.psychicCost * 60f / plan.time;
                }
            }
        }
    }
}

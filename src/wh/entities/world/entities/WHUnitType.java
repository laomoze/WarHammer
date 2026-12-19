package wh.entities.world.entities;

import arc.util.Nullable;
import mindustry.ai.types.CommandAI;
import mindustry.type.ItemSeq;
import mindustry.type.ItemStack;
import mindustry.type.UnitType;
import mindustry.world.Block;
import mindustry.world.blocks.units.UnitAssembler;
import mindustry.world.blocks.units.UnitFactory;
import mindustry.world.meta.Env;
import wh.ai.WHFlyingAI;
import wh.ai.WHGroundAI;
import wh.entities.world.blocks.unit.MultReconstructor;
import wh.entities.world.blocks.unit.UnitCallBlock;
import wh.graphics.WHPal;

import static mindustry.Vars.content;

public class WHUnitType extends UnitType{
    public WHUnitType(String name){
        super(name);
        outlineColor = WHPal.Outline;
        envDisabled = Env.space;
        researchCostMultiplier = 10;
    }

    @Override
    public void init() {
        super.init();
        aiController = () -> !flying ? new WHGroundAI() : new WHFlyingAI();
        controller = u -> !playerControllable || (u.team.isAI() && !u.team.rules().rtsAi) ? aiController.get() : new CommandAI();
    }

    @Override
    public @Nullable ItemStack[] getRequirements(@Nullable UnitType[] prevReturn, @Nullable float[] timeReturn){
        //find MultReconstructor
       /* var rec = (MultReconstructor)content.blocks().find(b -> b instanceof MultReconstructor re &&
        re.upgradeCosts.keys().toSeq().contains(u -> u[1] == this));*/

        var rec = (MultReconstructor)content.blocks().find(b -> {
            if(b instanceof MultReconstructor re){
                for(var entry : re.upgradeCosts.entries()){
                    UnitType[] recipe = entry.key;
                    if(recipe != null && recipe.length >= 2 && recipe[1] == this){
                        return true;
                    }
                }
            }
            return false;
        });

        if(rec != null){
            for(var entry : rec.upgradeCosts.entries()){
                UnitType[] recipe = entry.key;
                ItemStack[] recipeCost = entry.value;
                if(recipe != null && recipe.length >= 2 && recipe[1] == this){
                    if(prevReturn != null){
                        prevReturn[0] = recipe[0];
                    }
                    if(timeReturn != null){
                        timeReturn[0] = rec.constructTime;
                    }
                    return recipeCost;
                }
            }
        }else{
            //find a factory
            var factory = (UnitFactory)content.blocks().find(u -> u instanceof UnitFactory uf && uf.plans.contains(p -> p.unit == this));
            if(factory != null){

                var plan = factory.plans.find(p -> p.unit == this);
                if(timeReturn != null){
                    timeReturn[0] = plan.time;
                }
                return plan.requirements;
            }else{
                //find unitCallBlock
                var unitCallBlock = (UnitCallBlock)content.blocks().find(u -> u instanceof UnitCallBlock uf && uf.plans.contains(p -> p.unit == this));
                if(unitCallBlock != null){

                    var plan = unitCallBlock.plans.find(p -> p.unit == this);
                    if(timeReturn != null){
                        timeReturn[0] = plan.time;
                    }
                    return plan.requirements;
                }else{
                    //find an assembler
                    var assembler = (UnitAssembler)content.blocks().find(u -> u instanceof UnitAssembler a && a.plans.contains(p -> p.unit == this));
                    if(assembler != null){
                        var plan = assembler.plans.find(p -> p.unit == this);

                        if(timeReturn != null){
                            timeReturn[0] = plan.time;
                        }
                        ItemSeq reqs = new ItemSeq();
                        for(var bstack : plan.requirements){
                            if(bstack.item instanceof Block block){
                                for(var stack : block.requirements){
                                    reqs.add(stack.item, stack.amount * bstack.amount);
                                }
                            }else if(bstack.item instanceof UnitType unit){
                                for(var stack : unit.getTotalRequirements()){
                                    reqs.add(stack.item, stack.amount * bstack.amount);
                                }
                            }
                        }
                        return reqs.toArray();
                    }
                }
            }
        }
        return null;
    }
}

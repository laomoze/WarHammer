//
package wh.content;

import arc.Core;
import arc.audio.Sound;
import arc.graphics.Blending;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.graphics.g2d.TextureRegion;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.struct.EnumSet;
import arc.struct.ObjectMap;
import arc.struct.Seq;
import arc.util.Nullable;
import arc.util.Time;
import arc.util.Tmp;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.Vars;
import mindustry.content.*;
import mindustry.entities.*;
import mindustry.entities.bullet.*;
import mindustry.entities.effect.*;
import mindustry.entities.part.*;
import mindustry.entities.part.DrawPart.PartProgress;
import mindustry.entities.pattern.*;
import mindustry.gen.*;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import mindustry.type.*;
import mindustry.world.Block;
import mindustry.world.blocks.campaign.LandingPad;
import mindustry.world.blocks.campaign.LaunchPad;
import mindustry.world.blocks.defense.AutoDoor;
import mindustry.world.blocks.defense.Wall;
import mindustry.world.blocks.defense.turrets.*;
import mindustry.world.blocks.distribution.*;
import mindustry.world.blocks.heat.HeatProducer;
import mindustry.world.blocks.liquid.LiquidBridge;
import mindustry.world.blocks.liquid.LiquidJunction;
import mindustry.world.blocks.liquid.LiquidRouter;
import mindustry.world.blocks.logic.*;
import mindustry.world.blocks.payloads.PayloadConveyor;
import mindustry.world.blocks.payloads.PayloadRouter;
import mindustry.world.blocks.power.*;
import mindustry.world.blocks.production.*;
import mindustry.world.blocks.storage.CoreBlock;
import mindustry.world.blocks.storage.StorageBlock;
import mindustry.world.blocks.units.RepairTurret;
import mindustry.world.consumers.*;
import mindustry.world.draw.*;
import mindustry.world.meta.*;
import wh.core.WHSettings;
import wh.core.WarHammerMod;
import wh.entities.bullet.FlameTrailBulletType;
import wh.entities.bullet.laser.*;
import wh.entities.world.Psy.*;
import wh.entities.world.Psy.sandbox.PsychicSource;
import wh.entities.world.Psy.sandbox.PsychicVoid;
import wh.entities.world.blocks.defense.*;
import wh.entities.world.blocks.defense.turrets.*;
import wh.entities.world.blocks.distribution.*;
import wh.entities.world.blocks.effect.SelectForceProjector;
import wh.entities.world.blocks.effect.SelectOverdriveProjector;
import wh.entities.world.blocks.effect.ShelterDome;
import wh.entities.world.blocks.effect.TestShaderBlock;
import wh.entities.world.blocks.others.Randomer;
import wh.entities.world.blocks.others.SearchlightBlock;
import wh.entities.world.blocks.production.*;
import wh.entities.world.blocks.storage.FrontlineCoreBlock;
import wh.entities.world.blocks.storage.UnloaderF;
import wh.entities.world.blocks.unit.AirBorne.AirborneUnitCallBlock;
import wh.entities.world.blocks.unit.ConfigurableUnitAssembler;
import wh.entities.world.blocks.unit.MultReconstructor;
import wh.entities.world.blocks.unit.PayloadMassDriver2;
import wh.entities.world.blocks.unit.UnitCallBlock;
import wh.entities.world.consumers.ConsumeAnyLiquid;
import wh.entities.world.drawer.factory.*;
import wh.entities.world.drawer.part.*;
import wh.gen.CMoonUnit;
import wh.graphics.*;
import wh.graphics.trail.TrailEffect;
import wh.ui.UIUtils;
import wh.util.struct.SeqF;

import static arc.graphics.g2d.Draw.*;
import static arc.graphics.g2d.Lines.lineAngle;
import static arc.math.Angles.*;
import static mindustry.Vars.state;
import static mindustry.Vars.tilesize;
import static mindustry.gen.Sounds.*;
import static mindustry.type.ItemStack.with;
import static wh.content.WHFx.*;
import static wh.graphics.Drawn.arcProcessFlip;
import static wh.graphics.WHLines.circleVertices;
import static wh.graphics.WHPal.*;
import static wh.util.WHUtils.rand;

public final class WHBlocks {
    public final static float FACTORY_PAD_33 = 3.5f;

    //factory
    public static Block
            converter, itemPulverizer,
            manganeseSteelFurnace,
            arcKiln, multiPress, siliconMixFurnace, sandSeparator, scrapFurance, heatIncinerator;

    public static Block
            plastaniumCompressor, atmosphericSeparator,
            electrolyzer, coalCentrifuge, sporePress, cultivator,
            carbideCrucible, waterPurifier;

    public static Block
            T2sandSeparator, cobaltNitrideChamber, purificationTower, petroleumConverter,
            armorCompressor, ceramiteSteelFoundry, cryofluidMixer, combustibleCrafter,
            entanglementSynthesizer, T2ManganeseSteelFurnace, promethiumRefinery;

    public static Block
            heatSiliconSmelter, T2WaterPurifier, combustibleSeparator,
            crystalEngraver, pressureReactionChamber;

    public static Block
            LiquidNitrogenPlant,
            moSurgeSmelter, largeArmorSmelter, sealedPromethiumMill;

    public static Block
            T2ceramiteSteelFoundry, laserEngraver,
            ceramiteRefinery, slagfurnace, ADMill;
    //heat
    public static Block
            combustionHeater, slagHeatMaker, decayHeater, promethiumHeater,
            smallHeatRouter, heatBelt, heatBridge, T2heatBridge,
            tungstenConverter, molybdenumConverter, vibraniumConverter;
    //drill
    public static Block
            electronicPneumaticDrill, MechanicalQuarry,
            sandExcavator, lavaDrill,
            heavyCuttingDrill, SpecialCuttingDrill, highEnergyDrill,
            heavyExtractor, basicExtractor,
            strengthenOilExtractor,
            promethiumExtractor, slagExtractor, integratedCompressor;
    //liquid
    public static Block lightConduit, steelConduit, armorFluidRouter,
            armorFluidJunction, mixedFluidJunction,
            steelBridgeConduit, lowResistanceConduit,
            basicPump, steelPump, gravityPump,
            basicLiquidContainer, steelLiquidTank, armorLiquidTank;

    //distribution
    public static Block
            basicDust, steelDust, armorDust,
            armorInvertedSorter, armorSorter, armorJunction,
            basicOverflowGate, basicUnderflowGate,
            armorOverflowGate, armorUnderflowGate,
            armorRouter,
            basicBridge, lowResistanceBridge,
            ceramiteConveyor, armorCoverStackBelt, stackBridge,
            basicUnloader, steelUnloader, trackDriver, trackDriverPoint;

    //logic
    public static Block
            holographyMessage, switchBlock, juniorProcessor, instructionProcessor, logicDisplay,
            memoryCell, memoryBank, canvas;

    //power
    public static Block
            powerNode, t2PowerNode, compositeNode, armorPowerTower,
            ventDistiller, combustionGenerator, oxidationGenerator, turboGenerator,
            crackingGenerator, T2thermalGenerator, decayGenerator, smallPromethiumReactor,
            T2impactReactor, promethiunmRector, plaRector, warpImpactReactor, warpSiphon, warpSuppressor,
            smallBattery, smallBatteryRebel,
            midBattery, midBatteryRebel,
            largeBattery, largeBatteryRebel;

    //Psy
    public static Block
            psychicConverter, psychicReorganizer,
            psyNode, psyTower, psyRouter, psychicOverflowGate,
            psychicCollector, spiritualSiphon,
            psyContainer, psyBeacon,
            psychicGenerator, subspaceEngine,
            remoteVault,
            psyVoid, psySource;

    //effect
    public static Block
            armorIlluminator, searchlight, largeSearchlight,
            armoredVault, armoredContainer,
            wrapProjector, wrapOverdrive, shelterDome,
            repairTower, repairEquipment,
            voidShield, ionShield,
            selectProjector, launchPad, landingPad,
            strongholdCore, T2strongholdCore, T3strongholdCore;

    //units
    public static Block airFactory, groundFactory, mechaFactory, tankFactory, psychicConstructor,
            t2Module, t3Module, t4Module, t5Module, t6Module, jumpBeacon, energyWarpGate, airborneDeploymentBeacon,
            t2PayloadMassDriver, MechanicalArm,
            armorPayloadConveyor, armorPayloadRouter,
            mechaAssembler,
            serpuloT6Assembler;

    //walls
    public static Block primarySteelWall, largePrimarySteelWall, improvedSteelWall, largeImprovedSteelWall,
            heavySteelWall, largeHeavySteelWall, heavySteelDoor,
            ceramiteWall, largeCeramiteWall, ceramiteDoor, refineCeramiteWall, largeRefineCeramiteWall, promethiumChargeWall,
            denseExplosionProofWall;

    //turrets
    public static Block
            //11
            Ray, Spike,
    //22
    Crush, AutoGun,
    //33
    Lcarus, SSWord, Laser, Blaze, Blade, Torrent, Shard,
    //44
    Torch, Prevent, Vortex, HeavyHammer, Flash, Ionize, Viper, Thunder, Pyros, Deflection,
    //55
    RoaringFlame, Collapse, Colossus, CycloneMissleLauncher, Matalos, Crumble, Sacrament,
    //66
    Hydra, Erase, Annihilate, Melta, Reckoning,
    //88,88+
    Hector, Damnation, Mezoa, IronGrip;

    //TEST
    public static Block randomer, sb1, sb2, sb3, sb6, sb7, sb10, sbSound;


    private WHBlocks() {
    }

    public static void loadConverter() {
        converter = new MultiCrafter("converter") {{
            requirements(Category.crafting, with(Items.graphite, 50, Items.silicon, 40));

            size = 2;
            health = 700;
            hasPower = true;
            itemCapacity = 30;
            liquidCapacity = 200;
            maxList = 8;
            useBlockDrawer = true;

            craftPlans = SeqF.with(
                    new MultiCrafter.CraftPlan() {{
                        craftTime = 30;
                        consumePower(1f);
                        consumeLiquid(Liquids.water, 1);
                        outputLiquids = LiquidStack.with(WHLiquids.swageWater, 2);
                        craftEffect = Fx.smeltsmoke;
                    }},

                    new MultiCrafter.CraftPlan() {{
                        craftTime = 30;
                        consumePower(1f);
                        consumeItems(with(Items.copper, 1));
                        outputItems = with(WHItems.manganese, 2);
                        craftEffect = Fx.smeltsmoke;
                        drawer = new DrawMulti(
                                new DrawDefault(),
                                new DrawGlowRegion("-glow") {{
                                    color = WHItems.manganese.color.cpy();
                                    rotateSpeed = 1;
                                    alpha = 0.5f;
                                    glowIntensity = 0.35f;
                                    glowScale = 8f;
                                }}
                        );
                    }},
                    new MultiCrafter.CraftPlan() {{
                        craftTime = 30;
                        consumePower(1f);
                        consumeItem(Items.beryllium, 1);
                        outputItems = with(WHItems.manganese, 2);
                        craftEffect = Fx.smeltsmoke;
                        drawer = new DrawMulti(
                                new DrawDefault(),
                                new DrawCrucibleFlame() {{
                                    flameColor = midColor = WHItems.manganese.color.cpy();
                                    flameRadiusScl = 5;
                                    particles = 10;
                                    particleRad = 3;
                                }},
                                new DrawGlowRegion("-glow") {{
                                    color = WHItems.manganese.color.cpy();
                                    rotateSpeed = 1;
                                    alpha = 0.5f;
                                    glowIntensity = 0.35f;
                                    glowScale = 8f;
                                }}
                        );
                    }},
                    new MultiCrafter.CraftPlan() {{
                        craftTime = 30;
                        consumePower(1f);
                        consumeItem(Items.beryllium, 1);
                        outputItems = with(WHItems.chromium, 2);
                        craftEffect = Fx.smeltsmoke;
                        drawer = new DrawMulti(
                                new DrawDefault(),
                                new DrawCrucibleFlame() {{
                                    flameColor = midColor = WHItems.chromium.color.cpy();
                                    flameRadiusScl = 5;
                                    particles = 10;
                                    particleRad = 3;
                                }},
                                new DrawGlowRegion("-glow") {{
                                    color = WHItems.chromium.color.cpy();
                                    rotateSpeed = 1;
                                    alpha = 0.5f;
                                    glowIntensity = 0.35f;
                                    glowScale = 8f;
                                }}
                        );
                    }},
                    new MultiCrafter.CraftPlan() {{
                        craftTime = 30;
                        consumePower(1f);
                        consumeItem(Items.titanium, 1);
                        outputItems = with(WHItems.chromium, 2);
                        craftEffect = Fx.smeltsmoke;
                        drawer = new DrawMulti(
                                new DrawDefault(),
                                new DrawCrucibleFlame() {{
                                    flameColor = midColor = WHItems.chromium.color.cpy();
                                    flameRadiusScl = 5;
                                    particles = 10;
                                    particleRad = 3;
                                }},
                                new DrawGlowRegion("-glow") {{
                                    color = WHItems.chromium.color.cpy();
                                    rotateSpeed = 1;
                                    alpha = 0.5f;
                                    glowIntensity = 0.35f;
                                    glowScale = 8f;
                                }}
                        );
                    }},
                    new MultiCrafter.CraftPlan() {{
                        craftTime = 30;
                        consumePower(1f);
                        consumeItem(Items.thorium, 1);
                        outputItems = with(Items.tungsten, 2);
                        craftEffect = Fx.smeltsmoke;
                        drawer = new DrawMulti(
                                new DrawDefault(),
                                new DrawCrucibleFlame() {{
                                    flameColor = midColor = Items.tungsten.color.cpy();
                                    flameRadiusScl = 5;
                                    particles = 10;
                                    particleRad = 3;
                                }},
                                new DrawGlowRegion("-glow") {{
                                    color = Items.tungsten.color.cpy();
                                    rotateSpeed = 1;
                                    alpha = 0.5f;
                                    glowIntensity = 0.35f;
                                    glowScale = 8f;
                                }}
                        );
                    }},
                    new MultiCrafter.CraftPlan() {{
                        craftTime = 30;
                        consumePower(1f);
                        consumeItem(Items.tungsten, 1);
                        outputItems = with(WHItems.uranium, 2);
                        craftEffect = Fx.smeltsmoke;
                        drawer = new DrawMulti(
                                new DrawDefault(),
                                new DrawCrucibleFlame() {{
                                    flameColor = midColor = Items.tungsten.color.cpy();
                                    flameRadiusScl = 5;
                                    particles = 10;
                                    particleRad = 3;
                                }},
                                new DrawGlowRegion("-glow") {{
                                    color = Items.tungsten.color.cpy();
                                    rotateSpeed = 1;
                                    alpha = 0.5f;
                                    glowIntensity = 0.35f;
                                    glowScale = 8f;
                                }}
                        );
                    }},

                    new MultiCrafter.CraftPlan() {{
                        craftTime = 30;
                        consumePower(2f);
                        consumeItem(Items.beryllium, 1);
                        outputItems = with(WHItems.cobalt, 2);
                        craftEffect = Fx.smeltsmoke;
                        drawer = new DrawMulti(
                                new DrawDefault(),
                                new DrawCrucibleFlame() {{
                                    flameColor = midColor = WHItems.cobalt.color.cpy();
                                    flameRadiusScl = 5;
                                    particles = 10;
                                    particleRad = 3;
                                }},
                                new DrawGlowRegion("-glow") {{
                                    color = WHItems.cobalt.color.cpy();
                                    rotateSpeed = 1;
                                    alpha = 0.5f;
                                    glowIntensity = 0.35f;
                                    glowScale = 8f;
                                }}
                        );
                    }},
                    new MultiCrafter.CraftPlan() {{
                        craftTime = 30;
                        consumePower(2f);
                        consumeItem(Items.tungsten, 1);
                        outputItems = with(WHItems.cobalt, 2);
                        craftEffect = Fx.smeltsmoke;
                        drawer = new DrawMulti(
                                new DrawDefault(),
                                new DrawCrucibleFlame() {{
                                    flameColor = midColor = WHItems.cobalt.color.cpy();
                                    flameRadiusScl = 5;
                                    particles = 10;
                                    particleRad = 3;
                                }},
                                new DrawGlowRegion("-glow") {{
                                    color = WHItems.cobalt.color.cpy();
                                    rotateSpeed = 1;
                                    alpha = 0.5f;
                                    glowIntensity = 0.35f;
                                    glowScale = 8f;
                                }}
                        );
                    }},
                    new MultiCrafter.CraftPlan() {{
                        craftTime = 30;
                        consumePower(2f);
                        consumeItem(Items.titanium, 1);
                        outputItems = with(WHItems.cobalt, 2);
                        craftEffect = Fx.smeltsmoke;
                        drawer = new DrawMulti(
                                new DrawDefault(),
                                new DrawArcSmelt() {{
                                    flameColor = midColor = WHItems.cobalt.color.cpy().a(0.5f);
                                    flameRadiusScl = 5;
                                    particles = 10;
                                    particleRad = 3;
                                }},
                                new DrawGlowRegion("-glow") {{
                                    color = WHItems.cobalt.color.cpy();
                                    rotateSpeed = 1;
                                    alpha = 0.5f;
                                    glowIntensity = 0.35f;
                                    glowScale = 8f;
                                }}
                        );
                    }},
                    new MultiCrafter.CraftPlan() {{
                        craftTime = 60;
                        consumePower(2f);
                        consumeItem(Items.thorium, 1);
                        outputItems = with(WHItems.uranium, 2);
                        craftEffect = Fx.smeltsmoke;
                        drawer = new DrawMulti(
                                new DrawDefault(),
                                new WHBlockParts() {{
                                    parts.addAll(new EffectSpawnerPart() {{
                                        width = height = 10;
                                        effectColor = WHItems.uranium.color.cpy();
                                        effect = WHFx.hitSpark(30, effectColor, 4, 10, 0.5f, 3f);
                                    }});
                                }},
                                new DrawArcSmelt() {{
                                    flameColor = midColor = WHItems.uranium.color.cpy().a(0.5f);
                                    flameRadiusScl = 5;
                                    particles = 10;
                                    particleRad = 3;
                                }},
                                new DrawGlowRegion("-glow") {{
                                    color = WHItems.uranium.color.cpy();
                                    rotateSpeed = 1;
                                    alpha = 0.5f;
                                    glowIntensity = 0.35f;
                                    glowScale = 8f;
                                }}
                        );
                    }},
                    new MultiCrafter.CraftPlan() {{
                        craftTime = 30;
                        consumePower(2f);
                        consumeItem(Items.surgeAlloy, 1);
                        outputItems = with(WHItems.molybdenum, 3);
                        craftEffect = Fx.smeltsmoke;
                        drawer = new DrawMulti(
                                new DrawDefault(),
                                new DrawArcSmelt() {{
                                    flameColor = midColor = WHItems.molybdenum.color.cpy().a(0.5f);
                                    flameRadiusScl = 5;
                                    particles = 10;
                                    particleRad = 3;
                                }},
                                new DrawGlowRegion("-glow") {{
                                    color = WHItems.molybdenum.color.cpy().a(0.5f);
                                    rotateSpeed = 1;
                                    alpha = 0.5f;
                                    glowIntensity = 0.35f;
                                    glowScale = 8f;
                                }}
                        );
                    }},
                    new MultiCrafter.CraftPlan() {{
                        craftTime = 30;
                        consumePower(4f);
                        consumeItem(WHItems.molybdenumAlloy, 1);
                        outputItems = with(WHItems.vibranium, 2);
                        craftEffect = Fx.smeltsmoke;
                        drawer = new DrawMulti(
                                new DrawDefault(),
                                new DrawCrucibleFlame() {{
                                    flameColor = midColor = WHItems.vibranium.color.cpy();
                                    flameRadiusScl = 5;
                                    particles = 10;
                                    particleRad = 3;
                                }},
                                new DrawGlowRegion("-glow") {{
                                    color = WHItems.vibranium.color.cpy();
                                    rotateSpeed = 1;
                                    alpha = 0.5f;
                                    glowIntensity = 0.35f;
                                    glowScale = 8f;
                                }}
                        );
                    }}
            );


            ambientSound = loopSmelter;
            ambientSoundVolume = 0.09f;
        }};

        itemPulverizer = new MultiCrafter("item-pulverizer") {{
            requirements(Category.crafting, with(Items.graphite, 50, Items.silicon, 40));

            size = 2;
            health = 700;
            hasPower = true;
            itemCapacity = 30;
            liquidCapacity = 200;
            maxList = 8;
            useBlockDrawer = true;

            drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawRegion("-rotator") {{
                spinSprite = true;
                rotateSpeed = 2f;
            }}, new DrawDefault());

            craftPlans = SeqF.with(
                    new MultiCrafter.CraftPlan() {{
                        craftTime = 30;
                        consumePower(1f);
                        consumeItems(with(Items.scrap, 2));
                        outputItems = with(Items.sand, 2);
                        craftEffect = Fx.smeltsmoke;
                    }},
                    new MultiCrafter.CraftPlan() {{
                        craftTime = 30;
                        consumePower(1f);
                        consumeItems(with(Items.copper, 1));
                        outputItems = with(Items.sand, 1);
                        craftEffect = Fx.smeltsmoke;
                    }},
                    new MultiCrafter.CraftPlan() {{
                        craftTime = 30;
                        consumePower(1f);
                        consumeItems(with(Items.lead, 1));
                        outputItems = with(Items.sand, 1);
                        craftEffect = Fx.smeltsmoke;
                    }},
                    new MultiCrafter.CraftPlan() {{
                        craftTime = 30;
                        consumePower(1f);
                        consumeItems(with(Items.beryllium, 1));
                        outputItems = with(Items.sand, 2);
                        craftEffect = Fx.smeltsmoke;
                    }},
                    new MultiCrafter.CraftPlan() {{
                        craftTime = 30;
                        consumePower(1f);
                        consumeItems(with(Items.titanium, 1));
                        outputItems = with(Items.sand, 2);
                        craftEffect = Fx.smeltsmoke;
                    }},

                    new MultiCrafter.CraftPlan() {{
                        craftTime = 30;
                        consumePower(1f);
                        consumeItems(with(Items.beryllium, 1));
                        outputItems = with(WHItems.oreSand, 2);
                        craftEffect = Fx.smeltsmoke;
                    }},
                    new MultiCrafter.CraftPlan() {{
                        craftTime = 30;
                        consumePower(1f);
                        consumeItems(with(Items.titanium, 1));
                        outputItems = with(WHItems.oreSand, 2);
                        craftEffect = Fx.smeltsmoke;
                    }},
                    new MultiCrafter.CraftPlan() {{
                        craftTime = 30;
                        consumePower(1f);
                        consumeItems(with(Items.copper, 1));
                        outputItems = with(WHItems.oreSand, 2);
                        craftEffect = Fx.smeltsmoke;
                    }},
                    new MultiCrafter.CraftPlan() {{
                        craftTime = 30;
                        consumePower(1f);
                        consumeItems(with(Items.lead, 1));
                        outputItems = with(WHItems.oreSand, 2);
                        craftEffect = Fx.smeltsmoke;
                    }},
                    new MultiCrafter.CraftPlan() {{
                        craftTime = 30;
                        consumePower(1f);
                        consumeItems(with(Items.beryllium, 1));
                        outputItems = with(WHItems.oreSand, 2);
                        craftEffect = Fx.smeltsmoke;
                    }},
                    new MultiCrafter.CraftPlan() {{
                        craftTime = 30;
                        consumePower(1f);
                        consumeItems(with(Items.titanium, 1));
                        outputItems = with(WHItems.oreSand, 2);
                        craftEffect = Fx.smeltsmoke;
                    }},
                    new MultiCrafter.CraftPlan() {{
                        craftTime = 30;
                        consumePower(1f);
                        consumeItems(with(Items.scrap, 1));
                        outputItems = with(WHItems.oreSand, 1);
                        craftEffect = Fx.smeltsmoke;
                    }}
            );


            ambientSound = loopSmelter;
            ambientSoundVolume = 0.09f;

        }};

    }

    public static void load() {

        loadConverter();

        scrapFurance = new GenericCrafter("scrap-furance") {{
            requirements(Category.crafting, with(WHItems.manganeseSteel, 30, WHItems.chromium, 40, Items.plastanium, 30));
            health = 800;

            size = 2;
            craftTime = 30;
            itemCapacity = 40;
            hasLiquids = hasPower = true;
            drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawLiquidTile(Liquids.slag), new DrawDefault());

            consumePower(3f);
            consumeItem(WHItems.oreSand, 3);
            outputLiquid = new LiquidStack(Liquids.slag, 45 / 60f);
        }};

        heatIncinerator = new ItemIncinerator("heat-incinerator") {{
            requirements(Category.crafting, with(Items.tungsten, 20, WHItems.manganeseSteel, 10));
            size = 1;
            consumeLiquid(Liquids.slag, 5 / 60f);
        }};

        manganeseSteelFurnace = new GenericCrafter("manganese-steel-furnace") {
            {
                Color color = WHPal.MnSteelColor;
                requirements(Category.crafting, with(WHItems.manganese, 30));

                health = 300;
                hasItems = hasPower = true;
                craftTime = 60;
                itemCapacity = 10;
                size = 2;
                drawer = new DrawMulti(new DrawDefault(), new DrawFlame(color));
                consumePower(1);
                consumeItems(with(WHItems.manganese, 1, WHItems.chromium, 2));
                craftEffect = WHFx.square(35f, MnSteelColor, 2, 16f, 4f);
                outputItem = new ItemStack(WHItems.manganeseSteel, 1);
            }
        };

        arcKiln = new GenericCrafter("arc-kiln") {
            {
                requirements(Category.crafting, with(WHItems.manganese, 30, Items.graphite, 30, Items.silicon, 30));

                size = 3;
                health = 360;
                itemCapacity = 40;
                hasPower = hasItems = true;
                craftTime = 120;

                consumePower(180f / 60f);
                consumeItems(with(WHItems.oreSand, 6, WHItems.manganese, 4));
                outputItem = new ItemStack(Items.metaglass, 8);
                drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawFlame() {{
                    flameRadius = 0;
                }},
                        new DrawArcSmelt(), new DrawDefault(),
                        new DrawGlowRegion() {{
                            color = Color.valueOf("ffc999");
                            glowIntensity = 1f;
                            glowScale = 12;
                        }},
                        new LargekilnDrawer(Color.valueOf("ffc999")));

                ambientSound = loopSmelter;
                ambientSoundVolume = 0.11f;
            }
        };

        multiPress = new GenericCrafter("multi-press") {
            {
                requirements(Category.crafting, with(WHItems.manganese, 50, WHItems.chromium, 30));
                health = 500;
                hasItems = hasPower = hasLiquids = true;
                craftTime = 120;
                itemCapacity = 64;
                size = 3;
                consumePower(90 / 120f);
                consumeItems(with(Items.coal, 10));
                consumeLiquid(WHLiquids.swageWater, 15 / 60f);
                outputItem = new ItemStack(Items.graphite, 8);
                drawer = new DrawMulti(new DrawRegion("-bottom"),
                        new DrawLiquidTile(WHLiquids.swageWater),
                        new DrawPistons() {{
                            angleOffset = 45f;
                            sinMag = 3f;
                            sinScl = 5f;
                            sides = 4;
                            sideOffset = Mathf.PI / 2f;
                        }}, new DrawDefault());
                craftEffect = Fx.pulverizeMedium;
            }
        };

        siliconMixFurnace = new GenericCrafter("silicon-mix-furnace") {
            {
                requirements(Category.crafting, with(WHItems.manganese, 40, WHItems.chromium, 20, Items.graphite, 30));

                size = 3;
                health = 600;
                craftTime = 120;
                itemCapacity = 60;
                hasPower = hasItems = true;
                consumePower(2f);
                outputItem = new ItemStack(Items.silicon, 8);
                consumeItems(with(Items.sand, 8, Items.graphite, 4));
                squareSprite = false;
                drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawArcSmelt() {{
                    circleStroke = 1.5f;
                    flameRadiusScl = 2.5f;
                    flameRadiusMag = 0.2f;
                }}, new DrawDefault());
                ambientSound = loopSmelter;
                ambientSoundVolume = 0.11f;
            }
        };

        sandSeparator = new GenericCrafter("sand-separator") {
            {
                requirements(Category.crafting, with(WHItems.chromium, 50, Items.graphite, 40));
                health = 300;
                hasItems = hasPower = hasLiquids = true;
                craftTime = 60;
                liquidCapacity = itemCapacity = 40;
                size = 2;
                dumpExtraLiquid = true;
                ignoreLiquidFullness = true;
                consumePower(60 / 60f);
                consumeItems(with(WHItems.oreSand, 5));
                outputItem = new ItemStack(Items.sand, 4);
                outputLiquid = new LiquidStack(Liquids.slag, 15 / 60f);
                drawer = new DrawMulti(new DrawDefault(),
                        new DrawRegion("-rotator", -4) {{
                            spinSprite = true;
                        }},
                        new DrawGlowRegion("-glow") {{
                            color = Pal.slagOrange.cpy().lerp(Pal.turretHeat, 0.3f);
                        }},
                        new DrawRegion("-top"));
                craftEffect = Fx.smokeCloud;
                updateEffect = new WHEffect(20, e -> {
                    color(Pal.gray, Color.lightGray, e.fin());
                    randLenVectors(e.id, e.particles(e.id, 6), 3f + e.fin() * 6f, (x, y) ->
                            Fill.square(e.x + x, e.y + y, e.fout() * 2f, 45));
                });
            }
        };

        plastaniumCompressor = new GenericCrafter("plastanium-compressor") {
            {

                requirements(Category.crafting, with(WHItems.chromium, 80, Items.graphite, 120, WHItems.manganeseSteel, 70));
                size = 3;
                health = 650;
                hasItems = hasPower = hasLiquids = true;
                craftTime = 60;
                liquidCapacity = 120;
                itemCapacity = 30;
                consumePower(5);
                consumeLiquid(Liquids.oil, 1);
                consumeItems(with(WHItems.chromium, 8));
                outputItem = new ItemStack(Items.plastanium, 5);
                drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawDefault(), new T2PlastaniumCompresserDrawer(WHPal.ShootOrange), new DrawFade());
                craftEffect = Fx.formsmoke;
                updateEffect = Fx.plasticburn;
            }
        };


        atmosphericSeparator = new HeatCrafter("atmospheric-separator") {
            {

                requirements(Category.crafting, with(Items.graphite, 80, Items.silicon, 100, WHItems.manganeseSteel, 70));

                hasItems = false;
                hasPower = hasLiquids = true;
                size = 3;
                health = 1000;
                craftTime = 60;
                liquidCapacity = 100;
                updateEffect = Fx.none;
                ambientSound = Sounds.loopExtract;
                ambientSoundVolume = 0.06f;
                consumePower(3);
                heatRequirement = 5;
                maxEfficiency = 2;
                outputLiquid = new LiquidStack(Liquids.nitrogen, 15f / 60f);
                drawer = new DrawMulti(new DrawRegion("-bottom"),
                        new DrawLiquidTile(Liquids.nitrogen, FACTORY_PAD_33),
                        new DrawParticles() {{
                            color = Color.valueOf("d4f0ff");
                            alpha = 0.6f;
                            particleSize = 4f;
                            particles = 10;
                            particleRad = 12f;
                            particleLife = 140f;
                        }},
                        new DrawDefault(), new DrawHeatInput());
            }
        };


        electrolyzer = new GenericCrafter("electrolyzer") {
            {
                requirements(Category.crafting, with(WHItems.cobalt, 50, Items.metaglass, 40, Items.graphite, 40, WHItems.manganeseSteel, 30));

                size = 3;
                health = 750;
                hasPower = hasLiquids = true;
                craftTime = 60;
                liquidCapacity = 60;
                itemCapacity = 0;

                squareSprite = false;
                rotate = true;
                invertFlip = true;
                consumePower(2f);
                consumeLiquid(Liquids.water, 30 / 60f);
                outputLiquids = LiquidStack.with(Liquids.ozone, 15f / 60, Liquids.hydrogen, 30f / 60);
                drawer = new DrawMulti(
                        new DrawRegion("-bottom"),
                        new DrawLiquidTile(WHLiquids.swageWater, FACTORY_PAD_33) {{
                            alpha = 0.6f;
                        }},
                        new DrawBubbles(Color.valueOf("7693e3")) {{
                            sides = 10;
                            recurrence = 3f;
                            spread = 6;
                            radius = 1.5f;
                            amount = 20;
                        }},
                        new DrawRegion(),
                        new DrawLiquidOutputs(),
                        new DrawGlowRegion() {{
                            alpha = 0.7f;
                            color = Color.valueOf("c4bdf3");
                            glowIntensity = 0.3f;
                            glowScale = 6f;
                        }}
                );
                regionRotated1 = 3;
                liquidOutputDirections = new int[]{1, 3};

            }
        };

        coalCentrifuge = new GenericCrafter("coal-centrifuge") {{
            requirements(Category.crafting, with(WHItems.cobalt, 20, Items.graphite, 40, WHItems.manganeseSteel, 20));
            craftEffect = Fx.coalSmeltsmoke;
            outputItem = new ItemStack(Items.coal, 5);
            craftTime = 30f;
            size = 2;
            hasPower = hasItems = hasLiquids = true;

            drawer = new DrawMulti(
                    new DrawDefault(),
                    new DrawRegion("-rotator") {{
                        rotateSpeed = -1.5f;
                        spinSprite = true;
                    }},
                    new DrawRegion("-top"),
                    new DrawGlowRegion() {{
                        alpha = 0.7f;
                        color = Color.valueOf("DEF3A9FF");
                        glowIntensity = 0.3f;
                        glowScale = 6f;
                    }});

            consumeLiquid(Liquids.oil, 10 / 60f);
            consumePower(1);
        }};

        sporePress = new GenericCrafter("spore-press") {{

            requirements(Category.crafting, with(Items.silicon, 90, Items.plastanium, 40, WHItems.manganeseSteel, 30));
            health = 700;
            hasItems = hasPower = hasLiquids = true;
            craftTime = 60;
            itemCapacity = 40;
            liquidCapacity = 120;
            size = 3;
            consumePower(4);
            consumeItems(with(Items.sporePod, 9));
            outputLiquid = new LiquidStack(Liquids.oil, 1);
            drawer = new DrawMulti(
                    new DrawRegion("-bottom"),
                    new DrawRegion("-rotator", 4) {{
                        spinSprite = true;
                    }},
                    new DrawDefault());
            new DrawLiquidRegion(Liquids.oil);
        }};

        cultivator = new AttributeCrafter("cultivator") {{
            requirements(Category.crafting, with(WHItems.cobaltNitride, 40, Items.metaglass, 75, WHItems.manganeseSteel, 50));
            health = 400;
            hasItems = hasPower = hasLiquids = true;
            craftTime = 120;
            itemCapacity = 20;
            liquidCapacity = 120;
            size = 3;
            consumePower(4);
            consumeLiquid(Liquids.water, 15 / 60f);
            outputItem = new ItemStack(Items.sporePod, 6);

            craftEffect = Fx.none;
            envRequired |= Env.spores;
            attribute = Attribute.spores;
            legacyReadWarmup = true;
            drawer = new DrawMulti(
                    new DrawDefault(),
                    new DrawCultivator() {{
                        radius = 4f;
                    }},
                    new DrawRegion("-top")
            );
            maxBoost = 2f;
        }};

        carbideCrucible = new HeatCrafter("carbide-crucible") {{

            requirements(Category.crafting, with(Items.tungsten, 80, Items.graphite, 100, WHItems.manganeseSteel, 50));
            size = 3;
            health = 1200;
            itemCapacity = 30;
            craftTime = 120;
            heatRequirement = 5;
            maxEfficiency = 3f;
            hasItems = hasPower = true;
            consumePower(300 / 60f);
            consumeItems(with(Items.graphite, 3, Items.tungsten, 2));
            outputItem = new ItemStack(Items.carbide, 2);
            drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawCrucibleFlame(), new DrawDefault(), new DrawHeatInput());
        }};

        waterPurifier = new GenericCrafter("water-purifier") {
            {
                requirements(Category.crafting, with(WHItems.manganeseSteel, 50, Items.silicon, 70, Items.plastanium, 70));
                health = 800;
                hasItems = hasPower = hasLiquids = true;
                craftTime = 120;
                itemCapacity = 12;
                liquidCapacity = 300;
                size = 3;
                consumePower(50 / 60f);
                consumeItems(with(Items.graphite, 1));
                consumeLiquid(WHLiquids.swageWater, 75 / 60f);
                outputLiquid = new LiquidStack(Liquids.water, 60 / 60f);
                drawer = new DrawMulti(new DrawRegion("-bottom"),
                        new DrawLiquidTile(WHLiquids.swageWater),
                        new DrawLiquidTile(Liquids.water),
                        new DrawBubbles(WHLiquids.swageWater.color.cpy().lerp(Liquids.water.color.cpy(), 0.5f)) {{
                            sides = 10;
                            recurrence = 3f;
                            spread = 6;
                            radius = 1.5f;
                            amount = 20;
                        }}, new DrawCircles() {{
                    color = WHLiquids.swageWater.color.cpy().lerp(Liquids.water.color.cpy(), 0.5f);
                    amount = 3;
                    strokeMax = 1.5f;
                }},
                        new DrawDefault(),
                        new DrawRegion("-rotator") {{
                            rotateSpeed = 2;
                            spinSprite = true;
                        }},
                        new DrawRegion("-top"),
                        new DrawGlowRegion() {{
                            alpha = 0.7f;
                            color = Color.valueOf("c4bdf3");
                            glowIntensity = 0.3f;
                            glowScale = 6f;
                        }});
            }
        };

        armorCompressor = new GenericCrafter("armor-compressor") {{
            requirements(Category.crafting, with(WHItems.uranium, 50, WHItems.manganeseSteel, 50, WHItems.cobaltNitride, 50));

            size = 3;
            craftTime = 120f;
            health = 1200;
            hasItems = hasPower = true;
            itemCapacity = 20;
            consumePower(6f);
            consumeItems(with(WHItems.manganeseSteel, 2, Items.metaglass, 2, Items.carbide, 1));
            outputItem = new ItemStack(WHItems.armorAlloy, 2);
            drawer = new DrawMulti(new DrawDefault(),
                    new DrawFlame(Items.surgeAlloy.color)
         /*   new DrawGlowRegion(){{
                color = Color.valueOf("FFDEB5FF");
                layer = Layer.effect;
                glowIntensity = 0.7f;
            }}*/);
            updateEffect = WHFx.hexagonSpread(Items.surgeAlloy.color, 5, 12f);
            craftEffect = WHFx.hexagonSmoke(30f, Items.surgeAlloy.color, 1.2f, 10, 20f);
        }};

        ceramiteSteelFoundry = new GenericCrafter("ceramite-steel-foundry") {
            {
                Color color = CeramiteColor;
                requirements(Category.crafting, with(WHItems.chromium, 80, WHItems.uranium, 30));
                health = 300;
                hasItems = hasPower = true;
                craftTime = 120;
                itemCapacity = 20;
                size = 2;
                consumePower(4);
                consumeItems(with(Items.plastanium, 3, Items.tungsten, 4));
                outputItem = new ItemStack(WHItems.ceramite, 2);
                drawer = new DrawMulti(new DrawDefault(), new DrawFlame(color));
                craftEffect = WHFx.square(35f, CeramiteColor, 4, 16f, 4f);
            }
        };

        T2sandSeparator = new HeatProducer("large-sand-separator") {
            {
                requirements(Category.crafting, with(Items.graphite, 80, WHItems.manganeseSteel, 40, WHItems.ceramite, 50));
                health = 800;
                hasItems = hasPower = hasLiquids = true;
                craftTime = 60;
                itemCapacity = 60;
                liquidCapacity = 90;
                size = 3;
                /*  ignoreItemFullness = true;*/
                dumpExtraLiquid = true;
                ignoreLiquidFullness = true;
                consumePower(4);
                heatOutput = 4;
                consumeItems(with(WHItems.oreSand, 12));
                outputItem = new ItemStack(Items.sand, 12);
                outputLiquid = new LiquidStack(Liquids.slag, 45 / 60f);
                drawer = new DrawMulti(new DrawRegion("-bottom"),
                        new DrawLiquidTile(Liquids.slag),
                        new DrawRegion("-rotator", -4) {{
                            x = -13 / 4f;
                            y = 13 / 4f;
                            spinSprite = true;
                        }},
                        new DrawRegion("-rotator", 4) {{
                            x = 13 / 4f;
                            y = 13 / 4f;
                            spinSprite = true;
                        }},
                        new DrawRegion("-rotator", -4) {{
                            x = 13 / 4f;
                            y = -13 / 4f;
                            spinSprite = true;
                        }},
                        new DrawRegion("-rotator", 4) {{
                            x = -13 / 4f;
                            y = -13 / 4f;
                            spinSprite = true;
                        }},
                        new DrawDefault(), new DrawHeatOutput());
                craftEffect = Fx.smokeCloud;
                updateEffect = new WHEffect(20, e -> {
                    color(Pal.gray, Color.lightGray, e.fin());
                    randLenVectors(e.id, e.particles(e.id, 6), 3f + e.fin() * 6f, (x, y) ->
                            Fill.square(e.x + x, e.y + y, e.fout() * 2f, 45));
                });
            }
        };


        LiquidNitrogenPlant = new GenericCrafter("Liquid-nitrogen-plant") {{

            requirements(Category.crafting, with(WHItems.armorAlloy, 50, WHItems.cobaltNitride, 40, WHItems.ceramite, 40));

            size = 2;
            craftTime = 60f;
            health = 1000;
            hasPower = hasLiquids = true;
            liquidCapacity = 120;
            consumePower(4f);
            consumeLiquid(Liquids.nitrogen, 20 / 60f);
            consumeLiquid(Liquids.cryofluid, 30 / 60f);
            outputLiquid = new LiquidStack(WHLiquids.liquidNitrogen, 40 / 60f);
            drawer = new DrawMulti(new DrawRegion() {{
                suffix = "-bottom";
            }}, new DrawLiquidTile() {{
                drawLiquid = Liquids.cryofluid;
            }}, new DrawLiquidTile() {{
                drawLiquid = WHLiquids.liquidNitrogen;
            }},
                    new DrawDefault());
            updateEffect = WHFx.square(20f, Liquids.nitrogen.color, 4, 12, 5);
        }};

        cobaltNitrideChamber = new GenericCrafter("cobalt-nitride-chamber") {
            {
                requirements(Category.crafting, with(WHItems.cobalt, 40, Items.plastanium, 40, Items.metaglass, 40, WHItems.manganeseSteel, 40));
                size = 3;
                health = 1200;
                hasPower = hasLiquids = true;
                craftTime = 120;
                liquidCapacity = 60;
                itemCapacity = 15;
                consumePower(2);
                consumeLiquid(Liquids.nitrogen, 10 / 60f);
                consumeItems(with(WHItems.cobalt, 2, Items.silicon, 4));
                outputItems = with(WHItems.cobaltNitride, 2);
                drawer = new DrawMulti(
                        new DrawRegion("-bottom"),
                        new DrawLiquidTile(Liquids.nitrogen),
                        new DrawArcSmelt() {{
                            flameColor = midColor = Liquids.nitrogen.color.cpy().lerp(Pal.techBlue, 0.3f);
                            flameRad = 2.5f;
                            circleSpace = 3;
                        }},
                        new DrawParticles() {{
                            color = Color.valueOf("d4f0ff");
                            alpha = 0.6f;
                            particleSize = 4f;
                            particles = 6;
                            particleRad = 12f;
                            particleLife = 140f;
                        }},
                        new DrawDefault()
                );
            }
        };

        purificationTower = new AttributeCrafter("purification-tower") {{
            requirements(Category.crafting, with(WHItems.manganese, 50, WHItems.cobaltNitride, 40, Items.plastanium, 50, Items.metaglass, 75));
            attribute = Attribute.steam;
            group = BlockGroup.liquids;
            health = 600;
            size = 3;
            minEfficiency = 9f - 0.0001f;
            baseEfficiency = 0f;
            displayEfficiency = false;
            craftEffect = Fx.turbinegenerate;

            drawer = new DrawMulti(
                    new DrawRegion("-bottom"),
                    new DrawDefault(),
                    new DrawParticles() {{
                        color = Color.valueOf("d4f0ff");
                        alpha = 0.6f;
                        particleSize = 4f;
                        particles = 10;
                        particleRad = 12f;
                        particleLife = 140f;
                    }},
                    new DrawBlurSpin("-rotator", 4f),
                    new DrawRegion("-mid"),
                    new DrawLiquidTile(Liquids.water, 31 / 4f),
                    new DrawRegion("-top"));

            craftTime = 120f;

            ambientSound = Sounds.loopHum;
            ambientSoundVolume = 0.06f;
            hasLiquids = true;
            boostScale = 1f / 9f;
            itemCapacity = 0;
            outputLiquid = new LiquidStack(Liquids.water, 60f / 60f);
            consumePower(120 / 60f);
            liquidCapacity = 60f;
        }};

        petroleumConverter = new GenericCrafter("petroleum-converter") {{

            requirements(Category.crafting, with(Items.metaglass, 40, Items.plastanium, 60, WHItems.cobaltNitride, 20));

            size = 2;
            craftTime = 300;
            health = 800;
            hasPower = hasLiquids = true;
            liquidCapacity = 120;
            consumePower(2f);
            consumeLiquid(Liquids.oil, 30 / 60f);
            consumeItems(with(WHItems.combustible, 1));
            outputLiquid = new LiquidStack(WHLiquids.orePromethium, 20 / 60f);
            drawer = new DrawMulti(new DrawRegion() {{
                suffix = "-bottom";
            }}, new DrawLiquidTile(Liquids.oil) {{
                alpha = 0.4f;
            }}, new DrawLiquidTile(WHLiquids.orePromethium) {{
                alpha = 0.7f;
            }},
                    new DrawBubbles(WHLiquids.orePromethium.color.cpy()) {{
                        sides = 10;
                        recurrence = 3f;
                        spread = 3;
                        radius = 1.1f;
                        amount = 10;
                    }},
                    new DrawDefault(),
                    new DrawGlowRegion() {{
                        alpha = 0.7f;
                        color = Color.valueOf("c4bdf3");
                        glowIntensity = 0.3f;
                        glowScale = 4f;
                    }});
            updateEffect = WHFx.square(20f, WHLiquids.orePromethium.color, 4, 12, 5);
        }};

        T2ManganeseSteelFurnace = new GenericCrafter("t2-manganese-steel-furnace") {
            {
                Color color = WHPal.MnSteelColor;
                requirements(Category.crafting, with(Items.silicon, 100, WHItems.ceramite, 70, WHItems.manganeseSteel, 70));
                health = 2000;
                hasItems = hasPower = true;
                squareSprite = false;
                craftTime = 45;
                itemCapacity = 40;
                size = 3;
                consumePower(5);
                consumeItems(with(WHItems.manganese, 4, WHItems.chromium, 5));
                consumeLiquid(Liquids.water, 10 / 60f);
                outputItem = new ItemStack(WHItems.manganeseSteel, 3);
                drawer = new DrawMulti(
                        new DrawRegion("-bottom"),
                        new DrawLiquidTile(Liquids.water, FACTORY_PAD_33) {{
                            alpha = 0.75f;
                        }},
                        new DrawDefault(),
                        new DrawCrucibleFlame(),
                        new DrawRegion("-mid"),
                        new DrawFlame(color) {{
                            flameRadius = 6;
                        }});
                craftEffect = WHFx.square(35f, MnSteelColor, 6, 26f, 5f);
            }
        };


        cryofluidMixer = new MultiCrafter("cryofluid-mixer") {
            {
                legacyGenericCrafter = true;
                requirements(Category.crafting, with(Items.tungsten, 80, WHItems.manganeseSteel, 50, WHItems.cobaltNitride, 40));
                health = 1200;
                hasItems = hasPower = hasLiquids = true;
                itemCapacity = 20;
                liquidCapacity = 120;
                size = 3;


                drawer = new DrawMulti(new DrawRegion("-bottom"),
                        new DrawLiquidTile(WHLiquids.swageWater) {{
                            alpha = 0.3f;
                        }},
                        new DrawLiquidTile(Liquids.water) {{
                            alpha = 0.3f;
                        }},
                        new DrawLiquidTile(Liquids.cryofluid) {{
                            drawLiquidLight = true;
                        }}, new DrawDefault());

                useBlockDrawer = true;

                craftPlans = SeqF.with(
                        new MultiCrafter.CraftPlan() {{
                            craftTime = 60;
                            consumePower(3);
                            consumeLiquid(Liquids.water, 30 / 60f);
                            consumeItems(with(WHItems.cobalt, 1));

                            outputLiquids = LiquidStack.with(Liquids.cryofluid, 31 / 60f);
                            craftEffect = WHFx.square(35f, Liquids.cryofluid.color, 4, 16f, 5f);
                        }},

                        new MultiCrafter.CraftPlan() {{
                            craftTime = 60;
                            consumePower(5);
                            consumeLiquid(WHLiquids.swageWater, 45 / 60f);
                            consumeItems(with(WHItems.cobalt, 1, Items.graphite, 1));

                            outputLiquids = LiquidStack.with(Liquids.cryofluid, 31 / 60f);
                            craftEffect = WHFx.square(35f, Liquids.cryofluid.color, 4, 16f, 5f);
                        }}
                );
            }
        };

        combustibleCrafter = new GenericCrafter("combustible-crafter") {
            {
                requirements(Category.crafting, with(WHItems.cobalt, 80, Items.carbide, 50, WHItems.manganeseSteel, 50));

                size = 3;
                craftTime = 120;
                itemCapacity = 20;
                health = 600;
                hasPower = hasLiquids = hasItems = true;
                consumePower(90 / 60f);
                consumeItems(with(WHItems.chromium, 2, WHItems.oreSand, 2));
                consumeLiquid(Liquids.hydrogen, 45 / 3f / 60f);
                drawer = new DrawMulti(new DrawRegion("-bottom"),
                        new DrawRegion("-rotator") {{
                            rotateSpeed = 2;
                            rotateDraw = true;
                        }}, new DrawDefault());

                PartProgress pg = PartProgress.reload.inv();
                PartProgress pg0 = pg.compress(0f, 0.2f);
                PartProgress pg1 = pg.compress(0.2f, 0.5f);
                PartProgress pg2 = pg.compress(0.5f, 0.7f);
                PartProgress pg3 = pg.compress(0.7f, 1f);

                drawer = new DrawMulti(
                        new DrawRegion("-bottom"),
                        new DrawLiquidTile(Liquids.hydrogen),
                        new DrawRegion("-mid1"),
                        new DrawRegion("-rotator", -2) {{
                            spinSprite = true;
                            x = -3 / 4f;
                            y = -13 / 4f;
                        }},
                        new DrawRegion("-rotator", 2) {{
                            spinSprite = true;
                            x = -24 / 4f;
                            y = -26 / 4f;
                        }},
                        new DrawRegion("-mid2"),
                        new DrawRegion("-rotator2", 3) {{
                            spinSprite = true;
                            x = 27 / 4f;
                            y = -28 / 4f;
                        }},
                        new WHBlockParts() {
                            {
                                parts.addAll(
                                        new RegionPart("-item2") {
                                            {
                                                x = 29 / 4f;
                                                y = 31 / 4f;
                                                color = new Color(1f, 1f, 1f, 0f);
                                                colorTo = Color.white;
                                                moves.addAll(new PartMove(pg1, 0f, -38 / 4f, 0));
                                                progress = pg0.apply(pg1.curve(Interp.pow5In).inv(), (t, ot) -> t * ot);
                                            }
                                        },
                                        new RegionPart("-item1") {
                                            {
                                                x = 29 / 4f;
                                                y = 31 / 4f;
                                                color = new Color(1f, 1f, 1f, 0f);
                                                colorTo = Color.white;
                                                moves.addAll(new PartMove(pg3, 0f, -38 / 4f, 0));
                                                progress = pg2.apply(pg3.curve(Interp.pow5In).inv(), (t, ot) -> t * ot);
                                            }
                                        },
                                        new EffectSpawnerPart() {{
                                            x = -14 / 4f;
                                            y = -16 / 4f;
                                            progress = pg.apply(PartProgress.warmup, (t, ot) -> t * ot);
                                            rotation = 15;
                                            effectColor = Pal.bulletYellowBack;
                                            effect = Fx.disperseTrail;
                                        }},
                                        new EffectSpawnerPart() {{
                                            x = -14 / 4f;
                                            y = -16 / 4f;
                                            progress = pg.apply(PartProgress.warmup, (t, ot) -> t * ot);
                                            rotation = 195;
                                            effectColor = Pal.bulletYellowBack;
                                            effect = Fx.disperseTrail;
                                        }});
                            }

                            @Override
                            public void draw(Building build) {
                                if (parts.size > 0) {
                                    float progress = build.progress();

                                    var params = DrawPart.params.set(build.warmup(), 1f - progress, 1f - progress, 0f, 0f, 0f, build.x, build.y, build.rotdeg() + 90);

                                    for (var part : parts) {
                                        part.draw(params);
                                    }
                                }
                            }
                        }, new DrawDefault());

                outputItem = new ItemStack(WHItems.combustible, 2);

                updateEffect = new ExplosionEffect();
                updateEffectChance = 0.02f;
            }
        };

        entanglementSynthesizer = new GenericCrafter("entanglement-synthesizer") {{

            requirements(Category.crafting, with(Items.plastanium, 80, WHItems.uranium, 80, WHItems.cobaltNitride, 60));
            health = 1000;
            hasItems = hasPower = hasLiquids = true;
            craftTime = 120;
            itemCapacity = 30;
            liquidCapacity = 120;
            squareSprite = false;
            size = 3;
            consumePower(5);
            consumeLiquid(Liquids.ozone, 15f / 2 / 60f);
            consumeItems(with(WHItems.uranium, 4, Items.silicon, 6));
            outputItem = new ItemStack(WHItems.entanglement, 2);
            drawer = new DrawMulti(new DrawRegion("-bottom"),
                    new DrawLiquidTile(Liquids.ozone, FACTORY_PAD_33) {{
                        drawLiquidLight = true;
                        alpha = 0.8f;
                    }},
                    new DrawParticles() {{
                        particleSize = 5;
                        particles = 15;
                        particleRad = 9f;
                        color = WHItems.entanglement.color.cpy().lerp(Pal.accent, 0.15f);
                    }},
                    new DrawCircles() {{
                        color = WHItems.entanglement.color.cpy();
                        amount = 3;
                        radius = 10;
                        strokeMax = 1.2f;
                    }},
                    new DrawRegion("-mid"),
                    new PhaseWeave() {{
                        color = WHItems.entanglement.color.cpy();
                    }},
                    new DrawMultiWeave() {{
                        glowColor = new Color(1f, 0.4f, 0.4f, 0.4f);
                    }},
                    new DrawDefault());
            craftEffect = WHFx.square(35f, WHItems.entanglement.color.cpy(), 8, 16f, 5f);
        }};

        promethiumRefinery = new GenericCrafter("promethium-refinery") {
            {
                requirements(Category.crafting, with(WHItems.cobalt, 50, WHItems.ceramite, 40, WHItems.armorAlloy, 40));

                health = 1200;
                hasItems = hasPower = hasLiquids = true;
                craftTime = 120;
                itemCapacity = 20;
                liquidCapacity = 120;
                squareSprite = false;
                size = 3;
                consumePower(3);
                consumeItems(with(WHItems.entanglement, 1));
                consumeLiquid(WHLiquids.orePromethium, 20 / 60f);
                outputLiquid = new LiquidStack(WHLiquids.refinePromethium, 31f / 60f);
                drawer = new DrawMulti(
                        new DrawRegion("-bottom"),
                        new DrawLiquidTile(WHLiquids.orePromethium, FACTORY_PAD_33),
                        new DrawLiquidTile(WHLiquids.refinePromethium, FACTORY_PAD_33),
                        new DrawRegion("-mid"),
                        new DrawRegion("-rotator") {{
                            spinSprite = true;
                            rotateSpeed = 1;
                        }},
                        new DrawParticles() {{
                            particleSize = 5;
                            particles = 15;
                            particleRad = 9f;
                            color = WHPal.RefinePromethiumColor.cpy().lerp(Pal.accent, 0.15f);
                        }},
                        new DrawGlowRegion() {{
                            color = Pal.lighterOrange;
                            rotateSpeed = 1f;
                            glowIntensity = 0.5f;
                            alpha = 0.6f;
                        }},
                        new DrawDefault());
                craftEffect = WHFx.square(35f, WHLiquids.refinePromethium.color, 4, 16f, 5f);
            }
        };


        heatSiliconSmelter = new HeatCrafter("heat-silicon-smelter") {{
            requirements(Category.crafting, with(WHItems.armorAlloy, 70, WHItems.combustible, 30, WHItems.cobaltNitride, 90, WHItems.ceramite, 50));
            size = 4;
            health = 2000;
            hasPower = hasItems = true;
            itemCapacity = 60;
            craftTime = 60;
            consumePower(1200 / 60f);
            consumeItems(with(WHItems.combustible, 1, Items.graphite, 5, Items.sand, 12));
            outputItem = new ItemStack(Items.silicon, 18);
            maxEfficiency = 2f;
            heatRequirement = 25;
            drawer = new DrawMulti(new DrawRegion("-bottom"),
                    new DrawCrucibleFlame() {{
                        flameRad = 4.5f;
                        circleSpace = 3;
                        circleStroke = 0.6f;
                        flameRadiusScl = 16;
                        flameRadiusMag = 3;
                        particleLife = 107;
                        particleRad = 16;
                        particleSize = 2.68f;
                        rotateScl = 1.7f;
                    }},
                    new DrawArcSmelt() {{
                        particleLen = 6f;
                        particleRad = 13f;
                        particleStroke = 1.6f;
                        flameRad = 3f;
                        circleSpace = 2.5f;
                    }},
                    new DrawDefault(),
                    new DrawHeatInput());
        }};


        T2WaterPurifier = new GenericCrafter("t2-water-purifier") {
            {
                requirements(Category.crafting, with(Items.carbide, 80, WHItems.armorAlloy, 50, WHItems.manganeseSteel, 40, Items.graphite, 50));
                health = 1400;
                hasItems = hasPower = hasLiquids = true;
                craftTime = 120;
                itemCapacity = 30;
                liquidCapacity = 600;
                size = 4;
                consumePower(15);
                consumeItems(with(Items.plastanium, 2));
                consumeLiquid(WHLiquids.swageWater, 250.001f / 60f);
                outputLiquid = new LiquidStack(Liquids.water, 201 / 60f);
                drawer = new DrawMulti(new DrawRegion("-bottom"),
                        new DrawLiquidTile(WHLiquids.swageWater),
                        new DrawLiquidTile(Liquids.water),
                        new DrawBubbles(WHLiquids.swageWater.color.cpy().lerp(Liquids.water.color.cpy(), 0.3f)) {{
                            sides = 10;
                            recurrence = 3f;
                            spread = 6;
                            radius = 1.5f;
                            amount = 20;
                        }}, new DrawCircles() {{
                    color = WHLiquids.swageWater.color.cpy().lerp(Liquids.water.color.cpy(), 0.3f);
                    amount = 3;
                    strokeMax = 1.5f;
                }}, new DrawCrucibleFlame() {{
                    flameColor = WHLiquids.swageWater.color.cpy().lerp(Liquids.water.color.cpy(), 0.3f);
                    particleRad = 15f;
                }}, new DrawDefault());
                updateEffect = new RadialEffect(Fx.steamCoolSmoke, 4, 90f, 55 / 4f) {{
                    rotationOffset = 45F;
                }};
                updateEffectSpread = 0;
            }
        };

        combustibleSeparator = new GenericCrafter("combustible-separator") {
            {
                requirements(Category.crafting, with(WHItems.molybdenum, 80, WHItems.combustible, 30, WHItems.ceramite, 50, WHItems.armorAlloy, 80));
                health = 2000;
                hasItems = hasPower = hasLiquids = true;
                craftTime = 120;
                itemCapacity = 60;
                liquidCapacity = 60;
                size = 4;
                ignoreLiquidFullness = true;
                consumeLiquid(Liquids.slag, 90 / 60f);
                consumeItems(with(WHItems.cobaltNitride, 2, WHItems.chromium, 4));
                outputItem = new ItemStack(WHItems.combustible, 4);
                drawer = new DrawMulti(new DrawRegion("-bottom"),
                        new DrawLiquidTile(Liquids.slag) {{
                            alpha = 0.2f;
                        }},
                        new DrawCircles() {{
                            color = Pal.slagOrange.cpy().lerp(Pal.accent, 0.5f).lerp(Pal.coalBlack, 0.1f);
                            amount = 3;
                            strokeMax = 1.5f;
                        }},
                        new DrawParticles() {{
                            particleSize = 6;
                            particles = 15;
                            particleRad = 9f;
                            color = Pal.slagOrange.cpy().lerp(Pal.accent, 0.5f).lerp(Pal.coalBlack, 0.1f).a(0.7f);
                        }},
                        new DrawDefault()
                );

                craftEffect = WHFx.square(20, WHItems.combustible.color, 3, 20, 3f);
            }
        };

        crystalEngraver = new GenericCrafter("crystal-engraver") {
            {
                requirements(Category.crafting, with(WHItems.cobaltNitride, 50, WHItems.molybdenum, 70, WHItems.ceramite, 70));

                health = 900;
                hasItems = hasPower = true;
                craftTime = 120;
                itemCapacity = 12;
                liquidCapacity = 120;
                size = 3;
                consumePower(5);
                consumeItems(with(WHItems.molybdenum, 4, Items.metaglass, 4, WHItems.combustible, 1));
                outputItem = new ItemStack(WHItems.resonantCrystal, 3);
                drawer = new DrawMulti(
                        new DrawRegion("-bottom"),
                        new EngraverDraw() {{
                            rotate = true;
                        }}, new DrawArcSmelt(), new DrawDefault(),
                        new EngraverDraw() {{
                            backLength = 2f;
                            frontLength = 1.5f;
                            width = 5.3f;
                            time = 120;
                            lengthMag = 0.6f;
                        }});
                craftEffect = WHFx.square(35f, WHItems.resonantCrystal.color, 4, 16f, 3f);
            }
        };

        pressureReactionChamber = new GenericCrafter("pressure-reaction-chamber") {
            {
                requirements(Category.crafting, with(WHItems.cobaltNitride, 50, WHItems.armorAlloy, 90, WHItems.entanglement, 30));

                health = 900;
                hasItems = hasPower = true;
                squareSprite = false;
                craftTime = 120;
                itemCapacity = 12;
                liquidCapacity = 120;
                size = 3;
                consumePower(5);
                consumeLiquids(LiquidStack.with(Liquids.nitrogen, 10 / 60f));
                consumeItems(with(WHItems.combustible, 2, WHItems.resonantCrystal, 2));
                outputItem = new ItemStack(WHItems.culverCrystal, 1);
                drawer = new DrawMulti(
                        new DrawRegion("-bottom"),
                        new DrawParticles() {{
                            particleSize = 6;
                            particles = 15;
                            particleRad = 9f;
                            color = WHItems.culverCrystal.color.cpy().a(0.6f);
                        }},
                        new DrawArcs() {{
                            flameRad = 2f;
                            circleSpace = 3f;
                            circleStroke = 2f;
                            arcRad = 8;
                            arcPoints = 5;
                            arcs = 10;
                            flameColor = midColor = WHItems.culverCrystal.color.cpy().a(0.6f);
                        }},
                        new DrawArcSmelt() {{
                            drawCenter = false;
                            flameColor = midColor = WHItems.culverCrystal.color.cpy().a(0.6f);
                        }},
                        new DrawLiquidTile(Liquids.nitrogen, 48 / 4f),
                        new DrawDefault());
                craftEffect = new MultiEffect(WHFx.square(35f, WHItems.culverCrystal.color, 4, 16f, 3f),
                        WHFx.diffuse(60, WHItems.culverCrystal.color, 3));
            }
        };

        moSurgeSmelter = new GenericCrafter("mo-surge-smelter") {
            {
                requirements(Category.crafting, with(Items.carbide, 60, WHItems.entanglement, 40, WHItems.armorAlloy, 50, WHItems.manganeseSteel, 70));
                health = 900;
                hasItems = hasPower = hasLiquids = true;
                craftTime = 120;
                itemCapacity = 20;
                liquidCapacity = 80f;
                size = 3;
                consumePower(3);
                consumeItems(with(WHItems.molybdenum, 2, WHItems.armorAlloy, 2));
                consumeLiquid(Liquids.slag, 20 / 60f);
                /* heatOutput = 2;*/
                outputItem = new ItemStack(WHItems.molybdenumAlloy, 2);

                PartProgress pg = PartProgress.reload.inv();
                PartProgress pg0 = pg.compress(0f, 0.25f);
                PartProgress pg1 = pg.compress(0f, 0.5f);
                PartProgress pg2 = pg.compress(0.5f, 0.8f);
                PartProgress pg3 = pg.compress(0.8f, 1f);

                drawer = new DrawMulti(new DrawRegion("-bottom"),
                        new DrawLiquidTile(Liquids.slag), new DrawCircles() {{
                    color = Pal.lighterOrange.cpy().a(0.4f);
                    strokeMax = 2.5f;
                    radius = 10f;
                    amount = 3;
                }}, new DrawRegion("-rotator", -2) {{
                    spinSprite = true;
                }},
                        new DrawRegion("-mid"), new WHBlockParts() {
                    {
                        parts.addAll(
                                new RegionPart("-item1") {
                                    {
                                        x = -25 / 4f;
                                        y = -25 / 4f;
                                        color = new Color(1f, 1f, 1f, 0f);
                                        colorTo = Color.white;
                                        moves.addAll(new PartMove(pg0, 25 / 4f, 25 / 4f, 0));
                                        progress = pg0.apply(pg2.curve(Interp.pow5In).inv(), (t, ot) -> t * ot);
                                    }
                                },
                                new RegionPart("-item2") {
                                    {
                                        x = 30 / 4f;
                                        y = 29 / 4f;
                                        color = new Color(1f, 1f, 1f, 0f);
                                        colorTo = Color.white;
                                        moves.addAll(new PartMove(pg1, -30 / 4f, -29 / 4f, 0));
                                        progress = pg1.apply(pg2.curve(Interp.pow5In).inv(), (t, ot) -> t * ot);
                                    }
                                },
                                new RegionPart("-cap-l") {{
                                    x = -17 / 4f;
                                    moveX = 17 / 4f;
                                    progress = pg2.curve(Interp.pow2In);
                                    moves.addAll(new PartMove(pg3, -17 / 4f, 0, 0));
                                }},
                                new RegionPart("-cap-r") {{
                                    x = 17 / 4f;
                                    moveX = -17 / 4f;
                                    progress = pg2.curve(Interp.pow2In);
                                    moves.addAll(new PartMove(pg3, 17 / 4f, 0, 0));
                                }},
                                new EffectSpawnerPart() {{
                                    x = -16 / 4f;
                                    progress = pg2;
                                    rotation = -90;
                                    effectColor = Pal.bulletYellowBack;
                                    effect = Fx.disperseTrail;
                                }},
                                new EffectSpawnerPart() {{
                                    x = 16 / 4f;
                                    progress = pg2;
                                    rotation = 90;
                                    effectColor = Pal.bulletYellowBack;
                                    effect = Fx.disperseTrail;
                                }});
                    }
                }, new DrawDefault());
                craftEffect = new RadialEffect(Fx.surgeCruciSmoke, 4, 90f, 7f);
            }
        };

        largeArmorSmelter = new GenericCrafter("large-armor-smelter") {{
            requirements(Category.crafting, with(WHItems.armorAlloy, 120, WHItems.resonantCrystal, 50, WHItems.molybdenum, 180, WHItems.ceramite, 60));

            size = 4;
            craftTime = 120f;
            health = 1200;
            hasItems = hasPower = hasLiquids = true;
            liquidCapacity = 50;
            itemCapacity = 75;
            consumePower(8f);
            consumeItems(with(WHItems.chromium, 10, Items.carbide, 4, WHItems.manganeseSteel, 4));
            outputItem = new ItemStack(WHItems.armorAlloy, 6);
            drawer = new DrawMulti(new DrawDefault(),
                    new DrawFlame(Color.valueOf("FFDEB5FF")) {{
                        flameRadius = flameRadiusIn = flameRadiusMag = 0;
                    }}
           /* new DrawGlowRegion(){{
                color = Color.valueOf("FFDEB5FF");
                layer = Layer.effect;
                glowIntensity = 0.7f;
            }}*/);
            updateEffect = WHFx.hexagonSpread(Items.surgeAlloy.color, 10f, 20f);
            craftEffect = WHFx.hexagonSmoke(30f, Items.surgeAlloy.color, 1.2f, 10, 20f);
        }};

        sealedPromethiumMill = new GenericCrafter("sealed-promethium-mill") {{

            requirements(Category.crafting, with(Items.carbide, 90, WHItems.ceramite, 100, WHItems.entanglement, 40, WHItems.armorAlloy, 30));

            health = 2000;
            hasItems = hasPower = hasLiquids = true;
            craftTime = 120;
            itemCapacity = 15;
            liquidCapacity = 120;
            size = 4;
            consumePower(15);
            consumeLiquid(WHLiquids.refinePromethium, 10f / 60f);
            consumeItems(with(WHItems.entanglement, 1, WHItems.ceramite, 2, WHItems.combustible, 2));
            outputItems = with(WHItems.sealedPromethium, 3);
            drawer = new DrawMulti(new DrawRegion("-bottom"),
                    new DrawLiquidTile(WHLiquids.refinePromethium) {{
                        alpha = 0.5f;
                    }},
                    new SealedPromethiumMillDrawer(),
                    new DrawRegion("-mid"),
                    new DrawArcs() {{
                        flameRad = 2f;
                        midColor = flameColor = Pal.sapBullet;
                        arcs = 8;
                        arcPoints = 6;
                        arcRange = size * 1.8f;
                        arcLife = 60f;
                    }},
                    new DrawDefault(),
                    new DrawArcSmelt() {{
                        drawCenter = false;
                        midColor = flameColor = Pal.sapBullet;
                        particleRad = 40f;
                        particleLen = 7f;
                        particleLife = 60f;
                    }}
           /* new DrawGlowRegion(Layer.blockAdditive + 0.1f){{
                color = Pal.sapBullet;
                glowIntensity = 1f;
                glowScale = 6f;
            }}*/
            );
            craftEffect = new MultiEffect(new WrapEffect(WHFx.circleOut(40, 40f, 5), Pal.sapBullet),
                    new WrapEffect(WHFx.circleOut(30, 40f, 5), Pal.sapBullet).startDelay(40));

            destroyBullet = WHBullets.sealedPromethiumMillBreak;
        }};

        laserEngraver = new HeatCrafter("laser-engraver") {
            {
                requirements(Category.crafting, with(WHItems.entanglement, 50, WHItems.resonantCrystal, 70, WHItems.molybdenumAlloy, 50));

                health = 2500;
                hasItems = hasPower = hasLiquids = true;
                craftTime = 120;
                itemCapacity = 20;
                liquidCapacity = 120;
                size = 4;
                consumePower(5);
                consumeItems(with(WHItems.resonantCrystal, 3, WHItems.molybdenumAlloy, 2));
                consumeLiquid(WHLiquids.refinePromethium, 10 / 60f);
                outputItem = new ItemStack(WHItems.protocolChip, 3);
                /*heatOutput = 4;*/
                heatRequirement = 12;
                maxEfficiency = 2;
                drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawCircles() {{
                    color = Pal.accent;
                    radius = 15f;
                    timeScl = 300f;
                    amount = 2;
                }}, new DrawArcs() {{
                    drawCenter = false;
                    flameColor = Pal.accent;
                    arcRad = 16f;
                    arcLife = 70f;
                }},
                        new DrawArcSmelt() {{
                            flameRad = 3.2f;
                            particleRad = 15f;
                            particleLen = 3.5f;
                        }}, new DrawDefault(),
                        new DrawHeatInput()
                        /* new DrawHeatOutput()*/);

                craftEffect = new MultiEffect(WHFx.square(35f, Liquids.slag.color, 8, 32, 4f),
                        WHFx.diffuse(60f, Liquids.slag.color, size));
            }
        };

        ceramiteRefinery = new HeatCrafter("ceramite-refinery") {
            {
                Color color = WHPal.RefineCeramiteColor;
                requirements(Category.crafting, with(WHItems.molybdenumAlloy, 80, WHItems.entanglement, 50, WHItems.ceramite, 50));
                health = 1500;
                hasItems = hasPower = hasLiquids = true;
                craftTime = 120;
                itemCapacity = 30;
                size = 3;

                heatRequirement = 8;
                maxEfficiency = 1;
                //wasteHeatOutput = 9f;
                consumePower(6);
                consumeItems(with(WHItems.molybdenumAlloy, 2, WHItems.ceramite, 3));
                consumeLiquid(WHLiquids.refinePromethium, 10 / 60f);
                outputItem = new ItemStack(WHItems.refineCeramite, 3);
                drawer = new DrawMulti(new DrawDefault(), new DrawHeatInput(), new DrawFlame(color), new DrawGlowRegion() {{
                    color = Liquids.slag.color;
                    glowScale = 12f;
                }});
                craftEffect = new RadialEffect(Fx.surgeCruciSmoke, 4, 90f, 32 / 4f) {{
                    rotationOffset = 45F;
                }};
            }
        };

        slagfurnace = new Separator("slag-furnace") {{

            requirements(Category.crafting, with(WHItems.manganeseSteel, 400, WHItems.resonantCrystal, 100, WHItems.protocolChip, 100, WHItems.refineCeramite, 100));
            size = 3;
            health = 850;
            hasPower = hasLiquids = hasItems = true;
            craftTime = 90;
            liquidCapacity = 300;
            itemCapacity = 30;
            consumePower(15f);
            consumeLiquid(Liquids.slag, 120 / 60f);
            results = with(
                    WHItems.ceramite, 2,
                    WHItems.refineCeramite, 1,
                    WHItems.armorAlloy, 2,
                    WHItems.cobaltNitride, 1,
                    WHItems.manganeseSteel, 4
            );
            drawer = new DrawMulti(new DrawRegion("-bottom"),
                    new DrawLiquidTile(Liquids.slag),
                    new DrawDefault(),
                    new DrawFlame(Color.valueOf("FF8C7AFF")));
            ambientSound = loopPulse;
            ambientSoundVolume = 0.3f;

        }};

        ADMill = new HeatProducer("admantium-mill") {
            {
                requirements(Category.crafting, with(WHItems.molybdenumAlloy, 50, WHItems.protocolChip, 50, WHItems.refineCeramite, 30));

                hasItems = true;
                health = 600;
                size = 3;
                hasPower = true;
                hasLiquids = true;
                liquidCapacity = 40;
                itemCapacity = 20;
                craftTime = 180;

                heatOutput = 3f;
                consumePower(6f);
                consumeItems(with(WHItems.vibranium, 6, WHItems.refineCeramite, 3));
                consumeLiquid(WHLiquids.liquidNitrogen, 0.3f);
                outputItem = new ItemStack(WHItems.adamantium, 2);
                drawer = new DrawMulti(new DrawDefault(), new DrawHeatOutput(), new DrawFlame(Color.valueOf("FFEA96FF")), new AdmantiumMillDrawer(Items.surgeAlloy.color.cpy(), 7.5f));
                craftEffect = WHFx.hexagonSmoke(45, Items.surgeAlloy.color.cpy(), 1f, 7.5f, 20f);
            }
        };

        combustionHeater = new FlammabilityHeatProducer("combustion-heater") {
            {
                requirements(Category.crafting, with(WHItems.manganese, 60, Items.silicon, 40));
                size = 2;
                craftTime = 90;
                health = 200;
                hasItems = true;
                itemCapacity = 20;
                consume(new ConsumeItemFlammable(0.9f));
                heatOutput = 1.5f;
                drawer = new DrawMulti(new DrawDefault(),
                        new DrawHeatOutput(),
                        new DrawHeatInput() {{
                            suffix = "-heat";
                        }});
                drawer = new DrawMulti(new DrawDefault(),
                        new DrawHeatOutput(),
                        new DrawHeatInput() {{
                            suffix = "-heat";
                        }});
                ambientSound = loopHum;
                ambientSoundVolume = 0.002f;
            }
        };

        slagHeatMaker = new HeatProducer("slag-heat-maker") {{
            requirements(Category.crafting, with(WHItems.chromium, 30, Items.graphite, 50, WHItems.manganeseSteel, 30, WHItems.cobaltNitride, 30));

            size = 3;
            itemCapacity = 0;
            liquidCapacity = 300;
            rotateDraw = false;
            regionRotated1 = 1;
            ambientSound = loopHum;
            drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawLiquidTile(Liquids.slag), new DrawDefault(), new DrawHeatOutput());
            consumeLiquid(Liquids.slag, 45 / 60f);
            heatOutput = 6;
        }};

        decayHeater = new HeatProducerReactor("decay-heater") {
            {
                requirements(Category.crafting, with(WHItems.armorAlloy, 50, WHItems.ceramite, 50, WHItems.uranium, 50, WHItems.cobaltNitride, 50));
                size = 3;
                itemDuration = 240f;
                health = 2500;
                hasItems = true;
                liquidCapacity = 120;
                itemCapacity = 10;
                workHeatOutput = 15;
                scaleHeatWithFuel = false;
                heating = 0.02f;
                coolantPower = heating / (10 / 60f);
                consumeItem(WHItems.uranium, 2);
                fuelItem = WHItems.uranium;
                consumeLiquid(Liquids.water, 10 / 60f).update(false);
                drawer = new DrawMulti(
                        new DrawRegion("-bottom"),
                        new DrawCrucibleFlame(),
                        new DrawDefault(),
                        new DrawHeatOutput());
                ambientSound = loopSmelter;
                ambientSoundVolume = 0.002f;
            }
        };


        promethiumHeater = new HeatProducer("promethium-heater") {{
            requirements(Category.crafting, with(WHItems.molybdenumAlloy, 100, WHItems.culverCrystal, 50, WHItems.cobaltNitride, 50));

            size = 3;
            craftTime = 240;
            health = 1000;
            hasItems = false;
            hasLiquids = hasPower = true;
            liquidCapacity = 80;
            consumePower(800 / 60f);
            consumeItems(with(WHItems.combustible, 1));
            consumeLiquid(WHLiquids.refinePromethium, 30 / 60f);
            heatOutput = 80;
            drawer = new DrawMulti(new DrawRegion("-bottom"),
                    new DrawLiquidTile(WHLiquids.refinePromethium),
                    new DrawDefault(),
                    new DrawHeatOutput(),
                    new DrawHeatInput() {{
                        suffix = "-heat";
                    }});
            ambientSound = loopHum;
            ambientSoundVolume = 0.002f;
        }};

        heatBelt = new HeatBelt("Heat-Belt") {
            {
                requirements(Category.distribution, with(WHItems.cobalt, 2, Items.graphite, 3, WHItems.manganeseSteel, 2));
                rotate = true;
                hasPower = false;
                group = BlockGroup.heat;
                size = 1;
                regionRotated1 = 1;
            }
        };

        smallHeatRouter = new ConfigurableHeatRouter("small-heat-router") {
            {

                requirements(Category.distribution, with(WHItems.manganese, 15, WHItems.cobalt, 10, Items.graphite, 15));

                group = BlockGroup.heat;
                size = 1;
                drawer = new DrawMulti(new DrawDefault(), new DrawHeatOutput(-1, false),
                        new DrawHeatOutput(), new DrawHeatOutput(1, false), new DrawHeatInput("-heat"));
                regionRotated1 = 1;
                splitHeat = true;
            }

        };

        heatBridge = new HeatDirectionBridge("heat-bridge") {

            {
                requirements(Category.distribution, with(WHItems.cobaltNitride, 3, WHItems.manganeseSteel, 5, Items.graphite, 30));
                size = 1;
                range = 4;
                health = 100;
                lost = 0.02f;
                hasPower = false;
                regionRotated1 = 1;
                pulse = true;
            }
        };

        T2heatBridge = new HeatDirectionBridge("t2-heat-bridge") {
            {
                requirements(Category.distribution, with(WHItems.resonantCrystal, 10, WHItems.armorAlloy, 15, WHItems.manganeseSteel, 10));
                size = 1;
                range = 10;
                health = 200;
                lost = 0.01f;
                regionRotated1 = 1;
                consumePower(1f);
                hasPower = true;
                pulse = true;
            }
        };

       /* tungstenConverter = new HeatCrafter("tungsten-converter"){{
            requirements(Category.crafting, with(WHItems.manganeseSteel, 50, Items.plastanium, 60, Items.phaseFabric, 20));

            size = 2;
            craftTime = 60f;
            health = 400;
            hasPower = hasItems = true;
            itemCapacity = 20;
            consumePower(2f);
            consumeItem(Items.thorium, 2);
            outputItem = new ItemStack(Items.tungsten, 2);
            drawer = new DrawMulti(new DrawDefault(),
            new DrawGlowRegion(){{
                alpha = 0.7f;
                color = Color.valueOf("F89661FF");
                glowIntensity = 0.3f;
                glowScale = 6f;
                rotateSpeed = 1.5f;

            }},
            new DrawHeatInput());
            heatRequirement = 8f;
            maxEfficiency = 2f;
            ambientSound = loopSmelter;
            updateEffect = WHFx.square(20f, Items.tungsten.color, 4, 12, 5);
        }};

        molybdenumConverter = new GenericCrafter("molybdenum-converter"){{
            requirements(Category.crafting, with(WHItems.ceramite, 20, Items.carbide, 40, Items.phaseFabric, 50));

            size = 2;
            craftTime = 60f;
            health = 600;
            hasPower = hasItems = true;
            itemCapacity = 20;
            consumePower(4f);
            consumeItem(Items.plastanium, 1);
            outputItem = new ItemStack(WHItems.molybdenum, 2);
            drawer = new DrawMulti(new DrawDefault(),
            new DrawGlowRegion(){{
                alpha = 0.7f;
                color = Color.valueOf("F89661FF");
                glowIntensity = 0.3f;
                glowScale = 6f;
                rotateSpeed = 1.5f;

            }});
            ambientSound = loopSmelter;
            updateEffect = WHFx.square(20f, WHItems.molybdenum.color, 4, 12, 5);
        }};

        vibraniumConverter = new HeatCrafter("vibranium-converter"){{
            requirements(Category.crafting, with(WHItems.molybdenumAlloy, 20, Items.carbide, 40, Items.phaseFabric, 90));

            size = 2;
            craftTime = 60f;
            health = 800;
            hasPower = hasItems = true;
            itemCapacity = 20;
            consumePower(4f);
            consumeItem(Items.carbide, 3);
            outputItem = new ItemStack(WHItems.vibranium, 1);
            drawer = new DrawMulti(new DrawDefault(),
            new DrawGlowRegion(){{
                alpha = 0.7f;
                color = Color.valueOf("F89661FF");
                glowIntensity = 0.3f;
                glowScale = 6f;
                rotateSpeed = 1.5f;

            }}, new DrawHeatInput());
            heatRequirement = 15f;
            maxEfficiency = 2f;
            ambientSound = loopSmelter;
            updateEffect = WHFx.square(20f, WHItems.vibranium.color, 4, 12, 5);
        }};*/


        T2ceramiteSteelFoundry = new HeatProducer("t2-ceramite-steel-foundry") {
            {
                requirements(Category.crafting, with(WHItems.molybdenumAlloy, 50, WHItems.cobaltNitride, 50, WHItems.resonantCrystal, 50));
                health = 300;
                hasItems = hasPower = true;
                craftTime = 60;
                itemCapacity = 40;
                size = 4;
                consumePower(5);
                consumeItems(with(Items.carbide, 3, Items.plastanium, 5));
                consumeLiquid(Liquids.slag, 30 / 60f);
                outputItem = new ItemStack(WHItems.ceramite, 8);
                heatOutput = 5;
                drawer = new DrawMulti(new DrawRegion("-bottom"),
                        new DrawLiquidTile(Liquids.slag) {{
                            alpha = 0.4f;
                        }},
                        new DrawRegion("-rotator", -4) {{
                            spinSprite = true;
                        }},
                        new DrawRegion("-rotator", 4) {{
                            spinSprite = true;
                        }},
                        new DrawRegion("-mid"), new DrawCrucibleFlame(),
                        new DrawDefault(), new DrawHeatOutput());
                updateEffect = new MultiEffect(WHFx.square(35f, CeramiteColor, 4, 16f, 4f));
                craftEffect = new MultiEffect(
                        new RadialEffect(Fx.surgeCruciSmoke, 4, 90, 7),
                        new RadialEffect(Fx.surgeCruciSmoke, 4, 90, 13f) {{
                            rotationOffset = 45f;
                        }});
            }
        };


        //Drill
        electronicPneumaticDrill = new Drill("electric-drill") {{
            requirements(Category.production, with(WHItems.manganese, 20));
            tier = 3;
            drillTime = 180;
            size = 2;
            liquidCapacity = 30f;
            consumePower(0.5f);

            consumeLiquid(WHLiquids.swageWater, 5 / 60f).boost();
        }};
        MechanicalQuarry = new Quarry("mechanical-quarry") {{

            requirements(Category.production, with(Items.graphite, 50, WHItems.manganeseSteel, 30, Items.silicon, 60));

            health = 300;
            size = 3;
            regionRotated1 = 1;
            itemCapacity = 100;
            acceptsItems = true;

            areaSize = 11;
            liquidBoostIntensity = 1.5f;
            mineTime = 470;

            tier = 5;
            drillMultipliers.put(Items.coal, 2);

            drawDrill = true;
            deploySpeed = 0.015f;
            deployInterp = new Interp.PowOut(4);
            deployInterpInverse = new Interp.PowIn(4);
            drillMoveSpeed = 0.07f;
            consumePower(120 / 60f);
            consumeLiquid(WHLiquids.swageWater, 10 / 60f).boost();

        }};

        sandExcavator = new Drill("sand-excavator") {
            {
                requirements(Category.production, with(WHItems.chromium, 50, Items.plastanium, 40, WHItems.cobaltNitride, 15));
                drillTime = 45 * 2f;
                hardnessDrillMultiplier = 60;
                size = 3;
                hasPower = true;
                squareSprite = false;

                tier = 2;
                updateEffect = Fx.pulverizeRed;
                updateEffectChance = 0.03f;
                drillEffect = Fx.mineHuge;
                rotateSpeed = 5f;
                warmupSpeed = 0.007f;
                liquidCapacity = 60;
                itemCapacity = 100;

                liquidBoostIntensity = 1.41421356f; // sqrt(2)

                float mult = (drillTime + 60) / drillTime;
                drillMultipliers.put(WHItems.oreSand, mult);
                drillMultipliers.put(Items.coal, mult * 0.9f);
                drillMultipliers.put(Items.graphite, mult * 0.8f);
                drillMultipliers.put(WHItems.manganese, mult * 0.5f);

                consumePower(2f);
                consume(new ConsumeAnyLiquid(
                        LiquidStack.with(WHLiquids.swageWater, 30f / 60f, Liquids.water, 15f / 60f)
                )).boost();
            }

            @Override
            public void setStats() {
                super.setStats();
                if (liquidBoostIntensity == 1f) return;

                ConsumeLiquidBase consBase = findConsumer(f -> f instanceof ConsumeLiquidBase && f.booster);
                if (consBase == null) return;

                stats.remove(Stat.booster);
                String speedText = "{0}" + StatUnit.timesSpeed.localized();
                float boost = liquidBoostIntensity * liquidBoostIntensity;

                if (consBase instanceof ConsumeAnyLiquid any) {
                    for (LiquidStack stack : any.stacks) {
                        Liquid liquid = stack.liquid;
                        stats.add(Stat.booster,
                                StatValues.speedBoosters(speedText, stack.amount, boost, false, liq -> liq == liquid)
                        );
                    }
                } else {
                    stats.add(Stat.booster,
                            StatValues.speedBoosters(speedText, consBase.amount, boost, false, consBase::consumes)
                    );
                }
            }

          /*  @Override
            public float getDrillTime(Item item) {
                return (drillTime + hardnessDrillMultiplier * Math.max(item.hardness - 1, 0)) / drillMultipliers.get(item, 1f);
            }*/
        };

        lavaDrill = new Drill("lava-drill") {{
            requirements(Category.production, with(WHItems.manganeseSteel, 50, Items.carbide, 50, WHItems.cobaltNitride, 25));
            drillTime = 280;
            size = 4;
            drawRim = true;
            heatColor = Color.valueOf("ff5512").a(0.5f);
            hasPower = true;
            squareSprite = false;
            tier = 6;
            updateEffect = Fx.pulverizeRed;
            updateEffectChance = 0.03f;
            drillEffect = Fx.mineHuge;
            rotateSpeed = 6f;
            warmupSpeed = 0.01f;
            liquidCapacity = 60;
            itemCapacity = 50;

            liquidBoostIntensity = 2;

            drillMultipliers.put(WHItems.oreSand, 2);
            drillMultipliers.put(Items.coal, 2);
            drillMultipliers.put(WHItems.cobalt, 1.4f);
            drillMultipliers.put(WHItems.chromium, 1.5f);
            drillMultipliers.put(WHItems.manganese, 1.6f);

            consumePower(3f);
            consumeLiquid(Liquids.slag, 10 / 60f).boost();
        }};

        heavyCuttingDrill = new BurstDrill("heavy-cutting-drill") {
            {
                requirements(Category.production, with(Items.plastanium, 100, Items.silicon, 100, WHItems.manganeseSteel, 100, WHItems.armorAlloy, 40, WHItems.cobaltNitride, 40));

                health = 2900;
                size = 4;
                tier = 7;
                arrowOffset = 0;
                arrowSpacing = 13 / 4f;
                arrows = 2;
                itemCapacity = 100;
                liquidCapacity = 50;
                glowColor = Color.valueOf("FEE984FF");
                fogRadius = 1;
                squareSprite = false;
                drawRim = true;
                hasItems = hasPower = hasLiquids = true;
                consumePower(5);
                consumeLiquid(Liquids.water, 15 / 60f);

                drillMultipliers.put(WHItems.cobalt, 1.5f);
                drillMultipliers.put(WHItems.chromium, 2);
                drillMultipliers.put(WHItems.manganese, 2.5f);

                drillTime = 100;
                drillEffect = new MultiEffect(Fx.mineImpact, Fx.drillSteam, Fx.mineImpactWave.wrap(Pal.redLight, 40f));
            }
        };


        SpecialCuttingDrill = new SpecialDrill("heavy-steel-laser-drill") {
            {
                requirements(Category.production, with(WHItems.molybdenumAlloy, 50, WHItems.protocolChip, 50, WHItems.entanglement, 40));

                health = 3200;
                drillTime = 40;
                size = 4;
                tier = 10;
                itemCapacity = 120;
                liquidCapacity = 80;
                mineOffset = -2;
                mineSize = 6;
                fogRadius = 2;
                drawRim = true;
                hasItems = hasPower = hasLiquids = true;
                liquidBoostIntensity = 2f;
                consumePower(7);
                consumeLiquid(Liquids.cryofluid, 15 / 60f);
                allowedItems = SeqF.with(
                        WHItems.uranium, Items.tungsten, WHItems.molybdenum);

                drillEffect = new MultiEffect(Fx.drillSteam);
                updateEffect = new Effect(180, 100, e -> {
                    float fadeTime = 60f;
                    float fout = Mathf.clamp(e.time > e.lifetime - fadeTime ?
                            1f - (e.time - (e.lifetime - fadeTime)) / fadeTime : 1f, 0, 1);
                    float fade = Interp.pow2Out.apply(fout) * e.fin(Interp.pow5In);
                    Draw.color(WHPal.SkyBlue.cpy());
                    Lines.stroke(fade * 10.0F);
                    Lines.square(e.x, e.y, 32 * e.fin(Interp.pow5In), 90f);
                });
            }
        };

        highEnergyDrill = new BurstDrill("high-energy-drill") {
            {
                requirements(Category.production, with(WHItems.armorAlloy, 100, WHItems.culverCrystal, 50, WHItems.protocolChip, 90, WHItems.resonantCrystal, 100, WHItems.refineCeramite, 90));

                health = 4000;
                size = 5;
                tier = 114514;
                arrowOffset = 2;
                arrowSpacing = 13 / 4f;
                arrows = 2;
                itemCapacity = 120;
                liquidCapacity = 80;
                glowColor = Items.surgeAlloy.color;
                fogRadius = 2;
                drawRim = true;
                squareSprite = false;
                hasItems = hasPower = hasLiquids = true;
                consumePower(15);
                consumeLiquid(Liquids.cryofluid, 0.3f);

                drillTime = 45;
                drillEffect = new MultiEffect(Fx.mineImpact, Fx.drillSteam,
                        new WrapEffect(Fx.dynamicSpikes, Items.surgeAlloy.color, 30f),
                        new WrapEffect(Fx.mineImpactWave, Items.surgeAlloy.color, 45f));

            }
        };

        basicExtractor = new Fracker("basic-extractor") {
            {
                requirements(Category.production, with(WHItems.manganese, 30, WHItems.cobaltNitride, 50, WHItems.manganeseSteel, 50));
                health = 400;
                size = 2;
                hasPower = true;
                hasLiquids = true;
                liquidCapacity = 50;
                pumpAmount = 15 / 60f;
                rotateSpeed = 1.5f;
                result = WHLiquids.swageWater;
                attribute = Attribute.water;

                consumePower(120 / 60f);
            }
        };

        heavyExtractor = new EnhancedWaterExtractor("heavy-extractor") {
            {
                requirements(Category.production, with(WHItems.ceramite, 50, Items.silicon, 80, WHItems.cobaltNitride, 50, WHItems.resonantCrystal, 50));
                health = 1200;
                size = 3;
                hasPower = true;
                hasLiquids = true;
                liquidCapacity = 120;
                itemCapacity = 10;
                pumpAmount = 30 / 60f;
                rotateSpeed = 1.3f;
                result = Liquids.water;
                attribute = Attribute.water;

                extractorItem = Items.graphite;
                itemUseTime = 120;
                consumeItems(with(Items.graphite, 1)).boost();
                consumePower(1000 / 60f);
            }
        };

        strengthenOilExtractor = new Fracker("strengthen-oil-extractor") {
            {
                requirements(Category.production, with(WHItems.manganese, 60, Items.silicon, 120, Items.plastanium, 50, WHItems.manganeseSteel, 50));
                health = 900;
                size = 3;
                hasItems = floating = hasPower = hasLiquids = true;
                itemCapacity = 15;
                liquidCapacity = 60;
                pumpAmount = 20 / 60f;
                rotateSpeed = 1.3f;
                result = Liquids.oil;
                baseEfficiency = 0.5f;
                attribute = Attribute.oil;
                itemUseTime = 120;
                consumeLiquid(WHLiquids.swageWater, 15 / 60f);
                consumePower(3);
            }
        };

        promethiumExtractor = new Fracker("promethium-extractor") {
            {
                requirements(Category.production, with(WHItems.armorAlloy, 30, Items.graphite, 120, WHItems.cobaltNitride, 30, WHItems.manganeseSteel, 40));

                health = 550;
                size = 3;
                hasPower = true;
                liquidCapacity = 60;
                pumpAmount = 20 / 60f;
                rotateSpeed = 1.3f;
                result = WHLiquids.orePromethium;
                /*  attribute = Attribute.oil;*/
                baseEfficiency = 0.5f;
                attribute = WHBlocksEnvironment.hasPromethium;
                consumePower(4);
                itemUseTime = 300;
                consumeItems(new ItemStack(WHItems.combustible, 1));
                consumeLiquid(WHLiquids.swageWater, 30 / 60f);
                updateEffect = Fx.pulverize;
                updateEffectChance = 0.05f;
            }
        };

        integratedCompressor = new AttributeCrafter("integrated-compressor") {
            {
                requirements(Category.production, with(WHItems.cobaltNitride, 50, WHItems.ceramite, 50, WHItems.armorAlloy, 30));
                hasItems = hasPower = hasLiquids = true;
                craftTime = 60;
                itemCapacity = 64;
                liquidCapacity = 100;
                size = 3;
                consumePower(7);
                envRequired |= Env.groundOil;
                attribute = Attribute.oil;
                baseEfficiency = 0f;
                consumeLiquid(Liquids.water, 20 / 60f);
                maxBoost = 2;
                boostScale = 1 / 9f;
                outputItem = new ItemStack(Items.graphite, 3);

                drawer = new DrawMulti(new DrawDefault(),
                        new DrawLiquidTile(Liquids.water) {{
                            alpha = 0.2f;
                        }},
                        new DrawBlurSpin("-rotator", 6f) {{
                            blurThresh = 0.01f;
                        }},
                        new DrawRegion("-rotator2", -3) {{
                            spinSprite = true;
                        }},
                        new DrawRegion("-top")
                );
                updateEffect = Fx.pulverizeMedium;
                craftEffect = WHFx.square(60, Pal.slagOrange, 4, 20, 4);
            }
        };

        slagExtractor = new AttributeCrafter("slag-extractor") {
            {
                requirements(Category.production, with(WHItems.chromium, 70, WHItems.cobaltNitride, 60, Items.silicon, 100, WHItems.manganeseSteel, 50));
                size = 3;
                hasItems = hasPower = hasLiquids = true;
                liquidCapacity = 180;
                updateEffect = Fx.redgeneratespark;
                drawer =
                        new DrawMulti(new DrawRegion("-bottom"),
                                new DrawLiquidTile(Liquids.slag),
                                new DrawDefault(),
                                new DrawRegion("-rotator", 8.6f, true),
                                new DrawRegion("-light"),
                                new DrawRegion("-top"));

                craftTime = 120f;
                outputLiquid = new LiquidStack(Liquids.slag, 90 / 60f);

                consumePower(10);
                consumeItems(with(Items.tungsten, 2));

                baseEfficiency = 0.1f;
                maxBoost = 6;
                boostScale = 0.25f;
                attribute = Attribute.heat;
            }
        };

        //liquid
        lightConduit = new TubeConduit("light-conduit") {
            {
                requirements(Category.liquid, with(Items.metaglass, 2, WHItems.manganese, 3));
                liquidCapacity = 40f;
                liquidPressure = 2.5f;
                drawArrow = true;
            }
        };

        steelConduit = new TubeConduit("steel-conduit") {
            {
                requirements(Category.liquid, with(Items.metaglass, 3, WHItems.manganeseSteel, 1, WHItems.ceramite, 1));
                health = 600;
                armor = 5;
                liquidCapacity = 80f;
                liquidPressure = 3f;
                drawCover = true;
            }
        };

        armorFluidRouter = new LiquidRouter("armor-fluid-router") {{
            requirements(Category.liquid, with(WHItems.chromium, 4, Items.metaglass, 3, WHItems.manganeseSteel, 2));
            liquidCapacity = 150f;
            liquidPadding = 3f / 4f;
            underBullets = true;
            solid = false;
            health = 300;
            armor = 5;

            explosivenessScale = flammabilityScale = 40f / liquidCapacity;
        }};

        armorFluidJunction = new LiquidJunction("armor-fluid-junction") {{
            requirements(Category.liquid, with(WHItems.chromium, 4, Items.metaglass, 4, WHItems.manganeseSteel, 4));
            buildCostMultiplier = 3f;
            health = 450;
            armor = 5;
            ((TubeConduit) lightConduit).junctionReplacement = this;
            solid = false;
            underBullets = true;
        }};

        mixedFluidJunction = new MixedFluidJunction("mixed-fluid-junction") {{
            requirements(Category.liquid, with(WHItems.molybdenum, 10, Items.plastanium, 4, WHItems.armorAlloy, 4));
            buildCostMultiplier = 2f;
            health = 500;
            armor = 5;
            displayedSpeed = 30f;
            ((TubeConduit) steelConduit).junctionReplacement = this;
            solid = false;
            underBullets = true;
        }};

        steelBridgeConduit = new LiquidBridge("steel-bridge-conduit") {
            {
                requirements(Category.liquid, with(WHItems.manganeseSteel, 8, Items.metaglass, 8));
                armor = 2;
                rotate = false;
                range = 7;
                liquidCapacity = 50;
                transportTime = 1.5f;
                arrowSpacing = 7;
                arrowOffset = 3.5f;
                arrowTimeScl = 12;
                bridgeWidth = 8;
                hasPower = false;
                ((TubeConduit) lightConduit).bridgeReplacement = this;
            }
        };

        lowResistanceConduit = new LiquidBridge("low-resistance-conduit") {
            {
                requirements(Category.liquid, with(Items.metaglass, 30, WHItems.manganeseSteel, 15, WHItems.resonantCrystal, 5, WHItems.cobaltNitride, 5));
                rotate = false;
                range = 18;
                pulse = true;
                liquidCapacity = 100;
                transportTime = 1.5f;
                arrowSpacing = 7;
                arrowOffset = 3.5f;
                arrowTimeScl = 12;
                bridgeWidth = 8;
                hasPower = true;
                consumePower(0.5f);
                ((TubeConduit) steelConduit).bridgeReplacement = this;
            }
        };

        basicPump = new Pump("basic-pump") {
            {
                requirements(Category.liquid, with(WHItems.chromium, 15, Items.metaglass, 15));
                size = 1;
                squareSprite = false;
                drawer = new DrawMulti(new DrawRegion("-liquid"), new DrawPumpLiquidTile(4 / 8f), new DrawDefault());
                liquidCapacity = 40;
                hasLiquids = true;
                pumpAmount = 20 / 60f;
            }
        };

        steelPump = new Pump("steel-pump") {
            {
                requirements(Category.liquid, with(Items.metaglass, 50, WHItems.cobaltNitride, 20, WHItems.manganeseSteel, 30, Items.silicon, 50));
                health = 320;
                size = 2;

                squareSprite = false;
                liquidCapacity = 200;
                hasLiquids = hasPower = true;
                pumpAmount = 130 / 4f / 60f;
                consumePower(1.5f);
            }
        };

        gravityPump = new Pump("gravity-pump") {
            {
                requirements(Category.liquid, with(Items.metaglass, 300, WHItems.manganeseSteel, 150,
                        WHItems.cobaltNitride, 80, WHItems.ceramite, 80, WHItems.entanglement, 50));

                health = 1400;
                size = 4;
                drawer = new DrawMulti(new DrawRegion("-liquid"), new DrawPumpLiquidTile(16 / 8f), new DrawDefault());
                squareSprite = false;
                liquidCapacity = 2000;
                hasLiquids = hasPower = true;
                pumpAmount = 650 / 60f / 16f;
                consumePower(800.0001f / 60f);
            }
        };
        basicLiquidContainer = new LiquidRouter("basic-liquid-container") {
            {
                requirements(Category.liquid, with(Items.metaglass, 50, WHItems.manganeseSteel, 40));
                size = 2;
                scaledHealth = 100;
                liquidCapacity = 1000;
            }
        };

        steelLiquidTank = new LiquidRouter("steel-liquid-tank") {
            {
                requirements(Category.liquid, with(Items.metaglass, 150, WHItems.manganeseSteel, 100, Items.plastanium, 80));
                size = 3;
                liquidCapacity = 6000;
                scaledHealth = 300;
                absorbLasers = true;
            }
        };

        armorLiquidTank = new LiquidRouter("armor-liquid-tank") {
            {
                requirements(Category.liquid, with(WHItems.manganese, 150, WHItems.manganeseSteel, 100, Items.plastanium, 80, WHItems.ceramite, 50));
                armor = 10;
                size = 3;
                scaledHealth = 300;
                liquidCapacity = 8000;
                absorbLasers = true;
                squareSprite = false;
            }
        };


        //distribution
        basicDust = new CoverdConveyor("basic-dust") {{

            requirements(Category.distribution, with(WHItems.manganese, 1));

            underBullets = true;
            hasShadow = true;
            size = 1;
            speed = 16f / 138f;//why?
            health = 100;
            displayedSpeed = 15;
            hasItems = true;
            itemCapacity = 2;
        }};

        steelDust = new CoverdConveyor("steel-dust") {{

            requirements(Category.distribution, with(WHItems.cobalt, 1, WHItems.chromium, 1, Items.plastanium, 1));

            health = 200;
            underBullets = true;
            hasShadow = true;
            placeableLiquid = true;
            size = 1;

            speed = 32f / 138f;//why?
            displayedSpeed = 30;
            hasItems = true;
            itemCapacity = 2;
        }};

        armorDust = new ArmoredCoverConveyor("armor-dust") {{

            requirements(Category.distribution, with(WHItems.uranium, 1, WHItems.cobalt, 1, Items.plastanium, 1));

            health = 700;
            armor = 8;
            underBullets = true;
            hasShadow = true;
            placeableLiquid = true;
            size = 1;

            speed = 32f / 138f;//why?
            displayedSpeed = 30;
            hasItems = true;
            itemCapacity = 2;
        }};

        armorJunction = new Junction("armor-junction") {{
            requirements(Category.distribution, with(Items.graphite, 5, WHItems.manganese, 4));
            speed = 45;
            capacity = 10;
            displayedSpeed = 18.5f;
            health = 200;
            armor = 2;
            buildCostMultiplier = 3f;
        }};

        armorInvertedSorter = new Sorter("armor-inverted-sorter") {{
            requirements(Category.distribution, with(WHItems.manganeseSteel, 2, Items.silicon, 5));
            buildCostMultiplier = 3f;
            armor = 5;
            invert = true;
        }};

        armorSorter = new Sorter("armor-sorter") {{
            requirements(Category.distribution, with(WHItems.chromium, 2, Items.silicon, 5));
            buildCostMultiplier = 3f;
            armor = 5;
        }};

        armorRouter = new Router("armor-router") {{
            requirements(Category.distribution, with(WHItems.chromium, 5, Items.graphite, 5));
            buildCostMultiplier = 2f;
            armor = 2;
            speed = 12;
        }};

        basicOverflowGate = new OverflowGate("basic-overflow-gate") {{
            requirements(Category.distribution, with(WHItems.chromium, 5, Items.graphite, 5));
            armor = 2;
            speed = 2f;
            solid = false;
        }};

        basicUnderflowGate = new OverflowGate("basic-underflow-gate") {{
            requirements(Category.distribution, with(WHItems.chromium, 5, Items.graphite, 55));
            armor = 2;
            speed = 2f;
            solid = false;
            invert = true;

        }};

        armorOverflowGate = new OverflowDuct("armor-overflow-gate") {{
            requirements(Category.distribution, with(WHItems.manganeseSteel, 12, WHItems.chromium, 10, Items.graphite, 10));
            armor = 2;
            speed = 2f;
            solid = false;
            itemCapacity = 5;
        }};

        armorUnderflowGate = new OverflowDuct("armor-underflow-gate") {{
            requirements(Category.distribution, with(WHItems.manganeseSteel, 12, WHItems.chromium, 10, Items.graphite, 10));
            armor = 2;
            speed = 2f;
            solid = false;
            invert = true;
            itemCapacity = 5;
        }};


        basicBridge = new ItemBridge("basic-bridge") {{
            {
                requirements(Category.distribution, with(WHItems.chromium, 12, Items.silicon, 6));

                range = 7;
                transportTime = 60 / 20f;
                arrowSpacing = 5;
                arrowOffset = 2.5f;
                arrowTimeScl = 12;
                bridgeWidth = 8;
                hasPower = false;
                ((CoverdConveyor) basicDust).bridgeReplacement = this;
                ((CoverdConveyor) basicDust).junctionReplacement = armorJunction;
            }
        }};

        lowResistanceBridge = new ItemBridge("low-resistance-bridge") {{
            {
                requirements(Category.distribution, with(WHItems.manganeseSteel, 20, WHItems.resonantCrystal, 10, WHItems.cobaltNitride, 15));

                health = 400;
                range = 25;
                transportTime = 60 / 75f;
                arrowSpacing = 8;
                arrowOffset = 4f;
                arrowTimeScl = 12;
                bridgeWidth = 8;
                consumePower(0.5f);
                ((CoverdConveyor) steelDust).bridgeReplacement = this;
                ((CoverdConveyor) steelDust).junctionReplacement = armorJunction;
            }
        }};


        ceramiteConveyor = new BetterStackConvyor("ceramite-conveyor") {{

            requirements(Category.distribution, with(WHItems.manganeseSteel, 1, WHItems.ceramite, 1));

            health = 400;
            size = 1;
            floating = false;
            update = true;
            hasItems = true;
            speed = 120 / 40f / 60f;
            itemCapacity = 40;
        }};

        armorCoverStackBelt = new TubeStackConveyor("armor-cover-stack-belt") {
            {
                requirements(Category.distribution, with(WHItems.molybdenumAlloy, 1, WHItems.manganeseSteel, 2, WHItems.ceramite, 1));
                health = 800;
                size = 1;
                update = true;
                drawCover = true;
                floating = true;
                speed = 5 / 60f;
                itemCapacity = 40;
                placeableLiquid = true;

                drawCached = false;
            }
        };

        stackBridge = new StackBridge("packet-bridge") {
            {
                requirements(Category.distribution, with(WHItems.ceramite, 10, WHItems.resonantCrystal, 10, WHItems.entanglement, 10));

                health = 400;
                range = 10;
                arrowSpacing = 8;
                arrowOffset = 4f;
                arrowTimeScl = 12;
                bridgeWidth = 8;

                speed = 3.2f;
                itemCapacity = 40;
            }

        };
        basicUnloader = new UnloaderF("basic-unloader") {{

            requirements(Category.distribution, with(Items.silicon, 10, WHItems.manganeseSteel, 10));
            size = 1;
            update = true;
            hasItems = true;
            health = 300;
            speed = 60f / 10f;
        }};

        steelUnloader = new UnloaderF("steel-unloader") {{

            requirements(Category.distribution, with(Items.carbide, 10, WHItems.manganeseSteel, 20));
            size = 1;
            update = true;
            hasItems = true;
            health = 450;
            speed = 60f / 40f;
        }};

        trackDriver = new MassDriver("track-driver") {
            {
                requirements(Category.distribution, with(WHItems.manganeseSteel, 120, WHItems.ceramite, 50, WHItems.entanglement, 30));

                health = 2800;
                size = 3;
                hasItems = true;
                itemCapacity = 300;
                minDistribute = 120;
                reload = 120;
                rotateSpeed = 2.5f;
                bulletSpeed = 8;
                shootEffect = Fx.instShoot;
                smokeEffect = WHFx.hugeSmokeGray;
                shootSound = shootLancer;
                range = 600;
                consumePower(400 / 60f);
            }
        };

        trackDriverPoint = new MassDriver("track-driver-point") {
            {
                requirements(Category.distribution, with(WHItems.manganeseSteel, 25, Items.plastanium, 25, WHItems.cobaltNitride, 25));

                health = 800;
                size = 2;
                hasItems = true;
                itemCapacity = 80;
                minDistribute = 30;
                reload = 120;
                rotateSpeed = 1.5f;
                bulletSpeed = 8;
                shootEffect = Fx.shootBig2;
                smokeEffect = WHFx.hugeSmokeGray;
                shootSound = shootLancer;
                range = 280;
                consumePower(90 / 60f);
            }
        };

        //logic
        holographyMessage = new MessageBlock("holography-message") {{
            requirements(Category.logic, with(WHItems.cobalt, 5, Items.silicon, 5));
        }};

        switchBlock = new SwitchBlock("switch") {{
            requirements(Category.logic, with(WHItems.cobalt, 5, Items.graphite, 5, Items.silicon, 5));
        }};

        juniorProcessor = new LogicBlock("junior-processor") {{
            requirements(Category.logic, with(WHItems.cobalt, 10, WHItems.manganeseSteel, 50, Items.silicon, 50));

            instructionsPerTick = 4;
            range = 8 * 15;
            size = 1;
        }};

        instructionProcessor = new LogicBlock("instruction-processor") {{
            requirements(Category.logic, with(WHItems.manganeseSteel, 50, WHItems.molybdenumAlloy, 50, WHItems.resonantCrystal, 50));

            instructionsPerTick = 20;
            range = 8 * 30;
            size = 2;
        }};

        memoryCell = new MemoryBlock("memory-cell") {{
            requirements(Category.logic, with(WHItems.cobalt, 30, Items.graphite, 30, Items.silicon, 30));

            memoryCapacity = 64;
        }};

        memoryBank = new MemoryBlock("memory-bank") {{
            requirements(Category.logic, with(WHItems.cobalt, 60, Items.silicon, 80, WHItems.entanglement, 30));

            memoryCapacity = 512;
            size = 2;
        }};

        logicDisplay = new LogicDisplay("logic-display") {{
            requirements(Category.logic, with(WHItems.manganeseSteel, 20, Items.silicon, 50, Items.metaglass, 50, WHItems.cobaltNitride, 20));

            displaySize = 80;

            size = 3;
        }};

        canvas = new CanvasBlock("canvas") {{
            requirements(Category.logic, BuildVisibility.shown, with(WHItems.cobalt, 30, Items.silicon, 30, WHItems.manganeseSteel, 30));

            canvasSize = 12;
            padding = 7f / 4f * 2f;

            size = 2;
        }};


        //power

        powerNode = new PowerNode("power-node") {{
            requirements(Category.power, with(WHItems.manganese, 2, WHItems.chromium, 3));

            health = 150;
            size = 1;
            maxNodes = 10;
            laserRange = 9;
            laserScale = 0.4f;
        }};

        t2PowerNode = new PowerNode("t2-power-node") {
            {
                requirements(Category.power, with(WHItems.cobalt, 10, WHItems.manganeseSteel, 5, Items.silicon, 15));

                health = 400;
                size = 2;
                maxNodes = 15;
                laserRange = 18;
                laserScale = 0.4f;
            }
        };

        compositeNode = new PowerNode("composite-node") {
            {
                requirements(Category.power, with(WHItems.ceramite, 10, WHItems.cobaltNitride, 5, Items.silicon, 15));

                health = 800;
                armor = 5;
                size = 2;
                maxNodes = 20;
                laserRange = 24;
                consumesPower = outputsPower = true;
                consumePowerBuffered(15 * 1000f);
                laserScale = 0.4f;
            }
        };

        armorPowerTower = new PowerNode("armor-power-tower") {
            {
                requirements(Category.power, with(WHItems.molybdenumAlloy, 10, WHItems.resonantCrystal, 15, WHItems.entanglement, 10));

                health = 1500;
                size = 3;
                armor = 5;
                maxNodes = 3;
                laserRange = 80;
                laserScale = 0.8f;
                schematicPriority = -20;
            }
        };

        ventDistiller = new ThermalGenerator("vent-distiller") {{
            requirements(Category.power, with(WHItems.manganese, 40, WHItems.chromium, 35));

            attribute = Attribute.steam;
            group = BlockGroup.liquids;
            displayEfficiencyScale = 1f / 9f;
            minEfficiency = 9f - 0.0001f;
            powerProduction = (750.0001f / 60f) / 9f;
            displayEfficiency = false;
            generateEffect = Fx.turbinegenerate;
            effectChance = 0.04f;
            size = 3;
            health = 600;
            ambientSound = loopHum;
            ambientSoundVolume = 0.06f;


            drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawLiquidTile(Liquids.water), new DrawDefault(),
                    new DrawBlurSpin("-rotator", 6f) {{
                        blurThresh = 0.01f;
                    }},
                    new DrawRegion("-top"));

            hasLiquids = true;
            outputLiquid = new LiquidStack(WHLiquids.swageWater, 60f / 60f / 9f);
            liquidCapacity = 120f;
            fogRadius = 3;

            alwaysUnlocked = true;
        }};

        combustionGenerator = new ConsumeGenerator("combustion-generator") {{
            requirements(Category.power, with(WHItems.manganeseSteel, 35, Items.silicon, 30, Items.graphite, 30));
            powerProduction = 200.0001f / 60f;

            size = 2;
            scaledHealth = 80;
            drawer = new DrawMulti(
                    new DrawDefault(),
                    new DrawGlowRegion() {{
                        alpha = 1f;
                        glowScale = 5f;
                        color = Color.valueOf("ff9b59");
                    }},
                    new DrawFlame() {{
                        flameColor = Color.valueOf("ffef99");
                    }}
            );

            generateEffect = Fx.none;
            itemDuration = 90;
            consume(new ConsumeItemFlammable());

            ambientSound = Sounds.loopSmelter;
            ambientSoundVolume = 0.06f;
        }};

        oxidationGenerator = new ConsumeGenerator("oxidation-generator") {{
            requirements(Category.power, with(WHItems.cobalt, 25, Items.graphite, 50, Items.silicon, 50));
            powerProduction = 600 / 60f;

            size = 2;
            scaledHealth = 140;
            drawer = new DrawMulti(
                    new DrawRegion("-bottom"),
                    new DrawLiquidTile(Liquids.ozone, 5 / 4f),
                    new DrawRegion("-mid"),
                    new DrawCrucibleFlame() {{
                        flameRad = 0.5f;
                        circleSpace = circleStroke = 1f;
                        particles = 12;
                        particleRad = 6f;
                    }},
                    new DrawDefault(),
                    new DrawGlowRegion() {{
                        alpha = 1f;
                        glowScale = 5f;
                        color = Color.valueOf("c967b099");
                    }});
            generateEffect = Fx.none;
            itemDuration = 120;
            liquidCapacity = 20f * 3;
            consumeLiquids(LiquidStack.with(Liquids.ozone, 5 / 60f));
            itemDurationMultipliers.put(WHItems.chromium, 3);
            itemDurationMultipliers.put(WHItems.combustible, 2.5f);
            itemDurationMultipliers.put(WHItems.sealedPromethium, 9);
            consume(new ConsumeItemFlammable());

            ambientSound = Sounds.loopSmelter;
            ambientSoundVolume = 0.06f;
        }};

        turboGenerator = new ConsumeGenerator("turbo-generator") {
            {
                requirements(Category.power, with(WHItems.manganeseSteel, 60, Items.metaglass, 100, Items.carbide, 50, WHItems.cobaltNitride, 50));
                size = 3;
                health = 1200;
                hasItems = hasLiquids = true;
                itemDuration = 30;
                consumeLiquid(Liquids.water, 30 / 60f);
                itemCapacity = 15;
                liquidCapacity = 150;
                powerProduction = 1550 / 60f;
                effectChance = 0.08f;
                drawer = new DrawMulti(
                        new DrawRegion("-bottom"),
                        new DrawLiquidTile(Liquids.water),
                        new DrawRegion("-mid"),
                        new DrawParticles() {{
                            color = Liquids.water.color.cpy().lerp(Pal.gray, 0.8f);
                            particleSize = 5;
                            particles = 20;
                            particleRad = 9f;
                            particleLife = 90;
                        }},
                        new DrawRegion("-rotator1", 0.6f * 9f) {{
                            spinSprite = true;
                        }},
                        new DrawRegion("-rotator2", -0.6f * 3f) {{
                            spinSprite = true;
                        }},
                        new DrawDefault(),
                        new DrawGlowRegion() {{
                            alpha = 1f;
                            glowScale = 5f;
                            color = Pal.slagOrange;
                        }});
                generateEffect = Fx.generatespark;
                consume(new ConsumeItemFlammable(0.8f));
                itemDurationMultipliers.put(WHItems.chromium, 2);
                itemDurationMultipliers.put(WHItems.combustible, 4);
                itemDurationMultipliers.put(WHItems.sealedPromethium, 10);
                ambientSound = loopSmelter;
                ambientSoundVolume = 0.06f;
            }
        };

        crackingGenerator = new ConsumeGenerator("cracking-generator") {
            {
                requirements(Category.power,
                        with(WHItems.cobalt, 100, Items.silicon, 100, WHItems.manganeseSteel, 70, WHItems.ceramite, 80, WHItems.resonantCrystal, 50));
                powerProduction = 2600 / 60f;

                drawer = new DrawMulti(new DrawRegion("-bottom"),
                        new DrawLiquidTile(WHLiquids.orePromethium),
                        new DrawLiquidTile(Liquids.hydrogen),
                        new DrawRegion("-mid"),
                        new DrawPistons() {{
                            sinMag = 4.5f;
                            sinScl = 8f;
                            sides = 4;
                            angleOffset = 45f;
                            sideOffset = Mathf.PI / 2f;
                        }},
                        new DrawDefault(),
                        new DrawGlowRegion() {{
                            suffix = "-heat";
                            alpha = 1f;
                            glowScale = 5f;
                            color = Pal.slagOrange;
                        }});

                consumeLiquids(LiquidStack.with(WHLiquids.orePromethium, 20 / 60f, Liquids.hydrogen, 15f / 60f));
                size = 3;

                liquidCapacity = 30f * 5;

                outputLiquid = new LiquidStack(Liquids.water, 30f / 60f);

                generateEffect = Fx.none;

                ambientSound = loopSmelter;
                ambientSoundVolume = 0.06f;
            }
        };

        T2thermalGenerator = new ThermalGenerator("t2-geothermal-generator") {
            {
                requirements(Category.power, with(Items.silicon, 120, WHItems.armorAlloy, 70, Items.plastanium, 50));

                size = 3;
                health = 1500;
                powerProduction = 5.5f;
                generateEffect = Fx.redgeneratespark;
                effectChance = 0.011f;
                drawer = new DrawMulti(
                        new DrawDefault(),
                        new DrawFade() {{
                            scale = 15f;
                        }});
            }
        };

        decayGenerator = new ConsumeGenerator("decay-generator") {{
            requirements(Category.power, with(WHItems.cobalt, 70, WHItems.armorAlloy, 80,
                    Items.silicon, 200, WHItems.ceramite, 50, WHItems.entanglement, 50));

            size = 2;
            health = 1200;
            powerProduction = 800.0001f / 60f;
            warmupSpeed = 0.02f;
            itemDuration = 60 * 10;
            envEnabled = Env.any;
            generateEffect = Fx.generatespark;

            itemDurationMultipliers.put(WHItems.sealedPromethium, 3f);
            drawer = new DrawMulti(
                    new DrawRegion("-bottom"),
                    new DrawPistons() {
                        {
                            sides = 8;
                            sinMag = 1.25f;
                            sinScl = 50;
                            sideOffset = 8;
                        }

                        public final Color heat = Pal.slagOrange;

                        @Override
                        public void draw(Building build) {
                            for (int i = 0; i < sides; i++) {
                                float angle = angleOffset + i * 360f / sides;
                                float len = Mathf.sin(Time.time + sinOffset + Mathf.randomSeed(build.id, 360) + sideOffset * sinScl * i, sinScl, sinMag) + lenOffset;
                                float heatAlpha = Mathf.clamp((Math.abs(len) + 0.15f) * build.warmup());
                                Draw.color(heat, heatAlpha);
                                Draw.blend(Blending.additive);
                                TextureRegion reg =
                                        regiont.found() && (Mathf.equal(angle, 315) || Mathf.equal(angle, 135)) ? regiont :
                                                angle >= 135 && angle < 315 ? region2 : region1;

                                if (Mathf.equal(angle, 315)) {
                                    Draw.yscl = -1f;
                                }

                                Tmp.v1.trns(angle, len, -horiOffset);
                                Draw.rect(reg, build.x + Tmp.v1.x, build.y + Tmp.v1.y, angle);

                                Draw.yscl = 1f;
                                Draw.blend(Blending.normal);
                            }
                            Draw.reset();
                        }
                    },
                    new DrawDefault());
            consume(new ConsumeItemRadioactive());
        }};

        smallPromethiumReactor = new NuclearReactor("small-promethium-reactor") {
            {
                requirements(Category.power, with(
                        WHItems.uranium, 100, Items.graphite, 150, WHItems.armorAlloy, 50, WHItems.ceramite, 50));

                health = 1200;
                size = 2;
                liquidCapacity = 30;
                itemCapacity = 5;
                hasItems = hasLiquids = outputsPower = true;
                powerProduction = 900 / 60f;
                heatOutput = 0;
                itemDuration = 180;
                explosionRadius = 10;
                explosionDamage = 1000 * 2;
                fuelItem = WHItems.uranium;
                heating = 0.015f;

                consumeItem(fuelItem);
                consumeLiquid(WHLiquids.orePromethium, 5 / 60f).update(false);

                Color color = Color.valueOf("DEDEDE70");
                explodeEffect = new MultiEffect(
                        WHFx.generalExplosion(180, color, 40, 5, true),
                        WHFx.circleOut(180, color, 40)
                );
                explodeSound = explosionReactor;
            }
        };

        promethiunmRector = new NuclearReactor("promethium-reactor") {
            {
                requirements(Category.power, with(WHItems.chromium, 100, WHItems.uranium, 100, Items.silicon, 200, WHItems.resonantCrystal, 50, WHItems.molybdenumAlloy, 50));

                health = 3500;
                size = 3;
                liquidCapacity = 80;
                itemCapacity = 10;
                hasItems = hasLiquids = outputsPower = true;
                powerProduction = 5500 / 60f;
                heatOutput = 0;
                itemDuration = 200;
                explosionRadius = 28;
                explosionDamage = 3000 * 4;
                fuelItem = WHItems.uranium;
                heating = 0.015f;

                consumeItem(fuelItem);
                consumeLiquid(WHLiquids.refinePromethium, 5 / 60f).update(false);

                explodeEffect = WHFx.promethiunmRectorExplosion;
                explodeSound = explosionReactor;
            }
        };

        T2impactReactor = new ImpactReactor("detonation-reactor") {
            {
                requirements(Category.power, with(WHItems.cobalt, 1500, WHItems.manganeseSteel, 500,
                        WHItems.molybdenumAlloy, 200, WHItems.sealedPromethium, 100));

                size = 4;
                health = 13000;
                armor = 10;
                liquidCapacity = 240;
                itemCapacity = 40;
                hasItems = true;
                hasLiquids = true;
                outputsPower = true;
                powerProduction = 55 * 1000 / 60f;
                itemDuration = 4 * 60f;
                warmupSpeed = 0.0014f;
                drawer = new DrawMulti(
                        new DrawRegion("-bottom"),
                        new DrawPlasma() {{
                            plasma1 = WHPal.SkyBlue;
                            plasma2 = WHPal.SkyBlueF;
                        }},
                        new DrawLiquidRegion(WHLiquids.refinePromethium),
                        new DrawDefault()
                );
                consumePower(15);
                consumeItems(with(WHItems.sealedPromethium, 2));
                consumeLiquid(WHLiquids.refinePromethium, 60 / 60f);
                ambientSound = loopPulse;
                ambientSoundVolume = 0.1f;
                explosionShake = 8f;
                explosionShakeDuration = 20f;
                explosionRadius = 20;
                explosionDamage = 3000 * 4;
                explosionMinWarmup = 0.85f;
                float r = explosionRadius / 2f * tilesize;
                explodeEffect = new MultiEffect(
                        WHFx.generalExplosion(120, ShootOrange, r * 1.5f, 10, false),
                        WHFx.hitSpark(120, ShootOrange, 30, r * 2, 2.5f, 11f),
                        WHFx.trailCircleHitSpark(60, ShootOrange, 20, r * 2, 2, 12f),
                        WHFx.multipRings(70, ShootOrange, r * 1.5f, 3),
                        WHFx.circleOut(120, ShootOrange, r * 2f),
                        WHFx.subEffect(200, r * 1.5f, 8, 50, Interp.pow2In, (id, x, y, rot, fin) -> {
                            Draw.color(ShootOrange);
                            blend(Blending.additive);
                            float radius = Interp.pow3Out.apply(fin) * 50;
                            float fout = 1 - fin;
                            Fill.light(x, y, circleVertices(radius), radius, Color.clear, Tmp.c1.set(ShootOrange).a(Interp.pow3Out.apply(fout)));
                            Drawf.light(x, y, radius * 1.3F, ShootOrange, 0.7F * WHFx.fout(fin, 0.5f));
                            blend();

                            Lines.stroke(2.5f * Interp.pow10Out.apply(fout));
                            WHLines.circle(x, y, radius);
                            rand.setSeed(id);
                            randLenVectors(id, 15, radius * rand.random(0.1f, 1.2f), (x1, y1) -> {
                                float ang = Mathf.angle(x1, y1);
                                Lines.stroke(2f * fin);
                                lineAngle(x + x1, y + y1, ang, fout * rand.random(0.35f, 1.25f) * 12f);
                            });
                        }));
                explodeSound = Sounds.explosionReactor2;
            }
        };


        plaRector = new PlaRector("plasma-reactor") {
            {
                requirements(Category.power, with(WHItems.cobalt, 2000, Items.silicon, 4000, WHItems.cobaltNitride, 800,
                        WHItems.molybdenumAlloy, 1000, WHItems.refineCeramite, 1000, WHItems.sealedPromethium, 1000));

                health = 20000;
                size = 5;
                ambientSound = Sounds.loopFlux;
                ambientSoundVolume = 0.13f;
                effectChance = 0.05f;

                hasItems = true;
                hasLiquids = true;
                squareSprite = false;
                itemCapacity = 120;
                liquidCapacity = 120 * 10f;
                consumeLiquid(WHLiquids.liquidNitrogen, 60 / 60f);
                consumeLiquid(WHLiquids.refinePromethium, 90 / 60f);
                powerProduction = 150 * 1000f / 60f + 0.0001f;
                maxHeat = 120f;
                drawer = new DrawMulti(
                        new DrawRegion("-bottom"),
                        new DrawLiquidTile(WHLiquids.liquidNitrogen, FACTORY_PAD_33 / 2) {{
                            alpha = 0.35f;
                        }},
                        new DrawRegion("-mid-1"),
                        new DrawLiquidTile(WHLiquids.refinePromethium, FACTORY_PAD_33 / 2),
                        new DrawRegion("-mid"),
                        new DrawSoftParticles() {{
                            alpha = 0.35f;
                            particleRad = 12f;
                            particleSize = 4f;
                            particleLife = 120f;
                            particles = 10;
                            color = WHPal.SkyBlue;
                            color2 = WHPal.SkyBlueF;
                        }},
                        new DrawBubbles() {{
                            spread = 1;
                            sides = 6;
                            recurrence = 20;
                            radius = amount = 10;
                        }},
                        new DrawArcs() {{
                            flameColor = midColor = SkyBlueF;
                            arcs = 5;
                            flameRad = 2f;
                        }},
                        new DrawCrucibleFlame() {{
                            flameColor = SkyBlue;
                            midColor = SkyBlueF;
                            flameRad = 3;
                            circleSpace = circleStroke = 1f;
                            particles = 20;
                            particleRad = 14f;
                            particleSize = 7;
                        }},
                        new DrawDefault(),
                        new DrawHeatInput(),
                        new DrawGlowRegion("-ventglow") {{
                            color = Color.valueOf("32603a");
                        }});
            }
        };

        warpImpactReactor = new ImpactReactor("warp-impact-reactor") {{
            requirements(Category.power, BuildVisibility.editorOnly,
                    with(WHItems.molybdenum, 1000, Items.metaglass, 800
                            , WHItems.ceramite, 500, WHItems.molybdenumAlloy, 300, WHItems.culverCrystal, 100, WHItems.sealedPromethium, 100));

            size = 4;
            health = 13000;
            powerProduction = 20 * 1000f / 60f;
            itemDuration = 180;
            ambientSound = Sounds.loopPulse;
            ambientSoundVolume = 0.08f;

            Color c = Pal.sap;

            drawer = new DrawMulti(
                    new DrawRegion("-bottom"),
                    new DrawPlasma() {{
                        plasmas = 5;
                        plasma1 = c.cpy().lerp(Pal.bulletYellow, 0.05f);
                        plasma2 = c.cpy().lerp(Pal.bulletYellow, 0.14f);
                    }},
                    new DrawArcs() {{
                        arcs = 10;
                        flameRad = 5;
                        circleSpace = 3;
                        circleStroke = 2f;
                        flameRadiusScl = 6f;
                        flameRadiusMag = 0.5f;
                        flameColor = c;
                        arcRad = 16f;
                        arcLife = 70f;
                    }},
                    new DrawDefault(),
                    new DrawGlowRegion() {{
                        alpha = 0.7f;
                        glowScale = 6f;
                        color = c.cpy().lerp(Pal.bulletYellow, 0.3f);
                    }});

            explosionShake = 6f;
            explosionShakeDuration = 16f;
            explosionDamage = 3000 * 4;
            explosionMinWarmup = 0.8f;
            explosionRadius = 28;

            explodeEffect = new MultiEffect(
                    WHFx.generalExplosion(300, c, explosionRadius * 4f, 10, true),
                    WHFx.hitSpark(300, c, 20, explosionRadius * 4f, 2, 12),
                    WHFx.trailHitSpark(300, c, 20, explosionRadius * 4f, 1.5f, 20)
            );
            explodeSound = Sounds.explosionReactor2;

            consumePower(2000 / 60f);
            consumeItems(with(WHItems.culverCrystal, 1, WHItems.sealedPromethium, 1));
        }};

        psyNode = new PsychicNode("psychic-node") {{
            requirements(Category.power, with(WHItems.cobaltNitride, 5, WHItems.manganeseSteel, 5, Items.silicon, 10));
            size = 1;
            health = 420;
            psychicCapacity = 50;
            linkRange = 10;
            transferRate = 150;
            distanceFalloff = 0.15f;
            passivePsychicLoss = 0.1f;
        }};

        psyTower = new PsychicNode("psychic-tower") {{
            requirements(Category.power, with(WHItems.ceramite, 50, WHItems.culverCrystal, 30, Items.silicon, 150));
            size = 3;
            health = 1500;
            psychicCapacity = 150;
            linkRange = 30;
            transferRate = 450;
            distanceFalloff = 0.1f;
            passivePsychicLoss = 0.25f;
        }};

        psyRouter = new PsychicRouterBlock("psychic-router") {{
            requirements(Category.power, with(WHItems.cobaltNitride, 10, WHItems.manganeseSteel, 5, Items.silicon, 20));
            size = 1;
            health = 400;
            psychicCapacity = 150;
            linkRange = 10;
            transferRate = 450;
            distanceFalloff = 0.1f;
            passivePsychicLoss = 0.25f;
        }};

        psychicOverflowGate = new PsychicSplitGateBlock("psychic-overflow-gate") {{
            requirements(Category.power, with(WHItems.cobaltNitride, 10, WHItems.manganeseSteel, 5, Items.silicon, 20));
            size = 1;
            health = 430;
            psychicCapacity = 80f;
            linkRange = 10;
            transferRate = 150;
            safePressure = 75;
        }};

        psyContainer = new PsychicContainerBlock("psychic-container") {{
            requirements(Category.power, with(Items.plastanium, 200, WHItems.manganeseSteel, 100, WHItems.cobaltNitride, 40, WHItems.entanglement, 50));
            size = 3;
            health = 2000;
            psychicCapacity = 1500;
            passivePsychicLoss = 1;
            drawer = new DrawMulti(
                    new DrawRegion("-bottom"),
                    new DrawPsyTile(WHPal.PsyColor, FACTORY_PAD_33),
                    new DrawParticles() {{
                        color = WHPal.PsyColor;
                        alpha = 0.6f;
                        particleSize = 4f;
                        particles = 10;
                        particleRad = 12f;
                        particleLife = 140f;
                    }},
                    new DrawDefault()
            );
        }};


        spiritualSiphon = new PsychicRequiemBlock("spiritual-siphon") {{
            requirements(Category.power, with(WHItems.manganeseSteel, 125, WHItems.ceramite, 100, WHItems.entanglement, 75, WHItems.culverCrystal, 70));
            size = 3;
            health = 1500;
            psychicCapacity = 100;
            passivePsychicLoss = 0.2f;
            deathRange = 30;
            baseDeathGain = 8f;
            healthDeathScale = 0.5f;
            maxDeathGain = 40;
            bossMultiplier = 1.5f;
            drawer = new DrawMulti(
                    new DrawRegion("-bottom"),
                    new DrawPsyTile(WHPal.PsyColor, FACTORY_PAD_33),
                    new DrawCrucibleFlame() {{
                        flameRad = 1.5f;
                        particleSize = 4f;
                        particleRad = 7f;
                        flameColor = midColor = WHPal.PsyColor;
                        particleInterp = f -> Interp.smooth.apply(Interp.slope.apply(f));
                    }},
                    new DrawDefault(),
                    new WHBlockParts() {{
                        parts.addAll(new EffectSpawnerPart() {{
                                         width = height = 4;
                                         useProgress = true;
                                         effectChance = 0.03f;
                                         effectColor = WHPal.PsyColor.cpy();
                                         effect = WHFx.trailBezier(90, effectColor, 2, deathRange * tilesize / 2, 1.2f, 15, true);
                                     }},
                                new EffectSpawnerPart() {{
                                    width = height = 4;
                                    useProgress = true;
                                    effectChance = 0.025f;
                                    effectColor = WHPal.PsyColor.cpy();
                                    effect = WHFx.squareIn(90, PsyColor, 4, deathRange * tilesize / 2, 2);
                                }});
                    }}
            );

            consumePower(900 / 60f);
        }};


        psyBeacon = new PsychicBeaconBlock("psychic-beacon") {{
            requirements(Category.power, with(Items.carbide, 300, WHItems.entanglement, 150, WHItems.molybdenumAlloy, 150, WHItems.resonantCrystal, 200));
            size = 3;
            health = 2500;
            psychicCapacity = 60;
            range = 16;
            preventOverlap = true;
            addRecipe(WHStatusEffects.powerEnhance1, 1, 5, 1);
            addRecipe(WHStatusEffects.bless, 1.4f, 30, 1);
            addRecipe(WHStatusEffects.assault, 1.3f, 35, 1);
            addRecipe(WHStatusEffects.energyAmplification, 1.5f, 40, 1);

            hasPower = true;
            consumePower(1200 / 60f);
            drawer = new DrawMulti(
                    new DrawRegion("-bottom"),
                    new DrawGlowRegion("-rotator") {{
                        glowIntensity = 0.5f;
                        rotateSpeed = 2f;
                        alpha = 0.3f;
                        glowScale = 9f;
                        color = WHPal.PsyColor;
                    }},
                    new DrawGlowRegion("-rotator") {{
                        glowIntensity = 0.5f;
                        rotateSpeed = -4f;
                        alpha = 0.3f;
                        glowScale = 5f;
                        color = WHPal.PsyColor;
                    }},
                    new DrawDefault(),
                    new DrawCrucibleSquareFlame() {{
                        flameColor = midColor = PsyColor;
                    }},
                    new WHBlockParts() {
                        {
                            parts.addAll(
                                    new RegionPart("-part-l") {{
                                        moveX = 9 / 4f;
                                        progress = PartProgress.warmup;
                                        moves.addAll(new PartMove(PartProgress.constant(0).mul(PartProgress.warmup).apply(PartProgress.warmup, (a, b) -> Mathf.absin(10, 1) * b), -9 / 4f, 0, 0));
                                    }},
                                    new RegionPart("-part-r") {{
                                        moveX = -9 / 4f;
                                        progress = PartProgress.warmup;
                                        moves.addAll(new PartMove(PartProgress.constant(0).mul(PartProgress.warmup).apply(PartProgress.warmup, (a, b) -> Mathf.absin(10, 1) * b), 9 / 4f, 0, 0));
                                    }},
                                    new EffectSpawnerPart() {{
                                        width = height = 4;
                                        useProgress = true;
                                        effectChance = 0.025f;
                                        effectColor = WHPal.PsyColor.cpy();
                                        effect = new Effect(90, (e) -> {
                                            color(effectColor);
                                            rand.setSeed(e.id);
                                            int intensity = WHSettings.detailCount(4, 1);
                                            float size = 2;
                                            drawHeightCircles(e.id, intensity, e.x, e.y, e.fout(Interp.pow2In) * range * tilesize, e.rotation, 360f,
                                                    range * tilesize / 2 * 0.02f, e.fout(), (x, y, height) -> {
                                                        float s = Mathf.curve(e.fin(), 0f, 0.1f) * e.fout(Interp.smooth) * (size + rand.range(size / 3.0F));
                                                        Fill.square(x, y, s, 45.0F);
                                                        Drawf.light(x, y, s * 2.25F, effectColor, 0.7F);
                                                    });
                                        });
                                    }},
                                    new RegionPart("-light") {{
                                        color = Color.white.cpy().a(0);
                                        colorTo = PsyColor;
                                        layer = Layer.effect;
                                        outline = false;
                                        yScl = 0;
                                        growY = 1;
                                        progress = PartProgress.warmup.add(-0.3f).mul(PartProgress.heat).sin(10, 0.3f);
                                    }});
                        }
                    },
                    new DrawDefault() {
                        @Override
                        public void draw(Building build) {
                            if (build.warmup() < 0.03f) return;

                            Draw.color(WHPal.PsyColor);
                            Draw.z(Layer.effect);

                            rand.setSeed(build.id);

                            float warmup = build.warmup();
                            float timeTri = (Time.time / 5f) % 360f;
                            float timeOuter = (Time.time / 4f) % 360f;

                            float sin = Mathf.sin(8f + rand.random(2f), 0.4f) * warmup;
                            float rad = build.hitSize();

                            Tmp.v1.trns(timeTri, sin, sin);
                            float xa = build.x + Tmp.v1.x;
                            float ya = build.y + Tmp.v1.y;


                            Lines.stroke(2f * warmup + 0.5f * sin);
                            Lines.poly(xa, ya, 3, rad, timeTri);


                            float outerBase = timeOuter + rand.random(360f);
                            for (int i = 0; i < 3; i++) {
                                float an = outerBase + i * 120f;
                                Tmp.v2.trns(an, 1.3f * rad);

                                WHFill.tri(xa + Tmp.v2.x, ya + Tmp.v2.y, 3f, rad * 0.3f * warmup, an - 180f);
                                WHFill.tri(xa + Tmp.v2.x, ya + Tmp.v2.y, 3f, rad * 0.7f * warmup +
                                        Mathf.absin(10f + i, 1f) * 10f * warmup, an);
                            }

                            float lineBase = 45 + Drawn.rotator_120(Drawn.cycle(build.totalProgress(), 0, 120), 0.15f);
                            for (int i = 0; i < 3; i++) {
                                float an = lineBase + i * 120f;
                                Tmp.v2.trns(an, rad * 0.8f);

                                Lines.stroke(1.5f * warmup);
                                Lines.lineAngle(build.x + Tmp.v2.x, build.y + Tmp.v2.y, an, 10f * warmup);
                            }

                            Draw.reset();
                        }
                    }
            );
        }};

        psychicGenerator = new PsychicGeneratorBlock("psychic-generator") {{
            requirements(Category.power, with(WHItems.ceramite, 50, WHItems.cobalt, 50, Items.carbide, 50, WHItems.armorAlloy, 50));

            size = 3;
            health = 900;
            hasPower = hasItems = true;
            powerPerSecond = 700 / 60f;

            fluctuationInterval = 180f;
            fluctuationDuration = 120f;
            negativeTimeScale = 0.7f;
            positiveTimeScale = 1.2f;
            range = 7;

            craftTime = 180;
            psychicPerCraft = 60f;
            psychicCapacity = 100;

            consumePower(240 / 60f);
            consumeItems(with(WHItems.entanglement, 1));

            drawer = new DrawMulti(
                    new DrawRegion("-bottom"),
                    new DrawArcs() {{
                        arcs = 5;
                        flameRad = 3;
                        circleStroke = circleSpace = 0;
                        flameRadiusScl = 4f;
                        flameRadiusMag = 0.5f;
                        midColor = flameColor = PsyColor.cpy();
                        arcRad = 8f;
                        arcLife = 70f;
                    }},
                    new DrawCrucibleSquareFlame() {{
                        flameColor = midColor = PsyColor;
                        circleStroke = 1.5f;
                        flameRad = 1.5f;
                        particleSize = 5;
                        particles = 10;
                    }},
                    new DrawPulseShape() {{
                        color = WHPal.PsyColor;
                        stroke = 1.5f;
                        square = false;
                    }},
                    new DrawDefault()

            );
        }};

        subspaceEngine = new PsychicGeneratorBlock("subspace-engine") {
            {
                requirements(Category.power, with(WHItems.ceramite, 1000, WHItems.molybdenumAlloy, 500, WHItems.culverCrystal, 200, WHItems.protocolChip, 500, WHItems.sealedPromethium, 600));

                size = 5;
                health = 10000;
                hasPower = hasItems = hasLiquids = true;
                powerPerSecond = 10000 / 60f;
                liquidCapacity = 600;

                fluctuationInterval = 300;
                fluctuationDuration = 300;

                negativeTimeScale = 0.8f;
                positiveTimeScale = 1.5f;
                range = 9;

                craftTime = 120;
                psychicPerCraft = 240;
                psychicCapacity = 1000;
                warmupSpeed = 0.0016f;

                consumePower(2000 / 60f);
                consumeItems(with(WHItems.sealedPromethium, 2));
                consumeLiquids(LiquidStack.with(WHLiquids.refinePromethium, 60 / 60f));

                PartProgress pg = PartProgress.warmup;
                PartProgress pg0 = pg.compress(0f, 0.2f);
                PartProgress pg1 = pg.compress(0.2f, 0.4f);
                PartProgress pg2 = pg.compress(0.4f, 0.6f);
                PartProgress pg3 = pg.compress(0.6f, 0.8f);
                PartProgress pg4 = pg.compress(0.8f, 0.1f);

                drawer = new DrawMulti(
                        new DrawRegion("-bottom"),
                        new DrawArcs() {{
                            arcs = 5;
                            flameRad = 0;
                            circleSpace = 0;
                            circleStroke = 0f;
                            flameRadiusScl = 4f;
                            flameRadiusMag = 0.5f;
                            midColor = flameColor = WHPal.PsyColor;
                            arcRad = 8f;
                            arcLife = 70f;
                        }},
                        new DrawCrucibleSquareFlame() {{
                            flameColor = midColor = PsyColor;
                            circleStroke = 2;
                            circleSpace = 8;
                            flameRad = 2.5f;
                            particleRad = 10f;
                            particleSize = 3.5f;
                            particles = 10;
                        }},
                        new DrawDefault(),
                        new WHBlockParts() {
                            {
                                parts.addAll(

                                        new RegionPart("-part-1") {{
                                            outline = false;
                                            layerOffset = 0.001f;
                                            moveX = 9 / 4f;
                                            moveY = -9 / 4f;
                                            progress = pg0.curve(Interp.pow2In);
                                            moves.addAll(new PartMove(PartProgress.constant(0).apply(PartProgress.warmup, (a, b) -> Mathf.sin(10 + 2, 1) * b), moveX / 2.5f, moveY / 2.5f, 0));
                                            moves.addAll(new PartMove(PartProgress.constant(0).apply(PartProgress.warmup, (a, b) -> Mathf.sin(4, 1) * b), 0.2f, 0, 0));
                                            moves.addAll(new PartMove(PartProgress.constant(0).apply(PartProgress.warmup, (a, b) -> Mathf.sin(4, 1) * b), 0, 0.2f, 0));
                                        }},
                                        new RegionPart("-part-2") {{
                                            outline = false;
                                            layerOffset = 0.001f;
                                            moveX = -9 / 4f;
                                            moveY = -9 / 4f;
                                            progress = pg1.curve(Interp.pow2In);
                                            moves.addAll(new PartMove(PartProgress.constant(0).apply(PartProgress.warmup, (a, b) -> Mathf.sin(10 + 4, 1) * b), moveX / 2.5f, moveY / 2.5f, 0));
                                            moves.addAll(new PartMove(PartProgress.constant(0).apply(PartProgress.warmup, (a, b) -> Mathf.sin(4, 1) * b), 0.2f, 0, 0));
                                            moves.addAll(new PartMove(PartProgress.constant(0).apply(PartProgress.warmup, (a, b) -> Mathf.sin(4, 1) * b), 0, 0.2f, 0));
                                        }},
                                        new RegionPart("-part-3") {{
                                            outline = false;
                                            layerOffset = 0.001f;
                                            moveX = 9 / 4f;
                                            moveY = 9 / 4f;
                                            progress = pg2.curve(Interp.pow2In);
                                            moves.addAll(new PartMove(PartProgress.constant(0).apply(PartProgress.warmup, (a, b) -> Mathf.sin(10 + 6, 1) * b), moveX / 2.5f, moveY / 2.5f, 0));
                                            moves.addAll(new PartMove(PartProgress.constant(0).apply(PartProgress.warmup, (a, b) -> Mathf.sin(4, 1) * b), 0.2f, 0, 0));
                                            moves.addAll(new PartMove(PartProgress.constant(0).apply(PartProgress.warmup, (a, b) -> Mathf.sin(4, 1) * b), 0, 0.2f, 0));
                                        }},
                                        new RegionPart("-part-4") {{
                                            outline = false;
                                            layerOffset = 0.001f;
                                            moveX = -9 / 4f;
                                            moveY = 9 / 4f;
                                            progress = pg3.curve(Interp.pow2In);
                                            moves.addAll(new PartMove(PartProgress.constant(0).apply(PartProgress.warmup, (a, b) -> Mathf.sin(10 + 8, 1) * b), moveX / 2.5f, moveY / 2.5f, 0));
                                            moves.addAll(new PartMove(PartProgress.constant(0).apply(PartProgress.warmup, (a, b) -> Mathf.sin(4, 1) * b), 0.2f, 0, 0));
                                            moves.addAll(new PartMove(PartProgress.constant(0).apply(PartProgress.warmup, (a, b) -> Mathf.sin(4, 1) * b), 0, 0.2f, 0));
                                        }},
                                        new RegionPart("-side-r") {{

                                            x = 24 / 4f;
                                            moveX = -24 / 4f;
                                            progress = pg3.curve(Interp.pow2In);
                                        }},

                                        new RegionPart("-side-l") {{
                                            x = -24 / 4f;
                                            moveX = 24 / 4f;
                                            progress = pg3.curve(Interp.pow2In);
                                        }},
                                        new RegionPart("-top") {{
                                            layerOffset = 0.0001f;
                                        /*moveRot = 180;
                                        progress = PartProgress.reload.curve(Interp.smooth).apply(PartProgress.time, (t, o) -> (o * t/180f) % 1);*/
                                        }}
                                );
                            }
                        }
                );
                buildType = subspaceEngineBuild::new;
            }

            public class subspaceEngineBuild extends PsychicGeneratorBuild {
                @Override
                public void draw() {
                    super.draw();
                    Draw.z(Layer.effect);
                    float progress = Interp.pow2In.apply(Mathf.curve(warmup(), 0.8f, 1f));
                    Tmp.v1.trns(90, hitSize() / 3.5f * progress);
                    float ox = Tmp.v1.x, oy = Tmp.v1.y, sin = 1 - Mathf.absin(8, 0.1f);
                    Draw.color(PsyColor);
                    Drawn.wireCube(x + ox, y + oy, hitSize() / 3 * progress * 1.2f * sin, Time.time + 10f * progress, 1.5f, PsyColor);
                    Draw.color(PsyColor);
                    Fill.circle(x + ox, y + oy, hitSize() / 10 * progress * sin);
                    Drawn.wireTorus(x + ox, y + oy, hitSize() / 1.3f * progress, 25, Time.time, 2 * sin, PsyColor);
                    Drawn.wireTorus(x + ox, y + oy, hitSize() * progress, 40, -Time.time * 0.5f, 2 * sin, PsyColor);
                }

                public boolean createEffect = false;

                @Override
                public void updateTile() {
                    super.updateTile();

                    float progress = Interp.pow2In.apply(Mathf.curve(warmup(), 0.9f, 1f));
                    Tmp.v2.trns(90, hitSize() / 4f * progress);
                    float ox = Tmp.v2.x + x, oy = Tmp.v2.y + y, sin = 1 - Mathf.absin(10, 0.1f);

                    if (warmup() > 0.9f && Mathf.chanceDelta(0.006f)) {
                        WHFx.squareIn(90, PsyColor, 4, hitSize() / 2, 3).at(ox, oy);
                        WHFx.trailBezier(90, PsyColor, 3, hitSize(), 1.6f, 15, true).at(ox, oy);
                    }

                    if (warmup() > 0.98f && !createEffect) {
                        WHFx.circleOut(45, PsyColor, hitSize()).at(ox, oy);
                        WHFx.trailHitSpark(45, PsyColor, 5, hitSize(), 1.8f, 15).at(ox, oy);
                        WHFx.trailBezier(45, PsyColor, 5, hitSize() * 2, 1.6f, 10, false).at(ox, oy);
                        createEffect = true;
                    }
                }
            }
        };

        psychicConverter = new PsychicMultiCrafterBlock("psychic-converter") {{
            requirements(Category.power, with(WHItems.uranium, 100, WHItems.armorAlloy, 50, WHItems.ceramite, 100));
            size = 3;
            health = 1500;
            hasPower = true;
            itemCapacity = 30;
            maxList = 4;
            useBlockDrawer = true;
            psychicCapacity = 200;
            passivePsychicLoss = 0.1f;
            drawer = new DrawMulti(
                    new DrawRegion("-bottom"),
                    new DrawCircles() {{
                        color = PsyColor;
                        sides = 8;
                        amount = 3;
                        radius = 10f;
                        strokeMax = 1.4f;
                    }},
                    new DrawParticles() {{
                        color = PsyColor;
                        particles = 12;
                        particleSize = 4f;
                        particleRad = 10f;
                    }},
                    new DrawRotateArcSmelt() {{
                        flameColor = midColor = PsyColor;
                        particles = 15;
                        flameRad = 1.25f;
                    }},
                    new DrawDefault(),
                    new DrawGlowRegion("-glow") {{
                        color = PsyColor.cpy().lerp(Color.white, 0.15f);
                        alpha = 0.5f;
                        glowIntensity = 0.35f;
                        glowScale = 10f;
                    }},
                    new DrawParticleFlow() {{
                        startX = 0;
                        startY = 0;
                        endX = 0;
                        endY = 25;
                        length = 3;
                        ignoreRot2_3 = true;
                        particleLife = 75;
                        particles = 5;
                        color = PsyColor;
                    }}
            );

            craftPlans = SeqF.with(
                    new PsychicCraftPlan() {{
                        craftTime = 60;
                        psychicCost = 5 * craftTime / 60;
                        outputItems = with(WHItems.chromium, 2);
                    }},
                    new PsychicCraftPlan() {{
                        craftTime = 90;
                        psychicCost = 10 * craftTime / 60;
                        outputItems = with(WHItems.cobalt, 2);
                    }},
                    new PsychicCraftPlan() {{
                        craftTime = 120;
                        psychicCost = 15 * craftTime / 60;
                        outputItems = with(WHItems.uranium, 2);
                    }},
                    new PsychicCraftPlan() {{
                        craftTime = 180;
                        psychicCost = 20 * craftTime / 60;
                        outputItems = with(WHItems.molybdenum, 2);
                    }},
                    new PsychicCraftPlan() {{
                        craftTime = 240;
                        psychicCost = 25 * craftTime / 60;
                        outputItems = with(WHItems.vibranium, 3);

                    }}
            );
            consumePower(300.0001f / 60f);
        }};

        psychicReorganizer = new PsychicMultiCrafterBlock("psychic-reorganizer") {{
            requirements(Category.power, with(WHItems.uranium, 100, WHItems.entanglement, 50, WHItems.molybdenumAlloy, 50, WHItems.resonantCrystal, 100));
            size = 3;
            health = 1500;
            hasPower = true;
            itemCapacity = 30;
            maxList = 4;
            useBlockDrawer = true;
            psychicCapacity = 300;
            passivePsychicLoss = 0.1f;
            drawer = new DrawMulti(
                    new DrawRegion("-bottom"),
                    new DrawCircles() {{
                        color = PsyColor;
                        sides = 8;
                        amount = 3;
                        radius = 10f;
                        strokeMax = 1.4f;
                    }},
                    new DrawParticles() {{
                        color = PsyColor;
                        particles = 12;
                        particleSize = 4f;
                        particleRad = 10f;
                    }},
                    new DrawCrucibleFlame() {{
                        flameColor = midColor = PsyColor;
                        particles = 15;
                        flameRad = 1.25f;
                    }},
                    new DrawDefault(),
                    new DrawParticleFlow() {{
                        startX = 0;
                        startY = 0;
                        endX = 0;
                        endY = 25;
                        length = 1;
                        ignoreRot2_3 = true;
                        particleLife = 75;
                        particles = 4;
                        color = PsyColor;
                    }}
            );

            craftPlans = SeqF.with(
                    new PsychicCraftPlan() {{
                        craftTime = 120;
                        psychicCost = 15 * craftTime / 60;
                        outputItems = with(WHItems.cobaltNitride, 1);
                    }},
                    new PsychicCraftPlan() {{
                        craftTime = 120;
                        psychicCost = 15 * craftTime / 60;
                        outputItems = with(WHItems.ceramite, 1);
                    }},
                    new PsychicCraftPlan() {{
                        craftTime = 120;
                        psychicCost = 20 * craftTime / 60;
                        outputItems = with(WHItems.armorAlloy, 1);
                    }},
                    new PsychicCraftPlan() {{
                        craftTime = 240;
                        psychicCost = 30 * craftTime / 60;
                        outputItems = with(WHItems.culverCrystal, 1);
                    }},
                    new PsychicCraftPlan() {{
                        craftTime = 200;
                        psychicCost = 30 * craftTime / 60;
                        outputItems = with(WHItems.molybdenumAlloy, 1);
                    }},
                    new PsychicCraftPlan() {{
                        craftTime = 240;
                        psychicCost = 35 * craftTime / 60;
                        outputItems = with(WHItems.refineCeramite, 1);
                    }}
            );

            consumePower(600 / 60f);
        }};

        psychicCollector = new PsychicAttributeBlock("psychic-collector") {{
            requirements(Category.power, with(Items.graphite, 90, WHItems.cobaltNitride, 35, Items.metaglass, 40));
            size = 3;
            health = 800;
            hasPower = true;
            psychicCapacity = 160f;
            generationRate = 5;
            attribute = Attribute.heat;
            secondaryAttribute = Attribute.steam;
            secondaryScale = 1;
            attributeRadius = 1;
            baseEfficiency = 0f;
            boostScale = 1;
            maxBoost = 2f;
            consumePower(200f / 60f);
            drawer = new DrawMulti(

                    new DrawCrucibleSquareFlame() {{
                        flameColor = midColor = PsyColor;
                        particles = 5;
                        circleSpace = 4f;
                    }},
                    new DrawPulseShape() {{
                        color = WHPal.PsyColor;
                        stroke = 1.5f;
                        square = false;
                    }},
                    new DrawDefault()
            );
        }};

        psyVoid = new PsychicVoid("psychic-void") {{
            requirements(Category.power, BuildVisibility.sandboxOnly, with());
            size = 1;
            health = 114514;
        }};

        psySource = new PsychicSource("psychic-resource") {{
            requirements(Category.power, BuildVisibility.sandboxOnly, with());
            size = 1;
            health = 1919810;
            generationRate = 1000;
        }};

        smallBattery = new Battery("small-battery") {
            {
                requirements(Category.power, with(WHItems.manganese, 50, WHItems.cobalt, 20, Items.silicon, 30));
                health = 300;
                size = 2;
                consumePowerBuffered(20 * 1000f);
                emptyLightColor = Pal.coalBlack;
                baseExplosiveness = 2f;
            }
        };

        smallBatteryRebel = new Battery("small-battery-rebel") {
            {
                requirements(Category.power, BuildVisibility.editorOnly, with(WHItems.manganese, 50, WHItems.cobalt, 20, Items.silicon, 30));
                health = 300;
                size = 2;
                consumePowerBuffered(20 * 1000f);
                emptyLightColor = Pal.coalBlack;
                fullLightColor = Color.valueOf("F86060FF");
                baseExplosiveness = 2f;
            }
        };

        midBattery = new Battery("mid-battery") {
            {
                requirements(Category.power, with(WHItems.manganese, 200, WHItems.cobalt, 200,
                        WHItems.cobaltNitride, 50, WHItems.armorAlloy, 30));
                health = 2000;
                size = 3;
                consumePowerBuffered(80 * 1000f);
                emptyLightColor = Pal.coalBlack;
                baseExplosiveness = 8f;
            }
        };

        midBatteryRebel = new Battery("mid-battery-rebel") {
            {
                requirements(Category.power, BuildVisibility.editorOnly, with(WHItems.manganese, 200, WHItems.cobalt, 200,
                        WHItems.cobaltNitride, 50, WHItems.armorAlloy, 30));
                health = 2000;
                size = 3;
                consumePowerBuffered(80 * 1000f);
                emptyLightColor = Pal.coalBlack;
                fullLightColor = Color.valueOf("F86060FF");
                baseExplosiveness = 8f;
            }
        };

        largeBattery = new Battery("large-battery") {
            {
                requirements(Category.power, with(WHItems.manganeseSteel, 200, WHItems.cobalt, 400,
                        WHItems.molybdenumAlloy, 50, WHItems.entanglement, 100));
                health = 4500;
                size = 4;
                consumePowerBuffered(200 * 1000f);
                emptyLightColor = Pal.coalBlack;
                baseExplosiveness = 14f;
            }
        };

        largeBatteryRebel = new Battery("large-battery-rebel") {
            {
                requirements(Category.power, BuildVisibility.editorOnly,
                        with(WHItems.manganeseSteel, 200, WHItems.cobalt, 400,
                                WHItems.molybdenumAlloy, 50, WHItems.entanglement, 100));

                health = 4500;
                size = 4;
                consumePowerBuffered(200 * 1000f);
                emptyLightColor = Pal.coalBlack;
                fullLightColor = Color.valueOf("F86060FF");
                baseExplosiveness = 14f;
            }
        };

        //effect
        armoredContainer = new StorageBlock("armored-container") {
            {
                requirements(Category.effect, with(WHItems.cobalt, 150, WHItems.manganeseSteel, 100, Items.plastanium, 100));

                health = 1000;
                size = 2;
                itemCapacity = 1000;
                category = Category.effect;
                armor = 6;
            }
        };

        armorIlluminator = new LightBlock("armor-illuminator") {{
            requirements(Category.effect, with(Items.graphite, 20, Items.silicon, 30, WHItems.chromium, 20));
            brightness = 0.75f;
            radius = 200;
            health = 300;
            consumePower(15 / 60f);
        }};

        searchlight = new SearchlightBlock("searchlight") {{
            requirements(Category.effect, with(Items.silicon, 150, Items.metaglass, 100, WHItems.manganeseSteel, 60, Items.plastanium, 60, WHItems.cobaltNitride, 60));
            beamLength = 600;
            range = 450;
            health = 1200;
            size = 2;
            consumePower(200 / 60f);
        }};

        largeSearchlight = new SearchlightBlock("large-searchlight") {{
            requirements(Category.effect, with(Items.silicon, 300, Items.metaglass, 150, WHItems.armorAlloy, 200, WHItems.ceramite, 120, WHItems.cobaltNitride, 60));
            beamLength = 1200;
            beamAngle = 15;
            beamFarWidth = 180;
            beamRays = 30;
            beamStart = 32 / 4f;
            rotateSpeed = 0.7f;
            range = 900;
            health = 4000;
            size = 4;
            consumePower(500 / 60f);
        }};

        armoredVault = new StorageBlock("armored-vault") {
            {
                requirements(Category.effect, with(WHItems.cobalt, 500, Items.silicon, 1000, WHItems.armorAlloy, 250, WHItems.ceramite, 500));

                health = 3600;
                size = 3;
                itemCapacity = 10 * 1000;
                armor = 12;
            }
        };

        remoteVault = new PsyStorageBlock("remote-vault") {
            {
                requirements(Category.effect, with(WHItems.manganeseSteel, 500, WHItems.armorAlloy, 200, WHItems.ceramite, 200, WHItems.entanglement, 100));
                size = 3;
                health = 4000;
                armor = 8;
                psychicCapacity = 100;
                psychicUse = 10;
                linkRange = 30;

                priority = TargetPriority.core;
                flags = EnumSet.of(BlockFlag.core);
            }
        };

        launchPad = new LaunchPad("launch-pad") {{
            requirements(Category.effect, with(WHItems.armorAlloy, 80, WHItems.cobaltNitride, 120, Items.carbide, 80, WHItems.resonantCrystal, 60));
            size = 3;
            itemCapacity = 100;
            launchTime = 60f * 20f;
            hasPower = true;
            acceptMultipleItems = true;
            consumePower(6f);
        }};

        landingPad = new LandingPad("landing-pad") {{
            requirements(Category.effect, with(WHItems.armorAlloy, 80, WHItems.cobaltNitride, 120, Items.carbide, 80, WHItems.resonantCrystal, 60));
            size = 3;
            itemCapacity = 100;
            coolingEffect = new RadialEffect(Fx.steamCoolSmoke, 4, 90f, 9.5f, 180f);
            liquidCapacity = 1000;
            consumeLiquidAmount = 50;
            consumePower(8);
        }};

        wrapProjector = new PsychicRegenProjectorBlock("wrap-projector") {
            {
                requirements(Category.effect, with(Items.plastanium, 100, Items.silicon, 200, WHItems.manganeseSteel, 100, Items.carbide, 100));

                health = 1500;
                size = 3;
                armor = 6;
                canOverdrive = false;
                healPercent = 8 / 60f;
                psychicRepairMultiplier = 2.5f;
                squareSprite = true;
                baseColor = Pal.sapBullet;
                drawer = new DrawMulti(
                        new DrawPsyTile(WHPal.PsyColor, FACTORY_PAD_33),
                        new DrawGlowRegion() {{
                            color = Pal.sapBullet;
                        }}, new DrawPulseShape() {{
                    square = false;
                    color = Pal.sapBullet.cpy();
                }}, new DrawShape() {{
                    color = Pal.sapBullet.cpy();
                    sides = 4;
                    radius = 4f;
                    useWarmupRadius = true;
                }},
                        new DrawDefault(),
                        new DrawWarmupRegion());
                effect = new MultiEffect(new ParticleEffect() {
                    {
                        particles = 3;
                        length = 12;
                        lifetime = 96;
                        sizeFrom = 4;
                        sizeTo = 0;
                        colorFrom = Pal.sapBullet.cpy().lerp(Pal.sapBulletBack, 0.5f);
                        colorTo = Pal.sapBullet.cpy();
                    }
                }
                );
                /*   destroyBullet = WHBullets.warpBreak;*/
                range = 50;
                hasLiquids = true;
                consumePower(15);
                psychicUse = 15;
            }
        };

        wrapOverdrive = new SelectOverdriveProjector("wrap-overdrive") {
            {
                requirements(Category.effect, BuildVisibility.sandboxOnly, with(Items.silicon, 250, WHItems.refineCeramite, 500, Items.surgeAlloy, 1500, WHItems.entanglement, 1000, WHItems.sealedPromethium, 500));

                health = 100;
                size = 3;
                range = 300;
                phaseRangeBoost = 50;
                speedBoostPhase = 1;
                speedBoost = 1.7f;
                baseColor = Pal.sapBulletBack;
                phaseColor = Pal.sapBullet;
                hasBoost = true;
                useTime = 240;
                status = new StatusEffect[]{WHStatusEffects.powerEnhance2};
                boostStatus = new StatusEffect[]{WHStatusEffects.assault};
                squareSprite = false;
                consumePower(10);
                consumeItems(with(WHItems.sealedPromethium, 1)).boost();
                destroyBullet = WHBullets.warpBreak;
            }
        };

        shelterDome = new ShelterDome("shelter-dome") {
            {
                requirements(Category.effect, with(WHItems.cobaltNitride, 50, WHItems.ceramite, 100, WHItems.resonantCrystal, 50));
                size = 4;
                range = 360;
                psychicPerUnit = 20;
                consumePower(1200 / 60f);
            }
        };

        repairEquipment = new RepairTurret("repair-equipment") {{
            requirements(Category.units, with(WHItems.cobalt, 70, Items.silicon, 150, Items.plastanium, 100));

            size = 2;

            length = 6f;
            repairSpeed = 150 / 60f;
            repairRadius = 160f;

            powerUse = 600f / 60f;

            beamWidth = 1.1f;
            pulseRadius = 6.1f;
            coolantUse = 10 / 60f;

            coolantMultiplier = 1.5f;

            acceptCoolant = true;
            ambientSoundVolume = 1.25f;
        }};


        repairTower = new PsychicRepairTowerBlock("energy-repair-tower") {
            {
                requirements(Category.effect, with(Items.plastanium, 400, WHItems.ceramite, 300, WHItems.entanglement, 200, WHItems.resonantCrystal, 200));

                health = 1500;
                size = 3;
                liquidCapacity = 200;
                range = 220;
                healAmount = 800 / 60f;
                circleSpeed = 75;
                circleStroke = 8;
                squareRad = 8;
                squareSpinScl = 1.2f;
                glowMag = 0.3f;
                glowScl = 12f;

                psychicCapacity = 100;
                psychicUse = 15;

                consumePower(1500 / 60f);
                consumeLiquid(WHLiquids.refinePromethium, 10f / 60f);
            }
        };

        voidShield = new WHForceProjector("fortless-level-void-shield") {
            {
                requirements(Category.effect, with(
                        WHItems.molybdenum, 800, WHItems.ceramite, 500, WHItems.molybdenumAlloy, 350, WHItems.entanglement, 150));

                health = 5000;
                size = 5;
                radius = 300;
                sides = 30;
                canOverdrive = false;
                shieldHealth = 13000;
                phaseRadiusBoost = 200;
                phaseShieldBoost = 13000;
                cooldownNormal = shieldHealth / 40 / 60f;
                cooldownBrokenBase = shieldHealth / 70 / 60f;
                coolantConsumption = 35 / 60f;
                cooldownLiquid = 1.5f;
                liquidCapacity = 150;
                itemCapacity = 20;
                phaseUseTime = 240f;
                itemConsumer = consumeItem(WHItems.sealedPromethium).boost();
                consumePower(4400 / 60f);
            }
        };

        ionShield = new WHForceProjector("ion-shield") {{
            requirements(Category.effect, with(WHItems.cobalt, 150, WHItems.armorAlloy, 50, Items.silicon, 150));

            size = 3;
            sides = 20;
            shieldHealth = 2000;
            phaseShieldBoost = 1500;
            radius = 150;
            phaseRadiusBoost = 75;
            cooldownNormal = shieldHealth / 15f / 60f;
            cooldownBrokenBase = shieldHealth / 30 / 60f;
            cooldownLiquid = 1.3f;
            phaseUseTime = 240f;
            coolantConsumption = 10 / 60f;
            itemConsumer = consumeItem(WHItems.entanglement).boost();

            consumePower(4f);
        }};

        selectProjector = new SelectForceProjector("select-projector") {{
            requirements(Category.effect, with(WHItems.resonantCrystal, 100, WHItems.molybdenumAlloy, 100, WHItems.sealedPromethium, 100));
            size = 4;
            OneTileShieldHealth = 250f;
            phaseShieldBoost = 250;
            cooldownNormal = 1.5f;
            cooldownLiquid = 1.2f;
            cooldownBrokenBase = 0.5f;
            range = 800f;

            itemConsumer = consumeItem(WHItems.sealedPromethium).boost();
            consumePower(100f);
        }};


        strongholdCore = new FrontlineCoreBlock("s-core") {
            {
                requirements(Category.effect, with(WHItems.manganeseSteel, 500, Items.silicon, 1200, Items.plastanium, 400, WHItems.cobaltNitride, 200));

                unitType = WHUnitTypes.reborn;
                armor = 22;
                health = 7500;
                itemCapacity = 2000;
                size = 4;
                max = 10;
                unitCapModifier = 15;
            }
        };

        T2strongholdCore = new CoreBlock("m-core") {
            {
                requirements(Category.effect, with(WHItems.cobalt, 1000, Items.silicon, 2000, WHItems.armorAlloy, 300, WHItems.ceramite, 500));
                unitType = WHUnitTypes.recovery;
                armor = 35;
                health = 27000;
                itemCapacity = 15000;
                size = 5;
                unitCapModifier = 25;
            }
        };

        T3strongholdCore = new CoreBlock("l-core") {
            {
                requirements(Category.effect, with(WHItems.molybdenum, 3000, WHItems.manganeseSteel, 5000, Items.silicon, 8000
                        , WHItems.refineCeramite, 1000, WHItems.protocolChip, 500));
                unitType = WHUnitTypes.restore;
                armor = 35;
                health = 50000;
                itemCapacity = 40000;
                size = 6;
                unitCapModifier = 25;
            }
        };

        //units
        airFactory = new PsychicUnitFactory("air-factory") {{
            requirements(Category.units, with(Items.graphite, 35, Items.silicon, 120, WHItems.manganeseSteel, 25f));

            size = 3;
            psychicCapacity = 0f;
            plans = SeqF.with(
                    new UnitPlan(WHUnitTypes.airA1, 60f * 30, with(Items.graphite, 50,
                            Items.metaglass, 30, Items.silicon, 70)),
                    new UnitPlan(WHUnitTypes.airB1, 60f * 40, with(Items.graphite, 50, Items.silicon, 40,
                            WHItems.manganeseSteel, 15))
            );
            fogRadius = 3;
            consumePower(180 / 60f);
        }};

        groundFactory = new PsychicUnitFactory("ground-factory") {{
            requirements(Category.units, with(Items.graphite, 50, WHItems.manganese, 150, Items.silicon, 100));
            psychicCapacity = 0f;
            plans = SeqF.with(
                    new UnitPlan(WHUnitTypes.M1, 60f * 20, with(Items.graphite, 30,
                            Items.silicon, 30, WHItems.chromium, 30))
            );
            size = 3;
            fogRadius = 3;
            consumePower(180 / 60f);
        }};

        mechaFactory = new PsychicUnitFactory("mecha-factory") {{
            requirements(Category.units, with(WHItems.manganeseSteel, 100, Items.tungsten, 120, Items.silicon, 100, Items.plastanium, 50));

            psychicCapacity = 0f;
            plans = SeqF.with(
                    new UnitPlan(WHUnitTypes.Mecha2, 60f * 60, with(WHItems.manganeseSteel, 50,
                            WHItems.uranium, 100, Items.silicon, 150, Items.plastanium, 35))
            );

            size = 3;
            consumePower(240 / 6f);
            consumeLiquid(Liquids.hydrogen, 22.5f / 60f);
        }};

        tankFactory = new PsychicUnitFactory("tank-factory") {{
            requirements(Category.units, with(WHItems.molybdenum, 1000, Items.silicon, 1500, WHItems.manganeseSteel, 800, WHItems.ceramite, 300, WHItems.resonantCrystal, 200));

            size = 7;
            psychicCapacity = 0f;
            consumePower(30f);
            consumeLiquid(Liquids.nitrogen, 40 / 60f);
            consumeLiquid(WHLiquids.refinePromethium, 30 / 60f);
            createSound = Sounds.unitCreateBig;

            plans = SeqF.with(
                    new UnitPlan(WHUnitTypes.tankA1, 60f * 150f, with(WHItems.manganeseSteel, 300,
                            WHItems.ceramite, 400, WHItems.molybdenumAlloy, 150, Items.silicon, 800)),
                    new UnitPlan(WHUnitTypes.tankB1, 60f * 150f, with(WHItems.manganeseSteel, 600,
                            WHItems.ceramite, 400, WHItems.molybdenumAlloy, 150, Items.silicon, 800)),
                    new UnitPlan(WHUnitTypes.tankC1, 60f * 150, with(WHItems.manganeseSteel, 500,
                            WHItems.ceramite, 300, WHItems.resonantCrystal, 120, Items.silicon, 1200))
            );
        }};

        psychicConstructor = new PsychicUnitFactory("psychic-constructor") {{
            requirements(Category.units, BuildVisibility.sandboxOnly, with(Items.copper, 1));
            buildVisibility = BuildVisibility.sandboxOnly;
            size = 3;
            health = 760;
            hasPower = true;
            fogRadius = 3;
            consumePower(180f / 60f);
            psychicCapacity = 220f;
            passivePsychicLoss = 0.01f;
            plans = SeqF.with(
                    new PsychicUnitFactory.PsychicUnitPlan(WHUnitTypes.airA1, 60f * 12f, 18f, new ItemStack[0]),
                    new PsychicUnitFactory.PsychicUnitPlan(WHUnitTypes.M1, 60f * 15f, 24f, new ItemStack[0]),
                    new PsychicUnitFactory.PsychicUnitPlan(WHUnitTypes.Mecha2, 60f * 24f, 40f, new ItemStack[0]),
                    new PsychicUnitFactory.PsychicUnitPlan(WHUnitTypes.tankA1, 60f * 30f, 56f, new ItemStack[0])
            );
        }};

        t2Module = new MultReconstructor("t2-modification-module") {{
            requirements(Category.units, with(WHItems.manganeseSteel, 80, Items.tungsten, 80, Items.silicon, 200, Items.plastanium, 50));

            size = 3;
            consumePower(8f);
            consumeLiquid(Liquids.hydrogen, 15f / 60f);

            addUpgrade(WHUnitTypes.M1, WHUnitTypes.M2, with(WHItems.manganeseSteel, 60, WHItems.cobalt, 50, Items.silicon, 70));
            addUpgrade(WHUnitTypes.airA1, WHUnitTypes.airA2, with(WHItems.manganeseSteel, 70, Items.tungsten, 80, Items.silicon, 40));
            addUpgrade(WHUnitTypes.airB1, WHUnitTypes.airB2, with(WHItems.manganeseSteel, 70, Items.plastanium, 50, Items.silicon, 70));

            constructTime = 60f * 20f;
        }};


        t3Module = new MultReconstructor("t3-modification-module") {{
            requirements(Category.units, with(WHItems.uranium, 300, WHItems.manganeseSteel, 200, Items.silicon, 500, WHItems.ceramite, 90, WHItems.cobaltNitride, 100));

            size = 5;
            consumePower(15f);
            consumeLiquid(Liquids.nitrogen, 30 / 60f);

            addUpgrade(WHUnitTypes.M2, WHUnitTypes.M3, with(WHItems.manganeseSteel, 90, WHItems.uranium, 150,
                    Items.plastanium, 70, Items.silicon, 200));
            addUpgrade(WHUnitTypes.airA2, WHUnitTypes.airA3, with(WHItems.manganeseSteel, 120,
                    WHItems.ceramite, 70, Items.silicon, 130));
            addUpgrade(WHUnitTypes.airB2, WHUnitTypes.airB3, with(WHItems.manganeseSteel, 120,
                    WHItems.uranium, 150, Items.plastanium, 80, Items.silicon, 130));

            addUpgrade(WHUnitTypes.Mecha2, WHUnitTypes.Mecha3, with(WHItems.armorAlloy, 200,
                    WHItems.ceramite, 150, WHItems.combustible, 100, Items.silicon, 600));

            constructTime = 60f * 40f;
        }};

        t4Module = new MultReconstructor("t4-modification-module") {{
            requirements(Category.units, with(WHItems.uranium, 1000, Items.silicon, 1500, WHItems.cobaltNitride, 200, WHItems.armorAlloy, 300,
                    WHItems.ceramite, 300, WHItems.resonantCrystal, 300));

            size = 7;
            consumePower(30f);
            consumeLiquid(WHLiquids.refinePromethium, 15 / 60f);
            createSound = Sounds.unitCreateBig;

            constructTime = 90f * 70f;

            addUpgrade(WHUnitTypes.M3, WHUnitTypes.M4A, with(WHItems.armorAlloy, 200, WHItems.ceramite, 200, Items.silicon, 800));

            addUpgrade(WHUnitTypes.airA3, WHUnitTypes.airA4, with(WHItems.armorAlloy, 250, WHItems.ceramite, 300, Items.silicon, 800));
            addUpgrade(WHUnitTypes.airB3, WHUnitTypes.airB4, with(WHItems.armorAlloy, 250, WHItems.ceramite, 150, Items.silicon, 1100));

            addUpgrade(WHUnitTypes.Mecha3, WHUnitTypes.Mecha4, with(WHItems.molybdenumAlloy, 100,
                    WHItems.ceramite, 300, WHItems.resonantCrystal, 100, Items.silicon, 800));
        }};


        t5Module = new MultReconstructor("t5-modification-module") {{
            requirements(Category.units, with(WHItems.armorAlloy, 1000, Items.silicon, 3000, WHItems.cobaltNitride, 600,
                    WHItems.ceramite, 800, WHItems.molybdenumAlloy, 400, WHItems.entanglement, 200));

            size = 9;
            consumePower(50f);
            consumeLiquid(WHLiquids.liquidNitrogen, 80 / 60f);

            constructTime = 60f * 90f;
            createSound = Sounds.unitCreateBig;

            addUpgrade(WHUnitTypes.M4A, WHUnitTypes.M5, with(WHItems.ceramite, 500, WHItems.entanglement, 100,
                    WHItems.protocolChip, 150, Items.silicon, 1200));

            addUpgrade(WHUnitTypes.airA4, WHUnitTypes.airA5, with(WHItems.ceramite, 500, WHItems.entanglement, 200,
                    WHItems.protocolChip, 150, Items.silicon, 1200));

            addUpgrade(WHUnitTypes.airB4, WHUnitTypes.airB5, with(WHItems.ceramite, 400, WHItems.entanglement, 150,
                    WHItems.protocolChip, 150, Items.silicon, 1200));

            addUpgrade(WHUnitTypes.tankA1, WHUnitTypes.tankA2, with(WHItems.ceramite, 800, WHItems.entanglement, 200,
                    WHItems.molybdenumAlloy, 350, Items.silicon, 1200));

            addUpgrade(WHUnitTypes.tankB1, WHUnitTypes.tankB2, with(WHItems.ceramite, 800, WHItems.culverCrystal, 200,
                    WHItems.molybdenumAlloy, 350, Items.silicon, 1200));

            addUpgrade(WHUnitTypes.tankC1, WHUnitTypes.tankC2, with(WHItems.manganeseSteel, 500, WHItems.ceramite, 400,
                    WHItems.protocolChip, 200, WHItems.molybdenumAlloy, 400, Items.silicon, 1400));

            addUpgrade(WHUnitTypes.Mecha4, WHUnitTypes.Mecha5, with(WHItems.ceramite, 500, WHItems.molybdenumAlloy, 200,
                    WHItems.protocolChip, 100, Items.silicon, 1200));
        }};


        t6Module = new MultReconstructor("exterminate-reconstructor") {{
            requirements(Category.units, with(WHItems.armorAlloy, 1500, WHItems.cobaltNitride, 1000, WHItems.ceramite, 2000,
                    WHItems.protocolChip, 500, WHItems.refineCeramite, 1000, WHItems.culverCrystal, 500));

            size = 11;
            consumePower(100f);
            consumeLiquid(WHLiquids.liquidNitrogen, 160 / 60f);

            constructTime = 60f * 60f * 2;
            createSound = Sounds.unitCreateBig;

            addUpgrade(WHUnitTypes.M5, WHUnitTypes.M6, with(WHItems.protocolChip, 200, WHItems.sealedPromethium, 200,
                    WHItems.refineCeramite, 300));

            addUpgrade(WHUnitTypes.airA5, WHUnitTypes.airA6, with(WHItems.protocolChip, 200, WHItems.culverCrystal, 200, WHItems.sealedPromethium, 150,
                    WHItems.refineCeramite, 400));

            addUpgrade(WHUnitTypes.airB5, WHUnitTypes.airB6, with(WHItems.protocolChip, 200, WHItems.protocolChip, 300,
                    WHItems.refineCeramite, 500));

            addUpgrade(WHUnitTypes.tankA2, WHUnitTypes.tankA3, with(WHItems.protocolChip, 200, WHItems.sealedPromethium, 100,
                    WHItems.refineCeramite, 600));

            addUpgrade(WHUnitTypes.tankB2, WHUnitTypes.tankB3, with(WHItems.protocolChip, 300, WHItems.culverCrystal, 200,
                    WHItems.sealedPromethium, 200, WHItems.refineCeramite, 600));

            addUpgrade(WHUnitTypes.Mecha5, WHUnitTypes.Mecha6, with(WHItems.protocolChip, 400, WHItems.sealedPromethium, 200,
                    WHItems.culverCrystal, 150, WHItems.refineCeramite, 600));
        }};

        jumpBeacon = new UnitCallBlock("jump-beacon") {{
            requirements(Category.units, with(Items.silicon, 500, WHItems.manganeseSteel, 300, WHItems.cobaltNitride, 500, WHItems.ceramite, 200, WHItems.molybdenumAlloy, 200));

            health = 1000;
            range = 150;
            spawnRange = 50;
            size = 4;

            plans = SeqF.with(
                    new UnitPlan(WHUnitTypes.airB1, 60f * 40, false, with(Items.graphite, 50, Items.silicon, 40, WHItems.manganeseSteel, 15)),
                    new UnitPlan(WHUnitTypes.airB2, 60f * 60, false, with(WHItems.manganeseSteel, 50, Items.graphite, 80, Items.silicon, 40)),
                    new UnitPlan(WHUnitTypes.airB3, 60f * 80, false, with(WHItems.manganeseSteel, 200, Items.tungsten, 200, Items.plastanium, 100, Items.silicon, 200)),
                    new UnitPlan(WHUnitTypes.airB4, 60f * 140, false, with(WHItems.manganeseSteel, 500, WHItems.ceramite, 400, WHItems.sealedPromethium, 100, Items.silicon, 1600)),
                    new UnitPlan(WHUnitTypes.tankD2, 60f * 140, false, with(WHItems.manganeseSteel, 500, WHItems.ceramite, 400, WHItems.molybdenumAlloy, 100, Items.silicon, 1600)),
                    new UnitPlan(WHUnitTypes.tankD1, 60f * 140, false, with(WHItems.manganeseSteel, 500, WHItems.ceramite, 400, WHItems.molybdenumAlloy, 100, Items.silicon, 1600)),
                    new UnitPlan(WHUnitTypes.MPsy, 60f * 170, false, with(WHItems.ceramite, 800, WHItems.molybdenumAlloy, 400, WHItems.entanglement, 500, WHItems.sealedPromethium, 500, Items.silicon, 2000))
            );

            drawBlock = b -> {
                Draw.z(Layer.effect);
                Draw.color(b.team.color.cpy());
                Lines.stroke(1.5f * b.warmup);
                arcProcessFlip(b.x, b.y, b.hitSize() * 0.8f * b.warmup * (1 - Mathf.sin(Time.time, 0.2f)), Time.time, 20);
                for (int i = 0; i < 3; i++) {
                    float f = (Time.time - 100 / 3f * i) % 100 / 100;
                    Tmp.v1.trns(90 + 30, 40 * (1 - f)).add(b.x, b.y);
                    rand.setSeed(b.id);
                    Lines.stroke(f * fout(f, 0.9f) * (1.5f + Mathf.absin(Time.time, 8.0F, 1)) * b.warmup);
                    Lines.square(Tmp.v1.x, Tmp.v1.y, f * size * tilesize * 0.5f, (rand.random(60f) + Time.time / 3) % 360f);
                }
            };
            consumePower(1500 / 60f);

            drawer = new DrawMulti(
                    new DrawCrucibleFlame() {{
                        particleRad = 8;
                    }},
                    new DrawSoftParticles() {{
                        alpha = 0.8f;
                        particleRad = 10;
                        particleSize = 7f;
                    }},
                    new DrawArcSmelt() {{
                        drawCenter = false;
                        midColor = flameColor = WHPal.ShootOrange;
                        particleRad = 8;
                        particleLen = 7f;
                        particles = 15;
                        particleLife = 60f;
                    }},
                    new DrawDefault()
            );
        }};

        energyWarpGate = new UnitCallBlock("energy-warp-gate") {{
            requirements(Category.units, with(WHItems.molybdenumAlloy, 2000, WHItems.cobaltNitride, 2500, WHItems.refineCeramite, 1500, WHItems.protocolChip, 1000));
            health = 4000;
            size = 6;
            range = 300;
            spawnRange = 150;
            plans = SeqF.with(
                    new UnitPlan(WHUnitTypes.airA7, 60f * 60f * 7.5f, false, with(WHItems.culverCrystal, 1000, WHItems.armorAlloy, 4000, WHItems.refineCeramite, 3000,
                            WHItems.adamantium, 2000, WHItems.protocolChip, 1200)),
                    new UnitPlan(WHUnitTypes.airB7, 60f * 60f * 7.5f, false, with(WHItems.entanglement, 1500, WHItems.armorAlloy, 3000, WHItems.refineCeramite, 1500,
                            WHItems.adamantium, 1200, WHItems.protocolChip, 500)),
                    new UnitPlan(WHUnitTypes.tankAG, 60f * 60f * 7.5f, true, with(WHItems.culverCrystal, 1000, WHItems.armorAlloy, 4000, WHItems.refineCeramite, 3000,
                            WHItems.adamantium, 2000, WHItems.protocolChip, 800)),
                    new UnitPlan(WHUnitTypes.tankA4, 60f * 60f * 7.5f, false, with(WHItems.molybdenumAlloy, 4000, WHItems.refineCeramite, 4000,
                            WHItems.sealedPromethium, 1500, WHItems.protocolChip, 2000)),
                    new UnitPlan(WHUnitTypes.Mecha7, 60f * 60f * 7.5f, true, with(WHItems.armorAlloy, 4000, WHItems.refineCeramite, 3000,
                            WHItems.adamantium, 2000, WHItems.protocolChip, 800))
            );

            Effect t = new TrailEffect(60, 1000, 3, 13, 2)
                    .trailUpdater((e, trail, x, y, w, len, index) -> {
                        WHFx.rand.setSeed(e.id);
                        float range = 100;
                        float rand1 = WHFx.rand.random(0.5f, 1f);
                        float rand2 = WHFx.rand.random(360);
                        float cur = Mathf.curve(e.fin(), 0, 0.15f);
                        Draw.z(Layer.effect - 0.001f);
                        Angles.randLenVectors(e.id + index, 1, range * rand1 * e.fout() + 10, rand2 * e.fout(), 360, (x1, y1) -> {
                            trail.length = (int) (cur * len);
                            trail.update(x1 + x, y1 + y, e.fout(), w * e.fout());
                        });
                    });

            Effect t2 = new Effect(60, e -> {
                if (!(e.data instanceof Vec2 vec)) return;
                float len = vec.dst(e.x, e.y);
                WHFx.rand.setSeed(e.id);
                float rand1 = WHFx.rand.random(0.7f, 1f);
                Draw.z(Layer.effect - 0.001f);
                Draw.color(e.color);
                Angles.randLenVectors(e.id, 5, len * rand1 * e.fin(), 90f, 5, (x1, y1) -> {
                    Tmp.v1.trns(rand.random(360f), 8 * e.fin());
                    Fill.circle(e.x + Tmp.v1.x + x1, e.y + Tmp.v1.y + y1, 4 * e.fin() * fout(e.fin(), 0.9f));
                });
            });

            drawBlock = b -> {
                Draw.z(Layer.effect);
                Draw.color(b.team.color.cpy());
                rand.setSeed(b.id);
                Lines.stroke((1.5f + Mathf.absin(Time.time, 8.0F, 1)) * b.warmup);
                arcProcessFlip(b.x, b.y, b.hitSize() * 0.7f * (1 - b.warmup * Mathf.sin(Time.time, 0.8f)), Time.time, 20);
                Lines.square(b.x, b.y, size * tilesize * 0.7f * (1 - Mathf.sin(Time.time, 0.3f)), Time.time / 2 % 360f);
                Lines.square(b.x, b.y, size * tilesize * 0.3f * (1 - Mathf.sin(Time.time, 0.2f)), rand.random(180f) - Time.time / 4 % 360f);

                Tmp.v1.trns(90, 5 * tilesize * b.warmup);

                for (int m : Mathf.signs) {
                    for (int i = 1; i <= 4; i++) {
                        Tmp.v2.trns(180, m * 1.8f * tilesize + m * i * tilesize * 2 * b.warmup);
                        float f = (100f - (Time.time - 25f * i) % 100f) / 100f;
                        TextureRegion arrowRegion = WHContent.arrowRegion;
                        Draw.scl(1.5f);
                        Draw.rect(arrowRegion, Tmp.v1.x + Tmp.v2.x + b.x, Tmp.v1.y + Tmp.v2.y + b.y, arrowRegion.width * b.warmup * Draw.scl * f, arrowRegion.height * b.warmup * Draw.scl * f, 180f + 90 * m);
                    }
                    Tmp.v2.trns(90, m * 2f * tilesize);// 缂備焦锚閸╂绋夐妶鍕珷闁汇劌瀚鍕緞绾惧缂撻弶?
                    Lines.stroke((1.5f + Mathf.absin(Time.time, 8.0F, 1)) * b.warmup);
                    for (int m1 : Mathf.signs) {
                        Tmp.v3.trns(180, m1 * 3f * tilesize * b.warmup);// 缂備焦锚閸╂绋夐妶鍕珷闁汇劌瀚▎銏″閸濄儱娈?
                        Lines.lineAngle(Tmp.v1.x + Tmp.v2.x + Tmp.v3.x + b.x, Tmp.v1.y + Tmp.v2.y + Tmp.v3.y + b.y, 180 * m, m1 * tilesize * 7f * b.warmup);
                    }
                }

                float s = 15f * b.warmup * (1 - Mathf.sin(Time.time, 20, 0.08f));
                Fill.circle(b.x + Tmp.v1.x, b.y + Tmp.v1.y, s);
                Draw.color(Pal.coalBlack);
                Fill.circle(b.x + Tmp.v1.x, b.y + Tmp.v1.y, s * 0.65f);
                if (Mathf.chanceDelta(0.02f) && b.warmup > 0.99f && !state.isPaused()) {
                    t.at(b.x + Tmp.v1.x, b.y + Tmp.v1.y, 0, b.team.color.cpy());
                    t2.at(b.x, b.y, 0, b.team.color.cpy(), new Vec2().set(b).add(Tmp.v1));
                }
            };


            consumePower(15 * 1000f / 60f);

            drawer = new DrawMulti(
                    new DrawCrucibleFlame() {{
                        particleRad = 8;
                    }},
                    new DrawArcSmelt() {{
                        drawCenter = false;
                        midColor = flameColor = WHPal.ShootOrange;
                        particleRad = 15;
                        particleLen = 8f;
                        particleLife = 90;
                    }},
                    new DrawDefault(),
                    new DrawArcs() {{
                        flameColor = WHPal.ShootOrange;
                        midColor = ShootOrangeLight;
                        arcLife = 90f;
                        arcs = 15;
                        arcRad = 25f;
                    }}
            );
        }};

        airborneDeploymentBeacon = new AirborneUnitCallBlock("Artillery-beacon") {{
            requirements(Category.units, with(WHItems.ceramite, 2000, WHItems.culverCrystal, 500, WHItems.refineCeramite, 800, WHItems.protocolChip, 800));
            health = 4000;
            size = 4;
            reload = 120 * 45f;
            range = 650;
            spawnRadius = 150;

            boostItem = WHItems.protocolChip;
            maxBoostItemsPerUnit = 100;
            shieldPerBoostItem = 100f;
            buffThresholdItems = 70;
            boostStatus = WHStatusEffects.assault;
            boostStatusDuration = 60f * 20f;

            addPlan(WHUnitTypes.M3, 1, with(WHItems.manganeseSteel, 100, WHItems.ceramite, 150, Items.silicon, 250));
            addPlan(WHUnitTypes.M4A, 2, with(WHItems.armorAlloy, 500, WHItems.ceramite, 500, Items.silicon, 1200));
            addPlan(WHUnitTypes.M4B, 2, with(WHItems.sealedPromethium, 100, WHItems.armorAlloy, 500, WHItems.ceramite, 500, Items.silicon, 1200));
            addPlan(WHUnitTypes.M4C, 2, with(WHItems.sealedPromethium, 100, WHItems.armorAlloy, 500, WHItems.ceramite, 500, Items.silicon, 1200));

            addPlan(WHUnitTypes.M4D, 2, with(WHItems.culverCrystal, 100, WHItems.armorAlloy, 500, WHItems.ceramite, 500, Items.silicon, 1200));
            addPlan(WHUnitTypes.M5, 4, with(WHItems.ceramite, 800, WHItems.entanglement, 500,
                    WHItems.protocolChip, 300, Items.silicon, 1200));

            consumePower(6000 / 60f);
        }};

        t2PayloadMassDriver = new PayloadMassDriver2("t2-payload-mass-driver") {{
            requirements(Category.units, with(WHItems.ceramite, 100, WHItems.manganeseSteel, 150, WHItems.resonantCrystal, 80));
            size = 5;
            reload = 120f;
            chargeTime = 90f;
            range = 2500;
            maxPayloadSize = 4.5f;
            grabWidth = 11f;
            consumePower(15f);
        }};

        MechanicalArm = new MechanicalArm("mechanical-arm") {{
            requirements(Category.units, with(WHItems.molybdenumAlloy, 50, WHItems.entanglement, 40));
            size = 3;
            range = 130;
            transferAmount = 80;
            consumePower(8);
        }};

        armorPayloadConveyor = new PayloadConveyor("armor-payload-conveyor") {{
            requirements(Category.units, with(WHItems.manganeseSteel, 10, Items.graphite, 10));
            moveTime = 35f;
            canOverdrive = false;
            health = 800;
            underBullets = true;
        }};

        armorPayloadRouter = new PayloadRouter("armor-payload-router") {{
            requirements(Category.units, with(WHItems.manganeseSteel, 10, Items.graphite, 10));
            moveTime = 35f;
            health = 800;
            canOverdrive = false;
            underBullets = true;
        }};

        mechaAssembler = new ConfigurableUnitAssembler("mecha-assembler") {{
            requirements(Category.units, with(WHItems.cobaltNitride, 300, WHItems.ceramite, 500, WHItems.resonantCrystal, 300));
            size = 5;
            droneType = WHUnitTypes.mechaAssemblerDrone;
            plans.addAll(
                    new AssemblerUnitPlan(WHUnitTypes.M4B, 60f * 40f, PayloadStack.list(WHUnitTypes.M4A, 1)) {{
                        itemReq = with(WHItems.sealedPromethium, 50, WHItems.entanglement, 50, WHItems.armorAlloy, 100);
                    }},
                    new AssemblerUnitPlan(WHUnitTypes.M4C, 60f * 40f, PayloadStack.list(WHUnitTypes.M4A, 1)) {{
                        itemReq = with(WHItems.sealedPromethium, 100, WHItems.armorAlloy, 100);
                    }},
                    new AssemblerUnitPlan(WHUnitTypes.M4D, 60f * 40f, PayloadStack.list(WHUnitTypes.M4A, 1)) {{
                        itemReq = with(WHItems.culverCrystal, 70, WHItems.armorAlloy, 100);
                    }}
            );
            areaSize = 8;

            consumePower(1500 / 60f);
            consumeLiquid(Liquids.cryofluid, 30 / 60f);
        }};

        serpuloT6Assembler = new ConfigurableUnitAssembler("t6-assembler") {{
            requirements(Category.units, with(Items.silicon, 6000, Items.thorium, 3000, Items.plastanium, 1500, Items.phaseFabric, 1500, Items.surgeAlloy, 1500));
            size = 8;
            droneType = WHUnitTypes.t6AssemblyDrone;
            plans.addAll(
                    new AssemblerUnitPlan(WHUnitTypes.airS6, 60f * 240f, PayloadStack.list(UnitTypes.eclipse, 1)) {{
                        itemReq = with(Items.silicon, 2400, Items.plastanium, 2000, Items.surgeAlloy, 1000, Items.phaseFabric, 1000);
                    }},
                    new AssemblerUnitPlan(WHUnitTypes.airSGreen6, 60f * 240f, PayloadStack.list(UnitTypes.oct, 1)) {{
                        itemReq = with(Items.silicon, 2000, Items.plastanium, 1500, Items.surgeAlloy, 1000, Items.phaseFabric, 1400);
                    }},
                    new AssemblerUnitPlan(WHUnitTypes.mechaS6, 60f * 240f, PayloadStack.list(UnitTypes.reign, 1)) {{
                        itemReq = with(Items.silicon, 2000, Items.plastanium, 1500, Items.surgeAlloy, 1500, Items.phaseFabric, 1000);
                    }},
                    new AssemblerUnitPlan(WHUnitTypes.mechaSGreen6, 60f * 240f, PayloadStack.list(UnitTypes.corvus, 1)) {{
                        itemReq = with(Items.silicon, 2000, Items.plastanium, 1500, Items.surgeAlloy, 1200, Items.phaseFabric, 1200);
                    }},
                    new AssemblerUnitPlan(WHUnitTypes.meshSPurple6, 60f * 240f, PayloadStack.list(UnitTypes.toxopid, 1)) {{
                        itemReq = with(Items.silicon, 2000, Items.plastanium, 1300, Items.surgeAlloy, 1300, Items.phaseFabric, 1300);
                    }},
                    new AssemblerUnitPlan(WHUnitTypes.navyS6, 60f * 150f, PayloadStack.list(UnitTypes.omura, 1)) {{
                        itemReq = with(Items.silicon, 2000, Items.plastanium, 1600, Items.surgeAlloy, 1600, Items.phaseFabric, 1300);
                    }},
                    new AssemblerUnitPlan(WHUnitTypes.navySGreen6, 60f * 240f, PayloadStack.list(UnitTypes.navanax, 1)) {{
                        itemReq = with(Items.silicon, 2000, Items.plastanium, 1600, Items.surgeAlloy, 1400, Items.phaseFabric, 1400);
                    }}
            );
            areaSize = 16;

            consumePower(3000 / 60f);
            consumeLiquid(Liquids.cryofluid, 360 / 60f);
        }};


        //Walls
        primarySteelWall = new Wall("primary-steel-wall") {{
            requirements(Category.defense, with(WHItems.manganese, 6, Items.graphite, 4));
            health = 550;
            armor = 3;
        }};

        largePrimarySteelWall = new Wall("large-primary-steel-wall") {{
            requirements(Category.defense, ItemStack.mult(primarySteelWall.requirements, 4));
            health = 550 * 4 + 500;
            size = 2;
            armor = 3;
        }};

        improvedSteelWall = new Wall("improved-steel-wall") {{
            requirements(Category.defense, with(WHItems.manganeseSteel, 6, Items.plastanium, 4, Items.carbide, 4));
            health = 1400;
            armor = 6;

            absorbLasers = true;
        }};

        largeImprovedSteelWall = new Wall("large-improved-steel-wall") {{
            requirements(Category.defense, ItemStack.mult(improvedSteelWall.requirements, 4));
            health = 1400 * 4 + 600;
            size = 2;
            armor = 6;

            absorbLasers = true;
        }};

        heavySteelWall = new ReactionArmorWall("heavy-steel-wall") {{
            requirements(Category.defense, with(WHItems.molybdenumAlloy, 10, Items.carbide, 15));
            health = 3000;
            frequency = 20;
            armor = 15;
            immunityAccount = 2;
            chanceDeflect = 30;
        }};

        largeHeavySteelWall = new ReactionArmorWall("large-heavy-steel-wall") {{
            requirements(Category.defense, with(WHItems.molybdenumAlloy, 40, Items.carbide, 60, Items.surgeAlloy, 20));
            health = 3000 * 4 + 2000;
            size = 2;
            armor = 20;
            frequency = 15;
            immunityAccount = 3;
            chanceDeflect = 30;
        }};

        heavySteelDoor = new AutoDoor("heavy-steel-door") {{
            requirements(Category.defense, with(Items.silicon, 50, WHItems.ceramite, 40, Items.carbide, 40, WHItems.molybdenum, 50));
            health = 2500 * 4 + 1500;
            size = 2;
            armor = 22;
            chanceDeflect = 30;
        }};

        ceramiteWall = new ReactionArmorWall("ceramite-wall") {{
            requirements(Category.defense, with(WHItems.ceramite, 10, Items.tungsten, 10));
            health = 1800;
            armor = 6;
            insulated = true;
            absorbLasers = true;

            frequency = 20;
            immunityAccount = 2;
        }};

        largeCeramiteWall = new ReactionArmorWall("large-ceramite-wall") {{
            requirements(Category.defense, with(WHItems.ceramite, 40, Items.tungsten, 40, WHItems.manganeseSteel, 20));
            health = 8000;
            armor = 10;
            size = 2;
            insulated = true;
            absorbLasers = true;

            frequency = 20;
            immunityAccount = 3;
        }};

        ceramiteDoor = new AutoDoor("ceramite-door") {{
            requirements(Category.defense, with(Items.plastanium, 30, WHItems.ceramite, 40, Items.tungsten, 40, WHItems.manganeseSteel, 15));
            health = 7500;
            size = 2;
            armor = 12;
            insulated = true;
            absorbLasers = true;
        }};

        refineCeramiteWall = new ReactionArmorWall("refine-ceramite-wall") {{
            requirements(Category.defense, with(WHItems.refineCeramite, 10, WHItems.molybdenumAlloy, 5));
            health = 5500;
            armor = 8;
            insulated = true;
            frequency = 20;
            immunityAccount = 4;
            shareDamage = true;
            maxShareStep = 1;
            lightningChance = 0.1f;
            lightningLength = 12;
            lightningDamage = 75;
            lightningColor = WHItems.refineCeramite.color.cpy();
        }};

        largeRefineCeramiteWall = new ReactionArmorWall("large-refine-ceramite-wall") {{
            requirements(Category.defense, with(WHItems.refineCeramite, 40, WHItems.molybdenumAlloy, 25));
            health = 24000;
            size = 2;
            armor = 15;
            insulated = true;
            frequency = 10;
            immunityAccount = 3;
            shareDamage = true;
            maxShareStep = 2;
            lightningChance = 0.1f;
            lightningLength = 18;
            lightningDamage = 75;
            lightningColor = WHItems.refineCeramite.color.cpy();
        }};

        promethiumChargeWall = new ReactionArmorShieldWall("promethium-charge-wall") {{
            requirements(Category.defense, with(WHItems.refineCeramite, 70, WHItems.sealedPromethium, 60, WHItems.protocolChip, 50));
            health = 13000;
            size = 2;
            frequency = 10;
            immunityAccount = 4;
            shareDamage = false;
            shieldHealth = 8000;
            breakCooldown = 60 * 15f;
            regenSpeed = 800 / 60f;
            chanceDeflect = 75f;

            outputsPower = false;
            hasPower = true;
            consumesPower = true;
            conductivePower = true;

            consumePower(100 / 60f);
        }};

        denseExplosionProofWall = new ReactionArmorShieldWall("dense-explosion-proof-wall") {{
            requirements(Category.defense, with(WHItems.adamantium, 80, WHItems.refineCeramite, 120, WHItems.sealedPromethium, 60, WHItems.protocolChip, 20));
            health = 28000;
            size = 2;
            frequency = 10;
            immunityAccount = 2;
            shareDamage = true;
            maxShareStep = 2;
            shieldHealth = 12000;
            breakCooldown = 60 * 20f;
            regenSpeed = 1200 / 60f;
            /*insulated = true;*/

            outputsPower = false;
            hasPower = true;
            consumesPower = true;
            conductivePower = true;

            consumePower(180 / 60f);
        }};

        //Turrets

        Spike = new WHItemTurret("Spike") {{
            requirements(Category.turret, with(WHItems.manganese, 30));

            health = 300;
            depositCooldown = 2.0f;

            reload = 30;
            range = 185;
            shootCone = 8f;
            inaccuracy = 1.5f;
            rotateSpeed = 10f;

            recoil = 0.5f;
            shootY = 14 / 4f;

            shootSound = Sounds.shootDuo;
            ammoUseEffect = Fx.casing1;

            liquidCapacity = 30;
            coolant = consumeCoolant(0.1f);
            coolantMultiplier = 10f;

            shoot = new ShootAlternate(4 / 4f) {{
                shots = 2;
                shotDelay = 8f;
            }};

            ammoPerShot = 2;
            maxAmmo = 10;

            drawer = new DrawTurret(WarHammerMod.name("turret-"));

            ammo(
                    WHItems.manganese, WHBullets.SpikeBulletManganese,
                    WHItems.chromium, WHBullets.SpikeBulletChromium,
                    Items.silicon, WHBullets.SpikeBulletSilicon,
                    Items.graphite, WHBullets.SpikeBulletGraphite
            );
        }};

        Ray = new PowerTurret("Ray") {
            {
                requirements(Category.turret, with(WHItems.manganeseSteel, 20, Items.graphite, 20));

                fogRadiusMultiplier = 0.35f;
                health = 300;
                size = 1;
                outlineColor = WHPal.Outline;
                outlineRadius = 3;
                squareSprite = false;

                range = 200;
                reload = 60;
                inaccuracy = 0f;
                rotateSpeed = 8f;

                recoil = 0.5f;
                shootY = 10 / 4f;

                shootSound = Sounds.shootLaser;

                liquidCapacity = 30;
                coolantMultiplier = 10f;
                coolant = consumeCoolant(0.1f);
                consumePower(180 / 60f);

                drawer = new DrawTurret(WarHammerMod.name("turret-"));

                shootType = WHBullets.RayBullet;
            }

            @Override
            public void init() {
                WHItemTurret.intTurret(this);
                super.init();
            }
        };


        Crush = new WHItemTurret("Crush") {{
            requirements(Category.turret, with(WHItems.manganese, 25, WHItems.chromium, 20));

            size = 2;
            health = 700;

            range = 180;
            reload = 20;
            rotateSpeed = 5;
            inaccuracy = 3;
            xRand = 0.1f;
            shootCone = 10f;

            recoilTime = 15;
            recoil = 0.5f;

            heatColor = Pal.turretHeat;

            shootSound = Sounds.shootCyclone;

            maxAmmo = 30;
            ammoPerShot = 2;

            liquidCapacity = 25;
            coolantMultiplier = 4;
            coolant = consumeCoolant(0.2f);

            drawer = new DrawTurret(WarHammerMod.name("turret-")) {{
                parts.add(new RegionPart("-barrel") {{
                    mirror = false;
                    under = true;
                    heatColor = Pal.turretHeat;
                    progress = PartProgress.recoil;
                    moveY = -1.5f;
                }});
            }};

            ammo(
                    WHItems.manganese, WHBullets.CrushBulletManganese,
                    Items.metaglass, WHBullets.CrushBulletMetaGlass,
                    Items.plastanium, WHBullets.CrushBulletPlastanium);
        }};

        AutoGun = new WHItemTurret("Auto-gun") {{
            requirements(Category.turret, with(Items.graphite, 30, Items.silicon, 50, WHItems.manganeseSteel, 20));

            size = 2;
            health = 700;
            outlineColor = WHPal.Outline;

            range = 240;
            reload = 56;
            rotateSpeed = 1;
            inaccuracy = 3;
            xRand = 0.1f;

            recoil = 1f;
            recoilTime = 20f;

            heatColor = WHPal.Heat;

            ammoUseEffect = Fx.casing3;

            ammoPerShot = 2;
            maxAmmo = 16;

            shoot = new ShootAlternate() {{
                barrels = 2;
                spread = 6f;
                shots = 2;
                shotDelay = 10;
            }};

            recoils = 2;

            shootSound = shootSpectre;

            liquidCapacity = 25;
            coolantMultiplier = 4;
            coolant = consumeCoolant(0.2f);

            drawer = new DrawMulti(new DrawTurret(WarHammerMod.name("turret-")) {{
                for (int i = 0; i < 2; i++) {
                    int f = i;
                    parts.add(new RegionPart("-barrel-" + (i == 0 ? "l" : "r")) {{
                        progress = PartProgress.recoil;
                        recoilIndex = f;
                        under = true;
                        moveY = -1.5f;
                    }});
                }
            }});

            ammo(
                    Items.graphite, WHBullets.AutoGunGraphite,
                    WHItems.chromium, WHBullets.AutoGunChromium,
                    WHItems.manganeseSteel, WHBullets.AutoGunManganeseSteel,
                    WHItems.combustible, WHBullets.AutoGunCombustible,
                    Items.tungsten, WHBullets.AutoGunTungsten
            );
        }};

        Laser = new LaserBeamTurret("Laser") {
            {
                requirements(Category.turret, with(Items.silicon, 150, Items.plastanium, 80, Items.carbide, 25, WHItems.manganeseSteel, 80));

                size = 3;
                outlineColor = WHPal.Outline;

                reload = 180;
                rotateSpeed = 4;
                range = 350;
                shootCone = 3;

                shootY = 19f / 4f;

                heatColor = Heat;

                shootSound = WHSounds.boomLaser;

                liquidCapacity = 60;

                drawer = new DrawTurret(WarHammerMod.name("turret-"));

                coolantMultiplier = 1.5f;
                coolant = consumeCoolant(20 / 60f);
                consumePower(450 / 60f);

                shootDuration = 120;
                firingMoveFract = 0.2f;

                shootType = new PointLaserBeamBulletType(100) {{
                    length = 280;
                    colors = new Color[]{
                            Color.valueOf("FF6947FF").a(0.55f),
                            Color.valueOf("FF8B37FF").a(0.7f),
                            Color.valueOf("FEB938FF").a(0.8f),
                            Color.valueOf("F6FF66FF"),
                            Color.white
                    };
                    splashDamage = 80;
                    splashDamageRadius = 36;
                    damageInterval = 6;
                    fadeTime = 24f;
                    extensionSpeed = 1.15f;
                    buildingDamageMultiplier = 0.1f;
                    beamEffect = WHFx.square(30, Pal.lightOrange, 3, 15, 5);
                    hitEffect = WHFx.hitSpark(30, Pal.lightOrange, 4, splashDamageRadius, 1, 7f);
                }};

                cost = WHLiquids.swageWater;
                costMount = 20 / 60f;
            }
        };

        Blaze = new ContinuousTurret("Blaze") {
            {
                requirements(Category.turret, with(WHItems.cobaltNitride, 60, Items.carbide, 80, WHItems.manganeseSteel, 50, Items.plastanium, 100));

                size = 3;

                float r = range = 216;

                outlineColor = WHPal.Outline;

                drawer = new DrawTurret(WarHammerMod.name("turret-"));

                scaleDamageEfficiency = true;

                shootCone = 10;

                shootWarmupSpeed = 0.1f;

                shootSound = Sounds.none;
                loopSoundVolume = 1f;
                loopSound = Sounds.beamLustre;

                aimChangeSpeed = 5;

                rotateSpeed = 5;

                unitSort = UnitSorts.farthest;

                shootY = 16 / 4f;

                shootType = new PointLaserBulletType() {
                    {
                        damage = 150;
                        damageInterval = 6;
                        buildingDamageMultiplier = 0.1f;
                        armorMultiplier = 2;
                        trailColor = hitColor = WHPal.SkyBlue.cpy().lerp(Color.white, 0.3f);
                        trailLength = 10;
                        trailWidth = 2;
                        beamEffect = Fx.none;
                    }

                    public final float width = 7;

                    @Override
                    public void update(Bullet b) {
                        super.update(b);
                        if (b.owner instanceof BlazeBuild tu) {
                            b.fdata = tu.charge;
                            b.damage = damage * b.fdata;
                        }
                        Color c = trailColor.cpy().lerp(ShootOrange, b.fdata);
                        if (b.timer(3, 10)) {
                            Effect t = WHFx.hitSpark(30, c, 3 + Mathf.round(3 * b.fdata), 20, 1.3f, 5);
                            t.at(b.aimX, b.aimY, c);
                            if (b.fdata > 0.5f) t.at(b.x, b.y, c);
                        }
                    }

                    @Override
                    public void drawTrail(Bullet b) {
                        if (trailLength > 0 && b.trail != null) {
                            float z = Draw.z();
                            Draw.z(z - 0.0001f);
                            Color c = trailColor.cpy().lerp(ShootOrange, b.fdata);
                            b.trail.draw(c, trailWidth);
                            Draw.z(z);
                        }
                    }

                    @Override
                    public void draw(Bullet b) {
                        if (b.owner instanceof BlazeBuild) {
                            Color c = hitColor.cpy().lerp(ShootOrange, b.fdata);
                            Color[] colors = {c.a(0.3f), c.a(0.7f), c.a(1), Color.white};
                            float fadeTime = 8f;
                            float fout2 = b.time > b.lifetime - fadeTime ? 1f - (b.time - (lifetime - fadeTime)) / fadeTime : 1f;
                            for (int i = 0; i < colors.length; i++) {
                                Draw.color(colors[i]);
                                WHLines.basicLaser(b.x, b.y, b.aimX, b.aimY, width * fout2 * b.fslope() * (1 - i * 0.12f) * (1f - oscMag + Mathf.absin(Time.time, oscScl, oscMag)));
                            }

                            Draw.z(Layer.bullet);
                            Draw.color(c);
                            Lines.stroke(2 * fout2 * (1 + Mathf.sin(Time.time, 12, 0.3f)));
                            float num = 3;
                            float charge = b.fdata;
                            float phaseOffset = 360 / num;
                            rand.setSeed(b.id);
                            for (int i = 0; i < num; i++) {
                                float a = phaseOffset * i + Time.time * 0.5f;
                                Tmp.v1.trns(a, (1 - charge) * width + width / num);
                                float lx =/* Mathf.lerp(b.x, b.aimX, charge)*/ +b.aimX + Tmp.v1.x,
                                        ly = b.aimY + Tmp.v1.y;
                                float random = rand.random(0.5f, 1f);
                                Drawn.drawSine2Modifier(b.x + Tmp.v1.x, b.y + Tmp.v1.y, lx, ly,
                                        -Time.time * 0.7f * random, 8, 0.8f,
                                        phaseOffset * Mathf.degreesToRadians, width * 3f * (1 - 0.6f * charge) * random,
                                        /*b.dst(b.aimX,b.aimY)*/ r / 10, ((x1, y1) -> {
                                            Fill.circle(x1, y1, Lines.getStroke());
                                        }));
                                Fill.circle(lx, ly, Lines.getStroke());
                            }
                        }
                        Draw.reset();
                    }
                };

                consumeLiquid(Liquids.hydrogen, 45 / 2f / 60f);
                consumePower(800 / 60f);
            }

            @Override
            public void init() {
                super.init();
                buildType = BlazeBuild::new;
            }

            public class BlazeBuild extends ContinuousTurretBuild {
                public float charge = 0;
                public final float warmupTime = 180;

                @Override
                protected void updateBullet(BulletEntry entry) {
                    super.updateBullet(entry);
                    if (isShooting() && hasAmmo()) {
                        charge = Mathf.approachDelta(charge, 1, 1 / warmupTime * timeScale);
                    } else charge = Mathf.approachDelta(charge, 0, 0.1f);
                    entry.bullet.fdata = charge;
                }

                @Override
                public void read(Reads read, byte revision) {
                    super.read(read, revision);
                    charge = read.f();
                }

                @Override
                public void write(Writes write) {
                    super.write(write);
                    write.f(charge);
                }
            }
        };

        Lcarus = new EnhancedPowerTurret("Lcarus") {{
            requirements(Category.turret, with(Items.silicon, 100, WHItems.manganeseSteel, 60, WHItems.cobaltNitride, 25, Items.metaglass, 80));

            size = 3;
            range = 300;
            shootCone = 20;
            reload = 90f;

            recoil = 2;

            shootSound = shootLancer;

            liquidCapacity = 60;

            drawer = new DrawTurret(WarHammerMod.name("turret-")) {{
                parts.add(
                        new RegionPart("-side") {{
                            mirror = false;
                            moveY = -6 / 8f;
                            heatColor = WHPal.Heat.cpy().lerp(WHPal.SkyBlue, 0.5f);
                            heatProgress = PartProgress.heat;
                        }},
                        new RegionPart("-barrel") {{
                            mirror = false;
                            moveY = -12 / 8f;
                            under = true;
                            heatColor = WHPal.Heat.cpy().lerp(WHPal.SkyBlue, 0.5f);
                            heatProgress = PartProgress.heat;
                        }}
                );
            }};

            ammoPerShot = 2;
            maxAmmo = 10;

            coolantMultiplier = 2;
            coolant = consumeCoolant(20 / 60f);
            consumePower(500 / 60f);

            shootType = WHBullets.LcarusBullet;
            enhance(WHItems.cobaltNitride, WHBullets.LcarusBulletEnhanced,
                    new ShootPattern() {{
                        shotDelay = 10;
                        shots = 2;
                    }});
        }};

        SSWord = new WHItemTurret("S-sword") {{
            requirements(Category.turret, with(WHItems.manganeseSteel, 60, Items.silicon, 150, Items.plastanium, 80, WHItems.cobaltNitride, 25));

            size = 3;
            fogRadiusMultiplier = 0.35f;
            squareSprite = false;
            outlineColor = WHPal.Outline;
            outlineRadius = 3;

            range = 420;
            reload = 160f;
            rotateSpeed = 2f;

            recoil = 2;

            cooldownTime = 120;
            heatColor = Pal.turretHeat;

            shootSound = shootMissile;

            maxAmmo = 50;
            ammoPerShot = 4;

            drawer = new DrawTurret(WarHammerMod.name("turret-"));

            shoot = new ShootBarrel() {{
                shots = 6;
                shotDelay = 4;
                barrels = new float[]{
                        -29 / 4f, 42 / 4f, 0,
                        -13 / 4f, 42 / 4f, 0,
                        29 / 4f, 42 / 4f, 0,
                        13 / 4f, 42 / 4f, 0,
                };
            }};

            shootY = 0f;

            drawMinRange = true;

            minRange = 80;
            inaccuracy = 9;
            shootCone = 30;
            velocityRnd = 0.03f;

            liquidCapacity = 60;
            coolantMultiplier = 6f;
            coolant = consumeCoolant(20 / 60f);

            ammo(
                    WHItems.manganeseSteel, WHBullets.SSWordMnSteel,
                    Items.plastanium, WHBullets.SSWordPlastanium,
                    WHItems.combustible, WHBullets.SSWordCombustible,
                    Items.carbide, WHBullets.SSWordCarbide,
                    Items.tungsten, WHBullets.SSWordTungsten
            );
        }};


        Blade = new WHItemTurret("Blade") {{
            requirements(Category.turret, with(Items.carbide, 80, WHItems.uranium, 80, WHItems.cobaltNitride, 35));

            size = 3;
            reload = 15;
            range = 240;
            rotateSpeed = 10f;
            inaccuracy = 10f;
            shootCone = 30f;

            recoil = 1.5f;
            recoilTime = 15;
            shootY = 44 / 4f;

            shootSound = Sounds.shootCyclone;

            shoot = new ShootBarrel() {{
                barrels = new float[]{
                        0f, 1f, 0f,
                        14 / 4f, 0f, 0f,
                        -14 / 4f, 0f, 0f,
                };
            }};

            recoils = 3;

            drawer = new DrawTurret(WarHammerMod.name("turret-")) {{
                for (int i = 3; i > 0; i--) {
                    int f = i;
                    parts.add(new RegionPart("-barrel" + i) {{
                        progress = PartProgress.recoil;
                        recoilIndex = f - 1;
                        under = true;
                        moveY = -4f;
                    }});
                }
            }};

            coolantMultiplier = 4f;
            coolant = consumeCoolant(20 / 60f);

            ammo(
                    WHItems.manganeseSteel, WHBullets.BladeMnSteel,
                    Items.plastanium, WHBullets.BladePlastanium,
                    Items.carbide, WHBullets.BladeCarbide,
                    WHItems.ceramite, WHBullets.BladeCeramite
            );
            limitRange(5);
        }};


        Torrent = new LiquidTurret("Torrent") {
            {
                requirements(Category.turret, with(Items.metaglass, 150, Items.plastanium, 100, WHItems.manganeseSteel, 80));

                size = 3;
                fogRadiusMultiplier = 0.3f;
                outlineColor = WHPal.Outline;
                outlineRadius = 3;
                squareSprite = false;

                reload = 2f;
                velocityRnd = 0.1f;
                inaccuracy = 4f;
                shootCone = 45f;
                range = 220f;

                recoil = 1f;
                shootY = 38 / 4f;

                shootEffect = Fx.shootLiquid;

                liquidCapacity = 120f;

                ammo(
                        WHLiquids.swageWater, new LiquidBulletType(WHLiquids.swageWater) {{
                            speed = 4f;
                            knockback = 1.7f;
                            puddleSize = 8f;
                            orbSize = 4f;
                            drag = 0.002f;
                            ammoMultiplier = 0.5f;
                            statusDuration = 60f * 4f;
                            damage = 0.2f;
                            layer = EFFECT_BOTTOM;
                            limitRange(this, 5);
                        }},
                        Liquids.water, new LiquidBulletType(Liquids.water) {{
                            speed = 4f;
                            knockback = 1.7f;
                            puddleSize = 8f;
                            orbSize = 4f;
                            drag = 0.002f;
                            ammoMultiplier = 2;
                            statusDuration = 60f * 4f;
                            damage = 0.2f;
                            layer = EFFECT_BOTTOM;
                            limitRange(this, 5);
                        }},
                        Liquids.slag, new LiquidBulletType(Liquids.slag) {{
                            speed = 4f;
                            knockback = 1.3f;
                            puddleSize = 8f;
                            orbSize = 4f;
                            damage = 4.75f;
                            drag = 0.004f;
                            ammoMultiplier = 0.5f;
                            statusDuration = 60f * 4f;
                            limitRange(this, 5);
                        }},
                        Liquids.cryofluid, new LiquidBulletType(Liquids.cryofluid) {{
                            speed = 4f;
                            knockback = 1.3f;
                            puddleSize = 8f;
                            orbSize = 4f;
                            drag = 0.001f;
                            ammoMultiplier = 0.5f;
                            statusDuration = 60f * 4f;
                            damage = 0.2f;
                            limitRange(this, 5);
                        }},
                        Liquids.oil, new LiquidBulletType(Liquids.oil) {{
                            speed = 4f;
                            knockback = 1.3f;
                            puddleSize = 8f;
                            orbSize = 4f;
                            drag = 0.001f;
                            ammoMultiplier = 0.5f;
                            statusDuration = 60f * 4f;
                            damage = 0.2f;
                            layer = EFFECT_BOTTOM;
                            limitRange(this, 5);
                        }}
                );

                drawer = new DrawMulti(new DrawTurret(WarHammerMod.name("turret-")));
                flags = EnumSet.of(BlockFlag.turret, BlockFlag.extinguisher);
            }

            @Override
            public void init() {
                armor = 3 * size;
                depositCooldown = size * 0.5f + 1;

                buildCostMultiplier = Mathf.clamp(5 - size * 0.7f, 1.5f, 6);

                scaledHealth = 10 * size * size + 20 * size;

                super.init();
            }
        };


       /* Shard = new ShootMatchTurret("Shard"){{
            requirements(Category.turret, with(Items.tungsten, 120, Items.plastanium, 60, WHItems.resonantCrystal, 25, WHItems.molybdenumAlloy, 25));

            buildCostMultiplier = 5f;
            health = 3000;
            armor = 5;
            size = 3;
            reload = 180f;
            range = 200f;
            maxAmmo = 20;
            ammoPerShot = 4;
            recoilTime = 30f;
            recoil = 3f;
            shootY = 9f;
            cooldownTime = 160f;
            heatColor = Pal.turretHeat;
            shootSound = shootMissile;
            ammoUseEffect = Fx.casing2Double;
            xRand = 0.2f;
            inaccuracy = 3f;
            rotateSpeed = 3f;
            velocityRnd = 0.1f;

            drawer = new DrawTurret(WarHammerMod.name("turret-")){{
                parts.add(new RegionPart("-part1"){{
                    mirror = false;
                    heatColor = Pal.turretHeat;
                    progress = PartProgress.reload;
                    moveY = 1.5f;
                }});
            }};

            coolant = consumeCoolant(30 / 60f);
            coolantMultiplier = 3f;

            shoot = new ShootMulti(
            new ShootAlternate(8.6f),
            new ShootHelix(6, 0.5f){{
                shotDelay = 4;
                shots = 4;
                offset = Mathf.PI * 0.25f;
            }}
            );
            ammo(
            Items.tungsten, WHBullets.ShardTungsten,
            WHItems.molybdenumAlloy, WHBullets.ShardMolybdenumAlloy,
            WHItems.refineCeramite, WHBullets.ShardRefineCeramite);

            shooter(WHItems.molybdenumAlloy,
            new ShootMulti(new ShootAlternate(8.6f),
            new ShootSpread(8, 10f){{
                shotDelay = 4;
                firstShotDelay = 60f;
            }}));
            shooter(WHItems.refineCeramite,
            new ShootMulti(new ShootAlternate(8.6f),
            new ShootSpread(6, 8f)));

        }};*/

        Torch = new WHItemTurret("Torch") {{
            requirements(Category.turret, with(WHItems.manganeseSteel, 70, Items.carbide, 80, Items.plastanium, 100, Items.silicon, 130));

            size = 4;
            reload = 75;
            range = 350;
            rotateSpeed = 5f;
            inaccuracy = 1f;
            shootCone = 20f;

            targetGround = false;

            shootY = 61 / 4f;
            recoilTime = 40;
            recoil = 2.5f;
            recoils = 2;

            heatColor = Heat;

            ammoUseEffect = Fx.casing4;

            ammoPerShot = 4;
            maxAmmo = 32;

            liquidCapacity = 120;

            drawer = new DrawMulti(new DrawTurret(WarHammerMod.name("turret-")) {{
                parts.add(new RegionPart("-barrel") {{
                    heatProgress = progress = PartProgress.recoil;
                    under = true;
                    moveY = -6f;
                }});
            }});

            coolantMultiplier = 2f;
            coolant = consumeCoolant(20 / 60f);

            ammo(
                    Items.plastanium, WHBullets.TorchPlastanium,
                    Items.carbide, WHBullets.TorchCarbide,
                    WHItems.uranium, WHBullets.TorchUranium,
                    WHItems.ceramite, WHBullets.TorchCeramite
            );
        }};

        Prevent = new WHItemTurret("Prevent") {{
            requirements(Category.turret, with(
                    WHItems.uranium, 150, WHItems.manganeseSteel, 150, WHItems.armorAlloy, 80, WHItems.cobaltNitride, 60));

            size = 4;
            reload = 12;
            range = 316;
            rotateSpeed = 3f;

            shootY = 54 / 4f;

            maxAmmo = 30;
            ammoPerShot = 2;

            shoot = new ShootAlternate() {{
                barrels = 2;
                spread = 36 / 4f;
            }};

            recoilTime = 8;
            recoil = 2.5f;

            liquidCapacity = 120;

            heatColor = SkyBlue.cpy().lerp(Pal.slagOrange, 0.3f);

            inaccuracy = 2f;

            recoils = 2;

            shootSound = shootSpectre;
            ammoUseEffect = Fx.casing3Double;

            drawer = new DrawMulti(new DrawTurret(WarHammerMod.name("turret-")) {{
                for (int i = 0; i < 2; i++) {
                    int f = i;
                    parts.add(new RegionPart("-barrel-" + (i == 0 ? "l" : "r")) {{
                        heatProgress = progress = PartProgress.recoil;
                        recoilIndex = f;
                        under = true;
                        moveY = -4f;
                    }});
                }
            }});

            coolantMultiplier = 2.5f;
            coolant = consumeCoolant(30 / 60f);

            ammo(
                    WHItems.chromium, WHBullets.PreventChromium,
                    Items.tungsten, WHBullets.PreventTungsten,
                    WHItems.uranium, WHBullets.PreventUranium,
                    Items.carbide, WHBullets.PreventCarbide,
                    WHItems.armorAlloy, WHBullets.PreventArmorAlloy,
                    WHItems.combustible, WHBullets.PreventCombustible
            );
        }};

        Vortex = new LiquidTurret("Vortex") {
            {
                requirements(Category.turret, with(Items.metaglass, 250, Items.plastanium, 150, Items.tungsten, 200, WHItems.ceramite, 150));

                size = 4;
                outlineColor = WHPal.Outline;
                outlineRadius = 3;

                reload = 3f;
                shoot.shots = 3;

                squareSprite = false;

                velocityRnd = 0.1f;
                inaccuracy = 4f;
                shootCone = 45f;

                recoil = 1f;

                shootEffect = Fx.shootLiquid;

                liquidCapacity = 120f;

                float r = range = 300;

                fogRadiusMultiplier = 0.3f;

                ammo(
                        WHLiquids.swageWater, new LiquidBulletType(WHLiquids.swageWater) {{
                            lifetime = r / 4f;
                            speed = 4f;
                            knockback = 1.7f;
                            puddleSize = 8f;
                            orbSize = 4f;
                            drag = 0.002f;
                            ammoMultiplier = 0.3f;
                            statusDuration = 60f * 4f;
                            damage = 0.2f;
                            layer = EFFECT_BOTTOM;
                        }},
                        Liquids.water, new LiquidBulletType(Liquids.water) {{
                            lifetime = r / 4f;
                            speed = 4f;
                            knockback = 1.7f;
                            puddleSize = 8f;
                            orbSize = 4f;
                            drag = 0.002f;
                            ammoMultiplier = 1f;
                            statusDuration = 60f * 4f;
                            damage = 0.2f;
                            layer = EFFECT_BOTTOM;
                        }},
                        Liquids.slag, new LiquidBulletType(Liquids.slag) {{
                            lifetime = r / 4f;
                            speed = 4f;
                            knockback = 1.3f;
                            puddleSize = 8f;
                            orbSize = 4f;
                            damage = 4.75f;
                            drag = 0.004f;
                            ammoMultiplier = 0.3f;
                            statusDuration = 60f * 4f;
                        }},
                        Liquids.cryofluid, new LiquidBulletType(Liquids.cryofluid) {{
                            lifetime = r / 4f;
                            speed = 4f;
                            knockback = 1.3f;
                            puddleSize = 8f;
                            orbSize = 4f;
                            drag = 0.001f;
                            ammoMultiplier = 0.3f;
                            statusDuration = 60f * 4f;
                            damage = 0.2f;
                        }},
                        Liquids.oil, new LiquidBulletType(Liquids.oil) {{
                            lifetime = r / 4f;
                            speed = 4f;
                            knockback = 1.3f;
                            puddleSize = 8f;
                            orbSize = 4f;
                            drag = 0.001f;
                            ammoMultiplier = 0.3f;
                            statusDuration = 60f * 4f;
                            damage = 0.2f;
                            layer = EFFECT_BOTTOM;
                        }}
                );

                drawer = new DrawMulti(new DrawTurret(WarHammerMod.name("turret-")));
                flags = EnumSet.of(BlockFlag.turret, BlockFlag.extinguisher);
            }

            @Override
            public void init() {
                armor = 3 * size;
                depositCooldown = size * 0.5f + 1;

                buildCostMultiplier = Mathf.clamp(5 - size * 0.7f, 1.5f, 6);

                scaledHealth = 10 * size * size + 20 * size;

                super.init();
            }
        };

        HeavyHammer = new WHItemTurret("Heavy-hammer") {{
            requirements(Category.turret, with(WHItems.ceramite, 100, WHItems.uranium, 200,
                    Items.plastanium, 300, WHItems.armorAlloy, 150));

            size = 4;
            reload = 340;
            range = 400;
            rotateSpeed = 1.2f;

            targetAir = false;

            recoil = 3;
            recoilTime = 120;

            heatColor = WHPal.Heat;
            cooldownTime = 120;

            shootSound = shootTank;

            ammoPerShot = 8;
            maxAmmo = 40;

            reloadWhileCharging = false;

            shootWarmupSpeed = 0.07f;
            warmupMaintainTime = 240;
            shoot.firstShotDelay = 15f;

            ammoEjectBack = 53 / 4f;
            ammoUseEffect = new Effect(45f, e -> {
                color(Pal.lightOrange, Pal.lightishGray, Pal.lightishGray, e.fin());
                alpha(e.fout(0.5f));
                float rot = Math.abs(e.rotation);
                int i = -Mathf.sign(e.rotation + Mathf.randomSeedRange(e.id, 360f));
                float len = -(4f + e.finpow() * 13f);
                float lr = rot + Mathf.randomSeedRange(e.id + i + 6, 20f * e.fin()) * i;

                rect(Core.atlas.find("casing"),
                        e.x + trnsx(lr, len) + Mathf.randomSeedRange(e.id + i + 7, 3f * e.fin()),
                        e.y + trnsy(lr, len) + Mathf.randomSeedRange(e.id + i + 8, 3f * e.fin()),
                        4f, 10f,
                        rot - 90 + e.fin() * 20 * i
                );
            }).layer(Layer.bullet);

            drawer = new DrawMulti(new DrawTurret(WarHammerMod.name("turret-")) {{
                parts.addAll(
                        new RegionPart("-side") {{
                            mirror = true;
                            under = true;
                            moveY = -1;
                            moveX = 2 / 4f;
                            moveRot = -10;
                            heatColor = WHPal.Heat.cpy();
                            heatProgress = PartProgress.recoil;
                            progress = PartProgress.warmup;
                        }},
                        new RegionPart("-barrel") {{
                            moveY = -3;
                            progress = PartProgress.recoil;
                        }});
                parts.add(new RegionPart("-back") {{
                    under = true;
                    moveY = 0f;
                    progress = PartProgress.warmup;

                    moves.add(new PartMove(
                                    PartProgress.reload.compress(0f, 0.2f).curve(Interp.pow2Out),
                                    0f, -7f / 4f, 0f),
                            new PartMove(
                                    PartProgress.smoothReload.compress(0.21f, 0.9f).curve(Interp.smooth),
                                    0f, 7f / 4f, 0f
                            ));
                    children.addAll(
                            new RegionPart("-back-under") {{
                                layerOffset = -0.01f;
                                outline = false;
                            }},
                            new RegionPart("-back-ammo") {{
                                under = true;
                                layerOffset = -0.001f;
                                progress = PartProgress.reload.curve(Interp.pow2In).compress(0f, 0.9f);

                                colorTo = new Color(1f, 1f, 1f, 0f);
                                color = Color.white;
                                mixColorTo = WHItems.molybdenumAlloy.color;
                                mixColor = new Color(1f, 1f, 1f, 0f);
                                outline = false;
                            }}
                    );
                }});
            }});

            coolant = consumeCoolant(20 / 60f);
            coolantMultiplier = 3f;

            ammo(
                    WHItems.uranium, WHBullets.HeavyHammerUranium,
                    WHItems.ceramite, WHBullets.HeavyHammerCeramite,
                    WHItems.molybdenumAlloy, WHBullets.HeavyHammerMolybdenumAlloy
            );
        }};

        Flash = new SpeedupTurret("Flash") {
            {
                requirements(Category.turret, with(WHItems.manganeseSteel, 100, Items.carbide, 100,
                        WHItems.ceramite, 100, WHItems.entanglement, 75));

                maxSpeedupScl = 2;

                size = 4;

                inaccuracy = 3;
                reload = 75;
                rotateSpeed = 2;
                range = 320;
                xRand = 0.2f;

                recoil = 2;
                shootY = 10;

                shootSound = shootArc;

                liquidCapacity = 60;

                heatColor = WHPal.Heat.cpy().lerp(WHPal.SkyBlue, 0.5f);

                shoot = new ShootAlternate(13 / 2f) {{
                    shots = 1;
                }};

                velocityRnd = 0.1f;

                recoils = 2;
                recoilTime = 20;

                cooldownTime = 150;

                consumePower(1200 / 60f);
                coolant = consumeCoolant(20 / 60f);

                drawer = new DrawTurret(WarHammerMod.name("turret-")) {{
                    parts.add(
                            new RegionPart("-barrel-l") {{
                                recoilIndex = 0;
                                under = true;
                                moveY = -3;
                                heatColor = WHPal.Heat.cpy().lerp(WHPal.SkyBlue, 0.5f);
                                heatProgress = progress = PartProgress.recoil;
                            }},
                            new RegionPart("-barrel-r") {{
                                recoilIndex = 1;
                                under = true;
                                moveY = -3;
                                heatColor = WHPal.Heat.cpy().lerp(WHPal.SkyBlue, 0.5f);
                                heatProgress = progress = PartProgress.recoil;
                            }}, new RegionPart("-side") {{
                                mirror = true;
                                layerOffset = -0.01f;
                                moveY = -0.3f;
                                moveX = 2f * 4f / 3f;
                                moveRot = -30;
                                heatColor = WHPal.Heat.cpy().lerp(WHPal.SkyBlue, 0.5f);
                                heatProgress = PartProgress.heat;
                            }});
                }};

                shootType = new ChainLightingBulletType(80) {
                    {
                        armorMultiplier = 0.5f;
                        maxHit = 3;
                        chainRange = 60;
                        maxRange = length = 320;
                        hitColor = lightningColor = Pal.lancerLaser;
                        lightningDamage = 30;
                        lightning = 2;
                        lightningLengthRand = lightningLength = 4;
                        hitEffect = WHFx.lightningSpark;
                    }
                };
            }
        };

        Ionize = new WHItemTurret("Ionize") {{
            requirements(Category.turret, with(WHItems.cobalt, 300, WHItems.armorAlloy, 100,
                    WHItems.ceramite, 100, WHItems.entanglement, 50));

            size = 4;
            outlineRadius = 3;
            shoot.firstShotDelay = 120;

            reload = 360f;
            range = 400f;
            rotateSpeed = 2.5f;

            recoil = 4;
            shootY = 57 / 4f;

            cooldownTime = 110;

            shootSound = WHSounds.laser4;
            chargeSound = chargeLancer;

            maxAmmo = 6;
            ammoPerShot = 4;

            liquidCapacity = 100;
            coolantMultiplier = 3.5f;
            consumePower(1500 / 60f);
            coolant = consumeCoolant(30 / 60f);

            drawer = new DrawMulti(
                    new DrawTurret(WarHammerMod.name("turret-")) {{
                        parts.add(new RegionPart("-mid") {{
                            heatColor = WHPal.SkyBlueF.cpy();
                            layerOffset = -0.01f;
                        }});
                    }});

            ammo(
                    WHItems.entanglement, WHBullets.IonizeEntanglementBullet,
                    WHItems.resonantCrystal, WHBullets.IonizeResonantCrystalBullet);
        }};

        Viper = new EnhancedPowerTurret("Viper") {
            {
                requirements(Category.turret, with(WHItems.manganeseSteel, 200, Items.plastanium, 150, WHItems.armorAlloy, 100,
                        WHItems.ceramite, 100, WHItems.entanglement, 50));

                size = 4;
                reload = 180;
                float r = range = 360;

                recoil = 4;
                liquidCapacity = 100;
                coolantMultiplier = 2.5f;

                heatColor = WHPal.MnSteelColor.cpy().lerp(WHPal.Heat, 0.5f);
                cooldownTime = 110;
                hasItems = true;

                targetAir = false;
                reloadWhileCharging = false;
                rotateSpeed = 2;
                predictTarget = false;

                consumePower(1000 / 60f);
                coolant = consumeCoolant(30 / 60f);

                drawer =
                        new DrawTurret(WarHammerMod.name("turret-")) {{
                            parts.addAll(
                                    new RegionPart("-light") {{
                                        layer = EFFECT_MASK;
                                        colorTo = Heat;
                                        color = WHPal.MnSteelColor.cpy();
                                        progress = PartProgress.heat;
                                        outline = false;
                                    }},
                                    new RegionPart("-light") {{
                                        layer = EFFECT_MASK;
                                        color = WHPal.MnSteelColor.cpy();
                                        progress = PartProgress.constant(1f);
                                        outline = false;
                                    }},
                                    new RegionPart("-barrel") {{
                                        mirror = false;
                                        under = true;
                                        moveY = -2;
                                        heatColor = WHPal.Heat.cpy().lerp(WHPal.SkyBlue, 0.5f);
                                        progress = heatProgress = PartProgress.recoil;
                                    }});
                        }};
                shoot.firstShotDelay = 60f;

                maxAmmo = 4;
                ammoPerShot = 3;

                shootType = WHBullets.ViperBullet;
                enhancerItem = WHItems.resonantCrystal;
                enhancedBullet = WHBullets.ViperBulletEnhance;
            }
        };

        Thunder = new LaserBeamTurret("Thunder") {
            {
                requirements(Category.turret, with(WHItems.armorAlloy, 100, Items.plastanium, 300, WHItems.cobaltNitride, 100,
                        WHItems.ceramite, 250, WHItems.entanglement, 150));

                size = 4;
                reload = 360;
                rotateSpeed = 1.8f;

                recoil = 3;
                recoilTime = 180f;
                cooldownTime = 200;

                liquidCapacity = 60;
                float r = range = 450;
                shootCone = 3;

                unitSort = UnitSorts.mostShield;

                shootY = 19f / 4f;

                heatColor = Heat;

                shootSound = Sounds.shootMeltdown;
                loopSound = Sounds.beamMeltdown;

                coolantMultiplier = 1.5f;
                coolant = consumeCoolant(45 / 60f);
                consumePower(4000 / 60f);

                shootDuration = 240;

                firingMoveFract = 0.2f;

                drawer = new DrawTurret(WarHammerMod.name("turret-")) {{
                    parts.add(
                            new RegionPart("-barrel-l") {{
                                under = true;
                                x = y = 0f;
                                mirror = false;
                                moveX = -5f / 4f;
                                moveY = -11f / 4f;
                                heatColor = WHPal.SkyBlueF;
                                heatProgress = PartProgress.recoil;
                                progress = PartProgress.recoil;
                            }},
                            new RegionPart("-barrel-r") {{
                                under = true;
                                mirror = false;
                                x = y = 0f;
                                moveX = 5f / 4f;
                                moveY = -11f / 4f;
                                heatColor = WHPal.SkyBlueF;
                                heatProgress = PartProgress.recoil;
                                progress = PartProgress.recoil;
                            }}, new RegionPart("-under") {{
                                mirror = false;
                                layerOffset = -0.01f;
                                outline = false;
                            }});
                }};

                shootType = new LightningBeamBulletType() {{
                    damageInterval = 6;
                    lightningDamage = damage = 150;
                    sideDamage = 200;
                    sideDamageInterval = 15;

                    armorMultiplier = 0.75f;

                    lightColor = lightningColor = hitColor = SkyBlue;
                    length = r;
                    hitEffect = WHFx.square(30, SkyBlue, 2, 30, 5);
                }};
            }
        };

        Pyros = new HeatTurret("Pyros") {
            {
                requirements(Category.turret, with(WHItems.manganeseSteel, 200, WHItems.ceramite, 200,
                        WHItems.resonantCrystal, 150, WHItems.molybdenumAlloy, 150));

                size = 4;

                inaccuracy = 0;
                reload = 240;
                rotateSpeed = 2f;
                range = 400;
                velocityRnd = 0.1f;

                unitSort = UnitSorts.strongest;

                recoil = 5;
                recoilTime = 60;
                shootY = 12;

                heatColor = WHPal.Heat;
                cooldownTime = 110;

                shootSound = shootLancer;
                chargeSound = chargeLancer;

                liquidCapacity = 100;
                shoot.firstShotDelay = 60f;

                consumeLiquid(Liquids.slag, 60 / 60f);
                consumePower(2000 / 60f);

                drawer = new DrawMulti(new DrawTurret(WarHammerMod.name("turret-")));

                heatRequirement = 20;

                heatRequirements.addAll(80, 120);

                shootType = WHBullets.PyrosBullet;
                stageEnhancedBullets.addAll(
                        WHBullets.PyrosBulletEnhance1,
                        WHBullets.PyrosBulletEnhance2);
            }
        };

        Deflection = new BulletDefenseTurret("Deflection") {
            {
                requirements(Category.turret, with(WHItems.armorAlloy, 250,
                        WHItems.ceramite, 200, WHItems.sealedPromethium, 50));

                size = 4;

                shootWarmupSpeed = 0.1f;
                minWarmup = 0.8f;
                warmupMaintainTime = 120f;
            }

            @Override
            public void init() {
                WHItemTurret.intTurret(this);
                super.init();
            }
        };

        RoaringFlame = new ContinuousLiquidTurret("Roaring-flame") {
            {
                requirements(Category.turret, with(Items.carbide, 200,
                        WHItems.armorAlloy, 200, WHItems.ceramite, 200,
                        WHItems.molybdenumAlloy, 180, WHItems.sealedPromethium, 50));

                size = 5;

                float r = range = 250;

                rotateSpeed = 1.5f;

                targetInterval = 10f;
                newTargetInterval = 30f;

                shootY = 73 / 4f;

                shootWarmupSpeed = 0.06f;
                minWarmup = 0.88f;
                heatColor = WHPal.Heat;
                cooldownTime = 120f;

                loopSound = Sounds.shootSublimate;
                shootSound = Sounds.none;
                loopSoundVolume = 1f;

                liquidCapacity = 100;
                liquidConsumed = 25 / 60f;

                shoot = new ShootAlternate() {{
                    firstShotDelay = 20f;
                    barrels = 2;
                    spread = 38 / 4f;
                    shots = 2;
                }};

                drawer = new DrawMulti(new DrawTurret(WarHammerMod.name("turret-")) {{
                    parts.addAll(
                            new RegionPart("-barrel") {{
                                mirror = false;
                                under = true;
                                moveY = -5f;
                                heatColor = Pal.turretHeat;
                                heatProgress = PartProgress.recoil;
                            }},
                            new RegionPart("-side1") {{
                                mirror = true;
                                under = true;
                                moveX = -12 / 4f;
                                moveY = -6 / 4f;
                                heatColor = Pal.turretHeat;
                                heatProgress = PartProgress.warmup;
                            }},
                            new RegionPart("-side2") {{
                                mirror = true;
                                under = true;
                                moveX = -12 / 4f;
                                moveY = -6 / 4f;
                                heatColor = Pal.turretHeat;
                                heatProgress = PartProgress.warmup;
                            }}
                    );
                }});

                float smokeRadius = 12;
                ammo(
                        Liquids.hydrogen, new ContinuousFlameBulletType() {
                            {
                                damage = 50;
                                rangeChange = -24f;
                                length = r + rangeChange;
                                pierceCap = 2;
                                armorMultiplier = 0.5f;
                                buildingDamageMultiplier = 0.1f;
                                timescaleDamage = true;
                                width = 3;

                                colors = new Color[]{Color.valueOf("7A8EFFFF").a(0.55f), Color.valueOf("5E81FFFF").a(0.7f),
                                        Color.valueOf("3F83E0FF").a(0.8f), Color.valueOf("2EA1FFFF"), Color.white};

                                flareColor = Color.valueOf("2EA1FFFF");

                                lightColor = hitColor = flareColor;
                            }
                        },
                        Liquids.oil, new ContinuousFlameBulletType() {
                            {
                                damage = 65;
                                rangeChange = -16f;
                                length = r + rangeChange;
                                pierceCap = 3;
                                armorMultiplier = 0.5f;
                                buildingDamageMultiplier = 0.1f;
                                timescaleDamage = true;
                                width = 3;

                                colors = new Color[]{Color.valueOf("ec745855"), Color.valueOf("ec7458aa"), Color.valueOf("ff9c5a"), Color.white};

                                flareColor = Color.valueOf("ff9c5a");

                                lightColor = hitColor = flareColor;
                                trailRotation = true;
                                trailChance = 0.2f;
                                trailInterval = 5f;
                                trailEffect = new Effect(60, e -> {
                                    if (!WHSettings.effectEnabled()) return;
                                    if (!(e.data instanceof FlameTrailData data)) return;
                                    rand.setSeed(e.id);
                                    float trailRot = data.turret != null ? data.turret.rotation : e.rotation;
                                    randLenVectors(e.id, 1, e.fin() * data.length * rand.random(0.8f, 1f), trailRot, 1 + 2 * e.fout(), (x, y) -> {
                                        float size = e.fout() * smokeRadius * Mathf.curve(e.fin(), 0f, 0.4f);
                                        Draw.z(Layer.bullet - 0.01f);
                                        color(Color.lightGray.cpy().a(0.5f), Color.gray.a(0.5f), e.fin());
                                        Fill.circle(e.x + x, e.y + y, size);
                                    });
                                }).rotWithParent(true);
                            }

                            @Override
                            public void update(Bullet b) {
                                super.update(b);
                                updateTrailEffects(b);
                            }

                            @Override
                            public void updateTrailEffects(Bullet b) {
                                boolean canSpawn = trailMinVelocity <= 0f || b.vel.len2() >= trailMinVelocity * trailMinVelocity;

                                if (trailChance > 0 && canSpawn) {
                                    if (Mathf.chanceDelta(trailChance)) {
                                        if (trailSpread > 0) {
                                            Tmp.v1.rnd(Mathf.random(trailSpread));
                                        } else {
                                            Tmp.v1.setZero();
                                        }
                                        FlameTrailData data = flameTrailData(b, currentLength(b));
                                        float trailRot = data.turret != null ? data.turret.rotation : (trailRotation ? b.rotation() : trailParam);
                                        trailEffect.at(b.x + Tmp.v1.x, b.y + Tmp.v1.y, trailRot, trailColor, data);
                                    }
                                }

                                if (trailInterval > 0f && canSpawn) {
                                    if (b.timer(0, trailInterval)) {
                                        if (trailSpread > 0) {
                                            Tmp.v1.rnd(Mathf.random(trailSpread));
                                        } else {
                                            Tmp.v1.setZero();
                                        }
                                        FlameTrailData data = flameTrailData(b, currentLength(b));
                                        float trailRot = data.turret != null ? data.turret.rotation : (trailRotation ? b.rotation() : trailParam);
                                        trailEffect.at(b.x + Tmp.v1.x, b.y + Tmp.v1.y, trailRot, trailColor, data);
                                    }
                                }
                            }
                        },
                        WHLiquids.orePromethium, new ContinuousFlameBulletType() {
                            {
                                damage = 80;
                                length = r;
                                knockback = 1f;
                                pierceCap = 2;
                                armorMultiplier = 0.75f;
                                buildingDamageMultiplier = 0.3f;
                                timescaleDamage = true;
                                width = 3;

                                colors = new Color[]{Color.valueOf("FFB398FF").a(0.55f), Color.valueOf("E5976EFF").a(0.7f),
                                        Color.valueOf("D48A4DFF").a(0.8f), Color.valueOf("EB955EFF"), Color.white};

                                flareColor = Color.valueOf("EB955EFF");

                                lightColor = hitColor = flareColor;
                                trailRotation = true;
                                trailChance = 0.2f;
                                trailInterval = 5f;
                                trailEffect = new Effect(90, e -> {
                                    if (!WHSettings.effectEnabled()) return;
                                    if (!(e.data instanceof FlameTrailData data)) return;
                                    rand.setSeed(e.id);
                                    float trailRot = data.turret != null ? data.turret.rotation : e.rotation;
                                    randLenVectors(e.id, 1, e.fin() * data.length * rand.random(0.8f, 1f), trailRot, 2, (x, y) -> {
                                        float size = e.fout() * smokeRadius * Mathf.curve(e.fin(), 0f, 0.4f);
                                        Draw.z(Layer.bullet - 0.01f);
                                        color(Color.lightGray.cpy().a(0.5f), Color.gray.a(0.5f), e.fin());
                                        Fill.circle(e.x + x, e.y + y, size);
                                    });
                                }).rotWithParent(true);
                            }

                            @Override
                            public void update(Bullet b) {
                                super.update(b);
                                updateTrailEffects(b);
                            }

                            @Override
                            public void updateTrailEffects(Bullet b) {
                                boolean canSpawn = trailMinVelocity <= 0f || b.vel.len2() >= trailMinVelocity * trailMinVelocity;

                                if (trailChance > 0 && canSpawn) {
                                    if (Mathf.chanceDelta(trailChance)) {
                                        if (trailSpread > 0) {
                                            Tmp.v1.rnd(Mathf.random(trailSpread));
                                        } else {
                                            Tmp.v1.setZero();
                                        }
                                        FlameTrailData data = flameTrailData(b, currentLength(b));
                                        float trailRot = data.turret != null ? data.turret.rotation : (trailRotation ? b.rotation() : trailParam);
                                        trailEffect.at(b.x + Tmp.v1.x, b.y + Tmp.v1.y, trailRot, trailColor, data);
                                    }
                                }

                                if (trailInterval > 0f && canSpawn) {
                                    if (b.timer(0, trailInterval)) {
                                        if (trailSpread > 0) {
                                            Tmp.v1.rnd(Mathf.random(trailSpread));
                                        } else {
                                            Tmp.v1.setZero();
                                        }
                                        FlameTrailData data = flameTrailData(b, currentLength(b));
                                        float trailRot = data.turret != null ? data.turret.rotation : (trailRotation ? b.rotation() : trailParam);
                                        trailEffect.at(b.x + Tmp.v1.x, b.y + Tmp.v1.y, trailRot, trailColor, data);
                                    }
                                }
                            }
                        },

                        WHLiquids.refinePromethium, new LightingContinuousFlameBulletType() {
                            {
                                damage = 150f;
                                rangeChange = 40f;
                                length = r + rangeChange;
                                knockback = 2f;
                                pierceCap = 5;
                                pierceArmor = true;
                                buildingDamageMultiplier = 0.6f;
                                timescaleDamage = true;
                                width = 3;

                                colors = new Color[]{Color.valueOf("FF6947FF").a(0.55f),
                                        Color.valueOf("FF8B37FF").a(0.7f), Color.valueOf("FEB938FF").a(0.8f),
                                        Color.valueOf("F6FF66FF"), Color.white};
                                flareColor = Color.valueOf("F6FF66FF").lerp(Pal.slagOrange, 0.2f);

                                lightColor = hitColor = flareColor;
                                trailRotation = true;
                                trailChance = 0.2f;
                                trailInterval = 10f;
                                trailEffect = new Effect(90, e -> {
                                    if (!WHSettings.effectEnabled()) return;
                                    if (!(e.data instanceof FlameTrailData data)) return;
                                    rand.setSeed(e.id);
                                    float trailRot = data.turret != null ? data.turret.rotation : e.rotation;
                                    randLenVectors(e.id, 1, e.fin() * data.length * rand.random(0.8f, 1f), trailRot, 2, (x, y) -> {
                                        float size = e.fout() * smokeRadius * Mathf.curve(e.fin(), 0f, 0.3f);
                                        Draw.z(Layer.bullet - 0.01f);
                                        color(flareColor.cpy().a(0.5f), e.fin());
                                        Fill.circle(e.x + x, e.y + y, size);
                                    });
                                }).rotWithParent(true);
                            }

                            @Override
                            public void update(Bullet b) {
                                super.update(b);
                                updateTrailEffects(b);
                            }

                            @Override
                            public void updateTrailEffects(Bullet b) {
                                boolean canSpawn = trailMinVelocity <= 0f || b.vel.len2() >= trailMinVelocity * trailMinVelocity;

                                if (trailChance > 0 && canSpawn) {
                                    if (Mathf.chanceDelta(trailChance)) {
                                        if (trailSpread > 0) {
                                            Tmp.v1.rnd(Mathf.random(trailSpread));
                                        } else {
                                            Tmp.v1.setZero();
                                        }
                                        FlameTrailData data = flameTrailData(b, currentLength(b));
                                        float trailRot = data.turret != null ? data.turret.rotation : (trailRotation ? b.rotation() : trailParam);
                                        trailEffect.at(b.x + Tmp.v1.x, b.y + Tmp.v1.y, trailRot, trailColor, data);
                                    }
                                }

                                if (trailInterval > 0f && canSpawn) {
                                    if (b.timer(0, trailInterval)) {
                                        if (trailSpread > 0) {
                                            Tmp.v1.rnd(Mathf.random(trailSpread));
                                        } else {
                                            Tmp.v1.setZero();
                                        }
                                        FlameTrailData data = flameTrailData(b, currentLength(b));
                                        float trailRot = data.turret != null ? data.turret.rotation : (trailRotation ? b.rotation() : trailParam);
                                        trailEffect.at(b.x + Tmp.v1.x, b.y + Tmp.v1.y, trailRot, trailColor, data);
                                    }
                                }
                            }

                            private final WHBeam flameBeam = new WHBeam(Color.valueOf("ff5528"), Color.valueOf("ffe780"));

                            @Override
                            public void draw(Bullet b) {
                                float z = Draw.z();
                                super.draw(b);
                                if (WHShaders.beam != null) {
                                    float fade = b.fin(lengthInterp), fullLength = b.fdata;
                                    float realLength = Damage.findLength(b, fullLength, laserAbsorb, pierceCap);
                                    flameBeam.drawFlame(b.x, b.y, b.rotation(), realLength, width * 6f,
                                            fade, realLength < fullLength - 0.01f, b.id);
                                }
                                Draw.z(z);
                            }
                        }
                );
            }

            @Override
            public void init() {
                WHItemTurret.intTurret(this);
                super.init();
            }
        };

        Collapse = new WHItemTurret("Collapse") {
            {
                requirements(Category.turret, with(Items.plastanium, 200, WHItems.ceramite, 200, WHItems.entanglement, 50,
                        WHItems.molybdenumAlloy, 200, WHItems.culverCrystal, 80));

                size = 5;

                canOverdrive = false;

                unitSort = UnitSorts.farthest;

                shootSound = shootMissilePlasmaShort;

                heatColor = WHItems.culverCrystal.color.cpy();

                range = 450;
                reload = 420;
                rotateSpeed = 2;
                shootCone = 10f;

                moveWhileCharging = false;

                shootY = 10f;
                shake = 1f;
                recoil = 4.5f;
                recoilTime = 180f;

                cooldownTime = 180f;
                shootWarmupSpeed = 0.08f;
                minWarmup = 0.85f;
                warmupMaintainTime = 480;

                coolantMultiplier = 1.5f;

                trackingRange = range * 1.3f;

                ammoPerShot = 3;

                consumePower(2400 / 60f);
                coolant = consumeCoolant(30 / 60f);

                shoot = new ShootPattern() {{
                    firstShotDelay = 60f;
                }};

                drawer = new DrawTurret(WarHammerMod.name("turret-")) {{
                    parts.addAll(
                            new RegionPart("-light") {{
                                layer = EFFECT_MASK;
                                colorTo = heatColor;
                                color = SkyBlueF.cpy();
                                progress = PartProgress.heat;
                                outline = false;
                            }},
                            new RegionPart("-light") {{
                                layer = EFFECT_MASK;
                                color = SkyBlueF.cpy();
                                progress = PartProgress.constant(1f);
                                outline = false;
                            }},
                            new RegionPart("-side") {{
                                mirror = true;
                                layerOffset = 0.00001f;
                                moveRot = -8;
                                moveY = 1 / 2f;
                                moveX = 1;
                                heatColor = SkyBlueF;
                                heatProgress = PartProgress.warmup;
                                new PartMove(
                                        PartProgress.reload.curve(Interp.smooth),
                                        1 / 2f, -2, -12
                                );
                            }},
                            new CollapsePart() {{
                                x = 0;
                                y = 40 / 4f;
                                radius = 3;
                                particleColor = heatColor;
                                layer = Layer.effect;
                                particleLen = 16f;
                                progress = PartProgress.warmup;
                            }});
                }};

                ammo(
                        WHItems.resonantCrystal, WHBullets.CollapseResonantCrystal,
                        WHItems.culverCrystal, WHBullets.CollapseCulverCrystal
                );
            }
        };

        CycloneMissleLauncher = new WHItemTurret("Cyclone-missile-launcher") {
            {
                requirements(Category.turret, with(WHItems.armorAlloy, 500,
                        WHItems.resonantCrystal, 150, WHItems.refineCeramite, 250,
                        WHItems.sealedPromethium, 150));

                fogRadiusMultiplier = 0.4f;
                size = 5;
                envEnabled |= Env.space;

                reload = 750f;
                range = 800f;
                rotateSpeed = 0.9f;

                predictTarget = false;
                newTargetInterval = 40f;
                unitSort = UnitSorts.strongest;
                targetAir = false;
                targetUnderBlocks = false;
                moveWhileCharging = false;

                recoil = 3f;
                shake = 6f;

                minWarmup = 0.94f;
                shootWarmupSpeed = 0.03f;

                shootSound = shootScathe;

                ammoPerShot = 20;
                maxAmmo = ammoPerShot * 3;

                coolant = consumeCoolant(120 / 60f);
                consumeLiquid(WHLiquids.refinePromethium, 15 / 60f);
                consumePower(3600 / 60f);
                coolantMultiplier = 1f;

                ammo(
                        WHItems.armorAlloy, WHBullets.CycloneMissleLauncherMissile1,
                        WHItems.sealedPromethium, WHBullets.CycloneMissleLauncherMissile2,
                        WHItems.refineCeramite, WHBullets.CycloneMissleLauncherMissile3
                );

                float missileX = 43 / 4f;

                shootY = 18 / 4f;

                shoot = new ShootBarrel() {{
                    shots = 2;
                    shotDelay = 18f;
                    barrels = new float[]{-missileX, 0f, 0f, missileX, 0f, 0f};
                }};
                WHBullets.CycloneMissleLauncherMissile1.shootPattern = shoot.copy();
                WHBullets.CycloneMissleLauncherMissile1.shootPattern.shots = 4;

                drawer = new DrawTurret(WarHammerMod.name("turret-")) {{
                    for (var entry : ammoTypes) {
                        SeqF<RegionPart> pair = new SeqF<>();
                        for (int side : Mathf.signs) {
                            RegionPart missile = new RegionPart();
                            missile.name = ((BasicBulletType) entry.value).sprite;
                            missile.x = side * missileX;
                            missile.y = shootY;
                            missile.progress = PartProgress.reload.curve(Interp.pow2In);
                            missile.color = Color.white;
                            missile.colorTo = Color.clear;
                            missile.outline = false;
                            missile.layerOffset = -0.01f;
                            pair.add(missile);
                        }
                        setAmmoParts(entry.key, pair);
                    }
                }};
            }
        };

        Matalos = new SingleAmmoTurret("Matalos") {{
            requirements(Category.turret, with(WHItems.armorAlloy, 250, WHItems.ceramite, 500,
                    WHItems.molybdenumAlloy, 350, WHItems.resonantCrystal, 100));

            size = 5;
            range = 840f;
            reload = 72f;

            rotate = false;
            rotateSpeed = 0;
            shootCone = 360;

            targetAir = false;

            shootY = 33 / 4f;
            recoil = 0f;
            recoilTime = 70f;
            shake = 7f;

            shootSound = Sounds.shootSmite;

            consumePower(45f);
            consumeCoolant(45 / 60f);
            coolantMultiplier = 1f;

            singleAmmo(WHItems.uranium, WHBullets.MatalosUranium, 25);
            singleAmmo(WHItems.ceramite, WHBullets.MatalosCeramite, 25);
            singleAmmo(WHItems.refineCeramite, WHBullets.MatalosRefine, 12);
            singleAmmo(WHItems.combustible, WHBullets.MatalosIncendiary, 25);

            drawer = new DrawTurret(WarHammerMod.name("turret-")) {{
                parts.addAll(new RegionPart("-under") {{
                    under = true;
                    layerOffset = -0.003f;
                }}, new RegionPart("-barrel") {{
                    under = true;
                    y = shootY;
                    progress = PartProgress.recoil;
                    moveY = -8f;
                }});
            }};
        }};

        Damnation = new WHItemTurret("Damnation") {
            {
                requirements(Category.turret, with(WHItems.armorAlloy, 2200, WHItems.refineCeramite, 1300,
                        WHItems.culverCrystal, 1200, WHItems.sealedPromethium, 1000, WHItems.protocolChip, 750));

                size = 8;
                range = 1800f;
                reload = 720f;
                rotateSpeed = 0.75f;
                moveWhileCharging = false;

                targetAir = targetGround = true;
                predictTarget = false;
                unitSort = UnitSorts.strongest;
                unitFilter = unit -> !unit.isMissile();
                newTargetInterval = 45f;

                shootY = -6 / 4f;
                shake = 12f;
                shootSound = Sounds.shootScathe;
                shootEffect = new MultiEffect(
                        WHFx.shoot3DWave(22f, ShootOrange, 56f, 7f),
                        WHFx.sharpBlast(14f, ShootOrange, ShootOrangeLight, 34f),
                        WHFx.hitSparkAng(35f, ShootOrange, ShootOrangeLight, 22, 112f, 24f, 2.2f, 21f).baseRotation(180f),
                        WHFx.shellDust(65f, size * tilesize, 16),
                        WHFx.explosionSmokeEffect(46f, Pal.stoneGray, 48f, 10, 7f).startDelay(3f));

                consumePower(15000 / 60f);
                consumeCoolant(60 / 60f);
                coolantMultiplier = 0.35f;

                ammoPerShot = maxAmmo = 200;
                buildType = DamnationBuild::new;
                ammo(WHItems.refineCeramite, WHBullets.DamnationMelta,
                        WHItems.culverCrystal, WHBullets.DamnationNuke,
                        WHItems.sealedPromethium, WHBullets.DamnationVortex);

                drawer = new DrawTurret(WarHammerMod.name("turret-")) {
                    final Color cellColor = new Color();
                    final Color missileColor = new Color();

                    {
                        parts.add(new RegionPart("-top") {{
                            layerOffset = 0.004f;
                        }});

                        PartProgress slide = PartProgress.reload.compress(0.65f, 1f).curve(Interp.smooth);

                        for (var entry : ammoTypes) {
                            RegionPart missile = new RegionPart();
                            missile.name = entry.value.spawnUnit.name;
                            missile.outline = false;
                            missile.layerOffset = 0.001f;
                            missile.color = missileColor;

                            missile.progress = slide;
                            missile.y = shootY;
                            missile.moveY = -8f;

                            RegionPart cell = new RegionPart();
                            cell.name = missile.name + "-cell";
                            cell.outline = false;
                            cell.layerOffset = 0.002f;
                            cell.color = cellColor;

                            missile.children.add(cell);
                            setAmmoParts(entry.key, SeqF.with(missile));
                        }
                    }

                    @Override
                    public void drawTurret(Turret block, TurretBuild build) {
                        float load = build.progress();
                        missileColor.set(Color.white).a(load);
                        cellColor.set(build.team.color).a(load);

                        Draw.rect(block.region, build.x + build.recoilOffset.x, build.y + build.recoilOffset.y, build.drawrot());
                    }
                };
            }

            @Override
            public void setStats() {
                super.setStats();
                stats.replace(Stat.ammoUse, table -> {
                    for (var entry : ammoTypes) {
                        int cost = Mathf.round(ammoPerShot / entry.value.ammoMultiplier);
                        table.add(StatValues.displayItem(entry.key, cost, true)).left().row();
                    }
                });
            }

            public class DamnationBuild extends ItemTurretBuild {
                @Override
                public boolean acceptItem(Building source, Item item) {
                    return (ammo.isEmpty() || getAmmoContent() == item) && super.acceptItem(source, item);
                }

                @Override
                public int acceptStack(Item item, int amount, Teamc source) {
                    return ammo.isEmpty() || getAmmoContent() == item ? super.acceptStack(item, amount, source) : 0;
                }
            }
        };

        IronGrip = new WHItemTurret("Iron-grip") {{
            requirements(Category.turret, with(WHItems.armorAlloy, 15000, WHItems.refineCeramite, 6000,
                    WHItems.adamantium, 7500, WHItems.culverCrystal, 2500, WHItems.sealedPromethium, 5000, WHItems.protocolChip, 5500));

            size = 16;
            range = 1400f;
            reload = 1800f;
            rotateSpeed = 0.25f;
            moveWhileCharging = false;

            targetAir = targetGround = true;
            unitFilter = unit -> unit.isGrounded() || unit instanceof CMoonUnit moon && moon.shieldActive();

            shootY = 108f;
            recoil = 3f;
            recoilTime = 140f;
            shake = 18f;

            shootSound = Sounds.shootSmite;

            consumePower(18000 / 60f);
            coolant = consumeCoolant(180 / 60f);
            coolantMultiplier = 0.35f;

            ammoPerShot = 25;
            maxAmmo = ammoPerShot * 2;

            ammo(WHItems.refineCeramite, WHBullets.IronGripRefine,
                    WHItems.adamantium, WHBullets.IronGripAdamantium,
                    WHItems.sealedPromethium, WHBullets.IronGripPlasma);
            limitRange(0f);

            float ejectTime = 10f;
            ammoEjectBack = 62f;
            ammoUseEffect = new WHEffect(76f, 300f, shell -> {
                float rot = Math.abs(shell.rotation);
                float angle = rot + 180f + Mathf.randomSeedRange(shell.id, 7f);
                float flight = Mathf.curve(shell.time, 0f, 32f);
                float bounce = Mathf.curve(shell.time, 32f, 46f);
                float slide = Mathf.curve(shell.time, 46f, 60f);
                float distance = Mathf.randomSeed(shell.id + 1, 86f, 104f) * Interp.pow2Out.apply(flight)
                        + 16f * bounce + 8f * Interp.pow2Out.apply(slide);
                float lift = 30f * Mathf.sinDeg(180f * flight) + 9f * Mathf.sinDeg(180f * bounce);
                float spin = rot + Mathf.randomSeedRange(shell.id + 2, 55f) * (flight * 0.75f + bounce * 0.25f);
                float px = shell.x + trnsx(angle, distance), py = shell.y + trnsy(angle, distance);
                float fade = shell.fout(0.3f);

                shell.scaled(14f, burst -> {
                    color(Pal.lightOrange, Pal.stoneGray, burst.fin());
                    Lines.stroke(1.8f * burst.fout());
                    randLenVectors(burst.id, shell.particles(shell.id, 9), 56f * burst.finpow(), angle, 28f,
                            (x, y) -> Lines.lineAngle(burst.x + x, burst.y + y, Mathf.angle(x, y), 12f * burst.fout()));
                });

                float layer = Draw.z();
                Draw.z(Layer.debris);
                color(Color.black, 0.42f * fade);
                Fill.rect(px, py - 3f, 28f, 11f, spin);

                if (bounce < 1f) Draw.z(layer);
                color(Pal.lightOrange, Color.lightGray, Pal.lightishGray, flight);
                alpha(fade);
                Fill.rect(px, py + lift, 28f, 11f, spin);
                Draw.z(layer);
            }).budget(WHEffectBudget.Kind.CORE).startDelay(ejectTime);

            // 后退跟随后坐，等旧壳离开再送新弹。
            PartProgress time = PartProgress.recoil.inv();
            PartProgress open = time.compress(0f, ejectTime / recoilTime).curve(Interp.pow2Out);
            PartProgress load = PartProgress.reload.inv().min(time.compress(20f / recoilTime, 0.8f));
            PartProgress show = load.compress(0f, 0.16f).curve(Interp.smooth);
            PartProgress push = load.compress(0.16f, 0.72f).curve(Interp.smooth);
            PartProgress close = load.compress(0.72f, 0.95f).curve(Interp.smooth);

            drawer = new DrawTurret(WarHammerMod.name("turret-")) {{
                parts.addAll(new RegionPart("-under") {{
                    under = true;
                    layerOffset = -0.008f;
                }}, new RegionPart("-barrel") {{
                    under = true;
                    layerOffset = -0.006f;
                    progress = PartProgress.recoil;
                    moveY = -19f;
                }}, new RegionPart("-back1") {{
                    under = true;
                    layerOffset = -0.004f;
                    progress = open;
                    moveY = -16f;
                    moves.add(new PartMove(close, 0f, -moveY, 0f));
                }}, new RegionPart("-back2") {{
                    under = true;
                    layerOffset = -0.003f;
                    progress = time.compress(2f / recoilTime, ejectTime / recoilTime).curve(Interp.smooth);
                    moveY = -7f;
                    moves.add(new PartMove(close, 0f, -moveY, 0f));
                }}, new RegionPart("-ammo") {{
                    under = true;
                    outline = false;
                    layerOffset = -0.005f;
                    y = -233 / 4f;
                    progress = show;
                    color = Color.white.cpy().a(0f);
                    colorTo = Color.white;
                    moves.add(new PartMove(push, 0f, -y, 0f));
                }});
            }};
        }};

        Crumble = new WHItemTurret("Crumble") {
            {
                requirements(Category.turret, with(
                        Items.carbide, 300, WHItems.ceramite, 200, WHItems.molybdenumAlloy, 100,
                        WHItems.refineCeramite, 100, WHItems.protocolChip, 100));

                size = 5;
                squareSprite = false;

                range = 460;
                reload = 300;
                rotateSpeed = 1.5f;
                inaccuracy = 3;
                xRand = 1;
                velocityRnd = 0.12f;

                unitSort = UnitSorts.farthest;

                shootY = 15;
                recoil = 6;
                recoilTime = 160;

                shootWarmupSpeed = 0.03f;
                minWarmup = 0.88f;
                heatColor = WHPal.Heat;
                cooldownTime = 150;

                shootSound = shootSpectre;

                maxAmmo = 40;
                ammoPerShot = 8;

                liquidCapacity = 180;
                coolantMultiplier = 0.8f;
                consumePower(2400 / 60f);
                coolant = consumeCoolant(60 / 60f);

                shoot = new ShootAlternate() {{
                    spread = 20 / 2f;
                    shotDelay = 10;
                    shots = 4;
                }};

                drawer = new DrawTurret(WarHammerMod.name("turret-")) {{
                    parts.addAll(
                            new CrumblePart() {{
                                progress = PartProgress.warmup;
                                layer = Layer.effect;
                                y = -17;
                            }}
                    );
                }};

                ammo(
                        WHItems.ceramite, WHBullets.CrumbleCeramiteBullet,
                        WHItems.culverCrystal, WHBullets.CrumbleCulverCrystalBullet,
                        WHItems.sealedPromethium, WHBullets.CrumbleSealedPromethiumBullet);
            }
        };


        Sacrament = new ShootMatchTurret("Sacrament") {
            {
                requirements(Category.turret, with(WHItems.ceramite, 200, WHItems.refineCeramite, 200
                        , WHItems.resonantCrystal, 100, WHItems.protocolChip, 200));

                size = 5;
                fogRadiusMultiplier = 0.4f;
                squareSprite = false;

                range = 700;
                reload = 300;
                rotateSpeed = 1.5f;

                unitSort = UnitSorts.strongest;

                shootY = 32 / 4f;
                recoil = 3;
                recoilTime = 180;

                heatColor = WHPal.Heat;
                cooldownTime = 180;

                shootSound = shootForeshadow;

                maxAmmo = 40;
                ammoPerShot = 8;

                liquidCapacity = 120;
                coolantMultiplier = 0.8f;
                consumePower(2000 / 60f);
                coolant = consumeCoolant(90 / 60f);
                shoot.firstShotDelay = 60f;

                drawer = new DrawTurret(WarHammerMod.name("turret-")) {{
                    parts.add(
                            new RegionPart("-barrel") {{
                                mirror = false;
                                under = true;
                                moveY = -8;
                                progress = PartProgress.recoil;
                                heatProgress = PartProgress.recoil;
                                heatColor = WHPal.Heat;
                            }},
                            new RegionPart("-side") {{
                                mirror = true;
                                x = 0;
                                y = 0;
                                moveRot = -15;
                                moveY = -1f;
                                moveX = 2f;
                                moves.add(new PartMove(PartProgress.recoil, 1, 0, -30));
                                progress = PartProgress.warmup;
                                heatProgress = PartProgress.recoil;
                                heatColor = WHPal.Heat;
                            }});
                }};

                ammo(
                        WHItems.sealedPromethium, WHBullets.SacramentSealedPromethium,
                        WHItems.molybdenumAlloy, WHBullets.SacramentMolybdenumAlloy,
                        WHItems.culverCrystal, WHBullets.SacramentCulverCrystal,
                        WHItems.refineCeramite, WHBullets.SacramentRefineCeramite);
            }
        };

        Colossus = new WHItemTurret("Colossus") {
            {
                requirements(Category.turret, with(Items.carbide, 300,
                        WHItems.molybdenumAlloy, 300, WHItems.resonantCrystal, 200, WHItems.sealedPromethium, 100));

                size = 5;
                reload = 360;
                range = 560;
                rotateSpeed = 0.8f;
                inaccuracy = 3;

                targetAir = false;

                shake = 2;
                recoil = 5;
                recoilTime = 120;
                shootY = 11;

                heatColor = Pal.turretHeat;
                cooldownTime = 200;

                shootSound = Sounds.shootSmite;

                ammoPerShot = 6;
                maxAmmo = ammoPerShot * 4;

                shoot = new ShootMulti(
                        new ShootPattern() {{
                            firstShotDelay = 30;
                        }},
                        new ShootSpread(4, 3) {{
                            shotDelay = 12;
                        }}
                );

                velocityRnd = 0.1f;

                shootWarmupSpeed = 0.019f;
                minWarmup = 0.88f;
                warmupMaintainTime = 300;

                ammoEjectBack = 14;

                coolantMultiplier = 0.7f;
                liquidCapacity = 60;
                consumePower(900 / 60f);
                coolant = consumeCoolant(45 / 60f);
                ammoUseEffect = new MultiEffect(
                        new Effect(120, e -> {
                            color(Pal.lightOrange, Pal.lightishGray, Pal.lightishGray, e.fin());
                            alpha(e.fout(0.5f));
                            float rot = Math.abs(e.rotation) - 90;

                            float len = (4f + e.finpow() * 20);
                            float lr = rot - 90 + Mathf.randomSeed(e.id + 1145, -15f * e.fin(), 15f * e.fin());

                            Draw.rect(Core.atlas.find("casing"),
                                    e.x + trnsx(lr, len) + Mathf.randomSeedRange(e.id + 7, 3f * e.fin()),
                                    e.y + trnsy(lr, len) + Mathf.randomSeedRange(e.id + 8, 3f * e.fin()),
                                    5, 15, rot);

                            e.scaled(30, a -> {
                                color(Pal.lighterOrange, Color.gray, a.fin());
                                randLenVectors(a.id, 4, 30, a.rotation - 180, 30f * a.fin(), (x, y) -> {
                                    Fill.circle(a.x + x, a.y + y, a.fout() * 5f);
                                });
                            });
                        }));

                drawer = new DrawTurret(WarHammerMod.name("turret-")) {{
                    parts.add(
                            new RegionPart("-b") {{
                                mirror = false;
                                under = true;
                                moves.add(new PartMove(PartProgress.recoil, 0, -6, 0));
                                progress = PartProgress.warmup;
                                heatProgress = PartProgress.recoil;
                                heatColor = WHPal.Heat;
                            }},
                            new RegionPart("-side") {{
                                mirror = true;
                                x = 0;
                                y = 0;
                                moveX = 5 / 4f;
                                moveY = -3;
                                moves.add(new PartMove(PartProgress.recoil, 0, -1, 0));
                                progress = PartProgress.warmup;
                                heatProgress = PartProgress.recoil;
                                heatColor = WHPal.Heat;
                            }});
                }};

                ammo(WHItems.ceramite, WHBullets.ColossusCeramite,
                        WHItems.molybdenumAlloy, WHBullets.ColossusMolybdenumAlloy,
                        WHItems.refineCeramite, WHBullets.ColossusRefineCeramite,
                        WHItems.culverCrystal, WHBullets.ColossusCulverCrystal);
            }
        };

        Melta = new LaserBeamTurret("Melta") {
            {
                smoothPartHeat = true;
                requirements(Category.turret, with(WHItems.armorAlloy, 1000, WHItems.protocolChip, 400,
                        WHItems.molybdenumAlloy, 800, WHItems.culverCrystal, 200, WHItems.refineCeramite, 300, WHItems.sealedPromethium, 400));

                armor = 20;
                size = 6;
                reload = 380;

                float r = range = 43 * tilesize;
                rotateSpeed = 0.8f;

                unitSort = UnitSorts.strongest;
                newTargetInterval = 40f;

                shake = 5;
                recoil = 5;
                recoilTime = 30;
                recoilTime = 120;
                shootY = 24;

                shootWarmupSpeed = 0.07f;
                warmupMaintainTime = 120f;
                minWarmup = 0.88f;
                shoot.firstShotDelay = 35;

                /*shootSound = Sounds.railgun;*/
                shootSound = Sounds.shootMeltdown;
                loopSound = Sounds.beamMeltdown;

                heatColor = WHPal.Heat.cpy().lerp(Pal.meltdownHit, 0.5f);
                cooldownTime = 180;

                scaledHealth = 400;
                squareSprite = false;

                liquidCapacity = 60;
                coolantMultiplier = 1.3f;
                consumePower(4000 / 60f);

                coolant = consume(new ConsumeCoolant(120 / 60f) {{
                    filter =
                            liquid -> liquid.coolant && liquid != cost && (this.allowLiquid && !liquid.gas || this.allowGas && liquid.gas)
                                    && liquid.temperature <= maxTemp && liquid.flammability < maxFlammability && liquid.heatCapacity >= Liquids.cryofluid.heatCapacity;
                }});

                consume(new ConsumeLiquid(cost, costMount) {
                    @Override
                    public void update(Building build) {
                        if (build instanceof LaserBeamTurretBuild c) {
                            if (c.wasShooting) {
                                super.update(build);
                            }
                        }
                    }
                });

                float d = shootDuration = 200;
                float smokeRadius = 22;

                shootType = new LaserBeamBulletType() {
                    {
                        lifetime = d;
                        damage = 270;
                        damageInterval = 6;
                        damageMult = 8;
                        length = r / 1.3f;
                        width = 25;
                        colors = new Color[]{Color.valueOf("ec745855"), Color.valueOf("ec7458aa"), Color.valueOf("ff9c5a"), Color.white};
                        hitEffect = Fx.hitMeltdown;
                        hitColor = Pal.meltdownHit;
                        status = StatusEffects.melting;
                        statusDuration = 60;
                        timescaleDamage = true;
                        pierceCap = 3;
                        incendAmount = 1;
                        incendSpread = 5;
                        incendChance = 0.4f;
                        buildingDamageMultiplier = 0.1f;

                        trailRotation = true;
                        trailChance = 0.7f;
                        trailInterval = 2f;
                        trailEffect = new Effect(60, e -> {
                            if (!WHSettings.effectEnabled()) return;
                            if (!(e.data instanceof FlameTrailData data)) return;
                            rand.setSeed(e.id);
                            float trailRot = data.turret != null ? data.turret.rotation : e.rotation;
                            randLenVectors(e.id, 1, e.fin(Interp.pow5Out) * data.length * rand.random(0.75f, 1f), trailRot,
                                    1 + 5 * e.fout() * rand.random(0.5f, 1f), (x, y) -> {
                                        float size = e.fout() * smokeRadius * Mathf.curve(e.fin(), 0f, 0.5f);
                                        Draw.z(Layer.bullet - 0.01f);
                                        color(hitColor.cpy().a(0.5f), Color.gray.a(0.5f), e.fin());
                                        Fill.circle(e.x + x, e.y + y, size);
                                    });
                        }).rotWithParent(true);
                    }

                    private final WHBeam heatBeam = new WHBeam(Color.valueOf("f57932"), Color.valueOf("fff0a3"));

                    {
                        heatBeam.leftAmplitude = 0.50f;
                        heatBeam.rightAmplitude = 0.60f;
                        heatBeam.tipLength = 25f;
                        heatBeam.opacity = 0.92f;
                    }

                    @Override
                    public void draw(Bullet b) {
                        super.draw(b);
                        if (WHShaders.beam == null || !(b instanceof LaserDataBullet data)) return;
                        float fade = fadeTime <= 0f ? 1f : Mathf.clamp(b.time / fadeTime) * Mathf.clamp((b.lifetime - b.time) / fadeTime);
                        float widthPulse = 1f - oscMag + Mathf.absin(Time.time, oscScl, oscMag);
                        float coreWidth = width * widthPulse * Mathf.pow(lengthFalloff, 2 * colors.length - 1);
                        float realLength = data.currentLength;
                        boolean blocked = data.stop || b.fdata < data.currentLength - 0.01f;
                        float z = Draw.z();
                        Draw.z(z + 0.01f);
                        try {
                            heatBeam.drawLaser(b.x, b.y, b.rotation() + data.rotation, realLength,
                                    width * lengthFalloff * 1.10f, coreWidth, fade, blocked, b.id);
                        } finally {
                            Draw.z(z);
                        }
                    }

                    @Override
                    public void update(Bullet b) {
                        if (!(b instanceof LaserDataBullet data)) return;
                        super.update(data);
                        updateTrailEffects(data);
                        if (b.timer(1, damageInterval)) {
                            WHFx.hitSpark(30, Pal.meltdownHit, 8, 30, 1.4f, 8)
                                    .at(b.x, b.y);
                        }
                    }

                    @Override
                    public void updateTrailEffects(Bullet b) {
                        boolean canSpawn = trailMinVelocity <= 0f || b.vel.len2() >= trailMinVelocity * trailMinVelocity;

                        if (trailChance > 0 && canSpawn) {
                            if (Mathf.chanceDelta(trailChance)) {
                                if (trailSpread > 0) {
                                    Tmp.v1.rnd(Mathf.random(trailSpread));
                                } else {
                                    Tmp.v1.setZero();
                                }
                                FlameTrailData data = flameTrailData(b, currentLength(b));
                                float trailRot = data.turret != null ? data.turret.rotation : (trailRotation ? b.rotation() : trailParam);
                                trailEffect.at(b.x + Tmp.v1.x, b.y + Tmp.v1.y, trailRot, trailColor, data);
                            }
                        }

                        if (trailInterval > 0f && canSpawn) {
                            // continuous beam damage uses timer index 1; avoid sharing it with trail timing
                            if (b.timer(3, trailInterval)) {
                                if (trailSpread > 0) {
                                    Tmp.v1.rnd(Mathf.random(trailSpread));
                                } else {
                                    Tmp.v1.setZero();
                                }
                                FlameTrailData data = flameTrailData(b, currentLength(b));
                                float trailRot = data.turret != null ? data.turret.rotation : (trailRotation ? b.rotation() : trailParam);
                                trailEffect.at(b.x + Tmp.v1.x, b.y + Tmp.v1.y, trailRot, trailColor, data);
                            }
                        }
                    }

                    public final BulletType create = new ArtilleryBulletType(0, 100) {
                        {
                            splashDamage = damage;
                            splashDamageRadius = 56;
                            instantDisappear = true;
                            despawnEffect = hitEffect =
                                    new MultiEffect(
                                            WHFx.generalExplosion(30, Pal.meltdownHit, splashDamageRadius, 15, false),
                                            WHFx.square(60, Pal.meltdownHit, 10, splashDamageRadius, 5));
                            status = WHStatusEffects.melta;
                            statusDuration = 60;
                        }
                    };

                    @Override
                    public void hitEntity(Bullet b, Hitboxc entity, float health) {
                        super.hitEntity(b, entity, health);
                        if (b.timer(2, damageInterval * 1.5f) && entity instanceof Healthc) {
                            create.create(b.owner, b.team, entity.getX(), entity.getY(), 0, -1, 0, 1, null);
                        }
                    }
                };

                Color heatC = Pal.meltdownHit;
                drawer = new DrawTurret(WarHammerMod.name("turret-")) {{
                    parts.addAll(
                            new ShaderHeatRegionPart("-barrel") {{
                                under = true;
                                layerOffset = -0.0001f;
                                heatColor = heatC;
                                moveY = -4 / 4f;
                                heatProgress = PartProgress.heat;
                            }},

                            new ShaderHeatRegionPart("-barrel-side") {{
                                mirror = true;
                                under = true;
                                moveX = 4 / 4f;
                                heatColor = heatC;
                                heatProgress = PartProgress.heat;
                                moves.addAll(new PartMove(PartProgress.recoil.curve(Interp.smooth), 0, -10 / 4f, 0));
                            }},
                            new RegionPart("-side") {{
                                mirror = true;
                                under = true;
                                heatColor = heatC;
                                heatProgress = PartProgress.recoil;
                                progress = PartProgress.warmup;
                                moveRot = -7f;
                                moveX = 0.7f;
                                moves.addAll(new PartMove(PartProgress.recoil, -1f, -6 / 4f, 2));

                                children.addAll(
                                        new RegionPart("-side-down") {{
                                            mirror = true;
                                            under = true;
                                            layerOffset = -0.0001f;
                                            heatColor = heatC;
                                            heatProgress = PartProgress.recoil;
                                            progress = PartProgress.warmup.curve(Interp.smooth).compress(0.4f, 0.8f);
                                            moveY = -10 / 4f;
                                            moves.addAll(new PartMove(PartProgress.recoil, 0, 0, 5));
                                        }},
                                        new RegionPart("-side-on") {{
                                            mirror = true;
                                            under = true;
                                            layerOffset = -0.0001f;
                                            heatColor = heatC;
                                            heatProgress = PartProgress.recoil;
                                            moveX = 5 / 4f;
                                            progress = PartProgress.constant(0).apply(PartProgress.recoil, (a, b) -> Mathf.absin(7, 1) * b);
                                        }}
                                );
                            }},

                            new RegionPart("-light") {{
                                layer = EFFECT_MASK;
                                colorTo = heatColor;
                                color = SkyBlueF.cpy();
                                progress = PartProgress.heat;
                                outline = false;
                            }},
                            new RegionPart("-light") {{
                                layer = EFFECT_MASK;
                                color = SkyBlueF.cpy();
                                progress = PartProgress.constant(1f);
                                outline = false;
                            }},
                            //
                            new MeltaPart(),
                            new HaloPart() {{
                                sides = 4;
                                hollow = true;
                                y = -26;
                                shapes = 1;
                                stroke = 0;
                                strokeTo = 2f;
                                radius = radiusTo = 9;
                                rotateSpeed = 2;
                                shapeRotation = 45;
                                color = colorTo = Pal.meltdownHit;
                                layer = Layer.effect;
                            }},
                            new HaloPart() {{
                                sides = 4;
                                hollow = true;
                                y = -26;
                                shapes = 1;
                                stroke = 0;
                                strokeTo = 2f;
                                radius = radiusTo = 5;
                                rotateSpeed = -1;
                                shapeRotation = 45;
                                color = colorTo = Pal.meltdownHit;
                                layer = Layer.effect;
                            }}
                    );
                }};
            }
        };

        Reckoning = new ReckoningTurret("Reckoning") {
            {
                requirements(Category.turret, with(Items.carbide, 1000, WHItems.armorAlloy, 1500, WHItems.ceramite, 800, WHItems.sealedPromethium, 100,
                        WHItems.molybdenumAlloy, 500, WHItems.refineCeramite, 600));

                size = 6;
                armor = 30;

                range = 54 * tilesize;
                shootCone = 12f;
                inaccuracy = 3;
                xRand = 3;
                velocityRnd = 0.21f;
                rotateSpeed = 1.5f;
                reload = 45;

                shake = 0.5f;
                shootY = 90 / 4f;
                recoil = 3;
                recoilTime = 60;

                cooldownTime = 30f;

                shootSound = shootSpectre;
                loopSoundVolume = 0.05f;

                ammoPerShot = 2;
                maxAmmo = ammoPerShot * 12;

                liquidCapacity = 300;
                coolantMultiplier = 1f;
                coolant = consumeCoolant(120 / 60f);

                shoot = new ShootAlternate() {{
                    shots = 2;
                    shotDelay = 6;
                    spread = 51 * 2 / 4f;
                }};

                ammo(
                        Items.tungsten, WHBullets.ReckoningTungsten,
                        WHItems.ceramite, WHBullets.ReckoningCeramite,
                        WHItems.molybdenumAlloy, WHBullets.ReckoningMolybdenumAlloy,
                        WHItems.culverCrystal, WHBullets.ReckoningCulverCrystal,
                        WHItems.sealedPromethium, WHBullets.ReckoningSealedPromethium
                );
            }
        };

        Hydra = new WHItemTurret("Hydra") {
            {
                requirements(Category.turret, with(WHItems.armorAlloy, 800, WHItems.ceramite, 1000, WHItems.protocolChip, 100,
                        WHItems.resonantCrystal, 400, WHItems.refineCeramite, 500));

                size = 6;
                squareSprite = false;

                range = 58 * tilesize;
                shootCone = 10;
                inaccuracy = 3;
                velocityRnd = 0.21f;
                rotateSpeed = 2f;

                targetGround = false;

                shake = 0.5f;

                shootSound = Sounds.shootSmite;
                loopSoundVolume = 0.05f;

                heatColor = WHPal.Heat.cpy().lerp(Color.sky, 0.7f);

                reload = 45;

                shootY = 0;
                recoil = 0;
                recoilTime = 12;

                cooldownTime = 70;

                ammoPerShot = 6;
                maxAmmo = ammoPerShot * 12;

                liquidCapacity = 120;
                coolantMultiplier = 1.75f;
                consumePower(2000 / 60f);
                coolant = consumeCoolant(60 / 60f);

                shoot = new ShootBarrel() {{
                    shots = 4;
                    shotDelay = 12;
                    barrels = new float[]{
                            -21 / 4f, 90 / 4f, 0,
                            -55 / 4f, 80 / 4f, 0,
                            21 / 4f, 90 / 4f, 0,
                            55 / 4f, 80 / 4f, 0
                    };
                }};

                recoils = 4;

                drawer = new DrawTurret(WarHammerMod.name("turret-")) {{
                    for (int i = 0; i < recoils; i++) {
                        int f = i;
                        int a = i + 1;
                        parts.addAll(
                                new RegionPart("-barrel-" + a) {{
                                    under = true;
                                    moveY = -7;
                                    heatProgress = progress = PartProgress.recoil.curve(Interp.smooth);
                                    heatColor = WHPal.Heat.cpy().lerp(Pal.turretHeat.cpy(), 0.5f);
                                    recoilIndex = f;
                                }});
                    }
                }};

                ammo(
                        Items.tungsten, WHBullets.HydraTungsten,
                        WHItems.uranium, WHBullets.HydraUranium,
                        WHItems.ceramite, WHBullets.HydraCeramite,
                        WHItems.molybdenumAlloy, WHBullets.HydraMolybdenumAlloy,
                        WHItems.refineCeramite, WHBullets.HydraRefineCeramite
                );
            }
        };

        Annihilate = new PowerTurret("Annihilate") {
            {
                requirements(Category.turret, with(WHItems.armorAlloy, 1500,
                        WHItems.molybdenumAlloy, 1000, WHItems.resonantCrystal, 500, WHItems.sealedPromethium, 1000, WHItems.refineCeramite, 500));

                buildCostMultiplier = 5f;
                size = 6;
                armor = 20;
                outlineColor = WHPal.Outline;
                outlineRadius = 3;

                range = 63 * tilesize;
                reload = 600;
                rotateSpeed = 0.9f;
                moveWhileCharging = true;

                shootY = 90 / 4f;
                recoil = 4;
                shake = 3;

                minWarmup = 0.88f;
                shootWarmupSpeed = 0.02f;
                warmupMaintainTime = 300;

                cooldownTime = recoilTime = 180;

                liquidCapacity = 60;
                coolantMultiplier = 0.35f;
                consumePower(9000 / 60f);
                consumeLiquid(Liquids.hydrogen, 60 / 60f);
                coolant = consumeCoolant(150 / 60f);
                shoot.firstShotDelay = 60;

                shootSound = shootCorvus;
                soundPitchMin = 0.8f;
                soundPitchMax = 0.9f;

                Color he = WHPal.SkyBlue.cpy().lerp(Color.white, 0.5f);

                drawer = new DrawTurret(WarHammerMod.name("turret-")) {{
                    parts.addAll(
                            new RegionPart("-barrel") {{
                                mirror = false;
                                under = true;
                                moveY = -5;
                                progress = PartProgress.recoil;
                                heatProgress = PartProgress.recoil;
                                heatColor = he;
                            }},
                            new RegionPart("-side") {{
                                mirror = true;
                                under = true;
                                x = 0;
                                y = 0;
                                moveRot = -5;
                                moveY = 1f;
                                moveX = 1f;
                                moves.add(new PartMove(PartProgress.recoil, -1, -1, 5));
                                progress = PartProgress.warmup;
                                heatProgress = PartProgress.recoil;
                                heatColor = he;
                            }},
                            new DrawArrowSequence("-arrow") {{
                                x = y = 0;
                                layer = Layer.effect;
                                spacing = 16 / 4f;
                                arrows = 3;
                                progress = colorProgress = PartProgress.warmup.curve(Interp.smooth);
                                color = he;
                                colorTo = he;
                            }});
                }};

                shootType = WHBullets.AnnihilateBullet;
            }

            @Override
            public void setStats() {
                super.setStats();
                stats.remove(Stat.ammo);
                stats.add(Stat.ammo, UIUtils.ammo(ObjectMap.of(this, shootType)));
            }

            @Override
            public void init() {
                WHItemTurret.intTurret(this);
                super.init();
            }
        };

        Erase = new WHItemTurret("Erase") {
            {
                requirements(Category.turret, with(WHItems.armorAlloy, 1000, WHItems.molybdenumAlloy, 2000,
                        WHItems.resonantCrystal, 800, WHItems.sealedPromethium, 300, WHItems.protocolChip, 900));

                size = 6;
                reload = 630;
                range = 82 * tilesize;
                rotateSpeed = 0.8f;

                targetAir = false;

                shake = 2;
                recoil = 5;

                heatColor = Pal.turretHeat;

                recoilTime = cooldownTime = 200;

                inaccuracy = 0.5f;

                shootY = 84 / 4f;

                shootSound = shootTank;
                soundPitchMin = 0.8f;
                soundPitchMax = 1f;

                ammoPerShot = 12;
                maxAmmo = ammoPerShot * 4;
                shoot.firstShotDelay = 60;

                velocityRnd = 0.1f;

                newTargetInterval = 40f;

                minWarmup = 0.9f;
                shootWarmupSpeed = 0.02f;
                warmupMaintainTime = 120f;

                ammoEjectBack = 19;

                coolantMultiplier = 0.55f;
                liquidCapacity = 120;
                consumePower(4000 / 60f);
                coolant = consumeCoolant(120 / 60f);
                ammoUseEffect = new MultiEffect(
                        new Effect(120, e -> {
                            color(Pal.lightOrange, Pal.lightishGray, Pal.lightishGray, e.fin());
                            alpha(e.fout(0.5f));
                            float rot = Math.abs(e.rotation) - 90;

                            float len = (4f + e.finpow() * 20);
                            float lr = rot - 90 + Mathf.randomSeed(e.id + 1145, -15f * e.fin(), 15f * e.fin());

                            Draw.rect(Core.atlas.find("casing"),
                                    e.x + trnsx(lr, len) + Mathf.randomSeedRange(e.id + 7, 3f * e.fin()),
                                    e.y + trnsy(lr, len) + Mathf.randomSeedRange(e.id + 8, 3f * e.fin()),
                                    5, 20, rot);
                        }));

                var haloProgress = PartProgress.warmup.delay(0.5f);

                float haloY = -15f, haloRotSpeed = 1f, haloRad = 16f;
                Color c = ShootOrange.cpy().lerp(Pal.slagOrange, 0.2f);

                drawer = new DrawTurret(WarHammerMod.name("turret-")) {{
                    parts.addAll(
                            new RegionPart("-barrel") {{
                                mirror = false;
                                layerOffset = -0.0002f;
                                moveY = -8;
                                progress = heatProgress = PartProgress.recoil.curve(Interp.smooth);
                                heatColor = Pal.turretHeat.cpy().lerp(Pal.lighterOrange, 0.2f);
                            }},
                            new RegionPart("-side-barrel") {{
                                mirror = true;
                                under = true;
                                x = 0;
                                y = 0;
                                moveY = -5;
                                progress = heatProgress = PartProgress.recoil.curve(Interp.pow5In);
                                heatColor = WHPal.Heat.cpy().lerp(Pal.lighterOrange, 0.3f);
                            }},
                            new RegionPart("-side") {{
                                mirror = true;
                                under = true;
                                x = 0;
                                y = 0;
                                moveX = 1;
                                moveRot = 3;
                                moves.add(new PartMove(PartProgress.recoil, -moveX, -4, -10));
                                progress = PartProgress.warmup;
                                heatProgress = PartProgress.warmup;
                                heatColor = WHPal.Heat;
                            }},
                            new ShapePart() {{
                                progress = PartProgress.warmup.delay(0.2f);
                                color = c;
                                circle = true;
                                hollow = true;
                                stroke = 0f;
                                strokeTo = 2f;
                                radius = 10f;
                                layer = Layer.effect;
                                y = haloY;
                                rotateSpeed = haloRotSpeed;
                            }},
                            new ShapePart() {{
                                progress = PartProgress.warmup.delay(0.2f);
                                color = c;
                                hollow = true;
                                stroke = 0f;
                                strokeTo = 2;
                                radius = 8;
                                layer = Layer.effect;
                                y = haloY;
                                rotateSpeed = haloRotSpeed;
                            }},
                            new ShapePart() {{
                                progress = PartProgress.warmup.delay(0.2f);
                                color = c;
                                circle = true;
                                hollow = true;
                                stroke = 0f;
                                strokeTo = 1.6f;
                                radius = 4f;
                                layer = Layer.effect;
                                y = haloY;
                                rotateSpeed = haloRotSpeed;
                            }},
                            //side
                            new HaloPart() {{
                                progress = PartProgress.warmup.blend(p -> Mathf.sin(12f, 1f) * p.warmup, 0.1f);
                                color = c;
                                layer = Layer.effect;
                                y = haloY;

                                haloRotation = 90f;
                                shapeMoveRot = 30;
                                shapes = 1;
                                mirror = true;
                                triLength = 0f;
                                triLengthTo = 23f;
                                haloRadius = haloRad;
                                tri = true;
                                radius = 6f;
                            }},
                            new HaloPart() {{
                                progress = PartProgress.warmup.blend(p -> Mathf.sin(12f, 1f) * p.warmup, 0.1f);
                                color = c;
                                layer = Layer.effect;
                                y = haloY;

                                haloRotation = 90f;
                                shapeMoveRot = 30;
                                shapes = 1;
                                mirror = true;
                                triLength = 0f;
                                triLengthTo = 7f;
                                haloRadius = haloRad;
                                tri = true;
                                radius = 6f;
                                shapeRotation = 180f;
                            }},
                            //sideTilt
                            new HaloPart() {{
                                progress = haloProgress;
                                color = c;
                                layer = Layer.effect;
                                y = haloY;

                                haloRotation = 35;
                                shapes = 2;
                                triLength = 0f;
                                triLengthTo = 20f;
                                haloRadius = haloRad;
                                tri = true;
                                radius = 4f;
                            }},
                            new HaloPart() {{
                                progress = haloProgress;
                                color = c;
                                layer = Layer.effect;
                                y = haloY;

                                haloRotation = 35;
                                shapes = 2;
                                triLength = 0f;
                                triLengthTo = 5f;
                                haloRadius = haloRad;
                                tri = true;
                                radius = 4f;
                                shapeRotation = 180f;
                            }},
                            //surround
                            new HaloPart() {{
                                progress = haloProgress;
                                color = c;
                                layer = Layer.effect;
                                y = haloY;
                                haloRotateSpeed = haloRotSpeed;

                                shapes = 4;
                                sides = 4;
                                radius = 0;
                                radiusTo = 4;
                                haloRotation = 45f;
                                haloRadius = haloRad - 3;
                            }}
                    );
                }};

                ammo(
                        WHItems.molybdenumAlloy, WHBullets.EraseMolybdenumAlloy,
                        WHItems.refineCeramite, WHBullets.EraseAdamantium);
            }
        };


        Hector = new WHItemTurret("Hector") {
            {
                requirements(Category.turret, with(WHItems.ceramite, 2000, WHItems.armorAlloy, 2000, WHItems.molybdenumAlloy, 1300,
                        WHItems.culverCrystal, 1500, WHItems.sealedPromethium, 1200, WHItems.protocolChip, 800, WHItems.adamantium, 1000));

                size = 8;
                reload = 720;
                range = 720;
                rotateSpeed = 0.5f;

                shake = 2;
                recoil = 5;

                heatColor = Pal.turretHeat;

                cooldownTime = recoilTime = 240;

                inaccuracy = 3;

                shootY = 112 / 4f;

                shootSound = Sounds.shootSmite;

                ammoPerShot = 20;
                maxAmmo = ammoPerShot * 4;

                reloadWhileCharging = false;

                velocityRnd = 0.1f;

                shootWarmupSpeed = 0.07f;
                minWarmup = 0.95f;

                ammoEjectBack = 14;

                coolantMultiplier = 0.7f;
                liquidCapacity = 60;
                consumePower(900 / 60f);
                coolant = consumeCoolant(45 / 60f);
                ammoUseEffect = new MultiEffect(
                        new Effect(120, e -> {
                            color(Pal.lightOrange, Pal.lightishGray, Pal.lightishGray, e.fin());
                            alpha(e.fout(0.5f));
                            float rot = Math.abs(e.rotation) - 90;

                            float len = (4f + e.finpow() * 20);
                            float lr = rot - 90 + Mathf.randomSeed(e.id + 1145, -15f * e.fin(), 15f * e.fin());

                            Draw.rect(Core.atlas.find("casing"),
                                    e.x + trnsx(lr, len) + Mathf.randomSeedRange(e.id + 7, 3f * e.fin()),
                                    e.y + trnsy(lr, len) + Mathf.randomSeedRange(e.id + 8, 3f * e.fin()),
                                    5, 15, rot);

                            e.scaled(30, a -> {
                                color(Pal.lighterOrange, Color.gray, a.fin());
                                randLenVectors(a.id, 4, 30, a.rotation - 180, 30f * a.fin(), (x, y) -> {
                                    Fill.circle(a.x + x, a.y + y, a.fout() * 5f);
                                });
                            });
                        }));

                Color heatC = WHPal.Heat;

                PartProgress pg = PartProgress.smoothReload.curve(Interp.smooth).inv()
                        /* .apply(PartProgress.warmup,(a,b)->a*b)*/;

                PartProgress pg1 = pg.compress(0f, 0.2f);
                PartProgress pg2 = pg.compress(0.2f, 0.4f);
                PartProgress pg3 = pg.compress(0.4f, 0.6f);
                PartProgress pg4 = pg.compress(0.6f, 0.75f);

                drawer = new DrawTurret(WarHammerMod.name("turret-")) {{
                    parts.addAll(
                            new RegionPart("-barrel") {{
                                mirror = false;
                                under = true;
                                moveY = -4;
                                heatProgress = progress = PartProgress.recoil;
                                heatColor = heatC;
                            }},
                            new RegionPart("-ammo") {{
                                under = true;
                                layerOffset = -0.001f;
                                x = 17f / 4f;
                                moveX = -17 / 4f;
                                progress = pg1;

                                moves.add(new PartMove(pg2, 0f, 15 / 4f, 0f));

                                color = new Color(1f, 1f, 1f, 0f);
                                colorTo = Color.white;
                                outline = false;
                            }},
                            new RegionPart("-ammo-cap1") {{
                                under = true;

                                x = 32 / 4f;
                                moveX = -32 / 4f;
                                progress = pg1;

                                moves.add(new PartMove(pg3, 0f, 29 / 4f, 0f));
                                outline = false;
                            }},
                            new RegionPart("-ammo-cap2") {{
                                under = true;
                                moveY = -21 / 4f;
                                progress = pg4;
                                outline = false;
                            }},
                            new RegionPart("-ammo-cap3") {{
                                under = true;
                                layerOffset = -0.0001f;
                                moveY = 19 / 4f;
                                progress = pg2;
                                outline = false;
                            }},
                            new RegionPart("-ammo-bottom") {{
                                layerOffset = -0.012f;
                                outline = false;
                            }},
                            new RailShootPart() {{
                                color = Pal.accent;
                                layer = Layer.effect;
                                y = shootY + 10 / 4f;
                            }}
                    );
                }};

                ammo(
                        WHItems.adamantium, WHBullets.HectorAdamantium);
            }

            @Override
            public void init() {
                super.init();
                buildType = HectorBuild::new;
            }

            public class HectorBuild extends ItemTurretBuild {
                private boolean coolingWarmup = false;

                @Override
                protected void bullet(BulletType type, float xOffset, float yOffset, float angleOffset, Mover mover) {
                    super.bullet(type, xOffset, yOffset, angleOffset, mover);
                    coolingWarmup = true;
                }

                @Override
                public boolean isShooting() {
                    return !coolingWarmup && super.isShooting();
                }

                @Override
                public void updateTile() {
                    if (coolingWarmup) {
                        warmupHold = 0f;
                    }
                    super.updateTile();
                    if (coolingWarmup) {
                        warmupHold = 0f;
                        if (shootWarmup <= 0.001f) {
                            shootWarmup = 0f;
                            coolingWarmup = false;
                        }
                    }
                }

                @Override
                public void write(Writes write) {
                    super.write(write);
                    write.bool(coolingWarmup);
                }

                @Override
                public void read(Reads read, byte revision) {
                    super.read(read, revision);
                    coolingWarmup = revision >= 3 && read.bool();
                }

                @Override
                public byte version() {
                    return 3;
                }
            }
        };

        //Test


        AirRaiderCallBlock test = new AirRaiderCallBlock("tactical-command-center") {{
            requirements(Category.turret, with(WHItems.manganeseSteel, 500, Items.carbide, 200, WHItems.ceramite, 200, WHItems.refineCeramite, 100, WHItems.sealedPromethium, 50));
            buildVisibility = BuildVisibility.sandboxOnly;
            size = 4;

            addPlan(0, "strafe-mode", WHUnitTypes.airRaiderS, 10, true);
            addPlan(1, "missile-mode", WHUnitTypes.airRaiderM, 8, false);
            addPlan(2, "bomb-mode", WHUnitTypes.airRaiderB, 30, false);

            consumePower(100f);
        }};

        AirRaider airRaider = new AirRaider("air-raider") {{
            requirements(Category.turret, with(WHItems.manganeseSteel, 500, Items.carbide, 200, WHItems.ceramite, 200, WHItems.refineCeramite, 100, WHItems.sealedPromethium, 50));
            buildVisibility = BuildVisibility.sandboxOnly;
            shoot = new ShootSummon(0, 0, 120, 0) {{
                shots = 4;
                shotDelay = 8f;
            }};

            drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawCrucibleFlame() {{
                alpha = 0.375f;
                particles = 20;
                particleSize = 2.6f;
                particleRad = 7f;
                flameColor = WHPal.ShootOrange;
                midColor = WHPal.ShootOrange.cpy().lerp(Color.white, 0.1f);
            }}, new DrawDefault());

            size = 3;
            consumePowerCond(6f, AirRaiderBuild::isCharging);
            consumeItem(WHItems.sealedPromethium, 4);
            itemCapacity = 16;
            health = 4500;

            triggeredEffect = new Effect(45f, e -> {
                Draw.color(WHPal.ShootOrange);
                Lines.stroke(e.fout() * 2f);
                Lines.square(e.x, e.y, size * tilesize / 2f + tilesize * 1.5f * e.fin(Interp.pow2In));
            });

            bullet = WHBullets.airRaiderMissile;
        }};

        TestShaderBlock testShaderBlock = new TestShaderBlock("test-shader-block") {{
            requirements(Category.effect, with(WHItems.manganese, 100, Items.titanium, 75, Items.silicon, 125));
            buildVisibility = BuildVisibility.sandboxOnly;
            size = 3;
            phaseRadiusBoost = 80f;
            radius = 101.7f;
            shieldHealth = 750f;
            cooldownNormal = 1.5f;
            cooldownLiquid = 1.2f;
            cooldownBrokenBase = 0.35f;

            itemConsumer = consumeItem(Items.phaseFabric).boost();
            consumePower(4f);
        }};


        sb6 = new PowerTurret("lancer") {
            {
                requirements(Category.turret, with(WHItems.manganese, 60, WHItems.manganese, 70, Items.silicon, 60, Items.titanium, 30));
                buildVisibility = BuildVisibility.sandboxOnly;

                size = 2;
                scaledHealth = 280;

                range = 240f;
                reload = 5f;

                targetAir = false;
                moveWhileCharging = false;

                recoil = 2f;
                shake = 2f;

                heatColor = Color.red;

                shootEffect = Fx.none;
                smokeEffect = Fx.none;

                accurateDelay = false;

                shootSound = shootLancer;

                coolant = consumeCoolant(0.2f);
                consumePower(6f);

                shootType = new FlameTrailBulletType(4f, 0f) {{
                    trailLength = 12; // History length in ticks; about speed * trailLength world units.
                    trailWidth = 9f; // Base half-width in world units before the flame profile.
                    lifetime = 60f;
                    hitEffect = despawnEffect = Fx.none;
                }};
            }
        };

        sbSound = new WHItemTurret("test-sound-turret") {
            private final BulletType copperBullet = testSoundBullet();
            private final BulletType leadBullet = testSoundBullet();
            private final BulletType graphiteBullet = testSoundBullet();
            private final BulletType siliconBullet = testSoundBullet();
            private final BulletType titaniumBullet = testSoundBullet();
            private final BulletType thoriumBullet = testSoundBullet();
            private final BulletType manganeseBullet = testSoundBullet();
            private final BulletType chromiumBullet = testSoundBullet();
            private final BulletType manganeseSteelBullet = testSoundBullet();
            private final BulletType cobaltBullet = testSoundBullet();
            private final BulletType cobaltNitrideBullet = testSoundBullet();
            private final BulletType ceramiteBullet = testSoundBullet();
            private final BulletType refineCeramiteBullet = testSoundBullet();
            private final BulletType sealedPromethiumBullet = testSoundBullet();
            private final BulletType metaglassBullet = testSoundBullet();
            private final BulletType plastaniumBullet = testSoundBullet();
            private final BulletType carbideBullet = testSoundBullet();
            private final BulletType surgeAlloyBullet = testSoundBullet();
            private final BulletType phaseFabricBullet = testSoundBullet();
            private final BulletType sandBullet = testSoundBullet();
            private final BulletType scrapBullet = testSoundBullet();
            private final BulletType coalBullet = testSoundBullet();
            private final BulletType pyratiteBullet = testSoundBullet();
            private final BulletType blastCompoundBullet = testSoundBullet();
            private final BulletType sporePodBullet = testSoundBullet();
            private final BulletType berylliumBullet = testSoundBullet();
            private final BulletType tungstenBullet = testSoundBullet();
            private final BulletType oxideBullet = testSoundBullet();

            private BulletType testSoundBullet() {
                return new BasicBulletType(6f, 35f) {{
                    width = 7f;
                    height = 9f;
                    lifetime = 45f;
                    shootEffect = Fx.shootSmall;
                    smokeEffect = Fx.shootSmallSmoke;
                    hitEffect = Fx.hitBulletSmall;
                    despawnEffect = Fx.none;
                }};
            }

            {
                requirements(Category.turret, BuildVisibility.sandboxOnly, with(Items.copper, 1));
                buildVisibility = BuildVisibility.sandboxOnly;
                alwaysUnlocked = true;

                size = 2;
                health = 300;

                range = 220f;
                reload = 15f;
                rotateSpeed = 12f;
                shootCone = 20f;
                inaccuracy = 2f;

                recoil = 0.6f;
                shootY = 6f;

                shootSound = Sounds.none;

                coolant = consumeCoolant(0.2f);

                buildType = SoundTestTurretBuild::new;

                maxAmmo = 200;
                ammoPerShot = 1;

                ammo(
                        Items.copper, copperBullet,
                        Items.lead, leadBullet,
                        Items.graphite, graphiteBullet,
                        Items.silicon, siliconBullet,
                        Items.titanium, titaniumBullet,
                        Items.thorium, thoriumBullet,
                        WHItems.manganese, manganeseBullet,
                        WHItems.chromium, chromiumBullet,
                        WHItems.manganeseSteel, manganeseSteelBullet,
                        WHItems.cobalt, cobaltBullet,
                        WHItems.cobaltNitride, cobaltNitrideBullet,
                        WHItems.ceramite, ceramiteBullet,
                        WHItems.refineCeramite, refineCeramiteBullet,
                        WHItems.sealedPromethium, sealedPromethiumBullet,
                        Items.metaglass, metaglassBullet,
                        Items.plastanium, plastaniumBullet,
                        Items.carbide, carbideBullet,
                        Items.surgeAlloy, surgeAlloyBullet,
                        Items.phaseFabric, phaseFabricBullet,
                        Items.sand, sandBullet,
                        Items.scrap, scrapBullet,
                        Items.coal, coalBullet,
                        Items.pyratite, pyratiteBullet,
                        Items.blastCompound, blastCompoundBullet,
                        Items.sporePod, sporePodBullet,
                        Items.beryllium, berylliumBullet,
                        Items.tungsten, tungstenBullet,
                        Items.oxide, oxideBullet
                );
            }

            public class SoundTestTurretBuild extends ItemTurretBuild {
                private final ObjectMap<BulletType, Sound> soundByBullet = ObjectMap.of(
                        copperBullet, WHSounds.alert2,
                        leadBullet, WHSounds.launch,
                        graphiteBullet, WHSounds.hugeBlast,
                        /*   siliconBullet, WHSounds.hugeShoot,*/
                        /*  titaniumBullet, WHSounds.shock,*/
                        thoriumBullet, WHSounds.jump,
                        /*  manganeseBullet, WHSounds.lightningShoot,*/
                        chromiumBullet, WHSounds.blast,
                        manganeseSteelBullet, WHSounds.energyShoot,
                        cobaltNitrideBullet, WHSounds.machineGunShoot,
                        ceramiteBullet, WHSounds.sniperShoot,
                        refineCeramiteBullet, WHSounds.rifleLaser,
                        /*    sealedPromethiumBullet, WHSounds.shootGunDouble,*/
                        metaglassBullet, WHSounds.laser2,
                        plastaniumBullet, WHSounds.laser3,
                        carbideBullet, WHSounds.laser4,
                        surgeAlloyBullet, WHSounds.laser5,
                        phaseFabricBullet, WHSounds.largeBeam,
                        sandBullet, WHSounds.abyssalGlareLoop,
                        scrapBullet, WHSounds.cryoflamerLoop,
                        coalBullet, WHSounds.heavyAdjudicatorFire01,
                        pyratiteBullet, WHSounds.highIntensLaserLoop,
                        blastCompoundBullet, WHSounds.hypervelDriverFire01,
                        sporePodBullet, WHSounds.kineticBlaster01,
                        /*   berylliumBullet, WHSounds.plasmaCannonFire01,*/
                        tungstenBullet, WHSounds.pulseLaserFire01,
                        oxideBullet, WHSounds.voltaicCannonFire01
                );

                @Override
                protected void shoot(BulletType type) {
                    super.shoot(type);
                    Sound sound = soundByBullet.get(type);
                    if (sound != null) {
                        sound.at(x, y, Mathf.random(0.95f, 1.05f), 1f);
                    }
                }
            }
        };


        sb1 = new MultiCrafter("multi-crafter-test") {{
            requirements(Category.crafting, BuildVisibility.sandboxOnly, with(Items.copper, 114514));
            buildVisibility = BuildVisibility.sandboxOnly;
            alwaysUnlocked = true;
            size = 3;
            health = 1200;
            hasDoubleOutput = true;
            rotate = true;
            rotateDraw = true;
            itemCapacity = 80;
            liquidCapacity = 180f;
            maxList = 6;
            useBlockDrawer = false;

            craftPlans = SeqF.with(
                    new MultiCrafter.CraftPlan() {{
                        craftTime = 90f;
                        consumeItems(with(Items.copper, 2, Items.lead, 1));
                        consumeLiquid(Liquids.water, 10f / 60f);
                        consumePower(2f);
                        outputItems = with(Items.graphite, 2);
                        outputLiquids = LiquidStack.with(Liquids.slag, 8f / 60f);
                        craftEffect = Fx.smeltsmoke;
                        drawer = new DrawMulti(new DrawDefault(), new DrawFlame(Pal.slagOrange));
                    }},
                    new MultiCrafter.CraftPlan() {{
                        craftTime = 120f;
                        consumeItem(Items.sand, 3);
                        consumeLiquids(LiquidStack.with(Liquids.water, 12f / 60f, Liquids.oil, 8f / 60f));
                        consumePower(3f);
                        outputItems = with(Items.scrap, 1);
                        outputLiquids = LiquidStack.with(Liquids.hydrogen, 12f / 60f, Liquids.ozone, 6f / 60f);
                        liquidOutputDirections = new int[]{0, 2};
                        updateEffect = Fx.bubble;
                        drawer = new DrawMulti(
                                new DrawDefault(),
                                new DrawLiquidTile(Liquids.water),
                                new DrawBubbles(Liquids.ozone.color)
                        );
                    }},
                    new MultiCrafter.CraftPlan() {{
                        craftTime = 180f;
                        consumeItem(Items.silicon, 2);
                        consumePower(1f);
                        consumePayloads(PayloadStack.with(Blocks.router, 1));
                        outputItems = with(Items.phaseFabric, 1);
                        outputLiquids = LiquidStack.with(Liquids.cryofluid, 6f / 60f);
                        powerProduction = 2f;
                        updateEffect = Fx.generatespark;
                        drawer = new DrawMulti(
                                new DrawDefault(),
                                new DrawCircles() {{
                                    color = Pal.techBlue;
                                    amount = 3;
                                    radius = 8f;
                                }}
                        );
                    }},
                    new MultiCrafter.CraftPlan() {{
                        craftTime = 150f;
                        heatRequirement = 8f;
                        maxHeatEfficiency = 2f;
                        consumeItems(with(Items.thorium, 2, Items.tungsten, 2));
                        consumeLiquid(Liquids.slag, 10f / 60f);
                        outputItems = with(Items.surgeAlloy, 1);
                        heatOutput = 4f;
                        powerProduction = 10;
                        craftEffect = Fx.surgeCruciSmoke;
                        drawer = new DrawMulti(new DrawDefault(), new DrawHeatInput(), new DrawHeatOutput());
                    }},
                    new MultiCrafter.CraftPlan() {{
                        craftTime = 150f;
                        heatRequirement = 8f;
                        maxHeatEfficiency = 2f;
                        consumePayloads(PayloadStack.with(Blocks.copperWall, 1));
                        consumeItems(with(Items.thorium, 2, Items.tungsten, 2));
                        outputItems = with(Items.surgeAlloy, 1);
                        heatOutput = 4f;
                        powerProduction = 10;
                        craftEffect = Fx.surgeCruciSmoke;
                        drawer = new DrawMulti(new DrawDefault(), new DrawHeatInput(), new DrawHeatOutput());
                    }}
            );
        }};

        // from EU
        randomer = new Randomer("randomer1") {
            {
                requirements(Category.distribution, with(Items.silicon, 114514));
                alwaysUnlocked = true;
                buildVisibility = BuildVisibility.sandboxOnly;
            }
        };


        sb2 = new ChainDrill("electric-drill2") {
            {
                requirements(Category.production, BuildVisibility.sandboxOnly, with(WHItems.armorAlloy, 114514));
                tier = 3;
                drillTime = 200;
                size = 2;
                consumePower(0.5f);
                liquidCapacity = 50f;

                consumeLiquid(WHLiquids.swageWater, 10 / 60f).boost();
            }
        };

        sb3 = new MechanicalArm("m-arm") {
            {
                requirements(Category.production, BuildVisibility.sandboxOnly, with(WHItems.armorAlloy, 114514));
                size = 2;
                transferAmount = 80;
                consumePower(0.5f);
                liquidCapacity = 50f;
            }
        };


    }

    private static final class FlameTrailData {
        final float length;
        final @Nullable Turret.TurretBuild turret;

        FlameTrailData(float length, @Nullable Turret.TurretBuild turret) {
            this.length = length;
            this.turret = turret;
        }
    }

    private static FlameTrailData flameTrailData(Bullet b, float length) {
        return new FlameTrailData(length, b.owner instanceof Turret.TurretBuild turret ? turret : null);
    }


    public static void applyCalculatedResearchCostMultipliers() {
        Vars.content.blocks().each(block -> {
            if (block.minfo == null || block.minfo.mod == null || !WarHammerMod.ModName.equals(block.minfo.mod.name))
                return;

            if (block.requirements == null || block.requirements.length == 0) {
                block.researchCostMultiplier = 0.05f;
                block.researchCost = ItemStack.empty;
                return;
            }

            block.researchCostMultiplier = Mathf.clamp(
                    Mathf.round(calculateResearchMultiplier(block.requirements, block.size, block.consPower == null ? 0f : block.consPower.usage) * 20f) / 20f, 0.01f, 0.7f);

            block.researchCost = new ItemStack[block.requirements.length];
            for (int i = 0; i < block.requirements.length; i++) {
                ItemStack requirement = block.requirements[i];
                float baseCost = 40 + Mathf.pow(requirement.amount, 0.9f) * 9f
                        * block.researchCostMultipliers.get(requirement.item, 1f);
                int researchAmount = Math.max(Math.max(block.size * block.size * 10, 40), Mathf.round(baseCost * block.researchCostMultiplier, 10));
                block.researchCost[i] = new ItemStack(requirement.item, researchAmount);
            }
        });

        Vars.content.units().each(unit -> {
            if (unit.minfo == null || unit.minfo.mod == null || !WarHammerMod.ModName.equals(unit.minfo.mod.name))
                return;

            ItemStack[] requirements = unit.getRequirements(null, null);
            if (requirements == null || requirements.length == 0) {
                unit.researchCostMultiplier = 0.01f;
                return;
            }

            float multiplier = calculateResearchMultiplier(requirements, Math.max(1f, unit.hitSize / 8f), 0f);
            for (ItemStack requirement : requirements) {
                multiplier = Math.max(multiplier, 1000f / requirement.amount);
            }
            unit.researchCostMultiplier = Math.max(0.01f, Mathf.ceil(multiplier * 20f) / 20f);
        });
    }

    private static float calculateResearchMultiplier(ItemStack[] requirements, float size, float powerPerTick) {
        float materialAmount = 0f;
        float hardnessAmount = 0f;
        float synthesisAmount = 0f;
        for (ItemStack requirement : requirements) {
            float amount = requirement.amount;
            materialAmount += amount;
            hardnessAmount += amount * requirement.item.hardness;
            synthesisAmount += amount * calculateItemSynthesisDifficulty(requirement.item, new SeqF<>());
        }

        float averageHardness = hardnessAmount / materialAmount;
        float averageSynthesis = synthesisAmount / materialAmount;
        float powerPerSecond = powerPerTick * 60f;
        return 0.4f
                + 0.3f * (float) Math.log1p(materialAmount / 100f)
                + 0.2f * Mathf.sqrt(averageHardness)
                + 0.8f * Mathf.sqrt(averageSynthesis)
                + 0.1f * Mathf.sqrt(requirements.length)
                + 0.15f * Math.max(0f, size - 1f)
                + 0.1f * (float) Math.log1p(powerPerSecond / 100f);
    }

    private static float calculateItemSynthesisDifficulty(Item item, Seq<Item> visiting) {
        if (item == null || visiting.contains(item)) return item == null ? 0f : Math.max(0f, item.cost - 1f);

        float baseDifficulty = Math.max(0f, item.cost - 1f);
        ItemStack[] recipe = null;
        float outputAmount = 1f;

        if (item == Items.graphite) {
            recipe = with(Items.coal, 2);
        } else if (item == Items.silicon) {
            recipe = with(Items.sand, 1, Items.coal, 1);
        } else if (item == Items.plastanium) {
            recipe = with(Items.titanium, 2);
            outputAmount = 2f;
        } else if (item == Items.phaseFabric) {
            recipe = with(Items.thorium, 4, Items.sand, 10);
        } else if (item == Items.surgeAlloy) {
            recipe = with(Items.copper, 3, Items.lead, 4, Items.titanium, 2, Items.silicon, 2);
        } else if (item == Items.pyratite) {
            recipe = with(Items.coal, 1, Items.lead, 1, Items.sand, 1);
        } else if (item == Items.blastCompound) {
            recipe = with(Items.pyratite, 1, Items.sporePod, 1);
        } else if (item == Items.metaglass) {
            recipe = with(Items.sand, 1, Items.lead, 1);
        } else if (item == Items.oxide) {
            recipe = with(Items.beryllium, 1);
        } else if (item == Items.carbide) {
            recipe = with(Items.tungsten, 1, Items.graphite, 1);
        } else if (item == Items.fissileMatter) {
            recipe = with(Items.thorium, 1);
        } else if (item == WHItems.uranium) {
            recipe = with(Items.tungsten, 1);
            outputAmount = 2f;
        } else if (item == WHItems.molybdenum) {
            recipe = with(Items.surgeAlloy, 1);
            outputAmount = 3f;
        } else if (item == WHItems.vibranium) {
            recipe = with(WHItems.molybdenumAlloy, 1);
            outputAmount = 2f;
        } else if (item == WHItems.manganeseSteel) {
            recipe = with(WHItems.manganese, 2, WHItems.chromium, 2);
        } else if (item == WHItems.combustible) {
            recipe = with(WHItems.chromium, 2, WHItems.oreSand, 2);
            outputAmount = 2f;
        } else if (item == WHItems.cobaltNitride) {
            recipe = with(WHItems.cobalt, 2, Items.silicon, 4);
            outputAmount = 2f;
        } else if (item == WHItems.armorAlloy) {
            recipe = with(WHItems.manganeseSteel, 2, Items.metaglass, 2, Items.carbide, 1);
            outputAmount = 2f;
        } else if (item == WHItems.entanglement) {
            recipe = with(WHItems.uranium, 4, Items.silicon, 6);
            outputAmount = 2f;
        } else if (item == WHItems.ceramite) {
            recipe = with(Items.plastanium, 3, Items.tungsten, 4);
            outputAmount = 2f;
        } else if (item == WHItems.resonantCrystal) {
            recipe = with(WHItems.molybdenum, 4, Items.metaglass, 4, WHItems.combustible, 1);
            outputAmount = 3f;
        } else if (item == WHItems.culverCrystal) {
            recipe = with(WHItems.combustible, 2, WHItems.resonantCrystal, 2);
        } else if (item == WHItems.molybdenumAlloy) {
            recipe = with(WHItems.molybdenum, 2, WHItems.armorAlloy, 2);
            outputAmount = 2f;
        } else if (item == WHItems.refineCeramite) {
            recipe = with(WHItems.molybdenumAlloy, 2, WHItems.ceramite, 3);
            outputAmount = 3f;
        } else if (item == WHItems.protocolChip) {
            recipe = with(WHItems.resonantCrystal, 3, WHItems.molybdenumAlloy, 2);
            outputAmount = 3f;
        } else if (item == WHItems.sealedPromethium) {
            recipe = with(WHItems.entanglement, 1, WHItems.ceramite, 2, WHItems.combustible, 2);
            outputAmount = 3f;
        } else if (item == WHItems.adamantium) {
            recipe = with(WHItems.vibranium, 6, WHItems.refineCeramite, 3);
            outputAmount = 2f;
        } else if (item == Items.scrap || item == Items.copper || item == Items.lead
                || item == Items.coal || item == Items.titanium || item == Items.thorium
                || item == Items.sand || item == Items.sporePod || item == Items.beryllium
                || item == Items.tungsten || item == Items.dormantCyst
                || item == WHItems.imperium || item == WHItems.oreSand
                || item == WHItems.manganese || item == WHItems.chromium || item == WHItems.cobalt) {
            return baseDifficulty;
        }

        if (recipe == null) return baseDifficulty;

        visiting.add(item);
        float ingredientDifficulty = 0f;
        float inputAmount = 0f;
        for (ItemStack ingredient : recipe) {
            inputAmount += ingredient.amount;
            ingredientDifficulty += ingredient.amount * calculateItemSynthesisDifficulty(ingredient.item, visiting);
        }
        visiting.remove(item);

        return baseDifficulty + 0.08f
                + ingredientDifficulty / outputAmount
                + 0.04f * Mathf.sqrt(inputAmount / outputAmount);
    }
}

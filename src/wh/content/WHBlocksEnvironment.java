package wh.content;

import arc.Core;
import arc.graphics.Color;
import arc.graphics.g2d.TextureRegion;
import mindustry.content.Blocks;
import mindustry.content.Items;
import mindustry.content.StatusEffects;
import mindustry.graphics.CacheLayer;
import mindustry.graphics.MultiPacker;
import mindustry.graphics.Pal;
import mindustry.type.Category;
import mindustry.type.ItemStack;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.blocks.defense.Wall;
import mindustry.world.blocks.environment.*;
import mindustry.world.blocks.liquid.LiquidRouter;
import mindustry.world.meta.Attribute;
import mindustry.world.meta.BuildVisibility;
import wh.core.WarHammerMod;
import wh.entities.world.blocks.others.PipeRack;
import wh.entities.world.blocks.others.Road;
import wh.entities.world.blocks.others.WHShallowLiquid;

import static mindustry.type.ItemStack.with;

public class WHBlocksEnvironment {
    public static final Attribute hasPromethium = Attribute.add("promethium");
    public static Block road;
    //liquid
    public static Block radiationWater, radiationWaterDeep, effluent, effluentDeep;
    //ore
    public static Block promethium,
            graphiticOre, manganeseOre, chromiumOre, cobaltOre, uraniumOre, molybdenumOre, vibraniumOre,
            mineralSand, quartzSand, apatiteCoarse, promethiumSand, oilMineralSand, radiationSand,
            rustSand;
    //Liquid+Floor
    public static WHShallowLiquid mineralSandEffluentWater, mineralSandRadiationWater, radiationSandWater,
            oilMineralSandWater, rustSandWater;
    //Floor
    public static Block cementFloor, darkHotRock, darkMagmaRock, darkRock, darkRockCraters, gravel, darkMineralSandstone, darkMineralFloor, mineralSandFloor, chromiteStone, chromiteFloor, chromiteFloorDark, manganeseStone, manganeseFloor, cobaltStone, cobaltFloor,
            trachyte, oreShale, oreShale1, oreShale2, oreSalt, radiationCraters, radiationRockFloor,
            darkDacite,
            scorchedEarth, scorchedEarthFloor, scorchedStone;
    //Wall
    public static Block mineralSandWall, quartzSandWall, cementWall, darkRockWall, darkMineralSandstoneWall, chromiteWall, manganeseWall, cobaltWall,
            oreShaleWall, oreSaltWall, radiationRockWall,
            scorchedEarthWall, trachyteWall, darkMeltaWall, darkDaciteWall, rustSandWall,
            abandonedWall, abandonedWallLarge, abandonedFactory, abandonedFactoryBreak;
    //MeltaFloor
    public static Block darkMetalFloor1, darkMetalFloor2, darkMetalFloor3, darkMetalFloor4, darkMetalFloor5, darkMetalFloor6,
            darkMetalFloorDamage,
            metalTile1, metalTile2, metalTile3, metalTile4, metalTile5,
            metalTile6, metalTile7, metalTile8, metalTile9, metalTile10, metalTile11, metalTile12, metalTile13;
    public static Block decorativeBlock1, decorativeBlock2, decorativeBlock3, decorativeBlock4, decorativeBlock5,
            decorativeBlock6, decorativeBlock7, decorativeBlock8, decorativeBlock9, decorativeBlock10,
            decorativeFrame, decorativeBlock11, decorativeBlock12, pipeRack1, pipeRack2, pipeRack3;
    //AutoTileFloor
    public static Block cementTile1, cementTile2, cementTile3, cementTile4;
    //Vents
    public static Block quartzSandVent, apatiteVent, cementVent, darkRockVent, radiationRockVent, scorchedEarthVent, chromiteVent, manganeseVent, cobaltVent, oreShaleVent;
    //Boulders/Props
    public static Block quartzSandBoulder, chromiteBoulder, cobaltBoulder, darkRockBoulder, manganeseBoulder, mineralSandFloorBoulder, radiationBoulder,
            darkMineralSandBoulder, scorchedEarthBoulder, darkDaciteBoulder, rustBoulder, darkRockCrystal, quartzCrystalCluster, quartzCrystalClusterLarge,
            chromiteBlock, cobaltBlock, darkRockBlock, darkMineralSandBlock, manganeseBlock, mineralSandBlock,
            chromiteCrystalStone, cobaltCrystalStone, uraniumCrystalStone, molybdenumCrystalStone, radiationCrystal;


    public static void load() {
        road = new Road("road-autotile");

        graphiticOre = new OreBlock("graphitic-ore", Items.graphite) {{
            variants = 4;
        }};

        manganeseOre = new OreBlock("manganese-ore", WHItems.manganese) {{
            variants = 4;
        }};

        chromiumOre = new OreBlock("chromium-ore", WHItems.chromium);

        cobaltOre = new OreBlock("cobalt-ore", WHItems.cobalt) {{
            variants = 4;
        }};

        uraniumOre = new OreBlock("uranium-ore", WHItems.uranium) {{
            variants = 4;
        }};

        molybdenumOre = new OreBlock("molybdenum-ore", WHItems.molybdenum) {{
            variants = 3;
        }};

        vibraniumOre = new OreBlock("vibranium-ore", WHItems.vibranium) {{
            variants = 4;
        }};

        promethium = new Floor("promethium") {{
            speedMultiplier = 0.2f;
            variants = 0;
            status = StatusEffects.tarred;
            statusDuration = 90f;
            liquidDrop = WHLiquids.orePromethium;
            isLiquid = true;
            cacheLayer = CacheLayer.tar;
            obstructsLight = true;
        }};

        mineralSand = new Floor("mineral-sand") {
            {
                variants = 5;
                itemDrop = WHItems.oreSand;
                playerUnmineable = true;
                attributes.set(Attribute.oil, 0.5f);
                attributes.set(hasPromethium, 0.5f);
                hasColor = true;
            }

            @Override
            public void createIcons(MultiPacker packer) {
                super.createIcons(packer);
                mapColor.set(Color.valueOf("CDB99FF").lerp(WHItems.oreSand.color.cpy(), 0.35f)
                        .lerp(Color.gray.cpy(), 0.2f).rgba());
            }
        };

        quartzSand = new Floor("quartz-sand") {{
            variants = 4;
            itemDrop = Items.sand;
            playerUnmineable = true;
            attributes.set(Attribute.oil, 0.5f);
        }};

        apatiteCoarse = new Floor("apatite-coarse") {{
            variants = 6;
            itemDrop = WHItems.oreSand;
            playerUnmineable = true;
            attributes.set(Attribute.oil, 0.45f);
        }};

        oilMineralSand = new Floor("oil-mineral-sand") {{
            itemDrop = WHItems.oreSand;
            playerUnmineable = true;
            attributes.set(Attribute.oil, 2);
            attributes.set(hasPromethium, 0.5f);
        }};

        promethiumSand = new Floor("promethium-sand") {{
            itemDrop = WHItems.oreSand;
            playerUnmineable = true;
            attributes.set(Attribute.oil, 1f);
            attributes.set(hasPromethium, 1f);
        }};

        radiationSand = new Floor("radiation-sand") {{
            itemDrop = WHItems.oreSand;
            playerUnmineable = true;
            attributes.set(hasPromethium, 1f);
        }};


        radiationWaterDeep = new Floor("radio-water-deep") {{
            speedMultiplier = 0.2f;
            variants = 0;
            liquidDrop = WHLiquids.swageWater;
            liquidMultiplier = 1.5f;
            isLiquid = true;
            status = WHStatusEffects.rust;
            statusDuration = 120f;
            drownTime = 200f;
            cacheLayer = CacheLayer.water;
            albedo = 0.9f;
            supportsOverlay = true;
        }};

        radiationWater = new Floor("radio-water") {{
            speedMultiplier = 0.5f;
            variants = 0;
            status = WHStatusEffects.rust;
            statusDuration = 90f;
            liquidDrop = WHLiquids.swageWater;
            isLiquid = true;
            cacheLayer = CacheLayer.water;
            albedo = 0.9f;
            supportsOverlay = true;
        }};

        effluentDeep = new Floor("effluent-deep") {{
            speedMultiplier = 0.2f;
            variants = 0;
            liquidDrop = WHLiquids.swageWater;
            liquidMultiplier = 1.5f;
            isLiquid = true;
            status = WHStatusEffects.rust;
            statusDuration = 120f;
            drownTime = 200f;
            cacheLayer = CacheLayer.water;
            albedo = 0.9f;
            supportsOverlay = true;
        }};

        effluent = new Floor("effluent") {{
            cacheLayer = CacheLayer.water;
            speedMultiplier = 0.5f;
            variants = 0;
            status = WHStatusEffects.rust;
            statusDuration = 90f;
            liquidDrop = WHLiquids.swageWater;
            isLiquid = true;
            albedo = 0.9f;
            supportsOverlay = true;
        }};


        mineralSandEffluentWater = new WHShallowLiquid("mineral-sand-swagewater") {{
            speedMultiplier = 0.8f;
            statusDuration = 50f;
            albedo = 0.9f;
            liquidOpacity = 0.5f;
            supportsOverlay = true;
            mapColor.set(Color.valueOf("89826AFF"));
        }};

        mineralSandRadiationWater = new WHShallowLiquid("mineral-sand-radiowater") {{
            speedMultiplier = 0.8f;
            statusDuration = 50f;
            albedo = 0.9f;
            liquidOpacity = 0.5f;
            supportsOverlay = true;
            mapColor.set(Color.valueOf("D89F86FF"));
        }};

        radiationSandWater = new WHShallowLiquid("radiation-sandwater") {{
            speedMultiplier = 0.8f;
            statusDuration = 50f;
            albedo = 0.9f;
            supportsOverlay = true;
            liquidOpacity = 0.5f;
            mapColor.set(Color.valueOf("4C5044FF"));
        }};

        oilMineralSandWater = new WHShallowLiquid("oil-mineral-sandwater") {{
            speedMultiplier = 0.8f;
            statusDuration = 50f;
            albedo = 0.9f;
            supportsOverlay = true;
            liquidOpacity = 0.5f;
            mapColor.set(Color.valueOf("474A41FF"));
        }};

        cementFloor = new Floor("cement-floor") {{
            variants = 5;
        }};

        darkRock = new Floor("dark-rock") {{
            attributes.set(Attribute.water, -0.25f);
            variants = 4;
        }};

        darkHotRock = new Floor("dark-hot-rock") {{
            attributes.set(Attribute.heat, 0.6f);
            attributes.set(Attribute.water, -0.5f);
            blendGroup = darkRock;

            emitLight = true;
            lightRadius = 30f;
            lightColor = Color.orange.cpy().lerp(Pal.slagOrange, 0.15f).a(0.15f);
        }};

        darkMagmaRock = new Floor("dark-magma-rock") {{
            attributes.set(Attribute.heat, 0.8f);
            attributes.set(Attribute.water, -0.75f);
            blendGroup = darkRock;

            emitLight = true;
            lightRadius = 50f;
            lightColor = Color.orange.cpy().lerp(Pal.slagOrange, 0.15f).a(0.3f);
        }};

        darkRockCraters = new Floor("dark-rock-craters") {{
            variants = 3;
            attributes.set(Attribute.water, -0.4f);
            blendGroup = darkRock;
        }};

        gravel = new Floor("gravel") {{
            variants = 3;
            attributes.set(Attribute.water, -0.2f);
        }};

        darkDacite = new Floor("dark-dacite") {{
            variants = 3;
            attributes.set(Attribute.water, -0.3f);
        }};

        darkMineralSandstone = new Floor("dark-mineral-sandstone") {{
            itemDrop = WHItems.oreSand;
            playerUnmineable = true;
            attributes.set(Attribute.oil, 0.4f);
            attributes.set(hasPromethium, 0.4f);
        }

            @Override
            public void createIcons(MultiPacker packer) {
                super.createIcons(packer);
                mapColor.cpy().lerp(Pal.coalBlack, 0.5f);
            }
        };

        darkMineralFloor = new Floor("dark-mineral-floor") {{
            variants = 5;
            attributes.set(Attribute.oil, 0.35f);
            attributes.set(hasPromethium, 0.25f);
        }};

        mineralSandFloor = new Floor("mineral-sand-floor") {{
            variants = 5;
            attributes.set(Attribute.oil, 0.33f);
            attributes.set(hasPromethium, 0.22f);
        }};

        chromiteStone = new Floor("chromite-stone") {{
            variants = 3;
        }};

        chromiteFloor = new Floor("chromite-floor") {{
            variants = 5;
        }};

        chromiteFloorDark = new Floor("chromite-floor-dark") {{
            variants = 3;
        }};

        manganeseStone = new Floor("manganese-stone") {{
            variants = 3;
        }};

        manganeseFloor = new Floor("manganese-floor") {{
            variants = 4;
        }};

        cobaltStone = new Floor("cobalt-stone") {{
            variants = 4;
        }};

        cobaltFloor = new Floor("cobalt-floor") {{
            variants = 5;
        }};

        trachyte = new Floor("trachyte") {{
            variants = 5;
        }};

        oreShale = new Floor("ore-shale") {{
            variants = 4;
        }};

        oreShale1 = new Floor("ore-shale-1") {{
            variants = 3;
        }};

        oreShale2 = new Floor("ore-shale-2") {{
            variants = 4;
        }};

        oreSalt = new Floor("ore-salt") {{
            variants = 0;
            attributes.set(Attribute.water, 0.25f);
            attributes.set(Attribute.oil, 0.3f);
        }};

        radiationRockFloor = new Floor("radiation-rock-floor") {{
            attributes.set(Attribute.water, -1f);
        }};

        radiationCraters = new Floor("radiation-craters") {{
            attributes.set(Attribute.water, -1f);
            blendGroup = radiationRockFloor;
        }};

        rustSand = new Floor("rust-sand") {{
            variants = 4;
            attributes.set(Attribute.water, -0.1f);
            attributes.set(Attribute.oil, 0.2f);
        }};

        scorchedEarth = new Floor("scorched-earth") {{
            attributes.set(Attribute.water, 0.3f);
            variants = 5;
        }};

        scorchedEarthFloor = new Floor("scorched-earth-floor") {{
            attributes.set(Attribute.water, 0.3f);
            variants = 3;
        }};

        scorchedStone = new Floor("scorched-stone") {{
            variants = 4;
            attributes.set(Attribute.water, -1);
        }};

        rustSandWater = new WHShallowLiquid("rust-sandwater") {{
            liquidOpacity = 0.5f;
            speedMultiplier = 0.8f;
            statusDuration = 50f;
            albedo = 0.9f;
            supportsOverlay = true;
            mapColor.set(Color.valueOf("7A6753FF"));
        }};


        quartzSandVent = new SteamVent("quartz-sand-vent") {{
            parent = blendGroup = quartzSand;
            attributes.set(Attribute.steam, 1f);
        }};

        apatiteVent = new SteamVent("apatite-vent") {{
            parent = blendGroup = apatiteCoarse;
            attributes.set(Attribute.steam, 1f);
        }};

        cementVent = new SteamVent("cement-vent") {{
            parent = blendGroup = cementFloor;
            attributes.set(Attribute.steam, 1f);
        }};

        darkRockVent = new SteamVent("dark-rock-vent") {{
            parent = blendGroup = darkRock;
            attributes.set(Attribute.steam, 1f);
        }};

        chromiteVent = new SteamVent("chromite-vent") {{
            parent = blendGroup = chromiteStone;
            attributes.set(Attribute.steam, 1f);
        }};

        manganeseVent = new SteamVent("manganese-vent") {{
            parent = blendGroup = manganeseStone;
            attributes.set(Attribute.steam, 1f);
        }};

        cobaltVent = new SteamVent("cobalt-vent") {{
            parent = blendGroup = cobaltStone;
            attributes.set(Attribute.steam, 1f);
        }};

        oreShaleVent = new SteamVent("ore-shale-vent") {{
            parent = blendGroup = oreShale;
            attributes.set(Attribute.steam, 1f);
        }};

        radiationRockVent = new SteamVent("radiation-rock-vent") {{
            parent = blendGroup = radiationRockFloor;
            attributes.set(Attribute.steam, 1f);
        }};

        scorchedEarthVent = new SteamVent("scorched-earth-vent") {{
            parent = blendGroup = scorchedEarth;
            attributes.set(Attribute.steam, 1f);
        }};

      /*  titaniumCrystal = new Floor("titanium-crystal"){{
            attributes.set(Attribute.oil, 0.8f);
            variants = 4;
            dragMultiplier = 0.8f;
        }};

        titaniumCrystalStone = new Floor("titanium-crystal-stone"){{
            attributes.set(Attribute.oil, 1f);
            dragMultiplier = 0.8f;
        }};*/

        mineralSandWall = new StaticWall("mineral-sand-wall") {{
            mineralSand.asFloor().wall = this;
        }};

        quartzSandWall = new StaticWall("quartz-sand-wall") {{
            quartzSand.asFloor().wall = this;
        }};

        cementWall = new StaticWall("cement-wall") {{
            cementFloor.asFloor().wall = this;
        }};

        darkRockWall = new StaticWall("dark-rock-wall") {{
            darkRock.asFloor().wall = darkMagmaRock.asFloor().wall = darkHotRock.asFloor().wall = darkRockCraters.asFloor().wall = this;
        }};

        darkDaciteWall = new StaticWall("dark-dacite-wall") {{
            variants = 2;
            darkDacite.asFloor().wall = this;
        }};

        darkMineralSandstoneWall = new StaticWall("dark-mineral-sandstone-wall") {{
            darkMineralSandstone.asFloor().wall = this;
        }};

        chromiteWall = new StaticWall("chromite-wall") {{
            variants = 3;
            chromiteStone.asFloor().wall = this;
        }};

        manganeseWall = new StaticWall("manganese-wall") {{
            variants = 3;
            manganeseStone.asFloor().wall = this;
        }};

        cobaltWall = new StaticWall("cobalt-wall") {{
            variants = 3;
            cobaltStone.asFloor().wall = this;
        }};

        oreShaleWall = new StaticWall("ore-shale-wall") {{
            variants = 2;
            oreShale.asFloor().wall = oreShale1.asFloor().wall = oreShale2.asFloor().wall = this;
        }};

        oreSaltWall = new StaticWall("ore-salt-wall") {{
            variants = 2;
            oreSalt.asFloor().wall = this;
        }};

        radiationRockWall = new StaticWall("radiation-rock-wall") {{
            radiationSand.asFloor().wall = radiationRockFloor.asFloor().wall = this;
        }};

        rustSandWall = new StaticWall("rust-sand-wall") {{
            variants = 3;
            rustSand.asFloor().wall = this;
        }};

        scorchedEarthWall = new StaticWall("scorched-earth-wall") {{
            scorchedStone.asFloor().wall = scorchedEarth.asFloor().wall = scorchedEarthFloor.asFloor().wall = this;
        }};

      /*  titaniumCrystalWall = new StaticWall("titanium-crystal-wall"){{
            titaniumCrystalStone.asFloor().wall = titaniumCrystal.asFloor().wall = this;
        }};*/

        trachyteWall = new StaticWall("trachyte-wall") {{
            trachyte.asFloor().wall = this;
        }};

        abandonedWall = new Wall("abandoned-wall") {{
            health = 400;
            variants = 5;
            requirements(Category.defense, BuildVisibility.sandboxOnly, with(WHItems.manganese, 10, WHItems.chromium, 10));
        }};

        abandonedWallLarge = new Wall("abandoned-wall-large") {{
            size = 2;
            variants = 4;
            health = abandonedWall.health * 4;
            requirements(Category.defense, BuildVisibility.sandboxOnly, ItemStack.mult(abandonedWall.requirements, 4));
        }};

        abandonedFactory = new Wall("abandoned-factory") {{
            size = 4;
            health = 5500;
            variants = 4;
            requirements(Category.defense, BuildVisibility.sandboxOnly, ItemStack.mult(abandonedWall.requirements, 16));
        }};

        abandonedFactoryBreak = new Wall("abandoned-factory-break") {{
            size = 4;
            health = 5000;
            variants = 4;
            requirements(Category.defense, BuildVisibility.sandboxOnly, ItemStack.mult(abandonedWall.requirements, 14));
        }};

        decorativeBlock1 = decoration("decorative-block-1", 4, "decorative-block-1-1", "decorative-block-1-2");
        decorativeBlock2 = decoration("decorative-block-2", 4);

        decorativeBlock3 = new LiquidRouter("decorative-block-3") {{
            requirements(Category.liquid, BuildVisibility.sandboxOnly, with());
            size = 4;
            liquidPadding = 8;
            liquidCapacity = 1000;
            requirements(Category.defense, BuildVisibility.sandboxOnly, ItemStack.mult(abandonedWall.requirements, 14));
        }};

        decorativeBlock4 = decoration("decorative-block-4", 2, "decorative-block-4-1", "decorative-block-4-2", "decorative-block-4-3");
        decorativeBlock5 = decoration("decorative-block-5", 5);
        decorativeBlock6 = decoration("decorative-block-6", 5);
        decorativeBlock6.customShadow = true;
        decorativeBlock7 = decoration("decorative-block-7", 3, "decorative-block-7", "decorative-block-7-2");
        decorativeBlock8 = decoration("decorative-block-8", 3, "decorative-block-8", "decorative-block-8-2", "decorative-block-8-3");
        decorativeBlock9 = decoration("decorative-block-9", 3, "decorative-block-9-1", "decorative-block-9-2");
        decorativeBlock10 = decoration("decorative-block-10", 3);
        decorativeFrame = decoration("decorative-frame", 3, "decorative-block-10-1", "decorative-block-10-2", "decorative-block-10-3");
        decorativeBlock11 = decoration("decorative-block-11", 3, "decorative-block-11-1", "decorative-block-11-2", "decorative-block-11-3");
        decorativeBlock12 = decoration("decorative-block-12", 3);


        pipeRack1 = new PipeRack("pipe-rack-1");
        pipeRack2 = new PipeRack("pipe-rack-2");
        pipeRack3 = new PipeRack("pipe-rack-3");

        darkMeltaWall = new StaticWall("dark-melta-wall") {{
            variants = 4;
        }};

        quartzSandBoulder = new Prop("quartz-sand-boulder") {{
            variants = 3;
            quartzSand.asFloor().decoration = this;
        }};

        chromiteBoulder = new Prop("chromite-boulder") {{
            variants = 3;
            chromiteStone.asFloor().decoration = this;
        }};

        cobaltBoulder = new Prop("cobalt-boulder") {{
            variants = 3;
            cobaltStone.asFloor().decoration = this;
        }};

        darkRockBoulder = new Prop("dark-rock-boulder") {{
            variants = 3;
            darkRock.asFloor().decoration = darkHotRock.asFloor().decoration = darkMagmaRock.asFloor().decoration = darkRockCraters.asFloor().decoration = this;
        }};

        darkDaciteBoulder = new Prop("dark-dacite-boulder") {{
            variants = 3;
            darkDacite.asFloor().decoration = this;
        }};

        manganeseBoulder = new Prop("manganese-boulder") {{
            variants = 3;
            manganeseStone.asFloor().decoration = this;
        }};

        darkMineralSandBoulder = new Prop("dark-mineral-sand-boulder") {{
            variants = 3;
            darkMineralFloor.asFloor().decoration = darkMineralSandstone.asFloor().decoration = this;
        }};

        mineralSandFloorBoulder = new Prop("mineral-sand-floor-boulder") {{
            variants = 3;
            mineralSandFloor.asFloor().decoration = this;
        }};

        radiationBoulder = new Prop("radiation-boulder") {{
            variants = 2;
            radiationSand.asFloor().decoration = radiationRockFloor.asFloor().decoration = radiationCraters.asFloor().decoration = this;
        }};

        rustBoulder = new Prop("rust-boulder") {{
            variants = 3;
            rustSand.asFloor().decoration = this;
        }};

        scorchedEarthBoulder = new Prop("scorched-earth-boulder") {{
            variants = 3;
            scorchedEarth.asFloor().decoration = scorchedEarthFloor.asFloor().decoration = scorchedStone.asFloor().decoration = this;
        }};

        darkRockCrystal = new TallBlock("dark-rock-crystal") {{
            variants = 3;
            customShadow = true;
            clipSize = 128f;
        }};

        quartzCrystalCluster = new TallBlock("quartz-crystal-cluster") {{
            variants = 3;
            customShadow = true;
            clipSize = 128f;
            quartzSand.asFloor().decoration = this;
        }};

        quartzCrystalClusterLarge = new TallBlock("quartz-crystal-cluster-large") {{
            customShadow = true;
            clipSize = 128f;
        }};

        chromiteBlock = new TallBlock("chromite-block") {{
            variants = 2;
            customShadow = true;
            clipSize = 128f;
        }};

        cobaltBlock = new TallBlock("cobalt-block") {{
            variants = 2;
            customShadow = true;
            clipSize = 128f;
        }};

        darkRockBlock = new TallBlock("dark-rock-block") {{
            variants = 2;
            customShadow = true;
            clipSize = 128f;
        }};

        darkMineralSandBlock = new TallBlock("dark-mineral-sand-block") {{
            variants = 2;
            customShadow = true;
            clipSize = 128f;
        }};

        manganeseBlock = new TallBlock("manganese-block") {{
            variants = 2;
            customShadow = true;
            clipSize = 128f;
        }};

        mineralSandBlock = new TallBlock("mineral-sand-block") {{
            variants = 2;
            customShadow = true;
            clipSize = 128f;
        }};

        chromiteCrystalStone = new TallBlock("chromite-crystal-stone") {{
            variants = 2;
            customShadow = true;
            clipSize = 128f;
        }};

        cobaltCrystalStone = new TallBlock("cobalt-crystal-stone") {{
            variants = 2;
            customShadow = true;
            clipSize = 128f;
        }};

        uraniumCrystalStone = new TallBlock("uranium-crystal-stone") {{
            variants = 2;
            customShadow = true;
            clipSize = 128f;
        }};

        molybdenumCrystalStone = new TallBlock("molybdenum-crystal-stone") {{
            variants = 2;
            customShadow = true;
            clipSize = 128f;
        }};

        radiationCrystal = new TallBlock("radiation-crystal") {{
            variants = 3;
            customShadow = true;
            clipSize = 128f;
        }};

        darkMetalFloor1 = new Floor("dark-melta-floor", 0);

        darkMetalFloor2 = new Floor("dark-melta-floor-2", 0);

        darkMetalFloor3 = new Floor("dark-melta-floor-3", 0);

        darkMetalFloorDamage = new Floor("dark-melta-floor-damage", 3);

        darkMetalFloor4 = darkMetalFloorDamage;

        darkMetalFloor5 = new Floor("dark-melta-floor-2-damage", 3);

        darkMetalFloor6 = new Floor("dark-melta-floor-3-damage", 3);

        darkMetalFloor1.asFloor().wall = darkMeltaWall;

        metalTile1 = new Floor("metal-tile-1", 0);
        metalTile2 = new Floor("metal-tile-2", 0);
        metalTile3 = new Floor("metal-tile-3", 0);
        metalTile4 = new Floor("metal-tile-4", 0);
        metalTile5 = new Floor("metal-tile-5", 0);
        metalTile6 = new Floor("metal-tile-6", 0);
        metalTile7 = new Floor("metal-tile-7", 0);
        metalTile8 = new Floor("metal-tile-8", 0) {{
            autotile = true;
            drawEdgeOut = false;
            drawEdgeIn = false;
        }};
        metalTile9 = new Floor("metal-tile-9", 0) {{
            autotile = true;
            drawEdgeOut = false;
            drawEdgeIn = false;
        }};
        metalTile10 = new Floor("metal-tile-10", 0) {{
            autotile = true;
            drawEdgeOut = false;
            drawEdgeIn = false;
        }};
        metalTile11 = new Floor("metal-tile-11", 0) {{
            autotile = true;
            drawEdgeOut = false;
            drawEdgeIn = false;
        }};
        metalTile12 = new Floor("metal-tile-12", 0) {{
            autotile = true;
            drawEdgeOut = false;
            drawEdgeIn = false;
        }};
        metalTile13 = new OverlayFloor("metal-tile-13") {
            {
                variants = 0;
                autotile = true;
                drawEdgeOut = false;
                drawEdgeIn = false;
            }

            @Override
            public void drawBase(Tile tile) {
                // 默认覆盖层只画单张贴图，这里按相邻的金属地砖拼接。
                drawMain(tile);
            }
        };

        cementTile1 = new Floor("cement-tile-autotile-1") {{
            autotile = true;
            drawEdgeOut = true;
            drawEdgeIn = false;
        }};

        cementTile2 = new Floor("cement-tile-autotile-2") {{
            autotile = true;
            drawEdgeOut = true;
            drawEdgeIn = false;
        }};

        cementTile3 = new Floor("cement-tile-autotile-3") {{
            autotile = true;
            drawEdgeOut = true;
            drawEdgeIn = false;
        }};

        cementTile4 = new Floor("cement-tile-autotile-4") {{
            autotile = true;
            drawEdgeOut = true;
            drawEdgeIn = false;
        }};

        mineralSandEffluentWater.set(effluent, mineralSand);
        mineralSandRadiationWater.set(radiationWater, mineralSand);
        radiationSandWater.set(radiationWater, radiationSand);
        oilMineralSandWater.set(Blocks.tar, oilMineralSand);
        rustSandWater.set(effluent, rustSand);

    }

    private static Block decoration(String id, int blockSize, String... sprites) {
        return new Block(id) {
            {
                requirements(Category.effect, BuildVisibility.sandboxOnly, with());
                size = blockSize;
                solid = true;
                destructible = true;
                variants = sprites.length;
            }

            @Override
            public void load() {
                super.load();
                if (variants == 0) return;

                for (int index = 0; index < variants; index++) {
                    variantRegions[index] = Core.atlas.find(WarHammerMod.name(sprites[index]));
                }
                region = variantRegions[0];
            }

            @Override
            protected TextureRegion[] icons() {
                return new TextureRegion[]{variants == 0 ? region : Core.atlas.find(WarHammerMod.name(sprites[0]))};
            }
        };
    }

    public static boolean isMineralCoreFloor(Block floor) {
        return floor == darkMineralFloor || floor == mineralSandFloor;
    }

    public static boolean isOreShaleFloor(Block floor) {
        return floor == oreShale || floor == oreShale1 || floor == oreShale2;
    }

    public static Block defaultMineralFloor() {
        return mineralSandFloor != null ? mineralSandFloor : darkMineralFloor;
    }
}

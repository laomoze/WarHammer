//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package wh.content;

import arc.graphics.Color;
import mindustry.content.Items;
import mindustry.graphics.Pal;
import mindustry.type.Item;
import wh.graphics.WHPal;
import wh.util.struct.SeqF;

public final class WHItems{
    public static Item imperium;
    //ore
    public static Item
    oreSand, manganese, chromium, cobalt, uranium, molybdenum, vibranium;

    public static Item
            manganeseSteel, combustible, cobaltNitride,
            armorAlloy, entanglement, ceramite,
    resonantCrystal, culverCrystal,
    molybdenumAlloy, refineCeramite, protocolChip, sealedPromethium, adamantium;

    public static final SeqF<Item> kellexItems = new SeqF<>();


    private WHItems(){
    }

    public static void load(){

        imperium = new Item("imperium", Color.valueOf("FFFFFF")){{
            hidden = true;
            hardness = 114514;
            alwaysUnlocked = true;
        }};

        oreSand = new Item("ore-sand", Color.valueOf("998165FF")){{
            hidden = false;
            hardness = 1;
            alwaysUnlocked = true;
            lowPriority = true;
        }};

        manganese = new Item("manganese", Color.valueOf("947C9EFF")){{
            hardness = 2;
            cost = 0.4f;
            alwaysUnlocked = true;
            healthScaling = 0.06f;
        }};

        chromium = new Item("chromium", Color.valueOf("DC9B94FF")){{
            hardness = 3;
            cost = 0.5f;
            flammability = 0.3f;
            healthScaling = 0.08f;
        }};

        cobalt = new Item("cobalt", Color.valueOf("A9C0CDFF")){{
            hardness = 4;
            cost = 0.6f;
            healthScaling = 0.1f;
        }};

        uranium = new Item("uranium", Color.valueOf("6A9A4DFF").lerp(Pal.plastaniumFront, 0.1f)){{
            hardness = 6;
            explosiveness = 0.2f;
            radioactivity = 0.8f;
            cost = 0.75f;
            healthScaling = 0.2f;
        }};

        molybdenum = new Item("molybdenum", Color.valueOf(" DF90CAFF")){{
            hardness = 7;
            cost = 1f;
            healthScaling = 0.8f;
        }};

        vibranium = new Item("vibranium", Color.valueOf("85CBFFFF")){{
            cost = 2f;
            hardness = 8;
            healthScaling = 1.4f;
        }};

        manganeseSteel = new Item("manganese-steel", WHPal.MnSteelColor){{
            cost = 0.75f;
            healthScaling = 0.12f;
        }};

        combustible = new Item("combustible", Color.valueOf("EC8776FF")){{
            flammability = 1.5f;
            explosiveness = 0.4f;
            cost = 0.05f;
        }};

        armorAlloy = new Item("armor-alloy", Color.valueOf("8693AEFF")){{
            cost = 1;
            healthScaling = 0.3f;
        }};

        cobaltNitride = new Item("cobalt-nitride", Color.valueOf("938197FF")){{
            cost = 1;
            charge = 0.5f;
            healthScaling = 0.2f;
        }};

        ceramite = new Item("ceramite", WHPal.CeramiteColor){{
            cost = 1.2f;
            healthScaling = 0.4f;
        }};

        entanglement = new Item("entanglement", Color.valueOf("8C67ADFF")){{
            cost = 1.2f;
            healthScaling = 0.18f;
            charge = 1;
            radioactivity = 1f;
            explosiveness = 0.2f;
        }};

        culverCrystal = new Item("culver-crystal", Color.valueOf("DE5750FF")){{
            cost = 1.4f;
            flammability = 0.2f;
            explosiveness = 0.5f;
            charge = 0.3f;
            healthScaling = 0.5f;
        }};

        refineCeramite = new Item("refine-ceramite", WHPal.RefineCeramiteColor){{
            cost = 3.2f;
            charge = 0.8f;
            healthScaling = 1.6f;
        }};

        molybdenumAlloy = new Item("molybdenum-alloy", WHPal.molybdenumAlloyColor){{
            hardness = 5;
            cost = 1.8f;
            healthScaling = 1f;
        }};

        resonantCrystal = new Item("resonant-crystal", WHPal.resonantCrystalColor){{
            cost = 1.3f;
            charge = 0.3f;
            healthScaling = 0.35f;
        }};

        protocolChip = new Item("protocol-chip", Color.valueOf("FF6363FF")){{
            cost = 2.5f;
            charge = 0.8f;
            frames = 28;
            transitionFrames = 2;
            frameTime = 1;
            healthScaling = 0.7f;
        }};

        adamantium = new Item("adamantium", Color.valueOf("E3AE6FFF")){{
            cost = 6f;
            healthScaling = 2.1f;
        }};

        sealedPromethium = new Item("sealed-promethium", Color.valueOf("68FFFFFF")){{
            cost = 1.5f;
            radioactivity = 1.5f;
            flammability = 0.8f;
            explosiveness = 0.8f;
            healthScaling = 0.3f;
            charge = 0.8f;
            frames = 12;
            transitionFrames = 2;
            frameTime = 1;
        }};

        kellexItems.addAll(oreSand, molybdenum, Items.tungsten, Items.copper, Items.lead, Items.titanium, Items.thorium);
    }
}

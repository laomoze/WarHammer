package wh.entities.event.raid;

import mindustry.content.Items;
import mindustry.type.Item;
import wh.content.WHItems;

final class InvasionMaterials {
    private static Material[] materials;

    private InvasionMaterials() {
    }

    static Material[] table() {
        if (materials == null) {
            materials = new Material[]{
                    new Material(WHItems.oreSand, 0.25f, 1200, 480f),
                    new Material(WHItems.manganese, 0.50f, 1000, 360f),
                    new Material(WHItems.chromium, 0.55f, 800, 300f),
                    new Material(Items.coal, 0.25f, 1200, 480f),
                    new Material(Items.graphite, 0.75f, 600, 240f),
                    new Material(Items.silicon, 1.00f, 800, 240f),
                    new Material(Items.metaglass, 0.80f, 500, 180f),
                    new Material(WHItems.manganeseSteel, 1.20f, 700, 240f),
                    new Material(Items.plastanium, 1.10f, 400, 120f),
                    new Material(WHItems.combustible, 0.60f, 500, 180f),

                    new Material(WHItems.cobalt, 1.10f, 500, 150f),
                    new Material(WHItems.cobaltNitride, 1.35f, 300, 90f),

                    new Material(Items.tungsten, 1.40f, 500, 150f),
                    new Material(Items.carbide, 1.55f, 300, 90f),
                    new Material(WHItems.armorAlloy, 1.80f, 400, 100f),
                    new Material(WHItems.ceramite, 1.80f, 400, 100f),

                    new Material(WHItems.uranium, 1.65f, 450, 120f),
                    new Material(WHItems.entanglement, 2.00f, 250, 60f),

                    new Material(WHItems.molybdenum, 2.00f, 450, 100f),
                    new Material(WHItems.resonantCrystal, 2.10f, 300, 75f),
                    new Material(WHItems.culverCrystal, 2.40f, 200, 55f),
                    new Material(WHItems.molybdenumAlloy, 2.40f, 250, 60f),
                    new Material(WHItems.vibranium, 2.50f, 300, 60f),
                    new Material(WHItems.protocolChip, 2.65f, 200, 50f),
                    new Material(WHItems.refineCeramite, 2.70f, 200, 50f),
                    new Material(WHItems.sealedPromethium, 2.70f, 200, 50f),
                    new Material(WHItems.adamantium, 3.00f, 180, 40f)
            };
        }
        return materials;
    }

    static final class Material {
        final Item item;
        final float weight, stockReference, productionReference;

        Material(Item item, float weight, int stockReference, float itemsPerMinuteReference) {
            this.item = item;
            this.weight = weight;
            this.stockReference = stockReference;
            this.productionReference = itemsPerMinuteReference;
        }
    }
}

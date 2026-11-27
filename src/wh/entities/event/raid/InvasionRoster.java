package wh.entities.event.raid;

import arc.func.Floatf;
import arc.math.Rand;
import arc.struct.Seq;
import mindustry.content.Items;
import mindustry.game.Team;
import mindustry.type.Item;
import mindustry.type.UnitType;
import wh.content.WHItems;
import wh.content.WHUnitTypes;

import static mindustry.Vars.state;

public final class InvasionRoster {
    private static Entry[] roster;

    private InvasionRoster() {
    }

    public static Seq<Entry> available(int budget, Floatf<Item> itemsPerMinute) {
        Seq<Entry> candidates = new Seq<>();
        for (Entry entry : table()) {
            if (entry.unit != null && entry.pointsPerUnit <= budget && entry.hasSupply(itemsPerMinute))
                candidates.add(entry);
        }
        return candidates;
    }

    static Entry entry(UnitType unit) {
        for (Entry entry : table()) {
            if (entry.unit == unit) return entry;
        }
        return null;
    }

    public static Plan plan(int budget, int maxUnits, Team defender, Floatf<Item> production, Rand random) {
        Seq<Entry> candidates = new Seq<>();
        for (Entry entry : table()) {
            if (entry.unit != null && entry.unit.isEnemy && entry.pointsPerUnit <= budget && !entry.unit.isBanned() &&
                    entry.unit.supportsEnv(state.rules.env) &&
                    (defender.data().countType(entry.unit) > 0 || entry.hasSupply(production))) candidates.add(entry);
        }
        Seq<UnitType> units = new Seq<>();
        Seq<InvasionArrival> arrivals = new Seq<>();
        int remaining = Math.max(0, budget);
        InvasionArrival groundArrival = random.nextBoolean() ? InvasionArrival.groundWarp : InvasionArrival.groundDrop;
        Entry ground = candidates.find(entry -> !entry.unit.flying);
        Entry air = candidates.find(entry -> entry.unit.flying);
        if (maxUnits >= 2 && ground != null && air != null && ground.pointsPerUnit + air.pointsPerUnit <= remaining) {
            units.add(ground.unit, air.unit);
            arrivals.add(groundArrival, InvasionArrival.airWarp);
            remaining -= ground.pointsPerUnit + air.pointsPerUnit;
        }
        while (units.size < Math.min(12, maxUnits)) {
            int affordable = remaining;
            Seq<Entry> pool = candidates.select(entry -> entry.pointsPerUnit <= affordable);
            if (pool.isEmpty()) break;
            Entry next = pool.get(random.random(pool.size - 1));
            units.add(next.unit);
            arrivals.add(next.unit.flying ? InvasionArrival.airWarp : groundArrival);
            remaining -= next.pointsPerUnit;
        }
        return new Plan(units.toArray(UnitType.class), arrivals.toArray(InvasionArrival.class), Math.max(0, budget) - remaining);
    }

    public static final class Plan {
        public final UnitType[] units;
        public final InvasionArrival[] arrivals;
        public final int spent;

        Plan(UnitType[] units, InvasionArrival[] arrivals, int spent) {
            this.units = units;
            this.arrivals = arrivals;
            this.spent = spent;
        }
    }

    private static Entry[] table() {
        if (roster == null) {
            roster = new Entry[]{
                    new Entry(WHUnitTypes.M1, 2,
                            supply(Items.graphite, 12f), supply(Items.silicon, 12f), supply(WHItems.chromium, 12f)),
                    new Entry(WHUnitTypes.airA1, 4,
                            supply(Items.graphite, 20f), supply(Items.silicon, 24f), supply(Items.metaglass, 12f)),
                    new Entry(WHUnitTypes.M2, 4,
                            supply(WHItems.cobalt, 18f), supply(WHItems.manganeseSteel, 24f), supply(Items.silicon, 24f)),
                    new Entry(WHUnitTypes.airA2, 6,
                            supply(Items.tungsten, 24f), supply(WHItems.manganeseSteel, 24f), supply(Items.silicon, 30f)),
                    new Entry(WHUnitTypes.Mecha2, 8,
                            supply(Items.tungsten, 12f), supply(WHItems.uranium, 24f), supply(Items.plastanium, 15f),
                            supply(WHItems.manganeseSteel, 25f), supply(Items.silicon, 45f)),
                    new Entry(WHUnitTypes.M3, 7,
                            supply(Items.tungsten, 12f), supply(WHItems.uranium, 30f), supply(WHItems.cobaltNitride, 12f),
                            supply(Items.plastanium, 20f), supply(WHItems.manganeseSteel, 30f), supply(Items.silicon, 50f)),
                    new Entry(WHUnitTypes.Mecha3, 12,
                            supply(WHItems.armorAlloy, 22f), supply(WHItems.ceramite, 20f), supply(WHItems.combustible, 18f),
                            supply(Items.silicon, 70f)),
                    new Entry(WHUnitTypes.M4A, 10,
                            supply(WHItems.armorAlloy, 24f), supply(WHItems.ceramite, 24f), supply(Items.silicon, 80f)),
                    new Entry(WHUnitTypes.airA4, 12,
                            supply(WHItems.armorAlloy, 30f), supply(WHItems.ceramite, 35f), supply(Items.silicon, 90f)),
                    new Entry(WHUnitTypes.tankA1, 14,
                            supply(WHItems.molybdenumAlloy, 20f), supply(WHItems.ceramite, 40f),
                            supply(WHItems.manganeseSteel, 50f), supply(Items.silicon, 100f)),
                    new Entry(WHUnitTypes.tankC1, 14,
                            supply(WHItems.resonantCrystal, 20f), supply(WHItems.ceramite, 35f),
                            supply(WHItems.manganeseSteel, 55f), supply(Items.silicon, 120f)),
                    new Entry(WHUnitTypes.tankB2, 19,
                            supply(WHItems.culverCrystal, 24f), supply(WHItems.molybdenumAlloy, 35f),
                            supply(WHItems.ceramite, 60f), supply(Items.silicon, 140f)),
                    new Entry(WHUnitTypes.M5, 16,
                            supply(Items.tungsten, 12f), supply(WHItems.entanglement, 20f), supply(WHItems.protocolChip, 18f),
                            supply(WHItems.ceramite, 40f), supply(Items.silicon, 120f)),
                    new Entry(WHUnitTypes.M6, 24,
                            supply(WHItems.protocolChip, 30f), supply(WHItems.sealedPromethium, 25f), supply(WHItems.refineCeramite, 35f))
            };
        }
        return roster;
    }

    private static SupplyRequirement supply(Item item, float itemsPerMinute) {
        return new SupplyRequirement(item, itemsPerMinute);
    }

    public static final class Entry {
        public final UnitType unit;
        public final int pointsPerUnit;
        private final SupplyRequirement[] requirements;

        private Entry(UnitType unit, int pointsPerUnit, SupplyRequirement... requirements) {
            this.unit = unit;
            this.pointsPerUnit = pointsPerUnit;
            this.requirements = requirements;
        }

        boolean hasSupply(Floatf<Item> itemsPerMinute) {
            for (SupplyRequirement requirement : requirements) {
                float production = itemsPerMinute.get(requirement.item);
                if (!Float.isFinite(production) || production < requirement.itemsPerMinute) return false;
            }
            return true;
        }
    }

    private static final class SupplyRequirement {
        final Item item;
        final float itemsPerMinute;

        SupplyRequirement(Item item, float itemsPerMinute) {
            this.item = item;
            this.itemsPerMinute = itemsPerMinute;
        }
    }
}

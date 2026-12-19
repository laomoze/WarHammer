package wh.entities.event.raid;

import arc.func.Floatf;
import arc.math.Rand;
import arc.struct.Seq;
import mindustry.game.Team;
import mindustry.type.Item;
import mindustry.type.UnitType;
import wh.util.struct.SeqF;

import java.util.Arrays;

import static mindustry.Vars.state;

public final class InvasionRoster {
    private InvasionRoster() {
    }

    public static Seq<Entry> available(int budget, Floatf<Item> itemsPerMinute) {
        SeqF<Entry> candidates = new SeqF<>();
        for (Entry entry : RaidConfig.invasionUnits()) {
            if (entry.unit != null && entry.pointsPerUnit <= budget && entry.hasSupply(itemsPerMinute)) {
                candidates.add(entry);
            }
        }
        return candidates;
    }

    static Entry entry(UnitType unit) {
        for (Entry entry : RaidConfig.invasionUnits()) {
            if (entry.unit == unit) return entry;
        }
        return null;
    }

    public static Plan plan(int budget, int maxUnits, Team defender, Floatf<Item> production, Rand random) {
        return plan(budget, maxUnits, defender, production, random, null);
    }

    static UnitType[] campaignUnits(int budget, int maxUnits, Team defender, Floatf<Item> production, Rand random) {
        UnitType[] units = plan(budget, maxUnits, defender, production, random, InvasionArrival.reinforcement).units;
        if (units.length > 0) return units;

        // 没有合适兵种时，最多派一支轻步兵巡逻队。
        UnitType infantry = RaidConfig.fallbackInfantry();
        if (infantry == null || infantry.isBanned() || !infantry.supportsEnv(state.rules.env)) return units;
        int patrolSize = Math.min(budget, Math.min(maxUnits, RaidConfig.fallbackInfantryLimit));
        UnitType[] patrol = new UnitType[Math.max(0, patrolSize)];
        Arrays.fill(patrol, infantry);
        return patrol;
    }

    static Plan plan(int budget, int maxUnits, Team defender, Floatf<Item> production, Rand random, InvasionArrival arrival) {
        SeqF<Entry> candidates = new SeqF<>();
        for (Entry entry : RaidConfig.invasionUnits()) {
            if (entry.unit != null && entry.unit.isEnemy && entry.pointsPerUnit <= budget && !entry.unit.isBanned() &&
                    entry.unit.supportsEnv(state.rules.env) &&
                    (defender.data().countType(entry.unit) > 0 || entry.hasSupply(production))) {
                candidates.add(entry);
            }
        }
        SeqF<UnitType> units = new SeqF<>();
        SeqF<InvasionArrival> arrivals = new SeqF<>();
        int remaining = Math.max(0, budget);
        int limit = Math.max(0, Math.min(RaidEvents.maxInvasionUnits, maxUnits));
        boolean air = candidates.contains(entry -> entry.unit.flying);
        boolean ground = candidates.contains(entry -> !entry.unit.flying);
        InvasionArrival selected = arrival == null ? chooseArrival(air, ground, random) : arrival;
        candidates.removeAll(entry -> !selected.supports(entry.unit));
        // 留一半预算给护卫，最后一名主力可以跨过预算分界。
        int escortBudget = candidates.contains(entry -> entry.pointsPerUnit <= RaidConfig.escortMaxPoints) ? remaining / 2 : 0;
        for (int pass = 0; pass < 2; pass++) {
            boolean escortsOnly = pass == 1;
            int allowance = escortsOnly ? remaining : remaining - escortBudget;
            while (units.size < limit && allowance > 0) {
                int affordable = escortsOnly ? allowance : remaining;
                Seq<Entry> pool = candidates.select(entry -> entry.pointsPerUnit <= affordable &&
                        (!escortsOnly || entry.pointsPerUnit <= RaidConfig.escortMaxPoints));
                if (pool.isEmpty()) break;
                Entry next = pool.get(random.random(pool.size - 1));
                units.add(next.unit);
                arrivals.add(selected);
                remaining -= next.pointsPerUnit;
                allowance -= next.pointsPerUnit;
            }
        }
        return new Plan(units.toArray(UnitType.class), arrivals.toArray(InvasionArrival.class), Math.max(0, budget) - remaining);
    }

    private static InvasionArrival chooseArrival(boolean air, boolean ground, Rand random) {
        if (!ground && air) return InvasionArrival.airWarp;
        int choice = random.nextInt(air ? 4 : 3);
        if (choice == 3) return InvasionArrival.airWarp;
        return choice == 2 ? InvasionArrival.groundDrop : InvasionArrival.groundWarp;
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

    public static final class Entry {
        public final UnitType unit;
        public final int pointsPerUnit;
        private final SupplyRequirement[] requirements;

        Entry(UnitType unit, int pointsPerUnit, SupplyRequirement... requirements) {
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

    static final class SupplyRequirement {
        final Item item;
        final float itemsPerMinute;

        SupplyRequirement(Item item, float itemsPerMinute) {
            this.item = item;
            this.itemsPerMinute = itemsPerMinute;
        }
    }
}

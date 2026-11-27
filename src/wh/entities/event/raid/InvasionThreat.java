package wh.entities.event.raid;

import arc.func.Floatf;
import mindustry.game.SectorInfo;
import mindustry.game.Team;
import mindustry.game.Teams.TeamData;
import mindustry.gen.Building;
import mindustry.gen.TimedKillc;
import mindustry.gen.Unit;
import mindustry.type.Item;
import mindustry.type.UnitType;
import mindustry.world.Block;
import mindustry.world.blocks.defense.turrets.BaseTurret;
import mindustry.world.blocks.power.PowerGenerator;
import mindustry.world.blocks.production.BeamDrill;
import mindustry.world.blocks.production.Drill;
import mindustry.world.blocks.production.GenericCrafter;
import mindustry.world.blocks.units.UnitBlock;
import mindustry.world.meta.BlockFlag;
import mindustry.world.modules.ItemModule;
import wh.entities.world.blocks.production.SpecialDrill;

import static mindustry.Vars.state;

public final class InvasionThreat {
    private static final float buildingWeight = 0.35f;
    private static final float armyWeight = 0.30f;
    private static final float stockWeight = 0.10f;
    private static final float productionWeight = 0.25f;

    private static final float buildingHalfScore = 24f;
    private static final float armyHalfScore = 24f;
    private static final float stockHalfScore = 8f;
    private static final float productionHalfScore = 8f;
    private static final int budgetScale = 40;

    private InvasionThreat() {
    }

    public static Score sample(Team team, Floatf<Item> itemsPerMinute) {
        TeamData data = team.data();
        return evaluate(buildingPoints(data), armyPoints(data), team.items(), itemsPerMinute);
    }

    public static Score sample(Team team) {
        var sector = state.getSector();
        return sample(team, item -> sector == null || team != state.rules.defaultTeam ? 0f : productionPerMinute(sector.info, item));
    }

    public static float productionPerMinute(SectorInfo sector, Item item) {
        var stat = sector.rawProduction.get(item);
        return stat == null ? 0f : nonNegative(stat.mean * 60f);
    }

    static Score evaluate(float buildingPoints, float armyPoints, ItemModule inventory, Floatf<Item> itemsPerMinute) {
        float stockPoints = 0f;
        float productionPoints = 0f;
        for (InvasionMaterials.Material material : InvasionMaterials.table()) {
            stockPoints += material.weight * saturation(inventory.get(material.item), material.stockReference);
            productionPoints += material.weight * saturation(itemsPerMinute.get(material.item), material.productionReference);
        }

        return new Score(
                100f * saturation(buildingPoints, buildingHalfScore),
                100f * saturation(armyPoints, armyHalfScore),
                100f * saturation(stockPoints, stockHalfScore),
                100f * saturation(productionPoints, productionHalfScore)
        );
    }

    private static float buildingPoints(TeamData data) {
        float points = 0f;
        for (Building core : data.cores) {
            if (core.isValid()) points += core.block.size * core.block.size / 3f;
        }

        for (var entry : data.buildingTypes) {
            float pointsPerBuilding = buildingPoints(entry.key);
            if (pointsPerBuilding == 0f) continue;

            for (Building building : entry.value) {
                if (!building.isValid()) continue;
                points += building.enabled ? pointsPerBuilding : pointsPerBuilding * 0.25f;
            }
        }
        return points;
    }

    static float buildingPoints(Block block) {
        float area = block.size * block.size;
        if (block instanceof BaseTurret) return area / 3f;
        if (block instanceof UnitBlock) return area / 2f;
        if (block instanceof Drill || block instanceof BeamDrill || block instanceof GenericCrafter ||
                block instanceof PowerGenerator || block instanceof SpecialDrill || block.flags.contains(BlockFlag.factory) ||
                block.flags.contains(BlockFlag.drill)) return area / 8f;
        return 0f;
    }

    private static float armyPoints(TeamData data) {
        float points = 0f;
        for (Unit unit : data.units) {
            if (unit.dead || !unit.isAdded() || unit.spawnedByCore || unit instanceof TimedKillc) continue;
            points += unitPoints(unit.type) * (float) Math.sqrt(Math.min(1f, nonNegative(unit.health) / Math.max(1f, unit.type.health)));
        }
        return points;
    }

    static float unitPoints(UnitType type) {
        float damagePerSecond = nonNegative(type.dpsEstimate);
        if (damagePerSecond == 0f || (!type.targetGround && !type.targetAir)) return 0.15f;

        float durability = (float) Math.sqrt(nonNegative(type.health) / 600f);
        float firepower = (float) Math.sqrt(damagePerSecond / 90f);
        return Math.min(8f, 0.6f * durability + 0.4f * firepower);
    }

    private static float saturation(float value, float halfScore) {
        float positive = nonNegative(value);
        return positive / (positive + halfScore);
    }

    private static float nonNegative(float value) {
        return Float.isFinite(value) ? Math.max(0f, value) : 0f;
    }

    public static final class Score {
        public final float buildings, army, stocks, production, total;
        public final int budget;

        private Score(float buildings, float army, float stocks, float production) {
            this.buildings = buildings;
            this.army = army;
            this.stocks = stocks;
            this.production = production;
            total = buildingWeight * buildings + armyWeight * army + stockWeight * stocks + productionWeight * production;
            budget = (int) (budgetScale * total / 100f);
        }
    }
}

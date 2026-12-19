package wh.entities.event.raid;

import arc.Core;
import arc.func.Prov;
import arc.struct.Seq;
import mindustry.content.Items;
import mindustry.content.UnitTypes;
import mindustry.entities.bullet.BulletType;
import mindustry.entities.bullet.MultiBulletType;
import mindustry.type.Item;
import mindustry.type.UnitType;
import wh.content.WHBullets;
import wh.content.WHBulletsOther;
import wh.content.WHItems;
import wh.content.WHUnitTypes;
import wh.entities.bullet.Ballistic;
import wh.entities.bullet.OrbitalBulletType;
import wh.util.struct.SeqF;

/**
 * 出兵编组和炮击弹种。
 */
public final class RaidConfig {
    static final int maxInvasionUnits = 40;
    static final int invasionBudgetAtFullThreat = 40;
    static final int automaticUnitLimit = 80;
    static final int conventionalEntryPercent = 60;
    static final int escortMaxPoints = 2;
    static final int fallbackInfantryLimit = 5;
    public static final int airbornePodCapacity = 4;
    static final int maxAirbornePods = 128;
    static final int maxBombardmentShots = 128;
    static final int maxStrikeAircraft = 6;
    static final float airborneThreatScaleDivisor = 3f;

    static final float campaignBombardmentDuration = 3f;
    static final float campaignBombardmentSpread = 6f;
    static final float campaignAirborneBasePods = 3f;
    static final float campaignAirborneDuration = 8f;
    static final float campaignAirbornePodInterval = 1f;
    static final float campaignAirborneSpread = 2f;

    // 造景指令的初始值。
    public static final String defaultAirStrikeUnit = "@wh-air-raider-m";
    public static final String defaultAirStrikeCount = "2";
    public static final float defaultAirStrikeDuration = 2.25f;
    public static final String defaultAirborneUnits = "@wh-m1";
    public static final String defaultAirbornePodCount = "2";
    public static final String defaultWarpUnit = "@wh-m1";
    public static final String defaultWarpCount = "1";
    public static final String defaultLegacyRaidUnit = "@flare";
    public static final String defaultLegacyRaidUnitCount = "2";
    public static final String blankLegacyRaidUnit = "@airA4";
    public static final String blankLegacyRaidUnitCount = "8";
    public static final String defaultBombardmentCount = "2";
    public static final String defaultLegacyBombardmentCount = "10";
    public static final String automaticShell = "auto";

    // 第三个参数是战役解锁等级。0 表示留给地图指令。
    private static final Shell[] bombardmentShells = {
            new Shell("howitzer", () -> WHBulletsOther.RaiderBullet1, 0),
            new Shell("incendiary", () -> WHBullets.raidIncendiaryShell, 0),
            new Shell("heavyExplosive", () -> WHBullets.raidBulletType, 0),
            new Shell("lightHowitzer", () -> WHBulletsOther.RaiderBullet2, 4),
            new Shell("siegeHowitzer", () -> WHBulletsOther.RaiderBullet3, 7),
            new Shell("strikeMissile", () -> WHBulletsOther.RaiderBullet4, 4),
            new Shell("clusterMissile", () -> WHBulletsOther.RaiderBullet5, 7),
            new Shell("lightMortar", () -> WHBulletsOther.RaiderBullet6, 1),
            new Shell("clusterMortar", () -> WHBulletsOther.RaiderBullet7, 8),
            new Shell("fireBomb", () -> WHBulletsOther.RaiderBullet8, 3),
            new Shell("plasmaBomb", () -> WHBulletsOther.RaiderBullet9, 5),
            new Shell("orbitalStrike", () -> WHBulletsOther.RaiderBullet10, 0),
            new Shell("orbitalBombardment", () -> WHBulletsOther.RaiderBullet11, 9),
            new Shell("cannon", () -> WHBulletsOther.RaiderBullet12, 2),
            new Shell("rocket", () -> WHBulletsOther.RaiderBullet13, 6),
            new Shell("demolition", () -> WHBulletsOther.RaiderBullet14, 10),
            new Shell("splitShell", () -> WHBulletsOther.RaiderBullet17, 6)
    };

    private RaidConfig() {
    }

    static boolean airStrikeBullet(BulletType bullet) {
        SeqF<BulletType> pending = SeqF.with(bullet);
        for (int i = 0; i < pending.size; i++) {
            BulletType round = pending.get(i);
            if (round == null || round instanceof OrbitalBulletType
                    || round instanceof Ballistic shell && shell.speed == 0f && shell.dropHeight > 0f) return false;
            addRound(pending, round.fragBullet);
            addRound(pending, round.intervalBullet);
            for (BulletType spawned : round.spawnBullets) addRound(pending, spawned);
            if (round instanceof MultiBulletType multi) {
                for (BulletType member : multi.bullets) addRound(pending, member);
            }
            if (round.spawnUnit != null) {
                for (var weapon : round.spawnUnit.weapons) addRound(pending, weapon.bullet);
            }
            if (round.despawnUnit != null) {
                for (var weapon : round.despawnUnit.weapons) addRound(pending, weapon.bullet);
            }
        }
        return true;
    }

    private static void addRound(Seq<BulletType> pending, BulletType round) {
        if (round != null && !pending.contains(round, true)) pending.add(round);
    }

    static Seq<UnitType[]> campaignAirborneLoadouts() {
        SeqF<UnitType[]> loadouts = new SeqF<>();
        // 每行一舱，按顺序循环。
        loadouts.add(new UnitType[]{WHUnitTypes.M1, WHUnitTypes.M1});
        return loadouts;
    }

    static UnitType fallbackInfantry() {
        return WHUnitTypes.M1;
    }

    static UnitType supplyAircraft() {
        return WHUnitTypes.supplyTransport;
    }

    public static UnitType legacyAirborneFallback() {
        return UnitTypes.alpha;
    }

    public static UnitType legacyRaidUnitFallback() {
        return WHUnitTypes.airA1;
    }

    static Shell shellForThreat(int threatLevel) {
        if (threatLevel <= 3) return bombardmentShell("howitzer");
        if (threatLevel <= 6) return bombardmentShell("incendiary");
        return bombardmentShell("heavyExplosive");
    }

    static Seq<Shell> campaignBombardmentShells(int threat) {
        SeqF<Shell> unlocked = new SeqF<>();
        for (Shell shell : bombardmentShells) {
            if (shell.campaignLevel > 0 && shell.campaignLevel <= threat) unlocked.add(shell);
        }
        return unlocked;
    }

    static Shell bombardmentShell(String name) {
        // 旧地图的弹种名称仍可用，统一发射等离子炸弹。
        if ("arcPlasma".equalsIgnoreCase(name)) name = "plasmaBomb";
        for (Shell shell : bombardmentShells) {
            if (shell.name.equalsIgnoreCase(name)) return shell;
        }
        return null;
    }

    public static String[] bombardmentShellNames() {
        String[] names = new String[bombardmentShells.length];
        for (int i = 0; i < names.length; i++) {
            names[i] = bombardmentShells[i].name;
        }
        return names;
    }

    public static BulletType bombardmentBullet(String name) {
        Shell shell = bombardmentShell(name);
        return shell == null ? null : shell.bullet.get();
    }

    public static String bombardmentAlert(BulletType bullet) {
        for (Shell shell : bombardmentShells) {
            if (shell.bullet.get() == bullet) return "Bombardment:" + shell.name;
        }
        return "Bombardment";
    }

    public static String shellFromAlert(String text) {
        String prefix = "Bombardment:";
        if (text == null || !text.regionMatches(true, 0, prefix, 0, prefix.length())) return null;
        String name = text.substring(prefix.length());
        Shell shell = bombardmentShell(name);
        if (shell != null) return shell.name;
        return name.isEmpty() ? null : name;
    }

    public static String shellTitle(String name, String side) {
        String key = "wh.raid.shell." + name;
        if (Core.bundle.has(key + side)) return Core.bundle.get(key + side);
        if (!Core.bundle.has(key)) return Core.bundle.get("wh.raid.warning.title.bombardment");
        return Core.bundle.format("wh.raid.shell.name" + side, Core.bundle.get(key));
    }

    /**
     * wh-raidcontrol 使用 RaiderBullet 的编号。
     */
    public static BulletType legacyBombardmentBullet(int typeId) {
        return switch (typeId) {
            case 1 -> WHBulletsOther.RaiderBullet1;
            case 2 -> WHBulletsOther.RaiderBullet2;
            case 3 -> WHBulletsOther.RaiderBullet3;
            case 4 -> WHBulletsOther.RaiderBullet4;
            case 5 -> WHBulletsOther.RaiderBullet5;
            case 6 -> WHBulletsOther.RaiderBullet6;
            case 7 -> WHBulletsOther.RaiderBullet7;
            case 8 -> WHBulletsOther.RaiderBullet8;
            case 9 -> WHBulletsOther.RaiderBullet9;
            case 10 -> WHBulletsOther.RaiderBullet10;
            case 11 -> WHBulletsOther.RaiderBullet11;
            case 12 -> WHBulletsOther.RaiderBullet12;
            case 13 -> WHBulletsOther.RaiderBullet13;
            case 14 -> WHBulletsOther.RaiderBullet14;
            case 15 -> WHBulletsOther.RaiderBullet9;
            case 17 -> WHBulletsOther.RaiderBullet17;
            default -> null;
        };
    }

    static InvasionRoster.Entry[] invasionUnits() {
        return InvasionUnits.entries;
    }

    // 等单位和物品加载完再建表。
    private static final class InvasionUnits {
        private static final InvasionRoster.Entry[] entries = {
                new InvasionRoster.Entry(WHUnitTypes.M1, 1,
                        supply(Items.graphite, 12f), supply(Items.silicon, 12f), supply(WHItems.chromium, 12f)),
                new InvasionRoster.Entry(WHUnitTypes.airA1, 2,
                        supply(Items.graphite, 20f), supply(Items.silicon, 24f), supply(Items.metaglass, 12f)),
                new InvasionRoster.Entry(WHUnitTypes.M2, 4,
                        supply(WHItems.cobalt, 18f), supply(WHItems.manganeseSteel, 24f), supply(Items.silicon, 24f)),
                new InvasionRoster.Entry(WHUnitTypes.airA2, 6,
                        supply(Items.tungsten, 24f), supply(WHItems.manganeseSteel, 24f), supply(Items.silicon, 30f)),
                new InvasionRoster.Entry(WHUnitTypes.Mecha2, 8,
                        supply(Items.tungsten, 12f), supply(WHItems.uranium, 24f), supply(Items.plastanium, 15f),
                        supply(WHItems.manganeseSteel, 25f), supply(Items.silicon, 45f)),
                new InvasionRoster.Entry(WHUnitTypes.M3, 7,
                        supply(Items.tungsten, 12f), supply(WHItems.uranium, 30f), supply(WHItems.cobaltNitride, 12f),
                        supply(Items.plastanium, 20f), supply(WHItems.manganeseSteel, 30f), supply(Items.silicon, 50f)),
                new InvasionRoster.Entry(WHUnitTypes.Mecha3, 12,
                        supply(WHItems.armorAlloy, 22f), supply(WHItems.ceramite, 20f), supply(WHItems.combustible, 18f),
                        supply(Items.silicon, 70f)),
                new InvasionRoster.Entry(WHUnitTypes.M4A, 10,
                        supply(WHItems.armorAlloy, 24f), supply(WHItems.ceramite, 24f), supply(Items.silicon, 80f)),
                new InvasionRoster.Entry(WHUnitTypes.airA4, 12,
                        supply(WHItems.armorAlloy, 30f), supply(WHItems.ceramite, 35f), supply(Items.silicon, 90f)),
                new InvasionRoster.Entry(WHUnitTypes.tankA1, 14,
                        supply(WHItems.molybdenumAlloy, 20f), supply(WHItems.ceramite, 40f),
                        supply(WHItems.manganeseSteel, 50f), supply(Items.silicon, 100f)),
                new InvasionRoster.Entry(WHUnitTypes.tankC1, 14,
                        supply(WHItems.resonantCrystal, 20f), supply(WHItems.ceramite, 35f),
                        supply(WHItems.manganeseSteel, 55f), supply(Items.silicon, 120f)),
                new InvasionRoster.Entry(WHUnitTypes.tankB2, 19,
                        supply(WHItems.culverCrystal, 24f), supply(WHItems.molybdenumAlloy, 35f),
                        supply(WHItems.ceramite, 60f), supply(Items.silicon, 140f)),
                new InvasionRoster.Entry(WHUnitTypes.M5, 16,
                        supply(Items.tungsten, 12f), supply(WHItems.entanglement, 20f), supply(WHItems.protocolChip, 18f),
                        supply(WHItems.ceramite, 40f), supply(Items.silicon, 120f)),
                new InvasionRoster.Entry(WHUnitTypes.M6, 24,
                        supply(WHItems.protocolChip, 30f), supply(WHItems.sealedPromethium, 25f), supply(WHItems.refineCeramite, 35f))
        };
    }

    private static InvasionRoster.SupplyRequirement supply(Item item, float itemsPerMinute) {
        return new InvasionRoster.SupplyRequirement(item, itemsPerMinute);
    }

    static final class Shell {
        final String name;
        final Prov<BulletType> bullet;
        final int campaignLevel;

        Shell(String name, Prov<BulletType> bullet, int campaignLevel) {
            this.name = name;
            this.bullet = bullet;
            this.campaignLevel = campaignLevel;
        }
    }
}

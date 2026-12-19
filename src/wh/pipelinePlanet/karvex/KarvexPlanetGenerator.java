package wh.pipelinePlanet.karvex;

import arc.Core;
import arc.files.Fi;
import arc.graphics.Color;
import arc.math.Mathf;
import arc.math.geom.Vec3;
import arc.util.Log;
import arc.util.Nullable;
import arc.util.Time;
import arc.util.noise.Simplex;
import mindustry.Vars;
import mindustry.content.Blocks;
import mindustry.game.Rules;
import mindustry.game.Schematic;
import mindustry.game.Schematics;
import mindustry.mod.Mods;
import mindustry.type.Sector;
import mindustry.type.Weather.WeatherEntry;
import mindustry.world.Block;
import mindustry.world.TileGen;
import wh.content.WHBlocksEnvironment;
import wh.content.WHWeathers;
import wh.core.WarHammerMod;
import wh.pipelinePlanet.core.PassRunner;
import wh.pipelinePlanet.core.PipelinePlanetGenerator;
import wh.pipelinePlanet.core.TilePassStage;
import wh.pipelinePlanet.passes.*;

import java.io.IOException;

public class KarvexPlanetGenerator extends PipelinePlanetGenerator{
    private static final float CHUNK_SCALE_MIN = 450f;
    private static final float CHUNK_SCALE_MAX = 1200f;
    private static final float CHUNK_SCALE_SEED_MAX = 2000f;

    private static final String S_CORE_SCHEMATIC_PATH = "assets/schematics/s-core.msch";
    private static final String S_CORE_SCHEMATIC_PATH_FALLBACK = "schematics/s-core.msch";
    private static final String LEGACY_DEFAULT_LOADOUT_BASE64 = "bXNjaAF4nGNgYWABorzE3FQGtmLd5PyiVAau5Py8ktS8Et/EAgam6loG7pTU4uSizIKSzPw8BgYGtpzEpNScYgbW6PcLl8cyMnCWZ+hCdTIwMIIQkAAAE/MWnA==";

    protected final KarvexSurfaceProfile surfaceProfile = new KarvexSurfaceProfile();

    public KarvexPlanetGenerator(){
        configureGenerationDefaults();
        baseSeed = 2;
        defaultLoadout = loadFrontlineCoreLoadout();
    }

    private void configureGenerationDefaults(){
        config.minRooms = 1;
        config.maxRooms = 2;
        config.enemyRoomScale = 1f;

        config.enableLakes = false;
        config.enablePassTimingLog = false;
    }

    @Override
    public float getSizeScl() {
        return 2350f;
    }

    @Override
    public void generateSector(Sector sector) {
        if (sector.preset != null || sector.id == sector.planet.startSector) return;
        if (sector.near().contains(near -> near.preset != null || near.id == sector.planet.startSector)) return;
        sector.generateEnemyBase = Mathf.randomSeed(sector.id + 4871L) < 0.20f;
    }

    @Override
    protected void configurePipeline(PassRunner runner){
        TilePassStage decoration = new TilePassStage("KarvexDecorationStage")
        .add(new KarvexDecorationTilePass(surfaceProfile));

        runner
        .add(new BaseTerrainPass())
                .add(new CellularCavesPass(2, WHBlocksEnvironment.darkRockWall))
                .add(new DistortPass(18f, 2f))
        .add(new RoomPlacementPass())
        .add(new ConnectivityPass())
        .add(new KarvexHazardBasinPass())
        .add(new KarvexHydrologyPass())
        .add(new GameplayFixPass())
                .add(new KarvexMapValidationPass())
                .add(new KarvexVentPass())
                .add(new KarvexOrePass())
                .add(decoration)
                .add(new KarvexFinalizePass(defaultLoadout, loadSchematic("karvex-fort"), loadSchematic("karvex-outpost"), loadSchematic("karvex-battery")));
    }

    @Nullable
    private Schematic loadSchematic(String name) {
        Mods.LoadedMod mod = Vars.mods.getMod(WarHammerMod.class);
        if (mod == null) return null;
        String file = name + ".msch";
        Schematic schematic = readSchematicIfExists(mod.root.child("schematics").child(file));
        return schematic == null ? readSchematicIfExists(mod.root.child("assets").child("schematics").child(file)) : schematic;
    }

    private Schematic loadFrontlineCoreLoadout() {
        Mods.LoadedMod mod = Vars.mods == null ? null : Vars.mods.getMod(WarHammerMod.class);
        if (mod != null && mod.root != null) {
            Schematic primary = readSchematicIfExists(mod.root.child(S_CORE_SCHEMATIC_PATH));
            if(primary != null) return primary;
            Schematic fallback = readSchematicIfExists(mod.root.child(S_CORE_SCHEMATIC_PATH_FALLBACK));
            if (fallback != null) return fallback;
        }
        return Schematics.readBase64(LEGACY_DEFAULT_LOADOUT_BASE64);
    }

    @Nullable
    private Schematic readSchematicIfExists(Fi file) {
        if (!file.exists()) return null;
        try{
            return Schematics.read(file);
        } catch (IOException | RuntimeException error) {
            Log.warn("Failed to read @: @", file, error);
            return null;
        }
    }

    @Override
    public void addWeather(Sector sector, Rules rules) {
        super.addWeather(sector, rules);
        if (WHWeathers.acidRain != null && !rules.weather.contains(e -> e.weather == WHWeathers.acidRain)) {
            WeatherEntry acid = new WeatherEntry(
                    WHWeathers.acidRain,
                    8f * Time.toMinutes, 16f * Time.toMinutes,
                    2f * Time.toMinutes, 4f * Time.toMinutes
            );
            acid.intensity = 1f;
            rules.weather.add(acid);
        }

        if (WHWeathers.radiationSandstorm != null && !rules.weather.contains(e -> e.weather == WHWeathers.radiationSandstorm)) {
            WeatherEntry radiation = new WeatherEntry(
                    WHWeathers.radiationSandstorm,
                    8f * Time.toMinutes, 12f * Time.toMinutes,
                    3f * Time.toMinutes, 6f * Time.toMinutes
            );
            radiation.intensity = 0.95f;
            rules.weather.add(radiation);
        }
    }

    @Override
    public void onSectorCaptured(Sector sector){
        sector.planet.reloadMeshAsync();
    }

    @Override
    public void onSectorLost(Sector sector){
        sector.planet.reloadMeshAsync();
    }

    @Override
    public void beforeSaveWrite(Sector sector){
        sector.planet.reloadMeshAsync();
    }

    @Override
    public boolean isEmissive(){
        return true;
    }

    public boolean allowNumberedLaunch(Sector s){
        return s.hasBase() && !s.isAttacked() && (hasLargeSavedCore(s) || hasLargeLiveCore(s));
    }

    private boolean hasLargeSavedCore(Sector sector){
        return sector.info.bestCoreType != null && sector.info.bestCoreType.size >= 4;
    }

    private boolean hasLargeLiveCore(Sector sector){
        return sector.isBeingPlayed()
        && Vars.state != null
        && Vars.state.rules != null
        && Vars.state.rules.defaultTeam != null
        && Vars.state.rules.defaultTeam.cores().contains(b -> b.block.size >= 4);
    }

    @Override
    public boolean allowLanding(Sector sector){
        return sector.planet.allowLaunchToNumbered && (sector.hasBase() || sector.near().contains(this::allowNumberedLaunch));
    }

    @Override
    public @Nullable Sector findLaunchCandidate(Sector destination, @Nullable Sector selected){
        if(destination.preset == null || !destination.preset.requireUnlock){
            if(selected != null && selected.isNear(destination) && allowNumberedLaunch(selected)){
                return selected;
            }
            return destination.near().find(this::allowNumberedLaunch);
        }
        return super.findLaunchCandidate(destination, selected);
    }

    @Override
    public void getLockedText(Sector hovered, StringBuilder out){
        if((hovered.preset == null || !hovered.preset.requireUnlock) && hovered.near().contains(Sector::hasBase)){
            out.append("[red]").append('\ue815').append("[]").append(Blocks.coreFoundation.emoji()).append(Core.bundle.get("sector.foundationrequired"));
        }else{
            super.getLockedText(hovered, out);
        }
    }

    @Override
    public float getHeight(Vec3 position){
        float height = surfaceProfile.sampleRawHeight(seed, position);
        return Math.max(height, surfaceProfile.seaLevel);
    }

    @Override
    public void getColor(Vec3 position, Color out){
        surfaceProfile.sampleSurfaceColor(seed, position, out);
    }

    @Override
    public void getEmissiveColor(Vec3 position, Color out){
        Block block = surfaceProfile.selectSurfaceBlock(seed, position, true);
        float pulse = 0.78f + Simplex.noise3d(seed + 77, 1, 1f, 8.2f, position.x, position.y + 41f, position.z) * 0.22f;

        out.set(0f, 0f, 0f, 0f);
        if(isRadiationLiquid(block)){
            out.set(0.25f, 0.78f, 0.92f, 1f).mul(0.34f * pulse);
        }else if(block == WHBlocksEnvironment.promethium){
            out.set(0.94f, 0.63f, 0.30f, 1f).mul(0.24f * pulse);
        }else if(isPollutedLiquid(block)){
            out.set(0.30f, 0.58f, 0.82f, 1f).mul(0.19f * pulse);
        } else if (block == Blocks.tar || block == WHBlocksEnvironment.oilMineralSandWater) {
            out.set(0.32f, 0.27f, 0.16f, 1f).mul(0.12f * pulse);
        }else if(block == Blocks.slag){
            out.set(0.95f, 0.44f, 0.16f, 1f).mul(0.16f * pulse);
        }
    }

    @Override
    protected void genTile(Vec3 position, TileGen tile){
        tile.floor = surfaceProfile.selectSurfaceBlock(seed, position, false);
        tile.overlay = Blocks.air;

        // 取整片高地做岩壁，不再沿等高线挖出长通道。
        float rock = Simplex.noise3d(seed + 1, 3, 0.42f, 17f, position.x, position.y, position.z);
        tile.block = rock > 0.46f ? resolveWall(tile.floor) : Blocks.air;
    }

    private Block resolveWall(Block floor){
        if (floor == null || floor.asFloor() == null || floor.asFloor().isLiquid) return Blocks.air;

        Block wall = floor.asFloor().wall;
        if(wall != null && wall != Blocks.air) return wall;

        if(floor == WHBlocksEnvironment.trachyte) return WHBlocksEnvironment.trachyteWall;
        if (WHBlocksEnvironment.isOreShaleFloor(floor)) return WHBlocksEnvironment.oreShaleWall;
        if(floor == WHBlocksEnvironment.manganeseFloor) return WHBlocksEnvironment.manganeseWall;
        if(floor == WHBlocksEnvironment.chromiteFloor || floor == WHBlocksEnvironment.chromiteFloorDark) return WHBlocksEnvironment.chromiteWall;
        if(floor == WHBlocksEnvironment.cobaltFloor) return WHBlocksEnvironment.cobaltWall;
        if(floor == WHBlocksEnvironment.radiationSand || floor == WHBlocksEnvironment.radiationRockFloor || floor == WHBlocksEnvironment.radiationCraters){
            return WHBlocksEnvironment.radiationRockWall;
        }
        if(floor == WHBlocksEnvironment.scorchedEarth || floor == WHBlocksEnvironment.scorchedStone){
            return WHBlocksEnvironment.scorchedEarthWall;
        }
        if(floor == WHBlocksEnvironment.darkRock || floor == WHBlocksEnvironment.darkHotRock || floor == WHBlocksEnvironment.darkMagmaRock){
            return WHBlocksEnvironment.darkRockWall;
        }
        return WHBlocksEnvironment.darkRockWall;
    }


    @Override
    public int getSectorSize(Sector sector){
        return super.getSectorSize(sector);
    }

    static float seedDrivenChunkScale(int seed){
        float normalized = Mathf.clamp(Math.max(seed, 0f) / CHUNK_SCALE_SEED_MAX);
        return Mathf.lerp(CHUNK_SCALE_MIN, CHUNK_SCALE_MAX, normalized);
    }

    private boolean isRadiationLiquid(Block block){
        return block == WHBlocksEnvironment.radiationWater
        || block == WHBlocksEnvironment.radiationWaterDeep
        || block == WHBlocksEnvironment.radiationSandWater
        || block == WHBlocksEnvironment.mineralSandRadiationWater;
    }

    private boolean isPollutedLiquid(Block block){
        return block == WHBlocksEnvironment.effluent
        || block == WHBlocksEnvironment.effluentDeep
        || block == WHBlocksEnvironment.mineralSandEffluentWater;
    }
}

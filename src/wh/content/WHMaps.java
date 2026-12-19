package wh.content;

import arc.graphics.Pixmap;
import arc.graphics.Texture;
import arc.struct.ObjectSet;
import arc.util.Log;
import mindustry.Vars;
import mindustry.io.MapIO;
import mindustry.maps.Map;
import mindustry.type.SectorPreset;
import wh.core.WarHammerMod;

public class WHMaps {
    public static SectorPreset abandonedWarehouse, rustedRiverbed, reservoirPass, sewageStation;

    public static void loadPreviews() {
        ObjectSet<String> names = new ObjectSet<>();
        for (Map map : Vars.maps.all()) {
            if (map.mod != null && WarHammerMod.ModName.equals(map.mod.name)) names.add(map.file.name());
        }

        for (Map map : Vars.maps.all()) {
            if (map.texture != null || !names.contains(map.file.name()) || !map.previewFile().exists()) continue;
            try {
                Pixmap preview = MapIO.generatePreview(map);
                try {
                    map.texture = new Texture(preview);
                } finally {
                    preview.dispose();
                }
            } catch (Exception error) {
                Log.err("Failed to generate preview for " + map.file, error);
            }
        }
    }

    public static void load() {
        abandonedWarehouse = new SectorPreset("1-1", WHPlanets.karvex, 15) {{
            alwaysUnlocked = true;
            difficulty = 1;
            captureWave = 16;
            overrideLaunchDefaults = true;
            addStartingItems = true;
        }};

        rustedRiverbed = new SectorPreset("1-2", WHPlanets.karvex, 175) {{
            difficulty = 2;
            captureWave = 22;
        }};

        reservoirPass = new SectorPreset("1-3", WHPlanets.karvex, 219) {{
            difficulty = 2;
        }};

        sewageStation = new SectorPreset("1-4", WHPlanets.karvex, 220) {{
            difficulty = 3;
            captureWave = 37;
        }};

    }
}

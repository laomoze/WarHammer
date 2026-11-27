package wh.core;

import arc.Core;
import arc.Events;
import arc.math.Mathf;
import mindustry.Vars;
import mindustry.game.EventType.ClientLoadEvent;
import mindustry.gen.Icon;

public final class WHSettings{
    public static final String effectEnabledKey = "wh-effect-enabled";
    public static final String regularEffectScaleKey = "wh-regular-effect-scale";
    public static final String distortionEnabledKey = "wh-distortion-enabled";
    public static final String distortionStrengthKey = "wh-distortion-strength";
    public static final String effectBloomEnabledKey = "wh-effect-bloom-enabled";
    public static final String effectBloomStrengthKey = "wh-effect-bloom-strength";
    public static final String debugHudKey = "wh-debug-hud";
    public static final String fullTechCoverageKey = "wh-full-tech-coverage";
    public static final String autoWarpInvasionKey = "wh-auto-warp-invasion";
    private static final String categoryName = "WarHammer设置";

    private WHSettings(){
    }

    public static void load(){
        initDefaults();
        if (Vars.headless) {
            forceMultiplayerSettings();
        }
        Events.on(ClientLoadEvent.class, event -> Core.app.post(WHSettings::register));
    }

    private static void register(){
        if(Vars.headless || Vars.ui == null || Vars.ui.settings == null) return;

        Vars.ui.settings.addCategory(categoryName, Icon.settings, table -> {
            table.checkPref(effectEnabledKey, true);
            table.sliderPref(regularEffectScaleKey, 100, 25, 100, 5, i -> i + "%");
            table.checkPref(distortionEnabledKey, true);
            table.sliderPref(distortionStrengthKey, 100, 0, 100, 5, i -> i + "%");
            table.checkPref(effectBloomEnabledKey, true);
            table.sliderPref(effectBloomStrengthKey, 100, 0, 300, 10, i -> i + "%");
            table.checkPref(debugHudKey, false);
            table.checkPref(fullTechCoverageKey, false);
            table.checkPref(autoWarpInvasionKey, false);
        });
    }

    private static void initDefaults() {
        setDefault(effectEnabledKey, true);
        setDefault(regularEffectScaleKey, 100);
        setDefault(distortionEnabledKey, true);
        setDefault(distortionStrengthKey, 100);
        setDefault(effectBloomEnabledKey, true);
        setDefault(effectBloomStrengthKey, 100);
        if (!Core.settings.has(debugHudKey)) {
            Core.settings.put(debugHudKey, Core.settings.getBool("wh-carrier-debug-hud", false) ||
                    Core.settings.getBool("wh-psychic-debug-hud", false));
        }
        setDefault(fullTechCoverageKey, false);
        setDefault(autoWarpInvasionKey, false);
    }

    private static void setDefault(String key, Object value) {
        if (!Core.settings.has(key)) {
            Core.settings.put(key, value);
        }
    }

    public static void forceMultiplayerSettings() {
        if (Vars.headless) {
            Core.settings.put(fullTechCoverageKey, true);
        }
    }

    public static String overrideStatus() {
        if (!Vars.headless) return "";
        StringBuilder builder = new StringBuilder();
        builder.append(fullTechCoverageKey).append(":true|");
        return builder.toString();
    }

    public static String mismatchedSettings(String status) {
        if (status == null || status.isEmpty()) return "";

        StringBuilder mismatched = new StringBuilder();
        for (String entry : status.split("\\|")) {
            if (entry.isEmpty()) continue;

            int split = entry.indexOf(':');
            if (split <= 0 || split >= entry.length() - 1) continue;

            String key = entry.substring(0, split);
            boolean requiredValue = Boolean.parseBoolean(entry.substring(split + 1));
            if (Core.settings.getBool(key, false) != requiredValue) {
                if (mismatched.length() > 0) {
                    mismatched.append("\n");
                }
                mismatched.append(settingDisplayName(key));
            }
        }
        return mismatched.toString();
    }

    private static String settingDisplayName(String key) {
        String bundleKey = "setting." + key + ".name";
        if (Core.bundle != null && Core.bundle.has(bundleKey)) {
            return Core.bundle.get(bundleKey);
        }
        return key;
    }

    public static boolean effectEnabled(){
        return Core.settings.getBool(effectEnabledKey, true);
    }

    public static int regularEffectPercent(){
        return Mathf.clamp(Core.settings.getInt(regularEffectScaleKey, 100), 10, 100);
    }

    public static float regularEffectScale(){
        return regularEffectPercent() / 100f;
    }

    public static int detailCount(int fullValue, int minValue){
        if(fullValue <= 0) return 0;
        return Math.max(minValue, Mathf.ceil(fullValue * regularEffectScale()));
    }

    public static boolean distortionEnabled(){
        return Core.settings.getBool(distortionEnabledKey, true);
    }

    public static float distortionStrengthScale(){
        return Core.settings.getInt(distortionStrengthKey, 100) / 100f;
    }

    public static boolean effectBloomEnabled() {
        return Core.settings.getBool(effectBloomEnabledKey, true);
    }

    public static float effectBloomStrength() {
        return Mathf.clamp(Core.settings.getInt(effectBloomStrengthKey, 100), 0, 300) / 100f;
    }

    public static boolean carrierDebugHud(){
        return debugHud();
    }

    public static boolean psychicDebugHud() {
        return debugHud();
    }

    public static boolean debugHud() {
        return Core.settings.getBool(debugHudKey, false);
    }

    public static boolean fullTechCoverage() {
        return Core.settings.getBool(fullTechCoverageKey, false);
    }

    public static boolean converterEnabled() {
        return fullTechCoverage();
    }

    public static boolean laserDebugLengths() {
        return debugHud();
    }

}

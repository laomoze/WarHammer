package wh.entities.event.logic.actionLogic;

import arc.Core;
import arc.audio.Sound;
import arc.graphics.Color;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.struct.ObjectMap;
import arc.struct.Seq;
import arc.util.Reflect;
import arc.util.Strings;
import arc.util.Time;
import mindustry.Vars;
import mindustry.content.StatusEffects;
import mindustry.content.UnitTypes;
import mindustry.core.UI;
import mindustry.core.World;
import mindustry.ctype.UnlockableContent;
import mindustry.entities.bullet.BulletType;
import mindustry.game.Team;
import mindustry.gen.Sounds;
import mindustry.graphics.Pal;
import mindustry.logic.LExecutor;
import mindustry.logic.LVar;
import mindustry.type.StatusEffect;
import mindustry.type.UnitType;
import wh.content.WHBullets;
import wh.content.WHContent;
import wh.content.WHSounds;
import wh.entities.event.ui.ActionContext;
import wh.entities.event.ui.MarkStyle;

import java.lang.reflect.Field;
import java.util.Locale;

/**
 * Action 逻辑公共工具类。
 * 负责参数解析、资源映射与过场 UI 辅助。
 */
public final class ActionLogicSupport{
    private static int overlayPulseToken = 0;
    private static final ObjectMap<String, Color> palColors = new ObjectMap<>();

    static {
        // 脚本可以直接写 Pal.accent，颜色名只在加载时收集一次。
        for (Field field : Pal.class.getFields()) {
            if (field.getType() == Color.class) {
                palColors.put(field.getName().toLowerCase(Locale.ROOT), Reflect.get(field));
            }
        }
    }

    private ActionLogicSupport(){
    }

    /** 将 Logic 变量安全转换为字符串。 */
    public static String valueText(LVar value){
        if(value == null) return "";

        Object raw = value.obj();
        if(raw instanceof String text){
            return text.trim();
        }
        if(raw instanceof Team teamValue){
            return teamValue.name == null ? "" : teamValue.name.trim();
        }
        if(raw instanceof UnlockableContent content){
            return content.name == null ? "" : content.name.trim();
        }
        if(raw != null){
            return String.valueOf(raw).trim();
        }

        // 数值变量取当前值。
        if(!value.isobj){
            return numericText(value.numf());
        }

        return value.name == null ? "" : value.name.trim();
    }

    private static String numericText(float num){
        int asInt = Mathf.round(num);
        if(Math.abs(num - asInt) < 0.0001f){
            return String.valueOf(asInt);
        }
        return Strings.autoFixed(num, 3);
    }

    /** 支持脚本中的 `[n]` 转换为换行符。 */
    public static String parseText(String raw){
        if(raw == null) return "";

        String text = raw.trim();
        if (text.length() >= 2 && text.charAt(0) == '"' && text.charAt(text.length() - 1) == '"') {
            text = text.substring(1, text.length() - 1).replace("\\n", "\n");
        }

        text = UI.formatIcons(text.replace("[n]", "\n"));
        if (text.startsWith("@")) {
            String key = text.substring(1);
            if (Core.bundle.has(key)) {
                text = Core.bundle.get(key);
            }
        }
        return text;
    }

    /**
     * 解析浮点数；仅支持字面量。
     */
    public static float parseFloat(String raw, float fallback, LExecutor exec) {
        Float parsed = tryParseFloatToken(raw);
        return parsed == null ? fallback : parsed;
    }

    /** Parse float directly from a logic variable. */
    public static float parseFloat(LVar value, float fallback, LExecutor exec){
        if(value == null) return fallback;

        if(!value.isobj){
            return value.numf();
        }

        Object obj = value.obj();
        if(obj instanceof Number number){
            return number.floatValue();
        }
        if(obj instanceof Boolean bool){
            return bool ? 1f : 0f;
        }
        if(obj instanceof Team team){
            return team.id;
        }
        return obj == null ? fallback : parseFloat(obj.toString(), fallback, exec);
    }

    /** Parse tile coordinate and convert to world coordinate via World.unconv(). */
    public static float parseWorldCoord(String raw, float fallbackTile, LExecutor exec){
        return World.unconv(parseFloat(raw, fallbackTile, exec));
    }

    /** Parse tile coordinate from a logic variable and convert to world coordinate. */
    public static float parseWorldCoord(LVar value, float fallbackTile, LExecutor exec){
        return World.unconv(parseFloat(value, fallbackTile, exec));
    }

    public static Color parseColor(String raw, Color fallback){
        Color fb = fallback == null ? Color.white : fallback;
        if(raw == null) return fb;

        String token = raw.trim();
        if (token.startsWith("[#") && token.endsWith("]")) token = token.substring(2, token.length() - 1);
        if (token.startsWith("#")) token = token.substring(1);
        String lower = token.toLowerCase(Locale.ROOT);
        String key = lower.startsWith("pal.") || lower.startsWith("pal_") ? lower.substring(4) : lower;
        Color palColor = palColors.get(key.replace('-', '_').replace(' ', '_'));
        if (palColor != null) return palColor.cpy();

        return switch (lower) {
            case "white" -> Color.white;
            case "black" -> Color.black;
            case "red" -> Color.red;
            case "green" -> Color.green;
            case "blue" -> Color.blue;
            case "yellow" -> Color.yellow;
            case "orange" -> Color.orange;
            case "pink" -> Color.pink;
            case "gray", "grey" -> Color.gray;
            case "lightgray", "lightgrey" -> Color.lightGray;
            case "darkgray", "darkgrey" -> Color.darkGray;
            case "cyan" -> Color.cyan;
            case "magenta" -> Color.magenta;
            case "coral" -> Color.coral;
            case "salmon" -> Color.salmon;
            case "royal" -> Color.royal;
            case "scarlet" -> Color.scarlet;
            case "gold" -> Color.gold;
            case "lime" -> Color.lime;
            case "purple" -> Color.purple;
            case "violet" -> Color.violet;
            case "maroon" -> Color.maroon;
            case "teal" -> Color.teal;
            case "navy" -> Color.navy;
            case "clear" -> Color.clear;
            default -> {
                if (token.length() != 6 && token.length() != 8) yield fb;
                for (int i = 0; i < token.length(); i++) {
                    if (Character.digit(token.charAt(i), 16) < 0) yield fb;
                }
                yield Color.valueOf(token);
            }
        };
    }

    /** 安全解析 `int`，失败时返回默认值。 */
    public static int parseInt(String raw, int fallback){
        return parseInt(raw, fallback, null);
    }

    /** Parse int directly from a logic variable to avoid text round-trip. */
    public static int parseInt(LVar value, int fallback, LExecutor exec){
        float resolved = parseFloat(value, Float.NaN, exec);
        if(Float.isNaN(resolved) || Float.isInfinite(resolved)){
            return fallback;
        }
        return Mathf.round(resolved);
    }

    /** 安全解析 `int`。 */
    public static int parseInt(String raw, int fallback, LExecutor exec) {
        Float parsed = tryParseFloatToken(raw);
        if (parsed == null || Float.isNaN(parsed) || Float.isInfinite(parsed)) return fallback;
        return Mathf.round(parsed);
    }

    private static Float tryParseFloatToken(String token) {
        if (token == null) return null;
        String t = token.trim();
        if (t.isEmpty()) return null;
        if (t.equalsIgnoreCase("true")) return 1f;
        if (t.equalsIgnoreCase("false")) return 0f;
        try {
            return Float.parseFloat(t);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    /** 解析队伍标识（名称或数字 ID）。 */
    public static Team parseTeam(String raw, Team fallback){
        if(raw == null) return fallback;
        String token = raw.trim();
        if(token.isEmpty()) return fallback;
        if(token.startsWith("@")) token = token.substring(1);
        token = token.toLowerCase(Locale.ROOT);

        switch(token){
            case "derelict":
                return Team.derelict;
            case "sharded":
                return Team.sharded;
            case "crux":
                return Team.crux;
            case "malis":
                return Team.malis;
            case "green":
                return Team.green;
            case "blue":
                return Team.blue;
            case "neoplastic":
                return Team.neoplastic;
            default:
                try{
                    return Team.get(Integer.parseInt(token));
                } catch (NumberFormatException ignored) {
                    return fallback;
                }
        }
    }

    /** 解析单位类型（名称优先，数字 ID 兜底）。 */
    public static UnitType parseUnitType(String raw){
        if(raw == null) return UnitTypes.alpha;
        String token = raw.trim();
        if(token.isEmpty()) return UnitTypes.alpha;
        if(token.startsWith("@")) token = token.substring(1);

        UnitType byName = Vars.content.unit(token);
        if(byName != null) return byName;

        try{
            UnitType byId = Vars.content.unit(Integer.parseInt(token));
            return byId == null ? UnitTypes.alpha : byId;
        } catch (NumberFormatException ignored) {
            return UnitTypes.alpha;
        }
    }

    /** 解析状态效果（名称或数字 ID）。 */
    public static StatusEffect parseStatusEffect(String raw, StatusEffect fallback){
        StatusEffect fb = fallback == null ? StatusEffects.none : fallback;
        if(raw == null) return fb;

        String token = raw.trim();
        if(token.isEmpty()) return fb;
        if(token.startsWith("@")) token = token.substring(1);

        if (token.equalsIgnoreCase("none")) return StatusEffects.none;

        StatusEffect byName = Vars.content.statusEffect(token);
        if(byName != null) return byName;

        try{
            int id = Integer.parseInt(token);
            Seq<StatusEffect> all = Vars.content.statusEffects();
            if(all == null || id < 0 || id >= all.size) return fb;
            StatusEffect byId = all.get(id);
            return byId == null ? fb : byId;
        } catch (NumberFormatException ignored) {
            return fb;
        }
    }

    /** 标记样式映射。 */
    public static MarkStyle markStyle(int style){
        return switch(style){
            case 1 -> MarkStyle.defaultNoLines;
            case 2 -> MarkStyle.defaultFixed;
            case 3 -> MarkStyle.signalShake;
            case 4 -> MarkStyle.iconRaid;
            default -> MarkStyle.defaultStyle;
        };
    }

    /** 预警图标映射。 */
    public static TextureRegion warningIcon(int icon){
        return switch(icon){
            case 0 -> WHContent.fleet;
            case 1 -> WHContent.bombard;
            default -> WHContent.objective;
        };
    }

    /** 预警音效映射。 */
    public static Sound warningSound(int soundID){
        return switch(soundID){
            case 0 -> WHSounds.alert2;
            case 1 -> Sounds.uiUnlock;
            case 2 -> Sounds.wind3;
            default -> Sounds.none;
        };
    }

    /** 远程打击子弹类型映射。 */
    public static BulletType raidBullet(int bulletTypeID){
        return switch(bulletTypeID){
            case 1 -> WHBullets.airRaiderBomb;
            case 2 -> WHBullets.airRaiderMissile;
            case 3 -> WHBullets.CycloneMissleLauncherMissile1;
            case 4 -> WHBullets.CycloneMissleLauncherMissile2;
            case 5 -> WHBullets.CycloneMissleLauncherMissile3;
            default -> WHBullets.airRaiderMissile;
        };
    }

    /** 确保过场 UI 已完成初始化。 */
    public static void ensureCutsceneUI(){
        if(!Vars.headless){
            ActionContext.cutsceneUI.ensureSetup();
        }
    }

    /**
     * 短暂压暗屏幕后恢复到原目标亮度。
     * 适合文本/提示出现时的过场，不会长期锁死黑屏。
     */
    public static void pulseOverlay(float alpha, float holdTicks){
        if(Vars.headless) return;
        ensureCutsceneUI();

        float prev = ActionContext.cutsceneUI.targetScreenFadeAlpha;
        float peak = Math.max(prev, Mathf.clamp(alpha));
        ActionContext.cutsceneUI.targetScreenFadeAlpha = peak;

        int token = ++overlayPulseToken;
        Time.run(Math.max(1f, holdTicks), () -> {
            if(Vars.headless) return;
            if(token != overlayPulseToken) return;
            // 仅在没有更高优先级遮罩接管时才恢复。
            if (ActionContext.cutsceneUI.targetScreenFadeAlpha <= peak + 0.001f) {
                ActionContext.cutsceneUI.targetScreenFadeAlpha = prev;
            }
        });
    }

    /** token 安全化：为空时回落默认值，并将空白替换为下划线。 */
    public static String safeToken(String value, String fallback){
        if(value == null) return fallback;
        String out = value.trim();
        if(out.isEmpty()) return fallback;
        return out.replaceAll("\\s+", "_");
    }
}

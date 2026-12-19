//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package wh.graphics;

import arc.Core;
import arc.Events;
import arc.files.Fi;
import arc.func.Prov;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.graphics.g2d.TextureRegion;
import arc.graphics.gl.Shader;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.geom.Vec3;
import arc.scene.ui.layout.Scl;
import arc.util.Log;
import arc.util.Nullable;
import arc.util.Time;
import mindustry.Vars;
import mindustry.game.EventType.Trigger;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import mindustry.graphics.Shaders.LoadShader;
import wh.WHVars;
import wh.graphics.trail.WHFlameTrail;
import wh.util.struct.FloatSeqF;

import static arc.Core.files;
import static mindustry.Vars.state;
import static mindustry.Vars.tree;

public class WHShaders{
    public static @Nullable HexagonalTextureShieldShader hexagonalShield;
    public static @Nullable CMoonVoidShieldShader cMoonVoidShield;
    public static OutlineShader powerArea, powerDynamicArea;
    public static @Nullable ConvexLensShader convex;
    public static @Nullable RectLensShader convexRect;
    public static @Nullable WarpStormShader warpStorm;
    public static RingShader ringShader;
    public static @Nullable AlphaCut alphaCut;
    public static @Nullable LocalGlowShader localGlow;
    public static @Nullable FlameShader flame;
    public static @Nullable FlameTrailShader flameTrail;
    public static @Nullable BeamShader beam;

    private WHShaders(){
    }

    public static void init(){
        powerArea = loadOptional("power area", () -> new OutlineShader() {
            @Override
            public float thick() {
                return 2f;
            }
        });
        powerDynamicArea = new OutlineShader(){
            @Override
            public float thick(){
                return 2f * Interp.slope.apply(Time.time / 240f % 1f);
            }
        };
        convex = loadOptional("convex lens", ConvexLensShader::new);
        convexRect = loadOptional("rect lens", RectLensShader::new);
        hexagonalShield = loadOptional("hexagonal shield", HexagonalTextureShieldShader::new);
        cMoonVoidShield = loadOptional("c-moon void shield", CMoonVoidShieldShader::new);
        ringShader = new RingShader();
        warpStorm = loadOptional("warp storm", WarpStormShader::new);
        alphaCut = loadOptional("alpha cut", AlphaCut::new);
        localGlow = loadOptional("local glow", LocalGlowShader::new);
        flame = loadOptional("flame", FlameShader::new);
        flameTrail = loadOptional("flame trail", FlameTrailShader::new);
        beam = loadOptional("beam", BeamShader::new);
    }

    private static <T extends Shader> @Nullable T loadOptional(String name, Prov<T> create) {
        try {
            return create.get();
        } catch (Exception error) {
            Log.err("Failed to load " + name + " shader.", error);
            return null;
        }
    }

    public static Fi df(String name){
        return Vars.tree.get("shaders/" + name + ".frag");
    }

    public static Fi dv(String name){
        return Vars.tree.get("shaders/" + name + ".vert");
    }

    public static Fi mf(String name){
        return WHVars.internalTree.child("shaders/" + name + ".frag");
    }

    public static Fi mv(String name){
        return WHVars.internalTree.child("shaders/" + name + ".vert");
    }


    public static class RingShader extends Shader {
        public boolean emissive;
        public Vec3 lightDir = new Vec3();
        public Vec3 cameraPos = new Vec3();
        public Color ambientColor = Color.white.cpy();

        public RingShader() {
            super(WHShaders.mv("ring"), WHShaders.mf("ring"));
        }

        @Override
        public void apply() {
            setUniformf("u_lightdir", lightDir);
            setUniformf("u_campos", cameraPos);
            setUniformf("u_ambientColor", ambientColor.r, ambientColor.g, ambientColor.b);
            setUniformf("u_emissive", emissive ? 1f : 0f);
        }
    }


    public static class FlameTrailShader extends Shader {
        public float[] samples = new float[24];
        public Color[] colors = WHFlameTrail.defaultColors;
        public int seed;
        private final float[] palette = new float[15];
        public float originX, originY, axisX, axisY;

        public FlameTrailShader() {
            super(mv("alphacutV"), mf("whFlameTrail"));
        }

        @Override
        public void apply() {
            setUniformf("u_time", Time.time / 60f % 120f);
            setUniformf("u_origin", originX, originY);
            setUniformf("u_axis", axisX, axisY);
            setUniformf("u_noiseOffset", Mathf.randomSeed(seed, 0f, 36f), Mathf.randomSeed(seed + 1L, 0f, 24f));
            setUniform4fv("u_trace", samples, 0, samples.length);
            for (int i = 0; i < 5; i++) {
                palette[i * 3] = colors[i].r;
                palette[i * 3 + 1] = colors[i].g;
                palette[i * 3 + 2] = colors[i].b;
            }
            setUniform3fv("u_colors", palette, 0, palette.length);
        }
    }

    public static class BeamShader extends Shader {
        public BeamShader() {
            super(mv("whBeam"), mf("whBeam"));
        }
    }

    public static class LocalGlowShader extends Shader {
        private float u, v, u2, v2;
        private int mode;

        public LocalGlowShader() {
            super(WHShaders.mv("alphacutV"), WHShaders.mf("localGlow"));
        }

        public void setRegion(TextureRegion region, int mode) {
            u = region.u;
            v = region.v;
            u2 = region.u2;
            v2 = region.v2;
            this.mode = mode;
        }

        @Override
        public void apply() {
            setUniformf("u_region", u, v, u2, v2);
            setUniformi("u_mode", mode);
        }
    }

    public static class AlphaCut extends LoadShader {
        private final Color cutColor = Color.valueOf("ff6a2b");
        private boolean cutEdge;
        private float cutX, cutY, cutDirX, cutDirY, cutWidth, cutSide;
        private float regionU, regionV, regionU2, regionV2;

        public AlphaCut() {
            super("alphacut", "alphacutV");
        }

        public void setCutEdge(boolean enabled, float lineX, float lineY, float lineDirX, float lineDirY, float width, float side,
                               float u, float v, float u2, float v2) {
            cutEdge = enabled;
            cutX = lineX;
            cutY = lineY;
            cutDirX = lineDirX;
            cutDirY = lineDirY;
            cutWidth = width;
            cutSide = side;
            regionU = u;
            regionV = v;
            regionU2 = u2;
            regionV2 = v2;
        }

        @Override
        public void apply() {
            setUniformf("u_cutEnabled", cutEdge ? 1f : 0f);
            setUniformf("u_cutPoint", cutX, cutY);
            setUniformf("u_cutDirection", cutDirX, cutDirY);
            setUniformf("u_cutWidth", cutWidth);
            setUniformf("u_cutSide", cutSide);
            setUniformf("u_cutRegion", regionU, regionV, regionU2, regionV2);
            setUniformf("u_cutColor", cutColor.r, cutColor.g, cutColor.b);
            setUniformf("u_time", Time.time);
        }
    }

    public static class OutlineShader extends LoadShader {
        public OutlineShader() {
            super("outliner", "screenspace");
        }

        @Override
        public void apply() {
            setUniformf("u_offset",
            Core.camera.position.x - Core.camera.width / 2,
            Core.camera.position.y - Core.camera.height / 2);
            setUniformf("u_dp", Scl.scl(1f));
            setUniformf("u_thick", thick());
            setUniformf("u_time", Time.time / Scl.scl(1f));
            setUniformf("u_invsize", 1f / Core.camera.width, 1f / Core.camera.height);
            setUniformf("u_texsize", Core.camera.width, Core.camera.height);
        }

        public float thick() {
            return 1f;
        }
    }

    public static class HexagonalTextureShieldShader extends LoadShader{
        public HexagonalTextureShieldShader(){
            super("hexagonalShield", "screenspace");
        }

        @Override
        public void apply(){
            setUniformf("u_dp", Scl.scl(1f));
            setUniformf("u_time", Time.time / Scl.scl(1f));

            setUniformf("u_offset",
            Core.camera.position.x - Core.camera.width / 2,
            Core.camera.position.y - Core.camera.height / 2);
            setUniformf("u_texsize", Core.camera.width, Core.camera.height);
            setUniformf("u_invsize", 1f / Core.camera.width, 1f / Core.camera.height);
        }
    }

    public static class VoidShield extends LoadShader{
        public VoidShield(){
            super("voidShield", "screenspace");
        }

        @Override
        public void apply(){
            setUniformf("u_dp", Scl.scl(1f));
            setUniformf("u_time", Time.time / Scl.scl(1f));
            setUniformf("u_offset",
            Core.camera.position.x - Core.camera.width / 2,
            Core.camera.position.y - Core.camera.height / 2);
            setUniformf("u_texsize", Core.camera.width, Core.camera.height);
            setUniformf("u_invsize", 1f / Core.camera.width, 1f / Core.camera.height);
        }
    }

    public static class CMoonVoidShieldShader extends LoadShader {
        public static final int maxShields = 256;
        public static final int shieldsPerPass = 16;
        private final float[] shields = new float[maxShields * 4];
        private final float[] states = new float[maxShields * 4];
        private final float[] alphas = new float[maxShields * 4];
        private final float[] colors = new float[maxShields * 4];
        private int count;
        private int batchOffset;
        private int batchCount;

        public CMoonVoidShieldShader() {
            super("voidShield2", "screenspace");
        }

        public void clear() {
            count = 0;
            batchOffset = 0;
            batchCount = 0;
        }

        public boolean add(float x, float y, float longAxis, float minorAxis, float rotation, float state, float stateProgress, float shieldFraction, float alpha, Color color) {
            if (count >= maxShields) return false;

            int offset = count++ * 4;
            shields[offset] = x;
            shields[offset + 1] = y;
            shields[offset + 2] = longAxis;
            shields[offset + 3] = minorAxis;
            states[offset] = state;
            states[offset + 1] = stateProgress;
            states[offset + 2] = shieldFraction;
            states[offset + 3] = rotation * Mathf.degRad;
            alphas[offset] = alpha;
            colors[offset] = color.r;
            colors[offset + 1] = color.g;
            colors[offset + 2] = color.b;
            colors[offset + 3] = color.a;
            return true;
        }

        public boolean hasShields() {
            return count > 0;
        }

        public int batchCount() {
            return Mathf.ceil(count / (float) shieldsPerPass);
        }

        public void setBatch(int batch) {
            batchOffset = batch * shieldsPerPass;
            batchCount = Math.min(shieldsPerPass, Math.max(0, count - batchOffset));
        }

        @Override
        public void apply() {
            float cameraWidth = Math.max(Core.camera.width, 0.0001f);
            float cameraHeight = Math.max(Core.camera.height, 0.0001f);
            setUniformf("u_time", Time.time);
            setUniformf("u_campos", Core.camera.position.x - cameraWidth / 2f, Core.camera.position.y - cameraHeight / 2f);
            setUniformf("u_resolution", cameraWidth, cameraHeight);
            setUniformi("u_voidshield_count", batchCount);
            setUniformi("u_voidshield_hit_count", 0);
            int offset = batchOffset * 4;
            int length = batchCount * 4;
            setUniform4fv("u_voidshields", shields, offset, length);
            setUniform4fv("u_voidshield_states", states, offset, length);
            setUniform4fv("u_voidshield_alpha", alphas, offset, length);
            setUniform4fv("u_voidshield_colors", colors, offset, length);
        }
    }

    public static class ConvexLensShader extends LoadShader{
        static final int max = 64;
        static final int size = 6;

        //x y radius life[1-0] lifetime strength
        protected FloatSeqF data = new FloatSeqF(max * size);
        protected FloatSeqF uniforms = new FloatSeqF(max * 4);
        protected int lensesUniformLoc = Integer.MIN_VALUE;
        private boolean prepared;
        private float minX, minY, maxX, maxY;
        protected int replaceCursor = 0;

        public float lifetime = 20f;
        public float strength = 0.9f;
        public boolean debugDraw = false;

        public ConvexLensShader(){
            super("convex", "screenspace");

            Events.run(Trigger.update, () -> {
                if(state.isPaused()) return;
                if(state.isMenu()){
                    clear();
                    return;
                }

                var items = data.items;
                for(int i = 0; i < data.size; i += size){
                    items[i + 3] -= Time.delta / items[i + 4];

                    if(items[i + 3] <= 0f){
                        if(data.size > size){
                            System.arraycopy(items, data.size - size, items, i, size);
                        }
                        data.size -= size;
                        i -= size;
                    }
                }
            });

            Events.run(Trigger.draw, () -> {
                prepared = false;
                if (debugDraw && data.size > 0) {
                    Draw.proj(Core.camera);
                    Draw.z(Layer.effect + 1f);
                    Draw.color(Pal.remove);
                    Lines.stroke(1.2f);

                    var items = data.items;
                    for(int i = 0; i < data.size; i += size){
                        float fin = 1f - items[i + 3];
                        float pulse = Mathf.pow(Mathf.sin(Mathf.clamp(fin) * Mathf.pi), 0.55f);
                        float currentRadius = items[i + 2] * pulse;

                        Fill.circle(items[i], items[i + 1], 4f);
                        if(currentRadius > 0.5f){
                            Lines.circle(items[i], items[i + 1], currentRadius);
                        }
                    }

                    Draw.color();
                }
            });

        }

        boolean hasVisible() {
            if (prepared) return uniforms.size > 0;
            prepared = true;
            uniforms.clear();
            if (!hasAny() || Core.camera == null) return false;

            float screenW = Core.graphics.getWidth(), screenH = Core.graphics.getHeight();
            float camWidth = Math.max(Core.camera.width, 0.0001f);
            float camHeight = Math.max(Core.camera.height, 0.0001f);
            float camLeft = Core.camera.position.x - camWidth / 2f;
            float camBottom = Core.camera.position.y - camHeight / 2f;
            float worldToScreenX = screenW / camWidth, worldToScreenY = screenH / camHeight;
            minX = screenW;
            minY = screenH;
            maxX = maxY = 0f;
            var items = data.items;
            for (int offset = 0; offset < data.size; offset += size) {
                float fin = 1f - items[offset + 3];
                float pulse = Mathf.pow(Mathf.sin(Mathf.clamp(fin) * Mathf.pi), 0.55f);
                float worldRadius = items[offset + 2] * pulse;
                float localStrength = items[offset + 5] * pulse;
                if (worldRadius <= 0.001f || localStrength <= 0.0001f) continue;

                float sx = (items[offset] - camLeft) * worldToScreenX;
                float sy = (items[offset + 1] - camBottom) * worldToScreenY;
                float sr = worldRadius * worldToScreenX;
                if (sr <= 0.0001f || sx + sr < 0f || sx - sr > screenW || sy + sr < 0f || sy - sr > screenH) continue;

                minX = Math.min(minX, sx - sr);
                minY = Math.min(minY, sy - sr);
                maxX = Math.max(maxX, sx + sr);
                maxY = Math.max(maxY, sy + sr);
                uniforms.add(sx, sy, sr, localStrength);
            }
            return uniforms.size > 0;
        }

        @Override
        public void apply() {
            int packed = hasVisible() ? uniforms.size / 4 : 0;
            setUniformi("u_lens_count", packed);
            setUniformf("u_screen", Core.graphics.getWidth(), Core.graphics.getHeight());
            setUniformf("u_bounds", minX, minY, maxX, maxY);

            if(packed > 0){
                if(lensesUniformLoc == Integer.MIN_VALUE){
                    lensesUniformLoc = getUniformLocation("u_lenses");
                    if(lensesUniformLoc < 0){
                        lensesUniformLoc = getUniformLocation("u_lenses[0]");
                    }
                }

                if(lensesUniformLoc >= 0){
                    setUniform4fv(lensesUniformLoc, uniforms.items, 0, uniforms.size);
                }else{
                    setUniformi("u_lens_count", 0);
                }
            }
        }

        public void add(float x, float y, float radius, float lifetime){
            add(x, y, radius, lifetime, strength);
        }

        public void add(float x, float y, float radius, float lifetime, float strength){
            prepared = false;
            float safeRadius = Math.max(radius, 0.001f);
            float safeLifetime = Math.max(lifetime, 1f);
            float safeStrength = Math.max(strength, 0f);

            if(data.size / size >= max){
                var items = data.items;
                int offset = (replaceCursor++ % max) * size;
                items[offset] = x;
                items[offset + 1] = y;
                items[offset + 2] = safeRadius;
                items[offset + 3] = 1f;
                items[offset + 4] = safeLifetime;
                items[offset + 5] = safeStrength;
            }else{
                data.add(x, y, safeRadius, 1f);
                data.add(safeLifetime, safeStrength);
            }
        }

        public void clear(){
            prepared = false;
            data.size = 0;
            replaceCursor = 0;
        }

        public boolean hasAny(){
            return data.size > 0;
        }

    }

    public static class RectLensShader extends LoadShader{
        static final int rectMax = 64;
        static final int rectSize = 8;
        static final float minSize = 0.001f;
        static final float minStrength = 0.0001f;
        static final int idxX = 0, idxY = 1, idxLength = 2, idxWidth = 3, idxRotation = 4, idxLife = 5, idxLifetime = 6, idxStrength = 7;

        //x y length width rotation life[1-0] lifetime strength
        protected FloatSeqF rectData = new FloatSeqF(rectMax * rectSize);
        protected FloatSeqF rectUniformA = new FloatSeqF(rectMax * 4);
        protected FloatSeqF rectUniformB = new FloatSeqF(rectMax * 4);
        protected int rectAUniformLoc = Integer.MIN_VALUE;
        protected int rectBUniformLoc = Integer.MIN_VALUE;
        private boolean prepared;
        private float minX, minY, maxX, maxY;
        protected int replaceCursor = 0;

        public float lifetime = 20f;
        public float strength = 0.9f;

        public RectLensShader(){
            super("convexRect", "screenspace");

            Events.run(Trigger.update, () -> {
                if(state.isPaused()) return;
                if(state.isMenu()){
                    clear();
                    return;
                }

                var rectItems = rectData.items;
                for(int i = 0; i < rectData.size; i += rectSize){
                    rectItems[i + idxLife] -= Time.delta / rectItems[i + idxLifetime];

                    if (rectItems[i + idxLife] <= 0f) {
                        if(rectData.size > rectSize){
                            System.arraycopy(rectItems, rectData.size - rectSize, rectItems, i, rectSize);
                        }
                        rectData.size -= rectSize;
                        i -= rectSize;
                    }
                }
            });

            Events.run(Trigger.draw, () -> prepared = false);
        }

        boolean hasVisible() {
            if (prepared) return rectUniformA.size > 0;
            prepared = true;
            rectUniformA.clear();
            rectUniformB.clear();
            if (!hasAny() || Core.camera == null) return false;

            float screenW = Core.graphics.getWidth(), screenH = Core.graphics.getHeight();
            float camWidth = Math.max(Core.camera.width, 0.0001f);
            float camHeight = Math.max(Core.camera.height, 0.0001f);
            float camLeft = Core.camera.position.x - camWidth / 2f;
            float camBottom = Core.camera.position.y - camHeight / 2f;
            float worldToScreenX = screenW / camWidth, worldToScreenY = screenH / camHeight;
            minX = screenW;
            minY = screenH;
            maxX = maxY = 0f;
            var rectItems = rectData.items;
            for (int offset = 0; offset < rectData.size; offset += rectSize) {
                float life = Mathf.clamp(rectItems[offset + idxLife]);
                float worldLen = rectItems[offset + idxLength];
                float worldWid = rectItems[offset + idxWidth];
                float localStrength = rectItems[offset + idxStrength] * life;

                if (worldLen <= minSize || worldWid <= minSize || localStrength <= minStrength) continue;

                float sx = (rectItems[offset + idxX] - camLeft) * worldToScreenX;
                float sy = (rectItems[offset + idxY] - camBottom) * worldToScreenY;
                float halfLen = worldLen * worldToScreenX * 0.5f;
                float halfWid = worldWid * worldToScreenY * 0.5f;
                if (halfLen <= 0.0001f || halfWid <= 0.0001f) continue;

                float rad = rectItems[offset + idxRotation] * Mathf.degRad;
                float cos = Mathf.cos(rad), sin = Mathf.sin(rad);
                float boundX = Math.abs(cos) * halfLen + Math.abs(sin) * halfWid;
                float boundY = Math.abs(sin) * halfLen + Math.abs(cos) * halfWid;
                if (sx + boundX < 0f || sx - boundX > screenW || sy + boundY < 0f || sy - boundY > screenH) continue;

                minX = Math.min(minX, sx - boundX);
                minY = Math.min(minY, sy - boundY);
                maxX = Math.max(maxX, sx + boundX);
                maxY = Math.max(maxY, sy + boundY);
                rectUniformA.add(sx, sy, halfLen, halfWid);
                rectUniformB.add(cos, sin, localStrength, 0f);
            }
            return rectUniformA.size > 0;
        }

        @Override
        public void apply() {
            int rectPacked = hasVisible() ? rectUniformA.size / 4 : 0;
            setUniformi("u_rect_count", rectPacked);
            if(rectPacked <= 0) return;
            setUniformf("u_screen", Core.graphics.getWidth(), Core.graphics.getHeight());
            setUniformf("u_bounds", minX, minY, maxX, maxY);

            if(rectAUniformLoc == Integer.MIN_VALUE){
                rectAUniformLoc = getUniformLocation("u_rectsA");
                if(rectAUniformLoc < 0){
                    rectAUniformLoc = getUniformLocation("u_rectsA[0]");
                }
            }

            if(rectBUniformLoc == Integer.MIN_VALUE){
                rectBUniformLoc = getUniformLocation("u_rectsB");
                if(rectBUniformLoc < 0){
                    rectBUniformLoc = getUniformLocation("u_rectsB[0]");
                }
            }

            if(rectAUniformLoc >= 0 && rectBUniformLoc >= 0){
                setUniform4fv(rectAUniformLoc, rectUniformA.items, 0, rectUniformA.size);
                setUniform4fv(rectBUniformLoc, rectUniformB.items, 0, rectUniformB.size);
            }else{
                setUniformi("u_rect_count", 0);
            }
        }

        public void addRect(float x, float y, float length, float width, float rotation, float lifetime){
            addRect(x, y, length, width, rotation, lifetime, strength);
        }

        public void addRect(float x, float y, float length, float width, float rotation, float lifetime, float strength){
            prepared = false;
            float safeLength = Math.max(length, minSize);
            float safeWidth = Math.max(width, minSize);
            float safeLifetime = Math.max(lifetime, 1f);
            float safeStrength = Math.max(strength, 0f);

            if(rectData.size / rectSize >= rectMax){
                var items = rectData.items;
                int offset = (replaceCursor++ % rectMax) * rectSize;
                items[offset + idxX] = x;
                items[offset + idxY] = y;
                items[offset + idxLength] = safeLength;
                items[offset + idxWidth] = safeWidth;
                items[offset + idxRotation] = rotation;
                items[offset + idxLife] = 1f;
                items[offset + idxLifetime] = safeLifetime;
                items[offset + idxStrength] = safeStrength;
            }else{
                rectData.add(x, y, safeLength, safeWidth);
                rectData.add(rotation, 1f, safeLifetime, safeStrength);
            }
        }

        public void clear(){
            prepared = false;
            rectData.size = 0;
            replaceCursor = 0;
        }

        public boolean hasAny(){
            return rectData.size > 0;
        }

    }

    static final int maxHoles = 512;
    public static int MaxCont = 4;
    public static HoleShader holeShader;
    private static int holeLimit = maxHoles;

    public static void createHoleShader(){
        createHoleShader(MaxCont * 2);
    }

    static void createHoleShader(int count) {
        int nextMaxCont = Math.min(Mathf.nextPowerOfTwo(count), holeLimit);
        while (nextMaxCont > MaxCont) {
            HoleShader nextShader;
            try {
                nextShader = new HoleShader(nextMaxCont);
            } catch (RuntimeException error) {
                // 显卡放不下时，退回较小的容量，后续帧不再重试。
                holeLimit = nextMaxCont / 2;
                nextMaxCont = holeLimit;
                Log.err("Failed to load black hole shader.", error);
                continue;
            }
            if (holeShader != null) holeShader.dispose();
            holeShader = nextShader;
            MaxCont = nextMaxCont;
        }
    }

    public static class HoleShader extends Shader{
        public int count;
        public float[] blackHoles;
        public float[] blackHoleStrengths;

        public HoleShader(int limit) {
            super(files.internal("shaders/screenspace.vert").readString(),
                    "#define MAX_COUNT " + limit + "\n" + tree.get("shaders/TearingSpace.frag").readString());
        }

        @Override
        public void apply(){
            setUniformf("u_campos", Core.camera.position.x - Core.camera.width / 2f, Core.camera.position.y - Core.camera.height / 2f);
            setUniformf("u_resolution", Core.camera.width, Core.camera.height);
            setUniformi("u_blackholecount", count);
            setUniform4fv("u_blackholes", blackHoles, 0, count * 4);
            // 四个强度合用一个 vec4，最后一组补齐。
            setUniform4fv("u_blackholeStrengths", blackHoleStrengths, 0, (count + 3) / 4 * 4);
        }
    }

    public static class WarpStormShader extends Shader {
        public float time, phase, windX, windY, opacity;

        public WarpStormShader() {
            super(tree.get("shaders/warpStorm.vert"), tree.get("shaders/warpStorm.frag"));
        }

        @Override
        public void apply() {
            setUniformf("u_phase", phase);
            setUniformf("u_time", time);
            setUniformf("u_wind", windX, windY);
            setUniformf("u_opacity", opacity);
        }
    }
}

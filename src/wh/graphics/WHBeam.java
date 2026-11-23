package wh.graphics;

import arc.graphics.Blending;
import arc.graphics.Color;
import arc.graphics.Gl;
import arc.graphics.Mesh;
import arc.graphics.VertexAttribute;
import arc.graphics.g2d.Draw;
import arc.math.Mat;
import arc.math.Mathf;
import arc.struct.IntMap;
import arc.struct.Seq;
import arc.util.Time;
import arc.util.pooling.Pool;
import arc.util.pooling.Pools;

public class WHBeam {
    private static final Pool<DrawRequest> requests = Pools.get(DrawRequest.class, DrawRequest::new);
    private static final Pool<LayerBatch> batches = Pools.get(LayerBatch.class, LayerBatch::new);
    private static final IntMap<LayerBatch> layers = new IntMap<>();
    private static final int maxBeams = 256, maxSegments = 42, vertexSize = 14;
    private static final int maxLaserSegments = 72;
    private static final float laserSampleStep = 4.25f;
    private static final int maxVertices = maxBeams * (maxSegments + 1) * 2;
    private static final float[] vertices = new float[maxVertices * vertexSize];
    private static final short[] indices = new short[maxBeams * maxSegments * 6];
    private static final Mat projection = new Mat();
    private static Mesh mesh;
    private static int vertexCount, indexCount;

    public final Color color, hotColor;
    /**
     * Full width and maximum length in world units. Zero uses the dimensions passed to draw.
     */
    public float width, length;
    /**
     * Length of the overlay's pointed end past the beam body, in world units.
     */
    public float tipLength;
    /**
     * Strength of the traveling peaks on each edge; zero removes those peaks.
     */
    public float leftAmplitude = 0.45f, rightAmplitude = 0.55f;
    public int leftSeed = 71, rightSeed = 23;
    public float opacity = 0.85f, bloom = 0.3f;

    public WHBeam(Color color, Color hotColor) {
        this.color = color.cpy();
        this.hotColor = hotColor.cpy();
    }

    /**
     * Draws a laser. A positive coreWidth leaves room for an existing bright center.
     */
    public void drawLaser(float x, float y, float rotation, float realLength, float baseWidth, float coreWidth,
                          float fade, boolean blocked, int seed) {
        draw(x, y, rotation, realLength, baseWidth, coreWidth, fade, blocked, false, seed);
    }

    /**
     * Draws a continuous flame up to realLength. Pass blocked for a tip shortened by a hit.
     */
    public void drawFlame(float x, float y, float rotation, float realLength, float baseWidth, float fade,
                          boolean blocked, int seed) {
        draw(x, y, rotation, realLength, baseWidth, 0f, fade, blocked, true, seed);
    }

    private void draw(float x, float y, float rotation, float realLength, float baseWidth, float coreWidth,
                      float fade, boolean blocked, boolean flame, int id) {
        fade = Mathf.clamp(fade);
        float shownLength = length > 0f ? Math.min(length, realLength) : realLength;
        float fullWidth = width > 0f ? width : baseWidth;
        float halfWidth = fullWidth * fade * 0.5f;
        float alpha = Mathf.clamp(fade * opacity);
        if (WHShaders.beam == null || shownLength <= 0.001f || halfWidth <= 0.001f || alpha <= 0.001f) return;

        float left = Math.max(0f, leftAmplitude), right = Math.max(0f, rightAmplitude);
        // Cover the full mantle when a crest reaches its maximum height.
        float radiusScale = coreWidth > 0f ? 1.50f + 1.45f * Math.min(Math.max(left / 0.45f, right / 0.55f), 1.6f) :
                1.8f + 2.6f * Math.max(left, right);
        float bounds = radiusScale * halfWidth;
        float cos = Mathf.cosDeg(rotation), sin = Mathf.sinDeg(rotation);
        float endX = x + cos * shownLength, endY = y + sin * shownLength;
        float extension = !flame && coreWidth > 0f && !blocked ? Mathf.clamp(tipLength, 0f, shownLength * 0.36f) * fade : 0f;
        if (!WHEffectBloom.visible(x, y, endX + cos * extension, endY + sin * extension, bounds)) return;

        DrawRequest request = requests.obtain();
        request.references = 1;
        request.color.set(color).clamp().mulA(alpha);
        request.hotColor.set(hotColor).clamp().mulA(alpha);
        request.x = x;
        request.y = y;
        request.endX = endX;
        request.endY = endY;
        request.sideX = -sin * bounds;
        request.sideY = cos * bounds;
        // An overlay's texture is measured from the muzzle in fixed world units.
        request.sampleLength = flame ? Math.min(shownLength, 153f) : coreWidth > 0f ? shownLength * 0.8f :
                shownLength * laserSampleStep / Math.max(Math.max(laserSampleStep, fullWidth * 0.25f), shownLength / maxLaserSegments);
        request.tipLength = extension * (request.sampleLength / shownLength);
        request.radiusScale = radiusScale;
        request.core = coreWidth * fade * 0.5f / halfWidth;
        request.left = left;
        request.right = right;
        request.seedLeft = seed(leftSeed, id);
        request.seedRight = seed(rightSeed, id);
        request.blocked = blocked && shownLength == realLength;
        request.flame = flame;
        WHEffectBloom.beam(request, bloom);

        float z = Draw.z();
        float beamZ = z + 0.0001f;
        int key = Float.floatToIntBits(beamZ);
        LayerBatch batch = layers.get(key);
        if (batch != null) {
            batch.beams.add(request);
            return;
        }
        batch = batches.obtain();
        batch.key = key;
        batch.beams.add(request);
        layers.put(key, batch);
        try {
            Draw.draw(beamZ, batch);
        } finally {
            Draw.z(z);
        }
    }

    private static float seed(int seed, int id) {
        int bits = (seed * 0x9e3779b9) ^ (id * 0x85ebca6b);
        return ((bits ^ (bits >>> 16)) & 1023) / 1024f;
    }

    static void render(Seq<DrawRequest> beams, boolean bloom) {
        if (beams.isEmpty() || WHShaders.beam == null) return;
        Draw.flush();
        if (mesh == null) {
            mesh = new Mesh(false, maxVertices, indices.length, VertexAttribute.position,
                    new VertexAttribute(2, "a_beam"), new VertexAttribute(4, "a_shape"),
                    new VertexAttribute(4, "a_wave"), VertexAttribute.color,
                    new VertexAttribute(4, Gl.unsignedByte, true, "a_hot"));
        }

        WHShaders.BeamShader shader = WHShaders.beam;
        shader.bind();
        shader.setUniformMatrix4("u_projTrans", projection.set(Draw.proj()).mul(Draw.trans()));
        shader.setUniformf("u_time", Time.time / 60f);
        Blending.normal.apply();
        vertexCount = indexCount = 0;
        try {
            for (int i = 0; i < beams.size; i++) {
                DrawRequest b = beams.get(i);
                float strength = bloom ? b.bloom : 1f;
                float cool = Color.toFloatBits(b.color.r, b.color.g, b.color.b, b.color.a * strength);
                float hot = Color.toFloatBits(b.hotColor.r, b.hotColor.g, b.hotColor.b, b.hotColor.a * strength);
                float sampleStep = Math.max(laserSampleStep, b.sampleLength / maxLaserSegments);
                int segments = b.flame ? Mathf.clamp(Mathf.ceil(b.sampleLength / 4.3f), 6, maxSegments) :
                        Math.min(Mathf.ceil(b.sampleLength / sampleStep), maxLaserSegments);
                int sections = b.tipLength > 0f ? segments + 1 : segments;
                if (vertexCount + (sections + 1) * 2 * vertexSize > vertices.length ||
                        indexCount + sections * 6 > indices.length) flush(shader);
                for (int section = 0; section <= sections; section++) {
                    // The laser draws through the last full segment and clips exactly at its tip in the shader.
                    float progress = b.flame ? (float) section / segments : section * sampleStep / b.sampleLength;
                    if (b.tipLength > 0f && section >= segments) {
                        progress = section == segments ? 1f : 1f + b.tipLength / b.sampleLength;
                    }
                    float x = Mathf.lerp(b.x, b.endX, progress), y = Mathf.lerp(b.y, b.endY, progress);
                    int index = vertexCount / vertexSize;
                    vertex(b, x - b.sideX, y - b.sideY, progress, -b.radiusScale, cool, hot);
                    vertex(b, x + b.sideX, y + b.sideY, progress, b.radiusScale, cool, hot);
                    if (section == 0) continue;
                    indices[indexCount++] = (short) (index - 2);
                    indices[indexCount++] = (short) index;
                    indices[indexCount++] = (short) (index + 1);
                    indices[indexCount++] = (short) (index - 2);
                    indices[indexCount++] = (short) (index + 1);
                    indices[indexCount++] = (short) (index - 1);
                }
            }
            if (vertexCount != 0) flush(shader);
        } finally {
            Draw.getBlend().apply();
        }
    }

    private static void vertex(DrawRequest b, float x, float y, float progress, float side, float color, float hot) {
        vertices[vertexCount++] = x;
        vertices[vertexCount++] = y;
        vertices[vertexCount++] = progress * b.sampleLength;
        vertices[vertexCount++] = side;
        vertices[vertexCount++] = b.sampleLength;
        vertices[vertexCount++] = b.core;
        vertices[vertexCount++] = b.flame ? 1f : -b.tipLength;
        vertices[vertexCount++] = b.blocked ? 1f : 0f;
        vertices[vertexCount++] = b.left;
        vertices[vertexCount++] = b.right;
        vertices[vertexCount++] = b.seedLeft;
        vertices[vertexCount++] = b.seedRight;
        vertices[vertexCount++] = color;
        vertices[vertexCount++] = hot;
    }

    private static void flush(WHShaders.BeamShader shader) {
        mesh.setVertices(vertices, 0, vertexCount);
        mesh.setIndices(indices, 0, indexCount);
        mesh.render(shader, Gl.triangles, 0, indexCount);
        vertexCount = indexCount = 0;
    }

    static void dispose() {
        if (mesh != null) {
            mesh.dispose();
            mesh = null;
        }
    }

    static class DrawRequest {
        final Color color = new Color(), hotColor = new Color();
        int references;
        float x, y, endX, endY, sideX, sideY, sampleLength, tipLength, radiusScale, core, bloom;
        float left, right, seedLeft, seedRight;
        boolean blocked, flame;

        void release() {
            if (--references == 0) requests.free(this);
        }
    }

    private static class LayerBatch implements Runnable {
        final Seq<DrawRequest> beams = new Seq<>();
        int key;

        @Override
        public void run() {
            layers.remove(key);
            try {
                render(beams, false);
            } finally {
                for (int i = 0; i < beams.size; i++) beams.get(i).release();
                beams.clear();
                batches.free(this);
            }
        }
    }
}

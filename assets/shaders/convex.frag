#define MAX_UV_SHIFT 0.10
#define MAX_LENSES 64

varying vec2 v_texCoords;

uniform sampler2D u_texture;
uniform vec2 u_screen;
uniform vec4 u_bounds;
uniform vec4 u_lenses[MAX_LENSES]; // xy=center(px), z=radius(px), w=strength
uniform int u_lens_count;

void main() {
    vec2 uv = v_texCoords;
    vec2 fragPx = uv * u_screen;
    if (fragPx.x < u_bounds.x || fragPx.y < u_bounds.y || fragPx.x > u_bounds.z || fragPx.y > u_bounds.w) {
        gl_FragColor = texture2D(u_texture, uv);
        return;
    }
    vec2 delta = vec2(0.0);

    for (int i = 0; i < MAX_LENSES; i++) {
        if (i >= u_lens_count) break;

        vec4 lens = u_lenses[i];
        float radius = lens.z;
        float strength = lens.w;

        vec2 d = fragPx - lens.xy;
        if (max(abs(d.x), abs(d.y)) >= radius) continue;

        // 先缩到单位圆，避免安卓 mediump 对大像素坐标求平方时溢出。
        float norm = length(d / radius);
        if (norm >= 1.0) continue;
        float core = 1.0 - norm;
        float ring = 1.0 - smoothstep(0.0, 0.35, abs(norm - 0.62));
        float amp = core * 0.28 + ring * 1.35;

        vec2 dir = d / max(norm * radius, 0.0001);
        float shift = strength * radius * 0.04 * amp;
        delta -= dir * shift;
    }

    delta = clamp(delta / u_screen, vec2(-MAX_UV_SHIFT), vec2(MAX_UV_SHIFT));
    vec2 sampleUv = clamp(uv + delta, 0.0, 1.0);
    gl_FragColor = texture2D(u_texture, sampleUv);
}

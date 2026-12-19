#define MAX_UV_SHIFT 0.10
#define MAX_RECTS 64

varying vec2 v_texCoords;

uniform sampler2D u_texture;
uniform vec2 u_screen;
uniform vec4 u_bounds;
uniform vec4 u_rectsA[MAX_RECTS]; // xy=center(px), z=halfLength(px), w=halfWidth(px)
uniform vec4 u_rectsB[MAX_RECTS]; // x=cos(angle), y=sin(angle), z=strength, w=unused
uniform int u_rect_count;

void main() {
    vec2 uv = v_texCoords;
    vec2 fragPx = uv * u_screen;
    if (fragPx.x < u_bounds.x || fragPx.y < u_bounds.y || fragPx.x > u_bounds.z || fragPx.y > u_bounds.w) {
        gl_FragColor = texture2D(u_texture, uv);
        return;
    }
    vec2 delta = vec2(0.0);

    for (int i = 0; i < MAX_RECTS; i++) {
        if (i >= u_rect_count) break;

        vec4 a = u_rectsA[i];
        vec4 b = u_rectsB[i];

        float halfLen = a.z;
        float halfWid = a.w;
        float strength = b.z;

        vec2 d = fragPx - a.xy;
        float cosv = b.x;
        float sinv = b.y;

        float localY = dot(d, vec2(-sinv, cosv));
        float ay = abs(localY);
        if (ay >= halfWid) continue;
        float localX = dot(d, b.xy);
        if (abs(localX) >= halfLen) continue;

        float tx = 0.5 + 0.5 * (localX / halfLen);
        float ny = ay / halfWid;

        // Keep strong on most of the beam, then fade near tip.
        float along = 1.0 - smoothstep(0.82, 1.0, tx);
        // Side profile: center weak -> side stronger -> outer edge soft fade.
        float side = smoothstep(0.18, 0.70, ny) * (1.0 - smoothstep(0.82, 1.0, ny));
        float sideSign = localY >= 0.0 ? 1.0 : -1.0;
        float amp = along * max(side, 0.0);

        // uv+delta samples from delta direction; visual movement is opposite.
        vec2 perp = vec2(-sinv, cosv);
        float shift = strength * halfWid * 0.105 * amp;
        delta -= perp * (shift * sideSign);
    }

    delta = clamp(delta / u_screen, vec2(-MAX_UV_SHIFT), vec2(MAX_UV_SHIFT));
    vec2 sampleUv = clamp(uv + delta, 0.0, 1.0);
    gl_FragColor = texture2D(u_texture, sampleUv);
}

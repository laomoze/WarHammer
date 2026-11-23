#define HIGHP
varying vec4 v_color;
varying vec2 v_worldCoords;
uniform vec4 u_trace[6];
uniform vec2 u_origin;
uniform vec2 u_axis;
uniform vec2 u_noiseOffset;
uniform float u_time;
uniform vec3 u_colors[5];

float hash(vec2 p) {
    vec3 q = fract(vec3(p.xyx) * 0.1031);
    q += dot(q, q.yzx + 19.19);
    return fract((q.x + q.y) * q.z);
}

float noise(vec2 p) {
    vec2 c = floor(p), f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    c = mod(c, vec2(36.0, 24.0));
    vec2 d = mod(c + 1.0, vec2(36.0, 24.0));
    return mix(mix(hash(c), hash(vec2(d.x, c.y)), f.x),
               mix(hash(vec2(c.x, d.y)), hash(d), f.x), f.y);
}

void main() {
    vec2 p = v_worldCoords * 2.0;
    vec2 local = p - u_origin;
    vec2 side = vec2(-u_axis.y, u_axis.x);
    vec2 flow = vec2(dot(local, u_axis), dot(local, side));
    float shear = smoothstep(18.0, 220.0, abs(flow.x));
    float n = noise(flow * vec2(0.036, 0.19) - u_time * vec2(13.2, 0.4) + u_noiseOffset);
    float m = noise(flow * vec2(0.072, 0.43) - u_time * vec2(26.4, -0.6) + n * 0.55 + u_noiseOffset);
    float rough = 0.30 + 0.70 * shear;
    float left = 0.94 + (n - 0.5) * 0.85 * rough;
    float right = 0.80 + (m - 0.5) * 0.95 * rough;
    float drift = (n - m) * 4.0 * rough;
    float body = 0.0, core = 0.0;
    for (int i = 0; i < 5; i++) {
        vec4 a = u_trace[i], b = u_trace[i + 1];
        vec2 delta = b.xy - a.xy;
        float span = dot(delta, u_axis);
        if (abs(span) < 0.001) continue;
        // Sample the ribbon across its path; radial distance to a segment would create a capsule.
        float h = dot(p - a.xy, u_axis) / span;
        if (h < 0.0 || h > 1.0) continue;
        float along = (float(i) + h) * 0.2;
        float tip = clamp((1.0 - along) / (0.23 + 0.12 * n), 0.0, 1.0);
        vec4 s = mix(a, b, h);
        float offset = (dot(p - s.xy, side) + drift * (0.35 + 0.65 * tip)) / max(0.1, s.z);
        float edge = offset > 0.0 ? left * tip : right * tip * (0.70 + 0.30 * tip);
        float value = (1.0 - smoothstep(0.45, 1.0, abs(offset) / max(0.025, edge))) * s.w * smoothstep(0.0, 0.46, tip);
        body = max(body, value);
        float ribbon = abs(offset - (0.12 + (m - 0.5) * 0.40) * tip);
        core = max(core, value * (1.0 - smoothstep(0.10, 0.52, ribbon)));
    }
    float density = body * mix(0.97, 0.74 + n * 0.22 + m * 0.16, shear);
    float alpha = (0.63 * smoothstep(0.05, 0.58, density) + 0.35 * density) * v_color.a;
    float tongue = smoothstep(0.24, 0.79, m + 0.20 * n);
    float heat = (core * (0.36 + 0.18 * tongue) + body * 0.29) * (1.0 - 0.54 * shear);
    vec3 rgb = mix(u_colors[0], u_colors[1], smoothstep(0.090, 0.125, heat));
    rgb = mix(rgb, u_colors[2], smoothstep(0.169, 0.207, heat));
    rgb = mix(rgb, u_colors[3], smoothstep(0.268, 0.304, heat));
    rgb = mix(rgb, u_colors[4], smoothstep(0.53, 0.67, heat));
    gl_FragColor = vec4(rgb, alpha);
}

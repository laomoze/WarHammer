#define HIGHP

uniform vec2 u_wind;
uniform float u_phase;
uniform float u_time;
uniform float u_opacity;
varying vec2 v_world;

float fieldHash(vec2 cell) {
    float h = mod(dot(mod(cell, 251.0), vec2(73.0, 139.0)), 251.0);
    return mod(h * h + 17.0 * h, 251.0) / 250.0;
}

float fieldNoise(vec2 p) {
    vec2 cell = floor(p), blend = fract(p);
    blend = blend * blend * (3.0 - 2.0 * blend);
    float a = mix(fieldHash(cell), fieldHash(cell + vec2(1.0, 0.0)), blend.x);
    float b = mix(fieldHash(cell + vec2(0.0, 1.0)), fieldHash(cell + 1.0), blend.x);
    return mix(a, b, blend.y);
}

// Two noise channels from the same four corners, for the oil-like domain warp.
vec2 oilNoise(vec2 p) {
    vec2 cell = floor(p), f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    vec4 x = cell.x + vec4(0.0, 1.0, 0.0, 1.0);
    vec4 y = cell.y + vec4(0.0, 0.0, 1.0, 1.0);
    vec4 h = fract(x * 0.1031 + y * 0.11369);
    h *= h + 33.33;
    vec4 a = fract(h * (h + 0.27));
    vec4 b = fract(h * (h + 4.73));
    vec2 lo = mix(vec2(a.x, b.x), vec2(a.y, b.y), f.x);
    vec2 hi = mix(vec2(a.z, b.z), vec2(a.w, b.w), f.x);
    return mix(lo, hi, f.y);
}

void main() {
    // World coordinates keep the storm anchored when the camera moves or zooms.
    vec2 p = v_world / 245.0 - u_wind;
    float drift = fieldNoise(p * 0.73 + vec2(17.0, -u_phase * 0.12));
    vec2 folded = p + (drift - 0.5) * vec2(1.85, -1.15);
    float mass = fieldNoise(vec2(folded.x + folded.y * 0.38, folded.y * 1.73));
    float density = smoothstep(0.24, 0.85, mass * 0.83 + drift * 0.17);

    // Bend the fog slowly in world space, then move light along its folds.
    const mat2 turn = mat2(0.94, -0.342, 0.342, 0.94);
    vec2 flow = p * 2.85;
    vec2 broad = oilNoise(flow * 0.61 + vec2(2.53, 4.8 + u_phase * 0.50));
    vec2 bend = turn * (flow + (broad - 0.5) * 2.7);
    vec2 folds = oilNoise(bend * vec2(0.54, 1.12) + vec2(7.2 - u_phase * 0.58, 2.34));
    vec2 stream = bend + (folds - 0.5) * vec2(1.38, 1.87);
    vec2 body = oilNoise(stream * vec2(0.63, 1.35) + vec2(4.15, 9.7));
    // body.x is constant along a fold. Use it across the flow so highlights
    // stretch around the bends and travel along the fold instead of crossing it.
    vec2 current = oilNoise(vec2(stream.x * 1.65 - u_time * 0.54, body.x * 4.2) + vec2(8.4, 5.2));

    float storm = smoothstep(0.02, 0.69, density);
    float clouds = smoothstep(0.23, 0.83, body.x * 0.81 + broad.y * 0.19);
    float ridge = 1.0 - smoothstep(0.025, 0.19, abs(body.x - 0.63));
    float breaks = smoothstep(0.24, 0.71, folds.y * 0.6 + body.y * 0.4);
    float streaks = smoothstep(0.26, 0.77, current.x * 0.82 + current.y * 0.18);
    float glow = ridge * breaks * (0.20 + streaks * 0.80);
    float warm = smoothstep(0.36, 0.76, broad.y * 0.73 + body.y * 0.27);

    vec3 shadow = vec3(0.059, 0.035, 0.102);
    vec3 fog = mix(vec3(0.21, 0.125, 0.46), vec3(0.40, 0.115, 0.34), warm);
    vec3 light = mix(vec3(0.62, 0.62, 0.91), vec3(0.84, 0.52, 0.76), warm);
    vec3 color = mix(shadow, fog, clouds * (0.74 + streaks * 0.26));
    color = mix(color, light, glow);
    float alpha = (0.15 + clouds * 0.32 + glow * 0.40) * storm * u_opacity;
    gl_FragColor = vec4(color, alpha);
}

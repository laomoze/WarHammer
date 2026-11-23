#define HIGHP
attribute vec2 a_position;
attribute vec2 a_beam;
attribute vec4 a_shape;
attribute vec4 a_wave;
attribute vec4 a_color;
attribute vec4 a_hot;
uniform mat4 u_projTrans;
uniform float u_time;
varying vec3 v_beam;
varying vec3 v_ends;
varying vec4 v_profile;
varying vec4 v_ribbons;
varying vec4 v_light;
varying vec4 v_color;
varying vec4 v_hot;

float hash(float cell, float seed) {
    float value = fract(mod(cell, 1024.0) * 0.1031 + seed);
    value *= value + 33.33;
    return fract(value * (value + value));
}

float ease(float value) {
    return smoothstep(0.0, 1.0, value);
}

float field(float x, float seed) {
    float cell = floor(x);
    return mix(hash(cell, seed), hash(cell + 1.0, seed), ease(fract(x)));
}

float crests(float x, float seed) {
    float cell = floor(x);
    float crest = 0.0;
    for (int j = -1; j <= 0; j++) {
        float i = cell + float(j);
        float height = hash(i, seed), offset = hash(i, seed + 0.219);
        float phase = (x - i - 0.68 * offset) / (0.34 + 0.76 * height);
        float peak = 0.15 + 0.36 * offset;
        crest = max(crest, max(0.0, min(phase / peak, (1.0 - phase) / (1.0 - peak))) * height * height);
    }
    return crest;
}

void main() {
    bool flame = a_shape.z > 0.5;
    float length = a_shape.x, x = a_beam.x;
    float remaining = length - x;
    float leftSeed = a_wave.z, rightSeed = a_wave.w;
    float left = a_wave.x / 0.45, right = a_wave.y / 0.55;
    float center, edgeLeft, edgeRight, taper, coreWidth, coreAlpha;
    vec2 ribbonOffset, ribbonWidth, ribbonAlpha;
    if (flame) {
        float progress = x / length;
        float tip = mix(ease(remaining / 24.0), 1.0, a_shape.w);
        float upper = field(x / 17.0 - u_time * 6.2 + 0.7 * field(x / 42.0 - u_time * 1.7, leftSeed + 0.126), leftSeed);
        float lower = field(x / 22.0 - u_time * 4.15, rightSeed);
        float peakLeft = crests(x / 22.0 - u_time * 5.9 + upper * 0.47, leftSeed + 0.357);
        float peakRight = crests(x / 19.0 - u_time * 7.4 - lower * 0.41, rightSeed + 0.469);
        float mantle = 0.95 * (0.39 + 0.85 * ease(x / 24.0)) * (1.0 - 0.63 * progress) * tip;
        float motion = ease(x / 12.0) * mix(1.0, ease(remaining / 17.0), a_shape.w);
        edgeLeft = mantle * mix(0.68, 0.36 + 0.60 * upper + 1.16 * peakLeft * left, motion);
        edgeRight = mantle * mix(0.68, 0.38 + 0.52 * lower + 1.42 * peakRight * right, motion);
        center = (upper - lower) * 0.152 * motion * (1.0 - 0.53 * progress) * tip;
        taper = tip * (1.0 - 0.40 * progress);
        ribbonOffset = vec2(edgeLeft, edgeRight) * (0.23 + 0.35 * vec2(upper, lower));
        ribbonWidth = 0.95 * (0.043 + 0.14 * vec2(upper, lower)) * tip;
        ribbonAlpha = motion * (1.0 - 0.72 * progress) * (0.22 + 0.67 * vec2(ease((upper - 0.26) / 0.67), ease((lower - 0.26) / 0.67)));
        coreWidth = 0.95 * mix(0.12, 0.084 + 0.14 * upper, motion) * tip;
        coreAlpha = (1.0 - ease(progress / 0.72)) * mix(0.86, 0.68 + 0.31 * lower, motion);
    } else if (a_shape.y > 0.0) {
        // Keep crests and hot streaks aligned as they travel down the beam.
        float advection = x - 192.0 * u_time;
        float roll = field(advection / 28.0, leftSeed + 0.126);
        float kick = field((advection + 9.0) / 25.0, rightSeed);
        float peakLeft = crests(advection / 20.0 + roll * 0.34, leftSeed + 0.357);
        float peakRight = crests((advection + 13.0) / 20.0 - kick * 0.29, rightSeed + 0.469);
        float motion = ease(x / 14.0);
        float width = 0.85 + 0.21 * motion;
        // Vary height only: crests and streaks still share the same forward phase.
        float swellLeft = 0.74 + 0.51 * field(advection * 0.022 + u_time * 2.1, leftSeed + 0.521);
        float swellRight = 0.74 + 0.51 * field(advection * 0.024 + u_time * 2.5, rightSeed + 0.372);
        edgeLeft = width * (0.87 + motion * swellLeft * (0.38 * roll + 1.09 * peakLeft * min(left, 1.6)));
        edgeRight = width * (0.86 + motion * swellRight * (0.42 * kick + 1.08 * peakRight * min(right, 1.6)));
        vec2 lick = vec2(field((advection + 4.0) / 11.0 + 2.0 * roll, leftSeed + 0.681),
        field((advection + 17.0) / 13.0 + 1.4 * kick, rightSeed + 0.783));
        ribbonOffset = vec2(edgeLeft, edgeRight) * (0.38 + 0.32 * lick);
        ribbonWidth = 0.06 + 0.11 * lick;
        ribbonAlpha = motion * (0.28 + 0.62 * lick);
        center = 0.0;
        coreWidth = coreAlpha = 0.0;
    taper = - a_shape.z;
    } else {
        float advection = x - 103.0 * u_time;
        float roll = field(advection / 28.0 + 0.85 * field(x / 39.0 - u_time * 2.8, leftSeed + 0.126), leftSeed);
        float kick = field(x / 23.0 - u_time * 6.6, rightSeed);
        float peakLeft = crests(advection / 20.0 + roll * 0.60, leftSeed + 0.357);
        float peakRight = crests((x - 131.0 * u_time) / 16.0 - kick * 0.47, rightSeed + 0.469);
        float mouth = ease(x / 16.0);
        float motion = ease((x - 4.25) / 16.0) * ease((remaining - 4.25) / 18.0);
        float width = 0.49 + 0.38 * mouth;
        center = (roll - kick) * width * 0.23 * motion;
        edgeLeft = width * (0.92 + (0.35 * (roll - 0.5) + 1.25 * peakLeft * left) * motion);
        edgeRight = width * (0.92 + (0.47 * (kick - 0.5) + 1.15 * peakRight * right) * motion);
        float lickLeft = field(advection / 13.0 + 1.15 * roll, leftSeed + 0.681);
        float lickRight = field((x - u_time * 124.0) / 13.0 + 0.85 * kick, rightSeed + 0.783);
        ribbonOffset = vec2(edgeLeft * (0.22 + 0.58 * lickLeft), edgeRight * (0.22 + 0.49 * lickRight));
        ribbonWidth = width * vec2(0.042 + 0.093 * lickLeft, 0.038 + 0.083 * lickRight);
        ribbonAlpha = motion * vec2(0.86 * ease((lickLeft - 0.29) / 0.53),
        0.70 * ease((lickRight - 0.39) / 0.53));
        coreWidth = width * (0.26 + 0.065 * (kick - 0.5) * motion);
        coreAlpha = 0.92 + 0.08 * (roll - 0.5) * motion;
        // Interpolate signed distance so the final mesh segment can be clipped at the exact hit.
        taper = mix(remaining / 18.0, 1.0, a_shape.w);
    }

    v_beam = vec3(a_beam.y, a_shape.y, a_shape.z);
    v_ends = vec3(x / min(length * 0.32, flame ? 6.5 : 5.0), remaining, a_shape.w);
    v_profile = vec4(center, edgeLeft, edgeRight, taper);
    v_ribbons = vec4(ribbonOffset, ribbonWidth);
    v_light = vec4(ribbonAlpha, coreWidth, coreAlpha);
    v_color = vec4(a_color.rgb, a_color.a * (255.0 / 254.0));
    v_hot = vec4(a_hot.rgb, a_hot.a * (255.0 / 254.0));
    gl_Position = u_projTrans * vec4(a_position, 0.0, 1.0);
}

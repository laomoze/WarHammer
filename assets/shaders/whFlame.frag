uniform vec4 u_region;
uniform float u_loopTime;
varying vec4 v_color;
varying vec2 v_texCoords;

const float pixels = 64.0;
const float emberTime = 40.0;
const float turn = 6.2831853;
const vec3 red = vec3(0.67, 0.22, 0.11);
const vec3 orange = vec3(0.93, 0.48, 0.19);
const vec3 yellow = vec3(0.99, 0.81, 0.37);

float random(float n) {
    return fract(n * (0.75487766 + 0.021 * n));
}

float noise(vec2 p, float rows) {
    vec2 cell = floor(p);
    vec2 f = smoothstep(0.0, 1.0, fract(p));
    float a = cell.x * 7.31 + mod(cell.y, rows) * 3.79;
    float b = cell.x * 7.31 + mod(cell.y + 1.0, rows) * 3.79;
    return mix(mix(random(a), random(a + 7.31), f.x),
               mix(random(b), random(b + 7.31), f.x), f.y);
}

void main() {
    vec2 uv = (v_texCoords - u_region.xy) / (u_region.zw - u_region.xy);
    vec2 p = (floor(uv * pixels) + 0.5) / pixels - 0.5;
    p.y = -p.y;
    vec4 fire = vec4(0.0);
    float seed = v_color.r * 31.0;
    bool plasma = v_color.b > 0.5;
    vec3 outer = plasma ? vec3(0.13, 0.40, 0.85) : red;
    vec3 middle = plasma ? vec3(0.17, 0.56, 0.98) : orange;
    vec3 core = plasma ? vec3(0.72, 0.94, 1.0) : yellow;
    // 每格的火根和起燃时刻都错开，连片燃烧时不会整排跳动。
    float time = v_color.g * u_loopTime + random(seed + 7.0) * emberTime;
    p.x -= (random(seed + 1.0) - 0.5) * 0.12;
    p.y -= (random(seed + 2.0) - 0.5) * 0.22;
    float wind = mix(-0.13, 0.13, random(seed + 3.0));

    // 同一片火根往上烧，越高越容易被气流扯开。
    float h = (p.y + 0.28) / 0.60;
    if (h > -0.18 && h < 1.1) {
        float wave = time / emberTime * turn;
        float x = p.x - wind * h * h + 0.052 * h * sin(7.0 * h - wave + seed);
        float flow = noise(vec2(x * 8.0 + seed, h * 3.5 - time / 20.0), 12.0);
        float detail = noise(vec2(x * 17.0 - seed, h * 7.0 - time / 12.0), 20.0);
        float body = 0.84 - x * x * 7.5 - abs(h - 0.20) * (h < 0.20 ? 3.4 : 1.45);
        body += (flow - 0.48) * (0.87 + max(h, 0.0)) + (detail - 0.50) * 0.48;
        float alpha = smoothstep(-0.03, 0.12, body) * (1.0 - smoothstep(0.86, 1.1, h));
        float heat = smoothstep(0.51, 0.98, body) * (1.0 - smoothstep(0.24, 0.65, h));
        vec3 color = mix(outer, middle, smoothstep(0.02, 0.45, body));
        if (plasma) alpha *= smoothstep(-0.06, 0.30, body);
        fire = vec4(mix(color, core, heat), alpha);
    }

    for (int i = 0; i < 5; i++) {
        float n = float(i) * 4.13 + seed + 51.0;
        float tick = time / emberTime + float(i) / 5.0 + random(n) * 0.17;
        float age = fract(tick);
        float key = n + mod(floor(tick), 6.0) * 7.3;
        float x = mix(-0.24, 0.24, random(key + 1.5)) + age * (wind + mix(-0.06, 0.06, random(key + 3.0)));
        float y = mix(-0.12, 0.06, random(key + 4.0)) + age * 0.34;
        vec2 d = abs(p - vec2(x, y));
        float size = mix(0.013, 0.027, random(key + 6.0)) * (1.0 - age * 0.52);
        if (d.x + d.y * 0.56 < size) {
            float alpha = smoothstep(0.0, 0.11, age) * (1.0 - smoothstep(0.67, 1.0, age));
            vec3 color = mix(core, outer, smoothstep(0.0, 0.83, age));
            if (alpha > fire.a) fire = vec4(color, alpha);
        }
    }

    vec2 edge = abs(uv - 0.5);
    fire.a *= v_color.a * (1.0 - smoothstep(0.40, 0.49, max(edge.x, edge.y)));
    gl_FragColor = fire;
}

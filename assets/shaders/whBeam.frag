#define HIGHP
varying vec3 v_beam;
varying vec3 v_ends;
varying vec4 v_profile;
varying vec4 v_ribbons;
varying vec4 v_light;
varying vec4 v_color;
varying vec4 v_hot;

void main() {
    bool flame = v_beam.z > 0.5;
    if (!flame && v_beam.y > 0.0) {
        float tipLength = v_profile.w;
        float remaining = v_ends.y;
        float taper = tipLength > 0.0 ? clamp((remaining + tipLength) / (tipLength + 8.0), 0.0, 1.0) : smoothstep(0.0, 10.0, remaining);
        float y = v_beam.x - v_profile.x * taper;
        bool left = y >= 0.0;
        float offset = abs(y);
        float edge = (left ? v_profile.y : v_profile.z) * taper;
        float coreMask = v_beam.y * (1.0 - smoothstep(0.0, max(1.0, tipLength * 0.40), -remaining));
        if (offset >= edge || abs(v_beam.x) < coreMask) {
            gl_FragColor = vec4(0.0);
            return;
        }
        float side = offset / max(edge, 0.001);
        float heat = 1.0 - smoothstep(0.14, 0.92, side);
        float ribbonOffset = (left ? v_ribbons.x : v_ribbons.y) * taper;
        float ribbonWidth = left ? v_ribbons.z : v_ribbons.w;
        float ribbon = (1.0 - smoothstep(0.02, ribbonWidth, abs(offset - ribbonOffset))) * (left ? v_light.x : v_light.y);
        vec4 color = mix(v_color, v_hot, heat);
        color.rgb = mix(color.rgb, vec3(1.0, 0.975, 0.85), max(0.70 * ribbon * taper, heat * heat * 0.95));
        float mask = mix(1.0, smoothstep(coreMask, coreMask + 0.10, abs(v_beam.x)), smoothstep(0.0, 0.08, coreMask));
        float body = (1.0 - smoothstep(0.61, 1.0, side)) * mask;
        float mouth = smoothstep(1.0, 4.0, v_ends.x);
        gl_FragColor = vec4(color.rgb, color.a * body * mouth * smoothstep(0.0, 0.31, taper));
        return;
    }
    float taper = flame ? v_profile.w : smoothstep(0.0, 1.0, v_profile.w);
    float startWidth = clamp(v_ends.x, 0.0, 1.0);
    float contact = v_ends.z * (1.0 - smoothstep(2.0, 12.0, v_ends.y));
    float end = clamp(v_ends.y / 7.5, 0.0, 1.0);
    float stopWidth = mix(end * end, end, smoothstep(-0.18, 0.16, v_beam.x));
    float widthScale = startWidth * (flame ? 1.0 : mix(0.28, 1.0, taper));
    widthScale *= mix(1.0, stopWidth, v_ends.z);
    taper *= smoothstep(0.0, 0.26, v_ends.x) * mix(1.0, smoothstep(0.0, 0.42, end), v_ends.z);
    widthScale = max(widthScale, 0.001);
    float y = (v_beam.x - v_profile.x) / widthScale;
    bool left = y >= 0.0;
    float offset = abs(y);
    float edge = left ? v_profile.y : v_profile.z;
    float side = offset / max(edge, 0.001);
    float outer = flame ? 1.23 : 1.19;
    if (side >= outer || taper <= 0.0) {
        gl_FragColor = vec4(0.0);
        return;
    }

    float middle = flame ? 0.58 : 0.48;
    float shoulder = flame ? 1.0 : 0.89;
    float heat = mix(1.0, flame ? 0.38 : 0.43, clamp(side / middle, 0.0, 1.0));
    heat *= 1.0 - clamp((side - middle) / (shoulder - middle), 0.0, 1.0);
    vec4 mantle = mix(v_color, v_hot, heat);
    float coverage = mix(0.93, flame ? 0.87 : 0.84, clamp(side / middle, 0.0, 1.0));
    coverage = mix(coverage, 0.52, clamp((side - middle) / (shoulder - middle), 0.0, 1.0));
    float alpha = mantle.a * taper * coverage * (1.0 - clamp((side - shoulder) / (outer - shoulder), 0.0, 1.0));
    vec3 rgb = mantle.rgb * alpha;

    vec3 white = flame ? vec3(0.91, 0.96, 1.0) : vec3(1.0, 0.995, 0.94);
    float ribbonOffset = left ? v_ribbons.x : v_ribbons.y;
    float ribbonWidth = left ? v_ribbons.z : v_ribbons.w;
    float ribbon = 1.0 - smoothstep(ribbonWidth * 0.45, max(ribbonWidth, 0.001), abs(offset - ribbonOffset));
    float stream = left ? v_light.x : v_light.y;
    float streamAlpha = v_hot.a * taper * stream * ribbon;
    vec3 streamColor = flame ? mix(v_hot.rgb, white, smoothstep(0.25, 0.60, stream)) : (left ? v_hot.rgb : white);
    rgb = mix(rgb, streamColor, streamAlpha);
    alpha += (1.0 - alpha) * streamAlpha;

    float core = max(v_light.z, 0.14 * contact);
    float bright = (1.0 - smoothstep(core * 0.66, max(core, 0.001), offset)) * max(v_light.w, 0.92 * contact) * taper * v_hot.a;
    rgb = mix(rgb, white, bright);
    alpha += (1.0 - alpha) * bright;
    gl_FragColor = vec4(rgb / max(alpha, 0.0001), alpha);
}

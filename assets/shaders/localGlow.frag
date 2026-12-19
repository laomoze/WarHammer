uniform sampler2D u_texture;
uniform vec4 u_region;
uniform int u_mode;
varying vec4 v_color;
varying vec2 v_texCoords;

void main() {
    float brightness;
    if (u_mode == 2) {
        vec4 mask = texture2D(u_texture, v_texCoords);
        brightness = mask.a * max(mask.r, max(mask.g, mask.b));
    } else {
        vec2 uv = (v_texCoords - u_region.xy) / (u_region.zw - u_region.xy);
        vec2 p = abs(uv * 2.0 - 1.0);
        if (u_mode == 0) {
            float falloff = max(1.0 - length(p), 0.0);
            brightness = falloff * falloff;
        } else {
            float along = max(1.0 - p.x, 0.0);
            float across = max(1.0 - p.y, 0.0);
            brightness = along * along * across * across * across;
        }
    }

    // 留一点亮度余量，避免反复叠加后变白。
    float alpha = v_color.a * brightness;
    const float margin = 0.18;
    gl_FragColor = vec4(v_color.rgb * (1.0 - margin), margin) * alpha;
}

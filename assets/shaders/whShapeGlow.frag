uniform vec4 u_region;
uniform vec4 u_shape;
varying vec4 v_color;
varying vec4 v_mix_color;
varying vec2 v_texCoords;

void main() {
    vec2 uv = (v_texCoords - u_region.xy) / (u_region.zw - u_region.xy);
    vec2 p = uv * 2.0 - 1.0;
    float end = v_mix_color.r * (256.0 / 257.0) + v_mix_color.g * (1.0 / 257.0);
    float along = 1.0 - smoothstep(end, 1.0, abs(p.x));
    float side = max(1.0 - abs(p.y), 0.0);
    float core = pow(side, u_shape.y);
    float halo = side * side * u_shape.z;
    float glow = along * min(core + halo, 1.0);
    gl_FragColor = vec4(v_color.rgb, v_color.a * glow);
}

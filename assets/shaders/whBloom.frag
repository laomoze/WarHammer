uniform sampler2D u_texture;
uniform sampler2D u_core;
uniform vec2 u_step;
uniform float u_strength;
uniform float u_coreStrength;
uniform float u_coreWhiteness;
uniform float u_compression;
varying vec2 v_texCoords;

void main() {
    vec3 c = texture2D(u_texture, v_texCoords).rgb * 0.4;
    c += texture2D(u_texture, v_texCoords + u_step).rgb * 0.24;
    c += texture2D(u_texture, v_texCoords - u_step).rgb * 0.24;
    c += texture2D(u_texture, v_texCoords + u_step * 2.0).rgb * 0.06;
    c += texture2D(u_texture, v_texCoords - u_step * 2.0).rgb * 0.06;
    vec3 core = texture2D(u_core, v_texCoords).rgb;
    float peak = max(core.r, max(core.g, core.b));
    core = mix(core, vec3(peak), u_coreWhiteness);
    vec3 bloom = c * u_strength + core * u_coreStrength;
    bloom /= vec3(1.0) + bloom * u_compression;
    gl_FragColor = vec4(bloom, 0.0);
}

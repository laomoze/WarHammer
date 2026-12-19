uniform sampler2D u_texture;
uniform sampler2D u_core;
uniform vec2 u_step;
uniform float u_strength;
uniform float u_coreStrength;
uniform float u_coreWhiteness;
uniform float u_compression;
varying vec2 v_texCoords;

void main() {
    vec3 c = texture2D(u_texture, v_texCoords).rgb * 0.227027;
    c += texture2D(u_texture, v_texCoords + u_step * 1.384615).rgb * 0.316216;
    c += texture2D(u_texture, v_texCoords - u_step * 1.384615).rgb * 0.316216;
    c += texture2D(u_texture, v_texCoords + u_step * 3.230769).rgb * 0.070270;
    c += texture2D(u_texture, v_texCoords - u_step * 3.230769).rgb * 0.070270;
    vec3 core = texture2D(u_core, v_texCoords).rgb;
    float peak = max(core.r, max(core.g, core.b));
    core = mix(core, vec3(peak), u_coreWhiteness);
    vec3 bloom = c * u_strength + core * u_coreStrength;
    bloom /= 1.0 + max(bloom.r, max(bloom.g, bloom.b)) * u_compression;
    gl_FragColor = vec4(bloom, 0.0);
}

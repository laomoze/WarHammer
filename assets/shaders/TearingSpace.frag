#define HIGHP

#define HALFPI 3.1415926535897932384626433832795 / 2.0
#define MAX_UV_SHIFT 0.10

uniform sampler2D u_texture;

uniform vec2 u_campos;
uniform vec2 u_resolution;

uniform int u_blackholecount;
uniform vec4 u_blackholes[MAX_COUNT];
uniform vec4 u_blackholeStrengths[MAX_COUNT / 4];

varying vec2 v_texCoords;

/*
* 原作者 MEEPofFaith
*/

float interp(float a){
    float f = a - 1.0;
    float t = a;

    //Interp.pow5Out
    a = f * f * f * f * f + 1.0;

    //Interp.circle
    if(a <= 0.5){
        a *= 2.0;
        a = (1.0 - sqrt(1.0 - a * a)) / 2.0;
    }else{
        --a;
        a *= 2.0;
        a = (sqrt(1.0 - a * a) + 1.0) / 2.0;
    }

    //Lerp between two linear functions
    return f + (t - f) * a;
}

void main() {
    vec2 uv = v_texCoords.xy;
    vec2 coords = (uv * u_resolution) + u_campos;

    vec2 offset = vec2(0.0);
    for(int i = 0; i < u_blackholecount; ++i){
        vec4 blackhole = u_blackholes[i];
        vec2 delta = coords - blackhole.xy;
        float innerRadius = blackhole.z;
        float outerRadius = blackhole.w;
        float dst = length(delta);
        if (dst > outerRadius || dst <= innerRadius) continue;

        int group = i / 4;
        float strength = u_blackholeStrengths[group][i - group * 4];
        if (strength <= 0.0001) continue;

        float progress = (dst - innerRadius) / max(outerRadius - innerRadius, 0.0001);
        progress = interp(clamp(progress, 0.0, 1.0));
        float angle = atan(delta.x, delta.y) + HALFPI;
        vec2 pos = blackhole.xy + outerRadius * vec2(-cos(angle), sin(angle)) * progress;
        offset += (pos - coords) * strength;
    }

    // Limit the displacement without changing its direction. Clamping X and Y
    // independently creates a rectangular limit and can produce four seams.
    float screenShift = length(offset / u_resolution);
    if (screenShift > MAX_UV_SHIFT) {
        offset *= MAX_UV_SHIFT / screenShift;
    }

    coords += offset;
    vec2 sampleUv = clamp((coords - u_campos) / u_resolution, 0.0, 1.0);
    gl_FragColor = texture2D(u_texture, sampleUv);
}

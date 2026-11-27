package wh.entities.world.Psy;

import arc.Core;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.math.Mathf;
import arc.util.Time;
import mindustry.game.Team;
import mindustry.gen.WeatherState;
import mindustry.type.Weather;
import wh.graphics.WHShaders;
import wh.graphics.WHShaders.WarpStormShader;

import static mindustry.Vars.*;

public class WarpStormWeather extends Weather {
    private static final float sampleInterval = 45f;
    private static final float driftPerSecond = 0.012f;

    public float collectorBoost = 0.75f;
    public float maxSlowdown = 0.35f;

    public WarpStormWeather(String name) {
        super(name);
        duration = 90f * Time.toSeconds;
    }

    @Override
    public void update(WeatherState weather) {
        weather.effectTimer -= Time.delta;
        float strength = strength(weather);
        if (weather.effectTimer > 0f || weather.life <= 0f || strength <= 0.001f) return;
        weather.effectTimer = sampleInterval;

        float halfWidth = world.unitWidth() * 0.5f;
        float halfHeight = world.unitHeight() * 0.5f;
        float phase = time(weather) * driftPerSecond;
        float windX = weather.windVector.x * phase;
        float windY = weather.windVector.y * phase;
        indexer.eachBlock(null, halfWidth, halfHeight, Mathf.len(halfWidth, halfHeight),
                build -> build.team != Team.derelict && build.block.update && build.block.canOverdrive,
                build -> {
                    float concentration = density(build.x, build.y, windX, windY, phase) * strength;
                    float slowdown = maxSlowdown * concentration;
                    if (slowdown >= 0.01f) {
                        // Let the previous sample expire before a weaker slowdown is applied.
                        build.applySlowdown(1f - slowdown, Math.min(sampleInterval - 1f, weather.life));
                    }
                });
    }

    public float collectorMultiplier(float x, float y) {
        WeatherState weather = instance();
        if (weather == null) return 1f;
        float phase = time(weather) * driftPerSecond;
        return 1f + collectorBoost * strength(weather)
                * density(x, y, weather.windVector.x * phase, weather.windVector.y * phase, phase);
    }

    @Override
    public void drawOver(WeatherState weather) {
        WarpStormShader shader = WHShaders.warpStorm;
        if (shader == null) return;

        shader.time = time(weather);
        shader.phase = shader.time * driftPerSecond;
        shader.windX = weather.windVector.x * shader.phase;
        shader.windY = weather.windVector.y * shader.phase;
        shader.opacity = Draw.getColor().a * weather.intensity;

        Draw.shader(shader);
        Fill.rect(Core.camera.position.x, Core.camera.position.y, Core.camera.width, Core.camera.height);
        Draw.shader();
    }

    private float time(WeatherState weather) {
        // Remaining life is synchronized by WeatherState, including when joining mid-storm.
        float ticks = Float.isInfinite(weather.life) ? (float) state.tick : -weather.life;
        return ticks / Time.toSeconds;
    }

    private float strength(WeatherState weather) {
        return Mathf.clamp(weather.opacity * weather.intensity);
    }

    // Keep the broad field matching warpStorm.frag. Fine ripples are only visual.
    private static float density(float x, float y, float windX, float windY, float phase) {
        float px = x / 245f - windX;
        float py = y / 245f - windY;
        float drift = noise(px * 0.73f + 17f, py * 0.73f - phase * 0.12f);
        float foldedX = px + (drift - 0.5f) * 1.85f;
        float foldedY = py - (drift - 0.5f) * 1.15f;
        float mass = noise(foldedX + foldedY * 0.38f, foldedY * 1.73f);
        return smooth(Mathf.clamp((mass * 0.83f + drift * 0.17f - 0.24f) / 0.61f));
    }

    private static float noise(float x, float y) {
        int ix = (int) Math.floor(x), iy = (int) Math.floor(y);
        float fx = smooth(x - ix), fy = smooth(y - iy);
        return Mathf.lerp(Mathf.lerp(hash(ix, iy), hash(ix + 1, iy), fx),
                Mathf.lerp(hash(ix, iy + 1), hash(ix + 1, iy + 1), fx), fy);
    }

    private static float smooth(float value) {
        return value * value * (3f - 2f * value);
    }

    private static float hash(int x, int y) {
        int h = Math.floorMod(Math.floorMod(x, 251) * 73 + Math.floorMod(y, 251) * 139, 251);
        return ((h * h + 17 * h) % 251) / 250f;
    }
}

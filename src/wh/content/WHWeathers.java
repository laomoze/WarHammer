package wh.content;

import arc.Core;
import arc.graphics.Color;
import arc.math.Mathf;
import arc.util.Interval;
import arc.util.Time;
import mindustry.Vars;
import mindustry.gen.Groups;
import mindustry.gen.Sounds;
import mindustry.gen.WeatherState;
import mindustry.type.Weather;
import mindustry.type.weather.ParticleWeather;
import mindustry.type.weather.RainWeather;
import mindustry.world.meta.Attribute;
import wh.entities.world.Psy.WarpStormWeather;
import wh.graphics.WHPal;
import wh.util.struct.Vec2Seq;

public final class WHWeathers {
    public static WarpStormWeather warpStorm;
    public static Weather
            radiationSandstorm,
            acidRain;

    private static final float buildingEfficiencyMultiplier = 0.9f;

    private WHWeathers() {
    }

    public static void load() {
        warpStorm = new WarpStormWeather("warp-storm");

        radiationSandstorm = new ParticleWeather("radiation-sandstorm") {
            private final Interval slowdownTimer = new Interval();

            @Override
            public void update(WeatherState state) {
                super.update(state);
                if (slowdownTimer.get(60f)) {
                    Groups.build.each(build -> {
                        if (build.block.canOverdrive) {
                            build.applySlowdown(buildingEfficiencyMultiplier, 61f);
                        }
                    });
                }
            }

            {
                color = noiseColor = Color.valueOf("c3d67a");
                particleRegion = "particle";
                drawNoise = true;
                useWindVector = true;
                sizeMax = 140f;
                sizeMin = 70f;
                minAlpha = 0f;
                maxAlpha = 0.22f;
                density = 1500f;
                baseSpeed = 5.6f;
                attrs.set(Attribute.light, -0.2f);
                attrs.set(Attribute.water, -0.15f);
                status = WHStatusEffects.powerReduce1;
                statusAir = true;
                statusGround = true;
                opacityMultiplier = 0.4f;
                force = 0.12f;
                sound = Sounds.wind;
                soundVol = 0.85f;
                duration = 4f * Time.toMinutes;
            }
        };

        acidRain = new RainWeather("acid-rain") {
            {
                liquid = WHLiquids.swageWater;
                color = Color.valueOf("8fbf7dff");
                yspeed = 6.8f;
                xspeed = 1.6f;
                density = 1150f;
                stroke = 0.85f;
                sizeMin = 10f;
                sizeMax = 46f;
                attrs.set(Attribute.light, -0.12f);
                attrs.set(Attribute.water, 0.2f);
                status = WHStatusEffects.acidRain;
                statusAir = true;
                statusGround = true;
                sound = Sounds.rain;
                soundVol = 0.35f;
                duration = 4f * Time.toMinutes;
            }

            @Override
            public void update(WeatherState weather) {
                super.update(weather);
                if (Vars.headless || Core.camera == null || Vars.world == null || !Vars.renderer.drawWeather) return;
                if (weather.opacity < 0.01f) return;
                if (!Mathf.chanceDelta(Mathf.clamp(weather.intensity, 0f, 1.5f) / 45f)) return;

                var camera = Core.camera;
                float left = Math.max(0f, camera.position.x - camera.width / 2f);
                float right = Math.min(Vars.world.unitWidth(), camera.position.x + camera.width / 2f);
                float bottom = Math.max(0f, camera.position.y - camera.height / 2f);
                float top = Math.min(Vars.world.unitHeight(), camera.position.y + camera.height / 2f);
                if (left >= right || bottom >= top) return;

                float x = Mathf.random(left, right);
                float y = Mathf.random(bottom, top);
                float height = Mathf.random(165f, 245f);
                float lean = Mathf.random(-65f, 65f);
                Vec2Seq points = new Vec2Seq(26);
                for (int i = 0; i <= 24; i++) {
                    float progress = i / 24f;
                    float offset = Mathf.range(17f) * Mathf.slope(progress);
                    points.add(x + lean * (1f - progress) + offset, y + height * (1f - progress));
                }
                // lightningFade 的最后一个点存线宽和尾部渐隐长度。
                points.add(3.8f, 16f);
                WHFx.lightningFade.at(x, y, 26f, WHPal.ShootOrange, points);
            }
        };
    }
}

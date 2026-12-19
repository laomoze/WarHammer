package wh.entities.bullet;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.util.Tmp;
import mindustry.gen.Bullet;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import wh.graphics.LocalGlow;
import wh.graphics.WHEffect;
import wh.graphics.WHEffectBloom;
import wh.graphics.trail.HeightTrail;

import static mindustry.Vars.headless;

public class OrbitalBulletType extends StrikeRound {
    private static final float beamAngle = 110f;
    public float beamLength = 850f;

    public OrbitalBulletType(float speed, float damage, String sprite) {
        super(speed, damage, sprite);
    }

    @Override
    public void init() {
        drawSize = beamLength * 3f;
        hitAccent = beamFlash();
        super.init();
    }

    @Override
    public void draw(Bullet bullet) {
        float progress = bullet.fin();
        float x = bullet.x;
        float y = bullet.y;
        Draw.z(Layer.bullet);
        Color tint = effectTint(bullet, hitColor);
        Draw.color(tint, 0.3f + 0.45f * progress);
        Lines.stroke(1.2f + progress);
        Lines.lineAngleCenter(x, y, 0f, 15f * bullet.fout());
        Lines.lineAngleCenter(x, y, 90f, 15f * bullet.fout());
        var head = HeightTrail.project(x, y, 730f, Tmp.v2);
        head.add(Angles.trnsx(beamAngle, beamLength), Angles.trnsy(beamAngle, beamLength));
        drawStreaks(bullet.id, x, y, head.x, head.y, progress * 0.8f, progress, tint);
        Draw.reset();
    }

    @Override
    public void updateTrailEffects(Bullet bullet) {
        if (headless || trailInterval <= 0f || !bullet.timer(0, trailInterval)) return;
        var head = HeightTrail.project(bullet.x, bullet.y, 730f, Tmp.v2);
        head.add(Angles.trnsx(beamAngle, beamLength), Angles.trnsy(beamAngle, beamLength));
        float progress = bullet.fin();
        trailEffect.at(Mathf.lerp(head.x, bullet.x, progress), Mathf.lerp(head.y, bullet.y, progress),
                Angles.angle(head.x, head.y, bullet.x, bullet.y), effectTint(bullet, trailColor));
    }

    private WHEffect beamFlash() {
        WHEffect flash = new WHEffect(35f, drawSize, e -> {
            float fade = Mathf.curve(e.time, 0f, 3f) * e.fout(Interp.pow2Out);
            var head = HeightTrail.project(e.x, e.y, 730f, Tmp.v2);
            head.add(Angles.trnsx(beamAngle, beamLength), Angles.trnsy(beamAngle, beamLength));
            float headX = head.x, headY = head.y;
            float normal = Angles.angle(headX, headY, e.x, e.y) + 90f;
            float halfWidth = width * fade * 0.36f;
            float nx = Mathf.cosDeg(normal) * halfWidth, ny = Mathf.sinDeg(normal) * halfWidth;

            Draw.z(Layer.bullet + 0.04f);
            Draw.color(e.color, 0.48f * fade);
            beamLayer(headX, headY, e.x, e.y, nx * 1.15f, ny * 1.15f);
            Draw.color(e.color, fade);
            beamLayer(headX, headY, e.x, e.y, nx, ny);
            Draw.color(Tmp.c1.set(e.color).lerp(Color.white, 0.88f), fade);
            beamLayer(headX, headY, e.x, e.y, nx * 0.44f, ny * 0.44f);
            Drawf.tri(headX, headY, halfWidth, width * 4f * fade, normal);
            Drawf.tri(headX, headY, halfWidth, width * 4f * fade, normal + 180f);
            WHEffectBloom.energyLine(headX, headY, e.x, e.y, halfWidth, e.color, fade);
            WHEffectBloom.circle(e.x, e.y, halfWidth * 2f, e.color, fade);
            LocalGlow.flare(headX, headY, normal, width * 5f, width * 0.4f, e.color, fade);
            drawStreaks(e.id, e.x, e.y, headX, headY, e.fin() * 1.4f, fade, e.color);
        });
        flash.layer(Layer.bullet + 0.04f);
        return flash;
    }

    private void beamLayer(float headX, float headY, float x, float y, float nx, float ny) {
        Fill.quad(headX + nx * 1.7f, headY + ny * 1.7f, headX - nx * 1.7f, headY - ny * 1.7f,
                x - nx, y - ny, x + nx, y + ny);
        Fill.circle(x, y, Mathf.len(nx, ny));
    }

    private void drawStreaks(int id, float x, float y, float headX, float headY, float phase, float alpha, Color tint) {
        float angle = Angles.angle(headX, headY, x, y);
        float nx = Mathf.cosDeg(angle + 90f), ny = Mathf.sinDeg(angle + 90f);
        Draw.color(tint, alpha);
        for (int i = 0; i < 18; i++) {
            float progress = (Mathf.randomSeed(id + i * 31L) + phase) % 1f;
            float offset = Mathf.randomSeed(id + i * 97L, -width, width) * (1f - progress * 0.8f);
            float px = Mathf.lerp(headX, x, progress) + nx * offset;
            float py = Mathf.lerp(headY, y, progress) + ny * offset;
            Lines.stroke((0.8f + progress) * alpha);
            Lines.lineAngleCenter(px, py, angle, (14f + 32f * progress) * alpha);
        }
    }
}

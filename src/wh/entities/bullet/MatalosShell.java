package wh.entities.bullet;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Lines;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import mindustry.content.Fx;
import mindustry.entities.effect.MultiEffect;
import mindustry.gen.Bullet;
import mindustry.gen.Sounds;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import wh.content.WHFx;
import wh.graphics.WHLines;
import wh.graphics.WHPal;

public class MatalosShell extends Ballistic {
    public MatalosShell(float damage, float radius, Color tint) {
        super(7f, damage, "shell");
        arcHeight = 380f;
        clusterRadius = radius;
        fragVelocityMin = 0.82f;
        fragVelocityMax = 1.22f;
        scaleLife = true;
        teamColor = false;
        collidesAir = false;
        layer = Layer.bullet - 0.03f;
        width = 23f;
        height = 38f;
        trailLength = 13;
        trailWidth = 2.6f;
        splashDamage = damage;
        splashDamageRadius = radius;
        despawnHit = true;
        statusDuration = 360f;
        backColor = hitColor = tint;
        frontColor = tint.cpy().lerp(Color.white, 0.24f);
        trailColor = tint.cpy().lerp(Pal.stoneGray, 0.25f);
        trailInterval = 10f;
        trailChance = 0.2f;
        trailEffect = WHFx.hitSparkAng(20f, Pal.stoneGray, tint, 3, 24f, 16f, 1.2f, 10f)
                .baseRotation(180f).layer(Layer.bullet);
        shootEffect = new MultiEffect(Fx.shootTitan,
                WHFx.shoot3DWave(21f, WHPal.ShootOrange, 37f, 4f).layer(Layer.bullet),
                WHFx.hitSparkAng(27f, WHPal.ShootOrange, WHPal.ShootOrangeLight, 12, 51f, 25f, 1.6f, 12f));
        smokeEffect = new MultiEffect(Fx.shootSmokeTitan, WHFx.shellDust(42f, 27f, 9));
        hitSound = Sounds.explosionArtilleryShock;
        hitShake = 7f;
    }

    @Override
    public void init(Bullet bullet) {
        super.init(bullet);
        Flight flight = (Flight) bullet.mover;
        flight.travelEasing = 0f;
        float distance = bullet.dst(flight.targetX, flight.targetY);
        flight.apex = Math.min(arcHeight, distance * 0.9f + height);
        // 越接近纵射，越多地向侧面投影，避免弹头在画面里折返。
        float vertical = (flight.targetY - bullet.y) / Math.max(1f, distance);
        float side = flight.targetX < bullet.x ? vertical : -vertical;
        flight.lift = new Vec2(0.4f * side, 0.75f - 0.45f * vertical * vertical)
                .scl(Math.min(1f, distance * 0.58f / flight.apex));
        bullet.lifetime = Math.max(bullet.lifetime, 2f * Mathf.sqrt(flight.apex));
    }

    @Override
    public void draw(Bullet bullet) {
        super.draw(bullet);
        float previous = Draw.z();
        Draw.z(Layer.blockOver + 0.2f);
        Draw.color(hitColor, 0.58f);
        Lines.stroke(1f);
        WHLines.circle(bullet.aimX, bullet.aimY, splashDamageRadius * 0.5f * bullet.fout() + 7f);
        Draw.reset();
        Draw.z(previous);
    }
}

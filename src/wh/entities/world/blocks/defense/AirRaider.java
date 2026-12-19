package wh.entities.world.blocks.defense;

import arc.audio.Sound;
import arc.math.Angles;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.content.Fx;
import mindustry.entities.Effect;
import mindustry.entities.Mover;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import mindustry.gen.Call;
import mindustry.gen.Sounds;
import wh.net.packet.AirRaidShotPacket;

import static mindustry.Vars.net;

public class AirRaider extends CommandableAttackerBlock {
    public float shootSpread = 38f;

    public Effect shootEffect = Fx.none;
    public Effect smokeEffect = Fx.none;
    public Effect triggeredEffect = Fx.none;

    public Sound shootSound = Sounds.shootArtillery;
    public float shake = 4f;
    public float velocityRnd = 0.015f;
    public float inaccuracy = 3f;
    public float cooldownSpeed = 0.075f;

    protected int totalShots = 0;

    public AirRaider(String name) {
        super(name);

        reloadTime = 600f;
        range = 1000f;
        spread = 40f;
        prepareDelay = 90f;

        unloadable = false;
    }

    public BulletType bulletType() {
        return bullet;
    }

    public class AirRaiderBuild extends CommandableAttackerBlockBuild {
        @Override
        public void shoot(Vec2 target) {
            super.shoot(target);
            if (net.client()) return;

            var launchTeam = team;
            Vec2 aim = target.cpy();
            shoot.shoot(totalShots, (xOffset, yOffset, angle, delay, mover) -> {
                if (delay > 0f) {
                    Time.run(delay, () -> {
                        if (team == launchTeam) bullet(aim, xOffset, yOffset, angle, mover);
                    });
                } else {
                    bullet(aim, xOffset, yOffset, angle, mover);
                }
                totalShots++;
            });
        }

        protected void bullet(Vec2 aim, float xOffset, float yOffset, float angleOffset, Mover mover) {
            if (!isValid()) return;

            Tmp.v5.setToRandomDirection().scl(spread).add(aim);

            float
                    aimAngle = angleTo(aim),
                    bulletX = x + Angles.trnsx(aimAngle, xOffset, yOffset) + Mathf.range(shootSpread),
                    bulletY = y + Angles.trnsy(aimAngle, xOffset, yOffset) + Mathf.range(shootSpread),
                    lifeScl = bullet.scaleLife ? Mathf.clamp(Mathf.dst(bulletX, bulletY, Tmp.v5.x, Tmp.v5.y) / bullet.range) : 1f,
                    angle = aimAngle + angleOffset + Mathf.range(inaccuracy);

            Bullet shot = bullet.create(this, team, bulletX, bulletY, angle, -1f, (1f - velocityRnd) + Mathf.random(velocityRnd), lifeScl, null, mover, Tmp.v5.x, Tmp.v5.y);
            if (net.server() && shot != null) net.send(new AirRaidShotPacket(AirRaider.this, shot), true);

            Effect.shake(shake, shake, this);

            Call.effect(shootEffect == Fx.none ? bullet.shootEffect : shootEffect, bulletX, bulletY, angle, bullet.hitColor);
            Call.effect(smokeEffect == Fx.none ? bullet.smokeEffect : smokeEffect, bulletX, bulletY, angle, bullet.hitColor);
            Call.soundAt(shootSound, bulletX, bulletY, 1f, Mathf.random(0.9f, 1.1f));
        }
    }
}

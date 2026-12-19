package wh.entities.bullet;

import arc.graphics.Color;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.content.Fx;
import mindustry.entities.Effect;
import mindustry.entities.Mover;
import mindustry.entities.bullet.BulletType;
import mindustry.game.Team;
import mindustry.gen.Bullet;
import mindustry.gen.Entityc;
import mindustry.gen.Teamc;
import wh.content.WHFx;
import wh.util.WHUtils;

import static mindustry.Vars.headless;

public class Ballistic extends StrikeRound implements BallisticFlight {
    public float arcHeight = 190f, dropHeight;
    public float splitTime = 0.64f, clusterRadius = 48f;
    public Effect splitEffect = Fx.none;
    public BallisticTargeting targeting;

    public Ballistic(float speed, float damage, String sprite) {
        super(speed, damage, sprite);
        collides = collidesTiles = collidesGround = collidesAir = true;
        trailEffect = WHFx.hitPoly(18f, null, Color.gray, 2, 5f, 2f, 5, 0f);
        trailChance = 0f;
        trailLength = 10;
        trailWidth = 1.4f;
        drawSize = 1600f;
    }

    @Override
    public BulletType flightType() {
        try {
            return (BulletType) super.clone();
        } catch (CloneNotSupportedException error) {
            throw new AssertionError(error);
        }
    }

    @Override
    public float arcHeight() {
        return arcHeight;
    }

    @Override
    public float dropHeight() {
        return dropHeight;
    }

    @Override
    public boolean ballisticTeamColor() {
        return teamColor;
    }

    @Override
    public BallisticTargeting targeting() {
        return targeting;
    }

    @Override
    public Bullet create(Entityc owner, Entityc shooter, Team team, float x, float y, float angle,
                         float damage, float velocityScl, float lifetimeScl, Object data, Mover mover,
                         float aimX, float aimY, Teamc target) {
        return WHUtils.anyOtherCreate(createBallisticBullet(), this, shooter, owner, team, x, y, angle,
                damage, velocityScl, lifetimeScl, data, mover, aimX, aimY, target);
    }

    @Override
    public void init(Bullet bullet) {
        super.init(bullet);
        initBallistic(bullet);
    }

    @Override
    public void update(Bullet bullet) {
        super.update(bullet);
        Flight flight = (Flight) bullet.mover;
        if (!flight.landed() && fragBullet instanceof BallisticFlight
                && SplitBulletType.canSplit(bullet, flight.progress, splitTime)) {
            if (!headless && splitEffect != Fx.none) {
                var point = BallisticFlight.drawPosition(bullet, Tmp.v5);
                splitEffect.at(point.x, point.y, bullet.rotation(), effectTint(bullet, hitColor));
            }
            SplitBulletType.splitCluster(bullet, flight.targetX, flight.targetY, flight.height(),
                    clusterRadius, bullet.lifetime - bullet.time - Time.delta);
        }
    }

    @Override
    public void despawned(Bullet bullet) {
        if (!despawnInFlight(bullet)) super.despawned(bullet);
    }

    @Override
    public void createFrags(Bullet bullet, float x, float y) {
        if (bullet.absorbed || !(bullet.mover instanceof Flight flight) || !flight.landed()) return;
        if (fragBullet instanceof BallisticFlight) {
            if (bullet.frags == 0) SplitBulletType.spawnCluster(bullet, x, y, 0f, clusterRadius, 24f);
            return;
        }
        super.createFrags(bullet, x, y);
    }

    @Override
    public void updateTrail(Bullet bullet) {
        updateBallisticTrail(bullet);
    }

    @Override
    public void updateTrailEffects(Bullet bullet) {
        updateBallisticTrailEffects(bullet);
    }

    @Override
    public void draw(Bullet bullet) {
        drawBallistic(bullet);
    }

    @Override
    public void drawLight(Bullet bullet) {
        drawBallisticLight(bullet);
    }
}

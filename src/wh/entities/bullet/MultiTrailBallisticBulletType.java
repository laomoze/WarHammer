package wh.entities.bullet;

import mindustry.entities.Mover;
import mindustry.entities.bullet.BulletType;
import mindustry.game.Team;
import mindustry.gen.Bullet;
import mindustry.gen.Entityc;
import mindustry.gen.Teamc;
import mindustry.graphics.Trail;
import wh.graphics.trail.HeightTrail;
import wh.util.WHUtils;

public class MultiTrailBallisticBulletType extends MultiTrailBulletType implements BallisticFlight {
    public float arcHeight = 190f, dropHeight;
    public BallisticTargeting targeting;

    public MultiTrailBallisticBulletType(float speed, float damage, String sprite) {
        super(speed, damage, sprite);
        collides = collidesTiles = collidesAir = collidesGround = true;
        teamColor = true;
        keepVelocity = false;
        despawnHit = true;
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
    protected Trail newSubTrail() {
        return new HeightTrail(Math.max(1, trailLength / 2));
    }

    @Override
    protected float subTrailHeight(Bullet bullet) {
        return ((Flight) bullet.mover).height();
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

    @Override
    public void despawned(Bullet bullet) {
        if (!despawnInFlight(bullet)) super.despawned(bullet);
    }

    @Override
    public void createFrags(Bullet bullet, float x, float y) {
        if (bullet.absorbed || bullet.mover instanceof Flight flight && flight.interrupted) return;
        super.createFrags(bullet, x, y);
    }

    @Override
    public void hit(Bullet bullet, float x, float y, boolean direct) {
        float damageScale = damage > 0f ? bullet.damage / damage : bullet.damageMultiplier();
        StrikeRound.hitWithShotValues(bullet, splashDamage * damageScale, effectTint(bullet, hitColor),
                () -> super.hit(bullet, x, y, direct));
    }
}

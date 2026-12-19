package wh.entities.bullet;

import arc.graphics.Color;
import mindustry.Vars;
import mindustry.gen.Bullet;
import wh.graphics.WHEffectBloom;
import wh.graphics.trail.WHFlameTrail;

/**
 * Opt-in flame rendering: instantiate this only for the bullets that need it.
 */
public class FlameTrailBulletType extends CritBulletType {
    public Color[] flameColors = WHFlameTrail.defaultColors;

    public FlameTrailBulletType(float speed, float damage) {
        super(speed, damage);
        trailLength = 12;
        trailWidth = 9f;
        trailColor = Color.valueOf("ff4c14");
        drawSize = 160f;
    }

    @Override
    public void updateTrail(Bullet b) {
        if (Vars.headless || trailLength <= 0) return;
        if (!(b.trail instanceof WHFlameTrail)) b.trail = new WHFlameTrail(trailLength);
        ((WHFlameTrail) b.trail).colors = flameColors;
        ((WHFlameTrail) b.trail).seed = b.id;
        b.trail.length = trailLength;
        b.trail.update(b.x, b.y, 0.52f + 0.48f * b.fin());
    }

    @Override
    public void draw(Bullet b) {
        drawTrail(b);
        WHEffectBloom.trail(b.trail, b.x, b.y, trailLength * speed,
                trailWidth, trailColor, 0.34f);
    }

    @Override
    public void removed(Bullet b) {
        if (b.trail instanceof WHFlameTrail trail) {
            // The fade owns this path; a recycled bullet must not clear it.
            b.trail = null;
            if (trail.size() > 0) WHFlameTrail.fadeEffect.at(b.x, b.y, trailWidth, trailColor, trail);
        }

        if (b.frags == 0 && fragOnDespawn && fragBullet != null) {
            createFrags(b, b.x, b.y);
        }
    }
}

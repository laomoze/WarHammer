package wh.entities.bullet;

import arc.graphics.Color;
import arc.math.Mathf;
import arc.math.Rand;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.gen.Bullet;
import mindustry.graphics.Drawf;
import mindustry.graphics.Trail;
import wh.core.WHSettings;
import wh.graphics.WHBulletBloom;
import wh.graphics.WHEffectBloom;
import wh.graphics.trail.HeightTrail;
import wh.graphics.trail.TrailF;

public class MultiTrailBulletType extends BasicBulletType{
    private static final Rand rand = new Rand();

    public int subTrails = 2;
    public float subTrailWidth = 2;
    public float subRotSpeed = 8;
    public float offset = 8;
    public float subTrailVariation = 0f;
    public boolean offsetMove = true;
    public boolean DrawTri = false;
    public float bloomBodyIntensity = 0f, bloomTrailIntensity = 0.3f;
    public float bloomTrailWidth = 1f;
    public boolean teamColor = false;

    protected Color effectTint(Bullet bullet, Color fallback) {
        return teamColor ? Tmp.c4.set(bullet.team.color).lerp(Color.white, 0.3f) : fallback;
    }

    public MultiTrailBulletType(){

    }

    public MultiTrailBulletType(float speed, float damage){
        super(speed, damage);
    }

    public MultiTrailBulletType(float speed, float damage, String bulletSprite){
        super(speed, damage, bulletSprite);
    }

    @Override
    public void init(Bullet b){
        super.init(b);
        if (Vars.headless) return;

        Trail[] sub = new Trail[subTrails];
        b.data = sub;

        for(int i = 0; i < sub.length; i++){
            sub[i] = newSubTrail();
        }
    }

    protected Trail newSubTrail() {
        return new TrailF(trailLength / 2);
    }

    protected float subTrailHeight(Bullet b) {
        return 0f;
    }

    @Override
    public void removed(Bullet b){
        super.removed(b);
        if(!WHSettings.effectEnabled()) return;
        if(b.data instanceof Trail[] trails){
            for(Trail trail : trails){
                Fx.trailFade.at(b.x, b.y, subTrailWidth, effectTint(b, trailColor), trail.copy());
            }
        }
    }

    @Override
    public void update(Bullet b){
        super.update(b);
        if(b.data instanceof Trail[] trails){
            updateTrails(b, trails, offset * (offsetMove ? b.fslope() : 1f), subTrailHeight(b));
        }
    }

    private void updateTrails(Bullet bullet, Trail[] trails, float offset, float height) {
        float step = 360f / trails.length;
        Tmp.v1.trns(bullet.rotation() + 90f, 4f + offset);
        rand.setSeed(bullet.id);
        float phase = rand.random(0f, 360f) + Time.time * subRotSpeed;
        for (int index = 0; index < trails.length; index++) {
            float shift = Mathf.sinDeg(phase + step * index);
            if (subTrailVariation > 0f) shift *= 1f + rand.range(subTrailVariation);
            float x = bullet.x + Tmp.v1.x * shift, y = bullet.y + Tmp.v1.y * shift;
            if (trails[index] instanceof HeightTrail trail) trail.update(x, y, height, 1f);
            else trails[index].update(x, y);
        }
    }

    public void drawTrails(Bullet b){
        if(!WHSettings.effectEnabled()) return;
        if(b.data instanceof Trail[] trails){
            float step = DrawTri ? 360f / trails.length : 0f;
            float phase = 0f;
            float height = 0f;
            if (DrawTri) {
                Tmp.v1.set(4 + offset * (offsetMove ? b.fslope() : 1), 0).setAngle(b.rotation() + 90);
                rand.setSeed(b.id);
                phase = rand.random(0f, 360f) + Time.time * subRotSpeed;
                height = subTrailHeight(b);
            }
            for (int i = 0; i < trails.length; i++) {
                if (DrawTri) {
                    float lerp = Mathf.sinDeg(phase + step * i);
                    if (subTrailVariation > 0f) lerp *= 1f + rand.range(subTrailVariation);
                    float x = b.x + Tmp.v1.x * lerp, y = b.y + Tmp.v1.y * lerp;
                    if (height > 0f) {
                        HeightTrail.project(x, y, height, Tmp.v3);
                        x = Tmp.v3.x;
                        y = Tmp.v3.y;
                    }
                    Drawf.tri(x, y, 8, 4,
                            b.rotation() + Tmp.v2.set(b.vel.len(), -Mathf.sinDeg(Time.time * subRotSpeed + step * i) * 2 * b.fslope()).angle());
                }
                trails[i].draw(effectTint(b, trailColor), subTrailWidth);
                trails[i].drawCap(effectTint(b, trailColor), subTrailWidth);
                if (bloomTrailIntensity > 0f) {
                    WHEffectBloom.trail(trails[i], b.x, b.y, drawSize, subTrailWidth * bloomTrailWidth,
                            effectTint(b, trailColor), bloomTrailIntensity * b.fout());
                }
            }
        }
    }

    @Override
    public void drawTrail(Bullet b){
        if (teamColor && b.trail != null) {
            b.trail.draw(effectTint(b, trailColor), trailWidth);
        } else {
            super.drawTrail(b);
        }
        if (bloomTrailIntensity > 0f) {
            WHBulletBloom.trail(b, trailWidth * bloomTrailWidth, effectTint(b, trailColor), bloomTrailIntensity);
        }
        drawTrails(b);
    }

    @Override
    public void draw(Bullet b) {
        super.draw(b);
        if (bloomBodyIntensity > 0f) {
            WHBulletBloom.body(this, b, bloomBodyIntensity);
        }
    }
}

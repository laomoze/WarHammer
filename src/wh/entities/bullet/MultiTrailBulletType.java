package wh.entities.bullet;

import arc.math.*;
import arc.util.*;
import mindustry.content.*;
import mindustry.entities.bullet.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import wh.core.*;
import wh.graphics.WHBulletBloom;
import wh.graphics.WHEffectBloom;

public class MultiTrailBulletType extends BasicBulletType{
    private static final Rand rand = new Rand();

    public int subTrails = 2;
    public float subTrailWidth = 2;
    public float subRotSpeed = 8;
    public float offset = 8;
    public boolean offsetMove = true;
    public boolean DrawTri = false;
    public float bloomBodyIntensity = 0f, bloomTrailIntensity = 0.3f;
    public float bloomTrailWidth = 1f;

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

        Trail[] sub = new Trail[subTrails];
        b.data = sub;

        for(int i = 0; i < sub.length; i++){
            sub[i] = new Trail(trailLength / 2);
        }
    }

    @Override
    public void removed(Bullet b){
        super.removed(b);
        if(!WHSettings.effectEnabled()) return;
        if(b.data instanceof Trail[] trails){
            for(Trail trail : trails){
                Fx.trailFade.at(b.x, b.y, 2, trailColor, trail.copy());
            }
        }
    }

    @Override
    public void update(Bullet b){
        super.update(b);
        if(b.data instanceof Trail[] trails){
            float step = 360f / trails.length;
            Tmp.v1.set(4 + offset * (offsetMove ? b.fslope() : 1), 0).setAngle(b.rotation() + 90);
            rand.setSeed(b.id);
            float phase = rand.random(0f, 360f) + Time.time * subRotSpeed;
            for (int i = 0; i < trails.length; i++) {
                float lerp = Mathf.sinDeg(phase + step * i);
                trails[i].update(b.x + Tmp.v1.x * lerp, b.y + Tmp.v1.y * lerp);
            }
        }
    }

    public void drawTrails(Bullet b){
        if(!WHSettings.effectEnabled()) return;
        if(b.data instanceof Trail[] trails){
            float step = DrawTri ? 360f / trails.length : 0f;
            float phase = 0f;
            if (DrawTri) {
                Tmp.v1.set(4 + offset * (offsetMove ? b.fslope() : 1), 0).setAngle(b.rotation() + 90);
                rand.setSeed(b.id);
                phase = rand.random(0f, 360f) + Time.time * subRotSpeed;
            }
            for (int i = 0; i < trails.length; i++) {
                if (DrawTri) {
                    float lerp = Mathf.sinDeg(phase + step * i);
                    Drawf.tri(b.x + Tmp.v1.x * lerp, b.y + Tmp.v1.y * lerp, 8, 4,
                            b.rotation() + Tmp.v2.set(b.vel.len(), -Mathf.sinDeg(Time.time * subRotSpeed + step * i) * 2 * b.fslope()).angle());
                }
                trails[i].draw(trailColor, subTrailWidth);
                trails[i].drawCap(trailColor, subTrailWidth);
                if (bloomTrailIntensity > 0f) {
                    WHEffectBloom.trail(trails[i], b.x, b.y, drawSize, subTrailWidth * bloomTrailWidth,
                            trailColor, bloomTrailIntensity * b.fout());
                }
            }
        }
    }

    @Override
    public void drawTrail(Bullet b){
        super.drawTrail(b);
        if (bloomTrailIntensity > 0f) {
            WHBulletBloom.trail(b, trailWidth * bloomTrailWidth, trailColor, bloomTrailIntensity);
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

//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package wh.entities.bullet;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Mathf;
import arc.math.Rand;
import arc.math.geom.Vec2;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.gen.Bullet;
import wh.content.WHFx;
import wh.core.WHSettings;
import wh.graphics.PositionLightning;
import wh.graphics.WHBulletBloom;
import wh.graphics.WHEffectBloom;
import wh.util.struct.Vec2Seq;

public class TrailFadeBulletType extends BasicBulletType{
    protected static final Vec2 v1 = new Vec2();
    protected static final Vec2 v2 = new Vec2();
    protected static final Vec2 v3 = new Vec2();
    protected static final Rand rand = new Rand();
    public int tracers;
    public int tracerFadeOffset;
    public int tracerStrokeOffset;
    public float tracerStroke;
    public float tracerSpacing;
    public float tracerRandX;
    public float tracerUpdateSpacing;

    public boolean addBeginPoint;
    public boolean hitBlinkTrail;
    public boolean despawnBlinkTrail;
    public boolean teamColor = false;

    protected Color effectTint(Bullet bullet, Color fallback) {
        return teamColor ? Tmp.c4.set(bullet.team.color).lerp(Color.white, 0.3f) : fallback;
    }

    public TrailFadeBulletType(){
    }


    {
        tracers = 2;
        tracerFadeOffset = 8;
        tracerStrokeOffset = 12;
        tracerStroke = 3;
        tracerSpacing = 8;
        tracerRandX = 6;
        tracerUpdateSpacing = 0.6f;
        addBeginPoint = false;
        hitBlinkTrail = true;
        despawnBlinkTrail = false;
    }

    public TrailFadeBulletType(float speed, float damage, String bulletSprite){
        super(speed, damage, bulletSprite);
        tracers = 2;
        tracerFadeOffset = 8;
        tracerStrokeOffset = 12;
        tracerStroke = 3;
        tracerSpacing = 8;
        tracerRandX = 6;
        tracerUpdateSpacing = 0.6f;
        addBeginPoint = false;
        hitBlinkTrail = true;
        despawnBlinkTrail = false;
        impact = true;
    }

    public TrailFadeBulletType(float speed, float damage){
        this(speed, damage, "shell");
    }


    @Override
    public void despawned(Bullet b){
        despawnBlink(b);
        super.despawned(b);
    }

    public void despawnBlink(Bullet b){
        if(!Vars.headless && (b.data instanceof Vec2Seq[])){
            Vec2Seq[] pointsArr = (Vec2Seq[])b.data();
            for(Vec2Seq points : pointsArr){
                points.add(b.x, b.y);
                if((b.absorbed && hitBlinkTrail)){
                    PositionLightning.createBoltEffect(effectTint(b, hitColor), tracerStroke * 2f, points);
                    Vec2 v = points.firstTmp();
                    WHFx.lightningHitSmall.at(v.x, v.y, effectTint(b, hitColor));
                }
                if(despawnBlinkTrail){
                    points.add(tracerStroke, tracerFadeOffset);
                    WHFx.lightningFade.at(b.x, b.y, tracerStrokeOffset, effectTint(b, hitColor), points);
                }
            }
            b.data = null;
        }
    }

    @Override
    public void hit(Bullet b){
        super.hit(b);

        if(Vars.headless || !(b.data instanceof Vec2Seq[])) return;
        Vec2Seq[] pointsArr = (Vec2Seq[])b.data();
        for(Vec2Seq points : pointsArr){
            points.add(b.x, b.y);
            if(hitBlinkTrail){
                PositionLightning.createBoltEffect(effectTint(b, hitColor), tracerStroke * 2f, points);
                Vec2 v = points.firstTmp();
                WHFx.lightningHitSmall.at(v.x, v.y, effectTint(b, hitColor));
            }else{
                points.add(tracerStroke, tracerFadeOffset);
                WHFx.lightningFade.at(b.x, b.y, tracerStrokeOffset, effectTint(b, hitColor), points);
            }
        }

        b.data = null;
    }

    @Override
    public void init(Bullet b){
        super.init(b);
        if (Vars.headless) return;
        Vec2Seq[] points = new Vec2Seq[tracers];
        for(int i = 0; i < tracers; i++){
            Vec2Seq p = new Vec2Seq();
            if(addBeginPoint) p.add(b.x, b.y);
            points[i] = p;
        }
        b.data = points;
    }


    @Override
    public void update(Bullet b){
        super.update(b);
        if(!Vars.headless && b.timer(2, tracerUpdateSpacing)){
            if(!(b.data instanceof Vec2Seq[])) return;
            Vec2Seq[] points = (Vec2Seq[])b.data();
            for(Vec2Seq seq : points){
                v2.trns(b.rotation(), 0, rand.range(tracerRandX));
                v1.setToRandomDirection(rand).scl(tracerSpacing);
                seq.add(v3.set(b.x, b.y).add(v1).add(v2));
            }
        }
    }

    @Override
    public void draw(Bullet b) {
        super.draw(b);
        WHBulletBloom.body(this, b);
    }

    @Override
    public void drawTrail(Bullet b){
        if (teamColor && b.trail != null) {
            b.trail.draw(effectTint(b, trailColor), trailWidth);
        } else {
            super.drawTrail(b);
        }
        WHBulletBloom.trail(b, trailWidth, effectTint(b, trailColor));
        if(!WHSettings.effectEnabled()) return;
        if (!(b.data instanceof Vec2Seq[] pointsArr)) return;
        for (Vec2Seq points : pointsArr) {
            int size = points.size();
            if (size < 2) continue;
            Draw.color(effectTint(b, hitColor));
            // 前面已经完全透明的线段不用再画，末段还要画泛光。
            int first = tracerStrokeOffset > 1 && tracerFadeOffset >= 0 ? Math.max(1, size - tracerStrokeOffset + 1) : 1;
            Vec2 from = points.setVec2(first - 1, Tmp.v1);
            for (int i = first; i < size; i++) {
                Lines.stroke(Mathf.clamp((i + tracerFadeOffset / 2f) / size *
                        (tracerStrokeOffset - (size - i)) / tracerStrokeOffset) * tracerStroke);
                Vec2 to = points.setVec2(i, Tmp.v2);
                Lines.line(from.x, from.y, to.x, to.y, false);
                if (i == size - 1) {
                    WHEffectBloom.energyLine(from.x, from.y, to.x, to.y,
                            Math.max(1f, tracerStroke * 0.35f), effectTint(b, hitColor), 0.22f * b.fout());
                }
                Fill.circle(from.x, from.y, Lines.getStroke() / 2);
                from.set(to);
            }
            Fill.circle(from.x, from.y, tracerStroke);
        }
    }
}

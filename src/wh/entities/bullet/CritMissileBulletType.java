package wh.entities.bullet;

import arc.audio.Sound;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.entities.Units;
import mindustry.gen.Bullet;
import mindustry.gen.Sounds;
import mindustry.gen.Teamc;
import mindustry.gen.Unit;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import mindustry.type.UnitType;
import mindustry.world.blocks.ControlBlock;
import wh.graphics.LocalGlow;
import wh.graphics.WHBulletBloom;

public class CritMissileBulletType extends CritBulletType{
    public CritMissileBulletType(){
        super();
    }

    public CritMissileBulletType(float speed, float damage, String bulletSprite){
        super(speed, damage, bulletSprite);
    }

    public CritMissileBulletType(float speed, float damage){
        super(speed, damage);
    }

    public float[] lengthWidthPans = {
    1.12f, 1.3f, 0.32f,
    1f, 1f, 0.3f,
    0.8f, 0.9f, 0.2f,
    0.5f, 0.8f, 0.15f,
    0.25f, 0.7f, 0.1f,
    };
    public Color[] colors = new Color[]{Color.valueOf("465ab8").a(0.55f), Color.valueOf("66a6d2").a(0.7f), Color.valueOf("89e8b6").a(0.8f), Color.valueOf("cafcbe"), Color.white};
    public float flameWidth = 3.7f, oscScl = 5f, oscMag = 0.06f;
    public int divisions = 15;
    public float flameLength = 10f;
    public float lengthOffset = 10f;
    public Interp lengthInterp = Interp.slope;
    public boolean drawMissile = false;
    public boolean drawTeamColor = false;

    public Sound loopSound = Sounds.loopMissileTrail;
    public float loopSoundVolume = 0.1f;

    @Override
    public void draw(Bullet b){
        float z = Draw.z();
        if (drawMissile) drawShadow(b);
        // 弹体避开原版泛光，尾焰单独发光。
        float bodyLayer = layer >= Layer.bullet - 0.02f && layer <= Layer.effect + 0.02f ? Layer.bullet - 0.03f : layer;
        Draw.z(bodyLayer);
        drawBody(b);
        Draw.reset();
        float mult = b.fin(lengthInterp);
        float sin = Mathf.sin(Time.time, oscScl, oscMag);
        Draw.z(bodyLayer - (drawMissile ? 0.015f : 0.01f));
        boolean teamColors = drawTeamColor && b.team != null;
        int colorCount = teamColors ? 3 : colors.length;
        Tmp.v1.trns(b.rotation(), lengthOffset);
        float engineX = b.x - Tmp.v1.x, engineY = b.y - Tmp.v1.y;
        if (bloomTrailIntensity > 0f) {
            Tmp.v1.trns(b.rotation(), lengthOffset + flameLength * 0.45f);
            LocalGlow.flare(b.x - Tmp.v1.x, b.y - Tmp.v1.y, b.rotation(), flameLength, flameWidth,
                    trailColor, bloomTrailIntensity);
        }
        for (int i = 0; i < colorCount; i++) {
            if (teamColors) {
                Tmp.c1.set(b.team.color);
                if (i == 0) Tmp.c1.a(0.4f);
                else if (i == 1) Tmp.c1.a(0.8f);
                else Tmp.c1.lerp(Color.white, 0.8f);
            } else {
                Tmp.c1.set(colors[i]);
            }
            Draw.color(Tmp.c1.mul(0.9f).mul(1f + Mathf.absin(Time.time, 1f, 0.1f)));
            Drawf.flame(engineX, engineY, divisions, b.rotation() - 180,
            flameLength * lengthWidthPans[i * 3] * (1f - sin),
            flameWidth * lengthWidthPans[i * 3 + 1] * mult * (1f + sin),
            lengthWidthPans[i * 3 + 2]
            );
        }
        Draw.color();
        Draw.z(z);
    }

    /**
     * 和低空单位一样，把弹体的轮廓投到地面。
     */
    protected void drawShadow(Bullet b) {
        var floor = Vars.world.floorWorld(b.x + UnitType.shadowTX, b.y + UnitType.shadowTY);
        if (floor == null || !floor.canShadow) return;
        float shrink = shrinkInterp.apply(b.fout());
        float w = width * (1f - shrinkX + shrinkX * shrink);
        float h = height * (1f - shrinkY + shrinkY * shrink);
        float angle = b.rotation() - 90f + rotationOffset;
        if (spin != 0f) angle += Mathf.randomSeed(b.id, 360f) + b.time * spin;
        Draw.z(Layer.darkness);
        Draw.color(Pal.shadow);
        Draw.rect(backRegion.found() ? backRegion : frontRegion, b.x + UnitType.shadowTX, b.y + UnitType.shadowTY, w, h, angle);
        Draw.color();
    }

    protected void drawBody(Bullet bullet) {
        drawTrail(bullet);
        drawParts(bullet);
        RaidBullet.drawBody(this, bullet, bullet.x, bullet.y, bullet.rotation(), 1f, false);
        WHBulletBloom.trail(bullet, trailWidth, trailColor);
    }

    public void lookAt(float angle, Bullet b){
        b.rotation(Angles.moveToward(b.rotation(), angle, homingPower * Time.delta));
    }

    public void lookAt(float x, float y, Bullet b){
        lookAt(b.angleTo(x, y), b);
    }


    @Override
    public void update(Bullet b){
        super.update(b);
        if(!Vars.headless && loopSound != Sounds.none){
            Vars.control.sound.loop(loopSound, b, loopSoundVolume);
        }
    }

    @Override
    public void updateHoming(Bullet b){
        if(homingPower > 0.0001f && b.time >= homingDelay){
            float realAimX = b.aimX < 0 ? b.x : b.aimX;
            float realAimY = b.aimY < 0 ? b.y : b.aimY;

            Teamc target;
            //home in on allies if possible
            if(heals()){
                target = Units.closestTarget(null, realAimX, realAimY, homingRange,
                e -> e.checkTarget(collidesAir, collidesGround) && e.team != b.team && !b.hasCollided(e.id),
                t -> collidesGround && (t.team != b.team || t.damaged()) && !b.hasCollided(t.id)
                );
            }else{
                if(b.aimTile != null && b.aimTile.build != null && b.aimTile.build.team != b.team && collidesGround && !b.hasCollided(b.aimTile.build.id)){
                    target = b.aimTile.build;
                }else{
                    target = Units.closestTarget(b.team, realAimX, realAimY, homingRange,
                    e -> e != null && e.checkTarget(collidesAir, collidesGround) && !b.hasCollided(e.id),
                    t -> t != null && collidesGround && !b.hasCollided(t.id));
                }
            }

            if(target != null){
                b.vel.setAngle(Angles.moveToward(b.rotation(), b.angleTo(target), homingPower * Time.delta * 50f));
            }
        }

        if(followAimSpeed > 0f){
            if(b.shooter instanceof Unit u){
                float angle = b.angleTo(u.aimX, u.aimY);
                b.vel.setAngle(Angles.moveToward(b.vel.angle(), angle, followAimSpeed * Time.delta));
            }
            if(b.shooter instanceof ControlBlock bld){
                Unit unit = bld.unit();
                float angle = b.angleTo(unit.aimX, unit.aimY);
                b.vel.setAngle(Angles.moveToward(b.vel.angle(), angle, followAimSpeed * Time.delta));
            }
        }
    }

    @Override
    public void drawTrail(Bullet b){
        if(trailLength > 0 && b.trail != null){
            float z = Draw.z();
            Draw.z(z - (drawMissile ? 0.005f : 0.0002f));
            b.trail.draw(drawTeamColor && b.team != null ? b.team.color : trailColor, trailWidth);
            Draw.z(z);
        }
    }
}

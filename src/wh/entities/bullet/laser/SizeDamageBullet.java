package wh.entities.bullet.laser;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.struct.Seq;
import arc.util.Nullable;
import arc.util.Time;
import arc.util.pooling.Pools;
import mindustry.Vars;
import mindustry.content.StatusEffects;
import mindustry.content.UnitTypes;
import mindustry.entities.*;
import mindustry.entities.bullet.BulletType;
import mindustry.game.Team;
import mindustry.gen.*;
import mindustry.graphics.Drawf;
import wh.content.WHFx;
import wh.entities.WHLightning;
import wh.entities.WHUnits;
import wh.entities.bullet.EffectBulletType;
import wh.graphics.WHEffectBloom;
import wh.graphics.WHPal;
import wh.util.WHUtils;
import wh.util.struct.SeqF;

import static mindustry.Vars.indexer;

public class SizeDamageBullet extends EffectBulletType{

    public float maxDamageMultiple;
    public float maxHitSizeScale=UnitTypes.sei.hitSize;
    public Interp damageInterp = Interp.linear;
    public float hitSizeLightingScale = 0;
    public float hitSizeDamage;
    public Color hitSizeColor;
    public getB getSizeDamageCreate = b -> {
    };


    public interface getB{
        void getBullet(BulletType b);
    }

    private float sizeProgress(Bullet b) {
        return b.data instanceof Float hitSize ? damageInterp.apply(Mathf.clamp(hitSize / maxHitSizeScale, 0, 1)) : 0f;
    }

    protected BulletType sizeDamageCreate = new EffectBulletType(15){
        {
            hittable = false;
            scaledSplashDamage = true;
            collidesTiles = collidesGround = collides = collidesAir = true;
            hitColor= lightColor = lightningColor = trailColor ;
            hitShake = despawnShake = 5;
        }

        @Override
        public void init(){
            super.init();
            hitSizeColor = hitColor;
            hitEffect = despawnEffect;
        }

        @Override
        public void drawTrail(Bullet b) {
        }

        @Override
        public void removed(Bullet b) {
            if (b.frags == 0 && fragOnDespawn && fragBullet != null) {
                createFrags(b, b.x, b.y);
            }
        }

        @Override
        public void createSplashDamage(Bullet b, float x, float y){
            if(splashDamageRadius > 0 && !b.absorbed){
                float dynamic = 1f + maxDamageMultiple * sizeProgress(b);
                Damage.damage(b.team, x, y, splashDamageRadius * Mathf.clamp(dynamic, 1, maxDamageMultiple * 0.5f), splashDamage * dynamic * b.damageMultiplier(), splashDamagePierce, collidesAir, collidesGround, scaledSplashDamage, b);

                if(status != StatusEffects.none){
                    Damage.status(b.team, x, y, splashDamageRadius, status, statusDuration, collidesAir, collidesGround);
                }

                if(heals()){
                    indexer.eachBlock(b.team, x, y, splashDamageRadius, Building::damaged, other -> {
                        healEffect.at(other.x, other.y, 0f, healColor, other.block);
                        other.heal(healPercent / 100f * other.maxHealth() + healAmount);
                    });
                }

                if(makeFire){
                    indexer.eachBlock(null, x, y, splashDamageRadius, other -> other.team != b.team, other -> Fires.create(other.tile));
                }
            }
        }

        @Override
        public void hit(Bullet b, float x, float y){
            hit(b, x, y, true);
        }

        @Override
        public void hit(Bullet b, float x, float y, boolean createFrags){
            hitEffect.at(x, y, b.rotation(), this.hitColor);
            hitSound.at(x, y, hitSoundPitch, hitSoundVolume);
            Effect.shake(hitShake, hitShake, b);

            if(createFrags && fragOnHit){
                if(delayFrags && fragBullet != null && fragBullet.delayFrags){
                    Time.run(0f, () -> createFrags(b, x, y));
                }else{
                    createFrags(b, x, y);
                }
            }
            createSplashDamage(b, x, y);

            float dynamic = 1f + hitSizeLightingScale * sizeProgress(b);

            for(int i = 0; i < lightning; ++i){
                WHLightning.create(b, lightningColor, this.lightningDamage < 0.0F ? damage * dynamic : this.lightningDamage * dynamic, b.x, b.y,
                b.rotation() + Mathf.range(lightningCone / 2.0F) + lightningAngle,
                lightningLength + Mathf.random(lightningLengthRand));
            }

            createPuddles(b, x, y);
            createIncend(b, x, y);
            createUnits(b, x, y);

            if(suppressionRange > 0){
                //bullets are pooled, require separate Vec2 instance
                Damage.applySuppression(b.team, b.x, b.y, suppressionRange, suppressionDuration, 0f, suppressionEffectChance, new Vec2(b.x, b.y), suppressColor);
            }
        }
    };

    public SizeDamageBullet(){
        lifetime = 40;
        despawnHit = true;
        hitColor = WHPal.WHYellow;
        splashDamageRadius = 36;
        /*  hitSound = Sounds.explosionbig;*/

        scaledSplashDamage = true;
        collidesAir = this.collidesGround = this.collidesTiles = true;
    }
    @Override
    public void draw(Bullet b){
        if(!(b instanceof SizeDamage sizeDamage)) return;
        Seq<Sized> data = sizeDamage.hitSizes;

        Draw.color(b.team.color, Color.white, b.fin() * 0.7f);
        Draw.alpha(b.fin(Interp.pow3Out) * 1.1f);
        Lines.stroke(2 * b.fout());
        for(Sized s : data){
            if(s instanceof Building){
                Fill.square(s.getX(), s.getY(), s.hitSize() / 2);
            }else{
                Lines.spikes(s.getX(), s.getY(), s.hitSize() * (0.5f + b.fout() * 2f),
                s.hitSize() / 2f * b.fslope() + 12 * b.fin(), 4, 45);
            }
        }

        Drawf.light(b.x, b.y, b.fdata, hitColor, 0.3f + b.fin() * 0.8f);
        WHEffectBloom.circle(b.x, b.y, b.fdata * 0.5f, hitColor, 0.18f * b.fin());
    }

    public void dynamicHitEffect(Sized s, Seq<Sized> data, Bullet b){
        float size = Math.min(s.hitSize(), 50);
        if(Mathf.chance(0.32) || data.size < 8){
            float sd = Mathf.random(size * 3f, size * 6f);
            WHFx.shuttleDark.at(s.getX() + Mathf.range(size), s.getY() + Mathf.range(size), 45, b.team.color, sd);
        }
    }

    @Override
    public void hit(Bullet b, float x, float y){
        hit(b, x, y, true);
    }

    @Override
    public void hit(Bullet b, float x, float y, boolean createFrags){
        super.hit(b, x, y, createFrags);

        if(!(b instanceof SizeDamage sizeDamage)) return;
        Seq<Sized> data = sizeDamage.hitSizes;
        for(Sized s : data){
            dynamicHitEffect(s, data, b);
            float dynamic = (1 + maxDamageMultiple*damageInterp.apply(Mathf.clamp(s.hitSize() / maxHitSizeScale, 0, 1)));
            sizeDamage.splash = splashDamage * dynamic;
            float dynamicLighting = (1 + hitSizeLightingScale*damageInterp.apply(Mathf.clamp(s.hitSize() / maxHitSizeScale, 0, 1)));
            sizeDamage.sizeLightingDamage = lightningDamage * dynamicLighting;
            hitSize(b, b.team, s.getX(), s.getY(),dynamic, s.hitSize());
        }

        createSplashDamage(b, b.x, b.y);
    }

    @Override
    public void createSplashDamage(Bullet b, float x, float y){
        if(!(b instanceof SizeDamage sizeDamage)) return;
        if(splashDamageRadius > 0 && !b.absorbed){
            Damage.damage(b.team, x, y, splashDamageRadius, sizeDamage.splash * b.damageMultiplier(), splashDamagePierce, collidesAir, collidesGround, scaledSplashDamage, b);

            if(status != StatusEffects.none){
                Damage.status(b.team, x, y, splashDamageRadius, status, statusDuration, collidesAir, collidesGround);
            }

            if(heals()){
                indexer.eachBlock(b.team, x, y, splashDamageRadius, Building::damaged, other -> {
                    healEffect.at(other.x, other.y, 0f, healColor, other.block);
                    other.heal(healPercent / 100f * other.maxHealth() + healAmount);
                });
            }

            if(makeFire){
                indexer.eachBlock(null, x, y, splashDamageRadius, other -> other.team != b.team, other -> Fires.create(other.tile));
            }
        }
    }

    public void hitSize(Bullet b, Team team, float x, float y,float dynamic, float data){
        if(!(b instanceof SizeDamage sizeDamage)) return;
        for(int i = 0; i < lightning; i++){
            WHLightning.create(team, team.color, sizeDamage.sizeLightingDamage, x, y, Mathf.random(360),
            lightningLength + Mathf.random(lightningLengthRand));
        }
        sizeDamageCreate.create(b.owner, team, x, y, 0, hitSizeDamage * dynamic, 1, 1, data);
        getSizeDamageCreate.getBullet(sizeDamageCreate);
    }

    @Override
    public void update(Bullet b){
        super.update(b);

        if(!(b instanceof SizeDamage sizeDamage) || b.timer(0, 5)) return;
        Seq<Sized> data = sizeDamage.hitSizes;
        data.remove(d -> !((Healthc)d).isValid());
        data.removeAll(e -> e == null || !((Healthc)e).isAdded());
    }

    @Override
    public void init(Bullet b){
        super.init(b);
        if(!(b instanceof SizeDamage sizeDamage)) return;
        sizeDamage.splash = splashDamage;
        sizeDamage.sizeLightingDamage = lightningDamage;
        b.fdata = splashDamageRadius;

        Vars.indexer.eachBlock(null, b.x, b.y, b.fdata, bu -> bu.team != b.team, building -> sizeDamage.hitSizes.add(building));

        WHUnits.nearbyEnemies(b.team, b.x - b.fdata / 2, b.y - b.fdata / 2, b.fdata, b.fdata, sizeDamage.hitSizes::add);

    }

    @Override
    public @Nullable Bullet create(
    @Nullable Entityc owner, @Nullable Entityc shooter, Team team, float x, float y, float angle, float damage, float velocityScl,
    float lifetimeScl, Object data, @Nullable Mover mover, float aimX, float aimY, @Nullable Teamc target
    ){
        SizeDamage bullet = SizeDamage.create();
        bullet.hitSizes.clear();
        return WHUtils.anyOtherCreate(bullet, this, shooter, owner, team, x, y, angle, damage, velocityScl, lifetimeScl, data, mover, aimX, aimY, target);
    }

    public static class SizeDamage extends Bullet{

        public SeqF<Sized> hitSizes = new SeqF<>();
        public float splash;
        public float sizeLightingDamage;

        @Override
        public void reset(){
            super.reset();
            splash = sizeLightingDamage = 0;
            hitSizes.clear();
        }

        public static SizeDamage create(){
            return Pools.obtain(SizeDamage.class, SizeDamage::new);
        }
    }
}

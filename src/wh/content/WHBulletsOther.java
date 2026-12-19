package wh.content;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.Rand;
import arc.math.geom.Position;
import arc.math.geom.Vec2;
import arc.struct.Seq;
import arc.util.Nullable;
import arc.util.Time;
import arc.util.Tmp;
import arc.util.pooling.Pools;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.content.Liquids;
import mindustry.content.StatusEffects;
import mindustry.entities.*;
import mindustry.entities.bullet.*;
import mindustry.entities.effect.MultiEffect;
import mindustry.entities.pattern.ShootHelix;
import mindustry.entities.pattern.ShootMulti;
import mindustry.entities.pattern.ShootPattern;
import mindustry.entities.pattern.ShootSpread;
import mindustry.game.Team;
import mindustry.gen.*;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import mindustry.graphics.Trail;
import mindustry.world.Tile;
import wh.core.WHSettings;
import wh.entities.WHUnits;
import wh.entities.bullet.*;
import wh.entities.bullet.laser.LightingContinuousLaserBullet;
import wh.entities.bullet.laser.LightingLaserBulletType;
import wh.entities.bullet.laser.LightningLinkerBulletType;
import wh.entities.bullet.laser.SizeDamageBullet;
import wh.entities.world.blocks.defense.turrets.HeatTurret.HeatBulletType;
import wh.entities.world.blocks.defense.turrets.HeatTurret.HeatTurretBuild;
import wh.gen.GeminiUnit;
import wh.gen.PlasmaFire;
import wh.graphics.WHFill;
import wh.graphics.WHLines;
import wh.graphics.Drawn;
import wh.graphics.LocalGlow;
import wh.graphics.WHBulletBloom;
import wh.graphics.PositionLightning;
import wh.graphics.WHEffect;
import wh.graphics.WHEffectBloom;
import wh.graphics.WHPal;
import wh.util.WHUtils;
import wh.util.struct.SeqF;
import wh.graphics.trail.TrailEffect;
import wh.graphics.trail.TrailF;
import wh.graphics.trail.WHBloomTrail;

import java.util.Objects;

import static arc.graphics.g2d.Draw.color;
import static arc.graphics.g2d.Draw.z;
import static arc.graphics.g2d.Lines.stroke;
import static mindustry.Vars.state;
import static mindustry.content.Fx.none;
import static mindustry.gen.Sounds.explosionArtillery;
import static mindustry.gen.Sounds.explosionArtilleryShock;
import static mindustry.gen.Sounds.explosionTitan;
import static wh.content.WHFx.*;
import static wh.core.WarHammerMod.name;
import static wh.util.WHUtils.rand;

public class WHBulletsOther {
    public static BulletType IonizeInterval;
    public static BulletType ViperBulletMain;
    public static BulletType ViperBulletMain2;
    public static BulletType ViperBulletComp;
    public static BulletType ViperBulletFrag;
    public static BulletType PyrosBulletInterval;
    public static BulletType PyrosBulletComp1;
    public static BulletType PyrosBulletComp2;
    public static BulletType PyrosBulletFrag;
    public static BulletType CollapseSealedPromethiumInterval;
    public static BulletType CycloneMissleLauncherMissile2Frag;
    public static BulletType mbc;
    public static BulletType AnnihilateFrag;
    public static BulletType Air7MainWeaponFrag;

    public static BulletType RevengeBullet1;
    public static BulletType RevengeBullet2;
    public static BulletType RevengeBullet3;
    public static BulletType RevengeBullet4;

    public static BulletType DarkLighting;

    public static BulletType GeminiBullet1;
    public static BulletType GeminiBullet2;
    public static BulletType GeminiBullet3;

    public static BulletType RaiderBullet1;
    public static BulletType RaiderBullet2;
    public static BulletType RaiderBullet3;
    public static BulletType RaiderBullet4;
    public static BulletType RaiderBullet5;
    public static BulletType RaiderBullet6;
    public static BulletType RaiderBullet7;
    public static BulletType RaiderBullet8;
    public static BulletType RaiderBullet9;
    public static BulletType RaiderBullet10;
    public static BulletType RaiderBullet11;
    public static BulletType RaiderBullet12;
    public static BulletType RaiderBullet13;
    public static BulletType RaiderBullet14;
    public static BulletType RaiderBullet17;

    public static void load() {
        IonizeInterval = new BulletType() {
            {
                buildingDamageMultiplier = 0.2f;
                lifetime = 180;
                speed = 2.5f;
                damage = 90;
                keepVelocity = false;
                lightningColor = trailColor = lightColor = hitColor = WHItems.resonantCrystal.color.cpy().lerp(Pal.techBlue, 0.7f);
                trailWidth = 2;
                trailLength = 18;
                splashDamage = 50;
                splashDamageRadius = 32;
                despawnEffect = hitEffect = WHFx.square(60, hitColor, 4, 30, 3);
                buildingDamageMultiplier = 0.2f;
                homingRange = 100;
                lightningDamage = 50;
                lightning = 2;
                lightningLength = 5;
            }

            @Override
            public void update(Bullet b) {
                super.update(b);
                if (!(b instanceof TrailBullet Interval)) return;
                Teamc target = Units.closestTarget(b.team, b.x, b.y, homingRange,
                        e -> e != null && e.checkTarget(collidesAir, collidesGround) && !b.hasCollided(e.id),
                        t -> t != null && collidesGround && !b.hasCollided(t.id));
                if (b.time < 30 || target == null) {
                    b.initVel(b.rotation(), speed * 0.4f * Math.max(0, 1 - b.fin() * 3));
                } else {
                    b.initVel(b.angleTo(target), speed);
                }
                for (int i = 0; i < 2; i++) {
                    if (!Vars.headless) {
                        if (Interval.trails[i] == null) Interval.trails[i] = new TrailF(22);
                        Interval.trails[i].length = 22;
                    }
                    float dx = WHUtils.dx(b.x, 5, (b.time * (8 - (i % 2 == 0 ? 0.6f : 0))) + Mathf.randomSeed(b.id, 360) + 180 * i),
                            dy = WHUtils.dy(b.y, 5, (b.time * (8 - (i % 2 != 0 ? 0.6f : 0))) + Mathf.randomSeed(b.id, 360) + 180 * i);
                    if (!Vars.headless)
                        Interval.trails[i].update(dx, dy, trailInterp.apply(b.fin()) * (1 + (trailSinMag > 0 ? Mathf.absin(Time.time, trailSinScl, trailSinMag) : 0)));
                    if (Interval.vs[i] != null) Interval.vs[i].set(dx, dy);
                }
            }

            @Override
            public void hitEntity(Bullet b, Hitboxc entity, float health) {
                super.hitEntity(b, entity, health);
                if (entity instanceof Unit u && u.type != null) {
                    float dmg = b.damage * (1 + Mathf.clamp(u.type.armor / 10f, 1, 3));
                    u.damagePierce(dmg);
                }
            }

            @Override
            public void draw(Bullet b) {
                super.draw(b);
                float vel = Math.max(0, b.vel.len() / speed);
                float out = b.fout(12f / b.lifetime);

                Draw.color(trailColor);
                Drawf.tri(b.x, b.y, 3.5f, 6.5f * vel, b.rotation());
                Fill.circle(b.x, b.y, 4 * (1 - vel) * out);

                if (!(b instanceof TrailBullet Interval)) return;
                float z = Draw.z();
                Draw.z(z - 1e-4f);
                for (int i = 0; i < 2; i++) {
                    if (Interval.trails[i] != null) {
                        Interval.trails[i].draw(trailColor, 1.2f * (1 - vel) * out);
                    }
                    if (Interval.vs[i] != null) {
                        Draw.color(trailColor);
                        Fill.circle(Interval.vs[i].x, Interval.vs[i].y, 1.2f * (1 - vel) * out);
                    }
                }
                Draw.z(z);
            }

            @Override
            public void drawTrail(Bullet b) {
                if (trailLength > 0 && b.trail != null) {
                    float z = Draw.z();
                    Draw.z(z - 1e-4f);
                    b.trail.draw(trailColor, 2.9f);
                    Draw.z(z);
                }
            }

            @Override
            public void init(Bullet b) {
                super.init(b);
                if (!(b instanceof TrailBullet Interval)) return;
                for (int i = 0; i < 2; i++) {
                    Interval.vs[i] = new Vec2();
                }
            }

            @Override
            public boolean testCollision(Bullet bullet, Building tile) {
                return bullet.time > 30 && super.testCollision(bullet, tile);
            }

            @Override
            public @Nullable Bullet create(
                    @Nullable Entityc owner, @Nullable Entityc shooter, Team team, float x, float y, float angle, float damage, float velocityScl,
                    float lifetimeScl, Object data, @Nullable Mover mover, float aimX, float aimY, @Nullable Teamc target
            ) {
                TrailBullet bullet = TrailBullet.create();

                for (int i = 0; i < 2; i++) {
                    if (bullet.trails[i] != null) {
                        bullet.trails[i].clear();
                    }
                }
                return WHUtils.anyOtherCreate(bullet, this, shooter, owner, team, x, y, angle, damage, velocityScl, lifetimeScl, data, mover, aimX, aimY, target);
            }
        };

        ViperBulletFrag = new ShrapnelBulletType() {{
            length = 100;
            damage = 80;
            armorMultiplier = 0.5f;
            toColor = WHPal.MnSteelColor.cpy().lerp(Pal.techBlue.cpy(), 0.2f);
            shootEffect = smokeEffect = Fx.thoriumShoot;
        }};

        ViperBulletMain = new LightingLaserBulletType() {
            {
                damage = 500;
                length = 345;
                width = 50;
                sideWidth = 0;
                sideLength = 0;
                lifetime = 35;
                collidesAir = false;
                pierce = true;
                pierceCap = 3;
                lightningColor = hitColor = WHPal.MnSteelColor.cpy().lerp(Pal.techBlue.cpy(), 0.2f);
                shootEffect = new MultiEffect(
                        WHFx.shootLine(6, 30));
                colors = new Color[]{hitColor.cpy().a(0.4f),
                        hitColor.cpy().a(0.6f), hitColor};

                fragBullets = 3;
                fragBullet = ViperBulletFrag;
                fragSpread = 120;
                fragOnDespawn = false;
                fragRandomSpread = 0;
            }

            @Override
            public void hitEntity(Bullet b, Hitboxc entity, float health) {
                int hitCount = b.data instanceof Integer ? (int) b.data : 0;
                float damageMultiplier = hitCount < 3 ? 1.5f : 1f;
                b.damage *= damageMultiplier;

                super.hitEntity(b, entity, health);

                b.damage /= damageMultiplier;
                b.data = hitCount + 1;
            }

            @Override
            public void init(Bullet b) {
                super.init(b);
                createBeamLightning(b, b.damage / 2, 2);
            }
        };

        ViperBulletMain2 = new LightingLaserBulletType() {
            {
                renderingDistortion = true;
                damage = 600;
                length = 420;
                rangeChange = length - 360;
                reloadMultiplier = 0.7f;
                width = 60;
                sideWidth = 0;
                sideLength = 0;
                lifetime = 60;
                collidesAir = false;
                largeHit = true;
                pierceCap = 5;
                lightningColor = hitColor = WHPal.MnSteelColor.cpy().lerp(Pal.techBlue.cpy(), 0.2f);
                shootEffect = new MultiEffect(
                        WHFx.shootLine(6, 30));
                colors = new Color[]{hitColor.cpy().a(0.4f),
                        hitColor.cpy().a(0.6f), hitColor};

                fragBullets = 3;
                fragBullet = ViperBulletFrag;
                fragSpread = 120;
                fragOnDespawn = false;
                fragRandomSpread = 0;

                lightningSpacing = 60;
                lightningDelay = 5f;
                intervalBullet = new CritBulletType(0, 0) {{
                    instantDisappear = true;
                    armorMultiplier = 0.5f;
                    splashDamage = 250;
                    hittable = absorbable = reflectable = false;
                    splashDamageRadius = 40;

                    lightningColor = hitColor = WHPal.MnSteelColor.cpy().lerp(Pal.techBlue.cpy(), 0.2f);
                    collidesTiles = collidesAir = false;
                    despawnEffect = new MultiEffect(
                            WHFx.square(60, hitColor, 10, splashDamageRadius, 5),
                            WHFx.hitSpark(60, hitColor, 15, splashDamageRadius, 1.5f, 15),
                            WHFx.generalExplosion(30, hitColor, splashDamageRadius, 5, false));
                }};
            }

            @Override
            public void init(Bullet b) {
                float resultLength = Damage.collideLaser(b, length, largeHit, laserAbsorb, pierceCap), rot = b.rotation();
                PositionLightning.createEffect(b, b.fdata * 0.95f, b.rotation(), lightningColor, 2, Mathf.random(2, 3));

                laserEffect.at(b.x, b.y, rot, resultLength * 0.75f);

                if (lightningSpacing > 0) {
                    int idx = 0;
                    for (float i = 0; i <= resultLength; i += lightningSpacing) {
                        float cx = b.x + Angles.trnsx(rot, i),
                                cy = b.y + Angles.trnsy(rot, i);
                        int f = idx++;
                        Time.run(f * lightningDelay, () -> {
                            if (b.isAdded() && b.type == this) {
                                intervalBullet.create(b, cx, cy, b.rotation());
                            }
                        });
                    }
                }
                float sourceDamage = b.damage / 2;
                createBeamLightning(b, sourceDamage, 4);
            }

            @Override
            public void hitEntity(Bullet b, Hitboxc entity, float health) {
                int hitCount = b.data instanceof Integer ? (int) b.data : 0;
                float damageMultiplier = hitCount < 3 ? 1.5f : 1f;
                b.damage *= damageMultiplier;

                super.hitEntity(b, entity, health);

                b.damage /= damageMultiplier;
                b.data = hitCount + 1;
            }
        };

        ViperBulletComp = new LaserBulletType() {
            {
                damage = 300;
                length = 200;
                width = 40;
                sideWidth = 0;
                sideLength = 0;
                collidesAir = false;
                pierce = true;
                largeHit = true;
                lifetime = 20;
                pierceCap = 3;
                lightningColor = hitColor = WHPal.MnSteelColor.cpy().lerp(Pal.techBlue.cpy(), 0.2f);
                shootEffect = new MultiEffect(
                        WHFx.shootLine(6, 30)
                );
                colors = new Color[]{hitColor.cpy().a(0.4f),
                        hitColor.cpy().a(0.6f), hitColor};
            }
        };

        PyrosBulletFrag = new HeatBulletType() {
            {
                buildingDamageMultiplier = 0.1f;
                sprite = "circle-bullet";
                frontColor = backColor = lightningColor = lightColor =
                        hitColor = trailColor = Pal.slagOrange.cpy().lerp(Pal.lightOrange, 0.25f);

                status = WHStatusEffects.melta;
                statusDuration = 25f;
                width = height = 12f;

                trailWidth = 1.5f;
                trailLength = 5;

                shrinkX = shrinkY = 0f;
                lifetime = 18;
                speed = 2;
                damage = 100;
                splashDamage = 100;
                splashDamageRadius = 32f;
                puddleAmount = 8;
                puddleLiquid = Liquids.slag;
                armorMultiplier = 0.5f;
                hitEffect = despawnEffect = new MultiEffect(
                        WHFx.hitCircle(30, hitColor, Pal.lightishGray, 5, splashDamageRadius, 7),
                        WHFx.generalExplosion(30, hitColor, splashDamageRadius, 0, false));
            }
        };
        PyrosBulletInterval = new HeatBulletType() {
            public final float before = 30;
            public final float rotSpeed = 5f;

            {
                sprite = "circle-bullet";
                buildingDamageMultiplier = 0.1f;
                lifetime = 70;
                speed = 3f;
                drag = 0.05f;
                damage = 80;
                frontColor = backColor = lightningColor = lightColor =
                        hitColor = trailColor = Pal.slagOrange.cpy().lerp(Pal.lightOrange, 0.25f);
                width = height = 5;
                trailLength = 30;
                trailWidth = 2;
                shrinkY = shrinkX = 0;
                reflectable = false;
                pierceCap = 5;

                status = WHStatusEffects.melta;
                statusDuration = 10;
                homingDelay = 20;
                homingRange = 48;

                hitEffect = despawnEffect = new MultiEffect(
                        WHFx.hitSparkAng(60, hitColor, Pal.lightishGray, 8, 30, 20, 1.5f, 10),
                        WHFx.square(60, hitColor, 8, 20, 4));
            }

            @Override
            public void hitEntity(Bullet b, Hitboxc entity, float health) {
                super.hitEntity(b, entity, health);
                if (entity instanceof Unit u && u.type != null) {
                    float dmg = b.damage * (1 + Mathf.clamp(u.hitSize / 4, 1, 3));
                    u.damagePierce(dmg);
                }
            }

            @Override
            public void updateHoming(Bullet b) {
                Position target = null;
                if (b.data instanceof Position pos) {
                    target = pos;
                } else if (b.owner instanceof HeatTurretBuild h) {
                    target = h.target;
                }
                if (target == null || target == b) return;

                float slow = Mathf.curve(b.fin(), 0f, (before + 10f) / b.lifetime);
                b.initVel(b.rotation(), b.time < before ? speed * (1f - slow) : speed * b.fin());
                if (b.time > homingDelay) {
                    b.vel.setAngle(Angles.moveToward(b.rotation(), b.angleTo(target), rotSpeed * Time.delta));
                }
            }
        };

        PyrosBulletComp1 = new HeatBulletType() {
            {
                weaveRandom = true;
                weaveMag = 6;
                weaveScale = 4.5f;

                sprite = "large-orb";
                damage = 150;
                speed = 2.5f;
                lifetime = 400 / 3f;
                hittable = false;
                splashDamage = 80;
                splashDamageRadius = 50;
                scaledSplashDamage = true;

                frontColor = backColor = lightningColor = lightColor =
                        hitColor = trailColor = Pal.slagOrange.cpy().lerp(Pal.lightOrange, 0.25f);

                sticky = true;
                width = height = 10f;
                shrinkX = shrinkY = 0;

                trailWidth = 4;
                trailSpread = 5;
                trailChance = 0.3f;
                trailLength = 8;

                hitEffect = despawnEffect = new MultiEffect(
                        WHFx.generalExplosion(20, hitColor, splashDamageRadius, 5, true)
                );
                fragBullets = 1;
                fragBullet = WHBulletsOther.PyrosBulletFrag;
            }

            @Override
            public void updateWeaving(Bullet b) {
                if (weaveMag != 0) {
                    float sign = (weaveRandom ? -1 : 1f);
                    b.vel.rotateRadExact((float) Math.sin((b.time + Math.PI * weaveScale / 2f) / weaveScale) * weaveMag * sign * Time.delta * Mathf.degRad);
                }

                if (rotateSpeed != 0) {
                    b.vel.rotate(rotateSpeed * Time.delta);
                }
            }
        };

        PyrosBulletComp2 = PyrosBulletComp1.copy();
        PyrosBulletComp2.weaveRandom = false;

        CollapseSealedPromethiumInterval = new BasicBulletType() {
            public final float before = 12;
            public final float rotSpeed = 5f;

            {
                sprite = name("pierce");
                buildingDamageMultiplier = 0.1f;
                lifetime = 450 / 3f;
                speed = 6f;
                drag = -0.03f;
                frontColor = Color.white;
                Color c = hitColor = trailColor = lightningColor = WHItems.culverCrystal.color.cpy();
                width = 15;
                height = 25;
                trailLength = 30;
                trailWidth = 15 / 4f;
                shrinkY = shrinkX = 0;
                absorbable = reflectable = false;

                damage = 150;
                pierceArmor = true;

                status = WHStatusEffects.palsy;
                statusDuration = 60;
                homingDelay = 15;
                homingRange = 48;
                homingPower = 0.05f;

                hitEffect = despawnEffect = WHFx.square(60, c, 8, 20, 4);
            }

            @Override
            public void updateHoming(Bullet b) {
                float realAimX = b.aimX < 0 ? b.x : b.aimX;
                float realAimY = b.aimY < 0 ? b.y : b.aimY;

                Teamc target;
                //home in on allies if possible
                if (heals()) {
                    target = Units.closestTarget(null, realAimX, realAimY, homingRange,
                            e -> e.checkTarget(collidesAir, collidesGround) && e.team != b.team && !b.hasCollided(e.id),
                            t -> collidesGround && (t.team != b.team || t.damaged()) && !b.hasCollided(t.id)
                    );
                } else {
                    if (b.aimTile != null && b.aimTile.build != null && b.aimTile.build.team != b.team && collidesGround && !b.hasCollided(b.aimTile.build.id)) {
                        target = b.aimTile.build;
                    } else {
                        target = Units.closestTarget(b.team, realAimX, realAimY, homingRange,
                                e -> e != null && e.checkTarget(collidesAir, collidesGround) && !b.hasCollided(e.id),
                                t -> t != null && collidesGround && !b.hasCollided(t.id));
                    }
                }

                if (b.time > homingDelay && target != null) {
                    b.vel.setAngle(Angles.moveToward(b.rotation(), b.angleTo(target), rotSpeed * Time.delta));
                }
                if (!(b.data instanceof Position pos)) return;
                float slow = Mathf.curve(b.fin(), 0f, (before + 10f) / b.lifetime);
                b.initVel(b.rotation(), b.time < before ? speed * (1f - slow) : speed * b.fin());
                if (target != null) return;
                if (b.time > homingDelay)
                    b.vel.setAngle(Angles.moveToward(b.rotation(), b.angleTo(pos), rotSpeed * Time.delta));
            }

            @Override
            public void update(Bullet b) {
                super.update(b);
                if (!(b instanceof TrailBullet Interval)) return;
                for (int i = 0; i < 2; i++) {
                    if (!Vars.headless) {
                        if (Interval.trails[i] == null) Interval.trails[i] = new TrailF(22);
                        Interval.trails[i].length = 22;
                    }
                    float dx = WHUtils.dx(b.x, 5, (b.time * (8 - (i % 2 == 0 ? 0.6f : 0))) + Mathf.randomSeed(b.id, 360) + 180 * i),
                            dy = WHUtils.dy(b.y, 5, (b.time * (8 - (i % 2 != 0 ? 0.6f : 0))) + Mathf.randomSeed(b.id, 360) + 180 * i);
                    if (!Vars.headless)
                        Interval.trails[i].update(dx, dy, trailInterp.apply(b.fin()) * (1 + (trailSinMag > 0 ? Mathf.absin(Time.time, trailSinScl, trailSinMag) : 0)));
                    if (Interval.vs[i] != null) Interval.vs[i].set(dx, dy);
                }
            }

            @Override
            public void draw(Bullet b) {
                super.draw(b);
                float vel = Math.max(0, b.vel.len() / speed);
                float out = b.fout(12f / b.lifetime);

                if (!(b instanceof TrailBullet Interval)) return;
                float z = Draw.z();
                Draw.z(z - 1e-4f);
                if (Interval.trails[0] != null) {
                    Interval.trails[0].draw(trailColor, 2.5f * (1 - vel) * out);
                }
                if (Interval.vs[0] != null) {
                    Draw.color(trailColor);
                    Fill.circle(Interval.vs[0].x, Interval.vs[0].y, 2.5f * (1 - vel) * out);
                }
                Draw.z(z);
            }

            @Override
            public void drawTrail(Bullet b) {
                if (trailLength > 0 && b.trail != null) {
                    float z = Draw.z();
                    Draw.z(z - 1e-4f);
                    b.trail.draw(trailColor, 2.9f);
                    Draw.z(z);
                }
            }

            @Override
            public void init(Bullet b) {
                super.init(b);
                if (!(b instanceof TrailBullet Interval)) return;
                Interval.vs[0] = new Vec2();

            }

            @Override
            public @Nullable Bullet create(
                    @Nullable Entityc owner, @Nullable Entityc shooter, Team team, float x, float y, float angle, float damage, float velocityScl,
                    float lifetimeScl, Object data, @Nullable Mover mover, float aimX, float aimY, @Nullable Teamc target
            ) {
                TrailBullet bullet = TrailBullet.create();

                if (bullet.trails[0] != null) {
                    bullet.trails[0].clear();
                }
                return WHUtils.anyOtherCreate(bullet, this, shooter, owner, team, x, y, angle, damage, velocityScl, lifetimeScl, data, mover, aimX, aimY, target);
            }
        };

        CycloneMissleLauncherMissile2Frag = new BlackHoleBulletType() {
            {

                accColor = trailColor = hitColor = WHPal.SkyBlue;

                reloadMultiplier = 1 / 3f;
                pierceArmor = true;
                damage = 2100f;
                damageInterval = 10;
                maxAbsorbBulletDamage = 1200f;

                splashDamage = 16000f;
                splashDamageRadius = 240f;
                collidesAir = collidesGround = true;
                buildingDamageMultiplier = 0.3f;
                inRad = 85f;
                outRad = 240f;
                amount = 2;
                hitEffect = Fx.none;
                despawnSound = explosionTitan;
                despawnEffect = new MultiEffect(
                        WHFx.plasmaBurst(outRad),
                        WHFx.vortexRift(34f, outRad * 0.94f),
                        WHFx.trailHitSpark(44f, hitColor, 16, outRad * 1.12f, 2.2f, 13f),
                        WHFx.hitPoly(92f, Pal.darkishGray, hitColor, 30, outRad, 12f, 5, 90f).layer(Layer.blockOver));
                lifetime = 240;
                despawnShake = 7f;
                lightColor = hitColor;
                lightOpacity = 0.5f;

                bulletInterval = 5;
                intervalBullets = 1;

                fragOnHit = fragOnDespawn = fragOnAbsorb = false;
                pierceFragCap = 2;
                fragBullets = 10;
                fragSpread = 360f / fragBullets;
                fragRandomSpread = fragSpread * 0.75f;
                fragOffsetMin = 8f;
                fragOffsetMax = 18f;
                fragVelocityMin = 0.72f;
                fragVelocityMax = 1f;
                fragLifeMin = 0.9f;
                fragBullet = new CritBulletType((splashDamageRadius - fragOffsetMax) / 31f, 520f, name("energy-bullet")) {
                    {
                        critMultiplier = 1.5f;
                        keepVelocity = false;
                        despawnHit = true;
                        despawnEffect = Fx.none;
                        width = 14f;
                        height = 25f;
                        lifetime = 31f;
                        shrinkY = 0.12f;

                        frontColor = WHPal.SkyBlueF;
                        backColor = hitColor = lightColor = trailColor = WHPal.SkyBlue;
                        trailRotation = true;
                        trailInterval = 4f;
                        bloom = false;
                        trailLength = 12;
                        trailWidth = 3.6f;
                        trailEffect = new MultiEffect(
                                WHFx.square(16f, hitColor, 2, 15f, 2.8f).layer(Layer.bullet),
                                WHFx.hitSparkAng(18f, hitColor, frontColor, 4, 33f, 25f, 2f, 15f).baseRotation(180f).layer(Layer.bullet));

                        splashDamage = 320f;
                        splashDamageRadius = 35f;
                        buildingDamageMultiplier = 0.3f;
                        hitShake = 3.5f;
                        hitSound = Sounds.explosionPlasmaSmall;
                        hitSoundVolume = 0.38f;
                        hitSoundPitch = 0.82f;

                        float impact = splashDamageRadius;
                        hitEffect = new MultiEffect(
                                WHFx.vortexRift(26f, impact * 1.62f).baseRotation(64f),
                                WHFx.circleOut(7f, impact, 5f),
                                WHFx.hitSparkAng(24f, hitColor, frontColor, 10, impact * 1.84f, 52f, 2.5f, 23f),
                                WHFx.trailLighting(28f, hitColor, 3, impact * 1.9f, 5, 8f, 2.4f, 12f, false));
                    }

                    @Override
                    public void drawTrail(Bullet bullet) {
                        super.drawTrail(bullet);
                        float scale = Mathf.curve(bullet.fin(), 0f, 0.46f) * bullet.fout(0.16f);
                        float angle = bullet.rotation();
                        float length = 104f * scale;
                        float bend = Mathf.randomSeed(bullet.id, 28f, 49f) * scale;
                        Tmp.v1.set(bullet.x, bullet.y);
                        Tmp.v2.set(Tmp.v1);
                        for (int part = 1; part <= 12; part++) {
                            float along = part / 12f;
                            float offset = bend * along * along;
                            float width = 7f * Mathf.sinDeg(along * 180f) * scale;
                            Tmp.v3.trns(angle, -length * along, offset).add(bullet.x, bullet.y);
                            Tmp.v4.trns(angle, -length * along, offset + width).add(bullet.x, bullet.y);
                            Draw.color(frontColor, trailColor, along);
                            Draw.alpha(1f - along * 0.8f);
                            Fill.quad(Tmp.v1.x, Tmp.v1.y, Tmp.v2.x, Tmp.v2.y, Tmp.v4.x, Tmp.v4.y, Tmp.v3.x, Tmp.v3.y);
                            Tmp.v1.set(Tmp.v3);
                            Tmp.v2.set(Tmp.v4);
                        }
                        Draw.reset();
                    }
                };

                intervalBullet = new FlakBulletType(3f, 150f) {{
                    sprite = name("energy-bullet");
                    lifetime = 60f;
                    width = 8f;
                    height = 16f;
                    hitSize = 7f;
                    shrinkY = 0.15f;
                    hitColor = backColor = trailColor = lightColor = WHPal.SkyBlue;
                    frontColor = WHPal.SkyBlueF;
                    trailWidth = 2.1f;
                    trailLength = 12;
                    trailRotation = true;
                    trailInterval = 3f;
                    trailEffect = new MultiEffect(WHFx.smokeTrail,
                            WHFx.hitSparkAng(18f, hitColor, frontColor, 3, 19f, 18f, 1.5f, 8f)
                                    .baseRotation(180f).layer(layer));
                    homingPower = 0.2f;
                    homingDelay = 30f;
                    homingRange = 160f;
                    explodeRange = 50f;
                    explodeDelay = 0f;
                    flakInterval = 20f;
                    despawnShake = 1f;
                    buildingDamageMultiplier = 0.3f;
                    collidesGround = true;
                    splashDamage = 30f;
                    despawnEffect = Fx.none;
                    hitEffect = new MultiEffect(WHFx.square(22f, frontColor, 7, 18f, 2.5f).layer(layer),
                            WHFx.hitSparkAng(24f, hitColor, frontColor, 8, 45f, 32f, 1.8f, 13f).layer(layer));
                    fragBullets = 1;
                    fragSpread = fragRandomSpread = 0f;
                    fragBullet = new LaserBulletType(200f) {{
                        length = 60f;
                        lifetime = 13f;
                        width = 8f;
                        lengthFalloff = 0.68f;
                        sideLength = sideWidth = 0f;

                        pierceCap = 6;
                        pierceArmor = true;
                        buildingDamageMultiplier = 0.1f;

                        hitColor = WHPal.SkyBlue;
                        colors = new Color[]{hitColor.cpy().a(0.35f), hitColor, WHPal.SkyBlueF};
                        laserEffect = Fx.none;
                        hitEffect = new MultiEffect(
                                WHFx.square(22f, WHPal.SkyBlueF, 5, 18f, 3f).layer(layer),
                                WHFx.hitSparkAng(26f, hitColor, WHPal.SkyBlueF, 7, 31f, 30f, 1.7f, 12f).layer(layer));
                    }};
                }};
            }

            final Effect open = new MultiEffect(
                    WHFx.plasmaShock(24f, hitColor, outRad * 0.78f),
                    WHFx.vortexRift(22f, outRad * 0.65f),
                    WHFx.trailCircleHitSpark(54f, hitColor, 14, outRad * 0.77f, 1.8f, 14f).layer(Layer.bullet),
                    WHFx.hitSpark(38f, WHPal.SkyBlueF, 32, outRad * 0.82f, 2.6f, 28f).layer(Layer.bullet),
                    WHFx.squareIn(48f, hitColor, 32, outRad / Vars.tilesize, 5.5f));

            @Override
            public void init(Bullet bullet) {
                super.init(bullet);
                open.at(bullet.x, bullet.y, bullet.rotation(), hitColor);
                Effect.shake(11f, 18f, bullet);
                createFrags(bullet, bullet.x, bullet.y);
            }

            @Override
            public void draw(Bullet bullet) {
                super.draw(bullet);
                float spread = Mathf.curve(bullet.fin(), 0f, 42f / bullet.lifetime) * bullet.fout(fadeTime / bullet.lifetime);
                if (spread <= 0f) return;
                float previous = Draw.z();
                Draw.z(Layer.effect + 0.05f);
                LocalGlow.halo(bullet.x, bullet.y, inRad * 1.3f * spread, hitColor, spread * 0.66f);
                float collapse = bullet.fout(36f / bullet.lifetime);
                if (collapse < 1f) {
                    // 合拢前把外圈的碎片卷回去。
                    rand.setSeed(bullet.id);
                    int count = WHSettings.detailCount(32, 16);
                    for (int part = 0; part < count; part++) {
                        float turn = rand.random(360f) - collapse * rand.random(95f, 180f);
                        float radius = outRad * rand.random(0.52f, 1.14f) * collapse;
                        float size = rand.random(2f, 6f) * Mathf.curve(1f - collapse, 0f, 0.21f);
                        Tmp.v1.trns(turn, radius).add(bullet.x, bullet.y);
                        Draw.color(WHPal.SkyBlueF, hitColor, collapse);
                        Fill.square(Tmp.v1.x, Tmp.v1.y, size, turn + 45f);
                        Drawf.tri(Tmp.v1.x, Tmp.v1.y, size * 1.6f, size * 8f, turn - 65f * collapse);
                    }
                }
                int steps = WHSettings.detailCount(32, 18);
                float flow = 1f - bullet.time % 42f / 42f;
                for (int arm = 0; arm < 3; arm++) {
                    float phase = bullet.time * 3.6f + arm * 120f;
                    float innerX = 0f, innerY = 0f, outerX = 0f, outerY = 0f;
                    float lastEdge = 0f, lastRim = 0f;
                    for (int part = 0; part <= steps; part++) {
                        float along = (float) part / steps;
                        float angle = phase - along * 157f;
                        float radius = Mathf.lerp(inRad * 0.51f, outRad * 0.84f, along) * spread;
                        float width = Mathf.sinDeg(along * 180f) * inRad * 0.48f * spread;
                        float fade = spread * (1f - along) * Mathf.curve(along, 0f, 0.16f);
                        Tmp.v1.trns(angle, radius).add(bullet.x, bullet.y);
                        Tmp.v2.trns(angle, radius + width).add(bullet.x, bullet.y);
                        float rim = Tmp.c1.set(WHPal.SkyBlueF).lerp(hitColor, along).a(fade * 0.96f).toFloatBits();
                        float edge = Tmp.c2.set(hitColor).a(fade * 0.08f).toFloatBits();
                        if (part > 0) {
                            Fill.quad(innerX, innerY, lastRim, outerX, outerY, lastEdge,
                                    Tmp.v2.x, Tmp.v2.y, edge, Tmp.v1.x, Tmp.v1.y, rim);
                            float pulse = Mathf.curve(1f - Math.abs(along - flow), 0.76f, 1f);
                            if (pulse > 0f) {
                                Draw.color(WHPal.SkyBlueF, pulse * fade);
                                Lines.stroke(3.2f * pulse * spread);
                                Lines.line(innerX, innerY, Tmp.v1.x, Tmp.v1.y, false);
                            }
                            if (part % 2 != 0) {
                                WHEffectBloom.line(innerX, innerY, Tmp.v1.x, Tmp.v1.y, width * 0.48f, hitColor, fade * 0.96f);
                            }
                        }
                        innerX = Tmp.v1.x;
                        innerY = Tmp.v1.y;
                        outerX = Tmp.v2.x;
                        outerY = Tmp.v2.y;
                        lastRim = rim;
                        lastEdge = edge;
                    }
                }
                Draw.reset();
                Draw.z(previous);
            }

            @Override
            public void despawned(Bullet b) {
                super.despawned(b);
                if (b.absorbed || b.time < b.lifetime) return;
                createFrags(b, b.x, b.y);
                int bolts = 4;
                if (b instanceof BlackHole hole) bolts += Math.min(4, hole.enemyBullets.size / 4);
                PositionLightning.createRandomRange(b, splashDamageRadius, hitColor, false, 0f,
                        PositionLightning.WIDTH, 1, bolts, point -> {
                            Damage.damage(b.team, point.getX(), point.getY(), splashDamageRadius / 5f,
                                    splashDamage * 0.4f * b.damageMultiplier(), collidesAir, collidesGround);
                            WHFx.lightningSpark.at(point.getX(), point.getY(), 8f, hitColor);
                        });
            }
        };

        AnnihilateFrag = new DOTBulletType() {
            {
                Color f = WHPal.SkyBlueF.cpy().lerp(Color.sky, 0.3f);
                Color b = WHPal.SkyBlue.cpy().lerp(Color.sky, 0.12f);

                splashDamage = 1200;
                DOTDamage = 200;
                armorMultiplier = 2;
                splashDamageRadius = DOTRadius = 140;

                scaledSplashDamage = true;

                damageInterval = 6;
                lifetime = 200;
                speed = 0f;
                collides = collidesTiles = false;
                collidesAir = collidesGround = true;
                effect = status = WHStatusEffects.plasma;
                statusDuration = 60;

                effectTimer = 4;
                hitColor = trailColor = lightningColor = f;
                trailWidth = 5;
                fx = WHFx.square(60, f, 1, 10, 4);
                despawnEffect = new MultiEffect(
                        WHFx.generalExplosion(30, f, DOTRadius * 1.3f, 30, true),
                        WHFx.hitSpark(60, f, 40, DOTRadius, 1.2f, 8),
                        WHFx.sharpBlast(180, f, b, DOTRadius * 0.7f),
                        WHFx.trailCircleHitSpark(150, f, 20, DOTRadius * 1.5f, 2.5f, 40),
                        WHFx.plasmaBlast(180, f, 30, DOTRadius),
                        WHFx.plasmaBurst(DOTRadius)
                );
                intervalBullets = 2;
                bulletInterval = 5;
                intervalDelay = 20;
                intervalBullet = new LightningBulletType() {{
                    lightningColor = f;
                    lightningCone = 15f;
                    lightningLength = 10;
                    lightningLengthRand = 10;
                    damage = 60;
                    shieldDamageMultiplier = 0.1f;
                }};
            }

            @Override
            public void despawned(Bullet b) {
                super.despawned(b);
                if (!(b instanceof TrailBullet a)) return;
                createSplashDamage(b, b.x, b.y);
                PositionLightning.createRandomRange(b, b.team, b, DOTRadius * 1.2f, hitColor, Mathf.chanceDelta(0.5f),
                        0, 0, PositionLightning.WIDTH, 0, 12, hitPos -> {
                            Damage.damage(b.team, hitPos.getX(), hitPos.getY(), DOTRadius / 5, DOTDamage * b.damageMultiplier(), collidesAir, collidesGround);
                            WHFx.generalExplosion(30, hitColor, 10, 5, false).at(hitPos.getX(), hitPos.getY());
                        });

                float spacing = 10, rad = DOTRadius / 2;
                Vec2 vec = new Vec2().set(b);
                for (int k = 0; k < 8; k++) {
                    Time.run(k * spacing, () -> {
                        for (int j : Mathf.signs) {
                            Vec2 v = Tmp.v6.rnd(rad + Mathf.random(rad * 1.2f)).add(vec);
                            (j > 0 ? WHFx.chainLightningFade : WHFx.chainLightningFadeReversed).at(v.x, v.y, 12f, hitColor, vec);
                        }
                    });
                }
                if (a.surround.size > 0) {
                    for (Bullet e : a.surround) {
                        e.remove();
                    }
                }
            }

            @Override
            public void drawBullet(Bullet b) {
                float rad = b.fdata;
                for (int i = 0; i < 2; i++) {
                    float chance = Mathf.lerp(0.1f, 0.25f, b.fin());
                    if (Mathf.chanceDelta(chance)) {
                        Tmp.v1.rnd(rad);
                        if (WHSettings.effectEnabled()) fx.at(b.x + Tmp.v1.x, b.y + Tmp.v1.y);
                    }
                }
            }

            @Override
            public void init(Bullet b) {
                super.init(b);
                if (!(b instanceof TrailBullet Interval)) return;
                for (int i = 0; i < 4; i++) {
                    Interval.vs[i] = new Vec2();
                }
            }

            @Override
            public void update(Bullet b) {
                super.update(b);
                if (!(b instanceof TrailBullet)) return;
                updateTrail(b);
                updateSurroundBullet(b);

                if (b.fin() > 0.3f && Mathf.chanceDelta(b.fin() * 0.08f + 0.02)) {
                    Drawn.randFadeLightningEffect(b.x, b.y, DOTRadius * 1.5f, 15, hitColor, true);
                }

                Vec2 vec = new Vec2().set(b);
                if (Mathf.chanceDelta(0.06f)) {
                    WHFx.tentacleCorona(90, 50, 15, 1, 1, hitColor, hitColor)
                            .at(vec.x, vec.y, b.rotation(), hitColor);
                }

               /* if(b.fin() > 0.05f && Mathf.chanceDelta(b.fin() * 0.06f + 0.03f)){
                    Tmp.v1.rnd(DOTRadius / 4 * b.fin());
                    WHFx.shuttleLerp.at(b.x + Tmp.v1.x, b.y + Tmp.v1.y, Tmp.v1.angle(), hitColor,
                    Mathf.random(DOTRadius / 2.5f, DOTRadius / 1.8f) * (Mathf.curve(b.fin(Interp.pow2In), 0, 0.7f) + 2) / 3);
                }*/
            }

            @Override
            public void updateTrail(Bullet b) {
                super.updateTrail(b);
                if (!(b instanceof TrailBullet Interval)) return;
                for (int i = 0; i < 4; i++) {
                    if (!Vars.headless) {
                        if (Interval.trails[i] == null) Interval.trails[i] = new TrailF(22);
                        Interval.trails[i].length = 22;
                    }

                    Trail trail = Interval.trails[i];
                    Rand rand = new Rand(b.id + i);

                    float scl = rand.random(0.5f, 1f) * Mathf.sign(rand.range(1)) * (i + 1) / 1.5f;
                    float s = rand.random(0.5f, 1.1f);

                    Tmp.v1.trns(
                            Time.time * scl * rand.random(0.5f, 1.5f) + i * 360f / rand.random(360),
                            DOTRadius / 2 * (1.1f + 0.5f * i) * 0.75f
                    ).add(b).add(
                            Mathf.sinDeg(Time.time * scl * rand.random(0.75f, 1.25f) * s) * DOTRadius / 3 * (i * 0.125f + 1) * rand.random(-1.5f, 1.5f),
                            Mathf.cosDeg(Time.time * scl * rand.random(0.75f, 1.25f) * s) * DOTRadius / 3 * (i * 0.125f + 1) * rand.random(-1.5f, 1.5f)
                    );


                    if (!Vars.headless) {
                        trail.update(Tmp.v1.x, Tmp.v1.y, trailInterp.apply(b.fin()) * (1 + (trailSinMag > 0 ? Mathf.absin(Time.time, 4, 0.2f) : 0)));
                        Interval.vs[i].set(Tmp.v1);
                    }
                }
            }

            @Override
            public void draw(Bullet b) {
                super.draw(b);
                float fade = Mathf.curve(b.fin(Interp.smooth), 0f, 0.45f) * WHFx.fout(b.fin(Interp.pow2In), 0.15f);
                float in = Mathf.curve(b.fin(Interp.smooth), 0, 0.1f);
                Draw.color(hitColor);
                Draw.z(Layer.effect);
                Drawn.surround(b.id, b.x, b.y, 50, 8, 8, 10, in);
                Fill.circle(b.x, b.y, 30 * in);
                Lines.stroke(3f * fade);
                WHLines.circle(b.x, b.y, DOTRadius * fade);
                Draw.color(Pal.coalBlack.cpy());
                Draw.z(Layer.effect + 0.0001f);
                Fill.circle(b.x, b.y, (30 / 2f + 1.5f) * in);
                Draw.reset();
                float out = Mathf.curve(b.fin(), 0f, 0.12f) * b.fout(0.15f);
                if (!(b instanceof TrailBullet Interval)) return;

                for (int i = 0; i < 4; i++) {
                    if (!Vars.headless) {
                        Tmp.c1.set(hitColor).mul(1 + i * 0.005f).lerp(Color.white, 0.015f * i + Mathf.absin(4f, 0.3f));
                        if (Interval.trails[i] != null) {
                            Interval.trails[i].drawCap(Tmp.c1, trailWidth * out);
                            Interval.trails[i].draw(Tmp.c1, trailWidth * out);
                        }
                        if (Interval.vs[i] != null) {
                            Draw.color(Tmp.c1);
                            for (int a = 0; a < 4; a++) {
                                Drawf.tri(Interval.vs[i].x, Interval.vs[i].y,
                                        trailWidth * 1.1f * out, trailWidth * 3.2f * out, a * 90);
                            }
                            Draw.color(Pal.coalBlack.cpy());
                            for (int a = 0; a < 4; a++) {
                                Drawf.tri(Interval.vs[i].x, Interval.vs[i].y,
                                        trailWidth * 0.2f * out, trailWidth * 0.2f * 3 * out, a * 90);
                            }
                        }
                    }
                }
                Draw.reset();

               /* Draw.color(Pal.remove);
                Draw.z(Layer.effect+6);
                Lines.stroke(3);
                WHLines.circle(b.x, b.y, b.fdata);
                Draw.reset();*/

            }

            public final BulletType surroundBullet = new BasicBulletType() {
                {
                    Color f = WHPal.SkyBlueF.cpy().lerp(Color.sky, 0.3f);

                    sprite = name("cross-star");
                    spin = 2;

                    width = height = 24;
                    speed = 2f;

                    reflectable = false;
                    splashDamageRadius = 6 * 8;
                    scaledSplashDamage = true;
                    damage = splashDamage = 200;
                    pierceArmor = true;
                    homingRange = DOTRadius;
                    homingDelay = 18;
                    homingPower = 0.08f;

                    hitColor = trailColor = backColor = f;

                    trailWidth = 2;
                    trailLength = 9;

                    lifetime = 120;

                    buildingDamageMultiplier = 0.2f;

                    despawnEffect = new MultiEffect(
                            WHFx.square(60, f, 8, 30, 5),
                            WHFx.lineCircleOut(60, f, 30, 2));
                    hitSound = despawnSound = Sounds.explosion;
                }

                @Override
                public void update(Bullet b) {
                    updateTrail(b);
                    if (b.time < homingDelay) return;
                    updateHoming(b);
                    Teamc target = Units.closestTarget(b.team, b.x, b.y, splashDamageRadius / 4f,
                            e -> e != null && e.checkTarget(collidesAir, collidesGround) && !b.hasCollided(e.id),
                            t -> t != null && collidesGround && !b.hasCollided(t.id));

                    if (target != null) b.remove();
                }

                @Override
                public void updateHoming(Bullet b) {
                    Teamc target;
                    //home in on allies if possible
                    target = Units.closestTarget(b.team, b.x, b.y, homingRange,
                            e -> e != null && e.checkTarget(collidesAir, collidesGround) && !b.hasCollided(e.id),
                            t -> t != null && collidesGround && !b.hasCollided(t.id));

                    Teamc dateTarget = null;
                    if (b.data instanceof Teamc t) dateTarget = t;

                    if (target != null) {
                        b.vel.setAngle(Angles.moveToward(b.rotation(), b.angleTo(target), homingPower * Time.delta * 50f));
                    } else if (dateTarget != null) {
                        b.vel.setAngle(Angles.moveToward(b.rotation(), b.angleTo(dateTarget), homingPower * Time.delta * 50f));
                    }
                }

                @Override
                public void despawned(Bullet b) {
                    despawnSound.at(b);
                    createSplashDamage(b, b.x, b.y);
                    despawnEffect.at(b.x, b.y, splashDamageRadius, b.team.color);

                }
            };

            public final float surroundInterval = 10;

            public void updateSurroundBullet(Bullet b) {
                if (!(b instanceof TrailBullet a)) return;
                if (b.timer.get(3, surroundInterval)) {
                    a.surround.add(surroundBullet.create(b, b.team, b.x, b.y, b.rotation()));
                }

                if (a.surround.size > 0) {
                    for (Bullet e : a.surround) {
                        int ta = Mathf.randomSeed(e.id, 80, 150);
                        float tg = Mathf.randomSeed(e.id, 360);
                        float angle = b.time * 2 * (ta % 2 == 0 ? 1 : -1) + tg;
                        float tx = WHUtils.ellipseXY(b.x, b.y, ta, ta / 2.5f, tg, angle, 0);
                        float ty = WHUtils.ellipseXY(b.x, b.y, ta, ta / 2.5f, tg, angle, 1);
                        WHUtils.movePoint(e, tx, ty, 0.1f);
                        e.rotation(e.angleTo(tx, ty));
                        e.initVel(e.rotation(), 0);
                        e.time = 0;

                        Teamc target = Units.closestTarget(b.team, b.x, b.y, DOTRadius * 2,
                                en -> en != null && en.checkTarget(collidesAir, collidesGround),
                                Objects::nonNull);

                        if (target != null) {
                            e.data = target;
                            e.initVel(e.angleTo(target), 3);
                            a.surround.remove(e);
                        }
                    }
                }
            }

            @Override
            public @Nullable Bullet create(
                    @Nullable Entityc owner, @Nullable Entityc shooter, Team team, float x, float y, float angle, float damage, float velocityScl,
                    float lifetimeScl, Object data, @Nullable Mover mover, float aimX, float aimY, @Nullable Teamc target
            ) {
                TrailBullet bullet = TrailBullet.create();

                for (int i = 0; i < 4; i++) {
                    if (bullet.trails[i] != null) {
                        bullet.trails[i].clear();
                    }
                }
                bullet.surround.clear();
                return WHUtils.anyOtherCreate(bullet, this, shooter, owner, team, x, y, angle, damage, velocityScl, lifetimeScl, data, mover, aimX, aimY, target);
            }
        };

        mbc = new RailBulletType() {
            {
                hitColor = trailColor = WHItems.molybdenumAlloy.color.cpy().lerp(Pal.techBlue, 0.2f).lerp(Color.white, 0.2f);
                shootEffect = WHFx.instShoot(hitColor, Color.white);
                pierceEffect = hitEffect = WHFx.instHit(hitColor, false, 3, 20);
                smokeEffect = Fx.smokeCloud;

                damage = 200;
                splashDamageRadius = 24;
                splashDamage = 80;
                buildingDamageMultiplier = 0.2f;
                pierceDamageFactor = 1f;

                pointEffectSpace = 20;

                length = 120;
                hitShake = 6f;

                lineEffect = new MultiEffect(
                        new Effect(120, e -> {
                            if (!(e.data instanceof Vec2 v)) return;

                            Draw.z(Layer.effect);
                            color(e.color);
                            stroke(e.fout() * 3f);

                            Fx.rand.setSeed(e.id);
                            for (int i = 0; i < 7; i++) {
                                Fx.v.trns(e.rotation, Fx.rand.random(8f, v.dst(e.x, e.y) - 8f));
                                Lines.lineAngleCenter(e.x + Fx.v.x, e.y + Fx.v.y,
                                        e.rotation + e.finpow(), e.foutpowdown() * 20f * Fx.rand.random(0.5f, 1f) + 0.3f);
                            }

                            e.scaled(30, b -> {
                                float realLength = v.dst(e.x, e.y);

                                float baseLen = realLength * b.fin(Interp.pow2Out);
                                float cwidth = 30;
                                float compound = 1f;
                                Color[] colors = {hitColor.a(0.4f), hitColor.a(0.8f), hitColor, Color.white};
                                float lengthFalloff = 0.5f;

                                Tmp.v1.trns(e.rotation, baseLen).add(e.x, e.y);
                                Tmp.v2.trns(e.rotation, baseLen * b.fin(Interp.pow2Out)).add(e.x, e.y);

                                for (Color color : colors) {
                                    Draw.color(color);
                                    Lines.stroke((cwidth *= lengthFalloff) * b.fout());

                                    Lines.line(Tmp.v2.x, Tmp.v2.y, v.x, v.y, false);

                                    Fill.circle(Tmp.v2.x, Tmp.v2.y, (cwidth *= lengthFalloff) * b.fout());
                                    Drawf.tri(Tmp.v1.x, Tmp.v1.y, Lines.getStroke(), cwidth * 2f, e.rotation);

                                    compound *= lengthFalloff;
                                }
                                Draw.reset();
                                Drawf.light(b.x, b.y, Tmp.v1.x, Tmp.v1.y, cwidth * 1.4f * b.fout(), colors[0], 0.6f);
                            });

                        })
                );
            }

            public Effect moveTrailEffect = new Effect(25, e -> {
                if (!(e.data instanceof TrailEffectData data)) return;
                float resultLen = data.len;
                Trail trail = data.trail;
                Tmp.v1.trns(e.rotation, resultLen * e.fin()).add(e.x, e.y);
                Tmp.v2.trns(e.rotation, 0, Mathf.sin(e.fin() * resultLen + Mathf.randomSeed(e.id, 180f, 360f), resultLen / 8, 1) * 10f);
                float tx = Tmp.v1.x + Tmp.v2.x, ty = Tmp.v1.y + Tmp.v2.y;

                float size = 2.5f;
                if (!state.isPaused()) trail.update(tx, ty, size);
                Draw.color(e.color);
                Fill.circle(tx, ty, size * 2 * e.fout());
                trail.drawCap(e.color, size * e.fout());
                trail.draw(e.color, size * e.fout());
            });

            public class TrailEffectData {
                public float len;
                public Trail trail;

                public TrailEffectData(float length, Trail trail) {
                    this.len = length;
                    this.trail = trail;
                }
            }


            @Override
            public void init(Bullet b) {
                super.init(b);

                float resultLen = b.fdata;

                Tmp.v1.trns(b.rotation(), resultLen).add(b);
                if (despawnHit) {
                    hit(b, Tmp.v1.x, Tmp.v1.y);
                } else {
                    createUnits(b, Tmp.v1.x, Tmp.v1.y);
                }

                despawnEffect.at(Tmp.v1.x, Tmp.v1.y, b.rotation(), hitColor);

                despawnSound.at(Tmp.v1, 1f + Mathf.range(hitSoundPitchRange));

                for (int i = 0; i < 2; i++) {
                    TrailEffectData data = new TrailEffectData(b.fdata, new TrailF(12));
                    moveTrailEffect.at(b.x, b.y, b.rotation(), hitColor, data);
                }

                Effect.shake(despawnShake, despawnShake, Tmp.v1);
            }

            @Override
            public void hitEntity(Bullet b, Hitboxc entity, float health) {
                super.hitEntity(b, entity, health);
                if (entity instanceof Unit h) {
                    float shield = Math.max(h.shield() * 0.01f, 100f);
                    h.shield(h.shield() - shield);
                }
            }

            @Override
            public void despawned(Bullet b) {
            }
        };

        Air7MainWeaponFrag = new LightningLinkerBulletType() {
            {
                effectLightningChance = 0.1f;
                damage = 200;
                linkLightingDamage = 120;
                backColor = trailColor = lightColor = lightningColor = hitColor = WHPal.ShootOrange;
                size = 10;
                frontColor = WHPal.ShootOrangeLight;
                range = 400;
                spreadEffect = Fx.none;
                trailWidth = 4;
                trailLength = 20;
                speed = 4f;
                linkRange = 180f;
                maxHit = 10;
                drag = 0.007f;
                hitSound = explosionArtilleryShock;
                splashDamageRadius = 56f;
                splashDamage = lightningDamage = damage / 2;
                lifetime = 200;
                despawnEffect = Fx.none;
                hitEffect = new MultiEffect(
                        WHFx.generalExplosion(30, hitColor, splashDamageRadius, 10, true),
                        WHFx.sharpBlast(35.0F, hitColor, frontColor, splashDamageRadius));
                shootEffect = WHFx.hitSpark(60f, backColor, 30, splashDamageRadius, 2, 12f);
                smokeEffect = WHFx.hugeSmoke;
            }
        };

        RevengeBullet1 = new ApproachBullet() {
            {
                damage = splashDamage = 1;

                lifetime = 300;

                color = hitColor = Team.crux.color.cpy();
                despawnEffect = new MultiEffect(
                        WHFx.square(90, hitColor, 10, 60, 8)
                );

                trailEffect = WHFx.hitCircle(60, hitColor, hitColor, 2, 15, 5).layer(Layer.bullet - 0.001f);
                trailChance = 0.5f;

                shootEffect = WHFx.hitSpark(20, hitColor, 4, 30, 1, 8);

                reload = 300 / 3f - 5f;

                homingDelay = 60;
                homingRange = 300;
                shootType = new ShootHelix(4, 0.5f) {{
                    shots = 3;
                    shotDelay = 9f;
                }};

                speed = 3;

                bulletType = new CritBulletType(4, 200) {
                    {
                        hitColor = trailColor = frontColor = backColor = Team.crux.color.cpy();
                        lifetime = 300 / speed;
                        width = 10;
                        height = width * 2;
                        trailWidth = 1.5f;
                        trailLength = 10;

                        splashDamage = damage;
                        pierceCap = 3;
                        pierceBuilding = true;
                        splashDamageRadius = 40;

                        shootEffect = WHFx.hitSpark(20, hitColor, 4, 30, 1, 8);

                        despawnEffect = hitEffect = new MultiEffect(
                                WHFx.generalExplosion(10, hitColor, splashDamageRadius, 0, false),
                                WHFx.square(60, hitColor, 10, 60, 8),
                                WHFx.trailHitSpark(15, hitColor, 3, splashDamageRadius, 1.5f, 12)
                        );
                    }
                };
            }
        };

        RevengeBullet2 = new ApproachBullet() {
            {
                damage = splashDamage = 1;

                color = hitColor = Team.crux.color.cpy();
                despawnEffect = new MultiEffect(
                        WHFx.square(90, hitColor, 10, 60, 8)
                );

                trailEffect = WHFx.hitCircle(60, hitColor, hitColor, 2, 15, 5).layer(Layer.bullet - 0.001f);
                trailChance = 0.5f;

                shootEffect = WHFx.hitSpark(20, hitColor, 4, 30, 1, 8);

                reload = lifetime / 3f - 5f;

                homingDelay = 60;
                homingRange = 300;

                shootType = new ShootMulti(
                        new ShootPattern() {{
                            shots = 2;
                            shotDelay = 8f;
                        }},
                        new ShootSpread(4, 90) {
                            @Override
                            public void shoot(int totalShots, BulletHandler handler, @Nullable Runnable barrelIncrementer) {
                                for (int i = 0; i < shots; i++) {
                                    float angleOffset = i * spread - (shots - 1) * spread / 2f;
                                    handler.shoot(0, 0, angleOffset + 45f, firstShotDelay + shotDelay * i);
                                }
                            }
                        }
                );

                trailAmount = 4;
                trailWidth = 1.5f;
                trailUpdate = b -> {
                    for (int i = 0; i < trailAmount; i++) {
                        if (!Vars.headless) {
                            if (b.trails[i] == null) b.trails[i] = new TrailF(12);
                            b.trails[i].length = 12;
                            rand.setSeed(b.id);

                            float a = 13 * (1 + 0.4f * i), ang = rand.random(90);

                            float dx = WHUtils.ellipseXY(b.x, b.y, a, a / 2, ang, (Time.time / 2 * rand.random(0.7f, 1) * (8 - (i % 2 == 0 ? 0.6f : 0))) + Mathf.randomSeed(b.id, 360) + 90 * i, 0),
                                    dy = WHUtils.ellipseXY(b.x, b.y, a, a / 2, ang, (Time.time / 2 * rand.random(0.7f, 1) * (8 - (i % 2 == 0 ? 0.6f : 0))) + Mathf.randomSeed(b.id, 360) + 90 * i, 1);
                            if (!Vars.headless) b.trails[i].update(dx, dy, trailInterp.apply(b.fin()) * trailWidth);
                        }
                    }
                };

                speed = 3;

                bulletType = new CritBulletType(6, 230, name("pierce")) {
                    {
                        hitColor = trailColor = frontColor = backColor = Team.crux.color.cpy();
                        lifetime = 400 / speed;
                        width = 15;
                        height = width * 2;
                        trailWidth = 2;
                        trailLength = 10;

                        splashDamage = damage;
                        pierceArmor = true;
                        splashDamageRadius = 54;

                        homingPower = 0.1f;
                        homingRange = 100f;
                        homingDelay = 6;
                        followAimSpeed = 2;

                        shootEffect = WHFx.hitSpark(10, hitColor, 4, 30, 1, 8);

                        despawnEffect = hitEffect = new MultiEffect(
                                WHFx.generalExplosion(10, hitColor, splashDamageRadius, 8, false),
                                WHFx.square(60, hitColor, 10, 60, 8),
                                WHFx.trailHitSpark(10, hitColor, 10, splashDamageRadius, 1.5f, 8)
                        );
                    }
                };
            }
        };

        RevengeBullet3 = new ApproachBullet() {
            {
                damage = splashDamage = 1;

                color = hitColor = Team.crux.color.cpy();
                despawnEffect = new MultiEffect(
                        WHFx.square(60, hitColor, 10, 30, 6),
                        WHFx.generalExplosion(8, hitColor, 20, 30, false)
                );

                trailEffect = WHFx.hitCircle(60, hitColor, hitColor, 2, 15, 5).layer(Layer.bullet - 0.001f);
                trailChance = 0.5f;

                shootEffect = WHFx.hitSpark(20, hitColor, 4, 30, 1, 8);

                reload = lifetime;
                rotateSpeed = 5;

                homingDelay = 60;
                homingRange = 250;

                speed = 3;

                shootY = 20;

                trailAmount = 3;
                trailWidth = 2;
                trailUpdate = b -> {
                    for (int i = 0; i < trailAmount - 1; i++) {
                        if (!Vars.headless) {
                            if (b.trails[i] == null) b.trails[i] = new TrailF(15);
                            b.trails[i].length = 15;
                            rand.setSeed(b.id);

                            float dx = WHUtils.dx(b.x, 20, (Time.time / 2 * rand.random(0.7f, 1) * (8 - (i % 2 == 0 ? 0.6f : 0))) + Mathf.randomSeed(b.id, 360) + 180 * i),
                                    dy = WHUtils.dy(b.y, 20, (Time.time / 2 * rand.random(0.7f, 1) * (8 - (i % 2 != 0 ? 0.6f : 0))) + Mathf.randomSeed(b.id, 360) + 180 * i);
                            if (!Vars.headless) b.trails[i].update(dx, dy, trailInterp.apply(b.fin()) * trailWidth);
                        }
                    }
                    if (!Vars.headless) {
                        if (b.trails[2] == null) b.trails[2] = new TrailF(10);
                        b.trails[2].length = 10;
                        rand.setSeed(b.id);

                        float a = 13 * (1 - Mathf.absin(8, 0.3f)), ang = rand.random(90);

                        float dx = WHUtils.ellipseXY(b.x, b.y, a, a / 2, ang, (Time.time / 2 * rand.random(0.7f, 1)) + Mathf.randomSeed(b.id, 360) + 45, 0),
                                dy = WHUtils.ellipseXY(b.x, b.y, a, a / 2, ang, (Time.time / 2 * rand.random(0.7f, 1)) + Mathf.randomSeed(b.id, 360) + 45, 1);
                        if (!Vars.headless) b.trails[2].update(dx, dy, trailInterp.apply(b.fin()) * trailWidth);
                    }
                };

                bulletType = new LightingContinuousLaserBullet(3000 / 10f) {{

                    pierceArmor = true;
                    damageInterval = 6f;
                    pierceCap = 4;
                    hitColor = lightColor = Team.crux.color.cpy().cpy();

                    lifetime = 350;
                    length = 250;

                    width = 6;

                    rings = 2;
                    ringSpacing = 20f;

                    colors = new Color[]{hitColor.cpy().a(0.4f), hitColor.cpy().a(0.6f), hitColor.cpy().a(0.8f), Pal.coalBlack};

                    smokeEffect = Fx.shootSmallSmoke;
                    despawnEffect = hitEffect = Fx.hitMeltdown;
                }};
            }
        };

        RevengeBullet4 = new ApproachBullet() {
            {
                damage = splashDamage = 800;
                splashDamageRadius = 80;
                lifetime = 300;
                buildingDamageMultiplier = 2;

                color = hitColor = Team.crux.color.cpy();
                despawnEffect = new MultiEffect(
                        WHFx.generalExplosion(60, hitColor, splashDamageRadius, 10, false),
                        WHFx.sharpBlast(60, hitColor, hitColor, splashDamageRadius),
                        WHFx.circleOut(60, hitColor, splashDamageRadius)
                );

                trailEffect = WHFx.hitCircle(60, hitColor, hitColor, 2, 15, 5).layer(Layer.bullet - 0.001f);
                trailChance = 0.5f;

                shootEffect = WHFx.hitSpark(20, hitColor, 4, 30, 1, 8);

                reload = 300 / 2f - 5f;

                homingDelay = 60;
                homingRange = 250;

                speed = 2.5f;

                trailAmount = 3;
                trailWidth = 2;
                trailUpdate = b -> {
                    for (int i = 0; i < trailAmount; i++) {
                        if (!Vars.headless) {
                            if (b.trails[i] == null) b.trails[i] = new TrailF(12);
                            b.trails[i].length = 12;
                            rand.setSeed(b.id);

                            float a = 15 * (1 + 0.4f * i), ang = rand.random(90);

                            float dx = WHUtils.ellipseXY(b.x, b.y, a, a / 2, ang, (Time.time / 2 * rand.random(0.7f, 1) * (8 - (i % 2 == 0 ? 0.6f : 0))) + Mathf.randomSeed(b.id, 360) + 90 * i, 0),
                                    dy = WHUtils.ellipseXY(b.x, b.y, a, a / 2, ang, (Time.time / 2 * rand.random(0.7f, 1) * (8 - (i % 2 == 0 ? 0.6f : 0))) + Mathf.randomSeed(b.id, 360) + 90 * i, 1);
                            if (!Vars.headless) b.trails[i].update(dx, dy, trailInterp.apply(b.fin()) * trailWidth);
                        }
                    }
                };

                bulletType = new MultiTrailBulletType(6, 300, name("energy-bullet")) {{

                    width = 9;
                    height = width * 2.5f;

                    lifetime = 380 / speed;//360
                    keepVelocity = false;
                    splashDamage = damage;
                    splashDamageRadius = 64f;
                    frontColor = WHPal.ShootOrangeLight;
                    lightningColor = lightColor = hitColor = trailColor = backColor = Team.crux.color.cpy();

                    lightning = 3;
                    lightningLength = 6;
                    lightningLengthRand = 8;
                    lightningDamage = 50;

                    hittable = false;

                    offset = 1;
                    subTrails = 3;
                    trailLength = 20;
                    subTrailWidth = 1.5f;
                    trailWidth = width / 3f;

                    shootEffect = new MultiEffect(
                            WHFx.instShoot(hitColor, hitColor)
                    );

                    hitEffect = new MultiEffect(
                            WHFx.trailCircleHitSpark(30, hitColor, 12, 70, 1.5f, 10f),
                            WHFx.hitPoly(30, hitColor, hitColor, 10, 64, 5, 6, 45),
                            WHFx.generalExplosion(10, hitColor, splashDamageRadius * 0.45f, 6, true),
                            WHFx.instHit(hitColor, true, 3, splashDamageRadius)
                    );

                    despawnEffect = new MultiEffect(
                            WHFx.circleOut(60, hitColor, splashDamageRadius),
                            WHFx.instRotation(60, hitColor, splashDamageRadius * 1.5f, 45, true),
                            WHFx.hitSpark(20, hitColor, 10, splashDamageRadius, 1.5f, 10)
                    );

                    fragBullets = 3;
                    fragBullet = new CritBulletType(3, 150, name("cross-star")) {{
                        width = height = 14;
                        shrinkX = shrinkY = 1;
                        trailLength = 5;
                        trailWidth = 2;
                        drag = 0.02f;
                        lifetime = 32;
                        splashDamage = damage;
                        splashDamageRadius = 40;
                        spin = 3;
                        frontColor = lightningColor = lightColor = hitColor = trailColor = backColor = Team.crux.color.cpy();

                        hitEffect = despawnEffect = new MultiEffect(
                                WHFx.generalExplosion(10, hitColor, splashDamageRadius, 5, false),
                                WHFx.circleOut(30, hitColor, splashDamageRadius),
                                WHFx.instRotation(30, hitColor, splashDamageRadius * 0.8f, 90, false),
                                WHFx.hitPoly(30, hitColor, hitColor, 5, splashDamageRadius, 4, 5, 45),
                                WHFx.trailCircleHitSpark(30, hitColor, 5, splashDamageRadius, 1f, 6)
                        );
                    }};

                }};
            }
        };

        DarkLighting = new CritBulletType(0.001f, -1) {
            {
                critChance = 0.05f;
                critMultiplier = 1.75f;
                lifetime = 30;
                lightColor = hitColor = WHPal.BossColor;
                hitEffect = WHFx.hitSpark(30, hitColor, 4, 20, 1, 6);
                despawnEffect = Fx.none;
                status = StatusEffects.shocked;
                statusDuration = 10f;
                hittable = false;
            }

            @Override
            public void draw(Bullet b) {

                float len = 16f, ang = b.rotation() + 90;
                Draw.color(hitColor);
                for (int i : Mathf.signs) {
                    WHFill.tri(b.x, b.y, len / 5 * b.fout() * (Mathf.absin(0.8f, 0.07f) + 1),
                            len * Interp.pow10Out.apply(Mathf.curve(b.fin(), 0, 0.7f)) * (Mathf.absin(0.8f, 0.12f) + 1) * b.fout(0.2f),
                            ang + i * 90);
                }

                Draw.color(Pal.coalBlack);
                float scl = len * 0.7f;
                Draw.z(WHFx.EFFECT_BOTTOM);
                for (int i : Mathf.signs) {
                    WHFill.tri(b.x, b.y, scl / 5 * b.fout() * (Mathf.absin(0.8f, 0.07f) + 1),
                            scl * Interp.pow10Out.apply(Mathf.curve(b.fin(), 0, 0.7f)) * (Mathf.absin(0.8f, 0.12f) + 1) * b.fout(0.2f),
                            ang + i * 90);
                }
                Draw.z(EFFECT_MASK);
                for (int i : Mathf.signs) {
                    WHFill.tri(b.x, b.y, scl / 5 * b.fout() * (Mathf.absin(0.8f, 0.07f) + 1),
                            scl * Interp.pow10Out.apply(Mathf.curve(b.fin(), 0, 0.7f)) * (Mathf.absin(0.8f, 0.12f) + 1) * b.fout(0.2f),
                            ang + i * 90);
                }
            }
        };

        GeminiBullet1 = new ApproachBullet() {
            {
                damage = splashDamage = 400;

                color = hitColor = Team.crux.color.cpy();
                despawnEffect = new MultiEffect(
                        new Effect(30, e -> {
                            float size = 30;
                            z(EFFECT_MASK);
                            color(color);
                            Fill.circle(e.x, e.y, size * Interp.pow3Out.apply(e.fout()));
                            z(EFFECT_BOTTOM);
                            color(Pal.coalBlack);
                            Fill.circle(e.x, e.y, size * 0.7f * Interp.pow3Out.apply(e.fout()));
                            z(EFFECT_MASK);
                            color(Pal.coalBlack);
                            Fill.circle(e.x, e.y, size * 0.7f * Interp.pow3Out.apply(e.fout()));
                        }),
                        WHFx.instHit(hitColor, true, 6, 90),
                        WHFx.square(60, hitColor, 20, 70, 6),
                        WHFx.circleOut(60, hitColor, 90),
                        WHFx.generalExplosion(60, hitColor, 90, 30, false)
                );

                trailEffect = WHFx.hitCircle(60, hitColor, hitColor, 2, 15, 5).layer(Layer.bullet - 0.001f);
                trailChance = 0.5f;

                shootEffect = WHFx.instRotation(20, hitColor, 100, 90, true);

                reload = lifetime = 500;
                rotateSpeed = 1;

                speed = 5;
                ownerVelocityScale = 0.75f;
                followOwnerVelocity = true;
                shootAngleFollowsOwner = true;
                continuousAimOwner = true;

                float ra = homingRange = 550;

                shootY = 34f;

                approach = b -> {
                };

                drawer = b -> {
                    float margin = 20f / b.lifetime;
                    float fade = Mathf.curve(b.fin(), 0f, margin) * b.fout(margin);

                    float radius = 22 * fade;

                    Color c = Team.crux.color.cpy();

                    Tmp.v1.set(b);
                    float ex = Tmp.v1.x, ey = Tmp.v1.y;

                    Draw.z(Layer.effect - 0.0001f);
                    Draw.color(c.cpy().lerp(Color.white, 0.5f));
                    Fill.circle(ex, ey, (radius + Mathf.absin(Time.time, 10, radius / 4f)) * 0.72f);
                    Draw.color(c);
                    Drawn.surround(b.id, b.x, b.y, 50, 5, 5, 7.5f, fade);
                    Fill.circle(ex, ey, (radius + Mathf.absin(Time.time, 10, radius / 4f)));
                    float ang = Time.time * 1.5f;
                    for (int i : Mathf.signs) {
                        WHUtils.tri(ex, ey, radius / 3f, radius * 2.35f, ang + 90 * i);
                    }
                    ang *= -1.5f;
                    for (int i : Mathf.signs) {
                        WHUtils.tri(ex, ey, radius / 4f, radius * 1.85f, ang + 90 * i);
                    }

                    Draw.z(EFFECT_MASK);
                    Draw.color(Color.black);
                    Fill.circle(ex, ey, (radius + Mathf.absin(Time.time, 10, radius / 4f)) * 0.7f);
                    Draw.z(WHFx.EFFECT_BOTTOM);
                    Draw.color(Color.black);
                    Fill.circle(ex, ey, (radius + Mathf.absin(Time.time, 10, radius / 4f)) * 0.7f);
                    Draw.z(Layer.effect);
                };

                trailAmount = 4;
                trailWidth = 2;
                trailUpdate = b -> {
                    if (Vars.headless) return;

                    for (int i = 0; i < trailAmount - 2; i++) {
                        Trail trail = b.trails[i];
                        if (trail == null) trail = b.trails[i] = new TrailF(15);
                        trail.length = 15;
                        rand.setSeed(b.id);

                        float dx = WHUtils.dx(b.x, 40, (Time.time / 2 * rand.random(0.7f, 1.4f) * (8 - (i % 2 == 0 ? 0.6f : 0))) + Mathf.randomSeed(b.id, 360) + 180 * i),
                                dy = WHUtils.dy(b.y, 40, (Time.time / 2 * rand.random(0.7f, 1.4f) * (8 - (i % 2 != 0 ? 0.6f : 0))) + Mathf.randomSeed(b.id, 360) + 180 * i);
                        trail.update(dx, dy, trailInterp.apply(b.fin()) * trailWidth);
                    }
                    for (int i = 2; i < trailAmount; i++) {
                        Trail trail = b.trails[i];
                        if (trail == null) trail = b.trails[i] = new TrailF(15);
                        trail.length = 15;
                        rand.setSeed(b.id);

                        float a = rand.random(80, 150) * (1 - Mathf.absin(8, 0.1f)), ang = rand.random(90);
                        float dx = WHUtils.ellipseXY(b.x, b.y, a, a / 2, ang, (Time.time * rand.random(0.7f, 1)) + Mathf.randomSeed(b.id, 360) + 45, 0),
                                dy = WHUtils.ellipseXY(b.x, b.y, a, a / 2, ang, (Time.time * rand.random(0.7f, 1)) + Mathf.randomSeed(b.id, 360) + 45, 1);
                        trail.update(dx, dy, trailInterp.apply(b.fin()) * trailWidth);
                    }
                };

                bulletType = new LightingContinuousLaserBullet(5000 / 10f) {
                    {

                        pierceArmor = true;
                        damageInterval = 6f;
                        pierceCap = 3;
                        hitColor = lightColor = WHPal.BossColor.cpy();

                        lifetime = 350;
                        length = ra;

                        width = 16;

                        divisions = 20;
                        rings = 1;
                        ringSpacing = 20f;
                        particleLayerOffset = 11;

                        frontLength = backLength = 45f;

                        colors = new Color[]{hitColor.cpy().a(0.4f), hitColor.cpy().a(0.7f), hitColor, hitColor.cpy().lerp(Color.white, 0.3f)
                                , Pal.coalBlack.cpy(), Pal.coalBlack.cpy()};

                        smokeEffect = Fx.shootSmallSmoke;
                        despawnEffect = hitEffect = Fx.hitMeltdown;
                    }

                    @Override
                    public void draw(Bullet b) {
                        super.draw(b);
                        if (!(b instanceof LCLBullet data)) return;
                        float margin = fadeTime / b.lifetime;
                        float fadeIn = margin > 0f ? Mathf.curve(b.fin(), 0f, margin) : 1f;
                        float fade = margin > 0f ? fadeIn * b.fout(margin) : 1f;
                        float rot = b.rotation() + data.rotation;
                        float realLength = WHUtils.findLaserPierceLength2(b, pierceCap, laserAbsorb, length * fadeIn, rot);
                        float sinWidth = Mathf.absin(Time.time, oscScl, oscMag);
                        Tmp.v4.trns(rot, realLength - 10);

                        for (int i = 0; i < 3; i++) {
                            float phaseShift = (Mathf.PI2 / 3) * i;
                            GeminiUnit.drawSingleLinkCurve(b.x, b.y, Tmp.v4.x + b.x, Tmp.v4.y + b.y, b.id + i,
                                    2 * fade, hitColor, 0.8f, phaseShift, (width - 5) / 2f);
                        }

                        Draw.color(Tmp.c2.set(colors[colors.length - 1]).mul(1f + Mathf.absin(Time.time, 1f, 0.1f)));

                        float colorFin = 1;
                        float baseStroke = Mathf.lerp(strokeFrom, strokeTo, colorFin);
                        float stroke = (width + sinWidth) * fade * baseStroke;
                        float ellipseLenScl = 1;

                        Draw.z(WHFx.EFFECT_BOTTOM);
                        Lines.stroke(stroke);
                        Lines.lineAngle(b.x, b.y, rot, Math.max(0, realLength - frontLength), false);

                        //back ellipse
                        Drawf.flameFront(b.x, b.y, divisions, rot + 180f, backLength, stroke / 2f);

                        //front ellipse
                        Tmp.v1.trnsExact(rot, Math.max(0, realLength - frontLength));
                        Drawf.flameFront(b.x + Tmp.v1.x, b.y + Tmp.v1.y, divisions, rot, frontLength * ellipseLenScl, stroke / 2f);

                        Draw.z(EFFECT_MASK);
                        Draw.color(Tmp.c3.set(colors[colors.length - 1]).mul(1f + Mathf.absin(Time.time, 1f, 0.1f)));

                        Lines.stroke(stroke);
                        Lines.lineAngle(b.x, b.y, rot, Math.max(0, realLength - frontLength), false);

                        //back ellipse
                        Drawf.flameFront(b.x, b.y, divisions, rot + 180f, backLength, stroke / 2f);

                        //front ellipse
                        Tmp.v1.trnsExact(rot, Math.max(0, realLength - frontLength));
                        Drawf.flameFront(b.x + Tmp.v1.x, b.y + Tmp.v1.y, divisions, rot, frontLength * ellipseLenScl, stroke / 2f);
                    }
                };
            }

            @Override
            public void update(AB b) {
                super.update(b);
                if (Mathf.chanceDelta(0.05f) && b.vel.len() < 0.8f && b.fin() < 0.8f) {
                    WHFx.tentacleCorona(120, 50, 17, 1, 0.2f, null, null)
                            .layer(WHFx.EFFECT_BOTTOM - 0.01f).at(b.x, b.y, Mathf.random(360), hitColor, b);
                }
            }
        };

        GeminiBullet2 = new ApproachBullet() {
            {
                damage = splashDamage = 1;

                lifetime = 120;

                color = hitColor = WHPal.BossColor;
                despawnEffect = new MultiEffect(
                        WHFx.square(90, hitColor, 10, 60, 8)
                );

                trailEffect = WHFx.hitCircle(60, hitColor, hitColor, 2, 15, 5).layer(Layer.bullet - 0.001f);
                trailChance = 0.5f;

                shootEffect = new MultiEffect(
                        WHFx.shuttle(90, Pal.coalBlack, hitColor, true, 50, 90)
                );


                reload = 60;

                homingDelay = 10;
                homingRange = 600;
                shootType.firstShotDelay = 40;

                speed = 4;
                rotateSpeed = 100;

                approach = b -> {
                };

                drawer = b -> {
                    float margin = 15f / b.lifetime;
                    float fade = Mathf.curve(b.fin(), 0f, margin) * b.fout(margin);

                    float radius = 15 * fade;

                    Color c = hitColor;

                    Tmp.v1.set(b);
                    float ex = Tmp.v1.x, ey = Tmp.v1.y;

                    Draw.z(Layer.effect - 0.0001f);
                    if (b.owner instanceof Unit u) {
                        Tmp.v2.trns(u.angleTo(b), u.hitSize());
                        GeminiUnit.drawSingleLinkCurve(u.x + Tmp.v2.x, u.y + Tmp.v2.y, b.x, b.y, b.id, 3 * fade, hitColor, 0.7f * fade, 3);
                    }
                    Draw.color(c.cpy().lerp(Color.white, 0.5f));
                    Fill.circle(ex, ey, (radius + Mathf.absin(Time.time, 10, radius / 4f)) * 0.72f);
                    Draw.color(c);
                    Fill.circle(ex, ey, (radius + Mathf.absin(Time.time, 10, radius / 4f)));
                    float ang = Time.time * 1.5f;
                    for (int i : Mathf.signs) {
                        WHUtils.tri(ex, ey, radius / 3f, radius * 2.35f, ang + 90 * i);
                    }
                    ang *= -1.5f;
                    for (int i : Mathf.signs) {
                        WHUtils.tri(ex, ey, radius / 4f, radius * 1.85f, ang + 90 * i);
                    }

                    Draw.z(EFFECT_MASK);
                    Draw.color(Color.black);
                    Fill.circle(ex, ey, (radius + Mathf.absin(Time.time, 10, radius / 4f)) * 0.7f);
                    Draw.z(WHFx.EFFECT_BOTTOM);
                    Draw.color(Color.black);
                    Fill.circle(ex, ey, (radius + Mathf.absin(Time.time, 10, radius / 4f)) * 0.7f);
                    Draw.z(Layer.effect);
                };

                bulletType = new LightingLaserBulletType(1200) {
                    {
                        Color color = hitColor = lightningColor = WHPal.BossColor.cpy();
                        chargeEffect = new MultiEffect(
                                WHFx.trailCharge2(shootType.firstShotDelay, hitColor, 15, 2, 100, 5),
                                WHFx.trailCharge(shootType.firstShotDelay, hitColor, 15, 2, 100, 5),
                                WHFx.genericCharge(shootType.firstShotDelay, hitColor, 5, 60).followParent(true));

                        lifetime = 60;
                        length = 1000;
                        width = 100;
                        sideAngle = 90;
                        sideLength = 15;
                        pierceCap = 16;
                        keepVelocity = true;
                        lightningSpacing = 50;
                        trailEffect = WHFx.shuttle(20, hitColor, Pal.coalBlack, true, 70, -1);

                        colors = new Color[]{color.a(0.4f), color.a(0.7f), color, Pal.coalBlack};

                        shootEffect = new MultiEffect(
                                WHFx.instRotation(120, hitColor, 100, 90, true),
                                WHFx.hitSpark(120, hitColor, 30, 100, 1.5f, 10),
                                WHFx.shoot3DWave(120, hitColor, 100, 12)
                        );

                        fragOnHit = true;
                        fragBullets = 1;
                        fragBullet = new SizeDamageBullet() {
                            {
                                sizeDamageCreate.lightning = 2;
                                sizeDamageCreate.lightningDamage = 12;
                                sizeDamageCreate.lightningLength = 10;
                                damageInterp = Interp.linear;

                                lifetime = 40;
                                hitSizeDamage = 100;
                                maxHitSizeScale = 6 * 8 * 8;
                                maxDamageMultiple = 7;
                                hitSizeLightingScale = 8;
                                splashDamageRadius = 10;

                                hitColor = lightningColor = trailColor = WHPal.BossColor;
                                trailLength = 12;
                                trailWidth = 2;
                                trailChance = 0.01f;
                                despawnEffect = hitEffect = none;
                            }

                            @Override
                            public void draw(Bullet b) {
                                //none
                            }

                            @Override
                            public void dynamicHitEffect(Sized s, Seq<Sized> data, Bullet b) {
                                float size = Math.min(s.hitSize(), 40);
                                if (Mathf.chance(0.32) || data.size < 8) {
                                    float sd = Mathf.random(size * 2f, size * 4);
                                    WHFx.shuttle(30, hitColor, Pal.coalBlack, true, 1, 1)
                                            .at(s.getX() + Mathf.range(size), s.getY() + Mathf.range(size), Mathf.chance(0.5) ? 45 : 135, hitColor, sd);
                                }
                            }
                        };
                    }


                    @Override
                    public void draw(Bullet b) {
                        super.draw(b);
                        float realLength = b.fdata;

                        float f = Mathf.curve(b.fin(), 0f, 0.2f);
                        float baseLen = realLength * f;
                        float cwidth = width;
                        float compound = 1f;
                        compound *= Mathf.pow(lengthFalloff, colors.length - 1);
                        Draw.z(EFFECT_BOTTOM);
                        Draw.color(colors[colors.length - 1]);
                        Lines.stroke((cwidth *= compound) * b.fout());
                        Lines.lineAngle(b.x, b.y, b.rotation(), baseLen, false);
                        Tmp.v1.trns(b.rotation(), baseLen);
                        Drawf.tri(b.x + Tmp.v1.x, b.y + Tmp.v1.y, Lines.getStroke(), cwidth * 2f + width / 2f, b.rotation());

                        Fill.circle(b.x, b.y, 1f * cwidth * b.fout());
                        for (int i : Mathf.signs) {
                            Drawf.tri(b.x, b.y, sideWidth * b.fout() * cwidth, sideLength * compound, b.rotation() + sideAngle * i);
                        }
                        Draw.z(EFFECT_MASK);
                        Draw.color(colors[colors.length - 1]);
                        Lines.stroke((cwidth *= compound) * b.fout());
                        Lines.lineAngle(b.x, b.y, b.rotation(), baseLen, false);
                        Tmp.v1.trns(b.rotation(), baseLen);
                        Drawf.tri(b.x + Tmp.v1.x, b.y + Tmp.v1.y, Lines.getStroke(), cwidth * 2f + width / 2f, b.rotation());

                        Fill.circle(b.x, b.y, 1f * cwidth * b.fout());
                        for (int i : Mathf.signs) {
                            Drawf.tri(b.x, b.y, sideWidth * b.fout() * cwidth, sideLength * compound, b.rotation() + sideAngle * i);
                        }
                    }

                    @Override
                    public void init(Bullet b) {
                        float resultLength = Damage.collideLaser(b, length, largeHit, laserAbsorb, pierceCap), rot = b.rotation();
                        PositionLightning.createEffect(b, b.fdata * 0.95f, b.rotation(), lightningColor, 3, Mathf.random(2, 3));
                        addRectPathDistortion(b, b.rotation());

                        for (float i = 0; i <= resultLength; i += lightningSpacing) {
                            float cx = b.x + Angles.trnsx(rot, i),
                                    cy = b.y + Angles.trnsy(rot, i);
                            if (b.isAdded() && b.type == this) {
                                trailEffect.at(cx, cy, rot, hitColor, b);
                            }
                        }
                    }
                };
            }

            @Override
            public void init(AB b) {
                super.init(b);
                b.find = true;
            }
        };

        GeminiBullet3 = new MultiTrailBulletType(15, 500, name("pierce")) {
            {
                width = 12;
                height = width * 2.5f;

                lifetime = 10 * 60f;
                keepVelocity = false;
                splashDamage = damage;
                splashDamageRadius = 90;

                lightningColor = lightColor = hitColor = trailColor = backColor = WHPal.BossColor;

                shootEffect = WHFx.instShoot(hitColor, hitColor);

                frontColor = Pal.coalBlack;

                lightning = 8;
                lightningLength = 6;
                lightningLengthRand = 8;
                lightningDamage = 50;
                lightningType = WHBulletsOther.DarkLighting;

                hittable = false;

                offset = 10;
                subTrails = 3;
                trailLength = 12;
                subTrailWidth = 1.5f;
                trailWidth = width / 3f;

                despawnShake = 10;

                shootEffect = none;

                hitEffect = new MultiEffect(
                        WHFx.trailCircleHitSpark(60, hitColor, 12, splashDamageRadius + 10, 1.5f, 10f),
                        WHFx.instHit(hitColor, true, 3, splashDamageRadius * 2)
                );

                fragOnHit = true;
                fragBullets = 1;
                fragBullet = new SizeDamageBullet() {
                    {
                        sizeDamageCreate.lightning = 3;
                        sizeDamageCreate.lightningDamage = 12;
                        sizeDamageCreate.lightningLength = 10;
                        sizeDamageCreate.lightningType = DarkLighting;
                        damageInterp = Interp.linear;

                        lifetime = 20;
                        maxDamageMultiple = 4;
                        hitSizeDamage = 200;
                        maxHitSizeScale = 6 * 8 * 8;
                        hitSizeLightingScale = 10;
                        splashDamageRadius = 10f;

                        hitColor = lightningColor = trailColor = WHPal.BossColor;
                        trailLength = 12;
                        trailWidth = 2;
                        trailChance = 0.01f;
                        despawnEffect = hitEffect = none;
                    }

                    @Override
                    public void draw(Bullet b) {
                        //none
                    }

                    @Override
                    public void dynamicHitEffect(Sized s, Seq<Sized> data, Bullet b) {
                        float size = Math.min(s.hitSize(), 50);
                        if (Mathf.chance(0.32) || data.size < 8) {
                            float sd = Mathf.random(size * 3f, size * 12f);
                            WHFx.shuttleDark.at(s.getX() + Mathf.range(size),
                                    s.getY() + Mathf.range(size), b.rotation(), WHPal.BossColor, sd);
                        }
                    }
                };
            }

            @Override
            public void update(Bullet b) {
                super.update(b);

                Teamc lockTarget = null;
                if (b instanceof GeminiLockBullet data) {
                    Teamc initTarget = data.lockTarget;
                    if (initTarget != null && !Units.invalidateTarget(initTarget, b.team, b.x, b.y, Float.MAX_VALUE)) {
                        lockTarget = initTarget;
                    }
                }
                if (lockTarget == null) {
                    lockTarget = Units.closestTarget(
                            b.team, b.x, b.y, 520f,
                            e -> e != null && e.checkTarget(collidesAir, collidesGround) && !b.hasCollided(e.id),
                            t -> t != null && collidesGround && !b.hasCollided(t.id)
                    );
                    if (b instanceof GeminiLockBullet data) {
                        data.lockTarget = lockTarget;
                    }
                }

                float decelTime = 20;
                float holdTime = 40;
                float accelTime = 30;
                float maxSpeedScale = 2;
                float elapsed = b.time;

                float targetRot = b.rotation();
                float speedScale;
                if (elapsed < decelTime) {
                    // phase 1: launch forward and decelerate (no steering)
                    speedScale = Mathf.clamp(1f - elapsed / decelTime);
                } else if (elapsed < decelTime + holdTime) {
                    // phase 2: stop and rotate in place
                    speedScale = 0f;
                    if (lockTarget != null) {
                        targetRot = Angles.moveToward(b.rotation(), b.angleTo(lockTarget), 22f * Time.delta);
                    }
                } else {
                    // phase 3: accelerate and keep tracking
                    speedScale = Mathf.lerp(0f, maxSpeedScale, Mathf.clamp((elapsed - decelTime - holdTime) / accelTime));
                    if (lockTarget != null) {
                        targetRot = Angles.moveToward(b.rotation(), b.angleTo(lockTarget), 9f * Time.delta);
                    }
                }

                b.initVel(targetRot, speed * speedScale);
            }

            @Override
            public void draw(Bullet b) {
                drawTrail(b);
                Draw.color(WHPal.BossColor);
                float wx = b.x, wy = b.y, warmup = 1 + 1.5f * Mathf.curve(b.fin(), 0, 0.5f);
                float scl = 0.75f, w = 30 / 4f, h = 180 / 4f * warmup;
                Drawn.drawLaserSpear(wx, wy, w, h, b.rotation());
                Draw.z(EFFECT_MASK);
                Draw.color(Pal.coalBlack);
                Drawn.drawLaserSpear(wx, wy, w * scl, h * scl, b.rotation());
                Draw.z(EFFECT_BOTTOM);
                Draw.color(Pal.coalBlack);
                Drawn.drawLaserSpear(wx, wy, w * scl, h * scl, b.rotation());
            }

            @Override
            public void hitEntity(Bullet b, Hitboxc entity, float health) {
                super.hitEntity(b, entity, health);
                Vec2 v = new Vec2().set(entity);
                /*  Drawn.randFadeLightningEffect(b.x,b.y,5,20,hitColor,true)*/
                chainLightningFadeReversed.at(v.x, v.y, 12f, hitColor, v);
            }

            @Override
            public @Nullable Bullet create(
                    @Nullable Entityc owner, @Nullable Entityc shooter, Team team, float x, float y, float angle, float damage, float velocityScl,
                    float lifetimeScl, Object data, @Nullable Mover mover, float aimX, float aimY, @Nullable Teamc target
            ) {
                GeminiLockBullet bullet = GeminiLockBullet.create();
                bullet.lockTarget = null;
                return WHUtils.anyOtherCreate(bullet, this, shooter, owner, team, x, y, angle, damage, velocityScl, lifetimeScl, data, mover, aimX, aimY, target);
            }
        };

        loadRaiderBullet();
    }

    private static void loadRaiderBullet() {
        RaiderBullet1 = new RaidBullet(3.55f, 340f, name("large-missile")) {{
            collidesTiles = collidesAir = false;
            scaleLife = scaledSplashDamage = true;
            splashDamage = 380f;
            splashDamageRadius = 60f;
            reloadMultiplier = 1.2f;
            armorMultiplier = blockArmorMultiplier = -1f;
            ammoMultiplier = 2f;
            knockback = 3f;
            height = 34f;
            width = 18f;
            shrinkX = 0.2f;
            shrinkY = 0.1f;

            teamColor = true;
            backColor = WHPal.ShootOrange.cpy();
            lightColor = hitColor = trailColor = backColor.cpy().lerp(Color.white, 0.3f);
            frontColor = backColor.cpy().lerp(Color.white, 0.5f);

            hitSound = explosionTitan;
            shootEffect = Fx.shootTitan;
            smokeEffect = Fx.shootSmokeTitan;
            despawnEffect = Fx.none;
            despawnShake = 7f;
            hitEffect = Fx.none;
            hitAccent = new MultiEffect(WHFx.instHit(null, false, 6, 70f),
                    WHFx.circleOut(null, splashDamageRadius),
                    WHFx.hitSpark(90f, null, 20, 60f, 1.5f, 12f),
                    WHFx.spreadOutSpark(240f, 90f, 20, 4, 30f, 25f, 4f, Interp.pow2Out));

            trailLength = 32;
            trailWidth = 3.35f;
            trailSinScl = 2.5f;
            trailSinMag = 0.5f;
            trailEffect = Fx.disperseTrail;
            trailInterval = 2f;
            trailRotation = true;
            trailInterp = progress -> Math.max(Mathf.slope(progress), 0.8f);

            fragLifeMin = 1f;
            fragLifeMax = 1.5f;
            fragBullets = 3;
            fragOnDespawn = true;
            fragBullet = new RaidBullet(1f, 85f, "shell") {{
                collidesTiles = collidesAir = false;
                scaleLife = scaledSplashDamage = true;
                splashDamageRadius = 26f;
                splashDamage = 44f;
                armorMultiplier = 1.5f;
                width = 8f;
                height = 12f;
                lifetime = 50f;
                knockback = 0.5f;
                shrinkY = 0.3f;

                teamColor = true;
                backColor = WHPal.ShootOrange.cpy();
                lightColor = hitColor = trailColor = backColor.cpy().lerp(Color.white, 0.3f);
                frontColor = backColor.cpy().lerp(Color.white, 0.5f);

                despawnEffect = Fx.none;
                despawnShake = 3f;
                hitEffect = Fx.none;
                hitAccent = new MultiEffect(WHFx.sharpBlast(20f, null, Color.white, 31f),
                        WHFx.circleOut(null, splashDamageRadius),
                        WHFx.hitSpark(45f, null, 10, 30f, 0.75f, 6f),
                        WHFx.spreadOutSpark(120f, 45f, 10, 4, 15f, 12.5f, 2f, Interp.pow2Out));

                trailWidth = 1.6f;
                trailSinScl = 2.5f;
                trailSinMag = 0.5f;
                trailEffect = Fx.disperseTrail;
                trailInterval = 2f;
                trailRotation = true;
                trailInterp = progress -> Math.max(Mathf.slope(progress), 0.8f);
            }};
        }};
    }

    static void loadRaiderStrikeRounds() {
        RaiderBullet2 = new Ballistic(8f, 215f, "shell") {{
            splashDamage = damage;
            splashDamageRadius = 48f;
            arcHeight = 65f;
            width = 19f;
            height = 34f;

            lightColor = hitColor = trailColor = WHPal.ShootOrange;
            hitSound = explosionArtillery;
            hitShake = 3f;
            hitEffect = new MultiEffect(
                    WHFx.instHit(null, false, 5, 46f),
                    WHFx.circleOut(null, splashDamageRadius),
                    WHFx.hitSpark(48f, null, 15, 58f, 1.7f, 13f),
                    WHFx.explosionSmokeEffect(65f, null, 40f, 10, 6f),
                    WHFx.spreadOutSpark(100f, 52f, 8, 3, 15f, 12f, 2f, Interp.pow2Out));

            trailLength = 8;
            trailWidth = 2f;
            trailEffect = WHFx.square(19f, null, 1, 4f, 2f);
            trailInterval = 2f;
            trailChance = 0.2f;
        }};

        RaiderBullet3 = new Ballistic(7f, 560f, "shell") {{
            splashDamage = damage;
            splashDamageRadius = 80f;
            arcHeight = 90f;
            width = 27f;
            height = 44f;

            lightColor = hitColor = trailColor = WHPal.ShootOrange;
            hitSound = explosionArtillery;
            hitShake = 6f;
            hitEffect = new MultiEffect(
                    WHFx.instBombSize(null, 5, 101f),
                    WHFx.circleOut(null, 80f),
                    WHFx.trailHitSpark(80f, null, 19, 106f, 2.1f, 20f),
                    WHFx.explosionSmokeEffect(95f, null, 68f, 16, 10f),
                    WHFx.spreadOutSpark(145f, 88f, 14, 4, 22f, 19f, 3f, Interp.pow2Out));

            trailWidth = 3f;
            trailEffect = WHFx.square(19f, null, 1, 3f, 2.4f);
            trailInterval = 2f;
            trailChance = 0.2f;
        }};

        RaiderBullet4 = new StrikeRound.Missile(3.4f, 365f, name("large-missile")) {{
            splashDamage = damage;
            splashDamageRadius = 56f;
            width = 16f;
            height = 35f;

            backColor = WHPal.ShootOrange;
            frontColor = Color.white;
            lightColor = hitColor = trailColor = WHPal.ShootOrange;
            hitSound = explosionArtillery;
            hitEffect = new MultiEffect(
                    WHFx.instHit(null, false, 7, 60f),
                    WHFx.line45Explosion(null, Color.white, 48f),
                    WHFx.hitSparkAng(54f, null, Color.white, 17, 74f, 80f, 1.6f, 14f),
                    WHFx.explosionSmokeEffect(80f, null, 48f, 12, 8f));

            trailEffect = new MultiEffect(WHFx.tank3sMissileTrailSmoke,
                    WHFx.hitSparkAng(22f, null, Color.white, 2, 12f, 25f, 1.1f, 6f));
            trailInterval = 3f;
        }};

        RaiderBullet5 = new StrikeRound.Missile(3.2f, 105f, name("large-missile")) {{
            splashDamage = damage;
            splashDamageRadius = 24f;
            width = 22f;
            height = 43f;
            clusterRadius = 60f;

            backColor = WHPal.ShootOrange;
            frontColor = Color.white;
            lightColor = hitColor = trailColor = WHPal.ShootOrange;
            hitSound = explosionArtillery;
            hitEffect = new MultiEffect(WHFx.sharpBlast(22f, null, Color.white, 30f),
                    WHFx.circleOut(null, splashDamageRadius), WHFx.explosionSmokeEffect(45f, null, 25f, 6, 4f));

            trailEffect = new MultiEffect(WHFx.tank3sMissileTrailSmoke,
                    WHFx.square(24f, null, 2, 9f, 2.8f));
            trailInterval = 3f;

            fragBullets = 5;
            fragBullet = new Ballistic(4f, 82f, "shell") {{
                splashDamage = damage;
                splashDamageRadius = 22f;
                arcHeight = 55f;
                width = 9f;
                height = 14f;

                hitColor = lightColor = trailColor = WHPal.ShootOrange;

                hitSound = explosionArtillery;
                hitEffect = new MultiEffect(
                        WHFx.sharpBlast(23f, null, Color.white, 24f),
                        WHFx.hitSpark(39f, null, 7, 30f, 1.2f, 7f),
                        WHFx.explosionSmokeEffect(44f, null, 18f, 5, 3.5f));

                trailLength = 12;
                trailWidth = 1.5f;
                trailEffect = WHFx.square(14f, null, 1, 4f, 1.6f);
                trailInterval = 3f;
            }};
        }};

        RaiderBullet6 = new Ballistic(6f, 145f, name("large-missile")) {{
            splashDamage = damage;
            splashDamageRadius = 34f;
            arcHeight = 75f;
            targeting = BallisticTargeting.halfRange(12f);
            width = 17f;
            height = 34f;

            lightColor = hitColor = trailColor = WHPal.ShootOrange;
            hitSound = explosionArtillery;
            hitShake = 4f;
            hitEffect = new MultiEffect(
                    WHFx.sharpBlast(25f, null, Color.white, 42f),
                    WHFx.circleOut(28f, splashDamageRadius, 2.7f),
                    WHFx.trailHitSpark(55f, null, 14, 61f, 1.6f, 14f),
                    WHFx.explosionSmokeEffect(72f, null, 37f, 12, 6.5f),
                    WHFx.spreadOutSpark(105f, 49f, 10, 3, 14f, 13f, 2f, Interp.pow2Out));

            trailLength = 4;
            trailEffect = WHFx.hitPoly(18f, WHPal.ShootOrange, Pal.gray, 2, 5f, 1.9f, 5, 0f);
            trailInterval = 2f;
            trailChance = 0.3f;
        }};

        RaiderBullet7 = new Ballistic(5.7f, 130f, name("large-missile")) {{
            splashDamage = damage;
            splashDamageRadius = 32f;
            arcHeight = 90f;
            targeting = BallisticTargeting.halfRange(12f);
            width = 24f;
            height = 35f;
            clusterRadius = 64f;
            splitTime = 0.61f;

            lightColor = hitColor = trailColor = WHPal.ShootOrange;
            hitSound = explosionArtillery;
            hitEffect = new MultiEffect(WHFx.sharpBlast(24f, null, Color.white, 35f),
                    WHFx.circleOut(null, splashDamageRadius), WHFx.explosionSmokeEffect(58f, null, 28f, 8, 5f));
            splitEffect = new MultiEffect(
                    WHFx.sharpBlast(21f, null, Color.white, 40f),
                    WHFx.circleOut(23f, 41f, 2.8f),
                    WHFx.trailHitSpark(37f, null, 11, 51f, 1.7f, 12f));

            trailWidth = 3.2f;
            trailLength = 5;
            trailEffect = WHFx.square(24f, null, 3, 9f, 3.6f);
            trailInterval = 2f;
            trailChance = 0.45f;

            fragBullets = 6;
            fragBullet = new Ballistic(4f, 72f, name("large-missile")) {{
                splashDamage = damage;
                splashDamageRadius = 22f;
                arcHeight = 34f;
                width = 11f;
                height = 19f;

                hitColor = lightColor = trailColor = WHPal.ShootOrange;

                hitSound = explosionArtillery;
                hitEffect = new MultiEffect(
                        WHFx.sharpBlast(20f, null, Color.white, 31f),
                        WHFx.circleOut(22f, splashDamageRadius, 2.2f),
                        WHFx.trailHitSpark(38f, null, 8, 41f, 1.45f, 10f),
                        WHFx.explosionSmokeEffect(48f, null, 22f, 6, 4f));

                trailWidth = 2.2f;
                trailLength = 5;
                trailEffect = WHFx.hitPoly(18f, WHPal.ShootOrange, Color.white, 2, 5f, 2.6f, 5, 45f);
                trailInterval = 2f;
                trailChance = 0.25f;
            }};
        }};

        RaiderBullet8 = new Ballistic(6.5f, 155f, name("large-missile")) {{
            splashDamage = damage;
            splashDamageRadius = 60f;
            arcHeight = 72f;
            width = 24f;
            height = 39f;
            status = StatusEffects.burning;
            statusDuration = 5f * Time.toSeconds;
            makeFire = true;
            incendChance = 1f;
            incendAmount = 7;
            incendSpread = 40f;

            teamColor = false;
            backColor = lightColor = hitColor = trailColor = Pal.slagOrange;
            frontColor = WHPal.ShootOrangeLight;
            hitSound = explosionArtillery;
            hitShake = 5f;
            hitEffect = new MultiEffect(
                    WHFx.sharpBlast(24f, hitColor, frontColor, 62f),
                    WHFx.trailHitSpark(51f, hitColor, 19, 78f, 1.9f, 16f),
                    WHFx.circleOut(hitColor, splashDamageRadius),
                    WHFx.fireBombImpact(splashDamageRadius * 0.72f),
                    WHFx.explosionSmokeEffect(92f, hitColor, 55f, 15, 9f));

            trailWidth = 3.5f;
            trailEffect = new MultiEffect(WHFx.square(23f, hitColor, 2, 7f, 2.3f), WHFx.PlasmaFireSmoke);
            trailInterval = 2f;
            trailChance = 0.2f;

            fragBullets = 4;
            fragRandomSpread = 0f;
            fragSpread = 90f;
            fragVelocityMin = 0.8f;
            fragVelocityMax = 1.2f;
            fragBullet = new EffectBulletType(96f) {
                final float damageInterval = 16f;

                {
                    speed = 3.5f;
                    drag = 0.16f;
                    keepVelocity = false;
                    collidesGround = true;
                    splashDamage = 8f;
                    splashDamageRadius = 20f;
                    status = StatusEffects.burning;
                    statusDuration = 2f * Time.toSeconds;
                    makeFire = true;
                    hitColor = Pal.slagOrange;
                    trailEffect = Fx.fire;
                    trailInterval = 5f;
                }

                @Override
                public void update(Bullet b) {
                    super.update(b);
                    if (!Vars.net.client() && b.timer(2, damageInterval)) {
                        createSplashDamage(b, b.x, b.y);
                        Fires.create(Vars.world.tileWorld(b.x, b.y));
                    }
                }
            };
        }};

        RaiderBullet9 = new StrikeRound.Plasma(7f, 305f, name("energy-bullet")) {{
            splashDamage = damage;
            splashDamageRadius = 68f;
            lifetime = 60f;
            keepVelocity = false;
            collides = collidesTiles = collideFloor = collidesAir = false;
            reflectable = false;
            despawnHit = true;
            scaledSplashDamage = true;
            width = 27f;
            height = 48f;
            shrinkX = shrinkY = 0f;
            status = StatusEffects.melting;
            statusDuration = 3f * Time.toSeconds;

            backColor = lightColor = hitColor = trailColor = WHPal.SkyBlue;
            frontColor = WHPal.SkyBlueF;
            despawnEffect = Fx.none;
            hitSound = explosionArtilleryShock;
            hitShake = 6f;
            hitEffect = new MultiEffect(
                    WHFx.sharpBlast(29f, hitColor, frontColor, 80f),
                    WHFx.arcBurst3D(41f, hitColor, 3, 83f, 2.8f, 110f, 16f),
                    WHFx.square(62f, hitColor, 13, 89f, 4.2f),
                    WHFx.trailHitSpark(64f, hitColor, 19, 106f, 2.1f, 17f),
                    WHFx.plasmaBlast(50f, hitColor, 13, splashDamageRadius),
                    WHFx.plasmaBurst(splashDamageRadius),
                    WHFx.circleOut(hitColor, splashDamageRadius));

            trailLength = 27;
            trailWidth = 4.4f;
            subTrails = 3;
            trailEffect = new MultiEffect(WHFx.square(21f, hitColor, 2, 10f, 2.8f),
                    WHFx.hitCircle(27f, hitColor, frontColor, 1, 7f, 3f));
            trailInterval = 2f;
            subTrailWidth = 2f;
            subRotSpeed = 12f;
            offset = 12f;
            offsetMove = false;
            bloomTrailIntensity = 0.14f;

            fragOnAbsorb = false;
        }};

        RaiderBullet10 = new OrbitalBulletType(0f, 1050f, "shell") {{
            splashDamage = damage;
            splashDamageRadius = 72f;
            lifetime = 43f;
            hittable = absorbable = false;
            width = 61f;
            beamLength = 850f;

            lightColor = hitColor = trailColor = WHPal.ShootOrange;
            hitSound = explosionTitan;
            hitShake = 10f;
            hitEffect = new MultiEffect(
                    WHFx.instBombSize(null, 6, 122f),
                    WHFx.arcBurst3D(48f, null, 5, 106f, 3f, 116f, 26f),
                    WHFx.trailHitSpark(94f, null, 24, 123f, 2.3f, 23f),
                    WHFx.spreadOutSpark(142f, 114f, 19, 3, 26f, 23f, 10f, Interp.pow3Out));

            trailEffect = new MultiEffect(WHFx.hitSparkAng(24f, null, Color.white, 3, 16f, 15f, 1.6f, 13f),
                    WHFx.square(32f, null, 2, 12f, 3.5f));
            trailInterval = 2f;
            trailLength = 0;
        }};

        RaiderBullet11 = new Ballistic(0f, 230f, name("large-missile")) {{
            splashDamage = damage;
            splashDamageRadius = 56f;
            lifetime = 63f;
            dropHeight = 480f;
            width = 25f;
            height = 51f;

            lightColor = hitColor = trailColor = WHPal.ShootOrange;
            hitSound = explosionArtillery;
            hitShake = 7f;
            hitEffect = new MultiEffect(
                    WHFx.sharpBlast(33f, null, Color.white, 92f),
                    WHFx.instBombSize(null, 5, 101f),
                    WHFx.trailHitSpark(107f, null, 28, 117f, 2.1f, 25f),
                    WHFx.square(82f, null, 14, 101f, 4f),
                    WHFx.circleOut(null, splashDamageRadius),
                    WHFx.explosionSmokeEffect(110f, null, 72f, 19, 11f));

            trailLength = 10;
            trailWidth = 3.6f;
            trailEffect = WHFx.square(23f, null, 2, 8f, 3.8f);
            trailInterval = 2f;
            trailChance = 0.2f;
        }};

        RaiderBullet12 = new StrikeRound(21f, 280f, name("pierce")) {{
            splashDamage = damage;
            splashDamageRadius = 25f;
            width = 17f;
            height = 51f;

            lightColor = hitColor = trailColor = WHPal.ShootOrange;
            hitSound = explosionArtillery;
            hitEffect = new MultiEffect(
                    WHFx.instHit(null, true, 6, 37f),
                    WHFx.hitSparkAng(39f, null, Color.white, 19, 78f, 24f, 1.5f, 14f),
                    WHFx.circleOut(null, splashDamageRadius),
                    WHFx.explosionSmokeEffect(53f, null, 27f, 7, 4.5f));

            trailLength = 0;
            trailEffect = WHFx.hitSparkAng(17f, null, Color.white, 3, 18f, 14f, 1.1f, 12f);
            trailInterval = 1f;
        }};

        RaiderBullet13 = new StrikeRound(9f, 255f, name("large-missile")) {
            {
                splashDamage = damage;
                splashDamageRadius = 48f;
                width = 19f;
                height = 40f;
                motionInterp = progress -> progress * (0.35f + 0.65f * progress);

                lightColor = hitColor = trailColor = WHPal.ShootOrange;
                hitSound = explosionArtillery;
                hitShake = 4f;
                hitEffect = new MultiEffect(
                        WHFx.line45Explosion(null, Color.white, 52f),
                        WHFx.sharpBlast(25f, null, Color.white, 58f),
                        WHFx.trailHitSpark(70f, null, 14, 76f, 1.5f, 17f),
                        WHFx.circleOut(null, splashDamageRadius),
                        WHFx.explosionSmokeEffect(83f, null, 50f, 13, 8f));

                trailLength = 29;
                trailWidth = 4f;
                trailEffect = WHFx.tank3sMissileTrailSmoke;
                trailInterval = 2f;
            }

            @Override
            public void draw(Bullet b) {
                super.draw(b);
                for (int i = 0; i < 3; i++) {
                    float scale = 1f - i * 0.28f;
                    Draw.color(Tmp.c1.set(b.team.color).lerp(Color.white, i * 0.43f));
                    float length = (24f + b.fin() * 19f) * scale;
                    Tmp.v1.trns(b.rotation() + 180f, height * 0.36f).add(b.x, b.y);
                    Drawf.flame(Tmp.v1.x, Tmp.v1.y, 14, b.rotation() + 180f,
                            length, 4.3f * scale, 0.28f);
                }
                Draw.reset();
            }
        };

        RaiderBullet14 = new StrikeRound.Demolition(11f, 780f, name("pierce")) {{
            splashDamage = damage;
            splashDamageRadius = 88f;
            buildingDamageMultiplier = 1.15f;
            lifetime = 60f;
            keepVelocity = false;
            collides = collidesTiles = collideFloor = collidesAir = false;
            reflectable = false;
            despawnHit = true;
            scaledSplashDamage = true;
            width = 26f;
            height = 57f;
            shrinkX = shrinkY = 0f;

            backColor = WHPal.ShootOrange;
            frontColor = WHPal.ShootOrangeLight;
            lightColor = hitColor = trailColor = backColor;
            despawnEffect = Fx.none;
            hitSound = explosionArtilleryShock;
            hitShake = 10f;
            shootEffect = WHFx.instShoot(hitColor, frontColor);
            hitEffect = new MultiEffect(
                    WHFx.instHit(hitColor, true, 8, 86f),
                    WHFx.line45Explosion(hitColor, frontColor, splashDamageRadius),
                    WHFx.square(81f, hitColor, 19, 124f, 5.5f),
                    WHFx.trailHitSpark(79f, hitColor, 23, 137f, 2.4f, 21f),
                    WHFx.circleOut(hitColor, splashDamageRadius),
                    WHFx.explosionSmokeEffect(118f, hitColor, 88f, 20, 12f),
                    WHFx.spreadOutSpark(170f, 116f, 18, 4, 28f, 24f, 4f, Interp.pow2Out));

            trailLength = 24;
            trailWidth = 4f;
            tracers = 3;
            trailEffect = new MultiEffect(WHFx.square(20f, hitColor, 2, 8f, 3f), new WHEffect(13f, 84f, e -> {
                Draw.color(e.color, WHPal.ShootOrangeLight, 0.35f);
                Lines.stroke(2.3f * e.fout());
                Lines.beginLine();
                Lines.linePoint(e.x, e.y);
                for (int i = 1; i <= 4; i++) {
                    float side = Mathf.randomSeed(e.id * 31L + i, 5f, 13f) * (i % 2 == 0 ? 1f : -1f);
                    Tmp.v1.trns(e.rotation, -i * 9f, side);
                    Lines.linePoint(e.x + Tmp.v1.x, e.y + Tmp.v1.y);
                }
                Lines.endLine();
            }));
            trailInterval = 3f;
            trailRotation = true;
            tracerSpacing = 5f;
            tracerRandX = 9f;
            tracerStroke = 2.2f;
            tracerStrokeOffset = 18;
            tracerFadeOffset = 7;
            hitBlinkTrail = false;
            despawnBlinkTrail = false;

            fragOnAbsorb = false;
        }};

        RaiderBullet17 = new SplitBulletType(8f, 145f, name("large-missile")) {{
            splashDamage = damage;
            splashDamageRadius = 44f;
            width = 18f;
            height = 32f;
            splitTime = 0.5f;

            lightColor = hitColor = trailColor = WHPal.ShootOrange;
            hitSound = explosionArtillery;

            hitEffect = new MultiEffect(WHFx.sharpBlast(25f, null, Color.white, 48f),
                    WHFx.circleOut(null, splashDamageRadius), WHFx.explosionSmokeEffect(65f, null, 40f, 10, 6f));
            splitEffect = new MultiEffect(WHFx.sharpBlast(18f, null, Color.white, 26f),
                    WHFx.hitSpark(30f, null, 8, 35f, 1.3f, 9f));
            trailLength = 8;
            trailEffect = WHFx.square(18f, null, 1, 5f, 2.3f);
            trailInterval = 2f;

            fragBullets = 5;
            fragBullet = new Ballistic(6f, 64f, name("pierce")) {{
                splashDamage = damage;
                splashDamageRadius = 20f;
                arcHeight = 22f;
                width = 8f;
                height = 18f;

                hitColor = lightColor = trailColor = WHPal.ShootOrange;

                hitSound = explosionArtillery;
                hitEffect = new MultiEffect(
                        WHFx.sharpBlast(17f, null, Color.white, 25f),
                        WHFx.hitSparkAng(28f, null, Color.white, 6, 29f, 45f, 1f, 8f),
                        WHFx.explosionSmokeEffect(38f, null, 18f, 5, 3f));

                trailLength = 6;
                trailWidth = 1f;
                trailEffect = WHFx.hitPoly(14f, WHPal.ShootOrange, Pal.gray, 1, 3f, 1.4f, 5, 0f);
                trailInterval = 2f;
            }};
        }};
    }

    public static class TrailBullet extends Bullet {
        @Nullable
        public Trail[] trails = new Trail[6];

        public SeqF<Bullet> surround = new SeqF<>();

        public Vec2[] vs = new Vec2[6];

        public static TrailBullet create() {
            return Pools.obtain(TrailBullet.class, TrailBullet::new);
        }
    }

    public static class IronPlasmaShell extends MultiTrailBulletType {
        private static final float fireballTime = 240, chargeTime = 43f;
        public final BulletType afterHit;
        public BulletType shardBullet;
        public int shards;
        public float shardSpread;
        public float critChance = 0.1f, critMultiplier = 1.15f;
        public int shieldHits = 160;

        public IronPlasmaShell() {
            super(11f, 13000f, name("energy-bullet"));

            impact = true;
            reflectable = false;
            ammoMultiplier = 1f;
            hitSize = 12f;
            shrinkY = 0f;
            collidesAir = false;
            width = 36f;
            height = 57f;

            backColor = trailColor = lightColor = hitColor = WHPal.SkyBlue;
            frontColor = WHPal.SkyBlueF.cpy().lerp(Color.white, 0.35f);
            lightRadius = 34f;
            lightOpacity = 0.28f;

            splashDamage = 9000f;
            splashDamageRadius = 140f;

            fragVelocityMin = 0.5f;
            fragVelocityMax = 2f;
            fragLifeMin = 0.5f;
            fragOnDespawn = fragOnAbsorb = false;

            trailLength = 25;
            trailWidth = 6.8f;
            subTrailWidth = 2.6f;
            subRotSpeed = 19f;
            offset = 14f;
            offsetMove = false;
            subTrailVariation = 0.38f;

            bloomBodyIntensity = WHBulletBloom.bodyIntensity * 0.45f;
            bloomTrailIntensity = 0.24f;
            bloomTrailWidth = 1f;

            trailRotation = true;
            trailSinMag = 0.12f;
            trailSinScl = 5f;
            trailInterval = 1f;
            trailEffect = new MultiEffect(
                    WHFx.sineTrail(28f, hitColor, 14f, 68f, 2.4f, 3f, 12f).baseRotation(180f).layer(Layer.bullet),
                    WHFx.hitSparkAng(24f, hitColor, frontColor, 6, 36f, 28f, 1.4f, 12f).baseRotation(180f).layer(Layer.bullet),
                    WHFx.square(24f, frontColor, 6, 30, 6f).layer(Layer.bullet));
            hitShake = 16f;
            IronShell.shellEffects(this, 32f, 76f);
            hitSound = Sounds.explosionArtilleryShockBig;
            hitSoundPitch = 0.82f;
            hitSoundPitchRange = 0f;
            hitEffect = new MultiEffect(WHFx.plasmaBurst(splashDamageRadius),
                    WHFx.sharpBlast(24f, hitColor, frontColor, splashDamageRadius * 0.52f),
                    WHFx.arcBurst3D(32f, WHPal.SkyBlueF, 5, splashDamageRadius * 0.55f, 3f, 45f, 16f),
                    WHFx.hitSparkAng(35f, hitColor, frontColor, 30, splashDamageRadius * 0.92f, 38f, 3.1f, 29f),
                    WHFx.trailCircleHitSpark(51f, hitColor, 12, splashDamageRadius * 0.93f, 1.65f, 12f),
                    WHFx.hitPoly(54f, Pal.darkishGray, hitColor, 20, splashDamageRadius * 0.8f, 9f, 5, 45f));
            fragBullets = 9;
            fragOffsetMax = hitSize * 0.5f;
            fragBullet = new CritBulletType(6, 1280f, name("energy-bullet")) {
                final TrailEffect returnTrails = new TrailEffect(chargeTime, 380f, WHPal.SkyBlue,
                        WHPal.SkyBlueF, 1, 19, 4.2f);

                {
                    collides = collidesTiles = collidesAir = false;
                    lifetime = 31f;
                    width = 12f;
                    height = 20f;
                    keepVelocity = false;
                    despawnHit = true;
                    shrinkY = 0f;

                    backColor = trailColor = hitColor = lightColor = WHPal.SkyBlue;
                    frontColor = WHPal.SkyBlueF;
                    trailLength = 15;
                    trailWidth = 3.4f;
                    bloomTrailIntensity = 0.38f;
                    trailRotation = true;
                    trailInterval = 3f;
                    trailEffect = new MultiEffect(
                            WHFx.sineTrail(16f, hitColor, 7f, 27f, 1.65f, 2.8f, 4.8f).baseRotation(180f).layer(Layer.bullet),
                            WHFx.hitSparkAng(16f, hitColor, frontColor, 3, 26f, 18f, 1.45f, 11f).baseRotation(180f).layer(Layer.bullet),
                            WHFx.square(14f, frontColor, 2, 10f, 1.8f).layer(Layer.bullet));

                    status = WHStatusEffects.plasma;
                    statusDuration = 300f;
                    splashDamage = 460f;
                    splashDamageRadius = 32f;
                    hitShake = 1f;
                    hitSound = Sounds.explosionPlasmaSmall;
                    hitSoundVolume = 0.12f;
                    despawnEffect = Fx.none;

                    float radius = splashDamageRadius;
                    hitEffect = new MultiEffect(
                            new WHEffect(10f, radius * 3f, e -> {
                                float flash = e.fout(Interp.pow2In);
                                LocalGlow.halo(e.x, e.y, radius * 0.9f, hitColor, flash * 0.85f);
                                LocalGlow.flare(e.x, e.y, e.rotation, radius, radius * 0.12f, frontColor, flash);
                                Draw.color(frontColor, Color.white, 0.64f);
                                Drawf.tri(e.x, e.y, radius * 0.44f * flash, radius * flash, e.rotation);
                                Drawf.tri(e.x, e.y, radius * 0.44f * flash, radius * 0.48f * flash, e.rotation + 180f);
                                Drawf.light(e.x, e.y, radius * 1.4f, hitColor, flash);
                            }),
                            WHFx.arcBurst3D(18f, frontColor, 2, radius * 0.86f, 2.2f, 58f, 6f),
                            WHFx.trailLighting(24f, hitColor, 2, radius * 1.28f, 4, 5f, 1.65f, 8f, false),
                            WHFx.hitSparkAng(26f, hitColor, frontColor, 8, radius * 1.45f, 50f, 1.8f, 14f),
                            WHFx.square(26f, hitColor, 3, radius * 0.84f, 2.4f).startDelay(3f));

                    returnTrails.bloomIntensity = 0.22f;
                    returnTrails.drawTri(true).layer(Layer.bullet).trailUpdater((effect, trail, x, y, stroke, length, index) -> {
                        if (!(effect.data instanceof Vec2 start)) return;
                        float progress = Mathf.pow(effect.fin(), Mathf.randomSeed(effect.id, 1.7f, 2.8f));
                        float bend = Mathf.randomSeed(effect.id + 7L, 0.12f, 0.28f) * Mathf.sinDeg(progress * 180f);
                        float dx = start.x - x, dy = start.y - y;
                        float scale = stroke / returnTrails.width * (1f - progress * progress);
                        trail.update(x + dx * progress - dy * bend, y + dy * progress + dx * bend, scale);
                    });
                }

                @Override
                public void hit(Bullet bullet, float x, float y, boolean direct) {
                    super.hit(bullet, x, y, direct);
                    if (!Vars.headless && !bullet.absorbed) {
                        Vec2 center = new Vec2(bullet.originX, bullet.originY);
                        Time.run(Math.max(0f, fireballTime - bullet.time), () -> returnTrails.at(x, y, 0f, hitColor, center));
                    }
                }
            };
            shards = 36;
            shardSpread = 68f;
            Color tint = hitColor;
            shardBullet = new CritBulletType(6f, 320f, name("pierce")) {{
                critChance = 0f;
                collidesAir = false;
                width = 8f;
                height = 17f;
                shrinkY = 0f;
                trailWidth = 1.8f;
                trailRotation = true;
                trailInterval = 5f;
                trailEffect = Fx.disperseTrail;
                bloomTrailIntensity = 0.5f;
                despawnHit = true;
                despawnEffect = Fx.none;
                backColor = trailColor = hitColor = tint;
                frontColor = tint.cpy().lerp(Color.white, 0.25f);
                lifetime = 35f;
                status = WHStatusEffects.plasma;
                statusDuration = 180f;
                splashDamage = 135f;
                splashDamageRadius = 24f;
                trailLength = 16;
                hitEffect = new MultiEffect(WHFx.arcBurst3D(22f, hitColor, 3, 17f, 1f, 55f, 4f),
                        WHFx.square(26f, frontColor, 6, splashDamageRadius, 2.8f));
            }};
            afterHit = new DOTBulletType() {
                final Color hot = WHPal.SkyBlueF;
                final Color cyan = WHPal.SkyBlue.cpy().lerp(hot, 0.42f);
                final Color deep = WHPal.SkyBlue.cpy().lerp(Pal.coalBlack, 0.62f);
                final Effect embers = new MultiEffect(
                        WHFx.square(60, WHPal.SkyBlue, 4, 40, 5),
                        WHFx.hitSpark(60, WHPal.SkyBlue, 12, 40, 1.5f, 12));
                final Effect burn = new MultiEffect(WHFx.lightningHitSmall,
                        WHFx.hitSpark(16f, hot, 10, 32f, 2f, 14f));
                final Effect overload = new MultiEffect(WHFx.lightningHitSmall,
                        WHFx.sharpBlast(16f, cyan, hot, 26f));
                final SeqF<Unit> targets = new SeqF<>(3);
                final Effect orbitWave, discharge, ambientLightning;
                final float growEnd;
                float chargeStart;

                {
                    lifetime = fireballTime + chargeTime;
                    layer = Layer.bullet;
                    collidesAir = false;
                    buildingDamageMultiplier = 1f;
                    splashDamagePierce = false;
                    splashDamage = 24000f;
                    splashDamageRadius = 185f;
                    DOTRadius = 30f * Vars.tilesize;
                    damage = DOTDamage = 720f;
                    float growTime = 18f;
                    radIncrease = DOTRadius / growTime;
                    growEnd = growTime / lifetime;

                    damageInterval = 9f;
                    drawSize = DOTRadius * 2.4f;
                    hitColor = WHPal.SkyBlue;
                    intervalBullet = new CritBulletType(10f, 180f, name("energy-bullet")) {{
                        width = 7f;
                        height = 15f;
                        lifetime = 24f;
                        collidesAir = collidesTiles = keepVelocity = false;
                        backColor = trailColor = hitColor = WHPal.SkyBlue;
                        frontColor = WHPal.SkyBlueF;
                        trailWidth = 2.1f;
                        trailLength = 8;
                        hitEffect = WHFx.hitSpark(12f, hitColor, 5, 18f, 1.4f, 8f);
                        despawnEffect = Fx.none;
                    }};
                    intervalBullets = 3;
                    discharge = WHFx.trailLighting(30f, hitColor, 5, DOTRadius * 0.92f, 8, 36f, 2.3f, 10f, false);
                    ambientLightning = WHFx.trailLighting(20f, hitColor, 1, DOTRadius * 0.88f, 6, 32f, 1.8f, 7f, true);
                    orbitWave = WHFx.orbitCrescent(34f, cyan, DOTRadius * 0.62f);
                    hitSound = Sounds.explosionTitan;
                    hitSoundPitch = 0.65f;
                    hitSoundPitchRange = 0.035f;
                    hitShake = 26f;
                    despawnHit = true;
                    despawnEffect = Fx.none;
                    effect = status = WHStatusEffects.plasma;
                    statusDuration = 420f;

                    float radius = splashDamageRadius;
                    int streams = 8;
                    float trailWidth = 8.1f;
                    Rand rand = new Rand();
                    TrailEffect gather = new TrailEffect(chargeTime, DOTRadius * 3f, hitColor, cyan, streams, 22, trailWidth);
                    gather.bloomIntensity = 0.16f;
                    gather.layer(layer).trailUpdater((effect, trail, x, y, width, length, index) -> {
                        rand.setSeed(effect.id + 31L * index);
                        float time = effect.fin();
                        float pull = Mathf.lerp(time, Interp.pow4In.apply(time), 0.62f);
                        float dist = DOTRadius * rand.random(0.72f, 1.32f) * (1f - pull);
                        float angle = effect.rotation + index * 360f / streams + rand.range(14f)
                                + time * 35f + time * time * rand.random(115f, 185f);
                        float pinch = 1f - 0.75f * Mathf.curve(time, 0.82f, 1f);
                        trail.update(x + Angles.trnsx(angle, dist), y + Angles.trnsy(angle, dist),
                                (width / trailWidth) * rand.random(0.55f, 1.15f) * pinch);
                    });
                    chargeEffect = new MultiEffect(gather,
                            WHFx.spiralCrescent(chargeTime, cyan, DOTRadius * 0.68f, false).baseRotation(35f));
                    float delay = 15f;
                    hitEffect = new MultiEffect(
                            WHFx.impactCracks(DOTRadius * 1.15f),
                            WHFx.instRotation(delay * 2, hot, DOTRadius * 1.16f, 32f, true),
                            WHFx.generalExplosion(delay * 2, hitColor, DOTRadius * 1.42f, 16, true),
                            WHFx.circleOut(46f, cyan, DOTRadius, 48, 1.32f).startDelay(delay),
                            WHFx.hitSpark(90, hot, 100, radius * 1.5f, 1.5f, 18f).startDelay(delay),
                            WHFx.square(90, hitColor, 50, radius * 1.5f, 6).startDelay(14f).startDelay(delay),
                            WHFx.hitPoly(90, hitColor, hitColor, 50, radius * 5, 5f, 5, 65f).startDelay(delay),
                            WHFx.plasmaBlast(180f, hitColor, 30, DOTRadius, 32).startDelay(delay),
                            WHFx.plasmaBurst(DOTRadius).startDelay(delay),
                            WHFx.crescentShockWave(42f, cyan, DOTRadius, 265f).startDelay(delay),
                            WHFx.crescentShockWave(34f, hitColor, DOTRadius * 0.78f, 108f).startDelay(delay),
                            WHFx.trailCircleHitSpark(90, hitColor, 42, DOTRadius * 1.5f, 2.5f, 18f).startDelay(delay),
                            WHFx.trailLighting(60, hitColor, 12, DOTRadius * 1.39f, 16, 20, 3, 20, false).startDelay(delay));
                }

                final Effect surroundEffect = new TrailEffect(60, 500, hitColor, hitColor, 2, 15, 3)
                        .trailUpdater((e, trail, x, y, w, len, index) -> {
                            WHFx.rand.setSeed(e.id + 31L * index);
                            float range = DOTRadius;
                            float rand1 = WHFx.rand.random(0.5f, 1f);
                            float rand2 = WHFx.rand.random(90f, 360f);
                            float cur = Mathf.curve(e.fin(), 0, 0.15f);
                            Angles.randLenVectors(e.id + 31L * index, 1, range * rand1 * e.fout(), rand2 * e.fout(), 360, (x1, y1) -> {
                                trail.length = (int) (cur * len);
                                trail.update(x1 + x, y1 + y, e.fout(), w * e.fout());
                            });
                        }).layer(Layer.effect - 0.001f);

                @Override
                public void init(Bullet bullet) {
                    super.init(bullet);
                    bullet.timer.reset(3, 0f);
                    chargeStart = fireballTime / lifetime;
                }

                @Override
                public void update(Bullet bullet) {
                    if (bullet.time >= fireballTime) return;
                    if (bullet.time + Time.delta >= fireballTime) {
                        chargeEffect.at(bullet.x, bullet.y, bullet.rotation(), hitColor);
                    }

                    float radius = Math.min(DOTRadius, bullet.time * radIncrease);
                    if (!Vars.net.client() && state.rules.fire && Mathf.chanceDelta(0.12f)) {
                        Tmp.v1.rnd(Mathf.sqrt(Mathf.random()) * radius).add(bullet);
                        Tile tile = Vars.world.tileWorld(Tmp.v1.x, Tmp.v1.y);
                        if (tile != null && tile.team() != bullet.team && bullet.within(tile.worldx(), tile.worldy(), radius)) {
                            PlasmaFire.create(tile);
                        }
                    }
                    if (bullet.timer(3, damageInterval)) {
                        // 每枚火球独立计数，第四轮才触发过载。
                        boolean surge = ++bullet.fdata % 4 == 0;
                        float base = DOTDamage * (1f + 0.4f * Mathf.curve(bullet.time, DOTRadius / radIncrease, fireballTime - damageInterval));
                        float multiplier = bullet.damageMultiplier();
                        boolean effects = !Vars.headless && WHSettings.effectEnabled();
                        if (effects && surge) discharge.at(bullet.x, bullet.y, bullet.rotation(), cyan);
                        WHUnits.nearbyEnemies(bullet.team, bullet.x, bullet.y, radius, unit -> {
                            if (!unit.isGrounded() || unit.type.flying || unit.type.naval || !unit.hittable()
                                    || unit.dead || !unit.within(bullet, radius)) return;
                            boolean charged = surge && unit.hasEffect(status);
                            float extra = charged ? Mathf.clamp((unit.maxHealth + unit.shield) * 0.01f, 1000f, 3200f) : 0f;
                            unit.damage((base + extra) * multiplier);
                            if (effects && Mathf.chanceDelta(charged ? 0.85f : 0.36f)) {
                                (charged ? overload : burn).at(unit.x, unit.y, Mathf.clamp(unit.hitSize * 0.6f, 10f, 36f), cyan);
                            }
                            if (unit.dead) return;
                            unit.apply(status, statusDuration);
                            unit.controller().hit(bullet);
                            if (targets.size < intervalBullets) targets.add(unit);
                        });
                        for (int index = 0; index < targets.size; index++) {
                            Unit unit = targets.get(index);
                            if (unit.dead) continue;
                            float angle = bullet.angleTo(unit);
                            float offset = Math.min(32f, bullet.dst(unit) * 0.5f);
                            float x = bullet.x + Angles.trnsx(angle, offset);
                            float y = bullet.y + Angles.trnsy(angle, offset);
                            if (effects && !unit.within(x, y, 1f)) {
                                PositionLightning.createEffect(Tmp.v1.set(x, y), unit, hitColor, 2, 2.5f);
                            }
                            intervalBullet.create(bullet, x, y, angle);
                        }
                        targets.clear();
                    }
                    drawBullet(bullet);
                }

                @Override
                public void drawBullet(Bullet bullet) {
                    if (Vars.headless || !WHSettings.effectEnabled()) return;
                    float radius = DOTRadius * Mathf.curve(bullet.fin(), 0f, growEnd);
                    if (bullet.time <= fireballTime - orbitWave.lifetime && Mathf.chanceDelta(1f / 16f)) {
                        orbitWave.at(bullet.x, bullet.y, Mathf.random(360f), cyan, Mathf.random(0.74f, 1f));
                    }
                    if (Mathf.chanceDelta(0.2f)) {
                        for (int index = 0; index < 2; index++) {
                            float angle = bullet.rotation() + bullet.time * 13f + index * 157f;
                            float range = radius * (0.52f + index * 0.26f + 0.11f * Mathf.sinDeg(angle * 2f));
                            embers.at(bullet.x + Angles.trnsx(angle, range), bullet.y + Angles.trnsy(angle, range), angle, cyan);
                        }
                    }
                    if (radius >= DOTRadius * 0.8f && Mathf.chanceDelta(0.1f)) {
                        ambientLightning.at(bullet.x, bullet.y, hitColor);
                        surroundEffect.at(bullet.x, bullet.y, hitColor);
                    }
                }

                @Override
                public void draw(Bullet b) {
                    if (!WHSettings.effectEnabled()) return;
                    float grow = Mathf.curve(b.fin(), 0f, growEnd);
                    float charge = Mathf.curve(b.fin(), chargeStart, 1f);
                    float radius = DOTRadius * grow * (1f - charge * charge);
                    float core = (0.17f + Mathf.sin(b.time, 12f, 0.018f)) * radius + 5f * charge;
                    float x = b.x, y = b.y;
                    float layer = Draw.z();
                    Draw.z(WHFx.EFFECT_MASK);
                    Fill.light(x, y, WHLines.circleVertices(core), core, Tmp.c1.set(deep).a(0.94f),
                            Tmp.c2.set(hitColor).a(0.44f + 0.28f * charge));
                    stroke(core * 0.3f, cyan);
                    WHLines.circle(x, y, core);
                    Draw.z(layer);
                    Draw.color(Pal.coalBlack);
                    Fill.circle(x, y, core);
                    Draw.z(Layer.bullet - 0.1f);
                    Draw.color(Pal.coalBlack);
                    Fill.circle(x, y, core);

                    Draw.z(layer);
                    color(cyan);
                    Drawn.surround(b.id, x, y, DOTRadius * 0.75f, 10, 11f, 17f, Mathf.clamp(radius / 100f));
                    Drawf.light(x, y, core * 2.1f, hitColor, 0.32f + 0.12f * charge);
                    Draw.reset();
                }
            };
        }

        @Override
        public void init(Bullet bullet) {
            bullet.fdata = CritBulletType.critChance(bullet, critChance) ? critMultiplier : 1f;
            bullet.damage *= bullet.fdata;
            super.init(bullet);
        }

        @Override
        protected Trail newSubTrail() {
            return new WHBloomTrail(trailLength);
        }

        @Override
        public void updateTrail(Bullet bullet) {
            if (!Vars.headless && bullet.trail == null && trailLength > 0) bullet.trail = new WHBloomTrail(trailLength);
            super.updateTrail(bullet);
        }

        @Override
        public void createSplashDamage(Bullet bullet, float x, float y) {
            if (splashDamageRadius <= 0f || bullet.absorbed) return;
            Damage.damage(bullet.team, x, y, splashDamageRadius, splashDamage * bullet.fdata * bullet.damageMultiplier(),
                    splashDamagePierce, collidesAir, collidesGround, scaledSplashDamage, bullet);
        }

        @Override
        public void createFrags(Bullet bullet, float x, float y) {
            if (bullet.frags != 0 || bullet.absorbed) return;
            super.createFrags(bullet, x, y);
            if (bullet.frags != 0) afterHit.create(bullet, x, y, bullet.rotation());
        }

        @Override
        public void despawned(Bullet bullet) {
            if (!bullet.absorbed && bullet.time >= bullet.lifetime) hit(bullet);
        }

        @Override
        public void removed(Bullet bullet) {
            super.removed(bullet);
            IronShell.createShards(bullet, shardBullet, shards, shardSpread);
        }
    }

    public static class GeminiLockBullet extends Bullet {
        @Nullable
        public Teamc lockTarget;

        public static GeminiLockBullet create() {
            return Pools.obtain(GeminiLockBullet.class, GeminiLockBullet::new);
        }
    }
}

//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package wh.content;

import arc.Core;
import arc.func.Cons;
import arc.func.Prov;
import arc.graphics.Blending;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.Rand;
import arc.math.geom.Geometry;
import arc.math.geom.Position;
import arc.math.geom.Rect;
import arc.math.geom.Vec2;
import arc.struct.Seq;
import arc.util.Nullable;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.ai.ControlPathfinder;
import mindustry.ai.Pathfinder;
import mindustry.ai.UnitCommand;
import mindustry.ai.types.*;
import mindustry.content.Fx;
import mindustry.content.Liquids;
import mindustry.content.StatusEffects;
import mindustry.content.UnitTypes;
import mindustry.entities.*;
import mindustry.entities.abilities.*;
import mindustry.entities.bullet.*;
import mindustry.entities.effect.MultiEffect;
import mindustry.entities.effect.ParticleEffect;
import mindustry.entities.effect.WrapEffect;
import mindustry.entities.part.*;
import mindustry.entities.pattern.*;
import mindustry.entities.units.WeaponMount;
import mindustry.game.Team;
import mindustry.gen.*;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import mindustry.graphics.Trail;
import mindustry.type.UnitType;
import mindustry.type.Weapon;
import mindustry.type.weapons.BuildWeapon;
import mindustry.type.weapons.PointDefenseBulletWeapon;
import mindustry.type.weapons.RepairBeamWeapon;
import mindustry.world.blocks.environment.Floor;
import mindustry.world.meta.BlockFlag;
import mindustry.world.meta.Env;
import wh.ai.WHFlyingAI;
import wh.ai.WHGroundAI;
import wh.entities.BulletGrid;
import wh.entities.WHUnits;
import wh.entities.abilities.*;
import wh.entities.bullet.*;
import wh.entities.bullet.laser.*;
import wh.entities.cutter.UnitCutter;
import wh.entities.world.drawer.part.*;
import wh.entities.world.entities.*;
import wh.entities.world.entities.AirRaiderUnitType.ARWeapon;
import wh.entities.world.entities.powerArmorComp.*;
import wh.entities.world.entities.weapon.*;
import wh.gen.*;
import wh.gen.CarrierUnit.UnitAI.CarrierFighterAI;
import wh.graphics.*;
import wh.graphics.render.WarpUnitRender;
import wh.graphics.trail.TrailEffect;
import wh.graphics.trail.TrailF;
import wh.util.WHUtils;
import wh.util.struct.SeqF;

import static arc.graphics.g2d.Draw.alpha;
import static arc.graphics.g2d.Draw.color;
import static arc.graphics.g2d.Lines.*;
import static arc.math.Angles.*;
import static mindustry.Vars.*;
import static mindustry.content.Fx.*;
import static mindustry.content.Fx.none;
import static mindustry.content.StatusEffects.*;
import static mindustry.gen.Sounds.*;
import static mindustry.gen.Sounds.explosion;
import static wh.content.WHFx.*;
import static wh.content.WHFx.rand;
import static wh.core.WarHammerMod.name;
import static wh.graphics.Drawn.arcProcessFlip;

public final class WHUnitTypes {
    public static UnitType
            //空军
            air8Enemy, air7Enemy, air5Enemy, air4Enemy,
            cMoon, revenge,
            airA7,
            airA6, airA5, airA4, airA3, airA2, airA1;

    //空辅
    public static UnitType
            airB7Fighter1, airB7Fighter2,
            airB7,
            airB6, airB5, airB4, airB3, airB2, airB1;
    //坦克
    public static UnitType
            tankAG,
            tankA4, tankA3, tankA2, tankA1,
            tankB3, tankB2, tankB1,
            tankC3, tankC2, tankC1,
            tankD2, tankD1;
    //机甲
    public static UnitType
            Mecha7, Mecha6, Mecha5, Mecha4, Mecha3, Mecha2;
    //陆军
    public static UnitType
            M6, M5,
            M4A, M4B, M4C, M4D, MPsy, M4Test,
            M3, M2, M1,
    //特种
    MEn1, airD1, airD2;
    //核心机
    public static UnitType t6AssemblyDrone, mechaAssemblerDrone, reborn, recovery, restore;
    //原版
    public static UnitType airS6, airSGreen6, mechaS6, mechaSGreen6, meshSPurple6, navyS6, navySGreen6, carrierTest, carrierTestFighter;
    //空袭&&其他
    public static UnitType airRaiderS, airRaiderM, airRaiderB, supplyTransport, airRaiderRecon, test, test2;

    public static Weapon positionLightingWeapon, laserW;

    private WHUnitTypes() {
    }

    public static void load() {

        positionLightingWeapon = new Weapon(name("gun-mount-2")) {
            {
                shootY = 24 / 4f;
                reload = 30;
                rotate = true;
                mirror = false;
                rotateSpeed = 2;
                shootSound = shootArc;

                bullet = new PositionLightningBulletType(175) {
                    {
                        maxRange = 400;
                        hitColor = lightColor = lightningColor = WHPal.ShootOrange;
                        shootEffect = WHFx.hitSparkLarge;
                        hitEffect = WHFx.lightningHitSmall;
                    }
                };
            }
        };

        laserW = new Weapon(name("small-cannon")) {
            {

                shootY = 64 / 4f;
                reload = 40;
                rotate = true;
                mirror = true;
                rotateSpeed = 3;
                shootSound = shootMissile;
                shoot = new ShootAlternate() {
                    {
                        spread = 30 / 4f;
                        shots = 2;
                        shotDelay = 10;
                        firstShotDelay = 15f;
                    }
                };

                parentizeEffects = true;

                bullet = new LightingLaserBulletType(250) {{
                    recoil = 0.15f;
                    Color color = hitColor = lightningColor = WHPal.ShootOrange.cpy();
                    chargeEffect = WHFx.genericCharge(shoot.firstShotDelay, hitColor, 5, 30).followParent(true);
                    lifetime = 30;
                    length = 350;
                    width = 30;
                    pierceCap = 5;
                    sideAngle = 90;
                    sideLength = 15;
                    colors = new Color[]{color.a(0.4f), color.a(0.7f), color, Color.white};
                }};
            }

            @Override
            protected void shoot(Unit unit, WeaponMount mount, float shootX, float shootY, float rotation) {
                unit.apply(shootStatus, shootStatusDuration);

                if (shoot.firstShotDelay > 0) {
                    mount.charging = true;
                    shoot.shoot(mount.barrelCounter, (xOffset, yOffset, angle, delay, mover) -> {
                        if (delay > 0f) {
                            Time.run(delay - shoot.firstShotDelay, () -> {
                                Vec2 v1 = new Vec2().trns(rotation - 90f, xOffset, yOffset);
                                float fx = shootX + v1.x;
                                float fy = shootY + v1.y;
                                bullet.chargeEffect.at(fx, fy, rotation, unit);
                                chargeSound.at(fx, fy, Mathf.random(soundPitchMin, soundPitchMax));
                            });
                        }
                    }, () -> mount.barrelCounter++);
                }

                shoot.shoot(mount.barrelCounter, (xOffset, yOffset, angle, delay, mover) -> {
                    //this is incremented immediately, as it is used for total bullet creation amount detection
                    mount.totalShots++;
                    int barrel = mount.barrelCounter;
                    if (delay > 0f) {
                        Time.run(delay, () -> {
                            //hack: make sure the barrel is the same as what it was when the bullet was queued to fire
                            int prev = mount.barrelCounter;
                            mount.barrelCounter = barrel;
                            bullet(unit, mount, xOffset, yOffset, angle, mover);
                            mount.barrelCounter = prev;
                        });
                    } else {
                        bullet(unit, mount, xOffset, yOffset, angle, mover);
                    }
                }, () -> mount.barrelCounter++);
            }
        };

        cMoon = new CMoonUnitType("c-moon") {
            {
                constructor = CMoonUnit::create;
                voidShieldCapacity = 400;
                voidShieldRegen = 20;
                voidShieldDamagePerSecond = 40f;
                voidShieldFreeDamage = 150;
                voidShieldMediumDamage = 300;
                voidShieldFreeCost = 0f;
                voidShieldMediumCost = 0.5f;
                voidShieldLargeCost = 1f;
                voidShieldRotationOffset = 0f;
                outlineRadius = 3;
                outlineColor = WHPal.Outline;
                speed = 0.45f;
                drag = 0.04f;
                accel = 0.045f;
                lowAltitude = true;
                healColor = WHPal.WHYellow;
                range = 1000;
                flying = true;
                engineSize = 0;
                hitSize = 180;
                health = 150f * 10000f;
                armor = 100;
                targetFlags = new BlockFlag[]{BlockFlag.turret, null};
                rotateSpeed = 0.1F;
                deathExplosionEffect = none;
                createScorch = createWreck = false;
                faceTarget = false;


                for (int i = 0; i < 10; i++) {
                    addEngine(330 / 4f - 1 + i, 101 / 4f, 0f, 2, true);
                }

                for (int i = 0; i < 8; i++) {
                    addEngine(-280 / 4f, 315 / 4f + i, 90, 2, true);
                }

                engines.add(
                        new WHGradientUnitEngine(-0, -860 / 4f, 50, 200, 110 / 4f) {{
                            line = true;
                            startParticles = 6;
                            particlesMultiple = 8;
                        }}
                );

                setEnginesMirror(
                        new WHGradientUnitEngine(-189 / 4f, -860 / 4f, 40, 150, 85 / 4f) {{
                            line = true;
                            startParticles = 4;
                            gradientColorFrom = WHPal.ShootOrange;
                            gradientColorTo = WHPal.ShootOrangeLight;
                        }},
                        new WHGradientUnitEngine(-328 / 4f, -620 / 4f, 25, 130, 85 / 4f) {{
                            line = true;
                            startParticles = 3;
                            gradientColorFrom = WHPal.ShootOrange;
                            gradientColorTo = WHPal.ShootOrangeLight;
                        }});

                abilities.add(new Ability() {
                    {
                        display = false;
                    }

                    public void death(Unit unit) {
                        WarpUnitRender.leave(unit);
                        WHSounds.jump.at(unit.x, unit.y, 1.0F, 3.0F);
                    }
                });
                abilities.add((new AdaptedHealAbility(3000.0F, 180.0F, 220.0F, healColor)).modify(
                        (a) -> {
                            a.selfHealReloadTime = 300f;
                            a.selfHealAmount = 5 / 100f / 60f;
                        }));
                abilities.add((new ShockWaveAbility(180f, 320f, 2000f, WHPal.WHYellow)).status(
                        StatusEffects.unmoving, 300f, StatusEffects.disarmed, 120f).modify((a) -> {
                    a.knockback = 400.0F;
                    a.shootEffect = new MultiEffect(WHFx.lineCircleOut(30, a.hitColor, 30, 3), WHFx.hitSpark(55.0F, a.hitColor, 40, a.range + 30.0F, 3.0F, 8.0F), WHFx.smoothColorCircle(60.0F, WHPal.WHYellow.cpy().a(0.3F), a.range));
                }));

                Weapon cmWeapon1 = new MulitShootContinueWeapon(name("c-moon-weapon1")) {
                    {
                        x = 0;
                        y = 464 / 4f;
                        mirror = false;
                        layerOffset = 0.15f;
                        rotate = true;
                        rotateSpeed = 1.5f;
                        shootRotateSpeed = 0.3f;
                        reload = 500f;
                        shootY = 150 / 4f;
                        inaccuracy = 1.5F;
                        velocityRnd = 0;
                        shootSound = shootRipple;

                        recoilTime = 90f;
                        recoils = 3;

                        parentizeEffects = true;


                        shoot = new ShootAlternate() {
                            {
                                barrels = 3;
                                shots = 3;
                                spread = 46 / 4f;
                                shotDelay = 10;
                                firstShotDelay = 90;
                            }
                        };

                        parts.addAll(new RegionPart("-barrel1") {
                                         {
                                             outline = true;
                                             mirror = false;
                                             moveY = -8.0F;
                                             under = true;
                                             recoilIndex = 0;
                                             progress = PartProgress.recoil;
                                         }
                                     },
                                new RegionPart("-barrel2") {
                                    {
                                        outline = true;
                                        mirror = false;
                                        moveY = -8.0F;
                                        under = true;
                                        recoilIndex = 1;
                                        progress = PartProgress.recoil;
                                    }
                                },
                                new RegionPart("-barrel3") {
                                    {
                                        outline = true;
                                        mirror = false;
                                        moveY = -8.0F;
                                        under = true;
                                        recoilIndex = 2;
                                        progress = PartProgress.recoil;
                                    }
                                });

                        bullet = new LaserBeamBulletType() {
                            {
                                damage = 1500;
                                width = 15;
                                length = 1000f;
                                keepVelocity = true;
                                moveInterp = Interp.pow4Out;
                                extensionProportion = 0f;
                                damageInterval = 6;
                                damageMult = 1f;
                                lifetime = 120;

                                pierceCap = -1;

                                triCap = true;
                                drawPositionLighting = false;
                                renderingDistortion = false;

                                Color c = lightningColor = hitColor = WHPal.SkyBlue.cpy();
                                colors = new Color[]{c.a(0.2f), c.a(0.5f), c.a(0.7f), c, Color.white};

                                chargeEffect = new MultiEffect(
                                        WHFx.trailCharge2(shoot.firstShotDelay, WHPal.SkyBlueF, 15, 1.5f, 80, 10).followParent(true),
                                        WHFx.lineCircleIn(30, WHPal.SkyBlueF, 35, 1.5f).startDelay(45),
                                        WHFx.genericCharge(shoot.firstShotDelay, WHPal.SkyBlueF, 5, 35)
                                ).rotWithParent(true);

                                shootEffect = WHFx.shoot3DWave(60, hitColor, 30, 5);

                                hitEffect = new MultiEffect(
                                        WHFx.generalExplosion(10, hitColor, 40, 2, false),
                                        WHFx.square(15, hitColor, 4, 40, 8),
                                        WHFx.hitSpark(20, hitColor, 6, 40, 1.5f, 10)
                                );
                            }

                            @Override
                            public void init(Bullet b) {
                                super.init(b);
                                if (!(b instanceof LaserDataBullet data)) return;
                                data.startLength = 0f;
                                data.currentLength = 0f;
                                data.deltaLength = 0f;
                                data.length = -1f;
                                b.fdata = 0f;
                            }

                            private float endpointStopLength(Bullet b, float rotation, float maxLength) {
                                float endX = b.x + Angles.trnsx(rotation, maxLength);
                                float endY = b.y + Angles.trnsy(rotation, maxLength);
                                float[] resultHolder = {maxLength};

                                Building absorber = Damage.findAbsorber(b.team, b.x, b.y, endX, endY);
                                if (absorber != null) {
                                    resultHolder[0] = Math.min(resultHolder[0], Math.max(0f, b.dst(absorber) - absorber.hitSize() * 0.5f));
                                }

                                Rect searchRect = Tmp.r2.setPosition(b.x, b.y).setSize(endX - b.x, endY - b.y).normalize();
                                WHUnits.nearbyEnemies(b.team, searchRect, unit -> {
                                    if (!unit.checkTarget(collidesAir, collidesGround) || !unit.hittable()) return;
                                    unit.hitbox(Tmp.r1);
                                    Vec2 hit = Geometry.raycastRect(b.x, b.y, endX, endY, Tmp.r1);
                                    if (hit == null) return;
                                    resultHolder[0] = Math.min(resultHolder[0], Mathf.dst(b.x, b.y, hit.x, hit.y));
                                });

                                return resultHolder[0];
                            }


                            @Override
                            public void draw(Bullet b) {
                                if (!(b instanceof LaserDataBullet data)) return;

                                float realLength = data.currentLength;
                                float rotation = b.rotation() + data.rotation;
                                float fadeIn = Mathf.clamp(b.time / fadeTime);
                                float fadeOut = Mathf.clamp((b.lifetime - b.time) / fadeTime);
                                float fade = fadeIn * fadeOut;
                                float pulse = 1f - oscMag + Mathf.absin(Time.time, oscScl, oscMag);
                                float layerWidth = width;
                                float endX = b.x + Angles.trnsx(rotation, realLength);
                                float endY = b.y + Angles.trnsy(rotation, realLength);


                                for (int i = 0; i < colors.length; i++) {
                                    float startWidth = layerWidth * fade * pulse;
                                    float endWidth = startWidth * 0.5f;
                                    float startHalf = startWidth * 0.5f;
                                    float endHalf = endWidth * 0.5f;

                                    Draw.z(Layer.bullet - 0.001f + i * 0.0009f);
                                    Draw.color(colors[i].cpy().a((float) i / colors.length * 0.5f + 0.5f));
                                    Fill.quad(
                                            b.x + Angles.trnsx(rotation + 90f, startHalf), b.y + Angles.trnsy(rotation + 90f, startHalf),
                                            b.x - Angles.trnsx(rotation + 90f, startHalf), b.y - Angles.trnsy(rotation + 90f, startHalf),
                                            endX - Angles.trnsx(rotation + 90f, endHalf), endY - Angles.trnsy(rotation + 90f, endHalf),
                                            endX + Angles.trnsx(rotation + 90f, endHalf), endY + Angles.trnsy(rotation + 90f, endHalf)
                                    );
                                    Fill.circle(b.x, b.y, startHalf);
                                    Fill.circle(endX, endY, endHalf);

                                    layerWidth *= lengthFalloff;
                                }
                                Draw.reset();

                                float tipFade = fade * pulse;
                                if (tipFade > 0.001f && realLength > 0.1f) {
                                    float tipOffset = Math.max(width * 0.8f, 6f);
                                    float fout2 = tipFade;

                                    for (int i = 0; i < colors.length; i++) {
                                        float layerScale = Math.max(0.1f, 1f - i * 0.2f);
                                        float strokeWidth = (width / 1.5f + Mathf.absin(Time.time, oscScl, oscMag)) * layerScale * fout2;

                                        Draw.z(Layer.bullet + 0.001f + i * 0.0009f);
                                        Draw.color(colors[i].cpy().a((float) i / colors.length * 0.5f + 0.5f));
                                        Fill.circle(endX, endY, width / 4f * fout2 * layerScale);
                                        float triangleRotation = (Time.time / 2f) % 360f;
                                        int triangleCount = 2;
                                        Rand rand = WHUtils.rand(b.id);
                                        for (int j = 0; j < triangleCount; j++) {
                                            Draw.color(colors[i].cpy().a((float) i / colors.length * 0.5f + 0.5f));
                                            float triangleAngle = rotation + rand.random(360) + triangleRotation + j * 360f / triangleCount;
                                            float index = fout2 * (0.8f - i * 0.2f);
                                            Drawf.tri(endX, endY, strokeWidth * 1.5f * index,
                                                    sideLength * fout2 * index, triangleAngle);
                                            Drawf.tri(endX, endY, strokeWidth * 1.5f * index,
                                                    sideLength * fout2 * index, triangleAngle + 180f);
                                        }
                                    }
                                }


                                Tmp.v1.trns(rotation, realLength * 1.1f);
                                Drawf.light(b.x, b.y, b.x + Tmp.v1.x, b.y + Tmp.v1.y, width * 0.85f * b.fout(), colors[0], 0.6f);
                                Draw.reset();
                            }

                            public Effect scEffect = new TrailEffect(60, 1000f, WHPal.SkyBlueF, hitColor, 1, 12, 2)
                                    .layer(Layer.effect + 1).drawTri(true)
                                    .trailUpdater((e, trail, x, y, w, len, index) -> {
                                        if (!(e.data instanceof float[] path)) return;

                                        float endX = path[0];
                                        float endY = path[1];
                                        float bend = path[2];
                                        float progress = e.fin(Interp.smooth);
                                        float angle = Angles.angle(x, y, endX, endY);

                                        Bezier.set(
                                                Tmp.v1.set(x, y),
                                                Tmp.v2.set((x + endX) * 0.5f + Angles.trnsx(angle + 90f, bend),
                                                        (y + endY) * 0.5f + Angles.trnsy(angle + 90f, bend)),
                                                Tmp.v3.set(endX, endY)
                                        );
                                        Bezier.valueAt(Tmp.v4, progress);

                                        float widthScale = Mathf.lerp(1f, 0.35f, progress) * e.fout();
                                        trail.length = Math.max(1, (int) (Interp.slope.apply(e.fin()) * len));
                                        trail.update(Tmp.v4.x, Tmp.v4.y, 0f, w * widthScale);
                                    }).trailDrawer((e, trail) -> {
                                        trail.draw(hitColor, trail.width());
                                        trail.drawCap(hitColor, trail.width());
                                    }).followParent(true);

                            @Override
                            public void update(Bullet b) {
                                if (!(b instanceof LaserDataBullet data)) return;
                                float rotation = b.rotation() + data.rotation;

                                float targetLength = length;
                                float stopLength = endpointStopLength(b, rotation, targetLength);
                                float desiredLength = targetLength * b.fin(moveInterp);
                                boolean wasStopped = data.length >= 0f && data.length < targetLength;
                                float nextLength = Math.min(desiredLength, stopLength);

                                if (wasStopped && stopLength > data.currentLength) {
                                    nextLength = Math.min(data.currentLength + targetLength * moveSpeed * Time.delta, nextLength);
                                }

                                data.currentLength = nextLength;
                                data.deltaLength = stopLength;
                                if (stopLength < targetLength && data.currentLength >= stopLength - 0.001f) {
                                    data.length = stopLength;
                                }
                                b.fdata = data.currentLength;

                                if (data.currentLength > 0.1f && b.timer(5, 10f) && !state.isPaused()) {
                                    float endX = b.x + Angles.trnsx(rotation, data.currentLength);
                                    float endY = b.y + Angles.trnsy(rotation, data.currentLength);
                                    MainRenderer.addShockCircle(
                                            endX,
                                            endY,
                                            Math.max(width * 2, 8f),
                                            20,
                                            1.5f
                                    );
                                }

                                if (b.timer(1, damageInterval)) {
                                    applyDamage(b);
                                }
                                if (shake > 0f) {
                                    Effect.shake(shake, shake, b);
                                }
                                updateBulletInterval(b);

                                float startOffset = Mathf.range(width * 0.7f);
                                float endOffset = startOffset * 0.5f + Mathf.range(width * 0.08f);
                                float startX = b.x + Angles.trnsx(rotation + 90f, startOffset);
                                float startY = b.y + Angles.trnsy(rotation + 90f, startOffset);
                                float endX = b.x + Angles.trnsx(rotation, data.currentLength) + Angles.trnsx(rotation + 90f, endOffset);
                                float endY = b.y + Angles.trnsy(rotation, data.currentLength) + Angles.trnsy(rotation + 90f, endOffset);
                                float bend = Mathf.range(width);

                                Floor floor = Vars.world.floorWorld(endX, endY);
                                if (b.timer(0, 2 * b.fin() + 1.5f)) {
                                    if (floor != null)
                                        groundEffect.at(endX, endY, b.rotation(), floor.mapColor.cpy().lerp(Color.black, 0.35f));
                                }

                                if (!(data.timer2.get(1, 10) && b.fin() < 0.5f) || state.isPaused()) return;

                                scEffect.at(startX, startY, rotation, new float[]{endX, endY, bend});

                            }

                            private boolean hasLargeForceField(Unit unit) {
                                for (Ability ability : unit.abilities) {
                                    if (ability instanceof ForceFieldAbility) return true;
                                    if (ability instanceof EllipseForceFieldAbility) return true;
                                }
                                return false;
                            }

                            @Override
                            public void hitEntity(Bullet b, Hitboxc entity, float health) {
                                super.hitEntity(b, entity, health);
                                boolean cutTarget = false;
                                if (!(entity instanceof Unit unit)) return;
                                if ((unit.shield() < 1000 * 20 || (hasLargeForceField(unit) && unit.shield < 1000 * 10))) {
                                    float followupDamage = b.damage * (1f - unit.healthf() / 0.5f) * 5f;
                                    float expectedHealth = unit.health() - b.damage - followupDamage;
                                    cutTarget = unit.isFlying() && (
                                            unit.healthf() < 0.25f ||
                                                    expectedHealth <= unit.maxHealth * 0.25f ||
                                                    unit.health() * unit.healthMultiplier < 40000f
                                    );

                                    if (cutTarget) {
                                        float cutAngle = b.rotation();
                                        float cutLength = Math.max(unit.bounds() * 1.1f, 36f);
                                        float cutX1 = unit.x + Angles.trnsx(cutAngle, cutLength);
                                        float cutY1 = unit.y + Angles.trnsy(cutAngle, cutLength);
                                        float cutX2 = unit.x + Angles.trnsx(cutAngle + 180f, cutLength);
                                        float cutY2 = unit.y + Angles.trnsy(cutAngle + 180f, cutLength);

                                        UnitCutter.cut(
                                                unit,
                                                cutX1, cutY1, cutX2, cutY2,
                                                unit.type.deathExplosionEffect,
                                                null
                                        );
                                    }
                                }

                                if (cutTarget) {
                                    Tmp.v3.trns(b.rotation(), b.fdata);
                                    PositionLightning.createEffect(b, Tmp.v3.add(b), hitColor, 2, Mathf.random(1, 2));
                                    return;
                                }

                                if (unit.shield() < 1000 * 20 || (hasLargeForceField(unit) && unit.shield < 1000 * 10)) {
                                    unit.damage(b.damage * (1f - unit.healthf() / 0.5f) * 5f);
                                    Tmp.v3.trns(b.rotation(), b.fdata);
                                    PositionLightning.createEffect(b, Tmp.v3.add(b), hitColor, 2, Mathf.random(1, 2));
                                    if (!unit.isFlying() && (unit.healthf() < 0.25f || unit.health() * unit.healthMultiplier < 40000f)) {
                                        unit.damagePierce(b.damage * 4f);
                                    }
                                }
                            }
                        };
                    }

                    protected Teamc findTarget(Unit unit, float x, float y, float range, boolean air, boolean ground) {
                        return Units.bestTarget(unit.team, x, y, range, (u) -> u.checkTarget(air, ground), (t) -> {
                            return ground;
                        }, (unit1, x4, y2) -> {
                            return -unit1.maxHealth - unit1.dst2(x4, y2) / 100f;
                        });
                    }
                };

                Weapon cmWeapon2 = new Weapon(name("c-moon-weapon2")) {
                    {
                        layerOffset = 0.01f;
                        reload = 160;

                        mirror = true;
                        alternate = false;
                        rotate = true;
                        rotateSpeed = 2;
                        shootSound = Sounds.shootTank;
                        ejectEffect = Fx.casing3Double;
                        for (int i = 0; i < 2; i++) {
                            int f = i;
                            int h = i + 1;
                            parts.addAll(
                                    new RegionPart("-barrel" + h) {{
                                        progress = PartProgress.recoil;
                                        heatColor = Pal.turretHeat;
                                        recoilIndex = f;
                                        under = true;
                                        moveY = -4f;
                                    }}
                            );
                        }
                        shoot = new ShootAlternate() {
                            {
                                barrels = 2;
                                spread = 14 / 4f;
                                shots = 2;
                                shotDelay = 10;
                            }
                        };

                        shootY = 60 / 4f;
                        recoil = 1.5F;

                        bullet = new TrailFadeBulletType(10, 500, name("energy-bullet")) {
                            {
                                tracerUpdateSpacing = 0.5f;
                                hitBlinkTrail = false;
                                despawnBlinkTrail = false;
                                tracers = 1;

                                shieldDamageMultiplier = 1.25f;

                                lifetime = 700 / speed;

                                width = 18;
                                height = width * 2.5f;
                                hitSize = 20f;

                                trailLength = 12;
                                trailWidth = 4;

                                lightning = 2;
                                lightningLength = 12;
                                lightningDamage = 80;
                                lightningType = new CritBulletType(0.001f, -1) {
                                    {
                                        critChance = 0.05f;
                                        critMultiplier = 1.75f;
                                        armorMultiplier = blockArmorMultiplier = 0.5f;
                                        lifetime = 30;
                                        lightColor = hitColor = WHPal.ShootOrange;
                                        hitEffect = WHFx.hitSpark(30, hitColor, 4, 20, 1, 6);
                                        despawnEffect = Fx.none;
                                        status = StatusEffects.shocked;
                                        statusDuration = 10f;
                                        hittable = false;
                                    }

                                    @Override
                                    public void draw(Bullet b) {
                                    }
                                };

                                keepVelocity = true;
                                pierce = true;
                                trailColor = frontColor = backColor = lightColor = hitColor = lightningColor = WHPal.ShootOrange;

                                armorMultiplier = blockArmorMultiplier = 0.25f;

                                pierceBuilding = true;
                                pierceCap = 2;

                                splashDamageRadius = 48;
                                splashDamage = damage / 2;

                                shootEffect = new MultiEffect(
                                        WHFx.shoot3DWave(60, hitColor, 40, 6),
                                        WHFx.hitSparkAng(30, hitColor, Pal.lightishGray, 8, 40, 15, 1f, 8)
                                );

                                hitEffect = new MultiEffect(
                                        WHFx.square(20, hitColor, 8, splashDamageRadius * 0.6f, 3),
                                        WHFx.trailHitSpark(30f, hitColor, 5, splashDamageRadius, 2f, 10f),
                                        WHFx.generalExplosion(10, hitColor, splashDamageRadius, 10, false));
                                despawnEffect = new MultiEffect(
                                        WHFx.circleOut(30, hitColor, splashDamageRadius)
                                );
                            }
                        };

                    }
                };

                Weapon cmWeapon3 = new Weapon(name("c-moon-weapon3")) {
                    {
                        reload = 20;
                        shootY = 45 / 4f;
                        rotate = true;
                        rotateSpeed = 4f;
                        layerOffset = 0.0001f;
                        recoil = 2;
                        recoilTime = 45f;
                        mirror = true;
                        alternate = false;
                        inaccuracy = 3;
                        shootSound = shootSpectre;
                        heatColor = WHPal.Heat;
                        cooldownTime = 10f;
                        shoot = new ShootAlternate() {{
                            barrels = 2;
                            shots = 4;
                            shotDelay = 5;
                            spread = 18 / 4f;
                        }};
                        bullet = new CritBulletType(10, 200, name("pierce")) {
                            {
                                width = 10;
                                height = width * 1.5f;
                                trailWidth = width / 3.5f;
                                trailLength = 8;

                                lifetime = 750 / speed;
                                splashDamageRadius = 40;
                                splashDamage = 100;
                                lightningDamage = 40;
                                lightning = 3;
                                lightningLength = 8;
                                lightningLengthRand = 6;
                                armorMultiplier = blockArmorMultiplier = 0.25f;

                                frontColor = WHPal.ShootOrangeLight;
                                hitColor = lightningColor = backColor = trailColor = WHPal.ShootOrange;


                                shootEffect = new MultiEffect(
                                        shootBigColor,
                                        WHFx.shootLineSmall(WHPal.ShootOrange)
                                );

                                trailChance = 0.1f;
                                trailEffect = WHFx.square(45, hitColor, 2, 25, 3);

                                hitShake = 3;
                                hitSound = explosionPlasmaSmall;
                                hitEffect = despawnEffect = new MultiEffect(
                                        WHFx.instHit(hitColor, true, 3, splashDamageRadius / 2),
                                        WHFx.lineCircleIn(20, hitColor, splashDamageRadius, 3),
                                        explosionSmokeEffect(30, hitColor, splashDamageRadius, 4, 10).startDelay(20f)
                                );
                            }
                        };
                    }
                };

                Weapon cmWeapon4 = new Weapon(name("macro-cannon")) {{
                    layerOffset = -1;
                    reload = 400;
                    recoil = 1.5F;
                    shootY = shootX = 0;
                    rotate = true;
                    rotationLimit = 90;
                    rotateSpeed = 1;

                    autoTarget = true;
                    controllable = false;

                    baseRotation = -90;
                    shootCone = 10f;
                    mirror = false;

                    inaccuracy = 4;

                    shootSound = shootTank;
                    alternate = false;
                    shake = 0.3F;

                    shoot = new ShootAlternate() {
                        {
                            barrels = 2;
                            spread = 6;
                            shots = 2;
                            shotDelay = 20;
                        }
                    };

                    bullet = new CritBulletType(12, 1500, name("pierce")) {
                        {
                            keepVelocity = true;

                            lifetime = 750 / speed;
                            fragOnHit = false;

                            status = WHStatusEffects.armorFracture;

                            statusDuration = 400.0F;
                            buildingDamageMultiplier = 0.75f;
                            splashDamage = damage * 2;
                            splashDamageRadius = 80;

                            armorMultiplier = blockArmorMultiplier = 0.25f;
                            shieldDamageMultiplier = 10;
                            pierceCap = 2;

                            trailEffect = Fx.vapor;
                            trailInterval = 1f;

                            width = 30;
                            height = width * 4;

                            hitSize = 20f;

                            hitColor = lightningColor = backColor = trailColor = WHPal.ShootOrange.cpy();
                            frontColor = WHPal.ShootOrangeLight.cpy().lerp(Color.white, 0.25f);

                            shootEffect = new MultiEffect(
                                    WHFx.shootLine(30, 30),
                                    WHFx.instShoot(hitColor, frontColor),
                                    shootBig2,
                                    new Effect(70f, e -> {
                                        rand.setSeed(e.id);
                                        for (int i = 0; i < 13; i++) {
                                            v.trns(e.rotation + rand.range(30f), rand.random(e.finpow() * 60));
                                            e.scaled(e.lifetime * rand.random(0.3f, 1f), b -> {
                                                color(e.color, Pal.lightishGray, b.fin());
                                                Fill.circle(e.x + v.x, e.y + v.y, b.fout() * 7 + 0.3f);
                                            });
                                        }
                                    })
                            );
                            despawnEffect = new MultiEffect(
                                    WHFx.arcBurst3D(40, hitColor, 1, splashDamageRadius, 3, 150, 3),
                                    WHFx.instHit(hitColor, true, 4, splashDamageRadius),
                                    WHFx.generalExplosion(60, hitColor, splashDamageRadius, 10, false)
                            );

                            hitEffect =
                                    new MultiEffect(
                                            WHFx.generalExplosion(60, hitColor, splashDamageRadius, 10, false),
                                            WHFx.circleOut(40, hitColor, splashDamageRadius).startDelay(30),
                                            WHFx.hitSpark(40, Pal.missileYellowBack, 20, splashDamageRadius, 2, 12f)
                                    );


                            fragLifeMax = 1.5f;
                            fragLifeMin = 0.5f;
                            fragVelocityMax = 2;

                            fragBullets = 5;
                            fragBullet = new CritBulletType() {
                                {

                                    critMultiplier = 2f;
                                    critChance = 0.08f;

                                    lightning = 2;
                                    lightningLength = 15;
                                    lightningDamage = 100;
                                    drag = 0.016f;

                                    lifetime = 30;

                                    speed = 5;
                                    sprite = "shell";
                                    knockback = 8;
                                    width = 8;
                                    height = 8;
                                    lightningColor = frontColor = hitColor = trailColor = backColor = WHPal.ShootOrange.cpy();
                                    trailLength = 12;
                                    trailWidth = 2;
                                    trailChance = 0.01f;
                                    damage = 500;
                                    splashDamageRadius = 64;
                                    shieldDamageMultiplier = 10;
                                    splashDamage = 250;
                                    despawnEffect = hitEffect = new MultiEffect(
                                            WHFx.instRotation(20, hitColor, splashDamageRadius + 10, 45, false),
                                            WHFx.trailLighting(30, hitColor, 3, splashDamageRadius + 10, 8, 1.5f, 12f, false),
                                            WHFx.trailHitSpark(20, hitColor, 5, splashDamageRadius, 2, 10),
                                            WHFx.square(20, hitColor, 10, splashDamageRadius, 5),
                                            WHFx.generalExplosion(10, hitColor, splashDamageRadius, 10, false));
                                }

                                @Override
                                public void hitEntity(Bullet b, Hitboxc other, float initialHealth) {
                                    super.hitEntity(b, other, initialHealth);
                                    if (other instanceof Shieldc s) {
                                        s.shield(s.shield() - shieldDamageMultiplier * b.damage() * b.damageMultiplier() - 0.05f * s.shield());
                                    }
                                }

                                @Override
                                public void createSplashDamage(Bullet b, float x, float y) {
                                    super.createSplashDamage(b, x, y);
                                    if (splashDamageRadius <= 0f || b.absorbed) return;

                                    WHUnits.nearbyEnemies(b.team, x, y, splashDamageRadius, unit -> {
                                        if (!unit.checkTarget(collidesAir, collidesGround)) return;
                                        unit.shield(unit.shield() - shieldDamageMultiplier * b.damage() * b.damageMultiplier() - 0.05f * unit.shield());
                                    });
                                }
                            };
                        }

                        @Override
                        public void hitEntity(Bullet b, Hitboxc other, float initialHealth) {
                            super.hitEntity(b, other, initialHealth);
                            if (other instanceof Shieldc s) {
                                s.shield(s.shield() - shieldDamageMultiplier * b.damage() * b.damageMultiplier() - 0.05f * s.shield());
                            }
                        }
                    };

                }};

                Weapon cmweapon5 = new Weapon(name("gun-mount-2")) {
                    {
                        layerOffset = 0.003f;
                        rotate = true;
                        rotateSpeed = 2;
                        mirror = true;
                        alternate = false;
                        reload = 20;
                        shootSound = shootArc;
                        shootY = 24 / 4f;

                        bullet = new ChainLightingBulletType(150) {
                            {
                                maxHit = 4;
                                length = 400;
                                hitColor = lightColor = lightningColor = WHPal.ShootOrange;
                                shootEffect = WHFx.shootLine(15, 15);
                                hitEffect = WHFx.lightningHitSmall;
                            }
                        };
                    }
                };

                Weapon cmweapon7 = new Weapon(name("nova-cannon")) {
                    public class NovaCannonMount extends WeaponMount {
                        float lockedAimX;
                        float lockedAimY;
                        boolean hasLockedAim;

                        NovaCannonMount(Weapon weapon) {
                            super(weapon);
                        }
                    }

                    public Effect targetMarker;

                    {
                        layerOffset = 0.003f;
                        rotate = false;
                        shootCone = 35f;
                        mirror = false;
                        alternate = false;
                        reload = 600;
                        shootSound = shootArc;
                        shoot.firstShotDelay = 150;
                        mountType = NovaCannonMount::new;

                        parentizeEffects = true;
                        targetMarker = new Effect(shoot.firstShotDelay, (e) -> {
                            Draw.z(Layer.buildBeam);
                            float f = Mathf.curve(e.fout(), 0, 0.1f);
                            float f2 = e.fin(Interp.smooth) * f;
                            Draw.color(WHPal.SkyBlueF, f);
                            stroke(e.fout() * 4);
                            float range = 20 * 8f;
                            WHLines.circle(e.x, e.y, f2 * range);

                            Draw.color(WHPal.SkyBlue, 0.6f * f2);
                            Fill.circle(e.x, e.y, f2 * range);

                            for (int i = 0; i < 4; i++) {
                                Tmp.v1.trns(i * 90, range * e.fin(Interp.pow2Out));
                                Drawf.tri(e.x + Tmp.v1.x, e.y + Tmp.v1.y, range / 8, range / 2, i * 90 - 180f);
                            }

                            for (int i = 0; i < 4; i++) {
                                Drawf.tri(e.x, e.y, range / 7, range / 2 * f2, i * 90);
                            }
                        });

                        bullet = new TrailFadeBulletType(25, 4000, name("energy-bullet")) {
                            {
                                pierceCap = 2;
                                pierceBuilding = true;
                                shieldDamageMultiplier = 3f;
                                pierceArmor = true;
                                hitSize = 20f;
                                splashDamage = 1200;
                                splashDamageRadius = 20 * 8f;
                                keepVelocity = true;
                                width = 15;
                                height = width * 4;
                                trailWidth = 2;
                                trailLength = 35;
                                lightningDamage = 200;
                                lightning = 3;
                                lightningLength = 15;
                                lightningLengthRand = 20;
                                frontColor = WHPal.SkyBlue;
                                trailColor = hitColor = backColor = lightColor = lightningColor = WHPal.SkyBlueF;
                                chargeEffect = new MultiEffect(
                                        new Effect(shoot.firstShotDelay - 30, e -> {
                                            float rad = splashDamageRadius * e.fout(Interp.pow2Out);
                                            float w = 6 * e.fin(Interp.pow3Out);
                                            rand.setSeed(e.id);

                                            Drawn.pseudo3dRing(e.x, e.y, rad, w, 0.28f, rand.random(90), Tmp.c1.set(hitColor.cpy()).a(0.75f));
                                        }).startDelay(30),
                                        new Effect(shoot.firstShotDelay, e -> {
                                            float rad = splashDamageRadius * e.fout(Interp.pow2Out);
                                            float w = 6 * e.fin(Interp.pow3Out);
                                            rand.setSeed(e.id);
                                            Drawn.pseudo3dRing(e.x, e.y, rad * 0.75f, w, 0.28f, rand.random(45, 120), Tmp.c1.set(hitColor.cpy()).a(0.75f));
                                        }),
                                        trailCharge2(shoot.firstShotDelay, hitColor, 20, 2, 100, 3),
                                        trailCharge(shoot.firstShotDelay, hitColor, 20, 2, 100, 3),
                                        genericCharge(shoot.firstShotDelay, frontColor, 20, 100)
                                ).rotWithParent(true);
                                shootEffect = new MultiEffect(
                                        WHFx.instShoot(hitColor, WHPal.SkyBlueF),
                                        WHFx.shoot3DWave(60, hitColor, 120, 6),
                                        WHFx.shootLine(30, 120),
                                        WHFx.lineCircleOut(30, hitColor, 120, 4));
                                smokeEffect = Fx.hitLaserColor;
                                despawnEffect = new MultiEffect(
                                        WHFx.circleOut(120, hitColor, splashDamageRadius),
                                        WHFx.instRotation(120, hitColor, splashDamageRadius * 0.7f, 360, true),
                                        WHFx.trailHitSpark(120, hitColor, 50, splashDamageRadius * 1.5f, 1.5f, 10),
                                        WHFx.trailLighting(90, hitColor, 6, splashDamageRadius, 12, 2, 14, false)
                                );
                                trailChance = 0.3f;
                                trailInterval = 1f;
                                hitEffect = new MultiEffect(
                                        WHFx.generalExplosion(20, hitColor, splashDamageRadius, 4, true),
                                        WHFx.generalExplosion(120, hitColor, splashDamageRadius, 4, false),
                                        WHFx.instHit(hitColor, false, 4, splashDamageRadius * 0.7f),
                                        WHFx.hitPoly(120, hitColor, hitColor, 20, splashDamageRadius, 12, 6, 60));
                                trailEffect = WHFx.square(120, hitColor, 2, 10, 3f);
                                frontColor = Color.white;
                                hitSound = Sounds.none;
                            }

                            @Override
                            public void hitEntity(Bullet b, Hitboxc entity, float health) {
                                super.hitEntity(b, entity, health);
                                if (entity instanceof Healthc h) {
                                    h.damage(splashDamage * armor / 10);
                                }

                                WHUnits.nearbyEnemies(b.team, b.x, b.y, splashDamageRadius, unit -> {
                                    if (unit.healthMultiplier() > 1) {
                                        unit.apply(WHStatusEffects.powerReduce1, 240);
                                        unit.damage(splashDamage * unit.healthMultiplier());
                                    }
                                });
                            }

                            @Override
                            public void despawned(Bullet b) {
                                super.despawned(b);

                                Vec2 vec = new Vec2().set(b);

                                float damageMulti = b.damageMultiplier();
                                Team team = b.team;
                                for (int i = 0; i < 5; i++) {
                                    int finalI = i;
                                    Time.run(i * (despawnEffect.lifetime - 40) / 5, () -> {
                                        Damage.damage(team, vec.x, vec.y, (splashDamageRadius - 40f / 5) * finalI, splashDamage * damageMulti, finalI < 2);
                                    });
                                }
                            }
                        };
                    }

                    @Override
                    protected void shoot(Unit unit, WeaponMount mount, float shootX, float shootY, float rotation) {
                        NovaCannonMount novaMount = (NovaCannonMount) mount;
                        novaMount.lockedAimX = mount.aimX;
                        novaMount.lockedAimY = mount.aimY;
                        novaMount.hasLockedAim = true;
                        targetMarker.at(novaMount.lockedAimX, novaMount.lockedAimY, rotation, WHPal.SkyBlue);

                        super.shoot(unit, mount, shootX, shootY, rotation);
                    }

                    @Override
                    protected void bullet(Unit unit, WeaponMount mount, float xOffset, float yOffset, float angleOffset, Mover mover) {
                        NovaCannonMount novaMount = (NovaCannonMount) mount;
                        float currentAimX = mount.aimX;
                        float currentAimY = mount.aimY;
                        if (novaMount.hasLockedAim) {
                            mount.aimX = novaMount.lockedAimX;
                            mount.aimY = novaMount.lockedAimY;
                        }

                        super.bullet(unit, mount, xOffset, yOffset, angleOffset, mover);
                        mount.aimX = currentAimX;
                        mount.aimY = currentAimY;

                        Bullet fired = mount.bullet;
                        if (fired == null || !novaMount.hasLockedAim) return;

                        float flightSpeed = fired.vel.len();
                        if (flightSpeed <= 0.0001f) return;

                        float flightAngle = Angles.angle(fired.x, fired.y, novaMount.lockedAimX, novaMount.lockedAimY);
                        fired.initVel(flightAngle, flightSpeed);
                        fired.lifetime = Mathf.dst(fired.x, fired.y, novaMount.lockedAimX, novaMount.lockedAimY) / flightSpeed;
                    }
                };

                Weapon cmdweapon1 = new PointDefenseBulletWeapon(name("c-moon-weapon4")) {{
                    x = 328 / 4f;
                    y = 388 / 4f;
                    reload = 2f;
                    rotateSpeed = 10;
                    alternate = false;
                    mirror = true;

                    damageTargetWeight = 20;

                    targetInterval = 5f;
                    targetSwitchInterval = 5f;

                    recoil = 2;
                    recoilTime = 5f;

                    shootSound = shootScepter;
                    inaccuracy = 0.5f;

                    layerOffset = 0.01f;

                    parts.addAll(new BarrelPart("-barrel") {{
                        x = y = 0;
                        intervalWidth = 15 / 4f;
                        reloadProgress = heatProgress = progress = PartProgress.recoil;
                    }});

                    bullet = new InterceptorBulletType(12, 150) {
                        {
                            lifetime = 350 / speed;
                            ammoMultiplier = buildingDamageMultiplier = 0.3f;
                            width = 10;
                            height = 20;
                            trailColor = backColor = hitColor = WHPal.ShootOrange;
                            trailWidth = 2f;
                            trailLength = 10;

                            shootY = 67 / 4f;

                            hitSize = 10;
                            shootEffect = shootBig2;
                            hitEffect = despawnEffect = new MultiEffect(
                                    WHFx.hitSpark(30, hitColor, 5, 20, 1, 7),
                                    WHFx.square(30, hitColor, 3, 25, 4),
                                    WHFx.circleOut(18, 22, 2)
                            );
                        }
                    };
                }};

                Weapon cmdweapon2 = new WHPointDefenseWeapon(name("gun-mount-2")) {
                    {
                        layerOffset = 0.003f;
                        color = WHPal.ShootOrangeLight;
                        display = false;
                        rotate = true;
                        rotateSpeed = 3;
                        mirror = true;
                        alternate = false;
                        reload = 12;
                        targetInterval = 6.0F;
                        targetSwitchInterval = 6.0F;
                        beamEffect = Fx.chainLightning;
                        shootY = 24 / 4f;

                        bullet = new BulletType() {
                            {
                                shootEffect = WHFx.shootLineSmall(color);
                                hitEffect = WHFx.lightningHitSmall;
                                hitColor = color;
                                maxRange = 600.0F;
                                damage = 150.0F;
                            }
                        };
                    }
                };


                weapons.addAll(
                        cmWeapon1,
                        copyAndMove(cmWeapon1, 0, 79 / 4f),

                        copyAndMove(cmWeapon2, 182 / 4f, 52 / 4f),
                        copyAndMoveAnd(cmWeapon2, 0 / 4f, -284 / 4f, w -> w.mirror = false),
                        copyAndMove(cmWeapon2, 326 / 4f, -332 / 4f),
                        copyAndMove(cmWeapon2, 438 / 4f, -412 / 4f),

                        copyAndMove(cmWeapon3, 278 / 4f, 388 / 4f),
                        copyAndMove(cmWeapon3, 295 / 4f, 180 / 4f),

                        copyAndMove(cmWeapon4, 250 / 4f, 672 / 4f),
                        copyAndMove(cmWeapon4, 250 / 4f, 448 / 4f),
                        copyAndMove(cmWeapon4, 360 / 4f, 222 / 4f),
                        copyAndMove(cmWeapon4, 250 / 4f, 100 / 4f),

                        copyAndMoveAnd(cmWeapon4, -250 / 4f, 672 / 4f, w -> w.baseRotation = 90),
                        copyAndMoveAnd(cmWeapon4, -250 / 4f, 448 / 4f, w -> w.baseRotation = 90),
                        copyAndMoveAnd(cmWeapon4, -360 / 4f, 222 / 4f, w -> w.baseRotation = 90),
                        copyAndMoveAnd(cmWeapon4, -250 / 4f, 100 / 4f, w -> w.baseRotation = 90),

                        copyAndMove(cmweapon5, 150 / 4f, 432 / 4f),
                        copyAndMove(cmweapon5, 358 / 4f, 180 / 4f),

                        copyAndMove(cmweapon7, 0f, 923 / 4f),


                        copyAndMoveAnd(laserW, 166 / 4f, 276 / 4f, w -> {
                            w.recoil = 0;
                            laserW.alternate = false;
                            ((LightingLaserBulletType) w.bullet).length = 500;
                            ((LightingLaserBulletType) w.bullet).recoil = 0;
                        }),

                        copyAndMove(cmdweapon1, -230 / 4f, -172 / 4f),
                        copyAndMove(cmdweapon2, 150 / 4f, 532 / 4f)

                );


              /*  weapons.add(new Weapon("wh-c-moon-weapon1") {
                    {
                        reload = 20.0F;
                        rotate = true;
                        rotateSpeed = 3.0F;
                        alternate = false;
                        x = -97.5F;
                        y = -73.25F;
                        shootY = 20.0F;
                        shoot = new ShootAlternate() {
                            {
                                barrels = 2;
                                spread = 7.5F;
                            }
                        };
                        bullet = new PositionLightningBulletType(200.0F) {
                            {
                                maxRange = 600.0F;
                                rangeOverride = 600.0F;
                                hitColor = lightColor = lightningColor = WHPal.WHYellow;
                                shootEffect = WHFx.hitSparkLarge;
                                hitEffect = WHFx.lightningHitSmall;
                                spawnBullets.add(new LaserBulletType(800.0F) {
                                    {
                                        status = WHStatusEffects.plasma;
                                        statusDuration = 80.0F;
                                        shootEffect = Fx.bigShockwave;
                                        sideAngle = 25.0F;
                                        sideWidth = 1.35F;
                                        sideLength = 90.0F;
                                        colors = new Color[]{Color.valueOf("FBE5BFFF"), Color.valueOf("FFFBBDE1"), Color.valueOf("FFFBBDE1")};
                                        width = 11.0F;
                                        length = 600.0F;
                                    }
                                });
                            }
                        };
                    }
                });

                weapons.add(new Weapon("wh-c-moon-weapon4") {
                    {
                        reload = 600.0F;
                        recoil = 1.5F;
                        x = 0.0F;
                        y = 0.0F;
                        range = 800.0F;
                        shootY = 16.75F;
                        rotate = false;
                        mirror = false;
                        rotateSpeed = 3.0F;
                        inaccuracy = 1.8F;
                        alternate = false;
                        shake = 0.3F;
                        ejectEffect = none;
                        shootCone = 30.0F;
                        shoot.firstShotDelay = 180.0F;
                        shootSound = WHSounds.laser5;
                        shootStatus = StatusEffects.unmoving;
                        shootStatusDuration = 180.0F;
                        bullet = new BasicBulletType() {
                            {
                                parts.add(new ShapePart() {
                                    {
                                        color = Color.valueOf("000000ff");
                                        circle = true;
                                        radius = 23.0F;
                                        radiusTo = 30.0F;
                                        layer = 114.0F;
                                    }
                                }, new ShapePart() {
                                    {
                                        color = Color.valueOf("FFFBBDE1");
                                        circle = true;
                                        radius = 30.0F;
                                        radiusTo = 40.0F;
                                        layer = 110.0F;
                                    }
                                });
                                spin = -11.0F;
                                homingPower = 0.03F;
                                homingRange = 50.0F;
                                damage = 400.0F;
                                speed = 5.0F;
                                lifetime = 200.0F;
                                trailLength = 45;
                                trailWidth = 9.0F;
                                hittable = false;
                                absorbable = false;
                                trailColor = WHPal.WHYellow;
                                trailInterval = 1.0F;
                                trailRotation = true;
                                trailEffect = new ParticleEffect() {
                                    {
                                        interp = Interp.pow10Out;
                                        line = true;
                                        lenFrom = 60.0F;
                                        lenTo = 0.0F;
                                        strokeFrom = 5.0F;
                                        strokeTo = 0.0F;
                                        length = -100.0F;
                                        baseLength = 0.0F;
                                        lifetime = 60.0F;
                                        colorFrom = Color.valueOf("FFFBBDE1");
                                        colorTo = Color.valueOf("FFFBBDE1");
                                        cone = 18.0F;
                                    }
                                };
                                hitEffect = despawnEffect = none;
                                shootEffect = none;
                                chargeEffect = new MultiEffect(new WaveEffect() {
                                    {
                                        lifetime = 99.0F;
                                        sizeFrom = 190.0F;
                                        sizeTo = 0.0F;
                                        strokeFrom = 0.0F;
                                        strokeTo = 10.0F;
                                        colorFrom = colorTo = WHPal.WHYellow;
                                    }
                                }, new WaveEffect() {
                                    {
                                        startDelay = 49.0F;
                                        interp = Interp.circleIn;
                                        lifetime = 50.0F;
                                        sizeFrom = 190.0F;
                                        sizeTo = 0.0F;
                                        strokeFrom = 0.0F;
                                        strokeTo = 10.0F;
                                        colorFrom = colorTo = WHPal.WHYellow;
                                    }
                                }, new WHEffect(180.0F, (e) -> {
                                    Draw.color(WHPal.WHYellow);
                                    Fill.circle(e.x, e.y, 23.0F * e.finpow());
                                    float z = Draw.z();
                                    Draw.z(212.0F);
                                    Draw.color(Color.black);
                                    Fill.circle(e.x, e.y, 20.0F * e.finpow());
                                    Draw.z(z);
                                    Angles.randLenVectors(e.id, e.particles(e.id, 16), 60.0F * e.foutpow(), Mathf.randomSeed(e.id, 360.0F), 360.0F, (x, y) -> {
                                        Draw.color(WHPal.WHYellow);
                                        Fill.circle(e.x + x, e.y + y, 12.0F * e.foutpow());
                                        float zs = Draw.z();
                                        Draw.z(210.0F);
                                        Draw.color(Color.black);
                                        Fill.circle(e.x + x, e.y + y, 12.0F * e.foutpow());
                                        Draw.z(zs);
                                    });
                                }));
                                chargeSound = chargeCorvus;
                                fragBullets = 1;
                                fragRandomSpread = 0.0F;
                                fragBullet = new BlackHoleBulletType() {
                                    {
                                        keepVelocity = false;
                                        inRad = 32.0F;
                                        outRad = drawSize = 88.0F;
                                        accColor = WHPal.WHYellow;
                                        speed = 0.0F;
                                        lifetime = 150.0F;
                                        splashDamageRadius = 180.0F;
                                        splashDamage = 1500.0F;
                                        despawnEffect = hitEffect = new MultiEffect(WHFx.smoothColorCircle(95.0F, WHPal.WHYellow, splashDamageRadius * 1.25F), WHFx.circleOut(WHPal.WHYellow, splashDamageRadius * 1.25F), WHFx.hitSparkLarge);
                                        fragBullets = 15;
                                        fragVelocityMax = 1.3F;
                                        fragVelocityMin = 0.5F;
                                        fragLifeMax = 1.3F;
                                        fragLifeMin = 0.4F;
                                        fragBullet = new LightningLinkerBulletType(3.5F, 800.0F) {
                                            {

                                                size = 12.0F;
                                                randomLightningNum = 2;
                                                lightning = 2;
                                                lightningLength = 10;
                                                lightningLengthRand = 3;
                                                effectLightningChance = 0.25F;
                                                lightningCone = 360.0F;
                                                lightningDamage = 200.0F;
                                                linkRange = 150.0F;
                                                lightningColor = WHPal.WHYellow;
                                                drag = 0.04F;
                                                knockback = 0.8F;
                                                lifetime = 90.0F;
                                                splashDamageRadius = 64.0F;
                                                splashDamage = 800.0F;
                                                backColor = trailColor = hitColor = WHPal.WHYellow;
                                                frontColor = WHPal.WHYellow;
                                                despawnShake = 7.0F;
                                                lightRadius = 30.0F;
                                                lightColor = WHPal.WHYellow;
                                                lightOpacity = 0.5F;
                                                trailLength = 20;
                                                trailWidth = 3.5F;
                                            }
                                        };
                                    }
                                };
                            }
                        };
                    }
                });*/
            }
        };

        air7Enemy = new GeminiUnitType("air7-enemy") {
            {
                constructor = GeminiUnit::new;

                flying = true;

                speed = 0.5f;
                rotateSpeed = 0.07f;
                faceTarget = false;
                hitSize = 150;
                armor = 65;
                health = 400 * 1000;
                healColor = Team.crux.color;
                fogRadius = range * 0.7f;
                lowAltitude = true;

                ammoCapacity = 90000;

                targetFlags = new BlockFlag[]{BlockFlag.turret, null};

                lowHealthSpecialBullet(WHBulletsOther.GeminiBullet1);

                engineSize = -1f;

                for (int i = 0; i < 7; i++) {
                    addEngine(330 / 4f - 1 + i, -364 / 4f - i / 2f, 0f, 2, false);
                }

                for (int i = 0; i < 5; i++) {
                    addEngine(-315 / 4f - 1 + i, -382 / 4f, 0f, 2, false);
                }

                for (int i = 0; i < 6; i++) {
                    addEngine(-157 / 4f - 6 + i * 2, -475 / 4f, 0f, 3f, false);
                }

                for (int i = 0; i < 4; i++) {
                    addEngine(122 / 4f + i, -365 / 4f, 0f, 2, false);
                }

                for (int i = 0; i < 4; i++) {
                    addEngine(199 / 4f + i, -458 / 4f, 0f, 2, false);
                }

                engines.add(
                        new WHUnitEngine(-154 / 4f, -448 / 4f, 0, 40, 3) {{
                            line = true;
                        }},
                        new WHUnitEngine(65 / 4f, -368 / 4f, 10, 30, 2) {{
                            line = true;
                        }}
                );

                Color bc = Pal.coalBlack.cpy().a(0.85f);

                Weapon a7laserrw = new HealthStateWeapon(name("small-cannon")) {
                    {
                        shootY = 64 / 4f;
                        reload = 120;
                        rotate = true;
                        mirror = false;
                        alternate = false;
                        rotateSpeed = 2f;
                        shootSound = shootMissile;
                        recoil = 2.0F;
                        shoot = new ShootAlternate() {
                            {
                                spread = 30 / 4f;
                                shots = 2;
                                shotDelay = 10;
                                firstShotDelay = 30;
                            }
                        };

                        parentizeEffects = true;

                        bullet = new LightingLaserBulletType(250) {{
                            Color color = hitColor = lightningColor = WHPal.BossColor.cpy();
                            chargeEffect = WHFx.genericCharge(shoot.firstShotDelay, hitColor, 5, 30).followParent(true);
                            lifetime = 50;
                            length = 450;
                            width = 30;
                            pierceCap = 4;
                            laserAbsorb = false;
                            sideAngle = 90;
                            sideLength = 15;
                            colors = new Color[]{color.a(0.4f), color.a(0.7f), color, Color.white};
                        }};

                        switchBulletHealthf = 0.6f;
                        lowHealthShoot = new ShootMulti(
                                new ShootAlternate() {
                                    {
                                        spread = 30 / 4f;
                                        shots = 2;
                                        firstShotDelay = 30;
                                    }
                                },
                                new ShootPattern() {{
                                    shots = 2;
                                    shotDelay = 20;
                                }}
                        );
                        lowHealthBullet = new LightingLaserBulletType(350) {
                            {
                                pierceArmor = true;
                                Color color = hitColor = lightningColor = WHPal.BossColor.cpy();
                                laserEffect = Fx.none;
                                chargeEffect = WHFx.genericCharge(30, hitColor, 5, 30).followParent(true);
                                hitEffect = new MultiEffect(
                                        /*WHFx.shuttle(30, hitColor, Pal.coalBlack.cpy().a(0.85f), true, 50, -1),*/
                                        WHFx.generalExplosion(20, hitColor, 30, 5, false),
                                        WHFx.hitSparkAng(30, hitColor, hitColor, 8, 40, 15, 1.5f, 10)
                                );
                                lifetime = 50;
                                length = 450;
                                width = 30;
                                pierceCap = 5;
                                laserAbsorb = false;
                                sideAngle = 90;
                                sideLength = 15;
                                colors = new Color[]{color.a(0.4f), color.a(0.7f), bc};

                                fragOnHit = true;
                                fragBullets = 1;
                                fragBullet = new SizeDamageBullet() {
                                    {
                                        sizeDamageCreate.lightning = 1;
                                        sizeDamageCreate.lightningDamage = 12;
                                        sizeDamageCreate.lightningLength = 10;
                                        damageInterp = Interp.linear;

                                        lifetime = 20;
                                        maxDamageMultiple = 4;
                                        hitSizeDamage = 100;
                                        maxHitSizeScale = 5 * 8 * 8;
                                        hitSizeLightingScale = 4;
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
                                        float size = Math.min(s.hitSize() / 2, 15);
                                        if (Mathf.chance(0.32) || data.size < 8) {
                                            float sd = Mathf.random(size * 2f, size * 4);
                                            WHFx.shuttle(30, hitColor, bc, true, 1, 1)
                                                    .at(s.getX() + Mathf.range(size), s.getY() + Mathf.range(size), Mathf.chance(0.5) ? 45 : 135, hitColor, sd);
                                        }
                                    }
                                };
                            }

                            @Override
                            public void hitEntity(Bullet b, Hitboxc entity, float health) {
                                super.hitEntity(b, entity, health);
                                Vec2 v = new Vec2().set(entity);
                                /*  Drawn.randFadeLightningEffect(b.x,b.y,5,20,hitColor,true)*/
                                chainLightningFadeReversed.at(v.x, v.y, 12f, hitColor, v);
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
                        };
                    }
                };

                Weapon a7laserrw2 = new HealthStateWeapon(name("air-enemy-weapon4")) {{
                    reload = 30;
                    ejectEffect = Fx.none;
                    recoil = 2f;
                    shootSound = WHSounds.laser3;
                    velocityRnd = 0.15f;
                    inaccuracy = 2f;

                    rotate = true;
                    rotateSpeed = 1.5f;
                    mirror = false;

                    shootY = 16 / 4f;

                    bullet = new DelayedPointBulletType() {{
                        lifetime = 30;
                        damage = 200;
                        splashDamage = 200;
                        splashDamageRadius = 40;
                        maxRange = range = 500;
                        width = 16f;
                        square = true;

                        Color c = hitColor = lightningColor = WHPal.BossColor.cpy();
                        shootEffect = WHFx.hitSpark(20, c, 10, 20, 1, 5f);
                        colors = new Color[]{c.a(0.3f), c.a(0.7f), c, Color.white};
                        hitEffect = despawnEffect = new MultiEffect(
                                WHFx.trailHitSpark(30, hitColor, 5, splashDamageRadius, 1.5f, 10f),
                                WHFx.linePolyOut(30, hitColor, 15, 3, 4, 0)
                        );
                    }};

                    switchBulletHealthf = 0.7f;
                    lowHealthShoot = new ShootPattern() {{
                        shotDelay = 10;
                        shots = 2;
                    }};
                    lowHealthBullet = new DelayedPointBulletType() {
                        {
                            lifetime = 20;
                            damage = 300;
                            splashDamage = 100;
                            splashDamageRadius = 40;
                            maxRange = range = 500;
                            width = 20;
                            square = true;
                            renderingDistortion = true;
                            pathDistortionRectWidthScale = 4;

                            Color c = hitColor = lightningColor = WHPal.BossColor.cpy();
                            shootEffect = WHFx.hitSpark(20, c, 10, 20, 1, 5f);
                            colors = new Color[]{c.a(0.3f), c.a(0.7f), bc};

                            trailChance = 1;
                            trailSpacing = 50;
                            trailEffect = WHFx.square(30, hitColor, 1, 20, 4);

                            hitEffect = despawnEffect = new MultiEffect(
                                    WHFx.instRotation(30, hitColor, splashDamageRadius, 45, false),
                                    WHFx.trailHitSpark(30, hitColor, 5, splashDamageRadius, 1.5f, 10f),
                                    WHFx.linePolyOut(30, hitColor, splashDamageRadius, 3, 4, 0)
                            );

                            fragBullets = 2;
                            fragBullet = new LightningBulletType() {{
                                damage = 75;
                                ammoMultiplier = 1f;
                                lightningColor = bc;
                                lightningLength = 10;
                                armorMultiplier = 2;
                                lightningType = WHBulletsOther.DarkLighting;
                            }};
                        }

                        @Override
                        public void draw(Bullet b) {
                            super.draw(b);
                            if (!(b.data instanceof DelayedPointBulletData data)) return;
                            Position target = data.target;

                            float tX = target.getX();
                            float tY = target.getY();
                            float cwidth = width / 1.4f * b.fout();
                            float compound = 1f;
                            compound *= Mathf.pow(lengthFalloff, colors.length - 1);

                            Draw.z(EFFECT_BOTTOM);
                            Color color = bc;
                            Draw.color(color);
                            float s = (cwidth *= compound) * (b.fout() * 2 + 1) / 3;
                            Lines.stroke(s);
                            Lines.line(b.x, b.y, tX, tY, false);
                            float r = b.rotation() + 45f;
                            Fill.square(b.x, b.y, 1.25f * cwidth * b.fout(), r);
                            Fill.square(tX, tY, 1.25f * cwidth * b.fout(), r);
                            Fill.square(Mathf.lerp(b.x, tX, b.fin()),
                                    Mathf.lerp(b.y, tY, b.fin()), 2 * (s + width / 8f) * (1 + b.fout()) * 0.5f * b.fin(), r);

                            Draw.z(EFFECT_MASK);
                            Draw.color(color);
                            Lines.stroke(s);
                            Lines.line(b.x, b.y, tX, tY, false);
                            Fill.square(b.x, b.y, 1.25f * cwidth * b.fout(), r);
                            Fill.square(tX, tY, 1.25f * cwidth * b.fout(), r);
                            Fill.square(Mathf.lerp(b.x, tX, b.fin()),
                                    Mathf.lerp(b.y, tY, b.fin()), 2 * (s + width / 8f) * (1 + b.fout()) * 0.5f * b.fin(), r);
                        }
                    };
                }};

                Weapon a7laserrw3 = new HealthStateWeapon(name("")) {
                    {
                        shootRequireHealthf = 0.5f;
                        shootCone = 180;
                        predictTarget = false;
                        top = false;
                        mirror = false;
                        rotate = true;
                        x = y = shootX = shootY = 0.0F;
                        continuous = false;
                        rotateSpeed = 100;
                        reload = 600;
                        range = 600;
                        inaccuracy = 20f;

                        shoot = new ShootSummon(0, 0, 250, 0) {
                            {
                                shots = 4;
                                shotDelay = 20;
                            }

                            @Override
                            public void shoot(int totalShots, BulletHandler handler, @Nullable Runnable barrelIncrementer) {
                                for (int i = 0; i < shots; i++) {
                                    Tmp.v1.trns(Mathf.random(360f), Mathf.random(hitSize / 2, radius + hitSize / 2));

                                    handler.shoot(x + Tmp.v1.x, y + Tmp.v1.y, Mathf.range(spread), firstShotDelay + shotDelay * i);
                                }
                            }
                        };

                        shake = 13.0F;
                        shootSound = Sounds.none;
                        bullet = WHBulletsOther.GeminiBullet2;
                    }
                };

                Weapon a7laserrw4 = new HealthStateWeapon(name("air-enemy-weapon1")) {
                    {
                        reload = 150;
                        recoil = 2;
                        x = 167 / 4f;
                        y = -106 / 4f;
                        shootY = 40 / 4f;
                        minWarmup = 0.9f;
                        shootWarmupSpeed = 0.06f;

                        mirror = false;
                        rotateSpeed = 1;
                        rotate = true;

                        shootSound = WHSounds.sniperShoot;

                        shoot.shots = 2;
                        shoot.shotDelay = 60;
                        shoot.firstShotDelay = 30;

                        bullet = new MultiTrailBulletType(15, 450, name("pierce")) {
                            {

                                width = 12;
                                height = width * 2.5f;

                                lifetime = 700 / speed;
                                keepVelocity = false;
                                splashDamage = damage;
                                splashDamageRadius = 90;

                                lightningColor = lightColor = hitColor = trailColor = backColor = WHPal.BossColor;

                                frontColor = hitColor.cpy().lerp(Color.white, 0.5f);

                                lightning = 3;
                                lightningLength = 6;
                                lightningLengthRand = 8;
                                lightningDamage = 50;

                                hittable = false;

                                offset = 10;
                                subTrails = 3;
                                trailLength = 20;
                                subTrailWidth = 1.5f;
                                trailWidth = width / 3f;
                                despawnShake = 10;

                                shootEffect = new MultiEffect(
                                        shootBigColor,
                                        WHFx.shoot3DWave(30, hitColor, 60, 5),
                                        WHFx.instShoot(hitColor, frontColor),
                                        WHFx.linePolyOut(30, hitColor, 4, 2, 6, 0),
                                        linePolyOut(15, hitColor, 40, 2, 6, 0).startDelay(15f)
                                );

                                hitEffect = new MultiEffect(
                                        WHFx.shuttle(60, backColor, frontColor, true, splashDamageRadius / 2, 45),
                                        WHFx.shuttle(60, backColor, frontColor, true, splashDamageRadius / 2, 135).startDelay(20f),
                                        WHFx.trailCircleHitSpark(60, hitColor, 12, splashDamageRadius + 10, 1.5f, 10f),
                                        WHFx.instHit(hitColor, true, 3, splashDamageRadius)
                                );

                                despawnEffect = new MultiEffect(
                                        WHFx.circleOut(90, hitColor, splashDamageRadius),
                                        WHFx.generalExplosion(90, hitColor, splashDamageRadius, 6, true)
                                );

                                fragBullets = 5;
                                fragBullet = new CritBulletType(3, 200) {{
                                    width = height = 14;
                                    shrinkX = shrinkY = 1;
                                    trailLength = 5;
                                    trailWidth = 2;
                                    drag = 0.02f;
                                    lifetime = 32;
                                    splashDamage = damage;
                                    splashDamageRadius = 40;
                                    frontColor = lightningColor = lightColor = hitColor = trailColor = backColor = WHPal.BossColor;

                                    hitEffect = despawnEffect = new MultiEffect(
                                            WHFx.instRotation(30, hitColor, splashDamageRadius * 0.8f, 90, false),
                                            WHFx.hitPoly(30, hitColor, hitColor, 5, splashDamageRadius, 4, 5, 45),
                                            WHFx.trailCircleHitSpark(30, hitColor, 5, splashDamageRadius, 1f, 6)
                                    );
                                }};
                            }

                            @Override
                            public void drawTrail(Bullet b) {
                                drawTrails(b);
                            }

                            @Override
                            public void draw(Bullet b) {
                                drawTrail(b);
                                Draw.color(WHPal.BossColor);
                                float wx = b.x, wy = b.y, warmup = 1 + 1.5f * Mathf.curve(b.fin(), 0, 0.5f);
                                float scl = 0.75f, w = 23 / 4f * warmup, h = 140 / 4f * warmup;
                                Drawn.drawLaserSpear(wx, wy, w, h, b.rotation());
                            }
                        };

                        switchBulletHealthf = 0.4f;
                        lowHealthShoot.firstShotDelay = 30f;
                        lowHealthBullet = new MultiTrailBulletType(15, 400, name("pierce")) {
                            private final int geminiSpawnCount = 4;
                            private final float geminiSpawnInterval = 20;

                            private void spawnGeminiAroundOwner(Bullet b, @Nullable Teamc lockTarget) {
                                Entityc ownerRef = b.owner;
                                Team teamRef = b.team;
                                if (!(ownerRef instanceof Position)) return;
                                float spawnRadius = ownerRef instanceof Sized s ? s.hitSize() * 0.55f : 14f;

                                for (int i = 0; i < geminiSpawnCount; i++) {
                                    int idx = i;
                                    Time.run(geminiSpawnInterval * i, () -> {
                                        if (!(ownerRef instanceof Position op)) return;
                                        if (ownerRef instanceof Healthc h && !h.isValid()) return;

                                        float ang = 45 + idx * (360f / geminiSpawnCount);
                                        float sx = op.getX() + Angles.trnsx(ang, spawnRadius);
                                        float sy = op.getY() + Angles.trnsy(ang, spawnRadius);

                                        Bullet bullet = WHBulletsOther.GeminiBullet3.create(ownerRef, teamRef, sx, sy, ang);
                                        if (bullet == null) return;
                                        bullet.type.shootEffect.at(sx, sy, ang);
                                        if (bullet instanceof WHBulletsOther.GeminiLockBullet gb) {
                                            gb.lockTarget = lockTarget;
                                        }
                                    });
                                }
                            }

                            {
                                width = 12;
                                height = width * 2.5f;

                                lifetime = 550 / speed;
                                keepVelocity = false;
                                splashDamage = damage;
                                splashDamageRadius = 90;

                                lightningColor = lightColor = hitColor = trailColor = backColor = WHPal.BossColor;

                                frontColor = Pal.coalBlack;

                                lightning = 8;
                                lightningLength = 6;
                                lightningLengthRand = 8;
                                lightningDamage = 50;
                                lightningType = WHBulletsOther.DarkLighting;

                                hittable = false;

                                offset = 5;
                                subTrails = 3;
                                trailLength = 12;
                                subTrailWidth = 1.5f;
                                trailWidth = width / 3f;

                                pierceCap = 2;
                                pierceBuilding = true;

                                despawnShake = 10;

                                shootEffect = new MultiEffect(
                                        shootBigColor,
                                        WHFx.shoot3DWave(30, hitColor, 60, 5),
                                        WHFx.instShoot(hitColor, frontColor),
                                        WHFx.linePolyOut(30, hitColor, 4, 2, 6, 0),
                                        linePolyOut(15, hitColor, 40, 2, 6, 0).startDelay(15f)
                                );

                                hitEffect = new MultiEffect(
                                        WHFx.shuttle(60, backColor, frontColor, true, splashDamageRadius, 45),
                                        WHFx.shuttle(60, backColor, frontColor, true, splashDamageRadius, 135).startDelay(20f),
                                        WHFx.trailCircleHitSpark(60, hitColor, 12, splashDamageRadius + 10, 1.5f, 10f),
                                        WHFx.instHit(hitColor, true, 3, splashDamageRadius * 2)
                                );

                                despawnEffect = new MultiEffect(
                                        WHFx.circleOut(90, hitColor, splashDamageRadius),
                                        WHFx.generalExplosion(90, hitColor, splashDamageRadius, 6, true)
                                );
                            }

                            @Override
                            public void drawTrail(Bullet b) {
                                drawTrails(b);
                            }

                            @Override
                            public void hitEntity(Bullet b, Hitboxc entity, float health) {
                                super.hitEntity(b, entity, health);
                                if (entity instanceof Healthc he && he.healthf() > 0.5f) {
                                    spawnGeminiAroundOwner(b, entity instanceof Teamc t ? t : null);
                                }
                            }

                            @Override
                            public void hitTile(Bullet b, Building build, float x, float y, float initialHealth, boolean direct) {
                                super.hitTile(b, build, x, y, initialHealth, direct);
                                if (build.healthf() > 0.5f) {
                                    spawnGeminiAroundOwner(b, build);
                                }
                            }

                            @Override
                            public void draw(Bullet b) {
                                drawTrail(b);
                                Draw.color(WHPal.BossColor);
                                float wx = b.x, wy = b.y, warmup = 1 + 1.5f * Mathf.curve(b.fin(), 0, 0.5f);
                                float scl = 0.75f, w = 23 / 4f, h = 140 / 4f * warmup;
                                Drawn.drawLaserSpear(wx, wy, w, h, b.rotation());
                                Draw.z(EFFECT_MASK);
                                Draw.color(Pal.coalBlack);
                                Drawn.drawLaserSpear(wx, wy, w * scl, h * scl, b.rotation());
                                Draw.z(EFFECT_BOTTOM);
                                Draw.color(Pal.coalBlack);
                                Drawn.drawLaserSpear(wx, wy, w * scl, h * scl, b.rotation());
                            }
                        };
                    }


                    @Override
                    public void draw(Unit unit, WeaponMount mount) {
                        super.draw(unit, mount);
                        if (mount instanceof HealthStateMount hm) {

                            float
                                    rotation = unit.rotation - 90f,
                                    realRecoil = Mathf.pow(mount.recoil, recoilPow) * recoil,
                                    weaponRotation = rotation + (rotate ? mount.rotation : baseRotation),
                                    wx = unit.x + Angles.trnsx(rotation, x, y) + Angles.trnsx(weaponRotation, this.shootX, this.shootY) + Angles.trnsx(weaponRotation, 0f, -realRecoil),
                                    wy = unit.y + Angles.trnsy(rotation, x, y) + Angles.trnsy(weaponRotation, this.shootX, this.shootY) + Angles.trnsy(weaponRotation, 0f, -realRecoil),
                                    warmup = 1 - mount.smoothReload, scl = 0.75f, w = 23 / 4f, h = 140 / 4f * warmup;

                            if (warmup <= 0.001f) return;
                            Draw.z(Layer.bullet - 0.001f);
                            float pc = Mathf.clamp((1 - unit.healthf()) / switchBulletHealthf);
                            Draw.color(WHPal.BossColor);
                            Drawn.drawLaserSpear(wx, wy, w, h, weaponRotation + 90);

                            Draw.z(EFFECT_MASK);
                            Draw.color(WHPal.BossColor, Pal.coalBlack, pc);
                            Drawn.drawLaserSpear(wx, wy, w * scl, h * scl, weaponRotation + 90);
                            Draw.z(EFFECT_BOTTOM);
                            Draw.color(WHPal.BossColor, Pal.coalBlack, pc);
                            Drawn.drawLaserSpear(wx, wy, w * scl, h * scl, weaponRotation + 90);
                        }
                    }
                };


                Weapon a7EnMissile = new Weapon(name("air-enemy-weapon3")) {
                    {
                        reload = 90;
                        rotate = true;
                        mirror = false;
                        rotateSpeed = 1.5f;
                        shootSound = WHSounds.launch;
                        inaccuracy = 6;
                        alternate = true;
                        shoot = new ShootAlternate() {{
                            barrels = 3;
                            spread = 17 / 4f;
                            shots = 3;
                            shotDelay = 4f;
                        }};
                        bullet = new CritBulletType(10, 100, name("pierce")) {
                            {
                                hittable = false;
                                pierceArmor = true;
                                width = 10;
                                height = width * 3;
                                shrinkX = shrinkY = 0f;

                                splashDamage = damage;
                                splashDamageRadius = 30;


                                lightningColor = hitColor = backColor = trailColor = WHPal.BossColor;
                                frontColor = backColor.cpy().lerp(Color.white, 0.5f);

                                lifetime = 500 / speed;
                                damage = 80;
                                trailLength = 6;
                                trailWidth = 1.5f;
                                status = WHStatusEffects.armorFracture;
                                statusDuration = 120;
                                homingDelay = 10;
                                homingPower = 0.01f;
                                followAimSpeed = 1f;

                                trailChance = 0.1f;
                                trailEffect = new MultiEffect(
                                        WHFx.square(30, hitColor, 1, 30, 5),
                                        WHFx.tri(30, hitColor, 1, 25, 7)
                                );

                                despawnEffect = hitEffect = new MultiEffect(
                                        WHFx.square(60, hitColor, 6, 50, 7)

                                );
                                smokeEffect = hugeSmoke;
                                shootEffect = shootBigColor;
                                lightningDamage = 40;
                                lightning = 2;
                                lightningLength = 12;
                            }

                            @Override
                            public void update(Bullet b) {
                                super.update(b);
                                if (b.time < homingDelay) {
                                    float in = b.time / homingDelay;
                                    b.initVel(b.rotation(), speed / 2f * (1 - in));
                                } else {
                                    float in = Math.min(1, (b.time - homingDelay) / 9);
                                    b.initVel(b.rotation(), speed * 1.8f * in);
                                }
                            }
                        };
                    }
                };


                weapons.add(new HealthStateWeapon(name("small-cannon-3")) {
                    {
                        shootRequireHealthf = 0.5f;

                        x = -196 / 4f;
                        y = -12 / 4f;
                        mirror = false;
                        rotate = true;
                        rotateSpeed = 1.2f;
                        reload = 100;
                        recoil = 2;
                        recoilTime = 20;
                        shootCone = 20f;
                        inaccuracy = 0;
                        velocityRnd = 0.1f;
                        cooldownTime = 30;
                        shootY = 51 / 4f;
                        shootSound = WHSounds.launch;

                        shoot = new ShootHelix() {{
                            shots = 4;
                            shotDelay = 10;
                        }};

                        bullet = new CritBulletType(6, 100) {
                            {

                                width = 14;
                                height = width * 2;
                                pierceArmor = true;

                                backColor = lightningColor = hitColor = trailColor = WHPal.BossColor;

                                lifetime = 550 / speed;
                                trailLength = 12;
                                trailWidth = width / 4f;

                                splashDamage = damage;
                                splashDamageRadius = 50;

                                homingPower = 0.1f;
                                homingDelay = 60;
                                followAimSpeed = 1.5f;

                                pierceCap = 2;
                                pierceBuilding = true;

                                shootEffect = new MultiEffect(
                                        WHFx.shootLine(60, 30),
                                        shootBigColor);

                                despawnEffect = hitEffect = new MultiEffect(
                                        /*   WHFx.sharpBlast(hitColor, frontColor, 50, splashDamageRadius),*/
                                        WHFx.instRotation(20, hitColor, splashDamageRadius, 90, false),
                                        WHFx.generalExplosion(20, hitColor, splashDamageRadius, 5, false),
                                        WHFx.instHit(hitColor, true, 3, splashDamageRadius / 2)
                                );
                                shootEffect = shootBigColor;

                                intervalBullet = new LightningBulletType() {{
                                    damage = 90;
                                    collidesAir = true;
                                    lightningColor = WHPal.BossColor;
                                    lightningLength = 3;
                                    lightningLengthRand = 4;

                                    lightningType = new BulletType(0.0001f, 0f) {{
                                        lifetime = Fx.lightning.lifetime;
                                        hitEffect = Fx.hitLancer;
                                        despawnEffect = Fx.none;
                                        status = StatusEffects.shocked;
                                        statusDuration = 10f;
                                        hittable = false;
                                        lightColor = WHPal.BossColor;
                                    }};
                                }};

                                bulletInterval = 10f;

                                fragBullets = 2;
                                fragAngle = 30;
                                fragBullet = new CritBulletType(2, 100) {{
                                    lifetime = 20;
                                    width = 10;
                                    height = width * 2;
                                    hitSize = 10;
                                    splashDamage = damage;
                                    splashDamageRadius = 40;
                                    buildingDamageMultiplier = 2;
                                    frontColor = WHPal.BossColor;

                                    backColor = lightningColor = hitColor = trailColor = WHPal.BossColor;
                                    despawnEffect = hitEffect = new MultiEffect(
                                            WHFx.linePolyOut(13f, hitColor, splashDamageRadius, 2.5f, 4, 0),
                                            WHFx.trailHitSpark(13f, hitColor, 5, 45, 1.5f, 10)
                                    );
                                }};

                            }
                        };
                    }
                });

                weapons.add(new HealthStateWeapon(name("small-cannon")) {
                    {
                        reload = 120;
                        x = -114 / 4f;
                        y = -75 / 4f;
                        shootY = 64 / 4f;
                        rotate = true;
                        rotateSpeed = 2f;
                        layerOffset = 0.0001f;
                        recoil = 2;
                        recoilTime = 45f;
                        mirror = false;
                        inaccuracy = 3;
                        shootSound = shootSpectre;
                        heatColor = WHPal.Heat;
                        cooldownTime = 10f;
                        shoot = new ShootAlternate() {{
                            barrels = 2;
                            spread = 36 / 4f;
                            shots = 4;
                            shotDelay = 25f;
                        }};
                        bullet = new CritBulletType(10, 400, name("pierce")) {
                            {
                                width = 10;
                                height = width * 1.5f;
                                trailWidth = width / 3.5f;
                                trailLength = 10;

                                lifetime = 550 / speed;
                                splashDamageRadius = 80;
                                splashDamage = damage / 2;
                                lightningDamage = 40;
                                lightning = 3;
                                lightningLength = 8;
                                lightningLengthRand = 10;

                                buildingDamageMultiplier = 2.5f;
                                armorMultiplier = 1.5f;

                                hitColor = lightningColor = backColor = trailColor = WHPal.BossColor;


                                shootEffect = new MultiEffect(
                                        shootBigColor,
                                        WHFx.shootLineSmall(hitColor)
                                );

                                trailInterval = 10;
                                trailEffect = new MultiEffect(
                                        WHFx.square(45, hitColor, 2, 25, 6),
                                        WHFx.instTrail(hitColor, 0, false)
                                );
                                trailRotation = true;


                                hitShake = 3;
                                hitSound = explosionPlasmaSmall;
                                hitEffect = despawnEffect = new MultiEffect(
                                        WHFx.instHit(hitColor, true, 3, splashDamageRadius / 2),
                                        WHFx.lineCircleIn(20, hitColor, splashDamageRadius, 3),
                                        WHFx.trailHitSpark(60, hitColor, 5, 45, 1.5f, 10),
                                        WHFx.generalExplosion(40, hitColor, splashDamageRadius, 5, false).startDelay(20),
                                        explosionSmokeEffect(30, hitColor, splashDamageRadius, 4, 10).startDelay(20f)
                                );
                            }
                        };

                        switchBulletHealthf = 0.7f;
                        lowHealthShoot = shoot;
                        lowHealthBullet = new TrailFadeBulletType(10, 550, name("pierce")) {
                            {
                                tracerUpdateSpacing = 0.5f;
                                hitBlinkTrail = false;
                                despawnBlinkTrail = false;
                                tracers = 2;

                                buildingDamageMultiplier = 2.3f;
                                armorMultiplier = 1.5f;

                                width = 10;
                                height = width * 1.5f;
                                trailWidth = width / 3.5f;
                                trailLength = 10;

                                lifetime = 600 / speed;
                                splashDamageRadius = 80;
                                splashDamage = damage;
                                lightningDamage = 70;
                                lightning = 3;
                                lightningLength = 8;
                                lightningLengthRand = 10;

                                lightningType = WHBulletsOther.DarkLighting;

                                frontColor = Pal.coalBlack;
                                hitColor = lightningColor = backColor = trailColor = WHPal.BossColor;

                                shootEffect = new MultiEffect(
                                        shootBigColor,
                                        WHFx.shootLineSmall(hitColor)
                                );

                                trailInterval = 15;
                                trailEffect = new MultiEffect(
                                        WHFx.square(45, hitColor, 2, 25, 6),
                                        WHFx.instTrail(hitColor, 240, false)
                                );
                                trailRotation = true;

                                hitShake = 3;
                                hitSound = explosionPlasmaSmall;
                                hitEffect = despawnEffect = new MultiEffect(
                                        WHFx.shuttle(60, backColor, frontColor, true, splashDamageRadius / 1.5f, -1),
                                        WHFx.instHit(hitColor, true, 3, splashDamageRadius / 2),
                                        WHFx.lineCircleIn(20, hitColor, splashDamageRadius, 3),
                                        WHFx.square(60, hitColor, 15, splashDamageRadius, 6),
                                        WHFx.trailHitSpark(60, hitColor, 10, splashDamageRadius, 1.5f, 10),
                                        WHFx.generalExplosion(40, hitColor, splashDamageRadius, 5, false).startDelay(20),
                                        explosionSmokeEffect(30, hitColor, splashDamageRadius, 4, 10).startDelay(20f)
                                );
                                fragBullets = 3;
                                fragBullet = new CritBulletType(3.4f, 100, "missile-large") {{
                                    collides = false;
                                    collidesTiles = false;
                                    splashDamageRadius = 40f;
                                    splashDamage = 100f;
                                    lightColor = backColor = trailColor = hitColor = WHPal.BossColor;
                                    drag = 0.02f;
                                    hitEffect = new MultiEffect(
                                            WHFx.lineCircleIn(20, hitColor, splashDamageRadius, 3),
                                            WHFx.circleOut(30, hitColor, splashDamageRadius).startDelay(20),
                                            WHFx.trailHitSpark(60, hitColor, 4, splashDamageRadius, 1.5f, 10)
                                    );
                                    despawnEffect = Fx.scatheSlash;
                                    knockback = 0.8f;
                                    lifetime = 23f;
                                    width = height = 15;

                                    frontColor = WHPal.BossColor;
                                    smokeEffect = Fx.shootBigSmoke2;
                                    despawnShake = 7f;
                                    lightRadius = 30f;
                                    lightOpacity = 0.5f;

                                    trailLength = 20;
                                    trailWidth = 3.5f;
                                    trailEffect = Fx.none;
                                }};
                            }

                            @Override
                            public void draw(Bullet b) {
                                drawTrail(b);
                                drawParts(b);
                                float shrink = shrinkInterp.apply(b.fout());
                                float height = this.height * ((1f - shrinkY) + shrinkY * shrink);
                                float width = this.width * ((1f - shrinkX) + shrinkX * shrink);
                                float offset = -90 + (spin != 0 ? Mathf.randomSeed(b.id, 360f) + b.time * spin : 0f) + rotationOffset;

                                Color mix = Tmp.c1.set(mixColorFrom).lerp(mixColorTo, b.fin());

                                Draw.mixcol(mix, mix.a);

                                if (backRegion.found()) {
                                    Draw.color(backColor);
                                    Draw.rect(backRegion, b.x, b.y, width, height, b.rotation() + offset);
                                }

                                Draw.z(EFFECT_MASK);
                                Draw.color(frontColor);
                                Draw.rect(frontRegion, b.x, b.y, width, height, b.rotation() + offset);

                                Draw.z(EFFECT_BOTTOM);
                                Draw.color(frontColor);
                                Draw.rect(frontRegion, b.x, b.y, width, height, b.rotation() + offset);

                                Draw.reset();
                            }
                        };
                    }
                });

                weapons.add(new Weapon(name("tankAG-weapon2")) {
                    {
                        reload = 60;
                        recoil = 2;
                        x = 186 / 4f;
                        y = -242 / 4f;
                        shootY = 80 / 4f;

                        shoot = new ShootAlternate() {
                            {
                                barrels = 2;
                                spread = 46 / 4f;
                                shots = 10;
                                shotDelay = 4;
                            }
                        };

                        mirror = false;
                        rotateSpeed = 2;
                        rotate = true;
                        inaccuracy = 3;

                        shootSound = shootSpectre;
                        ejectEffect = Fx.casing4;

                        bullet = new CritBulletType(15, 200) {
                            {
                                width = 10;
                                height = width * 4;

                                pierceCap = 3;
                                splashDamage = damage;
                                splashDamageRadius = 32;
                                lifetime = 440 / speed;
                                hitSound = explosion;
                                shootEffect = shootTitan;
                                smokeEffect = shootBigSmoke;
                                frontColor = Pal.coalBlack;
                                hitColor = backColor = lightColor = trailColor = WHPal.BossColor;

                                hitEffect = new MultiEffect(
                                        WHFx.trailHitSpark(30f, hitColor, 4, 40, 1.5f, 10f)
                                );
                                despawnEffect = new MultiEffect(
                                        WHFx.square(30, hitColor, 20, 30, 5),
                                        WHFx.generalExplosion(10, hitColor, 30, 10, false));
                            }

                            @Override
                            public void draw(Bullet b) {
                                float scl = 0.5f;
                                Draw.color(backColor);
                                Drawf.tri(b.x, b.y, width, height / 2, b.rotation());
                                Drawf.tri(b.x, b.y, width, height / 2, b.rotation() - 180);
                                Draw.z(EFFECT_MASK);
                                Draw.color(frontColor);
                                Drawf.tri(b.x, b.y, width * scl, height / 2 * scl, b.rotation());
                                Drawf.tri(b.x, b.y, width * scl, height / 2 * scl, b.rotation() - 180);
                                Draw.z(EFFECT_BOTTOM);
                                Draw.color(frontColor);
                                Drawf.tri(b.x, b.y, width * scl, height / 2 * scl, b.rotation());
                                Drawf.tri(b.x, b.y, width * scl, height / 2 * scl, b.rotation() - 180);
                            }
                        };
                    }
                });

                weapons.addAll(
                        copyAndMove(a7laserrw, -123 / 4f, 272 / 4f),
                        copyAndMove(a7laserrw, 200 / 4f, 350 / 4f),
                        copyAndMove(a7laserrw2, -227 / 4f, 365 / 4f),
                        copyAndMove(a7laserrw2, -132 / 4f, 108 / 4f),
                        copyAndMove(a7laserrw3, 0, 0),
                        copyAndMove(a7laserrw4, 185 / 4f, -33 / 4f),
                        copyAndMove(a7laserrw4, -108 / 4f, -298 / 4f),
                        copyAndMove(a7EnMissile, 157 / 4f, 109 / 4f)
                );
            }
        };

        revenge = new RevengeUnitType("revenge") {
            {
                constructor = RevengeUnit::new;

                speed = 0.7f;
                range = 600;
                rotateSpeed = 0.2f;

                health = 280 * 1000;
                armor = 40;
                hitSize = 100;
                healColor = Team.crux.color;
                fogRadius = range * 0.3f;
                lightRadius = 600;

                ammoCapacity = 30000;
                flyingLayer = Layer.bullet - 0.1f;
                flying = true;
                faceTarget = false;

                targetFlags = new BlockFlag[]{BlockFlag.turret, null};

                engineOffset = 45.25f;
                engineSize = -1;

                for (int i = 0; i < 5; i++) {
                    addEngine(-7 + i * 2, -107f, 0f, 3f, true);
                }

                for (int i = 0; i < 3; i++) {
                    addEngine(7 + i, -107f, 0f, 1f, true);
                }

                for (int i = 0; i < 8; i++) {
                    addEngine(-36 + i, -83.25f, 0f, 2, false);
                }

                for (int i = 0; i < 10; i++) {
                    addEngine(35 + 1.5f * i, -113f, 2, 2, false);
                }

                abilities.add(new AdaptedHealAbility(2000, 10 * 60f, hitSize * 2f, healColor).modify(a -> {
                    a.selfHealReloadTime = a.reload;
                    a.selfHealAmount = 0.35f / 60f;
                }));

                class SKEngine extends UnitEngine {
                    final float triScl = 1;

                    public SKEngine(float x, float y, float radius, float rotation) {
                        super(x, y, radius, rotation);
                    }

                    public void draw(Unit unit) {
                        UnitType type = unit.type;
                        float scale = type.useEngineElevation ? unit.elevation : 1f;

                        if (scale <= 0.0001f) return;

                        float rot = unit.rotation - 90;

                        Color color = unit.team.color;
                        float alpha = AirRaiderUnitType.alphaOf(unit);

                        Tmp.v1.set(x, y).rotate(rot).add(unit);
                        float ex = Tmp.v1.x, ey = Tmp.v1.y;

                        Draw.color(color, color.a * alpha);
                        Fill.circle(ex, ey, (radius + Mathf.absin(Time.time, 4f, radius / 4f)) * scale
                        );

                        float ang = Time.time * 1.5f;
                        for (int i : Mathf.signs) {
                            WHUtils.tri(ex, ey, radius / 3f * triScl, radius * 2.35f * triScl, ang + 90 * i);
                        }

                        ang *= -1.5f;
                        for (int i : Mathf.signs) {
                            WHUtils.tri(ex, ey, radius / 4f * triScl, radius * 1.85f * triScl, ang + 90 * i);
                        }

                        Draw.color(Color.white, alpha);
                        Fill.circle(ex, ey, (radius + Mathf.absin(Time.time, 4f, radius / 4f)) * 0.785f * scale);

                        Draw.color(Color.black, alpha);
                        Fill.circle(ex, ey, (radius + Mathf.absin(Time.time, 4f, radius / 4f)) * 0.7f * scale);

                    }
                }
                engines.add(new SKEngine(-36.25f, 4, 10f, -90f));
                engines.add(new AncientEngine(-36.25f, 4, 10f, -90f) {{
                    forceZ = Layer.flyingUnit - 1f;
                    alphaBase = alphaSclMin = 1;
                }});
                engineLayer = Layer.effect + 0.005f;

                weapons.add(new WHPointDefenseWeapon() {
                    {
                        beamEffect = Fx.chainLightning;
                        mirror = false;
                        x = -36.25f;
                        y = 5;
                        reload = 5f;
                        targetInterval = 10f;
                        targetSwitchInterval = 8f;
                        shootSound = shootLaser;

                        bullet = new BulletType() {{
                            shootEffect = none;
                            reflectable = absorbable = collides = false;
                            hitEffect = WHFx.lightningHitSmall;
                            maxRange = 320f;
                            damage = 200f;
                        }};
                    }

                    @Override
                    protected void shoot(Unit unit, WeaponMount mount, float shootX, float shootY, float rotation) {
                        if (!(mount.target instanceof Bullet)) return;

                        Bullet target = (Bullet) mount.target;
                        if (target.damage() > bullet.damage) {
                            target.damage(target.damage() - bullet.damage);
                        } else {
                            target.remove();
                        }

                        beamEffect.at(shootX, shootY, rotation, unit.team.color, new Vec2().set(target));
                        bullet.shootEffect.at(shootX, shootY, rotation, unit.team.color);
                        bullet.hitEffect.at(target.x, target.y, 12f, unit.team.color);
                        shootSound.at(shootX, shootY, Mathf.random(0.9f, 1.1f));
                        mount.recoil = 1f;
                        mount.heat = 1f;
                    }
                });

                weapons.add(new Weapon(name + "-weapon1") {{
                    reload = 240f;
                    shootY = -218 / 4f;
                    shootX = 224 / 4f;
                    x = y = 0;
                    mirror = rotate = false;
                    shootCone = 175f;
                    shoot = new ShootBarrel() {{
                        barrels = new float[]
                                {
                                        0, 20f, -90f,
                                        0, 10f, -90f,
                                        0, 0, -90f,
                                        0, -10f, -90f,
                                        0, -20f, -90f
                                };
                        shots = 20;
                        shotDelay = 5;
                    }};

                    velocityRnd = 0.05f;
                    shootSound = WHSounds.launch;

                    bullet = new CritMissileBulletType(7f, 90, name("large-missile")) {
                        {
                            width = 20;
                            height = width * 1.5f;
                            shrinkY = 0f;
                            frontColor = WHPal.WHYellow2;
                            trailColor = backColor = hitColor = lightColor = lightningColor = WHPal.WHYellow;

                            homingPower = 0.08f;
                            homingDelay = 5f;
                            followAimSpeed = 6;

                            Color c = WHPal.WHYellow.cpy().lerp(Color.orange, 0.25f);
                            colors = new Color[]{c.a(0.55f), c.a(0.7f), c.a(0.8f), c, Color.white};

                            lifetime = 600 / speed;
                            hitEffect = WHFx.instHit(backColor, true, 2, 30f);
                            despawnEffect = WHFx.generalExplosion(10, hitColor, 24, 3, false);
                            smokeEffect = Fx.shootPyraFlame;
                            lightning = 2;
                            lightningLengthRand = 8;
                            lightningLength = 8;
                            lightningDamage = 35;

                            shieldDamageMultiplier = 1.5f;

                            trailWidth = 2f;
                            trailLength = 8;
                        }
                    };

                }});

                Weapon revengeMissile2 = new Weapon(name("small-cannon-3")) {
                    {
                        reload = 240;
                        recoil = 3;
                        mirror = false;
                        rotate = true;
                        rotateSpeed = 2;
                        shootY = 52 / 4f;
                        shootSound = WHSounds.launch;
                        shoot = new ShootAlternate(28 / 4f) {
                            {
                                shots = 2;
                                shotDelay = 20;
                            }
                        };
                        bullet = new MultiTrailBulletType(8, 500, name("energy-bullet")) {{
                            bloomBodyIntensity = 0.65f;
                            bloomTrailIntensity = 0.4f;

                            lifetime = 350 / speed;

                            width = 12;
                            height = width * 2.5f;
                            hitSize = 20f;

                            trailLength = 16;
                            trailWidth = 3;

                            keepVelocity = false;
                            absorbable = false;
                            trailColor = frontColor = backColor = lightColor = hitColor = lightningColor = WHPal.WHYellow;

                            splashDamageRadius = 56;
                            splashDamage = damage / 3;

                            buildingDamageMultiplier = 1.7f;
                            shieldDamageMultiplier = 0.7f;

                            shootEffect = WHFx.shootLine(30, 30);

                            hitEffect = new MultiEffect(
                                    WHFx.trailHitSpark(30f, hitColor, 5, splashDamageRadius, 2f, 10f),
                                    WHFx.generalExplosion(10, hitColor, splashDamageRadius, 10, false));
                            despawnEffect = new MultiEffect(
                                    WHFx.circleOut(30, hitColor, splashDamageRadius),
                                    WHFx.crossBlastArrow45(60, hitColor, hitColor, 5, 40, splashDamageRadius * 0.5f, splashDamageRadius)
                            );

                            intervalBullets = 2;
                            intervalDelay = 5;
                            intervalBullet = new CritBulletType(3, 90) {{
                                lightColor = backColor = trailColor = hitColor = WHPal.WHYellow;
                                lifetime = 30;
                                width = 8;
                                height = width * 2.5f;

                                rotateSpeed = 2;

                                hitEffect = despawnEffect = WHFx.generalExplosion(20, hitColor, 30, 3, true);

                                frontColor = Color.white;
                                smokeEffect = Fx.shootBigSmoke2;
                                despawnShake = 7f;
                                lightRadius = 30f;
                                lightOpacity = 0.5f;

                                trailLength = 6;
                                trailWidth = 3;
                                trailEffect = Fx.none;
                            }};

                            fragBullets = 6;
                            fragRandomSpread = 0;
                            fragLifeMax = fragLifeMin = 1;
                            fragVelocityMax = fragVelocityMin = 1;
                            fragSpread = 60;
                            fragOnAbsorb = false;
                            fragBullet = new CritBulletType(3.5f, 120) {
                                {
                                    splashDamageRadius = 40f;
                                    splashDamage = damage;
                                    lightColor = backColor = trailColor = hitColor = WHPal.WHYellow;

                                    hitEffect = new MultiEffect(
                                            WHFx.hitSpark(30, hitColor, 10, splashDamageRadius, 1.5f, 10),
                                            WHFx.circleOut(30, hitColor, splashDamageRadius));
                                    despawnEffect = WHFx.instRotation(30, hitColor, splashDamageRadius, 45, false);
                                    knockback = 0.8f;
                                    lifetime = 120 / speed;

                                    width = 12;
                                    height = width * 2.5f;

                                    rotateSpeed = 3;

                                    frontColor = Color.white;
                                    smokeEffect = Fx.shootBigSmoke2;
                                    lightRadius = 30f;
                                    lightOpacity = 0.5f;

                                    trailLength = 9;
                                    trailWidth = 2;
                                    trailEffect = Fx.none;
                                }

                                @Override
                                public void createFrags(Bullet b, float x, float y) {
                                    if (fragBullet != null && (fragOnAbsorb || !b.absorbed) && !(b.frags >= pierceFragCap && pierceFragCap > 0)) {
                                        for (int i = 0; i < fragBullets; i++) {
                                            float len = Mathf.random(fragOffsetMin, fragOffsetMax);
                                            float a = b.rotation() + Mathf.randomSeed(b.id, 180) + fragAngle + fragSpread * i - (fragBullets - 1) * fragSpread / 2f;
                                            fragBullet.create(b, x + Angles.trnsx(a, len), y + Angles.trnsy(a, len), a, Mathf.random(fragVelocityMin, fragVelocityMax), Mathf.random(fragLifeMin, fragLifeMax));
                                        }
                                        b.frags++;
                                    }
                                }
                            };

                        }};
                    }
                };

                weapons.add(new LaserPointDefenseWeapon(name("machine-gun-1")) {{
                    x = -24 / 4f;
                    y = 442 / 4f;
                    mirror = false;
                    rotate = true;
                    rotateSpeed = 5;
                    shootY = 23 / 4f;
                    damage = 1000 / 60f;
                    laserWidth = 2;
                    color = WHPal.WHYellow;
                    useTeamColor = false;

                    bullet = new BulletType() {{
                        damage = 4;
                        maxRange = 400;
                        collidesGround = false;
                    }};
                }});

                weapons.add(new Weapon(name + "-weapon3") {
                    {
                        layerOffset = 0.01f;
                        reload = 300;

                        x = 136f / 4f;
                        y = -63 / 4f;

                        mirror = false;
                        rotate = true;
                        rotateSpeed = 1;
                        shootSound = Sounds.shootTank;
                        ejectEffect = Fx.casing3Double;
                        parts.add(new RegionPart("-barrel") {
                            {
                                progress = PartProgress.recoil;
                                mirror = false;
                                under = true;
                                x = y = 0f;
                                moveY = -8;
                            }
                        });
                        shoot = new ShootAlternate() {
                            {
                                barrels = 2;
                                spread = 40 / 4f;
                                shots = 4;
                                shotDelay = 10;
                            }
                        };

                        shootY = 64 / 4f;
                        recoil = 1.5F;

                        bullet = new TrailFadeBulletType(8, 600, name("pierce")) {
                            {
                                tracerUpdateSpacing = 0.5f;
                                hitBlinkTrail = false;
                                despawnBlinkTrail = false;
                                tracers = 2;

                                buildingDamageMultiplier = 0.75f;
                                shieldDamageMultiplier = 1.25f;

                                lifetime = 450 / speed;

                                width = 18;
                                height = width * 2.5f;
                                hitSize = 20f;

                                trailLength = 12;
                                trailWidth = 4;

                                keepVelocity = false;
                                absorbable = false;
                                pierce = true;
                                trailColor = frontColor = backColor = lightColor = hitColor = lightningColor = WHPal.WHYellow;
                                pierceArmor = true;
                                pierceBuilding = true;
                                pierceCap = 2;

                                splashDamageRadius = 64;
                                splashDamage = damage / 3;

                                shootEffect = WHFx.instShoot(hitColor, hitColor);

                                hitEffect = new MultiEffect(
                                        WHFx.trailHitSpark(30f, hitColor, 5, splashDamageRadius, 2f, 10f),
                                        WHFx.generalExplosion(10, hitColor, splashDamageRadius, 10, false));
                                despawnEffect = new MultiEffect(
                                        WHFx.circleOut(30, hitColor, splashDamageRadius),
                                        WHFx.crossBlastArrow45(60, hitColor, hitColor, 5, 40, splashDamageRadius * 0.5f, splashDamageRadius)
                                );

                                fragOnHit = false;
                                fragBullets = 3;
                                fragBullet = new CritBulletType(3.4f, 70, "missile-large") {{
                                    collides = false;
                                    collidesTiles = false;
                                    splashDamageRadius = 40f;
                                    splashDamage = 100f;
                                    lightColor = backColor = trailColor = hitColor = WHPal.WHYellow;
                                    drag = 0.02f;
                                    hitEffect = WHFx.circleOut(30, hitColor, splashDamageRadius);
                                    despawnEffect = Fx.scatheSlash;
                                    knockback = 0.8f;
                                    lifetime = 23f;
                                    width = height = 15;

                                    frontColor = Color.white;
                                    smokeEffect = Fx.shootBigSmoke2;
                                    despawnShake = 7f;
                                    lightRadius = 30f;
                                    lightOpacity = 0.5f;

                                    trailLength = 20;
                                    trailWidth = 3.5f;
                                    trailEffect = Fx.none;
                                }};

                            }
                        };
                    }
                });

                Weapon revengeMissile = new Weapon(name("missile-launcher")) {
                    {
                        reload = 90;
                        rotate = true;
                        mirror = false;
                        rotateSpeed = 1.5f;
                        shootSound = WHSounds.launch;
                        inaccuracy = 6;
                        alternate = true;
                        shoot = new ShootAlternate() {{
                            barrels = 3;
                            spread = 17 / 4f;
                            shots = 3;
                            shotDelay = 4f;
                        }};
                        bullet = new CritMissileBulletType(6, 90, name("rocket")) {
                            {
                                hittable = false;
                                pierceArmor = true;
                                width = 10;
                                height = width * 2.2f;
                                shrinkX = shrinkY = 0f;

                                splashDamage = damage;
                                splashDamageRadius = 30;

                                lengthOffset = width - 2;
                                flameWidth = 2.5f;
                                flameLength = 15f;

                                weaveMag = 0.4f;
                                weaveScale = 10;
                                weaveRandom = true;
                                drawMissile = true;
                                lightningColor = hitColor = trailColor = WHPal.WHYellow;

                                Color c = WHPal.WHYellow.cpy().lerp(Color.orange, 0.25f);
                                colors = new Color[]{c.a(0.55f), c.a(0.7f), c.a(0.8f), c, Color.white};

                                lifetime = 380 / speed;
                                damage = 80;
                                trailLength = 6;
                                trailWidth = 1.5f;
                                statusDuration = 60;
                                homingDelay = lifetime / 2f;
                                homingPower = 0.01f;
                                followAimSpeed = 2f;

                                despawnEffect = hitEffect = new MultiEffect(
                                        WHFx.generalExplosion(10, hitColor, splashDamageRadius, 5, false),
                                        WHFx.instHit(hitColor, true, 2, 30f)
                                );
                                smokeEffect = hugeSmoke;
                                shootEffect = shootBigColor;
                                lightningDamage = 40;
                                lightning = 2;
                                lightningLength = 12;
                            }
                        };
                    }
                };

                Weapon revengeLaser = new Weapon(name("small-cannon")) {
                    {

                        shootY = 64 / 4f;
                        reload = 40;
                        rotate = true;
                        mirror = false;
                        rotateSpeed = 1.5F;
                        shootSound = shootMissile;
                        recoil = 2.0F;
                        shoot = new ShootAlternate() {
                            {
                                spread = 30 / 4f;
                                shots = 2;
                                shotDelay = 10;
                                firstShotDelay = 15f;
                            }
                        };

                        parentizeEffects = true;

                        bullet = new PositionLightningBulletType(300) {
                            {
                                float r = maxRange = 275;
                                shootSound = shootLaser;
                                hitColor = lightColor = lightningColor = WHPal.WHYellow;
                                shootEffect = WHFx.shootLine(20, 20);
                                hitEffect = WHFx.square(40, hitColor, 10, 40, 6);
                                spawnBullets.add(new LaserBulletType(250) {
                                    {
                                        sideWidth = 2;
                                        sideLength = 20;
                                        Color c = WHPal.WHYellow.cpy().lerp(Color.orange, 0.1f);
                                        colors = new Color[]{c.a(0.3f), c.a(0.5f), c.a(0.7f), c, WHPal.WHYellow2};
                                        width = 12;
                                        length = r;
                                    }
                                });
                            }
                        };
                    }
                };

                weapons.addAll(
                        copyAndMove(revengeMissile, 107 / 4f, 128 / 4f),
                        copyAndMove(revengeMissile, -120 / 4f, -108 / 4f),
                        copyAndMove(revengeMissile2, -59 / 4f, -13 / 4f),
                        copyAndMove(revengeMissile2, -59 / 4f, 119 / 4f),
                        copyAndMove(revengeLaser, -144 / 4f, -252 / 4f),
                        copyAndMove(revengeLaser, 69 / 4f, -345 / 4f)

                );
            }
        };


        air4Enemy = new WHUnitType("airEn4") {
            {
                lowAltitude = false;
                constructor = UnitTypes.flare.constructor;
                speed = 2.5f;
                rotateSpeed = 3;
                immunities.addAll(StatusEffects.electrified, StatusEffects.slow, WHStatusEffects.powerReduce1);
                hitSize = 35;
                flying = true;
                health = 10000;
                armor = 22f;
                itemCapacity = 0;
                outlineRadius = 3;
                outlineColor = WHPal.Outline;
                singleTarget = true;

                engines.addAll(
                        new UnitEngine(0, -68f / 4f, 6, 0)
                );
                setEnginesMirror(new UnitEngine(-40 / 4f, -75f / 4f, 4, 0));
                engineLayer = Layer.effect - 0.001f;

                abilities.add(new BoostAbility(1.5f, 60) {{
                    trailLength = 15;
                }});

                range = 300;

                Weapon weapon1 = new Weapon(name(name + "-weapon-1")) {
                    {
                        x = 60 / 4f;
                        y = 0;
                        reload = 60;
                        xRand = 1;
                        rotate = false;
                        shoot.shots = 6;
                        shoot.shotDelay = 6;
                        inaccuracy = 2;
                        shootSound = WHSounds.laser5;
                        velocityRnd = 0.1f;

                        bullet = new CritBulletType(7, 80) {
                            {
                                critChance = 0.08f;
                                blockArmorMultiplier = 0.5f;
                                height = 20;
                                width = height / 2;
                                lifetime = 300 / speed;//300

                                pierceCap = 3;
                                pierceBuilding = true;
                                trailRotation = true;
                                knockback = 0.3f;

                                lightning = 1;
                                lightningLength = 8;
                                lightningDamage = 35;

                                reflectable = false;
                                shrinkX = shrinkY = 0;

                                frontColor = WHPal.BossColor.cpy().lerp(Color.white, 0.5f);
                                lightningColor = lightColor = hitColor = trailColor = backColor = WHPal.BossColor;
                                shootEffect = shootBigColor;
                                smokeEffect = WHFx.hitCircle(20, hitColor, Color.lightGray, 2, 25, 5f);

                                trailInterval = 3;
                                trailEffect = disperseTrail;

                                hitEffect = despawnEffect = new MultiEffect(
                                        WHFx.hitPoly(30, hitColor, hitColor, 2, 30, 4, 6, 45),
                                        WHFx.generalExplosion(15, hitColor, splashDamageRadius, 2, false)
                                );

                                homingDelay = 15;
                                homingPower = 0.004f;
                                homingRange = 32f;

                            }
                        };
                    }
                };

                Weapon weapon3 = new Weapon(name(name + "-weapon-3")) {
                    {
                        reload = 45;
                        xRand = 1;
                        rotate = false;
                        inaccuracy = 2;
                        shootSound = WHSounds.laser5;
                        velocityRnd = 0.1f;

                        bullet = new DirectedLightningBulletType() {
                            {
                                length = 400;
                                blockArmorMultiplier = 0.5f;
                                buildingDamageMultiplier = 0.75f;
                                damage = 100;
                                width = 8;

                                lightningColor = lightColor = hitColor = trailColor = WHPal.BossColor;
                                shootEffect = WHFx.shootLine(30, 30);

                                hitEffect = despawnEffect = new MultiEffect(
                                        WHFx.hitPoly(30, hitColor, hitColor, 2, 30, 4, 6, 45),
                                        WHFx.generalExplosion(15, hitColor, splashDamageRadius, 2, false)
                                );
                            }
                        };
                    }
                };

                Weapon weapon2 = new Weapon(name(name + "-weapon-2")) {
                    {
                        shootY = 0f;
                        shootX = 0;
                        parentizeEffects = true;
                        continuous = true;
                        alternate = false;
                        reload = 180;
                        mirror = true;
                        shootSound = shootSap;
                        rotate = true;
                        rotationLimit = 30f;
                        recoil = 0;
                        range = 350;

                        bullet = new PointLaserBeamBulletType(100) {{
                            lifetime = 140;
                            length = 240;
                            blockArmorMultiplier = armorMultiplier = 0.5f;
                            Color c = hitColor = WHPal.BossColor;
                            colors = new Color[]{c.cpy(), c.cpy().a(0.2f), c.cpy().a(0.45f), c.cpy().a(0.8f), Color.white};
                            splashDamage = damage;
                            splashDamageRadius = 36;
                            damageInterval = 6;
                            fadeTime = 24f;
                            extensionSpeed = 1.2f;
                            beamEffect = WHFx.square(30, hitColor, 3, 15, 5);
                            hitEffect = WHFx.hitSpark(30, hitColor, 4, splashDamageRadius, 1, 7f);
                        }};
                    }
                };

                weapons.addAll(
                        copyAndMove(weapon1, -70 / 4f, 0),
                        copyAndMove(weapon2, -60 / 4f, 0),
                        copyAndMove(weapon3, -50 / 4f, 0));
            }
        };


        airA7 = new SuperHeavyUnitType("airA7") {
            {
                constructor = UnitTypes.eclipse.constructor;

                flying = true;
                speed = 0.85f;
                rotateSpeed = 0.5f;
                hitSize = 75;
                health = 190 * 1000;
                armor = 70;

                engineOffset = 310 / 4f;
                engineSize = 14;
                lowAltitude = true;

                outlineRadius = 3;
                outlineColor = WHPal.Outline;

                for (int a = 0; a < 10; a++) {
                    AncientEngine.addEngine(this, -193 / 4f - a * 3 / 4f, -27 / 4f, 0, 2, true);
                    AncientEngine.addEngine(this, -263 / 4f - a * 3 / 4f, -243 / 4f, 0, 2, true);
                }

                Weapon air7Laser1 = new Weapon(name("energy-cannon")) {
                    {
                        rotate = true;
                        rotateSpeed = 1f;
                        reload = 240;
                        shootY = 30 / 4f;
                        shootSound = beamMeltdown;
                        alternate = true;

                        continuous = true;
                        bullet = new LightingContinuousLaserBullet(2800 / 10f) {
                            {

                                damageInterval = 6f;
                                pierceCap = 4;
                                hitColor = lightColor = WHPal.ShootOrange.cpy();

                                lifetime = 180;
                                length = 400;

                                width = 6;

                                colors = new Color[]{hitColor.cpy().a(0.4f), hitColor.cpy().a(0.6f), hitColor.cpy().a(0.8f), Pal.coalBlack};

                                smokeEffect = Fx.shootSmallSmoke;
                                despawnEffect = hitEffect = Fx.hitMeltdown;
                            }

                            @Override
                            public void hitEntity(Bullet b, Hitboxc entity, float health) {
                                super.hitEntity(b, entity, health);
                                if (entity instanceof Unit u && u.hitSize > 75) {
                                    u.damagePierce(damage);
                                }
                            }
                        };
                    }
                };

                Weapon air7MainWeapon = new Weapon(name("air7-main")) {

                    @Override
                    public void draw(Unit unit, WeaponMount mount) {
                        float z = Draw.z();

                        Tmp.v1.trns(unit.rotation, y);
                        float f = 1 - mount.reload / reload;
                        float rad = 12f;

                        float f1 = Mathf.curve(f, 0.4f, 1f);
                        Draw.z(Layer.bullet);
                        Drawn.wireTorus(unit.x + Tmp.v1.x, unit.y + Tmp.v1.y, 75 * f1, 50, Time.time, 2, heatColor);
                        Draw.color(heatColor);

                        Tmp.v6.set(mount.aimX, mount.aimY).sub(unit);
                        Tmp.v2.set(mount.aimX, mount.aimY).sub(unit).nor().scl(Math.min(Tmp.v6.len(), range())).add(unit);

                        Lines.stroke((1.5f + Mathf.absin(Time.time + 4, 8f, 1.5f)) * f1, heatColor);
                        Lines.square(Tmp.v2.x, Tmp.v2.y, 4 + Mathf.absin(8f, 4f), 45);

                        rand.setSeed(unit.id);
                        for (int i = 1; i < 3; i++) {
                            float a = rand.random(0, 90);
                            float radius = rad + (i / 2f) * rad;
                            float r = (Time.time % 360f) / i;
                            arc(Tmp.v2.x, Tmp.v2.y, radius * f, 0.1f + i / 15f, r + a);
                            arc(Tmp.v2.x, Tmp.v2.y, radius * f, 0.1f + i / 15f, r + a - 180);
                        }


                        for (int i : Mathf.signs) {
                            for (int j : Mathf.signs) {
                                WHFill.tri(unit.x + Tmp.v1.x, unit.y + Tmp.v1.y, f1 * rad / 3f + Mathf.num(j > 0) * 2f * (f1 + 1) / 2, (rad * 3f + Mathf.num(j > 0) * 20f) * f1, j * Time.time + 90 * i);
                            }
                        }

                        Lines.stroke(rad / 2.5f * mount.heat, heatColor);
                        WHLines.circle(unit.x + Tmp.v1.x, unit.y + Tmp.v1.y, rad * 2 * (1 - mount.heat));

                        Draw.color(heatColor);
                        Fill.circle(unit.x + Tmp.v1.x, unit.y + Tmp.v1.y, f * rad);
                        Lines.stroke(f * 1.5f);
                        Drawn.circlePercentFlip(unit.x + Tmp.v1.x, unit.y + Tmp.v1.y, f * rad + 5, Time.time, 20f);
                        Draw.color(Color.white);
                        Fill.circle(unit.x + Tmp.v1.x, unit.y + Tmp.v1.y, f * rad * 0.7f);

                        Draw.z(z);
                    }

                    public Effect ellipseHalo = new Effect(60, e -> {
                        Draw.color(heatColor);
                        rand.setSeed(e.id);
                        Draw.z(Layer.bullet + 0.001f);
                        Lines.stroke(e.fout(Interp.smooth) * 5f);
                        float random1 = rand.random(0.2f, 1) * e.fin(Interp.pow2Out);
                        float random2 = rand.random(360);
                        Lines.ellipse(e.x, e.y, 150, 0.2f * random1, 0.6f * random1, random2);
                    }).followParent(true);

                    @Override
                    public void update(Unit unit, WeaponMount mount) {
                        super.update(unit, mount);
                        Tmp.v1.trns(unit.rotation, y);
                        if (Mathf.chanceDelta(0.03f) && mount.reload <= 0.01f) {
                            ellipseHalo.at(unit.x + Tmp.v1.x, unit.y + Tmp.v1.y, mount.rotation, unit);
                        }
                    }

                    @Override
                    protected void shoot(Unit unit, WeaponMount mount, float shootX, float shootY, float rotation) {
                        shootSound.at(shootX, shootY, Mathf.random(soundPitchMin, soundPitchMax));

                        BulletType ammo = bullet;
                        float lifeScl = ammo.scaleLife ? Mathf.clamp(Mathf.dst(shootX, shootY, mount.aimX, mount.aimY) / ammo.range) : 1f;

                        Tmp.v6.set(mount.aimX, mount.aimY).sub(unit);
                        Tmp.v1.set(mount.aimX, mount.aimY).sub(unit).nor().scl(Math.min(Tmp.v6.len(), range())).add(unit);

                        Bullet b = bullet.create(unit, unit.team, Tmp.v1.x, Tmp.v1.y, 0);
                        b.vel.setZero();
                        b.set(Tmp.v1);
                        unit.apply(shootStatus, shootStatusDuration);

                        if (Vars.headless) return;
                        Vec2 vec2 = new Vec2().trns(unit.rotation, y).add(unit);

                        for (int i = 0; i < 5; i++) {
                            Time.run(i * 6f, () -> {
                                PositionLightning.createEffect(vec2, b, heatColor, 3, 2.5f);
                                WHFx.chainLightningFade.at(vec2.x, vec2.y, Mathf.random(8, 14), heatColor, b);
                            });
                        }

                        ammo.shootEffect.at(shootX, shootY, rotation);
                        ammo.smokeEffect.at(shootX, shootY, rotation);
                    }

                    {
                        y = 0;
                        x = 0;
                        shootY = 0;
                        shoot = new ShootPattern();
                        reload = 1500;
                        rotate = true;
                        top = false;
                        mirror = alternate = predictTarget = false;
                        heatColor = WHPal.ShootOrange;
                        shootSound = shootForeshadow;

                        float r = range = 360;

                        bullet = new EffectBulletType(360) {

                            @Override
                            protected float calculateRange() {
                                return r;
                            }

                            @Override
                            public void despawned(Bullet b) {
                                super.despawned(b);

                                Vec2 vec = new Vec2().set(b);

                                float damageMulti = b.damageMultiplier();
                                Team team = b.team;
                                for (int i = 0; i < 18; i++) {
                                    int finalI = i;
                                    Time.run(i * (despawnEffect.lifetime - 120) / 15, () -> {
                                        Damage.damage(team, vec.x, vec.y, (splashDamageRadius / 15) * finalI, splashDamage * damageMulti, finalI < 10);
                                    });
                                }

                                WHUnits.nearby(team, vec.x, vec.y, splashDamageRadius, u -> {
                                    u.heal(Math.max((1 - u.healthf()) / 7 * u.maxHealth(), 1500));
                                    u.apply(WHStatusEffects.powerEnhance1, 300f);
                                });

                                WHUnits.nearbyEnemies(team, vec.x, vec.y, splashDamageRadius, u -> {
                                    u.apply(StatusEffects.melting, 300f);
                                    u.apply(WHStatusEffects.powerReduce2, 600f);
                                });

                                float rad = 120;
                                float spacing = 2.5f;

                                for (int k = 0; k < (despawnEffect.lifetime - WHFx.chainLightningFadeReversed.lifetime) / spacing; k++) {
                                    Time.run(k * spacing, () -> {
                                        for (int j : Mathf.signs) {
                                            Vec2 v = Tmp.v6.rnd(rad * 2 + Mathf.random(rad * 4)).add(vec);
                                            Drawn.randFadeLightningEffect(vec.x, vec.y, rad + Mathf.random(rad * 2), 12, hitColor, j
                                                    > 0);
                                            /* (j > 0 ? WHFx.chainLightningFade : WHFx.chainLightningFadeReversed).at(v.x, v.y, 12f, hitColor, vec);*/
                                        }
                                    });
                                }
                            }

                            final Effect surroundEffect1 = new Effect(90, 500, e -> {
                                Draw.color(e.color);
                                rand.setSeed(e.id);
                                float s = rand.random(1f) > 0.5f ? 1 : -1;
                                float rand1 = rand.random(1f);
                                float rand2 = rand.random(90f, 360f);
                                float range = 250;
                                float cur = Mathf.curve(e.fin(), 0, rand.random(0.2f, 0.3f));
                                Draw.z(Layer.effect);
                                Angles.randLenVectors(e.id, 1, rand1 * cur * range,
                                        rand2 * e.fin() * s, range, rand1 * range / 32f, (x, y) -> {
                                            Fill.circle(e.x + x, e.y + y, e.fout(Interp.pow3Out) * 6 * cur);
                                        });
                            });


                            final Effect surroundEffect2 = new Effect(90, 500, e -> {
                                if (!(e.data instanceof Float data)) return;
                                rand.setSeed(e.id);
                                float rand1 = rand.random(0.5f, 1);
                                float rand2 = rand.random(-1, 1);
                                float range = 250;
                                float cur = Mathf.curve(e.fin(), 0, 0.15f);
                                Draw.z(Layer.effect);
                                Tmp.v1.trns(e.rotation + 15 * e.fout(Interp.pow2Out) + 30 * e.fout(Interp.smooth) + 5 * rand2 * e.fout(Interp.smooth), data * range * rand1 * e.fout(Interp.pow2Out));
                                float x = Tmp.v1.x, y = Tmp.v1.y;
                                Draw.color(e.color);
                                Fill.circle(e.x + x, e.y + y, e.fout(Interp.pow3Out) * 5 * cur * rand1);
                                Draw.color(Pal.coalBlack);
                                Fill.circle(e.x + x, e.y + y, e.fout(Interp.pow3Out) * 2.5f * cur * rand1);
                                Draw.z(Layer.bullet - 0.01f);
                                Draw.color(Pal.coalBlack);
                                Fill.circle(e.x + x, e.y + y, e.fout(Interp.pow3Out) * 3 * cur * rand1);

                            });

                            final Effect surroundEffect3 = new TrailEffect(60, 500, WHPal.ShootOrange, WHPal.ShootOrange, 1, 15, 2)
                                    .trailUpdater((e, trail, x, y, w, len, index) -> {
                                        rand.setSeed(e.id);
                                        float range = 300;
                                        float rand1 = rand.random(0.5f, 1f);
                                        float cur = Mathf.curve(e.fin(), 0, 0.15f);
                                        Draw.z(Layer.effect);
                                        Angles.randLenVectors(e.id, 1, range * rand1 * e.fout(), (x1, y1) -> {
                                            trail.length = (int) (cur * len);
                                            trail.update(x1 + x, y1 + y, e.fout(), w * e.fout());
                                        });
                                    });

                            final Effect surroundEffect4 = new TrailEffect(60, 500, WHPal.ShootOrange, WHPal.ShootOrange, 1, 10, 2.5f)
                                    .trailUpdater((e, trail, x, y, w, len, index) -> {
                                        rand.setSeed(e.id);
                                        float range = 300;
                                        float rand1 = rand.random(0.5f, 1f);
                                        float rand2 = rand.random(90f, 360f);
                                        float cur = Mathf.curve(e.fin(), 0, 0.15f);
                                        Draw.z(Layer.effect);
                                        Angles.randLenVectors(e.id, 1, range * rand1 * e.fout(), rand2 * e.fout(), 360, (x1, y1) -> {
                                            trail.length = (int) (cur * len);
                                            trail.update(x1 + x, y1 + y, e.fout(), w * e.fout());
                                        });
                                    });

                            final Effect surroundEffect5 = new TrailEffect(120, 500, WHPal.ShootOrange, WHPal.ShootOrange, 1, 12, 3)
                                    .trailUpdater((e, trail, x, y, w, len, index) -> {
                                        rand.setSeed(e.id);
                                        float random = rand.random(0f, 0.5f);
                                        float range = 300;
                                        float cur = Mathf.curve(e.fin(), 0, 0.15f);
                                        float
                                                dx = WHUtils.dx(x, range * e.fout(Interp.pow2In) + random * range, e.time * 2f * rand.random(0.3f, 1.5f) + random * 360),
                                                dy = WHUtils.dy(y, range * e.fout(Interp.pow2In) + random * range, e.time * 2f * rand.random(0.3f, 1.5f) + random * 360);
                                        Draw.z(Layer.effect);
                                        trail.length = (int) (cur * len);
                                        trail.update(dx, dy, e.fout(), w * e.fout());
                                    });

                            @Override
                            public void update(Bullet b) {
                                updateBulletInterval(b);
                                float rad = 110;

                                Effect.shake(8 * b.fin(), 6, b);

                                if (b.timer(1, 6 + 10 * b.fout(Interp.pow2Out))) {
                                    SeqF<Teamc> entites = new SeqF<>();

                                    WHUnits.nearbyEnemies(b.team, b.x, b.y, rad * 2.5f * (1 + b.fin()) / 2, entites::add);

                                    Units.nearbyBuildings(b.x, b.y, rad * 2.5f * (1 + b.fin()) / 2, e -> {
                                        if (e.team != b.team) entites.add(e);
                                    });

                                    entites.selectRandom(10);

                                    for (Teamc e : entites) {
                                        PositionLightning.create(b, b.team, b, e, lightningColor, false, lightningDamage,
                                                5 + Mathf.random(5), PositionLightning.WIDTH, 1, p -> {
                                                    WHFx.lightningHitSmall.at(p.getX(), p.getY(), 0, lightningColor);
                                                });
                                    }
                                }

                                Vec2 vec = new Vec2().set(b);
                                Team team = b.team;
                                float damageMulti = b.damageMultiplier();
                                if (b.timer(2, b.lifetime / 10)) {
                                    Damage.damage(team, vec.x, vec.y, splashDamageRadius * (0.1f + 0.5f * b.fin(Interp.pow2Out)), splashDamage * damageMulti, true);
                                }

                                if (b.lifetime() - b.time() > WHFx.chainLightningFadeReversed.lifetime)
                                    for (int i = 0; i < 2; i++) {
                                        if (Mathf.chanceDelta(0.2 * Mathf.curve(b.fin(), 0, 0.8f))) {
                                            for (int j : Mathf.signs) {
                                                shootArc.at(b.x, b.y, 1f, 0.3f);
                                                Vec2 v = Tmp.v6.rnd(rad / 2 + Mathf.random(rad * 2) * (1 + Mathf.curve(b.fin(), 0, 0.9f)) / 1.5f).add(b);
                                                (j > 0 ? WHFx.chainLightningFade : WHFx.chainLightningFadeReversed).at(v.x, v.y, 12f, hitColor, b);
                                            }
                                        }
                                    }

                                if (b.fin() > 0.03f && Mathf.chanceDelta(b.fin() * 0.3f + 0.2 + 0.2 * Mathf.curve(b.fin(), 0.2f, 0.5f))) {
                                    surroundEffect1.at(b.x, b.y, hitColor);
                                }

                                if (Mathf.chanceDelta(b.fin() * 0.15f + 0.2)) {
                                    for (int i = 0; i < 4; i++) {
                                        float angle = i * 90;
                                        surroundEffect2.at(b.x, b.y, angle, hitColor, Mathf.curve(b.fout(), 0, 0.15f));
                                    }
                                }

                                if (Mathf.chanceDelta(b.fin() * 0.2f + 0.1f + 0.25f * Mathf.curve(b.fin(), 0.5f, 1f))) {
                                    surroundEffect3.at(b.x, b.y, hitColor);
                                }

                                if (b.fin() > 0.03f && Mathf.chanceDelta(b.fout() * 0.25f + 0.15f)) {
                                    surroundEffect4.at(b.x, b.y, hitColor);
                                }

                                if (Mathf.chanceDelta(b.fin() * 0.1f + 0.02f + 0.3f * Mathf.curve(b.fin(), 0.5f, 1f))
                                        && b.lifetime() - b.time() > surroundEffect5.lifetime) {
                                    surroundEffect5.at(b.x, b.y, hitColor);
                                }

                                if (b.fin() > 0.7 && b.timer.get(3, b.lifetime * 0.12f)) {
                                    Effect.shake(8, 15, b);
                                    WHFx.lineCircleIn(20, hitColor, 400, 5).at(b.x, b.y, hitColor);
                                }

                                if (Mathf.chanceDelta(0.05f) && b.fin() < 0.8f) {
                                    WHFx.tentacleCorona(120, 36, 18, 1, 0.2f, null, null)
                                            .layer(WHFx.EFFECT_BOTTOM - 0.01f).at(b.x, b.y, Mathf.random(360), hitColor, b);
                                }

                                float fin = Mathf.curve(b.fin(), 0, 0.3f);
                                float f = fin * Mathf.curve(b.fout(), 0, 0.05f) * 3 * rad;

                                if (b.data instanceof Trail[] trail) {
                                    for (int i = 0; i < 2; i++) {
                                        if (trail[i] != null) {
                                            float angle = i * 180 + b.time * 4;
                                            float tx = WHUtils.dx(b.x, f, angle);
                                            float ty = WHUtils.dy(b.y, f, angle);
                                            trail[i].update(tx, ty);
                                        }
                                    }
                                }
                            }

                            @Override
                            public void init(Bullet b) {
                                super.init(b);
                                Trail[] trails = new TrailF[2];
                                b.data = trails;
                                for (int i = 0; i < 2; i++) {
                                    if (trails[i] == null) {
                                        trails[i] = new TrailF(16);
                                    }
                                }
                            }

                            @Override
                            public void draw(Bullet b) {
                                float fin = Mathf.curve(b.fin(), 0, 0.02f);
                                float f = fin * Mathf.curve(b.fout(), 0f, 0.1f);
                                float rad = 110;

                                float z = Draw.z();

                                float circleF = (b.fout(Interp.pow2In) + 1) / 2;

                                Draw.color(hitColor);
                                Lines.stroke(rad / 20 * b.fin());
                                WHLines.circle(b.x, b.y, rad * b.fout(Interp.pow3In));
                                /* WHLines.circle(b.x, b.y, b.fin(Interp.circleOut) * rad * 3f * Mathf.curve(b.fout(), 0, 0.05f));*/

                                if (b.data instanceof Trail[] trail) {
                                    for (int i = 0; i < 2; i++) {
                                        if (trail[i] != null) {
                                            trail[i].draw(hitColor, rad / 20 * b.fin());
                                            trail[i].drawCap(hitColor, rad / 20 * b.fin());
                                        }
                                    }
                                }

                                Rand rand = WHUtils.rand;
                                rand.setSeed(b.id);
                                Draw.color(hitColor);

                                for (int i = 0; i < (int) (rad / 5); i++) {
                                    Tmp.v1.trns(rand.random(360f) + rand.range(1f) * rad / 5 * b.fin(Interp.pow2Out), rad / 2.05f * circleF + rand.random(rad * (1 + b.fin(Interp.circleOut)) / 1.8f));
                                    float angle = Tmp.v1.angle();
                                    WHFill.tri(b.x + Tmp.v1.x, b.y + Tmp.v1.y, (b.fin() + 1) / 2 * 28 + rand.random(0, 8), rad / 16 * (b.fin(Interp.exp5In) + 0.25f), angle);
                                    WHFill.tri(b.x + Tmp.v1.x, b.y + Tmp.v1.y, (b.fin() + 1) / 2 * 12 + rand.random(0, 2), rad / 12 * (b.fin(Interp.exp5In) + 0.5f) / 1.2f, angle - 180);
                                }

                                Angles.randLenVectors(b.id + 1, (int) (rad / 4), rad / 4 * circleF, rad * (1 + b.fin(Interp.pow3Out)) / 3, (x, y) -> {
                                    float angle = Mathf.angle(x, y);
                                    WHFill.tri(b.x + x, b.y + y, rad / 8 * (1 + b.fout()) / 2.2f, (b.fout() * 3 + 1) / 3 * 25 + rand.random(4, 12) * (b.fout(Interp.circleOut) + 1) / 2, angle);
                                    WHFill.tri(b.x + x, b.y + y, rad / 8 * (1 + b.fout()) / 2.2f, (b.fout() * 3 + 1) / 3 * 9 + rand.random(0, 2) * (b.fin() + 1) / 2, angle - 180);
                                });

                                Drawf.light(b.x, b.y, rad * f * (b.fin() + 1) * 2, Draw.getColor(), 0.7f);

                                Draw.z(Layer.effect + 0.001f);
                                Draw.color(hitColor);
                                Fill.circle(b.x, b.y, rad * fin * circleF / 2f);
                                Draw.color(Pal.coalBlack);
                                Fill.circle(b.x, b.y, rad * fin * circleF * 0.75f / 2f);
                                Draw.z(Layer.bullet - 0.1f);
                                Draw.color(Pal.coalBlack);
                                Fill.circle(b.x, b.y, rad * fin * circleF * 0.8f / 2f);
                                Draw.z(z);
                            }

                            {
                                hittable = false;
                                collides = false;
                                collidesTiles = collidesAir = collidesGround = true;
                                speed = 0;

                                despawnHit = true;
                                keepVelocity = false;

                                splashDamageRadius = 345;
                                splashDamage = 400;

                                lightningDamage = 200;
                                lightning = 10;
                                lightningLength = 20;
                                lightningLengthRand = 20;

                                hitShake = despawnShake = 40f;
                                drawSize = clipSize = 800f;
                                hitColor = lightColor = trailColor = lightningColor = WHPal.ShootOrange;

                                fragBullets = 15;
                                fragBullet = WHBulletsOther.Air7MainWeaponFrag;
                                hitSound = explosionReactor;
                                hitSoundVolume = 4f;

                                fragLifeMax = 1.1f;
                                fragLifeMin = 0.7f;
                                fragVelocityMax = 1.2f;
                                fragVelocityMin = 0.4f;

                                bulletInterval = 15;
                                intervalBullets = 3;
                                intervalDelay = 100;
                                intervalBullet = new LightningBulletType() {{
                                    damage = 70;
                                    collidesAir = true;
                                    ammoMultiplier = 1f;
                                    lightningColor = WHPal.ShootOrange;
                                    lightningLength = 30;
                                    lightningLengthRand = 15;
                                }};

                                status = WHStatusEffects.melta;
                                statusDuration = 300f;

                                shootEffect = none;

                                hitEffect = WHFx.trailHitSpark(220, hitColor, 100, splashDamageRadius, 3, 20);
                                despawnEffect = air7Explode;
                                hitSound = WHSounds.hugeBlast;
                            }
                        };
                    }
                };

             /*   weapons.add(new Weapon(name("small-cannon")) {
                                {
                                    x = 124 / 4f;
                                    y = 108 / 4f;

                                    shootY = 64 / 4f;
                                    reload = 40;
                                    rotate = true;
                                    mirror = true;
                                    rotateSpeed = 1.5F;
                                    shootSound = shootMissile;
                                    recoil = 2.0F;
                                    shoot = new ShootAlternate() {
                                        {
                                            spread = 30 / 4f;
                                            shots = 2;
                                            shotDelay = 10;
                                            firstShotDelay = 15f;
                                        }
                                    };

                                    parentizeEffects = true;

                                    bullet = new LightingLaserBulletType(250) {{
                                        recoil = 0.15f;
                                        Color color = hitColor = lightningColor = WHPal.ShootOrange.cpy();
                                        chargeEffect = WHFx.genericCharge(shoot.firstShotDelay, hitColor, 5, 30).followParent(true);
                                        lifetime = 30;
                                        length = 350;
                                        width = 30;
                                        pierceCap = 5;
                                        sideAngle = 90;
                                        sideLength = 15;
                                        colors = new Color[]{color.a(0.4f), color.a(0.7f), color, Color.white};
                                    }};
                                }

                                @Override
                                protected void shoot(Unit unit, WeaponMount mount, float shootX, float shootY, float rotation) {
                                    unit.apply(shootStatus, shootStatusDuration);

                                    if (shoot.firstShotDelay > 0) {
                                        mount.charging = true;
                                        shoot.shoot(mount.barrelCounter, (xOffset, yOffset, angle, delay, mover) -> {
                                            if (delay > 0f) {
                                                Time.run(delay-shoot.firstShotDelay, () -> {
                                                    Tmp.v1.trns(rotation - 90f, xOffset, yOffset);
                                                    float fx = shootX + Tmp.v1.x;
                                                    float fy = shootY + Tmp.v1.y;
                                                    bullet.chargeEffect.at(fx, fy, rotation, unit);
                                                    chargeSound.at(fx, fy, Mathf.random(soundPitchMin, soundPitchMax));
                                                });
                                            }
                                        } ,() -> mount.barrelCounter++);
                                    }

                                    shoot.shoot(mount.barrelCounter, (xOffset, yOffset, angle, delay, mover) -> {
                                        //this is incremented immediately, as it is used for total bullet creation amount detection
                                        mount.totalShots++;
                                        int barrel = mount.barrelCounter;
                                        if (delay > 0f) {
                                            Time.run(delay, () -> {
                                                //hack: make sure the barrel is the same as what it was when the bullet was queued to fire
                                                int prev = mount.barrelCounter;
                                                mount.barrelCounter = barrel;
                                                bullet(unit, mount, xOffset, yOffset, angle, mover);
                                                mount.barrelCounter = prev;
                                            });
                                        } else {
                                            bullet(unit, mount, xOffset, yOffset, angle, mover);
                                        }
                                    }, () -> mount.barrelCounter++);
                                }
                            }
                );*/

                weapons.add(new LaserPointDefenseWeapon(name("gun-mount-2")) {
                    {
                        x = 122 / 4f;
                        y = 230 / 4f;
                        shootY = 24 / 4f;
                        shootX = 0;
                        damage = 18f;
                        mirror = true;
                        bullet = new BulletType() {{
                            range = 300;
                        }};
                    }
                });

                weapons.add(new Weapon(name("tankAG-weapon1")) {
                    {
                        x = 0 / 4f;
                        y = -156 / 4f;
                        reload = 240;
                        shootSound = shootAfflict;
                        velocityRnd = 0.12f;
                        mirror = false;
                        rotate = true;
                        rotateSpeed = 0.8f;
                        recoil = 2.0f;
                        shootY = 20 / 4f;
                        bullet = new LightningLinkerBulletType(5, 400) {{
                            size = width = height = 18;
                            scaleLife = false;
                            collides = true;
                            drag = 0.01f;
                            lifetime = 160.13f;//400
                            keepVelocity = false;
                            frontColor = WHPal.ShootOrangeLight;
                            lightningColor = lightColor = hitColor = trailColor = backColor = WHPal.ShootOrange;
                            linkLightingDamage = 150;
                            lightning = 4;
                            lightningLength = 10;
                            lightningLengthRand = 12;
                            lightningDamage = 50;

                            hittable = false;

                            maxHit = 20;
                            linkRange = 200;
                            effectLightningChance = 0.07f;
                            randomGenerateRange = 100;
                            effectLightningLengthRand = 100;
                            effectLightningLength = 80;
                            trailEffect = WHFx.hitPoly(20, hitColor, hitColor, 3, 15, 5, 8, 45);
                            trailChance = 0.4f;
                            trailInterval = 2.5f;

                            splashDamage = damage * 0.75f;
                            splashDamageRadius = 100;

                            shootEffect = new MultiEffect(
                                    WHFx.linePolyOut(30, hitColor, 4, 2, 6, 0),
                                    linePolyOut(15, hitColor, 4, 2, 6, 0).startDelay(15f)
                            );

                            hitEffect = despawnEffect = new MultiEffect(
                                    WHFx.instRotation(60, hitColor, splashDamageRadius + 20, 45, false),
                                    WHFx.trailCircleHitSpark(60, hitColor, 12, splashDamageRadius, 1.5f, 10f),
                                    WHFx.hitPoly(60, hitColor, hitColor, 10, splashDamageRadius, 5, 6, 45),
                                    WHFx.generalExplosion(60, hitColor, splashDamageRadius, 6, false),
                                    WHFx.circleOut(60, hitColor, splashDamageRadius)
                            );

                            fragBullets = 3;
                            fragLifeMax = 0.7f;
                            fragLifeMin = 0.3f;
                            fragVelocityMax = 0.5f;

                            fragBullet = WHBulletsOther.Air7MainWeaponFrag;

                        }};
                    }
                });

                weapons.add(new Weapon(name("missile-launcher")) {
                    {
                        x = 184 / 4f;
                        y = 64 / 4f;
                        reload = 90;
                        rotate = false;
                        baseRotation = -60;
                        layerOffset = -0.01f;
                        shootSound = WHSounds.launch;
                        inaccuracy = 6;
                        alternate = false;
                        shoot = new ShootAlternate() {{
                            barrels = 3;
                            spread = 17 / 4f;
                            shots = 6;
                            shotDelay = 5f;
                        }};
                        bullet = new CritMissileBulletType(8, 100, name("large-missile")) {
                            {
                                pierceArmor = true;
                                width = 20;
                                height = width * 2;
                                shrinkX = shrinkY = 0f;

                                shootCone = 180f;

                                lengthOffset = width - 2;
                                flameWidth = 2.5f;
                                flameLength = 15f;

                                lightningColor = hitColor = trailColor = WHPal.ShootOrange;

                                Color c = WHPal.ShootOrange.cpy().lerp(Color.orange, 0.25f);
                                colors = new Color[]{c.a(0.55f), c.a(0.7f), c.a(0.8f), c, Color.white};

                                lifetime = 400 / speed;
                                trailLength = 10;
                                trailWidth = 1.5f;
                                statusDuration = 60;
                                status = WHStatusEffects.melta;
                                homingDelay = 15;
                                homingPower = 0.1f;
                                followAimSpeed = 6;

                                splashDamage = 150;
                                splashDamageRadius = 56;

                                despawnEffect = hitEffect = new MultiEffect(
                                        WHFx.generalExplosion(40, hitColor, splashDamageRadius, 8, false),
                                        WHFx.instHit(hitColor, true, 2, splashDamageRadius * 0.75f),
                                        WHFx.lineCircleOut(5, hitColor, splashDamageRadius, 5)
                                );
                                smokeEffect = hugeSmoke;
                                shootEffect = shootBigColor;
                                lightningDamage = 40;
                                lightning = 2;
                                lightningLength = 12;
                            }
                        };
                    }
                });

                weapons.addAll(
                        copyAndMove(air7Laser1, -207 / 4f, -167 / 4f),
                        copyAndMove(air7Laser1, -117 / 4f, -89 / 4f),
                        copyAndMove(laserW, 124 / 4f, 108 / 4f),
                        air7MainWeapon
                );
            }
        };

        airA6 = new WHUnitType("airA6") {
            {
                constructor = PayloadUnit::create;
                aiController = WHFlyingAI::new;

                circleTarget = true;
                circleTargetRadius = 150;
                omniMovement = false;

                speed = 1.7f;
                rotateSpeed = 0.3f;
                flying = true;
                lowAltitude = false;
                health = 90000;
                engineSize = -1f;
                hitSize = 80;
                armor = 32;
                itemCapacity = 0;
                engineLayer = Layer.effect - 0.001f;

                immunities.addAll(WHStatusEffects.melta, WHStatusEffects.rust, StatusEffects.melting, StatusEffects.burning, StatusEffects.muddy);

                payloadCapacity = (8 * 8) * tilePayload;

                targetFlags = new BlockFlag[]{BlockFlag.reactor, BlockFlag.turret, BlockFlag.core, null};
                outlineRadius = 3;
                outlineColor = WHPal.Outline;

                for (int i : Mathf.signs) {
                    engines.addAll(new WHUnitEngine(19 / 4f * i, -195 / 4f, 10, 40, 1.8f) {{
                                       line = true;
                                   }},
                            new WHUnitEngine(49 / 4f * i, -195 / 4f, 8, 32, 1.8f));
                }
                for (int a = 0; a < 10; a++) {
                    AncientEngine.addEngine(this, -122 / 4f - a * 3 / 4f, -131 / 4f, 0, 3, true);
                }

                abilities.add(new BoostAbility(1.7f, 180) {{
                    trailLength = 20;
                }});


                Weapon air6Laser = new Weapon(name("gun-mount")) {{
                    {
                        rotate = true;
                        rotateSpeed = 0.8f;
                        reload = 200;
                        layerOffset = -0.1f;
                        shootY = 24 / 4f;
                        shootSound = WHSounds.highIntensLaserLoop;
                        continuous = true;
                        bullet = new LaserBeamBulletType(120) {{

                            damageInterval = 6;
                            pierceCap = 3;

                            hitColor = lightColor = WHPal.ShootOrange.cpy();

                            lifetime = 80;
                            hitSize = 5;
                            length = 30;
                            extensionProportion = 9f;
                            moveInterp = Interp.pow3Out;
                            width = 12;
                            triCap = true;
                            moveSpeed = 0.015f;

                            colors = new Color[]{hitColor.cpy().a(0.4f), hitColor.cpy().a(0.6f), hitColor.cpy().a(0.8f), Color.white};

                            smokeEffect = Fx.shootSmallSmoke;
                            despawnEffect = hitEffect = Fx.hitMeltdown;
                        }};
                    }
                }};
                weapons.addAll(
                        new Weapon(name(name + "weapon-1")) {{
                            rotate = false;
                            x = 0;
                            reload = 240;
                            layerOffset = -0.1f;
                            shoot = new ShootBarrel() {{
                                shots = 10;
                                shotDelay = 120f / shots;
                                barrels = new float[]{
                                        0, 12, 0,
                                        40, -6, 0,
                                        -40, -6, 0
                                };
                            }};
                            minShootVelocity = 0.08f;
                            ignoreRotation = true;
                            shootCone = 60;
                            shootSound = Sounds.shootMissileSmall;
                            xRand = 6;
                            bullet = new CritBulletType(0.7f, 350, "missile-large") {{
                                maxRange = 80f;

                                drag = 0.03f;
                                lifetime = 100;

                                width = 24;
                                height = 32;
                                hitShake = 12;
                                hitSound = explosionArtillery;
                                frontColor = Color.white;
                                trailColor = hitColor = backColor = WHPal.ShootOrange;
                                trailLength = 10;
                                trailWidth = 5;
                                collides = false;
                                collidesAir = false;
                                scaledSplashDamage = true;

                                shrinkY = shrinkX = 0.8f;

                                status = WHStatusEffects.melta;
                                statusDuration = 300;
                                incendAmount = 3;
                                incendSpread = 86;
                                incendChance = 0.25f;

                                splashDamage = damage;
                                splashDamageRadius = 65;
                                buildingDamageMultiplier = 1.4f;
                                shootEffect = smokeEffect = Fx.none;

                                despawnEffect = hitEffect = new MultiEffect(
                                        WHFx.generalExplosion(30, hitColor, splashDamageRadius, 10, true),
                                        WHFx.trailHitSpark(30, hitColor, 15, splashDamageRadius, 1.7f, 12f),
                                        WHFx.circleOut(30, hitColor, splashDamageRadius),
                                        WHFx.crossBlastArrow45(30, hitColor, hitColor, 8, 35, splashDamageRadius * 0.5f, splashDamageRadius)
                                );
                                fragBullets = 5;
                                fragLifeMin = 0.1f;
                                fragBullet = new BasicBulletType(3.5f, 80, "missile-large") {{
                                    drag = 0.02f;

                                    knockback = 0.8f;
                                    lifetime = 23f;
                                    width = height = 18f;
                                    collides = collidesTiles = false;
                                    splashDamageRadius = 32f;
                                    splashDamage = 80;
                                    backColor = trailColor = hitColor = WHPal.ShootOrange;
                                    frontColor = Color.white;
                                    smokeEffect = Fx.shootBigSmoke2;
                                    despawnShake = 7f;
                                    lightRadius = 30f;

                                    hitEffect = despawnEffect = new MultiEffect(
                                            WHFx.generalExplosion(13, hitColor, splashDamageRadius, 4, false)
                                    );

                                    trailLength = 20;
                                    trailWidth = 3.5f;
                                }};
                            }};
                        }},
                        copyAndMove(air6Laser, 61 / 4f, 45 / 4f)
                        /*   copyAndMoveAnd(air6Laser, 38 / 4f, 94 / 4f, b -> b.reload = 240f)*/
                );

                weapons.add(
                        new Weapon(name("machine-gun-3")) {{
                            y = -35 / 4f;
                            x = 118f / 4f;
                            reload = 90;
                            recoil = 2f;
                            shootSound = shootScepter;
                            inaccuracy = 4f;
                            velocityRnd = 0.15f;
                            xRand = 0.1f;
                            recoils = 3;

                            layerOffset = -0.013f;

                            shoot = new ShootAlternate() {{
                                shots = 10;
                                barrels = 3;
                                spread = 10 / 4f;
                                shotDelay = 6;
                                recoilTime = shotDelay;
                            }};
                            rotate = true;
                            rotateSpeed = 0.8f;

                            shootY = 90 / 4f;
                            shootX = 4.1f / 4f;


                            float x1 = -15f / 4f, x2 = -5 / 4f, x3 = 5f / 4f,
                                    move = 10f / 4f;

                            parts.addAll(
                    /*new RegionPart("-barrel"){{
                        layerOffset = -0.01f;
                        x = x1;
                        y = 52 / 4f;
                        heatProgress = progress = PartProgress.recoil;
                        heatColor = WHPal.thurmixRed;
                        moveX = move;
                        recoilIndex = 0;
                    }},
                    new RegionPart("-barrel"){{
                        layerOffset = -0.02f;
                        x = x2;
                        y = 52 / 4f;
                        heatProgress = progress = PartProgress.recoil;
                        heatColor = WHPal.thurmixRed;
                        moveX = move;
                        recoilIndex = 1;
                    }},
                    new RegionPart("-barrel"){{
                        layerOffset = -0.03f;
                        x = x3;
                        y = 52 / 4f;
                        heatProgress = progress = PartProgress.recoil;
                        heatColor = WHPal.thurmixRed;
                        moveX = -2 * move;
                        recoilIndex = 2;
                    }}*/
                                    new BarrelPart("-barrel") {{
                                        x = x2;
                                        y = 52 / 4f;
                                        heatColor = WHPal.thurmixRed;
                                        reloadProgress = heatProgress = progress = PartProgress.recoil;
                                    }}
                            );

                            bullet = new CritBulletType(7f, 90) {{
                                lifetime = 350 / speed;
                                keepVelocity = false;
                                splashDamage = 60;
                                splashDamageRadius = 4 * 8f;
                                width = 8;
                                height = width * 2.5f;
                                trailWidth = width / 3;
                                trailLength = 5;
                                frontColor = WHPal.ShootOrangeLight;
                                trailChance = 0.2f;

                                trailColor = hitColor = backColor = lightColor = lightningColor = WHPal.ShootOrange;
                                shootEffect = new MultiEffect(
                                        WHFx.shootLine(10, 20),
                                        Fx.shootBig);
                                smokeEffect = shootBigSmoke;
                                hitEffect = despawnEffect = new MultiEffect(
                                        WHFx.square(15, hitColor, 4, 30, 5),
                                        WHFx.generalExplosion(20, hitColor, 30, 8, false)
                                );
                            }};
                        }}
                );

            }
        };


        airA5 = new WHUnitType("airA5") {
            {
                constructor = UnitTypes.eclipse.constructor;

                flying = true;
                speed = 1.5f;
                rotateSpeed = 1;
                accel = 0.04f;
                drag = 0.04f;
                hitSize = 50;
                health = 30000;
                armor = 25;

                engineSize = -1f;
                lowAltitude = false;

                outlineRadius = 3;
                outlineColor = WHPal.Outline;

                for (int i : Mathf.signs) {
                    engines.add(new WHUnitEngine(24 / 4f * i, -120 / 4f, 5, 30, 1.5f) {{
                        line = true;
                    }});
                }
                for (int a = 0; a < 10; a++) {
                    AncientEngine.addEngine(this, -112 / 4f - a * 2 / 4f, -120 / 4f, 0, 2, true);
                }

                abilities.add(new BoostAbility(2, 60) {{
                    trailLength = 15;
                }});

                weapons.add(new Weapon(name(name + "-weapon-1")) {
                    {
                        x = 80 / 4f;
                        y = 24 / 4f;
                        reload = 150;
                        rotate = false;
                        inaccuracy = 1.2f;
                        shootSound = WHSounds.energyShoot;
                        shootCone = 20f;
                        bullet = new TrailFadeBulletType(5, 400, name("pierce")) {
                            {
                                splashDamageRadius = 56;
                                splashDamage = 180;
                                width = 15;
                                height = 35;
                                drag = -0.01f;
                                lifetime = 53f;//360
                                pierceCap = 3;
                                pierce = true;
                                pierceBuilding = true;
                                lightningDamage = 50;
                                lightning = 2;
                                lightningLength = 13;

                                hitBlinkTrail = false;
                                trailColor = lightColor = lightningColor = backColor = hitColor = WHPal.SkyBlue;

                                reflectable = false;
                                shrinkY = 0;
                                frontColor = WHPal.WHYellow2;
                                trailLength = 12;
                                trailWidth = 3f;

                                shootEffect = new MultiEffect(
                                        WHFx.lineCircleOut(20, WHPal.SkyBlue, 40, 2),
                                        WHFx.shootLineSmall(WHPal.SkyBlue));
                                smokeEffect = WHFx.hugeSmokeGray;

                                hitEffect = new MultiEffect(
                                        WHFx.generalExplosion(30, hitColor, splashDamageRadius, 5, false),
                                        WHFx.hitSpark(45, WHPal.SkyBlue, 14, 60, 1, 8),
                                        WHFx.hitPoly(30, hitColor, hitColor, 10, splashDamageRadius, 8, 6, 45)
                                );
                                despawnEffect = new MultiEffect(WHFx.blast(WHPal.SkyBlue, 50),
                                        WHFx.trailCircleHitSpark(60, hitColor, 18, splashDamageRadius * 1.4f, 1.8f, 10f),
                                        WHFx.airAsh(60, WHPal.SkyBlue, splashDamageRadius * 0.9f, splashDamageRadius * 0.1f, splashDamageRadius * 0.2f, 1.7f, 3),
                                        WHFx.instRotation(60, hitColor, splashDamageRadius, 45, false)
                                );
                            }

                            @Override
                            public void hit(Bullet b, float x, float y) {
                                super.hit(b, x, y);
                                PlasmaFire.createChance(b, 24, 0.01f);
                            }
                        };
                    }
                });

                weapons.add(new Weapon(name(name + "-weapon-2")) {
                    {
                        x = 48 / 4f;
                        y = 88 / 4f;
                        reload = 40;
                        xRand = 1;
                        rotate = false;
                        shoot.shots = 6;
                        shoot.shotDelay = 5;
                        inaccuracy = 5f;
                        shootSound = WHSounds.laser5;
                        velocityRnd = 0.07f;
                        shootCone = 20f;

                        bullet = new CritBulletType(8, 50, "circle") {
                            {
                                critChance = 0.01f;
                                drag = -0.008f;
                                width = height = 6;
                                speed = 5;
                                lifetime = 48;//300

                                splashDamageRadius = 55;
                                splashDamage = 50;
                                knockback = 0.3f;

                                lightning = 1;
                                lightningLength = 8;
                                lightningLengthRand = 8;
                                lightningDamage = 40;
                                shieldDamageMultiplier = 3;

                                reflectable = false;
                                trailLength = 5;
                                trailWidth = width / 2;
                                shrinkX = shrinkY = 0;

                                frontColor = WHPal.SkyBlueF;
                                lightningColor = lightColor = hitColor = trailColor = backColor = WHPal.SkyBlue;
                                shootEffect = shootBigColor;
                                smokeEffect = WHFx.hitCircle(20, hitColor, Color.lightGray, 6, 25, 5f);

                                trailInterval = 3;
                                trailEffect = WHFx.hitPoly(20, hitColor, hitColor, 2, 12, 4, 6, 45);

                                hitEffect = despawnEffect = new MultiEffect(
                                        WHFx.line45Explosion(hitColor, hitColor, splashDamageRadius * 0.7f),
                                        WHFx.hitPoly(30, hitColor, hitColor, 7, 30, 4, 6, 45),
                                        WHFx.generalExplosion(15, hitColor, splashDamageRadius, 6, false)
                                );

                                homingDelay = 15;
                                homingPower = 0.004f;
                                homingRange = 32f;

                            }
                        };
                    }
                });

                weapons.add(new Weapon(name(name + "-weapon-3")) {
                    {
                        x = 112 / 4f;
                        y = -40 / 4f;
                        layerOffset = -0.01f;
                        reload = 240;
                        shootSound = shootMissile;
                        shootCone = 20f;
                        velocityRnd = 0.12f;
                        range = 360;
                        bullet = new LightningLinkerBulletType(4.3f, 200) {{
                            size = width = height = 10;
                            scaleLife = true;
                            collides = false;
                            drag = 0.01f;
                            lifetime = 180.6f;//360
                            keepVelocity = true;
                            frontColor = WHPal.SkyBlueF;
                            lightningColor = lightColor = hitColor = trailColor = backColor = WHPal.SkyBlue;
                            linkLightingDamage = 110;
                            lightning = 3;
                            lightningLength = 6;
                            lightningLengthRand = 8;
                            lightningDamage = 75;

                            hittable = false;

                            linkRange = 120;
                            effectLightningChance = 0.03f;
                            randomGenerateRange = 60f;
                            effectLightningLengthRand = 70;
                            effectLightningLength = 60;
                            trailEffect = WHFx.hitPoly(20, hitColor, hitColor, 3, 15, 5, 8, 45);
                            trailChance = 0.23f;
                            trailInterval = 2.5f;

                            shootEffect = new MultiEffect(
                                    WHFx.linePolyOut(30, hitColor, 4, 2, 6, 0),
                                    linePolyOut(15, hitColor, 4, 2, 6, 0).startDelay(15f)
                            );

                            hitEffect = despawnEffect = new MultiEffect(
                                    WHFx.trailCircleHitSpark(30, hitColor, 12, 70, 1.5f, 10f),
                                    WHFx.hitPoly(30, hitColor, hitColor, 10, 64, 5, 6, 45),
                                    WHFx.generalExplosion(30, hitColor, 64, 6, false)
                            );

                            fragBullets = 5;
                            fragBullet = new CritBulletType(1.5f, 150, "circle") {{
                                width = height = 6;
                                shrinkX = shrinkY = 0f;
                                trailLength = 5;
                                trailWidth = 2;
                                drag = 0.008f;
                                lifetime = 50;
                                splashDamage = damage;
                                splashDamageRadius = 60;
                                frontColor = WHPal.SkyBlueF;
                                lightningColor = lightColor = hitColor = trailColor = backColor = WHPal.SkyBlue;

                                hitEffect = despawnEffect = new MultiEffect(
                                        WHFx.generalExplosion(10, hitColor, 25, 5, false),
                                        WHFx.line45Explosion(hitColor, hitColor, splashDamageRadius * 0.7f),
                                        WHFx.hitPoly(20, hitColor, hitColor, 5, splashDamageRadius, 4, 5, 45),
                                        WHFx.trailCircleHitSpark(20, hitColor, 12, splashDamageRadius, 1f, 6)
                                );
                            }};

                        }};
                    }
                });
            }
        };
        airA4 = new WHUnitType("airA4") {
            {
                lowAltitude = false;
                constructor = UnitTypes.flare.constructor;
                speed = 2f;
                accel = 0.04f;
                drag = 0.04f;
                rotateSpeed = 1;
                immunities.addAll(StatusEffects.electrified, StatusEffects.slow, WHStatusEffects.powerReduce1, WHStatusEffects.powerEnhance2);
                hitSize = 30;
                flying = true;
                health = 13000;
                armor = 20;
                itemCapacity = 0;
                outlineRadius = 3;
                outlineColor = WHPal.Outline;
                engines.addAll(
                        new UnitEngine(0, -95f / 4f, 5, 0),
                        new WHUnitEngine(0, -90 / 4f, 0, 30, 2) {{
                            line = true;
                        }},
                        new WHUnitEngine(62 / 4f, -60 / 4f, 0, 20, 2),
                        new WHUnitEngine(-62 / 4f, -60 / 4f, 0, 20, 2f)
                );
                engineLayer = Layer.effect - 0.001f;

                abilities.add(new BoostAbility(2, 60) {{
                    trailLength = 10;
                }});

                weapons.add(new Weapon(name(name + "-weapon-1")) {
                    {
                        x = 32 / 4f;
                        y = 48 / 4f;
                        reload = 40;
                        rotate = false;

                        inaccuracy = 1.2f;
                        soundPitchMin = 0.5f;
                        soundPitchMax = 0.7f;
                        shootSound = WHSounds.machineGunShoot;
                        layerOffset = -0.01f;
                        alternate = false;
                        shoot = new ShootPattern() {{
                            shots = 6;
                            shotDelay = 5;
                        }};
                        bullet = new BasicBulletType(8, 70) {
                            {
                                width = 8;
                                height = 20;
                                lifetime = 280 / speed;
                                shrinkY = 0;
                                frontColor = WHPal.ShootOrangeLight;
                                hitColor = trailColor = backColor = WHPal.ShootOrange;
                                trailLength = 4;
                                trailWidth = width / 2.8f;
                                pierceCap = 2;
                                armorMultiplier = 0.6f;
                                pierceBuilding = true;
                                shootEffect = WHFx.lineCircleOut(10, WHPal.ShootOrange, 5, 2);
                                smokeEffect = shootSmallSmoke;
                                despawnEffect = hitEffect = new MultiEffect(
                                        WHFx.square(15, WHPal.ShootOrangeLight, 4, 30, 4),
                                        WHFx.square(25, WHPal.ShootOrangeLight, 2, 15, 6));

                            }

                            @Override
                            public void hitEntity(Bullet b, Hitboxc entity, float health) {
                                super.hitEntity(b, entity, health);
                                if (entity instanceof Unit u) {
                                    u.damagePierce(damage / 3);
                                }
                            }
                        };
                    }
                });
                weapons.add(new Weapon(name(name + "-weapon-2")) {
                    {
                        x = -54 / 4f;
                        y = 32 / 4f;
                        reload = 70;
                        xRand = 1;
                        rotate = false;
                        shoot.shots = 4;
                        shoot.shotDelay = 6;
                        inaccuracy = 4;
                        shootSound = WHSounds.laser5;
                        velocityRnd = 0.1f;

                        bullet = new CritBulletType(8, 75, "circle") {
                            {
                                critChance = 0.01f;
                                makePlaFire = true;
                                plaFireChance = 0.05f;
                                drag = -0.008f;
                                width = height = 6;
                                speed = 5;
                                lifetime = 49.2f;//300

                                splashDamageRadius = 55;
                                splashDamage = 50;
                                knockback = 0.3f;

                                lightning = 2;
                                lightningLength = 8;
                                lightningLengthRand = 8;
                                lightningDamage = 35;

                                reflectable = false;
                                trailLength = 5;
                                trailWidth = width / 2;
                                shrinkX = shrinkY = 0;

                                frontColor = WHPal.SkyBlueF;
                                lightningColor = lightColor = hitColor = trailColor = backColor = WHPal.SkyBlue;
                                shootEffect = shootBigColor;
                                smokeEffect = WHFx.hitCircle(20, hitColor, Color.lightGray, 6, 25, 5f);

                                trailInterval = 3;
                                trailEffect = WHFx.hitPoly(20, hitColor, hitColor, 2, 12, 4, 6, 45);

                                hitEffect = despawnEffect = new MultiEffect(
                                        WHFx.hitPoly(30, hitColor, hitColor, 7, 30, 4, 6, 45),
                                        WHFx.generalExplosion(15, hitColor, splashDamageRadius, 6, false)
                                );

                                homingDelay = 15;
                                homingPower = 0.004f;
                                homingRange = 32f;

                            }
                        };
                    }
                });
                weapons.add(new Weapon(name(name + "-weapon-3")) {
                    {
                        x = -86 / 4f;
                        y = 0;
                        reload = 240;
                        xRand = 1;
                        alternate = false;
                        mirror = false;
                        shoot = new ShootSpread() {{
                            spread = 10f;
                            shots = 4;
                            shotDelay = 8;
                        }};
                        inaccuracy = 5;
                        shootSound = shootMissileSmall;
                        velocityRnd = 0.1f;
                        bullet = new CritMissileBulletType(6, 90, name("large-missile")) {{

                            Color c = lightningColor = trailColor = backColor = hitColor = WHPal.ShootOrange;
                            frontColor = WHPal.ShootOrangeLight;
                            colors = new Color[]{c.a(0.4f), c.a(0.6f), c.a(0.8f), Color.white};

                            flameWidth = 1.3f;
                            flameLength = 15;

                            splashDamage = 60;
                            splashDamageRadius = 35;


                            width = 28;
                            height = width * 2;
                            lengthOffset = height / 3f;
                            lifetime = 320 / speed;
                            homingDelay = 20;
                            homingPower = 0.08f;
                            followAimSpeed = 1;

                            shrinkX = shrinkY = 0;
                            hitEffect = despawnEffect = new MultiEffect(
                                    WHFx.line45Explosion(hitColor, hitColor, splashDamageRadius / 2),
                                    WHFx.generalExplosion(20, hitColor, splashDamageRadius, 10, false)
                            );
                            hitSound = explosionPlasmaSmall;
                            hitShake = 5;
                            shootEffect = none;
                            smokeEffect = shootBigSmoke;

                            fragBullets = 1;
                            fragRandomSpread = 0;
                            fragLifeMax = fragLifeMin = 1;
                            fragBullet = new BasicBulletType(0, 80) {{
                                hittable = reflectable = false;
                                lifetime = 20f;
                                buildingDamageMultiplier = 1.5f;
                                splashDamage = damage;
                                splashDamageRadius = 45;
                                lightningColor = trailColor = backColor = hitColor = WHPal.ShootOrange;
                                hitEffect = despawnEffect = new MultiEffect(
                                        WHFx.generalExplosion(14, hitColor, splashDamageRadius, 10, false)
                                );
                                fragBullets = 1;
                                fragRandomSpread = 0;
                                fragLifeMax = fragLifeMin = 1;
                                fragBullet = new BasicBulletType(0, 100) {
                                    {
                                        buildingDamageMultiplier = 1.5f;
                                        hittable = reflectable = false;
                                        lifetime = 20f;
                                        splashDamage = damage;
                                        splashDamageRadius = 55;
                                        lightningColor = trailColor = backColor = hitColor = WHPal.ShootOrange;
                                        hitEffect = despawnEffect = new MultiEffect(
                                                WHFx.generalExplosion(14, hitColor, splashDamageRadius, 10, false)
                                        );
                                    }
                                };
                            }};

                        }};
                    }
                });
            }
        };

        airA3 = new WHUnitType("airA3") {
            {
                constructor = PayloadUnit::create;
                speed = 2f;
                drag = 0.06f;
                accel = 0.08f;
                rotateSpeed = 4f;
                flying = true;
                lowAltitude = false;
                health = 3500;
                armor = 12f;
                hitSize = 20;
                engineOffset = 7.5f;
                engineSize = 4.5f;
                trailLength = 6;
                pickupUnits = true;
                payloadCapacity = (3 * 3) * tilePayload;
                itemCapacity = 50;
                engineLayer = 110f;

                immunities.add(StatusEffects.unmoving);

                outlineRadius = 3;
                outlineColor = WHPal.Outline;

                abilities.add(new BoostAbility(1.6f, 90) {{
                    trailLength = 10;
                }});

                weapons.add(new Weapon(name("gun-mount-2")) {{
                    x = 38 / 4f;
                    y = 24 / 4f;
                    shootY = 24 / 4f;
                    reload = 4f;
                    recoil = 1;
                    recoilTime = 20f;
                    shootCone = 10;
                    inaccuracy = 3f;
                    shootSound = WHSounds.energyShoot;
                    layerOffset = -0.01f;

                    bullet = new BasicBulletType(8, 45f, "shell") {{
                        shrinkY = 0f;
                        trailLength = 5;
                        trailWidth = 1f;
                        hitColor = trailColor = WHPal.ShootOrange;
                        frontColor = WHPal.ShootOrangeLight;
                        backColor = WHPal.ShootOrange;
                        width = 7;
                        height = width * 3;
                        lifetime = 310 / speed;

                        shootEffect = new MultiEffect(Fx.colorSpark, Fx.shootBig);

                        smokeEffect = shootSmallSmoke;

                        hitEffect = despawnEffect = new MultiEffect(
                                WHFx.square(25, hitColor, 4, 25, 5),
                                WHFx.lineCircleOut(10, hitColor, 25, 2)
                        );
                    }};
                }});

                weapons.add(new MarkWeapon(name + "weapon-2") {{
                    reload = 70f;
                    x = -7.5f;
                    y = 7f;
                    inaccuracy = 3f;
                    ejectEffect = Fx.casing2;
                    shootSound = shootMissile;


                    shoot = new ShootSpread(3, 15) {{
                        shotDelay = 5;
                    }};

                    markShoot = new ShootPattern() {{
                        shots = 4;
                        shotDelay = 5;
                    }};
                    markTime = 30f;

                    bullet = new CritMissileBulletType(4f, 65f, "missile") {{

                        lifetime = 310 / speed;
                        width = 10;
                        height = 16;
                        lengthOffset = width / 4f;
                        flameLength = 22;
                        flameWidth = 2f;
                        Color c = trailColor = backColor = hitColor = WHPal.ShootOrange.cpy().lerp(Pal.slagOrange, 0.3f);
                        frontColor = WHPal.ShootOrangeLight;
                        colors = new Color[]{c.a(0.4f), c.a(0.6f), c.a(0.8f), Color.white};
                        homingPower = 0.004f;
                        homingDelay = 30;
                        homingRange = 64f;
                        followAimSpeed = 1f;

                        splashDamageRadius = 20f;
                        splashDamage = 55f;
                        hitEffect = despawnEffect = new MultiEffect(
                                WHFx.square(30, hitColor, 4, splashDamageRadius, 4f),
                                WHFx.hitSpark(20, hitColor, 6, splashDamageRadius, 1, 4f),
                                WHFx.generalExplosion(10, hitColor, splashDamageRadius, 10, false)
                        );
                        trailEffect = smokeTrail;
                        trailChance = 0.15f;
                        shootEffect = new MultiEffect(
                                WHFx.hitCircle(12, hitColor, Color.lightGray, 5, 15, 4f)
                        );
                        smokeEffect = Fx.none;


                        weaveScale = 12f;
                        weaveMag = 1;
                    }};
                    BulletType markB = bullet.copy();
                    markB.fragBullets = 1;
                    markB.fragRandomSpread = 0f;
                    markB.fragBullet = new LaserBulletType(75) {{
                        length = 80;
                        width = 18;
                        pierceCap = 3;
                        Color c = hitColor = WHPal.ShootOrange.cpy();
                        colors = new Color[]{c.a(0.4f), c.a(0.6f), c.a(0.8f), Color.white};
                        hitEffect = despawnEffect = WHFx.hitSpark(20, hitColor, 8, 30, 1.2f, 8f);
                    }};
                    markBullet = markB;
                }});
            }
        };

        airA2 = new WHUnitType("airA2") {
            {
                constructor = UnitTypes.flare.constructor;
                aiController = WHFlyingAI::new;
                lowAltitude = true;
                speed = 1.8f;
                accel = 0.08f;
                drag = 0.016f;
                hitSize = 11f;
                flying = true;
                health = 1200;
                armor = 6f;
                engineOffset = 45 / 4f;
                engineSize = 4;
                itemCapacity = 25;

                outlineRadius = 3;
                outlineColor = WHPal.Outline;
                abilities.add(new BoostAbility(1.6f, 90) {{
                    trailLength = 10;
                }});

                weapons.add(new MarkWeapon(name("gun-mount-2")) {{
                    markShoot = new ShootSpread(3, 6) {{
                        shotDelay = 5f;
                    }};
                    markChance = 0.2f;
                    x = 32 / 4f;
                    y = -16 / 4f;
                    rotate = true;
                    rotateSpeed = 0.8f;
                    reload = 60;
                    recoil = 4f;
                    shake = 2f;
                    shootY = 20 / 4f;
                    ejectEffect = Fx.casing2;
                    shootSound = shootArtillery;
                    markBullet = bullet = new ArtilleryBulletType(4.5f, 60, "shell") {{
                        shootEffect = Fx.shootBig;
                        smokeEffect = shootBigSmoke;
                        knockback = 0.8f;
                        lifetime = 255 / speed;
                        width = 12f;
                        height = 20f;
                        collidesAir = collides = true;
                        collidesTiles = true;
                        trailLength = 5;
                        trailWidth = 2;
                        splashDamageRadius = 40f;
                        splashDamage = 45;
                        hitColor = backColor = Pal.bulletYellowBack;
                        frontColor = Pal.bulletYellow;
                        trailChance = 0.2f;
                        trailEffect = WHFx.hitCircle(10, hitColor, Color.lightGray, 2, 10, 6f);
                        hitEffect = despawnEffect =
                                new MultiEffect(
                                        WHFx.square(30, hitColor, 4, splashDamageRadius, 4f),
                                        WHFx.generalExplosion(10, hitColor, splashDamageRadius, 10, false));
                        fragBullets = 3;
                        fragLifeMax = 1.5f;
                        fragBullet = new BasicBulletType(4f, 20, "shell") {{
                            splashDamage = 20;
                            splashDamageRadius = 20f;
                            lifetime = 10;
                            width = 5f;
                            height = 10f;
                            hitEffect = despawnEffect = flakExplosion;
                        }};
                    }};
                }});
            }
        };

        airA1 = new WHUnitType("airA1") {
            {
                constructor = UnitTypes.flare.constructor;
                aiController = WHFlyingAI::new;
                circleTarget = true;
                circleTargetRadius = 120f;
                range = 80;
                lowAltitude = false;
                engineLayer = Layer.effect - 0.01f;

                speed = 2.5f;
                accel = 0.08f;
                drag = 0.04f;
                flying = true;
                health = 410;
                armor = 5f;
                engineOffset = 28 / 4f;
                targetFlags = new BlockFlag[]{BlockFlag.generator, null};
                hitSize = 9;
                itemCapacity = 10;

                outlineRadius = 3;
                outlineColor = WHPal.Outline;

                abilities.add(new BoostAbility(1.4f, 90) {{
                    trailLength = 10;
                }});
                immunities.add(StatusEffects.burning);

                weapons.add(new Weapon(name(name + "weapon-1")) {{
                    x = 20 / 4f;
                    y = 16 / 4f;
                    top = false;
                    shootSound = shootFlame;
                    shootY = 2f;
                    reload = 6f;
                    recoil = 1f;
                    ejectEffect = Fx.none;
                    bullet = new FlameTrailBulletType(4, 23f) {{
                        trailLength = 8;
                        trailWidth = 5;
                        ammoMultiplier = 3f;
                        hitSize = 7f;
                        lifetime = 18;
                        pierce = true;
                        pierceBuilding = true;
                        pierceCap = 2;
                        statusDuration = 60f * 4;
                        shootEffect = Fx.shootSmallFlame;
                        hitEffect = Fx.hitFlameSmall;
                        despawnEffect = Fx.none;
                        status = StatusEffects.burning;
                        keepVelocity = false;
                        hittable = false;
                    }};
                }});
            }
        };

        airB7Fighter1 = new WHUnitType("airB7-fighter1") {
            {
                constructor = CarrierFighterUnit::new;
                controller = CarrierFighterAI::new;

                speed = 3f;
                drag = 0.055f;
                accel = 0.09f;
                rotateSpeed = 3f;
                flying = true;
                lowAltitude = false;

                health = 4000;
                armor = 25f;
                hitSize = 5f;
                engineOffset = 7.5f;
                engineSize = 4.2f;
                trailLength = 6;
                itemCapacity = 40;
                engineLayer = 110f;

                range = 200;

                useUnitCap = false;

                targetGround = true;
                targetAir = false;

                immunities.add(StatusEffects.unmoving);
                ammoCapacity = 80;

                omniMovement = false;
                circleTargetRadius = 70;

                moveSound = Sounds.loopThruster;
                moveSoundPitchMin = 0.6f;
                moveSoundVolume = 0.4f;

                weapons.add(new Weapon() {{
                    minShootVelocity = 1f;
                    x = 3f;
                    shootY = 0f;
                    reload = 30;
                    shootCone = 180f;
                    ejectEffect = Fx.none;
                    inaccuracy = 15f;
                    ignoreRotation = true;
                    shootSound = Sounds.shootHorizon;
                    soundPitchMax = 1.2f;
                    bullet = new CritBulletType(0.5f, 200, "large-bomb") {{
                        lifetime = 100;
                        width = 22;
                        spin = 2;
                        height = width * 1.5f;
                        splashDamageRadius = 40;
                        splashDamage = damage;
                        hitColor = backColor = WHPal.ShootOrange;
                        despawnEffect = hitEffect = new MultiEffect(
                                WHFx.square(30, hitColor, 10, splashDamageRadius, 5),
                                WHFx.generalExplosion(30, hitColor, splashDamageRadius, 10, false)
                        );

                        shootEffect = Fx.none;
                        smokeEffect = Fx.none;
                        keepVelocity = false;

                        collidesAir = false;
                        collidesGround = true;
                        collidesTiles = true;

                        status = StatusEffects.blasted;
                        statusDuration = 60f;
                    }};
                }});

                weapons.add(new Weapon(name("gun-mount-2")) {{
                    reload = 170f;
                    mirror = true;
                    alternate = false;
                    x = 38 / 4f;
                    y = 20 / 4f;
                    shootSound = shootSap;
                    shootY = 24 / 4f;
                    recoil = 2;
                    shootCone = 120f;
                    alwaysContinuous = continuous = true;
                    shake = 1f;
                    range = 150;
                    layerOffset = -0.01f;
                    bullet = new ContinuousFlameBulletType() {
                        {
                            hitColor = WHPal.ShootOrange;
                            flareColor = hitColor;
                            damage = 300 / 10f;
                            armorMultiplier = 0.6f;
                            damageInterval = 6;
                            length = 100;
                            drawFlare = false;
                            divisions = 30;
                            hitEffect = WHFx.hitCircle(20, hitColor, hitColor, 2, 20, 3);
                            drawSize = 420f;
                            width = 2;
                            shake = 1f;
                            pierceCap = 3;
                            pierceArmor = true;
                            colors = new Color[]{
                                    hitColor.cpy().a(0.4f), hitColor,
                                    hitColor.cpy().lerp(Color.white, 0.7f)};
                            despawnEffect = Fx.smokeCloud;
                            smokeEffect = Fx.none;
                            shootEffect = Fx.none;
                        }

                        @Override
                        public void hitEntity(Bullet b, Hitboxc entity, float health) {
                            super.hitEntity(b, entity, health);
                            if (entity instanceof Healthc h && b.owner instanceof Healthc owner) {
                                owner.heal(damage * 0.4f);
                            }
                        }

                        @Override
                        public void hitTile(Bullet b, Building build, float x, float y, float initialHealth, boolean direct) {
                            super.hitTile(b, build, x, y, initialHealth, direct);
                            if (b.owner instanceof Healthc owner) {
                                owner.heal(damage * 0.4f);
                            }
                        }

                        @Override
                        public void draw(Bullet b) {
                            super.draw(b);
                            float f = Mathf.curve(b.fin(), 0, 0.015f) * Mathf.curve(b.fout(), 0, 0.025f);
                            float sine = 1 + Mathf.absin(0.7f, 0.075f);
                            float stroke = 6f;
                            float offset = 8f;
                            float rot = b.rotation();
                            Draw.color(hitColor);
                            Tmp.v1.trns(rot, 0, stroke).scl(f * sine);
                            Tmp.v2.trns(rot, 0, stroke + stroke).scl(f * sine);
                            Tmp.v3.trns(rot, offset).scl(f);
                            for (int i : Mathf.signs) {
                                Fill.tri(
                                        b.x + Tmp.v1.x * i, b.y + Tmp.v1.y * i,
                                        b.x + Tmp.v2.x * i, b.y + Tmp.v2.y * i,
                                        b.x + Tmp.v3.x, b.y + Tmp.v3.y
                                );
                            }
                            Draw.reset();
                        }
                    };
                }});
            }
        };

        airB7Fighter2 = new WHUnitType("airB7-fighter2") {
            {
                constructor = CarrierFighterUnit::new;
                controller = CarrierFighterAI::new;
                speed = 3f;
                drag = 0.06f;
                accel = 0.08f;
                rotateSpeed = 2f;
                flying = true;
                lowAltitude = false;
                health = 5000;
                armor = 15f;
                hitSize = 5;
                engineOffset = 7.5f;
                engineSize = 4.5f;
                trailLength = 6;

                itemCapacity = 50;
                engineLayer = 110f;
                targetGround = true;
                targetAir = true;
                omniMovement = false;
                range = 200;

                circleTargetRadius = 100;

                immunities.add(StatusEffects.unmoving);
                ammoCapacity = 150;

                useUnitCap = false;

                abilities.add(new BoostAbility(1.6f, 150) {{
                    trailLength = 10;
                }});

                weapons.add(new Weapon(name("gun-mount-2")) {
                    {
                        x = 38 / 4f;
                        y = 20 / 4f;
                        reload = 6f;
                        recoil = 1;
                        recoilTime = 20f;
                        shootCone = 10;
                        inaccuracy = 3f;
                        shootSound = WHSounds.energyShoot;
                        layerOffset = -0.01f;

                        bullet = new CritBulletType(8, 100, "shell") {{
                            shrinkY = 0f;
                            trailLength = 10;
                            trailWidth = 1f;
                            hitColor = trailColor = WHPal.ShootOrange;
                            frontColor = WHPal.ShootOrangeLight;
                            backColor = WHPal.ShootOrange;
                            width = 7;
                            height = width * 3;
                            lifetime = 300 / speed;

                            collidesGround = true;
                            collidesTiles = true;
                            collidesAir = false;

                            shootEffect = new MultiEffect(Fx.colorSpark, Fx.shootBig);

                            smokeEffect = shootSmallSmoke;

                            hitEffect = despawnEffect = new MultiEffect(
                                    WHFx.square(25, hitColor, 4, 25, 5),
                                    WHFx.lineCircleOut(10, hitColor, 25, 2)
                            );
                        }};
                    }
                });


                weapons.add(new Weapon() {
                    {
                        x = 45 / 4f;
                        y = 8 / 4f;
                        reload = 20f;
                        alternate = false;
                        recoil = 1;
                        recoilTime = 20f;
                        shootCone = 10;
                        inaccuracy = 3f;
                        shootSound = WHSounds.energyShoot;
                        layerOffset = -0.015f;

                        bullet = new CritBulletType(8, 150, "shell") {
                            {
                                shrinkY = 0f;
                                trailLength = 10;
                                trailWidth = 1f;
                                splashDamage = 100;
                                splashDamageRadius = 32;
                                hitColor = trailColor = WHPal.SkyBlue;
                                frontColor = WHPal.SkyBlueF;
                                backColor = WHPal.SkyBlue;
                                width = 2;
                                height = width * 10;
                                lifetime = 300 / speed;

                                collidesGround = true;
                                collidesTiles = true;

                                shootEffect = new MultiEffect(Fx.colorSpark, Fx.shootBig);

                                smokeEffect = shootSmallSmoke;

                                hitEffect = despawnEffect = new MultiEffect(
                                        WHFx.trailCircleHitSpark(30, hitColor, 5, splashDamageRadius, 1.5f, 10f),
                                        WHFx.hitPoly(30, hitColor, hitColor, 4, splashDamageRadius, 5, 6, 60),
                                        WHFx.lineCircleOut(30, hitColor, splashDamageRadius, 2)
                                );
                            }

                            @Override
                            public void draw(Bullet b) {
                                float inp = b.fin(Interp.slope);
                                Draw.color(backColor);
                                Lines.stroke(width);
                                Lines.lineAngleCenter(b.x, b.y, b.rotation(), height * inp);
                                Draw.color(frontColor);
                                Lines.stroke(width);
                                Lines.lineAngleCenter(b.x, b.y, b.rotation(), (height / 2.5f) * inp);
                                Draw.reset();
                            }
                        };
                    }
                });

            }
        };

        airB7 = new CarrierUnitType("airB7") {{
            fighterType = airB7Fighter2;
            clearRunways().runway(118 / 4f, 300 / 4f, 4, true)
                    .runway(118 / 4f, 300 / 4f, 4, true)
                    .runway(118 / 4f, 300 / 4f, 4, true);

            runwayFighter(0, airB7Fighter2);
            runwayFighter(1, airB7Fighter1);
            runwayFighter(2, airB7Fighter1);

            setRunwayPayloadLayerOffset(0, 0.02f);
            setRunwayPayloadLayerOffset(1, -0.001f);
            setRunwayPayloadLayerOffset(2, -0.002f);

            runwaySpacing = 150 / 4f;
            queueMoveSpeed = 0.5f;
            deckVisualSmoothing = 0.5f;
            payloadLayerOffset = 0.01f;

            initialFighterCount = 12;
            maxDeployedFighters = 12;
            sortieDuration = 25 * 60f;

            regroupOnAnyLoss = true;
            rearmInterval = 10 * 60f;

            takeoffDuration = 90f;
            takeoffSpeedMultiplier = 1.1f;
            takeoffEffect = Fx.none;
            recoverRefitTime = 10 * 60f;
            recoveryTurnRate = 4f;

            /* idleReturnDelay = 20f * 60f;*/
            launchInterval = 60f;
            recoverCheckInterval = 10f;

            launchForwardOffset = 200 / 4f;
            recoverRearOffset = -265 / 4f;

            recoverRadius = 100;
            maxFighterDistance = 520f;
            recallHealthf = 0.33f;

            fighterOrbitRadius = 250;
            fighterOrbitSmoothing = 90f;
            fighterAttackDistanceFactor = 0.85f;
            landingApproachRadius = 50f;

            flying = true;
            speed = 0.5f;
            rotateSpeed = 0.3f;
            health = 130 * 1000f;
            armor = 40;
            faceTarget = false;

            hitSize = 120;
            range = 470;
            trailLength = 80;

            payloadCapacity = (5 * 5) * tilePayload;

            engineOffset = 326 / 4f;
            engineSize = 15;

            flyingLayer = Layer.flyingUnitLow - 0.001f;

            abilities.addAll(
                    new AdaptedHealAbility(2000, 10 * 60f, hitSize * 2f, healColor).modify(a -> {
                        a.selfHealReloadTime = a.reload;
                        a.selfHealAmount = 0.35f / 60f;
                    }),
                    new TeamCombatAbility() {{
                        maxUnits = 12;
                        damageBoostPerUnit = 0.3f / 12f;
                    }}
            );

            for (int i = 0; i < 5; i++) {
                AncientEngine.addEngine(this, -125 / 4f + i / 2f, -304 / 4f, 0, 2, true);
            }

            for (int i = 0; i < 10; i++) {
                AncientEngine.addEngine(this, -277 / 4f + i / 2f, -301 / 4f - i / 2f, 0, 2, true);
            }

            Weapon a7BMissile = new Weapon(name("large-missile-launcher")) {
                {
                    reload = 60;
                    rotate = true;
                    mirror = false;
                    rotateSpeed = 1.5f;
                    shootSound = WHSounds.launch;
                    inaccuracy = 6;
                    alternate = true;
                    shoot = new ShootAlternate() {{
                        barrels = 6;
                        spread = 17 / 4f;
                        shots = 3;
                        shotDelay = 8f;
                    }};
                    bullet = new CritBulletType(10, 100, name("pierce")) {
                        {
                            hittable = false;
                            pierceArmor = true;
                            width = 15;
                            height = width * 3;
                            shrinkX = shrinkY = 0f;

                            splashDamage = damage;
                            splashDamageRadius = 30;

                            lightningColor = hitColor = backColor = trailColor = WHPal.ShootOrange;
                            frontColor = WHPal.ShootOrangeLight;

                            lifetime = 520 / speed;
                            trailLength = 6;
                            trailWidth = 1.5f;
                            status = WHStatusEffects.armorFracture;
                            statusDuration = 300;
                            homingDelay = 20;
                            homingPower = 0.1f;
                            followAimSpeed = 1f;

                            trailChance = 0.1f;
                            trailEffect = new MultiEffect(
                                    WHFx.square(30, hitColor, 1, 30, 5),
                                    WHFx.tri(30, hitColor, 1, 25, 7)
                            );

                            despawnEffect = hitEffect = new MultiEffect(
                                    WHFx.square(60, hitColor, 6, 50, 7)

                            );
                            smokeEffect = hugeSmoke;
                            shootEffect = shootBigColor;
                            lightningDamage = 40;
                            lightning = 2;
                            lightningLength = 12;
                        }

                        @Override
                        public void update(Bullet b) {
                            super.update(b);
                            if (b.time < homingDelay) {
                                float in = b.time / homingDelay;
                                b.initVel(b.rotation(), speed / 2f * (1 - in));
                            } else {
                                float in = Math.min(1, (b.time - homingDelay) / 9);
                                b.initVel(b.rotation(), speed * 1.8f * in);
                            }
                        }
                    };
                }
            };

            weapons.add(new Weapon(name + "-weapon1") {
                {
                    layerOffset = 0.01f;
                    reload = 450;

                    x = -132 / 4f;
                    y = -125 / 4f;

                    mirror = false;
                    rotate = true;
                    rotateSpeed = 1;
                    shootSound = Sounds.shootTank;
                    ejectEffect = Fx.casing3Double;
                    parts.add(new RegionPart("-barrel") {
                        {
                            progress = PartProgress.recoil;
                            mirror = false;
                            under = true;
                            x = y = 0f;
                            moveY = -10;
                        }
                    });
                    shoot = new ShootAlternate() {
                        {
                            barrels = 2;
                            spread = 45 / 4f;
                            shots = 4;
                            shotDelay = 30;
                        }
                    };

                    shootY = 64 / 4f;

                    bullet = new TrailFadeBulletType(12, 500, name("pierce")) {
                        {
                            tracerUpdateSpacing = 0.5f;
                            hitBlinkTrail = false;
                            despawnBlinkTrail = false;
                            tracers = 2;

                            buildingDamageMultiplier = 0.75f;
                            shieldDamageMultiplier = 1.25f;

                            lifetime = 500 / speed;

                            width = 18;
                            height = width * 2.5f;
                            hitSize = 20f;

                            trailLength = 12;
                            trailWidth = 4;

                            keepVelocity = false;
                            absorbable = false;
                            pierce = true;
                            trailColor = frontColor = backColor = lightColor = hitColor = lightningColor = WHPal.ShootOrange;
                            pierceArmor = true;
                            pierceBuilding = true;
                            pierceCap = 2;

                            splashDamageRadius = 64;
                            splashDamage = damage / 2;

                            shootEffect = WHFx.instShoot(hitColor, hitColor);

                            hitEffect = new MultiEffect(
                                    WHFx.trailHitSpark(30f, hitColor, 5, splashDamageRadius, 2f, 10f),
                                    WHFx.generalExplosion(10, hitColor, splashDamageRadius, 10, false));
                            despawnEffect = new MultiEffect(
                                    WHFx.circleOut(30, hitColor, splashDamageRadius),
                                    WHFx.crossBlastArrow45(60, hitColor, hitColor, 5, 40, splashDamageRadius * 0.5f, splashDamageRadius)
                            );

                            fragOnHit = false;
                            fragBullets = 5;
                            fragBullet = new CritBulletType(3.4f, 300, "missile-large") {{
                                collidesTiles = false;
                                splashDamageRadius = 40f;
                                splashDamage = 300;
                                lightColor = backColor = trailColor = hitColor = WHPal.WHYellow;
                                drag = 0.02f;
                                hitEffect = WHFx.circleOut(20, hitColor, splashDamageRadius);
                                despawnEffect = Fx.scatheSlash;
                                knockback = 0.8f;
                                lifetime = 23f;
                                width = height = 15;

                                frontColor = Color.white;
                                smokeEffect = Fx.shootBigSmoke2;
                                despawnShake = 7f;
                                lightRadius = 30f;
                                lightOpacity = 0.5f;

                                trailLength = 20;
                                trailWidth = 3.5f;
                                trailEffect = Fx.none;
                            }};
                        }
                    };
                }
            });

            weapons.addAll(
                    copyAndMove(positionLightingWeapon, 201 / 4f, -1 / 4f),
                    copyAndMove(positionLightingWeapon, 203 / 4f, 144 / 4f),
                    copyAndMove(a7BMissile, -129 / 4f, 109 / 4f),
                    copyAndMoveAnd(laserW, -98 / 4f, 259 / 4f, b -> b.mirror = false)
            );

        }};


        airB6 = new WHUnitType("airB6") {
            {
                constructor = UnitTypes.mega.constructor;
                payloadCapacity = (6 * 6) * tilePayload;

                flying = true;
                speed = 0.6f;
                rotateSpeed = 0.8f;
                accel = 0.05f;
                drag = 0.017f;
                health = 85000;
                armor = 25;
                engineLayer = Layer.flyingUnitLow - 1f;
                engineOffset = 225 / 4f;
                engineSize = 8;
                trailLength = 10;

                hitSize = 80f;
                lowAltitude = true;

                outlineRadius = 3;
                outlineColor = WHPal.Outline;
                range = 400;

                parts.add(
                        new RegionPart("-tail") {{
                            layerOffset = 0.13f;
                        }}
                );

                float engineSize = 1.8f;

                for (int a = 0; a < 10; a++) {
                    AncientEngine.addEngine(this, 173 / 4f + a * engineSize / 2, -104 / 4f, 0, engineSize, true);
                }
                engines.addAll(
                        new WHUnitEngine(102 / 4f, -176 / 4f + 20, 0, 45, 37f / 8f) {{
                            line = true;
                        }},
                        new WHUnitEngine(-102 / 4f, -176 / 4f + 20, 0, 45, 37f / 8f) {{
                            line = true;
                        }}
                );
                float r = 200;
                abilities.addAll(
                        new BoostAbility(1.5f, 15f),
                        new ShockAbility() {{
                            range = r;
                            reload = 60 * 4;
                            bulletDamage = 450;
                            falloffCount = 10;
                            waveColor = WHPal.thurmixRed;
                        }},

                        new ContinueEnergyFieldAbility(100, 100, 180, 250, 10, 5) {{
                            effectRadius = 10;
                            sectors = 6;
                            status = WHStatusEffects.radiation;
                            maxTargets = 5;
                            unitPierceCap = 5;
                            buildPierceCap = 2;
                            healPercent = 0.5f;
                            sameTypeHealMult = 0.5f;
                            layer = Layer.flyingUnitLow - 0.2f;
                            color = WHPal.thurmixRed;
                        }},

                        new AdaptedHealAbility(500, 60f * 6, r) {{
                            selfHealReloadTime = 360;
                            selfHealAmount = 0.003f;
                            healEffect = WHFx.linePolyOut(60, WHPal.thurmixRed, 12, 3, 4, 0);
                            activeEffect = WHFx.linePolyOut(60, WHPal.thurmixRed, range, 3, 4, 0);
                        }});

                weapons.addAll(
                        new HealWeapon(name("airB-weapon-mount-1")) {{
                            y = 125f / 4f;
                            x = 86f / 4f;
                            reload = 45;
                            layerOffset = -0.1f;
                            ejectEffect = Fx.none;
                            recoil = 2f;
                            shootSound = WHSounds.kineticBlaster01;
                            inaccuracy = 3f;
                            shoot = new ShootAlternate() {{
                                shots = 6;
                                shotDelay = 4;
                                spread = 16f / 4f;
                            }};

                            rotate = true;
                            rotateSpeed = 28f / 4f;

                            shootY = 16 / 4f;

                            bullet = new BasicBulletType(6f, 60) {{
                                pierceArmor = true;
                                lifetime = 280 / speed;
                                keepVelocity = false;
                                width = 7;
                                height = width * 3.5f;
                                trailWidth = 1.7f;
                                trailLength = 4;
                                trailColor = hitColor = backColor = lightColor = lightningColor = WHPal.thurmixRed;
                                shootEffect = Fx.shootSmallColor;
                                smokeEffect = Fx.hitLaserColor;
                                hitEffect = despawnEffect = new MultiEffect(
                                        WHFx.linePolyOut(20, hitColor, 30, 3, 4, 0),
                                        WHFx.square(60, WHPal.thurmixRed, 5, 20, 4)
                                );
                                frontColor = Color.white;
                                hitSound = Sounds.none;

                                pierceCap = 2;
                                lightning = 2;
                                lightningLength = 5;
                                lightningDamage = 15;

                                healAmount = 100;
                                healPercent = 0.7f;
                                collidesTeam = true;
                            }};
                        }},
                        new Weapon(name("airB6-weapon2")) {{
                            y = -51f / 4f;
                            x = 154f / 4f;
                            reload = 200;
                            recoil = 2f;
                            rotate = false;
                            shootCone = 15f;
                            shootSound = shootMissileSmall;
                            velocityRnd = 0.15f;
                            inaccuracy = 2f;
                            layerOffset = -0.1f;
                            shoot = new ShootPattern() {{
                                shots = 3;
                                firstShotDelay = 20;
                                shotDelay = 15f;
                            }};

                            shootY = 63f / 4f;
                            shootX = -4f / 4f;

                            bullet = new CritMissileBulletType(6, 200, "missile-large") {{

                                shieldDamageMultiplier = 1.4f;
                                critMultiplier = 1.4f;
                                splashDamage = damage * 2;
                                splashDamageRadius = 8 * 8f;
                                lifetime = 450 / speed;
                                keepVelocity = false;
                                width = 10;
                                height = width * 3;
                                lengthOffset = height / 3f - 8f;
                                flameWidth = 5;
                                flameLength = 15f;
                                trailWidth = 2.5f;
                                trailLength = 10;
                                lightningDamage = 50;
                                lightning = 2;
                                lightningLength = 6;
                                lightningLengthRand = 9;
                                trailColor = hitColor = backColor = lightColor = lightningColor = WHPal.thurmixRed;
                                colors = new Color[]{hitColor.cpy().a(0.55f), hitColor.cpy().a(0.7f), hitColor.cpy().a(0.9f), hitColor.cpy().lerp(Color.white, 0.8f)};
                                shootEffect = new MultiEffect(
                                        Fx.shootSmallColor,
                                        WHFx.hitSpark(20, WHPal.thurmixRed, 5, 20, 1, 5f));
                                smokeEffect = Fx.hitLaserColor;
                                hitEffect = despawnEffect = new MultiEffect(
                                        WHFx.generalExplosion(70, hitColor, splashDamageRadius, 5, false),
                                        WHFx.sharpBlast(40, hitColor, WHPal.thurmixRedDark, 40),
                                        WHFx.square(30, hitColor, 7, 50, 4.5f)
                                );
                                trailChance = 0.12f;
                                trailEffect = WHFx.square(30, WHPal.thurmixRed, 2, 10, 6f);
                                frontColor = Color.white;
                                hitSound = Sounds.none;
                                homingDelay = 12;
                                homingPower = 0.06f;
                                followAimSpeed = 1.5f;
                            }};
                        }},
                        new Weapon(name("airB6-weapon3")) {{
                            y = -107f / 4f;
                            x = 0 / 4f;
                            reload = 300;
                            mirror = false;
                            recoil = 2f;
                            rotate = true;
                            rotationLimit = 30;
                            rotateSpeed = 0.5f;
                            shootCone = 15f;
                            shootSound = WHSounds.laser5;
                            velocityRnd = 0.03f;
                            layerOffset = 0.15f;
                            parentizeEffects = true;
                            recoilTime = 60f;

                            parts.addAll(
                                    new RegionPart("-barrel1") {{
                                        mirror = false;
                                        under = true;
                                        heatProgress = progress = PartProgress.recoil;
                                        heatColor = WHPal.thurmixRed;
                                        moveY = -6f;
                                    }}
                            );

                            shoot.firstShotDelay = 40f;

                            shootY = 152f / 4f;

                            bullet = new TrailFadeBulletType(12, 800, name("pierce")) {{

                                pierceCap = 2;
                                pierceBuilding = true;

                                shieldDamageMultiplier = 3f;

                                pierceArmor = true;

                                hitSize = 12f;
                                splashDamage = 400;
                                splashDamageRadius = 10 * 8f;
                                lifetime = 460 / speed;
                                keepVelocity = false;
                                width = 10;
                                height = width * 3;
                                trailWidth = 2;
                                trailLength = 12;
                                lightningDamage = 50;
                                lightning = 3;
                                lightningLength = 6;
                                lightningLengthRand = 9;
                                frontColor = WHPal.SkyBlue;
                                trailColor = hitColor = backColor = lightColor = lightningColor = WHPal.SkyBlueF;
                                chargeEffect = new MultiEffect(
                                        WHFx.genericCharge(shoot.firstShotDelay, frontColor, 6, 30)
                                );
                                shootEffect = new MultiEffect(
                                        shootSmallColor,
                                        WHFx.shootLine(30, 30),
                                        WHFx.lineCircleOut(30, hitColor, 20, 4));
                                smokeEffect = Fx.hitLaserColor;
                                despawnEffect = new MultiEffect(
                                        WHFx.lineCircleOut(10, hitColor, splashDamageRadius, 2.5f),
                                        WHFx.explosionSmokeEffect(120, hitColor, splashDamageRadius, 20, 12f),
                                        WHFx.instRotation(70, hitColor, splashDamageRadius * 0.7f, 360, true),
                                        WHFx.trailCircleHitSpark(120, hitColor, 25, splashDamageRadius + 20, 1.5f, 10)
                                );
                                trailChance = 0.3f;
                                trailInterval = 3f;
                                hitEffect = new MultiEffect(WHFx.generalExplosion(90, hitColor, splashDamageRadius, 20, false),
                                        WHFx.instHit(hitColor, false, 4, splashDamageRadius * 0.7f),
                                        WHFx.hitPoly(60, hitColor, hitColor, 12, splashDamageRadius, 10, 6, 60));
                                /*  trailEffect = WHFx.hitCircle(hitColor, hitColor,30, 2, 10, 8f);*/
                                trailEffect = WHFx.square(30, hitColor, 2, 10, 3f);
                                frontColor = Color.white;
                                hitSound = Sounds.none;
                            }};
                        }},
                        new Weapon(name("airB-weapon-mount-4")) {{
                            y = -71f / 4f;
                            x = 51f / 4f;
                            reload = 90;
                            ejectEffect = Fx.none;
                            layerOffset = 0.015f;
                            recoil = 2f;
                            shootSound = WHSounds.machineGunShoot;
                            inaccuracy = 4f;
                            velocityRnd = 0.15f;
                            xRand = 0.3f;
                            recoils = 4;

                            shoot = new ShootAlternate() {{
                                shots = 10;
                                barrels = 4;
                                spread = 0.1f;
                                shotDelay = 6;
                                recoilTime = shotDelay;
                            }};

                            rotate = true;
                            rotateSpeed = 0.8f;

                            shootY = 80f / 4f;
                            shootX = -8f / 4f;

                            float x1 = -15f / 4f, x2 = -5 / 4f, x3 = 5f / 4f,
                                    move = 10f / 4f, y1 = 52 / 4f;

                            parts.addAll(
                   /* new RegionPart("-barrel"){{
                        under = true;
                        layerOffset = -0.0005f;
                        x = x1;
                        y = y1;
                        heatProgress = progress = PartProgress.recoil.mul(0).add(p -> Mathf.sin(p.recoil * Mathf.PI, 1, 1));
                        heatColor = WHPal.thurmixRed;
                        moveX = move;
                        recoilIndex = 0;
                    }},
                    new RegionPart("-barrel"){{
                        under = true;
                        layerOffset = -0.001f;
                        x = x2;
                        y = y1;
                        heatProgress = progress = PartProgress.recoil.mul(0).add(p -> Mathf.sin(p.recoil * Mathf.PI, 1, 1));
                        heatColor = WHPal.thurmixRed;
                        moveX = move;
                        recoilIndex = 1;
                    }},
                    new RegionPart("-barrel"){{
                        under = true;
                        layerOffset = -0.002f;
                        x = x3;
                        y = y1;
                        heatProgress = progress = PartProgress.recoil.mul(0).add(p -> Mathf.sin(p.recoil * Mathf.PI, 1, 1));
                        heatColor = WHPal.thurmixRed;
                        moveX = -move;
                        recoilIndex = 2;
                    }},
                    new RegionPart("-barrel"){{
                        under = true;
                        layerOffset = -0.0015f;
                        x = x2;
                        y = y1;
                        heatProgress = progress = PartProgress.recoil.mul(0).add(p -> Mathf.sin(p.recoil * Mathf.PI, 1, 1));
                        heatColor = WHPal.thurmixRed;
                        moveX = -move;
                        recoilIndex = 3;
                    }}*/
                                    new BarrelPart("-barrel") {{
                                        x = x2;
                                        y = y1;
                                        reloadProgress = heatProgress = progress = PartProgress.recoil;
                                    }}
                            );

                            bullet = new BasicBulletType(7f, 120, "circle") {{
                                lifetime = 420 / speed;
                                keepVelocity = false;
                                splashDamage = damage;
                                splashDamageRadius = 4 * 8f;
                                shieldDamageMultiplier = 1.5f;
                                width = height = 8;
                                trailWidth = width / 2.3f;
                                lightning = 1;
                                lightningDamage = 30;
                                lightningLength = 7;
                                lightningLengthRand = 7;
                                trailLength = 8;
                                shrinkX = shrinkY = 0;
                                trailColor = hitColor = frontColor = backColor = lightColor = lightningColor = WHPal.thurmixRed;
                                mixColorFrom = mixColorTo = hitColor;
                                shootEffect = new MultiEffect(
                                        WHFx.shootLine(10, 20),
                                        Fx.shootBig);
                                smokeEffect = Fx.hitLaserColor;
                                trailChance = 0.2f;
                                hitEffect = despawnEffect = new MultiEffect(
                                        new Effect(10, e -> {
                                            Draw.color(hitColor);
                                            stroke(3f * e.fout());
                                            WHLines.circle(e.x, e.y, splashDamageRadius * e.fin() + 3f);
                                        }),
                                        WHFx.generalExplosion(40, hitColor, 40, 8, false)
                                );
                                frontColor = Color.white;
                                hitSound = Sounds.none;
                            }};
                        }});

            }
        };

        airB5 = new WHUnitType("airB5") {
            {
                constructor = UnitTypes.poly.constructor;

                flying = true;
                speed = 0.8f;
                rotateSpeed = 0.9f;
                accel = 0.05f;
                drag = 0.017f;
                health = 26000;
                armor = 30;
                buildSpeed = 5f;
                buildBeamOffset = mineBeamOffset = 146 / 4f;
                engineOffset = 140f / 4f;
                engineSize = 7.8f;

                hitSize = 56;
                lowAltitude = true;

                outlineRadius = 3;
                outlineColor = WHPal.Outline;
                float engineSize = 2f;

                for (int a = 0; a < 5; a++) {
                    AncientEngine.addEngine(this, a * engineSize / 4f + 136f / 4f, -64f / 4f, 0, engineSize, true);
                }
                for (int b = 0; b < 10; b++) {
                    AncientEngine.addEngine(this, b * engineSize / 4f + 58f / 4f, -119f / 4f, 0, engineSize, true);
                }


                abilities.addAll(
                        new ContinueEnergyFieldAbility(100, 150, 150, 224, 10, 5) {{
                            y = 70 / 2f / 4f;
                            effectRadius = 10;
                            sectors = 6;
                            status = WHStatusEffects.radiation;
                            maxTargets = 4;
                            unitPierceCap = 5;
                            buildPierceCap = 2;
                            healPercent = 0.5f;
                            sameTypeHealMult = 0.6f;
                            color = WHPal.thurmixRed;
                        }},
                        new ShockAbility() {{
                            range = 200;
                            reload = 60 * 3;
                            bulletDamage = 400;
                            falloffCount = 8;
                            waveColor = WHPal.thurmixRed;
                        }},
                        new AdaptedHealAbility(1000, 60f * 8, 150) {{
                            selfHealReloadTime = 180;
                            selfHealAmount = 0.01f;
                            healEffect = WHFx.linePolyOut(60, WHPal.thurmixRed, 12, 3, 4, 0);
                            activeEffect = WHFx.linePolyOut(60, WHPal.thurmixRed, range, 3, 4, 0);
                        }},
                        new RepairBomb(500, 180, 150) {{
                            y = 70 / 2f / 4f;
                            effectRadius = 0;
                            healPercent = 3;
                            triLength = 28;
                            triWidth = 12f;
                            color = WHPal.thurmixRed;
                        }}
                );

                Weapon airBCannon = new Weapon(name("airB-cannon-mount")) {{
                    y = -2f / 4f;
                    x = 0;
                    reload = 200;
                    recoil = 2f;
                    rotate = true;
                    rotateSpeed = 0.5f;
                    shootSound = shootMalign;
                    velocityRnd = 0.15f;
                    inaccuracy = 2f;
                    shoot = new ShootAlternate(20 / 4f) {{
                        shots = 2;
                        firstShotDelay = 20;
                        shotDelay = 15f;
                    }};

                    shootY = 16 / 4f;

                    bullet = new MultiTrailBulletType(6, 200, name("pierce")) {{
                        splashDamage = damage * 0.7f;
                        splashDamageRadius = 7 * 8f;
                        shieldDamageMultiplier = 2;
                        lifetime = 320 / speed;
                        keepVelocity = false;
                        width = 10;
                        height = width * 2.4f;
                        weaveMag = 0.3f;
                        weaveScale = 12;
                        subTrailWidth = trailWidth = 2.5f;
                        trailLength = 10;
                        trailColor = hitColor = backColor = lightColor = lightningColor = WHPal.thurmixRed;
                        shootEffect = new MultiEffect(
                                Fx.shootSmallColor,
                                WHFx.hitSpark(20, WHPal.thurmixRed, 5, 20, 1, 5f));
                        smokeEffect = Fx.hitLaserColor;
                        hitEffect = WHFx.square(30, WHPal.thurmixRed, 4, 30, 4);
                        despawnEffect = new MultiEffect(
                                WHFx.sharpBlast(40, WHPal.thurmixRed, WHPal.thurmixRedDark, 40),
                                WHFx.linePolyOut(30, hitColor, 40, 4, 4, 0),
                                WHFx.square(30, WHPal.thurmixRed, 7, 50, 4.5f)
                        );
                        trailChance = 0.1f;
                        trailEffect = WHFx.square(30, WHPal.thurmixRed, 2, 10, 3f);
                        pierceCap = 2;
                        frontColor = Color.white;
                        hitSound = Sounds.none;
                    }};
                }};

                weapons.addAll(
                        new HealWeapon(name("airB-weapon-mount-2")) {{
                            y = 21 / 4f;
                            x = 112f / 4f;
                            reload = 60;
                            ejectEffect = Fx.none;
                            recoil = 2f;
                            shootSound = WHSounds.laser5;
                            inaccuracy = 0f;
                            shoot = new ShootHelix(4, 1) {{
                                shots = 3;
                                shotDelay = 10;
                            }};

                            rotate = true;
                            rotateSpeed = 1.5f;

                            shootY = 16 / 4f;

                            bullet = new CritBulletType(6f, 70) {{
                                homingPower = 0.08f;
                                lifetime = 250 / speed;
                                keepVelocity = true;
                                width = 7;
                                height = width * 3.5f;
                                trailWidth = 1.7f;
                                trailLength = 4;
                                trailColor = hitColor = backColor = lightColor = lightningColor = WHPal.thurmixRed;
                                shootEffect = Fx.shootSmallColor;
                                smokeEffect = Fx.hitLaserColor;
                                hitEffect = despawnEffect = new MultiEffect(
                                        WHFx.square(60, WHPal.thurmixRed, 5, 20, 4)
                                );
                                frontColor = Color.white;
                                hitSound = Sounds.none;

                                healPercent = 2.7f;
                                collidesTeam = true;
                            }};
                        }},
                        new WHPointDefenseWeapon(name("airB-weapon-mount-2")) {{
                            x = 52f / 4f;
                            y = -96f / 4f;
                            reload = 12;
                            targetInterval = 10f;
                            targetSwitchInterval = 15f;
                            shootSound = WHSounds.laser5;

                            bullet = new BulletType() {{
                                hitColor = WHPal.thurmixRed;
                                shootEffect = Fx.sparkShoot;
                                hitEffect = Fx.pointHit;
                                maxRange = 230;
                                damage = 120;
                            }};
                        }},
                        new Weapon(name("airB-weapon-mount-2")) {{
                            y = 80f / 4f;
                            x = 64f / 4f;
                            ejectEffect = Fx.none;
                            recoil = 2f;
                            shootSound = WHSounds.laser3;
                            velocityRnd = 0.15f;
                            inaccuracy = 2f;

                            shoot = new ShootSpread(2, 5) {{
                                shotDelay = 10;
                            }};

                            rotate = true;
                            rotateSpeed = 1.5f;

                            shootY = 16 / 4f;

                            reload = 50f;


                            bullet = new CritBulletType(4.5f, 135, "circle") {{
                                shieldDamageMultiplier = 2f;
                                pierceArmor = true;
                                shrinkY = shrinkX = 0;
                                splashDamage = 100;
                                splashDamageRadius = 5 * 8f;
                                followAimSpeed = 1.5f;
                                homingPower = 0.03f;
                                weaveMag = 0.1f;
                                weaveScale = 12;
                                lifetime = 260 / speed;
                                keepVelocity = true;
                                width = height = 10;
                                trailColor = hitColor = backColor = lightColor = lightningColor = WHPal.thurmixRed;
                                shootEffect = new MultiEffect(
                                        Fx.shootSmallColor,
                                        WHFx.linePolyOut(60, WHPal.thurmixRed, 8, 2, 4, 0),
                                        WHFx.hitSpark(20, WHPal.thurmixRed, 5, 20, 1, 5f));
                                trailRotation = true;
                                trailChance = 0.1f;
                                trailInterval = 5f;
                                trailEffect = WHFx.hitCircle(10, hitColor, hitColor, 1, 5, 12);
                                hitEffect = despawnEffect = new MultiEffect(
                                        WHFx.linePolyOut(60, WHPal.thurmixRed, 40, 3, 4, 0),
                                        WHFx.square(60, WHPal.thurmixRed, 8, 40, 5),
                                        WHFx.generalExplosion(60, hitColor, 40, 10, false)
                                );
                            }};
                        }},
                        copyAndMove(airBCannon, 85f / 4f, -39f / 4f)
                );
            }
        };


        airB4 = new WHUnitType("airB4") {
            {
                constructor = UnitTypes.mega.constructor;
                payloadCapacity = (3 * 3) * tilePayload;

                flying = true;
                speed = 1.2f;
                rotateSpeed = 1.5f;
                accel = 0.05f;
                drag = 0.017f;
                health = 12000;
                armor = 18f;
                buildSpeed = 4f;
                buildBeamOffset = mineBeamOffset = 68 / 4f;
                engineSize = -1;

                hitSize = 32;
                lowAltitude = true;

                outlineRadius = 3;
                outlineColor = WHPal.Outline;

                range = 250f;
                float engineSize = 1.8f;

                for (int a = 0; a < 10; a++) {
                    AncientEngine.addEngine(this, a * engineSize / 4f, (-126 - a * 0.5f) / 4f, 0, engineSize, true);
                }
                for (int b = 0; b < 5; b++) {
                    AncientEngine.addEngine(this, -b * engineSize / 4f + 75f / 4f, (-33 - b * 0.5f) / 4f, 60, engineSize, true);
                }


                abilities.addAll(
                        new Propeller(64 / 4f, -88 / 4f, 0, 2),
                        new Propeller(-64 / 4f, -88 / 4f, 0, 2),
                        new RepairFieldAbility(100, 60f * 2.5f, 70) {{
                            healEffect = WHFx.linePolyOut(60, WHPal.thurmixRed, 12, 3, 4, 0);
                            activeEffect = WHFx.linePolyOut(60, WHPal.thurmixRed, range, 3, 4, 0);
                        }},
                        new ShockAbility() {{
                            range = 100;
                            reload = 60 * 3;
                            bulletDamage = 120;
                            falloffCount = 8;
                            waveColor = WHPal.thurmixRed;
                        }}
                );

                weapons.addAll(
                        new HealWeapon(name("airB-weapon-mount-2")) {{
                            y = -49f / 4f;
                            x = 48f / 4f;
                            reload = 15;
                            ejectEffect = Fx.none;
                            recoil = 2f;
                            shootSound = WHSounds.kineticBlaster01;
                            inaccuracy = 1f;
                            shoot.shots = 3;
                            shoot.shotDelay = 5;
                            shoot.firstShotDelay = 10;

                            rotate = true;
                            rotateSpeed = 1.5f;

                            shootY = 16 / 4f;

                            bullet = new CritBulletType(6f, 50) {{
                                homingPower = 0.08f;
                                weaveMag = 0.3f;
                                weaveScale = 12;
                                lifetime = 250 / speed;
                                keepVelocity = true;
                                width = 7;
                                height = width * 3.5f;
                                trailColor = hitColor = backColor = lightColor = lightningColor = WHPal.thurmixRed;
                                shootEffect = Fx.shootSmallColor;
                                smokeEffect = Fx.hitLaserColor;
                                hitEffect = despawnEffect = new MultiEffect(
                                        WHFx.square(60, WHPal.thurmixRed, 5, 20, 4)
                                );
                                frontColor = Color.white;
                                hitSound = Sounds.none;

                                healPercent = 2.2f;
                                collidesTeam = true;
                            }};
                        }},
                        new Weapon(name("airB-weapon-mount-2")) {{
                            y = 32f / 4f;
                            x = 32f / 4f;
                            reload = 30;
                            ejectEffect = Fx.none;
                            recoil = 2f;
                            shootSound = WHSounds.laser5;
                            velocityRnd = 0.15f;
                            inaccuracy = 2f;

                            rotate = true;
                            rotateSpeed = 1.5f;

                            shootY = 16 / 4f;

                            bullet = new DelayedPointBulletType() {{
                                lifetime = 60;
                                damage = 146;
                                maxRange = range = 300;
                                width = 16f;
                                square = true;

                                Color c = hitColor = lightningColor = WHPal.thurmixRed.cpy();
                                shootEffect = WHFx.hitSpark(20, c, 10, 20, 1, 5f);
                                colors = new Color[]{c.a(0.3f), c.a(0.7f), c, Color.white};
                                hitEffect = despawnEffect = new MultiEffect(
                                        WHFx.linePolyOut(30, hitColor, 15, 3, 4, 0)
                                );
                            }};
                        }},
                        new HealConeWeapon(name(name + "-weapon2")) {{
                            x = 0f;
                            y = 68 / 4f;
                            shootY = 0;
                            shootCone = 30f;
                            rotate = true;
                            rotateSpeed = 0.5f;
                            bullet = new HealCone() {{
                                percentHeal = true;
                                healColor = WHPal.thurmixRed;
                                healPercent = 3;
                                lifetime = 240;
                                healAmount = 200;
                                findAngle = 40f;
                                findRange = 130f;
                            }};
                            reload = 300;
                            continuous = true;
                            recoil = 0;
                        }},
                        new Weapon(name("airB-cannon-mount")) {{
                            y = -2f / 4f;
                            x = 0;
                            reload = 140f;
                            recoil = 2f;
                            rotate = true;
                            rotateSpeed = 0.5f;
                            mirror = false;
                            shootSound = shootMalign;
                            velocityRnd = 0.15f;
                            inaccuracy = 2f;
                            shoot = new ShootAlternate(20 / 4f) {{
                                shots = 2;
                                firstShotDelay = 20;
                                shotDelay = 15f;
                            }};

                            shootY = 16 / 4f;

                            bullet = new MultiTrailBulletType(6, 150, name("pierce")) {{
                                splashDamage = damage;
                                splashDamageRadius = 5 * 8f;
                                lifetime = 300 / speed;
                                keepVelocity = false;
                                width = 10;
                                height = width * 2.4f;
                                weaveMag = 0.3f;
                                weaveScale = 12;
                                subTrailWidth = trailWidth = 2.5f;
                                trailLength = 10;
                                trailColor = hitColor = backColor = lightColor = lightningColor = WHPal.thurmixRed;
                                shootEffect = new MultiEffect(
                                        Fx.shootSmallColor,
                                        WHFx.hitSpark(20, WHPal.thurmixRed, 5, 20, 1, 5f));
                                smokeEffect = Fx.hitLaserColor;
                                hitEffect = WHFx.square(30, WHPal.thurmixRed, 4, 30, 4);
                                despawnEffect = new MultiEffect(
                                        WHFx.sharpBlast(40, WHPal.thurmixRed, WHPal.thurmixRedDark, 40),
                                        WHFx.linePolyOut(30, hitColor, 40, 4, 4, 0),
                                        WHFx.square(30, WHPal.thurmixRed, 7, 50, 4.5f)
                                );
                                trailChance = 0.1f;
                                trailEffect = WHFx.square(30, WHPal.thurmixRed, 2, 10, 3f);
                                pierceCap = 3;
                                frontColor = Color.white;
                                hitSound = Sounds.none;
                            }};
                        }}
                );
            }
        };

        airB3 = new WHUnitType("airB3") {
            {
                constructor = UnitTypes.mega.constructor;
                defaultCommand = UnitCommand.repairCommand;

                mineTier = 3;
                mineSpeed = 4f;
                mineItems = SeqF.with(WHItems.kellexItems);
                health = 1800;
                armor = 6f;
                speed = 2f;
                accel = 0.06f;
                drag = 0.017f;
                lowAltitude = true;
                flying = true;
                engineOffset = 36 / 4f;
                hitSize = 16.05f;
                engineSize = 7f;
                payloadCapacity = (2 * 2) * tilePayload;

                buildSpeed = 3.5f;
                buildBeamOffset = mineBeamOffset = 35 / 4f;
                isEnemy = false;

                outlineRadius = 3;
                outlineColor = WHPal.Outline;
                weapons.addAll(
                        new HealWeapon(name(name + "-weapon1")) {{
                            top = false;
                            x = 0;
                            y = -20 / 4f;
                            reload = 60;
                            ejectEffect = Fx.none;
                            recoil = 2f;
                            shootSound = WHSounds.kineticBlaster01;
                            velocityRnd = 0.12f;
                            inaccuracy = 2f;
                            alternate = true;
                            rotate = false;
                            mirror = false;
                            shootY = 0;

                            shoot = new ShootSpread(4, 90) {
                                @Override
                                public void shoot(int totalShots, BulletHandler handler) {
                                    float angle = 45f;
                                    for (int i = 0; i < shots; i++) {
                                        float angleOffset = i * spread - (shots - 1) * spread / 2f + angle;
                                        handler.shoot(0, 0, angleOffset, firstShotDelay + shotDelay * i);
                                    }
                                }

                                {
                                    shotDelay = 5f;
                                }
                            };

                            bullet = new CritBulletType(8f, 70) {{

                                weaveMag = 0.5f;
                                weaveScale = 7;
                                lifetime = 240 / speed;
                                keepVelocity = false;
                                width = 8;
                                height = width * 2;
                                trailWidth = 1.6f;
                                trailLength = 8;
                                trailColor = hitColor = backColor = lightColor = lightningColor = WHPal.thurmixRed;
                                shootEffect = new MultiEffect(
                                        WHFx.shootLine(10, 15),
                                        WHFx.square(15f, WHPal.thurmixRedLight, 3, 20, 4)
                                );
                                smokeEffect = Fx.hitLaserColor;
                                hitEffect = despawnEffect = new MultiEffect(
                                        WHFx.linePolyOut(30, hitColor, 16, 3f, 4, 0),
                                        WHFx.square(30, WHPal.thurmixRed, 4, 30, 8)
                                );
                                frontColor = WHPal.thurmixRed;
                                hitSound = Sounds.none;

                                healPercent = 1f;
                                collidesTeam = true;
                                followAimSpeed = 12;
                                homingPower = 0.02f;
                                homingDelay = 3f;
                            }};
                        }},
                        new HealConeWeapon(name(name + "-weapon2")) {{
                            x = 0f;
                            y = 46 / 8f;
                            shootY = 0;
                            shootCone = 30f;
                            rotate = true;
                            rotateSpeed = 0.5f;
                            bullet = new HealCone() {{
                                percentHeal = false;
                                healColor = WHPal.thurmixRed;
                                lifetime = 150;
                                healPercent = 0.0f;
                                healAmount = 80;
                                findAngle = 30f;
                                findRange = 100;
                            }};
                            reload = 300;
                            continuous = true;
                            recoil = 0;
                        }},
                        new Weapon(name(name + "-weapon3")) {{
                            shootSound = WHSounds.laser3;
                            reload = 140;
                            x = y = 0f;
                            shootY = 46 / 8f;
                            mirror = rotate = false;
                            shoot.firstShotDelay = 30;
                            parentizeEffects = true;
                            bullet = new LightingLaserBulletType(100) {{
                                recoil = 0.3f;
                                chargeEffect = WHFx.genericCharge(30, WHPal.thurmixRed, 5, 30).followParent(true);
                                lifetime = 45f;
                                healPercent = 7;
                                collidesTeam = true;
                                length = 150;
                                sideAngle = 140;
                                sideLength = 14f;
                                Color color = lightningColor = WHPal.thurmixRed.cpy();
                                colors = new Color[]{color.a(0.4f), color.a(0.7f), color, Color.white};
                            }};
                            shootStatus = StatusEffects.slow;
                            shootStatusDuration = shoot.firstShotDelay;
                        }}
                );
            }
        };

        airB2 = new WHUnitType("airB2") {
            {
                constructor = UnitTypes.poly.constructor;
                defaultCommand = UnitCommand.rebuildCommand;

                flying = true;
                drag = 0.05f;
                speed = 2.6f;
                rotateSpeed = 15f;
                accel = 0.1f;
                range = 130f;
                health = 800;
                armor = 3f;
                buildSpeed = 0.9f;
                buildBeamOffset = mineBeamOffset = 18 / 4f;
                engineOffset = 6.5f;
                trailLength = 10;

                hitSize = 12f;
                lowAltitude = true;

                outlineRadius = 3;
                outlineColor = WHPal.Outline;
                mineTier = 2;
                mineSpeed = 3f;
                mineItems = SeqF.with(WHItems.kellexItems);

                abilities.add(
                        new RepairFieldAbility(50, 60f * 6, 45) {{
                            healEffect = WHFx.linePolyOut(60, WHPal.thurmixRed, range, 3, 4, 0);
                            activeEffect = WHFx.linePolyOut(60, WHPal.thurmixRed, 12f, 3, 4, 0);
                        }}
                );

                weapons.add(new HealWeapon(name(name + "-weapon1")) {{
                    top = false;
                    y = 0;
                    x = 31f / 4f;
                    reload = 12;
                    ejectEffect = Fx.none;
                    recoil = 2f;
                    shootSound = WHSounds.kineticBlaster01;
                    velocityRnd = 0.15f;
                    inaccuracy = 3f;
                    alternate = true;
                    rotate = false;

                    shootY = 0;

                    bullet = new BasicBulletType(8f, 40) {{
                        homingPower = 0.08f;
                        weaveMag = 0.3f;
                        weaveScale = 12;
                        lifetime = 220 / 8f;
                        keepVelocity = false;
                        width = 8;
                        height = width * 2;
                        trailWidth = 1.6f;
                        trailLength = 8;
                        trailColor = hitColor = backColor = lightColor = lightningColor = WHPal.thurmixRed;
                        shootEffect = Fx.shootSmallColor;
                        smokeEffect = Fx.hitLaserColor;
                        hitEffect = despawnEffect = new MultiEffect(
                                WHFx.linePolyOut(30, hitColor, 25, 3, 4, 0),
                                WHFx.square(30, WHPal.thurmixRed, 4, 30, 4)
                        );
                        frontColor = Color.white;
                        hitSound = Sounds.none;

                        healPercent = 1.5f;
                        collidesTeam = true;
                    }};
                }});
            }
        };

        airB1 = new WHUnitType("airB1") {
            {
                constructor = UnitTypes.mono.constructor;
                defaultCommand = UnitCommand.mineCommand;

                flying = true;
                drag = 0.06f;
                accel = 0.12f;
                speed = 1.8f;
                health = 400;
                engineSize = 1.8f;
                engineOffset = 25 / 4f;
                itemCapacity = 70;
                range = 50f;
                isEnemy = false;
                controlSelectGlobal = false;

                outlineRadius = 3;
                outlineColor = WHPal.Outline;
                mineTier = 3;
                mineSpeed = 3.5f;
            }
        };


        tankAG = new SuperHeavyUnitType("tankAG") {
            {
                constructor = ElevationMoveUnit::create;

                health = 180 * 1000f;
                speed = 0.8f;
                hitSize = 70;
                armor = 75;
                rotateSpeed = 0.6f;

                engineOffset = 18;
                engineSize = 7;

                lowAltitude = true;
                hovering = true;
                canDrown = false;
                squareShape = true;
                faceTarget = false;

                useEngineElevation = false;

                outlineRadius = 3;
                outlineColor = WHPal.Outline;

                moveSound = Sounds.loopExtract;
                moveSoundVolume = 0.25f;
                moveSoundPitchMin = 0.7f;
                moveSoundPitchMax = 1.5f;

                abilities.add(
                        new EllipseForceFieldAbility(70, 100, 1500 / 60f, 15000, 60 * 60, 0.5f, 40) {{
                            Regen = true;
                        }});
                abilities.add(new ShieldRegenFieldAbility(500, 5000, 180, 220));
                abilities.add(new AdaptedHealAbility(1000, 180, 220, WHPal.ShootOrangeLight));
                abilities.add(
                        new ShockAbility() {{
                            range = 300;
                            reload = 60 * 5;
                            bulletDamage = 1000;
                        }});

                for (float f : new float[]{0, 1}) {
                    abilities.add(
                            new MoveEffectAbility() {{
                                minVelocity = f;
                                interval = 12 - f * 2;
                                parentizeEffects = true;
                                effect = new MultiEffect(
                                        new ParticleEffect() {{
                                            particles = 2;
                                            sizeFrom = 16;
                                            lifetime = 30;
                                            sizeInterp = Interp.pow5In;
                                            interp = Interp.pow5Out;
                                            length = 70;
                                            layer = 60;
                                            colorFrom = Pal.gray.cpy().a(0.8f);
                                            colorTo = Color.white.cpy().a(0.1f);
                                        }},
                                        new ParticleEffect() {{
                                            particles = 3;
                                            sizeFrom = 20;
                                            lifetime = 30;
                                            sizeInterp = Interp.pow5In;
                                            interp = Interp.pow5Out;
                                            length = 60;
                                            layer = 60;
                                            colorFrom = Pal.gray.cpy().a(0.8f);
                                            colorTo = Color.white.cpy().a(0.1f);
                                        }}
                                );
                            }});
                }
                parts.addAll(new HoverPart() {
                    {
                        layerOffset = -0.01f;
                        mirror = true;
                        x = 109 / 4f;
                        y = 229 / 4f;
                        radius = 35;
                        color = WHPal.ShootOrange;
                        phase = 100;
                        stroke = 6;
                    }
                });

                parts.addAll(new HoverPart() {
                    {
                        layerOffset = -0.01f;
                        mirror = true;
                        x = 168 / 4f;
                        y = -232 / 4f;
                        radius = 35;
                        color = WHPal.ShootOrange;
                        phase = 100;
                        stroke = 6;
                    }
                });

                for (int i = 0; i < 15; i++) {
                    AncientEngine.addEngine(this, 67 / 4f + i * 2 / 4f, -270 / 4f, 0, 2, true);
                    AncientEngine.addEngine(this, 146 / 4f, 33 / 4f + i * 2 / 4f, 90, 2, true);
                }

                weapons.add(new Weapon(name("tankAG-doom-laser-weapon")) {

                    {
                        reload = 2000;
                        x = y = 0;
                        rotate = true;
                        predictTarget = false;
                        rotateSpeed = 100;
                        mirror = false;
                        inaccuracy = 0.0F;

                        shootWarmupSpeed = 0.008f;
                        minWarmup = 0.98f;

                        heatColor = WHPal.ShootOrange.cpy();

                        bullet = new DoomLaserBulletType() {{
                            lifetime = 500;
                            damage = 1000;
                            splashDamage = 600;
                            damageInterval = 6;

                            buildingDamageMultiplier = 1.25f;

                            width = 40;
                            splashDamageRadius = width * 1.3f;
                            fixedAngle = 110;
                            sideAngle = 80f;
                            sideLength = 100;
                            triSize = 100;

                            speed = 0.45f;

                            trailLength = 20;

                            homingDelay = 120;
                            homingPower = 0.1f;
                            followAimSpeed = 0.5f;

                            shake = 10;

                            Color c = trailColor = lightningColor = hitColor = WHPal.ShootOrange.cpy();
                            colors = new Color[]{c.a(0.4f), c.a(0.7f), c, Pal.coalBlack};

                            shootEffect = new MultiEffect(
                                    WHFx.generalExplosion(120, hitColor, splashDamageRadius, 20, true),
                                    WHFx.trailCircleHitSpark(120, hitColor, 10, splashDamageRadius, 2, 15)
                            );

                            despawnEffect = hitEffect = new MultiEffect(
                                    WHFx.hitCircle(15, hitColor, Color.lightGray, 6, 80, 8),
                                    WHFx.hitSpark(20, hitColor, 6, 80, 1.5f, 10)
                            );
                        }};

                    }

                    @Override
                    public float range() {
                        return 450;
                    }

                    @Override
                    public void update(Unit unit, WeaponMount mount) {
                        super.update(unit, mount);

                        boolean can = unit.canShoot();
                        float warmupTarget = (can && mount.shoot && mount.reload <= 0.0001f) ? 1f : 0f;
                        if (linearWarmup) {
                            mount.warmup = Mathf.approachDelta(mount.warmup, warmupTarget, shootWarmupSpeed);
                        } else {
                            mount.warmup = Mathf.lerpDelta(mount.warmup, warmupTarget, shootWarmupSpeed);
                        }
                    }

                    @Override
                    protected void bullet(Unit unit, WeaponMount mount, float xOffset, float yOffset, float angleOffset, Mover mover) {
                        if (!unit.isAdded()) return;

                        Tmp.v6.set(mount.aimX, mount.aimY).sub(unit);
                        Tmp.v1.set(mount.aimX, mount.aimY).sub(unit).nor().scl(Math.min(Tmp.v6.len(), range())).add(unit);

                        mount.charging = false;
                        float
                                bulletX = Tmp.v1.x,
                                bulletY = Tmp.v1.y,
                                shootAngle = bulletRotation(unit, mount, bulletX, bulletY) + angleOffset,
                                lifeScl = bullet.scaleLife ? Mathf.clamp(Mathf.dst(bulletX, bulletY, mount.aimX, mount.aimY) / bullet.range) : 1f,
                                angle = shootAngle + Mathf.range(inaccuracy + bullet.inaccuracy);

                        Entityc shooter = unit.controller() instanceof MissileAI ai ? ai.shooter : unit; //Pass the missile's shooter down to its bullets
                        mount.bullet = bullet.create(unit, shooter, unit.team, bulletX, bulletY, angle, -1f, (1f - velocityRnd) + Mathf.random(velocityRnd) + extraVelocity, lifeScl, null, mover, mount.aimX, mount.aimY, mount.target);
                        handleBullet(unit, mount, mount.bullet);

                        if (!continuous) {
                            shootSound.at(bulletX, bulletY, Mathf.random(soundPitchMin, soundPitchMax), shootSoundVolume);
                        } else {
                            initialShootSound.at(bulletX, bulletY, Mathf.random(soundPitchMin, soundPitchMax), shootSoundVolume);
                        }

                        bullet.shootEffect.at(bulletX, bulletY, angle, bullet.hitColor, unit);
                        bullet.smokeEffect.at(bulletX, bulletY, angle, bullet.hitColor, unit);

                        unit.vel.add(Tmp.v1.trns(shootAngle + 180f, bullet.recoil));
                        Effect.shake(shake, shake, bulletX, bulletY);
                        mount.recoil = 1f;
                        if (recoils > 0) {
                            mount.recoils[mount.barrelCounter % recoils] = 1f;
                        }
                        mount.heat = 1f;
                    }

                    @Override
                    public void draw(Unit unit, WeaponMount mount) {
                        float z = Draw.z();
                        Tmp.v1.trns(unit.rotation, y);
                        float f = 1f - mount.reload / reload;
                        float rad = 10;
                        float f1 = Mathf.curve(f, 0.4F, 1.0F);
                        Draw.z(Layer.bullet);
                        Draw.color(heatColor);

                        rand.setSeed(unit.id);

                        float range = 60;
                        float in = 1 - mount.warmup;

                        Tmp.v6.set(mount.aimX, mount.aimY).sub(unit);
                        Tmp.v2.set(mount.aimX, mount.aimY).sub(unit).nor().scl(Math.min(Tmp.v6.len(), range())).add(unit);
                        float angle1 = unit.angleTo(mount.aimX, mount.aimY) - 180 + rand.random(-20, 20);

                        Lines.stroke((2f + Mathf.absin(Time.time + 4.0F, 8.0F, 1.5F)) * f1 * mount.warmup, heatColor);

                        if (mount.reload <= 0.0001f) {
                            for (int i = 1; i < 4; i++) {
                                float cur = Mathf.clamp(1 - Interp.smooth.apply(Mathf.curve(3 * mount.warmup, i - 1, i)));
                                Tmp.v3.trns(angle1, (range * 3 * cur)).add(Tmp.v2);
                                float a = rand.random(0, 90), b = rand.random(20, 40);
                                float radius = (rad * 3 + (i / 3f) * 0.2f * range + i * 0.2f * range);
                                arc(Tmp.v3.x, Tmp.v3.y, radius, (b + i * 10) / 360f, a + Time.time % 360 * i);
                                arc(Tmp.v3.x, Tmp.v3.y, radius, (b + i * 10) / 360f, a - Time.time % 360 * i + 180);
                            }
                        }

                        for (int i = 0; i < 8; i++) {
                            float angle = i * 360 / 8f + 360 * mount.warmup * f1;
                            Tmp.v4.trns(angle, (rad * 2.5f + 3 * Mathf.sin(Time.time, 0.3f) * f1) * mount.warmup + range * in)
                                    .add(Tmp.v2);
                            Lines.lineAngle(Tmp.v4.x, Tmp.v4.y, angle, 7 * Mathf.absin(Time.time, 5 + i, 1));
                        }

                        Lines.stroke((2f + Mathf.absin(Time.time + 4.0F, 8.0F, 1.5F)) * f1, heatColor);

                        arcProcessFlip(Tmp.v2.x, Tmp.v2.y, rad * f1 + 5 * Mathf.sin(Time.time, 0.3f), Time.time, 20);

                        for (int i = 0; i < 4; i++) {
                            float angle = i * 90 + Time.time % 360;
                            Tmp.v3.trns(angle, rad + 3 * Mathf.sin(Time.time, 0.3f) * f1 * mount.warmup).add(Tmp.v2);
                            Lines.lineAngle(Tmp.v3.x, Tmp.v3.y, angle, 8);
                        }

                        Draw.color(heatColor);
                        Draw.z(z);
                    }

                });

                weapons.add(new Weapon(name("small-cannon")) {
                                {
                                    x = 140 / 4f;
                                    y = 117 / 4f;

                                    shootY = 64 / 4f;
                                    reload = 40;
                                    rotate = true;
                                    mirror = true;
                                    rotateSpeed = 1.5F;
                                    shootSound = shootMissile;
                                    recoil = 2.0F;
                                    shoot = new ShootAlternate() {
                                        {
                                            spread = 30 / 4f;
                                            shots = 2;
                                            shotDelay = 10;
                                            firstShotDelay = 15f;
                                        }
                                    };

                                    parentizeEffects = true;

                                    bullet = new LightingLaserBulletType(200) {{
                                        recoil = 0.15f;
                                        Color color = hitColor = lightningColor = WHPal.ShootOrange.cpy();
                                        chargeEffect = WHFx.genericCharge(shoot.firstShotDelay, hitColor, 5, 30).followParent(true);
                                        lifetime = 30;
                                        length = 350;
                                        width = 25;
                                        pierceCap = 5;
                                        sideAngle = 90;
                                        sideLength = 15;
                                        colors = new Color[]{color.a(0.4f), color.a(0.7f), color, Color.white};
                                    }};
                                }

                                @Override
                                protected void shoot(Unit unit, WeaponMount mount, float shootX, float shootY, float rotation) {
                                    unit.apply(shootStatus, shootStatusDuration);

                                    if (shoot.firstShotDelay > 0) {
                                        mount.charging = true;
                                        shoot.shoot(mount.barrelCounter, (xOffset, yOffset, angle, delay, mover) -> {
                                            chargeSound.at(xOffset + shootX, yOffset + shootY, Mathf.random(soundPitchMin, soundPitchMax));
                                            bullet.chargeEffect.at(xOffset + shootX, yOffset + shootY, rotation, unit);
                                        });
                                    }

                                    shoot.shoot(mount.barrelCounter, (xOffset, yOffset, angle, delay, mover) -> {
                                        //this is incremented immediately, as it is used for total bullet creation amount detection
                                        mount.totalShots++;
                                        int barrel = mount.barrelCounter;
                                        if (delay > 0f) {
                                            Time.run(delay, () -> {
                                                //hack: make sure the barrel is the same as what it was when the bullet was queued to fire
                                                int prev = mount.barrelCounter;
                                                mount.barrelCounter = barrel;
                                                bullet(unit, mount, xOffset, yOffset, angle, mover);
                                                mount.barrelCounter = prev;
                                            });
                                        } else {
                                            bullet(unit, mount, xOffset, yOffset, angle, mover);
                                        }
                                    }, () -> mount.barrelCounter++);
                                }
                            }
                );

                weapons.add(new Weapon(name("tankAG-weapon1")) {
                    {
                        reload = 90;
                        recoil = 2;
                        x = 167 / 4f;
                        y = -106 / 4f;
                        shootY = 24 / 4f;

                        mirror = true;
                        rotateSpeed = 1;
                        rotate = true;

                        shootSound = shootLaser;

                        bullet = new MultiTrailBulletType(8, 500, name("pierce")) {{

                            width = 12;
                            height = width * 2.5f;

                            lifetime = 420 / speed;//360
                            keepVelocity = false;
                            splashDamage = damage;
                            splashDamageRadius = 64f;
                            frontColor = WHPal.ShootOrangeLight;
                            lightningColor = lightColor = hitColor = trailColor = backColor = WHPal.ShootOrange;

                            lightning = 3;
                            lightningLength = 6;
                            lightningLengthRand = 8;
                            lightningDamage = 35f;

                            hittable = false;

                            offset = 1;
                            subTrails = 3;
                            trailLength = 12;
                            subTrailWidth = 1.5f;
                            trailWidth = width / 3f;

                            shootEffect = new MultiEffect(
                                    shootBigColor,
                                    WHFx.linePolyOut(30, hitColor, 4, 2, 6, 0),
                                    linePolyOut(15, hitColor, 40, 2, 6, 0).startDelay(15f)
                            );

                            hitEffect = new MultiEffect(
                                    WHFx.trailCircleHitSpark(30, hitColor, 12, 70, 1.5f, 10f),
                                    WHFx.hitPoly(30, hitColor, hitColor, 10, 64, 5, 6, 45),
                                    WHFx.generalExplosion(10, hitColor, splashDamageRadius * 0.45f, 6, true),
                                    WHFx.instHit(hitColor, true, 3, splashDamageRadius)
                            );

                            despawnEffect = new MultiEffect(
                                    WHFx.instRotation(60, hitColor, splashDamageRadius * 1.5f, 45, true),
                                    WHFx.generalExplosion(20, hitColor, splashDamageRadius, 6, false)
                            );

                            fragBullets = 5;
                            fragBullet = new CritBulletType(3, 150) {{
                                width = height = 14;
                                shrinkX = shrinkY = 1;
                                trailLength = 5;
                                trailWidth = 2;
                                drag = 0.02f;
                                lifetime = 32;
                                splashDamage = damage;
                                splashDamageRadius = 40;
                                frontColor = lightningColor = lightColor = hitColor = trailColor = backColor = WHPal.ShootOrange;

                                hitEffect = despawnEffect = new MultiEffect(
                                        WHFx.generalExplosion(10, hitColor, splashDamageRadius, 5, false),
                                        WHFx.instRotation(30, hitColor, splashDamageRadius * 0.8f, 90, false),
                                        WHFx.hitPoly(30, hitColor, hitColor, 5, splashDamageRadius, 4, 5, 45),
                                        WHFx.trailCircleHitSpark(30, hitColor, 5, splashDamageRadius, 1f, 6)
                                );
                            }};

                        }};

                    }
                });

                weapons.add(new Weapon(name("tankAG-weapon2")) {
                    {
                        reload = 60;
                        recoil = 2;
                        x = 0;
                        y = 115 / 4f;
                        shootY = 77 / 4f;

                        shoot = new ShootAlternate() {
                            {
                                barrels = 2;
                                spread = 46 / 4f;
                                shots = 8;
                                shotDelay = 4;
                            }
                        };

                        mirror = false;
                        rotateSpeed = 2;
                        rotate = true;
                        inaccuracy = 3;

                        shootSound = shootSpectre;
                        ejectEffect = Fx.casing4;

                        bullet = new CritBulletType(10, 120) {
                            {
                                width = 12;
                                height = width * 3;
                                spin = 2;

                                trailLength = 5;
                                trailWidth = 2.7f;

                                pierceCap = 2;
                                splashDamage = damage;
                                splashDamageRadius = 32;
                                lifetime = 320 / speed;
                                hitSound = explosion;
                                shootEffect = shootTitan;
                                smokeEffect = shootBigSmoke;
                                frontColor = WHPal.ShootOrangeLight;
                                hitColor = backColor = lightColor = trailColor = WHPal.ShootOrange;

                                hitEffect = new MultiEffect(
                                        WHFx.trailHitSpark(30f, hitColor, 4, 40, 1.5f, 10f)
                                );
                                despawnEffect = new MultiEffect(
                                        WHFx.instHit(hitColor, true, 2, 40),
                                        WHFx.generalExplosion(10, hitColor, 30, 10, true));
                            }
                        };
                    }
                });

                weapons.add(new Weapon(name("tankAG-weapon3")) {
                    {
                        reload = 15;
                        recoil = 2;
                        recoilTime = 12;
                        mirror = false;
                        x = 0;
                        y = -114 / 4f;

                        shootY = 218 / 4f;

                        rotate = true;
                        rotateSpeed = 0.7f;
                        shootCone = 15;
                        xRand = 0.3f;
                        inaccuracy = 2;
                        shootSound = shootSmite;
                        shake = 1.5f;
                        layerOffset = 0.02F;
                        recoils = 2;
                        cooldownTime = 120;
                        shoot = new ShootAlternate() {{
                            barrels = 2;
                            spread = 106 / 4f;
                        }};

                        ejectEffect = none;
                        velocityRnd = 0.06f;
                        parts.add(new RegionPart("-barrel-l") {
                            {
                                moveY = -80 / 4f;
                                under = true;
                                recoilIndex = 0;
                                progress = heatProgress = PartProgress.recoil;
                            }
                        }, new RegionPart("-barrel-r") {
                            {
                                moveY = -80 / 4f;
                                recoilIndex = 1;
                                under = true;
                                progress = heatProgress = PartProgress.recoil;
                            }
                        });
                        bullet = new TrailFadeBulletType(20, 1000, name("pierce")) {
                            {
                                tracerUpdateSpacing = 0.3f;
                                hitBlinkTrail = false;
                                despawnBlinkTrail = false;
                                tracers = 1;

                                buildingDamageMultiplier = 0.5f;

                                lifetime = 550 / speed;//500

                                width = 18;
                                height = width * 2.5f;
                                hitSize = 20f;

                                trailLength = 12;
                                trailWidth = 4;

                                keepVelocity = false;
                                absorbable = false;
                                pierce = true;
                                trailColor = frontColor = backColor = lightColor = hitColor = lightningColor = WHPal.ShootOrange;
                                pierceArmor = true;
                                pierceBuilding = true;
                                pierceCap = 3;

                                splashDamageRadius = 56;
                                splashDamage = damage / 2;

                                shootEffect = WHFx.instShoot(hitColor, hitColor);

                                hitEffect = new MultiEffect(
                                        WHFx.trailHitSpark(30f, hitColor, 5, splashDamageRadius, 2f, 10f),
                                        WHFx.generalExplosion(10, hitColor, splashDamageRadius, 10, false),
                                        WHFx.sharpBlast(30, WHPal.ShootOrange, WHPal.ShootOrange, splashDamageRadius * 0.7f));
                                despawnEffect = new MultiEffect(
                                        WHFx.circleOut(30, hitColor, splashDamageRadius),
                                        WHFx.instRotation(30, hitColor, splashDamageRadius + 20f, 45, false)
                                );

                                fragOnHit = true;
                                fragBullets = 1;
                                fragBullet = new SizeDamageBullet() {
                                    {
                                        sizeDamageCreate.lightning = 1;
                                        sizeDamageCreate.lightningDamage = 12;
                                        sizeDamageCreate.lightningLength = 10;
                                        damageInterp = Interp.linear;

                                        lifetime = 20;
                                        maxDamageMultiple = 4;
                                        hitSizeDamage = 100;
                                        maxHitSizeScale = 4 * 8 * 8;
                                        hitSizeLightingScale = 4;
                                        splashDamageRadius = 40;

                                        hitColor = lightningColor = trailColor = WHPal.ShootOrange;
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
                                        float size = Math.min(s.hitSize() / 2, 15);
                                        if (Mathf.chance(0.32) || data.size < 8) {
                                            float sd = Mathf.random(size * 2f, size * 4);
                                            WHFx.shuttle(30, hitColor, hitColor, true, 1, 1)
                                                    .at(s.getX() + Mathf.range(size), s.getY() + Mathf.range(size), Mathf.chance(0.5) ? 45 : 135, hitColor, sd);
                                        }
                                    }
                                };
                            }

                        };
                    }
                });
            }
        };

        tankA4 = new TankA4UnitType("tankA4") {{

            hitSize = 80;
            speed = 0.45f;
            rotateSpeed = 0.5f;
            health = 160000;
            armor = 50;
            itemCapacity = 0;
            floorMultiplier = 0.1f;
            targetAir = false;

            outlineRadius = 3;
            outlineColor = WHPal.Outline;

            tankMoveVolume *= 1.5f;
            tankMoveSound = Sounds.tankMoveHeavy;

            float lx = 224, ly = 300;

            treadFrames = 32;
            treadPullOffset = 32 * 2;
            treadRects = new Rect[]{
                    new Rect(68 - lx, 64 + 16 - ly, 92, 448),
                    new Rect(18 - lx, 128 + 64 - ly, 50, 288)};


            DrawPart.PartProgress
                    pg1 = DrawPart.PartProgress.warmup.compress(0, 0.25f),
                    pg2 = DrawPart.PartProgress.warmup.compress(0.25f, 0.75f),
                    pg3 = DrawPart.PartProgress.warmup.compress(0.75f, 1f);

            deployParts.addAll(
                    new RegionPart("-side-1") {
                        {
                            x = -109 / 4f;
                            y = -36 / 4f;

                            mirror = true;
                            layer = Layer.groundUnit - 0.01f;

                            progress = pg2;
                            colorTo = Color.white;
                            color = new Color(1f, 1f, 1f, 0f);

                            moves.add(new PartMove(pg1, 0f, 0, -45));

                            moves.add(new PartMove(pg2, -89 / 4f, -45f / 4f, 0f));
                            moves.add(new PartMove(pg2.apply(pg3.inv(),
                                    (a, b) -> (Mathf.sin(Time.time, 5, 1) + Mathf.sin(Time.time / 2, 12, 1)) * a * b),
                                    1 / 4f, 0f, 0f));
                        }
                    },
                    new RegionPart("-side-2") {
                        {
                            x = -161 / 4f;
                            y = -26 / 4f;
                            mirror = true;
                            layer = Layer.groundUnit - 0.01f;
                            progress = pg1;
                            colorTo = Color.white;
                            color = new Color(1f, 1f, 1f, 0f);

                            moves.add(new PartMove(pg2, -80f / 4f, 0f, 0f));
                            moves.add(new PartMove(pg2.apply(pg3.inv(),
                                    (a, b) -> (Mathf.sin(Time.time, 5, 1) + Mathf.sin(Time.time / 2, 12, 1)) * a * b),
                                    1 / 4f, 0f, 0f));
                        }
                    },
                    new RegionPart("-side-3") {
                        {
                            x = -98 / 4f;
                            y = 66 / 4f;

                            moves.add(new PartMove(pg1, -111 / 4F, 149 / 4f, 0f));

                            mirror = true;
                            layer = Layer.groundUnit - 0.01f;
                            progress = DrawPart.PartProgress.warmup;
                            color = new Color(1f, 1f, 1f, 0f);
                            colorTo = Color.white;
                        }
                    });

            immunities.addAll(WHStatusEffects.palsy, WHStatusEffects.powerReduce2);

            abilities.add(
                    new PcShieldArcAbility() {{
                        whenShooting = false;
                        y = 175 / 8f;
                        radius = 80;
                        max = 20000;
                        regen = 1400 / 60f;
                        cooldown = 55 * 60f;
                        angle = 110;
                        width = 10f;
                        chanceDeflect = 0.15f;
                    }}
            );


            weapons.add(new MarkWeapon(name("tankA4-weapon1")) {
                {
                    reload = 360;
                    x = 0;
                    y = 0;
                    range = 580;
                    shootY = 246 / 4f;
                    cooldownTime = 180;
                    heatColor = WHPal.Heat;
                    layerOffset = 0.006f;
                    rotate = true;
                    rotateSpeed = 0.4f;
                    recoil = 6;
                    recoilTime = 240;
                    recoils = 3;
                    mirror = false;
                    targetAir = false;
                    shootSound = shootTank;
                    shake = 6;
                    shoot = new ShootAlternate() {{
                        shots = 3;
                        barrels = 3;
                        spread = 59 / 4f;
                        shotDelay = 30;
                        firstShotDelay = 30f;
                    }};

                    DrawPart.PartProgress
                            rc1 = DrawPart.PartProgress.recoil.inv().compress(0f, 0.15f),
                            rc2 = DrawPart.PartProgress.recoil.inv().compress(0.15f, 0.3f),
                            rc3 = DrawPart.PartProgress.recoil.inv().compress(0.3f, 0.45f),
                            rc4 = DrawPart.PartProgress.recoil.inv().compress(0.45f, 0.6f);

                    DrawPart.PartProgress
                            re1 = DrawPart.PartProgress.recoil.inv().compress(0.5f, 0.65f),
                            re2 = DrawPart.PartProgress.recoil.inv().compress(0.65f, 0.8f),
                            re3 = DrawPart.PartProgress.recoil.inv().compress(0.8f, 0.9f);

                    parts.addAll(
                            new RegionPart("-barrel-1") {
                                {
                                    moveY = -80 / 4f;
                                    under = true;
                                    recoilIndex = 0;
                                    progress = heatProgress = PartProgress.recoil;
                                }
                            }, new RegionPart("-barrel-2") {
                                {
                                    moveY = -80 / 4f;
                                    recoilIndex = 1;
                                    under = true;
                                    progress = heatProgress = PartProgress.recoil;
                                }
                            },
                            new RegionPart("-barrel-3") {
                                {
                                    moveY = -80 / 4f;
                                    recoilIndex = 2;
                                    under = true;
                                    progress = heatProgress = PartProgress.recoil;
                                }
                            },

                            new RegionPart("-reload-1") {
                                {
                                    moveY = -30 / 4f;
                                    recoilIndex = 0;
                                    layerOffset = 0.0001f;
                                    progress = rc1.curve(Interp.pow10Out);
                                    moves.add(new PartMove(re3, 0, 30 / 4f, 0f));
                                }
                            },
                            new RegionPart("-ammo") {
                                {
                                    x = -51 / 4f;
                                    y = -111 / 4f - 20 / 4f;
                                    moveY = 20 / 4f;
                                    recoilIndex = 0;
                                    outline = false;
                                    progress = rc2.curve(Interp.pow2In);
                                    colorTo = Color.white;
                                    color = new Color(1f, 1f, 1f, 0f);
                                }
                            },

                            new RegionPart("-reload-2") {
                                {
                                    moveY = -30 / 4f;
                                    recoilIndex = 1;
                                    layerOffset = 0.0001f;
                                    progress = rc1.curve(Interp.pow10Out);
                                    moves.add(new PartMove(re3, 0, 30 / 4f, 0f));
                                }
                            },

                            new RegionPart("-ammo") {
                                {
                                    x = 0;
                                    y = -111 / 4f - 30 / 4f;
                                    moveY = 20 / 4f;
                                    outline = false;
                                    recoilIndex = 1;
                                    progress = rc1.curve(Interp.pow2In);
                                    colorTo = Color.white;
                                    color = new Color(1f, 1f, 1f, 0f);
                                }
                            },

                            new RegionPart("-reload-3") {
                                {
                                    moveY = -30 / 4f;
                                    recoilIndex = 2;
                                    layerOffset = 0.0001f;
                                    progress = rc1.curve(Interp.pow10Out);
                                    moves.add(new PartMove(re3, 0, 30 / 4f, 0f));
                                }
                            },
                            new RegionPart("-ammo") {
                                {
                                    x = 51 / 4f;
                                    y = -111 / 4f - 20 / 4f;
                                    moveY = 20 / 4f;
                                    recoilIndex = 2;
                                    outline = false;
                                    progress = rc4.curve(Interp.pow2In);
                                    colorTo = Color.white;
                                    color = new Color(1f, 1f, 1f, 0f);
                                }
                            }

                    );


                    bullet = new CritBulletType(8, 1500, "shell") {
                        {
                            splashDamage = 1500;
                            splashDamageRadius = 80;
                            buildingDamageMultiplier = 1.5f;

                          /*  collidesTiles = false;
                            collides = false;*/
                            collidesAir = false;
                            scaleLife = true;

                            shrinkX = 0.15f;
                            shrinkY = 0.5f;
                            shrinkInterp = Interp.slope;

                            width = 20;
                            height = width * 3;
                            hitSize = 18;
                            lifetime = 520 / speed;
                            lightningColor = WHPal.ShootOrange;

                            lightningDamage = 100;
                            lightning = 2;
                            lightningLength = 15;

                            hitShake = 5;

                            frontColor = WHPal.ShootOrangeLight;
                            trailColor = hitColor = backColor = WHPal.ShootOrange;
                            trailLength = 15;
                            trailWidth = width / 5f;
                            trailChance = 0.8f;
                            trailInterval = 3;
                            trailEffect = WHFx.hitCircle(30, hitColor, Pal.lightishGray, 2, 45, 6);

                            hitEffect = new MultiEffect(
                                    WHFx.square(120, hitColor, 30, splashDamageRadius, 4),
                                    WHFx.instHit(hitColor, true, 3, 40),
                                    WHFx.trailHitSpark(60f, hitColor, 30, splashDamageRadius, 1.6f, 20),
                                    WHFx.hitSparkAng(60, Pal.bulletYellowBack, hitColor, 12, splashDamageRadius,
                                            35, 2, 12f)
                            );
                            despawnEffect = new MultiEffect(
                                    WHFx.hitSpark(60f, hitColor, 20, 60f, 2f, 10f),
                                    WHFx.circleOut(70, hitColor, splashDamageRadius * 1.5f),
                                    WHFx.generalExplosion(70, hitColor, splashDamageRadius, 30, false),
                                    WHFx.trailLighting(80, hitColor, 3, splashDamageRadius, 13, 2.5f, 12, true),
                                    WHFx.subEffect(70, 70, 11, 30f, Interp.pow2Out, ((i, x, y, rot, fin) -> {
                                        float fout = Interp.pow2Out.apply(1 - fin);
                                        Draw.color(hitColor);
                                        for (int s : Mathf.signs) {
                                            Drawf.tri(x, y, 15 * fout, 25 * Mathf.curve(fin, 0, 0.1f) * WHFx.fout(fin, 0.25f), rot + s * 90);
                                        }
                                    })));
                            hitSound = explosionArtillery;
                            shootEffect = new MultiEffect(
                                    WHFx.generalExplosion(10, hitColor, 30, 5, false),
                                    WHFx.shootLine(30, 30));

                            smokeEffect = new WHEffect(120, e -> {
                                rand.setSeed(e.id);
                                randLenVectors(e.id, e.particles(e.id, 10), 50 * e.fin(), e.rotation, 15f, (x, y) -> {
                                    color(Pal.lighterOrange, Color.lightGray, Color.gray, e.fin());
                                    alpha(e.fout());
                                    Fill.circle(e.x + x, e.y + y, 0.5f + e.fout() * rand.random(0.6f, 1f) * 10f * Mathf.curve(0, 0.1f, e.fin()));
                                });
                            });

                            fragBullets = 4;
                            fragVelocityMax = 1.5f;
                            fragBullet = new CritBulletType(2, 450, "missile-large") {
                                {

                                    collidesAir = false;

                                    lifetime = 40;
                                    hitColor = frontColor = backColor = WHPal.ShootOrange;
                                    width = 16;
                                    height = 16;
                                    splashDamageRadius = 60;
                                    splashDamage = 300;

                                    lightningDamage = 60;
                                    lightning = 2;
                                    lightningLength = 10;

                                    hitSound = explosion;
                                    shrinkY = 0;
                                    hitEffect = despawnEffect =
                                            new MultiEffect(
                                                    WHFx.generalExplosion(20, hitColor, splashDamageRadius, 5, false),
                                                    WHFx.hitSpark(30, hitColor, 10, splashDamageRadius, 1.2f, 10f)
                                            );
                                }
                            };
                        }
                    };


                    markShoot = new ShootAlternate() {{
                        shots = 3;
                        shotDelay = 5f;
                        barrels = 3;
                        spread = 59 / 4f;
                        firstShotDelay = 30f;
                    }};

                    markChance = 0.4f;
                    markTime = 400;

                    markBullet = new CritBulletType(12, 2500, name("pierce")) {
                        {
                            splashDamage = 1000;
                            splashDamageRadius = 50;
                            buildingDamageMultiplier = 0.75f;
                            shieldDamageMultiplier = 1.5f;

                            pierceCap = 4;
                            armorMultiplier = 0;

                            collidesAir = false;

                            shrinkX = 0.15f;
                            shrinkY = 0.5f;
                            shrinkInterp = Interp.slope;

                            width = 20;
                            height = width * 3;
                            hitSize = 18;
                            lifetime = 580 / speed;
                            lightningColor = WHPal.ShootOrange;

                            lightningDamage = 100;
                            lightning = 2;
                            lightningLength = 15;

                            hitShake = 5;

                            frontColor = WHPal.ShootOrangeLight;
                            trailColor = hitColor = backColor = WHPal.ShootOrange;
                            trailLength = 12;
                            trailWidth = width / 5f;
                            trailChance = 0.5f;
                            trailInterval = 4;
                            trailEffect = WHFx.hitPoly(30, hitColor, Pal.lightishGray, 5, 30, 6, 3, 60);

                            hitEffect = new MultiEffect(
                                    WHFx.square(120, hitColor, 30, splashDamageRadius, 4),
                                    WHFx.instHit(hitColor, true, 3, 40),
                                    WHFx.generalExplosion(30, hitColor, splashDamageRadius, 30, false),
                                    WHFx.hitSparkAng(60, Pal.bulletYellowBack, hitColor, 12, splashDamageRadius,
                                            35, 2, 12f)
                            );

                            despawnEffect = new MultiEffect(
                                    WHFx.circleOut(70, hitColor, splashDamageRadius * 1.5f),
                                    WHFx.trailHitSpark(60f, hitColor, 30, splashDamageRadius, 2, 20),
                                    WHFx.instRotation(70, hitColor, splashDamageRadius, 45, true),
                                    WHFx.trailLighting(80, hitColor, 3, splashDamageRadius, 13, 2.5f, 12, false)
                            );
                            hitSound = explosionArtillery;
                            shootEffect = new MultiEffect(
                                    WHFx.generalExplosion(10, hitColor, 30, 5, false),
                                    WHFx.shootLine(30, 30));

                            smokeEffect = new WHEffect(120, e -> {
                                rand.setSeed(e.id);
                                randLenVectors(e.id, e.particles(e.id, 10), 50 * e.fin(), e.rotation, 15f, (x, y) -> {
                                    color(Pal.lighterOrange, Color.lightGray, Color.gray, e.fin());
                                    alpha(e.fout());
                                    Fill.circle(e.x + x, e.y + y, 0.5f + e.fout() * rand.random(0.6f, 1f) * 10f * Mathf.curve(0, 0.1f, e.fin()));
                                });
                            });
                        }
                    };
                }

                public Effect ejectEffect2 = new Effect(150, e -> {
                    color(Pal.lightOrange, Pal.lightishGray, Pal.lightishGray, e.fin());
                    alpha(e.fout(0.5f));
                    float rot = e.rotation;

                    float len = (4f + e.finpow() * 30);
                    float lr = rot - 90 + Mathf.randomSeed(e.id, -20f * e.fin(), 20f * e.fin());

                    Draw.rect(Core.atlas.find(name("tankA4-weapon1-ammo")),
                            e.x + trnsx(lr, len) + Mathf.randomSeedRange(e.id + 7, 3f * e.fin()),
                            e.y + trnsy(lr, len) + Mathf.randomSeedRange(e.id + 8, 3f * e.fin()),
                            12, 35, rot);


                    e.scaled(30, a -> {
                        color(Pal.lightishGray, Color.gray, a.fin());
                        randLenVectors(a.id, 10, 20, a.rotation - 180, 30f * a.fin(), (x, y) -> {
                            Fill.circle(a.x + x, a.y + y, a.fout() * 5f);
                        });
                    });
                });

                float ejectLocalX = 0, ejectLocalY = -128 / 4f;

                @Override
                protected void shoot(Unit unit, WeaponMount m, float shootX, float shootY, float rotation) {
                    unit.apply(shootStatus, shootStatusDuration);
                    if (!(m instanceof MarkWeaponMount mount)) return;
                    mount.specialShoot = markShoot.copy();
                    mount.specialBullet = markBullet.copy();

                    if (controllable && unit.controller() instanceof Player) {
                        float
                                mountX = unit.x + Angles.trnsx(unit.rotation - 90, x, y),
                                mountY = unit.y + Angles.trnsy(unit.rotation - 90, x, y);
                        if (Mathf.chance(markChance) && mount.markTimer < 0f) {
                            mount.target = findPlayerTarget(unit, mountX, mountY, bullet.range, bullet.collidesAir, bullet.collidesGround);
                            if (mount.target instanceof Healthc targetUnit) {
                                mount.markTimer = markTime;
                                mount.markedUnit = targetUnit;
                            }
                        }
                    } else {
                        if (Mathf.chance(markChance) && mount.markTimer < 0f && mount.target instanceof Healthc targetUnit) {
                            mount.markedUnit = targetUnit;
                            mount.markTimer = markTime;
                        }
                    }

                    if (mount.markTimer > 0f && mount.markedUnit != null) {
                        mount.shootWhich = mount.specialShoot.copy();
                        mount.bulletWhich = mount.specialBullet.copy();
                    } else {
                        mount.shootWhich = shoot.copy();
                        mount.bulletWhich = bullet.copy();
                    }

                    if (mount.shootWhich.firstShotDelay > 0) {
                        mount.charging = true;
                        chargeSound.at(shootX, shootY, Mathf.random(soundPitchMin, soundPitchMax));
                        mount.bulletWhich.chargeEffect.at(shootX, shootY, rotation, bullet.keepVelocity || parentizeEffects ? unit : null);
                    }


                    mount.shootWhich.shoot(mount.barrelCounter, (xOffset, yOffset, angle, delay, mover) -> {
                        //this is incremented immediately, as it is used for total bullet creation amount detection
                        mount.totalShots++;
                        int barrel = mount.barrelCounter;

                        float weaponRotation = unit.rotation - 90 + (rotate ? mount.rotation : baseRotation);
                        float mountX = unit.x + Angles.trnsx(unit.rotation - 90f, x, y);
                        float mountY = unit.y + Angles.trnsy(unit.rotation - 90f, x, y);


                        if (delay > 0f) {
                            Time.run(delay, () -> {
                                //hack: make sure the barrel is the same as what it was when the bullet was queued to fire
                                int prev = mount.barrelCounter;
                                mount.barrelCounter = barrel;
                                bullet(unit, mount, xOffset, yOffset, angle, mover);
                                mount.barrelCounter = prev;

                                Tmp.v1.trns(weaponRotation, ejectLocalX + xOffset, ejectLocalY + yOffset);
                                Tmp.v1.add(mountX, mountY);

                                ejectEffect2.at(Tmp.v1.x, Tmp.v1.y, weaponRotation);

                            });
                        } else {
                            bullet(unit, mount, xOffset, yOffset, angle, mover);

                            Tmp.v1.trns(weaponRotation, ejectLocalX + xOffset, ejectLocalY + yOffset);
                            Tmp.v1.add(mountX, mountY);
                            ejectEffect2.at(Tmp.v1.x, Tmp.v1.y, weaponRotation);
                        }
                    }, () -> mount.barrelCounter++);

                }
            });
        }};

        tankA3 = new WHTankUnitType("tankA3") {
            {
                constructor = TankUnit::create;

                hitSize = 64;
                speed = 0.8f;
                rotateSpeed = 1f;
                health = 140000;
                armor = 60f;
                itemCapacity = 0;
                floorMultiplier = 0.6f;

                outlineRadius = 3;
                outlineColor = WHPal.Outline;

                float lx = 150, ly = 205;

                treadFrames = 20;
                treadPullOffset = 20;
                treadRects = new Rect[]{new Rect(19 - lx, 34 - treadPullOffset / 2f - ly, 79, 360)};
                /*   treadRects = new Rect[]{new Rect(19 - lx, 20 - treadPullOffset / 2f - ly, 69, 380)};*/

                immunities.addAll(WHStatusEffects.palsy, WHStatusEffects.powerReduce2, unmoving);

                abilities.add(
                        new PcShieldArcAbility() {{
                            whenShooting = false;
                            y = 155 / 8f;
                            radius = 60;
                            max = 18000;
                            regen = 1000 / 60f;
                            cooldown = 35 * 60f;
                            angle = 120;
                            width = 7f;
                            chanceDeflect = 0.15f;
                        }}
                );

                range = 430;

                weapons.add(new Weapon(name("tankA3-weapon1")) {
                    {
                        reload = 300;
                        x = 0;
                        y = -16 / 4f;
                        shootY = 200 / 4f;
                        cooldownTime = 180;
                        heatColor = WHPal.Heat;
                        layerOffset = 0.006f;
                        rotate = true;
                        rotateSpeed = 1;
                        recoil = 6;
                        mirror = false;
                        shootSound = shootTank;
                        shake = 6;
                        shoot.firstShotDelay = 30;

                        parts.add(
                                new RegionPart("-barrel") {
                                    {
                                        under = true;
                                        mirror = false;
                                        heatProgress = PartProgress.recoil;
                                        progress = PartProgress.recoil;
                                        moveY = -4f;
                                    }
                                }
                        );

                        bullet = new CritBulletType(20, 2000, name("pierce")) {
                            {

                                armorMultiplier = -3f;
                                splashDamage = 1000;
                                splashDamageRadius = 56;
                                buildingDamageMultiplier = 0.75f;

                                width = 30;
                                height = width * 2;
                                hitSize = 18;
                                lifetime = 450 / speed;
                                lightningColor = WHPal.ShootOrange;

                                lightningDamage = 60;
                                lightning = 3;
                                lightningLength = 15;

                                pierceBuilding = true;
                                pierceCap = 3;
                                hitShake = 5;

                                frontColor = WHPal.ShootOrangeLight;
                                trailColor = hitColor = backColor = WHPal.ShootOrange;
                                trailLength = 25;
                                trailWidth = width / 5f;
                                trailChance = 0.8f;
                                trailInterval = 3;
                                trailEffect = WHFx.square(30, hitColor, 3, 45, 8);
                                hitEffect = new MultiEffect(
                                        WHFx.instHit(hitColor, true, 3, 40),
                                        WHFx.trailHitSpark(60f, hitColor, 12, splashDamageRadius, 1.6f, 13f),
                                        WHFx.hitSparkAng(60, Pal.bulletYellowBack, hitColor, 12, splashDamageRadius,
                                                35, 2, 12f)
                                );
                                despawnEffect = new MultiEffect(
                                        WHFx.hitSpark(60f, hitColor, 20, 60f, 2f, 10f),
                                        WHFx.circleOut(70, hitColor, 70),
                                        WHFx.generalExplosion(70, hitColor, splashDamageRadius, 5, false),
                                        WHFx.sharpBlast(100f, hitColor, hitColor, 50f),
                                        WHFx.subEffect(70, 70, 11, 30f, Interp.pow2Out, ((i, x, y, rot, fin) -> {
                                            float fout = Interp.pow2Out.apply(1 - fin);
                                            Draw.color(hitColor);
                                            for (int s : Mathf.signs) {
                                                Drawf.tri(x, y, 15 * fout, 25 * Mathf.curve(fin, 0, 0.1f) * WHFx.fout(fin, 0.25f), rot + s * 90);
                                            }
                                        })));
                                hitSound = explosionArtillery;
                                shootEffect = new MultiEffect(
                                        WHFx.generalExplosion(10, hitColor, 30, 5, false),
                                        WHFx.shootLine(30, 30));
                                smokeEffect = smokeCloud;
                            }
                        };
                    }
                });
                weapons.add(new Weapon(name("tankA3-weapon2")) {
                    {
                        x = -99 / 4f;
                        y = 37 / 4f;
                        layerOffset = 0.003f;
                        inaccuracy = 3;
                        shootY = 62 / 4f;
                        reload = 90;
                        rotate = true;
                        rotateSpeed = 2;
                        shootSound = WHSounds.laser4;
                        recoil = 1;
                        shoot.firstShotDelay = 30;
                        shoot.shots = 3;
                        shoot.shotDelay = 12;

                        parts.add(
                                new RegionPart("-barrel") {
                                    {
                                        under = true;
                                        mirror = false;
                                        heatProgress = PartProgress.recoil;
                                        progress = PartProgress.recoil;
                                        moveY = -10 / 4f;
                                    }
                                });

                        bullet = new PositionLightningBulletType(150) {
                            {
                                maxRange = 400;
                                shieldDamageMultiplier = 4;
                                hitColor = lightColor = lightningColor = WHPal.ShootOrange;
                                shootEffect = new WrapEffect(WHFx.hitSparkLarge, WHPal.ShootOrange);
                                hitEffect = WHFx.lightningHitSmall;
                                spawnBullets.add(new LaserBulletType(150) {
                                    {
                                        pierceCap = 3;
                                        sideAngle = 90;
                                        sideWidth = 2;
                                        sideLength = 20;
                                        shieldDamageMultiplier = 4;
                                        Color c = hitColor = lightColor = lightningColor = WHPal.ShootOrange.cpy();
                                        colors = new Color[]{c.a(0.3f), c.a(0.5f), c.a(0.7f), WHPal.ShootOrangeLight};
                                        width = 18;
                                        length = 400;
                                    }
                                });
                            }
                        };
                    }
                });
                weapons.add(new Weapon(name("machine-gun")) {
                    {
                        x = -29 / 4f;
                        y = 90 / 4f;

                        shootY = 22 / 4f;
                        rotate = true;
                        mirror = false;
                        rotateSpeed = 1f;
                        rotationLimit = 60;
                        layerOffset = 0.002f;
                        recoil = 2;

                        inaccuracy = 3.5f;
                        reload = 80;
                        cooldownTime = 45;
                        heatColor = WHPal.Heat;
                        shootCone = 15;
                        shootSound = shootSpectre;
                        shoot = new ShootAlternate() {
                            {
                                barrels = 3;
                                spread = 2;
                                shots = 9;
                                shotDelay = recoilTime = 6;
                            }
                        };

                        recoils = 3;
                        for (int i = 0; i < 3; i++) {
                            int f = i;
                            parts.add(new RegionPart("-barrel-" + f) {{
                                heatProgress = progress = PartProgress.recoil;
                                recoilIndex = f;
                                under = true;
                                moveY = -4f;
                            }});
                        }
                        bullet = new DelayedPointBulletType() {
                            {
                                maxRange = range = 300;
                                damage = 100;
                                splashDamage = damage * 2;
                                splashDamageRadius = 40;
                                shootSound = shootLaser;
                                hitSound = WHSounds.blast;
                                delayEffectLifeTime = 10;
                                square = true;
                                width = 10;
                                Color c = hitColor = lightningColor = WHPal.ShootOrange.cpy();
                                colors = new Color[]{c.a(0.3f), c.a(0.5f), c.a(0.8f), WHPal.ShootOrangeLight};
                                hitEffect = despawnEffect = new MultiEffect(
                                        WHFx.linePolyOut(10, hitColor, splashDamageRadius, 3, 4, 0),
                                        WHFx.hitSpark(30, hitColor, 5, splashDamageRadius, 2, 8)
                                );
                            }
                        };
                    }
                });
                weapons.add(new Weapon(name("machine-gun-2")) {
                    {
                        x = 30 / 4f;
                        y = 90 / 4f;
                        rotate = true;
                        rotateSpeed = 0.8f;
                        rotationLimit = 60;
                        layerOffset = 0.002f;
                        mirror = false;
                        recoil = 2;
                        inaccuracy = 3;
                        reload = 240;
                        cooldownTime = 180;
                        heatColor = WHPal.Heat;
                        shootCone = 10;
                        shootSound = explosion;
                        bullet = new ArtilleryBulletType(8, 600, "circle-bullet") {{
                            lifetime = 50;
                            hitSize = 12;
                            width = height = 16;
                            hitColor = trailColor = frontColor = backColor = WHPal.ShootOrange;
                            trailLength = 10;
                            trailWidth = 3;
                            trailInterval = 1f;
                            trailEffect = WHFx.square(30, hitColor, 2, 20, 5);
                            shootEffect = shootBig2;
                            splashDamageRadius = 64;
                            splashDamage = damage;
                            buildingDamageMultiplier = 2f;
                            hitEffect = despawnEffect = new MultiEffect(
                                    WHFx.circleOut(60, hitColor, splashDamageRadius),
                                    WHFx.smoothColorCircle(60, hitColor, splashDamageRadius),
                                    WHFx.square(30, hitColor, 20, splashDamageRadius, 5),
                                    WHFx.hitSpark(60, hitColor, 20, splashDamageRadius + 30, 1.5f, 10));
                            hitSound = explosionTitan;
                        }};
                    }
                });
            }
        };

        tankA2 = new WHTankUnitType("tankA2") {
            {
                constructor = TankUnit::create;

                hitSize = 56;
                speed = 1f;
                rotateSpeed = 1.3f;
                health = 30000;
                armor = 30;
                itemCapacity = 0;
                floorMultiplier = 0.6f;

                outlineRadius = 3;
                outlineColor = WHPal.Outline;
                float lx = 130, ly = 160;

                treadFrames = 16;
                treadPullOffset = 8;
                treadRects = new Rect[]{new Rect(30 - lx, 24 + treadPullOffset - ly, 51, 264)};

                weapons.add(new Weapon(name("tankA2-weapon1")) {
                    {
                        layerOffset = 0.011f;
                        reload = 200;
                        x = 0;
                        y = -2 / 4f;
                        shootY = 140 / 4f;
                        cooldownTime = 100;
                        rotate = true;
                        top = true;
                        rotateSpeed = 0.8f;
                        recoil = 3;
                        recoilTime = 90f;
                        mirror = false;
                        inaccuracy = 0;
                        shootSound = shootConquer;
                        shake = 8;

                        shootWarmupSpeed = 0.2f;
                        minWarmup = 0.99f;

                        shoot = new ShootAlternate() {
                            {
                                barrels = 2;
                                shots = 2;
                                shotDelay = 8;
                                spread = 40 / 4f;
                            }
                        };

                        recoils = 2;

                        parts.addAll(
                                new RegionPart("-aim") {{
                                    layerOffset = 0.001f;
                                    y = 5 / 4f;
                                    x = 19 / 4f;
                                    children.addAll(
                                            new AimLaserPart() {{
                                                alpha = PartProgress.warmup.mul(0.5f).add(0.5f);
                                                blending = Blending.additive;
                                                length = 80;
                                                width = 8 / 4f;
                                            }}
                                    );
                                }}
                        );

                        for (int i = 0; i < 2; i++) {
                            int f = i;
                            parts.add(new RegionPart("-barrel-" + f) {{
                                progress = PartProgress.recoil;
                                recoilIndex = f;
                                under = true;
                                moveY = -8f;
                            }});
                        }

                        bullet = new CritBulletType(20, 500, name("pierce")) {{
                            splashDamage = damage * 0.35f;
                            splashDamageRadius = 55;
                            lifetime = 360 / speed;

                            width = 8;
                            height = width * 4f;

                            lightning = 3;
                            lightningDamage = 40;
                            lightningLength = 15;

                            shrinkY = 0;
                            frontColor = WHPal.ShootOrangeLight;
                            hitColor = lightningColor = trailColor = backColor = WHPal.ShootOrange;
                            trailLength = 10;
                            trailWidth = 2f;

                            pierceCap = 3;
                            pierceBuilding = true;
                            knockback = 8;

                            trailEffect = WHFx.square(20, hitColor, 2, 20, 4);
                            trailChance = 0.25f;
                            trailInterval = 3;

                            hitEffect = new MultiEffect(
                                    WHFx.square(20, hitColor, 12, 50, 6),
                                    WHFx.hitSpark(20, hitColor, 15, 60f, 1f, 10f),
                                    WHFx.lineCircleOut(20, hitColor, 50, 3),
                                    WHFx.instHit(hitColor, true, 5, 50)
                            );

                            despawnEffect = new MultiEffect(
                                    WHFx.square(60, hitColor, 12, 50, 6),
                                    WHFx.hitSpark(60, hitColor, 15, 60f, 1f, 10f),
                                    WHFx.lineCircleOut(60, hitColor, 50, 3),
                                    WHFx.explosionSmokeEffect(60, hitColor, 50, 10, 8)
                            );

                            shootEffect = new MultiEffect(
                                    WHFx.shootLine(30, 30),
                                    new WrapEffect(WHFx.lightningHitLarge, WHPal.ShootOrange),
                                    WHFx.lineCircleOut(20, hitColor, 30, 2)
                            );

                            hitSound = explosionPlasmaSmall;
                            fragLifeMin = 0.1f;
                            fragBullets = 3;
                            fragRandomSpread = 8;
                            fragBullet = new PointBulletType() {{
                                trailEffect = none;
                                despawnEffect = none;
                                hitEffect = new MultiEffect(WHFx.instHit(WHPal.ShootOrange, true, 3, 20),
                                        WHFx.hitSpark(30f, WHPal.ShootOrange, 30, 60f, 2f, 10f));
                                lightning = 1;
                                lightningDamage = 60;
                                lightningLength = 12;
                                lightningColor = WHPal.ShootOrange;
                                hitSound = shootLaser;
                                collides = false;
                                splashDamageRadius = 40;
                                splashDamage = damage = 150;
                                buildingDamageMultiplier = 2;
                                lifetime = 10;
                                speed = 8;
                                fragBullets = 1;
                                fragRandomSpread = 8;
                                fragBullet = new PointBulletType() {
                                    {
                                        trailEffect = none;
                                        despawnEffect = bigShockwave;
                                        hitEffect = new MultiEffect(
                                                WHFx.hitSpark(30f, WHPal.ShootOrange, 15, 20f, 2f, 10f),
                                                WHFx.instHit(WHPal.ShootOrange, true, 3, 15));
                                        lightning = 1;
                                        lightningDamage = 25;
                                        lightningLength = 12;
                                        lightningColor = WHPal.ShootOrange;
                                        hitSound = shootLaser;
                                        collides = false;
                                        splashDamage = damage = 100;
                                        buildingDamageMultiplier = 1.5f;
                                        lifetime = 10;
                                        speed = 2;
                                    }
                                };
                            }};
                        }};
                    }
                });
                weapons.add(new Weapon(name("machine-gun")) {
                    {
                        x = 82 / 4f;
                        y = -16 / 4f;

                        layerOffset = 0.01f;

                        shootY = 22 / 4f;
                        rotate = true;
                        rotateSpeed = 1f;
                        rotationLimit = 180;
                        recoil = 2;

                        inaccuracy = 3.5f;
                        reload = 80;
                        cooldownTime = 45;
                        heatColor = WHPal.Heat;
                        shootCone = 15;
                        shootSound = WHSounds.laser4;
                        shoot = new ShootAlternate() {
                            {
                                barrels = 3;
                                spread = 2;
                                shots = 6;
                                shotDelay = recoilTime = 10;
                            }
                        };

                        recoils = 3;
                        for (int i = 0; i < 3; i++) {
                            int f = i;
                            parts.add(new RegionPart("-barrel-" + f) {{
                                heatProgress = progress = PartProgress.recoil;
                                recoilIndex = f;
                                under = true;
                                moveY = -4f;
                            }});
                        }

                       /* bullet = new CritBulletType(15, 80){{
                            lifetime = 300 / speed;
                            hitSize = 8;
                            shootEffect = shootBig2;
                            smokeEffect = shootBigSmoke;
                            width = 8;
                            height = width * 2.2f;
                            splashDamageRadius = 40;
                            splashDamage = 50;
                            frontColor = WHPal.ShootOrangeLight;
                            trailWidth = 2;
                            trailLength = 5;
                            hitColor = trailColor = backColor = WHPal.ShootOrange;
                            hitEffect = despawnEffect = WHFx.generalExplosion(10, hitColor, splashDamageRadius, 10, false);
                        }};*/
                        bullet = new DelayedPointBulletType() {
                            {
                                maxRange = range = 300;
                                damage = 80;
                                splashDamage = damage * 0.7f;
                                splashDamageRadius = 40;
                                shootSound = shootLaser;
                                hitSound = WHSounds.blast;
                                delayEffectLifeTime = 15;
                                square = true;
                                width = 10;
                                Color c = hitColor = lightningColor = WHPal.ShootOrange.cpy();
                                colors = new Color[]{c.a(0.3f), c.a(0.5f), c.a(0.8f), WHPal.ShootOrangeLight};
                                hitEffect = despawnEffect = new MultiEffect(
                                        WHFx.linePolyOut(10, hitColor, splashDamageRadius, 3, 4, 0),
                                        WHFx.hitSpark(30, hitColor, 3, splashDamageRadius, 2, 8)
                                );
                            }
                        };
                    }
                });
            }
        };

        tankA1 = new WHTankUnitType("tankA1") {

            {
                constructor = TankUnit::create;
                aiController = WHGroundAI::new;

                hitSize = 32;
                speed = 1.1f;
                rotateSpeed = 1.5f;
                health = 15000;
                armor = 28;
                itemCapacity = 0;
                floorMultiplier = 0.6f;

                outlineRadius = 3;
                outlineColor = WHPal.Outline;
                float lx = 94f, ly = 128;
                treadPullOffset = 8;
                treadFrames = 16;
                treadRects = new Rect[]{new Rect(9 - lx, 29 - treadPullOffset - ly, 45, 208)};

                abilities.add(
                        new ShieldRegenFieldAbility(100, 500, 60f * 3, 90));

                weapons.add(new Weapon(name("tankA1-weapon1")) {
                    {
                        x = 0;
                        y = -17 / 4f;
                        shootY = 113 / 4f;
                        layerOffset = 0.002f;
                        rotate = true;
                        rotateSpeed = 0.8f;
                        cooldownTime = 100;
                        heatColor = WHPal.Heat;
                        mirror = false;
                        inaccuracy = 0;
                        reload = 120;
                        shootSound = WHSounds.laser4;

                        bullet = new DelayedPointBulletType() {
                            {
                                Color c = hitColor = lightningColor = WHPal.ShootOrange.cpy();

                                delayEffectLifeTime = 10;
                                errorCorrectionRadius = 16;
                                maxRange = range = 320;
                                damage = 500;
                                splashDamage = damage * 0.7f;
                                splashDamageRadius = 40;
                                despawnSound = explosion;
                                hitSound = WHSounds.blast;
                                smokeEffect = smokeCloud;
                                width = 25;
                                lightning = 3;
                                lightningLength = 8;
                                lightningDamage = 40f;
                                square = true;
                                trailChance = 1;
                                trailSpacing = 15;
                                trailEffect = WHFx.square(30, hitColor, 2, 20, 6);

                                colors = new Color[]{c.a(0.3f), c.a(0.5f), c.a(0.8f), WHPal.ShootOrangeLight};
                                hitEffect = despawnEffect = new MultiEffect(
                                        WHFx.trailCircleHitSpark(20, hitColor, 4, 25, 2, 8),
                                        WHFx.linePolyOut(10, hitColor, splashDamageRadius, 3, 4, 0),
                                        WHFx.hitSpark(30, hitColor, 10, splashDamageRadius, 2, 8)
                                );
                            }
                        };
                    }
                });
                weapons.add(new Weapon(name("tank1-weapon")) {
                    {
                        reload = 5;
                        layerOffset = 0.01f;
                        velocityRnd = 0.15f;
                        x = 67 / 4f;
                        y = -7 / 4f;
                        recoil = 2;
                        shootY = 28 / 4f;
                        rotate = true;
                        rotateSpeed = 2;
                        inaccuracy = 3;
                        shootSound = shootSpectre;
                        bullet = new CritBulletType(12, 70) {{
                            width = 6;
                            height = width * 2;
                            lifetime = 300 / speed;
                            shrinkY = 0;
                            frontColor = WHPal.WHYellow2;
                            trailColor = hitColor = backColor = WHPal.ShootOrange;
                            trailLength = 5;
                            trailWidth = width / 2.8f;
                            smokeEffect = Fx.shootBig;
                            hitEffect = despawnEffect = new MultiEffect(
                                    WHFx.square(25, hitColor, 4, 25, 4),
                                    WHFx.hitSpark(20, WHPal.ShootOrange, 4, 25, 2, 8));
                        }};
                    }
                });
            }
        };

        tankB3 = new WHTankUnitType("tankB3") {
            {
                constructor = TankUnit::create;

                hitSize = 64;
                speed = 0.9f;
                rotateSpeed = 1f;
                health = 100000;
                armor = 45;
                itemCapacity = 0;
                floorMultiplier = 0.6f;

                outlineRadius = 3;
                outlineColor = WHPal.Outline;
                ammoCapacity = 10000;

                float lx = 140, ly = 180;

                treadFrames = 20;

                treadRects = new Rect[]{new Rect(31 - lx, 20 - ly, 69, 320)};

                immunities.addAll(StatusEffects.melting, StatusEffects.burning, slow, unmoving, WHStatusEffects.rust);


                abilities.add(
                        new PcShieldArcAbility() {{
                            whenShooting = false;
                            y = 160 / 8f;
                            radius = 60;
                            max = 18000;
                            regen = 1000 / 60f;
                            cooldown = 35 * 60f;
                            angle = 120;
                            width = 7f;
                            chanceDeflect = 0.15f;
                        }});

                weapons.add(new Weapon(name("tankB3-weapon1")) {
                    {

                        mirror = false;
                        shake = 4;
                        shootY = (215 - 20) / 4f;
                        rotate = true;
                        rotateSpeed = 1.2f;
                        layerOffset = 0.005f;
                        x = 0;
                        y = -26 / 4f;
                        reload = 300;
                        shootStatusDuration = shoot.firstShotDelay = 60;
                        shootStatus = WHStatusEffects.powerReduce2;
                        chargeSound = chargeCorvus;
                        shootSound = WHSounds.largeBeam;
                        continuous = true;
                        cooldownTime = 200;
                        heatColor = WHPal.Heat;
                        recoilTime = 120f;

                        parentizeEffects = true;

                        parts.addAll(
                                new RegionPart("-barrel") {
                                    {
                                        under = true;
                                        mirror = false;
                                        heatProgress = PartProgress.recoil;
                                        progress = PartProgress.recoil;
                                        moveY = -26 / 4f;

                                        for (int i = 0; i < 6; i++) {
                                            int finalI = i;
                                            children.addAll(
                                                    new RegionPart("-barrel-heat1") {{
                                                        outline = false;
                                                        y = 13 * finalI / 4f;
                                                        layer = Layer.effect;
                                                        color = WHPal.ShootOrange.cpy().a(0.5f);
                                                        colorTo = WHPal.ShootOrangeLight;
                                                        blending = Blending.additive;
                                                        heatProgress = progress = PartProgress.recoil.curve(Interp.pow5Out).apply(PartProgress.recoil,
                                                                (a, b) -> Mathf.absin(b + Time.time + finalI * 10f, 10, 1) * b + 0.5f * b);
                                                    }});
                                        }
                                    }
                                }
                        );

                        bullet = new LaserBeamBulletType() {{
                            damage = 180;
                            width = 25;
                            length = 100;
                            moveInterp = Interp.pow3Out;
                            extensionProportion = 330 / length;
                            damageInterval = 6;
                            damageMult = 4f;
                            lifetime = 200;

                            pierceCap = 4;

                            drawPositionLighting = true;
                            triCap = tri = true;
                            sideWidth = 2;
                            sideLength = 40;
                            moveSpeed = 0.1f;

                            renderingDistortion = true;

                            Color c = lightningColor = hitColor = WHPal.ShootOrange.cpy();
                            colors = new Color[]{c.a(0.2f), c.a(0.5f), c.a(0.7f), c, Color.white};

                            chargeEffect = new MultiEffect(
                                    WHFx.genericChargeCircle(shoot.firstShotDelay + 1 - 20, hitColor, 8, 90).startDelay(20),
                                    WHFx.lineCircleIn(shoot.firstShotDelay + 1 - 20, hitColor, 40, 2).startDelay(20),
                                    WHFx.genericCharge(shoot.firstShotDelay + 1, hitColor, 8, 40)
                            ).followParent(true).rotWithParent(true);

                            hitEffect = new MultiEffect(
                                    WHFx.hitCircle(15, hitColor, Color.lightGray, 6, 40, 8),
                                    WHFx.hitSpark(20, hitColor, 6, 40, 1.5f, 10)
                            );
                        }};
                    }
                });
            }
        };

        tankB2 = new WHTankUnitType("tankB2") {
            {

                constructor = TankUnit::create;

                aiController = () -> new GroundAI() {
                    @Override
                    public void faceTarget() {
                        if (unit.vel.len() < 1 && target != null) {
                            unit.rotation = Mathf.approachDelta(unit.rotation, unit.angleTo(target.x(), target.y()), unit.type.rotateSpeed / 2 * Time.delta);
                        }
                    }
                };

                controller = u -> !playerControllable || (u.team.isAI() && !u.team.rules().rtsAi) ? aiController.get() :
                        new CommandAI() {
                            @Override
                            public void faceTarget() {
                                if (unit.vel.len() < 1 && target != null) {
                                    unit.rotation = Mathf.approachDelta(unit.rotation, unit.angleTo(target.x(), target.y()), unit.type.rotateSpeed / 2 * Time.delta);
                                }
                            }
                        };

                rotateMoveFirst = false;

                hitSize = 50;
                speed = 1.4f;
                rotateSpeed = 1.5f;
                health = 32000;
                armor = 30;
                itemCapacity = 0;
                floorMultiplier = 0.6f;

                outlineRadius = 3;
                outlineColor = WHPal.Outline;
                float lx = 110, ly = 175;

                treadFrames = 16;
                treadPullOffset = 8;
                treadRects = new Rect[]{new Rect(8 - lx, 43 - ly - treadPullOffset, 53, 272)};

                targetAir = false;

                range = 280;

                abilities.add(new PcShieldArcAbility() {{
                    whenShooting = false;
                    y = 25;
                    radius = 30;
                    max = 20000;
                    regen = 2000 / 60f;
                    cooldown = 1500;
                    angle = 100;
                    width = 6f;
                }});
                abilities.add(new MoveEffectAbility() {{
                    interval = 8;
                    minVelocity = 0;
                    parentizeEffects = rotateEffect = true;
                    display = false;
                    y = 19 / 4f;
                    x = -20 / 4f;
                    effect = new MultiEffect(new ParticleEffect() {
                        {
                            particles = 1;
                            sizeFrom = 4;
                            sizeTo = 0;
                            length = -30;
                            lifetime = 80;
                            cone = 150;
                            colorFrom = Color.valueOf("767676FF");
                            colorTo = Color.valueOf("767676FF");
                        }
                    },
                            new ParticleEffect() {
                                {
                                    particles = 1;
                                    sizeFrom = 8;
                                    sizeTo = 0;
                                    length = -30;
                                    lifetime = 80;
                                    cone = 150;
                                    colorFrom = Color.valueOf("767676FF");
                                    colorTo = Color.valueOf("767676FF");
                                }
                            });
                }});


                weapons.add(new Weapon(name("tankB2-weapon1")) {
                    {
                        shootSound = shootTank;
                        shake = 4;
                        layerOffset = 0.001f;
                        heatColor = Pal.turretHeat;
                        cooldownTime = 60;
                        recoilTime = 80;
                        x = y = 0;
                        reload = 400;
                        mirror = false;
                        rotate = false;
                        shoot = new ShootBarrel() {
                            {
                                shots = 1;
                                barrels = new float[]{0f, 136 / 4f, 0f};
                            }
                        };

                        parts.add(new RegionPart("-barrel") {
                            {
                                layerOffset = -0.001f;
                                mirror = false;
                                heatProgress = PartProgress.recoil;
                                progress = PartProgress.recoil;
                                moveY = -7f;
                            }
                        });

                        bullet = new BasicBulletType(10, 500, "missile-large") {
                            {
                                width = 16;
                                height = 42;
                                lifetime = 300 / speed;
                                recoil = 2;

                                collidesTiles = true;
                                collidesAir = false;
                                hittable = false;
                                absorbable = false;
                                frontColor = WHPal.ShootOrangeLight;
                                hitColor = trailColor = backColor = WHPal.ShootOrange;

                                scaledSplashDamage = true;
                                splashDamageRadius = 64;
                                splashDamage = 1000;
                                buildingDamageMultiplier = 3;
                                hitSound = explosionMissile;
                                hitShake = 9;
                                shootEffect = new MultiEffect(
                                        WHFx.shootLine(40, 30),
                                        WHFx.lineCircleOut(30, hitColor, 30, 2)
                                );
                                smokeEffect = none;
                                trailChance = 0.5f;
                                trailInterval = 1;
                                trailRotation = true;
                                trailEffect = tank3sMissileTrailSmoke;
                                despawnEffect = hitEffect = new MultiEffect(massiveExplosion,
                                        WHFx.hitSpark(45f, backColor, 15, 90f, 2f, 10f),
                                        WHFx.lineCircleOut(70f, backColor, 70, 2),
                                        WHFx.sharpBlast(160f, backColor, frontColor, 40f),
                                        WHFx.generalExplosion(50, hitColor, splashDamageRadius, 10, false),
                                        tank3sExplosionSmoke
                                );
                                despawnSound = WHSounds.blast;
                                fragBullets = 7;
                                fragBullet = new BasicBulletType(3, 100) {
                                    {
                                        lifetime = 20;
                                        hitColor = frontColor = backColor = WHPal.ShootOrange;
                                        width = 16;
                                        height = 16;
                                        scaledSplashDamage = true;
                                        splashDamageRadius = 49;
                                        splashDamage = 200;
                                        buildingDamageMultiplier = 6;
                                        hitSound = explosion;
                                        absorbable = false;
                                        sprite = "circle-bullet";
                                        shrinkY = 0;
                                        hitEffect = new WHEffect(60f, e -> {
                                            Fx.rand.setSeed(e.id);
                                            Draw.color(WHPal.ShootOrange, WHPal.ShootOrange, e.finpow());
                                            Lines.stroke(1.75f * e.fout());
                                            Lines.spikes(e.x, e.y, Fx.rand.random(10, 20) * e.finpow(), Fx.rand.random(1, 5) * e.foutpowdown() + Fx.rand.random(5, 8) * e.fin(), 4, 45);
                                            randLenVectors(e.id, e.particles(e.id, 4), 4f + e.fin() * 8f, (x, y) -> {
                                                color(WHPal.ShootOrange, WHPal.ShootOrange, e.finpow());
                                                Fill.square(e.x + x, e.y + y, 0.5f + e.fout() * 6f, 45);

                                            });
                                        });
                                        despawnEffect = WHFx.generalExplosion(20, hitColor, splashDamageRadius, 5, false);
                                    }
                                };
                            }
                        };
                    }
                });

                weapons.add(new Weapon(name("missile-launcher")) {
                    {
                        x = 35 / 4f;
                        y = 13 / 4f;
                        layerOffset = 0.002f;
                        reload = 45;
                        rotate = true;
                        rotateSpeed = 1.5f;
                        shootSound = WHSounds.launch;
                        inaccuracy = 6;
                        alternate = true;
                        mirror = false;
                        shoot = new ShootAlternate() {{
                            barrels = 3;
                            spread = 17 / 4f;
                            shots = 3;
                            shotDelay = 6f;
                        }};

                        autoTarget = true;
                        controllable = false;
                        bullet = new CritMissileBulletType(6, 70, name("rocket")) {
                            {
                                pierceArmor = true;
                                width = 10;
                                height = width * 2.2f;
                                shrinkX = shrinkY = 0f;

                                lengthOffset = width - 2;
                                flameWidth = 2.5f;
                                flameLength = 15f;

                                weaveMag = 0.4f;
                                weaveScale = 10;
                                weaveRandom = true;
                                drawMissile = true;
                                lightningColor = hitColor = trailColor = WHPal.ShootOrange;

                                Color c = WHPal.ShootOrange.cpy().lerp(Color.orange, 0.25f);
                                colors = new Color[]{c.a(0.55f), c.a(0.7f), c.a(0.8f), c, Color.white};

                                lifetime = 300 / speed;
                                damage = 80;
                                trailLength = 6;
                                trailWidth = 1.5f;
                                statusDuration = 60;
                                homingDelay = lifetime / 2f;
                                homingPower = 0.01f;
                                followAimSpeed = 0.1f;

                                despawnEffect = hitEffect = new MultiEffect(
                                        WHFx.generalExplosion(10, hitColor, 25, 5, false),
                                        WHFx.instHit(hitColor, true, 2, 30f)
                                );
                                shootEffect = shootBigColor;
                                lightningDamage = 30;
                                lightning = 2;
                                lightningLength = 12;
                            }
                        };
                    }
                });
            }
        };


        tankB1 = new WHTankUnitType("tankB1") {
            {
                constructor = TankUnit::create;
                aiController = WHGroundAI::new;

                hitSize = 32;
                speed = 1.4f;
                rotateSpeed = 1.5f;
                health = 15000;
                armor = 20;
                itemCapacity = 0;
                floorMultiplier = 0.6f;

                outlineRadius = 3;
                outlineColor = WHPal.Outline;
                float lx = 94, ly = 112;

                treadFrames = 16;
                treadRects = new Rect[]{new Rect(17 - lx, 7 - ly, 45, 208)};

                abilities.addAll(new AccelerateReload(2, 180));

                BasicBulletType onp = new ArtilleryBulletType(0, 150, "circle-bullet") {
                    {

                        frontColor = WHPal.WHYellow2;
                        backColor = WHPal.ShootOrange;
                        shrinkX = 1;
                        shrinkY = 1;

                        lifetime = 15f;
                        hittable = absorbable = false;
                        scaledSplashDamage = true;
                        splashDamageRadius = 56;
                        splashDamage = 280;
                        hitShake = 3;
                        hitSound = explosionPlasmaSmall;
                        hitEffect = despawnEffect = new MultiEffect(
                                WHFx.hitSpark(30f, WHPal.ShootOrange, 20, 60f, 2f, 10f),
                                WHFx.circleOut(WHPal.ShootOrange, 55f));
                    }
                };
                weapons.add(new Weapon(name("small-cannon")) {
                    {
                        x = 23 / 4f;
                        y = -26 / 4f;
                        layerOffset = 0.001f;
                        shootY = 69 / 4f;
                        shoot = new ShootAlternate() {
                            {
                                barrels = 2;
                                spread = 28 / 4f;
                                shots = 2;
                                shotDelay = 6.0F;
                            }
                        };
                        mirror = false;
                        rotate = true;
                        rotateSpeed = 1.2f;
                        cooldownTime = 150;
                        heatColor = WHPal.Heat;
                        shootSound = shootRipple;
                        recoil = 3;
                        reload = 200;
                        inaccuracy = 3;
                        velocityRnd = 0.1f;
                        bullet = new CritBulletType(15, 150, name("energy-bullet")) {
                            {
                                damage = 330;
                                lifetime = 300 / speed;
                                width = 18;
                                height = 24;
                                hitSize = 30;
                                frontColor = WHPal.ShootOrangeLight;
                                hitColor = trailColor = backColor = WHPal.ShootOrange;
                                trailLength = 8;
                                trailWidth = 3.6f;
                                hitSound = explosion;
                                hitEffect = despawnEffect =
                                        new MultiEffect(WHFx.hitSpark(30f, hitColor, 20, 60f, 2f, 10f),
                                                WHFx.circleOut(hitColor, 55f));

                                smokeEffect = smokeCloud;

                                fragBullet = onp;
                                fragBullets = 1;
                                fragRandomSpread = 0;
                                fragOnHit = true;
                            }
                        };
                    }
                });
                weapons.add(new Weapon(name("laser-weapon-1")) {
                    {

                        y = 12 / 4f;
                        x = 62 / 4f;
                        reload = 60;
                        ejectEffect = Fx.none;
                        recoil = 2f;
                        shootSound = WHSounds.laser3;
                        shoot = new ShootAlternate() {{
                            shotDelay = 8;
                            shots = 4;
                            spread = 16f / 4f;
                        }};

                        rotate = true;
                        rotateSpeed = 1.5f;

                        shootY = 16 / 4f;

                        bullet = new RailBulletType() {{
                            length = 300;
                            damage = 70;
                            pointEffectSpace = 10f;
                            hitColor = WHPal.ShootOrange;
                            hitEffect = endEffect = Fx.hitBulletColor;
                            pierceDamageFactor = 0.95f;

                            smokeEffect = Fx.colorSpark;

                            endEffect = new Effect(14f, e -> {
                                color(e.color);
                                Drawf.tri(e.x, e.y, e.fout() * 1.5f, 5f, e.rotation);
                            });

                            shootEffect = new Effect(10, e -> {
                                color(e.color);
                                float w = 1.2f + 7 * e.fout();

                                Drawf.tri(e.x, e.y, w, 30f * e.fout(), e.rotation);
                                color(e.color);

                                for (int i : Mathf.signs) {
                                    Drawf.tri(e.x, e.y, w * 0.9f, 18f * e.fout(), e.rotation + i * 90f);
                                }

                                Drawf.tri(e.x, e.y, w, 4f * e.fout(), e.rotation + 180f);
                            });

                            lineEffect = new Effect(20f, e -> {
                                if (!(e.data instanceof Vec2 v)) return;

                                color(e.color);
                                stroke(e.fout() * 0.9f + 1.2f);

                                Fx.rand.setSeed(e.id);
                                for (int i = 0; i < (length / pointEffectSpace) - 1; i++) {
                                    Fx.v.trns(e.rotation, Fx.rand.random(8f, v.dst(e.x, e.y) - 8f));
                                    Lines.lineAngleCenter(e.x + Fx.v.x, e.y + Fx.v.y, e.rotation + e.finpow(), e.foutpowdown() * 20f * Fx.rand.random(0.5f, 1f) + 0.3f);
                                }

                                e.scaled(14f, b -> {
                                    stroke(b.fout() * 1.5f);
                                    color(e.color);
                                    Lines.line(e.x, e.y, v.x, v.y);
                                });
                            });
                        }};
                    }
                });
                weapons.add(new Weapon(name("machine-gun-1")) {
                    {
                        reload = 10;
                        velocityRnd = 0.15f;
                        x = -20 / 4f;
                        y = 30 / 4f;
                        recoil = 2;
                        shootY = 32 / 4f;
                        mirror = false;
                        rotate = true;
                        rotationLimit = 90;
                        rotateSpeed = 1;
                        inaccuracy = 2;
                        shootSound = WHSounds.pulseLaserFire01;
                        shootCone = 25;
                        bullet = new CritBulletType() {{
                            damage = 40;
                            width = 10;
                            height = 22;
                            speed = 25;
                            lifetime = 14f;
                            shrinkY = 0;
                            frontColor = WHPal.ShootOrangeLight;
                            trailColor = backColor = WHPal.ShootOrange;
                            trailLength = 3;
                            trailWidth = 2;
                            smokeEffect = Fx.shootBig;
                            hitEffect = despawnEffect = new MultiEffect(new Effect(30, e -> {
                                Draw.color(WHPal.ShootOrange);
                                Angles.randLenVectors(e.id, 1, e.finpow(), (x, y) -> {
                                    Fill.square(e.x, e.y, e.fout() * 4f, 45);
                                    Drawf.light(e.x + x, e.y + y, e.fout() * 8f, WHPal.ShootOrange, 0.7f);
                                });
                            }), WHFx.hitSpark(20, WHPal.ShootOrange, 4, 25, 2, 8));
                        }};
                    }
                });
            }
        };

        tankC3 = new WHTankUnitType("tankC3") {
            {
                constructor = TankUnit::create;

                hitSize = 64;
                speed = 0.8f;
                rotateSpeed = 1f;
                health = 120000;
                armor = 45;
                itemCapacity = 0;
                floorMultiplier = 0.6f;

                outlineRadius = 3;
                outlineColor = WHPal.Outline;
                ammoCapacity = 10000;

                float lx = 150, ly = 205;

                treadFrames = 20;
                treadPullOffset = 20;
                treadRects = new Rect[]{new Rect(19 - lx, 34 - treadPullOffset / 2f - ly, 79, 360)};
                /*   treadRects = new Rect[]{new Rect(19 - lx, 20 - treadPullOffset / 2f - ly, 69, 380)};*/

                immunities.addAll(WHStatusEffects.palsy, WHStatusEffects.powerReduce2, WHStatusEffects.scare,
                        WHStatusEffects.rock, unmoving);

                abilities.add(
                        new PcShieldArcAbility() {{
                            whenShooting = false;
                            y = 160 / 8f;
                            radius = 60;
                            max = 18000;
                            regen = 1000 / 60f;
                            cooldown = 35 * 60f;
                            angle = 120;
                            width = 7f;
                            chanceDeflect = 0.15f;
                        }},
                        new CloseCombatAbility() {{
                            range = 200;
                            maxEnemies = 10;
                            damageMultiplier = 0.04f;
                        }});

                range = 250;

                weapons.add(new Weapon(name("tankC3-weapon2")) {
                    {
                        reload = 350;
                        x = 0;
                        y = -15 / 4f;
                        shootY = 165 / 4f;
                        cooldownTime = 180;
                        heatColor = WHPal.Heat;
                        layerOffset = 0.006f;
                        rotate = true;
                        rotateSpeed = 1;
                        inaccuracy = 4;
                        velocityRnd = 0.08f;
                        recoil = 6;
                        recoilTime = 180f;
                        mirror = false;
                        shootSound = shootForeshadow;
                        shootSoundVolume = 0.5f;
                        shake = 6;
                        shoot.firstShotDelay = 30;
                        shoot.shots = 2;
                        shoot.shotDelay = 20;

                        parts.add(
                                new RegionPart("-barrel") {
                                    {
                                        under = true;
                                        mirror = false;
                                        heatProgress = PartProgress.recoil;
                                        progress = PartProgress.recoil;
                                        moveY = -6 / 4f;
                                    }
                                }
                        );

                        bullet = new CritBulletType(4, 1000) {
                            {

                                width = 30;
                                height = width * 2;
                                hitSize = 18;
                                lifetime = 320 / speed;
                                lightningDamage = 50;
                                lightning = 4;
                                lightningLength = 10;

                                hitShake = 5;

                                frontColor = Pal.sapBullet;
                                Color c = lightningColor = trailColor = hitColor = backColor = Pal.sapBulletBack;
                                trailLength = 0;
                                trailChance = 0.8f;
                                trailInterval = 3;

                                trailEffect = WHFx.square(15, hitColor, 1, 45, 10);

                                chargeEffect = new MultiEffect(
                                        WHFx.trailCharge2(shoot.firstShotDelay, hitColor, 10, 2, 50, 3),
                                        WHFx.trailCharge(shoot.firstShotDelay, hitColor, 10, 2, 50, 3),
                                        WHFx.genericChargeCircle(shoot.firstShotDelay, hitColor, 10, 50)
                                );

                                shootEffect = new MultiEffect(
                                        WHFx.shoot3DWave(30, hitColor, 50, 5),
                                        WHFx.shootLine(30, 30));

                                despawnSound = hitSound = Sounds.none;

                                smokeEffect = smokeCloud;

                                fragBullets = 1;
                                fragRandomSpread = 0;
                                fragOffsetMax = fragOffsetMin = 0;
                                fragBullet = new LightningLinkerBulletType(0, 1000) {
                                    {
                                        size = width = height = 10;
                                        scaleLife = false;
                                        collides = false;
                                        hittable = false;
                                        lifetime = 90;

                                        splashDamage = damage;
                                        splashDamageRadius = 75;
                                        buildingDamageMultiplier = 2;

                                        frontColor = WHPal.SkyBlueF;
                                        lightningColor = lightColor = hitColor = trailColor = backColor = c;
                                        linkLightingDamage = 110;

                                        lightning = 3;
                                        lightningLength = 6;
                                        lightningLengthRand = 8;
                                        lightningDamage = 55;

                                        trailChance = 0.05f;
                                        trailEffect = new MultiEffect(
                                                WHFx.trailCharge2(shoot.firstShotDelay, hitColor, 15, 2, splashDamageRadius, 2),
                                                WHFx.trailCharge2(shoot.firstShotDelay, hitColor, 12, 2, splashDamageRadius, 1),
                                                WHFx.trailCharge(shoot.firstShotDelay, hitColor, 10, 2, splashDamageRadius, 1).startDelay(5)
                                        );

                                        hitEffect = despawnEffect = new MultiEffect(
                                                WHFx.instHit(hitColor, true, 3, 40),
                                                WHFx.generalExplosion(60, hitColor, splashDamageRadius, 6, true),
                                                WHFx.circleOut(60, hitColor, splashDamageRadius),
                                                WHFx.instRotation(60, hitColor, splashDamageRadius, 45, false),
                                                WHFx.trailCircleHitSpark(60f, hitColor, 10, splashDamageRadius * 1.5f, 1.6f, 13f));

                                        despawnSound = explosionTitan;
                                        hittable = false;

                                        linkRange = 80;
                                        effectLightningLength = 60;
                                        randomGenerateRange = 100;
                                        boltNum = 2;
                                        randomLightningNum = 2;
                                    }

                                    @Override
                                    public void despawned(Bullet b) {
                                        super.despawned(b);
                                        float damage = splashDamage * b.damageMultiplier() * 0.5f;
                                        Vec2 v = new Vec2().set(b);
                                        WHUnits.nearbyEnemies(b.team, v.x, v.y, splashDamageRadius * 2, unit -> {
                                            if (unit.within(v.x, v.y, splashDamageRadius * 2)) {
                                                unit.damage(damage);
                                                unit.apply(WHStatusEffects.rock, 180);
                                            }
                                        });
                                        WHSounds.blast.at(v.x, v.y, hitSoundPitch + Mathf.range(hitSoundPitchRange), hitSoundVolume);
                                    }

                                    @Override
                                    public void draw(Bullet b) {
                                        float fade = WHFx.fout(b.fin(Interp.pow2In), 0.15f);
                                        Draw.color(hitColor);
                                        Draw.z(Layer.effect);
                                        Fill.circle(b.x, b.y, 8 * WHFx.fout(b.fin(Interp.pow2In), 0.15f));

                                        for (float i : Mathf.signs) {
                                            WHFill.tri(b.x, b.y, width / 2 * b.foutpowdown(),
                                                    splashDamageRadius * b.foutpowdown() * Mathf.curve(b.fin(), 0, 0.1f), i * 90f + 90f);
                                        }
                                        Lines.stroke(3 * b.fout());
                                        WHLines.circle(b.x, b.y, splashDamageRadius * Mathf.curve(b.fin(), 0, 0.35f) * fade);

                                        Draw.color(frontColor);
                                        Fill.circle(b.x, b.y, 4 * WHFx.fout(b.fin(Interp.pow2In), 0.15f));
                                        Draw.reset();
                                    }

                                    @Override
                                    public void update(Bullet b) {
                                        super.update(b);
                                        Vec2 v = new Vec2().set(b);
                                        if (b.timer(1, 20)) {
                                            MainRenderer.addShockCircle(v.x, v.y, splashDamageRadius * 1.5f, 30, 0.3f);
                                            for (int j = 0; j < 4; ++j) {
                                                Drawn.randFadeLightningEffect(v.x, v.y, Mathf.random(100), Mathf.random(7, 12), hitColor, Mathf.chance(0.5));
                                            }
                                        }
                                    }
                                };
                            }

                            @Override
                            public void draw(Bullet b) {
                                float fade = Mathf.curve(b.fin(), 0, 0.35f);
                                Draw.color(hitColor);
                                Draw.z(Layer.effect);
                                Fill.circle(b.x, b.y, 8 * fade);
                                Draw.color(frontColor);
                                Fill.circle(b.x, b.y, 4 * fade);
                                Draw.reset();
                            }

                            @Override
                            public void update(Bullet b) {
                                super.update(b);
                                Vec2 v = new Vec2().set(b);
                                if (b.timer(1, 20)) {
                                    for (int j = 0; j < 2; ++j) {
                                        Drawn.randFadeLightningEffect(v.x, v.y, Mathf.random(100), Mathf.random(7, 12), hitColor, Mathf.chance(0.5));
                                    }
                                }
                            }
                        };
                    }
                });
                weapons.add(new Weapon(name("tankC3-weapon1")) {

                    {
                        x = -98 / 4f;
                        y = 21 / 4f;
                        layerOffset = 0.003f;
                        shootY = 62 / 4f;
                        rotate = true;
                        rotateSpeed = 2;
                        recoil = 1;
                        alternate = false;
                        reload = 6;
                        shake = 1f;
                        shootSound = shootFlame;
                        bullet = new FlameTrailBulletType(8, 150) {
                            {
                                splashDamage = damage / 2;
                                splashDamageRadius = 40;
                                hitSize = 10;
                                pierce = true;
                                pierceBuilding = true;
                                pierceCap = 3;
                                hittable = false;
                                status = WHStatusEffects.plasmaFireBurn;
                                statusDuration = 30;
                                trailLength = 15;
                                trailWidth = 12;
                                lifetime = 250 / speed;

                                hitColor = trailColor = backColor = Pal.lightPyraFlame;
                                width = 8;
                                height = width * 2.5f;

                                shootEffect = new WHEffect(60, 300, e -> {
                                    rand.setSeed(e.id);
                                    color(Pal.lightPyraFlame, Pal.darkPyraFlame, Color.gray, e.fin(Interp.smooth));

                                    randLenVectors(e.id, e.particles(e.id, 6), e.finpow() * (speed * lifetime - 10), e.rotation, 10, (x, y) -> {
                                        Fill.poly(e.x + x, e.y + y, 3, e.fout(Interp.smooth) * 8 * 0.85F, 60 + rand.random(360) * e.fin());
                                    });
                                    randLenVectors(e.id + 999, e.particles(e.id + 999, 6), e.finpow() * (speed * lifetime - 10), e.rotation, 15, (x, y) -> {
                                        Fill.circle(e.x + x, e.y + y, e.fout(Interp.smooth) * 8 * 0.85F);
                                    });
                                    Lines.stroke(2 * e.fout());
                                    randLenVectors(e.id, e.particles(e.id, 8), e.finpow() * (speed * lifetime / 2.5f), e.rotation, 10f, (x, y) -> {
                                        lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), e.finpow() * 12 * rand.random(0.5f, 1) + 1f);
                                    });
                                    Draw.z(EFFECT_BOTTOM);
                                    color(Pal.lightishGray, Color.gray.cpy().a(0.5f), e.fin());
                                    randLenVectors(e.id + 100, e.particles(e.id + 100, 4), e.finpow() * (speed * lifetime - 10), e.rotation, 15, (x, y) -> {
                                        Fill.circle(e.x + x, e.y + y, e.fout(Interp.smooth) * 10 * 0.85F);
                                    });
                                });
                                despawnEffect = none;
                                hitEffect = new WHEffect(12, e -> {
                                    color(Pal.lightPyraFlame, Pal.darkPyraFlame, Color.gray, e.fin(Interp.smooth));
                                    stroke(e.fout(Interp.smooth) * 2.2f);
                                    rand.setSeed(e.id);
                                    randLenVectors(e.id, e.particles(e.id, 8), e.finpow() * 30 * rand.random(1, 2.5f), e.rotation, 30 * rand.random(1, 3), (x, y) -> {
                                        Fill.poly(e.x + x, e.y + y, 3, e.fout(Interp.pow10In) * 4.3f * 0.85F, 60 + rand.random(360) * e.fin());
                                        lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), e.finpow() * 12 * rand.random(0.5f, 1) + 1f);
                                    });
                                });
                            }
                        };
                    }
                });
                weapons.add(new Weapon(name("machine-gun")) {
                    {
                        x = -29 / 4f;
                        y = 90 / 4f;

                        shootY = 22 / 4f;
                        rotate = true;
                        mirror = false;
                        rotateSpeed = 1f;
                        rotationLimit = 60;
                        layerOffset = 0.002f;
                        recoil = 2;

                        inaccuracy = 3.5f;
                        reload = 80;
                        cooldownTime = 45;
                        heatColor = WHPal.Heat;
                        shootCone = 15;
                        shootSound = shootSpectre;
                        shoot = new ShootAlternate() {
                            {
                                barrels = 3;
                                spread = 2;
                                shots = 9;
                                shotDelay = recoilTime = 6;
                            }
                        };

                        recoils = 3;
                        for (int i = 0; i < 3; i++) {
                            int f = i;
                            parts.add(new RegionPart("-barrel-" + f) {{
                                heatProgress = progress = PartProgress.recoil;
                                recoilIndex = f;
                                under = true;
                                moveY = -4f;
                            }});
                        }
                        bullet = new BasicBulletType(6f, 90) {{
                            pierceArmor = true;
                            lifetime = 280 / speed;
                            keepVelocity = false;
                            width = 8;
                            height = width * 3.5f;
                            spin = 1.4f;
                            trailLength = 0;
                            trailColor = hitColor = backColor = lightColor = lightningColor = WHPal.ShootOrangeLight;
                            shootEffect = Fx.shootSmallColor;
                            smokeEffect = Fx.hitLaserColor;
                            hitEffect = despawnEffect = new MultiEffect(
                                    WHFx.linePolyOut(20, hitColor, 30, 3, 4, 0),
                                    WHFx.square(60, hitColor, 5, 20, 4)
                            );
                            frontColor = Color.white;

                            pierceCap = 2;
                            lightning = 2;
                            lightningLength = 12;
                            lightningDamage = 45;
                        }};
                    }
                });
            }
        };

        tankC2 = new TankEn2UnitType("tankC2") {
            @Override
            public void init() {
                super.init();
                naval = false;
                hovering = true;
                initPathType();
            }

            public void initPathType() {
                flowfieldPathType =
                        Pathfinder.costHover;
                pathCost = ControlPathfinder.costHover;
                pathCostId = ControlPathfinder.costTypes.indexOf(pathCost);
            }

            {
                constructor = () -> new TankEn2Unit() {{
                    LandSpeedMultiplier = 1f;
                }};

                pickupUnits = true;
                hovering = true;
                squareShape = true;

                payloadCapacity = (3 * 3) * tilePayload;

                hitSize = 40;
                speed = 1f;
                rotateSpeed = 1.3f;
                health = 36000;
                armor = 24;
                itemCapacity = 0;
                floorMultiplier = 0.6f;

                outlineRadius = 3;
                outlineColor = WHPal.Outline;
                parts.addAll(
                        new HoverPart() {{
                            x = -71 / 4f;
                            y = 104f / 4f;
                            radius = 80 / 4f;
                            stroke = 5;
                            color = Pal.slagOrange;
                            layerOffset = -0.001f;
                            mirror = true;
                            rotation = 45f;
                        }},
                        new HoverPart() {{
                            x = -71 / 4f;
                            y = -104f / 4f;
                            radius = 80 / 4f;
                            color = Pal.slagOrange;
                            stroke = 5;
                            layerOffset = -0.001f;
                            mirror = true;
                            rotation = 45f;
                        }}
                );

                abilities.add(new EnergyFieldAbility(120, 90, 300) {{
                    statusDuration = 60f * 2f;
                    status = WHStatusEffects.palsy;
                    maxTargets = 5;
                    healPercent = 1f;
                    color = WHPal.ShootOrange;
                    layer = Layer.groundUnit - 1f;
                    sameTypeHealMult = 0.5f;
                    effectRadius = 25;
                }});

                weapons.addAll(
                        new Weapon(name("tankC2-weapon1")) {
                            {
                                layerOffset = 0.05f;
                                y = -12 / 4f;
                                x = 0;
                                reload = 150;
                                mirror = false;
                                continuous = true;
                                recoil = 2f;
                                recoilTime = 60;
                                shootSound = WHSounds.laser5;
                                heatColor = WHPal.thurmixRed;

                                rotate = true;
                                rotateSpeed = 1.3f;

                                shootY = 163 / 4f;
                                shootX = 15 / 4f;

                                shoot.firstShotDelay = 30;

                                parts.addAll(
                                        new RegionPart("-barrel") {{
                                            under = true;
                                            layerOffset = -0.001f;
                                            x = 15 / 4f;
                                            y = 107 / 4f;
                                            heatProgress = progress = PartProgress.recoil;
                                            heatColor = WHPal.thurmixRed;
                                            moveY = -30 / 4f;
                                        }});

                                parentizeEffects = true;

                                bullet = new PointLaserBeamBulletType(150) {
                                    {
                                        lifetime = 160;
                                        length = 350;
                                        blockArmorMultiplier = armorMultiplier = 0.5f;
                                        Color c = hitColor = WHPal.SkyBlue;
                                        colors = new Color[]{c.cpy(), c.cpy().a(0.2f), c.cpy().a(0.45f), c.cpy().a(0.8f), Color.white};
                                        splashDamage = damage / 2;
                                        splashDamageRadius = 35;
                                        damageInterval = 6;
                                        fadeTime = 30;
                                        extensionSpeed = 1;
                                        beamEffect = WHFx.square(30, hitColor, 3, 25, 5);
                                        hitEffect = WHFx.hitSpark(30, hitColor, 4, splashDamageRadius, 1, 7f);
                                    }

                                    @Override
                                    public void update(Bullet b) {
                                        super.update(b);
                                        if (!(b instanceof PointLaserBeamBullet data)) return;
                                        float rotation = b.rotation();
                                        float len = b.fdata * Mathf.curve(b.fout(), 0, 0.2f);
                                        Tmp.v1.trns(b.rotation() - 180, len);
                                        float endX = data.startX + Angles.trnsx(rotation, data.currentLength);
                                        float endY = data.startY + Angles.trnsy(rotation, data.currentLength);

                                        if (b.timer.get(1, damageInterval) && b.fin() < 0.8f) {
                                            Damage.collideLine(b, b.team, Tmp.v1.x + endX, Tmp.v1.y + endY, b.rotation(), len, false, laserAbsorb, pierceCap);
                                        }
                                    }

                                    @Override
                                    public void draw(Bullet b) {
                                        if (!(b instanceof PointLaserBeamBullet data)) return;

                                        float rotation = b.rotation();
                                        float endX = data.startX + Angles.trnsx(rotation, data.currentLength);
                                        float endY = data.startY + Angles.trnsy(rotation, data.currentLength);
                                        float fade = Mathf.clamp(b.time > b.lifetime - fadeTime ?
                                                1f - (b.time - (b.lifetime - fadeTime)) / fadeTime : 1f);
                                        float pulse = 1f - oscMag + Mathf.absin(Time.time, oscScl, oscMag);
                                        float layerWidth = width;

                                        float len = b.fdata * Mathf.curve(b.fout(), 0, 0.2f);
                                        Tmp.v2.trns(b.rotation() - 180, len);
                                        float startX = Tmp.v2.x + endX;
                                        float startY = Tmp.v2.y + endY;

                                        for (int i = 0; i < colors.length; i++) {
                                            Color color = colors[i];
                                            float startWidth = layerWidth * fade * pulse;
                                            float startHalf = startWidth * 0.5f;
                                            float endWidth = startHalf * 0.75f;
                                            float startColor = Tmp.c1.set(color).a(color.a * fade * pulse).toFloatBits();
                                            float endColor = Tmp.c2.set(color).a(0.4f).toFloatBits();

                                            Draw.z(Layer.bullet - 0.001f + i * 0.0009f);
                                            Fill.quad(
                                                    startX + Angles.trnsx(rotation + 90f, startHalf),
                                                    startY + Angles.trnsy(rotation + 90f, startHalf),
                                                    startColor,
                                                    startX - Angles.trnsx(rotation + 90f, startHalf),
                                                    startY - Angles.trnsy(rotation + 90f, startHalf),
                                                    startColor,
                                                    endX - Angles.trnsx(rotation + 90f, endWidth),
                                                    endY - Angles.trnsy(rotation + 90f, endWidth),
                                                    endColor,
                                                    endX + Angles.trnsx(rotation + 90f, endWidth),
                                                    endY + Angles.trnsy(rotation + 90f, endWidth),
                                                    endColor
                                            );

                                            Draw.color(startColor);
                                            Fill.circle(startX, startY, startWidth * 1.1f);
                                            Draw.color(endColor);
                                            Fill.circle(endX, endY, endWidth * 1.2f);

                                            layerWidth *= lengthFalloff;
                                        }

                                        Draw.reset();
                                    }

                                    @Override
                                    public void hitEntity(Bullet b, Hitboxc other, float initialHealth) {
                                        super.hitEntity(b, other, initialHealth);
                                        if (other instanceof Shieldc h && h.shield() > 5000) {
                                            PositionLightning.createEffect(Tmp.v1, b.fdata, b.rotation(), lightningColor, 2, PositionLightning.WIDTH);
                                            h.damage(h.shield() * 0.1f * damageInterval / 60);
                                        }
                                    }
                                };
                                /*= new CritBulletType(20, 1000) {
                                    {
                                        pierceArmor = true;
                                        lifetime = 380 / speed;
                                        keepVelocity = false;
                                        splashDamage = damage / 4f;
                                        splashDamageRadius = 32;
                                        pierceDamageFactor = 0.33f;
                                        reflectable = absorbable = false;
                                        width = 2.5f;
                                        height = 100;

                                        pierceCap = 2;

                                        shrinkX = shrinkY = 0;
                                        frontColor = WHPal.SkyBlueF;
                                        trailColor = hitColor = backColor = lightColor = lightningColor = WHPal.SkyBlue;

                                        chargeEffect = new MultiEffect(
                                                WHFx.trailCharge(shoot.firstShotDelay, hitColor, 10, 2, 50, 3),
                                                WHFx.genericChargeCircle(shoot.firstShotDelay, hitColor, 10, 50)
                                        );

                                        shootEffect = new MultiEffect(
                                                WHFx.lineCircleOut(30, hitColor, 30, 2),
                                                WHFx.shootLine(10, 20),
                                                Fx.shootBig);
                                        smokeEffect = Fx.hitLaserColor;
                                        trailChance = 0.5f;
                                        trailEffect = WHFx.hitPoly(30, hitColor, hitColor, 1, 15, 4, 6, 60);

                                        hitEffect = new MultiEffect(
                                                WHFx.instHit(hitColor, true, 2, splashDamageRadius),
                                                WHFx.square(30, hitColor, 10, splashDamageRadius, 6),
                                                WHFx.lineCircleOut(30, hitColor, splashDamageRadius, 2),
                                                WHFx.hitSpark(30f, hitColor, 10, splashDamageRadius, 1.4f, 10f)
                                        );
                                        despawnEffect = new MultiEffect(
                                                WHFx.lineCircleOut(30, hitColor, 60, 2),
                                                WHFx.generalExplosion(12, hitColor, splashDamageRadius * 1.5f, 8, false),
                                                WHFx.trailCircleHitSpark(90, hitColor, 10, splashDamageRadius * 1.5f, 1.7f, 12)
                                        );
                                        hitSound = Sounds.none;
                                    }

                                    @Override
                                    public void draw(Bullet b) {
                                        float inp = b.fin(Interp.slope);
                                        Draw.color(backColor);
                                        Lines.stroke(width);
                                        Lines.lineAngleCenter(b.x, b.y, b.rotation(), height * inp);
                                        Draw.color(frontColor);
                                        Lines.stroke(width);
                                        Lines.lineAngleCenter(b.x, b.y, b.rotation(), (height / 2.5f) * inp);
                                        Draw.reset();
                                    }

                                    @Override
                                    public void hitEntity(Bullet b, Hitboxc other, float initialHealth) {
                                        super.hitEntity(b, other, initialHealth);
                                        if (other instanceof Shieldc h && h.shield() > damage * 3f) {
                                            h.damage(h.shield() * 0.1f + b.damage * 3f);
                                        }
                                    }
                                };
                            }*/
                            }
                        }
                );

                Weapon tankEn2Weapon2 = new Weapon(name("gun-mount")) {
                    {
                        shootY = 22 / 4f;
                        reload = 90;
                        rotate = true;
                        rotateSpeed = 1.6f;
                        shootSound = shootTank;
                        recoil = 1;

                        mirror = true;

                        bullet = new BasicBulletType(8f, 120) {{
                            sprite = "missile-large";
                            width = 9.5f;
                            height = 13f;
                            lifetime = 270 / speed;
                            hitSize = 6f;
                            shootEffect = Fx.shootTitan;
                            smokeEffect = Fx.shootSmokeTitan;
                            hitColor = backColor = trailColor = WHPal.ShootOrange;
                            frontColor = WHPal.ShootOrangeLight;
                            trailWidth = 3.1f;
                            trailLength = 8;
                            hitEffect = despawnEffect = Fx.blastExplosion;
                            splashDamageRadius = 20f;
                            splashDamage = 50f;

                            fragOnHit = false;
                            fragRandomSpread = 0f;
                            fragSpread = 10f;
                            fragBullets = 3;
                            fragVelocityMin = 1f;
                            despawnSound = explosionDull;

                            fragBullet = new CritBulletType(8f, 50) {{
                                sprite = "missile-large";
                                width = 8f;
                                height = 12f;
                                lifetime = 15f;
                                hitSize = 4f;
                                hitColor = backColor = trailColor = WHPal.ShootOrange;
                                frontColor = WHPal.ShootOrangeLight;
                                trailWidth = 2.8f;
                                trailLength = 6;
                                hitEffect = despawnEffect = Fx.blastExplosion;
                                splashDamageRadius = 10f;
                                splashDamage = 20f;
                            }};
                        }};
                    }
                };

                weapons.addAll(
                        copyAndMove(tankEn2Weapon2, 89 / 4f, -59 / 4f),
                        copyAndMove(tankEn2Weapon2, 87 / 4f, 27 / 4f)
                );
            }
        };

        tankC1 = new WHTankUnitType("tankC1") {
            {
                constructor = TankUnit::create;

                hitSize = 40;
                speed = 1f;
                rotateSpeed = 1.5f;
                squareShape = true;
                omniMovement = false;
                rotateMoveFirst = true;
                envDisabled = Env.none;
                health = 20000;
                armor = 24;
                itemCapacity = 0;
                floorMultiplier = 0.6f;

                outlineRadius = 3;
                outlineColor = WHPal.Outline;
                float lx = 200 / 2f, ly = 250 / 2f;
                treadPullOffset = 8;
                treadFrames = 16;
                treadRects = new Rect[]{new Rect(11 - lx, 6 + 4 - ly, 51, 232)};

                abilities.addAll(new AccelerateReload(300, 60, 5, 150));

                weapons.addAll(
                        new Weapon(name("tankC1-weapon1")) {{
                            layerOffset = 0.04f;
                            y = -19 / 4f;
                            x = 0;
                            reload = 30;
                            mirror = false;
                            ejectEffect = casing3Double;
                            recoil = 2f;
                            shootSound = Sounds.shootDisperse;
                            inaccuracy = 4f;
                            velocityRnd = 0.15f;
                            xRand = 0.3f;
                            recoils = 4;
                            heatColor = WHPal.thurmixRed;

                            rotate = true;
                            rotateSpeed = 2f;

                            shoot = new ShootAlternate() {{
                                barrels = 4;
                                spread = 8 / 4f;
                            }};

                            shootY = 120 / 4f;
                            shootX = 0;

                            float x1 = -14 / 4f, x2 = 0 / 4f, x3 = 14f / 4f,
                                    move = 14f / 4f, y1 = 80 / 4f;

                            parts.addAll(
                    /*new RegionPart("-barrel"){{
                        under = true;
                        layerOffset = -0.0012f;
                        x = x1;
                        y = y1;
                        heatProgress = progress = PartProgress.reload.curve(Interp.smooth).delay(0.2f);
                        heatColor = WHPal.thurmixRed;
                        moveX = move;
                        *//*  moves.add(new PartMove(PartProgress.reload.mul(-0.5f).add(PartProgress.reload).mul(2), move, 0, 0));*//*
                        recoilIndex = 0;
                    }},
                    new RegionPart("-barrel"){{
                        under = true;
                        layerOffset = -0.001f;
                        x = x2;
                        y = y1;
                        heatProgress = progress = PartProgress.reload.curve(Interp.smooth).delay(0.1f);
                        heatColor = WHPal.thurmixRed;
                        moveX = move;
                        *//* moves.add(new PartMove(PartProgress.reload.mul(-0.5f).add(PartProgress.reload).mul(2), move, 0, 0));*//*
                        recoilIndex = 1;
                    }},
                    new RegionPart("-barrel"){{
                        under = true;
                        layerOffset = -0.0014f;
                        x = x3;
                        y = y1;
                        heatProgress = progress = PartProgress.reload.curve(Interp.smooth).delay(0.2f);
                        heatColor = WHPal.thurmixRed;
                        moveX = -move;
                        *//* moves.add(new PartMove(PartProgress.reload.mul(-0.5f).add(PartProgress.reload).mul(2),-2* move, 0, 0))*//*
                        recoilIndex = 2;
                    }},
                    new RegionPart("-barrel"){{
                        under = true;
                        layerOffset = -0.0013f;
                        x = x2;
                        y = y1;
                        heatProgress = progress = PartProgress.reload.curve(Interp.smooth).delay(0.1f);
                        heatColor = WHPal.thurmixRed;
                        moveX = -move;
                        *//* moves.add(new PartMove(PartProgress.reload.mul(-0.5f).add(PartProgress.reload).mul(2),-2* move, 0, 0))*//*
                        ;
                        recoilIndex = 3;
                    }}*/
                                    new BarrelPart("-barrel") {{
                                        x = x2;
                                        y = y1 + recoil / 4f;
                                        intervalWidth = 16 / 4f;
                                        reloadProgress = heatProgress = progress = PartProgress.recoil;
                                    }}
                            );

                            bullet = new CritBulletType(16f, 140, name("pierce")) {{
                                lifetime = 300 / speed;
                                keepVelocity = false;
                                splashDamageRadius = 40;
                                pierceCap = 3;
                                width = 10;
                                height = width * 3;
                                trailWidth = width / 3;
                                trailLength = 5;
                                shrinkX = shrinkY = 0;
                                frontColor = WHPal.ShootOrangeLight;
                                trailColor = hitColor = backColor = lightColor = lightningColor = WHPal.ShootOrange;
                                mixColorFrom = mixColorTo = hitColor;
                                shootEffect = new MultiEffect(
                                        WHFx.shootLine(10, 20),
                                        Fx.shootBig);
                                smokeEffect = Fx.hitLaserColor;
                                trailChance = 0.5f;
                                trailEffect = WHFx.square(30, hitColor, 2, 30, 4);
                                hitEffect = WHFx.square(35, hitColor, 10, splashDamageRadius, 6);
                                despawnEffect = new MultiEffect(
                                        WHFx.instHit(hitColor, true, 2, splashDamageRadius),
                                        WHFx.generalExplosion(12, hitColor, 40, 8, false)
                                );
                                hitSound = Sounds.none;
                            }};
                        }}
                );

                weapons.add(new Weapon(name("laser-weapon-1")) {
                    {

                        y = 22 / 4f;
                        x = 73 / 4f;
                        reload = 80;
                        ejectEffect = Fx.none;
                        recoil = 2f;
                        shootSound = WHSounds.laser3;
                        shoot = new ShootAlternate() {{
                            shotDelay = 8;
                            shots = 2;
                            spread = 16f / 4f;
                        }};

                        rotate = true;
                        rotateSpeed = 1.5f;

                        shootY = 16 / 4f;

                        bullet = new RailBulletType() {{
                            length = 300;
                            damage = 80;
                            pointEffectSpace = 10f;
                            hitColor = WHPal.ShootOrange;
                            hitEffect = endEffect = Fx.hitBulletColor;
                            pierceDamageFactor = 0.95f;

                            smokeEffect = Fx.colorSpark;

                            endEffect = new Effect(14f, e -> {
                                color(e.color);
                                Drawf.tri(e.x, e.y, e.fout() * 1.5f, 5f, e.rotation);
                            });

                            shootEffect = new Effect(10, e -> {
                                color(e.color);
                                float w = 1.2f + 7 * e.fout();

                                Drawf.tri(e.x, e.y, w, 30f * e.fout(), e.rotation);
                                color(e.color);

                                for (int i : Mathf.signs) {
                                    Drawf.tri(e.x, e.y, w * 0.9f, 18f * e.fout(), e.rotation + i * 90f);
                                }

                                Drawf.tri(e.x, e.y, w, 4f * e.fout(), e.rotation + 180f);
                            });

                            lineEffect = new Effect(20f, e -> {
                                if (!(e.data instanceof Vec2 v)) return;

                                color(e.color);
                                stroke(e.fout() * 0.9f + 1.2f);

                                Fx.rand.setSeed(e.id);
                                for (int i = 0; i < (length / pointEffectSpace) - 1; i++) {
                                    Fx.v.trns(e.rotation, Fx.rand.random(8f, v.dst(e.x, e.y) - 8f));
                                    Lines.lineAngleCenter(e.x + Fx.v.x, e.y + Fx.v.y, e.rotation + e.finpow(), e.foutpowdown() * 20f * Fx.rand.random(0.5f, 1f) + 0.3f);
                                }

                                e.scaled(14f, b -> {
                                    stroke(b.fout() * 1.5f);
                                    color(e.color);
                                    Lines.line(e.x, e.y, v.x, v.y);
                                });
                            });
                        }};
                    }
                });

            }
        };

        tankD1 = new WHTankUnitType("tankD1") {

            {
                constructor = TankUnit::create;

                hitSize = 32;
                speed = 1.1f;
                rotateSpeed = 1.5f;
                health = 17000;
                armor = 24;
                itemCapacity = 0;
                floorMultiplier = 0.6f;

                outlineRadius = 3;
                outlineColor = WHPal.Outline;
                float lx = 112f, ly = 120f;
                /*   treadPullOffset = 8;*/
                treadFrames = 16;
                treadRects = new Rect[]{new Rect(16 - lx, 8 /*- treadPullOffset*/ - ly, 52, 224)};
                targetAir = false;

                weapons.add(new Weapon(name("tankD1-weapon2")) {
                    {
                        x = 0;
                        y = -36 / 4f;
                        shootY = 54 / 4f;
                        layerOffset = 0.002f;
                        rotate = true;
                        rotateSpeed = 0.8f;
                        cooldownTime = 100;
                        heatColor = WHPal.Heat;
                        mirror = false;
                        inaccuracy = 10;
                        reload = 300;
                        velocityRnd = 0.1f;
                        xRand = 3;

                        shootSound = shootMissileLarge;


                        shoot = new ShootMulti(
                                new ShootAlternate() {{
                                    spread = 52 / 2f;
                                    shots = 8;
                                    shotDelay = 10;
                                }},
                                new ShootHelix() {
                                    {
                                        shotDelay = 5;
                                        scl = 12;
                                        mag = 1;
                                    }

                                    @Override
                                    public void shoot(int totalShots, BulletHandler handler, Runnable barrelIncrementer) {
                                        for (int i = 0; i < shots; i++) {
                                            for (int sign : Mathf.signs) {
                                                handler.shoot(0, 0, 0, firstShotDelay + shotDelay * i,
                                                        b -> b.moveRelative(0f, Mathf.sin(b.time + offset, scl,
                                                                mag * Mathf.randomSeed(b.id, 0.5f, 1f) * sign)));
                                            }
                                        }
                                    }
                                }
                        );

                        bullet = new CritMissileBulletType(8, 200, name("large-missile")) {
                            {
                                buildingDamageMultiplier = 2.5f;
                                collidesAir = false;
                                width = 25;
                                height = width * 2;
                                shrinkX = shrinkY = 0f;

                                shootCone = 180f;

                                lengthOffset = width - 2;
                                flameWidth = 2.5f;
                                flameLength = 5;

                                lightningColor = hitColor = trailColor = WHPal.ShootOrange;

                                Color c = WHPal.ShootOrange.cpy().lerp(Color.orange, 0.25f);
                                colors = new Color[]{c.a(0.55f), c.a(0.7f), c.a(0.8f), c, Color.white};

                                lifetime = 450 / speed;
                                trailLength = 10;
                                trailWidth = 1.5f;
                                statusDuration = 5;
                                status = WHStatusEffects.melta;


                                splashDamage = damage * 0.7f;
                                splashDamageRadius = 56;
                                homingDelay = 25;
                                homingPower = 0.03f;

                                trailInterval = 2;
                                trailChance = 0.15f;

                                trailEffect = WHFx.smokeTrail;
                                despawnEffect = hitEffect = new MultiEffect(
                                        WHFx.generalExplosion(40, hitColor, splashDamageRadius, 8, false),
                                        WHFx.hitCircle(40, Pal.lightishGray, Pal.gray, 10, splashDamageRadius, 6),
                                        WHFx.lineCircleOut(5, hitColor, splashDamageRadius, 5)
                                );
                                despawnSound = explosionDull;
                                smokeEffect = hugeSmoke;
                                shootEffect = shootBigColor;
                                lightningDamage = 20;
                                lightning = 2;
                                lightningLength = 12;
                            }

                            @Override
                            public void updateHoming(Bullet b) {
                                if (homingPower > 0.0001f && b.time >= homingDelay && b.owner instanceof Unit owner) {
                                    Teamc sharedTarget = null;
                                    if (owner.mounts != null) {
                                        for (WeaponMount mount : owner.mounts) {
                                            if (mount == null || mount.weapon == null) continue;
                                            if (!mount.weapon.name.endsWith("tankD1-weapon1")) continue;
                                            sharedTarget = mount.target;
                                            break;
                                        }
                                    }

                                    if (sharedTarget != null
                                            && sharedTarget.team() != b.team
                                            && sharedTarget.isAdded()
                                            && !b.hasCollided(sharedTarget.id())
                                            && sharedTarget.within(b.x, b.y, homingRange)) {
                                        b.vel.setAngle(Angles.moveToward(
                                                b.rotation(),
                                                b.angleTo(sharedTarget),
                                                homingPower * 3 * Time.delta * 50f
                                        ));
                                        return;
                                    }
                                }

                                super.updateHoming(b);
                            }
                        };
                    }
                });
                weapons.add(new Weapon(name("tankD1-weapon1")) {
                    {
                        x = 0;
                        y = 12 / 4f;
                        reload = 60f;
                        rotate = true;
                        rotateSpeed = 1f;
                        rotationLimit = 150f;
                        autoTarget = continuous = true;
                        controllable = false;
                        shootY = 4;
                        alternate = false;
                        shootCone = 15;
                        shootSound = loopPulse;
                        bullet = new MoveSuppressionBullet(15, 400, 0.1f) {{
                            lifetime = 240f;
                            statusEffect = WHStatusEffects.powerReduce1;
                            maxRange = findRange;
                            color = WHPal.ShootOrange.cpy().lerp(Color.white, 0.2f);
                        }};
                    }

                    @Override
                    protected Teamc findTarget(Unit unit, float x, float y, float range, boolean air, boolean ground) {
                        return Units.closestEnemy(unit.team, x, y, range + Math.abs(shootY), u -> u.checkTarget(true, true));
                    }
                });
            }
        };

        tankD2 = new WHTankUnitType("tankD2") {

            {
                constructor = TankUnit::create;

                hitSize = 32;
                speed = 1.1f;
                rotateSpeed = 1.5f;
                health = 20000;
                armor = 24;
                itemCapacity = 0;
                floorMultiplier = 0.6f;

                outlineRadius = 3;
                outlineColor = WHPal.Outline;
                float lx = 112f, ly = 120f;
                /*   treadPullOffset = 8;*/
                treadFrames = 16;
                treadRects = new Rect[]{new Rect(16 - lx, 8 /*- treadPullOffset*/ - ly, 52, 224)};
                range = 300;

                weapons.add(new Weapon(name("tankD2-weapon1")) {
                    {
                        x = 0;
                        y = -14 / 4f;
                        shootY = 92 / 4f;
                        layerOffset = 0.01f;
                        rotate = true;
                        rotateSpeed = 1f;
                        cooldownTime = 100;
                        heatColor = WHPal.SkyBlue;
                        mirror = false;
                        inaccuracy = 1;
                        reload = 150;
                        recoilTime = 60;
                        recoil = 2;

                        shootSound = WHSounds.rifleLaser;

                        shoot = new ShootAlternate() {{
                            spread = 32 / 2f;
                            shots = 2;
                            shotDelay = 14;
                        }};

                        recoils = 2;

                        parts.add(new RegionPart("-barrel-l") {
                            {
                                moveY = -20 / 4f;
                                under = true;
                                recoilIndex = 0;
                                progress = heatProgress = PartProgress.recoil;
                            }
                        }, new RegionPart("-barrel-r") {
                            {
                                moveY = -20 / 4f;
                                recoilIndex = 1;
                                under = true;
                                progress = heatProgress = PartProgress.recoil;
                            }
                        });

                        bullet = new CritBulletType(20, 450) {
                            {
                                pierceArmor = true;
                                lifetime = 350 / speed;
                                splashDamageRadius = 40f;
                                keepVelocity = false;
                                pierceDamageFactor = 0.5f;
                                shieldDamageMultiplier = 8;
                                reflectable = absorbable = false;
                                width = 2.5f;
                                height = 100;

                                pierceCap = 2;

                                shrinkX = shrinkY = 0;
                                frontColor = WHPal.SkyBlueF;
                                trailColor = hitColor = backColor = lightColor = lightningColor = WHPal.SkyBlue;

                                shootEffect = new MultiEffect(
                                        WHFx.shoot3DWave(30, hitColor, 40, 5),
                                        WHFx.lineCircleOut(30, hitColor, 30, 2),
                                        WHFx.shootLine(10, 20),
                                        Fx.shootBig);

                                smokeEffect = Fx.hitLaserColor;
                                trailChance = 0.5f;
                                trailEffect = WHFx.hitPoly(30, hitColor, hitColor, 1, 15, 4, 6, 60);

                                hitEffect = new MultiEffect(
                                        WHFx.instHit(hitColor, true, 2, splashDamageRadius),
                                        WHFx.square(30, hitColor, 10, splashDamageRadius, 6),
                                        WHFx.lineCircleOut(30, hitColor, splashDamageRadius, 2),
                                        WHFx.hitSpark(30f, hitColor, 10, splashDamageRadius, 1.4f, 10f)
                                );
                                despawnEffect = new MultiEffect(
                                        WHFx.lineCircleOut(30, hitColor, 60, 2),
                                        WHFx.generalExplosion(12, hitColor, splashDamageRadius * 1.5f, 8, false),
                                        WHFx.trailCircleHitSpark(90, hitColor, 10, splashDamageRadius * 1.5f, 1.7f, 12)
                                );
                                hitSound = Sounds.none;
                            }

                            @Override
                            public void draw(Bullet b) {
                                float inp = b.fin(Interp.slope);
                                Draw.color(backColor);
                                Lines.stroke(width);
                                Lines.lineAngleCenter(b.x, b.y, b.rotation(), height * inp);
                                Draw.color(frontColor);
                                Lines.stroke(width);
                                Lines.lineAngleCenter(b.x, b.y, b.rotation(), (height / 2.5f) * inp);
                                Draw.reset();
                            }
                        };
                    }
                });
                weapons.add(new Weapon(name("machine-gun-1")) {
                    {
                        y = 1 / 4f;
                        x = 71 / 4f;
                        reload = 35;
                        ejectEffect = Fx.none;
                        recoil = 2f;
                        shootSound = WHSounds.machineGunShoot;

                        rotate = true;
                        rotateSpeed = 1.5f;

                        shootY = 16 / 4f;

                        bullet = new DelayedPointBulletType() {{
                            lifetime = 60;
                            damage = 140;
                            maxRange = range = 300;
                            width = 16f;
                            square = true;

                            Color c = hitColor = lightningColor = WHPal.ShootOrange.cpy();
                            shootEffect = WHFx.hitSpark(20, c, 10, 20, 1, 5f);
                            colors = new Color[]{c.a(0.3f), c.a(0.7f), c, Color.white};
                            hitEffect = despawnEffect = new MultiEffect(
                                    WHFx.linePolyOut(30, hitColor, 15, 3, 4, 0)
                            );
                        }};
                    }
                });
            }
        };

        Mecha7 = new TitanUnitType("mecha7") {
            {
                constructor = TitanUnit::create;
                speed = 0.45f;
                hitSize = 80;
                rotateSpeed = 0.6f;
                health = 260 * 1000f;
                armor = 50;
                mechStepParticles = true;
                stepShake = 2;
                mechFrontSway = 1.5f;
                mechSideSway = 1.3F;
                stepSound = Sounds.mechStepHeavy;

                outlineRadius = 3;
                outlineColor = WHPal.Outline;
               /* abilities.add(
                new EllipseForceFieldAbility(500 / 4f, 400 / 4f, 12, 10000, 90 * 60f, 0.3f, 30){{
                    shader = true;
                    Regen = true;
                    regenThreshold = 0.3f;
                    reflectChance = 0.2f;
                    percentRegen = true;
                    percentRegenAmount = 0.06f;
                    damageReduction = true;
                    damageReductionAmount = 0.25f;

                    fullAbsorb = true;
                    healthThresholds = new float[]{0.8f, 0.4f};
                    fullAbsorbDuration = 60 * 8f;
                }});*/


                weapons.add(new Weapon(name("mecha7-weapon1")) {
                    {
                        reload = 200;
                        x = -185 / 4f;
                        y = 15f / 4f;

                        continuous = true;
                        alternate = false;

                        rotate = true;
                        top = false;
                        layerOffset = -0.001f;
                        rotateSpeed = 0.4f;
                        rotationLimit = 35;
                        recoil = 8;
                        recoilTime = 120;
                        shootCone = 20f;
                        inaccuracy = 0;
                        shootSound = WHSounds.abyssalGlareLoop;
                        shake = 5;

                        shootY = 175 / 4f;

                        bullet = new LaserBeamBulletType() {
                            {
                                damage = 150;
                                width = 28;
                                length = 100;
                                moveInterp = Interp.pow3Out;
                                extensionProportion = 450 / length;
                                damageInterval = 6;
                                damageMult = 4f;
                                lifetime = 180;

                                pierceCap = 3;

                                triCap = true;
                                drawPositionLighting = true;
                                renderingDistortion = true;
                                pathDistortionRectStrength = 1f;
                                pathDistortionRectWidthScale = 2.5f;
                                pathDistortionRectLife = 60f;

                                rotate = true;
                                rotateAngle = 5;
                                moveSpeed = 0.05f;

                                Color c = lightningColor = hitColor = WHPal.ShootOrange.cpy();
                                colors = new Color[]{c.a(0.2f), c.a(0.5f), c.a(0.7f), c, Color.white};

                                hitEffect = new MultiEffect(
                                        WHFx.generalExplosion(10, hitColor, 40, 2, false),
                                        WHFx.hitCircle(15, hitColor, Color.lightGray, 6, 40, 8),
                                        WHFx.hitSpark(20, hitColor, 6, 40, 1.5f, 10)
                                );
                            }

                            @Override
                            public void hitEntity(Bullet b, Hitboxc entity, float health) {
                                super.hitEntity(b, entity, health);
                                if (entity instanceof Unit u && u.hitSize > 150) {
                                    u.damagePierce(damage);
                                    u.shield(u.shield() - damage * 3);
                                }
                            }
                        };
                    }
                });

                weapons.add(new Weapon(name("mecha7-plasma")) {
                    {
                        x = 165 / 4f;
                        y = -54 / 4f;
                        reload = 240;
                        rotate = true;
                        layerOffset = 0.001f;
                        rotateSpeed = 1.5f;
                        rotationLimit = 120;
                        recoil = 3;
                        recoilTime = 60;
                        cooldownTime = 120;
                        heatColor = WHPal.SkyBlue;

                        shootCone = 20f;
                        inaccuracy = 2;
                        shootSound = WHSounds.laser4;
                        shake = 2;

                        shootY = 100 / 4f;

                        shoot.firstShotDelay = 70;
                        parentizeEffects = true;

                        bullet = new TrailFadeBulletType(15, 1500, name("energy-bullet")) {
                            {
                                lifetime = 450 / speed;

                                hitBlinkTrail = false;

                                width = 15;
                                height = width * 2.7f;

                                frontColor = WHPal.SkyBlueF;
                                lightColor = backColor = trailColor = hitColor = lightningColor = WHPal.SkyBlue;
                                lightning = 3;
                                lightningDamage = 50;
                                lightningLength = 10;
                                lightningLengthRand = 10;


                                chargeEffect = new MultiEffect(
                                        WHFx.trailCharge(shoot.firstShotDelay + 1, frontColor, 18, 2, 120, 2).followParent(true),
                                        WHFx.trailCharge(shoot.firstShotDelay + 1, frontColor, 15, 2, 90, 2).followParent(true),
                                        WHFx.trailCharge(shoot.firstShotDelay + 1, frontColor, 10, 2, 60, 2).followParent(true),
                                        WHFx.genericChargeCircle(shoot.firstShotDelay + 1, frontColor, 8, splashDamageRadius * 0.5f).followParent(true)
                                );

                                pierceArmor = true;

                                status = WHStatusEffects.plasma;
                                statusDuration = 150;

                                trailLength = 10;
                                trailWidth = width / 4f;
                                trailInterval = 1f;
                                trailEffect = new MultiEffect(
                                        WHFx.hitPoly(30, hitColor, hitColor, 3, 30, 7, 6, 60)
                                );

                                splashDamage = 800;
                                splashDamageRadius = 90;

                                hitEffect = new MultiEffect(
                                        WHFx.instRotation(90, hitColor, splashDamageRadius * 1.2f, 45, false),
                                        WHFx.generalExplosion(45, hitColor, 60, 10, false),
                                        WHFx.hitSpark(45, hitColor, 15, 60, 1.5f, 10),
                                        WHFx.hitPoly(30, hitColor, hitColor, 3, 30, 7, 6, 60),
                                        WHFx.trailCircleHitSpark(120, hitColor, 12, splashDamageRadius / 2, 1.6f, 15)
                                );
                                despawnEffect = new MultiEffect(
                                        WHFx.generalExplosion(90, hitColor, splashDamageRadius, 10, true),
                                        WHFx.lineCircleOut(90, hitColor, splashDamageRadius / 2, 4),
                                        WHFx.trailCircleHitSpark(120, hitColor, 20, splashDamageRadius * 2, 1.6f, 15),
                                        WHFx.airAsh(90, hitColor, splashDamageRadius, 20, 20, 2, 2),
                                        new WHEffect(90, e -> {
                                            color(hitColor);
                                            rand.setSeed(e.id);
                                            randLenVectors(e.id, e.particles(e.id, (int) (rand.random(0.7f, 1) * 100)), splashDamageRadius * 0.7f * Mathf.curve(e.fin(), 0, 0.08f),
                                                    splashDamageRadius * 0.3f * rand.random(0.8f, 1.2f) * e.finpow(), (x, y) -> {
                                                        Fill.circle(e.x + x, e.y + y, Mathf.curve(e.fin(), 0, 0.08f) * e.fout(Interp.pow10Out) * 4 * rand.random(0.7f, 1.6f));
                                                    });
                                        }));
                            }

                            @Override
                            public void hit(Bullet b) {
                                super.hit(b);
                                float spacing = 10;
                                float damageMulti = b.damageMultiplier();
                                Vec2 v = new Vec2().set(b);
                                for (int k = 0; k < 5; k++) {
                                    int finalK = k;
                                    Time.run(k * spacing, () -> {
                                        for (int j : Mathf.signs) {
                                            Drawn.randFadeLightningEffect(v.x, v.y, splashDamageRadius * (1.5f), 12, hitColor, j > 0);
                                        }
                                        Damage.damage(b.team, v.x, v.y, splashDamageRadius / 5 * finalK, (splashDamage * damageMulti) / 5 * finalK, false);
                                    });
                                }
                            }

                        };
                    }
                });

                weapons.add(new Weapon(name("small-cannon-3")) {
                    {
                        reload = 90;
                        x = -76 / 4f;
                        y = -16 / 4f;
                        rotate = true;
                        rotateSpeed = 1.2f;
                        recoil = 2;
                        recoilTime = 20;
                        shootCone = 20f;
                        rotationLimit = 35;
                        inaccuracy = 8;
                        velocityRnd = 0.1f;
                        cooldownTime = 30;
                        shootY = 51 / 4f;
                        shootSound = Sounds.shootDiffuse;

                        shoot = new ShootMulti(
                                new ShootAlternate() {{
                                    barrels = 2;
                                    spread = 28 / 4f;
                                }},
                                new ShootSpread(3, 6)
                        );
                        bullet = new CritBulletType(7, 120) {
                            {

                                width = 15;
                                height = width * 2;
                                spin = 0.12f;
                                pierceArmor = true;

                                frontColor = WHPal.ShootOrangeLight;

                                backColor = lightningColor = hitColor = trailColor = WHPal.ShootOrange;

                                Color c = WHPal.ShootOrange.cpy().lerp(Color.orange, 0.25f);

                                range = 420;
                                lifetime = 420 / speed;
                                trailLength = 6;
                                trailWidth = 1.5f;

                                splashDamage = damage;
                                splashDamageRadius = 60;

                                pierceCap = 2;
                                pierceBuilding = true;

                                shootEffect = new MultiEffect(
                                        WHFx.linePolyOut(20, hitColor, 25, 2.5f, 6, 60),
                                        shootBigColor);

                                despawnEffect = hitEffect = new MultiEffect(
                                        /*   WHFx.sharpBlast(hitColor, frontColor, 50, splashDamageRadius),*/
                                        WHFx.shuttle(20, hitColor, hitColor, false, splashDamageRadius / 2, 0),
                                        WHFx.instRotation(20, hitColor, splashDamageRadius, 90, false),
                                        WHFx.generalExplosion(20, hitColor, splashDamageRadius, 5, false),
                                        WHFx.instHit(hitColor, true, 3, splashDamageRadius / 2)
                                );
                                shootEffect = shootBigColor;

                                fragBullets = 4;
                                fragAngle = 120;
                                fragBullet = new CritBulletType(4, 100) {{
                                    lifetime = 20;
                                    width = 10;
                                    height = width * 2;
                                    hitSize = 10;
                                    splashDamage = damage;
                                    splashDamageRadius = 40;
                                    buildingDamageMultiplier = 2;
                                    frontColor = WHPal.ShootOrangeLight;

                                    backColor = lightningColor = hitColor = trailColor = WHPal.ShootOrange;
                                    despawnEffect = hitEffect = new MultiEffect(
                                            WHFx.linePolyOut(13f, hitColor, splashDamageRadius, 2.5f, 6, 60),
                                            WHFx.trailHitSpark(13f, hitColor, 5, 45, 1.5f, 10),
                                            WHFx.generalExplosion(8, hitColor, splashDamageRadius, 5, false)
                                    );
                                }};

                            }
                        };
                    }
                });

                weapons.add(new Weapon(name("small-cannon-2")) {
                    {
                        reload = 10;
                        x = 0;
                        y = -49 / 4f;
                        shootY = 75 / 4f;
                        rotate = true;
                        rotateSpeed = 2f;
                        layerOffset = 0.0001f;
                        recoil = 2;
                        recoilTime = 45f;
                        mirror = false;
                        inaccuracy = 0;
                        shootSound = shootSpectre;
                        heatColor = WHPal.Heat;
                        cooldownTime = 10f;
                        shoot = new ShootAlternate() {{
                            barrels = 2;
                            spread = 36 / 4f;
                        }};
                        bullet = new CritBulletType(10, 120, name("pierce")) {
                            {
                                width = 10;
                                height = width * 1.5f;
                                trailWidth = width / 3.5f;
                                trailLength = 10;

                                lifetime = 450 / speed;
                                splashDamageRadius = 40;
                                splashDamage = 100;
                                lightningDamage = 40;
                                lightning = 3;
                                lightningLength = 8;
                                lightningLengthRand = 6;

                                frontColor = WHPal.ShootOrangeLight;
                                hitColor = lightningColor = backColor = trailColor = WHPal.ShootOrange;


                                shootEffect = new MultiEffect(
                                        shootBigColor,
                                        WHFx.shootLineSmall(WHPal.ShootOrange)
                                );

                                trailChance = 0.5f;
                                trailEffect = WHFx.square(45, hitColor, 2, 25, 6);

                                hitShake = 3;
                                hitSound = explosionPlasmaSmall;
                                hitEffect = despawnEffect = new MultiEffect(
                                        WHFx.instHit(hitColor, true, 3, splashDamageRadius / 2),
                                        WHFx.lineCircleIn(20, hitColor, splashDamageRadius, 3),
                                        explosionSmokeEffect(30, hitColor, splashDamageRadius, 4, 10).startDelay(20f)
                                );
                            }
                        };
                    }
                });

            }
        };

        Mecha6 = new WHUnitType("mecha6") {
            {
                constructor = MechUnit::create;

                speed = 0.65f;
                hitSize = 50;
                rotateSpeed = 1.3f;
                health = 96000;
                armor = 32f;
                mechStepParticles = true;
                stepShake = 0.75f;
                drownTimeMultiplier = 0.5f;
                mechFrontSway = 1.5f;
                mechSideSway = 1;
                stepSound = Sounds.mechStepHeavy;

                outlineRadius = 3;
                outlineColor = WHPal.Outline;
                range = 390;

                abilities.add(
                        new EllipseForceFieldAbility(300 / 4f, 180 / 4f, 800 / 60f, 8000, 70 * 60f, 0.3f, 22) {{
                            reflectChance = 0.15f;
                            percentRegen = true;
                            percentRegenAmount = 0.06f;
                        }},
                        new ShockAbility() {{
                            bulletDamage = 400;
                            reload = 3 * 60f;
                            waveColor = WHPal.ShootOrange;
                        }});

                weapons.add(new Weapon(name("mecha6-weapon1")) {
                    {
                        reload = 180;
                        x = -122 / 4f;
                        y = -7f / 4f;
                        shootY = 120 / 4f;
                        rotate = true;
                        top = false;
                        layerOffset = -0.001f;
                        rotateSpeed = 0.5f;
                        recoil = 5;
                        recoilTime = 45;
                        shootCone = 20f;
                        rotationLimit = 35;
                        inaccuracy = 3;
                        shootSound = Sounds.shootTank;
                        ;
                        shake = 5;
                        bullet = new CritBulletType(15, 1200, "missile-large") {
                            {
                                critChance = 0.2f;
                                width = 16;
                                height = width * 2;

                                shieldDamageMultiplier = 1.5f;
                                buildingDamageMultiplier = 2;

                                splashDamageRadius = 72;
                                splashDamage = damage;
                                trailWidth = 5;
                                trailLength = 15;

                                hitSize = 32;
                                lifetime = 408 / speed;
                                knockback = 5;
                                frontColor = WHPal.ShootOrangeLight;
                                hitColor = backColor = trailColor = WHPal.ShootOrange;
                                trailChance = 0.75f;
                                trailInterval = 1f;
                                trailEffect = WHFx.square(45, hitColor, 2, 25, 6);
                                shrinkY = 0;
                                hitShake = 15;
                                despawnEffect = hitEffect = new MultiEffect(
                                        WHFx.circleOut(20, hitColor, splashDamageRadius),
                                        WHFx.generalExplosion(20, hitColor, splashDamageRadius, 8, true),
                                        lineCircleOut(30, hitColor, 70, 4).startDelay(20f),
                                        WHFx.trailHitSpark(120, hitColor, 10, 120, 2, 15),
                                        WHFx.hitSpark(120, hitColor, 30, 120, 2f, 15),
                                        WHFx.blast(hitColor, 60)
                                );
                                hitSound = explosionPlasmaSmall;
                                despawnSound = explosionTitan;
                                shootEffect = new MultiEffect(
                                        shootBigColor,
                                        WHFx.shootLine(45, 30).followParent(true),
                                        WHFx.lineCircleOut(30, hitColor, 30, 2));
                                fragBullets = 10;
                                fragBullet = new BasicBulletType(3.3f, 80, "circle") {
                                    {
                                        width = height = 9;

                                        trailWidth = 3;
                                        trailLength = 12;

                                        collides = false;
                                        lifetime = 30;
                                        drag = 0.06f;
                                        splashDamage = damage;
                                        splashDamageRadius = 40;
                                        buildingDamageMultiplier = 2;

                                        frontColor = WHPal.ShootOrangeLight;
                                        lightningColor = trailColor = hitColor = backColor = WHPal.ShootOrange;


                                        hitSound = explosionPlasmaSmall;
                                        despawnEffect = none;
                                        hitEffect = WHFx.generalExplosion(30, hitColor, 30, 8, false);
                                    }
                                };
                            }
                        };
                    }
                });

                weapons.add(new Weapon(name("small-cannon-2")) {
                    {
                        reload = 90;
                        x = 0;
                        y = -9 / 4f;
                        shootY = 75 / 4f;
                        rotate = true;
                        rotateSpeed = 1f;
                        rotationLimit = 70f;
                        layerOffset = 0.0001f;
                        recoil = 2;
                        recoilTime = 45f;
                        mirror = false;
                        inaccuracy = 0;
                        shootSound = shootReign;
                        heatColor = WHPal.Heat;
                        cooldownTime = 45f;
                        shoot = new ShootAlternate() {{
                            barrels = 2;
                            spread = 36 / 4f;
                            shots = 2;
                        }};
                        bullet = new TrailFadeBulletType(10, 300, name("pierce")) {
                            {
                                width = 10;
                                height = width * 1.5f;
                                trailWidth = width / 3.5f;
                                trailLength = 5;

                                lifetime = 400 / speed;
                                splashDamageRadius = 40;
                                splashDamage = 100;
                                lightningDamage = 40;
                                lightning = 3;
                                lightningLength = 8;
                                lightningLengthRand = 6;

                                frontColor = WHPal.ShootOrangeLight;
                                hitColor = lightningColor = backColor = trailColor = WHPal.ShootOrange;

                                smokeEffect = WHFx.hugeSmokeGray;
                                shootEffect = new MultiEffect(
                                        shootBigColor,
                                        WHFx.shootLineSmall(WHPal.ShootOrange)
                                );

                                hitShake = 3;
                                hitSound = explosionPlasmaSmall;
                                hitEffect = despawnEffect = new MultiEffect(
                                        WHFx.explosionSmokeEffect(60, hitColor, splashDamageRadius, 10, 10),
                                        new WHEffect(30, e -> {
                                            color(hitColor, e.fout() * 0.7F);
                                            randLenVectors(e.id, 3, 2f + 40f * e.finpow(), (x, y) -> {
                                                stroke(3f * e.fout());
                                                WHLines.circle(e.x, e.y, 45f + e.finpow() * 25f);
                                            });

                                            randLenVectors(e.id, e.particles(e.id, 2), 2f + 40f * e.finpow(), (x, y) -> Fill.circle(e.x + x, e.y + y, e.fout(Interp.pow2Out) * Mathf.clamp(range / 15.0F, 3.0F, 14.0F)));

                                            color(hitColor);
                                            stroke(e.fout());

                                            randLenVectors(e.id + 1, e.particles(e.id + 1, 20), 15f + 23f * e.finpow(), (x, y) -> lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), 2f + e.fout() * 3f));

                                            Drawf.light(e.x, e.y, 70f, hitColor, 0.7f * e.fout());
                                        }));
                            }
                        };
                        weapons.add(new Weapon(name("missile-launcher")) {
                                        {
                                            x = 103 / 4f;
                                            y = -18 / 4f;
                                            reload = 25f;
                                            rotate = true;
                                            rotateSpeed = 1.5f;
                                            shootSound = shootMissile;
                                            inaccuracy = 6;
                                            alternate = true;
                                            shoot = new ShootAlternate() {{
                                                barrels = 3;
                                                spread = 17 / 4f;
                                                shots = 3;
                                                shotDelay = 6f;
                                            }};
                                            bullet = new CritMissileBulletType(6, 70, name("rocket")) {
                                                {
                                                    pierceArmor = true;
                                                    width = 10;
                                                    height = width * 2.2f;
                                                    shrinkX = shrinkY = 0f;

                                                    lengthOffset = width - 2;
                                                    flameWidth = 2.5f;
                                                    flameLength = 15f;

                                                    weaveScale = 10;
                                                    weaveMag = 0.4f;
                                                    weaveRandom = true;
                                                    drawMissile = true;
                                                    lightningColor = hitColor = trailColor = WHPal.ShootOrange;

                                                    Color c = WHPal.ShootOrange.cpy().lerp(Color.orange, 0.25f);
                                                    colors = new Color[]{c.a(0.55f), c.a(0.7f), c.a(0.8f), c, Color.white};

                                                    lifetime = 380 / speed;
                                                    damage = 80;
                                                    trailLength = 6;
                                                    trailWidth = 1.5f;
                                                    statusDuration = 60;
                                                    homingDelay = lifetime / 2f;
                                                    homingPower = 0.01f;
                                                    followAimSpeed = 0.1f;

                                                    despawnEffect = hitEffect = new MultiEffect(
                                                            WHFx.generalExplosion(10, hitColor, 25, 5, false),
                                                            WHFx.instHit(hitColor, true, 2, 30f)
                                                    );
                                                    smokeEffect = hugeSmoke;
                                                    shootEffect = shootBigColor;
                                                    lightningDamage = 40;
                                                    lightning = 2;
                                                    lightningLength = 12;
                                                }
                                            };
                                        }
                                    }
                        );
                    }
                });
            }
        };

        Mecha5 = new WHUnitType("mecha5") {
            {
                constructor = MechUnit::create;

                speed = 0.8f;
                hitSize = 42;
                rotateSpeed = 1.65f;
                health = 35000;
                armor = 25f;
                mechStepParticles = true;
                stepShake = 0.75f;
                drownTimeMultiplier = 0.5f;
                mechFrontSway = 0.8f;
                mechSideSway = 0.5f;
                stepSound = Sounds.mechStep;

                outlineRadius = 3;
                outlineColor = WHPal.Outline;
                range = 330;

                abilities.add(
                        new EllipseForceFieldAbility(250 / 4f, 150 / 4f, 6, 3500, 30 * 60f, 0.5f, 18),
                        new ShockAbility() {{
                            bulletDamage = 500;
                    reload = 3 * 60f;
                    waveColor=WHPal.ShootOrange;
                        }});

                weapons.add(new Weapon(name("mecha5-weapon1")) {
                                {
                                    reload = 20;
                                    x = 85 / 4f;
                                    shootY = 100 / 4f;
                                    layerOffset = -0.001f;
                                    rotationLimit = 35;
                                    rotateSpeed = 0.8f;
                                    rotate = true;
                                    shootCone = 20;
                                    shootSound = shootRipple;
                                    inaccuracy = 3;
                                    recoil = 6;
                                    bullet = new CritBulletType(12, 250, "missile-large") {
                                        {
                                            lifetime = 340 / speed;

                                            splashDamageRadius = 48;
                                            splashDamage = damage * 0.75f;
                                            lightning = 3;
                                            lightningDamage = 40;
                                            lightningLength = 8;
                                            lightningLengthRand = 8;
                                            lightningType = new BulletType(0.001f, -1f) {{
                                                lifetime = Fx.lightning.lifetime;
                                                lightColor = hitColor = backColor = trailColor = WHPal.ShootOrange;
                                                hitEffect = Fx.hitLancer;
                                                blockArmorMultiplier = armorMultiplier = 0.35f;
                                                status = WHStatusEffects.rock;
                                                statusDuration = 20;
                                                shieldDamageMultiplier = 2;
                                            }};

                                            frontColor = lightningColor = WHPal.ShootOrangeLight;
                                            shieldDamageMultiplier = 2;

                                            width = 14;
                                            height = width * 2.5f;
                                            hitSound = explosion;
                                            hitShake = 3;
                                            lightColor = hitColor = backColor = trailColor = WHPal.ShootOrange;
                                            trailParam = 2;
                                            trailWidth = 5;
                                            trailLength = 10;
                                            trailChance = 0.2f;
                                            trailInterval = 1;
                                            trailEffect = new Effect(50, e -> {
                                                Draw.color(e.color);
                                                Angles.randLenVectors(e.id, 1, -20 * e.finpow(), e.rotation, 80, (x, y) ->
                                                        Fill.square(e.x + x, e.y + y, 5 * e.foutpow(), Mathf.randomSeed(e.id, 360) + e.time));
                                            });
                                            shootEffect = new MultiEffect(
                                                    shootBigColor,
                                                    shootSmokeSquare,
                                                    WHFx.shootLine(40, 20).followParent(true)
                                            );

                                            hitEffect = new MultiEffect(
                                                    WHFx.trailHitSpark(30, hitColor, 10, 80, 1.5f, 12),
                                                    WHFx.generalExplosion(15, hitColor, 80, 10, false),
                                                    WHFx.lineCircleOut(30, hitColor, 60, 3),
                                                    WHFx.hitSpark(30, hitColor, 15, 70, 2, 12),
                                                    new WHEffect(30, e -> {
                                                        Draw.color(WHPal.ShootOrange);
                                                        randLenVectors(e.id, e.particles(e.id, 4), 30f * e.finpow(), (x, y) -> {
                                                            Fill.square(e.x + x, e.y + y, 8f * e.fout(), 45);
                                                            Drawf.light(e.x + x, e.y + y, e.fout() * 6f, e.color, 0.7f);
                                                        });
                                                    }));

                                            fragBullets = 4;
                                            fragLifeMin = 0f;
                                            fragRandomSpread = 30f;

                                            fragBullet = new CritBulletType(6, 60) {{
                                                width = 10f;
                                                height = width * 2.5f;
                                                pierce = true;
                                                pierceCap = 3;
                                                trailWidth = 2f;
                                                trailLength = 5;

                                                frontColor = lightningColor = WHPal.ShootOrangeLight;
                                                hitColor = backColor = trailColor = WHPal.ShootOrange;

                                                trailEffect = WHFx.square(15, hitColor, 2, 20, 6);
                                                targetInterval = 1;

                                                lifetime = 25f;

                                                splashDamage = damage;
                                                splashDamageRadius = 28;

                                                hitEffect = WHFx.generalExplosion(15, hitColor, splashDamageRadius, 5, false);
                                            }};
                                        }
                                    };
                                }
                            }
                );

                Weapon mecha5p = new LaserPointDefenseWeapon(name("gun-mount-2")) {
                    {
                        x = 41 / 4f;
                        y = -4 / 4f;
                        mirror = true;
                        rotate = true;
                        rotateSpeed = 5;
                        shootY = 24 / 4f;
                        damage = 300 / 60f;
                        laserWidth = 1.5f;
                        color = WHPal.ShootOrange;
                        useTeamColor = false;

                        bullet = new BulletType() {{
                            damage = 300 / 10f;
                            maxRange = 250;
                            collidesGround = false;
                        }};
                    }
                };

                Weapon mecha5Laser2 = new Weapon(name("tank1-weapon")) {
                    {
                        shootY = 35 / 4f;
                        reload = 80;
                        rotate = true;
                        rotateSpeed = 1.6f;
                        shootSound = WHSounds.laser4;
                        recoil = 1;
                        bullet = new LightingLaserBulletType() {
                            {
                                lifetime = 40f;
                                damage = 90;
                                width = 22;
                                length = 260;
                                sideAngle = 30;
                                sideWidth = 2;
                                sideLength = 15;
                                pierce = true;
                                pierceCap = 3;
                                hitColor = lightningColor = WHPal.ShootOrange;
                                Color c = WHPal.ShootOrange.cpy();
                                colors = new Color[]{c.a(0.4f), c.a(0.7f), c, Color.white};
                                hitEffect = WHFx.square(30, hitColor, 5, 30, 6);
                            }
                        };
                    }
                };

                weapons.addAll(
                        copyAndMove(mecha5p, 41 / 4f, -4 / 4f),
                        copyAndMove(mecha5Laser2, 69 / 4f, -11 / 4f)
                );
            }
        };

        Mecha4 = new WHUnitType("mecha4") {
            {
                constructor = MechUnit::create;

                speed = 0.7f;
                hitSize = 32f;
                rotateSpeed = 1.4f;
                health = 22000;
                armor = 18f;
                mechFrontSway = 1f;
                stepSound = Sounds.mechStep;
                stepShake = 0.15f;
                drownTimeMultiplier = 0.5f;

                outlineRadius = 3;
                outlineColor = WHPal.Outline;

                abilities.addAll(
                        new PcShieldArcAbility() {{
                            whenShooting = false;
                            pushUnits = true;
                            x = -3f;
                            radius = 160 * 0.9f / 4f;
                            angleOffset = 90;
                            max = 2000;
                            regen = 5;
                            cooldown = 45 * 60f;
                            angle = 60;
                            width = 8f;
                            chanceDeflect = 0.15f;
                        }},
                        new PcShieldArcAbility() {{
                            whenShooting = false;
                            pushUnits = true;
                            x = 3f;
                            radius = 160 * 0.9f / 4f;
                            angleOffset = -90;
                            max = 2000;
                            regen = 5;
                            cooldown = 45 * 60f;
                            angle = 60;
                            width = 8f;
                            chanceDeflect = 0.15f;
                        }},
                        new PcShieldArcAbility() {{
                            y = -9f;
                            radius = 160 * 0.9f / 4f;
                            max = 3000;
                            regen = 7;
                            cooldown = 45 * 60f;
                            angle = 80;
                            width = 6f;
                            chanceDeflect = 0.15f;
                        }});

                weapons.add(new Weapon(name("mecha4-weapon1")) {
                    {
                        x = 36 / 4f;
                        y = -8 / 4f;
                        reload = 300;
                        cooldownTime = 100;
                        mirror = false;
                        shootY = 60 / 4f;
                        recoil = 5;
                        parentizeEffects = true;
                        rotate = true;
                        rotateSpeed = 0.8f;
                        rotationLimit = 90f;
                        shoot.firstShotDelay = 70f;
                        chargeSound = chargeLancer;
                        shootSound = WHSounds.voltaicCannonFire01;

                        bullet = new BasicBulletType(4, 450, "large-orb") {{
                            collidesAir = hittable = false;
                            height = width = 36;
                            drag = -0.01f;
                            lifetime = 76.9f;//320
                            shrinkY = shrinkX = 0;
                            trailLength = 11;
                            trailWidth = 4;
                            frontColor = WHPal.SkyBlueF;
                            hitColor = trailColor = backColor = WHPal.SkyBlue;

                            splashDamageRadius = 80;
                            splashDamage = 300;
                            shieldDamageMultiplier = 4f;
                            buildingDamageMultiplier = 2f;

                            chargeEffect = new MultiEffect(
                                    WHFx.trailCharge(shoot.firstShotDelay + 1, frontColor, 12, 2, 100, 2).followParent(true),
                                    WHFx.genericChargeCircle(shoot.firstShotDelay + 1, hitColor, 8, splashDamageRadius * 0.5f).followParent(true)
                            );
                            trailEffect = WHFx.hitPoly(60, hitColor, hitColor, 2, 20, 5, 6, 60f);
                            trailInterval = 2;
                            shootEffect = new MultiEffect(
                                    Fx.shootBigColor, Fx.colorSparkBig);

                            hitShake = 4;
                            bulletInterval = 2;
                            intervalBullets = 1;
                            intervalRandomSpread = 360;
                            intervalSpread = 20;
                            intervalAngle = 0;

                            intervalBullet = new LightningBulletType() {
                                {
                                    damage = 36;
                                    lightningColor = WHPal.SkyBlue;
                                    lightningLength = 4;
                                    lightningLengthRand = 3;
                                    hitEffect = hitLancer;
                                    despawnEffect = none;
                                    lightningDamage = 45;
                                    lightning = 2;
                                    shieldDamageMultiplier = 4f;
                                }
                            };
                            hitEffect = new MultiEffect(
                                    WHFx.generalExplosion(120, hitColor, splashDamageRadius, 20, true),
                                    WHFx.instRotation(120, hitColor, splashDamageRadius + 20, 45, true),
                                    WHFx.circleOut(120, hitColor, splashDamageRadius),
                                    WHFx.trailCircleHitSpark(120, hitColor, 20, splashDamageRadius * 1.5f, 2, 12)
                            /*new Effect(120F, (e) -> {
                                float rad = 22.5F;
                                rand.setSeed(e.id);
                                Draw.color(Color.white, WHPal.SkyBlue, e.fin() + 0.6F);
                                float circleRad = e.fin(Interp.circleOut) * rad * 4.0F;
                                Lines.stroke(6.0F * e.fout());
                                WHLines.circle(e.x, e.y, circleRad);

                                for(int i = 0; i < 4; i++){
                                    Drawf.tri(e.x, e.y, 6f, 110 * e.fout(), i * 90);
                                }

                                color();
                                for(int i = 0; i < 4; i++){
                                    Drawf.tri(e.x, e.y, 3f, 70 * e.fout(), i * 90);
                                }

                                for(int i = 0; i < 8; ++i){
                                    Draw.color(Color.white, WHPal.SkyBlue, e.fin() + 0.6F);
                                    Tmp.v1.set(1.0F, 0.0F).setToRandomDirection(rand).scl(circleRad);
                                    WHFill.tri(e.x + Tmp.v1.x, e.y + Tmp.v1.y, rand.random(circleRad / 8.0F, circleRad / 6.0F) * e.fout(), rand.random(circleRad / 2, circleRad / 1.3f) * (1.0F + e.fin()) / 2.0F, Tmp.v1.angle() - 180.0F);
                                }
                                Draw.blend(Blending.additive);
                                Draw.z(110.1F);
                                Fill.light(e.x, e.y, WHLines.circleVertices(circleRad), circleRad, Color.clear, Tmp.c1.set(WHPal.SkyBlue).a(e.fout(Interp.pow10Out)));
                                Drawf.light(e.x, e.y, rad * e.fout(Interp.circleOut) * 4.0F, WHPal.SkyBlue, 0.7F);
                                Draw.blend();
                            })*/);
                            fragBullets = 5;
                            fragLifeMin = 0.6f;
                            fragLifeMax = 1.5f;
                            fragVelocityMin = 0.6f;
                            fragVelocityMax = 1.5f;
                            fragRandomSpread = 90f;
                            fragBullet = new CritBulletType(3, 100, "large-orb") {{
                                hitSound = explosionPlasmaSmall;
                                lifetime = 20;
                                splashDamagePierce = true;
                                splashDamageRadius = 40;
                                splashDamage = 100;
                                buildingDamageMultiplier = 0.6f;
                                lightningLength = 12;
                                lightningDamage = 50;
                                lightning = 1;
                                shieldDamageMultiplier = 3;
                                height = width = 16;
                                sprite = "large-orb";
                                shrinkY = 0;
                                hitShake = 4;
                                frontColor = WHPal.SkyBlueF;
                                lightningColor = hitColor = backColor = WHPal.SkyBlue;
                                hitEffect = despawnEffect = new MultiEffect(
                                        WHFx.lineCircleOut(40, WHPal.SkyBlue, 30, 3f),
                                        WHFx.smoothColorCircle(40, WHPal.SkyBlue, 30),
                                        WHFx.blast(WHPal.SkyBlue, 40));
                            }};
                        }};
                    }
                });
                weapons.add(new Weapon(name("mecha4-weapon2")) {
                    {
                        x = 72 / 4f;
                        y = 3 / 4f;
                        reload = 80;
                        shoot = new ShootMulti(new ShootAlternate() {{
                            barrels = 5;
                            spread = 1.2f;
                        }},
                                new ShootSpread(5, 2) {{
                                    shotDelay = 6;
                                }});
                        shootSound = Sounds.shootReign;
                        shootY = (60 - 10) / 4f;
                        recoil = 5;
                        inaccuracy = 3;
                        rotate = false;
                        shootCone = 15f;
                        layerOffset = -0.001f;
                        xRand = 0.1f;
                        velocityRnd = 0.1f;
                        bullet = new CritBulletType(25, 110, name("pierce")) {{
                            lifetime = 22;
                            drag = 0.06f;
                            speed = 25;
                            width = 15;
                            height = width * 2f;
                            frontColor = WHPal.ShootOrangeLight;
                            trailColor = hitColor = backColor = WHPal.ShootOrange;
                            trailWidth = width / 3;
                            trailLength = 6;
                            pierceCap = 2;
                            pierce = true;
                            pierceBuilding = pierceArmor = true;
                            shootEffect = new MultiEffect(
                                    shootBigColor, WHFx.shootLine(20, 20)
                            );
                            smokeEffect = shootBigSmoke;
                            hitEffect = despawnEffect = new MultiEffect(
                                    WHFx.square(30, hitColor, 5, 30, 6),
                                    hitBulletColor
                            );
                            fragBullets = 1;
                            fragBullet = new BasicBulletType(0, 70, name("square")) {{
                                hitSound = explosionPlasmaSmall;
                                hittable = collidesAir = collides = false;
                                speed = 0;
                                lifetime = 30;
                                splashDamage = damage;
                                splashDamageRadius = 32;
                                shrinkY = shrinkX = 0;
                                width = height = 5;
                                frontColor = trailColor = hitColor = backColor = WHPal.ShootOrange;
                                trailEffect = WHFx.square(15, hitColor, 2, 30, 4);
                                trailChance = 0.16f;
                                hitEffect = despawnEffect = new MultiEffect(
                                        WHFx.generalExplosion(20, hitColor, splashDamageRadius, 10, false)
                                );
                            }};
                        }};
                    }
                });
            }
        };

        Mecha3 = new WHUnitType("mecha3") {
            {
                constructor = MechUnit::create;

                speed = 1f;
                hitSize = 26f;
                rotateSpeed = 2.3f;
                health = 8000;
                armor = 12f;
                mechFrontSway = 0.55f;
                drownTimeMultiplier = 0.5f;
                stepSound = Sounds.walkerStep;
                immunities.addAll(StatusEffects.burning, WHStatusEffects.plasmaFireBurn);

                outlineRadius = 3;
                outlineColor = WHPal.Outline;

                abilities.add(new PcShieldArcAbility() {{
                    whenShooting = false;
                    y = -8;
                    radius = 30;
                    max = 4000;
                    regen = 4;
                    cooldown = 30 * 60f;
                    angle = 130;
                    width = 6f;
                    chanceDeflect = 0.15f;
                }});

                weapons.add(new MarkWeapon(name("mecha3-weapon1")) {
                    {

                        x = 69 / 4f;
                        y = -1f / 4f;
                        reload = 80;
                        shoot = new ShootAlternate() {{
                            barrels = 2;
                            spread = 8 / 4f;
                            shots = 3;
                            shotDelay = 8;
                        }};
                        ShootAlternate shoot2 = (ShootAlternate) shoot.copy();
                        shoot2.shots = 5;
                        markShoot = shoot2;
                        markTime = 60;
                        markChance = 0.1f;

                        shootY = 60 / 4f;
                        recoil = 4;
                        recoilTime = 60f;
                        inaccuracy = 5;
                        shootSound = Sounds.shootScepter;
                        rotate = false;
                        layerOffset = -0.0001f;
                        alternate = true;
                        xRand = 0.3f;
                        velocityRnd = 0.05f;
                        markBullet = bullet = new CritBulletType(8, 90, "circle-bullet") {
                            {
                                buildingDamageMultiplier = 2f;
                                makePlaFire = true;
                                plaFireChance = 0.08f;
                                lifetime = 270 / speed;

                                splashDamageRadius = 40;
                                splashDamage = 120;
                                frontColor = WHPal.SkyBlueF;
                                hitColor = trailColor = backColor = WHPal.SkyBlue;
                                shrinkX = shrinkY = 0;
                                trailLength = 7;
                                height = width = 7;
                                trailWidth = width / 2.2f;
                                status = WHStatusEffects.plasmaFireBurn;
                                statusDuration = 15;

                                trailEffect = WHFx.hitPoly(20, hitColor, backColor, 2, 20, 5, 6, 60f);
                                trailChance = 0.18f;

                                despawnEffect = hitEffect = new MultiEffect(
                                        WHFx.hitPoly(30, hitColor, backColor, 5, 60, 6, 6, 60f),
                                        WHFx.hitSpark(45, WHPal.SkyBlue, 10, 60, 1, 6),
                                        WHFx.generalExplosion(15f, hitColor, 25, 4, false),
                                        WHFx.lineCircleOut(15, WHPal.SkyBlue, 50, 2)
                                );
                                shootEffect = new MultiEffect(
                                        WHFx.lineCircleOut(16, WHPal.SkyBlue, 30, 2),
                                        WHFx.hitPoly(10, hitColor, backColor, 3, 20, 6, 6, 60f),
                                        shootBigColor);
                                smokeEffect = shootBigSmoke;
                            }
                        };
                    }
                });
                weapons.add(new Weapon(name("machine-gun-2")) {
                    {
                        x = 48 / 4f;
                        y = -23 / 4f;
                        reload = 12;
                        shootY = 37 / 4f;
                        rotate = true;
                        rotateSpeed = 1.2f;
                        heatColor = WHPal.SkyBlue;
                        cooldownTime = 30;

                        recoil = 1;
                        shootSound = shootFlame;
                        bullet = new FlameTrailBulletType(8f, 60f) {{
                            trailLength = 15;
                            trailWidth = 6;

                            hitSize = 10;
                            pierce = true;
                            pierceBuilding = true;
                            pierceCap = 3;
                            hittable = false;
                            status = WHStatusEffects.plasmaFireBurn;
                            statusDuration = 10;
                            lifetime = 180 / speed;

                            hitColor = trailColor = backColor = WHPal.SkyBlue;
                            width = 8;
                            height = width * 2.5f;

                            shootEffect = new WHEffect(32f, 80f, e -> {
                                rand.setSeed(e.id);
                                color(WHPal.SkyBlueF, WHPal.SkyBlue, Color.gray, e.fin());

                                randLenVectors(e.id, e.particles(e.id, 6), e.finpow() * (speed * lifetime - 10), e.rotation, 5, (x, y) -> {
                                    Fill.poly(e.x + x, e.y + y, 6, e.fout() * 4.3f * 0.85F, 60 + rand.random(360) * e.fin());
                                });
                            });

                            flameColors = new Color[]{
                                    Color.valueOf("203968"),
                                    Color.valueOf("326FAF"),
                                    WHPal.SkyBlue.cpy(),
                                    Color.valueOf("92D8F5"),
                                    Color.valueOf("E1F6FF")
                            };
                            despawnEffect = hitEffect = new WHEffect(12, e -> {
                                color(hitColor);
                                stroke(e.fout() * 2.2f);
                                randLenVectors(e.id, e.particles(e.id, 8), e.finpow() * 10f, e.rotation, 10f, (x, y) -> {
                                    Fill.poly(e.x + x, e.y + y, 6, e.fout(Interp.pow10In) * 4.3f * 0.85F, 60 + rand.random(360) * e.fin());
                                    lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), e.finpow() * 3f + 1f);
                                });
                            });
                        }};
                    }
                });
            }
        };

        Mecha2 = new WHUnitType("mecha2") {
            {
                constructor = LegsUnit::create;

                speed = 1.1f;
                drag = 0.1f;
                hitSize = 21f;
                rotateSpeed = 1.3f;
                health = 2600;
                armor = 12f;
                stepShake = 0f;

                legCount = 4;
                legLength = (60 + 59) / 4f * 0.7f;
                legGroupSize = 2;
                lockLegBase = true;
                legContinuousMove = true;
                legExtension = -3f;
                legBaseOffset = 7f;
                legMaxLength = 1.1f;
                legMinLength = 0.2f;
                legLengthScl = 0.95f;
                legForwardScl = 0.9f;

                legMoveSpace = 1f;
                hovering = true;

                shadowElevation = 0.2f;
                groundLayer = Layer.legUnit - 1f;
                drownTimeMultiplier = 0.5f;

                outlineRadius = 3;
                outlineColor = WHPal.Outline;

                weapons.add(new Weapon(name("mecha2-weapon1")) {
                    {
                        x = -53 / 4f;
                        y = 7 / 4f;
                        shootY = 8.5f;
                        layerOffset = -0.001f;
                        mirror = false;
                        rotate = false;
                        rotationLimit = 45;
                        shootSound = shootMissileSmall;
                        reload = 210;
                        cooldownTime = 180;
                        heatColor = WHPal.Heat;
                        shootCone = 10;
                        recoil = 5;
                        bullet = new BasicBulletType(4, 150, name("large-missile")) {{
                            splashDamageRadius = 50;
                            splashDamage = 100;
                            buildingDamageMultiplier = 1.5f;
                            lifetime = 62.1f;//300
                            status = blasted;
                            statusDuration = 60;
                            width = 25;
                            height = width * 3;
                            homingDelay = 16f;
                            homingPower = 0.003f;
                            followAimSpeed = 1f;
                            trailLength = 10;
                            trailWidth = 2.5f;
                            frontColor = WHPal.ShootOrangeLight;
                            backColor = hitColor = trailColor = WHPal.ShootOrange;
                            trailEffect = smoke;
                            hitShake = 1;
                            hitEffect = despawnEffect = new MultiEffect(
                                    lineCircleOut(20, hitColor, splashDamageRadius * 0.85f, 4).startDelay(5f),
                                    lineCircleOut(20, hitColor, splashDamageRadius * 0.85f, 2).startDelay(10f),
                                    WHFx.hitSpark(20, hitColor, 30, 50, 1, 10),
                                    WHFx.generalExplosion(15, hitColor, splashDamageRadius * 0.85f, 10, true));
                            shootEffect = shootBigSmoke;
                            smokeEffect = Fx.shootSmokeTitan;
                        }};
                    }
                });
                weapons.add(new Weapon(name("mecha2-weapon2")) {
                    {
                        reload = 45;
                        recoil = 3;
                        shoot.shots = 3;
                        shoot.shotDelay = 4;
                        x = 49 / 4f;
                        y = -2 / 4f;
                        shootY = 64 / 4f;
                        mirror = false;
                        rotate = false;
                        inaccuracy = 3;
                        shootSound = Sounds.explosionDull;
                        ejectEffect = casing4;
                        layerOffset = -0.0001f;
                        bullet = new CritBulletType(8, 70) {
                            {
                                hitShake = 1;
                                lifetime = 220 / speed;
                                shootEffect = shootBig2;
                                smokeEffect = shootBigSmoke;
                                hitSound = explosion;
                                width = 6;
                                height = width * 2.5f;
                                frontColor = WHPal.ShootOrangeLight;
                                trailLength = 5;
                                trailWidth = width / 2.7f;
                                hitColor = backColor = trailColor = WHPal.ShootOrange;
                                despawnSound = Sounds.explosionDull;
                                hitEffect = despawnEffect = new MultiEffect(
                                        hitBulletColor, hitSquaresColor
                                );
                            }
                        };
                    }
                });
            }
        };

        M6 = new WHUnitType("m6") {
            {

                constructor = MechUnit::create;
                speed = 0.9f;
                hitSize = 30f;
                rotateSpeed = 1.65f;
                health = 68000;
                armor = 36;
                mechStepParticles = true;
                stepShake = 0.75f;
                drownTimeMultiplier = 1.6f;
                mechFrontSway = 1f;
                mechSideSway = 0.3f;
                singleTarget = true;

                abilities.add(
                        new EllipseForceFieldAbility(180 / 4f, 120 / 4f, 6f, 3500, 80 * 60f, 0.8f, 18) {{
                            percentRegen = true;
                            percentRegenAmount = 0.03f;
                        }},
                        new ShockAbility() {{
                            range = 120;
                            reload = 60 * 6;
                            bulletDamage = 500;
                        }},
                        new ShieldRegenFieldAbility(130, 3000, 60f * 1.5f, 60f));

                outlineRadius = 3;
                mechLegColor = outlineColor = WHPal.Outline;

                weapons.add(
                        new Weapon(name("m6-weapon1")) {{
                            layerOffset = -0.001f;
                            y = 16 / 4f;
                            x = -92 / 4f;
                            mirror = false;
                            shootY = 53 / 4f;
                            reload = 125;
                            recoil = 5f;
                            recoilTime = 90;
                            shake = 2f;
                            ejectEffect = Fx.casing4;
                            shootSound = Sounds.shootCollaris;

                            shoot = new ShootPattern() {{
                                shots = 2;
                                firstShotDelay = 20;
                                shotDelay = 15;
                            }};

                            bullet = new TrailFadeBulletType(10, 800, name("energy-bullet")) {
                                {
                                    lifetime = 330 / speed;

                                    hitBlinkTrail = false;

                                    buildingDamageMultiplier = 1.5f;

                                    width = 15;
                                    height = width * 2.7f;

                                    frontColor = WHPal.SkyBlueF;
                                    lightColor = backColor = trailColor = hitColor = lightningColor = WHPal.SkyBlue;
                                    lightning = 2;
                                    lightningDamage = 60;
                                    lightningLength = 10;
                                    lightningLengthRand = 10;

                                    shootEffect = new MultiEffect(
                                            WHFx.plasmaShoot(30, hitColor, 3, 20)
                                    );

                                    chargeEffect = new MultiEffect(
                                            WHFx.trailCharge(shoot.firstShotDelay + 1, frontColor, 10, 2, 40, 3).followParent(true),
                                            WHFx.genericChargeCircle(shoot.firstShotDelay + 1, frontColor, 6, splashDamageRadius * 0.5f).followParent(true)
                                    );

                                    status = WHStatusEffects.plasma;
                                    statusDuration = 60;

                                    trailLength = 10;
                                    trailWidth = width / 4f;
                                    trailInterval = 1f;
                                    trailEffect = new MultiEffect(
                                            WHFx.hitPoly(30, hitColor, hitColor, 1, 15, 3, 6, 60)
                                    );

                                    splashDamage = damage / 2;
                                    splashDamageRadius = 56;

                                    hitEffect = new MultiEffect(
                                            WHFx.generalExplosion(10, hitColor, 60, 10, false),
                                            WHFx.hitSpark(45, hitColor, 10, 60, 1.5f, 10),
                                            WHFx.hitPoly(30, hitColor, hitColor, 10, 30, 7, 6, 60)
                                    );
                                    despawnEffect = new MultiEffect(
                                            WHFx.generalExplosion(20, hitColor, splashDamageRadius, 10, true),
                                            WHFx.instRotation(60, hitColor, splashDamageRadius * 1.2f, 0, false),
                                            WHFx.circleOut(60, hitColor, splashDamageRadius),
                                            WHFx.lineCircleOut(60, hitColor, splashDamageRadius / 2, 4),
                                            WHFx.trailCircleHitSpark(90, hitColor, 8, splashDamageRadius * 2, 1.6f, 15)
                                    );
                                    despawnSound = Sounds.explosionDull;
                                }
                            };
                        }}
                );
                weapons.addAll(
                        new Weapon(name("machine-gun-3")) {{
                            layerOffset = -0.001f;
                            y = -12f / 4f;
                            x = 100f / 4f;
                            reload = 70;
                            mirror = false;
                            ejectEffect = casing3Double;
                            recoil = 2f;
                            shootSound = WHSounds.machineGunShoot;
                            inaccuracy = 4f;
                            velocityRnd = 0.15f;
                            xRand = 0.3f;
                            recoils = 4;

                            shoot = new ShootAlternate() {{
                                shots = 7;
                                barrels = 4;
                                spread = 3 / 4f;
                                shotDelay = 6;
                                recoilTime = shotDelay;
                            }};

                            shootY = 80f / 4f;
                            shootX = 2f / 4f;


                            float x1 = -15f / 4f, x2 = -5 / 4f, x3 = 5f / 4f,
                                    move = 10f / 4f, y1 = 52 / 4f;

                            parts.addAll(
                   /* new RegionPart("-barrel"){{
                        under = true;
                        layerOffset = -0.0012f;
                        x = x1;
                        y = y1;
                        heatProgress = progress = PartProgress.recoil;
                        heatColor = WHPal.thurmixRed;
                        moveX = move;
                        recoilIndex = 0;
                    }},
                    new RegionPart("-barrel"){{
                        under = true;
                        layerOffset = -0.001f;
                        x = x2;
                        y = y1;
                        heatProgress = progress = PartProgress.recoil;
                        heatColor = WHPal.thurmixRed;
                        moveX = move;
                        recoilIndex = 1;
                    }},
                    new RegionPart("-barrel"){{
                        under = true;
                        layerOffset = -0.0014f;
                        x = x3;
                        y = y1;
                        heatProgress = progress = PartProgress.recoil;
                        heatColor = WHPal.thurmixRed;
                        moveX = -move;
                        recoilIndex = 2;
                    }},
                    new RegionPart("-barrel"){{
                        under = true;
                        layerOffset = -0.0013f;
                        x = x2;
                        y = y1;
                        heatProgress = progress = PartProgress.recoil;
                        heatColor = WHPal.thurmixRed;
                        moveX = -move;
                        recoilIndex = 3;
                    }}*/
                                    new BarrelPart("-barrel") {{
                                        x = x2;
                                        y = y1;
                                        reloadProgress = heatProgress = progress = PartProgress.recoil;
                                    }}
                            );

                            bullet = new CritBulletType(12f, 160, name("pierce")) {
                                {
                                    pierceArmor = true;
                                    lifetime = 300 / speed;
                                    keepVelocity = false;
                                    splashDamage = damage * 0.75f;
                                    pierceCap = 3;
                                    pierceBuilding = true;
                                    width = 10;
                                    height = width * 3;
                                    trailWidth = width / 3;
                                    trailLength = 5;
                                    shrinkX = shrinkY = 0;
                                    frontColor = WHPal.ShootOrangeLight;
                                    trailColor = hitColor = backColor = lightColor = lightningColor = WHPal.ShootOrange;
                                    mixColorFrom = mixColorTo = hitColor;
                                    shootEffect = new MultiEffect(
                                            WHFx.shootLine(10, 20),
                                            Fx.shootBig);
                                    smokeEffect = Fx.hitLaserColor;
                                    trailChance = 0.5f;
                                    trailEffect = WHFx.square(30, hitColor, 2, 30, 4);
                                    hitEffect = despawnEffect = new MultiEffect(
                                            WHFx.instHit(hitColor, true, 2, splashDamageRadius),
                                            WHFx.square(35, hitColor, 10, splashDamageRadius, 6),
                                            WHFx.generalExplosion(12, hitColor, 40, 8, false)
                                    );
                                    hitSound = Sounds.none;
                                }

                                @Override
                                public void hitEntity(Bullet b, Hitboxc other, float initialHealth) {
                                    super.hitEntity(b, other, initialHealth);
                                    if (other instanceof Unit u) {
                                        if (u.hitSize > 60) {
                                            u.damagePierce(damage);
                                            u.health(u.health() - damage * 0.5f);
                                        }
                                    }
                                }
                            };
                        }}
                );
                weapons.add(
                        new Weapon(name("laser-weapon-1")) {
                            {
                                y = -23 / 4f;
                                x = 0;
                                reload = 40;
                                layerOffset = 0.001f;
                                ejectEffect = Fx.none;
                                recoil = 2f;
                                shootSound = WHSounds.voltaicCannonFire01;
                                inaccuracy = 3f;
                                mirror = false;
                                shoot = new ShootAlternate() {{
                                    shotDelay = 4;
                                    shots = 7;
                                    spread = 16f / 4f;
                                }};

                                rotate = true;
                                rotateSpeed = 1.5f;

                                shootY = 16 / 4f;

                                bullet = new CritBulletType(6f, 60) {{
                                    lifetime = 250 / speed;
                                    keepVelocity = false;
                                    width = 7;
                                    height = width * 3.5f;
                                    trailWidth = 1.7f;
                                    trailLength = 3;
                                    frontColor = WHPal.ShootOrangeLight;
                                    trailColor = hitColor = backColor = lightColor = lightningColor = WHPal.ShootOrange;
                                    shootEffect = Fx.shootSmallColor;
                                    smokeEffect = Fx.hitLaserColor;
                                    hitEffect = despawnEffect = new MultiEffect(
                                            WHFx.hitSpark(20, hitColor, 5, 30, 1.2f, 9f),
                                            WHFx.square(60, hitColor, 5, 20, 4));

                                    hitSound = Sounds.none;

                                    pierceCap = 2;

                                }};
                            }
                        }
                );
            }
        };

        M5 = new PowerArmourUnitType("m5") {
            {
                speed = 1.2f;
                hitSize = 40;
                rotateSpeed = 2;
                health = 28000;
                armor = 32;
                mechFrontSway = 0.08f;
                mechStepParticles = true;
                stepShake = 0.15f;
                singleTarget = true;

                abilities.add(
                        new EllipseForceFieldAbility(120 / 4f, 80 / 4f, 5, 2000, 70 * 60f, 0.8f, 15) {{
                            percentRegen = true;
                            percentRegenAmount = 0.03f;
                        }},
                        new ShockAbility() {{
                            range = 90;
                            reload = 60 * 6;
                            bulletDamage = 300;
                        }},
                        new ShieldRegenFieldAbility(130, 2000, 60f * 1.5f, 60f));

                outlineRadius = 3;
                mechLegColor = outlineColor = WHPal.Outline;
                weapons.add(
                        new Weapon("") {{
                            y = 0f;
                            x = 37 / 4f;
                            reload = 6;

                            shootY = 100 / 4f;

                            recoil = 5f;
                            shake = 2f;

                            mirror = false;
                            recoilTime = 15;

                            shootWarmupSpeed = 0.09f;
                            minWarmup = 0.99f;

                            inaccuracy = 3f;

                            shootSound = WHSounds.laser3;

                            float reY = -8f / 4f, reRot = -6f;
                            float bw = 8 / 4f, bh = 54 / 4f;

                            shoot = new ShootAlternate() {{
                                barrels = 3;
                                spread = bw;
                            }};
                            PowerArmourWeaponData.of(this).unitParts.addAll(
                                    new UnitRegionPart("weapon2") {
                                        {
                                            x = 37 / 4f;
                                            y = 31 / 4f;

                                            moveX = 5 / 4f;
                                            moveY = -12 / 4f;
                                            moveRot = -70;

                                            rotation = 70;
                                            sinAngle = 10;
                                            bodyScl = 12;
                                            swingScl = 0.005f;
                                            swingFront = false;

                                            layerOffset = -0.01f;

                                            shootSound = WHSounds.rifleLaser;
                                            shootSoundVolume = 0.2f;

                                            moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, reY, 0));
                                            children.addAll(
                                                    new UnitRegionPart("weapon2-barrel") {{
                                                        x = -bw;

                                                        sinAngle = 10;
                                                        bodyScl = 12;
                                                        swingScl = 0.005f;
                                                        swingFront = false;

                                                        layerOffset = -0.011f;

                                                        heatColor = WHPal.thurmixRed;

                                                        heatProgress = UnitPartProgress.recoil;
                                                        moves.add(new UnitPartMove(UnitPartProgress.reload.curve(Interp.smooth), 2 * bw, reY, 0));
                                                        moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, reY, 0));
                                                    }},
                                                    new UnitRegionPart("weapon2-barrel") {{
                                                        x = 0;

                                                        sinAngle = 10;
                                                        bodyScl = 12;
                                                        swingScl = 0.005f;
                                                        swingFront = false;

                                                        layerOffset = -0.012f;

                                                        heatColor = WHPal.thurmixRed;

                                                        heatProgress = UnitPartProgress.recoil;
                                                        moves.add(new UnitPartMove(UnitPartProgress.reload.curve(Interp.smooth), bw, reY, 0));
                                                        moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, reY, 0));
                                                    }},
                                                    new UnitRegionPart("weapon2-barrel") {{
                                                        x = bw;

                                                        sinAngle = 10;
                                                        bodyScl = 12;
                                                        swingScl = 0.005f;
                                                        swingFront = false;

                                                        layerOffset = -0.013f;

                                                        heatColor = WHPal.thurmixRed;

                                                        heatProgress = UnitPartProgress.recoil;
                                                        moves.add(new UnitPartMove(UnitPartProgress.reload.curve(Interp.smooth), -2 * bw, reY, 0));
                                                        moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, reY, 0));
                                                    }});
                                        }
                                    },

                                    //l
                                    new UnitRegionPart("forearm") {{
                                        x = -52 / 4f;
                                        y = 12 / 4f;

                                        moveX = 50 / 4f;
                                        moveY = 30 / 4f;
                                        moveRot = -20;

                                        rotation = -45;
                                        sinAngle = 10;
                                        bodyScl = 12;
                                        swingScl = 0.005f;
                                        swingFront = false;

                                        layerOffset = -0.002f;

                                        moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, reY, 0));
                                    }},
                                    new UnitRegionPart("body") {{
                                        x = y = 0;
                                        moveRot = -30;
                                        sinAngle = 4;
                                        bodyScl = 5;
                                        swingFront = false;

                                        moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, 0, reRot));
                                    }},

                                    //left
                                    new UnitRegionPart("shoulder") {{
                                        x = y = 0;
                                        moveX = 16 / 4f;
                                        moveY = 10 / 4f;
                                        moveRot = -30;
                                        bodyScl = 12;
                                        swingScl = 0.01f;
                                        symmetry = true;
                                        swingFront = false;
                                        outlineLayerOffset = -0.01f;
                                        moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, -8f / 4f, 0));
                                    }},
                                    //right
                                    new UnitRegionPart("shoulder") {{
                                        x = y = 0;
                                        moveX = 5 / 4f;
                                        moveY = -3 / 4f;
                                        moveRot = -15;
                                        bodyScl = 12;
                                        swingScl = 0.01f;
                                        swingFront = false;
                                        outlineLayerOffset = -0.01f;
                                        moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, reY, 0));
                                    }},
                                    new UnitRegionPart("head") {{
                                        x = y = 0;
                                        layerOffset = 0.04f;
                                        sinAngle = 5;
                                        bodyScl = 8;
                                        swingScl = 0.008f;
                                        outline = false;
                                        swingFront = false;
                                    }}
                            );
                            bullet = new DelayedPointBulletType() {{
                                recoil = 0.08f;
                                delayEffectLifeTime = 15;
                                splashDamage = damage = 150;
                                splashDamageRadius = 24;
                                pierceArmor = true;
                                maxRange = range = 300;
                                width = 13f;
                                square = true;
                                Color c = lightningColor = Pal.slagOrange.cpy().lerp(Pal.orangeSpark, 0.4f).cpy();
                                colors = new Color[]{c.a(0.3f), c.a(0.7f), c, Color.white};
                            }};
                        }}
                );
                weapons.add(
                        new Weapon(name("m5-weapon1")) {
                            {
                                x = 0f;
                                y = -24 / 4f;
                                reload = 150;
                                rotate = true;
                                mirror = false;
                                rotateSpeed = 1.5f;
                                shootSound = Sounds.shootMissileSmall;
                                shootSoundVolume = 0.05f;
                                inaccuracy = 6;
                                shootY = 15 / 4f;

                                minWarmup = 0.99f;
                                shootWarmupSpeed = 0.09f;

                                layerOffset = 0.1f;

                                parts.addAll(
                                        new AimLaserPart() {{
                                            layerOffset = 0.001f;
                                            alpha = PartProgress.warmup.mul(0.7f).add(0.3f);
                                            blending = Blending.additive;
                                            length = 70;
                                            width = 4 / 4f;
                                            y = 11 / 4f;
                                        }}
                                );
                                shoot =
                                        new ShootMulti(
                                                new ShootAlternate() {{
                                                    barrels = 2;
                                                    spread = 22 / 4f;
                                                    shots = 2;
                                                    shotDelay = 20;
                                                }},
                                                new ShootSpread() {{
                                                    spread = 15 / 4f;
                                                    shots = 6;
                                                    shotDelay = 3f;
                                                }});
                                bullet = new CritMissileBulletType(6, 120, name("large-missile")) {
                                    {
                                        pierceArmor = true;
                                        width = 10;
                                        height = width * 2.2f;
                                        shrinkX = shrinkY = 0f;

                                        lengthOffset = width - 2;
                                        flameWidth = 2.5f;
                                        flameLength = 15f;

                                        weaveScale = 10;
                                        weaveMag = 0.4f;
                                        weaveRandom = true;
                                        drawMissile = true;
                                        lightningColor = hitColor = trailColor = WHPal.ShootOrange;

                                        Color c = WHPal.ShootOrange.cpy().lerp(Color.orange, 0.25f);
                                        colors = new Color[]{c.a(0.55f), c.a(0.7f), c.a(0.8f), c, Color.white};

                                        lifetime = 350 / speed;
                                        trailLength = 6;
                                        trailWidth = 1.5f;
                                        statusDuration = 60;
                                        homingDelay = lifetime / 2f;
                                        homingPower = 0.01f;
                                        followAimSpeed = 0.1f;

                                        despawnEffect = hitEffect = new MultiEffect(
                                                WHFx.generalExplosion(10, hitColor, 25, 5, false),
                                                WHFx.instHit(hitColor, true, 2, 30f)
                                        );
                                        smokeEffect = hugeSmoke;
                                        shootEffect = shootBigColor;
                                        lightningDamage = 40;
                                        lightning = 2;
                                        lightningLength = 12;
                                    }
                                };
                            }
                        }
                );
            }
        };

        M4A = new PowerArmourUnitType("m4A") {
            {
                speed = 1.5f;
                hitSize = 28f;
                rotateSpeed = 1.6f;
                health = 12000;
                armor = 28;
                mechFrontSway = 0.08f;
                mechStepParticles = true;
                stepShake = 0.15f;
                singleTarget = true;

                abilities.add(
                        new ShockAbility() {{
                            range = 60;
                            reload = 60 * 5;
                            bulletDamage = 200;
                        }},
                        new ShieldRegenFieldAbility(100, 1000, 60f * 1, 60f),
                        new LastStandAbility());

                outlineRadius = 3;
                mechLegColor = outlineColor = WHPal.Outline;

                weapons.add(
                        new Weapon("") {{
                            y = 0f;
                            x = 33 / 4f;
                            reload = 15;

                            shootY = 70 / 4f;

                            recoil = 5f;
                            shake = 2f;

                            mirror = false;
                            cooldownTime = recoilTime = 30;

                            shootWarmupSpeed = 0.09f;
                            minWarmup = 0.99f;

                            shootSound = Sounds.explosionDull;

                            float reY = -8f / 4f, reRot = -6f;
                            PowerArmourWeaponData.of(this).unitParts.addAll(
                                    new UnitRegionPart("weapon") {
                                        {
                                            x = 23 / 4f;
                                            y = 32 / 4f;

                                            moveX = 10 / 4f;
                                            moveY = -8 / 4f;
                                            moveRot = -65;

                                            rotation = 70;
                                            sinAngle = 10;
                                            bodyScl = 12;
                                            swingScl = 0.005f;
                                            swingFront = false;

                                            heatProgress = UnitPartProgress.recoil;

                                            moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, reY, 0));
                                        }
                                    },

                                    new UnitRegionPart("hand") {{
                                        x = 23 / 4f;
                                        y = 32 / 4f;

                                        moveX = 10 / 4f;
                                        moveY = 10 / 4f;
                                        moveRot = -65;

                                        rotation = 70;
                                        sinAngle = 10;
                                        bodyScl = 12;
                                        swingScl = 0.005f;
                                        swingFront = false;

                                        layerOffset = -0.001f;

                                        moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, reY, 0));
                                    }},
                                    new UnitRegionPart("forearm") {{
                                        x = -52 / 4f;
                                        y = 12 / 4f;

                                        moveX = 50 / 4f;
                                        moveY = 30 / 4f;
                                        moveRot = -20;

                                        rotation = -45;
                                        sinAngle = 10;
                                        bodyScl = 12;
                                        swingScl = 0.005f;
                                        swingFront = false;

                                        layerOffset = -0.002f;

                                        moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, reY, 0));
                                    }},
                                    //rightHand
                                    new UnitRegionPart("hand") {{
                                        x = -35 / 4f;
                                        y = 28 / 4f;

                                        moveX = 68 / 4f;
                                        moveY = -10 / 4f;
                                        moveRot = 40;

                                        rotation = 30;
                                        sinAngle = 10;
                                        bodyScl = 12;
                                        symmetry = true;
                                        swingFront = false;

                                        layerOffset = -0.001f;

                                        moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, reY, 0));
                                    }},
                                    new UnitRegionPart("body") {{
                                        x = y = 0;
                                        moveRot = -30;
                                        sinAngle = 4;
                                        bodyScl = 5;
                                        swingFront = false;

                                        moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, 0, reRot));
                                    }},

                                    //left
                                    new UnitRegionPart("shoulder") {{
                                        x = y = 0;
                                        moveX = 16 / 4f;
                                        moveY = 10 / 4f;
                                        moveRot = -30;
                                        sinAngle = 5;
                                        bodyScl = 8;
                                        swingScl = 0.008f;
                                        symmetry = true;
                                        moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, -8f / 4f, 0));
                                    }},
                                    //right
                                    new UnitRegionPart("shoulder") {{
                                        x = y = 0;
                                        moveX = 5 / 4f;
                                        moveY = -9 / 4f;
                                        moveRot = -15;
                                        sinAngle = 5;
                                        bodyScl = 8;
                                        swingScl = 0.008f;
                                        moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, reY, 0));
                                    }},
                                    new UnitRegionPart("head") {{
                                        x = y = 0;
                                        layerOffset = 1;
                                        sinAngle = 5;
                                        bodyScl = 8;
                                        swingScl = 0.008f;
                                        outline = false;
                                        swingFront = false;
                                    }}
                            );

                            bullet = new CritBulletType(12, 180, name("pierce")) {{

                                splashDamage = damage * 0.65f;
                                splashDamageRadius = 32;
                                width = 12;
                                height = width * 2;
                                lifetime = 320 / speed;

                                pierceCap = 2;
                                pierceBuilding = true;

                                recoil = 0.3f;
                                knockback = 1.2f;

                                shrinkY = 0;
                                frontColor = WHPal.WHYellow2;
                                trailColor = hitColor = backColor = WHPal.ShootOrange;
                                trailLength = 5;
                                trailWidth = width / 4;
                                smokeEffect = shootSmallSmoke;

                                ejectEffect = casing4;
                                shootEffect = new MultiEffect(
                                        Fx.shootBig,
                                        WHFx.shootLine(30, 30)
                                );

                                trailChance = 0.3f;
                                trailInterval = 3;
                                trailEffect = WHFx.square(15, hitColor, 2, 20, 6);

                                hitEffect = despawnEffect = new MultiEffect(
                                        WHFx.generalExplosion(10, hitColor, splashDamageRadius, 12, false),
                                        WHFx.square(10, hitColor, 4, 25, 4),
                                        WHFx.trailHitSpark(20, hitColor, 5, splashDamageRadius, 1.5f, 10),
                                        WHFx.hitSpark(20, WHPal.ShootOrange, 4, 25, 2, 8));
                                despawnSound = Sounds.explosionDull;
                            }};
                        }}
                );
            }
        };

        M4B = new PowerArmourUnitType("m4B") {
            {
                speed = 1.5f;
                hitSize = 28f;
                rotateSpeed = 1.6f;
                health = 1300;
                armor = 28;
                mechFrontSway = 0.08f;
                mechStepParticles = true;
                stepShake = 0.15f;
                singleTarget = true;

                abilities.add(
                        new ShockAbility() {{
                            range = 60;
                            reload = 60 * 5;
                            bulletDamage = 200;
                        }},
                        new ShieldRegenFieldAbility(100, 1000, 60f * 1, 60f),
                        new LastStandAbility());

                outlineRadius = 3;
                mechLegColor = outlineColor = WHPal.Outline;

                weapons.add(
                        new Weapon("") {{
                            y = 0f;
                            x = 33 / 4f;
                            reload = 180;

                            layerOffset = 0.01f;

                            shootY = 70 / 4f;

                            recoil = 5f;
                            shake = 2f;

                            mirror = false;
                            cooldownTime = recoilTime = 120;

                            shootWarmupSpeed = 0.09f;
                            minWarmup = 0.99f;

                            shootSound = Sounds.shootSublimate;
                            soundPitchMin = soundPitchMax = 0.5f;
                            initialShootSound = Sounds.shootCorvus;
                            shootSoundVolume = 0.1f;

                            float reY = -13f / 4f, reRot = 0f;
                            PowerArmourWeaponData.of(this).unitParts.addAll(
                                    new UnitRegionPart("weapon") {
                                        {
                                            x = 23 / 4f;
                                            y = 32 / 4f;

                                            moveX = 10 / 4f;
                                            moveY = -8 / 4f;
                                            moveRot = -65;

                                            rotation = 70;
                                            sinAngle = 3;
                                            bodyScl = 12;
                                            swingScl = 0.005f;
                                            swingFront = false;

                                            heatProgress = UnitPartProgress.recoil;

                                            layerOffset = -0.02f;

                                            moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, reY, 0));
                                        }
                                    },

                                    new UnitRegionPart("hand") {{
                                        x = -23 / 4f;
                                        y = 32 / 4f;

                                        moveX = 45 / 4f;
                                        moveY = 10 / 4f;
                                        moveRot = -20;

                                        rotation = -70;
                                        sinAngle = 3;
                                        bodyScl = 12;
                                        swingScl = 0.005f;
                                        swingFront = false;

                                        layerOffset = -0.01f;

                                        moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, reY, 0));
                                    }},
                                    new UnitRegionPart("forearm") {{
                                        x = -52 / 4f;
                                        y = 12 / 4f;

                                        moveX = 32 / 4f;
                                        moveY = 12 / 4f;
                                        moveRot = -20;

                                        rotation = -45;
                                        sinAngle = 3;
                                        bodyScl = 12;
                                        swingScl = 0.005f;
                                        swingFront = false;

                                        layerOffset = -0.02f;

                                        moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, reY, 0));
                                    }},
                                    //rightHand
                                    new UnitRegionPart("hand") {{
                                        x = -35 / 4f;
                                        y = 28 / 4f;

                                        moveX = 68 / 4f;
                                        moveY = -10 / 4f;
                                        moveRot = 40;

                                        rotation = 30;
                                        sinAngle = 10;
                                        bodyScl = 12;
                                        swingScl = 0.005f;
                                        symmetry = true;
                                        swingFront = false;

                                        layerOffset = -0.03f;

                                        moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, reY, 0));
                                    }},
                                    new UnitRegionPart("body") {{
                                        x = y = 0;
                                        moveRot = -30;
                                        sinAngle = 4;
                                        bodyScl = 5;
                                        swingFront = false;

                                        moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, 0, reRot));
                                    }},

                                    //left
                                    new UnitRegionPart("shoulder") {{
                                        x = y = 0;
                                        moveX = 16 / 4f;
                                        moveY = 10 / 4f;
                                        moveRot = -30;
                                        sinAngle = 5;
                                        bodyScl = 8;
                                        swingScl = 0.008f;
                                        symmetry = true;
                                        moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, reY, 0));
                                    }},
                                    //right
                                    new UnitRegionPart("shoulder") {{
                                        x = y = 0;
                                        moveX = 5 / 4f;
                                        moveY = -9 / 4f;
                                        moveRot = -15;
                                        sinAngle = 5;
                                        bodyScl = 8;
                                        swingScl = 0.008f;
                                        moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, reY, 0));
                                    }},
                                    new UnitRegionPart("head") {{
                                        x = y = 0;
                                        layerOffset = 1;
                                        sinAngle = 5;
                                        bodyScl = 8;
                                        swingScl = 0.008f;
                                        outline = false;
                                        swingFront = false;
                                    }}
                            );

                            continuous = true;

                            bullet = new LaserBeamBulletType() {{
                                damage = 100;
                                armorMultiplier = 0.5f;
                                width = 12;
                                length = 50;
                                moveInterp = Interp.pow3Out;
                                extensionProportion = 220 / length;
                                damageInterval = 6;
                                damageMult = 4.5f;
                                lifetime = 120;

                                pierceCap = 3;

                                renderingDistortion = false;
                                rotate = true;
                                rotateAngle = 3;
                                moveSpeed = 0.05f;

                                Color c = hitColor = WHPal.ShootOrange.cpy();
                                colors = new Color[]{c.a(0.2f), c.a(0.5f), c.a(0.7f), c, Color.white};

                                hitEffect = new MultiEffect(
                                        WHFx.generalExplosion(10, hitColor, 40, 2, false),
                                        WHFx.hitCircle(15, hitColor, Color.lightGray, 6, 40, 8),
                                        WHFx.hitSpark(20, hitColor, 6, 40, 1.5f, 10)
                                );
                            }};
                        }}
                );
            }
        };

        M4C = new PowerArmourUnitType("m4C") {
            {
                speed = 1.5f;
                hitSize = 28f;
                rotateSpeed = 2;
                health = 13000;
                armor = 28;
                mechFrontSway = 0.08f;
                mechStepParticles = true;
                stepShake = 0.15f;
                singleTarget = true;

                abilities.add(
                        new ShockAbility() {{
                            range = 60;
                            reload = 60 * 5;
                            bulletDamage = 200;
                        }},
                        new ShieldRegenFieldAbility(100, 1000, 60f * 1, 60f),
                        new LastStandAbility());

                outlineRadius = 3;
                mechLegColor = outlineColor = WHPal.Outline;

                weapons.add(
                        new Weapon("") {{
                            y = 0f;
                            x = 33 / 4f;
                            reload = 150;

                            shootY = 70 / 4f;

                            recoil = 5f;
                            shake = 2f;

                            mirror = false;
                            cooldownTime = recoilTime = 120;

                            shootWarmupSpeed = 0.09f;
                            minWarmup = 0.99f;

                            shootSound = Sounds.shootMalign;
                            chargeSound = Sounds.chargeLancer;

                            float reY = -14f / 4f, reRot = -10f;
                            PowerArmourWeaponData.of(this).unitParts.addAll(
                                    new UnitRegionPart("weapon") {
                                        {
                                            x = 23 / 4f;
                                            y = 32 / 4f;

                                            moveX = 10 / 4f;
                                            moveY = -8 / 4f;
                                            moveRot = -65;

                                            rotation = 70;
                                            sinAngle = 10;
                                            bodyScl = 12;
                                            swingScl = 0.005f;
                                            swingFront = false;

                                            heatProgress = UnitPartProgress.recoil.add(0.3f);
                                            heatColor = WHPal.SkyBlueF;

                                            moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, reY, 0));
                                        }
                                    },

                                    new UnitRegionPart("hand") {{
                                        x = 23 / 4f;
                                        y = 32 / 4f;

                                        moveX = 10 / 4f;
                                        moveY = 10 / 4f;
                                        moveRot = -65;

                                        rotation = 70;
                                        sinAngle = 10;
                                        bodyScl = 12;
                                        swingScl = 0.005f;
                                        swingFront = false;

                                        layerOffset = -0.001f;

                                        moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, reY, 0));
                                    }},
                                    new UnitRegionPart("forearm") {{
                                        x = -52 / 4f;
                                        y = 12 / 4f;

                                        moveX = 50 / 4f;
                                        moveY = 30 / 4f;
                                        moveRot = -20;

                                        rotation = -45;
                                        sinAngle = 10;
                                        bodyScl = 12;
                                        swingScl = 0.005f;
                                        swingFront = false;

                                        layerOffset = -0.002f;

                                        moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, reY, 0));
                                    }},
                                    //rightHand
                                    new UnitRegionPart("hand") {{
                                        x = -35 / 4f;
                                        y = 28 / 4f;

                                        moveX = 68 / 4f;
                                        moveY = -10 / 4f;
                                        moveRot = 40;

                                        rotation = 30;
                                        sinAngle = 10;
                                        bodyScl = 12;
                                        symmetry = true;
                                        swingFront = false;

                                        layerOffset = -0.001f;

                                        moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, reY, 0));
                                    }},
                                    new UnitRegionPart("body") {{
                                        x = y = 0;
                                        moveRot = -30;
                                        sinAngle = 4;
                                        bodyScl = 5;
                                        swingFront = false;

                                        moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, 0, reRot));
                                    }},

                                    //left
                                    new UnitRegionPart("shoulder") {{
                                        x = y = 0;
                                        moveX = 16 / 4f;
                                        moveY = 10 / 4f;
                                        moveRot = -30;
                                        sinAngle = 5;
                                        bodyScl = 8;
                                        swingScl = 0.008f;
                                        symmetry = true;
                                        moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, -8f / 4f, 0));
                                    }},
                                    //right
                                    new UnitRegionPart("shoulder") {{
                                        x = y = 0;
                                        moveX = 5 / 4f;
                                        moveY = -9 / 4f;
                                        moveRot = -15;
                                        sinAngle = 5;
                                        bodyScl = 8;
                                        swingScl = 0.008f;
                                        moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, reY, 0));
                                    }},
                                    new UnitRegionPart("head") {{
                                        x = y = 0;
                                        layerOffset = 1;
                                        sinAngle = 5;
                                        bodyScl = 8;
                                        swingScl = 0.008f;
                                        outline = false;
                                        swingFront = false;
                                    }}
                            );

                            shoot.firstShotDelay = 30;

                            bullet = new TrailFadeBulletType(10, 1000, name("energy-bullet")) {
                                {
                                    lifetime = 330 / speed;

                                    hitBlinkTrail = false;

                                    buildingDamageMultiplier = 1.5f;

                                    width = 15;
                                    height = width * 2.7f;

                                    frontColor = WHPal.SkyBlueF;
                                    lightColor = backColor = trailColor = hitColor = lightningColor = WHPal.SkyBlue;
                                    lightning = 3;
                                    lightningDamage = 50;
                                    lightningLength = 10;
                                    lightningLengthRand = 10;

                                    chargeEffect = new MultiEffect(
                                            WHFx.trailCharge(shoot.firstShotDelay + 1, frontColor, 10, 2, 40, 3).followParent(true),
                                            WHFx.genericChargeCircle(shoot.firstShotDelay + 1, frontColor, 6, splashDamageRadius * 0.5f).followParent(true)
                                    );

                                    pierceArmor = true;
                                    pierceCap = 2;
                                    pierceBuilding = true;

                                    status = WHStatusEffects.plasma;
                                    statusDuration = 30;

                                    trailLength = 10;
                                    trailWidth = width / 4f;
                                    trailInterval = 1f;
                                    trailEffect = new MultiEffect(
                                            WHFx.hitPoly(30, hitColor, hitColor, 1, 15, 3, 6, 60)
                                    );

                                    splashDamage = damage * 0.4f;
                                    splashDamageRadius = 40;
                                    splashDamagePierce = true;
                                    despawnSound = Sounds.explosionDull;

                                    hitEffect = new MultiEffect(
                                            WHFx.generalExplosion(10, hitColor, 60, 10, false),
                                            WHFx.hitSpark(45, hitColor, 10, 60, 1.5f, 10),
                                            WHFx.hitPoly(30, hitColor, hitColor, 10, 30, 7, 6, 60)
                                    );
                                    despawnEffect = new MultiEffect(
                                            WHFx.generalExplosion(60, hitColor, splashDamageRadius, 10, true),
                                            WHFx.instRotation(60, hitColor, splashDamageRadius * 1.2f, 45, false),
                                            WHFx.circleOut(60, hitColor, splashDamageRadius),
                                            WHFx.lineCircleOut(60, hitColor, splashDamageRadius / 2, 4),
                                            WHFx.trailCircleHitSpark(60, hitColor, 8, splashDamageRadius * 2, 1.6f, 15),
                                            new WHEffect(60, e -> {
                                                color(hitColor);
                                                rand.setSeed(e.id);
                                                randLenVectors(e.id, e.particles(e.id, (int) (rand.random(0.7f, 1) * 100)), splashDamageRadius * 0.7f * Mathf.curve(e.fin(), 0, 0.08f),
                                                        splashDamageRadius * 0.3f * rand.random(0.8f, 1.2f) * e.finpow(), (x, y) -> {
                                                            Fill.circle(e.x + x, e.y + y, Mathf.curve(e.fin(), 0, 0.08f) * e.fout(Interp.pow10Out) * 4 * rand.random(0.7f, 1.6f));
                                                        });
                                            }));
                                }
                            };
                        }}
                );
            }
        };

        M4D = new MultiModePowerArmourUnitType("m4D") {
            {
                speed = 2.5f;
                hitSize = 22f;
                rotateSpeed = 4f;
                health = 16000;
                armor = 28;
                mechFrontSway = 0.08f;
                mechStepParticles = true;
                stepShake = 0.15f;
                singleTarget = true;
                range = maxRange = 65;

                MultiModePowerArmourUnitType.ComboStep firstStep = addStep();
                MultiModePowerArmourUnitType.ComboStep secondStep = addStep();

                abilities.add(
                        new EllipseForceFieldAbility(75 / 4f, 50 / 4f, 500 / 60f, 10000, 40 * 60f, 0.8f, 15) {{
                            percentRegen = true;
                            percentRegenAmount = 0.06f;
                        }},
                        new ShieldRegenFieldAbility(400, 4000, 60f * 1, 60f),
                        new LastStandAbility());

                outlineRadius = 3;
                mechLegColor = outlineColor = WHPal.Outline;

                UnitRegionPart rHand = new UnitRegionPart("hand") {{
                    x = 5 / 4f;
                    y = 41 / 4f;
                    inheritParentDirection = true;
                    inheritParentMotion = false;

                    sinAngle = 5;
                    bodyScl = 9;
                    swingFront = true;
                }};

                UnitRegionPart lHand = new UnitRegionPart("hand") {{
                    x = 5 / 4f;
                    y = 41 / 4f;
                    inheritParentDirection = true;
                    inheritParentMotion = false;

                    rotation = 0;
                    sinAngle = 5;
                    bodyScl = 9;
                    swingFront = true;
                    symmetry = true;
                }};
                commonParts.addAll(

                        new DrawBladePart() {{
                            x = 55 / 4f;
                            y = -10 / 4f;

                            rotation = 10;

                            rad = 150 / 4f;
                            fanRotationPartIndex = 1;
                            fanRotationOffset = 180f - 10f;
                            fanAlpha = 0.3f;
                            color = WHPal.SkyBlueF;
                        }},

                        new UnitRegionPart("weapon2") {
                            {
                                x = -47 / 4f;
                                y = 5 / 4f;

                                rotation = 180;
                                sinAngle = 1;
                                bodyScl = 9;
                                swingFront = true;

                                heatColor = WHPal.SkyBlueF;
                                heatProgress = UnitPartProgress.one.add(-0.5f).blend(UnitPartProgress.actionTime, 0.5f);

                            }
                        },

                        new UnitRegionPart("forearm") {{
                            x = 51 / 4f;
                            y = -15 / 4f;

                            rotation = 10;
                            sinAngle = 5;
                            bodyScl = 9;
                            swingFront = true;
                            children.addAll(rHand);
                        }},

                        //leftHand
                        new UnitRegionPart("forearm") {{
                            x = -51 / 4f;
                            y = -15 / 4f;

                            rotation = 10;
                            sinAngle = 5;
                            bodyScl = 9;
                            swingFront = true;
                            symmetry = true;
                            children.addAll(lHand);
                        }},

                        //left
                        new UnitRegionPart("shoulder") {{
                            x = y = 0;
                            layerOffset = 0.01f;
                            sinAngle = 8;
                            bodyScl = 5;
                            symmetry = true;
                            swingScl = 0.01f;
                        }},
                        //right
                        new UnitRegionPart("shoulder") {{
                            x = y = 0;
                            layerOffset = 0.01f;
                            sinAngle = 8;
                            bodyScl = 5;
                            swingScl = 0.01f;
                        }},

                        new UnitRegionPart("body") {{
                            x = y = 0;
                            sinAngle = 6;
                            bodyScl = 5;
                            swingFront = false;
                        }},

                        new UnitRegionPart("head") {{
                            x = y = 0;
                            layerOffset = 1;
                            sinAngle = 2;
                            bodyScl = 5;
                            outline = false;
                            swingFront = false;
                        }}
                );

                drawTime = 50;
                sheatheTime = 50;
                cycleRecoveryTime = readyAnimationTime = 25;
                attackStartTimeout = 10;
                readyPose.parts(0, 10, 25, 5);

                drawKeyframe(0.3f, newPose()
                        .merge(readyPose)
                        .parts(0, 8 / 4f, 0, 1)
                        .parts(-91 / 4f, 15, 190, 2)
                        .part(rHand, 0f, 1f, 10)
                        .part(lHand, 0, 0, 0)
                        .parts(0, 10, 25, 5)
                        .parts(0, 0, 20, 6)
                );

                drawKeyframe(0.7f, newPose()
                        .merge(readyPose)
                        .parts(91 / 4f, 25 / 4f, -140, 1)
                        .parts(0, 10, 90, 2)
                        .part(rHand, 0f, 1f, -20)
                        .part(lHand, 0, 0, -20)
                        .parts(0, 0, 0, 5)
                        .parts(0, 0, 0, 6)
                );

                drawEndPose(newPose()
                        .merge(readyPose)
                        .parts(96 / 4f, 30 / 4, -180, 1)
                        .parts(0, 0, 0, 2)
                        .parts(0, 0, 0, 3)
                        .part(lHand, 0f, 0, 10)
                        .part(rHand, 0f, 0, 0)
                        .parts(0, 0, 0, 5));


                CritBulletType lightSlash = new CritBulletType(4f, 500) {
                    {
                        height = width = 0;
                        critChance = 0.2f;
                        splashDamage = damage / 2;
                        pierce = true;
                        splashDamageRadius = 24;
                        absorbable = hittable = collidesAir = false;
                        lifetime = 15;
                        lightningColor = hitColor = WHPal.ShootOrange;
                        despawnSound = Sounds.explosionCleroi;
                        smokeEffect = shootEffect = none;
                        hitEffect = new MultiEffect(
                                WHFx.generalExplosion(10, hitColor, splashDamageRadius, 5, false),
                                WHFx.shuttle(30, hitColor, hitColor, true, 30, 30));
                    }

                    @Override
                    public void despawned(Bullet b) {
                        b.fdata = 1f;
                        if (despawnHit) {
                            hit(b, b.x, b.y, false);
                        } else {
                            createUnits(b, b.x, b.y);
                        }
                        despawnSound.at(b, 1f + Mathf.range(hitSoundPitchRange));

                        Effect.shake(despawnShake, despawnShake, b);

                    }
                };
                CritBulletType heavySlash = new CritBulletType(3f, 1000) {
                    {
                        height = width = 0;
                        critChance = 0.2f;
                        splashDamage = damage / 2;
                        pierce = true;
                        splashDamageRadius = 50;
                        absorbable = hittable = collidesAir = false;
                        lifetime = 15;
                        lightningColor = hitColor = WHPal.SkyBlue;
                        despawnSound = Sounds.explosionCleroi;
                        smokeEffect = shootEffect = none;
                        hitEffect = new MultiEffect(
                                WHFx.generalExplosion(10, hitColor, splashDamageRadius, 5, false),
                                WHFx.shuttle(30, WHPal.SkyBlue, hitColor, true, 30, 30),
                                WHFx.shuttle(30, WHPal.SkyBlue, hitColor, true, 30, 120)
                        );
                    }

                    @Override
                    public void despawned(Bullet b) {
                        b.fdata = 1f;
                        if (despawnHit) {
                            hit(b, b.x, b.y, false);
                        } else {
                            createUnits(b, b.x, b.y);
                        }
                        despawnSound.at(b, 1f + Mathf.range(hitSoundPitchRange));

                        Effect.shake(despawnShake, despawnShake, b);

                    }
                };

                /* old M4D implementation moved to MPsy attack5/attack6
                BulletType attack5 = new BulletType(){{
                    range = 70f;
                    speed = 0f;
                    lifetime = 1f;
                    damage = 180f;
                    collides = false;
                    hittable = false;
                    drawSize = 0f;
                }

                    @Override
                    public void init(Bullet b){
                        super.init(b);
                        MainRenderer.addShockCircle(b.x, b.y, range, 20f, 0.7f);
                    }

                    @Override
                    public void update(Bullet b){
                        Groups.bullet.intersect(b.x - range, b.y - range, range * 2f, range * 2f, other -> {
                            if(other != b && other.team != b.team && other.type.hittable
                            && other.dst(b.x, b.y) <= range + other.hitSize() / 2f){
                                float amount = damage * b.damageMultiplier();
                                if(other.damage() <= amount) other.remove();
                                else other.damage(other.damage() - amount);
                            }
                        });
                        b.remove();
                    }
                };

                weapons.add(new Weapon(name("m4D-intercept")){{
                    reload = 75f;
                    x = 0f;
                    y = 116f / 4f;
                    autoTarget = true;
                    controllable = false;
                    rotate = false;
                    shootCone = 360f;
                    targetInterval = targetSwitchInterval = 4f;
                    bullet = interceptPulse;
                }

                    @Override
                    protected Teamc findTarget(Unit unit, float x, float y, float range, boolean air, boolean ground){
                        final Bullet[] result = {null};
                        Groups.bullet.intersect(x - range, y - range, range * 2f, range * 2f, other -> {
                            if(other.team != unit.team && other.type.hittable && other.isAdded()
                            && other.dst(x, y) <= range && (result[0] == null || other.dst(x, y) < result[0].dst(x, y))){
                                result[0] = other;
                            }
                        });
                        return result[0];
                    }

                    @Override
                    protected boolean checkTarget(Unit unit, Teamc target, float x, float y, float range){
                        return target instanceof Bullet bullet && bullet.isAdded() && bullet.team != unit.team
                                && bullet.dst(x, y) <= range;
                    }

                    @Override
                    protected void shoot(Unit unit, WeaponMount mount, float shootX, float shootY, float rotation){
                        MainRenderer.addShockCircle(shootX, shootY, 18f, 18f, 0.45f);
                        super.shoot(unit, mount, shootX, shootY, rotation);
                    }
                }})

                BulletType executionPulse = new BulletType(){{
                    speed = 0f;
                    lifetime = 1f;
                    collides = false;
                    hittable = false;
                    absorbable = false;
                    drawSize = 0f;
                }

                    @Override
                    public void init(Bullet b){
                        super.init(b);
                        MainRenderer.addShockCircle(b.x, b.y, 28f, 24f, 0.9f);
                        Units.nearbyEnemies(b.team, b.x, b.y, 18f, target -> {
                            if(!target.hittable()) return;
                            if(target.hitSize <= 24f) target.kill();
                            else target.damagePierce(1000f);
                        });
                        b.remove();
                    }
                };

                weapons.add(new Weapon(name("m4D-execution")){{
                    reload = 120f;
                    range = 260f;
                    x = 0f;
                    y = 116f / 4f;
                    autoTarget = true;
                    controllable = false;
                    rotate = false;
                    shootCone = 360f;
                    targetInterval = targetSwitchInterval = 4f;
                    bullet = executionPulse;
                }

                    @Override
                    protected Teamc findTarget(Unit unit, float x, float y, float range, boolean air, boolean ground){
                        return Units.bestTarget(unit.team, x, y, range,
                                target -> target.hittable() && target.checkTarget(air, ground),
                                target -> ground,
                                (target, tx, ty) -> -target.maxHealth - target.dst2(tx, ty) / 100f);
                    }

                    @Override
                    protected boolean checkTarget(Unit unit, Teamc target, float x, float y, float range){
                        return target instanceof Unit enemy && enemy.isAdded() && enemy.team != unit.team
                                && enemy.hittable() && enemy.dst(x, y) <= range;
                    }

                    @Override
                    protected void shoot(Unit unit, WeaponMount mount, float shootX, float shootY, float rotation){
                        if(!(mount.target instanceof Unit target) || !target.isAdded()) return;
                        MainRenderer.addShockCircle(shootX, shootY, 16f, 18f, 0.5f);
                        executionPulse.create(unit, unit.team, target.x, target.y, rotation);
                    }
                }})

                */
                firstStep.addAttack(new MultiModeWeapon() {{
                            x = 10f;
                            y = 1f;
                            reload = 15;
                            recoil = 5f;
                            shake = 2f;
                            mirror = false;
                            recoilTime = 45f;
                            shootSound = shootFlame;
                            shootStatus = slow;
                            shootStatusDuration = 12f;
                            bullet = lightSlash;
                        }})
                        .actionTime(22)
                        .actionInterp(Interp.pow2Out)
                        .relative()
                        .keyframe(0.5f, newPose()
                                .parts(3, -10, 10, 1)
                                .parts(0, -5, -45, 2)
                                .parts(2, 4, -20, 3)
                                .parts(0, 0, -70, 4)
                                .parts(0, 0, -70, 5)
                                .parts(0, 0, -70, 6)
                        )
                        .endPose(newPose()
                                .parts(5, 5, 100, 0)
                                .parts(-6, 12, 100, 1)
                                .parts(-1, 5, 70, 2)
                                .parts(7, -9, 90, 3)
                                .parts(0, -2, 90, 4)
                                .parts(0, 2, 80, 5)
                                .parts(0, 0, 50, 6)
                                .parts(0, 0, 5, 7)
                                .part(lHand, 0f, 0, 0)
                                .part(rHand, 0f, 0, 0)
                        );


                /*  0 = DrawBladePart
                1 = weapon2
                2 = right forearm
                3 = left forearm
                4 = left shoulder
                5 = right shoulder
                6 = body
                7 = head
                8 = rHand child
                9 = lHand child
                */
                secondStep.addAttack(new MultiModePowerArmourUnitType.MultiModeWeapon() {{
                            x = 10f;
                            y = 1f;
                            reload = 13;
                            recoil = 6f;
                            shake = 3f;
                            mirror = false;
                            recoilTime = 55f;
                            shootSound = Sounds.shootTank;
                            shootStatus = shocked;
                            shootStatusDuration = 30f;
                            bullet = heavySlash;
                        }})
                        .actionTime(15)
                        .actionInterp(Interp.pow4Out)
                        .relative()
                        .endPose(newPose()
                                .parts(0, -15, -150, 0)
                                .parts(10, -30, -125, 1)
                                .parts(-13, -10, -180, 2)
                                .parts(1, -1, -120, 3)
                                .parts(-0.5f, 5, -120, 4)
                                .parts(0.2f, -5, -120, 5)
                                .parts(0, 0, -50, 6)
                                .parts(0, 0, -10, 7)

                        );
            }
        };

        MPsy = new MultiModePowerArmourUnitType("m-psy") {
            {
                speed = 1.5f;
                hitSize = 22f;
                rotateSpeed = 4f;
                health = 10000;
                armor = 15;
                mechFrontSway = 0.08f;
                mechStepParticles = true;
                stepShake = 0.15f;
                singleTarget = true;
                maxRange = range = 350;

                MultiModePowerArmourUnitType.ComboStep firstStep = addStep();
                MultiModePowerArmourUnitType.ComboStep secondStep = addStep();

                abilities.add(
                        new BulletDeflectAbility(),
                        new EllipseForceFieldAbility(125 / 4f, 65 / 4f, 500 / 60f, 10000, 40 * 60f, 0.8f, 15) {{
                            percentRegen = true;
                            percentRegenAmount = 0.06f;
                        }},
                        new ShieldRegenFieldAbility(1000, health, 60f * 2, 30),
                        new LastStandAbility());

                outlineRadius = 3;
                mechLegColor = outlineColor = WHPal.Outline;

                MultiModeDrawPart modePart = new MultiModeDrawPart() {{
                    x = 0f;
                    y = 95 / 4f;
                    mode(0, 0, (params, progress, alpha) -> {
                        float motionRotation = params.rotation - 90f;

                        float drawX = params.x + Angles.trnsx(motionRotation, params.motionX, params.motionY);
                        float drawY = params.y + Angles.trnsy(motionRotation, params.motionX, params.motionY);
                        Draw.color(WHPal.PsyColor, alpha);
                        Draw.z(Layer.effect);
                        Lines.stroke(progress * 2f);

                        if (Mathf.chanceDelta(0.05f * progress) && !state.isPaused()) {
                            for (int j : Mathf.signs) {
                                Drawn.randFadeLightningEffect(drawX, drawY, 60, 12, WHPal.PsyColor, j > 0);
                            }
                        }
                        for (float i : Mathf.signs) {
                            Tmp.v1.trns(i == 1 ? 0 : 180, 7);
                            WHFill.tri(drawX + Tmp.v1.x, drawY + Tmp.v1.y, 3, 3, i == 1 ? 180 : 0);
                            WHFill.tri(drawX + Tmp.v1.x, drawY + Tmp.v1.y, 3, 22, i == 1 ? 0 : 180);
                        }

                        Lines.square(drawX, drawY, 12, Time.time / 2 % 360);
                        Draw.reset();
                    });
                    mode(0, 1, (params, progress, alpha) -> {
                        float motionRotation = params.rotation - 90f;

                        float drawX = params.x + Angles.trnsx(motionRotation, params.motionX, params.motionY);
                        float drawY = params.y + Angles.trnsy(motionRotation, params.motionX, params.motionY);
                        Draw.color(WHPal.SkyBlue, alpha);
                        Draw.z(Layer.effect);
                        Lines.stroke(progress * 2f);

                        if (Mathf.chanceDelta(0.2f * progress) && !state.isPaused()) {
                            WHFx.trailCharge(60, WHPal.SkyBlue, 12, 2, 50, 1).at(drawX, drawY);
                        }
                        for (float i : Mathf.signs) {
                            Tmp.v1.trns(i == 1 ? 0 : 180, 7);
                            WHFill.tri(drawX + Tmp.v1.x, drawY + Tmp.v1.y, 3, 3, i == 1 ? 180 : 0);
                            WHFill.tri(drawX + Tmp.v1.x, drawY + Tmp.v1.y, 3, 22, i == 1 ? 0 : 180);
                        }

                        Fill.circle(drawX, drawY, 4);
                        Draw.reset();
                    });

                    mode(0, 2, (params, progress, alpha) -> {
                        float motionRotation = params.rotation - 90f;

                        float drawX = params.x + Angles.trnsx(motionRotation, params.motionX, params.motionY);
                        float drawY = params.y + Angles.trnsy(motionRotation, params.motionX, params.motionY);
                        Draw.color(WHPal.SkyBlue, alpha);
                        Draw.z(Layer.effect);
                        Lines.stroke(progress * 2f);

                        if (Mathf.chanceDelta(0.2f * progress) && !state.isPaused()) {
                            WHFx.trailCharge(60, WHPal.SkyBlue, 12, 2, 50, 1).at(drawX, drawY);
                        }
                        for (float i : Mathf.signs) {
                            Tmp.v1.trns(i == 1 ? 0 : 180, 7);
                            WHFill.tri(drawX + Tmp.v1.x, drawY + Tmp.v1.y, 3, 3, i == 1 ? 180 : 0);
                            WHFill.tri(drawX + Tmp.v1.x, drawY + Tmp.v1.y, 3, 22, i == 1 ? 0 : 180);
                        }

                        Lines.poly(drawX, drawY, 3, 12, 60 + Time.time / 2 % 360);
                        WHUtils.tri(drawX, drawY, 4, 8, 60);
                        Draw.reset();
                    });
                    mode(0, 4, (params, progress, alpha) -> {
                        float motionRotation = params.rotation - 90f;

                        float drawX = params.x + Angles.trnsx(motionRotation, params.motionX, params.motionY);
                        float drawY = params.y + Angles.trnsy(motionRotation, params.motionX, params.motionY);
                        Draw.color(WHPal.SkyBlue, alpha);
                        Draw.z(Layer.effect);
                        Lines.stroke(progress * 2f);

                        for (float i : Mathf.signs) {
                            Tmp.v1.trns(i == 1 ? 0 : 180, 7);
                            WHFill.tri(drawX + Tmp.v1.x, drawY + Tmp.v1.y, 3, 3, i == 1 ? 180 : 0);
                            WHFill.tri(drawX + Tmp.v1.x, drawY + Tmp.v1.y, 3, 22, i == 1 ? 0 : 180);
                        }

                        Lines.poly(drawX, drawY, 4, 12, 45);
                        WHUtils.tri(drawX, drawY, 4, 8, 60);
                        Draw.reset();
                    });
                    mode(0, 5, (params, progress, alpha) -> {
                        float motionRotation = params.rotation - 90f;

                        float drawX = params.x + Angles.trnsx(motionRotation, params.motionX, params.motionY);
                        float drawY = params.y + Angles.trnsy(motionRotation, params.motionX, params.motionY);
                        Draw.color(Pal.accent, alpha);
                        Draw.z(Layer.effect);
                        Lines.stroke(progress * 2f);

                        for (float i : Mathf.signs) {
                            Tmp.v1.trns(i == 1 ? 0 : 180, 7);
                            WHFill.tri(drawX + Tmp.v1.x, drawY + Tmp.v1.y, 3, 3, i == 1 ? 180 : 0);
                            WHFill.tri(drawX + Tmp.v1.x, drawY + Tmp.v1.y, 3, 22, i == 1 ? 0 : 180);
                        }

                        Lines.poly(drawX, drawY, 4, 12, 45);
                        WHUtils.tri(drawX, drawY, 4, 8, 60);
                        Draw.reset();
                    });
                }};

                commonParts.addAll(

                        new UnitRegionPart("weapon") {
                            {
                                x = 74 / 4f;
                                y = 10 / 4f;

                                rotation = 0;
                                sinAngle = 1;
                                bodyScl = 9;
                                swingFront = true;
                                children.add(modePart);
                            }
                        },

                        //left
                        new UnitRegionPart("shoulder") {{
                            x = y = 0;
                            layerOffset = 0.01f;
                            sinAngle = 8;
                            bodyScl = 5;
                            symmetry = true;
                            swingScl = 0.01f;
                        }},
                        //right
                        new UnitRegionPart("shoulder") {{
                            x = y = 0;
                            layerOffset = 0.01f;
                            sinAngle = 8;
                            bodyScl = 5;
                            swingScl = 0.01f;
                        }},

                        new UnitRegionPart("body") {{
                            x = y = 0;
                            sinAngle = 6;
                            bodyScl = 5;
                            swingFront = false;
                        }},

                        new UnitRegionPart("head") {{
                            x = y = 0;
                            layerOffset = 1;
                            sinAngle = 2;
                            bodyScl = 5;
                            outline = false;
                            swingFront = false;
                        }}
                );

                drawTime = 50;
                sheatheTime = 50;
                cycleRecoveryTime = readyAnimationTime = 25;
                attackStartTimeout = 10;
                sheathedPose.parts(0, 0, 0, 0, 1, 2, 3, 4);
                readyPose.parts(0, 0, 0, 0, 1, 2, 3, 4);
                BulletType attack1 = new ChainLightingBulletType(250) {
                    {
                        maxHit = 4;
                        length = maxRange = 300;
                        rangeOverride = 300f;
                        hitColor = lightColor = lightningColor = WHPal.PsyColor;
                        shootEffect = WHFx.square(30, hitColor, 2, 20, 3);
                        hitEffect = WHFx.lightningHitSmall;
                    }
                };

                BulletType attack2 = new CritBulletType(8, 300, "circle-bullet") {
                    {
                        buildingDamageMultiplier = 2f;
                        makePlaFire = true;
                        plaFireChance = 0.08f;
                        lifetime = 300 / speed;

                        splashDamageRadius = 40;
                        splashDamage = 120;
                        frontColor = WHPal.SkyBlueF;
                        hitColor = trailColor = backColor = WHPal.SkyBlue;
                        shrinkX = shrinkY = 0;
                        trailLength = 7;
                        height = width = 7;
                        trailWidth = width / 2.2f;
                        status = WHStatusEffects.plasmaFireBurn;
                        statusDuration = 15;

                        trailEffect = WHFx.hitPoly(20, hitColor, backColor, 2, 20, 5, 6, 60f);
                        trailChance = 0.18f;

                        despawnEffect = hitEffect = new MultiEffect(
                                WHFx.hitPoly(30, hitColor, backColor, 5, 60, 6, 6, 60f),
                                WHFx.hitSpark(45, WHPal.SkyBlue, 10, 60, 1, 6),
                                WHFx.generalExplosion(15f, hitColor, 25, 4, false),
                                WHFx.lineCircleOut(15, WHPal.SkyBlue, 50, 2)
                        );
                        shootEffect = new MultiEffect(
                                WHFx.lineCircleOut(16, WHPal.SkyBlue, 30, 2),
                                WHFx.hitPoly(10, hitColor, backColor, 3, 20, 6, 6, 60f),
                                shootBigColor);
                        smokeEffect = shootBigSmoke;
                    }
                };

                BulletType attack3 = new CritBulletType(4, 200, "circle-bullet") {
                    {
                        buildingDamageMultiplier = 2f;
                        makePlaFire = true;
                        pierceCap = 5;
                        blockArmorMultiplier = armorMultiplier = 2;
                        plaFireChance = 0.08f;
                        lifetime = 300 / speed;

                        frontColor = WHPal.SkyBlueF;
                        hitColor = trailColor = backColor = WHPal.SkyBlue;
                        shrinkX = shrinkY = 0;
                        trailLength = 7;
                        height = width = 4;
                        trailWidth = width / 2.2f;
                        trailLength = 2;
                        status = WHStatusEffects.plasmaFireBurn;
                        statusDuration = 15;

                        trailEffect = WHFx.hitPoly(20, hitColor, backColor, 1, 20, 4, 6, 60f);
                        trailChance = 0.5f;

                        intervalBullets = 2;
                        bulletInterval = 20;
                        intervalDelay = 60;
                        intervalBullet = WHBullets.PlasmaFireBall;

                        despawnEffect = hitEffect = new MultiEffect(
                                WHFx.hitPoly(10, hitColor, backColor, 3, 50, 6, 6, 60f)
                        );
                        shootEffect = new MultiEffect(
                                WHFx.hitPoly(10, hitColor, backColor, 3, 20, 6, 6, 60f),
                                shootBigColor);
                        smokeEffect = WHFx.hitPoly(10, hitColor, backColor, 3, 20, 6, 6, 60f);
                    }
                };

                BulletType attack4 = new MultiTrailBulletType(5, 450, name("pierce")) {
                    {
                        buildingDamageMultiplier = 2f;
                        lifetime = 10 * 60f;

                        splashDamageRadius = 40;
                        splashDamage = damage * 0.65f;

                        frontColor = WHPal.SkyBlueF;
                        hitColor = trailColor = backColor = WHPal.SkyBlue;
                        shrinkX = shrinkY = 0;
                        trailLength = 10;
                        width = 6;
                        height = width * 4;
                        trailWidth = width / 2.2f;
                        status = WHStatusEffects.plasmaFireBurn;
                        statusDuration = 15;

                        circleShooter = true;
                        circleShooterRadius = 30;
                        circleShooterRadiusSmooth = 20;
                        circleShooterRotateSpeed = 4;

                        homingPower = 0.1f;
                        homingRange = 300;
                        homingDelay = 10;

                        trailEffect = WHFx.square(30, hitColor, 2, 20, 4);
                        trailChance = 0.18f;

                        despawnEffect = hitEffect = new MultiEffect(
                                WHFx.square(20, hitColor, 2, splashDamageRadius, 4),
                                WHFx.trailHitSpark(45, WHPal.SkyBlue, 8, 60, 1.5f, 6),
                                WHFx.generalExplosion(15f, hitColor, 25, 4, false)
                        );
                        shootEffect = new MultiEffect(WHFx.square(20, hitColor, 2, 20, 4), shootBigColor);
                        smokeEffect = shootBigSmoke;
                    }

                    @Override
                    public void updateWeaving(Bullet b) {
                    }

                    @Override
                    public void init(Bullet b) {
                        super.init(b);
                        b.fdata = 0;
                    }

                    @Override
                    public void updateHoming(Bullet b) {
                        if (homingPower <= 0.0001f || b.time < homingDelay) {

                            Unit target = Units.closestEnemy(b.team, b.x, b.y, homingRange,
                                    unit -> unit != null && unit.checkTarget(collidesAir, collidesGround) &&
                                            !b.hasCollided(unit.id));
                            if (target != null) {
                                b.fdata = 1f;
                                b.aimX = target.x();
                                b.aimY = target.y();
                            } else {
                                b.fdata = 0;
                            }
                        }

                        if (b.fdata > 0.5f) {
                            b.vel.setAngle(Angles.moveToward(
                                    b.rotation(), b.angleTo(b.aimX, b.aimY), homingPower * Time.delta * 50f));
                        } else if (b.fdata < 0.5f && b.owner instanceof Healthc h && h.isValid()) {
                            Tmp.v1.set(h).sub(b);
                            float radiusError = Tmp.v1.len() - circleShooterRadius;
                            float tangentStrength = Mathf.clamp(1f - Math.abs(radiusError) / circleShooterRadiusSmooth);
                            Tmp.v1.rotate(90f * tangentStrength);
                            b.vel.add(Tmp.v1.limit(speed * circleShooterRotateSpeed * Time.delta)).limit(speed);
                        }
                    }
                };

                BulletType attack5 = new BulletType() {
                    {
                        splashDamageRadius = 100;
                        rangeOverride = 100;
                        speed = 0f;
                        lifetime = 1f;
                        damage = 400;
                        collides = false;
                        hittable = false;
                        drawSize = 0f;
                        hitColor = Pal.accent;
                        despawnEffect = new MultiEffect(
                                WHFx.generalExplosion(30, hitColor, splashDamageRadius, 10, true),
                                new WHEffect(35f, e -> {
                                    color(hitColor, hitColor, e.fin());

                                    rand.setSeed(e.id);
                                    randLenVectors(e.id, e.particles(e.id, 60), e.fin(Interp.pow5Out) * splashDamageRadius * 0.7f, e.fin() * splashDamageRadius * 0.3f, (x, y) -> {
                                        Fill.circle(e.x + x, e.y + y, 0.2f + e.fout() * 2.5f * Mathf.curve(e.fin(), 0, 0.2f));
                                    });
                                }));
                    }


                    @Override
                    public void init(Bullet b) {
                        super.init(b);
                        MainRenderer.addShockCircle(b.x, b.y, range, 20f, 0.2f);
                    }

                    @Override
                    public void update(Bullet b) {
                        WHUnits.nearbyBullets(b.x - range, b.y - range, range * 2f, range * 2f, other -> {
                            if (other != b && other.team != b.team
                                    && other.dst(b.x, b.y) <= range + other.hitSize() / 2f) {
                                float amount = damage * b.damageMultiplier();
                                if (other.damage() <= amount) other.remove();
                                else other.damage(other.damage() - amount);
                            }
                        });

                        WHUnits.nearby(b.team, b.x, b.y, splashDamageRadius / 2, target -> {
                            if (!target.hittable() && target.team != b.team) return;
                            target.shield(target.shield + 1000);
                            target.heal(target.maxHealth() * 0.04f);
                        });

                        b.remove();
                    }
                };

                BulletType attack6 = new DOTBulletType() {
                    {
                        lifetime = 120f;
                        range = 300f;
                        DOTDamage = damage = 100;
                        damageInterval = 20;
                        hitColor = WHPal.PsyColor;
                        splashDamageRadius = DOTRadius = 32;
                        radIncrease = 0.1f;
                        despawnEffect = new MultiEffect(
                                WHFx.arcBurst3D(50, hitColor, 2, splashDamageRadius, 1.5f, 120, 10),
                                WHFx.multipRings(70, hitColor, splashDamageRadius, 3)
                        );
                    }

                    Effect e1 = new Effect(30, e -> {
                        color(hitColor);
                        stroke(2f * e.fout());
                        float height = 100;
                        Tmp.v1.trns(90, height * e.fout());
                        circle(e.x, e.y + Tmp.v1.y, splashDamageRadius);
                    });

                    @Override
                    public void init(Bullet b) {
                        super.init(b);
                        MainRenderer.addShockCircle(b.x, b.y, splashDamageRadius, lifetime * 1.5f, 1.2f);
                    }

                    @Override
                    public void update(Bullet b) {
                        super.update(b);
                        if (b.fin() > 0.1f && b.timer(2, 20)) {
                            e1.create(b.x, b.y, 0, hitColor, null);
                        }
                    }

                    @Override
                    public void drawBullet(Bullet b) {
                    }

                    @Override
                    public void draw(Bullet b) {
                        super.draw(b);
                        Draw.color(hitColor);
                        Lines.stroke(2 * b.fout());
                        WHLines.circle(b.x, b.y, splashDamageRadius * Mathf.curve(b.fin(), 0, 0.15f) * WHFx.fout(b.fin(), 0.9f));
                    }

                    @Override
                    public void despawned(Bullet b) {
                        super.despawned(b);
                        WHUnits.nearbyEnemies(b.team, b.x, b.y, splashDamageRadius * 2, target -> {
                            if (!target.hittable()) return;
                            target.vel.setZero();
                            target.apply(WHStatusEffects.powerReduce2, 60);
                            target.apply(WHStatusEffects.scare, 30);
                        });

                        WHUnits.nearbyEnemies(b.team, b.x, b.y, splashDamageRadius, target -> {
                            if (!target.hittable()) return;
                            if (target.health() < 4000) target.kill();
                            else target.damagePierce(2000);
                        });
                    }
                };

                firstStep.addAttack(new MultiModeWeapon("attack1") {{
                            x = 44 / 4f;
                            y = 127f / 4;
                            reload = 60;
                            recoil = 5f;
                            shake = 2f;
                            mirror = false;
                            shoot.shots = 8;
                            shoot.shotDelay = 5;
                            shoot.firstShotDelay = 20;
                            recoilTime = 45f;
                            bullet = attack1;
                        }})
                        .weight(0.35f)
                        .actionTime(140)
                        .actionInterp(Interp.smooth)
                        .relative()
                        .keyframe(0.1f, newPose()
                                .parts(-4, 8, 15, 0)
                                .parts(-1, -2, 5, 1)
                                .parts(0.5f, 2, 5, 2)
                                .parts(0, 0, 10, 3))
                        .keyframe(0.9f, newPose()
                                .parts(-4, 8, 15, 0)
                                .parts(-1, -2, 5, 1)
                                .parts(0.5f, 2, 5, 2)
                                .parts(0, 0, 10, 3))
                        .endPose(newPose()
                                .parts(0, 0, 0, 0)
                                .parts(0, 0, 0, 1)
                                .parts(0, 0, 0, 2)
                                .parts(0, 0, 0, 3)
                        );

                firstStep.addAttack(new MultiModeWeapon("attack2") {{
                            x = 44 / 4f;
                            y = 127f / 4;
                            reload = 60;
                            recoil = 5f;
                            shake = 2f;
                            mirror = false;
                            shoot = new ShootSpread() {{
                                spread = 4;
                                shots = 5;
                            }};
                            recoilTime = 45f;
                            bullet = attack2;
                        }})
                        .shootProgress(0.75f)
                        .weight(0.5f)
                        .actionTime(50)
                        .actionInterp(Interp.pow2Out)
                        .relative()
                        .keyframe(0.3f, newPose()
                                .parts(-2, -4, -15, 0)
                                .parts(0, -3, -15, 1)
                                .parts(0.5f, 2, -15, 2)
                                .parts(0, 0, -15, 3))
                        .keyframe(0.75f, newPose()
                                .parts(-2, 10, 30, 0)
                                .parts(-1, 2, 5, 1)
                                .parts(0.5f, 2, 5, 2)
                                .parts(0, 0, 10, 3))
                        .endPose(newPose()
                                .parts(0, 0, 0, 0)
                                .parts(0, 0, 0, 1)
                                .parts(0, 0, 0, 2)
                                .parts(0, 0, 0, 3)
                        );

                firstStep.addAttack(new MultiModeWeapon("attack2.5") {{
                            x = 44 / 4f;
                            y = 127f / 4;
                            reload = 60;
                            recoil = 5f;
                            shake = 2f;
                            mirror = false;
                            inaccuracy = 4;
                            shoot = new ShootSpread() {{
                                spread = 2;
                                shots = 7;
                                shotDelay = 4;
                            }};
                            recoilTime = 45f;
                            bullet = attack2;
                        }})
                        .shootProgress(0.65f)
                        .weight(0.2f)
                        .actionTime(50)
                        .actionInterp(Interp.pow2Out)
                        .relative()
                        .keyframe(0.3f, newPose()
                                .parts(-2, -4, -15, 0)
                                .parts(0, -3, -15, 1)
                                .parts(0.5f, 2, -15, 2)
                                .parts(0, 0, -15, 3))
                        .keyframe(0.65f, newPose()
                                .parts(-2, 10, 30, 0)
                                .parts(-1, 2, 5, 1)
                                .parts(0.5f, 2, 5, 2)
                                .parts(0, 0, 10, 3))
                        .endPose(newPose()
                                .parts(0, 0, 0, 0)
                                .parts(0, 0, 0, 1)
                                .parts(0, 0, 0, 2)
                                .parts(0, 0, 0, 3)
                        );

                   /*0 = weapon1
                1 = left shoulder
                2 = right shoulder
                3 = body
                4 = head*/


                firstStep.addAttack(new MultiModeWeapon("attack3") {{
                            x = -42 / 4f;
                            y = 29 / 4f;
                            reload = 60;
                            recoil = 5f;
                            shake = 2f;
                            mirror = false;
                            shoot = new ShootPattern() {{
                                shots = 12;
                                shotDelay = 3;
                            }};
                            recoilTime = 45f;
                            bullet = attack3;
                        }})
                        .shootProgress(0.75f)
                        .weight(1)
                        .actionTime(50)
                        .actionInterp(Interp.pow2Out)
                        .relative()
                        .keyframe(0.3f, newPose()
                                .parts(0, 0, 0, 0)
                                .parts(0, -3, 15, 1)
                                .parts(0, 0, 0, 2)
                                .parts(0, 0, 0, 3))
                        .keyframe(0.75f, newPose()
                                .parts(0, 0, 0, 0)
                                .parts(0, 6, -20, 1)
                                .parts(0, 0, 0, 2)
                                .parts(0, 0, -15, 3))
                        .endPose(newPose()
                                .parts(0, 0, 0, 0)
                                .parts(0, 0, 0, 1)
                                .parts(0, 0, 0, 2)
                                .parts(0, 0, 0, 3)
                        );

                firstStep.addAttack(new MultiModeWeapon("attack4") {{
                            x = 0 / 4f;
                            y = 116f / 4f;
                            reload = 60;
                            recoil = 5f;
                            shake = 2f;
                            mirror = false;
                            shoot = new ShootSpread() {{
                                spread = 120;
                                shots = 3;
                            }};
                            recoilTime = 45f;
                            bullet = attack4;
                        }})
                        .shootProgress(0.75f)
                        .weight(0.2f)
                        .actionTime(45)
                        .actionInterp(Interp.pow2Out)
                        .relative()
                        .keyframe(0.5f, newPose()
                                .parts(0, 0, 0, 0)
                                .parts(0, 0, 0, 1)
                                .parts(0, 0, 0, 2)
                                .parts(0, 0, 0, 3))
                        .keyframe(0.75f, newPose()
                                .parts(0, -21 / 4f, 0, 0)
                                .parts(0, 0, 0, 1)
                                .parts(0, 0, 0, 2)
                                .parts(0, 0, 0, 3))
                        .endPose(newPose()
                                .parts(0, 0, 0, 0)
                                .parts(0, 0, 0, 1)
                                .parts(0, 0, 0, 2)
                                .parts(0, 0, 0, 3)
                        );

                firstStep.addAttack(new MultiModeWeapon("attack5") {
                            {
                                requireTarget = true;
                                x = 0f;
                                y = 20 / 4f;
                                reload = 75f;
                                range = 150f;
                                shootCone = 360f;
                                bullet = attack5;
                            }

                            @Override
                            protected Teamc findTarget(Unit unit, float x, float y, float range, boolean air, boolean ground) {
                                return BulletGrid.closest(x, y, range, b -> b.team != unit.team);
                            }

                            @Override
                            protected boolean checkTarget(Unit unit, Teamc target, float x, float y, float range) {
                                return !(target instanceof Bullet bullet
                                        && bullet.team != unit.team
                                        && bullet.dst(x, y) <= range);
                            }

                            @Override
                            protected void shoot(Unit unit, WeaponMount mount, float shootX, float shootY, float rotation) {
                                MainRenderer.addShockCircle(shootX, shootY, 18f, 18f, 0.45f);
                                super.shoot(unit, mount, shootX, shootY, rotation);
                            }
                        }).shootProgress(0.75f)
                        .weight(0.5f)
                        .actionTime(30)
                        .actionInterp(Interp.pow2Out)
                        .relative()
                        .keyframe(0.5f, newPose()
                                .parts(0, 0, 0, 0)
                                .parts(0, 0, 0, 1)
                                .parts(0, 0, 0, 2)
                                .parts(0, 0, 0, 3))
                        .keyframe(0.75f, newPose()
                                .parts(0, -21 / 4f, 0, 0)
                                .parts(0, 0, 0, 1)
                                .parts(0, 0, 0, 2)
                                .parts(0, 0, 0, 3))
                        .endPose(newPose()
                                .parts(0, 0, 0, 0)
                                .parts(0, 0, 0, 1)
                                .parts(0, 0, 0, 2)
                                .parts(0, 0, 0, 3)
                        );

                firstStep.addAttack(new MultiModeWeapon("attack6") {
                            {
                                requireTarget = true;
                                x = -42 / 4f;
                                y = 29 / 4f;
                                reload = 50f;
                                range = 300f;
                                rotate = false;
                                shootCone = 360f;
                                bullet = attack6;
                            }

                            @Override
                            protected void shoot(Unit unit, WeaponMount mount, float shootX, float shootY, float rotation) {
                                if (!(mount.target instanceof Unit target) || !target.isAdded()) return;
                                if (unit instanceof MultiModePowerArmourUnit multiUnit && attackIndex >= 0) {
                                    multiUnit.onModeShot(attackIndex);
                                }
                                MainRenderer.addShockCircle(shootX, shootY, 16f, 120, 0.3f);
                                attack6.create(unit, unit.team, target.x, target.y, rotation);
                                mount.reload = reload;
                            }
                        }).shootProgress(0.75f)
                        .weight(0.15f)
                        .actionTime(50)
                        .actionInterp(Interp.pow2Out)
                        .relative()
                        .keyframe(0.3f, newPose()
                                .parts(0, 0, 0, 0)
                                .parts(0, -3, 15, 1)
                                .parts(0, 0, 0, 2)
                                .parts(0, 0, 0, 3))
                        .keyframe(0.75f, newPose()
                                .parts(0, 0, 0, 0)
                                .parts(0, 6, -20, 1)
                                .parts(0, 0, 0, 2)
                                .parts(0, 0, -15, 3))
                        .endPose(newPose()
                                .parts(0, 0, 0, 0)
                                .parts(0, 0, 0, 1)
                                .parts(0, 0, 0, 2)
                                .parts(0, 0, 0, 3)
                        );

                 /*  0 = weapon1
                1 = left shoulder
                2 = right shoulder
                3 = body
                4 = head
                */

                firstStep.addAttack(new MultiModeWeapon("attack7") {{
                            x = 0 / 4f;
                            y = 116f / 4f;
                            reload = 60;
                            recoil = 5f;
                            shake = 2f;
                            mirror = false;
                            shoot = new ShootSpread() {{
                                spread = 2;
                                shots = 20;
                            }};
                            recoilTime = 45f;
                            BulletType attack7 = attack3.copy();
                            attack7.lifetime = attack3.lifetime * 0.6f;
                            attack7.pierceCap = 5;
                            bullet = attack7;
                        }})
                        .shootProgress(0.75f)
                        .weight(0.2f)
                        .actionTime(30)
                        .actionInterp(Interp.pow2Out)
                        .relative()
                        .keyframe(0.4f, newPose()
                                .parts(-2, -1, 120, 0)
                                .parts(0, -5, 40, 1)
                                .parts(0, 3, 40, 2)
                                .parts(0, 0, 20, 3))
                        .keyframe(0.8f, newPose()
                                .parts(0, -1, -200, 0)
                                .parts(2, 2, -60, 1)
                                .parts(0, 0, -60, 2)
                                .parts(0, 0, -45, 3))
                        .endPose(newPose()
                                .parts(0, 0, 0, 0)
                                .parts(0, 0, 0, 1)
                                .parts(0, 0, 0, 2)
                                .parts(0, 0, 0, 3)
                        );

            }
        };

        M3 = new PowerArmourUnitType("m3") {
            {
                speed = 1;
                hitSize = 18f;
                rotateSpeed = 3f;
                targetAir = true;
                health = 3000;
                armor = 13f;
                mechFrontSway = 0.3f;
                outlineRadius = 3;
                mechLegColor = outlineColor = WHPal.Outline;

                weapons.add(
                        new Weapon("") {{
                            y = 0f;
                            x = 23 / 4f;
                            reload = 70;

                            layerOffset = 0.01f;

                            shootY = 70 / 4f;

                            recoil = 5f;
                            shake = 1f;

                            mirror = false;
                            cooldownTime = recoilTime = 120;

                            shootWarmupSpeed = 0.15f;
                            minWarmup = 0.99f;

                            shootSound = Sounds.shootLancer;
                            chargeSound = Sounds.chargeLancer;

                            float reY = -5f / 4f, reRot = -10f;
                            PowerArmourWeaponData.of(this).unitParts.addAll(
                                    new UnitRegionPart("weapon1") {
                                        {
                                            x = 16 / 4f;
                                            y = 21 / 4f;

                                            moveX = 7 / 4f;
                                            moveY = -1 / 4f;
                                            moveRot = -70;

                                            rotation = 75;
                                            sinAngle = 8;
                                            bodyScl = 12;
                                            swingScl = 0.005f;
                                            swingFront = false;

                                            moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, reY, 0));
                                        }
                                    },

                                    new UnitRegionPart("hand") {{
                                        x = -34 / 4f;
                                        y = 5 / 4f;

                                        moveX = 14 / 4f;
                                        moveY = 26 / 4f;
                                        moveRot = -20;

                                        rotation = -40;
                                        sinAngle = 8;
                                        bodyScl = 12;
                                        swingScl = 0.005f;
                                        swingFront = false;

                                        layerOffset = -0.001f;

                                        moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, reY, 0));
                                    }},

                                    new UnitRegionPart("body") {{
                                        x = y = 0;
                                        moveRot = -20;
                                        sinAngle = 4;
                                        bodyScl = 5;
                                        swingFront = false;

                                        moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, 0, reRot));
                                    }},

                                    //left
                                    new UnitRegionPart("shoulder") {{
                                        outlineLayerOffset = -0.1f;
                                        x = y = 0;
                                        moveX = 3 / 4f;
                                        moveY = 5 / 4f;
                                        moveRot = -10;
                                        sinAngle = 5;
                                        bodyScl = 8;
                                        swingScl = 0.001f;
                                        symmetry = true;
                                        moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, reY, 0));
                                    }},
                                    //right
                                    new UnitRegionPart("shoulder") {{
                                        outlineLayerOffset = -0.1f;
                                        x = y = 0;
                                        moveX = 3 / 4f;
                                        moveY = -3 / 4f;
                                        moveRot = -15;
                                        sinAngle = 5;
                                        bodyScl = 8;
                                        swingScl = 0.001f;
                                        moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, reY, 0));
                                    }},
                                    new UnitRegionPart("head") {{
                                        x = y = 0;
                                        layerOffset = 1;
                                        sinAngle = 3;
                                        bodyScl = 10;
                                        swingScl = 0.001f;
                                        outline = false;
                                        swingFront = false;
                                    }}
                            );

                            shoot.shots = 2;
                            shoot.shotDelay = 12;
                            shoot.firstShotDelay = 20;
                            parentizeEffects = true;

                            bullet = new LightingLaserBulletType(120) {{
                                recoil = 0.15f;
                                Color color = hitColor = lightningColor = WHPal.SkyBlueF.cpy();
                                chargeEffect = WHFx.genericCharge(20, hitColor, 5, 30).followParent(true);
                                laserEffect = Fx.none;
                                lifetime = 30;
                                length = 270;
                                width = 7;
                                pierceCap = 5;
                                sideAngle = 90;
                                sideLength = 8;
                                colors = new Color[]{color.a(0.4f), color.a(0.7f), color, Color.white};
                            }};
                        }}
                );
            }
        };

        M2 = new PowerArmourUnitType("m2") {
            {
                speed = 0.9f;
                hitSize = 12;
                rotateSpeed = 2.5f;
                targetAir = true;
                health = 1500;
                armor = 10f;
                mechFrontSway = 0.3f;
                outlineRadius = 3;
                mechLegColor = outlineColor = WHPal.Outline;

                abilities.addAll(
                        new TeamCombatAbility(),
                        new BerserkOnAllyDeathAbility()
                );

                weapons.add(
                        new Weapon("") {{
                            y = 0f;
                            x = 23 / 4f;
                            reload = 12;

                            layerOffset = 0.01f;

                            shootY = 50 / 4f;

                            recoil = 5f;
                            shake = 1f;

                            mirror = false;
                            cooldownTime = recoilTime = 120;

                            shootWarmupSpeed = 0.17f;
                            minWarmup = 0.99f;


                            shootSound = Sounds.shootLocus;
                            soundPitchMax = 1.2f;

                            float reY = -5f / 4f, reRot = -10f;
                            PowerArmourWeaponData.of(this).unitParts.addAll(
                                    new UnitRegionPart("weapon1") {
                                        {
                                            x = 16 / 4f;
                                            y = 21 / 4f;

                                            moveX = 7 / 4f;
                                            moveY = -15 / 4f;
                                            moveRot = -70;

                                            rotation = 75;
                                            sinAngle = 8;
                                            bodyScl = 12;
                                            swingScl = 0.005f;
                                            swingFront = false;

                                            moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, reY, 0));
                                        }
                                    },

                                    new UnitRegionPart("hand") {{
                                        x = -34 / 4f;
                                        y = 5 / 4f;

                                        moveX = 14 / 4f;
                                        moveY = 11 / 4f;
                                        moveRot = -20;

                                        rotation = -40;
                                        sinAngle = 8;
                                        bodyScl = 12;
                                        swingScl = 0.005f;
                                        swingFront = false;

                                        layerOffset = -0.001f;

                                        moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, reY, 0));
                                    }},

                                    new UnitRegionPart("body") {{
                                        x = y = 0;
                                        moveRot = -20;
                                        sinAngle = 4;
                                        bodyScl = 5;
                                        swingFront = false;

                                        moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, 0, reRot));
                                    }},

                                    //left
                                    new UnitRegionPart("shoulder") {{
                                        outlineLayerOffset = -0.1f;
                                        x = y = 0;
                                        moveX = 3 / 4f;
                                        moveY = 5 / 4f;
                                        moveRot = -10;
                                        sinAngle = 5;
                                        bodyScl = 8;
                                        swingScl = 0.001f;
                                        symmetry = true;
                                        moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, reY, 0));
                                    }},
                                    //right
                                    new UnitRegionPart("shoulder") {{
                                        outlineLayerOffset = -0.1f;
                                        x = y = 0;
                                        moveX = 3 / 4f;
                                        moveY = -3 / 4f;
                                        moveRot = -15;
                                        sinAngle = 5;
                                        bodyScl = 8;
                                        swingScl = 0.001f;
                                        moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, reY, 0));
                                    }},
                                    new UnitRegionPart("head") {{
                                        x = y = 0;
                                        layerOffset = 1;
                                        sinAngle = 3;
                                        bodyScl = 10;
                                        swingScl = 0.001f;
                                        outline = false;
                                        swingFront = false;
                                    }}
                            );

              /*  shoot.shots=2;
                shoot.shotDelay=12;*/
                            shoot.firstShotDelay = 10;
                            parentizeEffects = true;

                            bullet = new RailBulletType() {{
                                length = 200;
                                damage = 60;
                                hitColor = Color.valueOf("feb380");
                                hitEffect = endEffect = Fx.hitBulletColor;
                                pierceDamageFactor = 0.25f;

                                smokeEffect = Fx.colorSpark;

                                endEffect = new Effect(14f, e -> {
                                    color(e.color);
                                    Drawf.tri(e.x, e.y, e.fout() * 1.5f, 5f, e.rotation);
                                });

                                shootEffect = new Effect(10, e -> {
                                    color(e.color);
                                    float w = 1.2f + 7 * e.fout();

                                    Drawf.tri(e.x, e.y, w, 30f * e.fout(), e.rotation);
                                    color(e.color);

                                    for (int i : Mathf.signs) {
                                        Drawf.tri(e.x, e.y, w * 0.9f, 18f * e.fout(), e.rotation + i * 90f);
                                    }

                                    Drawf.tri(e.x, e.y, w, 4f * e.fout(), e.rotation + 180f);
                                });

                                lineEffect = new Effect(20f, e -> {
                                    if (!(e.data instanceof Vec2 v)) return;

                                    color(e.color);
                                    stroke(e.fout() * 1.1f + 0.6f);

                                    Fx.rand.setSeed(e.id);
                                    for (int i = 0; i < 7; i++) {
                                        Fx.v.trns(e.rotation, Fx.rand.random(8f, v.dst(e.x, e.y) - 8f));
                                        Lines.lineAngleCenter(e.x + Fx.v.x, e.y + Fx.v.y, e.rotation + e.finpow(), e.foutpowdown() * 20f * Fx.rand.random(0.5f, 1f) + 0.3f);
                                    }

                                    e.scaled(14f, b -> {
                                        stroke(b.fout() * 1.5f);
                                        color(e.color);
                                        Lines.line(e.x, e.y, v.x, v.y);
                                    });
                                });
                            }};

                        }}
                );
            }
        };

        M1 = new PowerArmourUnitType("m1") {
            {
                speed = 0.7f;
                hitSize = 12;
                rotateSpeed = 2f;
                targetAir = true;
                health = 600;
                armor = 8;
                mechFrontSway = 0.3f;
                outlineRadius = 3;
                mechLegColor = outlineColor = WHPal.Outline;

                weapons.add(
                        new Weapon("") {{
                            y = 0f;
                            x = 9 / 4f;
                            reload = 40;

                            layerOffset = 0.01f;

                            shootY = 25 / 4f;

                            recoil = 5f;
                            shake = 1f;

                            mirror = false;
                            cooldownTime = recoilTime = 20;

                            shootWarmupSpeed = 0.1f;
                            minWarmup = 0.99f;

                            shootSound = WHSounds.pulseLaserFire01;

                            float reY = -3f / 4f, reRot = -5;
                            PowerArmourWeaponData.of(this).unitParts.addAll(
                                    new UnitRegionPart("weapon1") {
                                        {
                                            x = 7 / 4f;
                                            y = 12 / 4f;

                                            moveX = 3 / 4f;
                                            moveY = -8 / 4f;
                                            moveRot = -70;

                                            rotation = 75;
                                            sinAngle = 8;
                                            bodyScl = 12;
                                            swingScl = 0.005f;
                                            swingFront = false;

                                            symmetry = true;

                                            moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, reY, 0));
                                        }
                                    },

                                    new UnitRegionPart("body") {{
                                        x = y = 0;
                                        sinAngle = 4;
                                        bodyScl = 5;
                                        swingFront = false;

                                        moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, 0, reRot));
                                    }},

                                    //left
                                    new UnitRegionPart("shoulder") {{
                                        x = y = 0;
                                        outlineLayerOffset = -0.1f;
                                        moveX = 1 / 4f;
                                        moveY = 3 / 4f;
                                        moveRot = -40;
                                        sinAngle = 5;
                                        bodyScl = 8;
                                        swingScl = 0.001f;
                                        symmetry = true;
                                        moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, reY, 0));
                                    }},
                                    //right
                                    new UnitRegionPart("shoulder") {{
                                        x = y = 0;
                                        outlineLayerOffset = -0.1f;
                                        moveX = 3 / 4f;
                                        moveY = -3 / 4f;
                                        moveRot = -15;
                                        sinAngle = 5;
                                        bodyScl = 8;
                                        swingScl = 0.001f;
                                        moves.add(new UnitPartMove(UnitPartProgress.recoil.curve(Interp.smooth), 0, reY, 0));
                                    }}
                            );

                            shoot.shots = 3;
                            shoot.shotDelay = 6;
                            shoot.firstShotDelay = 20;
                            parentizeEffects = true;

                            bullet = new CritBulletType(6, 23) {{
                                sprite = "missile-large";
                                smokeEffect = Fx.shootBigSmoke;
                                shootEffect = Fx.shootBigColor;
                                width = 5f;
                                height = 7f;
                                lifetime = 175 / speed;
                                hitSize = 4f;
                                hitColor = backColor = trailColor = Color.valueOf("feb380");
                                frontColor = Color.white;
                                trailWidth = 1.7f;
                                trailLength = 5;
                                despawnEffect = hitEffect = Fx.hitBulletColor;
                            }};
                        }}
                );
            }
        };

        MEn1 = new PowerArmourUnitType("mEn1") {
            {

                hidden = true;
                String n = name;
                speed = 1f;
                hitSize = 30;
                rotateSpeed = 1.65f;
                health = 30000;
                armor = 30;

                drownTimeMultiplier = 0.5f;

                outlineRadius = 3;
                outlineColor = WHPal.Outline;
                stepShake = 0.15f;
                singleTarget = true;

                abilities.add(new PcShieldArcAbility() {{
                    cooldown = 45 * 60f;
                    radius = 20;
                    width = 8f;
                    regen = 6;
                    chanceDeflect = 0.2f;
                    max = 5000;
                    angle = 100;
                    whenShooting = false;
                }});


                outlineRadius = 3;
                mechLegColor = outlineColor = WHPal.Outline;

                range = 300;

                MinRangeWeapon sWeapon = new MinRangeWeapon(name(n + "-weapon2")) {{

                    reload = 3;
                    velocityRnd = 0.15f;
                    x = -68 / 4f;
                    y = 0f;
                    recoil = 2;
                    shootY = 64 / 4f;
                    inaccuracy = 3;
                    shootSound = shootSpectre;
                    bullet = new CritBulletType(15, 100) {{
                        pierceCap = 2;
                        splashDamage = damage * 0.7f;
                        splashDamageRadius = 32;
                        width = 8;
                        height = width * 2;
                        lifetime = 300 / speed;
                        shrinkY = 0;
                        frontColor = WHPal.WHYellow2;
                        trailColor = hitColor = backColor = WHPal.ShootOrange;

                        trailLength = 4;
                        trailWidth = width / 4;

                        smokeEffect = Fx.shootBig;
                        shootEffect = WHFx.shootLine(15, 15);
                        hitEffect = despawnEffect = new MultiEffect(
                                WHFx.generalExplosion(5, hitColor, splashDamageRadius, 5, false),
                                WHFx.square(25, hitColor, 4, 25, 4),
                                WHFx.hitSpark(20, WHPal.ShootOrange, 4, 25, 2, 8));
                    }};
                }};

                MinRangeWeapon sWeapon2 = new MinRangeWeapon(name(n + "-weapon3")) {{

                    reload = 140;
                    x = 0;
                    y = 0f;
                    shoot = new ShootAlternate() {
                        {
                            firstShotDelay = 12;
                        }
                    };
                    recoil = 2;
                    shootX = -68 / 4f;
                    shootY = 80 / 4f;
                    shootSound = shootMeltdown;
                    loopSound = beamMeltdown;
                    continuous = true;
                    alternate = true;
                    mirror = true;
                    bullet = new ContinuousLaserBulletType() {{
                        damage = 100;
                        width = 3;
                        length = 200;
                        damageInterval = 6;
                        lifetime = 90;
                        pierceCap = 3;
                        backLength = 10;
                        frontLength = 50;
                        Color c = hitColor = WHPal.ShootOrange.cpy();
                        colors = new Color[]{c.a(0.2f), c.a(0.5f), c.a(0.7f), c, Color.white};

                        hitEffect = new MultiEffect(
                                WHFx.hitCircle(15, hitColor, Color.lightGray, 6, 40, 8)
                        );
                    }};
                }};

                weapons.add(
                        new Weapon("") {{
                            reload = 70;

                            recoil = 5f;
                            shake = 2f;

                            shootY = shootX = 0;

                            controllable = false;
                            autoTarget = true;

                            mirror = false;
                            cooldownTime = recoilTime = 45;
                            shoot.firstShotDelay = 20;
                            PowerArmourWeaponData.of(this).actionTime = 20f;
                            PowerArmourWeaponData.of(this).actionInInterp = Interp.pow2In;
                            PowerArmourWeaponData.of(this).actionOutInterp = Interp.pow2Out;

                            shootWarmupSpeed = 0.12f;
                            minWarmup = 0.95f;

                            PowerArmourWeaponData.of(this).melee = true;

                            PowerArmourWeaponData.of(this).unitParts.addAll(

                                    new UnitRegionPart("hand") {{
                                        x = 66 / 4f;
                                        y = -10 / 4f;

                                        actionRot = -10;
                                        actionX = -5 / 4f;
                                        actionY = -40 / 4f;

                                        actionGrowY = actionGrowX = 0.1f;

                                        rotation = 6f;

                                        sinGrowX = -0.3f;

                                        moveX = 2 / 4f;
                                        moveY = 10 / 4f;

                                        sinAngle = 3;
                                        bodyScl = 9.5f;
                                        swingFront = true;
                                        moves.addAll(new UnitPartMove(UnitPartProgress.smoothHeat, 0, 100 / 4f, 24));
                                    }},
                                    //LeftHand
                                    new UnitRegionPart("hand") {{
                                        x = -66 / 4f;
                                        y = -10 / 4f;

                                        actionRot = -40;
                                        actionX = 10 / 4f;
                                        actionY = 50 / 4f;

                                        actionGrowY = -0.1f;
                                        actionGrowX = -0.2f;

                                        rotation = -6f;

                                        sinGrowX = -0.3f;

                                        moveX = 2 / 4f;
                                        moveY = 10 / 4f;

                                        sinAngle = 3;
                                        bodyScl = 9.5f;
                                        swingFront = true;
                                        symmetry = true;
                                    }},

                                    new UnitRegionPart("body") {{
                                        x = y = 0;
                                        actionRot = -60;
                                        sinAngle = 2;
                                        bodyScl = 5;
                                        swingFront = false;
                                    }},
                                    //left
                                    new UnitRegionPart("shoulder") {{
                                        x = y = 0;
                                        actionX = 6 / 4f;
                                        actionY = 10 / 4f;
                                        actionRot = -20;
                                        sinAngle = 8;
                                        bodyScl = 5;
                                        symmetry = true;
                                        swingScl = 0.01f;
                                    }},
                                    //right
                                    new UnitRegionPart("shoulder") {{
                                        x = y = 0;
                                        actionX = -2 / 4f;
                                        actionY = -15 / 4f;
                                        actionRot = -15;
                                        sinAngle = 8;
                                        bodyScl = 5;
                                        swingScl = 0.01f;
                                    }},

                                    new UnitRegionPart("head") {{
                                        x = y = 0;
                                        actionRot = 5;
                                        layerOffset = 1;
                                        sinAngle = 2;
                                        bodyScl = 5;
                                        outline = false;
                                        swingFront = false;
                                    }}
                            );
                            shootSound = explosionTitan;

                            bullet = new CritBulletType(4, 1300) {{
                                height = width = 0;
                                critChance = 0.2f;
                                splashDamage = damage * 0.8f;
                                splashDamageRadius = 64;
                                absorbable = hittable = collidesAir = false;
                                lifetime = 15;
                                lightningColor = hitColor = WHPal.ShootOrange;
                                smokeEffect = shootEffect = none;
                                hitEffect = new MultiEffect(
                                        WHFx.generalExplosion(60, hitColor, splashDamageRadius * 0.7f, 5, true),
                                        WHFx.square(60, hitColor, 10, splashDamageRadius * 0.7f, 6));
                            }};
                        }}
                );
                weapons.addAll(
                        sWeapon,
                        sWeapon2
                );
            }
        };

        t6AssemblyDrone = new UnitType("t6-assembly-drone") {{
            constructor = BuildingTetherPayloadUnit::create;
            controller = u -> new AssemblerAI();

            flying = true;
            drag = 0.06f;
            accel = 0.11f;
            speed = 1.3f;
            health = 500;
            engineSize = 2f;
            engineOffset = 6.5f;
            payloadCapacity = 0f;
            targetable = false;
            bounded = false;

            outlineColor = WHPal.OutlineS;
            isEnemy = false;
            hidden = true;
            useUnitCap = false;
            logicControllable = false;
            playerControllable = false;
            allowedInPayloads = false;
            createWreck = false;
            envEnabled = Env.any;
            envDisabled = Env.none;

            immunities.addAll(WHStatusEffects.rust, WHStatusEffects.acidRain);
        }};

        mechaAssemblerDrone = new UnitType("mecha-assembler-drone") {{
            constructor = BuildingTetherPayloadUnit::create;
            controller = u -> new AssemblerAI();

            flying = true;
            drag = 0.06f;
            accel = 0.11f;
            speed = 1.3f;
            health = 1000;
            engineSize = 2f;
            engineOffset = 18 / 4f;
            payloadCapacity = 0f;
            buildBeamOffset = 8 / 4f;
            targetable = false;
            bounded = false;

            outlineColor = WHPal.Outline;
            isEnemy = false;
            hidden = true;
            useUnitCap = false;
            logicControllable = false;
            playerControllable = false;
            allowedInPayloads = false;
            createWreck = false;
            envEnabled = Env.any;
            envDisabled = Env.none;

            immunities.addAll(WHStatusEffects.rust, WHStatusEffects.acidRain);
        }};

        float coreFleeRange = 500f;

        reborn = new WHUnitType("reborn") {{
            constructor = PayloadUnit::create;
            coreUnitDock = true;
            controller = u -> new BuilderAI(true, coreFleeRange);
            isEnemy = false;
            envDisabled = 0;

            range = 60f;
            faceTarget = true;
            targetPriority = -2;
            lowAltitude = false;
            mineWalls = true;
            mineFloor = true;
            mineHardnessScaling = false;
            flying = true;
            mineSpeed = 6f;
            buildBeamOffset = mineBeamOffset = 31 / 4f;
            mineTier = 3;
            buildSpeed = 1.7f;
            drag = 0.08f;
            speed = 5.6f;
            rotateSpeed = 7f;
            accel = 0.09f;
            itemCapacity = 60;
            health = 300f;
            armor = 5f;
            hitSize = 9f;
            engineOffset = 36 / 4f;
            engineSize = 3;
            payloadCapacity = 2f * 2f * tilesize * tilesize;
            pickupUnits = false;
            vulnerableWithPayloads = true;

            fogRadius = 0f;
            targetable = false;
            hittable = false;

            setEnginesMirror(
                    new UnitEngine(33 / 4f, -23 / 4f, 2.2f, 45f)
            );

            weapons.add(new RepairBeamWeapon() {{
                widthSinMag = 0.11f;
                reload = 20f;
                x = 0f;
                y = 31 / 4f;
                rotate = false;
                shootY = 0f;
                beamWidth = 0.7f;
                repairSpeed = 3.1f;
                fractionRepairSpeed = 0.06f;
                aimDst = 0f;
                shootCone = 15f;
                mirror = false;

                targetUnits = false;
                targetBuildings = true;
                autoTarget = false;
                controllable = true;
                laserColor = Pal.accent;
                healColor = Pal.accent;

                bullet = new BulletType() {{
                    maxRange = 60f;
                }};
            }});

            immunities.addAll(WHStatusEffects.rust, WHStatusEffects.acidRain);
        }};

        recovery = new WHUnitType("recovery") {{
            constructor = PayloadUnit::create;
            coreUnitDock = true;
            controller = u -> new BuilderAI(true, coreFleeRange);
            isEnemy = false;
            envDisabled = 0;

            range = 60f;
            targetPriority = -2;
            lowAltitude = false;
            faceTarget = true;
            mineWalls = true;
            mineFloor = true;
            mineHardnessScaling = false;
            flying = true;
            mineSpeed = 8f;
            buildBeamOffset = mineBeamOffset = 27 / 4f;
            mineTier = 4;
            buildSpeed = 2f;
            drag = 0.08f;
            speed = 7f;
            rotateSpeed = 8f;
            accel = 0.09f;
            itemCapacity = 90;
            health = 800f;
            armor = 5f;
            hitSize = 11f;
            payloadCapacity = 2f * 2f * tilesize * tilesize;
            pickupUnits = false;
            vulnerableWithPayloads = true;

            fogRadius = 0f;
            targetable = false;
            hittable = false;

            engineOffset = 30 / 4f;
            engineSize = 3.1f;

            weapons.add(new RepairBeamWeapon() {{
                            widthSinMag = 0.11f;
                            reload = 20f;
                            x = 25 / 4f;
                            y = 14 / 4f;
                            rotate = false;
                            shootY = 0f;
                            beamWidth = 0.7f;
                            aimDst = 0f;
                            shootCone = 15f;
                            mirror = true;

                            repairSpeed = 3.3f;
                            fractionRepairSpeed = 0.06f;

                            targetUnits = false;
                            targetBuildings = true;
                            autoTarget = false;
                            controllable = true;
                            laserColor = Pal.accent;
                            healColor = Pal.accent;

                            bullet = new BulletType() {{
                                maxRange = 60f;
                            }};
                        }},
                    new HealConeWeapon(name(name + "-weapon")) {{
                        x = 0f;
                        y = 27 / 4f;
                        shootY = 0;
                        shootCone = 30f;
                        rotate = true;
                        rotateSpeed = 3;
                        targetUnits = false;
                        bullet = new HealCone() {{
                            healUnit = false;
                            healColor = Pal.accent;
                            lifetime = 180;
                            healPercent = 1.5f;
                            healAmount = 80;
                            findAngle = 30f;
                            findRange = 90;
                        }};
                        reload = 120;
                        continuous = true;
                        recoil = 0;
                    }});

            drawBuildBeam = false;

            weapons.add(new BuildWeapon("build-weapon") {{
                rotate = true;
                rotateSpeed = 7f;
                x = 14 / 4f;
                y = 15 / 4f;
                layerOffset = -0.001f;
                shootY = 3f;
            }});

            immunities.addAll(WHStatusEffects.rust, WHStatusEffects.acidRain);
        }};

        restore = new WHUnitType("restore") {{
            constructor = PayloadUnit::create;
            coreUnitDock = true;
            controller = u -> new BuilderAI(true, coreFleeRange);
            isEnemy = false;
            envDisabled = 0;

            range = 65f;
            faceTarget = true;
            targetPriority = -2;
            lowAltitude = false;
            mineWalls = true;
            mineFloor = true;
            mineHardnessScaling = false;
            flying = true;
            buildBeamOffset = mineBeamOffset = 36 / 4f;
            mineSpeed = 9f;
            mineTier = 4;
            buildSpeed = 2.2f;
            drag = 0.08f;
            speed = 7.5f;
            rotateSpeed = 8f;
            accel = 0.08f;
            itemCapacity = 110;
            health = 800f;
            armor = 5f;
            hitSize = 12f;
            payloadCapacity = 2f * 2f * tilesize * tilesize;
            pickupUnits = false;
            vulnerableWithPayloads = true;

            fogRadius = 0f;
            targetable = false;
            hittable = false;

            engineOffset = 48 / 4f;
            engineSize = 3.4f;
            trailLength = 10;

            setEnginesMirror(
                    new UnitEngine(37 / 4f, -40 / 4f, 2, 0)
            );

            /* engines.addAll(new WHUnitEngine(0,-48/4f,5f,20f,2f));*/
            AncientEngine.addEngine(this, 37 / 4f, -40 / 4f, 0, 2.5f, true);


            weapons.add(new HealConeWeapon(name(name + "-weapon")) {{
                x = 38 / 4f;
                y = 0;
                shootY = 0;
                shootCone = 30f;
                rotate = true;
                rotateSpeed = 3;
                targetUnits = false;
                bullet = new HealCone() {{
                    healUnit = false;
                    healColor = Pal.accent;
                    lifetime = 180;
                    healPercent = 3f;
                    healAmount = 120;
                    findAngle = 40f;
                    findRange = 100;
                }};
                reload = 80;
                continuous = true;
                mirror = true;
                recoil = 0;
            }});

            immunities.addAll(WHStatusEffects.rust, WHStatusEffects.acidRain);
        }};

        airS6 = new UnitType("air-s6") {
            {
                constructor = UnitTypes.eclipse.constructor;
                health = 68000;
                armor = 33;
                speed = 0.75f;
                drag = 0.05f;
                accel = 0.04f;
                flying = true;
                hitSize = 75;
                lowAltitude = true;
                rotateSpeed = 0.78f;
                engineOffset = 200 / 4f;
                engineSize = 16;
                outlineColor = WHPal.OutlineS;

                Color fcolor = Pal.lightFlame.cpy().lerp(Pal.darkFlame, 0.4f);
                BulletType missileBullet = new CritMissileBulletType() {{
                    critChance = 0.1f;
                    critMultiplier = 3f;
                    drawTeamColor = true;

                    sprite = "missile";
                    flameLength = 18;
                    speed = 5;
                    lifetime = 300 / speed;
                    damage = 100;
                    splashDamage = damage / 2;
                    splashDamageRadius = 45f;
                    shootEffect = Fx.shootBig;
                    smokeEffect = Fx.shootBigSmoke;

                    lightningColor = trailColor = backColor = fcolor;
                    width = 15;
                    height = 25;
                    lengthOffset = height / 4;
                    trailEffect = Fx.ballfire;
                    trailChance = 0.4f;
                    trailLength = 5;
                    trailWidth = 2.5f;
                    lightningLength = 10;
                    lightning = 1;
                    lightningLengthRand = 8;
                    lightningDamage = 20;
                    homingPower = 0.08f;
                    homingDelay = 20;
                    homingRange = 64;
                    followAimSpeed = 2;

                    incendChance = 0.2f;
                    incendSpread = 12;
                    status = StatusEffects.melting;
                    statusDuration = 30;
                    hitEffect = new MultiEffect(
                            WHFx.hitSpark(30, hitColor, 5, splashDamageRadius, 1, 5),
                            new WHEffect(35f, e -> {
                                color(Pal.lightFlame, Pal.darkFlame, e.fin());

                                rand.setSeed(e.id);
                                randLenVectors(e.id, e.particles(e.id, 15), e.fin(Interp.pow5Out) * splashDamageRadius * 0.7f, e.fin() * splashDamageRadius * 0.3f, (x, y) -> {
                                    Fill.circle(e.x + x, e.y + y, 0.2f + e.fout() * 2.5f * Mathf.curve(e.fin(), 0, 0.2f));
                                });
                            }));
                }};

                Weapon missileWeapon = new Weapon(name("air-s6-missile-weapon")) {{
                    layerOffset = -0.01f;
                    reload = 80;
                    inaccuracy = 6;
                    shoot = new ShootMulti(
                            new ShootAlternate() {{
                                barrels = 3;
                                spread = 7 / 4f;
                                shots = 3;
                                shotDelay = 3;
                            }},
                            new ShootHelix(12, 0.5f)
                    );
                    shootY = 31 / 4f;
                    rotate = true;
                    rotateSpeed = 1.3f;
                    recoil = 2;
                    shake = 1;
                    shootSound = shootMissile;
                    bullet = missileBullet;
                }};

                Weapon weapon2 = new Weapon(name("air-s6-laser-weapon")) {
                    {
                        shootY = 35 / 4f;
                        parentizeEffects = true;
                        continuous = true;
                        alternate = false;
                        reload = 150;
                        mirror = true;
                        shootSound = shootSap;
                        rotate = true;
                        rotateSpeed = 0.5f;
                        rotationLimit = 30f;
                        recoil = 0;
                        range = 320;

                        bullet = new PointLaserBeamBulletType(75) {{
                            lifetime = 140;
                            length = 240;
                            blockArmorMultiplier = armorMultiplier = 0.5f;
                            Color c = hitColor = fcolor;
                            colors = new Color[]{c.cpy(), c.cpy().a(0.2f), c.cpy().a(0.45f), c.cpy().a(0.8f), Color.white};
                            splashDamage = damage;
                            splashDamageRadius = 35;
                            damageInterval = 6;
                            fadeTime = 24f;
                            extensionSpeed = 1.3f;
                            beamEffect = new Effect(25f, e -> {
                                color(Pal.lightFlame, Pal.darkFlame, e.fin());

                                randLenVectors(e.id, 2, 2f + e.fin() * splashDamageRadius, (x, y) -> {
                                    Fill.circle(e.x + x, e.y + y, 0.2f + e.fout() * 2.5f);
                                });
                            });
                            hitEffect = WHFx.hitSpark(30, hitColor, 4, splashDamageRadius, 1, 7f);
                        }};
                    }
                };

                Weapon weapon3 = new Weapon(name("air-s6-weapon3")) {{
                    layerOffset = 0.001f;
                    rotate = true;
                    rotateSpeed = 2f;
                    shootY = 40 / 4f;
                    reload = 55;
                    alternate = false;
                    recoil = 2f;
                    shake = 2f;
                    ejectEffect = Fx.casing3;
                    shootSound = explosionMissile;
                    inaccuracy = 4f;

                    shoot = new ShootAlternate() {{
                        shots = 2;
                        shotDelay = 8;
                        spread = 8 / 4f;
                    }};

                    bullet = new CritBulletType(9f, 100) {
                        {
                            critChance = 0.1f;
                            critMultiplier = 2f;
                            hitColor = trailColor = backColor = fcolor;
                            width = 14f;
                            height = 28f;
                            lifetime = 330 / speed;
                            splashDamage = damage / 2;
                            splashDamageRadius = 50;
                            shootEffect = Fx.shootBig;
                            lightning = 2;
                            lightningLength = 13;
                            lightningColor = hitColor;
                            lightningDamage = 30;
                            pierceCap = 2;
                            bouncing = true;
                            trailEffect = Fx.ballfire;
                            trailChance = 0.8f;
                            incendChance = 0.2f;
                            incendSpread = 12;
                            hitEffect = despawnEffect = new MultiEffect(
                                    WHFx.generalExplosion(20, hitColor, splashDamageRadius / 2, 5, false)
                            );

                            fragBullets = 3;
                            fragBullet = new FireBulletType(4, 75) {{
                                lifetime = 25f;
                            }};
                        }

                        @Override
                        public void despawned(Bullet b) {
                            super.despawned(b);
                            Puddles.deposit(world.tileWorld(b.x, b.y), Liquids.slag, 6);
                        }
                    };
                }};

                weapons.addAll(
                        /*new Weapon(name("air-s6-missile-weapon1")) {{
                            reload = 40;
                            x = 72 / 4f;
                            y = 62 / 4f;
                            shoot = new ShootSpread(3, 3) {{
                                shotDelay = 7f;
                            }};
                            shootY = 29 / 4f;
                            rotate = true;
                            rotateSpeed = 1.3f;
                            recoil = 2;
                            shootSound = shootFuse;
                            bullet = new ShrapnelBulletType() {{
                                length = 270;
                                damage = 80;
                                pierceCap = 4;
                                absorbable = true;
                                toColor = Pal.bulletYellowBack;
                                shootEffect = smokeEffect = WHFx.hitSpark(30, Pal.bulletYellowBack, 5, 25, 1.5f, 8);
                                serrations = 3;
                            }};
                        }},*/

                        copyAndMove(missileWeapon, -200 / 4f, 10 / 4f),
                        copyAndMove(weapon2, -184 / 4f, -24 / 4f),
                        copyAndMove(weapon3, 104 / 4f, 20 / 4f),
                        copyAndMove(weapon3, 72 / 4f, 115 / 4f),


                        new Weapon(name(name + "missile2")) {{
                            reload = 180;
                            x = 112 / 4f;
                            y = 56 / 4f;
                            shoot = new ShootAlternate() {{
                                shots = 4;
                                shotDelay = 15;
                            }};
                            shootY = shootX = 0;
                            rotate = false;
                            shake = 1;
                            shootSound = shootSmite;
                            bullet = new CritMissileBulletType() {{
                                hitColor = lightningColor = trailColor = backColor = Pal.slagOrange.cpy().lerp(Pal.bulletYellowBack, 0.5f);

                                critChance = 0.1f;
                                critMultiplier = 4f;
                                sprite = name("large-missile");
                                flameLength = 20;
                                speed = 2;
                                lifetime = 79.21f;
                                drag = -0.021f;
                                width = 40;
                                height = 80;
                                drawTeamColor = true;
                                damage = 150;
                                splashDamage = damage;
                                splashDamageRadius = 60;
                                buildingDamageMultiplier = 1.3f;
                                shootEffect = new MultiEffect(
                                        Fx.shootBig,
                                        WHFx.hitCircle(30, Pal.lighterOrange, Color.lightGray, 10, 30, 5),
                                        WHFx.shootLine(8, 20)
                                );
                                smokeEffect = Fx.shootBigSmoke;

                                hitEffect = despawnEffect = new MultiEffect(
                                        WHFx.instRotation(60, hitColor, splashDamageRadius * 0.7f, 90, false),
                                        /*WHFx.generalExplosion(60, Pal.lighterOrange, splashDamageRadius + 10, 15, true),*/
                                        WHFx.trailHitSpark(100, hitColor, 10, splashDamageRadius + 10, 1.5f, 12),
                                        WHFx.circleOut(hitColor, splashDamageRadius * 0.7f)
                                );

                                trailLength = 10;
                                trailWidth = 2.5f;
                                weaveScale = 12f;
                                weaveMag = 0.2f;
                                homingPower = 0.08f;
                                homingDelay = 15;
                                homingRange = 100;
                                followAimSpeed = 2;
                            }};
                        }},

                        new Weapon(name("air-s6-weapon2")) {{
                            layerOffset = 0.01f;
                            reload = 90f;
                            cooldownTime = 90f;
                            x = -103 / 4f;
                            y = -72 / 4f;
                            rotateSpeed = 1.4f;
                            rotate = true;
                            shootY = 45 / 4f;
                            shake = 3f;
                            recoil = 5;
                            shootSound = Sounds.shootOmura;

                            ejectEffect = Fx.none;

                            bullet = new RailBulletType() {
                                {
                                    shootEffect = Fx.railShoot;
                                    length = 370;
                                    pointEffectSpace = 60f;
                                    hitEffect = pierceEffect =
                                            new Effect(25f, 200f, e -> {
                                                color(Pal.lightFlame, Pal.darkFlame, e.fin());

                                                for (int i : Mathf.signs) {
                                                    Drawf.tri(e.x, e.y, 10f * e.fout(), 60f, e.rotation + 140f * i);
                                                }
                                            });
                                    pointEffect = new Effect(35f, e -> {
                                        color(Pal.lightFlame, Pal.darkFlame, e.fin());

                                        for (int i : Mathf.signs) {
                                            Drawf.tri(e.x, e.y, 15f * e.fout(), 35, e.rotation + 90 + 90f * i);
                                        }

                                        Drawf.light(e.x, e.y, 60f * e.fout(), Pal.darkFlame, 0.5f);
                                    });

                                    status = WHStatusEffects.armorFracture;
                                    statusDuration = 60 * 6f;

                                    endEffect = WHFx.generalExplosion(20, Pal.bulletYellowBack, 40, 5, false);
                                    smokeEffect = Fx.shootBig2;
                                    damage = 450;
                                    pierceDamageFactor = 0.25f;
                                }

                                @Override
                                public void init(Bullet b) {
                                    super.init(b);
                                    float resultLen = b.fdata;
                                    float width = 15, rot = b.rotation();
                                    float rectWidth = Math.max(width * 2, 1f);

                                    Tmp.v4.trns(rot, -15);
                                    Tmp.v5.trns(rot, resultLen * 0.5f + width / 2);
                                    MainRenderer.addShockRect(
                                            b.x + Tmp.v4.x + Tmp.v5.x, b.y + Tmp.v4.y + Tmp.v5.y,
                                            resultLen, rectWidth, rot, pointEffect.lifetime * 1.5f, 1);
                                }
                            };
                        }});
            }
        };

        airSGreen6 = new UnitType("air-g-s6") {
            {
                constructor = UnitTypes.oct.constructor;
                health = 60000;
                armor = 20;
                speed = 0.45f;
                drag = 0.05f;
                accel = 0.04f;
                flying = true;
                hitSize = 80;
                lowAltitude = true;
                rotateSpeed = 0.78f;
                engineOffset = 180 / 4f;
                engineSize = 16;
                outlineColor = WHPal.OutlineS;

                range = 270;
                setEnginesMirror(
                        new UnitEngine(-64 / 4f, -160 / 4f, 14, 225)
                );
                float r = 180;
                abilities.addAll(
                        new ShockAbility() {{
                            range = r;
                            reload = 300;
                            bulletDamage = 1000;
                            falloffCount = 10;
                            waveColor = Pal.heal;
                            waveEffect = WHFx.circleOut(120, waveColor, range);
                        }},
                        new RepairBomb(800, 240, r) {{
                            y = 122 / 2f / 4f;
                            effectRadius = 10;
                            healPercent = 6;
                            triLength = 40;
                            triWidth = 14f;
                            deathBullet = new BasicBulletType() {{
                                hitColor = Pal.heal;
                                instantDisappear = true;
                                damage = splashDamage = 600;
                                splashDamageRadius = 130;
                                hitEffect = despawnEffect = new MultiEffect(
                                        WHFx.instBombSize(hitColor, 4, splashDamageRadius + 20),
                                        WHFx.hitCircle(180, hitColor, Color.lightGray, 15, splashDamageRadius, 16),
                                        WHFx.generalExplosion(180, hitColor, splashDamageRadius, 10, true),
                                        WHFx.circleOut(90, hitColor, splashDamageRadius)
                                );
                            }};
                        }}
                );
                abilities.add(new ContinueEnergyFieldAbility(85, 80, 240, r + 56, 12, 9) {{
                    y = 122 / 2f / 4f;
                    effectRadius = 10;
                    sectors = 6;
                    status = StatusEffects.none;
                    maxTargets = 3;
                    unitPierceCap = 4;
                    buildPierceCap = 3;
                    healPercent = 0.7f;
                    sameTypeHealMult = 0.6f;
                }});
                Weapon mechaSGreen6D = new LaserPointDefenseWeapon(name("heal-weapon-mount")) {{
                    x = 126 / 4f;
                    y = -18 / 4f;
                    mirror = true;
                    rotate = true;
                    rotateSpeed = 5;
                    shootY = 23 / 4f;
                    damage = 380 / 60f;
                    laserWidth = 1.5f;
                    color = Pal.heal;
                    useTeamColor = false;

                    bullet = new BulletType() {{
                        damage = 250 / 10f;
                        maxRange = 220;
                        collidesGround = false;
                    }};
                }};

                weapons.addAll(
                        new HealConeWeapon(name("heal-projection-weapon")) {{
                            x = 112 / 4f;
                            y = 65 / 4f;
                            shootY = 8;
                            mirror = true;
                            bullet = new HealCone() {{
                                lifetime = 240;
                                healPercent = 2;
                            }};
                            reload = 300;
                            rotate = true;
                            rotateSpeed = 2;
                            alternate = false;
                            continuous = true;
                            recoil = 0;
                        }},
                        copyAndMove(mechaSGreen6D, 144 / 4f, 0f)
                );

                weapons.add(new HealWeapon(name("heal-missile-large")) {{
                                reload = 60;
                                x = 137 / 4f;
                                y = -73 / 4f;

                                shootY = 32 / 4f;
                    shoot = new ShootAlternate() {{
                                    shots = 3;
                                    barrels = 3;
                                    spread = 18 / 4f;
                                    shotDelay = 10;
                                }};

                                shadow = 5f;

                                rotateSpeed = 1f;
                                rotate = true;
                                inaccuracy = 1f;
                                velocityRnd = 0.1f;
                                shootSound = shootMissile;

                                ejectEffect = Fx.none;
                    bullet = new FlakBulletType(5, 90) {{
                                    sprite = "missile-large";
                                    //for targeting
                                    collidesGround = collidesAir = true;
                                    explodeRange = 40f;
                                    width = height = 12f;
                                    shrinkY = 0f;
                                    drag = 0.003f;
                                    homingRange = 60f;
                                    keepVelocity = false;
                                    lightRadius = 60f;
                                    lightOpacity = 0.7f;
                                    lightColor = Pal.heal;

                                    healAmount = 200;
                                    healPercent = 0.5f;

                                    splashDamageRadius = 64;
                                    splashDamage = 50;

                                    lifetime = 68.49f;
                                    backColor = Pal.heal;
                                    frontColor = Color.white;

                                    hitEffect = despawnEffect =
                                            new MultiEffect(
                                                    WHFx.generalExplosion(60, Pal.heal, splashDamageRadius * 0.7f, 10, false),
                                                    WHFx.hitSpark(60, Pal.heal, 20, splashDamageRadius, 1.5f, 8)
                                            );
                                    weaveScale = 15f;
                                    weaveMag = 0.5f;

                                    trailColor = Pal.heal;
                                    trailWidth = 4.5f;
                                    trailLength = 29;

                                    fragBullets = 7;
                                    fragVelocityMin = 0.3f;

                        fragBullet = new MissileBulletType(3.9f, 30) {{
                                        homingPower = 0.2f;
                                        weaveMag = 4;
                                        weaveScale = 4;
                                        lifetime = 60f;
                                        keepVelocity = false;
                                        shootEffect = Fx.shootHeal;
                                        smokeEffect = Fx.hitLaser;
                                        splashDamage = damage;
                                        splashDamageRadius = 24;
                                        frontColor = Color.white;
                                        hitSound = Sounds.none;

                                        lightColor = Pal.heal;
                                        lightRadius = 40f;
                                        lightOpacity = 0.7f;

                                        trailColor = Pal.heal;
                                        trailWidth = 2.5f;
                                        trailLength = 20;
                                        trailChance = -1f;

                                        healPercent = 0.3f;
                                        healAmount = 50;

                                        collidesTeam = true;
                                        backColor = Pal.heal;

                                        homingDelay = 15;
                                        homingRange = 60f;
                                        followAimSpeed = 1.2f;
                                        hitEffect = despawnEffect = WHFx.generalExplosion(45, Pal.heal, 25, 3, false);
                                    }};
                                }};
                            }}
                );

            }
        };

        mechaS6 = new UnitType("mech-s6") {
            {
                constructor = MechUnit::create;
                hitSize = 48;
                canDrown = false;
                armor = 26;
                speed = 0.7f;
                rotateSpeed = 1.44f;
                baseRotateSpeed = 1.3f;
                health = 65000;
                mechSideSway = 0.5f;
                mechFrontSway = 2f;
                outlineColor = WHPal.OutlineS;
                range = 360 - 8;
                immunities.addAll(StatusEffects.disarmed, StatusEffects.unmoving);
                weapons.add(
                        new ShotBulletWeapon(name("mech-s6-weapon1")) {
                            {
                                reload = 55;
                                shake = 3;
                                recoil = 8;
                                x = 139 / 4f;
                                y = -20 / 4f;
                                shootY = 132 / 4f;
                                xRand = 0.1f;
                                rotate = false;
                                layerOffset = -0.00001f;
                                inaccuracy = 0.5f;
                                velocityRnd = 0.1f;
                                shootSound = Sounds.shootReign;
                                ejectEffect = Fx.casing4;
                                shootCone = 15;
                                shoot.shots = 4;
                                shoot.shotDelay = 8;
                                cooldownTime = 20f;
                                recoilTime = 60f;

                                parts.addAll(
                                        new BarrelPart("-barrel") {
                                            {
                                                x = 29 / 4f;
                                                y = 1 / 4f;
                                                intervalWidth = 14 / 4f;
                                                reloadProgress = heatProgress = progress = PartProgress.heat;
                                            }
                                        }
                                );

                                bullet = new BasicBulletType(12f, 80) {{
                                    pierce = true;
                                    pierceCap = 4;
                                    width = 17;
                                    height = width * 4;
                                    lifetime = 360 / speed;
                                    shootEffect = Fx.shootBig;
                                    fragVelocityMin = 0.4f;
                                    armorMultiplier = blockArmorMultiplier = 0.7f;

                                    hitColor = trailColor = backColor = Pal.bulletYellowBack;
                                    splashDamage = damage / 2f;
                                    splashDamageRadius = 40;

                                    despawnEffect = WHFx.generalExplosion(30, hitColor, splashDamageRadius, 3, false);
                                    hitEffect = WHFx.hitSparkAng(30, Pal.bulletYellowBack, hitColor, 5, splashDamageRadius,
                                            10, 1, 10);

                                    fragBullets = 5;
                                    fragLifeMin = 0f;
                                    fragRandomSpread = 30f;
                                    despawnSound = Sounds.explosion;

                                    fragBullet = new BasicBulletType(10f, 60) {{
                                        width = 10f;
                                        height = 10f;
                                        pierce = true;
                                        pierceBuilding = true;
                                        pierceCap = 2;
                                        armorMultiplier = blockArmorMultiplier = 0.7f;

                                        lifetime = 20f;
                                        hitEffect = Fx.flakExplosion;
                                        splashDamage = 35;
                                        splashDamageRadius = 10f;
                                    }};
                                }};

                                BulletType b2 = new CritBulletType(12f, 200, name("pierce")) {{
                                    width = 18;
                                    height = width * 4;
                                    lifetime = 360 / speed;
                                    shootEffect = Fx.shootBig;
                                    fragVelocityMin = 0.4f;
                                    armorMultiplier = blockArmorMultiplier = 0.8f;

                                    hitColor = trailColor = backColor = Pal.bulletYellowBack.cpy().lerp(Pal.slagOrange, 0.3f);
                                    trailLength = 10;
                                    trailWidth = width / 4f;

                                    trailEffect = Fx.disperseTrail;
                                    trailRotation = true;
                                    trailChance = 0.8f;

                                    splashDamage = damage;
                                    splashDamageRadius = 60;

                                    despawnEffect = new MultiEffect(
                                            WHFx.square(30, hitColor, 5, splashDamageRadius, 5),
                                            WHFx.trailHitSpark(30, hitColor, 12, splashDamageRadius, 1.4f, 10),
                                            WHFx.generalExplosion(30, hitColor, splashDamageRadius, 3, false));
                                    hitEffect = WHFx.hitSparkAng(30, Pal.bulletYellowBack, hitColor, 5, splashDamageRadius,
                                            10, 1, 10);


                                    despawnSound = Sounds.explosion;
                                }};

                                BulletType b3 = new CritBulletType(12, 220) {{
                                    critMultiplier = 2;
                                    critChance = 0.2f;
                                    layer = Layer.effect - 0.0001f;
                                    parts.addAll(
                                            new FlarePart() {{
                                                progress = PartProgress.life;
                                                radius = 0f;
                                                radiusTo = 40f;
                                                stroke = 5f;
                                                rotation = 45f;
                                                spinSpeed = 1;
                                                color1 = Pal.bulletYellowBack.cpy().lerp(Pal.slagOrange, 0.3f);
                                                ;
                                                followRotation = true;
                                            }}
                                    );
                                    splashDamage = damage * 0.7f;
                                    splashDamageRadius = 65;
                                    pierce = true;
                                    pierceCap = 5;
                                    pierceBuilding = true;
                                    fragOnHit = false;
                                    lifetime = 360 / speed;
                                    hitSound = Sounds.explosion;
                                    shootEffect = new MultiEffect(Fx.shootBig2, WHFx.shoot3DWave(60, hitColor, 60, 3));
                                    smokeEffect = new MultiEffect(Fx.shootBigSmoke2, explosionSmokeEffect(60, Pal.bulletYellowBack, 30, 5, 5));
                                    hitColor = trailColor = backColor = Pal.bulletYellowBack.cpy().lerp(Pal.slagOrange, 0.3f);
                                    ;
                                    width = 20;
                                    height = width * 3;
                                    trailLength = 8;
                                    trailWidth = 14 / 4f;

                                    trailEffect = WHFx.hitPoly(30, hitColor, hitColor, 3, 20, 4, 3, 45);
                                    trailChance = 0.5f;
                                    trailInterval = 2;


                                    hitEffect = new MultiEffect(
                                            WHFx.hitSpark(60, hitColor, 15, splashDamageRadius * 1.5f, 1.4f, 8));
                                    despawnEffect = new MultiEffect(
                                            WHFx.trailHitSpark(45, hitColor, 10, splashDamageRadius * 1.25f, 1.4f, 12),
                                            WHFx.generalExplosion(60, hitColor, splashDamageRadius, 12, true),
                                            WHFx.instRotation(60, hitColor, splashDamageRadius + 10, 45, true));

                                    fragRandomSpread = 120;
                                    fragBullets = 5;
                                    fragVelocityMin = 0.2f;
                                    fragVelocityMax = 1.1f;
                                    fragBullet = new BasicBulletType(2, 100) {
                                        {
                                            hittable = false;
                                            drag = 0.01f;
                                            pierceCap = 2;
                                            pierceBuilding = true;
                                            lifetime = 45;
                                            splashDamage = damage;
                                            splashDamageRadius = 40;
                                            hitColor = trailColor = backColor = Pal.bulletYellowBack;
                                            hitEffect = despawnEffect = new MultiEffect(
                                                    WHFx.generalExplosion(20, hitColor, splashDamageRadius, 2, false),
                                                    WHFx.square(20, hitColor, 4, splashDamageRadius, 4),
                                                    WHFx.lineCircleOut(25, hitColor, splashDamageRadius / 2, 2)
                                            );
                                        }
                                    };
                                }};
                                shotBullet(2, b2);
                                shotBullet(shoot.shots - 1, b3);
                            }
                        },
                        new Weapon(name("mech-s6-weapon2")) {{
                            top = true;
                            layerOffset = 0.0001f;
                            x = 96 / 4f;
                            y = 13 / 4f;
                            shootY = 39 / 4f;
                            reload = 45;
                            recoil = 2f;
                            shake = 1f;
                            rotate = true;
                            rotateSpeed = 1f;
                            cooldownTime = 60;
                            range = 300;
                            shoot.shots = 3;
                            shoot.shotDelay = 5;

                            shootSound = shootArc;

                            bullet = new ChainLightingBulletType(110) {
                                {
                                    maxHit = 2;
                                    chainRange = 100;

                                    length = 300;
                                    hitColor = lightColor = lightningColor = WHPal.ShootOrange;
                                    shootEffect = WHFx.square(30, hitColor, 4, 30, 4);
                                    hitEffect = WHFx.lightningHitSmall;
                                }
                            };
                        }});

                weapons.add(new Weapon(name("mech-s6-weapon3")) {{
                    y = -35 / 4f;
                    x = 96 / 4f;
                    reload = 60f;
                    shootY = 28 / 4f;
                    rotateSpeed = 2f;
                    layerOffset = 0.02f;
                    shoot = new ShootMulti(
                            new ShootAlternate() {{
                                shots = 3;
                                shotDelay = 6;
                                barrels = 3;
                                spread = 18 / 4f;
                            }},
                            new ShootHelix() {{
                                scl = 15;
                                mag = 1f;
                                shots = 1;
                                shotDelay = 6;
                            }}
                    );


                    bullet = new CritMissileBulletType() {{
                        Color c = hitColor = lightningColor = trailColor = backColor = Pal.slagOrange.cpy().lerp(Pal.bulletYellowBack, 0.5f);
                        colors = new Color[]{c.cpy().a(0.55f), c.cpy().a(0.7f), c.cpy(), Color.white};

                        critChance = 0.1f;
                        critMultiplier = 4f;
                        sprite = "missile";
                        flameLength = 5;
                        speed = 6;
                        lifetime = 360 / speed;
                        width = 10;
                        height = 15;
                        lengthOffset = width * 2 / 4f;
                        drawTeamColor = false;
                        damage = 70;
                        splashDamage = damage;
                        splashDamageRadius = 50;
                        shootEffect = new MultiEffect(
                                Fx.shootBig,
                                WHFx.shootLine(8, 20)
                        );
                        smokeEffect = Fx.shootBigSmoke;

                        hitEffect = Fx.blastExplosion;
                        despawnEffect = Fx.blastExplosion;

                        status = StatusEffects.burning;
                        statusDuration = 60f;

                        incendChance = 0.2f;
                        incendSpread = splashDamageRadius / 3;
                        incendAmount = 2;

                        trailLength = 5;
                        trailWidth = 1f;
                        weaveScale = 12f;
                        weaveMag = 0.2f;
                        homingPower = 0.08f;
                        homingDelay = 15;
                        followAimSpeed = 1;
                    }};

                    shootSound = Sounds.shootMissile;
                    rotate = true;
                    shadow = 6f;
                }});
               /* weapons.add(new Weapon(name("projection-weapon")) {
                    {
                        x = 92 / 4f;
                        y = -32 / 4f;
                        reload = 60f;
                        rotate = true;
                        rotateSpeed = 1f;
                        autoTarget = continuous = true;
                        controllable = false;
                        shootY = 4;
                        alternate = false;
                        shootCone = 15f;
                        shootSound = loopPulse;
                        bullet = new MoveSuppressionBullet(20, 200, 0.9f) {{
                            lifetime = 240f;
                            maxRange = findRange;
                            color = Pal.slagOrange.cpy().lerp(Color.white, 0.2f);
                        }};
                    }

                    @Override
                    protected Teamc findTarget(Unit unit, float x, float y, float range, boolean air, boolean ground) {
                        return Units.closestEnemy(unit.team, x, y, range + Math.abs(shootY), u -> u.checkTarget(true, true));
                    }
                });*/
            }
        };


        mechaSGreen6 = new UnitType("mech-g-s6") {
            {
                constructor = LegsUnit::create;
                speed = 0.45f;
                rotateSpeed = 0.8f;
                hitSize = 50f;
                health = 58000;
                range = 500;
                fogRadius = range * 0.5f;
                faceTarget = true;
                armor = 20;

                legCount = 4;
                legSpeed = 0.6f;
                lockLegBase = legContinuousMove = true;
                rippleScale = 6.8f;
                legGroupSize = 2;
                legPairOffset = 1;
                legLength = 22f;
                legBaseOffset = 8f;
                legMoveSpace = 1f;
                legForwardScl = 0.58f;
                allowLegStep = hovering = true;
                shadowElevation = 0.3f;
                groundLayer = Layer.legUnit + 0.01f;

                outlineColor = WHPal.OutlineS;
                abilities.add(new PcShieldArcAbility() {{
                    pushUnits = true;
                    radius = 90;
                    angle = 120;
                    width = 12;
                    cooldown = 60 * 25;
                    max = 3000;
                    regen = 300 / 60f;
                    chanceDeflect = 0.2f;
                    y = 3;
                }});

                weapons.add(new Weapon("mech-g-s6-laser") {{
                    reload = 360;
                    mirror = false;
                    x = 0;
                    y = 0;
                    shootY = 77 / 4f;
                    parentizeEffects = true;

                    shootSound = shootCorvus;
                    chargeSound = chargeCorvus;
                    soundPitchMin = 0.75f;
                    soundPitchMax = 0.9f;
                    recoilTime = 285;
                    cooldownTime = 105;
                    continuous = true;
                    recoil = 0;
                    shake = 1f;
                    parts.addAll(
                            new ShapePart() {{
                                progress = PartProgress.recoil;
                                color = Color.white;
                                circle = true;
                                radius = 5f;
                                radiusTo = 0f;
                                layer = 114;
                                y = shootY;
                            }},
                            new ShapePart() {{
                                progress = PartProgress.recoil;
                                color = Pal.heal;
                                circle = true;
                                radius = 8;
                                radiusTo = 0;
                                layer = Layer.effect;
                                y = shootY;
                            }});

                    shootStatus = StatusEffects.unmoving;
                    shootStatusDuration = 400;
                    shoot.firstShotDelay = 100;

                    bullet = new LaserBeamBulletType() {
                        {
                            damageInterval = 6;
                            damage = 1400 / (60f / damageInterval);
                            rotate = true;
                            triCap = tri = true;
                            width = 27f;
                            sideLength = 3;
                            sideWidth = 20;
                            sideAngle = 0;
                            rotateAngle = 8;
                            moveSpeed = 0.07f;
                            moveInterp = Interp.pow10Out;
                            collidesTeam = true;
                            healPercent = 0.7f;

                            lifetime = 300;
                            maxRange = 500;
                            length = 10;
                            extensionProportion = maxRange / length;

                            hitColor = Pal.heal;
                            chargeEffect = new MultiEffect(
                                    WHFx.genericChargeCircle(100, hitColor, 10, 120).followParent(true),
                                    WHFx.lineCircleIn(100, hitColor, 120, 3).followParent(true),
                                    WHFx.genericChargeCircle(80, hitColor, 10, 100).followParent(true).startDelay(20),
                                    WHFx.lineCircleIn(80, hitColor, 100, 3).followParent(true).startDelay(20),
                                    WHFx.genericChargeCircle(60, hitColor, 10, 100).followParent(true).startDelay(40),
                                    WHFx.lineCircleIn(60, hitColor, 100, 3).followParent(true).startDelay(40)
                            );

                            colors = new Color[]{Pal.heal.cpy().a(0.4f), Pal.heal.cpy().a(0.7f), Pal.heal, Color.white};
                            pierceCap = 5;
                            hitEffect = WHFx.hitCircle(60, hitColor, hitColor, 6, 25, 6);
                        }

                        @Override
                        public void update(Bullet b) {
                            super.update(b);
                            if (b.timer(2, 8)) {
                                WHFx.hitSpark(30, hitColor, 8, 80, 1.6f, 6)
                                        .at(b.x, b.y);
                            }
                        }
                    };
                }});

                Weapon mechaSGreen6D = new LaserPointDefenseWeapon(name("heal-weapon-mount")) {{
                    x = 126 / 4f;
                    y = -18 / 4f;
                    mirror = true;
                    rotate = true;
                    rotateSpeed = 5;
                    shootY = 23 / 4f;
                    damage = 350 / 60f;
                    laserWidth = 1.5f;
                    color = Pal.heal;
                    useTeamColor = false;

                    bullet = new BulletType() {{
                        damage = 250 / 10f;
                        maxRange = 220;
                        collidesGround = false;
                    }};
                }};


                Weapon mechaSGreen6B = new HealWeapon(name("heal-weapon-mount")) {{
                    shootSound = Sounds.shootLaser;
                    reload = 60;
                    x = 55 / 4f;
                    y = 53 / 4f;
                    rotate = true;
                    rotateSpeed = 1.5f;
                    shootY = 23 / 4f;
                    shoot = new ShootAlternate() {{
                        shots = 4;
                        shotDelay = 8;
                    }};
                    bullet = new BasicBulletType(5f, 50) {{
                        width = 8;
                        height = width * 2.2f;
                        trailLength = 8;
                        lifetime = 101.65f;
                        drag = 0.01f;

                        healPercent = 0.4f;
                        collidesTeam = true;
                        trailColor = hitColor = backColor = Pal.heal;
                        frontColor = Color.white;
                        shootEffect = new MultiEffect(
                                Fx.shootHeal,
                                WHFx.hitCircle(30, hitColor, hitColor, 4, 12, 5),
                                WHFx.lineCircleOut(20, hitColor, 18, 4)
                        );
                        despawnEffect = hitEffect = new MultiEffect(
                                WHFx.lineCircleOut(20, hitColor, 18, 2),
                                WHFx.hitCircle(20, hitColor, hitColor, 5, 18, 6)
                        );
                    }};
                }};

                weapons.addAll(
                        new HealConeWeapon(name("heal-projection-weapon")) {{
                            x = 80 / 4f;
                            y = -22 / 4f;
                            shootY = 8;
                            mirror = true;
                            bullet = new HealCone() {{
                                lifetime = 200;
                                healPercent = 1.8f;
                                healAmount = 900;
                            }};
                            reload = 300;
                            rotate = true;
                            rotateSpeed = 2;
                            alternate = false;
                            continuous = true;
                            cooldownTime = 150;
                            recoil = 0;
                        }},
                        copy(mechaSGreen6D),
                        copy(mechaSGreen6B)
                );
            }
        };

        meshSPurple6 = new UnitType("mech-p-s6") {
            {
                groundLayer = Layer.legUnit;
                constructor = LegsUnit::create;
                drag = 0.1f;
                speed = 0.42f;
                hitSize = 35.5f;
                health = 52000;
                outlineRadius = 5;
                rotateSpeed = 1.3f;
                legContinuousMove = true;
                legCount = 8;
                legMoveSpace = 0.76f;
                legPairOffset = 0.7f;
                legGroupSize = 2;
                legLength = 115f;
                legExtension = -8.25f;
                /*legBaseOffset = 0f;*/
                stepShake = 2.4f;
                legLengthScl = 1f;
                rippleScale = 2f;
                legSpeed = 0.2f;
                ammoCapacity = 1000;

                legSplashDamage = 80f;
                legSplashRange = 40f;
                hovering = true;
                armor = 17f;
                allowLegStep = true;
                shadowElevation = 0.95f;

                outlineColor = WHPal.OutlineS;

                BulletType sapLaser = new LaserBulletType() {
                    {
                        damage = 115f;
                        sideWidth = 0f;
                        sideLength = 0f;
                        lightningSpacing = 17f;
                        lightningDelay = 0.12f;
                        lightningDamage = 10f;
                        lightningLength = 4;
                        lightningLengthRand = 2;
                        lightningAngleRand = 15f;
                        width = 42f;
                        length = 140f;
                        hitColor = lightningColor = Pal.sapBullet;
                        shootEffect = WHFx.hitSpark(60, hitColor, 10, 30, 1.6f, 5);
                        colors = new Color[]{Pal.sapBulletBack.cpy().a(0.4f), Pal.sapBullet, Color.white};
                    }
                };

                weapons.add(new Weapon(name("sap-weapon-mount")) {{
                    reload = 20;
                    mirror = true;
                    rotate = true;
                    rotateSpeed = 2;
                    x = 100 / 4f;
                    y = 8 / 4f;
                    shootCone = 15;
                    shootY = 28 / 4f;
                    shoot = new ShootSpread() {{
                        spread = 5f;
                        shots = 3;
                        shotDelay = 5;
                    }};
                    shootSound = explosion;
                    recoil = 3;
                    shake = 1f;
                    bullet = new SapBulletType() {{
                        sapStrength = 1f;
                        length = 250;
                        damage = 60;
                        pierceArmor = true;
                        shootEffect = Fx.shootSmall;
                        hitColor = color = Color.valueOf("bf92f9");
                        despawnEffect = Fx.none;
                        width = 0.8f;
                        lifetime = 30f;
                        knockback = -1f;
                    }};
                }});
                weapons.add(new ChargePointLaserrWeapon(name("sap-weapon-laser")) {{
                    reload = 170f;
                    mirror = true;
                    alternate = false;
                    x = 63 / 4f;
                    y = -35 / 4f;
                    shootSound = shootSap;
                    shootY = 24 / 4f;
                    recoil = 2;
                    rotateSpeed = 2;
                    rotate = alwaysContinuous = continuous = true;
                    shake = 1f;
                    shoot.firstShotDelay = 30;
                    bullet = new ContinuousFlameBulletType() {
                        {
                            hitColor = Pal.sapBullet;
                            flareColor = hitColor;
                            damage = 700 / 10f;
                            damageInterval = 6;
                            length = 260;
                            hitEffect = WHFx.hitCircle(40, hitColor, hitColor, 8, 20, 6);
                            drawSize = 420f;
                            width = 3.4f;
                            shake = 1f;
                            pierceCap = 3;
                            pierceArmor = false;
                            colors = new Color[]{
                                    Pal.sapBulletBack.cpy().a(0.4f), Pal.sapBullet,
                                    Color.valueOf("91a4ff"),
                                    Pal.sapBulletBack.cpy().lerp(Color.white, 0.7f)};
                            despawnEffect = Fx.smokeCloud;
                            smokeEffect = Fx.none;
                            shootEffect = Fx.none;
                        }

                        @Override
                        public void hitEntity(Bullet b, Hitboxc entity, float health) {
                            super.hitEntity(b, entity, health);
                            if (entity instanceof Healthc h && b.owner instanceof Healthc owner) {
                                owner.heal(damage * 0.4f);
                            }
                        }

                        @Override
                        public void hitTile(Bullet b, Building build, float x, float y, float initialHealth, boolean direct) {
                            super.hitTile(b, build, x, y, initialHealth, direct);
                            if (b.owner instanceof Healthc owner) {
                                owner.heal(damage * 0.4f);
                            }
                        }
                    };
                }});

                weapons.add(new Weapon(name + "-cannon") {{
                    y = 0f;
                    x = 0f;
                    shootY = 64 / 4f;
                    mirror = false;
                    reload = 400;
                    shake = 10f;
                    shootSound = shootArtillery;
                    rotate = false;
                    float delay = shoot.firstShotDelay = 90;

                    bullet = new TrailFadeBulletType(5f, 300) {{

                        sprite = name("cross-star");
                        spin = 2;
                        trailColor = backColor = lightningColor = Pal.sapBullet.cpy().lerp(Color.white, 0.3f);
                        frontColor = Color.white;
                        hitColor = lightColor = Pal.sap;
                        lightOpacity = 0.6f;

                        chargeEffect = new MultiEffect(
                                WHFx.genericChargeCircle(delay, hitColor, 10, 120).followParent(true),
                                WHFx.trailCharge(delay, hitColor, 12, 2, 100, 2).followParent(true),
                                WHFx.trailCharge(delay, hitColor, 12, 1.5f, 70, 2).followParent(true)
                        );

                        parentizeEffects = true;
                        hitEffect = new MultiEffect(
                                Fx.sapExplosion,
                                WHFx.trailHitSpark(90, hitColor, 10, splashDamageRadius, 1.6f, 12),
                                WHFx.generalExplosion(60, hitColor, splashDamageRadius, 8, false));
                        knockback = 0.8f;
                        lifetime = 80f;
                        width = 55;
                        height = 55;
                        scaleLife = true;
                        ammoMultiplier = 4f;
                        scaledSplashDamage = true;
                        splashDamageRadius = 80f;
                        splashDamage = damage;
                        backColor = Pal.sapBulletBack;

                        lightning = 5;
                        lightningLength = 20;
                        lightningDamage = 50;
                        smokeEffect = Fx.shootBigSmoke2;
                        hitShake = 10f;
                        lightRadius = 40f;

                        status = StatusEffects.sapped;
                        statusDuration = 60f * 10;

                        despawnBlinkTrail = false;
                        tracers = 2;
                        tracerStroke = 2;
                        tracerSpacing = 8;
                        tracerRandX = 4;
                        tracerFadeOffset = 4;
                        tracerStrokeOffset = 9;
                        tracerUpdateSpacing = 0.8f;

                        trailLength = 18;
                        trailWidth = 3.5f;
                        trailSinScl = 4;
                        trailSinMag = 0.2f;

                        fragLifeMin = 1;
                        fragBullets = 6;

                        fragVelocityMin = fragVelocityMax = 1f;
                        fragRandomSpread = 0;
                        fragSpread = 360f / fragBullets;

                        fragBullet = new ArtilleryBulletType(1, 80) {{
                            hitEffect = Fx.sapExplosion;
                            knockback = 0.8f;
                            lifetime = 25;
                            width = height = 20f;
                            collidesGround = collidesAir/*=collidesTiles =collides*/ = true;
                            splashDamageRadius = 48;
                            splashDamage = 80;
                            backColor = Pal.sapBulletBack;
                            frontColor = lightningColor = Pal.sapBullet;
                            lightning = 2;
                            lightningDamage = 20f;
                            lightningLength = 10;
                            smokeEffect = Fx.shootBigSmoke2;
                            hitShake = 5f;
                            lightRadius = 30f;
                            lightColor = Pal.sap;
                            lightOpacity = 0.5f;

                            status = StatusEffects.sapped;
                            statusDuration = 60f * 10;

                            fragLifeMin = 1;
                            fragBullets = 1;
                            fragVelocityMin = fragVelocityMax = 1f;

                            fragOffsetMax = fragOffsetMin = 0;
                            fragRandomSpread = 0;

                            fragBullet = new ArtilleryBulletType(1, 60) {
                                {
                                    hitEffect = Fx.sapExplosion;
                                    knockback = 0.8f;
                                    lifetime = 25;
                                    width = height = 20f;
                                    collidesGround = collidesAir/*=collidesTiles =collides*/ = true;
                                    splashDamageRadius = 70f;
                                    splashDamage = 40;
                                    backColor = Pal.sapBulletBack;
                                    frontColor = lightningColor = Pal.sapBullet;
                                    lightning = 2;
                                    lightningLength = 5;
                                    smokeEffect = Fx.shootBigSmoke2;
                                    hitShake = 5f;
                                    lightRadius = 30f;
                                    lightColor = Pal.sap;
                                    lightOpacity = 0.5f;

                                    status = StatusEffects.sapped;
                                    statusDuration = 60f * 10;
                                }
                            };
                        }};
                    }};
                }});

            }
        };

        navyS6 = new UnitType("naval-s6") {

            {
                constructor = UnitTypes.omura.constructor;
                faceTarget = false;
                speed = 0.52f;
                rotateSpeed = 0.75f;
                hitSize = 80;
                trailLength = 160;
                waveTrailX = 25;
                waveTrailY = -46;
                trailScl = 5.4f;
                health = 68000;
                armor = 26;
                range = 400;

                immunities.addAll(StatusEffects.burning, StatusEffects.melting);

                outlineColor = WHPal.OutlineS;

                Weapon navyS6MissileLauncher = new Weapon(name("air-s6-missile-mount")) {{
                    reload = 180;
                    shootY = 32 / 4f;
                    mirror = false;

                    shoot = new ShootMulti(
                            new ShootAlternate() {{
                                barrels = 3;
                                spread = 18 / 4f;
                                shots = 2;
                                shotDelay = 30;
                            }},
                            new ShootSpread(3, 30));

                    shootSound = shootMissile;
                    rotate = true;
                    rotateSpeed = 1;
                    inaccuracy = 2;
                    xRand = 0.4f;
                    bullet = new CritMissileBulletType() {{
                        hitColor = lightningColor = trailColor = backColor = Pal.slagOrange.cpy().lerp(Pal.bulletYellowBack.cpy(), 0.5f);

                        Color c = hitColor.cpy();
                        colors = new Color[]{c.a(0.55f), c.a(0.7f), c.a(0.8f), c, Color.white};

                        sprite = name("large-missile");
                        flameLength = 20;
                        flameWidth = 1.8f;
                        speed = 8;
                        lifetime = 420 / speed;
                        width = 30;
                        height = 60;
                        damage = 70;
                        splashDamage = 90;
                        splashDamageRadius = 56;
                        shootEffect = new MultiEffect(
                                Fx.shootBig,
                                WHFx.hitCircle(30, Pal.lighterOrange, Color.lightGray, 10, 30, 5),
                                WHFx.shootLine(8, 20)
                        );
                        smokeEffect = Fx.shootBigSmoke;

                        hitEffect = despawnEffect = new MultiEffect(
                                WHFx.generalExplosion(60, Pal.lighterOrange, splashDamageRadius + 10, 15, false),
                                WHFx.trailHitSpark(100, hitColor, 10, splashDamageRadius + 10, 1.5f, 12),
                                WHFx.circleOut(hitColor, splashDamageRadius * 0.7f)
                        );

                        trailLength = 10;
                        trailWidth = 2.5f;
                        weaveScale = 12f;
                        weaveMag = 0.2f;
                        homingPower = 0.08f;
                        homingDelay = 25;
                        homingRange = 80;
                        followAimSpeed = 1.4f;

                        fragBullets = 3;
                        fragVelocityMin = 0.5f;
                        fragVelocityMax = 1.5f;
                        fragBullet = new CritBulletType(2.8f, 60) {{
                            critMultiplier = 1.6f;
                            width = 10;
                            height = 12;
                            shrinkY = 1;
                            lifetime = 15;
                            pierceBuilding = true;
                            pierce = true;
                            pierceCap = 2;
                            hitColor = lightningColor = trailColor = backColor = Pal.slagOrange.cpy().lerp(Pal.bulletYellowBack, 0.5f);
                            hitEffect = Fx.massiveExplosion;
                            despawnEffect = new Effect(40f, 160f, e -> {
                                Draw.color(e.color);
                                for (int s : Mathf.signs) {
                                    Drawf.tri(e.x, e.y, e.fout() * 10f, e.foutpow() * 26 + 6f, e.rotation + s * 90f);
                                }
                            });
                        }};
                    }};
                }};
                Weapon navyS6Cannon = new MarkWeapon(name("naval-cannon")) {{
                    reload = 150;
                    rotate = true;
                    rotateSpeed = 0.8f;
                    x = 0;
                    mirror = false;
                    inaccuracy = 3;
                    recoil = 3;
                    recoilTime = 90;
                    cooldownTime = 160;
                    shootSound = shootArtillery;
                    shootY = 70 / 4f;
                    shake = 4;
                    recoils = 2;
                    layerOffset = 0.1f;
                    for (int i = 0; i < 2; i++) {
                        int f = i;
                        int h = i + 1;
                        parts.addAll(
                                new RegionPart("-barrel-" + h) {{
                                    progress = PartProgress.recoil;
                                    heatColor = Pal.turretHeat;
                                    recoilIndex = f;
                                    under = true;
                                    moveY = -4f;
                                }}
                        );
                    }
                    markTime = 90;
                    markChance = 0.22f;
                    shoot = new ShootAlternate() {{
                        shots = 2;
                        shotDelay = 20;
                        spread = 17 / 4f;
                    }};
                    markShoot = new ShootMulti(
                            new ShootAlternate() {{
                                shots = 2;
                                barrels = 2;
                                spread = 17 / 4f;
                            }},
                            new ShootPattern() {{
                                shots = 2;
                                shotDelay = 30;
                            }}
                    );
                    markBullet = bullet = new TrailFadeBulletType(10, 180, name("pierce")) {{
                        scaleLife = true;
                        shieldDamageMultiplier = 1.5f;
                        splashDamageRadius = 56f;
                        splashDamage = 150;

                        lifetime = 420 / speed;
                        pierce = true;
                        pierceCap = 3;

                        hitBlinkTrail = true;
                        despawnBlinkTrail = false;
                        tracers = 2;
                        tracerStroke = 2;
                        tracerSpacing = 8;
                        tracerRandX = 4;
                        tracerFadeOffset = 4;
                        tracerStrokeOffset = 9;
                        tracerUpdateSpacing = 0.8f;

                        trailLength = 12;
                        trailWidth = 3.5f;
                        trailSinScl = 4;
                        trailSinMag = 0.2f;

                        shrinkY = 0;
                        width = 16;
                        height = 45;
                        lightColor = hitColor = trailColor = backColor = Pal.bulletYellowBack;
                        frontColor = Color.white;
                        shootEffect = new MultiEffect(
                                WHFx.shootLine(36, 15f),
                                Fx.shootBig
                        );
                        smokeEffect = Fx.shootBigSmoke;

                        despawnEffect = new MultiEffect(
                                WHFx.trailHitSpark(90, hitColor, 5, splashDamageRadius * 0.7f, 1.6f, 12),
                                WHFx.trailHitSpark(90, hitColor, 8, splashDamageRadius, 1.6f, 12).startDelay(30),
                                WHFx.generalExplosion(60, hitColor, splashDamageRadius, 8, false),
                                WHFx.instHit(hitColor, true, 5, splashDamageRadius * 0.7f)
                        );

                        hitEffect = new MultiEffect(
                                WHFx.hitCircle(30, hitColor, hitColor, 8, 40, 9),
                                WHFx.circleOut(15, 30, 2f),
                                WHFx.hitSpark(30, hitColor, 8, 50, 1.6f, 9)
                        );
                    }};
                }};
                Weapon navyS6Laser1 = new Weapon(name("s-cannon")) {{
                    shake = 2f;
                    shootY = 18 / 4f;
                    x = 18f;
                    y = 5f;
                    rotateSpeed = 2f;
                    reload = 70;
                    recoil = 4f;
                    shootSound = shootLaser;
                    shadow = 20f;
                    rotate = true;
                    bullet = new LightingLaserBulletType() {{
                        damage = 150;
                        sideAngle = 20f;
                        sideWidth = 1.5f;
                        sideLength = 80f;
                        width = 25f;
                        length = 230f;
                        shootEffect = Fx.shockwave;
                        Color c = lightningColor = Pal.slagOrange.cpy().lerp(Pal.orangeSpark, 0.4f).cpy();
                        colors = new Color[]{c.a(0.5f), c.a(0.8f), Color.white};
                    }};
                }};
                Weapon navyS6Laser2 = new Weapon(name("s-cannon")) {{
                    shake = 2f;
                    shootY = 18 / 4f;
                    rotateSpeed = 1f;
                    reload = 50f;
                    recoil = 4f;
                    shootSound = shootLaser;
                    shadow = 20f;
                    rotate = true;

                    bullet = new DelayedPointBulletType() {{
                        delayEffectLifeTime = 15;
                        damage = 120;
                        maxRange = range = 280f;
                        width = 16f;
                        Color c = lightningColor = Pal.slagOrange.cpy().lerp(Pal.orangeSpark, 0.4f).cpy();
                        colors = new Color[]{c.a(0.3f), c.a(0.7f), c, Color.white};
                    }};
                }};
                weapons.addAll(
                        new PointDefenseBulletWeapon(name("weapon-mount")) {{
                            x = 96f / 4f;
                            y = -128 / 4f;
                            reload = 6f;
                            alternate = false;

                            targetInterval = 9f;
                            targetSwitchInterval = 12f;
                            recoil = 0.5f;

                            bullet = new InterceptorBulletType(10, 30) {
                                {
                                    lifetime = 26f;
                                    width = 10;
                                    height = 20;
                                    trailColor = backColor = hitColor = Pal.bulletYellowBack;
                                    trailWidth = 2f;
                                    trailLength = 10;
                                    hitEffect = despawnEffect = new MultiEffect(
                                            WHFx.hitCircle(30, hitColor, hitColor, 8, 25, 9),
                                            WHFx.circleOut(18, 22, 2)
                                    );
                                }
                            };
                        }},
                        copyAndMoveAnd(navyS6Cannon, 0, 52f / 4f, b -> b.layerOffset = 0.13f),
                        copyAndMove(navyS6Cannon, 0, 132f / 4f),

                        copyAndMove(navyS6Laser1, 80f / 4f, 0),
                        copyAndMove(navyS6Laser2, 117f / 4f, -49f / 4f),
                        copyAndMove(navyS6MissileLauncher, 0, -157 / 4f)
                );
            }
        };


        navySGreen6 = new UnitType("naval-s6-g") {

            @Override
            public void init() {
                super.init();
                naval = false;
                initPathType();
            }

            public void initPathType() {
                flowfieldPathType =
                        Pathfinder.costHover;
                pathCost = ControlPathfinder.costHover;
                pathCostId = ControlPathfinder.costTypes.indexOf(pathCost);
            }

            {
                faceTarget = false;
                pickupUnits = true;
                hovering = true;
                constructor = HoverPayloadUnit::new;
                speed = 1.03f;
                rotateSpeed = 0.86f;
                immunities.addAll(StatusEffects.slow, StatusEffects.unmoving, StatusEffects.electrified);
                hitSize = 9 * 9;
                payloadCapacity = (6 * 6) * tilePayload;
                trailLength = 160;
                waveTrailX = 29.5f;
                waveTrailY = -40;
                trailScl = 5f;
                health = 75000;
                armor = 15;
                outlineColor = WHPal.OutlineS;
                range = 390;

                abilities.add(new MoveEffectAbility() {{
                    minVelocity = 0;
                    interval = 10;
                    effect = new MultiEffect(
                            new ParticleEffect() {{
                                particles = 2;
                                sizeFrom = 10;
                                lifetime = 30;
                                sizeInterp = Interp.pow5In;
                                interp = Interp.pow5Out;
                                length = 70;
                                layer = 60;
                                colorFrom = Pal.heal.cpy().a(0.8f);
                                colorTo = Color.white.cpy().a(0.1f);
                            }},
                            new ParticleEffect() {{
                                particles = 3;
                                sizeFrom = 6;
                                lifetime = 30;
                                sizeInterp = Interp.pow5In;
                                interp = Interp.pow5Out;
                                length = 60;
                                layer = 60;
                                colorFrom = Pal.heal.cpy().a(0.8f);
                                colorTo = Color.white.cpy().a(0.1f);
                            }}
                    );
                }});
                abilities.add(new MoveEffectAbility() {{
                    minVelocity = 1f;
                    interval = 8;
                    effect = new MultiEffect(
                            new ParticleEffect() {{
                                particles = 12;
                                sizeFrom = 8;
                                lifetime = 30;
                                sizeInterp = Interp.pow5In;
                                interp = Interp.pow5Out;
                                length = 45;
                                layer = 60;
                                colorFrom = Pal.heal.cpy().a(0.8f);
                                colorTo = Color.white.cpy().a(0.1f);
                            }},
                            new ParticleEffect() {{
                                particles = 2;
                                sizeFrom = 12;
                                lifetime = 30;
                                sizeInterp = Interp.pow5In;
                                interp = Interp.pow5Out;
                                length = 50;
                                layer = 60;
                                colorFrom = Pal.heal.cpy().a(0.8f);
                                colorTo = Color.white.cpy().a(0.1f);
                            }}
                    );
                }});

                parts.addAll(
                        new HoverPart() {{
                            x = 97 / 4f;
                            y = -159 / 4f;
                            mirror = true;
                            sides = 18;
                            radius = 20f;
                            phase = 90f;
                            stroke = 4f;
                            layerOffset = -0.001f;
                            color = Pal.heal.cpy().lerp(Pal.coalBlack, 0.2f);
                        }},
                        new HoverPart() {{
                            x = 80 / 4f;
                            y = 160 / 4f;
                            mirror = true;
                            sides = 18;
                            radius = 20f;
                            phase = 90f;
                            stroke = 4f;
                            layerOffset = -0.001f;
                            color = Pal.heal.cpy().lerp(Pal.coalBlack, 0.2f);
                        }});

                weapons.add(new ChargePointLaserrWeapon(name("naval-g-laser")) {
                    {
                        x = 0;
                        y = -41 / 4f;
                        shootY = 78 / 4f;
                        shootX = 0;
                        parentizeEffects = true;
                        alwaysContinuous = true;
                        continuous = true;
                        reload = 180;
                        mirror = false;
                        shootSound = shootSap;
                        rotate = true;
                        rotateSpeed = 0.9f;
                        /* rotationLimit = 160;*/
                        top = true;
                        layerOffset = 0.0001f;
                        recoil = 0;
                        aimChangeSpeed = 1.6f;
                        shoot.firstShotDelay = 60f;
                        despawnCone = 40;
                        bullet = new ChargePointLaser() {{
                            chargeReload = 180;
                            maxRange = length = 408;
                            hitColor = Pal.heal.cpy();
                            beamEffectInterval = 10;
                            beamEffect = new MultiEffect(
                                    WHFx.explosionSmokeEffect(90, hitColor, 60, 4, 8));
                            despawnEffect = none;
                            hitEffect = WHFx.hitSpark(60, hitColor, 10, 50, 1.5f, 8);
                            shootEffect = WHFx.lineCircleOut(20, hitColor, 60, 2);
                            chargeEffect = new MultiEffect(
                                    WHFx.genericChargeCircle(40, hitColor, 12, 56).followParent(true),
                                    WHFx.lineCircleIn(30, hitColor, 60, 2).followParent(true),
                                    WHFx.genericChargeCircle(60, hitColor, 8, 56).followParent(true),
                                    WHFx.lineCircleIn(60, hitColor, 60, 2).followParent(true)).followParent(true);
                            trailInterval = 12;
                            lifetime = 20f;
                            splashDamage = damage = 350 / 10f;
                            buildingDamageMultiplier = 0.08f;
                            damageInterval = 6f;
                            splashDamageRadius = 6 * tilesize;
                            maxDamageMultiplier = 2.5f;
                            width = 7f;
                            trailLength = 10;
                        }};
                    }
                });

                Weapon navyGWeapons = new HealWeapon(name("heal-weapon-mount")) {{
                    shootSound = Sounds.shootLaser;
                    reload = 60f;
                    x = 8f;
                    y = -6f;
                    rotate = true;
                    rotateSpeed = 2;
                    shootY = 23 / 4f;
                    shoot = new ShootMulti(
                            new ShootAlternate() {{
                                shots = 2;
                                shotDelay = 10;
                            }},
                            new ShootHelix(3, 0.8f, Mathf.PI)
                    );
                    bullet = new BasicBulletType(5f, 40) {{
                        width = 10;
                        height = width * 1.8f;
                        trailLength = 8;
                        lifetime = 101.65f;
                        drag = 0.01f;

                        healPercent = 2f;
                        collidesTeam = true;
                        trailColor = hitColor = backColor = Pal.heal;
                        frontColor = Color.white;
                        shootEffect = WHFx.hitCircle(30, hitColor, hitColor, 4, 12, 5);
                        despawnEffect = hitEffect = new MultiEffect(
                                WHFx.lineCircleOut(20, hitColor, 18, 2),
                                WHFx.hitCircle(20, hitColor, hitColor, 5, 18, 6)
                        );
                    }};
                }};

                weapons.add(
                        new Weapon(name("emp-cannon")) {{
                            rotate = true;

                            x = 100f / 4f;
                            y = 6f / 4f;

                            reload = 90f;
                            shake = 3f;
                            rotateSpeed = 2f;
                            shadow = 30f;
                            shootY = 72 / 4f;
                            recoil = 4f;
                            cooldownTime = reload - 10f;

                            shootSound = shootLaser;

                            shoot = new ShootAlternate() {{
                                shots = 2;
                                shotDelay = 5;
                            }};

                            bullet = new EmpBulletType() {{
                                float rad = 70;

                                sprite = name("energy-bullet");
                                width = 12;
                                height = 24;

                                scaleLife = true;
                                lightOpacity = 0.7f;
                                unitDamageScl = 1f;
                                healPercent = 12f;
                                timeIncrease = 2.5f;
                                timeDuration = 60f * 8f;
                                powerDamageScl = 2.5f;

                                inaccuracy = 3f;

                                damage = splashDamage = 90;
                                splashDamageRadius = rad;

                                hitColor = lightColor = Pal.heal;
                                lightRadius = 70f;
                                clipSize = 250f;
                                shootEffect = Fx.hitEmpSpark;
                                smokeEffect = Fx.shootBigSmoke2;

                                backColor = Pal.heal;
                                frontColor = Color.white;

                                shrinkY = 0f;
                                speed = 6f;
                                lifetime = 380 / speed;
                                trailLength = 10;
                                trailWidth = 2.5f;
                                weaveMag = 1f;
                                weaveScale = 5f;
                                trailColor = Pal.heal;
                                trailInterval = 7f;

                                hitShake = 4f;
                                trailRotation = true;
                                status = StatusEffects.electrified;
                                hitSound = explosionReactor;

                                trailEffect = new Effect(16f, e -> {
                                    color(Pal.heal);
                                    for (int s : Mathf.signs) {
                                        Drawf.tri(e.x, e.y, 4f, 15f * e.fslope(), e.rotation + 90f * s);
                                    }
                                });

                                hitEffect = new MultiEffect(
                                        WHFx.hitSpark(30, Pal.heal, 20, rad, 1.2f, 8),
                                        WHFx.explosionSmokeEffect(30, Pal.heal, rad, 8, 12),
                                        WHFx.instBombSize(Pal.heal, 4, rad * 1.5f),
                                        new Effect(50f, 100f, e -> {

                                            color(Pal.heal);
                                            stroke(e.fout() * 3f);
                                            WHLines.circle(e.x, e.y, rad);

                                            int points = 3;
                                            float offset = Mathf.randomSeed(e.id, 360f);
                                            for (int i = 0; i < points; i++) {
                                                float angle = i * 360f / points;
                                                float ang = angle + offset * e.fin();
                                                //for(int s : Mathf.zeroOne){
                                                Drawf.tri(e.x + Angles.trnsx(ang, rad), e.y + Angles.trnsy(ang, rad), 6f, 50f * e.fout(), ang);
                                                //}
                                            }

                                            Fill.circle(e.x, e.y, 12f * e.fout());
                                            color();
                                            Fill.circle(e.x, e.y, 6f * e.fout());
                                            Drawf.light(e.x, e.y, rad * 1.6f, Pal.heal, e.fout());
                                        }));
                            }};
                        }},
                        copyAndMove(navyGWeapons, 88 / 4f, 123f / 4f),
                        copyAndMove(navyGWeapons, 116 / 4f, -82 / 4f)
                );
            }
        };

        airRaiderS = new AirRaiderUnitType.Visual("air-raider-s") {
            {
                constructor = AirRaiderUnitType::new;
                controller = u -> new AirRaiderAI.Strafe();

                lifetime = 1500f;

                flying = true;
                outlineColor = WHPal.Outline;
                engineLayer = 110;
                speed = 4;
                accel = 0.04f;
                drag = 0.04f;
                rotateSpeed = 1;
                immunities.addAll(StatusEffects.electrified, StatusEffects.slow);
                ammoCapacity = 3000;
                hitSize = 35;
                health = 10000;
                armor = 15f;
                engineOffset = 7;
                engineSize = 4;
                trailLength = 15;
                faceTarget = true;
                hidden = true;
                allowedInPayloads = playerControllable = useUnitCap = logicControllable = false;

                fallEffect = fallEngineEffect = Fx.none;
                physics = false;
                bounded = false;

                weapons.add(new ARWeapon(name(name + "-weapon-1")) {
                    {
                        x = 32 / 4f;
                        y = 48 / 4f;
                        reload = 40;
                        rotate = false;

                        inaccuracy = 1.2f;
                        soundPitchMin = 0.5f;
                        soundPitchMax = 0.7f;
                        shootSound = WHSounds.machineGunShoot;
                        layerOffset = -0.01f;
                        alternate = false;
                        shoot = new ShootPattern() {{
                            shots = 6;
                            shotDelay = 5;
                        }};
                        bullet = new BasicBulletType(8, 50) {{
                            width = 8;
                            height = 20;
                            lifetime = 270 / speed;
                            shrinkY = 0;
                            frontColor = WHPal.ShootOrangeLight;
                            hitColor = trailColor = backColor = WHPal.ShootOrange;
                            trailLength = 4;
                            trailWidth = width / 2.8f;
                            pierceCap = 2;
                            pierceBuilding = true;
                            shootEffect = WHFx.lineCircleOut(10, WHPal.ShootOrange, 5, 2);
                            smokeEffect = shootSmallSmoke;
                            despawnEffect = hitEffect = new MultiEffect(
                                    WHFx.square(15, WHPal.ShootOrangeLight, 4, 30, 4),
                                    WHFx.square(25, WHPal.ShootOrangeLight, 2, 15, 6));

                        }};
                    }
                });
                weapons.add(new ARWeapon(name(name + "-weapon-2")) {
                    {
                        x = -54 / 4f;
                        y = 32 / 4f;
                        reload = 70;
                        xRand = 1;
                        rotate = false;
                        shoot.shots = 4;
                        shoot.shotDelay = 6;
                        inaccuracy = 4;
                        shootSound = shootMissile;
                        velocityRnd = 0.1f;

                        bullet = new CritBulletType(8, 50, "circle") {
                            {
                                critChance = 0.01f;
                                makePlaFire = true;
                                plaFireChance = 0.05f;
                                drag = -0.008f;
                                width = height = 6;
                                speed = 5;
                                lifetime = 49.2f;//300

                                splashDamageRadius = 55;
                                splashDamage = 50;
                                knockback = 0.3f;

                                lightning = 2;
                                lightningLength = 8;
                                lightningLengthRand = 8;
                                lightningDamage = 25f;

                                reflectable = false;
                                trailLength = 5;
                                trailWidth = width / 2;
                                shrinkX = shrinkY = 0;

                                frontColor = WHPal.SkyBlueF;
                                lightColor = hitColor = trailColor = backColor = WHPal.SkyBlue;
                                shootEffect = shootBigColor;
                                smokeEffect = WHFx.hitCircle(20, hitColor, Color.lightGray, 6, 25, 5f);

                                trailInterval = 3;
                                trailEffect = WHFx.hitPoly(20, hitColor, hitColor, 2, 12, 4, 6, 45);

                                hitEffect = despawnEffect = new MultiEffect(
                                        WHFx.hitPoly(30, hitColor, hitColor, 7, 30, 4, 6, 45),
                                        WHFx.generalExplosion(15, hitColor, splashDamageRadius, 6, false)
                                );

                                homingDelay = 15;
                                homingPower = 0.004f;
                                homingRange = 32f;

                            }
                        };
                    }
                });

            }
        };
        airRaiderM = new AirRaiderUnitType.Visual("air-raider-m") {
            {
                constructor = AirRaiderUnitType::new;
                controller = u -> new AirRaiderAI.Missile();
                fadeOutTime = 360f;

                lifetime = 1500f;
                health = 10000;
                armor = 13;
                speed = 4;
                drag = 0.04f;
                accel = 0.08f;
                rotateSpeed = 0.3f;
                hitSize = 30f;
                flying = true;
                outlineRadius = 3;
                outlineColor = WHPal.Outline;
                engineLayer = 110;
                engineSize = 4;
                engineOffset = 30;
                trailLength = 20;
                faceTarget = true;
                hidden = true;
                lowAltitude = false;
                allowedInPayloads = playerControllable = useUnitCap = logicControllable = false;
                fallEffect = fallEngineEffect = Fx.none;
                physics = false;
                bounded = false;

                for (int i : Mathf.signs) {
                    engines.add(new UnitEngine(-10 * i, -30, 4, -90f));
                }
                weapons.add(new ARWeapon("wh-airA5-weapon2") {
                    {
                        x = 25;
                        y = -8;
                        layerOffset = -0.01f;
                        reload = 999999;
                        rotate = true;
                        rotateSpeed = 1;
                        rotationLimit = 60;
                        shootCone = 15;
                        xRand = 10;
                        alternate = false;
                        mirror = true;
                        shoot = new ShootPattern() {{
                            shots = 6;
                            shotDelay = 6;
                        }};
                        inaccuracy = 2f;
                        shootSound = Sounds.shootMissile;
                        velocityRnd = 0.3f;
                        bullet = WHBullets.airRaiderMissile;

                    }
                });

                weapons.add(new ARWeapon(name(name + "-weapon-3")) {
                    {
                        x = -86 / 4f;
                        y = 0;
                        reload = 240;
                        xRand = 1;
                        alternate = false;
                        mirror = false;
                        shoot = new ShootSpread() {{
                            spread = 10f;
                            shots = 3;
                            shotDelay = 8;
                        }};
                        inaccuracy = 5;
                        shootSound = shootMissileLong;
                        velocityRnd = 0.1f;
                        bullet = new CritMissileBulletType(6, 90, name("large-missile")) {
                            {

                                Color c = lightningColor = trailColor = backColor = hitColor = WHPal.ShootOrange;
                                frontColor = WHPal.ShootOrangeLight;
                                colors = new Color[]{c.cpy().a(0.4f), c.cpy().a(0.6f), c.cpy().a(0.8f), Color.white};

                                flameWidth = 1.3f;
                                flameLength = 15;
                                trailEffect = WHFx.square(20f, null, 1, 5f, 2f);
                                trailInterval = 12f;

                                splashDamage = 60;
                                splashDamageRadius = 35;

                                width = 28;
                                height = width * 2;
                                lengthOffset = height / 3f;
                                lifetime = 300 / speed;
                                homingDelay = 20;
                                homingPower = 0.08f;

                                shrinkX = shrinkY = 0;
                                hitEffect = despawnEffect = new MultiEffect(
                                        WHFx.line45Explosion(hitColor, hitColor, splashDamageRadius / 2),
                                        WHFx.generalExplosion(20, hitColor, splashDamageRadius, 10, false)
                                );
                                hitSound = explosionPlasmaSmall;
                                hitShake = 5;
                                shootEffect = none;
                                smokeEffect = shootBigSmoke;

                                fragBullets = 1;
                                fragRandomSpread = 0;
                                fragLifeMax = fragLifeMin = 1;
                                fragBullet = new BasicBulletType(0, 80) {{
                                    hittable = reflectable = false;
                                    lifetime = 20f;
                                    splashDamage = damage;
                                    splashDamageRadius = 45;
                                    lightningColor = trailColor = backColor = hitColor = WHPal.ShootOrange;
                                    hitEffect = despawnEffect = new MultiEffect(
                                            WHFx.generalExplosion(14, hitColor, splashDamageRadius, 10, false)
                                    );
                                    fragBullets = 1;
                                    fragRandomSpread = 0;
                                    fragLifeMax = fragLifeMin = 1;
                                    fragBullet = new BasicBulletType(0, 100) {
                                        {
                                            hittable = reflectable = false;
                                            lifetime = 20f;
                                            splashDamage = damage;
                                            splashDamageRadius = 55;
                                            lightningColor = trailColor = backColor = hitColor = WHPal.ShootOrange;
                                            hitEffect = despawnEffect = new MultiEffect(
                                                    WHFx.generalExplosion(14, hitColor, splashDamageRadius, 10, false)
                                            );
                                        }
                                    };
                                }};

                            }

                            @Override
                            public void updateHoming(Bullet b) {
                                super.updateHoming(b);
                                // 使用发射时的目标，让两端都按同一个坐标制导。
                                if (b.aimTile != null) {
                                    b.vel.setAngle(Angles.moveToward(b.rotation(), b.angleTo(b.aimX, b.aimY), Time.delta));
                                }
                            }
                        };
                    }
                });
            }
        };

        airRaiderB = new AirRaiderUnitType.Visual("air-raider-b") {
            {
                constructor = AirRaiderUnitType::new;
                controller = u -> new AirRaiderAI.Bomb();
                protectFlight = false;
                fadeOutTime = 360f;

                lifetime = 1500f;

                armor = 16f;
                health = 70000;
                speed = 3;
                rotateSpeed = 0.1f;
                accel = 0.05f;
                drag = 0.017f;
                lowAltitude = false;
                flying = true;
                outlineRadius = 3;
                outlineColor = WHPal.Outline;
                engineOffset = 53f;
                engineSize = 10f;
                engineLayer = 110;
                for (int side : Mathf.signs) {
                    engines.add(new WHUnitEngine(21f * side, -engineOffset, 14f, 40f, 7f));
                }
                trailLength = 45;
                faceTarget = false;
                hitSize = 50f;
                targetAir = false;

                fallEffect = fallEngineEffect = Fx.none;
                physics = false;
                hidden = true;
                allowedInPayloads = playerControllable = useUnitCap = logicControllable = false;
                bounded = false;
                weapons.add(new ARWeapon() {{
                    x = y = shootY = 0f;
                    mirror = false;
                    // 投弹由航线决定，不需要把机头对准炸弹的目标坐标。
                    shootCone = 180f;
                    reload = 99999;
                    shoot.shots = 3;
                    shoot.shotDelay = 8f;

                    soundPitchMin = 1f;
                    shootSound = Sounds.shootMissileSmall;
                    ejectEffect = Fx.none;
                    bullet = WHBullets.airRaiderBomb;
                }});
            }
        };

        test = new UnitType("scepter") {
            {
                constructor = MechUnit::create;
                speed = 3.6f;
                hitSize = 20f;
                rotateSpeed = 2.1f;
                health = 500000;
                armor = 10f;
                mechFrontSway = 1f;
                flying = false;
          /*  abilities.add(
            new EllipseForceFieldAbility(100, 80, 2000/60f, 10000f, 60f * 3, 0.2f)
            {{shader=true;fullAbsorb=true;Regen=true;}});*/
                mechStepParticles = true;
                stepShake = 0.15f;
                singleTarget = true;
                drownTimeMultiplier = 4f;
                BulletType smallBullet = new BasicBulletType(3f, 10) {{
                    width = 7f;
                    height = 9f;
                    lifetime = 50f;
                }};
                weapons.add(new LaserPointDefenseWeapon("reign-weapon", 3) {{
                    y = 1f;
                    x = 21.5f;
                    layerOffset = -0.002f;
                    bullet = new BulletType() {{
                        damage = 4;
                        maxRange = 240;
                        collidesGround = false;
                    }};
                }});
                weapons.addAll(
                        new MarkWeapon("reign-weapon") {{
                            layerOffset = -0.001f;
                            y = 1f;
                            x = 21.5f;
                            shootY = 11f;
                            reload = 60f;
                            recoil = 5f;
                            shake = 2f;
                            ejectEffect = Fx.casing4;
                            shootSound = explosionMissile;
                            rotate = true;
                            rotateSpeed = 1f;
                            rotationLimit = 60f;
                            shootCone = 10f;
                            markChance = 0.3f;

                            shoot = new ShootBarrel() {
                                {
                                    shots = 3;
                                    barrels = new float[]{
                                            -15f, 5f, 0f,
                                            0f, 5f, 0f,
                                            15f, 5f, 0f,
                                    };
                                    shotDelay = 15f;
                                }
                            };

                            shoot.firstShotDelay = markShoot.firstShotDelay = Fx.greenLaserChargeSmall.lifetime - 1f;
                            continuous = true;
                            bullet = new LaserBeamBulletType() {{
                                pierceCap = 1;
                                moveInterp = Interp.pow10Out;
                                damage = 35f;
                                damageMult = 2f;
                                length = 10f;
                                extensionProportion = 25f;
                                hitEffect = Fx.hitMeltHeal;
                                drawSize = 420f;
                                lifetime = 200f;
                                shake = 1f;
                                despawnEffect = Fx.smokeCloud;
                                smokeEffect = Fx.none;

                                chargeEffect = Fx.greenLaserChargeSmall;

                                incendChance = 0.1f;
                                incendSpread = 5f;
                                incendAmount = 1;
                                colors = new Color[]{Pal.heal.cpy().a(.2f), Pal.heal.cpy().a(.5f), Pal.heal.cpy().mul(1.2f), Color.white};
                            }};

                            markBullet = new LaserBeamBulletType() {{
                                pierceCap = 1;
                                moveInterp = Interp.pow10Out;
                                damage = 90f;
                                damageMult = 5f;
                                length = 10f;
                                extensionProportion = 25f;
                                hitEffect = Fx.hitMeltHeal;
                                drawSize = 420f;
                                lifetime = 200f;
                                shake = 1f;
                                despawnEffect = Fx.smokeCloud;
                                smokeEffect = Fx.none;

                                chargeEffect = Fx.greenLaserChargeSmall;

                                incendChance = 0.1f;
                                incendSpread = 5f;
                                incendAmount = 1;

                                colors = new Color[]{Pal.slagOrange.cpy().a(.2f), Pal.slagOrange.cpy().a(.5f), Pal.slagOrange.cpy().mul(1.2f), Color.white};
                            }};

                        }});
                weapons.add(new Weapon("mount-weapon") {{
                                x = 8.5f;
                                y = 6f;
                                reload = 30f;
                                rotate = true;
                                rotateSpeed = 5f;
                                alwaysContinuous = true;
                                alternate = false;
                                bullet = new MoveSuppressionBullet(30f, 180, 3) {{
                                    color = Pal.slagOrange.cpy().lerp(Color.white, 0.2f);
                                }};

                            }},

                        new Weapon("scepter-mount") {{
                            reload = 100;
                            x = 8.5f;
                            y = -7f;
                            rotate = true;
                            ejectEffect = Fx.casing1;
                            bullet = WHBulletsOther.RevengeBullet1;
                            rotateSpeed = 3f;
                        }},

                        new Weapon("scepter-mount") {{
                            reload = 200;
                            x = 8.5f;
                            y = -7f;
                            rotate = true;
                            ejectEffect = Fx.casing1;
                            bullet = WHBulletsOther.RevengeBullet2;
                            rotateSpeed = 3f;
                        }},

                        new Weapon("scepter-mount") {{
                            reload = 200;
                            x = 8.5f;
                            y = -7f;
                            rotate = true;
                            ejectEffect = Fx.casing1;
                            bullet = WHBulletsOther.RevengeBullet3;
                            rotateSpeed = 3f;
                        }});

                weapons.add(new PointLaserWeapon(name("gun-mount-2")) {
                    {
                        x = 122 / 4f;
                        y = 230 / 4f;
                        shootY = 24 / 4f;
                        shootX = 0;
                        parentizeEffects = true;
                        alwaysContinuous = true;
                        continuous = true;
                        reload = 180;
                        mirror = false;
                        shootSound = shootSap;
                        rotate = true;
                        rotateSpeed = 3;
                        top = true;
                        recoil = 0;

                        bullet = new LightingPointLaserBulletType() {{
                            maxRange = range = 280;
                            hitColor = WHPal.ShootOrange;
                            despawnEffect = none;
                            hitEffect = WHFx.hitSpark(60, hitColor, 10, 50, 1.5f, 8);
                            shootEffect = WHFx.lineCircleOut(20, hitColor, 60, 2);
                            trailInterval = 12;
                            lifetime = 20f;
                            buildingDamageMultiplier = 0;
                            damageInterval = 6f;
                            width = 7f;
                            trailLength = 10;
                        }};
                    }
                });

            }
        };

        M4Test = new MultiModePowerArmourUnitType("m4Test") {
            {
                constructor = MultiModePowerArmourUnit::new;
                speed = 2.5f;
                hitSize = 22f;
                rotateSpeed = 4f;
                health = 16000;
                armor = 28f;
                mechFrontSway = 0.08f;
                mechStepParticles = true;
                stepShake = 0.15f;
                singleTarget = true;
                outlineRadius = 3;
                mechLegColor = outlineColor = WHPal.Outline;

                abilities.add(
                        new EllipseForceFieldAbility(75 / 4f, 50 / 4f, 500 / 60f, 10000, 40 * 60f, 0.8f, 15) {{
                            percentRegen = true;
                            percentRegenAmount = 0.06f;
                        }},
                        new ShieldRegenFieldAbility(400, 4000, 60f, 60f),
                        new LastStandAbility());

                commonParts.addAll(
                        new UnitRegionPart("base") {{
                            x = y = 0f;
                            layerOffset = -0.02f;
                        }},
                        new UnitRegionPart("leg") {{
                            x = 0f;
                            y = -1f;
                            symmetry = true;
                            swingFront = true;
                            sinAngle = 8f;
                            bodyScl = 9f;
                        }},
                        new UnitRegionPart("body") {{
                            x = y = 0f;
                            moveRot = 25f;
                            sinAngle = 6f;
                            bodyScl = 5f;
                            swingFront = false;
                        }},
                        new UnitRegionPart("shoulder") {{
                            x = y = 0f;
                            symmetry = true;
                            moveRot = 10f;
                            sinAngle = 8f;
                            bodyScl = 5f;
                            swingScl = 0.01f;
                        }},
                        new UnitRegionPart("head") {{
                            x = y = 0f;
                            layerOffset = 1f;
                            sinAngle = 2f;
                            bodyScl = 5f;
                            outline = false;
                            swingFront = false;
                        }}
                );

                commonParts.addAll(
                        new UnitRegionPart("forearm") {{
                            x = 55 / 4f;
                            y = -10 / 4f;
                            rotation = 15f;
                            sinAngle = 8f;
                            bodyScl = 9f;
                            swingFront = true;
                        }},
                        new UnitRegionPart("hand") {{
                            x = 55 / 4f;
                            y = -10 / 4f;
                            rotation = 15f;
                            sinAngle = 8f;
                            bodyScl = 9f;
                            swingFront = true;
                        }},
                        new UnitRegionPart("weapon2") {{
                            x = 55 / 4f;
                            y = -10 / 4f;
                            rotation = 10f;
                            sinAngle = 10f;
                            bodyScl = 9f;
                            swingFront = true;
                        }},
                        new DrawBladePart() {{
                            x = 55 / 4f;
                            y = -10 / 4f;
                            rotation = 10f;
                            rad = 150 / 4f;
                            color = WHPal.SkyBlueF;
                        }}
                );

                drawTime = sheatheTime = 18f;

                sheathedPose.parts(0f, 0f, 0f, 5, 6).parts(-28f, -10f, 80f, 7, 8);

                drawKeyframe(0.4f, newPose()
                        .parts(-28f, -10f, 75f, 5, 6)
                        .parts(-28f, -10f, 80f, 7, 8));

                readyPose.parts(0f, 0f, -60f, 5, 6, 7, 8);

                CritBulletType lightSlash = new CritBulletType(4f, 1000f) {{
                    height = width = 0;
                    critChance = 0.2f;
                    splashDamage = damage / 2;
                    pierce = true;
                    splashDamageRadius = 24;
                    absorbable = hittable = collidesAir = false;
                    lifetime = 15;
                    lightningColor = hitColor = WHPal.ShootOrange;
                    despawnSound = Sounds.explosionCleroi;
                    smokeEffect = shootEffect = none;
                    hitEffect = new MultiEffect(
                            WHFx.generalExplosion(10, hitColor, splashDamageRadius, 5, false),
                            WHFx.shuttle(30, hitColor, hitColor, true, 30, 30));
                }};
                CritBulletType heavySlash = new CritBulletType(3f, 1800f) {{
                    height = width = 0;
                    critChance = 0.2f;
                    splashDamage = damage / 2;
                    pierce = true;
                    splashDamageRadius = 50;
                    absorbable = hittable = collidesAir = false;
                    lifetime = 15;
                    lightningColor = hitColor = WHPal.SkyBlue;
                    despawnSound = Sounds.explosionCleroi;
                    smokeEffect = shootEffect = none;
                    hitEffect = new MultiEffect(
                            WHFx.generalExplosion(10, hitColor, splashDamageRadius, 5, false),
                            WHFx.shuttle(30, WHPal.SkyBlue, hitColor, true, 30, 30));
                }};

                MultiModePowerArmourUnitType.ComboStep firstStep = addStep();
                MultiModePowerArmourUnitType.ComboStep secondStep = addStep();

                firstStep.addAttack(new MultiModePowerArmourUnitType.MultiModeWeapon() {{
                            x = 10f;
                            y = 1f;
                            reload = 45f;
                            recoil = 5f;
                            shake = 2f;
                            mirror = false;
                            recoilTime = 45f;
                            shootSound = Sounds.shootFlame;
                            shootStatus = slow;
                            shootStatusDuration = 12f;
                            bullet = lightSlash;
                        }})
                        .actionTime(20f)
                        .actionInterp(Interp.linear)
                        .relative()
                        .keyframe(0.5f, newPose().parts(0f, 7f, 120, 5, 6, 7, 8))
                        .endPose(newPose().parts(0f, 0, 0, 5, 6, 7, 8));

                secondStep.addAttack(new MultiModePowerArmourUnitType.MultiModeWeapon() {{
                            x = 10f;
                            y = 1f;
                            reload = 70f;
                            recoil = 6f;
                            shake = 3f;
                            mirror = false;
                            recoilTime = 55f;
                            shootSound = Sounds.shootTank;
                            shootStatus = shocked;
                            shootStatusDuration = 30f;
                            bullet = heavySlash;
                        }})
                        .actionTime(60)
                        .actionInterp(Interp.linear)
                        .relative()
                        .keyframe(0.4f, newPose()
                                .parts(0f, -20f, -30f, 5, 6, 7, 8)
                                .parts(0f, 0f, -40f, 1, 2, 3, 4)
                        )
                        .keyframe(0.75f, newPose()
                                .parts(-10f, 30f, 60, 5, 6, 7, 8)
                                .parts(0f, 0f, 10f, 1, 2, 3, 4)
                        )
                        .endPose(newPose()
                                .parts(0f, 0f, 0f, 5, 6, 7, 8)
                                .parts(0f, 0f, 0f, 1, 2, 3, 4)
                        );
            }
        };

        supplyTransport = new AirRaiderUnitType.Visual("supply-transport") {
            {
                constructor = AirRaiderUnitType::new;
                controller = u -> new AirRaiderAI.Transport();
                protectFlight = false;
                speed = 3.6f;
                health = 120000f;
                armor = 8f;
                lifetime = 1500f;
                fadeOutTime = 180f;
                hitSize = airRaiderB.hitSize;
                trailLength = airRaiderB.trailLength;
                engineSize = airRaiderB.engineSize;
                engineLayer = airRaiderB.engineLayer;
                engines.addAll(airRaiderB.engines);
                flying = true;
                lowAltitude = bounded = physics = faceTarget = false;
                hidden = true;
                allowedInPayloads = playerControllable = useUnitCap = logicControllable = false;
            }

            @Override
            public void load() {
                super.load();
                region = airRaiderB.region;
                outlineRegion = airRaiderB.outlineRegion;
                cellRegion = airRaiderB.cellRegion;
                shadowRegion = airRaiderB.shadowRegion;
                wreckRegions = airRaiderB.wreckRegions;
                clipSize = airRaiderB.clipSize;
            }

            @Override
            public void loadIcon() {
                super.loadIcon();
                fullIcon = airRaiderB.fullIcon;
                uiIcon = airRaiderB.uiIcon;
            }
        };

        airRaiderRecon = new AirRaiderUnitType.Visual("air-raider-recon") {
            {
                constructor = AirRaiderUnitType::new;
                controller = u -> new AirRaiderAI.Recon();
                health = 9000f;
                armor = 7f;
                speed = 4f;
                accel = 0.08f;
                drag = 0.04f;
                rotateSpeed = 1f;
                hitSize = airRaiderS.hitSize;
                lifetime = 5400f;
                fadeOutTime = 150f;
                engineSize = airRaiderS.engineSize;
                engineLayer = airRaiderS.engineLayer;
                engineOffset = airRaiderS.engineOffset;
                trailLength = airRaiderS.trailLength;
                engines.addAll(airRaiderS.engines);
                flying = true;
                lowAltitude = bounded = physics = faceTarget = false;
                hidden = true;
                allowedInPayloads = playerControllable = useUnitCap = logicControllable = false;
            }

            @Override
            public void load() {
                super.load();
                region = airRaiderS.region;
                outlineRegion = airRaiderS.outlineRegion;
                cellRegion = airRaiderS.cellRegion;
                shadowRegion = airRaiderS.shadowRegion;
                wreckRegions = airRaiderS.wreckRegions;
                clipSize = airRaiderS.clipSize;
            }

            @Override
            public void loadIcon() {
                super.loadIcon();
                fullIcon = airRaiderS.fullIcon;
                uiIcon = airRaiderS.uiIcon;
            }
        };

        applyLineAbilities();
    }

    private static void applyLineAbilities() {
        UnitType[] groundLine = {
                M1, M2, M3, M4A, M4B, M4C, M5, M6
        };
        for (UnitType unit : groundLine) {
            applyGroundLineAbility(unit, null, null);
        }
        float a = 0.05f, r = 100f, dur = 180f, mul = 1.5f;
        int maxu = 10;
        applyGroundLineAbility(M4A, team -> {
                    team.damageBoostPerUnit = a;
                    team.maxUnits = maxu;
                    team.range = r;
                },
                b -> {
                    b.reloadMultiplier = mul;
                    b.duration = dur;
                });
        applyGroundLineAbility(M4B, team -> {
                    team.damageBoostPerUnit = a;
                    team.maxUnits = maxu;
                    team.range = r;
                },
                b -> {
                    b.reloadMultiplier = mul;
                    b.duration = dur;
                });
        applyGroundLineAbility(M4C, team -> {
                    team.damageBoostPerUnit = a;
                    team.maxUnits = maxu;
                    team.range = r;
                },
                b -> {
                    b.reloadMultiplier = mul;
                    b.duration = dur;
                });
        applyGroundLineAbility(M5, team -> {
                    team.damageBoostPerUnit = a;
                    team.maxUnits = maxu / 2;
                    team.range = r;
                },
                b -> {
                    b.reloadMultiplier = mul;
                    b.duration = dur;
                });
        applyGroundLineAbility(M6, team -> {
                    team.damageBoostPerUnit = a;
                    team.maxUnits = maxu / 2;
                    team.range = r;
                },
                b -> {
                    b.reloadMultiplier = mul;
                    b.damageReduction = mul;
                    b.duration = dur;
                });

        UnitType[] tankMechaLine = {
                tankA1, tankA2, tankA3,
                tankB1, tankB2, tankB3,
                tankC1, tankC2,
                tankD1, tankD2,
                tankAG,
                Mecha2, Mecha3, Mecha4, Mecha5, Mecha6, Mecha7,
                airA6
        };
        for (UnitType unit : tankMechaLine) {
            applyTankMechaLineAbility(unit, null);
        }
        applyTankMechaLineAbility(Mecha7, armor -> armor.armorMultiplier = 0.35f);
        applyTankMechaLineAbility(tankAG, armor -> armor.armorMultiplier = 0.35f);
        applyTankMechaLineAbility(airA6, armor -> armor.armorMultiplier = 0.35f);

        UnitType[] airLine = {
                airA1, airA2, airA3, airA4, airA5, airA7, air7Enemy,
                airB5, airB6, air4Enemy,
                M4D
        };
        for (UnitType unit : airLine) {
            applyAirLineAbility(unit, null, null);
        }
        applyAirLineAbility(airA3,
                heal -> {
                    heal.healAmount = 100;
                    heal.healPercent = 0.03f;
                },
                close -> {
                    close.damageBoostPerEnemy = 0.04f;
                    close.maxEnemies = 5;
                    close.range = 160f;
                });
        applyAirLineAbility(airA4,
                heal -> {
                    heal.healAmount = 200;
                    heal.healPercent = 0.02f;
                },
                close -> {
                    close.damageBoostPerEnemy = 0.04f;
                    close.maxEnemies = 5;
                    close.range = 180f;
                });
        applyAirLineAbility(air4Enemy,
                heal -> {
                    heal.healAmount = 200;
                    heal.healPercent = 0.02f;
                },
                close -> {
                    close.damageBoostPerEnemy = 0.04f;
                    close.maxEnemies = 5;
                    close.range = 180f;
                });
        applyAirLineAbility(airA5,
                heal -> {
                    heal.healAmount = 300;
                    heal.healPercent = 0.02f;
                },
                close -> {
                    close.damageBoostPerEnemy = 0.05f;
                    close.maxEnemies = 8;
                    close.range = 220f;
                });

        applyAirLineAbility(airA7,
                heal -> {
                    heal.healAmount = 2000;
                    heal.healPercent = 0.02f;
                },
                close -> {
                    close.damageBoostPerEnemy = 0.03f;
                    close.maxEnemies = 10;
                });

        applyAirLineAbility(air7Enemy,
                heal -> {
                    heal.healAmount = 1000;
                    heal.healPercent = 0.003f;
                },
                close -> {
                    close.damageBoostPerEnemy = 0.04f;
                    close.maxEnemies = 10;
                });

        applyAirLineAbility(M4D,
                heal -> {
                    heal.healAmount = 500;
                    heal.healPercent = 0.05f;
                },
                close -> {
                    close.damageBoostPerEnemy = 0.02f;
                    close.maxEnemies = 10;
                    close.range = 180;
                });

        applyAirLineAbility(airB5,
                heal -> {
                    heal.healAmount = 500;
                    heal.healPercent = 0.04f;
                },
                close -> {
                    close.damageBoostPerEnemy = 0.02f;
                    close.maxEnemies = 10;
                    close.range = 320;
                });
        applyAirLineAbility(airB6,
                heal -> {
                    heal.healAmount = 1000;
                    heal.healPercent = 0.05f;
                },
                close -> {
                    close.damageBoostPerEnemy = 0.02f;
                    close.maxEnemies = 10;
                    close.range = 450;
                });

    }

    private static void applyGroundLineAbility(UnitType unit, Cons<TeamCombatAbility> teamOverride, Cons<BerserkOnAllyDeathAbility> berserkOverride) {
        if (unit == null) return;

        TeamCombatAbility team = getOrAddAbility(unit, TeamCombatAbility.class, TeamCombatAbility::new);
        if (teamOverride != null) teamOverride.get(team);

        BerserkOnAllyDeathAbility berserk = getOrAddAbility(unit, BerserkOnAllyDeathAbility.class, BerserkOnAllyDeathAbility::new);
        if (berserkOverride != null) berserkOverride.get(berserk);
    }

    private static void applyTankMechaLineAbility(UnitType unit, Cons<FortifiedArmorAbility> armorOverride) {
        if (unit == null) return;

        FortifiedArmorAbility armor = getOrAddAbility(unit, FortifiedArmorAbility.class, FortifiedArmorAbility::new);
        if (armorOverride != null) armorOverride.get(armor);
    }

    private static void applyAirLineAbility(UnitType unit, Cons<BulletKillHealAbility> healOverride, Cons<CloseCombatAbility> closeOverride) {
        if (unit == null) return;

        BulletKillHealAbility heal = getOrAddAbility(unit, BulletKillHealAbility.class, BulletKillHealAbility::new);
        if (healOverride != null) healOverride.get(heal);

        CloseCombatAbility closeCombat = getOrAddAbility(unit, CloseCombatAbility.class, CloseCombatAbility::new);
        if (closeOverride != null) closeOverride.get(closeCombat);
    }

    private static <T extends Ability> T getOrAddAbility(UnitType unit, Class<T> abilityType, Prov<T> provider) {
        T existing = findAbility(unit, abilityType);
        if (existing != null) return existing;

        T created = provider.get();
        unit.abilities.add(created);
        return created;
    }

    private static <T extends Ability> T findAbility(UnitType unit, Class<T> abilityType) {
        if (unit == null) return null;

        for (Ability ability : unit.abilities) {
            if (abilityType.isInstance(ability)) {
                return abilityType.cast(ability);
            }
        }
        return null;
    }


    public static Weapon copyAnd(Weapon weapon, Cons<Weapon> modifier) {
        Weapon n = weapon.copy();
        modifier.get(n);
        return n;
    }

    public static Weapon copy(Weapon weapon) {
        return weapon.copy();
    }

    public static Weapon copyAndMove(Weapon weapon, float x, float y) {
        Weapon n = weapon.copy();
        n.x = x;
        n.y = y;
        return n;
    }

    public static Weapon copyAndMoveAnd(Weapon weapon, float x, float y, Cons<Weapon> modifier) {
        Weapon n = weapon.copy();
        n.x = x;
        n.y = y;
        modifier.get(n);
        return n;
    }

}

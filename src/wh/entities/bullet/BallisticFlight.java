package wh.entities.bullet;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.math.Angles;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.content.Fx;
import mindustry.entities.Mover;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import mindustry.gen.Healthc;
import mindustry.gen.Teamc;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import wh.graphics.WHBulletBloom;
import wh.graphics.trail.HeightTrail;

import static mindustry.Vars.headless;

/**
 * 抛射期间保留地面位置供索敌和拦截，到落点才参与碰撞。
 */
public interface BallisticFlight {
    /**
     * 自定义子弹实体时，返回实现了 BallisticBullet 的实例。
     */
    default Bullet createBallisticBullet() {
        return BallisticBullet.Crit.create();
    }

    BulletType flightType();

    float arcHeight();

    default float dropHeight() {
        return 0f;
    }

    default boolean ballisticTeamColor() {
        return true;
    }

    default BallisticTargeting targeting() {
        return null;
    }

    default void initBallistic(Bullet bullet) {
        if (!(bullet.mover instanceof Flight)) {
            boolean hasAim = !(bullet.aimX == -1f && bullet.aimY == -1f);
            float targetX = hasAim ? bullet.aimX : bullet.x + bullet.vel.x * bullet.lifetime;
            float targetY = hasAim ? bullet.aimY : bullet.y + bullet.vel.y * bullet.lifetime;
            float drop = dropHeight();
            bullet.mover = new Flight(bullet.x, bullet.y, targetX, targetY, drop, drop > 0f ? 0f : arcHeight());
        }
        Flight flight = (Flight) bullet.mover;
        bullet.aimX = flight.targetX;
        bullet.aimY = flight.targetY;
        bullet.vel.setZero();
    }

    default Color ballisticColor(Bullet bullet, Color fallback) {
        return ballisticTeamColor() ? Tmp.c4.set(bullet.team.color).lerp(Color.white, 0.3f) : fallback;
    }

    static Vec2 drawPosition(Bullet bullet, Vec2 out) {
        if (bullet.mover instanceof Flight flight) {
            return HeightTrail.project(bullet.x, bullet.y, flight.height(), out, flight.lift);
        }
        return out.set(bullet.x, bullet.y);
    }

    default boolean despawnInFlight(Bullet bullet) {
        Flight flight = (Flight) bullet.mover;
        return bullet.absorbed || flight.interrupted || !flight.landed();
    }

    static boolean canHitShield(Bullet bullet) {
        return !(bullet.mover instanceof Flight flight) || flight.landed();
    }

    default void updateBallisticTrail(Bullet bullet) {
        BulletType type = bullet.type;
        if (headless || type.trailLength <= 0) return;
        Flight flight = (Flight) bullet.mover;
        if (!(bullet.trail instanceof HeightTrail)) bullet.trail = new HeightTrail(type.trailLength);
        HeightTrail trail = (HeightTrail) bullet.trail;
        trail.length = type.trailLength;
        trail.lift = flight.lift;
        trail.update(bullet.x, bullet.y, flight.height(), 0.85f);
    }

    default void updateBallisticTrailEffects(Bullet bullet) {
        BulletType type = bullet.type;
        if (headless || type.trailEffect == Fx.none) return;
        boolean emit = type.trailInterval > 0f && bullet.timer(0, type.trailInterval);
        if (type.trailChance > 0f && Mathf.chanceDelta(type.trailChance)) emit = true;
        if (!emit) return;

        Flight flight = (Flight) bullet.mover;
        drawPosition(bullet, Tmp.v5);
        float x = Tmp.v5.x, y = Tmp.v5.y;
        float rotation = type.trailRotation ? flight.projectedHeading(x, y, bullet.rotation()) : type.trailParam;
        type.trailEffect.at(x, y, rotation, ballisticColor(bullet, type.trailColor));
    }

    default void drawBallistic(Bullet bullet) {
        BasicBulletType type = (BasicBulletType) bullet.type;
        Flight flight = (Flight) bullet.mover;
        float elevation = flight.height();
        float scale = HeightTrail.scale(elevation);
        float fraction = Mathf.clamp(elevation / Math.max(1f, Math.max(flight.apex, flight.startHeight)));
        float layer = Draw.z();

        Draw.z(Layer.blockOver + 0.1f);
        Draw.color(Color.black, Mathf.lerp(0.5f, 0.16f, fraction));
        Fill.circle(bullet.x, bullet.y, type.width * Mathf.lerp(0.43f, 0.22f, fraction));
        Draw.reset();
        Draw.z(layer);
        type.drawTrail(bullet);

        HeightTrail.project(bullet.x, bullet.y, elevation, Tmp.v5, flight.lift);
        float x = Tmp.v5.x, y = Tmp.v5.y;
        float heading = flight.projectedHeading(x, y, bullet.rotation());
        drawBallisticBody(bullet, x, y, heading, scale);
        if (layer >= Layer.bullet - 0.02f) {
            WHBulletBloom.bodyAt(type, bullet, x, y, heading, scale,
                    ballisticColor(bullet, type.backColor), WHBulletBloom.bodyIntensity);
        }
        WHBulletBloom.trail(bullet, type.trailWidth, ballisticColor(bullet, type.trailColor));
        Draw.z(layer);
    }

    /**
     * 自绘弹体时重写这里；x/y、朝向和尺寸已经算好。
     */
    default void drawBallisticBody(Bullet bullet, float x, float y, float rotation, float scale) {
        RaidBullet.drawBody((BasicBulletType) bullet.type, bullet, x, y, rotation, scale, ballisticTeamColor());
    }

    default void drawBallisticLight(Bullet bullet) {
        Flight flight = (Flight) bullet.mover;
        float elevation = flight.height();
        float scale = HeightTrail.scale(elevation);
        HeightTrail.project(bullet.x, bullet.y, elevation, Tmp.v5, flight.lift);
        Drawf.light(Tmp.v5.x, Tmp.v5.y, 52f * scale,
                ballisticColor(bullet, bullet.type.lightColor), 0.38f);
    }

    class Flight implements Mover {
        public float startX, startY, targetX, targetY, startHeight, apex;
        public float progress;
        public boolean diving;
        boolean interrupted;
        BulletType landingType;
        Vec2 lift;
        float travelEasing, startSlope;
        private float startTime;
        private float descentX, descentY, descentHeight;
        private Teamc target;

        public Flight(float startX, float startY, float targetX, float targetY, float startHeight, float apex) {
            this.startX = startX;
            this.startY = startY;
            this.targetX = targetX;
            this.targetY = targetY;
            this.startHeight = startHeight;
            this.apex = apex;
            float distance = Mathf.dst(startX, startY, targetX, targetY);
            travelEasing = 0.65f * Mathf.clamp(apex / Math.max(240f, distance));
        }

        @Override
        public void move(Bullet bullet) {
            if (landed()) return;
            if (!diving && progress > 0f) {
                BallisticTargeting targeting = ((BallisticFlight) (landingType == null ? bullet.type : landingType)).targeting();
                if (targeting != null) {
                    Teamc found = targeting.find(bullet);
                    if (validTarget(bullet, found)) beginDescent(bullet, found);
                }
            }

            if (validTarget(bullet, target)) {
                targetX = target.x();
                targetY = target.y();
            } else {
                target = null;
            }

            float duration = Math.max(0.0001f, bullet.lifetime - startTime);
            progress = Mathf.clamp((bullet.time + Time.delta - startTime) / duration);
            float travel = travelFraction(progress);
            bullet.set(Mathf.lerp(startX, targetX, travel), Mathf.lerp(startY, targetY, travel));
            if (diving) {
                // 保留切入下落前的速度，逐渐弯向目标，不突然折成另一条直线。
                float bend = progress * (1f - progress) * (1f - progress);
                bullet.x += (descentX - (targetX - startX)) * bend;
                bullet.y += (descentY - (targetY - startY)) * bend;
            }
            bullet.aimX = targetX;
            bullet.aimY = targetY;
            bullet.vel.setZero();

            if (landed()) {
                target = null;
                // 留一帧给落点的护盾。
                bullet.keepAlive = true;
            }
        }

        private void beginDescent(Bullet bullet, Teamc target) {
            float travel = travelFraction(progress);
            float centered = 2f * progress - 1f;
            float speed = (apex <= 0f ? 1f : 1f - travelEasing + 3f * travelEasing * centered * centered)
                    / Math.max(0.0001f, bullet.lifetime - startTime);
            float vx = (targetX - startX) * speed, vy = (targetY - startY) * speed;
            float vz = (-2f * startHeight * travel + 4f * apex * (1f - 2f * travel)) * speed;
            startHeight = height();
            startX = bullet.x;
            startY = bullet.y;
            startTime = bullet.time;
            apex = 0f;
            float approachTime = Mathf.dst(bullet.x, bullet.y, target.x(), target.y()) / Math.max(0.1f, Mathf.len(vx, vy));
            float duration = Math.min(bullet.lifetime - startTime, Math.max(approachTime, Math.max(8f, Mathf.sqrt(startHeight) * 1.9f)));
            bullet.lifetime = startTime + Math.max(1f, duration);
            descentX = vx * Math.max(1f, duration);
            descentY = vy * Math.max(1f, duration);
            descentHeight = vz * Math.max(1f, duration);
            this.target = target;
            diving = true;
        }

        boolean landed() {
            return progress >= 1f;
        }

        private float travelFraction(float progress) {
            if (apex <= 0f) return progress;
            float centered = 2f * progress - 1f;
            float eased = 0.5f * (1f + centered * centered * centered);
            return Mathf.lerp(progress, eased, travelEasing);
        }

        private static boolean validTarget(Bullet bullet, Teamc target) {
            return target != null && target.team() != bullet.team
                    && (target instanceof Healthc health ? health.isValid() : target.isAdded());
        }

        public float height(float progress) {
            // 用地面行程算高度，减速只改变飞行节奏，弧顶仍是抛物线。
            float travel = travelFraction(progress);
            return Math.max(0f, startHeight * (1f - travel * travel) + 4f * apex * travel * (1f - travel)
                    + (diving ? descentHeight * progress * (1f - progress) * (1f - progress) : startSlope * travel * (1f - travel)));
        }

        public float height() {
            return height(progress);
        }

        float projectedHeading(float x, float y, float fallback) {
            float previous = Math.max(0f, progress - 0.005f);
            float travel = travelFraction(previous);
            float bend = diving ? previous * (1f - previous) * (1f - previous) : 0f;
            HeightTrail.project(Mathf.lerp(startX, targetX, travel) + (descentX - (targetX - startX)) * bend,
                    Mathf.lerp(startY, targetY, travel) + (descentY - (targetY - startY)) * bend, height(previous), Tmp.v6, lift);
            if (Mathf.dst2(Tmp.v6.x, Tmp.v6.y, x, y) < 0.000001f) return fallback;
            return Angles.angle(Tmp.v6.x, Tmp.v6.y, x, y);
        }
    }
}

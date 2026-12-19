package wh.entities.bullet;

import arc.func.Boolf;
import arc.graphics.Color;
import arc.util.Tmp;
import arc.util.pooling.Pools;
import mindustry.entities.Effect;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import mindustry.gen.Groups;
import mindustry.gen.Hitboxc;
import wh.content.WHFx;
import wh.entities.WHUnits;

import static mindustry.Vars.headless;

/**
 * 供 Bullet 子类实现。生命周期方法的接法见 {@link Crit}。
 */
public interface BallisticBullet {
    Effect interceptEffect = WHFx.sharpBlast(18f, null, Color.white, 16f);

    default void enterBallisticFlight() {
        Bullet bullet = (Bullet) this;
        if (!(bullet.mover instanceof BallisticFlight.Flight flight) || !(bullet.type instanceof BallisticFlight type))
            return;
        flight.landingType = bullet.type;
        // 原版护盾读的是弹种字段。每发单独关掉空中的吸收和碰撞。
        BulletType airborne = type.flightType();
        airborne.absorbable = airborne.reflectable = airborne.collides = false;
        airborne.collidesTiles = false;
        bullet.type = airborne;
    }

    default void collideAtLanding(Boolf<Hitboxc> collides) {
        Bullet bullet = (Bullet) this;
        // 下一次更新进来时，先检查落点的单位，再让原版处理地块和寿命。
        if (!(bullet.mover instanceof BallisticFlight.Flight flight) || !flight.landed() || !bullet.type.collides)
            return;
        float x = bullet.x, y = bullet.y, hitSize = bullet.hitSize;
        WHUnits.nearbyEnemies(bullet.team, Tmp.r1.setCentered(x, y, hitSize, hitSize), unit -> {
            if (!bullet.isAdded() || !collides.get(unit) || !unit.collides(bullet)) return;
            unit.hitbox(Tmp.r2);
            if (Tmp.r2.overlaps(Tmp.r3.setCentered(x, y, hitSize, hitSize))) {
                unit.collision(bullet, x, y);
                bullet.collision(unit, x, y);
            }
        });
    }

    default void leaveBallisticFlight() {
        Bullet bullet = (Bullet) this;
        if (!(bullet.mover instanceof BallisticFlight.Flight flight)) return;
        if (bullet.isAdded() && !Groups.isClearing && !bullet.hit && !bullet.absorbed
                && !flight.landed() && bullet.time < bullet.lifetime) {
            flight.interrupted = true;
            if (!headless) {
                BallisticFlight.drawPosition(bullet, Tmp.v5);
                interceptEffect.at(Tmp.v5.x, Tmp.v5.y, bullet.rotation(), bullet.team.color);
            }
        }
        if (flight.landingType != null) bullet.type = flight.landingType;
    }

    class Crit extends CritBulletType.CritBullet implements BallisticBullet {
        public static Crit create() {
            return Pools.obtain(Crit.class, Crit::new);
        }

        @Override
        public void add() {
            if (isAdded()) return;
            super.add();
            enterBallisticFlight();
        }

        @Override
        public void absorb() {
            if (BallisticFlight.canHitShield(this)) super.absorb();
        }

        @Override
        public void update() {
            collideAtLanding(super::collides);
            if (!isAdded()) return;
            super.update();
            if (isAdded() && mover instanceof BallisticFlight.Flight flight && flight.landed()) {
                type = flight.landingType;
            }
        }

        @Override
        public void remove() {
            leaveBallisticFlight();
            super.remove();
        }

        @Override
        public boolean collides(Hitboxc other) {
            // 跳过引擎每帧的单位碰撞，落点检查在 update() 里调用父类判定。
            return false;
        }

        @Override
        public void tileRaycast(int x1, int y1, int x2, int y2) {
            if (BallisticFlight.canHitShield(this)) super.tileRaycast(x2, y2, x2, y2);
        }
    }
}

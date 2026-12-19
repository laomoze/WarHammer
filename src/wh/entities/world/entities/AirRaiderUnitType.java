package wh.entities.world.entities;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.math.Angles;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.util.Strings;
import arc.util.Time;
import arc.util.Tmp;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.entities.Mover;
import mindustry.entities.units.WeaponMount;
import mindustry.game.Team;
import mindustry.gen.*;
import mindustry.graphics.Drawf;
import mindustry.graphics.Pal;
import mindustry.io.TypeIO;
import mindustry.type.UnitType;
import mindustry.type.Weapon;
import wh.gen.AirRaiderAI;
import wh.gen.EntityRegister;
import wh.graphics.trail.TrailF;
import wh.net.packet.AirRaidShotPacket;

import static mindustry.Vars.*;

public class AirRaiderUnitType extends TimedKillUnit{
    public float alpha = 0.01f;
    public float fadeInTime = 90f, fadeOutTime = 150f;
    public boolean end;
    public static final float reduceDamageRatio = 0.4f;
    public static final float bombSpreadForward = 28f, bombSpreadSide = 20f;
    private static final String fadePacket = "wh-air-raid-faded";

    public boolean aiIsStrafing;
    public final Vec2 aiTargetPos = new Vec2(), aiStartPos = new Vec2();
    public final Vec2 aiEndPos = new Vec2(), aiExtendPos = new Vec2();
    private boolean aborted;
    public float strikeDamageScale = 1f;
    public boolean hostileStrike;

    public static void loadClient() {
        if (netClient == null) return;
        netClient.addPacketHandler(fadePacket, value -> {
            int id = Strings.parseInt(value, -1);
            if (id < 0) return;
            // 移除通知可能先到，记下 ID，避免迟到的快照把飞机加回来。
            netClient.addRemovedEntity(id);
            if (Groups.unit.getByID(id) instanceof AirRaiderUnitType plane) plane.removeFaded();
        });
    }

    @Override
    public int classId(){
        return EntityRegister.getId(AirRaiderUnitType.class);
    }

    public boolean hasRoute() {
        return !aiExtendPos.isZero();
    }

    public void retreat() {
        end = true;
        for (WeaponMount mount : mounts) mount.shoot = false;
    }

    public void abort() {
        aborted = true;
        retreat();
    }

    @Override
    public void update(){
        if (!dead) {
            alpha = Mathf.approachDelta(alpha, end ? 0f : 1f, 1f / Math.max(1f, end ? fadeOutTime : fadeInTime));
            if (end && !net.client() && (alpha <= 0f || time + Time.delta >= lifetime)) {
                if (net.server()) Call.clientPacketReliable(fadePacket, Integer.toString(id));
                removeFaded();
                return;
            }
        }
        super.update();
    }

    private void removeFaded() {
        // 原版移除特效会留下不透明的尾迹，已淡出的飞机跳过。
        if (trail != null) trail.clear();
        remove();
    }

    private boolean hasProtection() {
        return !hostileStrike && (!(type instanceof Visual visual) || visual.protectFlight);
    }

    @Override
    public boolean targetable(Team targeter){
        return (!hasProtection() || !end && alpha >= 0.9f) && super.targetable(targeter);
    }

    @Override
    public boolean hittable(){
        return (!hasProtection() || !end && alpha >= 0.9f) && super.hittable();
    }

    @Override
    public void damage(float amount){
        super.damage(hasProtection() ? amount * (1f - reduceDamageRatio) : amount);
    }

    @Override
    public float damageMultiplier() {
        return super.damageMultiplier() * strikeDamageScale;
    }


    @Override
    public float mass() {
        return 10000000;
    }

    private void readState(Reads read, boolean withRoute) {
        int revision = read.b();
        if (revision < 1 || revision > 3) throw new IllegalArgumentException("Unsupported air raider revision");
        alpha = read.f();
        fadeOutTime = read.f();
        fadeInTime = read.f();
        end = read.bool();
        strikeDamageScale = revision >= 2 ? read.f() : 1f;
        hostileStrike = revision >= 3 && read.bool();
        if (withRoute) {
            aiIsStrafing = read.bool();
            end |= read.bool();
            TypeIO.readVec2(read, aiTargetPos);
            TypeIO.readVec2(read, aiStartPos);
            TypeIO.readVec2(read, aiEndPos);
            TypeIO.readVec2(read, aiExtendPos);
        }
    }

    private void writeState(Writes write, boolean withRoute) {
        write.b(3);
        write.f(alpha);
        write.f(fadeOutTime);
        write.f(fadeInTime);
        write.bool(end);
        write.f(strikeDamageScale);
        write.bool(hostileStrike);
        if (withRoute) {
            write.bool(aiIsStrafing);
            write.bool(end);
            TypeIO.writeVec2(write, aiTargetPos);
            TypeIO.writeVec2(write, aiStartPos);
            TypeIO.writeVec2(write, aiEndPos);
            TypeIO.writeVec2(write, aiExtendPos);
        }
    }

    @Override
    public void read(Reads read){
        super.read(read);
        readState(read, true);
    }

    @Override
    public void write(Writes write){
        super.write(write);
        writeState(write, true);
    }

    @Override
    public void readSync(Reads read){
        super.readSync(read);
        readState(read, false);
    }

    @Override
    public void writeSync(Writes write){
        super.writeSync(write);
        writeState(write, false);
    }

    public static float alphaOf(Unit unit) {
        return unit instanceof AirRaiderUnitType plane ? plane.alpha : 1f;
    }

    public static class Visual extends UnitType {
        public float fadeInTime = 90f, fadeOutTime = 150f;
        public boolean protectFlight = true;
        private final Color engineTint = new Color(), engineCoreTint = new Color();

        public Visual(String name) {
            super(name);
        }

        @Override
        public Unit create(Team team) {
            Unit unit = super.create(team);
            if (unit instanceof AirRaiderUnitType plane) {
                plane.fadeInTime = fadeInTime;
                plane.fadeOutTime = fadeOutTime;
            }
            return unit;
        }

        @Override
        public void applyColor(Unit unit) {
            super.applyColor(unit);
            Draw.alpha(alphaOf(unit));
        }

        @Override
        public void applyOutlineColor(Unit unit) {
            super.applyOutlineColor(unit);
            Draw.alpha(alphaOf(unit));
        }

        @Override
        public Color cellColor(Unit unit) {
            Color color = super.cellColor(unit);
            color.a = alphaOf(unit);
            return color;
        }

        @Override
        public void drawSoftShadow(Unit unit) {
            super.drawSoftShadow(unit, alphaOf(unit));
        }

        @Override
        public void drawShadow(Unit unit) {
            // 原版硬阴影不支持透明度，这里只改绘制，沿用地形判定。
            float e = Mathf.clamp(unit.elevation, shadowElevation, 1f) * shadowElevationScl * (1f - unit.drownTime);
            float x = unit.x + shadowTX * e, y = unit.y + shadowTY * e;
            float target = world.floorWorld(x, y).canShadow ? 1f : 0f;
            unit.shadowAlpha = unit.shadowAlpha < 0f ? target : Mathf.approachDelta(unit.shadowAlpha, target, 0.11f);
            Draw.color(Pal.shadow, Pal.shadow.a * unit.shadowAlpha * alphaOf(unit));
            Draw.rect(shadowRegion, x, y, unit.rotation - 90f);
            Draw.color();
        }

        @Override
        public void drawEngines(Unit unit) {
            float scale = useEngineElevation ? unit.elevation : 1f;
            if (scale <= 0.0001f) return;

            float alpha = alphaOf(unit);
            if (alpha <= 0f) return;
            for (UnitEngine engine : engines) {
                if (engine.getClass() != UnitEngine.class || alpha >= 1f) {
                    engine.draw(unit);
                    continue;
                }

                // 临时换成淡化后的颜色，引擎仍按原来的形状画。
                Color outer = engine.color, inner = engineColorInner;
                Color color = outer != null ? outer : engineColor != null ? engineColor : unit.team.color;
                engine.color = engineTint.set(color).a(color.a * alpha);
                engineColorInner = engineCoreTint.set(inner).a(inner.a * alpha);
                try {
                    engine.draw(unit);
                } finally {
                    engine.color = outer;
                    engineColorInner = inner;
                }
            }
            Draw.color();
        }

        @Override
        public void drawTrail(Unit unit) {
            if (unit.trail == null) unit.trail = new TrailF(trailLength);
            Color color = Tmp.c1.set(trailColor == null ? unit.team.color : trailColor);
            color.a *= alphaOf(unit);
            float scale = useEngineElevation ? unit.elevation : 1f;
            unit.trail.draw(color, (engineSize + Mathf.absin(Time.time, 2f, engineSize / 4f) * scale) * trailScl);
        }

        @Override
        public void drawLight(Unit unit) {
            if (lightRadius > 0f && state.rules.unitLight) {
                Drawf.light(unit.x, unit.y, lightRadius, lightColor, lightOpacity * alphaOf(unit));
            }
        }
    }

    public static class ARWeapon extends Weapon {
        public ARWeapon() {
        }

        public ARWeapon(String name) {
            super(name);
        }

        @Override
        public void drawOutline(Unit unit, WeaponMount mount){
            float alpha = Draw.getColor().a;
            Draw.alpha(alphaOf(unit));
            super.drawOutline(unit, mount);
            Draw.alpha(alpha);
        }

        @Override
        protected void shoot(Unit unit, WeaponMount mount, float x, float y, float rotation) {
            if (net.client()) return;
            super.shoot(unit, mount, x, y, rotation);
            if (unit instanceof AirRaiderUnitType plane && unit.controller() instanceof AirRaiderAI.Missile ai) {
                ai.fired(plane);
            }
            if (unit instanceof AirRaiderUnitType plane && unit.controller() instanceof AirRaiderAI.Bomb ai) {
                ai.fired(plane);
            }
        }

        @Override
        protected void bullet(Unit unit, WeaponMount mount, float x, float y, float angle, Mover mover) {
            if (net.client() || unit.dead || unit instanceof AirRaiderUnitType plane && plane.aborted) return;
            if (!(unit.controller() instanceof AirRaiderAI.Bomb)) {
                super.bullet(unit, mount, x, y, angle, mover);
                return;
            }
            float aimX = mount.aimX, aimY = mount.aimY;
            float offset = Mathf.range(bombSpreadForward), side = Mathf.range(bombSpreadSide);
            mount.aimX += Angles.trnsx(unit.rotation, offset, side);
            mount.aimY += Angles.trnsy(unit.rotation, offset, side);
            try {
                super.bullet(unit, mount, x, y, angle, mover);
            } finally {
                mount.aimX = aimX;
                mount.aimY = aimY;
            }
        }

        @Override
        protected void handleBullet(Unit unit, WeaponMount mount, Bullet bullet) {
            super.handleBullet(unit, mount, bullet);
            if (bullet == null) return;
            if (!net.server()) return;
            // 每发出膛时同步实际弹道，客户端不用再随机散布。
            for (int i = 0; i < unit.mounts.length; i++) {
                if (unit.mounts[i] == mount) {
                    net.send(new AirRaidShotPacket(unit, i, bullet), true);
                    break;
                }
            }
        }
    }
}

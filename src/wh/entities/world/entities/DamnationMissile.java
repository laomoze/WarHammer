package wh.entities.world.entities;

import arc.graphics.Color;
import arc.math.Angles;
import mindustry.content.Fx;
import mindustry.entities.abilities.MoveEffectAbility;
import mindustry.entities.bullet.BulletType;
import mindustry.entities.effect.MultiEffect;
import mindustry.gen.Unit;
import mindustry.graphics.Pal;
import mindustry.type.unit.MissileUnitType;
import wh.content.WHFx;
import wh.entities.DamnationAI;
import wh.graphics.LocalGlow;
import wh.graphics.WHEffectBloom;

import static mindustry.Vars.net;

public class DamnationMissile extends MissileUnitType {
    public BulletType payload, debris;
    public float startSpeed = 4f, searchRange = 640f, searchInterval = 20f;
    public float closeRange = 130f, closeTurn = 1.4f;
    public float distanceBias = 80f, turnCost = 3f;

    public DamnationMissile(String name, Color tint) {
        super(name);
        controller = unit -> new DamnationAI(this);
        health = 16000;
        speed = 12;
        accel = 0.12f;
        drag = 0.06f;
        missileAccelTime = 400f;
        rotateSpeed = 1.65f;
        hitSize = 30f;

        engineOffset = 121 / 4f;
        engineSize = 7f;
        engineColor = trailColor = tint;
        trailLength = 32;
        trailScl = 0.75f;
        drawCell = true;
        deathExplosionEffect = Fx.none;

        Color exhaust = tint.cpy().lerp(Pal.stoneGray, 0.78f);
        abilities.add(new MoveEffectAbility(0f, -engineOffset, exhaust, new MultiEffect(
                WHFx.smokeTrail,
                WHFx.hitSparkAng(21f, tint, Color.white, 3, 32f, 17f, 1.7f, 12f).baseRotation(180f)), 2f) {{
            rotateEffect = true;
        }});
    }

    @Override
    public void drawTrail(Unit unit) {
        super.drawTrail(unit);
        float offset = engineOffset * (useEngineElevation ? (1f + unit.elevation) / 2f : 1f);
        float x = unit.x - Angles.trnsx(unit.rotation, offset);
        float y = unit.y - Angles.trnsy(unit.rotation, offset);
        WHEffectBloom.trail(unit.trail, x, y, trailLength * speed, engineSize * 1.85f, trailColor, 0.95f);
        float length = engineSize * (4f + 3f * unit.vel.len() / speed);
        LocalGlow.flare(x, y, unit.rotation, length, engineSize * 1.4f, engineColor, 0.9f);
    }

    @Override
    public void killed(Unit unit) {
        super.killed(unit);
        if (net.client()) return;
        BulletType result = unit.hasTarget ? payload : debris;
        result.createNet(unit.team, unit.x, unit.y, unit.rotation, result.damage, 1f, 1f);
    }
}

package wh.entities.event.raid;

import arc.Core;
import arc.Events;
import arc.math.Angles;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.entities.bullet.BulletType;
import mindustry.game.EventType.BulletCreateEvent;
import mindustry.game.Team;
import mindustry.gen.Building;
import mindustry.world.Tile;
import wh.net.WHCall;
import wh.net.packet.AirRaidShotPacket;
import wh.net.packet.WarnHUDPacket;

import static mindustry.Vars.state;
import static mindustry.Vars.tilesize;

public final class Bombardment extends RaidTask {
    private final float damageOverride;
    private final float speedMultiplier;
    private final float spreadTiles;
    private final int baseShots;
    private final Vec2 firingPosition = new Vec2();
    private final Vec2 aimPoint = new Vec2();
    private int attemptedShots;
    private int plannedShots;
    private float[] impactPoints;
    private BulletType bullet;
    private RaidConfig.Shell shell;
    private float impactClearance;

    Bombardment(String key, float warning, float duration, String requestFlag,
                float damageOverride, float speedMultiplier, int baseShots, float spreadTiles, RaidConfig.Shell shell) {
        super(key, warning, duration, requestFlag);
        this.damageOverride = damageOverride;
        this.speedMultiplier = speedMultiplier;
        this.baseShots = baseShots;
        this.spreadTiles = spreadTiles;
        this.shell = shell;
    }

    @Override
    protected void strike(float elapsed, float duration) {
        int shotsDue = 1 + Mathf.floor(elapsed / duration * (plannedShots - 1) + 0.0001f);
        while (attemptedShots < shotsDue) {
            int index = attemptedShots++ * 2;
            float x = impactPoints[index], y = impactPoints[index + 1];
            // 预警后新建的核心和反应堆也要避开。
            if (RaidTargeting.outsideProtected(state.rules.defaultTeam, x, y, impactClearance)) {
                launchShell(bullet, attacker, firingPosition.x, firingPosition.y, x, y, damageOverride, speedMultiplier);
            }
        }
    }

    @Override
    protected WarnHUDPacket warningPacket(String timerKey, float alertSeconds) {
        WarnHUDPacket packet = new WarnHUDPacket(timerKey, "Bombardment:" + shell.name, alertSeconds, spreadTiles,
                firingPosition.x, firingPosition.y, aimPoint.x, aimPoint.y, attacker);
        packet.count = plannedShots;
        packet.impactPoints = impactPoints;
        return packet;
    }

    @Override
    boolean plan() {
        plannedShots = baseShots;
        if (shell == null) {
            int threat = ThreatLevel.getTeamThreat(state.rules.defaultTeam);
            shell = RaidConfig.shellForThreat(threat);
            plannedShots = Mathf.clamp(Mathf.round(baseShots * Mathf.sqrt(threat)), 1, RaidConfig.maxBombardmentShots);
        }
        bullet = shell.bullet.get();
        if (bullet == null) return false;
        // 保护距离包含分裂弹和逐帧误差。
        impactClearance = RaidTargeting.impactRadius(bullet) + 2f * tilesize + bullet.speed * Math.max(0.1f, speedMultiplier) * 2f;
        chooseFiringPosition();

        float searchRadius = Math.max(16f, spreadTiles) * tilesize;
        float fullSpreadClearance = impactClearance + spreadTiles * tilesize;
        Building building = RaidTargeting.focus(state.rules.defaultTeam, searchRadius, null, fullSpreadClearance);
        if (building == null) {
            building = RaidTargeting.focus(state.rules.defaultTeam, searchRadius, null, impactClearance);
        }
        if (building == null) return false;

        aimPoint.set(building.x, building.y);
        if (bullet.speed == 0f) firingPosition.set(aimPoint);
        impactPoints = new float[plannedShots * 2];
        for (int i = 0; i < impactPoints.length; i += 2) planImpact(i);
        return true;
    }

    private void chooseFiringPosition() {
        var spawnTiles = Vars.spawner == null ? null : Vars.spawner.getSpawns();
        if (spawnTiles == null || spawnTiles.isEmpty()) {
            firingPosition.set(Vars.world.unitWidth() * 0.5f, Vars.world.unitHeight() * 0.5f);
            return;
        }
        Tile spawnTile = spawnTiles.random();
        firingPosition.set(spawnTile.worldx(), spawnTile.worldy());
    }

    @Override
    protected void beginStrike() {
        int targetX = (int) (aimPoint.x / tilesize);
        int targetY = (int) (aimPoint.y / tilesize);
        WHCall.alertToastTable(-1, -1, Core.bundle.format("wh.raid.started.bombardment", RaidConfig.shellTitle(shell.name, ""), targetX, targetY));
    }

    private void planImpact(int index) {
        float spread = spreadTiles * tilesize;
        impactPoints[index] = aimPoint.x;
        impactPoints[index + 1] = aimPoint.y;
        for (int attempt = 0; attempt < 24; attempt++) {
            Tmp.v1.trns(Mathf.random(360f), Mathf.sqrt(Mathf.random()) * spread);
            float impactX = Mathf.clamp(aimPoint.x + Tmp.v1.x, 0f, Vars.world.unitWidth() - tilesize);
            float impactY = Mathf.clamp(aimPoint.y + Tmp.v1.y, 0f, Vars.world.unitHeight() - tilesize);
            if (RaidTargeting.outsideProtected(state.rules.defaultTeam, impactX, impactY, impactClearance)) {
                impactPoints[index] = impactX;
                impactPoints[index + 1] = impactY;
                return;
            }
        }
    }

    public static void launchShell(BulletType bullet, Team attacker, float sourceX, float sourceY,
                                   float impactX, float impactY, float damageOverride, float speedMultiplier) {
        float launchSpeedMultiplier = Math.max(0.1f, speedMultiplier);
        float damage = damageOverride < 0f ? bullet.damage : damageOverride;
        float x = bullet.speed == 0f ? impactX : sourceX;
        float y = bullet.speed == 0f ? impactY : sourceY;
        float angle = bullet.speed == 0f ? 0f : Angles.angle(x, y, impactX, impactY);
        float lifetime = bullet.speed == 0f ? 1f / launchSpeedMultiplier :
                Math.max(1f, Mathf.dst(x, y, impactX, impactY) / (bullet.speed * launchSpeedMultiplier)) / bullet.lifetime;
        var shot = bullet.create(null, attacker, x, y, angle, damage, launchSpeedMultiplier, lifetime, null, null, impactX, impactY);
        if (shot == null) return;
        Events.fire(new BulletCreateEvent().set(shot));
        if (Vars.net.server()) Vars.net.send(new AirRaidShotPacket(shot), true);
        if (bullet.speed > 0f) bullet.shootEffect.at(x, y, angle, attacker.color);
    }

}

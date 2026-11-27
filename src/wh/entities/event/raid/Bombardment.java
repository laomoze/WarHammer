package wh.entities.event.raid;

import arc.Core;
import arc.math.Angles;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.entities.bullet.BulletType;
import mindustry.game.Team;
import mindustry.gen.Building;
import mindustry.gen.Call;
import mindustry.world.Tile;
import wh.net.WHCall;

import static mindustry.Vars.state;
import static mindustry.Vars.tilesize;

final class Bombardment extends RaidTask {
    private final float damage, speed, inaccuracy;
    private final int count;
    private int raidCounter, threatLevel = 1;
    private BulletType bullet;
    private RaidShell shell;
    private float impactClearance;
    private boolean planned;

    private final Vec2 source = new Vec2();
    private final Vec2 target = new Vec2();

    Bombardment(String key, float warning, float duration, String requestFlag, float damage, float speed, int count, float inaccuracy) {
        super(key, warning, duration, requestFlag);
        this.damage = damage;
        this.speed = speed;
        this.count = count;
        this.inaccuracy = inaccuracy;
    }

    @Override
    protected void strike(float elapsed, float duration) {
        int totalShots = Mathf.round(elapsed / duration * Math.min(128f, count * threatScl()));
        while (raidCounter < totalShots) {
            raidCounter++;
            createBullet();
        }
    }

    @Override
    protected void showAlert(String timerKey, float alertSeconds) {
        if (!plan()) return;
        raidCounter = 0;
        WHCall.warnHudPacket(timerKey, shell.alertText(), alertSeconds, inaccuracy, source.x, source.y, target.x, target.y);
    }

    boolean plan() {
        if (planned) return true;
        threatLevel = ThreatLevel.getTeamThreat(state.rules.defaultTeam);
        shell = RaidShell.forThreat(threatLevel);
        bullet = shell.bullet();
        // Include fragment travel and a small allowance for discrete simulation steps.
        impactClearance = RaidTargeting.impactRadius(bullet) + 2f * tilesize + bullet.speed * Math.max(0.1f, speed) * 2f;
        if (Vars.spawner != null) {
            var spawns = Vars.spawner.getSpawns();
            if (spawns != null && !spawns.isEmpty()) {
                Tile tile = spawns.random();
                source.set(tile.worldx(), tile.worldy());
            } else {
                source.set(Vars.world.unitWidth() * 0.5f, Vars.world.unitHeight() * 0.5f);
            }
        } else {
            source.set(Vars.world.unitWidth() * 0.5f, Vars.world.unitHeight() * 0.5f);
        }

        float range = Math.max(16f, inaccuracy) * tilesize;
        Building building = RaidTargeting.focus(state.rules.defaultTeam, range, null, impactClearance + inaccuracy * tilesize);
        if (building == null) building = RaidTargeting.focus(state.rules.defaultTeam, range, null, impactClearance);
        if (building == null) return false;
        target.set(building.x, building.y);
        return planned = true;
    }

    private float threatScl() {
        return Mathf.sqrt(threatLevel);
    }

    static BulletType shellForThreat(int threat) {
        return RaidShell.forThreat(threat).bullet();
    }

    @Override
    protected void showLabel() {
        WHCall.alertToastTable(-1, -1, Core.bundle.format("wh.raid.started.bombardment", shell.title(""), (int) (target.x / tilesize), (int) (target.y / tilesize)));
    }

    private void createBullet() {
        if (bullet == null) return;

        float spread = Math.max(0f, inaccuracy) * tilesize;
        float sx = source.x;
        float sy = source.y;
        float tx = target.x, ty = target.y;
        boolean safe = false;
        for (int attempt = 0; attempt < 24; attempt++) {
            Tmp.v1.trns(Mathf.random(360f), Mathf.sqrt(Mathf.random()) * spread);
            tx = Mathf.clamp(target.x + Tmp.v1.x, 0f, Vars.world.unitWidth() - tilesize);
            ty = Mathf.clamp(target.y + Tmp.v1.y, 0f, Vars.world.unitHeight() - tilesize);
            if (RaidTargeting.outsideProtected(state.rules.defaultTeam, tx, ty, impactClearance)) {
                safe = true;
                break;
            }
        }
        // New cores/reactors can suppress shots, but never move them outside the warning.
        if (!safe) return;
        float dst = Mathf.dst(sx, sy, tx, ty);
        float ang = Angles.angle(sx, sy, tx, ty);

        float speedScl = Math.max(0.1f, speed);
        float lifetimeScl = dst / Math.max(0.0001f, bullet.speed * bullet.lifetime * speedScl);
        float dmg = damage < 0f ? bullet.damage : damage;

        Team shootTeam = state.rules.waveTeam;
        if (shootTeam == null) shootTeam = state.rules.defaultTeam;
        if (shootTeam == null) return;

        Call.createBullet(bullet, shootTeam, sx, sy, ang, dmg, speedScl, lifetimeScl);
        bullet.shootEffect.at(sx, sy, ang, shootTeam.color);
    }

}

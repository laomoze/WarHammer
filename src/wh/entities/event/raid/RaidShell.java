package wh.entities.event.raid;

import arc.Core;
import mindustry.entities.bullet.BulletType;
import wh.content.WHBullets;
import wh.content.WHBulletsOther;

/**
 * The selected projectile and its UI name travel together through the warning.
 */
public enum RaidShell {
    howitzer, incendiary, heavyExplosive;

    public static RaidShell forThreat(int threat) {
        return threat <= 3 ? howitzer : threat <= 6 ? incendiary : heavyExplosive;
    }

    public BulletType bullet() {
        return switch (this) {
            case howitzer -> WHBulletsOther.RaiderBullet1;
            case incendiary -> WHBullets.raidIncendiaryShell;
            case heavyExplosive -> WHBullets.raidBulletType;
        };
    }

    public String title(String side) {
        return Core.bundle.get("wh.raid.shell." + name() + side);
    }

    public String alertText() {
        return "Bombardment:" + name();
    }

    /**
     * Legacy warnings without projectile metadata keep the generic bombardment name.
     */
    public static RaidShell fromAlert(String text) {
        for (RaidShell shell : values()) if (shell.alertText().equalsIgnoreCase(text)) return shell;
        return null;
    }
}

package wh.content;

import arc.Events;
import mindustry.entities.abilities.Ability;
import mindustry.game.EventType.BuildingBulletDestroyEvent;
import mindustry.game.EventType.UnitBulletDestroyEvent;
import mindustry.game.EventType.UnitDestroyEvent;
import mindustry.gen.Bullet;
import mindustry.gen.Healthc;
import mindustry.gen.Teamc;
import mindustry.gen.Unit;
import wh.entities.WHUnits;
import wh.entities.abilities.AllyDeathListener;
import wh.entities.abilities.BulletKillListener;
import wh.entities.world.Psy.PsychicRequiemBlock;
import wh.gen.RevengeUnit;

public class WHEvents{
    private static float allyDeathRange;

    public static void load(){
        registerBulletKillEvents();
        registerAllyDeathEvents();
    }

    public static void registerBulletKillEvents(){
        Events.on(UnitBulletDestroyEvent.class, e -> {
            handleBulletKill(e.bullet, e.unit);
        });

        Events.on(BuildingBulletDestroyEvent.class, e -> {
            handleBulletKill(e.bullet, e.build);
        });
    }

    public static void handleBulletKill(Bullet bullet, Healthc target){
        if(bullet == null || target == null){
            return;
        }

        if(bullet.owner instanceof RevengeUnit u){
            if(target.maxHealth() > u.RECOVERY_HEALTH &&
            target instanceof Teamc teamc &&
            teamc.team() != u.team &&
            u.surroundBullets.size < u.MAX_BULLET){
                u.createBullet();
            }
        }

        if(bullet.owner instanceof Unit unit){
            for(Ability ability : unit.abilities){
                if(ability instanceof BulletKillListener listener){
                    listener.onBulletKill(unit, target, bullet);
                }
            }
        }
    }

    public static void registerAllyDeathEvents(){
        Events.on(UnitDestroyEvent.class, e -> {
            handleAllyDeath(e.unit);
            PsychicRequiemBlock.handleUnitDeath(e.unit);
        });
    }

    public static void registerAllyDeathRange(float range) {
        allyDeathRange = Math.max(allyDeathRange, range);
    }

    public static void handleAllyDeath(Unit deadAlly){
        if (deadAlly == null || allyDeathRange <= 0f) {
            return;
        }

        WHUnits.nearby(deadAlly.team, deadAlly.x, deadAlly.y, allyDeathRange, unit -> {
            if(unit == deadAlly || unit.dead || !unit.isValid() || unit.team != deadAlly.team){
                return;
            }

            for(Ability ability : unit.abilities){
                if(ability instanceof AllyDeathListener listener){
                    listener.onAllyDeath(unit, deadAlly);
                }
            }
        });
    }
}

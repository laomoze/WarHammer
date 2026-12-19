package wh.entities.world.blocks.defense.turrets;

import arc.struct.ObjectIntMap;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Building;
import mindustry.gen.Teamc;
import mindustry.type.Item;

public class SingleAmmoTurret extends WHItemTurret {
    private final ObjectIntMap<Item> ammoUnits = new ObjectIntMap<>();

    public SingleAmmoTurret(String name) {
        super(name);
        maxAmmo = ammoPerShot = 1;
        displayAmmoMultiplier = false;
    }

    public void singleAmmo(Item item, BulletType bullet, int cost) {
        if (cost <= 0) throw new IllegalArgumentException(name + ": " + item.name + " cost=" + cost);

        // 容量取各消耗量的最小公倍数，已有弹药按同一比例换算。
        int gcd = maxAmmo, rest = cost;
        while (rest != 0) {
            int next = gcd % rest;
            gcd = rest;
            rest = next;
        }
        int scale = cost / gcd;
        if (scale > Short.MAX_VALUE / maxAmmo) {
            throw new IllegalArgumentException(name + ": ammo capacity exceeds save limit for " + item.name);
        }
        if (scale > 1) {
            maxAmmo = ammoPerShot = maxAmmo * scale;
            for (Item other : ammoTypes.keys()) {
                ammoUnits.put(other, ammoUnits.get(other, 0) * scale);
            }
        }
        ammoTypes.put(item, bullet);
        ammoUnits.put(item, maxAmmo / cost);
    }

    public class SingleAmmoTurretBuild extends ItemTurretBuild {
        @Override
        public int acceptStack(Item item, int amount, Teamc source) {
            if (!ammo.isEmpty() && getAmmoContent() != item) return 0;
            int units = ammoUnits.get(item, 0);
            return units == 0 ? 0 : Math.min(amount, (maxAmmo - totalAmmo) / units);
        }

        @Override
        public boolean acceptItem(Building source, Item item) {
            return acceptStack(item, 1, source) == 1;
        }

        @Override
        public void handleItem(Building source, Item item) {
            if (!acceptItem(source, item)) return;
            int amount = totalAmmo + ammoUnits.get(item, 0);
            // 首次装填交给原版创建 ItemEntry 并触发补给事件。
            if (ammo.isEmpty()) super.handleItem(source, item);
            ammo.peek().amount = totalAmmo = amount;
        }
    }
}

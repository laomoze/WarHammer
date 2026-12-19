package wh.ai;

import arc.func.Boolf;
import arc.math.Angles;
import arc.math.Mathf;
import arc.math.geom.Geometry;
import arc.math.geom.Geometry.Raycaster;
import arc.math.geom.Point2;
import arc.math.geom.Vec2;
import arc.struct.BinaryHeap;
import arc.struct.IntSeq;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.ai.Pathfinder;
import mindustry.ai.Pathfinder.Flowfield;
import mindustry.ai.types.GroundAI;
import mindustry.async.PhysicsProcess;
import mindustry.core.World;
import mindustry.entities.Damage;
import mindustry.game.Team;
import mindustry.gen.Building;
import mindustry.gen.PathTile;
import mindustry.gen.Teamc;
import mindustry.gen.Unit;
import mindustry.type.Weapon;
import mindustry.world.Tile;
import mindustry.world.blocks.storage.CoreBlock;
import mindustry.world.blocks.storage.CoreBlock.CoreBuild;
import wh.entities.WHUnits;

import static mindustry.Vars.*;

public class WHGroundAI extends GroundAI {
    private static final int interval = 30, probeTiles = 9;
    private static final float arrive = 0.85f, stallLimit = 360f;

    private static final IntSeq probe = new IntSeq(), detour = new IntSeq(), through = new IntSeq();
    private static final LocalPath search = new LocalPath();

    private final IntSeq route = new IntSeq(8);
    private final TargetSpread targets = new TargetSpread();
    private final Boolf<Unit> neighbor = this::checkNeighbor;
    private final Vec2 march = new Vec2();
    private int forwardX, forwardY, neighbors;
    private float side, pace;
    private Building marchCore;
    private Building block, failed;
    private Team team, blockTeam;
    private Tile gate, stop, exit, opening;
    private int stopSize;
    private float checkTime, failTime, stallTime, lowHealth;
    private boolean failedBreach;

    @Override
    public void init() {
        clearRoute(false);
        opening = null;
        team = unit.team;
        marchCore = null;
        march.setZero();
        checkTime = Mathf.mod(unit.id, interval);
        failed = null;
        failTime = 0f;
    }

    @Override
    public void updateUnit() {
        if (team != unit.team) init();
        checkTime -= Time.delta;
        if (failed != null && (failTime -= Time.delta) <= 0f) failed = null;

        if (!unit.isGrounded()) {
            opening = null;
            marchCore = null;
            march.setZero();
            clearRoute(false);
        } else if (exit != null && !passable(exit, null)) {
            clearRoute(false);
            checkTime = 0f;
        } else if (block != null) {
            boolean open = passable(gate, null);
            if (open || gate.build != block || block.team != blockTeam || !block.isValid() || (stop != null && !breakable(block))) {
                clearRoute(open && stop != null);
                checkTime = 0f;
            }
        }

        if (!route.isEmpty() && checkTime <= 0f && !routeValid()) clearRoute(false);

        if (!route.isEmpty()) {
            if (stop != null && block.health < lowHealth - 0.01f) {
                lowHealth = block.health;
                if (attacking()) stallTime = 0f;
            }
            if ((stallTime += Time.delta) >= stallLimit) {
                failed = block;
                failedBreach = stop != null;
                failTime = 180f;
                clearRoute(false);
                checkTime = 0f;
            }
        }

        super.updateUnit();
        if (!route.isEmpty() && checkTime <= 0f) checkTime = interval;
    }

    @Override
    public void updateMovement() {
        if (attacking()) {
            unit.approach(vec.setZero());
            unit.lookAt(block);
            return;
        }
        Teamc chosen = target;
        super.updateMovement();
        if (chosen != null && target != chosen && target instanceof CoreBuild
                && targets.usable(unit, chosen, unit.x, unit.y, unit.range(), unit.type.targetAir, unit.type.targetGround)) {
            for (var mount : unit.mounts) {
                Weapon weapon = mount.weapon;
                if (mount.target != target || !weapon.controllable || !weapon.aiControllable || !weapon.bullet.collidesGround)
                    continue;
                float angle = unit.rotation - 90f;
                float mountX = unit.x + Angles.trnsx(angle, weapon.x, weapon.y);
                float mountY = unit.y + Angles.trnsy(angle, weapon.x, weapon.y);
                if (targets.usable(unit, chosen, mountX, mountY, weapon.range(), weapon.bullet.collidesAir, true))
                    mount.target = chosen;
            }
            target = chosen;
        }
    }

    @Override
    public void updateWeapons() {
        if (attacking()) {
            target = block;
            for (var mount : unit.mounts) {
                if (canShootBlock(mount.weapon)) mount.target = block;
            }
        }
        super.updateWeapons();
    }

    @Override
    public boolean retarget() {
        return !attacking() && super.retarget();
    }

    Teamc mainTarget() {
        return target;
    }

    @Override
    public Teamc findMainTarget(float x, float y, float range, boolean air, boolean ground) {
        return targets.main(unit, target(x, y, range, air, ground), x, y, range, air, ground);
    }

    @Override
    public Teamc findTarget(float x, float y, float range, boolean air, boolean ground) {
        if (targets.usable(unit, target, x, y, range, air, ground)) return target;
        return targets.mount(unit, target(x, y, range, air, ground), x, y, range, air, ground);
    }

    @Override
    public void pathfind(int pathTarget, boolean stopAtTargetTile, boolean avoidance) {
        if (pathTarget != Pathfinder.fieldCore || unit.type.flowfieldPathType != Pathfinder.costGround || !unit.isGrounded()) {
            opening = null;
            marchCore = null;
            march.setZero();
            super.pathfind(pathTarget, stopAtTargetTile, avoidance);
            return;
        }

        Tile from = unit.tileOn();
        if (from == null) return;
        if (avoidance) {
            marchCore = null;
            march.setZero();
        }
        if (route.isEmpty() && checkTime <= 0f) {
            checkTime = interval;
            opening = null;
            Flowfield field = pathfinder.getField(unit.team, Pathfinder.costGround, pathTarget);
            march.setZero();
            if (avoidance || !formLine(from, field)) plan(from, field);
        }

        if (!march.isZero()) {
            if (marchCore.isValid() && marchCore.team != team && passable(world.tile(from.x + forwardX, from.y + forwardY), null)) {
                unit.movePref(vec.set(march).scl(prefSpeed()));
                return;
            }
            march.setZero();
            checkTime = 0f;
        }

        if (!route.isEmpty()) {
            while (route.size > stopSize) {
                Tile next = world.tile(route.peek());
                if (!passable(next, null)) break;
                Tile after = route.size > stopSize + 1 ? world.tile(route.get(route.size - 2)) : stop;
                boolean straight = next == from && passable(after, null)
                        && ((next.x == after.x && Math.abs(unit.x - next.worldx()) <= arrive)
                        || (next.y == after.y && Math.abs(unit.y - next.worldy()) <= arrive));
                if (!straight && !reached(next)) break;
                route.pop();
                stallTime = 0f;
            }

            Tile next = route.size > stopSize ? world.tile(route.peek()) : stop;
            if (passable(next, null)) {
                int[] occupied = avoidance && unit.collisionLayer() == PhysicsProcess.layerGround ? Vars.avoidance.getAvoidance() : null;
                int priority = Integer.MAX_VALUE - unit.id;
                if (next != from && occupied != null && occupied[next.array()] > priority) {
                    if (checkTime <= 0f) {
                        int join = Math.max(stopSize, route.size - 4);
                        Tile goal = join == stopSize && stop != null ? stop : world.tile(route.get(join));
                        if (search.find(this, from, goal, null, detour, occupied) > 0) {
                            route.truncate(join);
                            route.addAll(detour);
                            next = world.tile(route.peek());
                        }
                    }
                    if (occupied[next.array()] > priority) {
                        unit.approach(vec.setZero());
                        return;
                    }
                }
                if (!reached(next)) {
                    vec.set(next.worldx(), next.worldy()).sub(unit);
                    float angle = vec.angle();
                    if (!unit.type.omniMovement && !Angles.within(unit.rotation, angle, 8f)) {
                        unit.approach(vec.setZero());
                        unit.lookAt(angle);
                    } else {
                        unit.movePref(vec.limit(prefSpeed()));
                    }
                }
                return;
            }

            clearRoute(false);
            checkTime = interval;
        }

        if (opening != null && unit.within(opening, tilesize * 2.5f) && !isOpening(opening)) opening = null;
        if (opening != null && unit.within(opening, tilesize * 2.5f)) {
            Tile next = pathfinder.getField(team, Pathfinder.costGround, pathTarget).getNextTile(from);
            if (next != from && passable(next, null) && (next.x == from.x || next.y == from.y)) {
                vec.set(next.worldx(), next.worldy()).sub(unit);
                unit.lookAt(vec.angle());
                float speed = prefSpeed();
                if (next == opening && unit.vel.len2() <= speed * speed) {
                    enterOpening(from.y == next.y, speed);
                } else {
                    unit.approach(vec.limit(speed));
                }
                return;
            }
        }
        super.pathfind(pathTarget, stopAtTargetTile, avoidance);
    }

    private boolean isOpening(Tile tile) {
        return passable(tile, null) && ((!passable(tile.nearby(0), null) && !passable(tile.nearby(2), null))
                || (!passable(tile.nearby(1), null) && !passable(tile.nearby(3), null)));
    }

    private void enterOpening(boolean horizontal, float speed) {
        // 车身两侧各剩 0.1。先对中，扣掉本帧已走的距离后再进门。
        float step = speed * Time.delta - unit.dst(unit.lastX, unit.lastY);
        unit.vel.setZero();
        if (step <= 0f) return;
        float offset = Mathf.clamp(horizontal ? vec.y : vec.x, -step, step);
        if (offset != 0f) unit.move(horizontal ? 0f : offset, horizontal ? offset : 0f);
        step -= Math.abs(offset);
        if (step <= 0f) return;
        float forward = Mathf.clamp(horizontal ? vec.x : vec.y, -step, step);
        unit.move(horizontal ? forward : 0f, horizontal ? 0f : forward);
    }

    private boolean formLine(Tile from, Flowfield field) {
        if (!field.hasCompleteWeights() || field.resolution != 1 || state.rules.randomWaveAI
                || (state.rules.waves && team == state.rules.defaultTeam)) return false;
        Building core = unit.closestEnemyCore();
        if (core == null) return false;
        float dx = core.x - unit.x, dy = core.y - unit.y;
        // 锁定八方向中的一个，避免两翼每次重算都朝中心拐。
        if (core != marchCore) {
            marchCore = core;
            forwardX = Math.abs(dx) < Math.abs(dy) * 0.6f ? 0 : Mathf.sign(dx);
            forwardY = Math.abs(dy) < Math.abs(dx) * 0.6f ? 0 : Mathf.sign(dy);
        }
        float ahead = dx * forwardX + dy * forwardY;
        float across = dy * forwardX - dx * forwardY;
        if (ahead <= Math.max(unit.range() * 0.8f, Math.abs(across) * 0.65f)) {
            marchCore = null;
            return false;
        }

        neighbors = 0;
        side = 0f;
        pace = 1f;
        float radius = unit.hitSize * 2f;
        WHUnits.nearbyCheck(team, unit.x - radius, unit.y - radius, radius * 2f, radius * 2f, neighbor);
        if (neighbors == 0) {
            marchCore = null;
            return false;
        }

        // 窄道、死路和转角交还给流场；整排墙按各自正前方估算拆绕成本。
        probe.clear();
        Tile end = from;
        int barrier = -1;
        for (int step = 0; step < probeTiles; step++) {
            Tile next = world.tile(end.x + forwardX, end.y + forwardY);
            if (next == null) return false;
            if (barrier < 0) {
                if (forwardX != 0 && forwardY != 0 && (!passable(world.tile(next.x, end.y), null)
                        || !passable(world.tile(end.x, next.y), null))) return false;
                Tile left = world.tile(next.x - forwardY, next.y + forwardX);
                Tile right = world.tile(next.x + forwardY, next.y - forwardX);
                if (!passable(next, null)) {
                    if (!breakable(next.build) || passable(left, null) || passable(right, null)) return false;
                    barrier = step;
                } else if (!passable(left, null) || !passable(right, null)) {
                    return false;
                }
            }
            probe.add(next.pos());
            end = next;
        }
        int weight = field.completeWeights[end.array()];
        if (weight < 0 || weight >= field.completeWeights[from.array()]) return false;
        if (barrier >= 0) {
            planBarrier(from, field, barrier, false);
            return !route.isEmpty();
        }

        float shift = Mathf.clamp(side, -0.32f, 0.32f);
        march.set(forwardX - forwardY * shift, forwardY + forwardX * shift).setLength(pace);
        return true;
    }

    private boolean checkNeighbor(Unit other) {
        if (other == unit || other.dead || !other.isGrounded() || !(other.controller() instanceof WHGroundAI))
            return false;
        float dx = other.x - unit.x, dy = other.y - unit.y;
        float space = (unit.hitSize + other.hitSize) * 0.8f;
        float distance = dx * dx + dy * dy;
        if (distance > space * space * 2f) return false;
        float scale = forwardX != 0 && forwardY != 0 ? 0.70710677f : 1f;
        float lateral = (dy * forwardX - dx * forwardY) * scale;
        float ahead = (dx * forwardX + dy * forwardY) * scale;
        if (ahead > 0f && ahead < space && Math.abs(lateral) < space * 0.5f) {
            pace = Math.min(pace, 0.55f + 0.45f * ahead / space);
        }
        side -= lateral / space * (1f - distance / (space * space * 2f));
        return ++neighbors >= 12;
    }

    private void plan(Tile from, Flowfield field) {
        if (!field.hasCompleteWeights() || field.resolution != 1 || prefSpeed() <= 0f) return;
        unit.hitboxTile(Tmp.r1);
        if (Tmp.r1.width > tilesize || Tmp.r1.height > tilesize) return;

        probe.clear();
        Tile end = from;
        for (int step = 0; step < probeTiles; step++) {
            Tile next = field.getNextTile(end);
            if (next == end) break;
            if (opening == null && (next.x == end.x || next.y == end.y)
                    && PathTile.nearSolid(pathfinder.get(next.x, next.y)) && isOpening(next)) {
                opening = next;
            }
            if (next.x != end.x && next.y != end.y) {
                Tile side = world.tile(next.x, end.y);
                if (passable(side, null)) side = world.tile(end.x, next.y);
                if (!passable(side, null)) probe.add(side.pos());
            }
            probe.add(next.pos());
            end = next;
        }

        int index = firstBlock();
        boolean shortcut = index == -1;
        if (shortcut) {
            if (end == from || state.rules.randomWaveAI || (state.rules.waves && unit.team == state.rules.defaultTeam))
                return;
            Building core = unit.closestEnemyCore();
            if (core == null || Angles.angleDist(from.angleTo(end), from.angleTo(core)) < 15f) return;

            vec.set(core).sub(from.worldx(), from.worldy()).limit(probeTiles * tilesize);
            probe.clear();
            World.raycast(from.x, from.y, World.toTile(from.worldx() + vec.x), World.toTile(from.worldy() + vec.y), (tileX, tileY) -> {
                probe.add(Point2.pack(tileX, tileY));
                return false;
            });
            index = firstBlock();
            if (index == -1) return;
        }

        planBarrier(from, field, index, shortcut);
    }

    private void planBarrier(Tile from, Flowfield field, int index, boolean shortcut) {
        Tile barrier = world.tile(probe.get(index));
        if (barrier == null || barrier.build == null || unit.canPass(barrier.x, barrier.y)) return;
        Building building = barrier.build;
        Tile exit = null, last = null;
        boolean moreWalls = false, canClear = true;
        for (int step = index; step < probe.size; step++) {
            Tile tile = world.tile(probe.get(step));
            if (tile == null) break;
            if (tile.build == building && !moreWalls) {
                last = tile;
            } else if (passable(tile, null)) {
                exit = tile;
                break;
            } else if (!shortcut && tile.build != null) {
                // 后面的墙不能拆，也要继续找绕路的出口。
                moreWalls = true;
                canClear = canClear && breakable(tile.build) && passable(tile, tile.build);
            } else {
                return;
            }
        }
        if (exit == null && (!moreWalls || !canClear)) return;
        if (shortcut && (field.completeWeights[exit.array()] < 0 || field.completeWeights[exit.array()] >= field.completeWeights[from.array()]))
            return;

        float speed = prefSpeed();
        boolean retryDetour = building != failed || failedBreach;
        int around = retryDetour && exit != null ? search.find(this, from, exit, null, detour, null) : -1;
        // 搜索超出范围时，原流场还能继续走就先沿用。
        boolean blocked = !shortcut && (!retryDetour || exit == null || !search.limited || index <= 1);
        float limit = around >= 0 ? around * tilesize / speed - 10f : blocked ? Float.POSITIVE_INFINITY : 0f;
        if (limit > 0f && breakable(building) && (building != failed || !failedBreach)) {
            if (exit != null && tryBreach(from, exit, exit, barrier, limit, speed)) return;
            // 拆掉第一堵墙仍走不通时，优先走已经找到的绕路。
            if (moreWalls && canClear && around < 0 && tryBreach(from, last, exit, barrier, limit, speed)) return;
        }

        if (!shortcut && around >= 0) setRoute(barrier, exit, detour, null, 0);
    }

    private boolean tryBreach(Tile from, Tile goal, Tile exit, Tile barrier, float limit, float speed) {
        Building building = barrier.build;
        int across = search.find(this, from, goal, building, through, null);
        if (across < 1) return false;

        Tile firing = null;
        int firingSize = 0;
        float fireLimit = limit - across * tilesize / speed;
        Raycaster blockedShot = blockedShot(building);
        for (int step = through.size; step >= 0; step--) {
            Tile tile = step == through.size ? from : world.tile(through.get(step));
            if (!passable(tile, null)) {
                if (firing == null) return false;
                setRoute(barrier, exit, through, firing, firingSize);
                return true;
            }

            float time = breakTime(building, tile);
            if (time < fireLimit && !World.raycast(tile.x, tile.y, building.tileX(), building.tileY(), blockedShot)) {
                fireLimit = time;
                firing = tile;
                firingSize = step;
            }
        }
        return false;
    }

    private boolean routeValid() {
        if (stop != null && (!passable(stop, null) || World.raycast(stop.x, stop.y, block.tileX(), block.tileY(), blockedShot(block))))
            return false;
        for (int index = 0; index < route.size; index++) {
            if (!passable(world.tile(route.get(index)), index < stopSize ? block : null)) return false;
        }
        return true;
    }

    private Raycaster blockedShot(Building building) {
        return (tileX, tileY) -> {
            Tile tile = world.tile(tileX, tileY);
            return tile == null || (tile.solid() && tile.build != building);
        };
    }

    private int firstBlock() {
        for (int index = 0; index < probe.size; index++) {
            if (!passable(world.tile(probe.get(index)), null)) return index;
        }
        return -1;
    }

    private boolean passable(Tile tile, Building removed) {
        return tile != null && !tile.floor().solid && !tile.floor().isDeep() && !tile.floor().damages()
                && ((removed != null && tile.build == removed) || unit.canPass(tile.x, tile.y));
    }

    private boolean breakable(Building building) {
        return building != null && building.isValid() && building.team != unit.team
                && (building.team != Team.derelict || state.rules.coreCapture)
                && building.block.destructible && building.block.targetable && !building.block.privileged
                && !(building.block instanceof CoreBlock) && building.isDiscovered(unit.team)
                && (unit.type.targetUnderBlocks || !building.block.underBullets) && unit.type.targetGround;
    }

    private boolean canShootBlock(Weapon weapon) {
        var bullet = weapon.bullet;
        return weapon.controllable && weapon.aiControllable && !weapon.noAttack && weapon.minShootVelocity <= 0f
                && bullet.collidesGround && bullet.collidesTiles && !bullet.killShooter && bullet.buildingDamageMultiplier > 0f;
    }

    private float breakTime(Building building, Tile tile) {
        float damageScale = unit.damageMultiplier() * state.rules.unitDamage(unit.team);
        if (damageScale <= 0f || unit.reloadMultiplier <= 0f) return Float.POSITIVE_INFINITY;

        float angle = tile.angleTo(building) - 90f;
        float damagePerTick = 0f, reload = Float.POSITIVE_INFINITY;
        for (var mount : unit.mounts) {
            Weapon weapon = mount.weapon;
            if (!canShootBlock(weapon)) continue;
            float mountX = tile.worldx() + Angles.trnsx(angle, weapon.x, weapon.y);
            float mountY = tile.worldy() + Angles.trnsy(angle, weapon.x, weapon.y);
            float distance = building.dst(mountX, mountY), half = building.hitSize() / 2f;
            if (distance > weapon.range() + half || distance + half <= weapon.shootY) continue;

            var bullet = weapon.bullet;
            float damage = bullet.damage * damageScale * bullet.buildingDamageMultiplier;
            if (!bullet.pierceArmor) {
                damage = Damage.applyArmor(damage, building.block.armor * bullet.armorMultiplier * bullet.blockArmorMultiplier);
            }
            if (bullet.splashDamageRadius > 0f)
                damage += bullet.splashDamage * damageScale * bullet.buildingDamageMultiplier;
            if (damage <= 0f) continue;

            damagePerTick += damage * weapon.shoot.shots * unit.reloadMultiplier / Math.max(1f, weapon.reload);
            reload = Math.min(reload, mount.reload / unit.reloadMultiplier + weapon.shoot.firstShotDelay);
        }

        return damagePerTick <= 0f ? Float.POSITIVE_INFINITY : reload + building.health * state.rules.blockHealth(building.team) / damagePerTick;
    }

    private boolean attacking() {
        return stop != null && route.size == stopSize && reached(stop);
    }

    private boolean reached(Tile tile) {
        return tile != null && unit.within(tile.worldx(), tile.worldy(), arrive);
    }

    private void setRoute(Tile barrier, Tile exit, IntSeq path, Tile firing, int firingSize) {
        opening = null;
        gate = barrier;
        this.exit = exit;
        block = barrier.build;
        blockTeam = block.team;
        stop = firing;
        stopSize = firingSize;
        lowHealth = block.health;
        stallTime = 0f;
        route.addAll(path);
    }

    private void clearRoute(boolean keepPath) {
        if (stop != null) {
            if (target == block) target = null;
            for (var mount : unit.mounts) {
                if (mount.target == block) {
                    mount.target = null;
                    mount.shoot = false;
                }
            }
            targetInvalidated();
        }
        block = null;
        gate = stop = exit = null;
        stopSize = 0;
        stallTime = 0f;
        if (!keepPath) route.clear();
    }

    private static class LocalPath {
        private static final int radius = 12, width = radius * 2 + 1, maxVisits = 192;

        private final BinaryHeap<Step> open = new BinaryHeap<>(width * width, false);
        private final Step[] steps = new Step[width * width];
        private int searchId;
        boolean limited;

        LocalPath() {
            for (int index = 0; index < steps.length; index++) steps[index] = new Step();
        }

        int find(WHGroundAI ai, Tile from, Tile goal, Building removed, IntSeq out, int[] occupied) {
            out.clear();
            limited = false;
            if (!ai.passable(goal, removed) || !ai.passable(from, null)) return -1;
            if (occupied != null && occupied[goal.array()] > Integer.MAX_VALUE - ai.unit.id) return -1;

            int baseX = from.x - radius, baseY = from.y - radius;
            open.clear();
            searchId++;
            Step start = steps[radius + radius * width];
            start.set(from.x, from.y, searchId, 0, null);
            open.add(start, 0f);

            // 只走相邻正交格，车身可以沿格子中心穿过一格宽的路。
            for (int visit = 0; visit < maxVisits && !open.isEmpty(); visit++) {
                Step current = open.pop();
                current.closed = true;
                if (current.tileX == goal.x && current.tileY == goal.y) {
                    for (Step step = current; step.parent != null; step = step.parent)
                        out.add(Point2.pack(step.tileX, step.tileY));
                    return current.cost;
                }

                for (var offset : Geometry.d4) {
                    int tileX = current.tileX + offset.x, tileY = current.tileY + offset.y;
                    int localX = tileX - baseX, localY = tileY - baseY;
                    if (localX < 0 || localX >= width || localY < 0 || localY >= width) {
                        if (!limited) limited = ai.passable(world.tile(tileX, tileY), removed);
                        continue;
                    }
                    Step next = steps[localX + localY * width];
                    int cost = current.cost + 1;
                    boolean seen = next.search == searchId;
                    if (seen && (next.closed || next.cost <= cost)) continue;
                    if (!seen) {
                        Tile tile = world.tile(tileX, tileY);
                        if (!ai.passable(tile, removed) || (occupied != null && occupied[tile.array()] > Integer.MAX_VALUE - ai.unit.id))
                            continue;
                    }
                    int left = Math.abs(goal.x - tileX) + Math.abs(goal.y - tileY);
                    next.set(tileX, tileY, searchId, cost, current);
                    float score = cost + left * 1.001f;
                    if (seen) open.setValue(next, score);
                    else open.add(next, score);
                }
            }
            limited |= !open.isEmpty();
            return -1;
        }
    }

    private static class Step extends BinaryHeap.Node {
        int tileX, tileY, search, cost;
        boolean closed;
        Step parent;

        Step() {
            super(0f);
        }

        void set(int tileX, int tileY, int search, int cost, Step parent) {
            this.tileX = tileX;
            this.tileY = tileY;
            this.search = search;
            this.cost = cost;
            this.parent = parent;
            closed = false;
        }
    }
}

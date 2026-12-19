package wh.entities.event.raid;

import arc.math.Angles;
import arc.math.geom.Vec2;
import arc.util.Time;
import mindustry.content.Blocks;
import mindustry.content.Fx;
import mindustry.gen.Call;
import mindustry.type.ItemStack;
import mindustry.world.Block;
import mindustry.world.Build;
import mindustry.world.Tile;
import wh.content.WHFx;
import wh.entities.world.entities.AirRaiderUnitType;
import wh.net.packet.WarnHUDPacket;
import wh.util.struct.SeqF;

import static mindustry.Vars.state;
import static mindustry.Vars.world;

final class SupplyDrop extends RaidTask {
    private final Tile landingTile;
    private final Block supplyContainer;
    private final ItemStack[] cargo;
    private final Vec2 landingPosition = new Vec2();
    private final SeqF<Tile> containerFootprint = new SeqF<>(4);
    private AirRaiderUnitType transport;
    private float crateLandingTime;
    private boolean complete;

    SupplyDrop(String key, float warning, Tile tile, Block box, ItemStack[] cargo) {
        super(key, warning, 20f, "", false);
        landingTile = tile;
        supplyContainer = box;
        this.cargo = cargo;
        if (landingTile != null) {
            landingPosition.set(landingTile.worldx() + supplyContainer.offset,
                    landingTile.worldy() + supplyContainer.offset);
        }
    }

    @Override
    boolean plan() {
        return canLand();
    }

    private boolean canLand() {
        return landingTile != null && !supplyContainer.isBanned() && supplyContainer.supportsEnv(state.rules.env) &&
                Build.validPlace(supplyContainer, attacker, landingTile.x, landingTile.y, 0, false) &&
                !landingTile.getLinkedTilesAs(supplyContainer, containerFootprint)
                        .contains(other -> other.block() != Blocks.air);
    }

    @Override
    protected WarnHUDPacket warningPacket(String key, float seconds) {
        return new WarnHUDPacket(key, "LostSupply", seconds, 0f,
                landingPosition.x, landingPosition.y, landingPosition.x, landingPosition.y, attacker);
    }

    @Override
    protected void beginStrike() {
        var transportType = RaidConfig.supplyAircraft();
        if (!canLand() || transportType.isBanned() || !transportType.supportsEnv(state.rules.env)) {
            complete = true;
            return;
        }

        // 从较宽的一侧进场，让运输机的航线对准预定落点。
        float entryX = landingPosition.x < world.unitWidth() / 2f ? world.unitWidth() : 0f;
        float approachAngle = Angles.angle(entryX, world.unitHeight() / 2f,
                landingPosition.x, landingPosition.y);
        AirRaiderUnitType aircraft = (AirRaiderUnitType) transportType.create(attacker);
        if (!AirRaidFlight.prepare(aircraft, landingPosition, null, approachAngle, 12f, 6f)) {
            complete = true;
            return;
        }

        transport = aircraft;
        AirRaidFlight.launch(transport);
    }

    @Override
    protected void strike(float elapsed, float duration) {
        if (complete) return;
        if (crateLandingTime == 0f) {
            if (!transport.isValid() || transport.end || elapsed >= duration) {
                canceled();
                return;
            }
            if (!transport.within(landingPosition, 10f)) return;

            transport.retreat();
            if (!canLand() || elapsed + WHFx.supplyDrop.lifetime / Time.toSeconds >= duration) {
                complete = true;
                return;
            }

            crateLandingTime = elapsed + WHFx.supplyDrop.lifetime / Time.toSeconds;
            WHFx.supplyDrop.at(landingPosition.x, landingPosition.y, 0f, attacker.color, supplyContainer);
            Call.effect(WHFx.supplyDrop, landingPosition.x, landingPosition.y, 0f, attacker.color, supplyContainer);
            return;
        }

        if (elapsed < crateLandingTime) return;
        complete = true;
        if (!canLand()) return;

        Call.setTile(landingTile, supplyContainer, attacker, 0);
        var building = landingTile.build;
        ItemStack[] stockedCargo = new ItemStack[cargo.length];
        for (int index = 0; index < cargo.length; index++) {
            ItemStack itemStack = cargo[index];
            int acceptedAmount = Math.max(0, building.acceptStack(itemStack.item, itemStack.amount, null));
            int totalAmount = building.items.get(itemStack.item) + acceptedAmount;
            stockedCargo[index] = new ItemStack(itemStack.item, totalAmount);
        }

        Call.setItems(building, stockedCargo);
        Fx.unitDrop.at(building.x, building.y);
        Fx.podLandShockwave.at(building.x, building.y);
        Call.effect(Fx.unitDrop, building.x, building.y, 0f, attacker.color);
        Call.effect(Fx.podLandShockwave, building.x, building.y, 0f, attacker.color);
    }

    @Override
    protected boolean strikeComplete() {
        return complete;
    }

    @Override
    protected void canceled() {
        if (transport != null && transport.isValid()) transport.retreat();
        complete = true;
    }
}

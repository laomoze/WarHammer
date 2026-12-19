package wh.entities.world.blocks.others;

import arc.Core;
import arc.Events;
import arc.graphics.g2d.Draw;
import arc.math.geom.Rect;
import arc.struct.ObjectSet;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.editor.EditorTile;
import mindustry.game.EventType;
import mindustry.game.Team;
import mindustry.graphics.Layer;
import mindustry.world.Tile;
import mindustry.world.blocks.environment.OverlayFloor;

public class PipeRack extends OverlayFloor {
    private static final ObjectSet<Tile> racks = new ObjectSet<>();
    public float shadowX = -4f, shadowY = -5f;
    public float shadowLayer = Layer.block - 1f;
    public float shadowAlpha = 0.45f;

    static {
        if (!Vars.headless) {
            Events.on(EventType.WorldLoadBeginEvent.class, event -> racks.clear());
            Events.on(EventType.ResetEvent.class, event -> racks.clear());
            Events.on(EventType.TileOverlayChangeEvent.class, event -> {
                if (event.overlay instanceof PipeRack rack) {
                    Tile tile = event.tile;
                    // 地编画笔直接写覆盖层，不会走建筑的 canPlaceOn。
                    if (tile instanceof EditorTile && Vars.editor != null && !Vars.editor.isLoading()
                            && Vars.editor.drawBlock == rack && !rack.canPlaceOn(tile, Vars.editor.drawTeam, 0)) {
                        tile.setOverlay(event.previous);
                        return;
                    }
                    racks.add(tile);
                } else if (event.previous instanceof PipeRack) racks.remove(event.tile);
            });
            Events.run(EventType.Trigger.draw, PipeRack::drawRacks);
        }
    }

    @Override
    public boolean canPlaceOn(Tile tile, Team team, int rotation) {
        if (!super.canPlaceOn(tile, team, rotation)) return false;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                if (dx == 0 && dy == 0) continue;
                Tile near = tile.nearby(dx, dy);
                if (near != null && near.overlay() instanceof PipeRack) return false;
            }
        }
        return true;
    }

    public PipeRack(String name) {
        super(name);
        variants = 0;
        needsSurface = false;
        hasShadow = false;
    }

    @Override
    public boolean updateRender(Tile tile) {
        // 借用原版加载地块时的遍历，不需要逐帧更新。
        racks.add(tile);
        return false;
    }

    @Override
    public void drawBase(Tile tile) {
        // 编辑器没有游戏绘制阶段，直接画预览；游戏中不写入地面缓存。
        if (tile instanceof EditorTile && Vars.state.isMenu()) super.drawBase(tile);
    }

    private static void drawRacks() {
        if (racks.isEmpty()) return;
        Rect view = Core.camera.bounds(Tmp.r1).grow(Vars.tilesize * 5f);
        float z = Draw.z();
        for (Tile tile : racks) {
            if (!(tile.overlay() instanceof PipeRack rack) || !view.contains(tile.worldx(), tile.worldy())) continue;
            rack.drawShadow(tile);
            Draw.z(Layer.blockOver);
            Draw.rect(rack.region, tile.worldx(), tile.worldy());
        }
        Draw.z(z);
    }

    @Override
    public void drawShadow(Tile tile) {
        Draw.z(shadowLayer);
        Draw.color(0f, 0f, 0f, shadowAlpha);
        Draw.rect(region, tile.worldx() + shadowX, tile.worldy() + shadowY);
        Draw.color();
    }
}

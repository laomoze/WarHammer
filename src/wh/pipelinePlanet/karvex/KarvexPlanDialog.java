package wh.pipelinePlanet.karvex;

import arc.Core;
import arc.graphics.Color;
import arc.graphics.Texture;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.input.KeyCode;
import arc.math.Mathf;
import arc.math.geom.Geometry;
import arc.scene.event.InputEvent;
import arc.scene.event.InputListener;
import arc.scene.event.Touchable;
import arc.scene.ui.Image;
import arc.scene.ui.layout.Table;
import arc.struct.ObjectSet;
import arc.struct.Seq;
import arc.util.Scaling;
import arc.util.Strings;
import mindustry.ctype.UnlockableContent;
import mindustry.game.Schematic.Stile;
import mindustry.gen.Icon;
import mindustry.graphics.Drawf;
import mindustry.graphics.Pal;
import mindustry.io.MapIO;
import mindustry.type.Item;
import mindustry.type.Liquid;
import mindustry.type.UnitType;
import mindustry.ui.dialogs.BaseDialog;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.blocks.defense.turrets.Turret;
import mindustry.world.blocks.distribution.Conveyor;
import mindustry.world.blocks.distribution.StackConveyor;
import mindustry.world.blocks.liquid.Conduit;
import mindustry.world.blocks.production.Drill;
import mindustry.world.blocks.production.Pump;
import wh.content.WHBlocks;
import wh.content.WHPlanets;
import wh.content.WHUnitTypes;
import wh.pipelinePlanet.karvex.KarvexBasePlan.Mode;
import wh.pipelinePlanet.karvex.KarvexBasePlan.Role;
import wh.pipelinePlanet.karvex.KarvexBasePlan.Zone;
import wh.pipelinePlanet.karvex.KarvexLines.Options;

import static mindustry.Vars.*;

public class KarvexPlanDialog extends BaseDialog {
    private final Seq<Zone> areas = new Seq<>();
    private final Options options = new Options();
    private final Color[] colors = {Color.white, Color.gold, Color.cyan, Color.salmon, Color.lime, Color.sky};
    private Mode mode = Mode.auto;
    private KarvexBasePlan plan;
    private Zone selection;
    private int seed = 1;
    private int count = -1, custom = 4;
    private Block gun;

    public static void load() {
        ui.editor.shown(() -> Core.app.post(() -> {
            if (!ui.editor.isShown()) return;
            ui.editor.getView().parent.fill(table -> {
                table.touchable = Touchable.childrenOnly;
                table.top().right().button("@wh.plan.title", Icon.terrain, () -> new KarvexPlanDialog().show()).height(44f).pad(5f);
            });
        }));
    }

    public KarvexPlanDialog() {
        super("@wh.plan.title");
        options.packLong = Core.settings.getBool("wh-plan-pack", true);
        options.alloy = Core.settings.getBool("wh-plan-alloy", true);
        options.psychic = Core.settings.getBool("wh-plan-psychic", true);
        options.tanks = Core.settings.getBool("wh-plan-tanks", false);
        for (Seq<Block> group : options.groups) {
            for (Block block : group)
                if (!Core.settings.getBool("wh-plan-" + block.name, true)) options.allowed.remove(block);
        }
        var pixmap = MapIO.generatePreview(editor.tiles());
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        hidden(texture::dispose);
        Image map = new Image(texture) {
            @Override
            public void draw() {
                super.draw();
                float left = x + getImageX(), bottom = y + getImageY();
                float dx = getImageWidth() / editor.width(), dy = getImageHeight() / editor.height();
                if (plan != null) {
                    for (Stile part : plan.parts) {
                        int size = part.block.size;
                        float offset = size % 2 == 0 ? 1f : 0.5f;
                        Draw.color(part.block == WHBlocks.primarySteelWall ? Color.lime : part.block instanceof Turret ? Color.salmon
                                : part.block instanceof Conveyor ? Color.white : part.block instanceof StackConveyor ? Color.orange
                                : part.block instanceof Conduit || part.block instanceof Pump || part.block == WHBlocks.armorFluidRouter ? Color.sky
                                : options.fittings.contains(part.block) ? Color.pink : part.block == WHBlocks.electronicPneumaticDrill ? Color.gold : Color.cyan);
                        float centerX = left + (part.x + offset) * dx, centerY = bottom + (part.y + offset) * dy;
                        Fill.rect(centerX, centerY, dx * size, dy * size);
                        if (dx >= 5f && (part.block instanceof Conveyor || part.block instanceof StackConveyor || part.block instanceof Conduit)) {
                            Draw.color(Color.darkGray);
                            Drawf.tri(centerX - Geometry.d4x(part.rotation) * dx * 0.22f, centerY - Geometry.d4y(part.rotation) * dy * 0.22f,
                                    dx * 0.54f, dx * 0.56f, part.rotation * 90f);
                        } else if (size > 1 && dx * size >= 12f) {
                            Draw.color();
                            Draw.rect(part.block.uiIcon, centerX, centerY, dx * size * 0.9f, dy * size * 0.9f);
                        }
                    }
                }
                if (plan != null) {
                    Lines.stroke(1f);
                    for (Zone module : plan.modules) {
                        Draw.color(module.recipe.outputs.keys().next() instanceof Item item ? item.color : Color.sky);
                        Lines.rect(left + module.left * dx, bottom + module.bottom * dy, (module.right - module.left + 1) * dx, (module.top - module.bottom + 1) * dy);
                    }
                }
                Lines.stroke(1.5f);
                for (int index = 0; index <= areas.size; index++) {
                    Zone area = index == areas.size ? selection : areas.get(index);
                    if (area == null) continue;
                    Draw.color(colors[area.mode.ordinal()]);
                    Lines.rect(left + area.left * dx, bottom + area.bottom * dy, (area.right - area.left + 1) * dx, (area.top - area.bottom + 1) * dy);
                }
                Draw.reset();
            }
        };
        map.setScaling(Scaling.fit);
        map.addListener(new InputListener() {
            int startX, startY;

            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, KeyCode button) {
                if (pointer != 0 || button != KeyCode.mouseLeft || x < map.getImageX() || y < map.getImageY()
                        || x >= map.getImageX() + map.getImageWidth() || y >= map.getImageY() + map.getImageHeight())
                    return false;
                startX = (int) ((x - map.getImageX()) * editor.width() / map.getImageWidth());
                startY = (int) ((y - map.getImageY()) * editor.height() / map.getImageHeight());
                selection = new Zone(mode, startX, startY, startX, startY);
                return true;
            }

            @Override
            public void touchDragged(InputEvent event, float x, float y, int pointer) {
                int endX = Mathf.clamp((int) ((x - map.getImageX()) * editor.width() / map.getImageWidth()), 0, editor.width() - 1);
                int endY = Mathf.clamp((int) ((y - map.getImageY()) * editor.height() / map.getImageHeight()), 0, editor.height() - 1);
                selection = new Zone(mode, startX, startY, endX, endY);
            }

            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, KeyCode button) {
                if (selection == null) return;
                touchDragged(event, x, y, pointer);
                addArea(selection);
                selection = null;
            }
        });
        cont.add(map).minSize(0f).grow();
        cont.pane(panel -> {
            panel.defaults().growX().height(38f).pad(1.5f);
            for (Mode option : Mode.values()) {
                panel.button("@wh.plan." + option.name(), () -> mode = option).update(button -> {
                    button.setColor(colors[option.ordinal()]);
                    button.setChecked(mode == option);
                }).row();
            }
            if (KarvexCanalMap.empty(editor.tiles()))
                panel.button("@wh.plan.port", Icon.terrain, this::industrial).row();
            panel.button("@wh.plan.all", () -> {
                addArea(new Zone(mode, 0, 0, editor.width() - 1, editor.height() - 1));
            }).row();
            panel.button("@wh.plan.undo", () -> {
                if (areas.any()) areas.pop();
                refresh();
            }).row();
            panel.button("@wh.plan.logistics", Icon.settings, this::logistics).row();
            panel.button("@wh.plan.unitNeeds", Icon.info, this::unitNeeds).disabled(button -> plan == null).row();
            panel.button("@wh.plan.next", () -> {
                seed++;
                refresh();
            }).row();
            panel.label(() -> Core.bundle.format("wh.plan.seed", seed, areas.size, editor.drawTeam.name)).row();
            panel.labelWrap(() -> plan == null ? Core.bundle.get("wh.plan.help") : Core.bundle.format("wh.plan.stats",
                    plan.drills, plan.factories, plan.walls, plan.vents, plan.skipped, plan.joins, plan.cooled) + "\n" + Core.bundle.format("wh.plan.gunStats",
                    plan.guns, plan.wired, plan.supplied, plan.missing, plan.slow) + (plan.cores.isEmpty() ? "" : "\n" + Core.bundle.format("wh.plan.industry",
                    plan.cores.size, plan.alloyLines, plan.failedLines, (int) plan.powerMade, (int) plan.powerUse))
                    + "\n" + Core.bundle.format("wh.plan.districts", plan.modules.size, plan.grouped, plan.failedDistricts)
                    + (options.tanks ? "\n" + Core.bundle.get(plan.tanks ? "wh.plan.tankReady" : "wh.plan.tankMissing") : "")).width(230f).height(232f).row();
            panel.add("@wh.plan.legend").wrap().width(230f).height(48f).row();
        }).width(260f).growY();
        addCloseButton();
        buttons.button("@ok", Icon.ok, () -> {
            editor.flushOp();
            plan.apply(editor.drawTeam);
            editor.flushOp();
            ui.editor.resetSaved();
            hide();
        }).disabled(button -> plan == null || plan.parts.isEmpty());
    }

    private void industrial() {
        BaseDialog dialog = new BaseDialog("@wh.plan.port");
        dialog.cont.add("@wh.plan.blank").width(420f).wrap().pad(8f).row();
        for (int count = 2; count <= 5; count++) {
            boolean warp = count == 5;
            int bases = warp ? 2 : count, size = warp ? 440 : 280 + bases * 40;
            String label = warp ? Core.bundle.format("wh.plan.warp", size) : Core.bundle.format("wh.plan.portSize", bases, size);
            dialog.cont.button(label, () -> {
                dialog.hide();
                editor.flushOp();
                var sectors = WHPlanets.karvex.sectors;
                KarvexCanalMap.generate(editor.tiles(), sectors.get(Mathf.mod(seed, sectors.size)), seed, bases, warp);
                editor.flushOp();
                state.rules = KarvexCanalMap.rules();
                ui.editor.resetSaved();
                hide();
            }).size(400f, 48f).pad(3f).disabled(Math.min(editor.width(), editor.height()) < size).row();
        }
        dialog.addCloseButton();
        dialog.show();
    }

    private void addArea(Zone area) {
        if (area.mode == Mode.auto && area.right - area.left >= 42 && area.top - area.bottom >= 42) {
            BaseDialog dialog = new BaseDialog("@wh.plan.role");
            for (Role role : Role.values()) {
                dialog.cont.button("@wh.plan.role." + role.name(), () -> {
                    if (role == Role.armor) options.tanks = true;
                    areas.add(new Zone(role, area.left, area.bottom, area.right, area.top));
                    dialog.hide();
                    refresh();
                }).size(390f, 48f).pad(3f).row();
            }
            dialog.addCloseButton();
            dialog.show();
            return;
        }
        if (area.mode == Mode.district) {
            if (!areas.contains(owner -> owner.mode == Mode.auto && owner.role != Role.armor && owner.role != Role.outpost && owner.contains(area)
                    && owner.right - owner.left >= 42 && owner.top - owner.bottom >= 42)
                    || areas.contains(other -> other.mode == Mode.district && other.overlaps(area))) {
                ui.showInfo("@wh.plan.districtHelp");
                return;
            }
            BaseDialog dialog = new BaseDialog("@wh.plan.district");
            dialog.cont.pane(table -> {
                table.add("@wh.plan.districtInfo").width(420f).wrap().padBottom(10f).row();
                for (var recipe : KarvexWorkshop.recipes()) {
                    var product = recipe.outputs.keys().next();
                    table.button(row -> {
                        row.image(recipe.block.uiIcon).size(36f).padRight(10f);
                        row.add(recipe.block.localizedName).left().growX();
                        for (var input : recipe.inputs) row.image(input.key.uiIcon).size(22f).pad(3f);
                        row.add(" → ");
                        row.image(product.uiIcon).size(30f);
                    }, () -> {
                        areas.add(new Zone(recipe, area.left, area.bottom, area.right, area.top));
                        dialog.hide();
                        refresh();
                    }).growX().height(50f).row();
                }
            }).growY();
            dialog.addCloseButton();
            dialog.show();
            return;
        }
        if (area.mode != Mode.defense) {
            areas.add(area);
            refresh();
            return;
        }
        BaseDialog dialog = new BaseDialog("@wh.plan.defense");
        dialog.cont.pane(table -> {
            table.marginRight(28f);
            table.add("@wh.plan.gunHelp").wrap().width(450f).padBottom(10f).row();
            table.table(row -> {
                row.defaults().size(150f, 45f);
                row.button("@wh.plan.auto", () -> count = -1).checked(button -> count < 0);
                row.button("@wh.plan.custom", () -> count = custom).checked(button -> count > 0);
                row.button("@wh.plan.wire", () -> count = 0).checked(button -> count == 0);
            }).row();
            table.label(() -> count < 0 ? Core.bundle.get("wh.plan.adaptive") : count == 0 ? Core.bundle.get("wh.plan.existing")
                    : Core.bundle.format("wh.plan.count", count)).color(Pal.accent).pad(10f).row();
            table.slider(1f, 32f, 1f, custom, value -> count = custom = (int) value).growX().padBottom(10f).row();
            table.button("@wh.plan.mix", () -> gun = null).checked(button -> gun == null).growX().height(40f).row();
            for (Block block : Seq.with(WHBlocks.Spike, WHBlocks.Crush, WHBlocks.AutoGun, WHBlocks.Torrent, WHBlocks.Vortex)) {
                table.button(row -> {
                    row.image(block.uiIcon).size(34f).padRight(10f);
                    row.add(block.localizedName).growX().left();
                }, () -> gun = block).checked(button -> gun == block).growX().height(44f).row();
            }
        }).growY();
        dialog.addCloseButton();
        dialog.buttons.button("@ok", Icon.ok, () -> {
            areas.add(new Zone(area.mode, area.left, area.bottom, area.right, area.top, count, gun));
            dialog.hide();
            refresh();
        });
        dialog.show();
    }

    private void unitNeeds() {
        var recipes = KarvexRecipes.get();
        var chain = recipes.unitPlan(WHUnitTypes.M5);
        if (chain == null) return;
        ObjectSet<UnlockableContent> made = new ObjectSet<>();
        for (Stile part : plan.parts) {
            if (part.block instanceof Drill) {
                Tile tile = plan.tiles.getn(part.x, part.y);
                if (tile.drop() != null) made.add(tile.drop());
            }
            var choices = recipes.factories.get(part.block);
            if (choices == null) continue;
            for (var recipe : choices) {
                if (recipe.index >= 0 && !Integer.valueOf(recipe.index).equals(part.config)) continue;
                for (var output : recipe.outputs) made.add(output.key);
            }
        }
        BaseDialog dialog = new BaseDialog("@wh.plan.unitNeeds");
        dialog.cont.pane(table -> {
            table.add("@wh.plan.unitNote").width(480f).wrap().padBottom(10f).row();
            for (Block stage : new Block[]{WHBlocks.groundFactory, WHBlocks.t2Module, WHBlocks.t3Module, WHBlocks.t4Module, WHBlocks.t5Module}) {
                for (var choice : chain.choices) {
                    var recipe = choice.value;
                    if (recipe.block != stage) continue;
                    float rate = recipe.outputs.get(choice.key, 0f);
                    table.add(stage.localizedName + "  /  " + choice.key.localizedName).color(Pal.accent).left().padTop(8f).row();
                    for (var input : recipe.inputs) {
                        if (input.key instanceof UnitType) continue;
                        boolean liquid = input.key instanceof Liquid;
                        String amount = liquid ? Strings.fixed(input.value, 1) + "/s" : String.valueOf(Math.round(input.value / rate));
                        table.add(input.key.localizedName + "  × " + amount + (made.contains(input.key) ? "" : "  [scarlet]" + Core.bundle.get("wh.plan.noLine"))).left().row();
                    }
                }
            }
        }).growY();
        dialog.addCloseButton();
        dialog.show();
    }

    private void logistics() {
        BaseDialog dialog = new BaseDialog("@wh.plan.logistics");
        dialog.cont.pane(table -> {
            table.marginRight(32f);
            table.add("@wh.plan.rules").wrap().width(440f).padBottom(8f).row();
            table.check("@wh.plan.pack", options.packLong, value -> options.packLong = value).left().padBottom(8f).row();
            table.check("@wh.plan.alloy", options.alloy, value -> options.alloy = value).left().row();
            table.check("@wh.plan.psychic", options.psychic, value -> options.psychic = value).left().row();
            table.check("@wh.plan.tanks", options.tanks, value -> options.tanks = value).left().row();
            group(table, "belts", options.belts);
            group(table, "stacks", options.stacks);
            group(table, "pipes", options.pipes);
            group(table, "pumps", options.pumps);
            group(table, "fittings", options.fittings);
        }).growY();
        dialog.addCloseButton();
        dialog.hidden(() -> {
            Core.settings.put("wh-plan-pack", options.packLong);
            Core.settings.put("wh-plan-alloy", options.alloy);
            Core.settings.put("wh-plan-psychic", options.psychic);
            Core.settings.put("wh-plan-tanks", options.tanks);
            for (Seq<Block> group : options.groups) {
                for (Block block : group) Core.settings.put("wh-plan-" + block.name, options.allowed.contains(block));
            }
            refresh();
        });
        dialog.show();
    }

    private void group(Table table, String name, Seq<Block> blocks) {
        table.table(row -> {
            row.add("@wh.plan." + name).color(Pal.accent).left().growX();
            row.button("@wh.plan.enable", () -> options.allowed.addAll(blocks)).size(86f, 38f);
            row.button("@wh.plan.disable", () -> options.allowed.removeAll(blocks)).size(86f, 38f);
        }).growX().padTop(8f).row();
        for (Block block : blocks) {
            table.table(row -> {
                row.image(block.uiIcon).size(30f).padRight(10f);
                row.check(block.localizedName, enabled -> {
                    if (enabled) options.allowed.add(block);
                    else options.allowed.remove(block);
                }).checked(button -> options.allowed.contains(block)).growX().left();
            }).left().height(42f).row();
        }
    }

    private void refresh() {
        plan = areas.isEmpty() ? null : new KarvexBasePlan(editor.tiles(), areas, seed, options, editor.drawTeam);
    }
}

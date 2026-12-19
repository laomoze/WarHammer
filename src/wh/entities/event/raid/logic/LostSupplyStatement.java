package wh.entities.event.raid.logic;

import arc.scene.ui.layout.Table;
import mindustry.Vars;
import mindustry.logic.LAssembler;
import mindustry.logic.LCategory;
import mindustry.logic.LExecutor;
import mindustry.logic.LVar;
import mindustry.type.Item;
import mindustry.type.ItemStack;
import mindustry.world.Block;
import mindustry.world.blocks.storage.CoreBlock;
import mindustry.world.blocks.storage.StorageBlock;
import wh.content.WHBlocks;
import wh.entities.event.logic.WHLogicStatements;
import wh.entities.event.raid.RaidEvents;
import wh.util.struct.SeqF;

public class LostSupplyStatement extends RaidStatement {
    public String flag = "\"supply-request\"", timer = "\"lost-supply\"", x = "0", y = "0", warning = "12", box = "null";
    // 原版指令最多 16 个字段，预留四组物品和数量。
    private final String[] items = {"null", "null", "null", "null"};
    private final String[] amounts = {"0", "0", "0", "0"};

    public LostSupplyStatement() {
    }

    public LostSupplyStatement(String[] tokens) {
        if (tokens.length > 1) flag = tokens[1];
        if (tokens.length > 2) timer = tokens[2];
        if (tokens.length > 3) x = tokens[3];
        if (tokens.length > 4) y = tokens[4];
        if (tokens.length > 5) warning = tokens[5];
        // X 会把没有写出的参数补成 0。
        if (tokens.length > 6 && tokens[6] != null && !tokens[6].isEmpty() && !tokens[6].equals("0")) box = tokens[6];
        for (int i = 0; i < items.length; i++) {
            int slot = 7 + i * 2;
            if (slot < tokens.length && tokens[slot] != null && !tokens[slot].isEmpty() && !tokens[slot].equals("0")) {
                items[i] = tokens[slot];
            }
            if (slot + 1 < tokens.length && tokens[slot + 1] != null && !tokens[slot + 1].isEmpty()) {
                amounts[i] = tokens[slot + 1];
            }
        }
    }

    @Override
    public boolean privileged() {
        return true;
    }

    @Override
    public LCategory category() {
        return WHLogicStatements.autoTriggerCategory;
    }

    @Override
    public void build(Table table) {
        table.add("@wh.raid.logic.request");
        fields(table, flag, text -> flag = text).width(165f);
        table.row();
        table.add("@wh.raid.logic.timer");
        fields(table, timer, text -> timer = text).width(165f);
        table.row();
        table.add("@wh.raid.logic.supply-position");
        fields(table, x, text -> x = text);
        fields(table, y, text -> y = text);
        table.row();
        table.add("@wh.raid.logic.warning");
        fields(table, warning, text -> warning = text);
        table.row();
        table.add("@wh.raid.logic.supply-box");
        table.table(row -> pickField(row, "supply-box", box, text -> box = text, 155f, (button, selected) ->
                showContentPicker(button, Vars.content.blocks().select(block -> block instanceof StorageBlock
                                && !(block instanceof CoreBlock) && block.hasItems && block.itemCapacity > 0),
                        "@wh.raid.logic.supply-default-box", selected))).left();
        table.row();
        table.add("@wh.raid.logic.supply-cargo");
        for (int i = 0; i < items.length; i++) {
            int slot = i;
            if (i > 0) table.add();
            table.table(row -> {
                pickField(row, "supply-item-" + slot, items[slot], text -> items[slot] = text, 125f, (button, selected) ->
                        showContentPicker(button, Vars.content.items(), null, selected));
                fields(row, amounts[slot], text -> amounts[slot] = text).width(62f);
            }).left();
            table.row();
        }
    }

    @Override
    public void write(StringBuilder builder) {
        builder.append("wh-lost-supply ").append(flag).append(' ').append(timer).append(' ')
                .append(x).append(' ').append(y).append(' ').append(warning).append(' ').append(box);
        for (int i = 0; i < items.length; i++) {
            builder.append(' ').append(items[i]).append(' ').append(amounts[i]);
        }
    }

    @Override
    public LExecutor.LInstruction build(LAssembler assembler) {
        var tileX = assembler.var(x);
        var tileY = assembler.var(y);
        var storage = assembler.var(box);
        LVar[] cargoItems = new LVar[items.length], cargoAmounts = new LVar[items.length];
        for (int i = 0; i < items.length; i++) {
            cargoItems[i] = assembler.var(items[i]);
            cargoAmounts[i] = assembler.var(amounts[i]);
        }
        return new RaidLogicAdapter(assembler.var(flag), assembler.var(timer), assembler.var(warning), assembler.var("1")) {
            @Override
            boolean submit(String key, float warning, float duration, String request) {
                Block block;
                if (storage.isobj && storage.obj() == null) {
                    block = WHBlocks.armoredContainer;
                } else if (storage.obj() instanceof Block selected) {
                    block = selected;
                } else {
                    return false;
                }
                SeqF<ItemStack> cargo = new SeqF<>(cargoItems.length);
                for (int i = 0; i < cargoItems.length; i++) {
                    Object value = cargoItems[i].obj();
                    LVar quantity = cargoAmounts[i];
                    double amount = quantity.numOrNan();
                    if (cargoItems[i].isobj && value == null && amount == 0d) continue;
                    if (!(value instanceof Item item) || quantity.isobj || amount <= 0d ||
                            amount > Integer.MAX_VALUE || amount != (int) amount) return false;
                    cargo.add(new ItemStack(item, (int) amount));
                }
                return RaidEvents.requestLostSupply(key, warning, tileX.numi(), tileY.numi(), block, request,
                        cargo.toArray(ItemStack.class));
            }
        };
    }
}

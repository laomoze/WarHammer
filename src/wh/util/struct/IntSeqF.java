package wh.util.struct;

import arc.struct.IntIntMap;
import arc.struct.IntSeq;
import arc.struct.IntSet;

public final class IntSeqF extends IntSeq {
    private IntIntMap counts;
    private IntSet seen;

    public IntSeqF() {
    }

    public IntSeqF(int capacity) {
        super(capacity);
    }

    public IntSeqF(boolean ordered, int capacity) {
        super(ordered, capacity);
    }

    public IntSeqF(IntSeq array) {
        super(array);
    }

    public IntSeqF(int[] array) {
        super(array);
    }

    public IntSeqF(boolean ordered, int[] array, int start, int count) {
        super(ordered, array, start, count);
    }

    private void prepare(int capacity) {
        if (counts == null) counts = new IntIntMap(capacity);
        else {
            counts.clear();
            counts.ensureCapacity(capacity);
        }
    }

    public static IntSeqF with(int... array) {
        return new IntSeqF(array);
    }

    @Override
    public int mode() {
        if (size < 64) return super.mode();
        prepare(size);

        // 这版 Arc 从下标 1 开始计数，平局时保留先出现的值。
        for (int i = 1; i < size; i++) counts.increment(items[i]);

        int best = items[0], max = 1;
        for (int i = 0; i < size - 1; i++) {
            int value = items[i];
            int count = counts.get(value);
            if (count > max) {
                best = value;
                max = count;
            }
        }
        return best;
    }

    // 效果等同于按顺序对每个新值调用 addUnique，不清理已有重复项。
    public void addUnique(IntSeq values) {
        if (this == values) return;
        if (values.size < 32 || items == values.items) {
            for (int i = 0; i < values.size; i++) addUnique(values.items[i]);
            return;
        }

        // items 可以被外部直接修改，不能把上一次的去重结果当索引用。
        if (seen == null) seen = new IntSet(size + values.size);
        else {
            seen.clear();
            seen.ensureCapacity(size + values.size);
        }
        seen.addAll(this);
        for (int i = 0; i < values.size; i++) {
            int value = values.items[i];
            if (seen.add(value)) add(value);
        }
    }

    @Override
    public boolean removeAll(IntSeq remove) {
        if (!ordered || size < 64 || remove.size < 16 || items == remove.items) {
            return super.removeAll(remove);
        }

        prepare(remove.size);
        for (int i = 0; i < remove.size; i++) counts.increment(remove.items[i]);

        int write = 0;
        for (int i = 0; i < size; i++) {
            int value = items[i];
            if (counts.get(value) > 0) counts.increment(value, -1);
            else items[write++] = value;
        }
        if (write == size) return false;
        size = write;
        return true;
    }
}

package wh.util.struct;

import arc.math.Mathf;
import arc.struct.LongSeq;

import java.util.Arrays;

public final class LongSeqF extends LongSeq {
    private long[] keys;
    private int[] counts;
    private int shift;

    public LongSeqF() {
    }

    public LongSeqF(int capacity) {
        super(capacity);
    }

    public LongSeqF(boolean ordered, int capacity) {
        super(ordered, capacity);
    }

    public LongSeqF(LongSeq array) {
        super(array);
    }

    public LongSeqF(long[] array) {
        super(array);
    }

    public LongSeqF(boolean ordered, long[] array, int start, int count) {
        super(ordered, array, start, count);
    }

    public static LongSeqF with(long... array) {
        return new LongSeqF(array);
    }

    @Override
    public boolean removeAll(LongSeq remove) {
        if (!ordered || size < 128 || remove.size < 32 || items == remove.items || remove.size > (1 << 29)) {
            return super.removeAll(remove);
        }

        // 用原生数组存次数，重复值再多也不用给 Integer 装箱。
        if (keys == null || keys.length < remove.size * 2) {
            int capacity = Mathf.nextPowerOfTwo(remove.size * 2);
            keys = new long[capacity];
            counts = new int[capacity];
            shift = Long.numberOfLeadingZeros(capacity - 1);
        } else {
            Arrays.fill(counts, 0);
        }

        for (int i = 0; i < remove.size; i++) {
            long value = remove.items[i];
            int slot = locate(value);
            // 0 表示空位，1 表示次数已用完，避免查找时在冲突处提前停止。
            if (counts[slot] == 0) {
                keys[slot] = value;
                counts[slot] = 1;
            }
            counts[slot]++;
        }

        int write = 0;
        for (int i = 0; i < size; i++) {
            long value = items[i];
            int slot = locate(value);
            if (counts[slot] > 1) counts[slot]--;
            else items[write++] = value;
        }
        if (write == size) return false;
        size = write;
        return true;
    }

    private int locate(long value) {
        int slot = (int) ((value ^ value >>> 32) * 0x9E3779B97F4A7C15L >>> shift);
        while (counts[slot] != 0 && keys[slot] != value) {
            slot = (slot + 1) & (keys.length - 1);
        }
        return slot;
    }
}

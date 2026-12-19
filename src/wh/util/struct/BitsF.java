package wh.util.struct;

import arc.struct.Bits;
import arc.util.Reflect;

import java.lang.reflect.Field;

public final class BitsF extends Bits {
    private static final Field field;

    static {
        // 启动时试读一次，字段改名、类型变化或系统限制反射时走原版。
        Field data;
        try {
            data = Bits.class.getDeclaredField("bits");
            data.setAccessible(true);
            if (!(data.get(new Bits()) instanceof long[])) data = null;
        } catch (Exception ignored) {
            data = null;
        }
        field = data;
    }

    public BitsF() {
    }

    public BitsF(int capacity) {
        super(capacity);
    }

    public static int count(Bits source, int limit) {
        if (source == null || limit <= 0) return 0;
        int total = 0;
        if (field == null) {
            for (int i = source.nextSetBit(0); i >= 0 && i < limit; i = source.nextSetBit(i + 1)) total++;
            return total;
        }

        long[] bits = Reflect.get(source, field);
        int full = Math.min(limit >>> 6, bits.length);
        for (int i = 0; i < full; i++) total += Long.bitCount(bits[i]);
        // 最后一段只统计范围内的状态。
        if (full < bits.length && (limit & 63) != 0) total += Long.bitCount(bits[full] & ((1L << limit) - 1));
        return total;
    }

    @Override
    public int length() {
        if (field == null) return super.length();
        long[] bits = Reflect.get(this, field);
        for (int i = bits.length - 1; i >= 0; i--) {
            if (bits[i] != 0L) return (i << 6) + 64 - Long.numberOfLeadingZeros(bits[i]);
        }
        return 0;
    }

    @Override
    public int nextSetBit(int from) {
        if (field == null) return super.nextSetBit(from);
        long[] bits = Reflect.get(this, field);
        int i = from >>> 6;
        if (i >= bits.length) return -1;
        // 首段跳过起点之前的位，后面一次检查 64 位。
        long word = bits[i] & (-1L << from);
        while (word == 0L) {
            if (++i == bits.length) return -1;
            word = bits[i];
        }
        return (i << 6) + Long.numberOfTrailingZeros(word);
    }

    @Override
    public int nextClearBit(int from) {
        if (field == null) return super.nextClearBit(from);
        long[] bits = Reflect.get(this, field);
        int i = from >>> 6;
        if (i >= bits.length) return numBits();
        long word = ~bits[i] & (-1L << from);
        while (word == 0L) {
            if (++i == bits.length) return numBits();
            word = ~bits[i];
        }
        return (i << 6) + Long.numberOfTrailingZeros(word);
    }
}

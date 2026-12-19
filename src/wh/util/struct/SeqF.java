package wh.util.struct;

import arc.func.Boolf;
import arc.func.Func;
import arc.math.Mathf;
import arc.math.Rand;
import arc.struct.ObjectIntMap;
import arc.struct.ObjectSet;
import arc.struct.Seq;

public final class SeqF<T> extends Seq<T> {
    private ObjectSet<T> seen;
    private ObjectIntMap<T> counts;
    private Boolf<T> match;

    public SeqF() {
    }

    public SeqF(boolean ordered) {
        super(ordered);
    }

    public SeqF(Class<?> type) {
        super(type);
    }

    public SeqF(Seq<? extends T> array) {
        super(array);
    }

    public SeqF(boolean ordered, T[] array, int start, int count) {
        super(ordered, array, start, count);
    }

    public SeqF(int capacity) {
        super(capacity);
    }

    public SeqF(boolean ordered, int capacity) {
        super(ordered, capacity);
    }

    public SeqF(boolean ordered, int capacity, Class<?> type) {
        super(ordered, capacity, type);
    }

    public SeqF(T[] array) {
        super(array);
    }

    @SafeVarargs
    public static <T> SeqF<T> with(T... array) {
        return new SeqF<>(array);
    }

    public static <T> SeqF<T> with(Iterable<T> array) {
        SeqF<T> result = new SeqF<>();
        result.addAll(array);
        return result;
    }

    @Override
    public SeqF<T> copy() {
        return new SeqF<>(this);
    }

    @Override
    public <R> SeqF<R> map(Func<T, R> mapper) {
        SeqF<R> result = new SeqF<>(size);
        for (int i = 0; i < size; i++) result.add(mapper.get(items[i]));
        return result;
    }

    @Override
    public SeqF<T> select(Boolf<T> predicate) {
        SeqF<T> result = new SeqF<>();
        for (int i = 0; i < size; i++) {
            if (predicate.get(items[i])) result.add(items[i]);
        }
        return result;
    }

    /**
     * 原地随机保留最多 amount 项，按下标不放回抽取。
     */
    public SeqF<T> selectRandom(int amount) {
        return selectRandom(amount, Mathf.rand);
    }

    public SeqF<T> selectRandom(int amount, Rand rand) {
        if (amount < 0) throw new IllegalArgumentException("amount: " + amount);
        if (amount >= size) {
            // 全选时沿用 Arc 的洗牌顺序。
            for (int i = size - 1; i >= 0; i--) swap(i, rand.nextInt(i + 1));
        } else {
            for (int i = 0; i < amount; i++) swap(i, i + rand.nextInt(size - i));
            truncate(amount);
        }
        return this;
    }

    /**
     * 忽略空值，按第一次出现的顺序保留元素。
     */
    @Override
    public SeqF<T> distinct() {
        if (size < 2) {
            if (size == 1 && items[0] == null) clear();
            return this;
        }
        if (seen == null) seen = new ObjectSet<>(Math.min(size, 16));
        int write = 0;
        try {
            for (int i = 0; i < size; i++) {
                T value = items[i];
                if (value != null && seen.add(value)) items[write++] = value;
            }
            truncate(write);
            return this;
        } finally {
            seen.clear();
        }
    }

    @Override
    public boolean removeAll(Seq<? extends T> array, boolean identity) {
        // 小批量直接删。无序、引用比较和共用数组都按原版处理。
        if (size < 64 || array.size < 16 || !ordered || identity || items == array.items) {
            return super.removeAll(array, identity);
        }

        if (counts == null) {
            counts = new ObjectIntMap<>(array.size);
            match = value -> {
                if (counts.get(value) == 0) return false;
                counts.increment(value, -1);
                return true;
            };
        } else {
            counts.ensureCapacity(array.size);
        }

        try {
            for (int i = 0; i < array.size; i++) {
                T value = array.get(i);
                if (value == null) return super.removeAll(array, false);
                counts.increment(value);
            }
            int before = size;
            removeAll(match);
            return size != before;
        } finally {
            // 只保留表的容量，别让删掉的对象一直被引用。
            counts.clear();
        }
    }

    @Override
    public SeqF<T> removeAll(Boolf<T> pred) {
        if (!ordered) {
            super.removeAll(pred);
            return this;
        }

        // 找到第一个空位，前面的元素不用搬。
        int end = size, write = 0;
        while (write < end && !pred.get(items[write])) write++;
        if (write == end) return this;

        int read = write + 1;
        try {
            for (; read < end; read++) {
                T value = items[read];
                if (!pred.get(value)) items[write++] = value;
            }
        } finally {
            // 判断中途报错时，保留还没处理的元素。
            if (read < end) System.arraycopy(items, read, items, write, end - read);
            truncate(write + (end - read));
        }
        return this;
    }
}

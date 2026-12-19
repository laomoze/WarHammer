package wh.util.struct;

import arc.struct.Queue;
import arc.util.Reflect;

import java.util.Arrays;

public final class QueueF<T> extends Queue<T> {
    public QueueF() {
    }

    public QueueF(int capacity) {
        super(capacity);
    }

    public QueueF(int capacity, Class<T> type) {
        super(capacity, type);
    }

    @Override
    public T[] toArray(Class<T> type) {
        return toArray(Reflect.newArray(type, size));
    }

    // 传入上一帧的数组，容量不够才换。有效长度是 size。
    public T[] toArray(T[] out) {
        if (out == values) throw new IllegalArgumentException("Cannot overwrite queue storage");
        if (out.length < size) out = Arrays.copyOf(out, size);
        int first = Math.min(size, values.length - head);
        System.arraycopy(values, head, out, 0, first);
        if (first < size) System.arraycopy(values, 0, out, first, size - first);
        if (out.length > size) Arrays.fill(out, size, out.length, null);
        return out;
    }
}

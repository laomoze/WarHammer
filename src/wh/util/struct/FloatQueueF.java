package wh.util.struct;

/**
 * 每个点占连续几个 float，读写按点计数。
 */
public final class FloatQueueF {
    public final FloatSeqF values;
    private final int stride;
    private int head;

    public FloatQueueF(int capacity, int stride) {
        if (stride <= 0) throw new IllegalArgumentException("stride: " + stride);
        this.stride = stride;
        values = new FloatSeqF(capacity * stride);
    }

    public int size() {
        return values.size / stride;
    }

    public void clear() {
        values.clear();
        head = 0;
    }

    /**
     * 返回第 index 个点在数组中的起始下标。
     */
    public int index(int index) {
        if (index < 0 || index >= size()) throw new IndexOutOfBoundsException();
        int offset = head + index * stride;
        return offset >= values.items.length ? offset - values.items.length : offset;
    }

    public void removeFirst(int count) {
        if (count < 0 || count > size()) throw new IndexOutOfBoundsException();
        values.size -= count * stride;
        head += count * stride;
        if (head >= values.items.length) head -= values.items.length;
        if (values.size == 0) head = 0;
    }

    public void add(float x, float y, float width) {
        if (stride != 3) throw new IllegalStateException();
        int offset = addLast();
        float[] items = values.items;
        items[offset] = x;
        items[offset + 1] = y;
        items[offset + 2] = width;
    }

    public void add(float x, float y, float z, float width) {
        if (stride != 4) throw new IllegalStateException();
        int offset = addLast();
        float[] items = values.items;
        items[offset] = x;
        items[offset + 1] = y;
        items[offset + 2] = z;
        items[offset + 3] = width;
    }

    private int addLast() {
        if (values.size == values.items.length) {
            float[] next = new float[Math.max(stride, values.size * 2)];
            copyTo(next);
            values.items = next;
            head = 0;
        }
        int offset = head + values.size;
        values.size += stride;
        return offset >= values.items.length ? offset - values.items.length : offset;
    }

    public void set(FloatQueueF other) {
        if (other == this) return;
        if (stride != other.stride) throw new IllegalArgumentException();
        if (values.items.length < other.values.size) values.items = new float[other.values.size];
        other.copyTo(values.items);
        values.size = other.values.size;
        head = 0;
    }

    private void copyTo(float[] out) {
        int first = Math.min(values.size, values.items.length - head);
        System.arraycopy(values.items, head, out, 0, first);
        if (first < values.size) System.arraycopy(values.items, 0, out, first, values.size - first);
    }
}

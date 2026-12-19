package wh.util.struct;

import arc.struct.FloatSeq;
import arc.struct.IntIntMap;

import java.util.Arrays;

public final class FloatSeqF extends FloatSeq {
    private IntIntMap counts;

    public FloatSeqF() {
    }

    public FloatSeqF(int capacity) {
        super(capacity);
    }

    public FloatSeqF(boolean ordered, int capacity) {
        super(ordered, capacity);
    }

    public FloatSeqF(FloatSeq array) {
        super(array);
    }

    public FloatSeqF(float[] array) {
        super(array);
    }

    public FloatSeqF(boolean ordered, float[] array, int start, int count) {
        super(ordered, array, start, count);
    }

    public static FloatSeqF with(float... array) {
        return new FloatSeqF(array);
    }

    /**
     * 返回第 rank 小的数，从 1 开始。和排序一样会改变元素顺序。
     */
    public float selectRanked(int rank) {
        if (rank < 1 || rank > size) throw new IndexOutOfBoundsException("rank: " + rank);
        if (rank == 1 || rank == size) {
            float best = items[0];
            for (int i = 1; i < size; i++) {
                int cmp = Float.compare(items[i], best);
                if (rank == 1 ? cmp < 0 : cmp > 0) best = items[i];
            }
            return best;
        }

        int target = rank - 1, left = 0, right = size - 1;
        int budget = 2 * (32 - Integer.numberOfLeadingZeros(size));
        // 只处理排名所在的那一边。连续划分不均时，改用原版排序收尾。
        while (right - left >= 16 && budget-- > 0) {
            float pivot = items[(left + right) >>> 1];
            int low = left, high = right;
            while (low <= high) {
                while (Float.compare(items[low], pivot) < 0) low++;
                while (Float.compare(items[high], pivot) > 0) high--;
                if (low <= high) {
                    float value = items[low];
                    items[low++] = items[high];
                    items[high--] = value;
                }
            }
            if (target <= high) right = high;
            else if (target >= low) left = low;
            else return items[target];
        }
        Arrays.sort(items, left, right + 1);
        return items[target];
    }

    @Override
    public boolean removeAll(FloatSeq remove) {
        if (!ordered || size < 64 || remove.size < 16 || items == remove.items) {
            return super.removeAll(remove);
        }

        // 原版用 ==：NaN 不匹配，正负零算同一个值。
        if (counts == null) counts = new IntIntMap(remove.size);
        else {
            counts.clear();
            counts.ensureCapacity(remove.size);
        }
        for (int i = 0; i < remove.size; i++) {
            float value = remove.items[i];
            if (!Float.isNaN(value)) counts.increment(value == 0f ? 0 : Float.floatToRawIntBits(value));
        }

        int write = 0;
        for (int i = 0; i < size; i++) {
            float value = items[i];
            int key = value == 0f ? 0 : Float.floatToRawIntBits(value);
            if (counts.get(key) > 0) counts.increment(key, -1);
            else items[write++] = value;
        }
        if (write == size) return false;
        size = write;
        return true;
    }
}

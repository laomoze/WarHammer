package wh.util.struct;

import arc.func.Floatf;
import arc.struct.Seq;

/**
 * 边收集边保留分数最高的几项，同分时先来的排在前面。
 */
public final class TopSeqF {
    private TopSeqF() {
    }

    public static <T> void add(Seq<T> list, T value, int limit, Floatf<? super T> score) {
        if (limit <= 0) return;
        float key = -score.get(value);
        int index = list.size;
        while (index > 0 && Float.compare(key, -score.get(list.get(index - 1))) < 0) index--;
        if (index >= limit) return;
        if (list.size == limit) list.pop();
        list.insert(index, value);
    }
}

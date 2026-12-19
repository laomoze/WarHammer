package wh.util.struct;

import arc.func.Boolf;
import arc.func.Cons;
import arc.func.Floatc2;
import arc.math.geom.Position;
import arc.math.geom.Vec2;
import arc.struct.FloatSeq;
import arc.struct.Seq;
import arc.util.Eachable;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * 按 x、y 成对存储坐标，拖尾消失时只移动起点。
 */
public class Vec2Seq implements Iterable<Vec2>, Eachable<Vec2> {
    private final FloatSeqF coordinates;
    private int head;
    private boolean shared;
    private Vec2 tmp;

    public Vec2Seq() {
        this(4);
    }

    public Vec2Seq(int length) {
        coordinates = new FloatSeqF(length * 2);
    }

    public Vec2Seq(Seq<Vec2> vec2s) {
        this(vec2s.size);
        for (int i = 0; i < vec2s.size; i++) add(vec2s.get(i));
    }

    public Vec2Seq(FloatSeq vec2s) {
        coordinates = new FloatSeqF(true, vec2s.items, 0, vec2s.size / 2 * 2);
    }

    public Vec2Seq(float[] vec2s) {
        this(0);
        coordinates.items = vec2s;
        coordinates.size = vec2s.length / 2 * 2;
        shared = true;
    }

    public int size() {
        return (coordinates.size - head) / 2;
    }

    public FloatSeq getCoordinates() {
        return coordinates();
    }

    public FloatSeq coordinates() {
        // 外部可能一直持有这个列表，之后要保证第一个点就在下标 0。
        compact();
        shared = true;
        return coordinates;
    }

    private void compact() {
        if (head == 0) return;
        coordinates.removeRange(0, head - 1);
        head = 0;
    }

    public boolean any() {
        return coordinates.size - head >= 2;
    }

    public void add(float x, float y) {
        if (head > 0 && head >= coordinates.size / 2 && coordinates.size + 2 > coordinates.items.length) {
            compact();
        }
        coordinates.add(x, y);
    }

    public void add(Vec2 vec2) {
        add(vec2.x, vec2.y);
    }

    public void add(Position vec2) {
        add(vec2.getX(), vec2.getY());
    }

    public void addAll(FloatSeq arr) {
        compact();
        coordinates.addAll(arr.items, 0, arr.size / 2 * 2);
    }

    public void addAll(float[] arr) {
        compact();
        coordinates.addAll(arr, 0, arr.length / 2 * 2);
    }

    public void addAll(Iterable<Vec2> vecs) {
        if (vecs instanceof Vec2Seq points) {
            addAll(points);
        } else {
            for (Vec2 vec2 : vecs) add(vec2);
        }
    }

    public void addAll(Vec2[] vec2s) {
        compact();
        coordinates.ensureCapacity(vec2s.length * 2);
        for (Vec2 vec2 : vec2s) coordinates.add(vec2.x, vec2.y);
    }

    public Vec2Seq addAll(Vec2Seq vec2s) {
        compact();
        coordinates.addAll(vec2s.coordinates.items, vec2s.head, vec2s.size() * 2);
        return this;
    }

    public Vec2Seq copy() {
        return new Vec2Seq(size()).addAll(this);
    }

    public int count(Boolf<Vec2> bf) {
        int count = 0;
        Vec2 vec2 = new Vec2();
        for (int i = 0; i < size(); i++) {
            if (bf.get(setVec2(i, vec2))) count++;
        }
        return count;
    }

    public boolean contains(Boolf<Vec2> bf) {
        Vec2 vec2 = new Vec2();
        for (int i = 0; i < size(); i++) {
            if (bf.get(setVec2(i, vec2))) return true;
        }
        return false;
    }

    public Seq<Vec2> asSeq() {
        SeqF<Vec2> seq = new SeqF<>(size());
        for (int i = 0; i < size(); i++) seq.add(newVec2(i));
        return seq;
    }

    /** 所有 Tmp 方法共用一个向量，同时读取两个点请用 setVec2。 */
    public Vec2 currentTmp() {
        if (tmp == null) tmp = new Vec2();
        return tmp;
    }

    public Vec2 tmpVec2(int index) {
        return setVec2(index, currentTmp());
    }

    public Vec2 setVec2(int index, Vec2 vec2) {
        if (index < 0 || index >= size()) throw new IndexOutOfBoundsException();
        int offset = head + index * 2;
        return vec2.set(coordinates.items[offset], coordinates.items[offset + 1]);
    }

    public Vec2 newVec2(int index) {
        return setVec2(index, new Vec2());
    }

    public void get(int index, Floatc2 operator) {
        if (index < 0 || index >= size()) throw new IndexOutOfBoundsException();
        int offset = head + index * 2;
        operator.get(coordinates.items[offset], coordinates.items[offset + 1]);
    }

    public void remove(int index) {
        removeRange(index, index);
    }

    public void removeRange(int start, int end) {
        if (start < 0 || start > end || end >= size()) throw new IndexOutOfBoundsException();
        if (start == 0 && !shared) {
            head += (end + 1) * 2;
        } else if (end == size() - 1) {
            coordinates.size = head + start * 2;
        } else {
            coordinates.removeRange(head + start * 2, head + end * 2 + 1);
        }
        if (head == coordinates.size) {
            coordinates.clear();
            head = 0;
        }
    }

    public void removeFirst() {
        remove(0);
    }

    public void removeLast() {
        remove(size() - 1);
    }

    public Vec2 firstTmp() {
        return tmpVec2(0);
    }

    public Vec2 peekTmp() {
        return tmpVec2(size() - 1);
    }

    public Vec2 popTmp() {
        Vec2 last = peekTmp();
        removeLast();
        return last;
    }

    public void each(Floatc2 f) {
        for (int i = head; i + 1 < coordinates.size; i += 2) {
            f.get(coordinates.items[i], coordinates.items[i + 1]);
        }
    }

    public boolean check() {
        return coordinates.size % 2 == 0;
    }

    @Override
    public void each(Cons<? super Vec2> cons) {
        for (int i = 0; i < size(); i++) cons.get(tmpVec2(i));
    }

    @Override
    public Iterator<Vec2> iterator() {
        return new Iterator<Vec2>() {
            private int index;

            @Override
            public boolean hasNext() {
                return index < size();
            }

            @Override
            public Vec2 next() {
                if (!hasNext()) throw new NoSuchElementException();
                return newVec2(index++);
            }
        };
    }
}

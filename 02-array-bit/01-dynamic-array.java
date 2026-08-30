// 动态数组手写实现：扩容 / 增删改查
// 不使用 java.util.ArrayList，从零用原生数组实现。
// 预期输出:
// init size=0 cap=4
// after add 1..5: [1, 2, 3, 4, 5] size=5 cap=8
// get(2)=3
// set(2, 30): [1, 2, 30, 4, 5]
// remove index 0: [2, 30, 4, 5] size=4
// remove value 30: true [2, 4, 5] size=3
// insert at 1: [2, 99, 4, 5] size=4
// indexOf 5: 3
// contains 99: true
// clear: size=0 cap=8
// DYNAMIC_ARRAY_OK

class DynamicArray {

    private int[] data;
    private int size;

    DynamicArray(int initCap) {
        data = new int[initCap];
        size = 0;
    }

    // ---- 容量 ----
    int capacity() { return data.length; }
    int size() { return size; }

    // ---- 扩容：满了就翻倍，均摊 O(1) ----
    private void ensureCap(int minCap) {
        if (minCap <= data.length) return;
        int newCap = data.length;
        while (newCap < minCap) newCap *= 2;   // 倍增
        int[] bigger = new int[newCap];
        for (int i = 0; i < size; i++) bigger[i] = data[i];
        data = bigger;
    }

    // ---- 尾部追加 ----
    void add(int v) {
        ensureCap(size + 1);
        data[size++] = v;
    }

    // ---- 任意位置插入 ----
    void add(int idx, int v) {
        if (idx < 0 || idx > size) throw new IndexOutOfBoundsException(idx);
        ensureCap(size + 1);
        for (int i = size; i > idx; i--) data[i] = data[i - 1]; // 后移
        data[idx] = v;
        size++;
    }

    // ---- 查 ----
    int get(int idx) {
        if (idx < 0 || idx >= size) throw new IndexOutOfBoundsException(idx);
        return data[idx];
    }

    // ---- 改 ----
    int set(int idx, int v) {
        if (idx < 0 || idx >= size) throw new IndexOutOfBoundsException(idx);
        int old = data[idx];
        data[idx] = v;
        return old;
    }

    // ---- 按下标删 ----
    int removeAt(int idx) {
        if (idx < 0 || idx >= size) throw new IndexOutOfBoundsException(idx);
        int old = data[idx];
        for (int i = idx; i < size - 1; i++) data[i] = data[i + 1]; // 前移
        size--;
        return old;
    }

    // ---- 按值删（删第一个匹配）----
    boolean removeValue(int v) {
        int idx = indexOf(v);
        if (idx < 0) return false;
        removeAt(idx);
        return true;
    }

    int indexOf(int v) {
        for (int i = 0; i < size; i++) if (data[i] == v) return i;
        return -1;
    }

    boolean contains(int v) { return indexOf(v) >= 0; }

    void clear() { size = 0; }

    // ---- 打印 ----
    String content() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            if (i > 0) sb.append(", ");
            sb.append(data[i]);
        }
        return sb.append("]").toString();
    }

    public static void main(String[] args) {
        DynamicArray arr = new DynamicArray(4);
        System.out.println("init size=" + arr.size() + " cap=" + arr.capacity());

        for (int i = 1; i <= 5; i++) arr.add(i);  // 第5个触发扩容 4→8
        System.out.println("after add 1..5: " + arr.content()
                + " size=" + arr.size() + " cap=" + arr.capacity());

        System.out.println("get(2)=" + arr.get(2));
        arr.set(2, 30);
        System.out.println("set(2, 30): " + arr.content());

        arr.removeAt(0);
        System.out.println("remove index 0: " + arr.content() + " size=" + arr.size());

        boolean rm = arr.removeValue(30);
        System.out.println("remove value 30: " + rm + " " + arr.content() + " size=" + arr.size());

        arr.add(1, 99);
        System.out.println("insert at 1: " + arr.content() + " size=" + arr.size());

        System.out.println("indexOf 5: " + arr.indexOf(5));
        System.out.println("contains 99: " + arr.contains(99));

        arr.clear();
        System.out.println("clear: size=" + arr.size() + " cap=" + arr.capacity());

        System.out.println("DYNAMIC_ARRAY_OK");
    }
}

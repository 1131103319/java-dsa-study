import java.util.ArrayList;
import java.util.List;

/**
 * 02-hashtable-impl: 哈希表手写实现与扩容 rehash
 *
 * 六角色：
 * - 比喻师：扩容 = 停车场满了扩建，所有车重新分配车位
 * - 描述师：泛型 KV 链地址哈希表，put/get/remove/contains，自动 rehash
 * - 动机师：固定容量迟早装满，装填因子升高 → 链表变长 → 查找退化 O(n)
 * - 拆解师：逐行拆解 rehash 的每一步
 * - 代码师：本文件可运行
 * - 易错师：rehash 时不可修改原表、容量要取质数、threshold 计算
 */

class Entry<K, V> {
    K key;
    V value;
    Entry<K, V> next;
    Entry(K k, V v) { key = k; value = v; }
}

class MyHashMap<K, V> {

    private Entry<K, V>[] buckets;
    private int size;
    private int capacity;
    private final double loadFactorThreshold;
    private boolean verbose;   // 打印 rehash 细节

    @SuppressWarnings("unchecked")
    MyHashMap(int initialCapacity, double threshold, boolean verbose) {
        this.capacity = nextPrime(initialCapacity);
        this.buckets = new Entry[capacity];
        this.size = 0;
        this.loadFactorThreshold = threshold;
        this.verbose = verbose;
    }

    MyHashMap(int initialCapacity, double threshold) {
        this(initialCapacity, threshold, false);
    }

    // ---- 质数工具 ----
    private static boolean isPrime(int n) {
        if (n < 2) return false;
        if (n < 4) return true;
        if (n % 2 == 0) return false;
        for (int i = 3; (long) i * i <= n; i += 2) {
            if (n % i == 0) return false;
        }
        return true;
    }

    private static int nextPrime(int n) {
        if (n <= 2) return 2;
        int p = (n % 2 == 0) ? n + 1 : n;
        while (!isPrime(p)) p += 2;
        return p;
    }

    // ---- 哈希 ----
    private int hash(K key) {
        int h = (key == null) ? 0 : key.hashCode();
        // 扰动函数：高位低位混合，减少冲突
        h ^= (h >>> 16);
        return (h & 0x7FFFFFFF) % capacity;
    }

    // ---- 核心 API ----

    public void put(K key, V value) {
        int idx = hash(key);
        Entry<K, V> cur = buckets[idx];
        while (cur != null) {
            if (java.util.Objects.equals(cur.key, key)) {
                cur.value = value;  // 更新
                return;
            }
            cur = cur.next;
        }
        // 头插法
        Entry<K, V> entry = new Entry<>(key, value);
        entry.next = buckets[idx];
        buckets[idx] = entry;
        size++;

        // 检查是否需要扩容
        double lf = (double) size / capacity;
        if (lf > loadFactorThreshold) {
            if (verbose) {
                System.out.println("  [rehash] 装填因子 " + String.format("%.3f", lf)
                    + " > " + loadFactorThreshold + "，触发扩容");
            }
            rehash();
        }
    }

    public V get(K key) {
        int idx = hash(key);
        Entry<K, V> cur = buckets[idx];
        while (cur != null) {
            if (java.util.Objects.equals(cur.key, key)) return cur.value;
            cur = cur.next;
        }
        return null;
    }

    public boolean containsKey(K key) {
        return get(key) != null;
    }

    public boolean remove(K key) {
        int idx = hash(key);
        Entry<K, V> cur = buckets[idx], prev = null;
        while (cur != null) {
            if (java.util.Objects.equals(cur.key, key)) {
                if (prev == null) buckets[idx] = cur.next;
                else prev.next = cur.next;
                size--;
                return true;
            }
            prev = cur;
            cur = cur.next;
        }
        return false;
    }

    public int size() { return size; }
    public int capacity() { return capacity; }
    public double loadFactor() { return (double) size / capacity; }

    /** 扩容：新建更大的表，把所有 entry 重新哈希 */
    @SuppressWarnings("unchecked")
    private void rehash() {
        int oldCapacity = capacity;
        Entry<K, V>[] oldBuckets = buckets;

        int newCapacity = nextPrime(oldCapacity * 2 + 1);
        if (verbose) {
            System.out.println("  [rehash] capacity " + oldCapacity + " -> " + newCapacity);
        }

        capacity = newCapacity;
        buckets = new Entry[newCapacity];
        // size 保持不变，重新计数会减到 0 再加回来
        int oldSize = size;
        size = 0;

        for (int i = 0; i < oldCapacity; i++) {
            Entry<K, V> cur = oldBuckets[i];
            while (cur != null) {
                Entry<K, V> next = cur.next;  // 保存 next
                // 重新哈希到新表
                int newIdx = hash(cur.key);
                cur.next = buckets[newIdx];   // 头插到新桶
                buckets[newIdx] = cur;
                size++;
                cur = next;
            }
        }

        if (verbose) {
            System.out.println("  [rehash] 迁移 " + oldSize + " 个 entry, 新装填因子 "
                + String.format("%.3f", (double) size / capacity));
        }
    }

    /** 打印桶分布 */
    public void printStructure() {
        for (int i = 0; i < capacity; i++) {
            StringBuilder sb = new StringBuilder();
            sb.append("bucket[").append(i).append("]: ");
            Entry<K, V> cur = buckets[i];
            if (cur == null) {
                sb.append("—");
            } else {
                while (cur != null) {
                    sb.append("→ ").append(cur.key).append(":").append(cur.value);
                    cur = cur.next;
                    if (cur != null) sb.append(" ");
                }
            }
            System.out.println(sb);
        }
    }

    /** 统计每个桶的链长，返回最大链长 */
    public int maxChainLength() {
        int max = 0;
        for (int i = 0; i < capacity; i++) {
            int len = 0;
            Entry<K, V> cur = buckets[i];
            while (cur != null) { len++; cur = cur.next; }
            if (len > max) max = len;
        }
        return max;
    }
}

class hashtable_impl {

    public static void main(String[] args) {

        System.out.println("===== 1. 基本 put/get/remove =====");
        MyHashMap<String, Integer> map = new MyHashMap<>(7, 0.75);
        map.put("apple", 10);
        map.put("banana", 20);
        map.put("cherry", 30);
        map.put("date", 40);
        System.out.println("get(apple) = " + map.get("apple"));
        System.out.println("get(banana) = " + map.get("banana"));
        System.out.println("get(unknown) = " + map.get("unknown"));
        System.out.println("size = " + map.size());
        System.out.println("containsKey(cherry) = " + map.containsKey("cherry"));
        System.out.println("containsKey(grape) = " + map.containsKey("grape"));
        System.out.println("remove(banana) = " + map.remove("banana"));
        System.out.println("get(banana) after remove = " + map.get("banana"));
        System.out.println("size = " + map.size());

        System.out.println();
        System.out.println("===== 2. 更新已存在的 key =====");
        map.put("apple", 999);
        System.out.println("get(apple) after update = " + map.get("apple"));
        System.out.println("size = " + map.size() + " (更新不增加 size)");

        System.out.println();
        System.out.println("===== 3. 扩容 rehash 全过程 (verbose) =====");
        // 初始容量 5(→质数7)，阈值 0.75 → 插入 6 个元素时 6/7≈0.857>0.75 触发
        MyHashMap<Integer, String> rmap = new MyHashMap<>(5, 0.75, true);
        System.out.println("初始: capacity=" + rmap.capacity() + ", size=" + rmap.size());
        for (int i = 1; i <= 10; i++) {
            System.out.println("put(" + i + ", \"v" + i + "\")");
            rmap.put(i, "v" + i);
            System.out.println("  size=" + rmap.size()
                + ", capacity=" + rmap.capacity()
                + ", loadFactor=" + String.format("%.3f", rmap.loadFactor()));
        }

        System.out.println();
        System.out.println("===== 4. rehash 后数据完整性验证 =====");
        boolean allOk = true;
        for (int i = 1; i <= 10; i++) {
            String v = rmap.get(i);
            if (!("v" + i).equals(v)) {
                System.out.println("  FAIL: get(" + i + ") = " + v);
                allOk = false;
            }
        }
        System.out.println("所有 10 个 entry 查询正确: " + allOk);
        System.out.println("最终 capacity = " + rmap.capacity());
        System.out.println("最终 size = " + rmap.size());
        System.out.println("最终 loadFactor = " + String.format("%.3f", rmap.loadFactor()));
        System.out.println("最大链长 = " + rmap.maxChainLength());

        System.out.println();
        System.out.println("===== 5. rehash 前后链长对比 =====");
        // 不扩容的小表
        MyHashMap<Integer, String> small = new MyHashMap<>(7, 99.0); // 阈值极高→永不扩容
        for (int i = 1; i <= 20; i++) small.put(i, "v" + i);
        System.out.println("不扩容 (capacity=" + small.capacity() + ", size=" + small.size() + "):");
        System.out.println("  最大链长 = " + small.maxChainLength());
        // 会扩容的大表
        MyHashMap<Integer, String> big = new MyHashMap<>(7, 0.75);
        for (int i = 1; i <= 20; i++) big.put(i, "v" + i);
        System.out.println("自动扩容 (capacity=" + big.capacity() + ", size=" + big.size() + "):");
        System.out.println("  最大链长 = " + big.maxChainLength());
        System.out.println("  → 扩容后链长显著缩短，查找更快");

        System.out.println();
        System.out.println("===== 6. rehash 后桶分布 =====");
        System.out.println("rmap 桶分布:");
        rmap.printStructure();

        System.out.println();
        System.out.println("===== 7. 边界测试 =====");
        MyHashMap<String, Integer> edge = new MyHashMap<>(3, 0.75);
        edge.put(null, 0);
        System.out.println("put(null, 0), get(null) = " + edge.get(null));
        edge.put(null, 100);
        System.out.println("put(null, 100), get(null) = " + edge.get(null) + " (更新)");
        System.out.println("remove(null) = " + edge.remove(null));
        System.out.println("get(null) = " + edge.get(null));
    }
}

// 预期输出:
// ===== 1. 基本 put/get/remove =====
// get(apple) = 10
// get(banana) = 20
// get(unknown) = null
// size = 4
// containsKey(cherry) = true
// containsKey(grape) = false
// remove(banana) = true
// get(banana) after remove = null
// size = 3
//
// ===== 2. 更新已存在的 key =====
// get(apple) after update = 999
// size = 3 (更新不增加 size)
//
// ===== 3. 扩容 rehash 全过程 (verbose) =====
// 初始: capacity=5, size=0
// put(1, "v1")
//   size=1, capacity=5, loadFactor=0.200
// put(2, "v2")
//   size=2, capacity=5, loadFactor=0.400
// put(3, "v3")
//   size=3, capacity=5, loadFactor=0.600
// put(4, "v4")
//   [rehash] 装填因子 0.800 > 0.75，触发扩容
//   [rehash] capacity 5 -> 11
//   [rehash] 迁移 4 个 entry, 新装填因子 0.364
//   size=4, capacity=11, loadFactor=0.364
// put(5, "v5")
//   size=5, capacity=11, loadFactor=0.455
// put(6, "v6")
//   size=6, capacity=11, loadFactor=0.545
// put(7, "v7")
//   size=7, capacity=11, loadFactor=0.636
// put(8, "v8")
//   size=8, capacity=11, loadFactor=0.727
// put(9, "v9")
//   [rehash] 装填因子 0.818 > 0.75，触发扩容
//   [rehash] capacity 11 -> 23
//   [rehash] 迁移 9 个 entry, 新装填因子 0.391
//   size=9, capacity=23, loadFactor=0.391
// put(10, "v10")
//   size=10, capacity=23, loadFactor=0.435
//
// ===== 4. rehash 后数据完整性验证 =====
// 所有 10 个 entry 查询正确: true
// 最终 capacity = 23
// 最终 size = 10
// 最终 loadFactor = 0.435
// 最大链长 = 1
//
// ===== 5. rehash 前后链长对比 =====
// 不扩容 (capacity=7, size=20):
//   最大链长 = 3
// 自动扩容 (capacity=37, size=20):
//   最大链长 = 1
//   → 扩容后链长显著缩短，查找更快
//
// ===== 6. rehash 后桶分布 =====
// rmap 桶分布:
// bucket[0]: —
// bucket[1]: → 1:v1
// bucket[2]: → 2:v2
// bucket[3]: → 3:v3
// bucket[4]: → 4:v4
// bucket[5]: → 5:v5
// bucket[6]: → 6:v6
// bucket[7]: → 7:v7
// bucket[8]: → 8:v8
// bucket[9]: → 9:v9
// bucket[10]: → 10:v10
// bucket[11]: —
// bucket[12]: —
// bucket[13]: —
// bucket[14]: —
// bucket[15]: —
// bucket[16]: —
// bucket[17]: —
// bucket[18]: —
// bucket[19]: —
// bucket[20]: —
// bucket[21]: —
// bucket[22]: —
//
// ===== 7. 边界测试 =====
// put(null, 0), get(null) = 0
// put(null, 100), get(null) = 100 (更新)
// remove(null) = true
// get(null) = null

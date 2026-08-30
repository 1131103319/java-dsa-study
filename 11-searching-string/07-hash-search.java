import java.util.HashMap;
import java.util.Map;

/**
 * 哈希查找 (Hash Search)
 * 用哈希函数将 key 映射到桶位置，平均 O(1) 查找。
 * 对比 BST 的 O(log n)，哈希查找更快但无序。
 * 本例演示：手动实现简单哈希表（链地址法）+ Java HashMap 对比。
 */
class HashSearch {

    // 简单哈希表：链地址法
    static class SimpleHashTable {
        private static class Entry {
            int key; String value; Entry next;
            Entry(int k, String v) { key = k; value = v; }
        }
        private Entry[] table;
        private int size;

        SimpleHashTable(int capacity) {
            table = new Entry[capacity];
            size = capacity;
        }

        private int hash(int key) {
            return Math.abs(key % size);
        }

        void put(int key, String value) {
            int idx = hash(key);
            Entry e = new Entry(key, value);
            e.next = table[idx];
            table[idx] = e;
        }

        String get(int key) {
            int idx = hash(key);
            Entry cur = table[idx];
            int comparisons = 0;
            while (cur != null) {
                comparisons++;
                if (cur.key == key) {
                    System.out.println("  key=" + key + " -> 桶" + idx + " 比较" + comparisons + "次 -> 找到: " + cur.value);
                    return cur.value;
                }
                cur = cur.next;
            }
            System.out.println("  key=" + key + " -> 桶" + idx + " 比较" + comparisons + "次 -> 未找到");
            return null;
        }

        void printBuckets() {
            for (int i = 0; i < size; i++) {
                System.out.print("  桶" + i + ": ");
                Entry cur = table[i];
                if (cur == null) { System.out.println("空"); continue; }
                StringBuilder sb = new StringBuilder();
                while (cur != null) {
                    if (sb.length() > 0) sb.append(" ");
                    sb.append("[").append(cur.key).append(":").append(cur.value).append("]");
                    cur = cur.next;
                }
                System.out.println(sb);
            }
        }
    }

    public static void main(String[] args) {
        SimpleHashTable ht = new SimpleHashTable(7);
        ht.put(10, "Alice");
        ht.put(20, "Bob");
        ht.put(5, "Carol");
        ht.put(14, "Dave");
        ht.put(28, "Eve");
        ht.put(33, "Frank");

        System.out.println("=== 简单哈希表 (模7) ===");
        ht.printBuckets();

        System.out.println("查找:");
        ht.get(14);
        ht.get(5);
        ht.get(99);

        System.out.println();
        System.out.println("=== Java HashMap 对比 ===");
        Map<Integer, String> map = new HashMap<>();
        map.put(10, "Alice");
        map.put(20, "Bob");
        map.put(5, "Carol");
        System.out.println("get(20) = " + map.get(20));
        System.out.println("get(99) = " + map.get(99));
        System.out.println("containsKey(5) = " + map.containsKey(5));
    }
}
// 预期输出:
// === 简单哈希表 (模7) ===
//   桶0: [28:Eve] [14:Dave]
//   桶1: 空
//   桶2: 空
//   桶3: [10:Alice]
//   桶4: 空
//   桶5: [33:Frank] [5:Carol]
//   桶6: [20:Bob]
// 查找:
//   key=14 -> 桶0 比较2次 -> 找到: Dave
//   key=5 -> 桶5 比较2次 -> 找到: Carol
//   key=99 -> 桶1 比较0次 -> 未找到
//
// === Java HashMap 对比 ===
// get(20) = Bob
// get(99) = null
// containsKey(5) = true

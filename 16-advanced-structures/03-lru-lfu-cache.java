import java.util.*;

/**
 * LRU / LFU 缓存实现 —— 哈希表 + 双向链表
 *
 * LRU (Least Recently Used)：淘汰最久未访问。哈希表 + 双向链表，访问/更新 O(1)。
 *   访问命中 → 移到链表头部；未命中淘汰尾部。
 * LFU (Least Frequently Used)：淘汰访问频率最低的。频率相同时淘汰最久未访问。
 *
 * 预期输出:
 * === LRU 缓存 (容量=3) ===
 * put(1,10) put(2,20) put(3,30) -> [3:30 2:20 1:10]
 * get(1) = 10
 * [1:10 3:30 2:20]
 * put(4,40) 淘汰 LRU -> [4:40 1:10 3:30]
 * get(2) = -1
 *
 * === LFU 缓存 (容量=2) ===
 * put(1,1) put(2,2) -> [1:1(f=1) 2:2(f=1)]
 * get(1) = 1
 * [1:1(f=2) 2:2(f=1)]
 * put(3,3) 淘汰 freq 最低 -> [1:1(f=2) 3:3(f=1)]
 * get(2) = -1
 * get(3) = 3
 * put(4,4) 淘汰 freq 最低且最久未访问 -> [3:3(f=2) 4:4(f=1)]
 * get(1) = -1
 * get(3) = 3
 * get(4) = 4
 */
class LruLfuCache {

    // ===== LRU：哈希 + 双向链表 =====
    static class LRUCache {
        static class DNode {
            int key, val;
            DNode prev, next;
            DNode(int k, int v) { key = k; val = v; }
        }

        final int capacity;
        int size;
        final DNode head = new DNode(0, 0); // 哨兵头
        final DNode tail = new DNode(0, 0); // 哨兵尾
        final Map<Integer, DNode> map = new HashMap<>();

        LRUCache(int capacity) {
            this.capacity = capacity;
            head.next = tail;
            tail.prev = head;
        }

        void remove(DNode n) {
            n.prev.next = n.next;
            n.next.prev = n.prev;
        }

        void addToHead(DNode n) {
            n.next = head.next;
            n.prev = head;
            head.next.prev = n;
            head.next = n;
        }

        void moveToHead(DNode n) { remove(n); addToHead(n); }

        DNode removeTail() {
            DNode n = tail.prev;
            remove(n);
            return n;
        }

        int get(int key) {
            DNode n = map.get(key);
            if (n == null) return -1;
            moveToHead(n);
            return n.val;
        }

        void put(int key, int val) {
            DNode n = map.get(key);
            if (n != null) {
                n.val = val;
                moveToHead(n);
            } else {
                DNode node = new DNode(key, val);
                map.put(key, node);
                addToHead(node);
                size++;
                if (size > capacity) {
                    DNode evicted = removeTail();
                    map.remove(evicted.key);
                    size--;
                }
            }
        }

        // 返回当前缓存内容（从头到尾 = 最近→最久）
        String snapshot() {
            StringBuilder sb = new StringBuilder();
            DNode cur = head.next;
            while (cur != tail) {
                sb.append(cur.key).append(":").append(cur.val).append(" ");
                cur = cur.next;
            }
            return sb.toString().trim();
        }
    }

    // ===== LFU：哈希 + 频率链表 =====
    static class LFUCache {
        final int capacity;
        int size;
        int minFreq; // 当前最小频率
        final Map<Integer, int[]> valFreq = new HashMap<>(); // key -> [val, freq]
        final Map<Integer, LinkedHashSet<Integer>> freqMap = new HashMap<>(); // freq -> 有序 key 集合

        LFUCache(int capacity) { this.capacity = capacity; }

        void touch(int key) {
            int f = valFreq.get(key)[1];
            freqMap.get(f).remove(key);
            // 更新 minFreq
            if (f == minFreq && freqMap.get(f).isEmpty()) {
                freqMap.remove(f);
                minFreq++;
            }
            int nf = f + 1;
            valFreq.get(key)[1] = nf;
            freqMap.computeIfAbsent(nf, k -> new LinkedHashSet<>()).add(key);
        }

        int get(int key) {
            if (!valFreq.containsKey(key)) return -1;
            touch(key);
            return valFreq.get(key)[0];
        }

        void put(int key, int val) {
            if (capacity <= 0) return;
            if (valFreq.containsKey(key)) {
                valFreq.get(key)[0] = val;
                touch(key);
                return;
            }
            if (size >= capacity) {
                // 淘汰 minFreq 中最久未访问的（LinkedHashSet 第一个）
                int evict = freqMap.get(minFreq).iterator().next();
                freqMap.get(minFreq).remove(evict);
                if (freqMap.get(minFreq).isEmpty()) freqMap.remove(minFreq);
                valFreq.remove(evict);
                size--;
            }
            valFreq.put(key, new int[]{val, 1});
            freqMap.computeIfAbsent(1, k -> new LinkedHashSet<>()).add(key);
            minFreq = 1;
            size++;
        }

        String snapshot() {
            StringBuilder sb = new StringBuilder();
            for (Map.Entry<Integer, int[]> e : valFreq.entrySet())
                sb.append(e.getKey()).append(":").append(e.getValue()[0])
                  .append("(f=").append(e.getValue()[1]).append(") ");
            return sb.toString().trim();
        }
    }

    public static void main(String[] args) {
        // ===== LRU 演示 =====
        System.out.println("=== LRU 缓存 (容量=3) ===");
        LRUCache lru = new LRUCache(3);
        lru.put(1, 10); lru.put(2, 20); lru.put(3, 30);
        System.out.println("put(1,10) put(2,20) put(3,30) -> [" + lru.snapshot() + "]");
        System.out.println("get(1) = " + lru.get(1)); // 1 移到头部
        System.out.println("[" + lru.snapshot() + "]");
        lru.put(4, 40); // 淘汰最久未访问的 = 2
        System.out.println("put(4,40) 淘汰 LRU -> [" + lru.snapshot() + "]");
        System.out.println("get(2) = " + lru.get(2)); // -1 已被淘汰
        System.out.println();

        // ===== LFU 演示 =====
        System.out.println("=== LFU 缓存 (容量=2) ===");
        LFUCache lfu = new LFUCache(2);
        lfu.put(1, 1);   // {1:1(f=1)}
        lfu.put(2, 2);   // {1:1(f=1), 2:2(f=1)}
        System.out.println("put(1,1) put(2,2) -> [" + lfu.snapshot() + "]");
        System.out.println("get(1) = " + lfu.get(1)); // 1 freq->2
        System.out.println("[" + lfu.snapshot() + "]");
        lfu.put(3, 3);   // 容量满，淘汰 freq 最小的；1(f=2) 2(f=1) → 淘汰 2
        System.out.println("put(3,3) 淘汰 freq 最低 -> [" + lfu.snapshot() + "]");
        System.out.println("get(2) = " + lfu.get(2)); // -1 已淘汰
        System.out.println("get(3) = " + lfu.get(3)); // 3
        lfu.put(4, 4);   // 1(f=2) 3(f=2)，淘汰最久未访问的 1
        System.out.println("put(4,4) 淘汰 freq 最低且最久未访问 -> [" + lfu.snapshot() + "]");
        System.out.println("get(1) = " + lfu.get(1)); // -1 已淘汰
        System.out.println("get(3) = " + lfu.get(3)); // 3
        System.out.println("get(4) = " + lfu.get(4)); // 4
    }
}

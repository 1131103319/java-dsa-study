import java.util.Arrays;

/**
 * 01-hash-collision: 哈希函数与冲突解决（链地址 / 开放寻址）
 *
 * 六角色：
 * - 比喻师：哈希表 = 快递柜按编号分区；冲突 = 两个包裹算出同一柜号
 * - 描述师：除留余数法 / 乘法哈希；链地址法 / 线性探测 / 二次探测
 * - 动机师：直接寻址 O(1) 但空间爆炸，哈希压缩空间 → 必然冲突
 * - 拆解师：逐行拆解 hash、probe、链表插入
 * - 代码师：本文件可运行
 * - 易错师：删除标记、聚类、装填因子
 */
class hash_collision {

    // ===================== 哈希函数 ====================

    /** 除留余数法：hash(key) = key mod m，m 取质数 */
    static int hashDiv(int key, int m) {
        return (key & 0x7FFFFFFF) % m;   // 屏蔽符号位，避免负数
    }

    /** 乘法哈希法：hash(key) = floor(m * (A*key mod 1))，A = (√5-1)/2 ≈ 0.618 */
    static int hashMult(int key, int m) {
        double A = (Math.sqrt(5) - 1) / 2;
        double frac = (key * A) - Math.floor(key * A);  // 取小数部分
        return (int) Math.floor(m * frac);
    }

    // ===================== 链地址法 (Separate Chaining) ====================

    /** 链表节点 */
    static class ChainNode {
        int key;
        String value;
        ChainNode next;
        ChainNode(int k, String v) { key = k; value = v; }
    }

    static class ChainHashMap {
        private ChainNode[] buckets;
        private int m;
        private int size;

        @SuppressWarnings("unchecked")
        ChainHashMap(int capacity) {
            this.m = capacity;
            this.buckets = new ChainNode[m];
            this.size = 0;
        }

        private int idx(int key) {
            return (key & 0x7FFFFFFF) % m;
        }

        void put(int key, String value) {
            int i = idx(key);
            ChainNode cur = buckets[i];
            while (cur != null) {
                if (cur.key == key) { cur.value = value; return; }
                cur = cur.next;
            }
            // 头插法
            ChainNode node = new ChainNode(key, value);
            node.next = buckets[i];
            buckets[i] = node;
            size++;
        }

        String get(int key) {
            int i = idx(key);
            ChainNode cur = buckets[i];
            while (cur != null) {
                if (cur.key == key) return cur.value;
                cur = cur.next;
            }
            return null;
        }

        boolean remove(int key) {
            int i = idx(key);
            ChainNode cur = buckets[i], prev = null;
            while (cur != null) {
                if (cur.key == key) {
                    if (prev == null) buckets[i] = cur.next;
                    else prev.next = cur.next;
                    size--;
                    return true;
                }
                prev = cur;
                cur = cur.next;
            }
            return false;
        }

        void printStructure() {
            for (int i = 0; i < m; i++) {
                StringBuilder sb = new StringBuilder();
                sb.append("bucket[").append(i).append("]: ");
                ChainNode cur = buckets[i];
                if (cur == null) { sb.append("null"); }
                else {
                    while (cur != null) {
                        sb.append("-> ").append(cur.key).append(":").append(cur.value);
                        cur = cur.next;
                        if (cur != null) sb.append(" ");
                    }
                }
                System.out.println(sb);
            }
        }

        int size() { return size; }
    }

    // ===================== 开放寻址法 - 线性探测 ====================

    static class LinearProbeHashMap {
        private int[] keys;
        private String[] vals;
        private int m;
        private int size;
        private static final int EMPTY = Integer.MIN_VALUE;  // 标记空槽
        private static final int DELETED = Integer.MAX_VALUE; // 墓碑标记

        LinearProbeHashMap(int capacity) {
            this.m = capacity;
            this.keys = new int[m];
            this.vals = new String[m];
            Arrays.fill(keys, EMPTY);
            this.size = 0;
        }

        private int hash(int key) { return (key & 0x7FFFFFFF) % m; }

        void put(int key, String value) {
            if (size >= m - 1) throw new RuntimeException("表满");
            int i = hash(key);
            int start = i;
            // 跳过非空且非墓碑的非目标
            while (keys[i] != EMPTY && keys[i] != DELETED && keys[i] != key) {
                i = (i + 1) % m;
                if (i == start) throw new RuntimeException("表满");
            }
            if (keys[i] == EMPTY || keys[i] == DELETED) {
                keys[i] = key;
                size++;
            }
            vals[i] = value;
        }

        String get(int key) {
            int i = hash(key);
            int start = i;
            while (keys[i] != EMPTY) {
                if (keys[i] != DELETED && keys[i] == key) return vals[i];
                i = (i + 1) % m;
                if (i == start) break;
            }
            return null;
        }

        /** 删除：需要留墓碑，否则会打断探测链 */
        boolean remove(int key) {
            int i = hash(key);
            int start = i;
            while (keys[i] != EMPTY) {
                if (keys[i] != DELETED && keys[i] == key) {
                    keys[i] = DELETED;
                    vals[i] = null;
                    size--;
                    return true;
                }
                i = (i + 1) % m;
                if (i == start) break;
            }
            return false;
        }

        void printStructure() {
            for (int i = 0; i < m; i++) {
                String tag;
                if (keys[i] == EMPTY) tag = "EMPTY";
                else if (keys[i] == DELETED) tag = "DELETED";
                else tag = keys[i] + ":" + vals[i];
                System.out.println("slot[" + i + "]: " + tag);
            }
        }

        int size() { return size; }
    }

    // ===================== 开放寻址法 - 二次探测 ====================

    static class QuadraticProbeHashMap {
        private int[] keys;
        private String[] vals;
        private int m;
        private int size;
        private static final int EMPTY = Integer.MIN_VALUE;

        QuadraticProbeHashMap(int capacity) {
            this.m = capacity;
            this.keys = new int[m];
            this.vals = new String[m];
            Arrays.fill(keys, EMPTY);
            this.size = 0;
        }

        private int hash(int key) { return (key & 0x7FFFFFFF) % m; }

        void put(int key, String value) {
            if (size >= m / 2) throw new RuntimeException("装填因子>0.5, 二次探测可能失败");
            int h = hash(key);
            for (int j = 0; j < m; j++) {
                // 探测序列: h, h+1, h+4, h+9, ... (h + j^2) mod m
                int i = (h + j * j) % m;
                if (keys[i] == EMPTY || keys[i] == key) {
                    if (keys[i] == EMPTY) size++;
                    keys[i] = key;
                    vals[i] = value;
                    return;
                }
            }
            throw new RuntimeException("插入失败");
        }

        String get(int key) {
            int h = hash(key);
            for (int j = 0; j < m; j++) {
                int i = (h + j * j) % m;
                if (keys[i] == EMPTY) return null;
                if (keys[i] == key) return vals[i];
            }
            return null;
        }

        void printStructure() {
            for (int i = 0; i < m; i++) {
                String tag = (keys[i] == EMPTY) ? "EMPTY" : keys[i] + ":" + vals[i];
                System.out.println("slot[" + i + "]: " + tag);
            }
        }

        int size() { return size; }
    }

    // ===================== 主方法：演示 ====================

    public static void main(String[] args) {
        System.out.println("===== 1. 哈希函数演示 =====");
        System.out.println("除留余数法 hashDiv(key, 13):");
        int[] testKeys = {10, 23, 36, 49, 62, 75};
        for (int k : testKeys) {
            System.out.println("  hashDiv(" + k + ", 13) = " + hashDiv(k, 13));
        }
        System.out.println("乘法哈希 hashMult(key, 13):");
        for (int k : testKeys) {
            System.out.println("  hashMult(" + k + ", 13) = " + hashMult(k, 13));
        }

        System.out.println();
        System.out.println("===== 2. 链地址法演示 =====");
        // 选 m=7，刻意制造冲突
        ChainHashMap chain = new ChainHashMap(7);
        // 10%7=3, 17%7=3, 24%7=3 → 三个冲突到 bucket[3]
        chain.put(10, "ten");
        chain.put(17, "seventeen");
        chain.put(24, "twenty-four");
        chain.put(3, "three");   // 3%7=3 → 也冲突
        chain.put(5, "five");    // 5%7=5
        System.out.println("插入 {10,17,24,3,5} 后结构 (m=7):");
        chain.printStructure();
        System.out.println("get(17) = " + chain.get(17));
        System.out.println("get(99) = " + chain.get(99));
        System.out.println("size = " + chain.size());
        System.out.println("删除 17:");
        chain.remove(17);
        chain.printStructure();
        System.out.println("get(17) after remove = " + chain.get(17));
        System.out.println("get(24) after remove = " + chain.get(24) + "  (链不断)");
        System.out.println("size = " + chain.size());

        System.out.println();
        System.out.println("===== 3. 线性探测演示 =====");
        LinearProbeHashMap lin = new LinearProbeHashMap(7);
        // 10%7=3, 17%7=3→冲突→探测到4, 24%7=3→冲突→探测4(被17占)→探测5
        lin.put(10, "ten");
        lin.put(17, "seventeen");
        lin.put(24, "twenty-four");
        System.out.println("插入 {10,17,24} 后 (m=7):");
        lin.printStructure();
        System.out.println("get(24) = " + lin.get(24));
        System.out.println("删除 17 (留墓碑):");
        lin.remove(17);
        lin.printStructure();
        System.out.println("get(24) after remove 17 = " + lin.get(24) + "  (墓碑不打断探测)");
        System.out.println("再插入 31 (31%7=3→冲突→探测4是墓碑→放入4):");
        lin.put(31, "thirty-one");
        lin.printStructure();

        System.out.println();
        System.out.println("===== 4. 二次探测演示 =====");
        QuadraticProbeHashMap quad = new QuadraticProbeHashMap(13);
        // 故意制造冲突：7,20,33,46 都 hash 到 7
        quad.put(7, "seven");
        quad.put(20, "twenty");
        quad.put(33, "thirty-three");
        quad.put(46, "forty-six");
        System.out.println("插入 {7,20,33,46} 后 (m=13):");
        quad.printStructure();
        System.out.println("探测序列分析 (key=7, h=7):");
        System.out.println("  j=0: slot[" + (7 % 13) + "]");
        System.out.println("  j=1: slot[" + ((7 + 1) % 13) + "]");
        System.out.println("  j=2: slot[" + ((7 + 4) % 13) + "]");
        System.out.println("  j=3: slot[" + ((7 + 9) % 13) + "]");
        System.out.println("get(46) = " + quad.get(46));
        System.out.println("get(7)  = " + quad.get(7));
        System.out.println("size = " + quad.size());

        System.out.println();
        System.out.println("===== 5. 冲突对比小结 =====");
        System.out.println("链地址法: 冲突→挂链表, 删除简单, 空间额外开销(指针)");
        System.out.println("线性探测: 冲突→+1+1..., 一次聚类, 删除需墓碑");
        System.out.println("二次探测: 冲突→+1+4+9..., 避免一次聚类, 二次聚类仍存");
    }
}

// 预期输出:
// ===== 1. 哈希函数演示 =====
// 除留余数法 hashDiv(key, 13):
//   hashDiv(10, 13) = 10
//   hashDiv(23, 13) = 10
//   hashDiv(36, 13) = 10
//   hashDiv(49, 13) = 10
//   hashDiv(62, 13) = 10
//   hashDiv(75, 13) = 10
// 乘法哈希 hashMult(key, 13):
//   hashMult(10, 13) = 2
//   hashMult(23, 13) = 2
//   hashMult(36, 13) = 3
//   hashMult(49, 13) = 3
//   hashMult(62, 13) = 4
//   hashMult(75, 13) = 4
//
// ===== 2. 链地址法演示 =====
// 插入 {10,17,24,3,5} 后结构 (m=7):
// bucket[0]: null
// bucket[1]: null
// bucket[2]: null
// bucket[3]: -> 3:three -> 24:twenty-four -> 17:seventeen -> 10:ten
// bucket[4]: null
// bucket[5]: -> 5:five
// bucket[6]: null
// get(17) = seventeen
// get(99) = null
// size = 5
// 删除 17:
// bucket[0]: null
// bucket[1]: null
// bucket[2]: null
// bucket[3]: -> 3:three -> 24:twenty-four -> 10:ten
// bucket[4]: null
// bucket[5]: -> 5:five
// bucket[6]: null
// get(17) after remove = null
// get(24) after remove = twenty-four  (链不断)
// size = 4
//
// ===== 3. 线性探测演示 =====
// 插入 {10,17,24} 后 (m=7):
// slot[0]: EMPTY
// slot[1]: EMPTY
// slot[2]: EMPTY
// slot[3]: 10:ten
// slot[4]: 17:seventeen
// slot[5]: 24:twenty-four
// slot[6]: EMPTY
// get(24) = twenty-four
// 删除 17 (留墓碑):
// slot[0]: EMPTY
// slot[1]: EMPTY
// slot[2]: EMPTY
// slot[3]: 10:ten
// slot[4]: DELETED
// slot[5]: 24:twenty-four
// slot[6]: EMPTY
// get(24) after remove 17 = twenty-four  (墓碑不打断探测)
// 再插入 31 (31%7=3→冲突→探测4是墓碑→放入4):
// slot[0]: EMPTY
// slot[1]: EMPTY
// slot[2]: EMPTY
// slot[3]: 10:ten
// slot[4]: 31:thirty-one
// slot[5]: 24:twenty-four
// slot[6]: EMPTY
//
// ===== 4. 二次探测演示 =====
// 插入 {7,20,33,46} 后 (m=13):
// slot[0]: EMPTY
// slot[1]: EMPTY
// slot[2]: EMPTY
// slot[3]: 46:forty-six
// slot[4]: EMPTY
// slot[5]: EMPTY
// slot[6]: EMPTY
// slot[7]: 7:seven
// slot[8]: 20:twenty
// slot[9]: EMPTY
// slot[10]: EMPTY
// slot[11]: 33:thirty-three
// slot[12]: EMPTY
// 探测序列分析 (key=7, h=7):
//   j=0: slot[7]
//   j=1: slot[8]
//   j=2: slot[11]
//   j=3: slot[3]
// get(46) = forty-six
// get(7)  = seven
// size = 4
//
// ===== 5. 冲突对比小结 =====
// 链地址法: 冲突→挂链表, 删除简单, 空间额外开销(指针)
// 线性探测: 冲突→+1+1..., 一次聚类, 删除需墓碑
// 二次探测: 冲突→+1+4+9..., 避免一次聚类, 二次聚类仍存

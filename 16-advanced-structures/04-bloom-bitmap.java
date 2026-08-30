/**
 * 布隆过滤器与位图 BitMap —— 概率空间结构
 *
 * 位图 BitMap：用每一位表示一个整数是否存在，极致压缩空间。
 * 布隆过滤器：k 个哈希函数 + 位数组，支持 O(1) 插入与查询；
 *   特点：可能有假阳性(误判存在)，绝无假阴性(存在的一定查得到)。
 *
 * 预期输出:
 * === 位图 BitMap ===
 * 插入: 1 3 7 100 255 
 * contains(7) = true
 * contains(8) = false
 * 位图大小(bits): 256
 * 已设置位数: 5
 *
 * === 布隆过滤器 BloomFilter ===
 * 参数: m=959 bits, k=7 个哈希函数
 * 插入元素: apple banana cherry date 
 * 测试(已插入的应都为可能存在):
 *   apple = 可能存在
 *   banana = 可能存在
 *   cherry = 可能存在
 *   date = 可能存在
 * 测试(未插入的):
 *   grape = 不存在
 *   lemon = 不存在
 *   mango = 不存在
 * 误判测试(100个未插入元素): 误判数=0, 误判率=0.00%
 */
class BloomBitMap {

    // ===== 位图 BitMap（手写，用 long 数组） =====
    static class BitMap {
        long[] bits;
        int size; // 位数

        BitMap(int size) {
            this.size = size;
            this.bits = new long[(size + 63) / 64];
        }

        void set(int idx) {
            bits[idx / 64] |= (1L << (idx % 64));
        }

        boolean get(int idx) {
            return (bits[idx / 64] & (1L << (idx % 64))) != 0;
        }

        void clear(int idx) {
            bits[idx / 64] &= ~(1L << (idx % 64));
        }

        int count() {
            int c = 0;
            for (long x : bits) c += Long.bitCount(x);
            return c;
        }
    }

    // ===== 布隆过滤器 =====
    static class BloomFilter {
        BitMap bits;
        int k;          // 哈希函数个数
        int m;          // 位数组大小
        int seed;       // 随机种子

        BloomFilter(int expectedN, double falsePositiveRate) {
            // 最优参数：m = -n*ln(p) / (ln2)^2, k = (m/n)*ln2
            this.m = (int) Math.ceil(-expectedN * Math.log(falsePositiveRate) / (Math.log(2) * Math.log(2)));
            this.k = Math.max(1, (int) Math.round((double) m / expectedN * Math.log(2)));
            this.bits = new BitMap(m);
            this.seed = 0x9e3779b9;
        }

        // 双哈希法：用两个基础哈希 h1、h2 生成 k 个哈希值
        // h_i(x) = (h1 + i*h2) % m，避免实现 k 个独立哈希函数
        int hash(String s, int i) {
            int h1 = s.hashCode();
            int h2 = mix(h1 ^ seed);
            return Math.floorMod((int) (((long) h1 + (long) i * h2) % m), m);
        }

        static int mix(int x) {
            x ^= x >>> 16;
            x *= 0x85ebca6b;
            x ^= x >>> 13;
            x *= 0xc2b2ae35;
            x ^= x >>> 16;
            return x;
        }

        void add(String s) {
            for (int i = 0; i < k; i++) bits.set(hash(s, i));
        }

        boolean mightContain(String s) {
            for (int i = 0; i < k; i++)
                if (!bits.get(hash(s, i))) return false;
            return true;
        }
    }

    public static void main(String[] args) {
        // ===== 位图 =====
        System.out.println("=== 位图 BitMap ===");
        BitMap bm = new BitMap(256);
        int[] insert = {1, 3, 7, 100, 255};
        System.out.print("插入: ");
        for (int x : insert) { bm.set(x); System.out.print(x + " "); }
        System.out.println();
        System.out.println("contains(7) = " + bm.get(7));
        System.out.println("contains(8) = " + bm.get(8));
        System.out.println("位图大小(bits): " + bm.size);
        System.out.println("已设置位数: " + bm.count());
        System.out.println();

        // ===== 布隆过滤器 =====
        System.out.println("=== 布隆过滤器 BloomFilter ===");
        BloomFilter bf = new BloomFilter(100, 0.01);
        System.out.println("参数: m=" + bf.m + " bits, k=" + bf.k + " 个哈希函数");
        String[] words = {"apple", "banana", "cherry", "date"};
        System.out.print("插入元素: ");
        for (String w : words) { bf.add(w); System.out.print(w + " "); }
        System.out.println();

        System.out.println("测试(已插入的应都为可能存在):");
        for (String w : words)
            System.out.println("  " + w + " = " + (bf.mightContain(w) ? "可能存在" : "不存在"));

        String[] absent = {"grape", "lemon", "mango"};
        System.out.println("测试(未插入的):");
        for (String w : absent)
            System.out.println("  " + w + " = " + (bf.mightContain(w) ? "可能存在" : "不存在"));

        // 误判率统计：插入 100 个，再用 100 个未插入的测试假阳性
        BloomFilter bf2 = new BloomFilter(100, 0.01);
        for (int i = 0; i < 100; i++) bf2.add("elem-" + i);
        int falsePos = 0;
        int testN = 100;
        for (int i = 100; i < 100 + testN; i++)
            if (bf2.mightContain("elem-" + i)) falsePos++;
        System.out.println("误判测试(" + testN + "个未插入元素): 误判数=" + falsePos
                + ", 误判率=" + String.format("%.2f", falsePos * 100.0 / testN) + "%");
    }
}

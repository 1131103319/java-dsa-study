// 位运算技巧：异或 / 掩码 / 位压缩状态 / 常用 trick
// 预期输出:
// xorFindSingle: 4
// swap a,b: a=20 b=10
// countBits 13: 3
// isPow2 16: true
// isPow2 18: false
// toggleBit 10, pos3: 2
// setBit 10, pos0: 11
// clearBit 10, pos1: 8
// getBit 10, pos3: 1
// reverseBits 1(8bit): 128
// bitState after set 0,1,3: [1, 1, 0, 1, 0, 0, 0, 0]
// BIT_OK

class BitTricks {

    // ---- 1. 异或找落单数：成对异或抵消为 0，剩下的就是落单的 ----
    static int xorFindSingle(int[] a) {
        int r = 0;
        for (int v : a) r ^= v;     // 0 ^ x = x; x ^ x = 0
        return r;
    }

    // ---- 2. 不用临时变量交换两个数 ----
    static void swapDemo() {
        int a = 10, b = 20;
        a ^= b;   // a = a ^ b
        b ^= a;   // b = b ^ (a ^ b) = a
        a ^= b;   // a = (a ^ b) ^ a = b
        System.out.println("swap a,b: a=" + a + " b=" + b);
    }

    // ---- 3. 统计二进制中 1 的个数（Brian Kernighan 算法）----
    static int countBits(int n) {
        int cnt = 0;
        while (n != 0) {
            n &= (n - 1);   // 消掉最低位的 1
            cnt++;
        }
        return cnt;
    }

    // ---- 4. 判断是否 2 的幂 ----
    static boolean isPow2(int n) {
        return n > 0 && (n & (n - 1)) == 0;   // 2的幂只有一个 1
    }

    // ---- 5. 位操作四件套（操作第 pos 位，0-based）----
    static int getBit(int n, int pos)   { return (n >> pos) & 1; }
    static int setBit(int n, int pos)   { return n | (1 << pos); }
    static int clearBit(int n, int pos) { return n & ~(1 << pos); }
    static int toggleBit(int n, int pos){ return n ^ (1 << pos); }

    // ---- 6. 反转 8 位整数 ----
    static int reverseBits8(int n) {
        int r = 0;
        for (int i = 0; i < 8; i++) {
            r = (r << 1) | (n & 1);   // r 左移腾位，把 n 最低位接上去
            n >>= 1;
        }
        return r;
    }

    // ---- 7. 位压缩状态：用 1 个 int 表示 8 个布尔标志 ----
    static void bitStateDemo() {
        int state = 0;
        state = setBit(state, 0);   // 标志 0 = true
        state = setBit(state, 1);   // 标志 1 = true
        state = setBit(state, 3);   // 标志 3 = true
        int[] flags = new int[8];
        for (int i = 0; i < 8; i++) flags[i] = getBit(state, i);
        System.out.print("bitState after set 0,1,3: [");
        for (int i = 0; i < 8; i++) {
            if (i > 0) System.out.print(", ");
            System.out.print(flags[i]);
        }
        System.out.println("]");
    }

    public static void main(String[] args) {
        // 1. 异或找落单
        System.out.println("xorFindSingle: " + xorFindSingle(new int[]{1, 2, 3, 2, 1, 4, 3}));

        // 2. 交换
        swapDemo();

        // 3. 统计 1 的个数（13 = 1101 → 3 个 1）
        System.out.println("countBits 13: " + countBits(13));

        // 4. 2 的幂
        System.out.println("isPow2 16: " + isPow2(16));
        System.out.println("isPow2 18: " + isPow2(18));

        // 5. 位操作四件套（n=10 即 1010）
        System.out.println("toggleBit 10, pos3: " + toggleBit(10, 3));   // 1010 ^ 1000 = 0010 = 2
        System.out.println("setBit 10, pos0: " + setBit(10, 0));         // 1010 | 0001 = 1011 = 11
        System.out.println("clearBit 10, pos1: " + clearBit(10, 1));     // 1010 & ~0010 = 1000 = 8
        System.out.println("getBit 10, pos3: " + getBit(10, 3));         // (1010 >> 3) & 1 = 1

        // 6. 反转 8 位
        System.out.println("reverseBits 1(8bit): " + reverseBits8(1));   // 00000001 → 10000000 = 128

        // 7. 位压缩状态
        bitStateDemo();

        System.out.println("BIT_OK");
    }
}

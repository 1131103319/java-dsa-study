import java.util.Arrays;

/**
 * 线段树与树状数组 (BIT / Fenwick) —— 区间查询与单点更新
 *
 * 线段树：支持区间求和/最值/更新，O(log n) 单点更新与区间查询，O(n) 建树。
 * 树状数组(BIT)：基于 lowbit 的前缀和结构，更轻量，O(log n) 单点更新与前缀查询。
 *
 * 预期输出:
 * === 线段树（区间和 + 单点更新） ===
 * 原数组: [1, 3, 5, 7, 9, 11]
 * 区间和 [1,3] = 15
 * 区间和 [0,5] = 36
 * 更新 arr[2] = 5 -> 10
 * 区间和 [1,3] = 20
 *
 * === 线段树（区间更新 + 懒标记） ===
 * 原数组: [1, 3, 5, 7, 9, 11]
 * 区间 [1,4] 每个元素 +5
 * 区间和 [1,4] = 44
 * 区间和 [0,5] = 56
 *
 * === 树状数组 BIT ===
 * 原数组: [1, 3, 5, 7, 9, 11]
 * 前缀和 [1..3] = 9
 * 区间和 [2,5] = 24
 * 位置3 +4 (单点更新)
 * 区间和 [2,5] = 28
 */
class SegmentTreeBit {

    // ===== 线段树（区间和 + 单点更新 + 区间查询） =====
    static class SegTree {
        int[] tree;
        int n;

        SegTree(int[] arr) {
            n = arr.length;
            tree = new int[4 * n];
            build(arr, 1, 0, n - 1);
        }

        void build(int[] arr, int node, int l, int r) {
            if (l == r) { tree[node] = arr[l]; return; }
            int mid = (l + r) / 2;
            build(arr, node * 2, l, mid);
            build(arr, node * 2 + 1, mid + 1, r);
            tree[node] = tree[node * 2] + tree[node * 2 + 1];
        }

        // 单点更新：把 idx 位置的值改为 val
        void update(int node, int l, int r, int idx, int val) {
            if (l == r) { tree[node] = val; return; }
            int mid = (l + r) / 2;
            if (idx <= mid) update(node * 2, l, mid, idx, val);
            else update(node * 2 + 1, mid + 1, r, idx, val);
            tree[node] = tree[node * 2] + tree[node * 2 + 1];
        }

        // 区间查询 [ql, qr] 的和
        int query(int node, int l, int r, int ql, int qr) {
            if (qr < l || r < ql) return 0;       // 不相交
            if (ql <= l && r <= qr) return tree[node]; // 完全包含
            int mid = (l + r) / 2;
            return query(node * 2, l, mid, ql, qr)
                 + query(node * 2 + 1, mid + 1, r, ql, qr);
        }

        void update(int idx, int val) { update(1, 0, n - 1, idx, val); }
        int query(int ql, int qr) { return query(1, 0, n - 1, ql, qr); }
    }

    // ===== 线段树（带懒标记，区间更新） =====
    static class SegTreeLazy {
        long[] tree, lazy;
        int n;

        SegTreeLazy(int[] arr) {
            n = arr.length;
            tree = new long[4 * n];
            lazy = new long[4 * n];
            build(arr, 1, 0, n - 1);
        }

        void build(int[] arr, int node, int l, int r) {
            if (l == r) { tree[node] = arr[l]; return; }
            int mid = (l + r) / 2;
            build(arr, node * 2, l, mid);
            build(arr, node * 2 + 1, mid + 1, r);
            tree[node] = tree[node * 2] + tree[node * 2 + 1];
        }

        void pushDown(int node, int l, int r) {
            if (lazy[node] != 0) {
                int mid = (l + r) / 2;
                tree[node * 2] += lazy[node] * (mid - l + 1);
                lazy[node * 2] += lazy[node];
                tree[node * 2 + 1] += lazy[node] * (r - mid);
                lazy[node * 2 + 1] += lazy[node];
                lazy[node] = 0;
            }
        }

        // 区间 [ql,qr] 每个元素加 add
        void update(int node, int l, int r, int ql, int qr, int add) {
            if (qr < l || r < ql) return;
            if (ql <= l && r <= qr) {
                tree[node] += (long) add * (r - l + 1);
                lazy[node] += add;
                return;
            }
            pushDown(node, l, r);
            int mid = (l + r) / 2;
            update(node * 2, l, mid, ql, qr, add);
            update(node * 2 + 1, mid + 1, r, ql, qr, add);
            tree[node] = tree[node * 2] + tree[node * 2 + 1];
        }

        long query(int node, int l, int r, int ql, int qr) {
            if (qr < l || r < ql) return 0;
            if (ql <= l && r <= qr) return tree[node];
            pushDown(node, l, r);
            int mid = (l + r) / 2;
            return query(node * 2, l, mid, ql, qr)
                 + query(node * 2 + 1, mid + 1, r, ql, qr);
        }

        void addRange(int ql, int qr, int add) { update(1, 0, n - 1, ql, qr, add); }
        long sumRange(int ql, int qr) { return query(1, 0, n - 1, ql, qr); }
    }

    // ===== 树状数组 BIT (Fenwick) =====
    static class BIT {
        int[] tree;
        int n;

        BIT(int n) { this.n = n; this.tree = new int[n + 1]; }

        int lowbit(int x) { return x & (-x); }

        // 单点更新：位置 idx 加 delta（idx 从 1 开始）
        void update(int idx, int delta) {
            for (; idx <= n; idx += lowbit(idx)) tree[idx] += delta;
        }

        // 前缀和 [1..idx]
        int prefix(int idx) {
            int s = 0;
            for (; idx > 0; idx -= lowbit(idx)) s += tree[idx];
            return s;
        }

        // 区间和 [l, r]（1-indexed）
        int range(int l, int r) { return prefix(r) - prefix(l - 1); }
    }

    public static void main(String[] args) {
        int[] arr = {1, 3, 5, 7, 9, 11};

        // ===== 线段树：单点更新 + 区间查询 =====
        System.out.println("=== 线段树（区间和 + 单点更新） ===");
        System.out.println("原数组: " + Arrays.toString(arr));
        SegTree st = new SegTree(arr);
        System.out.println("区间和 [1,3] = " + st.query(1, 3));   // 3+5+7=15
        System.out.println("区间和 [0,5] = " + st.query(0, 5));   // 36
        System.out.println("更新 arr[2] = 5 -> 10");
        st.update(2, 10);
        System.out.println("区间和 [1,3] = " + st.query(1, 3));   // 3+10+7=20
        System.out.println();

        // ===== 线段树：区间更新（懒标记） =====
        System.out.println("=== 线段树（区间更新 + 懒标记） ===");
        SegTreeLazy lz = new SegTreeLazy(arr);
        System.out.println("原数组: " + Arrays.toString(arr));
        System.out.println("区间 [1,4] 每个元素 +5");
        lz.addRange(1, 4, 5);
        System.out.println("区间和 [1,4] = " + lz.sumRange(1, 4)); // (3+5)+(5+5)+(7+5)+(9+5)=8+10+12+14=44
        System.out.println("区间和 [0,5] = " + lz.sumRange(0, 5)); // 1+8+10+12+14+11=56
        System.out.println();

        // ===== 树状数组 BIT =====
        System.out.println("=== 树状数组 BIT ===");
        BIT bit = new BIT(arr.length);
        for (int i = 0; i < arr.length; i++) bit.update(i + 1, arr[i]);
        System.out.println("原数组: " + Arrays.toString(arr));
        System.out.println("前缀和 [1..3] = " + bit.prefix(3));    // 1+3+5=9
        System.out.println("区间和 [2,5] = " + bit.range(2, 5));   // 3+5+7+9=24
        System.out.println("位置3 +4 (单点更新)");
        bit.update(3, 4);
        System.out.println("区间和 [2,5] = " + bit.range(2, 5));   // 3+9+7+9=28
    }
}

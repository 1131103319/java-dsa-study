import java.util.*;

/**
 * 经典贪心算法 —— 活动选择 / 霍夫曼编码 / 区间调度
 *
 * 预期输出:
 * === 活动选择（区间调度，最多选多少个不重叠活动） ===
 * 活动(按结束时间排序): [1,4] [3,5] [0,6] [5,7] [3,9] [5,9] [6,10] [8,11] [8,12] [2,14] [12,16] 
 * 选中: [1,4] [5,7] [8,11] [12,16]
 * 最多可选: 4 个活动
 *
 * === 霍夫曼编码 ===
 * 字符频率: a:5 b:9 c:12 d:13 e:16 f:45 
 * 编码结果:
 *   f: 0
 *   c: 100
 *   d: 101
 *   a: 1100
 *   b: 1101
 *   e: 111
 * 原始定长编码(3bit/字符)总位数: 300
 * 霍夫曼编码总位数: 224
 * 编码字符串 "abcdef": 110011011001011110
 * 解码验证: abcdef
 *
 * === 区间调度（最小会议室数） ===
 * 区间: [0,30] [5,10] [15,20] [15,25] [20,30] 
 * 最少会议室数: 3
 */
class ClassicGreedy {

    // ===== 1. 活动选择 =====

    static int activitySelection(int[][] activities) {
        // 按结束时间升序排序
        int[][] acts = activities.clone();
        Arrays.sort(acts, Comparator.comparingInt(a -> a[1]));

        System.out.print("活动(按结束时间排序): ");
        for (int[] a : acts) System.out.print("[" + a[0] + "," + a[1] + "] ");
        System.out.println();

        int count = 0;
        int lastEnd = Integer.MIN_VALUE;
        StringBuilder chosen = new StringBuilder();

        for (int[] a : acts) {
            if (a[0] >= lastEnd) {
                count++;
                lastEnd = a[1];
                chosen.append("[" + a[0] + "," + a[1] + "] ");
            }
        }
        System.out.println("选中: " + chosen.toString().trim());
        return count;
    }

    // ===== 2. 霍夫曼编码 =====

    static class HuffmanNode implements Comparable<HuffmanNode> {
        char ch;          // 字符（内部节点用 '\0'）
        int freq;
        HuffmanNode left, right;

        HuffmanNode(char ch, int freq) {
            this.ch = ch;
            this.freq = freq;
        }

        HuffmanNode(int freq, HuffmanNode left, HuffmanNode right) {
            this.ch = '\0';
            this.freq = freq;
            this.left = left;
            this.right = right;
        }

        boolean isLeaf() { return left == null && right == null; }

        @Override
        public int compareTo(HuffmanNode o) { return this.freq - o.freq; }
    }

    static HuffmanNode buildHuffmanTree(char[] chars, int[] freqs) {
        PriorityQueue<HuffmanNode> pq = new PriorityQueue<>();
        for (int i = 0; i < chars.length; i++)
            pq.offer(new HuffmanNode(chars[i], freqs[i]));

        while (pq.size() > 1) {
            HuffmanNode left = pq.poll();
            HuffmanNode right = pq.poll();
            pq.offer(new HuffmanNode(left.freq + right.freq, left, right));
        }
        return pq.poll();
    }

    static void buildCodes(HuffmanNode node, String code, Map<Character, String> codes) {
        if (node == null) return;
        if (node.isLeaf()) {
            codes.put(node.ch, code.isEmpty() ? "0" : code);
            return;
        }
        buildCodes(node.left, code + "0", codes);
        buildCodes(node.right, code + "1", codes);
    }

    static String huffmanEncode(String text, Map<Character, String> codes) {
        StringBuilder sb = new StringBuilder();
        for (char c : text.toCharArray()) sb.append(codes.get(c));
        return sb.toString();
    }

    static String huffmanDecode(String encoded, HuffmanNode root) {
        StringBuilder sb = new StringBuilder();
        HuffmanNode cur = root;
        for (char bit : encoded.toCharArray()) {
            cur = (bit == '0') ? cur.left : cur.right;
            if (cur.isLeaf()) {
                sb.append(cur.ch);
                cur = root;
            }
        }
        return sb.toString();
    }

    // ===== 3. 区间调度——最小会议室数 =====

    static int minMeetingRooms(int[][] intervals) {
        int n = intervals.length;
        int[] starts = new int[n];
        int[] ends = new int[n];
        for (int i = 0; i < n; i++) {
            starts[i] = intervals[i][0];
            ends[i] = intervals[i][1];
        }
        Arrays.sort(starts);
        Arrays.sort(ends);

        int rooms = 0, maxRooms = 0;
        int s = 0, e = 0;
        while (s < n) {
            if (starts[s] < ends[e]) {
                rooms++;
                s++;
                maxRooms = Math.max(maxRooms, rooms);
            } else {
                rooms--;
                e++;
            }
        }
        return maxRooms;
    }

    public static void main(String[] args) {
        // ===== 活动选择 =====
        System.out.println("=== 活动选择（区间调度，最多选多少个不重叠活动） ===");
        int[][] activities = {{1,4},{3,5},{0,6},{5,7},{3,9},{5,9},{6,10},{8,12},{8,11},{2,14},{12,16}};
        int maxActs = activitySelection(activities);
        System.out.println("最多可选: " + maxActs + " 个活动");
        System.out.println();

        // ===== 霍夫曼编码 =====
        System.out.println("=== 霍夫曼编码 ===");
        char[] chars = {'a','b','c','d','e','f'};
        int[] freqs = {5, 9, 12, 13, 16, 45};
        System.out.print("字符频率: ");
        for (int i = 0; i < chars.length; i++) System.out.print(chars[i] + ":" + freqs[i] + " ");
        System.out.println();

        HuffmanNode root = buildHuffmanTree(chars, freqs);
        Map<Character, String> codes = new HashMap<>();
        buildCodes(root, "", codes);

        // 按编码字符串排序输出
        List<Map.Entry<Character, String>> codeList = new ArrayList<>(codes.entrySet());
        codeList.sort(Comparator.comparing(Map.Entry::getValue));

        System.out.println("编码结果:");
        for (Map.Entry<Character, String> e : codeList)
            System.out.println("  " + e.getKey() + ": " + e.getValue());

        int totalBits = 0;
        for (int i = 0; i < chars.length; i++) totalBits += freqs[i] * codes.get(chars[i]).length();
        int fixedBits = 0;
        for (int f : freqs) fixedBits += f * 3; // 6 个字符，定长 3 bit
        System.out.println("原始定长编码(3bit/字符)总位数: " + fixedBits);
        System.out.println("霍夫曼编码总位数: " + totalBits);

        String text = "abcdef";
        String encoded = huffmanEncode(text, codes);
        System.out.println("编码字符串 \"" + text + "\": " + encoded);
        String decoded = huffmanDecode(encoded, root);
        System.out.println("解码验证: " + decoded);
        System.out.println();

        // ===== 最小会议室数 =====
        System.out.println("=== 区间调度（最小会议室数） ===");
        int[][] intervals = {{0,30},{5,10},{15,20},{15,25},{20,30}};
        System.out.print("区间: ");
        for (int[] iv : intervals) System.out.print("[" + iv[0] + "," + iv[1] + "] ");
        System.out.println();
        System.out.println("最少会议室数: " + minMeetingRooms(intervals));
    }
}

import java.util.*;

/**
 * ch09-03: Trie 前缀树实现与应用
 *
 * 手写 Trie: insert / search / startsWith / 自动补全 / 词频统计 / 删除。
 */
class Trie {

    static class TrieNode {
        TrieNode[] children;   // 26 个子节点 (a~z)
        boolean isEnd;         // 是否单词结束
        int count;             // 经过此节点的单词数 (前缀计数)
        int wordCount;         // 以此节点结尾的单词数

        TrieNode() {
            children = new TrieNode[26];
            isEnd = false;
            count = 0;
            wordCount = 0;
        }
    }

    private TrieNode root;

    Trie() { root = new TrieNode(); }

    // ===== 插入单词 =====
    void insert(String word) {
        TrieNode node = root;
        for (char c : word.toCharArray()) {
            int idx = c - 'a';
            if (node.children[idx] == null) {
                node.children[idx] = new TrieNode();
            }
            node = node.children[idx];
            node.count++;  // 经过此节点的单词数+1
        }
        node.isEnd = true;
        node.wordCount++;
    }

    // ===== 精确查找单词 =====
    boolean search(String word) {
        TrieNode node = findNode(word);
        return node != null && node.isEnd;
    }

    // ===== 前缀判断 =====
    boolean startsWith(String prefix) {
        return findNode(prefix) != null;
    }

    // 查找前缀对应的节点 (不存在返回 null)
    private TrieNode findNode(String str) {
        TrieNode node = root;
        for (char c : str.toCharArray()) {
            int idx = c - 'a';
            if (node.children[idx] == null) return null;
            node = node.children[idx];
        }
        return node;
    }

    // ===== 统计前缀出现次数 =====
    int countPrefix(String prefix) {
        TrieNode node = findNode(prefix);
        return node == null ? 0 : node.count;
    }

    // ===== 自动补全: 返回所有以 prefix 开头的单词 =====
    List<String> autoComplete(String prefix) {
        List<String> result = new ArrayList<>();
        TrieNode node = findNode(prefix);
        if (node == null) return result;
        collectWords(node, prefix, result);
        return result;
    }

    private void collectWords(TrieNode node, String prefix, List<String> result) {
        if (node.isEnd) result.add(prefix);
        for (int i = 0; i < 26; i++) {
            if (node.children[i] != null) {
                collectWords(node.children[i], prefix + (char) ('a' + i), result);
            }
        }
    }

    // ===== 删除单词 =====
    boolean delete(String word) {
        if (!search(word)) return false;
        deleteHelper(root, word, 0);
        return true;
    }

    private boolean deleteHelper(TrieNode node, String word, int depth) {
        if (depth == word.length()) {
            node.isEnd = false;
            node.wordCount--;
            node.count--;
            // 如果没有子节点, 可以删除
            return isEmpty(node);
        }
        int idx = word.charAt(depth) - 'a';
        TrieNode child = node.children[idx];
        if (deleteHelper(child, word, depth + 1)) {
            node.children[idx] = null;
        }
        node.count--;
        // 当前节点不是单词结尾且无子节点 → 可被父节点删除
        return !node.isEnd && isEmpty(node);
    }

    private boolean isEmpty(TrieNode node) {
        for (int i = 0; i < 26; i++) {
            if (node.children[i] != null) return false;
        }
        return true;
    }

    // ===== 可视化打印 Trie 结构 =====
    void printTrie() {
        System.out.println("Trie 结构 ($ 表示单词结尾):");
        List<Integer> kids = new ArrayList<>();
        for (int i = 0; i < 26; i++) {
            if (root.children[i] != null) kids.add(i);
        }
        for (int i = 0; i < kids.size(); i++) {
            int idx = kids.get(i);
            boolean last = (i == kids.size() - 1);
            printHelper(root.children[idx], "" + (char) ('a' + idx), "", last);
        }
    }

    private void printHelper(TrieNode node, String label, String prefix, boolean isLast) {
        System.out.println(prefix + (isLast ? "└── " : "├── ") + label + (node.isEnd ? "$" : ""));
        List<Integer> kids = new ArrayList<>();
        for (int i = 0; i < 26; i++) {
            if (node.children[i] != null) kids.add(i);
        }
        String childPrefix = prefix + (isLast ? "    " : "│   ");
        for (int i = 0; i < kids.size(); i++) {
            int idx = kids.get(i);
            boolean last = (i == kids.size() - 1);
            printHelper(node.children[idx], "" + (char) ('a' + idx), childPrefix, last);
        }
    }

    public static void main(String[] args) {
        Trie trie = new Trie();

        System.out.println("===== 1. 插入 & 查找 =====");
        String[] words = {"apple", "app", "application", "apply", "banana", "band", "ban"};
        for (String w : words) trie.insert(w);
        System.out.println("插入: " + Arrays.toString(words));
        for (String w : new String[]{"apple", "app", "application", "appl", "banana", "ban", "cat"}) {
            System.out.println("search(\"" + w + "\") = " + trie.search(w));
        }

        System.out.println("\n===== 2. 前缀判断 =====");
        for (String p : new String[]{"app", "ban", "ap", "ba", "cat"}) {
            System.out.println("startsWith(\"" + p + "\") = " + trie.startsWith(p));
        }

        System.out.println("\n===== 3. 前缀计数 (有多少单词以此前缀开头) =====");
        for (String p : new String[]{"app", "appl", "ban", "b", "c"}) {
            System.out.println("countPrefix(\"" + p + "\") = " + trie.countPrefix(p));
        }

        System.out.println("\n===== 4. 自动补全 =====");
        for (String p : new String[]{"app", "ban", "b"}) {
            System.out.println("autoComplete(\"" + p + "\") = " + trie.autoComplete(p));
        }

        System.out.println("\n===== 5. Trie 结构可视化 =====");
        trie.printTrie();

        System.out.println("\n===== 6. 删除演示 =====");
        System.out.println("删除前 search(\"app\") = " + trie.search("app"));
        System.out.println("删除前 search(\"apple\") = " + trie.search("apple"));
        System.out.println("删除前 countPrefix(\"app\") = " + trie.countPrefix("app"));
        trie.delete("app");
        System.out.println("删除 \"app\" 后:");
        System.out.println("  search(\"app\") = " + trie.search("app"));
        System.out.println("  search(\"apple\") = " + trie.search("apple"));
        System.out.println("  search(\"application\") = " + trie.search("application"));
        System.out.println("  countPrefix(\"app\") = " + trie.countPrefix("app"));

        System.out.println("\n===== 7. 词频统计应用 =====");
        String text = "the apple is the best apple ever the best";
        Trie freqTrie = new Trie();
        for (String w : text.split(" ")) freqTrie.insert(w);
        System.out.println("文本: " + text);
        for (String w : new String[]{"the", "apple", "best", "is", "ever"}) {
            TrieNode n = freqTrie.findNode(w);
            System.out.println("  \"" + w + "\" 出现 " + (n != null ? n.wordCount : 0) + " 次");
        }

        System.out.println("\n===== 8. 复杂度对比 =====");
        System.out.println("Trie vs HashMap 查找单词 'application' (长度11):");
        System.out.println("  Trie:     O(L) = O(11) 次字符比较, 与词库大小无关");
        System.out.println("  HashMap:  O(L) 平均 (哈希计算), 但需存储完整字符串");
        System.out.println("  BST:      O(L * log N) 每层比较 + 树高");
        System.out.println("Trie 优势: 前缀查询 O(L), 自动补全天然支持");
        System.out.println("Trie 劣势: 空间开销大 (每字符一个节点), 26叉指针");
    }
}
// 预期输出:
// ===== 1. 插入 & 查找 =====
// 插入: [apple, app, application, apply, banana, band, ban]
// search("apple") = true
// search("app") = true
// search("application") = true
// search("appl") = false
// search("banana") = true
// search("ban") = true
// search("cat") = false
//
// ===== 2. 前缀判断 =====
// startsWith("app") = true
// startsWith("ban") = true
// startsWith("ap") = true
// startsWith("ba") = true
// startsWith("cat") = false
//
// ===== 3. 前缀计数 (有多少单词以此前缀开头) =====
// countPrefix("app") = 4
// countPrefix("appl") = 3
// countPrefix("ban") = 3
// countPrefix("b") = 3
// countPrefix("c") = 0
//
// ===== 4. 自动补全 =====
// autoComplete("app") = [app, apple, application, apply]
// autoComplete("ban") = [ban, banana, band]
// autoComplete("b") = [ban, banana, band]
//
// ===== 5. Trie 结构可视化 =====
// Trie 结构 ($ 表示单词结尾):
// ├── a
// │   └── p
// │       └── p$
// │           └── l
// │               ├── e$
// │               ├── i
// │               │   └── c
// │               │       └── a
// │               │           └── t
// │               │               └── i
// │               │                   └── o
// │               │                       └── n$
// │               └── y$
// └── b
//     └── a
//         └── n$
//             ├── a
//             │   └── n
//             │       └── a$
//             └── d$
//
// ===== 6. 删除演示 =====
// 删除前 search("app") = true
// 删除前 search("apple") = true
// 删除前 countPrefix("app") = 4
// 删除 "app" 后:
//   search("app") = false
//   search("apple") = true
//   search("application") = true
//   countPrefix("app") = 3
//
// ===== 7. 词频统计应用 =====
// 文本: the apple is the best apple ever the best
//   "the" 出现 3 次
//   "apple" 出现 2 次
//   "best" 出现 2 次
//   "is" 出现 1 次
//   "ever" 出现 1 次
//
// ===== 8. 复杂度对比 =====
// Trie vs HashMap 查找单词 'application' (长度11):
//   Trie:     O(L) = O(11) 次字符比较, 与词库大小无关
//   HashMap:  O(L) 平均 (哈希计算), 但需存储完整字符串
//   BST:      O(L * log N) 每层比较 + 树高
// Trie 优势: 前缀查询 O(L), 自动补全天然支持
// Trie 劣势: 空间开销大 (每字符一个节点), 26叉指针

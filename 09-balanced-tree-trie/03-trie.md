# 03 — Trie 前缀树实现与应用

## 比喻

把 Trie 想象成一棵**字符拼装树**：每个节点是一个字母位，从根到某个节点的路径拼出一个"前缀"。比如 `apple` 和 `application` 共享 `a→p→p→l` 这条路径，然后在 `l` 处分叉——一个走 `e`，一个走 `i`。

这就像**电话号码的拨号树**：前几位相同的号码共享前缀路径，在某个数字处分叉。查"有没有以 138 开头的号码"，只需沿着 1→3→8 走三步，走通了就有。

Trie 的核心优势：**查找一个单词只需 O(L)（L 是单词长度），与词库中有多少个词无关**。而 BST 查找是 O(L × log n)，哈希表虽 O(L) 但不支持前缀查询。

## 定义

Trie（前缀树 / 字典树）是一种树形结构，每条边代表一个字符，从根到某节点的路径拼成一个字符串。

### 节点结构

```java
static class TrieNode {
    TrieNode[] children = new TrieNode[26];  // 26 个字母子节点
    boolean isEnd;    // 是否单词结束
    int count;        // 经过此节点的前缀计数
    int wordCount;    // 以此节点结尾的单词数
}
```

### 核心操作

| 操作 | 时间 | 说明 |
|------|------|------|
| `insert(word)` | O(L) | 逐字符创建/遍历路径 |
| `search(word)` | O(L) | 精确查找完整单词 |
| `startsWith(prefix)` | O(L) | 前缀是否存在 |
| `countPrefix(prefix)` | O(L) | 多少单词以此前缀开头 |
| `autoComplete(prefix)` | O(L + 结果数) | 返回所有匹配前缀的单词 |

> L = 单词长度。Trie 的时间复杂度与词库大小 n 无关！

## 为什么需要

1. **前缀查询天然支持**：搜索引擎自动补全、输入法联想——用户输入 "app"，立刻返回 "apple/application/apply"。BST/HashMap 做不到前缀查询。
2. **O(L) 查找与词库无关**：100 万个词的词库，查找任意单词只需 O(L) 次字符比较，不随 n 增长。
3. **空间共享**：相同前缀的单词共享路径，"apple/app/application" 共享 `a-p-p`，节省空间。
4. **词频统计/去重**：每个节点记录 `wordCount`，天然支持词频统计和去重。
5. **IP 路由表**：最长前缀匹配（Longest Prefix Match）——路由器用 Trie 查找 IP 前缀。

## 逐字拆解

### 1. 插入

```java
void insert(String word) {
    TrieNode node = root;
    for (char c : word.toCharArray()) {
        int idx = c - 'a';                    // 字符映射到 0~25
        if (node.children[idx] == null) {
            node.children[idx] = new TrieNode();  // 不存在则创建
        }
        node = node.children[idx];
        node.count++;                          // 经过此节点的前缀数+1
    }
    node.isEnd = true;     // 标记单词结束
    node.wordCount++;      // 以此结尾的单词数+1
}
```

**逐字符走路径**：每个字符对应一层。`apple` 走 5 层：`a → p → p → l → e`，在 `e` 处标记 `isEnd = true`。

### 2. 查找与前缀判断

```java
boolean search(String word) {
    TrieNode node = findNode(word);
    return node != null && node.isEnd;   // 节点存在 + 是单词结尾
}

boolean startsWith(String prefix) {
    return findNode(prefix) != null;      // 节点存在即可
}

private TrieNode findNode(String str) {
    TrieNode node = root;
    for (char c : str.toCharArray()) {
        int idx = c - 'a';
        if (node.children[idx] == null) return null;  // 路径断开
        node = node.children[idx];
    }
    return node;  // 返回前缀对应的节点
}
```

**search vs startsWith 的区别**：`search("app")` 要检查 `isEnd`（"app" 是完整单词 → true）；`startsWith("app")` 不需要 `isEnd`（"app" 是 "apple" 的前缀 → true）。

### 3. 前缀计数

```java
int countPrefix(String prefix) {
    TrieNode node = findNode(prefix);
    return node == null ? 0 : node.count;  // count = 经过此节点的单词数
}
```

`count` 在插入时递增，表示有多少单词经过此节点（即有多少单词以此前缀开头）。

```
countPrefix("app") = 4   → app, apple, application, apply
countPrefix("appl") = 3  → apple, application, apply
countPrefix("ban") = 3   → ban, banana, band
```

### 4. 自动补全

```java
List<String> autoComplete(String prefix) {
    List<String> result = new ArrayList<>();
    TrieNode node = findNode(prefix);
    if (node == null) return result;
    collectWords(node, prefix, result);  // DFS 收集所有单词
    return result;
}

private void collectWords(TrieNode node, String prefix, List<String> result) {
    if (node.isEnd) result.add(prefix);  // 是单词结尾 → 加入结果
    for (int i = 0; i < 26; i++) {
        if (node.children[i] != null) {
            collectWords(node.children[i], prefix + (char)('a' + i), result);
        }
    }
}
```

先定位到前缀节点，再 DFS 遍历子树收集所有 `isEnd` 的单词。

```
autoComplete("app") = [app, apple, application, apply]
autoComplete("ban") = [ban, banana, band]
```

### 5. 删除

```java
private boolean deleteHelper(TrieNode node, String word, int depth) {
    if (depth == word.length()) {
        node.isEnd = false;          // 取消单词标记
        node.wordCount--;
        node.count--;
        return isEmpty(node);        // 无子节点 → 可删除
    }
    int idx = word.charAt(depth) - 'a';
    TrieNode child = node.children[idx];
    if (deleteHelper(child, word, depth + 1)) {
        node.children[idx] = null;   // 子节点已无引用 → 删除
    }
    node.count--;
    return !node.isEnd && isEmpty(node);  // 自己也不是单词 + 无子 → 可被父删除
}
```

**删除的递归逻辑**：先递归到单词末尾，取消 `isEnd`，然后**自底向上**判断每个节点是否可以物理删除（不是其他单词的结尾且无子节点）。删除 "app" 后，`apple/application/apply` 不受影响——因为 `app` 的 `p` 节点还有子节点 `l`（apple 等需要），不会被删除。

### 6. 结构可视化

```
├── a
│   └── p
│       └── p$          ← "app" 结束
│           └── l
│               ├── e$  ← "apple" 结束
│               ├── i
│               │   └── c → a → t → i → o → n$  ← "application"
│               └── y$  ← "apply" 结束
└── b
    └── a
        └── n$          ← "ban" 结束
            ├── a
            │   └── n → a$  ← "banana"
            └── d$      ← "band" 结束
```

`$` 标记 `isEnd = true`。共享前缀的单词在分叉前共用路径。

## 易错点

1. **search vs startsWith 混淆**：`search` 必须检查 `isEnd`（完整单词），`startsWith` 不需要。`search("appl")` 返回 false（"appl" 不是完整单词），但 `startsWith("appl")` 返回 true。
2. **字符映射越界**：`c - 'a'` 只适用于小写字母 a~z。大写字母、数字、Unicode 需要改用 HashMap<Character, TrieNode> 或更大数组。
3. **count 和 wordCount 的区别**：`count` = 经过此节点的单词数（前缀计数），`wordCount` = 以此节点结尾的单词数（词频）。删除时要分别递减。
4. **删除不能简单删整条路径**：删除 "app" 不能删 `a-p-p` 路径，因为 "apple" 还需要它。必须自底向上判断每个节点是否"无引用"才删除。
5. **根节点不存字符**：root 是空节点，不对应任何字符。所有单词从 root 的子节点开始。
6. **空间开销大**：每个节点 26 个指针，大部分为 null。对稀疏字符集浪费严重。优化方案：用 HashMap 代替数组（按需分配），或压缩 Trie（Radix Tree / Patricia Trie）。

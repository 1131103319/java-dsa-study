# 第十一章：查找与字符串匹配 (Searching & String Matching)

本章覆盖三大主题：二分查找及其变体、BST 与哈希查找对比、字符串匹配算法。每个知识点配有可运行的 Java 代码和六角色讲解（比喻/定义/为什么需要/逐字拆解/易错点）。

## 目录

### 子主题一：二分查找与变体

| 编号 | 文件 | 主题 | 时间复杂度 |
|------|------|------|-----------|
| 01 | `01-binary-search-standard.java` + `.md` | 标准二分查找 | O(log n) |
| 02 | `02-binary-search-left-right-bound.java` + `.md` | 左边界/右边界二分 | O(log n) |
| 03 | `03-binary-search-rotated.java` + `.md` | 旋转有序数组查找 | O(log n) |
| 04 | `04-interpolation-search.java` + `.md` | 插值查找 | 平均 O(log log n) |
| 05 | `05-fibonacci-search.java` + `.md` | 斐波那契查找 | O(log n) |

### 子主题二：BST 查找与哈希查找对比

| 编号 | 文件 | 主题 | 时间复杂度 |
|------|------|------|-----------|
| 06 | `06-bst-search.java` + `.md` | 二叉搜索树查找 | 平均 O(log n)，最坏 O(n) |
| 07 | `07-hash-search.java` + `.md` | 哈希查找 | 平均 O(1)，最坏 O(n) |

### 子主题三：字符串匹配

| 编号 | 文件 | 算法 | 时间复杂度 |
|------|------|------|-----------|
| 08 | `08-naive-string-match.java` + `.md` | 朴素匹配 | O(n×m) |
| 09 | `09-kmp-search.java` + `.md` | KMP 匹配 | O(n + m) |
| 10 | `10-rabin-karp-search.java` + `.md` | Rabin-Karp 匹配 | 平均 O(n + m) |

## 编译运行

```bash
cd 11-searching-string
D=$(mktemp -d /tmp/jchk_XXXX)
javac -d "$D" 01-binary-search-standard.java && java -cp "$D" BinarySearchStandard
# 其他文件同理，类名见各文件
```

## 学习路径

1. 先学标准二分→左右边界→旋转数组（二分查找三部曲）
2. 再学插值查找→斐波那契查找（二分变体，理解按比例分割）
3. 然后对比 BST 查找与哈希查找（有序 vs 无序的权衡）
4. 最后学朴素→KMP→Rabin-Karp（字符串匹配从暴力到高效）

## BST vs 哈希查找速查

| 特性 | BST (平衡) | 哈希表 |
|------|-----------|--------|
| 查找 | O(log n) | O(1) 平均 |
| 插入/删除 | O(log n) | O(1) 平均 |
| 有序遍历 | 支持 | 不支持 |
| 范围查询 | 支持 | 不支持 |
| 前驱/后继 | 支持 | 不支持 |
| Java 实现 | TreeMap/TreeSet | HashMap/HashSet |

# 07 哈希查找 (Hash Search)

> 配对文件: `07-hash-search.java`

## 比喻

图书馆按书名首字母分到不同书架。找书时先算首字母，直接走到对应书架，不用从头扫到尾。如果两本书首字母相同（冲突），就在同一书架上按顺序找。只要书分布均匀，每个书架上书不多，查找几乎瞬间完成。

## 定义

哈希查找通过哈希函数 `hash(key)` 将键映射到桶位置，直接定位数据。冲突（不同键映射到同一桶）用链地址法（拉链法）或开放地址法解决。

- **时间复杂度**: 平均 O(1)，最坏 O(n)（所有键冲突到同一桶）
- **空间复杂度**: O(n)
- **特点**: 无序（不支持范围查询），但查找/插入/删除均为平均 O(1)

## 为什么需要

哈希表是计算机科学中最重要的数据结构之一。HashMap/HashSet/Hashtable 在 Java 中无处不在。与 BST 的 O(log n) 相比，哈希查找的平均 O(1) 在精确查找场景下碾压 BST。但哈希表不支持有序遍历和范围查询，这是 BST（如 TreeMap）的优势所在。选择哈希还是 BST 取决于是否需要有序性。

## 逐字拆解

### 简单哈希表（链地址法）

```java
private int hash(int key) {
    return Math.abs(key % size);  // 取模哈希
}

void put(int key, String value) {
    int idx = hash(key);
    Entry e = new Entry(key, value);
    e.next = table[idx];   // 头插法
    table[idx] = e;
}

String get(int key) {
    int idx = hash(key);
    Entry cur = table[idx];
    while (cur != null) {
        if (cur.key == key) return cur.value;
        cur = cur.next;     // 遍历冲突链
    }
    return null;
}
```

以模 7 哈希为例，插入 6 个键值对后：

```
桶0: [28:Eve] → [14:Dave]     (28%7=0, 14%7=0)
桶3: [10:Alice]               (10%7=3)
桶5: [33:Frank] → [5:Carol]   (33%7=5, 5%7=5)
桶6: [20:Bob]                 (20%7=6)
```

查找 14：hash(14)=0，桶 0 链表上比较 2 次（28≠14, 14=14）→ 找到
查找 99：hash(99)=1，桶 1 为空 → 未找到，0 次比较

### Java HashMap 对比

```java
Map<Integer, String> map = new HashMap<>();
map.put(10, "Alice");
map.get(10);           // O(1) 平均
map.containsKey(10);   // O(1) 平均
```

Java HashMap 的优化：
- 初始容量 16，负载因子 0.75，达到阈值扩容 2 倍
- Java 8+ 对长链表（≥8）转为红黑树，最坏从 O(n) 改善到 O(log n)
- 哈希函数：`(h = key.hashCode()) ^ (h >>> 16)` 扰动减少冲突

关键点拆解：
- `Math.abs(key % size)`：取模是最简单的哈希函数。`Math.abs` 防止负数取模产生负索引
- 链地址法：冲突元素用链表串联。查找时遍历链表
- 头插法 vs 尾插法：头插法快（O(1)），但 Java 8 改用尾插法（避免多线程下链表成环）
- 负载因子 = 元素数/桶数。超过阈值触发扩容（rehash），保证查找效率

## 易错点

1. **负数取模**: Java 中 `-1 % 7 = -1`，负索引会越界。必须 `Math.abs` 或用 `(key % size + size) % size`
2. **最坏情况 O(n)**: 哈希函数差或恶意构造的 key 全部冲突，退化为链表遍历。Java 8 用红黑树缓解
3. **不支持范围查询**: 哈希表是无序的，`"找 ≥ 30 的所有 key"` 需全表扫描。需要有序性时用 TreeMap
4. **扩容代价**: rehash 是 O(n) 操作，虽然均摊 O(1) 但单次操作可能卡顿。实时系统需预分配容量
5. **哈希函数的选择**: `key % size` 要求 size 为质数以减少冲突模式。Java HashMap 用 size=2^k 配合位运算
6. **与 BST 查找的对比**: 哈希查找 O(1) 但无序；BST 查找 O(log n) 但支持有序遍历和范围查询

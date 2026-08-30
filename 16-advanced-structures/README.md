# 第 16 章: 高级数据结构

本章覆盖跳表(SkipList)、线段树与树状数组(BIT/Fenwick)、LRU/LFU 缓存、布隆过滤器与位图(BitMap)，以及 B树/B+树与 LSM 概念（仅文档）。

## 知识点目录

| 序号 | 主题 | 代码文件 | 讲解文件 | has_code |
|------|------|---------|---------|---------|
| 01 | 跳表 SkipList 实现与复杂度 | `01-skiplist.java` | `01-skiplist.md` | ✓ |
| 02 | 线段树与树状数组(BIT/Fenwick)区间查询 | `02-segment-tree-bit.java` | `02-segment-tree-bit.md` | ✓ |
| 03 | LRU/LFU 缓存实现(哈希+链表) | `03-lru-lfu-cache.java` | `03-lru-lfu-cache.md` | ✓ |
| 04 | 布隆过滤器与位图 BitMap | `04-bloom-bitmap.java` | `04-bloom-bitmap.md` | ✓ |
| 05 | B树/B+树与 LSM 概念(理论) | — | `05-btree-lsm.md` | 仅文档 |

## 编译运行

```bash
mkdir -p /tmp/jchk && javac -d /tmp/jchk 01-skiplist.java && java -cp /tmp/jchk SkipList
javac -d /tmp/jchk 02-segment-tree-bit.java && java -cp /tmp/jchk SegmentTreeBit
javac -d /tmp/jchk 03-lru-lfu-cache.java && java -cp /tmp/jchk LruLfuCache
javac -d /tmp/jchk 04-bloom-bitmap.java && java -cp /tmp/jchk BloomBitMap
# 05 为纯理论，无代码
```

## 学习路径

1. **跳表** — 理解概率平衡思想：随机层高 + 多级 forward 指针实现 O(log n)。对比红黑树体会"以随机换简单"。重点掌握 update 数组在插入/删除中的作用。
2. **线段树 + BIT** — 先学线段树（建树/单点更新/区间查询），再加懒标记做区间更新；再学树状数组的 lowbit 魔法。体会"线段树通用、BIT轻量"的取舍。
3. **LRU/LFU** — 哈希表 + 链表的经典组合范式。LRU 用双向链表(哨兵)+HashMap；LFU 用频率分桶(LinkedHashSet)。全部 O(1)。
4. **布隆过滤器 + 位图** — 位图是精确的存在性结构；布隆是概率结构(有假阳性无假阴性)。掌握双哈希法与最优参数公式。
5. **B树/B+树/LSM（理论）** — 理解面向磁盘的设计：B+树为读优化(矮树+叶子链表)，LSM 为写优化(内存追加+顺序落盘+compaction)。对比三种放大。

## 核心概念速查

| 概念 | 要点 |
|------|------|
| 跳表 | 概率平衡，随机层高，forward 数组，O(log n) 期望 |
| update 数组 | 跳表插入/删除时记录每层前驱，避免断链 |
| 线段树 | tree[4n]，单点更新/区间查询 O(log n)，建树 O(n) |
| 懒标记 lazy | 区间更新先记账后下推，pushDown 在分治前调用 |
| 树状数组 BIT | lowbit=i&(-i)，单点更新沿 i+=lowbit，前缀查询沿 i-=lowbit |
| BIT 下标 | 从 1 开始，tree[0] 无意义 |
| LRU | HashMap+双向链表(哨兵)，头=最近，淘汰尾部，O(1) |
| LFU | 频率分桶 freqMap+LinkedHashSet，minFreq 维护，O(1) |
| 位图 | 1L<<(idx%64)，long 数组，精确无假阳性 |
| 布隆过滤器 | k 哈希位置置1，全1=可能存在，任一0=一定不存在 |
| 双哈希法 | h_i=(h1+i·h2)%m，Math.floorMod 防负数 |
| B+树 | 数据只在叶子，内部节点路标，叶子链表，树高 O(log_B n) |
| LSM-Tree | MemTable→SSTable→compaction，写 O(1) 摊还，读查多层 |
| 三种放大 | 写放大/读放大/空间放大 |

## 易错速查

- 跳表插入/删除必须用 update 数组记录每层前驱。
- 线段树数组开 `4n`；区间查询不相交/完全包含判断顺序不能反；懒标记查询前 pushDown。
- BIT 下标从 1 开始；区间和 `prefix(r)-prefix(l-1)`。
- LRU 哨兵初始化 + 双向 remove 两端都改；LFU minFreq 在 touch/淘汰时正确维护。
- 位图掩码用 `1L` 不是 `1`；布隆双哈希 h2 不能为 0、取模用 floorMod 防负数。
- B+树数据只在叶子；LSM 读从新到旧、删除是墓碑、L0 文件范围重叠。

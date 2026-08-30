# 跳表 SkipList —— 实现与复杂度分析

> 配对代码: `01-skiplist.java`

## 比喻

- **跳表**像在普通有序链表上盖了几层"快车道"：底层是完整的链表（每站都停），上层是"快车"只停部分大站。查找时先坐快车跳过大段，到接近目标时再下到慢车逐站找，整体 O(log n)。
- **随机层高**像给每个新节点抛硬币决定它能上几层快车道：连续正面就再升一层，反面就停。期望层高 O(log n)，无需像红黑树那样做复杂旋转。
- **forward 数组**像每个节点手里攥着一叠"下一站指针"，第 i 层的指针跳到该层下一个节点。查找时从最高层指针向右逼近，不行就降层。

## 定义

**跳表 (Skip List):** 一种基于有序链表的概率平衡结构。每个节点随机分配一个层高 `lvl`，在第 0..lvl 层各有一个 `forward` 指针。通过多级索引实现 O(log n) 期望的查找/插入/删除。

**核心操作复杂度（期望）:**

| 操作 | 期望时间 | 最坏时间 | 空间 |
|------|---------|---------|------|
| 查找 search | O(log n) | O(n) | O(1) |
| 插入 insert | O(log n) | O(n) | O(n) 期望 |
| 删除 delete | O(log n) | O(n) | O(1) |

**关键参数:**
- `P`（晋升概率，通常 0.5）：每个节点每层向上晋升的概率。
- `MAX_LEVEL`（最大层高上限）：防止极端情况下层高过大。
- 期望层高 ≈ `1/(1-P)`；P=0.5 时期望每节点 2 层，总指针数 ≈ 2n。

**randomLevel():**
```
lvl = 1
while rand() < P and lvl < MAX_LEVEL: lvl++
return lvl
```

**查找算法:**
```
cur = head
for i = level-1 downto 0:        // 从最高层向右向下
    while cur.forward[i] != null and cur.forward[i].val < target:
        cur = cur.forward[i]
cur = cur.forward[0]              // 降到第 0 层看是否命中
return cur != null and cur.val == target
```

**插入算法（含 update 数组）:**
```
update[MAX_LEVEL]  // 记录每层将要被修改前驱指针的节点
cur = head
for i = level-1 downto 0:
    while cur.forward[i].val < val: cur = cur.forward[i]
    update[i] = cur
lvl = randomLevel()
if lvl > level:                    // 新节点比现有最高层还高
    update[i] = head for i in [level, lvl)
    level = lvl
node = new Node(val, lvl)
for i = 0..lvl-1:                  // 逐层插入，类似链表插入
    node.forward[i] = update[i].forward[i]
    update[i].forward[i] = node
```

## 为什么需要

- **平衡树的概率替代:** 跳表用随机化达到与红黑树/AVL 相当的 O(log n) 复杂度，但实现简单得多——无旋转、无染色、无重平衡。代码量约为平衡树的 1/3。
- **范围查询友好:** 底层是有序链表，找到起点后顺着 `forward[0]` 线性遍历即可，比树的中序遍历更直观。
- **并发友好:** 跳表的局部修改（只改几个指针）比树的重平衡更易加锁，是并发有序集合的优选。Redis 的有序集合 zset 底层就是跳表+哈希表。
- **应用:** Redis ZSET、LevelDB/RocksDB 的 MemTable、Lucene 倒排索引都使用跳表。

**跳表 vs 平衡树 vs 哈希表:**
```
需要有序 + 范围查询 → 跳表 / 平衡树
  追求实现简单、并发友好 → 跳表
  追求严格最坏复杂度 → 红黑树
只需精确查找、无序 → 哈希表 (O(1) 但无范围)
```

## 逐字拆解

### 查找过程（以 search(5) 为例，结构见代码输出）

```
最高层 L3: head → 9 → NIL      (5<9，不向右，降层)
L2: head → 4 → 7 → 9 → NIL     (4<5 向右到4，7>5 停，降层)
L1: head → 4 → 6 → ...          (从4，6>5 停，降层)
L0: head → ... → 4 → 5 → ...    (从4向右，forward[0]=5，命中！)
search(5) = true
```
每层最多比较常数次，总比较次数期望 O(log n)。

### 插入过程（update 数组的作用）

插入 val 时，`update[i]` 记录第 i 层上"新节点应插入位置的前驱"。插入 6（假设 lvl=2）：
```
查找 6 的位置，沿途记录 update:
  L2: update[2] = 节点4 (6 插在4之后)
  L1: update[1] = 节点4
  L0: update[0] = 节点5 (6 插在5之后)
新节点6.forward[0] = 5.forward[0] = 7; 5.forward[0] = 6
新节点6.forward[1] = 4.forward[1] = 7; 4.forward[1] = 6
```
逐层"链表插入"，每层 O(1)，共 lvl 层。

### 删除过程

删除 val 时同样用 update 数组找到前驱，然后逐层把目标节点的 `forward[i]` "绕过去"：
```
update[i].forward[i] = target.forward[i]
```
删除后若最高层变空，`level` 递减直至非空。

### 复杂度证明直觉

- 每层节点数期望为上层的 P 倍（P=0.5 则减半）→ 类似二分，层高 O(log n)。
- 查找每层向右走的期望步数 = 1/P（几何分布）→ 总步数 = 层数 × 1/P = O(log n)。

## 易错点

- **update 数组未记录或层级错乱:** 插入/删除必须在每层记录前驱 `update[i]`，漏记导致指针断链。删除时 `update[i].forward[i] != target` 就 break（目标不在该层）。
- **randomLevel 用 Math.random 还是 nextDouble:** 都可，但为可复现应固定种子（代码用 `new Random(42)`）。生产环境用线程安全随机源。
- **晋升概率 P 的选择:** P=0.5 简单（期望2层），P=0.25 节省空间（期望1.33层）但查找略慢。Redis 用 P=1/4。P 过大导致空间浪费，过小退化接近链表。
- **MAX_LEVEL 设过小:** 节点数很多时层高被截断，查找退化。一般 MAX_LEVEL = 16 支持 ~2^16 节点，32 支持更大规模。
- **删除后未调整 level:** 删除最高层节点后若不 `while(level>1 && head.forward[level-1]==null) level--`，会留下空层，查找从空层开始浪费。
- **边界：空表/单元素:** head 是哨兵，forward 初始全 null；插入第一个节点时 update 全指向 head，逻辑自洽。
- **forward 数组长度:** 每节点 `forward` 长度 = 其 `lvl`，不是 MAX_LEVEL（节省空间）。访问 `forward[i]` 前确保 i < lvl。
- **重复元素:** 本实现允许重复（不检查已存在）。若需去重，插入前先 search。
- **与红黑树混淆:** 跳表是概率平衡（期望 O(log n)），红黑树是严格平衡（最坏 O(log n)）。对最坏延迟敏感的场景（实时系统）慎用跳表。

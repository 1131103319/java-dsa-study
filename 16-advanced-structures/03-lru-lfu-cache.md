# LRU / LFU 缓存实现 —— 哈希表 + 链表

> 配对代码: `03-lru-lfu-cache.java`

## 比喻

- **LRU**像书架上"最近翻过的书放最前面"：每次看一本书就把它抽出来放最前；书架满了就从最后面（最久没翻）扔掉。哈希表让你 O(1) 找到书在哪个位置，双向链表让你 O(1) 把它挪到最前。
- **LFU**像按"被翻次数"淘汰：翻得越少越先扔。但同样翻次的书里，谁更久没翻谁先扔（频率相同时退化成 LRU）。哈希表 + 每个频率一条"按访问顺序排的链"实现。
- **哨兵节点**像书架两头钉两个"假书"：头哨兵的下一本是最前面，尾哨兵的上一本是最后面。有了哨兵，插入/删除时不用特判空表和首尾，代码大大简化。

## 定义

### LRU (Least Recently Used)
- 数据结构：`HashMap<key, DNode>` + 双向链表（带 head/tail 哨兵）。
- 链表语义：**头部 = 最近访问，尾部 = 最久未访问**。
- `get(key)`: 哈希 O(1) 命中 → 把节点 `moveToHead` → 返回值；未命中返回 -1。
- `put(key,val)`: 已存在则更新值并 `moveToHead`；否则新建节点插到头部，超容量则 `removeTail` 并从 map 删除。
- 全部操作 O(1)。

### LFU (Least Frequently Used)
- `valFreq: Map<key, [val, freq]>` —— 键到值与频率的映射。
- `freqMap: Map<freq, LinkedHashSet<key>>` —— 每个频率下的键集合（按访问顺序，迭代首元素 = 该频率最久未访问）。
- `minFreq` —— 当前最小频率（淘汰时用）。
- `get`: 命中 → `touch`（频率+1，从旧频率集移除加入新频率集）→ 返回值。
- `put`: 已存在 → 更新值并 `touch`；满 → 从 `freqMap[minFreq]` 取迭代首元素淘汰 → 新键频率=1，`minFreq=1`。
- `touch` 细节：从 `freqMap[f]` 移除键；若该频率集空且 `f==minFreq`，则 `minFreq++`；加入 `freqMap[f+1]`。

**复杂度:**

| 操作 | LRU | LFU |
|------|-----|-----|
| get | O(1) | O(1) |
| put | O(1) | O(1) |

## 为什么需要

- **缓存淘汰策略:** 缓存容量有限，必须决定"满了扔谁"。LRU/LFU 是两大经典策略，分别按"时间局部性"和"频率"决策。
- **LRU 适用:** 访问有强时间局部性（最近访问的很可能再访问）——网页缓存、CPU 缓存、LeetCode 经典题。
- **LFU 适用:** 访问频率差异大（热点数据反复访问）——比 LRU 更抗"扫描污染"（一次性大量新数据不会立刻挤掉热点）。但 LFU 对"过去热点现已冷却"适应慢。
- **哈希+链表组合是范式:** O(1) 查找（哈希）+ O(1) 有序维护（链表）的组合是缓存设计的通用模式。Java 的 `LinkedHashMap` 内置就是 LRU 的现成实现（`accessOrder=true` + `removeEldestEntry`）。

**LRU vs LFU vs ARC(自适应):**
```
时间局部性强 → LRU (简单、快)
频率差异大、抗扫描 → LFU
两者兼顾 → ARC / LRU-K (生产级缓存如 Caffeine 用 W-TinyLFU)
```

## 逐字拆解

### LRU 演示（容量=3）

```
put(1,10) put(2,20) put(3,30) → 链表: [3:30 2:20 1:10] (头=最近)
get(1)=10 → 1 移到头部: [1:10 3:30 2:20]
put(4,40) → 满容量，淘汰尾部(2:20最久): [4:40 1:10 3:30]
get(2)=-1 (已被淘汰)
```
`moveToHead` = `remove` + `addToHead` 两步，各 O(1)。

### LRU 哨兵的作用

```
head <-> A <-> B <-> C <-> tail
addToHead(x): x 插在 head 与 A 之间
removeTail: 删除 tail.prev (即 C)
无需特判"链表为空"或"删的是头/尾"，因为 head/tail 永远存在。
```

### LFU 演示（容量=2）

```
put(1,1) → {1:f1}; minFreq=1
put(2,2) → {1:f1, 2:f1}; freqMap[1]={1,2}
get(1)=1 → touch(1): 1 移到 f2, freqMap[1]={2}, freqMap[2]={1}; minFreq 仍1
           {1:f2, 2:f1}
put(3,3) → 满容量，淘汰 freqMap[minFreq=1] 首元素=2
           {1:f2, 3:f1}; minFreq=1
get(2)=-1
get(3)=3 → touch(3): 3→f2, freqMap[1]空→minFreq=2; {1:f2, 3:f2}
put(4,4) → 满，淘汰 freqMap[minFreq=2] 首元素=1 (1和3都f2，1更久未访问)
           {3:f2, 4:f1}; minFreq=1
get(1)=-1, get(3)=3, get(4)=4
```
关键：`freqMap[f]` 用 `LinkedHashSet` 保持插入顺序，迭代首元素 = 该频率下最久未 touch 的键——这就是"频率相同时按 LRU"的实现。

### LFU minFreq 维护

- 新插入键：`minFreq=1`（新键频率必为1）。
- `touch` 时若 `freqMap[f]` 变空且 `f==minFreq`：`minFreq=f+1`（因为该键升到 f+1，且没有其他键在 f）。
- 淘汰时直接用 `freqMap[minFreq]` 的首元素，无需扫描所有频率。

## 易错点

- **LRU 哨兵未初始化:** `head.next=tail; tail.prev=head` 必须在构造器中完成，否则 NPE。
- **双向链表 remove 漏改一端:** `remove(n)` 必须 `n.prev.next=n.next` 且 `n.next.prev=n.prev` 两句都写，漏一句导致链表断链。
- **LRU 容量=0:** 题目可能给 capacity=0，put 应直接返回不存。LFU 代码已判 `capacity<=0`。
- **LRU 更新已存在键:** 不是新建节点，而是更新值并 `moveToHead`；若误当新建会重复插入。
- **LFU minFreq 不更新:** `touch` 后若旧频率集空且等于 minFreq，必须 `minFreq++`；否则下次淘汰取错频率，淘汰了不该淘汰的键。
- **LFU 淘汰顺序:** 频率相同时淘汰"最久未访问"——用 `LinkedHashSet` 的迭代首元素（插入顺序最旧）。若用普通 `HashSet` 顺序不确定会淘汰错。
- **LFU 淘汰后未清理空频率集:** 淘汰后若 `freqMap[minFreq]` 空，应 `remove(minFreq)`（避免内存泄漏，且下次判断 isEmpty 正确）。
- **LFU touch 时 freqMap 集合未先 remove 旧键:** 必须先从 `freqMap[f]` 移除再加入 `freqMap[f+1]`，否则同一键出现在两个频率集。
- **LFU 新键 minFreq 重置:** 新插入键后 `minFreq=1` 必须设，无论之前 minFreq 是多少（淘汰后容量腾出，新键频率最低）。
- **用 LinkedHashMap 偷懒:** 面试常要求手写双向链表。`LinkedHashMap(accessOrder=true)` 是 LRU 的捷径但不应作为"手写实现"的答案。本代码为手写。

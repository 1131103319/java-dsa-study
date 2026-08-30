# ch16 (16-advanced-structures) 层2合并验证评估报告

## 验证范围

- 01-skiplist.md / 01-skiplist.java (跳表 SkipList)
- 02-segment-tree-bit.md / 02-segment-tree-bit.java (线段树与树状数组 BIT)
- 03-lru-lfu-cache.md / 03-lru-lfu-cache.java (LRU/LFU 缓存)
- 04-bloom-bitmap.md / 04-bloom-bitmap.java (布隆过滤器与位图)
- 05-btree-lsm.md (B树/B+树与 LSM，仅文档)
- README.md

## 第一件：章内角色互验

### 编译运行结果

| 文件 | 主类 | 编译 | 运行 | 预期输出匹配 |
|------|------|------|------|-------------|
| 01-skiplist.java | SkipList | OK | OK | 完全一致 |
| 02-segment-tree-bit.java | SegmentTreeBit | OK | OK | 完全一致 |
| 03-lru-lfu-cache.java | LruLfuCache | OK | OK | 完全一致 |
| 04-bloom-bitmap.java | BloomBitMap | OK | OK | 完全一致 |
| 05-btree-lsm.md | — | 仅文档 | — | 自洽 |

### 一致性校验明细

**01-skiplist：**
- 比喻（快车道/随机层高/forward指针）与定义一致。
- 查找示例 search(5)：L3→L2→L1→L0 逐层追踪，与代码输出结构（L3:9, L2:4→7→9, L1:4→6→7→8→9→10, L0:全量）一致，命中 true。
- 插入示例（update 数组作用）：假设插入 6 lvl=2，update[2]=4, update[1]=4, update[0]=5，逐层链表插入逻辑与代码 insert() 一致。
- 删除后结构变化与代码输出一致（删除 5 和 10 后 L0 去掉 5 和 10，L1 去掉 10）。
- 易错点与代码行为吻合（update 数组、randomLevel 固定种子、level 递减、forward 长度=lvl）。
- 无冲突。

**02-segment-tree-bit：**
- 线段树建树表：tree[1]=36, tree[2]=9, tree[3]=27, tree[4]=1, tree[5]=8, tree[6]=16, tree[7]=11, tree[10..13]=3,5,7,9，全部验证正确。
- 区间查询 [1,3]=15：递归拆分追踪与代码输出一致。
- 单点更新 arr[2]=5→10：tree[11]=10, tree[5]=13, tree[2]=14, tree[1]=41, query[1,3]=20，全部正确。
- 懒标记区间更新 [1,4]+5：sumRange[1,4]=44, sumRange[0,5]=56，与代码输出一致。
- BIT：tree[1..6]=1,4,5,16,9,20, prefix(3)=9, range(2,5)=24, 更新后 range(2,5)=28，全部正确。
- 易错点与代码行为吻合（4n 数组、节点编号、不相交/完全包含顺序、pushDown 时机、BIT 1-indexed）。
- 无冲突。

**03-lru-lfu-cache：**
- LRU 演示（容量=3）：put 1,2,3→[3:30 2:20 1:10], get(1)→[1:10 3:30 2:20], put(4)淘汰2→[4:40 1:10 3:30], get(2)=-1，与代码输出一致。
- LRU 哨兵说明与代码 head/tail 初始化一致。
- LFU 演示（容量=2）：逐步追踪 put(1),put(2),get(1),put(3)淘汰2,get(3),put(4)淘汰1，最终{3:f2,4:f1}，与代码输出一致。
- LFU minFreq 维护逻辑（touch 时旧频率集空且==minFreq 则 minFreq++，新键 minFreq=1）与代码 touch()/put() 一致。
- 易错点与代码行为吻合（哨兵初始化、remove 两端、minFreq 更新、LinkedHashSet 迭代首元素）。
- 无冲突。

**04-bloom-bitmap：**
- 位图位运算：idx=100→bits[1], 1L<<36, 插入5个→count=5，与代码输出一致。
- 布隆参数：m≈959 bits, k≈7，与代码输出 m=959 k=7 一致。
- 双哈希法 h_i=(h1+i*h2)%m 与代码 hash() 一致。
- 误判测试：100 个未插入元素误判数=0，与代码输出一致。
- **发现冲突1（已修复）：** .md 逐字拆解中 mix 函数注释为 "splitmix32 混淆"，但代码 mix() 使用的是 MurmurHash3 的 fmix32 常量（0x85ebca6b, 0xc2b2ae35, 三轮 xor-shift-multiply），非 splitmix32。已修正为 "MurmurHash3 fmix32 混淆"。
- 易错点与代码行为吻合（1L 非 1、floorMod 防负数、h2 非 0、不能删除）。
- 无其他冲突。

**05-btree-lsm（仅文档）：**
- B树定义：m 阶、孩子数 [⌈m/2⌉, m]、所有叶子同层，自洽。
- B+树定义：数据只在叶子、内部节点路标、叶子链表、键重复，自洽。
- LSM-Tree 定义：WAL→MemTable→SSTable→compaction、读从新到旧、墓碑删除，自洽。
- B+树高度计算：200^3=8×10^6, 200^4=1.6×10^9>10亿→4 次 I/O，正确。
- 三种放大表（写/读/空间）与缓解手段，自洽。
- 复杂度对比表自洽。
- 易错点自洽（B≠Binary、阶约束、数据只在叶子、读从新到旧、L0 重叠、WAL 作用）。
- 无冲突。

### 修复清单

| # | 文件 | 问题 | 修复 |
|---|------|------|------|
| 1 | 04-bloom-bitmap.md | mix 函数误称 splitmix32 | 改为 MurmurHash3 fmix32 |

## 第二件：层2两视角答题

### 子主题① 跳表 SkipList

**Q1:** 跳表如何实现 O(log n) 期望查找？randomLevel 的作用？
- 文档视角：多级 forward 指针快车道，从最高层向右向下逼近；randomLevel 随机分配层高，期望 O(log n)，无需旋转。通过。
- 代码视角：search() 从 level-1 downto 0 逐层 while forward[i].val<target；randomLevel() 用 rand.nextDouble()<P 连续晋升，MAX_LEVEL=16。通过。

**Q2:** update 数组在插入中的作用？
- 文档视角：记录每层前驱，逐层链表插入，避免断链。通过。
- 代码视角：insert() 中 update[i]=cur，然后 node.forward[i]=update[i].forward[i]; update[i].forward[i]=node。通过。

### 子主题② 线段树与树状数组

**Q1:** 线段树区间查询的递归逻辑？不相交/完全包含如何处理？
- 文档视角：不相交返回 0，完全包含返回节点值，否则分左右子递归。通过。
- 代码视角：query() 中 if(qr<l||r<ql)return 0; if(ql<=l&&r<=qr)return tree[node]; else 递归左右子之和。通过。

**Q2:** BIT 的 lowbit 是什么？更新和查询方向？
- 文档视角：lowbit=i&(-i)，更新沿 i+=lowbit 向上，查询沿 i-=lowbit 向左，1-indexed。通过。
- 代码视角：lowbit(x)=x&(-x)，update for(;idx<=n;idx+=lowbit)，prefix for(;idx>0;idx-=lowbit)。通过。

### 子主题③ LRU/LFU 缓存

**Q1:** LRU 如何实现 O(1)？哨兵作用？
- 文档视角：HashMap+双向链表，get→moveToHead，put超容量→removeTail；哨兵简化边界。通过。
- 代码视角：head/tail 哨兵，get→map.get+moveToHead，put→addToHead+if(size>cap)removeTail+map.remove。通过。

**Q2:** LFU 如何维护 minFreq？淘汰策略？
- 文档视角：新键 minFreq=1，touch 后旧频率集空且==minFreq 则 minFreq++；淘汰 freqMap[minFreq] 迭代首元素。通过。
- 代码视角：put 中 minFreq=1，touch 中 if(f==minFreq&&isEmpty()){remove;minFreq++}，淘汰 freqMap.get(minFreq).iterator().next()。通过。

### 子主题④ 布隆过滤器与位图

**Q1:** 布隆过滤器的假阳性/假阴性？为什么不能删？
- 文档视角：有假阳性无假阴性；不能删因为置 0 误伤共享位。通过。
- 代码视角：mightContain 全 1→可能存在，任一 0→false；BloomFilter 无 remove 方法。通过。

**Q2:** 位图 set/get 位运算？为什么用 1L？
- 文档视角：bits[idx/64]|=(1L<<(idx%64))，1<<36 在 int 溢出。通过。
- 代码视角：set: bits[idx/64]|=(1L<<(idx%64))，get: (bits[idx/64]&(1L<<(idx%64)))!=0。通过。

### 子主题⑤ B树/B+树与 LSM（仅文档）

**Q1:** B+树相比 B 栞做数据库索引的优势？
- 文档视角：(1)内部无数据→更多键→更矮；(2)叶子链表→范围查询顺序扫描。通过。

**Q2:** LSM 三种放大？删除如何实现？
- 文档视角：写放大/读放大/空间放大；删除写墓碑，compaction 物理清除。通过。

### 答题判定

所有子主题两视角均通过（⑤仅文档视角），无返工。

## 总结

- 修复数：1
- 答题：全部 PASS
- 判定：PASS

# 01 - 哈希函数与冲突解决（链地址 / 开放寻址）

> 配对文件：`01-hash-collision.java`

---

## 比喻

**哈希表 = 快递柜按编号分区。**

你有一排快递柜（数组），每个柜子有编号。快递员根据包裹上的手机号算出一个柜号（哈希函数），把包裹塞进去。如果两个包裹算出同一个柜号——**冲突**了，怎么办？

| 冲突策略 | 比喻 |
|---------|------|
| **链地址法** | 同一个柜子挂一个链子，把多个包裹串在一起 |
| **线性探测** | 这个柜子满了？往后挪一格，找到空柜子就塞 |
| **二次探测** | 往后挪 1 格、再 4 格、再 9 格……跳跃式找空位 |

---

## 定义

### 哈希函数

将任意大小的键 `key` 映射到固定范围 `[0, m-1]` 的函数：

```
h: key → {0, 1, 2, ..., m-1}
```

**除留余数法**：`h(key) = key mod m`（m 取质数，减少冲突）

**乘法哈希法**：`h(key) = ⌊m × (A·key mod 1)⌋`，其中 `A = (√5 − 1)/2 ≈ 0.618`

### 冲突解决

| 方法 | 核心思想 | 空间 | 删除 |
|------|---------|------|------|
| **链地址法 (Separate Chaining)** | 每个桶挂链表，冲突元素挂同一条链 | O(n+m) 额外指针 | 直接删链表节点 |
| **线性探测 (Linear Probing)** | `h, h+1, h+2, ...` 逐个找空位 | 无额外空间 | 需墓碑标记 |
| **二次探测 (Quadratic Probing)** | `h, h+1, h+4, h+9, ...` 跳跃找空位 | 无额外空间 | 需墓碑标记 |

---

## 为什么需要

### 为什么需要哈希函数？

直接寻址表（`table[key] = value`）能 O(1) 查找，但 key 空间可能巨大（如手机号有 10¹⁰ 种），分配那么大的数组不现实。哈希函数把大 key 空间**压缩**到小数组。

### 为什么会冲突？

鸽巢原理：把 n 个 key 压缩到 m 个槽位，当 n > m 时必然冲突。即使 n < m，哈希函数也不可能完美均匀分布。

### 为什么需要多种冲突解决策略？

- **链地址法**：实现简单，删除容易，但每个节点有指针开销，缓存不友好
- **开放寻址法**：无指针开销，缓存友好（数据连续存储），但删除复杂（墓碑），对装填因子敏感

---

## 逐字拆解

### 1. 除留余数法

```java
static int hashDiv(int key, int m) {
    return (key & 0x7FFFFFFF) % m;
}
```

- `key & 0x7FFFFFFF`：屏蔽最高符号位，将负数变为正数。Java 的 `%` 对负数返回负数，会得到负索引
- `% m`：取余映射到 `[0, m-1]`
- `m` 取质数：避免 key 有公因数时集中冲突。例如 m=12（非质数），key 为 {4, 16, 28, 40} 都映射到 4；取 m=13 则分散

### 2. 乘法哈希法

```java
double A = (Math.sqrt(5) - 1) / 2;     // 黄金比例相关常数
double frac = (key * A) - Math.floor(key * A);  // 取小数部分
return (int) Math.floor(m * frac);
```

- `A ≈ 0.618`：Knuth 推荐的常数，基于黄金分割比，散列效果好
- 取小数部分 `frac`：`key × A` 的整数部分对分布无贡献，小数部分才是关键
- `⌊m × frac⌋`：把 `[0,1)` 的小数映射回 `[0, m-1]`
- **优点**：对 m 的选择不敏感，不要求 m 是质数

### 3. 链地址法 — put 操作

```java
void put(int key, String value) {
    int i = idx(key);              // 1. 算桶号
    ChainNode cur = buckets[i];
    while (cur != null) {          // 2. 遍历链表找是否已存在
        if (cur.key == key) { cur.value = value; return; }  // 更新
        cur = cur.next;
    }
    ChainNode node = new ChainNode(key, value);
    node.next = buckets[i];        // 3. 头插法：新节点指向当前头
    buckets[i] = node;             //    新节点成为新头
    size++;
}
```

**头插法 vs 尾插法**：头插法 O(1)，但链表逆序；尾插法需遍历到尾。HashMap 用头插法（Java 8 改为先链表后红黑树）。

### 4. 链地址法 — remove 操作

```java
boolean remove(int key) {
    int i = idx(key);
    ChainNode cur = buckets[i], prev = null;
    while (cur != null) {
        if (cur.key == key) {
            if (prev == null) buckets[i] = cur.next;  // 删的是头节点
            else prev.next = cur.next;                 // 跳过当前节点
            size--;
            return true;
        }
        prev = cur;
        cur = cur.next;
    }
    return false;
}
```

关键：维护 `prev` 指针。删头节点和删中间节点的指针操作不同。

### 5. 线性探测 — put 操作

```java
void put(int key, String value) {
    int i = hash(key);
    while (keys[i] != EMPTY && keys[i] != DELETED && keys[i] != key) {
        i = (i + 1) % m;    // 线性向后探测，取模回绕
    }
    if (keys[i] == EMPTY || keys[i] == DELETED) {
        keys[i] = key;      // 找到空位或墓碑，放入
        size++;
    }
    vals[i] = value;        // 若 key 已存在则只更新 value
}
```

探测序列：`h(key), h(key)+1, h(key)+2, ...`，全部 mod m。

### 6. 线性探测 — remove 与墓碑

```java
boolean remove(int key) {
    // ... 找到 key 后
    keys[i] = DELETED;   // 不能设为 EMPTY！
    vals[i] = null;
}
```

**为什么不能设为 EMPTY？** 假设插入顺序是 A→B→C（B 和 C 都因 A 冲突而探测到后面）。如果删 B 后设为 EMPTY，查找 C 时探测到 B 的位置看到 EMPTY 就会停止，误认为 C 不存在。**墓碑（DELETED）** 表示"这里曾有数据，探测链可能继续"。

### 7. 二次探测 — 探测序列

```java
for (int j = 0; j < m; j++) {
    int i = (h + j * j) % m;    // h, h+1, h+4, h+9, h+16, ...
    if (keys[i] == EMPTY || keys[i] == key) { /* 放入 */ }
}
```

- **一次聚类（Primary Clustering）**：线性探测中，连续被占的槽位形成"长块"，新 key 落入块中时必须走完整个块，且会延长块
- **二次探测消除一次聚类**：跳跃式探测不会沿连续路径延长块
- **二次聚类（Secondary Clustering）**：哈希值相同的 key 走完全相同的探测序列。可用**双重哈希（Double Hashing）**解决：`step = h2(key)`，探测 `(h1 + j·h2) mod m`

---

## 易错点

### 1. 负数哈希

```java
// ❌ 错误：Java 中 -1 % 7 = -1，会得到负索引
int hash = key % m;

// ✅ 正确：屏蔽符号位
int hash = (key & 0x7FFFFFFF) % m;
```

### 2. 线性探测删除直接置空

```java
// ❌ 错误：删除后置 EMPTY，会打断探测链
keys[i] = EMPTY;

// ✅ 正确：设墓碑标记
keys[i] = DELETED;
```

### 3. 二次探测装填因子 > 0.5

二次探测**不能保证**在装填因子 α > 0.5 时一定能找到空位（探测序列可能不覆盖全部槽位）。必须保证 `α ≤ 0.5`，且 m 为质数。

### 4. 链地址法忘记更新已存在的 key

put 时必须先遍历链表检查 key 是否已存在。如果直接头插，会产生重复 key 的节点，导致 get 返回错误值。

### 5. 混淆一次聚类与二次聚类

| 聚类类型 | 出现在 | 原因 |
|---------|--------|------|
| 一次聚类 | 线性探测 | 连续占用槽形成长块 |
| 二次聚类 | 二次探测 | 相同 hash 的 key 走相同探测序列 |

### 6. 除留余数法 m 取 2 的幂

`key % (2^k)` 等价于取低 k 位，如果 key 的低位分布不均匀（如某些模式重复），冲突率飙升。应取**质数**。

### 7. 开放寻址法表满

链地址法表满了只是链变长，但开放寻址法表满（size == m）后 put 会无限循环。必须检查并扩容。

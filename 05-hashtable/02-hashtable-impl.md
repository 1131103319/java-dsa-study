# 02 - 哈希表手写实现与扩容 Rehash

> 配对文件：`02-hashtable-impl.java`

---

## 比喻

**哈希表扩容 = 停车场扩建。**

一个小停车场有 7 个车位（capacity=7）。车越来越多，每辆车按车牌号算出一个"推荐车位"。当车位占用率（装填因子）超过 75% 时，管理员决定扩建：新停车场有 14 个车位，**所有车必须重新计算车位号**——这就是 **rehash**。

| 概念 | 比喻 |
|------|------|
| 哈希表 | 停车场 |
| 桶 (bucket) | 车位 |
| 装填因子 | 占用率 = 停车数 / 车位数 |
| rehash | 扩建后所有车重新分配车位 |
| 阈值 | 75% 占用率触发扩建 |

---

## 定义

### 泛型哈希表 API

```
MyHashMap<K, V>
  put(key, value)      — 插入或更新
  get(key) → value     — 查找
  remove(key) → bool   — 删除
  containsKey(key)     — 判断是否存在
  size() / capacity() / loadFactor()
```

### 装填因子 (Load Factor)

```
α = size / capacity
```

- α 越小：空间浪费多，但查找快（链短/探测少）
- α 越大：空间利用率高，但查找慢（链长/探测多）
- 链地址法通常 α ≤ 0.75；开放寻址法通常 α ≤ 0.5

### Rehash

当 `α > threshold` 时：
1. 分配新数组（容量翻倍，取质数）
2. 遍历旧数组每个桶的每条链
3. 对每个 entry 重新计算哈希（因为 capacity 变了，`hash = hashCode % newCapacity`）
4. 插入新数组

---

## 为什么需要

### 为什么需要扩容？

不扩容的话，随着元素增多：
- 链地址法：链表越来越长，查找从 O(1) 退化为 O(n)
- 开放寻址法：探测序列越来越长，甚至找不到空位

扩容把链长/探测次数控制在常数级别，保证 **均摊 O(1)** 的查找性能。

### 为什么 rehash 时要重新计算哈希？

哈希函数是 `h(key) = hashCode % capacity`。capacity 变了，同一个 key 的哈希值必然变。如果沿用旧哈希值，元素会放错位置，get 永远找不到。

### 为什么容量取质数？

质数容量让哈希值分布更均匀（见 01 的易错点）。本实现用 `nextPrime(2*old + 1)` 找下一个质数。

---

## 逐字拆解

### 1. 数据结构

```java
class Entry<K, V> {
    K key;
    V value;
    Entry<K, V> next;    // 链地址法：同桶元素链成单链表
}

class MyHashMap<K, V> {
    private Entry<K, V>[] buckets;   // 桶数组
    private int size;                // 元素总数
    private int capacity;            // 桶数量
    private final double loadFactorThreshold;  // 触发 rehash 的阈值
}
```

### 2. 哈希函数 + 扰动

```java
private int hash(K key) {
    int h = (key == null) ? 0 : key.hashCode();
    h ^= (h >>> 16);                    // 高16位与低16位异或
    return (h & 0x7FFFFFFF) % capacity;  // 屏蔽符号位 + 取余
}
```

**为什么要 `h ^= (h >>> 16)`？** Java 的 `hashCode()` 可能低位变化不大（如某些对象的哈希码高位不同但低位相同）。异或让高位信息"混"入低位，减少冲突。这是 HashMap 源码的做法。

### 3. put 操作

```java
public void put(K key, V value) {
    int idx = hash(key);
    // Step 1: 遍历链表，看 key 是否已存在
    Entry<K, V> cur = buckets[idx];
    while (cur != null) {
        if (Objects.equals(cur.key, key)) {
            cur.value = value;   // 已存在 → 更新，不增加 size
            return;
        }
        cur = cur.next;
    }
    // Step 2: 不存在 → 头插法
    Entry<K, V> entry = new Entry<>(key, value);
    entry.next = buckets[idx];
    buckets[idx] = entry;
    size++;
    // Step 3: 检查装填因子
    if ((double) size / capacity > loadFactorThreshold) {
        rehash();
    }
}
```

### 4. rehash 全过程（核心）

```java
private void rehash() {
    // Step 1: 保存旧表
    int oldCapacity = capacity;
    Entry<K, V>[] oldBuckets = buckets;

    // Step 2: 新容量 = 下一质数(2*old+1)
    int newCapacity = nextPrime(oldCapacity * 2 + 1);
    capacity = newCapacity;
    buckets = new Entry[newCapacity];   // 新空表
    size = 0;                           // 重置，下面重新计数

    // Step 3: 遍历旧表每个桶
    for (int i = 0; i < oldCapacity; i++) {
        Entry<K, V> cur = oldBuckets[i];
        while (cur != null) {
            Entry<K, V> next = cur.next;     // ⚠ 先存 next！
            int newIdx = hash(cur.key);       // 用新 capacity 重新哈希
            cur.next = buckets[newIdx];       // 头插到新桶
            buckets[newIdx] = cur;
            size++;
            cur = next;                        // 继续处理旧链下一个
        }
    }
}
```

**关键细节 `Entry<K,V> next = cur.next`**：我们必须先保存 `cur.next`，因为 `cur.next = buckets[newIdx]` 会修改 cur 的 next 指针。如果不保存，就丢失了旧链表的后续节点。

### 5. 质数工具

```java
private static int nextPrime(int n) {
    if (n <= 2) return 2;
    int p = (n % 2 == 0) ? n + 1 : n;  // 从奇数开始
    while (!isPrime(p)) p += 2;         // 只检查奇数
    return p;
}
```

跳过偶数，效率提升一倍。`isPrime` 只需检查到 `√n`。

### 6. remove 操作

```java
public boolean remove(K key) {
    int idx = hash(key);
    Entry<K, V> cur = buckets[idx], prev = null;
    while (cur != null) {
        if (Objects.equals(cur.key, key)) {
            if (prev == null) buckets[idx] = cur.next;  // 删头节点
            else prev.next = cur.next;                    // 删中间/尾节点
            size--;
            return true;
        }
        prev = cur;
        cur = cur.next;
    }
    return false;
}
```

### 7. null key 处理

```java
private int hash(K key) {
    int h = (key == null) ? 0 : key.hashCode();  // null → 哈希为 0
    ...
}
```

Java HashMap 允许一个 null key，它固定放在 bucket[0]。本实现同样支持。

---

## 易错点

### 1. rehash 中忘记保存 next

```java
// ❌ 错误
while (cur != null) {
    int newIdx = hash(cur.key);
    cur.next = buckets[newIdx];   // cur.next 被修改！
    buckets[newIdx] = cur;
    cur = cur.next;               // 这里的 next 已经是新桶的头，不是旧链的下一个！
}

// ✅ 正确
while (cur != null) {
    Entry<K,V> next = cur.next;   // 先保存
    int newIdx = hash(cur.key);
    cur.next = buckets[newIdx];
    buckets[newIdx] = cur;
    cur = next;                    // 用保存的旧 next
}
```

这是手写 rehash **最常见的 bug**，会导致链表节点丢失或形成环。

### 2. rehash 后忘记更新 capacity

如果 `hash()` 方法读的是 `this.capacity`，而 rehash 中先设了 `buckets = new Entry[newCapacity]` 但还没更新 `capacity`，那 `hash()` 用的还是旧值，元素放错位置。必须**先更新 capacity，再重新哈希**。

### 3. put 更新时不 return

```java
if (cur.key == key) { cur.value = value; }
// 忘了 return → 继续执行头插，造成重复 key
```

### 4. 用 == 比较 key 而非 equals

```java
// ❌ 对 String 等引用类型，== 比较地址
if (cur.key == key) { ... }

// ✅ 用 Objects.equals，处理 null 且调用 equals
if (Objects.equals(cur.key, key)) { ... }
```

### 5. 装填因子计算用整数除法

```java
// ❌ 整数除法，3/4 = 0，永远不触发扩容
if (size / capacity > threshold) { ... }

// ✅ 转为浮点
if ((double) size / capacity > threshold) { ... }
```

### 6. 扩容倍数太小

每次只 +1 扩容，会导致频繁 rehash，均摊分析不再成立。应至少翻倍：`newCapacity = 2 * oldCapacity`。

### 7. rehash 期间线程不安全

本实现是单线程的。如果在 rehash 过程中另一个线程 put/get，会读到不一致状态。Java HashMap 在多线程扩容时甚至可能形成链表环导致死循环（Java 7 头插法，Java 8 改尾插有所改善但仍不安全）。

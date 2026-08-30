# 01 — 动态数组手写实现（扩容 / 增删改查）

## 比喻

动态数组像"能伸缩的停车场"：停满了不报错，而是旁边再圈一块同样大的地（翻倍），把车一辆辆挪过去继续停。挪车偶尔发生，但平均每辆车的入场成本还是 O(1)。

## 定义

**动态数组（Dynamic Array）**是用一块连续内存存储元素的线性结构，底层是原生数组。它对外暴露"无限容量"的假象：当底层数组满了，自动分配更大的数组并把旧数据搬过去。核心操作复杂度：

| 操作 | 复杂度 |
|------|--------|
| `get(i)` / `set(i)` | O(1) |
| `add(尾部)` | 均摊 O(1) |
| `add(中间)` / `remove(中间)` | O(n)（要搬移元素） |
| `indexOf` | O(n) |

## 为什么需要

- 原生数组长度固定，无法在运行时扩容；动态数组解决了这个问题。
- 连续内存带来 CPU 缓存友好性，随机访问 O(1)，是绝大多数列表场景的首选。
- 理解 `ArrayList` 的底层原理，才能避免在高频头插/中间删场景踩坑。

## 逐字拆解（对应 `01-dynamic-array.java`）

### 扩容核心
```java
private void ensureCap(int minCap) {
    if (minCap <= data.length) return;        // 没满，直接返回
    int newCap = data.length;
    while (newCap < minCap) newCap *= 2;      // 倍增策略
    int[] bigger = new int[newCap];
    for (int i = 0; i < size; i++) bigger[i] = data[i]; // 搬运
    data = bigger;
}
```

### 尾部追加
```java
void add(int v) {
    ensureCap(size + 1);    // 保证容量
    data[size++] = v;       // 写入后 size+1
}
```

### 中间插入
```java
void add(int idx, int v) {
    ensureCap(size + 1);
    for (int i = size; i > idx; i--) data[i] = data[i - 1]; // 从后往前搬，腾出 idx
    data[idx] = v;
    size++;
}
```
> 从后往前搬，避免覆盖。如果从前往后搬，会把后面的元素冲掉。

### 按下标删除
```java
int removeAt(int idx) {
    int old = data[idx];
    for (int i = idx; i < size - 1; i++) data[i] = data[i + 1]; // 从前往后搬，填补 idx
    size--;
    return old;
}
```
> 删除时搬移方向与插入相反：从前往后搬填补空洞。

## 易错点

- **插入时搬移方向**：必须从后往前搬（`i` 从 `size` 递减到 `idx+1`），否则覆盖。
- **删除时搬移方向**：必须从前往后搬（`i` 从 `idx` 递增到 `size-2`），否则覆盖。
- **倍增 vs 固定增量**：固定 `+10` 会让 n 次插入退化到 O(n²)；倍增才能均摊 O(1)。
- **缩容可选**：删除很多元素后可以缩容，但要注意缩容时机（如 size < cap/4 时折半），避免"抖动"（反复扩缩）。
- **越界检查不能省**：`get`/`set`/`removeAt` 都要检查 `idx` 范围。

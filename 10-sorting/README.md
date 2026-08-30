# 第十章：排序 (Sorting)

本章覆盖三大排序主题：比较排序、快排优化与归并应用、非比较排序与理论速查。每个算法配有可运行的 Java 代码和六角色讲解（比喻/定义/为什么需要/逐字拆解/易错点）。

## 目录

### 子主题一：比较排序

| 编号 | 文件 | 算法 | 时间复杂度 | 稳定 |
|------|------|------|-----------|------|
| 01 | `01-bubble-sort.java` + `.md` | 冒泡排序 | O(n²) / 最好 O(n) | 稳定 |
| 02 | `02-selection-sort.java` + `.md` | 选择排序 | O(n²) | 不稳定 |
| 03 | `03-insertion-sort.java` + `.md` | 插入排序 | O(n²) / 最好 O(n) | 稳定 |
| 04 | `04-quick-sort.java` + `.md` | 快速排序 | O(n log n) / 最坏 O(n²) | 不稳定 |
| 05 | `05-merge-sort.java` + `.md` | 归并排序 | O(n log n) | 稳定 |
| 06 | `06-heap-sort.java` + `.md` | 堆排序 | O(n log n) | 不稳定 |

### 子主题二：快排优化与归并应用

| 编号 | 文件 | 主题 | 要点 |
|------|------|------|------|
| 07 | `07-quick-sort-3way.java` + `.md` | 三路快排 | 大量重复元素时接近 O(n) |
| 08 | `08-quick-sort-randomized.java` + `.md` | 随机化快排 | 消除最坏情况可预测性 |
| 09 | `09-merge-inversion-count.java` + `.md` | 归并求逆序对 | O(n log n) 替代暴力 O(n²) |

### 子主题三：非比较排序与理论速查

| 编号 | 文件 | 算法 | 时间复杂度 | 稳定 |
|------|------|------|-----------|------|
| 10 | `10-counting-sort.java` + `.md` | 计数排序 | O(n + k) | 稳定 |
| 11 | `11-radix-sort.java` + `.md` | 基数排序 | O(d(n + k)) | 稳定 |
| 12 | `12-bucket-sort.java` + `.md` | 桶排序 | 平均 O(n + k) | 取决桶内 |
| 13 | `13-sorting-stability-lowerbound.java` + `.md` | 稳定性与下限 | Ω(n log n) 比较排序下限 | — |

## 编译运行

```bash
cd 10-sorting
D=$(mktemp -d /tmp/jchk_XXXX)
javac -d "$D" 01-bubble-sort.java && java -cp "$D" BubbleSort
# 其他文件同理，类名见各文件
```

## 学习路径

1. 先学冒泡→选择→插入（简单排序，建立比较-交换思维）
2. 再学快排→归并→堆排（高效排序，理解分治与堆结构）
3. 然后学三路快排与随机化（快排优化，理解工程实践）
4. 最后学非比较排序与稳定性/下限（突破理论极限）

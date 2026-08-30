import java.util.Arrays;
import java.util.Comparator;

/**
 * 贪心策略与正确性证明 —— 交换论证 (Exchange Argument)
 *
 * 本文件演示：
 *   1. 任务调度问题（带截止期的利润最大化）—— 贪心 + 交换论证证明
 *   2. 反例：0/1 背包中贪心失效，说明证明的必要性
 *
 * 预期输出:
 * === 任务调度（带截止期，最大化利润） ===
 * 选择任务: T1(profit=35, deadline=3) T2(profit=30, deadline=4) T3(profit=25, deadline=1) T4(profit=20, deadline=3) T5(profit=15, deadline=1) 
 * 排序后（按利润降序）: T1(35,3) T2(30,4) T3(25,1) T4(20,3) T5(15,1) 
 * 调度结果: 槽3←T1(35) 槽4←T2(30) 槽1←T3(25) 槽2←T4(20) 跳过T5(15)
 * 总利润: 110
 *
 * === 反例：0/1 背包贪心失效 ===
 * 背包容量=50
 * 物品: A(w=10,v=60,比=6.0) B(w=20,v=100,比=5.0) C(w=30,v=120,比=4.0) 
 * 贪心按性价比选: A+B, 总价值=160
 * 最优解: B+C, 总价值=220
 * 贪心非最优！说明贪心策略必须经过正确性证明
 */
class GreedyStrategyAndCorrectness {

    // ===== 1. 任务调度：带截止期，最大化总利润 =====

    static class Job {
        String name;
        int profit;
        int deadline; // 截止期：任务必须在 <= deadline 的某个时间槽完成

        Job(String name, int profit, int deadline) {
            this.name = name;
            this.profit = profit;
            this.deadline = deadline;
        }
    }

    /**
     * 贪心策略：
     *   (a) 按利润降序排序
     *   (b) 对每个任务，尝试分配到 <= deadline 的最大空闲时间槽
     *
     * 交换论证证明正确性：
     *   设 OPT 是某个最优解，GREEDY 是贪心解。
     *   考察贪心选中的第一个任务 j（利润最大的任务）。
     *   若 OPT 也选了 j，递归处理剩余子问题。
     *   若 OPT 没选 j，但选了某个利润更低的任务 k 占据了同一时间槽：
     *     - 用 j 替换 k，总利润不降（profit[j] >= profit[k]）
     *     - 替换后仍合法（j 的 deadline >= k 的 deadline，因为 j 排序在前）
     *     - 得到新的最优解 OPT' 包含 j
     *   重复此交换，直到 OPT 被逐步变换为 GREEDY，且每步利润不降。
     *   因此 GREEDY 也是最优解。 ∎
     */
    static int[] scheduleJobs(Job[] jobs) {
        // 按利润降序排序
        Job[] sorted = jobs.clone();
        Arrays.sort(sorted, Comparator.comparingInt((Job j) -> j.profit).reversed());

        int maxDeadline = 0;
        for (Job j : sorted) maxDeadline = Math.max(maxDeadline, j.deadline);

        int[] slot = new int[maxDeadline + 1]; // slot[t] = 任务在时间槽 t 的索引（0 表示空闲）
        int totalProfit = 0;
        StringBuilder schedule = new StringBuilder();

        for (Job j : sorted) {
            // 找 <= deadline 的最大空闲槽
            int t = j.deadline;
            while (t > 0 && slot[t] != 0) t--;
            if (t > 0) {
                slot[t] = j.profit; // 简化：存利润值
                totalProfit += j.profit;
                schedule.append(String.format("槽%d←%s(%d) ", t, j.name, j.profit));
            } else {
                schedule.append(String.format("跳过%s(%d) ", j.name, j.profit));
            }
        }

        System.out.println("调度结果: " + schedule.toString().trim());
        return new int[]{totalProfit};
    }

    // ===== 2. 反例：0/1 背包贪心失效 =====

    static class Item {
        String name;
        int weight;
        int value;
        double ratio;

        Item(String name, int weight, int value) {
            this.name = name;
            this.weight = weight;
            this.value = value;
            this.ratio = (double) value / weight;
        }
    }

    static int greedyKnapsack01(Item[] items, int capacity) {
        Item[] sorted = items.clone();
        Arrays.sort(sorted, Comparator.comparingDouble((Item i) -> i.ratio).reversed());

        int totalValue = 0;
        int totalWeight = 0;
        StringBuilder chosen = new StringBuilder();
        for (Item i : sorted) {
            if (totalWeight + i.weight <= capacity) {
                totalWeight += i.weight;
                totalValue += i.value;
                chosen.append(i.name + "+");
            }
        }
        System.out.println("贪心按性价比选: " + chosen.substring(0, chosen.length()-1)
                + ", 总价值=" + totalValue);
        return totalValue;
    }

    // 暴力枚举求最优（用于对比）
    static int optimalKnapsack01(Item[] items, int capacity) {
        int n = items.length;
        int best = 0;
        StringBuilder bestChoice = new StringBuilder();
        for (int mask = 0; mask < (1 << n); mask++) {
            int w = 0, v = 0;
            StringBuilder combo = new StringBuilder();
            for (int i = 0; i < n; i++) {
                if ((mask & (1 << i)) != 0) {
                    w += items[i].weight;
                    v += items[i].value;
                    combo.append(items[i].name + "+");
                }
            }
            if (w <= capacity && v > best) {
                best = v;
                bestChoice = new StringBuilder(combo);
            }
        }
        System.out.println("最优解: " + bestChoice.substring(0, bestChoice.length()-1)
                + ", 总价值=" + best);
        return best;
    }

    public static void main(String[] args) {
        // ===== 任务调度 =====
        System.out.println("=== 任务调度（带截止期，最大化利润） ===");
        Job[] jobs = {
            new Job("T1", 35, 3),
            new Job("T2", 30, 4),
            new Job("T3", 25, 1),
            new Job("T4", 20, 3),
            new Job("T5", 15, 1),
        };

        System.out.print("选择任务: ");
        for (Job j : jobs) System.out.print(j.name + "(profit=" + j.profit + ", deadline=" + j.deadline + ") ");
        System.out.println();

        // 按利润降序排序后打印
        Job[] sorted = jobs.clone();
        Arrays.sort(sorted, Comparator.comparingInt((Job j) -> j.profit).reversed());
        System.out.print("排序后（按利润降序）: ");
        for (Job j : sorted) System.out.print(j.name + "(" + j.profit + "," + j.deadline + ") ");
        System.out.println();

        int[] result = scheduleJobs(jobs);
        System.out.println("总利润: " + result[0]);
        System.out.println();

        // ===== 0/1 背包反例 =====
        System.out.println("=== 反例：0/1 背包贪心失效 ===");
        int capacity = 50;
        Item[] items = {
            new Item("A", 10, 60),
            new Item("B", 20, 100),
            new Item("C", 30, 120),
        };
        System.out.println("背包容量=" + capacity);
        System.out.print("物品: ");
        for (Item i : items)
            System.out.printf("%s(w=%d,v=%d,比=%.1f) ", i.name, i.weight, i.value, i.ratio);
        System.out.println();

        int greedy = greedyKnapsack01(items, capacity);
        int optimal = optimalKnapsack01(items, capacity);
        System.out.println("贪心非最优！说明贪心策略必须经过正确性证明");
    }
}

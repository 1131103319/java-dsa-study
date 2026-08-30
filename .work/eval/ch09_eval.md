# ch09 层2合并验证评估报告

负责章：09-balanced-tree-trie（AVL / 红黑树 / Trie）
验证日期：2026-08-29
工具链：Java 25（openjdk 25.0.2）

## 一、章内角色互验

### 文件清单
- 01-avl-tree.{md,java} — AVL 树原理与实现
- 02-red-black-tree.{md,java} — 红黑树原理（理论+骨架）
- 03-trie.{md,java} — Trie 前缀树

### 编译运行
3 个 .java 全部编译通过、运行通过。实际输出与 .java 末尾"预期输出"注释逐行比对，**完全一致**。

> 特别说明：ch09 红黑树为"理论+骨架"，聚焦插入修复（删除作为练习）。骨架编译运行通过，isValid() 验证返回 PASS。

### 一致性核查
| 核查项 | 结果 |
|--------|------|
| 01 比喻（自带平衡器跷跷板/提拔中层干部）与 AVL 定义（BST + |BF|≤1）一致 | PASS |
| 01 四种失衡（LL/RR/LR/RL）表格与 rotateRight/rotateLeft/insert 代码一致 | PASS |
| 01 LL/RR/LR/RL 四组演示均得 20[bf=0] 10[bf=0] 30[bf=0]，实际输出匹配 | PASS |
| 01 顺序插入 1~7 高度 3、完美平衡、层序全 bf=0，实际输出匹配 | PASS |
| 01 删除根4后 5[bf=0] 2[bf=0] 6[bf=-1] 1[0] 3[0] 7[0]，实际输出匹配 | PASS |
| 01 删除用子树平衡因子判断方向（非插入值），代码与 .md 易错点③一致 | PASS |
| 02 比喻（双色工牌公司）与红黑五性质一致 | PASS |
| 02 2-3-4 树对应表（2/3/4 节点→黑/黑+红/黑+两红）与代码演示一致 | PASS |
| 02 rotateLeft/insertFixup 三情况（叔红裂变/叔黑内侧旋转/叔黑外侧染色旋转）代码与 .md 一致 | PASS |
| 02 插入 10,20,30,15,25,5,1 七步中序演化、最终层序 20(B) 10(R) 30(B) 5(B) 15(B) 25(R) 1(R)、黑高2、验证 PASS，实际输出匹配 | PASS |
| 02 顺序插入 1~15 层序/黑高3/树高6/验证 PASS，实际输出匹配 | PASS |
| 02 横向打印树结构（右在上、左在下）实际输出与预期一致；30.left=25 符合红黑性质 | PASS |
| 02 NIL 哨兵（黑色、自指）与新节点默认红色，代码与 .md 易错点一致 | PASS |
| 03 比喻（字符拼装树/电话拨号树）与 Trie 定义一致 | PASS |
| 03 TrieNode（26 children/isEnd/count/wordCount）与代码一致 | PASS |
| 03 insert/search/startsWith/countPrefix/autoComplete/delete 实现与 .md 拆解一致 | PASS |
| 03 countPrefix(app)=4 / appl=3 / ban=3 / b=3 / c=0，实际输出匹配 | PASS |
| 03 autoComplete(app)=[app,apple,application,apply] / ban=[ban,banana,band]，实际输出匹配 | PASS |
| 03 删除 "app" 后 search(app)=false 但 apple/application 不受影响、countPrefix(app)=3，实际输出匹配 | PASS |
| 03 词频统计（the=3/apple=2/best=2/is=1/ever=1）实际输出匹配 | PASS |
| 易错点（更新高度顺序、LR/RL 两次旋转、删除方向判断、新节点高度1、新节点默认红、根染黑、NIL 哨兵、search vs startsWith、count vs wordCount、删除不删整条路径）与代码行为吻合 | PASS |

### 发现冲突
无。ch09 三节文档与代码无矛盾。红黑树骨架（含插入修复+性质验证）行为与 .md 描述一致。

## 二、层2两视角答题

### 子主题① AVL 树原理与实现
- **文档视角**：能答出 AVL 定义（|BF|≤1）、平衡因子公式、四种失衡情况（LL右旋/RR左旋/LR先左后右/RL先右后左）、旋转图示、插入用 val 判断方向、删除用子树 BF 判断方向。
- **代码视角**：rotateRight/rotateLeft（先更新下层 y/x 再更新上层）、insert 四情况判断、delete 重新平衡（bf>1 && bf(left)>=0 等）实现与 .md 一致；四组旋转演示、1~7 平衡树、删除演示实际输出匹配。
- **判定**：两视角均通过。

### 子主题② 红黑树原理(理论+骨架)
- **文档视角**：能答出五条性质、黑高定义、与 AVL 对比（宽松平衡/旋转少）、2-3-4 树对应、插入修复三情况（叔红裂变/叔黑内侧/叔黑外侧）、新节点默认红、根染黑、NIL 哨兵。
- **代码视角**：rotateLeft/rotateRight 维护 parent 指针、insertFixup 三情况循环+镜像、verify 递归检查性质4/5、isValid 检查根黑。骨架编译运行通过，1~7 与 1~15 验证均 PASS。
- **判定**：两视角均通过。骨架定位（插入修复，删除作练习）与 .md 声明一致。

### 子主题③ Trie 前缀树
- **文档视角**：能答出 Trie 定义、节点结构（26 叉/isEnd/count/wordCount）、O(L) 与词库无关、search vs startsWith 区别、countPrefix/autoComplete/delete 逻辑、删除自底向上判断可删性。
- **代码视角**：insert（逐字符+count++/isEnd/wordCount++）、findNode、search/startsWith/countPrefix、collectWords（DFS）、deleteHelper（自底向上 isEmpty 判断）实现与 .md 一致；查找/前缀计数/自动补全/删除/词频统计实际输出匹配。
- **判定**：两视角均通过。

## 三、结论

- **verdict：PASS**
- **fixes：0**（ch09 无需修改）
- 三节 .md/.java 角色互验无矛盾，编译运行全通过（红黑树骨架验证 PASS），预期输出与实际输出一致，两视角答题全部覆盖 required_facts。

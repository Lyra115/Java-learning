# Decision Tree Navigator | 决策树交互导航

Text-driven troubleshooting assistant using a custom rooted, multi-child tree. / 基于自定义有根多叉树的交互式排查与建议工具。

## Features / 功能

- 按文本文件构建树；沿用户回答进入子节点并给出叶节点建议。 / Load a tree from a text file and follow answers to leaf recommendations.
- 支持返回上一问题、从根节点重新开始、退出会话。 / Backtrack, restart from root, or exit a session.
- 支持前序遍历、缩进树形输出、节点数、叶节点数、树层数和最大子节点数统计。 / Preorder traversal, indented outline, node/leaf/level counts and maximum child count.
- 文件格式错误或载入失败时保留旧树，避免破坏当前会话数据。 / Reject malformed loads while retaining the previously loaded tree.

## Design / 设计

| Class | Responsibility / 职责 |
| --- | --- |
| [TreeNode](src/navigator/TreeNode.java) | 节点字段与父子关系 / Node fields and parent-child links |
| [Tree](src/navigator/Tree.java) | 递归查找、遍历、统计及交互导航 / Recursive search, traversal, statistics and navigation |
| [TreeDriver](src/navigator/TreeDriver.java) | 文本解析、格式校验与主菜单 / Text parsing, validation and menu |
| [InvalidTreeFormatException](src/navigator/InvalidTreeFormatException.java) | 文件格式异常 / File-format exception |

For a tree of n nodes, full preorder traversal and recursive node/leaf counting are O(n), with O(h) recursive stack space for tree height h. / n 个节点的树，完整前序遍历及节点/叶节点计数为 O(n)，递归栈空间为 O(h)，h 为树高。

## Run / 运行

From this directory / 在本目录执行：

```sh
javac -encoding UTF-8 -d out src/navigator/*.java
java -cp out navigator.TreeDriver
```

Use `L` to load [example.txt](example.txt), `H` to follow the tree, `T` for preorder traversal, `V` for outline and `S` for statistics. Test invalid option input or an invalid file to examine error handling. / 依次演示载入、导航、遍历、结构显示和统计，并尝试非法选项或错误文件观察异常处理。

## Scope / 范围

Rule-based, not a trained ML classifier or a generative chatbot. User-provided tree files define all recommendations. / 基于固定规则和树结构，不是训练得到的机器学习分类器或生成式聊天机器人。

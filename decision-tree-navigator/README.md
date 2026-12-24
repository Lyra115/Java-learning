# Decision Tree Navigator / 决策树导航

从文本载入多叉树，逐步回答问题并获得建议。支持回退、重新开始、前序遍历和结构统计。新文件格式错误时保留原树。

Load a text tree and follow questions to a recommendation. Backtracking and restart preserve the tree. A malformed file leaves the previous tree available.

## Run / 运行

Load `example.txt` from the menu. Each node uses three lines for its label, option and message. / 在菜单中载入 `example.txt`。每个节点用三行记录标识、选项和消息。

```sh
javac -encoding UTF-8 -d out src/navigator/*.java
java -cp out navigator.TreeDriver
```

# Java Data Structure Applications / Java 数据结构应用

A collection of Java console, Swing and Android projects demonstrating data structures, stateful simulations, and practical problem solving. Each project includes source code, bilingual documentation, and build instructions.

这里整理了我的 Java 数据结构、桌面与安卓应用作品，涵盖顺序存储、自定义链表、多电梯调度模拟、多叉树、Swing 桌面界面与 Android 应用。每个项目都有源代码、中英文说明及编译运行方法。

## Recommended review path / 推荐阅读顺序

- **Algorithms and testing / 算法与测试：** [Elevator Simulation](elevator%20simulation/) → [Decision Tree Navigator](decision-tree-navigator/) → [RFID Inventory Manager](doubly-linked%20list%20application/).
- **Application development / 应用开发：** [Android Playlist](android-playlist/) → [Mailbox Manager](mailbox-manager/) → [Audio Playlist Manager](playlist%20of%20audio%20files/).

The documentation distinguishes implemented features, demonstration steps and known limits. / 项目说明区分已实现功能、演示步骤与已知边界。

## Projects / 项目列表

| Project / 项目 | What it does / 功能 | Engineering highlights / 技术亮点 |
| --- | --- | --- |
| [Elevator Simulation / 电梯调度模拟](elevator%20simulation/README.md) | Simulate passenger requests and multiple elevators / 模拟请求与多电梯运行 | FIFO queue, state machine, SCAN-inspired multi-passenger dispatch, custom console visualization / 队列、状态机、同向多乘客调度与自制调试可视化 |
| [Audio Playlist Manager / 音频播放列表管理器](playlist%20of%20audio%20files/README.md) | Maintain song metadata and named playlists / 管理歌曲与具名播放列表 | Fixed-capacity array, positional updates, deep copy / 定长数组、按位置更新与深拷贝 |
| [RFID Inventory Manager / RFID 库存管理器](doubly-linked%20list%20application/README.md) | Track items through shelves, carts, and checkout / 跟踪商品在货架、购物车和结账流程中的状态 | Custom doubly linked list, ordered insertion, node removal / 自定义双向链表、有序插入与节点删除 |
| [Decision Tree Navigator / 决策树导航](decision-tree-navigator/) | Guided troubleshooting / 交互式排查 | Tree traversal and input validation / 树遍历与输入校验 |
| [Mailbox Manager / 邮箱管理器](mailbox-manager/) | Local mail storage / 本地邮件管理 | Swing and serialization / 双界面与序列化 |
| [Android Playlist / 安卓播放列表](android-playlist/) | Audio library / 曲目管理 | Array storage and media playback / 数组存储与音频播放 |

## Getting started / 开始使用

Clone the `homework` branch, open a project folder, and follow that project's README. A working JDK is required.

克隆 `homework` 分支后，进入对应项目文件夹，按项目 README 中的命令编译运行。需要安装 JDK。

```sh
git clone --branch homework --single-branch https://github.com/Lyra115/Java-learning.git
cd Java-learning
```

## What these projects demonstrate / 项目能力

- Data structures chosen for specific tasks, with complexity notes where relevant. / 面向实际需求选择数据结构，并关注时间复杂度。
- Separation of input handling, domain state, and core operations. / 分离输入处理、领域状态和核心操作。
- Validation, error handling, and documented trade-offs. / 输入校验、异常处理及设计权衡。
- Instrumentation for understanding behavior: the elevator project adds a switchable step-by-step console view. / 电梯项目额外提供可切换的逐步控制台可视化，帮助理解运行过程。

These are educational implementations and prototypes. The console and Swing projects use standard Java libraries; the Android playlist uses the Android SDK and Gradle. The RFID and elevator projects are software simulations without hardware or database integration.

这些是课程实践与原型作品。控制台和 Swing 项目使用 Java 标准库；安卓应用需要 Android SDK 和 Gradle。RFID 与电梯项目是软件模拟，不接入真实设备或数据库。

# Mailbox Manager | 本地邮箱管理器

A Java mailbox prototype with a console and a Swing desktop interface sharing the same data model.

一个 Java 本地邮箱原型，包含控制台和 Swing 桌面界面，二者共用邮件与文件夹数据模型。

## Features / 功能

- 撰写本地邮件记录、创建自定义文件夹、查看、移动、删除邮件与清空回收站。 / Compose local records, create folders, view, move, delete and clear trash.
- 按主题或日期分别进行升序/降序排序。 / Sort by subject or date, ascending or descending.
- 使用 Java 对象序列化保存至 `mailbox.obj`；保存时先写入临时文件再替换旧存档，读取失败时保留旧文件。 / Serialize state to mailbox.obj, writing a temporary file before replacement and retaining an unreadable save.
- 控制台与 Swing 复用核心模型，减少界面和业务逻辑之间的重复。 / Share core model operations across CLI and Swing.

## Architecture / 代码结构

| Class | Responsibility / 职责 |
| --- | --- |
| [Email](src/mailbox/Email.java) | 邮件字段 / Message data |
| [Folder](src/mailbox/Folder.java) | 集合、排序与邮件管理 / Collection, sorting, message operations |
| [Mailbox](src/mailbox/Mailbox.java) | 文件夹管理、控制台入口和读写存档 / Folder operations, CLI entry and persistence |
| [MailboxGUI](src/mailbox/MailboxGUI.java) | Swing 交互、消息列表及对话框 / Swing interaction, message lists and dialogs |

## Run / 运行

From this directory / 在本目录执行：

```sh
javac -encoding UTF-8 -d out src/mailbox/*.java
java -cp out mailbox.Mailbox --gui
```

Omit `--gui` for console mode; Swing requires a desktop environment. / 去掉 `--gui` 即可使用控制台菜单；Swing 需要桌面环境。

**Suggested demo / 演示建议：** 创建两个邮件记录，按主题或日期排序，将邮件移入自定义文件夹，保存退出，再启动并检查数据恢复。 / Create two messages, sort them, move one into a custom folder, save and reopen to inspect restored data.

## Scope / 范围

Local educational prototype. It does not send or receive network email, integrate with SMTP/IMAP, or offer multi-user authentication. Only load trusted local serialized data. / 本地课程原型，不含真实邮件收发、SMTP/IMAP 接入或多用户认证。只应打开可信的本地序列化文件。

# Mailbox Manager / 邮箱管理器

通过命令行或 Swing 窗口管理邮件和文件夹。两个界面共用同一套本地数据模型，通过序列化保存状态。

Manage messages and folders from a console or Swing window. Both interfaces share a local mailbox model with serialized storage.

## Run / 运行

Omit `--gui` for the console menu. / 去掉 `--gui` 即可使用命令行菜单。

```sh
javac -encoding UTF-8 -d out src/mailbox/*.java
java -cp out mailbox.Mailbox --gui
```

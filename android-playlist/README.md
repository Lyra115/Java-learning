# Android Playlist | 安卓播放列表管理器

An Android application extending an array-backed Java playlist into a native, interactive mobile prototype.

将 Java 的自定义数组播放列表扩展为原生 Android 应用，支持实际本地音频播放和跨启动保存。

## Features / 功能

- 每个列表最多 50 首曲目，支持添加、删除、指定位置插入、艺人筛选及多列表管理。 / Up to 50 tracks per playlist, positional edits, artist filtering and multiple playlists.
- 支持复制并独立编辑播放列表；底层歌曲记录可深拷贝。 / Deep-copy playlists for independent editing.
- 通过系统文件选择器关联本地音频，使用 `MediaPlayer` 播放，保存 URI 读取权限。 / Attach audio via the system picker, play with MediaPlayer and retain read access.
- 以 JSON 编码播放列表，通过 `SharedPreferences` 存储，重新打开可恢复选择及数据。 / Persist playlist data and selection across launches using JSON and SharedPreferences.

## Architecture / 代码结构

| Component | Responsibility / 职责 |
| --- | --- |
| [MainActivity](app/src/main/java/playlist/MainActivity.java) | Android 界面、事件处理、媒体播放与持久化 / UI, events, playback and persistence |
| [Playlist](app/src/main/java/playlist/Playlist.java) | 定长数组、位置操作、复制与筛选 / Fixed array, positional operations, copies and filtering |
| [SongRecord](app/src/main/java/playlist/SongRecord.java) | 曲目信息与字段校验 / Track information and validation |
| [FullPlaylistException](app/src/main/java/playlist/FullPlaylistException.java) | 容量错误 / Capacity exception |

## Build and demo / 构建与演示

Open this directory in Android Studio with JDK 17 and Android SDK 35; minimum API level is 24. / 在 Android Studio 中打开本目录，使用 JDK 17 与 Android SDK 35；最低 API 24。

```sh
./gradlew assembleDebug
```

Windows: `gradlew.bat assembleDebug`. Install the generated debug APK on an emulator or device.

**Suggested demo / 演示建议：** 选择预置曲目 Window Seat 试听 → 添加或关联本地音频 → 复制播放列表并删除副本中的曲目 → 关闭并重新打开应用，检查数据是否仍保留。 / Play the bundled sample, add or attach a local track, edit a copied playlist, restart and inspect the persisted state.

## Scope / 边界

Local prototype; no account service, cloud synchronization or streaming service. The steps above are suggested manual checks, not a claim of automated UI test coverage.

本地原型，不包含账号体系、云端同步或在线流媒体服务。以上为演示检查步骤，不代表已完成自动化 UI 测试。

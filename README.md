# 简单读书（Kotlin 重写版）

对「简单读书」Android APK（`com.example.txtreader`）的反编译分析与 **Kotlin 重写**。

原应用是一个本地 TXT 小说阅读器。本仓库用 Kotlin + 现代 Android 架构（AndroidX / Material Components / Kotlin 协程 / ViewBinding）重写了它的全部功能，并保留了原有的数据存储契约与设置键名，可与原版数据兼容。

## 功能

| 模块 | 说明 |
| --- | --- |
| 首页自定义 | 点击顶部图片换图（选择图片 / 还原系统图片）、点击文字行内编辑、沉浸式隐藏状态栏 |
| 书架 | 扫描本地 TXT、导入、删除（可同时删除源文件）、首字母排序 |
| 阅读引擎 | 编码自动检测（UTF-8 / UTF-16LE/BE / GBK）、按页排版、章节识别、进度记录 |
| 章节 | 8 类章节标题正则识别、章节跳转、进度条 |
| 阅读设置 | 字号 / 行距 / 段距 / 字距 / 边距 / 字体 / 文字色 / 背景色 |
| 主题 | 白天 / 夜间 / 自动切换、亮度调节（滑动手势）、侧边抽屉一键明暗切换 |
| 交互 | 触摸翻页、摇一摇唤出菜单、右滑打开章节列表、音量键翻页 |
| 搜索 | 按书名/正文内容搜索 |
| 崩溃处理 | 捕获未处理异常、写日志、复制反馈、重启应用 |

## 工程结构

```
app/src/main/java/com/example/txtreader/
├── DushuApp.kt               # Application，崩溃处理初始化
├── data/
│   ├── Book.kt               # 书籍模型（对应原 model.d）
│   ├── BookDatabase.kt       # SQLite（TXTReader，v3，两张表）
│   ├── BookRepository.kt     # 增删改查
│   ├── BookContentProvider.kt# 与原版 URI 契约兼容的 Provider
│   └── ReaderSettings.kt     # 阅读设置（键名与原版一致）
├── reader/
│   ├── CharsetDetector.kt    # 编码检测
│   ├── ChapterDetector.kt    # 章节正则（8 条，与原版一致）
│   └── TxtReader.kt          # 分页 / 章节映射 / 进度
├── ui/
│   ├── MainActivity.kt       # 书架
│   ├── ReadActivity.kt       # 阅读页
│   ├── SearchTxtActivity.kt  # 搜索
│   ├── FileSelectActivity.kt # 文件选择
│   ├── BookSettingActivity.kt# 设置
│   ├── adapter/              # 列表适配器
│   └── widget/ReaderView.kt  # 自定义绘制的阅读视图
└── util/                     # 文件扫描 / 拼音首字母 / 崩溃处理 / 扩展
```

## 反编译分析

APK 为 ARM 平台、targetSdk 23（Android 6.0）、签名 `SANNIO`。反编译工具：jadx 1.5.7（Java 源码）+ apktool 3.0.3（资源/smali）。

关键发现：

- 原始 DEX 仅 1 个 `classes.dex`，其中约 1000 个类是内嵌的 `android.support.*` 支持库（重写时用 AndroidX 依赖替代）；应用自身代码约 100 个类，且经过混淆（`a`、`aa`、`b.a.a.a` 等）。
- 数据库 `TXTReader` v3：`allBookList`（全部扫描到的书）与 `bookList`（阅读列表 + 进度）。
- 设置存储于 `reader_settings` 与 `main_top_pref` 两个 SharedPreferences。
- 编码检测原版使用 jcharset；章节识别使用 8 条正则。
- 反编译出的原始 Java 源码与资源保存在 `reverse-engineering/` 目录，供对照参考。

详细的类对照、数据库 schema 与常量见 [`reverse-engineering/README.md`](reverse-engineering/README.md)。

## 构建

使用 Android Studio（Arctic Fox 或更高）或命令行 Gradle：

```bash
./gradlew assembleDebug
```

> 仓库已包含 Gradle 9.9.3 Wrapper。首次运行会自动下载 Gradle 发行版，请确保网络通畅，并已安装 Android SDK（compileSdk 34）。项目使用 AGP 9.5.3（内置 Kotlin 支持，无需单独应用 Kotlin Android 插件）。

## 自动构建（CI）

仓库配置了 GitHub Actions 工作流 [`.github/workflows/build-apk.yml`](.github/workflows/build-apk.yml)：向 `main` / `master` 推送代码或创建 Pull Request 时会自动编译 Debug APK（JDK 17 + Android SDK 34 + Gradle 9.9.3），编译成功后可在 Actions 运行页面的 **Artifacts** 中下载 `dushu-debug-apk`。所有 Action 均使用 Node 24 版本，构建零警告。

也可在 Actions 页面手动触发（workflow_dispatch）。

## 声明

本项目仅用于学习与技术分析。原应用的版权归其原作者所有。

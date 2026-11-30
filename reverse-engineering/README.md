# 反编译分析资料

本目录保存从 APK 反编译得到的原始资料，供 Kotlin 重写时对照参考。

## 内容

| 路径 | 说明 |
| --- | --- |
| `original.apk` | 原始 APK（964 KB，签名 SANNIO，targetSdk 23） |
| `decompiled-java/com/example/txtreader/` | jadx 反编译出的应用自身 Java 源码（混淆后） |
| `decompiled-java/cat/ereza/customactivityoncrash/` | 内嵌的崩溃捕获库源码 |
| `resources/AndroidManifest.xml` | 解码后的清单文件 |
| `resources/strings.xml` | 解码后的字符串资源（119 条） |

> APK 中约 1000 个 `android.support.*` 类未收录——它们是内嵌的支持库，重写时已用 AndroidX 依赖替代。需要完整反编译可参考下方命令。

## 反编译命令

```bash
# Java 源码
jadx -d sources app.apk

# 资源与 smali
apktool decode app.apk -o resources
```

## 原版架构映射

| 原版类（混淆名） | 功能 | Kotlin 重写 |
| --- | --- | --- |
| `MyApplication` | 初始化崩溃捕获 | `DushuApp.kt` |
| `MainActivity` | 书架、导入、顶部横幅 | `ui/MainActivity.kt` |
| `ReadActivity` | 阅读主界面、手势、菜单 | `ui/ReadActivity.kt` |
| `SearchTxtActivity` | 全文搜索 | `ui/SearchTxtActivity.kt` |
| `FileSelectActivity` | 文件浏览 | `ui/FileSelectActivity.kt` |
| `BookSettingActivity` | 设置 | `ui/BookSettingActivity.kt` |
| `model.d` | 书籍实体（Serializable） | `data/Book.kt` |
| `model.b` | 阅读引擎（分页/章节/编码） | `reader/*` |
| `model.f` | SQLiteOpenHelper（v3） | `data/BookDatabase.kt` |
| `model.g` / `TxtReaderContentProvider` | ContentProvider | `data/BookContentProvider.kt` |
| `a.k` | 拼音首字母 / 剪贴板 | `util/PinyinUtils.kt` |
| `a.i` | 屏幕尺寸工具 | `ReaderView` |
| `b.a.a.c` | jcharset 编码检测 | `reader/CharsetDetector.kt` |
| `cat.ereza.customactivityoncrash` | 崩溃捕获 | `util/CrashHandler.kt` |

## 数据库 Schema

数据库名 `TXTReader`，版本 3。

```sql
CREATE TABLE bookList(
  _id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
  book_name TEXT NOT NULL,
  book_path TEXT NOT NULL,
  book_length LONG,
  book_summary TEXT,
  book_chapters TEXT,
  current_chapter_title TEXT,
  book_progress DOUBLE NOT NULL,
  last_read_time LONG DEFAULT 0,
  book_buf_begin LONG,
  book_buf_end LONG
);

CREATE TABLE allBookList(
  _id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
  book_name TEXT NOT NULL,
  book_path TEXT NOT NULL,
  book_name_firstletter TEXT NOT NULL,
  book_length LONG,
  if_opened INT DEFAULT 0,
  last_modify_time LONG,
  parent_path TEXT,
  sd_root TEXT
);
```

ContentProvider authorities：`com.example.txtreader`
- `content://com.example.txtreader/bookList` / `bookList/#`
- `content://com.example.txtreader/allBookList` / `allBookList/#`

## SharedPreferences 键

`reader_settings`：`reader_settings_textsize`、`reader_settings_linespace`、`reader_settings_paragraphspace`、`reader_settings_textspace`、`reader_settings_marginspace`、`reader_settings_textcolor`、`reader_settings_bgcolor`、`reader_settings_typeface`、`screen_brightness_mode`、`reader_settings_brightness_day`、`time_mode`、`auto_day_night_switch`、`page_anim_switch`、`page_way`、`last_time_mode_change_date`

`main_top_pref`：`main_top_text`、`main_top_picture_path`、`if_first_time_open`、`if_first_time_read`

## 章节识别正则（原版 model.b 的 8 条）

1. 第X章 / 第X卷
2. Chapter / No + 数字
3. ☆ / 楔子 / 参考书目 / (数字)
4. 数字编号行
5. 中文数字 + 顿号/点号
6. 番外
7. Part + 编号
8. 上册 / 尾声 / 下册 / 序言 / 前言 / 后记 / 正文

详见 `reader/ChapterDetector.kt`。

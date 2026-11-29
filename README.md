     # 📝 NotePad 彩色便签记事本

> 基于 Android 官方 NotePad 示例扩展开发的彩色便签记事本应用，采用 **ContentProvider + SQLite** 存储，支持彩色便签、搜索、置顶、分类、代办、桌面小组件、备份恢复等功能。

---

## 📋 目录

- [实验要求覆盖情况](#-实验要求覆盖情况)
- [✨ 功能特性](#-功能特性)
- [🗄 数据库设计](#-数据库设计)
- [🏗 技术架构](#-技术架构)
- [📂 项目结构](#-项目结构)
- [🚀 构建与运行](#-构建与运行)
- [📱 功能使用说明](#-功能使用说明)
- [🖥 界面预览](#-界面预览)
- [🔧 开发要点与踩坑记录](#-开发要点与踩坑记录)
- [📜 License](#-license)

---

## 🎯 实验要求覆盖情况

### 基本要求（必做，2/2 全部完成）

| 要求 | 实现情况 | 关键代码 |
|------|----------|----------|
| NoteList 界面笔记条目增加**时间戳显示** | ✅ 每条便签显示「修改于 yyyy-MM-dd HH:mm」 | [NotesList.java](app/src/main/java/com/example/android/notepad/NotesList.java) · [noteslist_item.xml](app/src/main/res/layout/noteslist_item.xml) |
| 添加**笔记查询功能**（按标题或内容） | ✅ 顶部搜索框实时模糊匹配标题 + 正文，支持清除与无结果提示 | [NotesList.java](app/src/main/java/com/example/android/notepad/NotesList.java) · [notes_list.xml](app/src/main/res/layout/notes_list.xml) |

### 附加功能（要求至少 2 项，实际完成 9 项）

| # | 功能 | 实现情况 | 对应老师建议方向 |
|---|------|----------|------------------|
| 1 | **UI 美化** | ✅ 自定义主题配色、渐变搜索栏、卡片式列表、稿纸编辑器、空状态页 | UI 美化 |
| 2 | **笔记置顶 / 收藏** | ✅ 长按置顶/取消，星标展示，置顶自动排到最前 | — |
| 3 | **导出 / 分享笔记** | ✅ 单条分享 + 导出全部为纯文本 | 导出笔记 |
| 4 | **彩色便签** | ✅ 8 种马卡龙色 + 两列网格 + 长按换色 + 编辑器纸张同步 | 笔记便签 |
| 5 | **桌面小组件** | ✅ AppWidget 便签网格，点击打开、＋ 新建、自动刷新 | 笔记便签 |
| 6 | **偏好设置** | ✅ 默认颜色 / 字体大小 / 视图模式 | 偏好设置 |
| 7 | **笔记分类** | ✅ 设置分类 + 顶部分类筛选栏 + 卡片标签 | 笔记分类 |
| 8 | **代办功能** | ✅ 标记代办 + 完成切换 + 卡片显示待办/已完成 | 添加代办 |
| 9 | **本地备份恢复** | ✅ JSON 导出/导入，保留全部字段 | 导出笔记 / 云备份恢复（本地版） |

---

## ✨ 功能特性

### 基本功能

#### 1. 彩色便签网格列表
- 列表采用 **两列 GridView** 布局，每条笔记渲染为圆角彩色卡片
- 卡片包含：标题、正文预览（最多 60 字）、修改时间、置顶星标、分类标签、代办状态
- 8 种马卡龙配色：柠檬黄 / 薄荷绿 / 天空蓝 / 樱花粉 / 薰衣草紫 / 蜜桃橙 / 纯白 / 深灰

#### 2. 时间戳显示
- 每条笔记显示 `修改于 yyyy-MM-dd HH:mm` 格式的最后修改时间
- 列表默认按 **置顶优先 + 修改时间倒序** 排列

#### 3. 笔记查询
- 顶部搜索框实时监听输入变化，按 `title LIKE '%kw%' OR note LIKE '%kw%'` 过滤
- 搜索框右侧有清除按钮，无关键词时自动隐藏
- 无匹配结果时显示专属空状态提示「没有找到匹配的笔记 / 换个关键词试试」

### 扩展功能

#### 4. 彩色便签与换色
- 长按便签 → **便签颜色** → 在调色板中选择颜色，立即生效
- 打开编辑器时，稿纸背景自动同步为对应便签颜色
- 深灰便签自动切换为白色文字，保证可读性（`NoteColors` 内置明暗文字对比度计算）

#### 5. 笔记置顶 / 收藏
- 长按便签可「置顶 / 取消置顶」
- 置顶便签右上角显示金色 ⭐ 星标，并始终排在列表最前
- 数据库 `pinned` 字段（0/1）控制，排序规则 `ORDER BY pinned DESC, modified DESC`

#### 6. 桌面便签小组件
- 长按桌面 → Widgets → 记事本 → **我的便签**，拖到桌面
- 小组件展示 2 列彩色便签网格，点击便签直接打开编辑器
- 右上角 **＋** 按钮可从桌面新建便签
- 在 App 内编辑、改色、置顶、删除后，桌面小组件通过 `notifyChange` 自动刷新

#### 7. 导出 / 分享笔记
- 编辑器菜单 → **分享**：将单条笔记标题 + 正文以纯文本分享
- 列表菜单 → **导出全部**：将所有笔记拼接为纯文本，调用系统分享面板

#### 8. 偏好设置 ⚙️
- 列表菜单 → **设置** 进入设置页
- **默认便签颜色**：选择新建笔记的默认颜色（8 色调色板）
- **字体大小**：小（14sp）/ 中（18sp）/ 大（22sp）
- **列表视图**：两列网格 / 单列列表
- 配置通过 `SharedPreferences` 持久化存储

#### 9. 笔记分类 📂
- 编辑器菜单 → **设置分类**：弹出对话框输入分类名（如「工作」「生活」「学习」），可清除分类
- 列表页顶部出现**横向分类筛选栏**，点击标签只显示该分类笔记；点「全部」恢复
- 便签卡片底部显示彩色分类标签
- 分类数据从数据库动态去重加载（`LinkedHashSet` 去重）

#### 10. 代办功能 ☑
- 编辑器菜单 → **标记为代办**（再次点击取消）
- 代办便签卡片显示 **☐ 待办**（橙色）或 **☑ 已完成**（灰色）
- 长按代办便签 → **标记完成 / 取消完成**，切换完成状态
- 数据库字段：`is_todo`（0/1）、`completed`（0/1）、`due_date`（预留截止时间）

#### 11. 本地备份恢复 💾
- 列表菜单 → **备份到文件**：通过 Storage Access Framework 让用户选择保存位置，导出 JSON 文件（含全部字段）
- 列表菜单 → **从文件恢复**：选择备份 JSON 文件，便签追加导入（不覆盖现有数据，防止误删）
- JSON 格式示例：
  ```json
  [
    {
      "title": "学习笔记",
      "note": "ContentProvider 的 Binder 通信...",
      "created": 1732000000000,
      "modified": 1732100000000,
      "pinned": 1,
      "color": 2,
      "category": "学习",
      "is_todo": 0,
      "completed": 0,
      "due_date": 0
    }
  ]
  ```

---

## 🗄 数据库设计

### notes 表（当前版本 v5）

| 字段 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| `_id` | INTEGER PRIMARY KEY | — | 主键，自增 |
| `title` | TEXT | (系统默认) | 笔记标题 |
| `note` | TEXT | '' | 笔记正文 |
| `created` | INTEGER | 当前时间 | 创建时间戳（ms） |
| `modified` | INTEGER | 当前时间 | 修改时间戳（ms） |
| `pinned` | INTEGER | 0 | 是否置顶（0=否，1=是） |
| `color` | INTEGER | 0 | 便签颜色索引（0-7，对应 `NoteColors.VALUES`） |
| `category` | TEXT | '' | 分类名（空字符串=未分类） |
| `is_todo` | INTEGER | 0 | 是否代办（0=普通笔记，1=代办） |
| `completed` | INTEGER | 0 | 代办是否完成（0=待办，1=已完成） |
| `due_date` | INTEGER | 0 | 代办截止时间戳（0=无截止时间，预留） |

### 默认排序规则
```sql
ORDER BY pinned DESC, modified DESC
```
置顶便签优先，同组内按修改时间倒序。

### 数据库迁移记录

| 版本 | 变更内容 | 迁移方式 |
|------|----------|----------|
| v1 | 原始示例（title, note, created, modified） | — |
| v2 | Live Folder 支持 | — |
| v3 | 新增 `pinned` 字段 | `ALTER TABLE ADD COLUMN` |
| v4 | 新增 `color` 字段 | `ALTER TABLE ADD COLUMN` |
| v5 | 新增 `category`、`is_todo`、`completed`、`due_date` 字段 | `ALTER TABLE ADD COLUMN` |

> 所有升级均使用 `ALTER TABLE` 追加列，**保留旧数据不丢失**。

---

## 🏗 技术架构

| 模块 | 技术实现 | 说明 |
|------|----------|------|
| 数据存储 | SQLite + ContentProvider | 通过 `NotePadProvider` 统一封装增删改查，支持跨进程共享 |
| 列表展示 | GridView + CursorAdapter | 自定义 `NotesAdapter` 绑定彩色便签卡片 |
| 数据刷新 | ContentObserver + notifyChange | 数据变更后自动刷新列表与桌面小组件 |
| 桌面小组件 | AppWidgetProvider + RemoteViewsService | `NotePadWidgetProvider` 入口，`NotePadWidgetService` 提供网格数据 |
| 配置存储 | SharedPreferences | `NotePreferences` 封装默认颜色、字体、视图模式 |
| 备份恢复 | Storage Access Framework (SAF) | `NoteBackup` 序列化/反序列化 JSON |
| UI 主题 | Holo Light + 自定义 drawable | 不依赖 AppCompat，纯 drawable 实现现代感 UI |
| 颜色系统 | NoteColors 工具类 | 8 色板 + 明暗文字对比度自动计算 |

### 核心数据流转

```
用户操作 (新建/编辑/删除/改色/置顶)
        │
        ▼
ContentResolver.insert/update/delete
        │
        ▼
NotePadProvider ──写入──▶ SQLite 数据库
        │
        └──notifyChange()──▶ ContentObserver
                                   │
                ┌──────────────────┼──────────────────┐
                ▼                  ▼                  ▼
          NotesList 刷新      小组件刷新         其他监听者
```

---

## 📂 项目结构

```
app/src/main/
├── AndroidManifest.xml                     # 应用清单（注册 Activity、Provider、Widget）
├── java/com/example/android/notepad/
│   ├── NotePad.java                        # 数据契约：字段常量、URI、排序规则
│   ├── NotePadProvider.java                # ContentProvider 实现 + SQLiteOpenHelper 数据库升级
│   ├── NoteColors.java                     # 8 色便签色板 + 文字对比度计算
│   ├── ColorAdapter.java                   # 颜色选择器适配器（设置页 + 换色调色板）
│   ├── NotePreferences.java                # SharedPreferences 封装（默认颜色/字体/视图）
│   ├── NotesList.java                      # 便签网格列表 + 搜索 + 分类筛选 + 长按菜单 + 备份
│   ├── NoteEditor.java                     # 稿纸风格编辑器 + 分类设置 + 代办标记
│   ├── NoteBackup.java                     # JSON 备份导出 / 导入
│   ├── SettingsActivity.java               # 设置页
│   ├── TitleEditor.java                    # 标题编辑对话框
│   ├── NotesLiveFolder.java                # Live Folder 支持
│   ├── NotePadWidgetProvider.java          # 桌面小组件入口 + 刷新通知
│   └── NotePadWidgetService.java           # 小组件便签网格数据服务
└── res/
    ├── drawable/                           # 便签卡片、搜索框、渐变背景、色卡等 drawable
    │   ├── card_background.xml
    │   ├── category_tag_background.xml     # 分类标签背景
    │   ├── header_background.xml           # 搜索栏渐变背景
    │   ├── search_field_background.xml     # 搜索框圆角背景
    │   ├── grid_selector.xml
    │   ├── widget_background.xml
    │   └── widget_card_0~7.xml             # 小组件 8 色卡片背景
    ├── layout/
    │   ├── notes_list.xml                  # 列表页（搜索栏 + 分类筛选 + 网格 + 空状态）
    │   ├── noteslist_item.xml              # 单条便签卡片
    │   ├── note_editor.xml                 # 稿纸编辑器
    │   ├── activity_settings.xml           # 设置页
    │   ├── widget_notes.xml                # 小组件容器
    │   ├── widget_note_item.xml            # 小组件单条便签
    │   └── title_editor.xml
    ├── menu/
    │   ├── list_options_menu.xml           # 列表页菜单（新建/备份/恢复/设置）
    │   ├── list_context_menu.xml           # 长按菜单（打开/换色/置顶/完成/复制/删除）
    │   └── editor_options_menu.xml         # 编辑器菜单（保存/分享/分类/代办）
    ├── xml/note_widget_info.xml            # 小组件尺寸与更新配置
    └── values/                             # colors.xml / strings.xml / styles.xml
```

---

## 🚀 构建与运行

### 环境要求
- Android Studio Hedgehog / Koala 或更新版本
- Gradle JDK：**JDK 21**（Android Studio 内置 jbr-21）
- minSdk 14 / targetSdk 23
- 已将失效的 `jcenter()` 仓库替换为 `mavenCentral()`

### 构建步骤
1. 用 Android Studio 打开项目根目录 `d:\Android\NotePad`
2. 等待 Gradle 同步完成（首次需下载依赖）
3. 连接 Android 设备或启动模拟器（推荐 Pixel 7 / API 34）
4. 点击 Run 按钮 ▶，或命令行执行：
   ```bash
   ./gradlew installDebug
   ```

### 添加桌面小组件
1. 回到桌面，**长按空白处**
2. 选择 **Widgets（小组件）**
3. 找到 **记事本** → 展开 **我的便签**
4. 长按预览拖到桌面任意位置
5. 可拖动边框调整小组件大小（建议至少 3×2）

---

## 📱 功能使用说明

### 新建笔记
- 列表页右上角 **＋** 按钮
- 桌面小组件右上角 **＋**
- 键盘快捷键 `Ctrl + N`

### 搜索笔记
- 在顶部搜索框输入关键词，自动按标题和正文模糊过滤
- 点搜索框右侧 **×** 清除关键词

### 设置分类
- 打开任意笔记 → 菜单 → **设置分类**
- 输入分类名（如「工作」「生活」「学习」）→ 确定
- 返回列表，顶部分类筛选栏会出现对应标签，点击可筛选

### 标记代办与完成
- 打开笔记 → 菜单 → **标记为代办**
- 列表页长按该代办便签 → **标记完成**（再次点击可取消完成）
- 卡片上会显示 ☐ 待办 / ☑ 已完成

### 置顶 / 换色 / 删除
- 长按任意便签 → 在弹出菜单选择「置顶」「便签颜色」「删除」

### 偏好设置
- 列表菜单 → **设置**
- 调整默认便签颜色、字体大小、列表视图模式

### 备份与恢复
- 列表菜单 → **备份到文件**：选择保存位置，导出 `notepad_backup.json`
- 列表菜单 → **从文件恢复**：选择备份文件，便签追加导入
- **注意**：恢复是追加模式，不会删除现有笔记

### 保存笔记
- 编辑器在 `onPause()` 时**自动保存**
- 也可点顶部 💾 按钮手动保存并退出

---

## 🖥 界面预览

| 彩色便签网格 | 实时搜索 | 分类筛选 |
|:---:|:---:|:---:|
| 两列彩色卡片，显示标题/预览/时间/星标/分类/代办 | 按标题或正文实时过滤 | 顶部标签栏按分类筛选 |

| 稿纸编辑器 | 便签颜色选择 | 桌面小组件 |
|:---:|:---:|:---:|
| 背景同步便签颜色，横线稿纸风格 | 长按换色，8 色马卡龙 | 桌面显示便签，点击打开 |

| 设置页 | 备份恢复 | 置顶便签 |
|:---:|:---:|:---:|
| 默认颜色 / 字体 / 视图模式 | JSON 导出导入 | 金色星标，自动排到最前 |

---

## 🔧 开发要点与踩坑记录

### 1. ContentProvider 的 DISTINCT 查询限制
**问题**：分类筛选需要查询不重复的分类名，最初在 projection 传入 `"DISTINCT category"`，导致启动崩溃：
```
java.lang.IllegalArgumentException: Invalid column DISTINCT category
```
**原因**：`SQLiteQueryBuilder` 会校验 projection 中每一项是否为合法列名，不支持 `DISTINCT` 关键字。
**解决**：改为查询所有非空 `category`，在 Java 侧用 `LinkedHashSet` 去重。

### 2. SQLite 数据库升级保留旧数据
每次新增字段都通过 `ALTER TABLE ADD COLUMN` 实现，而非重建表，确保用户已有笔记不丢失。版本从 v3 → v4 → v5 逐级判断。

### 3. 桌面小组件 GridView 布局
**问题**：小组件内 GridView 与 empty view 同时设置 `layout_weight="1"` 时，RemoteViews 中布局异常导致便签不显示。
**解决**：改用 `FrameLayout` 叠加布局，GridView 占满，empty view 覆盖在上方。

### 4. jcenter 仓库废弃
原始项目使用已停止服务的 `jcenter()`，导致新环境无法同步依赖。替换为 `mavenCentral()`，并移除过时的 `buildToolsVersion 23.0.1`。

### 5. 深浅色文字自动适配
`NoteColors` 为每种颜色预计算了 `DARK_TEXT` 布尔值，浅色便签用深色文字，深灰便签自动切换白色文字，避免在彩色背景上出现可读性问题。

### 6. 小组件与列表的联动刷新
通过 `ContentResolver.notifyChange()` + `ContentObserver` 机制，App 内数据变更后同时刷新列表和桌面小组件，保证两处数据一致。

---

## 📜 License

基于 Android Open Source Project NotePad 示例改造，遵循 [Apache License 2.0](https://www.apache.org/licenses/LICENSE-2.0)。

---

> 本项目为移动软件开发课程期中实验，在官方 NotePad 示例基础上扩展了 9 项附加功能，涵盖数据存储、UI 美化、桌面组件、配置管理、备份恢复等多个 Android 开发知识点。

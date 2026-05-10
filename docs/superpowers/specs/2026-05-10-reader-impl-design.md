# 阅读器完整实现设计方案

## 概述

将阅读器重构为高度模块化的架构，完全对齐开源阅读(Legado)的功能和体验。

## 整体布局

```
┌─────────────────────────────────────────────────────────┐
│  ←  书籍名称（超长...）    换源 筛选 ↓ 云端  ···  │
├─────────────────────────────────────────────────────────┤
│  第X章 章节名称                              │
│  来源: https://xxx.com  |  书源: XX阅读       │
├─────────────────────────────────────────────────────────┤
│                                                         │
│                    阅读内容区域                           │
│                  (点击中间显示/隐藏工具栏)                 │
│                                                         │
├─────────────────────────────────────────────────────────┤
│       📖        🔍        🎨        🤖        │
│     目录      搜索      界面      Copilot            │
└─────────────────────────────────────────────────────────┘
```

## 模块架构

### 1. ReaderCore - 阅读核心模块
**文件**: `ReaderCore.kt`
- 章节加载与缓存
- 阅读进度保存
- 翻页逻辑（滚动/点击/仿真）
- 手势处理

### 2. TopToolbar - 顶部工具栏
**文件**: `TopToolbar.kt` + `top_toolbar.xml`
```
├── 返回按钮 (←)
├── 书籍名称 (可折叠显示)
├── 换源按钮
├── 筛选按钮
├── 下载按钮
└── 更多菜单 (展开菜单)
    ├── 更新目录
    ├── 添加书签
    ├── 编辑内容
    ├── 拉取云端进度
    ├── 智能净化
    └── AI矫正
```

### 3. ChapterInfoBar - 章节信息栏
**文件**: `ChapterInfoBar.kt` + `chapter_info_bar.xml`
```
├── 章节名称
├── 来源网站/本地文件地址
└── 书源名称
```

### 4. BottomNavigation - 底部导航
**文件**: `BottomNavigation.kt` + `bottom_navigation.xml`
```
├── 目录 (📖)
├── 搜索 (🔍)
├── 界面 (🎨)
└── Copilot (🤖)
```

### 5. DirectoryDialog - 目录对话框
**文件**: `DirectoryDialog.kt` + `dialog_directory.xml`
```
├── TabLayout: [目录] [书签]
├── 目录列表 (RecyclerView)
│   ├── 支持正序/倒序排序
│   └── 当前章节高亮
├── 书签列表 (RecyclerView)
└── 工具栏
    ├── 左上角: 返回按钮
    └── 右上角: 排序按钮
```

### 6. SearchDialog - 搜索对话框
**文件**: `SearchDialog.kt` + `dialog_search.xml`
```
├── 搜索输入框
├── 搜索模式切换: [智能搜索] [关键字搜索]
├── 历史记录
└── 搜索结果列表
```

### 7. ReaderSettingsPanel - 阅读设置面板
**文件**: `ReaderSettingsPanel.kt` + `panel_reader_settings.xml`

对齐开源阅读的完整设置项：

| 设置类别 | 具体项 |
|---------|-------|
| **翻页模式** | 滚动、点击、仿真 |
| **字体** | 字体大小 (12-32sp)、字体样式 |
| **背景** | 米黄、白色、护眼绿、夜间、自定义 |
| **行距** | 行间距 (0-20dp) |
| **段落** | 段间距、首行缩进 |
| **亮度** | 系统亮度、护眼模式 |
| **其他** | 自动翻页、朗读、替换净化 |

### 8. CopilotDialog - AI 对话界面
**文件**: `CopilotDialog.kt` + `dialog_copilot.xml`
```
┌─────────────────────────────────────────────────────────┐
│  ←  Copilot                    📜 🆕 ⚙️              │
├─────────────────────────────────────────────────────────┤
│                                                         │
│  [User] 你好，帮我解释这段内容                            │
│                                                         │
│  [Assistant] 这段内容讲述的是...                          │
│                                                         │
├─────────────────────────────────────────────────────────┤
│  ▼ Claude 3.5 Sonnet    │  [输入框...]  │  ➤  │       │
└─────────────────────────────────────────────────────────┘

设置页面包含:
├── 记忆管理
├── Skills 管理
└── 用量统计
```

## 文件结构

```
androidApp/src/main/kotlin/com/yuyutian/bookreader/
├── ui/
│   ├── ReaderActivity.kt              # 主阅读器 Activity
│   ├── reader/
│   │   ├── ReaderCore.kt              # 核心阅读逻辑
│   │   ├── ReaderGestureHandler.kt    # 手势处理
│   │   ├── PageFlipAnimator.kt        # 翻页动画
│   │   └── ReaderConfigExt.kt         # 配置管理扩展
│   ├── reader/widget/
│   │   ├── TopToolbar.kt             # 顶部工具栏
│   │   ├── ChapterInfoBar.kt         # 章节信息栏
│   │   ├── BottomNavigation.kt       # 底部导航
│   │   ├── SimulationPageView.kt     # 仿真翻页视图
│   │   └── ReaderSettingsView.kt     # 阅读设置视图
│   ├── reader/dialog/
│   │   ├── DirectoryDialog.kt         # 目录对话框
│   │   ├── SearchDialog.kt           # 搜索对话框
│   │   ├── ReaderSettingsDialog.kt    # 设置对话框
│   │   └── CopilotDialog.kt          # Copilot 对话框
│   └── reader/adapter/
│       ├── ChapterAdapter.kt         # 章节列表适配器
│       ├── BookmarkAdapter.kt         # 书签适配器
│       └── CopilotMessageAdapter.kt   # AI 消息适配器
└── util/
    └── AiService.kt                  # AI 服务集成
```

## 布局文件

```
res/layout/
├── activity_reader_new.xml            # 新主布局
├── reader/
│   ├── top_toolbar.xml
│   ├── chapter_info_bar.xml
│   ├── bottom_navigation.xml
│   ├── page_simulation.xml
│   └── reader_settings_panel.xml
└── dialog/
    ├── dialog_directory.xml
    ├── dialog_search.xml
    ├── dialog_copilot.xml
    └── dialog_copilot_settings.xml
```

## 数据流

```
User Action
    ↓
ReaderActivity
    ↓
┌─────────────────────────────────────────────┐
│              FragmentController              │
├─────────────────────────────────────────────┤
│  showTopToolbar() → TopToolbar             │
│  showChapterInfo() → ChapterInfoBar        │
│  showBottomNav() → BottomNavigation         │
│  showDirectory() → DirectoryDialog          │
│  showSearch() → SearchDialog                │
│  showSettings() → ReaderSettingsDialog      │
│  showCopilot() → CopilotDialog              │
└─────────────────────────────────────────────┘
    ↓
ReaderCore (共享数据)
    ↓
DaoFactory → BookDao / ChapterDao
```

## AI 集成

### AiService.kt
```kotlin
class AiService {
    // API 配置
    var apiKey: String
    var baseUrl: String
    var model: String

    // 对话方法
    suspend fun chat(messages: List<ChatMessage>): Result<String>
    suspend fun chatWithContext(bookContent: String, userQuery: String): Result<String>
}
```

### ChatMessage 数据类
```kotlin
data class ChatMessage(
    val role: String,  // "user" | "assistant" | "system"
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)
```

## 实现顺序

1. **Phase 1**: 创建新的 `activity_reader_new.xml` 布局
2. **Phase 2**: 实现 `TopToolbar` 和 `ChapterInfoBar`
3. **Phase 3**: 实现 `BottomNavigation` + 各对话框基类
4. **Phase 4**: 实现 `DirectoryDialog` 和 `BookmarkAdapter`
5. **Phase 5**: 实现 `SearchDialog`
6. **Phase 6**: 实现 `ReaderSettingsDialog` (完整对齐 Legado 设置项)
7. **Phase 7**: 实现 `CopilotDialog` + `AiService`
8. **Phase 8**: 集成到 `ReaderActivity` 并测试

## 关键实现要点

### 1. 工具栏显示/隐藏
- 点击内容区域中央切换显示
- 双击也可以切换
- 显示时自动隐藏键盘

### 2. 翻页模式（保持现有逻辑）
- 滚动: 自然滚动阅读
- 点击: 左1/3=上一页，中1/3=设置，右1/3=下一页
- 仿真: 点击翻页 + 滑动翻页动画

### 3. 设置同步
- 所有设置实时保存到 `ReaderConfigManager`
- 下次打开自动应用

### 4. Copilot 会话
- 会话历史存储到本地数据库
- 支持多会话管理
- 上下文自动携带当前阅读内容

## 依赖项

```kotlin
// 已有的依赖
implementation("androidx.room:room-runtime:2.6.1")
implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.0")
implementation("com.google.android.material:material:1.11.0")

// 新增：网络请求 (用于 AI API)
implementation("com.squareup.okhttp3:okhttp:4.12.0")

// 新增：JSON 解析 (用于 AI 响应)
implementation("com.google.code.gson:gson:2.10.1")
```

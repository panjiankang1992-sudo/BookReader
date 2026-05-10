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
│   ├── reader/adapter/
│   │   ├── ChapterAdapter.kt         # 章节列表适配器
│   │   ├── BookmarkAdapter.kt         # 书签适配器
│   │   └── CopilotMessageAdapter.kt   # AI 消息适配器
│   └── copilot/
│       ├── CopilotAgent.kt            # AI Agent 主控
│       ├── ToolRegistry.kt             # 工具注册中心
│       ├── SkillManager.kt            # 技能管理器
│       ├── MemoryManager.kt           # 记忆管理器
│       ├── tools/
│       │   ├── FileTool.kt           # 文件工具
│       │   ├── WebTool.kt            # 网页工具
│       │   └── BookContextTool.kt    # 书籍上下文工具
│       └── mcp/
│           └── McpClientWrapper.kt    # MCP 客户端封装
└── util/
    ├── AiService.kt                  # AI 服务集成
    └── CopilotPreferences.kt          # Copilot 配置存储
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
    ├── dialog_copilot_settings.xml
    └── dialog_copilot_history.xml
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

## AI 集成 (Copilot)

### 技术选型

使用 **MCP Kotlin SDK** (官方维护的 Kotlin Multiplatform SDK) 实现 Copilot Agent。

- **MCP Kotlin SDK**: https://github.com/modelcontextprotocol/kotlin-sdk
- **版本**: v0.12.0+
- **平台**: JVM (Android), Native, JS, Wasm

### Copilot 架构

```
┌─────────────────────────────────────────────────────────┐
│                    CopilotDialog                         │
├─────────────────────────────────────────────────────────┤
│  ┌─────────────────────────────────────────────────┐   │
│  │            AI Agent (MCP Client)                │   │
│  │  ┌─────────────┐  ┌─────────────┐  ┌─────────┐  │   │
│  │  │   Skills    │  │    Tools    │  │ Memory  │  │   │
│  │  │   Manager   │  │   Registry  │  │ Manager │  │   │
│  │  └─────────────┘  └─────────────┘  └─────────┘  │   │
│  └─────────────────────────────────────────────────┘   │
│                          ↓                              │
│  ┌─────────────────────────────────────────────────┐   │
│  │            MCP Server (Local/Remote)             │   │
│  │  ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌──────┐ │   │
│  │  │  File   │ │  Web    │ │  Book   │ │更多..│ │   │
│  │  │  Tool   │ │ Search  │ │ Context │ │      │ │   │
│  │  └─────────┘ └─────────┘ └─────────┘ └──────┘ │   │
│  └─────────────────────────────────────────────────┘   │
│                          ↓                              │
│              Claude API / OpenAI API                     │
└─────────────────────────────────────────────────────────┘
```

### 核心组件

#### 1. CopilotAgent.kt - AI Agent 主控
```kotlin
class CopilotAgent(
    private val apiKey: String,
    private val baseUrl: String,
    private val model: String
) {
    private val mcpClient: McpClient
    private val skillManager: SkillManager
    private val toolRegistry: ToolRegistry
    private val memoryManager: MemoryManager

    // 发送消息并获取 AI 回复
    suspend fun chat(message: String): Flow<ChatMessage>

    // 执行技能
    suspend fun executeSkill(skillId: String, context: Map<String, Any>): Result<Any>

    // 注册工具
    fun registerTool(tool: CopilotTool)

    // 管理会话历史
    fun getSessionHistory(): List<ChatMessage>
    fun clearHistory()
}
```

#### 2. ToolRegistry.kt - 工具注册中心
```kotlin
interface CopilotTool {
    val name: String
    val description: String
    val inputSchema: Map<String, Any>

    suspend fun execute(input: Map<String, Any>): ToolResult
}

// 内置工具
class FileEditTool : CopilotTool { ... }
class WebSearchTool : CopilotTool { ... }
class BookContextTool : CopilotTool { ... }
class RegexExtractTool : CopilotTool { ... }
```

#### 3. SkillManager.kt - 技能管理器
```kotlin
data class Skill(
    val id: String,
    val name: String,
    val description: String,
    val prompt: String,        // 系统提示词
    val tools: List<String>,    // 允许使用的工具
    val icon: String
)

class SkillManager {
    fun getAllSkills(): List<Skill>
    fun getSkill(id: String): Skill?
    fun activateSkill(skillId: String)
    fun deactivateSkill()
}
```

#### 4. MemoryManager.kt - 记忆管理
```kotlin
class MemoryManager {
    // 短期记忆 (会话内)
    var shortTermMemory: List<MemoryItem>

    // 长期记忆 (持久化)
    fun saveToLongTerm(key: String, value: String)
    fun loadFromLongTerm(key: String): String?
    fun clearShortTerm()
}
```

### 内置工具

| 工具名称 | 功能 | 输入参数 |
|---------|------|---------|
| `file_read` | 读取文件内容 | `path: string` |
| `file_write` | 写入文件内容 | `path: string, content: string` |
| `file_edit` | 编辑文件（正则替换）| `path: string, pattern: string, replacement: string` |
| `web_search` | 搜索网页 | `query: string, limit?: number` |
| `web_fetch` | 获取网页内容 | `url: string` |
| `book_context` | 获取当前阅读上下文 | `type: "current_chapter" \| "book_info" \| "all_chapters"` |
| `regex_extract` | 正则提取文本 | `text: string, pattern: string` |

### 内置技能 (Skills)

| 技能 ID | 名称 | 描述 | 工具权限 |
|--------|------|------|---------|
| `book_reader` | 阅读助手 | 辅助阅读，提供解释、总结 | file_read, book_context |
| `text_editor` | 文本编辑 | 帮助修改和编辑文本内容 | file_read, file_write, file_edit |
| `researcher` | 研究助手 | 搜索和整理信息 | web_search, web_fetch, regex_extract |
| `translator` | 翻译助手 | 翻译文本内容 | 无特殊工具 |
| `summarizer` | 总结助手 | 总结长文本内容 | regex_extract |

### CopilotDialog.kt 布局

```
┌─────────────────────────────────────────────────────────┐
│  ←  Copilot                    📜 🆕 ⚙️              │
├─────────────────────────────────────────────────────────┤
│                                                         │
│  ┌─────────────────────────────────────────────────┐   │
│  │ [User] 帮我解释这段内容                          │   │
│  └─────────────────────────────────────────────────┘   │
│                                                         │
│  ┌─────────────────────────────────────────────────┐   │
│  │ [Assistant] 这段内容主要讲述了...                  │   │
│  │                                                 │   │
│  │ ┌─────────────────────────────────────────────┐ │   │
│  │ │ [Tool: web_search] 查询结果...              │ │   │
│  │ └─────────────────────────────────────────────┘ │   │
│  └─────────────────────────────────────────────────┘   │
│                                                         │
├─────────────────────────────────────────────────────────┤
│  ▼ Claude 3.5 Sonnet  │  [输入框...]      │  ➤  │       │
└─────────────────────────────────────────────────────────┘
```

### 设置页面

```
┌─────────────────────────────────────────────────────────┐
│  ←  Copilot 设置                    保存                 │
├─────────────────────────────────────────────────────────┤
│                                                         │
│  API 配置                                               │
│  ├─ API Key: [************************] [显示]           │
│  ├─ Base URL: [https://api.anthropic.com     ]         │
│  └─ 模型: [▼ Claude 3.5 Sonnet          ]              │
│                                                         │
│  记忆管理                                               │
│  ├─ 短期记忆: 5 条                                      │
│  ├─ 长期记忆: 12 条                                     │
│  └─ [清除短期记忆] [清除全部记忆]                        │
│                                                         │
│  Skills 管理                                            │
│  ├─ ☑ 阅读助手                                          │
│  ├─ ☑ 文本编辑                                          │
│  ├─ ☑ 研究助手                                          │
│  └─ [+ 添加自定义技能]                                   │
│                                                         │
│  用量统计                                               │
│  ├─ 今日请求: 45 次                                     │
│  ├─ 今日 Token: 12,345                                 │
│  └─ 本月消费: $0.23                                    │
│                                                         │
└─────────────────────────────────────────────────────────┘
```

### 数据模型

```kotlin
// 对话消息
data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val role: MessageRole,  // user, assistant, system, tool
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val toolCalls: List<ToolCall>? = null,
    val toolResults: List<ToolResult>? = null
)

enum class MessageRole { USER, ASSISTANT, SYSTEM, TOOL }

// 工具调用
data class ToolCall(
    val id: String,
    val name: String,
    val input: Map<String, Any>
)

data class ToolResult(
    val callId: String,
    val content: String,
    val isError: Boolean = false
)

// 会话
data class CopilotSession(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val messages: List<ChatMessage> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val activeSkillId: String? = null
)
```

### 依赖项

```kotlin
// MCP Kotlin SDK
implementation("io.modelcontextprotocol:kotlin-sdk:0.12.0")

// Ktor (MCP 网络层)
implementation("io.ktor:ktor-client-cio:2.3.8")

// OkHttp (备用网络层)
implementation("com.squareup.okhttp3:okhttp:4.12.0")

// Gson
implementation("com.google.code.gson:gson:2.10.1")
```

## 实现顺序

1. **Phase 1**: 创建新的 `activity_reader_new.xml` 布局
2. **Phase 2**: 实现 `TopToolbar` 和 `ChapterInfoBar`
3. **Phase 3**: 实现 `BottomNavigation` + 各对话框基类
4. **Phase 4**: 实现 `DirectoryDialog` 和 `BookmarkAdapter`
5. **Phase 5**: 实现 `SearchDialog`
6. **Phase 6**: 实现 `ReaderSettingsDialog` (完整对齐 Legado 设置项)
7. **Phase 7**: 实现 `CopilotAgent` + 工具系统
   - CopilotAgent 主控
   - ToolRegistry 工具注册
   - 内置工具实现
8. **Phase 8**: 实现 `SkillManager` 技能系统
9. **Phase 9**: 实现 `MemoryManager` 记忆管理
10. **Phase 10**: 实现 `CopilotDialog` UI + 设置页面
11. **Phase 11**: 集成到 `ReaderActivity` 并测试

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

// MCP Kotlin SDK (官方 AI Agent 协议)
implementation("io.modelcontextprotocol:kotlin-sdk:0.12.0")

// Ktor (MCP 网络层)
implementation("io.ktor:ktor-client-cio:2.3.8")

// 网络请求 (备用)
implementation("com.squareup.okhttp3:okhttp:4.12.0")

// JSON 解析
implementation("com.google.code.gson:gson:2.10.1")
```

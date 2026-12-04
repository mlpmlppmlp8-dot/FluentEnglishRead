# LexiPulse

**全网实时英文阅读 · 四色荧光高亮 · 网易有道免费词典 · DeepSeek AI 教练 · 系统级划词查词**

[![Platform](https://img.shields.io/badge/Platform-Android%20(API%2024%2B)-22D3EE?style=flat-square&logo=android&logoColor=white)](https://developer.android.com)
[![Language](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-FBBF24?style=flat-square&logo=kotlin&logoColor=black)](https://kotlinlang.org)
[![Design](https://img.shields.io/badge/UI-Material%203%20Obsidian-A3E635?style=flat-square)](https://m3.material.io)
[![AI](https://img.shields.io/badge/AI-DeepSeek%20Chat-FB7185?style=flat-square)](https://platform.deepseek.com)

**LexiPulse** 是一款采用暗夜霓虹编辑风（Midnight Obsidian Editorial）打造的现代化 Android 英语沉浸式学习应用。它将全网真实英文学习资源、多色荧光笔高亮笔记、网易有道免费词典/美英发音、DeepSeek AI 深度语法精析与场景口语陪练，以及 Android 系统级跨应用划词查词融为一体，让每日阅读与背词变得炫酷、顺滑且充满成就感。

---

## 界面预览 (UI Preview)

| 发现阅读 · 全网实时资源 | 荧光高亮 · 点词有道查词 | DeepSeek AI 场景口语教练 | 极速闯关 · 3D 记忆闪卡 |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/discover.jpg" width="210" alt="发现阅读界面预览" /> | <img src="docs/screenshots/reader.jpg" width="210" alt="多色荧光高亮与查词界面预览" /> | <img src="docs/screenshots/coach.jpg" width="210" alt="DeepSeek AI 教练界面预览" /> | <img src="docs/screenshots/vault.jpg" width="210" alt="词汇闯关与闪卡界面预览" /> |

> *注：以上为界面设计预览图，对应应用中的四个核心页面（发现阅读、沉浸高亮阅读器、DeepSeek AI 教练、词库与闯关竞技场）。*

---

## 核心特性

### 1. 全网实时英文资源发现与网页导入
- **四大免费在线内容源聚合**：实时抓取并支持关键词检索：
  - **外刊科技**：Spaceflight News API 实时英文新闻与封面图
  - **维基百科**：Wikipedia EN 全文检索与随机精选长文提取
  - **英文名著**：Project Gutenberg（Gutendex）经典英文文学节选
  - **极客热议**：Hacker News 首页英文热门技术文章
- **任意网页与文本导入**：支持直接粘贴任意公网 `HTTP/HTTPS` 英文文章链接自动提取干净正文，或直接粘贴演讲稿/真题文本进入阅读器。

### 2. 沉浸式阅读器与四色荧光高亮
- **双主题与字号调节**：支持暗夜霓虹模式与护眼暖纸模式（Daylight Paper）一键切换，搭配 `Newsreader` 衬线阅读字体与 `A- / A+` 实时字号调节。
- **点词秒查模式**：轻点文中任意英文单词，立即弹出玻璃拟态词典卡片，展示有道释义、IPA 音标、美/英真人发音、权威英英例句，支持一键加入生词本或直接高亮。
- **四色荧光笔高亮模式**：提供 **暖金 (`AMBER`)、电青 (`CYAN`)、荧光绿 (`LIME`)、霓虹粉 (`CORAL`)** 四色高亮笔，点击句子即可持久高亮并保存至本地 Room 数据库；再次点击可编辑学习笔记、查看整句翻译或唤起 DeepSeek 拆解长难句。
- **全文语音朗读与 AI 测验**：支持系统 TTS 连续朗读全文，并可由 DeepSeek 根据当前文章即时生成 3 道阅读理解测验题。

### 3. 网易有道 + FreeDict + MyMemory 免费双语翻译
- 并行聚合 **网易有道词典 Suggest API**（中文释义与高频短语联想）、**有道语音接口**（美音 `type=2` / 英音 `type=1`）、**Free Dictionary API**（IPA 音标、英英释义、同义词与例句）及 **MyMemory 免费翻译 API**（英汉互译长句）。
- 无需付费密钥即可开箱即用，支持一键收藏至生词本。

### 4. DeepSeek AI 深度精析与口语陪练
- **多场景角色扮演教练**：内置「咖啡馆闲聊」「外企面试官」「环球旅行家」「雅思口语考官」「句型润色诊所」五大情景，支持多轮对话、快捷英语回复芯片、地道母语润色建议（`Polish`）与每条回复一键跟读朗读。
- **长难句与词汇精析**：在阅读器、翻译页和系统划词弹窗中均可一键调用 `deepseek-chat` 拆解语法结构与地道替换表达。

### 5. Android 系统级跨应用集成
- **系统划词查词 (`PROCESS_TEXT`)**：在 Chrome、新闻客户端、备忘录等任意 Android 应用中选中英文文本，点击系统菜单中的 **「LexiPulse 查词翻译」**，即可在不离开当前应用的情况下弹出半透明秒查浮窗，支持发音、收藏生词本与 DeepSeek 精析。
- **全系统分享直达阅读 (`ACTION_SEND`)**：从任意浏览器或应用分享英文网址或段落至 LexiPulse，自动解析正文并打开高亮阅读器。

### 6. 游戏化词汇巩固与本地持久化
- **极速词汇闯关（Vocab Blitz）**：融合生词本与高频进阶词库，支持连击火焰倍率、听音辨义与 XP 经验奖励。
- **3D 翻转记忆闪卡**：流畅的 `rotationY` 3D 翻卡动画，记录单词掌握等级（新词 → 初记 → 熟悉 → 已掌握）。
- **荧光高亮库**：按高亮颜色筛选全站笔记，点击任意笔记一键跳转回原文章继续精读。

---

## 技术架构与目录结构

- **UI 框架**：Jetpack Compose + Material Design 3（Edge-to-Edge 全面屏适配、支持手机 `NavigationBar` 与平板/折叠屏 `NavigationRail` 自适应布局）
- **状态管理**：MVVM（`LexiViewModel` + `StateFlow` + `collectAsStateWithLifecycle`）
- **本地存储**：Room Database（生词本、高亮笔记、文章缓存）+ DataStore Preferences（XP、连学天数、阅读偏好）
- **网络与图片**：OkHttp + Coil + Android `MediaPlayer` / `TextToSpeech`
- **字体资源**：本地打包 Google Fonts（`Newsreader`、`Plus Jakarta Sans`、`JetBrains Mono`）

```text
app/src/main/java/com/example/
├── MainActivity.kt                  # 主入口、自适应导航与 ACTION_SEND 接收
├── ProcessTextActivity.kt           # Android 系统级 PROCESS_TEXT 浮窗查词
├── audio/
│   └── PronunciationPlayer.kt       # 有道美/英音频流 + Android TTS 朗读管理
├── data/
│   ├── local/
│   │   ├── Entities.kt              # Room 实体：VocabWord / Highlight / SavedArticle
│   │   ├── LexiDao.kt               # 响应式 Flow 查询与增删改 DAO
│   │   ├── LexiDatabase.kt          # Room 数据库单例
│   │   └── UserPrefsStore.kt        # DataStore 进度、连击与阅读设置存储
│   ├── remote/
│   │   ├── NetworkModule.kt         # OkHttp 客户端与公网 URL 安全校验
│   │   ├── WebResourceService.kt    # 全网四源文章抓取与网页正文提取
│   │   ├── TranslationService.kt    # 网易有道 + FreeDict + MyMemory 并行聚合
│   │   └── DeepSeekService.kt       # DeepSeek Chat Completions 集成
│   └── repository/
│       └── LexiRepository.kt        # 统一数据仓库
└── ui/
    ├── theme/                       # Obsidian Neon 配色、自定义字体与 M3 主题
    ├── viewmodel/
    │   └── LexiViewModel.kt         # 核心状态与业务逻辑管理
    └── screens/
        ├── DiscoverScreen.kt        # 发现阅读与全网搜索
        ├── ReaderScreen.kt          # 多色荧光高亮阅读器与弹窗词典
        ├── TranslateScreen.kt       # 有道全能双语翻译工作台
        ├── AiCoachScreen.kt         # DeepSeek 场景口语教练
        └── VaultScreen.kt           # 极速闯关、3D 闪卡与高亮库
```

---

## 快速开始与密钥配置

### 1. 配置 DeepSeek API Key（可选，用于激活 AI 教练与精析）
应用采用 Secrets Gradle Plugin 管理密钥，**源码与仓库中不包含任何硬编码密钥**。

1. 在 **AI Studio 的 Secrets 面板** 中新增变量：
   ```properties
   DEEPSEEK_API_KEY=你的_DeepSeek_API_Key
   ```
2. 环境变量模板位于根目录 `.env.example`，构建时会自动安全注入至 `BuildConfig.DEEPSEEK_API_KEY`。
3. 未配置 `DEEPSEEK_API_KEY` 时，全网文章搜索、网页导入、四色高亮、网易有道词典与发音、3D 闪卡和词汇闯关仍可完整免费使用。

> **安全提示**：如在原型测试阶段将第三方 API Key 打包进本地 APK，请勿公开分发该 APK 文件；面向生产环境发布时建议改为通过服务端代理转发 DeepSeek 请求。

### 2. 编译与测试
```bash
# 编译 Debug APK
gradle :app:assembleDebug

# 运行本地单元测试与 Robolectric 测试
gradle :app:testDebugUnitTest
```

---

## 权限与安全说明

- **最小权限原则**：仅声明 `android.permission.INTERNET` 与 `android.permission.ACCESS_NETWORK_STATE`，不申请存储、悬浮窗或敏感隐私权限，完全遵循 Google Play 政策规范。
- **网页抓取安全**：导入自定义链接时会严格校验公网 `http/https` 协议并阻止访问本机回环及局域网地址；网页正文自动剥离 `<script>` / `<style>` 后以纯文本安全渲染。

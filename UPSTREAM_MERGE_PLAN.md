# 原版松果（Songguo-SONG）v1.0.30–v1.0.47 融入 Moli Music · 合并计划

- 本文基线：`main` @ `fb4784b59967565f56b7007331cd474b0a955c87`（Moli Music 1.2.5，versionCode 34，`com.songguomusic.app`）。
- 对比区间：Moli 的原版基线 v1.0.29（`ac051fc`）→ 原版 v1.0.47（`ff36edc`，2026-12-23）。
- 原则：以 Moli 现有源码为底子逐项移植；不整包替换、不拿原版换名、不覆盖保护项（见第 4 节）。

## 0. 本轮上游核对边界（必须先读）

**本轮未能克隆原版仓库，也未能在本沙箱核对 `ff36edc` / v1.0.47。**

| 要求 | 实际结果 | 证据 |
| --- | --- | --- |
| 克隆到 `/data/workspace/Songguo-SONG-upstream` 并核对 HEAD `ff36edc` | **未完成**。该目录只有受保护的空目录（`.git`/`.agents`/`.aws`/`.codex` 为空），不是 git 仓库（`git rev-parse HEAD` 报 `not a git repository`）。 | 目录 `ls -la` 结果；`git -C ... rev-parse HEAD` 失败 |
| 从外网克隆 | **不可行**：沙箱无外网/无 DNS（`git ls-remote https://github.com/SongTuT666/Songguo-SONG` → `Could not resolve host: github.com`）。 | 命令输出 |
| 逐文件比对 `ac051fc..ff36edc` 全部 diff | **未完成**。本计划中“上游版本”一列来自任务给定信息 + 原版仓库公开 Release 说明摘要（README 与 v1.0.37–v1.0.46 的 release 文本），没有拿到源码 diff。 | 见第 5 节来源 |

因此：

1. 下表中标注 **“待核对”** 的版本/细节，必须等上游源码可用后用 `git diff ac051fc..ff36edc` 逐项复核；本轮不把猜测写成事实。
2. v1.0.30–v1.0.35、v1.0.41、v1.0.45、v1.0.47 没有拿到公开说明，相关条目统一标高置信度待核对。
3. Moli 现状一列**是本仓库源码实测**（grep/读码），不是推测。
4. 本轮实际移植的 6 个功能都是低冲突、用户可见、可离线索编译与单测覆盖的；详见 `docs/round1-upstream/README.md`。

## 1. 总览表

状态取值：**已有** / **缺失** / **部分** / **冲突** / **不适用**；难度：低 / 中 / 高 / 很高；轮次为本计划建议。

| # | 功能项 | 上游版本（来源） | Moli 现状 | 判断依据（Moli 源码） | 难度 | 建议轮次 |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | 跨音源换源 / 跨源兜底与玻璃换源面板 | v1.0.46 README（`smart cross-source fallback & glass switcher sheet`）；更早版本待核对 | 缺失 | `RemoteMusicRepository` 只有**同音源内**音质候选/降级（`playbackQualityFallbackChain`、`resolvePrivatePlaybackFallback`），没有播放失败后换到另一音源再解析的逻辑，也没有换源面板 | 高 | 第 4 轮 |
| 2 | 继续上次播放（应用级） | 既有能力；v1.0.38 修复“打断续播”等 | 已有 | `PlaybackSessionRepository`（`session_songs`/`session_stable_keys`/`session_startup_song_v1`）、`PlayerController.restoreSession()` 启动只 prepare 不播放 | — | 已具备 |
| 3 | 继续上次播放（歌单内，记住每个歌单上次曲目/进度） | v1.0.38–v1.0.44 区间（歌单搜索定位当前歌曲等），具体版本待核对 | **本轮新增（已做）** | 新增 `PlaylistResume`、`PlaylistResumeSupport`，本地/平台（QQ/酷狗/汽水等）/网易云歌单共用 `PlaylistDetailChrome`；Navidrome/Emby 歌单走 `PlatformPlaylistViewModel`（WebDAV 无歌单），key 为 `"<SOURCE>:<playlistId>"` | 中 | 第 1 轮 ✅ |
| 4 | 启动自动播放（默认关） | 未取得明确版本（待核对） | **本轮新增（已做）** | `SettingsRepository.startupAutoplay`（默认关）、`shouldAutoplayRestoredSession()`、`PlayerController.restoreSession()` 本地/在线两路 | 低 | 第 1 轮 ✅ |
| 5 | 边听边存离线缓存 / 离线曲库 | v1.0.38（混音缓存）、README 离线相关（待核对） | 部分 | `NeighborAudioCache` + Media3 `SimpleCache` 已有边播边缓，缓存容量/图片缓存设置已生效（第 25 轮）；**没有**用户主动“离线下载整曲/离线歌单管理/离线播放列表” | 高 | 第 5 轮 |
| 6 | 智能/AI 混音（自动对拍、变速过渡、端侧分轨模型） | v1.0.37–v1.0.40（对拍、过渡、混音缓存修复）、README（需端侧分轨模型） | 缺失 | 仅 `TRACK_FADE_MS` 淡入淡出；无节拍分析、变速过渡、混音缓存 | 很高 | 第 6 轮（需上游源码 + 模型体积评估） |
| 7 | 120Hz 跨应用悬浮歌词（珠光工具栏/锁定/应用内隐藏/游戏避让） | README（v1.0.4x） | 缺失 | 仅有应用内歌词；无 `SYSTEM_ALERT_WINDOW` 悬浮窗、无悬浮歌词服务 | 高 | 第 4 轮 |
| 8 | AMLL 逐字 / 振假名 / 音译 / 分段校时 / TTML-LRC 导入导出 | README、v1.0.44（AMLL 词库、多源择优、声学校时、普通话逐字对齐、模型下载） | 部分 | 已有自有逐字链路：`WordTimedLyricsParser`（YRC/KRC 等）+ `EstimatedLyricWordTimings` 估时（`LyricWord`、`wordTimingsEstimated`）；**没有** AMLL 词库、日语振假名、离线音译、分段校时、TTML/LRC 导入导出、模型下载管理 | 高 | 第 3 轮（先做导入导出/音译，再做词库与校时） |
| 9 | 歌词海报（三风格） | 上游 release 说明（具体版本待核对） | 缺失 | 没有歌词海报导出/分享入口 | 中 | 第 2 轮 |
| 10 | 相纸歌片 / CD 唱片双样式 | v1.0.44（相纸歌片：3:4 压印、反光取色、单击抽看、双击收藏、热评切换、四步引导、可切回 CD） | 缺失 | Moli 有每日推荐 CD 唱片架（`DailyCdShelfScene`/`DailyCoverShelf`/`DailyShelfControls`），没有相纸歌片样式与抽看/收藏 | 中高 | 第 3 轮 |
| 11 | 原生液态玻璃桌面小组件（2×2/4×1/4×2、时光藏馆、发现音乐；设置内选尺寸/预览） | v1.0.42 | 缺失 | 无 `AppWidget`/Glance 依赖、无 widget 代码 | 高 | 第 4 轮 |
| 12 | 流体云 / SuperLyric 4.0 / 歌词胶囊 | v1.0.42（逐字协议、ColorOS/HyperOS 载荷清洗、胶囊修复） | 缺失 | 无 SuperLyric/流体云/独立胶囊代码 | 高 | 第 4 轮 |
| 13 | 自定义图标（需改成 Moli 版，不能用松鼠） | 上游有自定义图标；具体版本待核对 | 缺失 | 只有 `@mipmap/ic_launcher` 单一入口；无 `activity-alias` 切换、无图标选择设置 | 低中 | 第 2 轮（图标素材必须做成 Moli 版） |
| 14 | 设置分层（分类 + 小节 + 搜索/更新说明） | v1.0.42/44 期间设置重构（待核对） | 部分 | 已有 7 个 `SettingsCategory` + `sectionKeys` 小节与 25 轮缓存/日志设置；本轮再补“更新说明”小节 | 低 | 第 2 轮 |
| 15 | 搜索页内自由切源（不打断播放、不改浏览音源） | v1.0.44 | **本轮新增（已做）** | `SearchSourceScope.overrideSource`、`SearchViewModel.temporarySourceOverride`、搜索框 `SearchSourceSelector`；`browsingSelection.drop(1)` 清临时源 | 中 | 第 1 轮 ✅ |
| 16 | 高精 Float32 / 10 段 PEQ / 响度均衡 / USB DAC 独占 / AutoEQ / 真实信号链 | README（v1.0.4x）、v1.0.37（恢复硬件直通） | 部分 | 已有 `enableFloatOutput`、`DefaultAudioTrackBufferSizeProvider`、`AudioTrackAudioOutputProvider`；**没有** PEQ、响度均衡、AutoEQ、USB DAC 独占申请、信号链设置页 | 高 | 第 3 轮（先 PEQ 状态层 + 纯函数单测；USB DAC 需真机与 `UsbManager`） |
| 17 | 波点源 | 任务列出；尚未在原版公开说明中定位 | 未确认 / 缺失 | Moli 源码无“波点”相关；可能指某个音源/视觉装饰，需上游源码确认 | 待定 | 第 2 轮核对后再定 |
| 18 | 汽水 / QQ / 酷狗 / 网易云账号与播放改进 | v1.0.38–v1.0.40（QQ VIP、QQ 后台连播、网易云我喜欢封面、每日推荐多音源 CD 等） | 部分 | 已有 `NeteaseAccountRepository`、`QishuiPassportWebRuntime`、`KugouCookies`、`QqQrcDecoder`、各平台歌单页/登录页；细节修复逐条见第 3 节 | 中 | 第 3 轮 |
| 19 | 性能与 bug 修复（含本轮同类修复） | v1.0.38–v1.0.44 各版本 | 部分 | 见第 3 节“本轮修/未修清单” | 中 | 第 1 轮部分 ✅ + 持续 |
| 20 | 封面高清原图预览 + 全入口保存封面 | v1.0.43 | 部分 → **本轮补齐歌曲/搜索行** | 已有歌单/专辑封面保存（`CoverImageSaver`、`rememberCoverSaveController`、长按封面确认）；本轮加 `CoverSaveCategory.SONG`、歌曲菜单“保存封面原图”（歌单/专辑/歌手/日推/唱片架/音乐库/搜索/播放页共用 `CatalogSongMenuItems`） | 低 | 第 1 轮 ✅ |
| 21 | 聆听墙每日封面取当日播放次数最多的歌曲 | v1.0.39 | 缺失（行为不同） | `MusicArchiveDao.calendarCovers` 用 `MAX(e.recordedOrder)`（当天最新），`dayTracks` 的 `calendarCoverRank` 也按 `calendarCoverOrder`（最新）排 | 中 | 第 2 轮（需 Room/KSP 重生成 + SQLite 测试） |
| 22 | 网易云“我喜欢的音乐”封面用首曲干净原图 | v1.0.43 | 待核对 | 未读码确认 Moli 是否有白心拼图 | 低 | 第 2 轮 |
| 23 | 中文歌词强制均分断词修复 | v1.0.44 | 待核对 | Moli `EstimatedLyricWordTimings` 按字符/词权重均分（估计值，`wordTimingsEstimated=true`），是否符合上游修复语义需对照源码 | 中 | 第 3 轮（随逐字升级一起） |
| 24 | 播放页歌词设置返回 IME 自动弹出 | v1.0.44 | 不适用 / 待核对 | Moli `LyricsSettingsCard`/`NowPlayingScreen` 未见歌词设置内文本输入 | 低 | 第 2 轮复核 |
| 25 | 截屏/浮窗歌词掉帧、AI 舞台首帧跳闪、普通页切歌进沉浸页 AI 舞台卡住 | v1.0.40 / v1.0.43 / v1.0.44 | 不适用 | Moli 无 AI 舞台、无悬浮/浮窗歌词 | — | — |
| 26 | 多音源每日推荐 CD | v1.0.38 | 部分 | Moli 已有每日推荐页与 CD 唱片架（`DailyRecommendationScreen`/`DailyCdShelfScene`）；是否已支持多音源需逐条核对 | 中 | 第 3 轮 |
| 27 | 推荐歌单页、网易云与酷狗歌单搜索 | v1.0.38 | 部分 | 已有网易云/酷狗/QQ 平台歌单与搜索相关仓库；推荐歌单页需上游对照 | 中 | 第 3 轮 |
| 28 | 歌单搜索一键定位当前歌曲、播放全部后留歌单页 | v1.0.38 | **本轮新增（已做）** / 已有 | 歌单内搜索 + 定位高亮已在第 1 轮；Moli `playAll` 不跳离歌单页 | 低 | 第 1 轮 ✅ |
| 29 | 搜索卡片账号彩环、评论区玻璃卡片 | v1.0.39 | 待核对 | Moli 有 `AccountButtonHalo`、`NeteaseCommentsSheet`（玻璃样式需视觉核对） | 中 | 第 2 轮视觉核对 |
| 30 | 无损瘦身（约 9.9MB） | v1.0.44 | 部分 | Moli 已有 optimized/资源收缩/Baseline Profile 体系；进一步瘦身需逐项比对 R8 规则与资源 | 中 | 第 5 轮 |

## 2. 逐项说明（要点）

### 2.1 播放会话与歌单（第 1 轮已做）

- **歌单继续上次播放**：`PlaybackSessionRepository.recordSessionUnlocked()` 每次写会话时顺带更新 `playlist_resumes_v1`（最多 80 条，按 `playlistKey` 去重、按 `playedAt` 倒序）；`playlistKey` 沿用现有会话字段（本地 `LOCAL:<id>`、平台 `<SOURCE>:<id>`、网易云 `NETEASE:<id>`）。回显用 `stableKey` 而非下标，歌单刷新重排后失配则静默回退（不播错歌）。
  - 服务器源歌单边界：Navidrome/Emby/WebDAV 歌单页走 `PlatformPlaylistScreen` 的同一 `PlatformPlaylistViewModel`（`selectionKey` 形如 `NAVIDROME:<dataSourceId>`，歌单 key 为 `"NAVIDROME:<playlistId>"`），因此**同样支持**；但如果服务器数据源被删除/改名或账号切换导致曲目 `stableKey` 不再匹配，则不显示继续条并回退为普通播放全部。
  - 未做：严格“继续 / 从头”二选按钮（当前：主操作栏=继续上次播放，更多菜单=播放全部/随机播放/继续上次播放）。理由：Moli 操作栏宽度有限，且“播放全部收进菜单”已满足，显式二选可在下一轮做成图标切换。
- **歌单内搜索**：沿用 Moli 已有 `playlistVisibleSongs`（本轮确认覆盖本地/平台/网易云？——本轮只在本地 `PlaylistScreen` 与共用 `PlaylistDetailChrome` 确认；平台/网易云搜索框在 `PlaylistDetailTopBar` 中，随 `PlaylistDetailChrome` 复用）。
- **启动自动播放**：`SettingsRepository.startupAutoplay`（DataStore key `startup_autoplay`，关时删除键；备份映射 `boolean`）。`PlayerController.restoreSession()` 本地/在线两路准备完成后，仅当 `settingEnabled && !userActionHandled && !playbackSuppressed && hasRestoredSong` 才 `play()+startPlaybackService()`。恢复期间用户点过播放/切歌（`StartupPlaybackActions.finish()` 返回 true）或已暂停则不抢播。
- **搜索页内切源**：`SearchSourceScope` 新增 `overrideSource/resolutionKey/searchIdentity`；`SearchViewModel.setSelectedSource()` 在已有浏览源时只写临时 override（`PLUGIN` 被拒绝，走插件专用选择器）；切换浏览源会清掉 override；`searchIdentity` 取代 `browsingSelection` 作为搜索请求与结果归属判断，避免误用旧源结果，也不触碰正在播放的队列。
- **保存全分辨率封面**：`CoverSaveCategory.SONG`（`Pictures/Moli Music/歌曲封面`），`launchCoverSave` 用 app 级 scope，避免菜单关闭取消下载；`CatalogSongMenuItems` 不再对 `!supportsArtistCatalog` 静默 return（查看歌手/专辑按需条件显示），末尾追加“保存封面原图”，覆盖所有复用该菜单的歌曲列表与播放页；搜索行菜单也加入该入口。
- **更新说明**：`ReleaseNotes`（随版本维护的本地文案，无网络）、`ReleaseNotesSection`（设置 → 更新与下载 → 更新说明，复用 `SettingsAppearanceCard` + `UpdateActionButton` 玻璃组件，tag `settings_release_notes_*`）。

### 2.2 歌词（第 3 轮为主）

- Moli 已有逐字链路与估时；第 3 轮建议顺序：① LRC/TTML 导入导出（纯解析/编码，可单测）→ ② 日语振假名/离线音译（需要词典资产）→ ③ AMLL 词库与多源择优 → ④ 分段校时与模型下载管理（体积大，需真机）。
- v1.0.44 的“中文歌词逐字均匀分配”要与 Moli `EstimatedLyricWordTimings` 的权重算法对照后再改，避免看似修好实则退化。

### 2.3 视觉（第 2–4 轮）

- 歌词海报三风格、相纸歌片、自定义图标（Moli 版）属于低耦合 UI 增量，适合第 2 轮；液态玻璃小组件、悬浮歌词、SuperLyric/流体云需要系统权限/新依赖（AppWidget/Glance、Overlay 权限、厂商协议），必须单独一轮并带真机验证。
- 相纸歌片要在 `DailyCdShelfScene` 现有“每日推荐 CD 唱片架”旁做切换，不改动 Christmas 页和横屏彩胶模式（保护项）。

### 2.4 音质与音频（第 3 轮）

- 先做可离线单测的部分：`PlaybackQuality`/PEQ 参数模型（10 段 biquad 系数）、响度均衡增益曲线、AutoEQ 预设解析、信号链描述模型；`PlayerController` 的 `enableFloatOutput` 已有基础，PEQ 需接 `AudioEffect` 或自研 DSP，必须真机验证。
- USB DAC 独占与 Android 14+ 直通需要 `UsbManager` 权限与真机，放第 3 轮后段。

### 2.5 性能与 bug 修复（持续）

见 `docs/round1-upstream/README.md` 的“同类 bug 逐项”表。本轮的修/未修都在那里列出并写明原因。

## 3. 上游版本 → 轮次建议（路线图）

| 轮次 | 建议内容 | 理由 |
| --- | --- | --- |
| 第 1 轮（已完成） | 歌单续播、歌单内搜索、搜索页内切源、启动自动播放（默认关）、保存封面原图、设置内更新说明、IME 收起修复、17 项新单测 | 低冲突、用户可见、纯 Kotlin/Compose 可离线索编译验证 |
| 第 2 轮 | 歌词海报三风格；自定义图标（Moli 版）；设置分层收尾；聆听墙每日封面按播放次数；网易云我爱封面；IME/设置待核对项；波点源核对 | UI 增量、风险低；每日封面需 KSP 重生成，要单独验证 |
| 第 3 轮 | AMLL/TTML-LRC 导入导出与音译；相纸歌片双样式；PEQ/AutoEQ/信号链模型；平台账号与播放改进；多音源日推 | 功能重、需要跨模块测试，但不需要系统级新权限 |
| 第 4 轮 | 跨音源换源；120Hz 悬浮歌词；液态玻璃小组件；SuperLyric/流体云；USB DAC 独占 | 需要新权限/依赖/厂商协议与真机验证，必须排在后面 |
| 第 5 轮 | 边听边存离线缓存（整曲）；无损瘦身 | 涉及存储策略、缓存一致性，需回归缓存设置保护项 |
| 第 6 轮 | 智能/AI 混音（对拍、变速过渡、端侧分轨模型） | 依赖模型资产与版本，需先确认体积和授权 |

## 4. 保护项与本计划的冲突检查

| 保护项 | 本计划是否触碰 | 说明 |
| --- | --- | --- |
| Navidrome/Emby/WebDAV 数据源（同级同 UI、检测连通才保存、ID3 浏览艺人、内嵌歌词优先） | 不触碰 | Navidrome/Emby 歌单续播复用 `PlatformPlaylistViewModel`，不改数据源表单与解析；不改内嵌歌词优先级 |
| 圣诞树 Christmas 页、横屏彩胶模式 | 不触碰 | 本轮未改 `visual/`、彩胶与 Christmas 页面 |
| Moli Music / MOLI 品牌、GPL-3.0 与版权 | 不改品牌 | 新增文案全部 Moli；自定义图标（第 2 轮）明确用 Moli 版，不引入松果名字/松鼠图标 |
| 缓存设置真生效、操作日志（默认关、不记敏感信息） | 不触碰 | 本轮未改缓存与操作日志文件 |
| optimized 正式版形态（非调试、压缩、Baseline Profile、同包名同签名） | 不改构建配置 | 未改 `app/build.gradle.kts`、`proguard-optimized.pro`、`AndroidManifest.xml`、`src/main/profiles` |
| 歌单单张大封面、抽屉不闪退、深浅色无白闪 | 不触碰 | 未改相关组件与动效 |

## 5. 来源与不确定性

- 任务给定：Moli 基线 `fb4784b` / 1.2.5；原版基线 v1.0.29 `ac051fc`；最新 v1.0.47 `ff36edc`（2026-12-23）。
- 原版仓库公开 README 与 v1.0.37–v1.0.46 的 Release 说明摘要（从公开网页检索得到；**不是**源码 diff）。
- **未取得**：`ac051fc..ff36edc` 的实际提交列表与 diff、v1.0.30–v1.0.35 / v1.0.41 / v1.0.45 / v1.0.47 的说明。
- 下一步（第 2 轮前必须先做）：在有网络/可挂载主机上把 SongTuT666/Songguo-SONG 克隆到 `/data/workspace/Songguo-SONG-upstream`，核对 `git rev-parse HEAD == ff36edc` 与 `v1.0.47` tag，然后用 `git log --oneline ac051fc..ff36edc` 和 `git diff --stat` 逐项校验本表版本列，修订“待核对”项后再开工。

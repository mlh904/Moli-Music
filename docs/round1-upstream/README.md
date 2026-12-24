# 第一轮交接：原版松果 v1.0.30–v1.0.47 融入 Moli Music（第一批）

基底 `fb4784b59967565f56b7007331cd474b0a955c87`（Moli Music 1.2.5，versionCode 34，`com.songguomusic.app`）。本轮只做本地提交准备：**没有 push、没有 tag、没有 Release，版本号未改**；主 `.git` 只读，提交以 bundle + 导入脚本交付（见第 9 节）。

完整逐项对照与轮次安排见仓库根 `UPSTREAM_MERGE_PLAN.md`。

## 0. 上游核对结果（未完成，必须如实说明）

| 要求 | 结果 |
| --- | --- |
| 克隆原版到 `/data/workspace/Songguo-SONG-upstream` 并核对 HEAD `ff36edc` / v1.0.47 | **未完成**。该目录只有受保护的空目录（`.git` 等为空），`git rev-parse HEAD` 报 `not a git repository`；沙箱无外网/DNS（`git ls-remote https://github.com/SongTuT666/Songguo-SONG` → `Could not resolve host: github.com`），无法克隆。 |
| 逐文件核对 `ac051fc..ff36edc` | **未完成**，只拿到原版公开 README 与 v1.0.37–v1.0.46 的 Release 说明摘要（非源码 diff），v1.0.30–35/41/45/47 无公开说明。 |

因此 `UPSTREAM_MERGE_PLAN.md` 中上游版本/细节标注了“待核对”；下一轮开始前请先在可联网主机完成克隆与 `git log ac051fc..ff36edc` 校验。

## 1. 本轮实际移植了什么（低冲突、用户可见、真实可用）

### 1.1 歌单内继续上次播放

- 记住每个歌单上次播放到的歌曲与进度：`PlaybackSessionRepository.recordSessionUnlocked()` 在写会话时同步更新 `playlist_resumes_v1`（`PlaylistResume(playlistKey, songStableKey, index, positionMs, playedAt)`，最多 80 条，按 `playlistKey` 去重，按 `playedAt` 倒序；`limit<=0`/空 key/无歌/负值/越界都被安全处理）。
- 回显按 `stableKey` 匹配（`resolvePlaylistResume`），歌单刷新重排或曲目被删时不会续播错歌，而是安静回退到普通播放。
- 操作栏：有续播点时主栏显示“继续上次播放 + 歌名 + 定位”，无续播点时显示歌曲数；**播放全部移入更多菜单**（本地 / 平台 / 网易云三种歌单的 overflow 都补了“播放全部”，有续播点时再加“继续上次播放”）。
- 定位与高亮：点击定位滚动到该行（搜索过滤中会先清空搜索再定位）；`SongRow` / `AccountPlaylistSongRow` 支持 `isResumeTarget`：主色 10% 底、主色歌名、播放角标；testTag `playlist_resume_row` / `playlist_resume_control` / `playlist_resume_play` / `playlist_resume_locate`。
- 服务器源歌单边界：Navidrome/Emby 歌单页走 `PlatformPlaylistScreen` + `PlatformPlaylistViewModel`（WebDAV 协议的 `getPlaylists` 返回空，无歌单），`selectionKey` 与写入的 `playlistKey` 均为 `"<SOURCE>:<playlistId>"`（如 `NAVIDROME:<playlistId>`），因此**同样适用**；但数据源被删除/改名、或账号切换后曲目 `stableKey` 不再匹配时，不显示续播条并回退普通播放，不会错播。
- 未做：严格“继续 / 从头”二选控件（当前是主栏续播 + 菜单播放全部/随机播放/继续上次播放），下一轮可做成图标切换。

### 1.2 歌单内搜索

- Moli 已有 `playlistVisibleSongs` 与 `PlaylistDetailTopBar` 搜索框；本轮确认覆盖本地 `PlaylistScreen` 与平台/网易云共用的 `PlaylistDetailChrome`，并新增 `rememberPlaylistSearchListState`（过滤时列表状态跟随、搜索词变化回顶）、空结果文案“没有找到匹配的歌曲”。

### 1.3 搜索页内直接切换音源（不打断播放、不改浏览音源）

- `SearchSourceScope` 新增 `overrideSource`、`resolutionKey`、`searchIdentity`；`resolveSearchSourceScope(overrideSource=…)` 递归复用 builtin 解析后打标。
- `SearchViewModel` 新增 `temporarySourceOverride`：已有浏览源时 `setSelectedSource()` 只写临时 override（拒绝 `PLUGIN`，插件走原专用选择器）；`browsingSelection.drop(1)` 一变化即清空 override；`searchIdentity` 取代 `browsingSelection` 作为请求/结果归属判断，旧源结果不会混入，也不触碰播放队列。
- 搜索框内 `SearchSourceSelector` 两处 `browsingSourceLocked=false`，菜单过滤掉 `PLUGIN` 并按实际项数给宽度。

### 1.4 启动自动播放（默认关）

- `SettingsRepository.startupAutoplay` / `setStartupAutoplay`（DataStore `startup_autoplay`，关闭时删除键；本地备份映射 `boolean`）；设置 → 播放、缓存与日志新增“启动自动播放”开关（默认关，tag `settings_startup_autoplay`）。
- `PlaybackHelpers.shouldAutoplayRestoredSession(settingEnabled, userActionHandled, playbackSuppressed, hasRestoredSong)` 纯函数；`PlayerController.restoreSession()` 本地与在线两条恢复路径在 `prepare()` 后按此条件 `play()+startPlaybackService()`。恢复期间用户已经点过播放/切歌（`StartupPlaybackActions.finish()` 返回 true）或处于抑制状态时不会抢播。

### 1.5 保存全分辨率封面

- `CoverSaveCategory.SONG("歌曲封面","歌曲")`；`launchCoverSave(...)` 使用 app 级 `CoroutineScope(SupervisorJob()+Dispatchers.Main.immediate)`，避免菜单关闭把下载协程取消掉；`sanitizeCoverFileName` 改为 internal 并有单测。
- `CatalogSongMenuItems` 去掉了 `!supportsArtistCatalog` 直接 return（改为条件显示“查看歌手/查看专辑”），末尾新增“保存封面原图”（icon `UPDATE_DOWNLOAD`，成功提示“封面已保存至 …”，失败提示“封面保存失败，请稍后重试”）。该菜单被歌单/专辑/歌手/日推/唱片架/音乐库/播放页复用；搜索行菜单也加入该入口。
- 保存位置：Android 10+ `Pictures/Moli Music/歌曲封面`（MediaStore），Android 8–9 应用专属外部 Pictures 目录；JPEG 96，`Size.ORIGINAL`、`ArtworkRequest` 取原图。

### 1.6 设置里回看当前版本更新说明

- `ReleaseNotes`（本地文案，无网络，版本与 `1.2.5` 对应；含本版原有内容/本轮新增/问题修复）；`ReleaseNotesSection.kt` 复用 `SettingsAppearanceCard`、`SettingsAppearanceCardHeader`、`UpdateActionButton`、`glassDismissAction`，tag `settings_release_notes_open/dialog/content/close`。
- 设置 → 更新与下载新增小节 `release-notes`（在 `SettingsCategory.UPDATES.sectionKeys` 中）。

### 1.7 同轮修复的同类 bug

见第 3 节。

### 1.8 本轮改动文件

- 新增源码：`data/prefs/PlaylistResume.kt`、`ui/screens/playlist/PlaylistResumeSupport.kt`、`ui/screens/settings/ReleaseNotes.kt`、`ui/screens/settings/ReleaseNotesSection.kt`
- 修改源码（20 个）：`LocalBackupRepository`、`PlaybackSessionRepository`、`PrefsModels`、`SettingsRepository`、`PlaybackHelpers`、`PlayerController`、`AccountPlaylistSongRow`、`SongRow`、`CatalogNavigation`、`NeteasePlaylistScreen`、`PlatformPlaylistScreen`、`PlaylistBatchControls`、`PlaylistDetailChrome`、`PlaylistScreen`、`PlaylistViewModel`、`SearchPolicies`、`SearchScreen`、`SettingsCategories`、`SettingsScreen`、`CoverImageSaver`
- 新增单测（7 个文件 / 17 项）：`PlaylistResumeTest`(4)、`PlaylistResumeSupportTest`(3)、`StartupAutoplayTest`(2)、`StartupAutoplayPreferencesTest`(1)、`SearchSourceOverrideTest`(4)、`ReleaseNotesTest`(1)、`CoverSaveCategoryTest`(2)
- 文档：`UPSTREAM_MERGE_PLAN.md`、`docs/round1-upstream/*`

## 2. 本轮没做什么

- 计划里的其他大项（跨音源换源、离线整曲缓存、AI 混音、悬浮歌词、AMLL、歌词海报、相纸歌片、小组件、SuperLyric/流体云、自定义图标、PEQ/USB DAC/AutoEQ、平台播放改进等）都留到后续轮次，见计划表。
- 没有整包合并、没有改上游品牌/名字、没有换包名。
- 没有改 `app/build.gradle.kts`、ProGuard、Manifest、Baseline Profile 输入、缓存/操作日志/数据源/Christmas/彩胶/渲染动效相关受保护文件（第 6 节核对）。
- 没有做真机/帧率验证，也没有在沙箱构建 APK（第 4 节）。

## 3. 上游已修且 Moli 仍存在的同类 bug：修了 / 没修

| 上游修复（版本） | Moli 情况 | 本轮处理 | 原因 |
| --- | --- | --- | --- |
| v1.0.44 歌单内搜索点歌后 IME 不收起 | **存在**（`PlaylistScreen`/`PlaylistDetailChrome` 行点击未收键盘） | **已修**：歌单行 `onPlay`（含搜索结果行）先 `keyboard?.hide()` + `focusManager.clearFocus(force=true)` | 低风险、1 行改动、与歌单内搜索同一入口 |
| v1.0.39 聆听墙每日封面取当日**播放次数最多**的歌曲 | **行为不同**：Moli `MusicArchiveDao.calendarCovers` 用 `MAX(e.recordedOrder)`（当天最新），`dayTracks` 的 `calendarCoverRank` 也按最新排序 | **未修** | 需要改 Room `@Query` 并由 KSP 重新生成 DAO 实现；本沙箱不能运行 KSP/Room 测试，且没有上游 SQL 可对照，硬改有回归风险。列入第 2 轮 |
| v1.0.44 中文歌词强制均分断词 | **待核对**：Moli `EstimatedLyricWordTimings` 已按字符/词权重估时（`wordTimingsEstimated=true`） | **未修** | 无法对照上游“修复后”的行为，贸然改可能退化；随第 3 轮逐字升级一起做 |
| v1.0.44 播放页歌词设置返回后 IME 自动弹出 | **未复现**：Moli `LyricsSettingsCard`/`NowPlayingScreen` 未见歌词设置内文本输入 | **未修** | 当前代码结构不适用，需真机复核 |
| v1.0.43 网易云“我喜欢的音乐”白心拼图换首曲原图 | **待核对**（未读码确认） | **未修** | 需上游实现对照，第 2 轮核对 |
| v1.0.44 CD 返回唱片架空白 | 未复现/未核对 | **未修** | 需真机与上游对照，第 2 轮 |
| v1.0.38 播放中断/打断续播、v1.0.40 QQ 后台连播、v1.0.43 AI 舞台首帧、v1.0.44 浮窗歌词掉帧等 | Moli 无相同结构或未复现（AI 舞台/浮窗歌词不存在） | **未修** | 不适用或需真机复现 |
| 本轮新增功能自身可能带来的同类问题（如歌单续播与恢复会话冲突） | — | 已在纯函数层加单测覆盖（limit、负值、非法 JSON、stableKey 失配、用户已操作不抢播） | — |

## 4. 测试与编译（实测）

离线编译工具链（`docs/round1-upstream/offline-check.py`，脚本可复跑；不调用 Gradle，不是 APK 构建）：

- 主 Kotlin 源码 **444** 个文件 + JVM 测试 **65** 个文件，Kotlin 2.4.10 `K2JVMCompiler` + Compose/Serialization 插件，`-jvm-target 17`，**exit 0、0 error**（见 `compile.log`、`compilation.json`）。
- R.java 由 `aapt2` 从真实资源重新生成；`BuildConfig` 与 1.2.5/34 一致；3 个 main Java 源也参与编译；**不使用旧 app Kotlin 类**；本轮没有改 Room DAO，所以未重跑 KSP。
- JUnit（`Round1JUnitRunner`，mockable android.jar + 真实 `org.json`）：**327 项执行，319 通过，7 失败，0 忽略，1 assumption skip**（`WebDavTest` 需要 `WEBDAV_TEST_URL`，未设置）。
- 失败 7 项全部是沙箱禁止创建 Socket 的 `Operation not permitted`：`EmbeddedLyricsTest`×2、`EmbyProtocolTest`×2、`NavidromeLocalHttpTest`×3 —— 与第 25 轮的 3 项同源（环境限制），**不是本轮回归**；未算通过。
- 新功能单测 17 项全部通过（327−310=17）：续播数据模型/去重/上限/坏 JSON、stableKey 解析与失配、启动自动播条件、DataStore 关开真实持久化、搜索源 override 切换与身份、更新说明版本/品牌、封面文件名清洗与歌曲封面目录。

限制：不等同 `./gradlew testOptimizedUnitTest`（AGP/KSP/Compose 编译器和资源链接未完整执行）；没有 instrumentation/真机测试。

## 5. optimized 包（本轮未在沙箱构建）

- 沙箱里 Gradle 无法启动：`./gradlew --offline --no-daemon -q projects` → daemon 启动时 `java.net.SocketException: Operation not permitted`（见 `gradle-startup.log`）。同时任务要求“在终端编 optimized 包（不在沙箱编）”，因此本轮**没有**包大小、SHA-256、包身份/签名/debuggable/Baseline Profile 的实测数据，不抄旧报告数字。
- 现有 `app/build/outputs/apk/optimized/app-optimized.apk` 是 **12/16 的 1.2.5 正式包**（8,813,200 字节，SHA-256 `b20f5736…61c6`），不是本轮产物，不能当作本轮验收（见 `apk-status.json`）。
- 外层终端命令（导入后执行）：

```sh
bash docs/round1-upstream/import-local-commit.sh --prepared
GRADLE_USER_HOME=.codex-work/cache/gradle-user ./gradlew testOptimizedUnitTest compileOptimizedKotlin assembleOptimized --offline --no-daemon
PYTHONDONTWRITEBYTECODE=1 python3 tools/verify_optimized_apk.py --reference-apk /tmp/MoliMusic-v1.2.5.apk
```

构建主机拿到新包后：核对包名 `com.songguomusic.app`、版本 1.2.5 (34)、与 1.2.5 正式包同签名可覆盖、`debuggable=false`、`baseline.prof`/`baselineProfm` 存在、zipalign/v2 签名、实际字节数与 SHA-256 —— 这些本轮都**未验证**。

## 6. 保护项核对

`docs/round1-upstream/check-boundaries.py` 对照 HEAD（`fb4784b`）逐字节校验了 **158** 个受保护文件全部未变（LICENSE/NOTICE/licenses、`app/build.gradle.kts` 等构建文件、`src/main/profiles/`、`ui/motion/`、`visual/`、`components/chrome/`、`screens/christmas/`、`data/sources/`（Navidrome/Emby/WebDAV）、`data/cache/`、缓存与操作日志相关文件），并断言 optimized 块仍为 release 基底、`isDebuggable=false`、Debug 签名、`versionCode 34 / versionName 1.2.5`、`baselineProfiles` 保留。结果在 `boundaries.json`。

本轮新增文案全部是 Moli/MOLI 品牌（如“Moli Music/歌曲封面”），未引入松果名字、松鼠图标；包名未改。

## 7. 未真机验证

- 续播条/定位高亮在真实列表里的间距与滚动定位（特别是过滤搜索后定位）。
- 启动自动播放在真实冷启动、锁屏恢复、Android 12+ 媒体通知下的行为（是否会抢播/与系统恢复冲突）。
- 搜索页切源后结果/分页/播放来源在真实网络下的表现（尤其是网易云/酷狗/QQ/插件之间的热切）。
- 封面原图保存到相册（Android 10+ MediaStore 与 8–9 路径）、提示文案、重复保存同名覆盖。
- 设置更新说明弹窗的玻璃动效/返回手势/深浅色。
- optimized APK 的构建、签名、Baseline Profile、覆盖安装、滑动满帧/系统刷新率。

## 8. 下一轮建议顺序

1. 先在上游源码可用后复核 `UPSTREAM_MERGE_PLAN.md` 的“待核对”版本列（`ac051fc..ff36edc`）。
2. **第 2 轮**：歌词海报三风格；自定义图标（Moli 版）；设置分层收尾；聆听墙每日封面按播放次数（需 KSP/SQLite 测试）；网易云我爱封面；IME/歌词设置复核；波点源核对；补“继续/从头”显式切换。
3. 第 3 轮：AMLL/TTML-LRC 导入导出与音译 → 相纸歌片 → PEQ/AutoEQ/信号链模型 → 平台账号与播放改进 → 多音源日推。
4. 第 4 轮：跨音源换源、120Hz 悬浮歌词、液态玻璃小组件、SuperLyric/流体云、USB DAC。
5. 第 5–6 轮：离线整曲缓存与瘦身；智能/AI 混音。

## 9. 本地提交 / 导入

- 主 `.git` 只读，未 push/tag/Release。本轮单个提交保存在 `.codex-work/round1-local.git`，bundle 为 `.codex-work/round1.bundle`，提交号/树/哈希/路径见 `.codex-work/round1-local-commit.json`。
- 外层可写仓库终端：`bash docs/round1-upstream/import-local-commit.sh --prepared`（要求 HEAD 仍为 `fb4784b`；先 `fetch` bundle，校验父提交与路径，再 `update-ref` 移动 HEAD，不用 reset）。
- 源码已在本轮沙箱工作树中；`.codex-work/` 被 `.gitignore` 忽略，不随提交。

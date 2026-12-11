# 第十四轮必保功能核对

核对日期：2026-12-11（UTC）。本文件记录代码入口、依赖链、资源引用及既有测试的静态核对；没有运行构建、JVM 测试或 Android 设备测试。第十四轮测试与编译执行结果以 [README.md](README.md) 和本轮验证日志为准。引用第十三轮测试，只表示已有覆盖及上轮结果，不表示本轮已运行。

对照基线为 [第十三轮说明](../round13/README.md)：上轮离线 JUnit 124 项通过、0 项产品断言失败、2 项受环境限制；真机切页、玻璃像素及完整抽屉序列均未运行。此限制继续存在，静态核对不能替代在线账号、实际媒体、设备绘制与崩溃回归。

以下路径均相对仓库根；表内“保留”表示生产入口及所述依赖仍在，不等于真机功能已经验收。

| 必保项 | 入口与引用核对 | 既有测试覆盖 | 静态结论及未测限制 |
| --- | --- | --- | --- |
| Navidrome | `data/model/Models.kt` 保留 `NAVIDROME`；`data/sources/MusicSourceProtocol.kt` 的协议注册器注入 `NavidromeProtocol`；`MusicDataSourceRepository.checkAndSave` 先验证连接再保存加密凭据。`NavidromeRepository.kt`、`data/remote/catalog/NavidromeCatalogProvider.kt`、设置中的 `NavidromeBrowserSection` / `NavidromeBrowserViewModel` 均存在；`PlatformAccountRepository` 保留 Navidrome 会话、歌单路由。 | `NavidromeProtocolTest`、`NavidromeRecommendationsTest`、`NavidromeCatalogIdentityTest`、`Round9DataPropertiesTest`、`NavidromeSelectionTest`。 | 保留配置、目录、推荐与播放依赖。服务器连接、真实账号及音频播放未测得；两个 HTTP 测试上轮受 `ServerSocket: Operation not permitted` 限制，本轮结果见主报告。 |
| 网易云 | `RemoteMusicRepository.searchSongs` 保留网易云 API 分支；`NeteaseAccountRepository.kt` 保留会话、歌单、喜欢、每日推荐、私人雷达及 `playbackUrlV1`；`catalog/NeteaseCatalogProvider.kt` 仍在。`MineViewModel` / `HomeAccountsPopup` 保留账号入口。 | `RecommendationNavigationPropertiesTest` 覆盖推荐路由；`Round13PageDataPropertiesTest` / `RecentPlaylistCoverSnapshotTest` 覆盖缓存投影与账号范围；本地音频元数据有 `AudioFileInfoTest` 等。 | 保留。测试没有代替网易云真实登录、推荐响应和播放验证。 |
| QQ | `ExperimentalMusicProviders.search` / `resolve` 保留 QQ 分支，`RemoteMusicRepository` 仍调用它；`PlatformAccountRepository` 保留 QQ 会话、目录、收藏与歌单；`catalog/QqCatalogProvider.kt` 保留曲目引用解析。 | `data/remote/catalog/QqPlaylistPlaybackTest` 覆盖原曲 mid、file mid、时长、补充详情和冲突拒绝；`Round13PageDataPropertiesTest` 覆盖账号 A/B 缓存隔离。 | 保留。真实 QQ Cookie、服务器及播放未验证。 |
| 酷狗 | `ExperimentalMusicProviders` 保留搜索、授权音质及播放解析；`PlatformAccountRepository`、`PlatformQrLoginRepository`、`KugouCookies.kt`、`KugouLyricsProvider.kt`、`KugouCommentsRepository.kt`、`catalog/KugouCatalogProvider.kt` 均仍有生产引用。 | `KugouCookiesTest` 覆盖中文、emoji、转义、扫码资料和 Cookie 编解码；`RecommendationNavigationPropertiesTest` 覆盖推荐路由。 | 保留。真实扫码、Cookie 权限、曲库与播放未验证。 |
| 汽水 | `MineViewModel.qishuiSession`、`HomeAccountsPopup` 的汽水扫码入口、`PlatformAccountRepository` 的会话/红心/歌单与 `QishuiPassportWebRuntime` 注入仍在；`RemoteMusicRepository` 将汽水搜索交给 `ExperimentalMusicProviders.searchQishui`。 | 已有音源 logo/Compose 设备回归包括汽水；没有查到覆盖真实汽水登录、同步与播放的离线端到端测试。 | 保留原有接入范围。基线本已限制汽水站内播放：`ExperimentalMusicProviders.resolve` 返回“未返回可交给本播放器的明文播放地址”，`SearchScreen` 的 `canPlayHere` 排除汽水；首页也提示此音源暂未提供推荐。不可把这些既有限制说成本轮修复或完整播放已通过。 |
| 本地音源 | Manifest 保留 `READ_MEDIA_AUDIO` / 旧版 `READ_EXTERNAL_STORAGE`；`data/local/MediaStoreDataSource.loadSongs` 使用 IO；`MusicRepository` 保留缓存扫描；`ui/screens/library/LibraryScreen.kt`、`LibraryViewModel.kt` 及 `MineScreen` 的 `onOpenLibrary` 路由仍在；`PlayerController.playQueue` 保留本地播放入口。 | `AudioFileInfoTest`、`Round9AudioPropertiesTest`、`Round13PageDataPropertiesTest` 覆盖音频字段及本地歌单投影。 | 保留权限、扫描、列表及播放链。实际权限授予、MediaStore 数据与媒体文件播放未验证。 |
| 主页每日推荐 | `ui/AppRoot.kt` 的根页 0 调用 `HomeScreen`，`onOpenDaily` 通过 `recommendationRoute` 打开 `DailyRecommendationScreen`；`HomeScreen.kt` 保留网易云、QQ、酷狗与 Navidrome 推荐模块。`NeteaseAccountRepository.loadDailySongs`、`PlatformAccountRepository.loadDailySongs`、Navidrome 推荐链仍在。 | `RecommendationNavigationPropertiesTest`、`NavidromeRecommendationsTest`、`Round9DataPropertiesTest`；封面快照有 `RecentPlaylistCoverSnapshotTest`。 | 保留。未验证登录后在线推荐的内容及视觉效果。汽水既有限制见上。 |
| 主页私人雷达 | `HomeScreen.kt` 的“私人雷达”卡片、`NeteaseRecommendationCollection.RADAR`、`NeteaseAccountRepository.loadPrivateRadar` 仍在；`NavidromeRepository` 保留真实服务器范围内的 `__radar__` 列表；`recommendationRoute` 仍区分 Navidrome 雷达与普通推荐页。 | `RecommendationNavigationPropertiesTest.radarAlwaysOpensTheSelectedServersRealPlaylist`、`NavidromeRecommendationsTest.radarKeepsStarredThenFrequentThenDiscoveryAndDeduplicates`。 | 保留卡片、路由、数据加载与去重规则。真实推荐响应未验证。 |
| 音乐库 | `ui/AppRoot.kt` 根页 1 调用 `ui/screens/mine/ModularMineScreen.kt` 内的 `MineScreen`；本地/网易云/平台歌单/设置入口回调均保留。`MineViewModel` 保留各音源会话、缓存目录、页面活跃控制及刷新；`LibraryPlaylistProjection.kt` 保留后台投影。 | `Round13PageDataPropertiesTest` 覆盖大目录后台映射、排序及切号隔离；`Round9DevicePropertiesTest` / `Round12PagerPropertiesTest` 有根页与交互设备入口。 | 保留。真实大库、滚动和页面切换仍需设备验收。 |
| 藏馆 | `ui/AppRoot.kt` 根页 2 保留 `ui/components/chrome/RootArchivePage.kt`，继续调用 `MusicTimeArchiveScreen`；`MusicArchiveViewModel`、`MusicArchiveRepository`、`ArchiveCollectionRepository` 保留按日、按曲、日历、记忆、收藏及回放入口；数据库、模型、codec 仍在。 | `ListeningEventReducerCheckpointTest` 覆盖记录检查点、跨午夜与时长守恒；设备回归包含根页藏馆入口。记录 reducer 测试不能证明所有藏馆 UI 行为。 | 保留。没有把藏馆文档、数据模型或数据库当死代码删除。真实历史数据、日历/曲目/记忆编辑和回放未验证。 |
| 设置：个性化玻璃 | `SettingsCategories.APPEARANCE` 保留 `glass-appearance`；`SettingsScreen` 的 `settings_glass_appearance` 保留 `LIGHT_REFRACTION` 选项，仍写入 `SettingsViewModel.setMaterialMode` / `SettingsRepository`；`PersonalizationGlassAppearance` 和 chrome 材质消费链仍在。 | `PersonalizationGlassAppearanceTest` 覆盖玻璃透明度投影与根底栏深色半透明选中体；`PersonalizationGlassDeviceTest` 覆盖两种主题及正常/高效/缺背景路径。 | 保留第十三轮玻璃行为。设备测试本次未由本核对任务运行；API 26、31–32、33+ 真机像素及原截图对照未完成。 |
| 设置：毛玻璃 | 同一设置入口保留 `BASIC` 选项；`FrostedGlassMaterial.kt`、`DemoLiquidGlass.kt` 的 BASIC 分支及 `SongChromePlaybackMaterial.kt` 的 frosted 分支仍在；保存的材质选择继续持久化。 | `FrostedBackdropPropertiesTest` 覆盖采样几何和目标尺寸；`PersonalizationGlassAppearanceTest` 明确 BASIC 参数不受玻璃投影影响。 | 保留。无法由静态检查保证毛玻璃 GPU 成本、视觉模糊和过渡帧表现；未声称已经去除所有重算。 |
| 抽屉 adaptive-icon 兜底 | `MusicSourceMark.kt` 的本地账号头像仍用 `MusicSourceResourceImage(R.mipmap.ic_launcher, allowAdaptiveIcon = true)`；`MusicSourceArtwork.kt` 区分 vector / adaptive-icon，adaptive 走 Android Drawable 解码，加载失败走不再依赖资源查找的 `GenericMusicSourceIcon`；Manifest 保留 adaptive launcher 资源。 | `MusicSourceArtworkRegressionTest` 覆盖 API 36 崩溃样本、非 vector、缺失/错误资源及所有 logo；`MusicSourceArtworkDeviceTest` 覆盖真实 adaptive 绘制和 Compose；`Round9DevicePropertiesTest.round13CompleteAccountSourceLocalAvatarFoldAndSwipeSequenceDoesNotCrash` 保留完整抽屉序列。 | 安全加载及通用图标兜底保留。没有把 launcher 重新交给 `painterResource`。未运行真机完整抽屉序列，不能声称真机不闪退已验收。 |
| 崩溃抓取 | `SongguoMusicApp.attachBaseContext` 继续安装 `AppCrashDiagnostics`；`LocalCrashExceptionHandler` 保留原异常传递/终止规则；`CrashReportStore` / `CrashReportFormatter` 及操作打点仍在；Manifest 保留 `.diagnostics.CrashReportFileProvider` 和 `@xml/crash_report_paths`；`FrameDiagnosticsSection` 仍可读取、分享本地报告。 | `LocalCrashExceptionHandlerTest`、`CrashReportStoreTest`、`CrashReportFormatterPropertiesTest` 覆盖 handler 链、原子写入、失败保全及报告格式/脱敏。 | 保留。没有在真实 Android 进程主动制造崩溃或验证分享目标应用。 |
| 帧率显示开关 | `SettingsCategories.DIAGNOSTICS` 保留 `frame-performance`；`SettingsScreen` 调用 `FrameDiagnosticsSection`；`SettingsRepository.framePerformanceDiagnosticsEnabled` 及 setter 保留；`MainActivity` 按持久开关启动/停止 `FramePerformanceDiagnostics`，并显示 `FramePerformanceOverlay`。 | `FramePerformanceBudgetPropertiesTest` 覆盖按设备刷新率计算预算及无效输入；设备采样入口见下一节。 | 保留开关、采样和叠层。预算属性测试不是实际帧耗时，未用 60Hz/120Hz 代替测量。 |

上述 Java/Kotlin 路径省略的共同前缀为 `app/src/main/java/com/songguomusic/app/`；测试共同前缀为 `app/src/test/java/com/songguomusic/app/` 或 `app/src/androidTest/java/com/songguomusic/app/`。

## 第十三轮采样入口与本轮限制

现有 [tools/verify-round13-device.sh](../../tools/verify-round13-device.sh) 继续连接已准备好的真实设备，运行玻璃/短切页、adaptive 图标、完整抽屉和根页切换采样。根页采样方法为 `Round9DevicePropertiesTest.round13MeasureRealRootTabTransitions`，输出 `round13-root-tabs.json`。脚本核对运行数量并拒绝失败、跳过或进程崩溃；不应把未运行、未登录或缺少前置数据的设备用例计为通过。

该入口记录点击到 Pager 精确归位语义被观察的时间、切页及归位后 500ms 的 FrameMetrics 平均/最大耗时与回调丢失。Pager 精确归位包含语义轮询延迟，也不能证明封面、后台数据或 GPU 画面已经完全定下来。完全视觉稳定仍要视频逐帧 / Perfetto 证据。

| 场景 | 点击到画面完全稳定 | 平均帧耗时 | 最大帧耗时 |
| --- | --- | --- | --- |
| 主页 | 未测得 | 未测得 | 未测得 |
| 音乐库 | 未测得 | 未测得 | 未测得 |
| 藏馆 | 未测得 | 未测得 | 未测得 |
| 设置 | 未测得 | 未测得 | 未测得 |

第十三轮默认 220ms 是动画配置时长，不能写成此次实测完成时间。删代码减少包和加载负担；切页是否变顺取决于过渡期间主线程、布局绘制、GPU、内存及 GC 的实际成本，删除比例不能保证流畅度。

## 清理和切页修改的风险边界

- `ExperimentalMusicProviders.kt` 虽带“Experimental”名称，实际承担 QQ、酷狗、汽水搜索及 QQ/酷狗播放解析；不能整文件按“旧实验”删除。
- WebView JS 桥不能只按 Kotlin 直接调用判断：`QishuiPassportWebRuntime`、`MusicPluginRuntime`、`DailyCdSceneView`、`EmilySceneView` 有 `addJavascriptInterface` / `@JavascriptInterface` / `evaluateJavascript`。对应 `qishui_auth`、`music_plugins_runtime`、`daily_cd`、`emily` 资产有 `assets.open`、HTML/JS 及动态调用入口；需沿宿主与资源路径检查。
- `@Serializable` 模型、Room/DI 入口、Manifest 中 Activity/Service/Provider 以及 ProGuard keep 规则存在生成代码、反射或框架调用；“没有手写直接引用”不足以证明可删。持久化字段及 enum 名称还涉及旧数据兼容。
- 音源 logo 的资源 ID 通过 `MusicSourceMark`、`PlatformVisuals` 枚举映射，launcher 经 Manifest 和本地头像间接使用。`MusicSourceArtworkRegressionTest` 还明确核对所有内建音源、local logo 与 YouTube 标记，不能把这些资源误判为闲置。
- 页面热路径修改应保留账号/内容版本、request epoch 与 ownership 检查。主页/音乐库展示的缓存需匹配当前账号；不能为减少计算重用前一账号的封面或列表。
- WebView API 与 Compose 组合/布局/绘制按 Android 规则仍须在主线程；后台化应针对网络、磁盘/解码、列表投影和可安全纯计算部分，不能将整段 UI/桥调用盲目搬到后台。
- 玻璃与毛玻璃是两种用户选项。优化不能移除设置或将二者强制统一；缺背景、旧 API 及高效路径的 fallback 均需保留。没有设备帧采样时只能报告具体静态改动，不能宣称 GPU/毛玻璃卡顿已经根除。
- 抽屉的 `allowAdaptiveIcon=true`、通用音符 fallback、崩溃安装链和帧率持久开关都是本轮必须保留的回归边界。

本核对任务只新增本证据文档，未改产品代码、未构建 APK、未提交。

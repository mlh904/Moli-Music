# 第十五轮必保功能与帧率边界核对

核对基底：本地第十四轮 `2e2f74e`；原版对照为 `ac051fc9d06412c5238e444256f8c22f0ab0aefd` / `v1.0.29`。以下是当前代码入口、调用、开关与测试覆盖的静态核对，不能代替真机验收。本轮实际编译和 JVM 测试数量以 [README.md](README.md) 的最终结果为准；列出测试名不表示设备测试或在线账号已运行。

表中生产 Kotlin 路径省略共同前缀 `app/src/main/java/com/songguomusic/app/`；JVM 测试在 `app/src/test/java/com/songguomusic/app/`，设备测试在 `app/src/androidTest/java/com/songguomusic/app/`。

| 必保项 | 当前入口、调用链或开关证据 | 覆盖与本轮保留结论 | 真机/在线未验证项 |
| --- | --- | --- | --- |
| 1. Navidrome | `data/model/Models.kt` 保留 `NAVIDROME`；`data/sources/MusicSourceProtocol.kt` / `MusicDataSourceRepository.kt` 保留协议注册、连通验证和加密保存；`NavidromeRepository.kt`、`data/remote/catalog/NavidromeCatalogProvider.kt`、设置 `MusicDataSourcesSection` / `NavidromeBrowserSection` 仍在；`SearchPolicies.kt` 的 `dataSourceId` 继续限制当前服务器。 | 保留配置、多个服务器、目录、歌单、推荐、收藏及播放。移除两份整表封面预取，正常 Coil 可见图片仍加载；修复 Home 与保存队列的服务器 key 投影不一致，保存格式不动。`NavidromeProtocolTest`、`NavidromeSelectionTest`、`NavidromeCatalogIdentityTest`、`NavidromeRecommendationsTest`、`HomeRecentSourceTest` 与 `SearchPagingTest` 覆盖协议/服务器隔离/分页等规则。 | 实际服务器连通、登录凭据、媒体播放、跨服务器切换未测得；测试执行结果见主报告。 |
| 2. 网易云 | `HomeAccountsPopup.kt` / `MineViewModel.kt` 保留账号入口；`NeteaseAccountRepository.kt` 保留会话、歌单、喜欢、每日推荐、私人雷达及播放 URL；`RemoteMusicRepository.searchSongs` 和 `catalog/NeteaseCatalogProvider.kt` 保留搜索/目录分支。 | 保留账号、搜索、推荐、歌单与播放链；`RecommendationNavigationPropertiesTest`、`RecentPlaylistCoverSnapshotTest`、`Round13PageDataPropertiesTest` 有推荐路由与账号缓存覆盖。 | 真实登录、推荐响应、歌曲授权与播放未测得。 |
| 3. QQ | `ExperimentalMusicProviders.kt` 的搜索/解析分支、`PlatformAccountRepository.kt` 的会话/歌单/收藏、`catalog/QqCatalogProvider.kt` 和 `PlatformPlaylistScreen.kt` 均保留。 | 保留既有 QQ 接入；`QqPlaylistPlaybackTest` 覆盖 mid/file mid、时长与冲突拒绝。本轮只移植搜索自动分页边界，未迁入最新版整套 QQ 账号/收藏身份模型。 | 真实 Cookie、收藏写入、在线目录与播放未测得；最新版 QQ 其他修复尚未整套迁入。 |
| 4. 酷狗 | `ExperimentalMusicProviders.kt`、`PlatformAccountRepository.kt`、`PlatformQrLoginRepository.kt`、`KugouCookies.kt`、`KugouLyricsProvider.kt`、`KugouCommentsRepository.kt` 与 `catalog/KugouCatalogProvider.kt` 保留生产引用。 | 保留扫码、会话、搜索、目录、歌词、评论及播放链；`KugouCookiesTest`、`RecommendationNavigationPropertiesTest` 提供 Cookie/路由覆盖。 | 真扫码、Cookie 权限、在线内容与播放未测得。 |
| 5. 汽水 | `MineViewModel.qishuiSession`、`HomeAccountsPopup` 扫码入口、`PlatformAccountRepository` 会话/红心/歌单、`QishuiPassportWebRuntime` JS 桥与 `ExperimentalMusicProviders.searchQishui` 均保留。 | 保留原有接入范围和图标资源。本轮未删汽水入口；现有图标设备测试包含汽水。 | 真实登录、同步、搜索未测得。既有 `ExperimentalMusicProviders.resolve` 无可交给本播放器的明文地址，`SearchScreen.canPlayHere` 排除汽水，首页也未提供推荐；这些限制仍在，不能报告完整站内播放已通过。 |
| 6. 本地音源 | `AndroidManifest.xml` 保留 `READ_MEDIA_AUDIO` / `READ_EXTERNAL_STORAGE`；`MediaStoreDataSource.loadSongs` 仍在 IO；`MusicRepository`、`LibraryScreen` / `LibraryViewModel`、`MineScreen.onOpenLibrary` 和 `PlayerController.playQueue` 均仍在。 | 保留权限、扫描、缓存、歌曲/专辑/艺人列表与播放；`LocalPlaybackLookupTest`、`AudioFileInfoTest`、`Round9AudioPropertiesTest` 和库投影测试提供规则覆盖。原版 v1.0.29 新扫描设置/目录模型尚未整套迁入，详见主报告对照。 | 设备授权、真实 MediaStore、音频文件、扫描刷新未测得。 |
| 7. 每日推荐 | `AppRoot` 根页 0 → `HomeScreen.onOpenDaily` → `recommendationRoute` → `DailyRecommendationScreen`；`NeteaseAccountRepository.loadDailySongs`、`PlatformAccountRepository.loadDailySongs`、`NavidromeRepository.recommendations` 与每日 CD 入口均在。 | 保留网易云/QQ/酷狗及 Navidrome 已支持的每日推荐、列表、CD、刷新与播放；`RecommendationNavigationPropertiesTest`、`NavidromeRecommendationsTest` 等覆盖路由/数据规则。删除的是额外整表封面预取。 | 在线每日内容、CD WebView、首开耗时与列表帧耗时未测得。 |
| 8. 私人雷达 | `HomeScreen` 的“私人雷达”卡片、`NeteaseRecommendationCollection.RADAR`、`NeteaseAccountRepository.loadPrivateRadar`；Navidrome 经 `RecommendationNavigation.kt` 打开所选服务器真实 `server:<id>:__radar__` 歌单。 | 保留网易云与 Navidrome 雷达功能；`RecommendationNavigationPropertiesTest.radarAlwaysOpensTheSelectedServersRealPlaylist`、`NavidromeRecommendationsTest` 覆盖服务器范围、推荐排序与去重。 | 真雷达内容、点开过渡、滚动与播放未测得。 |
| 9. 音乐库 | `AppRoot` 根页 1 → `ui/screens/mine/ModularMineScreen.kt` 的 `MineScreen`；本地、网易云及平台歌单回调仍在；`MineViewModel` 保留会话、缓存、活跃控制、刷新；`LibraryPlaylistProjection.kt` 继续在 Default 投影。 | 保留音乐库、分类、排序、收藏、歌单及目录入口；`Round13PageDataPropertiesTest` 覆盖大目录后台映射/账号隔离。恢复固定 Pager 邻页数不删除音乐库。 | 真实大库、滚动、切号、切页、首次挂载未测得。 |
| 10. 藏馆 | `AppRoot` 根页 2 → `RootArchivePage` / `MusicTimeArchiveScreen`；`MusicArchiveViewModel`、`MusicArchiveRepository`、`ArchiveCollectionRepository`、数据库、codec、日历、曲线、记忆、收藏及回听入口仍在。 | 保留记录和藏馆交互；保留第十四轮日历后台投影。`ListeningEventReducerCheckpointTest`、`Round14CalendarProjectionTest` 有记录与缓存/线程规则覆盖；设备测试保留藏馆入口。 | 真实历史数据、编辑/筛选/回听、日历与曲线滚动未测得；记录 reducer 测试不能代替所有 UI 行为。 |
| 11. 个性化玻璃 | `SettingsCategories.APPEARANCE` 的 `glass-appearance`；`SettingsScreen` 的 `settings_glass_appearance` 仍提供 `LIGHT_REFRACTION`“玻璃”，经 `SettingsViewModel.setMaterialMode` → `SettingsRepository.setPlayerMenuMaterialMode` 持久化；`PersonalizationGlassAppearance` 和 chrome 材质消费链仍在。 | 保留设置、玻璃光学与第十三轮深色半透明滑块。`PersonalizationGlassAppearanceTest` 覆盖参数投影/根底栏选中体；`PersonalizationGlassDeviceTest` 保留主题、缺背景及高效路径用例。 | API 26、31–32、33+ 像素对照、切换与 GPU 成本未测得；设备用例本轮未执行。 |
| 12. 毛玻璃 | 同一设置入口保留 `BASIC`“毛玻璃”及持久化；`DemoLiquidGlass`、`SongChromePlaybackMaterial` 的 BASIC 分支仍调用 `frostedGlass`；`SharedFrostedBackdrop` 保留背景模糊共享及不适合共享时的局部路径。 | 保留真实背景模糊和原颗粒观感。本轮减小共享模糊栅格、按需建立局部层，前景仍原分辨率；`FrostedBackdropPropertiesTest`、`PersonalizationGlassAppearanceTest` 有几何、尺寸与材质规则覆盖。 | 模糊观感、边缘、缩放退回局部滤镜的表现与 GPU 帧耗时未测得；没有宣称毛玻璃零重算。 |
| 13. 抽屉 adaptive-icon 兜底 | `MusicSourceMark.kt` 本地头像仍为 `MusicSourceResourceImage(R.mipmap.ic_launcher, allowAdaptiveIcon = true)`；`MusicSourceArtwork.kt` 保留 vector/adaptive 判别，adaptive 使用 Android Drawable 转位图，错误走无需资源查找的 `GenericMusicSourceIcon`；Manifest launcher 仍在。 | 保留兜底；新增有界共享图标缓存减少重复挂载解码，首个图标仍同步加载以避免占位交换。`MusicSourceArtworkRegressionTest`、`MusicSourceArtworkDeviceTest`、`Round9DevicePropertiesTest` 完整抽屉序列用例仍在。 | 真机不闪/不崩、主题/配置变化与首次同步解码成本未测得；未重新把 adaptive 交给 `painterResource`。 |
| 14. 崩溃抓取 | `SongguoMusicApp.attachBaseContext` → `AppCrashDiagnostics` → `LocalCrashExceptionHandler`；`CrashReportStore` / `CrashReportFormatter`、操作打点、Manifest 的 `CrashReportFileProvider` / `@xml/crash_report_paths` 及 `FrameDiagnosticsSection` 读取/分享入口均在。 | 保留异常传递、原子报告存储与分享入口；`LocalCrashExceptionHandlerTest`、`CrashReportStoreTest`、`CrashReportFormatterPropertiesTest` 覆盖 handler 链、写入失败与格式/脱敏。 | 真 Android 进程崩溃、系统终止及分享目标应用未测得。 |
| 15. 帧率显示开关 | `SettingsCategories.DIAGNOSTICS` 的 `frame-performance` → `FrameDiagnosticsSection`，tag `settings_frame_performance_diagnostics`；`SettingsRepository.framePerformanceDiagnosticsEnabled` / setter；`MainActivity` 按开关与 RESUMED 生命周期启停 `FramePerformanceDiagnostics` 并显示 `FramePerformanceOverlay`。 | 保留持久开关、Window.FrameMetrics 采样与叠层；`FramePerformanceBudgetPropertiesTest` 覆盖按刷新率预算计算。采样回调在独立 HandlerThread，750ms 发布统计，不作为页面帧率时钟。 | 真机帧数据未测得；FrameMetrics 超预算比例不是 SurfaceFlinger 实际丢帧数，属性测试不是实际流畅度证据。 |

## 帧率边界

本轮要求只允许设置小装饰降帧；列表、歌单、每日推荐、私人雷达、页面切换、搜索结果都必须跟随系统刷新率。本轮没有给这些路径新增低帧率策略。静态时钟/投票核对如下；“跟随系统”描述调度方式，**不代表已达到每帧预算**。

| 路径 | 当前代码事实与证据 | 边界结论 / 验证限制 |
| --- | --- | --- |
| 根页与弹层刷新率 | `AppRoot` 根 `Modifier.followDisplayRefreshRate()`；`WindowRefreshRateController.selectDisplayRefreshMode` 使用系统当前报告刷新率，API 35+ `preferredFrameRate(refreshRate)` 随 DisplayListener 更新；`MotionFrameRate.kt` 活跃动画沿用同一系统速率。 | 没有把列表或过渡钉在 60Hz，也不强制越过系统省电策略。旧 API 依靠窗口/系统调度。实际系统选频未测得。 |
| 页面切换与列表 | `RootPagerTapAlignment.moveRootPagerToTab` 恢复最新原版滚动物理；根 `HorizontalPager` 固定 `RootPagerBeyondViewportPageCount = 1`；`PlaylistGlassLazyColumn`、`SearchResultsContent.LazyColumn`、音乐库/藏馆列表继续使用 Compose 原生滚动与动画时钟。 | 无固定帧间隔 sleep、低速帧投票或“每隔 N 帧才滑动”的门控。固定动画时长、请求去抖、后台数据等待不是绘制帧限速。首次组合/GPU 仍可能超预算。 |
| 首页背景 | `HomeFlowBackgroundSurface` 的动态 phase 用 `withFrameNanos`；我方已删除旧原版及最新原版仍有的 `delay(28L)`，本轮保留这一修正。`HomeArchiveSupport.rememberTimelineAmbientPhase` 也用 `withFrameNanos`。 | 未恢复原版 28ms 背景限速；仅在页面隐藏/生命周期停止/关闭动画时暂停相应装饰。没有实测背景帧率。 |
| 沉浸场景 | `ImmersiveSceneView` 可见帧调用 `StageFramePacer.awaitFrame`；`StageFramePacer` 用 Choreographer FrameCallback / API 33+ VsyncCallback，始终只排一个显示帧请求。 | 可见场景包括 backdrop-only 沿显示回调；隐藏/无变化时停绘属于按需绘制，没有给交互列表或页面降帧。GL 重活/纹理上传仍可能来不及绘制。 |
| 每日 CD | `DailyCdSceneView.scheduleFrame` 使用 `postOnAnimation(submitFrame)`；`assets/daily_cd/renderer.js` 使用 `requestAnimationFrame`，没有固定 FPS 定时器。 | 保留显示帧调度；暂停/销毁停止循环。WebView/JS/GPU、在途场景背压仍可能影响实际帧交付，未测得。 |
| 毛玻璃采样 | `SharedFrostedBackdrop` 减少的是模糊 RenderNode 的采样像素；前景文本/图标、手势和页面动画沿原显示帧绘制。 | 分辨率优化不属于降帧；缩放/剪切等不适合共享的情况仍有局部滤镜成本。像素和帧耗时待真机。 |
| 设置装饰 | 本轮未新增低帧率设置小装饰；设置中的缓存统计轮询、报告发布和异步请求等待不驱动列表绘制。 | 降帧许可未扩展到其他页面。没有把“暂停不可见装饰”写成可见列表降帧。 |

本轮未连接测试人员真机，页面切换、每日推荐、私人雷达、歌单、音乐库、藏馆及搜索结果的点击到稳定时间、平均/最大帧耗时、不同刷新率下丢帧均为 **未测得**。已有设备测试仍是入口与后续验证工具，未执行的用例不计通过。

## 剩余成本与回归风险

- 缩减预取与预合成可能让未访问页首次组合、尚未缓存封面首次显示更晚；没有删功能，首次进入仍要真机对照。
- 真实毛玻璃/光学玻璃、拼墙、CD WebView、原有最多 16 首封面预热、沉浸 GPU 渲染等可达工作仍在。移除整表预取不代表网络/解码/纹理上传成本归零。
- 图标共享缓存避免重复解码，但为了保持首帧不交换占位图，首次资源解析/位图创建仍同步执行；毛玻璃颗粒首次 draw 也仍懒生成 64×64 噪声位图。这些是明确保留的 Main 工作。
- 最新原版较大的本地目录、QQ/汽水账号与收藏契约更新没有整体搬入，本轮不能宣称这些功能已经与 v1.0.29 全量一致。旧数据兼容、在线账号、实际媒体及 GPU/设备行为需要外部 APK 和测试人员真机验收。

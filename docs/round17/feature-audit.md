# 第十七轮必保功能逐条核对

基底 `d8536ba`，生产路径以下省略 `app/src/main/java/com/songguomusic/app/`。此表逐条核对入口、路由、实现与保留的现有测试；“保留”表示源码功能链仍在，不表示已在真机或真实账号验收。Android/JVM 最终退出码和数量见 [README.md](README.md)。外层完整 R8/资源压缩构建和真实 APK 的17项静态审计已通过，详见 [r8-full-audit.md](r8-full-audit.md)；由于设备动态功能仍未逐项验收，默认压缩继续关闭。默认无损 ZIP 打包保留全部业务条目字节，副本实测与尚待外层重编的集成边界见 [shrink-audit.md](shrink-audit.md)。

| 必保功能 | 当前入口与实现证据 | 本轮核对 / 未验证边界 |
| --- | --- | --- |
| Navidrome | `data/sources/{MusicSourceProtocol,MusicDataSourceRepository,NavidromeRepository}.kt`，`data/remote/catalog/NavidromeCatalogProvider.kt`，设置 `NavidromeBrowserSection` / 音源 `NavidromeSourceViewModel`。 | 配置、验证、加密存储、多服务器隔离、目录/搜索、收藏、歌单、推荐和播放路径保留；已有协议/身份/推荐测试保留。真实服务器登录、切换、网络与播放 **未测得**。 |
| 网易云 | `data/remote/NeteaseAccountRepository.kt`，`data/remote/catalog/NeteaseCatalogProvider.kt`，`ui/screens/mine/HomeAccountsPopup.kt` 与搜索/歌单路由。 | 账号、搜索、喜欢、歌单、播放 URL、每日推荐 `loadDailySongs` 与私人雷达 `loadPrivateRadar` 保留。真实登录、在线读写、推荐/雷达响应和播放 **未测得**。 |
| QQ | `data/remote/{ExperimentalMusicProviders,PlatformAccountRepository}.kt`，`data/remote/catalog/QqCatalogProvider.kt`，`PlatformPlaylistScreen.kt`。 | 搜索、会话、目录、歌单/收藏、播放链保留；QQ 歌单播放回归测试保留。真实登录、版权/会员条件、在线写入与播放 **未测得**。 |
| 酷狗 | `ExperimentalMusicProviders.kt`、`PlatformAccountRepository.kt`、`PlatformQrLoginRepository.kt`、`KugouCookies.kt`、`KugouCatalogProvider.kt` 及歌词/评论提供器。 | 扫码/Cookie、搜索、歌单、歌词/评论和播放链保留；Cookie 回归测试保留。真实扫码、账号、播放与歌词/评论 **未测得**。 |
| 汽水 | `MineViewModel.qishuiSession`、`ui/screens/mine/HomeAccountsPopup.kt`，`PlatformAccountRepository.kt`、`QishuiPassportWebRuntime.kt` 与 `ExperimentalMusicProviders.searchQishui`。 | 登录 JS 桥、会话、红心/歌单与搜索保留。既有功能限制保留：搜索 `canPlayHere` 仍排除汽水，首页仍提示暂未提供推荐；不声称完整站内播放通过。真实登录/搜索及压缩后的 JS 桥 **未测得**。 |
| 本地音源 | Manifest `READ_MEDIA_AUDIO` / `READ_EXTERNAL_STORAGE`，`data/local/MediaStoreDataSource.kt`、`MusicRepository.kt`、`LibraryScreen` / `LibraryViewModel`、`PlayerController.playQueue`。 | 权限入口、扫描、缓存、目录、队列和播放链保留；本地播放查找/数据测试保留。真机权限、文件扫描、刷新与音频播放 **未测得**。 |
| 每日推荐 | `AppRoot → HomeScreen.onOpenDaily → recommendationRoute → DailyRecommendationScreen`；网易/平台 `loadDailySongs`，Navidrome recommendations。 | 首页入口、已支持音源路由、CD/列表、刷新与播放保留；推荐导航回归测试保留。首开、CD WebView、真实账号内容、点击到稳定时间和列表帧数据 **未测得**。 |
| 私人雷达 | `HomeScreen` 的 `NETEASE_RADAR`；`NeteaseRecommendationCollection.RADAR` / `loadPrivateRadar`；Navidrome 所选服务器 `server:<id>:__radar__` 路由。 | 网易云/真实 Navidrome 服务器歌单入口保留，没有用演示数据替换。真实内容、点开、滚动和播放 **未测得**。 |
| 音乐库 | `AppRoot` 根页 1 → `ui/screens/mine/ModularMineScreen.kt` 的 `MineScreen`，`MineViewModel.kt`、`LibraryPlaylistProjection.kt`。 | 本地/云端歌单、分类、排序、收藏、目录、账号切换与缓存链保留；投影与数据回归测试保留。真机大库滚动、切号、首次进入和刷新 **未测得**。 |
| 藏馆 | `AppRoot` 根页 2 → `RootArchivePage` / `MusicTimeArchiveScreen`；`MusicArchiveViewModel`、两个 archive repository、数据库/codec 和日历/曲线/记录 UI。 | 日历、曲线、听歌记录、记忆、收藏、搜索/筛选与回听入口保留；歌曲墙补兼容复用类型，日历重挂从 VM 上一份完成快照播种，数据工作仍等停稳。冷无缓存仍占位；快照日期/已知筛选隔离与取消边界有 JVM 回归。真实历史、编辑、回听和帧数据 **未测得**。 |
| 个性化玻璃 | `SettingsScreen` 界面材质 `LIGHT_REFRACTION`，`setMaterialMode → SettingsRepository.setPlayerMenuMaterialMode`，`PersonalizationGlassAppearance` 与光学玻璃调用。 | 开关/持久化、光学路径、深色半透明底栏选中体保留；主线改切页期间的采样/重放，材质未删除。真机主题/像素/反射、玻璃切页白闪是否改善 **未测得**。 |
| 毛玻璃 | 同一设置的 `BASIC`，`frostedGlass`、`SharedFrostedBackdrop` 与局部模糊回退。 | 开关/持久化、真实背景模糊及必要回退保留；保留上一帧不等于删材质。切页恢复、边缘/模糊观感和 GPU 帧耗时 **未测得**。 |
| 抽屉 adaptive-icon 兜底 | `MusicSourceMark.kt` 本地头像 `R.mipmap.ic_launcher` + `allowAdaptiveIcon = true`；`MusicSourceArtwork.kt` Android Drawable 转有界 Bitmap、共享缓存与 `GenericMusicSourceIcon`。 | launcher/adaptive-icon 资源和 Android Drawable 解码路径保留；现有 Artwork/Launcher/设备测试入口保留。真机首次抽屉、主题变更、不闪/不崩 **未测得**。 |
| 崩溃抓取 | `SongguoMusicApp.attachBaseContext → AppCrashDiagnostics.install → LocalCrashExceptionHandler`，原子存储/格式化，Manifest `CrashReportFileProvider`、诊断读取/分享入口。 | handler、存储、操作打点和分享均保留；异常/报告格式/存储回归测试保留。真实 Android 崩溃、系统杀进程、跨应用分享及压缩产物行为 **未测得**。 |
| 帧率显示开关 | 设置 `frame-performance → FrameDiagnosticsSection`；`SettingsRepository.framePerformanceDiagnosticsEnabled`；`MainActivity` 按开关及 RESUMED 采集、`FramePerformanceOverlay`。 | 设置、持久化、启停和 overlay 保留；刷新率/预算/节奏回归测试保留。真实刷新率、平均/最大帧耗时、超预算比例 **未测得**；FrameMetrics 超预算比例不能冒充 SurfaceFlinger 实际丢帧数。 |
| 底部玻璃按钮手动滑动 | `ui/components/chrome/SongChromeNavigationBar`、`SongChromeNavigationMotion` 的手势/滑块与实时玻璃；根页回调负责点按切页。 | 继续保留按钮手势/几何/实时绘制路径。真实手感、玻璃颜色和各刷新率帧数据 **未测得**。 |

## 刷新率与外层验收

`WindowRefreshRateController`、`followDisplayRefreshRate()`、`FollowDisplayRefreshRate()` 和活动动画 `motionFrameRate` 继续遵守系统显示刷新率；沉浸 `StageFramePacer` 仍使用 Choreographer，原生 CD 使用 `postOnAnimation`，WebView 场景沿现有浏览器帧调度。列表、歌单、每日推荐、私人雷达、音乐库、藏馆、根页切换和搜索结果没有增加固定 60 Hz、逐 N 帧刷新或绘制 sleep。异步数据等待/预取等待与绘制时钟分开。设置小装饰允许降帧的例外未扩大。

编译/JVM 测试只能证明静态引用和受测逻辑，无法替代外层 Debug APK 的安装/签名/压缩动态路径验收。外层需逐行复验登录/搜索/播放、推荐/雷达首开、库/藏馆数据、两种玻璃、抽屉、崩溃抓取和帧率开关；在真机高/低刷新率下录制或采集根切页、底部按钮、列表/歌单、推荐/雷达和搜索滚动。当前所有真机帧数据均为 **未测得**，本表没有“已不闪”或“满帧通过”的结论。

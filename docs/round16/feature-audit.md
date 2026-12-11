# 第十六轮必保功能与刷新率边界核对

基底为第十五轮本地提交 `d2d6656`；原版对照仍为本地 `ac051fc9d06412c5238e444256f8c22f0ab0aefd` / `v1.0.29`。此表核对实际源码入口、调用与设置，不把静态引用核对当作真机功能通过。生产路径省略 `app/src/main/java/com/songguomusic/app/`。本轮离线测试和 Android 编译状态以主报告为准。

| 必保项 | 当前源码证据与本轮保留情况 | 验证限制 |
| --- | --- | --- |
| Navidrome | `data/sources/MusicSourceProtocol.kt`、`MusicDataSourceRepository.kt`、`NavidromeRepository.kt` 与 `data/remote/catalog/NavidromeCatalogProvider.kt` 保留配置、验证、加密存储、多服务器、搜索/目录、歌单、推荐、收藏、播放与服务器身份隔离。 | 真实服务器登录、切换和播放未测得。 |
| 网易云 | `NeteaseAccountRepository.kt`、`NeteaseCatalogProvider.kt`、`HomeAccountsPopup.kt` 保留账号、搜索、喜欢、歌单、每日推荐、私人雷达和播放 URL。真实调用仍用 `loadDailySongs`；只删除无人调用的包装与旧推荐歌单 API。 | 在线账号、推荐响应和播放未测得。 |
| QQ | `ExperimentalMusicProviders.kt`、`PlatformAccountRepository.kt`、`QqCatalogProvider.kt`、`PlatformPlaylistScreen.kt` 保留搜索、会话、目录、歌单、收藏和播放路径。 | 真实登录、写入和播放未测得。 |
| 酷狗 | `ExperimentalMusicProviders.kt`、`PlatformAccountRepository.kt`、`PlatformQrLoginRepository.kt`、`KugouCookies.kt`、歌词/评论提供器与 `KugouCatalogProvider.kt` 均保留。 | 扫码、在线内容、歌词/评论和播放未测得。 |
| 汽水 | `MineViewModel.qishuiSession`、`HomeAccountsPopup` 登录、`PlatformAccountRepository` 会话/红心/歌单、`QishuiPassportWebRuntime` JS 桥与 `ExperimentalMusicProviders.searchQishui` 保留。 | 既有明文播放 URL 限制仍在：搜索 `canPlayHere` 排除汽水，首页仍提示暂未提供推荐。不能报告完整站内播放通过；真实登录/搜索未测得。 |
| 本地音源 | Manifest 保留 `READ_MEDIA_AUDIO` / `READ_EXTERNAL_STORAGE`；`MediaStoreDataSource`、`MusicRepository`、`LibraryScreen` / `LibraryViewModel`、音乐库入口与 `PlayerController.playQueue` 均在。 | 权限、扫描、真实文件、缓存刷新和播放未测得。 |
| 每日推荐 | `AppRoot → HomeScreen.onOpenDaily → recommendationRoute → DailyRecommendationScreen`；网易 `loadDailySongs`、平台 `loadDailySongs`、Navidrome recommendations、每日 CD 及播放链均在。 | 首开、CD WebView、在线刷新、列表帧数据未测得。 |
| 私人雷达 | 首页雷达卡片、`NeteaseRecommendationCollection.RADAR`、`NeteaseAccountRepository.loadPrivateRadar`；Navidrome 路由继续使用所选服务器真实 `server:<id>:__radar__` 歌单。 | 点击到稳定时间、真实雷达内容、滚动和播放未测得。 |
| 音乐库 | 根页 1 仍为 `ModularMineScreen.kt` 的 `MineScreen`；本地/平台/网易歌单、分类/排序/收藏、目录入口、`MineViewModel` 缓存/账号与 `LibraryPlaylistProjection` 的 Default 投影均保留。 | 大库滚动、切号、首次进入和刷新未测得。 |
| 藏馆 | 根页 2 仍接 `RootArchivePage` / `MusicTimeArchiveScreen`；`MusicArchiveViewModel`、两个 archive repository、数据库、codec、日历后台投影、曲线、记忆、收藏和回听入口均在。 | 真实历史数据、编辑/筛选/回听及帧数据未测得。 |
| 个性化玻璃 | `SettingsCategories.APPEARANCE` 的 `glass-appearance`、`SettingsScreen.settings_glass_appearance`、`LIGHT_REFRACTION`、`SettingsViewModel.setMaterialMode → SettingsRepository.setPlayerMenuMaterialMode` 持久化与 `PersonalizationGlassAppearance` 消费链均保留。 | API/主题像素、光学与 GPU 成本未测得。 |
| 毛玻璃 | 同一入口保留 `BASIC`、`frostedGlass`、`SharedFrostedBackdrop` 与局部滤镜回退。切页期间推迟采样准备不删除停稳后的材质。 | 切页后恢复、模糊观感、边缘及 GPU 帧耗时未测得。 |
| 抽屉 adaptive-icon 兜底 | `MusicSourceMark` 本地头像仍用 `R.mipmap.ic_launcher, allowAdaptiveIcon = true`；`MusicSourceArtwork` 保留 adaptive Drawable 转位图、有界共享缓存及 `GenericMusicSourceIcon` 无资源兜底。 | 真机首次图标、主题变更、不闪/不崩未测得。 |
| 崩溃抓取 | `SongguoMusicApp.attachBaseContext → AppCrashDiagnostics → LocalCrashExceptionHandler`、原子报告存储/格式化、操作打点、Manifest `CrashReportFileProvider` / paths 与诊断页读取/分享入口保留。 | Android 真实崩溃、系统终止及跨应用分享未测得。 |
| 帧率显示开关 | 设置 `frame-performance → FrameDiagnosticsSection`；`SettingsRepository.framePerformanceDiagnosticsEnabled` 持久开关；`MainActivity` 按开关与 RESUMED 生命周期采集并显示 `FramePerformanceOverlay`。统计回调在独立 HandlerThread，750ms 发布不驱动 UI 帧时钟。 | 真机帧数据未测得；FrameMetrics 超预算比例不等于 SurfaceFlinger 实际丢帧数。 |

底部玻璃按钮的 `SongChromeNavigationBar` 与 `SongChromeNavigationMotion` 手势/滑块算法未因死代码清理而修改；本轮切页路径的最终差异另见主报告。代码保留不等于已证明玻璃按钮实机手感不变。

图标依赖删减核对：移除的是完整 Material Icons extended 目录，实际引用的 53 个图标保留为 25 个 core 图标及 28 个上游矢量子集；原扩展 API/包名、路径坐标与分段、24dp 尺寸、默认填充及 AutoMirrored 行为保留。`MusicSourceArtwork` 的 adaptive-icon 路径使用 Android Drawable，与该子集替换分开，仍原样保留。无实际 Preview/tooling 引用，移除 Compose tooling 不删除用户入口；矢量子集的上游证据与离线复现脚本在本目录，最终验证状态以主报告为准。

## 刷新率边界

列表、歌单、每日推荐、私人雷达、搜索结果和根页面绘制继续依靠 Compose 滚动/动画与系统帧时钟；没有添加固定 FPS、固定帧间隔 sleep 或每隔 N 帧更新位置的策略。`WindowRefreshRateController` 保持系统当前应用档位，API 35+ 根 `followDisplayRefreshRate()` 与活动动画 `motionFrameRate` 使用同一数值速率，弹层仍有 `FollowDisplayRefreshRate()`。没有只针对 60Hz 的限制，也没有强制超越系统省电策略。

`HomeFlowBackground`、`HomeArchiveSupport` 等动画继续 `withFrameNanos`；没有恢复原版背景的 `delay(28L)`。沉浸 `StageFramePacer` 使用 Choreographer FrameCallback / VsyncCallback；每日 CD 原生侧 `postOnAnimation`、JS 侧 `requestAnimationFrame`。请求防抖、数据刷新等待、缓存轮询、通知/引导延时属于异步工作调度，不限制可见列表或页面的绘制帧率。暂停不可见场景或运动期间推迟图片/模糊重活，不把页面动画改为低帧率。

本轮没有把只允许设置小装饰降帧的例外扩展到其他页面。系统帧调度方式不能证明每帧完成；CPU 组合/布局、图片解码/纹理上传与 GPU 仍可能超预算。列表、歌单、每日推荐、私人雷达、音乐库、藏馆、页面切换、搜索结果与底部玻璃按钮的真机平均/最大帧耗时、超预算比例和不同刷新率下实际帧交付均为 **未测得**，不声称已经跟手流畅。

## 本轮门控的实际边界

新邻页 body 的首次挂载延后至实际运动停止；已经准备好的页面继续绘制。尚未准备的远页可能在到达后才出现完整内容，首次进入需真机观察。动画中断后留下非零 offset 但已经停止的情况，允许可视准备和图片恢复，不永久等待精确归位；数据刷新仍要求精确归位两帧。图片拦截器推迟新请求和已完成图片向 UI 的交付；独立 decoder 包装还会推迟“先前 fetch 刚返回、尚未开始”的解码。已经开始的网络/不可抢占解码不会强行中断，不能声称运动期间所有图片 CPU/GPU 成本为零。页面背景重用和光学采样录制门控减少重新准备工作；光学采样仅在 source/尺寸/inset/raster 匹配时直接复用，首次或失效路径仍允许必要录制，保留层的 GPU 合成和滤镜仍有成本。底部玻璃按钮不通过页面局部采样门控；全局图片等待可能让换曲封面在切页期间较晚显示。

OpenCC 繁简功能保留：仅排除通用 NLP 的 `nlp/word_freq_dict.txt`，不排除 OpenCC 的 ST/TS/TW 字符、短语表或转换类。独立探针直接调用库、绕过应用的“失败原样返回”兜底，对原 jar 和仅移除该表的 jar 各执行 384,500 次转换，96,125 个唯一样本的四个 API 输出摘要相同且零异常，过程中未请求该词频表，详见 [opencc-resource-probe.txt](opencc-resource-probe.txt)。此验证说明现有转换路径保留，不代表 Android 真机歌词显示已经验收。

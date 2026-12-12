# 第二十三轮必保功能逐条核对

基底 `8f8a474eea2adc5068f1cfc2481bd418437bf925`，原版 `ac051fc9d06412c5238e444256f8c22f0ab0aefd`。生产路径省略 `app/src/main/java/com/songguomusic/app/`。下表“保留”只表示源码入口和实现仍在，不表示真机或真实账号验收通过；最终测试数量见 [README.md](README.md) 和 [validation.json](validation.json)。

| 必保项 | 入口与实现证据 | 本轮核对与未验证边界 |
| --- | --- | --- |
| 歌单一张大封面 | `ui/screens/playlist/PlaylistDetailChrome.kt:887` 以 `heroCoverUri` 为单个封面；藏馆 `PlaylistWallArtwork/Drawing/Scene` 与原版逐字节相同 | 保留；没有改回 Navidrome 目录四宫格。真机封面显示与拼贴未验证 |
| 推荐拼贴 | `ui/screens/home/HomeScreen.kt:1248-1316` `RecommendationCoverMosaic`；先独立 tiles，落定后写原版缓存图；`RecommendationMosaicCache.kt` | 保留原版实现；Navidrome 投影保持 r22 IO 原路径。首次进入峰值和缓存命中率未验证 |
| 背景墙 | `ui/components/HomeFlowBackground.kt`；`HomeScreen.kt:653` `HomeFlowBackgroundSurface` | 原版背景/shader 路径保留，未改绘制、取色或动画；真机墙与色彩未验证 |
| 藏馆墙 | `ui/screens/home/MusicTimeArchiveScreen.kt`、`HomeListeningWall.kt`、`HomeListeningWallSongGallery.kt`；`HomeScreen.kt:587` | 藏馆墙和歌曲画廊入口保留；真机未验证 |
| 动画玻璃切页全原版 | `ui/screens/settings/SettingsCategoryExpansion.kt`、`ui/screens/playlist/PlaylistWallScene.kt` 等与原版相同；`ui/motion/*` 本轮未改 | 未改动画、时长、玻璃参数或降帧；23–30ms 动画是否下降未验证 |
| 满帧跟手 | `WindowRefreshRateController.kt:98-125` 跟随显示最高刷新率；`MainActivity.kt` 注册；motion frame-rate lease 路径未改 | 未加帧数开关/降帧。实际刷新率、掉帧和跟手未验证 |
| 底下玻璃按钮滑动顺 | `ui/components/chrome/SongChromeBottomNavigation.kt:157` 原版 graphicsLayer/玻璃路径；Root chrome 未改 | 本轮新增预热仅在 Home 落定且无输入/覆盖层时启动；按钮滑动是否更顺未验证 |
| 深浅色白闪已修好不倒退 | `MainActivity.kt:46,70,81` `updateWindowBackground()` 及深浅色窗口背景修复保留 | 未改回。切换深浅色、进入/退出页面白闪未重新验证 |
| 毛玻璃/帧数开关/降帧 | 当前 UI/设置无本轮新增入口；渲染核心相对 r22 表达式计数全部为 0 | 未加回。真机不能仅凭源码排除所有视觉回退，待复测 |
| 缓存设置 | `ui/screens/settings/SettingsCacheSection.kt:94` `repeatOnLifecycle(RESUMED)` 读取；大小、分别清理、播放缓存入口保留 | 未恢复 2 秒轮询；本轮未改。缓存大小/清理真机未验证 |
| 细操作日志 | `diagnostics/OperationLog.kt`、`OperationLogHost.kt:31-42,68-71`、`ui/screens/settings/OperationLogSettingsCard.kt:50-153` | 保留 V2 九阶段、默认关、独立 HandlerThread、会话内存、本地保存/分享；不上传 |
| 日志隐私 | `OperationLog.kt` 的固定 PAGE 枚举、时间、FrameMetrics 字段；v1/v2 格式测试仍保留 | 不记 Navidrome 地址、账号、密码、token、搜索词、歌曲内容或请求 URL；未改 |
| Navidrome 真实可用 | `data/sources/MusicSourceProtocol.kt:34-40,104-120`，`MusicDataSourceRepository.kt`，`NavidromeRepository.kt`，`data/remote/catalog/NavidromeCatalogProvider.kt` | 配置、验证、加密存储、多服务器隔离、目录/搜索/收藏/歌单/推荐/播放链保留。真实服务器登录、加载落定、切源和播放 **未验证**；三项 loopback HTTP 测试受沙箱 socket 限制失败 |
| Navidrome 不堵首页手势 | `AppRoot.kt:2066-2069,2101-2104` 的 `navidromeDataActive` 要求 current/target/settled 一致、offset 0、不滚动；`HomeScreen.kt:164-165` 启停 | 未加入初始 `initialArtwork` gate；推荐加载仍在 Home 落定后。真实网络下是否完全不堵未验证 |
| 音乐源设置首次进入 | `SettingsScreen.kt:639-674` 详情创建 VM；`MusicDataSourcesViewModel.kt:48-56`；`MusicDataSourceRepository.kt:47-53` | VM 创建/订阅延迟到首次详情；DataStore/JSON 原本已 Default。添加、编辑、检测、删除、返回和草稿清理路径保留，真机未验证 |
| 音源图标/API36 崩溃修复 | `MusicSourceArtwork.kt:102-176` 安全解码、API26+ adaptive icon、GenericMusicSourceIcon；`MusicSourceArtworkRegressionTest` 8 项通过 | 预热只填现有缓存；解码移出锁；32 上限、弱引用、同步回退、异常 fallback 保留。首次点击和主题切换真机未验证 |
| 播放取色 | `ui/screens/player/NowPlayingViewModel.kt:268-280`，`util/ArtworkAndCacheUtils.kt:286-291` | 原本 IO，未冒领成本轮修复；真实取色/换歌未验证 |
| 播放/队列/后台通知/歌词/插件/备份/恢复 | 既有 `PlayerViewModel`、`QueueSheet`、`NowPlayingScreen`、播放服务、备份和插件入口本轮未改 | 保留；完整设备功能清单未逐项执行 |
| 包名/版本/签名 | `app/build.gradle.kts:119,125-127,150-156,182-193` | `com.songguomusic.app`、`1.2.0`、29、Debug 签名、R8/resource shrink 配置未改；实际 APK 与覆盖安装待外层验证 |
| 依赖与资源 | 本轮生产/测试 diff 仅 3 个生产 Kotlin 文件和 3 个测试 Kotlin 文件；`gradle/libs.versions.toml`、`app/src/main/res` 未改 | 无新依赖、无资源/资产改动；实际包大小待外层编后补 |

## 本轮未覆盖的风险

- 静态渲染库存没有同屏层数或 GPU pass 数；任务 1 的删层/采样目标未完成。
- 预热可能因资源/主题变化重新执行；后台解码本身也消耗 CPU/内存，不保证对所有设备都有净收益。
- 同步资源回退保留，提前打开抽屉/进入音乐源详情仍可能首次解析。
- Navidrome 投影保持 r22 IO 原路径；网络/IO 与 Main 上的 mosaic key 计算边界未改，剩余 `unknown_delay` 需要 trace。
- 没有新真机日志、GPU trace、完整 AGP/R8 构建、真实 Navidrome 联机或覆盖安装证据；不能把本表当作“全部功能已验收”。

# 第十八轮 screens 对照审计

对照：第十七轮 `2b49e5a` 与 `/tmp/Songguo-SONG-latest` 的原版 v1.0.29 / `ac051fc`。先对整个 `ui/screens` 目录逐文件 diff，初始有 84 个文件存在差异（包含新增文件和此前删除文件）；以下只说明本次屏幕层范围，不把数据层 API 差异算作动画恢复。

## 恢复的原版实现

- `home/HomeScreen.kt`：恢复 `progressivePageItem` 逐卡入场、原版模块显示/移回逻辑、原版插件与最近播放请求入口、原版可见页面生命周期；移除第十七轮的 `dataWorkActive` 切页后工作门控。推荐数据仍按当前来源投影，Navidrome 仅替换原每日推荐/私人雷达卡的数据。
- 同文件 `RecommendationCoverMosaic`：恢复原版缓存图片读取/瓦片展示和缓存创建时序；新建合成图片只供后续重建使用，不在当前 composition 中动态替换显示中的瓦片。删除自加 `MosaicPresentation` 动态解码交接状态机及其专用测试。恢复 QQ 原版图标；推荐加载计数仍使用当前数据状态。
- `HomeListeningWall.kt`、`HomeListeningWallSongGallery.kt`、`HomeCardEditing.kt`、`ImmersiveEntryCard.kt`、`HomeArchiveSupport.kt`、`MusicTimeArchiveScreen.kt`、`ArchiveRecordsChrome.kt`：恢复原版玻璃/前景/入场接线；未增加新动效。
- `mine/ModularMineScreen.kt`：恢复 header、消息、空状态、歌单行的原版逐项入场，数据刷新回到原版 `isPageActive`，保留来源与账号隔离的数据投影。
- `mine/UnifiedPlaylistGlassGroup.kt`：完全恢复原版列表玻璃组背景和尺寸/采样做法。
- `mine/UnifiedPlaylistSection.kt`：恢复原版 artwork/source 转移与行前景布局，删除后加的 root pager 前景覆盖。红心/行描述继续使用现有数据契约。
- `playlist/PlaylistDetailChrome.kt`、`PlaylistBatchControls.kt`、`PlaylistTopBarMorph.kt`、`PlaylistScreen.kt`、`PlaylistWallArtwork.kt`、`PlaylistWallPreparation.kt`、`PlaylistWallScene.kt`：恢复原版列表玻璃、标题折叠、封面墙准备/展示、封面入场与背景算法。只适配现有 Song stableKey、红心 Bool 和本地播放队列 API，不引回此前已删除的 QQ 标价/账号 favorite frame API。
- `home/DailyRecommendationChrome.kt`：恢复原版每日推荐/私人雷达 header；删除后来添加的额外屏幕返回按钮，系统返回仍由当前页面处理。
- `player/NowPlayingScreen.kt`：删除后加 `audioFileInfo` 文字行，恢复原版“不支持评论的来源只保留占位”条件，避免 Navidrome/本地来源出现无效评论按钮；采样率等协议解析和音质数据保留。播放、进度条、滑块、收藏动画实现保留。
- `settings/SettingsScreen.kt`、`SettingsCategories.kt`、`SettingsNavigationHeader.kt`、`DataBackupSection.kt`、`FontColorSection.kt`：恢复原版菜单、分类展开、玻璃父表面、原版设置行与背景/字色/动画速率。数据源管理替代原版管理槽并复用同一表面/返回机制。

## 本地音乐库融合

第十七轮的 `LibraryScreen.kt` 已变为额外 TabRow、收藏筛选 chip、专辑网格、艺人列表以及屏内下钻。本轮删除这套 UI，恢复原版 `PlaylistDetailScaffold` / `PlaylistDetailTopBar` / `PlaylistDetailHero` / `PlaylistGlassListCard` / `PlaylistGlassLazyColumn`。

本地专辑和艺人功能融合进原版音乐库已有“专辑/歌手”分类：`MineViewModel.localSongs` → `LibraryPlaylistProjection` → 原版统一行 → 原版 `library/detail/{localCatalogKey}` 路由 → 同一原版列表详情。继续使用已有 MediaStore albumId 和 artist 署名分组；没有引回原版后来缺失的扫描设置 API、多值标签扩展或新的数据功能。

`LibraryViewModel` 从当前 `MusicRepository.loadSongs` 读取，新增的仅是恢复原版 UI 所需的 `SavedStateHandle` key / content 适配；content 聚合在 `Dispatchers.Default`；封面沿用同一 MediaStore URI 的字符串，避免 `Uri` 解析后再转字符串。被删除标签 UI 对应的两个无人订阅聚合 Flow 和 favoritesOnly helper 同步删除。权限申请复用原版 `LocalAudioPermission.kt`，永久拒绝可从原版授权入口去应用设置。读取异常保留上一份成功列表并展示“重新扫描失败”或重试，不让刷新异常成为未处理协程错误。

## 保留的数据边界

- Navidrome 的每日推荐/私人雷达、推荐失败提示与重试、收藏和同级来源选择保留；页面/卡片/列表渲染仍复用原版。
- `HomeViewModel`、推荐/歌单/播放器/Catalog 的现有 ViewModel 和账号 owner 契约保留；没有为原版屏幕复制而全盘引回缺失的数据 API。
- `ArchiveCalendarProjection.kt`、`HomeListeningReadModel.kt`、日历内存快照与后台映射属于数据投影/取消旧请求的正确性修复，保留；它们不更改原版玻璃/动画或列表布局。
- `DailyCoverShelf`、`ImmersivePlaybackCard`、`SelectedSongCommentsSheet`、Catalog 页面和搜索页的主要差异是现有红心/歌单 picker/目录 owner 数据签名，保留数据耦合；没有引回 `QueueSongFavorite`、`CatalogSongFavorites`、`PlayerPlaylistPicker` 这些已移除的数据 API。
- `SettingsScreen` 音源编辑只使用名称、地址、账号密码和真实检测保存；设置独有的 Navidrome 浏览器由音源审计范围删除，主音乐库/专辑/艺人/歌单入口保留。

## 删除与旧设置

- 删除 `FrameDiagnosticsSection.kt` 和所有屏幕层帧数显示开关/入口。
- 删除自加“界面材质：玻璃/毛玻璃”设置、全局材质 setter、专用 cache 容量/并发/统计/清理设置 UI、播放过渡选择 UI、专用 cache 统计调度 helper。原版的背景、字色和动画速率设置保留。
- 本轮不新增玻璃参数编辑器；个性化只保留原版已有外观设置，不改玻璃材质。旧材质偏好由主线固定回原版 DEFAULT，旧帧数/降帧偏好不再读取；恢复后不依赖删除旧设置文件。
- 设置备用更新下载入口在当前更新模块已无实现，移除孤儿 section key、空内容引用、对应的 downloadsInk/downloadsMuted/updatesPrepared 局部状态与未使用 import，保留当前版本检查/下载动作。
- 清理恢复过程中误带回、当前数据 ViewModel 无消费者的 QQ 私有 helper：`forAccountWindow`、`matchesQqDailyBatch`、`observeQqDailyPreview` 及独有 import；保留仍在使用的 `loadWithRecommendationPreview` 与 Navidrome 首页 readiness。没有覆盖整个辅助文件或改动原版动画。
- 屏幕层生产源码已搜索 `RenderAblation`、`FramePerformance`、`FrameDiagnostics`、`framePerformance`、`frostedGlass`、`毛玻璃`、`降帧`、`frame-performance`、`glass-appearance`、`dataWorkActive`，无残留。原版 `PlayerMenuMaterialMode` / `reducedMotion` 的正常动画辅助名称不属于后加帧率系统，不据关键词误删。

## 错误与回归证据

- 原版 UI 恢复时修正本地歌单点击契约：`PlaylistViewModel.playAt(list,index)` 使用当前显示快照和搜索前的原始下标，避免刷新后 VM 最新歌曲列表与屏幕下标错位。
- 本地库详情同样传过滤/排序后的 `tracks` 与原始下标给播放器，搜索结果不按可见行下标误播。
- 最终接线审查发现本地音乐库的新详情适配漏接原版最近访问：恢复 `LibraryHistoryRepository` 与 `SavedStateHandle["localVisitRecorded"]` 一次记录契约。全部歌曲仍记为 `LOCAL:library`；专辑/艺人在可读取且内容已投影后记录原 `CatalogAlbum` / `CatalogArtist.stableKey`，最近列表仍由原版统一行展示。历史存储 `IOException` 不遮住可读列表；未增加新 UI、依赖或功能。
- 最终接线审查发现本地“专辑/歌手”未授权时仍显示“暂无收藏专辑/暂无关注歌手”。恢复原版 `UnifiedPlaylistEmptyState` 的授权说明/按钮/actionTag，复用 `rememberLocalAudioPermissionRequest`（包括永久拒绝转系统设置）与现有 `refreshLocalSongCount`；授权回来刷新同一列表，页面恢复时重新检查权限。已授权的本地空目录恢复原版“设备曲库中暂无专辑/暂无歌手”文案。不新增权限数据模型、控件或动画。
- `LocalLibraryIntegrationTest` 新增 3 项：同名不同 album ID 隔离与曲序、artist ID 含冒号斜杠的完整 stableKey 回读、进入专辑后搜索仍定位正确播放队列下标。
- 删除 2 项失去生产目标的测试：`MosaicPresentationPropertiesTest.onlySuccessfulCurrentIdentityDecodesReleaseTilesAndFailuresRestoreThem`；`Round9SettingsPropertiesTest.cacheStatisticsNeverRunOnCallingUiThreadAndFailuresPropagate`。同文件 Navidrome 音质 label/bitrate 测试保留。
- 屏幕范围净增 1 项测试（删 2，加 3）；全项目剩余数量由统一 JVM 测试结果给出，不能把源码计数当作通过。

Android/JVM 的最终运行结果以主线统一验证日志为准。本范围未运行 assembleDebug、未产出 APK。真机闪白、底部玻璃跟手、主题切换视觉、切页帧耗时均未测得，不作“已修好闪白/达到 16.6 ms”结论。

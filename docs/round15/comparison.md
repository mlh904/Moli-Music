# 第十五轮：最新版原版逐项对照与替换记录

对照日期 2026-12-11 UTC。原版克隆 `/tmp/Songguo-SONG-latest` 的 `git rev-parse HEAD` 为 **ac051fc9d06412c5238e444256f8c22f0ab0aefd**，`git describe --tags` 为 **v1.0.29**。两次 `git ls-remote origin refs/heads/main refs/tags/v1.0.29` 均因 `Could not resolve host: github.com` 失败，不能证明远端此刻没有更新；本轮采用外部已核实、现有完整克隆可读的最新版，不把旧基底冒充最新版。

历史参照 `15ad667 / v1.0.27` 之后只有 `382677b / v1.0.28` 与 `ac051fc / v1.0.29`。前者主要修 QQ 歌单播放、酷狗会话及图标，后者改本地音乐、QQ 播放、在线歌单/搜索。以下“改顺”指代码机制减少不必要工作或修正行为，没有原版/本版设备 trace 证明其帧收益。

共同 Kotlin 路径前缀：`app/src/main/java/com/songguomusic/app/`。

| 重点 | 最新原版怎么写；v1.0.27 后的变化 | 我们截至第十四轮及具体重活 | 第十五轮替换/保留及原因 |
| --- | --- | --- | --- |
| 根切页、邻页 | `ui/AppRoot.kt → HorizontalPager`，`ui/motion/ProgressivePagerMotion.kt` 固定 `RootPagerBeyondViewportPageCount=1`；`RootPagerTapAlignment.moveRootPagerToTab → moveRootPagerWithinScroll`。两个 motion 文件自 v1.0.27 至最新版未变。 | 第十二轮 `4f2b832` 新增 `rememberRootPagerPreparedRadius`：空闲两帧后半径由 **1 增至 3**，最终四个完整页面都组合、布局并订阅状态。页面工作门控没有消除组合/布局/状态订阅成本。第十三轮 `b19c1e0` 又增加一套固定 220ms 滚动实现。 | 删除递增半径函数及调用，恢复固定 1；两个 motion 文件恢复为与 ac051fc 完全相同，删除重复 220ms 算法。相邻页用原版 page 动画，远距离按原版 `320+55*(页距-1)` ms 配置再服从动画缩放。保留手势、取消所有权、短暂藏馆/库退场保留、归位两帧后开始**数据刷新**；这两帧不暂停绘制。风险是远距离配置时长增加、远页重进需首次组合。 |
| 首页最近播放 | 最新 `HomeScreen` 使用具备请求身份的挂起恢复流程，`data/local/LocalPlaybackLookup` 查找保存队列并保留选中歌曲在删失文件后的正确位置。 | 我们仍是 `onClick → playSession → viewModelScope.launch → playStored`；launch 默认先跑 Main，`associateBy`、整队列匹配和 `any` 可在播放器打开时争 Main，且 UI 先打开、恢复尚未确认。另有 Navidrome provenance `server:<id>` 与 Home `navidrome:<id>` 比较不一致，真实 `NAVIDROME:server:<id>:<remote>` 歌单被误判，导致最近记录不显示或拒绝恢复。 | 局部采用最新的等待与查找规则；纯来源/队列投影用 Default，返回后检查页面、账号、音源、播放器请求身份，再操作播放器。仅在 Home 投影来源 key，校验真实歌单与队列属于同服务器，保存格式不动，补5项行为用例。保留 Navidrome/各平台及现有 PlayerController 接口。选中歌曲丢失时提示，不再错误夹到另一曲；慢网络下 Home 等待更久，但可取消。没有搬入最新 QQ 权限/播放器接口整套改造。 |
| 搜索列表、分页 | 最新 `SearchResultsContent` 的 `autoLoadedCount` 每种显示长度自动分页一次，空过滤页保留手动下一页；另有详情返回滚位、跨平台收藏身份等功能更新。 | 仍是旧底部 item `LaunchedEffect(..., error)` 重挂触发加载；过滤后数量被当作是否还有页的依据。列表重挂或出错恢复时可额外拉取，过滤空页丢下一页入口。此旧问题来自基底，并非全部由我们新增。 | 移植按长度防重复与交互/错误检查；用现有 `CatalogPage` 保存原始 provider cursor，过滤不改变 cursor。保留 Navidrome search3、服务器/插件账号隔离及旧收藏契约，不整包引入最新 QQ identity 模型。空页手动继续，避免自动连拉。 |
| 首页/每日/私人雷达封面 | 最新保持可见封面 Coil 请求、CD 封面及有界拼墙；没有整份 Navidrome 推荐预取。`Artwork.kt`、`PlayerArtworkPrefetch.kt`、`CoverAmbientGlass.kt` 从 v1.0.27 到最新未变。 | `0ebed87` 加入 `HomeViewModel.init → recommendations → prefetchNavidromeArtwork` 及 `DailyRecommendationViewModel.load → prefetchArtwork`：为整表去重 URL 各建 async，360px 解码；每日页另有 Semaphore(4)，首页靠全局 interceptor 限并发。VM 存活时离开首页仍可能继续。两条与可见封面/拼墙争调度、解码和内存，Coil 可能合并部分请求，不能断言重复 HTTP 数。 | 删除两条完整预取、Job、图片相关注入/import。保留推荐数据、路由、CD、拼墙和可见封面加载。列表滚动按需请求，冷封面可能较晚出现。保留现有 Navidrome 稳定缓存 key、IO fetch/Default decode 与用户封面缓存设置。 |
| 列表/本地库 | 最新新增 `LocalCatalogCache` 的权限、卷/generation、Mutex、60 秒快照共享；`LibraryViewModel` 在 Default 构造 `localLibraryContent`，整套本地专辑/歌手与扫描设置更新。 | 仍是旧本地模型，但我们已有 `MusicRepository` 60秒+Mutex 进程扫描缓存，`projectLocalLibraryAlbums/Artists`、`LibraryPlaylistProjection.flowOn(Default)`、首页 recent 的 mapLatest/Default。不能说我们连共享缓存都没有。 | 保留我们已有后台投影，不退回 Main。最新版权限/卷失效、扫描设置、详情/目录模型联动尚未整包移植：会改变功能和数据契约，需要单独端到端验证。不是把旧实现说成最新版。 |
| 歌单列表/本地拼墙 | 最新 `PlaylistWallPreparation.loadLocalPlaylistWallCovers` 在 Default 按每批4图处理至多17张真实封面；验证本地封面可读性，过滤移除/失败项，分离搜索与浏览标题状态。最新部分歌单预热仍 `songs.take(16)`。 | 普通歌单仍用 `LazyColumn`、稳定 key/contentType；没有本地图库新模型。我们的 Navidrome 推荐预取扩大了原来有界封面工作量（已删）。 | 未整包迁入本地扫描/墙模型，避免破坏现有各音源歌单。原有有界封面准备仍保留，也仍有解码/GPU 成本。没有给歌单/搜索/库列表加固定帧率门槛。 |
| 背景、拼图 | `HomeFlowBackground`、`RecommendationMosaicCache` 自 v1.0.27 至最新相同；缓存 IO 读取、Default 合图原本已有。原版流动背景保留28ms固定等待。 | 我们已删除28ms等待，`withFrameNanos` 更新；`MosaicPresentation` 为防空白，合图未解码前仍留瓦片，短时存在两组图层。原有 root scene、cover、popup 多层捕获不可统称我们新增。 | 保留系统帧时钟，**不搬回原版28ms限速**，因为违反本轮边界。保留防空白交接，承认瓦片/合图过渡仍会短时占额外内存。没有声称背景零重复录制。 |
| 个性化玻璃 | `DemoLiquidGlass`、`GlassOpticsAndBackdrop`、chrome 光学/history 自 v1.0.27 至最新版未变，没有“最新版新换轻玻璃”的证据。 | 我们保留核心并增加材质参数投影、深色半透明滑块/底栏等；GPU history、几何映射、滤镜均可能重。 | 保留测试人员要求的个性化玻璃和已确认外观。不把它偷偷改成纯底色；尚未测出其设备 GPU 成本。 |
| 毛玻璃（BASIC） | 原版缺少我们后来增加的 BASIC 20dp 独立采样链，不能机械删回原版。 | 第八至十轮新增 `frostedGlass → observeGlassGeometry → mappingCache.read → layer.record/RenderEffect`；第十轮加 `GlassBackgroundSurface → SharedFrostedBackdrop.prepare` 全场景共享模糊，但每卡仍先建局部层，缩放/错切回局部原尺寸模糊。 | 共享场景纹理宽高/模糊半径均为0.5，消费端逆缩放还原；共享成功不再先建每卡局部 layer/effect，非共享路径按需分配。1080×2400、60px 半径：1320×2640→660×1320，理论 RGBA 13,939,200→3,484,800 字节，**不是设备内存实测**。保留磨砂/底色/边缘/噪点与 fallback。像素量降低不降低帧率；细边可能更软，须真机看图。 |
| 抽屉音源图标 | 最新一般资源 painter 路径；原版 launcher/资源更换不适合直接覆盖我们的品牌及 adaptive 兜底。 | 第十二轮 `MusicSourceResourceImage → remember → loadMusicSourceArtwork` 同步 XML 解析、bitmap 解码、adaptive Drawable 栅格化；原先每个挂载点各解一次。 | 保留 adaptive 与 Generic fallback，成功资源按弱 Resources/Theme、Configuration副本、ID/adaptive 标志共享缓存，每主题上限32。为不引入首次占位图闪换，首次解码仍同步；只消除相同资源反复挂载的重复工作。 |
| 播放页目录订阅 | 最新 `PlayerCloudPlaylistDialog` 将云端歌单目录订阅集中到实际弹窗。 | 仍由播放页直接订阅若干平台目录；PlayerController 仍在 Main 整批修改队列、操作 Media3。 | 没有迁入整套跨平台收藏/目录 API；仍是未消除重活。播放 API 必须按线程约束执行，后台队列查找不代表播放队列写入也已后台化。 |
| 开发消融探针 | 原版切页实现不含我们的旧 `PAGER` 动画消融。 | 第十轮历史设备参数可选 `ablation PAGER`，第十三轮切页算法内检查；恢复原版后继续保留枚举会成为静默无效参数。 | 删除孤立的 `RenderAblation.Factor.PAGER`，旧参数会明确失败，避免错误性能结论；其余消融与测试人员要求的设置帧率显示开关均保留。第十轮文档是历史记录，不代表本轮仍支持该参数。 |

## 归因边界与没删掉的成本

以上新增工作量有代码/历史依据，不能单凭静态审计宣布它们就是测试人员设备卡顿的全部元凶。没有 CPU/GPU trace，不能将本轮纹理像素减少换算为帧时间或 APK 减少。

仍保留：原版当前封面派生/相邻曲预热与其设置、有界拼墙、个性化折射/history、root/cover/popup 录制、毛玻璃非共享局部滤镜、首次图标同步解码、Main 播放队列操作，以及相邻页首次组合/布局。这些均可能贡献实际卡顿。复杂度来自原版还是我们，均应按实测继续定位；本轮优先移除确定由我们扩大的全页/整表工作。

还保留后期有效减负：第十四轮日历/月投影后台化、首页/库账号隔离、本地缓存先显、归位后后台刷新、Coil 工作线程设置。没有回退 Navidrome 数据源，也没有把最新原版与已定功能冲突的改动整包合入。

# 第十七轮 Compose 性能依据与小改核对

基底为 `d8536ba`。本页记录可在源码/缓存中复核的依据；最终离线测试、Android 编译、切页和玻璃改动以 [README.md](README.md) 为准。没有真机 composition tracing、GPU/FrameMetrics 采样，不能将这些结构调整写成“满帧”或“已经不闪”。

## 官方资料与获取限制

2026-12-11 尝试直接获取以下两篇 Android Developers 官方文档，命令均为 `curl -L --max-time 25 --silent --show-error <URL>`；两次均返回退出码 `6`、`Could not resolve host: developer.android.com`。未取得本轮在线正文，本地也没有找到这两篇官方网页缓存；不能声称完成了在线原文核读。以下列出已知官方主题及其对应实现，供外层联网核对，不伪造引用或更新时间。

| 官方资料 | 本轮对应做法与可复核证据 |
| --- | --- |
| [Follow best practices](https://developer.android.com/develop/ui/compose/performance/bestpractices)（减少重复计算、稳定 Lazy key、延迟状态读取） | 现有搜索、专辑排序/筛选、藏馆歌曲映射已用 `remember`；保留业务稳定 key。切页每帧视觉值在 `graphicsLayer`/绘制阶段读取，主报告说明实际改动。没有新增逐帧全列表投影。 |
| [Lists and grids](https://developer.android.com/develop/ui/compose/lists)（Item keys、Content types） | 目录歌手链接、音源元数据、专辑网格、歌手选择与藏馆歌曲墙补 `contentType`。各音源的 `stableKey` 和已有播放索引不改。 |
| [Optimize performance for images](https://developer.android.com/develop/ui/compose/graphics/images/optimization)（按显示所需尺寸加载） | 此链接为额外官方参考入口，本轮未能在线获取。普通 `ArtworkImage` 已用带布局约束的 Coil `AsyncImage`；首批歌单封面预热由固定 160 px 改为实际 52 dp 行封面的密度像素。 |

Coil 是独立图片库，不是 Compose 官方文档。其 [Compose 文档](https://coil-kt.github.io/coil/compose/) 仅列作库的参考入口，未声称本轮成功在线读取。对现有依赖的本地验证是 `javap -c -p` 检查缓存 `coil-compose-core/jars/classes.jar`：`AsyncImageKt` 调用 `requestOfWithSizeResolver`，`UtilsKt.rememberSizeResolver` 为普通 Crop/Fit 路径创建 `ConstraintsSizeResolver`，只有 `ContentScale.None` 使用 ORIGINAL。`ArtworkImage` 的普通列表默认是 Crop 且没有强制 ORIGINAL，不能把这一批已受显示约束的图片误报为“原来全按原图解码”。

## 实际小改

| 文件 | 改动与边界 |
| --- | --- |
| `ui/screens/catalog/CatalogScreens.kt` | 歌手链接与音源说明使用不同内容类型；专辑 LazyGrid 使用 `catalog_album`。专辑类型在网格/列表切换时保持同一值，保留原 `movableContentOf` 图片和切换动效，不因这次优化重置它。 |
| `ui/screens/catalog/CatalogArtistPicker.kt` | 选择歌手的 LazyColumn 标明 `catalog_artist_choice`；保留 `CatalogArtist.stableKey`、点击/弹层交接与 44 dp 图片。 |
| `ui/screens/home/HomeListeningWallSongGallery.kt` | 原先以首首歌业务 key 标识的歌曲墙行继续保持该 key；按 `row.size` 区分完整行与末尾短行，避免把不同子项数量的 Layout 当作同种可复用内容。 |
| `ui/screens/playlist/PlaylistDetailChrome.kt` | 首 16 首歌的预热继续先取窗口再去重；目标为共用 `MusicListRowMetrics.ArtworkSize` 的 52 dp 实际像素，限制在 1..512 px。密度变更会更新预热请求。没有缩减拼墙/播放大封面，也没有扩成全歌单预取。 |
| `ui/screens/home/HomeListeningReadModel.kt` / `HomeListeningWall.kt` | 在已有 ViewModel 内保存上一份已完成的 `HomeListeningDays` 内存快照。页面释放后再次挂载只 peek 相同日期/已知筛选的旧引用，避免旅行中先把已读日历清空。原月查询缓存仍由各 composition 独立持有，避免新增共享查询并发。未激活时仍不 collect、不读盘、不初始化回听；冷无快照或日期/已知筛选不匹配时仍只能占位。 |
| `UnifiedPlaylistSection.kt` / `SettingsNavigationHeader.kt` / `ArchiveRecordsChrome.kt` | 仅在音乐库歌单行封面/文字列/音源标识/箭头、设置标题文字与藏馆标题文字接入根页前景淡入淡出。歌单行父 Row 不包透明层，菜单 `GlassIconButton`、行外玻璃分组和标题旁玻璃按钮的材质不随整页透明度变淡；默认非根页或停稳 alpha 为 1 时 helper 不创建透明画布层。没有向全局 `SongText` 或每个文字重复加层。200 ms 过渡期间可见的几个前景叶块仍有 saveLayer/合成成本，实际 GPU 耗时未测得。 |

没有为了这些小改增加依赖、图片库或预热框架。日历快照新增两项 JVM 回归：重挂 peek 不增加查询次数且隔离日期/筛选；取消替换保留已完成投影、显式清空覆盖旧快照。编译检查和完整 JVM 回归纳入主报告；`git diff --check` 已做。内容类型能减少不兼容的组合复用，但实际收益、重组次数和帧耗时仍为 **未测得**。

## 已有热路径策略及保留范围

- 普通列表：搜索本地/在线歌曲、歌手/专辑、每日推荐、歌单、音乐库和藏馆核心列表已有稳定 key / 适当 `contentType`，保留原实现。缓存原数据和封面保留，不为了更换内容类型清空列表。
- 图片：`ArtworkImage` 的普通请求随显示约束；播放器准备按屏宽/缩略图分别处理；拼墙通过 `playlistWallArtworkRequest(..., sizePx)` 明确传入显示尺寸；小型玻璃扩散图是 192 px。未把播放器/拼墙一律限制成小封面。
- 启动：`SongguoMusicApp` 现有图片配置在 IO 协程读取，播放器图使用 `dagger.Lazy` 并在 `Application.onCreate()` 后 post 恢复；没有新增阻塞首帧的全局预热。仅凭 post 不能证明真实首帧已完成。
- 重型场景预热：`PrepareImmersiveEnvironment` 现有首页静止且 Activity RESUMED 后等待 1,200 ms 再预热 WebView 环境，路由/生命周期变化会取消；本轮不扩预热范围。歌单首 16 封面预热仅修正尺寸；已有根 Pager 图片门控仍抑制切页运动中新请求、未开始解码和结果交付。
- 根页：主线修正“运动时延迟挂载新邻页”的空页来源，点按远页前准备页面；日历重挂优先取 VM 已完成快照，数据刷新仍等停稳。不新增全页网络刷新或全页解码预取。首次启动从未读过的页面内容仍可能占位，不能把“挂载完成”写成真实数据和封面全都就绪。具体实现/失败边界以主报告为准。

预热不能替代真机启动和切页测量。没有生成或声称验证 Baseline Profile；没有测得冷启动、点击到稳定时间、缓存命中率或预热收益。所有可见滚动/页面动画仍依靠系统显示帧时钟；没有给列表、推荐、雷达、搜索或根切页增加固定低帧率。

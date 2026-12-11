# 第十四轮切页热路径核对

基底：`b19c1e0`。本文件记录静态调用链定位与针对性 JVM 回归；没有连接真机，没有 Perfetto trace，也没有在沙箱构建 APK。不能把这里的代码证据解释成已经测出真机卡顿根因或已经保证切页顺滑。

## 定位依据与本轮修改

先读 `docs/round13/README.md`，对照其“精确归位两帧后刷新”、后台歌单投影和既有采样入口，继续沿四页实际入口排查。发现第十三轮仍遗漏两条会在切入/预组合或后台结果返回时执行的 Main CPU 路径：

1. `AppRoot → RootArchivePage/MusicTimeArchiveScreen → HomeArchiveCoverCalendar/ArchiveListeningCurve → LaunchedEffect → cache.merge`。`LaunchedEffect` 默认运行于 Compose 的 Main 上下文。旧实现同步复制整个已读 map/set，逐日覆盖窗口，遍历新 payload。封面日历可一次纳入相邻多月；网络或 Room 已经在后台不代表返回后的投影也在后台。
2. `HomeScreen → rememberHomeListeningDays → HomeListeningMonthCache.refresh`。原 `calendarDays` 查询在 IO，但返回调用者后又在 Main `groupBy`，以及通过 `HomeListeningDays` 构造时 `flatten` 全部已缓存月份。

本轮最小修复：

- 把两份完全相同的日历窗口合并算法合成 `ArchiveCalendarCache<T>`。复制 map/set、逐日清旧覆盖标记、遍历 payload 均在 `Dispatchers.Default`。原封面/曲线只改变元素类型和取日期方法，窗口裁剪、保留窗口外旧值、已读空日和未读日区别、重复日期最后一条覆盖的规则相同。
- 两个 Compose 调用点保留当前完成缓存，后台合并完成才发布；`LaunchedEffect` 同时以 snapshot、筛选条件、firstWeek、today 为 key。新窗口/音源筛选/日期使旧协程取消，`withContext` 的取消检查阻止旧结果回写。后台只读已有不可变显示快照并构建新 map/set，不从后台读取 Compose 状态或可变账号容器。
- 月度 read model 的结果分组与 `HomeListeningDays` 的列表展开移到 Default；Main 仅操作最多 12 个月的索引。先构建候选索引与完成投影，成功返回 Main 后一起提交；取消的构建不把未发布的月份标成已加载，后续同一请求仍能重新读取。
- 未改变根页面动画、导航架构、网络协议、封面 URL、缓存有效期或玻璃配方。`RootPagerTapAlignment.kt` 中 `RootTabSlideMillis = 220` 保持不变，仍由动画速度和系统动画时钟缩放。

重复实现删除证据：原两个 private cache 类只在所属文件使用，全仓源码引用搜索后，所有调用点改用新泛型实现；未改模型、序列化字段或反射入口。它们既不在 Manifest/XML 中出现，也没有 Compose 入口、JS bridge、导航路由或反射名称；只合并普通内存数据投影。没有把删除这些代码说成切页必然顺滑的保证。

## 四页逐项核对

以下“核对”均为源码入口/线程检查；“保留”描述现有行为，不把第十三轮已有保护冒充本轮新增修复。

| 页面 | 网络与本地缓存 | 封面 | 列表/数据投影 | 毛玻璃与绘制 |
| --- | --- | --- | --- | --- |
| 主页 | `HomeScreen.dataWorkActive` 接 `rememberRootPageDataWorkPage`，精确归位两帧后才放行插件/网易恢复检查。`HomeViewModel` 隐藏时 `cachedHomeSnapshot` 只恢复匹配插件 id/scope/contentHash 的本地快照，显示现有卡片后后台刷新。Navidrome `recommendations` 明确 `withContext(IO)`，内置推荐恢复和 HTTP 在仓库后台路径；它们的启动观察者可能已在运行，不是点击回调同步等待网络。 | 共用 Coil loader 的 fetch=IO、decode=Default；Navidrome 预取 launch(IO)。私人雷达预备受可见、窗口焦点、RESUMED、滚动状态限制，并延迟两帧+350ms；实际 fetch/decode仍走共用 loader。没有在点击中加入 bitmap 解码。 | 第十三轮最近队列完整投影已在 Default；本轮补掉月度查询返回后的 groupBy/flatten Main 工作。主页四个推荐卡片的少量选择和可见模块计算仍属于 UI 组合，不声称 Main 上已完全没有任何集合操作。 | `ProgressivePagerMotion` 在滚动期间关闭装饰性运动；保留背景层、滤镜和几何缓存。没有新增 CPU bitmap 模糊、没有在 tab callback 重建毛玻璃配置。Compose 组合/布局/绘制仍必须在 Main。 |
| 音乐库 | `MineScreen/ModularMineScreen.dataWorkActive` 同样在归位两帧后放行；预组合可恢复账号本地歌单，不启动 HTTP/插件。账号 id 改变会取消旧目录任务；请求仍保留账号/epoch 约束。 | 继续使用同一 Coil 内存/磁盘缓存和后台 fetch/decode。 | `snapshotFlow → projectLibraryPlaylists().flowOn(Default)` 已完成整批目录合并、排序、最近访问筛选与 stable keys；UI 展示完成投影，scope 与当前账号不匹配时拒绝旧数据。此项没有再次改写。 | 保留 BASIC/玻璃模式及相同共享/局部背景缓存。切页期间仍要计算实际绘制坐标；没有取得设备证据证明全部 GPU 滤波成本已消失。 |
| 藏馆 | `MusicArchiveRepository.day/calendarDays/calendarCovers` 明确 IO，记录变化刷新原有延迟与已完成快照保留。藏馆无切页触发的同步 HTTP；回听仍由显式播放操作启动。 | `ArchiveCalendarArtwork` 仍走现有图片请求/Coil；本轮改的是日期到封面引用的索引，不读像素、不解码。 | 本轮把封面日历和曲线的全窗口缓存合并从 Main 移到 Default，旧完成快照先显示；保留已读空日和未读区别。日曲线/封面结果更新按 effect key 取消，详情与回听原 generation 检查不变。 | `RootArchivePage` 的已录背景、offscreen retention、选中圈与抽屉/input ownership 均保留。没有更改玻璃光学配方；帧上层重录或 GPU 成本尚未实测。 |
| 设置 | 根页只收集本地设置和音乐源 state；进入音乐源详情才浏览/检查服务，进入更新详情才执行更新行为。缓存容量查询原先就在 IO。 | 仍用共用后台封面 loader，没有在设置 tab callback 解码封面。 | `listeningCalendarSources` 名称和配置投影已经 `flowOn(Default)`。设置分类按首次访问准备，现有有界菜单组合保留。 | `BASIC` 毛玻璃与 `LIGHT_REFRACTION` 玻璃均保留，包含第十三轮暗色半透明根滑块；本轮未修改滤镜/着色器/模式持久化。 |

共用图片线程证据：`util/ArtworkImageLoader.kt` 的 `.fetcherCoroutineContext(Dispatchers.IO)`、`.decoderCoroutineContext(Dispatchers.Default)`，旧缓存探测 `withContext(IO)`。`SharedFrostedBackdrop.prepare` 按 plan/尺寸缓存背景 RenderNode；`BackdropBlurEffects` 按半径缓存 RenderEffect，`frostedGlass` 的局部命令按 source/buffer/mapping 判定是否重录。纯平移且满足共享条件时复用场景 blur。几何变化或不满足共享条件仍可能在 Main 更新绘制命令，真正像素滤波由 Android 渲染管线完成；无真机 trace，不能写“切页毛玻璃零重算”或声称满足所有帧预算。

## 回归用例与边界

新增 `Round14CalendarProjectionTest` 五项，交由本轮统一离线检查执行，结果以 `docs/round14/README.md` 和对应 validation 证据为准：

1. 新窗口清理旧行，同时保留窗口外内容、已读空日/未读日、重复日期覆盖行为，旧显示缓存保持不变。
2. 20,000 行 payload 和现有 map 的访问必须离开调用者线程，验证实际生产 `merge` 的执行线程。
3. 后台窗口尚未完成时仍保留旧显示缓存；旧请求取消后不能覆盖新筛选已完成结果。
4. 5,000 行月度结果在后台分组，回到调用者线程发布完成列表。
5. 同一月/日期/变更身份复用完成缓存；筛选身份改变必须重读，已读空日返回 0，未读月份返回 null。

单元测试中的行数是人工输入规模，不是性能分数，不替代 Android 主线程或帧实测。后台任务取消不等于工作线程马上停止，但已取消请求无法发布；窗口保持有界，不新增后台无限循环。

尚未修好/尚未证明：设备上的实际切页卡顿是否由首次组合、Main 布局/绘制、GC、封面上传、滤镜或 GPU 造成，仍需真机采样。此次仅修复能够从实际生产调用链确定的同步列表投影，未尝试无证据地改变视觉配方、冻结全部数据收集或重构四页。

## 实际帧测量

现有入口 `Round9DevicePropertiesTest#round13MeasureRealRootTabTransitions` 和 `tools/verify-round13-device.sh` 保留。它真实点击四个根 tab，记录 `FrameMetrics.TOTAL_DURATION` 平均/最大值、callback drops、点击到 `root_pager_settled_*` 语义被观察的时长，以及归位后 500ms 的帧样本。语义归位观察值包含轮询/accessibility 延迟，500ms 只是采样窗；两者都不等于画面完全定下来。报告的 `visualFullyStableMillis` 已明确要求视频逐帧/Perfetto 验收。

| 场景 | 点击到画面完全定下来 | 平均帧耗时 | 最大帧耗时 |
| --- | --- | --- | --- |
| 主页 | 未测得 | 未测得 | 未测得 |
| 音乐库 | 未测得 | 未测得 | 未测得 |
| 藏馆 | 未测得 | 未测得 | 未测得 |
| 设置 | 未测得 | 未测得 | 未测得 |

220ms 是保留的动画配置时长，不是上述任何一个测量值。未声明 60Hz 或满帧；删死代码可能减少包体/启动负担，实际切页是否更顺取决于切页时 CPU/GPU/内存工作与设备采样结果。

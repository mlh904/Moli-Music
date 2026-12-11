# 第十八轮 Navidrome 融合审查

本文件记录数据层、设置音源管理、聆听记录/藏馆的改动。动画和玻璃恢复证据见同轮总报告。真实 Navidrome 服务器登录、Android Keystore/DataStore 保存、真机网络播放、覆盖升级、帧耗时均 **未测得**；本地 HTTP fixture 不能替代这些验收。

## 功能逐项核对

| 功能 | 状态及代码证据 | 验证范围 |
| --- | --- | --- |
| Navidrome 与内置源同级 | **还在**。`data/model/Models.kt:MusicSource.NAVIDROME`；`ui/screens/mine/MusicSourceSwitcher.kt` 的 `sources.filter { protocolId == "navidrome" }` 生成原 `SourceRow`；`MusicSourceSwitcherViewModel.selectNavidrome()` 保存 `navidrome:<id>`。 | `NavidromeSelectionTest` 保留；真机切换未验。 |
| 名称、API 地址、用户名、密码 | **还在**。`ui/screens/settings/MusicDataSourcesSection.kt:MusicSourceField` 四项；`MusicDataSourcesViewModel.checkAndSave()` 调用 `MusicDataSourceRepository.checkAndSave()`。 | UI 操作、软键盘、真实加密保存未验。 |
| 连上即添加、失败提示 | **还在**。`MusicDataSourceRepository.checkAndSave()` 在 `protocol.checkConnection()` 返回后才加密、执行 DataStore 原子编辑。`MusicSourceProtocol.kt:NavidromeProtocol.request()` 拒绝非 2xx、HTML、无效 status、Subsonic failed；`MusicDataSourcesViewModel` 只在成功返回后显示“连接成功，音乐源已保存”，失败显示“连接服务器失败：…”；取消重新抛出。 | `NavidromeProtocolTest` 原用例保留；新增真实 loopback HTTP 用例覆盖 401、HTML、鉴权失败、取消。没有用 fixture 声称 Android 持久化已测。 |
| 艺人 ID3 | **已改做法**。`NavidromeArtistRecords.kt:navidromeArtistRecords()` 仅发 `getArtists`，解析 `artists.index.artist`；删除专用文件夹筛选和 `getMusicFolders` API。`NavidromeRepository.getArtists()`、`collectionPage()` 接共用艺人目录。 | `Round9DataPropertiesTest.artistsAlwaysUseId3AndPreserveEveryServerId` 保留，改为断言参数为空，300 组 ID3 数据；loopback HTTP 覆盖真实 getArtists 传输。 |
| getSong 采样率 | **还在**。`NavidromeRepository.getSong()` / `resolvePlayback()` 请求真实 `getSong`，经 `Session.song()` → `navidromeAudioFields()`；有效正数 `sampleRate` 优先，`samplingRate` 备用。 | `AudioFileInfoTest`、`Round9AudioPropertiesTest` 保留；loopback getSong fixture 同时返回 48000/44100，断言取 48000。真实服务器媒体信息未验。 |
| 网易云、QQ、酷狗、汽水、本地 | **还在**。`Models.kt:MusicSource`、`MusicSourceSwitcher.kt` 原源行和本地源行；此次不改各平台协议。 | 原各平台 JVM 用例保留；实际登录播放未验。 |
| 每日推荐 | **还在**。`HomeViewModel` 由 `navidrome.activeSource` 加载 `NavidromeRecommendation.DAILY`，`HomeScreen` 只换推荐数据；`DailyRecommendationScreen` 中同一详情 ViewModel 按 source 转给 `navidrome.recommendations()`。`NavidromeRecommendations.kt` 使用真实 getAlbumList2/getAlbum/getRandomSongs 记录，失败不伪造列表。 | 原 `NavidromeRecommendationsTest` / `Round9DataPropertiesTest`、缓存测试保留；UI、实际推荐质量未验。 |
| 私人雷达 | **还在**。同一主界面/详情数据路由为 `RADAR`；`NavidromeRepository.radarPlaylist()`、`syntheticRadarPlaylist()` 与 `PlatformAccountRepository` 的 `__radar__` 分支共用原歌单详情。数据来自 getStarred2、frequent 专辑、随机歌曲。 | 原推荐测试保留；真机未验。不声称等同 Navidrome 不存在的官方每日推荐服务。 |
| 音乐库、艺人/专辑 | **已改做法**。`PlatformAccountRepository.loadCollectionPage()` 的 Navidrome 分支 → `NavidromeRepository.collectionPage()`；`NavidromeCatalogProvider` 加入 `MusicCatalogRepository` 原 provider 注册；歌单加载由 `loadNavidromePlaylists()` / `loadNavidromePlaylistSongs()` 共用原音乐库与歌单详情。统一目录 owner 修复详情误报账号变化。 | 原目录身份测试 + 新增 scope 测试；Android/服务器目录与分页未验。 |
| 藏馆、聆听记录 | **已改做法**。修复既有 `PlayerController` 生成的 `NAVIDROME:<id>` 不被持久化校验接受的问题；`ListeningRecordCodec.isOnlineListeningSource()`、`ListeningHistoryQuery`、`ListeningHistoryReader`、`MusicArchiveCodec`、`MusicArchiveDatabase.LISTENING_EVENT_SOURCE_SQL` 复用原动态源/账号作用域。回听保留原记录账号 hash 给既有播放验证。 | 新增 `NavidromeArchiveIntegrationTest` 四项覆盖 reducer → codec → history → archive 及当天回听首项/后续懒解析项；真实录制、Room 写入、回听未验。生产 SQL 表达式已由 sqlite3 执行 5 项 fixture，见 `navidrome-sql-check.json`。 |
| 抽屉 adaptive-icon 兜底 | **还在**。`ui/components/MusicSourceArtwork.kt` 的 Drawable → Bitmap 兜底；音源使用原 `MusicSourceMark` / `SourceRow`。本子任务未改此逻辑。 | 真机抽屉图标、闪白未验。 |
| 崩溃抓取不露面 | **还在**。`AppCrashDiagnostics` / `LocalCrashExceptionHandler` 保留；本子任务不新增页面、按钮、通知。 | JVM 崩溃记录测试由全局验证汇总；真机未验。 |
| 深浅色切换无白闪（代码层面） | **还在，由主任务复核**。此子任务未改主题切换窗口处理；UI 恢复不得覆盖既有 `MainActivity` / `ui/theme` 切换保护。 | 真机无白闪未测得，不能据此声称已修好。 |
| 底部玻璃按钮滑动 | **由主任务恢复原版并核对**。本子任务不改底栏动画/玻璃参数。 | 真机帧数据与跟手效果未测得。 |

## 撤除与融合清单

- 删除 `NavidromeBrowserSection.kt`（203 行）及 `NavidromeBrowserViewModel.kt`（232 行）独有浏览 UI、返回栈、独有列表/推荐卡/播放收藏控件。功能改走主界面、音乐库、共用艺人/专辑/歌单详情，设置只做数据源管理。
- 删除设置的“浏览与播放”按钮、`MusicDataSourcesState.browsingSource` 和 `browse()`；`SettingsScreen` 同步删除对应实例、返回导航和分支（由界面恢复子任务完成）。
- 删除 `NavidromeFolder`、`getMusicFolders()`、全部 `musicFolderId` 参数与文件夹选择状态；无文件夹浏览 fallback。
- `session()` 不再把 OpenSubsonic 扩展发现作为每次读取的前置条件。仅歌词 `lyrics()` 按需发现 `songLyrics` 扩展，标准 Subsonic 浏览/播放只用标准 API。
- 搜索/目录一页只读取一次 owner，然后映射该页所有艺人/专辑，去掉逐条重新读凭证/解密的重复工作。没有新增依赖、动画或独立功能页。

## 修复与复现逻辑

1. **音乐库艺人/专辑详情必误报账号切换**：旧 `artistReference()` / `albumReference()` 写入复合 `owner(server)` hash，旧 `verifyCatalogOwner()` 却与纯用户名 hash 比较；两个值固定不同。现在 `navidromeCatalogOwner()` 统一用于创建、歌曲目录引用、验证、推荐缓存。`NavidromeCatalogIdentityTest.catalogScopeTracksSavedServerAndAccountButIgnoresDisplayName` 验证作用域随源/地址/凭证/账号变化，显示名不参与。
2. **ping 成功仍无法浏览**：旧 `session()` 无条件先调用 `getOpenSubsonicExtensions`；标准 Subsonic 返回 HTTP 404 会在到达 getArtists/getSong 前失败。现在移除该前置请求。`NavidromeLocalHttpTest.standardSubsonicPingArtistsAndSongDoNotNeedExtensionDiscovery` 的真实 loopback 服务只支持 ping/getArtists/getSong，其余 endpoint 返回 404；生产 HTTP 实现完成三个请求且没有扩展请求。此测试未构造 Android DataStore repository，repo 前置依赖的删除另以代码 diff 为证据。
3. **Navidrome 聆听不能进入藏馆**：`Song.sourceIdentity` / `PlayerController` 已用 `NAVIDROME:<server>`，但 `ListeningRecordCodec` 只接受固定平台/PLUGIN，快照编码校验失败；归档引用解析又只识别 PLUGIN 双层 source。现在沿用原插件来源格式支持 Navidrome，记录/搜索/归档/日历 SQL 都保留 server identity。`NavidromeArchiveIntegrationTest.listeningEventReachesHistoryAndArchiveWithServerAndAccountIntact` 覆盖实际 reducer snapshot 的编码、来源/账号隔离和归档往返。
4. **藏馆回听丢账号导致播放失败**：旧 `HistoryReplayEngine.prepare()` 已识别 Navidrome server，构造 Song 却不带 `dataSourceAccount`；既有 `NavidromeRepository.checkSongOwner()` 会拒绝。现在 `HistoryReplayTrack.accountScope` 接原记录作用域，Navidrome Song 恢复原用户名 hash；缺作用域明确失败，绝不代填当前账号。`archiveReplayRetainsRecordedAccountForFirstAndLazyQueueEntries` 检查首项解析及整日队列后续项均保留 server/remote/account。
5. **带鉴权的封面 URL 进入可移植聆听数据**：原 sanitizer 过滤 token 等长字段名，却不识别 Subsonic 的 u/t/s/p。现在仅对 getCoverArt endpoint 拒绝这些鉴权 query 字段，字段名先用 UTF-8 URLDecode 一次并按 Locale.ROOT 小写，防止 `%75/%74/%73/%70` 绕过；历史/备份不存放这些短期认证封面 URL，公开封面原逻辑保留。代价是藏馆里的 Navidrome 历史封面可显示原占位图，未增加封面代理或新 UI。`authenticatedSubsonicCoverIsOmittedFromPortableHistoryMetadata` 的原测试项扩展覆盖普通/编码/大小写字段名和公共 URL 保留。
6. **可选封面读取吞掉协程取消**：旧 `platformPlaylists()` 两处 `runCatching` 把封面/我喜欢封面读取时的 `CancellationException` 当成普通失败。现在两处共用 `optionalPlaylistCover()`，取消直接重新抛出，其余异常仍回退空封面，不伪造歌单或收藏内容。`NavidromeLocalHttpTest.cancellingActualPendingHttpRemainsCoroutineCancellation` 原测试项增加可选封面取消同一异常对象传播、普通错误为空封面的断言，测试项总数不变。

## 验证与边界

- 本子任务新增 8 个 JVM `@Test`：目录作用域 1、loopback HTTP 3、藏馆整合 4。保留原 ID3 属性测试并删掉其已撤除的 folder 参数分支；无删除 Navidrome 原有测试。全项目最终测试数、结果由同轮总报告记录，不能在这里把“已写测试”当作“已通过”。
- Loopback 服务是 JVM ServerSocket 真正收发 HTTP，使用生产 OkHttp 异步请求；只用虚构账号、本机临时端口，不访问用户服务器。测试覆盖 HTTP 错误即便 body 为 ok 也失败、HTML 不假成功、Subsonic failed 不假成功、pending HTTP 取消仍为 `CancellationException`。
- `MusicDataSourcesViewModel`、`NavidromeRepository`、推荐重试、`ListeningHistoryReplay`/`HistoryReplayEngine` 对 coroutine 取消均保留重新抛出；保存发生在真实成功 ping 之后。没有吞错误然后返回假列表/假成功的新增路径。
- **旧队列/历史兼容风险未迁移**：旧队列保留 `dataSourceAccount` 的用户名 hash，因此播放账号校验兼容；不同已配置 sourceId 的同用户名由 `sourceIdentity` 中 server ID 隔离。但若编辑**同一个 sourceId** 的 API 地址使其指向另一服务器且沿用同一用户名，旧队列/历史的用户名 hash 无法识别服务器已更换，旧 remoteId 可能被提交给新服务器。此轮未扩大存量数据迁移，应重新从音乐库打开对应歌曲；该编辑/覆盖升级路径真实行为未验，不能宣称旧队列/历史在此条件下已隔离。
- **目录刷新**：旧纯用户名 scope 的艺人/专辑缓存引用可能提示重新打开，刷新会生成统一 scope 的新引用。目录 scope 包含 sourceId、地址、加密凭证及用户名，编辑保存会重新加密；即使仅修改显示名，也可能因密文变化而使旧目录缓存失效并重新读取。这是缓存换代，不删除用户歌曲/归档。
- **旧备份边界**：此前已经存入认证封面 URL 的手工/历史备份，现在会因 `validateBackup()` / `MusicArchiveCodec.validateTrack()` 比较 sanitizer 结果而被明确拒绝；此轮不自动迁移这些旧备份，也不悄悄保留认证地址。App 正常路径生成的 Navidrome 聆听记录此前受来源校验问题阻断；不能据此保证不存在其他导入/历史数据。真实旧备份导入与覆盖升级未验。
- 标准 API 的 getArtists/getSong loopback 可用不证明音频 Media3 解码、远程网络、Android Keystore、UI 页面或全功能已过；真实音频播放、账号编辑删除后缓存刷新、Navidrome 服务器权限与大量目录分页均待真机验。
- 未编 APK；APK 字节数/SHA256、R8 候选大小、真实帧耗时均未测得。此处不作性能倍数和“已不闪白”的结论。

# 第十八轮：原版动画玻璃与 Navidrome 融合

基底为第十七轮本地提交 `2b49e5aedcfc1e19a803dc3d59c1a598e1348a20`，参考原版 v1.0.29 / `ac051fc9d06412c5238e444256f8c22f0ab0aefd`（`/tmp/Songguo-SONG-latest`）。本轮恢复原版视觉实现，保留所需数据接入与既有正确性修复；没有新增产品功能、依赖或动画。

**离线 JVM：136 项通过，0 失败、0 错误、0 跳过；Android 主代码和仪器测试代码编译通过。设备测试未执行。未运行 assembleDebug，未生成交付 APK。** 真机闪白、滑动跟手与帧耗时均未验，不能据编译或 JVM 结果认定达到平均 16.6 ms、满帧或已经不闪白。

## 撤回了什么，恢复了什么

| 范围 | 撤回后来实现 | 恢复的原版做法／保留的最小耦合 |
| --- | --- | --- |
| 根分页 | 额外页面准备半径、切页数据工作门控、前景淡出、滑动时停录材质 | 原版 `ProgressivePagerMotion`、`RootPagerTapAlignment`、`RootArchiveRetention`、`AppRoot` 分页与藏馆延迟挂载路径 |
| 玻璃与底部按钮 | `RetainedGlassMapping`、全局 frosted backdrop/material、全局 BASIC 选择、透明度投影、强制深色选中体 | 原版捕获、光学、背景和 `SongChrome*Material/NavigationLens`；保留原版按压、拖动、胶囊形变及分页跟随 |
| 列表、封面、背景 | 自加前景覆盖、封面门控拦截器、首页 Mosaic 动态图片交接 | 原版逐项入场、列表玻璃、封面墙准备、封面进入和返回、首页与沉浸背景 |
| 音源抽屉 | 自加三态列表、动态高度、重建列表状态策略 | 原版完整／紧凑卡、固定本地行、滚动与手势；Navidrome 只增加原版 `SourceRow` 的数据分支，继续用统一关闭回调 |
| 本地库 | 后加 Tab、chip、网格、屏内下钻 UI | 原版音乐库分类和列表详情；本地专辑、艺人用原版统一行及详情路由，恢复最近访问记录 |
| 设置、播放器 | 帧数开关、全局玻璃／毛玻璃选择、缓存容量／并发／统计专用 UI、播放过渡选择、播放器额外文件信息行、Navidrome 独立浏览页 | 原版设置布局、展开与玻璃；音乐数据源管理占用原管理位置，浏览复用音乐库／目录／歌单；协议音质信息仍保留 |
| 图片加载 | 可调缓存／并发配置包装、启动订阅、滑动期间加载门控、缓存统计清理死代码 | 原版 Coil 单例与请求队列，保留现有 Subsonic 稳定缓存键及缓存正确性修复 |

个性化玻璃按原版保留 `GlassTuningViewModel`、`GlassConfig` 与 `LocalGlassConfiguration` 的读取和渲染，撤回全局材质替换。**原版 ac051fc 本身已无玻璃参数编辑 UI，本轮也没有保留或增加这类编辑入口**；原有背景、文字颜色、动画速率设置仍在。原版播放器菜单内部 `PlayerMenuMaterialMode.BASIC` 分支没有误删，但全局偏好固定回原版 DEFAULT。

原版自动请求高刷新率的 `MotionFrameRate` / `WindowRefreshRateController` 及原版装饰采样继续保留：28 ms 背景／光晕采样、33.3 ms 颜色分析提交、沉浸背景约 30 ms 提交。这些是原版实现，不是本轮自设的分页、列表或玻璃降帧开关；本轮未再设计一套帧率策略。

逐项差异与签名适配见 [组件审计](components-audit.md)、[页面审计](screens-audit.md)。[源码审计](source-audit.json) 列出全部生产删改文件及哈希：263 个现存视觉文件中 186 个与原版逐字节一致，其中 44 个是本轮从基底改回一致；其余包含 Navidrome、本地数据契约、既有崩溃和主题防护，不能称整个 UI 目录逐字节等同原版。`DemoLiquidGlass` 仅清理原版末尾多余空白。

## Navidrome 怎么融合

Navidrome（Subsonic）继续与网易云、QQ、酷狗、汽水、本地同级。设置仍为名称、API 地址、用户名、密码；生产 `NavidromeProtocol` 使用真实 HTTP，先成功 ping，再加密并原子保存。非 2xx、HTML、Subsonic failed、无效响应与网络错误均显示“连接服务器失败：…”，不会写成连接成功。

艺人统一使用 `getArtists` 的 ID3 `artists.index.artist`，删除 `getMusicFolders`／文件夹筛选和独立 Navidrome 浏览器；专辑、艺人、歌单、搜索和播放沿原有音乐库与 Catalog 数据接口接入原版界面。`getSong` 的有效正数 `sampleRate` 优先，`samplingRate` 备用。

每日推荐沿用当前服务器的 newest 专辑、随机歌曲；私人雷达沿用 starred、frequent 专辑和随机歌曲组合。这是已有协议投影，不冒称服务端存在专用每日推荐或雷达 API。原版卡片、详情、列表和动画继续使用。藏馆接收带服务器和账号作用域的真实聆听事件，回听通过原有播放器解析路径。

## 修复的 bug 与证据

| 问题与复现逻辑 | 本轮修复 | 证据 |
| --- | --- | --- |
| 目录生成复合作用域，验证却比用户名 hash，正常艺人／专辑也会被判账号切换 | 引用、验证、推荐缓存共用 `navidromeCatalogOwner`，每页只读取一次 owner | `NavidromeRepository.kt`、`data/remote/catalog/NavidromeCatalogProvider.kt`；`NavidromeCatalogIdentityTest` |
| 标准 Subsonic 浏览／播放先请求 OpenSubsonic 扩展，未支持扩展会阻断基础功能 | 会话不再以扩展发现为前置；歌词按需发现 | `NavidromeRepository.session/lyrics`；`NavidromeLocalHttpTest` 标准 ping／getArtists／getSong 请求 |
| `NAVIDROME:<sourceId>` 被聆听 codec／归档拒绝，SQL 对动态 source 截断错误 | 与动态插件源一样保留服务器作用域；SQL 正确解析含多冒号 remoteId | `ListeningRecordCodec.kt`、`MusicArchiveCodec.kt`、`MusicArchiveDatabase.kt`；`NavidromeArchiveIntegrationTest`、[5 项 SQLite fixture](navidrome-sql-check.json) |
| 归档回听丢弃记录的账号，可能借用当前账号 | `HistoryReplayTrack.accountScope` 经首次与惰性队列传递；缺少作用域时明确失败 | `ListeningHistoryReader.kt`、`ListeningHistoryReplay.kt`、`HistoryReplayEngine.kt`；`NavidromeArchiveIntegrationTest` |
| 便携历史封面可携带 Subsonic u/t/s/p；百分号编码字段能绕过原始字段比较 | 过滤 getCoverArt 认证查询，先 UTF-8 解码 query key 再比较（含大小写） | `ListeningRecordCodec.sanitizeMetadata`；同一 archive 用例覆盖普通及 `%75/%74/%73/%70` 字段 |
| 可选歌单／收藏封面的 runCatching 吞取消 | 共用 optional cover 处理，取消原样重抛，普通封面失败仍允许无图行 | `NavidromeRepository.platformPlaylists/optionalPlaylistCover`；`NavidromeLocalHttpTest` 扩展取消与普通失败断言 |
| 本地／普通歌单刷新或搜索后，屏幕下标与 VM 最新列表不一致，可能点播错歌 | 播放使用当前显示歌曲快照和对应原始下标 | `LibraryScreen.kt`、`PlaylistViewModel.kt`；`LocalLibraryIntegrationTest` 搜索下标用例 |
| 本地详情恢复原版后缺少访问记录，专辑、艺人不会进入“最近” | 补回原版 history 写入及每个导航状态只记一次的接线 | `LibraryViewModel.kt`、`LibraryPlaylistProjection.kt`；编译验证，真实 DataStore／重建行为未验 |
| 本地专辑／歌手未授权时误显示空收藏，缺少当前页授权入口 | 复用原版权限申请和统一空态按钮，授权后刷新既有本地列表 | `ModularMineScreen.kt`、`LocalAudioPermission.kt`；设备权限对话框未验 |
| 恢复原版 Pager 时移除测量 tag，保留的设备帧测试会一直等待 | 仅补回非视觉 settled 语义，保持原版分页算法与动画 | `AppRoot.kt` 的 Pager semantics；`Round9DevicePropertiesTest` 编译验证，设备执行未验 |

Subsonic HTTP 用例走生产 OkHttp 对本地 loopback HTTP 服务，并验证 HTTP 401、HTML、鉴权失败和待处理请求取消；它不能替代真实 Navidrome 服务器或 Android Keystore 验收。详见 [Navidrome 审计](navidrome-audit.md)。

## 功能逐条核对

下列“还在／已改做法”是入口与代码契约核对，真机功能未验另列，不将代码存在等同真机验收。

| 功能 | 状态 | 证据（路径位于 `app/src/main/java/com/songguomusic/app/`） |
| --- | --- | --- |
| Navidrome 同级音源 | 还在；抽屉改回原版行，真机未验 | `ui/screens/mine/MusicSourceSwitcher.kt`、`SourceSwitcherRows.kt`、`MusicSourceSwitcherViewModel.kt`；`NavidromeSelectionTest` |
| 名称／API／用户名／密码、连通性成功后添加、失败提示 | 还在；远程服务器与持久化未验 | `ui/screens/settings/MusicDataSourcesSection.kt`、`MusicDataSourcesViewModel.kt`、`data/sources/MusicDataSourceRepository.kt`、`MusicSourceProtocol.kt`；协议与 HTTP 用例 |
| getArtists ID3 | 已改做法；只用 ID3，真机大库未验 | `data/sources/NavidromeArtistRecords.kt`、`NavidromeRepository.collectionPage`；`Round9DataPropertiesTest`、HTTP 用例 |
| getSong 采样率优先级 | 还在；sampleRate 优先、samplingRate 备用 | `NavidromeRepository.navidromeAudioFields`；`AudioFileInfoTest`、`Round9AudioPropertiesTest`、HTTP 用例 |
| 网易云 | 还在；账号登录、网络与播放未验 | `data/remote/NeteaseAccountRepository.kt`、原版抽屉 builtin 行 |
| QQ | 还在；账号登录、权益、播放未验 | `data/remote/PlatformAccountRepository.kt` 的 QQ 分支、原版抽屉 builtin 行 |
| 酷狗 | 还在；账号登录、网络与播放未验 | 同 repository 的 KUGOU 分支、原版抽屉 builtin 行 |
| 汽水 | 还在；账号登录、网络与播放未验 | 同 repository 的 QISHUI 分支、原版抽屉 builtin 行 |
| 本地 | 已改做法；全部歌曲／专辑／艺人接原版库和详情，权限及真机 MediaStore 未验 | `ui/screens/library/LibraryScreen.kt`、`LibraryViewModel.kt`、`LocalLibraryProjection.kt`、`ui/screens/mine/LibraryPlaylistProjection.kt`；3 项本地库用例 |
| 每日推荐 | 还在；Navidrome 换数据，恢复原版卡片／详情，远程未验 | `ui/screens/home/HomeScreen.kt`、`HomeViewModel.kt`、`DailyRecommendationScreen.kt`、`data/sources/NavidromeRecommendations.kt` |
| 私人雷达 | 还在；独立 RADAR 数据及原版卡片／详情，远程未验 | 同上；`ui/motion/SurfaceAndPageMotion.kt` 的 RADAR 来源标识；推荐与来源回归用例 |
| 音乐库 | 已改做法；Navidrome／本地接原版分类、统一行和 Catalog，真机未验 | `ui/screens/mine/MineViewModel.kt`、`ModularMineScreen.kt`、`ui/screens/catalog/`、`data/remote/catalog/NavidromeCatalogProvider.kt` |
| 藏馆 | 还在；UI 恢复原版，修复 Navidrome 记录／回听接线，真实数据库与播放未验 | `ui/components/chrome/RootArchivePage.kt`、`ui/screens/home/MusicTimeArchiveScreen.kt`、`data/musicarchive/`、`player/history/`；归档集成用例及 SQLite fixture |
| 个性化玻璃 | 已改做法；沿原版配置读取与渲染，原版无编辑 UI，真机未验 | `ui/glass/GlassConfig.kt`、`GlassTuningViewModel.kt` 与基底一致；`ui/AppRoot.kt` 提供 `LocalGlassConfiguration` |
| 抽屉 adaptive-icon 兜底 | 还在；真机抽屉未验 | `ui/components/MusicSourceArtwork.kt` 与基底一致；对应资源测试保留，设备测试仅编译 |
| 崩溃抓取不露面 | 还在；没有增加可见入口，实际崩溃落盘未验 | `diagnostics/AppCrashDiagnostics.kt`、`LocalCrashExceptionHandler.kt`、`CrashReportFormatter.kt` 与基底一致；Application／抽屉操作标记保留 |
| 深浅色切换白闪防护（代码） | 还在；JVM 不透明底色用例通过，真机视觉未验 | Manifest 的 `configChanges=uiMode`、`MainActivity.onConfigurationChanged/updateWindowBackground`、`ui/theme/Theme.kt`、`AppRoot` 不透明根背景；`ModeSwitchPropertiesTest` |
| 底部玻璃按钮滑动 | 还在；原版实现，真机手感／帧耗时未验 | `ui/components/chrome/SongChromeNavigationLens.kt`、`SongChromeNavigationMotion.kt`、`SongChromePlaybackMaterial.kt` 与原版逐字节一致；`AppRoot` 分页跟随接线 |

## 删除清单与旧配置

生产整文件共删除 20 个，完整路径在 [源码审计](source-audit.json) 的 `deletedProductionFiles`。包括帧数诊断／浮层／渲染消融 3 个文件、额外毛玻璃与外观映射 6 个文件、自加 root pager 策略 4 个文件、Mosaic 交接、抽屉替代策略、缓存统计、帧数设置、Navidrome 独立浏览页／VM、图片运动门控。

对应调用、imports、设置项、专用偏好键均清除；不再读取旧帧数／全局材质／图片容量并发偏好。DataStore 已存但无消费者的键作为未知数据保持惰性，不删除用户设置文件；备份沿用通用 primitive 校验，不重新解释成已删功能。全局玻璃固定 DEFAULT，因此旧 BASIC 值也不能改变原版玻璃。仍在播放链使用的旧音频缓存／播放过渡读取保留，未使用 setter 已删除，避免把音频兼容处理扩大成新功能。

`source-audit.py` 对 main、test、androidTest、资源、tools 搜索已退役类名、偏好键、调用名，**0 残留引用**。扩大到英文 `frosted` 仅命中原版引导／材质的 3 行注释，审计逐条确认原版同样存在；不将这些原版文字误当新增毛玻璃实现。资源只恢复原版 `favorite_unknown` 字符串，没有新增专用资源。

JVM 数量从第十七轮 169 项变为 **169 − 44 + 11 = 136**：

| 删除的测试 | 项数 |
| --- | ---: |
| ChromeDisplayCadencePropertiesTest | 2 |
| DisplayRefreshPropertiesTest | 6 |
| FramePerformanceBudgetPropertiesTest | 2 |
| SourceListPresentationPropertiesTest | 3 |
| FrostedBackdropPropertiesTest | 3 |
| PersonalizationGlassAppearanceTest | 2 |
| RetainedGlassMappingTest | 6 |
| PagerForegroundDrawNestingTest | 3 |
| RootPagerTransitionTest | 5 |
| RootPagerWorkPolicyTest | 4 |
| MosaicPresentationPropertiesTest | 1 |
| ArtworkMotionGateTest | 4 |
| ArtworkDiskCacheLifecycleTest | 1 |
| Round9CachePropertiesTest | 1 |
| Round9SettingsPropertiesTest 内的 cacheStatistics 用例（保留同文件音质用例） | 1 |

上述 14 个整文件 43 项加 1 项文件内删除，均对应本轮移除的实现或与恢复原版相反的策略。新增 11 项：目录作用域 1、本地生产 HTTP 3、归档回听／codec 4、本地库集成 3。主题测试保留并只断言真实原生底色，移除已删 frosted tint 的断言。

设备测试删除 `PersonalizationGlassDeviceTest`、`Round12PagerPropertiesTest`、`Round10LayoutPropertiesTest` 共 3 个文件；分别依赖已删全局外观、页面准备门控、非原版无重组背景 hook。同步删设备脚本失效调用；其他抽屉、主题、资源与 FrameMetrics 设备用例仍在，但**只编译，未执行**。

## 验证、交付边界与风险

执行命令：

```sh
./gradlew compileDebugKotlin testDebugUnitTest compileDebugAndroidTestKotlin --offline
git diff --check
python3 docs/round18/source-audit.py
```

最终 Gradle 输出见 [编译日志](gradle-validation.log)，35 个 suite／136 项结果及逐 suite 统计见 [验证数据](validation.json)，均为标准 AGP／KSP／Hilt 任务实际结果。保留 AGP experimental path-check、Gradle 既有提示和 Settings 的 hiltViewModel 弃用警告，没有为消警改依赖。编辑期间曾遇到签名适配、失效设备测试与 JVM Android Uri 不可用的问题，已分别用现有数据契约、删除过时测试、直接投影已有 MediaStore URI 字符串解决；最终结果以本轮最终日志为准。

包名 `com.songguomusic.app`、版本 `1.2.0 (29)`、Debug 签名与默认构建配置未改；`app/build.gradle.kts`、`gradle.properties`、Manifest 与基底逐字节一致。未更改依赖声明。R8 仍为显式 `-Psong.debugShrink=true` 候选，默认 false；第十七轮 **17,522,722 字节仅是历史候选数据**，本轮未构建或衡量新 R8 包，未设为默认交付。

| 项目 | 本轮结果 |
| --- | --- |
| 默认 Debug APK 大小 | **外层待编／未测得** |
| APK SHA256／实际签名证书 | **未测得**；配置保留不等于已核验产物 |
| 本轮 R8 候选大小／SHA256 | **未测得**；未构建、非默认 |
| 覆盖安装、升级数据、所有来源真实网络播放 | **未验** |
| 真机切页／滑动平均帧耗时 | **未测得**；16.6 ms 为目标 |
| 闪白、底部玻璃手感、主题切换视觉 | **未验**，等测试人员真机验 |

明确保留的风险：

- **同一条 sourceId 改 API 地址且沿用用户名时，旧队列／历史只存用户名 hash，没有原 endpoint 证据，仍可能拿旧 remoteId 请求新服务器。** 不声称这一兼容路径已经隔离；分别添加不同 sourceId 的服务器会保留独立作用域。真正修复旧数据需明确变更音源身份／失效策略，不能用当前地址替旧记录伪造原地址。此路径未验。
- 旧 username-only 目录引用需刷新；现在统一 scope 会拒绝不匹配引用。保存设置重新加密也会刷新 scope，即便只改显示名；可能增加重读。
- 带认证 getCoverArt 的手工／历史备份会被安全校验拒绝，不是静默保留凭证；真实旧备份与覆盖升级未验。
- 远程服务器权限、大量分页、Android Keystore、Media3 音频解码、登录权益和断网恢复均没有真实设备证据。搜索仍适配现有数据接口，未引回原版已在本地数据层删除的搜索返回位置保存接口，不能称这一状态恢复与原版完全一致。

本轮仅本地提交；不 push、不 tag、不创建 Release。具体提交号由完成消息及 `git log -1` 给出。审计脚本可重新生成源码哈希和删改清单，不会编包。

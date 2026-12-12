# 第十五轮完成汇报

本轮从第十四轮本地提交 `2e2f74e0b931d97a1707bd88cce8bd05b709a3bb` 继续，保留既有历史。代码、对照表、功能证据和检查脚本已完成，但**本地提交被环境阻断，本轮没有新提交号**：执行明确列举28个预期文件的 `git add` 时，报 `fatal: Unable to create '/data/workspace/Moli-Music/.git/index.lock': Read-only file system`；未成功暂存，HEAD仍是第十四轮。当前策略禁止提权，无法从沙箱写入只读 `.git`。没有 push、tag 或 Release。外部可在可写终端复核 `git status` 后本地暂存/提交，建议提交信息“第十五轮：恢复原版邻页切换，删除整表封面预取并减轻毛玻璃”。

包名仍为 `com.songguomusic.app`，版本仍为 `1.2.0 (29)`，构建/签名配置未修改。本轮没有执行 `assembleDebug`，没有生成 APK。APK 大小、SHA256、安装包身份和签名均待外部在 **构建主机 终端**执行 `./gradlew assembleDebug` 后核验补录。

## 原版基准与结论边界

任务开始复核 `/tmp/Songguo-SONG-latest`：HEAD **ac051fc9d06412c5238e444256f8c22f0ab0aefd**，`git describe --tags` 为 **v1.0.29**。两次尝试 `git ls-remote origin refs/heads/main refs/tags/v1.0.29` 均报 `Could not resolve host: github.com`，因此只能确认本地完整克隆与外部已核实结果一致，不能确认远端此刻是否又更新。

`15ad667 / v1.0.27` 只作历史参照；其后的原版提交是 `382677b / v1.0.28`、`ac051fc / v1.0.29`。最新版并没有重写根 Pager、Artwork、背景/玻璃光学核心：这些重点文件与 v1.0.27 相同。不能把我们后来增加的全页准备、整表预取说成原版的必需工作，也不能把所有复杂光学链归因给我们。

最新版后来减少/修正的工作主要包括：搜索自动分页去重，本地目录权限/卷 generation 缓存与 Default 投影，本地队列恢复与失效文件索引处理，本地拼墙每批4图/至多17张，以及仅实际播放页弹窗订阅云目录。本轮局部采用搜索和队列恢复方式，恢复原版根切页实现；未整体迁入新本地模型、QQ/跨平台收藏身份与播放页目录接口，具体差异、调用链与不迁入原因见 [comparison.md](comparison.md)。我们已有的 60秒+Mutex 本地扫描缓存和 Default 投影继续保留。

## 替换、减负与保留

| 位置 | 最终改动 | 保留内容与代价 |
| --- | --- | --- |
| `AppRoot → HorizontalPager`、`RootPagerPreparation` | 删除第十二轮空闲后将邻页半径从1扩至3的准备函数，固定原版半径1；不再把四个完整页同时组合/布局/订阅。 | 保留全部根页、手势、归位后两显示帧再刷新数据、短暂退场保留；中间页仍可保留左右邻页，远页重进需首次组合。 |
| `RootPagerTapAlignment`、`ProgressivePagerMotion` | 两文件恢复为与 ac051fc 字节一致，删除第十三轮另加的固定220ms重复切页算法。 | 保留原版页面滚动物理、动画缩放和取消所有权；远距离配置时长可能增加。 |
| `HomeViewModel.init → prefetchNavidromeArtwork`、`DailyRecommendationViewModel.load → prefetchArtwork` | 删除两套整表 async 封面预取及其 Job、Context 注入和图片 import。 | 推荐内容、私人雷达、CD、拼墙及可见 Coil 封面均在；冷封面可能更晚出现。 |
| `HomeScreen → HomeViewModel.playSession → resolveSavedPlaybackQueue` | 等待恢复成功才打开播放器；整队列来源/查找/投影在 Default，补取消与页面/账号/服务器/播放器身份检查，选中曲失效时拒绝错播；修复 Navidrome 保存队列 `server:<id>` 与首页 `navidrome:<id>` 不一致导致最近记录不显示/被拒绝。 | 保留保存格式、多音源和 PlayerController；最终队列发布/Media3 操作仍在 Main，在线 URL 慢时停留首页更久。 |
| `SearchResultsContent`、`SearchViewModel.searchSongPage` | 按最新版每种可见数量只自动分页一次；原始 provider 页决定 cursor，过滤空页可以手动继续；错误/不可交互时不自动拉。 | 保留 Navidrome search3、各平台/插件账号隔离、现有收藏与搜索类型；新原版详情返回滚位等其他模型未整体迁入。 |
| `SharedFrostedBackdrop.prepare → FrostedGlassMaterial` | 共享背景纹理宽高/模糊半径均为0.5；共享成功时不先建每张卡片的局部滤镜层，回退才懒分配。 | 保留真实模糊、底色、颗粒、边缘、API/缩放等 fallback；个性化光学玻璃仍在，细边观感待真机。 |
| `MusicSourceResourceImage → MusicSourceArtworkCache` | 成功图标按弱 Resources/Theme、配置副本、资源/adaptive key 共享，每主题上限32。 | 保留 adaptive Drawable 转图与无需资源的兜底。为避免占位切换闪图，首次解码仍同步执行。 |

毛玻璃举例：1080×2400 背景、60px 模糊半径，含边界纹理由1320×2640变为660×1320，像素为原来的1/4；理论 RGBA 字节13,939,200→3,484,800。此为尺寸公式结果，**不是设备 GPU 内存/耗时实测**，也不代表 APK 缩小。

本轮没有恢复原版 `HomeFlowBackground` 仍有的 `delay(28L)`。页面、推荐/雷达、列表、歌单、搜索、背景和可见沉浸/CD 场景继续使用显示帧时钟；没有通过给交互降帧来减负。两帧数据等待、请求去抖与750ms帧统计发布均不充当绘制帧限速。详见 [feature-audit.md](feature-audit.md) 的时钟/刷新率表；静态跟随系统刷新率不等于真机已满帧。

## 必保功能逐项核对

以下证据省略 `app/src/main/java/com/songguomusic/app/` 前缀；完整入口、调用和未验证范围见 [feature-audit.md](feature-audit.md)。这是静态/编译证据，不能冒充线上或设备验收。

| 必保项 | 仍在的文件/入口/开关 |
| --- | --- |
| Navidrome | `data/sources/NavidromeRepository.kt`、`MusicSourceProtocol.kt`、`NavidromeCatalogProvider.kt`；设置音源/服务器与目录入口。 |
| 网易云 | `NeteaseAccountRepository.kt`、`HomeAccountsPopup.kt`；登录、推荐、雷达、搜索/歌单与 URL 解析。 |
| QQ | `PlatformAccountRepository.kt`、`ExperimentalMusicProviders.kt`、`QqCatalogProvider.kt`；账号/目录/搜索/播放。 |
| 酷狗 | `PlatformQrLoginRepository.kt`、`KugouCookies.kt`、`KugouCatalogProvider.kt`；扫码/搜索/目录/歌词/评论/播放。 |
| 汽水 | `QishuiPassportWebRuntime`、账号入口、`searchQishui`、会话/红心/歌单。既有无站内明文播放、无首页推荐限制仍在。 |
| 本地音源 | Manifest 媒体权限、`MediaStoreDataSource.loadSongs`、`MusicRepository`、`LibraryScreen` 与 PlayerController。 |
| 每日推荐 | `HomeScreen.onOpenDaily → recommendationRoute → DailyRecommendationScreen`；数据、CD、列表和播放链。 |
| 私人雷达 | 网易云 `loadPrivateRadar`；`RecommendationNavigation.kt` 仍打开当前 Navidrome 服务器真实雷达歌单。 |
| 音乐库 | `AppRoot` 根页1 → `ModularMineScreen`、`MineViewModel`、`LibraryPlaylistProjection`。 |
| 藏馆 | `AppRoot` 根页2 → `MusicTimeArchiveScreen`、数据库/repository、日历/曲线/记忆/回听。 |
| 个性化玻璃 | 外观设置 `settings_glass_appearance` / `LIGHT_REFRACTION`、`SettingsRepository` 持久化、光学/history消费链。 |
| 毛玻璃 | 同入口 `BASIC`；`DemoLiquidGlass` / `SongChromePlaybackMaterial → frostedGlass`、共享与局部真模糊。 |
| 抽屉 adaptive-icon 兜底 | `MusicSourceMark → MusicSourceResourceImage(...allowAdaptiveIcon=true)`；Drawable 栅格化及 `GenericMusicSourceIcon`。 |
| 崩溃抓取 | `SongguoMusicApp.attachBaseContext → AppCrashDiagnostics → LocalCrashExceptionHandler`、报告存储/FileProvider/分享入口。 |
| 帧率显示开关 | 设置诊断 `frame-performance`、持久开关、`MainActivity → FramePerformanceDiagnostics/Overlay`，生命周期启停。 |

## 验证结果与范围

最终数字见 [validation.json](validation.json)。本轮可复现工具为 [offline-check.py](offline-check.py)、[Round15JUnitRunner.java](Round15JUnitRunner.java) 与 [inventory.py](inventory.py)，原始日志和编译产物仅在忽略目录 `.codex-work/round15-validation`、`/tmp/moli-r15-check`，不进提交。

- Gradle 标准离线命令 `./gradlew compileDebugKotlin testDebugUnitTest compileDebugAndroidTestKotlin --offline --console=plain`：启动失败，`FileLockContentionHandler` 报 `Could not determine a usable wildcard IP for this machine`。没有声称该任务成功。
- 替代 Android/Kotlin 编译：当前全部 **414** 个主源码 + **6** 个缓存 Room Kotlin生成源，连同 **41** 个 JVM 测试源，由缓存 Kotlin/Compose/serialization **2.4.10** 编译器及 Android **37.0** 平台编译通过；**5** 个 Android 测试源也编译通过，未执行设备测试。
- 离线 JVM：实际运行 **145** 项，**145** 通过，**0** 失败，**0** 忽略，**0** 假设跳过。第十四轮131项基础上新增14项恢复、服务器隔离、分页、玻璃规则用例；两项原 localhost Socket 协议用例改为 OkHttp application interceptor 内存响应，仍走真实异步 enqueue/URL/签名/状态解析，但不覆盖 Socket/真实网络。
- 替代检查不用旧 app Kotlin classes，但仍依赖已解析依赖及缓存生成 Java/R/Room 源；没有重跑 AGP/KSP、资源打包、DEX、签名。两个受 Context 移除影响的 Hilt factory 构造调用另做 javac 链接检查通过，不能将其说成完整依赖注入生成构建通过。外部完整构建仍必需。
- `git diff --check`、39份 Manifest/资源 XML 解析、Python 语法和构建身份不变检查通过；上面两份 motion 文件与最新版原版字节一致。JUnit 内存环境有 OkHttp AndroidLog 的 `isLoggable not mocked` 回退诊断输出，未造成测试失败，不能将日志描述为完全无噪声。

## 删前删后统计

统一口径：相对 `2e2f74e`，UTF-8文本按 `splitlines()` 物理行数计，**包含空行/注释**；二进制只计文件和字节。排除 `.git`、build/生成物、缓存和 `.codex-work`。应用口径包括 `app/src/main`、benchmark、资源/assets、app/根构建配置与 Gradle wrapper，排除测试、文档及 Room schema；全仓口径另列测试/文档。新文件与旧文件使用同一规则，未把测试/文档增长混成应用删减。

| 统计范围 | 第十四轮 | 第十五轮 | 差额 |
| --- | ---: | ---: | ---: |
| 应用源码/资源/构建配置物理行 | 163,890 | 163,886 | -4 |
| 其中 main Kotlin 物理行 | 140,064 | 140,060 | -4 |
| 测试物理行（JVM+Android） | 3,433 | 3,606 | +173 |
| 全仓物理行（含文档/测试） | 175,779 | 176,576 | +797 |
| 应用文件数（含二进制） | 568 | 569 | +1 |
| 应用范围文件字节（非APK） | 11,782,515 | 11,784,281 | +1,766 |
| 构建依赖声明数（含条件/test/KSP等） | 45 | 45 | 0 |

应用净删减比例 **0.002441%**，源文件字节反而增加1,766，不能宣称缩包成功。没有删除资源/依赖，也没有大规模源码缩包；新增恢复正确性、图标缓存和检查证据抵消了删行。减负收益来自删除可达预合成/整表预取和减少模糊像素，不能用净删行、理论纹理大小推算 APK 大小或流畅程度。

## 风险、剩余工作与外部验收

**真机帧数据：未测得。** 页面切换、每日推荐、私人雷达、歌单、音乐库、藏馆、搜索结果的首开、滚动、平均/最大帧耗时及不同系统刷新率下实际交帧均未测得；不能报告“已流畅”。在线音源登录、服务器、实际媒体/账号切换、API26/31–32/33+玻璃像素与设备用例均未验收。

仍然存在的重活：原版封面派生/相邻曲有界预热、拼墙与瓦片/合图短暂双层交接、CD WebView/沉浸GPU、个性化折射/history、root/cover/popup背景录制、非共享局部毛玻璃、首次同步图标/噪点创建、Main上最终队列/Media3操作、播放页目录订阅，以及邻页首次组合/布局。缺少 CPU/GPU trace，不能确认已覆盖全部卡顿来源。

主要可能回归：远页第一次进入和冷封面显示更晚；原版远距离切页配置时长增加；异步最近队列恢复失败或网络慢时播放器稍后打开；半尺寸模糊细边更软、缩放/错切 fallback 仍重；图标缓存配置/主题切换仍需设备核对。旧 `ablation PAGER` 开发参数随重复动画删除，现会明确失败；其余消融和帧率显示开关保留，不能拿失效消融推断性能。

外部下一步：在 构建主机 完整构建并核对 APK 大小/SHA256/包名/1.2.0(29)/签名，测试人员在系统实际刷新率下复验全部必保功能及上述点击/滑动场景，同时采集同设备同条件帧数据和 CPU/GPU trace。所有 APK 数字和真机结果留待该步骤补录。

提交阻塞补充：源码工作树保留全部28个预期变更/新文件，包含本报告、对照、核对、验证和脚本；没有 `/tmp` 原版克隆、原始日志、编译产物或APK。完整补丁另导出到 `/tmp/moli-round15.patch`，不纳入应用仓库；当前工作树已包含补丁内容，不应在同一工作树重复应用。外部先核对变更范围，再执行 `git add -- app/src docs/round15` 和上述本地提交；此步骤尚未完成，不能将本轮报告当作已提交证据。

## 外部终端补记（提交前，构建主机 终端实测）

- Codex 沙箱内 Gradle 起不来（wildcard IP）且 .git 只读、无法提交；以下由外部在 构建主机 现有终端补跑，工作树内容未改。
- 离线检查：./gradlew compileDebugKotlin testDebugUnitTest compileDebugAndroidTestKotlin --offline 成功；41 个测试套件、145 项 JVM 测试，0 失败、0 错误、0 跳过。
- Debug APK：./gradlew assembleDebug 成功；app/build/outputs/apk/debug/app-debug.apk，46874750 字节，SHA256 5638df7f6c7de3d7066bf274e0667117ac0179fa116b0fb1fd8be6b7e91644472。
- 包名 com.songguomusic.app，versionName 1.2.0，versionCode 29（aapt dump badging 与 output-metadata.json 一致）。
- 签名：apksigner verify 通过，v2 scheme，1 个签名者，Android Debug 证书 SHA-256 2612029d65f3b3004982f045a709fca6be740d31fa5e4a799c57ad37780213af。
- 本地提交由外部终端完成（提交号见 git log，本文无法自含）；未 push、未打 tag、未建 Release。
- 真机帧数据：未测得。等测试人员真机验，不宣称已经流畅。

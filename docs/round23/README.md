# 第二十三轮：渲染库存核对与切页主线程工作收敛

## 结论边界

本轮从第二十二轮本地提交 `8f8a474eea2adc5068f1cfc2481bd418437bf925` 继续，没有 reset、push、tag 或 Release。提供方 `workbuddy`、模型 `cn:step-5`、思考档 `max` 未改，未接触或打印密钥。

**本轮没有证明性能已经修好，也没有达到任务 1 的删层/采样目标。** 静态核对没有找到可直接删掉的本轮多余同屏玻璃层；因此没有为了交差去删原版玻璃、阴影、拼贴、背景墙或藏馆墙，也没有改动画实现。本轮实际收敛的是两类有源码证据的主线程初始化工作：设置音源 VM 延迟创建、音源图标资源预热；Navidrome 推荐投影保持原样。

Codex 沙箱内**没有编 Debug APK、没有跑真机**。APK 大小、SHA256、实际包名、版本、Debug 签名及覆盖安装全部待外层 构建主机 终端编后核对；历史约 17MB 产物不是本轮包。`command_issue`、GPU、`unknown_delay`、切页动画、白闪和玻璃顺滑均**未重新实测**。

## 任务 1：图层、采样、阴影、裁剪、封面、shader 对比

用户要求“同屏逐项”计数。现有证据只有源码和帧阶段日志，没有同屏 RenderNode dump、HWUI/GPU trace 或可用的设备连接，**不能把源码调用数冒充同屏数**。因此下表明确采用全 UI 源码静态调用点口径：同一文件集、同一正则、原版 `ac051fc` / 第二十二轮 `8f8a474` / 本轮工作树三份对比。它不是 RenderNode 数、GPU pass 数或每帧采样数。

| 静态项目 | 改前 r22 | 改后本轮 | 原版 v1.0.29 | 本轮处理 |
| --- | ---: | ---: | ---: | --- |
| 同屏图层（运行时） | 未测 | 未测 | 未测 | **没有删、合并或新增图层** |
| `rememberGraphicsLayer` 调用点 | 33 | 33 | 33 | 未改 |
| `.graphicsLayer {}` 调用点 | 182 | 182 | 182 | 未改 |
| `createGraphicsLayer` 调用点 | 3 | 3 | 3 | 未改 |
| Offscreen compositing 赋值 | 8 | 8 | 8 | 未改 |
| `GraphicsLayer.record` 调用点 | 24 | 24 | 24 | 未改 |
| 玻璃/backdrop `captureGlassBackdrop` 调用点 | 10 | 10 | 10 | 未改；实际同屏采样数未测 |
| `demoLiquidGlass` 调用点 | 7 | 7 | 7 | 未改；实际 backdrop/RenderEffect 采样数未测 |
| `clearLiquidGlass` 调用点 | 42 | 42 | 42 | 未改 |
| 显式 `.shadow` 调用点 | 4 | 4 | 4 | 未删；原版已有 |
| `glassOutlineShadow` 调用点 | 6 | 6 | 6 | 未删；原版已有 |
| `unifiedPlaybackGlassShadow` 调用点 | 3 | 3 | 3 | 未删；原版已有 |
| 显式 `.clip` 调用点 | 124 | 124 | 126 | 本轮未改；r22 已比原版少 2 |
| `clipToBounds` 调用点 | 25 | 25 | 25 | 未改 |
| 图形层 `clip =` 赋值 | 28 | 28 | 28 | 未改 |
| 显式 `saveLayer` 调用点 | 34 | 34 | 34 | 未改 |
| 封面 `ArtworkImage` 调用点 | 31 | 31 | 32 | 本轮未改；实际同屏封面层数未测 |
| 封面 `AsyncImage` 调用点 | 10 | 10 | 10 | 未改 |
| 封面/图标 `Image` 调用点 | 25 | 25 | 26 | 本轮未改 |
| `cacheHomeCardRaster` 调用点 | 3 | 3 | 3 | 原版已有缓存，不重复冒领 |
| `RecommendationCoverTiles` 调用点 | 1 | 1 | 1 | 原版首次拼贴回退，保留 |
| `PlaylistWallArtwork` 调用点 | 1 | 1 | 1 | 藏馆墙原版路径，保留 |
| `RuntimeShader` 构造点 | 14 | 14 | 14 | 未改 |
| `createRuntimeShaderEffect` 调用点 | 8 | 8 | 8 | 未改 |
| shader uniform 更新点 | 117 | 117 | 117 | 未改 |
| `renderEffect =` 应用点 | 15 | 15 | 15 | 未改 |
| `createBlurEffect` 构造点 | 7 | 7 | 7 | 未改 |
| AGSL `main` | 15 | 15 | 15 | 未改 |
| AGSL shader uniform 声明 | 13 | 13 | 13 | 未改 |
| AGSL `eval` 调用点 | 23 | 23 | 23 | 未改 |

完整可复现清单、逐文件行号和七个声明路径文件场景在 [render-audit.json](render-audit.json)，生成脚本为 [render-audit.py](render-audit.py)。这些场景只列文件，**仍然不是同屏计数**。本轮相对 r22 新增的渲染表达式计数全部为 0。

### 声明路径文件静态调用点（仍不是同屏数）

为避免只报全 UI 总数，下面把 Home、设置菜单以及必须保留的墙路径单独列出。数字来自同一份 [render-audit.json](render-audit.json)，只统计这些声明文件中的调用表达式；互斥分支、lazy 项、overlay 和 renderer 内部层仍无法从源码确定。

| 路径 / 静态项目 | 原版 | r22 | 改后 |
| --- | ---: | ---: | ---: |
| Home 路径 `rememberGraphicsLayer` | 5 | 5 | 5 |
| Home 路径 `.graphicsLayer {}` | 13 | 13 | 13 |
| Home 路径 Offscreen compositing | 1 | 1 | 1 |
| Home 路径 `captureGlassBackdrop` | 2 | 2 | 2 |
| Home 路径 `demoLiquidGlass` | 1 | 1 | 1 |
| Home 路径显式 `.shadow` | 0 | 0 | 0 |
| Home 路径 `.clip` | 2 | 2 | 2 |
| Home 路径 `ArtworkImage` / `AsyncImage` | 1 / 4 | 1 / 4 | 1 / 4 |
| Home 路径 `RuntimeShader` 构造 | 1 | 1 | 1 |
| 设置菜单路径 `rememberGraphicsLayer` | 1 | 1 | 1 |
| 设置菜单路径 `.graphicsLayer {}` | 3 | 3 | 3 |
| 设置菜单路径 backdrop / demo glass / 显式 shadow | 0 / 0 / 0 | 0 / 0 / 0 | 0 / 0 / 0 |
| 设置菜单路径 `.clip` | 2 | 2 | 2 |
| 设置菜单路径封面 / `RuntimeShader` 构造 | 0 / 0 | 0 / 0 | 0 / 0 |
| 歌单路径 `.graphicsLayer {}` / backdrop capture | 14 / 4 | 14 / 4 | 14 / 4 |
| 歌单路径 `ArtworkImage` / `Image` / `saveLayer` | 4 / 6 / 2 | 4 / 6 / 2 | 4 / 6 / 2 |
| 藏馆墙路径 `.graphicsLayer {}` / `ArtworkImage` / `RuntimeShader` | 17 / 3 / 1 | 17 / 3 / 1 | 17 / 3 / 1 |

这些路径的本轮增量也全部为 0。它们支持“没有新增同类绘制调用”，不能替代设备上的 RenderNode/GPU 采样计数。

### 已经核对但不能删的原版路径

- `cacheHomeCardRaster`、`HomeFlowShader`、`SettingsCategoryInputPlane` 的 record/draw、`BoundedHomeSearchBackdropRasterization`、Root scene/page body/background capture 都已在原版存在。
- 每块 `demoLiquidGlass` 自己的 backdrop layer/RenderEffect、底栏 6dp 阴影、`SharedDemoGlassProgramPool` 的 RuntimeShader/regular blur 缓存也在原版存在。
- 设置详情通过 `LocalSettingsDetailStyle` 复用父玻璃，不是本轮新增的嵌套玻璃。
- `RootAccountSettingsCardHost.kt`、`SettingsCategoryExpansion.kt`、`PlaylistWallArtwork.kt`、`PlaylistWallDrawing.kt`、`PlaylistWallScene.kt` 与原版逐字节相同。
- 原版到 r22 的净增/净减主要发生在音源/插件路径：新增 `MusicSourceArtwork` 的安全 Canvas/Image 和 LOCAL avatar clip，同时删除旧插件封面等。不能把不同页面、互斥分支的音源图标算成“首页多出的玻璃层”。
- 本轮**删除渲染层/采样 0、合并渲染层 0、新增渲染层 0**。只新增资源预热和后台投影，不改变绘制表达式。

**结论：任务 1 未完成删层目标。** `command_issue` 平均 11.002ms 和 GPU 7.839ms 本轮是否下降没有证据，不能用静态库存不变推断设备已改善或一定没改善。要命中这两个阶段，仍需同屏 RenderNode/GPU trace 或逐层启停对照；当前日志的 `COMMAND_ISSUE_DURATION` / `GPU_DURATION` 只能定位阶段，不能指认某块玻璃。

## 任务 2：未知延迟与切页路径

### 有直接代码证据、本轮已处理的主线程工作

| 工作 | 证据 | 处理 | 剩余边界 |
| --- | --- | --- | --- |
| 设置页组合时提前创建 `MusicDataSourcesViewModel` | r22 `SettingsScreen.kt:301-309` 无条件 `hiltViewModel` 和 `collectAsStateWithLifecycle`；`MusicDataSourcesViewModel.kt:48-56` 的 init 启动 DataStore 订阅 | `SettingsScreen.kt:301-311,639-674` 改为只在首次进入音乐源详情创建/收集；返回键归属通过回调交回详情 | DataStore 读取和 JSON decode **原本已经** `flowOn(Default)`；省掉的是菜单/切页时不必要的 VM 创建、订阅和首次状态更新，不冒领磁盘/JSON 已后台化 |
| 首次音源图标 XML/vector/adaptive 解析 | `MusicSourceArtwork.kt:68-79` r22 在 `@Synchronized load` 内同步解码；`MusicSourceMark.kt` / `PlatformVisuals.kt` 的可见路径调用它 | `MusicSourceArtwork.kt:49-61,88-100` 增加 10 项有界预热（7 个内建透明 mark、local logo、YouTube mark、LOCAL launcher）；`AppRoot.kt:1337-1342,3660-3683` 在 Home 落定且无覆盖层/输入占用、RESUMED 后延迟 1200ms，于 Default 预热；解码移出同步锁 | 可见路径仍同步回退，不出现占位图替换；预热不是首次可见保证，提前点击仍可能走同步回退；缓存上限仍 32，弱引用 Resources/Theme |
| Navidrome 推荐歌曲校验/复制/mosaic identity 构造 | `HomeViewModel.kt:235-241` r22 在 publish 中直接调用纯投影；`NavidromeHomeRecommendation.kt:33-43` 有 `toList`、逐首归属检查 | **不改**：投影调用已在 `NavidromeRepository.kt:143-149` 的 IO 上下文，再切 Default 后转 Main 只增加调度 hops | 不冒领为“主线程重活已挪走”；网络、磁盘读取和 JSON 原本已在后台 |

音源 VM 的返回归属、草稿清理时机、分类滚动状态均沿用 r22：开始关闭或离开页面即清理草稿；详情复用所属分类的 `ScrollState`，没有新增滚动行为。

### 不能算成本轮根因的工作

- `MusicDataSourceRepository.kt:47-53` 的 DataStore 读取、JSON decode 原本在 Default；凭证解密/JSON 原本在 IO。
- `NavidromeRepository.kt:143-168` 的网络、缓存磁盘读写、JSON/歌曲投影原本在 IO。
- `RecommendationMosaicCache.kt:109-175` 的封面加载、拼贴合成和写盘原本在 IO/Default。
- `NowPlayingViewModel.kt:268-280` 的 `loadPalette` 原本在 IO；`ArtworkAndCacheUtils.kt:286-291` 的取色也显式在 IO。
- `HomeScreen.kt:1257-1261` 的 `members` 组装和 `recommendationMosaicKey()` SHA256 仍在 Main；原版同样如此。它可能是剩余候选，但没有 trace，不能据此宣布为 `unknown_delay` 根因，本轮也未改它。
- 切页动画 `animation` 23–30ms 来自第二十二轮原版动画路径。`SettingsCategoryExpansion.kt` 与 `PlaylistWall*.kt` 本轮未改；没有另写动画、没有降帧。

### `unknown_delay` 还剩什么

剩余 **8.205ms 平均值、切页 SETTINGS→HOME 48.814ms / HOME→SETTINGS 28.720ms 未完成逐帧归因**。源码证据只能支持上述部分初始化工作，不能把整个阶段归给取色、解码、磁盘或某个组件；`UNKNOWN_DELAY_DURATION` 是 FrameMetrics 未细分部分，本身也可能混有系统调度/栅格化/队列等待，但这只是指标语义，不是本机实测根因。

需要外层/设备用 Perfetto 或 systrace 抓同一路线，按帧看 Main、RenderThread、GPU 和 Choreographer 队列；现有 SESSION/PAGE/FRAME 日志继续保留，用于阶段占比对照。**没有新 trace，剩余部分就是未归因，不猜。**

## 实际改动清单

生产代码只改 3 个文件；以下第 4 项记录已撤回、未进入最终提交的尝试：

1. `ui/screens/settings/SettingsScreen.kt`：音乐源 VM 延迟到详情；返回/草稿/滚动状态归属保留。
2. `ui/components/MusicSourceArtwork.kt`：10 项有界可取消预热；解码移出锁；缓存上限、弱引用、同步回退、API36 adaptive-icon 安全解码和无资源 fallback 保留。
3. `ui/AppRoot.kt`：仅新增 Home 空闲后的音源图标预热门控；路由、pager、overlay、生命周期变化会取消待执行预热。
4. `ui/screens/home/NavidromeHomeRecommendation.kt`、`HomeViewModel.kt`：**最终保持 r22 原样**。曾尝试把 IO 中的纯投影再切 Default/转 Main，核对后确认只增加调度 hops，已撤回。

没有改玻璃/动画/刷新率/路由，没有新增依赖、资源、功能、动画、毛玻璃、帧数开关或降帧。

## 验收结果

### 离线编译与 JVM

命令：`python3 docs/round23/offline-check.py`。脚本编译当前全部主源码、测试源码和 Android-test 源码，复用缓存依赖与已生成 Java/R/Room，不使用旧 app Kotlin classes，不编 APK。

- 主 Kotlin **416**、缓存生成 Room Kotlin **6**、JVM 测试 Kotlin **45**、Android-test Kotlin **2**：编译退出 **0**；当前源码哈希与编译快照一致。
- 最终全量 JUnit：**208 执行、205 通过、3 失败、0 忽略、0 assumption skip**。比 r22 的 203 项净增加 5 项（原计划新增 7 项，撤回 2 项无收益的 Navidrome 调度测试）。
- 3 个失败全部为既有 `NavidromeLocalHttpTest` 在 `ServerSocket.bind` 抛 `Operation not permitted`，不是跳过，也不是本轮新增断言失败；见 [junit-full.json](junit-full.json)、[final-full-run.log](final-full-run.log)。
- 最终同一份编译产物上，三个相关测试类隔离运行 **14/14 通过**（其中 8 + 4 + 2 项，含本轮新增 5 项）；见 [junit-new-tests.log](junit-new-tests.log)。这不能替代全量通过。
- 新增 5 项：音源预热计划/可见回退 2 项、设置延迟初始化/返回归属 2 项、Home 空闲预热 1 项。

此检查**不等于 AGP/KSP/R8/Android 构建通过**。Gradle 编译与测试均在任务开始前因 `Could not determine a usable wildcard IP for this machine` 启动失败，退出 1，见 [gradle-compile.log](gradle-compile.log)、[gradle-test.log](gradle-test.log)。adb 也因 `Operation not permitted` 无法启动，见 [adb.log](adb.log)。完整 Android 编译必须由外层重跑。

### 功能与边界

逐条入口、实现和未验证项见 [feature-audit.md](feature-audit.md)。要点：

- 歌单一张大封面、推荐拼贴/背景墙/藏馆墙保留。
- 满帧跟手路径保留，未加毛玻璃、帧数开关、降帧。
- 深浅色白闪修复保留，未改回；本轮没有新的白闪/玻璃滑动真机验证。
- 缓存设置、细操作日志保留；日志默认关、不上传、不记 Navidrome 地址账号密码/token/歌曲内容。
- Navidrome 仍在 Home 落定后加载，未加入初始 artwork gate；真实服务器可用性**未验证**。
- 包名 `com.songguomusic.app`、版本 `1.2.0 (29)`、Debug 签名配置和 R8/resource shrinking 配置未改。

机器可读结果见 [validation.json](validation.json)，完整编译哈希见 [compilation.json](compilation.json)。

## 包与本地提交

**本轮 Debug APK 未由 Codex 编译：实际包大小、APK 大小、SHA256、包名/版本、签名有效性和覆盖安装均待外层编后补。** 不拿历史产物冒充本轮产物；外层须比较 signer certificate SHA256，不能只看“签名有效”。

主仓库 `.git` 只读（index 和 blob 对象均不可写），沿用前几轮方式，在可写 checkout 中生成树，再于 `.codex-work/round23-local.git` 准备父提交精确为 `8f8a474eea2adc5068f1cfc2481bd418437bf925` 的单个本地提交，并导出 `.codex-work/round23.bundle`。提交号与 bundle SHA256 以 `.codex-work/round23-local-commit.json` 为准；该元数据文件不进入提交，避免自引用。

外层 构建主机 终端先导入同一个提交，再编包核对：

导入脚本会校验 HEAD、bundle、单提交、精确父提交、路径与 tree，不 reset、不 push、不打 tag。若外层工作区已包含本轮准备文件（HEAD 仍为 r22），用 `--prepared`；脚本会拒绝任何不属于本提交的额外改动。若要从干净基底导入，先把脚本复制到仓库外，再不带参数运行；`read-tree -u` 会从 bundle 写入完整提交树（含新增文件），不使用 reset。

```sh
# 已准备文件仍在工作区时：
bash docs/round23/import-local-commit.sh --prepared

# 或干净基底：先 cp docs/round23/import-local-commit.sh /tmp/import-round23.sh
# bash /tmp/import-round23.sh

./gradlew testDebugUnitTest compileDebugKotlin compileDebugAndroidTestKotlin assembleDebug --offline
python3 tools/verify_debug_apk.py
```

## 待测试人员复测

同一台设备、90Hz、同一操作顺序重新录细日志，比较：

1. SESSION 的 `command_issue`、`gpu`、`unknown_delay`、`animation` 平均/最大/占比与 `dominant_stage`。
2. SETTINGS→HOME、HOME→SETTINGS 的 PAGE 平均帧、`unknown_delay`、`animation`、长帧。
3. 静止 Home、推荐拼贴出现、背景墙/藏馆墙和底部玻璃按钮滑动；确认没有闪白、掉帧、占位图替换或毛玻璃回退。
4. 真实 Navidrome 加载落定后操作是否跟手；首次进入音乐源详情和抽屉图标是否正常。
5. 外层完整构建、三项本地 HTTP 测试、APK 身份/大小/SHA256/签名/覆盖安装。

**以上设备项均未验证，本轮不宣称“修好了”。**

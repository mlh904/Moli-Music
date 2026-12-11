# 第十九轮交付记录

## 跟手根因与修法

与原版 `ac051fc9d06412c5238e444256f8c22f0ab0aefd` 逐文件比对，`ui/motion/*.kt` 中 `rememberSongPagerFlingBehavior`、Pager nested-scroll、`ProgressivePagerMotion/Page` 均一致；唯一差异在 `SurfaceAndPageMotion.kt` 的 `dailyCardSourceKey`：现在所有来源的 RADAR 推荐卡都追加 `:RADAR`，这是区分卡片身份的 key，不参与手势或动画。AppRoot 的 HorizontalPager 状态、fling、nested-scroll、输入开关、预组装页数和拖动观察接线一致；NavHost `slideIn/slideOut` 路由转场块一致。玻璃实现保留原版：`DemoLiquidGlass.kt` 仅文件末尾空行不同，`GlassDialogAndSceneHelpers.kt` 只有 QQ VIP 标记逻辑变化。`AppRoot` 原版基础色 `.background(MaterialTheme.colorScheme.background)` 修复仍保留，避免深浅主题切换出现白底；现有语义 testTag 只观测 settled page、不参与布局。本轮只给 Navidrome 工作增加可见性条件和给日志加只读窗口观察器，不改分页/手势/动画/玻璃实现。

代码差异给出的最强卡顿机制证据是 Navidrome 工作可在滑动期并发运行，而不是分页/动画本身被改写：旧 `HomeViewModel.init` 的 Navidrome `combine(source,date,reload)` 只在 source 为空时退出，未检查 Home 是否可见或 settled；当前加入 `navidromeHomeActive`，由 `AppRoot` 仅在 current/target/settled 均为 Home、offset 为 0 且停止滚动时打开。旧 Mine 可见门会在 Pager 当前页、目标页或偏移邻页已暴露时放行目录请求；当前以 `navidromeDataActive` 单独 gate Navidrome，且收藏页加载前过滤该来源。旧 `platformPlaylists` 还逐个取歌单/我喜欢的歌曲以发现封面；当前只取目录元数据，避免额外网络、歌曲映射和图片状态更新。旧歌曲投影逐首更新收藏 StateFlow；当前批量投影后一次发布，原版队列收藏映射的 `flowOn(Dispatchers.Default)` 已恢复。

请求、凭证/JSON/歌曲投影都在 `Dispatchers.IO`，所以静态代码不支持“网络解析同步堵住主线程”的说法；更准确的机制是手势期间无谓的网络/解析/状态发布/封面工作会与 Pager 绘制争用 CPU、IO、分配和图片解码资源。新代码在停稳后才启动 Navidrome 工作，离开时取消请求并保留已有快照；回到页面后 cache-first 显示，再后台同步。逐帧真机 trace 不存在，以上是代码差异支持的最强根因判断，不是已经测得的掉帧因果证明。修复后的手感与帧数据：**未测得**。

## 操作日志

设置 → 播放、缓存与日志 → 打开“操作日志”。

在主页和音乐库之间水平滑动一遍。

点击“停止并保存到文件”，选择位置。

或者点击“停止并分享日志”，选择系统分享目标发给助理。

开关默认关闭；关闭时没有新采集、窗口代理、帧监听、工作线程或落盘。停止后本次已采集会话暂留内存，供用户保存/分享；应用重启不保留。日志只存固定页面枚举、时间、按下到抬起的水平手势时长、Android `FrameMetrics.TOTAL_DURATION`、帧预算、卡帧索引及平均/最大帧耗时。`dropped_reports` 是 FrameMetrics 回调报告积压数，不代表渲染器实际掉帧；`TOTAL_DURATION` 也不是纯 Compose 绘制耗时。日志不记录 Navidrome 地址、账号、密码、token、歌名、搜索词、URL、媒体 ID、参数、坐标或异常文本。帧回调只写预分配的有界原始数组，停止后才格式化；不在每帧分配对象或写文件。

## 缓存

同一设置分类内显示图片/音频缓存大小，分别清理；播放缓存开关默认沿用原有设置。清理保留 live Coil/Media3 owner 和索引，清完可立即重新写入，下载、手动封面、账号、歌单和日志不受影响。推荐与歌单先显示本地快照，再后台同步。缓存核心测试覆盖大小、清理、重填和 cache-first 分支。

## 退役备份与扫描

备份目录：`/data/workspace/moli-removed-backup/round19-retired-glass-and-frame-switches/`；压缩副本：`/data/workspace/moli-removed-backup/moli-round19-retired-features-2b49e5a.tar.gz`。共 49 个历史原文件及删除上下文、依赖说明、SHA256 清单，未进入仓库。

`retirement-r8-audit.py` 最终扫描 615 个文件/565 个文本文件，专用毛玻璃、帧数开关、降帧和旧设置引用 **0**；3 条宽泛 `frosted` 注释均逐字核对为原版内容。Debug build 已恒定开启 R8 `minify` 与 `shrinkResources`，包名、版本和 Debug 签名未改。砍前 APK 29,031,202 字节；第十七轮同路线产物曾为 17,530,914 字节，只作参考，不代表本轮大小。本轮砍后 APK 大小、SHA256、R8 mapping 和真机验证由外层编包后核对，当前均**未测得**。

## 验证

本轮离线源码检查用缓存依赖编译了全部主 Kotlin 和 Android-test Kotlin：两项均退出 0。JVM fallback 执行 167 项，164 通过，3 项既有 `NavidromeLocalHttpTest` 因沙箱拒绝 loopback `ServerSocket`（`Operation not permitted`）而失败；新增操作日志核心 19 项、缓存核心 10 项单独运行均通过，Navidrome 投影新增测试也通过。第十八轮 136 项加本轮 31 项。Gradle 的定向 unit-test 命令在任务启动前因 `Could not determine a usable wildcard IP for this machine` 停止；本检查不等于 Gradle/AGP 构建。未运行 `assembleDebug`，未生成 APK。

功能清单：

- 切页、滑动手势、动画与原版玻璃实现：原版实现保留；Navidrome 页面数据只在完全停稳后加载，滑动时取消/延后对应请求；真机流畅度和帧数据 **未测得**。
- 深浅色玻璃按钮不白闪：已保留现有修复；静态源码确认未回退，真机视觉回归 **未测得**。
- Navidrome 同级音源、艺人 `getArtists` ID3、采样率 `sampleRate` 优先/`samplingRate` 备用：实现和投影/协议回归测试保留；真机联机 **未测得**。
- 缓存大小、图片/音频清理和清理后重填：UI 与真实 cache owner 清理/复用逻辑已接入；核心逻辑测试通过，外层设备上的实际目录大小和播放重缓存 **未测得**。
- 操作日志开关、SAF 保存和系统分享：核心采集/统计/隐私测试通过；Android FrameMetrics、文件选择器与接收方分享 **未测得**。
- 全局毛玻璃、帧数开关、降帧专用功能及相关设置/资源/文案/依赖：退役扫描为 0；外部历史源码备份不进入仓库或 APK。

R8 的逐类风险、keep/consumer 规则清单及仍需外层 APK 核验的路径见 `retirement-r8.md`。真机登录/播放、缓存回填、日志 SAF/分享、动画帧、主题白闪和本轮 APK 的大小/SHA256 均**未测得**。

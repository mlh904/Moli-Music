# 第十六轮独立差异复核

复核基底 `d2d6656`，范围为本轮最终源码、Gradle/资源差异；本复核未运行 Gradle/编译或联网。全轮实际测试与 Android 编译结果见主报告。

- **Coil 解码顺序与失败语义。** 读取缓存 Coil 3.6.3 `EngineInterceptor` 字节码，确认原实现把 request 的 decoder factory 放在 registry 首位，`decode() == null` 时按索引继续默认 factory；新包装按相同顺序先调用原 request factory，再遍历 `imageLoader.components`，并递增返回的 factory 索引。包装只挂在当前 request，没有注册进 components，不会递归命中自己；抛出的异常及取消继续向外传递，Source 的关闭仍由 Coil 外层负责。默认无 motion hold 时直接继续，未改变缓存 key 或网络 policy。Coil 的 decode event 现在观察外层包装，包含等待停稳的时间，不能把该事件耗时直接当作纯解码 CPU 耗时。
- **图像门控的作用范围与中断恢复。** 全局门控按 owner 集合持有，精确归位两显示帧释放；root 被覆盖/禁止输入或组合取消时由 `finally` 释放自身 owner，不解除别人的 hold。独立复核发现过“动画取消后 idle 但 offset 非零，图片一直等待 exact settle”的边界；最终已由 `RootPagerWorkPolicy` 修复：实际 scrolling 才持有运动 hold，idle fractional 立即放行图片、数据刷新仍为 `-1`。非 root 页面未安装页内采样门控；共享 ImageLoader 的图片仍可能在可见 root 切页的短时 hold 期间等待。已经运行的 fetch/不可抢占解码继续，新增 decode 与图片交付延后，不声称所有运动成本为零。
- **邻页不会永久等待精确归位。** `ProgressivePagerPage` 已移除不可观察的 `hasHorizontalTouch` 参数，直接观察 `isScrollInProgress`；运动中新增的 body 等实际停止两显示帧后挂载，已有 body 始终保留。中断动画留下 fractional 位置也会放行可视准备，避免冷页一直为空；数据刷新另行要求精确归位。关闭空间动画也保留该保护，因为手指拖动仍由原生 Pager 执行。四个新增 JVM 用例调用生产 helper 覆盖 fractional 恢复、移动持有、两帧归位和恢复运动取消等待，实际执行状态见主报告。冷远页内容出现可更晚，不能声称首次进页已流畅。
- **玻璃保留与恢复。** `canReplay` 检查原 source identity、source 尺寸、目标 buffer、inset、raster；有效页内光学层才跳过 mapping/重新录制，首次或失配走必要录制。coverage-only 特殊路径仍保留原 Path/滤镜恢复。背景采样门控只施于 background-only producer，不冻结前景文本/图标/列表；GPU 合成/滤镜仍有成本。页内 draw 读取 pager 状态，停稳后重新走正常更新路径。
- **底栏与刷新率关键文件未改。** 与基底逐文件 `git diff --quiet` 核对 `SongChromeNavigationBar.kt`、`SongChromeNavigationMotion.kt`、`SongChromeScrollMotion.kt`、`WindowRefreshRateController.kt`、`MotionFrameRate.kt`、`MainActivity.kt`、`RootPagerTapAlignment.kt`、`AndroidManifest.xml` 均无差异。原生滚动、底栏手势/滑块、按系统刷新率投票、诊断与签名/Manifest 入口保留。底栏处于页内采样 CompositionLocal 外；本轮未给列表/页面增加固定帧率门槛。真机手感与实际帧耗时均未测得。
- **图标/资源减重。** 53 个实际图标保留为 25 core + 28 个上游精确路径的子集，保留扩展 API、分段、24dp 和 AutoMirrored；launcher/adaptive-icon 兜底不由这批图标替代。未发现实际 Preview/tooling 引用。OpenCC 只排除未调用的通用 NLP 词频表；独立双 classloader 探针对 96,125 个样本 × 四 API × 两个 jar 变体直接调用转换库，输出摘要一致、零异常且未请求被删表，ST/TS/TW 转换表及许可证保留。酷狗图片保留同一资源名的无损 WebP，最终像素/产物验证见包体报告。

此复核不把静态路径保留、JVM 探针或未运行的设备测试当作真机通过；在线账号、媒体、真实多刷新率页面帧数据与外层 Debug APK 签名/覆盖安装仍按主报告记录。

# 第十一轮高刷新率与性能记录

App 只能请求自己的窗口采用系统提供的刷新模式，不能修改全局刷新率。选择当前分辨率支持的最高有效频率；只有 60Hz 的设备只请求 60Hz，90/120Hz 设备分别请求其支持值，系统温控、省电和用户策略仍有最终决定权。**本轮没有真机帧样本，不能宣称满帧、卡顿解决或提升倍数。**

## 代码排查与改动

| 路径 | r10 状态 | r11 处理 |
| --- | --- | --- |
| WindowRefreshRateController | 当前模式有效时直接返回当前值，窗口 preferredRate / modeId 被清零；处于 60Hz 时不会主动请求支持的高档 | 选择同分辨率最高有效 mode；写入匹配的 preferredRefreshRate 和 preferredDisplayModeId；同速保留当前 ID 避免重建循环；暂停按所有权恢复原请求。API 26 起可用 |
| API 35+ View / Compose / RendererWebView | 各真实绘制 View 和弹窗已有投票与 motion lease | 保留生命周期和子 View 覆盖，目标值由最高支持模式选择提供；没有固定 120 数字；API 26–34 使用窗口 API |
| API 33 chrome 颜色取样 | 33ms 门槛，使该取样约 30Hz | 移除固定门槛，随真实 draw 更新 |
| API 34+ chrome GPU 历史 | 33.333ms 最小提交间隔 | 去掉固定间隔，只拒绝同时间/回退时间和 in-flight 批次；保留 GPU fence，防止重叠写缓冲；滤波系数按真实帧间隔计算 |
| 引导层光晕 | withFrameNanos 前额外 delay(28) | 去掉 28ms 等待，逐 display frame 推进 |
| 头像光晕、流动背景、列表边缘、滚动、播放呈现 | Compose frame clock / 动画系统 | 检查没有固定 60fps / 30fps 截断；保留原持续时间、弹簧、淡入淡出 |
| 根 Pager | r10 已撤掉点击时强制预组合全部页面和等三帧的预热 | 保留 r10。ProgressivePagerMotion 剩余两帧等待只准备停稳后的屏外邻页；可见/触摸路径立即挂载，不节流 Pager 帧 |
| 私人雷达/每日推荐 | 异步数据、图片请求、拼贴与 transport 预取 | 未发现可见帧限速。HomeRadarArtworkPreparation 的两帧 + 350ms 属于停稳后的非阻塞图片预取；每日推荐 380ms/460ms 属于后台校验/transport 预热。它们不阻止已显示页面绘制，不盲删网络/缓存延迟 |
| 搜索 | 输入 debounce、loading 提示延迟 | 请求合并不限制结果列表滚动；原 LazyList 和 Compose vsync 保留 |
| 原生沉浸舞台 | Choreographer.FrameCallback / API33 VsyncCallback + eglSwapInterval(1) | 按实际 vsync；1/60 只用于首帧积分初值，不是帧上限 |
| daily_cd / emily WebView | requestAnimationFrame；部分状态桥/PCM/资源回收有定时器 | 逐帧渲染没有按 16/33ms 跳帧。状态上报、音频采样和回收周期不是页面 fps 上限；Chromium/OEM 的实际输出仍需设备测量 |

排查范围为 `app/src/main/java` 的 Kotlin/Java 及自有 `assets/daily_cd`、`assets/emily` JS：搜索 preferred/requestedFrameRate、fps、delay/postDelayed、withFrameNanos、Choreographer、requestAnimationFrame、帧时间差、Pager/预取与动画入口；没有声称能通过静态搜索排除驱动或第三方内部限速。

没有给列表、歌单、搜索、推荐、根页面添加降帧策略；没有更改任何原淡入淡出。更多采样会增加 GPU 工作，是否使设备功耗或热降频更差未测得，须与 r10 在相同条件实测。

## 默认关闭的诊断开关

入口：“设置 → 诊断信息 → 显示刷新率与帧耗时”。初始为 false；关闭时不注册 FrameMetrics listener、不建采样线程，也不运行诊断定时器。

打开后主窗口右上角显示当前 display.refreshRate、平均/最大帧耗时及超预算比例，可以离开设置并连续滑列表查看；不接收触摸。详细采样数和系统丢失的 FrameMetrics 回调数在设置里可见。仅在前台 RESUMED 采样，暂停或关闭即注销；关闭再开重置本次统计。

采用 API 24 起的 Window.OnFrameMetricsAvailableListener（项目 minSdk 26）；在独立 HandlerThread 累加 TOTAL_DURATION、忽略 FIRST_DRAW_FRAME，每 750ms 发布一次累计统计。**750ms 只影响读数刷新，不限制 App 绘制频率**。刷新率来自主窗口实际 display，非目标请求值；系统模式变更在下次发布时更新，用该值估算后续预算，因此变档附近的混合样本只能用于诊断，不能当作正式单档成绩。

“超预算率”是 TOTAL_DURATION 超过 1/refreshRate 的帧占比。它不是屏幕 FPS、SurfaceFlinger 实际丢帧率，也不包含单独原生弹窗窗口或 WebView 独立 Surface 的完整 GPU 时序。正式掉帧率须用 Perfetto FrameTimeline，同步记录系统回调丢失数。

## 改前/改后实测

所有数字均未测得；表中每格依次为“平均帧耗时 ms / 实际掉帧率 %”。理论预算为 60Hz 16.667ms、90Hz 11.111ms、120Hz 8.333ms。

| 场景 | 档位 | r10 `0a3f432` | r11 |
| --- | --- | --- | --- |
| 主页连续滑动 | 60Hz | 未测得 / 未测得 | 未测得 / 未测得 |
| 主页连续滑动 | 90Hz | 未测得 / 未测得 | 未测得 / 未测得 |
| 主页连续滑动 | 120Hz | 未测得 / 未测得 | 未测得 / 未测得 |
| 音乐库连续滑动 | 60Hz | 未测得 / 未测得 | 未测得 / 未测得 |
| 音乐库连续滑动 | 90Hz | 未测得 / 未测得 | 未测得 / 未测得 |
| 音乐库连续滑动 | 120Hz | 未测得 / 未测得 | 未测得 / 未测得 |
| 歌单连续滑动 | 60Hz | 未测得 / 未测得 | 未测得 / 未测得 |
| 歌单连续滑动 | 90Hz | 未测得 / 未测得 | 未测得 / 未测得 |
| 歌单连续滑动 | 120Hz | 未测得 / 未测得 | 未测得 / 未测得 |
| 搜索结果连续滑动 | 60Hz | 未测得 / 未测得 | 未测得 / 未测得 |
| 搜索结果连续滑动 | 90Hz | 未测得 / 未测得 | 未测得 / 未测得 |
| 搜索结果连续滑动 | 120Hz | 未测得 / 未测得 | 未测得 / 未测得 |
| 私人雷达、每日推荐点击呈现 | 60/90/120Hz | 未测得 / 未测得 | 未测得 / 未测得 |
| 页面切换 | 60/90/120Hz | 未测得 / 未测得 | 未测得 / 未测得 |

## 真机采样方法

在同一设备、相同数据/缓存、构建类型和温度下，r10/r11 各档预热后连续滑动至少三轮。通过系统选择 60/90/120 档并核实实际 display 值；不支持的档位记“不支持”，不能伪造频率。正式测量时关闭悬浮读数以降低诊断 UI 的影响；全程采 Perfetto FrameTimeline 和 Window.FrameMetrics。

沿用现有设备采集入口（须先在 构建主机 终端准备 app/test APK，本轮没有构建）：

```sh
adb shell am instrument -w \
  -e class com.songguomusic.app.Round9DevicePropertiesTest#measurePreparedListContinuousScroll \
  -e measure true -e refreshHz 120 -e label r11 -e scene home \
  -e scrollTag home_scroll -e prepareSeconds 30 -e ablation NONE \
  com.songguomusic.app.test/androidx.test.runner.AndroidJUnitRunner
```

该入口仍沿用 `round10-<label>-<scene>-<ablation>-<hz>hz.json` 文件名前缀；输出 meanMs、p95Ms、overBudgetPercent、回调丢失数，**没有把 overBudgetPercent 命名为真实掉帧率**。它检查真实档位、至少 120 帧且拒绝丢回调结果。分别测 music library / playlist / search 的真实 scrollTag，另用交互 trace 测点击呈现与分页。模拟器不用于本轮复现或测量。

JVM 性质覆盖最高支持模式、同速 ID 稳定、60/90/120 各档预算、逐显示帧采样许可和 GPU in-flight 门槛；它们只证明选择/计算逻辑，不证明屏幕帧率。

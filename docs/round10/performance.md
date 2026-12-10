# 第十轮性能对照

## 结论与测量状态

没有 Android 真机、模拟器或本轮 frame timeline。下述是代码路径修改与待测方案，**不能据此宣称满帧、稳定 60/90/120Hz 或解决所有卡顿**。第九轮包改前数据也未测得。系统刷新率选择与装饰外不降帧的边界保持原样；没有改动画数字来伪造收益。

## 与流畅歌单页逐项比较

| 嫌疑对象 | 主页/音乐库与歌单歌曲列表的差异 | 本轮实际动作 | 逐项关闭的手机实测 |
| --- | --- | --- | --- |
| 每日推荐/私人雷达封面拼贴 | 推荐卡有多封面组合；歌曲行是一个封面。旧代码写好拼贴后仍在当前 Home 保留全部 tile，直到页面重建才使用整图 | 当前 Home 在整图成功解码、原 fade 完整结束后转为一个图像消费者；失败继续用原 tiles | MOSAIC 开关已接入；**未测得** |
| 毛玻璃反复录制/过滤 | 大量主页卡、音乐库整组背景在移动；歌单行没有每行一块实时毛玻璃 | 同场景独立背景过滤一次，普通卡片只变换取样；非单位映射、跨源、超预算仍走原局部 filter；背景 dirty 仍真实更新 | BLUR 开关已接入；**未测得** |
| 页面切换 | 第七轮远跳先全量预组合四个根页并等三个 vsync，再开始原本 Pager 运动 | 撤掉这层预热与三帧等待，回到 r6 的原生按需路径；原几何/时长/淡入淡出不改 | PAGER 开关针对点击翻页；视频重叠的具体 GPU 成因仍未测得 |
| 列表每帧重组 | 两者都使用 lazy 行和 key；音乐库另有背景 derivedState 的值在 composition 中随像素滚动被读 | 将该读移到测量/放置阶段；移除第二层全屏 Offscreen 纹理；新增真实布局随机滚动属性 | 属性只编译，未运行；卡片/其他行是否全量重组仍未测得 |
| 滚动时封面解码/纹理上传 | 共同 ArtworkImage 已 remember request 且 Coil 异步加载；主页另有拼贴、预取和派生图 | 减少稳态 tile 消费者；保留解码线程、原封面与淡入；没有证据支持盲目停掉滚动中的真实图像加载 | 单独暂停解码的消融、CPU decode/RenderThread upload trace **未测得** |
| 底部播放条/导航栏 | 根页面持续保留 chrome 与采样，歌单页顶部/行布局较简单；公共播放器进度原本以 State 传入局部使用 | 新增 CHROME 诊断开关，便于确认其 CPU/GPU 成本；没有证据时不冻结进度或改变导航外观 | **未测得** |

共用模糊不会把列表文字当成背景，也不会把实际内容缓存成不更新的截图。它引用真实、独立的背景 GraphicsLayer。这个优化在 20MiB/4096px 的目标限制之外退回原路径，不能断言在所有高分辨率设备上都会启用。

## 前后帧数据

下面的“超预算率”指 Window.FrameMetrics 总帧耗时超过该档预算的比例，**不是 SurfaceFlinger 丢帧计数**。真实丢帧率还需要 Perfetto FrameTimeline。每场景同设备、数据、温度、缓存状态，预热后各测至少三次；任何回调丢失、档位改变或样本不足都拒绝结果。

| 场景 | 档位 | 预算 ms | r9 平均帧耗时 / 超预算率 | r10 平均帧耗时 / 超预算率 |
| --- | ---: | ---: | --- | --- |
| 主页连续滑动 | 60Hz | 16.667 | 未测得 / 未测得 | 未测得 / 未测得 |
| 主页连续滑动 | 90Hz | 11.111 | 未测得 / 未测得 | 未测得 / 未测得 |
| 主页连续滑动 | 120Hz | 8.333 | 未测得 / 未测得 | 未测得 / 未测得 |
| 音乐库连续滑动 | 60Hz | 16.667 | 未测得 / 未测得 | 未测得 / 未测得 |
| 音乐库连续滑动 | 90Hz | 11.111 | 未测得 / 未测得 | 未测得 / 未测得 |
| 音乐库连续滑动 | 120Hz | 8.333 | 未测得 / 未测得 | 未测得 / 未测得 |
| 歌单歌曲连续滑动（流畅对照） | 60Hz | 16.667 | 未测得 / 未测得 | 未测得 / 未测得 |
| 歌单歌曲连续滑动（流畅对照） | 90Hz | 11.111 | 未测得 / 未测得 | 未测得 / 未测得 |
| 歌单歌曲连续滑动（流畅对照） | 120Hz | 8.333 | 未测得 / 未测得 | 未测得 / 未测得 |
| 页面切换/点击延迟 | 60/90/120Hz | 各档预算 | 未测得 / 未测得 | 未测得 / 未测得 |

## 真机采集入口

最终应用 APK 由终端操作方构建。相关 JVM/测试源码检查可由操作方执行：

~~~sh
./gradlew testDebugUnitTest compileDebugAndroidTestKotlin --offline --console=plain
~~~

本轮没有执行任何最终应用 APK 任务。在相同构建类型、真实账号与列表上运行已有 FrameMetrics 入口；下例要求手机当前档位为 120Hz，并给操作方 30 秒打开主页：

~~~sh
adb shell am instrument -w \
  -e class com.songguomusic.app.Round9DevicePropertiesTest#measurePreparedListContinuousScroll \
  -e measure true -e refreshHz 120 -e label r10 -e scene home \
  -e scrollTag home_scroll -e prepareSeconds 30 -e ablation NONE \
  com.songguomusic.app.test/androidx.test.runner.AndroidJUnitRunner
~~~

返回 JSON 路径为设备 external files 目录下 round10-<label>-<scene>-<ablation>-<hz>hz.json。分别在系统 60/90/120Hz 档运行，采样实际 display rate；不会通过改 window 数字假装换了物理档位。

排查消融使用同一诊断 APK，逐次把 ablation 设为 NONE、MOSAIC、BLUR、CHROME，每次只关一项。PAGER 只用于点击分页对照；竖直列表采集不会证明分页收益，仍须另外录 Perfetto/交互录像。开关只在 debug 或显式 render diagnostic 构建可用，默认全部保留；finally 恢复，不影响下一次启动。诊断构建数据用于找原因，不能混入不同构建类型的正式帧率对比。

补充设备属性：

~~~sh
adb shell am instrument -w \
  -e class com.songguomusic.app.Round10LayoutPropertiesTest \
  com.songguomusic.app.test/androidx.test.runner.AndroidJUnitRunner

adb shell am instrument -w \
  -e class com.songguomusic.app.Round9DevicePropertiesTest#round10RapidRootPageRequestsSettleOnTheLastRequestedPage \
  -e ablation NONE \
  com.songguomusic.app.test/androidx.test.runner.AndroidJUnitRunner
~~~

点击翻页消融用同一条快速点页命令，将 NONE 改为 PAGER，并同步采集 Perfetto；属性本身不输出帧率结论。

真实布局测试会在临时 Activity 内使用生产的音乐库背景组件，检查随机滚动引起真实 layout 更新而不增长 composition 次数；不改用户账号/歌单数据。快速页请求只验证最终选中与存活，不宣称测过点击延迟或渲染重叠。

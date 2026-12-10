# 第九轮性能记录

## 环境和结论

基线：`9328a1a`，第七版 `1.2.0` / versionCode `29`。本机是 4 vCPU / 8GiB 云 Linux，ADB 列表为空，无 `/dev/kvm`、Android emulator 和系统镜像。无法运行 APK；没有手机 CPU/GPU/frame timeline。第九轮未证明“顺滑 100 倍”，也未证明满帧。

原始设备检查：`docs/round9/device-check.txt`。这个限制同样影响抽屉崩溃栈和模式切换录像。

## 四个候选原因逐项核查

| 候选 | 源码证据/本轮处理 | 真机 CPU/GPU/帧实测 |
|---|---|---|
| 列表全量重组 | Playlist 已使用 LazyColumn、稳定 key/contentType，搜索列表已有 remember；没有为了凑优化改回全量 Column。装饰相位仍只在 draw 中读 | 未测得；不能把代码结构等同于“排除全量重组” |
| 封面边滑边解码/上传 | Coil 解码、Palette 和派生背景已有 IO/Default 边界；本轮保留异步加载，不改原淡入淡出。Activity 在 uiMode 切换时保留解码结果 | 未测得；主线程 drawable 转换、纹理上传可能卡顿，不能声称已排除 |
| 毛玻璃每帧重算 | 几何 mapping/commands 原本有缓存，背景 sibling 不含前景；移除原先为了降低全窗重绘而设置的固定低频门槛，仍保持 draw-only 观察和缓存 | 未测得；提高可见渲染频率可能增加 GPU 负载，需真机判断 |
| 主线程阻塞与呈现等待 | 缓存统计线程边界移到唯一 suspend 入口；推荐同 key/date 由有界锁复用；会话不重复准备；最多五专辑并发并保持结果次序 | 线程边界随机测试已测；推荐实际网络延迟、主线程时间、端到端打开耗时未测得 |

本轮去掉 HomeFlow、头像 halo、队列小条、首页时间轴/沉浸入口，以及 EGL 背景可见运动的固定帧间隔；直接使用现有 display/Compose frame clock，没有替换成写死的 60/90/120 数字。降帧只保留原设置内装饰策略。window 不再 pin 物理最高模式，跟随系统当前选择。**这些是调度代码变更，不是 FPS 实测结果。**

## 连续滑动前后数据

“掉帧率”的当前采集定义为 FrameMetrics 总帧耗时超过当档帧预算的比例；不是 SurfaceFlinger 丢帧计数。另单列采集回调丢失数，非零则拒绝该样本。需要至少 120 帧，每场景固定数据集、同设备/系统/电量/温度，先预热并明确冷/热封面缓存，改前和改后各重复三次。

| 场景 | 系统档位 | 预算 ms | 改前平均帧耗时 / 超预算率 | 改后平均帧耗时 / 超预算率 |
|---|---:|---:|---|---|
| 歌曲列表连续滑动 | 60Hz | 16.667 | 未测得 / 未测得 | 未测得 / 未测得 |
| 歌曲列表连续滑动 | 90Hz | 11.111 | 未测得 / 未测得 | 未测得 / 未测得 |
| 歌曲列表连续滑动 | 120Hz | 8.333 | 未测得 / 未测得 | 未测得 / 未测得 |
| 歌单连续滑动 | 60Hz | 16.667 | 未测得 / 未测得 | 未测得 / 未测得 |
| 歌单连续滑动 | 90Hz | 11.111 | 未测得 / 未测得 | 未测得 / 未测得 |
| 歌单连续滑动 | 120Hz | 8.333 | 未测得 / 未测得 | 未测得 / 未测得 |
| 私人雷达呈现/滑动 | 60Hz | 16.667 | 未测得 / 未测得 | 未测得 / 未测得 |
| 私人雷达呈现/滑动 | 90Hz | 11.111 | 未测得 / 未测得 | 未测得 / 未测得 |
| 私人雷达呈现/滑动 | 120Hz | 8.333 | 未测得 / 未测得 | 未测得 / 未测得 |
| 每日推荐呈现/滑动 | 60Hz | 16.667 | 未测得 / 未测得 | 未测得 / 未测得 |
| 每日推荐呈现/滑动 | 90Hz | 11.111 | 未测得 / 未测得 | 未测得 / 未测得 |
| 每日推荐呈现/滑动 | 120Hz | 8.333 | 未测得 / 未测得 | 未测得 / 未测得 |
| 页面切换 | 60/90/120Hz | 按档位 | 未测得 / 未测得 | 未测得 / 未测得 |

JVM 上并行 fixture 的执行时间不能填进这个表；Debug APK 的结果也不能替代 release 性能。当前 instrumentation 配置针对 Debug，适合发现回归，不足以证明正式包性能收益。

## 设备执行

1. 先在真实设备装相同签名的基线包，准备至少两个已登录账号/音源和足够滚动的真实歌单。不要清应用数据。相同数据、缓存状态和场景再测第九轮。
2. 本机终端编译测试 APK：`./gradlew assembleDebugAndroidTest`；安装 `app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk`。没有设备时只编译，不算运行。
3. 崩溃：先 `tools/collect-round9-device.sh /tmp/moli-before`，操作“头像→展开→顶部 ^”。复现后再次采集，以 `FATAL EXCEPTION`、版本、SDK、异常原因和完整栈定位；脚本不会清 logcat。缺少栈时不猜测补保护。
4. 抽屉随机交互：`adb shell am instrument -w -e class com.songguomusic.app.Round9DevicePropertiesTest#randomAccountSourceSwitchFoldAndSwipeSequenceDoesNotCrash com.songguomusic.app.test/androidx.test.runner.AndroidJUnitRunner`。若缺两账号会明确 skip，skip 不算通过。当前代码只采样可用 quick rows，尚不能保证两条 row 一定属于同平台不同账号，需人工补足该组合。
5. 模式反转：使用同一个 runner 的 `#randomModeReversalsKeepActivityAndSampledFramesNonWhite`。保存并恢复系统夜间模式；24 次随机切换，每次采样 20 张图、检查 Activity 不重建。**采样不是逐帧证明**，另须高帧率录像检查 1–2s 全白与玻璃区域。测试若系统 night mode 输出格式未知会失败，不能静默改系统偏好。
6. 帧采集：系统切到 60/90/120Hz 之一后运行下面命令。Instrumentation 可能重启应用，所以测试会主动 launch；在输出 `moliPreparation` 后的 30 秒内，在手机上打开目标真实列表，再由测试开始滑动。可用 `prepareSeconds` 调整准备时间（0–300 秒），不要依赖运行命令前的界面还存活：

```sh
adb shell am instrument -w \
  -e class com.songguomusic.app.Round9DevicePropertiesTest#measurePreparedListContinuousScroll \
  -e measure true -e refreshHz 120 -e label after -e scene playlist -e prepareSeconds 30 \
  com.songguomusic.app.test/androidx.test.runner.AndroidJUnitRunner
```

测试随机种子固定，执行 36 次滑动，读取 Window.FrameMetrics；实际显示模式不符、样本不足、回调丢失会拒绝。JSON 在设备应用 external files 目录，包含平均、P95、超预算比例和设备 SDK。采集的是准备好的列表滚动，首次呈现和页面切换还需独立 trace。

7. 用 Perfetto 同步记录 `gfx/view/wm`、主线程调度、CPU/GPU 和 composition tracing；在 decode、upload、DrawFrame、RenderThread、锁等待中定位耗时。没有 trace 的四个候选项继续写“未测得”。

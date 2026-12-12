# 第二十二轮：操作日志加入 FrameMetrics 阶段耗时

## 结论边界

本轮从本地提交 `cd57a6567f607d60054f1de0aa6e0384537e175f` 继续，**只扩展操作日志，不猜修性能、不改渲染或交互**。没有在 Codex 沙箱内编 APK，没有新真机日志，也没有证据表明已经恢复原版流畅。需要测试人员在同一台设备、同一路线重新录制，再按 SESSION / PAGE / FRAME 的阶段占比分析。

模型与提供方保持外层已核对的 `workbuddy` / `cn:step-5` / `max`，没有修改模型或提供方配置。

## 日志新增字段

沿用第十九轮现有日志、开关、HandlerThread、切页/手势和导出路径；格式版本升级为 `MOLI_OPERATION_LOG_V2`。每帧原有总耗时、vsync、jank、丢报告字段保留，新增：

| Android FrameMetrics 字段 | FRAME 文本字段 | 含义 |
| --- | --- | --- |
| `INPUT_HANDLING_DURATION` | `input_handling_ms` | 输入处理 |
| `ANIMATION_DURATION` | `animation_ms` | 动画 |
| `LAYOUT_MEASURE_DURATION` | `layout_measure_ms` | 布局与测量 |
| `DRAW_DURATION` | `draw_ms` | 绘制 |
| `SYNC_DURATION` | `sync_ms` | 同步 |
| `COMMAND_ISSUE_DURATION` | `command_issue_ms` | 提交绘制命令 |
| `SWAP_BUFFERS_DURATION` | `swap_buffers_ms` | 交换缓冲区 |
| `GPU_DURATION` | `gpu_ms` | GPU 阶段 |
| `UNKNOWN_DELAY_DURATION` | `unknown_delay_ms` | 系统未归类的等待 |
| `FIRST_DRAW_FRAME` | `first_draw_frame` | `true` / `false` / `unmeasured` |
| `VSYNC_TIMESTAMP` | `vsync_timestamp_ms` | 相对会话开始的 vsync 时间戳 |
| `DEADLINE` | `deadline_timestamp_ms` | 相对会话开始的截止时间戳 |
| `FRAME_TIMELINE_VSYNC_ID` | `frame_timeline_vsync_id` | 原始 vsync ID；`-1` 表示未提供 |

所有耗时在采集端保存原始纳秒，停止后格式化毫秒。负值（包括系统 `UNSET=-1`）原样保留，输出 `unmeasured`，不冒充 0ms。项目 `minSdk=26`、`compileSdk=37`；`GPU_DURATION`、`DEADLINE` 需要 API 31，`FRAME_TIMELINE_VSYNC_ID` 需要 API 36，`VSYNC_TIMESTAMP` 需要 API 26。低版本系统回调未提供的指标按 `UNSET` 输出。API 37 的 `FrameMetrics` 没有 `ACTUAL_DRAW_TIMESTAMP` 字段，因此没有凭空增加该字段。

## 汇总口径与示例

`SESSION` 覆盖本次会话保留的帧；`PAGE` 覆盖帧区间与切页区间有重叠的帧，切页起止、手势和原有总帧统计保持不变。每个阶段输出：

- `measured_<stage>_frames`：该阶段有效值帧数，排除所有负值 / `UNSET`。
- `avg_<stage>_ms`：该阶段有效测量帧的平均值。
- `max_<stage>_ms`：该阶段有效测量帧的最大值。
- `<stage>_share_pct`：`阶段有效测量均值 / 同组所有帧 TOTAL_DURATION 均值 × 100`。
- `dominant_stage`：有效阶段平均占比最大的阶段；比例并列时按日志阶段顺序取前者。
- `dominant_stage_share_pct`：该阶段的平均占比。

文件头明确写出 `stage_share_definition=measured_stage_mean_ms_div_group_mean_TOTAL_DURATION_ms_x100 measured_frames_exclude_UNSET`。阶段可能重叠，占比不能相加为 100%，也不能把各阶段之和当成总帧耗时。组平均总耗时为 0 时，已测阶段占比输出 0；空组或全 `UNSET` 输出 `unmeasured`。这些值用于定位“时间花在哪个阶段”，不直接证明某个组件就是根因。

下面是用两帧测试数据实际格式化的示例。切页从 5ms 开始，两帧都与该区间重叠，因此 SESSION 与 PAGE 的帧统计相同：

```text
MOLI_OPERATION_LOG_V2
local_only=true page_labels=fixed_enum timestamps=UTC_epoch_and_monotonic_relative_ms
frame_metric=Android_FrameMetrics_TOTAL_DURATION at_ms=INTENDED_VSYNC_TIMESTAMP jank=duration_above_refresh_budget
stage_metrics=INPUT_HANDLING_DURATION,ANIMATION_DURATION,LAYOUT_MEASURE_DURATION,DRAW_DURATION,SYNC_DURATION,COMMAND_ISSUE_DURATION,SWAP_BUFFERS_DURATION,GPU_DURATION,UNKNOWN_DELAY_DURATION
stage_share_definition=measured_stage_mean_ms_div_group_mean_TOTAL_DURATION_ms_x100 measured_frames_exclude_UNSET
stage_durations_may_overlap_not_additive=true dominant_stage=highest_mean_share ties_follow_stage_metrics_order
extra_frame_fields=FIRST_DRAW_FRAME,VSYNC_TIMESTAMP,DEADLINE,FRAME_TIMELINE_VSYNC_ID
unmeasured_metric=Android_FrameMetrics_UNSET_minus_1
privacy=no_addresses_accounts_passwords_tokens_titles_search_terms_media_ids_request_urls_coordinates upload=false
vsync_interval_may_include_idle_time=true frame_indices=zero_based_session_global
SESSION frames=2 avg_frame_ms=40.000 max_frame_ms=50.000 worst_frame=1 jank_frames=0,1 dominant_stage=GPU_DURATION dominant_stage_share_pct=40.00 measured_input_handling_frames=2 avg_input_handling_ms=5.000 max_input_handling_ms=7.000 input_handling_share_pct=12.50 measured_animation_frames=2 avg_animation_ms=3.500 max_animation_ms=5.000 animation_share_pct=8.75 measured_layout_measure_frames=2 avg_layout_measure_ms=6.000 max_layout_measure_ms=8.000 layout_measure_share_pct=15.00 measured_draw_frames=2 avg_draw_ms=10.000 max_draw_ms=12.000 draw_share_pct=25.00 measured_sync_frames=2 avg_sync_ms=3.000 max_sync_ms=4.000 sync_share_pct=7.50 measured_command_issue_frames=2 avg_command_issue_ms=1.500 max_command_issue_ms=2.000 command_issue_share_pct=3.75 measured_swap_buffers_frames=2 avg_swap_buffers_ms=6.000 max_swap_buffers_ms=7.000 swap_buffers_share_pct=15.00 measured_gpu_frames=2 avg_gpu_ms=16.000 max_gpu_ms=20.000 gpu_share_pct=40.00 measured_unknown_delay_frames=2 avg_unknown_delay_ms=1.500 max_unknown_delay_ms=2.000 unknown_delay_share_pct=3.75
PAGE index=0 utc_epoch_ms=1800000000005 from=HOME to=LIBRARY start_ms=5.000 end_ms=60.000 cancelled=false finger_ms=unmeasured frames=2 avg_frame_ms=40.000 max_frame_ms=50.000 worst_frame=1 jank_frames=0,1 dominant_stage=GPU_DURATION dominant_stage_share_pct=40.00 measured_input_handling_frames=2 avg_input_handling_ms=5.000 max_input_handling_ms=7.000 input_handling_share_pct=12.50 measured_animation_frames=2 avg_animation_ms=3.500 max_animation_ms=5.000 animation_share_pct=8.75 measured_layout_measure_frames=2 avg_layout_measure_ms=6.000 max_layout_measure_ms=8.000 layout_measure_share_pct=15.00 measured_draw_frames=2 avg_draw_ms=10.000 max_draw_ms=12.000 draw_share_pct=25.00 measured_sync_frames=2 avg_sync_ms=3.000 max_sync_ms=4.000 sync_share_pct=7.50 measured_command_issue_frames=2 avg_command_issue_ms=1.500 max_command_issue_ms=2.000 command_issue_share_pct=3.75 measured_swap_buffers_frames=2 avg_swap_buffers_ms=6.000 max_swap_buffers_ms=7.000 swap_buffers_share_pct=15.00 measured_gpu_frames=2 avg_gpu_ms=16.000 max_gpu_ms=20.000 gpu_share_pct=40.00 measured_unknown_delay_frames=2 avg_unknown_delay_ms=1.500 max_unknown_delay_ms=2.000 unknown_delay_share_pct=3.75
FRAME index=0 at_ms=0.000 frame_ms=30.000 vsync_interval_ms=unmeasured jank=true dropped_reports=0 input_handling_ms=3.000 animation_ms=2.000 layout_measure_ms=4.000 draw_ms=8.000 sync_ms=2.000 command_issue_ms=1.000 swap_buffers_ms=5.000 gpu_ms=12.000 unknown_delay_ms=1.000 first_draw_frame=true vsync_timestamp_ms=0.000 deadline_timestamp_ms=30.000 frame_timeline_vsync_id=42
FRAME index=1 at_ms=40.000 frame_ms=50.000 vsync_interval_ms=40.000 jank=true dropped_reports=0 input_handling_ms=7.000 animation_ms=5.000 layout_measure_ms=8.000 draw_ms=12.000 sync_ms=4.000 command_issue_ms=2.000 swap_buffers_ms=7.000 gpu_ms=20.000 unknown_delay_ms=2.000 first_draw_frame=false vsync_timestamp_ms=40.000 deadline_timestamp_ms=60.000 frame_timeline_vsync_id=43
```

`PAGE` 的 `finger_ms=unmeasured` 是因为该测试没有手指事件；真机滑动日志会按原有规则给出时长。此示例是离线格式化用例，不是测试人员的真机测量结果。

完整离线示例另存为 [example.txt](example.txt)，README 中的 14 行与当前格式化器实际输出逐行一致。

## 隐私、开关与开销

- 默认关闭且应用重启不续录。关闭时 `OperationLogHost` 立即返回，没有帧监听、触摸代理、HandlerThread、pager/nav flow、采集数组或写盘。
- 开启时沿用预分配的有界原始类型环形数组；九个阶段及附加字段也在启动时一次性分配。容量仍是 36,000 帧、512 次切页、2,048 个水平手势。
- 帧回调在独立工作线程读取并写固定原始槽位，不格式化、不复制快照、不创建逐帧对象、不发 Compose state、不做文件 I/O。停止后拒绝后续回调。
- 保存或分享先停止，再在 `Dispatchers.IO` 复制、计算和格式化；不上传。
- 只记录固定页面枚举、时间、手势时长、原始帧数值和系统 ID。不记 Navidrome 地址、账号、密码、token、歌名、搜索词、媒体 ID、请求 URL、异常文本或坐标；未知导航模板只记 `OTHER`。
- 设置页说明同步改为“正在记录切页、手势、帧耗时与各阶段耗时”，隐私说明明确“不上传”。没有新增开关、依赖、动画或功能。

## 保持不变的成果

没有修改渲染、玻璃、动画、切页、封面拼贴或 Navidrome 加载代码。歌单一张大封面、满帧跟手不降帧、玻璃不闪白、毛玻璃帧数开关的降帧不加回、缓存设置和既有隐私边界全部保留。包名仍为 `com.songguomusic.app`，版本仍为 `1.2.0 (29)`；Debug 签名路径与 R8 / resource shrinking 配置未改。

## 编译与离线测试

未执行 `assembleDebug`、未在 Codex 沙箱编 APK。执行了两个 Gradle 入口，但均在任务开始前失败：

```text
./gradlew compileDebugKotlin compileDebugAndroidTestKotlin --offline --no-daemon
./gradlew testDebugUnitTest --offline --no-daemon
Could not determine a usable wildcard IP for this machine
```

日志见 [gradle-compile.log](gradle-compile.log)、[gradle-test.log](gradle-test.log)，退出码均为 1。因此**不能声称完整 Gradle Android 编译已通过**。

使用缓存依赖和已生成 Java/R/Room 源码，对当前源码做了不编 APK 的离线 Kotlin 编译与 JUnitCore：416 个主 Kotlin、6 个缓存生成 Room Kotlin、44 个 JVM 测试 Kotlin、2 个 Android-test Kotlin 全部编译退出 0；编译输出中没有旧 app Kotlin classes。此检查不重跑 AGP/KSP/资源打包/R8，也不等于完整 Android 构建。结果和源码哈希见 [validation.json](validation.json)。

JUnit **203 执行、200 通过、3 失败、0 忽略、0 assumption skip**。本轮新增 9 项、操作日志测试合计 28 项，隔离运行 **28/28 通过**，同一份编译输出重复运行 20 次均通过。3 个失败都是既有 `NavidromeLocalHttpTest` 在 `ServerSocket.bind` 时遇到 `Operation not permitted`，覆盖真实 HTTP、真实失败响应、取消；没有跳过或记成通过，需外层完整重跑。全量失败清单见 [validation.json](validation.json)。

新增测试覆盖九阶段和附加字段保留、`UNSET` 排除、各阶段平均/最大/占比、最高阶段与并列顺序、零分母、空组、环形覆写、负值、并发阶段与时间戳一致性，以及 SESSION / PAGE 精确输出格式。核心验证命令为：

```sh
MOLI_TEST_CLASS=com.songguomusic.app.diagnostics.OperationLogTest python3 .codex-work/round22/offline-check.py
python3 .codex-work/round22/offline-check.py
```

可复现脚本 [offline-check.py](offline-check.py) 和 [Round22JUnitRunner.java](Round22JUnitRunner.java) 需分别放回 `.codex-work/round22/offline-check.py` 和 `.codex-work/round22/Round22JUnitRunner.java` 使用。`git diff --check` 通过。

## 包与本地提交

**本轮 Debug APK 未由 Codex 编译：APK 大小、SHA256、实际包名、版本、签名和覆盖安装均待外层 构建主机 终端编后核对。** 不拿历史约 17MB 产物冒充本轮产物；本轮没有新增依赖或资源，但只有外层编后才能报告实际大小。

主仓库 `.git` 在沙箱内只读，沿用前几轮的可写本地 git/bundle 方式，在 `.codex-work/round22-local.git` 准备以 `cd57a656` 为父的单个提交，并导出 `.codex-work/round22.bundle`。最终提交号与 bundle SHA256 以 `.codex-work/round22-local-commit.json` 为准；该文件不进入提交，避免 amend 自引用。没有 push、tag、Release 或 reset。

外层 构建主机 终端先导入准备好的同一个提交，再编包和核对：

```sh
bash docs/round22/import-local-commit.sh
./gradlew testDebugUnitTest compileDebugKotlin compileDebugAndroidTestKotlin assembleDebug --offline
python3 tools/verify_debug_apk.py
```

除脚本输出大小、包名、版本、SHA256 和签名有效外，还须把 signer certificate SHA256 与第二十一轮可覆盖安装包或设备已安装包比较；“签名有效”本身不能证明能覆盖装。

## 真机待验收

- 测试人员重新录制，覆盖首页静止、进入/离开封面墙、连续水平切页、深色与浅色切换。
- 比较平均帧、p90、长帧和切页最大帧，再按 SESSION / PAGE 的阶段平均、最大、占比与 `dominant_stage` 定位；同时查看 FRAME 长帧落在哪个阶段。
- 注意 `dropped_reports` 是系统帧报告积压数，不是渲染器丢帧数；阶段耗时可能重叠；低版本或系统未测字段会是 `unmeasured`。
- 在获得新日志前，本轮只能声称“已加细日志”，不能声称流畅度已修复。

# 第二十四轮：构建形态与卡顿核对

**Profile 合并构建失败已追加修复，当前交接和重跑命令见 [fix/README.md](fix/README.md)。以下原轮次记录中的 `round24.bundle` 仅用于导入原始提交。**

本轮从第二十三轮提交 `57f7a3f` 继续。未改模型或提供方配置，未读取或输出密钥；未 reset、push、tag 或建 Release。真机细日志仍待茉莉复测，本轮不宣称已经修复卡顿。

## 构建形态结论

第二十三轮的 Debug APK 已有 `isMinifyEnabled=true`、`isShrinkResources=true`、`androidx.profileinstaller:profileinstaller`，并使用 `app/src/main/baseline-prof.txt`。因此 R8、资源收缩和 profileinstaller 并非 Debug 与原版的差异。工作区上一轮产物的可复核证据是：17,358,959 bytes，SHA-256 `0c953e85bec1038fe2e16f628d29b42f276371bfd16d2e13ea0251fafca6d8e9`，`com.songguomusic.app`，`1.2.0 (29)`，Debug certificate SHA-256 `2612029d65f3b3004982f045a709fca6be740d31fa5e4a799c57ad37780213af`，v2=true，`application-debuggable` 存在；ZIP 中没有 `assets/dexopt/baseline.prof` 或 `.profm`。这是历史工作区产物，不是本轮最终 APK。

原版 `ac051fc` 源码的 release 是 non-debuggable + R8/shrink，debug 默认未 minify；原版也已有相同 67 行 Baseline Profile 与 profileinstaller。没有茉莉安装的原版 APK，不能从源码断言其实际 build type、签名、包大小或设备 dexopt 状态。

新增 `optimized` build type：继承 release 的 R8/resource shrinking 和 release 编译行为，`isDebuggable=false`，强制使用同一个 Debug certificate，因此包名、版本和覆盖安装身份保持不变。按本地 AGP 9.3.2 字节码任务接线，non-debuggable、minified 变体应生成并打包 Binary ART Profile（最终仍由外层核验）；`profileinstaller` 的 manifest initializer/receiver 仍由依赖提供。Baseline Profile 与新增 startup hints 现位于专用目录 `app/src/main/profiles/`（修复前分别为 `app/src/main/baseline-prof.txt`、`app/src/main/startup-prof.txt`），后者仅给 Application/MainActivity 启动入口（源码推导 hints，未经设备录制）；两个文本均用 AGP profgen 实际解析通过。没有开启未知的 R8 规则，现有规则继续保留 kotlinx.serialization、Retrofit、Room、OpenCC、Backdrop 和 WebView bridge 的反射面。

`optimized` 仍有 R8 反射/序列化风险；沿用规则不等于运行时验证通过。外层需验证 Navidrome 连接/推荐/歌单/播放/缓存恢复、Room 数据、插件 WebView 与恢复安装数据。原 Debug 也已有 R8，但 non-debuggable R8 会采用不同优化行为；未因体积继续扩大混淆。

外层 mlh 终端先导入已准备的单个本地提交（主 `.git` 只读，bundle 位于 `.codex-work/round24.bundle`），再最终构建：

```sh
bash docs/round24/import-local-commit.sh --prepared
GRADLE_USER_HOME=.codex-work/cache/gradle-user ./gradlew testOptimizedUnitTest compileOptimizedKotlin assembleOptimized --offline --no-daemon
python3 tools/verify_optimized_apk.py --reference-apk app/build/outputs/apk/debug/app-debug.apk
```

外层已有 Debug APK 建议先复制到 `/tmp/moli-round23-reference.apk`，并在 verification 时用它作为 `--reference-apk`；不要用本轮 Debug 重编产物代替上一轮对照。

预期 APK：`app/build/outputs/apk/optimized/app-optimized.apk`。核验脚本检查包名/版本、`debuggable=false`、Debug 证书、v2 签名、Baseline Profile 两个 ZIP 条目、profileinstaller manifest、R8 mapping、ZIP 对齐、SHA-256 和 APK 内容构成。设备是否实际 dexopt/AOT 以及帧耗时必须由真机验证，APK 内 profile 存在本身不等于设备已经编译。

## 同屏内容与 unknown_delay

源码逐项对照原版 v1.0.29 和第二十三轮：推荐卡仍为 92dp，拼贴仍为 3 行；Navidrome 每次推荐最多 30/35 首，拼贴布局和 `RecommendationMosaicCache` 与原版路径一致；封面加载通过测量尺寸或 CDN/已验证 Subsonic rendition 限制下载尺寸。推荐卡背景采样仍为 `recommendationCardHeight * 2` 并限制在 256–600px。玻璃 blur/raster buffer 与原版相同，未改半径、采样或动画。

Navidrome 网络、缓存磁盘、JSON 投影在 IO；拼贴合成在 Default；日志 FrameMetrics 回调使用独立 HandlerThread。主线程仍有推荐成员身份组装和 SHA-256 key 生成，但没有设备 trace 能证明它是 `unknown_delay` 根因，所以本轮没有猜测性搬运。

## 验证

- AGP profgen：`app/src/main/baseline-prof.txt` 与 `app/src/main/startup-prof.txt` 均解析通过。
- 离线 JVM/源码检查：`python3 docs/round24/offline-check.py`；主源码 416、生成 Room Kotlin 6、JVM 测试 45、Android-test 2 编译退出 0；JUnit 208 执行，205 通过，3 失败，0 忽略，0 assumption skip。
- 3 个失败均为既有 `NavidromeLocalHttpTest` 的 `ServerSocket.bind` 被沙箱以 `Operation not permitted` 拒绝，不是新增断言失败；相关测试逻辑在上一轮同样失败。
- Gradle/AGP 在本沙箱启动前因 `Could not determine a usable wildcard IP for this machine` 失败，未在沙箱编 APK。外层必须按上面的命令编译和核验。

本轮不报告最终 APK 大小、SHA-256、签名、Profile 打包结果或真机帧数据；这些必须以外层最终构建和茉莉真机细日志为准。

## 对照数据与复测边界

静态可复现证据在 `audit.py` / `audit.json`。`RecommendationCoverMosaic`、`RecommendationCoverTiles` 与原版逐字节相同，DemoLiquidGlass 仅少末尾空行，GlassConfig 与 GlassOpticsAndBackdrop 对照见 JSON。同样的 30 首生成 3×10 网格，35 首生成 3×12（1 个空位），缓存命中是一张整卡图；这不是实机同屏计数。Navidrome 新数据分支替换推荐槽位，原版没有 Navidrome 数据，原版各平台实际登录/歌曲数未知，不能声称真实同屏图数或解码像素相同。

历史 17,358,959-byte 包 ZIP payload 构成：DEX 14,053,770，resources 1,826,575，assets 749,791，native 67,480，other 537,903，ZIP/签名/对齐开销 123,440 bytes。最终优化包预计仍在约 17MB 量级，**没有实际构建，不能保证或用历史值替代**；没有新增依赖、删资源或改 R8 规则来追体积。

AGP 9.3.2 `PackageAndroidArtifact$CreationAction` bytecode 在 getDebuggable=true 时跳过 BINARY_ART_PROFILE / BINARY_ART_PROFILE_METADATA 输入；这与历史 Debug APK 无 profile 条目相符。`ApplicationTaskManager` 注册 profile merge/compile，R8 startup optimization 默认 true，新增精确入口 hints 由 R8 重写布局，不把启动 profile 当帧耗时修复证据。摘录在 `agp-evidence.txt`，均取自本地缓存 AGP jar。

真机覆盖安装 `adb install -r app/build/outputs/apk/optimized/app-optimized.apk` 后，先正常启动让 profileinstaller 写入 profile。若要测 AOT 对照，外层可执行 `adb shell cmd package compile -m speed-profile -f com.songguomusic.app`，随后 `adb shell dumpsys package dexopt` / `adb shell dumpsys package com.songguomusic.app` 查看设备支持的 dexopt 输出（命令支持取决于系统）。adb 返回成功或 APK 含 profile 都不能单独证明所有方法已 AOT。保持同设备/刷新率/源/操作、数据缓存与热身条件，另录冷启动和热身后的细日志，比较 COMMAND_ISSUE、UNKNOWN_DELAY、GPU、animation；必要时用 Perfetto 看 Main/RenderThread 调度与 ART JIT/GC。没有设备 trace，不能把高 command_issue/unknown_delay 归因于 Debug，也不能说已修好。

边界：本轮 UI/动画生产 Kotlin 完全未改；歌单大封面、跟手满帧路径、玻璃白闪修复、缓存、细日志均沿用第 23 轮，没有新功能/依赖/降帧开关。Navidrome 离线测试覆盖不等于真实服务器可用，真机连接仍待验。

工具核验 4 项通过，范围见 `tool-checks.log`；历史包只做 unsigned ZIP probe（`zip-probe.json`），无重签/无编包。完整编译输出在 `.codex-work/round24-validation/`，提交的 `compilation.json` 保存当前主/测试源码哈希；JVM 全量结果见 `junit.json` / `tests.log`。

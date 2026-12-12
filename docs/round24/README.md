# 第二十四轮：optimized 构建与 Profile 核验（fix5）

**当前交接以 fix5 为准。** optimized 保留 `initWith(debug)`、`isDebuggable=false`、`isShrinkResources=false`、Debug 签名、包名 `com.songguomusic.app`、版本 `1.2.0 (29)`。仅为 optimized 追加 `app/proguard-optimized.pro` 的 `-dontoptimize`，关闭 R8 optimization；继承的 minify、代码收缩、混淆、默认 ProGuard 文件和所有现有 keep 规则继续保留。Debug、release、benchmark 及业务/UI 代码不变；不增加依赖，不使用 stored DEX 或填充。

## 大小根因与变量隔离

外层 fix4 重编 **BUILD SUCCESSFUL**，APK 为 **9,438,733 bytes**，仍未达到 **16–18 MB**。关闭资源收缩只比 fix2 增加约 0.56 MB，不能解释主要差异。参考 Debug 的 DEX 压缩体积合计 **14,053,770 bytes**，optimized 约 **5.68 MB**；两者均为 DEFLATE，主要差异来自 non-debuggable 构建激活的 R8 optimization，它同时改变 DEX 原始体积与可压缩性。fix4 的资源收缩主因判断已被本次证据修正，旧日志仅保留作历史记录。

optimized 与 Debug 的**预期行为差异只有 `debuggable=false` + Baseline/Startup Profile**。为隔离这些变量，显式关闭资源收缩与 R8 optimization，对齐 Debug 的实际处理行为，恢复 Debug 相近的 DEX 行为与包大小。`-dontoptimize` 仅关闭优化，不关闭 minify、代码收缩或混淆；不修改共享 keep 规则。默认 DEX DEFLATE、Debug 签名、包名与版本继续继承。Manifest、BuildConfig（DEBUG/BUILD_TYPE）、R8 输出及 Profile 引起的 DEX 布局仍可随变体变化，不声称 APK 逐字节相同。

这是针对变量隔离与包大小的配置修正；**fix5 最终是否达到 16,000,000–18,000,000 bytes 必须由外层重编确认**。历史大小不作为 fix5 构建结果，也不能为达到门槛改用 stored DEX、加填充或加依赖。

## Baseline / Startup Profile

保留 `app/src/main/profiles/baseline-prof.txt` 和 `startup-prof.txt`，专用输入目录隔离见 [fix/README.md](fix/README.md)。non-debuggable optimized 沿 AGP 的 ART Profile 编译/打包路径工作：

- Baseline Profile 应生成 APK 条目 `assets/dexopt/baseline.prof` 和 `baseline.profm`，核验其 magic 和长度。
- Startup Profile 是 R8 的启动布局输入，不是独立 `startup.prof` ZIP 条目；不能通过寻找这个条目来判断成功。
- ProfileInstaller initializer/receiver 必须在最终 Manifest 中。APK 含 Profile 不等于真机已完成 dexopt/AOT。

AGP 9.3.2 profile DSL 编译、执行及两个 HRF 输入实际解析通过，见 [fix5/profile-config.log](fix5/profile-config.log)。这不代替最终 APK 检查。

## 验证与构建边界

`tools/verify_optimized_apk.py` 保留强制 `--reference-apk`，检查 **16,000,000–18,000,000 bytes（十进制 MB，含边界）**、`debuggable=false`、包名/版本/Debug 证书与参考包一致、v2 签名、两个 Baseline Profile 条目、ProfileInstaller、R8 mapping、ZIP 对齐、全部 `classes*.dex` 为 DEFLATE 且至少存在一个 DEX，并报告 SHA-256 与 ZIP 构成。校验逻辑未放宽。

离线验证命令：

```sh
PYTHONDONTWRITEBYTECODE=1 python3 docs/round24/fix5/check-config.py
PYTHONDONTWRITEBYTECODE=1 python3 docs/round24/fix/check-profile-config.py
```

覆盖既有 verifier 大小上下边界/越界拒绝、同包名/版本/签名、debuggable 拒绝、Profile 缺失/损坏、DEFLATE multi-DEX、stored secondary DEX/无 DEX 拒绝及 ZIP compaction 内容/压缩方法保持。另用缓存 AGP 9.3.2 编译完整 optimized DSL，并用其内置 R8 实际读取生产 `-dontoptimize` 规则，检查代码收缩、混淆继续生效及小型 fixture 执行结果。fixture 是临时测试文件，不是交付 APK。规则/DSL 验证和 Profile 输入解析结果见 [fix5/checks.log](fix5/checks.log)、[fix5/profile-config.log](fix5/profile-config.log)。这些检查不能替代完整 assemble 或最终 APK 验收。

本次尝试 `testOptimizedUnitTest compileOptimizedKotlin assembleOptimized --offline --no-daemon`，Gradle 在启动阶段报 `Could not determine a usable wildcard IP for this machine`，退出 1，见 [fix5/gradle.log](fix5/gradle.log)。**沙箱没有生成 fix5 APK，不能宣称 assemble、16–18 MB、签名或 Profile 打包通过；外层终端须重编。** 沙箱现存 APK 为历史产物。UI/业务未改，不重复历史业务 JVM 套件；原始轮次三个网络测试因沙箱禁止 ServerSocket.bind 失败，不能宣称真机或网络全通过。

## 本地提交与 bundle 交接

主工作区 `.git` 只读，在隔离仓库本地提交。交接 `.codex-work/round24-fix5.bundle`，仅含以 `d8d38510cfaf0e975ee47ead05ebc76be89f5bfd`（fix4）为父的一条提交。提交号及 bundle SHA-256 见 `.codex-work/round24-fix5-local-commit.json`。未 push、tag 或创建 Release，未打印密钥。

外层工作区已经保留本次准备文件、HEAD 仍为 fix4 时，从仓库根目录执行：

```sh
bash docs/round24/import-optimization-fix.sh --prepared
# 仅在参考路径尚不存在时保存历史 Debug 包，不能换成本轮重编的 Debug。
test -f /tmp/moli-round23-reference.apk || cp app/build/outputs/apk/debug/app-debug.apk /tmp/moli-round23-reference.apk
GRADLE_USER_HOME=.codex-work/cache/gradle-user ./gradlew testOptimizedUnitTest compileOptimizedKotlin assembleOptimized --offline --no-daemon
PYTHONDONTWRITEBYTECODE=1 python3 tools/verify_optimized_apk.py --reference-apk /tmp/moli-round23-reference.apk
```

从干净 fix4 工作区导入时，先把本次 `import-optimization-fix.sh` 复制到仓库外，然后从仓库根目录执行：

```sh
bash /tmp/import-optimization-fix.sh .codex-work/round24-fix5.bundle
```

导入脚本核验父提交、单提交 bundle、工作区/index 与目标树一致后再移动 HEAD，不 reset/push/tag；不提交既有 Python 字节码。prepared 和 clean 两种导入验证日志保存在 `.codex-work/round24-fix5-import-checks.log`。

预期产物 `app/build/outputs/apk/optimized/app-optimized.apk`；大小不合格则 verify 必须失败。verify 成功后另行覆盖安装和复测 Navidrome 连接/推荐/歌单/播放/缓存恢复、Room 数据、插件 WebView 与安装数据保留。

## 性能结论的边界

推荐卡 92dp、拼贴 3 行、每次推荐最多 30/35 首、封面尺寸限制、玻璃参数与动画沿用第 23 轮。既有静态对照见 `audit.py` / `audit.json`；没有设备 trace，不能把 `UNKNOWN_DELAY` 或 `COMMAND_ISSUE` 直接归因于 Debug，也不宣称卡顿已修复。

真机 `adb install -r app/build/outputs/apk/optimized/app-optimized.apk` 后正常启动，让 ProfileInstaller 写入 Profile；设备支持时可执行 `adb shell cmd package compile -m speed-profile -f com.songguomusic.app` 并查看 dexopt 输出。同设备/刷新率/源/操作、缓存与热身条件下分别记录冷启动及热身后的细日志，必要时用 Perfetto 检查 Main/RenderThread 调度及 ART JIT/GC。adb 成功或 APK 含 Profile 都不能单独证明所有方法已 AOT。

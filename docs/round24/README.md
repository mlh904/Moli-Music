# 第二十四轮：optimized 构建与 Profile 核验（fix6）

**当前交接以 fix6 为准。** optimized 保留 `initWith(debug)`，显式设置 `isDebuggable=false`、`isMinifyEnabled=false`、`isShrinkResources=false`，继承 Debug 签名、包名 `com.songguomusic.app`、版本 `1.2.0 (29)` 与默认 DEX DEFLATE 压缩。不增加依赖，不使用 stored DEX 或填充；Debug、release、benchmark 及业务/UI 代码不变。

## 大小根因与变量隔离

外层 fix5 重编 **BUILD SUCCESSFUL**，`app-optimized.apk` 为 **11,732,610 bytes**，仍未达到 **16–18 MB**。`-dontoptimize` 比 fix4 仅增加约 2.29 MB，因为它仍允许 non-debuggable 的 R8 代码收缩/tree-shaking 与混淆。参考 Debug：APK **17,358,959 bytes**、DEX 原始体积合计 **35,273,408 bytes**、DEX 压缩体积合计 **14,053,770 bytes**；此前 optimized DEX 原始体积约 10.97 MB。fix5 将剩余大小差异归因于 optimization 的判断不完整，旧日志保留为历史记录。

**optimized 不是 release 混淆包，而是非 debuggable 的 Debug 代码 + Baseline/Startup Profile，用于隔离 debuggable 与 Profile 两个变量。** 为匹配 Debug 实际保留的代码与资源，本次完全关闭 minify 和资源收缩。移除 optimized 专用 `-dontoptimize` 文件及引用：无 minify 时 R8 不运行，该规则已无作用，保留会误导后续维护者。继承的共享 ProGuard/keep 配置不改动，当前 optimized 不执行这些规则。

此处“Debug 代码一致”指保留同一代码/依赖集合，不声称 APK 或 DEX 字节一致。Manifest、BuildConfig（DEBUG/BUILD_TYPE）、D8 的 debug/release 模式、DEX 合并/布局及 Profile 都可能产生变体差异。**fix6 是否达到 16,000,000–18,000,000 bytes 必须由外层重编确认。** 历史大小不作为本轮构建结果。

## 无 minify 的 Baseline / Startup Profile

保留 `app/src/main/profiles/baseline-prof.txt` 和 `startup-prof.txt` 原文及专用输入目录，目录隔离见 [fix/README.md](fix/README.md)。缓存 AGP 9.3.2 的实现检查见 [fix6/agp-evidence.txt](fix6/agp-evidence.txt)：

- `CompileArtProfileTask` 在 minify=false 时使用 `MERGED_ART_PROFILE`，通过空 obfuscation map 匹配实际 DEX；不依赖 R8 mapping。
- Baseline 与 Startup 的 HRF 均参与本项目目录合并。Startup 的类和 `S` 方法标志随二进制 `assets/dexopt/baseline.prof` / `baseline.profm` 打包；没有独立的 `startup.prof` ZIP 条目。
- non-debuggable 的 D8 DEX 合并仍接收 `MERGED_STARTUP_PROFILE` 布局提示；关闭 minify 不等于关闭 Startup 输入。
- 最终 Manifest 必须保留 ProfileInstaller initializer/receiver。APK 含 Profile 不等于真机已完成 dexopt/AOT。

`tools/CheckOptimizedProfiles.java` 使用与构建相同的缓存 AGP profgen，读取最终 APK 的两个编译 Profile，核对每个 Profile DEX 的校验和，用空映射严格解析为实际类/方法，再将生产 Baseline/Startup HRF 在该 APK 上解析的全部规则及标志逐项核对。额外要求两个启动类和各自 `onCreate` 方法以原始名称存在，避免仅验证 magic 而漏掉空 Profile 或旧混淆名。该检查由 verify 强制执行，不使用磁盘中可能残留的历史 mapping。

## 验证与构建边界

`tools/verify_optimized_apk.py` 保留强制 `--reference-apk`，检查 **16,000,000–18,000,000 bytes（十进制 MB，含边界）**、`debuggable=false`、同包名/版本/Debug 签名、v2 签名、两个 Baseline Profile 条目、ProfileInstaller、ZIP 对齐、至少一个 DEX 且全部 `classes*.dex` 为 DEFLATE，并报告 SHA-256 与 ZIP 构成。移除 R8 mapping 必须存在的要求，因为无 minify 不生成该产物；改为以上 Profile/DEX 实际匹配。Gradle 的 optimized ZIP 压缩调用也不再传 `--shrink-enabled`，Debug 保持原有行为。

离线验证命令：

```sh
PYTHONDONTWRITEBYTECODE=1 python3 docs/round24/fix6/check-config.py
PYTHONDONTWRITEBYTECODE=1 python3 docs/round24/fix/check-profile-config.py
```

[fix6/checks.log](fix6/checks.log) 覆盖大小上下边界及越界拒绝、同包名/版本/签名、实际 identity helper 对 debuggable/错误版本/错误证书的拒绝、Profile 缺失/损坏与匹配失败传播、无需 mapping、DEFLATE multi-DEX、stored secondary DEX/无 DEX 拒绝和 ZIP compaction 内容/压缩方法保持。另编译实际 optimized DSL，并用生产 HRF、历史 Debug DEX 和空混淆映射生成临时二进制 Profile ZIP，确认规则匹配、错配校验和拒绝，以及二进制格式正确但缺失生产规则的 Profile 拒绝。这些 ZIP 是测试夹具，不是本轮 APK。HRF DSL 编译、执行及两个文件的解析见 [fix6/profile-config.log](fix6/profile-config.log)。

本次尝试 `testOptimizedUnitTest compileOptimizedKotlin assembleOptimized --offline --no-daemon`，Gradle 在启动阶段报 `Could not determine a usable wildcard IP for this machine`，退出 1，见 [fix6/gradle.log](fix6/gradle.log)。**沙箱未生成 fix6 APK，不能宣称 assemble、16–18 MB、签名或最终 Profile 打包通过；外层终端须重编。** AGP 实现检查与真实 profgen 夹具确认路径可用，最终打包及类名一致性仍由重编后 verify 验收。沙箱现存 APK 均为历史产物。UI/业务未改，不重复历史业务 JVM 套件；没有真机测试结果。

## 本地提交与 bundle 交接

主工作区 `.git` 只读，在隔离仓库本地提交。交接 `.codex-work/round24-fix6.bundle`，仅含以 `5ded7221bc92af48686515e0dc8d076e171ea4dd`（fix5）为父的一条提交。提交号及 bundle SHA-256 见 `.codex-work/round24-fix6-local-commit.json`。未 push、tag 或创建 Release，未打印密钥。

外层工作区已经保留本次准备文件、HEAD 仍为 fix5 时，从仓库根目录执行：

```sh
bash docs/round24/import-minify-fix.sh --prepared
# 仅在参考路径尚不存在时保存历史 Debug 包，不能换成本轮重编的 Debug。
test -f /tmp/moli-round23-reference.apk || cp app/build/outputs/apk/debug/app-debug.apk /tmp/moli-round23-reference.apk
GRADLE_USER_HOME=.codex-work/cache/gradle-user ./gradlew testOptimizedUnitTest compileOptimizedKotlin assembleOptimized --offline --no-daemon
PYTHONDONTWRITEBYTECODE=1 python3 tools/verify_optimized_apk.py --reference-apk /tmp/moli-round23-reference.apk
```

从干净 fix5 工作区导入时，先把本次 `import-minify-fix.sh` 复制到仓库外，然后从仓库根目录执行：

```sh
bash /tmp/import-minify-fix.sh .codex-work/round24-fix6.bundle
```

verify 默认读取 `.codex-work/cache/gradle-user`（或环境 `GRADLE_USER_HOME`）内的构建缓存；其他路径可传 `--gradle-user-home /path/to/gradle-cache`。不启动 Gradle，不下载依赖。

导入脚本核验父提交、单提交 bundle、工作区/index 与目标树一致后再移动 HEAD，不 reset/push/tag；不提交既有 Python 字节码。prepared 和 clean 两种导入验证日志保存在 `.codex-work/round24-fix6-import-checks.log`。

预期产物 `app/build/outputs/apk/optimized/app-optimized.apk`；大小或 Profile/DEX 不合格则 verify 必须失败。成功后另行覆盖安装和复测 Navidrome 连接/推荐/歌单/播放/缓存恢复、Room 数据、插件 WebView 与安装数据保留。

## 性能结论的边界

推荐卡 92dp、拼贴 3 行、每次推荐最多 30/35 首、封面尺寸限制、玻璃参数与动画沿用第 23 轮。既有静态对照见 `audit.py` / `audit.json`；没有设备 trace，不能把 `UNKNOWN_DELAY` 或 `COMMAND_ISSUE` 直接归因于 Debug，也不宣称卡顿已修复。

真机 `adb install -r app/build/outputs/apk/optimized/app-optimized.apk` 后正常启动，让 ProfileInstaller 写入 Profile；设备支持时可执行 `adb shell cmd package compile -m speed-profile -f com.songguomusic.app` 并查看 dexopt 输出。同设备/刷新率/源/操作、缓存与热身条件下分别记录冷启动及热身后的细日志，必要时用 Perfetto 检查 Main/RenderThread 调度及 ART JIT/GC。adb 成功或 APK 含 Profile 都不能单独证明所有方法已 AOT。

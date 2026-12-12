# 第二十四轮：optimized 构建与 Profile 核验（fix4）

**当前交接以 fix4 为准。** optimized 保留 `initWith(debug)`、`isDebuggable=false`、Debug 签名、包名 `com.songguomusic.app`、版本 `1.2.0 (29)`；显式设置 `isShrinkResources=false`，撤销 fix3 的 `useLegacyPackaging=false` / stored DEX 回调，恢复 AGP 默认的 DEX DEFLATE。未增加依赖，未改业务、动画、玻璃、Navidrome、minify 或 ProGuard 规则。

## 大小根因与预期差异

外层本次分析指出：Debug 虽声明 `isShrinkResources=true`，但 debuggable 构建实际跳过资源收缩；optimized 关闭 debuggable 后激活该步骤，导致大量资源被替换或删除。仅 `initWith(debug)` 无法保留 Debug 的实际资源内容。fix4 在 optimized 中显式关闭资源收缩，以恢复 Debug 的资源保留行为；Debug、release、benchmark 的声明不变。

optimized 与 Debug 的**预期行为差异只有 `debuggable=false` 和 Baseline/Startup Profile 支持**。资源收缩的 DSL 值不同，是为了对齐实际资源保留行为。保留 Debug 的 R8/minify、ProGuard、签名和默认 DEX 压缩策略；不加填充、不删除资源来凑大小。Manifest、BuildConfig（DEBUG/BUILD_TYPE）、R8 输出及 Profile 带来的 DEX 布局可随变体变化，不能声称两个 APK 逐字节相同或只差两个 ZIP 条目。

历史包及本地 ZIP 复核（bytes）：

| 项目 | 参考 Debug | fix2 optimized |
| --- | ---: | ---: |
| APK 文件 | 17,358,959 | 8,882,170 |
| 所有 ZIP 条目压缩合计 | 17,235,519 | 8,774,203 |
| 所有 ZIP 条目解压合计 | 41,559,842 | 17,176,689 |
| 本地 DEX 压缩合计 | 14,053,770 | 5,675,742 |
| 本地 DEX 解压合计 | 35,273,408 | 10,973,584 |
| DEX 压缩方法 | 8（DEFLATE） | 8（DEFLATE） |

**证据差异：**任务文件的外层分析称参考 DEX 压缩体积约 5.95 MB、optimized 约 5.68 MB；本地参考包复核得到上表 14,053,770 bytes，不能将两者写成一致。文件大小及 ZIP 总计与外层一致，但本地统计不能单独证明全部差异均来自资源。仍按外层确认的资源收缩根因修正配置；最终是否恢复 **16–18 MB** 必须由外层重编核验。复核脚本及结果见 [fix4/check-fix.py](fix4/check-fix.py)、[fix4/checks.log](fix4/checks.log)。

fix3 仅改 stored DEX，按 fix2 现有 DEX 增量估算约 14.18 MB，仍不足目标，且与 Debug 的 DEFLATE 不一致，因此撤销。旧 [fix3/check-packaging.py](fix3/check-packaging.py) 和其日志保留为历史证据，不是当前配置的验证入口。fix2 的 verifier 回归脚本已同步当前资源策略与 DEFLATE fixture。

## Baseline / Startup Profile

保留 `app/src/main/profiles/baseline-prof.txt` 和 `startup-prof.txt`，专用输入目录隔离见 [fix/README.md](fix/README.md)。non-debuggable optimized 沿 AGP 的 ART Profile 编译/打包路径工作：

- Baseline Profile 应生成 APK 条目 `assets/dexopt/baseline.prof` 和 `baseline.profm`，核验其 magic 和长度。
- Startup Profile 是 R8 的启动布局输入，不是独立 `startup.prof` ZIP 条目；不能通过寻找这个条目来判断成功。
- ProfileInstaller initializer/receiver 必须在最终 Manifest 中。APK 含 Profile 不等于真机已完成 dexopt/AOT。

AGP 9.3.2 profile DSL 编译、执行及两个 HRF 输入实际解析通过，见 [fix4/profile-config.log](fix4/profile-config.log)。这不代替最终 APK 检查。

## 验证与构建边界

`tools/verify_optimized_apk.py` 强制 `--reference-apk`，检查 **16,000,000–18,000,000 bytes（十进制 MB，含边界）**、`debuggable=false`、包名/版本/Debug 证书与参考包一致、v2 签名、两个 Baseline Profile 条目、ProfileInstaller、R8 mapping、ZIP 对齐、全部 `classes*.dex` 为 DEFLATE 且至少存在一个 DEX，并报告 SHA-256 与 ZIP 构成。

离线回归通过：大小上下边界及越界拒绝、同包名/版本/签名、debuggable 拒绝、Profile 缺失/损坏、DEFLATE multi-DEX、stored secondary DEX/无 DEX 拒绝、ZIP compaction 保持内容与压缩方法。历史 8,882,170-byte 包仍被拒绝。fixture 是 unsigned ZIP 测试文件，不是交付 APK；没有通过填充实际产物达到大小门槛。复验命令：

```sh
PYTHONDONTWRITEBYTECODE=1 python3 docs/round24/fix4/check-fix.py
PYTHONDONTWRITEBYTECODE=1 python3 docs/round24/fix/check-profile-config.py
```

完整构建已尝试 `testOptimizedUnitTest compileOptimizedKotlin assembleOptimized --offline --no-daemon`，Gradle 在启动阶段报 `Could not determine a usable wildcard IP for this machine`，退出 1，见 [fix4/gradle.log](fix4/gradle.log)。**沙箱没有生成 fix4 APK，不能宣称 assemble、最终大小、签名或 Profile 打包已通过。** 现存 optimized APK 仍是历史 fix2 产物；外层终端须重编。UI 代码未改，本次不重跑历史业务 JVM 套件；原始轮次编译/JUnit 记录保留于本目录，其中三个网络测试因沙箱禁止 ServerSocket.bind 失败，不能宣称真机或网络全通过。

## 本地提交与 bundle 交接

主工作区 `.git` 只读，在隔离仓库本地提交，交接 `.codex-work/round24-fix4.bundle`；它只包含以 `2b73106ddfa0bda3adf2de265fc59bb311da4364`（fix3）为父的一条提交。提交号及 bundle SHA-256 见 `.codex-work/round24-fix4-local-commit.json`。未 push、tag 或创建 Release，未打印密钥。

外层工作区已保留准备文件时，从仓库根目录执行：

```sh
bash docs/round24/import-resource-fix.sh --prepared
# 仅在参考路径尚不存在时，保存当前历史 Debug 包；不要改用本轮重编的 Debug 包。
test -f /tmp/moli-round23-reference.apk || cp app/build/outputs/apk/debug/app-debug.apk /tmp/moli-round23-reference.apk
GRADLE_USER_HOME=.codex-work/cache/gradle-user ./gradlew testOptimizedUnitTest compileOptimizedKotlin assembleOptimized --offline --no-daemon
PYTHONDONTWRITEBYTECODE=1 python3 tools/verify_optimized_apk.py --reference-apk /tmp/moli-round23-reference.apk
```

从干净 fix3 工作区导入时，将 `import-resource-fix.sh` 复制到仓库外，从仓库根目录执行 `bash /tmp/import-resource-fix.sh .codex-work/round24-fix4.bundle`。导入脚本核验父提交、单提交 bundle、工作区/index 与目标树一致后再移动 HEAD，不 reset/push/tag；不提交既有 Python 字节码。prepared 和 clean 两种导入均在隔离仓库验证。

预期产物 `app/build/outputs/apk/optimized/app-optimized.apk`；大小不合格则 verify 必须失败，不能用历史结果代替。verify 成功后另行覆盖安装和复测 Navidrome 连接/推荐/歌单/播放/缓存恢复、Room 数据、插件 WebView 与安装数据保留。

## 性能结论的边界

推荐卡 92dp、拼贴 3 行、每次推荐最多 30/35 首、封面尺寸限制、玻璃参数与动画沿用第 23 轮。既有静态对照见 `audit.py` / `audit.json`；没有设备 trace，不能把 `UNKNOWN_DELAY` 或 `COMMAND_ISSUE` 直接归因于 Debug，也不宣称卡顿已修复。

真机 `adb install -r app/build/outputs/apk/optimized/app-optimized.apk` 后正常启动，让 ProfileInstaller 写入 Profile；设备支持时可执行 `adb shell cmd package compile -m speed-profile -f com.songguomusic.app` 并查看 dexopt 输出。同设备/刷新率/源/操作、缓存与热身条件下分别记录冷启动及热身后的细日志，必要时用 Perfetto 检查 Main/RenderThread 调度及 ART JIT/GC。adb 成功或 APK 含 Profile 都不能单独证明所有方法已 AOT。

# 第二十四轮：R8 Profile 通配规则校验修正（fix10）

**当前交接以 fix10 为准。** fix10 只修改 Profile 校验工具、回归夹具及交接文档；下述 fix9 正式版构建配置保持不变。 optimized 使用 `initWith(release)`，`isDebuggable=false`，继承 release 的 `minify=true`、`shrinkResources=true` 和 `proguard-android-optimize.txt`；代码收缩、混淆、优化均启用。唯一的正式构建配置差异是改用已有 **Debug 签名**，便于覆盖安装并保留数据；包名 `com.songguomusic.app`、版本 `1.2.0 (29)` 不变，依赖回退使用 release。release 未配置私有签名时可能无签名，optimized 始终明确使用 Debug 签名。

删除 `app/proguard-optimized.pro`，不再使用专用 `-dontoptimize/-dontshrink/-dontobfuscate`。没有 stored DEX 或 `useLegacyPackaging` 覆盖，DEX 使用默认 **DEFLATE（ZIP method 8）**。optimized 同时退出仅供 Debug 的额外 ZIP compaction/re-sign hook，直接保留 AGP 的正式构建打包形态，使其与 release 的差异仅为签名配置。不填充、不加依赖；Debug/release/benchmark 本身、共享 ProGuard、动画/玻璃/Navidrome 及所有业务源码和资源不变。

## fix10：来源、R8 关系与修复选择

外层提供的最终 APK 在本沙箱也存在，大小 **8,712,830 bytes**、SHA-256 **21851b4d1b5bed37724ca059d61f56e6fbc8c18771b47813075dc2dd2f473fb2**，与任务给定值完全相同。本轮直接复核此产物，未重建 APK。外层报告的 208 项 JVM 测试通过是外层结果，本轮不重复宣称执行了项目构建或真机测试。

报错描述符 `Lcom/songguomusic/app/SongguoMusicApp;->c()Ljava/lang/Object;` **不是源 HRF 中的显式规则，也不是已从最终 DEX 删除的方法**。其路径如下：

1. 应用 `baseline-prof.txt` 第 7 行的 `HSPLcom/songguomusic/app/SongguoMusicApp;->**(**)**` 是来源；`startup-prof.txt` 仅含两个启动类和两个 `onCreate`，没有 `c()`。merged Profile 中保留该应用通配行；AGP 在 R8 前展开时包含应用声明的构造、生命周期、属性访问和图片加载方法，没有 `c()`/`generatedComponent()`。
2. R8 将 `Hilt_SongguoMusicApp` 合并进 `SongguoMusicApp`。同次映射把原来的 `Hilt_SongguoMusicApp.generatedComponent(): Object` 改名为最终 `SongguoMusicApp.c(): Object`，并将 `Hilt_SongguoMusicApp.onCreate()` 改为 `b()`。这些是生成基类的方法，原始归属不在应用类通配范围内。库 Profile 不是 `SongguoMusicApp` 规则的来源。
3. 旧 verifier 在最终 DEX 上用 profgen 反混淆再套源通配符。profgen 对限定原始 owner、内联及 `residualsignature` 的还原不完整，将合并后的 `c()` 当作应用源方法，从而增加构建时没有要求的条目。R8 实际输出及 packaged Profile 正确保留应用 `<init>`、`attachBaseContext`、图片加载方法和 `onCreate`。
4. 同一问题共造成 **17 条误匹配**：Hilt 7 条、Compose/Kotlin 集合桥接 5 条、Coil 默认生命周期实现 4 条、Media3/LruCache 合并构造 1 条。完整描述符与 R8 原始归属见 [profile-regressions.log](fix10/profile-regressions.log)。例如最终 `SlidingPercentile.<init>(I)` 的真正原始 owner 是 `androidx.collection.LruCache`；原来的 `SlidingPercentile.<init>(I)` 已改写为 `()V`，不能仅按混淆后的类名和参数推断。

**选择修复校验器的误匹配豁免，保留两份有效源 HRF。** 删除应用通配行会丢失有效覆盖，且无法解决其他库合并产生的同类问题。本轮不按方法名、synthetic 标志或“缺失就跳过”放行：只有当前通配匹配缺失时，才用同次构建的 R8 Retrace 确认对应的每个 DEX 方法；所有可追溯的原始方法均不匹配当前源 HRF，才逐条记录 `EXEMPT`。未知/歧义中任一有效匹配、显式源规则和启动类/`onCreate` 必须继续失败。有效合成方法同样不能仅凭 synthesized 元数据获得豁免。

profgen 仍读取现有转换后的文本映射；R8 Retrace 直接读取原始 `mapping.prt` 和 `METADATA`，保留映射版本及 residual-signature 语义。原始 `mapping.txt` 亦支持。身份、debuggable、签名、DEX/CRC、baseline.prof/profm、启动 S 标志、原生库/assets/资源等原有检查均保留，没有改动动画/玻璃/Navidrome、源码/资源、构建配置或依赖。

## fix10 验证与交接

```sh
PYTHONDONTWRITEBYTECODE=1 python3 docs/round24/fix10/check-profile.py
PYTHONDONTWRITEBYTECODE=1 python3 docs/round24/fix9/check-config.py
PYTHONDONTWRITEBYTECODE=1 python3 docs/round24/fix/check-profile-config.py
PYTHONDONTWRITEBYTECODE=1 python3 tools/verify_optimized_apk.py --reference-apk /tmp/moli-round23-reference.apk
```

[verification-summary.json](fix10/verification-summary.json) 记录目标 APK 通过完整 verifier：**13,484 条有效 Baseline/Startup 规则及标志通过，17 条 R8 证据豁免**；包名/版本/Debug 证书/v2 签名、不可调试、DEFLATE DEX、两份编译 Profile、Profile/DEX checksum、原生库/assets/字典及关键资源均通过。该报告核验的是 fix10 工作树，`verifiedWorkingTreeBase` 为修改前 fix9 父提交，不是一次新构建。

[profile-regressions.log](fix10/profile-regressions.log) 使用真实目标 APK 的临时副本，验证原始 text/partition 映射结果一致，并拒绝启动 `onCreate` 缺失、S/P 标志缺失、有效混淆 Baseline 方法缺失、显式残留方法规则缺失、源 HRF 新覆盖生成基类方法却未打包，以及 DEX checksum 不符；未知映射和有效 synthesized 方法不能豁免。测试副本不签名、不交付，原 APK 哈希不变。[previous-checks.log](fix10/previous-checks.log)、[verifier-regressions.log](fix10/verifier-regressions.log) 和 [profile-config.log](fix10/profile-config.log) 保留既有配置、真实 R8/profgen、身份/条目/资源反例与 HRF 语法校验结果。

主工作区 `.git` 只读；本轮在 `.codex-work/round24-fix10-local.git` 隔离仓库创建本地提交，再导出 `.codex-work/round24-fix10.bundle`。bundle 仅含以 fix9 `a6a322477d70fed1c12ac9b4c5bb8fd274f311b0` 为父的一条提交；提交号及 SHA-256 写入 `.codex-work/round24-fix10-local-commit.json`，导入验证见 `.codex-work/round24-fix10-import-checks.log`。未 push/tag/创建 Release，未输出密钥。

当前工作树已包含修改且 HEAD 仍为 fix9，在外层仓库根目录执行：

```sh
bash docs/round24/import-profile-verifier-fix.sh --prepared
GRADLE_USER_HOME=.codex-work/cache/gradle-user ./gradlew testOptimizedUnitTest compileOptimizedKotlin assembleOptimized --offline --no-daemon
PYTHONDONTWRITEBYTECODE=1 python3 tools/verify_optimized_apk.py --reference-apk /tmp/moli-round23-reference.apk
```

从干净 fix9 导入时，先把 helper 复制到仓库外，再在仓库根目录执行 `bash /tmp/import-profile-verifier-fix.sh /绝对路径/round24-fix10.bundle`。helper 校验父提交、单提交 bundle、工作树和 index 后才移动 HEAD；不 reset/push/tag，不把无关字节码加入提交。继续使用已保存的 round23 Debug 参考包；不要用新编的 Debug 替代。

以下为 fix9 构建方案和历史验证记录；fix10 以本节的新交接命令为准。

## 为什么约 8.7 MB 是正常结果

外层多轮实测（历史数据，**不是本沙箱 fix9 构建结果**）：

| 构建设置 | APK bytes |
| --- | ---: |
| release 基底 optimized | 8,681,466 |
| debug 基底 + debuggable=false | 8,882,170 |
| 再关闭资源 shrink | 9,438,733 |
| 再加 `-dontoptimize` | 11,732,610 |
| no-minify | 22,906,735 |
| stored DEX 组合 | 21,546,626 |
| R8 三项保留规则 | 20,858,735 |
| 参考 Debug | 17,358,959 |

Debug 虽声明 minify/resource shrink，但 debuggable 模式使 AGP/R8 跳过通常的优化/混淆及资源收缩；non-debuggable 的正式构建模式激活 R8 代码 shrink/optimize/obfuscate 和资源 shrink，体积自然下降到约 8.7 MB。**这是构建模式产生的体积差，不是业务内容缺失的证据。** 不应靠 stored DEX、关闭 minify 或禁止 shrink 等方式把正式构建人为放大到 17 MB。

相对 Debug，optimized 除不可调试外，还启用正式 R8/资源收缩及混淆、ART Profile 打包和正式 ZIP 打包路径（Debug 保留其历史 compaction）。BuildConfig、Manifest、DEX 布局/名称和无用库资源可相应变化；两包无需逐字节相同或条目数相同。相对 release，optimized 使用同样的源码、规则、依赖、Profile 和打包路径，差异只有 Debug 签名。

## Profile 与 verify

保留 `app/src/main/profiles/{baseline-prof.txt,startup-prof.txt}` 及专用输入目录配置。两份 HRF 均送入 AGP ART Profile 流程，Startup 另提供 R8 启动布局提示。最终 APK 必须含有效 `assets/dexopt/baseline.prof` 和 `baseline.profm`，无需独立 `startup.prof`。

`tools/verify_optimized_apk.py` 不启动 Gradle、不签名、不安装，也不读取密钥：

- **记录实际 bytes、MB/MiB、SHA-256、与 Debug 的体积差和缩小原因，取消 16–18 MB 门槛**；8,681,466 bytes 不再仅因体积被拒绝。
- 强制 `debuggable=false`、`com.songguomusic.app / 1.2.0 (29)`、与保存的历史 Debug 相同的原 Debug 证书和 v2 签名策略，检查 ZIP 对齐。
- 检查 ProfileInstaller initializer/receiver、两个编译 Profile 条目、非空 DEX 集和所有 DEX 的 DEFLATE 方法。使用**同次构建**的 `mapping.txt` 或 `mapping.prt`，经真实 AGP profgen 校验 Profile/DEX checksum、源规则及标志、两个启动类与 `onCreate`。分区映射临时转换为文本供 profgen 使用；记录原映射哈希，缺失映射必须失败。
- 读取全部 ZIP 条目验证 CRC，拒绝重名/加密条目，记录两包条目数、差值及每类压缩/解压 bytes。核对全部原生库路径/ABI/解压哈希与参考 Debug 完全一致；Profile 以外 assets、字典和 NLP 数据亦须一致，禁止私有播放账号条目。
- 用 aapt2 解码两包资源表，记录资源名/文件数量、增加与删除的名称，强制每个资源文件引用均存在；检查参考包中的启动图标、XML 配置、应用主题、soft_liquid、音源和通知资源名均保留。允许 shrink 移除无用库资源，因此条目数/资源总数不要求等于 Debug。检查不替代真机运行验证。

## 已验证与沙箱限制

```sh
PYTHONDONTWRITEBYTECODE=1 python3 docs/round24/fix9/check-config.py
PYTHONDONTWRITEBYTECODE=1 python3 docs/round24/fix/check-profile-config.py
```

[fix9/checks.log](fix9/checks.log) 验证 release 继承、无专用 R8/DEX/ZIP 覆盖、业务/UI/Navidrome/依赖/共享规则/HRF 与 fix8 一致；实际 optimized DSL 在缓存 AGP 9.3.2 上编译通过。真实 R8 夹具开启收缩/混淆/优化，删除未使用类；生产 HRF 在混淆 DEX 和分区映射上完成真实 profgen 校验（8 条解析规则），拒绝 checksum 错配和源规则缺失。临时 ZIP 都是夹具，不是交付 APK。

[fix9/verifier.log](fix9/verifier.log) 覆盖任意实际体积记录、包名/版本/签名/debuggable、Profile 缺失/损坏/DEX 不符、映射必需及分区转换、DEFLATE multi-DEX、stored/无 DEX 拒绝、条目/原生库/assets/字典/资源引用和关键资源缺失拒绝。两份 HRF 的输入目录和语法检查见 [fix9/profile-config.log](fix9/profile-config.log)。

已执行 `testOptimizedUnitTest compileOptimizedKotlin assembleOptimized --offline --no-daemon`，但 Gradle 启动阶段报 `Could not determine a usable wildcard IP for this machine`，退出 1，见 [fix9/gradle.log](fix9/gradle.log)。**本沙箱未生成 fix9 APK，未完成项目 assemble/单元测试/Kotlin 编译。现存 APK 为历史产物，不能用作本轮构建成功证据。** 最终体积、签名、Profile 和完整性必须由外层终端重新构建后验证。没有真机安装、dexopt 或性能结果。

## fix9 历史提交与 bundle 交接（不用于本轮导入）

主工作区 `.git` 只读，在 `.codex-work/round24-fix9-local.git` 隔离仓库完成本地提交。`.codex-work/round24-fix9.bundle` 仅含以 fix8 `6e8c804c3e504dad20518a92ccff1c0fdc9aaa1f` 为父的一条提交；提交号、bundle SHA-256 和导入验证见 `.codex-work/round24-fix9-local-commit.json`、`.codex-work/round24-fix9-import-checks.log`。未 push/tag/创建 Release，未输出密钥。

当前外层工作区已保留修改且 HEAD 仍为 fix8，从仓库根目录执行：

```sh
bash docs/round24/import-release-fix.sh --prepared
# 首次保存历史 Debug；不能换成本轮新编的 Debug。
test -f /tmp/moli-round23-reference.apk || cp app/build/outputs/apk/debug/app-debug.apk /tmp/moli-round23-reference.apk
GRADLE_USER_HOME=.codex-work/cache/gradle-user ./gradlew testOptimizedUnitTest compileOptimizedKotlin assembleOptimized --offline --no-daemon
PYTHONDONTWRITEBYTECODE=1 python3 tools/verify_optimized_apk.py --reference-apk /tmp/moli-round23-reference.apk
```

从干净 fix8 工作区导入：把本轮 `import-release-fix.sh` 复制到仓库外，从仓库根目录执行 `bash /tmp/import-release-fix.sh .codex-work/round24-fix9.bundle`。helper 检查父提交、单提交 bundle、工作区/index 与目标树一致后才移动 HEAD，支持专用 ProGuard 文件删除；不 reset/push/tag，也不提交既有 Python 字节码。

产物路径：`app/build/outputs/apk/optimized/app-optimized.apk`；校验报告为同目录 `app-optimized.apk.verification.json`。verify 默认使用 `.codex-work/cache/gradle-user` 或 `GRADLE_USER_HOME` 缓存，可用 `--gradle-user-home`、`--sdk`、`--mapping-dir` 指定外层路径。身份/Profile/DEX/完整性失败必须停止交付；体积只记录和解释。

通过后再覆盖安装，复测 Navidrome、推荐/歌单/播放/缓存恢复、Room、插件 WebView 和安装数据保留。正常启动触发 ProfileInstaller 后，设备支持时可执行 `adb shell cmd package compile -m speed-profile -f com.songguomusic.app` 并查看 dexopt。APK 含 Profile 或 adb 成功均不等于所有方法已 AOT；需在相同设备/刷新率/源/操作/缓存/热身条件下采集细日志与 Perfetto Main/RenderThread、ART JIT/GC。没有设备 trace，不宣称卡顿已修复，也不能把 `UNKNOWN_DELAY` / `COMMAND_ISSUE` 直接归因于 Debug。

# 第二十四轮：optimized 回归正式版构建形态（fix9）

**当前交接以 fix9 为准。** optimized 使用 `initWith(release)`，`isDebuggable=false`，继承 release 的 `minify=true`、`shrinkResources=true` 和 `proguard-android-optimize.txt`；代码收缩、混淆、优化均启用。唯一的正式构建配置差异是改用已有 **Debug 签名**，便于覆盖安装并保留数据；包名 `com.songguomusic.app`、版本 `1.2.0 (29)` 不变，依赖回退使用 release。release 未配置私有签名时可能无签名，optimized 始终明确使用 Debug 签名。

删除 `app/proguard-optimized.pro`，不再使用专用 `-dontoptimize/-dontshrink/-dontobfuscate`。没有 stored DEX 或 `useLegacyPackaging` 覆盖，DEX 使用默认 **DEFLATE（ZIP method 8）**。optimized 同时退出仅供 Debug 的额外 ZIP compaction/re-sign hook，直接保留 AGP 的正式构建打包形态，使其与 release 的差异仅为签名配置。不填充、不加依赖；Debug/release/benchmark 本身、共享 ProGuard、动画/玻璃/Navidrome 及所有业务源码和资源不变。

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

## 本地提交与 bundle 交接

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

# 第二十四轮：复刻 Debug 的 R8 保留设置（fix8）

**当前交接以 fix8 为准。** optimized 保留 `initWith(debug)`、`isMinifyEnabled=true`、`isDebuggable=false`、Debug 签名、包名 `com.songguomusic.app`、版本 `1.2.0 (29)` 和 Baseline/Startup Profile。专用 `app/proguard-optimized.pro` 同时指定 `-dontshrink`、`-dontobfuscate`、`-dontoptimize`，复刻 Debug 不收缩、不混淆、不优化但仍经过 R8 合并 DEX 的有效设置。保留继承的 keep 规则和 `SourceFile,LineNumberTable,Signature,InnerClasses,EnclosingMethod,*Annotation*` 等属性。`isShrinkResources=false` 对齐 Debug 被 AGP 跳过的资源收缩。

撤销 fix7 的 DEX stored variant 回调及 `useLegacyPackaging` 覆盖，恢复默认 **DEX DEFLATE（ZIP method 8）**；ZIP compaction 继续保持解码内容和压缩方法。不填充、不增加依赖。Debug/release/benchmark、共享 ProGuard、业务/UI、两份 HRF 输入及专用输入目录保持原样。

## 依据与验收目标

外层实测：fix5（minify + `-dontoptimize` + 不收缩资源 + DEFLATE）11,732,610 bytes，仍收缩、混淆代码；fix6（no minify / D8）22,906,735 bytes；fix7（fix5 + stored DEX）21,546,626 bytes。参考 Debug 为 **17,358,959 bytes**，DEX 压缩/原始合计 **14,053,770 / 35,273,408 bytes**，实际使用 DEFLATE。本轮通过保留代码与名称对齐 Debug 的 R8 有效设置，继续使用 R8 而非切换 D8。

**optimized 与 Debug 的预期差异只有 `debuggable=false` + Baseline/Startup Profile。** 不把 stored DEX、收缩、混淆或资源减少作为额外差异。非 debuggable 构建仍可能有 BuildConfig/Manifest 与 R8 模式产生的 DEX 布局差异，因此不要求两份 APK/DEX 逐字节相同。**大小必须在外层重编后验证为 16,000,000–18,000,000 bytes（十进制 MB，含边界）**；该目标不是沙箱构建结果。

## Profile 与 verify

保持 `app/src/main/profiles/baseline-prof.txt`、`startup-prof.txt`。二者作为 AGP 的 ART Profile 输入，Startup 同时提供 R8 启动布局提示；最终 ZIP 必须含有效的 `assets/dexopt/baseline.prof` 与 `baseline.profm`，不要求独立 `startup.prof` 条目。

`tools/verify_optimized_apk.py` 强制检查：

- APK 大小 16–18 MB、`debuggable=false`，与保存的历史 Debug 相同的包名/版本/Debug 证书/v2 签名；
- ProfileInstaller initializer/receiver、ZIP 对齐、两个有效编译 Profile 条目，且至少存在一个 DEX，所有 `classes*.dex` 均为 **ZIP_DEFLATED**；
- 真实 AGP profgen 校验 Profile/DEX checksum、源 Baseline/Startup 规则与标志，以及两个启动类和 `onCreate`；拒绝嵌入私有播放账号。

本轮禁止混淆，Profile 校验直接匹配原始 DEX 名称，不再强制 `mapping.txt`。当前 AGP 可能只产生分区映射 `mapping.prt`；若同次构建目录含 `mapping.txt` / `mapping.prt`，verify 仅记录其哈希。ZIP compaction 保持原有 R8 输出映射存在性检查。verify 还输出 SHA-256、ZIP 构成、每个 DEX 的压缩方法及参考 Debug 的实际 DEX 压缩方法，不启动 Gradle 或下载依赖。

## 已验证与构建限制

```sh
PYTHONDONTWRITEBYTECODE=1 python3 docs/round24/fix8/check-config.py
PYTHONDONTWRITEBYTECODE=1 python3 docs/round24/fix/check-profile-config.py
```

[fix8/checks.log](fix8/checks.log) 覆盖大小上下边界与越界拒绝、包名/版本/签名和 debuggable、Profile 缺失/损坏、无文本 mapping、DEFLATE multi-DEX、stored DEX/无 DEX 拒绝及 compaction 内容/压缩方法保持。使用缓存 AGP 9.3.2 编译实际 optimized DSL，并以真实 R8 执行生产的三个禁止规则，确认未使用类和原始类名保留。使用生产 HRF 编译临时 Profile 并匹配该 R8 DEX（10 条解析规则），拒绝 checksum 错配及缺失源规则。临时 ZIP 是夹具，不是交付 APK。HRF 输入选择和语法验证见 [fix8/profile-config.log](fix8/profile-config.log)。

已尝试 `testOptimizedUnitTest compileOptimizedKotlin assembleOptimized --offline --no-daemon`；Gradle 启动阶段报 `Could not determine a usable wildcard IP for this machine`，退出 1，见 [fix8/gradle.log](fix8/gradle.log)。**沙箱未生成 fix8 APK，未完成 assemble/单元测试/Kotlin 项目编译，最终大小、签名与 Profile 打包须由外层重编确认。** 现存 APK 均为历史产物。没有真机安装、dexopt 或性能测试结果。

## 本地提交与 bundle 交接

主工作区 `.git` 只读，在 `.codex-work/round24-fix8-local.git` 隔离仓库本地提交；交接 `.codex-work/round24-fix8.bundle`，仅包含以 `918366c5b46b0ed9dea9a012beddaeb70837f7ad`（fix7）为父的一条提交。提交号、bundle SHA-256 和 clean/prepared 导入验证记录见 `.codex-work/round24-fix8-local-commit.json`、`.codex-work/round24-fix8-import-checks.log`。未 push/tag/创建 Release，未输出密钥。

外层工作区已保留本轮修改且 HEAD 仍为 fix7，从仓库根目录执行：

```sh
bash docs/round24/import-r8-mode-fix.sh --prepared
# 仅在参考包尚不存在时保存历史 Debug，不能换成本轮新编的 Debug。
test -f /tmp/moli-round23-reference.apk || cp app/build/outputs/apk/debug/app-debug.apk /tmp/moli-round23-reference.apk
GRADLE_USER_HOME=.codex-work/cache/gradle-user ./gradlew testOptimizedUnitTest compileOptimizedKotlin assembleOptimized --offline --no-daemon
PYTHONDONTWRITEBYTECODE=1 python3 tools/verify_optimized_apk.py --reference-apk /tmp/moli-round23-reference.apk
```

从干净 fix7 工作区导入：先把本轮 `import-r8-mode-fix.sh` 复制到仓库外，再从仓库根目录执行：

```sh
bash /tmp/import-r8-mode-fix.sh .codex-work/round24-fix8.bundle
```

脚本检查父提交、单提交 bundle 和工作区/index 与目标树一致，再移动 HEAD；不 reset/push/tag，不提交既有 Python 字节码。verify 默认使用 `.codex-work/cache/gradle-user` 或 `GRADLE_USER_HOME` 中的缓存；可用 `--gradle-user-home` 和 `--sdk` 指定外层路径。`--mapping-dir` 可指定同次构建的映射目录（可选哈希记录）。

产物预期路径：`app/build/outputs/apk/optimized/app-optimized.apk`。大小或 Profile/DEX 不合格必须失败。通过后再覆盖安装，复测 Navidrome、推荐/歌单/播放/缓存恢复、Room、插件 WebView 和安装数据保留。

## 性能结论边界

UI、推荐数量、封面限制、玻璃与动画沿用第 23 轮；静态对照见 `audit.py` / `audit.json`。没有设备 trace，不能把 `UNKNOWN_DELAY` / `COMMAND_ISSUE` 直接归因于 Debug，也不宣称卡顿已修复。

真机安装后正常启动以触发 ProfileInstaller，设备支持时执行 `adb shell cmd package compile -m speed-profile -f com.songguomusic.app` 并查看 dexopt 输出。APK 含 Profile 或 adb 成功均不等于所有方法已 AOT；需在相同设备/刷新率/源/操作/缓存和热身条件下记录启动与性能细日志，必要时检查 Perfetto Main/RenderThread 与 ART JIT/GC。

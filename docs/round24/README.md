# 第二十四轮：optimized 组合设置与 Profile 核验（fix7）

**当前交接以 fix7 为准。** optimized 保留 `initWith(debug)`、`isDebuggable=false`、Debug 签名、包名 `com.songguomusic.app`、版本 `1.2.0 (29)`、Baseline/Startup Profile；恢复 `isMinifyEnabled=true` 和 optimized 专用 `-dontoptimize`，保留 `isShrinkResources=false`，仅对 optimized variant 显式设置 DEX stored。不填充、不增加依赖，Debug/release/benchmark、共享 ProGuard、业务/UI 与两份 HRF 输入不改。

## 组合依据与目标

外层历史结果：fix2 optimized 为 8,882,170 bytes；关闭资源收缩后 9,438,733 bytes；再加 `-dontoptimize` 后 11,732,610 bytes；fix6 关闭 minify 后为 22,906,735 bytes，超过目标。fix7 恢复 fix5 的 R8 设置并将 DEX stored，估算增加约 5.3 MB，目标约 17.0 MB。**最终必须由外层重编后验证 16,000,000–18,000,000 bytes（十进制 MB，含边界）；估算不是构建结果。**

行为对照预期仅为 **debuggable=false + Baseline/Startup Profile**；DEX stored 是本轮要求的与 Debug 一致的目标策略。但两个实际边界必须保留：

- 任务文字写的 `useLegacyPackaging=true（dex stored）` 与 AGP 9.3.2 的实际语义相反。fix3 代码和缓存 builder 实测均为 **false → UNCOMPRESSED/stored，true → COMPRESSED/DEFLATE**，因此本轮恢复 fix3 的 `variant.packaging.dex.useLegacyPackaging.set(false)`，只匹配 optimized。
- 沙箱保存的参考 Debug APK 为 17,358,959 bytes，DEX ZIP method 实际为 **8/DEFLATE**，压缩/原始 DEX 合计为 14,053,770 / 35,273,408 bytes。因此不能宣称该历史 Debug 的 DEX 已是 stored；本轮保持 Debug 配置不动。外层如要严格隔离 DEX 压缩变量，应先确认其 Debug 参考物确实 stored。verify 对 optimized 强制 stored，并报告参考 Debug 的实际压缩方法。

此外，`-dontoptimize` 仍允许 non-debuggable R8 收缩和混淆；`isShrinkResources=false` 对齐 Debug 被 AGP 跳过的资源收缩。两变体的 BuildConfig、Manifest、R8 debug/release 模式与 DEX 布局可能有差异，不能把“预期行为差异”解释为 DEX 字节或保留代码集合相同。

## Profile 与 verify

保留 `app/src/main/profiles/baseline-prof.txt`、`startup-prof.txt` 和专用输入目录。R8 重写 HRF 以适配最终混淆 DEX；两个编译条目为 `assets/dexopt/baseline.prof` / `baseline.profm`，没有独立的 `startup.prof` ZIP 条目。Startup 规则也作为 R8 启动布局输入。

`tools/verify_optimized_apk.py` 强制检查大小 16–18 MB、`debuggable=false`、与历史 Debug 相同的包名/版本/Debug 证书/v2 签名、ProfileInstaller initializer/receiver、ZIP 对齐、两个有效编译 Profile 条目、至少一个 DEX 且所有 `classes*.dex` 为 **ZIP_STORED**，并拒绝嵌入私有播放账号。输出 SHA-256、ZIP 构成、每个 DEX 的压缩方法与匹配构建的 R8 mapping 哈希。

恢复 minify 后，verify 必须提供**同一次 optimized 构建的 `mapping.txt`**。Java 检查器使用构建缓存中的 AGP profgen 和该 mapping，校验 Profile/DEX checksum、源 Baseline/Startup 解析出的规则和标志，并确认两个启动类及 `onCreate` 在反混淆后存在。不能继续沿用 fix6 的空映射/原始 DEX 名称假设。ZIP compaction 对 Debug 和 optimized 都校验 R8 mapping，保持所有解码内容和压缩方法，不会把 stored DEX 重新压缩。

## 已验证与构建限制

```sh
PYTHONDONTWRITEBYTECODE=1 python3 docs/round24/fix7/check-config.py
PYTHONDONTWRITEBYTECODE=1 python3 docs/round24/fix/check-profile-config.py
```

[fix7/checks.log](fix7/checks.log) 覆盖大小上下边界与越界拒绝、包名/版本/签名和 debuggable、Profile 缺失/损坏、mapping 必须存在、stored multi-DEX、压缩 secondary DEX/无 DEX 拒绝、compaction 内容及压缩方法保持。实际缓存 AGP 9.3.2 编译 optimized DSL 与 variant 回调，并执行 builder 证明 stored 开关语义。另以真实 R8 生成混淆 DEX 临时夹具，使用生产 HRF 和对应 mapping 编译 Profile，验证匹配通过、空/错 mapping、DEX checksum 错配及缺失源规则拒绝。夹具 ZIP 不是交付 APK。HRF 输入选择/语法验证见 [fix7/profile-config.log](fix7/profile-config.log)。

已尝试 `testOptimizedUnitTest compileOptimizedKotlin assembleOptimized --offline --no-daemon`；Gradle 在启动阶段报 `Could not determine a usable wildcard IP for this machine`，退出 1，见 [fix7/gradle.log](fix7/gradle.log)。**沙箱未生成 fix7 APK，不能宣称 assemble、最终大小、签名或 Profile 打包通过，外层终端须重编。** 现存 APK 是历史产物。没有真机安装、dexopt 或性能测试结果。

## 本地提交与 bundle 交接

主工作区 `.git` 只读，在 `.codex-work/round24-fix7-local.git` 隔离仓库本地提交。交接 `.codex-work/round24-fix7.bundle`，仅包含以 `fb7cfe141fae1ed00369f265a311573a85a363c2`（fix6）为父的一条提交。提交号、bundle SHA-256 和导入验证结果见 `.codex-work/round24-fix7-local-commit.json`、`.codex-work/round24-fix7-import-checks.log`。未 push/tag/创建 Release，未输出密钥。

外层工作区已保留本轮修改且 HEAD 仍为 fix6，从仓库根目录执行：

```sh
bash docs/round24/import-combined-fix.sh --prepared
# 仅在参考包尚不存在时保存历史 Debug，不能换成本轮新编的 Debug。
test -f /tmp/moli-round23-reference.apk || cp app/build/outputs/apk/debug/app-debug.apk /tmp/moli-round23-reference.apk
GRADLE_USER_HOME=.codex-work/cache/gradle-user ./gradlew testOptimizedUnitTest compileOptimizedKotlin assembleOptimized --offline --no-daemon
PYTHONDONTWRITEBYTECODE=1 python3 tools/verify_optimized_apk.py --reference-apk /tmp/moli-round23-reference.apk
```

从干净 fix6 工作区导入：先把本轮 `import-combined-fix.sh` 复制到仓库外，再从仓库根目录执行：

```sh
bash /tmp/import-combined-fix.sh .codex-work/round24-fix7.bundle
```

脚本检查父提交、单提交 bundle、工作区/index 与目标树一致后移动 HEAD；不 reset/push/tag，不提交既有 Python 字节码。verify 默认使用 `.codex-work/cache/gradle-user` 或 `GRADLE_USER_HOME` 中的 AGP 缓存，可用 `--gradle-user-home` 指定其他路径；mapping 默认 `app/build/outputs/mapping/optimized`，可用 `--mapping-dir` 指定。verify 不启动 Gradle或下载依赖。

产物预期路径：`app/build/outputs/apk/optimized/app-optimized.apk`。大小或 Profile/DEX 不合格必须失败。通过后再覆盖安装，复测 Navidrome、推荐/歌单/播放/缓存恢复、Room、插件 WebView 和安装数据保留。

## 性能结论边界

UI、推荐数量、封面限制、玻璃与动画沿用第 23 轮；静态对照见 `audit.py` / `audit.json`。没有设备 trace，不能把 `UNKNOWN_DELAY` / `COMMAND_ISSUE` 直接归因于 Debug，也不宣称卡顿已修复。

真机安装后正常启动以触发 ProfileInstaller，设备支持时执行 `adb shell cmd package compile -m speed-profile -f com.songguomusic.app` 并查看 dexopt 输出。APK 含 Profile 或 adb 成功均不等于所有方法已 AOT；需在相同设备/刷新率/源/操作/缓存和热身条件下记录启动与性能细日志，必要时检查 Perfetto Main/RenderThread 与 ART JIT/GC。

# Round24 Profile 合并修复

外层 `assembleOptimized` 在 `expandOptimizedArtProfileWildcards` 失败：合并的 HRF 混入 HTML/源码。原因是新增 `baselineProfiles.srcDir("src/main")` 把生产源码、资源、assets 所在目录递归加入 Profile 输入。

两个文件逐字节移至 `app/src/main/profiles/{baseline-prof.txt,startup-prof.txt}`，通过 AGP 的 `baselineProfiles.setSrcDirs(listOf("src/main/profiles"))` 替换目录集合。专用目录当前仅有这两个文件。AGP 9.3.2 的 Startup Profile 任务从该目录读取 `startup-prof.txt`，运行时 Baseline Profile 任务合并该目录的 HRF；不再扫描整个 `src/main`。没有改动动画、玻璃、Navidrome、版本、包名、签名或依赖。

验证结果：

- `python3 docs/round24/fix/check-profile-config.py`：从实际构建脚本提取配置行，以缓存 AGP 9.3.2/Gradle API 编译 Kotlin，再通过代理执行该片段，枚举配置目录，断言只有两个文件；两者均由实际 AGP profgen 解析通过。见 `profile-config.log`。这是配置片段验证，不是完整 Gradle 配置阶段成功。
- `GRADLE_USER_HOME=.codex-work/cache/gradle-user ./gradlew help testOptimizedUnitTest --offline --no-daemon`：Gradle 启动即失败，`Could not determine a usable wildcard IP for this machine`。ProjectBuilder 也受同一沙箱网络接口限制；没有绕过该限制。见 `gradle.log`。
- `python3 docs/round24/offline-check.py`：当前主 Kotlin 416、缓存 Room Kotlin 6、JVM 测试 45、Android-test 2 编译成功；JUnit 208 执行、205 通过、3 失败，无忽略或 assumption skip。3 项均为既有 `NavidromeLocalHttpTest` 的 Socket 被沙箱拒绝。见本目录 `compilation.json`、`junit.json`、`tests.log`。复用缓存依赖/生成代码，不等于 AGP/KSP 构建成功。
- 两个 Profile 的内容与 `a88efaa` 完全相同，`git diff --check` 通过。

沙箱没有构建 APK，未验证 `assembleOptimized` 或最终合并产物。外层必须重新执行下面的完整命令。

主仓库 `.git` 只读，修复作为 `a88efaa` 的单个子提交在隔离本地仓库准备，bundle 为 `.codex-work/round24-fix.bundle`，最终提交号与 bundle SHA-256 记录于 `.codex-work/round24-fix-local-commit.json`。外层 HEAD 已为 `a88efaa` 且当前目录保留本次准备文件时，运行：

```sh
bash docs/round24/import-profile-fix.sh --prepared
GRADLE_USER_HOME=.codex-work/cache/gradle-user ./gradlew testOptimizedUnitTest compileOptimizedKotlin assembleOptimized --offline --no-daemon
```

若在干净的 `a88efaa` 工作区导入，复制 `import-profile-fix.sh` 到仓库外，从仓库根目录执行 `bash /tmp/import-profile-fix.sh .codex-work/round24-fix.bundle`。脚本验证父提交、单提交 bundle、所有工作区差异和最终树，再更新本地 HEAD；不会 push、tag 或创建 Release。

构建成功后沿用 `python3 tools/verify_optimized_apk.py --reference-apk /tmp/moli-round23-reference.apk`，对照 APK 应为事先保留的上一轮产物。

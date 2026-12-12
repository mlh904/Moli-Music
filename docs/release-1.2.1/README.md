# 1.2.1 本地发布准备记录

基底 `490e165958dee2d561f340fbd2000405c1f4bc77`，开始时主工作区干净。此记录如实描述受限执行器中的准备结果；它不是发布验收通过声明。

- `app/build.gradle.kts`：`versionName` 1.2.0 → 1.2.1，`versionCode` 29 → 30；包名与签名配置保留。
- 设置页和更新/诊断版本读取 BuildConfig，无需改显示逻辑。歌词 User-Agent 同步为 1.2.1；当前 APK 工具同步到 1.2.1 (30)，optimized 校验允许旧参考包并要求 versionCode 递增。
- 历史轮次的版本记录、版本比较与崩溃测试夹具、第三方依赖版本、历史图标源文件名保留。

脱敏扫描起点覆盖 883 个跟踪文件、0 个未忽略未跟踪文件。清理后覆盖 883 个实际文件，包含新增的三个通用名称脚本；本轮报告与导入脚本随后另行复扫。包括文件名、全文/二进制字节串、51 个二进制文件及 JAR 内 33 个归档条目。规则覆盖凭据前缀、私钥、Bearer、敏感赋值、URL 及凭据参数、Navidrome、内网地址/主机、个人账号/邮箱/手机号和构建环境标识。命中上下文经过值遮盖后人工复核。完整分类及二进制/归档清单见 [privacy-audit.json](privacy-audit.json)。

未发现真实个人密钥、token、私人播放账号/密码、私人服务地址、邮箱/手机号或云机器 ID。发现的个人构建主机称呼和验收对象称呼已改为通用描述；环境启动日志的一行主机横幅已移除。公开项目链接、公开 API、开源归属、协议公共常量、占位符和测试假数据保留。29 个 LICENSE/LICENCE/NOTICE 文件逐字节保持不变，包括 GPL 法律文本；源码版权头未改。

历史扫描另检查全部可达历史中的 1,501 个 blob，未命中高风险凭据/私钥/私网服务地址/云机器 ID 规则。历史中仍保留本次脱敏文件的旧版本及其中的个人环境/验收对象称呼；没有改写历史。该扫描不代表对所有历史修订逐行人工复核。

## 逐文件脱敏清单

下列路径均为清理后的路径，不记录被移除的原文值。

| 路径 | 类别 | 处理方式 |
| --- | --- | --- |
| `docs/MUSIC_DATA_SOURCES.md` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round10/README.md` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round10/drawer-comparison.md` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round11/README.md` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round11/build-on-host.sh` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼；文件名改为通用名称并修正引用 |
| `docs/round11/changed-files.txt` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round11/drawer-comparison.md` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round11/performance.md` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round12/README.md` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round12/build-on-host.sh` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼；文件名改为通用名称并修正引用 |
| `docs/round13/README.md` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round13/build-on-host.sh` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼；文件名改为通用名称并修正引用 |
| `docs/round13/validation.json` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round14/README.md` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round15/README.md` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round15/comparison.md` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round15/feature-audit.md` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round15/validation.json` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round16/README.md` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round16/verify-apk.py` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round17/README.md` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round17/glass-audit.md` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round17/shrink-audit.md` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round17/verify-apk.py` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round18/README.md` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round18/components-audit.md` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round20/README.md` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round20/import-local-commit.sh` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round20/source-audit.json` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round20/source-audit.py` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round20/validation.json` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round21/README.md` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round21/import-local-commit.sh` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round21/source-audit.json` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round21/source-audit.py` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round21/validation.json` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round22/README.md` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round22/import-local-commit.sh` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round22/validation.json` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round23/README.md` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round23/adb.log` | 个人构建环境或验收对象称呼 | 移除环境启动横幅中的主机信息 |
| `docs/round23/import-local-commit.sh` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round23/validation.json` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round24/import-combined-fix.sh` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round24/import-dex-fix.sh` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round24/import-local-commit.sh` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round24/import-minify-fix.sh` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round24/import-optimization-fix.sh` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round24/import-profile-fix.sh` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round24/import-profile-verifier-fix.sh` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round24/import-r8-mode-fix.sh` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round24/import-release-fix.sh` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round24/import-resource-fix.sh` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round24/import-size-fix.sh` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round25/README.md` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round25/import-local-commit.sh` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `docs/round9/README.md` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |
| `tools/verify-round13-device.sh` | 个人构建环境或验收对象称呼 | 替换为通用构建主机/测试人员称呼 |

## 验证与阻断

尝试标准离线命令：

```sh
GRADLE_USER_HOME=.codex-work/cache/gradle-user ./gradlew :app:testOptimizedUnitTest :app:assembleOptimized --offline --no-daemon
```

Gradle 在启动 FileLockContentionHandler 时失败：`Could not determine a usable wildcard IP for this machine`。没有生成本次 APK，也没有标准 Gradle 测试计数。InstaBox MCP 文档查询被工具审批策略拒绝，没有用该通道执行命令。

补充执行 `PYTHONDONTWRITEBYTECODE=1 python3 docs/round25/offline-check.py`，完全使用本地缓存、未下载依赖：当前主 Kotlin/JVM/Android-test 源码编译完成，JUnit 实际执行 **227 项，224 通过、3 失败、0 忽略、0 assumption skip**。三个 NavidromeLocalHttpTest 均被 Socket 的 `Operation not permitted` 阻断，与基底交接记录一致；没有删除用例或放宽断言。该脚本复用缓存的生成 Java/R/Room/BuildConfig，不能替代 AGP/KSP 构建或新版本 APK 的验证。

证据保存在被忽略的 `.codex-work/release-1.2.1/`。现存 optimized APK 经实际检查仍为 1.2.0 (29)，不能交付为本次包。1.2.1 的 APK 大小、SHA256、实际清单、debuggable、签名、baseline.prof 和覆盖安装验证均待新包生成。保留的 1.2.0 Debug 参考包已验证包名、v2 签名和原 Debug 证书，供完成脚本比较。

主 `.git` 只读，`git add` 因 `index.lock: Read-only file system` 失败，主 HEAD 未移动。已在可写、被忽略的 `.codex-work/release-1.2.1/local.git` 准备单个子提交和 bundle；确切提交号见同目录 `prepared-commit.json`。这不等于主仓库已提交或已干净。

在具备正常权限的本机终端运行 `bash docs/release-1.2.1/complete-local-release.sh`，可先完成离线测试/构建和实包校验，全部通过后再导入同一个准备提交。脚本不 reset、不 rebase、不 push、不建 tag/Release；导入前检查工作树与准备提交一致，不覆盖无关改动。

主仓库当前 `moli-v1.2.0..HEAD` 为 27 项；准备子提交导入后为 28 项。完整清单见 `pending-commits.txt`。未改模型/提供方配置；未读取或输出 token/密钥原文；未使用聊天中的 token；未联网下载依赖。

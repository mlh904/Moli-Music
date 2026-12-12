# 第十一轮本地结果

从第十轮本地提交 `0a3f432263bc72aed4b0c914c2ea0ad45af2849b` 接续；先核对 log/status，无 reset，不丢弃第十轮改动。没有 push、tag、Release，没有运行模拟器，也没有在 Codex 沙箱执行 `./gradlew assembleDebug`。

## 已实现及未完成

| 项目 | 实际修改 | 尚未完成/未测得 |
| --- | --- | --- |
| 抽屉 | 快捷/可收起完整/固定完整三态取代两个布尔值；模式切换建立独立列表测量所有者，完整列表状态按模式创建，移除收起后对旧列表的重测请求；新增滚动后立刻 ^ 回归入口 | **测试人员真机闪退根因未确认，不能报已修复**；完整切账号/切音源/^/下滑关闭序列未测得 |
| 崩溃抓取 | 全局 handler、本机文件原子保存、设备/版本/时间/最后操作/异常类型和原因栈；设置查看/复制/系统分享；无网络上报，备份排除 | 真实崩溃/下次启动/分享接收未测得；为隐私省略异常消息；Java handler 无法抓 native abort、ANR 或系统杀进程 |
| 刷新率 | 窗口请求当前分辨率最高支持模式/频率；同速 ID 稳定；移除 chrome 33ms 和引导光晕 28ms 门槛；默认关闭的设置开关与主窗口悬浮读数 | 60/90/120Hz 前后耗时、真实掉帧率、功耗均未测得；没有满帧承诺 |
| 白闪/图标/淡入淡出 | 保留 r9 主题与窗口策略、r10 图标资源、原时长和淡入淡出；已有 JVM 属性随本轮运行 | 真机深浅切换、OEM 启动器/通知显示未测得 |

详见 [抽屉对照](drawer-comparison.md)、[性能记录](performance.md) 和 [验证数据](validation.json)。

## 验证范围

- 缓存的 Kotlin 2.4.10 + Compose 编译器离线检查：25 个主代码文件（本轮改动及相关依赖）、全部 32 个 JVM 测试源编译通过；两个 Android 测试文件编译通过。复用项目已有的未改动 debug 类与 Gradle 已解析依赖；**不是一次全量 Gradle 构建**，不生成 APK。
- 最终 JUnit：**106 项通过，失败 0，JUnit ignore 0**。两个既有 Navidrome 本地 HTTP 用例因 `ServerSocket: Operation not permitted` 明确排除，不能计通过；名称见 validation.json。
- 新增/更新 JVM 回归：mode 最高频率、低档及无效候选、同频率 mode ID；各档预算；chrome 逐帧许可/in-flight；抽屉单态边界；seed 11001 的 200 组异常链/隐私；循环保护；抓取失败后原异常交接；文件替换失败保护。既有六密度图标、模式窗口色、布局几何、推荐/缓存等测试同跑。
- Android 新增 seed 11002 的 32 轮完整列表滚动 → 立刻点 ^ → 再展开首行重置测试；已有真实抽屉切源/主题/^/下滑、模式反转和 FrameMetrics 测量入口保留。**全部设备用例只编译，未运行**，本轮不走模拟器。
- XML 解析、`git diff --check` 通过。主题源、图标资源、播放淡入淡出代码与基底未变。离线 JUnit 的 OkHttp 输出一次 Android Log 未 mock 的回退提示，测试未因此失败。

离线检查脚本和日志位于 `/tmp/moli-r11-offline-check.py`、`/tmp/moli-r11-check/`。需要 构建主机 终端完整检查时，使用正常项目环境运行 `./gradlew testDebugUnitTest compileDebugAndroidTestKotlin`；本轮没有把手工编译等同于该命令已通过。

## 本地提交与环境限制

原仓库 `.git` 为只读；正常 `git add` 返回 `Unable to create .../.git/index.lock: Read-only file system`。原仓库 HEAD 保留 `0a3f432`，工作树保留全部本轮改动。

为保存可审阅的本地提交，建立独立副本 `.codex-work/round11-local-checkout`，基于同一个第十轮提交，分支 `round11-local`。最终提交号、提交包和单提交补丁保存在 `.codex-work/round11-commit.hash`、`.codex-work/round11-commit.bundle`、`.codex-work/round11.patch`；它们只在本机。独立副本用于绕开原仓库只读元数据这一工作限制，不改原挂载和权限，不触碰远端。

原仓库在 构建主机 正常终端可写时，可核对并应用这一提交；需要先确认工作树变更与提交补丁完全相同，再暂存提交已有内容，避免 `git am` 覆盖工作树。没有用 reset 或清理文件来强行应用。

## APK 交付状态

**本轮 APK 未构建，大小、SHA256、APK 内包名/版本和签名均未核验。** 源配置仍为 `com.songguomusic.app`、`1.2.0 (29)`；源配置检查不等于产物核验。

本次 MCP 机器访问返回 `MCP tool call requires approval, but approval policy is never`，无法经此通道操作 构建主机 终端；CLI 也没有已登录会话。不通过当前沙箱代跑构建。已准备 [build-on-host.sh](build-on-host.sh)，供 构建主机 正常终端执行授权的构建及大小/摘要/包名/版本/签名核验；不会推送或打 tag。

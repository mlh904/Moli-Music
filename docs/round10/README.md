# 第十轮本地结果

基底为 3021d5c，接续第九轮，工作分支 main。没有 reset、push、tag 或 Release；没有运行 assembleDebug 或生成本轮 APK。版本号与播放淡入淡出未改。

## 逐项结果

| 项目 | 已完成 | 未完成或未测得 |
| --- | --- | --- |
| 抽屉闪退 | 对照上游 15ad667、r6 12c0e45 和 r9；确认抽屉、箭头、状态机、原生窗口文件在 r6 与 r9 内容完全相同；追到 r7 新增的动态毛玻璃路径；修正该路径在目标失效时仍按被拒绝尺寸录制空图层的问题；增加真实抽屉随机切源、主题切换、收起、下滑回归 | **没有定位并证实测试人员真机的崩溃根因，不能报已修复。** 缺完整 FATAL EXCEPTION 栈、手机型号、Android 版本、当时材质；完整手势序列、同平台多账号切换未测得 |
| 卡顿 | 拼贴生成后在本次主页立即接管，整图实际解码且原淡入完成后释放独立封面；背景源共用毛玻璃过滤结果，滚动只移动取样；音乐库背景几何移到测量阶段并去掉重复全屏离屏合成；撤去第七轮强制合成全部根页和等待三帧的点击预热 | 不能证实全部卡顿消除或满帧；60/90/120Hz 前后平均帧耗时、超预算比例及点击延迟均为 **未测得**；GPU 像素结果与功耗未测得 |
| 白闪 | 保留第九轮窗口、主题与白度代码；已有模式反转 JVM 属性通过；加入抽屉打开时主题反转的设备回归 | 本轮模式切换实际画面 **未测得**；不能用 JVM 属性替代视频或逐帧验证 |
| 图标 | 使用现有母图与生成器，把 adaptive、legacy/圆形、通知的标记比例统一乘 .95；背景保持满覆盖；六密度安全圆、方圆中心、通知轮廓及相对 r9 缩小属性通过 | 本机 PNG 前后预览已看；OEM 启动器、通知栏和真机主观大小 **未测得** |

抽屉对照证据见 [drawer-comparison.md](drawer-comparison.md)，性能差异与采集方法见 [performance.md](performance.md)，新增不变量见 [invariants.md](invariants.md)。

## 验证

- 标准 ./gradlew testDebugUnitTest --offline --console=plain 没有开始构建：Gradle 文件锁服务无法确定可用 wildcard IP。
- 使用项目已有、由 Gradle 解析的依赖和 mockable Android jar，调用缓存的 Kotlin 2.4.10 / Compose 编译器。改动主文件及直接调用方、全部 26 个 JVM 测试源编译；两个 Android 测试文件也编译。该检查使用第九轮的未改动类，不是从零 Gradle 构建，也不生成 APK。
- 最终 JUnit 执行 **89 项，通过 89，失败 0，JUnit ignore 0**。两个原协议测试在首次完整运行中因 ServerSocket: Operation not permitted 失败，最终明确排除；它们的本轮通过情况为 **未测得**，不是通过或静默跳过。名称与原因见 [validation.json](validation.json)。
- 新增 JVM 性质：seed 10001 的 20,000 组任意浮点图层尺寸；seed 10002 的 5,000 组滚动取样映射；seed 10003 的 1,000×80 次拼贴成功/失败/身份变更事件；图标六密度的 r9 对比。已有 r9 模式、抽屉几何、刷新率选择和数据回归同跑。
- 新增设备性质：seed 10004 对真实 UnifiedPlaylistGlassGroup 连续 80 次随机滚动并检查重组次数不增长；seed 10005 对真实抽屉 24 轮切源/模式/展开/^/下滑；seed 10006 连续快速请求根页面并检查最终选中项。它们**只编译，未运行**。原 r9 真实模式/抽屉/FrameMetrics 采集保留。
- 手工离线运行时 OkHttp 输出了一次 Android Log 未 mock 的回退提示；JUnit 没有因此失败。真实网络、Android/GPU 和系统行为不在这次 JVM 结果范围内。

本机 ADB 在沙箱中不能启动监听；提权只读设备检查被自动审批服务故障拒绝（HTTP 404，服务不支持 codex-auto-review 模型，检查未执行）。已有机器没有 Android emulator/system image；未取得设备、崩溃栈或本轮帧样本。

本地日志和预览：

- /tmp/moli-r10-baseline-tests.log
- /tmp/moli-r10-offline-check.py、/tmp/moli-r10-offline-check.log
- /tmp/moli-r10-check/compile.log、android-compile.log、tests.log
- /tmp/moli-r10-final-compile.log
- /tmp/moli-r10-icons-before-after.png

逐条交付状态、本地提交号与最终检查见 /tmp/moli-round10-codex-summary.md。改动文件清单见 [changed-files.txt](changed-files.txt)。

## 本地提交状态

**本地提交未生成，HEAD 仍为 3021d5c。** 沙箱的 .git 挂载只读，普通 git add 无法创建 index.lock；提权创建本地提交的自动审批服务返回 HTTP 404（不支持 codex-auto-review 模型），操作未执行。45 个本轮文件保留在工作区，暂存区为空，没有绕过审批。

可审阅的单次本地提交脚本为 /tmp/moli-r10-commit-local.sh，提交说明为 /tmp/moli-r10-commit-message.txt；终端操作方执行脚本后才会实际生成提交号，并写入 /tmp/moli-r10-commit.hash。未完成本地提交是本轮的未完成交付要求。

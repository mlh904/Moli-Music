# 第十三轮本地结果

基底为第十二轮 `4f2b832`，接续其全部改动。没有 reset、push、tag 或 Release；没有在 Codex 沙箱编译 APK。

## 1. 个性化 → 玻璃

对比 `0a3f432`、`cf0ece3`、`4f2b832`，选中滑动块的内部 replica 与 fallback 都保留 `White @ 14% / 65%`（深/浅主题）。Efficient 路径的外壳另有不透明 `#282828 / #F4F4F4`。第十二轮仅让 BASIC 底栏外壳使用深色 tint，覆盖不到“玻璃”（LIGHT_REFRACTION）的这些白层。

本轮根底栏的玻璃选中体统一采用 `#303640 @ 18.8%`，内部录制层、正常镜头、缺背景降级、API 26–32 和 Efficient 路径均作相同暗色选择。玻璃外壳的浅色主题与 Efficient 路径也纳入处理，局部 tab 不套用根底栏的改色。按用户描述核对的目标是：底栏在两种主题中都透出背景、滑块保持暗色半透明，不再由内层覆盖白色块。

玻璃整体的不透明度相对降低 6%（乘 `.94`），没有迁移保存的配置。Demo 材质只投影 opacity，chrome 只降低 wash/coat 的 alpha。三组 optical recipe、blurRadius 计算、毛玻璃文件、shader、图标、主题窗口和其它淡入淡出没有更改。BASIC 毛玻璃保留第十二轮的样式。

**未取得 2026-12-11 14:42 原截图；未完成真机或像素对照，不能声称已精确还原原截图。** 新增生产底栏绘制设备用例覆盖两种主题 × 正常/高效/缺失背景，仍需在 API 26、31–32、33+ 的真实设备验证。

## 2. 切页与加载

第十二轮点击路径直接 `updateCurrentPage`，动画为 0ms。本轮恢复原有 native Pager 的横向移动，默认时长 **220ms**，由应用动画速度和系统动画时钟缩放；不用长淡入或跨页 alpha 混合。旧 fling、旧 tab 动画仍可被新请求取消，手势弹簧与其它页面转场不改。220ms 是配置时长，**不是实测的点击完成时间**。

保留四个根页面的渐进预组合；主页/音乐库在 Pager 精确归位两帧后才放行刷新，预组合时可以后台读本地缓存。归位前仍展示已完成快照，刷新不会要求点击等待网络。没有缓存的首次加载仍需等待真实数据。

静态排查确认并处理的主线程工作：

- 音乐库整批歌单合并、排序、最近访问筛选、stable key 构建从 composition 中移到 Default dispatcher，UI 只接收完成的列表。
- 主页历史队列的恢复与列表投影移到 Default，只有旧记录确需恢复时才建立全本地库 ID 索引。
- 账号与目录在同一锁下捕获；后台只使用匹配账号的目录和冻结封面，避免同歌单 ID 在切号后串用旧账号的封面或列表。
- 插件本地快照的 JSON/模型映射移到后台；隐藏页只读缓存，不启动插件或网络。保留缓存有效期、账号/内容版本、认证错误和请求 epoch 检查。
- 封面旧缓存 journal 探测移到 IO；网络和解码使用后台 dispatcher。现有 Coil 内存/磁盘缓存继续使用。
- 藏馆日列表去重与设置音源名称/配置投影移到后台。归档查询原来已走 IO，设置缓存大小统计原来已走 IO，本轮不把既有行为算成新增修复。

Compose 的组合、布局、绘制必须在 UI 线程执行，插件 WebView API 也须遵守 Android 的 Main 线程要求；本轮移走的是上述数据投影、磁盘工作和图片 fetch/decode。Coil 原本默认后台加载，本轮显式固定 IO/Default。四页预组合的 UI 成本、内存/GC、GPU/毛玻璃历史是否仍造成用户描述的叠影，均未取得设备证据，**不能报所有卡顿或叠影已经消除**。

| 真机场景 | 点击到视觉完全稳定 | 平均帧耗时 | 最大帧耗时 |
| --- | --- | --- | --- |
| 主页 | 未测得 | 未测得 | 未测得 |
| 音乐库 | 未测得 | 未测得 | 未测得 |
| 藏馆 | 未测得 | 未测得 | 未测得 |
| 设置 | 未测得 | 未测得 | 未测得 |

新增采样入口测真实 tab 点击到精确归位语义被观察到的时间，并分别记录切页与归位后 500ms 的 FrameMetrics 平均/最大耗时和丢回调数。该归位时间包含 accessibility/轮询延迟，不等于封面、数据、GPU 已完全稳定；后者仍需视频逐帧和 Perfetto 验收。没有满帧声明。

## 3. 抽屉

第十二轮 `MusicSourceArtwork.kt`、`MusicSourceMark.kt`、`PlatformVisuals.kt` 安全加载和通用音符兜底逐字节保留。adaptive launcher 不重新交给 Compose `painterResource`。

保留旧回归，并新增 seed 13003 的 12 轮真实完整序列：打开头像抽屉 → 切两个已登录账号之一 → 再打开并切 LOCAL 音源、实际绘制 adaptive 头像 → 再打开完整列表 → `^` 收起 → 下滑关闭。前置账号不足或用例跳过不能算通过。

**真机完整序列未运行，尚未达到“真机不闪退才算过”的验收条件。**

## 4. 验证

最终检查记录见 [validation.json](validation.json)。标准 Gradle 单元测试在构建启动前因 `Could not determine a usable wildcard IP` 被阻断。后续缓存依赖下的 Kotlin/Compose 编译与 JUnit 结果单独记录，不等于全量 Gradle 构建；Android 用例仅编译，未运行。

最终离线编译覆盖 61 个主源码、37 个 JVM 测试源码和 5 个 Android 测试源码。JUnit 执行 126 项，**通过 124 项，产品断言失败 0，环境受阻 2 项**，ignore 和 assumption skip 均为 0。两项 Navidrome HTTP 测试因 `ServerSocket: Operation not permitted` 受阻，未当作通过。OkHttp 输出 Android Log 未 mock 的回退提示，没有造成测试失败。

检查日志、编译源清单与离线检查脚本保留于 `.codex-work/round13-validation/`。已验证资源 XML 语法、未改动文件摘要、脚本 Bash/Python 语法及 `git diff --check`。

## 5. 本地提交

原仓库 `.git` 只读；写入索引的自动审批服务返回模型配置错误，没有执行该操作。完整本地提交位于 `.codex-work/round13-local-checkout`，直接接续 `4f2b832`，原工作区保留全部修改。提交信息、bundle、patch 及逐文件一致性记录保存在 `.codex-work/round13-*`，入口为 `.codex-work/round13-local-commit.json`。没有 reset 或清理工作区。

## 6. APK 与外部验收

**本轮 APK 未构建；大小、SHA256、APK 内包名/版本和签名均未测得。** 源配置为 `com.songguomusic.app` / `1.2.0 (29)`，源配置核对不代替产物核对，旧 APK 不作为本轮产物。

仅在 构建主机 外部正常终端运行：

```sh
bash docs/round13/build-on-host.sh
```

该脚本执行 JVM 测试、Android 测试编译及 `./gradlew assembleDebug`，然后核对大小、SHA256、包名、版本与签名有效性。通过 `MOLI_TRUSTED_APK` 或 `MOLI_EXPECTED_CERT_SHA256` 可核验与此前可信包的证书是否一致；未提供时不会声称签名延续性已验证。当前仓库不含私有签名配置。

匹配的 app/test APK 已在准备好的真机安装后，运行：

```sh
bash tools/verify-round13-device.sh
```

脚本保留崩溃与退出记录，运行玻璃/短动画、adaptive/fallback 与完整抽屉回归，再采实际四页点击的帧耗时。脚本本身不构建、安装、清理应用数据或替用户登录。当前所有设备项仍未执行。

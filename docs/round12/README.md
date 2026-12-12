# 第十二轮本地结果

基底：第十一轮 `cf0ece3`；未 reset，未丢弃第十一轮改动。任务与真实报告分别来自 `/tmp/moli-round12.md`、`/tmp/moli-r11-crash.txt`。本轮日志：`/tmp/moli-round12-codex.log`。没有在沙箱执行 `assembleDebug`，没有 push、tag、Release，也没有运行模拟器代替真机验收。

## 1. 抽屉：已定位资源加载根因，真机验收未完成

真实栈与 `cf0ece3` 源码逐行对应：

- `MusicSourceSwitcher.kt:569–578` 是完整列表中的 `builtin:LOCAL` 行，调用 `MusicSourceAccountMark("builtin:LOCAL", null)`。
- `MusicSourceMark.kt:122` 调用 `painterResource(R.mipmap.ic_launcher)`。这是有效的非零资源 ID，但 API 26+ 会选中 `mipmap-anydpi-v26/ic_launcher.xml`，根为 `<adaptive-icon>`。
- Compose `painterResource` 将 XML 交给 `loadVectorResource`，仅接受 `<vector>`；adaptive icon 因类型不支持而抛 `IllegalArgumentException`。这与报告的 `PainterResources.android.kt:95` 一致。
- **不是 Navidrome 图标损坏，也不是 ID 为 0。** `navidrome_music_source_mark.xml` 是合法 vector，未发现其他限定目录覆盖。7 个透明音源标记和本地/YouTube 图标均核对了根、viewport 与 path；平台位图通过设备用例补充实际解码覆盖。

新增安全加载器：vector 使用非 composable 的 `ImageVector.vectorResource`，位图使用 `ImageBitmap.imageResource`；LOCAL 的同一个 launcher 资源显式交给 Android adaptive drawable 解码并转为有界位图，保留 M 图案。所有非法 ID、不支持 XML、解析/解码异常返回空值，画无资源依赖的通用音符。`MusicSourceMark` 和本地 `PlatformLogo` 不再调用会在此处抛异常的 `painterResource`。

回归 fixture 为完整原始崩溃报告：12684 字节、139 行，SHA256 `1898549237ccb7a9b2224bb98b7b0a803b4c81399288f4c69f81c255a92f39b1`。新增 6 项 JVM 回归覆盖真实栈、原 launcher 类型、全部透明图标、无效 ID 与解码异常 fallback；4 项 Android 回归覆盖真实 adaptive 解码、全部资源、selector/未知 ID 和实际 LOCAL composable 的组合/绘制。

**未测得**华为真机“点头像打开 → 切换账号 → 切换音源 → ^ 收起 → 下滑关闭”完整序列。已有 `Round9DevicePropertiesTest.randomAccountSourceSwitchFoldAndSwipeSequenceDoesNotCrash` 等抽屉序列入口保留；本轮设备测试仅编译，不宣称闪退已完成真机验收。

## 2. 切页：点击直接定位，空闲预合成，尊重系统 60 Hz

主 tab 使用 native `HorizontalPager`，没有 root Crossfade。旧点击路径使用相邻页 spring，远跳则用 `320 + 55 × (abs(pages) - 1)` ms（正常速度最高 430ms），途中所有中间页经过 viewport。`0a3f432 → cf0ece3` 在此处仅增加抽屉诊断调用，过渡路径不是第十一轮新增。

现在 tab 命令在同一个 `UserInput` mutation 内直接更新目标页、当前页及零偏移，点击切页动画为 0ms；旧 fling 被取消。手势翻页 spring、其它 NavHost 过渡、局部淡入淡出与时长不变。没有设备/Perfetto 证据确认视频发虚叠影的具体 GPU/毛玻璃根因，因此没有改全局 blur/history 来猜测修复。

首屏 ready、Root 前台/聚焦/无遮挡、无滚动和横向触摸时，每两帧把预合成范围从相邻 1 页渐进扩至覆盖 4 个固定页；实际页面内容 admission 与归档保留范围同步使用该半径。点击本身不等待预合成，首次很早点击仍可能发生目标页初始化。隐藏页保留原有网络/动画/封面工作门控；额外阻止隐藏归档首次预合成初始化 history lifetime，以免取消共享回听。

已审计路径：账号目录与归档查询已有 IO dispatcher，列表映射已有 Default dispatcher，常用封面走 Coil AsyncImage，调色与磁盘缓存已有后台处理；没有发现可信的同步切页网络/封面解码证据。保留 4 页可能增加内存/GC 成本，这部分未测得。预合成本身仍在 Compose/UI 线程上进行，不能把“移到空闲时”写成“UI 线程没有重活”。

撤回第十一轮选最高刷新率的窗口策略：窗口 mode/rate 不固定，View、WebView 和 Compose 动作期间均使用当前系统应用刷新率，移除动作期间的 High category 投票。优先采用与诊断相同的 `Display.refreshRate`，避免 ARR 的 physical 120 / app 60 口径不一致；新增回归覆盖该情况与各档系统模式。帧诊断继续显示平均、最大、超预算，并明确标注“屏幕 … Hz”。60 Hz 预算约 16.67ms，不能用刷新率代替实际帧耗时。

| 数据来源 | 平均帧耗时 | 最大帧耗时 | 超预算比例 |
| --- | --- | --- | --- |
| 修改前，用户提供的华为视频（屏幕 60Hz） | 26–31ms | 354.43ms | 89–94% |
| 修改前，本代理独立实测 | 未测得 | 未测得 | 未测得 |
| 修改后，本轮真机数据 | **未测得** | **未测得** | **未测得** |

新增 `Round12PagerPropertiesTest` 使用生产预合成 helper、页面 admission 和真实 Pager，检查 4 页预先组合/测量、点击只绘制零偏移目标页、中心截图无混色、页面复用以及取消旧 fling。它仅编译，**未运行，也不是已完成的帧率基准测试**。不宣称满帧。

## 3. 底部深色玻璃：限于底栏外壳与迷你条

对照 `0a3f432` / `cf0ece3`：`FrostedGlassMaterial.kt`、`DemoLiquidGlass.kt`、`MiniPlayer.kt`、`SongChromeBottomNavigation.kt`、`SongChromePlaybackMaterial.kt`、`SongChromeNavigationLens.kt` **没有差异**。第十一轮只在相关 chrome appearance/history 路径移除了 33ms 取样门槛；BASIC 模式绕过这些路径。不能据此认定第十一轮哪项颜色修改引发变白，也没有两轮真机截图用于像素对照。

实际可确认的白化路径是：BASIC 底部材质继承 `LocalGlassDarkInk`；浅色主题为 true，`frostedTint(true)` 返回 `#E0E4E8 @ 26%`，形成浅色磨砂。本轮复用原有 `frostedTint(false)` 的 **`#303640 @ 32%`**，只让根底栏外壳和 referenceChrome 迷你条固定采用它。现有白色文字/图标前景适配此深底，无需改图标形状。

具体改动：`frostedGlass` 增加可选 ink override（默认继承现状）；`songChromePlaybackMaterial` 只在 BASIC 分支转发；根底栏专属 overload 和迷你条显式传 false。本地 tabs 虽也使用 Dock 枚举，但没有被批量改色。API26–30 使用同一深色 tint-only fallback；API31+ 保留原模糊。选中 lens、头像按钮、其它毛玻璃、高级折射模式、grain/rim、白闪、图标资源与淡入淡出不改。**真机外观和像素结果未测得**。

## 4. 实际验证与未完成项

最终结果：19 个主代码文件、全部 33 个 JVM 测试源及 4 个 Android 测试文件编译通过；JUnit 116 项实际执行，114 项通过、0 项产品失败、2 项本地 HTTP 用例因 `ServerSocket: Operation not permitted` 受环境阻断（不计通过），ignore/assumption skip 均为 0。详情见 [validation.json](validation.json)。使用项目缓存 Kotlin/Compose 编译器与已解析依赖，复用未修改的主类；**不是全量 Gradle 构建，不生成 APK**。Android 用例只编译。XML 语法检查、崩溃 fixture 字节核对、`git diff --check`、构建主机 脚本 `bash -n` 已执行。

设备抽屉完整序列、切页实际画面和修改后的平均/最大/超预算、底部实景效果、4 页保留的内存/GC 成本、APK 产物核验均未完成。代码层修复不能代替这些验收。

## 5. 本地提交与 APK

原仓库 `.git` 为只读；实际 `git add` 返回 `Unable to create .../.git/index.lock: Read-only file system`。没有更改挂载或权限，也没有 reset。

完整结果保存在独立本地副本 `.codex-work/round12-local-checkout`，分支 `round12-local`，父提交为 `cf0ece3`。提交后将逐文件校验与原工作目录相同。提交号记录于 `.codex-work/round12-commit.hash`；单提交 bundle/patch 保存为 `.codex-work/round12-commit.bundle`、`.codex-work/round12.patch`。原仓库 HEAD 仍为 cf0ece3，原工作树保留全部修改；副本提交完成后的工作树应为空。仅本地操作，无 push/tag/Release。

**第十二轮 APK 未构建，大小和 SHA256 未取得，APK 内包名/版本/签名未核验。** 源配置仍为 `com.songguomusic.app` / `1.2.0 (29)`；源配置不等于产物验证。目录里已有 05:08 的旧 APK 早于本轮修改，不能作为本轮交付产物报告。

已准备 [build-on-host.sh](build-on-host.sh)，仅供 构建主机 正常终端执行 JVM 测试、Android 测试编译、`./gradlew assembleDebug`，随后核对 APK 字节数、SHA256、包名/版本、签名有效性并记录证书指纹。与此前可信安装包是否同一签名仍需对比可信指纹。脚本不安装、不推送、不打 tag，不在本轮沙箱执行。

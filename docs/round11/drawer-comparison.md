# 第十一轮抽屉对照与崩溃记录

基底为 `0a3f432`；工作前已核对 `git log` 和 `git status`。本轮没有 reset。**测试人员报告的真机闪退仍未证实修复**：没有该次 FATAL EXCEPTION、机型、Android/API 或 native tombstone，也没有可用于本轮验收的真机。

## 历史证据

下表是仓库中四个真实 Git 对象的文件 blob 前十位；相同值代表逐字相同。

| 文件 | 上游 v1.0.27 `15ad667` | r6 `12c0e45` | r9 `3021d5c` | r10 `0a3f432` |
| --- | --- | --- | --- | --- |
| HomeAccountsPopup.kt | 2a116a759b | beb118d147 | beb118d147 | beb118d147 |
| MusicSourceSwitcher.kt | 47357d503c | 8c77e6b898 | 8c77e6b898 | 8c77e6b898 |
| RootAccountSettingsState.kt | 55e675c8d6 | 同上游 | 同上游 | 同上游 |
| RootAccountSettingsCardHost.kt | 00299ed02c | 同上游 | 同上游 | 同上游 |
| HomeAccountsPlacement.kt | 43fc9f5958 | 同上游 | 同上游 | 同上游 |
| SongChromeAppearance.kt | 9a1e9c5231 | 同上游 | 同上游 | 同上游 |

上游到 r6 的弹窗差异为 Navidrome 行、配置入口和不为 Navidrome 启动平台二维码；本轮没有把这些历史数据接入差异认定为根因。r10 的毛玻璃缓冲校验位于 `FrostedGlassMaterial.kt` / `FrostedBackdropPlan.kt`，保留该修正，**没有证据把缓冲疑点认定为 ^ 闪退根因**。

## 实际路径与本轮改动

| 核查点 | 原来路径/边界 | 本轮处理与证据边界 |
| --- | --- | --- |
| 头像打开 | `openRootAccounts` → `select(ACCOUNT)`，有 sibling host 使用共享 carrier，否则 legacy panel | 保留两条路径、原位置和几何；记录打开操作 |
| 顶部 ^ | `SourceExpandHint` → `returnToQuick`，退回快捷列表，不关闭整个弹窗 | 原来两个布尔值改为 `QUICK` / `FULL_RETURNABLE` / `FULL_FIXED` 单一可保存状态；点击和手势共用合法转换与禁用判断 |
| 半展开 | 自定义 popover 的弹簧几何中间帧，不是 Material SheetState 的 HalfExpanded 锚点 | 保留原 carrier 动画；没有虚构 SheetValue 映射或修改时长 |
| 完整/快捷列表切换 | 同一个 LazyColumn 更换 LazyListState 和项目集合；`LaunchedEffect(complete)` 在收起后请求完整列表重测 | 为两种模式分别建立 LazyColumn 测量/预取 owner；完整列表状态按模式重建，新一轮展开自然回到顶部；移除收起后对旧列表的 `requestScrollToItem(0)`。这是防止旧测量所有者继续工作的代码修正，尚无设备栈证实它就是此次闪退原因 |
| 完整列表下拉 | 先滚到顶部，累计余下拖动，达到门槛退回快捷 | 保留原手势门槛、触感及取消路径；收起受 enabled / pending-operation 门槛约束 |
| 快捷列表下滑 | `onCompactDismiss` → dismiss → carrier 退场 | 保留原退场；共享和 legacy 路径都记录关闭 |
| 账号/音源 | 内置、插件、Navidrome 真实选源后关闭；登录页拥有自己的返回与取消工作 | 保留实际数据调用，记录账号选择、刷新、退出、登录、保存账号切换和音源选择；记录中不传昵称、ID、服务器地址或密码 |
| 主题/毛玻璃 | r9 保留 Activity；玻璃按真实背景、尺寸和映射重录 | 不改窗口背景色、主题白度或原淡入淡出；CPU/GPU 原生路径尚未设备复现 |

## 本机崩溃抓取

- 在 `Application.attachBaseContext` 注册全局未捕获异常处理器，兼容初始化时 applicationContext 尚不可用的情况。
- 同步写入应用私有 `files/diagnostics/latest-crash.txt`，包含 FATAL EXCEPTION、异常类型、stack frames、Caused by、Suppressed、设备、Android/API、版本、UTC 时间和最后操作；只保留最新一份，通过临时文件及 rename 原子替换。
- 为避免账号密码、URL 或任意用户输入进入记录，**不读取/保存异常 message、Throwable.toString 或自定义线程名**。因此这不是原始 logcat 的逐字副本；异常消息不在记录内。常规调用栈和原因链保留，异常循环/超过 32 层/8,192 帧/512 Ki 字符时设上限，避免抓取本身耗尽资源。
- 抓取失败仍调用原来的 runtime handler；不吞掉原崩溃、不自动重启。磁盘满、异常处理器报错的交接已加 JVM 回归；OOM 或进程被系统立即终止时写入仍只能尽力。
- 下次启动进入“设置 → 诊断信息 → 本机崩溃记录”，可查看、选择文本、复制和通过系统分享文件。独立 FileProvider 仅开放诊断目录，接收者由用户在系统面板选择。
- 没有网络上报代码；Android 云备份和设备迁移显式排除诊断目录。现有手动备份为结构化业务数据，不读取该文件。
- 只捕获 Java/Kotlin 未处理异常。SIGSEGV、SIGABRT、GPU/RenderThread native abort、ANR、系统杀进程不经过它，仍需 logcat / tombstone / Perfetto。不能承诺所有“闪退”都会生成此文件。

## 回归与待验收

JVM 回归覆盖列表状态边界、异常隐私/原因链/循环、抓取失败后原异常转交、文件原子替换和失败清理。设备测试新增 `Round9DevicePropertiesTest#round11RepeatedFoldAfterFullListScrollKeepsDrawerAliveAndResetsItsViewport`，覆盖滚动后立刻点 ^、反复展开、首行重置；**仅编译，未运行**。

已有真实抽屉流程测试仍可在准备好的手机运行：

```sh
adb shell am instrument -w \
  -e class com.songguomusic.app.Round9DevicePropertiesTest#round10DrawerSourceThemeFoldAndSwipeSequencesRemainAlive \
  com.songguomusic.app.test/androidx.test.runner.AndroidJUnitRunner

adb shell am instrument -w \
  -e class com.songguomusic.app.Round9DevicePropertiesTest#round11RepeatedFoldAfterFullListScrollKeepsDrawerAliveAndResetsItsViewport \
  com.songguomusic.app.test/androidx.test.runner.AndroidJUnitRunner
```

前提是已完成引导、有真实账号和两种音源，并有快捷/完整两态。缺前提是跳过，不能算通过。自动测试不会主动退出账号；同平台已保存账号切换需另作真实业务验证。

| 验收项 | 本轮结果 |
| --- | --- |
| 头像打开 → 切账号 → 切音源 → 展开/^ 收起 → 下滑关闭完整序列 | 未测得 |
| 同平台已保存账号切换 | 未测得 |
| 抽屉打开时深浅模式切换无白闪 | 未测得；已有颜色/窗口 JVM 属性通过 |
| 本机捕获真实闪退，下次启动查看/复制/系统分享 | 未测得；格式/文件/交接 JVM 回归通过 |
| OEM 图标、通知图标实际显示 | 未测得；资源与 r10 相同，六密度属性通过 |
| 真机崩溃根因与修复确认 | 未确认；缺设备栈及完整序列复验 |

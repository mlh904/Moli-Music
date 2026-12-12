# 抽屉逐项对照

对照对象是仓库中真实 Git 对象：上游 v1.0.27 15ad667、r6 tag 所指 12c0e45、第九轮基底 3021d5c。下表列的是文件 blob ID，故 r6/r9 两列相同表示文件内容逐字相同，而不只是目测近似。

| 文件 | 上游 | r6 | r9 |
| --- | --- | --- | --- |
| HomeAccountsPopup.kt | 2a116a759b | beb118d147 | beb118d147 |
| HomeAccountsPlacement.kt | 43fc9f5958 | 同上游 | 同上游 |
| MusicSourceSwitcher.kt | 47357d503c | 8c77e6b898 | 8c77e6b898 |
| RootAccountSettingsState.kt | 55e675c8d6 | 同上游 | 同上游 |
| RootAccountSettingsCardHost.kt | 00299ed02c | 同上游 | 同上游 |
| SourceModalSheet.kt | e91995c1f5 | 同上游 | 同上游 |
| GlassDialogWindow.kt | 287aaa5f08 | 同上游 | 同上游 |
| ButtonGlassExpansion.kt | 73b4e6f339 | 同上游 | 同上游 |

上游到 r6 的账户弹窗改动是 Navidrome 数据源行、跳转数据源配置及该源不启动平台 QR 登录；r6 已包含这些改动，它们不是第七轮新引入的差异。

## 交互与边界

| 核查点 | 当前/上游实际路径 | r7 以后差异与结论 |
| --- | --- | --- |
| 头像打开 | openRootAccounts → RootAccountSettingsState.select(ACCOUNT)；无 sibling host 时使用 legacy panel | 账户 host/state 在 r6/r9 相同；第七轮改动在根分页预热与共用材质，不是新增 SheetValue |
| 展开完整列表 | expandFullList 先验证 canExpand，设置 enteredFullFromQuick 和 showFullList | 核心处理与上游相同 |
| 顶部 ^ | SourceExpandHint.onClick → returnToQuick；清 armedLogout、showFullList、enteredFullFromQuick | 与上游及 r6 相同；**没有擅自改为关闭整个弹窗** |
| 展开/半展开/收起 | 此抽屉是自定义 popover，并非 Material ModalBottomSheet/SheetState；完整与快捷由两个布尔量决定，几何 travel 可有中间帧 | 没有可直接修复的 HalfExpanded/Hidden 锚点映射；原 SourceModalSheet 文件也未变 |
| 手势下拉 | 完整列表先滚回顶部，再累计向下拖动并退回快捷；快捷卡下拉调用 dismiss | 与上游的手势门槛、取消和 Back 归属相同 |
| 切源与登录 | 内置源/插件/服务器选择完成后 dismiss；登录页有独立 Back，取消所拥有 QR job | Navidrome 行是 r6 之前已有差异；同平台保存账号切换仍需登录页真机实测 |
| 缩放时玻璃 | r6 BASIC 为静态 tint/grain；r7 把它改成 frostedGlass，新建滤镜图层、取样背景，并在缓存失效时重录 | 这是新增的原生/GPU 执行路径；缺真机栈时不能认定它就是崩溃根因 |
| 主题 | r9 已保留 Activity，主题/窗口/玻璃白度同步；r10 保留这些代码 | 主题切换时的 Android 渲染与焦点实测未测得 |

## 本轮确实修改的相关代码

第七轮 frostedGlass 计算了 usable=false 后，失效分支仍会在曾有显示列表时执行 layer.record(size = buffer)，其中 buffer 正是刚被拒绝的尺寸。现在先用有限、正数、边长/字节限制的计划校验；失效时用合法 1×1 空层释放旧引用。该尺寸错误有随机性质测试，但**没有证据把测试人员的 ^ 闪退等同于这个错误**。

普通背景可复用过滤结果；缩放/剪切矩阵不复用，保留原局部滤镜。绘制同时观察原有 reveal/ancestor transform，使取样跟随收起和分页位置。没有改原收起箭头、列表状态、Back/QR 生命周期或播放淡入淡出。

真实回归入口：

~~~sh
adb shell am instrument -w \
  -e class com.songguomusic.app.Round9DevicePropertiesTest#round10DrawerSourceThemeFoldAndSwipeSequencesRemainAlive \
  com.songguomusic.app.test/androidx.test.runner.AndroidJUnitRunner
~~~

前提：完成引导，已有至少两个真实账号/音源行，并且有快捷/完整两态。缺前提明确 skip，不能计为通过。测试不会主动登出；会恢复系统夜间模式。它不等于同平台两个已保存账号的完整登录页覆盖。

**结果：交互路径和历史对照已完成；真实闪退未修复/未证实。** 后续必须取得完整 FATAL EXCEPTION（包括 caused by/native 部分）、设备型号/API、材质、触发前操作。若是 GPU/RenderNode/native 崩溃，还需要对应 native crash/tombstone，不能继续用几何通过替代定位。

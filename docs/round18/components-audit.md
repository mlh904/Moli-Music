# 第十八轮 components / motion 原版恢复核对

参考：`/tmp/Songguo-SONG-latest` 的 `ac051fc`（v1.0.29）；工作基底：`2b49e5a`。未运行 assembleDebug、未生成交付 APK。

## 恢复范围与保留边界

- 恢复原版 `ProgressivePagerMotion`、`RootPagerTapAlignment`、`RootArchiveRetention`、`AlbumCoverEntry`、`ImmersivePageMotion`、`RoundedBackMotion`、`MotionFrameRate`；删除我们新增的 RootPagerPreparation / WorkPolicy / Foreground / Transition。切页重新使用原版三参数 `moveRootPagerToTab`，取消自加的预先扩展合成范围、切页延迟数据工作、画面淡出叠加和滑动期间材质停录。
- 恢复原版 `CoverAmbientGlass.captureGlassBackdrop`、`DemoLiquidGlass.demoLiquidGlass`、`LiquidGlassMaterial`、`GlassOpticsAndBackdrop`、`SongChromePlaybackMaterial` / NavigationLens / ReferenceMaterial / Appearance / Policies / ControlFusion。底部按钮的原版透镜、跟随滑动、按压和胶囊形变完整保留。
- 删除我们新增的 `RetainedGlassMapping`、`FrostedBackdropPlan`、`FrostedGlassMaterial`、`SharedFrostedBackdrop`、`PersonalizationGlassAppearance`、`RootNavigationGlassAppearance`。不再给原版材质乘 .94 透明度、不再强制底栏选中体为深色、不再用全局 BASIC 替换原版液态玻璃；个性化使用原版 `LocalGlassConfiguration` 和原有光学参数。
- 恢复 Home 背景、MiniPlayer、封面进入、播放队列视觉、搜索顶栏、提示、设置参考玻璃、收藏按钮和网易评论标题的原版实现。
- 原版自带 `MotionFrameRate` 是动画期间自动请求高刷新率的临时租约，没有设置开关；原版 `ChromeHistoryPolicy` 的 33.3 ms 是自适应颜色分析提交间隔，原版背景/引导/账号光晕中的 28 ms 是其原有装饰采样。这些均恢复原版，不属于后来加入的降帧设置。原版 PlayerArtworkPrefetch 本就存在且与本轮前逐字节一致，保留。
- 原版 `PlayerMenuMaterialMode.BASIC` 及播放器菜单内基础材质分支原本就存在；删除的是后来扩展到页面与底栏的全局毛玻璃实现。旧偏好的迁移由主线 prefs 处理。

## 最小数据接入与修崩溃保留

- `MusicSourceMark`、`PlatformVisuals` 保留 Navidrome 的同级音源标识；没有新增独立布局或动画。
- `MusicSourceArtwork` 保留 Android drawable 加载 adaptive-icon 并转位图的修崩溃兜底、资源格式判断与资源无关的最终图标；`MusicSourceMark` 继续用于抽屉本地启动图标。相关 JVM / 真机资源测试保留。
- `RootAccountSettingsState.close` 的 DRAWER_DISMISS 崩溃诊断操作标记保留，不增加可见 UI。
- `SurfaceAndPageMotion.dailyCardSourceKey` 仅保留对所有音源 RADAR 独立卡片标识的扩展，防止 Navidrome 每日推荐与私人雷达共用来源标识。
- `AccountPlaylistSongRow`、`AddToPlaylistDialogs`、`CloudPlaylistCreationViewModel`、`PlaylistCreationForm`、`QueueSheet` 保留现有仓库/播放数据契约适配，布局与运动未增设其他实现；`GlassDialogAndSceneHelpers` 仅保留现有 QQ 权益字段适配；`SoftLiquidIcons.CACHE` 保留现有缓存入口所用图标。没有引回本地数据层没有实现的上游新接口。
- 原版收藏按钮与评论标题恢复 nullable 收藏状态文案，需要同时恢复原版字符串 `favorite_unknown`，主线负责资源合并。

## 删除的测试

删除 JVM 7 个文件、25 项（均针对本轮移除的实现或与原版相反的采样策略）：

| 文件 | 项数 | 原因 |
| --- | ---: | --- |
| ui/components/FrostedBackdropPropertiesTest.kt | 3 | 自加全局毛玻璃缓冲与变换 |
| ui/components/RetainedGlassMappingTest.kt | 6 | 自加保留映射 |
| ui/components/PersonalizationGlassAppearanceTest.kt | 2 | 自加透明度投影与强制深色选中体 |
| ui/motion/RootPagerTransitionTest.kt | 5 | 自加淡出与页面预热范围 |
| ui/motion/RootPagerWorkPolicyTest.kt | 4 | 自加切页工作门控 |
| ui/motion/PagerForegroundDrawNestingTest.kt | 3 | 自加前景淡出绘制 |
| ChromeDisplayCadencePropertiesTest.kt | 2 | 第十七轮取消原版采样间隔 |

删除 Android 设备测试 2 个文件、2 项：`PersonalizationGlassDeviceTest`（专测已删的强制深色底栏选中体）与 `Round12PagerPropertiesTest`（专测已删的页面准备/邻页预算/工作门控）。`tools/verify-round13-device.sh` 删除这两类测试的失效调用；保留抽屉、adaptive-icon、真实切页 FrameMetrics 测试。`Round9DevicePropertiesTest` 移除已删除 RenderAblation 的包装器与输出字段，原有设备测试断言/采样继续保留。本轮未运行设备测试，真机帧数据：**未测得**；闪白和切页手感需测试人员真机验。

为保留 `Round9DevicePropertiesTest.round13MeasureRealRootTabTransitions` 的真实定位等待，`AppRoot` 的原版 `HorizontalPager` 额外保留纯测量 `root_pager_settled_*` / `root_pager_moving` semantics 标记。标记仅在 semantics lambda 中调用原版 `exactlySettledPage()`：必须停止滚动、`currentPage == settledPage` 且 `currentPageOffsetFraction == 0f` 才报告稳定，不把底栏选中态当作分页稳定。状态读取不放进 composition，不修改原版布局、绘制、触摸、分页范围或动画；该标记也不能证明数据/封面已停止变化。

## 逐字节证据

以下本轮恢复的文件与 ac051fc 逐字节一致（脚本比较文件 bytes）。`DemoLiquidGlass.kt` 实现完整恢复原版，仅删去原版末尾多余空行，以满足 `git diff --check`。

- `components/CoverAmbientGlass.kt`
- `components/GlassOpticsAndBackdrop.kt`
- `components/HomeFlowBackground.kt`
- `components/LiquidGlassMaterial.kt`
- `components/LiquidGlassPlaylistPicker.kt`
- `components/MiniPlayer.kt`
- `components/NeteaseCommentsSheet.kt`
- `components/OnboardingGuide.kt`
- `components/QueuePlaybackVisuals.kt`
- `components/SettingsReferenceGlass.kt`
- `components/SoftLiquidFavoriteButton.kt`
- `components/chrome/AccountButtonHalo.kt`
- `components/chrome/SongChromeAppearance.kt`
- `components/chrome/SongChromeControlFusion.kt`
- `components/chrome/SongChromeNavigationLens.kt`
- `components/chrome/SongChromePlaybackMaterial.kt`
- `components/chrome/SongChromePolicies.kt`
- `components/chrome/SongChromeReferenceMaterial.kt`
- `motion/AlbumCoverEntry.kt`
- `motion/ImmersivePageMotion.kt`
- `motion/MotionFrameRate.kt`
- `motion/ProgressivePagerMotion.kt`
- `motion/RootArchiveRetention.kt`
- `motion/RootPagerTapAlignment.kt`
- `motion/RoundedBackMotion.kt`

核对时 components / motion 共 104 个当前文件，89 个与 ac051fc 逐字节一致；其余差异只包括上面列明的数据接入/诊断/源图标/EOF 格式处理和以下编译签名适配。主线后续提交与完整编译、离线 JVM 统计见总报告。

## 编译检查后的最小签名适配

- `TopActionNotice` 不引用本地数据层已删的 `QqLibraryActionException`；失败通告继续使用调用者提供的安全短文案。通告的玻璃、动画、时长和绘制保持原版。
- `TopLevelSearchChrome` 不引用本地 SearchViewModel 已删的 `SearchDetailReturn`、`takeCatalogReturn`、`beginNewSearch`，也不传不存在的 `restoredSearch` 参数；搜索窗采用现有 beginSearch 接口。搜索玻璃、展开/关闭/反向重开、输入接管和侧按钮动画保持原版。返回目录后恢复搜索滚动位置的上游数据保存接口未引回，不能称该状态恢复行为逐字节一致。
- 这两个适配对应 2b49e5a 中现有数据契约，未添加桥接类型或新功能。核对这些差异不涉及绘制/动画参数。

## 主线额外恢复的抽屉复核

此段为 root 在上面 components / motion 恢复清单以外额外恢复的 `screens/mine/MusicSourceSwitcher.kt` 与 `SourceSwitcherRows.kt`；不计入前面的逐字节文件数。原版抽屉布局、固定本地行、列表状态、折叠/展开/滑动手势、源选择后重新打开为紧凑卡全部恢复；保留最小 Navidrome 行和后台诊断。

- 原版紧凑模式 `SourceSwitcherRows.pinnedLocal` 保证本地行位于独立固定区域，完整模式只有列表内本地行，不会重复 key。源行分别使用 `builtin:` / `plugin:` / `navidrome:` 前缀，Navidrome 记录以仓库 UUID 为稳定 key。
- 本地行仍调用 `MusicSourceAccountMark("builtin:LOCAL")`，该组件继续使用 Android drawable 加载 adaptive-icon 并支持最终无资源图标兜底，未恢复会崩溃的 painterResource(adaptive-icon) 路径。
- Navidrome 与其他账号行复用同一 SourceRow、原版 animateItem 和行布局；补齐 `reserveActionSpace = complete`，避免完整模式仅 Navidrome 选中勾/文本右侧位置不对齐。Navidrome 行只接受 protocolId=navidrome 的真实记录，添加入口据同一过滤条件判断。
- Navidrome 选择先退出插件登录区域，再调用 `selectNavidrome(id)`；ViewModel 取消待处理插件打开任务，按 `navidrome:<id>` 保存浏览偏好，然后使用同一个 `currentSelectionFinished()` 回调。该回调设置 `compactOnReopen = true`，因此 Navidrome 也走原版收起和重新打开紧凑卡逻辑，不限 builtin/plugin。
- `rows.hasSignedIn()` 仍仅用于 builtin/plugin 退出账号确认态；Navidrome 不提供退出登录操作，因此无需扩展这项语义。未加新操作或新动画。
- 删除原先自加的 SourceListPresentation（三态替换）、动态 BoxWithConstraints 列表高度、key(complete) 重建列表策略及 3 项对应 JVM 测试。此 3 项为 root 额外删除，前文 components / motion 专项删除数仍是 25 项。
- 复核采用逐块 diff、现有仓库写入/回调链检查和 `git diff --check`；真机抽屉行为与帧数据仍未验／未测得。

# 第十七轮：玻璃切页路径审计

本轮针对源码中可证实的材质丢失路径增加保留策略。**真机玻璃像素、页面帧时间及刷新率数据均未测得；不能据此声称已经不闪，仍需测试人员真机复验。**

## 查到的路径与修正

1. 第十六轮已经让 `captureGlassBackdrop` 的 `backgroundOnly` producer 在页内运动时复用已有显示列表，也让普通 `demoLiquidGlass` 优先重放准备好的透镜。但 BASIC 毛玻璃没有同样的取样门控：每次 draw 都取坐标，短暂拿不到映射就 `forget()` 并清成 1×1，只剩浅色半透明 tint。现在 BASIC 通过 `RetainedGlassMapping` 在运动时保留成功的映射；页与背景同父移动时不再重复采样几何，复用已有共享模糊或局部滤镜输入。
2. 普通玻璃的覆盖型背景 carrier、draw cache 重建等未命中原先快速重放的路径，也会进入实时映射。现在同样保留成功映射，避免仅因运动过程中的坐标瞬态失效就走透明输入分支。尚未准备过的冷表面仍允许准备一次，不能拿“暂停更新”作为不给新表面材质的理由。
3. `ProvideSongChromePlaybackMaterial` 新增可选 `sourceUpdatesAllowed` 回调。AppRoot 可把页内和底栏接到同一“正在运动/停稳”信号；回调在 draw 中读取。映射器对每个 consumer 独立保留最后有效的映射，切页期间短暂失效可以继续使用；内容时钟及已经完成的自适应颜色分析在门控关闭时沿用已有状态，停稳后更新。
4. 底栏透镜独立于页面移动，不能把页面固定映射用于按钮拖动。底栏、播放栏和 BASIC 选中透镜明确继续使用有效实时映射，仅在运动且映射缺失时回用同源、同尺寸缓存。未修改 `SongChromeNavigationMotion` 的手势、弹簧、挤压、回弹、位置计算，也未修改 shader 参数、材料 tint 或深浅色选择策略。
5. 复核发现，原先 `primary` 的 `remember` key 包含 `canReuseMapping` 与藏馆采样观察者：从主页静止变为切页、或藏馆进入/离开 exposed 区间时，会重建 `ChromeMappedSource`，刚保留的映射也随之丢失。现在同步映射优化开关、藏馆观察者与更新门控使用 `rememberUpdatedState` 动态读取，不再作为该源的重建 key；各 role 的藏馆 consumer 包装也始终复用。`drawWhenReady` 仅在当前开关开启时启用同步缓存，仍在 `finally` 清理其临时引用；开关关闭保留正常实时准备/绘制路径。这样普通源身份跨上述切页状态变化保持稳定。
6. 页面整体 alpha 会同时使毛玻璃底色和玻璃滤镜变透明，因此取消整页 alpha。`RootPagerForeground.kt` 提供页内 `LocalPagerForegroundAlpha`：普通玻璃、BASIC 毛玻璃及 tint-only fallback 先以原 opacity 绘制材质，再只对最终 `drawContent` 的业务前景应用 alpha；没有玻璃的标题/列表可单独用 `rootPagerForeground()`。底栏在该局部页时钟之外，默认 alpha 1，直接绘制并不分配 fade layer。

保留键包含源对象身份、源尺寸、消费者尺寸与滤镜 padding。源更换、尺寸变化、滤镜边距变化、零尺寸都会使旧映射失效；停稳后的缺失映射也不会无限持有旧页面。这避免把旋转前、不同页面或不同 blur buffer 的取样直接搬来使用。

## 边界

- 保留的是有效映射、滤镜显示列表和已经完成的颜色状态。`GraphicsLayer` 中引用的子 RenderNode 仍是 live 对象；这不是不可变像素截图，不能宣称底栏整张背景已经冻结为上一帧像素。
- 页内 `backgroundOnly` producer 继续遵守现有准备帧重放策略。底栏的有效实时几何与显示刷新率仍照常跟随系统；没有添加定时器、跳帧或 30/60 Hz 帧率上限。
- 本轮没有修改 `RootNavigationGlassAppearance.kt`，保留上一轮浅/深主题中 Root 选中玻璃的深色内层与 fallback；已有主题回归用例仍应在整体验证中执行。
- 真正冷启动、已释放的层、非法尺寸及系统不支持 blur 时仍使用既有 fallback；不能把没有历史源的表面伪造为已有玻璃，也没有新增白色/灰色占位底。
- 前景 alpha 的同步 draw 重入保护能防止普通嵌套 modifier 再乘一次 alpha；它不是结构隔离。如果一张玻璃材质处在另一张卡片的业务前景子树或已缓存独立层内，仍会受到父 foreground 层的 alpha。无玻璃区域不能把整张有玻璃的祖先布局都套进 `rootPagerForeground()`。本轮不宣称所有任意深度的材质都获得绝对独立的 fade。

## 可验证结果

新增 6 个 JVM 用例，直接调用生产 `RetainedGlassMapping`，覆盖：240 个运动采样请求保持旧映射且不读瞬态坐标、运动中的首次准备、底栏独立实时位移及缺失回退、停稳后更新/拒绝缺失坐标、源/消费者尺寸与 padding 变更失效、零尺寸拒绝采样。

新增 3 个前景 draw 重入用例，覆盖同一同步 draw 树仅应用一次 alpha、非淡出祖先不阻止子区域自己的淡出、异常后下一次 draw 恢复及非法 alpha 归一化。当前前景 helper、Demo、Frosted 与 retained mapping 已使用 Compose compiler plugin 做局部编译，退出 0；这 3 个用例局部 JUnit 执行全过。

已用缓存依赖和第十六轮其余已编译类，独立编译当前 helper 与当前测试并执行 JUnit，6 项通过；随后对当前 helper、毛玻璃与 Chrome material 三个源码文件进行带 Compose compiler plugin 的局部编译，退出 0。上述局部检查使用旧轮其余 app classes，不能代替最终无旧 app Kotlin 类的全源码检查。最终全源码、离线 JVM 和设备测试源码编译状态以 [README.md](README.md) 与该轮 validation 记录为准。设备测试没有运行，底栏手动拖动和玻璃颜色的真机结果未测得。

## 真机复验重点

在 BASIC / LIGHT_REFRACTION、浅色 / 深色与自定义背景组合下，逐次及连续点选主页、音乐库、藏馆、设置，检查旧页/新页过渡期间底栏与卡片有没有短暂只剩 tint 或透明输入；同时拖动底栏透镜、打断切页再反向，检查透镜仍跟手。应分别记录设备刷新率、帧时间与可逐帧查看的视频；没有这些证据时，本报告只确认源码修正和离线验证。

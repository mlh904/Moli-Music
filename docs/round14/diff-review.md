# 第十四轮独立差异审查

审查对象：当前工作区相对 `b19c1e0` 的旧插件 UI 清理、`PluginManagementViewModel` 缩减及日历/月份缓存后台投影。只做静态审查；没有运行构建或设备测试，执行验证以本轮主报告为准。

## 旧插件页与账号抽屉

未发现影响现有抽屉/登录调用链的待修问题。

- 基线 `git grep -n 'PluginManagementSection' HEAD -- app/src/main` 只有该 Composable 自身定义，没有调用者；它不是 Manifest Activity、导航 route、JS bridge 或反射入口。`PluginCatalogRow` / `pluginCatalogRows` / `pluginText` / `pluginFlag` / `pluginObjects` 仅由这份旧 UI 及其专属 VM 浏览成员使用。移除整组没有切断仍在使用的页面入口。
- 唯一仍在使用 `PluginManagementViewModel` 的生产页面是 `ui/screens/mine/MusicSourceSwitcher.kt`。该页面仍调用 `select`、`loginSource`、`logoutSource`、`leaveSection`、`awaitPendingOperation`、`dismissMessage`，并读取保留的 `state` / `repository`；删掉的浏览、分页、插件导入/移除、设置、旧播放/喜欢成员不在这条调用链上。
- 抽屉初始化仍由 `MusicSourceSwitcherViewModel.initialize` 完成；插件选择/开启仍由其 `openPlugin` 调用仓库初始化、开启、capabilities。`PluginManagementViewModel.select` 自身也继续 `repository.initialize()`。因此旧 UI 专属 `initialize` 删除未导致仓库无人初始化。
- 登录仍经 `loginSource → select → signIn → MusicPluginRepository.signIn`，退出仍经 `logoutSource → select → signOut`；`PluginLoginHost`、`PluginSignInActivity` 及 Manifest Activity 声明保留。取消时的 navigation/operation revision、旧 Job cancel/join、`finishLogin(cancelled=true)` 以及 `awaitPendingOperation` 保留。
- 中间态曾发现 `plugins` 属性删除后 `select()` 内仍引用 `plugins.value`。已反馈，当前改为 `private val plugins = repository.store.plugins`，悬空引用已消除。应由最终 Android 编译再次确认。
- 不把“旧插件管理页不可达”推广为仓库/运行时不可达：主页、音乐库、搜索、沉浸页、WebView JS 桥与内建插件初始化仍实际使用插件系统，均应保留。

## 日历快照合并

未发现新增的窗口、过滤条件或取消竞态；需要保留本轮针对取消与后台遍历的测试。

- 旧 `ArchiveCurveCache.merge` 与 `HomeArchiveCoverCache.merge` 操作相同：拷贝旧 map/set，清除本窗口中的旧条目，把窗口内日期标为已读，再按输入顺序写入窗口内 payload。新 `ArchiveCalendarCache<T>.merge` 仅统一类型、用 `dateOf` 取日期并转到 Default dispatcher。重复日期仍由最后一条覆盖，窗口外旧条目保留，未来/下界之外输入不进入缓存，已读空日与未读日仍区分。
- `entries` / `coveredDays` 作为完成快照保留；后台只复制/遍历输入，没有改写页面正在使用的旧 map/set。新结果返回主线程后一次赋给 Compose state，避免展示半成品。
- 相关 `LaunchedEffect` 保留 `snapshotMonth`、payload、短试听/排除音源为 key，并补 `firstWeek` / `today`。窗口或过滤条件变化会取消旧协程；`withContext(Default)` 回原调用上下文时执行取消检查，已取消的旧结果不能越过 `cache = ...` 赋值覆盖新结果。
- 后台 CPU 遍历本身没有循环内 `ensureActive`；取消后这一次有限窗口计算可能继续到返回点，但结果被丢弃。现有窗口最多覆盖记录范围，属于取消响应速度限制，不构成向新过滤条件发布旧快照的问题。

## 主页月份读模型

未发现新增的共享可变 cache 后台访问或提前标记完成问题。

- `HomeListeningMonthCache.refresh` 只从 `rememberHomeListeningDays` 的单一 `collectLatest` 调用。前一次请求取消完成后才进入下一次，过滤条件、日期、选择窗口变化继续由原上游控制。
- Room 结果 `groupBy` 和 `HomeListeningDays` 的列表 flatten 现在走 Default；后台拿到的是本地 `payload`、`snapshot`，没有后台读取或修改共享 `cache`。
- `next` 从原 cache 拷贝后合并本次成功月份；大小上限 12 和保留请求窗口的淘汰规则延续。请求窗口来自最多 4 个去重月份，`first { it !in months }` 不会在正常调用中因所有 12 项均被固定而失效。
- 先计算 `projection`，成功回到调用线程后才 `cache.clear/putAll`、`publish`。取消时不会把未发布投影先标记为已加载，避免后续请求因命中未发布月份而跳过读取。
- 切过滤条件时主动清空旧过滤快照是原行为；不能为了“先显示缓存”跨短试听/排除音源条件保留错误范围的结果。

## 核对限制

本轮新增的 `Round14CalendarProjectionTest` 覆盖后台 payload/cache 遍历、保持旧快照、取消旧窗口不覆盖新过滤、重复日期与已读空日、月份发布仍在调用线程及过滤条件重读；审查时只阅读用例，没有将其当作已执行通过。

静态 diff 没有证明真实账号登录成功、设备抽屉不闪退、GPU 玻璃无卡顿，或切页点击到画面稳定的耗时。具体限制见 [feature-audit.md](feature-audit.md)。

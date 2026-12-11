# 第十六轮死代码清理证据

在第十五轮 `d2d6656` 基底上，扫描全部 app source set（main/test/androidTest）、Manifest/XML、JS 与 tools，逐项复核候选的声明、调用和框架入口。不能以只出现一次为由删除 `override`、Hilt `@Provides`、Room 生成入口或 `@JavascriptInterface`。没有合并行为不同的重复实现，没有删除功能、迁移、备份、测试或许可证来凑行数。

本子任务删除 4 个现有 Kotlin 文件中的 **48 个物理行，新增 0 行，净减 48 行**。这是清理范围的增删数；全轮源码前后总行数（包括切页等其它修改）见主报告统一统计。

| 文件 | 删除对象和行数 | 不影响实际功能的证据 |
| --- | --- | --- |
| `data/remote/NeteaseAccountRepository.kt` | `loadDailySongsForPlayback`，13 行 | 函数只有声明，没有调用、接口覆盖或框架注解；首页与每日页继续调用原 `loadDailySongs`，后者的账号隔离、缓存、质量校验与真实请求不变。 |
| `data/remote/MusicSourceApi.kt` | `dailyRecommendedPlaylists` 旧 API 和仅它引用的 `NeteaseDailyPlaylistsResponse` / `NeteaseRecommendedPlaylist`，24 行 | API 只有声明；两个序列化 DTO 的完整引用闭包仅为该方法/彼此。现有每日推荐获取歌曲而非该推荐歌单接口；日推歌曲、收藏歌单与目录 API 均保留。Retrofit 仅在调用代理方法时发请求，不存在按名称注册的入口。 |
| `data/prefs/SettingsRepository.kt` | `setHomeBackgroundImageName`，9 行 | 无调用；实际选图、裁剪和清除均由 `HomeBackgroundRepository` 调用原 `setHomeBackgroundSelection`，作为完整快照写入图片、源图和裁剪；旧 key 和读取/迁移仍保留。 |
| `ui/screens/player/NeteaseCommentFeedCache.kt` | `hasFeed`，2 行 | 无调用；真实评论逻辑继续使用 `prepareSong/store/restore/updateFeeds/invalidate`，各排序的稳定列表与 cursor 缓存不变。 |

删除后，对上述方法和 DTO 名称重新扫描 app 全部 source set 与 tools，零残余引用。上述 Kotlin 类均没有针对被删成员的反射/字符串调用，删减未触及依赖注入构造、资源、Manifest、签名或底部玻璃按钮实现。

其它单声明候选中，Spotify 登录契约、插件仓库安装、藏馆记忆/清除、玻璃导入/光学、框架/JS 回调等不按名称计数贸然删除。`RecentDao.observeRecent` 也保留：删除需让外部 KSP 重新生成 Room 契约，当前离线生成源码仍覆盖该方法；不为 2 行删减增加只能外部完整核验的生成源码契约变化。保留范围不能保证它们都已有可达 UI，但进一步删除需完整判断数据兼容与功能契约；本轮不以此追求 50% 源码删减。体积主要由 dex/库/资产决定，这 48 行清理不能直接换算 APK 节省量。

本子任务未执行 Gradle、`assembleDebug` 或联网动作。自查与全轮测试/编译最终状态见主报告；静态零残余引用不等于 Android/KSP 编译已通过。

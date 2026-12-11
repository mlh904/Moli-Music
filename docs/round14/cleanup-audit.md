# 第十四轮安全删减审计

基底为 `b19c1e0`。本文件只记录删减子任务；全轮统一口径的行数、文件数、APK 基线及验证结果见 [README.md](README.md)。本轮验证了源码减少，包体和启动收益尚待产物/设备测量；删除比例不能保证切页更顺，切页时的数据投影和渲染工作另外核查。

1. **删除无入口的旧插件管理 UI 与其独占状态。** `PluginManagementSection.kt`（629 行）在基底的 app 全部 source set、Manifest、XML、资源、JS、导航与 tools 中只有函数声明；无 `@Preview`、反射注册或 JS 桥入口。该文件的其它 18 个函数以及两个提示模型都是文件私有，只被这个无入口的函数调用。对应 `PluginCatalog.kt`（79 行）的行模型、目录投影和 JSON helper 只被这个旧页与旧页独占的 ViewModel 方法引用，一起删除。

   `PluginManagementViewModel.kt` 从 384 行缩减为 168 行，删除旧页独占的初始化包装、返回栈、安装/启用/设置包装、目录分页、播放/喜欢/歌单操作，以及 `PluginPage`、已无消费者的页面/喜欢/选曲状态。删除旧方法后，`RemoteMusicRepository`、`PlayerController` 两个构造注入没有用途，一并去掉；插件账户操作仍通过原 `MusicPluginRepository` 执行。没有删除插件仓库、运行时或 JS 资产。

   **保留并逐项检查真实入口：** `MusicSourceSwitcher.kt` 是该 ViewModel 的唯一外部消费者，仍调用 `select`、`loginSource`、`logoutSource`、`leaveSection`、`dismissMessage`、`awaitPendingOperation`；保留 `PluginLoginHost`、登录 WebView Activity、二维码请求、取消后等待、operation/navigation revision 和异常处理。保留 `@HiltViewModel` 入口及 `private val plugins = repository.store.plugins`，`select()` 继续以同一插件快照查找账户。保留方法中与已删除状态无关的行为不变；不是替换为另一套实现。

2. **删除 5 个只有声明的非入口成员。** 以下名称在基底的所有 app source set 与 tools 中均只有声明，删除后都为零引用：

   | 文件 | 删除内容 | 保留的实际调用路径 |
   | --- | --- | --- |
   | `data/cache/PlaylistAndFavoriteCaches.kt` | `readNetease`、`readPlatform` 两个只返回 `.value` 的旧包装 | 实际调用方继续用 `readNeteaseSnapshot`、`readPlatformSnapshot`，保留账号、时间与缓存验证 |
   | `data/model/Models.kt` | `LyricDocument.progressAt`，旧的逐行线性进度算法 | 歌词文档、`indexAt`、真实逐字时间格式与播放器歌词实现保留 |
   | `data/remote/RemoteMusicRepository.kt` | 无实例化/签名使用的 `QueuePlaybackResolution` 数据类 | 现用 `PlaybackResolution`、在线队列及各音源解析保留 |
   | `data/remote/catalog/CatalogHttp.kt` | 无调用的 `postForm` 及随之无用的 `FormBody` import | `get`、`getText`、`postJson` 及取消/限流/大小上限保留 |

   这些成员没有 `@Serializable`、Room、Retrofit、`@JavascriptInterface`、Hilt provider、Manifest/XML 注册或 Compose 注解；对应类也没有基于名称调用成员的机制。它们不属于迁移、序列化字段或存量数据结构。删前引用逐行存于 `.codex-work/round14-cleanup/references-before.json`，删后结果存于 `proof-after.json`。

3. **删除 13 个未使用 import。** 除上面方法关联的 import 外，清理以下局部 import；逐个检查该文件除 import 外无同名词法引用，均不是隐式委托/运算符：

   | 文件 | import |
   | --- | --- |
   | `ui/AppRoot.kt` | `NeteaseRecommendationCollection` |
   | `data/sources/NavidromeRepository.kt` | `NavidromeStreamQuality` |
   | `visual/immersive/StageShelfGlassFaces.kt` | `dp` |
   | `ui/motion/ImmersivePageMotion.kt` | `dp` |
   | `ui/motion/RoundedBackMotion.kt` | `dp` |
   | `ui/components/QueuePlaybackVisuals.kt` | `delay` |
   | `ui/theme/SongTextControls.kt` | `dp` |
   | `ui/screens/settings/SettingsScreen.kt` | `LocalGlassDarkInk` |
   | `ui/screens/playlist/PlatformPlaylistScreen.kt` | `dp` |
   | `ui/screens/playlist/NeteasePlaylistScreen.kt` | `dp` |
   | `ui/screens/home/DailyRecommendationScreen.kt` | `withContext` |
   | `ui/components/chrome/SongChromeControlFusion.kt` | `dp` |
   | `ui/components/chrome/AccountButtonHalo.kt` | `delay` |

   `getValue`、`setValue` 等 Kotlin 委托运算符 import 保留。两个根页面相关文件只删上述 import；未以清理名义改变切页逻辑。删减子任务涉及的 20 个文件，物理行删除 972、新增 7，净减 **965 行、2 个文件**。其中 7 行新增是保留声明的简化写法，不是新功能；这个数不混入本轮热路径修改与新证据文件。

4. **没有删除资源、字体、图片、assets 或直接依赖。** 扫描全部 `res` 图片/矢量及具名 values 资源：静态使用均存在；XML 中的主题 item 由 Android 框架读取，不能把 item 名不出现在 Kotlin 中当作无引用。没有字体目录可删。`kugou_music_logo.png` 虽大，仍是实际音源图标；`daily_cd/model.glb`、Emily 的 JS/vendor 与歌词脚本仍经 WebView 加载。launcher/adaptive-icon 的多密度与 API 26 兜底不可据“设备暂未选中”删掉。

   全仓 app 源码与 tools 未发现 `Class.forName`、`loadClass`、`getDeclaredMethod`、`getMethod`、`getDeclaredField` 或 `getIdentifier` 自建查找；这不代表依赖库不存在反射。显式审查并保留以下隐式入口：Manifest Activity/Service/Provider；Hilt/Room/Retrofit/kotlinx.serialization 注解；`MusicPluginRuntime`、`QishuiPassportWebRuntime`、`DailyCdSceneView`、`EmilySceneView` 的 JS 桥；WebView host 的动态 asset 路径；Compose/Hilt 实际入口。ProGuard 的序列化、JS、Room、OpenCC 与玻璃库规则均保留。

   app 直接依赖声明维持 **44 → 44**：36 个 `implementation`（含 Compose BOM）、1 个 `debugImplementation`、2 个 `ksp`、1 个 `testImplementation`、1 个 `testRuntimeOnly`、3 个 `androidTestImplementation`。另有按显式诊断开关启用的 `benchmarkImplementation` tracing 1 条，仍为 1 条。这是源码声明数，不是解析后的传递依赖数；本轮没有移除任何直接或传递依赖。`gradle/libs.versions.toml` 的 44 个 library alias 也未变。

   保留依据包括：Coil 3 的 compose/network/cache-control 在封面加载中实际使用；Coil 2 只供 Android 真实旧缓存写入 oracle，不能当作重复运行时删除；WebKit 用于 Emily 二进制 PCM 消息；ZXing 用于二维码；OpenCC 用于繁简匹配且通过 classpath 表加载；Palette 用于封面颜色；Kyant Backdrop/Shapes 用于玻璃；navigationevent 用于返回手势；profileinstaller 有运行时安装入口与 baseline profile，不能因没有 Kotlin import 删除；其余 AndroidX、Hilt/KSP、Room、Media3、OkHttp/Retrofit、serialization、DataStore、coroutines 和测试依赖都有实际 API/生成/测试用途。

5. **为什么没有删到一半。** 其余大文件属于仍可到达的搜索、账号、播放、藏馆、歌词、玻璃和沉浸功能；`ExperimentalMusicProviders` 实际承载 QQ/酷狗/汽水搜索与解析，文件名中的 Experimental 不是死代码证据。Spotify 的主仓库仍被搜索、播放、喜欢、歌单和退出登录使用；旧数据迁移、备份、缓存导入承担升级兼容；保留所有许可证、测试、文档、历史和 `.codex-work` 证据。没有找到能证明可安全删除的第二大块，不以删这些内容凑 50%。未合并任何行为可能不同的重复实现。

验证状态以 [README.md](README.md) 的最终结果为准。此审计自身确认：删后被删除符号无残余引用、真实抽屉调用均保留、`git diff --check` 通过；静态检查不等于真机功能通过。源码中的 Hilt 构造依赖变化需要正常 Android/KSP 编译核对；沙箱是否完成标准 Gradle 与缓存依赖下编译须分别记录，不能把它们等同。APK 大小与真机切页耗时不在此静态审计中推断。

# 第十四轮工作区结果

从 `b19c1e0` 继续，保留第十三轮全部改动。没有 reset、checkout 覆盖、提交、push、tag 或 Release；没有在沙箱运行 assemble / bundle。源配置保持 `com.songguomusic.app` / **1.2.0 (29)**，签名配置逐字节不变。

**未达到删一半；app 口径实际净减 963 行（0.584157%）。修复了静态调用链中确认仍在 Main 执行的日历/月份投影；没有真机数据证明切页已经顺滑。** 删除死代码可能减少包内容与加载负担，但本轮未测出包体/启动收益，删除比例更不能保证过渡流畅；切页主要取决于当时 Main、布局绘制、GPU、内存和 GC 的工作量。

## 1. 删了什么，以及无人引用证据

完整逐组清单见 [cleanup-audit.md](cleanup-audit.md)，删前逐行引用与删后搜索见 `.codex-work/round14-cleanup/references-before.json`、`proof-after.json`。

| 删除组 | 内容及范围 | 无入口/等价依据 |
| --- | --- | --- |
| 旧插件页及独占代码 | `PluginManagementSection.kt` 629 行、`PluginCatalog.kt` 79 行；VM 384 → 168 行，合计净减 924 行 | 基底全部 app source set、XML、Manifest、导航、JS、tools 只有旧页声明；目录 helper 仅被旧页及旧 VM 浏览方法使用。不是 `@Preview`、反射、序列化或 JS 入口。保留真实抽屉、插件运行时和登录/退出/取消流程。 |
| 5 个死成员及关联 import | 目录旧 `readNetease/readPlatform` 包装、`LyricDocument.progressAt`、`QueuePlaybackResolution`、`CatalogHttp.postForm` 及 `FormBody` import，净减 28 行 | 基底只有声明；不是框架注解/持久化字段/桥接方法。实际调用继续使用 Snapshot 读取、现有歌词、PlaybackResolution、GET/JSON 请求；删后这些符号零残余引用。 |
| 13 个 unused import | Navidrome、chrome、motion、设置等局部 import，净减 13 行 | 所属文件除 import 外无使用；委托运算符 getValue/setValue 保留。未改这些页面的行为。 |
| 两份重复缓存算法 | 封面日历/曲线 private cache 合并为 `ArchiveCalendarCache<T>` | 原算法的复制、窗口裁剪、逐日清旧、已读空日、重复日期最后值覆盖完全相同；所有调用点迁移，普通内存模型无隐式入口。新测试覆盖等价规则和执行线程，详见 [hotpath-audit.md](hotpath-audit.md)。 |

纯清理子任务净减 965 行、删除 2 个文件；热路径修复及共享实现合计净增 2 行，故 app 最终净减 **963 行、1 个文件**。没有删文档、测试、许可证、历史、`.codex-work` 证据凑比例。

## 2. 没删什么，卡在哪里

没有安全依据继续删到 50%。剩余大块是实际可达的账号、搜索、播放、歌词、藏馆、玻璃与沉浸功能；Spotify 仍有真实调用；迁移、备份和旧缓存导入涉及升级兼容，不能仅按调用次数删除。

资源/图片/字体/资产删除为 **0**。资源扫描及动态入口检查确认：酷狗大图仍用作音源图标；launcher 多密度/adaptive-icon 有 Manifest 与本地头像入口；`daily_cd/model.glb`、Emily JS/vendor/歌词、汽水与插件 assets 有 WebView host、动态路径和 JS 桥。没有字体目录可删。库的反射、Hilt/Room/serialization 生成、Manifest 运行时入口均纳入检查；不确定的不删。

依赖删除为 **0**。WebKit 的 PCM 桥、OpenCC 的资源/反射、profileinstaller 的运行时入口、Coil 3 封面链、Coil 2 的设备旧缓存 oracle 等都有用途。没有把 Coil 2 当成可删除的重复生产图片库；没有删媒体/网络/DI/数据库等有传递或运行时用途的库。

## 3. 修好什么：具体热路径

定位依据是第十三轮文档、现有真实调用链和 dispatcher 检查，**不是设备 CPU trace**。具体证据与四页网络/封面/列表/毛玻璃核对见 [hotpath-audit.md](hotpath-audit.md)。

1. `HomeArchiveCoverCalendar` 与 `ArchiveListeningCurve` 的 `LaunchedEffect → cache.merge` 原来同步复制全 map/set、逐日覆盖并遍历 payload；现于 **Default** 构造新快照，返回 Main 后一次发布，期间显示旧完成缓存。
2. `HomeListeningMonthCache.refresh` 原在 IO 查询返回后于 Main `groupBy`，并构造/flatten 月度列表；这两步移到 **Default**。Main 只维护至多 12 个月的有界索引，投影完成后才提交缓存，取消不留下“已加载但未发布”的状态。
3. 两个日历 effect 保留筛选/数据 key，补齐 firstWeek/today；新请求取消旧任务，withContext 返回时的取消检查阻止过期结果覆盖当前窗口。后台只读冻结输入，不访问 Compose 可变状态。

继续保留第十三轮账号/epoch 检查、本地缓存先显、主页/音乐库归位两帧后后台同步、Coil fetch=IO/decode=Default、毛玻璃背景/滤镜缓存。根切页默认仍是 **220ms** 短横向动画，按原系统/应用动画缩放；该数不是点击完成时间。

## 4. 没修好什么

没有证明用户真机的切页卡顿已消失，没有证明首次组合、Main 布局/绘制、GC、纹理上传或 GPU 滤镜符合帧预算。没有证据支持重构导航或更改玻璃视觉配方；Compose 组合/布局/绘制与 WebView API 仍须遵守 Main 线程要求。

没有在 tab callback 增加网络、封面解码、整批列表计算或 CPU bitmap 模糊。现有几何变化仍可能更新背景录制/滤镜绘制命令；**“切页毛玻璃零重算”未证明**，不能声称全部热路径要求已由设备验收。有限后台 CPU 计算取消后可能运行到返回点，但已取消结果不会发布。

## 5. 实际测到什么

### 统计口径与数字

可重跑 [inventory.py](inventory.py)：从 `git ls-tree b19c1e0` 读取删前内容，以 `git ls-files` 对应工作树现存文件统计删后，新增未跟踪文件另报并给拟提交合计。**不写索引，不假装新文件已经 tracked。** 同一过滤规则前后复用：排除 `.git`、build、`.gradle`、`.kotlin`、`.codex-work` 等生成/缓存；UTF-8 无 NUL 文本按 splitlines 统计物理行，包含空行/注释，二进制计文件与字节、不计代码行。

(a) app 口径为 main + benchmark 源码/资源/assets（许可证保留）+ app/root 构建配置 + Gradle wrapper；不含测试与 Room schema，后两者包含于 (b) 全仓口径。附报 Kotlin 与测试，避免混淆文档/许可行和应用代码。最终机器数据位于 `.codex-work/round14-validation/inventory-final.json`。

| 统一口径 | 删前行数 / 文件数 | 删后行数 / 文件数 | 净减少比例 |
| --- | --- | --- | --- |
| (a) app 源码 + 资源 + 构建配置（含新增实现） | 164,853 / 569 | 163,890 / 568 | 行 0.584157%；文件 0.175747% |
| 附：main Kotlin（含新增实现） | 141,027 / 414 | 140,064 / 413 | 行 0.682848%；文件 0.241546% |
| (b) 基底 tracked 路径在工作树中仍存在的内容 | 175,948 / 654 | 174,949 / 652 | 行 0.567781%；文件 0.305810% |
| (b) 全仓拟提交合计（含新测试/证据文档/脚本） | 175,948 / 654 | 175,766 / 662 | 行减少 0.103440%；文件增加 8 |
| 附：JVM/Android 测试与测试资源 | 3,313 / 43 | 3,433 / 44 | 没有删除，新增 120 行 / 1 文件 |

原索引仍列出 654 个 tracked 路径，其中 2 个在工作树删除；上表明确列现存内容和新增拟纳入内容两种状态。文档和测试增加也计入全仓拟提交合计；不以忽略这些新增内容美化删除比例。app 二进制文件维持 50 个。

依赖声明 **44 → 44**（implementation 36，debug 1，KSP 2，JVM test 2，Android test 3），另显式诊断开关的 benchmark tracing **1 → 1**；含条件项共 **45 → 45**。version catalog library alias **44 → 44**，build plugin alias **6 → 6**。这是直接声明口径；**解析后的传递依赖总数未测得**，没有把缓存 jar 数当作依赖图。

### 测试和编译

最终离线 JUnit **131 项：通过 129，产品断言失败 0，受环境限制 2；ignore 0、assumption skip 0**。相比第十三轮新增 5 项线程/窗口等价/缓存先显/取消/筛选回归，均通过。受限项仍为 `NavidromeProtocolTest.httpErrorIsReportedEvenIfBodySaysOk` 与 `protocolPerformsRealGetWithFreshSalt`，关键原因：`java.net.SocketException: Operation not permitted → ServerSocket.bind`，堆栈保留在 `tests.log`，未计为通过。

Android compile 级替代检查通过：**413 个当前主 Kotlin + 6 个缓存 Room 生成 Kotlin + 38 个 JVM 测试源码**全量 Kotlin/Compose 编译退出 0；**5 个 Android 测试源码**编译退出 0。没有把旧 app Kotlin class 放进这次编译/测试 classpath，最终源码摘要与工作树一致。**这不是标准 Gradle/AGP/KSP 构建**：使用已解析依赖、缓存生成 Java/R/Room 源码，未重跑 KSP；插件 VM 注入精简后的实际生成 factory 仍须外部正常构建确认。

尝试的标准命令为 `./gradlew compileDebugKotlin testDebugUnitTest compileDebugAndroidTestKotlin --offline --console=plain -g .codex-work/cache/gradle-user`，启动前失败：`FileLockContentionHandler → Could not determine a usable wildcard IP for this machine`。没有将它写成 compileDebugKotlin/标准 Gradle 通过。

提升权限读取离线 debugRuntimeClasspath 也未执行：自动审批服务返回 **404，`codex-auto-review` 模型不可用**，属于审批服务错误，不是风险判定。因此解析依赖总数及标准 Gradle 验收仍待外部终端；未绕过审批执行该命令。

`git diff --check` 通过；39 个 Manifest/资源 XML 语法检查通过；源配置、动画、adaptive/fallback、玻璃核心、崩溃安装与帧诊断关键文件摘要核对通过。Python 脚本语法通过。完整结果见 [validation.json](validation.json)。

### 必保功能逐条核对

详细入口/路径/测试及已知限制见 [feature-audit.md](feature-audit.md)；独立差异审查见 [diff-review.md](diff-review.md)。以下“保留”表示代码与引用核对通过，不替代真机功能验收。

| 功能 | 本轮核对方式与结论 |
| --- | --- |
| Navidrome | 协议/服务器/目录/推荐入口保留；选择、推荐、目录身份测试通过，两个真实 HTTP 测试受环境限制。 |
| 网易云 | 搜索/账号/歌单/播放/推荐/雷达入口与路由保留；缓存/推荐路由测试通过，在线账号未测。 |
| QQ | 平台账号/目录/搜索/播放入口保留；QQ 歌单播放标识测试通过，在线账号未测。 |
| 酷狗 | 搜索/账号/Cookie/目录/歌词/评论/播放入口保留；Cookie 与路由测试通过，在线账号未测。 |
| 汽水 | 登录 JS 桥、扫码、会话/红心/歌单/搜索保留；原本就限制站内明文播放与首页推荐，不冒充本轮已修复；真实登录未测。 |
| 本地音源 | 权限/MediaStore/缓存/队列入口保留；音频模型与库投影测试通过，设备扫描/播放未测。 |
| 主页每日推荐 | HomeScreen/路由/各已支持音源仓库入口保留；推荐路由/规则测试通过，在线内容未测。 |
| 主页私人雷达 | 卡片/网易云雷达/Navidrome 真实服务器歌单入口保留；雷达去重和路由测试通过。 |
| 音乐库 | 根页/Mine/本地库及歌单入口保留；后台投影、排序、账号隔离测试通过。 |
| 藏馆 | 根页/日历/曲线/记录/记忆/收藏/回听入口保留；记录 reducer 与新缓存测试通过，设备交互未测。 |
| 设置个性化玻璃 | LIGHT_REFRACTION 设置持久化及第十三轮深色半透明滑块保留；玻璃参数测试通过，设备像素未测。 |
| 设置毛玻璃 | BASIC 设置持久化、材质与缓存入口保留；采样几何/尺寸测试通过，GPU/视觉未测。 |
| 抽屉 adaptive-icon 兜底 | allowAdaptiveIcon / Android Drawable / GenericMusicSourceIcon 链逐字节保留；回归测试通过，设备用例仅编译。 |
| 崩溃抓取 | App 安装 handler、报告存储/provider/分享入口保留；handler/store/formatter 测试通过。 |
| 帧率显示开关 | 持久化、Activity 启停、overlay 入口保留；帧预算测试通过，预算不是实测帧耗时。 |

## 6. 没测到什么

没有运行真机用例、在线账号/媒体功能验收、玻璃像素对比或完整抽屉序列；现有 SDK adb 在沙箱不能建立可用监听/设备通道，见 `device-access-sdk.log`。没有运行 APK 构建、安装或签名操作。设备入口 `tools/verify-round13-device.sh` 与 `Round9DevicePropertiesTest.round13MeasureRealRootTabTransitions` 保留，供外部准备好的真机采样。

| 切页场景 | 点击到画面完全定下来 | 平均帧耗时 | 最大帧耗时 |
| --- | --- | --- | --- |
| 主页 | 未测得 | 未测得 | 未测得 |
| 音乐库 | 未测得 | 未测得 | 未测得 |
| 藏馆 | 未测得 | 未测得 | 未测得 |
| 设置 | 未测得 | 未测得 | 未测得 |

220ms 是配置时长；现有采样的 Pager 精确归位包含 accessibility/轮询延迟，也不等于封面、数据、GPU 已完全稳定。完全稳定仍需视频逐帧/Perfetto；不以 60Hz 或“满帧”替代测量。

## 7. 本地提交号与外部交接

**待外部终端编 APK 核对后本地提交。** 当前 HEAD 仍为 `b19c1e0`，改动与新增文件都留在工作区，没有 stage 或 commit。

建议本地提交信息：`第十四轮：清理无入口插件旧页与死成员，后台合并日历缓存`

仅外部 构建主机 正常终端完成标准编译/测试与 Debug APK，核对后再本地提交：

```sh
./gradlew compileDebugKotlin testDebugUnitTest compileDebugAndroidTestKotlin --offline
./gradlew assembleDebug
python3 docs/round14/verify-apk.py
```

`verify-apk.py` 只读取产物，记录大小/SHA256/包名版本/Debug 标识与签名有效性至 `.codex-work/round14-apk-verification.json`，不构建、不安装、不提交。证书延续性须与此前可信 APK/指纹对照后补填；签名配置未变不代替产物证书核验。补测后更新第 8 条与 validation 的占位。

证据只新增于 `docs/round14/`、`.codex-work/round14-validation/`、`.codex-work/round14-cleanup/`；离线编译输出在 `/tmp/moli-r14-check/`。前者分别是报告/可复跑统计、编译与测试日志/摘要/基线、删除引用证据；没有把临时 class/APK/调试输出加入产品源码或待提交文件，没有删改既往证据。

## 8. APK 大小与 SHA256

| 项目 | 第十三轮现有 Debug APK（删前） | 第十四轮 Debug APK（删后） |
| --- | --- | --- |
| 路径 | `/data/workspace/Moli-Music/app/build/outputs/apk/debug/app-debug.apk` | 待外部终端 assembleDebug 后补测（同输出路径） |
| 实测字节 / MiB | **46,872,195 / 44.700809** | **待外部终端补测** |
| stat 修改时间 UTC | **2026-12-11 07:46:48.358100615 +0000** | **待外部终端补测** |
| 本轮基线记录时间 UTC | **2026-12-11 08:30:46.606112 +0000**（stat 初读 08:25:41） | **待外部终端补测** |
| SHA256 | `d985a71a5d989e6c063de38193ec6349bf26d8f3e30a6d5664152a5f47ae5d3f` | **待外部终端补测** |
| 包名/版本 | aapt 实测 `com.songguomusic.app` / `1.2.0 (29)` | **待外部终端补测** |
| APK 大小减少比例 | 基线 | **待外部终端补测；不从源码行数推算** |

基线来自本轮开始前已存在的 APK，stat、摘要、badging、来源说明和外部第十三轮成功构建日志片段保留在 `.codex-work/round14-validation/baseline-apk*`、`round13-build-tail.txt`。mtime 与外部第十三轮成功构建相符；APK 未嵌入源码 commit，不能只靠 APK 完全证明源提交。原 APK 没有被本轮编译替换，不能冒充第十四轮产物。

## 9. 外部 构建主机 终端补测（2026-12-11，Codex 结束后）

本节补齐第 7、8 条的待外部占位；与前文占位冲突时以本节为准。

- 离线编译与测试：`./gradlew compileDebugKotlin testDebugUnitTest compileDebugAndroidTestKotlin --offline` 在 构建主机 终端 BUILD SUCCESSFUL（52s）；测试报告合计 38 个 suite、131 项，failures=0、errors=0、skipped=0。Codex 沙箱里受环境限制的 2 项在终端也通过。
- Debug APK：构建主机 终端直接 `./gradlew assembleDebug` BUILD SUCCESSFUL（30s），未在 Codex 沙箱里编。
- APK 路径：`app/build/outputs/apk/debug/app-debug.apk`；大小 46,872,245 字节。删前基线 46,872,195 字节，删后反而多 50 字节（约 +0.000107%），没有变小，如实记录：本轮删除主要是无入口 Kotlin 代码，未删资源/依赖，包体没有减负效果。
- APK SHA256：`602089d4fce4d511ec62fa7e71198e4252b6e3c35dbae9d28a9aebac4e51ba4`。
- 包名/版本：aapt2 实测 `com.songguomusic.app`，versionCode 29，versionName 1.2.0。
- 签名：apksigner verify 通过，v2 签名 true，Android Debug 证书 SHA256 `2612029d65f3b3004982f045a709fca6be740d31fa5e4a799c57ad37780213af`。
- 本地提交：本节写入后由外部终端按建议提交信息做本地提交；提交号在提交后对外汇报，不写回本文件（避免自引用）。未 push、未打 tag、未建 Release。
- 真机帧耗时仍未测得，不声称满帧。

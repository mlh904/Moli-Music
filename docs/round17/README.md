# 第十七轮执行报告（含外层实测后的打包修复）

从 `d8536baf355412614d467d4845fabbdf0788167c` 继续，保留切页/玻璃修正，按外层实际 APK 排查体积。**主要问题是 Zipflinger 增量打包留下的空闲区虚拟记录，非原生库16KB对齐。默认增加无损紧凑打包和高等级DEFLATE，R8仍默认关闭。**

外层已成功完成首版标准Android编译、169项JVM测试、普通及shrink assembleDebug。修改后的Gradle hook尚待外层重编；沙箱没有运行assembleDebug，只对已有APK副本做重压缩、对齐和同钥重签验证。**真机帧数据、玻璃弹闪、实际覆盖安装及动态功能均未测得，不能声称已经不闪或满帧。**

没有reset、push、打tag、建Release。包名 `com.songguomusic.app`、版本 `1.2.0 (29)`、debuggable及Debug证书保持。主仓.git只读、HEAD仍为d8536ba；提交及更新bundle使用独立可写副本。

## 实测大小与SHA256

最后两行是已有包副本的工具集成验证，**不是修改后Gradle重建的最终交付包**。百分比统一相对32,208,066字节基线。

| 包 | 实测字节 | 相对基线 | SHA256 |
| --- | ---: | ---: | --- |
| 第十六轮基线 | 32,208,066 | — | `7ddc882a75447db408e01120caf8a2fae44ecbe95d3988a4fe8eb606caecd266` |
| 外层首版普通Debug | **34,847,680** | **增2,639,614（8.195506%）** | `e021d759ff382756f6a7cce475bb4e5b45309c945bedc4dd347a7ea674df5786` |
| 外层首版shrink Debug | **32,201,168** | 仅减6,898（0.021417%） | `b0c8a01e908613083c0e81152f489d58fc048d05df483d8c62f11309c333d74a` |
| 普通包副本，无损重打包验证 | **29,174,562** | **减3,033,504（9.418461%）** | `6b1a37ebb8bc4fc7007a786f1fb08795d1fdf683778743cb94e9741cadcf0559` |
| shrink包副本，无损重打包验证 | **17,530,914** | **减14,677,152（45.569802%）** | `880f06d757665101dece9422e0a9cdbc6bf0fecc684975963b559a3e32c33493` |

普通包hash实际读取 `/tmp/moli-round17-normal.apk`，没有抄用户指出无效的hash。两个输入原包未改写。副本实测证明方案可以明显减少同一批内容的体积；**修改后默认/实验Gradle产物的大小、降幅、SHA256、耗时和覆盖安装仍待外层实测**。新鲜打包的条目顺序、对齐、签名块可能使最终数字不同。

半包目标16,104,033字节；包括shrink副本仍未达到，差1,426,881字节，没有删功能凑数。Debug证书SHA256为 `2612029d65f3b3004982f045a709fca6be740d31fa5e4a799c57ad37780213af`，原包和两副本均通过当前单signer、v2-only Debug签名验证。

## 填充来源和默认修复

每个物理字节均已对账，未知区域为零。APK大小减compress_size总和还包含headers、文件名、签名块和中央目录，不能全叫对齐填充。

| 字节组成 | 外层普通包 | 外层shrink包 |
| --- | ---: | ---: |
| 有效条目压缩内容 | 32,028,447 | 18,926,514 |
| **条目间虚拟记录空洞** | **2,679,415** | **13,147,381** |
| live local headers/名称/extra | 96,008 | 90,375 |
| APK签名块 | 4,096 | 4,096 |
| 中央目录 | 39,692 | 32,780 |
| EOCD | 22 | 22 |
| 总结构开销 | 2,819,233 | 13,274,654 |

空洞分别由44/210个无名、零payload、extra全零、无中央目录引用的local records组成，模板和分段与Zipflinger9.3.2的fillVirtualEntry/fillFreeLocation字节码吻合。357个共同条目的压缩内容和原偏移完全相同；shrink只替换3个DEX及资源表并删81个条目，旧位置间free store未compact，抵消裁剪收益。最终两包不能反推出全部历史构建操作序列。

8个so的16KB对齐extra两包均仅63,155字节，其他stored对齐为233/216字节，两包原本就通过zipalign -c -P 16 4。不能靠去掉必要对齐修复13MB空洞。

minSdk26下AGP默认JNI stored、DEX compressed；Debug DEX压缩流与DEFLATE level1逐字节一致，普通DEX同内容level9可少2,859,290字节。noCompress只决定压不压缩；shrinkResources改变上游输入，不自动compact最终ZIP。**extractNativeLibs、useEmbeddedDex、JNI/DEX legacy packaging、noCompress和16KB要求均未改**，没有反射解锁AGP内部debugBuild。

默认 `song.compactDebugApk=true`，packageDebug.doLast调用 [compact_debug_apk.py](../../tools/compact_debug_apk.py)：

1. 验原包身份/证书/签名策略，记录所有业务条目的名称、解压SHA256和compression method。
2. 全新紧凑写ZIP，原DEFLATED条目用level9；**原STORED仍STORED**，保留native mmap、资源及openFd语义，只重新生成签名元数据。
3. SDK zipalign -P 16 4重建对齐，再用Gradle同一Debug signingConfig重签；密码经环境传递，不写入命令行或报告。
4. 验证全部内容/方法、包名版本/debuggable、证书签名和对齐，且体积确实减少后才atomic replace；失败使任务失败、原AGP包不被覆盖。

packageDebug的outputs.upToDateWhen(false)强制该任务非增量/CLEAN，隔离重写输出和旧位置/签名缓存；Kotlin、资源、R8仍可增量。不能在已算好delta的doFirst仅删APK。此链路经本地Gradle/AGP字节码核对；最新hook提取后的公开API静态Kotlin编译通过，完整DSL/任务执行待外层。代价是每次Debug打包重压缩/对齐/签名，构建端需Python3和SDK工具，耗时待外层记录。

工具限当前单signer、v2-only、无source stamp的Debug包，拒绝v4 .idsig，不碰Release/benchmark。hook使用既有outputs/apk/debug/app-debug.apk路径；未来改输出名、splits或签名策略需同步调整。诊断可用 `-Psong.compactDebugApk=false`，该原始包不算默认交付验收通过。

副本验证：普通442/442、实验361/361业务条目内容/方法一致、身份/签名/对齐通过，条目间空洞0；错误证书被拒绝且原包SHA不变、临时目录清理通过。证据：[packaging-check.json](packaging-check.json)、[apk-layout.json](apk-layout.json)、[packaging-internals.md](packaging-internals.md)，复现：[apk-layout.py](apk-layout.py)。

## R8风险与最小风险方案

**默认minify/shrinkResources继续关闭**，保留 `-Psong.debugShrink=true` 候选开关。此前沙箱启动失败已被外层完整成功构建补齐，不能再说只做过小探针。外层日志提示debuggable构建关闭通常的代码优化和混淆，本次主要是裁剪，不能外推Release混淆通过。

真实shrink APK及完整R8输出17/17静态检查通过：

- 四类JS桥24个public方法的原名、签名、JavascriptInterface保留。
- 98个app Serializable、92个serializer的3000个原有方法及98个serializer入口保留。
- 7个Room类/构造、2个Retrofit接口13方法的HTTP/参数注解值和泛型签名保留；完整解码Manifest一致，组件/Startup类存在。
- 111个项目资源名保留；174个共同编译资源、51个assets、4 ABI共8个so、9份OpenCC数据、3份service descriptor逐字节一致。
- 201个关键类/24个桥方法由seeds覆盖，usage未整类删除；未发现已知keep缺口。原proguard未改，也未盲目扩大keep。

输出为mapping.prt分片ZIP（25,335条映射），非mapping.txt；更新验证器兼容两者并按打包报告SHA匹配。DEX定义39,769→25,276类，原始字节71,767,688→35,713,984。详见 [r8-full-audit.md](r8-full-audit.md)、[r8-full-audit.json](r8-full-audit.json)、[audit_r8_apk.py](audit_r8_apk.py)；早期23-class缓存探针仅为历史记录。

**仍不能默认开**：账号登录/播放、WebView桥回调、插件安装、Room旧数据迁移/恢复和设备全清单未验。共享Log.v/d无副作用规则还会影响shrink Debug调试日志。默认无损方案保留全部业务字节，比默认裁剪风险小；实验候选继续由外层和测试人员验收。

14张图标exact lossless WebP改动保留：165,119→107,628字节，减57,491（34.8179%），资源名/尺寸及含透明RGB的全部RGBA一致；收益已包含外层现包，不再用其预测最终APK。详见 [shrink-audit.md](shrink-audit.md)。

## 过渡、玻璃、性能与功能保留

普通点按标准速度行程200ms，每页裁剪、朝接缝方向12dp短位移和前景淡入淡出，遵守系统/应用动画速度和关闭动画。删除运动空Box延迟挂载，点按前准备沿途两次显示帧；准备和运动同属可被新UserInput取消的mutation，结束/取消释放预算。准备时间另计，200ms不是按下到内容稳定实测。

玻璃保留同源/尺寸/padding映射与完成颜色状态、稳定source身份、运动和停稳两帧期间暂停相关更新；底栏独立运动仍用有效实时几何。材质保持opacity，只淡业务前景；原底栏手势/弹簧及上轮主题修复未改。**仍引用live RenderNode，非冻结像素截图；深层玻璃可能受父alpha，冷无快照仍占位，GPU合成耗时未测得。** 详见 [glass-audit.md](glass-audit.md)。

性能改动保留：完成日历快照peek、稳定玻璃对象、列表contentType、首16张封面按52dp实际像素预热，保留stable key/播放索引及停稳数据/图片门控。没有给列表、歌单、雷达、日推、搜索、切页新增固定30/60Hz、跳帧或绘制sleep，仍跟随系统帧时钟，设置小装饰例外未扩大。

官方参考：[Follow best practices](https://developer.android.com/develop/ui/compose/performance/bestpractices)、[Lists and grids](https://developer.android.com/develop/ui/compose/lists)、[Optimize performance for images](https://developer.android.com/develop/ui/compose/graphics/images/optimization)。获取网页因DNS失败，未冒称在线核读；应用以已知主题、本地源码/Coil字节码验证对应。工具参考：[zipalign](https://developer.android.com/tools/zipalign)、[apksigner](https://developer.android.com/tools/apksigner)、[16KB pages](https://developer.android.com/guide/practices/page-sizes)。详见 [performance-audit.md](performance-audit.md)。

以下为源码、受测逻辑和实际APK静态保留核对，不能冒充设备端到端验收。154个数据/播放/诊断/身份/图标关键文件仍与基底字节相同，入口和限制见 [feature-audit.md](feature-audit.md)。

| 必保功能 | 核对 |
| --- | --- |
| Navidrome | 配置、多服务器、目录、搜索、推荐、收藏、播放链保留 |
| 网易云 | 账号、搜索、歌单、喜欢、日推、雷达、播放链保留 |
| QQ | 会话、目录、歌单、收藏、搜索、播放链保留 |
| 酷狗 | 扫码/Cookie、歌单、歌词、评论、搜索、播放链保留 |
| 汽水 | 登录桥、会话、红心、歌单、搜索保留，既有播放/推荐限制仍在 |
| 本地音源 | 权限、扫描、缓存、目录、队列、播放链保留 |
| 每日推荐 | 入口、已支持音源路由、CD、列表、刷新、播放保留 |
| 私人雷达 | 网易云和所选Navidrome真实服务器入口保留 |
| 音乐库 | 歌单、分类、排序、收藏、账号、缓存保留 |
| 藏馆 | 日历、曲线、记录、记忆、收藏、筛选/搜索、回听保留 |
| 个性化玻璃 | 设置、持久化、光学路径、底栏选中体保留 |
| 毛玻璃 | BASIC、背景模糊、必要回退保留 |
| adaptive-icon | launcher、Drawable解码、共享缓存、安全兜底保留 |
| 崩溃抓取 | handler、存储、格式化、Provider、读取/分享保留 |
| 帧率显示 | 设置、持久化、生命周期采集、overlay保留 |
| 底部玻璃按钮 | 原手势、滑块、弹簧、几何、实时玻璃保留 |

## 验证与代码行数

| 检查 | 实际结果 |
| --- | --- |
| 沙箱离线JVM | 169/169，无失败/忽略/assumption skip |
| 外层标准Gradle XML | 46 suite、169测试，0失败/错误/跳过 |
| 外层Android编译/两种assemble | BUILD SUCCESSFUL，补齐首版完整构建证据 |
| 当前业务源码 | 481个Kotlin输入摘要匹配通过编译清单，此续轮未改业务Kotlin |
| 沙箱替代编译 | 424 main、6缓存Room、46 JVM测试、5 Android测试Kotlin通过；设备测试未执行 |
| 资源和工具 | main/res aapt2通过，39 XML解析，Python AST、diff检查通过 |
| 新打包工具 | 两副本完整重打包/重签、逐条目/方法/签名/对齐与错误证书拒绝通过 |
| 新hook | 提取后的Kotlin静态编译通过；沙箱gradlew help仍在wildcard IP启动失败，完整Gradle执行待外层 |
| 真机 | ADB listener受限；安装、动态功能、刷新率/帧时间/掉帧/白闪均未测得 |

保留OkHttp平台探测Log not mocked提示，回退后JVM通过，不称零警告。替代编译复用生成Java/R/Room，不等同完整AGP/KSP。外层成功针对hook修改前；不能把旧测试冒充新hook运行验收。摘要见 [validation.json](validation.json)，日志在.codex-work/round17-validation。

行数对比d8536ba与tracked+新增非忽略文件，UTF-8无NUL以splitlines计物理行，含注释/空行；二进制不计行，排除生成物/缓存/.git。应用范围为main/benchmark、资源/assets许可、应用/根构建配置及wrapper，文档与工具不混入应用删量。复现：[inventory.py](inventory.py)。

| 同口径 | 基底 | 当前 | 净变化 |
| --- | ---: | ---: | ---: |
| 应用源码/资源/构建 | 164,190 | 164,441 | **+251（+0.152872%）** |
| main Kotlin | 140,349 | 140,534 | **+185** |
| 测试及测试资源 | 3,780 | 4,013 | **+233** |

新增打包工具210物理行单列，依赖声明仍43条。**没有删除一半代码**，也没有拿gross删除或文档行数冒充净删量。

## 本地提交及外层接力

主仓.git实测只读，主HEAD保持d8536ba。在.codex-work/round17-local-checkout延续首版提交7f84343effc7e3daf6bd8fe4f907a7bf436864ba，追加本次修复。没有reset或移动主HEAD。

最新提交号：[round17-commit.hash](../../.codex-work/round17-commit.hash)，更新完整增量 [bundle](../../.codex-work/round17-commit.bundle)，相对d8536ba含二进制的完整 [diff](../../.codex-work/round17.patch)，树/父链/摘要验证 [local-commit.json](../../.codex-work/round17-local-commit.json)。bundle包含首版及续轮，完整diff用git apply，不是仅最新一笔format-patch。副本提交不等于主分支已提交。

以下仅外层构建主机终端执行；先保存现有样本/R8输出，应用更新提交后运行：

```bash
./gradlew compileDebugKotlin testDebugUnitTest compileDebugAndroidTestKotlin --offline
round17_build_started=$(date +%s)
./gradlew assembleDebug --offline
python3 docs/round17/verify-apk.py --build-started-at "$round17_build_started"
```

普通命令默认无损紧凑打包、默认不开R8。核对app-debug.apk.packaging.json的内容/方法一致、签名及finalSHA与APK匹配、条目间空洞0；记录真实大小、降幅、SHA、耗时。**再重复一次普通assemble并核对**，确认package走CLEAN且无空洞累积。验证器默认拒绝基线及两个修复前hash，要求本次匹配打包报告。

另做明确标识的shrink候选：

```bash
round17_shrink_started=$(date +%s)
./gradlew assembleDebug --offline -Psong.debugShrink=true
python3 docs/round17/verify-apk.py --build-started-at "$round17_shrink_started" --expect-shrunk
```

保存APK、packaging.json及完整outputs/mapping/debug（含mapping.prt或mapping.txt），验证器按报告SHA匹配。拼写为 **--expect-shrunk**；早先外层写成--expect-shrink造成验证命令exit2，不能记为构建失败。

两种包均需核对身份/Debug证书、4 ABI、关键assets/图标、实际覆盖安装和原数据保留。逐项跑16项功能；shrink另验旧库迁移/恢复及插件/汽水/Emily/Daily CD桥。BASIC/LIGHT_REFRACTION×深浅色×自定义背景下做连续/远页/反向/打断切页、日历交接和底栏拖动，采集逐帧视频、设备实际刷新率、帧时间及超预算比例。**当前全部真机结果仍为未测得，等测试人员真机看。**

## 外层 构建主机 终端实测（2026-12-11）

- compileDebugKotlin、testDebugUnitTest（169 项）、compileDebugAndroidTestKotlin、assembleDebug 均成功。
- 默认交付包（紧凑打包、无 R8）：29,174,562 字节，较基线 32,208,066 减少 3,033,504 字节（9.417%）；重复构建大小一致、条目间未用字节 0。
- R8 候选包（-Psong.debugShrink=true + 紧凑打包）：17,522,722 字节，较基线减少 45.595%；静态核对通过，但未经真机全功能验收，不作为默认交付包。
- 真机帧数据：未测得；不声称已不闪，等测试人员真机看。

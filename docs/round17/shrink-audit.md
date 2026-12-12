# 第十七轮瘦身与 R8 审计

本轮从 `d8536baf355412614d467d4845fabbdf0788167c` 继续，没有 reset、push、tag 或 Release，**没有在沙箱运行 `assembleDebug`**。外层 构建主机 终端已成功完成标准 Gradle 检查、普通 Debug 和显式 shrink Debug 的 `assembleDebug`；本文件区分这两份原始外层包、随后在沙箱对其 `/tmp` 副本完成的重压缩/对齐/同证书重签，以及仍待外层重编验证的最终 Gradle 打包 hook。

当前默认值为 **`song.debugShrink=false`、`song.compactDebugApk=true`**：普通 Debug 保持代码/资源压缩关闭，默认启用保持解压内容的 ZIP 紧凑打包。完整 R8 的 17 项静态审计已通过，但动态功能与设备验收未完成，不能把静态通过写成默认开启 R8 已验证安全。真机帧数据和玻璃弹闪结果均 **未测得**，不声称已经不闪。

## 基线、资源改动与真实 APK 大小

第十六轮砍前基线经只读复核：

| 项目 | 实测结果 |
| --- | --- |
| 第十六轮 APK | 32,208,066 bytes，30.716005 MiB |
| SHA256 | `7ddc882a75447db408e01120caf8a2fae44ecbe95d3988a4fe8eb606caecd266` |
| 包名 / 版本 | `com.songguomusic.app` / `1.2.0 (29)` |
| Debug 证书 SHA256 | `2612029d65f3b3004982f045a709fca6be740d31fa5e4a799c57ad37780213af` |
| DEX 的 ZIP 内占用 | 28,235,891 bytes，占基线物理 APK 87.67% |
| 四 ABI | arm64-v8a、armeabi-v7a、x86、x86_64，均保留 |
| 半包目标 | 16,104,033 bytes |

14 个 `drawable-nodpi/soft_liquid_*.png` 转为同名无损 WebP，源文件 **165,119 → 107,628 bytes，净减 57,491 bytes（这批图标减少 34.8179%）**。资源名、宽高和每个 RGBA 字节均不变，连全透明像素的 RGB 也逐字节一致。图标仍由相同 `R.drawable` 标识访问；没有删除播放、暂停、前后曲、模式、收藏、评论、队列、定时、主页、音乐库图标。没有改 launcher/adaptive-icon、底部按钮滑动算法或玻璃参数。Android 最低 API 26 支持无损 WebP。

首次简易 `WebPEncodeLosslessRGBA` 因透明像素 RGB 被编码器清零，14 张图均未通过全 RGBA 比较，未写入资源；改用 `lossless=1, exact=1, method=6` 后全部通过，再替换。逐图 SHA256、宽高、大小和像素 SHA256 见 [lossless-icons.json](lossless-icons.json)，脚本见 [lossless-icons.py](lossless-icons.py)。图标源文件净减不能直接当作 APK 净减；以下大小均来自真实 APK 文件。

| 产物及验证层级 | 实际 bytes | 相对第十六轮减少 bytes | 相对基线减少 |
| --- | ---: | ---: | ---: |
| 外层原始普通 Debug，紧凑 hook 加入前 | 34,847,680 | -2,639,614（增大） | -8.195506% |
| 外层原始 shrink Debug，紧凑 hook 加入前 | 32,201,168 | 6,898 | 0.021417% |
| 普通包 `/tmp` 副本，工具重压缩/对齐/重签实测 | 29,174,562 | 3,033,504 | 9.418461% |
| shrink 包 `/tmp` 副本，工具重压缩/对齐/重签实测 | 17,530,914 | 14,677,152 | 45.569802% |

对应 SHA256：

| 产物 | SHA256 |
| --- | --- |
| 外层原始普通 `/tmp/moli-round17-normal.apk` | `e021d759ff382756f6a7cce475bb4e5b45309c945bedc4dd347a7ea674df5786` |
| 外层原始 shrink `/tmp/moli-round17-shrink.apk` | `b0c8a01e908613083c0e81152f489d58fc048d05df483d8c62f11309c333d74a` |
| 普通副本重打包实测 | `6b1a37ebb8bc4fc7007a786f1fb08795d1fdf683778743cb94e9741cadcf0559` |
| shrink 副本重打包实测 | `880f06d757665101dece9422e0a9cdbc6bf0fecc684975963b559a3e32c33493` |

**后两行是对已有外层 APK 的副本直接运行工具得到的真实重打包 APK，不是修改后 Gradle hook 的新构建产物。** 它们补齐了工具执行、对齐、重签与内容一致性的实证；最终 `packageDebug` 集成及外层重新构建后的 APK 大小、SHA256、连续两次打包行为仍待验证，不能拿副本报告代替。

即使采用显式 shrink 的副本实测，17,530,914 bytes 仍比半包目标多 **1,426,881 bytes**，没有达到一半。默认普通 Debug 的副本实测减少 9.418461%，也不能宣传成减少约一半。保留四 ABI、音源、推荐、雷达、藏馆、玻璃和歌词舞台功能；没有通过删功能凑目标。

源码实际引用 Navigation、NavigationEvent、WebKit、Palette、ZXing、Coil cache-control 和 Backdrop；ProfileInstaller 由合并 Manifest 的 initializer/receiver 使用。未发现本审计可直接安全删除的大依赖，没有以无显式 import 为由删除框架入口依赖，也没有按源码删行数换算包体。

## 原始 APK 的 free-store 空洞

[apk-layout.py](apk-layout.py) 对两份原始外层包逐字节对账，结果见 [apk-layout.json](apk-layout.json)：未知区域 **0**，没有 data descriptor、ZIP64 或尾随数据。

| ZIP 组成 | 普通 Debug bytes | shrink Debug bytes |
| --- | ---: | ---: |
| live entry 的有效压缩内容 | 32,028,447 | 18,926,514 |
| 总结构开销 | 2,819,233 | 13,274,654 |
| 其中未被中央目录引用的 virtual records | 2,679,415（44 段） | 13,147,381（210 段） |
| live local header 的全部 alignment extra | 63,388 | 63,371 |
| 其中 8 个原生库的 alignment extra | 63,155 | 63,155 |
| APK Signing Block | 4,096 | 4,096 |

全部空洞都可完整解析为无名、零 payload、未被中央目录引用的 local records，字段与本地 zipflinger 9.3.2 的 `LocalFileHeader.fillVirtualEntry()` / `ZipArchive.fillFreeLocation()` 字节码吻合。大洞以约 65 KB 的 virtual record 填充；shrink 最大洞为 **9,146,469 bytes**。357 个共同条目的原始压缩 payload 和物理 offset 完全相同，说明保留 live entry 旧位置的增量 free-store 布局吞掉了大部分收益。

shrink 有效压缩内容实际减少 **13,101,933 bytes**，但 virtual records 增加 **10,467,966 bytes**，最终文件只减少 2,646,512 bytes。必要的原生库 16 KiB 对齐 extra 两包都只有 63,155 bytes，签名块也各只有 4,096 bytes，不能将 13 MB 空洞归因于必要页对齐或签名。两包 8 个 `.so` 均保持 STORED、16 KiB 对齐且内容/offset 相同，`zipalign -c -P 16 4` 均通过。

当前 DEX 压缩流与 zlib level 1 逐字节相同，缓存 AGP 9.3.2 的 `IncrementalPackager.getApkCreator()` 确认 Debug 对应 level 1。布局脚本的内存紧凑/level 6/9 结果仅为模型，不是上表的真实副本重打包值。模型与后续工具输出存在资源条目重压缩等范围差异，不能混用。完整机制、公开配置与非增量任务调用链见 [packaging-internals.md](packaging-internals.md)。

## 默认无损打包 hook 与待验证边界

[tools/compact_debug_apk.py](../../tools/compact_debug_apk.py) 与 `app/build.gradle.kts` 新增默认开启的 `packageDebug` 后处理，独立于默认关闭的 `song.debugShrink`：

1. 读取 AGP 生成的 APK，先验证 `com.songguomusic.app`、`1.2.0 (29)`、debuggable、单一原 Debug 证书、当前 v2-only 签名策略；拒绝不支持的 source stamp 或 v4 `.idsig` 情况。
2. 对全部业务条目记录名字、解压大小、SHA256 和 compression method。紧凑重写 ZIP 去掉 free-store 空洞；仅将原本 DEFLATED 条目改为 level 9，STORED 条目继续 STORED，保持 native mmap/openFd 语义。旧签名元数据由签名流程重新生成。
3. 清除旧 offset 对应的 local extra，再执行 SDK `zipalign -f -P 16 4`，随后 `zipalign -c -P 16 4` 和逐条 offset 检查；`.so` 保留 16 KiB 对齐，其它 STORED 保留 4 字节对齐。
4. 比较全部业务条目的解压 SHA256、名称、大小与 method；使用当前 Debug signingConfig 的同一 keystore/alias 进行 v2 重签。密码通过环境变量传递。重签后再次核对签名、证书连续、身份、条目内容和对齐。
5. 只有全部检查通过且体积确实减小，才在同一目录 atomic replace 原 APK，输出 `.apk.packaging.json`，包含来源/最终大小、SHA256、内容总摘要、签名验证、对齐、shrink 状态及 mapping 摘要。验证失败保留原 AGP APK并让任务失败，不静默交付未压实包。

改变压缩流和物理 offset 会破坏原 v2 签名，因此不能直接改已签包后交付；当前工具是在对齐后用同一 Debug 密钥重新签名并验证。`--probe-dir` 仅输出未签名 `.zip`，不产生 APK；本轮在沙箱还对已有外层 APK 的 `/tmp` 副本实际执行了完整重压缩、对齐和同证书重签，结果如上。**沙箱没有执行 APK assemble，这与对已有包副本重打包是两种不同操作。**

hook 使用公开的 `outputs.upToDateWhen { false }`，只强制 `packageDebug` 非增量执行，使 AGP 选择 **CLEAN** 打包，不信任后处理前的 ZIP offset/签名增量状态；Kotlin、资源处理与 R8 仍各自按正常增量/up-to-date 规则执行。没有全项目 `clean`、reset 或手工删除签名缓存。缓存 Gradle 9.7.1 与 AGP 字节码支持该调用链，hook 提取后的 Kotlin/AGP API 静态类型编译也已通过；沙箱完整 Gradle 动态执行仍在启动的 wildcard IP 错误处受阻。**修改后的真实 hook 是否命中、连续打包是否完整且每次 CLEAN，待外层执行确认。**

## 完整 R8 静态审计与默认关闭决定

`-Psong.debugShrink=true` 同时启用 Debug `isMinifyEnabled`、`isShrinkResources` 和现有 optimize/keep 规则，默认 `false`。Debug 签名、包名、版本和 Release/benchmark 原有配置不变，`app/proguard-rules.pro` 未改；没有为追体积删除 keep，也没有新增整包 keep 假装验收通过。

外层已成功生成真实普通和 shrink APK，完整 R8/resource shrink 已执行成功。结合两包、当前源码和完整 R8 输出的 **17 项静态检查全部通过**，详细范围、复现脚本和证据见 [r8-full-audit.md](r8-full-audit.md)、[r8-full-audit.json](r8-full-audit.json)、[audit_r8_apk.py](audit_r8_apk.py)。该证据取代早期“只能运行缓存小样本、完整 R8 未执行”的限制。

| 入口 / 内容 | 真实完整产物的静态结果 | 动态边界 |
| --- | --- | --- |
| 四类 WebView 桥 | 24 个真实 DEX 方法的 public、名称、签名及 `@JavascriptInterface` 全部保留，含汽水匿名 `$bridge$1` | Chromium/登录回调未测得 |
| Kotlin 序列化 / 插件模型 | 98 个 app `@Serializable` 类、92 个 app serializer、相关方法与 `serializer()` 入口保留 | 实际安装、启用、搜索、播放、更新后缓存读取未测得 |
| Room | 数据库、生成实现和相关 DAO 共 7 类及构造方法存在 | 打开、迁移、DAO、原用户数据未测得 |
| Retrofit | 两个 API 共 13 个方法的名称、签名、HTTP/参数注解值和 generic Signature 一致；consumer 规则已合并 | Navidrome/远程 API 调用未测得 |
| Manifest / Hilt / Startup | Manifest 解码 XML 完全一致、全部组件及 AppComponentFactory 存在，4 个 initializer 存在 | 启动、独立登录进程、后台播放未测得 |
| 项目资源 | 111 个当前项目资源名均保留且 reachable；共有 174 个编译资源文件逐字节一致 | 图标降级、主题、玻璃实际显示未测得 |
| 动态 assets / native / OpenCC / services | 全部 51 个 assets、四 ABI 的 8 个 `.so`、9 个 OpenCC 数据文件、3 个 service descriptor 均逐字节相同 | WebView、字典加载及设备功能未测得 |
| OpenCC / 玻璃库与 keep 输出 | OpenCC/heaven/Backdrop/shapes 相关类均保留；201 个关键类及 24 个桥方法被 seeds 覆盖，usage 未整类删除这些关键类 | shader、玻璃效果与触摸流畅度未测得 |

完整输出位于 `app/build/outputs/mapping/debug/`，包括 `configuration.txt`、`seeds.txt`、`usage.txt`、`resources.txt`；此次 AGP/R8 生成 **`mapping.prt` 分片 ZIP，17,440,969 bytes，解析出 25,335 条类映射**，没有 `mapping.txt`。这不是缺 mapping；各文件 SHA256 见完整审计 JSON。更新后的 `verify-apk.py` 同时支持 `mapping.txt` 与 AGP 9 的 `mapping.prt`，并校验其与本次打包报告记录的 SHA256 一致；不再因只认旧文件名而拒绝有效产物。

现有共享规则的 `-assumenosideeffects android.util.Log.v/d` 也适用于 shrink Debug，注释写“release”不会隔离构建类型；不能假定候选包的 verbose/debug 日志与普通 Debug 一致。源码未发现显式按名称装载类/资源等入口，但依赖动态行为仍须运行验证，不能用检索结果证明全应用没有反射风险。

早期沙箱曾尝试不生成 APK 的 R8/resource shrink Gradle 命令，在启动即报 `FileLockContentionHandler → Could not determine a usable wildcard IP for this machine`，见 [r8-gradle-check.txt](r8-gradle-check.txt)；这是历史沙箱执行限制，不代表后来外层构建失败。其后缓存 AGP 的 R8 9.3.16 受限 classfile 探针通过：23 个缓存 class、四类桥 24 方法及真实 serializer JSON 往返，见 [r8-probe-result.json](r8-probe-result.json)、[r8-keep-probe.py](r8-keep-probe.py)、[ShrunkPluginProbe.java](ShrunkPluginProbe.java)。探针使用第十六轮缓存 class，不替代本轮完整静态审计或设备运行。

**保持默认关闭 R8 的当前原因是设备动态功能尚未逐项验收，不再是完整 R8 没运行。** 17 项静态检查没有发现需追加 keep 的已知入口缺口；候选包仍须验证登录、播放、迁移、插件、WebView 桥等实际行为。默认 ZIP 紧凑打包保持业务条目解压字节和 method；它与默认启用代码优化的风险不同，分别记录验收状态。

## 已完成验证与外层接续

本审计范围已完成：

1. 无损图标脚本核对 `d8536ba` 原 PNG，14/14 与工作树 WebP 的全部 RGBA 相同且更小；SDK `aapt2 compile --dir app/src/main/res` 退出 0，包含 14 个 WebP flat，没有 link 为 APK。
2. 受限 R8 keep/序列化探针、外层真实完整 R8/resource shrink 构建及 17 项产物静态审计通过。
3. 两份原始外层包的 ZIP 布局逐字节对账、Debug v2 签名/证书连续、包名版本、debuggable、四 ABI 和 `zipalign -P 16` 检查通过。
4. 对已有外层包的 `/tmp` 副本执行完整无损重压缩、对齐、同证书重签与内容/method/身份/签名验证，得到上表真实大小与 SHA256；没有运行沙箱 assemble。
5. 默认 hook 的静态 API 类型编译通过。新验证器拒绝第十六轮旧 hash及两份修复前外层原包，要求新构建时间、匹配的 `.apk.packaging.json`、零条目间空洞、内容摘要及对齐。新 hook 的外层完整构建和再次打包仍待验证。

全轮离线 JVM、Android Kotlin/Java 编译与功能清单由 [README.md](README.md) 统一报告；本文件不重复推定测试数量或把静态检查标为真机通过。

外层 构建主机 终端保存当前调查产物后，普通默认包按新 hook 重编：

```bash
round17_build_started=$(date +%s)
./gradlew assembleDebug --offline
python3 docs/round17/verify-apk.py --build-started-at "$round17_build_started"
```

若另构建显式 shrink 候选，仍使用相同 Debug 签名：

```bash
round17_build_started=$(date +%s)
./gradlew assembleDebug --offline -Psong.debugShrink=true
python3 docs/round17/verify-apk.py --build-started-at "$round17_build_started" --expect-shrunk
```

新验证器只核验，不构建、签名、安装或发布。需保存本次 APK、`.apk.packaging.json`、验证 JSON 与对应 `mapping.txt`/`mapping.prt`；候选包应加 `--expect-shrunk`，确认 mapping 与打包报告一致。再次执行同一外层构建，核对 `packageDebug` 强制 CLEAN、所有业务条目完整且签名/对齐仍通过，记录真实耗时；不能只凭首次副本重打包结果宣称集成验收完成。

设备仍需逐项验证 Navidrome、网易云、QQ、酷狗、汽水已有能力、本地、每日推荐、私人雷达、音乐库、藏馆、个性化玻璃/毛玻璃、adaptive-icon 抽屉兜底、插件/汽水登录及 WebView 桥、数据库升级与恢复、队列/后台通知、崩溃抓取和帧率开关。**真机帧耗时、掉帧、实际刷新率、覆盖安装以及玻璃弹闪结果均未测得；本审计不声称已经不闪。**

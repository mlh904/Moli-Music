# 第十七轮完整 R8 / shrink APK 静态审计

外层已成功构建普通与 shrink Debug APK。本次对真实 APK、完整 R8 输出和现有源码执行 **17 项静态检查，全部通过**，没有发现需要追加 keep 的已知入口缺口。最小风险方案仍为 `song.debugShrink=false` 默认关闭，保留 `-Psong.debugShrink=true` 显式候选包。构建和保留证据已补齐；登录、播放、数据库迁移、WebView 回调等真机动态行为仍未测得，不能据此宣称默认开启已验证安全或“已不闪”。

本审计没有修改 `app/build.gradle.kts`、`app/proguard-rules.pro`、业务源码或资源；没有 assemble、签名、安装、启动 APK。本轮其他分工的构建边界和真机状态以 [README.md](README.md) 为准。

## 输入与复现

| 输入 | 字节 | SHA256 |
|---|---:|---|
| `/tmp/moli-round17-normal.apk` | 34,847,680 | `e021d759ff382756f6a7cce475bb4e5b45309c945bedc4dd347a7ea674df5786` |
| `/tmp/moli-round17-shrink.apk` | 32,201,168 | `b0c8a01e908613083c0e81152f489d58fc048d05df483d8c62f11309c333d74a` |

完整输出位于 `app/build/outputs/mapping/debug/`：`configuration.txt` 98,726 B、`seeds.txt` 1,100,012 B、`usage.txt` 4,463,427 B、`resources.txt` 56,005 B、`mapping.prt` 17,440,969 B。此次 AGP/R8 输出的是 **mapping.prt 分片 ZIP**，没有 `mapping.txt`；脚本读取其中 25,335 条类映射，跳过二进制 `METADATA`。各文件 SHA256 已写入 [r8-full-audit.json](r8-full-audit.json)。这次完整产物核验取代此前仅缓存 R8 小样本可运行的有限证据。

在仓库根目录运行：

```bash
python3 docs/round17/audit_r8_apk.py \
  --normal /tmp/moli-round17-normal.apk \
  --shrink /tmp/moli-round17-shrink.apk \
  --mapping-dir app/build/outputs/mapping/debug \
  --sdk /data/workspace/android-sdk \
  --output docs/round17/r8-full-audit.json
```

[audit_r8_apk.py](audit_r8_apk.py) 为只读审计脚本，只写指定 JSON；它解析 DEX 的 class definitions、declared methods、access flags、方法及参数注解，调用 SDK 的 `apkanalyzer manifest print` 与 `aapt2 dump resources`。桥检查使用真实方法表及注解，不以字符串存在代替方法保留；Retrofit 检查还解码 HTTP/参数注解值及 generic Signature。

## 保留结果

| 核验对象 | 结果与范围 |
|---|---|
| WebView 桥 | 4 类、24 个方法全部保留 public、原方法名、DEX 签名及 `@JavascriptInterface` |
| Kotlin 序列化 | 普通包中的 98 个 app `@Serializable` 类、92 个 app `$$serializer`、两组原有的 3,000 个方法及 app `serializer()` 入口全部保留 |
| Room | `AppDatabase`、`AppDatabase_Impl`、3 个基础 DAO 实现、`ListeningRecordDao_Impl`、`MusicArchiveDao_Impl` 共 7 类和构造方法均存在 |
| Retrofit | `LrclibApi` 与 `MusicSourceApi` 共 13 个方法的名称、DEX 签名、HTTP 注解、参数注解类型/值/位置及 generic Signature 值一致 |
| Manifest | 完整解码 XML 逐字符相同，含包名 `com.songguomusic.app`、版本 `1.2.0 (29)`、`debuggable=true`、权限/intent filters/组件/资源 ID/Startup metadata；全部组件及 `AppComponentFactory` 类存在 |
| Startup | EmojiCompat、ProcessLifecycle、ProfileInstaller、OkHttp 4 个 initializer 类全部存在 |
| 项目资源 | `app/src/main/res` 当前定义的 111 个资源名在两包均存在，`resources.txt` 均标记 reachable；单列的 49 个 launcher/config/provider/theme/soft_liquid/source/notification 资源均保留 |
| 编译资源文件 | 两包共有的 174 个 `res/` 文件逐字节一致；249 个资源表名字、63 个资源文件被移除，111 个项目资源均未被删除 |
| Web/JS 等 assets | 全部 51 个 assets，合计 2,976,248 B，逐字节一致，含 Emily、Daily CD、插件 runtime、汽水安全页面 |
| 原生库 | 4 ABI 共 8 个 `.so`，合计 67,480 B，逐字节一致 |
| OpenCC 数据 | `data/dictionary/` 与 `nlp/` 全部 9 个文件，合计 1,200,563 B，逐字节一致 |
| Java service descriptor | 3 个 `META-INF/services/` 文件，合计 176 B，逐字节一致 |
| OpenCC/玻璃库类 | OpenCC4j 37、heaven 232、Backdrop 81、shapes 21 个普通包类均保留 |
| seeds / usage | 201 个关键类及 24 个桥方法均被 seeds 覆盖；usage 没有将这些关键类整类删除 |

24 个桥方法分布：

| 桥类 | 方法 |
|---|---|
| `MusicPluginRuntime$Bridge` | `config`、`sync`、`post` |
| `DailyCdSceneView$Bridge` | `onReady`、`onPresented`、`onError` |
| `EmilySceneView$Bridge` | `benchmarkSetLayerPolicy`、`benchmarkSetDiagnostics`、`benchmarkRequestSnapshot`、`benchmarkSnapshot`、`ownsParkedDrawingBuffer`、`onReady`、`onState`、`onPresentationReady`、`lifecycleState`、`onError`、`drainPcm`、`useTextPcm`、`pcmWireState`、`monotonicMs`、`mediaReadState`、`visualDiagnostics` |
| `QishuiPassportWebRuntime$bridge$1` | `onResult`、`onError` |

此处核对了 Kotlin 匿名对象实际生成的汽水桥类名 `$bridge$1`，并未假定它名为 `$Bridge`。原始与 shrink JS 文件相同，原生桥方法的名称、类型与注解均存在；真实 Chromium 回调仍未执行。

## 配置和反射风险判断

`configuration.txt` 确认已合并项目与依赖 consumer 规则：JS 方法注解保留、app `@Serializable` 类及 `$$serializer`、Companion/serializer、Room 数据库与生成实现、OpenCC/heaven、Backdrop/shapes。Retrofit 3.0.0 consumer 规则保留动态 Proxy 接口及相关 Signature/Continuation/Response，补充了项目 API interface 规则允许 shrinking/obfuscation 的边界。真实 DEX 进一步确认 13 个现有 API 方法及其反射所需注解值/泛型签名完整。

源码检索没有发现显式 `Class.forName`、`loadClass`、`getDeclared*`、`getMethod`、`getField`、`ServiceLoader`、`Resources.getIdentifier`、`System.loadLibrary` 或 `external fun` 入口。`javaClass.name/simpleName` 的已识别使用为错误诊断，不能等同于按名称装载类。依赖自身的动态机制仍由上述 consumer/项目规则和产物核验覆盖；源码检索本身不证明所有依赖无反射。

`usage.txt` 中以 `ClassName:` 结尾的行表示**被移除成员**，不能当作整类被删。例如 Room entity 的未用 `componentN/copy` 成员、部分 DAO 未调用方法会出现于 usage，但数据库、生成实现和构造方法在真实 DEX 中仍存在。脚本区分整类行和成员段，并以 DEX 定义为主要证据。普通包定义 39,769 类，shrink 包定义 25,276 类；DEX 原始字节合计由 71,767,688 降为 35,713,984。mapping 中没有存活类改名，另有 R8 的移除类占位映射；这只能描述当前 Debug 候选，不能外推到 Release。

现有共享 `proguard-rules.pro` 的 `-assumenosideeffects android.util.Log.v/d` **也适用于 shrink Debug**，注释中的“release builds”不会形成构建类型隔离。因此不能假定 shrink Debug 与普通 Debug 的 verbose/debug 日志观察完全一致。本次没有修改该规则，崩溃文件记录链的真机导出也未验证。

## 默认开关的最小风险方案

保留普通 Debug 默认行为；外层可以用 `-Psong.debugShrink=true` 构建明确标识的候选包。现有静态证据没有要求新增宽泛 keep，继续扩大 keep 会损失已经取得的代码裁剪收益，也不能代替运行验证。APK 的 ZIP 空洞/非 payload 开销由独立体积审计记录，修复打包布局与默认启用代码优化是两项可独立评估的工作，不应以 ZIP 开销掩盖实际 DEX 降幅。

在默认开启前，仍需对候选包实测冷启动/返回、六音源现有能力（含汽水已知能力限制）、每日推荐/私人雷达、已有数据升级迁移与备份恢复、插件/汽水登录回调、Emily/Daily CD 桥、播放队列/后台通知、藏馆、玻璃设置、图标降级、崩溃导出和帧观察开关。该清单是未完成的动态验证范围；本审计未执行或声称通过其中任何真机项目。

**真机帧数据：未测得。闪烁改善的真机结论：未测得。**

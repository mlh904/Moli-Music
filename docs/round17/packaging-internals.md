# 第十七轮 APK 打包机制调查

本调查读取本地 AGP 9.3.2、zipflinger 9.3.2、apkzlib 9.3.2 与 Gradle 9.7.1 的 JAR 字节码及已有 APK。没有执行 `assembleDebug`。字节码结论用于解释体积与选择公开配置，不作为真机安装、性能或视觉验收。

## 已有样本与空洞

这些是外层已经生成、复制到 `/tmp` 的调查样本，不是本轮沙箱编译结果，也不能替代用户指定的 32,208,066 字节砍前基线。

| 样本 | 字节 | SHA256 |
| --- | ---: | --- |
| `/tmp/moli-round17-normal.apk` | 34,847,680 | `e021d759ff382756f6a7cce475bb4e5b45309c945bedc4dd347a7ea674df5786` |
| `/tmp/moli-round17-shrink.apk` | 32,201,168 | `b0c8a01e908613083c0e81152f489d58fc048d05df483d8c62f11309c333d74a` |

已有样本的物理 ZIP 扫描显示：normal 的条目间未被中央目录引用区域合计 2,679,415 字节，shrink 为 13,147,381 字节；local header extra 分别为 63,388 / 63,371 字节。两包 8 个 `.so` 的物理 offset 保持相同，并满足 16KB 对齐。shrink 最大条目间洞为 9,146,469 字节，下一个 native lib local header 位于 28,236,923；洞开头是 `PK\x03\x04`。这些 MB 级区域不能解释为 16KB 对齐 padding。

`com.android.zipflinger.ZipArchive` 的实现解释了这一现象：

1. 从已有 ZIP 的中央目录建立 `FreeStore`，保留未变化 live entry 的原 offset；删除 entry 只移除中央目录记录并释放原区间。
2. `writeArchive()` 遍历中间空闲区间，调用 `fillFreeLocation()`；每块大约 65KB，调用 `LocalFileHeader.fillVirtualEntry()` 写入无名、零 payload 的 local header，其 extra 长度覆盖区间。它没有中央目录记录，普通 `ZipFile.infolist()` 看不到。
3. 最后把中央目录写到末尾空闲区间，并截掉尾部。它不搬移中间仍存活的 entry，因此即便 DEX/资源已缩小，也可能保留很大的中间洞。

这证明 zipflinger 的增量布局能够造成观察到的洞；仅凭两份最终 APK 不能反推出每次历史打包的确切操作序列，也不能把它归咎于资源压缩开关本身。

## JNI、DEX、对齐与 noCompress

| 配置/机制 | AGP 9.3.2 的实际行为 | 本轮选择 |
| --- | --- | --- |
| `android.packaging.jniLibs.useLegacyPackaging` | 未显式设置时，minSdk < 23 才默认 legacy；本项目 minSdk 26 默认 JNI 不压缩并对齐 | 保持 |
| `android.packaging.dex.useLegacyPackaging` | 未显式设置时，minSdk < 28 默认 legacy；本项目 minSdk 26 默认 DEX 压缩 | 保持 |
| manifest `extractNativeLibs` | `false` 对应 JNI uncompressed/aligned，其他值对应 compressed；AGP 会检查它与 JNI DSL 是否冲突 | 不直接改 manifest |
| manifest `useEmbeddedDex` | `true` 会使 DEX 不压缩，覆盖普通 legacy DEX 选择 | 保持 |
| native page size | `PackageAndroidArtifactKt.getPageSize()`、`IncrementalPackagerBuilder` 与 `ApkFlinger` 默认均为 16,384 | 保持 16KB |
| 普通 stored entry | `ApkFlinger.Companion.getNewAlignment()` 返回 4；native predicate 命中才采用 page size | 保持 4 字节 |
| `android.androidResources.noCompress` | 与默认扩展、native/DEX 模式合并，只控制“压不压缩”，不控制 DEFLATE 级别 | 不增删 |
| `shrinkResources` | 改变上游资源输入；没有自动 compact 最终 ZIP，也不覆盖 JNI/DEX 包装策略 | 与打包优化分开验收 |

公开接口中的 `ResourcesPackaging` 没有 `noCompress`；正确位置是 `AndroidResources.noCompress`。给 noCompress 填空扩展或把 DEX 改为不压缩，不是低风险瘦身办法。AGP 内部还识别模块属性 `android.nativeLibraryAlignmentPageSize` 的 `4k`、`16k`、`64k`，本轮没有用它降低 native 对齐要求。

对应字节码入口：`DexPackagingOptionsImpl`、`JniLibsApkPackagingImpl`、`PackagingUtils.getNativeLibrariesLibrariesPackagingMode()` / `getDexPackagingMode()` / `getAllNoCompressExtensions()`、`PackageAndroidArtifact.Companion.doTask()`。后者在 JNI DSL 与 manifest 冲突时直接报错，并提示通过 JNI DSL 配置，避免直接设置 manifest。

## 压缩级别与内部字段

`IncrementalPackager.getApkCreator()` 将 Debug 对应到 DEFLATE level 1，非 Debug 对应到默认级别 -1。已有 normal APK 的 DEX 压缩 payload 合计 28,253,539 字节；对同一批解压字节使用 zlib level 9，结果为 25,394,249 字节，差 2,859,290。这个差值是相同内容的压缩实验，不是最终 APK 缩减实测；ZIP 对齐、签名及本轮源代码变化仍要计入最终产物。

不能通过把 `PackageAndroidArtifact.debugBuild` 改为 `false` 来实现最大压缩：`CreationAction.configure()` 设置该 property 后立即 `disallowChanges()`，而 `false` 也只得到默认级别，并非 9。本轮没有反射解锁或修改 AGP 内部字段。

## 后处理与增量边界

本轮工具 [compact_debug_apk.py](../../tools/compact_debug_apk.py) 保留每个业务条目的名字、解压字节及 compression method，紧凑重写 ZIP，并仅对原本 DEFLATED 条目使用 level 9。原本 stored 的 native lib、资源和 openFd 相关资产继续 stored。旧 local extra 对齐数据被丢弃后，SDK `zipalign -P 16 4` 重建对齐；重压缩会改变 APK v2/v3 签名覆盖的字节，所以必须在对齐之后使用同一个 Debug 证书重签，随后重新验证。

工具限制当前单 signer、v2-only、无 source stamp 的 Debug 包；拒绝已有 v4 `.idsig` sidecar。验证包名 `com.songguomusic.app`、版本 `1.2.0 (29)`、debuggable、原 Debug 证书、全业务条目 hash/method、16KB/4 字节对齐和签名通过且体积确实减小后，才在同一目录 atomic replace。密码通过环境变量传递。`--probe-dir` 只写 unsigned `.zip`，不产生可安装 APK。最终本轮 Gradle 产物仍必须由外层 `assembleDebug` 生成并检查；对已有外层包副本的重打包实测另见主报告。

只在 `doFirst` 删除旧 APK 有风险：Gradle 已经算好 incremental delta，AGP 可能只重新加入变化条目，得到缺项包。当前 hook 使用公开的 `outputs.upToDateWhen { false }`，只强制 `packageDebug` 非增量执行；编译、资源处理及 R8 可继续使用各自缓存。

本地 Gradle 9.7.1 字节码调用链为：

1. `DefaultTaskExecutionModeResolver` 在 up-to-date spec 为 false 时选择 `UP_TO_DATE_WHEN_FALSE`。该模式有明确 rebuild reason，并禁止读取 task cached results。
2. `ExecuteActionsTaskExecuter` 把 reason 传给 `ExecutionEngine.Request.forceNonIncremental()`；`ResolveChangesStep` 生成 nonincremental changes。
3. `TaskExecution.shouldCleanupOutputsOnNonIncrementalExecution()` 对有 `InputChanges` 的 incremental task 返回 true；`RemovePreviousOutputsStep` 在 action 前清理该任务的已声明 outputs（重叠 outputs 按其记录处理）。
4. `PackageAndroidArtifact.configure` 根据 `InputChanges.isIncremental` 选择 `BuildType.INCREMENTAL` 或 `CLEAN`；`CLEAN` 同时让 packager 不信任之前的增量签名状态。

因此无需额外全项目 `clean`，也不需要手工删除签名/ZIP cache。每次 packager 重建能隔离 AGP 的物理 offset/签名缓存和后处理后的输出。代价是每次 Debug 打包均重新压缩、对齐、签名，外层耗时仍待记录。

`androidComponents.sdkComponents.sdkDirectory` 是 AGP 9.3.2 公开 API；`ProviderFactory.exec(Action<ExecSpec>)`、`ExecOutput.result`、`standardOutput.asText` 是 Gradle 9.7.1 公开 API。把实际 hook 提取为带明确 `Project` / `ApplicationExtension` / `ApplicationAndroidComponentsExtension` 参数的 Kotlin 函数后，使用 Gradle 自带 Kotlin 2.4.0 与 SAM-with-receiver 编译插件，在当前 Gradle/AGP JAR classpath 静态编译通过（exit 0）。它检查了 SDK provider、exec、命令参数、环境变量和 nullable signing 值的类型，不运行任务；临时证据在 `/tmp/moli-r17-hook-compile/`。

最终静态编译 snapshot 包含 `isIgnoreExitValue = true`、stderr logging 与 shrink mapping 参数。`app/build.gradle.kts` 的来源 SHA256 为 `6bf0b2370874e90c9e1515097cf538dd6295950fe8eef5161e79996ad5553f12`；提取的 `/tmp/moli-r17-hook-compile/Hook.kt` SHA256 为 `6b99562101d16780a6babeaa91ab7609c63e8bc19023295054f8773c966c58e3`。`result.json` 记录 exit 0 和这些输入版本/hash，`classes/` 为该函数的编译结果；这是 hook 的静态类型检查，不是完整 build script 编译。

完整 Gradle 配置/任务动态执行在此沙箱仍被启动阶段的 `FileLockContentionHandler → Could not determine a usable wildcard IP for this machine` 阻断；独立 `/tmp` 的 `InputChanges` 小任务也在同一位置失败，没有把它记为动态通过。hook 静态类型检查不能替代外层完整 DSL/任务验收。

## 外层必须确认

- 执行正常 `assembleDebug` 后 hook 确实命中当前 `app-debug.apk` 输出，存在 `.apk.packaging.json`，且其 final SHA256 与磁盘 APK 一致。
- 重复打包仍走非增量 package，没有沿用重写前的 offset/签名状态，也没有漏条目；其他构建任务无需全量重建。
- APK 身份、签名、version/debuggable、stored/native 对齐通过，并覆盖安装到原 Debug 应用；不得用另一份 debug.keystore。
- 依主报告逐条实测音源、动态插件、每日推荐/私人雷达、列表和玻璃等功能。内容 hash 一致可证明打包没有改业务字节，不能替代运行验收；真机帧数据未测得。

官方工具参考：[zipalign](https://developer.android.com/tools/zipalign)、[apksigner](https://developer.android.com/tools/apksigner)、[16KB page size 支持](https://developer.android.com/guide/practices/page-sizes)、[Gradle incremental build](https://docs.gradle.org/current/userguide/incremental_build.html)。本文件的 AGP 默认值和空洞机制来自当前缓存版本的字节码，不把当前官方网页的其他版本实现套到本项目。

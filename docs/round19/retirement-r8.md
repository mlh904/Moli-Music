# 第十九轮退役项与 R8 / 资源压缩审计

## 毛玻璃与帧数设置退役

第十八轮提交 `110b879` 已删除专用全局毛玻璃选项/绘制实现、帧数观测开关和渲染消融；本轮复核并未把原版液态玻璃、原版动画期刷新率租约或玻璃 shader 混为退役项。`MotionFrameRate` / `WindowRefreshRateController` 是原版随动画临时请求系统所选高刷新率的实现；原版背景/色彩/沉浸界面的采样也继续保留。历史 `PlayerMenuMaterialMode.BASIC` 属于原版播放器菜单已有模式；移除的是把“毛玻璃”扩展成全局材质选择的后加代码。

执行命令：

```sh
python3 docs/round19/retirement-r8-audit.py
```

脚本的精确退役词扫描 app 主源码、JVM 测试、Android 测试、`tools`、manifest/资源，以及 `app/build.gradle.kts`、`app/proguard-rules.pro`、项目 Gradle 配置和 `gradle/libs.versions.toml`。关键词包括旧 `FramePerformance*` / `FrameDiagnostics` / `RenderAblation` 类名和入口、`frame_performance_diagnostics_v1` / `settings_frame_performance_diagnostics` 偏好与设置 tag、旧全局玻璃 mapper / shared frosted backdrop / frosted draw 函数、`player_menu_material_mode_v1`、帧诊断和毛玻璃设置标题、`降帧` 文案等。扫描记录在 [retirement-r8-audit.json](retirement-r8-audit.json)：**615 个文件中 565 个文本文件，精确退役引用 0 条**；按精确退役依赖/Gradle 关键字同样为 0。

宽泛的 `frosted` 英文关键词只命中 3 条普通描述注释。脚本将每一行与原版提交 `ac051fc` 同路径逐字对比，3 条均已存在于原版；它们不引用专用退役实现。原版 `LiquidGlassMaterial`、`GlassOpticsAndBackdrop`、shader 和底部玻璃控件仍在，不能因通用 glass / blur / frost 单词误删。历史 docs 中的说明、diff 和扫描器自身报告属于文档/审计记录；不在 app 源、设置、资源或依赖中，也不会进入 APK。

## 外部源码备份

完整历史材料保存在仓库外：

`/data/workspace/moli-removed-backup/round19-retired-glass-and-frame-switches/`

压缩副本：`/data/workspace/moli-removed-backup/moli-round19-retired-features-2b49e5a.tar.gz`

该目录从删除前提交 `2b49e5aedcfc1e19a803dc3d59c1a598e1348a20` 用 Git 原样读取了 **49 个文件、843,381 字节源码/配置**，而非按记忆重写；SHA-256 和每个原路径都在 `SOURCE-MANIFEST.json`。含专用毛玻璃、映射/共享 buffer、帧采集与开关、渲染消融、设置/主入口挂接上下文、相关测试、依赖版本、以及第十八轮原始删除 diff。目录含 `README.md` 说明依赖边界和未来迁移注意事项，`SHA256SUMS` 可用 `sha256sum -c SHA256SUMS` 校验。压缩副本 SHA256：`aefc30a7a0fbdbf2bd6fb156989911b5a1560305867959fae316946e606bfd56`。目录在项目外、未复制到 `app`、未跟踪、未提交，故不进 APK；扫描报告也核对 tracked backup 文件为 0。

## 瘦身构建配置

`app/build.gradle.kts` 的 `debug` build type 现在无条件启用 `isMinifyEnabled = true`、`isShrinkResources = true`，并应用 Android optimize 默认规则与项目 `app/proguard-rules.pro`。移除了本地 `song.debugShrink` 候选模式，避免普通 Debug 交付漏掉 R8。现有 packageDebug 后置 ZIP 无损压缩、16 KiB native 对齐和同 Debug 密钥重签 hook 不变，现在每次都要求 R8 mapping 并将 mapping 哈希写入构建记录。该设置作用于 Debug 交付 APK 和同 build type 编译任务；Release 原本已开启 minify/resource shrink，`benchmark` 继承 Release。应用 ID `com.songguomusic.app`、`1.2.0` / code `29`、Debug 签名配置均未改；本子任务未运行 assembleDebug 或生成 APK。

第十七轮已存在的无损重打包 shrink APK 为 17,530,914 字节；这仅说明先前相同压缩路线曾接近约 17.5 MB，并非本轮 APK 预测保证。本轮从 `29,031,202` 字节砍前输入出发，R8/资源裁剪会减少可达代码、类和资源；ZIP 重压缩会去掉旧增量打包产生的闲置空洞，并以 DEFLATE 9 重压缩、校准 stored/native entries。新加缓存/操作日志会增加少量逻辑，实际 R8 裁剪量、资源表和 ZIP 结果需外层本轮产物核对。砍后大小 / APK SHA256：**外层待编 / 未测得**；17 MB 目标尚未验收。

## R8 入口风险与规则

针对性规则及其目的：

| 规则/来源 | 保护入口 |
| --- | --- |
| `-keep @kotlinx.serialization.Serializable class com.songguomusic.app.** { *; }`、应用 `$$serializer`、`Companion` / `serializer(...)` 规则 | 运行时 JSON DTO、Navidrome/cache snapshot、手动备份模型与插件 manifest 的 generated serializer。约束在序列化模型范围，不 keep 整个 app。依赖附带规则保留可序列化类注解、命名 companion 和 serializer lookup。 |
| `@JavascriptInterface` 注解方法和插件、Daily CD、Emily、汽水 Web runtime 的显式桥规则 | 由网页 JS 名称动态调用的方法；桥类/回调方法需要可见，方法名和运行时注解不能被剥离。源码中桥入口 4 处，附属 HTML/JS 从 assets 加载。 |
| Retrofit API interface 规则及 Retrofit 3.0.0 consumer rule | `@retrofit2.http.*` 动态 Proxy service、HTTP 方法/参数注解、generic Signature、suspend `Continuation` / `Response`；consumer rule 用条件 `-if` 保留 service 接口，允许混淆而保留 lookup 所需结构。 |
| `RoomDatabase` 子类与 `com.songguomusic.app.data.**_Impl` 规则、Room 2.8.5 consumer rule | Room database / generated implementation 的类名查找及数据库入口。实体/DAO 未使用成员仍可被移除。 |
| OpenCC4j/heaven 与 Kyant Backdrop/shapes 的窄包规则及其 consumer 规则 | OpenCC4j 的 classpath conversion tables/reflection；仍在用的原版 Backdrop/shape API。玻璃仍是产品功能，规则不能误删它。 |
| Android Media3 1.11.1 consumer rules | ExoPlayer 的 renderer / media-source / downloader factory 某些构造器按类名反射发现；保留规则只按 Media3 给出的实际 factory/constructor，不对整个 app 或 AndroidX 全 keep。当前数据源协议不会通过反射发现。 |
| DataStore 1.3 consumer rule、AndroidX graphics-path 1.0.1 consumer rule | `NativeSharedCounter` / `androidx.graphics.path` 原生方法 JNI 名称绑定。native 方法规则从 aar consumer proguard 文件合并，不额外 keep 全 native 库/应用。 |
| Manifest reachability | Activity、PlaybackService、Update/Crash/Operation Log FileProvider 由 manifest 注册。操作日志 provider 只暴露应用私有目录中的显式导出文件 URI，不需字符串类名 keep。资源使用直接 `R` / XML / manifest 引用；扫描未发现 `Resources.getIdentifier` 动态资源名。 |

静态风险检索：当前主源码未发现 `Class.forName`、`loadClass`、`getDeclared*`、`getMethod` / `getField`、`ServiceLoader`、`Resources.getIdentifier`、`System.loadLibrary` 或 `external fun`；该结果不是依赖内无反射的证明。扫描器从 Gradle 缓存核对并保存 Retrofit、Media3 ExoPlayer、Room、kotlinx.serialization、Hilt、AndroidX graphics-path、DataStore 的 consumer 规则内容与哈希（10 个规则文件）。Media3 / Retrofit / Room / serialization / native 入口由依赖规则和上述窄规则覆盖。本项目没有自写 JNI；ABI native so 仍随 AndroidX 依赖保留，资源压缩不会裁掉 native 条目。

缓存数据 serializer 可见于 `MetadataSnapshotFiles`、`PlaylistAndFavoriteCaches`、`FavoriteSnapshotStore`，这些类型依赖 Kotlin serialization 生成代码。第十九轮缓存 repository 和 logger 通过普通代码引用，不使用反射；日志手写格式只由 enum 和 primitive 数组生成，不需 serialization keep。操作日志分享走 Android Intent + Manifest FileProvider + XML `<files-path>`，是显式系统路径，不使用动态类查找；Settings 页面引用保证普通代码入口可达。

R8 规则保留范围与新增操作日志/缓存文件由源码静态审阅；本轮未生成 mapping / usage，也未对 shrink 后 APK 做 DEX、资源可达性或设备动态审计。不能据此前第十七轮全应用审计代替本轮重新构建结果。外层生成后须核对包身份、Debug signer、mapping、main manifest components、必要资源，以及登录/播放/通知/导航/缓存清理后重缓存/日志导出/原版玻璃和深浅主题切换；若发现具体误删入口，再加相应最小 keep 并复验。Android 编译状态、JVM 测试和功能验收由本轮主报告汇总。真机动画/玻璃帧数据：**未测得**。

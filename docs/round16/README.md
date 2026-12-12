# 第十六轮交接报告

基底为第十五轮本地提交 `d2d6656433b86924f4e7123e0a3c5e0e8d22f22f`，没有 reset、push、tag 或 Release，没有改模型配置。没有运行 `assembleDebug`，没有生成本轮 APK。原版对照为现有 `/tmp/Songguo-SONG-latest` 的 `ac051fc9d06412c5238e444256f8c22f0ab0aefd` / v1.0.29，没有联网更新或拉取依赖。

**结论边界：切页重活门控和包体删减已落到源码，真机帧数据未测得，不能声称已经跟手流畅。包体稳定预估减少 16.67%，没有达到一半；砍后 APK 大小和 SHA256 均待外层实测。主仓库 `.git` 只读，提交在独立本地副本中完成，主工作树保留同一份改动，详见文末。**

## 切页改动

对照发现根 Pager 的位移、fling 核心此前已与 ac051fc 相同。本轮保留原生 Pager 的手指位移和松手物理，没有给位移增加插值、延时或帧率限制；底部玻璃按钮的拖动算法、导航绘制和材质参数文件未改。本轮处理的是移动期间仍触发的工作。

- `ProgressivePagerPage` 保留已经挂载的页面；正在移动时不挂载新邻页，停止两次显示帧回调后再准备。原版邻页半径 1 保留，不在空闲时扩成全页预加载。关闭动画也遵守这个门控。
- 数据刷新仍在精确归位两帧后启动；Home 听歌天数和私人雷达拼墙准备改用 `dataWorkActive`，避免仅页面部分露出就启动。
- Coil 新请求、在途 fetch 返回后准备开始的新 decode、完成结果交付分别等待根 Pager 停止。保留现有图片、请求自带 decoder、注册 factory 顺序、空结果 fallback、异常/取消传播，不重新发送在途网络请求。
- 页面内已有背景层和有效玻璃层在运动中重放，避免反复背景录制、几何取样、映射和光学层重录。首次、源更换、尺寸变化、释放或显示列表失效时仍有必要恢复；前景内容继续随页面绘制。
- 独立审查发现并修复“切页被弹层中断，静止但 offset 非零”可能长期锁住全局封面和新页的问题。静止的 fractional 页面可以恢复图片、准备界面及玻璃；数据刷新仍等精确归位。每个图片等待 owner 在离页/取消时释放自己的 hold。

修改入口：`ui/AppRoot.kt`、`ui/motion/{ProgressivePagerMotion,RootPagerPreparation,RootPagerWorkPolicy}.kt`、页面玻璃和 Home 准备逻辑、`util/{ArtworkImageLoader,ArtworkMotionGate}.kt`。完整功能和差异核对见 [feature-audit.md](feature-audit.md)、[diff-review.md](diff-review.md)。

真实代价与未完成的部分：首次远距点按或快速跨过尚未准备的页，途中可能先显示空背景，停止两帧后才挂载完整内容；相邻已准备页保留原 UI。已经运行中的网络/解码不能强制抢占；底部玻璃继续实时取样，已有滤镜重放及 GPU、必要失效恢复仍有成本。**没有证明滑动期间所有重活和毛玻璃 GPU 计算都归零，也没有证明首次组合、布局、GC、GPU 符合每帧预算。**

刷新率控制文件没有改动。列表、歌单、每日推荐、私人雷达、页面切换、搜索结果继续沿系统显示帧调度，没有固定 60Hz、sleep 帧间隔或每 N 帧更新策略。等待两次显示帧只控制准备工作的启动，不降低页面绘制帧率。只有设置小装饰允许降帧的边界未扩大。

| 真机场景 | 触摸/点击到稳定 | 平均/最大帧耗时、掉帧 | 系统实际刷新率 |
| --- | --- | --- | --- |
| 根页手势、底部点按、玻璃按钮手动拖动 | 未测得 | 未测得 | 未测得 |
| 列表、歌单、音乐库、藏馆滑动 | 未测得 | 未测得 | 未测得 |
| 点开每日推荐、私人雷达及其列表 | 未测得 | 未测得 | 未测得 |
| 搜索结果滑动 | 未测得 | 未测得 | 未测得 |

## APK 拆包与删减

以下为本轮开始前现有第十五轮 APK 实测；分类列为 ZIP 内压缩后的内容字节，不能与源文件行数混为一谈。完整原始/压缩分类、25 大条目、DEX 包和 ABI 统计见 [apk-analysis.json](apk-analysis.json) 与 [package-size.md](package-size.md)。

| 类别 | ZIP 内占用（字节） |
| --- | ---: |
| DEX（20 个，解压后 103,236,588） | 35,023,528 |
| 原生库（四 ABI） | 67,480 |
| 图片 | 1,828,769 |
| 字体 | 0 |
| Android 资源表 | 701,080 |
| 繁简转换及 NLP 词表 | 2,413,571 |
| 其他 assets | 891,748 |
| 其他 Android 资源、Manifest、元信息 | 128,569 |

大条目前几名：`classes.dex` 10,309,433；`classes18.dex` 5,921,730；`classes19.dex` 4,401,627；`classes20.dex` 3,969,894；`classes9.dex` 2,626,843；`classes16.dex` 1,957,418；`nlp/word_freq_dict.txt` 1,922,459。最大图片为酷狗 logo 992,997。有效条目内容合计 41,054,745，文件其余 5,820,005 包含 ZIP 头、签名、对齐及增量空闲区；逐条算出的 entry 间 gap 为 5,673,188，包含必要对齐，不能全计为可回收收益。

实际删减如下：

1. 移除 `material-icons-extended` 整库的 11,105 个图标类。53 种实际图标保留为 25 个 core + 28 个原路径源码子集，保留 24 dp、路径分段、颜色/描边默认、AutoMirrored 及原扩展 API。保留版权许可；路径首次解析后缓存。
2. 移除没有实际 Preview/tooling 引用的 `ui-tooling`、`ui-tooling-preview`，不再打入其 tooling-data 传递内容。直接依赖声明含条件项 45 → 43；extended 替换为 core，另外删除两个 tooling 声明。未将缓存 jar 数当成解析后的传递依赖数量。
3. 精确排除未被现用 OpenCC 路径读取的 `nlp/word_freq_dict.txt`，保留转换代码和 ST/TS/TW 全部映射。独立隔离 ClassLoader 对 96,125 个全字典/混合样本、四种 API、原/删表两变体共 769,000 次直接转换，零异常、输出哈希相同、均未读取词频表。见 [opencc-resource-probe.txt](opencc-resource-probe.txt)。
4. 酷狗 logo 改为同资源名无损 WebP：992,997 → 716,164，减少 276,833；1254×1254 所有 RGBA 字节完全相同。launcher/adaptive-icon 资源和正常 Drawable 兜底未改。

四 ABI 总共只占 67,480，继续保留；字体没有可删项。未启用未经完整构建/设备验收的 Debug 全量 R8，没有删音源、歌词舞台、推荐/雷达、玻璃或语言转换来凑一半。剩余大头是实际应用和 Compose、Navigation、播放、网络、数据库等代码。

| 包大小 | 字节 / 相对第十五轮减少 |
| --- | --- |
| 砍前实测 | **46,874,750** |
| 稳定删减预估 | **7,811,695 / 16.665%** |
| 砍后保守预估 | **39,063,055**，待外层实测 |
| 若打包同时回收约 5.5 MB 旧空洞 | 可能约 **33,563,055 / 总减 28.398%**；不保证、不计作稳定删减 |
| 减半目标 | 23,437,375；**未达到，最终实际减少比例待外层实测** |

估算使用缓存单依赖 DEX 的 DEFLATE 压缩量、被排除资源的实际 ZIP 字节、图片实减，扣除替代图标和 notice 32 KiB 预算；没有重新编译 DEX 或 APK。最终 merged DEX 的共享、压缩和增量打包行为会改变数字。

## 代码行数

从 d2d6656 的 `git ls-tree/show` 与最终工作树现存 tracked + 新增非忽略文件对比；排除 `.git`、build、缓存和 `.codex-work`，UTF-8 无 NUL 文本按 `splitlines()` 计物理行，包含注释/空行，二进制不计代码行。同一口径前后复用，可重跑 [inventory.py](inventory.py)。

| 口径 | 前 | 后 | 净变化 |
| --- | ---: | ---: | ---: |
| main Kotlin | 140,060 | 140,349 | **增加 289** |
| app 主/benchmark 源码、资源、许可、构建配置 | 163,886 | 164,190 | **增加 304** |
| JVM/Android 测试与测试资源 | 3,606 | 3,780 | 增加 174 |

其中可证明无调用的死代码**纯删 48 行、4 个 Kotlin 文件**：旧日推包装、孤立推荐歌单 API/DTO、旧背景 setter、评论缓存探针；证据见 [cleanup-audit.md](cleanup-audit.md)。图标源码子集新增 202 行，此外有准备/图片门控及其测试，所以本轮**源码总行数净增，不宣称净删 48 行或删一半代码**。没有删除 Room 生成契约来凑行数。

## 验证与必保功能

标准离线命令 `./gradlew compileDebugKotlin testDebugUnitTest compileDebugAndroidTestKotlin --offline --console=plain -g .codex-work/cache/gradle-user` 在任务开始前失败：`FileLockContentionHandler → Could not determine a usable wildcard IP for this machine`。未联网拉依赖，没有将该命令写成成功。

最终替代检查由 [offline-check.py](offline-check.py) 编译 **421 个当前 main Kotlin + 6 个缓存 Room Kotlin + 43 个 JVM 测试源码**，并编译 **5 个设备测试源码**，均退出 0；JUnit **153 项全过，0 失败、0 ignore、0 assumption skip**，比第十五轮增加 8 项。移除 extended/tooling 后的 classpath 不再含这些库，也不放入旧 app Kotlin classes，避免缺引用被旧库掩盖。最终数量和退出码记录于 [validation.json](validation.json)，全部源码摘要与最终工作树一致。**此检查使用缓存生成 Java/R/Room 源码，没有重跑 AGP/KSP，不等于完整 Android 构建；设备测试仅编译，没有运行。** 中间并行编辑造成的源码签名/import 不一致已通过冻结源码后重跑处理，最终记录只对应最终源码摘要。

`aapt2 compile --dir app/src/main/res` 资源编译通过，仅生成临时资源 ZIP，不生成 APK；39 个 Manifest/资源 XML 解析通过，脚本语法与 `git diff --check` 通过。图标原路径/使用集合核对、OpenCC 双变体直接转换、WebP 全 RGBA 回环也通过。最终 Kotlin/测试数以 validation 为准。

以下均经入口、路由、引用及现有测试覆盖核对保留；不等于真实账号和设备验收，完整证据/限制见 [feature-audit.md](feature-audit.md)：

| 必保项 | 本轮核对 |
| --- | --- |
| Navidrome | 配置、多服务器、目录/歌单、推荐、收藏、播放链保留 |
| 网易云 | 账号、搜索、目录、播放、每日推荐、私人雷达保留 |
| QQ | 账号、搜索、歌单/收藏、播放链保留 |
| 酷狗 | 扫码/Cookie、搜索、歌单、歌词/评论、播放链保留；logo 像素不变 |
| 汽水 | 登录 JS 桥、会话、红心/歌单、搜索保留；既有站内播放/首页推荐限制未扩展，也未冒充通过 |
| 本地音源 | 权限、扫描、缓存、目录、队列与播放保留 |
| 每日推荐 | Home 入口、各已支持音源路由、列表/CD、刷新播放保留 |
| 私人雷达 | 网易云与 Navidrome 真实服务器歌单入口保留 |
| 音乐库 | 根页、本地/云端歌单、分类/排序、收藏入口保留 |
| 藏馆 | 根页、日历/曲线、记录、记忆、收藏、回听保留 |
| 个性化玻璃 | 开关/持久化、光学路径、深色半透明底栏选中体保留 |
| 毛玻璃 | BASIC 开关、持久化、真实背景模糊路径保留；缓存重用不是删除材质 |
| adaptive-icon 兜底 | launcher 资源、Android Drawable 转图与 GenericMusicSourceIcon fallback 未改 |
| 崩溃抓取 | 安装 handler、报告/Provider/分享入口未改 |
| 帧率显示开关 | 设置、持久化、Activity 启停与 overlay 未改 |
| 底部玻璃按钮 | 手动拖动/几何/实时绘制文件未改；真机顺滑程度仍待验 |

## 本地提交与外层交接

主仓库执行 `git add --dry-run -- docs/round16/inventory.py` 即报 `Unable to create .../.git/index.lock: Read-only file system`。没有提权或改写主仓库 `.git`；主仓库 HEAD 仍为 d2d6656，源码改动留在当前工作树。

在允许写入的 `.codex-work/round16-local-checkout` 建立保留完整基底历史的独立本地副本，将最终源码/文档同步后本地提交；提交号写入 `.codex-work/round16-commit.hash`，bundle 在 `.codex-work/round16-commit.bundle`，补丁在 `.codex-work/round16.patch`，主工作树/提交树逐路径摘要另核对。**这不是主仓库分支已前进的声明。** 不对当前已含改动的工作树重复应用补丁。

外层 构建主机 终端在主工作树运行并核对：

```bash
./gradlew compileDebugKotlin testDebugUnitTest compileDebugAndroidTestKotlin --offline
./gradlew assembleDebug
python3 docs/round16/verify-apk.py
```

后置脚本不构建、不签名、不安装，拒绝仍为第十五轮旧 APK，校验 `com.songguomusic.app`、`1.2.0 (29)`、debuggable、签名有效性及与第十五轮证书指纹一致，输出大小、减幅、SHA256。Debug 配置和身份/版本原值未变；仍须用新产物证明可覆盖安装。

| 产物身份 | 第十五轮现有 APK 实测 | 第十六轮 |
| --- | --- | --- |
| 字节 | 46,874,750 | 待外层实测；上述数字仅预估 |
| SHA256 | `5638df7fc7de3b7066bf274e0667117ac0179fa116b0fb1fd8be6b7e91644472` | **待外层实测** |
| 包名/版本 | com.songguomusic.app / 1.2.0 (29) | 配置不变，待外层实测 |
| Android Debug 证书 SHA256 | `2612029d65f3b3004982f045a709fca6be740d31fa5e4a799c57ad37780213af`，apksigner v2 验证通过 | 签名配置不变，待外层核对 |

真实账号、播放、抽屉完整序列、玻璃像素、覆盖安装和系统不同刷新率下的帧数据均未测得。保留现有设备验证入口，不把编译、JVM 属性或动画时长当作真机帧结果。

## 外层 构建主机 终端实测（2026-12-11）
- Codex：gpt-6.1-sol + model_reasoning_effort=ultra，任务 /tmp/moli-round16.md，日志 /tmp/moli-round16-codex.log。沙箱内主仓 .git 只读，Codex 在独立副本提交 cf22b31（父 d2d6656）并留 bundle；主工作树改动由外层终端本地提交，未 push、未打 tag、未建 Release。
- ./gradlew assembleDebug（构建主机 终端，非 Codex 沙箱）：BUILD SUCCESSFUL。
- ./gradlew testDebugUnitTest --offline：BUILD SUCCESSFUL，153 项测试，0 失败/错误。
- APK：app/build/outputs/apk/debug/app-debug.apk，32,208,066 字节；砍前 46,874,750 字节，减少 14,666,684 字节（31.289%），未达减半（减半目标 23,437,375 字节）。
- APK SHA256：7ddc882a75447db408e01120caf8a2fae44ecbe95d3988a4fe8eb606caecd266
- 包名 com.songguomusic.app，版本 1.2.0 (29)；apksigner verify 通过，Android Debug 证书 SHA256 2612029d65f3b3004982f045a709fca6be740d31fa5e4a799c57ad37780213af，与第十五轮一致，可覆盖安装。
- 真机帧数据：未测得；不声称切页已跟手流畅，待测试人员真机验。

# 第二十轮交付记录

起始 HEAD 为 `1e0f4e12cc45e1ed3fa3b4ac0ace54c4fdcd321d`，工作区干净；参考目录 `/tmp/Songguo-SONG-latest` 的 HEAD 为 `ac051fc9d06412c5238e444256f8c22f0ab0aefd`，也干净。没有 reset、push、tag、Release，没有在沙箱编 APK。没有增加产品功能、依赖、资源或动画。

**已修正封面数据与可证实的多余计算；未证明达到平均 11.1ms、切页无 50ms 帧。最终离线 JVM 执行 179 项：176 通过、3 项受沙箱端口权限阻塞，0 跳过。完整 AGP 构建仍受环境阻塞。**

## 四宫格来源与恢复清单

没有找到后来新增的客户端四宫格绘图器。历史 diff 显示，第十九轮 `NavidromePlaylist.coverUrl` 开始接收 `getPlaylists.coverArt`，再传到 `PlatformPlaylist.artworkUrl`；详情的 `playlist.artworkUrl.ifBlank { 首曲封面 }` 让目录图优先。Subsonic 歌单封面可能是服务端合成图，这条路径可把四宫格带到原版大封面。这里没有原始图片响应，不能声称已检查过服务端图片像素。

本轮 `NavidromeRepository.kt` 不再把目录 `coverArt` 当成前景封面。`NavidromeResponseProjection.kt` 统一使用首曲封面，并标记已确认的首曲快照；`PlatformAccountRepository.kt` 清除旧目录拼图元数据，详情的内存、磁盘、网络结果都从首曲恢复，并同步现有目录行。目录保持只读元数据，不逐个取歌曲探测封面。`HomeViewModel.kt` 从最近播放内嵌首曲迁移旧封面，避免旧持久化拼图再次出现。

| 受影响位置 | 修正方式 |
| --- | --- |
| 音乐库创建／收藏／最近歌单行 | 使用统一 Navidrome 首曲封面数据 |
| 歌单打开时的共享封面、详情前景大封面 | 原版 `LocalPlaylistCoverEntry`、`PlaylistWallArtwork`、hero 绘制不变；修正传入的数据 |
| 详情长按保存封面 | 沿用同一 hero 单封面 |
| 首页最近播放卡、恢复播放携带的歌单封面 | 忽略旧 Navidrome 拼图元数据，取内嵌首曲；无图时也不借当前播放的其他曲目 |
| 沉浸页歌单选择 | 复用修正后的 `PlatformPlaylist.artworkUrl` |

其他拼贴逐项核对：原版首页 `RecommendationCoverMosaic`、歌单最多 17 张的背景封面墙、藏馆日历封面墙原本就存在，均保留；没有发现其他后加的四格合成路径。它们与用户要求恢复的前景一张大封面是不同位置。

已知代价：升级后没有首曲元数据的目录行先显示原版占位，打开详情后才显示首曲；冷启动时即使有详情磁盘缓存，也不会为补目录图逐歌单扫描它。空歌单、首曲无封面也显示占位。实际截图与开合视觉仍待测试人员复验。

## 渲染差异、根因证据与修改

用户提供的日志摘要（不是本轮实测）：`frame_budget_ms=11.111`（90Hz）、`session_duration_ms=39356.872`、`frames=2536`、`avg_frame_ms=30.978`、median 约 24.38、`max_frame_ms=212.757`；96.1% 帧超过 11.111ms、70.6% 超过 16.7ms、863 帧超过 33ms。18 次切页平均 48.639–100.249ms，最大 73.262–212.757ms；ARCHIVE→LIBRARY 平均 100.249ms／最大 174.149ms，SETTINGS→HOME 平均 88.845ms／最大 212.757ms，LIBRARY→HOME 平均 77.634/81.293ms，HOME→LIBRARY 平均 59.812/57.330/54.962ms；静止约 13–18ms。

这些 `FrameMetrics.TOTAL_DURATION` 统计证明问题严重，但没有 CPU/GPU、重组、解码或 shader 分段耗时，**尚不能确认最坏 212.757ms 帧的完整根因，也不能解释清楚静止 13–18ms 中每一项成本**。本轮修正的是源码和原版对照能证明的额外工作：

| 差异／重活 | 代码证据与本轮处理 |
| --- | --- |
| 相同 Navidrome 图因随机 `t/s` 鉴权参数而变成新显示身份 | Coil 原已用稳定 hash，但显示／衍生图、Palette、stage tint 缓存仍按原 URL；统一为封面稳定身份，保留服务器、路径、账号、图片 ID、尺寸隔离。HTTP 请求仍用真实签名 URL |
| 已有播放器封面缓存查找失败 | 原版 memory/disk lookup 按 URL，无法匹配新增协议的 Coil hash；仅为 Navidrome 封面追加稳定键匹配 |
| 同图重复排队及旧缓存探测 | Navidrome 封面 memory fast path 和请求排队改用 Coil 同一稳定键，跳过不可能包含新增协议的 Coil 2 legacy 探测；其他来源保留原路径 |
| 首页背景因 token 变化重新做取色 | 只把取色 effect 的 Navidrome key 改为稳定身份；原版 96px 解码、Palette、颜色过渡、phase clock、shader/draw 不变 |
| 在线专辑／艺人分类仍遍历全部本地歌曲，再过滤掉 | `LibraryPlaylistProjection.kt` 恢复原版 includesLocal 条件，仅在本地／聚合视图生成本地目录。仍在 Default 线程投影 |

逐项同屏源码对照见 [source-audit.json](source-audit.json)，可运行 `python3 docs/round20/source-audit.py` 重建。103 个热路径文件与原版、第十九轮、当前分别记录 SHA256 和 diff；11 个本轮生产文件修改全部列出，25 项精确静态检查通过，退役引用 0。

| 用户要求排查项 | 对照结果 |
| --- | --- |
| 海报按原图大尺寸解码 | 没有找到新增长期无上限解码的证据：Navidrome cover URL 本就请求 size=300；普通 Artwork 随约束，HomeFlow 96px、palette 192px、diffusion 192→48px、wall ≤300px。实际设备解码尺寸未采样 |
| 玻璃在海报上反复采样 | 底栏/Lens、玻璃捕获与光学实现保持原版；未凭日志猜测删采样或改材质。协议 key 修正减少相同图片重复准备 |
| 列表反复重组／投影 | 已删除在线分类的多余本地遍历；未证明存在每帧全列表重组。原版 Pager 动画与列表布局不变 |
| 阴影／模糊叠加 | 原版 shadow/blur/sampling 调用逐项留档；没有发现后来新增的层可据此删掉 |
| 背景拼贴每帧重算 | 原版 wall 准备、HomeFlow phase/shader/draw 保留；修掉 token 变化触发的重复取色，而非改变背景刷新节奏 |

`motion` 28 个、`chrome` 13 个、`glass` 30 个、`wall/preparation` 9 个文件相对第十九轮均未改。与原版对照时仍区分已有数据适配，例如 RADAR source key、QQ VIP 判断和主题背景修复，不能称整个 UI 与原版逐字节一致。原版高刷租约及装饰采样没有新增或改变，没有恢复帧数／降帧／毛玻璃设置。

保留的未解决项：72px 背景预览文件名、预热去重仍按实际 URL，token 变化时可能重复轻量预热／缓存读；请求所有权与失败重试也保留实际 URI。HomeFlow 首次取色失败后，仅 token 变化不会重新触发取色。没有证据把这些残余直接认定为当前最坏帧原因。本轮不以这些推断声称修好真机卡顿。

## 功能逐条核对

| 功能／边界 | 本轮状态与验证限度 |
| --- | --- |
| 切页、跟手、玻璃、底部按钮动画 | 原版实现保留；真机帧耗时／视觉未验 |
| 深浅色白闪修复 | AppRoot 主题背景填充保留；设备主题切换未验 |
| Navidrome 落定后加载 | Home/Library current=target=settled、offset=0、停止滚动且可见才加载；离开取消／延后，保留快照；未改手势路径 |
| Navidrome 同级音源、登录、目录、搜索、播放、每日推荐／私人雷达 | 入口和原有协议保留；投影／协议 JVM 用例执行；远程真机联机未验 |
| 艺人 getArtists ID3、sampleRate 优先／samplingRate 备用 | 实现与回归测试保留 |
| 收藏、歌单、藏馆、回听、账号作用域 | 原有数据路径及测试保留；真实账号、大库、覆盖升级未验 |
| 图片／音频缓存大小、分别清理、重填、播放缓存 | UI 与 live owner 路径保留，扫描／清理仍在 IO；缓存 JVM 测试通过，设备缓存未验 |
| 操作日志录制、停止、SAF 保存、分享 | 原有功能保留；默认关闭，关闭时无帧监听／线程；日志仅枚举与时间数字，不存地址、账号、密码、token，不上传；日志核心 JVM 测试通过，Android 保存／分享未验 |
| 已删除毛玻璃、帧数开关、降帧功能 | 退役引用扫描 0；没有加回 |
| 新功能／依赖／动画／资源 | 没有增加；Gradle、依赖 catalog、R8 规则与第十九轮一致 |

## 编译与测试

执行过 `./gradlew testDebugUnitTest --offline --no-daemon`，另执行 `compileDebugKotlin compileDebugAndroidTestKotlin --offline --no-daemon`（使用项目已有缓存）。两者都在 Gradle 启动任务前失败：`Could not determine a usable wildcard IP for this machine`，不是源码编译错误。日志分别为 [gradle-test.log](gradle-test.log)、[gradle-compile.log](gradle-compile.log)。

最终冻结源码运行 `python3 docs/round20/offline-check.py`：415 个当前主 Kotlin、6 个缓存生成 Room Kotlin、40 个 JVM 测试文件编译退出 0；2 个 Android-test Kotlin 文件编译退出 0。使用缓存依赖和生成 Java/R/Room，不包含旧 app Kotlin classes；未重新运行 AGP/KSP/资源打包/R8，**不能当作完整 Android 构建通过**。

JUnit **179 执行、176 通过、3 失败、0 跳过**；第十九轮原有 167 项全部纳入，新增封面/旧缓存 7 项、稳定身份 3 项、在线/本地投影 2 项，共 12 项均通过。3 个失败均为原有 `NavidromeLocalHttpTest` 在绑定 `ServerSocket` 时 `Operation not permitted`，未删除、跳过或记成通过。分别验证真实 HTTP 协议、真实失败响应、待处理 HTTP 取消；沙箱无法完成这三项，需外层重新跑完整 179 项。用户背景中的“第十九轮 167 全过”与仓库第十九轮记录的“164 通过/3 环境失败”不一致，本轮据实际结果汇报。

最终验证时源文件哈希无变化；[validation.json](validation.json) 给出编译退出码、测试结果及源码清单摘要。`git diff --check` 通过。交叉审查未发现阻断问题；JVM/编译不代表真机流畅、视觉或远程功能验收。

## 包与本地提交交付

Debug `minify`、`shrinkResources` 继续恒开，ZIP compaction/Debug 重签路径保留；包名 `com.songguomusic.app`、版本 `1.2.0 (29)`、Debug 签名配置与第十九轮一致。

**本轮 APK 大小、SHA256、实际包信息、证书与覆盖安装均未核对：待外层 构建主机 终端编包。** 没有把历史 17MB 产物当作本轮大小。源码增加少量协议策略、未加依赖/资源，并不足以证明最终包仍约 17MB；外层若明显变大，需要检查 R8/resource shrink 和 compaction 实际产物。

沙箱将主仓库 `.git` 挂成只读；`git add` 实际报 `Unable to create .../.git/index.lock: Read-only file system`。因此主仓库 HEAD 仍为第十九轮，未假装前移。可写目录 `.codex-work/round20-local.git` 中准备单个以 `1e0f4e1` 为父的本地提交，并导出 `.codex-work/round20.bundle`（提交号见完成消息和 `.codex-work/round20-local-commit.json`）。无远程操作。

外层 构建主机 终端先导入准备好的同一个提交：

```sh
bash docs/round20/import-local-commit.sh
```

脚本验证 bundle、父提交、完整 index 和工作区与候选提交一致后，以 compare-and-swap 前移本地 HEAD；不 reset、不覆盖源码、不 push。然后由外层执行：

```sh
./gradlew testDebugUnitTest compileDebugAndroidTestKotlin assembleDebug --offline
python3 tools/verify_debug_apk.py
```

除脚本输出大小、包名、版本、SHA256 和签名验证外，外层还须把 signer certificate SHA256 与第十九轮可覆盖安装包／设备已安装包比较，确认是同一 Debug 证书；“签名有效”本身不能证明能覆盖装。最终还需测试人员在同设备、90Hz、同操作路线重新录日志，比较平均、长帧、各切页及静止阶段，并检查封面、深浅色白闪和底部玻璃手感。本轮没有达到这些设备验收的证据。

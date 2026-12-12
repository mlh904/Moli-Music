# 第二十一轮：恢复原版封面缓存路径

## 结论边界

本轮没有编 Debug APK，没有真机帧数据，也没有证明平均帧已降到 11.1ms 或切页已无 50ms 以上帧。这里的“根因”是与原版 `ac051fc9d06412c5238e444256f8c22f0ab0aefd` 同屏代码路径比较后，证据最强、可实际删除的多余工作；最终仍要测试人员在同一台设备、90Hz、同一路线重新录操作日志。

## 第二十轮为什么没效果

第二十轮主要解决 Navidrome 歌单目录四宫格、随机 `t/s` 导致缓存身份不稳定和无效预热。这些确实减少了请求与目录遍历，但没有改变海报出现时**同时存活的实时封面图层数量**：稳定 URL 只让同一请求复用缓存，不会把两张卡里的 30 + 35 个独立封面合并成一个图层。因此它没有击中本次日志里“海报一出现，连静止帧也超预算”的主要绘制成本。

用户提供的第二十轮日志为 1369 帧、平均 32.65ms、中位 21.73ms、p90 72.35ms、最大 223.391ms、97.4% 超预算；389 帧超过 33ms。ARCHIVE → HOME 平均 89.627/93.208ms，SETTINGS → HOME 平均 68.218/74.336/82.374/84.293ms，切页最大帧 50.997–223.391ms。第十九轮 2536 帧、平均 30.978ms、最大 212.757ms，96.1% 超预算。两轮平均没有改善，与“请求稳定化不等于图层合并”一致。

## 逐项核对与真根因

| 项目 | 原版 `ac051fc` | 第二十轮 / 本轮发现 | 本轮处理 |
| --- | --- | --- | --- |
| 推荐封面 | `RecommendationCoverMosaic` 把当前账号/日期的推荐写为**单张缓存拼贴图**；首次仍先显示原版独立 tiles | Navidrome Daily 30 首、Radar 35 首直接传 `mosaicIdentity = null`，绕过缓存，最多约 65 个实时 `ArtworkImage` 及其 clip/fallback/玻璃采样 | 恢复同一原版拼贴路径；身份按服务器、账号、日期、Daily/Radar 隔离；不新造绘图器、动画或依赖 |
| 拼贴缓存键 | 原版按账号、窗口、成员和布局尺寸哈希 | 若只补身份而保留完整 Navidrome URL，轮换的 `t/s` 仍会让每次读取产生新 key | 成员中的 Subsonic URL 改为现有 `subsonicArtworkIdentity`，剔除 `t/s`，保留服务器、账号、封面 ID、尺寸隔离；日志与持久 key 不含地址、账号、密码 |
| 封面解码 | 共享 `artworkRequestPlan` 按目标尺寸请求 160/300/600 | Navidrome 所有场景固定 `size=300`，没有尺寸分桶，小图也可能按 300 解码 | 只对已鉴权且由仓库固定的 `getCoverArt&size=300` 做同一套 160/300/600 分桶；原始 300 身份保留；未知签名 URL、原图保存不变 |
| 缓存回退 | 原版只在已缓存时复用，不额外遍历 | 新分桶若服务端拒绝尺寸，300px 回退可能写进 160/600 身份 | 回退使用原 source 的稳定 key；旧 300 缓存可复用；不会把 300px 身体冒名为 600px |
| 列表重组 | 原版 `ReorderableCardColumn`、卡片 key 和 lazy 内容 | 本轮没有发现后加的全表每帧重组；现有卡片 raster cache 与原版一致 | 不重写列表，不改卡片 key、玻璃、手势和动画 |
| 阴影模糊 | 原版玻璃/材质路径 | `CoverAmbientGlass.kt`、`LiquidGlassMaterial.kt`、`GlassOpticsAndBackdrop.kt` 与原版一致 | 不删改，避免视觉回归 |
| 背景拼贴/取色 | 原版 96px 取色、phase clock、shader | 仅 Navidrome 取色身份去掉 `t/s`，其余与第二十轮一致 | 不恢复每帧取色，不改背景墙、藏馆墙和原版推荐拼贴 |
| 常驻动画 | 原版全帧动画与可见性门控 | `ui/motion/*` 除来源 key 外与原版一致；不是本轮新增差异 | 不降帧、不恢复毛玻璃或帧数开关 |
| 缓存设置 | 原版无此新增设置 | 每 2 秒递归统计图片/音频缓存，即使页面静止也持续遍历磁盘 | 保留大小、分别清理、播放缓存；改为进入/恢复及清理后读取，无常驻轮询 |
| 操作日志 | 原版无此功能 | 默认关闭；关闭时无 listener/线程/flow；打开时独立 HandlerThread 收 FrameMetrics | 保留，不改隐私边界、不上传 |

静态证据见 [source-audit.json](source-audit.json)，由 [source-audit.py](source-audit.py) 生成。它只证明代码路径和边界，不证明设备因果或性能达标。

## 保持的边界

- 歌单前景仍是**一张首曲大封面**，不恢复 Navidrome 歌单目录 `coverArt` 四宫格。
- 原版推荐拼贴、背景墙、藏馆墙、动画玻璃切页、满帧跟手、底部玻璃按钮都保留。
- Navidrome 仍在 Home `current == target == settled`、offset 为 0、停止滚动且可见后加载；离开取消/延后。推荐封面**不加入** `initialArtwork` 门控，避免网络封面堵住首页就绪或手势。
- 深浅色白闪修复未改回；毛玻璃、帧数开关、降帧未加回。
- 缓存设置、操作日志保留；日志默认关、不记 Navidrome 地址账号密码、不上传。
- 包名 `com.songguomusic.app`、版本 `1.2.0 (29)`、Debug 签名配置、R8/resource shrink 不变；未加功能、依赖、动画或资源。

## 功能清单

| 功能 | 状态 / 证据 | 未验证 |
| --- | --- | --- |
| 网易/QQ/酷狗每日推荐与私人雷达 | 原路径和全部 JVM 用例保留 | 真机内容与滚动 |
| Navidrome 每日推荐/私人雷达 | 原子发布歌曲与拼贴身份；缓存/推荐协议 JVM 用例保留 | 真服务器、拼贴首帧与后续帧 |
| Navidrome 搜索、艺人、专辑、歌单、收藏、播放 | 原协议和投影路径未删 | 真实账号、大库、播放 |
| 歌单一张首曲大封面 | 第二十轮实现保留 | 真机覆盖升级 |
| 推荐拼贴、背景墙、藏馆墙 | 原绘图/准备路径保留；Navidrome 推荐恢复拼贴 | GPU 耗时和视觉效果 |
| 动画玻璃切页、满帧跟手、底部玻璃 | 本轮未改 motion/glass 文件 | 手势、白闪、长帧 |
| 图片/音频缓存大小、分别清理、播放缓存 | 路径保留，移除 2 秒轮询 | 设备缓存清理后重填 |
| 操作日志录制/停止/保存/分享 | 核心 JVM 用例保留；默认关、无上传 | Android SAF/分享与重新录制 |
| 深浅色切换 | 原白闪修复保留 | 真机主题切换 |

## 编译与测试

执行过 `./gradlew testDebugUnitTest --offline --no-daemon` 和 `./gradlew compileDebugKotlin compileDebugAndroidTestKotlin --offline --no-daemon`。两者都在 Gradle 启动任务前失败：`Could not determine a usable wildcard IP for this machine`；日志为 [gradle-test.log](gradle-test.log)、[gradle-compile.log](gradle-compile.log)。这不是“Android 编译已通过”。

最终冻结源码运行 `python3 .codex-work/round21/offline-check.py`（可复现脚本 [offline-check.py](offline-check.py) 需放在 `.codex-work/round21/` 使用）：416 个当前主 Kotlin、6 个缓存生成 Room Kotlin、44 个 JVM 测试 Kotlin、2 个 Android-test Kotlin **全部编译退出 0**。使用缓存依赖与生成 Java/R/Room，不包含旧 app Kotlin classes；没有重跑 AGP/KSP/资源打包/R8，不能当作完整 Android 构建。

JUnit **194 执行、191 通过、3 失败、0 跳过**。本轮新增 15 项全部通过；3 个失败均为原有 `NavidromeLocalHttpTest` 在绑定 `ServerSocket` 时 `Operation not permitted`，分别覆盖真实 HTTP、真实失败响应、取消。没有删除、跳过或记成通过，需外层完整重跑。用户背景的“179 全过”与第二十轮仓库记录 176 通过/3 环境失败不一致，本轮按实际结果报告。

最终验证清单源码哈希无变化；详见 [validation.json](validation.json)。`git diff --check` 通过。

## 包与本地提交

**本轮 APK 未由 Codex 编译：大小、SHA256、实际包名、版本、证书与覆盖安装均待外层 构建主机 终端编后核对。** 不拿历史 17MB 产物充当本轮结果。源码没有加依赖或资源，仍不能据此保证最终包约 17MB。

主仓库 `.git` 在沙箱内只读；本轮沿用第二十轮的可写本地 git/bundle 方式，在 `.codex-work/round21-local.git` 准备单个以 `0a7f664` 为父的提交，并导出 `.codex-work/round21.bundle`。提交号、bundle SHA256 和导入自验记录见 `.codex-work/round21-local-commit.json`。没有 push、tag、Release 或 reset。

最终提交号与 bundle SHA256 以 `.codex-work/round21-local-commit.json` 为准（该文件不进入提交，避免 amend 自引用）。主仓库 HEAD 仍为 `0a7f664`，外层须先执行导入脚本。

离线编译脚本已复制到 [offline-check.py](offline-check.py)；复现时须将其放回 `.codex-work/round21/offline-check.py`，因为脚本按仓库相对路径读取缓存依赖和 JUnit runner。

外层 构建主机 终端先导入准备好的同一个提交：

```sh
bash docs/round21/import-local-commit.sh
./gradlew testDebugUnitTest compileDebugAndroidTestKotlin assembleDebug --offline
python3 tools/verify_debug_apk.py
```

除脚本输出大小、包名、版本、SHA256 和签名有效外，还须把 signer certificate SHA256 与第二十轮可覆盖安装包或设备已安装包比较；“签名有效”本身不能证明能覆盖装。

## 风险与待验收

- 原版第一次进入推荐仍先画独立 tiles，合并缓存下次重组才使用；本轮保持这个行为，首次进入不承诺没有峰值。
- 尺寸分桶取决于 Navidrome/Subsonic 服务端是否支持 `size`；不支持时沿用原 300px 回退，不会捏造尺寸，但性能收益会减少。
- 只做了源码比较和离线 JVM/Kotlin 编译，没有 GPU trace、真机帧时、深浅色白闪、玻璃手感、覆盖安装或真实 Navidrome 联机证据。
- 仍需测试人员重新录制并比较平均帧、p90、长帧、各切页最大帧和静止帧；在这些数据出来前，不能说“修好了”。

# 第二十五轮交接

基底 `e82735b`，没有 reset、push、tag、Release；没有改模型或提供方配置，没有输出密钥。本轮完成源码实现及离线编译/测试，但**尚未达到整轮交付验收**：当前执行器受沙箱限制，Gradle 启动失败，三项真实本地 HTTP 测试无法创建 Socket，未生成本轮 APK，也没有真机/帧率验证。现存 optimized APK 是第二十四轮产物，不能当作本轮新包。

## 改名清单与许可证

| 位置 | 原文 | 本轮文案 |
| --- | --- | --- |
| 播放设置开关 | 神奇的松果之力 | 神奇的 Moli 之力 |
| 字体颜色预览 | 松果 SONG · 字体预览 | Moli Music · 字体预览 |
| 导出备份默认文件名 | SONG-日期.songbackup | Moli-Music-日期.songbackup |
| 保存歌单/专辑封面确认提示 | 松果SONG/分类 | Moli Music/分类，与实际保存目录一致 |
| 插件下载 User-Agent | SONG-Music-Plugins | Moli-Music-Plugins |
| 歌词客户端 User-Agent | SongguoMusic/0.1.0 | MoliMusic/1.2.0 |

同时检查 Manifest、全部资源、设置/声明、播放、歌单及 Emily HTML。应用名、权限提示、设置版本署名、实际封面保存目录、Emily 页面标题原先已是 Moli Music，继续保留。剩余 SONG/Songguo 是版权/开源声明、内部类名/主题名/诊断标记、API 的 SONG_COMMENT、备份魔数等兼容标识，不作为界面品牌展示；不改包名、持久化键、备份格式或播放来源协议。

根目录 GPL-3.0 LICENSE、所有开源 licenses/NOTICE、代码版权头保持原文；README 中上游归属保留，设置声明页已有开源致谢保留。`boundaries.json` 与 `check-boundaries.py` 逐字节核对 105 个构建/Profile/许可证/动效/渲染/日志受保护文件。

## 播放页音质行

歌名、艺人下方新增单行 `44.1kHz·897kbps·FLAC·26.28M`，普通播放页与复用同一元数据组件的紧凑播放卡均可显示。仅当至少一个字段存在时显示，未知/非正/非有限值省略，无多余分隔符。按当前歌曲和字段值更新；没有轮询或新动画。

| 数据 | 来源与单位 |
| --- | --- |
| Navidrome | 既有 `navidromeAudioFields`：正数 `sampleRate` 优先、`samplingRate` 兜底（Hz）；`bitRate` 为 kbps；`suffix` 为格式；`size` 为 bytes。切歌时既有 getSong 重新读取。 |
| 网易云实际播放响应 | `sampleRate` / `samplingRate`（新增可选字段）；`br` 从 bit/s 转 kbps；`type`；`size`。每次解析先去除旧音频字段，防止音质切换遗留。 |
| 酷狗实际播放响应 | 仅选中响应对象或其直接 data 的采样率、码率、filesize/fileSize/file_size/audio_size、extName/extname/suffix/format，不递归误取其他候选档位。没有返回则省略。 |
| 本地 | MediaStore 的 SIZE/MIME_TYPE 提供真实大小、容器格式；采样率/码率由实际播放轨道补充。M4A 容器不会直接假定为 AAC。 |
| QQ、插件及其他 Media3 音源 | 当前 `EVENT_TRACKS_CHANGED` 的选中音频轨道 Format：sampleRate、bitrate、sampleMimeType。要求播放器实例、当前 mediaId 与歌曲 stableKey 一致；不读取退场 renderer 的旧 audioFormat，不发额外探测请求。 |

Hz 除 1000 显示 kHz；字节按 1024 换算 M/KB，最多两位小数。Media3 的已知值可覆盖服务器原文件的对应字段；文件大小仍表示服务器/MediaStore 返回的文件大小，不推算转码后大小。未知文件大小直接省略；QQ/插件如果没有大小字段，不会编造。已有 nominalBitrate 和音质标签不进入此行。会话清理远程播放探测值时清理旧真实音频字段，本地文件字段保留。

## 缓存设置及生效方式

按任务文字中的图二排版实现：标题、图片/音频分区、圆角玻璃卡、文件夹/垃圾桶/列表图标、右箭头、说明小字和胶囊分段选择。复用 `settingsDetailSurface`，增加轻微白色边线和透明底，未新增渲染器/动画/依赖。任务文件未附实际图二图片，因此未宣称像素级对图或真机视觉验收。

- **图片项数/大小**：读取运行中 Coil 的 size，加退役 Coil 2 的 image_cache 实际字节；项数仅数具有对应 metadata 的已提交 `.1` 数据文件，不把 journal、tmp 或 metadata 当一张图片。进入/恢复设置页、点击统计行、清理和调整后在 IO 更新，无逐帧扫描。
- **清除图片缓存**：清内存缓存，经 live cache clear API 清磁盘；不递归删除打开的 Coil journal。已有 Snapshot/Editor 归还后才维护 journal，清理期间暂不发新磁盘租约；清理完成重新打开，继续写入。退役 image_cache 通过白名单清理，手动封面目录不在清理范围。
- **最大图片容量**：512MB/1GB/2GB/4GB，DataStore 保存，保留原 512MB 默认。旧 Coil 2 存储与新 Coil 3 共用总预算；旧存储本身超限时清掉旧缓存，否则从新缓存预算扣除旧缓存字节。修改后等待租约归还、按 Coil LRU 缩小，即使没有后续请求也执行淘汰；重启恢复所选上限。
- **图片最大并发**：2/4/8/12，保留原 12 默认。全局协程许可覆盖所有主机及 retained loaders，包住 NetworkClient 的请求和响应体读取；内存/磁盘命中不占网络许可。降低时已运行请求自然完成，后续请求等到占用低于新上限；升高唤醒等待者。失败/取消释放许可，取消等待者不泄漏额度。
- **手动封面**：显示独立持久目录 `files/manual_covers` 的张数与字节；不存在时真实显示 0 张 / 0 B。**当前基底没有“为音乐库手动设置封面”的入口、存储记录或对应仓库，本轮不增加新功能；不能宣称已经验证实际手动封面设置链路。** 导出到相册的封面、首页背景都不冒充为手动音乐库封面。没有用户补充说明时采用此实现。
- **音频大小/清除**：读取 live SimpleCache.cacheSpace，经 removeResource 清空同一缓存实例的全部 keys；保留数据库/目录/实例，后续播放/预取继续写入，不靠删除打开的目录显示假零。播放缓存开关保留。
- **音频容量**：512MB/1GB/2GB/4GB，保留原 DataStore 1GB 默认。全局持久偏好在 IO 应用到 live LRU evictor，容量变化不 release/reopen 正在播放的 SimpleCache；新写入、读取触碰和现有内容均参与 LRU。预取不再用旧闭包捕获的容量覆盖新选择；偏好更新不会为初始化设置而提前打开音频数据库。

## 验证、提交与 APK

`offline-check.py` 从当前全部主源码和 JVM 测试源码重新编译，复用现有依赖及生成 Java/R/Room，不复用旧 app Kotlin。另编译 Android-test 源码；**不等同 AGP/KSP/assemble 或已执行设备测试**。最终验证为主 Kotlin 419、缓存 Room 6、JVM 测试 50、Android-test 2 编译通过；JUnit **227 项执行、224 通过、3 失败、0 忽略、0 assumption skip**。原 208 项中的 205 项通过，新增 19 项全部通过；三项失败均为原 NavidromeLocalHttpTest 创建 Socket 的 `Operation not permitted`，未当作通过。具体计数和结果见 `compilation.json`、`junit.json`、`tests.log`。新测试覆盖实际 DataStore 关闭重开、拒绝无效选项、Coil 大小限制/租约/清除回写/重新缓存、网络许可调整/取消/异常、Media3 LRU 调整和手动目录隔离、实际音频字段及本地会话保留。

执行过完整命令：

```sh
GRADLE_USER_HOME=.codex-work/cache/gradle-user ./gradlew testOptimizedUnitTest compileOptimizedKotlin assembleOptimized --offline --no-daemon
```

Gradle 在 FileLockContentionHandler 初始化时失败：`Could not determine a usable wildcard IP for this machine`，见 `optimized-build.log`。没有修改模型/提供方配置，也没有规避执行器限制。因此本轮 APK 大小、SHA256、覆盖安装、签名/debuggable/Profile 验收均**待构建后确认**。`apk-status.json` 仅记录旧包以便识别误交付，不是本轮通过凭证。

主 `.git` 只读；本轮单个子提交保存在 `.codex-work/round25-local.git`，供导入的 `.codex-work/round25.bundle` 和提交号/哈希见 `.codex-work/round25-local-commit.json`。源码已在主工作树，主 HEAD 仍为 `e82735b`。在可写仓库的 构建主机 外层终端执行：

```sh
bash docs/round25/import-local-commit.sh --prepared
GRADLE_USER_HOME=.codex-work/cache/gradle-user ./gradlew testOptimizedUnitTest compileOptimizedKotlin assembleOptimized --offline --no-daemon
PYTHONDONTWRITEBYTECODE=1 python3 tools/verify_optimized_apk.py --reference-apk /tmp/moli-round23-reference.apk
```

构建配置与第二十四轮相同：release 基底 optimized、Debug 签名、com.songguomusic.app、1.2.0 (29)、debuggable=false、R8/资源收缩及 Baseline/Startup Profile 输入保留。最终 APK 必须重新核对包身份/Debug 签名一致/v2/zipalign、baseline.prof/profm/DEX checksum。真机交给测试人员验，未宣称流畅性修复或满帧通过；仍需复测连续切歌、Navidrome/其他音源音质行、各缓存限制、清除后再增长、玻璃切页与安装数据保留。

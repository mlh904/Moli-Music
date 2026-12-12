# 音乐数据源：设置、浏览与播放

Codex 已实现设置、连通性检测，以及 Navidrome 独立浏览入口与原生播放链接入。入口：设置 → 音乐数据源 → 已添加的 Navidrome 源 → 浏览与播放。

## 界面与保存行为

- 协议列表来自 `MusicSourceProtocolRegistry`，表单和列表不按 Navidrome 写死分支；后续协议实现 `MusicSourceProtocol` 并加入注册表。
- 表单包含音乐源名称、API 地址、用户名与掩码密码。复用现有设置分组展开、父玻璃背景、SongOutlinedTextField、UpdateActionButton、字体与间距。
- “检测API连通性”成功后直接保存，返回协议/已添加源列表，显示“连接成功，音乐源已保存”。列表展示名称与规范化后的地址。
- 支持编辑；修改后必须再次检测成功才覆盖原记录。检测失败不新增、不覆盖。删除经过行内确认，删除记录及关联密文。
- 返回表单列表或离开设置分组会取消未完成操作并清理密码草稿。密码草稿不放入 SavedStateHandle/rememberSaveable。

## Subsonic 请求

- API 地址去空白和末尾斜杠，兼容末尾 `/rest`，保留反向代理路径前缀；禁止地址自带账号密码、查询参数和 fragment。
- GET `{base}/rest/ping.view`，使用 `u`、`t=MD5(password+salt)`、`s`、`v=1.16.1`、`c=MoliMusic`、`f=json`。
- salt 由 SecureRandom 生成 16 字节、转成 32 位十六进制；不使用 `p` 明文密码参数。
- 仅 HTTP 成功且 JSON 的 `subsonic-response.status` 为 `ok` 才通过；鉴权、HTTP 错误码、DNS、连接失败、超时、TLS 和非 Subsonic 返回分别提示。
- 独立 OkHttp 客户端，无日志拦截器、无平台 Cookie，不自动跟随携带鉴权的重定向；整次请求超时 20 秒。错误提示不回显 URL、密码或服务器原始正文。
- 网络安全配置允许用户自定义 HTTP 音乐服务器。该配置是应用级 cleartext 许可，原有 HTTPS 请求不变。

## 存储

- 独立 Preferences DataStore：`music_data_sources`，`sources_v1` 保存 JSON 记录。
- 名称、规范化地址、协议 ID 和独立实例 ID 为配置；用户名与密码作为一个凭证对象，复用现有 `PlatformSecretCrypto` 的 Android Keystore + AES/GCM 加密后落盘。
- 不使用普通 SharedPreferences 存凭证，不新增密码日志，不内置任何用户服务器或真实账号。
- 本阶段未加入应用内手动备份清单。系统备份恢复到没有原 Keystore 密钥的设备后，凭证无法解密时会明确提示重新添加。

## 设置阶段验证记录

- `git diff --check` 通过；网络 XML 可解析；applicationId、播放器及现有 MusicSource 枚举没有修改。
- 新增 `NavidromeProtocolTest` 共 9 项，覆盖地址规范化、反向代理路径编码、非法地址、token/参数、响应校验、鉴权错误脱敏、错误码、回环 HTTP GET 及 HTTP 401。测试仅使用虚构凭证与本机回环服务。
- 尝试执行：`GRADLE_USER_HOME=/data/tmp/moli-music-gradle bash gradlew :app:compileDebugKotlin :app:testDebugUnitTest --no-daemon`。
- 当前会话禁止建立网络 socket，下载 Gradle 9.7.1 时出现 `java.net.SocketException: Operation not permitted`；因此 Kotlin/Android 编译与上述测试尚未运行，不能标为通过。
- 未编译 APK，未连接真实用户服务器；设备端 UI、Keystore 落盘及真实 Navidrome 验收仍待可构建环境验证。

## Navidrome 浏览与播放阶段

本阶段复用设置页的玻璃背景、字号、颜色、按钮与 SongRow 列表。现有圆钮以平台登录账号和插件为切换单位，不能直接表示多个独立服务器实例，因此采用上述独立浏览入口；没有将服务器伪装成插件或覆盖已有平台选择。

- 音乐文件夹：`getMusicFolders.view`，可选全部或指定文件夹。
- 艺人：`getArtists.view`，选择艺人后通过 `getArtist.view` 查看其专辑。
- 专辑：`getAlbumList2.view`，每页 50 条并可加载更多；`getAlbum.view` 展示专辑歌曲。
- 搜索：`search3.view` 同时返回艺人、专辑、歌曲，支持分页；有加载、空结果、错误和重试状态。
- 封面：`getCoverArt.view?id=...`，交给现有 Coil 图片加载；适用歌曲与专辑封面、服务器提供的艺人封面。
- 播放：点击歌曲将当前已加载歌曲列表交给 `PlayerController.playQueue`；选中队列项经 `RemoteMusicRepository.resolvePlayback` 转入 `NavidromeRepository`，调用 `getSong.view` 并生成 `stream.view?id=...`，再沿现有 MediaItem → ExoPlayer → PlaybackService 播放。
- 下一首、上一首、后台播放、系统通知及播放错误恢复复用原有控制器。未新建播放器。Navidrome 每次选歌重新取当前凭证解析，不复用旧队列里的直链；恢复会话仍沿用现有剥离流 URL 的存储逻辑。
- 所有 API、封面和流 URL 共用与 ping 相同的 token 鉴权生成器：`u/t/s/v/c/f`；随机 salt，不使用 `p`，不把密码放入 URL、日志或歌曲元数据。新代码不记录鉴权 URL，也不回显服务器原始错误正文。
- 新增 `MusicSource.NAVIDROME` 和带默认值的 `Song.dataSourceId`；歌曲 stableKey、数值 ID、队列和聆听身份按服务器实例区分，避免不同服务器同一歌曲 ID 相撞。账号标识仅保留用户名的 SHA-256 摘要，不包含密码。
- 加载和解析在 IO 上执行；导航取消旧请求并用版本号防止旧响应覆盖新页面。离开浏览页面只取消浏览请求，不停止现有播放器。
- 收藏/歌单写操作不在本阶段实现，浏览列表隐藏这类操作。其余音源的枚举分支只补充兼容行为。

本阶段仅做静态源码审阅与 `git diff --check`，未运行 Docker、测试或编译，未生成 APK，也未连接真实用户服务器或宣称已完成设备出声实测。

本阶段改动文件：

- `app/src/main/java/com/songguomusic/app/data/model/Models.kt`
- `app/src/main/java/com/songguomusic/app/data/prefs/PlaybackSessionRepository.kt`
- `app/src/main/java/com/songguomusic/app/data/remote/RemoteMusicRepository.kt`
- `app/src/main/java/com/songguomusic/app/data/repository/LyricsRepository.kt`
- `app/src/main/java/com/songguomusic/app/data/sources/MusicSourceProtocol.kt`
- `app/src/main/java/com/songguomusic/app/data/sources/NavidromeRepository.kt`
- `app/src/main/java/com/songguomusic/app/player/PlayerController.kt`
- `app/src/main/java/com/songguomusic/app/player/history/HistoryReplayEngine.kt`
- `app/src/main/java/com/songguomusic/app/ui/components/MusicSourceMark.kt`
- `app/src/main/java/com/songguomusic/app/ui/components/PlatformVisuals.kt`
- `app/src/main/java/com/songguomusic/app/ui/screens/mine/HomeAccountsPopup.kt`
- `app/src/main/java/com/songguomusic/app/ui/screens/mine/MineViewModel.kt`
- `app/src/main/java/com/songguomusic/app/ui/screens/search/SearchScreen.kt`
- `app/src/main/java/com/songguomusic/app/ui/screens/settings/MusicDataSourcesSection.kt`
- `app/src/main/java/com/songguomusic/app/ui/screens/settings/MusicDataSourcesViewModel.kt`
- `app/src/main/java/com/songguomusic/app/ui/screens/settings/NavidromeBrowserSection.kt`
- `app/src/main/java/com/songguomusic/app/ui/screens/settings/NavidromeBrowserViewModel.kt`
- `app/src/main/java/com/songguomusic/app/ui/screens/settings/SettingsScreen.kt`
- `docs/MUSIC_DATA_SOURCES.md`

## 本地端到端验证（2026-12-09）

以下为 构建主机 在本机普通 shell 完成的验证记录，补充前述阶段尚未编译、测试的记录。本次沙箱无网，未重新运行 Gradle、Docker 或联网验证。测试实例已停止并删除；测试地址仅用于本地验证，不进入仓库。本节不记录任何实际服务器地址、用户名、密码或 token。

### 方法

在本机用 Docker 启动 Navidrome 0.65.0 测试实例，放入两首 SoundHelix 示例音频：`SoundHelix-Song-1`、`SoundHelix-Song-2`，专辑为 `[Unknown Album]`，艺人为 `SoundHelix`。使用与 App 完全相同的 Subsonic token 鉴权逐个调用接口：`u`、`t=md5(密码+salt)`、`s=随机 salt`、`v=1.16.1`、`c=MoliMusic`、`f=json`，不记录实际鉴权值。

### 结果

所有下列预期结果均通过（包括无封面和错误密码的失败响应验证）：

| 接口 / 场景 | 验证结果 |
| --- | --- |
| `ping` | `status=ok`、`version=1.16.1`、`type=navidrome`、`openSubsonic=true` |
| `getMusicFolders` | 返回 `Music Library` |
| `getArtists` | 返回 `SoundHelix` |
| `getAlbumList2(newest)` | 返回 `[Unknown Album]`，2 首，`duration=798`、`year=2009`、`genre=Electronic` |
| `search3(SoundHelix)` | 返回同一艺人和专辑 |
| `getAlbum` / `getSong` | HTTP 200，`status=ok` |
| `getCoverArt`：最初 MP3 无内嵌封面 | 返回 JSON `failed` |
| `getCoverArt`：音乐目录加入 `folder.jpg` 并重启重扫 | 图片为 JPEG、600×600、78714 字节；接口返回 HTTP 200、`image/jpeg`、78714 字节 |
| `stream.view` | HTTP 200、`audio/mpeg`、8945229 字节，内容以 `ID3` 开头 |
| 错误密码调用 `ping` | `status=failed`，error code 40，`Wrong username or password`；对应 App 应提示“鉴权失败” |

### 编译、单元测试与验证局限

编译与测试已在普通 shell 完成（沙箱无网）：

- `./gradlew :app:assembleDebug`：`BUILD SUCCESSFUL`，耗时 4m18s。Debug APK 位于 `/data/workspace/Moli-Music/app/build/outputs/apk/debug/app-debug.apk`，大小 41M。
- `./gradlew :app:testDebugUnitTest`：25 个测试全部通过，0 失败，其中 `NavidromeProtocolTest` 为 9 个测试。

本次端到端验证只覆盖服务器端 API 与音频流。由于无可用设备，尚未在真机或模拟器上验证 App 内点歌出声。播放链经代码与单元测试验证：点歌 → `PlayerController` 队列 → `RemoteMusicRepository.resolvePlayback` → `getSong` + `stream.view` → `MediaItem` → `ExoPlayer`。

## 第二轮：Navidrome 同级音源接入

上一版已由测试人员在真机确认添加、连通和播放。本轮在此基础上扩展以下入口，保留设置中的管理与浏览入口：

- 右下角音源圆钮 `MusicSourceSwitcher`：已添加源按名称分别列出；无源时进入“设置 → 音乐数据源”。选择保存为 `navidrome:<实例 ID>`，只影响浏览，不停止或重建当前播放队列。
- 首页、搜索、音乐库：选中 Navidrome 后直接呈现该实例的原生浏览内容，复用既有液态玻璃组件、`RecommendationStrip`、`SongRow` 和 `NavidromeBrowserSection`。艺人、专辑、搜索结果及歌单中的歌曲共用原播放队列，支持上下首；不需要绕到设置才能听歌。
- 每日推荐：`getAlbumList2(type=newest)` → `getAlbum`，再加入 `getRandomSongs`。私人雷达：`getStarred2` 的收藏歌曲 + `getAlbumList2(type=frequent)` → `getAlbum` + `getRandomSongs`。两者按真实歌曲 ID 去重，最多 30 首；空库保持为空，失败显示原因，不填入虚构歌曲。此映射对应原网易云独立的每日推荐与私人雷达数据集合，不宣称服务器提供了网易云推荐算法。卡片和详情共用当前实例的内存快照。
- 歌单：`getPlaylists` / `getPlaylist` 读取；歌曲行菜单及播放页歌单选择器使用 `updatePlaylist(songIdToAdd)` 添加歌曲，写入权限由服务器检查。
- 收藏：`getStarred2` / `star` / `unstar`，与播放页和列表红心同步；账号或源配置变化时清理旧红心缓存。写入和播放校验歌曲所属账号，避免对旧队列使用切换后的账号。
- 歌手、专辑：`NavidromeCatalogProvider` 接入既有 `MusicCatalogRepository`，播放页歌手链接、专辑菜单走 `getArtist` / `getAlbum`；目录引用按服务器、账号摘要和真实资源 ID 隔离，避免同 ID 跨源混用。
- 播放页歌手下显示真实 `getSong` 字段：`sampleRate`、`bitRate`、`suffix`、`size`。例如 `44.1kHz·192kbps·MP3·2.96M`；缺哪个省略哪个，全缺不留空行，不编造 SQ 或采样率。网易云现有播放响应的真实 `br/size/type` 同样映射；其他平台仅有标称码率时不拿来充当真实文件参数。

本轮只做静态检查与新增模拟测试代码，按要求没有运行 Gradle、Docker 或联网命令；没有执行新测试，也未编译本轮 APK。因此上一节 25 个测试通过及 APK 结果仅属于上一版，不代表本轮已编译或已完成真机验收。新增测试覆盖实例选择、推荐模拟响应、音频字段缺失与格式、目录实例/账号隔离。

# 音乐数据源：设置与连通性检测

Codex 本阶段实现范围：设置 → 音乐数据源 → Navidrome (Subsonic)。暂未接入曲库浏览、搜索、圆钮选择或播放。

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

## 验证记录

- `git diff --check` 通过；网络 XML 可解析；applicationId、播放器及现有 MusicSource 枚举没有修改。
- 新增 `NavidromeProtocolTest` 共 9 项，覆盖地址规范化、反向代理路径编码、非法地址、token/参数、响应校验、鉴权错误脱敏、错误码、回环 HTTP GET 及 HTTP 401。测试仅使用虚构凭证与本机回环服务。
- 尝试执行：`GRADLE_USER_HOME=/data/tmp/moli-music-gradle bash gradlew :app:compileDebugKotlin :app:testDebugUnitTest --no-daemon`。
- 当前会话禁止建立网络 socket，下载 Gradle 9.7.1 时出现 `java.net.SocketException: Operation not permitted`；因此 Kotlin/Android 编译与上述测试尚未运行，不能标为通过。
- 未编译 APK，未连接真实用户服务器；设备端 UI、Keystore 落盘及真实 Navidrome 验收仍待可构建环境验证。

# Moli Music 改名记录

Codex 基于提交 `15ad667cef03fe04cc20c7ed10c3b5b0a7add03b` 完成第一阶段用户可见名称替换。

应用显示名、权限提示、设置版本名/使用声明/字体预览、备份错误提示及导出文件名、历史回听提示、封面保存目录与提示、更新安装提示与本地 APK 文件名、登录设备显示名、沉浸页标题、Gradle 项目名及 README 已改为 Moli Music。README 已补充上游 fork 说明。

applicationId 仍为 `com.songguomusic.app`，LICENSE 与全部第三方许可文件保持原样；THIRD_PARTY_NOTICES.md 仅替换当前产品名，Mineradio/MyGo/Backdrop 等归属与历史适配声明保留。

## 残留检查

使用 GNU grep 对 Git 跟踪文件逐行检查原中文名称及两个旧英文名称（大小写敏感）。记录文件自身不计入初次扫描。

初次扫描共 267 行，涉及 83 个文件；完整逐行结果保存于 `/tmp/Moli-Music-branding-grep.txt`。

保留项及原因：

- README 中上游仓库名：保留 fork 来源。
- 第三方许可/适配声明、源码归属注释：保留历史版权和来源。
- Application 类名、主题名、WebView 桥、日志/追踪标记、构建开关：内部实现标识，不是产品显示名。
- 备份魔数、歌曲相关枚举/字段、接口协议值：保留数据及协议兼容性。
- 上游更新仓库 URL、发布 APK 路径与 User-Agent：本阶段不迁移更新基础设施或修改签名校验；这些仍指向上游，后续正式发布前需单独配置 fork 的更新渠道。
- 图标/颜色注释中的中文原名及 baseline profile 注释：描述现有松果图案或历史构建来源，不是应用显示名。

## 检查范围

已核对改名 diff、applicationId、许可证与第三方归属保留情况；未添加真实服务器地址或账号密码。未编译 APK，未 push。

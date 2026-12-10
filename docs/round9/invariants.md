# 第九轮不变量审计

基线 `9328a1a`。此文把**可局部证明的性质**与**需要环境前提的性质**区分开。性质测试是有限反例搜索，不是全局形式化证明。Android/GPU/服务器和所有业务行为的完整语义不变量尚不能宣称已经穷尽；此项为部分完成。

静态范围：`app/src/main/java` 全部 Kotlin 文件；`tools/invariant_inventory.py` 枚举前置检查、`!!`、范围、索引、线程、资源释放和协程所有权，逐个位置见 [invariant-sites.md](invariant-sites.md)。正则枚举可能包含重复项、注释上下文和误报，也会遗漏跨函数语义；每行是审查义务，不能把存在 `check` 当作不会崩溃的证明。

## 数据与身份

| 编号 | 不变量/前提 | 证明思路与代码保障 | 反例、搜索方法、实际边界 |
|---|---|---|---|
| D1 | Navidrome catalog 标识能还原源、账号和远端 ID | `navidromeCatalogId` 对三个 UTF-8 字段分别 Base64url，再以该字母表之外的 `.` 分隔；`decodeNavidromeCatalogId` 要求恰好三个非空分量。编码/解码互逆，分隔无歧义 | 空字段不在定义域；随机 Unicode、斜线、句点已测。错误 Base64 要走调用端错误路径 |
| D2 | 不同源或不同账号不共享 catalog 缓存 | 三元组字符串编码具有单射性；owner 来源是账号/服务配置的 SHA-256 | 哈希绝对无碰撞无法证明；生日攻击或将摘要函数换成恒定值可构造反例；测试仅证明抽样未冲突 |
| D3 | 远端歌曲本地 Long ID 不是全局唯一证明 | `navidromeLocalId` 使用 SHA-256 的 63 位 | 鸽巢原理可证存在碰撞；`stableKey` 还带源和远端 ID；仅以 Long 为 Lazy key 的列表仍需碰撞测试 |
| D4 | 源选择 key 不把地址当身份 | `normalizeSourceSwitcherSelection`/`browsingNavidromeId` 验证前缀与源 ID；不能当 builtin/plugin | 随机合法 UUID、空 ID、包含 `/` 和 URL 的输入；仍需持久化到 DataStore 的设备集成验证 |
| D5 | 艺人列表使用 ID3 `getArtists`，而非文件目录 API | `navidromeArtistRecords` 只有一个请求分支，folder 作为 `musicFolderId`；真实 repository 调用该函数 | 随机多分组响应与服务器 ID 保序已测；不支持该接口的服务器抛出缺数据错误；未测真实服务 |
| D6 | 艺人详情和专辑请求使用远端 ID | `getArtist(id)`/`getAlbum(id)` 直接传给 Subsonic 参数；catalog 解码取第三分量 | 搜索 ID 为空、服务器返回错误专辑是反例；用伪造接口响应测试，当前详情端到端未测 |
| D7 | 推荐只能来自服务器返回且 ID 非空的记录 | `navidromeRecommendationRecords` 合并 ID3 专辑/收藏/随机记录；过滤空 ID、distinctBy ID、take 30/35 | 随机重复/缺 ID/乱完成顺序已测；保留第一次出现的元数据，服务器 ID 复用会破坏身份语义 |
| D8 | 并行推荐读取有界且保持优先次序 | 专辑 `take(5)`；每个 ID 一个 async，awaitAll 返回输入顺序；先收藏、再专辑、再发现 | coroutineScope 子任务失败取消兄弟；已用 yield 扰乱完成顺序；若服务器给无限响应，JSON 解析上游仍可能内存过大 |
| D9 | 短暂失败最多执行两次；鉴权、格式、取消不重试 | `withNavidromeRetry` 单层 catch，仅第二次调用没有新的 catch；取消先抛出 | 500 轮异常类型/次数组合；不能保证字符串分类永远对应所有服务器错误，HTTP 新错误文案是反例 |
| D10 | 音频行只展示真实正数，采样率无效时 fallback | `navidromeAudioFields` 接受有限正数的 sampleRate，否则 samplingRate；`audioFileInfo` 再过滤字段，不读名义播放档位 | NaN/Infinity/零/负数/空字符串随机组合已测；科学计数法是允许的数值格式 |
| D11 | QQ 歌单文件 ID 与歌曲 MID 分离，时长单位为毫秒 | `parseQqCatalogSong` 与 provider 的 metadata 校验；已有真实拦截器测试校验请求和身份不变；增加随机字段回归 | 同名同数值 ID 但 MID 冲突必须拒绝；在线鉴权、VIP 和服务变化无法纯函数证明 |
| D12 | 酷狗本地资料可含 Unicode/分隔符，网络 Cookie 不包含资料字段 | QR/session 编解码与请求白名单；已有拦截器测试和随机资料回归 | 遗留无转义 `;` 无法区分原始分隔符；按格式版本测试；真实扫码/续期未测 |
| D13 | 音质行的当前值与枚举一一对应 | `navidromeQualityLabel` exhaustive when、UI 实际使用；从存储读取有 ORIGINAL fallback | UI 保持原档位设计；“SQ”标签不能数学保证服务端返回无损，当前服务端 transcode cap 为 320kbps，需服务端实际媒体信息核验 |

## 缓存、并发、线程

| 编号 | 不变量/前提 | 证明思路与代码保障 | 反例、搜索方法、实际边界 |
|---|---|---|---|
| C1 | 同账号/集合/日期的已成功推荐被复用 | `DailyRecommendationCache` 固定 32 个 Mutex；相同 key 必落同一锁；读-判定-取数-写入全在临界区，第二个请求必看到首个成功写入 | 前提：磁盘 write 持久化且 read 能读回。随机并发 2–29 请求已测。无缓存写权限时不能保证只请求一次 |
| C2 | 失败、取消和空库不污染当日答案 | fetch 返回后才判断非空并写；异常路径无写语句；Mutex finally 解锁 | 300 轮失败后恢复已测；磁盘写途中掉电需底层原子文件支持 |
| C3 | 不同账号、DAILY/RADAR 不混缓存 | key 包含 owner 和 collection；实际读写还带 owner/collection；快照包含请求开始时的本地日期 | 跨午夜排队请求可返回请求开始时那天的数据；时区变化/系统时钟回拨/force 并发需设备搜索 |
| C4 | 清零后保留的 Coil loader 仍能写 | `AdjustableArtworkDiskCache.clear` 按顺序 clear/shutdown/build，外部 wrapper 身份不变 | 300 轮 clear/resize/write/read 已测；**clear 与尚未 commit 的 editor 并发不保证**，可 barrier 控制 clear 卡在编辑中构造反例 |
| C5 | 缓存大小统计不在 UI 线程算 | Settings 的私有 suspend 入口统一调用 `readCacheStatsOffMainThread` → Dispatchers.IO，两个 UI 调用都经过该入口 | 300 轮断言执行线程不同于调用线程；其他地方若直接调用公开 `artworkCacheStats` 仍需调用图审查；注解本身不强制线程 |
| C6 | 签名/盐轮换不改变同资源 cache key，账号/音质/源仍隔离 | `subsonicResourceCacheKey` 去短期认证参数，保留源/账号/资源和转码参数；随机回归 | 未知第三方签名参数不能盲删；signed 非 Subsonic URL 应保留；真实下载重建缓存未测 |
| C7 | 调整容量在 512–4096MB，字节计算不溢出 | configure coerceIn 后 Long 乘法；上界 4096×1024² 小于 Long.MAX_VALUE | 构造函数 initialCapacityMb 没有同样归一化，外部若传负值可触发底层 require；生产调用来自已归一化设置 |
| C8 | 推荐锁的数量不随账户数量增长 | 数组固定为 32；非负 hash % 32 总在 0..31，包括 Int.MIN_VALUE | 哈希撞槽会串行不同账户，影响延迟但不影响数据隔离；无公平调度保证 |
| C9 | artwork Decode/Palette/派生计算不能阻塞主线程 | Coil 原生 decode 调度；`HomeFlowBackgroundSurface` 使用 Dispatchers.IO，player 派生使用 Default，mosaic create/restore 是 suspend IO | **调用路径的结构成立，主线程实测未测得**。drawable.toBitmap 及 GPU 上传/驱动都可能卡；Perfetto 查 decode、upload 和主线程片段 |
| C10 | 启停/取消后旧任务不覆盖新 owner | home/plugin 准备使用 key、revision、generation 和 ensureActive；相关代码位置见附录 | 需要状态机模型遍历 START/STOP、账号改动、响应延迟、取消恢复；不能由单个 ensureActive 推出所有调用者安全 |

## 几何、主题与生命周期

| 编号 | 不变量/前提 | 证明思路与代码保障 | 反例、搜索方法、实际边界 |
|---|---|---|---|
| U1 | 图标关键像素处于 adaptive 66dp 安全圆 | 生成器统一从第七版母图提取标记、53.5% 目标框；像素测试检查所有 alpha≥128 点到中心半径≤33/108，旋转不改变欧氏范数 | 每个密度随机 50 旋转；低透明抗锯齿边缘可在安全圆外；OEM 非标准裁剪和视差真机待验 |
| U2 | 图标背景满覆盖，无旧版透明大白边 | 生成器先不透明奶油色填满，再绘原图背景；测试每个背景像素 alpha=255；方/圆中心像素相同 | 早期属性反例发现原图透明角，现已修；桌面图标视觉是否“刚好”仍是用户真机验收 |
| U3 | `uiMode` 切换不丢 Activity/Compose/已解码封面/GraphicsLayer | Manifest 只接管 uiMode；ComponentActivity 的 onConfigurationChanged 更新 Compose 配置；MainActivity 不 setContent、不 recreate；色系直接读当前系统模式 | **生命周期推理，不是已复现白闪修复证明**。进程被系统杀死、厂商强制重建是反例；设备测试断言 Activity 引用不变并采样屏幕 |
| U4 | 原生窗口/Compose 根始终有对应的非透明主题底色 | light/night resources 和 `windowBackgroundArgb` 一致；onCreate/config 同步设置不透明 ColorDrawable；根 Box 背景随主题更新 | 2000 随机反转验证颜色；不能证明 SurfaceFlinger、截图漏采间隙无白帧，需连续屏幕录制/Perfetto |
| U5 | 浅色毛玻璃白度保留第八轮唯一参数 | `frostedTint(true)`=#E0E4E8@.26；深色=#303640@.32；无主题动画中间白色；theme provider 传播同一配置 | property 检查通道和 alpha；临时无 source 时使用同一 tint-only 回退，但 GPU 实际采样仍待真机 |
| U6 | 毛玻璃不得采集自身前景、不得递归重录自身 | `GlassBackgroundSurface` 背景 sibling 捕获，consumer 取 backgroundOnly；mapping/commands 缓存，geometry 变才录制 | Source/consumer 被错误重挂到同一 layer 是反例；CPU 调用栈及 GPU frame trace 未测得 |
| U7 | 抽屉返回几何应有限且尺寸正 | `AccountCardTravel.sample` 的边界返回、centered 对正尺寸截断；500 轮×12 次目标变化×60 中间帧反例搜索 | 几何属性通过**不能证明 Android Path/focus/back/Compose 不崩**；非有限外部坐标、旋转改布局、focus 子树被删除仍需设备栈；未据猜测修改关闭逻辑 |
| U8 | coerceIn 的 upper 必≥lower | 每个附录范围点是独立前提；有些通过 size.coerceAtLeast/valid() 保证 | Kotlin 对反向范围会抛异常；生成负尺寸、零尺寸、NaN、过冲、重测量中断逐点搜索；全项目该前提未全证 |
| U9 | 弹层 Back 只作用于当前 session/revision | Root host 用 revision 检查、令牌 backBinding 和手势 lease 撤销 | 嵌套子面板在 commit 同帧切换账户可构造竞态序列；实际 ^ 崩溃栈缺失，不能宣称已修 |
| U10 | 释放的 GraphicsLayer/Bitmap/EGL 对象不能再使用 | rememberGraphicsLayer 生命周期、isReleased/isRecycled 检查、onDispose/release，见逐点附录 | 检查到使用之间若跨线程可被释放；清屏时边 draw 边销毁的栅栏测试、HWUI trace 尚未执行 |
| U11 | 可见运动跟随系统当前显示帧，无固定 14/20/30Hz 门槛 | 可见的 Compose 循环直接 withFrameNanos，EGL 使用已有 display pacer；window 不强制最快 mode；selector 保留有效 current | 1000 轮随机模式选择测试；系统省电/温控/驱动降频均能使实际不满帧，**不能据此保证满帧或 100 倍** |
| U12 | 装饰相位读在 draw，不让列表逐帧重组 | HomeFlow/halo/queue/timeline 使用 FloatState 在 draw 中读，派生不变几何用 drawWithCache；列表已有稳定 key/contentType 和 remember 搜索结果 | **全量重组实测未测得**；同一个 Flow 每帧发全表新对象或 viewport 状态上提可违反，需要 composition tracing |
| U13 | 关窗后不再持有高刷 vote/监听 | controller stop 撤 listener/callback、恢复它自己写入且未被别人改写的 window/view 值；lease stop/removeCallbacks | window root 转移、detach 和最后一帧同时发生，需随机生命周期 UI 测试；当前只有 selector 纯测试 |
| U14 | 生命周期之外停止装饰循环且保留 phase | effect key 含 active/lifecycle/focus；repeatOnLifecycle；动画取消不重置 FloatState | 中途 Activity 重建会失去非 saveable phase；本轮仅 uiMode 免重建，不承诺旋转/进程死亡保留 |
| U15 | `!!` 和索引依赖先验非空/范围，不是保障 | 逐点附录列出了所有扫描到的断言和变量索引；例如 daily snapshot 非空检查后解引用 | 向前检查与读取之间可变状态改变、空列表并发替换均可能反例；未将每个点逐条形式化证明，明确属于剩余工作 |

## 其他持久化与播放约束

| 编号 | 不变量/前提 | 证明思路与代码保障 | 反例搜索与状态 |
|---|---|---|---|
| P1 | 旧设置迁移幂等，不覆盖用户自定义视觉值 | `EmilyVisualSettings.fromStored/normalized/toStored`；已有旧 schema 用例，新增随机 round-trip | 允许值域之外被 clamp 是预期；损坏 JSON、未来 schema、旧完整 preset 组合继续搜索 |
| P2 | 更新按版本名三元组排序，不受上游 versionCode 干扰 | `UpdatePolicy` 数值 rank；随机三元组同字典序比较 | 超大数字/额外后缀不在发布版本输入域；不创建 Release、不改更新源 |
| P3 | 试听/队列 metadata 不允许替换歌曲身份 | provider 校验 MID/ID，保持 stableKey；现有 QQ 网络拦截器回归 | 真实 URL 过期、源被删除、会员权限改变需集成测试；本轮不动淡入淡出 |
| P4 | 听歌事件记账不能跨源重复或负增长 | `ListeningEventReducer` 的 checkpoint/revision 和历史测试；随机连续采样/跨午夜/重复 input sequence 时间守恒已测，已有固定回归保留 | 随机 seek/暂停/恢复/崩溃重启序列尚未转换完，属于“所有历史 bug 属性化”未完成部分 |
| P5 | cache/媒体持久化写入的崩溃一致性 | 各缓存的原子 rename/journal 和 Room 事务边界 | 掉电/磁盘满/权限变化不能从单进程顺序测试证明；需 I/O fault injection 和进程强杀 |
| P6 | 所有功能真实可用且 UI 原设计不变 | 本轮只改主题颜色、图标资源、数据流/缓存和帧调度；未添加产品空入口 | 网络、厂商媒体栈、WebView 和 GPU 版本组合无法本地证明；必须真机验收，不把 JVM 通过当作可用性保证 |

## 证明/搜索执行规则

1. 先写定义域和 oracle，再固定 seed 随机生成；失败保留 seed/iteration/栈，不能改断言掩盖生产反例。
2. 几何必须扩展到零尺寸、NaN、旋转、关闭中换目标，但异常输入是否允许由调用图决定。当前 AccountTravel 测试覆盖正常布局中的中断/换目标，不声称任意 float 输入安全。
3. 图形和生命周期性质必须运行 Android 测试/连续视频/Perfetto；截图采样可能漏掉中间帧，零白截图不是“证明无白闪”。
4. 附录的所有行仍需逐条调用图和资源所有权复核；此次完成分域审计与反例方法，尚未完成整个应用的形式化建模。

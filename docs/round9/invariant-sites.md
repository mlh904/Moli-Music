# 静态不变量核查点（第九轮）

由 tools/invariant_inventory.py 生成。每行是一个需要证明或搜索反例的代码位置，不等于已证明。语义不变量无法靠正则完备枚举；分类证明与局限见 invariants.md。生成后修改文件须重新运行。

| 位置 | 条件类型 | 对应保障或依赖 |
|---|---|---|
| app/src/main/java/com/songguomusic/app/SongguoMusicApp.kt:43 | 协程所有权 | `CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {` |
| app/src/main/java/com/songguomusic/app/WindowRefreshRateController.kt:75 | 索引前提 | `else owners[view]?.let { tokens ->` |
| app/src/main/java/com/songguomusic/app/WindowRefreshRateController.kt:86 | 索引前提 | `if (owners[owner]?.isNotEmpty() == true) return true` |
| app/src/main/java/com/songguomusic/app/WindowRefreshRateController.kt:92 | 索引前提 | `fun owns(view: View): Boolean = owners[view]?.isNotEmpty() == true` |
| app/src/main/java/com/songguomusic/app/WindowRefreshRateController.kt:267 | 资源生命周期 | `DisposableEffect(view) {` |
| app/src/main/java/com/songguomusic/app/WindowRefreshRateController.kt:292 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/WindowRefreshRateController.kt:315 | 资源生命周期 | `DisposableEffect(root, window, lifecycleOwner) {` |
| app/src/main/java/com/songguomusic/app/WindowRefreshRateController.kt:332 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/data/backup/BackupCodec.kt:55 | 前置条件/失败分支 | `require(password.size <= MAX_PASSWORD_LENGTH &&` |
| app/src/main/java/com/songguomusic/app/data/backup/BackupCodec.kt:73 | 前置条件/失败分支 | `require(it.size <= MAX_BYTES - 52) { "数据过大，暂不能生成备份" }` |
| app/src/main/java/com/songguomusic/app/data/backup/BackupCodec.kt:91 | 前置条件/失败分支 | `require(bytes.size in 52..MAX_BYTES) { "不是有效的Moli Music备份文件" }` |
| app/src/main/java/com/songguomusic/app/data/backup/BackupCodec.kt:98 | 前置条件/失败分支 | `require(format != 0) {` |
| app/src/main/java/com/songguomusic/app/data/backup/BackupCodec.kt:106 | 前置条件/失败分支 | `catch (_: java.security.GeneralSecurityException) { error("密码不正确或备份文件已损坏") }` |
| app/src/main/java/com/songguomusic/app/data/backup/BackupCodec.kt:118 | 前置条件/失败分支 | `require(it.format == format) { "请更新Moli Music后恢复此备份格式" }` |
| app/src/main/java/com/songguomusic/app/data/backup/BackupCodec.kt:126 | 前置条件/失败分支 | `require(backup.format in 1..3) { "请更新Moli Music后处理此备份格式" }` |
| app/src/main/java/com/songguomusic/app/data/backup/BackupCodec.kt:127 | 前置条件/失败分支 | `require((backup.format == 1 && backup.listeningRecords == null) \|\|` |
| app/src/main/java/com/songguomusic/app/data/backup/BackupCodec.kt:129 | 前置条件/失败分支 | `require(backup.format == 1 \|\| backup.listeningRecords?.state?.migrationCompleted == true) {` |
| app/src/main/java/com/songguomusic/app/data/backup/BackupCodec.kt:132 | 前置条件/失败分支 | `require((backup.format < 3 && backup.musicArchive == null) \|\|` |
| app/src/main/java/com/songguomusic/app/data/backup/BackupCodec.kt:143 | 前置条件/失败分支 | `require(output.size() + count <= MAX_BYTES) { "备份文件过大" }` |
| app/src/main/java/com/songguomusic/app/data/backup/BackupCodec.kt:154 | 前置条件/失败分支 | `require(++count <= limit) { "备份数据超过安全容量，未省略任何记录" }` |
| app/src/main/java/com/songguomusic/app/data/backup/BackupCodec.kt:160 | 前置条件/失败分支 | `require(count <= limit) { "备份数据超过安全容量，未省略任何记录" }` |
| app/src/main/java/com/songguomusic/app/data/backup/BackupCodec.kt:161 | 索引前提 | `strings?.let { for (index in offset until offset + length) it.accept(bytes[index].toInt() and 255) }` |
| app/src/main/java/com/songguomusic/app/data/backup/BackupCodec.kt:172 | 前置条件/失败分支 | `count++; require(count <= limit) { "备份解压数据超过安全容量" }` |
| app/src/main/java/com/songguomusic/app/data/backup/BackupCodec.kt:178 | 前置条件/失败分支 | `count += it; require(count <= limit) { "备份解压数据超过安全容量" }` |
| app/src/main/java/com/songguomusic/app/data/backup/BackupCodec.kt:179 | 索引前提 | `for (index in offset until offset + it) strings.accept(bytes[index].toInt() and 255)` |
| app/src/main/java/com/songguomusic/app/data/backup/BackupCodec.kt:194 | 前置条件/失败分支 | `require(++bytes <= MAX_STRING_BYTES) { "单项备份字段超过安全容量，未修改当前数据" }` |
| app/src/main/java/com/songguomusic/app/data/backup/BackupInstaller.kt:24 | 前置条件/失败分支 | `check(file.parentFile!!.isDirectory \|\| file.parentFile!!.mkdirs())` |
| app/src/main/java/com/songguomusic/app/data/backup/BackupInstaller.kt:24 | 非空断言 | `check(file.parentFile!!.isDirectory \|\| file.parentFile!!.mkdirs())` |
| app/src/main/java/com/songguomusic/app/data/backup/BackupInstaller.kt:34 | 前置条件/失败分支 | `check(File(root, "ready").delete()) { "Cannot finalize restore rollback" }` |
| app/src/main/java/com/songguomusic/app/data/backup/BackupInstaller.kt:50 | 前置条件/失败分支 | `else check(!target.exists() \|\| target.delete())` |
| app/src/main/java/com/songguomusic/app/data/backup/BackupInstaller.kt:53 | 前置条件/失败分支 | `check(File(root, "ready").delete())` |
| app/src/main/java/com/songguomusic/app/data/backup/BackupInstaller.kt:59 | 前置条件/失败分支 | `check(File(root, "ready").delete()) { "Cannot finalize restore rollback" }` |
| app/src/main/java/com/songguomusic/app/data/backup/BackupInstaller.kt:74 | 前置条件/失败分支 | `if (old.exists()) replace(target, old.readBytes()) else check(!target.exists() \|\| target.delete())` |
| app/src/main/java/com/songguomusic/app/data/backup/BackupInstaller.kt:80 | 前置条件/失败分支 | `check(temp.renameTo(target)) { "Cannot replace local data" }` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:71 | 主线程/线程切换 | `private suspend fun captureSnapshot(): SnapshotCapture = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:135 | 主线程/线程切换 | `withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:143 | 前置条件/失败分支 | `check(size > 0) { "备份数据生成失败" }` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:144 | 前置条件/失败分支 | `checkNotNull(context.contentResolver.openOutputStream(uri, "wt")) { "无法写入所选文件" }` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:170 | 主线程/线程切换 | `internal suspend fun inspect(uri: Uri, password: CharArray): LocalBackup = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:171 | 前置条件/失败分支 | `val bytes = checkNotNull(context.contentResolver.openInputStream(uri)) { "无法读取所选文件" }` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:180 | 主线程/线程切换 | `withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:183 | 前置条件/失败分支 | `check(!File(root, "ready").exists()) { "已有待恢复数据，请先重启应用" }` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:185 | 前置条件/失败分支 | `check(root.mkdirs())` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:214 | 前置条件/失败分支 | `check(file.parentFile!!.isDirectory \|\| file.parentFile!!.mkdirs())` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:214 | 非空断言 | `check(file.parentFile!!.isDirectory \|\| file.parentFile!!.mkdirs())` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:215 | 协程所有权 | `val job = SupervisorJob()` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:217 | 协程所有权 | `val store = PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + job), produceFile = { file })` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:222 | 前置条件/失败分支 | `check(file.parentFile!!.isDirectory \|\| file.parentFile!!.mkdirs())` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:222 | 非空断言 | `check(file.parentFile!!.isDirectory \|\| file.parentFile!!.mkdirs())` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:235 | 前置条件/失败分支 | `error("隔离恢复数据库版本不兼容")` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:274 | 前置条件/失败分支 | `require(value.isFinite()) { "存在无效的浮点配置项" }` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:278 | 前置条件/失败分支 | `require(value.isFinite()) { "存在无效的浮点配置项" }` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:283 | 前置条件/失败分支 | `require(item is String) { "存在暂不支持的集合元素类型" }` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:289 | 前置条件/失败分支 | `else -> error("存在暂不支持的数据类型")` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:298 | 前置条件/失败分支 | `"float" -> prefs[floatPreferencesKey(key)] = value.value.toFloat().also { require(it.isFinite()) }` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:299 | 前置条件/失败分支 | `"double" -> prefs[doublePreferencesKey(key)] = value.value.toDouble().also { require(it.isFinite()) }` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:302 | 前置条件/失败分支 | `require(items.size <= MAX_STRING_SET_ITEMS) { "备份集合字段超出安全上限" }` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:307 | 前置条件/失败分支 | `require(decoded.size <= MAX_BYTE_ARRAY_BYTES) { "备份二进制字段超出安全上限" }` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:310 | 前置条件/失败分支 | `else -> error("未知备份字段类型")` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:315 | 前置条件/失败分支 | `require(backup.format in 1..3) { "请更新Moli Music后恢复此备份" }` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:317 | 前置条件/失败分支 | `require(backup.preferences.keys == BackupInstaller.stores.toSet()) { "备份数据不完整" }` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:319 | 前置条件/失败分支 | `require(values.size <= 2000)` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:321 | 索引前提 | `val expected = KNOWN_TYPES[store]?.get(name) ?: if (name in KNOWN_STRINGS[store].orEmpty() \|\|` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:324 | 前置条件/失败分支 | `require(name.length in 1..512 && (expected == null \|\| value.type == expected)) { "备份字段类型不兼容" }` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:328 | 前置条件/失败分支 | `require(backup.favorites.size <= 100_000 && backup.playlists.size <= 10_000 && backup.playlistSongs.size <= 200_000 && backup.recent.size <= 100_000)` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:329 | 前置条件/失败分支 | `require(backup.playlists.map { it.id }.distinct().size == backup.playlists.size)` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:330 | 前置条件/失败分支 | `require(backup.favorites.map { it.id }.distinct().size == backup.favorites.size)` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:331 | 前置条件/失败分支 | `require(backup.recent.map { it.id }.distinct().size == backup.recent.size)` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:332 | 前置条件/失败分支 | `require(backup.playlistSongs.map { it.id to it.song }.distinct().size == backup.playlistSongs.size)` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:334 | 前置条件/失败分支 | `require(backup.playlistSongs.all { it.id in ids })` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:335 | 前置条件/失败分支 | `require(backup.playlists.all { it.id > 0 && it.name.length <= 4096 })` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:364 | 前置条件/失败分支 | `old.forEach { LocalDate.parse(it.date); require(it.listenedMs >= 0) { "旧听歌时长不完整" } }` |
| app/src/main/java/com/songguomusic/app/data/backup/LocalBackupRepository.kt:371 | 前置条件/失败分支 | `require(ms >= 0) { "旧听歌时长不完整" }` |
| app/src/main/java/com/songguomusic/app/data/cache/FavoriteSnapshotStore.kt:30 | 索引前提 | `fun lookup(key: String): Boolean? = known[key] ?: if (complete) false else null` |
| app/src/main/java/com/songguomusic/app/data/cache/FavoriteSnapshotStore.kt:53 | 主线程/线程切换 | `suspend fun read(source: String, accountId: String): FavoriteSnapshot? = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/cache/FavoriteSnapshotStore.kt:71 | 主线程/线程切换 | `withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/cache/FavoriteSnapshotStore.kt:94 | 主线程/线程切换 | `suspend fun remove(source: String, accountId: String): Unit = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/cache/MetadataSnapshotFiles.kt:46 | 前置条件/失败分支 | `require(maximumFiles > 0 && maximumBytes > 0 && maximumTotalBytes > 0L)` |
| app/src/main/java/com/songguomusic/app/data/cache/MetadataSnapshotFiles.kt:53 | 主线程/线程切换 | `withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/cache/MetadataSnapshotFiles.kt:89 | 主线程/线程切换 | `): Unit = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/cache/MetadataSnapshotFiles.kt:147 | 主线程/线程切换 | `suspend fun remove(source: String, accountId: String, resourceId: String): Unit = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/cache/PlaylistAndFavoriteCaches.kt:67 | 索引前提 | `if (active.isNotEmpty()) changed[key] = revision` |
| app/src/main/java/com/songguomusic/app/data/cache/PlaylistAndFavoriteCaches.kt:70 | 索引前提 | `fun revisionAt(key: K): Long = changed[key] ?: 0L` |
| app/src/main/java/com/songguomusic/app/data/cache/PlaylistAndFavoriteCaches.kt:100 | 前置条件/失败分支 | `init { require(maximumEntries > 0 && maximumSongs > 0) }` |
| app/src/main/java/com/songguomusic/app/data/cache/PlaylistAndFavoriteCaches.kt:111 | 索引前提 | `state.value[key]?.also { recency[key] = Unit }` |
| app/src/main/java/com/songguomusic/app/data/cache/PlaylistAndFavoriteCaches.kt:126 | 索引前提 | `if (old[key] !== value \|\| !recency.containsKey(key)) recency[key] = Unit` |
| app/src/main/java/com/songguomusic/app/data/cache/PlaylistAndFavoriteCaches.kt:132 | 前置条件/失败分支 | `require(count >= 0) { "Song count must be non-negative" }` |
| app/src/main/java/com/songguomusic/app/data/cache/PlaylistAndFavoriteCaches.kt:133 | 索引前提 | `weights[key] = count` |
| app/src/main/java/com/songguomusic/app/data/cache/PlaylistAndFavoriteCaches.kt:140 | 前置条件/失败分支 | `total -= checkNotNull(weights.remove(oldest)).toLong()` |
| app/src/main/java/com/songguomusic/app/data/cache/PlaylistAndFavoriteCaches.kt:176 | 前置条件/失败分支 | `require(failureBackoffMs >= 0L && maxEntries > 0)` |
| app/src/main/java/com/songguomusic/app/data/cache/PlaylistAndFavoriteCaches.kt:183 | 索引前提 | `failures[key]?.let { throw it.error }` |
| app/src/main/java/com/songguomusic/app/data/cache/PlaylistAndFavoriteCaches.kt:184 | 索引前提 | `running[key] ?: scope.async(start = CoroutineStart.LAZY) { load() }.also { created ->` |
| app/src/main/java/com/songguomusic/app/data/cache/PlaylistAndFavoriteCaches.kt:185 | 索引前提 | `running[key] = created` |
| app/src/main/java/com/songguomusic/app/data/cache/PlaylistAndFavoriteCaches.kt:188 | 索引前提 | `if (running[key] === created) {` |
| app/src/main/java/com/songguomusic/app/data/cache/PlaylistAndFavoriteCaches.kt:191 | 索引前提 | `failures[key] = FailedRead(error, clock())` |
| app/src/main/java/com/songguomusic/app/data/cache/PlaylistAndFavoriteCaches.kt:367 | 主线程/线程切换 | `return withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/cache/PlaylistAndFavoriteCaches.kt:439 | 索引前提 | `fun lookup(key: String): Boolean? = pending[key]?.target ?: confirmed?.lookup(key)` |
| app/src/main/java/com/songguomusic/app/data/cache/PlaylistAndFavoriteCaches.kt:443 | 索引前提 | `pending.forEach { (key, mutation) -> values[key] = mutation.target }` |
| app/src/main/java/com/songguomusic/app/data/cache/PlaylistAndFavoriteCaches.kt:472 | 索引前提 | `} else values[key] = value` |
| app/src/main/java/com/songguomusic/app/data/cache/PlaylistAndFavoriteCaches.kt:480 | 索引前提 | `return Mutation(token(), key, revision, target).also { pending[key] = it }` |
| app/src/main/java/com/songguomusic/app/data/listening/DataStoreListeningLegacySource.kt:34 | 前置条件/失败分支 | `stored.forEach { require(runCatching { LocalDate.parse(it.date) }.isSuccess && it.listenedMs >= 0) { "旧聆听统计日期或时长异常，尚未切换记录存储" } }` |
| app/src/main/java/com/songguomusic/app/data/listening/DataStoreListeningLegacySource.kt:38 | 前置条件/失败分支 | `require(legacyDate.isBlank() \|\| runCatching { LocalDate.parse(legacyDate) }.isSuccess) { "旧聆听统计日期异常，尚未切换记录存储" }` |
| app/src/main/java/com/songguomusic/app/data/listening/DataStoreListeningLegacySource.kt:41 | 前置条件/失败分支 | `require(legacyMs >= 0) { "旧聆听统计时长异常，尚未切换记录存储" }` |
| app/src/main/java/com/songguomusic/app/data/listening/DataStoreListeningLegacySource.kt:50 | 主线程/线程切换 | `withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/listening/DataStoreListeningLegacySource.kt:53 | 前置条件/失败分支 | `file.openRead().use { it.readBytes().toString(Charsets.UTF_8).trim() }.also { require(it.isNotBlank()) }` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningHistoryModels.kt:16 | 前置条件/失败分支 | `require(keyword.length <= 4096) { "查找文字过长" }` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningHistoryModels.kt:17 | 前置条件/失败分支 | `require(from == null \|\| to == null \|\| !from.isAfter(to)) { "结束日期不能早于开始日期" }` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningHistoryModels.kt:22 | 前置条件/失败分支 | `require(normalizedSource == null \|\| normalizedSource in setOf("LOCAL", "PLUGIN") \|\| isOnlineListeningSource(normalizedSource)) { "未知歌曲来源" }` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningHistoryReader.kt:20 | 主线程/线程切换 | `): ListeningHistoryPage = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningHistoryReader.kt:21 | 前置条件/失败分支 | `require(limit in 1..200)` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningHistoryReader.kt:24 | 前置条件/失败分支 | `require(it.query == normalized) { "分页位置不属于当前查找条件" }` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningHistoryReader.kt:25 | 前置条件/失败分支 | `require(it.upperRecordedOrder >= 0 && it.beforeRecordedOrder > 0)` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningHistoryReader.kt:33 | 主线程/线程切换 | `suspend fun event(eventId: String, date: LocalDate? = null): ListeningHistoryEntry? = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningHistoryReader.kt:34 | 前置条件/失败分支 | `require(eventId.isNotBlank())` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningHistoryReader.kt:40 | 主线程/线程切换 | `suspend fun pageFrom(eventId: String, date: LocalDate, limit: Int = 40): ListeningHistoryPage? = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningHistoryReader.kt:41 | 前置条件/失败分支 | `require(limit in 1..200 && eventId.isNotBlank())` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:22 | 前置条件/失败分支 | `require(it.toByteArray(Charsets.UTF_8).size <= MAX_SNAPSHOT_BYTES) { "单次聆听记录过大" }` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:27 | 前置条件/失败分支 | `require(value.toByteArray(Charsets.UTF_8).size <= MAX_SNAPSHOT_BYTES) { "单次聆听记录过大" }` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:36 | 前置条件/失败分支 | `require(value.title.length <= 4096 && value.artist.length <= 4096 && value.album.length <= 4096)` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:53 | 前置条件/失败分支 | `require(records.events.size <= MAX_EVENTS && records.legacyDays.size <= 10_000) { "聆听记录数量超出备份容量" }` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:54 | 前置条件/失败分支 | `require(records.events.map { it.eventId }.toSet().size == records.events.size) { "重复聆听事件" }` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:55 | 前置条件/失败分支 | `require(records.events.all { it.recordedOrder > 0 } && records.events.map { it.recordedOrder }.toSet().size == records.events.size) { "聆听记录顺序不完整" }` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:59 | 前置条件/失败分支 | `require(it.eventId == snapshot.eventId && it.revision == snapshot.revision) { "聆听事件身份或版本不一致" }` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:60 | 前置条件/失败分支 | `require(sanitizeMetadata(it.metadata) == it.metadata) { "聆听记录含不安全的封面地址" }` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:63 | 前置条件/失败分支 | `require(segmentCount <= MAX_SEGMENTS) { "聆听片段数量超出备份容量" }` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:64 | 前置条件/失败分支 | `require(records.legacyDays.map { it.date }.toSet().size == records.legacyDays.size)` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:67 | 前置条件/失败分支 | `require(day.listenedMs >= 0 && day.songKeys.size <= 100_000 && day.songKeys.all { it.length in 1..512 })` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:70 | 前置条件/失败分支 | `require(it.mutationEpoch >= 0)` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:71 | 前置条件/失败分支 | `require(!it.migrationCompleted \|\| it.cutoverEpochMs != null && !it.legacyDeviceScopeId.isNullOrBlank())` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:73 | 前置条件/失败分支 | `require(records.events.isEmpty() && records.legacyDays.isEmpty() \|\| records.state?.migrationCompleted == true) { "聆听记录缺少迁移标记" }` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:77 | 前置条件/失败分支 | `require(value.eventId.length in 1..512 && value.processSessionId.length in 1..512 && value.revision >= 1 && value.listenRuleVersion == 1)` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:78 | 前置条件/失败分支 | `require(value.context.queueItemUid.length in 1..512 && value.context.playbackGeneration >= 0)` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:81 | 前置条件/失败分支 | `require(isOnlineListeningSource(track.source) && track.id.length in 1..512)` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:83 | 前置条件/失败分支 | `is ListeningAccountScope.Online -> scope.source.also { require(scope.userId.length in 1..512) }` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:88 | 前置条件/失败分支 | `require(source == track.source)` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:92 | 前置条件/失败分支 | `require(track.deviceScopeId.length in 1..512 && track.mediaStoreId >= 0 && scope is ListeningAccountScope.Local && scope.deviceScopeId == track.deviceScopeId)` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:96 | 前置条件/失败分支 | `require(value.lastConfirmedAt != null && value.confirmedListenedMs > 0 && value.segments.isNotEmpty())` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:100 | 前置条件/失败分支 | `require(value.endedAt != null && value.endReason != null && value.endedAt == value.lastConfirmedAt)` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:102 | 前置条件/失败分支 | `require(value.endedAt == null && value.endReason == null)` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:104 | 前置条件/失败分支 | `require(value.lastConfirmedAt.monotonicMs >= value.startedAt.monotonicMs)` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:105 | 前置条件/失败分支 | `require(value.durationForRuleMs == null \|\| value.durationForRuleMs > 0)` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:107 | 前置条件/失败分支 | `require(value.thresholdMs == threshold && value.isEffective == (value.confirmedListenedMs >= threshold))` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:111 | 前置条件/失败分支 | `require(segment.ordinal == index && segment.revision in 1..value.revision)` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:112 | 前置条件/失败分支 | `require(segment.listenedMs > 0 && segment.startedAtMonotonicMs >= 0 && segment.endedAtMonotonicMs >= segment.startedAtMonotonicMs)` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:113 | 前置条件/失败分支 | `require(segment.startedAtMonotonicMs >= previousEnd) { "聆听活动片段顺序异常" }` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:115 | 前置条件/失败分支 | `require(segment.endedAtMonotonicMs - segment.startedAtMonotonicMs == segment.listenedMs)` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:116 | 前置条件/失败分支 | `require(Math.subtractExact(segment.endedAtEpochMs, segment.startedAtEpochMs) == segment.listenedMs)` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:119 | 前置条件/失败分支 | `require(LocalDate.parse(segment.date) == instant.atZone(zone).toLocalDate())` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:120 | 前置条件/失败分支 | `require(segment.offsetSeconds == zone.rules.getOffset(instant).totalSeconds)` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:121 | 前置条件/失败分支 | `require(segment.startPositionMs == null \|\| segment.startPositionMs >= 0)` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:122 | 前置条件/失败分支 | `require(segment.endPositionMs == null \|\| segment.endPositionMs >= 0)` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:125 | 前置条件/失败分支 | `require(total == value.confirmedListenedMs && value.firstActivityDate == value.segments.first().date)` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:127 | 前置条件/失败分支 | `require(value.lastConfirmedAt == ListeningTime(last.endedAtMonotonicMs, last.endedAtEpochMs, last.zoneId))` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:128 | 前置条件/失败分支 | `require(value.hasTrialPlayback == value.segments.any { it.isTrial })` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:129 | 前置条件/失败分支 | `value.uncertainIntervals.forEach { require(it.startMonotonicMs >= 0 && it.endMonotonicMs > it.startMonotonicMs) }` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:132 | 前置条件/失败分支 | `private fun validateTime(time: ListeningTime) { require(time.monotonicMs >= 0); ZoneId.of(time.zoneId); Instant.ofEpochMilli(time.epochMs) }` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:177 | 前置条件/失败分支 | `"ONLINE" -> TrackIdentity.Online(requireNotNull(source), requireNotNull(trackId), isFallback).also { require(deviceScopeId == null && mediaStoreId == null) }` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:178 | 前置条件/失败分支 | `"LOCAL" -> TrackIdentity.Local(requireNotNull(deviceScopeId), requireNotNull(mediaStoreId)).also { require(source == null && trackId == null && !isFallback) }` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:179 | 前置条件/失败分支 | `else -> error("Unknown track kind")` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:182 | 前置条件/失败分支 | `"ONLINE" -> ListeningAccountScope.Online(requireNotNull(source), requireNotNull(accountUserId))` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:183 | 前置条件/失败分支 | `"GUEST" -> ListeningAccountScope.Guest(requireNotNull(source)).also { require(accountUserId == null) }` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:184 | 前置条件/失败分支 | `"UNRESOLVED" -> ListeningAccountScope.Unresolved(requireNotNull(source)).also { require(accountUserId == null) }` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:185 | 前置条件/失败分支 | `"LOCAL" -> ListeningAccountScope.Local(requireNotNull(deviceScopeId)).also { require(accountUserId == null) }` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordCodec.kt:186 | 前置条件/失败分支 | `else -> error("Unknown account kind")` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordRepository.kt:34 | 前置条件/失败分支 | `require(scope.isNotBlank())` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordRepository.kt:35 | 前置条件/失败分支 | `days.forEach { LocalDate.parse(it.date); require(it.listenedMs >= 0) }` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordRepository.kt:36 | 前置条件/失败分支 | `require(days.map { it.date }.distinct().size == days.size)` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordRepository.kt:52 | 前置条件/失败分支 | `val state = requireNotNull(dao.state()).toState()` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordRepository.kt:61 | 前置条件/失败分支 | `require(!from.isAfter(to)) { "结束日期不能早于开始日期" }` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordRepository.kt:67 | 前置条件/失败分支 | `require(!from.isAfter(to)) { "结束日期不能早于开始日期" }` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordRepository.kt:100 | 前置条件/失败分支 | `val state = requireNotNull(dao.state()).toState()` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordRepository.kt:123 | 前置条件/失败分支 | `require((write.kind == ListeningWriteKind.END) == (incoming.status == ListeningEventStatus.ENDED))` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordRepository.kt:125 | 前置条件/失败分支 | `val state = dao.state()?.toState() ?: error("聆听记录尚未初始化")` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordRepository.kt:126 | 前置条件/失败分支 | `require(state.migrationCompleted)` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordRepository.kt:175 | 前置条件/失败分支 | `eventId, revision, status.name, requireNotNull(firstActivityDate), trackKey(context.trackIdentity), accountKey(context.accountScope),` |
| app/src/main/java/com/songguomusic/app/data/listening/ListeningRecordSchema.kt:24 | 前置条件/失败分支 | `check(db.inTransaction()) { "恢复聆听记录需要数据库事务" }` |
| app/src/main/java/com/songguomusic/app/data/listening/RoomListeningHistorySource.kt:47 | 主线程/线程切换 | `withContext(Dispatchers.IO) { database.invalidationTracker.addObserver(observer) }` |
| app/src/main/java/com/songguomusic/app/data/local/MediaStoreDataSource.kt:18 | 主线程/线程切换 | `suspend fun loadSongs(): List<Song>? = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/model/AudioFileInfo.kt:7 | 索引前提 | `fun positive(key: String) = data[key]?.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }` |
| app/src/main/java/com/songguomusic/app/data/model/Models.kt:160 | 索引前提 | `/** 单行歌词，估算的逐字时间由 [wordTimingsEstimated] 标记。 */` |
| app/src/main/java/com/songguomusic/app/data/model/Models.kt:182 | 索引前提 | `if (lines[mid].timeMs <= ms) lo = mid else hi = mid - 1` |
| app/src/main/java/com/songguomusic/app/data/model/Models.kt:190 | 索引前提 | `val start = lines[index].timeMs` |
| app/src/main/java/com/songguomusic/app/data/model/Models.kt:193 | 范围前提 | `return ((ms - start).toFloat() / (end - start).toFloat()).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/data/model/PlaybackQuality.kt:262 | 索引前提 | `get() = PlaybackQuality.fromStored(platformData[PLAYBACK_REQUESTED_QUALITY_KEY])` |
| app/src/main/java/com/songguomusic/app/data/model/PlaybackQuality.kt:265 | 索引前提 | `get() = PlaybackQuality.fromStored(platformData[PLAYBACK_RESOLVED_QUALITY_KEY])` |
| app/src/main/java/com/songguomusic/app/data/model/PlaybackQuality.kt:268 | 索引前提 | `get() = PlaybackQuality.fromStored(platformData[PLAYBACK_QUALITY_CAP_KEY])` |
| app/src/main/java/com/songguomusic/app/data/model/PlaybackQuality.kt:278 | 索引前提 | `get() = platformData[PLAYBACK_AVAILABLE_QUALITIES_KEY]?.let(::decodePlaybackQualities)` |
| app/src/main/java/com/songguomusic/app/data/model/PlaybackQuality.kt:281 | 索引前提 | `get() = platformData[PLAYBACK_UNAVAILABLE_QUALITIES_KEY]?.let(::decodePlaybackQualities)` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/ArchiveCollectionRepository.kt:20 | 索引前提 | `val collection = store.data.map { ArchiveCollectionCodec.decode(it[key]) }.distinctUntilChanged()` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/ArchiveCollectionRepository.kt:25 | 索引前提 | `val previous = ArchiveCollectionCodec.decode(values[key])` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/ArchiveCollectionRepository.kt:28 | 前置条件/失败分支 | `require(next.size < 500) { "珍藏已达500首" }` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/ArchiveCollectionRepository.kt:32 | 索引前提 | `values[key] = ArchiveCollectionCodec.encode(next)` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/ArchiveCollectionRepository.kt:37 | 前置条件/失败分支 | `require(direction == -1 \|\| direction == 1)` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/ArchiveCollectionRepository.kt:39 | 索引前提 | `val next = ArchiveCollectionCodec.decode(values[key]).toMutableList()` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/ArchiveCollectionRepository.kt:43 | 索引前提 | `val other = next[destination]` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/ArchiveCollectionRepository.kt:44 | 索引前提 | `next[destination] = next[index]` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/ArchiveCollectionRepository.kt:45 | 索引前提 | `next[index] = other` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/ArchiveCollectionRepository.kt:46 | 索引前提 | `values[key] = ArchiveCollectionCodec.encode(next)` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/ArchiveCollectionRepository.kt:57 | 前置条件/失败分支 | `require(entries.size <= 500)` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/ArchiveCollectionRepository.kt:59 | 前置条件/失败分支 | `require(entries.map { it.trackKey to it.accountScopeKey }.distinct().size == entries.size)` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveCodec.kt:17 | 前置条件/失败分支 | `require(backup.memories.size <= MAX_MEMORIES) { "记忆数量超出备份容量" }` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveCodec.kt:18 | 前置条件/失败分支 | `require(backup.memories.map { it.id }.toSet().size == backup.memories.size) { "重复音乐记忆" }` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveCodec.kt:23 | 前置条件/失败分支 | `require(memory.id.length in 1..512 && memory.id.isNotBlank()) { "记忆身份不完整" }` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveCodec.kt:25 | 前置条件/失败分支 | `require(memory.story.length <= MAX_STORY_LENGTH) { "记忆文字最多4000字" }` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveCodec.kt:26 | 前置条件/失败分支 | `require(memory.mood == null \|\| MusicArchiveMood.entries.any { it.name == memory.mood }) { "未知心情" }` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveCodec.kt:27 | 前置条件/失败分支 | `require(memory.story.isNotBlank() \|\| memory.mood != null \|\| memory.track != null) { "请写下文字或选择心情" }` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveCodec.kt:28 | 前置条件/失败分支 | `require(memory.createdAt >= 0 && memory.updatedAt >= memory.createdAt) { "记忆保存时间不完整" }` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveCodec.kt:35 | 前置条件/失败分支 | `require(isoDateRegex.matches(value)) { "请选择完整日期" }` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveCodec.kt:36 | 前置条件/失败分支 | `return try { LocalDate.parse(value).also { require(it.year in 1..9999 && it.toString() == value) } }` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveCodec.kt:41 | 前置条件/失败分支 | `require(track.eventId.length in 1..512 && track.eventId.isNotBlank()) { "原记录身份不完整" }` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveCodec.kt:43 | 前置条件/失败分支 | `require(track.trackKey.length in 1..1536 && track.accountScopeKey.length in 1..1536)` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveCodec.kt:51 | 前置条件/失败分支 | `require(isOnlineListeningSource(source) && remaining.removePrefix("$source:").isNotBlank() &&` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveCodec.kt:53 | 前置条件/失败分支 | `require(track.accountScopeKey == "GUEST:$source" \|\| track.accountScopeKey == "UNRESOLVED:$source" \|\|` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveCodec.kt:59 | 前置条件/失败分支 | `require(device.isNotBlank() && remaining.substringAfterLast(':').toLongOrNull()?.let { it >= 0 } == true &&` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveCodec.kt:62 | 前置条件/失败分支 | `else -> error("未知歌曲身份")` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveCodec.kt:64 | 前置条件/失败分支 | `require(ListeningRecordCodec.sanitizeMetadata(track.metadata) == track.metadata) { "记忆含不安全的封面地址" }` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveCodec.kt:69 | 前置条件/失败分支 | `require(value.length <= 40_000) { "歌曲快照过大" }` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveRepository.kt:38 | 主线程/线程切换 | `excludedSources: Set<String> = emptySet(), prioritizeCalendarCover: Boolean = false): MusicArchiveDay = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveRepository.kt:39 | 前置条件/失败分支 | `require(limit in 1..200 && offset >= 0)` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveRepository.kt:65 | 主线程/线程切换 | `): List<ListeningHistoryEntry> = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveRepository.kt:66 | 前置条件/失败分支 | `require(limit > 0)` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveRepository.kt:79 | 主线程/线程切换 | `prefetchNeighbours: Boolean = false, excludedSources: Set<String> = emptySet()): List<MusicArchiveCalendarCover> = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveRepository.kt:102 | 主线程/线程切换 | `excludedSources: Set<String> = emptySet()): List<MusicArchiveCalendarDay> = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveRepository.kt:110 | 主线程/线程切换 | `withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveRepository.kt:111 | 前置条件/失败分支 | `require(firstMonth <= lastMonth)` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveRepository.kt:129 | 主线程/线程切换 | `limit: Int = 40): MusicArchiveTrackHistory = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveRepository.kt:130 | 前置条件/失败分支 | `require(limit in 1..100)` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveRepository.kt:146 | 前置条件/失败分支 | `require(limit in 1..MusicArchiveCodec.MAX_MEMORIES)` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveRepository.kt:162 | 主线程/线程切换 | `withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveRepository.kt:171 | 主线程/线程切换 | `suspend fun saveMemory(draft: MusicArchiveMemoryDraft): MusicArchiveMemory = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveRepository.kt:174 | 前置条件/失败分支 | `val old = draft.id?.let { id -> requireNotNull(dao.memory(id)) { "这段记忆已被删除" }.toMemory() }` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveRepository.kt:180 | 前置条件/失败分支 | `?: error("原活动记录已移除，请保留已有关联或只写日期记忆")` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveRepository.kt:182 | 前置条件/失败分支 | `require(reference == draft.track) { "歌曲关联与原来源、账号或活动日期不一致" }` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveRepository.kt:184 | 前置条件/失败分支 | `if (old == null) require(dao.memoryCount() < MusicArchiveCodec.MAX_MEMORIES) { "音乐记忆已达容量上限，请先整理已有记忆" }` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveRepository.kt:193 | 主线程/线程切换 | `suspend fun setPinned(id: String, pinned: Boolean): Unit = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveRepository.kt:195 | 前置条件/失败分支 | `val old = requireNotNull(dao.memory(id)) { "这段记忆已被删除" }.toMemory()` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveRepository.kt:200 | 主线程/线程切换 | `suspend fun deleteMemory(id: String): Unit = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveRepository.kt:201 | 前置条件/失败分支 | `require(id.length in 1..512 && id.isNotBlank())` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveRepository.kt:205 | 主线程/线程切换 | `suspend fun snapshotForBackup(): MusicArchiveBackup = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveRepository.kt:210 | 主线程/线程切换 | `suspend fun restoreForBackup(backup: MusicArchiveBackup): Unit = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveRepository.kt:220 | 前置条件/失败分支 | `require(sources.all { it == "LOCAL" \|\| isOnlineListeningSource(it) }) { "未知歌曲来源" }` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveRepository.kt:239 | 前置条件/失败分支 | `val entry = requireNotNull(ListeningStoredEvent(eventId, revision, snapshotJson, metadata, recordedOrder).toHistoryEntry(query))` |
| app/src/main/java/com/songguomusic/app/data/musicarchive/MusicArchiveSchema.kt:14 | 前置条件/失败分支 | `check(db.inTransaction()) { "恢复音乐记忆需要数据库事务" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginRepository.kt:214 | 前置条件/失败分支 | `val id = requireNotNull(song.pluginId) { "歌曲缺少插件身份" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginRepository.kt:227 | 前置条件/失败分支 | `require(url.toHttpUrlOrNull() != null) { "插件未返回可用的流媒体地址" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginRuntime.kt:64 | 协程所有权 | `private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginRuntime.kt:86 | 主线程/线程切换 | `suspend fun capabilities(id: String): Set<String> = withContext(Dispatchers.Main.immediate) {` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginRuntime.kt:100 | 主线程/线程切换 | `suspend fun call(id: String, method: String, args: JsonObject, beforeInvocation: () -> Unit): JsonElement = withContext(Dispatchers.Main.immediate) {` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginRuntime.kt:110 | 索引前提 | `session.calls[token] = reply` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginRuntime.kt:129 | 主线程/线程切换 | `suspend fun close(id: String) = withContext(Dispatchers.Main.immediate) {` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginRuntime.kt:170 | 索引前提 | `sessions[id]?.let { return it }` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginRuntime.kt:173 | 前置条件/失败分支 | `require(installed.manifest.playback == "stream") { "此插件需要外部播放器，当前仅支持流媒体音源" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginRuntime.kt:174 | 前置条件/失败分支 | `require(installed.manifest.main.substringAfterLast('.').lowercase() in setOf("js", "mjs")) {` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginRuntime.kt:178 | 索引前提 | `sessions[id] = result` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginRuntime.kt:244 | 前置条件/失败分支 | `check(session.active) { "插件已停止" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginRuntime.kt:245 | 前置条件/失败分支 | `require(message.length <= MAX_MESSAGE) { "插件消息过大" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginRuntime.kt:247 | 非空断言 | `val args = data["args"]!!.jsonObject` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginRuntime.kt:254 | 非空断言 | `"md5" -> JsonPrimitive(hex(MessageDigest.getInstance("MD5").digest(args["text"]!!.jsonPrimitive.content.toByteArray())))` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginRuntime.kt:258 | 非空断言 | `JsonPrimitive(hex(cipher.doFinal(args["text"]!!.jsonPrimitive.content.toByteArray())))` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginRuntime.kt:292 | 索引前提 | `session.calls[token]?.completeExceptionally(MusicPluginException(` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginRuntime.kt:295 | 索引前提 | `} ?: session.calls[token]?.complete(data["value"] ?: JsonNull)` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginRuntime.kt:307 | 非空断言 | `val url = args["url"]!!.jsonPrimitive.content` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginRuntime.kt:328 | 索引前提 | `session.jobs[token] = job` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginRuntime.kt:339 | 非空断言 | `validateVisibleUrl(args["url"]!!.jsonPrimitive.content)` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginRuntime.kt:340 | 非空断言 | `validateNetwork(session.plugin.manifest, args["cookiesOf"]!!.jsonPrimitive.content)` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginRuntime.kt:345 | 索引前提 | `if (web) loginReplies[loginToken] = reply` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginRuntime.kt:355 | 非空断言 | `var url = args["url"]!!.jsonPrimitive.content` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginRuntime.kt:394 | 前置条件/失败分支 | `require(parsed.username.isEmpty() && parsed.password.isEmpty()) { "插件地址不能携带凭据" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginRuntime.kt:403 | 前置条件/失败分支 | `require(parsed.isHttps && parsed.username.isEmpty() && parsed.password.isEmpty()) { "登录网页需要有效的HTTPS地址" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginRuntime.kt:423 | 前置条件/失败分支 | `require((it.body?.contentLength() ?: 0) <= MAX_RESPONSE) { "插件响应过大" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginRuntime.kt:430 | 前置条件/失败分支 | `require(output.size() + count <= MAX_RESPONSE) { "插件响应过大" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:58 | 主线程/线程切换 | `suspend fun initialize() = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:81 | 主线程/线程切换 | `suspend fun install(uri: Uri): InstalledMusicPlugin = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:86 | 主线程/线程切换 | `suspend fun installRepository(input: String): InstalledMusicPlugin = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:94 | 前置条件/失败分支 | `require(response.isSuccessful) { "插件下载失败（HTTP ${response.code}）" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:95 | 前置条件/失败分支 | `val body = response.body ?: error("插件下载内容为空")` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:96 | 前置条件/失败分支 | `require(body.contentLength() <= MAX_ARCHIVE_BYTES) { "插件压缩包超过32MB" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:101 | 主线程/线程切换 | `suspend fun setEnabled(id: String, enabled: Boolean) = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:105 | 前置条件/失败分支 | `require(pluginDirectoryLocked(current).resolve(current.manifest.main).isFile) { "插件入口文件丢失，请重新导入" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:110 | 主线程/线程切换 | `suspend fun remove(id: String) = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:127 | 索引前提 | `pluginMapLocked(id, storage, "storage.json")[key]` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:144 | 索引前提 | `val value = pluginMapLocked(id, settings, "settings.json")[key]` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:149 | 主线程/线程切换 | `suspend fun setSetting(id: String, key: String, value: String) = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:152 | 前置条件/失败分支 | `require(value.length <= MAX_SETTING_CHARS) { "插件设置内容过长" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:190 | 前置条件/失败分支 | `require(manifestFile.length() <= MAX_MANIFEST_BYTES) { "插件清单过大" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:200 | 前置条件/失败分支 | `require(destination.parentFile?.mkdirs() == true \|\| destination.parentFile?.isDirectory == true) {` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:203 | 前置条件/失败分支 | `check(prepared.renameTo(destination)) { "无法保存插件文件，请重试" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:222 | 前置条件/失败分支 | `require(validId(manifest.id)) { "插件ID只能使用小写字母、数字、点、下划线和短横线" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:223 | 前置条件/失败分支 | `require(manifest.name.isNotBlank() && manifest.name.length <= 120) { "插件名称无效" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:224 | 前置条件/失败分支 | `require(manifest.version.isNotBlank() && manifest.version.length <= 80) { "插件版本无效" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:225 | 前置条件/失败分支 | `require(manifest.playback in setOf("stream", "remote")) { "不支持此插件播放类型" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:227 | 前置条件/失败分支 | `require(entry.isFile && (entry.extension == "js" \|\| entry.extension == "ts" \|\| entry.extension == "mjs")) {` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:230 | 前置条件/失败分支 | `require(manifest.permissions.network.size <= 128 && manifest.permissions.process.size <= 64) {` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:233 | 前置条件/失败分支 | `require(manifest.settings.map { it.key }.distinct().size == manifest.settings.size) { "插件设置键重复" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:238 | 前置条件/失败分支 | `require(root.mkdirs() \|\| root.isDirectory) { "无法创建插件存储目录" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:245 | 前置条件/失败分支 | `require(installed.map { it.manifest.id }.distinct().size == installed.size) { "插件索引包含重复ID" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:247 | 前置条件/失败分支 | `require(validId(plugin.manifest.id) && plugin.contentHash.matches(HASH_PATTERN)) { "插件索引无效" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:267 | 前置条件/失败分支 | `require(validId(id)) { "插件ID无效" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:291 | 索引前提 | `if (value == null) next.remove(key) else next[key] = value` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:293 | 前置条件/失败分支 | `require(text.toByteArray(Charsets.UTF_8).size <= MAX_STORAGE_BYTES) { "插件存储超过16MB" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:295 | 索引前提 | `cache[id] = next` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:307 | 前置条件/失败分支 | `file.baseFile.parentFile?.let { check(it.mkdirs() \|\| it.isDirectory) { "无法创建插件数据目录" } }` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:325 | 前置条件/失败分支 | `require(name.length <= 512) { "插件文件路径过长" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:328 | 前置条件/失败分支 | `require(destination.mkdirs() \|\| destination.isDirectory) { "无法解压插件目录" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:330 | 前置条件/失败分支 | `require(++files <= MAX_FILES) { "插件文件数量过多" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:331 | 前置条件/失败分支 | `require(!destination.exists()) { "插件压缩包存在重复文件" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:332 | 前置条件/失败分支 | `require(destination.parentFile?.mkdirs() == true \|\| destination.parentFile?.isDirectory == true) {` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:347 | 前置条件/失败分支 | `manifests.none { other -> other != candidate && requireNotNull(candidate.parentFile).toPath().startsWith(requireNotNull(other.parentFile).toPath()) }` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:349 | 前置条件/失败分支 | `require(topLevel.size == 1) { "请选择只包含一个插件的ZIP文件" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:350 | 前置条件/失败分支 | `return requireNotNull(topLevel.single().parentFile)` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:356 | 前置条件/失败分支 | `require(destination.parentFile?.mkdirs() == true \|\| destination.parentFile?.isDirectory == true)` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:359 | 前置条件/失败分支 | `require(destination.mkdirs() \|\| destination.isDirectory)` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:383 | 前置条件/失败分支 | `child(staging, UUID.randomUUID().toString()).apply { check(mkdirs()) { "无法准备插件导入" } }` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:386 | 前置条件/失败分支 | `require(path.isNotBlank() && !File(path).isAbsolute && !path.contains('\u0000') && !path.contains(':')) {` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:391 | 前置条件/失败分支 | `require(target.toPath().startsWith(rootPath) && target.toPath() != rootPath) { "插件文件路径超出目录" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:396 | 前置条件/失败分支 | `require(key.isNotEmpty() && key.length <= 512) { "插件数据键无效" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:405 | 前置条件/失败分支 | `require(pieces.size == 2 && pieces.all { it.matches(REPOSITORY_PART) && it != "." && it != ".." }) {` |
| app/src/main/java/com/songguomusic/app/data/plugins/MusicPluginStore.kt:445 | 前置条件/失败分支 | `require(total <= limit) { "插件文件大小超过允许范围" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/PluginAppRepository.kt:67 | 协程所有权 | `private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)` |
| app/src/main/java/com/songguomusic/app/data/plugins/PluginAppRepository.kt:110 | 索引前提 | `(old.keys + current.keys).filter { old[it] != current[it] }.forEach(::invalidateSnapshots)` |
| app/src/main/java/com/songguomusic/app/data/plugins/PluginAppRepository.kt:367 | 索引前提 | `metadata[encodedId]?.takeIf { it.platformData["pluginContentHash"] == current.contentHash &&` |
| app/src/main/java/com/songguomusic/app/data/plugins/PluginAppRepository.kt:368 | 索引前提 | `metadataLiveOwners[encodedId] == plugins.liveMetadataCacheScope(current.id) }?.let {` |
| app/src/main/java/com/songguomusic/app/data/plugins/PluginAppRepository.kt:457 | 前置条件/失败分支 | `require(name.isNotBlank()) { "歌单名称不能为空" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/PluginAppRepository.kt:459 | 前置条件/失败分支 | `require(expectedScope == null \|\| expectedScope == source.scope) { "音源账号已变化，请刷新后重试" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/PluginAppRepository.kt:468 | 前置条件/失败分支 | `require(name.isNotBlank()) { "歌单名称不能为空" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/PluginAppRepository.kt:479 | 前置条件/失败分支 | `require(song.pluginId == recipe.pluginId && !song.remoteId.isNullOrBlank()) { "请选择同一音源的歌曲与歌单" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/PluginAppRepository.kt:493 | 前置条件/失败分支 | `require(recipe.method == "playlist" && playlist.owned) { "此歌单不支持修改" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/PluginAppRepository.kt:496 | 前置条件/失败分支 | `require(playlist.platformData["pluginFixed"] != "true") { "此歌单不支持这项修改" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/PluginAppRepository.kt:517 | 索引前提 | `is JsonObject -> (value[method] as? JsonArray)?.mapNotNull { it as? JsonObject }` |
| app/src/main/java/com/songguomusic/app/data/plugins/PluginAppRepository.kt:566 | 索引前提 | `metadata[id] = playlist` |
| app/src/main/java/com/songguomusic/app/data/plugins/PluginAppRepository.kt:567 | 索引前提 | `metadataLiveOwners[id] = source.liveScopeForCache()` |
| app/src/main/java/com/songguomusic/app/data/plugins/PluginAppRepository.kt:574 | 前置条件/失败分支 | `require(id.startsWith("plugin1.") && id.length <= 16_384) { "插件内容身份无效，请重新打开" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/PluginAppRepository.kt:576 | 前置条件/失败分支 | `require(recipe.pluginId.isNotBlank() && recipe.scope.isNotBlank() && recipe.method in` |
| app/src/main/java/com/songguomusic/app/data/plugins/PluginAppRepository.kt:578 | 前置条件/失败分支 | `require(recipe.method in setOf("home", "liked", "recent") \|\| recipe.resourceId.isNotBlank()) { "插件内容身份缺少资源，请重新打开" }` |
| app/src/main/java/com/songguomusic/app/data/plugins/PluginBusinessSnapshotCache.kt:44 | 索引前提 | `states[key] ?: MetadataRefreshState()` |
| app/src/main/java/com/songguomusic/app/data/plugins/PluginBusinessSnapshotCache.kt:51 | 索引前提 | `epochs[pluginId] = (epochs[pluginId] ?: 0L) + 1L` |
| app/src/main/java/com/songguomusic/app/data/plugins/PluginBusinessSnapshotCache.kt:71 | 索引前提 | `var cached = synchronized(guard) { values[key] }` |
| app/src/main/java/com/songguomusic/app/data/plugins/PluginBusinessSnapshotCache.kt:82 | 索引前提 | `cached = values[key] ?: disk?.also {` |
| app/src/main/java/com/songguomusic/app/data/plugins/PluginBusinessSnapshotCache.kt:91 | 索引前提 | `if (!force) blocked[key]?.let { throw it }` |
| app/src/main/java/com/songguomusic/app/data/plugins/PluginBusinessSnapshotCache.kt:92 | 索引前提 | `if (snapshot != null && states[key] == null) {` |
| app/src/main/java/com/songguomusic/app/data/plugins/PluginBusinessSnapshotCache.kt:93 | 索引前提 | `states[key] = MetadataRefreshState(updatedAtMs = snapshot.storedAt, isCached = true)` |
| app/src/main/java/com/songguomusic/app/data/plugins/PluginBusinessSnapshotCache.kt:130 | 索引前提 | `}.also { background[key] = it }` |
| app/src/main/java/com/songguomusic/app/data/plugins/PluginBusinessSnapshotCache.kt:138 | 索引前提 | `updatedAtMs = synchronized(guard) { values[snapshotKey]?.storedAt },` |
| app/src/main/java/com/songguomusic/app/data/plugins/PluginBusinessSnapshotCache.kt:146 | 索引前提 | `val previous = values[snapshotKey]` |
| app/src/main/java/com/songguomusic/app/data/plugins/PluginBusinessSnapshotCache.kt:170 | 索引前提 | `blocked[snapshotKey] = error` |
| app/src/main/java/com/songguomusic/app/data/plugins/PluginBusinessSnapshotCache.kt:175 | 索引前提 | `updatedAtMs = synchronized(guard) { values[snapshotKey]?.storedAt },` |
| app/src/main/java/com/songguomusic/app/data/plugins/PluginBusinessSnapshotCache.kt:191 | 索引前提 | `values[key] = value` |
| app/src/main/java/com/songguomusic/app/data/plugins/PluginSnapshotDiskCache.kt:86 | 主线程/线程切换 | `override suspend fun read(key: PluginSnapshotKey): PluginStoredSnapshot? = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/plugins/PluginSnapshotDiskCache.kt:106 | 主线程/线程切换 | `withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/prefs/DailyHeartRepository.kt:26 | 索引前提 | `fun countOn(date: LocalDate): Int? = if (date.isBefore(startedOn)) null else counts[date] ?: 0` |
| app/src/main/java/com/songguomusic/app/data/prefs/DailyHeartRepository.kt:38 | 前置条件/失败分支 | `require(history.days.size <= MAX_HEART_HISTORY_DAYS)` |
| app/src/main/java/com/songguomusic/app/data/prefs/DailyHeartRepository.kt:40 | 前置条件/失败分支 | `require(!LocalDate.parse(date).isBefore(start))` |
| app/src/main/java/com/songguomusic/app/data/prefs/DailyHeartRepository.kt:41 | 前置条件/失败分支 | `require(keys.all { it.length == 32 && it.all { char -> char in '0'..'9' \|\| char in 'a'..'f' } })` |
| app/src/main/java/com/songguomusic/app/data/prefs/DailyHeartRepository.kt:55 | 索引前提 | `val keys = days[day].orEmpty().toMutableSet()` |
| app/src/main/java/com/songguomusic/app/data/prefs/DailyHeartRepository.kt:57 | 索引前提 | `if (keys.isEmpty()) days.remove(day) else days[day] = keys` |
| app/src/main/java/com/songguomusic/app/data/prefs/DailyHeartRepository.kt:85 | 索引前提 | `prefs[historyKey]?.let { decodeDailyHearts(it, json) }?.let { stored ->` |
| app/src/main/java/com/songguomusic/app/data/prefs/DailyHeartRepository.kt:96 | 索引前提 | `if (prefs[historyKey] == null) {` |
| app/src/main/java/com/songguomusic/app/data/prefs/DailyHeartRepository.kt:97 | 索引前提 | `prefs[historyKey] = json.encodeToString(StoredDailyHearts(LocalDate.now().toString()))` |
| app/src/main/java/com/songguomusic/app/data/prefs/DailyHeartRepository.kt:112 | 索引前提 | `val previous = prefs[historyKey]?.let { raw ->` |
| app/src/main/java/com/songguomusic/app/data/prefs/DailyHeartRepository.kt:113 | 前置条件/失败分支 | `decodeDailyHearts(raw, json) ?: error("Invalid daily heart history")` |
| app/src/main/java/com/songguomusic/app/data/prefs/DailyHeartRepository.kt:115 | 索引前提 | `prefs[historyKey] = json.encodeToString(updateDailyHearts(previous, date, key, liked))` |
| app/src/main/java/com/songguomusic/app/data/prefs/HomeBackgroundRepository.kt:55 | 协程所有权 | `private val cleanupScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)` |
| app/src/main/java/com/songguomusic/app/data/prefs/HomeBackgroundRepository.kt:64 | 主线程/线程切换 | `withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/prefs/HomeBackgroundRepository.kt:65 | 前置条件/失败分支 | `check(directory.isDirectory \|\| directory.mkdirs()) { "无法保存图片，请检查剩余存储空间" }` |
| app/src/main/java/com/songguomusic/app/data/prefs/HomeBackgroundRepository.kt:72 | 前置条件/失败分支 | `require(mime == null \|\| mime.startsWith("image/")) { "请选择图片文件" }` |
| app/src/main/java/com/songguomusic/app/data/prefs/HomeBackgroundRepository.kt:82 | 前置条件/失败分支 | `require(bytes <= MAX_INPUT_BYTES) { "请选择小于25MB的图片" }` |
| app/src/main/java/com/songguomusic/app/data/prefs/HomeBackgroundRepository.kt:85 | 前置条件/失败分支 | `require(bytes > 0L) { "这张图片无法读取，请换一张重试" }` |
| app/src/main/java/com/songguomusic/app/data/prefs/HomeBackgroundRepository.kt:87 | 前置条件/失败分支 | `} ?: error("这张图片无法读取，请换一张重试")` |
| app/src/main/java/com/songguomusic/app/data/prefs/HomeBackgroundRepository.kt:103 | 主线程/线程切换 | `withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/prefs/HomeBackgroundRepository.kt:107 | 前置条件/失败分支 | `?: error("当前图片无法读取，请重新选择")` |
| app/src/main/java/com/songguomusic/app/data/prefs/HomeBackgroundRepository.kt:114 | 主线程/线程切换 | `withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/prefs/HomeBackgroundRepository.kt:115 | 前置条件/失败分支 | `require(crop.valid()) { "裁剪范围无效，请重新调整" }` |
| app/src/main/java/com/songguomusic/app/data/prefs/HomeBackgroundRepository.kt:117 | 前置条件/失败分支 | `?: error("原图无法读取，请重新选择")` |
| app/src/main/java/com/songguomusic/app/data/prefs/HomeBackgroundRepository.kt:119 | 前置条件/失败分支 | `check(sourceExists \|\| draft.temporarySource) { "原图无法读取，请重新选择" }` |
| app/src/main/java/com/songguomusic/app/data/prefs/HomeBackgroundRepository.kt:121 | 范围前提 | `val left = floor(crop.left * bitmap.width).toInt().coerceIn(0, bitmap.width - 1)` |
| app/src/main/java/com/songguomusic/app/data/prefs/HomeBackgroundRepository.kt:122 | 范围前提 | `val top = floor(crop.top * bitmap.height).toInt().coerceIn(0, bitmap.height - 1)` |
| app/src/main/java/com/songguomusic/app/data/prefs/HomeBackgroundRepository.kt:123 | 范围前提 | `val right = ceil(crop.right * bitmap.width).toInt().coerceIn(left + 1, bitmap.width)` |
| app/src/main/java/com/songguomusic/app/data/prefs/HomeBackgroundRepository.kt:124 | 范围前提 | `val bottom = ceil(crop.bottom * bitmap.height).toInt().coerceIn(top + 1, bitmap.height)` |
| app/src/main/java/com/songguomusic/app/data/prefs/HomeBackgroundRepository.kt:136 | 前置条件/失败分支 | `check(pending.renameTo(sourceFile)) { "图片保存失败，请重试" }` |
| app/src/main/java/com/songguomusic/app/data/prefs/HomeBackgroundRepository.kt:154 | 资源生命周期 | `if (rendered !== bitmap) rendered?.recycle()` |
| app/src/main/java/com/songguomusic/app/data/prefs/HomeBackgroundRepository.kt:173 | 主线程/线程切换 | `withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/prefs/HomeBackgroundRepository.kt:194 | 前置条件/失败分支 | `) as? SuccessResult ?: error("这张图片无法读取，请换一张重试")` |
| app/src/main/java/com/songguomusic/app/data/prefs/HomeBackgroundRepository.kt:196 | 前置条件/失败分支 | `require(bitmap.width > 0 && bitmap.height > 0 && bitmap.width <= MAX_SIDE && bitmap.height <= MAX_SIDE) {` |
| app/src/main/java/com/songguomusic/app/data/prefs/HomeBackgroundRepository.kt:206 | 前置条件/失败分支 | `check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)) { "图片保存失败，请重试" }` |
| app/src/main/java/com/songguomusic/app/data/prefs/LibraryHistoryRepository.kt:29 | 索引前提 | `val visits = context.libraryHistoryStore.data.map { decode(it[visitsKey]) }` |
| app/src/main/java/com/songguomusic/app/data/prefs/LibraryHistoryRepository.kt:31 | 索引前提 | `runCatching { LibraryCategory.valueOf(it[categoryKey].orEmpty()) }.getOrDefault(LibraryCategory.RECENT)` |
| app/src/main/java/com/songguomusic/app/data/prefs/LibraryHistoryRepository.kt:34 | 索引前提 | `context.libraryHistoryStore.edit { it[categoryKey] = category.name }` |
| app/src/main/java/com/songguomusic/app/data/prefs/LibraryHistoryRepository.kt:61 | 索引前提 | `prefs[visitsKey] = codec.encodeToString(mergeLibraryVisit(decode(prefs[visitsKey]), visit))` |
| app/src/main/java/com/songguomusic/app/data/prefs/LibraryHistoryRepository.kt:70 | 索引前提 | `prefs[visitsKey] = codec.encodeToString(mergeLibraryVisit(decode(prefs[visitsKey]), visit))` |
| app/src/main/java/com/songguomusic/app/data/prefs/MineLayoutRepository.kt:45 | 索引前提 | `val saved = prefs[accountOrderKey].orEmpty().split(',').mapNotNull { value ->` |
| app/src/main/java/com/songguomusic/app/data/prefs/MineLayoutRepository.kt:52 | 索引前提 | `decodePlaylistOrder(prefs[playlistOrderKey])` |
| app/src/main/java/com/songguomusic/app/data/prefs/MineLayoutRepository.kt:56 | 索引前提 | `normalizeSourceSwitcherSelection(prefs[sourceSwitcherSelectionKey])` |
| app/src/main/java/com/songguomusic/app/data/prefs/MineLayoutRepository.kt:61 | 索引前提 | `context.mineLayoutStore.edit { it[playlistOrderKey] = Json.encodeToString(sanitized) }` |
| app/src/main/java/com/songguomusic/app/data/prefs/MineLayoutRepository.kt:66 | 前置条件/失败分支 | `require(selection == null \|\| value != null) { "音源选择无效" }` |
| app/src/main/java/com/songguomusic/app/data/prefs/MineLayoutRepository.kt:69 | 索引前提 | `else prefs[sourceSwitcherSelectionKey] = value` |
| app/src/main/java/com/songguomusic/app/data/prefs/PlaybackSessionRepository.kt:56 | 索引前提 | `return key.takeIf { songs.size == ids.size && songs.indices.all { songs[it].id == ids[it] && songs[it].recentSourceKey() == key } }` |
| app/src/main/java/com/songguomusic/app/data/prefs/PlaybackSessionRepository.kt:88 | 索引前提 | `counts[bucket] = count + 1` |
| app/src/main/java/com/songguomusic/app/data/prefs/PlaybackSessionRepository.kt:93 | 索引前提 | `val firstBySource = bucketLimited.indices.distinctBy { bucketLimited[it].second.source }.take(40).toSet()` |
| app/src/main/java/com/songguomusic/app/data/prefs/PlaybackSessionRepository.kt:100 | 索引前提 | `val firstBySource = sessions.indices.distinctBy { sessions[it].bucket().source }.toSet()` |
| app/src/main/java/com/songguomusic/app/data/prefs/PlaybackSessionRepository.kt:105 | 索引前提 | `val row = json.encodeToString(RecentSession.serializer(), sessions[index])` |
| app/src/main/java/com/songguomusic/app/data/prefs/PlaybackSessionRepository.kt:109 | 索引前提 | `selected[index] = row` |
| app/src/main/java/com/songguomusic/app/data/prefs/PlaybackSessionRepository.kt:256 | 前置条件/失败分支 | `canonical, requireNotNull(committed[PlaybackSessionKeys.REVISION]),` |
| app/src/main/java/com/songguomusic/app/data/prefs/PlaybackSessionRepository.kt:257 | 前置条件/失败分支 | `requireNotNull(committed[PlaybackSessionKeys.IDS]), requireNotNull(committed[PlaybackSessionKeys.SONGS]),` |
| app/src/main/java/com/songguomusic/app/data/prefs/PlaybackSessionRepository.kt:258 | 前置条件/失败分支 | `requireNotNull(committed[PlaybackSessionKeys.STABLE_KEYS]), committed[PlaybackSessionKeys.STARTUP_SONG],` |
| app/src/main/java/com/songguomusic/app/data/prefs/PlaybackSessionRepository.kt:353 | 前置条件/失败分支 | `val committedRevision = requireNotNull(cold[PlaybackSessionKeys.REVISION])` |
| app/src/main/java/com/songguomusic/app/data/prefs/PrefsModels.kt:45 | 前置条件/失败分支 | `require(argb == null \|\| argb in 0xFF000000L..0xFFFFFFFFL) {` |
| app/src/main/java/com/songguomusic/app/data/prefs/PrefsModels.kt:121 | 范围前提 | `val centerX = finiteOrCenter(pose.centerX).coerceIn(width / 2f, 1f - width / 2f)` |
| app/src/main/java/com/songguomusic/app/data/prefs/PrefsModels.kt:122 | 范围前提 | `val centerY = finiteOrCenter(pose.centerY).coerceIn(height / 2f, 1f - height / 2f)` |
| app/src/main/java/com/songguomusic/app/data/prefs/PrefsModels.kt:149 | 范围前提 | `val anchorX = finiteOrCenter(centroidX).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/data/prefs/PrefsModels.kt:150 | 范围前提 | `val anchorY = finiteOrCenter(centroidY).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/data/prefs/PrefsModels.kt:169 | 前置条件/失败分支 | `require(sourceAspect.isFinite() && sourceAspect > 0f && frameAspect.isFinite() && frameAspect > 0f)` |
| app/src/main/java/com/songguomusic/app/data/prefs/PrefsModels.kt:173 | 范围前提 | `private fun boundedZoom(value: Float): Float = (value.takeIf(Float::isFinite) ?: 1f).coerceIn(1f, 5f)` |
| app/src/main/java/com/songguomusic/app/data/prefs/PrefsModels.kt:438 | 索引前提 | `get() = order.mapNotNull { homeModulesById[it]?.recommendationProvider }` |
| app/src/main/java/com/songguomusic/app/data/prefs/RecommendationLayoutRepository.kt:57 | 索引前提 | `this[providerOrderKey].orEmpty().split(',').mapNotNull { value ->` |
| app/src/main/java/com/songguomusic/app/data/prefs/RecommendationLayoutRepository.kt:62 | 索引前提 | `this[homeModuleOrderKey]?.let { encoded ->` |
| app/src/main/java/com/songguomusic/app/data/prefs/RecommendationLayoutRepository.kt:70 | 索引前提 | `prefs[hiddenHomeModulesKey].orEmpty(),` |
| app/src/main/java/com/songguomusic/app/data/prefs/RecommendationLayoutRepository.kt:80 | 索引前提 | `return currentData.readSavedProviders().isNotEmpty() \|\| !currentData[hiddenHomeModulesKey].isNullOrEmpty()` |
| app/src/main/java/com/songguomusic/app/data/prefs/RecommendationLayoutRepository.kt:90 | 索引前提 | `this[homeModuleOrderKey] = Json.encodeToString(layout.order)` |
| app/src/main/java/com/songguomusic/app/data/prefs/RecommendationLayoutRepository.kt:91 | 索引前提 | `this[hiddenHomeModulesKey] = layout.hidden` |
| app/src/main/java/com/songguomusic/app/data/prefs/RecommendationLayoutRepository.kt:96 | 索引前提 | `this[providerOrderKey] = layout.providerOrder.joinToString(",") { it.name }` |
| app/src/main/java/com/songguomusic/app/data/prefs/SearchHistoryRepository.kt:49 | 索引前提 | `val raw = this[searchHistoryKey] ?: return null` |
| app/src/main/java/com/songguomusic/app/data/prefs/SearchHistoryRepository.kt:60 | 索引前提 | `this[searchHistoryKey] = Json.encodeToString(normalizeSearchHistory(history))` |
| app/src/main/java/com/songguomusic/app/data/prefs/SearchHistoryRepository.kt:76 | 索引前提 | `prefs[selectedSearchSourceKey]` |
| app/src/main/java/com/songguomusic/app/data/prefs/SearchHistoryRepository.kt:87 | 索引前提 | `prefs[searchHistoryKey] = Json.encodeToString(updated)` |
| app/src/main/java/com/songguomusic/app/data/prefs/SearchHistoryRepository.kt:97 | 索引前提 | `store.edit { prefs -> prefs[selectedSearchSourceKey] = source.name }` |
| app/src/main/java/com/songguomusic/app/data/prefs/SettingsRepository.kt:122 | 范围前提 | `.coerceIn(0, MAX_NEIGHBOR_PREFETCH_COUNT)` |
| app/src/main/java/com/songguomusic/app/data/prefs/SettingsRepository.kt:163 | 范围前提 | `store.edit { it[Keys.NEIGHBOR_PREFETCH_COUNT] = value.coerceIn(0, MAX_NEIGHBOR_PREFETCH_COUNT) }` |
| app/src/main/java/com/songguomusic/app/data/prefs/SettingsRepository.kt:167 | 范围前提 | `val imageCacheCapacityMb: Flow<Int> = store.data.map { (it[Keys.IMAGE_CACHE_CAPACITY_MB] ?: 1024).coerceIn(512, 4096) }` |
| app/src/main/java/com/songguomusic/app/data/prefs/SettingsRepository.kt:168 | 范围前提 | `val audioCacheCapacityMb: Flow<Int> = store.data.map { (it[Keys.AUDIO_CACHE_CAPACITY_MB] ?: 1024).coerceIn(512, 4096) }` |
| app/src/main/java/com/songguomusic/app/data/prefs/SettingsRepository.kt:169 | 范围前提 | `val imageRequestConcurrency: Flow<Int> = store.data.map { (it[Keys.IMAGE_REQUEST_CONCURRENCY] ?: 4).coerceIn(2, 12) }` |
| app/src/main/java/com/songguomusic/app/data/prefs/SettingsRepository.kt:170 | 范围前提 | `suspend fun setImageCacheCapacityMb(value: Int) { store.edit { it[Keys.IMAGE_CACHE_CAPACITY_MB] = value.coerceIn(512, 4096) } }` |
| app/src/main/java/com/songguomusic/app/data/prefs/SettingsRepository.kt:171 | 范围前提 | `suspend fun setAudioCacheCapacityMb(value: Int) { store.edit { it[Keys.AUDIO_CACHE_CAPACITY_MB] = value.coerceIn(512, 4096) } }` |
| app/src/main/java/com/songguomusic/app/data/prefs/SettingsRepository.kt:172 | 范围前提 | `suspend fun setImageRequestConcurrency(value: Int) { store.edit { it[Keys.IMAGE_REQUEST_CONCURRENCY] = value.coerceIn(2, 12) } }` |
| app/src/main/java/com/songguomusic/app/data/prefs/SettingsRepository.kt:261 | 前置条件/失败分支 | `require(crop == null \|\| crop.valid())` |
| app/src/main/java/com/songguomusic/app/data/prefs/SettingsRepository.kt:351 | 前置条件/失败分支 | `require(source == "LOCAL" \|\| isOnlineListeningSource(source))` |
| app/src/main/java/com/songguomusic/app/data/prefs/SettingsRepository.kt:388 | 范围前提 | `.coerceIn(-LYRICS_OFFSET_LIMIT_MS, LYRICS_OFFSET_LIMIT_MS)` |
| app/src/main/java/com/songguomusic/app/data/prefs/SettingsRepository.kt:394 | 范围前提 | `.coerceIn(MIN_LYRICS_FONT_SIZE_SP, MAX_LYRICS_FONT_SIZE_SP)` |
| app/src/main/java/com/songguomusic/app/data/prefs/SettingsRepository.kt:421 | 索引前提 | `.map { preferences -> preferences[source] ?: defaultPlaybackQuality(source) }` |
| app/src/main/java/com/songguomusic/app/data/prefs/SettingsRepository.kt:434 | 范围前提 | `.coerceIn(-LYRICS_OFFSET_LIMIT_MS, LYRICS_OFFSET_LIMIT_MS)` |
| app/src/main/java/com/songguomusic/app/data/prefs/SettingsRepository.kt:441 | 范围前提 | `.coerceIn(MIN_LYRICS_FONT_SIZE_SP, MAX_LYRICS_FONT_SIZE_SP)` |
| app/src/main/java/com/songguomusic/app/data/prefs/SettingsRepository.kt:457 | 索引前提 | `preferences[key] = normalizePlaybackQuality(source, quality).name` |
| app/src/main/java/com/songguomusic/app/data/remote/ExperimentalMusicProviders.kt:94 | 索引前提 | `song.platformData[key]?.trim()?.lowercase()?.takeIf { it.length == 32 }` |
| app/src/main/java/com/songguomusic/app/data/remote/ExperimentalMusicProviders.kt:146 | 索引前提 | `fields[quality].orEmpty().mapNotNull { (rawHash, apiQuality, privilegedQuality) ->` |
| app/src/main/java/com/songguomusic/app/data/remote/ExperimentalMusicProviders.kt:195 | 主线程/线程切换 | `private suspend fun searchQq(query: String, limit: Int, offset: Int): List<Song> = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/ExperimentalMusicProviders.kt:226 | 主线程/线程切换 | `withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/ExperimentalMusicProviders.kt:249 | 索引前提 | `).firstNotNullOfOrNull { key -> cookieValues[key]?.takeIf(String::isNotBlank) }.orEmpty()` |
| app/src/main/java/com/songguomusic/app/data/remote/ExperimentalMusicProviders.kt:276 | 索引前提 | `val response = postJson(QQ_API, payload, cookie, coroutineContext[Job])` |
| app/src/main/java/com/songguomusic/app/data/remote/ExperimentalMusicProviders.kt:332 | 主线程/线程切换 | `private suspend fun searchKugou(query: String, limit: Int, offset: Int): List<Song> = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/ExperimentalMusicProviders.kt:405 | 主线程/线程切换 | `private suspend fun searchQishui(query: String, limit: Int, offset: Int): List<Song> = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/ExperimentalMusicProviders.kt:407 | 范围前提 | `"?keyword=${encode(query)}&search_type=music&limit=${limit.coerceIn(1, 30)}&real_offset=${offset.coerceAtLeast(0)}&search_source=qishui"` |
| app/src/main/java/com/songguomusic/app/data/remote/ExperimentalMusicProviders.kt:434 | 主线程/线程切换 | `withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/ExperimentalMusicProviders.kt:455 | 索引前提 | `cancellationJob = coroutineContext[Job],` |
| app/src/main/java/com/songguomusic/app/data/remote/ExperimentalMusicProviders.kt:474 | 索引前提 | `cancellationJob = coroutineContext[Job],` |
| app/src/main/java/com/songguomusic/app/data/remote/ExperimentalMusicProviders.kt:493 | 索引前提 | `cancellationJob = coroutineContext[Job],` |
| app/src/main/java/com/songguomusic/app/data/remote/ExperimentalMusicProviders.kt:517 | 索引前提 | `cancellationJob = coroutineContext[Job],` |
| app/src/main/java/com/songguomusic/app/data/remote/ExperimentalMusicProviders.kt:605 | 前置条件/失败分支 | `check(response.isSuccessful) { "HTTP ${response.code}" }` |
| app/src/main/java/com/songguomusic/app/data/remote/ExperimentalMusicProviders.kt:614 | 索引前提 | `private fun JsonObject.obj(key: String): JsonObject? = this[key] as? JsonObject` |
| app/src/main/java/com/songguomusic/app/data/remote/ExperimentalMusicProviders.kt:615 | 索引前提 | `private fun JsonObject.array(key: String): JsonArray? = this[key] as? JsonArray` |
| app/src/main/java/com/songguomusic/app/data/remote/ExperimentalMusicProviders.kt:616 | 索引前提 | `private fun JsonObject.string(key: String): String? = this[key]?.jsonPrimitive?.contentOrNull` |
| app/src/main/java/com/songguomusic/app/data/remote/ExperimentalMusicProviders.kt:618 | 索引前提 | `this[key]?.jsonPrimitive?.longOrNull ?: this[key]?.jsonPrimitive?.contentOrNull?.toLongOrNull()` |
| app/src/main/java/com/songguomusic/app/data/remote/ExperimentalMusicProviders.kt:871 | 索引前提 | `when (val value = container[key]) {` |
| app/src/main/java/com/songguomusic/app/data/remote/ExperimentalMusicProviders.kt:885 | 索引前提 | `(element[key] as? kotlinx.serialization.json.JsonPrimitive)?.contentOrNull?.takeIf(String::isNotBlank)` |
| app/src/main/java/com/songguomusic/app/data/remote/ExperimentalMusicProviders.kt:893 | 索引前提 | `element[key]?.jsonPrimitive?.longOrNull` |
| app/src/main/java/com/songguomusic/app/data/remote/ExperimentalMusicProviders.kt:894 | 索引前提 | `?: element[key]?.jsonPrimitive?.contentOrNull?.toLongOrNull()` |
| app/src/main/java/com/songguomusic/app/data/remote/ExperimentalMusicProviders.kt:956 | 索引前提 | `.firstNotNullOfOrNull { values[it]?.takeIf(String::isNotBlank) }.orEmpty()` |
| app/src/main/java/com/songguomusic/app/data/remote/ExperimentalMusicProviders.kt:968 | 索引前提 | `for (index in 0 until 8) result = (result shl 8) or (bytes[index].toLong() and 0xff)` |
| app/src/main/java/com/songguomusic/app/data/remote/KugouCommentsRepository.kt:82 | 前置条件/失败分支 | `val target = entry.target ?: error("酷狗未提供这条评论的回复入口")` |
| app/src/main/java/com/songguomusic/app/data/remote/KugouCommentsRepository.kt:125 | 前置条件/失败分支 | `check(userId != null && userId == expectedUserId && token != null) {` |
| app/src/main/java/com/songguomusic/app/data/remote/KugouCommentsRepository.kt:186 | 前置条件/失败分支 | `check(song.source == MusicSource.KUGOU)` |
| app/src/main/java/com/songguomusic/app/data/remote/KugouCommentsRepository.kt:189 | 前置条件/失败分支 | `?: error("这首酷狗歌曲缺少评论所需的曲目编号")` |
| app/src/main/java/com/songguomusic/app/data/remote/KugouCommentsRepository.kt:262 | 前置条件/失败分支 | `if (status in setOf("0", "false") \|\| (code != null && code != 0L && code != 200L)) error(fallback)` |
| app/src/main/java/com/songguomusic/app/data/remote/KugouCommentsRepository.kt:265 | 前置条件/失败分支 | `) error("酷狗评论发送结果未确认，请先查看评论列表")` |
| app/src/main/java/com/songguomusic/app/data/remote/KugouCommentsRepository.kt:272 | 前置条件/失败分支 | `check(total != null \|\| rows.isNotEmpty() \|\| data["list"] is JsonArray) { "酷狗没有返回有效的评论列表" }` |
| app/src/main/java/com/songguomusic/app/data/remote/KugouCommentsRepository.kt:300 | 前置条件/失败分支 | `check(rows.isEmpty() \|\| entries.isNotEmpty()) { "酷狗缺少评论编号，请稍后重试" }` |
| app/src/main/java/com/songguomusic/app/data/remote/KugouCommentsRepository.kt:308 | 前置条件/失败分支 | `check(total != null \|\| rows.isNotEmpty() \|\| data["list"] is JsonArray) { "酷狗没有返回有效的回复列表" }` |
| app/src/main/java/com/songguomusic/app/data/remote/KugouCommentsRepository.kt:313 | 前置条件/失败分支 | `check(rows.isEmpty() \|\| replies.isNotEmpty()) { "酷狗缺少回复编号，请稍后重试" }` |
| app/src/main/java/com/songguomusic/app/data/remote/KugouCommentsRepository.kt:358 | 索引前提 | `(this[it] as? JsonPrimitive)?.contentOrNull?.takeIf(String::isNotBlank)` |
| app/src/main/java/com/songguomusic/app/data/remote/KugouCommentsRepository.kt:362 | 索引前提 | `(this[it] as? JsonArray)?.takeIf { rows -> rows.isNotEmpty() }` |
| app/src/main/java/com/songguomusic/app/data/remote/KugouCookies.kt:34 | 前置条件/失败分支 | `if (requireAccount) check(userId.isNotBlank() && token.isNotBlank()) { "酷狗登录缺少 userid/token" }` |
| app/src/main/java/com/songguomusic/app/data/remote/KugouLyricsProvider.kt:34 | 主线程/线程切换 | `override suspend fun fetch(song: Song): PlatformLyricsPayload? = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/KugouLyricsProvider.kt:101 | 索引前提 | `private fun JsonObject.array(key: String): JsonArray? = this[key] as? JsonArray` |
| app/src/main/java/com/songguomusic/app/data/remote/KugouLyricsProvider.kt:102 | 索引前提 | `private fun JsonObject.string(key: String): String? = this[key]?.jsonPrimitive?.contentOrNull` |
| app/src/main/java/com/songguomusic/app/data/remote/KugouLyricsProvider.kt:104 | 索引前提 | `this[key]?.jsonPrimitive?.longOrNull ?: this[key]?.jsonPrimitive?.contentOrNull?.toLongOrNull()` |
| app/src/main/java/com/songguomusic/app/data/remote/KugouLyricsProvider.kt:185 | 索引前提 | `decoded[index] = (decoded[index].toInt() xor KRC_XOR_KEY[(index - KRC_HEADER.size) % KRC_XOR_KEY.size].toInt()).toByte()` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:190 | 协程所有权 | `private val cacheRefreshScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:224 | 索引前提 | `PlaylistSongsSnapshot(accountId?.toString(), cached[playlistId]?.takeIf { it.accountId == accountId }?.value)` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:227 | 索引前提 | `states[playlistId]?.takeIf {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:274 | 索引前提 | `val encrypted = prefs[encryptedCookieKey] ?: return@map null` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:275 | 索引前提 | `val profileJson = prefs[profileKey] ?: return@map null` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:280 | 主线程/线程切换 | `withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:338 | 前置条件/失败分支 | `?: error("网易云没有返回登录二维码")` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:343 | 前置条件/失败分支 | `val response = cryptoClient.check(ticket.key)` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:437 | 索引前提 | `next[playlistId] = ScopedRefresh(owner, state)` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:504 | 主线程/线程切换 | `suspend fun restoreCachedPlaylists() = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:530 | 前置条件/失败分支 | `val current = session.first() ?: error("请先登录网易云")` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:531 | 前置条件/失败分支 | `check(expectedOwner == null \|\| (expectedOwner.isNotBlank() && current.profile.userId.toString() == expectedOwner)) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:537 | 前置条件/失败分支 | `val rows = raw["data"] as? JsonArray ?: error("网易云专辑目录响应不完整")` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:538 | 前置条件/失败分支 | `check(rows.all { row ->` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:542 | 前置条件/失败分支 | `check(flags.all { (raw[it] as? JsonPrimitive)?.contentOrNull in setOf("true", "false", "1", "0") }) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:542 | 索引前提 | `check(flags.all { (raw[it] as? JsonPrimitive)?.contentOrNull in setOf("true", "false", "1", "0") }) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:545 | 前置条件/失败分支 | `check(flags.map { (raw[it] as? JsonPrimitive)?.contentOrNull in setOf("true", "1") }.distinct().size <= 1) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:545 | 索引前提 | `check(flags.map { (raw[it] as? JsonPrimitive)?.contentOrNull in setOf("true", "1") }.distinct().size <= 1) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:548 | 索引前提 | `val more = flags.firstOrNull()?.let { (raw[it] as? JsonPrimitive)?.contentOrNull }` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:549 | 前置条件/失败分支 | `check(rows.isNotEmpty() \|\| more !in setOf("true", "1")) { "网易云专辑目录分页不完整" }` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:552 | 前置条件/失败分支 | `?: error("网易云未返回完整专辑分页依据，暂时无法确认收藏状态")` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:554 | 前置条件/失败分支 | `check(rows.isNotEmpty() \|\| end >= total) { "网易云专辑目录分页不完整" }` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:555 | 前置条件/失败分支 | `check(end <= Int.MAX_VALUE) { "网易云专辑目录分页超出支持范围" }` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:559 | 前置条件/失败分支 | `check(session.first()?.profile?.userId == current.profile.userId) { "账号已变化，请刷新" }` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:565 | 前置条件/失败分支 | `require(albumId > 0L && expectedOwner.isNotBlank()) { "缺少有效的专辑或账号标识" }` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:566 | 前置条件/失败分支 | `val current = session.first() ?: error("请先登录网易云音乐")` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:567 | 前置条件/失败分支 | `check(current.profile.userId.toString() == expectedOwner) { "网易云音乐账号已变化，请重新读取" }` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:569 | 前置条件/失败分支 | `check(response.code == 200) { "网易云音乐未确认专辑收藏操作，请先重新读取收藏状态" }` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:570 | 前置条件/失败分支 | `check(session.first()?.profile?.userId == current.profile.userId) { "网易云音乐账号已变化，请重新读取" }` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:576 | 主线程/线程切换 | `): List<RemotePlaylist> = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:603 | 前置条件/失败分支 | `check(response.playlist.all { it.id > 0 && it.trackCount >= 0 }) { "网易云歌单目录响应不完整" }` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:654 | 前置条件/失败分支 | `require(normalizedName.isNotEmpty()) { "歌单名称不能为空" }` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:655 | 前置条件/失败分支 | `val current = session.first() ?: error("请先登录网易云音乐")` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:661 | 前置条件/失败分支 | `error(` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:669 | 前置条件/失败分支 | `?: error("网易云已响应创建请求，但未返回有效歌单")` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:742 | 前置条件/失败分支 | `require(playlistId > 0L) { "网易云歌单 ID 无效" }` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:743 | 前置条件/失败分支 | `val current = session.first() ?: error("请先登录网易云音乐")` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:755 | 前置条件/失败分支 | `?: error("未找到该网易云歌单，请刷新后重试")` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:756 | 前置条件/失败分支 | `check(!target.favorite) { "“我喜欢的音乐”是系统歌单，不能删除" }` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:757 | 前置条件/失败分支 | `if (ownedOnly) check(target.owned) { "只能删除自己创建的网易云歌单" }` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:766 | 前置条件/失败分支 | `error(` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:807 | 主线程/线程切换 | `suspend fun restoreLikedSongs() = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:855 | 前置条件/失败分支 | `if (response.code != 200) error("网易云喜欢列表加载失败（${response.code}）")` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:887 | 前置条件/失败分支 | `val current = session.first() ?: error("请先登录网易云音乐")` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:888 | 前置条件/失败分支 | `check(expectedOwner == null \|\| current.profile.userId.toString() == expectedOwner) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:902 | 前置条件/失败分支 | `error(response.message.ifBlank { response.msg.ifBlank { "网易云收藏操作失败（${response.code}）" } })` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:923 | 前置条件/失败分支 | `if (current.any { it.id == songId }) current else listOf(checkNotNull(song)) + current` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:965 | 前置条件/失败分支 | `val current = session.first() ?: error("请先登录网易云音乐")` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:969 | 前置条件/失败分支 | `check(expectedOwner == null \|\| current.profile.userId.toString() == expectedOwner) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:974 | 前置条件/失败分支 | `error(response.message.ifBlank { response.msg.ifBlank { "网易云歌单操作失败（${response.code}）" } })` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:981 | 前置条件/失败分支 | `else if (current.any { it.id == songId }) current else listOf(checkNotNull(song)) + current` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1038 | 主线程/线程切换 | `): Pair<RemotePlaylist?, List<Song>> = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1040 | 前置条件/失败分支 | `require(playlistId > 0L) { "网易云歌单 ID 无效" }` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1041 | 前置条件/失败分支 | `val current = session.first() ?: error("请先登录网易云音乐")` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1082 | 索引前提 | `val state = songRefresh.value[playlistId]?.takeIf { it.owner == owner }?.state ?: MetadataRefreshState()` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1115 | 前置条件/失败分支 | `val playlist = detail.playlist ?: error("网易云未返回完整歌单资料")` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1116 | 前置条件/失败分支 | `check(playlist.id == playlistId) { "网易云返回了其他歌单" }` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1209 | 主线程/线程切换 | `private suspend fun readDailySongsFromDisk(accountId: String): CachedNeteaseDailySongs? = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1212 | 索引前提 | `.first()[dailySongsCacheKey]` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1233 | 索引前提 | `prefs[dailySongsCacheKey] = json.encodeToString(payload)` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1243 | 主线程/线程切换 | `private suspend fun readRadarFromDisk(accountId: String): CachedPrivateRadarPayload? = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1246 | 索引前提 | `.first()[privateRadarCacheKey]` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1256 | 索引前提 | `if (privateRadarCache.value == payload) prefs[privateRadarCacheKey] = json.encodeToString(payload)` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1277 | 主线程/线程切换 | `): List<Song> = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1433 | 前置条件/失败分支 | `require(songId > 0L) { "无效的网易云歌曲 ID" }` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1435 | 范围前提 | `val safeSize = pageSize.coerceIn(10, 50)` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1461 | 前置条件/失败分支 | `require(songId > 0L) { "无效的网易云歌曲 ID" }` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1462 | 前置条件/失败分支 | `require(parentCommentId > 0L) { "无效的网易云评论 ID" }` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1463 | 范围前提 | `val safeSize = pageSize.coerceIn(10, 50)` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1515 | 索引前提 | `val cached = commentVoiceUrlCache[nosKey] ?: return null` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1524 | 索引前提 | `commentVoiceUrlCache[nosKey] = CachedCommentVoiceUrl(` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1544 | 前置条件/失败分支 | `val current = session.first() ?: error("请先登录网易云音乐")` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1546 | 前置条件/失败分支 | `require(normalized.isNotEmpty()) { "评论内容不能为空" }` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1547 | 前置条件/失败分支 | `require(normalized.length <= 280) { "评论最多 280 个字" }` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1548 | 前置条件/失败分支 | `replyToCommentId?.let { require(it > 0L) { "无效的网易云评论 ID" } }` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1556 | 前置条件/失败分支 | `error(response.message.ifBlank {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1563 | 前置条件/失败分支 | `val current = session.first() ?: error("请先登录网易云音乐")` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1571 | 前置条件/失败分支 | `error(response.message.ifBlank {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1663 | 索引前提 | `it[encryptedCookieKey] = encrypted` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1664 | 索引前提 | `it[profileKey] = profileJson` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1715 | 索引前提 | `if (name.isNotBlank() && '=' in pair) entries[name] = pair.substringAfter('=')` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1757 | 主线程/线程切换 | `suspend fun createKey(): NeteaseQrKeyResponse = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1762 | 前置条件/失败分支 | `suspend fun check(key: String): QrCheckEnvelope = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1762 | 主线程/线程切换 | `suspend fun check(key: String): QrCheckEnvelope = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1774 | 主线程/线程切换 | `withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1789 | 主线程/线程切换 | `withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1798 | 主线程/线程切换 | `withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1812 | 主线程/线程切换 | `withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1823 | 主线程/线程切换 | `suspend fun collectionPage(cookie: String, artists: Boolean, offset: Int): JsonObject = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1831 | 主线程/线程切换 | `withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1847 | 主线程/线程切换 | `): NeteaseMutationResponse = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1862 | 主线程/线程切换 | `withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1880 | 主线程/线程切换 | `): String = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1907 | 主线程/线程切换 | `): String = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1926 | 主线程/线程切换 | `): String? = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1942 | 主线程/线程切换 | `): NeteaseMutationResponse = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:1961 | 主线程/线程切换 | `): NeteaseMutationResponse = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:2031 | 前置条件/失败分支 | `if (!response.isSuccessful \|\| body.isBlank()) error("网易云账号接口异常（${response.code}）")` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:2073 | 前置条件/失败分支 | `if (!response.isSuccessful \|\| body.isBlank()) error("网易云账号写入接口异常（${response.code}）")` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseAccountRepository.kt:2128 | 前置条件/失败分支 | `require(bytes.size > 12) { "Invalid encrypted session" }` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseComments.kt:133 | 前置条件/失败分支 | `require(songId > 0L) { "无效的网易云歌曲 ID" }` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseComments.kt:134 | 前置条件/失败分支 | `require(parentCommentId > 0L) { "无效的网易云评论 ID" }` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseComments.kt:135 | 前置条件/失败分支 | `require(pageSize > 0) { "无效的网易云评论分页大小" }` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseComments.kt:160 | 前置条件/失败分支 | `require(songId > 0L) { "无效的网易云歌曲 ID" }` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseComments.kt:161 | 前置条件/失败分支 | `replyToCommentId?.let { require(it > 0L) { "无效的网易云评论 ID" } }` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseComments.kt:199 | 前置条件/失败分支 | `error(message?.takeIf(String::isNotBlank) ?: "网易云评论加载失败（$code）")` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseComments.kt:226 | 前置条件/失败分支 | `check(matches) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseComments.kt:241 | 前置条件/失败分支 | `error(message?.takeIf(String::isNotBlank) ?: "网易云评论回复加载失败（$code）")` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseComments.kt:552 | 索引前提 | `val resolved = resolvedUrls[nosKey]?.takeIf(::isHttpUrl) ?: return@map comment` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseComments.kt:812 | 索引前提 | `private fun JsonObject.obj(key: String): JsonObject? = this[key] as? JsonObject` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseComments.kt:813 | 索引前提 | `private fun JsonObject.array(key: String): JsonArray? = this[key] as? JsonArray` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseComments.kt:814 | 索引前提 | `private fun JsonObject.string(key: String): String? = (this[key] as? JsonPrimitive)?.contentOrNull` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseComments.kt:815 | 索引前提 | `private fun JsonObject.long(key: String): Long? = (this[key] as? JsonPrimitive)?.longOrNull` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseComments.kt:816 | 索引前提 | `private fun JsonObject.boolean(key: String): Boolean? = (this[key] as? JsonPrimitive)?.booleanOrNull` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseComments.kt:818 | 索引前提 | `val element = this[key]` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseFavoriteIndex.kt:51 | 索引前提 | `id.toLongOrNull()?.let { confirmed[it] = liked }` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseFavoriteIndex.kt:60 | 索引前提 | `fun lookup(songId: Long): Boolean? = pending[songId]?.liked` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseFavoriteIndex.kt:61 | 索引前提 | `?: confirmed[songId] ?: if (complete) false else null` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseFavoriteIndex.kt:83 | 索引前提 | `if (!protected && (!fromDisk \|\| unknown) && confirmed[id] != true) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseFavoriteIndex.kt:84 | 索引前提 | `confirmed[id] = true` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseFavoriteIndex.kt:105 | 索引前提 | `val previous = confirmed[id] ?: if (complete) false else null` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseFavoriteIndex.kt:111 | 索引前提 | `} else incoming[id] = previous` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseFavoriteIndex.kt:126 | 索引前提 | `pending[songId] = mutation` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseLyricsProvider.kt:242 | 主线程/线程切换 | `): NeteaseLyricFields = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseLyricsProvider.kt:245 | 前置条件/失败分支 | `?: error("网易云歌词响应格式异常")` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseLyricsProvider.kt:247 | 前置条件/失败分支 | `check(code == null \|\| code == 200L) { "网易云歌词接口异常（$code）" }` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseLyricsProvider.kt:297 | 前置条件/失败分支 | `error("网易云歌词接口异常（${response.code}）")` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseLyricsProvider.kt:312 | 索引前提 | `((this[key] as? JsonObject)?.get("lyric") as? JsonPrimitive)?.contentOrNull` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseQualityCatalog.kt:56 | 索引前提 | `val files = keys.map { data[it] }` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseQualityCatalog.kt:86 | 索引前提 | `val checkedAt = platformData[CatalogCheckedAtKey]?.toLongOrNull() ?: return false` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseQualityCatalog.kt:87 | 索引前提 | `return platformData[CatalogVersionKey] == CatalogVersion &&` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseXeapiClient.kt:68 | 主线程/线程切换 | `withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseXeapiClient.kt:78 | 主线程/线程切换 | `): NeteasePlaybackResponse = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseXeapiClient.kt:79 | 前置条件/失败分支 | `check(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseXeapiClient.kt:128 | 前置条件/失败分支 | `check(response.isSuccessful && body.isNotBlank()) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseXeapiClient.kt:133 | 前置条件/失败分支 | `check(payload["code"]?.jsonPrimitive?.longOrNull == 200L) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseXeapiClient.kt:136 | 前置条件/失败分支 | `val data = payload["data"]?.jsonObject ?: error("NetEase XEAPI key response missing data")` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseXeapiClient.kt:139 | 前置条件/失败分支 | `check(responseTimestamp.isNotBlank() && MessageDigest.isEqual(` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseXeapiClient.kt:144 | 前置条件/失败分支 | `?: error("NetEase XEAPI key response missing encrypted data")` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseXeapiClient.kt:153 | 前置条件/失败分支 | `?: error("NetEase XEAPI key response missing public key"),` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseXeapiClient.kt:156 | 前置条件/失败分支 | `check(rawPublicKey.size == 32) { "NetEase XEAPI public key has invalid length" }` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseXeapiClient.kt:161 | 前置条件/失败分支 | `?: error("NetEase XEAPI key response missing session token"),` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseXeapiClient.kt:213 | 前置条件/失败分支 | `check(response.isSuccessful && responseBytes.isNotEmpty()) {` |
| app/src/main/java/com/songguomusic/app/data/remote/NeteaseXeapiClient.kt:277 | 索引前提 | `(input[index].toInt() xor mask[index and 0x0f].toInt()).toByte()` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:176 | 索引前提 | `(container[key] as? JsonArray).orEmpty().forEach { raw ->` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:216 | 索引前提 | `fun primitive(key: String) = (item[key] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:264 | 索引前提 | `root[key]?.jsonPrimitive?.longOrNull ?: root[key]?.jsonPrimitive?.contentOrNull?.toLongOrNull()` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:322 | 索引前提 | `val value = identity[key]?.jsonPrimitive ?: return false` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:365 | 协程所有权 | `private val verificationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:406 | 索引前提 | `snapshots[playlistId]?.takeIf { it.accountId == owner } ?: PlaylistSongsSnapshot(owner, null)` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:427 | 索引前提 | `states[source]?.takeIf { it.owner.accountId == active?.userId.orEmpty() &&` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:428 | 索引前提 | `it.owner.epoch == epochs[source] }?.state ?: MetadataRefreshState()` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:438 | 索引前提 | `it.owner.epoch == epochs[source] }?.state ?: MetadataRefreshState()` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:484 | 索引前提 | `pluginAccountEpochs.update { it + (pluginId to ((it[pluginId] ?: 0L) + 1L)) }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:517 | 索引前提 | `playlistSongsCache.update { values -> values[key]?.let { values + (key to it.copy(loadedAt = 0L)) } ?: values }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:552 | 索引前提 | `metadataEpochs.update { it + (source to ((it[source] ?: 0L) + 1L)) }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:568 | 索引前提 | `if ((metadataCredentialChanges[source] ?: 0) > 0) throw CancellationException("Account changing")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:569 | 索引前提 | `val previous = metadataOwners[source]` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:572 | 索引前提 | `MetadataOwner(source, accountId, metadataEpochs.value[source] ?: 0L, hash)` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:573 | 索引前提 | `.also { metadataOwners[source] = it }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:607 | 索引前提 | `metadataCredentialChanges[source] = (metadataCredentialChanges[source] ?: 0) + 1` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:615 | 索引前提 | `val remaining = (metadataCredentialChanges[source] ?: 1) - 1` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:616 | 索引前提 | `if (remaining == 0) metadataCredentialChanges.remove(source) else metadataCredentialChanges[source] = remaining` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:627 | 索引前提 | `next[key] = ScopedRefresh(owner, state)` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:653 | 主线程/线程切换 | `private suspend fun readDailySongsFromDisk(source: MusicSource, accountId: String): CachedPlatformDailyPayload? = withContext(Dispatchers.IO) { runCatching {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:656 | 索引前提 | `.first()[key]` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:665 | 索引前提 | `val latest = dailySongsCache.value[source]` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:667 | 索引前提 | `prefs[key] = json.encodeToString(payload)` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:689 | 索引前提 | `refreshed[source]?.takeIf { cached ->` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:740 | 索引前提 | `return "plugin:$pluginId:${plugin.contentHash}:${musicPlugins.accountScope(pluginId)}:${pluginAccountEpochs.value[pluginId] ?: 0L}"` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:788 | 前置条件/失败分支 | `?: error("未找到该${source.displayName}歌单")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:794 | 前置条件/失败分支 | `val pluginId = pluginApp.pluginIdForPlaylist(playlistId) ?: error("插件歌单来源无效")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:795 | 前置条件/失败分支 | `val owner = pluginAccountOwner(pluginId) ?: error("请先启用该音源")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:797 | 前置条件/失败分支 | `check(pluginAccountOwner(pluginId) == owner) { "插件账号已切换，请刷新后重试" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:798 | 索引前提 | `pluginPlaylistOwners[playlistId] = owner` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:799 | 索引前提 | `playlistCache.update { all -> all + (source to (all[source].orEmpty().filterNot { it.id == playlistId } + metadata)) }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:817 | 范围前提 | `val size = limit.coerceIn(1, 100)` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:842 | 主线程/线程切换 | `suspend fun refreshSession(source: MusicSource): PlatformSession? = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:863 | 前置条件/失败分支 | `require(source in setOf(MusicSource.QQ, MusicSource.KUGOU, MusicSource.QISHUI)) { "该音源不使用网页 Cookie 登录" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:883 | 前置条件/失败分支 | `check(!encrypted.isNullOrBlank()) { "请先扫码登录${edition.displayName}" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:889 | 前置条件/失败分支 | `check(session.loggedIn) { session.message.ifBlank { "${source.displayName}登录票据不完整" } }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:958 | 主线程/线程切换 | `withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1012 | 索引前提 | `favoriteStates[source]?.bind("")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1024 | 主线程/线程切换 | `suspend fun restoreLiked(source: MusicSource) = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1052 | 索引前提 | `if (pluginFavoriteOwners[pluginId] != musicPlugins.accountScope(pluginId)) return null` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1070 | 索引前提 | `val lease = favoriteStateLock.withLock { favoriteStates[source]?.beginRead() }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1075 | 索引前提 | `favoriteStateLock.withLock { favoriteStates[source]?.endRead(lease) }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1081 | 主线程/线程切换 | `suspend fun restoreCachedPlaylists(source: MusicSource) = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1087 | 索引前提 | `if (restoredCatalogAccounts[source] == owner.accountId) return@withLock` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1088 | 索引前提 | `restoredCatalogAccounts[source] = owner.accountId` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1092 | 索引前提 | `if (metadataOwners[source] != owner) throw CancellationException("Account changed")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1105 | 主线程/线程切换 | `): List<Song> = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1106 | 前置条件/失败分支 | `require(source in setOf(MusicSource.QQ, MusicSource.KUGOU)) { "${source.displayName}不支持账号日推" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1118 | 索引前提 | `fun freshCache(): CachedDailySongs? = dailySongsCache.value[source]?.takeIf {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1130 | 索引前提 | `if (dailySongsCache.value[source] == null) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1144 | 索引前提 | `dailySongsCache.value[source]?.let(::publish)` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1145 | 索引前提 | `dailySongsCache.value[source]?.takeIf { it.date == targetWindow }?.songs?.let { return@withLock it }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1146 | 索引前提 | `staleFallback = staleFallback ?: dailySongsCache.value[source]?.songs?.takeIf { it.isNotEmpty() }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1149 | 索引前提 | `dailySongsCache.value[source]?.takeIf { it.date == targetWindow && it.loadedAt >= requestedAt }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1189 | 主线程/线程切换 | `suspend fun toggleLiked(song: Song, currentlyLiked: Boolean, expectedOwner: String? = null): Boolean = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1197 | 前置条件/失败分支 | `check(expectedOwner == null \|\| (expectedOwner.isNotBlank() && requestedAccount == expectedOwner)) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1200 | 前置条件/失败分支 | `check(expectedOwner == null \|\| song.source == MusicSource.QQ \|\| song.source == MusicSource.KUGOU) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1208 | 前置条件/失败分支 | `check(session(song.source).first()?.userId == requestedAccount) { "音乐账号已切换，请重试" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1212 | 前置条件/失败分支 | `check(inspectSession(song.source, it).userId == requestedAccount) { "音乐账号已切换，请重试" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1217 | 前置条件/失败分支 | `check(requestedState == null \|\| favoriteStates[song.source]?.isCurrent(requestedState) == true) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1231 | 前置条件/失败分支 | `MusicSource.QQ -> qqSetLiked(song, target, checkNotNull(boundCookie))` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1232 | 前置条件/失败分支 | `MusicSource.KUGOU -> kugouSetLiked(song, target, checkNotNull(boundCookie))` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1234 | 前置条件/失败分支 | `else -> error("${song.source.displayName}不属于平台账号写入")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1302 | 主线程/线程切换 | `suspend fun refreshLiked(song: Song): Boolean = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1339 | 前置条件/失败分支 | `val pluginId = requireNotNull(song.pluginId) { "歌曲缺少插件来源" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1340 | 前置条件/失败分支 | `val trackId = song.remoteId ?: error("歌曲缺少原始编号")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1342 | 前置条件/失败分支 | `val requestedOwner = pluginAccountOwner(pluginId) ?: error("请先启用该音源")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1343 | 前置条件/失败分支 | `check(expectedOwner == null \|\| expectedOwner == requestedOwner) { "插件账号已切换，请刷新后重试" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1345 | 前置条件/失败分支 | `check(pluginAccountOwner(pluginId) == requestedOwner) { "插件账号已切换，请刷新后重试" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1350 | 前置条件/失败分支 | `check(pluginAccountOwner(pluginId) == requestedOwner) { "插件账号已切换，请刷新后重试" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1359 | 前置条件/失败分支 | `check(pluginAccountOwner(pluginId) == requestedOwner) { "插件账号已切换，请刷新后重试" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1380 | 前置条件/失败分支 | `val pluginId = requireNotNull(song.pluginId) { "歌曲缺少插件来源" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1381 | 前置条件/失败分支 | `val trackId = song.remoteId ?: error("歌曲缺少原始编号")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1384 | 前置条件/失败分支 | `val requestedOwner = pluginAccountOwner(pluginId) ?: error("请先启用该音源")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1389 | 前置条件/失败分支 | `}, expectedAccountScope = owner) as? JsonObject ?: error("插件未返回收藏状态")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1390 | 前置条件/失败分支 | `val liked = (result[trackId] as? JsonPrimitive)?.booleanOrNull ?: error("插件未返回这首歌的收藏状态")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1390 | 索引前提 | `val liked = (result[trackId] as? JsonPrimitive)?.booleanOrNull ?: error("插件未返回这首歌的收藏状态")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1394 | 前置条件/失败分支 | `error("插件账号已切换，请刷新后重试")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1421 | 前置条件/失败分支 | `?: error("QQ 喜欢列表响应不完整，保留已有收藏状态")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1422 | 前置条件/失败分支 | `check(payload is JsonArray \|\| payload is JsonObject) { "QQ 喜欢列表响应格式异常" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1432 | 前置条件/失败分支 | `?: error("酷狗喜欢歌单尚未加载，保留已有收藏状态")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1451 | 索引前提 | `?: pluginPlaylistOwners[playlistId]` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1457 | 索引前提 | `fun cachedPlaylists(source: MusicSource): List<PlatformPlaylist> = playlistCache.value[source].orEmpty().filter { playlist ->` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1469 | 前置条件/失败分支 | `val before = session(source).first()?.takeIf { it.loggedIn } ?: error("请先登录${source.displayName}")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1470 | 前置条件/失败分支 | `check(expectedOwner == null \|\| (expectedOwner.isNotBlank() && before.userId == expectedOwner)) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1477 | 索引前提 | `val euin = listOf("encryptUin", "euin", "wxuin").firstNotNullOfOrNull { values[it]?.takeIf(String::isNotBlank) }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1482 | 前置条件/失败分支 | `} ?: error("QQ 账号缺少收藏目录标识，请重新登录")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1484 | 索引前提 | `.firstNotNullOfOrNull { values[it]?.takeIf(String::isNotBlank) }.orEmpty()` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1502 | 前置条件/失败分支 | `check(raw.firstLong("code") == 0L) { "QQ 音乐专辑目录读取未确认" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1503 | 前置条件/失败分支 | `val data = raw.obj("req")?.obj("data") ?: error("QQ 音乐专辑目录响应不完整")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1504 | 前置条件/失败分支 | `val rows = data.array("v_list") ?: error("QQ 音乐专辑目录响应不完整")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1505 | 前置条件/失败分支 | `check(rows.all { row -> (row as? JsonObject)?.firstText("mid", "albumMid")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1510 | 前置条件/失败分支 | `check(flags.all { (data[it] as? JsonPrimitive)?.contentOrNull in setOf("true", "false", "1", "0") }) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1510 | 索引前提 | `check(flags.all { (data[it] as? JsonPrimitive)?.contentOrNull in setOf("true", "false", "1", "0") }) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1513 | 前置条件/失败分支 | `check(flags.map { (data[it] as? JsonPrimitive)?.contentOrNull in setOf("true", "1") }.distinct().size <= 1) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1513 | 索引前提 | `check(flags.map { (data[it] as? JsonPrimitive)?.contentOrNull in setOf("true", "1") }.distinct().size <= 1) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1517 | 前置条件/失败分支 | `check(rows.isNotEmpty() \|\| more !in setOf("true", "1")) { "QQ 音乐专辑目录分页不完整" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1520 | 前置条件/失败分支 | `?: error("QQ 音乐未返回完整专辑分页依据，暂时无法确认收藏状态")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1522 | 前置条件/失败分支 | `check(rows.isNotEmpty() \|\| end >= total) { "QQ 音乐专辑目录分页不完整" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1523 | 前置条件/失败分支 | `check(end <= Int.MAX_VALUE) { "QQ 音乐专辑目录分页超出支持范围" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1537 | 前置条件/失败分支 | `check(plain.size <= 128) { "酷狗登录信息格式暂不支持" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1548 | 前置条件/失败分支 | `else -> error("${source.displayName}暂未接入${if (artists) "关注歌手" else "收藏专辑"}同步")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1551 | 前置条件/失败分支 | `check(session(source).first()?.takeIf { it.loggedIn }?.userId == before.userId) { "账号已变化，请刷新" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1560 | 前置条件/失败分支 | `check(containers.any { value -> listOf("info", "collect", "love", "self", "list")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1561 | 索引前提 | `.any { value[it] is JsonArray } }) { "酷狗专辑目录响应不完整，暂时无法确认收藏状态" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1562 | 前置条件/失败分支 | `check(containers.flatMap { value -> listOf("info", "collect", "love", "self", "list")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1563 | 索引前提 | `.mapNotNull { value[it] as? JsonArray } }.all { array -> array.all { it is JsonObject } }) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1567 | 前置条件/失败分支 | `check(rows.all { it.item.firstLong("source") in setOf(0L, 1L, 2L) }) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1570 | 前置条件/失败分支 | `check(rows.filter { isKugouAlbumCollection(it.item) }.all { row ->` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1577 | 前置条件/失败分支 | `require(album.source in setOf(MusicSource.QQ, MusicSource.KUGOU) && expectedOwner.isNotBlank()) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1581 | 前置条件/失败分支 | `?: error("音乐账号已变化，请重新读取收藏状态")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1585 | 前置条件/失败分支 | `?.toLongOrNull()?.takeIf { it > 0L } ?: error("这张 QQ 专辑缺少真实平台数字标识")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1586 | 前置条件/失败分支 | `check(qqUin(cookie) == expectedOwner) { "QQ 音乐账号已变化，请重新读取" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1589 | 索引前提 | `.firstNotNullOfOrNull { values[it]?.takeIf(String::isNotBlank) }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1590 | 前置条件/失败分支 | `?: error("QQ 音乐登录已失效，请重新登录")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1599 | 前置条件/失败分支 | `check(session(album.source).first()?.takeIf { it.loggedIn }?.userId == before.userId) { "音乐账号已变化" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1605 | 前置条件/失败分支 | `check(raw.firstLong("code") == 0L && response?.firstLong("code") == 0L && data != null &&` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1611 | 前置条件/失败分支 | `require(validCatalogId(MusicSource.KUGOU, album.id)) { "酷狗专辑标识无效" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1613 | 前置条件/失败分支 | `check(auth.userId == expectedOwner) { "酷狗音乐账号已变化" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1628 | 前置条件/失败分支 | `?: error("酷狗未返回匹配的专辑资料，未提交收藏")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1633 | 前置条件/失败分支 | `?.toLongOrNull()?.takeIf { it > 0L } ?: error("酷狗专辑缺少平台收藏所需的作者标识，未提交收藏")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1635 | 前置条件/失败分支 | `?: error("酷狗专辑资料不完整，未提交收藏")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1637 | 前置条件/失败分支 | `check(session(album.source).first()?.takeIf { it.loggedIn }?.userId == before.userId) { "音乐账号已变化" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1646 | 前置条件/失败分支 | `check(findLong(response, setOf("listid", "list_id", "listId"))` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1652 | 前置条件/失败分支 | `check(page <= 400) { "酷狗目录较大，暂时无法确认取消收藏目标" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1653 | 前置条件/失败分支 | `check(session(album.source).first()?.takeIf { it.loggedIn }?.userId == before.userId) { "音乐账号已变化" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1658 | 前置条件/失败分支 | `check(found.size <= 1) { "酷狗目录返回重复专辑，请先重新读取状态" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1666 | 前置条件/失败分支 | `?: error("酷狗专辑收藏缺少云端目录标识，未提交取消")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1668 | 前置条件/失败分支 | `check(session(album.source).first()?.takeIf { it.loggedIn }?.userId == before.userId) { "音乐账号已变化" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1673 | 前置条件/失败分支 | `check(session(album.source).first()?.takeIf { it.loggedIn }?.userId == before.userId) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1678 | 主线程/线程切换 | `private suspend fun executeAlbumCollectionWrite(request: Request): JsonObject = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1679 | 前置条件/失败分支 | `val body = request.body ?: error("专辑收藏请求不完整")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1682 | 前置条件/失败分支 | `check(response.isSuccessful) { "平台未确认专辑收藏操作，请先重新读取状态" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1683 | 前置条件/失败分支 | `val text = response.body?.string() ?: error("平台未返回专辑收藏确认")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1685 | 前置条件/失败分支 | `?: error("平台未返回明确的专辑收藏确认")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1700 | 索引前提 | `.filter { value[it] != null }.map { key -> value.firstLong(key) ?: Long.MIN_VALUE } }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1701 | 前置条件/失败分支 | `check(statuses.isNotEmpty() && statuses.all { it == 1L \|\| it == 200L } && errors.all { it == 0L }) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1711 | 主线程/线程切换 | `): List<PlatformPlaylist> = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1715 | 前置条件/失败分支 | `val selectedId = pluginId ?: pluginApp.activeSource.value?.id ?: error("请先选择插件音源")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1717 | 前置条件/失败分支 | `val owner = pluginAccountOwner(selectedId) ?: error("请先启用该音源")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1721 | 前置条件/失败分支 | `check(pluginAccountOwner(selectedId) == owner) { "插件账号已切换，请刷新后重试" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1724 | 索引前提 | `val newer = pluginCatalogStamps[selectedId]?.takeIf { it.first == owner && it.second > snapshot.updatedAtMs }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1725 | 索引前提 | `if (newer != null) playlistCache.value[source].orEmpty().filter { it.platformData["pluginId"] == selectedId }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1728 | 索引前提 | `pluginCatalogStamps[selectedId] = owner to snapshot.updatedAtMs` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1731 | 索引前提 | `playlistCache.update { all -> all + (source to (all[source].orEmpty()` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1744 | 索引前提 | `val state = catalogRefresh.value[source]?.takeIf { it.owner == owner }?.state ?: MetadataRefreshState()` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1768 | 前置条件/失败分支 | `check(loaded.all { it.source == source && it.id.isNotBlank() && it.trackCount >= 0 }) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1774 | 索引前提 | `if (metadataOwners[source] != owner) throw CancellationException("Account changed")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1779 | 索引前提 | `if (owner.accountId.isNotBlank()) restoredCatalogAccounts[source] = owner.accountId` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1818 | 前置条件/失败分支 | `val snapshot = checkNotNull(cached)` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1828 | 前置条件/失败分支 | `check(currentOwner == owner) { "音乐源账号已切换，请重新读取" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1838 | 主线程/线程切换 | `withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1841 | 前置条件/失败分支 | `navidrome.createPlaylist(server, name.trim().also { require(it.isNotEmpty()) })` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1845 | 前置条件/失败分支 | `require(normalizedName.isNotEmpty()) { "歌单名称不能为空" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1848 | 前置条件/失败分支 | `val selected = pluginApp.activeSource.value ?: error("请先选择插件音源")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1849 | 前置条件/失败分支 | `val owner = pluginAccountOwner(selected.id) ?: error("请先启用该音源")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1851 | 前置条件/失败分支 | `check(pluginAccountOwner(selected.id) == owner) { "插件账号已切换，请刷新后重试" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1857 | 索引前提 | `playlistCache.update { all -> all + (source to (all[source].orEmpty()` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1861 | 前置条件/失败分支 | `require(source in setOf(MusicSource.QQ, MusicSource.KUGOU)) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1869 | 索引前提 | `else playlistCache.value[source].orEmpty()` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1909 | 前置条件/失败分支 | `check(confirmedCreated != null) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1912 | 前置条件/失败分支 | `val confirmed = checkNotNull(confirmedCreated)` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1919 | 索引前提 | `val base = if (refreshed != null) playlistCache.value[source].orEmpty() else previous?.value.orEmpty()` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1934 | 索引前提 | `val updatedAt = if (refreshed != null) playlistCacheLoadedAt.value[source] ?: System.currentTimeMillis()` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1937 | 索引前提 | `if (metadataOwners[source] != owner) throw CancellationException("Account changed")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1940 | 索引前提 | `val state = catalogRefresh.value[source]?.takeIf { it.owner == owner }?.state ?: MetadataRefreshState()` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1955 | 主线程/线程切换 | `): List<PlatformPlaylist> = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1963 | 前置条件/失败分支 | `val pluginId = target.platformData["pluginId"] ?: error("插件歌单来源无效")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1964 | 前置条件/失败分支 | `val owner = pluginAccountOwner(pluginId) ?: error("请先启用该音源")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1965 | 前置条件/失败分支 | `check(expectedOwner == null \|\| expectedOwner == owner) { "插件账号已切换，请刷新后重试" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1967 | 前置条件/失败分支 | `check(pluginAccountOwner(pluginId) == owner) { "插件账号已切换，请刷新后重试" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1970 | 索引前提 | `playlistCache.update { all -> all + (source to all[source].orEmpty().filterNot { it.id == playlistId }) }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1974 | 前置条件/失败分支 | `require(source in setOf(MusicSource.QQ, MusicSource.KUGOU)) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1977 | 前置条件/失败分支 | `require(playlistId.isNotBlank()) { "歌单 ID 无效" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1979 | 前置条件/失败分支 | `check(requestedOwner.isNotBlank() && session(source).first()?.userId == requestedOwner) { "音乐账号已切换，请重试" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1981 | 前置条件/失败分支 | `check(owner.accountId == requestedOwner) { "音乐账号已切换，请重试" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1990 | 索引前提 | `val target = playlistCache.value[source].orEmpty().firstOrNull { it.id == playlistId }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1991 | 前置条件/失败分支 | `?: error("未找到该${source.displayName}歌单，请刷新后重试")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1992 | 前置条件/失败分支 | `check(target.owned && target.writable) { "只能删除自己创建的${source.displayName}歌单" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1993 | 前置条件/失败分支 | `check(!target.favorite) { "系统喜欢歌单不能删除" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:1994 | 前置条件/失败分支 | `check(session(source).first()?.userId == requestedOwner) { "音乐账号已切换，请重试" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2000 | 前置条件/失败分支 | `else -> error("${source.displayName}暂不支持在应用内删除歌单")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2008 | 索引前提 | `if (metadataOwners[source] != owner) throw CancellationException("Account changed")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2009 | 索引前提 | `playlistCache.value[source].orEmpty().filterNot { it.id == playlistId }.also { value ->` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2047 | 主线程/线程切换 | `): Pair<PlatformPlaylist, List<Song>> = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2081 | 索引前提 | `val state = songRefresh.value[cacheKey]?.takeIf { it.owner == owner }?.state ?: MetadataRefreshState()` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2113 | 前置条件/失败分支 | `else -> error("${playlist.source.displayName}暂不支持在应用内查看歌单")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2117 | 前置条件/失败分支 | `check(loaded.second.all { it.source == playlist.source }) { "平台返回了其他来源的歌曲" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2193 | 前置条件/失败分支 | `val snapshot = checkNotNull(cached)` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2229 | 前置条件/失败分支 | `val pluginId = playlist.platformData["pluginId"] ?: error("插件歌单来源无效")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2230 | 前置条件/失败分支 | `val owner = pluginAccountOwner(pluginId) ?: error("请先启用该音源")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2250 | 前置条件/失败分支 | `check(pluginAccountOwner(pluginId) == owner) { "插件账号已切换，请刷新后重试" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2251 | 前置条件/失败分支 | `check(lane.revision.get() == requestedRevision && contentRevision.get() == requestedContentRevision) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2258 | 前置条件/失败分支 | `check(loadedTracks.all { it.source == MusicSource.PLUGIN && it.pluginId == pluginId }) { "插件返回了其他来源的歌曲" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2332 | 主线程/线程切换 | `suspend fun removeFromPlaylist(playlist: PlatformPlaylist, song: Song, expectedOwner: String? = null) = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2344 | 前置条件/失败分支 | `check(expectedOwner == null \|\| (expectedOwner.isNotBlank() && accountId == expectedOwner)) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2347 | 前置条件/失败分支 | `check(playlist.source == song.source) { "歌曲来源与目标歌单不一致" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2348 | 前置条件/失败分支 | `check(playlist.writable) { "该歌单不可编辑" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2361 | 前置条件/失败分支 | `else -> error("该来源不支持从云端歌单移除")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2370 | 主线程/线程切换 | `suspend fun addToPlaylist(playlist: PlatformPlaylist, song: Song, expectedOwner: String? = null) = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2372 | 前置条件/失败分支 | `check(playlist.source == song.source) { "歌曲来源与目标歌单不一致" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2384 | 前置条件/失败分支 | `check(expectedOwner == null \|\| (expectedOwner.isNotBlank() && accountId == expectedOwner)) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2387 | 前置条件/失败分支 | `check(playlist.source == song.source) { "歌曲来源与目标歌单不一致" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2388 | 前置条件/失败分支 | `check(playlist.writable) { "该歌单不可编辑" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2394 | 前置条件/失败分支 | `check(expectedOwner == null \|\| playlist.source == MusicSource.QQ \|\| playlist.source == MusicSource.KUGOU) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2403 | 前置条件/失败分支 | `else -> error("该来源不支持云端歌单写入")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2419 | 前置条件/失败分支 | `val pluginId = playlist.platformData["pluginId"] ?: error("插件歌单来源无效")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2420 | 前置条件/失败分支 | `val owner = pluginAccountOwner(pluginId) ?: error("请先启用该音源")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2421 | 前置条件/失败分支 | `check(expectedOwner == null \|\| expectedOwner == owner) { "插件账号已切换，请刷新后重试" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2422 | 前置条件/失败分支 | `check(song.source == MusicSource.PLUGIN && song.pluginId == pluginId) { "歌曲来源与目标歌单不一致" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2423 | 前置条件/失败分支 | `check(if (removing) playlist.platformData["pluginCanRemove"] == "true" else playlist.writable) { "该歌单不可编辑" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2431 | 前置条件/失败分支 | `check(pluginAccountOwner(pluginId) == owner) { "插件账号已切换，请刷新后重试" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2443 | 索引前提 | `).firstNotNullOfOrNull { key -> cookieValues[key]?.takeIf(String::isNotBlank) }.orEmpty()` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2523 | 索引前提 | `existing[it]?.length == 32` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2568 | 前置条件/失败分支 | `val uin = qqUin(cookie).takeIf(String::isNotBlank) ?: error("QQ 登录缺少账号标识")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2652 | 前置条件/失败分支 | `val uin = qqUin(cookie).takeIf(String::isNotBlank) ?: error("QQ 登录缺少账号标识")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2732 | 前置条件/失败分支 | `val uin = qqUin(cookie).takeIf(String::isNotBlank) ?: error("QQ 登录缺少账号标识")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2735 | 索引前提 | `).firstNotNullOfOrNull { key -> values[key]?.takeIf(String::isNotBlank) }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2736 | 前置条件/失败分支 | `?: error("QQ 登录缺少可写票据")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2759 | 前置条件/失败分支 | `val requestResult = root.obj("req") ?: error("QQ 歌单创建返回格式无效")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2761 | 前置条件/失败分支 | `check(requestCode == 0L) { "QQ 歌单创建失败（code=$requestCode）" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2764 | 前置条件/失败分支 | `check(retCode == 0L) { "QQ 歌单创建失败（retCode=$retCode）" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2767 | 前置条件/失败分支 | `check(dirId != null \|\| tid != null) { "QQ 已响应创建请求，但未返回有效歌单 ID" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2779 | 前置条件/失败分支 | `check(playlist.source == MusicSource.QQ && playlist.owned && playlist.writable && !playlist.favorite) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2785 | 前置条件/失败分支 | `?: error("QQ 音乐歌单缺少可写目录 ID，请刷新后重试")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2786 | 前置条件/失败分支 | `check(dirId != 201L) { "QQ 音乐系统喜欢歌单不能删除" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2789 | 前置条件/失败分支 | `val uin = qqUin(cookie).takeIf(String::isNotBlank) ?: error("QQ 登录缺少账号标识")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2792 | 索引前提 | `).firstNotNullOfOrNull { key -> values[key]?.takeIf(String::isNotBlank) }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2793 | 前置条件/失败分支 | `?: error("QQ 登录缺少可写票据")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2816 | 前置条件/失败分支 | `val requestResult = root.obj("req") ?: error("QQ 歌单删除返回格式无效")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2818 | 前置条件/失败分支 | `check(requestCode == 0L) { "QQ 歌单删除失败（code=$requestCode）" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2821 | 前置条件/失败分支 | `check(retCode == 0L) { "QQ 歌单删除失败（retCode=$retCode）" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2849 | 前置条件/失败分支 | `val mid = qqSongMid(song) ?: error("缺少 QQ 歌曲 MID")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:2866 | 前置条件/失败分支 | `?: error("QQ 歌单缺少可编辑目录 ID")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3066 | 范围前提 | `((total + pageSize - 1) / pageSize).coerceIn(1, 10)` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3116 | 前置条件/失败分支 | `val data = root.obj("data") ?: error("酷狗收藏歌单返回格式无效")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3117 | 前置条件/失败分支 | `val page = data.array("songs") ?: error("酷狗收藏歌单返回格式无效")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3128 | 前置条件/失败分支 | `check(response.isSuccessful) { "酷狗收藏歌单 HTTP ${response.code}" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3134 | 前置条件/失败分支 | `).find(html)?.groupValues?.getOrNull(1) ?: error("酷狗收藏歌单内容不可用")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3145 | 前置条件/失败分支 | `.also { check(it.numberOf("status") == 1) { "酷狗收藏歌单暂时不可用，请重试" } }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3360 | 前置条件/失败分支 | `check(` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3368 | 前置条件/失败分支 | `?: error("酷狗音乐歌单缺少可写 listid，请刷新后重试")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3457 | 主线程/线程切换 | `): JsonObject = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3460 | 前置条件/失败分支 | `check(response.isSuccessful) { "酷狗歌单删除失败（HTTP ${response.code}）" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3462 | 前置条件/失败分支 | `check(ssaCode.isNullOrBlank()) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3465 | 前置条件/失败分支 | `check(encrypted.isNotEmpty()) { "酷狗歌单删除失败：酷狗未返回结果" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3476 | 前置条件/失败分支 | `}.getOrElse { error("酷狗歌单删除失败：酷狗返回格式无效") }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3479 | 前置条件/失败分支 | `?: error("酷狗歌单删除失败：酷狗返回格式无效")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3486 | 前置条件/失败分支 | `?: error("未找到酷狗“我喜欢”歌单（is_def=2）")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3487 | 前置条件/失败分支 | `check(session(MusicSource.KUGOU).first()?.userId == inspectSession(MusicSource.KUGOU, cookie).userId) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3494 | 前置条件/失败分支 | `check(rawListId.isNotBlank()) { "酷狗我喜欢缺少当前账号的可写 listid，未执行删除" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3495 | 前置条件/失败分支 | `check(rawListId.all(Char::isDigit)) { "酷狗“我喜欢”歌单 ID 无效：$rawListId" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3498 | 前置条件/失败分支 | `?: error("酷狗收藏歌单中未找到该歌曲，未执行删除")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3499 | 前置条件/失败分支 | `val numericFileId = fileId.toLongOrNull() ?: error("酷狗歌曲文件 ID 无效：$fileId")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3521 | 前置条件/失败分支 | `check(rawListId.all(Char::isDigit)) { "酷狗歌单 ID 无效：$rawListId" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3567 | 前置条件/失败分支 | `check(rawListId.isNotBlank()) { "酷狗歌单缺少当前账号的可写 listid，未执行添加" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3568 | 前置条件/失败分支 | `check(rawListId.all(Char::isDigit)) { "酷狗歌单 ID 无效：$rawListId" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3570 | 前置条件/失败分支 | `check(writeHash.length == 32) { "酷狗歌曲缺少有效 Hash，未执行添加" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3605 | 前置条件/失败分支 | `check(rawListId.isNotBlank()) { "酷狗歌单缺少当前账号的可写 listid，未执行删除" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3606 | 前置条件/失败分支 | `check(rawListId.all(Char::isDigit)) { "酷狗歌单 ID 无效：$rawListId" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3609 | 前置条件/失败分支 | `?: error("酷狗歌单中未找到该歌曲，未执行删除")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3610 | 前置条件/失败分支 | `val numericFileId = fileId.toLongOrNull() ?: error("酷狗歌曲文件 ID 无效：$fileId")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3636 | 前置条件/失败分支 | `val userId = findText(me, setOf("user_id", "userId", "uid", "id")) ?: error("汽水账号资料缺少用户 ID")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3728 | 前置条件/失败分支 | `val id = song.remoteId ?: error("缺少汽水歌曲 ID")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3734 | 前置条件/失败分支 | `val id = song.remoteId ?: error("缺少汽水歌曲 ID")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3786 | 主线程/线程切换 | `private suspend fun executeJson(request: Request): JsonObject = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3794 | 前置条件/失败分支 | `json.parseToJsonElement(text) as? JsonObject ?: error("平台返回格式无效")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3806 | 主线程/线程切换 | `withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3816 | 前置条件/失败分支 | `check(ssaCode.isNullOrBlank()) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3821 | 前置条件/失败分支 | `?: error("$failureMessage：酷狗返回格式无效")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3872 | 索引前提 | `.firstNotNullOfOrNull { key -> map[key]?.takeIf(String::isNotBlank) }.orEmpty()` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3893 | 索引前提 | `.firstNotNullOfOrNull { key -> map[key]?.takeIf(String::isNotBlank) }.orEmpty()` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3930 | 索引前提 | `.firstNotNullOfOrNull { map[it]?.takeIf(String::isNotBlank) }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3934 | 索引前提 | `.firstNotNullOfOrNull { keyName -> map[keyName]?.toIntOrNull() }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3946 | 索引前提 | `.firstNotNullOfOrNull { key -> map[key]?.takeIf(String::isNotBlank) }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3949 | 索引前提 | `.firstNotNullOfOrNull { key -> map[key]?.takeIf(String::isNotBlank) }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3952 | 索引前提 | `.firstNotNullOfOrNull { key -> map[key]?.toIntOrNull() }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3965 | 索引前提 | `val logged = listOf("sessionid", "sessionid_ss", "sid_guard", "sid_tt", "uid_tt", "uid_tt_ss").any { !map[it].isNullOrBlank() }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3974 | 前置条件/失败分支 | `check(cookie.isNotBlank()) { "请先登录${source.displayName}" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3976 | 前置条件/失败分支 | `check(expectedOwner == null \|\| (expectedOwner.isNotBlank() && inspectSession(source, cookie).userId == expectedOwner)) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:3989 | 前置条件/失败分支 | `else -> error("Unsupported cookie source")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:4002 | 索引前提 | `if (name.isNotBlank() && value.isNotBlank()) merged[name] = value` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:4010 | 索引前提 | `.firstNotNullOfOrNull { map[it]?.takeIf(String::isNotBlank) }.orEmpty()` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:4022 | 索引前提 | `val value = keys.firstNotNullOfOrNull { key -> values[key]?.takeIf(String::isNotBlank) }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:4027 | 索引前提 | `private fun JsonObject.obj(key: String) = this[key] as? JsonObject` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:4028 | 索引前提 | `private fun JsonObject.array(key: String) = this[key] as? JsonArray` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:4029 | 索引前提 | `private fun JsonObject.text(key: String) = this[key]?.jsonPrimitive?.contentOrNull` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:4030 | 索引前提 | `private fun JsonObject.number(key: String) = this[key]?.jsonPrimitive?.intOrNull ?: 0` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:4032 | 索引前提 | `this[it]?.jsonPrimitive?.intOrNull` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:4038 | 索引前提 | `this[key]?.jsonPrimitive?.longOrNull ?: text(key)?.toLongOrNull()` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:4050 | 索引前提 | `keys.forEach { key -> (element[key] as? JsonArray)?.let { if (it.isNotEmpty()) return it } }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:4059 | 索引前提 | `keys.forEach { key -> (element[key] as? JsonPrimitive)?.contentOrNull?.takeIf(String::isNotBlank)?.let { return it } }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:4068 | 索引前提 | `val value = element[key] as? JsonPrimitive` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:4085 | 索引前提 | `val primitive = value[key] as? JsonPrimitive` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:4110 | 前置条件/失败分支 | `check(code == 0L \|\| code == 1L \|\| code == 200L) { "$message（code=$code）" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformAccountRepository.kt:4121 | 前置条件/失败分支 | `check(kugouApiResponseSucceeded(root)) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:89 | 索引前提 | `parseResponseCookies(responseUrl, setCookieHeaders).forEach { (key, value) -> target[key] = value }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:124 | 索引前提 | `(data[key] as? JsonPrimitive)?.contentOrNull?.trim()?.takeIf(String::isNotBlank)` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:174 | 索引前提 | `values[key]?.trim()?.takeIf(String::isNotBlank)` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:241 | 主线程/线程切换 | `suspend fun create(type: PlatformQrLoginType): PlatformQrLoginTicket = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:250 | 前置条件/失败分支 | `suspend fun check(ticket: PlatformQrLoginTicket): PlatformQrLoginResult = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:250 | 主线程/线程切换 | `suspend fun check(ticket: PlatformQrLoginTicket): PlatformQrLoginResult = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:276 | 前置条件/失败分支 | `check(response.isSuccessful) { "QQ 二维码创建失败（HTTP ${response.code}）" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:278 | 前置条件/失败分支 | `check(image.isNotEmpty()) { "QQ 二维码图片为空" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:281 | 前置条件/失败分支 | `check(qrsig.isNotBlank()) { "QQ 二维码缺少 qrsig" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:340 | 前置条件/失败分支 | `?: error("QQ 授权完成，但登录回调缺少 uin 或 ptsigx，请刷新二维码重试")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:342 | 前置条件/失败分支 | `?: error("QQ 授权完成，但 check_sig 回调地址无效，请刷新二维码重试")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:363 | 前置条件/失败分支 | `check(response.code in 200..399) { "QQ check_sig 失败（HTTP ${response.code}）" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:367 | 前置条件/失败分支 | `?: error("QQ 授权完成，但 check_sig 未返回 p_skey，请刷新二维码重试")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:392 | 索引前提 | `.forEach { (key, value) -> cookies[key] = value }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:394 | 前置条件/失败分支 | `check(response.code in 300..399 && location.isNotBlank()) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:398 | 前置条件/失败分支 | `?: error("QQ OAuth 授权完成，但未返回 code")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:417 | 前置条件/失败分支 | `check(response.isSuccessful) { "HTTP ${response.code}" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:419 | 索引前提 | `.forEach { (key, value) -> cookies[key] = value }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:424 | 前置条件/失败分支 | `check((root.int("code") ?: 0) == 0 && (req?.int("code") ?: 0) == 0) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:428 | 索引前提 | `qqLoginDataCookies(data, loginType = "1").forEach { (key, value) -> cookies[key] = value }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:450 | 前置条件/失败分支 | `check(response.isSuccessful) { "微信二维码创建失败（HTTP ${response.code}）" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:453 | 前置条件/失败分支 | `check(uuid.isNotBlank()) { "微信登录页没有返回二维码标识" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:457 | 前置条件/失败分支 | `check(response.isSuccessful) { "微信二维码图片下载失败（HTTP ${response.code}）" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:460 | 前置条件/失败分支 | `check(image.isNotEmpty()) { "微信二维码图片为空" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:504 | 前置条件/失败分支 | `check(response.isSuccessful) { "HTTP ${response.code}" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:508 | 前置条件/失败分支 | `check(root.int("code") == 0 && req?.int("code") == 0) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:512 | 索引前提 | `qqLoginDataCookies(data, loginType = "2").forEach { (key, value) -> cookies[key] = value }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:534 | 前置条件/失败分支 | `val edition = checkNotNull(type.kugouEdition)` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:543 | 前置条件/失败分支 | `check(key.isNotBlank()) { root.text("error") ?: "酷狗二维码创建失败" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:570 | 索引前提 | `?.let { state.cookies[key] = it }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:601 | 前置条件/失败分支 | `check(errorCode == 0) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:605 | 前置条件/失败分支 | `check(token.isNotBlank()) { "汽水二维码缺少登录令牌" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:640 | 索引前提 | `val hasSession = QISHUI_SESSION_COOKIE_NAMES.any { !state.cookies[it].isNullOrBlank() }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:675 | 前置条件/失败分支 | `check(response.isSuccessful) { "酷狗登录服务 HTTP ${response.code}" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:676 | 前置条件/失败分支 | `return json.parseToJsonElement(raw) as? JsonObject ?: error("酷狗登录返回格式无效")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:705 | 前置条件/失败分支 | `check(response.isSuccessful) { "酷狗设备注册 HTTP ${response.code}" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:708 | 前置条件/失败分支 | `val root = json.parseToJsonElement(String(bytes)) as? JsonObject ?: error("酷狗设备注册返回格式无效")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:709 | 前置条件/失败分支 | `check(root.int("status") == 1) { root.text("error") ?: "酷狗设备注册失败" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:716 | 索引前提 | `pending[id] = state` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:752 | 索引前提 | `return String(CharArray(length) { KUGOU_CHARS[(bytes[it].toInt() and 0xff) % KUGOU_CHARS.length] })` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:770 | 前置条件/失败分支 | `json.parseToJsonElement(raw) as? JsonObject ?: error("${provider}返回格式无效")` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:779 | 索引前提 | `target[name] = value` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:788 | 索引前提 | `values[it]?.trim()?.takeIf(String::isNotBlank)` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:795 | 索引前提 | `private fun JsonObject.text(key: String) = (this[key] as? JsonPrimitive)?.contentOrNull` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:796 | 索引前提 | `private fun JsonObject.int(key: String) = this[key]?.jsonPrimitive?.intOrNull` |
| app/src/main/java/com/songguomusic/app/data/remote/PlatformQrLoginRepository.kt:833 | 前置条件/失败分支 | `require(token.isNotBlank()) { "汽水二维码缺少 token" }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlaybackRequestCoordinator.kt:17 | 协程所有权 | `val owner: CompletableJob = SupervisorJob(),` |
| app/src/main/java/com/songguomusic/app/data/remote/PlaybackRequestCoordinator.kt:24 | 前置条件/失败分支 | `init { require(capacity > 0) }` |
| app/src/main/java/com/songguomusic/app/data/remote/PlaybackRequestCoordinator.kt:30 | 索引前提 | `val existing = flights[key]` |
| app/src/main/java/com/songguomusic/app/data/remote/PlaybackRequestCoordinator.kt:36 | 索引前提 | `if (existing != null && flights[key] === existing) flights.remove(key)` |
| app/src/main/java/com/songguomusic/app/data/remote/PlaybackRequestCoordinator.kt:38 | 索引前提 | `flights[key] = created` |
| app/src/main/java/com/songguomusic/app/data/remote/PlaybackRequestCoordinator.kt:41 | 索引前提 | `if (flights[key] === created) flights.remove(key)` |
| app/src/main/java/com/songguomusic/app/data/remote/PlaybackRequestCoordinator.kt:58 | 协程所有权 | `CoroutineScope(context.minusKey(Job) + flight.owner).launch(start = CoroutineStart.UNDISPATCHED) {` |
| app/src/main/java/com/songguomusic/app/data/remote/PlaybackRequestCoordinator.kt:74 | 前置条件/失败分支 | `check(flight.waiters > 0)` |
| app/src/main/java/com/songguomusic/app/data/remote/PlaybackRequestCoordinator.kt:77 | 索引前提 | `if (flights[key] === flight) flights.remove(key)` |
| app/src/main/java/com/songguomusic/app/data/remote/PlaybackRequestCoordinator.kt:96 | 前置条件/失败分支 | `require(maxAttempts in 1..3)` |
| app/src/main/java/com/songguomusic/app/data/remote/QishuiLyricsProvider.kt:31 | 主线程/线程切换 | `override suspend fun fetch(song: Song): PlatformLyricsPayload? = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/QishuiLyricsProvider.kt:162 | 索引前提 | `preferWordTiming(preferred.asSequence().map { lyricText(element[it], depth + 1) })` |
| app/src/main/java/com/songguomusic/app/data/remote/QishuiPassportWebRuntime.kt:156 | 前置条件/失败分支 | `check(aBogus.length == 44 && signedMsToken == identity.msToken) {` |
| app/src/main/java/com/songguomusic/app/data/remote/QishuiPassportWebRuntime.kt:159 | 前置条件/失败分支 | `check(status in 200..399) { "汽水登录服务 HTTP $status" }` |
| app/src/main/java/com/songguomusic/app/data/remote/QishuiPassportWebRuntime.kt:170 | 主线程/线程切换 | `suspend fun clearSessionCookies() = withContext(Dispatchers.Main.immediate) {` |
| app/src/main/java/com/songguomusic/app/data/remote/QishuiPassportWebRuntime.kt:204 | 前置条件/失败分支 | `check(encryptedBrowserInfo.isNotBlank()) { "汽水登录浏览器安全信息生成失败" }` |
| app/src/main/java/com/songguomusic/app/data/remote/QishuiPassportWebRuntime.kt:210 | 主线程/线程切换 | `private suspend fun createWebViewIfNeeded() = withContext(Dispatchers.Main.immediate) {` |
| app/src/main/java/com/songguomusic/app/data/remote/QishuiPassportWebRuntime.kt:267 | 主线程/线程切换 | `withContext(Dispatchers.Main.immediate) {` |
| app/src/main/java/com/songguomusic/app/data/remote/QishuiPassportWebRuntime.kt:270 | 前置条件/失败分支 | `webView?.loadUrl(url) ?: error("汽水登录安全页面未初始化")` |
| app/src/main/java/com/songguomusic/app/data/remote/QishuiPassportWebRuntime.kt:275 | 主线程/线程切换 | `private suspend fun evaluateJavascript(script: String): String = withContext(Dispatchers.Main.immediate) {` |
| app/src/main/java/com/songguomusic/app/data/remote/QishuiPassportWebRuntime.kt:278 | 前置条件/失败分支 | `?: error("汽水登录安全页面未初始化")` |
| app/src/main/java/com/songguomusic/app/data/remote/QishuiPassportWebRuntime.kt:285 | 索引前提 | `callbacks[requestId] = result` |
| app/src/main/java/com/songguomusic/app/data/remote/QishuiPassportWebRuntime.kt:290 | 主线程/线程切换 | `withContext(Dispatchers.Main.immediate) {` |
| app/src/main/java/com/songguomusic/app/data/remote/QishuiPassportWebRuntime.kt:294 | 前置条件/失败分支 | `) ?: error("汽水登录安全页面未初始化")` |
| app/src/main/java/com/songguomusic/app/data/remote/QishuiPassportWebRuntime.kt:303 | 主线程/线程切换 | `private suspend fun collectCookies(): String = withContext(Dispatchers.Main.immediate) {` |
| app/src/main/java/com/songguomusic/app/data/remote/QishuiPassportWebRuntime.kt:312 | 索引前提 | `if (name.isNotBlank() && value.isNotBlank()) merged[name] = value` |
| app/src/main/java/com/songguomusic/app/data/remote/QqLyricsProvider.kt:34 | 主线程/线程切换 | `override suspend fun fetch(song: Song): PlatformLyricsPayload? = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/QqLyricsProvider.kt:125 | 索引前提 | `private fun JsonObject.obj(key: String): JsonObject? = this[key] as? JsonObject` |
| app/src/main/java/com/songguomusic/app/data/remote/QqLyricsProvider.kt:126 | 索引前提 | `private fun JsonObject.text(key: String): String? = (this[key] as? JsonPrimitive)` |
| app/src/main/java/com/songguomusic/app/data/remote/QqLyricsProvider.kt:265 | 索引前提 | `.mapNotNull { values[it]?.takeIf(String::isNotBlank) }` |
| app/src/main/java/com/songguomusic/app/data/remote/QqQrcDecoder.kt:67 | 索引前提 | `transformed = transformed or substituteAndPermute[index][group]` |
| app/src/main/java/com/songguomusic/app/data/remote/QqQrcDecoder.kt:83 | 索引前提 | `val shift = keyRotations[index]` |
| app/src/main/java/com/songguomusic/app/data/remote/QqQrcDecoder.kt:98 | 索引前提 | `initialPermutation.forEachIndexed { index, position -> inverse[position - 1] = index + 1 }` |
| app/src/main/java/com/songguomusic/app/data/remote/QqQrcDecoder.kt:135 | 索引前提 | `val nibble = substitutionBoxes[box][row * 16 + column].digitToInt(16)` |
| app/src/main/java/com/songguomusic/app/data/remote/RemoteMusicHelpers.kt:38 | 索引前提 | `/** Keeps page requests busy up to [parallelism], while retaining the server's page order. */` |
| app/src/main/java/com/songguomusic/app/data/remote/RemoteMusicRepository.kt:248 | 主线程/线程切换 | `val privateCredential = if (privateEnabled) withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/RemoteMusicRepository.kt:298 | 前置条件/失败分支 | `require(song.source == credential.source)` |
| app/src/main/java/com/songguomusic/app/data/remote/RemoteMusicSupport.kt:86 | 前置条件/失败分支 | `check(response.isSuccessful) { "HTTP ${response.code}: $text" }` |
| app/src/main/java/com/songguomusic/app/data/remote/RemoteMusicSupport.kt:87 | 前置条件/失败分支 | `json.parseToJsonElement(text) as? JsonObject ?: error("平台返回格式无效")` |
| app/src/main/java/com/songguomusic/app/data/remote/RemoteMusicSupport.kt:97 | 前置条件/失败分支 | `check(response.isSuccessful) { "$failureMessage（HTTP ${response.code}）" }` |
| app/src/main/java/com/songguomusic/app/data/remote/RemoteMusicSupport.kt:99 | 前置条件/失败分支 | `check(ssaCode.isNullOrBlank()) {` |
| app/src/main/java/com/songguomusic/app/data/remote/RemoteMusicSupport.kt:103 | 前置条件/失败分支 | `?: error("$failureMessage：酷狗返回格式无效")` |
| app/src/main/java/com/songguomusic/app/data/remote/RemoteMusicSupport.kt:255 | 索引前提 | `internal val Song.usesPrivatePlaybackAccount: Boolean get() = platformData[PRIVATE_PLAYBACK_MARKER] == "1"` |
| app/src/main/java/com/songguomusic/app/data/remote/RemoteMusicSupport.kt:268 | 前置条件/失败分支 | `require(payload.schemaVersion == 1 && payload.accounts.size <= 2)` |
| app/src/main/java/com/songguomusic/app/data/remote/RemoteMusicSupport.kt:271 | 前置条件/失败分支 | `require(source == MusicSource.NETEASE \|\| source == MusicSource.KUGOU)` |
| app/src/main/java/com/songguomusic/app/data/remote/RemoteMusicSupport.kt:272 | 前置条件/失败分支 | `require(entry.userId.isNotBlank() && entry.cookie.isNotBlank() && entry.cookie.none { it == '\r' \|\| it == '\n' })` |
| app/src/main/java/com/songguomusic/app/data/remote/RemoteMusicSupport.kt:275 | 前置条件/失败分支 | `require(result.map { it.first }.distinct().size == result.size)` |
| app/src/main/java/com/songguomusic/app/data/remote/RemoteMusicSupport.kt:286 | 索引前提 | `internal fun credential(source: MusicSource): PrivatePlaybackCredential? = credentials[source]` |
| app/src/main/java/com/songguomusic/app/data/remote/RemoteMusicSupport.kt:493 | 前置条件/失败分支 | `check(root.text("code") == "200") { "网易云收藏目录读取失败，请刷新或重新登录" }` |
| app/src/main/java/com/songguomusic/app/data/remote/RemoteMusicSupport.kt:494 | 前置条件/失败分支 | `check(root["data"] is JsonArray) { "网易云收藏目录响应不完整" }` |
| app/src/main/java/com/songguomusic/app/data/remote/RemoteMusicSupport.kt:514 | 前置条件/失败分支 | `val response = root["req"] as? JsonObject ?: error("QQ 收藏目录响应不完整")` |
| app/src/main/java/com/songguomusic/app/data/remote/RemoteMusicSupport.kt:515 | 前置条件/失败分支 | `check(response.text("code") == "0") { "QQ 收藏目录读取失败，请刷新或重新登录" }` |
| app/src/main/java/com/songguomusic/app/data/remote/RemoteMusicSupport.kt:516 | 前置条件/失败分支 | `val data = response["data"] as? JsonObject ?: error("QQ 收藏目录响应不完整")` |
| app/src/main/java/com/songguomusic/app/data/remote/RemoteMusicSupport.kt:517 | 前置条件/失败分支 | `check(!data.flag("hide") && data.text("LockFlag").let { it.isBlank() \|\| it == "0" }) { "QQ 收藏目录暂不可访问" }` |
| app/src/main/java/com/songguomusic/app/data/remote/RemoteMusicSupport.kt:519 | 前置条件/失败分支 | `check(data[if (artists) "List" else "v_list"] is JsonArray) { "QQ 收藏目录响应不完整" }` |
| app/src/main/java/com/songguomusic/app/data/remote/RemoteMusicSupport.kt:539 | 前置条件/失败分支 | `check(listOf("lists", "list", "info").any { value[it] is JsonArray }) { "酷狗关注目录响应不完整" }` |
| app/src/main/java/com/songguomusic/app/data/remote/RemoteMusicSupport.kt:539 | 索引前提 | `check(listOf("lists", "list", "info").any { value[it] is JsonArray }) { "酷狗关注目录响应不完整" }` |
| app/src/main/java/com/songguomusic/app/data/remote/RemoteMusicSupport.kt:541 | 前置条件/失败分支 | `} ?: error("酷狗关注目录响应不完整")` |
| app/src/main/java/com/songguomusic/app/data/remote/SpotifyRepository.kt:111 | 主线程/线程切换 | `withContext(Dispatchers.IO) { exchangeToken(code, verifier) }` |
| app/src/main/java/com/songguomusic/app/data/remote/SpotifyRepository.kt:124 | 主线程/线程切换 | `suspend fun isLiked(song: Song): Boolean = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/SpotifyRepository.kt:126 | 前置条件/失败分支 | `val token = validToken() ?: error("请先登录 Spotify")` |
| app/src/main/java/com/songguomusic/app/data/remote/SpotifyRepository.kt:132 | 前置条件/失败分支 | `check(it.isSuccessful) { spotifyError(it.code, text) }` |
| app/src/main/java/com/songguomusic/app/data/remote/SpotifyRepository.kt:138 | 主线程/线程切换 | `suspend fun setLiked(song: Song, liked: Boolean) = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/SpotifyRepository.kt:139 | 前置条件/失败分支 | `val id = song.remoteId ?: error("缺少 Spotify 歌曲 ID")` |
| app/src/main/java/com/songguomusic/app/data/remote/SpotifyRepository.kt:140 | 前置条件/失败分支 | `val token = validToken() ?: error("请先登录 Spotify")` |
| app/src/main/java/com/songguomusic/app/data/remote/SpotifyRepository.kt:148 | 前置条件/失败分支 | `check(it.isSuccessful) { spotifyError(it.code, text) }` |
| app/src/main/java/com/songguomusic/app/data/remote/SpotifyRepository.kt:152 | 主线程/线程切换 | `suspend fun loadPlaylists(): List<Playlist> = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/SpotifyRepository.kt:153 | 前置条件/失败分支 | `val token = validToken() ?: error("请先登录 Spotify")` |
| app/src/main/java/com/songguomusic/app/data/remote/SpotifyRepository.kt:174 | 主线程/线程切换 | `suspend fun addToPlaylist(playlistId: String, song: Song) = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/SpotifyRepository.kt:175 | 前置条件/失败分支 | `val id = song.remoteId ?: error("缺少 Spotify 歌曲 ID")` |
| app/src/main/java/com/songguomusic/app/data/remote/SpotifyRepository.kt:176 | 前置条件/失败分支 | `val token = validToken() ?: error("请先登录 Spotify")` |
| app/src/main/java/com/songguomusic/app/data/remote/SpotifyRepository.kt:185 | 前置条件/失败分支 | `check(it.isSuccessful) { spotifyError(it.code, text) }` |
| app/src/main/java/com/songguomusic/app/data/remote/SpotifyRepository.kt:189 | 主线程/线程切换 | `suspend fun search(query: String, limit: Int): List<Song> = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/SpotifyRepository.kt:194 | 范围前提 | `.appendQueryParameter("limit", limit.coerceIn(1, 50).toString())` |
| app/src/main/java/com/songguomusic/app/data/remote/SpotifyRepository.kt:224 | 主线程/线程切换 | `suspend fun play(song: Song): String? = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/remote/SpotifyRepository.kt:274 | 前置条件/失败分支 | `val access = root.string("access_token") ?: error("Spotify token response missing access_token")` |
| app/src/main/java/com/songguomusic/app/data/remote/SpotifyRepository.kt:288 | 前置条件/失败分支 | `check(response.isSuccessful) { "HTTP ${response.code}: $text" }` |
| app/src/main/java/com/songguomusic/app/data/remote/SpotifyRepository.kt:299 | 索引前提 | `private fun JsonObject.obj(key: String): JsonObject? = this[key] as? JsonObject` |
| app/src/main/java/com/songguomusic/app/data/remote/SpotifyRepository.kt:300 | 索引前提 | `private fun JsonObject.array(key: String): JsonArray? = this[key] as? JsonArray` |
| app/src/main/java/com/songguomusic/app/data/remote/SpotifyRepository.kt:301 | 索引前提 | `private fun JsonObject.string(key: String): String? = this[key]?.jsonPrimitive?.contentOrNull` |
| app/src/main/java/com/songguomusic/app/data/remote/SpotifyRepository.kt:302 | 索引前提 | `private fun JsonObject.long(key: String): Long? = this[key]?.jsonPrimitive?.longOrNull` |
| app/src/main/java/com/songguomusic/app/data/remote/SpotifyRepository.kt:309 | 索引前提 | `for (index in 0 until 8) result = (result shl 8) or (bytes[index].toLong() and 0xff)` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/AlbumCollectionRepository.kt:60 | 前置条件/失败分支 | `check(offset < 20_000 && seen.add(offset)) { "专辑目录较大或分页异常，暂时无法确认收藏状态" }` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/AlbumCollectionRepository.kt:68 | 前置条件/失败分支 | `check(page.albums.all { it.source == target.source && it.isValidCatalogReference() }) {` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/AlbumCollectionRepository.kt:80 | 前置条件/失败分支 | `check(next > offset) { "专辑目录分页未前进，暂时无法确认收藏状态" }` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/AlbumCollectionRepository.kt:98 | 前置条件/失败分支 | `check(synchronized(uncertain) { keys.none(uncertain::contains) }) {` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/AlbumCollectionRepository.kt:103 | 前置条件/失败分支 | `check(synchronized(uncertain) { keys.none(uncertain::contains) }) {` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/AlbumCollectionRepository.kt:117 | 前置条件/失败分支 | `else -> error("该音源暂不支持专辑收藏")` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/AlbumCollectionRepository.kt:138 | 前置条件/失败分支 | `check(expected.isNotBlank() && owner(source).first() == expected) { "音乐账号已变化，请重新读取" }` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/AlbumCollectionRepository.kt:142 | 前置条件/失败分支 | `check(album.source.supportsAlbumCatalog && album.isValidCatalogReference() && expected.isNotBlank()) {` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/AlbumCollectionRepository.kt:152 | 前置条件/失败分支 | `check(value.source == MusicSource.QQ && value.isValidCatalogReference() &&` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/AlbumCollectionRepository.kt:156 | 前置条件/失败分支 | `if (numericRequired) check((value.secondaryId?.toLongOrNull() ?: 0L) > 0L) { "QQ 专辑缺少真实数字标识" }` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/AlbumCollectionRepository.kt:172 | 索引前提 | `val group = keys + keys.flatMap { uncertainGroups[it].orEmpty() }` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/AlbumCollectionRepository.kt:174 | 索引前提 | `group.forEach { uncertainGroups[it] = group }` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/AlbumCollectionRepository.kt:179 | 索引前提 | `val group = keys + keys.flatMap { uncertainGroups[it].orEmpty() }` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/CatalogMetadataDiskCache.kt:104 | 协程所有权 | `private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/CatalogMetadataDiskCache.kt:130 | 主线程/线程切换 | `): CatalogMetadataPayload = withContext(Dispatchers.Default) {` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/CatalogMetadataDiskCache.kt:163 | 索引前提 | `val entry = memory[key] ?: return@synchronized null` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/CatalogMetadataDiskCache.kt:186 | 索引前提 | `refreshing[key] = created` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/CatalogMetadataDiskCache.kt:189 | 索引前提 | `if (refreshing[key] === created) refreshing.remove(key)` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/CatalogMetadataDiskCache.kt:258 | 前置条件/失败分支 | `require(key.source in setOf(MusicSource.NETEASE, MusicSource.QQ, MusicSource.KUGOU))` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/CatalogMetadataDiskCache.kt:259 | 前置条件/失败分支 | `require(validCatalogId(key.source, key.referenceId) && key.offset >= 0 && key.limit in 0..50)` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/KugouCatalogProvider.kt:58 | 范围前提 | `val size = limit.coerceIn(1, 100)` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/KugouCatalogProvider.kt:219 | 范围前提 | `val size = limit.coerceIn(1, 100)` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/KugouCatalogProvider.kt:287 | 范围前提 | `val size = limit.coerceIn(1, 100)` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/KugouCatalogProvider.kt:299 | 范围前提 | `val selected = items.drop(start).take(limit.coerceIn(1, 100))` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/KugouCatalogProvider.kt:518 | 索引前提 | `private fun JsonObject.kgObject(key: String) = this[key] as? JsonObject` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/KugouCatalogProvider.kt:519 | 索引前提 | `private fun JsonObject.kgArray(key: String) = this[key] as? JsonArray` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/KugouCatalogProvider.kt:521 | 索引前提 | `(this[it] as? JsonPrimitive)?.contentOrNull?.trim()?.takeIf { text -> text.isNotBlank() && text != "null" }` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/KugouCatalogProvider.kt:537 | 索引前提 | `for (index in 0 until 8) result = (result shl 8) or (bytes[index].toLong() and 0xff)` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/MusicCatalogRepository.kt:39 | 索引前提 | `private fun provider(source: MusicSource): CatalogProvider = providers[source]` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/MusicCatalogRepository.kt:47 | 范围前提 | `val size = limit.coerceIn(1, 50)` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/MusicCatalogRepository.kt:50 | 前置条件/失败分支 | `return checkNotNull(searches.getOrLoad("${source.name}:$text:$start:$size") { catalogWork {` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/MusicCatalogRepository.kt:65 | 范围前提 | `val size = limit.coerceIn(1, 50)` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/MusicCatalogRepository.kt:74 | 前置条件/失败分支 | `return if (source in setOf(MusicSource.KUGOU, MusicSource.NAVIDROME)) load() else checkNotNull(` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/MusicCatalogRepository.kt:82 | 前置条件/失败分支 | `return checkNotNull(metadata.read(key, 300_000L, force) {` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/MusicCatalogRepository.kt:98 | 范围前提 | `val size = limit.coerceIn(1, 50)` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/MusicCatalogRepository.kt:100 | 前置条件/失败分支 | `return checkNotNull(metadata.read(key, 180_000L, force) {` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/MusicCatalogRepository.kt:112 | 范围前提 | `val size = limit.coerceIn(1, 50)` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/MusicCatalogRepository.kt:114 | 前置条件/失败分支 | `return checkNotNull(metadata.read(key, 180_000L, force) {` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/MusicCatalogRepository.kt:127 | 前置条件/失败分支 | `return checkNotNull(metadata.read(key, 300_000L, force) {` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/MusicCatalogRepository.kt:144 | 范围前提 | `val size = limit.coerceIn(1, 50)` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/MusicCatalogRepository.kt:146 | 前置条件/失败分支 | `return checkNotNull(metadata.read(key, 180_000L, force) {` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/MusicCatalogRepository.kt:205 | 主线程/线程切换 | `withContext(Dispatchers.Default) { block() }` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/NeteaseCatalogProvider.kt:51 | 范围前提 | `val safeLimit = limit.coerceIn(1, 100)` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/NeteaseCatalogProvider.kt:62 | 范围前提 | `val size = limit.coerceIn(1, 100)` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/NeteaseCatalogProvider.kt:89 | 范围前提 | `val size = limit.coerceIn(1, 100)` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/NeteaseCatalogProvider.kt:99 | 范围前提 | `"offset" to "$safeOffset", "limit" to "${limit.coerceIn(1, 100)}",` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/NeteaseCatalogProvider.kt:188 | 范围前提 | `val more = rows.isNotEmpty() && if (count != null) end < count else rows.size >= limit.coerceIn(1, 100)` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/NeteaseCatalogProvider.kt:202 | 范围前提 | `val more = rows.isNotEmpty() && if (total != null) end < total else rows.size >= limit.coerceIn(1, 100)` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/NeteaseCatalogProvider.kt:310 | 索引前提 | `if (key !in normalized) raw[legacy]?.let { value ->` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/NeteaseCatalogProvider.kt:311 | 索引前提 | `normalized[key] = if (key in setOf("h", "m", "l", "sq", "hr") && value is JsonObject) {` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/NeteaseCatalogProvider.kt:359 | 范围前提 | `val start = offset.coerceIn(0, items.size)` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/NeteaseCatalogProvider.kt:360 | 范围前提 | `val end = (start.toLong() + limit.coerceIn(1, 100)).coerceAtMost(items.size.toLong()).toInt()` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/NeteaseCatalogProvider.kt:376 | 索引前提 | `private fun JsonObject.obj(key: String): JsonObject? = this[key] as? JsonObject` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/NeteaseCatalogProvider.kt:377 | 索引前提 | `private fun JsonObject.array(key: String): JsonArray? = this[key] as? JsonArray` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/NeteaseCatalogProvider.kt:378 | 索引前提 | `private fun JsonObject.text(key: String): String? = (this[key] as? JsonPrimitive)?.contentOrNull` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/NeteaseCatalogProvider.kt:379 | 索引前提 | `private fun JsonObject.number(key: String): Int? = (this[key] as? JsonPrimitive)?.intOrNull` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/NeteaseCatalogProvider.kt:380 | 索引前提 | `private fun JsonObject.long(key: String): Long? = (this[key] as? JsonPrimitive)?.longOrNull` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/NeteaseCatalogProvider.kt:381 | 索引前提 | `private fun JsonObject.boolean(key: String): Boolean? = (this[key] as? JsonPrimitive)?.booleanOrNull` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/QqCatalogProvider.kt:32 | 范围前提 | `val size = limit.coerceIn(1, 100)` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/QqCatalogProvider.kt:46 | 范围前提 | `val size = limit.coerceIn(1, 100)` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/QqCatalogProvider.kt:64 | 范围前提 | `val size = limit.coerceIn(1, 100)` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/QqCatalogProvider.kt:77 | 范围前提 | `val size = limit.coerceIn(1, 100)` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/QqCatalogProvider.kt:109 | 范围前提 | `val size = limit.coerceIn(1, 100)` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/QqCatalogProvider.kt:151 | 前置条件/失败分支 | `if (mid != null) put("song_mid", mid) else put("song_id", requireNotNull(number))` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/QqCatalogProvider.kt:219 | 索引前提 | `get() = qqMid(platformData["media_mid"])?.takeIf { it != qqTrackMid \|\| platformData[QQ_EXPLICIT_FILE_MID] == "1" }` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/QqCatalogProvider.kt:328 | 范围前提 | `val size = limit.coerceIn(1, 100)` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/QqCatalogProvider.kt:338 | 范围前提 | `val size = limit.coerceIn(1, 100)` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/QqCatalogProvider.kt:399 | 索引前提 | `private fun JsonObject.qqObj(key: String) = this[key] as? JsonObject` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/QqCatalogProvider.kt:400 | 索引前提 | `private fun JsonObject.qqArray(key: String) = this[key] as? JsonArray` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/QqCatalogProvider.kt:401 | 索引前提 | `private fun JsonObject.qqText(key: String) = (this[key] as? JsonPrimitive)?.contentOrNull` |
| app/src/main/java/com/songguomusic/app/data/remote/catalog/QqCatalogProvider.kt:430 | 索引前提 | `for (index in 0 until 8) id = (id shl 8) or (bytes[index].toLong() and 0xff)` |
| app/src/main/java/com/songguomusic/app/data/repository/CreateAndCollectOperation.kt:48 | 前置条件/失败分支 | `check(target != null) { "创建结果尚未确认" }` |
| app/src/main/java/com/songguomusic/app/data/repository/CreateAndCollectOperation.kt:54 | 前置条件/失败分支 | `add(checkNotNull(target))` |
| app/src/main/java/com/songguomusic/app/data/repository/LyricsDiskCache.kt:156 | 前置条件/失败分支 | `init { require(maxEntries > 0 && maxBytes > 0 && maxEntryBytes > 0) }` |
| app/src/main/java/com/songguomusic/app/data/repository/LyricsDiskCache.kt:158 | 主线程/线程切换 | `suspend fun read(key: String): LyricsDiskEntry? = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/repository/LyricsDiskCache.kt:201 | 主线程/线程切换 | `): Boolean = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/repository/LyricsDiskCache.kt:242 | 主线程/线程切换 | `suspend fun remove(key: String): Unit = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/repository/LyricsRepository.kt:167 | 主线程/线程切换 | `withContext(Dispatchers.Default) {` |
| app/src/main/java/com/songguomusic/app/data/repository/LyricsRepository.kt:224 | 主线程/线程切换 | `return withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/repository/LyricsRepository.kt:271 | 索引前提 | `val entry = synchronized(cache) { cache[key] } ?: return null` |
| app/src/main/java/com/songguomusic/app/data/repository/LyricsRepository.kt:453 | 主线程/线程切换 | `withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/repository/LyricsRepository.kt:514 | 索引前提 | `).forEach { key -> song.platformData[key]?.let { field(key); field(it) } }` |
| app/src/main/java/com/songguomusic/app/data/repository/LyricsRepository.kt:562 | 前置条件/失败分支 | `init { require(capacity > 0 && delayMs > 0) }` |
| app/src/main/java/com/songguomusic/app/data/repository/LyricsRepository.kt:565 | 索引前提 | `val failure = failures[key] ?: return false` |
| app/src/main/java/com/songguomusic/app/data/repository/LyricsRepository.kt:572 | 索引前提 | `failures[key] = Failure(owner, nowMs())` |
| app/src/main/java/com/songguomusic/app/data/repository/MusicRepository.kt:36 | 前置条件/失败分支 | `check(!reportUnavailable) { "暂时无法读取本地音乐" }` |
| app/src/main/java/com/songguomusic/app/data/repository/ParsedLyricsCache.kt:35 | 前置条件/失败分支 | `init { require(maxEntries > 0 && maxEstimatedBytes > 0) }` |
| app/src/main/java/com/songguomusic/app/data/repository/ParsedLyricsCache.kt:47 | 主线程/线程切换 | `return withContext(Dispatchers.Default) {` |
| app/src/main/java/com/songguomusic/app/data/repository/ParsedLyricsCache.kt:76 | 索引前提 | `private fun cached(key: ParsedLyricsKey): LyricDocument? = synchronized(entries) { entries[key]?.document }` |
| app/src/main/java/com/songguomusic/app/data/repository/PlaylistRepository.kt:39 | 协程所有权 | `scope = CoroutineScope(SupervisorJob() + Dispatchers.Default),` |
| app/src/main/java/com/songguomusic/app/data/repository/PlaylistRepository.kt:68 | 前置条件/失败分支 | `require(id != FAVORITES_PLAYLIST_ID) { "“我喜欢的音乐”是固定歌单，不能删除" }` |
| app/src/main/java/com/songguomusic/app/data/sources/MusicDataSourceRepository.kt:48 | 索引前提 | `val sources: Flow<List<MusicDataSource>> = context.musicDataSourcesStore.data.map { decode(it[key]) }` |
| app/src/main/java/com/songguomusic/app/data/sources/MusicDataSourceRepository.kt:50 | 主线程/线程切换 | `suspend fun credentials(source: MusicDataSource): MusicSourceCredentials = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/sources/MusicDataSourceRepository.kt:56 | 主线程/线程切换 | `) = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/sources/MusicDataSourceRepository.kt:67 | 索引前提 | `val current = decode(prefs[key])` |
| app/src/main/java/com/songguomusic/app/data/sources/MusicDataSourceRepository.kt:69 | 索引前提 | `prefs[key] = json.encodeToString(current.filterNot { it.id == record.id } + record)` |
| app/src/main/java/com/songguomusic/app/data/sources/MusicDataSourceRepository.kt:75 | 索引前提 | `prefs[key] = json.encodeToString(decode(prefs[key]).filterNot { it.id == id })` |
| app/src/main/java/com/songguomusic/app/data/sources/MusicSourceProtocol.kt:69 | 前置条件/失败分支 | `require(salt.length >= 6)` |
| app/src/main/java/com/songguomusic/app/data/sources/MusicSourceProtocol.kt:72 | 非空断言 | `return normalizeSubsonicAddress(address).toHttpUrlOrNull()!!.newBuilder()` |
| app/src/main/java/com/songguomusic/app/data/sources/MusicSourceProtocol.kt:143 | 主线程/线程切换 | `withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/sources/NavidromeRecommendations.kt:30 | 索引前提 | `* Run [request] and retry it once after [retryDelayMs] when it fails transiently.` |
| app/src/main/java/com/songguomusic/app/data/sources/NavidromeRepository.kt:51 | 协程所有权 | `}.stateIn(kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + Dispatchers.IO),` |
| app/src/main/java/com/songguomusic/app/data/sources/NavidromeRepository.kt:54 | 非空断言 | `internal suspend fun activeId(): String = activeSource.first { it != null }!!.id` |
| app/src/main/java/com/songguomusic/app/data/sources/NavidromeRepository.kt:61 | 索引前提 | `extensionCache[key]?.let { return it }` |
| app/src/main/java/com/songguomusic/app/data/sources/NavidromeRepository.kt:69 | 索引前提 | `extensionCache[key] = result` |
| app/src/main/java/com/songguomusic/app/data/sources/NavidromeRepository.kt:74 | 协程所有权 | `private val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + Dispatchers.IO)` |
| app/src/main/java/com/songguomusic/app/data/sources/NavidromeRepository.kt:80 | 索引前提 | `val changed = previous.keys.filter { previous[it] != current[it] }.toSet()` |
| app/src/main/java/com/songguomusic/app/data/sources/NavidromeRepository.kt:106 | 主线程/线程切换 | `internal suspend fun getMusicFolders(sourceId: String): List<NavidromeFolder> = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/sources/NavidromeRepository.kt:112 | 主线程/线程切换 | `internal suspend fun getArtists(sourceId: String, folderId: String?): List<NavidromeArtist> = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/sources/NavidromeRepository.kt:117 | 主线程/线程切换 | `internal suspend fun getArtist(sourceId: String, id: String): NavidromeArtistDetail = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/sources/NavidromeRepository.kt:122 | 主线程/线程切换 | `internal suspend fun getAlbumList2(sourceId: String, folderId: String?, offset: Int, type: String = "alphabeticalByName"): List<NavidromeAlbum> = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/sources/NavidromeRepository.kt:127 | 主线程/线程切换 | `internal suspend fun getAlbum(sourceId: String, id: String): NavidromeAlbumDetail = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/sources/NavidromeRepository.kt:132 | 主线程/线程切换 | `internal suspend fun search3(sourceId: String, folderId: String?, query: String, offset: Int = 0, limit: Int = 50): NavidromeSearch = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/sources/NavidromeRepository.kt:148 | 主线程/线程切换 | `withContext(Dispatchers.IO) { withNavidromeRetry { loadRecommendations(sourceId, kind, force) } }` |
| app/src/main/java/com/songguomusic/app/data/sources/NavidromeRepository.kt:166 | 主线程/线程切换 | `internal suspend fun playlists(sourceId: String): List<NavidromePlaylist> = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/sources/NavidromeRepository.kt:171 | 主线程/线程切换 | `internal suspend fun playlist(sourceId: String, id: String): List<Song> = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/sources/NavidromeRepository.kt:176 | 主线程/线程切换 | `internal suspend fun starred(sourceId: String): List<Song> = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/sources/NavidromeRepository.kt:187 | 主线程/线程切换 | `suspend fun setLiked(song: Song, liked: Boolean): Boolean = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/sources/NavidromeRepository.kt:190 | 前置条件/失败分支 | `val session = session(checkNotNull(song.dataSourceId))` |
| app/src/main/java/com/songguomusic/app/data/sources/NavidromeRepository.kt:192 | 前置条件/失败分支 | `session.get(if (liked) "star" else "unstar", mapOf("id" to checkNotNull(song.remoteId)))` |
| app/src/main/java/com/songguomusic/app/data/sources/NavidromeRepository.kt:197 | 主线程/线程切换 | `internal suspend fun addToPlaylist(sourceId: String, playlistId: String, song: Song) = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/sources/NavidromeRepository.kt:198 | 前置条件/失败分支 | `check(song.dataSourceId == sourceId) { "歌曲来源与目标歌单不一致" }` |
| app/src/main/java/com/songguomusic/app/data/sources/NavidromeRepository.kt:201 | 前置条件/失败分支 | `session.get("updatePlaylist", mapOf("playlistId" to playlistId, "songIdToAdd" to checkNotNull(song.remoteId)))` |
| app/src/main/java/com/songguomusic/app/data/sources/NavidromeRepository.kt:205 | 前置条件/失败分支 | `check(song.platformData["dataSourceAccount"] == accountHash(session.credentials.username)) {` |
| app/src/main/java/com/songguomusic/app/data/sources/NavidromeRepository.kt:211 | 前置条件/失败分支 | `check(accountHash(current.credentials.username) == owner) { "音乐源账号已切换，请重新打开" }` |
| app/src/main/java/com/songguomusic/app/data/sources/NavidromeRepository.kt:214 | 主线程/线程切换 | `internal suspend fun getSong(song: Song): Song = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/sources/NavidromeRepository.kt:215 | 前置条件/失败分支 | `val session = session(checkNotNull(song.dataSourceId))` |
| app/src/main/java/com/songguomusic/app/data/sources/NavidromeRepository.kt:217 | 前置条件/失败分支 | `val detail = session.get("getSong", mapOf("id" to checkNotNull(song.remoteId))).obj("song")` |
| app/src/main/java/com/songguomusic/app/data/sources/NavidromeRepository.kt:222 | 主线程/线程切换 | `suspend fun resolvePlayback(song: Song): Song = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/sources/NavidromeRepository.kt:266 | 前置条件/失败分支 | `require(key.startsWith("server:")) { "音乐源歌单标识无效" }` |
| app/src/main/java/com/songguomusic/app/data/sources/NavidromeRepository.kt:290 | 前置条件/失败分支 | `require(remote != "__starred__")` |
| app/src/main/java/com/songguomusic/app/data/sources/NavidromeRepository.kt:300 | 前置条件/失败分支 | `check(index >= 0) { "歌曲已不在歌单中，请刷新" }` |
| app/src/main/java/com/songguomusic/app/data/sources/NavidromeRepository.kt:320 | 主线程/线程切换 | `internal suspend fun lyrics(song: Song): String? = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/data/sources/NavidromeRepository.kt:321 | 前置条件/失败分支 | `val session = session(checkNotNull(song.dataSourceId))` |
| app/src/main/java/com/songguomusic/app/data/sources/NavidromeRepository.kt:324 | 前置条件/失败分支 | `val root = session.get("getLyricsBySongId", mapOf("id" to checkNotNull(song.remoteId)))` |
| app/src/main/java/com/songguomusic/app/data/sources/NavidromeRepository.kt:361 | 前置条件/失败分支 | `require(parts.size == 3 && parts.all(String::isNotBlank)) { "音乐库标识无效" }` |
| app/src/main/java/com/songguomusic/app/diagnostics/RenderPipelineDiagnostics.kt:90 | 索引前提 | `val instance = current.instances[key] ?: if (current.instances.size < 256)` |
| app/src/main/java/com/songguomusic/app/lyrics/EstimatedLyricWordTimings.kt:16 | 索引前提 | `val line = lines[index]` |
| app/src/main/java/com/songguomusic/app/lyrics/EstimatedLyricWordTimings.kt:25 | 范围前提 | `val estimatedDuration = (weight * 320L).coerceIn(1_400L, 6_000L)` |
| app/src/main/java/com/songguomusic/app/lyrics/LrcParser.kt:43 | 索引前提 | `metadata[key] = value` |
| app/src/main/java/com/songguomusic/app/lyrics/LrcParser.kt:83 | 索引前提 | `abs(availableTranslations[index].first - line.timeMs)` |
| app/src/main/java/com/songguomusic/app/lyrics/LrcParser.kt:86 | 索引前提 | `?.takeIf { abs(availableTranslations[it].first - line.timeMs) <= TRANSLATION_MATCH_TOLERANCE_MS }` |
| app/src/main/java/com/songguomusic/app/lyrics/LyricWordHighlight.kt:84 | 索引前提 | `if (lyricWordProgress(cues[i].word, positionMs) != 1f) {` |
| app/src/main/java/com/songguomusic/app/lyrics/LyricWordHighlight.kt:116 | 范围前提 | `val halo = haloShadows[(haloStrength * 16f).toInt().coerceIn(0, 16)]` |
| app/src/main/java/com/songguomusic/app/lyrics/LyricWordHighlight.kt:146 | 索引前提 | `val start = (word.startChar until word.endChar).firstOrNull { !text[it].isWhitespace() }` |
| app/src/main/java/com/songguomusic/app/lyrics/LyricWordHighlight.kt:148 | 索引前提 | `val end = (word.endChar - 1 downTo start).first { !text[it].isWhitespace() } + 1` |
| app/src/main/java/com/songguomusic/app/lyrics/LyricWordHighlight.kt:153 | 索引前提 | `boundary in 1 until length && this[boundary - 1].isHighSurrogate() && this[boundary].isLowSurrogate()` |
| app/src/main/java/com/songguomusic/app/lyrics/LyricWordHighlight.kt:158 | 范围前提 | `else -> ((positionMs - word.timeMs).toDouble() / word.durationMs).coerceIn(0.0, 1.0).toFloat()` |
| app/src/main/java/com/songguomusic/app/lyrics/LyricWordHighlight.kt:192 | 范围前提 | `return (envelope * release * strength).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/lyrics/LyricWordHighlight.kt:196 | 范围前提 | `val t = value.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/lyrics/LyricsFollowMotion.kt:159 | 范围前提 | `val carry = 1f - ((frameNanos - start).toFloat() / releaseNanos).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/lyrics/LyricsFollowMotion.kt:162 | 索引前提 | `val delayedPosition = trail.positionAt(frameNanos - delays[slot])` |
| app/src/main/java/com/songguomusic/app/lyrics/LyricsSettingsCard.kt:148 | 前置条件/失败分支 | `val slot = requireNotNull(LocalRootCardSlotBridge.current)` |
| app/src/main/java/com/songguomusic/app/lyrics/LyricsStage.kt:339 | 范围前提 | `followMotion.follow(listState, currentIndex.coerceIn(document.lines.indices), -anchor, motion, isPlaying)` |
| app/src/main/java/com/songguomusic/app/lyrics/LyricsStage.kt:490 | 范围前提 | `alpha = (lyricAlpha.value * .72f).coerceIn(.2f, .7f)` |
| app/src/main/java/com/songguomusic/app/lyrics/WordTimedLyricsParser.kt:175 | 索引前提 | `val originals = originalsByText[text] ?: continue` |
| app/src/main/java/com/songguomusic/app/lyrics/WordTimedLyricsParser.kt:222 | 索引前提 | `if (rows[end].index in matched \|\| rows[end].index != rows[start].index + end - start) break` |
| app/src/main/java/com/songguomusic/app/lyrics/WordTimedLyricsParser.kt:249 | 索引前提 | `if (source.size != target.size \|\| source.indices.any { source[it].value != target[it].value }) return emptyList()` |
| app/src/main/java/com/songguomusic/app/lyrics/WordTimedLyricsParser.kt:254 | 索引前提 | `val start = target[first].start` |
| app/src/main/java/com/songguomusic/app/lyrics/WordTimedLyricsParser.kt:255 | 索引前提 | `val end = target[last].end` |
| app/src/main/java/com/songguomusic/app/lyrics/WordTimedLyricsParser.kt:279 | 索引前提 | `val originals = originalByText[text] ?: continue` |
| app/src/main/java/com/songguomusic/app/lyrics/WordTimedLyricsParser.kt:285 | 索引前提 | `originals[occurrence]` |
| app/src/main/java/com/songguomusic/app/lyrics/WordTimedLyricsParser.kt:305 | 索引前提 | `val line = original[index]` |
| app/src/main/java/com/songguomusic/app/lyrics/WordTimedLyricsParser.kt:306 | 索引前提 | `val timed = native[index]` |
| app/src/main/java/com/songguomusic/app/lyrics/WordTimedLyricsParser.kt:326 | 索引前提 | `val targetCharacters = finalText.indices.filter { !finalText[it].isWhitespace() }` |
| app/src/main/java/com/songguomusic/app/lyrics/WordTimedLyricsParser.kt:328 | 索引前提 | `for (i in originalText.indices) before[i + 1] = before[i] + if (originalText[i].isWhitespace()) 0 else 1` |
| app/src/main/java/com/songguomusic/app/lyrics/WordTimedLyricsParser.kt:340 | 索引前提 | `val start = targetCharacters[first]` |
| app/src/main/java/com/songguomusic/app/lyrics/WordTimedLyricsParser.kt:341 | 索引前提 | `val end = if (last + 1 < targetCharacters.size) targetCharacters[last + 1] else finalText.length` |
| app/src/main/java/com/songguomusic/app/player/AudioVisualAnalyzer.kt:63 | 前置条件/失败分支 | `init { require(sampleRate > 0) }` |
| app/src/main/java/com/songguomusic/app/player/AudioVisualAnalyzer.kt:82 | 范围前提 | `.toInt().coerceIn(0, SPECTRUM_BAND_COUNT - 1)` |
| app/src/main/java/com/songguomusic/app/player/AudioVisualAnalyzer.kt:110 | 前置条件/失败分支 | `require(mode != NativeAudioAnalysisMode.NONE)` |
| app/src/main/java/com/songguomusic/app/player/AudioVisualAnalyzer.kt:135 | 范围前提 | `samples[filled++] = if (sample.isFinite()) sample.coerceIn(-1f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/player/AudioVisualAnalyzer.kt:148 | 索引前提 | `val sample = samples[i]` |
| app/src/main/java/com/songguomusic/app/player/AudioVisualAnalyzer.kt:151 | 索引前提 | `real[i] = sample * hann[i]` |
| app/src/main/java/com/songguomusic/app/player/AudioVisualAnalyzer.kt:152 | 索引前提 | `imaginary[i] = 0f` |
| app/src/main/java/com/songguomusic/app/player/AudioVisualAnalyzer.kt:168 | 范围前提 | `val rawEnergy = (rms * sqrt(2f)).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/player/AudioVisualAnalyzer.kt:181 | 索引前提 | `val power = real[bin] * real[bin] + imaginary[bin] * imaginary[bin]` |
| app/src/main/java/com/songguomusic/app/player/AudioVisualAnalyzer.kt:191 | 索引前提 | `val band = binBands[bin]` |
| app/src/main/java/com/songguomusic/app/player/AudioVisualAnalyzer.kt:192 | 索引前提 | `if (band >= 0) bandPower[band] += power` |
| app/src/main/java/com/songguomusic/app/player/AudioVisualAnalyzer.kt:196 | 范围前提 | `fun normalized(power: Float) = sqrt(power * normalization).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/player/AudioVisualAnalyzer.kt:197 | 索引前提 | `for (i in drumPower.indices) drumPower[i] = normalized(drumPower[i])` |
| app/src/main/java/com/songguomusic/app/player/AudioVisualAnalyzer.kt:212 | 范围前提 | `val rawEnergy = (rms * sqrt(2f)).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/player/AudioVisualAnalyzer.kt:215 | 索引前提 | `val raw = normalized(bandPower[i])` |
| app/src/main/java/com/songguomusic/app/player/AudioVisualAnalyzer.kt:216 | 索引前提 | `flux += max(0f, raw - previousBands[i])` |
| app/src/main/java/com/songguomusic/app/player/AudioVisualAnalyzer.kt:217 | 索引前提 | `previousBands[i] = raw` |
| app/src/main/java/com/songguomusic/app/player/AudioVisualAnalyzer.kt:218 | 索引前提 | `envelopes[i] = envelope(envelopes[i], raw.pow(0.7f))` |
| app/src/main/java/com/songguomusic/app/player/AudioVisualAnalyzer.kt:225 | 范围前提 | `onset = ((flux - onsetThreshold) / (onsetThreshold + 0.015f)).coerceIn(0.15f, 1f)` |
| app/src/main/java/com/songguomusic/app/player/DrumOnsetDetector.kt:52 | 索引前提 | `fun rise(i: Int): Float = (max(0f, bands[i] - previous[i]) /` |
| app/src/main/java/com/songguomusic/app/player/DrumOnsetDetector.kt:53 | 索引前提 | `max(.012f, floor[i] * .7f + previous[i] * .3f)).coerceAtMost(3f)` |
| app/src/main/java/com/songguomusic/app/player/DrumOnsetDetector.kt:58 | 范围前提 | `val highSupport = (bands[3] / max(.02f, bands[2] * .22f)).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/player/DrumOnsetDetector.kt:65 | 范围前提 | `val kickSupport = (bands[0] / max(.012f, bands[1] * .75f + bands[2] * .10f)).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/player/DrumOnsetDetector.kt:72 | 范围前提 | `val brightness = (bands[3] / max(.018f, bands[1] * .6f + bands[2] * .18f)).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/player/DrumOnsetDetector.kt:86 | 范围前提 | `snap = (snareValue / max(.001f, kickValue + snareValue)).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/player/DrumOnsetDetector.kt:89 | 索引前提 | `floor[i] += (bands[i] - floor[i]) * floorAdaptation` |
| app/src/main/java/com/songguomusic/app/player/DrumOnsetDetector.kt:90 | 索引前提 | `previous[i] = bands[i]` |
| app/src/main/java/com/songguomusic/app/player/DrumOnsetDetector.kt:104 | 索引前提 | `cooldowns[channel] = (cooldowns[channel] - hopSeconds).coerceAtLeast(0f)` |
| app/src/main/java/com/songguomusic/app/player/DrumOnsetDetector.kt:105 | 索引前提 | `val threshold = max(minimum, means[channel] + deviations[channel] * 1.5f)` |
| app/src/main/java/com/songguomusic/app/player/DrumOnsetDetector.kt:106 | 索引前提 | `val hit = audible && cooldowns[channel] == 0f && score > threshold + margin` |
| app/src/main/java/com/songguomusic/app/player/DrumOnsetDetector.kt:108 | 索引前提 | `sequences[channel]++` |
| app/src/main/java/com/songguomusic/app/player/DrumOnsetDetector.kt:109 | 范围前提 | `strengths[channel] = sqrt(((score - threshold) / (threshold + .7f)).coerceIn(.04f, 1f))` |
| app/src/main/java/com/songguomusic/app/player/DrumOnsetDetector.kt:109 | 索引前提 | `strengths[channel] = sqrt(((score - threshold) / (threshold + .7f)).coerceIn(.04f, 1f))` |
| app/src/main/java/com/songguomusic/app/player/DrumOnsetDetector.kt:111 | 范围前提 | `confidences[channel] = (((score - threshold) / (threshold + .25f)).coerceIn(0f, 1f) * .7f +` |
| app/src/main/java/com/songguomusic/app/player/DrumOnsetDetector.kt:111 | 索引前提 | `confidences[channel] = (((score - threshold) / (threshold + .25f)).coerceIn(0f, 1f) * .7f +` |
| app/src/main/java/com/songguomusic/app/player/DrumOnsetDetector.kt:112 | 范围前提 | `timbreSupport.coerceIn(0f, 1f) * .3f).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/player/DrumOnsetDetector.kt:113 | 索引前提 | `cooldowns[channel] = refractory` |
| app/src/main/java/com/songguomusic/app/player/DrumOnsetDetector.kt:115 | 索引前提 | `deviations[channel] += (abs(score - means[channel]) - deviations[channel]) * adaptation` |
| app/src/main/java/com/songguomusic/app/player/DrumOnsetDetector.kt:116 | 索引前提 | `means[channel] += (score - means[channel]) * adaptation` |
| app/src/main/java/com/songguomusic/app/player/EmilyPcmBridge.kt:109 | 范围前提 | `val limit = maxBytes.coerceIn(8_192, 131_072)` |
| app/src/main/java/com/songguomusic/app/player/EmilyPcmBridge.kt:154 | 索引前提 | `val chunk = chunks[index]` |
| app/src/main/java/com/songguomusic/app/player/EmilyPcmBridge.kt:157 | 索引前提 | `while (end < chunks.size && canJoinEmilyPcmChunks(chunk, size, chunks[end])) {` |
| app/src/main/java/com/songguomusic/app/player/EmilyPcmBridge.kt:158 | 索引前提 | `size += chunks[end].bytes.size` |
| app/src/main/java/com/songguomusic/app/player/EmilyPcmBridge.kt:162 | 索引前提 | `for (i in index until end) parts.add(chunks[i].bytes)` |
| app/src/main/java/com/songguomusic/app/player/EmilyPcmBridge.kt:168 | 索引前提 | `val bytes = chunks[i].bytes` |
| app/src/main/java/com/songguomusic/app/player/Fft.kt:20 | 前置条件/失败分支 | `require(n == im.size && n > 1 && (n and (n - 1)) == 0) { "FFT size must be a power of two" }` |
| app/src/main/java/com/songguomusic/app/player/Fft.kt:27 | 索引前提 | `val i = plan.swaps[swap]` |
| app/src/main/java/com/songguomusic/app/player/Fft.kt:28 | 索引前提 | `val j = plan.swaps[swap + 1]` |
| app/src/main/java/com/songguomusic/app/player/Fft.kt:29 | 索引前提 | `val tr = re[i]; re[i] = re[j]; re[j] = tr` |
| app/src/main/java/com/songguomusic/app/player/Fft.kt:30 | 索引前提 | `val ti = im[i]; im[i] = im[j]; im[j] = ti` |
| app/src/main/java/com/songguomusic/app/player/Fft.kt:43 | 索引前提 | `val tr = re[i]; re[i] = re[j]; re[j] = tr` |
| app/src/main/java/com/songguomusic/app/player/Fft.kt:44 | 索引前提 | `val ti = im[i]; im[i] = im[j]; im[j] = ti` |
| app/src/main/java/com/songguomusic/app/player/Fft.kt:57 | 索引前提 | `wRe = plan.real[stage]` |
| app/src/main/java/com/songguomusic/app/player/Fft.kt:58 | 索引前提 | `wIm = plan.imaginary[stage]` |
| app/src/main/java/com/songguomusic/app/player/Fft.kt:124 | 索引前提 | `real[stage] = cos(angle)` |
| app/src/main/java/com/songguomusic/app/player/Fft.kt:125 | 索引前提 | `imaginary[stage] = -sin(angle)` |
| app/src/main/java/com/songguomusic/app/player/NeighborAudioCache.kt:49 | 范围前提 | `val target = (maxBytes ?: capacityBytes).coerceIn(512L * 1024 * 1024, 4L * 1024 * 1024 * 1024)` |
| app/src/main/java/com/songguomusic/app/player/NeighborAudioCache.kt:50 | 资源生命周期 | `if (cache != null && capacityBytes != target) { cache?.release(); cache = null }` |
| app/src/main/java/com/songguomusic/app/player/NeighborAudioCache.kt:101 | 主线程/线程切换 | `withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/player/NeighborAudioCache.kt:247 | 前置条件/失败分支 | `checkNotNull(active).read(buffer, offset, length)` |
| app/src/main/java/com/songguomusic/app/player/NeighborAudioCache.kt:250 | 前置条件/失败分支 | `val data = checkNotNull(request)` |
| app/src/main/java/com/songguomusic/app/player/NeighborAudioCache.kt:253 | 前置条件/失败分支 | `checkNotNull(active).read(buffer, offset, length)` |
| app/src/main/java/com/songguomusic/app/player/OnlineQueuePlanner.kt:42 | 索引前提 | `return history[cursor]` |
| app/src/main/java/com/songguomusic/app/player/OnlineQueuePlanner.kt:57 | 索引前提 | `return history[cursor]` |
| app/src/main/java/com/songguomusic/app/player/OnlineQueuePlanner.kt:110 | 索引前提 | `if (size != queueSize \|\| cursor !in history.indices \|\| history[cursor] != currentIndex) {` |
| app/src/main/java/com/songguomusic/app/player/PlaybackHelpers.kt:81 | 前置条件/失败分支 | `require(header.size <= 1_048_576)` |
| app/src/main/java/com/songguomusic/app/player/PlaybackHelpers.kt:83 | 前置条件/失败分支 | `require(size <= 1_310_720L)` |
| app/src/main/java/com/songguomusic/app/player/PlaybackHelpers.kt:136 | 索引前提 | `(pathIdStart until path.length).all { path[it] in '0'..'9' } &&` |
| app/src/main/java/com/songguomusic/app/player/PlaybackHelpers.kt:189 | 索引前提 | `queueStableKeys[index] == targetStableKey && (!currentIsTarget \|\| index != currentIndex)` |
| app/src/main/java/com/songguomusic/app/player/PlaybackService.kt:64 | 协程所有权 | `private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)` |
| app/src/main/java/com/songguomusic/app/player/PlaybackService.kt:230 | 资源生命周期 | `mediaSession?.release()` |
| app/src/main/java/com/songguomusic/app/player/PlaybackSupport.kt:43 | 前置条件/失败分支 | `init { require(capacity in 1..256) }` |
| app/src/main/java/com/songguomusic/app/player/PlaybackSupport.kt:156 | 索引前提 | `* Bridges system media controls to [PlayerController]'s complete queue.` |
| app/src/main/java/com/songguomusic/app/player/PlaybackSupport.kt:448 | 索引前提 | `* independent channels. [onFrame] must consume, not retain, the reused channel` |
| app/src/main/java/com/songguomusic/app/player/PlaybackSupport.kt:462 | 前置条件/失败分支 | `init { require(channels in 1..32 && rate > 0) }` |
| app/src/main/java/com/songguomusic/app/player/PlaybackSupport.kt:482 | 前置条件/失败分支 | `require(size in 0..bytes.size && start >= 0L)` |
| app/src/main/java/com/songguomusic/app/player/PlaybackSupport.kt:517 | 索引前提 | `val signed = (bytes[offset].toInt() and 0xff) or (bytes[offset + 1].toInt() shl 8)` |
| app/src/main/java/com/songguomusic/app/player/PlaybackSupport.kt:521 | 索引前提 | `(bytes[offset].toInt() and 0xff) or ((bytes[offset + 1].toInt() and 0xff) shl 8) or` |
| app/src/main/java/com/songguomusic/app/player/PlaybackSupport.kt:522 | 索引前提 | `((bytes[offset + 2].toInt() and 0xff) shl 16) or (bytes[offset + 3].toInt() shl 24),` |
| app/src/main/java/com/songguomusic/app/player/PlaybackSupport.kt:525 | 范围前提 | `val sample = if (value.isFinite()) value.coerceIn(-1f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/player/PlaybackSupport.kt:527 | 索引前提 | `if (includeChannels) channelSamples[channel] = sample` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:218 | 范围前提 | `val fadeDuration = remaining.coerceIn(1L, TRACK_FADE_MS)` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:220 | 范围前提 | `val progress = ((p.currentPosition - start).toFloat() / fadeDuration).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:239 | 范围前提 | `p.volume = ((SystemClock.uptimeMillis() - started).toFloat() / TRACK_FADE_MS).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:249 | 协程所有权 | `private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:272 | 索引前提 | `override fun get(index: Int): String = queueSongs[index].stableKey` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:310 | 前置条件/失败分支 | `check(listeningRecords.commit(write, metadata, mutationEpoch) != ListeningSnapshotDecision.INTEGRITY_CONFLICT) {` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:323 | 索引前提 | `/** Non-null when Media3 holds only the current item while [queueSongs] holds the full online queue. */` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:542 | 索引前提 | `if (listeningAccountScopes[source] == account) return` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:546 | 索引前提 | `listeningAccountScopes[source] = account` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:676 | 主线程/线程切换 | `kotlinx.coroutines.withContext(Dispatchers.Main.immediate) {` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:687 | 主线程/线程切换 | `kotlinx.coroutines.withContext(Dispatchers.Main.immediate) {` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:739 | 索引前提 | `if (queueSongs[i].source in setOf(MusicSource.NETEASE, MusicSource.KUGOU)) {` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:740 | 索引前提 | `queueSongs[i] = queueSongs[i].withoutAccountPlaybackResolution()` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:747 | 索引前提 | `if (!mustResolve && current != null && index in queueSongs.indices) queueSongs[index] = current` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:756 | 索引前提 | `_currentSong.value = queueSongs[index]` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:769 | 资源生命周期 | `interruptionHandler?.release()` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:795 | 资源生命周期 | `player.release()` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:844 | 索引前提 | `session.songIds.mapNotNull { byId[it] }` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:854 | 范围前提 | `val index = session.index.coerceIn(0, songs.size - 1)` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:874 | 索引前提 | `_currentSong.value = songs[index]` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:876 | 索引前提 | `_durationMs.value = songs[index].durationMs.coerceAtLeast(0L)` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:878 | 索引前提 | `startupFavoriteRestorer.restore(songs[index])` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:880 | 索引前提 | `_currentSong.value?.stableKey != songs[index].stableKey) {` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:910 | 索引前提 | `val currentResolution = remoteMusicRepository.resolvePlayback(songs[index])` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:914 | 索引前提 | `queueSongs[index] = playable` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:984 | 索引前提 | `val target = queueSongs[index]` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:1036 | 索引前提 | `queueSongs[index] = playable` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:1090 | 索引前提 | `if (songs[startIndex].stableKey != playableCurrent.stableKey) return` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:1111 | 索引前提 | `queueSongs[startIndex] = playableCurrent` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:1179 | 范围前提 | `val decodeSidePx = context.resources.displayMetrics.widthPixels.coerceIn(300, 1440)` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:1210 | 索引前提 | `val prefetchJob = coroutineContext[Job] ?: return@launch` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:1219 | 索引前提 | `val myJob = coroutineContext[Job] ?: prefetchJob` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:1220 | 索引前提 | `pendingQueuePrefetch[myJob] = target.stableKey to (target.source != MusicSource.SPOTIFY)` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:1228 | 索引前提 | `if (liveIndex >= 0 && queueSongs[liveIndex].remoteStreamUrl == null) {` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:1229 | 索引前提 | `queueSongs[liveIndex] = playable` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:1594 | 索引前提 | `queueRecentAccountOwner = recentAccountOwner(songs[startIndex])` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:1665 | 范围前提 | `val insertIndex = (adjustedCurrentIndex + 1).coerceIn(0, queueSongs.size)` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:1672 | 范围前提 | `val finalCurrentIndex = adjustedCurrentIndex.coerceIn(0, queueSongs.lastIndex)` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:1683 | 索引前提 | `_currentSong.value = queueSongs[finalCurrentIndex]` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:1698 | 范围前提 | `val insertIndex = (currentQueueIndex() + 1).coerceIn(0, queueSongs.size)` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:1781 | 范围前提 | `val index = currentQueueIndex().coerceIn(0, queueSongs.lastIndex)` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:1850 | 索引前提 | `else _currentSong.value = queueSongs[nextIndex]` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:1920 | 索引前提 | `queueSongs[index] = annotated` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:1953 | 索引前提 | `if (queueSongs[index].source == source) {` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:1954 | 索引前提 | `queueSongs[index] = queueSongs[index].withoutResolvedPlaybackQuality()` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:1962 | 前置条件/失败分支 | `val currentSongToSwitch = requireNotNull(current)` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:1964 | 索引前提 | `val previousQuality = previousPreferences[source] ?: defaultPlaybackQuality(source)` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:2001 | 索引前提 | `queueSongs[currentIndex] = annotated` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:2092 | 索引前提 | `if (queueSongs[index].source == source && index != currentIndex) {` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:2093 | 索引前提 | `queueSongs[index] = queueSongs[index].withoutResolvedPlaybackQuality()` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:2096 | 索引前提 | `queueSongs[currentIndex] = playable` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:2332 | 索引前提 | `queueSongs[index] = playable` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:2376 | 索引前提 | `* [finishCurrentTrack] 为 true 时，到点后等待当前曲完整结束再截断自动续播。` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:2482 | 范围前提 | `val target = ms.coerceIn(0L, duration.coerceAtLeast(0L))` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:2512 | 主线程/线程切换 | `internal suspend fun prefetchNeighborAudio(song: Song): Boolean = withContext(Dispatchers.Main.immediate) {` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:2520 | 索引前提 | `val targetUids = queueSongs.indices.asSequence().filter { it != origin && queueSongs[it] == song }` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:2544 | 索引前提 | `neighborAudioResolutions[uid]?.let { it.isUsableFor(song) && it.authority == authority } == true` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:2586 | 索引前提 | `val uid = queueItemUids[index]` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:2587 | 索引前提 | `if (index != liveOrigin && uid in targetUids && queueSongs[index].neighborAudioIdentity() == targetIdentity) {` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:2589 | 索引前提 | `neighborAudioResolutions[uid] = result` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:2653 | 索引前提 | `val candidate = neighborAudioResolutions[uid]?.takeIf { it.isUsableFor(target) } ?: return null` |
| app/src/main/java/com/songguomusic/app/player/PlayerController.kt:2946 | 索引前提 | `queueSongs[index] = refreshed` |
| app/src/main/java/com/songguomusic/app/player/RhythmPercussiveSeparator.kt:38 | 前置条件/失败分支 | `init { require(sourceRate in 8_000..384_000); require(channels in 1..32) }` |
| app/src/main/java/com/songguomusic/app/player/RhythmPercussiveSeparator.kt:88 | 前置条件/失败分支 | `require(sourceFrame >= 0L)` |
| app/src/main/java/com/songguomusic/app/player/RhythmPercussiveSeparator.kt:103 | 范围前提 | `val value = samples[channel].let { if (it.isFinite()) it.toDouble().coerceIn(-1.0, 1.0) else 0.0 }` |
| app/src/main/java/com/songguomusic/app/player/RhythmPercussiveSeparator.kt:103 | 索引前提 | `val value = samples[channel].let { if (it.isFinite()) it.toDouble().coerceIn(-1.0, 1.0) else 0.0 }` |
| app/src/main/java/com/songguomusic/app/player/RhythmPercussiveSeparator.kt:104 | 索引前提 | `filtered[channel] = if (lowPass.isEmpty()) value else lowPass[channel][1].step(lowPass[channel][0].step(value))` |
| app/src/main/java/com/songguomusic/app/player/RhythmPercussiveSeparator.kt:114 | 范围前提 | `result = push((1.0 + phase).coerceIn(0.0, 1.0), sourceFrame, sampleTimeUs)` |
| app/src/main/java/com/songguomusic/app/player/RhythmPercussiveSeparator.kt:124 | 索引前提 | `ring[channel][write] = (previous[channel] + (filtered[channel] - previous[channel]) * fraction).toFloat()` |
| app/src/main/java/com/songguomusic/app/player/RhythmPercussiveSeparator.kt:137 | 索引前提 | `real[channel][i] = ring[channel][cursor] * hann[i]; imaginary[channel][i] = 0f` |
| app/src/main/java/com/songguomusic/app/player/RhythmPercussiveSeparator.kt:140 | 索引前提 | `Fft.fft(real[channel], imaginary[channel]); fftTransforms++` |
| app/src/main/java/com/songguomusic/app/player/RhythmPercussiveSeparator.kt:142 | 索引前提 | `val re = real[channel][bin]; val im = imaginary[channel][bin]` |
| app/src/main/java/com/songguomusic/app/player/RhythmPercussiveSeparator.kt:143 | 索引前提 | `powers[bin] += (re * re + im * im) / activeChannels` |
| app/src/main/java/com/songguomusic/app/player/RhythmPercussiveSeparator.kt:147 | 索引前提 | `powers.copyInto(history[historyWrite]); historyWrite = (historyWrite + 1) % temporalSize` |
| app/src/main/java/com/songguomusic/app/player/RhythmPercussiveSeparator.kt:153 | 索引前提 | `val power = powers[bin].toDouble() * if (bin == bins - 1) 1.0 else 2.0` |
| app/src/main/java/com/songguomusic/app/player/RhythmPercussiveSeparator.kt:155 | 索引前提 | `for (i in 0 until temporalSize) temporalScratch[i] = history[i][bin]` |
| app/src/main/java/com/songguomusic/app/player/RhythmPercussiveSeparator.kt:166 | 索引前提 | `frequencyScratch[offset + radius] = powers[reflected]` |
| app/src/main/java/com/songguomusic/app/player/RhythmPercussiveSeparator.kt:174 | 范围前提 | `residual += power * (1.0 - mh - mp).coerceIn(0.0, 1.0)` |
| app/src/main/java/com/songguomusic/app/player/RhythmPercussiveSeparator.kt:176 | 范围前提 | `val rms = sqrt(total / (windowSize * windowSquareSum)).coerceIn(0.0, 1.0)` |
| app/src/main/java/com/songguomusic/app/player/RhythmPercussiveSeparator.kt:178 | 范围前提 | `val h = (harmonic / total).coerceIn(0.0, 1.0)` |
| app/src/main/java/com/songguomusic/app/player/RhythmPercussiveSeparator.kt:179 | 范围前提 | `val p = (percussive / total).coerceIn(0.0, 1.0)` |
| app/src/main/java/com/songguomusic/app/player/RhythmPercussiveSeparator.kt:180 | 范围前提 | `val residualShare = (residual / total).coerceIn(0.0, 1.0)` |
| app/src/main/java/com/songguomusic/app/player/RhythmPercussiveSeparator.kt:182 | 范围前提 | `val confidence = (kotlin.math.abs(h - p) * (1.0 - residualShare)).coerceIn(0.0, 1.0)` |
| app/src/main/java/com/songguomusic/app/player/RhythmPercussiveSeparator.kt:194 | 索引前提 | `val next = values[i]; var j = i - 1` |
| app/src/main/java/com/songguomusic/app/player/RhythmPercussiveSeparator.kt:195 | 索引前提 | `while (j >= 0 && values[j] > next) { values[j + 1] = values[j]; j-- }` |
| app/src/main/java/com/songguomusic/app/player/RhythmPercussiveSeparator.kt:196 | 索引前提 | `values[j + 1] = next` |
| app/src/main/java/com/songguomusic/app/player/RhythmTransientAnalyzer.kt:59 | 前置条件/失败分支 | `init { require(sampleRate in 8_000..384_000) }` |
| app/src/main/java/com/songguomusic/app/player/RhythmTransientAnalyzer.kt:94 | 前置条件/失败分支 | `require(samples.size in 1..32)` |
| app/src/main/java/com/songguomusic/app/player/RhythmTransientAnalyzer.kt:100 | 索引前提 | `val input = finiteInput(samples[channel])` |
| app/src/main/java/com/songguomusic/app/player/RhythmTransientAnalyzer.kt:101 | 索引前提 | `channelInput[channel] = input` |
| app/src/main/java/com/songguomusic/app/player/RhythmTransientAnalyzer.kt:112 | 范围前提 | `if (sample.isFinite()) sample.toDouble().coerceIn(-1.0, 1.0) else 0.0` |
| app/src/main/java/com/songguomusic/app/player/RhythmTransientAnalyzer.kt:115 | 前置条件/失败分支 | `require(sourceFrame >= 0L)` |
| app/src/main/java/com/songguomusic/app/player/RhythmTransientAnalyzer.kt:146 | 范围前提 | `val continuity = (low.slowRms() / max(.0001, l)).coerceIn(0.0, 1.0)` |
| app/src/main/java/com/songguomusic/app/player/RhythmTransientAnalyzer.kt:147 | 范围前提 | `val sustain = (low.slowRms() * 3.0).coerceIn(0.0, 1.0) * continuity * lowShare` |
| app/src/main/java/com/songguomusic/app/player/RhythmTransientAnalyzer.kt:153 | 非空断言 | `val separationApplied = separationReady && spectral!!.confidence >= .15f` |
| app/src/main/java/com/songguomusic/app/player/RhythmTransientAnalyzer.kt:154 | 非空断言 | `val support = if (separationApplied) spectral!!.percussiveRatio * spectral.confidence else 0f` |
| app/src/main/java/com/songguomusic/app/player/RhythmTransientAnalyzer.kt:170 | 非空断言 | `separationReady, separationApplied, if (separationReady) spectral!!.sampleTimeUs else Long.MIN_VALUE,` |
| app/src/main/java/com/songguomusic/app/player/RhythmTransientAnalyzer.kt:171 | 非空断言 | `if (separationReady) spectral!!.percussiveRatio else 0f,` |
| app/src/main/java/com/songguomusic/app/player/RhythmTransientAnalyzer.kt:172 | 非空断言 | `if (separationReady) spectral!!.harmonicRatio else 0f,` |
| app/src/main/java/com/songguomusic/app/player/RhythmTransientAnalyzer.kt:173 | 非空断言 | `if (separationReady) spectral!!.residualRatio else 1f,` |
| app/src/main/java/com/songguomusic/app/player/RhythmTransientAnalyzer.kt:174 | 非空断言 | `if (separationReady) spectral!!.confidence else 0f)` |
| app/src/main/java/com/songguomusic/app/player/RhythmTransientAnalyzer.kt:216 | 索引前提 | `for (channel in 0 until count) power += channelFilters[channel].power(samples[channel])` |
| app/src/main/java/com/songguomusic/app/player/RhythmTransientAnalyzer.kt:230 | 范围前提 | `var strength = (rise / max(.008, sqrt(peak) * .72)).coerceIn(0.0, 1.0)` |
| app/src/main/java/com/songguomusic/app/player/RhythmTransientAnalyzer.kt:244 | 范围前提 | `((fastRms - impactValley) / max(.008, sqrt(peak) * .72)).coerceIn(0.0, 1.0))` |
| app/src/main/java/com/songguomusic/app/player/RhythmTransientAnalyzer.kt:298 | 索引前提 | `powers[head] = fast` |
| app/src/main/java/com/songguomusic/app/player/RhythmTransientAnalyzer.kt:300 | 索引前提 | `frames[head] = if (firstEnergyFrame >= 0) firstEnergyFrame else binStart` |
| app/src/main/java/com/songguomusic/app/player/RhythmTransientAnalyzer.kt:301 | 索引前提 | `times[head] = if (firstEnergyFrame >= 0) firstEnergyTimeUs else binTime` |
| app/src/main/java/com/songguomusic/app/player/RhythmTransientAnalyzer.kt:316 | 索引前提 | `attack = RawAttack(frames[onset], times[onset], frames[onset] + 1L)` |
| app/src/main/java/com/songguomusic/app/player/RhythmTransientAnalyzer.kt:327 | 索引前提 | `if (powers[before] > powers[valley] * 1.02 + .0000001) break` |
| app/src/main/java/com/songguomusic/app/player/RhythmTransientAnalyzer.kt:330 | 索引前提 | `val threshold = powers[valley] + max(.0000005, (powers[latest] - powers[valley]) * .10)` |
| app/src/main/java/com/songguomusic/app/player/RhythmTransientAnalyzer.kt:332 | 索引前提 | `while (cursor != latest && powers[cursor] < threshold) cursor = (cursor + 1) % capacity` |
| app/src/main/java/com/songguomusic/app/player/RhythmTransientAnalyzer.kt:339 | 范围前提 | `private val omega = 2.0 * PI * frequency.coerceIn(5.0, rate * .47) / rate` |
| app/src/main/java/com/songguomusic/app/player/SpectrumProcessor.kt:311 | 非空断言 | `decoder!!.decode(packet.bytes, packet.size, packet.startBytePosition, packet.presentationTimeUs,` |
| app/src/main/java/com/songguomusic/app/player/SpectrumProcessor.kt:408 | 索引前提 | `val packet = packets[read]` |
| app/src/main/java/com/songguomusic/app/player/SystemFavoritePlayer.kt:42 | 索引前提 | `if (listeners[listener] === bridge) listener.onMediaMetadataChanged(updatedMetadata)` |
| app/src/main/java/com/songguomusic/app/player/SystemFavoritePlayer.kt:46 | 索引前提 | `if (listeners[listener] === bridge) listener.onEvents(this, events)` |
| app/src/main/java/com/songguomusic/app/player/SystemFavoritePlayer.kt:156 | 索引前提 | `listeners[listener] = bridge` |
| app/src/main/java/com/songguomusic/app/player/history/HistoryReplayEngine.kt:271 | 索引前提 | `if (existing >= 0) return HistorySingleQueuePlan(queue.toMutableList().also { it[existing] = song }, existing)` |
| app/src/main/java/com/songguomusic/app/player/history/HistoryReplayEngine.kt:272 | 范围前提 | `val insert = if (queue.isEmpty()) 0 else (currentIndex + 1).coerceIn(0, queue.size)` |
| app/src/main/java/com/songguomusic/app/player/history/ListeningHistoryReplay.kt:92 | 主线程/线程切换 | `return withContext(Dispatchers.Main.immediate) { player.captureHistoryPlaybackGuard().copy(accountSignature = accounts) }` |
| app/src/main/java/com/songguomusic/app/player/history/ListeningHistoryReplay.kt:95 | 主线程/线程切换 | `withContext(Dispatchers.Main.immediate) { player.isHistoryPlaybackGuardCurrent(guard) }` |
| app/src/main/java/com/songguomusic/app/player/history/ListeningHistoryReplay.kt:98 | 主线程/线程切换 | `return withContext(Dispatchers.Main.immediate) { stillRequested() && player.playHistorySongIfCurrent(guard, song) }` |
| app/src/main/java/com/songguomusic/app/player/history/ListeningHistoryReplay.kt:102 | 主线程/线程切换 | `return withContext(Dispatchers.Main.immediate) { stillRequested() && player.enqueueHistoryNextIfCurrent(guard, song) }` |
| app/src/main/java/com/songguomusic/app/player/history/ListeningHistoryReplay.kt:106 | 主线程/线程切换 | `return withContext(Dispatchers.Main.immediate) { stillRequested() && player.playHistoryDayIfCurrent(guard, songs, date) }` |
| app/src/main/java/com/songguomusic/app/player/history/ListeningHistoryReplay.kt:171 | 主线程/线程切换 | `private suspend fun currentLocalSong(id: Long): HistoryResourceResolution = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/player/listening/ListeningEventReducer.kt:8 | 索引前提 | `* A single-process listening ledger. Callers serialize inputs and persist [ListeningWrite]` |
| app/src/main/java/com/songguomusic/app/player/listening/ListeningEventReducer.kt:45 | 前置条件/失败分支 | `require(processSessionId.isNotBlank()) { "A process session ID is required" }` |
| app/src/main/java/com/songguomusic/app/player/listening/ListeningEventReducer.kt:139 | 前置条件/失败分支 | `event?.let { finish(it, requireNotNull(boundary.endReason), writes) }` |
| app/src/main/java/com/songguomusic/app/player/listening/ListeningEventReducer.kt:156 | 前置条件/失败分支 | `require(eventId.isNotBlank()) { "The event ID factory returned an empty ID" }` |
| app/src/main/java/com/songguomusic/app/player/listening/ListeningEventReducer.kt:197 | 前置条件/失败分支 | `require(input.inputSequence >= 0 && now.monotonicMs >= 0) { "Negative input sequence or monotonic time" }` |
| app/src/main/java/com/songguomusic/app/player/listening/ListeningEventReducer.kt:201 | 前置条件/失败分支 | `require(boundary.id.isNotBlank()) { "A boundary ID is required" }` |
| app/src/main/java/com/songguomusic/app/player/listening/ListeningEventReducer.kt:204 | 前置条件/失败分支 | `require(boundary.endReason != null) { "An end reason is required" }` |
| app/src/main/java/com/songguomusic/app/player/listening/ListeningEventReducer.kt:210 | 前置条件/失败分支 | `require(state.positionMs >= 0) { "Negative media position" }` |
| app/src/main/java/com/songguomusic/app/player/listening/ListeningEventReducer.kt:212 | 前置条件/失败分支 | `require(context.queueItemUid.isNotBlank() && context.playbackGeneration >= 0) { "Invalid playback intent" }` |
| app/src/main/java/com/songguomusic/app/player/listening/ListeningEventReducer.kt:214 | 前置条件/失败分支 | `is TrackIdentity.Online -> require(track.source.isNotBlank() && track.id.isNotBlank())` |
| app/src/main/java/com/songguomusic/app/player/listening/ListeningEventReducer.kt:215 | 前置条件/失败分支 | `is TrackIdentity.Local -> require(track.deviceScopeId.isNotBlank() && track.mediaStoreId >= 0)` |
| app/src/main/java/com/songguomusic/app/player/listening/ListeningEventReducer.kt:218 | 前置条件/失败分支 | `is ListeningAccountScope.Online -> require(scope.source.isNotBlank() && scope.userId.isNotBlank())` |
| app/src/main/java/com/songguomusic/app/player/listening/ListeningEventReducer.kt:219 | 前置条件/失败分支 | `is ListeningAccountScope.Guest -> require(scope.source.isNotBlank())` |
| app/src/main/java/com/songguomusic/app/player/listening/ListeningEventReducer.kt:220 | 前置条件/失败分支 | `is ListeningAccountScope.Unresolved -> require(scope.source.isNotBlank())` |
| app/src/main/java/com/songguomusic/app/player/listening/ListeningEventReducer.kt:221 | 前置条件/失败分支 | `is ListeningAccountScope.Local -> require(scope.deviceScopeId.isNotBlank())` |
| app/src/main/java/com/songguomusic/app/player/listening/ListeningEventReducer.kt:231 | 前置条件/失败分支 | `require(scopeSource == track.source) { "Track and account sources differ" }` |
| app/src/main/java/com/songguomusic/app/player/listening/ListeningEventReducer.kt:235 | 前置条件/失败分支 | `require(scope is ListeningAccountScope.Local && scope.deviceScopeId == track.deviceScopeId) {` |
| app/src/main/java/com/songguomusic/app/player/listening/ListeningEventReducer.kt:246 | 前置条件/失败分支 | `require(incoming.confirmedListenedMs >= 0 && incoming.revision >= 0)` |
| app/src/main/java/com/songguomusic/app/player/listening/ListeningEventReducer.kt:247 | 前置条件/失败分支 | `require(incoming.segments.sumOf { it.listenedMs } == incoming.confirmedListenedMs)` |
| app/src/main/java/com/songguomusic/app/player/listening/ListeningEventReducer.kt:251 | 前置条件/失败分支 | `ListeningSnapshotDecision.INTEGRITY_CONFLICT -> error("Conflicting recovery snapshots")` |
| app/src/main/java/com/songguomusic/app/player/listening/ListeningEventReducer.kt:256 | 前置条件/失败分支 | `require(it.lastConfirmedAt != null && it.segments.isNotEmpty()) { "Missing recovery confirmation" }` |
| app/src/main/java/com/songguomusic/app/player/listening/ListeningEventReducer.kt:345 | 前置条件/失败分支 | `check(endEpoch > epoch) { "A time-zone boundary did not advance" }` |
| app/src/main/java/com/songguomusic/app/player/listening/ListeningEventReducer.kt:350 | 索引前提 | `val existing = existingIndex?.let { segments[it] }` |
| app/src/main/java/com/songguomusic/app/player/listening/ListeningEventReducer.kt:357 | 前置条件/失败分支 | `segments[requireNotNull(existingIndex)] = requireNotNull(existing).copy(` |
| app/src/main/java/com/songguomusic/app/player/listening/ListeningModels.kt:143 | 前置条件/失败分支 | `require(stored.eventId == incoming.eventId) { "Cannot compare different event IDs" }` |
| app/src/main/java/com/songguomusic/app/player/listening/PlaybackListeningRecorder.kt:119 | 非空断言 | `reducer!!.recoverySnapshots.forEach {` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:293 | 资源生命周期 | `DisposableEffect(backdrop, enabled) {` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:298 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:332 | 前置条件/失败分支 | `val queueBackDispatcherOwner = checkNotNull(androidx.activity.compose.LocalOnBackPressedDispatcherOwner.current)` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:333 | 前置条件/失败分支 | `val queueNavigationEventDispatcherOwner = checkNotNull(` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:336 | 协程所有权 | `val appScope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:361 | 资源生命周期 | `DisposableEffect(pagerPageRequests) { onDispose { pagerPageRequests.interrupt() } }` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:540 | 索引前提 | `val playerSession = playerSessions[playerOwner]?.takeIf { it.present }` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:567 | 索引前提 | `(navigationPlayerHosts[owner] ?: 0) > 0 -> PlayerSurfaceHost.NAVIGATION` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:573 | 资源生命周期 | `DisposableEffect(Unit) {` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:574 | 资源生命周期 | `onDispose { playerSessions.values.forEach { it.dispose() } }` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:582 | 索引前提 | `playerSessions[owner]?.inputRetiring == true` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:820 | 资源生命周期 | `DisposableEffect(pagerPageRequests, rootEntry?.id) {` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:821 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:822 | 资源生命周期 | `archiveRetention.release()` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:828 | 资源生命周期 | `archiveRetention.release()` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:845 | 索引前提 | `val source = if (fromImmersive) immersiveCoverSources[playerOwner] else miniCoverSources[playerOwner]` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:859 | 索引前提 | `val mini = if (fromImmersive) immersiveCoverSources[owner] else miniCoverSources[owner]` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:917 | 索引前提 | `val localMiniSource = playerSessions[playerOwner]?.present == true \|\|` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:918 | 索引前提 | `catalogLocalMiniOwners[playerOwner] == true \|\| catalogPickerPageHandoffs[playerOwner] != null` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:972 | 索引前提 | `if (playerSessions[playerOwner]?.inputRetiring != true) closePlayerSession(playerOwner)` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:974 | 资源生命周期 | `archiveRetention.release()` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1119 | 索引前提 | `val session = playerSessions[immersiveOwner]` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1122 | 索引前提 | `playerHostSize, playerHostOrigins[immersiveOwner] ?: Offset.Zero)` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1138 | 索引前提 | `immersiveCoverSources[immersiveOwner] = PlayerCoverSource(immersiveOwner,` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1145 | 索引前提 | `val cover = usablePlayerCoverSource(immersiveCoverSources[immersiveOwner], immersiveOwner,` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1152 | 索引前提 | `playerSessions[immersiveOwner]?.takeIf { it.gestureOrigin == PlayerSurfaceGestureOrigin.MINI }` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1156 | 索引前提 | `playerSessions[immersiveOwner]?.takeIf { it.gestureOrigin == PlayerSurfaceGestureOrigin.MINI }?.let { dragging ->` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1193 | 索引前提 | `val miniSession = playerSessions[miniOwner]?.takeIf { it.present }` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1209 | 索引前提 | `playerHostSize, playerHostOrigins[miniOwner] ?: Offset.Zero)` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1243 | 索引前提 | `miniCoverSources[miniOwner] = measured` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1244 | 索引前提 | `if (!sourceIndependent && catalogLocalMiniOwners[miniOwner] != true &&` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1245 | 索引前提 | `catalogPickerPageHandoffs[miniOwner] == null) liveMiniCover[0] = measured` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1253 | 索引前提 | `val cover = usablePlayerCoverSource(miniCoverSources[miniOwner], miniOwner, song?.albumArtUri?.toString())` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1259 | 索引前提 | `playerSessions[miniOwner]?.takeIf { it.gestureOrigin == PlayerSurfaceGestureOrigin.MINI }` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1263 | 索引前提 | `playerSessions[miniOwner]?.takeIf { it.gestureOrigin == PlayerSurfaceGestureOrigin.MINI }?.let { session ->` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1274 | 索引前提 | `else if (catalogLocalMiniOwners[miniOwner] == true \|\| catalogPickerPageHandoffs[miniOwner] != null) 0f` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1321 | 索引前提 | `val session = playerSessions[owner]` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1375 | 索引前提 | `val mini = miniCoverSources[playerOwner]` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1559 | 索引前提 | `navController.currentBackStackEntry?.id?.takeIf { id -> id != from }?.let { id -> catalogOriginAnchors[id] = anchor }` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1569 | 索引前提 | `navController.currentBackStackEntry?.id?.takeIf { id -> id != from }?.let { id -> catalogOriginAnchors[id] = anchor }` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1605 | 索引前提 | `catalogOriginAnchors[id] = anchor` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1606 | 索引前提 | `catalogSongReturnTargets[id] = returnTarget` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1607 | 索引前提 | `returnSource?.menuHandoff?.let { catalogMenuHandoffs[id] = it }` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1612 | 索引前提 | `) catalogReturnPlaylistOwners[id] = sourceEntry.id` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1619 | 索引前提 | `catalogPickerPageHandoffs[destination] = pickerHandoff` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1634 | 索引前提 | `song != null && playerSessions[owner]?.present != true` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1653 | 索引前提 | `playerSessions[owner]?.let { session ->` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1659 | 索引前提 | `playerHostSize, playerHostOrigins[owner] ?: Offset.Zero)` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1737 | 索引前提 | `playerHostOrigins[owner] = it.positionInRoot()` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1779 | 范围前提 | `else if (session.songLaunch != null) (p / .18f).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1782 | 索引前提 | `this[PlayerCoverProgressKey] = session.progress` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1783 | 索引前提 | `this[PlayerCoverOriginKey] = when {` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1789 | 索引前提 | `this[PlayerCoverSourceBoundsKey] = cover.source.boundsInRoot` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1790 | 索引前提 | `cover.nativeTarget?.let { this[PlayerCoverTargetBoundsKey] = it.bounds }` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1791 | 索引前提 | `this[PlayerCoverDecisionKey] = "prepared=${cover.source.prepared};decision=${cover.surfaceDecisionMade};accepted=${cover.surfaceSourceInRoot != null};sourceRoot=${cover.source.rootSize};targetRoot=${cover.nativeTarget?.hostSize};joined=${cover.nativeTarget?.hasJoinedMirrors()};uriMatch=${cover.source.uri == song?.albumArtUri?.toString()}"` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1793 | 索引前提 | `song?.albumArtUri?.let { this[PlayerCoverUriKey] = it.toString() }` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1800 | 索引前提 | `coverPresentation.pagePose()?.let { this[PlayerCoverBoundsKey] = it.coverBounds }` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1802 | 索引前提 | `this[PlayerCoverSourceBoundsKey] = coverPresentation.transition.source.boundsInRoot` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1804 | 索引前提 | `coverPresentation.renderTarget()?.let { this[PlayerCoverTargetBoundsKey] = it.bounds }` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1805 | 索引前提 | `this[PlayerCoverProgressKey] = coverPresentation.progress()` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1806 | 索引前提 | `this[PlayerCoverOriginKey] = if (coverPresentation.transition.source.originToken != null) "SONG" else "MINI"` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1807 | 索引前提 | `coverPresentation.uri?.let { this[PlayerCoverUriKey] = it }` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1813 | 前置条件/失败分支 | `val sourceOwner = checkNotNull(LocalViewModelStoreOwner.current) as androidx.lifecycle.HasDefaultViewModelProviderFactory` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:1961 | 前置条件/失败分支 | `val accountViewModel = requireNotNull(rootAccountViewModel)` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:2213 | 资源生命周期 | `DisposableEffect(surfaceSource, rootButtonCardBackdrop) {` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:2215 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:2239 | 资源生命周期 | `DisposableEffect(rootArchiveRim) {` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:2242 | 资源生命周期 | `onDispose { if (rootArchiveRim.peerGeometryReady === ready) rootArchiveRim.peerGeometryReady = null }` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:2259 | 索引前提 | `LocalPlayerSurfaceVisible provides { owner -> playerSessions[owner]?.present == true },` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:2261 | 索引前提 | `playerSessions[owner]?.let { it.present && !it.inputRetiring } == true` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:2272 | 索引前提 | `if ((catalogLocalMiniOwners[owner] == true \|\| catalogPickerPageHandoffs[owner] != null) &&` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:2275 | 索引前提 | `val session = playerSessions[owner]?.takeIf { it.present }` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:2292 | 索引前提 | `if (playerSessions[owner]?.present == true) {` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:2295 | 资源生命周期 | `DisposableEffect(owner) {` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:2296 | 索引前提 | `navigationPlayerHosts[owner] = (navigationPlayerHosts[owner] ?: 0) + 1` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:2297 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:2298 | 索引前提 | `val remaining = (navigationPlayerHosts[owner] ?: 1) - 1` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:2300 | 索引前提 | `else navigationPlayerHosts[owner] = remaining` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:2372 | 资源生命周期 | `archiveRetention.release()` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:2518 | 资源生命周期 | `DisposableEffect(entry.id) {` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:2519 | 资源生命周期 | `onDispose { rootProjectionVisible.remove(entry.id) }` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:2551 | 资源生命周期 | `DisposableEffect(entry.id, stageBackdrop) {` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:2553 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:2821 | 资源生命周期 | `DisposableEffect(pending) {` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:2822 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:2841 | 索引前提 | `pickerHandoff?.sourceOwner?.let { playerSessions[it]?.present } == true,` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:2954 | 索引前提 | `(catalogLocalMiniOwners[playerOwner] == true \|\| catalogPickerPageHandoffs[playerOwner] != null)` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:2972 | 索引前提 | `if (publishedMiniOwner[0] != playerOwner \|\| miniCoverSources[playerOwner] == null) {` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:2975 | 索引前提 | `miniCoverSources[playerOwner] = measured.copy(owner = playerOwner)` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:2993 | 范围前提 | `val t = (immersiveScenePresence.value / MiniPlayerImmersiveFadeEnd).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:2996 | 范围前提 | `val trayChrome = homeTrayChrome.value.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:3013 | 范围前提 | `selected = SongChromeDestination.entries[topLevelPagerState.currentPage.coerceIn(SongChromeDestination.entries.indices)],` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:3074 | 范围前提 | `val rootPresence = routeChromeMotion.value().coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:3077 | 范围前提 | `(1f - chromeScrollMotion.verticalProgress.coerceIn(0f, 1f))` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:3079 | 范围前提 | `val trayChrome = homeTrayChrome.value.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:3237 | 索引前提 | `val queueBackdrop = buttonCardBackdrop ?: immersiveStageBackdrops[queueInputOwner] ?: rootBodyBackdrop` |
| app/src/main/java/com/songguomusic/app/ui/AppRoot.kt:3345 | 索引前提 | `playerSessions[owner]?.present == true && playerSurfaceHost(owner) == PlayerSurfaceHost.PARKED` |
| app/src/main/java/com/songguomusic/app/ui/PlayerViewModel.kt:158 | 主线程/线程切换 | `.onEach { colors -> withContext(Dispatchers.IO) { lastArtworkTint.save(colors.first().toArgb()) } }` |
| app/src/main/java/com/songguomusic/app/ui/PlayerViewModel.kt:218 | 前置条件/失败分支 | `check(neteaseAccountRepository.setSongLikedConfirmed(songId, !liked, song))` |
| app/src/main/java/com/songguomusic/app/ui/PlayerViewModel.kt:232 | 主线程/线程切换 | `private suspend fun loadPalette(artwork: android.net.Uri): List<Color> = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/ui/components/AccountCardFusion.kt:29 | 范围前提 | `private val bodyRadius = cornerRadius.coerceIn(0f, minOf(halfWidth, halfHeight).coerceAtLeast(0f))` |
| app/src/main/java/com/songguomusic/app/ui/components/AccountCardFusion.kt:194 | 范围前提 | `val steps = ceil((end - start) / 8f).toInt().coerceIn(2, 192)` |
| app/src/main/java/com/songguomusic/app/ui/components/AccountCardFusion.kt:213 | 索引前提 | `for (i in 1 until points.size) path.lineTo(points[i].x, bodyCenter.y - points[i].y)` |
| app/src/main/java/com/songguomusic/app/ui/components/AccountCardFusion.kt:214 | 索引前提 | `for (i in points.indices.reversed()) path.lineTo(points[i].x, bodyCenter.y + points[i].y)` |
| app/src/main/java/com/songguomusic/app/ui/components/AccountCardFusion.kt:227 | 范围前提 | `fromCenter.x.coerceIn(-coreHalfWidth, coreHalfWidth),` |
| app/src/main/java/com/songguomusic/app/ui/components/AccountCardFusion.kt:228 | 范围前提 | `fromCenter.y.coerceIn(-coreHalfHeight, coreHalfHeight),` |
| app/src/main/java/com/songguomusic/app/ui/components/AccountCardFusion.kt:233 | 范围前提 | `val overlap = ((reach - sourceRadius + bodyRadius) / 2f).coerceIn(0f, bodyRadius)` |
| app/src/main/java/com/songguomusic/app/ui/components/AccountCardFusion.kt:256 | 范围前提 | `val radius = cornerRadius.coerceIn(0f, minOf(halfWidth, halfHeight).coerceAtLeast(0f))` |
| app/src/main/java/com/songguomusic/app/ui/components/AddToPlaylistDialogs.kt:132 | 索引前提 | `pluginAccess[pluginId]?.scope == playlist.platformData["pluginScope"] &&` |
| app/src/main/java/com/songguomusic/app/ui/components/AddToPlaylistDialogs.kt:180 | 索引前提 | `(source != MusicSource.PLUGIN \|\| song.pluginId?.let { pluginAccess[it]?.canCreate } == true)) ({ creating = true }) else null,` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:236 | 索引前提 | `uri?.let { this[PlayerCoverUriKey] = it.toString() }` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:258 | 前置条件/失败分支 | `val requestUri = checkNotNull(effectiveUri)` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:262 | 索引前提 | `.apply { extras[ArtworkDisplaySourceUriKey] = requestUri.toString() }.build()` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:269 | 索引前提 | `val completedUri = state.result.request.extras[ArtworkDisplaySourceUriKey]?.let(Uri::parse)` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:280 | 索引前提 | `val completedUri = state.result.request.extras[ArtworkDisplaySourceUriKey]?.let(Uri::parse)` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:425 | 主线程/线程切换 | `val cachedSharp = withContext(Dispatchers.Default) {` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:430 | 主线程/线程切换 | `val (coverAnalysis, miniThumbnail) = withContext(Dispatchers.Default) {` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:457 | 主线程/线程切换 | `withContext(Dispatchers.Default) { derived.prepareToDraw() }` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:477 | 主线程/线程切换 | `val bitmap = rawBitmap?.let { withContext(Dispatchers.Default) { normalizePlayerCoverBitmap(it) } }` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:483 | 主线程/线程切换 | `val (coverAnalysis, miniThumbnail) = withContext(Dispatchers.Default) {` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:509 | 主线程/线程切换 | `withContext(Dispatchers.Default) { derived.prepareToDraw() }` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:529 | 范围前提 | `val top = ((source.height - side) * 0.45f).roundToInt().coerceIn(0, source.height - side)` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:573 | 索引前提 | `.mapNotNull { (memory[it]?.image as? BitmapImage)?.bitmap }` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:583 | 主线程/线程切换 | `val onDisk = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:673 | 资源生命周期 | `DisposableEffect(targets) { onDispose { targets.close() } }` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:742 | 索引前提 | `this[RenderedArtworkIdentityKey] = RenderedArtworkIdentity(` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:759 | 范围前提 | `val safeBackgroundProgress = backgroundOnlyProgress.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:805 | 非空断言 | `clearSourceSize!!.width, clearSourceSize.height) }` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:986 | 范围前提 | `val safeBackgroundProgress = backgroundOnlyProgress.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1022 | 范围前提 | `.coerceIn(0.01f, 0.98f)` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1137 | 范围前提 | `val p = coverPresentation.progress().coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1163 | 非空断言 | `for (band in listOfNotNull(feather!!.top, feather.bottom)) {` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1169 | 非空断言 | `}) { drawRect(frameFeather!!, blendMode = BlendMode.DstIn) }` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1255 | 索引前提 | `this[PlayerCoverSharpHiddenKey] = hideSharp` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1256 | 索引前提 | `this[PlayerCoverBoundsKey] = coverPresentation?.artworkCropBounds() ?: clearBounds` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1257 | 索引前提 | `coverUri?.let { this[PlayerCoverUriKey] = it }` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1284 | 范围前提 | `val p = edgeReveal().coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1313 | 范围前提 | `val p = edgeReveal().coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1348 | 范围前提 | `?.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1387 | 范围前提 | `val safeProgress = progress.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1391 | 范围前提 | `.map { it.position.coerceIn(0f, 1f) }` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1412 | 范围前提 | `val safePosition = position.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1417 | 索引前提 | `val left = sortedStops[rightIndex - 1]` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1418 | 索引前提 | `val right = sortedStops[rightIndex]` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1420 | 范围前提 | `val localProgress = ((safePosition - left.position) / span).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1429 | 范围前提 | `artworkAlpha + (backgroundAlpha - artworkAlpha) * progress.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1430 | 范围前提 | `).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1443 | 范围前提 | `fun fraction(y: Float): Float = (y / screenHeight).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1463 | 索引前提 | `this[lastIndex] = ArtworkBottomGradientStop(` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1510 | 范围前提 | `horizontalBias = x.coerceIn(0f, 1f) * 2f - 1f,` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1511 | 范围前提 | `verticalBias = y.coerceIn(0f, 1f) * 2f - 1f,` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1629 | 范围前提 | `val targetSide = decodeSidePx.coerceIn(300, 1440)` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1647 | 主线程/线程切换 | `val bitmap = rawBitmap?.let { withContext(Dispatchers.Default) { normalizePlayerCoverBitmap(it) } }` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1649 | 主线程/线程切换 | `withContext(Dispatchers.Default) {` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1654 | 主线程/线程切换 | `withContext(Dispatchers.Default) { derived.prepareToDraw() }` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1690 | 主线程/线程切换 | `val bitmaps = withContext(Dispatchers.Default) {` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1738 | 资源生命周期 | `inner.recycle()` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1828 | 范围前提 | `val safeSourceY = sourceY.coerceIn(0, innerHeight - 1)` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1910 | 范围前提 | `}.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1927 | 索引前提 | `raw = raw[index],` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1928 | 索引前提 | `near = near[index],` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1929 | 索引前提 | `middle = middle[index],` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1930 | 索引前提 | `far = far[index],` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1933 | 范围前提 | `val outputAlpha = ((blended ushr 24) * opacity).roundToInt().coerceIn(0, 255)` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1934 | 索引前提 | `outputPixels[index] = (outputAlpha shl 24) or (blended and 0x00FFFFFF)` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1967 | 索引前提 | `* Returns the original row for an edge-relative depth. Only rows inside [repairDepth] are clamped;` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1984 | 范围前提 | `val safeRepairDepth = repairDepth.coerceIn(0, maxDepth)` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:1985 | 范围前提 | `val repairedDepth = maxOf(depthFromEdge.coerceIn(0, maxDepth), safeRepairDepth)` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:2005 | 范围前提 | `val distance = distanceFromBoundary.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:2047 | 范围前提 | `).roundToInt().coerceIn(0, 255)` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:2056 | 范围前提 | `val safe = value.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:2082 | 主线程/线程切换 | `diffuse = withContext(Dispatchers.Default) {` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:2122 | 范围前提 | `alpha = (255 * opacity).roundToInt().coerceIn(0, 255)` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:2179 | 范围前提 | `val color = source[row + offset.coerceIn(0, width - 1)]` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:2196 | 范围前提 | `val leaving = source[row + (x - radius).coerceIn(0, width - 1)]` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:2197 | 范围前提 | `val entering = source[row + (x + radius + 1).coerceIn(0, width - 1)]` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:2218 | 范围前提 | `val color = horizontal[offset.coerceIn(0, height - 1) * width + x]` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:2235 | 范围前提 | `val leaving = horizontal[(y - radius).coerceIn(0, height - 1) * width + x]` |
| app/src/main/java/com/songguomusic/app/ui/components/Artwork.kt:2236 | 范围前提 | `val entering = horizontal[(y + radius + 1).coerceIn(0, height - 1) * width + x]` |
| app/src/main/java/com/songguomusic/app/ui/components/ArtworkColorPolicies.kt:45 | 主线程/线程切换 | `color = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/ui/components/ArtworkColorPolicies.kt:77 | 范围前提 | `return Color.hsl(hsl[0], hsl[1].coerceIn(.40f, .86f), .76f)` |
| app/src/main/java/com/songguomusic/app/ui/components/ArtworkColorPolicies.kt:122 | 范围前提 | `else -> (from + (to - from) * p).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/ArtworkColorPolicies.kt:140 | 范围前提 | `else -> (baseline + (protectedAlpha - baseline) * r).coerceIn(0f, .88f)` |
| app/src/main/java/com/songguomusic/app/ui/components/ArtworkColorPolicies.kt:151 | 范围前提 | `if (value.isFinite()) value.coerceIn(0f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/components/ArtworkColorPolicies.kt:162 | 主线程/线程切换 | `suspend fun read(uri: Uri): Bitmap? = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/ui/components/ArtworkColorPolicies.kt:179 | 主线程/线程切换 | `suspend fun write(uri: Uri, background: Bitmap) = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/ui/components/ArtworkColorPolicies.kt:187 | 前置条件/失败分支 | `check(background.compress(Bitmap.CompressFormat.PNG, 100, output))` |
| app/src/main/java/com/songguomusic/app/ui/components/ArtworkColorPolicies.kt:241 | 前置条件/失败分支 | `val before = checkNotNull(artworkAnalysisKey(bitmap)) { "Artwork bitmap is recycled" }` |
| app/src/main/java/com/songguomusic/app/ui/components/ArtworkColorPolicies.kt:247 | 前置条件/失败分支 | `val after = checkNotNull(artworkAnalysisKey(bitmap)) { "Artwork bitmap was recycled during analysis" }` |
| app/src/main/java/com/songguomusic/app/ui/components/ArtworkColorPolicies.kt:292 | 范围前提 | `val y = ((row + .5f) * bitmap.height / rows).toInt().coerceIn(0, bitmap.height - 1)` |
| app/src/main/java/com/songguomusic/app/ui/components/ArtworkColorPolicies.kt:294 | 范围前提 | `val x = ((column + .5f) * bitmap.width / columns).toInt().coerceIn(0, bitmap.width - 1)` |
| app/src/main/java/com/songguomusic/app/ui/components/BoundedBackdropRasterLease.kt:18 | 资源生命周期 | `DisposableEffect(source, owner) {` |
| app/src/main/java/com/songguomusic/app/ui/components/BoundedBackdropRasterLease.kt:30 | 资源生命周期 | `onDispose { lease.close() }` |
| app/src/main/java/com/songguomusic/app/ui/components/BoundedBackdropRasterLease.kt:41 | 资源生命周期 | `DisposableEffect(source, owner) {` |
| app/src/main/java/com/songguomusic/app/ui/components/BoundedBackdropRasterLease.kt:50 | 资源生命周期 | `onDispose { lease.close() }` |
| app/src/main/java/com/songguomusic/app/ui/components/ButtonCardPopoverMotion.kt:29 | 范围前提 | `val clock = progress.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/ButtonCardPopoverMotion.kt:57 | 范围前提 | `((clock - travel.startProgress) / (endProgress - travel.startProgress)).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/ButtonGlassExpansion.kt:82 | 资源生命周期 | `DisposableEffect(panel, light, poseProvider) {` |
| app/src/main/java/com/songguomusic/app/ui/components/ButtonGlassExpansion.kt:84 | 资源生命周期 | `onDispose { light.unbind(panel) }` |
| app/src/main/java/com/songguomusic/app/ui/components/ButtonGlassExpansion.kt:227 | 范围前提 | `opticalProgress = pose.opticalProgress.coerceIn(0f, 1f),` |
| app/src/main/java/com/songguomusic/app/ui/components/ButtonGlassExpansion.kt:229 | 范围前提 | `contentAlpha = pose.contentAlpha.coerceIn(0f, 1f),` |
| app/src/main/java/com/songguomusic/app/ui/components/ButtonGlassExpansion.kt:242 | 范围前提 | `.let { if (it.isFinite()) it.coerceIn(0f, 1f) else 0f }` |
| app/src/main/java/com/songguomusic/app/ui/components/ButtonGlassExpansion.kt:245 | 范围前提 | `val alpha = providedPose()?.shellAlpha?.coerceIn(0f, 1f) ?: profile.shellAlpha(p, hasSource)` |
| app/src/main/java/com/songguomusic/app/ui/components/ButtonGlassExpansion.kt:250 | 范围前提 | `providedPose()?.contentAlpha?.coerceIn(0f, 1f) ?: profile.contentAlpha(p)` |
| app/src/main/java/com/songguomusic/app/ui/components/ButtonGlassExpansion.kt:274 | 范围前提 | `val source = sourceOpticalProgress?.takeIf { it.isFinite() }?.coerceIn(0f, 1f) ?: return p` |
| app/src/main/java/com/songguomusic/app/ui/components/ButtonGlassExpansion.kt:306 | 范围前提 | `providedPose()?.let { return it.cornerRadiusPx.coerceIn(0f, bounds.size.minDimension / 2f) }` |
| app/src/main/java/com/songguomusic/app/ui/components/ButtonGlassExpansion.kt:312 | 范围前提 | `.coerceIn(0f, bounds.size.minDimension / 2f)` |
| app/src/main/java/com/songguomusic/app/ui/components/ButtonGlassExpansion.kt:325 | 范围前提 | `.coerceIn(0f, bounds.size.minDimension / 2f)` |
| app/src/main/java/com/songguomusic/app/ui/components/ButtonGlassExpansion.kt:547 | 范围前提 | `val blur = sampled.accountContentBlur?.coerceIn(0f, 1f) ?: 0f` |
| app/src/main/java/com/songguomusic/app/ui/components/ButtonGlassExpansion.kt:571 | 索引前提 | `sharedTravelBlurByDensity[key]?.let { return it }` |
| app/src/main/java/com/songguomusic/app/ui/components/ButtonGlassExpansion.kt:577 | 索引前提 | `}.also { sharedTravelBlurByDensity[key] = it }` |
| app/src/main/java/com/songguomusic/app/ui/components/CardTransitionBackdrop.kt:30 | 范围前提 | `val level = (amount.coerceIn(0f, 1f) * 31f).roundToInt()` |
| app/src/main/java/com/songguomusic/app/ui/components/CardTransitionBackdrop.kt:32 | 索引前提 | `if (!attempted[level]) {` |
| app/src/main/java/com/songguomusic/app/ui/components/CardTransitionBackdrop.kt:33 | 索引前提 | `attempted[level] = true` |
| app/src/main/java/com/songguomusic/app/ui/components/CardTransitionBackdrop.kt:35 | 索引前提 | `effects[level] = runCatching {` |
| app/src/main/java/com/songguomusic/app/ui/components/CardTransitionBackdrop.kt:40 | 索引前提 | `return effects[level]` |
| app/src/main/java/com/songguomusic/app/ui/components/CardTransitionBackdrop.kt:45 | 范围前提 | `val p = if (progress.isFinite()) progress.coerceIn(0f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/components/CloudPlaylistCreationViewModel.kt:47 | 前置条件/失败分支 | `require(canCreateCloudPlaylist(song.source))` |
| app/src/main/java/com/songguomusic/app/ui/components/CloudPlaylistCreationViewModel.kt:53 | 前置条件/失败分支 | `val source = pluginApp.source(checkNotNull(song.pluginId))` |
| app/src/main/java/com/songguomusic/app/ui/components/CloudPlaylistCreationViewModel.kt:66 | 前置条件/失败分支 | `check(platforms.pluginSongAccountOwner(song) == pluginOwner) { "音源账号已变化，请重新打开" }` |
| app/src/main/java/com/songguomusic/app/ui/components/CloudPlaylistCreationViewModel.kt:67 | 前置条件/失败分支 | `val created = pluginApp.createPlaylist(checkNotNull(song.pluginId), name, expectedScope = checkNotNull(pluginScope))` |
| app/src/main/java/com/songguomusic/app/ui/components/CloudPlaylistCreationViewModel.kt:79 | 前置条件/失败分支 | `platforms.addToPlaylist(checkNotNull(target.platform), song, expectedOwner = pluginOwner)` |
| app/src/main/java/com/songguomusic/app/ui/components/CloudPlaylistCreationViewModel.kt:87 | 索引前提 | `internal fun forget(id: String) { if (operations[id]?.state?.value?.busy != true) operations.remove(id) }` |
| app/src/main/java/com/songguomusic/app/ui/components/CoverAmbientGlass.kt:157 | 范围前提 | `return if (saturation < .10f) 0f else amount.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/CoverAmbientGlass.kt:185 | 资源生命周期 | `DisposableEffect(registry, bodyKey, backdrop) {` |
| app/src/main/java/com/songguomusic/app/ui/components/CoverAmbientGlass.kt:190 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoGlassOpticalProfile.kt:53 | 范围前提 | `if (value.isFinite()) value.coerceIn(0f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoGlassOpticalProfile.kt:78 | 范围前提 | `val t = ((insideDp - BlendStartDp) / (BlendEndDp - BlendStartDp)).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoGlassOpticalProfile.kt:83 | 范围前提 | `if (value.isFinite()) value.coerceIn(0f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoGlassOpticalProfile.kt:100 | 范围前提 | `.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoGlassOpticalProfile.kt:105 | 范围前提 | `val t = phase.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoGlassOpticalProfile.kt:112 | 范围前提 | `val fraction = level.coerceIn(0, Levels - 1) / (Levels - 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoGlassOpticalProfile.kt:119 | 范围前提 | `val amount = if (mix.isFinite()) mix.coerceIn(0f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoGlassShader.kt:108 | 索引前提 | `float4 segment = segments[i];` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoGlassShader.kt:130 | 索引前提 | `float4 segment = segments[i];` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoGlassShader.kt:152 | 索引前提 | `float4 segment = segments[i];` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoGlassShader.kt:174 | 索引前提 | `float4 segment = segments[i];` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoGlassShader.kt:196 | 索引前提 | `float4 segment = segments[i];` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoGlassShader.kt:218 | 索引前提 | `float4 segment = segments[i];` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoGlassShader.kt:240 | 索引前提 | `float4 segment = segments[i];` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoGlassShader.kt:262 | 索引前提 | `float4 segment = segments[i];` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoGlassShader.kt:284 | 索引前提 | `float4 segment = segments[i];` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoGlassShader.kt:306 | 索引前提 | `float4 segment = segments[i];` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoGlassShader.kt:328 | 索引前提 | `float4 segment = segments[i];` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoGlassShader.kt:350 | 索引前提 | `float4 segment = segments[i];` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoGlassShader.kt:372 | 索引前提 | `float4 segment = segments[i];` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoGlassShader.kt:394 | 索引前提 | `float4 segment = segments[i];` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoGlassShader.kt:416 | 索引前提 | `float4 segment = segments[i];` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoGlassShader.kt:438 | 索引前提 | `float4 segment = segments[i];` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoGlassShader.kt:460 | 索引前提 | `float4 segment = segments[i];` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoGlassShader.kt:640 | 前置条件/失败分支 | `check(tintStart >= 0 && tintEnd > tintStart)` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoGlassShader.kt:692 | 前置条件/失败分支 | `check(tintStart >= 0 && tintEnd > tintStart)` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoGlassShader.kt:715 | 前置条件/失败分支 | `check(source.indexOf(LegacyEdge) == source.lastIndexOf(LegacyEdge) && source.contains(LegacyEdge))` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoGlassShader.kt:716 | 前置条件/失败分支 | `check(source.indexOf(LegacyTransfer) == source.lastIndexOf(LegacyTransfer) && source.contains(LegacyTransfer))` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoGlassShader.kt:726 | 前置条件/失败分支 | `check(Source.indexOf(LegacyHighlight) == Source.lastIndexOf(LegacyHighlight) && Source.contains(LegacyHighlight))` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoGlassShader.kt:727 | 前置条件/失败分支 | `check(Source.indexOf(LegacyOutline) == Source.lastIndexOf(LegacyOutline) && Source.contains(LegacyOutline))` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoGlassShader.kt:750 | 索引前提 | `if (programs.containsKey(key)) return programs[key]` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoGlassShader.kt:752 | 索引前提 | `programs[key] = it` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoLiquidGlass.kt:36 | 索引前提 | `consumers[consumer]?.get() ?: DemoExternalDrawSignalSlot(producer, consumer).also {` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoLiquidGlass.kt:37 | 索引前提 | `consumers[consumer] = java.lang.ref.WeakReference(it)` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoLiquidGlass.kt:61 | 前置条件/失败分支 | `check(android.os.Looper.myLooper() === android.os.Looper.getMainLooper())` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoLiquidGlass.kt:77 | 前置条件/失败分支 | `check(references > 0)` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoLiquidGlass.kt:121 | 资源生命周期 | `DisposableEffect(slot) {` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoLiquidGlass.kt:123 | 资源生命周期 | `onDispose { slot?.release() }` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoLiquidGlass.kt:182 | 索引前提 | `(shaders[source] as? android.graphics.RuntimeShader)?.let { return it }` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoLiquidGlass.kt:184 | 索引前提 | `return android.graphics.RuntimeShader(source).also { shaders[source] = it }` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoLiquidGlass.kt:187 | 索引前提 | `fun isLastUniformOwner(shader: Any, owner: Any): Boolean = lastUniformOwner[shader] === owner` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoLiquidGlass.kt:190 | 索引前提 | `lastUniformOwner[shader] = owner` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoLiquidGlass.kt:193 | 索引前提 | `fun getRegularBlur(key: DemoGlassRegularBlurKey): android.graphics.RenderEffect? = regularBlurs[key]` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoLiquidGlass.kt:196 | 索引前提 | `regularBlurs[key] = effect` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoLiquidGlass.kt:412 | 索引前提 | `geometry.segments[lastSegment], geometry.segments[lastSegment + 1],` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoLiquidGlass.kt:413 | 索引前提 | `geometry.segments[lastSegment + 2], geometry.segments[lastSegment + 3])` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoLiquidGlass.kt:731 | 前置条件/失败分支 | `if (clipBackgroundFallback) fallbackCanvas.clipPath(checkNotNull(backgroundFallbackPath), ClipOp.Intersect)` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoLiquidGlass.kt:854 | 范围前提 | `drawOutline(outline, Color.White.copy(alpha = (.3f * p.highlightIntensity * p.opacity).coerceIn(0f, 1f)),` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoLiquidGlass.kt:877 | 索引前提 | `* 真正的绘制在 [frostedGlass] 里；这里保留旧名字，避免改动调用方。` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoProgressiveGlass.kt:17 | 索引前提 | `if (programs.containsKey(domain)) return programs[domain]` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoProgressiveGlass.kt:20 | 索引前提 | `}.getOrNull().also { programs[domain] = it }` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoProgressiveGlass.kt:64 | 范围前提 | `shader.setFloatUniform("edgeSize", (edgeDp * density).coerceIn(.001f, size.height / 2))` |
| app/src/main/java/com/songguomusic/app/ui/components/DemoProgressiveGlass.kt:77 | 前置条件/失败分支 | `checkNotNull(combined), filter, android.graphics.BlendMode.PLUS)` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:250 | 范围前提 | `val fixedSheetHeight = (LocalConfiguration.current.screenHeightDp * .52f).dp.coerceIn(360.dp, 468.dp)` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:302 | 索引前提 | `onSelect = { index -> section = EmilyTuningSection.entries[index] },` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:308 | 索引前提 | `itemTestTag = { "emily_tuning_tab_${EmilyTuningSection.entries[it].name.lowercase()}" },` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:312 | 索引前提 | `EmilyTuningSection.entries[index].label,` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:516 | 范围前提 | `value = { ((value - minimum) / span).coerceIn(0f, 1f) },` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:518 | 范围前提 | `val raw = minimum + fraction.coerceIn(0f, 1f) * span` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:548 | 协程所有权 | `val scope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:564 | 资源生命周期 | `DisposableEffect(motion) { onDispose { currentInteraction(false); motion.cancel() } }` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:569 | 范围前提 | `val shown = currentValue().coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:573 | 范围前提 | `if (enabled) setProgress { currentChange((it / maximum).coerceIn(0f, 1f)); true }` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:580 | 范围前提 | `Key.DirectionLeft -> { currentChange((currentValue() + if (isLtr) -.05f else .05f).coerceIn(0f, 1f)); true }` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:581 | 范围前提 | `Key.DirectionRight -> { currentChange((currentValue() + if (isLtr) .05f else -.05f).coerceIn(0f, 1f)); true }` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:593 | 范围前提 | `fun physicalFraction(): Float = if (isLtr) currentValue().coerceIn(0f, 1f) else 1f - currentValue().coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:600 | 范围前提 | `val p = motion.pressure.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:626 | 范围前提 | `var lastLogical = currentValue().coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:629 | 范围前提 | `val bounded = physical.coerceIn(0f, length)` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:631 | 范围前提 | `val logical = (if (isLtr) bounded / length else 1f - bounded / length).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:676 | 范围前提 | `val p = motion.pressure.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:681 | 范围前提 | `val p = motion.pressure.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:694 | 范围前提 | `thickness = { 1f + .32f * motion.pressure.coerceIn(0f, 1f) },` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:708 | 范围前提 | `val p = motion.pressure.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:717 | 范围前提 | `val cx = (actual.width / 2f + motion.touchX).coerceIn(0f, actual.width)` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:718 | 范围前提 | `val cy = (actual.height / 2f + motion.touchY).coerceIn(0f, actual.height)` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:779 | 范围前提 | `else edge.animateTo(0f, policy.spatialSpring(1f, 480f, .01f), initialVelocity = speed.coerceIn(-1600f, 1600f))` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:815 | 协程所有权 | `val scope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:824 | 资源生命周期 | `LaunchedEffect(anyPressed, enabled) { if (anyPressed && enabled) pressure.press() else pressure.release() }` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:825 | 资源生命周期 | `DisposableEffect(pressure) { onDispose { pressure.cancel() } }` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:838 | 范围前提 | `.76f + .56f * pressure.pressProgress.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:895 | 协程所有权 | `val scope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:903 | 资源生命周期 | `LaunchedEffect(pressed, enabled) { if (pressed && enabled) pressure.press() else pressure.release() }` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:904 | 资源生命周期 | `DisposableEffect(pressure) { onDispose { pressure.cancel() } }` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:922 | 范围前提 | `val p = pressure.pressProgress.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:941 | 协程所有权 | `val scope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:959 | 资源生命周期 | `LaunchedEffect(pressed, enabled) { if (pressed && enabled) motion.press() else motion.release() }` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:960 | 资源生命周期 | `DisposableEffect(motion, gridPosition) { onDispose { motion.cancel(); gridPosition?.cancel() } }` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:983 | 索引前提 | `currentChange(options[idx].first)` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:985 | 范围前提 | `val nextIdx = (index + if (forward == isLtr) 1 else -1).coerceIn(0, options.lastIndex)` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:987 | 索引前提 | `currentChange(options[nextIdx].first)` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:1000 | 范围前提 | `val live = motion.value.coerceIn(0f, options.lastIndex.toFloat())` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:1113 | 协程所有权 | `val scope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:1126 | 资源生命周期 | `LaunchedEffect(pressed, enabled) { if (pressed && enabled) motion.press() else motion.release() }` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:1127 | 资源生命周期 | `DisposableEffect(motion) { onDispose { motion.cancel() } }` |
| app/src/main/java/com/songguomusic/app/ui/components/EmilySettingsSheet.kt:1137 | 范围前提 | `drawRoundRect(activeTint.copy(alpha = .34f * motion.value.coerceIn(0f, 1f)),` |
| app/src/main/java/com/songguomusic/app/ui/components/FrostedGlassMaterial.kt:50 | 索引前提 | `pixels[index] = if (random.nextFloat() < .5f) android.graphics.Color.argb(255, 255, 255, 255)` |
| app/src/main/java/com/songguomusic/app/ui/components/FrostedGlassMaterial.kt:81 | 范围前提 | `val inset = ceil(blurRadiusPx * 2f).toInt().coerceIn(0, 512)` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogAndSceneHelpers.kt:171 | 前置条件/失败分支 | `else -> error("A Soft Liquid control has at most four state glyphs")` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogAndSceneHelpers.kt:183 | 前置条件/失败分支 | `require(index in 0..3)` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogAndSceneHelpers.kt:393 | 范围前提 | `return (start * (1f - p) + expandedRadius * p).coerceIn(0f, liveMinimum.coerceAtLeast(0f) / 2f)` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogAndSceneHelpers.kt:398 | 范围前提 | `private fun bounded(value: Float): Float = if (value.isFinite()) value.coerceIn(0f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogAndSceneHelpers.kt:462 | 主线程/线程切换 | `value = withContext(Dispatchers.Default) { createQrBitmap(content).asImageBitmap() }` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogAndSceneHelpers.kt:656 | 资源生命周期 | `DisposableEffect(host, returningInput) {` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogAndSceneHelpers.kt:657 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogAndSceneHelpers.kt:692 | 范围前提 | `((progress - SongRowDotLead) / (1f - SongRowDotLead)).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogAndSceneHelpers.kt:695 | 范围前提 | `(ButtonCardCloseMillis * reveal.coerceIn(0f, 1f)).roundToInt().coerceAtLeast(64)` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogAndSceneHelpers.kt:699 | 范围前提 | `return 1f - accountCardReturnTravel(timeSeconds).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogAndSceneHelpers.kt:703 | 范围前提 | `val p = clock.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogAndSceneHelpers.kt:707 | 范围前提 | `return minOf(p, lead + .16f * (p - lead) + bodyProgress.coerceIn(0f, 1f))` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogAndSceneHelpers.kt:723 | 范围前提 | `val clamped = body.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogAndSceneHelpers.kt:725 | 范围前提 | `val compression = ((-body) / .019f).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogAndSceneHelpers.kt:726 | 范围前提 | `return (1f + .12f * gathering - .14f * compression).coerceIn(.84f, 1.14f)` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogAndSceneHelpers.kt:759 | 范围前提 | `val clamped = if (body.isFinite()) body.coerceIn(0f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogAndSceneHelpers.kt:920 | 前置条件/失败分支 | `val key = checkNotNull(rowSourceKey)` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogAndSceneHelpers.kt:979 | 资源生命周期 | `DisposableEffect(lifecycle) {` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogAndSceneHelpers.kt:991 | 资源生命周期 | `onDispose { lifecycle.removeObserver(observer) }` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogPageHandoff.kt:263 | 资源生命周期 | `DisposableEffect(session) { onDispose { session.dispose() } }` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogPageHandoff.kt:294 | 协程所有权 | `val scope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogPageHandoff.kt:383 | 资源生命周期 | `DisposableEffect(view, session, token) {` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogPageHandoff.kt:395 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogSiblingOverlay.kt:248 | 非空断言 | `leases.none { view!!.isInsideSiblingOverlay(it.frame) }` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogSiblingOverlay.kt:389 | 资源生命周期 | `DisposableEffect(host, parentContext, overlayTag) {` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogSiblingOverlay.kt:392 | 资源生命周期 | `onDispose { }` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogSiblingOverlay.kt:395 | 前置条件/失败分支 | `val lifecycleOwner = checkNotNull(host.ownerView.findViewTreeLifecycleOwner())` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogSiblingOverlay.kt:396 | 前置条件/失败分支 | `val viewModelOwner = checkNotNull(host.ownerView.findViewTreeViewModelStoreOwner())` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogSiblingOverlay.kt:397 | 前置条件/失败分支 | `val savedStateOwner = checkNotNull(host.ownerView.findViewTreeSavedStateRegistryOwner())` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogSiblingOverlay.kt:478 | 资源生命周期 | `onDispose { cleanup() }` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogWindow.kt:35 | 协程所有权 | `val scope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogWindow.kt:82 | 资源生命周期 | `DisposableEffect(lease) {` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogWindow.kt:83 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogWindow.kt:101 | 资源生命周期 | `DisposableEffect(window, panel.closing, panel.canReopen) {` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogWindow.kt:103 | 资源生命周期 | `onDispose { }` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogWindow.kt:112 | 资源生命周期 | `onDispose { if (added != 0 && !panel.closing) window.clearFlags(added) }` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogWindow.kt:115 | 资源生命周期 | `DisposableEffect(window, fillDisplayBounds) {` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassDialogWindow.kt:147 | 资源生命周期 | `onDispose { }` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassOpticsAndBackdrop.kt:182 | 范围前提 | `fun reveal(value: Float): Float = if (value.isFinite()) value.coerceIn(0f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassOpticsAndBackdrop.kt:266 | 范围前提 | `val opacity = strength().coerceIn(0f, 1f) * shadowGain` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassOpticsAndBackdrop.kt:349 | 范围前提 | `val p = if (compactProgress.isFinite()) compactProgress.coerceIn(0f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassOpticsAndBackdrop.kt:350 | 范围前提 | `val phase = ((p - .02f) / .26f).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassOpticsAndBackdrop.kt:408 | 前置条件/失败分支 | `checkNotNull(softened).asAndroidRenderEffect(), checkNotNull(clear).asAndroidRenderEffect(),` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassOpticsAndBackdrop.kt:650 | 范围前提 | `val radius = (size.minDimension * .95f).coerceIn(36.dp.toPx(), 144.dp.toPx())` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassOpticsAndBackdrop.kt:654 | 范围前提 | `val light = (reflectionGain * contact.value.coerceIn(0f, 1f) * (parameters?.glowIntensity ?: 1f)).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassOpticsAndBackdrop.kt:656 | 范围前提 | `val cx = point.x.coerceIn(0f, size.width)` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassOpticsAndBackdrop.kt:657 | 范围前提 | `val cy = point.y.coerceIn(0f, size.height)` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassOpticsAndBackdrop.kt:672 | 范围前提 | `val intensity = energy.takeIf { it.isFinite() }?.coerceIn(0f, 1f) ?: return` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassOpticsAndBackdrop.kt:686 | 范围前提 | `val head = ((.04f + .89f * phase.coerceIn(0f, 1f)) % 1f) * length` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassOpticsAndBackdrop.kt:701 | 索引前提 | `val colour = colours[i]` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassOpticsAndBackdrop.kt:736 | 范围前提 | `val source = sourceOpticalProgress?.takeIf { it.isFinite() }?.coerceIn(0f, 1f) ?: 0f` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassOpticsAndBackdrop.kt:785 | 索引前提 | `* Back-to-front DAG: body -> completed carrier -> nested selection. Apply [content]'s capture` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassOpticsAndBackdrop.kt:799 | 资源生命周期 | `DisposableEffect(source) {` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassOpticsAndBackdrop.kt:800 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassOpticsAndBackdrop.kt:914 | 非空断言 | `if (!colorsChanged && lineBrush != null && lineEndBucket == bucket) return lineBrush!!` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassOpticsAndBackdrop.kt:919 | 非空断言 | `} else lineColors!!` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassOpticsAndBackdrop.kt:928 | 范围前提 | `val progress = if (fraction.isFinite()) fraction.coerceIn(0f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassPanelMotion.kt:38 | 范围前提 | `?.takeIf { it.isFinite() }?.coerceIn(0f, 1f) ?: visualProgress` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassPanelMotion.kt:139 | 范围前提 | `val current = paintedStart.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassPanelMotion.kt:154 | 范围前提 | `val next = 1f - previewStart * (1f - value.coerceIn(0f, 1f))` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassPanelMotion.kt:175 | 范围前提 | `previewExit = value.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassPanelMotion.kt:213 | 范围前提 | `releaseVelocity = velocity.coerceIn(-8f, 8f)` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassPanelMotion.kt:214 | 范围前提 | `progress.snapTo(visualProgress.coerceIn(0f, 1f))` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassPanelMotion.kt:441 | 资源生命周期 | `DisposableEffect(source, state) {` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassPanelMotion.kt:444 | 资源生命周期 | `onDispose { source.unregisterReferenceChildReopener(state) }` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassPanelMotion.kt:453 | 前置条件/失败分支 | `parentHandoff.progress = checkNotNull(progress)` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassPanelMotion.kt:469 | 资源生命周期 | `DisposableEffect(parentHandoff) { onDispose { state.releaseParentHandoff(parentHandoff, fromDispose = true) } }` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassPanelMotion.kt:484 | 资源生命周期 | `DisposableEffect(state) { onDispose { state.finishRetainedEntrySourceParent() } }` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassPanelMotion.kt:488 | 资源生命周期 | `DisposableEffect(state, lifecycle) {` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassPanelMotion.kt:495 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassPressFeedback.kt:59 | 范围前提 | `1f - amount.coerceIn(-1f, 1.08f) * .135f * relativeTravel` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassPressFeedback.kt:70 | 范围前提 | `val travel = amount.coerceIn(-1f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassPressFeedback.kt:73 | 范围前提 | `return velocity.coerceIn(impulse - carry, impulse)` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassPressFeedback.kt:111 | 前置条件/失败分支 | `val speed = (next - checkNotNull(contact)).getDistance() * 1000f / elapsed` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassPressFeedback.kt:259 | 范围前提 | `val strength = maxOf(amount.value, focus.value).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassPressFeedback.kt:273 | 范围前提 | `val touch = contact?.let { Offset(it.x.coerceIn(0f, size.width), it.y.coerceIn(0f, size.height)) } ?: center` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassPressFeedback.kt:287 | 范围前提 | `.coerceIn(0f, minOf(p.maxVelocityStretch, shapeLimit)) * amount.value.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassPressFeedback.kt:293 | 范围前提 | `val reflectionRadius = (size.minDimension * .95f).coerceIn(36.dp.toPx(), 144.dp.toPx())` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassPressFeedback.kt:300 | 范围前提 | `val glowAlpha = (strength * .18f * (parameters?.glowIntensity ?: 1f)).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassPressFeedback.kt:314 | 范围前提 | `val glowAlpha = (strength * reflectionGain * (parameters?.glowIntensity ?: 1f)).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassSwitch.kt:79 | 范围前提 | `val tint = position.value.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassSwitch.kt:95 | 范围前提 | `val diameter = (16f + 8f * p.coerceIn(0f, 1f)).dp.toPx()` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassSwitch.kt:97 | 范围前提 | `val lift = contact.value.coerceIn(0f, 1.1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassSwitch.kt:137 | 范围前提 | `springBounce = parameters.springBounce.coerceIn(.18f, .30f),` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassSwitch.kt:164 | 范围前提 | `val progress = position.value.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/GlassSwitch.kt:249 | 范围前提 | `val glow = (.14f * p.glowIntensity * lift * p.opacity).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/HomeFlowBackground.kt:58 | 范围前提 | `floatArrayOf(linear(source.red.coerceIn(0f, 1f)), linear(source.green.coerceIn(0f, 1f)),` |
| app/src/main/java/com/songguomusic/app/ui/components/HomeFlowBackground.kt:59 | 范围前提 | `linear(source.blue.coerceIn(0f, 1f)))` |
| app/src/main/java/com/songguomusic/app/ui/components/HomeFlowBackground.kt:113 | 主线程/线程切换 | `val prepared = if (artworkUri == null) null else withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/ui/components/HomeFlowBackground.kt:116 | 资源生命周期 | `try { homeFlowColorsFromBitmap(bitmap) } finally { bitmap.recycle() }` |
| app/src/main/java/com/songguomusic/app/ui/components/HomeFlowBackground.kt:136 | 索引前提 | `scene.colors = homeFlowReadableColors(List(3) { lerp(from[it], target[it], value) })` |
| app/src/main/java/com/songguomusic/app/ui/components/HomeFlowBackground.kt:145 | 范围前提 | `val seconds = ((now - previous) / 1_000_000_000f).coerceIn(0f, .1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/HomeFlowBackground.kt:241 | 非空断言 | `translate(c1x, c1y) { drawCircle(cachedBrush1!!, radius, Offset.Zero) }` |
| app/src/main/java/com/songguomusic/app/ui/components/HomeFlowBackground.kt:244 | 非空断言 | `translate(c2x, c2y) { drawCircle(cachedBrush2!!, radius, Offset.Zero) }` |
| app/src/main/java/com/songguomusic/app/ui/components/LiquidGlassDropdownMenu.kt:228 | 协程所有权 | `val pageHandoffScope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/components/LiquidGlassDropdownMenu.kt:242 | 资源生命周期 | `DisposableEffect(Unit) { onDispose { currentInputOwnership(false) } }` |
| app/src/main/java/com/songguomusic/app/ui/components/LiquidGlassDropdownMenu.kt:312 | 协程所有权 | `val backScope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/components/LiquidGlassDropdownMenu.kt:424 | 资源生命周期 | `DisposableEffect(source, liveMenuKey, menuVisual) {` |
| app/src/main/java/com/songguomusic/app/ui/components/LiquidGlassDropdownMenu.kt:426 | 资源生命周期 | `onDispose { source.unregisterReturnTarget(liveMenuToken) }` |
| app/src/main/java/com/songguomusic/app/ui/components/LiquidGlassDropdownMenu.kt:603 | 资源生命周期 | `androidx.compose.runtime.DisposableEffect(Unit) { onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/components/LiquidGlassDropdownMenu.kt:609 | 资源生命周期 | `androidx.compose.runtime.DisposableEffect(completion, lifecycle) {` |
| app/src/main/java/com/songguomusic/app/ui/components/LiquidGlassDropdownMenu.kt:614 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/components/LiquidGlassDropdownMenu.kt:669 | 资源生命周期 | `DisposableEffect(movingGlyph, fluid, stableEmbeddedGlyphReturn) {` |
| app/src/main/java/com/songguomusic/app/ui/components/LiquidGlassDropdownMenu.kt:686 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/components/LiquidGlassDropdownMenu.kt:855 | 资源生命周期 | `DisposableEffect(inline, inlineSlot, showMenu) {` |
| app/src/main/java/com/songguomusic/app/ui/components/LiquidGlassDropdownMenu.kt:857 | 资源生命周期 | `onDispose { inlineRegistry.remove(inlineToken) }` |
| app/src/main/java/com/songguomusic/app/ui/components/LiquidGlassDropdownMenu.kt:912 | 资源生命周期 | `DisposableEffect(view) {` |
| app/src/main/java/com/songguomusic/app/ui/components/LiquidGlassDropdownMenu.kt:929 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/components/LiquidGlassMaterial.kt:82 | 资源生命周期 | `DisposableEffect(registry, bodyKey, source) {` |
| app/src/main/java/com/songguomusic/app/ui/components/LiquidGlassMaterial.kt:89 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/components/LiquidGlassMaterial.kt:313 | 资源生命周期 | `DisposableEffect(source, producerView, view, mode, externalDrawSignal) {` |
| app/src/main/java/com/songguomusic/app/ui/components/LiquidGlassMaterial.kt:349 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/components/LiquidGlassPlaylistPicker.kt:127 | 范围前提 | `1f + (progress - 1f).coerceIn(0f, .024f)` |
| app/src/main/java/com/songguomusic/app/ui/components/LiquidGlassPlaylistPicker.kt:394 | 资源生命周期 | `DisposableEffect(panelMotion) {` |
| app/src/main/java/com/songguomusic/app/ui/components/LiquidGlassPlaylistPicker.kt:396 | 资源生命周期 | `onDispose { unregister?.invoke() }` |
| app/src/main/java/com/songguomusic/app/ui/components/LiquidGlassPlaylistPicker.kt:425 | 资源生命周期 | `DisposableEffect(panelMotion, embeddedReturnVisual) {` |
| app/src/main/java/com/songguomusic/app/ui/components/LiquidGlassPlaylistPicker.kt:428 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/components/LiquidGlassPlaylistPicker.kt:491 | 资源生命周期 | `DisposableEffect(panelMotion, effectiveInputHandoff) {` |
| app/src/main/java/com/songguomusic/app/ui/components/LiquidGlassPlaylistPicker.kt:496 | 资源生命周期 | `onDispose { effectiveInputHandoff?.unbind(panelMotion) }` |
| app/src/main/java/com/songguomusic/app/ui/components/LiquidGlassPlaylistPicker.kt:498 | 资源生命周期 | `DisposableEffect(panelMotion) { onDispose { activeTransfer?.complete() } }` |
| app/src/main/java/com/songguomusic/app/ui/components/LiquidGlassPlaylistPicker.kt:646 | 范围前提 | `({ panelMotion.visualProgress.coerceIn(0f, 1f) }) else null,` |
| app/src/main/java/com/songguomusic/app/ui/components/LiquidGlassPlaylistPicker.kt:780 | 资源生命周期 | `DisposableEffect(siblingHost, paintOnly) {` |
| app/src/main/java/com/songguomusic/app/ui/components/LiquidGlassPlaylistPicker.kt:781 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/components/MiniPlayer.kt:275 | 资源生命周期 | `DisposableEffect(queueTrack, queueBarVisual) {` |
| app/src/main/java/com/songguomusic/app/ui/components/MiniPlayer.kt:276 | 资源生命周期 | `onDispose { queueTrack?.clearSource(queueBarVisual) }` |
| app/src/main/java/com/songguomusic/app/ui/components/MiniPlayer.kt:329 | 协程所有权 | `val swipeScope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/components/MiniPlayer.kt:336 | 资源生命周期 | `DisposableEffect(swipeMotion) { onDispose { swipeMotion.cancel() } }` |
| app/src/main/java/com/songguomusic/app/ui/components/MiniPlayer.kt:464 | 范围前提 | `val boundedX = rawHorizontalDistancePx.coerceIn(-swipeThresholdPx * 2f, swipeThresholdPx * 2f)` |
| app/src/main/java/com/songguomusic/app/ui/components/MiniPlayer.kt:465 | 范围前提 | `val boundedY = rawVerticalDistancePx.coerceIn(-upwardSwipeThresholdPx * 2f, upwardSwipeThresholdPx * 2f)` |
| app/src/main/java/com/songguomusic/app/ui/components/MiniPlayer.kt:469 | 范围前提 | `.coerceIn(-swipeThresholdPx * 16f, swipeThresholdPx * 16f)` |
| app/src/main/java/com/songguomusic/app/ui/components/MiniPlayer.kt:530 | 范围前提 | `val boundedX = rawHorizontalDistancePx.coerceIn(-swipeThresholdPx * 2f, swipeThresholdPx * 2f)` |
| app/src/main/java/com/songguomusic/app/ui/components/MiniPlayer.kt:531 | 范围前提 | `val boundedY = rawVerticalDistancePx.coerceIn(-upwardSwipeThresholdPx * 2f, upwardSwipeThresholdPx * 2f)` |
| app/src/main/java/com/songguomusic/app/ui/components/MiniPlayer.kt:533 | 范围前提 | `(horizontalOriginPx + boundedX).coerceIn(-swipeThresholdPx * 2f, swipeThresholdPx * 2f)` |
| app/src/main/java/com/songguomusic/app/ui/components/MiniPlayer.kt:577 | 索引前提 | `this[PlayerCoverSharpHiddenKey] = sharpArtworkHidden` |
| app/src/main/java/com/songguomusic/app/ui/components/MiniPlayer.kt:578 | 索引前提 | `this[PlayerCoverCornerRadiiKey] = compactRadii` |
| app/src/main/java/com/songguomusic/app/ui/components/MiniPlayer.kt:579 | 索引前提 | `artworkBounds?.let { this[PlayerCoverBoundsKey] = it }` |
| app/src/main/java/com/songguomusic/app/ui/components/MiniPlayer.kt:580 | 索引前提 | `song?.albumArtUri?.let { this[PlayerCoverUriKey] = it.toString() }` |
| app/src/main/java/com/songguomusic/app/ui/components/NeteaseCommentsSheet.kt:152 | 索引前提 | `* 评论卡片使用独立的 [ExoPlayer] 播放语音评论，不会替换或改写主播放器队列。评论请求、` |
| app/src/main/java/com/songguomusic/app/ui/components/NeteaseCommentsSheet.kt:189 | 协程所有权 | `val sheetScope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/components/NeteaseCommentsSheet.kt:266 | 资源生命周期 | `DisposableEffect(voicePlayer) {` |
| app/src/main/java/com/songguomusic/app/ui/components/NeteaseCommentsSheet.kt:268 | 资源生命周期 | `onDispose { }` |
| app/src/main/java/com/songguomusic/app/ui/components/NeteaseCommentsSheet.kt:272 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/components/NeteaseCommentsSheet.kt:274 | 资源生命周期 | `voicePlayer.release()` |
| app/src/main/java/com/songguomusic/app/ui/components/NeteaseCommentsSheet.kt:278 | 资源生命周期 | `DisposableEffect(deferredVoicePlayer) {` |
| app/src/main/java/com/songguomusic/app/ui/components/NeteaseCommentsSheet.kt:279 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/components/NeteaseCommentsSheet.kt:282 | 资源生命周期 | `player.release()` |
| app/src/main/java/com/songguomusic/app/ui/components/NeteaseCommentsSheet.kt:317 | 索引前提 | `if (liveFeed != null) shownFeeds[sort] = liveFeed` |
| app/src/main/java/com/songguomusic/app/ui/components/NeteaseCommentsSheet.kt:397 | 前置条件/失败分支 | `val player = checkNotNull(currentVoicePlayer(create = true))` |
| app/src/main/java/com/songguomusic/app/ui/components/NeteaseCommentsSheet.kt:422 | 资源生命周期 | `DisposableEffect(childHost) {` |
| app/src/main/java/com/songguomusic/app/ui/components/NeteaseCommentsSheet.kt:423 | 资源生命周期 | `onDispose { if (repliesOverlayHost === childHost) repliesOverlayHost = null }` |
| app/src/main/java/com/songguomusic/app/ui/components/NeteaseCommentsSheet.kt:494 | 索引前提 | `key = { page -> availableSorts[page].name },` |
| app/src/main/java/com/songguomusic/app/ui/components/NeteaseCommentsSheet.kt:496 | 索引前提 | `val pageSort = availableSorts[page]` |
| app/src/main/java/com/songguomusic/app/ui/components/NeteaseCommentsSheet.kt:499 | 索引前提 | `val feed = commentSortFeedForPage(pageSort, sort, liveFeed, shownFeeds[pageSort])` |
| app/src/main/java/com/songguomusic/app/ui/components/NeteaseCommentsSheet.kt:641 | 资源生命周期 | `DisposableEffect(view, windowOverride) {` |
| app/src/main/java/com/songguomusic/app/ui/components/NeteaseCommentsSheet.kt:645 | 资源生命周期 | `onDispose { }` |
| app/src/main/java/com/songguomusic/app/ui/components/NeteaseCommentsSheet.kt:693 | 资源生命周期 | `onDispose { dispatcher.unregisterOnBackInvokedCallback(callback) }` |
| app/src/main/java/com/songguomusic/app/ui/components/NeteaseCommentsSheet.kt:706 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/components/NeteaseCommentsSheet.kt:828 | 范围前提 | `emphasis = (1f - kotlin.math.abs(index - progress)).coerceIn(0f, 1f),` |
| app/src/main/java/com/songguomusic/app/ui/components/NeteaseCommentsSheet.kt:1001 | 范围前提 | `(width.toFloat() / height.toFloat()).coerceIn(0.18f, 5.50f)` |
| app/src/main/java/com/songguomusic/app/ui/components/NeteaseCommentsSheet.kt:1056 | 范围前提 | `decodedAspectRatio = (size.width / size.height).coerceIn(0.18f, 5.50f)` |
| app/src/main/java/com/songguomusic/app/ui/components/NeteaseCommentsSheet.kt:2050 | 范围前提 | `{ reveal().coerceIn(0f, 1f) }` |
| app/src/main/java/com/songguomusic/app/ui/components/NeteaseCommentsSheet.kt:2125 | 范围前提 | `((durationMs + 999L) / 1_000L).coerceIn(1L, 60L)` |
| app/src/main/java/com/songguomusic/app/ui/components/OnboardingGuide.kt:114 | 索引前提 | `val prev = anchors[key]` |
| app/src/main/java/com/songguomusic/app/ui/components/OnboardingGuide.kt:123 | 索引前提 | `anchors[key] = Entry(token, rectOnScreen)` |
| app/src/main/java/com/songguomusic/app/ui/components/OnboardingGuide.kt:130 | 索引前提 | `val prev = anchors[key]` |
| app/src/main/java/com/songguomusic/app/ui/components/OnboardingGuide.kt:139 | 索引前提 | `fun get(key: String): Rect? = anchors[key]?.rectOnScreen` |
| app/src/main/java/com/songguomusic/app/ui/components/OnboardingGuide.kt:148 | 资源生命周期 | `DisposableEffect(registry, key, token) {` |
| app/src/main/java/com/songguomusic/app/ui/components/OnboardingGuide.kt:149 | 资源生命周期 | `onDispose { registry.clear(key, token) }` |
| app/src/main/java/com/songguomusic/app/ui/components/OnboardingGuide.kt:569 | 范围前提 | `val safeIndex = stepIndex.coerceIn(0, displayScene.steps.lastIndex)` |
| app/src/main/java/com/songguomusic/app/ui/components/OnboardingGuide.kt:570 | 索引前提 | `val step = displayScene.steps[safeIndex]` |
| app/src/main/java/com/songguomusic/app/ui/components/OnboardingGuide.kt:583 | 资源生命周期 | `DisposableEffect(anchors, displayScene) {` |
| app/src/main/java/com/songguomusic/app/ui/components/OnboardingGuide.kt:585 | 资源生命周期 | `onDispose { anchors.listening = false }` |
| app/src/main/java/com/songguomusic/app/ui/components/OnboardingGuide.kt:636 | 范围前提 | `val cx = liveRect.center.x.coerceIn(diameter / 2f + 4f, screenW - diameter / 2f - 4f)` |
| app/src/main/java/com/songguomusic/app/ui/components/OnboardingGuide.kt:637 | 范围前提 | `val cy = liveRect.center.y.coerceIn(diameter / 2f + 4f, screenH - diameter / 2f - 4f)` |
| app/src/main/java/com/songguomusic/app/ui/components/OnboardingGuide.kt:641 | 范围前提 | `(liveRect.left - padPx).coerceIn(6f, screenW - 24f),` |
| app/src/main/java/com/songguomusic/app/ui/components/OnboardingGuide.kt:642 | 范围前提 | `(liveRect.top - padPx).coerceIn(6f, screenH - 24f),` |
| app/src/main/java/com/songguomusic/app/ui/components/OnboardingGuide.kt:643 | 范围前提 | `(liveRect.right + padPx).coerceIn(24f, screenW - 6f),` |
| app/src/main/java/com/songguomusic/app/ui/components/OnboardingGuide.kt:644 | 范围前提 | `(liveRect.bottom + padPx).coerceIn(24f, screenH - 6f),` |
| app/src/main/java/com/songguomusic/app/ui/components/OnboardingGuide.kt:724 | 范围前提 | `.coerceIn(horizontalMarginPx + with(density) { 36.dp.toPx() }, screenW - horizontalMarginPx - with(density) { 36.dp.toPx() })` |
| app/src/main/java/com/songguomusic/app/ui/components/OnboardingGuide.kt:728 | 范围前提 | `liquidGlassSurfaceColors(glassColor).map { it.copy(alpha = (it.alpha - 0.10f).coerceIn(0.76f, 0.86f)) }` |
| app/src/main/java/com/songguomusic/app/ui/components/OnboardingGuide.kt:816 | 范围前提 | `.coerceIn(26.dp.toPx(), size.width - 26.dp.toPx())` |
| app/src/main/java/com/songguomusic/app/ui/components/OnboardingGuide.kt:995 | 范围前提 | `.coerceIn(26.dp.toPx(), size.width - 26.dp.toPx())` |
| app/src/main/java/com/songguomusic/app/ui/components/PlaybackQualitySelector.kt:168 | 索引前提 | `* [qualityCap] records the last resolved lower tier for this song. It is descriptive rather than` |
| app/src/main/java/com/songguomusic/app/ui/components/PlaybackQualitySelector.kt:211 | 范围前提 | `.coerceIn(QualityMenuMinimumWidth, QualityMenuMaximumWidth)` |
| app/src/main/java/com/songguomusic/app/ui/components/PlaybackQualitySelector.kt:341 | 范围前提 | `val safeSelectedIndex = selectedIndex.coerceIn(0, optionCount - 1)` |
| app/src/main/java/com/songguomusic/app/ui/components/PlaybackQualitySelector.kt:343 | 范围前提 | `return (safeSelectedIndex - (visibleRows - 1)).coerceIn(0, maximumFirstIndex)` |
| app/src/main/java/com/songguomusic/app/ui/components/PlaybackQualitySelector.kt:488 | 范围前提 | `val minimumX = horizontalMargin.coerceIn(0, horizontalRoom)` |
| app/src/main/java/com/songguomusic/app/ui/components/PlaybackQualitySelector.kt:490 | 范围前提 | `val x = anchorLeft.coerceIn(minimumX, maximumX)` |
| app/src/main/java/com/songguomusic/app/ui/components/PlaybackQualitySelector.kt:502 | 范围前提 | `y = targetY.coerceIn(minimumY, maximumY),` |
| app/src/main/java/com/songguomusic/app/ui/components/PlayerArtworkPrefetch.kt:58 | 范围前提 | `for (distance in 0 until count.coerceIn(0, MAX_NEIGHBOR_PREFETCH_COUNT)) {` |
| app/src/main/java/com/songguomusic/app/ui/components/PlayerArtworkPrefetch.kt:81 | 范围前提 | `LocalConfiguration.current.screenWidthDp.dp.toPx().roundToInt().coerceIn(300, 1440)` |
| app/src/main/java/com/songguomusic/app/ui/components/PlaylistCreationForm.kt:47 | 资源生命周期 | `DisposableEffect(id) { onDispose { if (!currentState.busy) viewModel.forget(id) } }` |
| app/src/main/java/com/songguomusic/app/ui/components/QueueDragVisuals.kt:68 | 范围前提 | `.graphicsLayer { alpha = lift().coerceIn(0f, 1f) }` |
| app/src/main/java/com/songguomusic/app/ui/components/QueuePlaybackVisuals.kt:46 | 前置条件/失败分支 | `require(bar in 0 until QueueEqualizerBarCount)` |
| app/src/main/java/com/songguomusic/app/ui/components/QueuePlaybackVisuals.kt:50 | 范围前提 | `0.17f * sin(angle * 2f + bar * 0.85f)).coerceIn(0.12f, 0.96f)` |
| app/src/main/java/com/songguomusic/app/ui/components/QueuePlaybackVisuals.kt:70 | 范围前提 | `val seconds = ((now - previous) / 1_000_000_000f).coerceIn(0f, .1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/QueuePlaybackVisuals.kt:104 | 范围前提 | `Canvas(Modifier.matchParentSize().graphicsLayer { alpha = highlightAlpha().coerceIn(0f, 1f) }) {` |
| app/src/main/java/com/songguomusic/app/ui/components/QueueSheet.kt:77 | 索引前提 | `val occurrence = occurrences[stableKey] ?: 0` |
| app/src/main/java/com/songguomusic/app/ui/components/QueueSheet.kt:78 | 索引前提 | `occurrences[stableKey] = occurrence + 1` |
| app/src/main/java/com/songguomusic/app/ui/components/QueueSheet.kt:265 | 范围前提 | `alpha = foregroundAlpha().coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/QueueSheet.kt:357 | 资源生命周期 | `DisposableEffect(sharedTrack, sharedTargetToken) {` |
| app/src/main/java/com/songguomusic/app/ui/components/QueueSheet.kt:358 | 资源生命周期 | `onDispose { sharedTrack?.clearTarget(sharedTargetToken) }` |
| app/src/main/java/com/songguomusic/app/ui/components/QueueTrackMorph.kt:33 | 范围前提 | `val p = progress.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/QueueTrackMorph.kt:92 | 范围前提 | `fun progress(): Float = readProgress().let { if (it.isFinite()) it.coerceIn(0f, 1f) else 0f }` |
| app/src/main/java/com/songguomusic/app/ui/components/QueueTrackMorph.kt:111 | 索引前提 | `sourcePartCoordinates[part] = owner to coordinates; refreshSource()` |
| app/src/main/java/com/songguomusic/app/ui/components/QueueTrackMorph.kt:143 | 索引前提 | `targetPartCoordinates[part] = coordinates` |
| app/src/main/java/com/songguomusic/app/ui/components/QueueTrackMorph.kt:174 | 索引前提 | `QueueTrackPart.entries.all { sourceParts[it]?.validTrackBounds() == true && targetParts[it]?.validTrackBounds() == true }` |
| app/src/main/java/com/songguomusic/app/ui/components/QueueTrackMorph.kt:191 | 索引前提 | `sourceParts[part]?.takeIf { it.validTrackBounds() }?.let { crop ->` |
| app/src/main/java/com/songguomusic/app/ui/components/QueueTrackMorph.kt:222 | 索引前提 | `val srcCrop = sourceParts[part] ?: continue` |
| app/src/main/java/com/songguomusic/app/ui/components/QueueTrackMorph.kt:223 | 索引前提 | `val tgtCrop = targetParts[part] ?: continue` |
| app/src/main/java/com/songguomusic/app/ui/components/ReferenceCardContentOptics.kt:50 | 范围前提 | `val progress = p.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/ReferenceCardContentOptics.kt:55 | 范围前提 | `val boundedRadius = radius.coerceIn(0f, liveSize.minDimension / 2f)` |
| app/src/main/java/com/songguomusic/app/ui/components/ReorderableCardColumn.kt:91 | 范围前提 | `(index + 1f - movingIndex).coerceIn(0f, 1f) * extent` |
| app/src/main/java/com/songguomusic/app/ui/components/ReorderableCardColumn.kt:97 | 范围前提 | `val slot = movingIndex.roundToInt().coerceIn(0, slots.size)` |
| app/src/main/java/com/songguomusic/app/ui/components/ReorderableCardColumn.kt:116 | 范围前提 | `val ordered = keys.toMutableList().apply { add(preview.index.coerceIn(0, size), preview.key) }` |
| app/src/main/java/com/songguomusic/app/ui/components/ReorderableCardColumn.kt:175 | 索引前提 | `val ready = keys.all { (measuredHeights[it] ?: 0) > 0 }` |
| app/src/main/java/com/songguomusic/app/ui/components/ReorderableCardColumn.kt:182 | 范围前提 | `dropPreview != null -> dropPreview.index.coerceIn(0, keys.size)` |
| app/src/main/java/com/songguomusic/app/ui/components/ReorderableCardColumn.kt:201 | 范围前提 | `else movingExtent.value.coerceIn(0f, fullPreviewExtent)` |
| app/src/main/java/com/songguomusic/app/ui/components/ReorderableCardColumn.kt:203 | 范围前提 | `.coerceIn(0f, (keys.size - if (installedPreview == null) 0 else 1).toFloat()) else previewIndex.toFloat()` |
| app/src/main/java/com/songguomusic/app/ui/components/ReorderableCardColumn.kt:214 | 范围前提 | `return top.coerceIn(0f, maxTop)` |
| app/src/main/java/com/songguomusic/app/ui/components/ReorderableCardColumn.kt:301 | 资源生命周期 | `DisposableEffect(Unit) {` |
| app/src/main/java/com/songguomusic/app/ui/components/ReorderableCardColumn.kt:302 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/components/ReorderableCardColumn.kt:320 | 范围前提 | `((gap.share - .5f) * 2f).coerceIn(0f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/components/ReorderableCardColumn.kt:352 | 索引前提 | `val maxTop = (baseSlots.values.maxOfOrNull { it.top + it.height } ?: 0f) - (heights[id] ?: 0)` |
| app/src/main/java/com/songguomusic/app/ui/components/ReorderableCardColumn.kt:361 | 索引前提 | `releaseMotion.begin(top - latestScroll, (heights[id] ?: 0).toFloat(), SystemClock.uptimeMillis())` |
| app/src/main/java/com/songguomusic/app/ui/components/ReorderableCardColumn.kt:452 | 索引前提 | `targetTop = previewSlots[id]?.top ?: baseSlots.getValue(id).top,` |
| app/src/main/java/com/songguomusic/app/ui/components/ReorderableCardColumn.kt:475 | 索引前提 | `.onSizeChanged { heights[id] = it.height }` |
| app/src/main/java/com/songguomusic/app/ui/components/ReorderableCardColumn.kt:500 | 范围前提 | `clipRect(bottom = previewClipHeight().coerceIn(0f, size.height)) { this@drawWithContent.drawContent() }` |
| app/src/main/java/com/songguomusic/app/ui/components/ReorderableCardColumn.kt:554 | 非空断言 | `position.snapTo(releaseTop!!)` |
| app/src/main/java/com/songguomusic/app/ui/components/ReorderableLazyColumn.kt:138 | 范围前提 | `.coerceIn(0f, (drag.keys.size - 1).coerceAtLeast(0) * step)` |
| app/src/main/java/com/songguomusic/app/ui/components/ReorderableLazyColumn.kt:199 | 范围前提 | `val seconds = ((frame - previousFrame) / 1_000_000_000f).coerceIn(0f, 0.04f)` |
| app/src/main/java/com/songguomusic/app/ui/components/ReorderableLazyColumn.kt:229 | 非空断言 | `if (freshRelease) releasePosition.snapTo(drag.releaseY!!)` |
| app/src/main/java/com/songguomusic/app/ui/components/ReorderableLazyColumn.kt:258 | 索引前提 | `val slot = index?.let { actual -> state.layoutInfo.visibleItemsInfo.firstOrNull { it.key == latestKeys[actual] } }` |
| app/src/main/java/com/songguomusic/app/ui/components/ReorderableLazyColumn.kt:361 | 索引前提 | `itemsIndexed(shownItems, key = { index, _ -> shownKeys[index] }) { index, item ->` |
| app/src/main/java/com/songguomusic/app/ui/components/ReorderableLazyColumn.kt:362 | 索引前提 | `val held = showLift && session?.let { shownKeys[index] == it.keys[it.from] } == true` |
| app/src/main/java/com/songguomusic/app/ui/components/ReorderableLazyColumn.kt:393 | 范围前提 | `lift * (liftedRowShadowElevation.value / 6f).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/ReorderableLazyColumn.kt:396 | 范围前提 | `if (motion.spatialMotionEnabled) lift.coerceIn(0f, 1f) else 1f` |
| app/src/main/java/com/songguomusic/app/ui/components/RootAccountCardMotion.kt:52 | 范围前提 | `.coerceIn(0f, .95f)` |
| app/src/main/java/com/songguomusic/app/ui/components/RootAccountCardMotion.kt:74 | 范围前提 | `val ink = travel.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/RootAccountCardMotion.kt:88 | 范围前提 | `sunk.x.coerceIn(inner.left, inner.right), sunk.y.coerceIn(inner.top, inner.bottom),` |
| app/src/main/java/com/songguomusic/app/ui/components/RootAccountCardMotion.kt:106 | 范围前提 | `val amount = travel.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/RootAccountCardMotion.kt:135 | 前置条件/失败分支 | `val next = checkNotNull(finish.accountFusion)` |
| app/src/main/java/com/songguomusic/app/ui/components/RootAccountCardMotion.kt:152 | 范围前提 | `val rounding = corner.coerceIn(0f, bounds.size.minDimension / 2f)` |
| app/src/main/java/com/songguomusic/app/ui/components/RootAccountCardMotion.kt:207 | 范围前提 | `val radius = pose.cornerRadiusPx.coerceIn(0f, bounds.size.minDimension / 2f)` |
| app/src/main/java/com/songguomusic/app/ui/components/RootAccountSettingsCardHost.kt:91 | 资源生命周期 | `DisposableEffect(token) { onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/components/RootAccountSettingsCardHost.kt:211 | 资源生命周期 | `DisposableEffect(state) { onDispose { backLease.dispose(); state.panel.parentBackGestureActive = false } }` |
| app/src/main/java/com/songguomusic/app/ui/components/RootAccountSettingsCardHost.kt:403 | 资源生命周期 | `DisposableEffect(fullSource, state) {` |
| app/src/main/java/com/songguomusic/app/ui/components/RootAccountSettingsCardHost.kt:420 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/components/RootAccountSettingsCardHost.kt:448 | 范围前提 | `(sampledBlur.coerceIn(0f, 1f) * contentBlur.lastIndex).roundToInt()` |
| app/src/main/java/com/songguomusic/app/ui/components/RootAccountSettingsCardHost.kt:450 | 索引前提 | `val effect = contentBlur[blur]` |
| app/src/main/java/com/songguomusic/app/ui/components/RootAccountSettingsCardHost.kt:538 | 范围前提 | `pose?.accountGlyphAlpha?.coerceIn(0f, 1f) ?: (1f - referenceCardSmoothPhase(progress, .035f, .26f))` |
| app/src/main/java/com/songguomusic/app/ui/components/RootAccountSettingsState.kt:36 | 协程所有权 | `val scope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/components/RootAccountSettingsState.kt:41 | 资源生命周期 | `androidx.compose.runtime.DisposableEffect(state, lifecycle) {` |
| app/src/main/java/com/songguomusic/app/ui/components/RootAccountSettingsState.kt:48 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/components/RootAccountSettingsState.kt:124 | 索引前提 | `fun getTarget(kind: RootCardTarget): Rect? = targets[kind]` |
| app/src/main/java/com/songguomusic/app/ui/components/RootAccountSettingsState.kt:127 | 范围前提 | `val account = (pendingMix ?: accountMix.value).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/RootAccountSettingsState.kt:149 | 索引前提 | `anchor?.takeIf { it.bounds.validCarrierBounds() && it.radius.isFinite() }?.let { anchors[kind] = it }` |
| app/src/main/java/com/songguomusic/app/ui/components/RootAccountSettingsState.kt:157 | 索引前提 | `val source = anchors[kind]` |
| app/src/main/java/com/songguomusic/app/ui/components/RootAccountSettingsState.kt:158 | 索引前提 | `val initialBounds = source?.bounds ?: targets[kind]` |
| app/src/main/java/com/songguomusic/app/ui/components/RootAccountSettingsState.kt:171 | 索引前提 | `sourceAnchor = anchors[kind]` |
| app/src/main/java/com/songguomusic/app/ui/components/RootAccountSettingsState.kt:241 | 范围前提 | `val p = fraction.takeIf { it.isFinite() }?.coerceIn(0f, 1f) ?: 0f` |
| app/src/main/java/com/songguomusic/app/ui/components/RootAccountSettingsState.kt:280 | 索引前提 | `val anchor = target?.let { anchors[it] }` |
| app/src/main/java/com/songguomusic/app/ui/components/RootAccountSettingsState.kt:339 | 索引前提 | `val targetBounds = targets[kind] ?: run { stopJob(); return }` |
| app/src/main/java/com/songguomusic/app/ui/components/SettingsCardPlacement.kt:39 | 范围前提 | `val center = centerYFraction?.takeIf { it.isFinite() }?.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/SettingsCardPlacement.kt:50 | 范围前提 | `.roundToInt().coerceIn(safeBounds.top,` |
| app/src/main/java/com/songguomusic/app/ui/components/SettingsCardPlacement.kt:83 | 范围前提 | `val fraction = centerYFraction?.takeIf { it.isFinite() }?.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/SettingsCardPlacement.kt:94 | 范围前提 | `.coerceIn(1, safeBounds.height)` |
| app/src/main/java/com/songguomusic/app/ui/components/SettingsCardPlacement.kt:114 | 范围前提 | `return anchorBottom.coerceIn(defaultBottom, systemBottom)` |
| app/src/main/java/com/songguomusic/app/ui/components/SettingsCardPlacement.kt:148 | 范围前提 | `val safeLeft = (safeInsets.getLeft(this, layoutDirection) + horizontal).coerceIn(0, width - 1)` |
| app/src/main/java/com/songguomusic/app/ui/components/SettingsCardPlacement.kt:150 | 范围前提 | `.coerceIn(safeLeft + 1, width)` |
| app/src/main/java/com/songguomusic/app/ui/components/SettingsCardPlacement.kt:151 | 范围前提 | `val clearanceTop = if (topClearance.value.isFinite()) topClearance.roundToPx().coerceIn(0, height) else 0` |
| app/src/main/java/com/songguomusic/app/ui/components/SettingsCardPlacement.kt:152 | 范围前提 | `val safeTop = (safeInsets.getTop(this) + edge + clearanceTop).coerceIn(0, height - 1)` |
| app/src/main/java/com/songguomusic/app/ui/components/SettingsCardPlacement.kt:153 | 范围前提 | `val systemBottom = (height - safeInsets.getBottom(this)).coerceIn(safeTop + 1, height)` |
| app/src/main/java/com/songguomusic/app/ui/components/SettingsCardPlacement.kt:154 | 范围前提 | `val defaultBottom = (systemBottom - edge).coerceIn(safeTop + 1, systemBottom)` |
| app/src/main/java/com/songguomusic/app/ui/components/SettingsCardPlacement.kt:156 | 范围前提 | `val centered = centerYFraction?.takeIf { it.isFinite() }?.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/SleepTimerSheet.kt:141 | 协程所有权 | `val scope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/components/SleepTimerSheet.kt:145 | 资源生命周期 | `DisposableEffect(mode) { onDispose { mode.cancel() } }` |
| app/src/main/java/com/songguomusic/app/ui/components/SleepTimerSheet.kt:208 | 范围前提 | `val p = mode.value.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/SleepTimerSheet.kt:229 | 范围前提 | `val p = mode.value.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/SleepTimerSheet.kt:234 | 范围前提 | `onHoursChange = { if (showCustom && acceptsInput()) customHours = it.coerceIn(0, 12) },` |
| app/src/main/java/com/songguomusic/app/ui/components/SleepTimerSheet.kt:235 | 范围前提 | `onMinutesChange = { if (showCustom && acceptsInput()) customMinutes = it.coerceIn(0, 59) })` |
| app/src/main/java/com/songguomusic/app/ui/components/SleepTimerSheet.kt:311 | 资源生命周期 | `LaunchedEffect(pressed, enabled) { if (pressed && enabled) motion.press() else motion.release() }` |
| app/src/main/java/com/songguomusic/app/ui/components/SleepTimerSheet.kt:320 | 范围前提 | `thickness = { .63f + .88f * motion.pressProgress.coerceIn(0f, 1f) +` |
| app/src/main/java/com/songguomusic/app/ui/components/SleepTimerSheet.kt:330 | 范围前提 | `if (currentEnabled) currentSelect((index + if (forward == isLtr) 1 else -1).coerceIn(0, 1) == 1)` |
| app/src/main/java/com/songguomusic/app/ui/components/SleepTimerSheet.kt:424 | 范围前提 | `drawRoundRect(activeTint.copy(alpha = .13f * selection.value.coerceIn(0f, 1f)),` |
| app/src/main/java/com/songguomusic/app/ui/components/SleepTimerSheet.kt:528 | 协程所有权 | `val scope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/components/SleepTimerSheet.kt:541 | 范围前提 | `thickness = { .68f + .72f * motion.pressProgress.coerceIn(0f, 1f) },` |
| app/src/main/java/com/songguomusic/app/ui/components/SleepTimerSheet.kt:546 | 资源生命周期 | `LaunchedEffect(pressed, enabled) { if (pressed && enabled) motion.press() else motion.release() }` |
| app/src/main/java/com/songguomusic/app/ui/components/SleepTimerSheet.kt:547 | 资源生命周期 | `DisposableEffect(motion) { onDispose { motion.cancel() } }` |
| app/src/main/java/com/songguomusic/app/ui/components/SleepTimerSheet.kt:554 | 范围前提 | `drawRoundRect(activeTint.copy(alpha = .20f * motion.value.coerceIn(0f, 1f)),` |
| app/src/main/java/com/songguomusic/app/ui/components/SoftLiquidIcons.kt:134 | 范围前提 | `if (motion.animationsEnabled) weights.value[index].coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/SoftLiquidIcons.kt:134 | 索引前提 | `if (motion.animationsEnabled) weights.value[index].coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/SoftLiquidIcons.kt:150 | 范围前提 | `val targetOpacity = tint.alpha.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/SoftLiquidIcons.kt:199 | 范围前提 | `modifier = modifier.alpha(tint.alpha.coerceIn(0f, 1f)),` |
| app/src/main/java/com/songguomusic/app/ui/components/SoftLiquidIcons.kt:228 | 索引前提 | `synchronized(softLiquidBitmaps) { softLiquidBitmaps[resources]?.get(id) }?.let { return it }` |
| app/src/main/java/com/songguomusic/app/ui/components/SongUiMetricsAndPolicies.kt:89 | 范围前提 | `if (durationMs > 0L) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/components/SongUiMetricsAndPolicies.kt:170 | 索引前提 | `effects[radiusPx]?.let { return it }` |
| app/src/main/java/com/songguomusic/app/ui/components/SongUiMetricsAndPolicies.kt:172 | 索引前提 | `effects[radiusPx] = effect` |
| app/src/main/java/com/songguomusic/app/ui/components/SongUiMetricsAndPolicies.kt:269 | 前置条件/失败分支 | `require(rowHeightDp.isFinite() && rowHeightDp > 0f)` |
| app/src/main/java/com/songguomusic/app/ui/components/SongUiMetricsAndPolicies.kt:271 | 范围前提 | `val preferredRows = count.coerceIn(1, maxVisibleRows.coerceAtLeast(1))` |
| app/src/main/java/com/songguomusic/app/ui/components/SongUiMetricsAndPolicies.kt:278 | 范围前提 | `val current = if (count == 0) 0 else currentIndex.coerceIn(0, count - 1)` |
| app/src/main/java/com/songguomusic/app/ui/components/SongUiMetricsAndPolicies.kt:279 | 范围前提 | `val start = (current - 1).coerceIn(0, lastStart)` |
| app/src/main/java/com/songguomusic/app/ui/components/SongUiMetricsAndPolicies.kt:319 | 资源生命周期 | `DisposableEffect(view) {` |
| app/src/main/java/com/songguomusic/app/ui/components/SongUiMetricsAndPolicies.kt:327 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/components/SongUiMetricsAndPolicies.kt:468 | 范围前提 | `val alpha = strength.coerceIn(0f, 1f) * (opacity.takeIf { it.isFinite() }?.coerceIn(0f, 1f) ?: 0f)` |
| app/src/main/java/com/songguomusic/app/ui/components/SongUiMetricsAndPolicies.kt:471 | 范围前提 | `.takeIf { it.isFinite() }?.coerceIn(0f, 1f) ?: 0f` |
| app/src/main/java/com/songguomusic/app/ui/components/SourceModalSheet.kt:124 | 协程所有权 | `val scope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/components/SourceModalSheet.kt:170 | 资源生命周期 | `DisposableEffect(referenceExpansion, commentVisual, embeddedVisual) {` |
| app/src/main/java/com/songguomusic/app/ui/components/SourceModalSheet.kt:178 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/components/SourceModalSheet.kt:186 | 资源生命周期 | `DisposableEffect(panelMotion, referenceChild, referenceInput, progressReader) {` |
| app/src/main/java/com/songguomusic/app/ui/components/SourceModalSheet.kt:191 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/components/SourceModalSheet.kt:198 | 资源生命周期 | `DisposableEffect(panelMotion, referenceExpansion, liquidLight) {` |
| app/src/main/java/com/songguomusic/app/ui/components/SourceModalSheet.kt:204 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/components/SourceModalSheet.kt:216 | 范围前提 | `drag = (drag + delta).coerceIn(0f, maxRawDrag)` |
| app/src/main/java/com/songguomusic/app/ui/components/SourceModalSheet.kt:232 | 范围前提 | `panelMotion.commitDrag(p, (-velocity / height).coerceIn(-4f, 0f)) { drag = 0f; currentDismiss() }` |
| app/src/main/java/com/songguomusic/app/ui/components/SourceModalSheet.kt:292 | 资源生命周期 | `DisposableEffect(panelMotion) { onDispose { panelMotion.parentBackGestureActive = false } }` |
| app/src/main/java/com/songguomusic/app/ui/components/SourceModalSheet.kt:331 | 资源生命周期 | `DisposableEffect(window, view) {` |
| app/src/main/java/com/songguomusic/app/ui/components/SourceModalSheet.kt:363 | 资源生命周期 | `onDispose { }` |
| app/src/main/java/com/songguomusic/app/ui/components/SourceModalSheet.kt:368 | 资源生命周期 | `DisposableEffect(window, siblingHost, panelMotion.closing) {` |
| app/src/main/java/com/songguomusic/app/ui/components/SourceModalSheet.kt:370 | 资源生命周期 | `onDispose { }` |
| app/src/main/java/com/songguomusic/app/ui/components/SourceModalSheet.kt:381 | 资源生命周期 | `onDispose { if (added != 0 && !panelMotion.closing) window.clearFlags(added) }` |
| app/src/main/java/com/songguomusic/app/ui/components/SourceModalSheet.kt:414 | 范围前提 | `val bottomRadius = (UiLayerSpec.ModalSheetCornerRadius.value * (departure * 6f).coerceIn(0f, 1f)).dp` |
| app/src/main/java/com/songguomusic/app/ui/components/SourceSurfaceReopenTarget.kt:162 | 索引前提 | `val region = regions[index]` |
| app/src/main/java/com/songguomusic/app/ui/components/SourceSurfaceReopenTarget.kt:167 | 索引前提 | `val region = regions[index]` |
| app/src/main/java/com/songguomusic/app/ui/components/TintedGlassCard.kt:43 | 前置条件/失败分支 | `require(colors.size == 3)` |
| app/src/main/java/com/songguomusic/app/ui/components/TopActionNotice.kt:111 | 资源生命周期 | `DisposableEffect(Unit) { onDispose { notifyPresentation(false) } }` |
| app/src/main/java/com/songguomusic/app/ui/components/TopLevelSearchChrome.kt:165 | 范围前提 | `val sideInset = if (showNavigationButtons) 52.dp * sideVisibility.coerceIn(0f, 1f) else 0.dp` |
| app/src/main/java/com/songguomusic/app/ui/components/TopLevelSearchChrome.kt:179 | 资源生命周期 | `DisposableEffect(Unit) {` |
| app/src/main/java/com/songguomusic/app/ui/components/TopLevelSearchChrome.kt:180 | 资源生命周期 | `onDispose { currentVisibilityChanged(false) }` |
| app/src/main/java/com/songguomusic/app/ui/components/TopLevelSearchChrome.kt:339 | 范围前提 | `val visible = visibility.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/TopLevelSearchChrome.kt:348 | 协程所有权 | `val lightScope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/components/TopLevelSearchChrome.kt:352 | 资源生命周期 | `DisposableEffect(referenceButton, referenceLight) {` |
| app/src/main/java/com/songguomusic/app/ui/components/TopLevelSearchChrome.kt:353 | 资源生命周期 | `onDispose { if (referenceButton) referenceLight.clearContact() }` |
| app/src/main/java/com/songguomusic/app/ui/components/TopLevelSearchChrome.kt:475 | 范围前提 | `val travel = ((phase - .18f) / .30f).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/AccountButtonHalo.kt:182 | 资源生命周期 | `DisposableEffect(phase, layer) {` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/AccountButtonHalo.kt:185 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/AccountButtonHalo.kt:187 | 资源生命周期 | `layer.release()` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/RootArchivePage.kt:244 | 资源生命周期 | `DisposableEffect(rim) { onDispose { rim.placeOverlay(null) } }` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeAppearance.kt:76 | 索引前提 | `return snapshot.takeIf { row in it.rowGenerations.indices && it.rowGenerations[row] == historyRowGeneration }` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeAppearance.kt:301 | 前置条件/失败分支 | `return checkNotNull(blurEffect)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeAppearance.kt:310 | 前置条件/失败分支 | `return checkNotNull(paletteEffect)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeBottomNavigation.kt:99 | 资源生命周期 | `DisposableEffect(surfaceSource, accountVisual, accountTargets, sourceRadiusPx) {` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeBottomNavigation.kt:101 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeBottomNavigation.kt:111 | 范围前提 | `val diameterPx = { lerp(expandedCirclePx, circlePx, verticalCollapse().coerceIn(0f, 1f)) }` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeBottomNavigation.kt:132 | 范围前提 | `val width = lerp(expandedWidth, circlePx, collapse().coerceIn(0f, 1f))` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeControlFusion.kt:37 | 范围前提 | `val h = (.5f + .5f * (b - a) / g.smoothness).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeControlFusion.kt:65 | 索引前提 | `for (i in 1 until count) path.lineTo(xs[i], g.accountCenterY - ys[i])` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeControlFusion.kt:66 | 索引前提 | `for (i in count - 1 downTo 0) path.lineTo(xs[i], g.accountCenterY + ys[i])` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeControlFusion.kt:79 | 索引前提 | `xs[count] = x` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeControlFusion.kt:80 | 索引前提 | `ys[count] = (low + high) / 2f` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeGpuHistory.kt:190 | 索引前提 | `owners[row] = owner` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeGpuHistory.kt:191 | 索引前提 | `rowVersions[row]++` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeGpuHistory.kt:192 | 索引前提 | `queuedRevisions[row] = Long.MIN_VALUE` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeGpuHistory.kt:194 | 索引前提 | `return row to rowVersions[row]` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeGpuHistory.kt:198 | 索引前提 | `if (row !in owners.indices \|\| owners[row] !== owner) return` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeGpuHistory.kt:199 | 索引前提 | `owners[row] = null` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeGpuHistory.kt:200 | 索引前提 | `inputs[row] = null` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeGpuHistory.kt:201 | 索引前提 | `queuedRevisions[row] = Long.MIN_VALUE` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeGpuHistory.kt:205 | 索引前提 | `if (closed \|\| failed \|\| row !in owners.indices \|\| owners[row] !== owner) return` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeGpuHistory.kt:206 | 索引前提 | `inputs[row] = input` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeGpuHistory.kt:207 | 索引前提 | `if (queuedRevisions[row] == revision) return` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeGpuHistory.kt:208 | 索引前提 | `queuedRevisions[row] = revision` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeGpuHistory.kt:224 | 索引前提 | `val versions = IntArray(batch.size) { batch[it]?.rowGeneration ?: -1 }` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeGpuHistory.kt:253 | 前置条件/失败分支 | `check(HardwareBuffer.isSupported(4, ChromeHistoryPolicy.MaxRows, HardwareBuffer.RGBA_FP16, 1, BufferUsage)) {` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeGpuHistory.kt:258 | 前置条件/失败分支 | `sceneRenderer = HardwareBufferRenderer(checkNotNull(sceneBuffer)).apply { setContentRoot(sceneNode) }` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeGpuHistory.kt:291 | 前置条件/失败分支 | `inputBitmap = checkNotNull(Bitmap.wrapHardwareBuffer(checkNotNull(sceneBuffer), Srgb))` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeGpuHistory.kt:310 | 索引前提 | `active[row] = 1f` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeGpuHistory.kt:313 | 索引前提 | `high[row] = if (input.high) 1f else 0f` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeGpuHistory.kt:314 | 索引前提 | `dark[row] = if (input.dark) 1f else 0f` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeGpuHistory.kt:315 | 索引前提 | `hasHistory[row] = if (previous?.rowGenerations?.get(row) == input.rowGeneration) 1f else 0f` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeGpuHistory.kt:316 | 索引前提 | `rowTags[row] = (input.rowGeneration % 1024) / 1024f` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeGpuHistory.kt:344 | 前置条件/失败分支 | `val ownedInput = checkNotNull(inputBitmap)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeGpuHistory.kt:371 | 资源生命周期 | `if (ready) ownedInput.recycle()` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationLens.kt:153 | 范围前提 | `val center = body.left + centerFromLeft.coerceIn(endInset, body.width - endInset)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationLens.kt:161 | 范围前提 | `return floor((logicalX - inset) / cellWidth.coerceAtLeast(1f)).toInt().coerceIn(0, pageCount - 1)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationLens.kt:190 | 索引前提 | `onSelect = { onSelect(destinations[it]) },` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationLens.kt:202 | 索引前提 | `itemTestTag = { "chrome_tab_${destinations[it].name.lowercase()}" },` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationLens.kt:227 | 前置条件/失败分支 | `require(items.isNotEmpty() && selectedIndex in items.indices)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationLens.kt:230 | 协程所有权 | `val scope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationLens.kt:269 | 范围前提 | `val destination = index.coerceIn(0, count - 1)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationLens.kt:284 | 范围前提 | `val destination = if (compact) currentSelection else index.coerceIn(0, count - 1)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationLens.kt:303 | 资源生命周期 | `motion.release()` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationLens.kt:308 | 资源生命周期 | `DisposableEffect(motion) { onDispose { motion.cancel() } }` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationLens.kt:316 | 索引前提 | `stateDescription = items[currentSelection].label` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationLens.kt:374 | 范围前提 | `val velocity = (tracker.calculateVelocity().x * direction / step).coerceIn(-12f, 12f)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationLens.kt:378 | 范围前提 | `dragging -> songChromeNavigationProjectedTarget(motion.value, releaseVelocity, motionCount).coerceIn(0, count - 1)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationLens.kt:406 | 资源生命周期 | `motion.release()` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationLens.kt:421 | 范围前提 | `val thickness = { 1f + .13f * motion.pressProgress.coerceIn(0f, 1f) }` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationLens.kt:429 | 范围前提 | `val collapsed = currentCollapse().coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationLens.kt:457 | 范围前提 | `val press = motion.pressProgress.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationLens.kt:497 | 范围前提 | `thickness = { .63f + .88f * motion.pressProgress.coerceIn(0f, 1f) +` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationLens.kt:509 | 范围前提 | `val squash = pressure.coerceIn(0f, 1.04f)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationLens.kt:533 | 范围前提 | `val pressure = if (elastic) motion.pressProgress.coerceIn(0f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationLens.kt:535 | 范围前提 | `val center = Offset(touch.x.coerceIn(0f, size.width), touch.y.coerceIn(0f, size.height))` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationLens.kt:545 | 范围前提 | `val c = collapse().coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationLens.kt:550 | 范围前提 | `val lensW = lerp(cell, w - 2f * inset, c).coerceIn(1f, w.toFloat())` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationLens.kt:617 | 范围前提 | `val scale = 1f + .09f * motion.pressProgress.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationLens.kt:631 | 范围前提 | `Key.DirectionRight -> (index + if (isLtr) 1 else -1).coerceIn(0, destinations.lastIndex)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationLens.kt:632 | 范围前提 | `Key.DirectionLeft -> (index + if (isLtr) -1 else 1).coerceIn(0, destinations.lastIndex)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationLens.kt:646 | 范围前提 | `val zoom = 1f - .16f * motion.pressProgress.coerceIn(-.42f, 1.04f)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationLens.kt:656 | 范围前提 | `modifier = Modifier.size(25.dp).graphicsLayer { translationY = 7.dp.toPx() * verticalCollapse().coerceIn(0f, 1f) })` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationLens.kt:686 | 范围前提 | `modifier = Modifier.size(25.dp).graphicsLayer { translationY = 7.dp.toPx() * verticalCollapse().coerceIn(0f, 1f) })` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationLens.kt:697 | 范围前提 | `val c = collapse().coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationLens.kt:701 | 范围前提 | `val itemW = lerp(cell, w - 2f * inset, c).roundToInt().coerceIn(1, w)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationLens.kt:704 | 范围前提 | `.roundToInt().coerceIn(0, w)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationMotion.kt:31 | 范围前提 | `val progress = ((page - pageAtRelease) / (destination - pageAtRelease)).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationMotion.kt:38 | 前置条件/失败分支 | `require(count >= 2 && requested.isFinite())` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationMotion.kt:55 | 前置条件/失败分支 | `require(count >= 2 && position.isFinite() && releaseVelocity.isFinite())` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationMotion.kt:56 | 范围前提 | `return (position + releaseVelocity.coerceIn(-12f, 12f) * .14f)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationMotion.kt:57 | 范围前提 | `.roundToInt().coerceIn(0, count - 1)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationMotion.kt:72 | 前置条件/失败分支 | `init { require(count >= 2 && initial.isFinite() && initial in 0f..(count - 1).toFloat()) }` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationMotion.kt:105 | 范围前提 | `val lensReboundProgress: Float get() = lensRebound.value.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationMotion.kt:141 | 前置条件/失败分支 | `require(position.isFinite())` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationMotion.kt:154 | 范围前提 | `direct = position.coerceIn(0f, (count - 1).toFloat())` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationMotion.kt:164 | 前置条件/失败分支 | `require(position.isFinite())` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationMotion.kt:167 | 范围前提 | `val page = position.coerceIn(0f, (count - 1).toFloat())` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationMotion.kt:170 | 范围前提 | `return (page + (pageCorrection?.value ?: 0f)).coerceIn(-.30f, count - .70f)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationMotion.kt:172 | 范围前提 | `return if (!pressed && (dragged \|\| followingPage)) position.coerceIn(0f, (count - 1).toFloat()) else value` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationMotion.kt:177 | 前置条件/失败分支 | `require(presented.isFinite())` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationMotion.kt:220 | 前置条件/失败分支 | `require(speed.isFinite())` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationMotion.kt:238 | 范围前提 | `val boundedPage = page.coerceIn(0f, (count - 1).toFloat())` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationMotion.kt:270 | 范围前提 | `correction.animateTo(0f, policy.page(), initialVelocity = velocity.coerceIn(-12f, 12f))` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationMotion.kt:276 | 前置条件/失败分支 | `require(fingerVelocity.isFinite())` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationMotion.kt:277 | 范围前提 | `return (fingerVelocity * edgeDerivative).coerceIn(-12f, 12f)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationMotion.kt:281 | 前置条件/失败分支 | `require(target.isFinite() && (velocity == null \|\| velocity.isFinite()))` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationMotion.kt:282 | 范围前提 | `val destination = target.coerceIn(0f, (count - 1).toFloat())` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeNavigationMotion.kt:285 | 范围前提 | `val speed = (velocity ?: this.velocity).coerceIn(-12f, 12f)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromePlaybackMaterial.kt:47 | 范围前提 | `val p = ((progress - start) / (end - start)).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromePlaybackMaterial.kt:319 | 资源生命周期 | `DisposableEffect(ownedClock) { onDispose { ownedClock?.close() } }` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromePlaybackMaterial.kt:351 | 资源生命周期 | `DisposableEffect(mapped, adaptive) {` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromePlaybackMaterial.kt:353 | 资源生命周期 | `onDispose { if (mapped != null) ChromeRuntimeDiagnostics.detachFixedForeground(mapped) }` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromePolicies.kt:48 | 范围前提 | `val p = if (fullProgress.isFinite()) fullProgress.coerceIn(0f, 1f) else 1f` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromePolicies.kt:87 | 范围前提 | `else ((nowNanos.toDouble() - previousNanos.toDouble()) * 1e-9).coerceIn(1.0 / 240.0, 1.0 / 15.0)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromePolicies.kt:98 | 范围前提 | `if (active) SettleFrames else (remaining - 1).coerceIn(0, SettleFrames)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromePolicies.kt:108 | 范围前提 | `10.dp + (SongChromeExpandedDockHeight + SongChromeExpandedMiniGap) * (1f - collapse.coerceIn(0f, 1f))` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromePolicies.kt:136 | 范围前提 | `val root = rootDockProgress?.invoke()?.takeIf { it.isFinite() }?.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromePolicies.kt:139 | 范围前提 | `62.dp.toPx() * motion.horizontalProgress.coerceIn(0f, 1f) * root).toInt()` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromePolicies.kt:157 | 范围前提 | `val p = progress.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromePolicies.kt:168 | 范围前提 | `val p = progress.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeReferenceMaterial.kt:78 | 索引前提 | `* A clear, color-preserving optical layer over the real recorded [backdrop].` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeReferenceMaterial.kt:82 | 索引前提 | `* [thickness] is observed only in effect/draw callbacks: 0 removes diffusion,` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeReferenceMaterial.kt:86 | 索引前提 | `* [opticalSize] optionally keeps the exact live surface dimensions separate` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeReferenceMaterial.kt:89 | 索引前提 | `* refraction, rim, magnification and tint still respond to [thickness]. This also` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeReferenceMaterial.kt:184 | 范围前提 | `val weight = thickness().coerceIn(0f, 1.8f)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeReferenceMaterial.kt:185 | 范围前提 | `val morph = morphProgress?.invoke()?.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeReferenceMaterial.kt:209 | 范围前提 | `.toPx(surfaceSize, this).coerceIn(0f, maxRadius)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeReferenceMaterial.kt:211 | 范围前提 | `.toPx(surfaceSize, this).coerceIn(0f, maxRadius)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeReferenceMaterial.kt:213 | 范围前提 | `.toPx(surfaceSize, this).coerceIn(0f, maxRadius)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeReferenceMaterial.kt:215 | 范围前提 | `.toPx(surfaceSize, this).coerceIn(0f, maxRadius)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeReferenceMaterial.kt:250 | 范围前提 | `val soften = rimSoftening?.invoke()?.coerceIn(0f, 1f) ?: 0f` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeReferenceMaterial.kt:444 | 范围前提 | `{ hl.copy(alpha = (thickness().coerceIn(0f, 1.8f) * .85f).coerceAtMost(1f)) }` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeReferenceMaterial.kt:451 | 范围前提 | `val weight = thickness().coerceIn(0f, 1.8f)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeRouteMotion.kt:34 | 范围前提 | `fun read(): Float? = progress().takeIf { it.isFinite() }?.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeRouteMotion.kt:40 | 范围前提 | `val phase = ((raw - start) / (end - start)).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeRouteMotion.kt:41 | 范围前提 | `(shown + (target - shown) * phase).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeRouteMotion.kt:68 | 范围前提 | `}.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeRouteMotion.kt:77 | 范围前提 | `if (seconds > .001f) sampledVelocity = ((shown - sampledValue) / seconds).coerceIn(-8f, 8f)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeRouteMotion.kt:180 | 范围前提 | `val shown = if (held.isFinite()) held else fallback.value.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeRouteMotion.kt:185 | 范围前提 | `val shown = if (held.isFinite()) held else fallback.value.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeRouteMotion.kt:231 | 协程所有权 | `val scope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeRouteMotion.kt:235 | 资源生命周期 | `DisposableEffect(state) { onDispose { state.cancel() } }` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeScrollMotion.kt:63 | 范围前提 | `fun value(): Float = horizontal.value.coerceIn(-.05f, 1.05f)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeScrollMotion.kt:64 | 范围前提 | `fun verticalValue(): Float = vertical.value.coerceIn(-.05f, 1.05f)` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeScrollMotion.kt:187 | 协程所有权 | `val scope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/components/chrome/SongChromeScrollMotion.kt:201 | 资源生命周期 | `DisposableEffect(motion) { onDispose { motion.cancel() } }` |
| app/src/main/java/com/songguomusic/app/ui/glass/GlassConfig.kt:62 | 前置条件/失败分支 | `require(tintArgb in 0L..0xFFFFFFFFL) { "染色必须是 8 位 ARGB 颜色" }` |
| app/src/main/java/com/songguomusic/app/ui/glass/GlassConfig.kt:73 | 索引前提 | `fun effective(component: GlassComponent): GlassParameters = overrides[component] ?: global` |
| app/src/main/java/com/songguomusic/app/ui/glass/GlassConfig.kt:77 | 前置条件/失败分支 | `require(GlassComponent.GLOBAL !in overrides) { "全局配置不能作为组件覆盖" }` |
| app/src/main/java/com/songguomusic/app/ui/glass/GlassConfig.kt:120 | 前置条件/失败分支 | `require(name.isNotBlank() && name == name.trim() && name.length <= 48 && name.none { it.isISOControl() }) {` |
| app/src/main/java/com/songguomusic/app/ui/glass/GlassConfig.kt:135 | 前置条件/失败分支 | `require(schemaVersion in 1..2) { "不支持的液态玻璃配置版本" }` |
| app/src/main/java/com/songguomusic/app/ui/glass/GlassConfig.kt:137 | 前置条件/失败分支 | `require(presets.size <= 64) { "最多保存 64 个预设" }` |
| app/src/main/java/com/songguomusic/app/ui/glass/GlassConfig.kt:139 | 前置条件/失败分支 | `require(presets.map { it.name }.distinct().size == presets.size) { "预设名称不能重复" }` |
| app/src/main/java/com/songguomusic/app/ui/glass/GlassConfig.kt:177 | 前置条件/失败分支 | `require(encoded.toByteArray(Charsets.UTF_8).size <= MAX_BYTES) { "配置总大小不能超过 256 KiB，请减少自定义预设" }` |
| app/src/main/java/com/songguomusic/app/ui/glass/GlassConfig.kt:181 | 前置条件/失败分支 | `require(text.toByteArray(Charsets.UTF_8).size <= MAX_BYTES) { "JSON 不能超过 256 KiB" }` |
| app/src/main/java/com/songguomusic/app/ui/glass/GlassConfig.kt:184 | 前置条件/失败分支 | `require(version == 1 \|\| version == 2) { "JSON 须包含支持的 schemaVersion: 1 或 2" }` |
| app/src/main/java/com/songguomusic/app/ui/glass/GlassConfig.kt:185 | 前置条件/失败分支 | `require("configuration" in root) { "JSON 缺少 configuration" }` |
| app/src/main/java/com/songguomusic/app/ui/glass/GlassConfig.kt:230 | 前置条件/失败分支 | `require(value.isFinite() && value in minimum..maximum) { "$label 须为 $minimum–$maximum $unit" }` |
| app/src/main/java/com/songguomusic/app/ui/glass/GlassMotionAndShapes.kt:56 | 范围前提 | `((responseSeconds.takeIf { it.isFinite() } ?: .24f).coerceIn(.05f, 3f) *` |
| app/src/main/java/com/songguomusic/app/ui/glass/GlassMotionAndShapes.kt:60 | 范围前提 | `(bounce.takeIf { it.isFinite() } ?: 0f).coerceIn(-.5f, .85f) * .15f` |
| app/src/main/java/com/songguomusic/app/ui/glass/GlassMotionAndShapes.kt:71 | 范围前提 | `val value: Float get() = spring.value.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/glass/GlassMotionAndShapes.kt:78 | 前置条件/失败分支 | `require(transitionMillis.isFinite())` |
| app/src/main/java/com/songguomusic/app/ui/glass/GlassMotionAndShapes.kt:79 | 范围前提 | `durationMillis = transitionMillis.coerceIn(0.0, 600.0)` |
| app/src/main/java/com/songguomusic/app/ui/glass/GlassMotionAndShapes.kt:89 | 范围前提 | `fun jump(progress: Float) = spring.jump(progress.coerceIn(0f, 1f))` |
| app/src/main/java/com/songguomusic/app/ui/glass/GlassMotionAndShapes.kt:115 | 索引前提 | `synchronized(geometryLock) { geometries[key]?.let { return it } }` |
| app/src/main/java/com/songguomusic/app/ui/glass/GlassMotionAndShapes.kt:120 | 索引前提 | `geometries[key] ?: prepared.also { geometries[key] = it }` |
| app/src/main/java/com/songguomusic/app/ui/glass/GlassMotionAndShapes.kt:127 | 索引前提 | `synchronized(outlineLock) { outlines[key]?.let { return it } }` |
| app/src/main/java/com/songguomusic/app/ui/glass/GlassMotionAndShapes.kt:130 | 索引前提 | `outlines[key] ?: prepared.also { outlines[key] = it }` |
| app/src/main/java/com/songguomusic/app/ui/glass/GlassMotionAndShapes.kt:168 | 范围前提 | `envelope.step(((next - previous) / 1_000_000_000.0 / motion.manualDurationScale).coerceIn(0.0, .1))` |
| app/src/main/java/com/songguomusic/app/ui/glass/GlassMotionAndShapes.kt:175 | 范围前提 | `return value.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/glass/GlassMotionAndShapes.kt:187 | 前置条件/失败分支 | `set(next) { require(next.isFinite()) { "Spring target must be finite" }; field = next }` |
| app/src/main/java/com/songguomusic/app/ui/glass/GlassMotionAndShapes.kt:193 | 前置条件/失败分支 | `init { require(initialValue.isFinite()); configure(responseSeconds, bounce) }` |
| app/src/main/java/com/songguomusic/app/ui/glass/GlassMotionAndShapes.kt:197 | 前置条件/失败分支 | `require(responseSeconds.isFinite() && bounce.isFinite()) { "Spring parameters must be finite" }` |
| app/src/main/java/com/songguomusic/app/ui/glass/GlassMotionAndShapes.kt:198 | 范围前提 | `omega = 2 * PI / responseSeconds.coerceIn(.05, 3.0)` |
| app/src/main/java/com/songguomusic/app/ui/glass/GlassMotionAndShapes.kt:199 | 范围前提 | `val boundedBounce = bounce.coerceIn(-.5, .85)` |
| app/src/main/java/com/songguomusic/app/ui/glass/GlassMotionAndShapes.kt:203 | 前置条件/失败分支 | `fun jump(next: Float) { require(next.isFinite()); value = next; target = next; velocity = 0f }` |
| app/src/main/java/com/songguomusic/app/ui/glass/GlassMotionAndShapes.kt:207 | 前置条件/失败分支 | `require(dtSeconds.isFinite() && dtSeconds >= 0) { "Elapsed seconds must be finite and nonnegative" }` |
| app/src/main/java/com/songguomusic/app/ui/glass/GlassMotionAndShapes.kt:272 | 索引前提 | `outlineCache[key]?.let { return it }` |
| app/src/main/java/com/songguomusic/app/ui/glass/GlassMotionAndShapes.kt:293 | 索引前提 | `outlineCache[key] = outline` |
| app/src/main/java/com/songguomusic/app/ui/motion/AlbumCoverEntry.kt:49 | 范围前提 | `val p = if (progress.isFinite()) progress.coerceIn(0f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/motion/AlbumCoverEntry.kt:59 | 范围前提 | `val cornerRadius = lerp(sourceCorner, targetCorner).coerceIn(0f, bounds.size.minDimension * .5f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/AlbumCoverEntry.kt:68 | 范围前提 | `val t = ((progress - start) / (end - start)).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/AlbumCoverEntry.kt:111 | 范围前提 | `val elapsed = ((closing - returnClock) / (1f - returnClock).coerceAtLeast(.001f)).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/AlbumCoverEntry.kt:112 | 前置条件/失败分支 | `lastProgress = checkNotNull(returnProgress) * (1f - SongMotionEasings.SurfaceClose.transform(elapsed))` |
| app/src/main/java/com/songguomusic/app/ui/motion/AlbumCoverEntry.kt:118 | 范围前提 | `val recovery = (1f - closing / cancelClock.coerceAtLeast(.001f)).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/AlbumCoverEntry.kt:158 | 索引前提 | `val bitmap = (memory[cacheKey]?.image as? BitmapImage)?.bitmap ?: continue` |
| app/src/main/java/com/songguomusic/app/ui/motion/AlbumCoverEntry.kt:191 | 资源生命周期 | `DisposableEffect(entry, source) {` |
| app/src/main/java/com/songguomusic/app/ui/motion/AlbumCoverEntry.kt:192 | 索引前提 | `source.consumers[token] = {` |
| app/src/main/java/com/songguomusic/app/ui/motion/AlbumCoverEntry.kt:201 | 资源生命周期 | `onDispose { source.consumers.remove(token) }` |
| app/src/main/java/com/songguomusic/app/ui/motion/AlbumCoverEntry.kt:209 | 范围前提 | `val p = entry.progress().coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/ImmersivePageMotion.kt:143 | 范围前提 | `else -> opening.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/ImmersivePageMotion.kt:176 | 资源生命周期 | `DisposableEffect(transition) {` |
| app/src/main/java/com/songguomusic/app/ui/motion/ImmersivePageMotion.kt:178 | 资源生命周期 | `onDispose { currentProgressProviderCallback(null) }` |
| app/src/main/java/com/songguomusic/app/ui/motion/ImmersivePageMotion.kt:197 | 资源生命周期 | `DisposableEffect(Unit) { onDispose { currentPresenceCallback(0f) } }` |
| app/src/main/java/com/songguomusic/app/ui/motion/ImmersivePageMotion.kt:251 | 范围前提 | `target != null -> ((1f - departure) / .12f).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/ImmersivePageMotion.kt:285 | 范围前提 | `val t = ((1f - departure - .025f) / .16f).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/ImmersivePlaybackBarLink.kt:16 | 范围前提 | `private fun safeBarProgress(value: Float): Float = if (value.isFinite()) value.coerceIn(0f, 1f) else 1f` |
| app/src/main/java/com/songguomusic/app/ui/motion/ImmersivePlaybackBarLink.kt:150 | 范围前提 | `return (desired.width / sourceArt.width).takeIf { it.isFinite() }?.coerceIn(1f, 1.45f) ?: 1f` |
| app/src/main/java/com/songguomusic/app/ui/motion/MotionFrameRate.kt:37 | 资源生命周期 | `DisposableEffect(lease, lifecycle) {` |
| app/src/main/java/com/songguomusic/app/ui/motion/MotionFrameRate.kt:39 | 资源生命周期 | `onDispose { lease.dispose() }` |
| app/src/main/java/com/songguomusic/app/ui/motion/MotionPrimitives.kt:54 | 范围前提 | `val instantaneous = ((value - this.value) * 1000f / dt).coerceIn(-8f, 8f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/MotionPrimitives.kt:63 | 范围前提 | `val p = if (progress.isFinite()) progress.coerceIn(0f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/motion/MotionPrimitives.kt:64 | 范围前提 | `val t = ((p - start) / (end - start)).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/MotionPrimitives.kt:89 | 范围前提 | `}.coerceIn(0, count - 1)` |
| app/src/main/java/com/songguomusic/app/ui/motion/MotionPrimitives.kt:96 | 范围前提 | `y < top + zone -> -((top + zone - y) / zone).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/MotionPrimitives.kt:97 | 范围前提 | `y > bottom - zone -> ((y - bottom + zone) / zone).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/OwnerInlineMenuHost.kt:21 | 索引前提 | `fun attachStandaloneBackdrop(token: Any) { standaloneBackdropConsumers[token] = Unit }` |
| app/src/main/java/com/songguomusic/app/ui/motion/OwnerInlineMenuHost.kt:26 | 索引前提 | `bodyBackdrops[key] = backdrop` |
| app/src/main/java/com/songguomusic/app/ui/motion/OwnerInlineMenuHost.kt:30 | 索引前提 | `if (bodyBackdrops[key] === backdrop) bodyBackdrops.remove(key)` |
| app/src/main/java/com/songguomusic/app/ui/motion/OwnerInlineMenuHost.kt:32 | 索引前提 | `fun bodyBackdrop(key: Pair<String, String>): CoverBackdrop? = bodyBackdrops[key]` |
| app/src/main/java/com/songguomusic/app/ui/motion/OwnerInlineMenuHost.kt:33 | 索引前提 | `fun hasHost(owner: String): Boolean = (hosts[owner] ?: 0) > 0` |
| app/src/main/java/com/songguomusic/app/ui/motion/OwnerInlineMenuHost.kt:34 | 索引前提 | `fun hostCount(owner: String): Int = hosts[owner] ?: 0` |
| app/src/main/java/com/songguomusic/app/ui/motion/OwnerInlineMenuHost.kt:35 | 索引前提 | `fun attachHost(owner: String) { hosts[owner] = (hosts[owner] ?: 0) + 1 }` |
| app/src/main/java/com/songguomusic/app/ui/motion/OwnerInlineMenuHost.kt:37 | 索引前提 | `val count = (hosts[owner] ?: 1) - 1` |
| app/src/main/java/com/songguomusic/app/ui/motion/OwnerInlineMenuHost.kt:38 | 索引前提 | `if (count <= 0) hosts.remove(owner) else hosts[owner] = count` |
| app/src/main/java/com/songguomusic/app/ui/motion/OwnerInlineMenuHost.kt:40 | 索引前提 | `fun register(token: Any, slot: OwnerInlineMenuSlot) { slots[token] = slot }` |
| app/src/main/java/com/songguomusic/app/ui/motion/OwnerInlineMenuHost.kt:75 | 资源生命周期 | `DisposableEffect(registry, selected) {` |
| app/src/main/java/com/songguomusic/app/ui/motion/OwnerInlineMenuHost.kt:78 | 资源生命周期 | `onDispose { if (selected != null) registry.detachStandaloneBackdrop(token) }` |
| app/src/main/java/com/songguomusic/app/ui/motion/OwnerInlineMenuHost.kt:105 | 资源生命周期 | `if (!foreground) DisposableEffect(registry, owner) {` |
| app/src/main/java/com/songguomusic/app/ui/motion/OwnerInlineMenuHost.kt:107 | 资源生命周期 | `onDispose { registry.detachHost(owner) }` |
| app/src/main/java/com/songguomusic/app/ui/motion/PageReturnMotion.kt:34 | 范围前提 | `val arriving = if (entry.isFinite()) entry.coerceIn(0f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/motion/PageReturnMotion.kt:35 | 范围前提 | `val clock = if (closingClock.isFinite()) closingClock.coerceIn(0f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/motion/PageReturnMotion.kt:59 | 范围前提 | `val travel = ((clock - returnClock) / (1f - returnClock).coerceAtLeast(.001f)).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/PageReturnMotion.kt:62 | 范围前提 | `?.coerceIn(0f, 1f) ?: 0f` |
| app/src/main/java/com/songguomusic/app/ui/motion/PageReturnMotion.kt:91 | 范围前提 | `val p = clock.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/PageReturnMotion.kt:102 | 范围前提 | `val travel = ((p - previewClock) / (1f - previewClock).coerceAtLeast(.001f)).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/PagerTapRecovery.kt:307 | 资源生命周期 | `DisposableEffect(controller, candidate) {` |
| app/src/main/java/com/songguomusic/app/ui/motion/PagerTapRecovery.kt:308 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/motion/PlayerCoverMotion.kt:76 | 范围前提 | `val p = progress.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/PlayerCoverMotion.kt:94 | 范围前提 | `val p = progress.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/PlayerCoverMotion.kt:125 | 范围前提 | `val p = progress.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/PlayerCoverMotion.kt:204 | 范围前提 | `val p = progress.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/PlayerCoverMotion.kt:289 | 范围前提 | `val p = progress.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/PlayerCoverMotion.kt:325 | 范围前提 | `val p = progress.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/PlayerCoverMotion.kt:371 | 范围前提 | `return Offset(0f, distance * (1f - progress().coerceIn(0f, 1f)))` |
| app/src/main/java/com/songguomusic/app/ui/motion/PlayerCoverMotion.kt:422 | 范围前提 | `val p = progress().coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/PlayerCoverMotion.kt:454 | 范围前提 | `val p = if (progress.isFinite()) progress.coerceIn(0f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/motion/PlayerCoverMotion.kt:455 | 范围前提 | `val phase = (p / .18f).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/PlayerCoverMotion.kt:472 | 范围前提 | `1f - (progress / .18f).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/PlayerCoverMotion.kt:490 | 范围前提 | `val p = progress.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/PlayerCoverMotion.kt:532 | 索引前提 | `pose(0f)?.let { this[PlayerCoverBoundsKey] = it.bounds }` |
| app/src/main/java/com/songguomusic/app/ui/motion/PlayerCoverMotion.kt:533 | 索引前提 | `this[PlayerCoverSourceBoundsKey] = presentation.transition.source.boundsInRoot.translate(-presentation.hostOrigin)` |
| app/src/main/java/com/songguomusic/app/ui/motion/PlayerCoverMotion.kt:534 | 索引前提 | `presentation.renderTarget()?.let { this[PlayerCoverTargetBoundsKey] = it.bounds }` |
| app/src/main/java/com/songguomusic/app/ui/motion/PlayerCoverMotion.kt:535 | 索引前提 | `this[PlayerCoverProgressKey] = presentation.progress()` |
| app/src/main/java/com/songguomusic/app/ui/motion/PlayerCoverMotion.kt:536 | 索引前提 | `presentation.uri?.let { this[PlayerCoverUriKey] = it }` |
| app/src/main/java/com/songguomusic/app/ui/motion/PlayerCoverMotion.kt:539 | 范围前提 | `val p = presentation.progress().coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/PlayerCoverMotion.kt:549 | 范围前提 | `val reveal = ((p - .08f) / .68f).coerceIn(0f, 1f).let { it * it * (3f - 2f * it) }` |
| app/src/main/java/com/songguomusic/app/ui/motion/PlayerCoverMotion.kt:634 | 范围前提 | `val rimFraction = (current.radius / 13.dp.toPx()).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/PlayerSurfaceMotion.kt:178 | 范围前提 | `progress = (1f - preview).coerceIn(1f - com.songguomusic.app.ui.glass.UiLayerSpec.PlayerPullPreviewMax, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/PlayerSurfaceMotion.kt:180 | 范围前提 | `progress = (dragStart - distancePx / safeTravel).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/PlayerSurfaceMotion.kt:232 | 范围前提 | `velocity = progressPerSecond.coerceIn(-8f, 8f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/PlayerSurfaceMotion.kt:241 | 范围前提 | `targetProgress = target.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/PlayerSurfaceMotion.kt:251 | 范围前提 | `progress = value.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/PlayerSurfaceMotion.kt:334 | 范围前提 | `val p = progress.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/ProgressivePagerMotion.kt:80 | 资源生命周期 | `handle.release()` |
| app/src/main/java/com/songguomusic/app/ui/motion/ProgressivePagerMotion.kt:185 | 范围前提 | `val closest = currentPage.coerceIn(0, last)` |
| app/src/main/java/com/songguomusic/app/ui/motion/ProgressivePagerMotion.kt:187 | 范围前提 | `val position = (currentPage + offset).coerceIn(0f, last.toFloat())` |
| app/src/main/java/com/songguomusic/app/ui/motion/ProgressivePagerMotion.kt:192 | 范围前提 | `return target.coerceIn(0, last)` |
| app/src/main/java/com/songguomusic/app/ui/motion/ProgressivePagerMotion.kt:209 | 范围前提 | `distance.coerceIn(-position * pageSize, (1f - position) * pageSize)` |
| app/src/main/java/com/songguomusic/app/ui/motion/ProgressivePagerMotion.kt:233 | 范围前提 | `private val position: Float get() = (pager.currentPage + pager.currentPageOffsetFraction).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/ProgressivePagerMotion.kt:339 | 协程所有权 | `val scope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/motion/QueueReturnTransition.kt:54 | 范围前提 | `snapshotFlow { fraction.value }.collect { state.seekTo(it.coerceIn(0f, 1f), previewTarget) }` |
| app/src/main/java/com/songguomusic/app/ui/motion/QueueReturnTransition.kt:66 | 范围前提 | `snapshotFlow { fraction.value }.collect { state.seekTo(it.coerceIn(0f, 1f), targetState) }` |
| app/src/main/java/com/songguomusic/app/ui/motion/ReducedBackPreview.kt:22 | 范围前提 | `val position = progress.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/ReducedBackPreview.kt:31 | 范围前提 | `val fraction = if (fromReducedBridge) progress.coerceIn(0f, .25f) / .25f` |
| app/src/main/java/com/songguomusic/app/ui/motion/ReducedBackPreview.kt:38 | 索引前提 | `* Responsive near rest, then smoothly tightens toward [maxPreview] so the sheet signals` |
| app/src/main/java/com/songguomusic/app/ui/motion/ReducedBackPreview.kt:50 | 范围前提 | `return (maxPreview * (ratio / (1f + ratio))).coerceIn(0f, maxPreview)` |
| app/src/main/java/com/songguomusic/app/ui/motion/ReducedBackPreview.kt:68 | 范围前提 | `return (maxPreview * (ratio / (1f + ratio))).coerceIn(0f, maxPreview)` |
| app/src/main/java/com/songguomusic/app/ui/motion/ReducedBackPreview.kt:143 | 资源生命周期 | `DisposableEffect(parent, bridge) {` |
| app/src/main/java/com/songguomusic/app/ui/motion/ReducedBackPreview.kt:145 | 资源生命周期 | `onDispose { bridge.dispose() }` |
| app/src/main/java/com/songguomusic/app/ui/motion/ReferenceCardMorph.kt:78 | 范围前提 | `.coerceIn(0f, minOf(height, width).coerceAtLeast(0f) / 2f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/ReferenceCardMorph.kt:95 | 范围前提 | `val widthChange = (travel * maxOf(base.width, 128f * density)).coerceIn(-6f * density, 10f * density)` |
| app/src/main/java/com/songguomusic/app/ui/motion/ReferenceCardMorph.kt:99 | 范围前提 | `val heightChange = (travel * heightRate).coerceIn(-6f * density, 13f * density)` |
| app/src/main/java/com/songguomusic/app/ui/motion/ReferenceCardMorph.kt:115 | 范围前提 | `val height = (base.height + (travel * 196f * density).coerceIn(-4f * density, 6f * density))` |
| app/src/main/java/com/songguomusic/app/ui/motion/ReferenceCardMorph.kt:117 | 范围前提 | `val left = (base.left + (-travel * 172f * density).coerceIn(0f, 5f * density))` |
| app/src/main/java/com/songguomusic/app/ui/motion/ReferenceCardMorph.kt:123 | 范围前提 | `if (progress.isFinite()) progress - progress.coerceIn(0f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/motion/ReferenceCardMorph.kt:135 | 范围前提 | `referenceCardMix(anchor.bounds.size.minDimension / 2f, radius, p).coerceIn(0f, bounds.size.minDimension / 2f))` |
| app/src/main/java/com/songguomusic/app/ui/motion/ReferenceCardMorph.kt:146 | 范围前提 | `.coerceIn(safe.left, (safe.right - width).coerceAtLeast(safe.left))` |
| app/src/main/java/com/songguomusic/app/ui/motion/ReferenceCardMorph.kt:150 | 范围前提 | `.coerceIn(safe.top, (safe.bottom - height).coerceAtLeast(safe.top))` |
| app/src/main/java/com/songguomusic/app/ui/motion/ReferenceCardMorph.kt:184 | 范围前提 | `val left = preferredLeft.coerceIn(safe.left, (safe.right - targetWidth).coerceAtLeast(safe.left))` |
| app/src/main/java/com/songguomusic/app/ui/motion/ReferenceCardMorph.kt:185 | 范围前提 | `val top = preferredTop.coerceIn(safe.top, (safe.bottom - targetHeight).coerceAtLeast(safe.top))` |
| app/src/main/java/com/songguomusic/app/ui/motion/ReferenceCardMorph.kt:199 | 范围前提 | `referenceCardSmoothPhase(progress, .30f, 1f)).coerceIn(0f, half)` |
| app/src/main/java/com/songguomusic/app/ui/motion/ReferenceCardMorph.kt:236 | 范围前提 | `val p = ((referenceCardProgress(progress) - start) / (end - start)).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/ReferenceCardMorph.kt:241 | 范围前提 | `if (progress.isFinite()) progress.coerceIn(0f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/motion/ReferenceCardSourceIdentity.kt:51 | 资源生命周期 | `DisposableEffect(source, visual, targets, radius, embeddedIcon) {` |
| app/src/main/java/com/songguomusic/app/ui/motion/ReferenceCardSourceIdentity.kt:55 | 资源生命周期 | `onDispose { for ((_, token) in targets) source.unregisterReturnTarget(token) }` |
| app/src/main/java/com/songguomusic/app/ui/motion/ReferenceCardSourceIdentity.kt:103 | 资源生命周期 | `DisposableEffect(sourceVisual, returnHandoff) {` |
| app/src/main/java/com/songguomusic/app/ui/motion/ReferenceCardSourceIdentity.kt:106 | 索引前提 | `if (visual?.available == true) visual.consumers[token] = {` |
| app/src/main/java/com/songguomusic/app/ui/motion/ReferenceCardSourceIdentity.kt:122 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/motion/ReferenceCardSourceIdentity.kt:137 | 范围前提 | `val p = if (value.isFinite()) value.coerceIn(0f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/motion/ReferenceCardSourceIdentity.kt:145 | 范围前提 | `val iconAlpha = sample?.accountGlyphAlpha?.takeIf { foreground != null }?.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/ResponseSpringSpec.kt:53 | 范围前提 | `.coerceIn(seconds.coerceAtLeast(.001) * .25, seconds.coerceAtLeast(.001))` |
| app/src/main/java/com/songguomusic/app/ui/motion/ResponseSpringSpec.kt:65 | 范围前提 | `.coerceIn(-Float.MAX_VALUE.toDouble(), Float.MAX_VALUE.toDouble()).toFloat()` |
| app/src/main/java/com/songguomusic/app/ui/motion/ResponseSpringSpec.kt:75 | 范围前提 | `.coerceIn(-Float.MAX_VALUE.toDouble(), Float.MAX_VALUE.toDouble()).toFloat()` |
| app/src/main/java/com/songguomusic/app/ui/motion/RootArchiveRetention.kt:74 | 资源生命周期 | `current.pin.release()` |
| app/src/main/java/com/songguomusic/app/ui/motion/RootArchiveRetention.kt:191 | 索引前提 | `readiness[part] = check` |
| app/src/main/java/com/songguomusic/app/ui/motion/RootArchiveRetention.kt:195 | 索引前提 | `if (readiness[part] === check) {` |
| app/src/main/java/com/songguomusic/app/ui/motion/RootArchiveRetention.kt:202 | 索引前提 | `inputAvailable() && Readiness.entries.all { readiness[it]?.invoke() == true }` |
| app/src/main/java/com/songguomusic/app/ui/motion/RootArchiveRetention.kt:213 | 资源生命周期 | `DisposableEffect(slot, part) {` |
| app/src/main/java/com/songguomusic/app/ui/motion/RootArchiveRetention.kt:216 | 资源生命周期 | `onDispose { slot.unregister(part, registered) }` |
| app/src/main/java/com/songguomusic/app/ui/motion/RootArchiveRetention.kt:234 | 资源生命周期 | `DisposableEffect(body, lifecycle) {` |
| app/src/main/java/com/songguomusic/app/ui/motion/RootArchiveRetention.kt:242 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/motion/RootPagerTapAlignment.kt:55 | 范围前提 | `val duration = durationMillis.coerceIn(0, 90)` |
| app/src/main/java/com/songguomusic/app/ui/motion/RootPagerTapAlignment.kt:153 | 范围前提 | `if (distance >= 0f) value.coerceIn(consumed.coerceIn(0f, distance), distance)` |
| app/src/main/java/com/songguomusic/app/ui/motion/RootPagerTapAlignment.kt:154 | 范围前提 | `else value.coerceIn(distance, consumed.coerceIn(distance, 0f))` |
| app/src/main/java/com/songguomusic/app/ui/motion/RootPagerTapAlignment.kt:158 | 范围前提 | `320 + ((abs(pages) - 1f).coerceIn(0f, 2f) * 55f).roundToInt()` |
| app/src/main/java/com/songguomusic/app/ui/motion/RoundedBackMotion.kt:15 | 范围前提 | `internal fun roundedBackScale(fraction: Float): Float = 1f - .12f * fraction.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/RoundedBackMotion.kt:58 | 范围前提 | `fraction = if (value.isFinite()) value.coerceIn(0f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/motion/RoundedBackMotion.kt:158 | 协程所有权 | `val scope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/motion/RoundedBackMotion.kt:164 | 资源生命周期 | `DisposableEffect(state) { onDispose { state.dispose() } }` |
| app/src/main/java/com/songguomusic/app/ui/motion/SettingsLiquidLight.kt:31 | 范围前提 | `get() = if (!enabled \|\| pressureCleared) 0f else pressureAmount.value.coerceIn(-.12f, 1.06f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/SettingsLiquidLight.kt:38 | 范围前提 | `val p = if (value.isFinite()) value.coerceIn(0f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/motion/SettingsLiquidLight.kt:46 | 范围前提 | `val p = binding?.progress?.invoke()?.coerceIn(0f, 1f) ?: return 0f` |
| app/src/main/java/com/songguomusic/app/ui/motion/SettingsLiquidLight.kt:51 | 范围前提 | `get() = binding?.let { .18f + .82f * it.progress().coerceIn(0f, 1f) }` |
| app/src/main/java/com/songguomusic/app/ui/motion/SettingsLiquidLight.kt:52 | 范围前提 | `?: if (contactActive) contactPhase.value.coerceIn(0f, .18f) else 1f` |
| app/src/main/java/com/songguomusic/app/ui/motion/SettingsLiquidLight.kt:60 | 范围前提 | `val p = panel.progress().coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/SettingsLiquidLight.kt:99 | 范围前提 | `contactPoint = Offset(point.x.coerceIn(-1f, 1f), point.y.coerceIn(-1f, 1f))` |
| app/src/main/java/com/songguomusic/app/ui/motion/SettingsLiquidLight.kt:209 | 范围前提 | `val t = value.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/SongMotion.kt:26 | 索引前提 | `* Compose already multiplies animation clocks by [systemDurationScale]. The value is exposed here` |
| app/src/main/java/com/songguomusic/app/ui/motion/SongMotion.kt:61 | 索引前提 | `* Resolves a token duration without applying [systemDurationScale]. Compose applies that scale` |
| app/src/main/java/com/songguomusic/app/ui/motion/SongMotion.kt:78 | 范围前提 | `val cappedIndex = index.coerceIn(0, SongMotionDurations.MAX_STAGGERED_ITEMS - 1)` |
| app/src/main/java/com/songguomusic/app/ui/motion/SongMotion.kt:90 | 范围前提 | `.coerceIn(.001, Float.MAX_VALUE.toDouble()).toFloat()` |
| app/src/main/java/com/songguomusic/app/ui/motion/SongMotion.kt:224 | 索引前提 | `* custom [MotionDurationScale] supplied by Compose UI tests.` |
| app/src/main/java/com/songguomusic/app/ui/motion/SongMotion.kt:228 | 协程所有权 | `val coroutineScope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/motion/SongMotion.kt:229 | 索引前提 | `val scale = coroutineScope.coroutineContext[MotionDurationScale]?.scaleFactor ?: 1f` |
| app/src/main/java/com/songguomusic/app/ui/motion/SongPlayerOrigin.kt:39 | 索引前提 | `fun register(token: Any, provider: () -> SongPlayerOrigin?) { entries[token] = provider }` |
| app/src/main/java/com/songguomusic/app/ui/motion/SongPlayerOrigin.kt:135 | 资源生命周期 | `DisposableEffect(origins, owner, scope, token, song) {` |
| app/src/main/java/com/songguomusic/app/ui/motion/SongPlayerOrigin.kt:144 | 资源生命周期 | `onDispose { origins?.unregister(token) }` |
| app/src/main/java/com/songguomusic/app/ui/motion/SourceReturnHandoff.kt:16 | 索引前提 | `CompletableDeferred<Unit>().also { requests[token] = it }` |
| app/src/main/java/com/songguomusic/app/ui/motion/SourceReturnHandoff.kt:24 | 索引前提 | `if (requests[token] === expected) requests.remove(token)` |
| app/src/main/java/com/songguomusic/app/ui/motion/SourceReturnHandoff.kt:115 | 资源生命周期 | `owner.release()` |
| app/src/main/java/com/songguomusic/app/ui/motion/SourceSurfaceMotion.kt:40 | 索引前提 | `fun retainPageMenu(token: Any, snapshot: PageMenuSnapshot) { retainedPageMenus[token] = snapshot }` |
| app/src/main/java/com/songguomusic/app/ui/motion/SourceSurfaceMotion.kt:51 | 索引前提 | `fun registerPlaylistDraw(owner: String, draw: SurfaceDrawStart) { playlistDraws[owner] = draw }` |
| app/src/main/java/com/songguomusic/app/ui/motion/SourceSurfaceMotion.kt:53 | 索引前提 | `if (playlistDraws[owner] === draw) playlistDraws.remove(owner)` |
| app/src/main/java/com/songguomusic/app/ui/motion/SourceSurfaceMotion.kt:55 | 索引前提 | `fun playlistHasDrawn(owner: String): Boolean = playlistDraws[owner]?.hasDrawn == true` |
| app/src/main/java/com/songguomusic/app/ui/motion/SourceSurfaceMotion.kt:60 | 索引前提 | `referenceChildReopeners[token] = key to reopen` |
| app/src/main/java/com/songguomusic/app/ui/motion/SourceSurfaceMotion.kt:73 | 索引前提 | `fun registerReturnTarget(token: Any, key: String, point: () -> Offset?) { returnTargets[token] = key to point }` |
| app/src/main/java/com/songguomusic/app/ui/motion/SourceSurfaceMotion.kt:76 | 索引前提 | `anchorTargets[token] = key to anchor` |
| app/src/main/java/com/songguomusic/app/ui/motion/SourceSurfaceMotion.kt:184 | 范围前提 | `val t = ((progress - .12f) / .48f).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/SourceSurfaceMotion.kt:231 | 资源生命周期 | `DisposableEffect(source, key, enabled, artworkOnly, artworkUri) {` |
| app/src/main/java/com/songguomusic/app/ui/motion/SourceSurfaceMotion.kt:235 | 资源生命周期 | `onDispose { source.unregisterReturnTarget(token) }` |
| app/src/main/java/com/songguomusic/app/ui/motion/SourceSurfaceMotion.kt:295 | 范围前提 | `internal fun sourceSurfaceScale(progress: Float): Float = .12f + .88f * progress.coerceIn(0f, 1.02f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/SourceSurfaceMotion.kt:297 | 范围前提 | `val t = (progress / .08f).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/SourceSurfaceMotion.kt:368 | 范围前提 | `val t = ((p - .025f) / .135f).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/SourceSurfaceMotion.kt:371 | 范围前提 | `else if (!replaces && coexistingSurfaceAlpha != null) coexistingSurfaceAlpha(p).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/SourceSurfaceMotion.kt:379 | 范围前提 | `(1f - p.coerceIn(0f, 1f)) * surfaceExitDistance(topLeft.y, size.height, windowBottom) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/motion/SourceSurfaceMotion.kt:383 | 范围前提 | `alpha = if (exitToBottom) (p / .025f).coerceIn(0f, 1f) else sourceSurfaceAlpha(p)` |
| app/src/main/java/com/songguomusic/app/ui/motion/SourceSurfaceMotion.kt:404 | 范围前提 | `val rimExposure = ((1f - insetRatio) * 8f).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/SourceSurfaceMotion.kt:406 | 范围前提 | `val t = ((p - .04f) / .16f).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceAndPageMotion.kt:131 | 索引前提 | `this[RetainedRootBodyGenerationKey] = System.identityHashCode(generation)` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceAndPageMotion.kt:145 | 索引前提 | `val height = (heights[key] ?: 0).toFloat()` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceAndPageMotion.kt:166 | 索引前提 | `val draggedKey = original[from]` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceAndPageMotion.kt:167 | 索引前提 | `val draggedTop = draggedCenter - (heights[draggedKey] ?: 0) / 2f` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceAndPageMotion.kt:173 | 索引前提 | `val top = landingTops[target]` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceAndPageMotion.kt:176 | 索引前提 | `draggedTop >= top + (landingTops[target + 1] - top) * 0.58f -> target + 1` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceAndPageMotion.kt:178 | 索引前提 | `draggedTop <= top - (top - landingTops[target - 1]) * 0.58f -> target - 1` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceAndPageMotion.kt:198 | 范围前提 | `val availableBottom = bottomLimit?.coerceIn(0, window.height) ?: (window.height - margin)` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceAndPageMotion.kt:204 | 范围前提 | `val x = (anchor.right - panel.width).coerceIn(minX, maxX)` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceAndPageMotion.kt:205 | 范围前提 | `val y = (anchor.center.y - panel.height / 2).coerceIn(minY, maxY)` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceAndPageMotion.kt:207 | 范围前提 | `if (panel.width > 0) ((anchor.center.x - x).toFloat() / panel.width).coerceIn(0f, 1f) else .5f,` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceAndPageMotion.kt:208 | 范围前提 | `if (panel.height > 0) ((anchor.center.y - y).toFloat() / panel.height).coerceIn(0f, 1f) else .5f))` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceAndPageMotion.kt:213 | 范围前提 | `val x = candidates.firstOrNull { it in minX..maxX } ?: end.coerceIn(minX, maxX)` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceAndPageMotion.kt:220 | 范围前提 | `else -> (anchor.center.y - panel.height / 2).coerceIn(minY, maxY)` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceAndPageMotion.kt:242 | 范围前提 | `if (progress.isFinite()) progress.coerceIn(0f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceAndPageMotion.kt:289 | 范围前提 | `val movingRadius = blend(startRadius, radius, body).coerceIn(0f, maxCorner)` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceAndPageMotion.kt:352 | 索引前提 | `* [initialRoute] and [targetRoute] deliberately stay as route strings so this policy does not` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceAndPageMotion.kt:353 | 索引前提 | `* depend on the navigation runtime. [playerRoute] is supplied by the caller to avoid duplicating` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceAndPageMotion.kt:500 | 范围前提 | `return SurfaceAnchor(bounds, radiusPx.coerceIn(0f, min(bounds.width, bounds.height) / 2f),` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceAndPageMotion.kt:518 | 范围前提 | `val x = anchor.center.x.coerceIn(destination.left + w / 2, destination.right - w / 2)` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceAndPageMotion.kt:519 | 范围前提 | `val y = anchor.center.y.coerceIn(destination.top + h / 2, destination.bottom - h / 2)` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceAndPageMotion.kt:526 | 范围前提 | `val p = progress.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceAndPageMotion.kt:540 | 范围前提 | `val movingRadius = blend(startRadius, radius.coerceAtLeast(0f)).coerceIn(0f, maxCorner)` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceAndPageMotion.kt:568 | 范围前提 | `val instantaneous = ((top.toDouble() - this.top) * 1000.0 / elapsed).coerceIn(-limit, limit)` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceAndPageMotion.kt:580 | 范围前提 | `value.coerceIn(-Float.MAX_VALUE.toDouble(), Float.MAX_VALUE.toDouble()).toFloat()` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceAndPageMotion.kt:688 | 资源生命周期 | `DisposableEffect(wake) { onDispose { wake.close() } }` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceAndPageMotion.kt:755 | 范围前提 | `val p = if (progress.isFinite()) progress.coerceIn(0f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceAndPageMotion.kt:762 | 范围前提 | `.coerceIn(0f, bounds.size.minDimension / 2f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceAndPageMotion.kt:781 | 范围前提 | `return CornerRadius((sourceRadius + (end - sourceRadius) * phase).coerceIn(0f, limit))` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceIdentity.kt:100 | 资源生命周期 | `DisposableEffect(visual) {` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceIdentity.kt:102 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceIdentity.kt:112 | 索引前提 | `/** Arms an on-demand [SurfaceVisual] on Initial-pass DOWN so taps/drags capture fresh pixels with zero idle FBO cost. */` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceIdentity.kt:114 | 协程所有权 | `val armScope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceIdentity.kt:164 | 范围前提 | `val p = if (progress.isFinite()) progress.coerceIn(0f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceIdentity.kt:165 | 范围前提 | `val t = ((p - .10f) / .24f).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceIdentity.kt:179 | 范围前提 | `enabled && progress.isFinite() && progress.coerceIn(0f, 1f) == 0f` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceIdentity.kt:200 | 资源生命周期 | `DisposableEffect(visual, sourceOwnsStart) {` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceIdentity.kt:205 | 资源生命周期 | `onDispose { visual?.consumers?.remove(token) }` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceIdentity.kt:223 | 范围前提 | `val p = if (progress.isFinite()) progress.coerceIn(0f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceIdentity.kt:246 | 前置条件/失败分支 | `val footprint = checkNotNull(anchor())` |
| app/src/main/java/com/songguomusic/app/ui/motion/SurfaceIdentity.kt:258 | 范围前提 | `val magnification = sourceMagnification(footprint, p).coerceIn(1f, 1.45f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/catalog/CatalogDescriptionControls.kt:100 | 资源生命周期 | `DisposableEffect(source, sourceKey, state, radius) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/catalog/CatalogDescriptionControls.kt:107 | 资源生命周期 | `onDispose { source.unregisterReturnTarget(state) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/catalog/CatalogDescriptionControls.kt:161 | 资源生命周期 | `DisposableEffect(registry, slot) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/catalog/CatalogDescriptionControls.kt:173 | 资源生命周期 | `onDispose { registry.remove(slot) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/catalog/CatalogNavigation.kt:241 | 资源生命周期 | `DisposableEffect(Unit) { onDispose { cancelArtistMenu() } }` |
| app/src/main/java/com/songguomusic/app/ui/screens/catalog/CatalogNavigation.kt:244 | 资源生命周期 | `DisposableEffect(commentsVisibilityRequest) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/catalog/CatalogNavigation.kt:245 | 资源生命周期 | `onDispose { commentsVisibilityRequest?.value = false }` |
| app/src/main/java/com/songguomusic/app/ui/screens/catalog/CatalogRoutingAndPolicies.kt:126 | 前置条件/失败分支 | `require(selectedArtist == null \|\| (!album && selectedArtist.source == song.source && selectedArtist.isValidCatalogReference()))` |
| app/src/main/java/com/songguomusic/app/ui/screens/catalog/CatalogRoutingAndPolicies.kt:133 | 范围前提 | `return "catalog_song?request=${encode(json.encodeToString(CatalogSongRequest(compact, album, selectedArtist?.compact())))}&x=${x.coerceIn(0f, 1f)}&y=${y.coerceIn(0f, 1f)}"` |
| app/src/main/java/com/songguomusic/app/ui/screens/catalog/CatalogScreens.kt:182 | 协程所有权 | `val scope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/screens/catalog/CatalogScreens.kt:262 | 索引前提 | `val item = items[index]` |
| app/src/main/java/com/songguomusic/app/ui/screens/catalog/CatalogScreens.kt:434 | 范围前提 | `val progress = layoutProgress.value.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/catalog/CatalogViewModel.kt:120 | 索引前提 | `val loaded = pages[offset] ?: break` |
| app/src/main/java/com/songguomusic/app/ui/screens/catalog/CatalogViewModel.kt:257 | 前置条件/失败分支 | `check(neteaseAccount.setSongLikedConfirmed(song.id, target, song))` |
| app/src/main/java/com/songguomusic/app/ui/screens/catalog/CatalogViewModel.kt:305 | 前置条件/失败分支 | `check(if (target.favorite) neteaseAccount.setSongLikedConfirmed(song.id, true, song)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveCalendarArtwork.kt:45 | 索引前提 | `fun ready(key: ArchiveCalendarArtworkKey): Painter? = painters[key]` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveCalendarArtwork.kt:47 | 索引前提 | `fun isSettled(key: ArchiveCalendarArtworkKey): Boolean = painters[key] != null \|\| failed[key] == true` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveCalendarArtwork.kt:51 | 索引前提 | `painters[key] = painter` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveCalendarArtwork.kt:57 | 索引前提 | `if (painters[key] == null) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveCalendarArtwork.kt:58 | 索引前提 | `failed[key] = true` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveCalendarArtwork.kt:65 | 索引前提 | `pins[key] = (pins[key] ?: 0) + 1` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveCalendarArtwork.kt:66 | 索引前提 | `if (painters.containsKey(key) \|\| failed[key] == true) touch(key)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveCalendarArtwork.kt:70 | 索引前提 | `val remaining = (pins[key] ?: 0) - 1` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveCalendarArtwork.kt:71 | 索引前提 | `if (remaining > 0) pins[key] = remaining else pins.remove(key)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveCalendarArtwork.kt:86 | 索引前提 | `if ((pins[key] ?: 0) > 0) continue` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveCalendarArtwork.kt:110 | 资源生命周期 | `DisposableEffect(store, key) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveCalendarArtwork.kt:112 | 资源生命周期 | `onDispose { store?.release(key) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveCalendarMovingTile.kt:54 | 范围前提 | `val value = ((q - ArchiveMovingDateFadeStart) / .28f).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveCalendarMovingTile.kt:118 | 非空断言 | `artworkStore.isSettled(calendarArtworkKey(reference!!, decodeSide))` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveCalendarMovingTile.kt:156 | 范围前提 | `val q = progress().coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveCalendarMovingTile.kt:177 | 范围前提 | `val q = progress().coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveCalendarMovingTile.kt:187 | 范围前提 | `val q = progress().coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveCalendarMovingTile.kt:208 | 非空断言 | `if (hasArtwork) ArchiveCalendarArtwork(reference!!, decodeSide,` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveCalendarMovingTile.kt:218 | 范围前提 | `val q = progress().coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveCalendarMovingTile.kt:240 | 范围前提 | `val q = progress().coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveDetailHost.kt:93 | 索引前提 | `identityCoordinates[key] = coordinates` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveDetailHost.kt:96 | 索引前提 | `identityBounds[key] = parent.localBoundingBoxOf(coordinates, clipBounds = false)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveDetailHost.kt:139 | 协程所有权 | `val scope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveDetailHost.kt:161 | 范围前提 | `val p = panel.visualProgress.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveDetailHost.kt:166 | 范围前提 | `.coerceIn(0f, frame.bounds.size.minDimension / 2f),` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveDetailHost.kt:257 | 范围前提 | `val progress = session.panel.visualProgress.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveDetailHost.kt:260 | 索引前提 | `val end = session.identityBounds[key]?.translate(destination.topLeft) ?: source` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveListeningCurve.kt:129 | 范围前提 | `val requestedWeek = startOfWeek(weekStart).coerceIn(firstWeek, lastWeek)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveListeningCurve.kt:131 | 范围前提 | `ChronoUnit.WEEKS.between(firstWeek, requestedWeek).toInt().coerceIn(0, weekCount - 1))` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveListeningCurve.kt:136 | 范围前提 | `var pendingMonth by remember { mutableStateOf(snapshotMonth ?: month.coerceIn(firstMonth, lastMonth)) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveListeningCurve.kt:138 | 范围前提 | `val target = value.coerceIn(firstMonth, lastMonth)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveListeningCurve.kt:170 | 索引前提 | `cache.days[value]?.let { record ->` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveListeningCurve.kt:212 | 范围前提 | `val readMix = remember { { mix.value().coerceIn(0f, 1f) } }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveListeningCurve.kt:242 | 范围前提 | `val anchor = YearMonth.from(through).coerceIn(firstMonth, lastMonth)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveListeningCurve.kt:289 | 范围前提 | `val target = ChronoUnit.WEEKS.between(firstWeek, requestedWeek).toInt().coerceIn(0, weekCount - 1)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveListeningCurve.kt:302 | 索引前提 | `val day = cache.days[value]` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveListeningCurve.kt:439 | 范围前提 | `currentOnMetric(metrics[(up.position.x / size.width * 2f).toInt().coerceIn(0, 1)])` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveListeningCurve.kt:444 | 索引前提 | `onSelect = { onMetric(metrics[it]) }, onReveal = {}, collapse = { 0f }, verticalCollapse = { 0f },` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveListeningCurve.kt:446 | 索引前提 | `navigationLabel = "聆听统计指标", itemTestTag = { "archive_metric_${metrics[it].name.lowercase()}" },` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveListeningCurve.kt:448 | 索引前提 | `Text(metrics[index].label, color = color, fontSize = 11.sp, fontWeight = FontWeight.Medium)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveListeningPlot.kt:97 | 范围前提 | `val index = (position.x / size.width * 7f).toInt().coerceIn(0, 6)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveListeningPlot.kt:117 | 范围前提 | `val blend = currentMix().takeIf { it.isFinite() }?.coerceIn(0f, 1f) ?: 0f` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveListeningPlot.kt:123 | 索引前提 | `yValues[index] = if (sample == null) Float.NaN else {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveListeningPlot.kt:124 | 范围前提 | `val minutes = (sample.minutes.archiveCurveValue() / minuteScale).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveListeningPlot.kt:125 | 范围前提 | `val songs = (sample.songs.archiveCurveValue() / songScale).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveListeningPlot.kt:129 | 索引前提 | `for (index in yValues.indices) slopes[index] = archiveCurveSlope(yValues, index)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveListeningPlot.kt:154 | 索引前提 | `drawCircle(primary.copy(alpha = .92f), 1.6.dp.toPx(), Offset(x, yValues[first]))` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveListeningPlot.kt:165 | 索引前提 | `val y = yValues[index]` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveListeningPlot.kt:174 | 索引前提 | `xAt(previous) + pitch / 3f, yValues[previous] + slopes[previous] / 3f,` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveListeningPlot.kt:175 | 索引前提 | `xAt(index) - pitch / 3f, y - slopes[index] / 3f,` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveListeningPlot.kt:194 | 索引前提 | `fraction == 0f -> yValues[from]` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveListeningPlot.kt:196 | 索引前提 | `!yValues[from].isFinite() \|\| !yValues[from + 1].isFinite() -> Float.NaN` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveListeningPlot.kt:197 | 索引前提 | `else -> archiveCurveHermite(yValues[from], yValues[from + 1],` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveListeningPlot.kt:198 | 索引前提 | `slopes[from], slopes[from + 1], fraction)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveListeningPlot.kt:213 | 索引前提 | `val sample = daySamples[index + 2]` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveListeningPlot.kt:278 | 索引前提 | `val value = values[index]` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveRecordsChrome.kt:182 | 范围前提 | `ArchiveTitleSearchGap.toPx()).coerceIn(0f, size.width)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveRecordsChrome.kt:201 | 范围前提 | `val rebound = (-progress * 172.dp.toPx()).coerceIn(0f, 4.dp.toPx())` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveTwoSectionContent.kt:75 | 协程所有权 | `val scope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveTwoSectionContent.kt:120 | 资源生命周期 | `DisposableEffect(selectedRim, recordsScroll) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveTwoSectionContent.kt:123 | 资源生命周期 | `onDispose { if (selectedRim.wallPageReady === ready) selectedRim.wallPageReady = null }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveTwoSectionContent.kt:160 | 索引前提 | `val dayError = state.dailyErrors[requestedDay]` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveTwoSectionContent.kt:172 | 索引前提 | `fun recordAnchor(key: String, bounds: Rect) { anchors[key] = bounds }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveTwoSectionContent.kt:173 | 索引前提 | `fun sourceAnchor(key: String): Rect = anchors[key]` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveTwoSectionContent.kt:469 | 索引前提 | `): MusicArchiveDay? = snapshots[date]?.takeIf { it.date == date } ?: previous.takeIf { error == null }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveWeekSwipe.kt:76 | 范围前提 | `.coerceIn(0, ChronoUnit.WEEKS.between(firstWeek, lastWeek).toInt())` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveWeekSwipe.kt:93 | 范围前提 | `val index = pager.currentPage.coerceIn(0, pager.pageCount - 1)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveWeekSwipe.kt:148 | 索引前提 | `nativeCovers[key] = nativeCovers[key].orEmpty() + token` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveWeekSwipe.kt:154 | 索引前提 | `val current = nativeCovers[key] ?: return` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveWeekSwipe.kt:156 | 索引前提 | `if (remaining.isEmpty()) nativeCovers.remove(key) else nativeCovers[key] = remaining` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveWeekSwipe.kt:161 | 索引前提 | `nativePages[page] = nativePages[page].orEmpty() + token` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveWeekSwipe.kt:166 | 索引前提 | `val current = nativePages[page] ?: return` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveWeekSwipe.kt:168 | 索引前提 | `if (remaining.isEmpty()) nativePages.remove(page) else nativePages[page] = remaining` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveWeekSwipe.kt:173 | 索引前提 | `(nativePages[page].orEmpty().isNotEmpty() \|\| nativeCovers[page to date].orEmpty().isNotEmpty()) &&` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveWeekSwipe.kt:182 | 范围前提 | `selectedWeek = week.coerceIn(firstWeek, lastWeek)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveWeekSwipe.kt:220 | 范围前提 | `val week = firstWeek.plusWeeks(pager.settledPage.toLong()).coerceIn(firstWeek, lastWeek)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveWeekSwipe.kt:243 | 范围前提 | `val selected = archiveSwipeWeekStart(selectedWeek).coerceIn(first, last)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveWeekSwipe.kt:284 | 资源生命周期 | `DisposableEffect(state) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ArchiveWeekSwipe.kt:286 | 资源生命周期 | `onDispose { state.detachViewport() }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdAlbum.kt:111 | 范围前提 | `val angle = -68.0 * opening.coerceIn(0f, 1f) * PI / 180.0` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdAlbum.kt:128 | 范围前提 | `drawPath(shadow, Color.Black.copy(alpha = .07f * opening.coerceIn(0f, 1f) / 9f))` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdSceneRetainer.kt:46 | 前置条件/失败分支 | `check(!destroyed)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdSceneRetainer.kt:55 | 资源生命周期 | `scene?.release()` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdSceneRetainer.kt:63 | 前置条件/失败分支 | `val view = checkNotNull(scene)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdSceneRetainer.kt:65 | 前置条件/失败分支 | `return Lease(view, checkNotNull(catalog), { !destroyed && owner === token }, {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdSceneRetainer.kt:87 | 资源生命周期 | `scene?.release()` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdSceneRetainer.kt:145 | 资源生命周期 | `scene?.release()` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdSceneRetainer.kt:194 | 资源生命周期 | `view.release()` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdSceneView.kt:68 | 协程所有权 | `private val work = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdSceneView.kt:231 | 范围前提 | `val side = (ceil(widest.coerceIn(1.0, 4096.0) / 128.0) * 128.0).toInt()` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdSceneView.kt:291 | 索引前提 | `if (spines[key]?.bytes == null \|\| spines.size > 32) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdSceneView.kt:417 | 主线程/线程切换 | `withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdSceneView.kt:438 | 资源生命周期 | `} finally { if (square !== bitmap) square.recycle() }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdSceneView.kt:439 | 资源生命周期 | `} finally { bitmap.recycle() }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdSceneView.kt:447 | 索引前提 | `if (!disposed && covers[key] === cover && cover.job === loadingJob) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdSceneView.kt:477 | 主线程/线程切换 | `withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdSceneView.kt:480 | 主线程/线程切换 | `textureCache.read(cacheKey) ?: withContext(Dispatchers.Default) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdSceneView.kt:487 | 索引前提 | `if (!disposed && spines[key] === spine) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdSceneView.kt:519 | 资源生命周期 | `} finally { bitmap.recycle() }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdSceneView.kt:557 | 索引前提 | `val spine = spines[itemKey]` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdSceneView.kt:585 | 索引前提 | `val cover = covers[key]` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdSceneView.kt:872 | 索引前提 | `val bytes = resources[token] ?: return empty(410)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdSceneView.kt:894 | 前置条件/失败分支 | `check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, output))` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdSceneView.kt:897 | 资源生命周期 | `} finally { bitmap.recycle() }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdShelfScene.kt:86 | 范围前提 | `val contactIntensity = if (touchIntensity.isFinite()) touchIntensity.coerceIn(0f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdShelfScene.kt:91 | 范围前提 | `touchColor.red.coerceIn(0f, 1f), touchColor.green.coerceIn(0f, 1f),` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdShelfScene.kt:92 | 范围前提 | `touchColor.blue.coerceIn(0f, 1f),` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdShelfScene.kt:105 | 范围前提 | `val compact = rackCompact.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdShelfScene.kt:115 | 范围前提 | `val radius = ceil(rackWidth / spacingPx * .5f).toInt().coerceIn(1, 14) + 1` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdShelfScene.kt:149 | 索引前提 | `put("selectedKey", songs[selected].stableKey)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdShelfScene.kt:185 | 范围前提 | `val itemExtraction = (extractions[songs[index].stableKey] ?: 0f).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdShelfScene.kt:185 | 索引前提 | `val itemExtraction = (extractions[songs[index].stableKey] ?: 0f).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdShelfScene.kt:191 | 索引前提 | `val itemOpening = if (songs[index].stableKey == openedSongKey)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdShelfScene.kt:192 | 范围前提 | `opening.coerceIn(0f, 1f) * dailyCdRackSmoothStep((itemExtraction - .9f) / .1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdShelfScene.kt:196 | 索引前提 | `put("key", songs[index].stableKey)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdShelfScene.kt:229 | 资源生命周期 | `DisposableEffect(lease) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdShelfScene.kt:230 | 资源生命周期 | `onDispose { lease.release() }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdShelfScene.kt:232 | 资源生命周期 | `DisposableEffect(lifecycle, sceneView, lease) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdShelfScene.kt:240 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdShelfScene.kt:276 | 资源生命周期 | `lease.release()` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdShelfScene.kt:316 | 范围前提 | `val itemExtraction = (extractions[songs[index].stableKey] ?: 0f).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdShelfScene.kt:316 | 索引前提 | `val itemExtraction = (extractions[songs[index].stableKey] ?: 0f).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdShelfScene.kt:321 | 索引前提 | `val itemOpening = if (songs[index].stableKey == openedSongKey)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdShelfScene.kt:355 | 范围前提 | `val shiftX = 0f.coerceIn(minimumShiftX, maximumShiftX)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdShelfScene.kt:356 | 范围前提 | `val shiftY = 0f.coerceIn(minimumShiftY, maximumShiftY)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCdShelfScene.kt:366 | 索引前提 | `song = songs[index], caseWidth = cardSize, opening = itemOpening,` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCoverShelf.kt:159 | 索引前提 | `val song = songs[selected]` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCoverShelf.kt:165 | 协程所有权 | `val scope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCoverShelf.kt:213 | 范围前提 | `val target = index.coerceIn(0, (latestCount - 1).coerceAtLeast(0)).toFloat()` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCoverShelf.kt:228 | 范围前提 | `val target = index.coerceIn(songs.indices)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCoverShelf.kt:229 | 索引前提 | `onInspect(songs[target].stableKey)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCoverShelf.kt:342 | 范围前提 | `rackCompact.coerceIn(0f, 1f),` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCoverShelf.kt:372 | 范围前提 | `focus(target, indexVelocity.coerceIn(-18f, 18f), followInput = true)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCoverShelf.kt:405 | 索引前提 | `if (inspectedSongKey == songs[index].stableKey \|\|` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCoverShelf.kt:406 | 索引前提 | `(extractions[songs[index].stableKey] ?: 0f) > .001f) onInspect(null)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCoverShelfMotion.kt:21 | 范围前提 | `return if (last <= halfWindow * 2f) last * .5f else current.coerceIn(halfWindow, last - halfWindow)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCoverShelfMotion.kt:56 | 范围前提 | `val fraction = if (value.isFinite()) value.coerceIn(0f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCoverShelfMotion.kt:73 | 范围前提 | `val progress = if (extraction.isFinite()) extraction.coerceIn(0f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCoverShelfMotion.kt:79 | 范围前提 | `val focus = if (preview.isFinite()) preview.coerceIn(0f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCoverShelfMotion.kt:84 | 范围前提 | `val progress = if (extraction.isFinite()) extraction.coerceIn(0f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCoverShelfMotion.kt:90 | 范围前提 | `val focus = if (preview.isFinite()) preview.coerceIn(0f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCoverShelfMotion.kt:98 | 范围前提 | `return if (position.isFinite()) position.coerceIn(0f, lastIndex) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCoverShelfMotion.kt:139 | 范围前提 | `val current = clampDailyCoverShelfPosition(position, itemCount).toDouble().coerceIn(0.0, lastIndex)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCoverShelfMotion.kt:140 | 范围前提 | `val target = floor(current + .5).coerceIn(0.0, lastIndex)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCoverShelfMotion.kt:150 | 范围前提 | `val previous = previousIndex.coerceIn(0, itemCount - 1)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCoverShelfMotion.kt:156 | 范围前提 | `floor(current.toDouble() + .5).toInt().coerceIn(0, itemCount - 1)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCoverShelfMotion.kt:170 | 范围前提 | `val first = (floor(focus).toLong() - extent).coerceIn(0L, lastIndex)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCoverShelfMotion.kt:171 | 范围前提 | `val last = (ceil(focus).toLong() + extent).coerceIn(0L, lastIndex)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCoverShelfMotion.kt:187 | 范围前提 | `val travel = (velocity * .18).coerceIn(-3.0, 3.0)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCoverShelfMotion.kt:189 | 范围前提 | `val projected = (focus + travel).coerceIn(0.0, lastIndex.toDouble())` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCoverShelfMotion.kt:190 | 范围前提 | `return floor(projected + .5).toInt().coerceIn(0, lastIndex)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyCoverShelfMotion.kt:194 | 范围前提 | `value.coerceIn(-Float.MAX_VALUE.toDouble(), Float.MAX_VALUE.toDouble()).toFloat()` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyJewelCase.kt:62 | 范围前提 | `val grazing = (1f - abs(normal.z)).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyJewelCase.kt:179 | 范围前提 | `val grazing = (1f - abs(n.z)).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyRecommendationScreen.kt:267 | 前置条件/失败分支 | `navidrome.recommendations(checkNotNull(navidromeSourceId),` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyRecommendationScreen.kt:399 | 前置条件/失败分支 | `check(neteaseAccountRepository.setSongLikedConfirmed(song.id, !liked, song, expectedOwner = owner))` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyRecommendationScreen.kt:418 | 索引前提 | `if (favoriteJobs[songKey] === currentCoroutineContext()[Job]) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyRecommendationScreen.kt:424 | 索引前提 | `favoriteJobs[songKey] = job` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyRecommendationScreen.kt:483 | 前置条件/失败分支 | `check(if (target.favorite) neteaseAccountRepository.setSongLikedConfirmed(song.id, true, song, expectedOwner = owner)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyRecommendationScreen.kt:965 | 范围前提 | `song = songs[clampDailyCoverShelfPosition(shelfPosition.floatValue, songs.size).roundToInt().coerceIn(songs.indices)],` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyRecommendationScreen.kt:1079 | 索引前提 | `itemsIndexed(songs, key = { index, _ -> rowKeys[index] }, contentType = { _, _ -> "daily_song" }) { index, song ->` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyRecommendationSwipe.kt:38 | 范围前提 | `val progress: Float get() = (pullPx / thresholdPx).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyRecommendationSwipe.kt:47 | 范围前提 | `pullPx = value.coerceIn(0f, thresholdPx * 1.4f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyRecommendationSwipe.kt:61 | 协程所有权 | `val scope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyShelfControls.kt:284 | 范围前提 | `val strength = maxOf(cue.value, swipeProgress().coerceIn(0f, 1f))` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/DailyShelfControls.kt:299 | 范围前提 | `val strength = maxOf(cue.value, swipeProgress().coerceIn(0f, 1f))` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveCoverCalendar.kt:262 | 协程所有权 | `val scope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveCoverCalendar.kt:306 | 范围前提 | `val progress = remember { { coverMotion.progress.value.coerceIn(0f, 1f) } }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveCoverCalendar.kt:316 | 范围前提 | `val requestedMonth = month.coerceIn(earliestMonth, latestMonth)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveCoverCalendar.kt:373 | 范围前提 | `val target = value.coerceIn(earliestMonth, latestMonth)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveCoverCalendar.kt:405 | 范围前提 | `.coerceIn(earliestMonth, latestMonth)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveCoverCalendar.kt:425 | 范围前提 | `val selected = targetWeek.plusDays((date.dayOfWeek.value - 1).toLong()).coerceIn(earliestMonth.atDay(1), today)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveCoverCalendar.kt:515 | 范围前提 | `val index = ChronoUnit.WEEKS.between(firstWeek, rightWeek(value)).toInt().coerceIn(0, weekCount - 1)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveCoverCalendar.kt:528 | 范围前提 | `wall.scrollToItem(initialRight.coerceIn(0, weekCount - 1), itemPitch - viewportWidth)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveCoverCalendar.kt:567 | 范围前提 | `val index = ChronoUnit.WEEKS.between(firstWeek, overlayWeek).toInt().coerceIn(0, weekCount - 1)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveCoverCalendar.kt:683 | 范围前提 | `.graphicsLayer { alpha = ((progress() - .9f) * 10f).coerceIn(0f, 1f) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveCoverCalendar.kt:691 | 范围前提 | `alpha = ((progress() - .9f) * 10f).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveCoverCalendar.kt:719 | 范围前提 | `val fit = ((withoutAction - 2 * gap).toFloat() / textWidth.coerceAtLeast(1)).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveCoverCalendar.kt:723 | 范围前提 | `val height = maxOf(date.height, counts.height, action.height).coerceIn(constraints.minHeight, constraints.maxHeight)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveCoverCalendar.kt:841 | 范围前提 | `val split = phase.value.coerceIn(0f, 1.12f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveCoverCalendar.kt:856 | 范围前提 | `val split = phase.value.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveCoverCalendar.kt:952 | 索引前提 | `val value = dates[row]` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveCoverCalendar.kt:953 | 索引前提 | `if (value != selectedDate && cache.covers[value]?.reference == null) rows or (1 shl row) else rows` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveCoverCalendar.kt:960 | 范围前提 | `val alpha = wallAlpha().coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveCoverCalendar.kt:985 | 索引前提 | `val reference = cache.covers[value]?.reference` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveCoverCalendar.kt:1148 | 索引前提 | `val visible = if (retained == null \|\| showDateDetails) visibleRangeState.value[row] else IntRange.EMPTY` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveCoverCalendar.kt:1181 | 索引前提 | `val reference = rowCache.covers[value]?.reference` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveCoverCalendar.kt:1194 | 索引前提 | `!monthOwnsCovers.value && (!useLiveRange \|\| index in visibleRangeState.value[row]) &&` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveCoverCalendar.kt:1238 | 资源生命周期 | `DisposableEffect(swipe, index) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveCoverCalendar.kt:1240 | 资源生命周期 | `onDispose { swipe.detachNativePage(index, token) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveCoverCalendar.kt:1247 | 资源生命周期 | `DisposableEffect(swipe, index, value) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveCoverCalendar.kt:1249 | 资源生命周期 | `onDispose { swipe.detachNativeCover(index, value, token) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveCoverCalendar.kt:1252 | 索引前提 | `val reference = cache.covers[value]?.reference` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveCoverCalendar.kt:1335 | 范围前提 | `val eased = ((progress - .06f) / .40f).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveCoverCalendar.kt:1407 | 资源生命周期 | `DisposableEffect(selectedRim, attached) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveCoverCalendar.kt:1409 | 资源生命周期 | `onDispose { if (selectedRim.selectedRim === attached) selectedRim.selectedRim = null }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveCoverCalendar.kt:1491 | 范围前提 | `drawRect(ink.copy(alpha = (if (future) .018f else .045f) * backgroundAlpha().coerceIn(0f, 1f)))` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveHelpers.kt:30 | 范围前提 | `requestedIndex.coerceIn(0, songIdCount - 1) >= embeddedSongCount` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveHelpers.kt:32 | 索引前提 | `/** Returns the Monday that owns [date], including across month and year boundaries. */` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveSupport.kt:101 | 主线程/线程切换 | `@MainThread` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveSupport.kt:108 | 主线程/线程切换 | `@MainThread` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveSupport.kt:114 | 主线程/线程切换 | `@MainThread` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveSupport.kt:118 | 主线程/线程切换 | `@MainThread` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveSupport.kt:188 | 范围前提 | `val overshoot = (progress - 1f).coerceIn(0f, .09f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeArchiveSupport.kt:254 | 范围前提 | `private val lidRadians = Math.toRadians(-68.0 * opening.finiteValue().coerceIn(0.0, 1.0))` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeCardEditing.kt:245 | 范围前提 | `val p = progress.coerceIn(0f, 1.22f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeCardEditing.kt:295 | 范围前提 | `val fraction = ((progress - start) / (end - start)).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeCardEditing.kt:317 | 范围前提 | `val settledLeft = (doneStart - with(density) { gap.toPx() } - inset).coerceIn(outerLeft, outerRight)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeCardEditing.kt:318 | 范围前提 | `val settledRight = (doneStart + inset).coerceIn(outerLeft, outerRight)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeCardEditing.kt:346 | 索引前提 | `for (i in 1 until count) path.lineTo(xs[i], centerY - ys[i])` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeCardEditing.kt:347 | 索引前提 | `for (i in count - 1 downTo 0) path.lineTo(xs[i], centerY + ys[i])` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeCardEditing.kt:353 | 范围前提 | `val dxLeft = (x - x.coerceIn(outerLeft + radius, leftEnd - radius)).let { it * it }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeCardEditing.kt:354 | 范围前提 | `val dxRight = (x - x.coerceIn(rightStart + radius, outerRight - radius)).let { it * it }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeCardEditing.kt:362 | 范围前提 | `val mix = (.5f + .5f * (right - left) / neckRadius).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeCardEditing.kt:380 | 索引前提 | `xs[count] = x` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeCardEditing.kt:381 | 索引前提 | `ys[count] = halfHeight` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeCardEditing.kt:442 | 范围前提 | `alpha = hover.coerceIn(0f, 1f) * iconAlpha` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeCardEditing.kt:449 | 范围前提 | `Icon(glyph, contentDescription = null, tint = lerp(ClearGlassInk, HomeTrayTargetInk, hover.coerceIn(0f, 1f)),` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeCardEditing.kt:454 | 范围前提 | `val lift = 1f + hover.coerceIn(0f, 1f) * .12f` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeCardEditing.kt:489 | 范围前提 | `val up = (1 - (pointer - top) / band).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeCardEditing.kt:490 | 范围前提 | `val down = (1 - (bottom - pointer) / band).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeEdgeBounce.kt:48 | 前置条件/失败分支 | `init { require(limitPx.isFinite() && limitPx > 0f) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeEdgeBounce.kt:105 | 范围前提 | `rawPull = (rawPull + deltaY).coerceIn(-limitPx * 10000.0, limitPx * 10000.0)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeEdgeBounce.kt:112 | 范围前提 | `displacementPx = (displacementPx + kick).coerceIn(-limitPx, limitPx)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeEdgeBounce.kt:126 | 范围前提 | `var scaled = (velocity * .12f).coerceIn(-limitPx * 18f, limitPx * 18f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeEdgeBounce.kt:153 | 范围前提 | `displacementPx = x.toFloat().coerceIn(-limitPx, limitPx)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeEdgeBounce.kt:188 | 协程所有权 | `val scope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeEdgeBounce.kt:263 | 资源生命周期 | `DisposableEffect(bounce) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeEdgeBounce.kt:264 | 资源生命周期 | `onDispose { jobs.job?.cancel(); jobs.job = null; bounce.reset() }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningCurve.kt:113 | 范围前提 | `val selection = selectedDate.coerceIn(firstDate, today)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningCurve.kt:160 | 范围前提 | `derivedStateOf { viewportState.value?.dayAt(centerX)?.roundToInt()?.coerceIn(dates) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningCurve.kt:165 | 范围前提 | `val first = floor(it.dayAt(0f) + .5f).toInt().coerceIn(dates)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningCurve.kt:166 | 范围前提 | `val last = ceil(it.dayAt(width.toFloat()) - .5f).toInt().coerceIn(dates)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningCurve.kt:179 | 范围前提 | `val from = (selectedOffset - 3).coerceIn(dates)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningCurve.kt:180 | 范围前提 | `val to = (selectedOffset + 3).coerceIn(dates)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningCurve.kt:200 | 范围前提 | `firstWeek.plusDays(readOffset.coerceIn(dates).toLong())` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningCurve.kt:206 | 范围前提 | `if (followsCenter) .5f else (viewportState.value?.xFor(pickedOffset)?.div(width) ?: .5f).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningCurve.kt:308 | 范围前提 | `dayAt = { x -> viewportState.value?.dayAt(x)?.coerceIn(firstDayOffset.toFloat(), lastDayOffset.toFloat()) },` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningCurve.kt:332 | 索引前提 | `val selectedMs = values[readDate] ?: if (YearMonth.from(readDate) in coveredMonths) 0L else null` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningCurve.kt:381 | 范围前提 | `currentSelect(units[(up.position.x / size.width * units.size).toInt().coerceIn(units.indices)])` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningCurve.kt:385 | 索引前提 | `SongChromeNavigationLens(selectedIndex = unit.ordinal, items = items, onSelect = { onSelect(units[it]) },` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningCurve.kt:388 | 索引前提 | `itemTestTag = { "home_curve_unit_${units[it].name.lowercase()}" }, itemContent = { index, color ->` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningCurve.kt:389 | 索引前提 | `Text(units[index].label, color = color, fontSize = 11.sp, fontWeight = FontWeight.Medium,` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningCurve.kt:428 | 索引前提 | `yPositions[index] = homeCurveY(value, baseline, span, scale)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningCurve.kt:430 | 索引前提 | `for (index in yPositions.indices) slopes[index] = homeCurveSlope(yPositions, index)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningCurve.kt:443 | 索引前提 | `if (x in 0f..size.width) drawCircle(primary, 1.3.dp.toPx(), Offset(x, yPositions[previous]))` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningCurve.kt:459 | 索引前提 | `val y = yPositions[index]` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningCurve.kt:465 | 索引前提 | `} else trace.cubicTo(xAt(previous) + pitch / 3f, yPositions[previous] + slopes[previous] / 3f,` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningCurve.kt:466 | 索引前提 | `xAt(index) - pitch / 3f, y - slopes[index] / 3f, xAt(index), y)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningCurve.kt:478 | 索引前提 | `val amount = samples[index + 2]?.let { "${format.format(it / unit.millis)}${unit.label}" } ?: "正在读取"` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningCurve.kt:503 | 范围前提 | `val markerX = (fraction() * size.width).coerceIn(0f, size.width)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningCurve.kt:517 | 索引前提 | `for (index in values.indices) values[index] = homeCurveY(neighbours[index], baseline, span, scale)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningCurve.kt:567 | 索引前提 | `for (index in neighbours.indices) neighbours[index] = sample(segment + index - 1)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningCurve.kt:580 | 索引前提 | `): Long? = if (date in first..today) values[date] ?: if (YearMonth.from(date) in coveredMonths) 0L else null else null` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningCurve.kt:583 | 范围前提 | `value?.let { baseline - span * (it.toFloat() / scale).coerceIn(0f, 1f) } ?: Float.NaN` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningCurve.kt:586 | 索引前提 | `val y = samples[index]` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningReadModel.kt:47 | 主线程/线程切换 | `@MainThread` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningReadModel.kt:55 | 索引前提 | `pages[request]?.let { return it }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningReadModel.kt:58 | 索引前提 | `pages[request] = page` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningReadModel.kt:87 | 索引前提 | `val entry = cache[month]` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningReadModel.kt:94 | 索引前提 | `while (index < pending.size && pending[index] == pending[index - 1].plusMonths(1)) index++` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningReadModel.kt:96 | 索引前提 | `read(pending[start], pending[index - 1]).groupBy { YearMonth.from(it.date) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningReadModel.kt:103 | 索引前提 | `val month = pending[position]` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningReadModel.kt:104 | 索引前提 | `loaded[month] = Month(change, today, days[month].orEmpty())` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningReadModel.kt:110 | 索引前提 | `cache[month] = entry` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningReadModel.kt:126 | 主线程/线程切换 | `@MainThread` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningWall.kt:301 | 范围前提 | `.coerceIn(firstMonth, YearMonth.from(today))` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningWall.kt:359 | 前置条件/失败分支 | `page = viewModel.dayCovers(date, currentCoverChange, checkNotNull(page.nextOffset))` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningWallSongGallery.kt:117 | 索引前提 | `val from = previous[key] ?: 0f` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningWallSongGallery.kt:119 | 范围前提 | `return if (from == to) from else lerp(from, to, progress.value.coerceIn(0f, 1f))` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningWallSongGallery.kt:123 | 范围前提 | `val fraction = progress.value.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningWallSongGallery.kt:270 | 范围前提 | `alpha = ((rowFocus.weight(song.key) - .66f) / .31f).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningWallSongGallery.kt:281 | 索引前提 | `row.forEachIndexed { i, song -> rowWeights[i] = rowFocus.weight(song.key) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningWallSongGallery.kt:285 | 索引前提 | `val sourceRow = rowIndexBySong[key] ?: continue` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningWallSongGallery.kt:286 | 索引前提 | `if (sourceRow != index) neighbors.add(WallSongRowFocus(rows[sourceRow].size, weight))` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningWallSongGallery.kt:291 | 索引前提 | `val bounds = frame.tiles[i]` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningWallSongGallery.kt:296 | 索引前提 | `val bounds = frame.tiles[i]` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningWallSongGallery.kt:334 | 范围前提 | `spacing = gap.coerceIn(0, ((width - WallSongColumns) / (WallSongColumns - 1)).coerceAtLeast(0))` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningWallSongGallery.kt:348 | 索引前提 | `expandedFrames[selected] ?: buildExpanded(selected).also { expandedFrames[selected] = it }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningWallSongGallery.kt:362 | 索引前提 | `result[index] = IntRect(x, top, x + width, bottom)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningWallSongGallery.kt:401 | 索引前提 | `}).also { if (sourceCount in smallFrames.indices) smallFrames[sourceCount] = it }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningWallSongGallery.kt:406 | 索引前提 | `val tile = frame.tiles[index]` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningWallSongGallery.kt:407 | 索引前提 | `left[index] += amount * tile.left` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningWallSongGallery.kt:408 | 索引前提 | `top[index] += amount * tile.top` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningWallSongGallery.kt:409 | 索引前提 | `right[index] += amount * tile.right` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningWallSongGallery.kt:410 | 索引前提 | `bottom[index] += amount * tile.bottom` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningWallSongGallery.kt:429 | 索引前提 | `val tile = compact.tiles[index]` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningWallSongGallery.kt:430 | 索引前提 | `left[index] = tile.left * compactAmount` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningWallSongGallery.kt:431 | 索引前提 | `top[index] = tile.top * compactAmount` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningWallSongGallery.kt:432 | 索引前提 | `right[index] = tile.right * compactAmount` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningWallSongGallery.kt:433 | 索引前提 | `bottom[index] = tile.bottom * compactAmount` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningWallSongGallery.kt:453 | 索引前提 | `for (index in 0 until count) bounds[index] = Rect(left[index], top[index], right[index], bottom[index])` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningWallSongGallery.kt:456 | 索引前提 | `val fit = wallCoverSeparation(bounds[i], bounds[j], spacing)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningWallSongGallery.kt:457 | 索引前提 | `scales[i] = minOf(scales[i], fit)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningWallSongGallery.kt:458 | 索引前提 | `scales[j] = minOf(scales[j], fit)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningWallSongGallery.kt:461 | 索引前提 | `val rect = bounds[index]` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningWallSongGallery.kt:462 | 索引前提 | `val inset = (1f - scales[index]) / 2f` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeListeningWallSongGallery.kt:488 | 范围前提 | `return maxOf(horizontal, vertical).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeModuleTray.kt:159 | 范围前提 | `val dampingDecay = -ln((targetReboundPx / sheetHeightPx.coerceAtLeast(1f)).coerceIn(.02f, .14f))` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeModuleTray.kt:181 | 资源生命周期 | `DisposableEffect(Unit) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeModuleTray.kt:182 | 资源生命周期 | `onDispose { clearDrag() }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeModuleTray.kt:188 | 范围前提 | `retreatOnClose = retreat.value.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeModuleTray.kt:203 | 范围前提 | `fun retreatOffset() = (retreatOnClose ?: retreat.value.coerceIn(0f, 1f)) * bodyHeightPx` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeModuleTray.kt:231 | 范围前提 | `alpha = reveal.value.coerceIn(0f, 1f) * if (lifted) .09f else .30f` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeModuleTray.kt:238 | 范围前提 | `LocalGlassReveal provides { reveal.value.coerceIn(0f, 1f) },` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeModuleTray.kt:256 | 范围前提 | `standaloneMenuProgress = if (motion.spatialMotionEnabled) ({ reveal.value.coerceIn(0f, 1f) }) else null)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeModuleTray.kt:339 | 前置条件/失败分支 | `} else checkNotNull(drag).bounds()` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeRecentPlaybackCard.kt:120 | 索引前提 | `val recent = entries[index]` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeRecentPlaybackCard.kt:182 | 范围前提 | `.graphicsLayer { alpha = ((visibleFraction() - .78f) / .22f).coerceIn(0f, 1f) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeScreen.kt:247 | 索引前提 | `val failure = navidromeErrors[kind]` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeScreen.kt:248 | 索引前提 | `val loaded = navidromeRecommendations[kind]` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeScreen.kt:304 | 索引前提 | `val contentReady = dataReady && homeModuleOrder != null && initialArtwork.all { settledArtwork[it] == true }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeScreen.kt:310 | 索引前提 | `settledArtwork[uri] = true` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeScreen.kt:355 | 范围前提 | `selected.coerceIn(earliestBrowsableJournalMonth(today).atDay(1), today)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeScreen.kt:373 | 资源生命周期 | `DisposableEffect(trayOpen, isPageActive) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeScreen.kt:376 | 资源生命周期 | `onDispose { if (exposed) trayVisibilityChanged(false) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeScreen.kt:410 | 索引前提 | `val heights = visibleModules.map { moduleHeights[it] ?: 0 }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeScreen.kt:447 | 索引前提 | `visibleModules.map { candidate -> moduleHeights[candidate] ?: 0 }, moduleSpacing)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeScreen.kt:465 | 范围前提 | `val scrollTarget = (homeScrollState.value + revealDelta.roundToInt()).coerceIn(0, homeScrollState.maxValue)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeScreen.kt:725 | 索引前提 | `moduleHeights[module] = coordinates.size.height` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeScreen.kt:757 | 范围前提 | `val rebound = (-progress).coerceIn(0f, .12f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeScreen.kt:1048 | 范围前提 | `val bgSidePx = with(LocalDensity.current) { (recommendationCardHeight * 2).roundToPx() }.coerceIn(256, 600)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeViewModel.kt:106 | 索引前提 | `stored.songs.indices.all { index -> stored.songs[index].stableKey == recent.songs[index].stableKey }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeViewModel.kt:322 | 范围前提 | `val index = session.index.coerceIn(0, (session.songIds.size - 1).coerceAtLeast(0))` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeViewModel.kt:731 | 前置条件/失败分支 | `error("推荐歌曲来源已变化，请刷新后重试")` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeViewModel.kt:734 | 前置条件/失败分支 | `?: error("这个推荐暂无可播放歌曲")` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeViewModel.kt:735 | 索引前提 | `val resolution = remoteMusicRepository.resolvePlayback(songs[index])` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeViewModel.kt:741 | 前置条件/失败分支 | `val playable = resolution.song ?: error(resolution.message ?: "这首歌暂时无法播放")` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeViewModel.kt:742 | 前置条件/失败分支 | `check(playable.stableKey == songs[index].stableKey) { "歌曲信息已变化，请重试" }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeViewModel.kt:742 | 索引前提 | `check(playable.stableKey == songs[index].stableKey) { "歌曲信息已变化，请重试" }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeViewModel.kt:799 | 索引前提 | `ids.mapNotNull { byId[it] }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeViewModel.kt:802 | 范围前提 | `val startIndex = requestedIndex.coerceIn(base.indices)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeViewModel.kt:805 | 索引前提 | `val playable = remoteMusicRepository.resolvePlayback(base[startIndex]).song ?: return` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/HomeViewModel.kt:806 | 索引前提 | `if (!stillCurrent() \|\| playable.stableKey != base[startIndex].stableKey) return` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ImmersiveEntryCard.kt:51 | 资源生命周期 | `DisposableEffect(lifecycle) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ImmersiveEntryCard.kt:56 | 资源生命周期 | `onDispose { lifecycle.removeObserver(observer) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ImmersiveEntryCard.kt:160 | 范围前提 | `val clamped = if (breath.isFinite()) breath.coerceIn(0f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ImmersiveEntryCard.kt:161 | 范围前提 | `val bucket = kotlin.math.round(clamped * 10f).toInt().coerceIn(0, 10)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ImmersiveEntryCard.kt:162 | 索引前提 | `return moonGlows[bucket] ?: run {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ImmersiveEntryCard.kt:165 | 索引前提 | `.also { moonGlows[bucket] = it }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ListeningCardPalette.kt:57 | 范围前提 | `val backgroundSaturation = (sourceSaturation * 0.42f).coerceIn(0.10f, 0.24f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ListeningCardPalette.kt:68 | 范围前提 | `saturation = (sourceSaturation * 0.82f).coerceIn(0.24f, 0.46f),` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ListeningCardPalette.kt:138 | 范围前提 | `val r = red.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ListeningCardPalette.kt:139 | 范围前提 | `val g = green.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ListeningCardPalette.kt:140 | 范围前提 | `val b = blue.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ListeningCardPalette.kt:161 | 范围前提 | `val safeSaturation = saturation.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ListeningCardPalette.kt:162 | 范围前提 | `val safeValue = value.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ListeningCardPalette.kt:201 | 范围前提 | `val t = fraction.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/ListeningWallReplayDialog.kt:163 | 范围前提 | `val lift = sin(PI * checkProgress.value.coerceIn(0f, 1f)).toFloat()` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/MusicArchiveViewModel.kt:258 | 索引前提 | `if (date > current.today \|\| dailyJobs[date]?.isActive == true) return` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/MusicArchiveViewModel.kt:259 | 索引前提 | `val previous = current.dailyTracks[date]` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/MusicArchiveViewModel.kt:260 | 索引前提 | `if (!more && dailyLoadedRevision[date] == current.dailyRevision && date !in current.dailyErrors) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/MusicArchiveViewModel.kt:265 | 索引前提 | `if (more && dailyLoadedRevision[date] != current.dailyRevision) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/MusicArchiveViewModel.kt:272 | 索引前提 | `dailyJobs[date] = viewModelScope.launch {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/MusicArchiveViewModel.kt:287 | 前置条件/失败分支 | `offset = checkNotNull(page.nextOffset),` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/MusicArchiveViewModel.kt:298 | 索引前提 | `dailyLoadedRevision[date] = revision` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/MusicTimeArchiveScreen.kt:76 | 资源生命周期 | `DisposableEffect(slot, historyViewModel) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/MusicTimeArchiveScreen.kt:78 | 资源生命周期 | `onDispose { slot.quietReplayGeneration = null }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/MusicTimeArchiveScreen.kt:109 | 资源生命周期 | `DisposableEffect(listeningWall) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/MusicTimeArchiveScreen.kt:110 | 资源生命周期 | `onDispose { listeningWall.cancelOwnReplay() }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/MusicTimeArchiveScreen.kt:174 | 资源生命周期 | `DisposableEffect(viewModel, historyViewModel) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/MusicTimeArchiveScreen.kt:175 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/RecommendationMosaicCache.kt:87 | 前置条件/失败分支 | `require(key.matches(Regex("[a-f0-9]{64}")))` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/RecommendationMosaicCache.kt:91 | 主线程/线程切换 | `suspend fun restore(context: Context, key: String, width: Int, height: Int): File? = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/RecommendationMosaicCache.kt:106 | 主线程/线程切换 | `withContext(Dispatchers.IO) { writes.withLock {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/RecommendationMosaicCache.kt:131 | 主线程/线程切换 | `withContext(Dispatchers.Default) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/RecommendationMosaicCache.kt:139 | 前置条件/失败分支 | `val bitmap = checkNotNull(original)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/RecommendationMosaicCache.kt:141 | 前置条件/失败分支 | `checkNotNull(bitmap.copy(Bitmap.Config.ARGB_8888, false)) else bitmap` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/RecommendationMosaicCache.kt:155 | 资源生命周期 | `if (software !== bitmap) software.recycle()` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/RecommendationMosaicCache.kt:159 | 前置条件/失败分支 | `check(target.parentFile?.mkdirs() == true \|\| target.parentFile?.isDirectory == true)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/RecommendationMosaicCache.kt:160 | 前置条件/失败分支 | `temporary.outputStream().use { check(checkNotNull(composed).compress(Bitmap.CompressFormat.PNG, 100, it)) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/RecommendationMosaicCache.kt:162 | 前置条件/失败分支 | `check(temporary.renameTo(target))` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/RecommendationMosaicCache.kt:163 | 非空断言 | `prune(target.parentFile!!, target)` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/RecommendationMosaicCache.kt:166 | 资源生命周期 | `composed?.recycle()` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/RecommendationMosaicCache.kt:171 | 主线程/线程切换 | `suspend fun invalidate(context: Context, key: String) = withContext(Dispatchers.IO) { file(context, key).delete() }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/RetainedDailyCdSceneHost.kt:60 | 资源生命周期 | `lease.release()` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/RetainedDailyCdSceneHost.kt:64 | 资源生命周期 | `currentLease?.release()` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/RetainedDailyCdSceneHost.kt:115 | 资源生命周期 | `DisposableEffect(retainer, scene) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/RetainedDailyCdSceneHost.kt:116 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/RetainedDailyCdSceneHost.kt:136 | 资源生命周期 | `DisposableEffect(scene, retainedView) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/RetainedDailyCdSceneHost.kt:137 | 资源生命周期 | `onDispose { scene.forget(retainedView) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/RetainedDailyCdSceneHost.kt:153 | 范围前提 | `val width = viewport.width.coerceIn(1, constraints.maxWidth.coerceAtLeast(1))` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/RetainedDailyCdSceneHost.kt:154 | 范围前提 | `val height = viewport.height.coerceIn(1, constraints.maxHeight.coerceAtLeast(1))` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/RetainedDailyCdSceneHost.kt:177 | 资源生命周期 | `DisposableEffect(host, lease) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/home/RetainedDailyCdSceneHost.kt:180 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveScreen.kt:121 | 范围前提 | `if (!position.isFinite() \|\| count <= 1) 0f else position.coerceIn(0f, (count - 1).toFloat())` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveScreen.kt:136 | 范围前提 | `val inset = bottomInset.takeIf { it.isFinite() }?.coerceIn(0f, height) ?: 0f` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveScreen.kt:176 | 资源生命周期 | `DisposableEffect(activity) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveScreen.kt:181 | 资源生命周期 | `onDispose { activity?.lifecycle?.removeObserver(observer) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveScreen.kt:185 | 资源生命周期 | `DisposableEffect(lifecycleOwner) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveScreen.kt:191 | 资源生命周期 | `onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveScreen.kt:201 | 资源生命周期 | `DisposableEffect(resumed, viewModel) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveScreen.kt:203 | 资源生命周期 | `onDispose { viewModel.setForeground(false) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveScreen.kt:206 | 资源生命周期 | `DisposableEffect(active, viewModel) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveScreen.kt:208 | 资源生命周期 | `onDispose { viewModel.setActive(false) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveScreen.kt:210 | 资源生命周期 | `DisposableEffect(Unit) { onDispose { interactionCallback(false) } }` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveScreen.kt:211 | 资源生命周期 | `DisposableEffect(active, context) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveScreen.kt:217 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveScreen.kt:245 | 协程所有权 | `val shelfMotionScope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveScreen.kt:254 | 资源生命周期 | `DisposableEffect(shelfMotion) { onDispose { shelfMotion.dispose() } }` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveScreen.kt:405 | 范围前提 | `.graphicsLayer { alpha = 1f - detailRevealState.value.coerceIn(0f, 1f) },` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveScreen.kt:657 | 资源生命周期 | `onRelease = { it.release() },` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveScreen.kt:713 | 资源生命周期 | `DisposableEffect(lease) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveScreen.kt:714 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveScreen.kt:715 | 资源生命周期 | `if (lease.isCurrent) { publishBounds(null); lock(false); lease.release() }` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveScreen.kt:732 | 资源生命周期 | `if (lease.isCurrent) { publishBounds(null); lock(false); lease.release() }` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveScreen.kt:898 | 范围前提 | `((info.offset + info.size / 2f - center) / (layout.viewportSize.height * 0.5f)).coerceIn(-1f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveScreen.kt:983 | 主线程/线程切换 | `withContext(Dispatchers.Default) { (result as? SuccessResult)?.image?.asDrawable(context.resources)?.toBitmap() }` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveScreen.kt:993 | 索引前提 | `if (left in window.indices) add(window[left])` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveScreen.kt:996 | 索引前提 | `if (right in window.indices) add(window[right])` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveUiHelpers.kt:79 | 范围前提 | `val light = emphasis.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveUiHelpers.kt:100 | 前置条件/失败分支 | `require(playlistKey.isNotBlank())` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveUiHelpers.kt:101 | 前置条件/失败分支 | `require(artworkUri.isNotBlank())` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveUiHelpers.kt:102 | 前置条件/失败分支 | `require(requestSize > 0)` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveUiHelpers.kt:116 | 前置条件/失败分支 | `init { require(capacity in 1..7) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveUiHelpers.kt:121 | 索引前提 | `fun matching(identity: StageArtworkIdentity): T? = _entries.value[identity]?.takeIf(isUsable)` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveUiHelpers.kt:131 | 索引前提 | `next[identity] = loaded` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveViewModel.kt:91 | 索引前提 | `val matches = catalog.indices.filter { catalog[it].source == source && catalog[it].title == queueLabel && queueLabel.isNotBlank() }` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveViewModel.kt:153 | 前置条件/失败分支 | `else -> error("Unsupported analysis source")` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveViewModel.kt:254 | 索引前提 | `remote[source]?.takeIf { it.accountId == users[source] }?.playlists.orEmpty()` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveViewModel.kt:282 | 索引前提 | `remoteCatalog.update { cache -> cache.filter { (source, entry) -> entry.accountId == users[source] } }` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveViewModel.kt:291 | 索引前提 | `else platforms.playlistCatalog.value[source].orEmpty().map { platformPlaylist(it, accountId) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveViewModel.kt:292 | 索引前提 | `if (accounts.value[source] == accountId) remoteCatalog.update { existing ->` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveViewModel.kt:293 | 索引前提 | `if (existing[source]?.accountId == accountId) existing` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveViewModel.kt:312 | 索引前提 | `remoteCatalog.update { cached -> cached.filter { (source, entry) -> entry.accountId == request.users[source] } }` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveViewModel.kt:342 | 索引前提 | `(builtin == null \|\| source == builtin) && !request.users[source].isNullOrBlank() &&` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveViewModel.kt:343 | 索引前提 | `stageCatalogNeedsRefresh(SystemClock.elapsedRealtime(), remoteCatalog.value[source]?.loadedAtMs)` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveViewModel.kt:357 | 索引前提 | `if (accounts.value[source] == accountId) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveViewModel.kt:370 | 索引前提 | `if (entry.accountId != users[source]) entry else entry.copy(playlists =` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveViewModel.kt:372 | 索引前提 | `else p[source].orEmpty().filter { it.source == source }.map { platformPlaylist(it, entry.accountId) })` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveViewModel.kt:409 | 索引前提 | `else -> remoteCatalog.value[source]?.takeIf { it.accountId == accounts.value[source] }` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveViewModel.kt:425 | 索引前提 | `val current = remoteCatalog.value[source]?.takeIf { it.accountId == accounts.value[source] } ?: continue` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/ImmersiveViewModel.kt:430 | 索引前提 | `else platforms.playlistCatalog.value[source].orEmpty().firstOrNull { it.id == confirmed.platform?.id && it.source == source }` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/StageShelfMotion.kt:27 | 范围前提 | `else (physicalVelocity.coerceIn(-8f, 8f).toDouble() * motion.systemDurationScale)` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/StageShelfMotion.kt:28 | 范围前提 | `.coerceIn(-Float.MAX_VALUE.toDouble(), Float.MAX_VALUE.toDouble()).toFloat()` |
| app/src/main/java/com/songguomusic/app/ui/screens/immersive/StageShelfMotion.kt:52 | 范围前提 | `else ((position - this.position) * (1000.0 / elapsed)).coerceIn(-8.0, 8.0).toFloat()` |
| app/src/main/java/com/songguomusic/app/ui/screens/library/LibraryScreen.kt:125 | 前置条件/失败分支 | `val album = requireNotNull(drillAlbum)` |
| app/src/main/java/com/songguomusic/app/ui/screens/library/LibraryScreen.kt:147 | 前置条件/失败分支 | `val artist = requireNotNull(drillArtist)` |
| app/src/main/java/com/songguomusic/app/ui/screens/library/LibraryScreen.kt:405 | 索引前提 | `items(songs.size, key = { songs[it].id }, contentType = { "library_song" }) { index ->` |
| app/src/main/java/com/songguomusic/app/ui/screens/library/LibraryScreen.kt:406 | 索引前提 | `val song = songs[index]` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/HomeAccountsPlacement.kt:64 | 范围前提 | `val width = preferredWidth.coerceIn(1, safeBounds.width)` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/HomeAccountsPlacement.kt:96 | 范围前提 | `val safeLeft = (safeInsets.getLeft(this, layoutDirection) + horizontalEdge).coerceIn(0, width - 1)` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/HomeAccountsPlacement.kt:98 | 范围前提 | `.coerceIn(safeLeft + 1, width)` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/HomeAccountsPlacement.kt:99 | 范围前提 | `val safeTop = (safeInsets.getTop(this) + verticalEdge).coerceIn(0, height - 1)` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/HomeAccountsPlacement.kt:100 | 范围前提 | `val safeBottom = (height - safeInsets.getBottom(this) - verticalEdge).coerceIn(safeTop + 1, height)` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/HomeAccountsPopup.kt:199 | 资源生命周期 | `if (shared == null) DisposableEffect(panel) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/HomeAccountsPopup.kt:201 | 资源生命周期 | `onDispose { latestPanelObserver?.invoke(null) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/HomeAccountsPopup.kt:226 | 资源生命周期 | `DisposableEffect(viewModel) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/HomeAccountsPopup.kt:227 | 资源生命周期 | `onDispose { activeTransfer?.complete(); latestCleanup() }` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/HomeAccountsPopup.kt:307 | 资源生命周期 | `DisposableEffect(dialogWindow, activeTransfer != null) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/HomeAccountsPopup.kt:313 | 资源生命周期 | `onDispose { if (added != 0) dialogWindow?.clearFlags(added) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/LibraryCollectionsViewModel.kt:108 | 主线程/线程切换 | `val collected = withContext(Dispatchers.Default) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/LibraryCollectionsViewModel.kt:118 | 前置条件/失败分支 | `check(seenOffsets.add(offset)) { "目录分页重复，请重试" }` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/LibraryCollectionsViewModel.kt:125 | 前置条件/失败分支 | `check(accumulated.rawRowCount < 20_000) { "目录较大，已显示前 20000 项" }` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/LibraryEdgeBounceViewport.kt:43 | 索引前提 | `* The caller disables only its LazyColumn's native overscroll when [content] receives false;` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/LibraryEdgeBounceViewport.kt:61 | 协程所有权 | `val scope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/LibraryEdgeBounceViewport.kt:148 | 资源生命周期 | `DisposableEffect(bounce) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/LibraryEdgeBounceViewport.kt:149 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/LibraryHelpers.kt:98 | 主线程/线程切换 | `withContext(Dispatchers.Default) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/LibraryHelpers.kt:111 | 主线程/线程切换 | `withContext(Dispatchers.Default) { entries.toList() }` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/LibraryHelpers.kt:114 | 主线程/线程切换 | `withContext(Dispatchers.Default) { records.values.toList() }` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/LibraryHelpers.kt:157 | 范围前提 | `(38.dp - labelHeight.toDp()).coerceIn(12.dp, 19.dp)` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/LibraryHelpers.kt:162 | 索引前提 | `onSelect = { onSelect(categories[it]) },` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/LibraryHelpers.kt:169 | 索引前提 | `itemTestTag = { "library_category_${categories[it].name}" },` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/LibraryHelpers.kt:171 | 索引前提 | `val category = categories[index]` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/LibraryHelpers.kt:289 | 范围前提 | `24f * progress.coerceIn(-.16f, 1.4f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/LibraryHelpers.kt:328 | 范围前提 | `alpha = (fraction * 2.7f).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/LibraryHelpers.kt:329 | 范围前提 | `scaleX = .78f + .22f * fraction.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/LibraryHelpers.kt:334 | 范围前提 | `val progress = state.distanceFraction.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/LibraryPlaylistCreation.kt:175 | 资源生命周期 | `DisposableEffect(state) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/LibraryPlaylistCreation.kt:177 | 资源生命周期 | `onDispose { unregister() }` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/LibraryPlaylistCreation.kt:195 | 前置条件/失败分支 | `val slot = requireNotNull(LocalRootCardSlotBridge.current)` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/MineDialogs.kt:187 | 主线程/线程切换 | `val bitmap = withContext(Dispatchers.Default) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/MineDialogs.kt:271 | 资源生命周期 | `DisposableEffect(slot, source) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/MineDialogs.kt:273 | 资源生命周期 | `onDispose { release?.invoke() }` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/MineViewModel.kt:274 | 索引前提 | `platformRefreshJobs[source]?.cancel()` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/MineViewModel.kt:275 | 索引前提 | `platformProfileJobs[source]?.cancel()` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/MineViewModel.kt:413 | 前置条件/失败分支 | `refreshPlatformPlaylists(checkNotNull(work.catalog), forceRefresh = false, refreshProfile = false)` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/MineViewModel.kt:415 | 前置条件/失败分支 | `refreshPlatformProfile(checkNotNull(work.profile))` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/MineViewModel.kt:424 | 前置条件/失败分支 | `else -> error("Unsupported account refresh source")` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/MineViewModel.kt:444 | 前置条件/失败分支 | `error("${source.displayName}暂不支持在应用内创建歌单")` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/MineViewModel.kt:561 | 范围前提 | `delay(Duration.between(now, nextDay).toMillis().coerceIn(1L, 20 * 60_000L))` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/MineViewModel.kt:588 | 前置条件/失败分支 | `when (val result = runCatching { platformQrLoginRepository.check(ticket) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/MineViewModel.kt:678 | 索引前提 | `if (platformProfileJobs[source]?.isActive == true) return` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/MineViewModel.kt:679 | 索引前提 | `platformProfileJobs[source] = viewModelScope.launch {` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/MineViewModel.kt:687 | 索引前提 | `if (!forceRefresh && platformRefreshJobs[source]?.isActive == true) return` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/MineViewModel.kt:688 | 索引前提 | `val generation = (platformRefreshGenerations[source] ?: 0L) + 1L` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/MineViewModel.kt:689 | 索引前提 | `platformRefreshGenerations[source] = generation` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/MineViewModel.kt:690 | 索引前提 | `platformRefreshJobs[source]?.cancel()` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/MineViewModel.kt:691 | 索引前提 | `platformRefreshJobs[source] = viewModelScope.launch {` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/MineViewModel.kt:708 | 索引前提 | `if (platformRefreshGenerations[source] == generation) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/ModularMineScreen.kt:167 | 协程所有权 | `val coroutineScope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/MusicLibraryModels.kt:229 | 索引前提 | `val session = platformSessions[source]` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/MusicLibraryModels.kt:237 | 索引前提 | `playlistCount = platformPlaylistCounts[source] ?: 0,` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/MusicLibraryModels.kt:305 | 索引前提 | `if (platformSessions[source]?.loggedIn != true) return@forEach` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/MusicLibraryModels.kt:306 | 索引前提 | `platformPlaylists[source].orEmpty().forEach { playlist ->` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/MusicSourceSwitcher.kt:177 | 资源生命周期 | `DisposableEffect(onboardingAnchors, complete, enabled) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/MusicSourceSwitcher.kt:179 | 资源生命周期 | `onDispose { onboardingAnchors.accountSheetExpanded.value = false }` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/MusicSourceSwitcher.kt:244 | 范围前提 | `swipeProgress = (listPull.distance / swipeThreshold).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/MusicSourceSwitcher.kt:258 | 范围前提 | `swipeProgress = (listPull.distance / swipeThreshold).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/MusicSourceSwitcher.kt:314 | 资源生命周期 | `DisposableEffect(viewModel, pluginViewModel) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/MusicSourceSwitcher.kt:315 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/MusicSourceSwitcher.kt:370 | 范围前提 | `onProgress = { swipeProgress = (-it).coerceIn(0f, 1f) },` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/MusicSourceSwitcher.kt:377 | 范围前提 | `(maxHeight - with(density) { headerHeight.toDp() }).coerceIn(0.dp, 430.dp)` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/MusicSourceSwitcher.kt:383 | 范围前提 | `onProgress = { swipeProgress = it.coerceIn(0f, 1f) },` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/MusicSourceSwitcherViewModel.kt:106 | 前置条件/失败分支 | `val plugin = plugins.value.firstOrNull { it.manifest.id == id } ?: error("音源插件已移除")` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/UnifiedPlaylistSection.kt:149 | 范围前提 | `val actionWidth = ((maxWidth - gap - 8.dp) / slots).coerceIn(0.dp, PageHeaderMetrics.TouchSize)` |
| app/src/main/java/com/songguomusic/app/ui/screens/mine/UnifiedPlaylistSection.kt:231 | 范围前提 | `val lift = if (dragging) com.songguomusic.app.ui.components.LocalRowLiftProgress.current().coerceIn(0f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/ImmersivePlaybackCard.kt:207 | 范围前提 | `anchor.copy(radius = (localRadius * scale).coerceIn(0f, anchor.bounds.size.minDimension / 2f),` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/ImmersivePlaybackCard.kt:218 | 资源生命周期 | `DisposableEffect(surfaceSource, queueSourceKey) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/ImmersivePlaybackCard.kt:221 | 资源生命周期 | `onDispose { surfaceSource.unregisterReturnTarget(queueSourceToken) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/ImmersivePlaybackCard.kt:223 | 资源生命周期 | `DisposableEffect(queueTrack, queueBarVisual) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/ImmersivePlaybackCard.kt:224 | 资源生命周期 | `onDispose { queueTrack?.clearSource(queueBarVisual) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/ImmersivePlaybackCard.kt:412 | 索引前提 | `this[PlayerCoverSharpHiddenKey] = sharpArtworkHidden` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/ImmersivePlaybackCard.kt:413 | 索引前提 | `this[PlayerCoverCornerRadiiKey] = compactRadii` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/ImmersivePlaybackCard.kt:414 | 索引前提 | `artworkBounds?.let { this[PlayerCoverBoundsKey] = it }` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/ImmersivePlaybackCard.kt:415 | 索引前提 | `song?.albumArtUri?.let { this[PlayerCoverUriKey] = it.toString() }` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/KugouSongCommentsSheet.kt:130 | 索引前提 | `if (state.value.songKey != song.kugouCommentsKey() \|\| floorJobs[commentId]?.isActive == true) return` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/KugouSongCommentsSheet.kt:131 | 索引前提 | `val entry = entries[commentId] ?: return` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/KugouSongCommentsSheet.kt:132 | 索引前提 | `val current = state.value.replyThreads[commentId]` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/KugouSongCommentsSheet.kt:145 | 索引前提 | `state.value.replyThreads[ownerId]?.replies?.firstOrNull { it.id == replyId }` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/KugouSongCommentsSheet.kt:230 | 索引前提 | `floorJobs[id]?.cancel()` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/KugouSongCommentsSheet.kt:231 | 索引前提 | `val before = state.value.replyThreads[id] ?: NeteaseCommentRepliesUiState(commentId = id)` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/KugouSongCommentsSheet.kt:233 | 索引前提 | `floorJobs[id] = viewModelScope.launch {` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/KugouSongCommentsSheet.kt:271 | 索引前提 | `val entry = entries[commentId] ?: return` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NeteaseCommentFeedCache.kt:37 | 索引前提 | `return feeds[sort]?.copy(` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NeteaseCommentFeedCache.kt:53 | 索引前提 | `feeds[sort] = transform(feeds.getValue(sort)).asStableCommentFeed()` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NowPlayingScreen.kt:469 | 范围前提 | `(songInformationTopPx / playerRootHeightPx).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NowPlayingScreen.kt:570 | 索引前提 | `this[NowPlayingArtworkIdentityKey] = NowPlayingArtworkIdentity(` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NowPlayingScreen.kt:594 | 范围前提 | `alpha = 1f - homeBackgroundProgress.value.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NowPlayingScreen.kt:852 | 范围前提 | `clipRect(bottom = limit.coerceIn(0f, size.height)) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NowPlayingScreen.kt:1707 | 范围前提 | `val shown = if (isDragging && durationKnown) dragValue.coerceIn(0f, maxValue)` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NowPlayingScreen.kt:1708 | 范围前提 | `else if (durationKnown) positionMs.toFloat().coerceIn(0f, maxValue)` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NowPlayingScreen.kt:1777 | 范围前提 | `val fraction = (value / safeMax).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NowPlayingScreen.kt:1836 | 范围前提 | `progressBarRangeInfo = androidx.compose.ui.semantics.ProgressBarRangeInfo(value.coerceIn(0f, safeMax), 0f..safeMax)` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NowPlayingScreen.kt:1837 | 范围前提 | `setProgress { next -> startDrag(); changeValue(next.coerceIn(0f, safeMax)); commit(); true }` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NowPlayingScreen.kt:1864 | 范围前提 | `val target = (offset.x / size.width * safeMax).coerceIn(0f, safeMax)` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NowPlayingScreen.kt:1880 | 范围前提 | `val clamped = rawX.coerceIn(0f, size.width.toFloat())` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NowPlayingScreen.kt:1882 | 范围前提 | `val edgeRatio = (abs(over) / (48f * sliderDensity.density)).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NowPlayingScreen.kt:1889 | 范围前提 | `val next = (clamped / size.width * safeMax).coerceIn(0f, safeMax)` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NowPlayingScreen.kt:1937 | 范围前提 | `val lift = handle.value.coerceIn(0f, 1.15f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NowPlayingScreen.kt:1938 | 范围前提 | `val trackHeight = (5f + 3.5f * lift.coerceIn(0f, 1f)).dp.toPx()` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NowPlayingScreen.kt:1940 | 范围前提 | `if (stableLensParameters == null) drawSeekHandleLens(fraction, lift.coerceIn(0f, 1f), materialMode, grab, fallbackLensCache)` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NowPlayingScreen.kt:1946 | 范围前提 | `grab.paintedCenterX = grab.logicalX.coerceIn(grab.halfWidth, (size.width - grab.halfWidth).coerceAtLeast(grab.halfWidth))` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NowPlayingScreen.kt:1977 | 范围前提 | `val clampedLift = handle.value.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NowPlayingScreen.kt:1983 | 范围前提 | `.coerceIn(0f, size.width)` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NowPlayingScreen.kt:2033 | 范围前提 | `val clampedLift = lift.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NowPlayingScreen.kt:2043 | 范围前提 | `val centerX = (slotWidth * fraction).coerceIn(` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NowPlayingScreen.kt:2050 | 范围前提 | `alpha = (clampedLift * 1.25f).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NowPlayingScreen.kt:2169 | 范围前提 | `val centerX = (size.width * fraction).coerceIn(halfWidth, size.width - halfWidth)` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NowPlayingScreen.kt:2175 | 范围前提 | `val reflectionFraction = (reflectionDepth / lensHeight).coerceIn(.001f, .25f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NowPlayingViewModel.kt:278 | 主线程/线程切换 | `private suspend fun loadPalette(artwork: android.net.Uri): List<Color> = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NowPlayingViewModel.kt:360 | 前置条件/失败分支 | `check(neteaseAccountRepository.setSongLikedConfirmed(songId, !liked, song))` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NowPlayingViewModel.kt:448 | 索引前提 | `val previous = commentsState.replyThreads[commentId]` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NowPlayingViewModel.kt:455 | 索引前提 | `commentReplyRequestTokens[commentId] = token` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NowPlayingViewModel.kt:466 | 非空断言 | `previous!!.copy(loadingMore = true, errorMessage = null)` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NowPlayingViewModel.kt:483 | 索引前提 | `val thread = current.replyThreads[commentId]` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NowPlayingViewModel.kt:484 | 索引前提 | `if (commentReplyRequestTokens[commentId] != token \|\|` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NowPlayingViewModel.kt:504 | 索引前提 | `val thread = current.replyThreads[commentId]` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NowPlayingViewModel.kt:505 | 索引前提 | `if (commentReplyRequestTokens[commentId] != token \|\|` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NowPlayingViewModel.kt:517 | 索引前提 | `if (commentReplyRequestTokens[commentId] == token) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NowPlayingViewModel.kt:522 | 索引前提 | `commentReplyLoadJobs[commentId] = job` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NowPlayingViewModel.kt:816 | 前置条件/失败分支 | `check(if (target?.favorite == true) neteaseAccountRepository.setSongLikedConfirmed(songId, true, song)` |
| app/src/main/java/com/songguomusic/app/ui/screens/player/NowPlayingViewModel.kt:836 | 前置条件/失败分支 | `val loaded = if (source == MusicSource.NAVIDROME) navidrome.platformPlaylists(checkNotNull(song.dataSourceId))` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/NeteasePlaylistScreen.kt:62 | 前置条件/失败分支 | `private val playlistId: Long = checkNotNull(savedStateHandle["playlistId"])` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/NeteasePlaylistScreen.kt:144 | 索引前提 | `play(list[index], shuffle, onStarted)` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/NeteasePlaylistScreen.kt:207 | 前置条件/失败分支 | `runCatching { check(accountRepository.setSongLikedConfirmed(song.id, !currentlyLiked, song)) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/NeteasePlaylistScreen.kt:304 | 前置条件/失败分支 | `check(if (target.favorite) accountRepository.setSongLikedConfirmed(song.id, true, song)` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/NeteasePlaylistScreen.kt:397 | 前置条件/失败分支 | `check(playlist.value?.let { it.id == current.id && it.owned && it.favorite == current.favorite } == true) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlatformPlaylistScreen.kt:58 | 前置条件/失败分支 | `private val source = MusicSource.valueOf(checkNotNull(savedStateHandle["source"]))` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlatformPlaylistScreen.kt:59 | 前置条件/失败分支 | `private val playlistId: String = checkNotNull(savedStateHandle["playlistId"])` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlatformPlaylistScreen.kt:235 | 前置条件/失败分支 | `check(accountScopeFor(target) == owner) { "音乐账号已切换，请重试" }` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlatformPlaylistScreen.kt:275 | 前置条件/失败分支 | `check(accountScopeFor() == owner) { "音乐账号已切换，请重试" }` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlatformPlaylistScreen.kt:334 | 前置条件/失败分支 | `check(accountScopeFor(target) == owner) { "音乐账号已切换，请重试" }` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlatformPlaylistScreen.kt:509 | 前置条件/失败分支 | `check(accountScopeFor(target) == owner) { "音乐账号已切换，请重试" }` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistBatchControls.kt:179 | 范围前提 | `scaleX = (frame.value.sourceRadius / radius).coerceIn(.72f, 1.06f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistBatchControls.kt:208 | 范围前提 | `val left = (frame.value.body.left - (widthPx - capsulePx)).coerceIn(0f, size.width)` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistDetailChrome.kt:426 | 协程所有权 | `val scope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistDetailChrome.kt:532 | 范围前提 | `.coerceIn(constraints.minHeight, constraints.maxHeight)` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistDetailChrome.kt:722 | 索引前提 | `override fun get(index: Int): Pair<Int, Song> = index to songs[index]` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistDetailChrome.kt:930 | 索引前提 | `key = { _, (index, _) -> rowKeys[index] },` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistTopBarMorph.kt:97 | 范围前提 | `val progress: () -> Float = { rawProgress().coerceIn(0f, 1f) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistTopBarMorph.kt:102 | 资源生命周期 | `DisposableEffect(menuPlayback, lifecycle) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistTopBarMorph.kt:107 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistTopBarMorph.kt:171 | 资源生命周期 | `DisposableEffect(source, shell, moreKey, sourceRadius, showSearch) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistTopBarMorph.kt:178 | 资源生命周期 | `onDispose { source.unregisterReturnTarget(sourceToken) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistTopBarMorph.kt:246 | 范围前提 | `live.height.roundToInt().coerceIn(1, constraints.maxHeight)))` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistTopBarMorph.kt:326 | 范围前提 | `liveWidth.roundToInt().coerceIn(1, constraints.maxWidth.coerceAtLeast(1)), constraints.maxHeight))` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistTopBarMorph.kt:477 | 范围前提 | `(startX * (1f - horizontalSpring.value)).coerceIn(-reboundPx, rightLimit)` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistUiHelpers.kt:158 | 范围前提 | `val shown = if (sample.isFinite()) sample.coerceIn(0f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistUiHelpers.kt:172 | 范围前提 | `val spring = if (sample.isFinite()) ((sample - shown) * 8f).coerceIn(-.16f, .16f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistUiHelpers.kt:255 | 索引前提 | `occurrences[identity] = count + 1` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistUiHelpers.kt:273 | 范围前提 | `val openingBounce = ((progress - 1f) * 30f).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistUiHelpers.kt:274 | 范围前提 | `val closingBounce = (-progress * 36f).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistUiHelpers.kt:339 | 范围前提 | `bottom = (lastBottom ?: height + radius * 2).coerceIn(0f, height + radius * 2),` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistViewModel.kt:61 | 索引前提 | `ids.mapNotNull { byId[it] }` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallArtwork.kt:65 | 索引前提 | `* Select up to [slotCount] canonical non-repeating covers (default 17: 9 upper + 8 lower tiles).` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallArtwork.kt:111 | 范围前提 | `val clamped = timeline.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallArtwork.kt:114 | 范围前提 | `val normalized = ((clamped - delay) / (1f - delay)).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallArtwork.kt:242 | 范围前提 | `val lowerRows = (ceil(((worldHeight - lowerStart) / lowerStep).toDouble()).toInt() + 1).coerceIn(1, 4)` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallArtwork.kt:287 | 索引前提 | `val pose = PlaylistRearCoverPoses[rearIndex]` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallArtwork.kt:297 | 索引前提 | `val baseAlpha = prepared.covers[identity]?.let { if (it.failed) it.opacity.value else 1f } ?: 0f` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallArtwork.kt:320 | 索引前提 | `val baseAlpha = prepared.covers[identity]?.let { if (it.failed) it.opacity.value else 1f } ?: 0f` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallArtwork.kt:327 | 索引前提 | `shadowElevation = 10.dp.toPx() * (prepared.covers[identity]?.opacity?.value ?: 0f) * eased` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallArtwork.kt:342 | 索引前提 | `slotIdentities[slotIndex]` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallArtwork.kt:360 | 索引前提 | `val baseAlpha = prepared.covers[identity]?.let { if (it.failed) it.opacity.value else 1f } ?: 0f` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallArtwork.kt:384 | 索引前提 | `val baseAlpha = prepared.covers[identity]?.let { if (it.failed) it.opacity.value else 1f } ?: 0f` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallArtwork.kt:391 | 索引前提 | `shadowElevation = 10.dp.toPx() * (prepared.covers[identity]?.opacity?.value ?: 0f) * eased` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallArtwork.kt:425 | 索引前提 | `front = prepared.covers[frontIdentity],` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallArtwork.kt:494 | 索引前提 | `val cover = wall.covers[identity] ?: return` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallPreparation.kt:52 | 范围前提 | `with(density) { (viewportWidth * .68f).toPx().roundToInt().coerceIn(1, PLAYLIST_WALL_MAX_IMAGE_SIDE_PX) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallPreparation.kt:80 | 索引前提 | `val targets = matchToIdentities[matchKey] ?: continue` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallPreparation.kt:81 | 索引前提 | `val bitmap = (memory[cacheKey]?.image as? BitmapImage)?.bitmap ?: continue` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallPreparation.kt:85 | 索引前提 | `val existing = byIdentity[identity]` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallPreparation.kt:87 | 索引前提 | `byIdentity[identity] = bitmap` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallPreparation.kt:107 | 索引前提 | `.apply { extras[ArtworkDisplaySourceUriKey] = uri.toString() }` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallPreparation.kt:182 | 索引前提 | `val identity = candidateIdentities[index]` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallPreparation.kt:184 | 索引前提 | `seen[identity] = uris[index]` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallPreparation.kt:228 | 索引前提 | `val completed = state.result.request.extras[ArtworkDisplaySourceUriKey]` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallPreparation.kt:257 | 索引前提 | `val existing = stickyCovers[identity]` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallPreparation.kt:258 | 索引前提 | `val state = painterStates[identity]` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallPreparation.kt:262 | 索引前提 | `stickyCovers[identity] = cover` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallPreparation.kt:269 | 索引前提 | `stickyCovers[foregroundIdentity]?.let { put(foregroundIdentity, it) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallPreparation.kt:334 | 非空断言 | `buildMap(liveCovers.size + displayedSlots!!.size) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallPreparation.kt:336 | 非空断言 | `for (identity in displayedSlots!!) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallPreparation.kt:338 | 索引前提 | `stickyCovers[identity]?.let { put(identity, it) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallPreparation.kt:357 | 范围前提 | `.roundToInt().coerceIn(180, 720)` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallPreparation.kt:375 | 范围前提 | `.roundToInt().coerceIn(180, 720)` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallScene.kt:60 | 范围前提 | `val height = spacePx.coerceIn(constraints.minHeight, constraints.maxHeight)` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallScene.kt:78 | 范围前提 | `val wallProgress: Float get() = if (wallRangePx > 0f) (offsetPx / wallRangePx).coerceIn(0f, 1f) else 1f` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallScene.kt:82 | 范围前提 | `else -> ((offsetPx - wallRangePx) / heroRangePx).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallScene.kt:98 | 范围前提 | `fun setOffset(value: Float) { offsetPx = value.coerceIn(0f, totalRangePx) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallScene.kt:159 | 资源生命周期 | `DisposableEffect(source, sceneOwner, foregroundDraw) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/playlist/PlaylistWallScene.kt:161 | 资源生命周期 | `onDispose { source.unregisterPlaylistDraw(sceneOwner, foregroundDraw) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/plugins/PluginLoginHost.kt:80 | 主线程/线程切换 | `value = withContext(Dispatchers.Default) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/plugins/PluginManagementSection.kt:117 | 资源生命周期 | `DisposableEffect(viewModel) { onDispose { viewModel.leaveSection() } }` |
| app/src/main/java/com/songguomusic/app/ui/screens/plugins/PluginManagementSection.kt:273 | 索引前提 | `items(rows.size, key = { index -> "catalog:$index:${rows[index].kind}:${rows[index].value.pluginText("id")}" }) { index ->` |
| app/src/main/java/com/songguomusic/app/ui/screens/plugins/PluginManagementSection.kt:274 | 索引前提 | `val row = rows[index]` |
| app/src/main/java/com/songguomusic/app/ui/screens/plugins/PluginManagementSection.kt:399 | 索引前提 | `val liked = state.liked[id] ?: (state.page?.method == "liked")` |
| app/src/main/java/com/songguomusic/app/ui/screens/plugins/PluginManagementSection.kt:614 | 索引前提 | `else item.builtin?.takeIf { it in capabilities }?.let { method -> Triple(item.title ?: labels[method] ?: method, method, "") }` |
| app/src/main/java/com/songguomusic/app/ui/screens/plugins/PluginManagementSection.kt:618 | 索引前提 | `result.add(Triple(labels[method] ?: method, method, ""))` |
| app/src/main/java/com/songguomusic/app/ui/screens/plugins/PluginManagementViewModel.kt:120 | 前置条件/失败分支 | `val plugin = plugins.value.firstOrNull { it.manifest.id == id } ?: error("插件已移除")` |
| app/src/main/java/com/songguomusic/app/ui/screens/plugins/PluginManagementViewModel.kt:257 | 索引前提 | `val matchingIndexes = songs.indices.filter { songs[it].remoteId == requestedId }` |
| app/src/main/java/com/songguomusic/app/ui/screens/plugins/PluginManagementViewModel.kt:259 | 索引前提 | `val target = songs[queueIndex]` |
| app/src/main/java/com/songguomusic/app/ui/screens/plugins/PluginManagementViewModel.kt:263 | 前置条件/失败分支 | `result.song ?: error(result.message ?: "此歌曲暂时无法播放")` |
| app/src/main/java/com/songguomusic/app/ui/screens/plugins/PluginManagementViewModel.kt:276 | 索引前提 | `val old = _state.value.liked[id] ?: (_state.value.page?.method == "liked")` |
| app/src/main/java/com/songguomusic/app/ui/screens/search/SearchBrowsingControls.kt:137 | 范围前提 | `val columns = ((width + gap) / (minCellWidth + gap)).coerceIn(1, 3)` |
| app/src/main/java/com/songguomusic/app/ui/screens/search/SearchFloatingTypeNavigation.kt:138 | 协程所有权 | `val scope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/screens/search/SearchFloatingTypeNavigation.kt:163 | 范围前提 | `val target = index.coerceIn(0, kinds.lastIndex)` |
| app/src/main/java/com/songguomusic/app/ui/screens/search/SearchFloatingTypeNavigation.kt:165 | 索引前提 | `if (currentInputAllowed()) currentSelect(kinds[target])` |
| app/src/main/java/com/songguomusic/app/ui/screens/search/SearchFloatingTypeNavigation.kt:169 | 范围前提 | `val target = index.coerceIn(0, kinds.lastIndex)` |
| app/src/main/java/com/songguomusic/app/ui/screens/search/SearchFloatingTypeNavigation.kt:170 | 资源生命周期 | `motion.release()` |
| app/src/main/java/com/songguomusic/app/ui/screens/search/SearchFloatingTypeNavigation.kt:179 | 资源生命周期 | `motion.release()` |
| app/src/main/java/com/songguomusic/app/ui/screens/search/SearchFloatingTypeNavigation.kt:183 | 资源生命周期 | `DisposableEffect(motion) { onDispose { motion.cancel() } }` |
| app/src/main/java/com/songguomusic/app/ui/screens/search/SearchFloatingTypeNavigation.kt:194 | 索引前提 | `stateDescription = kinds[currentSelection].label` |
| app/src/main/java/com/songguomusic/app/ui/screens/search/SearchFloatingTypeNavigation.kt:253 | 范围前提 | `val fingerVelocity = (tracker.calculateVelocity().x * direction / step).coerceIn(-12f, 12f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/search/SearchFloatingTypeNavigation.kt:257 | 资源生命周期 | `motion.release()` |
| app/src/main/java/com/songguomusic/app/ui/screens/search/SearchFloatingTypeNavigation.kt:280 | 资源生命周期 | `motion.release()` |
| app/src/main/java/com/songguomusic/app/ui/screens/search/SearchFloatingTypeNavigation.kt:296 | 范围前提 | `thickness = { 1f + .13f * motion.pressProgress.coerceIn(0f, 1f) })` |
| app/src/main/java/com/songguomusic/app/ui/screens/search/SearchFloatingTypeNavigation.kt:318 | 范围前提 | `thickness = { .63f + .88f * motion.pressProgress.coerceIn(0f, 1f) +` |
| app/src/main/java/com/songguomusic/app/ui/screens/search/SearchFloatingTypeNavigation.kt:339 | 范围前提 | `val pressure = if (elastic) motion.pressProgress.coerceIn(0f, 1f) else 0f` |
| app/src/main/java/com/songguomusic/app/ui/screens/search/SearchFloatingTypeNavigation.kt:341 | 范围前提 | `val center = Offset(touch.x.coerceIn(0f, size.width), touch.y.coerceIn(0f, size.height))` |
| app/src/main/java/com/songguomusic/app/ui/screens/search/SearchFloatingTypeNavigation.kt:404 | 范围前提 | `val scale = 1f + .09f * motion.pressProgress.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/search/SearchFloatingTypeNavigation.kt:419 | 范围前提 | `Key.DirectionRight -> (index + if (isLtr) 1 else -1).coerceIn(0, kinds.lastIndex)` |
| app/src/main/java/com/songguomusic/app/ui/screens/search/SearchFloatingTypeNavigation.kt:420 | 范围前提 | `Key.DirectionLeft -> (index + if (isLtr) -1 else 1).coerceIn(0, kinds.lastIndex)` |
| app/src/main/java/com/songguomusic/app/ui/screens/search/SearchScreen.kt:496 | 索引前提 | `requestedScopes[id]?.let { scope -> musicPlugins.accountScope(id) == scope }` |
| app/src/main/java/com/songguomusic/app/ui/screens/search/SearchScreen.kt:507 | 索引前提 | `requestedScopes[pluginId]?.let { pluginResultScopes[pluginId] = it }` |
| app/src/main/java/com/songguomusic/app/ui/screens/search/SearchScreen.kt:513 | 索引前提 | `val scope = pluginResultScopes[pluginId]` |
| app/src/main/java/com/songguomusic/app/ui/screens/search/SearchScreen.kt:536 | 前置条件/失败分支 | `return navidrome.search3(checkNotNull(scope.dataSourceId), null, text, offset, SEARCH_PAGE_SIZE).songs` |
| app/src/main/java/com/songguomusic/app/ui/screens/search/SearchScreen.kt:539 | 前置条件/失败分支 | `check(scope.pluginId == null) { "所选音源尚不可用" }` |
| app/src/main/java/com/songguomusic/app/ui/screens/search/SearchScreen.kt:543 | 前置条件/失败分支 | `check(pluginAppRepository.source(plugin.id).scope == plugin.scope) { "音源账号已变化，请重新搜索" }` |
| app/src/main/java/com/songguomusic/app/ui/screens/search/SearchScreen.kt:549 | 前置条件/失败分支 | `check(pluginAppRepository.source(plugin.id).scope == plugin.scope) { "音源账号已变化，请重新搜索" }` |
| app/src/main/java/com/songguomusic/app/ui/screens/search/SearchScreen.kt:755 | 前置条件/失败分支 | `check(accountRepository.setSongLikedConfirmed(song.id, !liked, song))` |
| app/src/main/java/com/songguomusic/app/ui/screens/search/SearchScreen.kt:1170 | 资源生命周期 | `DisposableEffect(panelMotion, reopenController) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/search/SearchScreen.kt:1176 | 资源生命周期 | `onDispose { reopenController?.unbind(panelMotion) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/search/SearchScreen.kt:1190 | 资源生命周期 | `DisposableEffect(Unit) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/search/SearchScreen.kt:1191 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/screens/search/SearchScreen.kt:1429 | 范围前提 | `val t = ((panelMotion.visualProgress - .04f) / .56f).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/search/SearchScreen.kt:1824 | 资源生命周期 | `DisposableEffect(viewModel) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/search/SearchScreen.kt:1825 | 资源生命周期 | `onDispose { viewModel.dismissPluginPlaylistPicker() }` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/BackgroundCropDialog.kt:139 | 范围前提 | `centroidX = ((centroid.x - actualFrame.left) / actualFrame.width).coerceIn(0f, 1f),` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/BackgroundCropDialog.kt:140 | 范围前提 | `centroidY = ((centroid.y - actualFrame.top) / actualFrame.height).coerceIn(0f, 1f))` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/BackgroundCropDialog.kt:248 | 资源生命周期 | `DisposableEffect(window, view) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/BackgroundCropDialog.kt:279 | 资源生命周期 | `onDispose { /* The owned Dialog window is removed with its composition. */ }` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/CacheStatsDispatcher.kt:7 | 主线程/线程切换 | `internal suspend fun <T> readCacheStatsOffMainThread(read: () -> T): T = withContext(Dispatchers.IO) { read() }` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/FontColorHsv.kt:28 | 范围前提 | `((component + offset) * 255f).roundToInt().coerceIn(0, 255).toLong()` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/FontColorPicker.kt:56 | 范围前提 | `saturation = ((position.x - inset) / width).coerceIn(0f, 1f),` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/FontColorPicker.kt:57 | 范围前提 | `value = 1f - ((position.y - inset) / height).coerceIn(0f, 1f),` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/FontColorPicker.kt:90 | 范围前提 | `hue = ((position.x - inset) / width).coerceIn(0f, 1f) * 360f,` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/FontColorPicker.kt:99 | 范围前提 | `currentOnChange(currentValue.copy(hue = hue.coerceIn(0f, 360f)))` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/FontColorSection.kt:202 | 非空断言 | `var input by remember { mutableStateOf(FontColorPreference(hsv.toArgb()).hexRgb!!) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/FontColorSection.kt:205 | 非空断言 | `input = FontColorPreference(next.toArgb()).hexRgb!!` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/NavidromeBrowserSection.kt:134 | 索引前提 | `val songs = state.recommendations[kind].orEmpty()` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/NavidromeBrowserSection.kt:138 | 索引前提 | `state.recommendationErrors[kind] ?: if (kind !in state.recommendations) "正在加载…" else "${songs.size} 首",` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/NavidromeBrowserViewModel.kt:137 | 索引前提 | `val tracks = current.recommendations[kind] ?: repository.recommendations(id, kind)` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/NavidromeBrowserViewModel.kt:186 | 前置条件/失败分支 | `val choices = repository.playlists(checkNotNull(song.dataSourceId))` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/NavidromeBrowserViewModel.kt:202 | 前置条件/失败分支 | `repository.addToPlaylist(checkNotNull(song.dataSourceId), playlist.id, song)` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/SettingsAppearanceControls.kt:138 | 范围前提 | `modifier = Modifier.width(120.dp * density.fontScale.coerceIn(1f, 1.5f))` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/SettingsAppearanceControls.kt:209 | 范围前提 | `options[(y / SettingsChoiceHeight.toPx()).toInt().coerceIn(options.indices)]` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/SettingsCategoryExpansion.kt:72 | 范围前提 | `val r = radius.coerceIn(0f, minOf(aperture.width, aperture.height) / 2f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/SettingsCategoryExpansion.kt:73 | 范围前提 | `val dx = local.x - local.x.coerceIn(r, aperture.width - r)` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/SettingsCategoryExpansion.kt:74 | 范围前提 | `val dy = local.y - local.y.coerceIn(r, aperture.height - r)` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/SettingsCategoryExpansion.kt:149 | 范围前提 | `var logicalProgress = start.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/SettingsCategoryExpansion.kt:160 | 索引前提 | `if (rectInWindow.valid()) rows[category] = rectInWindow else rows.remove(category)` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/SettingsCategoryExpansion.kt:171 | 索引前提 | `fallbackRow = sourceRow?.takeIf { it.valid() } ?: rows[category]` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/SettingsCategoryExpansion.kt:177 | 索引前提 | `fallbackRow = sourceRow?.takeIf { it.valid() } ?: rows[category]` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/SettingsCategoryExpansion.kt:216 | 范围前提 | `progress = next.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/SettingsCategoryExpansion.kt:345 | 索引前提 | `val live = selected?.let { rows[it] } ?: fallbackRow` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/SettingsCategoryExpansion.kt:372 | 范围前提 | `request.logicalProgress = next.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/SettingsCategoryExpansion.kt:377 | 范围前提 | `springProgress = next.coerceIn(minOf(0f, request.start), maxOf(1f, request.start))` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/SettingsCategoryExpansion.kt:392 | 范围前提 | `val projected = request.logicalProgress + physicalSpeed.coerceIn(-8f, 8f) * .16f` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/SettingsCategoryExpansion.kt:420 | 范围前提 | `else physical.coerceIn(-8f, 8f) * motion.systemDurationScale` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/SettingsCategoryExpansion.kt:459 | 范围前提 | `progress = value.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/SettingsCategoryExpansion.kt:471 | 协程所有权 | `val scope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/SettingsCategoryExpansion.kt:475 | 资源生命周期 | `DisposableEffect(state) { onDispose { state.dispose() } }` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/SettingsCategoryExpansion.kt:651 | 范围前提 | `private fun smooth(value: Float): Float = value.coerceIn(0f, 1f).let { it * it * (3f - 2f * it) }` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/SettingsNavigationHeader.kt:36 | 范围前提 | `val position = progress.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/SettingsNavigationHeader.kt:47 | 范围前提 | `val overshoot = (progress - position).coerceIn(-.12f, .12f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/SettingsScreen.kt:261 | 索引前提 | `val name = installedNames[source]?.takeIf(String::isNotBlank) ?: source.removePrefix("PLUGIN:")` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/SettingsScreen.kt:367 | 资源生命周期 | `DisposableEffect(topLevelOverviewIdle, overviewIdle) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/SettingsScreen.kt:369 | 资源生命周期 | `onDispose {` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/SettingsScreen.kt:381 | 资源生命周期 | `DisposableEffect(Unit) { onDispose { onTopWindowReady(false) } }` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/SettingsScreen.kt:418 | 资源生命周期 | `DisposableEffect(category, rootCardInteractive) {` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/SettingsScreen.kt:422 | 资源生命周期 | `onDispose { if (readyCategory == activeCategory) readyCategory = null }` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/SettingsScreen.kt:625 | 前置条件/失败分支 | `updateViewModel.check(manual = true)` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/SettingsScreen.kt:772 | 范围前提 | `val menuWidth = 120.dp * LocalDensity.current.fontScale.coerceIn(1f, 1.5f)` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/SettingsScreen.kt:902 | 协程所有权 | `val scope = rememberCoroutineScope()` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/SettingsScreen.kt:941 | 主线程/线程切换 | `scope.launch { withContext(Dispatchers.IO) { clearArtworkCache(context) }; refresh() }` |
| app/src/main/java/com/songguomusic/app/ui/screens/settings/SettingsScreen.kt:954 | 主线程/线程切换 | `scope.launch { withContext(Dispatchers.IO) { clearAudioCache(context) }; refresh() }` |
| app/src/main/java/com/songguomusic/app/update/AppUpdateHost.kt:86 | 前置条件/失败分支 | `viewModel.check(manual = false)` |
| app/src/main/java/com/songguomusic/app/update/AppUpdateHost.kt:194 | 前置条件/失败分支 | `onRetry = { viewModel.check(manual = true) },` |
| app/src/main/java/com/songguomusic/app/update/AppUpdateHost.kt:239 | 范围前提 | `LinearProgressIndicator(progress = { progress.coerceIn(0, 100) / 100f },` |
| app/src/main/java/com/songguomusic/app/update/AppUpdateRepository.kt:48 | 前置条件/失败分支 | `suspend fun check(manual: Boolean): UpdateCheckResult = checkMutex.withLock {` |
| app/src/main/java/com/songguomusic/app/update/AppUpdateRepository.kt:55 | 主线程/线程切换 | `withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/update/AppUpdateRepository.kt:62 | 前置条件/失败分支 | `require(response.request.url.isHttps) { "更新连接不安全" }` |
| app/src/main/java/com/songguomusic/app/update/AppUpdateRepository.kt:82 | 主线程/线程切换 | `suspend fun download(release: UpdateManifest, onProgress: (Int) -> Unit): File = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/update/AppUpdateRepository.kt:95 | 前置条件/失败分支 | `require(response.request.url.isHttps) { "安装包连接不安全" }` |
| app/src/main/java/com/songguomusic/app/update/AppUpdateRepository.kt:98 | 前置条件/失败分支 | `require(declaredSize < 0 \|\| declaredSize == release.sizeBytes) { "安装包大小与发布信息不一致" }` |
| app/src/main/java/com/songguomusic/app/update/AppUpdateRepository.kt:109 | 前置条件/失败分支 | `require(count <= release.sizeBytes && count <= MAX_APK_BYTES) { "安装包大小超出预期" }` |
| app/src/main/java/com/songguomusic/app/update/AppUpdateRepository.kt:114 | 前置条件/失败分支 | `require(count == release.sizeBytes) { "安装包下载不完整，请重试" }` |
| app/src/main/java/com/songguomusic/app/update/AppUpdateRepository.kt:120 | 前置条件/失败分支 | `check(temporary.renameTo(destination)) { "无法保存安装包，请检查剩余空间" }` |
| app/src/main/java/com/songguomusic/app/update/AppUpdateRepository.kt:131 | 主线程/线程切换 | `suspend fun installIntent(file: File, release: UpdateManifest): Intent = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/update/AppUpdateRepository.kt:133 | 前置条件/失败分支 | `require(file.canonicalFile == File(context.filesDir, "updates/Moli-Music-${release.versionCode}.apk").canonicalFile)` |
| app/src/main/java/com/songguomusic/app/update/AppUpdateRepository.kt:141 | 前置条件/失败分支 | `require(file.length() == release.sizeBytes) { "安装包下载不完整，请重试" }` |
| app/src/main/java/com/songguomusic/app/update/AppUpdateRepository.kt:147 | 前置条件/失败分支 | `require(digest.digest().hex().equals(release.sha256, true)) { "安装包校验失败，请重新下载" }` |
| app/src/main/java/com/songguomusic/app/update/AppUpdateRepository.kt:150 | 前置条件/失败分支 | `require(archive.applicationInfo?.minSdkVersion == release.minSdk) { "安装包系统要求与发布信息不一致" }` |
| app/src/main/java/com/songguomusic/app/update/AppUpdateRepository.kt:151 | 前置条件/失败分支 | `require(release.minSdk <= Build.VERSION.SDK_INT) { "当前系统版本不支持此更新" }` |
| app/src/main/java/com/songguomusic/app/update/AppUpdateRepository.kt:195 | 前置条件/失败分支 | `require(output.size() + length <= maximum) { "更新说明过大" }` |
| app/src/main/java/com/songguomusic/app/update/UpdateSupport.kt:84 | 前置条件/失败分支 | `?: error("版本号无效")` |
| app/src/main/java/com/songguomusic/app/update/UpdateSupport.kt:93 | 前置条件/失败分支 | `require(text.length <= 64 * 1024) { "更新说明过大" }` |
| app/src/main/java/com/songguomusic/app/update/UpdateSupport.kt:99 | 前置条件/失败分支 | `?: error("GitHub 发布标签缺失")` |
| app/src/main/java/com/songguomusic/app/update/UpdateSupport.kt:101 | 前置条件/失败分支 | `?: error("GitHub 发布版本无效")` |
| app/src/main/java/com/songguomusic/app/update/UpdateSupport.kt:105 | 前置条件/失败分支 | `?.jsonObject ?: error("GitHub 发布缺少 APK")` |
| app/src/main/java/com/songguomusic/app/update/UpdateSupport.kt:107 | 前置条件/失败分支 | `?: error("GitHub APK 地址缺失")` |
| app/src/main/java/com/songguomusic/app/update/UpdateSupport.kt:109 | 前置条件/失败分支 | `require(digest.matches(Regex("[a-fA-F0-9]{64}"))) { "GitHub APK 校验信息缺失" }` |
| app/src/main/java/com/songguomusic/app/update/UpdateSupport.kt:121 | 前置条件/失败分支 | `sizeBytes = asset["size"]?.jsonPrimitive?.longOrNull ?: error("GitHub APK 大小缺失"),` |
| app/src/main/java/com/songguomusic/app/update/UpdateSupport.kt:128 | 前置条件/失败分支 | `require(manifest.schemaVersion == 1) { "暂不支持此更新格式" }` |
| app/src/main/java/com/songguomusic/app/update/UpdateSupport.kt:129 | 前置条件/失败分支 | `require(manifest.packageName == BuildConfig.APPLICATION_ID) { "安装包不属于当前Moli Music应用" }` |
| app/src/main/java/com/songguomusic/app/update/UpdateSupport.kt:130 | 前置条件/失败分支 | `require(manifest.minSdk >= 26) { "更新版本信息无效" }` |
| app/src/main/java/com/songguomusic/app/update/UpdateSupport.kt:131 | 前置条件/失败分支 | `require(!manifest.declaresVersionCode \|\| manifest.versionCode > 0) { "更新版本信息无效" }` |
| app/src/main/java/com/songguomusic/app/update/UpdateSupport.kt:132 | 前置条件/失败分支 | `require(versionPattern.matches(manifest.versionName)) { "更新版本号无效" }` |
| app/src/main/java/com/songguomusic/app/update/UpdateSupport.kt:133 | 前置条件/失败分支 | `require(manifest.sizeBytes in 1..MAX_APK_BYTES) { "安装包大小无效" }` |
| app/src/main/java/com/songguomusic/app/update/UpdateSupport.kt:134 | 前置条件/失败分支 | `require(manifest.sha256.matches(Regex("[a-fA-F0-9]{64}"))) { "缺少安装包校验信息" }` |
| app/src/main/java/com/songguomusic/app/update/UpdateSupport.kt:135 | 前置条件/失败分支 | `require(manifest.signingCertificateSha256.equals(RELEASE_CERTIFICATE_SHA256, true)) { "更新签名信息不匹配" }` |
| app/src/main/java/com/songguomusic/app/update/UpdateSupport.kt:137 | 前置条件/失败分支 | `require(url.scheme == "https" && url.host == "github.com" && url.port == -1 &&` |
| app/src/main/java/com/songguomusic/app/update/UpdateSupport.kt:142 | 前置条件/失败分支 | `require(manifest.releaseNotes.length <= 12_000) { "更新说明过大" }` |
| app/src/main/java/com/songguomusic/app/update/UpdateSupport.kt:157 | 前置条件/失败分支 | `require(actualPackage == BuildConfig.APPLICATION_ID && actualPackage == manifest.packageName) {` |
| app/src/main/java/com/songguomusic/app/update/UpdateSupport.kt:160 | 前置条件/失败分支 | `require(actualVersionName == manifest.versionName &&` |
| app/src/main/java/com/songguomusic/app/update/UpdateSupport.kt:165 | 前置条件/失败分支 | `require(actualCode > BuildConfig.VERSION_CODE.toLong()) { "安装包版本不比当前版本新" }` |
| app/src/main/java/com/songguomusic/app/update/UpdateSupport.kt:167 | 前置条件/失败分支 | `require(signers == setOf(RELEASE_CERTIFICATE_SHA256)) { "安装包不是正式签名版本" }` |
| app/src/main/java/com/songguomusic/app/update/UpdateSupport.kt:168 | 前置条件/失败分支 | `require(signers == installedSigners.map { it.lowercase() }.toSet()) {` |
| app/src/main/java/com/songguomusic/app/update/UpdateViewModel.kt:39 | 前置条件/失败分支 | `fun check(manual: Boolean) {` |
| app/src/main/java/com/songguomusic/app/update/UpdateViewModel.kt:64 | 前置条件/失败分支 | `repository.check(manual)` |
| app/src/main/java/com/songguomusic/app/util/ArtworkAndCacheUtils.kt:33 | 前置条件/失败分支 | `require(maxEntries > 0 && maxAgeMs > 0)` |
| app/src/main/java/com/songguomusic/app/util/ArtworkAndCacheUtils.kt:52 | 索引前提 | `entries[key] = now` |
| app/src/main/java/com/songguomusic/app/util/ArtworkAndCacheUtils.kt:79 | 前置条件/失败分支 | `require(capacity > 0 && maxAgeMs > 0)` |
| app/src/main/java/com/songguomusic/app/util/ArtworkAndCacheUtils.kt:83 | 索引前提 | `val value = values[key] ?: return@synchronized null` |
| app/src/main/java/com/songguomusic/app/util/ArtworkAndCacheUtils.kt:94 | 索引前提 | `values[key] = Value(value, nowMs())` |
| app/src/main/java/com/songguomusic/app/util/ArtworkAndCacheUtils.kt:108 | 索引前提 | `values[key] = Value(value, nowMs())` |
| app/src/main/java/com/songguomusic/app/util/ArtworkAndCacheUtils.kt:187 | 主线程/线程切换 | `suspend fun loadArtworkPalette(context: Context, uri: Uri): Palette? = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/util/ArtworkAndCacheUtils.kt:223 | 资源生命周期 | `copy.recycle()` |
| app/src/main/java/com/songguomusic/app/util/ArtworkAndCacheUtils.kt:230 | 资源生命周期 | `rendered.recycle()` |
| app/src/main/java/com/songguomusic/app/util/ArtworkAndCacheUtils.kt:265 | 主线程/线程切换 | `suspend fun loadArtworkStageTint(context: Context, uri: Uri): Int? = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/util/ArtworkAndTextUtils.kt:42 | 范围前提 | `val normalized = maxRequests.coerceIn(2, 12)` |
| app/src/main/java/com/songguomusic/app/util/ArtworkAndTextUtils.kt:52 | 资源生命周期 | `return try { block() } finally { current.release() }` |
| app/src/main/java/com/songguomusic/app/util/ArtworkAndTextUtils.kt:199 | 索引前提 | `synchronized(guard) { lanes[key]?.revision?.incrementAndGet() }` |
| app/src/main/java/com/songguomusic/app/util/ArtworkImageLoader.kt:91 | 范围前提 | `capacityMb = valueMb.coerceIn(512, 4096)` |
| app/src/main/java/com/songguomusic/app/util/ArtworkImageLoader.kt:113 | 范围前提 | `val normalized = valueMb.coerceIn(512, 4096)` |
| app/src/main/java/com/songguomusic/app/util/ArtworkImageLoader.kt:237 | 索引前提 | `keysByUrl[url]?.toList() ?: return false` |
| app/src/main/java/com/songguomusic/app/util/ArtworkImageLoader.kt:240 | 索引前提 | `if (memory[candidate] != null) return true` |
| app/src/main/java/com/songguomusic/app/util/ArtworkImageLoader.kt:243 | 索引前提 | `keysByUrl[url]?.let { list ->` |
| app/src/main/java/com/songguomusic/app/util/ArtworkImageLoader.kt:244 | 索引前提 | `list.removeAll { it in candidates && memory[it] == null }` |
| app/src/main/java/com/songguomusic/app/util/ArtworkImageLoader.kt:327 | 主线程/线程切换 | `val onDisk = !inMemory && request.diskCachePolicy.readEnabled && withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/util/CoverImageSaver.kt:42 | 索引前提 | `* Fetch the full-resolution original artwork for [uri] and persist it into the app's dedicated` |
| app/src/main/java/com/songguomusic/app/util/CoverImageSaver.kt:51 | 主线程/线程切换 | `): Result<CoverSaveResult> = withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/util/LegacyArtworkCacheImporter.kt:44 | 主线程/线程切换 | `withContext(Dispatchers.IO) {` |
| app/src/main/java/com/songguomusic/app/util/LegacyArtworkCacheImporter.kt:49 | 前置条件/失败分支 | `val oldPath = checkNotNull(legacyDirectory).canonicalFile.toPath()` |
| app/src/main/java/com/songguomusic/app/util/LegacyArtworkCacheImporter.kt:68 | 前置条件/失败分支 | `val directory = checkNotNull(legacyDirectory).canonicalFile` |
| app/src/main/java/com/songguomusic/app/util/LegacyArtworkCacheImporter.kt:80 | 索引前提 | `val entry = entries[hash] ?: return false` |
| app/src/main/java/com/songguomusic/app/util/LegacyArtworkCacheImporter.kt:147 | 索引前提 | `entries[hash] = Entry(metadataBytes, imageBytes)` |
| app/src/main/java/com/songguomusic/app/visual/emily/EmilySceneRetainer.kt:93 | 前置条件/失败分支 | `check(!destroyed)` |
| app/src/main/java/com/songguomusic/app/visual/emily/EmilySceneRetainer.kt:108 | 前置条件/失败分支 | `val view = checkNotNull(scene)` |
| app/src/main/java/com/songguomusic/app/visual/emily/EmilySceneView.kt:418 | 范围前提 | `.put("line", message.lineNumber().coerceIn(0, 10_000_000)))` |
| app/src/main/java/com/songguomusic/app/visual/emily/EmilySceneView.kt:503 | 资源生命周期 | `try { web.dispatchTouchEvent(cancel) } finally { cancel.recycle() }` |
| app/src/main/java/com/songguomusic/app/visual/emily/EmilySceneView.kt:687 | 资源生命周期 | `pendingCover.getAndSet(null)?.bitmap?.recycle()` |
| app/src/main/java/com/songguomusic/app/visual/emily/EmilySceneView.kt:714 | 资源生命周期 | `pendingCover.getAndSet(null)?.bitmap?.recycle()` |
| app/src/main/java/com/songguomusic/app/visual/emily/EmilySceneView.kt:771 | 资源生命周期 | `} finally { frame.bitmap.recycle() }` |
| app/src/main/java/com/songguomusic/app/visual/emily/EmilySceneView.kt:908 | 资源生命周期 | `pendingCover.getAndSet(null)?.bitmap?.recycle()` |
| app/src/main/java/com/songguomusic/app/visual/emily/EmilySceneView.kt:979 | 资源生命周期 | `finally { cancel.recycle() }` |
| app/src/main/java/com/songguomusic/app/visual/emily/EmilySceneView.kt:1247 | 范围前提 | `if (it.has("line")) put("line", it.optInt("line", 0).coerceIn(0, 10_000_000))` |
| app/src/main/java/com/songguomusic/app/visual/emily/EmilySceneView.kt:1248 | 范围前提 | `if (it.has("column")) put("column", it.optInt("column", 0).coerceIn(0, 10_000_000))` |
| app/src/main/java/com/songguomusic/app/visual/emily/EmilyStageLayout.kt:47 | 范围前提 | `val bottomInset = bottomInsetFraction.finiteOr(0f).coerceIn(0f, .45f)` |
| app/src/main/java/com/songguomusic/app/visual/emily/EmilyStageLayout.kt:51 | 范围前提 | `val top = stageTopFraction.finiteOr(.06f).coerceIn(.02f, .25f)` |
| app/src/main/java/com/songguomusic/app/visual/emily/EmilyStageLayout.kt:53 | 范围前提 | `val sideInset = horizontalInsetFraction.finiteOr(0f).coerceIn(0f, .20f)` |
| app/src/main/java/com/songguomusic/app/visual/emily/EmilyStageLayout.kt:120 | 索引前提 | `val line = lines[index]` |
| app/src/main/java/com/songguomusic/app/visual/emily/EmilyStageLayout.kt:135 | 索引前提 | `val measured = (rows[offset] ?: rows[0])?.second ?: return .22f` |
| app/src/main/java/com/songguomusic/app/visual/emily/EmilyStageLayout.kt:231 | 索引前提 | `measurements[key]?.let { return it }` |
| app/src/main/java/com/songguomusic/app/visual/emily/EmilyStageLayout.kt:266 | 索引前提 | `measurements[key] = it` |
| app/src/main/java/com/songguomusic/app/visual/emily/EmilySupport.kt:63 | 索引前提 | `* [offsetMs] is the user's playback-time adjustment (positive means earlier lyrics).` |
| app/src/main/java/com/songguomusic/app/visual/emily/VerifiedAnalysisMediaGateway.kt:67 | 非空断言 | `store.tee(raw, key, etag!!, identity!!, mime, size, current)` |
| app/src/main/java/com/songguomusic/app/visual/emily/VerifiedAnalysisMediaStore.kt:57 | 索引前提 | `return entries[key]?.also { if (!it.file.isFile \|\| it.file.length() != it.bytes) remove(it) }` |
| app/src/main/java/com/songguomusic/app/visual/emily/VerifiedAnalysisMediaStore.kt:58 | 索引前提 | `?.takeIf { entries[key] === it && now() - it.storedAt <= ttlMs }` |
| app/src/main/java/com/songguomusic/app/visual/emily/VerifiedAnalysisMediaStore.kt:66 | 索引前提 | `tickets[token] = Ticket(entry, owner, now() + 20_000)` |
| app/src/main/java/com/songguomusic/app/visual/emily/VerifiedAnalysisMediaStore.kt:87 | 索引前提 | `readers[input] = entry` |
| app/src/main/java/com/songguomusic/app/visual/emily/VerifiedAnalysisMediaStore.kt:92 | 索引前提 | `if (tickets[ticket]?.owner == owner) tickets.remove(ticket)` |
| app/src/main/java/com/songguomusic/app/visual/emily/VerifiedAnalysisMediaStore.kt:99 | 索引前提 | `entries[key]?.let(::remove)` |
| app/src/main/java/com/songguomusic/app/visual/emily/VerifiedAnalysisMediaStore.kt:148 | 索引前提 | `entries[key]?.let(::remove)` |
| app/src/main/java/com/songguomusic/app/visual/emily/VerifiedAnalysisMediaStore.kt:156 | 索引前提 | `entries[key] = Candidate(key, etag, requestIdentity, digest, count, mime, file, now())` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:78 | 索引前提 | `private val tintResponses = Array(3) { StageScalarResponse(tint[it], 160) }` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:120 | 前置条件/失败分支 | `check(buffers.all { it != 0 }) { "Unable to create the stage geometry" }` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:133 | 索引前提 | `drift[offset] = driftRandom.nextFloat() * 2f - 1f` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:134 | 索引前提 | `drift[offset + 1] = driftRandom.nextFloat()` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:136 | 索引前提 | `drift[offset + 9] = driftRandom.nextFloat()` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:168 | 资源生命周期 | `soft.recycle()` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:193 | 资源生命周期 | `sample?.recycle()` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:200 | 索引前提 | `val color = pixels[index]` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:205 | 索引前提 | `cloud[base + 6] = red` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:206 | 索引前提 | `cloud[base + 7] = green` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:207 | 索引前提 | `cloud[base + 8] = blue` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:209 | 索引前提 | `val x = cloud[base]` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:210 | 索引前提 | `val y = cloud[base + 1]` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:212 | 索引前提 | `cloud[base + 6] = 0.22f + weave * 0.18f` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:213 | 索引前提 | `cloud[base + 7] = 0.38f + weave * 0.18f` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:214 | 索引前提 | `cloud[base + 8] = 0.47f + weave * 0.17f` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:240 | 前置条件/失败分支 | `check(!backgroundOnly \|\| !frame.renderMusicStage && frame.shelfCards.isEmpty())` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:247 | 索引前提 | `for (channel in 0..2) tintResponses[channel].snap(tint[channel])` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:266 | 范围前提 | `val requestedScale = if (frame.stageScale.isFinite()) frame.stageScale.coerceIn(.65f, 1.65f) else 1f` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:268 | 范围前提 | `shelf = frame.shelfReveal?.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:269 | 范围前提 | `?: shelfSpring.advance(frame.shelfOpen, motionDelta, frame.reducedMotion).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:270 | 范围前提 | `detail = frame.detailReveal?.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:273 | 范围前提 | `val desiredPosition = if (frame.shelfPosition.isFinite()) frame.shelfPosition.coerceIn(0f, frame.shelfCards.lastIndex.toFloat()) else 0f` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:278 | 范围前提 | `val bottomInset = if (frame.bottomInsetFraction.isFinite()) frame.bottomInsetFraction.coerceIn(0f, 0.45f) else 0f` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:279 | 范围前提 | `shelfHeight = if (frame.shelfHeightFraction.isFinite()) frame.shelfHeightFraction.coerceIn(0.035f, 0.30f) else 0.14f` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:281 | 范围前提 | `.coerceIn(0.20f + shelfHeight * 0.5f, 1f - bottomInset - shelfHeight * 0.5f)` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:283 | 范围前提 | `val shelfTopInset = frame.shelfTopInsetFraction.takeIf { it.isFinite() }?.coerceIn(0f, .3f) ?: 0f` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:287 | 索引前提 | `for (channel in 0..2) tint[channel] = tintResponses[channel]` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:288 | 索引前提 | `.advance(desiredTint[channel], motionDelta, frame.reducedMotion)` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:293 | 范围前提 | `aspect * it.coerceIn(.1f, 1f) / shelfHeight` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:296 | 范围前提 | `val stageTop = frame.stageTopFraction.takeIf { it.isFinite() }?.coerceIn(0.02f, 0.25f) ?: 0.06f` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:298 | 范围前提 | `val sideInset = frame.stageHorizontalInsetFraction.takeIf { it.isFinite() }?.coerceIn(0f, .20f) ?: 0f` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:575 | 范围前提 | `audioDelta, reducedMotion).unit() * (1f - depth).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:579 | 范围前提 | `val translationOpacity = (1f - depth * 1.6f).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:655 | 范围前提 | `val position = if (shelfPosition.isFinite()) shelfPosition.coerceIn(0f, frame.shelfCards.lastIndex.toFloat()) else 0f` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:665 | 索引前提 | `if (left in first..last) drawCard(frame.shelfCards[left], left - position, frame)` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:666 | 索引前提 | `if (distance > 0 && right in first..last) drawCard(frame.shelfCards[right], right - position, frame)` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:674 | 范围前提 | `(386f * shelfAspect).roundToInt().coerceIn(512, 4096), darkInk, textColorArgb, card.sourceMark)` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:681 | 范围前提 | `.coerceIn(frame.shelfCards.indices)` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:687 | 索引前提 | `val card = frame.shelfCards[index]` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:690 | 索引前提 | `preparedCards[key] = textures.card(card, key.width, key.darkInk, key.textColorArgb)` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:703 | 范围前提 | `val edgeFade = 1f - ((depth - 1f) * 2f).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:781 | 索引前提 | `cloud[index] = x` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:782 | 索引前提 | `cloud[index + 1] = y` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:783 | 索引前提 | `cloud[index + 2] = 0f` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:785 | 索引前提 | `cloud[index + 3] = 0.22f + weave * 0.18f` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:786 | 索引前提 | `cloud[index + 4] = 0.38f + weave * 0.18f` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:787 | 索引前提 | `cloud[index + 5] = 0.47f + weave * 0.17f` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:788 | 索引前提 | `cloud[index + 6] = cloud[index + 3]` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:789 | 索引前提 | `cloud[index + 7] = cloud[index + 4]` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:790 | 索引前提 | `cloud[index + 8] = cloud[index + 5]` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:791 | 索引前提 | `cloud[index + 9] = random.nextFloat()` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:801 | 范围前提 | `height * (1f - shelfCenter - shelfHeight * .5f) - inset).toInt().coerceIn(0, height - 1)` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:803 | 范围前提 | `height * (1f - shelfCenter + shelfHeight * .5f) + inset).toInt().coerceIn(y + 1, height)` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:809 | 前置条件/失败分支 | `check(backdropId != 0) { "Unable to allocate shelf backdrop" }` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:867 | 资源生命周期 | `if (texturesResource.isInitialized()) texturesResource.value.release()` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:868 | 资源生命周期 | `background.release()` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveRenderer.kt:870 | 资源生命周期 | `if (resource.isInitialized()) resource.value.release()` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveSceneView.kt:55 | 范围前提 | `val bitmap = Bitmap.createBitmap(360, (360 / aspect).toInt().coerceIn(1, 1200), Bitmap.Config.ARGB_8888)` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveSceneView.kt:61 | 资源生命周期 | `surface.release()` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveSceneView.kt:64 | 资源生命周期 | `else bitmap.recycle()` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveSceneView.kt:67 | 资源生命周期 | `snapshotPending = false; surface.release(); bitmap.recycle()` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveSceneView.kt:197 | 范围前提 | `.setDuration(if (frame.reducedMotion) 0L else frame.revealDurationMillis.coerceIn(0L, 2_000L)).start()` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveSceneView.kt:285 | 资源生命周期 | `renderer?.release()` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveSceneView.kt:338 | 资源生命周期 | `renderer?.release()` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveSceneView.kt:354 | 范围前提 | `else ((frameTimeNanos - lastFrameTimeNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveSceneView.kt:387 | 前置条件/失败分支 | `check(stopped) { "Unable to present the immersive scene (EGL $error)" }` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveSceneView.kt:404 | 资源生命周期 | `if (ownsSurface) surface.release()` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveSceneView.kt:423 | 前置条件/失败分支 | `check(display != EGL14.EGL_NO_DISPLAY) { "No EGL display" }` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveSceneView.kt:425 | 前置条件/失败分支 | `check(EGL14.eglInitialize(display, versions, 0, versions, 1)) { "Unable to initialize EGL" }` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveSceneView.kt:434 | 前置条件/失败分支 | `check(EGL14.eglChooseConfig(display, attributes, 0, configs, 0, 1, count, 0) && count[0] > 0) {` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveSceneView.kt:441 | 前置条件/失败分支 | `check(eglContext != EGL14.EGL_NO_CONTEXT) { "Unable to create OpenGL context" }` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveSceneView.kt:443 | 前置条件/失败分支 | `check(eglSurface != EGL14.EGL_NO_SURFACE) { "Unable to create the immersive surface" }` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveSceneView.kt:444 | 前置条件/失败分支 | `check(EGL14.eglMakeCurrent(display, eglSurface, eglSurface, eglContext)) { "Unable to bind OpenGL context" }` |
| app/src/main/java/com/songguomusic/app/visual/immersive/ImmersiveSceneView.kt:450 | 资源生命周期 | `runCatching { renderer?.release() }` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageMusicMotion.kt:36 | 范围前提 | `val dt = if (deltaSeconds.isFinite()) deltaSeconds.coerceIn(0f, .25f) else 0f` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageMusicMotion.kt:115 | 范围前提 | `value = nextValue.coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StagePipelineDiagnostics.kt:92 | 索引前提 | `if (previousRaw[owner] == frozen) counts[Event.STRICT_DUPLICATE.ordinal]++` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StagePipelineDiagnostics.kt:93 | 索引前提 | `previousRaw[owner] = frozen` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StagePlaybackMotion.kt:68 | 范围前提 | `val dt = if (deltaSeconds.isFinite()) deltaSeconds.coerceIn(0f, .25f) else 0f` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageShelfGlassFaces.kt:125 | 资源生命周期 | `DisposableEffect(cache, application, lifecycle) {` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageShelfGlassFaces.kt:142 | 资源生命周期 | `onDispose { application.unregisterComponentCallbacks(callbacks) }` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageShelfGlassFaces.kt:144 | 资源生命周期 | `DisposableEffect(cache) { onDispose { cache.close() } }` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageShelfGlassFaces.kt:151 | 范围前提 | `val elapsed = ((now - previous) / 1_000_000_000f).coerceIn(0f, .05f)` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageShelfGlassFaces.kt:162 | 范围前提 | `val height = shelfHeightFraction.coerceIn(.035f, .30f)` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageShelfGlassFaces.kt:163 | 范围前提 | `val cardAspect = if (shelfWidthFraction > 0f) aspect * shelfWidthFraction.coerceIn(.1f, 1f) / height` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageShelfGlassFaces.kt:165 | 范围前提 | `val bitmapWidth = (386f * cardAspect).roundToInt().coerceIn(512, 4096)` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageShelfGlassFaces.kt:166 | 范围前提 | `val position = if (shelfPosition.isFinite()) shelfPosition.coerceIn(0f, max(0, cards.lastIndex).toFloat()) else 0f` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageShelfGlassFaces.kt:167 | 范围前提 | `val center = position.roundToInt().coerceIn(0, max(0, cards.lastIndex))` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageShelfGlassFaces.kt:176 | 索引前提 | `}.map { index -> ShelfCardRequest(cards[index], cardKey(cards[index], bitmapWidth, darkInk, customInk)) }` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageShelfGlassFaces.kt:190 | 主线程/线程切换 | `val published = withContext(Dispatchers.Default) {` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageShelfGlassFaces.kt:195 | 资源生命周期 | `discardUnpublished = { it.recycle() })` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageShelfGlassFaces.kt:208 | 索引前提 | `order.forEach { index -> key(cards[index].key) {` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageShelfGlassFaces.kt:209 | 索引前提 | `val card = cards[index]` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageShelfGlassFaces.kt:212 | 范围前提 | `geometry.update(viewport, distance, shelfReveal, detailReveal.coerceIn(0f, 1f), shelfCenterFraction,` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageShelfGlassFaces.kt:216 | 范围前提 | `val edgeFade = 1f - ((abs(distance) - 1f) * 2f).coerceIn(0f, 1f)` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageShelfGlassFaces.kt:217 | 范围前提 | `val opacity = shelfReveal.coerceIn(0f, 1f) * (1f - detailReveal.coerceIn(0f, 1f) * .94f) *` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageShelfGlassFaces.kt:297 | 范围前提 | `val y = placement.y - (1f - reveal.coerceIn(0f, 1f)) * placement.height * StageShelfLayout.REVEAL_TRAVEL_HEIGHTS` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageTextures.kt:31 | 索引前提 | `return lyrics[key] ?: makeLyric(text, translation, textColorArgb).also {` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageTextures.kt:32 | 索引前提 | `lyrics[key] = it` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageTextures.kt:41 | 索引前提 | `return cards[key] ?: makeCard(card, width, darkInk, textColorArgb).also {` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageTextures.kt:42 | 索引前提 | `cards[key] = it` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageTextures.kt:128 | 前置条件/失败分支 | `check(names[0] != 0) { "Unable to allocate a stage texture" }` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageTextures.kt:136 | 前置条件/失败分支 | `check(GLES20.glGetError() == GLES20.GL_NO_ERROR) { "Unable to upload a stage texture" }` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageTextures.kt:142 | 资源生命周期 | `bitmap.recycle()` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageTextures.kt:173 | 资源生命周期 | `if (readable !== bitmap) readable.recycle()` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageTextures.kt:197 | 前置条件/失败分支 | `check(status[0] == GLES20.GL_TRUE) { "Stage program: ${GLES20.glGetProgramInfoLog(id)}" }` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageTextures.kt:224 | 前置条件/失败分支 | `error("Stage shader: $message")` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageVisualSupport.kt:53 | 索引前提 | `val a = this[index]; val b = other[index]` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageVisualSupport.kt:69 | 范围前提 | `val yaw = -distance.coerceIn(-1.5f, 1.5f) * 30f` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageVisualSupport.kt:186 | 范围前提 | `val saturation = (hsl[1] * .82f).coerceIn(0f, .72f)` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageVisualSupport.kt:209 | 范围前提 | `val delta = if (deltaSeconds.isFinite()) deltaSeconds.coerceIn(0f, 0.25f) else 0f` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageVisualSupport.kt:325 | 前置条件/失败分支 | `init { require(capacity in 1..5 && warmMillis >= 0) }` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageVisualSupport.kt:348 | 索引前提 | `return entries[key]?.takeIf(isUsable)` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageVisualSupport.kt:353 | 索引前提 | `if (!isCurrent(token) \|\| key !in wanted \|\| !stillValid() \|\| entries[key]?.let(isUsable) == true) return false` |
| app/src/main/java/com/songguomusic/app/visual/immersive/StageVisualSupport.kt:361 | 索引前提 | `entries[key] = value` |

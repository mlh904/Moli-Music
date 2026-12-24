package com.songguomusic.app.ui.screens.settings

internal data class ReleaseNoteSection(
    val title: String,
    val lines: List<String>,
)

internal data class ReleaseNote(
    val version: String,
    val sections: List<ReleaseNoteSection>,
) {
    val headline: String get() = "Moli Music $version"

    /** Plain text for the glass reading dialog; kept offline with no network or platform dependency. */
    val plainText: String
        get() = buildString {
            append(headline)
            sections.forEach { section ->
                append("\n\n")
                append(section.title)
                section.lines.forEach { line -> append("\n· ").append(line) }
            }
        }
}

/** Shown from Settings → 更新与下载; update together with the app version. */
internal object ReleaseNotes {
    const val CURRENT_VERSION = "1.2.5"

    val current = ReleaseNote(
        version = CURRENT_VERSION,
        sections = listOf(
            ReleaseNoteSection(
                title = "本版原有内容",
                lines = listOf(
                    "新增 WebDAV 音乐源：填写名称、地址、账号与密码，检测连通后保存。",
                    "Emby 与 WebDAV 歌曲优先读取服务端歌词与内嵌歌词，在线歌词排在最后。",
                ),
            ),
            ReleaseNoteSection(
                title = "本轮新增",
                lines = listOf(
                    "歌单继续上次播放：记住每个歌单上次的曲目与进度，可在操作栏继续、定位并高亮上次播放行；「播放全部」收进更多菜单。",
                    "歌单内搜索：直接按歌名、歌手筛选当前歌单。",
                    "搜索页内切换音源：仅临时切换搜索结果来源，不打断当前播放，也不改变音乐库的浏览音源。",
                    "启动自动播放：设置 → 播放新增开关，默认关闭；开启后启动恢复会话时从上次位置继续播放。",
                    "保存封面原图：歌曲、歌单与专辑菜单可保存全分辨率封面到 Moli Music 封面目录。",
                    "更新说明：设置 → 更新与下载可随时回看本版更新内容。",
                ),
            ),
            ReleaseNoteSection(
                title = "问题修复",
                lines = listOf(
                    "歌单内搜索点歌进入播放页后，输入法会及时收起。",
                ),
            ),
        ),
    )
}

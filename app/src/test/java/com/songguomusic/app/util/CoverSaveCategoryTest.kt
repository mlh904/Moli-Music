package com.songguomusic.app.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CoverSaveCategoryTest {
    @Test fun songCoversUseTheirOwnMoliMusicFolder() {
        assertEquals("歌曲封面", CoverSaveCategory.SONG.folderName)
        assertEquals("歌曲", CoverSaveCategory.SONG.displayLabel)
        assertEquals("Moli Music/歌曲封面", "Moli Music/${CoverSaveCategory.SONG.folderName}")
    }

    @Test fun coverFileNamesRemovePathCharactersAndFallBackWhenBlank() {
        val cleaned = sanitizeCoverFileName("  歌/曲:*?\"<>|\\\n名字  ", "歌曲")
        assertEquals("歌_曲_名字", cleaned)
        assertEquals("歌曲", sanitizeCoverFileName("   ", "歌曲"))
        assertFalse(cleaned.contains('/'))
        assertTrue(cleaned.length <= 40)
    }
}

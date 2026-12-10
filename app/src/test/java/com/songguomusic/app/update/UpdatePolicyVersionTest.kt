package com.songguomusic.app.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 更新比对按版本名（x.y.z）比较，不再从版本号尾数推 versionCode，
 * 这样 Moli 自己的版本号与上游项目的编号互不影响。
 */
class UpdatePolicyVersionTest {
    @Test fun newerVersionsWinByMajorThenMinorThenPatch() {
        assertTrue(UpdatePolicy.isNewerVersion("1.2.1", "1.2.0"))
        assertTrue(UpdatePolicy.isNewerVersion("1.3.0", "1.2.9"))
        assertTrue(UpdatePolicy.isNewerVersion("2.0.0", "1.99.99"))
        assertTrue(UpdatePolicy.isNewerVersion("1.10.0", "1.9.0"))
    }

    @Test fun sameOrOlderVersionsAreNotUpdates() {
        assertFalse(UpdatePolicy.isNewerVersion("1.2.0", "1.2.0"))
        assertFalse(UpdatePolicy.isNewerVersion("1.0.27", "1.2.0"))
        assertFalse(UpdatePolicy.isNewerVersion("1.2.0", "1.2.1"))
    }

    @Test fun versionRankIsStableAndOrdered() {
        assertEquals(UpdatePolicy.versionRank("1.2.0"), UpdatePolicy.versionRank("1.2.0"))
        assertTrue(UpdatePolicy.versionRank("1.2.0") > UpdatePolicy.versionRank("1.0.27"))
        assertTrue(UpdatePolicy.versionRank("1.2.10") > UpdatePolicy.versionRank("1.2.9"))
    }

    @Test(expected = IllegalStateException::class)
    fun malformedVersionsAreRejected() {
        UpdatePolicy.versionRank("1.2")
    }

    @Test(expected = IllegalStateException::class)
    fun nonNumericVersionsAreRejected() {
        UpdatePolicy.versionRank("1.2.x")
    }

    @Test fun randomVersionTriplesAreReflexiveAntisymmetricAndNumericallyOrdered() {
        val random=kotlin.random.Random(9024)
        repeat(1000) {
            val major=random.nextInt(0,50);val minor=random.nextInt(0,50);val patch=random.nextInt(0,50)
            val current="$major.$minor.$patch"
            assertFalse(UpdatePolicy.isNewerVersion(current,current))
            for(newer in listOf("${major+1}.0.0","$major.${minor+1}.0","$major.$minor.${patch+1}")) {
                assertTrue(UpdatePolicy.isNewerVersion(newer,current))
                assertFalse(UpdatePolicy.isNewerVersion(current,newer))
            }
        }
    }
}

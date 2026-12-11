package com.songguomusic.app

import com.songguomusic.app.ui.screens.mine.*
import org.junit.Assert.*
import org.junit.Test

class SourceListPresentationPropertiesTest {
    @Test fun quickExpansionHasOneUnambiguousReturnTransition() {
        for (count in 1..100) {
            assertTrue(sourceListCanExpand(SourceListPresentation.QUICK,count,enabled=true,busy=false))
            val full=expandSourceList(SourceListPresentation.QUICK)
            assertEquals(SourceListPresentation.FULL_RETURNABLE,full)
            assertTrue(sourceListIsComplete(full,count))
            assertTrue(sourceListCanFold(full,count,enabled=true,busy=false))
            assertFalse(sourceListCanFold(SourceListPresentation.QUICK,count,enabled=true,busy=false))
            assertFalse(sourceListCanFold(SourceListPresentation.FULL_FIXED,count,enabled=true,busy=false))
        }
    }

    @Test fun busyOrInactiveActionsCannotChangeThePresentation() {
        for (mode in SourceListPresentation.entries) for (count in 0..4) {
            assertFalse(sourceListCanExpand(mode,count,enabled=true,busy=true))
            assertFalse(sourceListCanFold(mode,count,enabled=true,busy=true))
            assertFalse(sourceListCanFold(mode,count,enabled=false,busy=false))
        }
    }

    @Test fun emptyAccountsRemainCompleteButCannotFoldAndLoginIsFixed() {
        assertTrue(sourceListIsComplete(SourceListPresentation.QUICK,0))
        assertFalse(sourceListCanFold(SourceListPresentation.FULL_RETURNABLE,0,enabled=true,busy=false))
        assertEquals(SourceListPresentation.FULL_FIXED,sourceListForLogin(SourceListPresentation.QUICK))
        assertEquals(SourceListPresentation.FULL_RETURNABLE,
            sourceListForLogin(SourceListPresentation.FULL_RETURNABLE))
    }
}

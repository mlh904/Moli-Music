package com.songguomusic.app.ui.components

import androidx.compose.ui.geometry.*
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

/** Geometry properties only. This cannot certify Android drawing/native focus, or the reported device crash. */
class AccountTravelPropertiesTest {
    @Test fun randomOpenSwitchResizeCollapseAndInterruptedReturnHaveFiniteGeometry() {
        val random=Random(9013)
        repeat(500) { iteration ->
            val diameter=random.nextDouble(30.0,180.0).toFloat()
            val button=ButtonGlassPose(Rect(700f,1500f,700f+diameter,1500f+diameter),diameter/2,0f,0f)
            fun card()=ButtonGlassPose(Rect(20f,random.nextDouble(100.0,900.0).toFloat(),
                random.nextDouble(240.0,1100.0).toFloat(),1450f),30f,0f,1f)
            var target=card()
            var pose=button
            repeat(12) { action ->
                val closing=action==11 || random.nextBoolean()
                if(!closing) target=card()
                val travel=AccountCardTravel(button,target,pose,closing)
                assertEquals(pose,travel.sample(0f))
                for(step in 1..60) {
                    val frame=travel.sample(step/60f)
                    assertTrue("seed=9013 iteration=$iteration action=$action step=$step bounds=${frame.bounds}",
                        listOf(frame.bounds.left,frame.bounds.top,frame.bounds.right,frame.bounds.bottom,frame.cornerRadiusPx).all(Float::isFinite))
                    assertTrue(frame.bounds.width>0f && frame.bounds.height>0f && frame.cornerRadiusPx>=0f)
                    assertTrue((frame.accountContentScale ?: 1f).isFinite())
                }
                pose=travel.sample(if(action==11)1f else random.nextFloat())
                if(action==11) assertEquals(button,pose)
            }
        }
    }
}

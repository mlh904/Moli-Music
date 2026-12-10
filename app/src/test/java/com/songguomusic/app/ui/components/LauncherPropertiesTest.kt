package com.songguomusic.app.ui.components

import java.io.File
import javax.imageio.ImageIO
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random
import kotlin.math.*

class LauncherPropertiesTest {
    private val res=File("src/main/res").takeIf(File::isDirectory) ?: File("app/src/main/res")
    @Test fun everyDensityAndRandomMaskRotationKeepsCriticalMarkInsideTheAdaptiveSafeCircle() {
        val random=Random(9015)
        for(density in listOf("ldpi","mdpi","hdpi","xhdpi","xxhdpi","xxxhdpi")) {
            val mark=ImageIO.read(File(res,"mipmap-$density/ic_launcher_foreground.png"))
            var left=mark.width;var right=0
            val points=buildList {
                for(y in 0 until mark.height) for(x in 0 until mark.width) if(mark.getRGB(x,y).ushr(24)>=128) {
                    left=min(left,x);right=max(right,x)
                    add((x+.5-mark.width/2.0)/mark.width to (y+.5-mark.height/2.0)/mark.height)
                }
            }
            assertTrue(points.isNotEmpty())
            assertTrue("$density width",(right-left+1).toDouble()/mark.width in .45.. .50)
            repeat(50) {
                val angle=random.nextDouble(0.0,2*PI)
                points.forEach { (x,y) ->
                    val rx=x*cos(angle)-y*sin(angle);val ry=x*sin(angle)+y*cos(angle)
                    assertTrue("$density critical pixel outside 66dp safe circle",hypot(rx,ry)<=33.0/108+.5/mark.width)
                }
            }
            val background=ImageIO.read(File(res,"mipmap-$density/ic_launcher_background.png"))
            assertEquals(mark.width,background.width)
            for(x in 0 until background.width)for(y in 0 until background.height)
                assertEquals("opaque background",255,background.getRGB(x,y).ushr(24))
        }
    }
    @Test fun round10ShrinksEveryDensityFromRound9WithoutAnExcessiveMargin() {
        // Round-9 alpha>=128 silhouette widths, measured from base 3021d5c.
        val previous = mapOf("ldpi" to 40, "mdpi" to 54, "hdpi" to 81,
            "xhdpi" to 108, "xxhdpi" to 161, "xxxhdpi" to 214)
        previous.forEach { (density, oldWidth) ->
            val mark = ImageIO.read(File(res, "mipmap-$density/ic_launcher_foreground.png"))
            var left = mark.width
            var right = -1
            for (y in 0 until mark.height) for (x in 0 until mark.width) {
                if (mark.getRGB(x, y).ushr(24) >= 128) {
                    left = min(left, x)
                    right = max(right, x)
                }
            }
            val width = right - left + 1
            assertTrue("$density must be smaller than r9", width < oldWidth)
            assertTrue("$density approximately 5%, allowing one raster pixel per edge",
                abs(width - oldWidth * .95) <= 2)
        }
    }
    @Test fun legacyRoundAndNotificationContainTheSameWhiteSilhouetteWithoutClipping() {
        for(density in listOf("mdpi","hdpi","xhdpi","xxhdpi","xxxhdpi")) {
            val square=ImageIO.read(File(res,"mipmap-$density/ic_launcher.png"))
            val round=ImageIO.read(File(res,"mipmap-$density/ic_launcher_round.png"))
            assertEquals(square.width,round.width)
            for(y in 1 until square.height-1)for(x in 1 until square.width-1) {
                if(hypot(x+.5-square.width/2.0,y+.5-square.height/2.0)<square.width*.46)
                    assertEquals("$density square and round center",square.getRGB(x,y),round.getRGB(x,y))
            }
            val notification=ImageIO.read(File(res,"drawable-$density/ic_notification_app_mark.png"))
            var left=notification.width;var right=0
            for(y in 0 until notification.height)for(x in 0 until notification.width){
                val c=notification.getRGB(x,y)
                if(c.ushr(24)>0) {
                    assertEquals(0xffffff,c and 0xffffff)
                    assertTrue(x>0&&y>0&&x<notification.width-1&&y<notification.height-1)
                }
                if(c.ushr(24)>=128){left=min(left,x);right=max(right,x)}
            }
            assertTrue((right-left+1).toDouble()/notification.width in .65.. .82)
        }
    }
}

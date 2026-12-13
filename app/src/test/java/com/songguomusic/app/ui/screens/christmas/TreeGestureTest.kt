package com.songguomusic.app.ui.screens.christmas

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TreeGestureTest {
    private val gesture = TreeGesture(8f)

    @Test fun releaseChecksDistanceAndTimeoutEvenWithoutMove() {
        assertTrue(gesture.canTap(0f, 8f, 320))
        assertFalse(gesture.canTap(6f, 6f, 100))
        assertFalse(gesture.canTap(0f, 0f, 321))
    }

    @Test fun verticalDragCannotBecomeRotationOrTapOnReturn() {
        gesture.move(3f, -10f)
        gesture.move(60f, 0f)
        assertFalse(gesture.rotating)
        assertFalse(gesture.canTap(0f, 0f, 120))
    }

    @Test fun horizontalDragLocksOnlyAfterSlop() {
        gesture.move(-7f, 1f)
        assertFalse(gesture.rotating)
        gesture.move(-10f, 2f)
        gesture.move(0f, 40f)
        assertTrue(gesture.rotating)
        assertFalse(gesture.canTap(0f, 0f, 120))
    }

    @Test fun pinchUsesFullDistanceThenIncrementalRatios() {
        assertEquals(1f, gesture.pinch(100f), 0f)
        assertEquals(1f, gesture.pinch(116f), 0f)
        assertEquals(1.2f, gesture.pinch(120f), 0f)
        assertEquals(.5f, gesture.pinch(60f), 0f)
        assertEquals(1f, gesture.pinch(60f), 0f)
    }

    @Test fun secondFingerDisarmsTapAndRotationEvenWithoutZoom() {
        gesture.pinch(100f)
        gesture.pinch(0f)
        gesture.move(70f, 0f)
        assertTrue(gesture.multiTouch)
        assertFalse(gesture.rotating)
        assertFalse(gesture.canTap(0f, 0f, 100))
        assertEquals(1f, gesture.pinch(300f), 0f)
    }

    @Test fun switchingToPinchStopsCoastingAndKeepsZoomOnRelease() {
        val camera = TreeCamera()
        camera.touching = true
        gesture.move(50f, 0f)
        camera.transform(50f, 1f, 950)
        val yaw = camera.yaw
        camera.transform(0f, gesture.pinch(100f), 950)
        assertFalse(gesture.rotating)
        camera.transform(0f, gesture.pinch(150f), 950)
        camera.touching = false
        camera.coast(.05f)
        camera.frame(950f, 1360f, 0f)
        assertEquals(yaw, camera.yaw, 0f)
        assertEquals(150f, camera.unit, .001f)
        assertEquals(1360f * .47f, camera.centerY, 0f)
    }
}

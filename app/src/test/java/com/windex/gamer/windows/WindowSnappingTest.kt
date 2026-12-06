package com.windex.gamer.windows

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class WindowSnappingTest {

    private val area = Area(width = 800.dp, height = 600.dp)

    @Test
    fun leftSnapUsesLeftHalf() {
        assertEquals(Bounds(0.dp, 0.dp, 400.dp, 600.dp), WindowSnapping.boundsFor(SnapTarget.LEFT, area))
    }

    @Test
    fun rightSnapUsesRightHalf() {
        assertEquals(Bounds(400.dp, 0.dp, 400.dp, 600.dp), WindowSnapping.boundsFor(SnapTarget.RIGHT, area))
    }

    @Test
    fun twoWindowsGoSideBySide() {
        assertEquals(Bounds(0.dp, 0.dp, 400.dp, 600.dp), WindowSnapping.gridCell(0, 2, area))
        assertEquals(Bounds(400.dp, 0.dp, 400.dp, 600.dp), WindowSnapping.gridCell(1, 2, area))
    }

    @Test
    fun fourWindowsFormMosaic() {
        assertEquals(Bounds(400.dp, 300.dp, 400.dp, 300.dp), WindowSnapping.gridCell(3, 4, area))
    }

    @Test
    fun clampKeepsValueInsideRange() {
        assertEquals(10.dp, 5.dp.clampDp(10.dp, 20.dp))
        assertEquals(20.dp, 30.dp.clampDp(10.dp, 20.dp))
        assertEquals(15.dp, 15.dp.clampDp(10.dp, 20.dp))
    }

    @Test
    fun clampWithInvertedRangeReturnsMinimum() {
        assertEquals(10.dp, 15.dp.clampDp(10.dp, 5.dp))
    }
}

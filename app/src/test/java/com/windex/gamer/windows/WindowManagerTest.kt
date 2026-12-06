package com.windex.gamer.windows

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class WindowManagerTest {

    private val area = Area(width = 800.dp, height = 600.dp)

    @Test
    fun openingSameScreenTwiceReusesWindow() {
        val manager = WindowManager()
        val first = manager.open(InternalKind.LIBRARY, area)
        val second = manager.open(InternalKind.LIBRARY, area)
        assertEquals(1, manager.windows.size)
        assertSame(first, second)
    }

    @Test
    fun maximizeAndRestoreKeepsOriginalGeometry() {
        val manager = WindowManager()
        val window = manager.open(InternalKind.SETTINGS, area)
        val original = window.bounds

        manager.toggleMaximize(window.id, area)
        assertTrue(window.maximized)
        assertEquals(Bounds(0.dp, 0.dp, 800.dp, 600.dp), window.bounds)

        manager.toggleMaximize(window.id, area)
        assertFalse(window.maximized)
        assertEquals(original, window.bounds)
    }

    @Test
    fun tileSideBySideSplitsTwoVisibleWindows() {
        val manager = WindowManager()
        val older = manager.open(InternalKind.LIBRARY, area)
        val newer = manager.open(InternalKind.SETTINGS, area)

        manager.tile(2, area)

        // A janela mais recente (maior zOrder) fica à esquerda.
        assertEquals(WindowSnapping.gridCell(0, 2, area), newer.bounds)
        assertEquals(WindowSnapping.gridCell(1, 2, area), older.bounds)
    }

    @Test
    fun minimizedWindowIsRestoredByTaskbarClick() {
        val manager = WindowManager()
        val window = manager.open(InternalKind.STREAMING, area)

        manager.minimize(window.id)
        assertTrue(window.minimized)

        manager.taskbarClick(window.id)
        assertFalse(window.minimized)
    }

    @Test
    fun draggingSnappedWindowRestoresPreviousGeometry() {
        val manager = WindowManager()
        val window = manager.open(InternalKind.LIBRARY, area)
        val original = window.bounds

        manager.snap(window.id, SnapTarget.LEFT, area)
        assertFalse(window.restoreBounds == null)

        manager.move(window.id, 10.dp, 10.dp, area)
        assertNull(window.restoreBounds)
        assertFalse(window.maximized)
        assertEquals(original.width, window.bounds.width)
    }
}

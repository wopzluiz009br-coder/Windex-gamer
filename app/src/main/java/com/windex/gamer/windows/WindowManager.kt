package com.windex.gamer.windows

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Gerencia as janelas internas: abrir, fechar, minimizar, maximizar, mover,
 * redimensionar, encaixar e organizar em lado a lado ou mosaico.
 */
class WindowManager {

    val windows = mutableStateListOf<WindowState>()

    private var nextId = 1L
    private var zCounter = 1L

    private val grip = 80.dp

    fun find(id: Long): WindowState? = windows.firstOrNull { it.id == id }

    fun topVisible(): WindowState? =
        windows.filter { !it.minimized }.maxByOrNull { it.zOrder }

    /** Abre a tela [kind]; se já estiver aberta, apenas a restaura e traz para frente. */
    fun open(kind: InternalKind, area: Area): WindowState {
        windows.firstOrNull { it.kind == kind }?.let { existing ->
            restore(existing.id)
            return existing
        }
        val compact = area.width < 600.dp
        val width = if (compact) area.width * 0.94f else (area.width * 0.6f).coerceAtMost(760.dp)
        val height = if (compact) area.height * 0.9f else (area.height * 0.7f).coerceAtMost(560.dp)
        val cascade = if (compact) 0 else (windows.size % 6) * 28
        val bounds = Bounds(
            x = (24 + cascade).dp,
            y = (24 + cascade).dp,
            width = width.coerceAtLeast(WindowSnapping.MinWidth),
            height = height.coerceAtLeast(WindowSnapping.MinHeight)
        )
        val state = WindowState(id = nextId++, kind = kind, initialBounds = bounds, z = ++zCounter)
        windows.add(state)
        return state
    }

    fun close(id: Long) {
        windows.removeAll { it.id == id }
    }

    fun focus(id: Long) {
        find(id)?.let { it.zOrder = ++zCounter }
    }

    fun restore(id: Long) {
        find(id)?.let {
            it.minimized = false
            it.zOrder = ++zCounter
        }
    }

    fun minimize(id: Long) {
        find(id)?.minimized = true
    }

    fun minimizeTop() {
        topVisible()?.minimized = true
    }

    /** Clique na barra de tarefas: restaura se minimizada, minimiza se já está em foco, senão traz para frente. */
    fun taskbarClick(id: Long) {
        val target = find(id) ?: return
        when {
            target.minimized -> restore(id)
            topVisible()?.id == id -> target.minimized = true
            else -> focus(id)
        }
    }

    /** Alterna o foco entre janelas visíveis: a mais antiga passa para frente. */
    fun cycleFocus() {
        val visible = windows.filter { !it.minimized }.sortedBy { it.zOrder }
        if (visible.size >= 2) focus(visible.first().id)
    }

    /** Maximiza ou restaura, guardando a geometria anterior. */
    fun toggleMaximize(id: Long, area: Area) {
        val s = find(id) ?: return
        if (s.maximized) {
            s.restoreBounds?.let { s.bounds = it }
            s.restoreBounds = null
            s.maximized = false
        } else {
            if (s.restoreBounds == null) s.restoreBounds = s.bounds
            s.bounds = Bounds(0.dp, 0.dp, area.width, area.height)
            s.maximized = true
        }
        focus(id)
    }

    fun snap(id: Long, target: SnapTarget, area: Area) {
        val s = find(id) ?: return
        if (s.restoreBounds == null) s.restoreBounds = s.bounds
        s.bounds = WindowSnapping.boundsFor(target, area)
        s.maximized = target == SnapTarget.MAXIMIZE
        focus(id)
    }

    /** Organiza as [count] janelas visíveis mais recentes em grade (2 = lado a lado, 4 = mosaico). */
    fun tile(count: Int, area: Area) {
        val visible = windows.filter { !it.minimized }
            .sortedByDescending { it.zOrder }
            .take(count)
        visible.forEachIndexed { index, s ->
            if (s.restoreBounds == null) s.restoreBounds = s.bounds
            s.bounds = WindowSnapping.gridCell(index, visible.size, area)
            s.maximized = false
        }
        visible.firstOrNull()?.let { focus(it.id) }
    }

    /** Arrastar: ao mover uma janela encaixada ou maximizada, ela volta à geometria anterior antes do movimento. */
    fun move(id: Long, dx: Dp, dy: Dp, area: Area) {
        val s = find(id) ?: return
        s.restoreBounds?.let { saved ->
            s.bounds = saved
            s.restoreBounds = null
            s.maximized = false
        }
        val b = s.bounds
        s.bounds = b.copy(
            x = (b.x + dx).clampDp(0.dp, area.width - grip),
            y = (b.y + dy).clampDp(0.dp, area.height - grip)
        )
    }

    fun resize(id: Long, dw: Dp, dh: Dp, area: Area) {
        val s = find(id) ?: return
        if (s.restoreBounds != null) return
        val b = s.bounds
        s.bounds = b.copy(
            width = (b.width + dw).clampDp(WindowSnapping.MinWidth, area.width - b.x),
            height = (b.height + dh).clampDp(WindowSnapping.MinHeight, area.height - b.y)
        )
    }
}

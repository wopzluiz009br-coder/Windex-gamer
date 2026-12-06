package com.windex.gamer.windows

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.Dp

/** Telas internas que podem ser abertas como janelas flutuantes. */
enum class InternalKind(val title: String) {
    LIBRARY("Biblioteca"),
    STREAMING("Streaming"),
    SETTINGS("Configurações")
}

data class Bounds(val x: Dp, val y: Dp, val width: Dp, val height: Dp)

/**
 * Estado de uma janela. [restoreBounds] guarda a geometria anterior ao maximizar
 * ou encaixar, para que a restauração volte exatamente ao tamanho original.
 */
class WindowState(
    val id: Long,
    val kind: InternalKind,
    initialBounds: Bounds,
    z: Long
) {
    val title: String get() = kind.title

    var bounds by mutableStateOf(initialBounds)
    var zOrder by mutableLongStateOf(z)
    var minimized by mutableStateOf(false)
    var maximized by mutableStateOf(false)
    var restoreBounds by mutableStateOf<Bounds?>(null)
}

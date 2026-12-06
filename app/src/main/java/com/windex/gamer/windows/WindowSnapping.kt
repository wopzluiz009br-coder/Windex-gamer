package com.windex.gamer.windows

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Área útil da área de trabalho (sem a barra de tarefas). */
data class Area(val width: Dp, val height: Dp)

enum class SnapTarget {
    LEFT,
    RIGHT,
    MAXIMIZE,
    TOP_LEFT,
    TOP_RIGHT,
    BOTTOM_LEFT,
    BOTTOM_RIGHT
}

object WindowSnapping {
    val MinWidth = 220.dp
    val MinHeight = 160.dp

    fun boundsFor(target: SnapTarget, area: Area): Bounds {
        val halfW = area.width / 2f
        val halfH = area.height / 2f
        val rightW = area.width - halfW
        val bottomH = area.height - halfH
        return when (target) {
            SnapTarget.LEFT -> Bounds(0.dp, 0.dp, halfW, area.height)
            SnapTarget.RIGHT -> Bounds(halfW, 0.dp, rightW, area.height)
            SnapTarget.MAXIMIZE -> Bounds(0.dp, 0.dp, area.width, area.height)
            SnapTarget.TOP_LEFT -> Bounds(0.dp, 0.dp, halfW, halfH)
            SnapTarget.TOP_RIGHT -> Bounds(halfW, 0.dp, rightW, halfH)
            SnapTarget.BOTTOM_LEFT -> Bounds(0.dp, halfH, halfW, bottomH)
            SnapTarget.BOTTOM_RIGHT -> Bounds(halfW, halfH, rightW, bottomH)
        }
    }

    /** Posição da janela [index] numa grade de [count] janelas: 1 coluna se for uma, senão 2 colunas. */
    fun gridCell(index: Int, count: Int, area: Area): Bounds {
        val total = count.coerceAtLeast(1)
        val cols = if (total <= 1) 1 else 2
        val rows = (total + cols - 1) / cols
        val cellW = area.width / cols.toFloat()
        val cellH = area.height / rows.toFloat()
        val col = index % cols
        val row = index / cols
        return Bounds(cellW * col.toFloat(), cellH * row.toFloat(), cellW, cellH)
    }
}

/** Limita [this] ao intervalo [min, max]; se max < min, usa min. Nunca lança exceção. */
internal fun Dp.clampDp(min: Dp, max: Dp): Dp {
    val upper = if (max < min) min else max
    return when {
        this < min -> min
        this > upper -> upper
        else -> this
    }
}

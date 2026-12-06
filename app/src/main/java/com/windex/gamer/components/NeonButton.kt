package com.windex.gamer.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.windex.gamer.ui.GamerColors

/** Botão com borda neon; a borda acende quando recebe foco (D-pad ou teclado). */
@Composable
fun NeonButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(12.dp)
    val borderColor = when {
        !enabled -> GamerColors.Border
        focused -> GamerColors.NeonBlue
        else -> GamerColors.NeonBlueDim.copy(alpha = 0.5f)
    }
    Box(
        modifier = modifier
            .clip(shape)
            .background(if (enabled) GamerColors.NeonBlue.copy(alpha = 0.12f) else GamerColors.Surface)
            .border(1.dp, borderColor, shape)
            .onFocusChanged { focused = it.isFocused }
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (enabled) GamerColors.NeonBlue else GamerColors.TextSecondary,
            fontWeight = FontWeight.SemiBold
        )
    }
}

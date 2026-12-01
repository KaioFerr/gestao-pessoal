package com.gestaopessoal.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gestaopessoal.app.util.formatarMes
import java.time.YearMonth

@Composable
fun SeletorMes(
    mes: YearMonth,
    onAnterior: () -> Unit,
    onProximo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onAnterior) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Mês anterior")
        }
        Text(formatarMes(mes), style = MaterialTheme.typography.titleMedium)
        IconButton(onClick = onProximo) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Próximo mês")
        }
    }
}

@Composable
fun PontoCor(cor: Long, modifier: Modifier = Modifier, tamanho: Dp = 12.dp) {
    Box(
        modifier
            .size(tamanho)
            .clip(CircleShape)
            .background(Color(cor))
    )
}

/** Paleta oferecida ao criar/editar categorias. */
val PALETA_CATEGORIAS: List<Long> = listOf(
    0xFF5C6BC0, 0xFF3949AB, 0xFF1E88E5, 0xFF00897B, 0xFF43A047, 0xFF7CB342,
    0xFFFDD835, 0xFFFB8C00, 0xFFEF6C00, 0xFFE53935, 0xFFD81B60, 0xFF8E24AA,
    0xFF6D4C41, 0xFF757575,
)

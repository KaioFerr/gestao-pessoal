package com.gestaopessoal.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

val VerdePago = Color(0xFF2E7D32)
val VermelhoAtraso = Color(0xFFC62828)

private val Claro = lightColorScheme(
    primary = Color(0xFF1B5E20),
    secondary = Color(0xFF4E6352),
    tertiary = Color(0xFF3A6470),
)

private val Escuro = darkColorScheme(
    primary = Color(0xFF8FD694),
    secondary = Color(0xFFB5CCB7),
    tertiary = Color(0xFFA2CEDB),
)

@Composable
fun GestaoPessoalTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val ctx = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        }
        darkTheme -> Escuro
        else -> Claro
    }
    MaterialTheme(colorScheme = colorScheme, content = content)
}

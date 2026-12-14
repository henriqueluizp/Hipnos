package com.hipnos.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val Fundo = Color(0xFF171A18)
private val Painel = Color(0xFF222623)
private val Dialogo = Color(0xFF2C312D)
private val Texto = Color(0xFFF2F0E8)
private val Apoio = Color(0xFFA8A89F)
private val Dourado = Color(0xFFB5A35A)

private val Cores = darkColorScheme(
    primary = Dourado,
    onPrimary = Fundo,
    primaryContainer = Painel,
    onPrimaryContainer = Texto,
    secondaryContainer = Painel,
    onSecondaryContainer = Texto,
    tertiaryContainer = Painel,
    onTertiaryContainer = Texto,
    background = Fundo,
    onBackground = Texto,
    surface = Fundo,
    onSurface = Texto,
    surfaceVariant = Painel,
    surfaceContainerLow = Painel,
    surfaceContainer = Painel,
    surfaceContainerHigh = Dialogo,
    surfaceContainerHighest = Painel,
    inverseSurface = Dialogo,
    inverseOnSurface = Texto,
    onSurfaceVariant = Apoio,
    outline = Color(0xFF7A827A),
    outlineVariant = Color(0xFF333834),
    error = Color(0xFFF09A8B),
)

private fun estilo(tamanho: Int, peso: FontWeight = FontWeight.Normal, altura: Int = tamanho + 8) =
    TextStyle(fontSize = tamanho.sp, fontWeight = peso, lineHeight = altura.sp)

private val Letras = Typography(
    displayMedium = estilo(48, FontWeight.Light),
    headlineLarge = estilo(32, FontWeight.Light),
    headlineSmall = estilo(24, FontWeight.Light),
    titleLarge = estilo(22),
    bodyLarge = estilo(16),
    bodyMedium = estilo(14),
    labelLarge = estilo(16, FontWeight.Medium),
    labelSmall = estilo(12),
)

@Composable
fun TemaHipnos(conteudo: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Cores, typography = Letras, content = conteudo)
}

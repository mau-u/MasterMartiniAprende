package com.example.mastermartiniaprende.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = VerdeMartiniClaro,
    onPrimary = CacaoOscuro,
    primaryContainer = VerdeMartini,
    onPrimaryContainer = CremaPastel,

    secondary = DoradoNoche,
    onSecondary = CacaoOscuro,
    secondaryContainer = CacaoMedio,
    onSecondaryContainer = AmarilloMartiniClaro,

    tertiary = TerracotaClara,
    onTertiary = CacaoOscuro,
    tertiaryContainer = CacaoMedio,
    onTertiaryContainer = TerracotaClara,

    error = RojoNoche,
    onError = CacaoOscuro,
    errorContainer = CacaoMedio,
    onErrorContainer = RojoSuave,

    background = CacaoNoche,
    onBackground = CremaPastel,
    surface = CacaoNoche,
    onSurface = CremaPastel,
    surfaceVariant = CacaoMedio,
    onSurfaceVariant = RosaMasa
)

private val LightColorScheme = lightColorScheme(
    primary = VerdeMartini,
    onPrimary = Blanco,
    primaryContainer = VerdeMartiniClaro,
    onPrimaryContainer = VerdeMartiniOscuro,

    secondary = AmarilloMartini,
    onSecondary = CacaoOscuro,
    secondaryContainer = AmarilloMartiniClaro,
    onSecondaryContainer = CacaoOscuro,

    tertiary = Terracota,
    onTertiary = Blanco,
    tertiaryContainer = RosaMasa,
    onTertiaryContainer = CacaoOscuro,

    error = RojoMarca,
    onError = Blanco,
    errorContainer = RojoSuave,
    onErrorContainer = RojoMarca,

    background = CremaPastel,
    onBackground = CacaoOscuro,
    surface = CremaSuperficie,
    onSurface = CacaoOscuro,
    surfaceVariant = RosaMasa,
    onSurfaceVariant = Cacao
)

@Composable
fun MasterMartiniAprendeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

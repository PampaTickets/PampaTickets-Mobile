package br.com.pampatickets.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

enum class PersonaTheme { Marca, Participante, Organizador, Scanner }

@Immutable
data class PampaCustomColors(
    val highlight: Color,
    val sageTint: Color,
    val coxilhaStroke: Color,
    val qrBackground: Color,
    val qrCodeColor: Color,
)

val LocalPampaCustomColors = staticCompositionLocalOf {
    PampaCustomColors(Color.Unspecified, Color.Unspecified, Color.Unspecified, Color.Unspecified, Color.Unspecified)
}

private val DarkScheme = darkColorScheme(
    primary = PampaGreenDark,
    onPrimary = PampaGreenOnDark,
    primaryContainer = PampaPrimaryContainerDark,
    onPrimaryContainer = PampaOnPrimaryContainerDark,
    background = DarkBackground,
    surface = DarkSurface,
    onSurface = Color.White,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerLowest = DarkSurfaceDim,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = ErrorRed,
    onError = Color.White,
)

private val LightScheme = lightColorScheme(
    primary = PampaGreenLight,
    onPrimary = PampaGreenOnLight,
    primaryContainer = PampaPrimaryContainerLight,
    onPrimaryContainer = PampaOnPrimaryContainerLight,
    background = LightBackground,
    surface = LightSurface,
    onSurface = OnSurfaceLight,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerLowest = LightSurfaceDim,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = ErrorRedLight,
    onError = Color.White,
)

@Composable
fun PampaTicketsTheme(
    persona: PersonaTheme = PersonaTheme.Marca,
    content: @Composable () -> Unit,
) {
    val dark = persona != PersonaTheme.Organizador
    val scheme = if (dark) DarkScheme else LightScheme
    val custom = if (dark) {
        PampaCustomColors(PampaGoldDark, SageTintDark, CoxilhaStrokeDark, Color.White, Color(0xFF0C140A))
    } else {
        PampaCustomColors(PampaGoldLight, SageTintLight, CoxilhaStrokeLight, Color.White, Color(0xFF0C140A))
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !dark
            controller.isAppearanceLightNavigationBars = !dark
        }
    }
    CompositionLocalProvider(LocalPampaCustomColors provides custom) {
        MaterialTheme(colorScheme = scheme, typography = PampaTypography, content = content)
    }
}

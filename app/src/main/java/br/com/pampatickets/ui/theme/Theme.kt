package br.com.pampatickets.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

/**
 * Cores da marca que o Material 3 não tem um lugar próprio.
 * Use pelo `LocalPampaCustomColors.current`.
 */
@Immutable
data class PampaCustomColors(
    /** Dourado: preço, lote acabando, ingresso ativo. Usar pouco. */
    val highlight: Color,
    /** Verde para TEXTO (o `primary` é para fundo de botão; em texto pequeno o contraste fica ruim). */
    val textoVerde: Color,
    /** Fundo verde transparente, para chips e selos. */
    val sageTint: Color,
    val sucesso: Color,
    val qrBackground: Color,
    val qrCodeColor: Color,
)

val LocalPampaCustomColors = staticCompositionLocalOf {
    PampaCustomColors(
        Color.Unspecified, Color.Unspecified, Color.Unspecified,
        Color.Unspecified, Color.Unspecified, Color.Unspecified,
    )
}

/** Diz se o tema em uso é o escuro. A tela de login usa para mostrar a arte da marca só no escuro. */
val LocalTemaEscuro = staticCompositionLocalOf { true }

private val EsquemaEscuro = darkColorScheme(
    primary = EscuroVerde,
    onPrimary = EscuroTextoSobreVerde,
    primaryContainer = EscuroVerdeSuave,
    onPrimaryContainer = EscuroTextoSobreVerdeSuave,
    // Sem secondary/tertiary, o Material usa o roxo padrão (ex.: indicador da aba selecionada).
    secondary = EscuroVerde,
    onSecondary = EscuroTextoSobreVerde,
    secondaryContainer = EscuroVerdeSuave,
    onSecondaryContainer = EscuroTextoSobreVerdeSuave,
    tertiary = EscuroVerde,
    onTertiary = EscuroTextoSobreVerde,
    tertiaryContainer = EscuroVerdeSuave,
    onTertiaryContainer = EscuroTextoSobreVerdeSuave,
    background = EscuroFundo,
    onBackground = EscuroTexto,
    surface = EscuroFundo,
    onSurface = EscuroTexto,
    onSurfaceVariant = EscuroTextoSecundario,
    surfaceTint = EscuroVerde,
    surfaceVariant = EscuroCartaoDestaque,
    surfaceContainerLowest = EscuroNoite,
    surfaceContainerLow = EscuroSuperficie,
    surfaceContainer = EscuroCartao,
    surfaceContainerHigh = EscuroCartaoDestaque,
    surfaceContainerHighest = EscuroCartaoDestaque,
    outline = EscuroBorda,
    outlineVariant = EscuroBorda,
    error = EscuroErro,
    onError = EscuroFundo,
    errorContainer = EscuroFundoErro,
    onErrorContainer = EscuroTextoErro,
)

private val EsquemaClaro = lightColorScheme(
    primary = ClaroVerde,
    onPrimary = ClaroTextoSobreVerde,
    primaryContainer = ClaroVerdeSuave,
    onPrimaryContainer = ClaroTextoSobreVerdeSuave,
    secondary = ClaroVerde,
    onSecondary = ClaroTextoSobreVerde,
    secondaryContainer = ClaroVerdeSuave,
    onSecondaryContainer = ClaroTextoSobreVerdeSuave,
    tertiary = ClaroVerde,
    onTertiary = ClaroTextoSobreVerde,
    tertiaryContainer = ClaroVerdeSuave,
    onTertiaryContainer = ClaroTextoSobreVerdeSuave,
    background = ClaroFundo,
    onBackground = ClaroTexto,
    surface = ClaroFundo,
    onSurface = ClaroTexto,
    onSurfaceVariant = ClaroTextoSecundario,
    surfaceTint = ClaroVerde,
    surfaceVariant = ClaroCartaoDestaque,
    surfaceContainerLowest = ClaroCartao,
    surfaceContainerLow = ClaroSuperficie,
    surfaceContainer = ClaroCartao,
    surfaceContainerHigh = ClaroCartaoDestaque,
    surfaceContainerHighest = ClaroCartaoDestaque,
    outline = ClaroBorda,
    outlineVariant = ClaroBorda,
    error = ClaroErro,
    onError = Color.White,
    errorContainer = ClaroFundoErro,
    onErrorContainer = ClaroTextoErro,
)

private val CoresDaMarcaEscuro = PampaCustomColors(
    highlight = EscuroDourado,
    textoVerde = EscuroTextoVerde,
    sageTint = EscuroFundoVerdeTransparente,
    sucesso = EscuroSucesso,
    qrBackground = QrFundo,
    qrCodeColor = QrCodigo,
)

private val CoresDaMarcaClaro = PampaCustomColors(
    highlight = ClaroDourado,
    textoVerde = ClaroTextoVerde,
    sageTint = ClaroVerdeSuave,
    sucesso = ClaroSucesso,
    qrBackground = QrFundo,
    qrCodeColor = QrCodigo,
)

// Cantos arredondados do site: campos com 12 (--pt-r-xl) e cartões com 24 (--pt-r-3xl).
// Os botões do Material 3 já são em pílula, como os do site.
private val FormasDoApp = Shapes(
    extraSmall = RoundedCornerShape(12.dp), // campos de texto, menus
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(24.dp), // cartões
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp), // diálogos
)

/**
 * Tema do app. `escuro` vem da escolha da pessoa (ver `domain/Tema.kt`).
 * Também acerta a cor dos ícones da barra de status para combinar com o fundo.
 */
@Composable
fun PampaTicketsTheme(
    escuro: Boolean,
    content: @Composable () -> Unit,
) {
    val esquemaDeCores = if (escuro) EsquemaEscuro else EsquemaClaro
    val coresDaMarca = if (escuro) CoresDaMarcaEscuro else CoresDaMarcaClaro

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val janela = (view.context as Activity).window
            val barrasDoSistema = WindowCompat.getInsetsController(janela, view)
            barrasDoSistema.isAppearanceLightStatusBars = !escuro
            barrasDoSistema.isAppearanceLightNavigationBars = !escuro
        }
    }

    CompositionLocalProvider(
        LocalPampaCustomColors provides coresDaMarca,
        LocalTemaEscuro provides escuro,
    ) {
        MaterialTheme(
            colorScheme = esquemaDeCores,
            typography = PampaTypography,
            shapes = FormasDoApp,
            content = content,
        )
    }
}

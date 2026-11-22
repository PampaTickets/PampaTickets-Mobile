package br.com.pampatickets.ui.theme

import androidx.compose.ui.res.colorResource
import br.com.pampatickets.R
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

// As cores ficam em res/values/colors.xml (tarefa I12). As funções abaixo
// leem de lá com colorResource e montam as cores do Material 3.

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

@Composable
private fun esquemaEscuro() = darkColorScheme(
    primary = colorResource(R.color.escuro_verde),
    onPrimary = colorResource(R.color.escuro_texto_sobre_verde),
    primaryContainer = colorResource(R.color.escuro_verde_suave),
    onPrimaryContainer = colorResource(R.color.escuro_texto_sobre_verde_suave),
    // Sem secondary/tertiary, o Material usa o roxo padrão (ex.: indicador da aba selecionada).
    secondary = colorResource(R.color.escuro_verde),
    onSecondary = colorResource(R.color.escuro_texto_sobre_verde),
    secondaryContainer = colorResource(R.color.escuro_verde_suave),
    onSecondaryContainer = colorResource(R.color.escuro_texto_sobre_verde_suave),
    tertiary = colorResource(R.color.escuro_verde),
    onTertiary = colorResource(R.color.escuro_texto_sobre_verde),
    tertiaryContainer = colorResource(R.color.escuro_verde_suave),
    onTertiaryContainer = colorResource(R.color.escuro_texto_sobre_verde_suave),
    background = colorResource(R.color.escuro_fundo),
    onBackground = colorResource(R.color.escuro_texto),
    surface = colorResource(R.color.escuro_fundo),
    onSurface = colorResource(R.color.escuro_texto),
    onSurfaceVariant = colorResource(R.color.escuro_texto_secundario),
    surfaceTint = colorResource(R.color.escuro_verde),
    surfaceVariant = colorResource(R.color.escuro_cartao_destaque),
    surfaceContainerLowest = colorResource(R.color.escuro_noite),
    surfaceContainerLow = colorResource(R.color.escuro_superficie),
    surfaceContainer = colorResource(R.color.escuro_cartao),
    surfaceContainerHigh = colorResource(R.color.escuro_cartao_destaque),
    surfaceContainerHighest = colorResource(R.color.escuro_cartao_destaque),
    outline = colorResource(R.color.escuro_borda),
    outlineVariant = colorResource(R.color.escuro_borda),
    error = colorResource(R.color.escuro_erro),
    onError = colorResource(R.color.escuro_fundo),
    errorContainer = colorResource(R.color.escuro_fundo_erro),
    onErrorContainer = colorResource(R.color.escuro_texto_erro),
)

@Composable
private fun esquemaClaro() = lightColorScheme(
    primary = colorResource(R.color.claro_verde),
    onPrimary = colorResource(R.color.claro_texto_sobre_verde),
    primaryContainer = colorResource(R.color.claro_verde_suave),
    onPrimaryContainer = colorResource(R.color.claro_texto_sobre_verde_suave),
    secondary = colorResource(R.color.claro_verde),
    onSecondary = colorResource(R.color.claro_texto_sobre_verde),
    secondaryContainer = colorResource(R.color.claro_verde_suave),
    onSecondaryContainer = colorResource(R.color.claro_texto_sobre_verde_suave),
    tertiary = colorResource(R.color.claro_verde),
    onTertiary = colorResource(R.color.claro_texto_sobre_verde),
    tertiaryContainer = colorResource(R.color.claro_verde_suave),
    onTertiaryContainer = colorResource(R.color.claro_texto_sobre_verde_suave),
    background = colorResource(R.color.claro_fundo),
    onBackground = colorResource(R.color.claro_texto),
    surface = colorResource(R.color.claro_fundo),
    onSurface = colorResource(R.color.claro_texto),
    onSurfaceVariant = colorResource(R.color.claro_texto_secundario),
    surfaceTint = colorResource(R.color.claro_verde),
    surfaceVariant = colorResource(R.color.claro_cartao_destaque),
    surfaceContainerLowest = colorResource(R.color.claro_cartao),
    surfaceContainerLow = colorResource(R.color.claro_superficie),
    surfaceContainer = colorResource(R.color.claro_cartao),
    surfaceContainerHigh = colorResource(R.color.claro_cartao_destaque),
    surfaceContainerHighest = colorResource(R.color.claro_cartao_destaque),
    outline = colorResource(R.color.claro_borda),
    outlineVariant = colorResource(R.color.claro_borda),
    error = colorResource(R.color.claro_erro),
    onError = Color.White,
    errorContainer = colorResource(R.color.claro_fundo_erro),
    onErrorContainer = colorResource(R.color.claro_texto_erro),
)

@Composable
private fun coresDaMarcaEscuro() = PampaCustomColors(
    highlight = colorResource(R.color.escuro_dourado),
    textoVerde = colorResource(R.color.escuro_texto_verde),
    sageTint = colorResource(R.color.escuro_fundo_verde_transparente),
    sucesso = colorResource(R.color.escuro_sucesso),
    qrBackground = colorResource(R.color.qr_fundo),
    qrCodeColor = colorResource(R.color.qr_codigo),
)

@Composable
private fun coresDaMarcaClaro() = PampaCustomColors(
    highlight = colorResource(R.color.claro_dourado),
    textoVerde = colorResource(R.color.claro_texto_verde),
    sageTint = colorResource(R.color.claro_verde_suave),
    sucesso = colorResource(R.color.claro_sucesso),
    qrBackground = colorResource(R.color.qr_fundo),
    qrCodeColor = colorResource(R.color.qr_codigo),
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
    val esquemaDeCores = if (escuro) esquemaEscuro() else esquemaClaro()
    val coresDaMarca = if (escuro) coresDaMarcaEscuro() else coresDaMarcaClaro()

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

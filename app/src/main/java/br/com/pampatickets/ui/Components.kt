package br.com.pampatickets.ui

import androidx.compose.ui.res.stringResource
import br.com.pampatickets.domain.Texto
import br.com.pampatickets.domain.TomDoSelo
import br.com.pampatickets.domain.InfoDoSelo
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Card
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.pampatickets.R
import br.com.pampatickets.domain.formatarDataCurta
import br.com.pampatickets.domain.formatarDiaSemana
import br.com.pampatickets.ui.theme.JetBrainsMonoFontFamily
import br.com.pampatickets.ui.theme.LocalPampaCustomColors

@Composable
fun PampaButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
    ) {
        if (loading) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
        } else {
            Text(text)
        }
    }
}

@Composable
fun PampaOutlinedButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
    ) { Text(text) }
}

/**
 * Cartão padrão do app, igual ao do site: fundo de cartão, borda fina e cantos de 24.
 * Use no lugar do `Card` do Material, que vem sem borda e com outra cor.
 *
 * @param onClick quando informado, o cartão inteiro vira clicável.
 * @param corDaBorda troca a cor da borda para destacar o cartão (ex.: ingresso ativo em dourado).
 */
@Composable
fun PampaCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    corDaBorda: Color? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val cores = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    val borda = if (corDaBorda != null) {
        BorderStroke(1.5.dp, corDaBorda)
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    }
    if (onClick != null) {
        Card(onClick = onClick, modifier = modifier, colors = cores, border = borda, content = content)
    } else {
        Card(modifier = modifier, colors = cores, border = borda, content = content)
    }
}

/**
 * Selo colorido de status (ex.: "Ativo", "Pago", "Cancelado"), como os do site.
 * O texto e o tom vêm de `domain/Status.kt`; aqui só se escolhe a cor de cada tom.
 */
@Composable
fun StatusSelo(selo: InfoDoSelo, modifier: Modifier = Modifier) {
    val coresDaMarca = LocalPampaCustomColors.current
    val cores = MaterialTheme.colorScheme
    val (corDoFundo, corDoTexto) = when (selo.tom) {
        TomDoSelo.Positivo -> coresDaMarca.sageTint to coresDaMarca.textoVerde
        TomDoSelo.Atencao -> coresDaMarca.highlight.copy(alpha = 0.15f) to coresDaMarca.highlight
        TomDoSelo.Negativo -> cores.errorContainer to cores.onErrorContainer
        TomDoSelo.Neutro -> cores.surfaceContainerHigh to cores.onSurfaceVariant
    }
    Text(
        text = stringResource(selo.texto),
        modifier = modifier
            .background(corDoFundo, CircleShape)
            .padding(horizontal = 10.dp, vertical = 3.dp),
        color = corDoTexto,
        style = MaterialTheme.typography.labelSmall,
    )
}

/** Seta de voltar da barra do topo. Use em `navigationIcon` do `TopAppBar`. */
@Composable
fun BotaoVoltar(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.comum_voltar))
    }
}

@Composable
fun PriceText(valor: Double, modifier: Modifier = Modifier) {
    Text(
        text = textoDoPreco(valor),
        modifier = modifier,
        color = LocalPampaCustomColors.current.highlight,
        fontFamily = JetBrainsMonoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
    )
}

@Composable
fun Eyebrow(text: String) {
    Text(
        text = text.uppercase(),
        color = LocalPampaCustomColors.current.textoVerde,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        letterSpacing = 0.8.sp,
    )
}

@Composable
fun DateBlock(iso: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.shapes.small)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(formatarDataCurta(iso).substringAfter(' ').uppercase(), style = MaterialTheme.typography.labelSmall, color = LocalPampaCustomColors.current.textoVerde)
        Text(formatarDataCurta(iso).substringBefore(' '), style = MaterialTheme.typography.headlineMedium)
        Text(formatarDiaSemana(iso), style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun EventCover(colors: List<Long>, modifier: Modifier = Modifier) {
    val brush = Brush.linearGradient(colors.map { Color(it) })
    Box(modifier.background(brush))
}

/** Logo oficial; escolhe a versão de texto claro ou escuro pelo fundo do tema, como o `Logo` da landing. */
@Composable
fun PampaLogo(modifier: Modifier = Modifier, altura: Dp = 28.dp) {
    val fundoEscuro = MaterialTheme.colorScheme.background.luminance() < 0.5f
    Image(
        painter = painterResource(if (fundoEscuro) R.drawable.logo_texto_claro else R.drawable.logo_texto_escuro),
        contentDescription = stringResource(R.string.comum_marca),
        modifier = modifier.height(altura),
        contentScale = ContentScale.FillHeight,
    )
}

/** Arte de fundo da landing (ingressos e fotos de eventos). Usar só atrás de pouco texto. */
@Composable
fun FundoMarca(modifier: Modifier = Modifier, opacidade: Float = 1f) {
    Image(
        painter = painterResource(R.drawable.fundo_escuro),
        contentDescription = null,
        modifier = modifier.fillMaxSize(),
        contentScale = ContentScale.Crop,
        alpha = opacidade,
    )
}

@Composable
fun StatusMessage(
    loading: Boolean,
    error: Texto?,
    empty: Boolean,
    emptyText: String,
    onRetry: () -> Unit,
    content: @Composable () -> Unit,
) {
    when {
        loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        error != null && empty -> Column(
            Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(textoNaTela(error), style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(16.dp))
            PampaButton(stringResource(R.string.comum_tentar_de_novo), onRetry)
        }
        empty -> Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text(emptyText, style = MaterialTheme.typography.bodyLarge)
        }
        else -> content()
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}



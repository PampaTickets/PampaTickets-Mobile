package br.com.pampatickets.ui

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.pampatickets.domain.formatarDataCurta
import br.com.pampatickets.domain.formatarDiaSemana
import br.com.pampatickets.domain.formatarReais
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

@Composable
fun PriceText(valor: Double, modifier: Modifier = Modifier) {
    Text(
        text = formatarReais(valor),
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
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        letterSpacing = 0.8.sp,
    )
}

@Composable
fun DateBlock(iso: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(formatarDataCurta(iso).substringAfter(' ').uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        Text(formatarDataCurta(iso).substringBefore(' '), style = MaterialTheme.typography.headlineMedium)
        Text(formatarDiaSemana(iso), style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun EventCover(colors: List<Long>, modifier: Modifier = Modifier) {
    val brush = Brush.linearGradient(colors.map { Color(it) })
    Box(modifier.background(brush))
}

@Composable
fun CoxilhaBackdrop(modifier: Modifier = Modifier) {
    val stroke = LocalPampaCustomColors.current.coxilhaStroke
    Canvas(modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        repeat(3) { index ->
            val path = Path().apply {
                val base = h * (0.72f + index * 0.08f)
                moveTo(0f, base)
                quadraticTo(w * 0.25f, base - 40f - index * 12, w * 0.5f, base)
                quadraticTo(w * 0.75f, base + 36f, w, base - 16f)
            }
            drawPath(path, stroke, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f))
        }
        drawCircle(stroke, radius = 28f, center = Offset(w * 0.82f, h * 0.22f))
    }
}

@Composable
fun StatusMessage(
    loading: Boolean,
    error: String?,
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
            Text(error, style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(16.dp))
            PampaButton("Tentar de novo", onRetry)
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
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}



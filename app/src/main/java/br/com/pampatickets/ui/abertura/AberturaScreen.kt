package br.com.pampatickets.ui.abertura

import androidx.compose.ui.res.stringResource
import br.com.pampatickets.R
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.dp
import br.com.pampatickets.ui.FundoMarca
import br.com.pampatickets.ui.PampaLogo

/** Quanto tempo a abertura fica na tela, no mínimo, mesmo que o app carregue antes. */
const val DURACAO_MINIMA_DA_ABERTURA_MS = 1600L

/**
 * Abertura do app (tarefa I6): a logo surge sobre a arte escura da marca,
 * como a primeira dobra da landing page. Fica na tela enquanto o app carrega
 * a sessão salva e por pelo menos [DURACAO_MINIMA_DA_ABERTURA_MS].
 */
@Composable
fun AberturaScreen() {
    // A logo começa transparente e um pouco menor, e cresce até o tamanho normal.
    val visibilidade = remember { Animatable(0f) }
    val tamanho = remember { Animatable(0.85f) }
    LaunchedEffect(Unit) {
        tamanho.animateTo(1f, tween(durationMillis = 700))
    }
    LaunchedEffect(Unit) {
        visibilidade.animateTo(1f, tween(durationMillis = 700))
    }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        FundoMarca()
        Column(
            Modifier.alpha(visibilidade.value).scale(tamanho.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PampaLogo(altura = 56.dp)
            Text(
                stringResource(R.string.abertura_slogan),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

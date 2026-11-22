package br.com.pampatickets.ui

import androidx.compose.ui.res.stringResource
import br.com.pampatickets.R
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Barra presa embaixo da tela de compra (revisão visual, tarefa I10): o
 * total à esquerda, em dourado e mono como os preços do site, e o botão da
 * próxima etapa à direita. Fica sempre à vista, sem a pessoa rolar até o fim.
 * Usada no detalhe do evento ("Continuar") e no checkout ("Pagar").
 */
@Composable
fun BarraDoTotal(total: Double, textoDoBotao: String, habilitado: Boolean, carregando: Boolean = false, onClick: () -> Unit) {
    Surface(tonalElevation = 3.dp, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Row(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column {
                Text(stringResource(R.string.comum_total), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                PriceText(total)
            }
            PampaButton(textoDoBotao, onClick, Modifier.weight(1f), enabled = habilitado, loading = carregando)
        }
    }
}

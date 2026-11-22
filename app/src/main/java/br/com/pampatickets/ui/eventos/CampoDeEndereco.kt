package br.com.pampatickets.ui.eventos

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.com.pampatickets.domain.SugestaoDeEndereco
import br.com.pampatickets.ui.PampaCard
import br.com.pampatickets.ui.theme.LocalPampaCustomColors

/**
 * Campo Local do formulário de evento, com busca de endereço (tarefa I7).
 * Enquanto o organizador digita, aparecem sugestões logo abaixo; tocar numa
 * delas preenche local, endereço completo e a posição no mapa. Dá para
 * ignorar as sugestões e deixar o texto digitado como local.
 */
@Composable
fun CampoDeEndereco(
    local: String,
    latitude: Double?,
    longitude: Double?,
    sugestoes: List<SugestaoDeEndereco>,
    buscando: Boolean,
    onLocalMudou: (String) -> Unit,
    onEscolher: (SugestaoDeEndereco) -> Unit,
) {
    OutlinedTextField(
        value = local,
        onValueChange = onLocalMudou,
        label = { Text("Local") },
        placeholder = { Text("Ex.: Parque Farroupilha, Porto Alegre") },
        supportingText = { Text("Digite e escolha uma sugestão para marcar no mapa.") },
        trailingIcon = {
            if (buscando) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
        },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
    if (sugestoes.isNotEmpty()) {
        ListaDeSugestoes(sugestoes, onEscolher)
    }
    if (latitude != null && longitude != null) {
        LocalMarcado(local, latitude, longitude)
    }
}

/** Os lugares encontrados, um por linha, com nome curto e endereço completo. */
@Composable
private fun ListaDeSugestoes(sugestoes: List<SugestaoDeEndereco>, onEscolher: (SugestaoDeEndereco) -> Unit) {
    PampaCard(Modifier.fillMaxWidth()) {
        sugestoes.forEachIndexed { posicao, sugestao ->
            if (posicao > 0) HorizontalDivider()
            Row(
                Modifier.fillMaxWidth().clickable { onEscolher(sugestao) }.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.Place, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column {
                    Text(sugestao.local, style = MaterialTheme.typography.titleSmall)
                    Text(
                        sugestao.enderecoCompleto,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/**
 * Confirma que o local tem posição no mapa e deixa conferir no app de mapas
 * do aparelho (Google Maps ou outro), em vez de pôr um mapa dentro do app.
 */
@Composable
private fun LocalMarcado(local: String, latitude: Double, longitude: Double) {
    val context = LocalContext.current
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = LocalPampaCustomColors.current.sucesso)
        Text("Local marcado no mapa", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        TextButton(onClick = {
            // "geo:" é o endereço padrão do Android para abrir um ponto no app de mapas.
            val endereco = Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude(${Uri.encode(local)})")
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, endereco))
            } catch (_: ActivityNotFoundException) {
                // Aparelho sem app de mapas: o botão simplesmente não faz nada.
            }
        }) { Text("Ver no mapa") }
    }
}

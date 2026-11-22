package br.com.pampatickets.ui.agenda

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.pampatickets.data.AgendaDoCelular
import br.com.pampatickets.ui.PampaButton
import br.com.pampatickets.ui.PampaCard
import br.com.pampatickets.ui.theme.LocalPampaCustomColors

// Peças da opção "colocar meus eventos na agenda" (tarefa I11).

/**
 * Pede a permissão da agenda e, se a pessoa aceitar, liga a opção.
 * Devolve a função que dispara o pedido (o Android mostra a janela dele).
 */
@Composable
private fun rememberLigarComPermissao(vm: AgendaViewModel): () -> Unit {
    val pedido = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { respostas ->
        if (respostas.values.all { it }) vm.ligar()
    }
    return { pedido.launch(AgendaDoCelular.PERMISSOES_DA_AGENDA) }
}

/**
 * Convite na aba Ingressos, para a pessoa descobrir a opção. Aparece até
 * ela ligar ou responder "Agora não"; depois, a opção continua na aba Conta.
 */
@Composable
fun ConviteDaAgenda(vm: AgendaViewModel, modifier: Modifier = Modifier) {
    val automatica by vm.automatica.collectAsState()
    val dispensado by vm.conviteDispensado.collectAsState()
    if (automatica || dispensado) return
    val ligar = rememberLigarComPermissao(vm)
    PampaCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(Icons.Filled.EventAvailable, contentDescription = null, tint = LocalPampaCustomColors.current.textoVerde)
                Text("Seus eventos na agenda", style = MaterialTheme.typography.titleMedium)
            }
            Text(
                "Cada ingresso novo vira um compromisso na agenda do celular, com lembrete 1 dia e 2 horas antes.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(vm::dispensarConvite) { Text("Agora não") }
                PampaButton("Ativar", ligar, Modifier.weight(1f))
            }
        }
    }
}

/** Chave da aba Conta: liga (pedindo a permissão) ou desliga a opção. */
@Composable
fun ChaveDaAgenda(vm: AgendaViewModel) {
    val automatica by vm.automatica.collectAsState()
    val ligar = rememberLigarComPermissao(vm)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Eventos na agenda do celular", style = MaterialTheme.typography.titleMedium)
            Text(
                "Coloca cada ingresso novo na agenda, com lembretes.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = automatica, onCheckedChange = { ligada -> if (ligada) ligar() else vm.desligar() })
    }
}

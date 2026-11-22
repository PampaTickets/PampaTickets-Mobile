package br.com.pampatickets.ui.agenda

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material3.AlertDialog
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
import br.com.pampatickets.data.AgendaDoCelular
import br.com.pampatickets.domain.CompromissoNaAgenda
import br.com.pampatickets.domain.formatarDataLonga
import br.com.pampatickets.domain.formatarHora
import br.com.pampatickets.ui.theme.LocalPampaCustomColors

// Peças da agenda do celular (tarefa I11): a pergunta que aparece quando
// chega um ingresso novo e a chave da aba Conta.

/**
 * "Colocar na agenda?" na tela, logo que o ingresso chega (pagamento
 * aprovado ou cortesia recebida). Ao confirmar, o evento entra na agenda
 * sem abrir outro app. Na primeira vez, o Android pede a permissão da agenda.
 */
@Composable
fun PerguntaDaAgenda(vm: AgendaViewModel) {
    val compromisso by vm.pergunta.collectAsState()
    val atual = compromisso ?: return
    val pedido = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { respostas ->
        if (respostas.values.all { it }) vm.confirmar(atual) else vm.recusar(atual)
    }
    AlertDialog(
        onDismissRequest = { vm.recusar(atual) },
        icon = { Icon(Icons.Filled.EventAvailable, contentDescription = null, tint = LocalPampaCustomColors.current.textoVerde) },
        title = { Text("Colocar na agenda?") },
        text = {
            Column {
                Text(atual.titulo, style = MaterialTheme.typography.titleMedium)
                Text("${formatarDataLonga(atual.inicio.toString())} · ${formatarHora(atual.inicio.toString())}")
                Text(
                    "Com lembrete 1 dia e 2 horas antes.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton({
                if (vm.temPermissao()) vm.confirmar(atual) else pedido.launch(AgendaDoCelular.PERMISSOES_DA_AGENDA)
            }) { Text("Confirmar") }
        },
        dismissButton = { TextButton({ vm.recusar(atual) }) { Text("Agora não") } },
    )
}

/** Chave da aba Conta: coloca todo ingresso novo na agenda sem perguntar. */
@Composable
fun ChaveDaAgenda(vm: AgendaViewModel) {
    val automatica by vm.automatica.collectAsState()
    val pedido = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { respostas ->
        if (respostas.values.all { it }) vm.ligar()
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Agenda sem perguntar", style = MaterialTheme.typography.titleMedium)
            Text(
                "Ligado, cada ingresso novo entra na agenda do celular sozinho. Desligado, o app pergunta.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = automatica,
            onCheckedChange = { ligada -> if (ligada) pedido.launch(AgendaDoCelular.PERMISSOES_DA_AGENDA) else vm.desligar() },
        )
    }
}

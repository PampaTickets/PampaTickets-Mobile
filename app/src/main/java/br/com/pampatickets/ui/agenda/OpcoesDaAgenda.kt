package br.com.pampatickets.ui.agenda

import androidx.compose.ui.res.stringResource
import br.com.pampatickets.R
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
        title = { Text(stringResource(R.string.agenda_pergunta_titulo)) },
        text = {
            Column {
                Text(atual.titulo, style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.ingresso_data_e_hora, formatarDataLonga(atual.inicio.toString()), formatarHora(atual.inicio.toString())))
                Text(
                    stringResource(R.string.agenda_com_lembrete),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton({
                if (vm.temPermissao()) vm.confirmar(atual) else pedido.launch(AgendaDoCelular.PERMISSOES_DA_AGENDA)
            }) { Text(stringResource(R.string.comum_confirmar)) }
        },
        dismissButton = { TextButton({ vm.recusar(atual) }) { Text(stringResource(R.string.comum_agora_nao)) } },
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
            Text(stringResource(R.string.agenda_sem_perguntar), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.agenda_sem_perguntar_dica),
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

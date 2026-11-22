package br.com.pampatickets.ui.participantes

import androidx.compose.ui.res.stringResource
import br.com.pampatickets.R
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.pampatickets.AppContainer
import br.com.pampatickets.data.IngressoOrganizadorResponse
import br.com.pampatickets.domain.filtrarParticipantes
import br.com.pampatickets.domain.resumirParticipantes
import br.com.pampatickets.domain.seloDoIngresso
import br.com.pampatickets.ui.AvatarComIniciais
import br.com.pampatickets.ui.BotaoVoltar
import br.com.pampatickets.ui.CampoDeBusca
import br.com.pampatickets.ui.CartaoDeNumero
import br.com.pampatickets.ui.EstadoVazio
import br.com.pampatickets.ui.PampaCard
import br.com.pampatickets.ui.CarregandoOuErro
import br.com.pampatickets.ui.StatusSelo

/**
 * Participantes do evento (tarefa I9), como a tela Participantes do site:
 * quem tem ingresso, de qual lote e se já entrou. Na portaria, serve para
 * achar alguém pelo nome quando o QR Code não abre.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParticipantesRoute(container: AppContainer, eventoId: String, onVoltar: () -> Unit) {
    val vm: ParticipantesViewModel = viewModel(factory = container.participantesFactory(eventoId))
    val state by vm.state.collectAsState()
    var busca by rememberSaveable { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.participantes_titulo)) },
                navigationIcon = { BotaoVoltar(onVoltar) },
                actions = { IconButton(vm::carregar) { Icon(Icons.Filled.Refresh, contentDescription = stringResource(R.string.comum_atualizar)) } },
            )
        },
    ) { padding ->
        Box(Modifier.padding(padding)) {
            CarregandoOuErro(state.carregando, state.erro, vm::carregar) {
                if (state.ingressos.isEmpty()) {
                    EstadoVazio(
                        icone = Icons.Filled.Groups,
                        titulo = stringResource(R.string.participantes_ninguem),
                        texto = stringResource(R.string.participantes_ninguem_dica),
                    )
                } else {
                    ListaDeParticipantes(state.ingressos, busca) { busca = it }
                }
            }
        }
    }
}

@Composable
private fun ListaDeParticipantes(ingressos: List<IngressoOrganizadorResponse>, busca: String, onBuscaMudou: (String) -> Unit) {
    val resumo = resumirParticipantes(ingressos)
    val encontrados = filtrarParticipantes(ingressos, busca)
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CartaoDeNumero("${resumo.ingressos}", stringResource(R.string.participantes_ingressos), Modifier.weight(1f))
                CartaoDeNumero("${resumo.entraram}", stringResource(R.string.participantes_entraram), Modifier.weight(1f), destaque = true)
                CartaoDeNumero("${resumo.faltamEntrar}", stringResource(R.string.participantes_faltam), Modifier.weight(1f))
            }
        }
        item { CampoDeBusca(busca, onBuscaMudou, stringResource(R.string.participantes_buscar)) }
        if (encontrados.isEmpty()) {
            item {
                Text(
                    stringResource(R.string.participantes_nao_encontrado, busca.trim()),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp),
                )
            }
        }
        items(encontrados, key = { it.id }) { ingresso -> LinhaDoParticipante(ingresso) }
    }
}

@Composable
private fun LinhaDoParticipante(ingresso: IngressoOrganizadorResponse) {
    PampaCard(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AvatarComIniciais(ingresso.participanteNome, tamanho = 40.dp)
            Column(Modifier.weight(1f)) {
                Text(ingresso.participanteNome, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    ingresso.participanteEmail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(ingresso.loteNome, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            StatusSelo(seloDoIngresso(ingresso.status))
        }
    }
}

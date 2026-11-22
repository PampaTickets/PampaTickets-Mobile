package br.com.pampatickets.ui.organizador

import androidx.compose.ui.res.stringResource
import br.com.pampatickets.R
import br.com.pampatickets.ui.textoNaTela
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.pampatickets.AppContainer
import br.com.pampatickets.data.EventoResponse
import br.com.pampatickets.domain.formatarDiaEHora
import br.com.pampatickets.domain.resumirEventos
import br.com.pampatickets.domain.seloDoEvento
import br.com.pampatickets.ui.CapaDoEvento
import br.com.pampatickets.ui.CartaoDeNumero
import br.com.pampatickets.ui.EstadoVazio
import br.com.pampatickets.ui.LinhaComIcone
import br.com.pampatickets.ui.PampaCard
import br.com.pampatickets.ui.PampaLogo
import br.com.pampatickets.ui.StatusSelo
import br.com.pampatickets.ui.TituloDaSecao
import br.com.pampatickets.ui.theme.LocalPampaCustomColors

/**
 * Tela inicial do organizador, na aba Eventos (tarefa I6). De cima para baixo:
 * números dos eventos (publicados, rascunhos, encerrados), o evento da
 * portaria em destaque com atalhos para Scanner, Painel e Fotos, e a lista
 * de todos os eventos. O botão "Novo evento" fica sempre visível.
 *
 * Usa o mesmo [OrganizadorViewModel] de antes.
 */
@Composable
fun EventosOrganizadorRoute(
    container: AppContainer,
    onNovoEvento: () -> Unit,
    onGerenciar: (eventoId: String) -> Unit,
    onAbrirFotos: (eventoId: String) -> Unit,
    onIrParaAba: (aba: String) -> Unit,
) {
    val vm: OrganizadorViewModel = viewModel(factory = container.organizadorFactory)
    val state by vm.state.collectAsState()
    // Recarrega ao voltar para a aba, para mostrar um evento recém-criado ou alterado.
    LaunchedEffect(Unit) { vm.refresh() }
    val eventoDaPortaria = state.eventos.find { it.id == state.selecionadoId }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNovoEvento,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.org_novo_evento)) },
            )
        },
    ) { padding ->
        LazyColumn(
            Modifier.padding(padding).fillMaxSize(),
            // Espaço embaixo para o último cartão não ficar atrás do botão "Novo evento".
            contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item { Cabecalho() }
            when {
                state.loading && state.eventos.isEmpty() -> item {
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                }
                state.error != null && state.eventos.isEmpty() -> item {
                    EstadoVazio(Icons.Filled.Event, stringResource(R.string.org_erro_ao_carregar), state.error?.let { textoNaTela(it) }.orEmpty(), botao = stringResource(R.string.comum_tentar_de_novo), onBotao = vm::refresh)
                }
                state.eventos.isEmpty() -> item {
                    EstadoVazio(
                        Icons.Filled.Event,
                        stringResource(R.string.org_primeiro_evento),
                        stringResource(R.string.org_primeiro_evento_dica),
                        botao = stringResource(R.string.org_novo_evento),
                        onBotao = onNovoEvento,
                    )
                }
                else -> {
                    item { ResumoDosNumeros(state.eventos) }
                    item {
                        EventoDaPortaria(
                            evento = eventoDaPortaria,
                            onScanner = { onIrParaAba("scanner") },
                            onPainel = { onIrParaAba("painel") },
                            onFotos = { eventoDaPortaria?.let { onAbrirFotos(it.id) } },
                        )
                    }
                    item { TituloDaSecao(stringResource(R.string.org_todos_os_eventos)) }
                    items(state.eventos, key = { it.id }) { evento ->
                        CartaoDeEventoDoOrganizador(
                            evento,
                            naPortaria = evento.id == state.selecionadoId,
                            onUsarNaPortaria = { vm.selecionar(evento.id) },
                            onGerenciar = { onGerenciar(evento.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Cabecalho() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        PampaLogo(altura = 28.dp)
        Text(stringResource(R.string.org_seus_eventos), style = MaterialTheme.typography.headlineLarge)
    }
}

/** Três cartões com os números dos eventos, lado a lado. */
@Composable
private fun ResumoDosNumeros(eventos: List<EventoResponse>) {
    val resumo = resumirEventos(eventos)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CartaoDeNumero("${resumo.publicados}", stringResource(R.string.org_publicados), Modifier.weight(1f), destaque = true)
        CartaoDeNumero("${resumo.rascunhos}", stringResource(R.string.org_rascunhos), Modifier.weight(1f))
        CartaoDeNumero("${resumo.encerrados}", stringResource(R.string.org_encerrados), Modifier.weight(1f))
    }
}

/**
 * O evento escolhido para a portaria, com atalhos. É o evento que o Scanner
 * e o Painel usam; sem ele, as duas abas pedem para escolher um evento.
 */
@Composable
private fun EventoDaPortaria(
    evento: EventoResponse?,
    onScanner: () -> Unit,
    onPainel: () -> Unit,
    onFotos: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TituloDaSecao(stringResource(R.string.org_evento_da_portaria))
        if (evento == null) {
            PampaCard(Modifier.fillMaxWidth()) {
                Text(
                    stringResource(R.string.org_portaria_dica),
                    Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            return
        }
        PampaCard(Modifier.fillMaxWidth(), corDaBorda = MaterialTheme.colorScheme.primary) {
            Box(Modifier.fillMaxWidth().height(140.dp)) {
                CapaDoEvento(evento, Modifier.fillMaxSize(), escurecerEmbaixo = true)
                Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                    Text(evento.nome, style = MaterialTheme.typography.titleLarge, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    LinhaComIcone(Icons.Filled.CalendarMonth, formatarDiaEHora(evento.dataInicio), Color.White)
                }
            }
            Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Atalho(Icons.Filled.QrCodeScanner, stringResource(R.string.org_atalho_scanner), onScanner, Modifier.weight(1f))
                Atalho(Icons.Filled.BarChart, stringResource(R.string.org_atalho_painel), onPainel, Modifier.weight(1f))
                Atalho(Icons.Filled.PhotoLibrary, stringResource(R.string.org_atalho_fotos), onFotos, Modifier.weight(1f))
            }
        }
    }
}

/** Botão de atalho com ícone em cima e texto embaixo. */
@Composable
private fun Atalho(icone: ImageVector, texto: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(onClick, modifier, contentPadding = PaddingValues(vertical = 10.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icone, contentDescription = null)
            Text(texto, style = MaterialTheme.typography.labelSmall)
        }
    }
}

/** Evento da lista: capa à esquerda, dados à direita e as ações embaixo. */
@Composable
private fun CartaoDeEventoDoOrganizador(
    evento: EventoResponse,
    naPortaria: Boolean,
    onUsarNaPortaria: () -> Unit,
    onGerenciar: () -> Unit,
) {
    PampaCard(Modifier.fillMaxWidth(), onClick = onGerenciar) {
        Row(Modifier.height(110.dp)) {
            CapaDoEvento(evento, Modifier.width(96.dp).fillMaxHeight())
            Column(Modifier.weight(1f).padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(evento.nome, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                LinhaComIcone(Icons.Filled.CalendarMonth, formatarDiaEHora(evento.dataInicio))
                LinhaComIcone(Icons.Filled.Place, evento.local)
                StatusSelo(seloDoEvento(evento.status))
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            if (naPortaria) {
                Text(
                    stringResource(R.string.org_na_portaria),
                    Modifier.padding(start = 12.dp).weight(1f),
                    style = MaterialTheme.typography.labelLarge,
                    color = LocalPampaCustomColors.current.textoVerde,
                )
            } else {
                TextButton(onUsarNaPortaria, Modifier.weight(1f)) { Text(stringResource(R.string.org_usar_na_portaria)) }
            }
            TextButton(onGerenciar) { Text(stringResource(R.string.org_gerenciar)) }
        }
    }
}

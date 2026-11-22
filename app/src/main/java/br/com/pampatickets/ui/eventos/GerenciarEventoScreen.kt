package br.com.pampatickets.ui.eventos

import androidx.compose.ui.res.stringResource
import br.com.pampatickets.R
import br.com.pampatickets.ui.textoNaTela
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.pampatickets.AppContainer
import br.com.pampatickets.data.EventoResponse
import br.com.pampatickets.data.LoteResponse
import br.com.pampatickets.domain.InfoDoSelo
import br.com.pampatickets.domain.TomDoSelo
import br.com.pampatickets.domain.eventoAindaAberto
import br.com.pampatickets.domain.formatarDataHora
import br.com.pampatickets.domain.formatarReaisSempre
import br.com.pampatickets.domain.fracaoVendida
import br.com.pampatickets.domain.nomeDoTipoDeLote
import br.com.pampatickets.domain.podeEncerrar
import br.com.pampatickets.domain.podePublicar
import br.com.pampatickets.domain.seloDoEvento
import br.com.pampatickets.ui.BotaoVoltar
import br.com.pampatickets.ui.CapaDoEvento
import br.com.pampatickets.ui.DialogoDeConfirmacao
import br.com.pampatickets.ui.LinhaComIcone
import br.com.pampatickets.ui.PampaButton
import br.com.pampatickets.ui.PampaCard
import br.com.pampatickets.ui.StatusMessage
import br.com.pampatickets.ui.StatusSelo
import br.com.pampatickets.ui.TituloDaSecao
import br.com.pampatickets.ui.theme.JetBrainsMonoFontFamily
import br.com.pampatickets.ui.theme.LocalPampaCustomColors

/** Ações que pedem confirmação antes de executar. */
private sealed interface Confirmacao {
    data object EncerrarEvento : Confirmacao
    data object CancelarEvento : Confirmacao
    data class ExcluirLote(val lote: LoteResponse) : Confirmacao
}

/** Para onde a tela do evento leva. Juntos num lugar só para a rota não ter dez parâmetros. */
class DestinosDoEvento(
    val voltar: () -> Unit,
    val editar: () -> Unit,
    val novoLote: () -> Unit,
    val editarLote: (loteId: String) -> Unit,
    val fotos: () -> Unit,
    val cupons: () -> Unit,
    val cortesias: () -> Unit,
    val participantes: () -> Unit,
)

/**
 * Tela de um evento do organizador (tarefas I5 e I9). Abre pelo botão
 * "Gerenciar" na aba Eventos e reúne tudo o que dá para fazer com o evento,
 * na ordem em que o organizador costuma precisar:
 * 1. o que é o evento (capa, status, data, local);
 * 2. o próximo passo do status (publicar, ou encerrar depois que acontecer);
 * 3. atalhos para as outras telas (cupons, cortesias, participantes, fotos);
 * 4. os lotes de ingressos;
 * 5. no fim, a ação sem volta (cancelar), longe dos botões do dia a dia.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GerenciarEventoRoute(container: AppContainer, eventoId: String, destinos: DestinosDoEvento) {
    val vm: GerenciarEventoViewModel = viewModel(factory = container.gerenciarEventoFactory(eventoId))
    val state by vm.state.collectAsState()
    var confirmacao by remember { mutableStateOf<Confirmacao?>(null) }

    // Roda toda vez que a tela aparece, inclusive ao voltar da edição ou de
    // um lote, para mostrar os dados atualizados.
    LaunchedEffect(Unit) { vm.carregar() }

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.gerenciar_titulo)) }, navigationIcon = { BotaoVoltar(destinos.voltar) }) },
    ) { padding ->
        Box(Modifier.padding(padding)) {
            val evento = state.evento
            StatusMessage(state.carregando, state.erroAoCarregar, evento == null, stringResource(R.string.gerenciar_nao_encontrado), vm::carregar) {
                if (evento != null) {
                    ConteudoDoEvento(evento, state, vm, destinos) { confirmacao = it }
                }
            }
        }
    }

    DialogoDaConfirmacao(
        confirmacao = confirmacao,
        onConfirmar = { acao ->
            when (acao) {
                Confirmacao.EncerrarEvento -> vm.encerrar()
                Confirmacao.CancelarEvento -> vm.cancelar()
                is Confirmacao.ExcluirLote -> vm.excluirLote(acao.lote)
            }
            confirmacao = null
        },
        onFechar = { confirmacao = null },
    )
}

@Composable
private fun ConteudoDoEvento(
    evento: EventoResponse,
    state: GerenciarEventoUi,
    vm: GerenciarEventoViewModel,
    destinos: DestinosDoEvento,
    onPedirConfirmacao: (Confirmacao) -> Unit,
) {
    val aberto = eventoAindaAberto(evento.status)
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { CabecalhoDoEvento(evento) }
        item {
            ProximoPasso(
                evento = evento,
                processando = state.processando,
                onPublicar = vm::publicar,
                onEncerrar = { onPedirConfirmacao(Confirmacao.EncerrarEvento) },
            )
        }
        state.erroDaAcao?.let { erro -> item { Text(textoNaTela(erro), color = MaterialTheme.colorScheme.error) } }
        item { AtalhosDoEvento(aberto, destinos) }
        item {
            TituloDaSecao(
                stringResource(R.string.gerenciar_lotes),
                Modifier.padding(top = 8.dp),
                acao = if (aberto) stringResource(R.string.gerenciar_novo_lote) else null,
                onAcao = destinos.novoLote,
            )
        }
        if (state.lotes.isEmpty()) {
            item {
                Text(
                    stringResource(R.string.gerenciar_sem_lotes),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        items(state.lotes, key = { it.id }) { lote ->
            CartaoDoLote(
                lote = lote,
                podeMexer = aberto,
                onEditar = { destinos.editarLote(lote.id) },
                onTrocarAtivo = { vm.trocarAtivoDoLote(lote) },
                onExcluir = { onPedirConfirmacao(Confirmacao.ExcluirLote(lote)) },
            )
        }
        if (aberto) {
            item {
                TextButton(
                    { onPedirConfirmacao(Confirmacao.CancelarEvento) },
                    Modifier.fillMaxWidth().padding(top = 16.dp),
                    enabled = !state.processando,
                ) { Text(stringResource(R.string.gerenciar_cancelar_evento), color = MaterialTheme.colorScheme.error) }
            }
        }
    }
}

/** Capa com o nome por cima, e embaixo o status, a data e o local. */
@Composable
private fun CabecalhoDoEvento(evento: EventoResponse) {
    PampaCard(Modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(140.dp)) {
            CapaDoEvento(evento, Modifier.matchParentSize(), escurecerEmbaixo = true)
            Text(
                evento.nome,
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
            )
        }
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            StatusSelo(seloDoEvento(evento.status))
            LinhaComIcone(Icons.Filled.CalendarMonth, stringResource(R.string.gerenciar_periodo, formatarDataHora(evento.dataInicio), formatarDataHora(evento.dataFim)))
            LinhaComIcone(Icons.Filled.Place, evento.local)
        }
    }
}

/**
 * O botão principal muda com o status: rascunho publica; publicado pode ser
 * encerrado depois do evento. Encerrado e cancelado não têm próximo passo.
 */
@Composable
private fun ProximoPasso(evento: EventoResponse, processando: Boolean, onPublicar: () -> Unit, onEncerrar: () -> Unit) {
    when {
        podePublicar(evento.status) -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                stringResource(R.string.gerenciar_rascunho_aviso),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            PampaButton(stringResource(R.string.gerenciar_publicar), onPublicar, loading = processando)
        }
        podeEncerrar(evento.status) -> OutlinedButton(onEncerrar, Modifier.fillMaxWidth(), enabled = !processando) {
            Text(stringResource(R.string.gerenciar_encerrar))
        }
    }
}

/** Grade de atalhos com ícone, como os atalhos do evento da portaria. */
@Composable
private fun AtalhosDoEvento(aberto: Boolean, destinos: DestinosDoEvento) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Atalho(Icons.Filled.Groups, stringResource(R.string.gerenciar_participantes), destinos.participantes, Modifier.weight(1f))
            Atalho(Icons.Filled.LocalOffer, stringResource(R.string.gerenciar_cupons), destinos.cupons, Modifier.weight(1f))
            Atalho(Icons.Filled.CardGiftcard, stringResource(R.string.gerenciar_cortesias), destinos.cortesias, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Atalho(Icons.Filled.PhotoLibrary, stringResource(R.string.gerenciar_fotos), destinos.fotos, Modifier.weight(1f))
            // Evento encerrado ou cancelado fica só para consulta.
            if (aberto) {
                Atalho(Icons.Filled.Edit, stringResource(R.string.gerenciar_editar_dados), destinos.editar, Modifier.weight(2f))
            } else {
                Box(Modifier.weight(2f))
            }
        }
    }
}

@Composable
private fun Atalho(icone: ImageVector, texto: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(onClick, modifier, contentPadding = PaddingValues(vertical = 12.dp, horizontal = 4.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icone, contentDescription = null)
            Text(texto, style = MaterialTheme.typography.labelMedium, maxLines = 1)
        }
    }
}

/**
 * Um lote: nome e tipo, preço em mono, barra de vendas e o menu (⋮) com
 * editar, ligar/desligar e excluir. Lote desligado aparece com selo.
 */
@Composable
private fun CartaoDoLote(lote: LoteResponse, podeMexer: Boolean, onEditar: () -> Unit, onTrocarAtivo: () -> Unit, onExcluir: () -> Unit) {
    PampaCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(lote.nome, style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(nomeDoTipoDeLote(lote.tipo)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(
                    formatarReaisSempre(lote.preco),
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.titleMedium,
                    color = LocalPampaCustomColors.current.highlight,
                )
                if (podeMexer) MenuDoLote(lote.ativo, onEditar, onTrocarAtivo, onExcluir)
            }
            LinearProgressIndicator(
                progress = { fracaoVendida(lote.quantidadeVendida, lote.quantidadeTotal) },
                modifier = Modifier.fillMaxWidth(),
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    stringResource(R.string.gerenciar_vendidos, lote.quantidadeVendida, lote.quantidadeTotal),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                if (!lote.ativo) StatusSelo(InfoDoSelo(R.string.status_desligado, TomDoSelo.Neutro))
            }
            Text(
                stringResource(R.string.gerenciar_vendas_periodo, formatarDataHora(lote.dataInicioVenda), formatarDataHora(lote.dataFimVenda)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun MenuDoLote(ativo: Boolean, onEditar: () -> Unit, onTrocarAtivo: () -> Unit, onExcluir: () -> Unit) {
    var aberto by remember { mutableStateOf(false) }
    Box {
        IconButton({ aberto = true }) { Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.gerenciar_opcoes_lote)) }
        DropdownMenu(expanded = aberto, onDismissRequest = { aberto = false }) {
            DropdownMenuItem(text = { Text(stringResource(R.string.comum_editar)) }, onClick = { aberto = false; onEditar() })
            DropdownMenuItem(
                text = { Text(stringResource(if (ativo) R.string.gerenciar_desligar_vendas else R.string.gerenciar_ligar_vendas)) },
                onClick = { aberto = false; onTrocarAtivo() },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.comum_excluir), color = MaterialTheme.colorScheme.error) },
                onClick = { aberto = false; onExcluir() },
            )
        }
    }
}

/** Pergunta antes de encerrar, cancelar o evento ou excluir um lote. */
@Composable
private fun DialogoDaConfirmacao(confirmacao: Confirmacao?, onConfirmar: (Confirmacao) -> Unit, onFechar: () -> Unit) {
    when (confirmacao) {
        null -> Unit
        Confirmacao.EncerrarEvento -> DialogoDeConfirmacao(
            titulo = stringResource(R.string.gerenciar_encerrar_pergunta),
            texto = stringResource(R.string.gerenciar_encerrar_texto),
            textoDoBotao = stringResource(R.string.gerenciar_encerrar_botao),
            onConfirmar = { onConfirmar(confirmacao) },
            onFechar = onFechar,
            destrutiva = false,
        )
        Confirmacao.CancelarEvento -> DialogoDeConfirmacao(
            titulo = stringResource(R.string.gerenciar_cancelar_pergunta),
            texto = stringResource(R.string.gerenciar_cancelar_texto),
            textoDoBotao = stringResource(R.string.gerenciar_cancelar_evento),
            onConfirmar = { onConfirmar(confirmacao) },
            onFechar = onFechar,
        )
        is Confirmacao.ExcluirLote -> DialogoDeConfirmacao(
            titulo = stringResource(R.string.gerenciar_excluir_lote_pergunta, confirmacao.lote.nome),
            texto = stringResource(R.string.gerenciar_excluir_lote_texto),
            textoDoBotao = stringResource(R.string.comum_excluir),
            onConfirmar = { onConfirmar(confirmacao) },
            onFechar = onFechar,
        )
    }
}

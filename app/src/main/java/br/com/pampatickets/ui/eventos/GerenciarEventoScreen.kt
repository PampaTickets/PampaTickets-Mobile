package br.com.pampatickets.ui.eventos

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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.pampatickets.AppContainer
import br.com.pampatickets.data.EventoResponse
import br.com.pampatickets.data.LoteResponse
import br.com.pampatickets.domain.eventoAindaAberto
import br.com.pampatickets.domain.formatarDataHora
import br.com.pampatickets.domain.formatarReaisSempre
import br.com.pampatickets.domain.nomeDoTipoDeLote
import br.com.pampatickets.domain.podePublicar
import br.com.pampatickets.domain.seloDoEvento
import br.com.pampatickets.ui.BotaoVoltar
import br.com.pampatickets.ui.PampaButton
import br.com.pampatickets.ui.PampaCard
import br.com.pampatickets.ui.PampaOutlinedButton
import br.com.pampatickets.ui.StatusMessage
import br.com.pampatickets.ui.StatusSelo

/** Ações que pedem confirmação antes de executar. */
private sealed interface Confirmacao {
    data object CancelarEvento : Confirmacao
    data class ExcluirLote(val lote: LoteResponse) : Confirmacao
}

/**
 * Tela de um evento do organizador (tarefa I5). Abre pelo botão "Gerenciar"
 * na aba Eventos e reúne tudo o que dá para fazer com o evento: editar os
 * dados, publicar, cancelar, criar e excluir lotes e abrir as fotos.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GerenciarEventoRoute(
    container: AppContainer,
    eventoId: String,
    onVoltar: () -> Unit,
    onEditar: () -> Unit,
    onNovoLote: () -> Unit,
    onAbrirFotos: () -> Unit,
) {
    val vm: GerenciarEventoViewModel = viewModel(factory = container.gerenciarEventoFactory(eventoId))
    val state by vm.state.collectAsState()
    var confirmacao by remember { mutableStateOf<Confirmacao?>(null) }

    // Roda toda vez que a tela aparece, inclusive ao voltar da edição ou do
    // novo lote, para mostrar os dados atualizados.
    LaunchedEffect(Unit) { vm.carregar() }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Gerenciar evento") }, navigationIcon = { BotaoVoltar(onVoltar) })
        },
    ) { padding ->
        Box(Modifier.padding(padding)) {
            val evento = state.evento
            StatusMessage(state.carregando, state.erroAoCarregar, evento == null, "Evento não encontrado.", vm::carregar) {
                if (evento != null) {
                    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        item { DadosDoEvento(evento) }
                        item {
                            AcoesDoEvento(
                                evento = evento,
                                processando = state.processando,
                                erro = state.erroDaAcao,
                                onEditar = onEditar,
                                onPublicar = vm::publicar,
                                onCancelar = { confirmacao = Confirmacao.CancelarEvento },
                                onAbrirFotos = onAbrirFotos,
                            )
                        }
                        item { CabecalhoDosLotes(eventoAindaAberto(evento.status), onNovoLote) }
                        if (state.lotes.isEmpty()) {
                            item { Text("Nenhum lote ainda. Crie um lote para poder vender ingressos.") }
                        }
                        items(state.lotes, key = { it.id }) { lote ->
                            LoteCard(lote, onExcluir = { confirmacao = Confirmacao.ExcluirLote(lote) })
                        }
                    }
                }
            }
        }
    }

    DialogoDeConfirmacao(
        confirmacao = confirmacao,
        onConfirmar = { acao ->
            when (acao) {
                Confirmacao.CancelarEvento -> vm.cancelar()
                is Confirmacao.ExcluirLote -> vm.excluirLote(acao.lote)
            }
            confirmacao = null
        },
        onFechar = { confirmacao = null },
    )
}

@Composable
private fun DadosDoEvento(evento: EventoResponse) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(evento.nome, style = MaterialTheme.typography.headlineMedium)
        StatusSelo(seloDoEvento(evento.status))
        Text("${formatarDataHora(evento.dataInicio)} até ${formatarDataHora(evento.dataFim)}")
        Text(evento.local, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (!evento.descricao.isNullOrBlank()) {
            Text(evento.descricao, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/** Os botões mudam conforme o status: só rascunho publica; encerrado ou cancelado não edita. */
@Composable
private fun AcoesDoEvento(
    evento: EventoResponse,
    processando: Boolean,
    erro: String?,
    onEditar: () -> Unit,
    onPublicar: () -> Unit,
    onCancelar: () -> Unit,
    onAbrirFotos: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (podePublicar(evento.status)) {
            Text(
                "Este evento está em rascunho e ainda não aparece no app. Crie pelo menos um lote e publique.",
                style = MaterialTheme.typography.bodyMedium,
            )
            PampaButton("Publicar evento", onPublicar, loading = processando)
        }
        if (eventoAindaAberto(evento.status)) {
            PampaOutlinedButton("Editar dados do evento", onEditar)
        }
        PampaOutlinedButton("Fotos do evento", onAbrirFotos)
        if (eventoAindaAberto(evento.status)) {
            TextButton(onCancelar, Modifier.fillMaxWidth(), enabled = !processando) {
                Text("Cancelar evento", color = MaterialTheme.colorScheme.error)
            }
        }
        erro?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
}

@Composable
private fun CabecalhoDosLotes(podeCriar: Boolean, onNovoLote: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("Lotes de ingressos", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        if (podeCriar) {
            TextButton(onNovoLote) { Text("+ Novo lote") }
        }
    }
}

@Composable
private fun LoteCard(lote: LoteResponse, onExcluir: () -> Unit) {
    PampaCard(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("${lote.nome} · ${nomeDoTipoDeLote(lote.tipo)}", style = MaterialTheme.typography.titleSmall)
                Text(formatarReaisSempre(lote.preco))
                Text("${lote.quantidadeVendida} de ${lote.quantidadeTotal} vendidos", style = MaterialTheme.typography.bodyMedium)
                Text(
                    "Vendas: ${formatarDataHora(lote.dataInicioVenda)} até ${formatarDataHora(lote.dataFimVenda)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (!lote.ativo) {
                    Text("Desativado", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
            IconButton(onExcluir) { Icon(Icons.Filled.Delete, contentDescription = "Excluir lote") }
        }
    }
}

/** Pergunta antes de cancelar o evento ou excluir um lote, que não têm volta. */
@Composable
private fun DialogoDeConfirmacao(
    confirmacao: Confirmacao?,
    onConfirmar: (Confirmacao) -> Unit,
    onFechar: () -> Unit,
) {
    if (confirmacao == null) return
    val (titulo, texto, botao) = when (confirmacao) {
        Confirmacao.CancelarEvento -> Triple(
            "Cancelar este evento?",
            "O evento sai do ar para os participantes. Não dá para desfazer.",
            "Cancelar evento",
        )
        is Confirmacao.ExcluirLote -> Triple(
            "Excluir o lote ${confirmacao.lote.nome}?",
            "O lote some do evento. Se o servidor não permitir (ex.: já tem vendas), o motivo aparece na tela.",
            "Excluir",
        )
    }
    AlertDialog(
        onDismissRequest = onFechar,
        title = { Text(titulo) },
        text = { Text(texto) },
        confirmButton = {
            TextButton({ onConfirmar(confirmacao) }) { Text(botao, color = MaterialTheme.colorScheme.error) }
        },
        dismissButton = { TextButton(onFechar) { Text("Voltar") } },
    )
}

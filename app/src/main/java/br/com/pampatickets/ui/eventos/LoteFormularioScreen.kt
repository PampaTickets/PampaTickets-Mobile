package br.com.pampatickets.ui.eventos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.pampatickets.AppContainer
import br.com.pampatickets.data.TipoLote
import br.com.pampatickets.domain.CamposDoLote
import br.com.pampatickets.domain.nomeDoTipoDeLote
import br.com.pampatickets.ui.BotaoVoltar
import br.com.pampatickets.ui.PampaButton

/**
 * Formulário de lote de ingressos (tarefas I5 e I9): cria um lote novo ou
 * edita um existente. Um lote é um grupo de ingressos com o mesmo preço e
 * período de venda (ex.: "1º lote, Inteira").
 *
 * @param loteId `null` para criar; o id do lote para editar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoteFormularioRoute(
    container: AppContainer,
    eventoId: String,
    loteId: String?,
    onVoltar: () -> Unit,
) {
    val vm: LoteFormularioViewModel = viewModel(factory = container.loteFormularioFactory(eventoId, loteId))
    val state by vm.state.collectAsState()

    // Lote salvo: volta para a tela do evento, que recarrega a lista.
    LaunchedEffect(state.salvo) {
        if (state.salvo) onVoltar()
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(if (vm.editando) "Editar lote" else "Novo lote") }, navigationIcon = { BotaoVoltar(onVoltar) })
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (state.carregando) {
                CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
            } else {
                CamposDoLoteForm(state.campos, vm::alterarCampos)
                state.erro?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                PampaButton(if (vm.editando) "Salvar alterações" else "Criar lote", vm::salvar, loading = state.salvando)
            }
        }
    }
}

@Composable
private fun CamposDoLoteForm(campos: CamposDoLote, onMudou: (CamposDoLote) -> Unit) {
    CampoDeTexto("Nome do lote", campos.nome, { onMudou(campos.copy(nome = it)) }, dica = "Ex.: 1º lote")
    EscolhaDoTipo(campos.tipo) { onMudou(campos.copy(tipo = it)) }
    CampoDeTexto("Preço (R$)", campos.preco, { onMudou(campos.copy(preco = it)) }, KeyboardType.Decimal, dica = "Ex.: 50,00 ou 0 para grátis")
    CampoDeTexto("Quantidade de ingressos", campos.quantidade, { onMudou(campos.copy(quantidade = it)) }, KeyboardType.Number)
    CampoDataHora("Início das vendas", campos.inicioVenda) { onMudou(campos.copy(inicioVenda = it)) }
    CampoDataHora("Fim das vendas", campos.fimVenda) { onMudou(campos.copy(fimVenda = it)) }
}

/** Inteira, meia ou promocional, como botões de seleção lado a lado. */
@Composable
private fun EscolhaDoTipo(tipoEscolhido: TipoLote, onEscolher: (TipoLote) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TipoLote.entries.forEach { tipo ->
            FilterChip(
                selected = tipo == tipoEscolhido,
                onClick = { onEscolher(tipo) },
                label = { Text(nomeDoTipoDeLote(tipo)) },
            )
        }
    }
}

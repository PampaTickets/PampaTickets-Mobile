package br.com.pampatickets.ui.eventos

import androidx.compose.ui.res.stringResource
import br.com.pampatickets.R
import br.com.pampatickets.ui.textoNaTela
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.pampatickets.AppContainer
import br.com.pampatickets.domain.CamposDoEvento
import br.com.pampatickets.ui.BotaoVoltar
import br.com.pampatickets.ui.PampaButton

/**
 * Formulário de evento do organizador (tarefa I5): criar um evento novo ou
 * editar um existente. O evento novo nasce em rascunho; para vender, o
 * organizador cria um lote e publica na tela de gerenciar.
 *
 * @param eventoId `null` para criar; o id do evento para editar.
 * @param onSalvo recebe o id do evento salvo.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventoFormularioRoute(
    container: AppContainer,
    eventoId: String?,
    onVoltar: () -> Unit,
    onSalvo: (eventoId: String) -> Unit,
) {
    val vm: EventoFormularioViewModel = viewModel(factory = container.eventoFormularioFactory(eventoId))
    val state by vm.state.collectAsState()

    // Quando o backend aceita, sai do formulário.
    LaunchedEffect(state.eventoSalvoId) {
        val idSalvo = state.eventoSalvoId
        if (idSalvo != null) onSalvo(idSalvo)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(if (vm.editando) R.string.form_editar_evento else R.string.form_novo_evento)) },
                navigationIcon = { BotaoVoltar(onVoltar) },
            )
        },
    ) { padding ->
        if (state.carregando) {
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CamposDoEventoForm(state, vm)
                state.erro?.let { Text(textoNaTela(it), color = MaterialTheme.colorScheme.error) }
                PampaButton(
                    stringResource(if (vm.editando) R.string.comum_salvar_alteracoes else R.string.form_criar_evento),
                    vm::salvar,
                    loading = state.salvando,
                )
            }
        }
    }
}

/**
 * Os campos do evento, na mesma ordem do site: o que é, quando e onde.
 * Cada mudança manda ao ViewModel uma cópia dos campos com o campo alterado.
 */
@Composable
private fun CamposDoEventoForm(state: EventoFormularioUi, vm: EventoFormularioViewModel) {
    val campos = state.campos
    val onMudou: (CamposDoEvento) -> Unit = vm::alterarCampos
    CampoDeTexto(stringResource(R.string.form_nome_evento), campos.nome, { onMudou(campos.copy(nome = it)) })
    CampoDeTexto(stringResource(R.string.form_descricao), campos.descricao, { onMudou(campos.copy(descricao = it)) }, umaLinha = false)
    CampoDataHora(stringResource(R.string.form_inicio), campos.inicio) { onMudou(campos.copy(inicio = it)) }
    CampoDataHora(stringResource(R.string.form_fim), campos.fim) { onMudou(campos.copy(fim = it)) }
    CampoDeEndereco(
        local = campos.local,
        latitude = campos.latitude,
        longitude = campos.longitude,
        sugestoes = state.sugestoesDeEndereco,
        buscando = state.buscandoEndereco,
        onLocalMudou = vm::alterarLocal,
        onEscolher = vm::escolherEndereco,
    )
    CampoDeTexto(stringResource(R.string.form_endereco_completo), campos.enderecoCompleto, { onMudou(campos.copy(enderecoCompleto = it)) })
}

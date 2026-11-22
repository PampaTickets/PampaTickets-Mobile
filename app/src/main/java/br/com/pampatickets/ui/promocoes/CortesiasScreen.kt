package br.com.pampatickets.ui.promocoes

import androidx.compose.ui.res.stringResource
import br.com.pampatickets.R
import androidx.compose.ui.res.pluralStringResource
import br.com.pampatickets.ui.textoNaTela
import br.com.pampatickets.domain.Texto
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.pampatickets.AppContainer
import br.com.pampatickets.data.CortesiaResponse
import br.com.pampatickets.data.LoteResponse
import br.com.pampatickets.domain.formatarDataHora
import br.com.pampatickets.ui.AvatarComIniciais
import br.com.pampatickets.ui.BotaoVoltar
import br.com.pampatickets.ui.DialogoDeConfirmacao
import br.com.pampatickets.ui.EstadoVazio
import br.com.pampatickets.ui.PampaButton
import br.com.pampatickets.ui.PampaCard
import br.com.pampatickets.ui.CarregandoOuErro

/**
 * Cortesias do evento (tarefa I9), como a tela Cortesias do site: ingressos
 * grátis para convidados. O organizador escolhe o lote e o e-mail de quem
 * ganha; o ingresso vai direto para a carteira dessa pessoa.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CortesiasRoute(container: AppContainer, eventoId: String, onVoltar: () -> Unit) {
    val vm: CortesiasViewModel = viewModel(factory = container.cortesiasFactory(eventoId))
    val state by vm.state.collectAsState()
    var formularioAberto by rememberSaveable { mutableStateOf(false) }
    var cortesiaParaCancelar by remember { mutableStateOf<CortesiaResponse?>(null) }

    // Cortesia emitida: fecha o formulário. A nova já aparece no topo da lista.
    LaunchedEffect(state.emitida) {
        if (state.emitida) {
            formularioAberto = false
            vm.fecharFormulario()
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.cortesias_titulo)) }, navigationIcon = { BotaoVoltar(onVoltar) }) },
        floatingActionButton = {
            if (!state.carregando && state.erroAoCarregar == null) {
                ExtendedFloatingActionButton(
                    onClick = { formularioAberto = true },
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text(stringResource(R.string.cortesias_emitir)) },
                )
            }
        },
    ) { padding ->
        Box(Modifier.padding(padding)) {
            CarregandoOuErro(state.carregando, state.erroAoCarregar, vm::carregar) {
                if (state.cortesias.isEmpty()) {
                    EstadoVazio(
                        icone = Icons.Filled.CardGiftcard,
                        titulo = stringResource(R.string.cortesias_nenhuma),
                        texto = stringResource(R.string.cortesias_nenhuma_dica),
                    )
                } else {
                    ListaDeCortesias(state, onCancelar = { cortesiaParaCancelar = it })
                }
            }
        }
    }

    if (formularioAberto) {
        FormularioDeCortesia(
            lotes = state.lotes.filter { it.ativo },
            emitindo = state.emitindo,
            erro = state.erroNaEmissao,
            onEmitir = vm::emitir,
            onFechar = {
                formularioAberto = false
                vm.fecharFormulario()
            },
        )
    }

    val cortesia = cortesiaParaCancelar
    if (cortesia != null) {
        DialogoDeConfirmacao(
            titulo = stringResource(R.string.cortesias_cancelar_pergunta, cortesia.beneficiadoNome),
            texto = stringResource(R.string.cortesias_cancelar_texto),
            textoDoBotao = stringResource(R.string.cortesias_cancelar),
            onConfirmar = {
                vm.cancelar(cortesia)
                cortesiaParaCancelar = null
            },
            onFechar = { cortesiaParaCancelar = null },
        )
    }
}

@Composable
private fun ListaDeCortesias(state: CortesiasUi, onCancelar: (CortesiaResponse) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                pluralStringResource(R.plurals.quantidade_de_cortesias, state.cortesias.size, state.cortesias.size),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        state.erroDaAcao?.let { erro ->
            item { Text(textoNaTela(erro), color = MaterialTheme.colorScheme.error) }
        }
        items(state.cortesias, key = { it.id }) { cortesia ->
            CartaoDaCortesia(cortesia) { onCancelar(cortesia) }
        }
    }
}

@Composable
private fun CartaoDaCortesia(cortesia: CortesiaResponse, onCancelar: () -> Unit) {
    PampaCard(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AvatarComIniciais(cortesia.beneficiadoNome, tamanho = 40.dp)
            Column(Modifier.weight(1f)) {
                Text(cortesia.beneficiadoNome, style = MaterialTheme.typography.titleMedium)
                Text(cortesia.beneficiadoEmail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    stringResource(R.string.cortesias_lote_e_data, cortesia.loteNome, formatarDataHora(cortesia.emitidaEm)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onCancelar) { Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cortesias_cancelar)) }
        }
    }
}

/**
 * Formulário que sobe de baixo da tela: lote, e-mail e motivo (opcional).
 * Os campos ficam guardados aqui até emitir, e somem ao fechar.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun FormularioDeCortesia(
    lotes: List<LoteResponse>,
    emitindo: Boolean,
    erro: Texto?,
    onEmitir: (loteId: String?, email: String, motivo: String) -> Unit,
    onFechar: () -> Unit,
) {
    // Com um lote só, ele já vem escolhido.
    var loteEscolhido by rememberSaveable { mutableStateOf(lotes.singleOrNull()?.id) }
    var email by rememberSaveable { mutableStateOf("") }
    var motivo by rememberSaveable { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onFechar, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            Modifier.padding(horizontal = 16.dp).padding(bottom = 16.dp).navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.cortesias_emitir), style = MaterialTheme.typography.titleLarge)
            if (lotes.isEmpty()) {
                Text(stringResource(R.string.cortesias_sem_lote_ativo), color = MaterialTheme.colorScheme.error)
                return@Column
            }
            Text(stringResource(R.string.cortesias_de_qual_lote), style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                lotes.forEach { lote ->
                    FilterChip(selected = lote.id == loteEscolhido, onClick = { loteEscolhido = lote.id }, label = { Text(lote.nome) })
                }
            }
            OutlinedTextField(
                email,
                { email = it },
                label = { Text(stringResource(R.string.cortesias_email)) },
                supportingText = { Text(stringResource(R.string.cortesias_email_ajuda)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                motivo,
                { motivo = it.take(500) },
                label = { Text(stringResource(R.string.cortesias_motivo)) },
                placeholder = { Text(stringResource(R.string.cortesias_motivo_dica)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            erro?.let { Text(textoNaTela(it), color = MaterialTheme.colorScheme.error) }
            PampaButton(stringResource(R.string.cortesias_emitir), { onEmitir(loteEscolhido, email, motivo) }, loading = emitindo)
        }
    }
}

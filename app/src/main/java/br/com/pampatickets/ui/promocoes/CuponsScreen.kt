package br.com.pampatickets.ui.promocoes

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.pampatickets.AppContainer
import br.com.pampatickets.data.CupomResponse
import br.com.pampatickets.domain.formatarDataHora
import br.com.pampatickets.domain.seloDoCupom
import br.com.pampatickets.domain.textoDoDesconto
import br.com.pampatickets.domain.textoDosUsos
import br.com.pampatickets.ui.BotaoVoltar
import br.com.pampatickets.ui.DialogoDeConfirmacao
import br.com.pampatickets.ui.EstadoVazio
import br.com.pampatickets.ui.PampaCard
import br.com.pampatickets.ui.CarregandoOuErro
import br.com.pampatickets.ui.StatusSelo
import br.com.pampatickets.ui.theme.JetBrainsMonoFontFamily
import br.com.pampatickets.ui.theme.LocalPampaCustomColors

/**
 * Cupons de desconto do evento (tarefa I9), como a tela Cupons do site.
 * Cada cupom mostra o código, o desconto, quantas vezes foi usado e até
 * quando vale. O botão liga e desliga o cupom; tocar no cartão abre a edição.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CuponsRoute(
    container: AppContainer,
    eventoId: String,
    onVoltar: () -> Unit,
    onNovoCupom: () -> Unit,
    onEditarCupom: (cupomId: String) -> Unit,
) {
    val vm: CuponsViewModel = viewModel(factory = container.cuponsFactory(eventoId))
    val state by vm.state.collectAsState()
    var cupomParaExcluir by remember { mutableStateOf<CupomResponse?>(null) }

    LaunchedEffect(Unit) { vm.carregar() }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Cupons") }, navigationIcon = { BotaoVoltar(onVoltar) }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNovoCupom,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Novo cupom") },
            )
        },
    ) { padding ->
        Box(Modifier.padding(padding)) {
            CarregandoOuErro(state.carregando, state.erroAoCarregar, vm::carregar) {
                if (state.cupons.isEmpty()) {
                    EstadoVazio(
                        icone = Icons.Filled.LocalOffer,
                        titulo = "Nenhum cupom ainda",
                        texto = "Crie um código de desconto para divulgar o evento. O participante digita o código na hora de pagar.",
                    )
                } else {
                    ListaDeCupons(state, vm::trocarAtivo, onEditarCupom, onExcluir = { cupomParaExcluir = it })
                }
            }
        }
    }

    val cupom = cupomParaExcluir
    if (cupom != null) {
        DialogoDeConfirmacao(
            titulo = "Excluir o cupom ${cupom.codigo}?",
            texto = "O código para de funcionar no checkout. Se ele já foi usado, prefira desligar.",
            textoDoBotao = "Excluir",
            onConfirmar = {
                vm.excluir(cupom)
                cupomParaExcluir = null
            },
            onFechar = { cupomParaExcluir = null },
        )
    }
}

@Composable
private fun ListaDeCupons(
    state: CuponsUi,
    onTrocarAtivo: (CupomResponse) -> Unit,
    onEditar: (cupomId: String) -> Unit,
    onExcluir: (CupomResponse) -> Unit,
) {
    // O espaço de baixo deixa o último cartão acima do botão "Novo cupom".
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        state.erroDaAcao?.let { erro ->
            item { Text(erro, color = MaterialTheme.colorScheme.error) }
        }
        items(state.cupons, key = { it.id }) { cupom ->
            CartaoDoCupom(cupom, { onTrocarAtivo(cupom) }, { onEditar(cupom.id) }, { onExcluir(cupom) })
        }
    }
}

/** Código em fonte mono (como no site), desconto em destaque e os detalhes embaixo. */
@Composable
private fun CartaoDoCupom(cupom: CupomResponse, onTrocarAtivo: () -> Unit, onEditar: () -> Unit, onExcluir: () -> Unit) {
    PampaCard(Modifier.fillMaxWidth(), onClick = onEditar) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    cupom.codigo,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
                Switch(checked = cupom.ativo, onCheckedChange = { onTrocarAtivo() })
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "${textoDoDesconto(cupom.tipoDesconto, cupom.valorDesconto)} de desconto",
                    style = MaterialTheme.typography.titleMedium,
                    color = LocalPampaCustomColors.current.textoVerde,
                )
                StatusSelo(seloDoCupom(cupom))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(textoDosUsos(cupom.quantidadeUsada, cupom.quantidadeMaxima), style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "Vale até ${formatarDataHora(cupom.validoAte)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onExcluir) { Icon(Icons.Filled.Delete, contentDescription = "Excluir cupom") }
            }
        }
    }
}

package br.com.pampatickets.ui.compra

import androidx.compose.ui.res.stringResource
import br.com.pampatickets.R
import br.com.pampatickets.ui.textoNaTela
import androidx.annotation.StringRes
import br.com.pampatickets.ui.textoDoPreco
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Pix
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.pampatickets.AppContainer
import br.com.pampatickets.data.MetodoPagamento
import br.com.pampatickets.domain.formatarReaisSempre
import br.com.pampatickets.domain.normalizarCodigoDoCupom
import br.com.pampatickets.ui.BarraDoTotal
import br.com.pampatickets.ui.BotaoVoltar
import br.com.pampatickets.ui.InfoRow
import br.com.pampatickets.ui.PampaCard
import br.com.pampatickets.ui.participante.CheckoutUi
import br.com.pampatickets.ui.participante.CheckoutViewModel
import br.com.pampatickets.ui.theme.LocalPampaCustomColors

/**
 * Checkout do participante, reorganizado na revisão visual (tarefa I10).
 * A tela segue a ordem em que a pessoa decide: o que está comprando, se tem
 * cupom, como vai pagar. O total e o botão "Pagar" ficam presos embaixo,
 * sempre à vista, para a pessoa não precisar rolar até o fim.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutRoute(container: AppContainer, eventoId: String, onVoltar: () -> Unit, onPedidoCriado: (pedidoId: String) -> Unit) {
    val vm: CheckoutViewModel = viewModel(key = "checkout-$eventoId", factory = container.checkoutFactory(eventoId))
    val state by vm.state.collectAsState()
    val total = state.cupom?.valorFinal ?: vm.subtotal()

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.checkout_titulo)) }, navigationIcon = { BotaoVoltar(onVoltar) }) },
        bottomBar = {
            BarraDoTotal(
                total = total,
                textoDoBotao = stringResource(R.string.checkout_pagar),
                habilitado = state.quantidades.any { it.value > 0 },
                carregando = state.submitting || state.loading,
                onClick = { vm.comprar(onPedidoCriado) },
            )
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ResumoDoPedido(state, vm.subtotal())
            CampoDoCupom(state, vm::validarCupom)
            Text(stringResource(R.string.checkout_como_pagar), style = MaterialTheme.typography.titleLarge)
            MetodoPagamento.entries.forEach { metodo ->
                OpcaoDePagamento(metodo, selecionado = metodo == state.metodo) { vm.metodo(metodo) }
            }
            state.error?.let { Text(textoNaTela(it), color = MaterialTheme.colorScheme.error) }
        }
    }
}

/** Evento, ingressos escolhidos (quantidade × preço) e quem está comprando. */
@Composable
private fun ResumoDoPedido(state: CheckoutUi, subtotal: Double) {
    PampaCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(state.evento?.nome ?: stringResource(R.string.checkout_seu_pedido), style = MaterialTheme.typography.titleLarge)
            state.lotes.filter { (state.quantidades[it.id] ?: 0) > 0 }.forEach { lote ->
                InfoRow(stringResource(R.string.checkout_item, state.quantidades[lote.id] ?: 0, lote.nome), textoDoPreco(lote.preco * (state.quantidades[lote.id] ?: 0)))
            }
            HorizontalDivider(Modifier.padding(vertical = 4.dp))
            InfoRow(stringResource(R.string.checkout_subtotal), textoDoPreco(subtotal))
            state.cupom?.let { cupom ->
                InfoRow(stringResource(R.string.checkout_cupom, cupom.codigo), stringResource(R.string.checkout_desconto, formatarReaisSempre(cupom.valorDescontoAplicado)))
            }
            HorizontalDivider(Modifier.padding(vertical = 4.dp))
            InfoRow(stringResource(R.string.checkout_comprador), state.compradorNome)
            InfoRow(stringResource(R.string.comum_documento), state.compradorDocumento)
        }
    }
}

/**
 * Campo do cupom com o botão "Aplicar" ao lado, em vez de um botão grande
 * embaixo. Com o cupom aceito, aparece a confirmação em verde.
 */
@Composable
private fun CampoDoCupom(state: CheckoutUi, onAplicar: (String) -> Unit) {
    var codigo by rememberSaveable { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = codigo,
                onValueChange = { codigo = normalizarCodigoDoCupom(it) },
                label = { Text(stringResource(R.string.checkout_cupom_de_desconto)) },
                leadingIcon = { Icon(Icons.Filled.LocalOffer, contentDescription = null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                modifier = Modifier.weight(1f),
            )
            OutlinedButton({ onAplicar(codigo) }, enabled = codigo.length >= 3 && !state.submitting) { Text(stringResource(R.string.checkout_aplicar)) }
        }
        state.cupom?.let { cupom ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = LocalPampaCustomColors.current.sucesso)
                Text(
                    stringResource(R.string.checkout_cupom_aplicado, cupom.codigo, formatarReaisSempre(cupom.valorDescontoAplicado)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = LocalPampaCustomColors.current.textoVerde,
                )
            }
        }
    }
}

/** Um jeito de pagar como cartão selecionável: ícone, nome, explicação e a marca de escolhido. */
@Composable
private fun OpcaoDePagamento(metodo: MetodoPagamento, selecionado: Boolean, onEscolher: () -> Unit) {
    val corDaBorda = if (selecionado) MaterialTheme.colorScheme.primary else null
    PampaCard(Modifier.fillMaxWidth(), onClick = onEscolher, corDaBorda = corDaBorda) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Icon(iconeDoMetodo(metodo), contentDescription = null, tint = LocalPampaCustomColors.current.textoVerde)
            Column(Modifier.weight(1f)) {
                Text(stringResource(nomeDoMetodo(metodo)), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(ajudaDoMetodo(metodo)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(
                if (selecionado) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                contentDescription = if (selecionado) stringResource(R.string.checkout_escolhido) else null,
                tint = if (selecionado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
            )
        }
    }
}

@StringRes
private fun nomeDoMetodo(metodo: MetodoPagamento): Int = when (metodo) {
    MetodoPagamento.PIX -> R.string.pagamento_metodo_pix
    MetodoPagamento.CREDIT_CARD -> R.string.pagamento_metodo_cartao
    MetodoPagamento.BOLETO -> R.string.pagamento_metodo_boleto
}

@StringRes
private fun ajudaDoMetodo(metodo: MetodoPagamento): Int = when (metodo) {
    MetodoPagamento.PIX -> R.string.pagamento_ajuda_pix
    MetodoPagamento.CREDIT_CARD -> R.string.pagamento_ajuda_cartao
    MetodoPagamento.BOLETO -> R.string.pagamento_ajuda_boleto
}

private fun iconeDoMetodo(metodo: MetodoPagamento): ImageVector = when (metodo) {
    MetodoPagamento.PIX -> Icons.Filled.Pix
    MetodoPagamento.CREDIT_CARD -> Icons.Filled.CreditCard
    MetodoPagamento.BOLETO -> Icons.Filled.Receipt
}

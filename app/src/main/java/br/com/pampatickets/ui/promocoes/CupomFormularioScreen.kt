package br.com.pampatickets.ui.promocoes

import androidx.compose.ui.res.stringResource
import br.com.pampatickets.R
import br.com.pampatickets.ui.textoNaTela
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.pampatickets.AppContainer
import br.com.pampatickets.data.TipoDesconto
import br.com.pampatickets.domain.CamposDoCupom
import br.com.pampatickets.domain.nomeDoTipoDeDesconto
import br.com.pampatickets.domain.normalizarCodigoDoCupom
import br.com.pampatickets.ui.BotaoVoltar
import br.com.pampatickets.ui.PampaButton
import br.com.pampatickets.ui.eventos.CampoDataHora
import br.com.pampatickets.ui.eventos.CampoDeTexto

/**
 * Formulário de cupom de desconto (tarefa I9). Na edição, o código fica
 * travado: o backend não deixa trocar, porque ele pode já ter sido divulgado.
 *
 * @param cupomId `null` para criar; o id do cupom para editar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CupomFormularioRoute(container: AppContainer, eventoId: String, cupomId: String?, onVoltar: () -> Unit) {
    val vm: CupomFormularioViewModel = viewModel(factory = container.cupomFormularioFactory(eventoId, cupomId))
    val state by vm.state.collectAsState()

    // Cupom salvo: volta para a lista, que recarrega sozinha.
    LaunchedEffect(state.salvo) {
        if (state.salvo) onVoltar()
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(if (vm.editando) R.string.cupom_editar else R.string.cupons_novo)) }, navigationIcon = { BotaoVoltar(onVoltar) })
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (state.carregando) {
                CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
            } else {
                CamposDoCupomForm(state.campos, vm.editando, vm::alterarCampos)
                state.erro?.let { Text(textoNaTela(it), color = MaterialTheme.colorScheme.error) }
                PampaButton(stringResource(if (vm.editando) R.string.comum_salvar_alteracoes else R.string.cupom_criar), vm::salvar, loading = state.salvando)
            }
        }
    }
}

@Composable
private fun CamposDoCupomForm(campos: CamposDoCupom, editando: Boolean, onMudou: (CamposDoCupom) -> Unit) {
    OutlinedTextField(
        value = campos.codigo,
        // Maiúsculas e sem espaço enquanto digita: o participante vê o código igualzinho.
        onValueChange = { onMudou(campos.copy(codigo = normalizarCodigoDoCupom(it))) },
        label = { Text(stringResource(R.string.cupom_codigo)) },
        placeholder = { Text(stringResource(R.string.cupom_codigo_dica)) },
        supportingText = { Text(stringResource(if (editando) R.string.cupom_codigo_nao_muda else R.string.cupom_codigo_ajuda)) },
        enabled = !editando,
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
        modifier = Modifier.fillMaxWidth(),
    )
    Text(stringResource(R.string.cupom_tipo), style = MaterialTheme.typography.titleMedium)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TipoDesconto.entries.forEach { tipo ->
            FilterChip(
                selected = tipo == campos.tipo,
                onClick = { onMudou(campos.copy(tipo = tipo)) },
                label = { Text(stringResource(nomeDoTipoDeDesconto(tipo))) },
            )
        }
    }
    val rotuloDoValor = stringResource(if (campos.tipo == TipoDesconto.PERCENTUAL) R.string.cupom_desconto_porcentagem else R.string.cupom_desconto_reais)
    CampoDeTexto(rotuloDoValor, campos.valor, { onMudou(campos.copy(valor = it)) }, KeyboardType.Decimal)
    CampoDeTexto(
        stringResource(R.string.cupom_limite),
        campos.limiteDeUsos,
        { onMudou(campos.copy(limiteDeUsos = it.filter { letra -> letra.isDigit() })) },
        KeyboardType.Number,
        dica = stringResource(R.string.cupom_limite_dica),
    )
    CampoDataHora(stringResource(R.string.cupom_vale_ate), campos.validoAte) { onMudou(campos.copy(validoAte = it)) }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.cupom_ligado), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.cupom_ligado_ajuda),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = campos.ativo, onCheckedChange = { onMudou(campos.copy(ativo = it)) })
    }
}

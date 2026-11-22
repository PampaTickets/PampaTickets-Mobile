package br.com.pampatickets.ui.promocoes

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
            TopAppBar(title = { Text(if (vm.editando) "Editar cupom" else "Novo cupom") }, navigationIcon = { BotaoVoltar(onVoltar) })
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
                state.erro?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                PampaButton(if (vm.editando) "Salvar alterações" else "Criar cupom", vm::salvar, loading = state.salvando)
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
        label = { Text("Código") },
        placeholder = { Text("Ex.: PAMPA10") },
        supportingText = { Text(if (editando) "O código não muda depois de criado." else "É o que o participante digita para ganhar o desconto.") },
        enabled = !editando,
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
        modifier = Modifier.fillMaxWidth(),
    )
    Text("Tipo de desconto", style = MaterialTheme.typography.titleMedium)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TipoDesconto.entries.forEach { tipo ->
            FilterChip(
                selected = tipo == campos.tipo,
                onClick = { onMudou(campos.copy(tipo = tipo)) },
                label = { Text(nomeDoTipoDeDesconto(tipo)) },
            )
        }
    }
    val rotuloDoValor = if (campos.tipo == TipoDesconto.PERCENTUAL) "Desconto (%)" else "Desconto (R$)"
    CampoDeTexto(rotuloDoValor, campos.valor, { onMudou(campos.copy(valor = it)) }, KeyboardType.Decimal)
    CampoDeTexto(
        "Limite de usos (opcional)",
        campos.limiteDeUsos,
        { onMudou(campos.copy(limiteDeUsos = it.filter { letra -> letra.isDigit() })) },
        KeyboardType.Number,
        dica = "Vazio = sem limite",
    )
    CampoDataHora("Vale até", campos.validoAte) { onMudou(campos.copy(validoAte = it)) }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Cupom ligado", style = MaterialTheme.typography.titleMedium)
            Text(
                "Desligado, o código para de funcionar até ser ligado de novo.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = campos.ativo, onCheckedChange = { onMudou(campos.copy(ativo = it)) })
    }
}

package br.com.pampatickets.ui

import androidx.compose.ui.res.stringResource
import br.com.pampatickets.R
import br.com.pampatickets.domain.Texto
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Peças usadas pelas telas de gestão do organizador (tarefa I9): cupons,
// cortesias, participantes e lotes.

/**
 * Pergunta antes de uma ação sem volta (excluir, cancelar). O botão de
 * confirmar fica vermelho quando [destrutiva] é verdadeiro, para a pessoa
 * perceber que é sério; "Voltar" sempre fecha sem fazer nada.
 */
@Composable
fun DialogoDeConfirmacao(
    titulo: String,
    texto: String,
    textoDoBotao: String,
    onConfirmar: () -> Unit,
    onFechar: () -> Unit,
    destrutiva: Boolean = true,
) {
    val corDoBotao = if (destrutiva) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    AlertDialog(
        onDismissRequest = onFechar,
        title = { Text(titulo) },
        text = { Text(texto) },
        confirmButton = { TextButton(onConfirmar) { Text(textoDoBotao, color = corDoBotao) } },
        dismissButton = { TextButton(onFechar) { Text(stringResource(R.string.comum_voltar)) } },
    )
}

/**
 * Mostra a roda de carregando, ou o erro com "Tentar de novo", ou o
 * conteúdo da tela. Lista vazia é responsabilidade do conteúdo, que sabe
 * qual convite mostrar (ex.: "Nenhum cupom ainda").
 */
@Composable
fun CarregandoOuErro(carregando: Boolean, erro: Texto?, onTentarDeNovo: () -> Unit, conteudo: @Composable () -> Unit) {
    when {
        carregando -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        erro != null -> Column(
            Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(textoNaTela(erro), style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(16.dp))
            PampaButton(stringResource(R.string.comum_tentar_de_novo), onTentarDeNovo)
        }
        else -> conteudo()
    }
}

/** Campo de busca com lupa e um "x" para limpar quando há texto. */
@Composable
fun CampoDeBusca(texto: String, onTextoMudou: (String) -> Unit, dica: String, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = texto,
        onValueChange = onTextoMudou,
        placeholder = { Text(dica) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
            if (texto.isNotEmpty()) {
                IconButton({ onTextoMudou("") }) { Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.comum_limpar_busca)) }
            }
        },
        singleLine = true,
        modifier = modifier.fillMaxWidth(),
    )
}

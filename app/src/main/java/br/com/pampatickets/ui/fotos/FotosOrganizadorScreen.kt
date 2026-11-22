package br.com.pampatickets.ui.fotos

import androidx.compose.ui.res.stringResource
import br.com.pampatickets.R
import br.com.pampatickets.ui.textoNaTela
import br.com.pampatickets.domain.Texto
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.pampatickets.AppContainer
import br.com.pampatickets.data.FotoResponse
import br.com.pampatickets.domain.TAMANHO_MAXIMO_DA_FOTO_EM_MB
import br.com.pampatickets.ui.BotaoVoltar
import br.com.pampatickets.ui.PampaButton
import br.com.pampatickets.ui.StatusMessage
import coil3.compose.AsyncImage

/**
 * Tela "Fotos do evento" do organizador (tarefa I3). Abre pelo botão do Painel,
 * para o evento escolhido na aba Eventos.
 *
 * Mostra a grade das fotos publicadas, envia novas pelo seletor de fotos do
 * Android e exclui uma foto depois de pedir confirmação.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FotosOrganizadorRoute(container: AppContainer, eventoId: String, onVoltar: () -> Unit) {
    val vm: FotosOrganizadorViewModel = viewModel(factory = container.fotosOrganizadorFactory(eventoId))
    val state by vm.state.collectAsState()

    // Seletor de fotos do próprio Android: não pede permissão de acesso à
    // galeria e deixa escolher várias de uma vez. O tipo e o tamanho de cada
    // foto são conferidos depois, no FotosRepository.
    val seletorDeFotos = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(),
    ) { fotosEscolhidas -> vm.enviarFotos(fotosEscolhidas) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.fotos_titulo)) },
                navigationIcon = { BotaoVoltar(onVoltar) },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding)) {
            AreaDeEnvio(
                enviando = state.enviando,
                erro = state.erroAoAlterar,
                onEscolherFotos = {
                    seletorDeFotos.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                    )
                },
                onFecharErro = vm::fecharErro,
            )
            StatusMessage(
                loading = state.carregando,
                error = state.erroAoCarregar,
                empty = state.fotos.isEmpty(),
                emptyText = stringResource(R.string.fotos_vazio),
                onRetry = vm::carregarFotos,
            ) {
                GradeDeFotos(state.fotos, onExcluir = vm::excluirFoto)
            }
        }
    }
}

/** Botão de enviar, as regras dos arquivos e o erro do último envio ou exclusão. */
@Composable
private fun AreaDeEnvio(
    enviando: Boolean,
    erro: Texto?,
    onEscolherFotos: () -> Unit,
    onFecharErro: () -> Unit,
) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        PampaButton(stringResource(R.string.fotos_enviar), onEscolherFotos, loading = enviando)
        Text(
            if (enviando) stringResource(R.string.fotos_enviando) else stringResource(R.string.fotos_regras, TAMANHO_MAXIMO_DA_FOTO_EM_MB),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (erro != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(textoNaTela(erro), Modifier.weight(1f), color = MaterialTheme.colorScheme.error)
                TextButton(onFecharErro) { Text(stringResource(R.string.fotos_fechar)) }
            }
        }
    }
}

/** Grade de miniaturas, três por linha. */
@Composable
private fun GradeDeFotos(fotos: List<FotoResponse>, onExcluir: (FotoResponse) -> Unit) {
    // Foto que o organizador pediu para excluir e ainda não confirmou.
    var fotoParaExcluir by remember { mutableStateOf<FotoResponse?>(null) }

    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(fotos, key = { it.id }) { foto ->
            MiniaturaDaFoto(foto, onPedirExclusao = { fotoParaExcluir = foto })
        }
    }

    val foto = fotoParaExcluir
    if (foto != null) {
        ConfirmarExclusao(
            onConfirmar = {
                onExcluir(foto)
                fotoParaExcluir = null
            },
            onCancelar = { fotoParaExcluir = null },
        )
    }
}

/** Uma miniatura quadrada com o botão de lixeira no canto. */
@Composable
private fun MiniaturaDaFoto(foto: FotoResponse, onPedirExclusao: () -> Unit) {
    Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(MaterialTheme.shapes.small)) {
        AsyncImage(
            model = foto.urlMiniatura,
            contentDescription = stringResource(R.string.fotos_foto_do_evento),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        )
        // Fundo escuro atrás da lixeira para ela aparecer em qualquer foto.
        IconButton(
            onClick = onPedirExclusao,
            modifier = Modifier.align(Alignment.TopEnd).padding(4.dp)
                .background(Color.Black.copy(alpha = 0.5f), CircleShape),
        ) {
            Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.fotos_excluir_foto), tint = Color.White)
        }
    }
}

/** Confirmação antes de excluir: a exclusão não tem volta. */
@Composable
private fun ConfirmarExclusao(onConfirmar: () -> Unit, onCancelar: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(stringResource(R.string.fotos_excluir_pergunta)) },
        text = { Text(stringResource(R.string.fotos_excluir_texto)) },
        confirmButton = {
            TextButton(onConfirmar) { Text(stringResource(R.string.comum_excluir), color = MaterialTheme.colorScheme.error) }
        },
        dismissButton = { TextButton(onCancelar) { Text(stringResource(R.string.comum_cancelar)) } },
    )
}

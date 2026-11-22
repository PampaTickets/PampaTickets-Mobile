package br.com.pampatickets.ui.fotos

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.pampatickets.AppContainer
import br.com.pampatickets.R
import br.com.pampatickets.data.FotoResponse
import br.com.pampatickets.domain.Texto
import br.com.pampatickets.ui.PampaButton
import br.com.pampatickets.ui.PampaOutlinedButton
import br.com.pampatickets.ui.textoNaTela
import coil3.compose.AsyncImage

/**
 * Seção "Fotos" no detalhe do evento, para o participante (tarefa M3).
 *
 * Sem login, só um convite: a API não mostra fotos para quem está de fora.
 * Com login, uma grade de miniaturas. O toque abre a foto grande.
 */
@Composable
fun SecaoDeFotosDoParticipante(
    container: AppContainer,
    eventoId: String,
    logado: Boolean,
    onEntrar: () -> Unit,
) {
    if (!logado) {
        ConviteParaEntrar(onEntrar)
        return
    }

    val vm: FotosParticipanteViewModel = viewModel(factory = container.fotosParticipanteFactory(eventoId))
    val state by vm.state.collectAsState()
    val erro = state.erro
    var fotoAberta by remember { mutableStateOf<FotoResponse?>(null) }

    when {
        state.carregando -> {
            Box(Modifier.fillMaxWidth().padding(vertical = 24.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        erro != null && state.fotos.isEmpty() -> {
            ErroAoCarregarFotos(erro, vm::carregarFotos)
        }
        state.fotos.isEmpty() -> {
            Text(
                stringResource(R.string.fotos_participante_vazio),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        else -> GradeDeMiniaturas(state.fotos, onAbrir = { fotoAberta = it })
    }

    val aberta = fotoAberta
    if (aberta != null) {
        FotoEmTelaCheia(aberta, onFechar = { fotoAberta = null })
    }
}

/** Convite que abre a tela "Entre na sua conta". */
@Composable
private fun ConviteParaEntrar(onEntrar: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            stringResource(R.string.fotos_participante_convite),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        PampaOutlinedButton(stringResource(R.string.auth_entre_na_sua_conta), onEntrar)
    }
}

@Composable
private fun ErroAoCarregarFotos(erro: Texto, onTentarDeNovo: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(textoNaTela(erro), color = MaterialTheme.colorScheme.error)
        PampaButton(stringResource(R.string.comum_tentar_de_novo), onTentarDeNovo)
    }
}

/**
 * Miniaturas em linhas de três.
 *
 * Não usa grade preguiçosa: esta seção já está dentro da rolagem do detalhe
 * do evento, e uma grade preguiçosa dentro de outra rolagem não mede a altura.
 */
@Composable
private fun GradeDeMiniaturas(fotos: List<FotoResponse>, onAbrir: (FotoResponse) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        fotos.chunked(3).forEach { linha ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                linha.forEach { foto ->
                    MiniaturaDaFoto(foto, { onAbrir(foto) }, Modifier.weight(1f))
                }
                repeat(3 - linha.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun MiniaturaDaFoto(foto: FotoResponse, onAbrir: () -> Unit, modifier: Modifier) {
    AsyncImage(
        model = foto.urlMiniatura,
        contentDescription = stringResource(R.string.fotos_foto_do_evento),
        contentScale = ContentScale.Crop,
        modifier = modifier
            .aspectRatio(1f)
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable(onClick = onAbrir),
    )
}

/** A foto grande, por cima da tela. Toque fora ou no X fecha. */
@Composable
private fun FotoEmTelaCheia(foto: FotoResponse, onFechar: () -> Unit) {
    Dialog(
        onDismissRequest = onFechar,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            AsyncImage(
                model = foto.urlOriginal,
                contentDescription = stringResource(R.string.fotos_foto_do_evento),
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
            IconButton(onClick = onFechar, modifier = Modifier.align(Alignment.TopStart).padding(8.dp)) {
                Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.fotos_fechar), tint = Color.White)
            }
        }
    }
}

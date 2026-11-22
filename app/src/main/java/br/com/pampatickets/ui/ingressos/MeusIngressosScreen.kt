package br.com.pampatickets.ui.ingressos

import androidx.compose.ui.res.stringResource
import br.com.pampatickets.R
import br.com.pampatickets.ui.textoNaTela
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.pampatickets.AppContainer
import br.com.pampatickets.data.IngressoResponse
import br.com.pampatickets.data.StatusIngresso
import br.com.pampatickets.domain.formatarDiaEHora
import br.com.pampatickets.domain.ingressoEncerrado
import br.com.pampatickets.domain.seloDoIngresso
import br.com.pampatickets.ui.AvatarComIniciais
import br.com.pampatickets.ui.EstadoVazio
import br.com.pampatickets.ui.LinhaComIcone
import br.com.pampatickets.ui.PampaCard
import br.com.pampatickets.ui.StatusSelo
import br.com.pampatickets.ui.participante.IngressosViewModel
import br.com.pampatickets.ui.theme.LocalPampaCustomColors
import java.time.Instant

/**
 * Aba Ingressos do participante (tarefa I6): cabeçalho com o nome da pessoa,
 * abas "Ativos" e "Encerrados" e a lista de ingressos. Sem ingresso ativo,
 * mostra um convite para encontrar eventos.
 *
 * Os ingressos vêm do mesmo [IngressosViewModel] de antes (guardados no aparelho).
 */
@Composable
fun MeusIngressosRoute(
    container: AppContainer,
    nomeDoUsuario: String,
    onAbrirIngresso: (ingressoId: String) -> Unit,
    onEncontrarEventos: () -> Unit,
    onAbrirConta: () -> Unit,
) {
    val vm: IngressosViewModel = viewModel(factory = container.ingressosFactory)
    val ingressos by vm.items.collectAsState()
    val carregando by vm.loading.collectAsState()
    val erro by vm.error.collectAsState()
    var mostrandoEncerrados by rememberSaveable { mutableStateOf(false) }
    val agora = remember { Instant.now() }
    val visiveis = ingressos.filter { ingressoEncerrado(it, agora) == mostrandoEncerrados }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Cabecalho(nomeDoUsuario, onAbrirConta)
        PrimaryTabRow(selectedTabIndex = if (mostrandoEncerrados) 1 else 0) {
            Tab(selected = !mostrandoEncerrados, onClick = { mostrandoEncerrados = false }, text = { Text(stringResource(R.string.ingressos_aba_ativos)) })
            Tab(selected = mostrandoEncerrados, onClick = { mostrandoEncerrados = true }, text = { Text(stringResource(R.string.ingressos_aba_encerrados)) })
        }
        val mensagemDeErro = erro
        when {
            carregando && ingressos.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            mensagemDeErro != null && ingressos.isEmpty() -> EstadoVazio(
                Icons.Filled.ConfirmationNumber,
                stringResource(R.string.ingressos_erro_ao_carregar),
                textoNaTela(mensagemDeErro),
                botao = stringResource(R.string.comum_tentar_de_novo),
                onBotao = vm::refresh,
            )
            visiveis.isEmpty() && !mostrandoEncerrados -> EstadoVazio(
                Icons.Filled.ConfirmationNumber,
                stringResource(R.string.ingressos_nenhum_ativo),
                stringResource(R.string.ingressos_nenhum_ativo_dica),
                botao = stringResource(R.string.ingressos_encontrar_eventos),
                onBotao = onEncontrarEventos,
            )
            visiveis.isEmpty() -> EstadoVazio(
                Icons.Filled.ConfirmationNumber,
                stringResource(R.string.ingressos_nada_encerrado),
                stringResource(R.string.ingressos_nada_encerrado_dica),
            )
            else -> ListaDeIngressos(visiveis, onAbrirIngresso)
        }
    }
}

@Composable
private fun Cabecalho(nomeDoUsuario: String, onAbrirConta: () -> Unit) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.ingressos_titulo), style = MaterialTheme.typography.headlineLarge)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AvatarComIniciais(nomeDoUsuario)
            Column {
                Text(stringResource(R.string.ingressos_ola, nomeDoUsuario), style = MaterialTheme.typography.titleMedium)
                TextButton(onAbrirConta, contentPadding = PaddingValues(0.dp)) {
                    Text(stringResource(R.string.ingressos_ver_perfil), color = LocalPampaCustomColors.current.textoVerde)
                }
            }
        }
    }
}

@Composable
private fun ListaDeIngressos(ingressos: List<IngressoResponse>, onAbrirIngresso: (String) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items(ingressos, key = { it.id }) { ingresso ->
            CartaoDeIngresso(ingresso) { onAbrirIngresso(ingresso.id) }
        }
    }
}

/**
 * Cartão em forma de ingresso: faixa colorida à esquerda (verde se ainda vale),
 * dados do evento e um atalho para o QR Code.
 */
@Composable
private fun CartaoDeIngresso(ingresso: IngressoResponse, onClick: () -> Unit) {
    val ativo = ingresso.status == StatusIngresso.ATIVO
    // Ingresso que ainda vale ganha a borda dourada, para achar rápido na portaria.
    val corDaBorda = if (ativo) LocalPampaCustomColors.current.highlight else null
    PampaCard(Modifier.fillMaxWidth(), onClick = onClick, corDaBorda = corDaBorda) {
        Row(Modifier.height(120.dp)) {
            Box(
                Modifier.width(8.dp).fillMaxHeight().background(
                    if (ativo) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                ),
            )
            Column(Modifier.weight(1f).padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(ingresso.eventoNome, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                LinhaComIcone(Icons.Filled.CalendarMonth, formatarDiaEHora(ingresso.eventoDataInicio))
                LinhaComIcone(Icons.Filled.Place, ingresso.eventoLocal)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusSelo(seloDoIngresso(ingresso.status))
                    Text(ingresso.loteNome, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                }
            }
            if (ativo) {
                Box(Modifier.fillMaxHeight().padding(end = 16.dp), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.QrCode2, contentDescription = stringResource(R.string.ingressos_ver_qr), tint = LocalPampaCustomColors.current.textoVerde)
                }
            }
        }
    }
}

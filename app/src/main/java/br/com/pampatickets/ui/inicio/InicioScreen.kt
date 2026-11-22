package br.com.pampatickets.ui.inicio

import androidx.compose.ui.res.stringResource
import br.com.pampatickets.R
import androidx.compose.ui.res.pluralStringResource
import br.com.pampatickets.ui.textoNaTela
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import kotlin.math.abs
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.pampatickets.AppContainer
import br.com.pampatickets.data.EventoResponse
import br.com.pampatickets.domain.PeriodoDoFiltro
import br.com.pampatickets.domain.eventosDoPeriodo
import br.com.pampatickets.domain.eventosEmDestaque
import br.com.pampatickets.domain.formatarDiaEHora
import br.com.pampatickets.domain.saudacao
import br.com.pampatickets.domain.textoDoPrecoMinimo
import br.com.pampatickets.ui.AvatarComIniciais
import br.com.pampatickets.ui.CapaDoEvento
import br.com.pampatickets.ui.EstadoVazio
import br.com.pampatickets.ui.LinhaComIcone
import br.com.pampatickets.ui.PampaCard
import br.com.pampatickets.ui.PampaLogo
import br.com.pampatickets.ui.TituloDaSecao
import br.com.pampatickets.ui.participante.CatalogoViewModel
import br.com.pampatickets.ui.theme.LocalPampaCustomColors

/**
 * Tela Início do participante (tarefa I6). De cima para baixo:
 * logo e avatar, saudação pelo nome, carrossel com os próximos eventos,
 * filtros por período e a lista de eventos em cartões grandes.
 *
 * Os eventos vêm do mesmo [CatalogoViewModel] de antes; esta tela só muda
 * como eles são mostrados.
 *
 * @param nomeDoUsuario `null` quando a pessoa não está logada.
 */
@Composable
fun InicioRoute(
    container: AppContainer,
    nomeDoUsuario: String?,
    onAbrirEvento: (eventoId: String) -> Unit,
    onAbrirConta: () -> Unit,
) {
    val vm: CatalogoViewModel = viewModel(factory = container.catalogoFactory)
    val state by vm.state.collectAsState()
    var periodo by rememberSaveable { mutableStateOf(PeriodoDoFiltro.Todos) }
    val destaques = eventosEmDestaque(state.items)
    val eventosFiltrados = eventosDoPeriodo(state.items, periodo)

    LazyColumn(
        Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { Cabecalho(nomeDoUsuario, onAbrirConta) }
        item {
            Text(
                textoNaTela(saudacao(nomeDoUsuario)),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
        if (destaques.isNotEmpty()) {
            item { CarrosselDeDestaques(destaques, onAbrirEvento) }
        }
        item { FiltrosDePeriodo(periodo) { periodo = it } }
        item { TituloDaSecao(stringResource(R.string.inicio_proximos_eventos), Modifier.padding(horizontal = 16.dp)) }

        when {
            state.loading -> item { Carregando() }
            state.error != null && state.items.isEmpty() -> item {
                EstadoVazio(
                    Icons.Filled.EventBusy,
                    stringResource(R.string.inicio_erro_ao_carregar),
                    state.error?.let { textoNaTela(it) }.orEmpty(),
                    botao = stringResource(R.string.comum_tentar_de_novo),
                    onBotao = vm::refresh,
                )
            }
            eventosFiltrados.isEmpty() -> item {
                EstadoVazio(Icons.Filled.EventBusy, stringResource(R.string.inicio_nenhum_evento), stringResource(R.string.inicio_nenhum_evento_dica))
            }
            else -> {
                items(eventosFiltrados, key = { it.id }) { evento ->
                    CartaoDeEvento(evento, Modifier.padding(horizontal = 16.dp)) { onAbrirEvento(evento.id) }
                }
                if (!vm.fim) {
                    item {
                        TextButton(vm::loadMore, Modifier.fillMaxWidth()) { Text(stringResource(R.string.inicio_carregar_mais)) }
                    }
                }
            }
        }
    }
}

/** Logo à esquerda; à direita, o avatar (logado) ou o botão "Entrar". */
@Composable
private fun Cabecalho(nomeDoUsuario: String?, onAbrirConta: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PampaLogo(altura = 30.dp)
        Spacer(Modifier.weight(1f))
        if (nomeDoUsuario != null) {
            Box(Modifier.clip(CircleShape).clickable(onClick = onAbrirConta)) {
                AvatarComIniciais(nomeDoUsuario, tamanho = 40.dp)
            }
        } else {
            TextButton(onAbrirConta) { Text(stringResource(R.string.inicio_entrar), color = LocalPampaCustomColors.current.textoVerde) }
        }
    }
}

/**
 * Carrossel de destaques em profundidade: o evento escolhido fica na frente,
 * e os vizinhos aparecem atrás dele, menores e mais escuros, pelos dois
 * lados. Ao arrastar, o próximo cresce, clareia e vem para a frente,
 * acompanhando o dedo. Em cima, o título com quantos eventos há; embaixo,
 * as bolinhas de página.
 */
@Composable
private fun CarrosselDeDestaques(destaques: List<EventoResponse>, onAbrirEvento: (String) -> Unit) {
    val paginas = rememberPagerState { destaques.size }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        TituloDoCarrossel(destaques.size)
        Spacer(Modifier.height(8.dp))
        HorizontalPager(
            state = paginas,
            // Espaço dos dois lados para os cartões de trás aparecerem.
            contentPadding = PaddingValues(horizontal = 40.dp),
        ) { pagina ->
            // Quanto este cartão está fora do centro: 0 = na frente, 1 = uma página para o lado.
            // O sinal diz o lado (positivo = à esquerda do atual) e acompanha o dedo durante o arraste.
            val deslocamento = ((paginas.currentPage - pagina) + paginas.currentPageOffsetFraction).coerceIn(-1f, 1f)
            CartaoEmProfundidade(deslocamento) {
                DestaqueDoCarrossel(destaques[pagina]) { onAbrirEvento(destaques[pagina].id) }
            }
        }
        Spacer(Modifier.height(10.dp))
        BolinhasDePagina(total = destaques.size, atual = paginas.currentPage)
    }
}

/** Tamanho do cartão de trás em relação ao da frente. */
private const val ESCALA_DO_CARTAO_DE_TRAS = 0.82f

/** Quanto o cartão de trás é puxado para o centro, em fração da largura dele. */
private const val PUXADA_PARA_O_CENTRO = 0.30f

/** Escuridão máxima por cima do cartão de trás (0 = nada, 1 = preto). */
private const val ESCURIDAO_DO_CARTAO_DE_TRAS = 0.45f

/**
 * Aplica o efeito de profundidade a um cartão do carrossel.
 *
 * @param deslocamento de -1 a 1; 0 é o cartão da frente.
 */
@Composable
private fun CartaoEmProfundidade(deslocamento: Float, conteudo: @Composable () -> Unit) {
    val distancia = abs(deslocamento)
    val forma = MaterialTheme.shapes.medium
    Box(
        Modifier
            // Quem está mais perto do centro é desenhado por cima (e recebe o toque).
            .zIndex(1f - distancia)
            .graphicsLayer {
                val escala = lerp(1f, ESCALA_DO_CARTAO_DE_TRAS, distancia)
                scaleX = escala
                scaleY = escala
                // Puxa o cartão de trás para baixo do da frente, em vez de deixá-lo ao lado.
                translationX = size.width * PUXADA_PARA_O_CENTRO * deslocamento
                shape = forma
                clip = true
            }
            // Escurece o cartão de trás, como se estivesse na sombra do da frente.
            .drawWithContent {
                drawContent()
                drawRect(Color.Black.copy(alpha = ESCURIDAO_DO_CARTAO_DE_TRAS * distancia))
            },
    ) {
        conteudo()
    }
}

/** "Em destaque" e, à direita, quantos eventos o carrossel tem (ex.: "10 eventos"). */
@Composable
private fun TituloDoCarrossel(quantidade: Int) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(R.string.inicio_em_destaque), style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        Text(
            pluralStringResource(R.plurals.quantidade_de_eventos, quantidade, quantidade),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Uma bolinha por evento; a da página atual é maior e verde. */
@Composable
private fun BolinhasDePagina(total: Int, atual: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(total) { indice ->
            val ehAtual = indice == atual
            Box(
                Modifier.size(if (ehAtual) 8.dp else 6.dp).clip(CircleShape).background(
                    if (ehAtual) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                ),
            )
        }
    }
}

/** Um evento do carrossel: capa grande com nome, data e local escritos por cima. */
@Composable
private fun DestaqueDoCarrossel(evento: EventoResponse, onClick: () -> Unit) {
    PampaCard(Modifier.fillMaxWidth(), onClick = onClick) {
        Box(Modifier.fillMaxWidth().height(200.dp)) {
            CapaDoEvento(evento, Modifier.fillMaxSize(), escurecerEmbaixo = true)
            Column(Modifier.align(Alignment.BottomStart).padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    evento.nome,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                LinhaComIcone(Icons.Filled.CalendarMonth, formatarDiaEHora(evento.dataInicio), Color.White)
                LinhaComIcone(Icons.Filled.Place, evento.local, Color.White.copy(alpha = 0.85f))
            }
        }
    }
}

@Composable
private fun FiltrosDePeriodo(periodoEscolhido: PeriodoDoFiltro, onEscolher: (PeriodoDoFiltro) -> Unit) {
    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(PeriodoDoFiltro.entries) { periodo ->
            FilterChip(
                selected = periodo == periodoEscolhido,
                onClick = { onEscolher(periodo) },
                label = { Text(stringResource(periodo.rotulo)) },
            )
        }
    }
}

/**
 * Cartão de evento da lista: capa em cima e, embaixo, data em verde,
 * nome, local e preço. Também usado na busca.
 */
@Composable
fun CartaoDeEvento(evento: EventoResponse, modifier: Modifier = Modifier, onClick: () -> Unit) {
    PampaCard(modifier.fillMaxWidth(), onClick = onClick) {
        CapaDoEvento(evento, Modifier.fillMaxWidth().height(130.dp))
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                formatarDiaEHora(evento.dataInicio).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = LocalPampaCustomColors.current.textoVerde,
            )
            Text(evento.nome, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            LinhaComIcone(Icons.Filled.Place, evento.local)
            val preco = textoDoPrecoMinimo(evento.precoMinimo)
            if (preco != null) {
                Text(textoNaTela(preco), style = MaterialTheme.typography.labelLarge, color = LocalPampaCustomColors.current.highlight)
            }
        }
    }
}

@Composable
private fun Carregando() {
    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

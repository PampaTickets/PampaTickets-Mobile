package br.com.pampatickets.ui.participante

import androidx.compose.ui.res.stringResource
import br.com.pampatickets.R
import androidx.compose.ui.res.pluralStringResource
import br.com.pampatickets.ui.textoNaTela
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.CircularProgressIndicator
import br.com.pampatickets.domain.seloDoEvento
import br.com.pampatickets.ui.BotaoVoltar
import br.com.pampatickets.domain.PreferenciaDeTema
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SegmentedButton
import android.content.Intent
import android.graphics.Bitmap
import android.util.Base64
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import br.com.pampatickets.AppContainer
import br.com.pampatickets.data.UsuarioResponse
import br.com.pampatickets.ui.auth.AuthViewModel
import br.com.pampatickets.ui.auth.rotasDeAutenticacao
import br.com.pampatickets.data.LoteResponse
import br.com.pampatickets.data.MetodoPagamento
import br.com.pampatickets.data.StatusEvento
import br.com.pampatickets.data.StatusPagamento
import br.com.pampatickets.domain.EstadoLote
import br.com.pampatickets.domain.estadoLote
import br.com.pampatickets.domain.formatarDataLonga
import br.com.pampatickets.domain.lotePodeVender
import br.com.pampatickets.domain.parseDataApi
import br.com.pampatickets.ui.InfoRow
import br.com.pampatickets.ui.PampaButton
import br.com.pampatickets.ui.PampaOutlinedButton
import br.com.pampatickets.ui.PriceText
import br.com.pampatickets.ui.StatusMessage
import br.com.pampatickets.ui.qr.qrBitmap
import br.com.pampatickets.ui.inicio.CartaoDeEvento
import br.com.pampatickets.ui.CapaDoEvento
import br.com.pampatickets.ui.LinhaComIcone
import br.com.pampatickets.ui.TituloDaSecao
import br.com.pampatickets.ui.mapa.MapaDoEvento
import br.com.pampatickets.ui.fotos.SecaoDeFotosDoParticipante
import br.com.pampatickets.ui.compra.CheckoutRoute
import br.com.pampatickets.ui.agenda.ChaveDaAgenda
import br.com.pampatickets.ui.agenda.PerguntaDaAgenda
import br.com.pampatickets.ui.BarraDoTotal
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import br.com.pampatickets.data.PerfilUsuario
import br.com.pampatickets.domain.InfoDoSelo
import br.com.pampatickets.domain.TomDoSelo
import br.com.pampatickets.ui.StatusSelo
import br.com.pampatickets.ui.AvatarComIniciais
import br.com.pampatickets.ui.ingressos.IngressoDetalheRoute
import br.com.pampatickets.ui.CampoDeBusca
import br.com.pampatickets.domain.OrdemDaBusca
import br.com.pampatickets.domain.buscarEventos
import br.com.pampatickets.domain.cidadesDosEventos
import androidx.compose.foundation.lazy.LazyRow
import br.com.pampatickets.domain.formatarHora
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Place
import androidx.compose.ui.graphics.Color
import br.com.pampatickets.ui.inicio.InicioRoute
import br.com.pampatickets.ui.ingressos.MeusIngressosRoute
import br.com.pampatickets.ui.theme.JetBrainsMonoFontFamily
import br.com.pampatickets.ui.theme.LocalPampaCustomColors
import br.com.pampatickets.ui.PampaCard
import java.time.Instant

// Rota de cada aba e o nome dela no strings.xml.
private val tabs = listOf(
    "inicio" to R.string.aba_inicio,
    "buscar" to R.string.aba_buscar,
    "ingressos" to R.string.aba_ingressos,
    "perfil" to R.string.aba_conta,
)
private val tabIcons = mapOf(
    "inicio" to Icons.Filled.Home,
    "buscar" to Icons.Filled.Search,
    "ingressos" to Icons.Filled.ConfirmationNumber,
    "perfil" to Icons.Filled.AccountCircle,
)

@Composable
fun ParticipanteNav(container: AppContainer, usuario: UsuarioResponse?) {
    val nav = rememberNavController()
    val authVm: AuthViewModel = viewModel(factory = container.authFactory)
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route
    val showBar = route in tabs.map { it.first }
    var destinoPendente by rememberSaveable { mutableStateOf<String?>(null) }
    var rotaAnterior by remember { mutableStateOf<String?>(null) }
    var estavaLogado by remember { mutableStateOf(usuario != null) }
    val usuarioAtual by rememberUpdatedState(usuario)

    fun navegarPara(destino: String) {
        if (destino == "ingressos" || destino == "perfil") {
            nav.navigate(destino) {
                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        } else {
            nav.navigate(destino)
        }
    }

    fun exigirLogin(destino: String) {
        if (usuarioAtual != null) {
            navegarPara(destino)
        } else {
            destinoPendente = destino
            nav.navigate(rotaDeEntrada(destino)) { launchSingleTop = true }
        }
    }

    LaunchedEffect(route) {
        if (deveDescartarDestino(rotaAnterior, route, usuario != null)) destinoPendente = null
        rotaAnterior = route
    }

    LaunchedEffect(usuario?.id) {
        val rotaAtual = nav.currentBackStackEntry?.destination?.route
        val acao = acaoAoMudarSessao(estavaLogado, usuario != null, rotaAtual, destinoPendente)
        val perdeuSessao = estavaLogado && usuario == null
        estavaLogado = usuario != null
        when (acao) {
            is AcaoSessao.SairDaAutenticacao -> {
                while (ehRotaDeAutenticacao(nav.currentBackStackEntry?.destination?.route)) {
                    if (!nav.popBackStack()) break
                }
                destinoPendente = null
                acao.destino?.let(::navegarPara)
            }
            AcaoSessao.VoltarParaInicio -> {
                nav.popBackStack("inicio", inclusive = false)
                destinoPendente = null
            }
            AcaoSessao.Nenhuma -> Unit
        }
        if (perdeuSessao) {
            // Descarta o estado salvo das abas para o próximo login não restaurar telas do usuário anterior.
            listOf("ingressos", "perfil").forEach { nav.clearBackStack(it) }
        }
    }

    // "Colocar na agenda?" aparece por cima de qualquer tela quando chega um
    // ingresso novo, por exemplo logo depois do pagamento aprovado (tarefa I11).
    if (usuario != null) {
        PerguntaDaAgenda(viewModel(factory = container.agendaFactory))
    }

    Scaffold(
        // Cada tela cuida do espaço da barra de status (a barra do topo já faz
        // isso). Sem esta linha, o espaço era somado duas vezes e sobrava um vão.
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (showBar) {
                NavigationBar {
                    tabs.forEach { (id, label) ->
                        NavigationBarItem(
                            selected = route == id,
                            onClick = {
                                if (exigeLogin(id)) {
                                    exigirLogin(id)
                                } else {
                                    nav.navigate(id) {
                                        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            label = { Text(stringResource(label)) },
                            icon = { Icon(tabIcons.getValue(id), stringResource(label)) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(nav, startDestination = "inicio", modifier = Modifier.padding(padding)) {
            rotasDeAutenticacao(nav, authVm)
            composable("inicio") {
                InicioRoute(
                    container,
                    nomeDoUsuario = usuario?.nome,
                    onAbrirEvento = { eventoId -> nav.navigate("evento/$eventoId") },
                    onAbrirConta = { exigirLogin("perfil") },
                )
            }
            composable("buscar") { BuscaRoute(container, nav) }
            composable("ingressos") {
                MeusIngressosRoute(
                    container,
                    nomeDoUsuario = usuario?.nome.orEmpty(),
                    onAbrirIngresso = { ingressoId -> nav.navigate("ingresso/$ingressoId") },
                    onEncontrarEventos = { nav.popBackStack("inicio", inclusive = false) },
                    onAbrirConta = { navegarPara("perfil") },
                )
            }
            composable("perfil") { PerfilRoute(container) }
            composable("evento/{id}") { entry ->
                EventoRoute(
                    container,
                    nav,
                    entry.arguments?.getString("id").orEmpty(),
                    logado = usuario != null,
                    onContinuar = ::exigirLogin,
                    // Sem destino pendente: depois de entrar, volta para este evento
                    // e a seção de fotos carrega. A API só lista fotos de quem está logado.
                    onEntrarParaVerFotos = { nav.navigate(rotaDeEntrada("fotos")) { launchSingleTop = true } },
                )
            }
            composable("checkout/{id}") { entry ->
                CheckoutRoute(
                    container,
                    entry.arguments?.getString("id").orEmpty(),
                    onVoltar = { nav.popBackStack() },
                    onPedidoCriado = { pedidoId -> nav.navigate("pagamento/$pedidoId") },
                )
            }
            composable("pagamento/{id}") { entry ->
                PagamentoRoute(container, nav, entry.arguments?.getString("id").orEmpty())
            }
            composable("ingresso/{id}") { entry ->
                IngressoDetalheRoute(container, entry.arguments?.getString("id").orEmpty(), onBack = { nav.popBackStack() })
            }
        }
    }
}

/**
 * Aba Buscar (tarefa I9, como a busca do site): filtra os eventos já
 * carregados pelo texto (nome ou local) e pela cidade, e ordena por data ou nome.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BuscaRoute(container: AppContainer, nav: NavHostController) {
    val vm: CatalogoViewModel = viewModel(factory = container.catalogoFactory)
    val state by vm.state.collectAsState()
    var textoDaBusca by rememberSaveable { mutableStateOf("") }
    // null = todas as cidades.
    var cidade by rememberSaveable { mutableStateOf<String?>(null) }
    var ordem by rememberSaveable { mutableStateOf(OrdemDaBusca.Data) }
    val encontrados = buscarEventos(state.items, textoDaBusca, cidade, ordem)
    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.buscar_titulo)) }) }) { padding ->
        Column(Modifier.padding(padding)) {
            CampoDeBusca(textoDaBusca, { textoDaBusca = it }, stringResource(R.string.buscar_dica), Modifier.padding(horizontal = 16.dp))
            FiltrosDaBusca(cidadesDosEventos(state.items), cidade, { cidade = it }, ordem, { ordem = it })
            Text(
                textoDoResultadoDaBusca(encontrados.size, cidade),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
            StatusMessage(state.loading, state.error, encontrados.isEmpty(), stringResource(R.string.buscar_nenhum_encontrado), vm::refresh) {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(encontrados, key = { it.id }) { evento ->
                        CartaoDeEvento(evento) { nav.navigate("evento/${evento.id}") }
                    }
                }
            }
        }
    }
}

/**
 * Chips de cidade (rolam para o lado quando são muitas) e a escolha da ordem.
 * "Todas" desfaz o filtro de cidade.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FiltrosDaBusca(
    cidades: List<String>,
    cidadeEscolhida: String?,
    onEscolherCidade: (String?) -> Unit,
    ordem: OrdemDaBusca,
    onEscolherOrdem: (OrdemDaBusca) -> Unit,
) {
    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item { FilterChip(cidadeEscolhida == null, { onEscolherCidade(null) }, { Text(stringResource(R.string.buscar_todas_as_cidades)) }) }
        items(cidades) { cidade ->
            FilterChip(cidade == cidadeEscolhida, { onEscolherCidade(cidade) }, { Text(cidade) })
        }
    }
    Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.buscar_ordenar_por), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        OrdemDaBusca.entries.forEach { opcao ->
            FilterChip(opcao == ordem, { onEscolherOrdem(opcao) }, { Text(stringResource(opcao.rotulo)) })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EventoRoute(
    container: AppContainer,
    nav: NavHostController,
    id: String,
    logado: Boolean,
    onContinuar: (String) -> Unit,
    onEntrarParaVerFotos: () -> Unit,
) {
    val vm: EventoViewModel = viewModel(key = id, factory = container.eventoFactory(id))
    val state by vm.state.collectAsState()
    val agora = remember { Instant.now() }
    val evento = state.evento
    val total = state.lotes.sumOf { (state.quantidades[it.id] ?: 0) * it.preco }
    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.evento_titulo)) }, navigationIcon = { BotaoVoltar({ nav.popBackStack() }) }) },
        // Total e "Continuar" presos embaixo (tarefa I10): a pessoa escolhe os
        // ingressos e já vê o valor, sem rolar até o fim da descrição.
        bottomBar = {
            if (evento != null && state.lotes.isNotEmpty()) {
                BarraDoTotal(
                    total = total,
                    textoDoBotao = stringResource(R.string.comum_continuar),
                    habilitado = evento.status == StatusEvento.PUBLICADO && state.quantidades.any { it.value > 0 },
                    onClick = {
                        container.cart.eventoId = evento.id
                        container.cart.quantidades = state.quantidades
                        onContinuar("checkout/${evento.id}")
                    },
                )
            }
        },
    ) { padding ->
        StatusMessage(state.loading, state.error, state.evento == null, stringResource(R.string.evento_indisponivel), vm::carregar) {
            if (evento == null) return@StatusMessage
            Column(Modifier.padding(padding).verticalScroll(rememberScrollState())) {
                // Capa grande com o nome por cima, como o destaque da tela Início.
                Box(Modifier.fillMaxWidth().height(220.dp)) {
                    CapaDoEvento(evento, Modifier.fillMaxSize(), escurecerEmbaixo = true)
                    Text(
                        evento.nome,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
                    )
                }
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LinhaComIcone(Icons.Filled.CalendarMonth, stringResource(R.string.ingresso_data_e_hora, formatarDataLonga(evento.dataInicio), formatarHora(evento.dataInicio)))
                    LinhaComIcone(Icons.Filled.Place, evento.local)
                    if (!evento.descricao.isNullOrBlank()) {
                        TituloDaSecao(stringResource(R.string.evento_sobre), Modifier.padding(top = 8.dp))
                        Text(evento.descricao, style = MaterialTheme.typography.bodyLarge)
                    }
                    // Prévia do mapa (tarefa I8). Só aparece se o organizador escolheu
                    // o local na busca de endereço, que é o que dá latitude e longitude.
                    if (evento.latitude != null && evento.longitude != null) {
                        TituloDaSecao(stringResource(R.string.evento_local), Modifier.padding(top = 8.dp))
                        if (!evento.enderecoCompleto.isNullOrBlank()) {
                            Text(evento.enderecoCompleto, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        MapaDoEvento(evento.local, evento.latitude, evento.longitude)
                    }
                    // Galeria do participante (tarefa M3). Fica no detalhe, depois do local.
                    TituloDaSecao(stringResource(R.string.fotos_participante_titulo), Modifier.padding(top = 8.dp))
                    SecaoDeFotosDoParticipante(container, evento.id, logado, onEntrarParaVerFotos)
                    if (evento.status != StatusEvento.PUBLICADO) {
                        Text(stringResource(R.string.evento_esta_em_status, stringResource(seloDoEvento(evento.status).texto).lowercase()), color = MaterialTheme.colorScheme.error)
                    }
                    TituloDaSecao(stringResource(R.string.evento_ingressos), Modifier.padding(top = 8.dp))
                    state.lotes.forEach { lote ->
                        LoteLinha(lote, state.quantidades[lote.id] ?: 0, agora, vm::alterar)
                    }
                    if (state.lotes.isEmpty()) {
                        Text(stringResource(R.string.evento_sem_ingressos), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

/**
 * Um lote na escolha de ingressos (revisão visual, tarefa I10): nome e
 * situação à esquerda, preço em destaque, e o seletor de quantidade à
 * direita, que só aparece se o lote está à venda.
 */
@Composable
private fun LoteLinha(lote: LoteResponse, quantidade: Int, agora: Instant, onChange: (LoteResponse, Int) -> Unit) {
    val estado = estadoLote(lote.ativo, parseDataApi(lote.dataInicioVenda), parseDataApi(lote.dataFimVenda), lote.quantidadeDisponivel, lote.quantidadeTotal, agora)
    val escolhido = quantidade > 0
    PampaCard(Modifier.fillMaxWidth(), corDaBorda = if (escolhido) MaterialTheme.colorScheme.primary else null) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(lote.nome, style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(rotuloEstado(estado)),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (estado == EstadoLote.UltimasUnidades) LocalPampaCustomColors.current.highlight else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                PriceText(lote.preco)
            }
            if (lotePodeVender(estado)) {
                SeletorDeQuantidade(quantidade, onMenos = { onChange(lote, -1) }, onMais = { onChange(lote, 1) })
            }
        }
    }
}

/** Botões - e + com o número no meio. O - fica apagado quando não há o que tirar. */
@Composable
private fun SeletorDeQuantidade(quantidade: Int, onMenos: () -> Unit, onMais: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        FilledTonalIconButton(onMenos, enabled = quantidade > 0) { Icon(Icons.Default.Remove, stringResource(R.string.evento_menos_um)) }
        Text(
            "$quantidade",
            fontFamily = JetBrainsMonoFontFamily,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 12.dp),
        )
        FilledTonalIconButton(onMais) { Icon(Icons.Default.Add, stringResource(R.string.evento_mais_um)) }
    }
}

@StringRes
private fun rotuloEstado(estado: EstadoLote): Int = when (estado) {
    EstadoLote.AVenda -> R.string.lote_a_venda
    EstadoLote.UltimasUnidades -> R.string.lote_ultimas_unidades
    EstadoLote.Esgotado -> R.string.lote_esgotado
    EstadoLote.AindaNaoAbriu -> R.string.lote_ainda_nao_abriu
    EstadoLote.Encerrado -> R.string.lote_encerrado
}

/** "3 eventos", ou "3 eventos em Passo Fundo" quando há uma cidade escolhida. */
@Composable
private fun textoDoResultadoDaBusca(quantidade: Int, cidade: String?): String {
    val eventos = pluralStringResource(R.plurals.quantidade_de_eventos, quantidade, quantidade)
    return if (cidade == null) eventos else stringResource(R.string.buscar_em_cidade, eventos, cidade)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PagamentoRoute(container: AppContainer, nav: NavHostController, pedidoId: String) {
    val vm: PagamentoViewModel = viewModel(key = pedidoId, factory = container.pagamentoFactory(pedidoId))
    val state by vm.state.collectAsState()
    val status = state.status
    val pix = status?.pixQrcode ?: state.criado?.pixQrcode
    val boleto = status?.boleto ?: state.criado?.boleto
    val invoice = status?.invoiceUrl ?: state.criado?.invoiceUrl
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val haptic = LocalHapticFeedback.current
    // Aviso rápido embaixo da tela depois de copiar, para a pessoa saber que deu certo.
    val avisos = remember { SnackbarHostState() }
    val escopo = rememberCoroutineScope()
    // Lido aqui, dentro da tela: a função de copiar roda fora do Compose.
    val textoDeCopiado = stringResource(R.string.pagamento_copiado)
    fun avisarCopiado() {
        escopo.launch { avisos.showSnackbar(textoDeCopiado) }
    }
    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.pagamento_titulo)) }) }, snackbarHost = { SnackbarHost(avisos) }) { padding ->
        Column(Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Cabeçalho igual ao do site: título, explicação e um indicador enquanto espera.
            val aguardando = status?.statusPagamento == null || status.statusPagamento == StatusPagamento.AGUARDANDO
            Text(stringResource(tituloDoPagamento(status?.statusPagamento)), style = MaterialTheme.typography.headlineMedium)
            Text(stringResource(explicacaoDoPagamento(status?.statusPagamento)), style = MaterialTheme.typography.bodyLarge)
            if (aguardando) {
                CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally).padding(vertical = 16.dp))
            }
            state.error?.let { Text(textoNaTela(it), color = MaterialTheme.colorScheme.error) }
            if (MOSTRAR_QR_CODE_PIX && pix != null) {
                val bitmap = remember(pix.encodedImage, pix.payload) { pixBitmap(pix.encodedImage, pix.payload) }
                Image(bitmap.asImageBitmap(), stringResource(R.string.pagamento_qr_pix), Modifier.size(240.dp).align(Alignment.CenterHorizontally), contentScale = ContentScale.Fit)
                PampaButton(stringResource(R.string.pagamento_copiar_pix), {
                    clipboard.setText(AnnotatedString(pix.payload))
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    avisarCopiado()
                })
            }
            boleto?.identificationField?.let { linha ->
                Text(linha, fontFamily = JetBrainsMonoFontFamily)
                PampaButton(stringResource(R.string.pagamento_copiar_linha), {
                    clipboard.setText(AnnotatedString(linha))
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    avisarCopiado()
                })
            }
            boleto?.bankSlipUrl?.let { url ->
                PampaOutlinedButton(stringResource(R.string.pagamento_abrir_boleto), onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri())) })
            }
            val metodo = status?.metodo
            if (metodo == MetodoPagamento.CREDIT_CARD || (metodo == null && pix == null && boleto == null)) {
                invoice?.let { url ->
                    PampaButton(stringResource(R.string.pagamento_abrir_pagamento), onClick = {
                        CustomTabsIntent.Builder().build().launchUrl(context, url.toUri())
                    })
                }
            }
            if (status?.statusPagamento == StatusPagamento.APROVADO) {
                PampaButton(stringResource(R.string.pagamento_ver_ingressos), onClick = {
                    nav.navigate("ingressos") { popUpTo("inicio") }
                })
            }
        }
    }
}

// O QR Code PIX está escondido por enquanto: o backend não está conseguindo buscar
// o QR no Asaas e devolve o campo vazio. Enquanto isso, a tela mostra só
// "Aguardando pagamento", como o site. Quando o problema for resolvido, troque para true.
private const val MOSTRAR_QR_CODE_PIX = false

// Textos iguais aos da tela de pagamento do site (PagamentoStatusPage).
@StringRes
private fun tituloDoPagamento(status: StatusPagamento?): Int = when (status) {
    StatusPagamento.APROVADO -> R.string.pagamento_aprovado_titulo
    StatusPagamento.RECUSADO, StatusPagamento.CANCELADO, StatusPagamento.ESTORNADO -> R.string.pagamento_recusado_titulo
    null, StatusPagamento.AGUARDANDO -> R.string.pagamento_aguardando_titulo
}

@StringRes
private fun explicacaoDoPagamento(status: StatusPagamento?): Int = when (status) {
    StatusPagamento.APROVADO -> R.string.pagamento_aprovado_texto
    StatusPagamento.RECUSADO, StatusPagamento.CANCELADO, StatusPagamento.ESTORNADO -> R.string.pagamento_recusado_texto
    null, StatusPagamento.AGUARDANDO -> R.string.pagamento_aguardando_texto
}

private fun pixBitmap(encoded: String, payload: String): Bitmap {
    val raw = encoded.substringAfter("base64,", encoded)
    val bytes = runCatching { Base64.decode(raw, Base64.DEFAULT) }.getOrNull()
    if (bytes != null && bytes.isNotEmpty()) {
        val decoded = android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        if (decoded != null) return decoded
    }
    return qrBitmap(payload)
}

/**
 * Aba Conta (participante) e Perfil (organizador). Revisão visual (tarefa
 * I10): avatar e nome em cima, dados num cartão, aparência e o botão de sair
 * no fim, com cor de alerta para não ser tocado por engano.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilRoute(container: AppContainer) {
    val vm: PerfilViewModel = viewModel(factory = container.perfilFactory)
    val usuario by vm.usuario.collectAsState()
    val error by vm.error.collectAsState()
    val preferenciaDeTema by vm.preferenciaDeTema.collectAsState()
    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.conta_titulo)) }) }) { padding ->
        Column(
            Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            error?.let { Text(textoNaTela(it), color = MaterialTheme.colorScheme.error) }
            val user = usuario
            if (user == null) {
                CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
            } else {
                CabecalhoDoPerfil(user)
                PampaCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        InfoRow(stringResource(R.string.comum_email), user.email)
                        InfoRow(stringResource(R.string.comum_documento), user.cpfCnpj)
                        InfoRow(stringResource(R.string.comum_celular), user.celular)
                    }
                }
                Text(
                    stringResource(R.string.conta_edicao_indisponivel),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                EscolhaDeTema(preferenciaDeTema, vm::escolherTema)
                // Só participante tem ingresso para pôr na agenda (tarefa I11).
                if (user.perfil == PerfilUsuario.PARTICIPANTE) {
                    ChaveDaAgenda(viewModel(factory = container.agendaFactory))
                }
                OutlinedButton(vm::sair, Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.conta_sair), color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

/** Avatar com as iniciais, nome e o perfil (participante ou organizador) num selo. */
@Composable
private fun CabecalhoDoPerfil(usuario: UsuarioResponse) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        AvatarComIniciais(usuario.nome, tamanho = 64.dp)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(usuario.nome, style = MaterialTheme.typography.headlineMedium)
            val organizador = usuario.perfil == PerfilUsuario.ORGANIZADOR
            StatusSelo(InfoDoSelo(if (organizador) R.string.status_organizador else R.string.status_participante, TomDoSelo.Positivo))
        }
    }
}

/** Seletor de tema da aba Conta: Escuro, Claro ou Sistema (segue o Android). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EscolhaDeTema(temaAtual: PreferenciaDeTema, aoEscolher: (PreferenciaDeTema) -> Unit) {
    val opcoes = listOf(
        PreferenciaDeTema.Escuro to R.string.conta_tema_escuro,
        PreferenciaDeTema.Claro to R.string.conta_tema_claro,
        PreferenciaDeTema.Sistema to R.string.conta_tema_sistema,
    )
    Text(stringResource(R.string.conta_aparencia), style = MaterialTheme.typography.titleMedium)
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        opcoes.forEachIndexed { posicao, (tema, rotulo) ->
            SegmentedButton(
                selected = tema == temaAtual,
                onClick = { aoEscolher(tema) },
                shape = SegmentedButtonDefaults.itemShape(index = posicao, count = opcoes.size),
            ) {
                Text(stringResource(rotulo))
            }
        }
    }
}

package br.com.pampatickets.ui.participante

import androidx.compose.material3.CircularProgressIndicator
import br.com.pampatickets.domain.seloDoPedido
import br.com.pampatickets.domain.seloDoIngresso
import br.com.pampatickets.domain.seloDoEvento
import br.com.pampatickets.ui.StatusSelo
import br.com.pampatickets.ui.BotaoVoltar
import br.com.pampatickets.domain.PreferenciaDeTema
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SegmentedButton
import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.util.Base64
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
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
import br.com.pampatickets.data.EventoResponse
import br.com.pampatickets.data.UsuarioResponse
import br.com.pampatickets.ui.auth.AuthViewModel
import br.com.pampatickets.ui.auth.rotasDeAutenticacao
import br.com.pampatickets.data.IngressoResponse
import br.com.pampatickets.data.LoteResponse
import br.com.pampatickets.data.MetodoPagamento
import br.com.pampatickets.data.StatusEvento
import br.com.pampatickets.data.StatusIngresso
import br.com.pampatickets.data.StatusPagamento
import br.com.pampatickets.domain.EstadoLote
import br.com.pampatickets.domain.capaDoEvento
import br.com.pampatickets.domain.estadoLote
import br.com.pampatickets.domain.formatarDataLonga
import br.com.pampatickets.domain.formatarReais
import br.com.pampatickets.domain.formatarReaisSempre
import br.com.pampatickets.domain.lotePodeVender
import br.com.pampatickets.domain.parseDataApi
import br.com.pampatickets.ui.DateBlock
import br.com.pampatickets.ui.EventCover
import br.com.pampatickets.ui.InfoRow
import br.com.pampatickets.ui.PampaButton
import br.com.pampatickets.ui.PampaLogo
import br.com.pampatickets.ui.PampaOutlinedButton
import br.com.pampatickets.ui.PriceText
import br.com.pampatickets.ui.StatusMessage
import br.com.pampatickets.ui.qr.qrBitmap
import br.com.pampatickets.ui.theme.JetBrainsMonoFontFamily
import br.com.pampatickets.ui.theme.LocalPampaCustomColors
import br.com.pampatickets.ui.PampaCard
import java.time.Instant

private val tabs = listOf("inicio" to "Início", "buscar" to "Buscar", "ingressos" to "Ingressos", "perfil" to "Conta")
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

    Scaffold(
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
                            label = { Text(label) },
                            icon = { Icon(tabIcons.getValue(id), label) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(nav, startDestination = "inicio", modifier = Modifier.padding(padding)) {
            rotasDeAutenticacao(nav, authVm)
            composable("inicio") { HomeRoute(container, nav, busca = false) }
            composable("buscar") { HomeRoute(container, nav, busca = true) }
            composable("ingressos") { IngressosRoute(container, nav) }
            composable("perfil") { PerfilRoute(container) }
            composable("evento/{id}") { entry ->
                EventoRoute(container, nav, entry.arguments?.getString("id").orEmpty(), onContinuar = ::exigirLogin)
            }
            composable("checkout/{id}") { entry ->
                CheckoutRoute(container, nav, entry.arguments?.getString("id").orEmpty())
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeRoute(container: AppContainer, nav: NavHostController, busca: Boolean) {
    val vm: CatalogoViewModel = viewModel(factory = container.catalogoFactory)
    val state by vm.state.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }
    val filtrados = state.items.filter { evento ->
        if (!busca || query.isBlank()) true
        else {
            val texto = query.trim()
            evento.nome.contains(texto, true) || evento.local.contains(texto, true)
        }
    }
    Scaffold(topBar = { TopAppBar(title = { if (busca) Text("Buscar") else PampaLogo() }) }) { padding ->
        Column(Modifier.padding(padding)) {
            if (busca) {
                OutlinedTextField(
                    query,
                    { query = it },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    label = { Text("Nome ou local") },
                    singleLine = true,
                )
                Text(
                    "Cidade, data e mapa entram quando a API publicar esses filtros.",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            StatusMessage(state.loading, state.error, filtrados.isEmpty(), "Nenhum evento por aqui.", vm::refresh) {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(filtrados, key = { it.id }) { evento ->
                        EventoCard(evento) { nav.navigate("evento/${evento.id}") }
                    }
                    item {
                        if (!vm.fim && !busca) {
                            TextButton(vm::loadMore, Modifier.fillMaxWidth()) { Text("Carregar mais") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EventoCard(evento: EventoResponse, onClick: () -> Unit) {
    PampaCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row {
            EventCover(capaDoEvento(evento.id), Modifier.size(width = 108.dp, height = 120.dp))
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                DateBlock(evento.dataInicio)
                Text(evento.nome, style = MaterialTheme.typography.titleMedium)
                Text(evento.local, style = MaterialTheme.typography.bodyMedium)
                evento.precoMinimo?.let { PriceText(it) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EventoRoute(container: AppContainer, nav: NavHostController, id: String, onContinuar: (String) -> Unit) {
    val vm: EventoViewModel = viewModel(key = id, factory = container.eventoFactory(id))
    val state by vm.state.collectAsState()
    val agora = remember { Instant.now() }
    Scaffold(topBar = { TopAppBar(title = { Text("Evento") }, navigationIcon = { BotaoVoltar({ nav.popBackStack() }) }) }) { padding ->
        StatusMessage(state.loading, state.error, state.evento == null, "Evento indisponível.", vm::carregar) {
            val evento = state.evento ?: return@StatusMessage
            Column(Modifier.padding(padding).verticalScroll(rememberScrollState())) {
                EventCover(capaDoEvento(evento.id), Modifier.fillMaxWidth().height(180.dp))
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(evento.nome, style = MaterialTheme.typography.headlineMedium)
                    Text(formatarDataLonga(evento.dataInicio))
                    Text(evento.local)
                    evento.descricao?.let { Text(it) }
                    if (evento.latitude != null && evento.longitude != null) {
                        val context = LocalContext.current
                        TextButton({
                            val uri = "geo:${evento.latitude},${evento.longitude}?q=${Uri.encode(evento.local)}".toUri()
                            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                        }) { Text("Como chegar") }
                    }
                    if (evento.status != StatusEvento.PUBLICADO) {
                        Text("Este evento está ${seloDoEvento(evento.status).texto.lowercase()}.", color = MaterialTheme.colorScheme.error)
                    }
                    state.lotes.forEach { lote ->
                        LoteLinha(lote, state.quantidades[lote.id] ?: 0, agora, vm::alterar)
                    }
                    val total = state.lotes.sumOf { (state.quantidades[it.id] ?: 0) * it.preco }
                    if (total > 0) PriceText(total)
                    PampaButton(
                        "Continuar",
                        {
                            container.cart.eventoId = evento.id
                            container.cart.quantidades = state.quantidades
                            onContinuar("checkout/${evento.id}")
                        },
                        enabled = evento.status == StatusEvento.PUBLICADO && state.quantidades.any { it.value > 0 },
                    )
                }
            }
        }
    }
}

@Composable
private fun LoteLinha(lote: LoteResponse, quantidade: Int, agora: Instant, onChange: (LoteResponse, Int) -> Unit) {
    val estado = estadoLote(lote.ativo, parseDataApi(lote.dataInicioVenda), parseDataApi(lote.dataFimVenda), lote.quantidadeDisponivel, lote.quantidadeTotal, agora)
    PampaCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text(lote.nome, style = MaterialTheme.typography.titleMedium)
            Text(rotuloEstado(estado), color = if (estado == EstadoLote.UltimasUnidades) LocalPampaCustomColors.current.highlight else MaterialTheme.colorScheme.onSurface)
            PriceText(lote.preco)
            if (lotePodeVender(estado)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton({ onChange(lote, -1) }) { Icon(Icons.Default.Remove, "Menos") }
                    Text("$quantidade", fontFamily = JetBrainsMonoFontFamily)
                    IconButton({ onChange(lote, 1) }) { Icon(Icons.Default.Add, "Mais") }
                }
            }
        }
    }
}

private fun rotuloEstado(estado: EstadoLote) = when (estado) {
    EstadoLote.AVenda -> "À venda"
    EstadoLote.UltimasUnidades -> "Últimas unidades"
    EstadoLote.Esgotado -> "Esgotado"
    EstadoLote.AindaNaoAbriu -> "Ainda não abriu"
    EstadoLote.Encerrado -> "Encerrado"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CheckoutRoute(container: AppContainer, nav: NavHostController, eventoId: String) {
    val vm: CheckoutViewModel = viewModel(key = "checkout-$eventoId", factory = container.checkoutFactory(eventoId))
    val state by vm.state.collectAsState()
    var cupom by rememberSaveable { mutableStateOf("") }
    Scaffold(topBar = { TopAppBar(title = { Text("Checkout") }, navigationIcon = { BotaoVoltar({ nav.popBackStack() }) }) }) { padding ->
        Column(Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(state.evento?.nome ?: "Pedido", style = MaterialTheme.typography.headlineMedium)
            state.lotes.filter { (state.quantidades[it.id] ?: 0) > 0 }.forEach { lote ->
                InfoRow(lote.nome, "${state.quantidades[lote.id]} × ${formatarReais(lote.preco)}")
            }
            InfoRow("Comprador", state.compradorNome)
            InfoRow("Documento", state.compradorDocumento)
            OutlinedTextField(cupom, { cupom = it }, label = { Text("Cupom") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            PampaOutlinedButton("Validar cupom", onClick = { vm.validarCupom(cupom) })
            state.cupom?.let {
                InfoRow("Desconto", formatarReaisSempre(it.valorDescontoAplicado))
                InfoRow("Total", formatarReais(it.valorFinal))
            } ?: InfoRow("Total", formatarReais(vm.subtotal()))
            Text("Pagamento")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetodoPagamento.entries.forEach { metodo ->
                    FilterChip(state.metodo == metodo, { vm.metodo(metodo) }, { Text(rotuloMetodo(metodo)) })
                }
            }
            Text(ajudaMetodo(state.metodo), style = MaterialTheme.typography.bodyMedium)
            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            PampaButton("Pagar", { vm.comprar { id -> nav.navigate("pagamento/$id") } }, enabled = state.quantidades.any { it.value > 0 }, loading = state.submitting || state.loading)
        }
    }
}

private fun rotuloMetodo(metodo: MetodoPagamento) = when (metodo) {
    MetodoPagamento.PIX -> "PIX"
    MetodoPagamento.CREDIT_CARD -> "Cartão"
    MetodoPagamento.BOLETO -> "Boleto"
}

private fun ajudaMetodo(metodo: MetodoPagamento) = when (metodo) {
    MetodoPagamento.PIX -> "Aprovação assim que o banco confirmar."
    MetodoPagamento.CREDIT_CARD -> "O cartão abre a fatura segura do Asaas. O app não guarda o número."
    MetodoPagamento.BOLETO -> "Compensação em 1 a 3 dias úteis."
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
    Scaffold(topBar = { TopAppBar(title = { Text("Pagamento") }) }) { padding ->
        Column(Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Cabeçalho igual ao do site: título, explicação e um indicador enquanto espera.
            val aguardando = status?.statusPagamento == null || status.statusPagamento == StatusPagamento.AGUARDANDO
            Text(tituloDoPagamento(status?.statusPagamento), style = MaterialTheme.typography.headlineMedium)
            Text(explicacaoDoPagamento(status?.statusPagamento), style = MaterialTheme.typography.bodyLarge)
            if (aguardando) {
                CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally).padding(vertical = 16.dp))
            }
            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            if (MOSTRAR_QR_CODE_PIX && pix != null) {
                val bitmap = remember(pix.encodedImage, pix.payload) { pixBitmap(pix.encodedImage, pix.payload) }
                Image(bitmap.asImageBitmap(), "QR Code PIX", Modifier.size(240.dp).align(Alignment.CenterHorizontally), contentScale = ContentScale.Fit)
                PampaButton("Copiar código PIX", {
                    clipboard.setText(AnnotatedString(pix.payload))
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                })
            }
            boleto?.identificationField?.let { linha ->
                Text(linha, fontFamily = JetBrainsMonoFontFamily)
                PampaButton("Copiar linha digitável", {
                    clipboard.setText(AnnotatedString(linha))
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                })
            }
            boleto?.bankSlipUrl?.let { url ->
                PampaOutlinedButton("Abrir boleto", onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri())) })
            }
            val metodo = status?.metodo
            if (metodo == MetodoPagamento.CREDIT_CARD || (metodo == null && pix == null && boleto == null)) {
                invoice?.let { url ->
                    PampaButton("Abrir pagamento", onClick = {
                        CustomTabsIntent.Builder().build().launchUrl(context, url.toUri())
                    })
                }
            }
            if (status?.statusPagamento == StatusPagamento.APROVADO) {
                PampaButton("Ver ingressos", onClick = {
                    nav.navigate("ingressos") { popUpTo("inicio") }
                })
            }
        }
    }
}

private fun ingressoEhHistorico(ingresso: IngressoResponse, agora: Instant): Boolean {
    val passado = runCatching { parseDataApi(ingresso.eventoDataInicio).isBefore(agora) }.getOrDefault(false)
    return ingresso.status != StatusIngresso.ATIVO || passado
}

// O QR Code PIX está escondido por enquanto: o backend não está conseguindo buscar
// o QR no Asaas e devolve o campo vazio. Enquanto isso, a tela mostra só
// "Aguardando pagamento", como o site. Quando o problema for resolvido, troque para true.
private const val MOSTRAR_QR_CODE_PIX = false

// Textos iguais aos da tela de pagamento do site (PagamentoStatusPage).
private fun tituloDoPagamento(status: StatusPagamento?) = when (status) {
    StatusPagamento.APROVADO -> "Compra realizada com sucesso!"
    StatusPagamento.RECUSADO, StatusPagamento.CANCELADO, StatusPagamento.ESTORNADO -> "Pagamento não confirmado"
    null, StatusPagamento.AGUARDANDO -> "Aguardando pagamento"
}

private fun explicacaoDoPagamento(status: StatusPagamento?) = when (status) {
    StatusPagamento.APROVADO -> "Seus ingressos foram emitidos e já estão disponíveis em Ingressos."
    StatusPagamento.RECUSADO, StatusPagamento.CANCELADO, StatusPagamento.ESTORNADO ->
        "Não conseguimos confirmar o pagamento deste pedido. Nenhum valor foi cobrado e os ingressos não foram emitidos."
    null, StatusPagamento.AGUARDANDO -> "Assim que o pagamento for confirmado, esta tela é atualizada automaticamente."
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun IngressosRoute(container: AppContainer, nav: NavHostController) {
    val vm: IngressosViewModel = viewModel(factory = container.ingressosFactory)
    val items by vm.items.collectAsState()
    val loading by vm.loading.collectAsState()
    val error by vm.error.collectAsState()
    var historico by rememberSaveable { mutableStateOf(false) }
    val agora = remember { Instant.now() }
    val visiveis = items.filter { ingressoEhHistorico(it, agora) == historico }
    val proximos = items.count { !ingressoEhHistorico(it, agora) }
    Scaffold(topBar = { TopAppBar(title = { Text("Ingressos") }) }) { padding ->
        Column(Modifier.padding(padding)) {
            Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(!historico, { historico = false }, { Text("Próximos $proximos") })
                FilterChip(historico, { historico = true }, { Text("Histórico") })
            }
            if (error != null && items.isNotEmpty()) Text(error ?: "", color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp))
            StatusMessage(loading, error, visiveis.isEmpty(), "Nenhum ingresso nesta aba.", vm::refresh) {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(visiveis, key = { it.id }) { ingresso ->
                        // Ingresso que ainda vale ganha a borda dourada, para achar rápido na portaria.
                        val corDaBorda = if (ingresso.status == StatusIngresso.ATIVO) LocalPampaCustomColors.current.highlight else null
                        PampaCard(
                            onClick = { nav.navigate("ingresso/${ingresso.id}") },
                            modifier = Modifier.fillMaxWidth(),
                            corDaBorda = corDaBorda,
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Text(ingresso.eventoNome, style = MaterialTheme.typography.titleMedium)
                                Text(ingresso.loteNome)
                                StatusSelo(seloDoIngresso(ingresso.status), Modifier.padding(top = 6.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun IngressoDetalheRoute(container: AppContainer, id: String, onBack: () -> Unit) {
    val vm: IngressosViewModel = viewModel(factory = container.ingressosFactory)
    val items by vm.items.collectAsState()
    val ingresso = items.find { it.id == id }
    val pedido by vm.pedido.collectAsState()
    val mensagem by vm.refundMessage.collectAsState()
    var sheet by rememberSaveable { mutableStateOf(false) }
    var motivo by rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current
    LaunchedEffect(ingresso?.pedidoId) { vm.carregarPedido(ingresso?.pedidoId) }
    DisposableEffect(ingresso?.status) {
        val window = (context as Activity).window
        val anterior = window.attributes.screenBrightness
        if (ingresso?.status == StatusIngresso.ATIVO) {
            window.attributes = window.attributes.apply { screenBrightness = 1f }
        }
        onDispose { window.attributes = window.attributes.apply { screenBrightness = anterior } }
    }
    Scaffold(topBar = { TopAppBar(title = { Text("Ingresso") }, navigationIcon = { BotaoVoltar(onBack) }) }) { padding ->
        if (ingresso == null) {
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) { Text("Ingresso ainda não está na carteira.") }
            return@Scaffold
        }
        Column(Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(ingresso.eventoNome, style = MaterialTheme.typography.headlineMedium)
            Text(formatarDataLonga(ingresso.eventoDataInicio))
            Text(ingresso.eventoLocal)
            Text(ingresso.loteNome)
            if (ingresso.status == StatusIngresso.ATIVO) {
                val bitmap = remember(ingresso.qrCodeHash) { qrBitmap(ingresso.qrCodeHash) }
                Image(
                    bitmap.asImageBitmap(),
                    "QR do ingresso",
                    Modifier.size(260.dp).align(Alignment.CenterHorizontally),
                    contentScale = ContentScale.Fit,
                )
                Text("Mostre este código na entrada. Ele fica salvo neste aparelho.", style = MaterialTheme.typography.bodyMedium)
            }
            Text(if (ingresso.pdfUrl.isNullOrBlank()) "PDF em geração…" else "PDF disponível")
            ingresso.pdfUrl?.let { url ->
                PampaOutlinedButton("Baixar PDF", onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri())) })
            }
            Text(if (ingresso.certificadoUrl.isNullOrBlank()) "Certificado liberado depois do check-in." else "Certificado disponível")
            ingresso.certificadoUrl?.let { url ->
                PampaOutlinedButton("Baixar certificado", onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri())) })
            }
            if (ingresso.reembolsoSolicitado) Text("Reembolso solicitado.")
            if (vm.podeReembolsar(ingresso)) {
                PampaOutlinedButton("Solicitar reembolso", onClick = { sheet = true })
            }
            mensagem?.let { Text(it) }
            pedido?.let { InfoRow("Pedido", seloDoPedido(it.status).texto) }
        }
    }
    if (sheet && ingresso?.pedidoId != null) {
        ModalBottomSheet(onDismissRequest = { sheet = false }, sheetState = rememberModalBottomSheetState()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("O reembolso vale para o pedido inteiro.", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(motivo, { motivo = it.take(500) }, label = { Text("Motivo") }, modifier = Modifier.fillMaxWidth())
                PampaButton("Confirmar reembolso", {
                    vm.reembolsar(ingresso.pedidoId, motivo)
                    sheet = false
                })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilRoute(container: AppContainer) {
    val vm: PerfilViewModel = viewModel(factory = container.perfilFactory)
    val usuario by vm.usuario.collectAsState()
    val error by vm.error.collectAsState()
    val preferenciaDeTema by vm.preferenciaDeTema.collectAsState()
    Scaffold(topBar = { TopAppBar(title = { Text("Perfil") }) }) { padding ->
        Column(Modifier.padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            val user = usuario
            if (user == null) {
                Text("Carregando perfil…")
            } else {
                InfoRow("Nome", user.nome)
                InfoRow("E-mail", user.email)
                InfoRow("Documento", user.cpfCnpj)
                InfoRow("Celular", user.celular)
                InfoRow("Perfil", if (user.perfil.name == "ORGANIZADOR") "Organizador" else "Participante")
                Text("A edição de dados ainda não está na API.", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(12.dp))
                EscolhaDeTema(preferenciaDeTema, vm::escolherTema)
                Spacer(Modifier.height(12.dp))
                PampaButton("Sair", vm::sair)
            }
        }
    }
}

/** Seletor de tema da aba Conta: Escuro, Claro ou Sistema (segue o Android). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EscolhaDeTema(temaAtual: PreferenciaDeTema, aoEscolher: (PreferenciaDeTema) -> Unit) {
    val opcoes = listOf(
        PreferenciaDeTema.Escuro to "Escuro",
        PreferenciaDeTema.Claro to "Claro",
        PreferenciaDeTema.Sistema to "Sistema",
    )
    Text("Aparência", style = MaterialTheme.typography.titleMedium)
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        opcoes.forEachIndexed { posicao, (tema, rotulo) ->
            SegmentedButton(
                selected = tema == temaAtual,
                onClick = { aoEscolher(tema) },
                shape = SegmentedButtonDefaults.itemShape(index = posicao, count = opcoes.size),
            ) {
                Text(rotulo)
            }
        }
    }
}

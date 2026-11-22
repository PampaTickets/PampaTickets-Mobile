package br.com.pampatickets.ui.organizador

import br.com.pampatickets.domain.textoDaPresenca
import androidx.compose.foundation.layout.WindowInsets
import br.com.pampatickets.domain.seloDoEvento
import br.com.pampatickets.ui.StatusSelo
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import br.com.pampatickets.AppContainer
import br.com.pampatickets.data.EventoResponse
import br.com.pampatickets.domain.ResultadoCheckin
import br.com.pampatickets.domain.formatarReaisSempre
import br.com.pampatickets.ui.InfoRow
import br.com.pampatickets.ui.PampaButton
import br.com.pampatickets.ui.PampaOutlinedButton
import br.com.pampatickets.ui.StatusMessage
import br.com.pampatickets.ui.eventos.EventoFormularioRoute
import br.com.pampatickets.ui.eventos.GerenciarEventoRoute
import br.com.pampatickets.ui.eventos.LoteFormularioRoute
import br.com.pampatickets.ui.fotos.FotosOrganizadorRoute
import br.com.pampatickets.ui.CartaoDeNumero
import br.com.pampatickets.ui.TituloDaSecao
import br.com.pampatickets.data.RelatorioResumoResponse
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import br.com.pampatickets.ui.participante.PerfilRoute
import br.com.pampatickets.ui.theme.JetBrainsMonoFontFamily
import br.com.pampatickets.ui.theme.EscuroNoite
import br.com.pampatickets.ui.theme.ScannerFundoAceito
import br.com.pampatickets.ui.theme.ScannerFundoRecusado
import br.com.pampatickets.ui.PampaCard
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors
import kotlinx.coroutines.delay

private val tabs = listOf("eventos", "scanner", "painel", "perfil")
private val labels = mapOf("eventos" to "Eventos", "scanner" to "Scanner", "painel" to "Painel", "perfil" to "Perfil")
private val tabIcons = mapOf(
    "eventos" to Icons.Filled.Event,
    "scanner" to Icons.Filled.QrCodeScanner,
    "painel" to Icons.Filled.BarChart,
    "perfil" to Icons.Filled.Person,
)

@Composable
fun OrganizadorNav(container: AppContainer) {
    val nav = rememberNavController()
    val route = nav.currentBackStackEntryAsState().value?.destination?.route
    // Todas as abas seguem o tema escolhido, inclusive o Scanner. Antes o
    // Scanner trocava o app inteiro para o escuro e, no tema claro, as barras
    // mudavam de cor de repente. Agora só a área da câmera é escura.
    OrganizadorScaffold(container, nav, route)
}

@Composable
private fun OrganizadorScaffold(
    container: AppContainer,
    nav: NavHostController,
    route: String?,
) {
    Scaffold(
        // Cada tela cuida do espaço da barra de status (a barra do topo já faz
        // isso). Sem esta linha, o espaço era somado duas vezes e sobrava um vão.
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
        if (route in tabs) {
            NavigationBar {
                tabs.forEach { id ->
                    NavigationBarItem(
                        selected = route == id,
                        onClick = { irParaAba(nav, id) },
                        label = { Text(labels.getValue(id)) },
                        icon = { Icon(tabIcons.getValue(id), labels.getValue(id)) },
                    )
                }
            }
        }
    }) { padding ->
        NavHost(nav, startDestination = "eventos", modifier = Modifier.padding(padding)) {
            composable("eventos") {
                EventosOrganizadorRoute(
                    container,
                    onNovoEvento = { nav.navigate("novo-evento") },
                    onGerenciar = { eventoId -> nav.navigate("evento/$eventoId") },
                    onAbrirFotos = { eventoId -> nav.navigate("fotos/$eventoId") },
                    onIrParaAba = { aba -> irParaAba(nav, aba) },
                )
            }
            composable("scanner") { ScannerRoute(container) }
            composable("painel") {
                PainelRoute(container, onAbrirFotos = { eventoId -> nav.navigate("fotos/$eventoId") })
            }
            composable("perfil") { PerfilRoute(container) }
            // Fora das abas: a barra de baixo some e a tela tem seta de voltar.
            composable("fotos/{eventoId}") { entry ->
                FotosOrganizadorRoute(
                    container,
                    eventoId = entry.arguments?.getString("eventoId").orEmpty(),
                    onVoltar = { nav.popBackStack() },
                )
            }
            // Gestão de eventos (tarefa I5).
            composable("novo-evento") {
                EventoFormularioRoute(
                    container,
                    eventoId = null,
                    onVoltar = { nav.popBackStack() },
                    // Depois de criar, vai direto para a tela do evento, sem o
                    // formulário ficar na pilha do "voltar".
                    onSalvo = { eventoId ->
                        nav.navigate("evento/$eventoId") { popUpTo("novo-evento") { inclusive = true } }
                    },
                )
            }
            composable("evento/{eventoId}") { entry ->
                val eventoId = entry.arguments?.getString("eventoId").orEmpty()
                GerenciarEventoRoute(
                    container,
                    eventoId = eventoId,
                    onVoltar = { nav.popBackStack() },
                    onEditar = { nav.navigate("evento/$eventoId/editar") },
                    onNovoLote = { nav.navigate("evento/$eventoId/novo-lote") },
                    onAbrirFotos = { nav.navigate("fotos/$eventoId") },
                )
            }
            composable("evento/{eventoId}/editar") { entry ->
                EventoFormularioRoute(
                    container,
                    eventoId = entry.arguments?.getString("eventoId").orEmpty(),
                    onVoltar = { nav.popBackStack() },
                    onSalvo = { nav.popBackStack() },
                )
            }
            composable("evento/{eventoId}/novo-lote") { entry ->
                LoteFormularioRoute(
                    container,
                    eventoId = entry.arguments?.getString("eventoId").orEmpty(),
                    onVoltar = { nav.popBackStack() },
                )
            }
        }
    }
}

/**
 * Vai para uma das abas de baixo (Eventos, Scanner, Painel, Perfil) guardando
 * o estado da aba atual, igual a tocar no ícone da barra. Também usada pelos
 * atalhos do evento da portaria.
 */
private fun irParaAba(nav: NavHostController, aba: String) {
    nav.navigate(aba) {
        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PainelRoute(container: AppContainer, onAbrirFotos: (eventoId: String) -> Unit) {
    val vm: OrganizadorViewModel = viewModel(factory = container.organizadorFactory)
    val state by vm.state.collectAsState()
    val context = LocalContext.current
    val resumo = state.resumo
    val evento = state.eventos.find { it.id == state.selecionadoId }
    Scaffold(topBar = { TopAppBar(title = { Text("Painel") }) }) { padding ->
        Column(
            Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val eventoId = state.selecionadoId
            if (eventoId == null) {
                Text("Escolha um evento na aba Eventos.")
                return@Column
            }
            Text(evento?.nome ?: resumo?.eventoNome ?: "Evento", style = MaterialTheme.typography.headlineMedium)
            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            if (resumo != null) {
                ResumoDoPainel(resumo)
                PampaOutlinedButton("Baixar relatório em PDF", onClick = { vm.baixarPdf(context) })
            }
            PampaButton("Fotos do evento", { onAbrirFotos(eventoId) })
            state.pdfError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            PampaCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Repasse", style = MaterialTheme.typography.titleMedium)
                    Text("Em breve. O modelo de taxa e repasse ainda não foi definido.")
                }
            }
        }
    }
}

/**
 * Números do evento em cartões, como as métricas do site: público em cima
 * (ingressos, check-ins, comparecimento), dinheiro embaixo e uma linha por lote.
 */
@Composable
private fun ResumoDoPainel(resumo: RelatorioResumoResponse) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CartaoDeNumero("${resumo.totalIngressos}", "Ingressos", Modifier.weight(1f))
        CartaoDeNumero("${resumo.totalCheckins}", "Check-ins", Modifier.weight(1f))
        CartaoDeNumero(textoDaPresenca(resumo.totalIngressos, resumo.totalCheckins), "Presença", Modifier.weight(1f), destaque = true)
    }
    CartaoDeNumero(formatarReaisSempre(resumo.receitaLiquida), "Receita líquida", Modifier.fillMaxWidth(), destaque = true)
    PampaCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            InfoRow("Receita bruta", formatarReaisSempre(resumo.receitaBruta))
            InfoRow("Descontos de cupons", formatarReaisSempre(resumo.descontoCupons))
            InfoRow("Reembolsado", formatarReaisSempre(resumo.valorReembolsado))
        }
    }
    if (resumo.lotes.isNotEmpty()) {
        TituloDaSecao("Por lote")
        resumo.lotes.forEach { lote ->
            PampaCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Text(lote.nome, style = MaterialTheme.typography.titleMedium)
                    InfoRow("Vendidos / check-ins", "${lote.vendidos} / ${lote.checkins}")
                    InfoRow("Receita", formatarReaisSempre(lote.receita))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScannerRoute(container: AppContainer) {
    val vm: ScannerViewModel = viewModel(factory = container.scannerFactory)
    val state by vm.state.collectAsState()
    val context = LocalContext.current
    var permitido by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    val pedido = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { permitido = it }
    var manual by remember { mutableStateOf("") }
    var lanterna by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    LaunchedEffect(state.resultado) {
        if (state.resultado == ResultadoCheckin.Valido) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            delay(1500)
            vm.liberar()
        } else if (state.resultado != null) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }
    Scaffold(topBar = { TopAppBar(title = { Text(state.eventoNome ?: "Scanner") }) }) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            if (!state.eventoCarregado) {
                Box(Modifier.fillMaxSize())
            } else if (state.eventoId == null) {
                Column(Modifier.align(Alignment.Center).padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Escolha um evento na aba Eventos antes de ler ingressos.")
                }
            } else if (!permitido) {
                Column(Modifier.align(Alignment.Center).padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("A câmera é necessária para o check-in.")
                    PampaButton("Permitir câmera", { pedido.launch(Manifest.permission.CAMERA) })
                }
            } else if (state.resultado == null) {
                // Fundo escuro só atrás da câmera, enquanto a imagem não aparece.
                Box(Modifier.fillMaxSize().background(EscuroNoite)) {
                    CameraPreview(lanterna, onCode = vm::ler)
                }
                CodigoManual(
                    codigo = manual,
                    onCodigoMudou = { manual = it },
                    onValidar = { vm.ler(manual) },
                    lanternaAcesa = lanterna,
                    onTrocarLanterna = { lanterna = !lanterna },
                    modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
                )
            } else {
                ResultadoTela(state, vm::liberar)
            }
        }
    }
}

/**
 * Campo para digitar o código do ingresso quando a câmera não lê o QR, mais o
 * botão da lanterna. Fica num cartão com as cores do tema para ser legível
 * por cima da imagem da câmera, no tema claro e no escuro.
 */
@Composable
private fun CodigoManual(
    codigo: String,
    onCodigoMudou: (String) -> Unit,
    onValidar: () -> Unit,
    lanternaAcesa: Boolean,
    onTrocarLanterna: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PampaCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(codigo, onCodigoMudou, label = { Text("Código do ingresso") }, modifier = Modifier.fillMaxWidth())
            PampaButton("Validar código", onValidar)
            TextButton(onTrocarLanterna) { Text(if (lanternaAcesa) "Apagar lanterna" else "Acender lanterna") }
        }
    }
}

@Composable
private fun ResultadoTela(state: ScannerUi, onContinue: () -> Unit) {
    val ok = state.resultado == ResultadoCheckin.Valido
    Column(
        Modifier.fillMaxSize().background(if (ok) ScannerFundoAceito else ScannerFundoRecusado).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(tituloResultado(state.resultado), style = MaterialTheme.typography.headlineLarge, color = Color.White)
        Text(state.detalhe.orEmpty(), color = Color.White)
        if (!ok) {
            PampaButton("Ler outro", onContinue, modifier = Modifier.padding(top = 24.dp))
        }
    }
}

private fun tituloResultado(resultado: ResultadoCheckin?) = when (resultado) {
    ResultadoCheckin.Valido -> "Entrou"
    ResultadoCheckin.JaUtilizado -> "Já utilizado"
    ResultadoCheckin.IngressoCancelado -> "Ingresso cancelado"
    ResultadoCheckin.EventoCancelado -> "Evento cancelado"
    ResultadoCheckin.NaoEncontrado -> "Não encontrado"
    ResultadoCheckin.Outro, null -> "Não foi possível validar"
}

@Composable
private fun CameraPreview(lanterna: Boolean, onCode: (String) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val executor = remember { Executors.newSingleThreadExecutor() }
    DisposableEffect(executor) {
        onDispose { executor.shutdown() }
    }
    AndroidView(
        factory = { ctx ->
            PreviewView(ctx).also { previewView ->
                val future = ProcessCameraProvider.getInstance(ctx)
                future.addListener({
                    val provider = future.get()
                    val preview = Preview.Builder().build().also { it.surfaceProvider = previewView.surfaceProvider }
                    val analysis = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()
                    val scanner = BarcodeScanning.getClient()
                    analysis.setAnalyzer(executor) { imageProxy ->
                        val media = imageProxy.image
                        if (media == null) {
                            imageProxy.close()
                            return@setAnalyzer
                        }
                        val input = InputImage.fromMediaImage(media, imageProxy.imageInfo.rotationDegrees)
                        scanner.process(input)
                            .addOnSuccessListener { codes ->
                                codes.firstOrNull { !it.rawValue.isNullOrBlank() }?.rawValue?.let(onCode)
                            }
                            .addOnCompleteListener { imageProxy.close() }
                    }
                    provider.unbindAll()
                    val camera = provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis)
                    camera.cameraControl.enableTorch(lanterna)
                    previewView.tag = camera
                }, ContextCompat.getMainExecutor(ctx))
            }
        },
        update = { previewView ->
            (previewView.tag as? androidx.camera.core.Camera)?.cameraControl?.enableTorch(lanterna)
        },
        modifier = Modifier.fillMaxSize(),
    )
}

package br.com.pampatickets.ui.organizador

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import br.com.pampatickets.ui.participante.PerfilRoute
import br.com.pampatickets.ui.theme.JetBrainsMonoFontFamily
import br.com.pampatickets.ui.theme.PampaTicketsTheme
import br.com.pampatickets.ui.theme.EscuroNoite
import br.com.pampatickets.ui.theme.LocalTemaEscuro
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
    val temaEscolhidoEhEscuro = LocalTemaEscuro.current
    // O scanner fica sempre no escuro: a câmera ocupa a tela e a portaria
    // costuma ser mal iluminada. As outras abas seguem o tema escolhido.
    PampaTicketsTheme(escuro = route == "scanner" || temaEscolhidoEhEscuro) {
        OrganizadorScaffold(container, nav, route)
    }
}

@Composable
private fun OrganizadorScaffold(
    container: AppContainer,
    nav: NavHostController,
    route: String?,
) {
    Scaffold(bottomBar = {
        if (route in tabs) {
            NavigationBar {
                tabs.forEach { id ->
                    NavigationBarItem(
                        selected = route == id,
                        onClick = {
                            nav.navigate(id) {
                                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        label = { Text(labels.getValue(id)) },
                        icon = { Icon(tabIcons.getValue(id), labels.getValue(id)) },
                    )
                }
            }
        }
    }) { padding ->
        NavHost(nav, startDestination = "eventos", modifier = Modifier.padding(padding)) {
            composable("eventos") {
                EventosRoute(
                    container,
                    onNovoEvento = { nav.navigate("novo-evento") },
                    onGerenciar = { eventoId -> nav.navigate("evento/$eventoId") },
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EventosRoute(
    container: AppContainer,
    onNovoEvento: () -> Unit,
    onGerenciar: (eventoId: String) -> Unit,
) {
    val vm: OrganizadorViewModel = viewModel(factory = container.organizadorFactory)
    val state by vm.state.collectAsState()
    // Recarrega ao voltar para a aba, para mostrar um evento recém-criado ou alterado.
    LaunchedEffect(Unit) { vm.refresh() }
    Scaffold(
        topBar = { TopAppBar(title = { Text("Eventos") }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNovoEvento,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Novo evento") },
            )
        },
    ) { padding ->
        Box(Modifier.padding(padding)) {
            StatusMessage(
                state.loading,
                state.error,
                state.eventos.isEmpty(),
                "Você ainda não tem eventos. Toque em \"Novo evento\" para criar o primeiro.",
                vm::refresh,
            ) {
                // Espaço embaixo para o último cartão não ficar atrás do botão "Novo evento".
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.eventos, key = { it.id }) { evento ->
                        EventoOrganizadorCard(
                            evento,
                            selecionado = evento.id == state.selecionadoId,
                            onClick = { vm.selecionar(evento.id) },
                            onGerenciar = { onGerenciar(evento.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EventoOrganizadorCard(
    evento: EventoResponse,
    selecionado: Boolean,
    onClick: () -> Unit,
    onGerenciar: () -> Unit,
) {
    PampaCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(evento.nome, style = MaterialTheme.typography.titleMedium)
            StatusSelo(seloDoEvento(evento.status), Modifier.padding(vertical = 4.dp))
            Text(if (selecionado) "Evento da portaria" else "Toque para usar no scanner")
            TextButton(onGerenciar, Modifier.align(Alignment.End)) { Text("Gerenciar") }
        }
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
        Column(Modifier.padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val eventoId = state.selecionadoId
            if (eventoId == null) {
                Text("Escolha um evento na aba Eventos.")
                return@Column
            }
            Text(evento?.nome ?: resumo?.eventoNome ?: "Evento", style = MaterialTheme.typography.headlineMedium)
            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            PampaButton("Fotos do evento", { onAbrirFotos(eventoId) })
            if (resumo != null) {
                InfoRow("Receita bruta", formatarReaisSempre(resumo.receitaBruta))
                InfoRow("Descontos", formatarReaisSempre(resumo.descontoCupons))
                InfoRow("Reembolsado", formatarReaisSempre(resumo.valorReembolsado))
                InfoRow("Receita líquida", formatarReaisSempre(resumo.receitaLiquida))
                Text("Ingressos ${resumo.totalIngressos}", fontFamily = JetBrainsMonoFontFamily)
                Text("Check-ins ${resumo.totalCheckins}", fontFamily = JetBrainsMonoFontFamily)
                Text("Comparecimento ${"%.0f".format(resumo.taxaComparecimento)}%", fontFamily = JetBrainsMonoFontFamily)
                PampaOutlinedButton("Baixar PDF", onClick = { vm.baixarPdf(context) })
            }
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
        Box(Modifier.padding(padding).fillMaxSize().background(EscuroNoite)) {
            if (!state.eventoCarregado) {
                Box(Modifier.fillMaxSize())
            } else if (state.eventoId == null) {
                Column(Modifier.align(Alignment.Center).padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Escolha um evento na aba Eventos antes de ler ingressos.", color = Color.White)
                }
            } else if (!permitido) {
                Column(Modifier.align(Alignment.Center).padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("A câmera é necessária para o check-in.", color = Color.White)
                    PampaButton("Permitir câmera", { pedido.launch(Manifest.permission.CAMERA) })
                }
            } else if (state.resultado == null) {
                CameraPreview(lanterna, onCode = vm::ler)
                Column(Modifier.align(Alignment.BottomCenter).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(manual, { manual = it }, label = { Text("Hash manual") }, modifier = Modifier.fillMaxWidth())
                    PampaButton("Validar código", { vm.ler(manual) })
                    TextButton({ lanterna = !lanterna }) { Text(if (lanterna) "Apagar lanterna" else "Acender lanterna") }
                }
            } else {
                ResultadoTela(state, vm::liberar)
            }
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

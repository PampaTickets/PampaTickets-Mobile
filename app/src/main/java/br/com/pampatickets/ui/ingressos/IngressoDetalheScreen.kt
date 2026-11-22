package br.com.pampatickets.ui.ingressos

import androidx.compose.ui.res.stringResource
import br.com.pampatickets.R
import br.com.pampatickets.ui.textoNaTela
import androidx.annotation.StringRes
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.pampatickets.AppContainer
import br.com.pampatickets.data.AgendaDoCelular
import br.com.pampatickets.data.IngressoResponse
import br.com.pampatickets.data.StatusIngresso
import br.com.pampatickets.domain.compromissoDoIngresso
import br.com.pampatickets.domain.formatarDataLonga
import br.com.pampatickets.domain.formatarHora
import br.com.pampatickets.domain.seloDoIngresso
import br.com.pampatickets.domain.seloDoPedido
import br.com.pampatickets.ui.LinhaComIcone
import br.com.pampatickets.ui.PampaButton
import br.com.pampatickets.ui.PampaCard
import br.com.pampatickets.ui.StatusSelo
import br.com.pampatickets.ui.BotaoVoltar
import br.com.pampatickets.ui.EstadoVazio
import br.com.pampatickets.ui.participante.IngressosViewModel
import br.com.pampatickets.ui.qr.qrBitmap
import br.com.pampatickets.ui.theme.JetBrainsMonoFontFamily
import br.com.pampatickets.ui.theme.LocalPampaCustomColors

/**
 * Um ingresso do participante, redesenhado como um ingresso de papel
 * (tarefa I10): em cima, o evento; no meio, um picote; embaixo, o QR Code
 * num quadro branco, que é o que a portaria lê. Depois vêm os documentos
 * (PDF e certificado) e, no fim, o reembolso, longe do QR para ninguém tocar sem querer.
 *
 * Com o ingresso ativo, a tela fica com o brilho no máximo enquanto aberta,
 * para o leitor da portaria ler o QR mesmo com o celular escurecido.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IngressoDetalheRoute(container: AppContainer, id: String, onBack: () -> Unit) {
    val vm: IngressosViewModel = viewModel(factory = container.ingressosFactory)
    val ingressos by vm.items.collectAsState()
    val ingresso = ingressos.find { it.id == id }
    val pedido by vm.pedido.collectAsState()
    val mensagem by vm.refundMessage.collectAsState()
    var pedindoReembolso by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(ingresso?.pedidoId) { vm.carregarPedido(ingresso?.pedidoId) }
    BrilhoNoMaximo(ligado = ingresso?.status == StatusIngresso.ATIVO)

    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.ingresso_titulo)) }, navigationIcon = { BotaoVoltar(onBack) }) }) { padding ->
        if (ingresso == null) {
            Box(Modifier.padding(padding)) {
                EstadoVazio(Icons.Filled.ConfirmationNumber, stringResource(R.string.ingresso_nao_encontrado), stringResource(R.string.ingresso_nao_encontrado_dica))
            }
            return@Scaffold
        }
        Column(
            Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            IngressoDePapel(ingresso)
            Documentos(ingresso)
            pedido?.let { Text(stringResource(R.string.ingresso_pedido, stringResource(seloDoPedido(it.status).texto)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            mensagem?.let { Text(textoNaTela(it), style = MaterialTheme.typography.bodyMedium) }
            if (ingresso.reembolsoSolicitado) {
                Text(stringResource(R.string.ingresso_reembolso_solicitado), style = MaterialTheme.typography.bodyMedium)
            }
            if (vm.podeReembolsar(ingresso)) {
                TextButton({ pedindoReembolso = true }, Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.ingresso_solicitar_reembolso), color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }

    val pedidoId = ingresso?.pedidoId
    if (pedindoReembolso && pedidoId != null) {
        PedidoDeReembolso(
            onConfirmar = { motivo ->
                vm.reembolsar(pedidoId, motivo)
                pedindoReembolso = false
            },
            onFechar = { pedindoReembolso = false },
        )
    }
}

/** Liga o brilho máximo da tela enquanto [ligado] e devolve o brilho de antes ao sair. */
@Composable
private fun BrilhoNoMaximo(ligado: Boolean) {
    val context = LocalContext.current
    DisposableEffect(ligado) {
        val janela = (context as Activity).window
        val brilhoAnterior = janela.attributes.screenBrightness
        if (ligado) janela.attributes = janela.attributes.apply { screenBrightness = 1f }
        onDispose { janela.attributes = janela.attributes.apply { screenBrightness = brilhoAnterior } }
    }
}

/** O cartão em forma de ingresso: dados do evento, picote e QR Code. */
@Composable
private fun IngressoDePapel(ingresso: IngressoResponse) {
    val ativo = ingresso.status == StatusIngresso.ATIVO
    val corDaBorda = if (ativo) LocalPampaCustomColors.current.highlight else null
    PampaCard(Modifier.fillMaxWidth(), corDaBorda = corDaBorda) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            StatusSelo(seloDoIngresso(ingresso.status))
            Text(ingresso.eventoNome, style = MaterialTheme.typography.headlineMedium)
            LinhaComIcone(Icons.Filled.CalendarMonth, stringResource(R.string.ingresso_data_e_hora, formatarDataLonga(ingresso.eventoDataInicio), formatarHora(ingresso.eventoDataInicio)))
            LinhaComIcone(Icons.Filled.Place, ingresso.eventoLocal)
            LinhaComIcone(Icons.Filled.ConfirmationNumber, ingresso.loteNome)
        }
        Picote()
        Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            if (ativo) {
                QrDoIngresso(ingresso.qrCodeHash)
                Text(
                    stringResource(R.string.ingresso_mostre_na_entrada),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 12.dp),
                )
            } else {
                Text(
                    stringResource(textoDoIngressoInativo(ingresso.status)),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** Linha tracejada que separa o canhoto do ingresso, como num ingresso de papel. */
@Composable
private fun Picote() {
    val cor = MaterialTheme.colorScheme.outline
    Canvas(Modifier.fillMaxWidth().height(1.dp).padding(horizontal = 12.dp)) {
        drawLine(
            color = cor,
            start = Offset(0f, 0f),
            end = Offset(size.width, 0f),
            strokeWidth = size.height,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)),
        )
    }
}

/**
 * QR Code num quadro branco, nos dois temas: o leitor da portaria lê melhor
 * código escuro sobre fundo claro. Embaixo, o código em mono, para a
 * portaria digitar à mão se a câmera falhar.
 */
@Composable
private fun QrDoIngresso(codigo: String) {
    val imagem = remember(codigo) { qrBitmap(codigo) }
    val cores = LocalPampaCustomColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.background(cores.qrBackground, MaterialTheme.shapes.medium).padding(16.dp)) {
            Image(imagem.asImageBitmap(), stringResource(R.string.ingresso_qr), Modifier.size(240.dp), contentScale = ContentScale.Fit)
        }
        // O código inteiro e exatamente como é: o backend diferencia maiúsculas de minúsculas.
        Text(
            codigo,
            fontFamily = JetBrainsMonoFontFamily,
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

/** Frase do ingresso que não vale mais. O ativo nunca chega aqui: ele mostra o QR Code. */
@StringRes
private fun textoDoIngressoInativo(status: StatusIngresso): Int = when (status) {
    StatusIngresso.UTILIZADO -> R.string.ingresso_ja_usado
    StatusIngresso.CANCELADO, StatusIngresso.ATIVO -> R.string.ingresso_cancelado
}

/** PDF do ingresso e certificado de participação, como linhas tocáveis. */
@Composable
private fun Documentos(ingresso: IngressoResponse) {
    val context = LocalContext.current
    fun abrir(url: String) = context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
    PampaCard(Modifier.fillMaxWidth()) {
        LinhaDeDocumento(
            icone = Icons.Filled.Description,
            titulo = stringResource(R.string.ingresso_pdf),
            detalhe = stringResource(if (ingresso.pdfUrl.isNullOrBlank()) R.string.ingresso_pdf_gerando else R.string.ingresso_toque_para_baixar),
            url = ingresso.pdfUrl,
            onAbrir = ::abrir,
        )
        // Agenda manual (tarefa I11): abre o app de agenda preenchido, sem pedir permissão.
        if (ingresso.status == StatusIngresso.ATIVO) {
            HorizontalDivider()
            LinhaDeDocumento(
                icone = Icons.Filled.EventAvailable,
                titulo = stringResource(R.string.ingresso_adicionar_agenda),
                detalhe = stringResource(R.string.ingresso_adicionar_agenda_dica),
                url = "agenda",
                onAbrir = {
                    try {
                        context.startActivity(AgendaDoCelular.intentDeAdicionar(context, compromissoDoIngresso(ingresso)))
                    } catch (_: ActivityNotFoundException) {
                        // Aparelho sem app de agenda: não há o que abrir.
                    }
                },
            )
        }
        HorizontalDivider()
        LinhaDeDocumento(
            icone = Icons.Filled.WorkspacePremium,
            titulo = stringResource(R.string.ingresso_certificado),
            detalhe = stringResource(if (ingresso.certificadoUrl.isNullOrBlank()) R.string.ingresso_certificado_depois else R.string.ingresso_toque_para_baixar),
            url = ingresso.certificadoUrl,
            onAbrir = ::abrir,
        )
    }
}

/** Uma linha de documento. Sem [url], fica apagada e não reage ao toque. */
@Composable
private fun LinhaDeDocumento(icone: ImageVector, titulo: String, detalhe: String, url: String?, onAbrir: (String) -> Unit) {
    val disponivel = !url.isNullOrBlank()
    val corDoTexto = if (disponivel) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
    TextButton(onClick = { if (url != null) onAbrir(url) }, enabled = disponivel, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(icone, contentDescription = null, tint = if (disponivel) LocalPampaCustomColors.current.textoVerde else corDoTexto)
            Column(Modifier.weight(1f)) {
                Text(titulo, style = MaterialTheme.typography.titleMedium, color = corDoTexto)
                Text(detalhe, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (disponivel) Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = corDoTexto)
        }
    }
}

/** Formulário de reembolso, que sobe de baixo. Avisa que vale para o pedido inteiro. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PedidoDeReembolso(onConfirmar: (motivo: String) -> Unit, onFechar: () -> Unit) {
    var motivo by rememberSaveable { mutableStateOf("") }
    ModalBottomSheet(onDismissRequest = onFechar, sheetState = rememberModalBottomSheetState()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.ingresso_solicitar_reembolso), style = MaterialTheme.typography.titleLarge)
            Text(
                stringResource(R.string.ingresso_reembolso_aviso),
                style = MaterialTheme.typography.bodyMedium,
            )
            OutlinedTextField(motivo, { motivo = it.take(500) }, label = { Text(stringResource(R.string.ingresso_motivo_opcional)) }, modifier = Modifier.fillMaxWidth())
            PampaButton(stringResource(R.string.ingresso_confirmar_reembolso), { onConfirmar(motivo) })
        }
    }
}

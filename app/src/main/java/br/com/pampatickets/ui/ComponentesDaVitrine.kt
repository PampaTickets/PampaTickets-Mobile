package br.com.pampatickets.ui

import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.com.pampatickets.R
import br.com.pampatickets.data.EventoResponse
import br.com.pampatickets.domain.capaDoEvento
import br.com.pampatickets.domain.iniciais
import br.com.pampatickets.ui.theme.JetBrainsMonoFontFamily
import br.com.pampatickets.ui.theme.LocalPampaCustomColors
import coil3.compose.AsyncImage

// Peças visuais das telas de início e de evento (tarefa I6), no estilo da
// landing page: arte escura da marca, verde para destaque e números em mono.

/**
 * Capa do evento. Se o evento tiver foto (`imagem_url`), mostra a foto.
 * Senão, usa a arte da marca com as cores do evento por cima: cada evento
 * ganha uma cor fixa (escolhida pelo id), então a capa não muda entre telas.
 *
 * @param escurecerEmbaixo escurece a parte de baixo para o texto branco
 * escrito por cima da capa ficar legível.
 */
@Composable
fun CapaDoEvento(evento: EventoResponse, modifier: Modifier = Modifier, escurecerEmbaixo: Boolean = false) {
    val coresDoEvento = capaDoEvento(evento.id).map { Color(it).copy(alpha = 0.6f) }
    Box(modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh)) {
        Image(
            painter = painterResource(R.drawable.fundo_escuro),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(Modifier.fillMaxSize().background(Brush.linearGradient(coresDoEvento)))
        if (!evento.imagemUrl.isNullOrBlank()) {
            AsyncImage(
                model = evento.imagemUrl,
                contentDescription = stringResource(R.string.comum_capa_do_evento),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        if (escurecerEmbaixo) {
            Box(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(0.35f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.85f)),
                ),
            )
        }
    }
}

/** Círculo com as iniciais da pessoa, como no topo da tela de ingressos. */
@Composable
fun AvatarComIniciais(nome: String, tamanho: Dp = 48.dp) {
    Box(
        Modifier.size(tamanho)
            .clip(CircleShape)
            .background(LocalPampaCustomColors.current.sageTint)
            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(iniciais(nome), style = MaterialTheme.typography.titleMedium, color = LocalPampaCustomColors.current.textoVerde)
    }
}

/** Título de uma seção da tela, com uma ação opcional à direita (ex.: "Ver tudo"). */
@Composable
fun TituloDaSecao(titulo: String, modifier: Modifier = Modifier, acao: String? = null, onAcao: () -> Unit = {}) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(titulo, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        if (acao != null) {
            TextButton(onAcao) { Text(acao, color = LocalPampaCustomColors.current.textoVerde) }
        }
    }
}

/** Linha com ícone pequeno e texto (data, local). */
@Composable
fun LinhaComIcone(icone: ImageVector, texto: String, cor: Color = MaterialTheme.colorScheme.onSurfaceVariant) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(icone, contentDescription = null, tint = cor, modifier = Modifier.size(16.dp))
        Text(texto, style = MaterialTheme.typography.bodyMedium, color = cor, maxLines = 1)
    }
}

/**
 * Tela vazia com ícone, título, explicação e, se informado, um botão que
 * leva a pessoa para o próximo passo (ex.: "Encontrar eventos").
 */
@Composable
fun EstadoVazio(
    icone: ImageVector,
    titulo: String,
    texto: String,
    modifier: Modifier = Modifier,
    botao: String? = null,
    onBotao: () -> Unit = {},
) {
    Column(
        modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            Modifier.size(88.dp).clip(CircleShape).background(LocalPampaCustomColors.current.sageTint),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icone, contentDescription = null, tint = LocalPampaCustomColors.current.textoVerde, modifier = Modifier.size(44.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(titulo, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Text(texto, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (botao != null) {
            Spacer(Modifier.height(8.dp))
            PampaButton(botao, onBotao)
        }
    }
}

/** Cartão com um número grande e o rótulo embaixo, como as métricas do site. */
@Composable
fun CartaoDeNumero(valor: String, rotulo: String, modifier: Modifier = Modifier, destaque: Boolean = false) {
    PampaCard(modifier) {
        Column(Modifier.padding(14.dp)) {
            Text(
                valor,
                style = MaterialTheme.typography.headlineMedium,
                fontFamily = JetBrainsMonoFontFamily,
                color = if (destaque) LocalPampaCustomColors.current.textoVerde else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            Text(rotulo, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

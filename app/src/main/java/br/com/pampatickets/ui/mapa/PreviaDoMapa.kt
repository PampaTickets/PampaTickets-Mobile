package br.com.pampatickets.ui.mapa

import androidx.compose.ui.res.stringResource
import br.com.pampatickets.R
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.com.pampatickets.domain.ZOOM_DA_PREVIA
import br.com.pampatickets.domain.enderecoDoBloco
import br.com.pampatickets.domain.posicaoNoMapa
import br.com.pampatickets.ui.PampaOutlinedButton
import coil3.compose.AsyncImage
import coil3.network.NetworkHeaders
import coil3.network.httpHeaders
import coil3.request.ImageRequest

/**
 * Prévia do mapa no detalhe do evento (tarefa I8): um pedaço do mapa do
 * OpenStreetMap com um alfinete no local, e o botão "Ver no mapa", que abre
 * o app de mapas do celular (Google Maps ou o que a pessoa usar).
 *
 * A prévia é montada com as imagens dos blocos do mapa, carregadas pelo Coil,
 * que o app já usa para as fotos. Assim não precisa de chave do Google Maps
 * nem de biblioteca de mapas nova. Para mexer no mapa, a pessoa abre o app de mapas.
 */
@Composable
fun MapaDoEvento(nomeDoLocal: String, latitude: Double, longitude: Double) {
    val context = LocalContext.current
    val abrirMapa = { abrirNoAppDeMapas(context, latitude, longitude, nomeDoLocal) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        PreviaDoMapa(latitude, longitude, Modifier.clickable(onClick = abrirMapa))
        PampaOutlinedButton(stringResource(R.string.mapa_ver_no_mapa), onClick = abrirMapa)
    }
}

/** Tamanho em que cada bloco do mapa aparece na tela. Maior que isso, os nomes das ruas ficam borrados. */
private val TAMANHO_DO_BLOCO = 180.dp
private val ALTURA_DA_PREVIA = 200.dp
private val TAMANHO_DO_ALFINETE = 40.dp

/**
 * Monta a prévia com os blocos em volta do local, posicionados para que o
 * local fique bem no centro. Usa 5 blocos de largura e 3 de altura, o que
 * cobre a largura de qualquer celular; o que sobra fica cortado.
 */
@Composable
private fun PreviaDoMapa(latitude: Double, longitude: Double, modifier: Modifier = Modifier) {
    val posicao = posicaoNoMapa(latitude, longitude)
    BoxWithConstraints(
        modifier.fillMaxWidth().height(ALTURA_DA_PREVIA).clip(MaterialTheme.shapes.medium).clipToBounds()
            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
    ) {
        val centroX = maxWidth / 2
        val centroY = ALTURA_DA_PREVIA / 2
        for (colunaVizinha in -2..2) {
            for (linhaVizinha in -1..1) {
                // Canto do bloco: parte do centro, anda os blocos vizinhos e
                // volta a fração em que o local está dentro do próprio bloco.
                val esquerda = centroX + TAMANHO_DO_BLOCO * (colunaVizinha - posicao.fracaoX).toFloat()
                val topo = centroY + TAMANHO_DO_BLOCO * (linhaVizinha - posicao.fracaoY).toFloat()
                BlocoDoMapa(posicao.blocoX + colunaVizinha, posicao.blocoY + linhaVizinha, esquerda, topo)
            }
        }
        // A ponta do alfinete fica no local exato: por isso sobe a altura inteira dele.
        Icon(
            Icons.Filled.Place,
            contentDescription = stringResource(R.string.mapa_local_do_evento),
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier
                .offset(centroX - TAMANHO_DO_ALFINETE / 2, centroY - TAMANHO_DO_ALFINETE)
                .size(TAMANHO_DO_ALFINETE),
        )
        CreditoDoMapa(Modifier.align(Alignment.BottomEnd))
    }
}

/**
 * Uma imagem de bloco do mapa. O servidor do OpenStreetMap exige um
 * User-Agent que identifique o app; sem ele, pode recusar as imagens.
 */
@Composable
private fun BlocoDoMapa(blocoX: Int, blocoY: Int, esquerda: Dp, topo: Dp) {
    val pedido = ImageRequest.Builder(LocalContext.current)
        .data(enderecoDoBloco(ZOOM_DA_PREVIA, blocoX, blocoY))
        .httpHeaders(NetworkHeaders.Builder().set("User-Agent", "PampaTickets-Android/1.0").build())
        .build()
    AsyncImage(
        model = pedido,
        contentDescription = null,
        contentScale = ContentScale.FillBounds,
        modifier = Modifier.offset(esquerda, topo).size(TAMANHO_DO_BLOCO),
    )
}

/** O OpenStreetMap pede que o crédito apareça sempre junto do mapa. */
@Composable
private fun CreditoDoMapa(modifier: Modifier = Modifier) {
    Text(
        stringResource(R.string.mapa_credito),
        style = MaterialTheme.typography.labelSmall,
        color = Color.Black,
        modifier = modifier.background(Color.White.copy(alpha = 0.8f)).padding(horizontal = 6.dp, vertical = 2.dp),
    )
}

/**
 * Abre o local no app de mapas do celular. Primeiro tenta o endereço "geo:",
 * que o Android entrega ao app de mapas padrão (normalmente o Google Maps).
 * Se o celular não tiver app de mapas, abre o Google Maps no navegador.
 */
fun abrirNoAppDeMapas(context: Context, latitude: Double, longitude: Double, nomeDoLocal: String) {
    val enderecoGeo = Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude(${Uri.encode(nomeDoLocal)})")
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, enderecoGeo))
    } catch (_: ActivityNotFoundException) {
        val enderecoWeb = Uri.parse("https://www.google.com/maps/search/?api=1&query=$latitude,$longitude")
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, enderecoWeb))
        } catch (_: ActivityNotFoundException) {
            // Sem app de mapas e sem navegador: não há como mostrar o mapa.
        }
    }
}

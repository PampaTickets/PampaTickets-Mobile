package br.com.pampatickets.domain

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.tan

// Conta da prévia do mapa no detalhe do evento (tarefa I8). Fica fora da tela
// para poder ser testada sem o Android (MapaTest).
//
// O mapa do OpenStreetMap é dividido em quadrados de imagem ("blocos") de
// 256 x 256 pixels. No zoom z, o mundo inteiro tem 2^z blocos de largura e
// 2^z de altura. Para mostrar um ponto, descobrimos em qual bloco ele cai e
// em que posição dentro desse bloco.

/** Zoom da prévia: 16 mostra umas poucas quadras em volta do local. */
const val ZOOM_DA_PREVIA = 16

/**
 * Onde um ponto cai no mapa.
 *
 * @property blocoX coluna do bloco que contém o ponto.
 * @property blocoY linha do bloco que contém o ponto.
 * @property fracaoX posição dentro do bloco, de 0 (borda esquerda) a 1 (borda direita).
 * @property fracaoY posição dentro do bloco, de 0 (topo) a 1 (base).
 */
data class PosicaoNoMapa(val blocoX: Int, val blocoY: Int, val fracaoX: Double, val fracaoY: Double)

/** Fórmula padrão do OpenStreetMap para passar latitude e longitude para blocos. */
fun posicaoNoMapa(latitude: Double, longitude: Double, zoom: Int = ZOOM_DA_PREVIA): PosicaoNoMapa {
    val blocosPorLado = (1 shl zoom).toDouble()
    // Longitude é linear: -180° é a borda esquerda e 180° a direita.
    val x = (longitude + 180.0) / 360.0 * blocosPorLado
    // Latitude não é linear: o mapa estica perto dos polos (projeção de Mercator).
    val latitudeEmRadianos = latitude * PI / 180.0
    val y = (1.0 - ln(tan(latitudeEmRadianos) + 1.0 / cos(latitudeEmRadianos)) / PI) / 2.0 * blocosPorLado
    return PosicaoNoMapa(
        blocoX = floor(x).toInt(),
        blocoY = floor(y).toInt(),
        fracaoX = x - floor(x),
        fracaoY = y - floor(y),
    )
}

/** Endereço da imagem de um bloco no servidor do OpenStreetMap. */
fun enderecoDoBloco(zoom: Int, blocoX: Int, blocoY: Int): String =
    "https://tile.openstreetmap.org/$zoom/$blocoX/$blocoY.png"

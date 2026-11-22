package br.com.pampatickets

import br.com.pampatickets.domain.enderecoDoBloco
import br.com.pampatickets.domain.posicaoNoMapa
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Conta da prévia do mapa no detalhe do evento (tarefa I8). */
class MapaTest {
    @Test fun latitudeELongitudeZeroCaemNoMeioDoMundo() {
        // No zoom 1 o mundo tem 2 x 2 blocos; o ponto (0, 0) é o canto comum aos quatro.
        val posicao = posicaoNoMapa(0.0, 0.0, zoom = 1)
        assertEquals(1, posicao.blocoX)
        assertEquals(1, posicao.blocoY)
        assertEquals(0.0, posicao.fracaoX, 1e-9)
        assertEquals(0.0, posicao.fracaoY, 1e-9)
    }

    @Test fun parqueFarroupilhaCaiNoBlocoCertoNoZoom16() {
        // Valores calculados à parte com a fórmula do OpenStreetMap (asinh), outra forma da mesma conta.
        val posicao = posicaoNoMapa(-30.0368, -51.2165, zoom = 16)
        assertEquals(23444, posicao.blocoX)
        assertEquals(38505, posicao.blocoY)
        assertTrue(posicao.fracaoX in 0.0..1.0 && posicao.fracaoY in 0.0..1.0)
    }

    @Test fun montaOEnderecoDaImagemDoBloco() {
        assertEquals("https://tile.openstreetmap.org/16/23444/38505.png", enderecoDoBloco(16, 23444, 38505))
    }
}

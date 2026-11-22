package br.com.pampatickets

import br.com.pampatickets.data.LugarNominatim
import br.com.pampatickets.data.PampaJson
import br.com.pampatickets.data.PartesDoEndereco
import br.com.pampatickets.domain.nomeCurtoDoLocal
import org.junit.Assert.assertEquals
import org.junit.Test

/** Busca de endereço do formulário de evento (tarefa I7). */
class EnderecoTest {
    private val enderecoDoParque =
        "Parque Farroupilha, Bom Fim, Porto Alegre, Rio Grande do Sul, 90040-000, Brasil"

    @Test fun nomeCurtoUsaONomeDoLugarEACidade() {
        assertEquals(
            "Parque Farroupilha, Porto Alegre",
            nomeCurtoDoLocal("Parque Farroupilha", "Porto Alegre", enderecoDoParque),
        )
    }

    @Test fun semNomeDoLugarUsaOPrimeiroTrechoDoEndereco() {
        assertEquals(
            "Rua dos Andradas, Porto Alegre",
            nomeCurtoDoLocal(null, "Porto Alegre", "Rua dos Andradas, Centro Histórico, Porto Alegre, Brasil"),
        )
    }

    @Test fun naoRepeteACidadeQuandoOLugarEhACidade() {
        assertEquals("Porto Alegre", nomeCurtoDoLocal("Porto Alegre", "Porto Alegre", "Porto Alegre, Brasil"))
    }

    @Test fun leARespostaDoNominatim() {
        // Exemplo no formato jsonv2 do Nominatim: latitude e longitude vêm como texto.
        val resposta = """
            [{"place_id": 1, "lat": "-30.0368", "lon": "-51.2165", "name": "Parque Farroupilha",
              "display_name": "$enderecoDoParque",
              "address": {"town": "Porto Alegre", "state": "Rio Grande do Sul"}}]
        """.trimIndent()
        val sugestao = PampaJson.decodeFromString<List<LugarNominatim>>(resposta).single().paraSugestao()

        assertEquals("Parque Farroupilha, Porto Alegre", sugestao.local)
        assertEquals(enderecoDoParque, sugestao.enderecoCompleto)
        assertEquals(-30.0368, sugestao.latitude, 0.0)
        assertEquals(-51.2165, sugestao.longitude, 0.0)
    }

    @Test fun cidadeVemDoCampoQueExistir() {
        assertEquals("Gramado", PartesDoEndereco(town = "Gramado").cidade())
        assertEquals("Porto Alegre", PartesDoEndereco(city = "Porto Alegre", town = "Outro").cidade())
    }
}

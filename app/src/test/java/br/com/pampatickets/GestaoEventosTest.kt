package br.com.pampatickets

import br.com.pampatickets.data.StatusEvento
import br.com.pampatickets.data.TipoLote
import br.com.pampatickets.domain.CamposDoEvento
import br.com.pampatickets.domain.CamposDoLote
import br.com.pampatickets.domain.eventoAindaAberto
import br.com.pampatickets.domain.formatarDataHora
import br.com.pampatickets.domain.lerDataHora
import br.com.pampatickets.domain.lerPreco
import br.com.pampatickets.domain.dataHoraDoCampo
import br.com.pampatickets.domain.diaDoCalendario
import br.com.pampatickets.domain.milissegundosDoCalendario
import br.com.pampatickets.domain.montarEventoRequest
import br.com.pampatickets.domain.montarLoteRequest
import br.com.pampatickets.domain.podePublicar
import br.com.pampatickets.domain.problemaNoEvento
import br.com.pampatickets.domain.problemaNoLote
import br.com.pampatickets.domain.textoDaDataHora
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Regras dos formulários de evento e de lote (tarefa I5). */
class GestaoEventosTest {
    // Fuso fixo para o teste dar o mesmo resultado em qualquer computador.
    private val brasilia = ZoneId.of("America/Sao_Paulo")

    private val eventoValido = CamposDoEvento(
        nome = "Festa de fim de ano",
        local = "Parque Farroupilha",
        inicio = "31/12/2026 20:00",
        fim = "01/01/2027 02:00",
    )

    private val loteValido = CamposDoLote(
        nome = "1º lote",
        tipo = TipoLote.INTEIRA,
        preco = "50,00",
        quantidade = "100",
        inicioVenda = "01/12/2026 00:00",
        fimVenda = "31/12/2026 19:00",
    )

    @Test fun juntaDiaDoCalendarioEHoraDoRelogioNoTextoDoCampo() {
        assertEquals("31/12/2026 20:00", textoDaDataHora(LocalDate.of(2026, 12, 31), 20, 0))
        assertEquals("05/01/2027 09:05", textoDaDataHora(LocalDate.of(2027, 1, 5), 9, 5))
    }

    @Test fun leOCampoParaAbrirOCalendarioNoDiaJaEscolhido() {
        assertEquals(LocalDateTime.of(2026, 12, 31, 20, 0), dataHoraDoCampo("31/12/2026 20:00"))
        assertNull(dataHoraDoCampo(""))
    }

    @Test fun diaDoCalendarioNaoMudaComOFuso() {
        // O calendário devolve a meia-noite em UTC. Ida e volta dá o mesmo dia,
        // sem "voltar" para 30/12 por causa do fuso do Brasil.
        val dia = LocalDate.of(2026, 12, 31)
        assertEquals(dia, diaDoCalendario(milissegundosDoCalendario(dia)))
    }

    @Test fun enviaAsCoordenadasDoLocalEscolhido() {
        val comMapa = eventoValido.copy(latitude = -30.03, longitude = -51.21)
        val dados = montarEventoRequest(comMapa, brasilia)
        assertEquals(-30.03, dados.latitude!!, 0.0)
        assertEquals(-51.21, dados.longitude!!, 0.0)
        assertNull(montarEventoRequest(eventoValido, brasilia).latitude)
    }

    @Test fun leDataNoFusoDoAparelhoEConverteParaUtc() {
        // 20h em Brasília (UTC-3) são 23h em UTC.
        assertEquals("2026-12-31T23:00:00Z", lerDataHora("31/12/2026 20:00", brasilia).toString())
        assertEquals("31/12/2026 20:00", formatarDataHora("2026-12-31T23:00:00Z", brasilia))
    }

    @Test fun recusaDatasIncompletasOuQueNaoExistem() {
        assertNull(lerDataHora("31/12/2026", brasilia))
        assertNull(lerDataHora("31/02/2026 20:00", brasilia))
        assertNull(lerDataHora("31/12/2026 25:00", brasilia))
        assertNull(lerDataHora("", brasilia))
    }

    @Test fun lePrecoNoJeitoBrasileiro() {
        assertEquals(50.0, lerPreco("50")!!, 0.001)
        assertEquals(50.5, lerPreco("50,5")!!, 0.001)
        assertEquals(1250.0, lerPreco("1.250,00")!!, 0.001)
        assertEquals(12.5, lerPreco("R$ 12,50")!!, 0.001)
        assertNull(lerPreco("cinquenta"))
    }

    @Test fun eventoValidoNaoTemProblema() {
        assertNull(problemaNoEvento(eventoValido, brasilia))
    }

    @Test fun eventoComProblemas() {
        assertEquals(
            "O nome precisa ter de 3 a 255 caracteres.",
            problemaNoEvento(eventoValido.copy(nome = "ab"), brasilia),
        )
        assertEquals(
            "Data de início inválida. Use dia/mês/ano hora:minuto.",
            problemaNoEvento(eventoValido.copy(inicio = "31/12"), brasilia),
        )
        assertEquals(
            "O fim do evento precisa ser depois do início.",
            problemaNoEvento(eventoValido.copy(fim = "31/12/2026 19:00"), brasilia),
        )
    }

    @Test fun montaOEventoParaAApi() {
        val request = montarEventoRequest(eventoValido.copy(nome = "  Festa  "), brasilia)
        assertEquals("Festa", request.nome)
        assertEquals("2026-12-31T23:00:00Z", request.dataInicio)
        assertEquals("2027-01-01T05:00:00Z", request.dataFim)
        // Endereço em branco não vai para a API.
        assertNull(request.enderecoCompleto)
    }

    @Test fun loteValidoNaoTemProblema() {
        assertNull(problemaNoLote(loteValido, brasilia))
        assertNull(problemaNoLote(loteValido.copy(preco = "0"), brasilia))
    }

    @Test fun loteComProblemas() {
        assertEquals(
            "Preço inválido. Use 0 para ingresso grátis.",
            problemaNoLote(loteValido.copy(preco = "-1"), brasilia),
        )
        assertEquals(
            "A quantidade precisa ser de pelo menos 1 ingresso.",
            problemaNoLote(loteValido.copy(quantidade = "0"), brasilia),
        )
        assertEquals(
            "O fim das vendas precisa ser depois do início.",
            problemaNoLote(loteValido.copy(fimVenda = "01/12/2026 00:00"), brasilia),
        )
    }

    @Test fun montaOLoteParaAApi() {
        val request = montarLoteRequest(loteValido, brasilia)
        assertEquals(50.0, request.preco, 0.001)
        assertEquals(100, request.quantidadeTotal)
        assertEquals("2026-12-01T03:00:00Z", request.dataInicioVenda)
    }

    @Test fun oQueSePodeFazerEmCadaStatus() {
        assertTrue(podePublicar(StatusEvento.RASCUNHO))
        assertFalse(podePublicar(StatusEvento.PUBLICADO))
        assertTrue(eventoAindaAberto(StatusEvento.PUBLICADO))
        assertFalse(eventoAindaAberto(StatusEvento.CANCELADO))
        assertFalse(eventoAindaAberto(StatusEvento.ENCERRADO))
    }
}

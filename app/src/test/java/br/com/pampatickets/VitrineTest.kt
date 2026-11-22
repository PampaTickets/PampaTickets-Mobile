package br.com.pampatickets

import br.com.pampatickets.R
import br.com.pampatickets.domain.texto
import br.com.pampatickets.domain.textoDoPrecoMinimo
import br.com.pampatickets.domain.formatarReaisSempre
import br.com.pampatickets.data.EventoResponse
import br.com.pampatickets.data.StatusEvento
import br.com.pampatickets.domain.PeriodoDoFiltro
import br.com.pampatickets.domain.ResumoDosEventos
import br.com.pampatickets.domain.eventosDoPeriodo
import br.com.pampatickets.domain.eventosEmDestaque
import br.com.pampatickets.domain.iniciais
import br.com.pampatickets.domain.primeiroNome
import br.com.pampatickets.domain.resumirEventos
import br.com.pampatickets.domain.saudacao
import java.time.Instant
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

/** Regras das telas de início (tarefa I6). */
class VitrineTest {
    private val brasilia = ZoneId.of("America/Sao_Paulo")

    // "Agora" fixo: domingo, 22/11/2026, 12h em Brasília.
    private val agora = Instant.parse("2026-11-22T15:00:00Z")

    private fun evento(id: String, inicio: String, fim: String = inicio, status: StatusEvento = StatusEvento.PUBLICADO) =
        EventoResponse(
            id = id,
            organizadorId = "o1",
            nome = "Evento $id",
            dataInicio = inicio,
            dataFim = fim,
            local = "Passo Fundo",
            status = status,
            criadoEm = "2026-11-01T10:00:00Z",
        )

    private val hojeANoite = evento("hoje", "2026-11-22T23:00:00Z")
    private val daquiTresDias = evento("tres-dias", "2026-11-25T23:00:00Z")
    private val dezembro = evento("dezembro", "2026-12-20T23:00:00Z")
    private val jaPassou = evento("passou", "2026-11-10T23:00:00Z", fim = "2026-11-11T03:00:00Z")
    private val todos = listOf(dezembro, jaPassou, daquiTresDias, hojeANoite)

    @Test fun filtraPorPeriodo() {
        fun ids(periodo: PeriodoDoFiltro) = eventosDoPeriodo(todos, periodo, agora, brasilia).map { it.id }.toSet()

        assertEquals(setOf("hoje"), ids(PeriodoDoFiltro.Hoje))
        assertEquals(setOf("hoje", "tres-dias"), ids(PeriodoDoFiltro.EstaSemana))
        assertEquals(setOf("hoje", "tres-dias", "passou"), ids(PeriodoDoFiltro.EsteMes))
        assertEquals(4, ids(PeriodoDoFiltro.Todos).size)
    }

    @Test fun destaquesSaoOsProximosEmOrdemDeData() {
        assertEquals(
            listOf("hoje", "tres-dias", "dezembro"),
            eventosEmDestaque(todos, agora).map { it.id },
        )
    }

    @Test fun textosComONomeDaPessoa() {
        assertEquals("Igor", primeiroNome("IGOR ZANETTE"))
        assertEquals("IZ", iniciais("Igor Zanette"))
        assertEquals("M", iniciais("Marco"))
        assertEquals(texto(R.string.saudacao_com_nome, "Igor"), saudacao("IGOR ZANETTE"))
        assertEquals(texto(R.string.saudacao_sem_nome), saudacao(null))
    }

    @Test fun resumoDosEventosDoOrganizador() {
        val eventos = listOf(
            evento("a", "2026-12-01T20:00:00Z"),
            evento("b", "2026-12-01T20:00:00Z", status = StatusEvento.RASCUNHO),
            evento("c", "2026-12-01T20:00:00Z", status = StatusEvento.CANCELADO),
            evento("d", "2026-12-01T20:00:00Z", status = StatusEvento.ENCERRADO),
        )
        assertEquals(ResumoDosEventos(publicados = 1, rascunhos = 1, encerrados = 2), resumirEventos(eventos))
    }
}

class VitrineFormatacaoTest {
    private val brasilia = ZoneId.of("America/Sao_Paulo")

    @Test fun diaEHoraNoFusoDoAparelho() {
        // 23h UTC de 21/11/2026 são 20h de sábado em Brasília.
        assertEquals("Sáb, 21 nov · 20:00", br.com.pampatickets.domain.formatarDiaEHora("2026-11-21T23:00:00Z", brasilia))
    }

    @Test fun textoDoPreco() {
        assertEquals(texto(R.string.comum_gratis), textoDoPrecoMinimo(0.0))
        assertEquals(null, textoDoPrecoMinimo(null))
        assertEquals(texto(R.string.preco_a_partir_de, formatarReaisSempre(50.0)), textoDoPrecoMinimo(50.0))
    }
}

class PresencaTest {
    @Test fun presencaPelosTotais() {
        assertEquals("33%", br.com.pampatickets.domain.textoDaPresenca(totalIngressos = 3, totalCheckins = 1))
        assertEquals("100%", br.com.pampatickets.domain.textoDaPresenca(totalIngressos = 2, totalCheckins = 2))
        assertEquals("0%", br.com.pampatickets.domain.textoDaPresenca(totalIngressos = 0, totalCheckins = 0))
    }
}

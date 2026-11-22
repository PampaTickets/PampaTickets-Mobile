package br.com.pampatickets

import br.com.pampatickets.data.EventoResponse
import br.com.pampatickets.data.IngressoOrganizadorResponse
import br.com.pampatickets.data.StatusEvento
import br.com.pampatickets.data.StatusIngresso
import br.com.pampatickets.domain.OrdemDaBusca
import br.com.pampatickets.domain.buscarEventos
import br.com.pampatickets.domain.cidadeDoLocal
import br.com.pampatickets.domain.cidadesDosEventos
import br.com.pampatickets.domain.emailValido
import br.com.pampatickets.domain.filtrarParticipantes
import br.com.pampatickets.domain.fracaoVendida
import br.com.pampatickets.domain.problemaNaCortesia
import br.com.pampatickets.domain.resumirParticipantes
import br.com.pampatickets.domain.textoDaQuantidadeDeEventos
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Participantes, cortesias, lotes e busca (tarefa I9). */
class ParticipantesEBuscaTest {
    private fun ingresso(nome: String, status: StatusIngresso) = IngressoOrganizadorResponse(
        id = nome,
        qrCodeHash = "hash-$nome",
        status = status,
        emitidoEm = "2026-11-01T10:00:00Z",
        loteNome = "1º lote",
        participanteNome = nome,
        participanteEmail = "${nome.lowercase()}@teste.com",
    )

    private val ingressos = listOf(
        ingresso("Marco", StatusIngresso.UTILIZADO),
        ingresso("Ana", StatusIngresso.ATIVO),
        ingresso("Bruno", StatusIngresso.CANCELADO),
    )

    @Test fun resumoNaoContaIngressoCancelado() {
        val resumo = resumirParticipantes(ingressos)
        assertEquals(2, resumo.ingressos)
        assertEquals(1, resumo.entraram)
        assertEquals(1, resumo.faltamEntrar)
    }

    @Test fun buscaPorNomeOuEmailEOrdenaPorNome() {
        assertEquals(listOf("Ana", "Bruno", "Marco"), filtrarParticipantes(ingressos, "").map { it.participanteNome })
        assertEquals(listOf("Marco"), filtrarParticipantes(ingressos, "MARCO@").map { it.participanteNome })
    }

    @Test fun cortesiaPrecisaDeLoteEEmailValido() {
        assertNull(problemaNaCortesia("convidado@teste.com", "lote-1"))
        assertNotNull(problemaNaCortesia("convidado@teste.com", null))
        assertNotNull(problemaNaCortesia("convidado", "lote-1"))
        assertTrue(emailValido(" nome@exemplo.com "))
        assertFalse(emailValido("nome@exemplo"))
    }

    @Test fun fracaoVendidaFicaEntreZeroEUm() {
        assertEquals(0.25f, fracaoVendida(25, 100), 0.0001f)
        assertEquals(1f, fracaoVendida(120, 100), 0.0001f)
        assertEquals(0f, fracaoVendida(0, 0), 0.0001f)
    }

    private fun evento(id: String, nome: String, local: String, inicio: String) = EventoResponse(
        id = id,
        organizadorId = "o1",
        nome = nome,
        dataInicio = inicio,
        dataFim = inicio,
        local = local,
        status = StatusEvento.PUBLICADO,
        criadoEm = "2026-11-01T10:00:00Z",
    )

    private val eventos = listOf(
        evento("1", "Rodeio Crioulo", "Parque da Roça, Passo Fundo", "2026-12-10T22:00:00Z"),
        evento("2", "Corrida do Pampa", "Parque Farroupilha, Porto Alegre", "2026-12-01T10:00:00Z"),
        evento("3", "Festival de Inverno", "Gramado", "2026-12-20T20:00:00Z"),
    )

    @Test fun cidadeEOUltimoTrechoDoLocal() {
        assertEquals("Porto Alegre", cidadeDoLocal("Parque Farroupilha, Porto Alegre"))
        assertEquals("Gramado", cidadeDoLocal("Gramado"))
        assertEquals(listOf("Gramado", "Passo Fundo", "Porto Alegre"), cidadesDosEventos(eventos))
    }

    @Test fun buscaFiltraPorCidadeETextoEOrdena() {
        assertEquals(listOf("2", "1", "3"), buscarEventos(eventos, "", null, OrdemDaBusca.Data).map { it.id })
        assertEquals(listOf("2", "3", "1"), buscarEventos(eventos, "", null, OrdemDaBusca.Nome).map { it.id })
        assertEquals(listOf("2"), buscarEventos(eventos, "", "Porto Alegre", OrdemDaBusca.Data).map { it.id })
        assertEquals(listOf("1"), buscarEventos(eventos, "rodeio", null, OrdemDaBusca.Data).map { it.id })
    }

    @Test fun textoDaQuantidadeDoCarrossel() {
        assertEquals("1 evento", textoDaQuantidadeDeEventos(1))
        assertEquals("10 eventos", textoDaQuantidadeDeEventos(10))
    }
}

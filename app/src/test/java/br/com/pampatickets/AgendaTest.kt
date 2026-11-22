package br.com.pampatickets

import br.com.pampatickets.R
import br.com.pampatickets.domain.texto
import br.com.pampatickets.data.IngressoResponse
import br.com.pampatickets.data.StatusIngresso
import br.com.pampatickets.domain.chaveNaAgenda
import br.com.pampatickets.domain.compromissoDoIngresso
import br.com.pampatickets.domain.compromissoParaPerguntar
import br.com.pampatickets.domain.compromissosQueFaltam
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Regras de colocar os eventos dos ingressos na agenda do celular (tarefa I11). */
class AgendaTest {
    private val agora = Instant.parse("2026-11-22T15:00:00Z")

    private fun ingresso(
        id: String,
        evento: String,
        inicio: String,
        status: StatusIngresso = StatusIngresso.ATIVO,
        emitidoEm: String = "2026-11-01T10:00:00Z",
    ) =
        IngressoResponse(
            id = id,
            qrCodeHash = "hash-$id",
            status = status,
            emitidoEm = emitidoEm,
            eventoNome = evento,
            eventoDataInicio = inicio,
            eventoLocal = "UPF Parque, Passo Fundo",
            loteNome = "1º lote",
        )

    @Test fun compromissoDuraTresHorasETemOLocal() {
        val compromisso = compromissoDoIngresso(ingresso("1", "UPF Park", "2026-11-23T23:00:00Z"))
        assertEquals(Instant.parse("2026-11-23T23:00:00Z"), compromisso.inicio)
        assertEquals(Instant.parse("2026-11-24T02:00:00Z"), compromisso.fim)
        assertEquals("UPF Parque, Passo Fundo", compromisso.local)
        assertEquals(texto(R.string.agenda_descricao_do_compromisso, "1º lote"), compromisso.descricao)
    }

    @Test fun variosIngressosDoMesmoEventoViramUmCompromisso() {
        val ingressos = listOf(
            ingresso("1", "UPF Park", "2026-11-23T23:00:00Z"),
            ingresso("2", "UPF Park", "2026-11-23T23:00:00Z"),
        )
        assertEquals(1, compromissosQueFaltam(ingressos, emptySet(), agora).size)
    }

    @Test fun naoRepeteONaoValidoNemOQueJaPassou() {
        val jaNaAgenda = ingresso("1", "Já na agenda", "2026-12-01T20:00:00Z")
        val ingressos = listOf(
            jaNaAgenda,
            ingresso("2", "Usado", "2026-12-02T20:00:00Z", StatusIngresso.UTILIZADO),
            ingresso("3", "Passou", "2026-11-01T20:00:00Z"),
            ingresso("4", "Novo", "2026-12-03T20:00:00Z"),
        )
        val faltam = compromissosQueFaltam(ingressos, setOf(chaveNaAgenda(jaNaAgenda)), agora)
        assertEquals(listOf("Novo"), faltam.map { it.titulo })
    }

    @Test fun perguntaSoSobreIngressoQueAcabouDeChegar() {
        val antigo = ingresso("1", "Comprado mês passado", "2026-12-01T20:00:00Z")
        val novo = ingresso("2", "Comprado agora", "2026-12-05T20:00:00Z", emitidoEm = "2026-11-22T14:50:00Z")
        assertEquals("Comprado agora", compromissoParaPerguntar(listOf(antigo, novo), emptySet(), emptySet(), agora)?.titulo)
    }

    @Test fun naoPerguntaDeNovoDepoisDeRespondido() {
        val novo = ingresso("2", "Comprado agora", "2026-12-05T20:00:00Z", emitidoEm = "2026-11-22T14:50:00Z")
        val chave = chaveNaAgenda(novo)
        assertNull(compromissoParaPerguntar(listOf(novo), emptySet(), setOf(chave), agora))
        assertNull(compromissoParaPerguntar(listOf(novo), setOf(chave), emptySet(), agora))
    }
}

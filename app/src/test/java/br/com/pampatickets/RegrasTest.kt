package br.com.pampatickets

import org.junit.Assert.assertNull
import br.com.pampatickets.data.CadastroRequest
import br.com.pampatickets.data.PampaJson
import br.com.pampatickets.data.PerfilUsuario
import br.com.pampatickets.domain.EstadoLote
import br.com.pampatickets.domain.ResultadoCheckin
import br.com.pampatickets.domain.apiDetail
import br.com.pampatickets.domain.capaDoEvento
import br.com.pampatickets.domain.estadoLote
import br.com.pampatickets.domain.formatarDataCurta
import br.com.pampatickets.domain.formatarDataLonga
import br.com.pampatickets.domain.formatarReaisSempre
import br.com.pampatickets.domain.mascararCelular
import br.com.pampatickets.domain.mascararCpfCnpj
import br.com.pampatickets.domain.posicaoCrua
import br.com.pampatickets.domain.posicaoNaMascara
import br.com.pampatickets.domain.resultadoCheckin
import java.time.Instant
import java.time.ZoneId
import kotlinx.serialization.encodeToString
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RegrasTest {
    private val inicio = Instant.parse("2026-12-01T00:00:00Z")
    private val fim = Instant.parse("2026-12-20T00:00:00Z")

    @Test
    fun loteAindaNaoAbriu() {
        val estado = estadoLote(true, inicio, fim, 10, 100, Instant.parse("2026-11-01T00:00:00Z"))
        assertEquals(EstadoLote.AindaNaoAbriu, estado)
    }

    @Test
    fun loteEsgotadoEUltimasUnidades() {
        val agora = Instant.parse("2026-12-10T00:00:00Z")
        assertEquals(EstadoLote.Esgotado, estadoLote(true, inicio, fim, 0, 100, agora))
        assertEquals(EstadoLote.UltimasUnidades, estadoLote(true, inicio, fim, 5, 100, agora))
        assertEquals(EstadoLote.AVenda, estadoLote(true, inicio, fim, 40, 100, agora))
        assertEquals(EstadoLote.Encerrado, estadoLote(false, inicio, fim, 40, 100, agora))
    }

    @Test
    fun dinheiroEData() {
        assertTrue(formatarReaisSempre(120.0).contains("120"))
        val zona = ZoneId.of("America/Sao_Paulo")
        assertEquals("15 dez", formatarDataCurta("2026-12-15T15:00:00Z", zona))
        assertEquals("15 de dezembro de 2026", formatarDataLonga("2026-12-15T15:00:00Z", zona))
    }

    @Test
    fun capaEstavel() {
        assertEquals(capaDoEvento("abc"), capaDoEvento("abc"))
    }

    @Test
    fun checkinPelasMensagens() {
        assertEquals(ResultadoCheckin.NaoEncontrado, resultadoCheckin(404, "Ingresso não encontrado."))
        assertEquals(ResultadoCheckin.JaUtilizado, resultadoCheckin(409, "Ingresso já utilizado."))
        assertEquals(ResultadoCheckin.IngressoCancelado, resultadoCheckin(409, "Ingresso cancelado."))
        assertEquals(ResultadoCheckin.EventoCancelado, resultadoCheckin(409, "Evento cancelado — check-in indisponível."))
    }

    @Test
    fun detalheDeErro() {
        assertEquals("Ingresso já utilizado.", apiDetail("""{"detail":"Ingresso já utilizado."}"""))
        assertEquals("campo inválido", apiDetail("""{"detail":[{"msg":"campo inválido"}]}"""))
        // Sem mensagem do backend: o app usa a frase dele (erro_generico).
        assertNull(apiDetail(""))
    }

    @Test
    fun cadastroNaoEnviaTermos() {
        val json = PampaJson.encodeToString(
            CadastroRequest("Maria", "maria@exemplo.com", "111.444.777-35", "54999990000", "SenhaForte123", PerfilUsuario.PARTICIPANTE),
        )
        assertFalse(json.contains("termos"))
        assertTrue(json.contains("cpf_cnpj"))
    }

    @Test
    fun mascaraCpf() {
        assertEquals("111.444.777-35", mascararCpfCnpj("11144477735"))
    }

    @Test
    fun cursorAvancaAposSeparadorNoCpf() {
        val mascarado = mascararCpfCnpj("1114")
        assertEquals("111.4", mascarado)
        assertEquals(5, posicaoNaMascara(mascarado, 4))
        assertEquals(3, posicaoNaMascara(mascarado, 3))
        assertEquals(0, posicaoNaMascara(mascarado, 0))
        assertEquals(3, posicaoCrua(mascarado, 4))
        assertEquals(4, posicaoCrua(mascarado, 5))
    }

    @Test
    fun cursorNoFimDoCelularCompleto() {
        val mascarado = mascararCelular("54999990000")
        assertEquals("(54) 99999-0000", mascarado)
        assertEquals(mascarado.length, posicaoNaMascara(mascarado, 11))
        assertEquals(11, posicaoCrua(mascarado, mascarado.length))
        assertEquals(2, posicaoCrua(mascarado, 4))
        assertEquals(3, posicaoNaMascara(mascarado, 2))
    }

    @Test
    fun mapeamentoDeCursorEhConsistenteParaTodasAsPosicoes() {
        listOf(
            mascararCpfCnpj("11144477735"),
            mascararCpfCnpj("11222333000181"),
            mascararCelular("5499990000"),
            mascararCelular("54999990000"),
        ).forEach { mascarado ->
            val total = mascarado.count { it.isDigit() }
            for (i in 0..total) {
                assertEquals(i, posicaoCrua(mascarado, posicaoNaMascara(mascarado, i)))
                assertTrue(posicaoNaMascara(mascarado, i) in 0..mascarado.length)
            }
            for (t in 0..mascarado.length) {
                assertTrue(posicaoCrua(mascarado, t) in 0..total)
            }
        }
    }
}

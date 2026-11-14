package br.com.pampatickets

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
import br.com.pampatickets.domain.formatarReais
import br.com.pampatickets.domain.mascararCpfCnpj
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
        assertEquals("Grátis", formatarReais(0.0))
        assertTrue(formatarReais(120.0).contains("120"))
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
}

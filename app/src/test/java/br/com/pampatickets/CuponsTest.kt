package br.com.pampatickets

import br.com.pampatickets.data.CupomResponse
import br.com.pampatickets.data.TipoDesconto
import br.com.pampatickets.domain.CamposDoCupom
import br.com.pampatickets.domain.camposDoCupom
import br.com.pampatickets.domain.montarCupomCreate
import br.com.pampatickets.domain.normalizarCodigoDoCupom
import br.com.pampatickets.domain.problemaNoCupom
import br.com.pampatickets.domain.seloDoCupom
import br.com.pampatickets.domain.textoDoDesconto
import br.com.pampatickets.domain.textoDosUsos
import java.time.Instant
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/** Regras dos cupons de desconto do organizador (tarefa I9). */
class CuponsTest {
    private val brasilia = ZoneId.of("America/Sao_Paulo")
    private val agora = Instant.parse("2026-11-22T15:00:00Z")

    private val valido = CamposDoCupom(codigo = "PAMPA10", valor = "10", validoAte = "31/12/2026 23:59")

    private fun cupom(ativo: Boolean = true, validoAte: String = "2026-12-31T23:59:00Z", usados: Int = 0, limite: Int? = null) =
        CupomResponse(
            id = "c1",
            eventoId = "e1",
            codigo = "PAMPA10",
            tipoDesconto = TipoDesconto.PERCENTUAL,
            valorDesconto = 10.0,
            quantidadeMaxima = limite,
            quantidadeUsada = usados,
            validoAte = validoAte,
            ativo = ativo,
            criadoEm = "2026-11-01T10:00:00Z",
        )

    @Test fun codigoFicaEmMaiusculasESemEspacos() {
        assertEquals("PROMO10", normalizarCodigoDoCupom(" promo 10 "))
    }

    @Test fun aceitaCupomValido() {
        assertNull(problemaNoCupom(valido, brasilia))
    }

    @Test fun recusaPorcentagemAcimaDeCemEDescontoZero() {
        assertNotNull(problemaNoCupom(valido.copy(valor = "150"), brasilia))
        assertNull(problemaNoCupom(valido.copy(valor = "150", tipo = TipoDesconto.VALOR_FIXO), brasilia))
        assertNotNull(problemaNoCupom(valido.copy(valor = "0"), brasilia))
    }

    @Test fun recusaCodigoCurtoESemValidade() {
        assertNotNull(problemaNoCupom(valido.copy(codigo = "AB"), brasilia))
        assertNotNull(problemaNoCupom(valido.copy(validoAte = ""), brasilia))
    }

    @Test fun limiteVazioQuerDizerSemLimite() {
        assertNull(montarCupomCreate(valido, brasilia).quantidadeMaxima)
        assertEquals(50, montarCupomCreate(valido.copy(limiteDeUsos = "50"), brasilia).quantidadeMaxima)
        assertNotNull(problemaNoCupom(valido.copy(limiteDeUsos = "0"), brasilia))
    }

    @Test fun validadeVaiEmUtc() {
        // 23:59 em Brasília (UTC-3) são 02:59 do dia seguinte em UTC.
        assertEquals("2027-01-01T02:59:00Z", montarCupomCreate(valido, brasilia).validoAte)
    }

    @Test fun textosDaLista() {
        assertEquals("10%", textoDoDesconto(TipoDesconto.PERCENTUAL, 10.0))
        assertEquals("7,50%", textoDoDesconto(TipoDesconto.PERCENTUAL, 7.5))
        assertEquals("3 de 100 usos", textoDosUsos(3, 100))
        assertEquals("1 uso", textoDosUsos(1, null))
    }

    @Test fun seloMostraASituacaoDoCupom() {
        assertEquals("Ativo", seloDoCupom(cupom(), agora).texto)
        assertEquals("Desligado", seloDoCupom(cupom(ativo = false), agora).texto)
        assertEquals("Vencido", seloDoCupom(cupom(validoAte = "2026-11-01T00:00:00Z"), agora).texto)
        assertEquals("Esgotado", seloDoCupom(cupom(usados = 5, limite = 5), agora).texto)
    }

    @Test fun edicaoAbreComOsDadosDoCupom() {
        val campos = camposDoCupom(cupom(limite = 20), brasilia)
        assertEquals("10", campos.valor)
        assertEquals("20", campos.limiteDeUsos)
        assertEquals("31/12/2026 20:59", campos.validoAte)
    }
}

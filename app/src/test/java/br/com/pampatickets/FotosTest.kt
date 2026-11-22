package br.com.pampatickets

import br.com.pampatickets.R
import br.com.pampatickets.domain.texto
import br.com.pampatickets.data.FotoResponse
import br.com.pampatickets.data.PampaJson
import br.com.pampatickets.domain.problemaNaFoto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class FotosTest {
    private val umMegabyte = 1024L * 1024L

    @Test fun aceitaOsTiposQueOBackendAceita() {
        listOf("image/jpeg", "image/png", "image/webp").forEach { tipo ->
            assertNull(tipo, problemaNaFoto(tipo, umMegabyte))
        }
    }

    @Test fun recusaOutrosTipos() {
        listOf("image/gif", "image/heic", "video/mp4", null).forEach { tipo ->
            assertNotNull(tipo.toString(), problemaNaFoto(tipo, umMegabyte))
        }
    }

    @Test fun limiteDeTamanhoEhDezMegabytes() {
        assertNull(problemaNaFoto("image/jpeg", 10 * umMegabyte))
        assertEquals(
            texto(R.string.erro_foto_tamanho, 10),
            problemaNaFoto("image/jpeg", 10 * umMegabyte + 1),
        )
    }

    @Test fun leAFotoNoFormatoDaApi() {
        val json = """
            {"id":"f1","evento_id":"e1","url_thumbnail":"https://x/mini",
             "url_original":"https://x/original","publicado_em":"2026-11-20T10:00:00Z"}
        """
        val foto = PampaJson.decodeFromString(FotoResponse.serializer(), json)
        assertEquals("e1", foto.eventoId)
        assertEquals("https://x/mini", foto.urlMiniatura)
        assertEquals("https://x/original", foto.urlOriginal)
    }
}

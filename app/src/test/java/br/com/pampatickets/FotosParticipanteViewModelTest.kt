package br.com.pampatickets

import br.com.pampatickets.R
import br.com.pampatickets.data.ApiException
import br.com.pampatickets.data.FotoResponse
import br.com.pampatickets.domain.texto
import br.com.pampatickets.ui.fotos.FotosParticipanteViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Testes da galeria do participante (tarefa M3): o carregamento termina
 * com lista vazia, com fotos e com erro de rede.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class FotosParticipanteViewModelTest {
    @Before fun prepararThreadPrincipal() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After fun restaurarThreadPrincipal() {
        Dispatchers.resetMain()
    }

    @Test fun listaVaziaTerminaOCarregamento() {
        val estado = FotosParticipanteViewModel("e1") { emptyList() }.state.value

        assertFalse(estado.carregando)
        assertNull(estado.erro)
        assertTrue(estado.fotos.isEmpty())
    }

    @Test fun fotosCarregadasAparecemNaGrade() {
        val estado = FotosParticipanteViewModel("e1") { listOf(fotoDeExemplo()) }.state.value

        assertFalse(estado.carregando)
        assertEquals(listOf("https://x/mini"), estado.fotos.map { it.urlMiniatura })
    }

    @Test fun erroDeRedeTerminaOCarregamentoComMensagem() {
        val estado = FotosParticipanteViewModel("e1") {
            throw ApiException(0, texto(R.string.erro_sem_conexao))
        }.state.value

        assertFalse(estado.carregando)
        assertEquals(texto(R.string.erro_sem_conexao), estado.erro)
        assertTrue(estado.fotos.isEmpty())
    }

    private fun fotoDeExemplo() = FotoResponse(
        id = "f1",
        eventoId = "e1",
        urlMiniatura = "https://x/mini",
        urlOriginal = "https://x/original",
        publicadoEm = "2026-11-20T10:00:00Z",
    )
}

package br.com.pampatickets

import br.com.pampatickets.R
import br.com.pampatickets.domain.texto
import br.com.pampatickets.data.ApiException
import br.com.pampatickets.data.CatalogRepository
import br.com.pampatickets.data.EventoResponse
import br.com.pampatickets.data.StatusEvento
import br.com.pampatickets.ui.participante.CatalogoViewModel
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
 * Testes da tela Início (tarefa I1): o carregamento precisa terminar
 * mesmo quando a lista de eventos volta vazia.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class CatalogoViewModelTest {
    // O ViewModel roda na thread principal do Android, que não existe no teste.
    // Trocamos por um despachante de teste que executa tudo na hora.
    @Before fun prepararThreadPrincipal() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After fun restaurarThreadPrincipal() {
        Dispatchers.resetMain()
    }

    @Test fun listaVaziaTerminaOCarregamento() {
        val apiSemEventos = object : PampaApiFalsa() {
            override suspend fun listarEventos(limit: Int, offset: Int) = emptyList<EventoResponse>()
        }

        val estado = CatalogoViewModel(CatalogRepository(apiSemEventos)).state.value

        // Sem carregando e sem erro, a tela mostra "Nenhum evento por aqui."
        assertFalse(estado.loading)
        assertNull(estado.error)
        assertTrue(estado.items.isEmpty())
    }

    @Test fun erroDeRedeTerminaOCarregamentoComMensagem() {
        val apiSemInternet = object : PampaApiFalsa() {
            override suspend fun listarEventos(limit: Int, offset: Int): List<EventoResponse> =
                throw ApiException(0, texto(R.string.erro_sem_conexao))
        }

        val estado = CatalogoViewModel(CatalogRepository(apiSemInternet)).state.value

        // Com erro e lista vazia, a tela mostra a mensagem e o botão "Tentar de novo".
        assertFalse(estado.loading)
        assertEquals(texto(R.string.erro_sem_conexao), estado.error)
        assertTrue(estado.offline)
    }

    @Test fun listaComEventosMostraOsEventos() {
        val apiComUmEvento = object : PampaApiFalsa() {
            override suspend fun listarEventos(limit: Int, offset: Int) = listOf(eventoDeExemplo())
        }

        val estado = CatalogoViewModel(CatalogRepository(apiComUmEvento)).state.value

        assertFalse(estado.loading)
        assertEquals(listOf("Festa de teste"), estado.items.map { it.nome })
    }

    private fun eventoDeExemplo() = EventoResponse(
        id = "e1",
        organizadorId = "o1",
        nome = "Festa de teste",
        dataInicio = "2026-12-01T20:00:00Z",
        dataFim = "2026-12-02T02:00:00Z",
        local = "Bagé",
        status = StatusEvento.PUBLICADO,
        criadoEm = "2026-11-01T10:00:00Z",
    )
}

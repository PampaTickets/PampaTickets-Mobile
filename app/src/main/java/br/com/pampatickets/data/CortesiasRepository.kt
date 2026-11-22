package br.com.pampatickets.data

/**
 * Cortesias de um evento (tarefa I9): ingressos grátis que o organizador dá
 * para alguém (patrocinador, imprensa, convidado). O beneficiado precisa ter
 * conta no PampaTickets com esse e-mail; o ingresso aparece na carteira dele
 * e chega por e-mail. Quem confere isso é o backend.
 */
class CortesiasRepository(private val api: PampaApi) {
    suspend fun listar(eventoId: String): List<CortesiaResponse> = ioApi { api.cortesiasDoEvento(eventoId) }

    suspend fun emitir(eventoId: String, dados: CortesiaCreate): CortesiaResponse =
        ioApi { api.emitirCortesia(eventoId, dados) }

    /** Cancela a cortesia e o ingresso que ela gerou. */
    suspend fun cancelar(cortesiaId: String) {
        ioApi { api.cancelarCortesia(cortesiaId) }
    }
}

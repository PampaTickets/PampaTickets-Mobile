package br.com.pampatickets.data

/**
 * Gestão dos eventos do organizador pelo app (tarefa I5): criar, editar,
 * publicar e cancelar um evento, e criar ou excluir os lotes de ingressos dele.
 *
 * As telas usam este repositório e não falam direto com a API. Quem decide o
 * que é permitido (por exemplo, publicar sem lote) é o backend: se ele recusar,
 * a mensagem dele chega à tela pelo [ApiException].
 */
class GestaoEventosRepository(private val api: PampaApi) {
    /** Evento do organizador, inclusive em rascunho. */
    suspend fun evento(eventoId: String): EventoResponse = ioApi { api.meuEvento(eventoId) }

    /** Novo evento. Ele nasce em rascunho e só aparece no app depois de publicado. */
    suspend fun criar(dados: EventoFormularioRequest): EventoResponse = ioApi { api.criarEvento(dados) }

    suspend fun editar(eventoId: String, dados: EventoFormularioRequest): EventoResponse =
        ioApi { api.editarEvento(eventoId, dados) }

    /** Deixa o evento visível para os participantes comprarem. */
    suspend fun publicar(eventoId: String): EventoResponse = ioApi { api.publicarEvento(eventoId) }

    /** O backend não apaga eventos: cancelar é o jeito de tirar um evento do ar. */
    suspend fun cancelar(eventoId: String): EventoResponse = ioApi { api.cancelarEvento(eventoId) }

    /** Todos os lotes do evento, inclusive os desativados. */
    suspend fun lotes(eventoId: String): List<LoteResponse> = ioApi { api.lotesDoOrganizador(eventoId) }

    suspend fun criarLote(eventoId: String, dados: LoteCreate): LoteResponse =
        ioApi { api.criarLote(eventoId, dados) }

    suspend fun excluirLote(loteId: String) {
        ioApi { api.excluirLote(loteId) }
    }

    // ---------- Tarefa I9: o que o site já fazia ----------

    /** Fecha um evento publicado que já aconteceu. Ele continua visível, mas para de vender. */
    suspend fun encerrar(eventoId: String): EventoResponse = ioApi { api.encerrarEvento(eventoId) }

    /** O backend não deixa a quantidade ficar menor que o que já foi vendido. */
    suspend fun editarLote(loteId: String, dados: LoteCreate): LoteResponse =
        ioApi { api.editarLote(loteId, dados) }

    /** Lote desativado some da compra, mas os ingressos já vendidos continuam valendo. */
    suspend fun ativarLote(loteId: String): LoteResponse = ioApi { api.ativarLote(loteId) }

    suspend fun desativarLote(loteId: String): LoteResponse = ioApi { api.desativarLote(loteId) }

    /** Quem tem ingresso do evento (compra ou cortesia), com o status de cada ingresso. */
    suspend fun participantes(eventoId: String): List<IngressoOrganizadorResponse> =
        ioApi { api.participantesDoEvento(eventoId) }
}

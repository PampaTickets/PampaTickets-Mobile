package br.com.pampatickets.data

/**
 * Cupons de desconto de um evento (tarefa I9), como na tela Cupons do site.
 * O participante digita o código no checkout; aqui o organizador cria,
 * edita, liga/desliga e exclui os cupons. Só o dono do evento tem acesso.
 */
class CuponsRepository(private val api: PampaApi) {
    suspend fun listar(eventoId: String): List<CupomResponse> = ioApi { api.cuponsDoEvento(eventoId) }

    suspend fun criar(eventoId: String, dados: CupomCreate): CupomResponse = ioApi { api.criarCupom(eventoId, dados) }

    suspend fun editar(cupomId: String, dados: CupomUpdate): CupomResponse = ioApi { api.editarCupom(cupomId, dados) }

    /** Liga ou desliga o cupom sem mexer no resto: só o campo `ativo` vai para o backend. */
    suspend fun trocarAtivo(cupom: CupomResponse): CupomResponse =
        ioApi { api.editarCupom(cupom.id, CupomUpdate(ativo = !cupom.ativo)) }

    suspend fun excluir(cupomId: String) {
        ioApi { api.excluirCupom(cupomId) }
    }
}

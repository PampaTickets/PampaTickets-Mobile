package br.com.pampatickets

import br.com.pampatickets.data.CadastroRequest
import br.com.pampatickets.data.CortesiaCreate
import br.com.pampatickets.data.CortesiaResponse
import br.com.pampatickets.data.CupomCreate
import br.com.pampatickets.data.CupomResponse
import br.com.pampatickets.data.CupomUpdate
import br.com.pampatickets.data.IngressoOrganizadorResponse
import br.com.pampatickets.data.CheckinRequest
import br.com.pampatickets.data.CheckinResponse
import br.com.pampatickets.data.CodigoValidadoResponse
import br.com.pampatickets.data.ConfirmarEmailRequest
import br.com.pampatickets.data.CupomValidarRequest
import br.com.pampatickets.data.CupomValidarResponse
import br.com.pampatickets.data.EventoFormularioRequest
import br.com.pampatickets.data.EventoResponse
import br.com.pampatickets.data.LoteCreate
import br.com.pampatickets.data.FotoResponse
import br.com.pampatickets.data.IngressoResponse
import br.com.pampatickets.data.LoginRequest
import br.com.pampatickets.data.LoteResponse
import br.com.pampatickets.data.MensagemResponse
import br.com.pampatickets.data.PagamentoStatusResponse
import br.com.pampatickets.data.PampaApi
import br.com.pampatickets.data.PedidoCreate
import br.com.pampatickets.data.PedidoCriadoResponse
import br.com.pampatickets.data.PedidoResponse
import br.com.pampatickets.data.RecuperacaoSenhaRequest
import br.com.pampatickets.data.RecuperacaoSenhaResponse
import br.com.pampatickets.data.RedefinirSenhaRequest
import br.com.pampatickets.data.ReembolsoCreate
import br.com.pampatickets.data.ReembolsoResponse
import br.com.pampatickets.data.ReenviarConfirmacaoRequest
import br.com.pampatickets.data.RelatorioResumoResponse
import br.com.pampatickets.data.TokenResponse
import br.com.pampatickets.data.UsuarioResponse
import br.com.pampatickets.data.ValidarCodigoRecuperacaoRequest
import kotlinx.serialization.json.JsonObject
import okhttp3.MultipartBody
import okhttp3.ResponseBody

/**
 * API de mentira para os testes: troca o servidor de verdade por respostas
 * escritas no próprio teste, sem precisar de internet.
 *
 * Cada teste herda desta classe e sobrescreve só a rota que vai usar.
 * Se o código chamar uma rota que o teste não preparou, o teste falha
 * com uma mensagem dizendo qual foi.
 */
open class PampaApiFalsa : PampaApi {
    private fun naoPreparada(rota: String): Nothing =
        throw AssertionError("O teste não preparou a rota $rota")

    override suspend fun login(body: LoginRequest): TokenResponse = naoPreparada("login")
    override suspend fun cadastro(body: CadastroRequest): UsuarioResponse = naoPreparada("cadastro")
    override suspend fun confirmarEmail(body: ConfirmarEmailRequest): MensagemResponse = naoPreparada("confirmarEmail")
    override suspend fun reenviarConfirmacao(body: ReenviarConfirmacaoRequest): MensagemResponse = naoPreparada("reenviarConfirmacao")
    override suspend fun solicitarRecuperacao(body: RecuperacaoSenhaRequest): RecuperacaoSenhaResponse = naoPreparada("solicitarRecuperacao")
    override suspend fun validarCodigoRecuperacao(body: ValidarCodigoRecuperacaoRequest): CodigoValidadoResponse = naoPreparada("validarCodigoRecuperacao")
    override suspend fun redefinirSenha(body: RedefinirSenhaRequest): JsonObject = naoPreparada("redefinirSenha")
    override suspend fun me(): UsuarioResponse = naoPreparada("me")
    override suspend fun listarEventos(limit: Int, offset: Int): List<EventoResponse> = naoPreparada("listarEventos")
    override suspend fun obterEvento(id: String): EventoResponse = naoPreparada("obterEvento")
    override suspend fun listarLotes(id: String): List<LoteResponse> = naoPreparada("listarLotes")
    override suspend fun validarCupom(id: String, body: CupomValidarRequest): CupomValidarResponse = naoPreparada("validarCupom")
    override suspend fun criarPedido(body: PedidoCreate): PedidoCriadoResponse = naoPreparada("criarPedido")
    override suspend fun obterPedido(id: String): PedidoResponse = naoPreparada("obterPedido")
    override suspend fun obterPagamento(id: String): PagamentoStatusResponse = naoPreparada("obterPagamento")
    override suspend fun reembolsar(id: String, body: ReembolsoCreate): ReembolsoResponse = naoPreparada("reembolsar")
    override suspend fun meusIngressos(): List<IngressoResponse> = naoPreparada("meusIngressos")
    override suspend fun obterIngresso(id: String): IngressoResponse = naoPreparada("obterIngresso")
    override suspend fun meusEventos(): List<EventoResponse> = naoPreparada("meusEventos")
    override suspend fun resumoRelatorio(id: String): RelatorioResumoResponse = naoPreparada("resumoRelatorio")
    override suspend fun relatorioPdf(id: String): ResponseBody = naoPreparada("relatorioPdf")
    override suspend fun checkin(body: CheckinRequest): CheckinResponse = naoPreparada("checkin")
    override suspend fun listarFotos(eventoId: String): List<FotoResponse> = naoPreparada("listarFotos")
    override suspend fun enviarFotos(eventoId: String, arquivos: List<MultipartBody.Part>): List<FotoResponse> = naoPreparada("enviarFotos")
    override suspend fun excluirFoto(fotoId: String) = naoPreparada("excluirFoto")
    override suspend fun criarEvento(body: EventoFormularioRequest): EventoResponse = naoPreparada("criarEvento")
    override suspend fun editarEvento(eventoId: String, body: EventoFormularioRequest): EventoResponse = naoPreparada("editarEvento")
    override suspend fun publicarEvento(eventoId: String): EventoResponse = naoPreparada("publicarEvento")
    override suspend fun cancelarEvento(eventoId: String): EventoResponse = naoPreparada("cancelarEvento")
    override suspend fun meuEvento(eventoId: String): EventoResponse = naoPreparada("meuEvento")
    override suspend fun lotesDoOrganizador(eventoId: String): List<LoteResponse> = naoPreparada("lotesDoOrganizador")
    override suspend fun criarLote(eventoId: String, body: LoteCreate): LoteResponse = naoPreparada("criarLote")
    override suspend fun excluirLote(loteId: String) = naoPreparada("excluirLote")
    override suspend fun encerrarEvento(eventoId: String): EventoResponse = naoPreparada("encerrarEvento")
    override suspend fun editarLote(loteId: String, body: LoteCreate): LoteResponse = naoPreparada("editarLote")
    override suspend fun ativarLote(loteId: String): LoteResponse = naoPreparada("ativarLote")
    override suspend fun desativarLote(loteId: String): LoteResponse = naoPreparada("desativarLote")
    override suspend fun cuponsDoEvento(eventoId: String): List<CupomResponse> = naoPreparada("cuponsDoEvento")
    override suspend fun criarCupom(eventoId: String, body: CupomCreate): CupomResponse = naoPreparada("criarCupom")
    override suspend fun editarCupom(cupomId: String, body: CupomUpdate): CupomResponse = naoPreparada("editarCupom")
    override suspend fun excluirCupom(cupomId: String) = naoPreparada("excluirCupom")
    override suspend fun cortesiasDoEvento(eventoId: String): List<CortesiaResponse> = naoPreparada("cortesiasDoEvento")
    override suspend fun emitirCortesia(eventoId: String, body: CortesiaCreate): CortesiaResponse = naoPreparada("emitirCortesia")
    override suspend fun cancelarCortesia(cortesiaId: String) = naoPreparada("cancelarCortesia")
    override suspend fun participantesDoEvento(eventoId: String): List<IngressoOrganizadorResponse> = naoPreparada("participantesDoEvento")
}

package br.com.pampatickets.data

import kotlinx.serialization.json.JsonObject
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Streaming

interface PampaApi {
    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): TokenResponse

    @POST("api/auth/cadastro")
    suspend fun cadastro(@Body body: CadastroRequest): UsuarioResponse

    @POST("api/auth/confirmar-email")
    suspend fun confirmarEmail(@Body body: ConfirmarEmailRequest): MensagemResponse

    @POST("api/auth/reenviar-confirmacao")
    suspend fun reenviarConfirmacao(@Body body: ReenviarConfirmacaoRequest): MensagemResponse

    @POST("api/auth/forgot-password")
    suspend fun solicitarRecuperacao(@Body body: RecuperacaoSenhaRequest): RecuperacaoSenhaResponse

    @POST("api/auth/validate-reset-code")
    suspend fun validarCodigoRecuperacao(@Body body: ValidarCodigoRecuperacaoRequest): CodigoValidadoResponse

    @POST("api/auth/reset-password")
    suspend fun redefinirSenha(@Body body: RedefinirSenhaRequest): JsonObject

    @GET("api/auth/me")
    suspend fun me(): UsuarioResponse

    @GET("api/eventos")
    suspend fun listarEventos(
        @Query("limit") limit: Int,
        @Query("offset") offset: Int,
    ): List<EventoResponse>

    @GET("api/eventos/{id}")
    suspend fun obterEvento(@Path("id") id: String): EventoResponse

    @GET("api/eventos/{id}/lotes")
    suspend fun listarLotes(@Path("id") id: String): List<LoteResponse>

    @POST("api/eventos/{id}/cupons/validar")
    suspend fun validarCupom(
        @Path("id") id: String,
        @Body body: CupomValidarRequest,
    ): CupomValidarResponse

    @POST("api/pedidos")
    suspend fun criarPedido(@Body body: PedidoCreate): PedidoCriadoResponse

    @GET("api/pedidos/{id}")
    suspend fun obterPedido(@Path("id") id: String): PedidoResponse

    @GET("api/pedidos/{id}/pagamento")
    suspend fun obterPagamento(@Path("id") id: String): PagamentoStatusResponse

    @POST("api/pedidos/{id}/reembolso")
    suspend fun reembolsar(
        @Path("id") id: String,
        @Body body: ReembolsoCreate,
    ): ReembolsoResponse

    @GET("api/ingressos/meus")
    suspend fun meusIngressos(): List<IngressoResponse>

    @GET("api/ingressos/{id}")
    suspend fun obterIngresso(@Path("id") id: String): IngressoResponse

    @GET("api/organizador/eventos")
    suspend fun meusEventos(): List<EventoResponse>

    @GET("api/organizador/eventos/{id}/relatorio/resumo")
    suspend fun resumoRelatorio(@Path("id") id: String): RelatorioResumoResponse

    @Streaming
    @GET("api/organizador/eventos/{id}/relatorio")
    suspend fun relatorioPdf(@Path("id") id: String): ResponseBody

    @POST("api/checkin")
    suspend fun checkin(@Body body: CheckinRequest): CheckinResponse

    // Fotos do evento. A API só lista para quem está logado e devolve URLs
    // assinadas, que expiram depois de um tempo.
    @GET("api/eventos/{id}/fotos")
    suspend fun listarFotos(@Path("id") eventoId: String): List<FotoResponse>

    // Só o organizador dono do evento pode enviar. Cada parte do multipart
    // precisa se chamar "files", que é o nome que o backend espera.
    @Multipart
    @POST("api/eventos/{id}/fotos")
    suspend fun enviarFotos(
        @Path("id") eventoId: String,
        @Part arquivos: List<MultipartBody.Part>,
    ): List<FotoResponse>

    @DELETE("api/fotos/{id}")
    suspend fun excluirFoto(@Path("id") fotoId: String)

    // Gestão de eventos pelo organizador (tarefa I5). O backend só deixa o
    // dono do evento mexer nele. Não existe rota para apagar um evento:
    // o "excluir" do organizador é cancelar.
    @POST("api/eventos")
    suspend fun criarEvento(@Body body: EventoFormularioRequest): EventoResponse

    @PUT("api/eventos/{id}")
    suspend fun editarEvento(
        @Path("id") eventoId: String,
        @Body body: EventoFormularioRequest,
    ): EventoResponse

    @PATCH("api/eventos/{id}/publicar")
    suspend fun publicarEvento(@Path("id") eventoId: String): EventoResponse

    @PATCH("api/eventos/{id}/cancelar")
    suspend fun cancelarEvento(@Path("id") eventoId: String): EventoResponse

    // Diferente de obterEvento: também devolve eventos em rascunho do organizador.
    @GET("api/organizador/eventos/{id}")
    suspend fun meuEvento(@Path("id") eventoId: String): EventoResponse

    // Diferente de listarLotes: também devolve lotes desativados ou fora do período de venda.
    @GET("api/organizador/eventos/{id}/lotes")
    suspend fun lotesDoOrganizador(@Path("id") eventoId: String): List<LoteResponse>

    @POST("api/eventos/{id}/lotes")
    suspend fun criarLote(
        @Path("id") eventoId: String,
        @Body body: LoteCreate,
    ): LoteResponse

    @DELETE("api/lotes/{id}")
    suspend fun excluirLote(@Path("id") loteId: String)

    // Rotas que o site já usava e o app passou a usar (tarefa I9).

    @PATCH("api/eventos/{id}/encerrar")
    suspend fun encerrarEvento(@Path("id") eventoId: String): EventoResponse

    @PUT("api/lotes/{id}")
    suspend fun editarLote(
        @Path("id") loteId: String,
        @Body body: LoteCreate,
    ): LoteResponse

    @PATCH("api/lotes/{id}/ativar")
    suspend fun ativarLote(@Path("id") loteId: String): LoteResponse

    @PATCH("api/lotes/{id}/desativar")
    suspend fun desativarLote(@Path("id") loteId: String): LoteResponse

    @GET("api/eventos/{id}/cupons")
    suspend fun cuponsDoEvento(@Path("id") eventoId: String): List<CupomResponse>

    @POST("api/eventos/{id}/cupons")
    suspend fun criarCupom(
        @Path("id") eventoId: String,
        @Body body: CupomCreate,
    ): CupomResponse

    @PUT("api/cupons/{id}")
    suspend fun editarCupom(
        @Path("id") cupomId: String,
        @Body body: CupomUpdate,
    ): CupomResponse

    @DELETE("api/cupons/{id}")
    suspend fun excluirCupom(@Path("id") cupomId: String)

    @GET("api/eventos/{id}/cortesias")
    suspend fun cortesiasDoEvento(@Path("id") eventoId: String): List<CortesiaResponse>

    @POST("api/eventos/{id}/cortesias")
    suspend fun emitirCortesia(
        @Path("id") eventoId: String,
        @Body body: CortesiaCreate,
    ): CortesiaResponse

    @DELETE("api/cortesias/{id}")
    suspend fun cancelarCortesia(@Path("id") cortesiaId: String)

    @GET("api/organizador/eventos/{id}/ingressos")
    suspend fun participantesDoEvento(@Path("id") eventoId: String): List<IngressoOrganizadorResponse>
}

interface RefreshApi {
    @POST("api/auth/refresh")
    fun refresh(@Header("Authorization") authorization: String): Call<TokenResponse>
}

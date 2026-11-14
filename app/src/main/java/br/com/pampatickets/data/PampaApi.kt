package br.com.pampatickets.data

import kotlinx.serialization.json.JsonObject
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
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
}

interface RefreshApi {
    @POST("api/auth/refresh")
    fun refresh(@Header("Authorization") authorization: String): Call<TokenResponse>
}

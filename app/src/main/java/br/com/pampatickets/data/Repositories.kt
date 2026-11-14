package br.com.pampatickets.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.File
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

private val Context.portariaDataStore by preferencesDataStore("pampa_portaria")

class AuthRepository(
    private val api: PampaApi,
    private val session: SessionStore,
) {
    suspend fun login(email: String, senha: String) {
        val token = ioApi { api.login(LoginRequest(email.trim(), senha)) }
        session.save(token.accessToken, token.usuario)
    }

    suspend fun cadastrar(body: CadastroRequest): UsuarioResponse = ioApi { api.cadastro(body) }

    suspend fun confirmarEmail(email: String, codigo: String): String =
        ioApi { api.confirmarEmail(ConfirmarEmailRequest(email, codigo)).mensagem }

    suspend fun reenviar(email: String): String =
        ioApi { api.reenviarConfirmacao(ReenviarConfirmacaoRequest(email)).mensagem }

    suspend fun solicitarRecuperacao(email: String): String =
        ioApi { api.solicitarRecuperacao(RecuperacaoSenhaRequest(email)).mensagem }

    suspend fun validarCodigo(email: String, codigo: String): String =
        ioApi { api.validarCodigoRecuperacao(ValidarCodigoRecuperacaoRequest(email, codigo)).token }

    suspend fun redefinirSenha(email: String, token: String, novaSenha: String) {
        ioApi { api.redefinirSenha(RedefinirSenhaRequest(email, token, novaSenha)) }
    }

    suspend fun me(): UsuarioResponse {
        val usuario = ioApi { api.me() }
        session.token()?.let { session.save(it, usuario) }
        return usuario
    }

    suspend fun logout() {
        session.clear()
    }
}

class CatalogRepository(private val api: PampaApi) {
    private val pageSize = 20
    private val events = MutableStateFlow<List<EventoResponse>>(emptyList())
    private var offset = 0
    private var end = false

    fun observe(): Flow<List<EventoResponse>> = events

    fun fim(): Boolean = end

    suspend fun refresh() {
        offset = 0
        end = false
        events.value = emptyList()
        loadMore()
    }

    suspend fun loadMore() {
        if (end) return
        val page = ioApi { api.listarEventos(pageSize, offset) }
        events.value = events.value + page
        offset += page.size
        end = page.size < pageSize
    }

    suspend fun evento(id: String): EventoResponse = ioApi { api.obterEvento(id) }

    suspend fun lotes(id: String): List<LoteResponse> = ioApi { api.listarLotes(id) }

    suspend fun validarCupom(eventoId: String, codigo: String, valorBase: Double): CupomValidarResponse =
        ioApi { api.validarCupom(eventoId, CupomValidarRequest(codigo.trim(), valorBase)) }
}

class OrderRepository(private val api: PampaApi) {
    private val criados = MutableStateFlow<Map<String, PedidoCriadoResponse>>(emptyMap())

    suspend fun criar(body: PedidoCreate): PedidoCriadoResponse {
        val criado = ioApi { api.criarPedido(body) }
        criados.value = criados.value + (criado.pedido.id to criado)
        return criado
    }

    fun criado(id: String): PedidoCriadoResponse? = criados.value[id]

    suspend fun pagamento(id: String): PagamentoStatusResponse = ioApi { api.obterPagamento(id) }

    suspend fun pedido(id: String): PedidoResponse = ioApi { api.obterPedido(id) }

    suspend fun reembolsar(id: String, motivo: String?): ReembolsoResponse =
        ioApi { api.reembolsar(id, ReembolsoCreate(motivo?.ifBlank { null })) }
}

class TicketRepository(
    private val api: PampaApi,
    private val dao: IngressoDao,
) {
    fun observe(): Flow<List<IngressoResponse>> = dao.observe().map { rows -> rows.map { it.toResponse() } }

    suspend fun get(id: String): IngressoResponse? = dao.get(id)?.toResponse()

    suspend fun refresh() {
        val remote = ioApi { api.meusIngressos() }
        dao.replaceAll(remote.map { it.toEntity() })
    }

    suspend fun clear() {
        dao.clear()
    }
}

class OrganizerRepository(
    private val api: PampaApi,
    private val context: Context,
) {
    private val eventoKey = stringPreferencesKey("evento_id")

    fun eventoSelecionado(): Flow<String?> =
        context.portariaDataStore.data.map { it[eventoKey] }

    suspend fun selecionar(eventoId: String) {
        context.portariaDataStore.edit { it[eventoKey] = eventoId }
    }

    suspend fun eventos(): List<EventoResponse> = ioApi { api.meusEventos() }

    suspend fun resumo(eventoId: String): RelatorioResumoResponse = ioApi { api.resumoRelatorio(eventoId) }

    suspend fun baixarRelatorio(eventoId: String): File {
        val body = ioApi { api.relatorioPdf(eventoId) }
        val file = File(context.cacheDir, "relatorio-$eventoId.pdf")
        body.byteStream().use { input ->
            file.outputStream().use { output -> input.copyTo(output) }
        }
        return file
    }

    suspend fun checkin(hash: String): CheckinResponse = ioApi { api.checkin(CheckinRequest(hash.trim())) }
}

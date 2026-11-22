package br.com.pampatickets.ui.participante

import br.com.pampatickets.R
import br.com.pampatickets.domain.texto
import br.com.pampatickets.domain.Texto
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import br.com.pampatickets.domain.PreferenciaDeTema
import br.com.pampatickets.data.PreferenciasStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.pampatickets.data.AgendaDoCelular
import br.com.pampatickets.data.ApiException
import br.com.pampatickets.data.AuthRepository
import br.com.pampatickets.data.CatalogRepository
import br.com.pampatickets.data.CupomValidarResponse
import br.com.pampatickets.data.EventoResponse
import br.com.pampatickets.data.IngressoResponse
import br.com.pampatickets.data.LoteResponse
import br.com.pampatickets.data.MetodoPagamento
import br.com.pampatickets.data.OrderRepository
import br.com.pampatickets.data.PagamentoStatusResponse
import br.com.pampatickets.data.PedidoCreate
import br.com.pampatickets.data.PedidoCriadoResponse
import br.com.pampatickets.data.PedidoItemCreate
import br.com.pampatickets.data.PedidoResponse
import br.com.pampatickets.data.SessionStore
import br.com.pampatickets.data.StatusIngresso
import br.com.pampatickets.data.StatusPagamento
import br.com.pampatickets.data.StatusPedido
import br.com.pampatickets.data.TicketRepository
import br.com.pampatickets.domain.estadoLote
import br.com.pampatickets.domain.lotePodeVender
import br.com.pampatickets.domain.parseDataApi
import java.time.Instant
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class ListaUi<T>(
    val items: List<T> = emptyList(),
    val loading: Boolean = true,
    val error: Texto? = null,
    val offline: Boolean = false,
)

class CatalogoViewModel(private val catalog: CatalogRepository) : ViewModel() {
    private val _state = MutableStateFlow(ListaUi<EventoResponse>())
    val state: StateFlow<ListaUi<EventoResponse>> = _state
    val fim: Boolean get() = catalog.fim()

    init {
        viewModelScope.launch {
            catalog.observe().collect { items ->
                _state.value = _state.value.copy(items = items, loading = false, error = null)
            }
        }
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = _state.value.items.isEmpty(), error = null)
            try {
                catalog.refresh()
                // Desliga o carregamento aqui, e não só no collect do init: se a
                // lista vier vazia, o StateFlow do repositório não emite (vazio
                // antes e vazio depois são iguais) e a tela ficaria carregando
                // para sempre em vez de mostrar "Nenhum evento por aqui".
                _state.value = _state.value.copy(loading = false)
            } catch (error: ApiException) {
                _state.value = _state.value.copy(loading = false, error = error.texto, offline = error.httpStatus == 0)
            }
        }
    }

    fun loadMore() {
        if (catalog.fim() || _state.value.loading) return
        viewModelScope.launch {
            try {
                catalog.loadMore()
            } catch (error: ApiException) {
                _state.value = _state.value.copy(error = error.texto)
            }
        }
    }
}

data class EventoUi(
    val evento: EventoResponse? = null,
    val lotes: List<LoteResponse> = emptyList(),
    val quantidades: Map<String, Int> = emptyMap(),
    val loading: Boolean = true,
    val error: Texto? = null,
)

class EventoViewModel(private val catalog: CatalogRepository, private val eventoId: String) : ViewModel() {
    private val _state = MutableStateFlow(EventoUi())
    val state: StateFlow<EventoUi> = _state

    init { carregar() }

    fun carregar() {
        viewModelScope.launch {
            _state.value = EventoUi(loading = true)
            try {
                val evento = catalog.evento(eventoId)
                val lotes = catalog.lotes(eventoId)
                _state.value = EventoUi(evento = evento, lotes = lotes, loading = false)
            } catch (error: ApiException) {
                _state.value = EventoUi(loading = false, error = error.texto)
            }
        }
    }

    fun alterar(lote: LoteResponse, delta: Int) {
        val atual = _state.value
        val agora = Instant.now()
        val estado = estadoLote(
            lote.ativo,
            parseDataApi(lote.dataInicioVenda),
            parseDataApi(lote.dataFimVenda),
            lote.quantidadeDisponivel,
            lote.quantidadeTotal,
            agora,
        )
        if (!lotePodeVender(estado)) return
        val qtd = (atual.quantidades[lote.id] ?: 0) + delta
        val limitada = qtd.coerceIn(0, lote.quantidadeDisponivel)
        _state.value = atual.copy(quantidades = atual.quantidades + (lote.id to limitada))
    }
}

data class CheckoutUi(
    val evento: EventoResponse? = null,
    val lotes: List<LoteResponse> = emptyList(),
    val quantidades: Map<String, Int> = emptyMap(),
    val cupom: CupomValidarResponse? = null,
    val metodo: MetodoPagamento = MetodoPagamento.PIX,
    val loading: Boolean = true,
    val submitting: Boolean = false,
    val error: Texto? = null,
    val compradorNome: String = "",
    val compradorDocumento: String = "",
)

class CheckoutViewModel(
    private val catalog: CatalogRepository,
    private val orders: OrderRepository,
    session: SessionStore,
    private val eventoId: String,
    quantidadesIniciais: Map<String, Int>,
) : ViewModel() {
    private val _state = MutableStateFlow(
        CheckoutUi(
            compradorNome = session.usuario.value?.nome.orEmpty(),
            compradorDocumento = session.usuario.value?.cpfCnpj.orEmpty(),
        ),
    )
    val state: StateFlow<CheckoutUi> = _state

    init {
        viewModelScope.launch {
            try {
                val evento = catalog.evento(eventoId)
                val lotes = catalog.lotes(eventoId)
                _state.value = _state.value.copy(
                    evento = evento,
                    lotes = lotes,
                    quantidades = quantidadesIniciais,
                    loading = false,
                )
            } catch (error: ApiException) {
                _state.value = _state.value.copy(loading = false, error = error.texto)
            }
        }
    }

    fun alterar(lote: LoteResponse, delta: Int) {
        val qtd = (_state.value.quantidades[lote.id] ?: 0) + delta
        _state.value = _state.value.copy(
            quantidades = _state.value.quantidades + (lote.id to qtd.coerceIn(0, lote.quantidadeDisponivel)),
            cupom = null,
        )
    }

    fun metodo(metodo: MetodoPagamento) {
        _state.value = _state.value.copy(metodo = metodo)
    }

    fun subtotal(): Double = _state.value.lotes.sumOf { lote ->
        (_state.value.quantidades[lote.id] ?: 0) * lote.preco
    }

    fun validarCupom(codigo: String) {
        val base = subtotal()
        if (codigo.isBlank() || base <= 0.0) return
        viewModelScope.launch {
            _state.value = _state.value.copy(submitting = true, error = null)
            try {
                val cupom = catalog.validarCupom(eventoId, codigo, base)
                _state.value = _state.value.copy(cupom = cupom, submitting = false)
            } catch (error: ApiException) {
                _state.value = _state.value.copy(submitting = false, error = error.texto, cupom = null)
            }
        }
    }

    fun comprar(onCriado: (String) -> Unit) {
        val atual = _state.value
        val itens = atual.quantidades.filterValues { it > 0 }.map { PedidoItemCreate(it.key, it.value) }
        if (itens.isEmpty()) return
        viewModelScope.launch {
            _state.value = atual.copy(submitting = true, error = null)
            try {
                val criado = orders.criar(
                    PedidoCreate(
                        eventoId = eventoId,
                        itens = itens,
                        metodo = atual.metodo,
                        cupomCodigo = atual.cupom?.codigo,
                    ),
                )
                _state.value = _state.value.copy(submitting = false)
                onCriado(criado.pedido.id)
            } catch (error: ApiException) {
                _state.value = _state.value.copy(submitting = false, error = error.texto)
            }
        }
    }
}

data class PagamentoUi(
    val criado: PedidoCriadoResponse? = null,
    val status: PagamentoStatusResponse? = null,
    val error: Texto? = null,
)

class PagamentoViewModel(
    private val orders: OrderRepository,
    private val tickets: TicketRepository,
    private val pedidoId: String,
) : ViewModel() {
    private val _state = MutableStateFlow(PagamentoUi(criado = orders.criado(pedidoId)))
    val state: StateFlow<PagamentoUi> = _state

    init {
        viewModelScope.launch {
            while (isActive) {
                try {
                    val status = orders.pagamento(pedidoId)
                    _state.value = _state.value.copy(status = status, error = null)
                    if (status.statusPagamento == StatusPagamento.APROVADO) {
                        // Traz o ingresso novo na hora: ele aparece na carteira e o
                        // app já pergunta se a pessoa quer colocar na agenda (tarefa I11).
                        runCatching { tickets.refresh() }
                    }
                    if (status.statusPagamento != StatusPagamento.AGUARDANDO) break
                } catch (error: ApiException) {
                    _state.value = _state.value.copy(error = error.texto)
                    if (error.httpStatus != 0) break
                }
                delay(3_000)
            }
        }
    }
}

class IngressosViewModel(
    private val tickets: TicketRepository,
    private val orders: OrderRepository,
    private val agenda: AgendaDoCelular,
) : ViewModel() {
    private val _items = MutableStateFlow<List<IngressoResponse>>(emptyList())
    val items: StateFlow<List<IngressoResponse>> = _items
    private val _loading = MutableStateFlow(true)
    val loading: StateFlow<Boolean> = _loading
    private val _error = MutableStateFlow<Texto?>(null)
    val error: StateFlow<Texto?> = _error
    private val _pedido = MutableStateFlow<PedidoResponse?>(null)
    val pedido: StateFlow<PedidoResponse?> = _pedido
    private val _refundMessage = MutableStateFlow<Texto?>(null)
    val refundMessage: StateFlow<Texto?> = _refundMessage

    init {
        viewModelScope.launch {
            tickets.observe().collect { ingressos ->
                _items.value = ingressos
                // Ingresso novo (compra ou cortesia) entra na agenda do celular,
                // se a pessoa ligou essa opção (tarefa I11).
                agenda.sincronizar(ingressos)
            }
        }
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _loading.value = _items.value.isEmpty()
            try {
                tickets.refresh()
                _error.value = null
            } catch (error: ApiException) {
                _error.value = if (_items.value.isEmpty()) error.texto else null
            } finally {
                _loading.value = false
            }
        }
    }

    fun carregarPedido(pedidoId: String?) {
        if (pedidoId == null) {
            _pedido.value = null
            return
        }
        viewModelScope.launch {
            _pedido.value = runCatching { orders.pedido(pedidoId) }.getOrNull()
        }
    }

    fun reembolsar(pedidoId: String, motivo: String) {
        viewModelScope.launch {
            try {
                orders.reembolsar(pedidoId, motivo)
                _refundMessage.value = texto(R.string.ingresso_reembolso_solicitado_aviso)
                tickets.refresh()
                carregarPedido(pedidoId)
            } catch (error: ApiException) {
                _refundMessage.value = error.texto
            }
        }
    }

    fun podeReembolsar(ingresso: IngressoResponse): Boolean {
        val pedido = _pedido.value
        if (ingresso.pedidoId == null || ingresso.reembolsoSolicitado) return false
        if (pedido == null || pedido.id != ingresso.pedidoId || pedido.status != StatusPedido.PAGO) return false
        return _items.value.none { it.pedidoId == pedido.id && it.status == StatusIngresso.UTILIZADO }
    }
}

class PerfilViewModel(
    private val auth: AuthRepository,
    session: SessionStore,
    private val preferencias: PreferenciasStore,
) : ViewModel() {
    private val _usuario = MutableStateFlow(session.usuario.value)
    val usuario = _usuario
    private val _error = MutableStateFlow<Texto?>(null)
    val error = _error

    init {
        viewModelScope.launch {
            try {
                _usuario.value = auth.me()
            } catch (error: ApiException) {
                if (_usuario.value == null) _error.value = error.texto
            }
        }
    }

    /** Tema escolhido (escuro, claro ou do sistema), para marcar a opção certa na tela. */
    val preferenciaDeTema = preferencias.preferenciaDeTema
        .stateIn(viewModelScope, SharingStarted.Eagerly, PreferenciaDeTema.Escuro)

    fun escolherTema(preferencia: PreferenciaDeTema) {
        viewModelScope.launch { preferencias.salvarTema(preferencia) }
    }

    fun sair() {
        viewModelScope.launch { auth.logout() }
    }
}

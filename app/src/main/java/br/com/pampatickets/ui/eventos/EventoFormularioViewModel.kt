package br.com.pampatickets.ui.eventos

import br.com.pampatickets.domain.Texto
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.pampatickets.data.ApiException
import br.com.pampatickets.data.EnderecoRepository
import br.com.pampatickets.data.GestaoEventosRepository
import br.com.pampatickets.domain.CamposDoEvento
import br.com.pampatickets.domain.MINIMO_DE_LETRAS_PARA_BUSCAR
import br.com.pampatickets.domain.SugestaoDeEndereco
import br.com.pampatickets.domain.camposDoEvento
import br.com.pampatickets.domain.montarEventoRequest
import br.com.pampatickets.domain.problemaNoEvento
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Estado do formulário de evento.
 *
 * @property eventoSalvoId preenchido quando o backend aceita o evento; a tela
 * usa isso para sair do formulário.
 * @property sugestoesDeEndereco lugares encontrados para o que foi digitado no campo Local.
 */
data class EventoFormularioUi(
    val campos: CamposDoEvento = CamposDoEvento(),
    val carregando: Boolean = false,
    val salvando: Boolean = false,
    val erro: Texto? = null,
    val eventoSalvoId: String? = null,
    val sugestoesDeEndereco: List<SugestaoDeEndereco> = emptyList(),
    val buscandoEndereco: Boolean = false,
)

/**
 * Formulário de evento do organizador (tarefas I5 e I7). Serve para criar
 * (`eventoId` nulo) e para editar (`eventoId` preenchido) um evento, e faz a
 * busca de endereço enquanto o organizador digita o local.
 */
class EventoFormularioViewModel(
    private val gestaoEventos: GestaoEventosRepository,
    private val enderecos: EnderecoRepository,
    private val eventoId: String?,
) : ViewModel() {
    private val _state = MutableStateFlow(EventoFormularioUi())
    val state: StateFlow<EventoFormularioUi> = _state

    val editando: Boolean get() = eventoId != null

    /** Busca de endereço em andamento. Guardada para ser cancelada a cada letra nova. */
    private var buscaDeEndereco: Job? = null

    init {
        if (eventoId != null) carregarEvento(eventoId)
    }

    // Na edição, o formulário já abre com os dados atuais do evento.
    private fun carregarEvento(id: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(carregando = true)
            try {
                val evento = gestaoEventos.evento(id)
                _state.value = _state.value.copy(campos = camposDoEvento(evento), carregando = false)
            } catch (erro: ApiException) {
                _state.value = _state.value.copy(carregando = false, erro = erro.texto)
            }
        }
    }

    fun alterarCampos(novosCampos: CamposDoEvento) {
        _state.value = _state.value.copy(campos = novosCampos, erro = null)
    }

    /**
     * O organizador digitou no campo Local. O texto continua valendo como
     * local (dá para não escolher sugestão nenhuma), mas as coordenadas de uma
     * escolha anterior deixam de valer, porque podem ser de outro lugar.
     */
    fun alterarLocal(texto: String) {
        val campos = _state.value.campos.copy(local = texto, latitude = null, longitude = null)
        _state.value = _state.value.copy(campos = campos, erro = null)
        buscarEnderecos(texto.trim())
    }

    private fun buscarEnderecos(texto: String) {
        buscaDeEndereco?.cancel()
        if (texto.length < MINIMO_DE_LETRAS_PARA_BUSCAR) {
            _state.value = _state.value.copy(sugestoesDeEndereco = emptyList(), buscandoEndereco = false)
            return
        }
        buscaDeEndereco = viewModelScope.launch {
            // Espera a pessoa parar de digitar antes de buscar. Assim não sai
            // uma busca por letra, e respeitamos o limite do Nominatim (uma por segundo).
            delay(1000)
            _state.value = _state.value.copy(buscandoEndereco = true)
            val sugestoes = enderecos.buscar(texto)
            _state.value = _state.value.copy(sugestoesDeEndereco = sugestoes, buscandoEndereco = false)
        }
    }

    /** O organizador tocou numa sugestão: preenche local, endereço e coordenadas. */
    fun escolherEndereco(sugestao: SugestaoDeEndereco) {
        buscaDeEndereco?.cancel()
        val campos = _state.value.campos.copy(
            local = sugestao.local,
            enderecoCompleto = sugestao.enderecoCompleto,
            latitude = sugestao.latitude,
            longitude = sugestao.longitude,
        )
        _state.value = _state.value.copy(campos = campos, sugestoesDeEndereco = emptyList(), buscandoEndereco = false)
    }

    fun salvar() {
        val campos = _state.value.campos
        // Confere no aparelho antes de enviar para dar uma mensagem clara.
        val problema = problemaNoEvento(campos)
        if (problema != null) {
            _state.value = _state.value.copy(erro = problema)
            return
        }
        viewModelScope.launch {
            _state.value = _state.value.copy(salvando = true, erro = null)
            try {
                val dados = montarEventoRequest(campos)
                val eventoSalvo = if (eventoId == null) {
                    gestaoEventos.criar(dados)
                } else {
                    gestaoEventos.editar(eventoId, dados)
                }
                _state.value = _state.value.copy(salvando = false, eventoSalvoId = eventoSalvo.id)
            } catch (erro: ApiException) {
                _state.value = _state.value.copy(salvando = false, erro = erro.texto)
            }
        }
    }
}

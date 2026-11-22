package br.com.pampatickets.ui.eventos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.pampatickets.data.ApiException
import br.com.pampatickets.data.GestaoEventosRepository
import br.com.pampatickets.domain.CamposDoEvento
import br.com.pampatickets.domain.camposDoEvento
import br.com.pampatickets.domain.montarEventoRequest
import br.com.pampatickets.domain.problemaNoEvento
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Estado do formulário de evento.
 *
 * @property eventoSalvoId preenchido quando o backend aceita o evento; a tela
 * usa isso para sair do formulário.
 */
data class EventoFormularioUi(
    val campos: CamposDoEvento = CamposDoEvento(),
    val carregando: Boolean = false,
    val salvando: Boolean = false,
    val erro: String? = null,
    val eventoSalvoId: String? = null,
)

/**
 * Formulário de evento do organizador (tarefa I5). Serve para criar
 * (`eventoId` nulo) e para editar (`eventoId` preenchido) um evento.
 */
class EventoFormularioViewModel(
    private val gestaoEventos: GestaoEventosRepository,
    private val eventoId: String?,
) : ViewModel() {
    private val _state = MutableStateFlow(EventoFormularioUi())
    val state: StateFlow<EventoFormularioUi> = _state

    val editando: Boolean get() = eventoId != null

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
                _state.value = _state.value.copy(carregando = false, erro = erro.message)
            }
        }
    }

    fun alterarCampos(novosCampos: CamposDoEvento) {
        _state.value = _state.value.copy(campos = novosCampos, erro = null)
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
                _state.value = _state.value.copy(salvando = false, erro = erro.message)
            }
        }
    }
}

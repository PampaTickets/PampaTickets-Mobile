package br.com.pampatickets.ui.participantes

import br.com.pampatickets.domain.Texto
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.pampatickets.data.ApiException
import br.com.pampatickets.data.GestaoEventosRepository
import br.com.pampatickets.data.IngressoOrganizadorResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class ParticipantesUi(
    val ingressos: List<IngressoOrganizadorResponse> = emptyList(),
    val carregando: Boolean = true,
    val erro: Texto? = null,
)

/**
 * Lista de participantes de um evento (tarefa I9). A busca por nome fica na
 * tela, sobre a lista já carregada, porque o backend devolve todos de uma vez.
 */
class ParticipantesViewModel(
    private val gestaoEventos: GestaoEventosRepository,
    private val eventoId: String,
) : ViewModel() {
    private val _state = MutableStateFlow(ParticipantesUi())
    val state: StateFlow<ParticipantesUi> = _state

    init {
        carregar()
    }

    /** Também serve para atualizar durante o evento, enquanto as pessoas entram. */
    fun carregar() {
        viewModelScope.launch {
            _state.value = _state.value.copy(carregando = _state.value.ingressos.isEmpty(), erro = null)
            try {
                _state.value = _state.value.copy(ingressos = gestaoEventos.participantes(eventoId), carregando = false)
            } catch (erro: ApiException) {
                _state.value = _state.value.copy(carregando = false, erro = erro.texto)
            }
        }
    }
}

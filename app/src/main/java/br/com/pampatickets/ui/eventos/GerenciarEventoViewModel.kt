package br.com.pampatickets.ui.eventos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.pampatickets.data.ApiException
import br.com.pampatickets.data.EventoResponse
import br.com.pampatickets.data.GestaoEventosRepository
import br.com.pampatickets.data.LoteResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Estado da tela de gerenciar evento.
 *
 * @property erroAoCarregar erro ao buscar o evento: a tela mostra só a mensagem e "Tentar de novo".
 * @property erroDaAcao erro ao publicar, cancelar ou excluir lote: aparece sem esconder o evento.
 */
data class GerenciarEventoUi(
    val evento: EventoResponse? = null,
    val lotes: List<LoteResponse> = emptyList(),
    val carregando: Boolean = true,
    val processando: Boolean = false,
    val erroAoCarregar: String? = null,
    val erroDaAcao: String? = null,
)

/**
 * Tela de um evento do organizador (tarefa I5): mostra os dados e os lotes,
 * publica, cancela e exclui lotes.
 */
class GerenciarEventoViewModel(
    private val gestaoEventos: GestaoEventosRepository,
    private val eventoId: String,
) : ViewModel() {
    private val _state = MutableStateFlow(GerenciarEventoUi())
    val state: StateFlow<GerenciarEventoUi> = _state

    // Não carrega no init: a tela chama carregar() toda vez que aparece,
    // para mostrar o que mudou depois de editar o evento ou criar um lote.
    fun carregar() {
        viewModelScope.launch {
            _state.value = _state.value.copy(carregando = _state.value.evento == null, erroAoCarregar = null)
            try {
                val evento = gestaoEventos.evento(eventoId)
                val lotes = gestaoEventos.lotes(eventoId)
                _state.value = _state.value.copy(evento = evento, lotes = lotes, carregando = false)
            } catch (erro: ApiException) {
                _state.value = _state.value.copy(carregando = false, erroAoCarregar = erro.message)
            }
        }
    }

    fun publicar() {
        executarAcao {
            val eventoPublicado = gestaoEventos.publicar(eventoId)
            _state.value = _state.value.copy(evento = eventoPublicado)
        }
    }

    fun cancelar() {
        executarAcao {
            val eventoCancelado = gestaoEventos.cancelar(eventoId)
            _state.value = _state.value.copy(evento = eventoCancelado)
        }
    }

    fun excluirLote(lote: LoteResponse) {
        executarAcao {
            gestaoEventos.excluirLote(lote.id)
            _state.value = _state.value.copy(lotes = _state.value.lotes - lote)
        }
    }

    // As três ações têm o mesmo jeito: marca "processando", executa e, se o
    // backend recusar (ex.: publicar sem lote), mostra a mensagem dele.
    private fun executarAcao(acao: suspend () -> Unit) {
        if (_state.value.processando) return
        viewModelScope.launch {
            _state.value = _state.value.copy(processando = true, erroDaAcao = null)
            try {
                acao()
                _state.value = _state.value.copy(processando = false)
            } catch (erro: ApiException) {
                _state.value = _state.value.copy(processando = false, erroDaAcao = erro.message)
            }
        }
    }
}

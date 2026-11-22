package br.com.pampatickets.ui.promocoes

import br.com.pampatickets.domain.Texto
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.pampatickets.data.ApiException
import br.com.pampatickets.data.CortesiaCreate
import br.com.pampatickets.data.CortesiaResponse
import br.com.pampatickets.data.CortesiasRepository
import br.com.pampatickets.data.GestaoEventosRepository
import br.com.pampatickets.data.LoteResponse
import br.com.pampatickets.domain.problemaNaCortesia
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Estado da tela de cortesias.
 *
 * @property lotes lotes do evento, para escolher de qual sai a cortesia.
 * @property erroNaEmissao problema ao emitir (ex.: e-mail sem conta): aparece no formulário aberto.
 * @property emitida vira `true` quando a cortesia é emitida, para a tela fechar o formulário.
 */
data class CortesiasUi(
    val cortesias: List<CortesiaResponse> = emptyList(),
    val lotes: List<LoteResponse> = emptyList(),
    val carregando: Boolean = true,
    val erroAoCarregar: Texto? = null,
    val erroDaAcao: Texto? = null,
    val emitindo: Boolean = false,
    val erroNaEmissao: Texto? = null,
    val emitida: Boolean = false,
)

/** Cortesias de um evento (tarefa I9): listar, emitir e cancelar. */
class CortesiasViewModel(
    private val cortesias: CortesiasRepository,
    private val gestaoEventos: GestaoEventosRepository,
    private val eventoId: String,
) : ViewModel() {
    private val _state = MutableStateFlow(CortesiasUi())
    val state: StateFlow<CortesiasUi> = _state

    init {
        carregar()
    }

    fun carregar() {
        viewModelScope.launch {
            _state.value = _state.value.copy(carregando = true, erroAoCarregar = null)
            try {
                val lista = cortesias.listar(eventoId)
                val lotes = gestaoEventos.lotes(eventoId)
                _state.value = _state.value.copy(cortesias = lista, lotes = lotes, carregando = false)
            } catch (erro: ApiException) {
                _state.value = _state.value.copy(carregando = false, erroAoCarregar = erro.texto)
            }
        }
    }

    fun emitir(loteId: String?, email: String, motivo: String) {
        val problema = problemaNaCortesia(email, loteId)
        if (problema != null || loteId == null) {
            _state.value = _state.value.copy(erroNaEmissao = problema)
            return
        }
        viewModelScope.launch {
            _state.value = _state.value.copy(emitindo = true, erroNaEmissao = null)
            try {
                val dados = CortesiaCreate(loteId, email.trim(), motivo.trim().ifEmpty { null })
                val nova = cortesias.emitir(eventoId, dados)
                // A mais nova vai para o topo, onde a pessoa está olhando.
                _state.value = _state.value.copy(cortesias = listOf(nova) + _state.value.cortesias, emitindo = false, emitida = true)
            } catch (erro: ApiException) {
                _state.value = _state.value.copy(emitindo = false, erroNaEmissao = erro.texto)
            }
        }
    }

    /** Chamada quando o formulário fecha, para ele abrir limpo da próxima vez. */
    fun fecharFormulario() {
        _state.value = _state.value.copy(emitida = false, erroNaEmissao = null)
    }

    fun cancelar(cortesia: CortesiaResponse) {
        viewModelScope.launch {
            _state.value = _state.value.copy(erroDaAcao = null)
            try {
                cortesias.cancelar(cortesia.id)
                _state.value = _state.value.copy(cortesias = _state.value.cortesias - cortesia)
            } catch (erro: ApiException) {
                _state.value = _state.value.copy(erroDaAcao = erro.texto)
            }
        }
    }
}

package br.com.pampatickets.ui.promocoes

import br.com.pampatickets.domain.Texto
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.pampatickets.data.ApiException
import br.com.pampatickets.data.CupomResponse
import br.com.pampatickets.data.CuponsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Estado da lista de cupons.
 *
 * @property erroAoCarregar a lista não veio: a tela mostra só a mensagem e "Tentar de novo".
 * @property erroDaAcao ligar, desligar ou excluir falhou: aparece sem esconder a lista.
 */
data class CuponsUi(
    val cupons: List<CupomResponse> = emptyList(),
    val carregando: Boolean = true,
    val erroAoCarregar: Texto? = null,
    val erroDaAcao: Texto? = null,
)

/** Lista de cupons de desconto de um evento (tarefa I9): ligar, desligar e excluir. */
class CuponsViewModel(
    private val cupons: CuponsRepository,
    private val eventoId: String,
) : ViewModel() {
    private val _state = MutableStateFlow(CuponsUi())
    val state: StateFlow<CuponsUi> = _state

    // A tela chama toda vez que aparece, para mostrar o cupom que acabou de ser criado ou editado.
    fun carregar() {
        viewModelScope.launch {
            _state.value = _state.value.copy(carregando = _state.value.cupons.isEmpty(), erroAoCarregar = null)
            try {
                _state.value = _state.value.copy(cupons = cupons.listar(eventoId), carregando = false)
            } catch (erro: ApiException) {
                _state.value = _state.value.copy(carregando = false, erroAoCarregar = erro.texto)
            }
        }
    }

    fun trocarAtivo(cupom: CupomResponse) {
        viewModelScope.launch {
            _state.value = _state.value.copy(erroDaAcao = null)
            try {
                val atualizado = cupons.trocarAtivo(cupom)
                // Troca só o cupom alterado, sem recarregar a lista inteira.
                val lista = _state.value.cupons.map { if (it.id == atualizado.id) atualizado else it }
                _state.value = _state.value.copy(cupons = lista)
            } catch (erro: ApiException) {
                _state.value = _state.value.copy(erroDaAcao = erro.texto)
            }
        }
    }

    fun excluir(cupom: CupomResponse) {
        viewModelScope.launch {
            _state.value = _state.value.copy(erroDaAcao = null)
            try {
                cupons.excluir(cupom.id)
                _state.value = _state.value.copy(cupons = _state.value.cupons - cupom)
            } catch (erro: ApiException) {
                _state.value = _state.value.copy(erroDaAcao = erro.texto)
            }
        }
    }
}

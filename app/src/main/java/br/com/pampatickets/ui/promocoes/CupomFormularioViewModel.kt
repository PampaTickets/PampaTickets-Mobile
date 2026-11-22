package br.com.pampatickets.ui.promocoes

import br.com.pampatickets.R
import br.com.pampatickets.domain.texto
import br.com.pampatickets.domain.Texto
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.pampatickets.data.ApiException
import br.com.pampatickets.data.CuponsRepository
import br.com.pampatickets.domain.CamposDoCupom
import br.com.pampatickets.domain.camposDoCupom
import br.com.pampatickets.domain.montarCupomCreate
import br.com.pampatickets.domain.montarCupomUpdate
import br.com.pampatickets.domain.problemaNoCupom
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class CupomFormularioUi(
    val campos: CamposDoCupom = CamposDoCupom(),
    val carregando: Boolean = false,
    val salvando: Boolean = false,
    val erro: Texto? = null,
    val salvo: Boolean = false,
)

/** Formulário de cupom (tarefa I9): cria (`cupomId` nulo) ou edita um cupom do evento. */
class CupomFormularioViewModel(
    private val cupons: CuponsRepository,
    private val eventoId: String,
    private val cupomId: String?,
) : ViewModel() {
    private val _state = MutableStateFlow(CupomFormularioUi())
    val state: StateFlow<CupomFormularioUi> = _state

    val editando: Boolean get() = cupomId != null

    init {
        if (cupomId != null) carregarCupom(cupomId)
    }

    // Como no lote, pegamos o cupom da lista do evento, que a tela anterior já usa.
    private fun carregarCupom(id: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(carregando = true)
            try {
                val cupom = cupons.listar(eventoId).firstOrNull { it.id == id }
                _state.value = if (cupom == null) {
                    _state.value.copy(carregando = false, erro = texto(R.string.erro_cupom_nao_encontrado))
                } else {
                    _state.value.copy(carregando = false, campos = camposDoCupom(cupom))
                }
            } catch (erro: ApiException) {
                _state.value = _state.value.copy(carregando = false, erro = erro.texto)
            }
        }
    }

    fun alterarCampos(novosCampos: CamposDoCupom) {
        _state.value = _state.value.copy(campos = novosCampos, erro = null)
    }

    fun salvar() {
        val campos = _state.value.campos
        val problema = problemaNoCupom(campos)
        if (problema != null) {
            _state.value = _state.value.copy(erro = problema)
            return
        }
        viewModelScope.launch {
            _state.value = _state.value.copy(salvando = true, erro = null)
            try {
                if (cupomId == null) {
                    cupons.criar(eventoId, montarCupomCreate(campos))
                } else {
                    cupons.editar(cupomId, montarCupomUpdate(campos))
                }
                _state.value = _state.value.copy(salvando = false, salvo = true)
            } catch (erro: ApiException) {
                // Ex.: "Já existe um cupom com esse código neste evento."
                _state.value = _state.value.copy(salvando = false, erro = erro.texto)
            }
        }
    }
}

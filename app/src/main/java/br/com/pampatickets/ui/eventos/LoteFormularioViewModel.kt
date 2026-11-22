package br.com.pampatickets.ui.eventos

import br.com.pampatickets.R
import br.com.pampatickets.domain.texto
import br.com.pampatickets.domain.Texto
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.pampatickets.data.ApiException
import br.com.pampatickets.data.GestaoEventosRepository
import br.com.pampatickets.domain.CamposDoLote
import br.com.pampatickets.domain.camposDoLote
import br.com.pampatickets.domain.formatarDataHora
import br.com.pampatickets.domain.montarLoteRequest
import br.com.pampatickets.domain.problemaNoLote
import java.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class LoteFormularioUi(
    val campos: CamposDoLote = CamposDoLote(),
    val carregando: Boolean = false,
    val salvando: Boolean = false,
    val erro: Texto? = null,
    val salvo: Boolean = false,
)

/**
 * Formulário de lote de ingressos (tarefas I5 e I9): cria um lote novo
 * (`loteId` nulo) ou edita um existente (`loteId` preenchido).
 */
class LoteFormularioViewModel(
    private val gestaoEventos: GestaoEventosRepository,
    private val eventoId: String,
    private val loteId: String?,
) : ViewModel() {
    // No lote novo, as vendas começam agora por padrão; o organizador pode mudar.
    private val _state = MutableStateFlow(
        LoteFormularioUi(campos = CamposDoLote(inicioVenda = formatarDataHora(Instant.now().toString()))),
    )
    val state: StateFlow<LoteFormularioUi> = _state

    val editando: Boolean get() = loteId != null

    init {
        if (loteId != null) carregarLote(loteId)
    }

    // O backend não tem rota para buscar um lote sozinho: buscamos os lotes
    // do evento e pegamos o que tem esse id.
    private fun carregarLote(id: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(carregando = true)
            try {
                val lote = gestaoEventos.lotes(eventoId).firstOrNull { it.id == id }
                _state.value = if (lote == null) {
                    _state.value.copy(carregando = false, erro = texto(R.string.erro_lote_nao_encontrado))
                } else {
                    _state.value.copy(carregando = false, campos = camposDoLote(lote))
                }
            } catch (erro: ApiException) {
                _state.value = _state.value.copy(carregando = false, erro = erro.texto)
            }
        }
    }

    fun alterarCampos(novosCampos: CamposDoLote) {
        _state.value = _state.value.copy(campos = novosCampos, erro = null)
    }

    fun salvar() {
        val campos = _state.value.campos
        val problema = problemaNoLote(campos)
        if (problema != null) {
            _state.value = _state.value.copy(erro = problema)
            return
        }
        viewModelScope.launch {
            _state.value = _state.value.copy(salvando = true, erro = null)
            try {
                val dados = montarLoteRequest(campos)
                if (loteId == null) {
                    gestaoEventos.criarLote(eventoId, dados)
                } else {
                    gestaoEventos.editarLote(loteId, dados)
                }
                _state.value = _state.value.copy(salvando = false, salvo = true)
            } catch (erro: ApiException) {
                _state.value = _state.value.copy(salvando = false, erro = erro.texto)
            }
        }
    }
}

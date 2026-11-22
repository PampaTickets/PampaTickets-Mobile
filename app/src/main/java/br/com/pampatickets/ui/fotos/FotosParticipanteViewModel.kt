package br.com.pampatickets.ui.fotos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.pampatickets.data.ApiException
import br.com.pampatickets.data.FotoResponse
import br.com.pampatickets.data.FotosRepository
import br.com.pampatickets.domain.Texto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * O que a seção "Fotos" do participante mostra enquanto ele está logado.
 *
 * Sem login a seção nem chega aqui: a API só devolve fotos para quem entrou.
 */
data class FotosParticipanteUi(
    val fotos: List<FotoResponse> = emptyList(),
    val carregando: Boolean = true,
    val erro: Texto? = null,
)

/**
 * Busca as fotos de um evento para o participante (tarefa M3).
 *
 * Quem fala com a API é o [FotosRepository]. O segundo construtor existe para
 * o teste passar uma lista falsa sem precisar do Android.
 */
class FotosParticipanteViewModel internal constructor(
    private val eventoId: String,
    private val listarFotos: suspend (String) -> List<FotoResponse>,
) : ViewModel() {
    constructor(fotosRepository: FotosRepository, eventoId: String) : this(
        eventoId,
        fotosRepository::listar,
    )

    private val _state = MutableStateFlow(FotosParticipanteUi())
    val state: StateFlow<FotosParticipanteUi> = _state

    init {
        carregarFotos()
    }

    fun carregarFotos() {
        viewModelScope.launch {
            _state.value = _state.value.copy(carregando = true, erro = null)
            try {
                val fotos = listarFotos(eventoId)
                _state.value = _state.value.copy(fotos = fotos, carregando = false)
            } catch (erro: ApiException) {
                _state.value = _state.value.copy(carregando = false, erro = erro.texto)
            }
        }
    }
}

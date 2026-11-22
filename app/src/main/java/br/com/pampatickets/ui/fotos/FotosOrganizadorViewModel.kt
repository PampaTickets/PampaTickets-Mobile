package br.com.pampatickets.ui.fotos

import br.com.pampatickets.domain.Texto
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.pampatickets.data.ApiException
import br.com.pampatickets.data.FotoResponse
import br.com.pampatickets.data.FotosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Tudo o que a tela "Fotos do evento" do organizador mostra (tarefa I3).
 *
 * @property erroAoCarregar erro ao buscar a lista. Com a lista vazia, a tela
 * mostra a mensagem no lugar da grade, com o botão "Tentar de novo".
 * @property erroAoAlterar erro ao enviar ou excluir. Aparece em cima da grade,
 * sem esconder as fotos que já estão na tela.
 */
data class FotosOrganizadorUi(
    val fotos: List<FotoResponse> = emptyList(),
    val carregando: Boolean = true,
    val enviando: Boolean = false,
    val erroAoCarregar: Texto? = null,
    val erroAoAlterar: Texto? = null,
)

/**
 * Estado e ações da tela de fotos do organizador: carregar, enviar e excluir
 * as fotos de um evento. Quem fala com a API é o [FotosRepository].
 */
class FotosOrganizadorViewModel(
    private val fotosRepository: FotosRepository,
    private val eventoId: String,
) : ViewModel() {
    private val _state = MutableStateFlow(FotosOrganizadorUi())
    val state: StateFlow<FotosOrganizadorUi> = _state

    init {
        carregarFotos()
    }

    fun carregarFotos() {
        viewModelScope.launch {
            _state.value = _state.value.copy(carregando = true, erroAoCarregar = null)
            try {
                val fotos = fotosRepository.listar(eventoId)
                _state.value = _state.value.copy(fotos = fotos, carregando = false)
            } catch (erro: ApiException) {
                _state.value = _state.value.copy(carregando = false, erroAoCarregar = erro.texto)
            }
        }
    }

    /**
     * Envia as fotos escolhidas no seletor do Android.
     *
     * Se o backend recusar (tipo inválido, arquivo grande demais), a mensagem
     * dele aparece para o organizador em [FotosOrganizadorUi.erroAoAlterar].
     */
    fun enviarFotos(fotosEscolhidas: List<Uri>) {
        // Lista vazia: o organizador fechou o seletor sem escolher nada.
        if (fotosEscolhidas.isEmpty() || _state.value.enviando) return
        viewModelScope.launch {
            _state.value = _state.value.copy(enviando = true, erroAoAlterar = null)
            try {
                val fotosEnviadas = fotosRepository.enviar(eventoId, fotosEscolhidas)
                // As novas aparecem primeiro, sem recarregar a grade inteira.
                _state.value = _state.value.copy(
                    fotos = fotosEnviadas + _state.value.fotos,
                    enviando = false,
                )
            } catch (erro: ApiException) {
                _state.value = _state.value.copy(enviando = false, erroAoAlterar = erro.texto)
            }
        }
    }

    fun excluirFoto(foto: FotoResponse) {
        viewModelScope.launch {
            _state.value = _state.value.copy(erroAoAlterar = null)
            try {
                fotosRepository.excluir(foto.id)
                _state.value = _state.value.copy(fotos = _state.value.fotos - foto)
            } catch (erro: ApiException) {
                _state.value = _state.value.copy(erroAoAlterar = erro.texto)
            }
        }
    }

    fun fecharErro() {
        _state.value = _state.value.copy(erroAoAlterar = null)
    }
}

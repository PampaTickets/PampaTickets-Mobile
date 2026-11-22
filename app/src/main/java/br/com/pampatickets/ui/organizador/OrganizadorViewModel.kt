package br.com.pampatickets.ui.organizador

import br.com.pampatickets.R
import br.com.pampatickets.domain.texto
import br.com.pampatickets.domain.Texto
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.pampatickets.data.ApiException
import br.com.pampatickets.data.CheckinResponse
import br.com.pampatickets.data.EventoResponse
import br.com.pampatickets.data.OrganizerRepository
import br.com.pampatickets.data.RelatorioResumoResponse
import br.com.pampatickets.domain.ResultadoCheckin
import br.com.pampatickets.domain.resultadoCheckin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class OrganizadorUi(
    val eventos: List<EventoResponse> = emptyList(),
    val selecionadoId: String? = null,
    val resumo: RelatorioResumoResponse? = null,
    val loading: Boolean = true,
    val error: Texto? = null,
    val pdfError: Texto? = null,
)

class OrganizadorViewModel(private val organizer: OrganizerRepository) : ViewModel() {
    private val _state = MutableStateFlow(OrganizadorUi())
    val state: StateFlow<OrganizadorUi> = _state

    init {
        viewModelScope.launch {
            organizer.eventoSelecionado().collect { id ->
                _state.value = _state.value.copy(selecionadoId = id)
                if (id != null) carregarResumo(id)
            }
        }
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            try {
                val eventos = organizer.eventos()
                _state.value = _state.value.copy(eventos = eventos, loading = false)
            } catch (error: ApiException) {
                _state.value = _state.value.copy(loading = false, error = error.texto)
            }
        }
    }

    fun selecionar(id: String) {
        viewModelScope.launch { organizer.selecionar(id) }
    }

    private fun carregarResumo(id: String) {
        viewModelScope.launch {
            try {
                // Primeiro espera a resposta e só depois copia o estado. Escrever
                // `_state.value.copy(resumo = organizer.resumo(id))` lia o estado
                // ANTES da espera e, quando o resumo chegava depois da lista de
                // eventos, apagava a lista (a tela Eventos ficava carregando).
                val resumo = organizer.resumo(id)
                _state.value = _state.value.copy(resumo = resumo, error = null)
            } catch (error: ApiException) {
                _state.value = _state.value.copy(resumo = null, error = error.texto)
            }
        }
    }

    fun baixarPdf(context: Context) {
        val id = _state.value.selecionadoId ?: return
        viewModelScope.launch {
            try {
                val file = organizer.baixarRelatorio(id)
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                val intent = Intent(Intent.ACTION_VIEW)
                    .setDataAndType(uri, "application/pdf")
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                context.startActivity(intent)
            } catch (error: ApiException) {
                _state.value = _state.value.copy(pdfError = error.texto)
            } catch (_: Exception) {
                _state.value = _state.value.copy(pdfError = texto(R.string.erro_abrir_pdf))
            }
        }
    }
}

data class ScannerUi(
    val eventoCarregado: Boolean = false,
    val eventoId: String? = null,
    val eventoNome: String? = null,
    val processando: Boolean = false,
    val resultado: ResultadoCheckin? = null,
    val detalhe: Texto? = null,
    val sucesso: CheckinResponse? = null,
    val pausado: Boolean = false,
)

class ScannerViewModel(private val organizer: OrganizerRepository) : ViewModel() {
    private val _state = MutableStateFlow(ScannerUi())
    val state: StateFlow<ScannerUi> = _state
    private var ultimoHash: String? = null

    init {
        viewModelScope.launch {
            organizer.eventoSelecionado().collect { id ->
                val nome = id?.let { selecionado ->
                    runCatching { organizer.eventos().find { it.id == selecionado }?.nome }.getOrNull()
                }
                _state.value = _state.value.copy(eventoCarregado = true, eventoId = id, eventoNome = nome)
            }
        }
    }

    fun ler(hash: String) {
        val limpo = hash.trim()
        if (_state.value.eventoId == null) return
        if (limpo.length < 10 || _state.value.processando || _state.value.pausado) return
        if (limpo == ultimoHash && _state.value.resultado != null) return
        ultimoHash = limpo
        viewModelScope.launch {
            _state.value = _state.value.copy(processando = true, pausado = true)
            try {
                val resposta = organizer.checkin(limpo)
                _state.value = _state.value.copy(
                    processando = false,
                    resultado = ResultadoCheckin.Valido,
                    sucesso = resposta,
                    detalhe = Texto.DoServidor(resposta.participanteNome),
                    pausado = true,
                )
            } catch (error: ApiException) {
                _state.value = _state.value.copy(
                    processando = false,
                    resultado = resultadoCheckin(error.httpStatus, error.detalheDoServidor),
                    detalhe = error.texto,
                    sucesso = null,
                    pausado = true,
                )
            }
        }
    }

    fun liberar() {
        ultimoHash = null
        _state.value = _state.value.copy(resultado = null, detalhe = null, sucesso = null, pausado = false, processando = false)
    }
}

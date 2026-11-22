package br.com.pampatickets.ui.agenda

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.pampatickets.data.AgendaDoCelular
import br.com.pampatickets.data.PreferenciasStore
import br.com.pampatickets.data.TicketRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Opção "colocar meus eventos na agenda" (tarefa I11), usada pelo convite
 * da aba Ingressos e pela chave da aba Conta. Ao ligar, já coloca na agenda
 * os ingressos que a pessoa tem; os próximos entram quando chegarem.
 */
class AgendaViewModel(
    private val agenda: AgendaDoCelular,
    private val preferencias: PreferenciasStore,
    private val tickets: TicketRepository,
) : ViewModel() {
    val automatica: StateFlow<Boolean> =
        preferencias.agendaAutomatica.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    // Começa como "dispensado" para o convite não piscar na tela antes de a preferência carregar.
    val conviteDispensado: StateFlow<Boolean> =
        preferencias.conviteDaAgendaDispensado.stateIn(viewModelScope, SharingStarted.Eagerly, true)

    /** Chame depois que a pessoa der a permissão da agenda. */
    fun ligar() {
        viewModelScope.launch {
            preferencias.salvarAgendaAutomatica(true)
            preferencias.dispensarConviteDaAgenda()
            agenda.sincronizar(tickets.observe().first())
        }
    }

    /** Desligar não apaga o que já está na agenda: só para de colocar os próximos. */
    fun desligar() {
        viewModelScope.launch { preferencias.salvarAgendaAutomatica(false) }
    }

    fun dispensarConvite() {
        viewModelScope.launch { preferencias.dispensarConviteDaAgenda() }
    }
}

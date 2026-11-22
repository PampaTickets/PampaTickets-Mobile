package br.com.pampatickets.ui.agenda

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.pampatickets.data.AgendaDoCelular
import br.com.pampatickets.data.PreferenciasStore
import br.com.pampatickets.data.TicketRepository
import br.com.pampatickets.domain.CompromissoNaAgenda
import br.com.pampatickets.domain.compromissoParaPerguntar
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Agenda do celular (tarefa I11). Duas responsabilidades:
 * - a pergunta "Colocar na agenda?" que aparece quando chega um ingresso novo;
 * - a chave da aba Conta, que coloca sem perguntar.
 */
class AgendaViewModel(
    private val agenda: AgendaDoCelular,
    private val preferencias: PreferenciasStore,
    private val tickets: TicketRepository,
) : ViewModel() {
    val automatica: StateFlow<Boolean> =
        preferencias.agendaAutomatica.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    /**
     * O evento sobre o qual perguntar agora, ou `null`. Recalcula sozinho
     * quando chega ingresso novo ou quando a pessoa responde. Com a opção
     * "sem perguntar" ligada, não pergunta: o app já coloca sozinho.
     */
    val pergunta: StateFlow<CompromissoNaAgenda?> =
        combine(
            tickets.observe(),
            preferencias.eventosNaAgenda,
            preferencias.eventosRecusadosNaAgenda,
            preferencias.agendaAutomatica,
        ) { ingressos, naAgenda, recusados, automatica ->
            if (automatica) null else compromissoParaPerguntar(ingressos, naAgenda, recusados)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Se o app já pode escrever na agenda; sem isso, o "Confirmar" pede a permissão antes. */
    fun temPermissao(): Boolean = agenda.temPermissao()

    /** A pessoa tocou em "Confirmar" e a permissão já foi dada. */
    fun confirmar(compromisso: CompromissoNaAgenda) {
        viewModelScope.launch {
            // Se a agenda recusar, não pergunta de novo sobre o mesmo evento.
            if (!agenda.adicionar(compromisso)) preferencias.marcarRecusadoNaAgenda(compromisso.chave)
        }
    }

    /** "Agora não", ou a permissão foi negada: não pergunta de novo sobre este evento. */
    fun recusar(compromisso: CompromissoNaAgenda) {
        viewModelScope.launch { preferencias.marcarRecusadoNaAgenda(compromisso.chave) }
    }

    /** Liga o "sem perguntar". Chame depois que a pessoa der a permissão. */
    fun ligar() {
        viewModelScope.launch {
            preferencias.salvarAgendaAutomatica(true)
            agenda.sincronizar(tickets.observe().first())
        }
    }

    /** Desligar não apaga o que já está na agenda: só volta a perguntar. */
    fun desligar() {
        viewModelScope.launch { preferencias.salvarAgendaAutomatica(false) }
    }
}

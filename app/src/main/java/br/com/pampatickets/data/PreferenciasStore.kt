package br.com.pampatickets.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import br.com.pampatickets.domain.PreferenciaDeTema
import br.com.pampatickets.domain.preferenciaDeTemaSalva
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.preferenciasDataStore by preferencesDataStore("pampa_preferencias")

/**
 * Preferências de quem usa o app, salvas só no aparelho: o tema e as
 * opções da agenda do celular (tarefa I11).
 *
 * Fica separado da sessão de propósito: sair da conta não deve trocar o tema.
 */
class PreferenciasStore(private val context: Context) {
    private val chaveDoTema = stringPreferencesKey("tema")
    private val chaveDaAgendaAutomatica = booleanPreferencesKey("agenda_automatica")
    private val chaveDosEventosRespondidos = stringSetPreferencesKey("eventos_recusados_na_agenda")
    private val chaveDosEventosNaAgenda = stringSetPreferencesKey("eventos_na_agenda")

    /** Tema escolhido. Emite de novo sempre que a pessoa troca. */
    val preferenciaDeTema: Flow<PreferenciaDeTema> =
        context.preferenciasDataStore.data.map { preferencias ->
            preferenciaDeTemaSalva(preferencias[chaveDoTema])
        }

    suspend fun salvarTema(preferencia: PreferenciaDeTema) {
        context.preferenciasDataStore.edit { preferencias ->
            preferencias[chaveDoTema] = preferencia.name
        }
    }

    /** Colocar os eventos na agenda sem perguntar. Começa desligado: só liga se a pessoa quiser. */
    val agendaAutomatica: Flow<Boolean> =
        context.preferenciasDataStore.data.map { it[chaveDaAgendaAutomatica] ?: false }

    suspend fun salvarAgendaAutomatica(ligada: Boolean) {
        context.preferenciasDataStore.edit { it[chaveDaAgendaAutomatica] = ligada }
    }

    /** Eventos em que a pessoa respondeu "Agora não": o app não pergunta de novo. */
    val eventosRecusadosNaAgenda: Flow<Set<String>> =
        context.preferenciasDataStore.data.map { it[chaveDosEventosRespondidos] ?: emptySet() }

    suspend fun marcarRecusadoNaAgenda(chave: String) {
        context.preferenciasDataStore.edit { preferencias ->
            preferencias[chaveDosEventosRespondidos] = (preferencias[chaveDosEventosRespondidos] ?: emptySet()) + chave
        }
    }

    /** Eventos que o app já colocou na agenda (ver `chaveNaAgenda`). */
    val eventosNaAgenda: Flow<Set<String>> =
        context.preferenciasDataStore.data.map { it[chaveDosEventosNaAgenda] ?: emptySet() }

    suspend fun marcarNaAgenda(chave: String) {
        context.preferenciasDataStore.edit { preferencias ->
            preferencias[chaveDosEventosNaAgenda] = (preferencias[chaveDosEventosNaAgenda] ?: emptySet()) + chave
        }
    }
}

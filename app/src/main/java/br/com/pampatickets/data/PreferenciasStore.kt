package br.com.pampatickets.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import br.com.pampatickets.domain.PreferenciaDeTema
import br.com.pampatickets.domain.preferenciaDeTemaSalva
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.preferenciasDataStore by preferencesDataStore("pampa_preferencias")

/**
 * Preferências de quem usa o app, salvas só no aparelho.
 * Hoje guarda apenas o tema (escuro, claro ou do sistema).
 *
 * Fica separado da sessão de propósito: sair da conta não deve trocar o tema.
 */
class PreferenciasStore(private val context: Context) {
    private val chaveDoTema = stringPreferencesKey("tema")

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
}

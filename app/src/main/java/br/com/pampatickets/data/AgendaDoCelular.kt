package br.com.pampatickets.data

import br.com.pampatickets.ui.resolver
import android.Manifest
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.CalendarContract
import android.provider.CalendarContract.Calendars
import android.provider.CalendarContract.Events
import android.provider.CalendarContract.Reminders
import androidx.core.content.ContextCompat
import br.com.pampatickets.domain.CompromissoNaAgenda
import br.com.pampatickets.domain.LEMBRETES_EM_MINUTOS
import br.com.pampatickets.domain.compromissosQueFaltam
import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Coloca os eventos dos ingressos na agenda do celular (tarefa I11).
 * Não usa a API do PampaTickets: fala direto com a agenda do Android
 * (Google Agenda ou a que o aparelho tiver), pelo `CalendarContract`.
 *
 * Três jeitos:
 * - perguntando: quando chega um ingresso novo, o app pergunta "Colocar na
 *   agenda?" e, ao confirmar, chama [adicionar];
 * - sem perguntar: com a opção da aba Conta ligada, [sincronizar] coloca
 *   todo ingresso novo sozinho;
 * - pelo botão do ingresso: [intentDeAdicionar] abre o app de agenda já
 *   preenchido. Esse jeito não precisa de permissão.
 */
class AgendaDoCelular(
    private val context: Context,
    private val preferencias: PreferenciasStore,
) {
    // Impede duas sincronizações ao mesmo tempo (ex.: a lista atualizou no
    // mesmo instante em que a pessoa ligou a opção), que duplicariam compromissos.
    private val umaSincronizacaoPorVez = Mutex()

    /** O Android só deixa ler e escrever na agenda com as duas permissões. */
    fun temPermissao(): Boolean =
        PERMISSOES_DA_AGENDA.all { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }

    /**
     * Coloca na agenda os eventos que ainda não estão lá. Não faz nada se a
     * opção está desligada ou se falta permissão. Devolve quantos colocou.
     */
    suspend fun sincronizar(ingressos: List<IngressoResponse>): Int = umaSincronizacaoPorVez.withLock {
        if (!preferencias.agendaAutomatica.first() || !temPermissao()) return 0
        val faltam = compromissosQueFaltam(ingressos, preferencias.eventosNaAgenda.first())
        faltam.count { compromisso -> colocarNaAgenda(compromisso) }
    }

    /**
     * Coloca um compromisso que a pessoa confirmou. Precisa da permissão.
     * Devolve `false` se não deu (sem permissão ou sem agenda no aparelho).
     */
    suspend fun adicionar(compromisso: CompromissoNaAgenda): Boolean = umaSincronizacaoPorVez.withLock {
        if (!temPermissao()) return false
        colocarNaAgenda(compromisso)
    }

    /** Insere na agenda principal e anota a chave, para não repetir. Chame dentro do Mutex. */
    private suspend fun colocarNaAgenda(compromisso: CompromissoNaAgenda): Boolean {
        if (compromisso.chave in preferencias.eventosNaAgenda.first()) return true
        val calendario = calendarioPrincipal() ?: return false
        if (!inserir(calendario, compromisso)) return false
        preferencias.marcarNaAgenda(compromisso.chave)
        return true
    }

    /**
     * A agenda onde o compromisso entra: a principal da conta (no Google
     * Agenda, a do e-mail da pessoa). Sem principal, a primeira em que dá para escrever.
     */
    private suspend fun calendarioPrincipal(): Long? = withContext(Dispatchers.IO) {
        val colunas = arrayOf(Calendars._ID, Calendars.IS_PRIMARY)
        val podeEscrever = "${Calendars.VISIBLE} = 1 AND ${Calendars.CALENDAR_ACCESS_LEVEL} >= ${Calendars.CAL_ACCESS_CONTRIBUTOR}"
        var primeiraQuePodeEscrever: Long? = null
        context.contentResolver.query(Calendars.CONTENT_URI, colunas, podeEscrever, null, null)?.use { linhas ->
            while (linhas.moveToNext()) {
                val id = linhas.getLong(0)
                if (linhas.getInt(1) == 1) return@withContext id
                if (primeiraQuePodeEscrever == null) primeiraQuePodeEscrever = id
            }
        }
        primeiraQuePodeEscrever
    }

    /** Cria o compromisso e os lembretes. Devolve `false` se a agenda recusar. */
    private suspend fun inserir(calendarioId: Long, compromisso: CompromissoNaAgenda): Boolean = withContext(Dispatchers.IO) {
        val dados = ContentValues().apply {
            put(Events.CALENDAR_ID, calendarioId)
            put(Events.TITLE, compromisso.titulo)
            put(Events.EVENT_LOCATION, compromisso.local)
            put(Events.DESCRIPTION, compromisso.descricao.resolver(context))
            put(Events.DTSTART, compromisso.inicio.toEpochMilli())
            put(Events.DTEND, compromisso.fim.toEpochMilli())
            put(Events.EVENT_TIMEZONE, ZoneId.systemDefault().id)
            put(Events.HAS_ALARM, 1)
        }
        val endereco = context.contentResolver.insert(Events.CONTENT_URI, dados) ?: return@withContext false
        val eventoId = ContentUris.parseId(endereco)
        LEMBRETES_EM_MINUTOS.forEach { minutos ->
            val lembrete = ContentValues().apply {
                put(Reminders.EVENT_ID, eventoId)
                put(Reminders.MINUTES, minutos)
                put(Reminders.METHOD, Reminders.METHOD_ALERT)
            }
            context.contentResolver.insert(Reminders.CONTENT_URI, lembrete)
        }
        true
    }

    companion object {
        val PERMISSOES_DA_AGENDA = arrayOf(Manifest.permission.READ_CALENDAR, Manifest.permission.WRITE_CALENDAR)

        /** Abre o app de agenda com o compromisso preenchido; a pessoa só confirma. */
        fun intentDeAdicionar(context: Context, compromisso: CompromissoNaAgenda): Intent =
            Intent(Intent.ACTION_INSERT, Events.CONTENT_URI)
                .putExtra(Events.TITLE, compromisso.titulo)
                .putExtra(Events.EVENT_LOCATION, compromisso.local)
                .putExtra(Events.DESCRIPTION, compromisso.descricao.resolver(context))
                .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, compromisso.inicio.toEpochMilli())
                .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, compromisso.fim.toEpochMilli())
    }
}

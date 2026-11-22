package br.com.pampatickets.domain

import br.com.pampatickets.R
import br.com.pampatickets.data.IngressoResponse
import br.com.pampatickets.data.StatusIngresso
import java.time.Duration
import java.time.Instant

// Regras de "colocar o evento na agenda do celular" (tarefa I11). Ficam
// fora do Android para poderem ser testadas (AgendaTest).

/**
 * O ingresso só traz o horário de início do evento. Para o compromisso na
 * agenda ter um fim, usamos uma duração padrão.
 */
val DURACAO_PADRAO_NA_AGENDA: Duration = Duration.ofHours(3)

/** Lembretes do compromisso: 1 dia antes e 2 horas antes. */
val LEMBRETES_EM_MINUTOS = listOf(24 * 60, 2 * 60)

/** O que vai para a agenda do celular. */
data class CompromissoNaAgenda(
    /** Identifica o evento, para não colocar o mesmo evento duas vezes. */
    val chave: String,
    val titulo: String,
    val inicio: Instant,
    val fim: Instant,
    val local: String,
    val descricao: Texto,
)

/**
 * O ingresso não traz o id do evento; nome + data de início identificam o
 * evento. Assim, quem compra 3 ingressos do mesmo evento ganha 1 compromisso só.
 */
fun chaveNaAgenda(ingresso: IngressoResponse): String = "${ingresso.eventoNome}|${ingresso.eventoDataInicio}"

/** Monta o compromisso a partir do ingresso. */
fun compromissoDoIngresso(ingresso: IngressoResponse): CompromissoNaAgenda {
    val inicio = parseDataApi(ingresso.eventoDataInicio)
    return CompromissoNaAgenda(
        chave = chaveNaAgenda(ingresso),
        titulo = ingresso.eventoNome,
        inicio = inicio,
        fim = inicio.plus(DURACAO_PADRAO_NA_AGENDA),
        local = ingresso.eventoLocal,
        descricao = texto(R.string.agenda_descricao_do_compromisso, ingresso.loteNome),
    )
}

/**
 * Só pergunta sobre ingresso que chegou há pouco (compra ou cortesia das
 * últimas 24 horas). Assim, quem já tinha ingressos antes desta versão do
 * app não recebe uma pergunta para cada ingresso antigo.
 */
val JANELA_DE_INGRESSO_NOVO: Duration = Duration.ofHours(24)

/**
 * O evento sobre o qual o app deve perguntar "Colocar na agenda?" agora, ou
 * `null` se não há o que perguntar. Um por vez: o primeiro ingresso novo que
 * ainda não está na agenda e sobre o qual a pessoa ainda não respondeu.
 *
 * @param jaRespondidos eventos em que a pessoa já tocou em "Agora não".
 */
fun compromissoParaPerguntar(
    ingressos: List<IngressoResponse>,
    jaNaAgenda: Set<String>,
    jaRespondidos: Set<String>,
    agora: Instant = Instant.now(),
): CompromissoNaAgenda? {
    val recemChegados = ingressos.filter { parseDataApi(it.emitidoEm).isAfter(agora.minus(JANELA_DE_INGRESSO_NOVO)) }
    return compromissosQueFaltam(recemChegados, jaNaAgenda + jaRespondidos, agora).firstOrNull()
}

/**
 * Compromissos que ainda faltam na agenda: só ingressos que valem, de
 * eventos que não começaram, e um por evento.
 *
 * @param jaNaAgenda chaves dos eventos que o app já colocou na agenda.
 */
fun compromissosQueFaltam(
    ingressos: List<IngressoResponse>,
    jaNaAgenda: Set<String>,
    agora: Instant = Instant.now(),
): List<CompromissoNaAgenda> =
    ingressos
        .filter { it.status == StatusIngresso.ATIVO }
        .filter { parseDataApi(it.eventoDataInicio).isAfter(agora) }
        .map { compromissoDoIngresso(it) }
        .distinctBy { it.chave }
        .filter { it.chave !in jaNaAgenda }

package br.com.pampatickets.domain

import br.com.pampatickets.data.EventoResponse
import br.com.pampatickets.data.IngressoResponse
import br.com.pampatickets.data.StatusIngresso
import br.com.pampatickets.data.StatusEvento
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit

// Regras das telas de início (tarefa I6): o que aparece em destaque, os
// filtros por período e os textos com o nome da pessoa. Ficam fora das
// telas para poderem ser testadas sem o Android (VitrineTest).

/** Filtros de período da tela Início. */
enum class PeriodoDoFiltro(val rotulo: String) {
    Todos("Todos"),
    Hoje("Hoje"),
    EstaSemana("Próximos 7 dias"),
    EsteMes("Este mês"),
}

/**
 * Quantos eventos aparecem no carrossel de destaques, no máximo. Com menos
 * eventos à venda, o carrossel mostra os que houver.
 */
const val QUANTIDADE_DE_DESTAQUES = 10

/**
 * Eventos do período escolhido, comparando pela data de início no fuso do
 * aparelho. "Próximos 7 dias" conta a partir de hoje.
 */
fun eventosDoPeriodo(
    eventos: List<EventoResponse>,
    periodo: PeriodoDoFiltro,
    agora: Instant = Instant.now(),
    zona: ZoneId = ZoneId.systemDefault(),
): List<EventoResponse> {
    val hoje = agora.atZone(zona).toLocalDate()
    return eventos.filter { evento ->
        val dia = parseDataApi(evento.dataInicio).atZone(zona).toLocalDate()
        when (periodo) {
            PeriodoDoFiltro.Todos -> true
            PeriodoDoFiltro.Hoje -> dia == hoje
            PeriodoDoFiltro.EstaSemana -> !dia.isBefore(hoje) && ChronoUnit.DAYS.between(hoje, dia) < 7
            PeriodoDoFiltro.EsteMes -> dia.year == hoje.year && dia.month == hoje.month
        }
    }
}

/**
 * Eventos do carrossel: os próximos que ainda não terminaram, do mais
 * próximo para o mais distante. A API ainda não diz quais vendem mais;
 * quando disser, dá para trocar esta regra por "Os mais vendidos" sem mexer na tela.
 */
fun eventosEmDestaque(eventos: List<EventoResponse>, agora: Instant = Instant.now()): List<EventoResponse> =
    eventos
        .filter { parseDataApi(it.dataFim).isAfter(agora) }
        .sortedBy { parseDataApi(it.dataInicio) }
        .take(QUANTIDADE_DE_DESTAQUES)

/** "1 evento" ou "10 eventos", para o título do carrossel. */
fun textoDaQuantidadeDeEventos(quantidade: Int): String =
    if (quantidade == 1) "1 evento" else "$quantidade eventos"

/** "IGOR ZANETTE" vira "Igor". Usado na saudação da tela Início. */
fun primeiroNome(nomeCompleto: String): String {
    val primeiro = nomeCompleto.trim().substringBefore(' ')
    return primeiro.lowercase().replaceFirstChar { it.uppercase() }
}

/** "Igor Zanette" vira "IZ". Usado no círculo do avatar. */
fun iniciais(nomeCompleto: String): String =
    nomeCompleto.trim().split(" ").filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }

/** Saudação do topo da tela Início, com ou sem login. */
fun saudacao(nomeCompleto: String?): String =
    if (nomeCompleto.isNullOrBlank()) "Seu próximo evento está aqui!"
    else "Ei, ${primeiroNome(nomeCompleto)}, seu próximo evento está aqui!"

/** Números do topo da tela de eventos do organizador. */
data class ResumoDosEventos(val publicados: Int, val rascunhos: Int, val encerrados: Int)

/** Conta os eventos do organizador por situação. Cancelado conta como encerrado. */
fun resumirEventos(eventos: List<EventoResponse>) = ResumoDosEventos(
    publicados = eventos.count { it.status == StatusEvento.PUBLICADO },
    rascunhos = eventos.count { it.status == StatusEvento.RASCUNHO },
    encerrados = eventos.count { it.status == StatusEvento.ENCERRADO || it.status == StatusEvento.CANCELADO },
)

/** "Sáb, 21 nov · 20:00": dia, data e hora de início, no fuso do aparelho. Usado nos cartões. */
fun formatarDiaEHora(valorDaApi: String, zona: ZoneId = ZoneId.systemDefault()): String =
    "${formatarDiaSemana(valorDaApi, zona)}, ${formatarDataCurta(valorDaApi, zona)} · ${formatarHora(valorDaApi, zona)}"

/** "20:00": hora de início no fuso do aparelho. */
fun formatarHora(valorDaApi: String, zona: ZoneId = ZoneId.systemDefault()): String {
    val hora = parseDataApi(valorDaApi).atZone(zona).toLocalTime()
    return "%02d:%02d".format(hora.hour, hora.minute)
}

/** Texto do preço no cartão: "Grátis", "A partir de R$ 50,00" ou nada, se a API não mandou o preço. */
fun textoDoPrecoMinimo(precoMinimo: Double?): String? = when {
    precoMinimo == null -> null
    precoMinimo == 0.0 -> "Grátis"
    else -> "A partir de ${formatarReaisSempre(precoMinimo)}"
}

/**
 * Ingresso vai para a aba "Encerrados" quando já foi usado ou cancelado,
 * ou quando o evento já começou. Os outros ficam em "Ativos".
 */
fun ingressoEncerrado(ingresso: IngressoResponse, agora: Instant = Instant.now()): Boolean {
    val eventoJaComecou = runCatching { parseDataApi(ingresso.eventoDataInicio).isBefore(agora) }.getOrDefault(false)
    return ingresso.status != StatusIngresso.ATIVO || eventoJaComecou
}

/**
 * Presença do evento em porcentagem: check-ins dividido por ingressos.
 * Calculada aqui a partir dos totais, sem depender de a API mandar a taxa
 * como fração (0,33) ou como porcentagem (33). Sem ingressos, mostra "0%".
 */
fun textoDaPresenca(totalIngressos: Int, totalCheckins: Int): String {
    if (totalIngressos == 0) return "0%"
    val porcentagem = totalCheckins * 100.0 / totalIngressos
    return "%.0f%%".format(porcentagem)
}

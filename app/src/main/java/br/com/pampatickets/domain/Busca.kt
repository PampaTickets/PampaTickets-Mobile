package br.com.pampatickets.domain

import androidx.annotation.StringRes
import br.com.pampatickets.R
import br.com.pampatickets.data.EventoResponse

// Regras da aba Buscar do participante (tarefa I9): texto, cidade e ordem,
// como os filtros da busca do site.

/** Ordens da lista de resultados. */
enum class OrdemDaBusca(@StringRes val rotulo: Int) { Data(R.string.ordem_data), Nome(R.string.ordem_nome) }

/**
 * Cidade do evento: o último trecho do local depois da vírgula, igual ao site
 * ("Parque Farroupilha, Porto Alegre" vira "Porto Alegre").
 */
fun cidadeDoLocal(local: String): String = local.substringAfterLast(",").trim()

/** Cidades que aparecem nos eventos, sem repetir e em ordem alfabética. */
fun cidadesDosEventos(eventos: List<EventoResponse>): List<String> =
    eventos.map { cidadeDoLocal(it.local) }.filter { it.isNotEmpty() }.distinct().sorted()

/**
 * Aplica os filtros da busca.
 *
 * @param cidade `null` quer dizer "todas as cidades".
 */
fun buscarEventos(eventos: List<EventoResponse>, texto: String, cidade: String?, ordem: OrdemDaBusca): List<EventoResponse> {
    val termo = texto.trim()
    val filtrados = eventos.filter { evento ->
        val combinaTexto = termo.isEmpty() || evento.nome.contains(termo, true) || evento.local.contains(termo, true)
        val combinaCidade = cidade == null || cidadeDoLocal(evento.local) == cidade
        combinaTexto && combinaCidade
    }
    return when (ordem) {
        OrdemDaBusca.Data -> filtrados.sortedBy { parseDataApi(it.dataInicio) }
        OrdemDaBusca.Nome -> filtrados.sortedBy { it.nome.lowercase() }
    }
}

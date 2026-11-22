package br.com.pampatickets.domain

import br.com.pampatickets.R
import br.com.pampatickets.data.IngressoOrganizadorResponse
import br.com.pampatickets.data.StatusIngresso

// Regras das telas de participantes e de cortesias do organizador (tarefa I9).

/** Números do topo da lista de participantes. */
data class ResumoDosParticipantes(val ingressos: Int, val entraram: Int, val faltamEntrar: Int)

/** Conta os ingressos válidos. Cancelados não entram na conta, como no relatório. */
fun resumirParticipantes(ingressos: List<IngressoOrganizadorResponse>): ResumoDosParticipantes {
    val validos = ingressos.filter { it.status != StatusIngresso.CANCELADO }
    val entraram = validos.count { it.status == StatusIngresso.UTILIZADO }
    return ResumoDosParticipantes(ingressos = validos.size, entraram = entraram, faltamEntrar = validos.size - entraram)
}

/** Busca por nome ou e-mail, sem diferenciar maiúsculas, como no site. Ordena por nome. */
fun filtrarParticipantes(ingressos: List<IngressoOrganizadorResponse>, busca: String): List<IngressoOrganizadorResponse> {
    val termo = busca.trim()
    val encontrados = if (termo.isEmpty()) {
        ingressos
    } else {
        ingressos.filter {
            it.participanteNome.contains(termo, ignoreCase = true) || it.participanteEmail.contains(termo, ignoreCase = true)
        }
    }
    return encontrados.sortedBy { it.participanteNome.lowercase() }
}

/** Confere o e-mail de quem vai ganhar a cortesia. Só o formato: se a conta existe, quem diz é o backend. */
fun problemaNaCortesia(email: String, loteId: String?): Texto? = when {
    loteId == null -> texto(R.string.erro_cortesia_lote)
    !emailValido(email) -> texto(R.string.erro_cortesia_email)
    else -> null
}

/** Formato simples: algo, arroba, algo, ponto, algo. */
fun emailValido(email: String): Boolean = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$").matches(email.trim())

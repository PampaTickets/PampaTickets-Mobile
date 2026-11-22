package br.com.pampatickets.domain

import java.time.Instant

enum class EstadoLote {
    AVenda,
    UltimasUnidades,
    Esgotado,
    AindaNaoAbriu,
    Encerrado,
}

fun estadoLote(
    ativo: Boolean,
    inicioVenda: Instant,
    fimVenda: Instant,
    disponivel: Int,
    total: Int,
    agora: Instant,
): EstadoLote {
    if (!ativo || agora.isAfter(fimVenda)) return EstadoLote.Encerrado
    if (agora.isBefore(inicioVenda)) return EstadoLote.AindaNaoAbriu
    if (disponivel <= 0) return EstadoLote.Esgotado
    val limite = maxOf(1, total / 10)
    if (disponivel <= limite) return EstadoLote.UltimasUnidades
    return EstadoLote.AVenda
}

fun lotePodeVender(estado: EstadoLote): Boolean =
    estado == EstadoLote.AVenda || estado == EstadoLote.UltimasUnidades

enum class ResultadoCheckin {
    Valido,
    JaUtilizado,
    IngressoCancelado,
    EventoCancelado,
    NaoEncontrado,
    Outro,
}

fun resultadoCheckin(httpStatus: Int, detalhe: String): ResultadoCheckin {
    val texto = detalhe.lowercase()
    return when {
        texto.contains("outro evento") -> ResultadoCheckin.Outro
        httpStatus == 404 || texto.contains("não encontrado") || texto.contains("nao encontrado") ->
            ResultadoCheckin.NaoEncontrado
        texto.contains("já utilizado") || texto.contains("ja utilizado") -> ResultadoCheckin.JaUtilizado
        texto.contains("ingresso cancelado") -> ResultadoCheckin.IngressoCancelado
        texto.contains("evento cancelado") -> ResultadoCheckin.EventoCancelado
        else -> ResultadoCheckin.Outro
    }
}

private val capas = listOf(
    listOf(0xFF0D2B30, 0xFF1F5A4A, 0xFFC9A13B),
    listOf(0xFF2A0A0A, 0xFF7A1F1F, 0xFFD4A437),
    listOf(0xFF1A0A0A, 0xFFC8102E, 0xFFFFD700),
    listOf(0xFF2A0A3E, 0xFFFF5E3A, 0xFFFFD700),
    listOf(0xFF0A3D2E, 0xFF1A8060),
    listOf(0xFF1A0A2E, 0xFF7C3AED, 0xFFEC4899),
    listOf(0xFF0A1929, 0xFF1565C0, 0xFF00BCD4),
    listOf(0xFF3E1A0A, 0xFFFF7043, 0xFFFFEB3B),
)

fun capaDoEvento(id: String): List<Long> {
    val indice = id.fold(0) { acc, c -> (acc * 31 + c.code) and 0x7fffffff } % capas.size
    return capas[indice]
}

/**
 * Tira a mensagem de erro da resposta do backend (campo "detail").
 * Devolve `null` quando não há mensagem; aí o app usa a dele (`erro_generico`).
 */
fun apiDetail(raw: String?): String? {
    if (raw.isNullOrBlank()) return null
    val detailKey = "\"detail\""
    val keyAt = raw.indexOf(detailKey)
    if (keyAt < 0) return null
    val after = raw.substring(keyAt + detailKey.length).dropWhile { it.isWhitespace() || it == ':' }
    if (after.startsWith("\"")) {
        val body = after.drop(1)
        val end = body.indexOf("\"")
        if (end >= 0) return body.substring(0, end).replace("\\\"", "\"")
    }
    val messages = Regex("\"msg\"\\s*:\\s*\"([^\"]*)\"").findAll(raw).map { it.groupValues[1] }.toList()
    if (messages.isNotEmpty()) return messages.joinToString("\n")
    return null
}

package br.com.pampatickets.domain

import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private val ptBr = Locale("pt", "BR")

fun formatarReais(valor: Double): String {
    if (valor == 0.0) return "Grátis"
    return NumberFormat.getCurrencyInstance(ptBr).format(valor)
}

fun formatarReaisSempre(valor: Double): String =
    NumberFormat.getCurrencyInstance(ptBr).format(valor)

fun parseDataApi(valor: String): Instant {
    val texto = valor.trim()
    runCatching { return Instant.parse(texto) }
    runCatching { return OffsetDateTime.parse(texto).toInstant() }
    runCatching { return ZonedDateTime.parse(texto).toInstant() }
    return LocalDateTime.parse(texto, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        .atZone(ZoneId.of("UTC"))
        .toInstant()
}

fun formatarDataCurta(valor: String, zona: ZoneId = ZoneId.systemDefault()): String {
    val data = parseDataApi(valor).atZone(zona)
    val mes = data.month.getDisplayName(TextStyle.SHORT, ptBr).trim('.').lowercase(ptBr)
    return "${data.dayOfMonth} $mes"
}

fun formatarDataLonga(valor: String, zona: ZoneId = ZoneId.systemDefault()): String {
    val data = parseDataApi(valor).atZone(zona)
    val mes = data.month.getDisplayName(TextStyle.FULL, ptBr)
    return "${data.dayOfMonth} de $mes de ${data.year}"
}

fun formatarDiaSemana(valor: String, zona: ZoneId = ZoneId.systemDefault()): String =
    parseDataApi(valor).atZone(zona).dayOfWeek
        .getDisplayName(TextStyle.SHORT, ptBr)
        .trim('.')
        .replaceFirstChar { if (it.isLowerCase()) it.titlecase(ptBr) else it.toString() }

fun somenteDigitos(valor: String): String = valor.filter { it.isDigit() }

fun mascararCpfCnpj(digitos: String): String {
    val d = somenteDigitos(digitos).take(14)
    return if (d.length <= 11) {
        buildString {
            d.forEachIndexed { index, c ->
                if (index == 3 || index == 6) append('.')
                if (index == 9) append('-')
                append(c)
            }
        }
    } else {
        buildString {
            d.forEachIndexed { index, c ->
                if (index == 2 || index == 5) append('.')
                if (index == 8) append('/')
                if (index == 12) append('-')
                append(c)
            }
        }
    }
}

/**
 * Mapeia a posição do cursor entre o texto cru (só dígitos) e o texto mascarado.
 * Funciona para qualquer máscara que só insere caracteres não numéricos e mantém os dígitos em ordem.
 */
fun posicaoNaMascara(mascarado: String, posicaoCrua: Int): Int {
    if (posicaoCrua <= 0) return 0
    var digitos = 0
    mascarado.forEachIndexed { index, c ->
        if (c.isDigit() && ++digitos == posicaoCrua) return index + 1
    }
    return mascarado.length
}

fun posicaoCrua(mascarado: String, posicaoNaMascara: Int): Int =
    mascarado.take(posicaoNaMascara.coerceIn(0, mascarado.length)).count { it.isDigit() }

fun mascararCelular(digitos: String): String {
    val d = somenteDigitos(digitos).take(11)
    return buildString {
        d.forEachIndexed { index, c ->
            if (index == 0) append('(')
            if (index == 2) append(") ")
            if (d.length > 10 && index == 7) append('-')
            if (d.length <= 10 && index == 6) append('-')
            append(c)
        }
    }
}

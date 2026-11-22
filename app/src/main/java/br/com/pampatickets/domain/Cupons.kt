package br.com.pampatickets.domain

import br.com.pampatickets.data.CupomCreate
import br.com.pampatickets.data.CupomResponse
import br.com.pampatickets.data.CupomUpdate
import br.com.pampatickets.data.TipoDesconto
import java.time.Instant
import java.time.ZoneId
import java.util.Locale

// Regras do formulário de cupom (tarefa I9). Os limites são os mesmos do
// backend: conferir aqui dá uma mensagem clara antes de enviar.

/** O que o organizador preencheu no formulário de cupom. Validade no formato "31/12/2026 23:59". */
data class CamposDoCupom(
    val codigo: String = "",
    val tipo: TipoDesconto = TipoDesconto.PERCENTUAL,
    val valor: String = "",
    // Vazio quer dizer "sem limite de usos".
    val limiteDeUsos: String = "",
    val validoAte: String = "",
    val ativo: Boolean = true,
)

/**
 * O código que o participante digita no checkout. Fica em maiúsculas e sem
 * espaços, para "promo 10" e "PROMO10" não virarem cupons diferentes.
 */
fun normalizarCodigoDoCupom(texto: String): String = texto.uppercase().filter { !it.isWhitespace() }

/** Diz o que impede o cupom de ser salvo, ou `null` se está tudo certo. */
fun problemaNoCupom(campos: CamposDoCupom, zona: ZoneId = ZoneId.systemDefault()): String? {
    val valor = lerPreco(campos.valor)
    val limite = campos.limiteDeUsos.trim()
    return when {
        normalizarCodigoDoCupom(campos.codigo).length !in 3..50 -> "O código precisa ter de 3 a 50 caracteres."
        valor == null || valor <= 0 -> "O desconto precisa ser maior que zero."
        campos.tipo == TipoDesconto.PERCENTUAL && valor > 100 -> "O desconto em porcentagem vai até 100%."
        limite.isNotEmpty() && (limite.toIntOrNull() ?: 0) < 1 -> "O limite de usos precisa ser de pelo menos 1, ou fique vazio."
        lerDataHora(campos.validoAte, zona) == null -> "Escolha até quando o cupom vale."
        else -> null
    }
}

/** Corpo para criar o cupom. Só chame depois de [problemaNoCupom] devolver `null`. */
fun montarCupomCreate(campos: CamposDoCupom, zona: ZoneId = ZoneId.systemDefault()) = CupomCreate(
    codigo = normalizarCodigoDoCupom(campos.codigo),
    tipoDesconto = campos.tipo,
    valorDesconto = requireNotNull(lerPreco(campos.valor)) { "Desconto inválido" },
    quantidadeMaxima = campos.limiteDeUsos.trim().toIntOrNull(),
    validoAte = requireNotNull(lerDataHora(campos.validoAte, zona)) { "Validade inválida" }.toString(),
    ativo = campos.ativo,
)

/** Corpo para editar o cupom. O código não vai: o backend não deixa trocar. */
fun montarCupomUpdate(campos: CamposDoCupom, zona: ZoneId = ZoneId.systemDefault()) = CupomUpdate(
    tipoDesconto = campos.tipo,
    valorDesconto = requireNotNull(lerPreco(campos.valor)) { "Desconto inválido" },
    quantidadeMaxima = campos.limiteDeUsos.trim().toIntOrNull(),
    validoAte = requireNotNull(lerDataHora(campos.validoAte, zona)) { "Validade inválida" }.toString(),
    ativo = campos.ativo,
)

/** Preenche o formulário de edição com o cupom atual. */
fun camposDoCupom(cupom: CupomResponse, zona: ZoneId = ZoneId.systemDefault()) = CamposDoCupom(
    codigo = cupom.codigo,
    tipo = cupom.tipoDesconto,
    // Valor no jeito brasileiro: 10.0 vira "10", 7.5 vira "7,50".
    valor = textoDoNumero(cupom.valorDesconto),
    limiteDeUsos = cupom.quantidadeMaxima?.toString().orEmpty(),
    validoAte = formatarDataHora(cupom.validoAte, zona),
    ativo = cupom.ativo,
)

/** "10%" ou "R$ 15,00", para mostrar na lista. */
fun textoDoDesconto(tipo: TipoDesconto, valor: Double): String = when (tipo) {
    TipoDesconto.PERCENTUAL -> "${textoDoNumero(valor)}%"
    TipoDesconto.VALOR_FIXO -> formatarReaisSempre(valor)
}

/** "3 de 100 usos" ou "3 usos" quando não há limite. */
fun textoDosUsos(usados: Int, limite: Int?): String =
    if (limite == null) "$usados ${if (usados == 1) "uso" else "usos"}" else "$usados de $limite usos"

/** Número inteiro sem casas ("10"); com fração, duas casas e vírgula ("7,50"). */
private fun textoDoNumero(valor: Double): String =
    if (valor % 1.0 == 0.0) valor.toLong().toString() else String.format(Locale.forLanguageTag("pt-BR"), "%.2f", valor)

/** Nome do tipo de desconto para os botões de escolha. */
fun nomeDoTipoDeDesconto(tipo: TipoDesconto): String = when (tipo) {
    TipoDesconto.PERCENTUAL -> "Porcentagem"
    TipoDesconto.VALOR_FIXO -> "Valor em R$"
}

/**
 * Situação do cupom para o selo da lista. Desligado vem primeiro porque é
 * escolha do organizador; depois o que o tempo e o uso fizeram com ele.
 */
fun seloDoCupom(cupom: CupomResponse, agora: Instant = Instant.now()): InfoDoSelo {
    val limite = cupom.quantidadeMaxima
    return when {
        !cupom.ativo -> InfoDoSelo("Desligado", TomDoSelo.Neutro)
        parseDataApi(cupom.validoAte).isBefore(agora) -> InfoDoSelo("Vencido", TomDoSelo.Negativo)
        limite != null && cupom.quantidadeUsada >= limite -> InfoDoSelo("Esgotado", TomDoSelo.Atencao)
        else -> InfoDoSelo("Ativo", TomDoSelo.Positivo)
    }
}

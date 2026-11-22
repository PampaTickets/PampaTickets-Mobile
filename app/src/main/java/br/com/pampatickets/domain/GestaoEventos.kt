package br.com.pampatickets.domain

import br.com.pampatickets.data.EventoFormularioRequest
import br.com.pampatickets.data.EventoResponse
import br.com.pampatickets.data.LoteCreate
import br.com.pampatickets.data.LoteResponse
import br.com.pampatickets.data.StatusEvento
import br.com.pampatickets.data.TipoLote
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle
import java.util.Locale

// Regras dos formulários de evento e de lote (tarefa I5). Ficam fora das
// telas para poderem ser testadas sem o Android (GestaoEventosTest).
//
// Os limites de tamanho são os mesmos do backend: conferir aqui dá uma
// mensagem clara antes de enviar, em vez de um erro genérico da API.

// "uuuu" e STRICT fazem o Java recusar datas que não existem, como 31/02.
private val formatoDataHora = DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm")
    .withResolverStyle(ResolverStyle.STRICT)

/**
 * O que o organizador preencheu no formulário de evento. Datas no formato "31/12/2026 20:00".
 *
 * `latitude` e `longitude` só existem quando o local foi escolhido na lista de
 * sugestões da busca de endereço; local digitado à mão fica sem coordenadas.
 */
data class CamposDoEvento(
    val nome: String = "",
    val descricao: String = "",
    val local: String = "",
    val enderecoCompleto: String = "",
    val inicio: String = "",
    val fim: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
)

/** O que o organizador digitou no formulário de lote. Preço como "50,00". */
data class CamposDoLote(
    val nome: String = "",
    val tipo: TipoLote = TipoLote.INTEIRA,
    val preco: String = "",
    val quantidade: String = "",
    val inicioVenda: String = "",
    val fimVenda: String = "",
)

/**
 * Junta o dia escolhido no calendário e a hora escolhida no relógio no texto
 * que o formulário guarda: dia 31/12/2026, 20h e 0min viram "31/12/2026 20:00".
 */
fun textoDaDataHora(dia: LocalDate, hora: Int, minuto: Int): String =
    LocalDateTime.of(dia, LocalTime.of(hora, minuto)).format(formatoDataHora)

/**
 * Lê o dia e a hora que já estão no campo, para o calendário e o relógio
 * abrirem neles. Devolve `null` com o campo vazio.
 */
fun dataHoraDoCampo(texto: String): LocalDateTime? =
    try {
        LocalDateTime.parse(texto.trim(), formatoDataHora)
    } catch (_: DateTimeParseException) {
        null
    }

// O calendário do Material trabalha com milissegundos da meia-noite em UTC,
// e não no fuso do aparelho. Usar UTC nas duas conversões evita que o dia
// escolhido "volte" um dia no Brasil (UTC-3).

/** Dia que a pessoa tocou no calendário. */
fun diaDoCalendario(milissegundos: Long): LocalDate =
    Instant.ofEpochMilli(milissegundos).atZone(ZoneOffset.UTC).toLocalDate()

/** O contrário de [diaDoCalendario]: o dia que o calendário deve abrir marcado. */
fun milissegundosDoCalendario(dia: LocalDate): Long =
    dia.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

/**
 * Lê "31/12/2026 20:00" no fuso do aparelho e devolve o instante exato,
 * ou `null` se a data estiver incompleta ou não existir.
 */
fun lerDataHora(texto: String, zona: ZoneId = ZoneId.systemDefault()): Instant? =
    try {
        LocalDateTime.parse(texto.trim(), formatoDataHora).atZone(zona).toInstant()
    } catch (_: DateTimeParseException) {
        null
    }

/** O contrário de [lerDataHora]: data da API (em UTC) mostrada no fuso do aparelho. */
fun formatarDataHora(valorDaApi: String, zona: ZoneId = ZoneId.systemDefault()): String =
    parseDataApi(valorDaApi).atZone(zona).format(formatoDataHora)

/** Aceita "50", "50,5", "50,50" e "1.250,00". Devolve `null` se não for um número. */
fun lerPreco(texto: String): Double? {
    val limpo = texto.trim().removePrefix("R$").trim()
    // Com vírgula, o ponto é separador de milhar (jeito brasileiro).
    val semMilhar = if (',' in limpo) limpo.replace(".", "") else limpo
    return semMilhar.replace(',', '.').toDoubleOrNull()
}

/** Diz o que impede o evento de ser salvo, ou `null` se está tudo certo. */
fun problemaNoEvento(campos: CamposDoEvento, zona: ZoneId = ZoneId.systemDefault()): String? {
    val inicio = lerDataHora(campos.inicio, zona)
    val fim = lerDataHora(campos.fim, zona)
    return when {
        campos.nome.trim().length !in 3..255 -> "O nome precisa ter de 3 a 255 caracteres."
        campos.local.trim().length !in 3..500 -> "O local precisa ter de 3 a 500 caracteres."
        campos.enderecoCompleto.trim().length > 500 -> "O endereço pode ter no máximo 500 caracteres."
        inicio == null -> "Data de início inválida. Use dia/mês/ano hora:minuto."
        fim == null -> "Data de fim inválida. Use dia/mês/ano hora:minuto."
        !fim.isAfter(inicio) -> "O fim do evento precisa ser depois do início."
        else -> null
    }
}

/** Diz o que impede o lote de ser salvo, ou `null` se está tudo certo. */
fun problemaNoLote(campos: CamposDoLote, zona: ZoneId = ZoneId.systemDefault()): String? {
    val preco = lerPreco(campos.preco)
    val quantidade = campos.quantidade.trim().toIntOrNull()
    val inicioVenda = lerDataHora(campos.inicioVenda, zona)
    val fimVenda = lerDataHora(campos.fimVenda, zona)
    return when {
        campos.nome.trim().length !in 2..255 -> "O nome do lote precisa ter de 2 a 255 caracteres."
        preco == null || preco < 0 -> "Preço inválido. Use 0 para ingresso grátis."
        quantidade == null || quantidade < 1 -> "A quantidade precisa ser de pelo menos 1 ingresso."
        inicioVenda == null -> "Início das vendas inválido. Use dia/mês/ano hora:minuto."
        fimVenda == null -> "Fim das vendas inválido. Use dia/mês/ano hora:minuto."
        !fimVenda.isAfter(inicioVenda) -> "O fim das vendas precisa ser depois do início."
        else -> null
    }
}

/**
 * Monta o corpo que vai para a API. Só chame depois de [problemaNoEvento]
 * devolver `null`: aqui as datas já são consideradas válidas.
 */
fun montarEventoRequest(campos: CamposDoEvento, zona: ZoneId = ZoneId.systemDefault()): EventoFormularioRequest {
    val inicio = requireNotNull(lerDataHora(campos.inicio, zona)) { "Data de início inválida" }
    val fim = requireNotNull(lerDataHora(campos.fim, zona)) { "Data de fim inválida" }
    return EventoFormularioRequest(
        nome = campos.nome.trim(),
        descricao = campos.descricao.trim(),
        dataInicio = inicio.toString(),
        dataFim = fim.toString(),
        local = campos.local.trim(),
        // Endereço em branco não é enviado.
        enderecoCompleto = campos.enderecoCompleto.trim().ifEmpty { null },
        latitude = campos.latitude,
        longitude = campos.longitude,
    )
}

/** Monta o corpo do novo lote. Só chame depois de [problemaNoLote] devolver `null`. */
fun montarLoteRequest(campos: CamposDoLote, zona: ZoneId = ZoneId.systemDefault()): LoteCreate {
    val inicioVenda = requireNotNull(lerDataHora(campos.inicioVenda, zona)) { "Início das vendas inválido" }
    val fimVenda = requireNotNull(lerDataHora(campos.fimVenda, zona)) { "Fim das vendas inválido" }
    return LoteCreate(
        nome = campos.nome.trim(),
        tipo = campos.tipo,
        preco = requireNotNull(lerPreco(campos.preco)) { "Preço inválido" },
        quantidadeTotal = campos.quantidade.trim().toInt(),
        dataInicioVenda = inicioVenda.toString(),
        dataFimVenda = fimVenda.toString(),
    )
}

/** Preenche o formulário de edição com os dados atuais do evento. */
fun camposDoEvento(evento: EventoResponse, zona: ZoneId = ZoneId.systemDefault()) = CamposDoEvento(
    nome = evento.nome,
    descricao = evento.descricao.orEmpty(),
    local = evento.local,
    enderecoCompleto = evento.enderecoCompleto.orEmpty(),
    inicio = formatarDataHora(evento.dataInicio, zona),
    fim = formatarDataHora(evento.dataFim, zona),
    latitude = evento.latitude,
    longitude = evento.longitude,
)

/** Preenche o formulário de edição com o lote atual (tarefa I9). Preço como "50,00". */
fun camposDoLote(lote: LoteResponse, zona: ZoneId = ZoneId.systemDefault()) = CamposDoLote(
    nome = lote.nome,
    tipo = lote.tipo,
    preco = String.format(Locale.forLanguageTag("pt-BR"), "%.2f", lote.preco),
    quantidade = lote.quantidadeTotal.toString(),
    inicioVenda = formatarDataHora(lote.dataInicioVenda, zona),
    fimVenda = formatarDataHora(lote.dataFimVenda, zona),
)

/** Parte vendida do lote, de 0 a 1, para a barra de progresso. */
fun fracaoVendida(vendidos: Int, total: Int): Float =
    if (total <= 0) 0f else (vendidos.toFloat() / total).coerceIn(0f, 1f)

/** Só evento publicado pode ser encerrado (regra do backend). */
fun podeEncerrar(status: StatusEvento): Boolean = status == StatusEvento.PUBLICADO

/** Só rascunho vira publicado. */
fun podePublicar(status: StatusEvento): Boolean = status == StatusEvento.RASCUNHO

/**
 * Rascunho ou publicado: ainda dá para editar, criar lotes e cancelar.
 * Evento encerrado ou cancelado fica só para consulta.
 */
fun eventoAindaAberto(status: StatusEvento): Boolean =
    status == StatusEvento.RASCUNHO || status == StatusEvento.PUBLICADO

/** Nome do tipo de lote para mostrar na tela. */
fun nomeDoTipoDeLote(tipo: TipoLote): String = when (tipo) {
    TipoLote.INTEIRA -> "Inteira"
    TipoLote.MEIA -> "Meia"
    TipoLote.PROMOCIONAL -> "Promocional"
}

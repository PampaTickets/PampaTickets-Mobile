package br.com.pampatickets.domain

// Regras da busca de endereço do formulário de evento (tarefa I7). Ficam fora
// da tela e do repositório para poderem ser testadas sem o Android (EnderecoTest).

/**
 * Um lugar sugerido pela busca de endereço.
 *
 * @property local nome curto, que aparece nos cartões do evento (ex.: "Parque Farroupilha, Porto Alegre").
 * @property enderecoCompleto o endereço inteiro, com rua, bairro, cidade e estado.
 */
data class SugestaoDeEndereco(
    val local: String,
    val enderecoCompleto: String,
    val latitude: Double,
    val longitude: Double,
)

/** Menos que isso quase sempre traz resultados sem relação com o que a pessoa quer. */
const val MINIMO_DE_LETRAS_PARA_BUSCAR = 3

/** O backend aceita no máximo 500 caracteres no local e no endereço. */
private const val TAMANHO_MAXIMO_DO_ENDERECO = 500

/**
 * Monta o nome curto do local. O endereço completo do OpenStreetMap é longo
 * demais para um cartão ("Parque Farroupilha, Rua ..., Bom Fim, Porto Alegre,
 * Rio Grande do Sul, 90000-000, Brasil"), então usamos o nome do lugar e a cidade.
 * Sem nome (um endereço de rua, por exemplo), usamos o primeiro trecho do endereço.
 */
fun nomeCurtoDoLocal(nomeDoLugar: String?, cidade: String?, enderecoCompleto: String): String {
    val nome = if (nomeDoLugar.isNullOrBlank()) enderecoCompleto.substringBefore(",").trim() else nomeDoLugar.trim()
    val partes = mutableListOf(nome)
    // A cidade só entra se for diferente do nome (ex.: buscar "Porto Alegre").
    if (!cidade.isNullOrBlank() && cidade != nome) partes.add(cidade.trim())
    return partes.joinToString(", ").take(TAMANHO_MAXIMO_DO_ENDERECO)
}

/** Monta a sugestão a partir dos campos que o OpenStreetMap devolve. */
fun sugestaoDeEndereco(
    nomeDoLugar: String?,
    cidade: String?,
    enderecoCompleto: String,
    latitude: Double,
    longitude: Double,
) = SugestaoDeEndereco(
    local = nomeCurtoDoLocal(nomeDoLugar, cidade, enderecoCompleto),
    enderecoCompleto = enderecoCompleto.take(TAMANHO_MAXIMO_DO_ENDERECO),
    latitude = latitude,
    longitude = longitude,
)

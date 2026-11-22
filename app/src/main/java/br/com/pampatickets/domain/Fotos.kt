package br.com.pampatickets.domain

import br.com.pampatickets.R

// Regras das fotos do evento. Os limites são os mesmos do backend
// (app/core/config.py): conferir aqui evita enviar um arquivo que a API
// vai recusar e dá uma mensagem mais clara para o organizador.

/** Tipos de imagem que o backend aceita. */
val TIPOS_DE_FOTO_ACEITOS = listOf("image/jpeg", "image/png", "image/webp")

/** Tamanho máximo de cada foto, em megabytes. */
const val TAMANHO_MAXIMO_DA_FOTO_EM_MB = 10

/**
 * Diz o que impede uma foto de ser enviada.
 * Devolve a mensagem para mostrar ao usuário, ou `null` se a foto pode ser enviada.
 */
fun problemaNaFoto(tipoDoArquivo: String?, tamanhoEmBytes: Long): Texto? {
    if (tipoDoArquivo !in TIPOS_DE_FOTO_ACEITOS) {
        return texto(R.string.erro_foto_formato)
    }
    val tamanhoMaximoEmBytes = TAMANHO_MAXIMO_DA_FOTO_EM_MB * 1024L * 1024L
    if (tamanhoEmBytes > tamanhoMaximoEmBytes) {
        return texto(R.string.erro_foto_tamanho, TAMANHO_MAXIMO_DA_FOTO_EM_MB)
    }
    return null
}

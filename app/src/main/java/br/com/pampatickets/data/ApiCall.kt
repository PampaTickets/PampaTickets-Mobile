package br.com.pampatickets.data

import br.com.pampatickets.R
import br.com.pampatickets.domain.Texto
import br.com.pampatickets.domain.texto
import br.com.pampatickets.domain.apiDetail
import java.io.IOException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

/**
 * Erro ao falar com a API. O [texto] é o que a tela mostra: a mensagem do
 * backend, quando ele mandou uma, ou uma frase do strings.xml.
 */
class ApiException(val httpStatus: Int, val texto: Texto) : Exception(texto.toString()) {
    /** A mensagem do backend, ou vazio. Usada para reconhecer o tipo de erro do check-in. */
    val detalheDoServidor: String get() = (texto as? Texto.DoServidor)?.frase.orEmpty()
}

suspend fun <T> ioApi(block: suspend () -> T): T {
    try {
        return block()
    } catch (error: ApiException) {
        throw error
    } catch (error: HttpException) {
        val detalhe = apiDetail(error.response()?.errorBody()?.string())
        val texto = if (detalhe != null) Texto.DoServidor(detalhe) else texto(R.string.erro_generico)
        throw ApiException(error.code(), texto)
    } catch (_: IOException) {
        throw ApiException(0, texto(R.string.erro_sem_conexao))
    } catch (_: SerializationException) {
        throw ApiException(0, texto(R.string.erro_resposta_inesperada))
    }
}

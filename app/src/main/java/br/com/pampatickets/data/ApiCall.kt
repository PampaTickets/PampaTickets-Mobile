package br.com.pampatickets.data

import br.com.pampatickets.domain.apiDetail
import java.io.IOException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

class ApiException(val httpStatus: Int, message: String) : Exception(message)

suspend fun <T> ioApi(block: suspend () -> T): T {
    try {
        return block()
    } catch (error: ApiException) {
        throw error
    } catch (error: HttpException) {
        throw ApiException(error.code(), apiDetail(error.response()?.errorBody()?.string()))
    } catch (_: IOException) {
        throw ApiException(0, "Sem conexão.")
    } catch (_: SerializationException) {
        throw ApiException(0, "Resposta inesperada do servidor.")
    }
}

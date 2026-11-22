package br.com.pampatickets.data

import br.com.pampatickets.domain.SugestaoDeEndereco
import br.com.pampatickets.domain.sugestaoDeEndereco
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Busca de endereço do formulário de evento (tarefa I7), igual à do site.
 *
 * Usa o Nominatim, a busca do OpenStreetMap: é gratuita e não precisa de chave.
 * Não é a API do PampaTickets: o backend só recebe o resultado (local,
 * endereço completo, latitude e longitude), em campos que ele já aceitava.
 *
 * Regras de uso do Nominatim: no máximo uma busca por segundo (o ViewModel
 * espera a pessoa parar de digitar) e um User-Agent que identifique o app.
 */
class EnderecoRepository(private val api: NominatimApi) {
    /**
     * Até 5 lugares no Brasil parecidos com [texto]. Se a busca falhar (sem
     * internet, serviço fora do ar), devolve lista vazia: o organizador ainda
     * pode digitar o local à mão, então a falha não deve travar o formulário.
     */
    suspend fun buscar(texto: String): List<SugestaoDeEndereco> =
        try {
            api.buscar(texto).map { lugar -> lugar.paraSugestao() }
        } catch (_: IOException) {
            emptyList()
        } catch (_: HttpException) {
            emptyList()
        } catch (_: SerializationException) {
            emptyList()
        }
}

/** Rota de busca do Nominatim. Os parâmetros fixos (formato, país, idioma) já vão no caminho. */
interface NominatimApi {
    @GET("search?format=jsonv2&addressdetails=1&limit=5&countrycodes=br&accept-language=pt-BR")
    suspend fun buscar(@Query("q") texto: String): List<LugarNominatim>
}

/** Um resultado do Nominatim. Ele manda latitude e longitude como texto. */
@Serializable
data class LugarNominatim(
    @SerialName("display_name") val enderecoCompleto: String,
    @SerialName("name") val nomeDoLugar: String? = null,
    @SerialName("lat") val latitude: String,
    @SerialName("lon") val longitude: String,
    @SerialName("address") val partesDoEndereco: PartesDoEndereco? = null,
) {
    fun paraSugestao() = sugestaoDeEndereco(
        nomeDoLugar = nomeDoLugar,
        cidade = partesDoEndereco?.cidade(),
        enderecoCompleto = enderecoCompleto,
        latitude = latitude.toDouble(),
        longitude = longitude.toDouble(),
    )
}

/** Partes do endereço. Conforme o tamanho do lugar, a cidade vem num campo diferente. */
@Serializable
data class PartesDoEndereco(
    val city: String? = null,
    val town: String? = null,
    val village: String? = null,
    val municipality: String? = null,
) {
    fun cidade(): String? = city ?: town ?: village ?: municipality
}

/** Cria o acesso ao Nominatim, separado do cliente da nossa API (sem token de login). */
fun criarNominatimApi(): NominatimApi {
    val cliente = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            // O Nominatim recusa pedidos sem um User-Agent que identifique o app.
            val pedido = chain.request().newBuilder()
                .header("User-Agent", "PampaTickets-Android/1.0")
                .build()
            chain.proceed(pedido)
        }
        .build()
    return Retrofit.Builder()
        .baseUrl("https://nominatim.openstreetmap.org/")
        .client(cliente)
        .addConverterFactory(PampaJson.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(NominatimApi::class.java)
}

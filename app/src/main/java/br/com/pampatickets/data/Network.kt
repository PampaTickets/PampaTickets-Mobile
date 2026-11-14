package br.com.pampatickets.data

import br.com.pampatickets.BuildConfig
import java.io.IOException
import java.util.concurrent.TimeUnit
import okhttp3.Authenticator
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

fun createApis(session: SessionStore, baseUrl: String): Pair<PampaApi, RefreshApi> {
    val json = PampaJson
    val contentType = "application/json".toMediaType()
    val logging = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BASIC
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
        redactHeader("Authorization")
    }
    val bare = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(logging)
        .build()
    val refreshApi = retrofit(bare, baseUrl, json, contentType).create(RefreshApi::class.java)
    val authed = bare.newBuilder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
            session.token()?.let { request.header("Authorization", "Bearer $it") }
            chain.proceed(request.build())
        }
        .authenticator(TokenAuthenticator(session, refreshApi))
        .build()
    val api = retrofit(authed, baseUrl, json, contentType).create(PampaApi::class.java)
    return api to refreshApi
}

private fun retrofit(
    client: OkHttpClient,
    baseUrl: String,
    json: kotlinx.serialization.json.Json,
    contentType: okhttp3.MediaType,
): Retrofit = Retrofit.Builder()
    .baseUrl(if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/")
    .client(client)
    .addConverterFactory(json.asConverterFactory(contentType))
    .build()

private class TokenAuthenticator(
    private val session: SessionStore,
    private val refreshApi: RefreshApi,
) : Authenticator {
    override fun authenticate(route: Route?, response: Response): Request? {
        if (responseCount(response) >= 2) return null
        val failedToken = response.request.header("Authorization")
            ?.removePrefix("Bearer")
            ?.trim()
        synchronized(this) {
            val current = session.token()
            if (current != null && failedToken != null && current != failedToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $current")
                    .build()
            }
            val token = current ?: return null
            try {
                val refresh = refreshApi.refresh("Bearer $token").execute()
                if (refresh.code() == 401 || refresh.code() == 403) {
                    session.clearBlocking()
                    return null
                }
                val body = refresh.body()
                if (!refresh.isSuccessful || body == null) return null
                session.saveBlocking(body.accessToken, body.usuario)
                return response.request.newBuilder()
                    .header("Authorization", "Bearer ${body.accessToken}")
                    .build()
            } catch (_: IOException) {
                return null
            }
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count += 1
            prior = prior.priorResponse
        }
        return count
    }
}

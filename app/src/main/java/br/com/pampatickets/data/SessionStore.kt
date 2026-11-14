package br.com.pampatickets.data

import android.content.Context
import android.util.Base64
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

private val Context.sessionDataStore by preferencesDataStore("pampa_session")

class SessionStore(context: Context) {
    private val appContext = context.applicationContext
    private val aead: Aead
    private val tokenKey = stringPreferencesKey("access_token")
    private val userKey = stringPreferencesKey("usuario")
    private val cachedToken = AtomicReference<String?>(null)
    private val userState = MutableStateFlow<UsuarioResponse?>(null)
    var onCleared: suspend () -> Unit = {}

    val usuario: StateFlow<UsuarioResponse?> = userState

    init {
        val handle = AndroidKeysetManager.Builder()
            .withSharedPref(appContext, "pampa_keyset", "pampa_keyset_prefs")
            .withKeyTemplate(KeyTemplates.get("AES256_GCM"))
            .withMasterKeyUri("android-keystore://pampa_master_key")
            .build()
            .keysetHandle
        aead = handle.getPrimitive(RegistryConfiguration.get(), Aead::class.java)
    }

    fun token(): String? = cachedToken.get()

    suspend fun load() {
        val prefs = appContext.sessionDataStore.data.first()
        val token = prefs[tokenKey]?.let { open(it, "access") }
        val user = prefs[userKey]?.let { open(it, "user") }?.let {
            runCatching { PampaJson.decodeFromString(UsuarioResponse.serializer(), it) }.getOrNull()
        }
        cachedToken.set(token)
        userState.value = if (token.isNullOrBlank()) null else user
    }

    suspend fun save(token: String, usuario: UsuarioResponse) {
        cachedToken.set(token)
        userState.value = usuario
        appContext.sessionDataStore.edit { prefs ->
            prefs[tokenKey] = seal(token, "access")
            prefs[userKey] = seal(PampaJson.encodeToString(UsuarioResponse.serializer(), usuario), "user")
        }
    }

    fun saveBlocking(token: String, usuario: UsuarioResponse) {
        runBlocking { save(token, usuario) }
    }

    suspend fun clear() {
        cachedToken.set(null)
        userState.value = null
        appContext.sessionDataStore.edit { it.clear() }
        onCleared()
    }

    fun clearBlocking() {
        runBlocking { clear() }
    }

    private fun seal(plain: String, associated: String): String {
        val cipher = aead.encrypt(plain.toByteArray(Charsets.UTF_8), associated.toByteArray())
        return Base64.encodeToString(cipher, Base64.NO_WRAP)
    }

    private fun open(encoded: String, associated: String): String? = runCatching {
        val cipher = Base64.decode(encoded, Base64.NO_WRAP)
        val plain = aead.decrypt(cipher, associated.toByteArray())
        String(plain, Charsets.UTF_8)
    }.getOrNull()
}

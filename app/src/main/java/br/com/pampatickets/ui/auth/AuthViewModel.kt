package br.com.pampatickets.ui.auth

import br.com.pampatickets.domain.Texto
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.pampatickets.data.ApiException
import br.com.pampatickets.data.AuthRepository
import br.com.pampatickets.data.CadastroRequest
import br.com.pampatickets.data.PerfilUsuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class AuthUi(val loading: Boolean = false, val error: Texto? = null, val info: Texto? = null)

class AuthViewModel(private val auth: AuthRepository) : ViewModel() {
    var pendingEmail: String = ""
    var pendingToken: String = ""
    private val _state = MutableStateFlow(AuthUi())
    val state: StateFlow<AuthUi> = _state

    fun clearMessages() {
        _state.value = _state.value.copy(error = null, info = null)
    }

    fun login(email: String, senha: String) = launch { auth.login(email, senha) }

    fun cadastrar(
        nome: String,
        email: String,
        cpfCnpj: String,
        celular: String,
        senha: String,
        perfil: PerfilUsuario,
        onOk: () -> Unit,
    ) = launchThen(onOk) {
        auth.cadastrar(CadastroRequest(nome.trim(), email.trim(), cpfCnpj, celular, senha, perfil))
    }

    fun confirmar(email: String, codigo: String, onOk: () -> Unit) = launchThen(onOk) {
        auth.confirmarEmail(email, codigo)
    }

    fun reenviar(email: String) {
        viewModelScope.launch {
            _state.value = AuthUi(loading = true)
            try {
                val mensagem = auth.reenviar(email)
                _state.value = AuthUi(info = Texto.DoServidor(mensagem))
            } catch (error: ApiException) {
                _state.value = AuthUi(error = error.texto)
            }
        }
    }

    fun solicitarRecuperacao(email: String, onOk: () -> Unit) = launchThen(onOk) {
        auth.solicitarRecuperacao(email)
    }

    fun validarCodigo(email: String, codigo: String, onToken: (String) -> Unit) = launchThen({ }) {
        onToken(auth.validarCodigo(email, codigo))
    }

    fun redefinir(email: String, token: String, senha: String, onOk: () -> Unit) = launchThen(onOk) {
        auth.redefinirSenha(email, token, senha)
    }

    private fun launch(block: suspend () -> Unit) {
        viewModelScope.launch {
            _state.value = AuthUi(loading = true)
            try {
                block()
                _state.value = AuthUi()
            } catch (error: ApiException) {
                _state.value = AuthUi(error = error.texto)
            }
        }
    }

    private fun launchThen(onOk: () -> Unit, block: suspend () -> Unit) {
        viewModelScope.launch {
            _state.value = AuthUi(loading = true)
            try {
                block()
                _state.value = AuthUi()
                onOk()
            } catch (error: ApiException) {
                _state.value = AuthUi(error = error.texto)
            }
        }
    }
}

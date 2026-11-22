package br.com.pampatickets

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import br.com.pampatickets.ui.abertura.AberturaScreen
import br.com.pampatickets.ui.abertura.DURACAO_MINIMA_DA_ABERTURA_MS
import kotlinx.coroutines.delay
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.pampatickets.data.PerfilUsuario
import br.com.pampatickets.data.SessionStore
import br.com.pampatickets.data.UsuarioResponse
import br.com.pampatickets.domain.PreferenciaDeTema
import br.com.pampatickets.domain.usarTemaEscuro
import br.com.pampatickets.ui.organizador.OrganizadorNav
import br.com.pampatickets.ui.participante.ParticipanteNav
import br.com.pampatickets.ui.theme.PampaTicketsTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as PampaApplication).container
        setContent {
            val vm: GateViewModel = viewModel(factory = factory { GateViewModel(container.session) })
            val gate by vm.gate.collectAsState()
            // O tema vale para o app todo, participante e organizador (como no site).
            val preferenciaDeTema by container.preferencias.preferenciaDeTema
                .collectAsState(initial = PreferenciaDeTema.Escuro)
            val temaEscuro = usarTemaEscuro(preferenciaDeTema, isSystemInDarkTheme())
            // A abertura fica um tempo mínimo na tela, mesmo se a sessão carregar antes.
            // rememberSaveable: ao girar a tela, a abertura não aparece de novo.
            var aberturaTerminou by rememberSaveable { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                delay(DURACAO_MINIMA_DA_ABERTURA_MS)
                aberturaTerminou = true
            }
            PampaTicketsTheme(escuro = temaEscuro) {
                val atual = gate
                when {
                    // A abertura usa a arte escura da marca, então fica sempre no tema escuro.
                    atual == Gate.Carregando || !aberturaTerminou -> PampaTicketsTheme(escuro = true) { AberturaScreen() }
                    atual is Gate.Publico -> ParticipanteNav(container, atual.usuario)
                    atual is Gate.Organizador -> OrganizadorNav(container)
                }
            }
        }
    }
}

sealed interface Gate {
    data object Carregando : Gate
    data class Publico(val usuario: UsuarioResponse?) : Gate
    data class Organizador(val usuario: UsuarioResponse) : Gate
}

class GateViewModel(session: SessionStore) : ViewModel() {
    private val _gate = MutableStateFlow<Gate>(Gate.Carregando)
    val gate: StateFlow<Gate> = _gate

    init {
        viewModelScope.launch {
            session.load()
            session.usuario.collect { usuario ->
                _gate.value = when {
                    usuario == null -> Gate.Publico(null)
                    usuario.perfil == PerfilUsuario.ORGANIZADOR -> Gate.Organizador(usuario)
                    else -> Gate.Publico(usuario)
                }
            }
        }
    }
}

package br.com.pampatickets

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.pampatickets.data.PerfilUsuario
import br.com.pampatickets.data.SessionStore
import br.com.pampatickets.data.UsuarioResponse
import br.com.pampatickets.domain.PreferenciaDeTema
import br.com.pampatickets.domain.usarTemaEscuro
import br.com.pampatickets.ui.FundoMarca
import br.com.pampatickets.ui.PampaLogo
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
            PampaTicketsTheme(escuro = temaEscuro) {
                when (val atual = gate) {
                    // A abertura usa a arte escura da marca, então fica sempre no tema escuro.
                    Gate.Carregando -> PampaTicketsTheme(escuro = true) { Splash() }
                    is Gate.Publico -> ParticipanteNav(container, atual.usuario)
                    is Gate.Organizador -> OrganizadorNav(container)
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

@Composable
private fun Splash() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        FundoMarca()
        PampaLogo(altura = 44.dp)
    }
}

package br.com.pampatickets

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.pampatickets.data.PerfilUsuario
import br.com.pampatickets.data.SessionStore
import br.com.pampatickets.data.UsuarioResponse
import br.com.pampatickets.ui.CoxilhaBackdrop
import br.com.pampatickets.ui.auth.AuthNav
import br.com.pampatickets.ui.organizador.OrganizadorNav
import br.com.pampatickets.ui.participante.ParticipanteNav
import br.com.pampatickets.ui.theme.PampaTicketsTheme
import br.com.pampatickets.ui.theme.PersonaTheme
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
            when (val atual = gate) {
                Gate.Loading -> PampaTicketsTheme(PersonaTheme.Marca) { Splash() }
                Gate.Out -> PampaTicketsTheme(PersonaTheme.Marca) { AuthNav(container) }
                is Gate.In -> {
                    if (atual.usuario.perfil == PerfilUsuario.ORGANIZADOR) {
                        OrganizadorNav(container)
                    } else {
                        PampaTicketsTheme(PersonaTheme.Participante) { ParticipanteNav(container) }
                    }
                }
            }
        }
    }
}

sealed interface Gate {
    data object Loading : Gate
    data object Out : Gate
    data class In(val usuario: UsuarioResponse) : Gate
}

class GateViewModel(session: SessionStore) : ViewModel() {
    private val _gate = MutableStateFlow<Gate>(Gate.Loading)
    val gate: StateFlow<Gate> = _gate

    init {
        viewModelScope.launch {
            session.load()
            session.usuario.collect { usuario ->
                _gate.value = if (usuario == null) Gate.Out else Gate.In(usuario)
            }
        }
    }
}

@Composable
private fun Splash() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CoxilhaBackdrop()
        Text("pampa tickets")
    }
}

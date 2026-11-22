package br.com.pampatickets

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import br.com.pampatickets.data.AuthRepository
import br.com.pampatickets.data.CatalogRepository
import br.com.pampatickets.data.EnderecoRepository
import br.com.pampatickets.data.criarNominatimApi
import br.com.pampatickets.data.FotosRepository
import br.com.pampatickets.data.GestaoEventosRepository
import br.com.pampatickets.data.OrderRepository
import br.com.pampatickets.data.OrganizerRepository
import br.com.pampatickets.data.PampaDatabase
import br.com.pampatickets.data.PreferenciasStore
import br.com.pampatickets.data.SessionStore
import br.com.pampatickets.data.TicketRepository
import br.com.pampatickets.data.createApis
import br.com.pampatickets.ui.auth.AuthViewModel
import br.com.pampatickets.ui.eventos.EventoFormularioViewModel
import br.com.pampatickets.ui.eventos.GerenciarEventoViewModel
import br.com.pampatickets.ui.eventos.LoteFormularioViewModel
import br.com.pampatickets.ui.fotos.FotosOrganizadorViewModel
import br.com.pampatickets.ui.organizador.OrganizadorViewModel
import br.com.pampatickets.ui.organizador.ScannerViewModel
import br.com.pampatickets.ui.participante.CatalogoViewModel
import br.com.pampatickets.ui.participante.CheckoutViewModel
import br.com.pampatickets.ui.participante.EventoViewModel
import br.com.pampatickets.ui.participante.IngressosViewModel
import br.com.pampatickets.ui.participante.PagamentoViewModel
import br.com.pampatickets.ui.participante.PerfilViewModel
import com.google.crypto.tink.aead.AeadConfig

class PampaApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        AeadConfig.register()
        container = AppContainer(this)
    }
}

class CartDraft {
    @Volatile var eventoId: String? = null
    @Volatile var quantidades: Map<String, Int> = emptyMap()
}

class AppContainer(app: Application) {
    val session = SessionStore(app)
    private val database = PampaDatabase.create(app)
    private val apis = createApis(session, BuildConfig.API_BASE_URL)
    val api = apis.first
    val catalog = CatalogRepository(api)
    val orders = OrderRepository(api)
    val tickets = TicketRepository(api, database.ingressoDao())
    val auth = AuthRepository(api, session)
    val organizer = OrganizerRepository(api, app)
    val fotos = FotosRepository(api, app)
    val gestaoEventos = GestaoEventosRepository(api)
    val enderecos = EnderecoRepository(criarNominatimApi())
    val preferencias = PreferenciasStore(app)
    val cart = CartDraft()

    init {
        session.onCleared = { tickets.clear() }
    }

    val authFactory = factory { AuthViewModel(auth) }
    val catalogoFactory = factory { CatalogoViewModel(catalog) }
    val ingressosFactory = factory { IngressosViewModel(tickets, orders) }
    val perfilFactory = factory { PerfilViewModel(auth, session, preferencias) }
    val organizadorFactory = factory { OrganizadorViewModel(organizer) }
    val scannerFactory = factory { ScannerViewModel(organizer) }

    fun eventoFactory(id: String) = factory { EventoViewModel(catalog, id) }

    fun checkoutFactory(eventoId: String) = factory {
        val quantidades = if (cart.eventoId == eventoId) cart.quantidades else emptyMap()
        CheckoutViewModel(catalog, orders, session, eventoId, quantidades)
    }

    fun pagamentoFactory(pedidoId: String) = factory { PagamentoViewModel(orders, pedidoId) }

    fun fotosOrganizadorFactory(eventoId: String) = factory { FotosOrganizadorViewModel(fotos, eventoId) }

    // Gestão de eventos pelo organizador (tarefa I5).
    fun eventoFormularioFactory(eventoId: String?) = factory { EventoFormularioViewModel(gestaoEventos, enderecos, eventoId) }

    fun gerenciarEventoFactory(eventoId: String) = factory { GerenciarEventoViewModel(gestaoEventos, eventoId) }

    fun loteFormularioFactory(eventoId: String) = factory { LoteFormularioViewModel(gestaoEventos, eventoId) }
}

fun <T : ViewModel> factory(create: () -> T): ViewModelProvider.Factory =
    object : ViewModelProvider.Factory {
        override fun <VM : ViewModel> create(modelClass: Class<VM>): VM {
            @Suppress("UNCHECKED_CAST")
            return create() as VM
        }
    }

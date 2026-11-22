package br.com.pampatickets

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import br.com.pampatickets.data.AgendaDoCelular
import br.com.pampatickets.data.AuthRepository
import br.com.pampatickets.data.CatalogRepository
import br.com.pampatickets.data.CortesiasRepository
import br.com.pampatickets.data.CuponsRepository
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
import br.com.pampatickets.ui.fotos.FotosParticipanteViewModel
import br.com.pampatickets.ui.organizador.OrganizadorViewModel
import br.com.pampatickets.ui.organizador.ScannerViewModel
import br.com.pampatickets.ui.agenda.AgendaViewModel
import br.com.pampatickets.ui.promocoes.CortesiasViewModel
import br.com.pampatickets.ui.promocoes.CupomFormularioViewModel
import br.com.pampatickets.ui.promocoes.CuponsViewModel
import br.com.pampatickets.ui.participantes.ParticipantesViewModel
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
    val cupons = CuponsRepository(api)
    val cortesias = CortesiasRepository(api)
    val preferencias = PreferenciasStore(app)
    val agenda = AgendaDoCelular(app, preferencias)
    val cart = CartDraft()

    init {
        session.onCleared = { tickets.clear() }
    }

    val authFactory = factory { AuthViewModel(auth) }
    val catalogoFactory = factory { CatalogoViewModel(catalog) }
    val ingressosFactory = factory { IngressosViewModel(tickets, orders, agenda) }
    val agendaFactory = factory { AgendaViewModel(agenda, preferencias, tickets) }
    val perfilFactory = factory { PerfilViewModel(auth, session, preferencias) }
    val organizadorFactory = factory { OrganizadorViewModel(organizer) }
    val scannerFactory = factory { ScannerViewModel(organizer) }

    fun eventoFactory(id: String) = factory { EventoViewModel(catalog, id) }

    fun checkoutFactory(eventoId: String) = factory {
        val quantidades = if (cart.eventoId == eventoId) cart.quantidades else emptyMap()
        CheckoutViewModel(catalog, orders, session, eventoId, quantidades)
    }

    fun pagamentoFactory(pedidoId: String) = factory { PagamentoViewModel(orders, tickets, pedidoId) }

    fun fotosOrganizadorFactory(eventoId: String) = factory { FotosOrganizadorViewModel(fotos, eventoId) }

    fun fotosParticipanteFactory(eventoId: String) = factory { FotosParticipanteViewModel(fotos, eventoId) }

    // Gestão de eventos pelo organizador (tarefa I5).
    fun eventoFormularioFactory(eventoId: String?) = factory { EventoFormularioViewModel(gestaoEventos, enderecos, eventoId) }

    fun gerenciarEventoFactory(eventoId: String) = factory { GerenciarEventoViewModel(gestaoEventos, eventoId) }

    fun loteFormularioFactory(eventoId: String, loteId: String?) =
        factory { LoteFormularioViewModel(gestaoEventos, eventoId, loteId) }

    // Cupons, cortesias e participantes do evento (tarefa I9).
    fun cuponsFactory(eventoId: String) = factory { CuponsViewModel(cupons, eventoId) }

    fun cupomFormularioFactory(eventoId: String, cupomId: String?) =
        factory { CupomFormularioViewModel(cupons, eventoId, cupomId) }

    fun cortesiasFactory(eventoId: String) = factory { CortesiasViewModel(cortesias, gestaoEventos, eventoId) }

    fun participantesFactory(eventoId: String) = factory { ParticipantesViewModel(gestaoEventos, eventoId) }
}

fun <T : ViewModel> factory(create: () -> T): ViewModelProvider.Factory =
    object : ViewModelProvider.Factory {
        override fun <VM : ViewModel> create(modelClass: Class<VM>): VM {
            @Suppress("UNCHECKED_CAST")
            return create() as VM
        }
    }

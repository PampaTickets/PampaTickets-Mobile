package br.com.pampatickets.ui.organizador

import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import br.com.pampatickets.AppContainer
import br.com.pampatickets.ui.eventos.DestinosDoEvento
import br.com.pampatickets.ui.eventos.EventoFormularioRoute
import br.com.pampatickets.ui.eventos.GerenciarEventoRoute
import br.com.pampatickets.ui.eventos.LoteFormularioRoute
import br.com.pampatickets.ui.participantes.ParticipantesRoute
import br.com.pampatickets.ui.promocoes.CortesiasRoute
import br.com.pampatickets.ui.promocoes.CupomFormularioRoute
import br.com.pampatickets.ui.promocoes.CuponsRoute

/**
 * Rotas das telas de um evento do organizador (tarefas I5 e I9). Ficam fora
 * das abas: a barra de baixo some e cada tela tem seta de voltar.
 *
 * Mapa das rotas:
 * - novo-evento, evento/{id}, evento/{id}/editar
 * - evento/{id}/novo-lote, evento/{id}/lote/{loteId}
 * - evento/{id}/cupons, evento/{id}/novo-cupom, evento/{id}/cupom/{cupomId}
 * - evento/{id}/cortesias, evento/{id}/participantes
 */
fun NavGraphBuilder.rotasDoEvento(container: AppContainer, nav: NavHostController) {
    val voltar: () -> Unit = { nav.popBackStack() }

    composable("novo-evento") {
        EventoFormularioRoute(
            container,
            eventoId = null,
            onVoltar = voltar,
            // Depois de criar, vai direto para a tela do evento, sem o
            // formulário ficar na pilha do "voltar".
            onSalvo = { eventoId ->
                nav.navigate("evento/$eventoId") { popUpTo("novo-evento") { inclusive = true } }
            },
        )
    }
    composable("evento/{eventoId}") { entry ->
        val eventoId = entry.arguments?.getString("eventoId").orEmpty()
        val destinos = DestinosDoEvento(
            voltar = voltar,
            editar = { nav.navigate("evento/$eventoId/editar") },
            novoLote = { nav.navigate("evento/$eventoId/novo-lote") },
            editarLote = { loteId -> nav.navigate("evento/$eventoId/lote/$loteId") },
            fotos = { nav.navigate("fotos/$eventoId") },
            cupons = { nav.navigate("evento/$eventoId/cupons") },
            cortesias = { nav.navigate("evento/$eventoId/cortesias") },
            participantes = { nav.navigate("evento/$eventoId/participantes") },
        )
        GerenciarEventoRoute(container, eventoId, destinos)
    }
    composable("evento/{eventoId}/editar") { entry ->
        EventoFormularioRoute(container, entry.idDoEvento(), onVoltar = voltar, onSalvo = { voltar() })
    }
    composable("evento/{eventoId}/novo-lote") { entry ->
        LoteFormularioRoute(container, entry.idDoEvento(), loteId = null, onVoltar = voltar)
    }
    composable("evento/{eventoId}/lote/{loteId}") { entry ->
        LoteFormularioRoute(container, entry.idDoEvento(), loteId = entry.arguments?.getString("loteId"), onVoltar = voltar)
    }
    composable("evento/{eventoId}/cupons") { entry ->
        val eventoId = entry.idDoEvento()
        CuponsRoute(
            container,
            eventoId,
            onVoltar = voltar,
            onNovoCupom = { nav.navigate("evento/$eventoId/novo-cupom") },
            onEditarCupom = { cupomId -> nav.navigate("evento/$eventoId/cupom/$cupomId") },
        )
    }
    composable("evento/{eventoId}/novo-cupom") { entry ->
        CupomFormularioRoute(container, entry.idDoEvento(), cupomId = null, onVoltar = voltar)
    }
    composable("evento/{eventoId}/cupom/{cupomId}") { entry ->
        CupomFormularioRoute(container, entry.idDoEvento(), cupomId = entry.arguments?.getString("cupomId"), onVoltar = voltar)
    }
    composable("evento/{eventoId}/cortesias") { entry ->
        CortesiasRoute(container, entry.idDoEvento(), onVoltar = voltar)
    }
    composable("evento/{eventoId}/participantes") { entry ->
        ParticipantesRoute(container, entry.idDoEvento(), onVoltar = voltar)
    }
}

/** O id do evento que veio na rota (a parte {eventoId}). */
private fun NavBackStackEntry.idDoEvento(): String = arguments?.getString("eventoId").orEmpty()

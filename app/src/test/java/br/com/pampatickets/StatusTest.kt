package br.com.pampatickets

import br.com.pampatickets.data.StatusEvento
import br.com.pampatickets.data.StatusIngresso
import br.com.pampatickets.data.StatusPedido
import br.com.pampatickets.domain.InfoDoSelo
import br.com.pampatickets.domain.TomDoSelo
import br.com.pampatickets.domain.seloDoEvento
import br.com.pampatickets.domain.seloDoIngresso
import br.com.pampatickets.domain.seloDoPedido
import org.junit.Assert.assertEquals
import org.junit.Test

class StatusTest {
    @Test fun ingressoAtivoEhVerdeECanceladoEhVermelho() {
        assertEquals(InfoDoSelo("Ativo", TomDoSelo.Positivo), seloDoIngresso(StatusIngresso.ATIVO))
        assertEquals(InfoDoSelo("Utilizado", TomDoSelo.Neutro), seloDoIngresso(StatusIngresso.UTILIZADO))
        assertEquals(InfoDoSelo("Cancelado", TomDoSelo.Negativo), seloDoIngresso(StatusIngresso.CANCELADO))
    }

    @Test fun pedidoPendentePedeAtencao() {
        assertEquals(InfoDoSelo("Pendente", TomDoSelo.Atencao), seloDoPedido(StatusPedido.PENDENTE))
        assertEquals(InfoDoSelo("Pago", TomDoSelo.Positivo), seloDoPedido(StatusPedido.PAGO))
        assertEquals("Reembolsado", seloDoPedido(StatusPedido.REEMBOLSADO).texto)
    }

    @Test fun todoStatusTemTextoLegivel() {
        StatusEvento.entries.forEach { status ->
            val texto = seloDoEvento(status).texto
            assertEquals(status.name.lowercase(), texto.lowercase())
        }
    }
}

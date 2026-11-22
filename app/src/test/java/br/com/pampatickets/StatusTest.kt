package br.com.pampatickets

import br.com.pampatickets.R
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
        assertEquals(InfoDoSelo(R.string.status_ativo, TomDoSelo.Positivo), seloDoIngresso(StatusIngresso.ATIVO))
        assertEquals(InfoDoSelo(R.string.status_utilizado, TomDoSelo.Neutro), seloDoIngresso(StatusIngresso.UTILIZADO))
        assertEquals(InfoDoSelo(R.string.status_cancelado, TomDoSelo.Negativo), seloDoIngresso(StatusIngresso.CANCELADO))
    }

    @Test fun pedidoPendentePedeAtencao() {
        assertEquals(InfoDoSelo(R.string.status_pendente, TomDoSelo.Atencao), seloDoPedido(StatusPedido.PENDENTE))
        assertEquals(InfoDoSelo(R.string.status_pago, TomDoSelo.Positivo), seloDoPedido(StatusPedido.PAGO))
        assertEquals(R.string.status_reembolsado, seloDoPedido(StatusPedido.REEMBOLSADO).texto)
    }

    @Test fun cadaStatusDeEventoTemSeuTexto() {
        assertEquals(R.string.status_rascunho, seloDoEvento(StatusEvento.RASCUNHO).texto)
        assertEquals(R.string.status_publicado, seloDoEvento(StatusEvento.PUBLICADO).texto)
        assertEquals(R.string.status_encerrado, seloDoEvento(StatusEvento.ENCERRADO).texto)
        assertEquals(R.string.status_cancelado, seloDoEvento(StatusEvento.CANCELADO).texto)
    }
}

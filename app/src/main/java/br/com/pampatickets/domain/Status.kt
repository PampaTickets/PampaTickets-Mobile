package br.com.pampatickets.domain

import br.com.pampatickets.data.StatusEvento
import br.com.pampatickets.data.StatusIngresso
import br.com.pampatickets.data.StatusPedido

// A API manda os status como códigos (ATIVO, PAGO...). Aqui eles viram o texto
// que a pessoa lê e o "tom" do selo colorido, como os selos do site.

/** Tom do selo: decide a cor. Positivo = verde, Atencao = dourado, Negativo = vermelho, Neutro = cinza. */
enum class TomDoSelo { Positivo, Neutro, Atencao, Negativo }

/** O que um selo de status mostra: o texto e o tom da cor. */
data class InfoDoSelo(val texto: String, val tom: TomDoSelo)

fun seloDoIngresso(status: StatusIngresso): InfoDoSelo = when (status) {
    StatusIngresso.ATIVO -> InfoDoSelo("Ativo", TomDoSelo.Positivo)
    StatusIngresso.UTILIZADO -> InfoDoSelo("Utilizado", TomDoSelo.Neutro)
    StatusIngresso.CANCELADO -> InfoDoSelo("Cancelado", TomDoSelo.Negativo)
}

fun seloDoEvento(status: StatusEvento): InfoDoSelo = when (status) {
    StatusEvento.RASCUNHO -> InfoDoSelo("Rascunho", TomDoSelo.Neutro)
    StatusEvento.PUBLICADO -> InfoDoSelo("Publicado", TomDoSelo.Positivo)
    StatusEvento.ENCERRADO -> InfoDoSelo("Encerrado", TomDoSelo.Neutro)
    StatusEvento.CANCELADO -> InfoDoSelo("Cancelado", TomDoSelo.Negativo)
}

fun seloDoPedido(status: StatusPedido): InfoDoSelo = when (status) {
    StatusPedido.PENDENTE -> InfoDoSelo("Pendente", TomDoSelo.Atencao)
    StatusPedido.PAGO -> InfoDoSelo("Pago", TomDoSelo.Positivo)
    StatusPedido.CANCELADO -> InfoDoSelo("Cancelado", TomDoSelo.Negativo)
    StatusPedido.REEMBOLSADO -> InfoDoSelo("Reembolsado", TomDoSelo.Neutro)
}

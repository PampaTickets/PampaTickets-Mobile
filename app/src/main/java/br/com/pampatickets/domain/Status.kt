package br.com.pampatickets.domain

import androidx.annotation.StringRes
import br.com.pampatickets.R
import br.com.pampatickets.data.StatusEvento
import br.com.pampatickets.data.StatusIngresso
import br.com.pampatickets.data.StatusPedido

// A API manda os status como códigos (ATIVO, PAGO...). Aqui eles viram o texto
// que a pessoa lê e o "tom" do selo colorido, como os selos do site.

/** Tom do selo: decide a cor. Positivo = verde, Atencao = dourado, Negativo = vermelho, Neutro = cinza. */
enum class TomDoSelo { Positivo, Neutro, Atencao, Negativo }

/** O que um selo de status mostra: o texto (do strings.xml) e o tom da cor. */
data class InfoDoSelo(@StringRes val texto: Int, val tom: TomDoSelo)

fun seloDoIngresso(status: StatusIngresso): InfoDoSelo = when (status) {
    StatusIngresso.ATIVO -> InfoDoSelo(R.string.status_ativo, TomDoSelo.Positivo)
    StatusIngresso.UTILIZADO -> InfoDoSelo(R.string.status_utilizado, TomDoSelo.Neutro)
    StatusIngresso.CANCELADO -> InfoDoSelo(R.string.status_cancelado, TomDoSelo.Negativo)
}

fun seloDoEvento(status: StatusEvento): InfoDoSelo = when (status) {
    StatusEvento.RASCUNHO -> InfoDoSelo(R.string.status_rascunho, TomDoSelo.Neutro)
    StatusEvento.PUBLICADO -> InfoDoSelo(R.string.status_publicado, TomDoSelo.Positivo)
    StatusEvento.ENCERRADO -> InfoDoSelo(R.string.status_encerrado, TomDoSelo.Neutro)
    StatusEvento.CANCELADO -> InfoDoSelo(R.string.status_cancelado, TomDoSelo.Negativo)
}

fun seloDoPedido(status: StatusPedido): InfoDoSelo = when (status) {
    StatusPedido.PENDENTE -> InfoDoSelo(R.string.status_pendente, TomDoSelo.Atencao)
    StatusPedido.PAGO -> InfoDoSelo(R.string.status_pago, TomDoSelo.Positivo)
    StatusPedido.CANCELADO -> InfoDoSelo(R.string.status_cancelado, TomDoSelo.Negativo)
    StatusPedido.REEMBOLSADO -> InfoDoSelo(R.string.status_reembolsado, TomDoSelo.Neutro)
}

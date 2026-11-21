package br.com.pampatickets.domain

/** Tema que a pessoa escolhe na aba Conta. Sem escolha salva, vale o escuro, como no site. */
enum class PreferenciaDeTema { Escuro, Claro, Sistema }

/** Transforma o texto salvo no aparelho na preferência. Valor vazio ou desconhecido vira o padrão (escuro). */
fun preferenciaDeTemaSalva(valorSalvo: String?): PreferenciaDeTema =
    PreferenciaDeTema.entries.firstOrNull { it.name == valorSalvo } ?: PreferenciaDeTema.Escuro

/** Decide se o app fica escuro. Em "Sistema", segue o modo escuro do Android. */
fun usarTemaEscuro(preferencia: PreferenciaDeTema, sistemaEstaEscuro: Boolean): Boolean =
    when (preferencia) {
        PreferenciaDeTema.Escuro -> true
        PreferenciaDeTema.Claro -> false
        PreferenciaDeTema.Sistema -> sistemaEstaEscuro
    }

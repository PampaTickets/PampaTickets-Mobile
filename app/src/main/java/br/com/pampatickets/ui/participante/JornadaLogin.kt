package br.com.pampatickets.ui.participante

enum class OrigemLogin { Compra, Ingressos, Conta, Fotos }

private val prefixosProtegidos = listOf("checkout/", "pagamento/", "ingresso/")
private val rotasProtegidas = setOf("perfil", "ingressos")

fun exigeLogin(rota: String?): Boolean =
    rota != null && (rota in rotasProtegidas || prefixosProtegidos.any { rota.startsWith(it) })

fun origemDoPainel(destino: String): OrigemLogin = when {
    destino.startsWith("checkout/") || destino.startsWith("pagamento/") -> OrigemLogin.Compra
    destino == "ingressos" || destino.startsWith("ingresso/") -> OrigemLogin.Ingressos
    destino == "fotos" -> OrigemLogin.Fotos
    else -> OrigemLogin.Conta
}

/** Rota da tela "Entre na sua conta", levando a origem para o subtítulo. */
fun rotaDeEntrada(destino: String): String = "auth/entrar/${origemDoPainel(destino).name}"

fun origemDaRota(argumento: String?): OrigemLogin =
    OrigemLogin.entries.firstOrNull { it.name == argumento } ?: OrigemLogin.Conta

fun ehRotaDeAutenticacao(rota: String?): Boolean = rota != null && rota.startsWith("auth/")

fun rotaAposPerderSessao(rotaAtual: String?): String? = if (exigeLogin(rotaAtual)) "inicio" else null

fun deveDescartarDestino(rotaAnterior: String?, rotaAtual: String?, logado: Boolean): Boolean =
    !logado && ehRotaDeAutenticacao(rotaAnterior) && !ehRotaDeAutenticacao(rotaAtual)

sealed interface AcaoSessao {
    data object Nenhuma : AcaoSessao
    data class SairDaAutenticacao(val destino: String?) : AcaoSessao
    data object VoltarParaInicio : AcaoSessao
}

fun acaoAoMudarSessao(
    estavaLogado: Boolean,
    estaLogado: Boolean,
    rotaAtual: String?,
    destinoPendente: String?,
): AcaoSessao = when {
    !estavaLogado && estaLogado && ehRotaDeAutenticacao(rotaAtual) -> AcaoSessao.SairDaAutenticacao(destinoPendente)
    estavaLogado && !estaLogado && exigeLogin(rotaAtual) -> AcaoSessao.VoltarParaInicio
    else -> AcaoSessao.Nenhuma
}

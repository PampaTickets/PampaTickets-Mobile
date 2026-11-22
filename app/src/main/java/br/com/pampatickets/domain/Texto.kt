package br.com.pampatickets.domain

import androidx.annotation.StringRes

/**
 * Um texto para mostrar na tela (tarefa I12: todos os textos no strings.xml).
 *
 * As frases do app ficam em `res/values/strings.xml`, para dar para traduzir
 * o app criando `res/values-en/strings.xml`, `values-es/...` e assim por
 * diante. Só que o ViewModel e as regras do `domain` não acessam esse
 * arquivo (isso exige o `Context` do Android). Então eles guardam só QUAL
 * texto mostrar, e a tela busca a frase no idioma do aparelho com
 * `textoNaTela(...)` (em `ui/Textos.kt`).
 */
sealed interface Texto {
    /**
     * Frase do strings.xml.
     *
     * @param id o `R.string.algum_nome`.
     * @param valores o que entra no lugar de %1$s, %2$d... da frase, na ordem.
     */
    data class DoApp(@StringRes val id: Int, val valores: List<Any> = emptyList()) : Texto

    /**
     * Frase que já veio pronta do servidor, como a mensagem de erro do
     * backend ("Lote esgotado."). Essa não tem tradução no app.
     */
    data class DoServidor(val frase: String) : Texto
}

/** Atalho para `Texto.DoApp`: `texto(R.string.erro_x)` ou `texto(R.string.frase_com_valor, 10)`. */
fun texto(@StringRes id: Int, vararg valores: Any): Texto = Texto.DoApp(id, valores.toList())

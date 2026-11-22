package br.com.pampatickets.ui

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import br.com.pampatickets.R
import br.com.pampatickets.domain.Texto
import br.com.pampatickets.domain.formatarReaisSempre

// Como a tela transforma um [Texto] em frase (tarefa I12). A frase sai do
// res/values/strings.xml no idioma do aparelho.

/** A frase de um [Texto], para usar dentro de uma tela Compose: `Text(textoNaTela(erro))`. */
@Composable
fun textoNaTela(texto: Texto): String = when (texto) {
    // Sem valores, a frase é lida como está. Com valores, o Android troca
    // %1$s, %2$d... pelos valores. Isso importa porque, no modo com valores,
    // um "%" sozinho na frase (ex.: "vai até 100%.") quebraria o app.
    is Texto.DoApp -> if (texto.valores.isEmpty()) stringResource(texto.id) else stringResource(texto.id, *texto.valores.toTypedArray())
    is Texto.DoServidor -> texto.frase
}

/** O mesmo, fora do Compose (ex.: a descrição do compromisso na agenda). */
fun Texto.resolver(context: Context): String = when (this) {
    is Texto.DoApp -> if (valores.isEmpty()) context.getString(id) else context.getString(id, *valores.toTypedArray())
    is Texto.DoServidor -> frase
}

/** Preço na tela: "Grátis" quando é zero, senão em reais ("R$ 50,00"). */
@Composable
fun textoDoPreco(valor: Double): String =
    if (valor == 0.0) stringResource(R.string.comum_gratis) else formatarReaisSempre(valor)

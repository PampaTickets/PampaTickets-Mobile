package br.com.pampatickets.ui.eventos

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import br.com.pampatickets.domain.mascararDataHora

// Campos usados nos formulários de evento e de lote (tarefa I5).

/** Campo de texto padrão dos formulários, ocupando a largura toda. */
@Composable
fun CampoDeTexto(
    rotulo: String,
    texto: String,
    onTextoMudou: (String) -> Unit,
    teclado: KeyboardType = KeyboardType.Text,
    umaLinha: Boolean = true,
    dica: String? = null,
) {
    OutlinedTextField(
        value = texto,
        onValueChange = onTextoMudou,
        label = { Text(rotulo) },
        placeholder = if (dica != null) { { Text(dica) } } else null,
        singleLine = umaLinha,
        minLines = if (umaLinha) 1 else 3,
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        modifier = Modifier.fillMaxWidth(),
    )
}

/**
 * Campo de data e hora. O organizador digita só os números no teclado
 * numérico e a máscara põe "/", espaço e ":" (ex.: 31/12/2026 20:00).
 */
@Composable
fun CampoDataHora(rotulo: String, texto: String, onTextoMudou: (String) -> Unit) {
    OutlinedTextField(
        // O cursor fica sempre no fim: como a máscara acrescenta caracteres,
        // deixar o cursor no meio faria ele pular de lugar a cada número.
        value = TextFieldValue(texto, TextRange(texto.length)),
        onValueChange = { novoValor -> onTextoMudou(mascararDataHora(novoValor.text)) },
        label = { Text(rotulo) },
        placeholder = { Text("dd/mm/aaaa hh:mm") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth(),
    )
}

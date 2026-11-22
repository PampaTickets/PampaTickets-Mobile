package br.com.pampatickets.ui.eventos

import androidx.compose.ui.res.stringResource
import br.com.pampatickets.R
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import br.com.pampatickets.domain.dataHoraDoCampo
import br.com.pampatickets.domain.diaDoCalendario
import br.com.pampatickets.domain.milissegundosDoCalendario
import br.com.pampatickets.domain.textoDaDataHora
import java.time.LocalDate
import java.time.LocalTime

// Campos usados nos formulários de evento e de lote (tarefas I5 e I7).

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
 * Campo de data e hora. Ao tocar, abre o calendário; depois de escolher o
 * dia, abre o relógio para a hora. O resultado fica no campo como
 * "31/12/2026 20:00", o mesmo texto que as regras de `GestaoEventos.kt` leem.
 */
@Composable
fun CampoDataHora(rotulo: String, texto: String, onTextoMudou: (String) -> Unit) {
    val valorAtual = dataHoraDoCampo(texto)
    var escolhendoDia by remember { mutableStateOf(false) }
    // Preenchido entre os dois passos: o dia já foi escolhido, falta a hora.
    var diaEscolhido by remember { mutableStateOf<LocalDate?>(null) }

    CampoQueAbreSeletor(rotulo, texto, onClick = { escolhendoDia = true })

    if (escolhendoDia) {
        SeletorDeDia(
            diaInicial = valorAtual?.toLocalDate(),
            onCancelar = { escolhendoDia = false },
            onEscolher = { dia ->
                escolhendoDia = false
                diaEscolhido = dia
            },
        )
    }

    val dia = diaEscolhido
    if (dia != null) {
        SeletorDeHora(
            horaInicial = valorAtual?.toLocalTime(),
            onCancelar = { diaEscolhido = null },
            onEscolher = { hora, minuto ->
                diaEscolhido = null
                onTextoMudou(textoDaDataHora(dia, hora, minuto))
            },
        )
    }
}

/**
 * Parece um campo de texto, mas não abre o teclado: o toque chama [onClick].
 * A caixa transparente por cima recebe o toque, porque o campo somente
 * leitura do Material não avisa quando é tocado.
 */
@Composable
private fun CampoQueAbreSeletor(rotulo: String, texto: String, onClick: () -> Unit) {
    Box {
        OutlinedTextField(
            value = texto,
            onValueChange = {},
            readOnly = true,
            label = { Text(rotulo) },
            placeholder = { Text(stringResource(R.string.comum_toque_para_escolher)) },
            trailingIcon = { Icon(Icons.Filled.CalendarMonth, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Box(Modifier.matchParentSize().clickable(onClick = onClick))
    }
}

/** Calendário do Material. "Próximo" só fica ativo depois de tocar num dia. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SeletorDeDia(diaInicial: LocalDate?, onCancelar: () -> Unit, onEscolher: (LocalDate) -> Unit) {
    val milissegundosIniciais = if (diaInicial != null) milissegundosDoCalendario(diaInicial) else null
    val estado = rememberDatePickerState(initialSelectedDateMillis = milissegundosIniciais)
    val diaTocado = estado.selectedDateMillis
    DatePickerDialog(
        onDismissRequest = onCancelar,
        confirmButton = {
            TextButton(
                onClick = { if (diaTocado != null) onEscolher(diaDoCalendario(diaTocado)) },
                enabled = diaTocado != null,
            ) { Text(stringResource(R.string.comum_proximo)) }
        },
        dismissButton = { TextButton(onCancelar) { Text(stringResource(R.string.comum_cancelar)) } },
    ) {
        DatePicker(estado)
    }
}

/** Relógio do Material, no formato 24 horas. Sem hora anterior, abre às 20:00. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SeletorDeHora(horaInicial: LocalTime?, onCancelar: () -> Unit, onEscolher: (hora: Int, minuto: Int) -> Unit) {
    val estado = rememberTimePickerState(
        initialHour = horaInicial?.hour ?: 20,
        initialMinute = horaInicial?.minute ?: 0,
        is24Hour = true,
    )
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(stringResource(R.string.form_horario)) },
        text = { TimePicker(estado) },
        confirmButton = { TextButton({ onEscolher(estado.hour, estado.minute) }) { Text(stringResource(R.string.comum_ok)) } },
        dismissButton = { TextButton(onCancelar) { Text(stringResource(R.string.comum_cancelar)) } },
    )
}

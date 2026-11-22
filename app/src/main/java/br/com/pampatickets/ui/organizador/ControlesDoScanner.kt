package br.com.pampatickets.ui.organizador

import androidx.compose.ui.res.stringResource
import br.com.pampatickets.R
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import br.com.pampatickets.ui.PampaButton
import br.com.pampatickets.ui.PampaCard

// Peças da tela do scanner (revisão visual, tarefa I10): a moldura de mira
// por cima da câmera e os controles embaixo.

/**
 * Moldura de mira no centro da câmera: quatro cantos verdes e uma dica.
 * Mostra ao porteiro onde enquadrar o QR Code. É só desenho: quem lê o
 * código é a câmera inteira, então o QR não precisa estar exatamente dentro.
 */
@Composable
fun MolduraDeLeitura(modifier: Modifier = Modifier) {
    val corDosCantos = MaterialTheme.colorScheme.primary
    Column(modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(Modifier.size(240.dp)) {
            val tamanhoDoCanto = size.width * 0.18f
            val espessura = 6.dp.toPx()
            // Cada canto é um "L": uma linha na horizontal e outra na vertical.
            val cantos = listOf(
                Offset(0f, 0f) to Offset(1f, 1f),
                Offset(size.width, 0f) to Offset(-1f, 1f),
                Offset(0f, size.height) to Offset(1f, -1f),
                Offset(size.width, size.height) to Offset(-1f, -1f),
            )
            cantos.forEach { (ponta, direcao) ->
                drawLine(corDosCantos, ponta, Offset(ponta.x + direcao.x * tamanhoDoCanto, ponta.y), espessura, StrokeCap.Round)
                drawLine(corDosCantos, ponta, Offset(ponta.x, ponta.y + direcao.y * tamanhoDoCanto), espessura, StrokeCap.Round)
            }
        }
        Text(
            stringResource(R.string.scanner_aponte),
            color = Color.White,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 16.dp),
        )
    }
}

/**
 * Controles embaixo da câmera: lanterna e "Digitar código". O campo de
 * digitar só aparece quando pedido, para não tampar a câmera o tempo todo.
 */
@Composable
fun ControlesDoScanner(
    lanternaAcesa: Boolean,
    onTrocarLanterna: () -> Unit,
    digitando: Boolean,
    onTrocarDigitando: () -> Unit,
    codigo: String,
    onCodigoMudou: (String) -> Unit,
    onValidar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (digitando) {
            CodigoDigitado(codigo, onCodigoMudou, onValidar, onFechar = onTrocarDigitando)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FilledTonalButton(onTrocarLanterna, Modifier.weight(1f)) {
                Icon(if (lanternaAcesa) Icons.Filled.FlashlightOff else Icons.Filled.FlashlightOn, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(if (lanternaAcesa) R.string.scanner_apagar_luz else R.string.scanner_lanterna))
            }
            if (!digitando) {
                FilledTonalButton(onTrocarDigitando, Modifier.weight(1f)) {
                    Icon(Icons.Filled.Keyboard, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.scanner_digitar_codigo))
                }
            }
        }
    }
}

/** Cartão com o campo do código, nas cores do tema, legível por cima da câmera. */
@Composable
private fun CodigoDigitado(codigo: String, onCodigoMudou: (String) -> Unit, onValidar: () -> Unit, onFechar: () -> Unit) {
    PampaCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                codigo,
                onCodigoMudou,
                label = { Text(stringResource(R.string.scanner_codigo_do_ingresso)) },
                supportingText = { Text(stringResource(R.string.scanner_codigo_dica)) },
                singleLine = true,
                // Sem correção automática nem maiúsculas: o código precisa ir exatamente como está.
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.None, autoCorrectEnabled = false),
                modifier = Modifier.fillMaxWidth(),
            )
            PampaButton(stringResource(R.string.scanner_validar_codigo), onValidar, enabled = codigo.isNotBlank())
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                TextButton(onFechar) { Text(stringResource(R.string.scanner_voltar_camera)) }
            }
        }
    }
}

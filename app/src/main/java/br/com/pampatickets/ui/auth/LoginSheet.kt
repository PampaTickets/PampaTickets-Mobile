package br.com.pampatickets.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.pampatickets.ui.PampaButton
import br.com.pampatickets.ui.participante.OrigemLogin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginSheet(
    origem: OrigemLogin,
    onEntrarComEmail: () -> Unit,
    onFechar: () -> Unit,
) {
    val subtitulo = when (origem) {
        OrigemLogin.Compra -> "Para comprar ingressos, entre na sua conta."
        OrigemLogin.Ingressos -> "Seus ingressos ficam na sua conta."
        OrigemLogin.Conta -> "Entre para ver seus dados e ingressos."
    }
    ModalBottomSheet(onDismissRequest = onFechar) {
        Column(
            Modifier.padding(horizontal = 20.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Entre na sua conta", style = MaterialTheme.typography.titleLarge)
            Text(subtitulo, style = MaterialTheme.typography.bodyMedium)
            OutlinedButton(
                onClick = {},
                enabled = false,
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
            ) {
                Icon(Icons.Filled.AccountCircle, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Entrar com Google")
                Spacer(Modifier.width(8.dp))
                Text("em breve", style = MaterialTheme.typography.labelSmall)
            }
            PampaButton("Entrar com e-mail e senha", onClick = onEntrarComEmail)
        }
    }
}

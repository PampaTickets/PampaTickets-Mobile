package br.com.pampatickets.ui.auth

import br.com.pampatickets.ui.BotaoVoltar
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.OutlinedButton
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import br.com.pampatickets.data.PerfilUsuario
import br.com.pampatickets.domain.mascararCelular
import br.com.pampatickets.domain.mascararCpfCnpj
import br.com.pampatickets.domain.posicaoCrua
import br.com.pampatickets.domain.posicaoNaMascara
import br.com.pampatickets.domain.somenteDigitos
import br.com.pampatickets.ui.FundoMarca
import br.com.pampatickets.ui.theme.LocalTemaEscuro
import br.com.pampatickets.ui.PampaButton
import br.com.pampatickets.ui.PampaLogo
import br.com.pampatickets.ui.PampaOutlinedButton
import br.com.pampatickets.ui.participante.OrigemLogin
import br.com.pampatickets.ui.participante.origemDaRota

internal fun NavGraphBuilder.rotasDeAutenticacao(nav: NavHostController, vm: AuthViewModel) {
    composable("auth/entrar/{origem}") { entry ->
        EntrarScreen(
            origem = origemDaRota(entry.arguments?.getString("origem")),
            onEntrarComEmail = {
                vm.clearMessages()
                nav.navigate("auth/login") { launchSingleTop = true }
            },
            onVoltar = { nav.popBackStack() },
        )
    }
    composable("auth/login") { LoginScreen(vm, nav) }
    composable("auth/cadastro") { CadastroScreen(vm, nav) }
    composable("auth/otp") { OtpScreen(vm, nav) }
    composable("auth/criada") { ContaCriadaScreen(nav) }
    composable("auth/forgot") { ForgotScreen(vm, nav) }
    composable("auth/codigo") { CodigoResetScreen(vm, nav) }
    composable("auth/nova") { NovaSenhaScreen(vm, nav) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthScaffold(
    title: String,
    onBack: (() -> Unit)?,
    transparente: Boolean = false,
    content: @Composable () -> Unit,
) {
    Scaffold(
        containerColor = if (transparente) Color.Transparent else MaterialTheme.colorScheme.background,
        topBar = { AuthTopBar(title, onBack, transparente) },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(Modifier.height(8.dp))
            content()
            Spacer(Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthTopBar(title: String, onBack: (() -> Unit)?, transparente: Boolean) {
    TopAppBar(
        title = { Text(title) },
        navigationIcon = { if (onBack != null) BotaoVoltar(onBack) },
        colors = if (transparente) TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent) else TopAppBarDefaults.topAppBarColors(),
    )
}

@Composable
private fun EntrarScreen(origem: OrigemLogin, onEntrarComEmail: () -> Unit, onVoltar: () -> Unit) {
    val subtitulo = when (origem) {
        OrigemLogin.Compra -> "Para comprar ingressos, entre na sua conta."
        OrigemLogin.Ingressos -> "Seus ingressos ficam na sua conta."
        OrigemLogin.Conta -> "Entre para ver seus dados e ingressos."
    }
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // A arte é escura: no tema claro ela deixaria o fundo sujo, então só aparece no escuro.
        if (LocalTemaEscuro.current) {
            FundoMarca(opacidade = 0.35f)
        }
        Scaffold(
            containerColor = Color.Transparent,
            topBar = { AuthTopBar("Conta", onVoltar, transparente = true) },
        ) { padding ->
            BoxWithConstraints(Modifier.fillMaxSize().padding(padding)) {
                // Logo no topo; o bloco do meio fica centrado na tela. O espaço no fim tem a altura do
                // bloco do logo, para equilibrar. Com pouca altura (paisagem), a coluna rola.
                Column(
                    Modifier.verticalScroll(rememberScrollState()).heightIn(min = maxHeight).padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Spacer(Modifier.height(20.dp)) // mesma posição do logo nas outras telas de autenticação
                        PampaLogo()
                    }
                    Column(
                        Modifier.fillMaxWidth().padding(vertical = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("Entre na sua conta", style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
                        Text(subtitulo, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(8.dp))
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
                    Spacer(Modifier.height(48.dp))
                }
            }
        }
    }
}

@Composable
private fun LoginScreen(vm: AuthViewModel, nav: NavHostController) {
    val state by vm.state.collectAsState()
    var email by rememberSaveable { mutableStateOf("") }
    var senha by rememberSaveable { mutableStateOf("") }
    AuthScaffold("Entrar", { nav.popBackStack() }) {
        PampaLogo()
        Text("Bem-vindo de volta", style = MaterialTheme.typography.headlineMedium)
        Field("E-mail", email, { email = it }, KeyboardType.Email)
        Field("Senha", senha, { senha = it }, KeyboardType.Password, password = true)
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        PampaButton("Entrar", { vm.login(email, senha) }, enabled = email.contains("@") && senha.length >= 8, loading = state.loading)
        PampaOutlinedButton("Criar conta", onClick = { nav.navigate("auth/cadastro") })
        TextButton({ nav.navigate("auth/forgot") }, Modifier.fillMaxWidth()) { Text("Esqueci a senha") }
    }
}

@Composable
private fun CadastroScreen(vm: AuthViewModel, nav: NavHostController) {
    val state by vm.state.collectAsState()
    var passo by rememberSaveable { mutableStateOf(1) }
    var nome by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var documento by rememberSaveable { mutableStateOf("") }
    var celular by rememberSaveable { mutableStateOf("") }
    var senha by rememberSaveable { mutableStateOf("") }
    var perfil by rememberSaveable { mutableStateOf(PerfilUsuario.PARTICIPANTE.name) }
    var termos by rememberSaveable { mutableStateOf(false) }
    val perfilEnum = PerfilUsuario.valueOf(perfil)
    AuthScaffold(if (passo == 1) "Seus dados" else "Acesso", { if (passo == 2) passo = 1 else nav.popBackStack() }) {
        Text("O perfil escolhido não muda depois.", style = MaterialTheme.typography.bodyMedium)
        if (passo == 1) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(perfilEnum == PerfilUsuario.PARTICIPANTE, { perfil = PerfilUsuario.PARTICIPANTE.name }, { Text("Participante") })
                FilterChip(perfilEnum == PerfilUsuario.ORGANIZADOR, { perfil = PerfilUsuario.ORGANIZADOR.name }, { Text("Organizador") })
            }
            Field("Nome", nome, { nome = it }, KeyboardType.Text)
            Field("E-mail", email, { email = it }, KeyboardType.Email)
            // O estado guarda só os dígitos; a máscara é aplicada na exibição para o cursor não se perder.
            Field("CPF ou CNPJ", documento, { documento = somenteDigitos(it).take(14) }, KeyboardType.Number, mascara = MascaraCpfCnpj)
            Field("Celular", celular, { celular = somenteDigitos(it).take(11) }, KeyboardType.Phone, mascara = MascaraCelular)
            PampaButton(
                "Continuar",
                { passo = 2 },
                enabled = nome.trim().length >= 2 && email.contains("@") && documento.length in setOf(11, 14) && celular.length in 10..11,
            )
        } else {
            Field("Senha", senha, { senha = it.take(72) }, KeyboardType.Password, password = true)
            Text(if (senha.length in 8..72) "Senha dentro do tamanho exigido (8 a 72)." else "Use de 8 a 72 caracteres.", style = MaterialTheme.typography.bodyMedium)
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Checkbox(termos, { termos = it })
                Text("Li e aceito os Termos de Uso e a Política de Privacidade.")
            }
            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            PampaButton(
                "Criar conta",
                {
                    vm.cadastrar(nome, email, mascararCpfCnpj(documento), celular, senha, perfilEnum) {
                        vm.pendingEmail = email.trim()
                        nav.navigate("auth/otp")
                    }
                },
                enabled = senha.length in 8..72 && termos,
                loading = state.loading,
            )
        }
    }
}

@Composable
private fun OtpScreen(vm: AuthViewModel, nav: NavHostController) {
    val email = vm.pendingEmail
    val state by vm.state.collectAsState()
    var codigo by rememberSaveable { mutableStateOf("") }
    AuthScaffold("Confirmar e-mail", { nav.popBackStack() }) {
        Text("Enviamos um código de 6 dígitos para $email.", style = MaterialTheme.typography.bodyLarge)
        Field("Código", codigo, { codigo = somenteDigitos(it).take(6) }, KeyboardType.Number)
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        state.info?.let { Text(it) }
        PampaButton("Confirmar", { vm.confirmar(email, codigo) { nav.navigate("auth/criada") { popUpTo("auth/login") } } }, enabled = codigo.length == 6, loading = state.loading)
        TextButton({ vm.reenviar(email) }) { Text("Reenviar código") }
    }
}

@Composable
private fun ContaCriadaScreen(nav: NavHostController) {
    AuthScaffold("Conta criada", null) {
        Text("E-mail confirmado. Entre com a senha que você escolheu.", style = MaterialTheme.typography.headlineMedium)
        PampaButton("Ir para o login", onClick = { nav.navigate("auth/login") { popUpTo("auth/login") { inclusive = true } } })
    }
}

@Composable
private fun ForgotScreen(vm: AuthViewModel, nav: NavHostController) {
    val state by vm.state.collectAsState()
    var email by rememberSaveable { mutableStateOf("") }
    AuthScaffold("Recuperar senha", { nav.popBackStack() }) {
        Text("O código chega por e-mail.", style = MaterialTheme.typography.bodyLarge)
        Field("E-mail", email, { email = it }, KeyboardType.Email)
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        PampaButton("Enviar código", { vm.solicitarRecuperacao(email) { vm.pendingEmail = email.trim(); nav.navigate("auth/codigo") } }, enabled = email.contains("@"), loading = state.loading)
    }
}

@Composable
private fun CodigoResetScreen(vm: AuthViewModel, nav: NavHostController) {
    val email = vm.pendingEmail
    val state by vm.state.collectAsState()
    var codigo by rememberSaveable { mutableStateOf("") }
    AuthScaffold("Código", { nav.popBackStack() }) {
        Field("Código de 6 dígitos", codigo, { codigo = somenteDigitos(it).take(6) }, KeyboardType.Number)
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        PampaButton(
            "Validar",
            { vm.validarCodigo(email, codigo) { token -> vm.pendingToken = token; nav.navigate("auth/nova") } },
            enabled = codigo.length == 6,
            loading = state.loading,
        )
    }
}

@Composable
private fun NovaSenhaScreen(vm: AuthViewModel, nav: NavHostController) {
    val email = vm.pendingEmail
    val token = vm.pendingToken
    val state by vm.state.collectAsState()
    var senha by rememberSaveable { mutableStateOf("") }
    AuthScaffold("Nova senha", { nav.popBackStack() }) {
        Field("Nova senha", senha, { senha = it.take(72) }, KeyboardType.Password, password = true)
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        PampaButton(
            "Salvar senha",
            { vm.redefinir(email, token, senha) { nav.navigate("auth/login") { popUpTo("auth/login") { inclusive = true } } } },
            enabled = senha.length in 8..72,
            loading = state.loading,
        )
    }
}

@Composable
private fun Field(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    keyboard: KeyboardType,
    password: Boolean = false,
    mascara: VisualTransformation? = null,
) {
    var senhaVisivel by rememberSaveable { mutableStateOf(false) }
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        trailingIcon = if (password) {
            {
                IconButton(onClick = { senhaVisivel = !senhaVisivel }) {
                    Icon(
                        imageVector = if (senhaVisivel) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = if (senhaVisivel) "Ocultar senha" else "Mostrar senha",
                    )
                }
            }
        } else {
            null
        },
        visualTransformation = when {
            password && !senhaVisivel -> PasswordVisualTransformation()
            mascara != null -> mascara
            else -> VisualTransformation.None
        },
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
    )
}

/** Exibe dígitos crus com máscara, mantendo o cursor na posição certa. */
private class MascaraNumerica(private val mascarar: (String) -> String) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val mascarado = mascarar(text.text)
        val mapeamento = object : OffsetMapping {
            override fun originalToTransformed(offset: Int) = posicaoNaMascara(mascarado, offset)
            override fun transformedToOriginal(offset: Int) = posicaoCrua(mascarado, offset)
        }
        return TransformedText(AnnotatedString(mascarado), mapeamento)
    }
}

private val MascaraCpfCnpj = MascaraNumerica(::mascararCpfCnpj)
private val MascaraCelular = MascaraNumerica(::mascararCelular)

# Jornada de login (app aberto para visitantes) Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** O app abre na lista de eventos sem login, pede login por um painel inferior só quando necessário e devolve a pessoa ao destino que ela pediu.

**Architecture:** O `Gate` do `MainActivity` passa a ter `Carregando`, `Publico(usuario?)` e `Organizador`. Visitantes e participantes compartilham um único `ParticipanteNav`, que também hospeda as telas de autenticação como rotas `auth/*`. As decisões de jornada ficam em funções puras (`JornadaLogin.kt`), testadas com JUnit; o `ParticipanteNav` só executa o que elas decidem.

**Tech Stack:** Kotlin 2.3.21, Jetpack Compose (BOM 2026.09.00, Material 3), Navigation Compose 2.9.6, JUnit 4. AGP 9.1.1, Gradle 9.3.1, JDK 25.

**Spec:** `docs/superpowers/specs/2026-11-14-jornada-login-design.md`

## Global Constraints

- Commits sem `Co-Authored-By` e sem assinatura de IA (ver `CLAUDE.md` / `AGENTS.md`).
- Abas, nesta ordem: Início (`inicio`), Buscar (`buscar`), Ingressos (`ingressos`), Conta (`perfil`). A rota da aba Conta continua `perfil`; o rótulo muda para "Conta" e o ícone para `Icons.Filled.AccountCircle`.
- Rotas de autenticação: `auth/login`, `auth/cadastro`, `auth/otp`, `auth/criada`, `auth/forgot`, `auth/codigo`, `auth/nova`.
- Rotas que exigem login: `perfil`, `ingressos`, `checkout/*`, `pagamento/*`, `ingresso/*`.
- Textos do painel (exatos): título "Entre na sua conta"; subtítulos "Para comprar ingressos, entre na sua conta." (Compra), "Seus ingressos ficam na sua conta." (Ingressos), "Entre para ver seus dados e ingressos." (Conta); botões "Entrar com Google" (desativado, com "em breve") e "Entrar com e-mail e senha".
- Sem logo do Google: ícone genérico.
- Organizador logado continua indo para `OrganizadorNav`, sem mudanças nele.
- Comandos de build rodam a partir da raiz do repositório com `.\gradlew.bat` (PowerShell).

## Review Focus

1. **Troca de usuário restaura telas do usuário anterior.** As abas usam `saveState`/`restoreState`; depois de "Sair" e de um novo login, Ingressos e Conta precisam mostrar os dados do usuário novo. Coberto na Task 5 (limpar estado salvo das abas) e no roteiro manual da Task 6.
2. **Desistir no meio do login e logar depois por outro caminho.** O destino antigo não pode "vazar". Coberto por `deveDescartarDestino` (Task 1) e pela sobrescrita do destino em `exigirLogin` (Task 4).
3. **O app reabre já logado (sessão salva).** O `Gate` vai de `Carregando` direto para `Publico(usuario)`; isso não é um "login acabou de acontecer" e não pode desempilhar nem navegar. Coberto por `acaoAoMudarSessao(estavaLogado = false, ...)` só ser avaliado em transições reais (Task 4) e por teste na Task 1.
4. **Perda de sessão numa rota protegida** (token expirado durante a compra ou o pagamento). Deve cair na Início. Coberto por testes de `rotaAposPerderSessao` e `acaoAoMudarSessao` (Task 1).
5. **Desempilhar rotas de autenticação nunca remove a Início.** Mesmo se a pilha for só `auth/*` acima de `inicio`, o laço para em uma rota que não é de autenticação. Coberto na Task 4 (laço com condição de parada) e no roteiro manual.

---

### Task 0: Registrar o trabalho pendente

O working tree tem correções ainda sem commit (botões `onClick`, máscaras de CPF/celular, mostrar senha, `CLAUDE.md`, `AGENTS.md`, arquivos do Gradle). Elas tocam `AuthScreens.kt`, que esta jornada também altera.

- [ ] **Step 1:** Confirmar com o dono do repositório se pode fazer commit dessas mudanças antes de começar. Sem confirmação, parar aqui.
- [ ] **Step 2:** Rodar `.\gradlew.bat assembleDebug testDebugUnitTest`. Esperado: `BUILD SUCCESSFUL`.
- [ ] **Step 3:** Commit em dois grupos:

```bash
git add CLAUDE.md AGENTS.md gradle.properties gradle/gradle-daemon-jvm.properties
git commit -m "Adiciona regras para assistentes de IA e configuração do daemon do Gradle"
git add app/src
git commit -m "Corrige botões, máscaras de CPF/celular e adiciona botão de mostrar senha"
```

---

### Task 1: Regras de jornada puras

**Files:**
- Create: `app/src/main/java/br/com/pampatickets/ui/participante/JornadaLogin.kt`
- Test: `app/src/test/java/br/com/pampatickets/JornadaLoginTest.kt`

**Interfaces:**
- Produces (todas top-level em `br.com.pampatickets.ui.participante`, sem imports de Compose):
  - `enum class OrigemLogin { Compra, Ingressos, Conta }`
  - `fun exigeLogin(rota: String?): Boolean`
  - `fun origemDoPainel(destino: String): OrigemLogin`
  - `fun ehRotaDeAutenticacao(rota: String?): Boolean`
  - `fun rotaAposPerderSessao(rotaAtual: String?): String?`
  - `fun deveDescartarDestino(rotaAnterior: String?, rotaAtual: String?, logado: Boolean): Boolean`
  - `sealed interface AcaoSessao { data object Nenhuma; data class SairDaAutenticacao(val destino: String?); data object VoltarParaInicio }`
  - `fun acaoAoMudarSessao(estavaLogado: Boolean, estaLogado: Boolean, rotaAtual: String?, destinoPendente: String?): AcaoSessao`

As rotas chegam tanto como modelo (`"checkout/{id}"`, vindo de `destination.route`) quanto concretas (`"checkout/abc"`); a comparação por prefixo atende os dois.

- [ ] **Step 1: Escrever os testes**

```kotlin
class JornadaLoginTest {
    @Test fun rotasProtegidasExigemLogin() {
        listOf("perfil", "ingressos", "checkout/{id}", "checkout/abc", "pagamento/{id}", "ingresso/{id}", "ingresso/9")
            .forEach { assertTrue(it, exigeLogin(it)) }
    }

    @Test fun rotasPublicasNaoExigemLogin() {
        listOf("inicio", "buscar", "evento/{id}", "evento/abc", "auth/login", "auth/cadastro", null)
            .forEach { assertFalse(it.toString(), exigeLogin(it)) }
    }

    @Test fun origemDoPainelPorDestino() {
        assertEquals(OrigemLogin.Compra, origemDoPainel("checkout/abc"))
        assertEquals(OrigemLogin.Ingressos, origemDoPainel("ingressos"))
        assertEquals(OrigemLogin.Conta, origemDoPainel("perfil"))
    }

    @Test fun reconheceRotasDeAutenticacao() {
        assertTrue(ehRotaDeAutenticacao("auth/login"))
        assertTrue(ehRotaDeAutenticacao("auth/nova"))
        assertFalse(ehRotaDeAutenticacao("inicio"))
        assertFalse(ehRotaDeAutenticacao(null))
    }

    @Test fun perderSessaoEmRotaProtegidaVaiParaInicio() {
        assertEquals("inicio", rotaAposPerderSessao("checkout/{id}"))
        assertEquals("inicio", rotaAposPerderSessao("perfil"))
        assertNull(rotaAposPerderSessao("evento/{id}"))
        assertNull(rotaAposPerderSessao("inicio"))
        assertNull(rotaAposPerderSessao(null))
    }

    @Test fun descartaDestinoSoAoSairDaAutenticacaoSemLogar() {
        assertTrue(deveDescartarDestino("auth/login", "evento/{id}", logado = false))
        assertFalse(deveDescartarDestino("auth/login", "evento/{id}", logado = true))
        assertFalse(deveDescartarDestino("auth/login", "auth/cadastro", logado = false))
        assertFalse(deveDescartarDestino("evento/{id}", "auth/login", logado = false))
        assertFalse(deveDescartarDestino(null, "inicio", logado = false))
    }

    @Test fun loginLevaAoDestinoPendente() {
        assertEquals(AcaoSessao.SairDaAutenticacao("checkout/abc"), acaoAoMudarSessao(false, true, "auth/login", "checkout/abc"))
        assertEquals(AcaoSessao.SairDaAutenticacao(null), acaoAoMudarSessao(false, true, "auth/login", null))
    }

    @Test fun logoutEmRotaProtegidaVoltaParaInicio() {
        assertEquals(AcaoSessao.VoltarParaInicio, acaoAoMudarSessao(true, false, "ingressos", null))
        assertEquals(AcaoSessao.Nenhuma, acaoAoMudarSessao(true, false, "evento/{id}", null))
    }

    @Test fun semTransicaoNaoFazNada() {
        assertEquals(AcaoSessao.Nenhuma, acaoAoMudarSessao(true, true, "perfil", null))
        assertEquals(AcaoSessao.Nenhuma, acaoAoMudarSessao(false, false, "inicio", "perfil"))
    }
}
```

- [ ] **Step 2: Rodar e ver falhar**

Run: `.\gradlew.bat testDebugUnitTest --tests "br.com.pampatickets.JornadaLoginTest"`
Expected: falha de compilação (`Unresolved reference: exigeLogin` etc.).

- [ ] **Step 3: Implementar `JornadaLogin.kt`** com as assinaturas do bloco Interfaces. Prefixos protegidos: `checkout/`, `pagamento/`, `ingresso/`; rotas exatas protegidas: `perfil`, `ingressos`. `rotaAposPerderSessao` devolve `"inicio"` quando `exigeLogin(rotaAtual)`. `deveDescartarDestino` = `!logado && ehRotaDeAutenticacao(rotaAnterior) && !ehRotaDeAutenticacao(rotaAtual)`.

- [ ] **Step 4: Rodar e ver passar**

Run: `.\gradlew.bat testDebugUnitTest`
Expected: `BUILD SUCCESSFUL`, todos os testes (antigos e novos) passando.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/br/com/pampatickets/ui/participante/JornadaLogin.kt app/src/test/java/br/com/pampatickets/JornadaLoginTest.kt
git commit -m "Adiciona regras da jornada de login"
```

---

### Task 2: Painel de login

**Files:**
- Create: `app/src/main/java/br/com/pampatickets/ui/auth/LoginSheet.kt`

**Interfaces:**
- Consumes: `OrigemLogin` (Task 1).
- Produces: `@Composable fun LoginSheet(origem: OrigemLogin, onEntrarComEmail: () -> Unit, onFechar: () -> Unit)`.

- [ ] **Step 1: Implementar `LoginSheet`** com `ModalBottomSheet(onDismissRequest = onFechar)` (requer `@OptIn(ExperimentalMaterial3Api::class)`). Conteúdo, na ordem: título, subtítulo por origem, botão desativado do Google, `PampaButton("Entrar com e-mail e senha", onClick = onEntrarComEmail)`. Textos exatos em Global Constraints.
  - O botão do Google não usa `PampaOutlinedButton` (não aceita `enabled`): usar `OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp))` com `Icon(Icons.Filled.AccountCircle, null)`, o texto "Entrar com Google" e, depois, "em breve" em `MaterialTheme.typography.labelSmall`.
  - Margens: `Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp))`.
  - `onEntrarComEmail` é responsável por fechar o painel; o componente não guarda estado.

- [ ] **Step 2: Compilar**

Run: `.\gradlew.bat assembleDebug`
Expected: `BUILD SUCCESSFUL` (o componente ainda não é usado; isso é feito na Task 4).

- [ ] **Step 3: Commit**

```bash
git add app/src/main/java/br/com/pampatickets/ui/auth/LoginSheet.kt
git commit -m "Adiciona painel de login"
```

---

### Task 3: App abre nos eventos, com autenticação dentro da navegação do participante

**Files:**
- Modify: `app/src/main/java/br/com/pampatickets/MainActivity.kt` (Gate e `setContent`)
- Modify: `app/src/main/java/br/com/pampatickets/ui/auth/AuthScreens.kt` (remover `AuthNav`, rotas com prefixo `auth/`)
- Modify: `app/src/main/java/br/com/pampatickets/ui/participante/ParticipanteScreens.kt` (abas e `NavHost`)

**Interfaces:**
- Produces:
  - `sealed interface Gate { data object Carregando; data class Publico(val usuario: UsuarioResponse?); data class Organizador(val usuario: UsuarioResponse) }`
  - `fun NavGraphBuilder.rotasDeAutenticacao(nav: NavHostController, vm: AuthViewModel)` em `AuthScreens.kt`, registrando as 7 rotas `auth/*`.
  - `@Composable fun ParticipanteNav(container: AppContainer, usuario: UsuarioResponse?)`

- [ ] **Step 1: `MainActivity`.** `GateViewModel` mapeia `usuario == null` → `Publico(null)`, perfil `ORGANIZADOR` → `Organizador(usuario)`, senão → `Publico(usuario)`. `Carregando` mostra o `Splash` com `PersonaTheme.Marca`. `Publico` renderiza `PampaTicketsTheme(PersonaTheme.Participante) { ParticipanteNav(container, atual.usuario) }`. Não usar `key(...)` em volta do `ParticipanteNav`: a composição precisa sobreviver a `Publico(null)` → `Publico(usuario)`.

- [ ] **Step 2: `AuthScreens.kt`.** Remover `AuthNav`. Criar `rotasDeAutenticacao` com `composable("auth/login") { LoginScreen(vm, nav) }` etc. para as 7 telas. Trocar todas as rotas usadas em `navigate`/`popUpTo` para a versão `auth/` (`"cadastro"` → `"auth/cadastro"`, `popUpTo("login")` → `popUpTo("auth/login")` etc.). As funções de tela continuam `private`.
  - A `LoginScreen` ganha botão "Voltar" (`AuthScaffold("Entrar", { nav.popBackStack() })`), porque agora não é mais a raiz.

- [ ] **Step 3: `ParticipanteScreens.kt`.**
  - Aba `perfil`: rótulo "Conta", ícone `Icons.Filled.AccountCircle`.
  - `ParticipanteNav(container, usuario)`: obter `val authVm: AuthViewModel = viewModel(factory = container.authFactory)` e chamar `rotasDeAutenticacao(nav, authVm)` dentro do `NavHost`.
  - Provisório até a Task 4: se `usuario == null`, tocar em Ingressos ou Conta navega para `auth/login`.

- [ ] **Step 4: Verificar**

Run: `.\gradlew.bat assembleDebug testDebugUnitTest`
Expected: `BUILD SUCCESSFUL`.

Instalar e abrir no aparelho:
```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell pm clear br.com.pampatickets
adb shell am start -n br.com.pampatickets/.MainActivity
```
Expected: abre na aba Início, com a barra Início/Buscar/Ingressos/Conta. Tocar em Conta abre a tela "Entrar", e o Voltar dela retorna à Início.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/br/com/pampatickets/MainActivity.kt app/src/main/java/br/com/pampatickets/ui/auth/AuthScreens.kt app/src/main/java/br/com/pampatickets/ui/participante/ParticipanteScreens.kt
git commit -m "Abre o app na lista de eventos e move a autenticação para a navegação do participante"
```

---

### Task 4: Exigir login pelo painel e voltar ao destino

**Files:**
- Modify: `app/src/main/java/br/com/pampatickets/ui/participante/ParticipanteScreens.kt` (`ParticipanteNav`, `EventoRoute`)

**Interfaces:**
- Consumes: Task 1 (todas as funções), Task 2 (`LoginSheet`), Task 3 (`ParticipanteNav(container, usuario)`, rotas `auth/*`).
- Produces: `EventoRoute(container, nav, id, onContinuar: (String) -> Unit)`. O `EventoRoute` grava o `CartDraft` e depois chama `onContinuar("checkout/${evento.id}")`.

- [ ] **Step 1: Estado no `ParticipanteNav`.** `var destinoPendente by rememberSaveable { mutableStateOf<String?>(null) }` e `var painelAberto by rememberSaveable { mutableStateOf(false) }`.

- [ ] **Step 2: `navegarPara(destino: String)`** (função local). `"ingressos"` e `"perfil"` usam as mesmas opções de aba da barra (`popUpTo(start) { saveState = true }`, `launchSingleTop`, `restoreState`); qualquer outro destino usa `nav.navigate(destino)`.

- [ ] **Step 3: `exigirLogin(destino: String)`** (função local). Com `usuario != null`: `navegarPara(destino)`. Sem usuário: `destinoPendente = destino` (sobrescreve o anterior) e `painelAberto = true`.
  - A barra de abas chama `exigirLogin(id)` quando `exigeLogin(id)`; nas outras abas, mantém a navegação atual. Isso substitui o desvio provisório da Task 3.
  - `composable("evento/{id}")` passa `onContinuar = ::exigirLogin`.

- [ ] **Step 4: Painel.** Quando `painelAberto` for verdadeiro e houver `destinoPendente`, renderizar `LoginSheet(origemDoPainel(destino), onEntrarComEmail = { painelAberto = false; nav.navigate("auth/login") }, onFechar = { painelAberto = false; destinoPendente = null })`.

- [ ] **Step 5: Descartar o destino ao desistir.** Guardar a rota anterior (`remember { mutableStateOf<String?>(null) }`). Num `LaunchedEffect(route)`: se `deveDescartarDestino(anterior, route, usuario != null)`, `destinoPendente = null`; depois, atualizar a rota anterior.

- [ ] **Step 6: Reagir ao login.** Guardar `estavaLogado` com `remember { mutableStateOf(usuario != null) }`, para que a primeira composição já logada (app reaberto) não conte como transição. Num `LaunchedEffect(usuario?.id)`, calcular `acaoAoMudarSessao(estavaLogado, usuario != null, route, destinoPendente)` e atualizar `estavaLogado`. Para `SairDaAutenticacao(destino)`:

```kotlin
while (ehRotaDeAutenticacao(nav.currentBackStackEntry?.destination?.route)) {
    if (!nav.popBackStack()) break
}
destinoPendente = null
acao.destino?.let(::navegarPara)
```

  `VoltarParaInicio` fica para a Task 5 (deixar o ramo vazio aqui).

- [ ] **Step 7: Verificar**

Run: `.\gradlew.bat assembleDebug testDebugUnitTest`
Expected: `BUILD SUCCESSFUL`.

No aparelho, deslogado: tocar em Ingressos abre o painel com "Seus ingressos ficam na sua conta.", Google desativado, e a aba continua sendo Início. Arrastar o painel para baixo fecha sem trocar de aba. Evento → selecionar quantidade → "Continuar" abre o painel com "Para comprar ingressos, entre na sua conta.".
Com API disponível: "Entrar com e-mail e senha" → login → abre `checkout` do mesmo evento com as quantidades; o Voltar leva ao evento.

- [ ] **Step 8: Commit**

```bash
git add app/src/main/java/br/com/pampatickets/ui/participante/ParticipanteScreens.kt
git commit -m "Exige login pelo painel e devolve ao destino depois do login"
```

---

### Task 5: Sair da conta e sessão perdida

**Files:**
- Modify: `app/src/main/java/br/com/pampatickets/ui/participante/ParticipanteScreens.kt` (ramo `VoltarParaInicio` do Step 6 da Task 4)

**Interfaces:**
- Consumes: `AcaoSessao.VoltarParaInicio` (Task 1), efeito de sessão (Task 4).

- [ ] **Step 1: Implementar `VoltarParaInicio`.**

```kotlin
nav.popBackStack("inicio", inclusive = false)
listOf("ingressos", "perfil").forEach { nav.clearBackStack(it) }
```

`clearBackStack` descarta o estado salvo das abas, para que um novo login não restaure telas (e ViewModels) do usuário anterior (Review Focus 1). `destinoPendente` e `painelAberto` voltam para os valores iniciais.

- [ ] **Step 2: Verificar**

Run: `.\gradlew.bat assembleDebug testDebugUnitTest`
Expected: `BUILD SUCCESSFUL`.

No aparelho (com API): logar → aba Conta → "Sair" → cai na Início, deslogado. Tocar em Conta abre o painel, e não os dados antigos.

- [ ] **Step 3: Commit**

```bash
git add app/src/main/java/br/com/pampatickets/ui/participante/ParticipanteScreens.kt
git commit -m "Volta para a Início ao sair da conta ou perder a sessão"
```

---

### Task 6: Verificação de ponta a ponta no aparelho

Sem código novo. Rodar o roteiro de testes manuais do spec (seção "Manuais no aparelho", itens 1 a 6) num build instalado com `adb install -r` e com os dados do app limpos (`adb shell pm clear br.com.pampatickets`).

- [ ] **Step 1:** Itens 1 e 2 (não dependem de login). Registrar o resultado de cada um.
- [ ] **Step 2:** Confirmar que a API responde: `curl -s -o /dev/null -w "%{http_code}" <api.base.url>/api/eventos` deve retornar `200`. Se não retornar, apontar `api.base.url` no `local.properties` para o backend local, recompilar e reinstalar.
- [ ] **Step 3:** Itens 3 a 6, mais o cenário do Review Focus 1: Sair e logar com outro usuário → Ingressos e Conta mostram os dados do usuário novo.
- [ ] **Step 4:** Relatar os resultados item por item. Qualquer falha volta para a task dona do comportamento.

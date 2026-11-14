# Jornada de login e cadastro: app aberto para visitantes

Data: 2026-11-14
Status: aprovado no chat, aguardando revisão do documento

## Objetivo

Hoje quem abre o app cai na tela de login. A partir desta mudança, o app abre na lista de eventos, sem exigir login. O login só é pedido quando a pessoa tenta algo que precisa de conta (ver ingressos, ver a conta ou comprar). Depois do login, ela volta para onde estava.

### Critérios de sucesso

1. O app abre na aba Início, com a lista de eventos, sem ninguém logado.
2. Ver lista, busca e detalhe de evento funciona sem login.
3. As abas Ingressos e Conta e o botão "Continuar" do evento abrem a tela "Entre na sua conta" quando não há sessão.
4. A tela mostra "Entrar com Google" desativado ("em breve") e "Entrar com e-mail e senha", que abre a tela de login atual.
5. Depois do login, o participante vai para o destino que pediu. Quem estava comprando cai na compra do mesmo evento, com os ingressos que já tinha escolhido.
6. O organizador, ao fazer login, vai para a área de organizador, como hoje.
7. Sair da conta (ou perder a sessão) leva para a Início, deslogado.

### Fora do escopo

- Integração real com o Google (só o botão desativado).
- Edição de dados da conta.
- Qualquer mudança na área do organizador.

## Contexto atual

- `MainActivity` tem um `Gate` com `Loading`, `Out` e `In(usuario)`. `Out` mostra `AuthNav`, que começa em `login`. `In` mostra `ParticipanteNav` ou `OrganizadorNav` conforme o perfil.
- `ParticipanteNav` tem as abas `inicio`, `buscar`, `ingressos` e `perfil`, e as rotas `evento/{id}`, `checkout/{id}`, `pagamento/{id}` e `ingresso/{id}`.
- O backend libera sem autenticação `GET /api/eventos`, `GET /api/eventos/{id}` e `GET /api/eventos/{id}/lotes`. Pedidos, ingressos e cupons exigem usuário.
- O cliente HTTP só envia `Authorization` quando há token, então chamadas anônimas já funcionam.
- O botão "Continuar" no evento grava as quantidades em `container.cart` (`CartDraft`) antes de navegar para `checkout/{id}`.

## Design

### 1. Portão de entrada (`MainActivity`)

Novos estados do `Gate`:

- `Carregando`
- `Publico(usuario: UsuarioResponse?)`: ninguém logado, ou participante logado
- `Organizador(usuario: UsuarioResponse)`

`Publico` renderiza `ParticipanteNav(container, usuario)` com o tema `PersonaTheme.Participante`. `Organizador` renderiza `OrganizadorNav(container)`, como hoje.

A passagem de `Publico(null)` para `Publico(usuario)` mantém o mesmo ramo do `when`, então a composição do `ParticipanteNav` e o seu `NavController` são preservados. É isso que permite voltar para onde a pessoa estava.

### 2. Navegação pública (`ParticipanteNav`)

- Abas, nesta ordem: Início (`inicio`), Buscar (`buscar`), Ingressos (`ingressos`), Conta (`perfil`). A aba "Perfil" passa a se chamar "Conta" e usa o ícone `AccountCircle`. A rota continua `perfil`.
- Destino inicial: `inicio`.
- As telas de autenticação passam a ser rotas deste `NavHost`, sem barra de abas:
  `auth/login`, `auth/cadastro`, `auth/otp`, `auth/criada`, `auth/forgot`, `auth/codigo`, `auth/nova`.
- `AuthNav` é removido. As funções de tela em `ui/auth/AuthScreens.kt` continuam as mesmas, mas passam a navegar para as rotas com prefixo `auth/` e ficam visíveis dentro do módulo, para o `ParticipanteNav` poder usá-las.
- As telas de autenticação passam a usar o tema do participante.

O que exige login:

| Ação | Sem login | Com login |
|---|---|---|
| Início, Buscar, detalhe do evento | livre | livre |
| Aba Ingressos | abre a tela de entrada | lista os ingressos |
| Aba Conta | abre a tela de entrada | dados da conta e "Sair" |
| Botão "Continuar" no evento | abre a tela de entrada | vai para `checkout/{id}` |

`pagamento/{id}` e `ingresso/{id}` só são alcançáveis depois das ações acima e não ganham verificação própria.

### 3. Tela "Entre na sua conta" (`auth/entrar/{origem}`)

Revisado em 2026-11-14: o painel (`ModalBottomSheet`) virou uma tela inteira, sem barra de abas, na rota `auth/entrar/{origem}` (`rotaDeEntrada(destino)` monta a rota; `origemDaRota(argumento)` lê a origem, com `Conta` como padrão).

Conteúdo:

- Título: "Entre na sua conta".
- Subtítulo conforme a origem:
  - `Compra`: "Para comprar ingressos, entre na sua conta."
  - `Ingressos`: "Seus ingressos ficam na sua conta."
  - `Conta`: "Entre para ver seus dados e ingressos."
- Botão "Entrar com Google", desativado, com a indicação "em breve" e um ícone genérico. Não usa o logo do Google.
- Botão "Entrar com e-mail e senha": navega para `auth/login`.

"Voltar" (na barra ou do sistema) volta para a tela anterior. Como a rota começa com `auth/`, sair dela sem logar descarta o destino pendente, e o login desempilha a tela junto com as demais rotas `auth/*`.

### 4. Exigir login e voltar ao destino

O `ParticipanteNav` mantém com `rememberSaveable`:

- `destinoPendente: String?`: a rota que a pessoa queria abrir (`"checkout/{id}"`, `"ingressos"` ou `"perfil"`).

Função `exigirLogin(destino)`:

- Com usuário logado: navega direto para o destino (abas com as opções de aba atuais; `checkout/{id}` com navegação normal).
- Sem usuário: grava `destinoPendente = destino` e navega para `auth/entrar/{origem}`.

As abas Ingressos e Conta e o botão "Continuar" passam a chamar `exigirLogin`. No "Continuar", o `CartDraft` continua sendo gravado antes da chamada, então as quantidades estão disponíveis quando a compra abrir.

Quando `usuario` passa de `null` para um participante:

1. O app desempilha todas as entradas com rota `auth/*`, voltando para a tela de onde a pessoa saiu.
2. Se houver `destinoPendente`, navega para ele e o apaga.

Exemplo: Início → `evento/X` → "Continuar" → `auth/entrar/Compra` → `auth/login` → login → `checkout/X`. O Voltar a partir da compra leva a `evento/X`.

O destino pendente sobrevive a todo o caminho de autenticação, inclusive cadastro → código → conta criada → login e recuperação de senha.

Casos de borda:

- **Organizador fez login:** o `Gate` vai para `Organizador`, e o destino pendente se perde junto com a composição do `ParticipanteNav`.
- **A pessoa desistiu:** se ela sair de todas as telas `auth/*` sem logar, o `destinoPendente` é apagado.
- **Erro de login:** continua como hoje, com a mensagem na tela de login.

### 5. Sair da conta e sessão perdida

Quando `usuario` passa de um participante para `null` (por "Sair" ou porque a renovação do token falhou e a sessão foi limpa):

- Se a rota atual exige login (`perfil`, `ingressos`, `checkout/*`, `pagamento/*`, `ingresso/*`), o app navega para `inicio` e limpa a pilha.
- Caso contrário, a pessoa fica onde está.

O cache local de ingressos continua sendo apagado por `session.onCleared`. Isso não muda.

### 6. Regras de jornada (`ui/participante/JornadaLogin.kt`)

Funções puras, sem dependência de Compose, com testes unitários:

- `exigeLogin(rota: String): Boolean`
- `origemDoPainel(destino: String): OrigemLogin` (`Compra`, `Ingressos` ou `Conta`)
- `ehRotaDeAutenticacao(rota: String?): Boolean` (prefixo `auth/`)
- `rotaAposPerderSessao(rotaAtual: String?): String?` (`"inicio"` quando a rota atual exige login; `null` caso contrário)

## Testes

### Unitários

Um novo `JornadaLoginTest` cobre as funções da seção 6:

- Cada rota protegida e cada rota pública em `exigeLogin`.
- A origem certa para cada destino.
- `rotaAposPerderSessao` para rotas protegidas, rotas públicas e `null`.

Os testes existentes continuam passando.

### Manuais no aparelho

1. O app abre na Início, deslogado, e a lista de eventos carrega.
2. Ingressos e Conta abrem a tela de entrada. O botão do Google está desativado. Voltar retorna à aba atual.
3. Evento → "Continuar" → tela de entrada → e-mail e senha → login → cai na compra do mesmo evento, com as quantidades escolhidas. O Voltar leva ao evento.
4. Cadastro iniciado pela tela de entrada: depois de confirmar o e-mail e fazer login, a pessoa vai para o destino pendente.
5. Sair → volta para a Início, deslogado.
6. Organizador faz login pela tela de entrada → vai para a área de organizador.

## Riscos

- O staging (`api-staging.pampatickets.com.br`) respondia 404 e 502 em 2026-11-14. Os testes manuais 1 e 2 não dependem de login. Os testes 3 a 6 precisam de uma API funcionando. Se o staging continuar fora, dá para apontar o app para o backend local por `api.base.url` no `local.properties`.

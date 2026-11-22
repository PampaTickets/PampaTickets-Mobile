# Mapa do projeto

Guia para achar rápido qualquer coisa do app durante a apresentação: onde fica cada tela, cada botão e cada regra. Os caminhos de código são relativos a `app/src/main/java/br/com/pampatickets/`.

## Truque para achar qualquer botão em 10 segundos

Todo texto da tela está em `app/src/main/res/values/strings.xml`. Então:

1. No Android Studio, aperte **Ctrl+Shift+F** e procure o texto do botão (ex.: `Pagar`). Ele aparece no `strings.xml`, com um nome (ex.: `checkout_pagar`).
2. Clique no nome com o botão direito e escolha **Find Usages** (ou **Alt+F7**). Aparece a tela que usa o texto: é ali que o botão está.
3. Dentro do arquivo, **Ctrl+F12** lista as funções; o nome delas diz o pedaço da tela (ex.: `BarraDoTotal`, `CampoDoCupom`).

O começo do nome do texto já diz a tela: `checkout_` = finalizar compra, `scanner_` = scanner, `cupons_` = cupons, e assim por diante (lista completa na seção [Recursos](#recursos-pasta-res)).

## Como o app está organizado (arquitetura)

O app segue o padrão recomendado pelo Android, em camadas. Cada camada só conversa com a de baixo:

```
Tela (Compose)          ui/...Screen.kt       o que aparece e os toques
   ↓ chama funções
ViewModel               ui/...ViewModel.kt    guarda o estado da tela (StateFlow)
   ↓ chama
Repositório             data/...Repository.kt busca e envia dados
   ↓ chama
PampaApi (Retrofit)     data/PampaApi.kt      as rotas HTTP do backend
   ↓
Backend PampaTickets    (outro repositório: PampaTickets-Backend)
```

E ao lado:

- **`domain/`**: as regras de negócio puras (validar formulário, calcular, decidir status). Não dependem do Android, por isso dá para testar com teste unitário comum (`app/src/test/`).
- **`res/`**: textos (`strings.xml`), cores (`colors.xml`), tema da janela (`themes.xml`), fontes, imagens e ícone.

### Exemplo completo: o botão "Publicar evento"

1. **Tela**: `ui/eventos/GerenciarEventoScreen.kt`, função `ProximoPasso`, desenha `PampaButton(stringResource(R.string.gerenciar_publicar), onPublicar)`.
2. **ViewModel**: o toque chama `GerenciarEventoViewModel.publicar()` (`ui/eventos/GerenciarEventoViewModel.kt`).
3. **Repositório**: que chama `GestaoEventosRepository.publicar(eventoId)` (`data/GestaoEventosRepository.kt`).
4. **API**: que chama `PampaApi.publicarEvento` = `PATCH api/eventos/{id}/publicar` (`data/PampaApi.kt`).
5. **Regra**: o botão só aparece se `podePublicar(status)` (`domain/GestaoEventos.kt`) devolver verdadeiro, ou seja, se o evento está em rascunho.
6. **Texto**: "Publicar evento" está em `strings.xml`, com o nome `gerenciar_publicar`.

## Como o app começa

| O quê | Onde |
|---|---|
| Ponto de entrada do app | `MainActivity.kt`, `onCreate` |
| Decide se abre o app do participante ou do organizador | `MainActivity.kt`, `GateViewModel` (lê a sessão salva) |
| Tela de abertura com a logo | `ui/abertura/AberturaScreen.kt` |
| Monta todos os repositórios e ViewModels (injeção de dependência manual) | `AppContainer.kt` |
| Configuração da internet (endereço da API, token, renovação do login) | `data/Network.kt` |
| Permissões (internet, câmera, agenda) e nome do app | `app/src/main/AndroidManifest.xml` |
| Versões das bibliotecas | `gradle/libs.versions.toml` e `app/build.gradle.kts` |

## Pastas e arquivos

### Raiz do código

| Arquivo | Para que serve |
|---|---|
| `MainActivity.kt` | Abre o app, aplica o tema e escolhe participante ou organizador. |
| `AppContainer.kt` | Cria a API, os repositórios e as "fábricas" dos ViewModels. É onde tudo é ligado. |

### `data/`: conversa com o backend e com o aparelho

| Arquivo | Para que serve |
|---|---|
| `PampaApi.kt` | Lista de todas as rotas do backend que o app usa (Retrofit). |
| `ApiModels.kt` | Formato dos dados que vão e vêm da API (evento, lote, ingresso, cupom...). |
| `ApiCall.kt` | `ioApi { }`: transforma erro de rede ou do servidor em `ApiException` com uma mensagem para a tela. |
| `Network.kt` | Monta o Retrofit, põe o token no cabeçalho e renova o login quando vence. |
| `Repositories.kt` | Repositórios antigos: `AuthRepository` (login/cadastro), `CatalogRepository` (eventos e cupom no checkout), `OrderRepository` (pedido, pagamento, reembolso), `TicketRepository` (ingressos), `OrganizerRepository` (eventos do organizador, relatório, check-in). |
| `GestaoEventosRepository.kt` | Criar, editar, publicar, encerrar e cancelar evento; lotes; lista de participantes. |
| `CuponsRepository.kt` | Cupons de desconto do evento. |
| `CortesiasRepository.kt` | Cortesias (ingressos grátis). |
| `FotosRepository.kt` | Listar, enviar e excluir fotos do evento. |
| `EnderecoRepository.kt` | Busca de endereço no OpenStreetMap (Nominatim) para o formulário de evento. |
| `AgendaDoCelular.kt` | Coloca o evento do ingresso na agenda do Android. |
| `SessionStore.kt` | Guarda o login (token) criptografado no aparelho. |
| `PreferenciasStore.kt` | Guarda o tema escolhido e as opções da agenda. |
| `TicketDatabase.kt` | Banco local (Room) com os ingressos, para o QR Code abrir sem internet. |

### `domain/`: regras de negócio (testadas)

| Arquivo | Regras |
|---|---|
| `GestaoEventos.kt` | Validar formulário de evento e de lote (`problemaNoEvento`, `problemaNoLote`), montar o que vai para a API, ler e escrever data e hora, `podePublicar`, `podeEncerrar`. |
| `Cupons.kt` | Validar cupom (`problemaNoCupom`), código em maiúsculas, texto do desconto, selo do cupom (Ativo/Vencido/Esgotado). |
| `Participantes.kt` | Resumo de quem entrou, busca por nome, validar e-mail da cortesia. |
| `Busca.kt` | Filtros da aba Buscar: cidade, texto e ordem. |
| `Vitrine.kt` | Tela Início: filtros de período, eventos em destaque, saudação, preço no cartão, quando o ingresso vai para "Encerrados". |
| `Regras.kt` | Situação do lote (à venda, esgotado...), resultado do check-in, mensagem de erro do backend. |
| `Status.kt` | Texto e cor dos selos de status (ingresso, evento, pedido). |
| `Agenda.kt` | O compromisso que vai para a agenda e quando perguntar. |
| `Endereco.kt` | Nome curto do local a partir da busca de endereço. |
| `Mapa.kt` | Conta para posicionar a prévia do mapa. |
| `Fotos.kt` | Tipos e tamanho de foto aceitos. |
| `Formatacao.kt` | Dinheiro, datas, máscaras de CPF/CNPJ e celular. |
| `Tema.kt` | Escuro, claro ou o do sistema. |
| `Texto.kt` | O tipo `Texto`: como o ViewModel guarda uma frase do `strings.xml` (ver [Textos](#como-um-texto-chega-na-tela)). |

### `ui/`: telas

Cada pasta é uma área do app. O arquivo `...Screen.kt` desenha a tela e o `...ViewModel.kt` guarda o estado dela.

**Componentes usados em várias telas**

| Arquivo | Componentes |
|---|---|
| `ui/Components.kt` | `PampaButton`, `PampaOutlinedButton`, `PampaCard`, `StatusSelo`, `BotaoVoltar`, `PriceText`, `PampaLogo`, `StatusMessage`, `InfoRow`. |
| `ui/ComponentesDaVitrine.kt` | `CapaDoEvento`, `AvatarComIniciais`, `TituloDaSecao`, `LinhaComIcone`, `EstadoVazio`, `CartaoDeNumero`. |
| `ui/ComponentesDeGestao.kt` | `DialogoDeConfirmacao`, `CarregandoOuErro`, `CampoDeBusca`. |
| `ui/BarraDoTotal.kt` | Barra presa embaixo com o total e o botão (detalhe do evento e checkout). |
| `ui/Textos.kt` | `textoNaTela` (mostra um `Texto`) e `textoDoPreco` ("Grátis" ou "R$ 50,00"). |
| `ui/theme/Theme.kt` | Tema do app: monta as cores do Material a partir do `colors.xml`. |
| `ui/theme/Type.kt` | Fontes: Plus Jakarta Sans (títulos), Inter (texto), JetBrains Mono (números). |
| `ui/qr/QrImages.kt` | Gera a imagem do QR Code. |

**Participante**

| Tela | Arquivo | Funções principais |
|---|---|---|
| Navegação e abas de baixo | `ui/participante/ParticipanteScreens.kt` | `ParticipanteNav` (abas e rotas), `tabs` |
| Início (saudação, carrossel, filtros) | `ui/inicio/InicioScreen.kt` | `InicioRoute`, `CarrosselDeDestaques`, `CartaoEmProfundidade` (efeito 3D), `FiltrosDePeriodo`, `CartaoDeEvento` |
| Buscar | `ui/participante/ParticipanteScreens.kt` | `BuscaRoute`, `FiltrosDaBusca` |
| Detalhe do evento | `ui/participante/ParticipanteScreens.kt` | `EventoRoute`, `LoteLinha`, `SeletorDeQuantidade` |
| Fotos do evento (participante) | `ui/fotos/FotosParticipanteScreen.kt` | `SecaoDeFotosDoParticipante`, `GradeDeMiniaturas`, `FotoEmTelaCheia` |
| Prévia do mapa | `ui/mapa/PreviaDoMapa.kt` | `MapaDoEvento`, `abrirNoAppDeMapas` |
| Finalizar compra | `ui/compra/CheckoutScreen.kt` | `CheckoutRoute`, `ResumoDoPedido`, `CampoDoCupom`, `OpcaoDePagamento` |
| Pagamento (aguardando, aprovado) | `ui/participante/ParticipanteScreens.kt` | `PagamentoRoute` |
| Lista de ingressos | `ui/ingressos/MeusIngressosScreen.kt` | `MeusIngressosRoute`, `CartaoDeIngresso` |
| Ingresso com QR Code | `ui/ingressos/IngressoDetalheScreen.kt` | `IngressoDetalheRoute`, `IngressoDePapel`, `QrDoIngresso`, `Documentos`, `PedidoDeReembolso` |
| Conta (perfil, tema, sair) | `ui/participante/ParticipanteScreens.kt` | `PerfilRoute`, `EscolhaDeTema` |
| Agenda do celular | `ui/agenda/OpcoesDaAgenda.kt` | `PerguntaDaAgenda`, `ChaveDaAgenda` |
| ViewModels do participante | `ui/participante/ParticipanteModels.kt` | `CatalogoViewModel`, `EventoViewModel`, `CheckoutViewModel`, `PagamentoViewModel`, `IngressosViewModel`, `PerfilViewModel` |
| Quando exigir login | `ui/participante/JornadaLogin.kt` | `exigeLogin`, `rotaDeEntrada` |

**Login e cadastro (todos)**

| Tela | Arquivo | Funções |
|---|---|---|
| Entrar, login, cadastro, código por e-mail, recuperar senha | `ui/auth/AuthScreens.kt` | `EntrarScreen`, `LoginScreen`, `CadastroScreen`, `OtpScreen`, `ForgotScreen`, `CodigoResetScreen`, `NovaSenhaScreen` |
| Estado e chamadas | `ui/auth/AuthViewModel.kt` | `login`, `cadastrar`, `confirmar`, `reenviar` |

**Organizador**

| Tela | Arquivo | Funções principais |
|---|---|---|
| Navegação e abas de baixo | `ui/organizador/OrganizadorScreens.kt` | `OrganizadorNav`, `OrganizadorScaffold`, `labels` |
| Eventos (início do organizador) | `ui/organizador/EventosOrganizadorScreen.kt` | `EventosOrganizadorRoute`, `ResumoDosNumeros`, `EventoDaPortaria`, `CartaoDeEventoDoOrganizador` |
| Painel (vendas e check-ins) | `ui/organizador/OrganizadorScreens.kt` | `PainelRoute`, `ResumoDoPainel` |
| Scanner de check-in | `ui/organizador/OrganizadorScreens.kt` | `ScannerRoute`, `CameraPreview`, `ResultadoTela` |
| Mira e botões do scanner | `ui/organizador/ControlesDoScanner.kt` | `MolduraDeLeitura`, `ControlesDoScanner`, `CodigoDigitado` |
| Rotas das telas de um evento | `ui/organizador/RotasDoEvento.kt` | `rotasDoEvento` (mapa das rotas no comentário) |
| Gerenciar evento | `ui/eventos/GerenciarEventoScreen.kt` | `GerenciarEventoRoute`, `ProximoPasso` (publicar/encerrar), `AtalhosDoEvento`, `CartaoDoLote`, `MenuDoLote` |
| Criar/editar evento | `ui/eventos/EventoFormularioScreen.kt` | `EventoFormularioRoute`, `CamposDoEventoForm` |
| Calendário e relógio | `ui/eventos/CamposDeFormulario.kt` | `CampoDataHora`, `SeletorDeDia`, `SeletorDeHora` |
| Busca de endereço | `ui/eventos/CampoDeEndereco.kt` | `CampoDeEndereco`, `ListaDeSugestoes` |
| Criar/editar lote | `ui/eventos/LoteFormularioScreen.kt` | `LoteFormularioRoute`, `EscolhaDoTipo` |
| Cupons | `ui/promocoes/CuponsScreen.kt` e `CupomFormularioScreen.kt` | `CuponsRoute`, `CartaoDoCupom`, `CupomFormularioRoute` |
| Cortesias | `ui/promocoes/CortesiasScreen.kt` | `CortesiasRoute`, `FormularioDeCortesia` |
| Participantes | `ui/participantes/ParticipantesScreen.kt` | `ParticipantesRoute`, `LinhaDoParticipante` |
| Fotos do evento | `ui/fotos/FotosOrganizadorScreen.kt` | `FotosOrganizadorRoute`, `AreaDeEnvio`, `GradeDeFotos` |
| ViewModels do organizador | `ui/organizador/OrganizadorViewModel.kt` | `OrganizadorViewModel` (eventos, painel, PDF), `ScannerViewModel` (check-in) |

## Perguntas prováveis do professor

| Pergunta | Resposta |
|---|---|
| Onde está o botão **Pagar**? | `ui/compra/CheckoutScreen.kt`, `CheckoutRoute`, dentro de `BarraDoTotal` (`ui/BarraDoTotal.kt`). O toque chama `CheckoutViewModel.comprar`. |
| Onde está a lógica de **criar o pedido**? | `CheckoutViewModel.comprar` (`ui/participante/ParticipanteModels.kt`) → `OrderRepository` (`data/Repositories.kt`) → `POST api/pedidos`. |
| Onde o app **valida o cupom** no checkout? | `CheckoutViewModel.validarCupom` → `POST api/eventos/{id}/cupons/validar`. |
| Onde está a lógica do **check-in**? | `ScannerViewModel.ler` (`ui/organizador/OrganizadorViewModel.kt`) → `POST api/checkin`. O tipo de recusa (já usado, cancelado...) é decidido em `resultadoCheckin` (`domain/Regras.kt`). |
| Onde a **câmera lê o QR Code**? | `CameraPreview` em `ui/organizador/OrganizadorScreens.kt` (CameraX + ML Kit). |
| Onde o **QR Code do ingresso** é gerado? | `qrBitmap` em `ui/qr/QrImages.kt`, usado por `QrDoIngresso` em `ui/ingressos/IngressoDetalheScreen.kt`. |
| Por que o QR abre **sem internet**? | Os ingressos ficam no banco local Room: `data/TicketDatabase.kt`, salvos por `TicketRepository.refresh`. |
| Onde o app **pede login** antes de comprar? | `exigeLogin` em `ui/participante/JornadaLogin.kt`, usado em `ParticipanteNav`. |
| Onde o participante **vê as fotos**? | Seção no detalhe do evento (`EventoRoute`) chama `SecaoDeFotosDoParticipante` (`ui/fotos/FotosParticipanteScreen.kt`). Sem login, o convite abre `auth/entrar/Fotos`. Com login, `FotosParticipanteViewModel` → `FotosRepository.listar` → `GET api/eventos/{id}/fotos`. O toque abre `FotoEmTelaCheia`. |
| Onde fica o **token** de login? | `data/SessionStore.kt` (criptografado com Tink). A renovação automática está em `data/Network.kt` (`TokenAuthenticator`). |
| Onde está o **carrossel** da tela Início e o efeito? | `CarrosselDeDestaques` e `CartaoEmProfundidade` em `ui/inicio/InicioScreen.kt`. Quais eventos entram: `eventosEmDestaque` (`domain/Vitrine.kt`). |
| Onde estão as **regras do formulário de evento**? | `problemaNoEvento` em `domain/GestaoEventos.kt` (testado em `GestaoEventosTest`). |
| Onde está o **calendário** do formulário? | `CampoDataHora` em `ui/eventos/CamposDeFormulario.kt`. |
| Onde está a **busca de endereço**? | Tela: `ui/eventos/CampoDeEndereco.kt`. Busca: `data/EnderecoRepository.kt`. Espera 1 s antes de buscar: `EventoFormularioViewModel.buscarEnderecos`. |
| Onde o evento vai para a **agenda**? | `data/AgendaDoCelular.kt` (`adicionar`, `sincronizar`). Pergunta na tela: `PerguntaDaAgenda` (`ui/agenda/OpcoesDaAgenda.kt`). |
| Onde estão as **cores**? | `res/values/colors.xml`. O tema lê com `colorResource` em `ui/theme/Theme.kt`. |
| Onde estão as **fontes**? | Arquivos em `res/font/`; configuração em `ui/theme/Type.kt`. |
| Como funciona o **tema claro/escuro**? | Escolha salva em `data/PreferenciasStore.kt`; regra em `domain/Tema.kt`; aplicado em `MainActivity` com `PampaTicketsTheme`. |
| Onde estão as **rotas da API**? | `data/PampaApi.kt` (uma função por rota). |
| Onde troca o **endereço do servidor**? | `local.properties`, chave `api.base.url` (lido em `app/build.gradle.kts`). Sem ela, usa o staging. |
| Onde estão os **testes**? | `app/src/test/java/br/com/pampatickets/` (ver tabela abaixo). |

## Recursos (pasta `res`)

| Pasta/arquivo | Conteúdo |
|---|---|
| `values/strings.xml` | **Todos os textos do app** (398 frases e 4 plurais), em seções comentadas por tela. |
| `values/colors.xml` | Todas as cores (41), com o nome do token do site ao lado. Tema escuro (`escuro_*`), tema claro (`claro_*`), scanner e QR Code. |
| `values/themes.xml` e `values-v31/themes.xml` | Tema da janela do Android antes de o app desenhar (fundo e tela de abertura do Android 12+). |
| `font/` | Fontes Plus Jakarta Sans, Inter e JetBrains Mono (licenças em `licencas/`). |
| `drawable-nodpi/` | Logo (versão de texto claro e escuro) e arte de fundo da marca. |
| `mipmap-*/` | Ícone do app em cada tamanho de tela. |
| `xml/file_paths.xml` | Pasta liberada para abrir o PDF do relatório em outro app. |

Prefixos dos nomes no `strings.xml`:

| Prefixo | Onde aparece |
|---|---|
| `comum_` | Em várias telas (Voltar, Cancelar, Tentar de novo...) |
| `erro_` | Mensagens de erro e de validação |
| `status_` | Selos (Ativo, Publicado, Pago...) |
| `aba_`, `org_aba_` | Abas de baixo (participante e organizador) |
| `inicio_`, `buscar_`, `evento_`, `lote_` | Telas do participante antes da compra |
| `checkout_`, `pagamento_` | Compra |
| `ingressos_`, `ingresso_` | Lista e detalhe do ingresso |
| `conta_`, `auth_` | Conta, login e cadastro |
| `org_`, `painel_`, `scanner_` | Telas principais do organizador |
| `gerenciar_`, `form_` | Tela do evento e formulários de evento e lote |
| `cupons_`, `cupom_`, `cortesias_`, `participantes_`, `fotos_` | Telas de um evento do organizador |
| `fotos_participante_` | Galeria de fotos no detalhe do evento, para o participante |
| `agenda_`, `mapa_` | Agenda do celular e mapa |

## Como um texto chega na tela

**Na tela (Compose):** a tela pede a frase pelo nome.

```kotlin
Text(stringResource(R.string.checkout_titulo))                 // "Finalizar compra"
Text(stringResource(R.string.ingressos_ola, nomeDoUsuario))   // "Olá, %1$s" → "Olá, Igor"
pluralStringResource(R.plurals.quantidade_de_eventos, 3, 3)    // "3 eventos"
```

**No ViewModel e nas regras (`domain`):** eles não têm acesso ao `strings.xml` (isso exige o `Context` do Android). Por isso guardam só *qual* frase mostrar, no tipo `Texto` (`domain/Texto.kt`):

```kotlin
// domain/GestaoEventos.kt
campos.nome.trim().length !in 3..255 -> texto(R.string.erro_evento_nome)

// na tela
state.erro?.let { Text(textoNaTela(it)) }
```

`Texto` tem dois casos: `DoApp` (frase do `strings.xml`) e `DoServidor` (mensagem que o backend mandou pronta, como "Lote esgotado.", que não tem tradução no app).

**Para traduzir o app:** criar `res/values-en/strings.xml` com os mesmos nomes e as frases em inglês. O Android escolhe pelo idioma do aparelho; sem tradução, usa o português. Não precisa mudar código.

O que continua em português mesmo traduzindo: as mensagens de erro que vêm do backend, e as datas e valores, que usam o formato brasileiro (`domain/Formatacao.kt`, `Locale("pt", "BR")`).

## Fluxos da demonstração, arquivo por arquivo

**1. Participante compra o ingresso**
`InicioScreen` (toca no evento) → `EventoRoute` (escolhe quantidade, "Continuar") → login, se precisar (`JornadaLogin` + `AuthScreens`) → `CheckoutRoute` (cupom, forma de pagamento, "Pagar") → `PagamentoRoute` (espera aprovar, consultando a cada 3 s em `PagamentoViewModel`) → pergunta "Colocar na agenda?" (`PerguntaDaAgenda`).

**2. Participante mostra o QR Code**
Aba Ingressos (`MeusIngressosScreen`) → `IngressoDetalheRoute` (QR Code, brilho da tela no máximo em `BrilhoNoMaximo`).

**3. Organizador faz o check-in**
Aba Eventos ("Usar na portaria") → aba Scanner (`ScannerRoute` + `CameraPreview`) → `ScannerViewModel.ler` → `ResultadoTela` (verde "Entrou" ou vermelho com o motivo).

**4. Organizador vê o resumo e publica fotos**
Aba Painel (`PainelRoute`) → "Fotos do evento" (`FotosOrganizadorRoute`, seletor de fotos do Android).

## Testes (`app/src/test/java/br/com/pampatickets/`)

Rodar todos: `./gradlew testDebugUnitTest`.

| Teste | O que confere |
|---|---|
| `GestaoEventosTest` | Formulário de evento e de lote, datas, fuso horário. |
| `CuponsTest` | Validação e selo dos cupons. |
| `ParticipantesEBuscaTest` | Participantes, cortesias, lotes e filtros da busca. |
| `AgendaTest` | O que vai para a agenda e quando perguntar. |
| `EnderecoTest` | Busca de endereço e nome curto do local. |
| `MapaTest` | Conta da prévia do mapa. |
| `FotosTest` | Tipos e tamanho de foto. |
| `FotosParticipanteViewModelTest` | Galeria do participante: vazia, com fotos e com erro. |
| `VitrineTest` / `VitrineFormatacaoTest` | Tela Início: filtros, destaques, saudação, preço. |
| `RegrasTest` | Situação do lote, check-in, dinheiro, datas, mensagem de erro do backend. |
| `StatusTest` | Selos de status. |
| `TemaTest` | Escolha do tema. |
| `JornadaLoginTest` | Quando o app pede login e para onde volta. |
| `CatalogoViewModelTest` | Lista de eventos: vazia, com erro e com eventos. |
| `PampaApiFalsa` | Não é teste: é uma API de mentira usada pelos testes. |

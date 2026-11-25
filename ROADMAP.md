# Roteiro do trabalho final

Atualizado em 2026-11-22. Grupo: Marco e Igor.

**Objetivo:** entregar e apresentar um app que conta uma história só, do começo ao fim:

> O participante compra o ingresso → mostra o QR Code na portaria → o organizador faz o check-in → o organizador publica as fotos do evento → o participante abre o app e vê as fotos.

**Regra:** nada de mudança na API. Usamos só o que o backend já oferece. Por isso a compra de fotos fica de fora: a galeria existe, a venda não.

## Como trabalhamos

- Cada tarefa abaixo tem um responsável. Antes de começar, troque o `Status` para `Em andamento` num commit pequeno.
- **Uma branch e um PR por tarefa:** `feature/<ID>-descricao-curta` (ex.: `feature/M3-galeria`). O outro revisa o PR. No merge, marque `Feita`.
- **Telas novas ficam em arquivos novos** (`ui/fotos/`). Nos arquivos que já existem, mexa só no necessário para ligar a tela (rota e botão). Isso evita conflito de merge entre nós dois.
- **Pronto** = build e testes passando, conferido no aparelho e PR revisado.
- Commits e PRs seguem o [CLAUDE.md](CLAUDE.md): sem co-autoria nem assinatura de IA.

## Telas do app

| # | Tela | Quem usa | Situação |
|---|---|---|---|
| 1 | Login, cadastro e recuperação de senha | Todos | Já existe |
| 2 | Início (lista e busca de eventos) | Participante | Já existe |
| 3 | Detalhe do evento | Participante | Já existe, ganha a seção de fotos |
| 4 | Compra e pagamento | Participante | Já existe |
| 5 | Meus ingressos, com QR Code | Participante | Já existe |
| 6 | **Fotos do evento** (grade e tela cheia) | Participante | **Em andamento (M3)** |
| 7 | Eventos (escolher o evento da portaria) | Organizador | Já existe |
| 8 | Painel (resumo de vendas e check-ins) | Organizador | Já existe, ganha o botão de fotos |
| 9 | Scanner de check-in | Organizador | Já existe |
| 10 | **Fotos do evento** (enviar, ver e excluir) | Organizador | **Nova (I3)** |

## Tarefas

### Etapa 1 — Base (os dois em paralelo)

| ID | Tarefa | Quem | Depende de | Status |
|---|---|---|---|---|
| M1 | Base das fotos | Marco | — | Feita |
| M2 | Contas de teste e dados no staging | Marco | — | Feita |
| I1 | Corrigir o carregamento infinito com lista vazia | Igor | — | Feita |
| I2 | CI no GitHub Actions | Igor | — | Feita |

- **M1:** adicionar o Coil para carregar imagem por URL. Criar `FotoResponse` em `data/ApiModels.kt` (`id`, `evento_id`, `url_thumbnail`, `url_original`, `publicado_em`). Adicionar em `data/PampaApi.kt`:
  - `GET api/eventos/{id}/fotos`;
  - `POST api/eventos/{id}/fotos` (multipart, campo `files`);
  - `DELETE api/fotos/{id}`.

  Criar um `FotosRepository` com listar, enviar e excluir. Pronto quando as duas telas da etapa 2 conseguem usar o repositório. Sem tela nesta tarefa.
- **M2:** no staging, uma conta de participante e uma de organizador, mais um evento publicado com lotes e algumas fotos (o backend tem `python -m app.db.seed`). As senhas ficam fora do repositório, combinadas entre nós.
- **I1:** com a lista vazia, a Início fica carregando para sempre. O `CatalogRepository.events` é um `StateFlow`: vazio antes e vazio depois não emite, então o `CatalogoViewModel` nunca desliga o carregamento. Pronto quando a lista vazia mostra "Nenhum evento por aqui" e o erro de rede mostra "Tentar de novo", com teste.
- **I2:** um workflow que roda `./gradlew testDebugUnitTest assembleDebug` com JDK 25 em todo PR. Pronto quando um PR com teste quebrado fica vermelho.

### Etapa 2 — Telas novas (depois do M1)

| ID | Tarefa | Quem | Depende de | Status |
|---|---|---|---|---|
| M3 | Galeria de fotos do participante | Marco | M1 | Feita |
| I3 | Fotos do evento no organizador | Igor | M1 | Feita |
| I5 | Criar e gerenciar eventos pelo celular | Igor | — | Feita |
| I6 | Redesenho das telas no estilo da landing page | Igor | I5 | Feita |
| I7 | Formulário de evento com calendário, horário e busca de endereço | Igor | I5 | Feita |
| I8 | Prévia do mapa no detalhe do evento | Igor | I7 | Feita |
| I9 | Funcionalidades do site que faltavam no app | Igor | I5 | Feita |
| I10 | Revisão visual e de usabilidade | Igor | I9 | Feita |
| I11 | Eventos dos ingressos na agenda do celular | Igor | I10 | Feita |
| I12 | Textos no strings.xml, cores no colors.xml e mapa do projeto | Igor | I11 | Feita |

- **M3:** seção "Fotos" no detalhe do evento.
  - Sem login, mostra um convite que abre a tela "Entre na sua conta" (a API só mostra fotos para quem está logado).
  - Com login, mostra uma grade de miniaturas (`url_thumbnail`). O toque abre a foto em tela cheia (`url_original`).
  - Estados: carregando, "Ainda não há fotos deste evento" e erro com "Tentar de novo".
- **I3:** botão "Fotos do evento" no Painel, para o evento escolhido na aba Eventos. Ele abre uma tela com:
  - a grade das fotos;
  - um botão para enviar, que usa o seletor de fotos do Android (jpeg, png ou webp, até 10 MB cada, várias de uma vez);
  - excluir pela foto, com confirmação.

  Estados: vazio, enviando e erro. A mensagem de erro do backend aparece para o usuário (tipo inválido, arquivo grande demais).
- **I5:** (incluída depois, a pedido do Igor) o organizador cria e gerencia o evento pelo celular, só com rotas que o backend já tem:
  - botão "Novo evento" na aba Eventos e formulário de criar/editar (o evento nasce em rascunho);
  - botão "Gerenciar" em cada evento: publicar, cancelar (o backend não apaga evento), editar e abrir as fotos;
  - lotes do evento: listar, criar e excluir.

  Rotas usadas: `POST/PUT api/eventos`, `PATCH .../publicar` e `.../cancelar`, `GET api/organizador/eventos/{id}` e `.../lotes`, `POST api/eventos/{id}/lotes`, `DELETE api/lotes/{id}`.
- **I6:** (incluída depois, a pedido do Igor) redesenho das telas, com referência de organização em apps de ingresso e o estilo da landing page (arte escura, verde da marca, números em mono):
  - abertura com a logo ao abrir o app (`ui/abertura/`);
  - Início do participante com saudação, carrossel de destaques, filtros por período e cartões com capa (`ui/inicio/`);
  - Ingressos com abas Ativos/Encerrados e convite quando não há ingresso (`ui/ingressos/`);
  - tela inicial do organizador com números, evento da portaria e atalhos (`ui/organizador/EventosOrganizadorScreen.kt`) e Painel em cartões.

  **Atenção, Marco:** a I6 mexe no `ParticipanteScreens.kt` (Início, Buscar, detalhe do evento). Faça a M3 em cima dela para evitar conflito. Favoritos ficaram de fora: a API não tem essa rota.
- **I7:** (incluída depois, a pedido do Igor) deixar o formulário de evento igual ao do site:
  - datas de evento e de lote escolhidas no calendário e no relógio, em vez de digitadas;
  - campo Local com busca de endereço: sugestões enquanto digita, que preenchem local, endereço completo, latitude e longitude. Usa o Nominatim (OpenStreetMap), o mesmo serviço do site: é gratuito, sem chave, e não é a nossa API;
  - "Ver no mapa" abre o local no app de mapas do aparelho.

  O backend já aceitava `latitude` e `longitude` no evento; o app é que não mandava. Com isso, o botão de mapa do detalhe do evento passa a aparecer para eventos criados pelo celular.
- **I8:** (incluída depois, a pedido do Igor) no detalhe do evento, seção "Local" com o endereço completo e uma prévia do mapa com um alfinete no local (`ui/mapa/`). Tocar na prévia ou em "Ver no mapa" abre o app de mapas do celular (Google Maps ou outro); sem app de mapas, abre o Google Maps no navegador. A prévia usa as imagens do OpenStreetMap, carregadas pelo Coil: não precisa de chave do Google nem de biblioteca nova. Só aparece em eventos com latitude e longitude.

  **Atenção, Marco:** a I8 mexe no detalhe do evento em `ParticipanteScreens.kt` (troca o antigo botão "Como chegar" pela seção "Local"). A M3 também mexe ali.
- **I9:** (incluída depois, a pedido do Igor) trazer para o app o que o site do MVP já fazia, só com rotas que o backend já tem:
  - organizador, na tela do evento: editar lote, ligar e desligar as vendas do lote, encerrar o evento, cupons (criar, editar, ligar/desligar e excluir), cortesias (emitir e cancelar) e lista de participantes com busca;
  - Painel: cortesias por lote;
  - participante, aba Buscar: filtro por cidade e ordem por data ou nome.

  Rotas novas no app: `PATCH .../encerrar`, `PUT api/lotes/{id}`, `PATCH .../ativar` e `.../desativar`, `GET/POST api/eventos/{id}/cupons`, `PUT/DELETE api/cupons/{id}`, `GET/POST api/eventos/{id}/cortesias`, `DELETE api/cortesias/{id}` e `GET api/organizador/eventos/{id}/ingressos`. O site não usa `pedidos/meus` nem cancelar pedido em nenhuma tela, então isso ficou de fora.
- **I10:** (incluída depois, a pedido do Igor) revisão visual e de usabilidade, no estilo da landing page. Inclui o carrossel de destaques em profundidade (até 10 eventos, o atual na frente e os vizinhos atrás) e a tela do evento do organizador reorganizada.
- **I11:** (incluída depois, a pedido do Igor) o evento do ingresso vai para a agenda do celular, sem mudar a API:
  - quando chega um ingresso novo (pagamento aprovado ou cortesia), aparece na tela "Colocar na agenda?". Ao confirmar, o evento entra na agenda principal, com lembretes 1 dia e 2 horas antes, sem abrir outro app. Na primeira vez, o Android pede a permissão. "Agora não" não pergunta de novo sobre aquele evento;
  - a pergunta só vale para ingresso emitido nas últimas 24 horas, para quem já tinha ingressos não receber uma pergunta para cada um;
  - na aba Conta, "Agenda sem perguntar" coloca todo ingresso novo sozinho;
  - no ingresso, "Adicionar à agenda" abre o app de agenda preenchido, sem pedir permissão.

  O ingresso só traz o início do evento, então o compromisso dura 3 horas. A **Carteira do Google** ficou de fora: o passe precisa ser assinado no servidor com uma conta de emissor aprovada pelo Google, ou seja, precisa de rota nova no backend.
- **I12:** (incluída depois, a pedido do Igor, como o professor mostrou em aula) organização para a apresentação:
  - todos os textos das telas em `res/values/strings.xml` (seções comentadas por tela), usados com `stringResource`. Para traduzir, basta criar `values-en/strings.xml`. Regras e ViewModels guardam a frase no tipo `Texto` (`domain/Texto.kt`);
  - todas as cores em `res/values/colors.xml`; o `Theme.kt` e o `themes.xml` leem de lá;
  - `docs/MAPA-DO-PROJETO.md`: onde fica cada tela, botão e regra, com as perguntas prováveis do professor.

### Etapa 3 — Fechamento

| ID | Tarefa | Quem | Depende de | Status |
|---|---|---|---|---|
| M4 | Testar no aparelho os fluxos do participante | Marco | M2, M3 | Livre |
| M5 | Atualizar o README | Marco | — | Feita |
| I4 | Testar no aparelho os fluxos do organizador | Igor | M2, I3 | Em andamento |
| A1 | Roteiro da demonstração | Os dois | M4, I4 | Livre |

- **M4:** comprar, pagar, ver o ingresso, ver as fotos e sair. Inclui os testes manuais do [spec da jornada de login](docs/superpowers/specs/2026-11-14-jornada-login-design.md#manuais-no-aparelho). Cada falha vira uma linha nova aqui.
- **M5:** o README ainda fala em "JDK 17" e diz que o repositório não foi compilado. Trocar por JDK 25 e pelo passo a passo para rodar o app, e incluir um link para este roteiro.
- **I4:** escolher o evento, conferir o painel, fazer o check-in de um ingresso válido e de um já usado, enviar e excluir fotos. Conferir se o tema claro do organizador está legível.
  - Falha encontrada: no tema claro, abrir o Scanner trocava o app inteiro para o escuro de repente. Corrigido: só a área da câmera é escura; barras, textos e o campo de código seguem o tema.
- **A1:** ensaio da demonstração abaixo, sem slides. O Marco apresenta o lado do participante; o Igor, o do organizador e o scanner.

## Roteiro da demonstração

O roteiro completo da apresentação (falas, tempos, checklist e perguntas prováveis) está em [docs/ROTEIRO-APRESENTACAO.md](docs/ROTEIRO-APRESENTACAO.md).

1. Participante: entra no app, abre o evento e compra um ingresso.
2. Participante: abre "Ingressos" e mostra o QR Code.
3. Organizador, em outro aparelho: escolhe o evento, lê o QR no scanner e mostra o check-in aceito. Lê de novo e mostra "já utilizado".
4. Organizador: no Painel, mostra o resumo atualizado e envia fotos do evento.
5. Participante: volta ao evento e vê as fotos.

Use as contas da tarefa M2. Para não depender do pagamento ao vivo, deixe um ingresso já pago na conta de teste.

## Fora do escopo da disciplina

O web continua fazendo a gestão. Estes itens ficam para depois:

- **Compra de fotos:** a API não tem endpoint de compra.
- ~~Cupons, cortesias, editar e ativar/desativar lote, lista de participantes~~: entraram na I9, a pedido do Igor.
- **Financeiro detalhado:** o resumo do Painel (agora com cortesias por lote) já basta para a demonstração.
- **Fotógrafo como perfil próprio:** hoje quem publica as fotos é o organizador.
- **Login com Google, edição da conta, check-in sem internet, Google Wallet e Play Store:** precisam de backend novo ou de configuração externa.

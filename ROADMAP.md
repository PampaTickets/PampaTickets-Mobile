# Roteiro do app

Atualizado em 2026-11-14. Quem mexe no código: Marco e Igor.

**Meta:** paridade com o web (`PampaTickets-MVP/frontend`). Tudo o que o web faz e o backend já oferece passa a existir no app. O que depende de backend novo fica na fase 3.

## Como usar esta lista

- **Fila única, sem dono fixo.** Pegue a primeira tarefa `Livre` da fase atual cujas dependências estejam `Feita`.
- **Antes de começar**, troque `Quem` e `Status` (`Em andamento`) num commit pequeno, só com essa mudança, e avise o outro. Assim os dois nunca pegam a mesma tarefa.
- **Uma branch e um PR por tarefa:** `feature/<ID>-descricao-curta` (ex.: `feature/O4-lotes`). No merge, marque `Feita`.
- **Tamanho:** P = até 1 dia, M = 2 a 3 dias, G = cerca de uma semana. Se uma tarefa G crescer, divida em duas linhas aqui antes de seguir.
- **Pronto** = build e testes passando, critérios da tarefa conferidos no aparelho e PR revisado pelo outro.
- Commits e PRs seguem o [CLAUDE.md](CLAUDE.md): sem co-autoria nem assinatura de IA.

## O que o app já faz

- **Participante:** catálogo, busca por texto, detalhe do evento, cupom, checkout, pagamento (PIX, boleto, cartão) com acompanhamento, carteira com QR salvo no aparelho, PDF do ingresso, certificado, reembolso, conta e sair.
- **Login:** app aberto para visitantes, tela "Entre na sua conta" (Google desativado), login, cadastro com confirmação de e-mail, recuperação de senha.
- **Organizador:** lista de eventos, resumo do relatório e scanner de check-in.

---

## Fase 0 — Base (fazer primeiro: destrava o trabalho em dupla)

| ID | Tarefa | Tam. | Depende de | Quem | Status |
|---|---|---|---|---|---|
| B1 | CI no GitHub Actions: build e testes em todo PR | P | — | — | Livre |
| B2 | Dividir `ParticipanteScreens.kt` e `OrganizadorScreens.kt` em um arquivo por tela | M | — | — | Livre |
| B3 | Contas de teste e dados no staging | P | — | — | Livre |
| B4 | Corrigir o carregamento infinito com lista de eventos vazia | P | — | — | Livre |
| B5 | Testar no aparelho os fluxos com login | M | B3 | — | Livre |
| B6 | Conferir o tema claro do organizador | P | B3 | — | Livre |
| B7 | Atualizar o README | P | — | — | Livre |

- **B1:** um workflow que roda `./gradlew testDebugUnitTest assembleDebug` com JDK 25 em todo PR. Pronto quando um PR com teste quebrado fica vermelho.
- **B2:** os dois arquivos concentram quase todas as telas (616 e 318 linhas), e quase toda tarefa abaixo mexe neles. Separar antes evita conflito de merge o tempo todo. Só mover código, sem mudar comportamento. Pronto quando o app se comporta igual e cada tela está no seu arquivo.
- **B3:** uma conta de participante, uma de organizador e um evento publicado com lotes, no staging (o backend tem `python -m app.db.seed`). As senhas ficam fora do repositório, num cofre ou mensagem combinada entre vocês.
- **B4:** com a lista vazia, a Início fica carregando para sempre. O `CatalogRepository.events` é um `StateFlow`: vazio antes e vazio depois não emite, então o `CatalogoViewModel` nunca desliga o carregamento. Pronto quando a lista vazia mostra "Nenhum evento por aqui" e o erro de rede mostra "Tentar de novo". Incluir teste.
- **B5:** os 6 testes manuais do [spec da jornada de login](docs/superpowers/specs/2026-11-14-jornada-login-design.md#manuais-no-aparelho). O mais importante: evento → "Continuar" → login → cai na compra com as quantidades escolhidas. Cada falha vira uma linha nova nesta lista.
- **B6:** entrar como organizador e conferir contraste e legibilidade no tema claro (verde-petróleo `#0D5C4C`), que ninguém viu desde a troca de identidade visual.
- **B7:** o README diz "JDK 17" e "este repositório não foi compilado aqui", e as duas coisas estão desatualizadas. O projeto usa JDK 25 pelo toolchain do Gradle. Incluir um link para este roteiro.

## Fase 1 — Participante

| ID | Tarefa | Tam. | Depende de | Quem | Status |
|---|---|---|---|---|---|
| P1 | Galeria de fotos na tela do evento | M | B2 | — | Livre |
| P2 | Meus pedidos, com cancelamento de pedido pendente | M | B2 | — | Livre |
| P3 | Filtro por cidade na busca | P | B2 | — | Livre |

- **P1:** `GET /api/eventos/{id}/fotos`. O backend exige login para ver as fotos (URLs assinadas). Sem login, a seção mostra um convite que abre a tela "Entre na sua conta". Grade de miniaturas, toque abre a foto em tela cheia, com opção de baixar.
- **P2:** `GET /api/pedidos/meus` numa lista com status (pendente, pago, cancelado, reembolsado). Um pedido pendente reabre o pagamento (`pagamento/{id}`) e pode ser cancelado (`POST /api/pedidos/{id}/cancelar`, com confirmação). Entra pela aba Conta.
- **P3:** como no web (`SearchPage`): cidade extraída do campo `local`, lista de cidades a partir dos eventos, "Limpar filtros" e mensagem quando nada combina.

## Fase 2 — Organizador

O1 é a base das outras: cria a tela do evento onde cada seção vai entrar.

| ID | Tarefa | Tam. | Depende de | Quem | Status |
|---|---|---|---|---|---|
| O1 | Tela do evento do organizador, com seções e ações | M | B2 | — | Livre |
| O2 | Participantes do evento | P | O1 | — | Livre |
| O3 | Financeiro: resumo e PDF do relatório | P | O1 | — | Livre |
| O4 | Lotes: criar, editar, ativar/desativar e excluir | G | O1 | — | Livre |
| O5 | Criar e editar evento | G | O1 | — | Livre |
| O6 | Cupons: criar, editar e excluir | M | O1 | — | Livre |
| O7 | Cortesias: emitir, listar e excluir | M | O1 | — | Livre |
| O8 | Fotos: enviar, listar e excluir | M | O1 | — | Livre |

- **O1:** `GET /api/organizador/eventos/{id}`. A tela mostra os dados do evento e dá acesso a Participantes, Lotes, Cupons, Cortesias, Financeiro, Fotos e Check-in. Ações: publicar, encerrar e cancelar (`PATCH /api/eventos/{id}/publicar|encerrar|cancelar`), sempre com confirmação. Cancelar explica o efeito nos ingressos vendidos.
- **O2:** `GET /api/organizador/eventos/{id}/ingressos`, com busca por nome e indicação de quem já fez check-in.
- **O3:** levar o resumo que hoje fica no painel para a seção do evento e adicionar o download do PDF (`GET /api/organizador/eventos/{id}/relatorio`). O PDF vem direto da API, com o token, então precisa ser baixado pelo app e aberto num visualizador. Não dá para abrir só a URL.
- **O4:** `GET /api/organizador/eventos/{id}/lotes`, `POST /api/eventos/{id}/lotes`, `PUT` e `DELETE /api/lotes/{id}`, `PATCH /api/lotes/{id}/ativar|desativar`. Formulário com nome, preço, quantidade e período de venda.
- **O5:** `POST /api/eventos` e `PUT /api/eventos/{id}`. Formulário com nome, descrição, local, início e fim. Um evento novo nasce como rascunho e é publicado em O1.
- **O6:** `GET` e `POST /api/eventos/{id}/cupons`, `PUT` e `DELETE /api/cupons/{id}`.
- **O7:** `GET` e `POST /api/eventos/{id}/cortesias`, `DELETE /api/cortesias/{id}`.
- **O8:** `POST /api/eventos/{id}/fotos` (multipart; tipos jpeg, png e webp, até 10 MB), escolhendo da galeria ou da câmera. Lista com exclusão (`DELETE /api/fotos/{id}`).

**Componentes compartilhados:** O4 e O5 precisam de campo de data e hora e de campo de dinheiro. Quem chegar primeiro cria em `ui/Components.kt`, e o outro reaproveita. Confira os campos e as validações no formulário do web (`CreateEventPage`, `LotesPage`) antes de começar.

## Fase 3 — Depois da paridade

Precisam de backend novo ou de uma decisão antes de entrar na fila.

| ID | Tarefa | Depende de |
|---|---|---|
| D1 | Login com Google | Endpoint no backend e projeto no Google Cloud |
| D2 | Edição de dados da conta | Endpoint no backend |
| D3 | Testes automatizados de UI nos fluxos de compra e check-in | Decidir a ferramenta (Compose UI Test) |
| D4 | Check-in sem internet | Decidir como sincronizar com o backend |
| D5 | Ingresso no Google Wallet | Conta de emissor no Google |
| D6 | Publicação na Play Store | Assinatura do app, política de privacidade e ficha da loja |

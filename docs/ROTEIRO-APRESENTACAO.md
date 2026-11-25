# Roteiro da apresentação

Apresentação do trabalho final: PampaTickets Mobile. Marco e Igor.

Os tempos são uma sugestão para cerca de 15 minutos. Ajustem ao tempo que o professor der: se faltar, corte a parte 4 (código) primeiro.

| Parte | Quem | Tempo |
|---|---|---|
| 1. Problema e proposta | Marco | 2 min |
| 2. Como o app foi feito | Igor | 3 min |
| 3. Demonstração ao vivo | Os dois | 6 min |
| 4. Um trecho de código | Igor | 2 min |
| 5. Limites e próximos passos | Marco | 1 min |
| 6. Perguntas | Os dois | o resto |

---

## Antes de começar (checklist)

Fazer uns 15 minutos antes, com calma:

- [ ] **Dois celulares carregados**, com o app instalado na versão da `main`. Um logado como **participante**, outro como **organizador**.
- [ ] **Abrir o app e navegar um pouco** nos dois. O staging demora para "acordar" (10 a 12 s na primeira chamada). Se aparecer "Não foi possível concluir", tocar em "Tentar de novo".
- [ ] **Ingresso já pago** na conta do participante, para o evento da demonstração. O PIX não mostra o QR Code (ver parte 5), então não dá para pagar ao vivo.
- [ ] No celular do organizador: **"Usar na portaria"** já tocado no evento da demonstração e **permissão de câmera** já concedida.
- [ ] **Uma foto qualquer** na galeria do celular do organizador, para enviar na demonstração.
- [ ] Brilho da tela no máximo no celular do participante (o scanner lê melhor) e modo "não perturbe" ligado nos dois.
- [ ] Se for espelhar a tela: testar o espelhamento antes.
- [ ] Plano B aberto no notebook: o README do repositório com os prints das telas.

---

## 1. Problema e proposta (Marco)

- Em eventos esportivos pequenos e médios (corrida de rua, campeonato amador), o ingresso fica numa plataforma e as fotos ficam espalhadas: link no Instagram, Google Drive, grupo de WhatsApp. Quem correu precisa caçar a própria foto.
- **PampaTickets** junta as duas coisas: o organizador vende o ingresso, faz o check-in por QR Code e, depois, publica as fotos. Quem esteve lá encontra as fotos no mesmo app em que comprou o ingresso.
- A plataforma já tem um site e uma API. **O nosso trabalho é o app Android**, que usa essa API.

## 2. Como o app foi feito (Igor)

- **Kotlin + Jetpack Compose + Material 3**, app nativo Android.
- **Arquitetura em camadas (MVVM)**, cada uma só fala com a de baixo:
  - **Tela** em Compose (o que aparece e os toques)
  - **ViewModel** com `StateFlow` (o estado da tela)
  - **Repositório** (busca e envia dados)
  - **Retrofit** (as rotas HTTP da API)
- **`domain/`**: regras puras (validação, status, cálculo), testadas com testes unitários.
- **Dados no aparelho**: o ingresso fica salvo (Room), então o QR abre mesmo sem internet. A sessão fica guardada com criptografia.
- **Qualidade**: testes unitários e CI no GitHub Actions rodando build e testes em todo PR.
- **Regra do projeto**: não mexer na API. O app usa só o que o backend já oferece.

Mostrar no slide ou falar: o diagrama de camadas do [MAPA-DO-PROJETO.md](MAPA-DO-PROJETO.md).

## 3. Demonstração ao vivo (os dois)

A história completa, do ingresso às fotos.

| # | Quem | O que fazer | O que falar |
|---|---|---|---|
| 1 | Marco (participante) | Início → abrir o evento da demonstração | Catálogo, filtros, detalhe com mapa e fotos. |
| 2 | Marco | Escolher um lote → **Continuar** → mostrar a tela **Finalizar compra** (PIX, cartão, boleto, cupom) | Não precisa pagar: é só para mostrar o fluxo. Voltar. |
| 3 | Marco | **Ingressos** → abrir o ingresso já pago e mostrar o **QR Code** | O ingresso fica salvo no aparelho e abre sem internet. |
| 4 | Igor (organizador) | **Scanner** → ler o QR do celular do Marco | Tela verde: check-in aceito. |
| 5 | Igor | Ler **o mesmo QR de novo** | Tela de "já utilizado": o mesmo ingresso não entra duas vezes. |
| 6 | Igor | **Painel** → mostrar ingressos, check-ins e presença atualizados | O painel puxa o resumo direto da API. |
| 7 | Igor | **Fotos do evento** → enviar uma foto da galeria | O app confere tipo e tamanho antes de enviar (JPEG, PNG, WebP, até 10 MB). |
| 8 | Marco | Voltar ao evento → seção **Fotos** → abrir a foto em tela cheia | Fecha a história: quem esteve no evento vê as fotos no mesmo app. |
| 9 | Igor (se sobrar tempo) | **Seus eventos** → **Gerenciar** → lotes e cupons | O organizador também cria e gerencia eventos pelo celular. |

**Se o scanner não ler** (luz ruim, reflexo): tocar em "Digitar código" e digitar o código que aparece embaixo do QR no ingresso.

**Se o staging cair**: seguir pelos prints do README e explicar o fluxo em cima deles.

## 4. Um trecho de código (Igor)

Escolher **um** fluxo e mostrar as camadas no Android Studio. Sugestão: o botão "Publicar evento", que já está descrito passo a passo no [MAPA-DO-PROJETO.md](MAPA-DO-PROJETO.md#exemplo-completo-o-botão-publicar-evento):

1. Tela: `ui/eventos/GerenciarEventoScreen.kt`
2. ViewModel: `ui/eventos/GerenciarEventoViewModel.kt`
3. Repositório: `data/GestaoEventosRepository.kt`
4. API: `data/PampaApi.kt`

Para achar qualquer botão rápido se o professor pedir: **Ctrl+Shift+F** com o texto do botão, depois **Alt+F7** no nome do texto no `strings.xml`.

## 5. Limites e próximos passos (Marco)

Falar com naturalidade, mostra que vocês conhecem o projeto:

- **PIX sem QR Code**: o backend não está conseguindo buscar o QR no Asaas (sandbox), então a tela mostra "Aguardando pagamento". O app está pronto para mostrar o QR quando o backend voltar a enviar (`MOSTRAR_QR_CODE_PIX` em `ParticipanteScreens.kt`).
- **Cartão abre a página do Asaas**: proposital. Assim o app nunca recebe o número do cartão (regras de segurança PCI).
- **Compra de fotos**: a API ainda não tem a compra, então a galeria é só para ver. É o próximo passo do produto.
- **Próximos passos**: login com Google, check-in sem internet, ingresso no Google Wallet e publicação na Play Store.

---

## Perguntas prováveis

| Pergunta | Resposta curta |
|---|---|
| Por que Compose e não XML? | É o padrão atual recomendado pelo Google para telas novas: menos código, a tela é uma função do estado. |
| Como a tela sabe que o pagamento foi aprovado? | A tela de pagamento consulta a API a cada 3 segundos. O backend é avisado pelo Asaas (webhook) e muda o status. |
| E se o celular estiver sem internet na portaria? | O ingresso do participante abre offline (fica salvo no Room). O scanner do organizador precisa de internet para validar; check-in offline está nos próximos passos. |
| Onde fica o token de login? | Guardado no aparelho com criptografia (Tink). Quando expira, o app renova sozinho. |
| Como evitam que o mesmo ingresso entre duas vezes? | Quem decide é a API: o primeiro check-in marca o ingresso como utilizado, o segundo volta "já utilizado". |
| Por que o tema escuro é o padrão? | Segue a identidade do site. Quem preferir troca na aba Conta (Escuro, Claro ou Sistema). |
| Como dividiram o trabalho? | Pelo [ROADMAP.md](../ROADMAP.md): uma tarefa por pessoa, uma branch e um PR por tarefa, o outro revisava. |
| Vocês mexeram no backend? | Não. Foi regra do trabalho: usar só a API que já existia. |

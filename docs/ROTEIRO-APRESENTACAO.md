# Roteiro da apresentação

Apresentação do trabalho final: PampaTickets Mobile. Marco e Igor.

São 15 minutos no total: **10 de apresentação** e o resto para perguntas.

| Parte | Quem | Tempo |
|---|---|---|
| 1. Problema e proposta | Marco | 1,5 min |
| 2. Como o app foi feito | Igor | 1,5 min |
| 3. Demonstração das telas | Os dois | 7 min |
| Perguntas | Os dois | 5 min |

---

## Antes de começar (checklist)

Fazer uns 15 minutos antes, com calma:

- [ ] **Dois celulares carregados**, com o app instalado na versão da `main`. Um logado como **participante**, outro como **organizador**.
- [ ] **Abrir o app e navegar um pouco** nos dois. O staging demora para "acordar" (10 a 12 s na primeira chamada). Se aparecer "Não foi possível concluir", tocar em "Tentar de novo".
- [ ] **Ingresso já pago** na conta do participante, para o evento da demonstração. Não dá para pagar ao vivo, porque o PIX não mostra o QR Code.
- [ ] No celular do organizador: **"Usar na portaria"** já tocado no evento da demonstração e **permissão de câmera** já concedida.
- [ ] **Uma foto qualquer** na galeria do celular do organizador, para enviar na demonstração.
- [ ] Brilho da tela no máximo no celular do participante (o scanner lê melhor) e modo "não perturbe" ligado nos dois.
- [ ] Se for espelhar a tela: testar o espelhamento antes.
- [ ] Plano B aberto no notebook: o README do repositório com os prints das telas.

---

## 1. Problema e proposta (Marco, 1,5 min)

- Em eventos esportivos pequenos e médios (corrida de rua, campeonato amador), o ingresso fica numa plataforma e as fotos ficam espalhadas: Instagram, Google Drive, grupo de WhatsApp. Quem correu precisa caçar a própria foto.
- **PampaTickets** junta as duas coisas: o organizador vende o ingresso, faz o check-in por QR Code e depois publica as fotos. Quem esteve lá encontra as fotos no mesmo app em que comprou o ingresso.
- A plataforma já tem site e API. **O nosso trabalho é o app Android**, que usa essa API.

## 2. Como o app foi feito (Igor, 1,5 min)

- App nativo em **Kotlin com Jetpack Compose e Material 3**.
- **Arquitetura em camadas (MVVM):** tela em Compose → ViewModel com o estado da tela → repositório → API (Retrofit).
- **Ingresso salvo no aparelho (Room):** o QR abre mesmo sem internet. **Login guardado com criptografia (Tink).**
- **Testes unitários e CI** no GitHub Actions. Regra do trabalho: **não mexer na API**, só usar o que o backend já oferece.

## 3. Demonstração das telas (os dois, 7 min)

A história completa, do ingresso às fotos.

| # | Quem | O que mostrar | O que falar |
|---|---|---|---|
| 1 | Marco (participante) | **Início** e **Buscar** → abrir o evento da demonstração | Catálogo com filtros; detalhe com mapa e fotos. |
| 2 | Marco | Escolher um lote → **Continuar** → tela **Finalizar compra** | PIX, cartão e boleto, com cupom. Não precisa pagar: voltar. |
| 3 | Marco | **Ingressos** → abrir o ingresso já pago e mostrar o **QR Code** | O ingresso fica salvo no aparelho e abre sem internet. |
| 4 | Igor (organizador) | **Scanner** → ler o QR do celular do Marco | Check-in aceito. |
| 5 | Igor | Ler **o mesmo QR de novo** | "Já utilizado": o mesmo ingresso não entra duas vezes. |
| 6 | Igor | **Painel** | Ingressos, check-ins e presença já atualizados. |
| 7 | Igor | **Fotos do evento** → enviar uma foto da galeria | O organizador publica as fotos pelo celular. |
| 8 | Marco | Voltar ao evento → seção **Fotos** → abrir a foto | Fecha a história: quem esteve no evento vê as fotos no mesmo app. |
| 9 | Igor (só se sobrar tempo) | **Seus eventos** → **Gerenciar** | Criar evento, lotes e cupons também pelo celular. |

**Se o scanner não ler** (luz ruim, reflexo): tocar em "Digitar código" e digitar o código que aparece embaixo do QR no ingresso.

**Se o staging cair:** seguir pelos prints do README e explicar o fluxo em cima deles.

---

## Perguntas prováveis

| Pergunta | Resposta curta |
|---|---|
| Por que Compose e não XML? | É o padrão atual do Android. A tela é escrita em Kotlin como uma função do estado: quando o estado muda, ela se redesenha sozinha. No XML era preciso atualizar cada elemento na mão. |
| Como a tela sabe que o pagamento foi aprovado? | A tela de pagamento consulta a API a cada 3 segundos. O backend é avisado pelo Asaas (webhook) e muda o status. |
| Por que o PIX não mostra o QR Code? | O backend não está conseguindo buscar o QR no Asaas (ambiente de testes). O app mostra "Aguardando pagamento" e está pronto para exibir o QR quando o backend voltar a enviar. |
| Por que o cartão abre uma página fora do app? | É proposital: a página segura do Asaas recebe o cartão, então o app nunca vê o número (regras de segurança PCI). |
| E se o celular estiver sem internet na portaria? | O ingresso do participante abre offline (fica salvo no Room). O scanner precisa de internet para validar; check-in offline fica para depois. |
| Onde fica o token de login? | Guardado no aparelho com criptografia (Tink), com a chave presa no Android Keystore. Quando expira, o app renova sozinho. |
| Como evitam que o mesmo ingresso entre duas vezes? | Quem decide é a API: o primeiro check-in marca o ingresso como utilizado, o segundo volta "já utilizado". |
| Dá para comprar as fotos? | Ainda não: a API não tem a compra de fotos. A galeria é para ver; a venda é o próximo passo do produto. |
| Como dividiram o trabalho? | Pelo [ROADMAP.md](../ROADMAP.md): uma tarefa por pessoa, uma branch e um PR por tarefa, o outro revisava. |
| Vocês mexeram no backend? | Não. Foi regra do trabalho: usar só a API que já existia. |

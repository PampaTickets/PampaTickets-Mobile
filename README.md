# PampaTickets Android

App nativo em Kotlin e Jetpack Compose para o trabalho final. O participante compra o ingresso, mostra o QR Code na portaria, e o organizador faz o check-in e publica as fotos do evento.

O escopo, as tarefas e o que fica de fora estão no [ROADMAP.md](ROADMAP.md). Para achar uma tela, um botão ou uma regra na apresentação, use o [docs/MAPA-DO-PROJETO.md](docs/MAPA-DO-PROJETO.md).

## O que o app faz

**Participante:** catálogo e busca, detalhe do evento com mapa e fotos, compra (PIX, boleto e cartão pela fatura), ingresso com QR Code guardado no aparelho e opção de colocar o evento na agenda.

**Organizador:** criar e gerenciar eventos e lotes, cupons, cortesias, lista de participantes, painel de vendas, scanner de check-in e envio de fotos.

A base padrão é `https://api-staging.pampatickets.com.br`. Para apontar outro host, crie `local.properties` (não vai para o Git) com:

```
sdk.dir=/caminho/do/Android/Sdk
api.base.url=https://outro-host
```

Sem `api.base.url`, o app usa o staging. Os paths continuam `/api/...`.

## O que fica de fora

Compra de fotos, login com Google, Google Wallet, check-in sem internet e publicação na Play Store. Esses itens precisam de backend novo ou de configuração externa. A lista completa está no [ROADMAP.md](ROADMAP.md), na seção "Fora do escopo da disciplina".

## Como rodar

1. Instale o **JDK 25**. O Gradle e o CI usam essa versão (`gradle/gradle-daemon-jvm.properties`). O bytecode do app continua em Java 17.
2. Instale o Android SDK com `platforms;android-37.0` e build-tools 36 ou 37.
3. Crie `local.properties` na raiz com `sdk.dir` apontando para o SDK. Esse arquivo não entra no Git. `api.base.url` é opcional.
4. Na raiz do repositório:

```
# Windows
./gradlew.bat testDebugUnitTest assembleDebug

# macOS ou Linux
./gradlew testDebugUnitTest assembleDebug
```

O wrapper baixa o Gradle 9.3.1 na primeira vez. O projeto usa AGP 9.1.1, `compileSdk` 37 e `targetSdk` 35.

O APK de debug fica em `app/build/outputs/apk/debug/app-debug.apk`.

## Prints

Telas do app no tema escuro. Os dados pessoais (CPF, e-mail, celular) e o QR Code do ingresso estão borrados.

### Participante

<table>
  <tr>
    <td align="center"><img src="docs/prints/01-entrar.jpg" width="240" alt="Entre na sua conta"><br>Entre na sua conta</td>
    <td align="center"><img src="docs/prints/02-inicio.jpg" width="240" alt="Início"><br>Início</td>
    <td align="center"><img src="docs/prints/03-buscar.jpg" width="240" alt="Buscar"><br>Buscar</td>
  </tr>
  <tr>
    <td align="center"><img src="docs/prints/04-evento.jpg" width="240" alt="Detalhe do evento"><br>Detalhe do evento, com mapa e fotos</td>
    <td align="center"><img src="docs/prints/05-finalizar-compra.jpg" width="240" alt="Finalizar compra"><br>Finalizar compra</td>
    <td align="center"><img src="docs/prints/06-ingresso.jpg" width="240" alt="Ingresso com QR Code"><br>Ingresso com QR Code</td>
  </tr>
  <tr>
    <td align="center"><img src="docs/prints/07-conta.jpg" width="240" alt="Conta"><br>Conta, com a escolha de tema</td>
    <td></td>
    <td></td>
  </tr>
</table>

### Organizador

<table>
  <tr>
    <td align="center"><img src="docs/prints/08-organizador-eventos.jpg" width="240" alt="Seus eventos"><br>Seus eventos</td>
    <td align="center"><img src="docs/prints/09-organizador-gerenciar.jpg" width="240" alt="Gerenciar evento"><br>Gerenciar evento, com os lotes</td>
    <td align="center"><img src="docs/prints/10-organizador-editar.jpg" width="240" alt="Editar evento"><br>Editar evento</td>
  </tr>
  <tr>
    <td align="center"><img src="docs/prints/11-organizador-cupons.jpg" width="240" alt="Cupons"><br>Cupons</td>
    <td align="center"><img src="docs/prints/12-organizador-scanner.jpg" width="240" alt="Scanner de check-in"><br>Scanner de check-in</td>
    <td align="center"><img src="docs/prints/13-organizador-painel.jpg" width="240" alt="Painel"><br>Painel de vendas e check-ins</td>
  </tr>
</table>

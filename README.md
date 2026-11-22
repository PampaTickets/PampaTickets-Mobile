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

As imagens ainda não estão no repositório. Salve cada print em `docs/prints/` com o nome indicado e tire o comentário da linha de baixo.

### Início

<!-- ![Início](docs/prints/inicio.png) -->

### Detalhe do evento

A seção Fotos fica nesta tela.

<!-- ![Detalhe do evento](docs/prints/detalhe-evento.png) -->

### Ingresso com QR Code

<!-- ![Ingresso](docs/prints/ingresso.png) -->

### Organizador

Evento da portaria, na aba Eventos.

<!-- ![Organizador](docs/prints/organizador.png) -->

### Scanner de check-in

<!-- ![Scanner](docs/prints/scanner.png) -->

### Fotos do organizador

<!-- ![Fotos do organizador](docs/prints/fotos-organizador.png) -->

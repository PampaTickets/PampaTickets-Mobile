# PampaTickets Android

App nativo em Kotlin e Jetpack Compose. A primeira versão cobre a compra do participante (PIX, boleto e cartão pela fatura) e o check-in do organizador, só com as rotas que o gateway já responde.

A base padrão é `https://api-staging.pampatickets.com.br`. Para apontar outro host, crie `local.properties` (não vai para o Git) com:

```
sdk.dir=/caminho/do/Android/Sdk
api.base.url=https://outro-host
```

Sem `api.base.url`, o app usa o staging. Os paths continuam `/api/...`.

## O que esta versão faz

- Cadastro com perfil exclusivo, confirmação de e-mail e recuperação de senha.
- Catálogo, detalhe, checkout e polling do pagamento a cada 3 segundos.
- Carteira com o QR do ingresso guardado no aparelho.
- Lista de eventos do organizador, resumo do relatório e scanner de portaria.

## O que fica de fora

Filtros de cidade, data e mapa, capa do evento, login social, edição de perfil, push, Google Wallet, check-in offline e qualquer número de taxa ou repasse. A gestão de lotes, cupons e cortesias continua no web.

## Build

Rode isso na máquina de desenvolvimento. Este repositório não foi compilado aqui.

- JDK 17
- Android SDK com `platforms;android-37.0` e build-tools 36 ou 37
- `local.properties` com `sdk.dir` apontando para o SDK. Esse arquivo não entra no Git.

O projeto usa AGP 9.1.1, Gradle 9.3.1 (o wrapper baixa sozinho) e `compileSdk` 37. O `targetSdk` continua 35.

```
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

O primeiro comando baixa o Gradle e as dependências. O app de debug fala com `https://api-staging.pampatickets.com.br`.

# WinDeX Gamer Edition

Desktop gamer para Android com janelas flutuantes, mosaico, biblioteca de apps, central de streaming e suporte a controles.

- Application ID: `com.windex.gamer`
- Kotlin + Jetpack Compose, Gradle Kotlin DSL
- minSdk 31 (Android 12), compileSdk 35, targetSdk 35, JDK 17
- Android Gradle Plugin 8.7.3, Kotlin 2.0.21 (com o plugin do Compose Compiler)

## Status desta entrega

Esta entrega contém o **código-fonte completo**. O APK **não foi gerado** e **não foi compilado**: o ambiente em que o projeto foi escrito não tem Android SDK e não consegue baixar o Gradle Android Plugin nem as dependências. Antes de usar, compile seguindo os passos abaixo e corrija eventuais erros.

## Requisitos

- Android Studio Ladybug (2024.2) ou mais recente, ou outro ambiente com Android SDK 35
- JDK 17
- Um aparelho ou emulador com Android 12 (API 31) ou superior

## Como compilar

1. Abra a pasta `WinDeX-Gamer` no Android Studio (`File > Open`).
2. Deixe o Gradle sincronizar. O Android Studio baixa o Android SDK 35, o AGP 8.7.3 e as dependências.
3. Gere o wrapper, se a pasta `gradlew` não existir (o Android Studio também pode gerar, em `File > Settings > Gradle`):

   ```bash
   gradle wrapper --gradle-version 8.11.1
   ```

4. Compile a versão debug:

   ```bash
   ./gradlew testDebugUnitTest assembleDebug
   ```

5. O APK sai em:

   ```
   app/build/outputs/apk/debug/app-debug.apk
   ```

## Compilação automática no GitHub Actions

O workflow `.github/workflows/build.yml` compila o projeto em cada push para `main`/`master`, em cada pull request e sob demanda. Ele:

1. Configura JDK 17, Android SDK (platform 35, build-tools 35.0.0) e Gradle 8.11.1.
2. Gera o Gradle Wrapper se ele não estiver no repositório.
3. Baixa as dependências.
4. Executa os testes unitários (`testDebugUnitTest`).
5. Executa `./gradlew assembleDebug`.
6. Confere se o APK existe e é um ZIP válido, e grava o SHA-256 no resumo da execução.
7. Publica o APK como artifact `WinDeX-Gamer-debug-apk` (retenção de 14 dias). Em caso de falha nos testes, publica os relatórios como `relatorios-de-teste`.

### Como enviar o projeto para o GitHub

No terminal, dentro da pasta `WinDeX-Gamer`:

```bash
git init -b main
git add .
git commit -m "WinDeX Gamer Edition com CI"
```

Crie o repositório e envie. Com a CLI do GitHub (`gh`):

```bash
gh repo create SEU-USUARIO/windex-gamer --private --source=. --push
```

Ou crie um repositório vazio em github.com e rode:

```bash
git remote add origin https://github.com/SEU-USUARIO/windex-gamer.git
git push -u origin main
```

### Como executar a compilação

- **Automática:** o workflow roda sozinho no push. Acompanhe na aba **Actions** do repositório.
- **Manual:** na aba **Actions**, escolha **Build WinDeX Gamer APK** e clique em **Run workflow**.

Quando a execução terminar com sucesso, abra a execução e baixe o artifact **WinDeX-Gamer-debug-apk** na seção **Artifacts**. Ele é um ZIP que contém `app-debug.apk`. Copie o APK para o aparelho e instale como descrito abaixo.

Se a compilação falhar, abra o log do passo que falhou. Se quiser, copie o trecho de erro aqui para correção.

## Como instalar

1. No aparelho, ative a instalação de apps de fontes desconhecidas para o app que você usa para abrir o APK.
2. Copie `app-debug.apk` para o aparelho e toque nele, ou instale com:

   ```bash
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```

3. Abra o WinDeX pelo lançador ou escolha-o como launcher padrão em **Configurações > Apps > Apps padrão > Aplicativo de tela inicial** (o caminho varia conforme o fabricante). O app não altera essa configuração sozinho.

## Permissões

- `QUERY_ALL_PACKAGES`: necessária para listar os apps lançáveis no Android 11+. Apps publicados na Play Store passam por revisão de política por causa dessa permissão; para uso por instalação direta (APK), ela funciona normalmente.
- `ACCESS_NETWORK_STATE`: indicador de conexão na barra de tarefas.

## Como usar

- **Área de trabalho**: atalhos à esquerda (Biblioteca, Streaming, Ajustes e os apps favoritos).
- **Iniciar**: abre o menu com pesquisa, telas internas e recentes.
- **Janelas**: arraste pela barra de título, toque duas vezes para maximizar, use a alça no canto inferior direito para redimensionar, e as setas da barra de título para encaixar à esquerda ou à direita.
- **Barra de tarefas**: troca de janela, "Dividir" (duas janelas lado a lado) e "Mosaico" (até quatro janelas).
- **Biblioteca**: pesquisa, filtros por categoria, favoritos (toque longo no app), recentes e atualização da lista.
- **Controles**: B ou Esc fecha o menu ou minimiza a janela em foco; Start/Menu abre o menu iniciar; Y alterna entre janelas; A confirma o item em foco com o D-pad.

## Estrutura do projeto

```
app/src/main/java/com/windex/gamer/
├── MainActivity.kt
├── ui/GamerTheme.kt              tema escuro, cores neon, papéis de parede
├── components/                   AppCard, AppIcon, NeonButton
├── desktop/                      DesktopScreen, Taskbar, StartMenu, SystemStatus
├── windows/                      WindowState, WindowManager, WindowSnapping, FloatingWindow
├── library/                      GameRepository, LibraryScreen, IconCache
├── streaming/StreamingScreen.kt  Steam Link e Moonlight
├── controllers/ControllerManager.kt
├── settings/                     SettingsRepository (DataStore), SettingsScreen
└── screens/HomeScreen.kt         integra os módulos
```

## Assinatura de release (opcional)

Esta entrega não inclui keystore nem build release assinado. Para gerar um:

1. Crie a chave (guarde o arquivo e as senhas fora do repositório):

   ```bash
   keytool -genkeypair -v -keystore windex-release.jks -alias windex -keyalg RSA -keysize 2048 -validity 10000
   ```

2. Em `app/build.gradle.kts`, adicione `signingConfigs` apontando para o `.jks`, lendo as senhas de `local.properties` ou de variáveis de ambiente, e associe-o ao `buildType release`.
3. Rode `./gradlew assembleRelease`.

Não versione o `.jks` nem as senhas.

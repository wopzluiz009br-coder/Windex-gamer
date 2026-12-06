# Relatório de testes — WinDeX Gamer Edition 1.0.0

## Resumo

**Nenhum teste foi executado.** O código não foi compilado e o APK não foi gerado. Nenhum teste de instalação em emulador ou aparelho foi feito.

## Por que não foi compilado

- O ambiente não tem Android SDK (`ANDROID_HOME` vazio, sem `sdkmanager`, plataformas nem build-tools).
- O acesso à rede do shell está desligado. Por isso não foi possível baixar o SDK nem os plugins do Gradle.
- Uma tentativa de gerar o wrapper com o Gradle local falhou ao resolver `com.android.application:8.7.3` nos repositórios Google e Maven Central (HTTP 403 do proxy). Por isso o `gradlew` e o `gradle-wrapper.jar` não estão no pacote.

## Testes automatizados disponíveis

Testes unitários JVM em `app/src/test/`, executados por `./gradlew testDebugUnitTest` (e pelo workflow do GitHub Actions):

- `WindowSnappingTest`: encaixe à esquerda e à direita, grade de duas janelas (lado a lado), grade de quatro (mosaico) e funções de limite (`clampDp`).
- `WindowManagerTest`: reabrir a mesma tela não duplica a janela; maximizar e restaurar preserva a geometria; "Dividir" organiza duas janelas; minimizar e restaurar pela barra de tarefas; arrastar uma janela encaixada restaura a geometria anterior.

Esses testes ainda **não foram executados**.

## O que foi verificado

- Estrutura de arquivos conferida: todos os pacotes e arquivos da lista de entrega estão presentes.
- Workflow `.github/workflows/build.yml` escrito e revisado, mas ainda não executado no GitHub.
- Revisão manual de imports, assinaturas de funções e uso de APIs do Compose, do DataStore e do Android. Não é uma verificação de compilação.

## Checklist para a sua validação

Execute e marque o resultado:

- [ ] `gradle wrapper --gradle-version 8.11.1` gera `gradlew` e `gradle/wrapper/gradle-wrapper.jar`
- [ ] `./gradlew assembleDebug` termina sem erros
- [ ] `app/build/outputs/apk/debug/app-debug.apk` existe
- [ ] App abre no Android 12 (API 31) e em Android 14 ou superior
- [ ] Desktop, menu iniciar e barra de tarefas aparecem
- [ ] Janela da Biblioteca abre, arrasta, redimensiona, maximiza, restaura e minimiza
- [ ] Encaixe à esquerda e à direita e "Dividir" e "Mosaico" organizam as janelas
- [ ] Biblioteca lista apps, pesquisa, filtra e favorita
- [ ] Abrir um app da Biblioteca abre o app em tela cheia
- [ ] Streaming mostra o estado correto de Steam Link e Moonlight
- [ ] Configurações salvam e continuam salvas após fechar o app
- [ ] Gamepad Xbox ou PlayStation é detectado e B, Y, Start e A funcionam
- [ ] Escolher a WinDeX como launcher padrão funciona

Se algum item falhar, registre o log do Gradle ou do Logcat e envie para correção.

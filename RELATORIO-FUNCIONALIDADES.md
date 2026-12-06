# Relatório de funcionalidades — WinDeX Gamer Edition 1.0.0

Este relatório descreve o que foi **escrito** no código-fonte. Nada disto foi compilado nem executado em aparelho (ver `RELATORIO-TESTES.md`).

## Implementado

**Projeto e build**
- Gradle Kotlin DSL, `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `app/build.gradle.kts`, `AndroidManifest.xml`.
- Versões: AGP 8.7.3, Kotlin 2.0.21 com plugin do Compose, Compose BOM 2024.12.01, DataStore 1.1.1, minSdk 31, compileSdk/targetSdk 35, Java 17.

**Design**
- Tema escuro com azul neon (`GamerColors`), fundo azul-noite, superfícies translúcidas, cantos arredondados, borda que acende no foco.
- Três papéis de parede em gradiente.
- Animações leves, desligáveis nas configurações.

**Desktop**
- Área de trabalho com papel de parede, atalhos (Biblioteca, Streaming, Ajustes e favoritos).
- Menu iniciar com pesquisa, telas internas, recentes e lista de apps.
- Barra de tarefas com botões de janela, "Dividir", "Mosaico", relógio, data, bateria e conexão.

**Janelas**
- Janelas internas reais em Compose: abrir, fechar, minimizar, maximizar, restaurar, mover pela barra de título, redimensionar pela alça, trazer para frente e alternar.
- Geometria anterior guardada ao maximizar e ao encaixar; restauração volta ao tamanho original.
- Encaixe à esquerda, à direita, em quadrantes e maximizar.
- Lado a lado (2 janelas) e mosaico (até 4 janelas).
- Duplo toque na barra de título maximiza ou restaura.

**Biblioteca**
- Lista apps com ícone de lançamento (`MAIN/LAUNCHER`) via `PackageManager`, excluindo o próprio app.
- Ícones com cache LRU de 96 entradas.
- Pesquisa por nome, filtros por categoria (Jogos, Social, Produtividade, Mídia, Ferramentas) e por favoritos.
- Favoritos (toque longo) e recentes salvos em DataStore.
- Botão Atualizar relê a lista.

**Streaming**
- Cartões de Steam Link e Moonlight com estado (instalado ou não), requisitos de configuração e botão para abrir.
- Não simula conexões: só abre o cliente instalado.

**Controles**
- Detecção de gamepads conectados (Xbox, PlayStation, genéricos) com `InputManager` e atualização ao conectar ou desconectar.
- Mapeamento: B/Esc/Voltar → voltar (fecha menu ou minimiza); Start/Menu/Meta → menu iniciar; Y → alternar janelas; A → confirmar (reenviado como DPAD_CENTER).
- Mouse, toque e teclado tratados pelo Compose.

**Configurações (DataStore)**
- Papel de parede, animações, segundos na barra de tarefas, abrir Biblioteca ao iniciar, favoritos e recentes.
- Tela de controles conectados e atalho para as configurações de launcher do Android.

**Launcher**
- Filtros `MAIN/LAUNCHER`, `MAIN/HOME` e `CATEGORY_DEFAULT` no manifesto.
- O usuário escolhe a WinDeX como launcher padrão pelo Android. Nenhuma configuração protegida é alterada.

## Limitações conhecidas

- **Apps de terceiros não viram janelas.** O Android não permite embutir a interface de outro app dentro de uma janela Compose sem APIs privilegiadas. Ao abrir um app, ele vai para tela cheia. As janelas flutuantes existem para as telas internas (Biblioteca, Streaming, Ajustes).
- **Navegação por D-pad** usa o foco padrão do Compose. Não foi ajustada a ordem de foco em cada tela, então pode haver saltos inesperados.
- **Atalhos de teclado** são limitados aos mapeamentos de controle acima. Não há atalhos como Alt+Tab para teclado físico.
- **Monitor externo / Samsung DeX**: a interface se adapta ao tamanho disponível, mas não foi testada nesses modos.
- **Pacotes de streaming**: `com.valvesoftware.steamlink` e `com.limelight` foram usados como identificadores. Confirme-os na Play Store antes de distribuir.
- **Bateria e conexão** são consultadas em intervalos (30 s e 5 s). Não há notificação em tempo real.
- **Ícones** são carregados na thread de composição, com cache. Em listas muito grandes, a primeira abertura pode ficar mais lenta.
- **Persistência de janelas**: janelas abertas não são salvas entre execuções.
- **Assinatura de release**: não gerada (ver README).

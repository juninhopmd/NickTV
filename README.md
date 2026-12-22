# NickTV — 0.3.1 Smart Web Preview

A versão 0.3.0 do Smart Control foi validada pelo usuário na TouroBox: alternância por MENU, todas as direções, clique, rolagem, Google Play, Voltar e Home funcionaram. Esta versão mantém o código desse serviço intacto.

- O cartão YouTube abre o site oficial `https://www.youtube.com` no Chrome por padrão, com indicação "Web". Não altera APKs do Google, não falsifica certificação e não exige novo login.
- Em Ajustes > Abrir YouTube pelo, alterne entre Navegador e App nativo. Os outros cinco cartões não mudam.
- Caso o Chrome esteja indisponível, a interface mostra um aviso e não instala nada automaticamente.
- Pacote debug separado: `com.nicktv.launcher.smartwebpreview`, para evitar conflitos com a assinatura temporária de builds CI e preservar a versão 0.3.0 já testada.
- Para testar o novo serviço, desative primeiro o serviço NickTV Smart Control anterior (apenas um serviço pode filtrar as teclas). Depois habilite NickTV Smart Control Web Preview pelo menu de acessibilidade. Não altere os launchers de recuperação até validar a nova versão.

```cmd
adb install app-debug.apk
adb shell am start -n com.nicktv.launcher.smartwebpreview/com.nicktv.launcher.HomeActivity
adb shell am start -a android.settings.ACCESSIBILITY_SETTINGS
```

---

# NickTV — 0.3.0 Smart Control (preview)

Esta cópia usa `com.nicktv.launcher.smartpreview` no debug, de modo que o NickTV Clean Preview instalado continua preservado. O launcher não muda automaticamente o HOME padrão. Esta é uma proposta de código para compilação local; o serviço ainda não foi testado no hardware.

## Compilar no Windows

Com JDK 17 e Android SDK 34 configurados no computador:

```cmd
gradlew.bat --no-daemon :app:testDebugUnitTest :app:assembleDebug
adb install app\build\outputs\apk\debug\app-debug.apk
adb shell am start -n com.nicktv.launcher.smartpreview/com.nicktv.launcher.HomeActivity
```

Use somente a variante debug durante a avaliação. Se o build falhar, não remova os launchers já instalados.

## Ativar manualmente

1. Abra Ajustes > Smart Control — ativar serviço.
2. Habilite **NickTV Smart Control** na tela de acessibilidade do Android, somente se concordar com o acesso a eventos das teclas e a capacidade de executar gestos por comando seu. Se desejar, abra essa tela com `adb shell am start -a android.settings.ACCESSIBILITY_SETTINGS`.
3. Abra o Chrome, Google Play ou YouTube. O modo padrão é direcional, sem overlay.
4. **MENU** (ou F2, quando disponível) alterna o cursor. Em Ajustes, a opção "Cursor automático em apps Google" permite ativá-lo ao abrir um desses apps mesmo quando o controle não tem MENU.
5. Setas: movimento; OK/Enter: clique; Page Up/Down ou Canal +/−: rolagem; Voltar: primeiro desativa o cursor, depois volta normalmente. MENU só é tratado nos apps suportados. As demais teclas passam normalmente ao sistema.
6. Para revogar o serviço, abra Configurações > Acessibilidade e desative-o. A versão anterior do launcher continua instalada.
7. O atalho "YouTube pelo navegador", em Ajustes, abre o site oficial no Chrome sem alterar o aplicativo YouTube.

## Limites e privacidade

- O filtro de teclas depende do suporte do firmware e pode ser reservado por outro serviço de acessibilidade já habilitado.
- O serviço só usa o nome do pacote nas mudanças de janela para limitar o cursor a Chrome, Google Play e YouTube. Não lê a árvore de acessibilidade nem captura telas ou conteúdo digitado, não registra teclas, não acessa rede e não mantém animações contínuas.
- Um toque só é enviado após ação explícita no controle. O cursor desaparece ao sair de um dos aplicativos suportados, ou ao pressionar Voltar/MENU no modo cursor.
- A opção automática é desativada por padrão. Existe apenas a permissão protegida do serviço e seu consentimento pelo menu de acessibilidade.
- Este preview não corrige incompatibilidade, DRM ou certificação de aplicativos Google. Não insira credenciais pessoais no firmware antigo antes de confirmar sua segurança e certificação.
- Testar no aparelho: controle nativo com o serviço desligado, MENU/F2, cursor automático, clique, rolagem, mudança de app, Voltar, Home e revogação. Se o mouse não aparecer, confirme que o serviço está habilitado e que o firmware entrega os eventos. Não habilite por ADB por cima do consentimento manual.

---

# NickTV — 0.2.0 Alpha Clean Preview

Versão de teste independente (`com.nicktv.launcher.cleanpreview`); preserva os APKs Alpha anteriores e não muda automaticamente o HOME padrão.

- Seis posições permanentes: Netflix, Prime Video, Disney+, Globoplay, Apple TV e YouTube. Um aplicativo de TV instalado tem prioridade; se não estiver instalado, OK abre sua ficha na Google Play (`com.android.vending`). Netflix e YouTube também reconhecem as variantes móveis existentes.
- Google Play e Ajustes no topo. A grade adicional mostra somente apps com atividade de abertura e instalador registrado como Google Play, excluindo outros launchers. O registro do instalador não autentica APKs.
- Fundo estático Nick Azul ou preto, fontes do sistema, foco imediato, relógio atualizado por minuto. Sem geração de banners, animações, entradas HDMI/AV, TV ao vivo, favoritos editáveis, recentes ou protetor de tela.
- Sem permissão INTERNET no launcher, instalação automática, armazenamento auxiliar de APKs ou alteração de firmware.

## Teste no dispositivo

Apenas em rede isolada, com o launcher de recuperação preservado e sem contas sensíveis no firmware suspeito:

```cmd
adb install app-debug.apk
adb shell am start -n com.nicktv.launcher.cleanpreview/com.nicktv.launcher.HomeActivity
```

Teste D-pad, abertura dos seis aplicativos instalados, ajustes e retorno. Não utilize a loja com uma conta Google antes de verificar a autenticidade do firmware e a certificação Play Protect. A presença do pacote da loja não prova autenticidade. As seis posições não incluem os APKs dos aplicativos de terceiros; disponibilidade, instalação, compatibilidade e DRM dependem da Play Store e do dispositivo.

A substituição do firmware OEM, bootlogo/bootanimation e a limpeza física de partições **não** fazem parte deste APK. O fallback e as imagens de backup devem permanecer intactos.

Compilação: JDK 17, SDK Android 34, `./gradlew --no-daemon :app:testDebugUnitTest :app:assembleDebug`. A variante debug tem assinatura temporária de teste, não use como release final. Licença MIT e origem do projeto preservadas. As fontes Inter foram removidas desta versão.

---

# NickTV — 0.1.1 Alpha Preview

Esta branch de testes preserva a versão Alpha instalada no dispositivo. O APK de debug tem pacote `com.nicktv.launcher.preview`, permitindo instalação lado a lado, sem apagar o NickTV anterior. A variante release ainda utiliza `com.nicktv.launcher`.

Mudanças: tela inicial compacta, favoritos e grade no mesmo fluxo de rolagem, atalhos textuais, modo econômico padrão, foco instantâneo, rolagem apenas quando necessária e fundo estático quando os efeitos estão desativados. A opção de efeitos continua disponível desativando o modo econômico em Personalizar.

Validação de desempenho na TouroBox ainda pendente. O build de debug é assinado para testes, não para distribuição definitiva. Para abrir o preview: `adb shell am start -n com.nicktv.launcher.preview/com.nicktv.launcher.HomeActivity`. O launcher anterior permanece instalado e seu HOME preferido não é alterado explicitamente pelo aplicativo.

---

# NickTV — 0.1.0 Alpha

Launcher Android TV independente com foco em TV boxes de pouca memória. Primeiro alvo: TouroBox V2, Android 10 (API 29), ARM de 32 bits no Android.

## Fundação

- Kotlin e Android Views nativas, sem bibliotecas de runtime externas.
- Pacote independente: `com.nicktv.launcher`.
- Android 8.0 ou superior (minSdk 26); compile/target SDK 34.
- Favoritos, recentes, grade de apps, atalhos de sistema e ajustes com controle remoto.
- Lista atividades LEANBACK_LAUNCHER e LAUNCHER, preferindo TV e evitando duplicar o pacote.
- Efeitos cinematográficos, movimento e brilho desativados por padrão.
- Tela local de dados de memória, armazenamento, versão do Android e arquitetura.
- Sem permissão INTERNET, telemetria ou receptor externo de configuração.
- Identidade inicial Nick Azul e foco com contorno azul.

## Compilação

JDK 17, SDK Android 34, Build Tools 34.0.0 e Android Studio ou Gradle Wrapper.

No Windows, na pasta do projeto:

```cmd
gradlew.bat --no-daemon :app:testDebugUnitTest :app:assembleDebug
```

APK de teste: `app/build/outputs/apk/debug/app-debug.apk`.

No Linux/macOS: `./gradlew --no-daemon :app:testDebugUnitTest :app:assembleDebug`.

A assinatura de depuração serve exclusivamente para teste. Para release, configure uma chave própria fora do Git via propriedade Gradle `nicktv.signing` apontando para arquivo local com storeFile, storePassword, keyAlias e keyPassword. Não publique senhas ou arquivos de chave.

## Teste isolado na TouroBox

Somente após a compilação e revisão, em rede isolada e mantendo o launcher anterior instalado:
```cmd
adb push app/build/outputs/apk/debug/app-debug.apk /data/local/tmp/NickTV.apk
adb shell pm install -r /data/local/tmp/NickTV.apk
adb shell am start -n com.nicktv.launcher/.HomeActivity
```

Teste o controle remoto, abertura de apps de TV e convencionais, favoritos e opções. Não altere o HOME padrão até concluir o teste. Se necessário, volte ao launcher anterior com:
```cmd
adb shell am start -n com.tvlauncher/.MainActivity
```

O launcher não modifica firmware, não limpa malware do sistema e não garante a segurança de um firmware antigo ou comprometido.

## Origem e licenças

Derivado de [Clean TV](https://github.com/MarinelliPedro/clean-tv), commit `a6a1d51ed830387955f064047e18c4b5f4745a36`, pasta `launcher`, licença MIT original preservada em LICENSE. Créditos originais: MarinelliPedro e contribuidores do Clean TV. Fontes Inter sob SIL OFL 1.1 (arquivo no app). A versão inicial NickTV contém adaptações de identidade, descoberta de apps, preferências e informações de sistema.

Estado: alpha em desenvolvimento. A [compilação e os testes unitários no GitHub Actions](https://github.com/juninhopmd/NickTV/actions/runs/50883394867) concluíram com sucesso. O [artefato APK de depuração](https://github.com/juninhopmd/NickTV/actions/runs/50883394867/artifacts/17474540106) está disponível enquanto não expirar. O teste no dispositivo físico ainda é pendente.

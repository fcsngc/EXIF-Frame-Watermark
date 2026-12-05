# EXIF Frame & Watermark

App de moldura EXIF e marca d'água para fotos, do @flavio_photosx.

Envie uma foto e o app lê os metadados EXIF automaticamente (câmera, lente,
abertura, velocidade, ISO, distância focal e data), monta uma moldura em
10 estilos (incl. Assinatura, Estúdio Dark, Filme 35mm, Borda escura e Linha
laranja) e aplica marca d'água configurável (texto, tamanho, opacidade, cor,
9 posições e modo mosaico). Dentro do app também dá para editar a foto:
brilho, contraste, saturação, temperatura, vinheta, filtros, corte, rotação e
espelho. A exportação é em JPG ou PNG, em alta resolução, e o EXIF original
é preservado no JPG exportado mesmo após as edições. Tudo é processado
localmente, no aparelho.

A tela inicial é limpa: mostra as molduras de cara, com categorias no topo
(Todos, Favoritos, Clássico, Bordas, Assinatura). Ao tocar numa moldura, o
app abre o seletor de foto e vai direto para o editor, com abas Proporção,
Moldura, Logo, Modelo, Parâmetros, Data, Assinatura, Ajustes e EXIF fixo —
dá para deixar abertura, velocidade, ISO, focal, lente, câmera e assinatura
já preenchidos. O download usa ponte nativa no Android (salva na galeria) e
o compartilhar abre a folha de compartilhar do sistema.

Versão atual: **1.4 (versionCode 5, web v7)** — pacote `com.flavio.exifframe`,
`minSdk 26` (Android 8.0), `targetSdk 36` (Android 16), ABIs
`arm64-v8a`, `armeabi-v7a`, `x86_64` e `x86`, com alinhamento de 16 KB.

## O que mudou desde a v2 (1.1)

- **Reformulação comercial (web v4):** splash screen, tela inicial,
  navegação inferior (Início, Editor, Modelos, Perfil), fotos recentes,
  categorias de modelos e identidade visual preto/tons escuros/laranja.
- **Modelos (web v4/v6):** 10 molduras em vez de 5, organizadas em
  Favoritos, Clássico, Bordas e Assinatura; editor com abas Proporção,
  Moldura, Logo, Modelo, Parâmetros, Data, Assinatura, Ajustes e EXIF fixo.
- **Download/compartilhar (web v5 + APK v3):** ponte nativa
  `ExifBridge.java` (interface JavaScript `AndroidBridge`): Baixar salva
  via MediaStore em Pictures/EXIF Frame e Compartilhar usa FileProvider +
  `ACTION_SEND`. Sem ela, o WebView ignora o download e o compartilhar.
- **Home limpa (web v6/v7):** Início mostra só as molduras; a foto é
  escolhida depois de tocar numa moldura. Pré-visualização do editor
  limitada a 34vh para não tampar os controles de baixo; botões "Instalar"
  e "+ Foto" removidos do topo (instalar fica no Perfil).

## Estrutura

- `web/exif-frame-watermark.html` — o app web exportado, em um único arquivo
  HTML (versão web/PWA mais recente).
- `www/` — o conteúdo web empacotado no app Android (`index.html`,
  `exifr.js`, `fonts.css`, `manifest.json`). É a mesma base do arquivo em
  `web/`, já com as referências externas reescritas para arquivos locais.
- `android/` — projeto Android (Capacitor 8): `build.gradle`,
  `variables.gradle`, `settings.gradle` e `android/app/` (manifest,
  `MainActivity.java`, `ExifBridge.java` — ponte nativa JavaScript para
  salvar na galeria e compartilhar no Android — recursos e `build.gradle`).
- `scripts/` — scripts usados para preparar o `www/` e o build:
  `prepare-www.py`, `prepare-www-v3.py` (atual; prepara o `www/` a partir do
  HTML exportado e aplica o patch de preservação do EXIF),
  `prepare-www-v2.py` (versão anterior, mantida) e `resolve-deps.py`
  (utilitário do build manual da v1, hoje substituído pelo build Gradle).

## Como rodar o app web

Abra `web/exif-frame-watermark.html` em um navegador, ou sirva a pasta
`www/` com qualquer servidor estático. Não precisa de internet depois de
carregado: a biblioteca EXIF (`exifr.js`) e as fontes estão vendadas
localmente.

## Como gerar o APK e o AAB (Gradle)

Pré-requisitos: JDK 21, Android SDK (platform android-36, build-tools) e
Node.js 20+.

```bash
npm install
npx cap sync android
cd android
./gradlew assembleRelease bundleRelease
```

O APK sai em `android/app/build/outputs/apk/release/` e o AAB em
`android/app/build/outputs/bundle/release/`. O AAB é o pacote para publicar
na Google Play — ele não instala direto no celular. O APK é o arquivo
instalável (sideload).

Para regenerar o `www/` a partir de uma nova exportação do app web, use
`scripts/prepare-www-v3.py` (ele extrai os ícones do HTML exportado,
reescreve as referências para arquivos locais e aplica o patch que preserva
o EXIF no JPG exportado). Os scripts esperam o HTML exportado em
`web/exif-frame-watermark.html`. Depois de atualizar o `www/`, rode
`npx cap sync android` e confira que
`android/app/src/main/assets/public/index.html` é idêntico ao `www/index.html`
antes de buildar — sem o sync, o Gradle empacota o `index.html` antigo.

## ⚠️ ATENÇÃO — a chave de assinatura (keystore) NÃO está neste repositório

A chave de release (`exif-frame-release.keystore`) e o arquivo
`keystore.properties` (senhas e alias) **não estão aqui, de propósito**.
Guarde-os separadamente, em local seguro e com backup.

Sem a mesma chave, **não é possível atualizar o app já instalado**: uma
nova versão assinada com outra chave só instala depois de desinstalar a
versão atual, e os dados do app são perdidos.

Para assinar o release, coloque o keystore e o `keystore.properties` fora
do repositório (o `android/app/build.gradle` procura o
`keystore.properties` dois níveis acima de `android/`), com:

```properties
storeFile=/caminho/para/exif-frame-release.keystore
storePassword=<senha do keystore>
keyAlias=exifframe
keyPassword=<senha da chave>
```

## O que foi deixado de fora deste repositório (e por quê)

Este backup contém apenas arquivos de texto UTF-8. Ficaram de fora:

- **Keystore e senhas** (`*.keystore`, `*.jks`, `keystore.properties`) —
  segredo, nunca vai para o Git.
- **Arquivos binários** (`*.apk`, `*.aab`, `*.dex`, `*.so`, fontes
  `*.woff2`, ícones e splash `*.png`) — o backup é só de código-fonte.
  As fontes podem ser baixadas de novo com `scripts/prepare-www.py`
  (Google Fonts); os ícones estão embutidos como data-URI no HTML em
  `web/` e são extraídos por `scripts/prepare-www-v3.py`. A biblioteca
  nativa `libexifframe.so` é opcional: o app carrega ela de forma
  defensiva (`NativeLib.safeVersion()`) e funciona sem ela.
- **`node_modules/`, `build/`, `.gradle/` e intermediários do Gradle** —
  gerados pelo build, basta rodar `npm install` e o Gradle de novo.
- **Scripts do build manual da v1** (`build-apk-part1.py`,
  `build-apk-part2.py`) — substituídos pelo build Gradle da v2.

## Permissões

O app só declara a permissão `INTERNET` (o WebView do Capacitor). A foto
é escolhida pelo seletor de fotos do sistema, sem permissão ampla de
armazenamento.

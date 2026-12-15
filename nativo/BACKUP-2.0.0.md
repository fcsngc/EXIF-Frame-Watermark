# Backup LenzFrame 2.0.0 (2026-12-15)

Fonte completa do app oficial `com.flavio.exifframe`, versionName 2.0.0,
versionCode 100 — a versão publicada no teste fechado da Play em 2026-12-15,
substituindo o app web/WebView.

## O que está aqui

Todo o código-fonte em texto (Kotlin/Compose, Gradle, recursos XML, docs):
125 arquivos. Sem keystore, sem senhas de produção (assinatura release lê de
variáveis de ambiente/arquivo externo), sem APK/AAB. A senha "android" no
build.gradle.kts é a padrão pública da chave DEBUG.

## O que NÃO está aqui (limite do conector GitHub: só UTF-8)

53 arquivos binários (~4,1 MB): fontes .ttf, imagens de exemplo (samples),
HaldCLUTs .png e wordmark.png. Eles estão íntegros no tarball completo
`lenzframe-nativo-2.0.0-fonte-2026-12-15.tar.gz`
(SHA-256 em BACKUP-SHA256SUMS.txt; lista completa com hashes em
BACKUP-MANIFEST.txt), guardado na pasta "Backups LenzFrame" do Google Drive
e localmente em ~/workspace/backups-lenzframe/nativo/2026-12-15-2.0.0/.

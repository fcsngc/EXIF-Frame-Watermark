# LenzFrame

App de moldura EXIF e marca d'água para fotos, do @flavio_photosx
(antes chamado "EXIF Frame & Watermark").

Envie uma foto e o app lê os metadados EXIF automaticamente (câmera, lente,
abertura, velocidade, ISO, distância focal e data), monta uma moldura em
24 estilos, em 9 abas (Favoritos, Clássico, Minimalista, Editorial, Frame,
Cinema, Parâmetros, Cover e Assinaturas), e aplica marca d'água
configurável (texto, tamanho, opacidade, cor, 9 posições e modo mosaico).
Dentro do app também dá para editar a foto: Realçar (ajuste automático
clássico, com intensidade), brilho, contraste, saturação, temperatura,
Verde-Magenta, vinheta, desfoque, granulado procedural (com Tamanho e
Rugosidade), gradiente, filtros, corte, rotação e espelho — e colorir com
o Cor Pro (curvas, HSL, split toning e 10 presets de filme). A exportação é em JPG ou PNG, sempre na máxima
qualidade (JPG 1.0, PNG sem perda) e na resolução original da foto, e o
EXIF original é preservado no JPG e no PNG exportados mesmo após as
edições, com ICC (sRGB), XMP e IPTC. Fotos HEIC/HEIF são convertidas para
JPEG dentro do app. Tudo é processado localmente, no aparelho.

A tela inicial é limpa, em preto puro: mostra as molduras de cara, com
categorias no topo e pager por deslize entre as 9 abas, em feed vertical
de um card por linha, cada um com uma foto de exemplo já com a moldura. Ao tocar numa moldura, o app abre o
seletor de foto e vai direto para o editor, com seções Recortar, Estilos,
Ajustar, Cor Pro, Moldura, Logo, Modelo, Parâmetros, Data, Assinatura,
Texto (só nas molduras Cover) e Exportar. Dá para favoritar molduras,
escolher um dos 45 logos reais de marcas (smartphones e câmeras), com
busca — todos no mesmo tamanho visual, sempre na cor original da marca,
com tamanho e posição fixos por moldura — ajustar a fonte
do texto EXIF (fonte, itálico e sublinhado) e deixar localização e legenda
aparecendo no rodapé, com os interruptores independentes "Mostrar data" e
"Mostrar localização" na aba Data. A tela Configurações (Perfil) tem
cartão de perfil compacto (avatar, nome = assinatura, interruptor),
cartão Benefícios Pro, Marca d'água, EXIF fixo padrão (VIP), Idioma
(Português, English, Español e Français), Dicas de uso, Fonte e Créditos.
O download usa ponte nativa no Android (salva na
galeria) e o compartilhar abre a folha de compartilhar do sistema.

Versão atual: **1.10.03 (versionCode 69)** — pacote
`com.flavio.exifframe`, `minSdk 26` (Android 8.0), `targetSdk 36`
(Android 16), ABIs `arm64-v8a`, `armeabi-v7a`, `x86_64` e `x86`, com
alinhamento de 16 KB. O app está em teste fechado na Google Play — **em
breve na Google Play**.

## O que mudou desde a v105 (1.9.46)

- **Pro com Play Billing (1.9.47–1.10.03):** cadeado Pro de verdade
  (Cor Pro, Cover, molduras VIP, EXIF fixo padrão) com desbloqueio
  único de R$ 11,90 via Google Play Billing
  (`capacitor-plugin-cdv-purchase`); compra confirmada em aparelho real
  em 13/12/2026. O `prepare-www-v4.py` empacota o `store.js` do plugin
  e o marcador do Capacitor, com verificações automáticas.
- **Molduras VIP e editor novo (1.9.50–1.10.00):** 8 molduras VIP
  (Horizon, Centerpiece, Capsule, Signature, Axis, Live Moment, Painel
  Simples e Painel Detalhado), selo LenzFrame, editor redesenhado com
  foto fixa e painéis rolando abaixo, Configurações em seções e
  Favoritos em grade de 2 colunas.
- **Diagnóstico (1.10.01):** códigos de erro ao abrir fotos e registro
  de diagnóstico em Configurações.

## O que mudou desde a v97 (1.9.38)

- **Logos e pílula (web v98):** os 45 logos agora têm o mesmo tamanho
  visual, mantêm a cor original da marca (sem variante clara forçada) e
  têm tamanho fixo e posição fixa por moldura; saiu o botão "Sem logo"
  (o interruptor "Mostrar logo" cobre isso) e o vão morto do Vivo
  Pílulas foi fechado. A pílula "Molduras | Configurações" virou um
  elemento flutuante de vidro fosco (liquid glass) na base da Home.
- **Pager e pílula fixa (web v99–v101):** navegação por deslize de volta
  na Home, com pager de 9 abas (scroll-snap); a pílula ficou fixa de
  verdade na base (v99), ganhou destaque deslizante animado (v100) e
  passou a ficar visível também no Perfil, sem botão de voltar (v101).
- **Novo Perfil e idiomas (web v102):** scrim na barra de status; tela
  Configurações redesenhada — cartão de perfil compacto, cartão
  Benefícios Pro (R$ 11,90, pagamento único, liberado até o lançamento)
  e seção Marca d'água recolhida; interface completa em Português,
  English, Español e Français.
- **Favoritos e VIP (web v103):** botão de favoritar virou estrela
  (contorno = não favoritada, laranja cheia = favoritada); selo VIP
  padronizado (dourado) em molduras, EXIF fixo padrão, cartão Pro e Cor
  Pro; engrenagem de Tom/Cor só no filtro selecionado.
- **Granulado e temperatura (web v104):** granulado procedural estilo
  Lightroom (sem repetição, com Tamanho e Rugosidade); temperatura refeita
  como balanço de branco Kelvin de verdade (2800K–12000K) com controle
  separado Verde-Magenta; sem modelo de IA (Real-ESRGAN e MAXIM foram
  avaliados e descartados).
- **Realçar e estrela (web v105):** nova ferramenta Realçar em Ajustar —
  ajuste automático clássico, sem IA: denoise só de cor, auto-níveis,
  curva S, vibrance, clareza e nitidez, com intensidade 0–100 e segurar
  para comparar; estrela de favorito centralizada (SVG).

## O que mudou desde a v62 (1.9.4)

- **Molduras novas (web v63–v66):** Vivo Pílulas, Vivo Centro, Três
  Colunas e Filme 35mm; Capa Letras; a biblioteca de logos cresceu de
  21 para 45 marcas reais de smartphones e câmeras.
- **Molduras clássicas (web v91–v94):** Parâmetros, Assinatura e
  Completa — marca d'água sem moldura em volta da foto, banda fina, o
  logo do rodapé segue a marca escolhida na aba Logo e a fonte do texto
  EXIF funciona nas clássicas.
- **Assinatura Manuscrita (web v96):** papel branco texturizado em
  volta da foto, logo no canto superior e a assinatura salva do usuário
  embaixo, em letra manuscrita (Permanent Marker); nova aba Assinaturas.
- **Organização e VIP (web v95):** Branco Minimal saiu do Clássico e
  foi para o Minimalista; Capa Letras e Parâmetros · Sobre a Foto
  ganharam selo VIP.
- **Cor Pro (web v76–v88):** curvas RGB e por canal (R/G/B), HSL com
  8 cores, split toning e 10 presets de filme (looks HaldCLUT, CC BY-SA
  4.0 — os autores estão nos Créditos do Perfil).
- **Cover e recursos VIP (web v76, v89):** PURE WIND, ECHO e Elysian,
  com Texto (título, frase e lugar). Cover, Capa Letras, Parâmetros ·
  Sobre a Foto e EXIF fixo padrão são VIP — só o selo, sem trava,
  liberados até o lançamento na Play Store.
- **Idioma (web v90):** interface em Português e English, com detecção
  automática do idioma do aparelho e troca no Perfil; dicas de uso do
  EXIF fixo padrão.
- **Compatibilidade e exportação (web v75, v78–v83):** suporte a
  HEIC/HEIF (convertido para JPEG dentro do app); limite de
  decodificação de 50 MP; exportação na resolução original verdadeira;
  EXIF preservado no JPG e no PNG, com ICC (sRGB), XMP e IPTC;
  auditoria técnica (43 itens, com P0, P1, P2 e P3 entregues).
- **Editor (web v77, v85–v86):** prévia otimizada durante a interação,
  zoom por pinça de 1–4×, Recortar melhorado; seletores de cor e
  dropdowns próprios, sem os diálogos nativos do Android.
- **Modernização da interface (web v97 — Etapa 1):** tokens de tema
  unificados (cores, tipografia e espaçamento); nenhuma mudança visual,
  exceto o fundo do botão de favoritos (sólido, sem blur).

## O que mudou desde a v45 (1.8)

- **Diagnóstico do Auto e saída (web v46):** o modo Auto (IA) passou a
  mostrar o motivo real da falha (por exemplo, erro de rede ou HTTP 401
  do servidor do modelo) e ganhou o botão "Tentar novamente"; enquanto o
  modelo carrega, o aviso de indisponível não aparece. A confirmação de
  saída ("Deseja sair do LenzFrame?") foi corrigida — o registro do botão
  voltar do Android agora é repetido até confirmar, e só pergunta na tela
  inicial.
- **Versões (web v47/v49/v51):** só o rodapé do Perfil mudou — "Versão
  1.8.1" (v47), "Versão 1.8.2" (v49) e "Versão 1.8.3" (v51).
- **Fonte do modelo corrigida (web v48):** o download do modelo MobileSAM
  passou a vir de novas fontes (o Hugging Face passou a responder HTTP
  401 na fonte antiga); o carregamento verifica o tamanho baixado antes
  de guardar em cache e tenta a segunda fonte se a primeira falhar.
- **Modelo MobileSAM embutido (web v50):** os dois arquivos do modelo
  passaram a vir dentro do app — sem download no primeiro uso, totalmente
  offline; se o arquivo local falhar, o app volta a baixar da rede.
- **BEN2 no lugar do MobileSAM (web v52):** o motor do modo Auto passou
  a ser o BEN2 Base via Transformers.js (pipeline de remoção de fundo),
  com WebGPU primeiro e fallback automático para WASM, rodando num Web
  Worker para não travar a interface; o modelo (~219 MB) é baixado só no
  primeiro uso e fica em cache. A máscara passou a ser registrada como
  alfa real (transparência gradual, sem corte binário) e ganhou uma
  camada extra de desfoque progressivo no fundo. O MobileSAM antigo
  continuou intacto e comutável pelo botão "Motor do Auto", até a
  validação do novo motor. **Versão (web v53):** só o rodapé do Perfil
  passou de "Versão 1.8.3" para "Versão 1.9.0".
- **Correção do createImageData (web v54):** o modo Auto (BEN2) quebrava
  com "Failed to execute 'createImageData'": o worker confiava em
  `width`/`height` do resultado do Transformers.js, que nem sempre vêm
  como números — agora o resultado é normalizado (lista, dims de tensor,
  canais, escala float/byte) e validado antes de converter, e a conversão
  usa o construtor `ImageData` com `Uint8ClampedArray` RGBA, com logs por
  etapa no status de falha.
- **Versão (web v55):** só o rodapé do Perfil passou de "Versão 1.9.0"
  para "Versão 1.9.1".
- **Máscara vazia e modelo local (web v56):** o diagnóstico da máscara
  media só o canal vermelho da foto (o "233" do registro era a parede,
  não a máscara) — agora as estatísticas são por canal, o guarda "sem
  assunto" olha a máscara bruta e, se um caminho devolver máscara vazia,
  o worker tenta o próximo antes de desistir. O BEN2 passou a carregar
  primeiro dos arquivos embutidos no app (`assets/ben2/`), sem baixar
  nada, e só baixa do Hugging Face quando eles não existem (versão web).
  **Versão (web v58):** só o rodapé do Perfil passou de "Versão 1.9.1"
  para "Versão 1.9.2".
- **Fim do reconhecimento por IA (web v59):** o modo Auto ("Detectar
  assunto") e os dois motores de IA (BEN2 e MobileSAM) foram removidos
  por completo — o app voltou a ser leve (~3,6 MB), sem arquivos de
  modelo. O Desfoque continua com os modos manuais Total, Radial e
  Pincel (intensidade, suavidade, inverter, círculo arrastável e pincel
  com máscara) na prévia e na exportação, e o Gradiente linear segue
  como ferramenta própria. Preferências antigas salvas no modo Auto
  passam para Total sozinhas. O fundo "Desfoque gaussiano" da Moldura
  continua.
- **Versão (web v60):** só o rodapé do Perfil passou de "Versão 1.9.2"
  para "Versão 1.9.3".

## O que mudou desde a v36 (1.7)

- **Ajustes novos (web v37):** pinça bloqueada no app todo, liberada
  só no Recortar e no recorte da foto de perfil; confirmação "Deseja
  sair do LenzFrame?" ao apertar voltar na tela inicial; Recortar com
  pinça (a foto se move por baixo do retângulo), botão "Centralizar" e
  grade de terços; Granulado (0–100) no Ajustar; gradiente linear estilo
  Lightroom no Ajustar (intensidade -100 a +100, ângulo, degradê,
  arrastar na foto para posicionar); desfoque seletivo em Desfoque —
  Total, Auto (IA MobileSAM, roda no aparelho; o modelo é baixado no
  primeiro uso e fica em cache para uso offline), Radial e Pincel, com
  intensidade, suavidade e inverter; saiu o botão de favoritar de dentro
  da seção Moldura; botões de cor da borda (Branco, Preto, Desfoque
  gaussiano) simétricos e uniformes, e o fundo em desfoque gaussiano
  mais forte e presente.
- **Layout do editor (web v38):** a prévia da foto no Editar ficou com
  altura fixa de 44dvh no topo (cerca de metade da tela), com os
  controles rolando embaixo — a foto nunca mais some ou é espremida
  enquanto se ajusta.
- **Granulado e Redefinir (web v39):** o Granulado foi corrigido — antes
  o slider não mudava nada na foto; agora o grão aparece na prévia e na
  exportação. Novo botão "↺ Redefinir" na barra do Editar: volta toda a
  edição ao zero sem apagar a foto nem as preferências (e pode ser
  desfeito). O Gradiente virou ferramenta própria, com chip ao lado do
  Granulado.
- **Mais filtros e Tom/Cor (web v40):** 14 filtros novos (20 no total):
  Iluminado, Porcelana, Rico (vivo), Suave, Preto e Dourado,
  Azul-petróleo, Cibernético (Xiaomi), Rosé, Esmeralda, Entardecer,
  Neon, Filme, Desbotado e Mono Azul. Cada filtro tem ajuste próprio de
  Tom e Cor — grade arrastável, sliders de -100 a +100, leitura
  "Tom X · Cor Y" e botão Zerar — valendo na prévia, nas miniaturas e
  na exportação, salvo nas preferências e coberto pelo desfazer/refazer
  e pelo Redefinir. Saiu o bloco "Moldura atual" da seção Moldura e o
  vão preto embaixo dos filtros foi fechado.
- **Engrenagem e tonalidade suave (web v41):** a miniatura do filtro
  selecionado mostra uma engrenagem ⚙ — tocando nela (ou no filtro já
  selecionado) abre o painel de Tom/Cor; o painel só aparece quando
  chamado e fecha ao trocar de filtro ou categoria. A tonalidade ficou
  mais suave (giro de matiz de ±90° para ±35°, saturação de 0,65× a
  1,35×). O vão do Ajustar foi fechado.
- **Ajustes da foto e vão (web v42):** saiu o cartão "Ajustes da foto"
  do Ajustar (a grade de ferramentas ocupa o painel) e o vão do Estilos
  foi fechado de verdade em todas as categorias, inclusive nas com
  poucos filtros.
- **Nome fora das molduras e fim da Huawei Vivo (web v43):** o nome
  "@flavio_photosx" saiu de todos os cartões de exemplo da Home e do
  masthead da Editorial Capa (só "REVISTA DE FOTOGRAFIA"); o padrão da
  assinatura e da marca d'água passa a vir vazio para um usuário novo —
  a assinatura já salva no aparelho não muda. A moldura Huawei Vivo foi
  removida por completo — ficam 14 molduras, todas alcançáveis e sem
  aba vazia.
- **Esteira de filtros (web v44):** as miniaturas dos filtros no Estilos
  viraram uma esteira reta — uma fileira única horizontal de miniaturas
  iguais e menores, deslizando para o lado, com a engrenagem ⚙ mantida
  no filtro selecionado.
- **Versão (web v45):** só o rodapé do Perfil passou de "Versão 1.7"
  para "Versão 1.8".

## O que mudou desde a v35 (1.7)

- **Renomeado para LenzFrame (web v36):** o aplicativo passou a se
  chamar "LenzFrame" em todos os lugares visíveis — título da página,
  splash (mantendo o destaque laranja em "Frame"), cabeçalho, manifesto
  PWA (`name` e `short_name`), rótulo do app no Android e título usado
  ao compartilhar uma foto. Nenhuma mudança funcional: as 15 molduras,
  a leitura EXIF, a exportação em qualidade máxima, os favoritos, os
  logos, o Perfil e os interruptores de data e localização seguem iguais.
  O nome do pacote continua `com.flavio.exifframe` (o app instala por
  cima das versões anteriores, sem desinstalar) e o nome deste
  repositório continua `EXIF-Frame-Watermark`. O `versionName` continua
  1.7; só o `versionCode` subiu, para 9. Uma busca na web confirmou que
  não existe outro aplicativo chamado "LenzFrame".

## O que mudou desde a v24 (1.6)

- **Molduras (web v25):** saíram Preto Cinema, Estúdio Dark, Filme 35mm,
  todas as molduras de Bordas, todas as de Polaroid e o Scope Técnico —
  ficam 15 molduras, sem órfãs e sem abas vazias. Nova aba "Frame", com
  "Frame" (foto centrada numa borda larga, com legenda abaixo: localização,
  data e crédito) e "Fina com Assinatura" (borda fina, assinatura no
  canto inferior direito dentro da foto). Em Parâmetros, "Parâmetros ·
  Sobre a Foto" (foto em tela cheia, logo da marca no topo, linha em
  itálico e parâmetros em negrito na base) e "Ficha Técnica" (foto à
  esquerda e ficha técnica à direita, com TakenAt, Localização, Focal,
  Abertura, Velocidade, ISO, Foto por e Câmera). Logo real da Zeiss na
  biblioteca (21 logos). O botão voltar virou um círculo com uma seta
  dentro, no editor e no Perfil.
- **Vão e data (web v26/v27):** a prévia da moldura Frame não tem mais o
  vão — a barra é dimensionada pelas linhas desenhadas, com a legenda
  colada na foto, e a prévia não tem mais altura fixa nem pisca/pula a
  cada renderização. O interruptor "Mostrar data" agora vale em todas as
  molduras, na prévia e na exportação (a v26 auditou todas; a v27
  corrigiu o "Parâmetros · Sobre a Foto", que tinha ficado de fora).
- **Legenda e localização (web v28):** a prévia do Editar mostra a foto
  emoldurada inteira, sem cortar a linha da legenda embaixo. Novo
  interruptor "Mostrar localização" na aba Data, ao lado do "Mostrar
  data", ligado por padrão e salvo no aparelho; os dois são
  independentes — desligar um não esconde o outro, e com os dois
  desligados a linha some sem deixar vão.
- **Deslize (web v29–v33):** houve uma tentativa de navegação por deslize
  na Home (v29–v32), mas ela ficou instável — na v29 travou a Home e
  deixou os cards em branco; depois a imagem descia a cada deslize, o
  cabeçalho sumia e o indicador ficava dessincronizado — e foi removida
  por completo na v33. A Home voltou a ser como antes: título, abas de
  categoria e feed vertical de cards.
- **Perfil (web v34):** a seção "Sobre o app" foi removida por completo
  (teste de compatibilidade, cartão de instalação e informações do app).
  O Perfil mantém foto, assinatura, EXIF fixo padrão, Dicas, Fonte,
  Privacidade, Sobre mim e a versão no rodapé.
- **Versão (web v35):** só o rodapé do Perfil passou de "Versão 1.6"
  para "Versão 1.7".

## O que mudou desde a v8 (1.5)

- **Redesign editorial (web v9):** Home em preto puro, categorias como
  abas de texto, feed vertical de um card por linha, cada um com uma foto
  de exemplo já com a moldura EXIF.
- **Novas molduras (web v10/v14):** 21 molduras no total. Saíram as 6 de
  Smartphone e a Assinatura; entraram Vivo Pílulas (4 pílulas de
  parâmetros), Huawei Vivo (focal grande em coluna própria) e Vivo Centro
  (linha "data | parâmetros | localização") — todas sem logo embutido; o
  logo é opcional, pela biblioteca.
- **Biblioteca de logos (web v11/v19/v21):** 20 logos reais (SVGs
  oficiais) numa grade simples de quadrados; o logo é desenhado dentro do
  rodapé, sempre opaco, com tamanho e posição (Esquerda, Centro ou
  Direita) no rodapé e versão clara/escura automática pela cor da barra.
- **Editor dedicado de foto (web v16):** Ajustar com slider grande e
  ferramentas (Brilho, Contraste, Saturação, Temperatura, Vinheta,
  Desfoque), Estilos com filtros e prévia real na foto, Recortar com
  alças, rotação fina, proporções, girar/espelhar e desfazer/refazer.
- **Favoritos reais (web v19/v20):** botão "+"/"✓" nos cards e no editor;
  a aba Favoritos mostra só as molduras favoritadas, com botão
  "Adicionar molduras".
- **Perfil redesenhado (web v20/v21):** foto de perfil com ferramenta de
  recorte (arrastar e zoom, 512×512), assinatura/marca d'água, EXIF fixo
  padrão (só no Perfil), fonte usada, Sobre mim com Instagram e bio,
  Privacidade e versão 1.6.
- **Moldura (web v21/v22):** cor da borda/fundo só em Branco, Preto e
  Desfoque gaussiano (fundo com a própria foto desfocada); fonte do texto
  EXIF com seletor (Padrão, Mono, Serifada, Sistema), itálico e
  sublinhado, com a altura da barra escalando junto ao tamanho do texto;
  molduras perfeitamente centralizadas na prévia e na tela cheia.
- **Localização e legenda (web v23):** a localização digitada na aba Data
  aparece no rodapé (Vivo Centro, barra clássica e outras molduras) e a
  legenda opcional aparece numa linha própria do rodapé, mesmo com a
  assinatura desligada.
- **Exportar (web v24):** sem ajuste de qualidade — a exportação é sempre
  na máxima (JPG 1.0, PNG sem perda); botões Baixar e Compartilhar lado
  a lado.
- **EXIF fiel:** a distância focal exibida é o equivalente em 35mm quando
  presente (ex.: 135mm), com a focal real registrada; a data preserva a
  hora. O EXIF fixo só entra quando a foto não tem os dados, salvo quando
  "Priorizar EXIF fixo" está ligado.

## O que mudou desde a v7 (1.4)

- **Aba Modelos removida (web v8):** a navegação inferior agora tem só
  Início, Editor e Perfil. As 10 molduras vivem direto no Início, com as
  categorias no topo; trocar de modelo continua pelo botão "Trocar Modelo"
  no editor.
- **Pré-visualização corrigida (web v8):** saiu o limite de 34vh, que
  achatava/esticava a foto. A área da prévia agora tem 54dvh, fundo preto
  limpo, e a foto mantém a proporção original sem distorção
  (`object-fit: contain`), com os controles logo abaixo.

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
  `prepare-www.py`, `prepare-www-v4.py` (atual; prepara o `www/` a partir do
  HTML exportado e aplica o patch de preservação do EXIF),
  `prepare-www-v3.py` e `prepare-www-v2.py` (versões anteriores, mantidas)
  e `resolve-deps.py` (utilitário do build manual da v1, hoje substituído
  pelo build Gradle).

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
`scripts/prepare-www-v4.py` (ele extrai os ícones do HTML exportado,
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
  `web/` e são extraídos por `scripts/prepare-www-v4.py`. A biblioteca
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

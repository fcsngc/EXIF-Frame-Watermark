# LenzFrame Nativo

## Troca oficial 2.0.0 (versionCode 100) — pacote oficial, sem dev unlock

Preparada 2026-12-15 (NÃO enviada à Play): `applicationId` volta a
`com.flavio.exifframe`, `versionName 2.0.0`, `versionCode 100`, rótulo
"LenzFrame" — instala POR CIMA do app atual (mesma chave oficial,
cert SHA-256 `1593a6dd…f9f8d8` = 15:93:A6:DD…F8:D8), não mais ao lado
como o `.native` 0.70.0/72. Ícone adaptativo novo na paleta
grafite #23272B / prata névoa #D8DEE3 (anel) / laranja incandescente
#FF5E00 (selo ƒ, mesmo path da splash) + fallback vetorial.
**Desbloqueio de desenvolvimento removido por completo** (campo
`devUnlock`/`devProUnlock`, `setDevUnlock`, trava `.native`, toggle e
strings PT/EN/ES/FR do Diagnóstico — Diagnóstico segue só leitura:
versão/aparelho/tela/instalador/erros locais; zero referências no
código e no DEX). Pro só via compra/restauração confirmada da Play
(`lenzframe_pro`, preço da Play com reserva local); paywall lista 6
benefícios nos 4 idiomas: Cápsula de Vidro, edição em lote, Cor Pro,
presets de filme, molduras exclusivas e EXIF fixo padrão (card Pro
das Configurações idem). Créditos auditados em Sobre › Créditos
(4 idiomas): Pat David + Juan Melara (CC BY-SA 4.0 via
NatronGitHub/clut), fontes Manrope/IBM Plex Mono/Oxanium (SIL OFL 1.1)
e Permanent Marker (Apache 2.0), marcas sem afiliação — e linha nova
de bibliotecas AndroidX/Jetpack Compose + Play Billing (Apache 2.0).
Assinatura release lida de `~/workspace/android-apk/keystore.properties`
(fora do projeto; alternativa `LENZFRAME_KEYSTORE_PROPERTIES`/env —
nenhum segredo no repo). Release e optimized agora são R8+shrink com
a chave OFICIAL (optimized não usa mais debug). Build
`bundleRelease assembleRelease assembleOptimized` OK (12m28s + 6m50s
após remover a chave legada; CA AD:11:C3:D0… idêntica), artefatos em
`~/workspace/your_files/lenzframe-nativo/oficial/`:
`LenzFrame-2.0.0-100.aab` 8.521.649 bytes SHA-256 c24e7cf8…48552
(jar verified, módulo base + BUNDLE-METADATA), `-release.apk`
5.794.277 bytes SHA-256 afcbf405…59149, `-otimizado.apk` 5.794.284
bytes SHA-256 b2ae2f85…fcd8; aapt nos dois APKs:
com.flavio.exifframe 2.0.0/100, compile/target 37, min 26, label
LenzFrame. Ressalvas: instalar por cima do web preserva o diretório
de dados, mas as prefs do nativo são próprias — favoritos/assinatura
do web NÃO migram sozinhos (ponte = importar o .json exportado;
exportação no web ainda pendente); compra/restauração Pro só valida
de verdade instalada pela Play (APK por fora mostra o link da Play);
sem teste físico na VM — confirmar no vivo ícone, abertura por cima
do atual, Pro comprado/restaurar e paywall.

## Tom/Cor calibrado quente/frio (v0.70.0-nativo, versionCode 72)

Comparação do Flavio (2026-12-15): nos extremos ±100/±100 o nosso ficava rosa/ciano ou verde/amarelo, a referência (galeria) fica só quente/frio sutil. Causa: Tom era hue-rotate de ±35° (herança do web) + saturação 0,65×–1,35×. Calibração em `PhotoFilter.matrixWith` (mesma matriz na prévia, miniaturas, lote e exportação): Tom vira quente/frio por ganho de canal (extremo R ±14%, G ±3%, B ∓16%; positivo esquenta, negativo esfria, sem girar matiz), Cor vira saturação contida 0,78×–1,22×, os dois com curva suave (expoente 1,25 — meio do pad delicado). Eixos do pad já batiam com a referência (horizontal = Cor, vertical = Tom, canto inferior-esquerdo = -100/-100) e não mudaram; valores salvos por filtro mantêm o número, só o efeito fica sutil. Hint do painel atualizado nos 4 idiomas. Build assembleOptimized OK (5m38s), otimizado 5.770.660 bytes SHA-256 1d851186…f5d96, aapt com.flavio.exifframe.native 0.70.0/72 compile/target 37 min 26, mesma chave debug fixada — instala por cima da v0.69. CA idêntica (AD:11:C3:D0…). Sem teste físico na VM — confirmar no vivo os dois extremos contra a referência.

## Pad Tom/Cor imersivo (v0.69.0-nativo, versionCode 71)

Conceito do Flavio (2026-12-15, código web de referência): pad de Filtros refeito em Compose original — gradiente teal #68B0C0→#245060, altura 190dp, raio 28dp, grade de pontos brancos, pontos acesos em máscara radial ao redor do thumb (alpha/raio por distância), crosshair central, halo + thumb com escala elástica 1,35× no arrasto, ímã no centro (raio ~10dp) com háptico firme ao encaixar. Eixos e lógica preservados (horizontal = Cor, vertical = Tom, -100..100, sliders/Zerar/fechar intactos); toque aplica ao pressionar. Build assembleOptimized OK (14m45s; CA do proxy girou AD:11:C3:D0… e foi substituída no JDK 21; cache de dependências estava frio), otimizado 5.770.660 bytes SHA-256 e3881cd2…94b, aapt com.flavio.exifframe.native 0.69.0/71 compile/target 37 min 26, mesma chave debug fixada — instala por cima da v0.68. Sem teste físico na VM — confirmar no vivo: brilho dos pontos, ímã/háptico no centro e fluidez do arrasto.

## Paleta grafite/prata/laranja incandescente + splash logo reveal (v0.68.0-nativo, versionCode 70)

Aprovado pelo Flavio (2026-12-15, prévia lado a lado + logo reveal do promo): paleta 60/30/10 — grafite #23272B nos fundos, prata névoa #D8DEE3 (textos secundários/bordas), laranja incandescente #FF5E00 (brilho #FF8A1E) só em ação/destaque. Tokens em Theme.kt (LenzGrafite/LenzPrataNevoa/LenzDeepBlack; LenzBlack virou alias do grafite) + 87 cores hardcoded da UI remapeadas pra escala grafite/prata; molduras/exportação intocadas, área da foto/fullscreen/curvas e splash seguem preto profundo. Contrastes WCAG conferidos: texto/grafite 12,4:1, prata/grafite 11,1:1, prata/superfície 9,0:1, laranja/grafite 4,9:1, grafite profundo sobre laranja 5,7:1 (onPrimary trocado; branco ficava 3,1:1). Splash vira logo reveal ~1,4s: selo ƒ laranja com overshoot elástico e glow, letras de "LenzFrame" subindo em cascata, linha laranja varrendo, linha EXIF mono no fim; movimento reduzido nasce pronto sem tempo forçado. Build assembleDebug+assembleOptimized OK (1ª tentativa caiu no lintVital por SSL sem flags de proxy; 2ª com proxy do ambiente, 5m17s), debug 15.647.342 bytes SHA-256 d6c85502…7ea, otimizado 5.770.660 bytes SHA-256 4894f359…738, aapt com.flavio.exifframe.native 0.68.0/70 compile/target 37 min 26, mesma chave debug fixada — instala por cima da v0.67. CA idêntica (53:C2:8B:2C…). Sem teste físico na VM — confirmar no vivo: paleta nas telas, splash reveal e legibilidade dos textos secundários.

## Configurações: assinatura simples, sem dados, Moldura sem VIP (v0.67.0-nativo, versionCode 69)

Pedidos do Flavio (2026-12-15, print): dentro de Moldura sai o layout de perfil (avatar f/, "Sua assinatura", lápis) — fica só a linha **Assinatura** com toggle igual à de Ativar marca d'água + campo do texto da assinatura (dados preservados em ParamsPreferences, avatar.jpg intacto, legenda segue editável na aba Assinatura do editor). Bloco de dados removido das Configurações: seção "Exportação e dados" vira só **Exportação** (formato/qualidade), sem Importar dados (importação por abrir o .json no app segue no MainActivity). Selo VIP sai do cabeçalho da seção **Moldura** (funções normais dentro; VIP só nos itens internos, ex. EXIF fixo). Build assembleDebug+assembleOptimized OK (14m5s; 1ª tentativa falhou — regex de limpeza levou o aboutTitle junto, restaurado), debug 15.647.342 bytes SHA-256 7f2ceaf4…688a, otimizado 5.770.660 bytes SHA-256 723fb530…7732, aapt com.flavio.exifframe.native 0.67.0/69 compile/target 37 min 26, mesma chave debug fixada — instala por cima da v0.66. CA do proxy tinha girado (53:C2:8B:2C…) e foi substituída no JDK 21. Sem teste físico na VM — confirmar no vivo: Moldura sem VIP/perfil, toggle de assinatura e seção Exportação sem dados.

## Swipe de abas sem lag (v0.66.0-nativo, versionCode 68)

Feedback Flavio (2026-12-15): lags ao passar de aba pra aba na Home. Causas: (1) cada card compunha a Preview inteira da moldura (textos, logo SVG, pílulas) quando a página entrava — 8-16 previews no meio do arrasto; (2) o contador lia `pagerState.currentPage` no corpo da Home, recompondo Home/pager inteiros a cada troca de página no meio do swipe; (3) stagger rodava também na página vizinha pré-composta; (4) elástico horizontal no pager disputava cada delta (nested scroll + pointerInput). Correções: thumbs pré-renderizadas — cada card mostra uma imagem pronta (moldura+foto+EXIF+logo desenhados uma vez em IO pelo mesmo `renderExport`, largura 440px, cache estático LRU 40 por moldura+logo, prefetch página+vizinhas só ao assentar, 4 renders em paralelo; amostra decodificada software ≤480px); contador+edição em lote isolados em `HomeCounterRow`; stagger só na 1ª página/entrada; elástico fora do pager (vertical da grade fica); fade de página e beyondViewport=1 mantidos (agora baratos). Entrega dupla: debug e **otimizado** (R8, sem debuggable, mesma chave — o debug por si só derruba FPS; medir o lag no otimizado). Build assembleDebug+assembleOptimized OK (15m28s), debug 15.680.110 bytes SHA-256 baec135f…cdcc, otimizado 5.770.660 bytes SHA-256 fcdffccf…d7b, aapt com.flavio.exifframe.native 0.66.0/68 compile/target 37 min 26, mesma chave debug fixada — instala por cima da v0.65. CA do proxy tinha girado (AF:63:46:69…) e foi substituída no JDK 21. Sem teste físico na VM — confirmar no vivo: swipe entre abas (otimizado), thumbs iguais às previews de antes (inclusive Cápsula de Vidro e assinatura), primeira abertura sem cards vazios por muito tempo.


## Princípios de animação + detalhes de design (v0.65.0-nativo, versionCode 67)

Passe de movimento a partir das referências do Flavio (2026-12-15), sem mudar o design aprovado, a Cápsula de Vidro nem o Billing; tudo transform/alpha em `graphicsLayer` (sem blur, sem relayout), movimento reduzido do sistema respeitado em tudo. Novo `ui/theme/Motion.kt`: curvas compartilhadas (slow-out entrada, slow-in saída, slow in/out troca de estado), `staggerIn` (entrada escalonada 28 ms/item, teto 8), `originIn` (painel nasce do canto do gatilho), `rubberBand` (elástico de overscroll com resistência crescente + mola na volta) e `edgeFadeHorizontal` (fade nas bordas de esteira). Aplicado: stagger nos cards da Home (só 1ª entrada), barra de ferramentas do editor, título/cards das Configurações e botões do sucesso; origem ciente no overflow ⋯ (topo-direita), folha Salvar (borda de baixo, agora animada entrando/saindo), diálogos (centro), troca Home↔Configurações (lado da pílula) e abertura do editor; squash/stretch no `pressSpring` (encolhe mais na vertical, magnitudes de antes) com overshoot na volta; elástico no pager e grade da Home, Configurações, conteúdo da folha e barra de abas do editor; antecipação no Salvar da folha (0,97 em 80 ms antes do progresso); progresso slow-out; selo ✓ do sucesso com follow-through (passa do tamanho e assenta), partículas sobem uma vez e assentam sumindo (sem loop); UI toda ≤300 ms (folha 450→280, painel 380→260, acordeão 420→280 etc. — exceções: progresso de renderização e partículas do peak-end); tudo interruptível (`animate*AsState`/mola/`Animatable`). Detalhes: raio concêntrico (arte do card Home 16−10=6, thumb da esteira 16/14, imagem do sucesso 24−12=12), bordas translúcidas sutis no lugar de contornos duros, fade nas bordas das esteiras de molduras/filtros/ajustes/categorias/barra de abas (grade de logos não rola na horizontal — sem fade), profundidade por superfície mais clara + sombras menores (pílula/folha/overflow), traço dos ícones do editor mais pesado casando com os rótulos ExtraBold. Build assembleDebug OK (10m14s, VM reiniciou no meio e a CA girou 2× — vigente 49:66:29:A6… substituída no JDK 21), APK 15.680.110 bytes, SHA-256 d786f709…bea72, aapt com.flavio.exifframe.native 0.65.0/67 compile/target 37 min 26, mesma chave debug fixada (cert 4404b881…) — instala por cima da v0.64. Sem teste físico na VM — confirmar no vivo: stagger/elástico sem engasgo, folha Salvar entrando, sucesso assentando.

## Recortar primeiro + Configurações sem perfil (v0.64.0-nativo, versionCode 66)

Pedidos do Flavio (2026-12-15): (1) abrir foto cai direto na função **Recortar**, não em Molduras — aba inicial do editor vira CROP (sessão chaveada por foto+moldura, cada foto nova começa no recorte; trocar de foto dentro do editor mantém a aba atual). (2) Configurações: card de perfil/"Sua assinatura" sai do topo; controles de assinatura (avatar, toggle ativa, texto, legenda, trocar/remover foto) migram pra dentro da seção **Moldura** (primeiro bloco, subtítulo Assinatura, sem card próprio), mesmos dados (`ParamsPreferences` + `avatar.jpg`, nada perdido); **Sua edição** (estatísticas) e **Benefícios Pro** sobem pro topo. Build assembleDebug OK (11m29s, compilação fria), APK 15.647.342 bytes, SHA-256 7dfccff5…3825, aapt com.flavio.exifframe.native 0.64.0/66 compile/target 37 min 26, mesma chave debug fixada — instala por cima da v0.63. CA do proxy tinha girado (CD:71:78:38…) e foi substituída no JDK 21. Sem teste físico na VM — confirmar no vivo: foto abre no Recortar e assinatura editável em Configurações > Moldura.

## Grade da Home nivelada + contador no canto (v0.63.0-nativo, versionCode 65)

Feedback Flavio (print 2026-12-15): Favoritos e Clássico não estavam na mesma linha ao deslizar. Causa: só Favoritos tinha o contador "N molduras" como item da grade, empurrando a primeira fileira pra baixo. Correção: grade única pra Favoritos e todas as categorias (mesmo topo 18dp, 2 colunas, gaps 14dp), cards de moldura e Adicionar com a mesma proporção fixa 100/137 e nome em altura fixa — fileiras niveladas e simétricas em todas as abas. Contador saiu da grade e virou pílula discreta no canto esquerdo da fileira superior, na mesma altura da pílula Edição em lote à direita (mostra a contagem da aba atual, incl. favoritos salvos), sem atrapalhar a rolagem. Build assembleDebug OK (1m22s), APK 15.647.342 bytes, SHA-256 f994231c…a98f1e, aapt com.flavio.exifframe.native 0.63.0/65 compile/target 37 min 26, mesma chave debug fixada (cert 4404b881…) — instala por cima da v0.62. CA idêntica (63:07:67:81…). Sem teste físico na VM — confirmar no vivo deslizando Favoritos↔Clássico.


## Sucesso ao Salvar (v0.62.0-nativo, versionCode 64)

Fluxo original inspirado no conceito do vídeo: tocar Salvar fecha a folha e abre renderização em tela cheia com prévia emoldurada e barra de progresso (avança até 92% e só conclui com o arquivo pronto, sem percentual exato inventado). Sucesso mostra prévia amostrada do arquivo realmente salvo, selo ✓, "Salvo na galeria", dimensões/formato/qualidade original, partículas discretas (respeita movimento reduzido), **Compartilhar em destaque logo abaixo da confirmação** e depois Ver na galeria / Continuar criando (abre o seletor pra próxima foto; cancelar volta ao editor). Mesmo estado já salvo reabre o sucesso sem duplicar arquivo nem contar exportação. Compartilhar direto da folha preservado como antes (seletor do sistema + toast, sem tela intermediária); travas Pro, EXIF, estatísticas e avaliação intactos. Textos PT/EN/ES/FR. Build assembleDebug OK (3m23s), APK 15.663.726 bytes, SHA-256 a1d7fecb…f41e, aapt com.flavio.exifframe.native 0.62.0/64 compile/target 37 min 26, mesma chave debug fixada — instala por cima da v0.61. CA do proxy tinha girado (63:07:67:81…) e foi substituída no JDK 21. Sem teste físico na VM — confirmar no vivo: progresso, sucesso, compartilhar da tela de sucesso e Ver na galeria.

## Cápsula: centro limpo, dobra só na borda (v0.61.0-nativo, versionCode 63)

Feedback Flavio (2026-12-15): a nossa distorcia a imagem da cápsula inteira; a referência tem centro limpo/nítido, distorção só na borda/faixa da cápsula, suave sem bandas — mesmo com Desfoque 0 / Refração 20 / Brilho 25 / Dispersão 0. Causa: a v0.60 usava banda de lente de 0,52× a altura (a cápsula toda, centro a 0,50× da borda) com deslocamento sublinear até 1,25× — com Refração 20 o meio do caminho centro→borda já deslocava ~0,15× a altura. Correção (mesma fórmula CPU prévia=exportação): faixa da borda = 0,20× a altura (60% centrais com bend exatamente 0, imagem intocada), perfil smoothstep^1,5 (derivada zero nas duas pontas — sem degrau/linha onde a faixa começa; a 0,15×H do fio bend ≈0,06, a 0,05×H ≈0,78, no fio 1: dobra forte só na borda), forças lineares moderadas (refração até 0,65×H: 20→0,13× só no fio, padrão 45→0,29×; dispersão até 0,11×H na mesma faixa; desfoque até 0,10×H), especular u²+u⁸ na faixa, gradiente de brilho concentrado nas faixas de cima/baixo (stops 0/0,22/0,82/1) agora também na exportação (paridade). Padrões novos 0/45/35/30 alinhados no data class e no fallback das prefs (valores salvos não mudam — os 0/20/25/0 dele agora dão borda suave e centro limpo). Margem da fonte em cache 1,75→0,95×H (soma das forças máximas 0,86×H): borrão em cache menor/mais rápido; arrasto intacto (interativo ≤360px latest-wins, mapa fatorado, hápticos; bend/especular viraram polinômio+sqrt, sem pow). Build assembleDebug OK (1m37s), APK 15.614.574 bytes, SHA-256 11db49c5…06c6, aapt com.flavio.exifframe.native 0.61.0/63 compile/target 37 min 26, mesma chave debug fixada (cert 4404b881…) — instala por cima da v0.60. CA idêntica (2F:06:55:37…). Sem teste físico na VM — confirmar no vivo: centro limpo com os valores dele, dobra só na borda comparando com a referência e arrasto sem delay.

## Lente de vidro forte (v0.60.0-nativo, versionCode 62)

Comparação do Flavio (2026-12-15): nossa cápsula era quase só contorno; a referência tem refração de lente grossa pela cápsula inteira, com dobra/compressão nas bordas e vidro limpo. Causa: deslocamento máximo 0,33× a altura (refração 68 × 0,48) com bend pow 2,2 concentrado na bordinha. Correção (mesma fórmula prévia=exportação): refração vira curva sublinear até 1,25× a altura (padrão 84 ≈ 1,09×; valor salvo 68 ≈ 0,92× — borda de cima amostra perto da parte de baixo e vice-versa, dobrando a imagem nas faixas), banda de lente = 0,52× a altura (perfil de espessura pela cápsula toda, independente do canto), bend pow 1,25 (efeito atravessa a cápsula, não só a borda), dispersão até 0,30× (padrão 62, franja RGB visível), desfoque contido 0,12× (padrão 10, limpo não fosco), véu mínimo, especular/borda mais fortes. Padrões novos 10/84/48/62 (salvos não mudam, forças novas valem pra eles). Margem da fonte em cache 0,90→1,75× a altura pra cobrir o deslocamento novo sem clamp; arrasto intacto (mapa/borrão em cache, interativo ≤360px latest-wins — mesmo nº de amostras por tick). Build assembleDebug OK (1m36s), APK 15.614.574 bytes, SHA-256 8e659129…a0ea, aapt com.flavio.exifframe.native 0.60.0/62 compile/target 37 min 26, mesma chave debug fixada — instala por cima da v0.59. CA idêntica (2F:06:55:37…). Sem teste físico na VM — confirmar no vivo: lente visível comparando com a referência e arrasto sem delay.

## Vidro sem delay no arrasto + visual limpo (v0.59.0-nativo, versionCode 61)

Feedback Flavio 2026-12-15: v0.58 otimizada, mas arrastar a refração tinha um delayzinho — só aplicava instantâneo tocando nos valores. Causa: cada tick novo do slider incrementava a geração e ABORTAVA a passada interativa em voo antes de publicar; arrastando, nenhum quadro saía até pausar (tocar num valor não tinha tick seguinte pra abortar). Correção: passe interativo imediato com fonte ≤360px (era 540), sem debounce/throttle e sem abortar por geração nova — termina, publica o quadro (poucos ticks atrás, worker serial nunca sobrescreve quadro mais novo) e o canal conflated entrega só o valor mais novo pro passe seguinte; aborta só se a foto trocar ou sair da tela. Refinamento ≤1080px ~90 ms após parar (esse sim cancelável por geração). Mapa de amostragem fatorado (normal+bend+especular, sem as forças): arrastar refração/dispersão/brilho reusa o mapa; borrão em cache só da região da cápsula + margem máxima (arrastar desfoque reborra ~1/4 dos pixels). Visual do vidro a pedido dele — limpo/nítido, não fosco: desfoque contido (0,35→0,18 da altura), véu e especular bem mais discretos, bend concentrado na borda (pow 1,5→2,2, centro cristalino), refração 0,45→0,48 e dispersão 0,10→0,13 de borda fortes; padrões novos desfoque 16/refração 68/brilho 32/dispersão 48 (valores salvos no aparelho não mudam, mas as forças novas valem pra eles). Prévia=exportação na mesma fórmula. Build assembleDebug OK (1m15s), APK 15.629.386 bytes, SHA-256 5b8be973…f840, aapt com.flavio.exifframe.native 0.59.0/61 compile/target 37 min 26, mesma chave debug fixada — instala por cima da v0.58. CA idêntica (2F:06:55:37…). Sem teste físico na VM — confirmar no vivo: arrastar refração/desfoque com resposta imediata e vidro limpo sem brilho artificial.

## Vidro sem engasgo nos sliders (v0.58.0-nativo, versionCode 60)

Feedback Flavio 2026-12-15: cápsula visível, mas arrastar refração/desfoque engasgava (CPU/RAM). Causa: a prévia da v0.57 recalculava SÍNCRONA na main thread a cada tick do slider (`remember(bitmap, options)`): escalar a fonte pra 1080px de novo, alocar região, box blur da região (~320 mil px, 1 thread) e SDF+3 amostras bilineares+4 `pow` por pixel da cápsula (~124 mil px) com spawn/join de 4 Threads — tudo bloqueando a UI. Correção (só prévia; exportação com fórmula/constantes/qualidade intocadas): pipeline latest-wins igual ao da prévia de pixels do editor (canal conflated + geração, abort cooperativo), fora da main thread; arrastando, passe interativo com fonte ≤540px (região ≤~530px, ~1/4 dos pixels) limitado também pela largura exibida; ~120 ms depois de parar, refinamento único ≤1080px (qualidade de antes). Caches por nível: fonte escalada reutilizável, fonte borrada inteira (só reborra ao mexer desfoque/foto), mapa de amostragem refração/dispersão/especular (brilho e desfoque reusam; geometria/refração/dispersão refazem reusando o borrão), saída em buffer duplo, buffers do `PixelBufferPool`, faixas no pool `PixelWork` (sem Thread por passada), box blur paralelo por linhas/colunas (saída idêntica). Sliders/hápticos/categoria Vidro/editor aprovado intactos, sem blur de UI, sem IA. Build assembleDebug OK (2m19s), APK 15.614.574 bytes, SHA-256 e4fb4f5b…f73, aapt com.flavio.exifframe.native 0.58.0/60 compile/target 37 min 26, mesma chave debug fixada da v0.57 (cert 4404b881…) — instala por cima. CA idêntica (2F:06:55:37…). Sem teste físico na VM — confirmar no vivo: arrastar os 9 sliders da cápsula sem engasgo e refinamento ao soltar.

## Correção Vidro: crash na Home + efeito visível (v0.57.0-nativo, versionCode 59)

Feedback Flavio 2026-12-15: app fechava ao deslizar as abas da Home e a Cápsula de Vidro não mostrava efeito (só largura/altura/canto/posição respondiam). Causas: (1) amostras da Home são bitmaps HARDWARE e `regionLuminance` chamava `getPixel` neles — IllegalStateException ao compor o card da aba Vidro; agora HARDWARE/reciclado devolve luminância neutra e leitura é runCatching. (2) Prévia AGSL não aparecia no vivo (forças fracas: blur ~5px/refração ~8px só na borda); prévia trocada pra MESMA fórmula CPU da exportação, só na região da cápsula (fonte ≤1080px, cópia software quando HARDWARE, falha = véu+borda sem crash), forças ~2× mais fortes (blur 0,35/refração 0,45/dispersão 0,10 da altura), banda de refração mais larga e padrões 45/60/65/40. Exportação usa as mesmas forças novas (paridade prévia=export). Build assembleDebug OK (1m30s), APK 15.598.190 bytes, SHA-256 bdc15f06…2381, aapt 0.57.0/59 compile/target 37 min 26. Sem teste físico na VM — confirmar no vivo: deslizar até Vidro sem fechar e sliders de vidro com efeito visível.

## Categoria Vidro + Cápsula de Vidro (v0.56.0-nativo, versionCode 58)

Pedido do Flavio (2026-12-15): categoria própria pras marcas d'água de vidro. Nova aba **Vidro** na Home (depois de Minimalista; 10 abas) e no editor (categoria da moldura), com espaço pra variantes futuras. Primeira moldura: **Cápsula de Vidro** (VIP, id `glasscapsule`, implementação original — matemática pública SDF/refração escrita aqui, sem código/asset/desenho de concorrente): pílula de vidro sobre a foto cheia, aparelho + logo à esquerda, parâmetros EXIF à direita, véu adaptativo pela luminância atrás da cápsula (legibilidade em foto clara/escura). Prévia API 33+: AGSL RuntimeShader sobre a região (desfoque 9 amostras, refração pela normal do SDF, dispersão R/G/B, especular de borda); abaixo de 33: vidro falso (véu + brilho + borda). Exportação: mesma fórmula em CPU só no bounding box da cápsula, multithread (4 faixas), fonte pré-borrada (box blur separável), matriz de cor aplicada na fonte. Controles na aba Moldura com tique háptico (LenzSlider) e persistidos (`GlassCapsuleOptions`): Desfoque/Refração/Brilho/Dispersão 0–100 + Largura 40–98% / Altura 7–22% / Canto 0–100% / Horizontal / Vertical. i18n PT/EN/ES/FR (categoria, nome e rótulos). Amostra da Home reusa a foto da Capsule. Build assembleDebug OK (3m41s), APK 15.614.574 bytes, SHA-256 203e9579…a4b2, aapt 0.56.0/58 compile/target 37 min 26, CA idêntica (2F:06:55:37…). Sem teste físico na VM — julgar no vivo: refração/dispersão na prévia AGSL, paridade do export, legibilidade e força dos controles. Central do nativo atualizada (v0.56.0 na linha do tempo).


## Toque imediato + tique háptico + auditoria (v0.55.0-nativo, versionCode 57)

Feedback Flavio 2026-12-15: tocar nas funções do editor atrasava pra aplicar + pedido de vibração sutil ao deslizar ajustes. Causa raiz do atraso: as ferramentas de Ajustes usavam `combinedClickable` com toque duplo — o Compose segura o clique simples por ~300 ms esperando um possível segundo toque. Agora o primeiro toque aplica na hora e um segundo toque em até 350 ms faz o papel do toque duplo (zera), mesmo resultado final; a régua de Ajustes também aplica ao pressionar (antes só ao soltar). Tique háptico novo (`ui/theme/Haptics.kt`): `CLOCK_TICK` ao cruzar cada marca da régua (41 marcas) e de qualquer slider (`LenzSlider`), tique firme `CONFIRM` ao cruzar o zero nas faixas simétricas, teto de ~35 tiques/s, respeitando o feedback tátil do sistema (sem ajuste no app, sem permissão VIBRATE). Auditoria (equivalentes da auditoria do web): Billing — lista parcial do listener de compra sem o produto confirmado não tranca mais quem comprou nem apaga o cache (só reconciliação completa OK desliga; pendente nunca desbloqueia, erro nunca tranca — já era assim); comparar/segurar-Realçar libera no cancelamento do gesto e na troca de foto (preso, a prévia mostrava o original enquanto a exportação saía editada); trocar de foto valida a nova antes (foto que não abre não derruba a atual nem a edição — aviso e rollback; `CancellationException` da carga não vira erro da foto seguinte). Conferidos sem defeito: EXIF/GPS (cópia da URI de origem; Parâmetros preenchem da foto atual e só perfil persiste), snapshot de exportação, fila latest-wins da prévia, Redefinir (ajustes incl. gradiente/desfoque, filtro/Tom-Cor, Cor Pro, recorte), escopo do Redefinir Cor Pro. **Assinatura debug trocou**: a chave automática em `~/.android` sumiu num restart da VM e o build gerou outra (cert 4404b881…; a anterior era 7f6bab2c…) — esta versão NÃO instala por cima da v0.54 (desinstalar o nativo de testes antes; dados locais dele se perdem, app da Play intacto). Chave debug nova fixada no projeto (`debug.keystore` na raiz + signingConfig) pra nunca mais trocar. Build assembleDebug OK (11m34s; CA do proxy girou 2x no caminho, substituída no JDK 21 — vigente 2F:06:55:37…), APK 15.581.806 bytes, SHA-256 05043c1f…ac0, aapt 0.55.0/57 compile/target 37 min 26, sem resíduo Haze/IA/NavigationBar. Sem teste físico na VM — confirmar no vivo: toque nas ferramentas sem atraso, força do tique/detente do zero, 120 Hz.

## Reversão da refatoração 4 abas (v0.54.0-nativo, versionCode 56)

Flavio descartou a v0.53.0 (editor em 4 abas fixas Cortar/Ajustes/Looks/Moldura: "muito ruim, desconsidere"). Fonte restaurado integralmente do backup v0.52.0 (`~/workspace/backups-lenzframe/nativo/2026-12-14/`), só versionCode/versionName subiram (56 / 0.54.0-nativo) pra instalar por cima da v0.53. Editor volta ao aprovado: barra inferior rolável Recortar/Moldura/Ajustes/Filtros/Cor Pro/Assinatura/Logo/Parâmetros/Molduras, curvas sobre a foto, folha Salvar+Compartilhar, 120 Hz, sem blur, sem IA. Build assembleDebug OK (3m19s), APK 15.565.422 bytes (mesmo tamanho da v0.52), aapt 0.54.0/56 compile/target 37 min 26. CA do proxy idêntica (10:33:22:71…). Sem teste físico na VM.

## IA removida (v0.52.0-nativo, versionCode 54)

Decisao do Flavio 2026-12-14: Realcar IA demorava, nao manter. Removidos modelo Real-ESRGAN, AARs TFLite, entrada em Diagnostico, credito BSD-3 e abiFilters arm64. APK volta ao tamanho normal. Build assembleDebug OK. Sem teste fisico na VM.

## Teste isolado IA — Realçar IA (v0.51.0-nativo, versionCode 53)

Aprovado pelo Flavio 2026-12-14. Real-ESRGAN general-x4v3 LiteRT (BSD-3, litert-community, 3,5 MB em assets/ai/) via TFLite classico 2.14.0 local em app/libs/ (AARs baixados direto: Gradle/proxy nao resolveu org.tensorflow; Kotlin 2.1.20 intacto, motor em Java por conflito de classpath do Options). Entrada dev-only: Configuracoes > Diagnostico > "Realçar IA (teste)" escolhe foto, processa copia ate 1600px em blocos 128/passo 112, saida x4 reduzida de volta e misturada 70%, mostra resultado + relatorio (acelerador GPU/CPU, ms/bloco, total, heap). abiFilters arm64-v8a (APK 26 MB). Criterio: 1600px ate ~5s no vivo, sem fechar, melhor que Realcar em foto com ruido; se nao passar, descarta. Credito BSD-3 em Creditos. Build assembleDebug OK. Sem teste fisico na VM.

Projeto **separado** do app atual (HTML/Capacitor): reescrita em **Kotlin + Jetpack Compose**, construída aos poucos, em paralelo, seguindo o plano em `~/workspace/goals/exif-frame-watermark-app-and-android-apk/files/plano-lenzframe-nativo/plano-lenzframe-nativo.md`.

O app atual continua na Play, vendendo o Pro. O nativo só troca com ele quando estiver igual ou melhor (Fase 6) — aí volta ao pacote `com.flavio.exifframe` com a mesma chave de assinatura, como atualização normal.

## Estado atual — presets expandidos + GPU nas miniaturas (v0.50.0-nativo, versionCode 52)

Avaliação das sugestões coladas pelo Flavio: (1) Licenças conferidas na fonte — RawTherapee Film Simulation é CC BY-SA 4.0 (Pat David/Pavlov Dmitry/Michael Ezra), NÃO domínio público; YahiaAngelo/Film-Luts declara MIT mas o mantenedor não reivindica a propriedade dos LUTs (redistribui a coleção CC BY-SA/G'MIC), então o MIT não cobre os arquivos — nenhum LUT externo novo embutido. Em vez disso, catálogo expandido com 6 presets paramétricos ORIGINAIS (Dourado, Verde Filme, Azul Noturno, Rosé Suave, P&B Contraste, Desbotado Frio; nomes genéricos, i18n PT/EN/ES/FR), total 10 paramétricos + 6 looks HaldCLUT CC BY-SA já creditados. (2) Intensidade 0–100% ao vivo já existia (slider na aba Presets, mistura no motor) — mantida. (3) GPU AGSL (API 33+): miniaturas dos looks aplicam o HaldCLUT via RuntimeShader trilinear na GPU; abaixo de 33, CPU como antes. Prévia principal/exportação seguem no motor CPU exato de passada única (matriz+look+curvas+HSL+split num passe só, LUT 1D de curvas já existia) — prévia = exportação intacto, sem GPUImage. (4) IA upscale/realce: recusado (decisão estacionada). Build assembleDebug OK (1m55s), APK 15.565.422 bytes, SHA-256 e7bdecb8…e00e, aapt 0.50.0/52 compile/target 37 min 26. CA idêntica (66:A0:A0:83…). Sem teste físico na VM — confirmar miniaturas dos looks no vivo (shader AGSL).

## Antes — antes/depois na borda (v0.49.0-nativo, versionCode 51)

Print do Flavio (seta): comparar ainda com espaço sobrando à direita. Correção: padding direito da fileira 6→2dp e caixa do comparar 44→36dp de largura (círculo de 36dp encostado na borda, toque 36×44dp). Build assembleDebug OK (1m48s), APK 15.565.422 bytes, SHA-256 08176fc3…9f03, aapt 0.49.0/51 compile/target 37 min 26. CA idêntica (66:A0:A0:83…). Sem teste físico na VM.

## Antes — folha Salvar sem overflow (v0.48.0-nativo, versionCode 50)

Feedback Flavio (prints): "Compartilhar foto" saía da pílula e "JPG — qualidade máxima" cortava na folha Salvar; antes/depois com espaço sobrando à direita. Correções: rótulo curto "Compartilhar" (4 idiomas), seletor de formato em largura total sem truncar, botões iguais com texto em linha única; comparar encostado na extrema direita (toque 44dp). Build assembleDebug OK (1m53s), APK 15.565.422 bytes, SHA-256 abf316e4…ac84, aapt 0.48.0/50 compile/target 37 min 26. CA idêntica (66:A0:A0:83…). Sem teste físico na VM.

## Antes — Recortar primeiro + dithering (v0.47.0-nativo, versionCode 49)

Feedback Flavio: compartilhar saiu do painel do editor (fica só na folha Salvar); antes/depois encostado na borda direita; Recortar é a primeira aba da barra inferior (primeira coisa que se usa; ordem só de exibição, enum/rótulos intactos). Dithering ordenado Bayer 4×4 recriado em código próprio (aprovado por ele; nenhum arquivo .frag externo usado/copiado): tile ~2/255 sobre véus de vidro/véu de status + ±0,5 LSB no AGSL — anti-banding, custo ~zero, sem blur. Build assembleDebug OK (54s), APK 15.630.412 bytes, SHA-256 f66e6112…dc92f, aapt 0.47.0/49 compile/target 37 min 26. CA idêntica (66:A0:A0:83…). Sem teste físico na VM.

## Antes — menu moderno + folha Salvar (v0.46.0-nativo, versionCode 48)

Última correção do dia (Flavio): overflow ⋯ virou painel de vidro arredondado com ícone+rótulo (Foto/Ajuda), sem menu Material antigo; Salvar abre folha como a aba Salvar do web — prévia da foto emoldurada, seletor de formato (JPG qualidade máxima/PNG, saiu do topo), botões Salvar e Compartilhar juntos (ícone compartilhar da folha também abre ela); nome da moldura inteiro no topo (fonte encolhe em nomes longos, sem reticências). Exportação/travas Pro/EXIF/estatísticas/avaliação inalterados (mesmo runExport). Build assembleDebug OK (1m46s), APK 15.565.422 bytes, SHA-256 5bb401e5…22a4, aapt 0.46.0/48 compile/target 37 min 26. CA idêntica (66:A0:A0:83…). Sem teste físico na VM.

## Antes — correções do editor novo (v0.45.0-nativo, versionCode 47)

Feedback Flavio: faixas de ajuste conferidas contra o web e mantidas (não é bug — Brilho/Contraste −60..80, Saturação −100..120, Temperatura/Verde-Magenta/Gradiente/Exposição/Sombras/Realces −100..100, Vinheta 0..80, Realçar/Granulado/Nitidez 0..100, Desfoque 0..4,0); miniatura de filtro com raio 18 acompanhando a pílula (imagem e faixa Tom/Cor clipadas); engrenagem removida do filtro ativo; Tom/Cor sobe sobre o painel animado (categorias+esteira saem, sem rolar pra baixo); desfazer/refazer vetoriais refinados em círculo sutil, Redefinir da folha só ícone (sem "Redefi…"); topo enxuto — trocar foto/ajuda no overflow ⋯, nome da moldura/categoria inteiros; esteira de Molduras maior/simétrica (card 104, thumb 104×92, padding da pílula simétrico) sem vão. Build assembleDebug OK (2m), APK 15.549.038 bytes, SHA-256 12357790…a58e80, aapt 0.45.0/47 compile/target 37 min 26. CA idêntica (66:A0:A0:83…). Sem teste físico na VM.

## Antes — editor novo aprovado (v0.44.0-nativo, versionCode 46)

Redesign do editor conforme prévias aprovadas (referência galeria vivo/Xiaomi, identidade preta/laranja): foto grande edge-to-edge, topo mínimo X/trocar foto/ajuda/formato compacto (JPG ▾)/Salvar laranja, painel sempre visível com desfazer/refazer/redefinir/comparar (segurar = original)/compartilhar, barra inferior rolável ícone+rótulo (Moldura/Ajustes/Filtros/Cor Pro VIP/Assinatura/Logo/Parâmetros/Molduras/Recortar), Ajustes com régua de ticks + cards de ferramenta refinados, Cor Pro com cards Presets/Curvas/HSL/Split e **curvas sobre a foto** (gráfico translúcido + histograma + canais RGB/R/G/B, arrastar vendo ao vivo; sem Pro toque abre paywall), Filtros com nome no centro da foto sumindo, filtro ativo com faixa Tom/Cor (morph) e toque de novo abrindo o pad 2D Tom/Cor. Selo VIP e estrela de favorito menores/discretos (Home + editor; toque de 48dp mantido). Preservados: funções/travas/exportação/EXIF/120 Hz/sem blur/lote/estatísticas/avaliação. Build assembleDebug OK, APK 15.532.654 bytes, SHA-256 9bb12d7e…5808, aapt 0.44.0/46 compile/target 37 min 26. CA idêntica (66:A0:A0:83…). Sem teste físico na VM.

## Antes — 120 Hz + estatísticas + avaliação + lote Pro (v0.43.0-nativo, versionCode 45)

Decisões do Flavio (2026-12-14): (1) 120 Hz — o app caía pra 60 Hz ao entrar porque nada pedia taxa alta e o OriginOS segura app sem pedido em 60; agora `DisplayRefresh.requestHighest` pede a maior taxa na mesma resolução (`preferredRefreshRate` + `preferredDisplayModeId`, seamless — sistema ainda baixa com tela parada/bateria) no onCreate/onResume, boost ao tocar ligado (API 35+), e o Diagnóstico mostra "Tela: atual · máx. · pedido". (2) Estatísticas de edição nas Configurações (card "Sua edição": total exportado, esta semana, barras das últimas 8 semanas; contador só local). (3) Avaliação na Play após exportar (review-ktx 2.0.2; só instalação da Play, ≥3 exportações, máx. 1 tentativa/90 dias). (4) Edição em lote Pro na Home (pílula VIP; sem Pro abre paywall; várias fotos + moldura escolhida + ajustes atuais persistidos, sem recorte, EXIF de cada foto, progresso). Preço: decisão anotada de até R$ 15 no lançamento — produto/preço NÃO alterados agora. Build assembleDebug OK (3m43s), APK 15.532.654 bytes, SHA-256 1eea25b7…ac57, aapt 0.43.0/45 compile/target 37 min 26. CA do proxy girou (66:A0:A0:83…) e já estava substituída no JDK 21. Sem teste físico na VM. Detalhes no PARIDADE.md.

## Antes — vidro sem blur (v0.42.0-nativo, versionCode 44)

Decisão do Flavio (2026-12-14): blur removido de TODAS as superfícies de vidro (pílula, Configurações, barra/folha/botões/toast/dica do editor, véu de status só gradiente) — o blur sumia/voltava repentino na degradação do swipe e rebaixava o visual; sem blur o app tem fôlego pra vários aparelhos. Design mantido: mesmas cores/véus (pílula .72, barra .69, toast/dica .82, folha .94; botões do topo no piso .62), bordas intocadas, rim AGSL barato mantido, desvanecer de página mantido. Dependência Haze removida; Glass.kt virou `glassSurface` (véu translúcido simples). Contraste sobre branco ≥5,1:1 em todas. Build assembleDebug OK (12m25s), APK 15.466.378 bytes (−121.510 vs v0.41), SHA-256 0c32a76a…f6fdd, aapt 0.42.0/44 compile/target 37 min 26. CA idêntica (03:F4:8B:28…). Sem teste físico na VM. Detalhes no PARIDADE.md.

## Antes — FPS do swipe, revisão do Claude (v0.41.0-nativo, versionCode 43)

Revisão do Claude aplicada (`revisao-claude-fps.md`): Haze inputScale 0,66 em todo vidro; blur degradado durante o swipe do pager (blurEnabled off + véu +0,16 animado); véu de status com máscara em vez de progressivo; fonte Haze só no pager na Home; clip externo do card removido; warmup do shader AGSL na abertura; desvanecer sutil da página (alpha/escala, ModulateAlpha). API conferida no AAR 1.6.10 (inputScale/blurEnabled/mask/fallbackTint existem). Release/Baseline Profile só anotado (exige chave). Detalhes no PARIDADE.md.

## Antes — Favoritos vazio, swipe, título do editor (v0.40.0-nativo, versionCode 42)

Favoritos vazio sem texto/rodapé (só card Adicionar, como o web). Swipe lateral sem engasgo: prefetch só na página assentada, fileira de abas isolada da recomposição da Home, amostras HARDWARE ≤560px, LRU 24. Título do editor nítido: véu de status inset+10 exato do body::before (era +30 e desfocava título/wordmark), cabeçalho .lf-top, prévia com viés 0,12 e barra de ações no espaço do web (10+68+28). CA girada (03:F4:8B:28…) substituída no JDK 21. Detalhes no PARIDADE.md.

## Antes — latência da prévia + fonte EXIF (v0.39.0-nativo, versionCode 41)

Prévia de pixels sem debounce (era delay(40): arrastando, nada atualizava até pausar) e sem fila de mutex: canal conflated latest-wins, passe interativo imediato ≤720px + refinamento exato ~90ms após parar, passes obsoletos abortam por geração, pool fixo de threads, LUTs HSL/split em cache, grão com lattice pré-computada (exportação exata intacta), thumbs Cor Pro com espera de 250ms. Fonte EXIF (Padrão/Mono/Serifada/Sistema + itálico/sublinhado) agora aplica nas 31 molduras na prévia e na exportação (AutoFitText anulava a herança com TextStyle.Default; overrides serifada na exportação removidos). CA do proxy tinha girado (C9:02:43:CE…) e foi substituída no JDK 21. Detalhes no PARIDADE.md.

## Antes — esteira/estrela/granulado/Android 17 (v0.38.0-nativo, versionCode 40)

Esteira de Molduras nos valores do web (card 92, thumb 92×76, cartão inteiro contain sem cortar faixa, bitmap 384px); estrela de favorito vetorial do SVG web centrada no círculo; granulado idêntico ao web (seed por foto, Double, round-half-even) + grão decorativo nas thumbs Cor Pro; compile/target SDK 37 (Android 17, minSdk 26) — AGP 8.13 fora do suporte oficial p/ API 37 (oficial: AGP 9.1.1+/Gradle 9.3.1+/Kotlin 2.2.10+), aviso suprimido; plataforma instalada como android-37 com package id android-37.0 (symlink android-37.0 criado no SDK). CA do proxy tinha girado (97:9E:4C:0A…) e foi substituída no JDK 21. Build assembleDebug OK. Detalhes no PARIDADE.md.

## Antes — auditoria profunda final (v0.37.0-nativo, versionCode 39)

Auditoria tela/fluxo × www + caça a crashes/estado: corrigidos race da prévia, snapshot real de exportação, cap de importação, restauração de sessão, EXIF fixo Priorizar, "Remover Cor Pro e exportar", backup sem Pro/dev, acessibilidade núcleo, thumbs Cor Pro, contraste/i18n/GPS/paywall/AGSL fallback e demais P3. Detalhes no PARIDADE.md.

## Antes — folha de cor v86 + row3 + movimento (v0.36.0-nativo, versionCode 38)

Folha de cor v86 completa (mini-prévia ao vivo 104×70, sugestões, aplicação ao vivo com cancelar restaurando), Assinatura .row3 com gatilhos .v85-field-trig + dropdown v85 (formato de exportação idem), sem ripple e movimento reduzido do sistema respeitado. Detalhes no PARIDADE.md.

## Antes — densidade das abas + acordeão + folha de cor (v0.35.0-nativo, versionCode 37)

Fila de paridade (itens 5–9, 11, 13, 14, resto do 15) nos valores finais do web: densidade Assinatura/Parâmetros/Ajustes/Filtros/Cor Pro, acordeão animado das Configurações, folha de cor .v85, Recortar com ícones de proporção e toast 92vw. Detalhes no PARIDADE.md.

## Antes — performance estrutural (v0.34.0-nativo, versionCode 36)

- **Prévia em teto de exibição** (largura da tela em px) + buffer
  duplo reutilizável; **PixelBufferPool** pros motores por pixel
  (Cor Pro/Ajustes/Realçar) com tetos de retenção; exportação em
  resolução cheia inalterada.
- **Animação fora da composição** (folha, abas, pílula, toggle:
  estado lido em layout/draw) e **cache de paths SVG** (parse uma
  vez por logo/forma, LRU 64).
- Build `assembleDebug` OK; CA idêntica (72:2C:8C:EA…); APK
  ~15,5 MB em `your_files/lenzframe-nativo/`. Sem teste físico
  na VM. Detalhes PARIDADE.md (v0.34.0).

## Antes — larguras web + auditoria profunda (v0.33.0-nativo, versionCode 35)

- **Tela larga igual ao atual**: layout/editor máx. 600 (640 em
  janela ≥700) centrados, folha do editor máx. 680, paywall 430,
  folha de cor 560, exit/unsaved 400 — valores do CSS final.
- **Auditoria lado a lado** (Home/Configurações/paywall/editor):
  exit virou card do atual (sem AlertDialog Material),
  Configurações nos tokens finais (raio 20/surface/borda 8%,
  fundo #000), paywall sem handle Material + ✕, cabeçalho da
  folha na geometria final (abas em 66), aba inativa muted.
- **Performance**: fontes fora da main na abertura, amostras da
  Home decodificadas em paralelo, snapshot/hash do editor com
  remember no caminho do slider.
- Build `assembleDebug` OK; CA idêntica (72:2C:8C:EA…); APK
  ~15,5 MB em `your_files/lenzframe-nativo/`. Sem teste físico
  na VM. Fila: confirmação no aparelho, compra real no pacote
  oficial, ponte de dados, aparelho fraco. Detalhes PARIDADE.md.

## Antes — abas do editor alinhadas + auditoria P2/P3 (v0.32.0-nativo, versionCode 34)

- **Abas da folha** com os valores exatos do CSS final do atual
  (`.lf-tabs`/`.vip-badge`): altura 38 exata (o padding vertical +
  line-height do Material desalinhava o thumb e cortava o selo
  VIP na borda), padding/gap/fonte/selo fiéis, rolagem que traz a
  aba inteira (selo incluído) pra dentro com respiro de 14 e
  segunda tentativa, fonte sem escala do sistema. Detalhes e
  tabela em `PARIDADE.md` (v0.32.0).
- **Auditoria P2/P3 fechada**: insets completos (nav/IME/cutout/
  laterais), import recarregando estado velho (ImportRevision) e
  fora da main thread, voltar Configurações→Home (+ confirmação
  de saída na Home), corrida do desfazer, Cor Pro sem ressuscitar
  após Redefinir, bitmaps de recorte/avatar fora da main, cache
  de amostras LRU de verdade, sem scroll aninhado em
  Parâmetros/Assinatura, toolbar FR/ES sem empurrar botões,
  paywall rolável, Billing sem empilhar conexão e Restaurar
  aguardando conectar.
- Build `assembleDebug` OK; CA do proxy idêntica (72:2C:8C:EA…);
  APK ~16,0 MB em `your_files/lenzframe-nativo/`. Sem teste em
  aparelho físico na VM — confirmação é no vivo do Flavio.
- **Fila próxima rodada**: confirmação no aparelho (abas/insets/
  voltar/undo), folha máx. 680 centrada em tela larga, compra
  real só no pacote oficial, ponte de dados, aparelho fraco.

## Antes — paridade lado a lado + desempenho (v0.31.0-nativo, versionCode 33)

- **Valores exatos do CSS do atual**: pílula/barra com véu piso
  .55, véu da barra de status sem linha dura (inset+30,
  gradiente .6→0, tint transparente), folha com rolagem que
  reseta por aba (título não corta sob a cápsula).
- **Swipe de categorias sem engasgo**: pager pré-compõe a página
  vizinha e pré-decodifica as amostras dela em IO.
- **Autoauditoria**: flush do debounce ao sair, snapshot de
  opções na exportação, dev-unlock travado no pacote .native,
  splash consome toque, pílula soma inset de navegação, folha
  com imePadding. Restantes P2/P3 fechados na v0.32.

## Antes — vidro líquido de verdade, shader na GPU (v0.30.0-nativo, versionCode 32)

- **Problema** (feedback Flavio 2026-12-14): as pílulas pareciam ter
  um "PNG branco" por cima — o `glassReflection` da v0.29 desenhava
  um gradiente branco sobre a metade superior da superfície,
  DEPOIS do conteúdo, lavando texto e fundo. Pedido: sistema
  funcional e bonito usando CPU+GPU.
- **Material novo em camadas** (`Glass.kt` reescrito): desfoque
  real do fundo (Haze, mantido) → véu escuro mais fechado
  (piso 0,62; pílula .72, barra do editor .69 — contraste do
  texto branco sobre faixa branca ≥ 4,5:1) → **superfície via
  shader AGSL** (`RuntimeShader`, API 33+): distância até a borda
  arredondada (SDF) + normal da borda por pixel; fio especular no
  topo (luz fixa de cima/esquerda), rim fresnel, contra-luz
  inferior fraca, sombra interna logo dentro da borda (espessura/
  refração aparente) e franja cromática sutil nas laterais. O
  centro fica limpo e o shader desenha ANTES do conteúdo — nada
  lava o texto. Segmento ativo da pílula: vidro mais claro com
  rim (brilho central ≤ .05) no lugar do gradiente branco .34.
- **Aplicado em**: pílula inferior (+ segmento ativo), barra de
  ações do editor, borda superior da folha (`topOnly`), toast,
  dica sobre a foto e botões redondos do topo.
- **Fallback API < 33**: fio de luz superior + borda em gradiente,
  só na borda (sem AGSL). Abaixo da API 31 a Haze já caía pra véu.
- **Desempenho**: shader só na área da superfície, criado uma vez
  por superfície (`remember`), uniforms são floats — sem alocação
  por quadro. Saturação do CSS segue sem equivalente (Haze 1.6
  não expõe colorFilter; shader de superfície não amostra fundo).
- Build `assembleDebug` OK; CA do proxy conferida e idêntica
  (72:2C:8C:EA…). Sem teste em aparelho físico na VM — confirmação
  é no vivo do Flavio (API 33+ usa o shader).

## Antes — abas sincronizadas + grade única + Configurações unificadas (v0.29.0-nativo, versionCode 31)

- **Prévia ao vivo na aba Moldura** (bug Flavio: Modelo/Gradiente/
  Tamanho da Live Moment só atualizavam ao sair da aba): causa era
  `FrameOptionsStore.current` como var comum lida na fase de
  desenho — sem invalidação. Agora é estado snapshot e o
  `FramedPreview` lê `LocalFrameOptions`: todo controle redesenha
  a prévia na hora, em todas as abas.
- **Vidro com contraste/reflexo do HTML** (feedback: pílula nativa
  lisa/apagada): novo `glassReflection`/`glassBorder` em
  `Glass.kt` — sombra externa do CSS, luz interna na borda
  superior (`inset 0 1px 0`), fio inferior fraco e borda em
  gradiente — na pílula (destaque ativo com gradiente + reflexo
  .4), barra do editor, folha, dica e toast (véu .82 do CSS).
- **Configurações unificadas** (pedido: funções extras são boas,
  sem poluir): 11 seções → 5 grupos com subtítulos internos —
  Moldura (marca d'água + logo padrão + EXIF fixo VIP), Idioma,
  Exportação e dados (exportação + importar), Sobre (dicas +
  privacidade + créditos + sobre mim), Diagnóstico. Nada removido.
- **Otimização**: fontes sob demanda (só Manrope na abertura;
  Oxanium/Plex/Marker no primeiro uso), persistência de opções/
  marca d'água com debounce de 400ms (slider não grava disco a
  cada passo), lista de seções das Configurações em `remember`,
  escritas de estado de medida da Home só quando mudam.

- **Fileira de abas acompanha o pager** (bug do Flavio
  2026-12-14: arrastar pra Editorial não movia a fileira): posição
  contínua do pager (página + fração) interpola os centros medidos
  das abas e a fileira rola junto nos dois sentidos (arrasto e
  toque na aba); aba ativa sempre visível.
- **Grade única padrão**: categorias deixam a coluna única de cards
  grandes e usam a MESMA grade de 2 colunas de Favoritos (mesmos
  cards, espaçamento, estrela, selo VIP, nome e contador
  "N molduras") — pedido do Flavio.
- **Rodapé "Mais modelos em breve ❤️"**: só texto centrado, sem
  caixa/borda/fundo, no fim de todas as grades.
- Build `assembleDebug` OK. Sem teste em aparelho físico na VM —
  confirmação é no vivo do Flavio.

## Antes — desfoque do vidro via Haze (v0.28.0-nativo, versionCode 30)

- **Backdrop blur trocado pra biblioteca Haze 1.6.10** (Chris
  Banes), seguindo a revisão com o Claude
  (`revisao-claude-blur.md`): no aparelho o código próprio
  (GraphicsLayer + RenderEffect) desenhava só o véu — cópia
  desfocada vazia/desalinhada/recortada. A Haze resolve
  alinhamento (coordenadas da raiz), recorte, invalidação ao
  rolar e fallback. Linha 2.x pede Kotlin 2.4/Compose 1.12;
  1.7.2 puxa activity/lifecycle novos demais (403 no proxy);
  1.6.10 resolve e compila com Kotlin 2.1/Compose do projeto.
  API conferida no AAR: `hazeSource(state)` +
  `hazeEffect(state) { blurRadius; tints; backgroundColor;
  progressive }`. Saturação do CSS fica guardada (Haze 1.6 não
  expõe colorFilter). Véu com piso 0,45. Mesmo mecanismo em
  pílula, folha, barra, toast/dica, botões do topo e véu da
  barra de status (progressivo). API pública do `Glass.kt`
  inalterada — nenhum chamador mudou.
- Build `assembleDebug` OK; CA do proxy tinha girado
  (6F:7B:52:A6…) e foi substituída no JDK 21. Sem teste em
  aparelho físico na VM — confirmação é no vivo do Flavio.

## Antes — Configurações idênticas + desfoque visível (v0.27.0-nativo, versionCode 29)

- **Desfoque da pílula visível**: a causa de "sem blur" era o véu
  com piso de alpha 0,82 (v0.25) — só 18% do fundo desfocado
  aparecia. Piso agora 0,60 (CSS da pílula é .55), raio ×1,6;
  texto branco mantém contraste sobre faixa branca.
- **Véu da barra de status** (`StatusBarVeil`, body::before do
  atual): conteúdo rola por baixo do relógio/bateria com
  desfoque 14 + gradiente preto, na Home, Configurações e
  editor; cabeçalhos com respiro inset+10 por dentro da rolagem.
- **Configurações idênticas**: toggle laranja + "Assinatura
  ativa/desativada" no card de perfil, card Pro com cadeado em
  quadrado arredondado, selo VIP no canto superior direito,
  brilho radial laranja, título 19 e resumo 13,5 #c9c9c9;
  fundos #101010/borda #232323; linha "Idioma" (sem /Language).
- **Folha do editor mais densa** (feedback Filtros): grabber
  16, espaçadores 2/8, categorias sem respiro extra, slider de
  Ajustes com 30dp de altura — título/categorias/esteira e
  rótulos cabem sem rolar na altura padrão da folha.
- Build `assembleDebug` OK; CA do proxy tinha girado
  (BC:5A:4E:38…) e foi substituída no JDK 21. Sem teste em
  aparelho físico na VM.

## Antes — hotfix bug visual (v0.26.1-nativo, versionCode 28)

- **Bug visual corrigido**: o `panelIn` da v0.26 envolvia o
  conteúdo das abas num `Box`, mas cada aba emite vários filhos
  irmãos esperando empilhamento vertical — tudo se sobrepunha
  (título/valor/slider/esteira de Ajustes empilhados). Troca
  `Box` → `Column` no editor e nas sub-abas da Cor Pro; animação
  `lfPanelIn` mantida.
- Build `assembleDebug` OK; CA do proxy tinha girado
  (82:A8:54:B9…) e foi substituída no JDK 21. Sem teste em
  aparelho físico na VM.

## Antes — rodada autônoma (v0.26.0-nativo, versionCode 27)

- **Seletor de cor livre na marca d'água** (HSV + hex, mesma folha
  do split toning), **`lfPanelIn`** na troca de aba/sub-aba,
  **Diagnóstico em caixinhas mono + limpar registros**.
- **Prévia = exportação em altura de texto**: prévias de moldura
  com fontScale fixo (`FixedFontScale`) — o tamanho de fonte do
  sistema não infla mais texto/faixa só na prévia.
- Build `assembleDebug` OK; CA idêntica (25:57:4B:65…), sem
  rotação; APK ~15,3 MB, versionCode 27. Sem teste em aparelho
  físico na VM.

## Antes — rodada autônoma (v0.25.0-nativo, versionCode 26)

- **Paridade fechada**: rodapé "Mais modelos em breve ♥️" na Home
  (4 idiomas); engrenagem desenhada (8 dentes, como o SVG do atual)
  na miniatura selecionada de Filtros (abre Tom/Cor) e de Molduras
  (atalho pra aba Moldura — no atual a engrenagem só existe em
  Filtros); ícones de Parâmetros (diafragma/relógio/olho/selo ISO).
- **Logo oculto sem vão**: "Mostrar logo" desligado/nenhum fecha o
  espaço do selo e reflui o layout em prévia E exportação (Horizon,
  Capsule, Centerpiece, Signature, Axis, clássicas/minimais,
  editoriais/cinema, painéis/parâmetros/ficha). Corrigido também um
  `require` que derrubaria Só Parâmetros · Rodapé sem logo.
- **Faixas iguais ao atual**: Contraste -60..80, Saturação
  -100..120 (verificado nos inputs/`peDispVal` do index.html);
  valores salvos presos às faixas na leitura.
- **Edição persistida entre sessões** (`EditStatePreferences`,
  padrão da Cor Pro): ajustes, filtro + Tom/Cor por filtro e
  recorte (proporção, posição, rotação, espelhos) restaurados ao
  abrir o editor e mantidos ao trocar de foto, como no atual;
  máscara do pincel não persiste (igual lá); Redefinir limpa.
- **Overlay exato em Capsule/Centerpiece/Signature**: altura da
  faixa calculada do EXIF/logo reais (conta compartilhada prévia/
  exportação/overlay) — círculo do Desfoque e linha do Gradiente
  batem com o retângulo da foto, sem aproximação residual.
- **Performance**: Realçar com tiles maiores por classe de memória
  (teto 1,6M/3,2M/4,8M pixels; fraco mantém a proteção da v0.24),
  histograma sem denoise prévio e menos passadas/buffers; Home
  decodifica amostras fora da main thread só da página visível;
  miniaturas da esteira de Molduras reduzidas (256px) e chaves
  estáveis nas esteiras/grade de logos. Sem números de benchmark
  (não medido em aparelho).
- **Feedback de aparelho v0.24 — vidro**: véu com piso de contraste
  (escuro ≥0,82; véu claro dos botões do topo vira escuro 0,72),
  blur reforçado (raio ×1,4) e redesenho quando a fonte grava —
  texto branco legível sobre faixa branca mesmo se o blur não
  aparecer; aplicado a pílula, barra, folha, toast (0,88) e botões
  do topo.
- **Feedback de aparelho v0.24 — texto nunca trunca**: auto-fit em
  prévia (`AutoFitText`, 58 textos de moldura) e exportação
  (`fitText` + helpers): fonte encolhe até caber, sem reticências
  nem corte (Axis/Completa inclusas; coluna direita da Completa
  com teto). Faixas da Editorial Capa (mín. 0,175) e Minimal
  Branco (0,295) dimensionadas pelo conteúdo — segunda linha não
  corta mais. Axis ganha comprimento sem logo.
- Build `assembleDebug` OK (só avisos de deprecação
  `quadraticBezierTo`); APK ~15,3 MB, `aapt`: versionCode 26 /
  0.25.0-nativo / com.flavio.exifframe.native. CA do proxy
  conferida e idêntica (25:57:4B:65…), sem rotação. **Sem teste em
  aparelho físico na VM** — checklist no relatório da rodada.

## Antes — rodada autônoma (v0.24.0-nativo, versionCode 25)

- **Overlay alinhado à foto**: círculo/máscara do Desfoque e linha do
  Gradiente agora usam o retângulo exato da foto dentro do cartão
  (`photoRectInCard` nas 31 molduras, incl. faixa lateral dos Painéis/
  Axis conforme opção) — gesto e desenho batem com o efeito.
- **Amostras próprias 31/31**: cada moldura tem foto de amostra
  distinta nos cards da Home (12 novas derivadas do acervo).
- **Mola de toque** (scale .86–.92) nos elementos tocáveis e
  **ajuda do "?"** no editor (dicas do atual, 4 idiomas).
- **Aparelho fraco**: prévia com teto por classe de memória
  (1280/1600/2048), Realçar em tiles com halo (~32 MB vs ~1 GB em
  50 MP), Nitidez/blur/máscara em faixas com teto, exportação com
  decode mutável, retry até 1/16, limpeza de pendentes e códigos
  F-DECODE-OOM/F-PREVIEW-OOM/E-EXPORT-*; amostras Home LRU 10.
  CA do proxy conferida e idêntica (25:57:4B:65…).

## Antes — refinamento + otimização (v0.23.0-nativo, versionCode 24)

- **Vidro com desfoque de verdade** (`ui/theme/Glass.kt`, sem
  dependência nova): conteúdo atrás é capturado numa GraphicsLayer e
  desenhado com RenderEffect blur+saturação (API 31+; abaixo, véu
  translúcido). Aplicado na pílula Molduras/Configurações (sobre o
  conteúdo), barra Molduras/Foto/Editar/Salvar, folha do editor
  (agora sobreposta à prévia, como no atual), toast e botões de
  vidro do topo. Destaque deslizando mantido.
- **Editor**: abas na ordem do atual com a selecionada sempre
  visível; toast acima da folha quando aberta (nunca cobre slider).
- **Desfoque seletivo completo** (Total/Radial/Pincel, intensidade,
  suavidade, inverter, máscara pintável) e **gradiente arrastável**
  na foto (gradP + linha tracejada), prévia = exportação.
- **Cor Pro**: seletor de cor livre do split toning (HSV + hex) e
  estado persistido entre sessões (restaura ao abrir o editor;
  Redefinir limpa).
- **Perfil**: recorte circular com arrastar/pinça/zoom, salva
  512×512 JPEG, orientação EXIF respeitada.
- **Otimização**: amostras da Home em cache estático (voltar não
  redecodifica), pager sem pré-compor vizinhas, bitmap de prévia
  processado reciclado ao trocar (menos GC no arraste). APK debug
  ~14 MB (sem minify, como antes). CA do proxy tinha girado e foi
  substituída no JDK 21 (25:57:4B:65…).

## Antes — paridade rodada D, final do loop (v0.22.0-nativo)

Checklist completo em `PARIDADE.md` (inclui a lista honesta das
diferenças restantes). O que entrou nesta rodada:

- **Ajustes completos** (menos o Desfoque seletivo, adiado e
  documentado): **Brilho** próprio (-60..80, abre selecionado),
  **Vinheta** (0..80), **Granulado** (0..100 + painel
  Tamanho/Rugosidade, procedural determinístico) e **Nitidez**
  (0..100, unsharp na luminância) — receitas do app atual, prévia +
  exportação pelo pipeline único `data/adjust/PhotoPipeline.kt`
  (matriz → vinheta → Realçar → Cor Pro → gradiente → nitidez →
  granulado → marca d'água). **Gradiente linear** com painel
  Intensidade/Ângulo/Degradê (sem arrastar pra posicionar). Esteira
  na ordem do atual, Sombras/Realces do nativo no fim. Granulado dos
  presets da Cor Pro ligado ao controle dos Ajustes.
- **Detalhes**: dica "toque para tela cheia" (`.tap-hint`, some em
  2s), selo VIP dourado sobre a prévia (tocável pro paywall), cantos
  amarelos do recorte (`.pe-handles`) + proporções 4:3/3:2,
  Parâmetros com **remover GPS ao exportar** (persistido) e bloco
  **Dados lidos da foto**, seção **Sobre mim** nas Configurações.
- **Regressão (revisão de código)**: exportação JPG/PNG+EXIF, travas
  Pro/paywall, favoritos/configurações persistidos, desfazer/refazer
  e Cor Pro na exportação conferidos; corrigidos o overwrite do
  cache Pro ao salvar configurações e o compartilhar `file://` no
  Android 8/9 (FileProvider).
- CA do proxy conferida e idêntica (CC:3C:A9:0B…), sem rotação.

## Antes — paridade rodada C (v0.21.0-nativo)

Checklist completo em `PARIDADE.md`. O que entrou nesta rodada:

- **Filtros iguais aos do atual**: 20 looks nas 5 categorias em texto
  (Básico/Retrato/Paisagem/Momento/Mais), receitas CSS exatas do
  `FILTER_FX` convertidas pra ColorMatrix, painel **Tom/Cor por
  filtro** (grade arrastável + sliders, engrenagem na miniatura
  selecionada, guardado por filtro) e **sem slider de intensidade**
  (não existe lá).
- **Marca d'água sobre a foto** (`data/watermark/Watermark.kt`): aba
  Assinatura completa (ativar/texto/tamanho/opacidade/cor por
  amostras/sombra/mosaico/alinhamento/posição 3×3) + seção Marca
  d'água nas Configurações; persistida, desenhada depois da cor e
  antes da moldura na prévia e na exportação.
- **Recortar**: endireitar -45..45° (como lá), girar -90°/+90°,
  espelhar H/V e centralizar, prévia = exportação.
- **Logo**: interruptor "Mostrar logo" + botão "Nenhum logo"
  persistidos e valendo em todas as molduras (posição do logo não
  existe mais no atual — fixa por moldura desde a v98).
- **Sair sem salvar** (confirmação com alterações, hierarquia do
  voltar igual à de lá) e **toque na foto em tela cheia**.
- CA do proxy conferida e idêntica, sem rotação.

## Antes — paridade rodada B (v0.20.0-nativo)

Checklist completo em `PARIDADE.md`. O que entrou nesta rodada:

- **Aba Moldura (opções)**, primeira da folha como no atual, tudo
  persistido e valendo em prévia + exportação (`data/frame/FrameOptions.kt`
  + `ui/editor/FrameOptionsTab.kt` + helpers em `frames/FrameOptionsDraw.kt`):
  fonte do texto EXIF (Padrão/Mono/Serifada/Sistema + itálico/sublinhado),
  cor da borda/fundo (Branco/Preto/Blur claro/Blur escuro; tocar de novo
  volta ao original; blur = foto borrada com véu de legibilidade),
  controles da Live Moment (variações Completa/Sem logo/Assinatura,
  logo/cantos/parâmetros/modelo/gradiente, tamanho e distância da base),
  fonte das L-Series (Padrão/Oxanium; nasce Oxanium, visual já aprovado),
  lado da faixa (Painéis + Axis) e texto da capa (título/frase por
  moldura Cover, sorteio de frase, lugar; Logo/Parâmetros somem nas
  Cover, como lá). Desfazer/refazer e Redefinir (texto da capa) incluem
  as opções.
- **Toast de vidro** (`.toast` do atual) no lugar do Snackbar;
  **wordmark-imagem** (mesmo PNG de lá) na Home/splash e ƒ do selo em
  SVG; destaque **deslizando com mola** na pílula inferior e nas abas
  do editor; folha **subindo/descendo** e **grabber arrastável**
  expandindo pra 80dvh.
- **Ajustes**: ícones de linha desenhados em Compose espelhando os SVG
  do atual e **Realçar** como primeiro círculo (liga em 55, slider
  0–100, segurar pra comparar, motor por pixel em
  `data/adjust/Enhance.kt` na prévia e na exportação, antes da Cor Pro).
- CA do proxy conferida e idêntica, sem rotação.

## Antes — paridade visual rodada A (v0.19.0-nativo)

Checklist completo em `PARIDADE.md` (auditoria tela a tela contra o CSS
do app atual + prints). Maiores correções desta rodada:

- **Home igual à estrutura do atual**: só Favoritos é grade de 2
  colunas; as outras 8 categorias viraram **coluna única de cards
  grandes** (`.tpl-grid`: prévia largura total raio 20, nome 14/600
  embaixo, gap 34), com **pager de deslize** entre categorias
  (`.home-pager`) e contador "N molduras" só em Favoritos.
- **Editor**: abas na **ordem do atual** (Ajustes · Filtros · Cor Pro ·
  Assinatura · Logo · Parâmetros · Molduras · Recortar; a aba Moldura
  de opções ainda falta), folha com altura `min(352px, 57dvh)` e
  grabber, prévia encostando nas bordas com a folha fechada, esteira de
  molduras com **miniatura real sobre a foto** dentro da pílula de
  vidro (`.lf-belt-pill`, também em Ajustes/Filtros), cabeçalhos de
  seção 14.5/800, sub-abas da Cor Pro **douradas**, Redefinir Cor Pro
  largura total, proporções do Recortar como cartões, interruptor e
  campo de texto no padrão do CSS (`.toggle` 48×28; input surface2
  raio 12 altura 48).
- **Configurações na estrutura do atual**: card de perfil sempre
  visível (avatar 60 em gradiente, nome 18/800, lápis abre a edição),
  card Pro sempre visível (gradiente quente, preço 27/800, botão
  **laranja texto #111**) e acordeão na ordem de lá (EXIF fixo VIP ·
  Idioma · Dicas · Privacidade · Créditos · Diagnóstico; Exportação,
  Logo padrão e Importar dados mantidos depois). Idioma com ✓ laranja,
  selo VIP dourado, rodapé de versão mono.
- **Paywall no formato do atual**: conteúdo à esquerda, título
  "Desbloqueie o LenzFrame Pro", benefícios com círculo laranja de ✓,
  linha de preço com fio, restaurar/continuar grátis em texto muted e
  rodapé legal.
- CA do proxy tinha girado de novo e foi substituída no JDK 21.

## Antes — paridade visual rodada 2 (v0.18.0-nativo)

- **Home igual à do atual** (prints lado a lado do Flavio): wordmark pequeno centrado, **sem linha EXIF e sem botão laranja** (tocar num card escolhe a foto); abas de **texto** `.home-tabs` (ativa branca em negrito, demais `#8A8A8A`, gap 22, fio `#1C1C1C` embaixo) — saíram os chips laranja. Cards com **foto de amostra real** de cada moldura: as 20 fotos de `www/assets/samples/` do app atual copiadas (reduzidas) pra `assets/samples/` e a moldura renderizada sobre elas; as 11 sem foto própria reutilizam a mais próxima (Capsule usa a flor do vivopills, Live Moment o paramoverlay etc.), arte sempre o Preview real. Estrela favoritada = **círculo laranja cheio com estrela branca** (`.fav-btn.on`); card Adicionar tracejado `#333` com "+" laranja em círculo escuro e rótulo, igual ao `.fav-add-card`. Home abre em Favoritos, como lá.
- **Editor igual ao atual**: prévia **grande** (enche largura/altura que sobra, cantos arredondados) com a folha fechada; barra inferior `.lf-actionbar` de vidro com **Molduras / Foto / Editar** (ícone de linha + rótulo) e **Salvar** branco com ícone de download. Foto troca a foto sem sair do editor. Molduras/Editar abrem a folha `.lf-sheet` (vidro escuro, raio 30) com **desfazer/refazer funcionais** (retratos do estado de edição com debounce), Redefinir (zera edições, mantém moldura/logo/parâmetros), seletor de formato, compartilhar e ✕ pra fechar. Abas na ordem de lá: Molduras, Ajustes, Filtros, **Cor Pro com selo VIP dourado**, Assinatura, Logo, Parâmetros, Recortar (a aba "Moldura" de opções do atual ainda não existe no nativo).
- **Ajustes espelhados**: cabeçalho "Ajustes · Brilho" + Redefinir, valor grande centrado, slider de thumb branco (`.pe-slider`, vale também pra Filtros/Logo) e esteira de círculos 52px (`.pe-tool-circle`: ativo laranja cheio/ícone branco, ponto dourado quando mexido). Categorias da esteira de molduras viraram texto; card da esteira 92×76 com borda laranja no selecionado.
- Novas strings Foto/Editar/Salvar nos 4 idiomas. CA do proxy conferida e idêntica, sem rotação.

## Antes — paridade visual com o app atual (v0.17.0-nativo)

- **Design espelhado, sem inventar** (direção do Flavio: adaptar o que já dá certo no atual): tokens exatos do CSS em `ui/theme/Theme.kt` — fundo `#0A0A0A`, superfície `#161616`, surface2 `#1C1C1E`, texto `#F5F5F5`, muted `#A1A1A6`, **laranja `#FF7A00`** (o nativo usava `#F59E0B`, mais amarelado), accent-hi `#FF8A2A`, **dourado VIP `#E8B34B`**, linha branca 8%, raio 20 / folha 24. Texto sobre laranja é branco, como lá.
- **Splash** (`MainActivity.kt`): preto, selo branco 54dp com ƒ escuro, wordmark, linha EXIF mono 11px com ponto laranja `#F5820B`, ~1,4s com fade-out de 250ms — igual à `.splash` do atual.
- **Home**: wordmark centrado (`.home-top`) + linha EXIF mono; botão Escolher foto em pílula com gradiente accent-hi → `#C85A06` (`.cta-card`) e texto branco extra-bold; chips de categoria surface2 / laranja ativo; cards `#161616` raio 20 com borda `--line`, nome 14px semibold dentro do card, selo VIP dourado raio 3 com letter-spacing (`.vip-badge`) e estrela 36dp sobre círculo `rgba(12,11,10,.88)` (`.fav-btn`).
- **Pílula inferior** (`.home-pill`): vidro `rgba(28,28,30,.55)`, borda branca 16%, padding 4, destaque branco 20% **deslizando** atrás dos rótulos (`.home-pill-hl`), texto branco 14px/600, a 16dp do fundo — sem mais laranja nela.
- **Editor**: topo `.lf-top` (botão de vidro 42dp, título 15px/800 + categoria 11px/600 muted), folha `#141414` raio 24 com grabber 40×5 branco 30% (`.lf-grabber`), abas em cápsula de vidro branco 7% com destaque branco 16% e texto muted → branco (`.lf-tabs`), botão Exportar branco `#F6F6F8` com texto escuro (`.lf-save`), sliders laranja `#FF7A00`.
- **Configurações**: título 30px/800, grupo único superfície raio 20 com borda `--line`, linhas 15px/700 com seta › cinza que gira 90° ao abrir (`.pf-row`/`.pf-arrow`), preço Pro 27px/800 e botão Desbloquear **dourado** com texto `#111`.
- **Paywall**: folha `#141414` raio 22 (`.pro-sheet`), título 17px/800, botão laranja texto `#111` 50dp (`.pro-btn`).
- Sem mudança de comportamento: só visual. CA do proxy tinha girado de novo e foi substituída no JDK 21 antes do build.

## Antes — HEIC + fontes reais + migração de dados (v0.16.0-nativo)

- **HEIC/HEIF** (`data/photo/PhotoLoader.kt`): foto HEIC abre pelo ImageDecoder (API 28+, onde há codec HEVC no aparelho; ele já aplica a orientação EXIF nos pixels, então esse caminho não gira de novo), com BitmapFactory de reserva (orientação aplicada aqui) e bitmap de software pro pipeline poder escrever pixel. Detecção por tipo do provedor ou assinatura `ftyp`/marca HEIF. Sem codec (API 26/27 ou aparelho sem HEVC): falha amigável com código **F-HEIC-UNSUPPORTED** (decode recusado: **F-HEIC-DECODE**; formato qualquer recusado: **F-DECODE**) — código na tela e no Diagnóstico, mensagem nos 4 idiomas. EXIF do HEIC lido pelo androidx ExifInterface (suporta HEIF); exportação JPG/PNG com cópia de EXIF como nas outras fotos. Suporte a HEVC declarado em `res/xml/media_capabilities.xml` (+ property no manifest) pra o sistema não converter a foto pra JPEG antes de entregar; o seletor de fotos (ImageOnly) já inclui HEIC/HEIF.
- **Fontes reais** (`ui/theme/Fonts.kt` + `res/font/*.ttf`, ~700 KB): as mesmas do app atual, offline — **Manrope** (OFL 1.1) na interface inteira e no desenho padrão das molduras, **IBM Plex Mono** (OFL 1.1) nos dados técnicos/mono (Letterbox, Filme 35mm, painéis), **Oxanium** (OFL 1.1, Severin Meyer) nos parâmetros das 5 molduras VIP e **Permanent Marker** (Apache 2.0) na Assinatura Manuscrita. Origem: woff2 vendorizados do app atual (`www/fonts/` + Oxanium embutida no index.html) convertidos pra TTF com latin + latin-ext juntados (acentuação pt-BR completa) e pesos estáticos 400–800 (Manrope/Oxanium são variáveis lá). Prévia Compose e exportação Canvas usam os mesmos arquivos. A serifada editorial continua a do sistema — Georgia no app atual também é fonte do sistema, não empacotada.
- **Migração de dados do app atual** (`data/migration/DataImporter.kt`): Configurações › **Importar dados do LenzFrame** aceita o arquivo de exportação `.json`; compartilhar/abrir o `.json` com o app também importa (intents SEND/VIEW no manifest) e mostra o resumo. Traz favoritos (ids internos, por união — nada daqui some), assinatura/legenda, foto de perfil, logo + opacidade, idioma, formato padrão, EXIF fixo padrão e interruptores mostrar/esconder. Campo ausente/inválido é ignorado sem derrubar o resto; arquivo errado mostra erro amigável e grava `F-IMPORT-*` no Diagnóstico. Especificação do arquivo e trecho de exportação pro lado do app atual na seção **Ponte de dados** abaixo (app atual não foi alterado nesta fase).
- **Play Billing oficial** (`data/billing/ProBilling.kt`, billing-ktx **8.3.0**): produto `lenzframe_pro` (desbloqueio único), preço vindo da Play com reserva R$ 11,90, folha de compra, acknowledge na hora, restauração/reconciliação na abertura e a cada volta ao app. Abre desbloqueado pelo cache local e só uma resposta OK da Play liga/desliga a compra (erro de rede nunca tranca quem comprou); **compra pendente nunca desbloqueia**. Erros com código **B-*** no Diagnóstico (B-CONNECT, B-PRODUCT, B-PURCHASE, B-ACK, B-LAUNCH, B-NOPRODUCT, B-PENDING...). Instalador via `getInstallSourceInfo`: fora da Play, o paywall mostra **"Desbloquear na Google Play"** (link pra versão oficial) e nunca bloqueia o uso. **Paywall** em folha (`ui/pro/PaywallSheet.kt`): benefícios, preço, "pagamento único, sem mensalidade", desbloquear + Restaurar compra; o card das Configurações mostra **"Pro ativo"** quando desbloqueado (nasceu corrigido). **Travas de verdade**: moldura VIP/Cover tem prévia livre com selo 🔒 e exportação bloqueada → paywall; aba Cor Pro trancada atrás do convite; EXIF fixo padrão só liga/aplica com o Pro. Neste pacote de testes (.native) o produto não existe pra este applicationId — preço/compra não respondem, esperado; o **desbloqueio de desenvolvimento** em Configurações › Diagnóstico libera o Pro sem compra pra testar as travas (some na troca pro pacote oficial, onde a compra passa a valer sem mudar o código).
- **i18n completa** (`data/settings/Strings.kt`): TODA a interface em PT/EN/ES/FR — abas do editor e sub-abas da Cor Pro, ajustes, filtros, presets/looks, HSL, recorte, parâmetros, assinatura, categorias, paywall e mensagens — seguindo as tabelas I18N do app atual onde elas existem. Nomes de moldura só traduzem os que o app atual traduz (Completa, Painéis, Assinatura Manuscrita); o resto é nome próprio, igual lá. **Primeira abertura detecta o idioma do aparelho** (pt/es/fr/en; outro → português) e persiste; a escolha manual em Configurações manda depois.
- **Configurações + Perfil reais** (`ui/settings/SettingsScreen.kt` + `data/settings/AppSettings.kt`): lista agrupada em um card só, 8 seções em acordeão como no app atual — **Perfil** (foto de perfil pelo seletor, copiada reduzida pra pasta do app; assinatura e legenda persistidas e aplicadas nas molduras), **Benefícios Pro** (preço R$ 11,90, "pagamento único, sem mensalidade", botão "Desbloquear benefícios" abrindo o paywall do Billing oficial; estado **"Pro ativo"** quando desbloqueado — nasce corrigido o bug do app atual), **Exportação** (formato padrão JPG/PNG e qualidade do JPG 80–100, valendo de verdade no editor/exportação; trocar o formato no editor vira o novo padrão), **Moldura** (logo padrão na esteira das 46 marcas + **EXIF fixo padrão** com selo VIP e trava Pro de verdade: aparelho/focal/abertura/velocidade/ISO fixos entram no lugar dos lidos, campo a campo), **Idioma** (PT/EN/ES/FR persistido, detecção na primeira abertura; interface inteira traduzida), **Dicas de uso**, **Sobre e créditos** (versão, privacidade no aparelho, créditos Pat David/Juan Melara CC BY-SA 4.0 e nota de não-associação com as marcas) e **Diagnóstico** (versão, aparelho/Android e últimos 20 erros registrados localmente; erro de exportação já grava o código aqui). Tudo em SharedPreferences.
- **Home completa**: 9 abas (Favoritos, Clássico, Minimalista, Editorial, Frame, Cinema, Parâmetros, Cover, Assinaturas), contador por aba ("N molduras") e grade de 2 colunas com **miniatura real de cada moldura** — o próprio `Preview` da moldura sobre uma foto de exemplo gerada uma vez (paisagem desenhada + EXIF de exemplo, sem asset de terceiros; as amostras do app atual cobrem só 20 das 31). Card escuro uniforme, arte centrada sem distorcer, nome dentro do card, selo VIP no canto superior esquerdo e estrela no direito. Tocar num card abre o seletor de fotos e entra no editor **já com aquela moldura selecionada**; o botão "Escolher foto" segue abrindo o editor na primeira moldura.
- **Favoritos**: estrela alterna favorito na Home e na esteira do editor (sincronizados), persistidos pelos IDs internos estáveis (`data/favorites/Favorites.kt`, SharedPreferences). Aba Favoritos = grade de 2 colunas dos favoritos + **card tracejado discreto de adicionar só no fim da grade** (sem botão duplicado — regra do Flavio), que leva às categorias pra favoritar pela estrela; vazia, mostra a frase curta + o card.

- **Correção v0.12.1 (exportação com Cor Pro):** a v0.12.0 falhava ao exportar com Cor Pro ativa — bitmap decodificado/recortado é **imutável** e o motor escreve pixel nele (`setPixels` → `IllegalStateException`); a prévia copiava mutável, a exportação não. Agora a exportação faz a cópia mutável substituindo o original (reciclado na hora), repete amostrada (metade/um quarto/um oitavo) se estourar a memória em qualquer etapa, limita as faixas do motor a ~1 MB por thread, evita a cópia de achatar JPG em cartão opaco e mostra **código de diagnóstico** no aviso de erro (ex.: `E-EXPORT-OOM`, `E-EXPORT-CORPRO-…`). Layout: cabeçalho da folha com altura fixa (44dp) — "Exportando…" não quebra mais letra a letra nem espreme a prévia.

- `applicationId` temporário **`com.flavio.exifframe.native`** — instala **ao lado** do app da Play, sem substituir nada.
- Tela inicial com a identidade do LenzFrame (preto `#0A0A0A`, laranja de destaque, wordmark), abas das 9 categorias de molduras e grade de cards placeholder com rolagem nativa.
- Botão **Escolher foto** usando o seletor de fotos do sistema (Photo Picker, sem permissão ampla de arquivos).
- Editor com a foto dentro das **5 molduras VIP**, trocáveis na esteira (nome + selo VIP, selecionada em laranja, cabeçalho acompanha): **Horizon** (Clássico), **Centerpiece** (Parâmetros — selo central e parâmetros em vermelho), **Capsule** (Minimalista — caixinhas 1/100 S · 247 ISO · 23 mm · 1.75 F), **Signature** (Minimalista — assinatura "Lenzframe" fixa por enquanto) e **Axis** (Clássico — faixa branca à direita com textos na vertical). Tudo escala com a largura do cartão; campo EXIF ausente simplesmente não aparece em nenhuma delas.
- **EXIF lido de verdade** (androidx ExifInterface): aparelho, lente, focal (equivalente 35mm quando a foto traz), abertura, velocidade, ISO, data, GPS quando presente e dimensões. A folha inferior lista os valores lidos pra conferir contra a foto; foto sem EXIF mostra só o que existe, sem inventar. Pelo seletor de fotos do sistema o Android pode esconder o GPS — nesse caso a localização simplesmente não aparece.
- Foto decodificada com amostragem e girada conforme a orientação EXIF.
- **Exportação em resolução original**: cada moldura desenha o cartão em Canvas/Paint com as mesmas proporções da prévia (`renderExport` no contrato `FrameRenderer`); foto decodificada em tamanho cheio (só amostra se estourar a memória: metade, depois um quarto). Seletor de formato como no app atual — **JPG qualidade máxima (100)** ou **PNG** (cantos arredondados transparentes no PNG, brancos no JPG) — botão Exportar e botão Compartilhar (folha do sistema) no cabeçalho da folha do editor, com progresso e aviso de onde salvou.
- Salva na galeria em **Pictures/LenzFrame** via MediaStore, sem permissão de armazenamento (Android 10+; no 8/9 cai na pasta do app + scanner de mídia). Nome `LenzFrame_AAAAMMDD_HHMMSS.jpg/png`.
- **EXIF preservado no JPG**: tags da foto original copiadas pro arquivo exportado (aparelho, lente, focal, abertura, velocidade, ISO, datas, GPS quando liberado etc.), orientação gravada como normal (pixels já girados) e dimensões as do cartão. Limites: PNG não recebe EXIF; miniatura embutida e MakerNote não são copiados; GPS só vai se o seletor de fotos tiver liberado a localização.
- Barra inferior em pílula (Molduras / Configurações), com rótulos no idioma escolhido.
- **Ajustes de foto** (aba Ajustes): exposição, contraste, saturação, temperatura, matiz (verde–magenta), sombras e realces, de -100 a 100. Esteira de círculos com ícone + nome (selecionado em laranja, ponto quando o ajuste não está zerado), slider com valor, toque duplo num círculo zera aquele ajuste, "Redefinir" zera todos. Pipeline único de ColorMatrix 5×4 (`data/adjust/Adjustments.kt`): a mesma matriz vai pra prévia Compose (`ColorFilter`) e pra exportação Canvas (`ColorMatrixColorFilter`), aplicada só na foto, antes de emoldurar — o que se vê é o que sai. Sombras/realces são aproximação afim (curva por luminância não cabe em matriz; a de verdade entra com o Cor Pro em GPU). **Nitidez ficou pra depois de propósito:** convolução na exportação não tem equivalente idêntico barato na prévia.
- **Filtros** (aba Filtros): esteira de miniaturas com a própria foto já filtrada (geradas uma vez por foto, em tamanho pequeno) e 12 looks originais — Original, Cinema, Retrô, Preto e Branco, Sépia, Vibrante, Suave, Frio, Quente, Desbotado, Contraste Alto, Noturno. Cada filtro é uma receita de ColorMatrix (`data/filter/PhotoFilter.kt`); o slider de intensidade (0–100) interpola a matriz em direção à identidade. Ordem do pipeline: **filtro primeiro, ajustes manuais depois**, compostos numa matriz combinada única pra prévia e exportação. Trocar de filtro mantém os ajustes. A lista cresce até os 20 do app atual (com Tom/Cor por filtro) junto do Cor Pro.
- **Logo** (aba Logo): biblioteca completa extraída fielmente do app atual — **46 logos** (LenzFrame primeiro, 19 smartphones, 26 câmeras), SVGs reais em `assets/logos/<id>.svg` com cores originais, nenhum redesenhado, nenhum pulado. Renderizador SVG próprio (`data/logo/SvgLogo.kt`, sem dependência nova): path completo com arcos, transforms, gradientes, clipPath, fill-rule — mesmo código na prévia e na exportação. Grade de quadradinhos brancos (4 colunas) como no app atual, selecionada em laranja, sliders de **tamanho** (50–150%) e **opacidade** (20–100%), escolha persistida (SharedPreferences).
- **Selo segue a logo — sem o bug do app atual:** a marca selecionada ocupa o lugar do selo circular (Horizon, Centerpiece, Capsule; girada na faixa da Axis) e o lugar da assinatura na Signature, sempre nas cores originais e legível — nunca espremida sem cor dentro do círculo. Wordmarks largas são limitadas pela largura da faixa. Com LenzFrame selecionado (padrão), volta o selo preto com ƒ.
- **Recortar** (aba Recortar): a prévia vira a foto inteira com janela de recorte por cima — fora escurece, grade dos terços dentro, borda laranja. Pinça aproxima de 1× a 4× (como no app atual), arrastar move a foto sob a janela, gestos nativos (`detectTransformGestures`) com a janela sempre dentro da foto. Chips de proporção: Livre, Original, 1:1, 4:5, 3:4, 9:16, 16:9; no Livre os cantos arrastam e mudam a forma. Botões Girar 90° (recorte acompanha; proporção fixa continua valendo) e Redefinir, com o zoom atual exibido. Modelo em `data/crop/CropState.kt`: retângulo normalizado no espaço da foto girada + rotação em quartos de volta — o mesmo retângulo vale pra prévia e pra exportação. **Ordem do pipeline: recorte → filtro → ajustes → moldura**; a exportação recorta os pixels em resolução original (região sai na densidade original), o EXIF não muda, e molduras/miniaturas de filtro já mostram a foto recortada.
- Abas do editor: Molduras, Logo, Parâmetros, Recortar, Ajustes, Filtros, Cor Pro e Assinatura — todas funcionais.
- **Cor Pro** (aba Cor Pro, sub-abas na ordem do app atual: Presets de filme → Curvas → HSL → Split toning): motor por pixel em `data/colorpro/` (`CorProState` + `CorProEngine` + `HaldClut`), porta fiel do motor atual — mesma ordem interna (look HaldCLUT → curvas → dessaturação → HSL → split toning) e as mesmas LUTs (curvas Fritsch–Carlson, pesos HSL por matiz, split afim por luminância). Pipeline de cor completo: **recorte → filtro → ajustes → Cor Pro → moldura**; com a Cor Pro ativa, matriz + Cor Pro rodam numa passada só sobre os pixels (prévia amostrada com debounce de 40 ms; exportação em resolução original, em faixas de linhas em paralelo, sem bitmap extra). Prévia = exportação, minSdk 26 mantido (CPU multithread em vez de AGSL/API 33 — mesma matemática em qualquer Android).
  - **Presets de filme**: esteira única com os 4 presets paramétricos (Retrato quente, Cinema, Vintage, Verão — receitas fiéis) + os 6 looks HaldCLUT nível 8 (Retrato 400, Cromo Vivo, P&B Clássico, Instantâneo, Slide, Impressão), PNGs 512×512 extraídos do app atual pra `assets/haldclut/` (CC BY-SA 4.0, NatronGitHub/clut; créditos Pat David e Juan Melara no código). Miniaturas com a própria foto (filtro+ajustes aplicados), tocar no ativo desliga. **Intensidade** (0–100) é nova no nativo: mistura o resultado da Cor Pro com a foto de entrada. O granulado dos presets paramétricos ainda não é aplicado (sem controle de granulado no nativo; valor guardado na definição).
  - **Curvas**: canais RGB/R/G/B, gráfico com grade + histograma de luminância ao fundo, pontos arrastáveis (pontas com x travado, meio entre vizinhos, máx. 12), toque na linha cria ponto, toque duplo apaga, aviso de curva invertida — como no app atual.
  - **HSL**: 8 cores (Vermelho, Laranja, Amarelo, Verde, Ciano, Azul, Roxo, Magenta) × Matiz/Saturação/Luminosidade (-100 a 100), ponto branco na cor mexida.
  - **Split toning**: cor das sombras/realces pelas amostras do app atual (tocar numa amostra com intensidade zerada liga em 45), intensidade e equilíbrio. Seletor de cor livre ainda não (só amostras).
  - **Redefinir Cor Pro** zera só a Cor Pro. Estado por foto (não persiste entre sessões ainda, diferente do app atual).
- **Molduras Clássico + Minimalista completas** (13 no total): Clássico — Parâmetros, Assinatura, Completa (foto de borda a borda + faixa branca fina), Horizon e Axis (VIP); Minimalista — Branco Minimal, Minimal Branco, Minimal Linha, Capsule (VIP), Vivo Centro, Três Colunas, Signature (VIP); mais a Centerpiece (Parâmetros, VIP). Ids/nomes/categorias fiéis ao app atual; as 8 novas são grátis, como lá. Esteira do editor com chips de categoria; Home mostra os nomes reais por aba. Logo colorida/legível e EXIF ausente omitido em todas; prévia = exportação.
- **Molduras Editorial + Frame + Cinema completas** (20 no total): Editorial — Editorial Revista (cabeçalho de revista + 3 colunas CÂMERA/PARÂMETROS/AUTOR), Editorial Capa (cabeçalho centrado "REVISTA DE FOTOGRAFIA"), Capa Letras (VIP — foto cheia, título serifado gigante na vertical sobre a foto, logo no topo); Frame — Frame (borda branca ampla + legenda centrada), Fina com Assinatura (borda fina creme + assinatura dentro da foto); Cinema — Letterbox (barras pretas + parâmetros em mono), Filme 35mm (tiras com furos, código "▸ 24A" dourado, linha mono com guarda de colisão). Ids/nomes/geometrias fiéis ao app atual; VIP só a Capa Letras entre as novas. Sem Perfil/legenda ainda: assinatura usa o placeholder "Lenzframe" e o título da Capa Letras usa o aparelho. Esteira com chips das 6 categorias; Home mostra os nomes reais.
 - **Molduras Parâmetros + Cover + Assinaturas completas — 31 no total**: Parâmetros — Live Moment (VIP, degradê + título com cantos vermelhos), Painel Simples (VIP) e Painel Detalhado (VIP, linhas ícone+valor) com faixa lateral, Só Parâmetros · Rodapé, Só Parâmetros · Canto, Parâmetros · Sobre a Foto (VIP), Ficha Técnica (faixa rótulo/valor + logo na base); Cover — Pure Wind, Echo e Elysian (VIP, textos padrão do app atual, autor = assinatura); Assinaturas — Assinatura Manuscrita (papel creme + assinatura cursiva do sistema; Permanent Marker ainda não empacotada). Prévia e exportação pelo mesmo desenho (`frames/ParamsCoverSignFrames.kt`, overlay sobre a foto).
- **Parâmetros editável** (aba Parâmetros): interruptores Mostrar dados EXIF / data / localização e edição manual de aparelho, focal, abertura, velocidade, ISO, data e localização — campo nasce do EXIF lido, editar muda a moldura na hora (prévia e exportação), apagar esconde o dado e o ↺ de cada campo volta ao EXIF. **Assinatura** (aba Assinatura): mostrar/esconder, texto da assinatura (substitui o placeholder "Lenzframe" em Signature, Vivo Centro, Três Colunas, Editorial, Frame, Fina com Assinatura, Letterbox, Filme 35mm, manuscrita e Cover) e legenda opcional. Assinatura, legenda e interruptores persistem (SharedPreferences, `data/params/ManualParams.kt`); título da Capa Letras segue localização → assinatura → aparelho, como no app atual.
- **Ainda não tem:** textos editáveis do Cover, marca d'água sobre a foto, granulado, seletor de cor livre do split toning, desfazer/refazer. Isso entra fase a fase.

## Estrutura

```
app/src/main/java/com/flavio/exifframe/nativeapp/
├── MainActivity.kt        # activity única + navegação + pílula inferior
├── data/
│   ├── frame/             # FrameOptions: opções da aba Moldura (fonte/fundo/Live Moment/faixa/capa)
│   ├── exif/              # ExifData (modelo) + ExifReader (androidx ExifInterface)
│   ├── photo/             # PhotoLoader: prévia amostrada + resolução original
│   ├── adjust/            # Adjustments + Enhance/AdjustFx/PhotoPipeline: matriz e efeitos por pixel (prévia = exportação)
│   ├── filter/            # PhotoFilter: 12 looks + intensidade (filtro → ajustes)
│   ├── logo/              # LogoCatalog (46 marcas) + SvgLogo (renderizador) + escolha/persistência
│   ├── crop/              # CropState: janela normalizada + rotação (prévia = exportação)
│   ├── params/            # ManualParams: EXIF editável + assinatura/legenda (perfil persiste)
│   ├── colorpro/          # CorProState/CorProEngine/HaldClut: presets, curvas, HSL, split
│   ├── favorites/         # FavoritesPreferences: favoritos por ID interno
│   ├── settings/          # AppSettings + Strings: formato/qualidade, idioma/i18n, EXIF fixo, Pro, diagnóstico
│   ├── billing/           # ProBilling: Play Billing oficial (lenzframe_pro) + estado Pro
│   ├── migration/         # DataImporter: ponte de dados do app atual (JSON)
│   └── export/            # Exporter: MediaStore, cópia de EXIF, compartilhar
├── frames/                # FrameRenderer (prévia + renderExport) + 31 molduras
└── ui/
    ├── theme/Theme.kt     # cores/identidade visual
    ├── home/HomeScreen.kt
    ├── editor/EditorScreen.kt (+ CropTab.kt, CorProTab.kt)
    ├── pro/PaywallSheet.kt # folha dos Benefícios Pro
    └── settings/SettingsScreen.kt

Assets: `assets/logos/` (46 SVGs), `assets/haldclut/` (6 PNGs 512×512 dos looks de filme) e `assets/samples/` (20 fotos de amostra dos cards da Home, as mesmas do app atual). Fontes em `res/font/` (14 TTFs: Manrope/Oxanium 400–800, IBM Plex Mono 400–600, Permanent Marker).
```

Pastas futuras previstas pelo plano: `color/` (filtros/Cor Pro em GPU), DataStore em `data/` (favoritos, perfil, preferências), `billing/` (Play Billing oficial).

## Como buildar (neste ambiente)

- JDK 21: `~/workspace/android-apk/tools/jdk21`
- Gradle 8.14.3 local: `~/workspace/android-apk/tools/gradle-8.14.3/bin/gradle` (não usar `./gradlew` aqui)
- Android SDK: `/home/hatch/android-sdk` (compile/target 37, minSdk 26; symlink platforms/android-37.0 -> android-37 necessário)
- Exportar `JAVA_TOOL_OPTIONS="-Djava.net.preferIPv4Stack=true -Djava.net.preferIPv6Addresses=false"` — sem isso o cliente do Gradle não fala com o daemon neste sandbox.
- A CA do proxy de egresso gira: antes de buildar, comparar `/etc/ssl/certs/hatch-egress-ca.pem` com o alias `hatch-egress-ca` no cacerts do JDK 21 e substituir se divergir (senão, erro PKIX ao baixar dependências).

```bash
export JAVA_HOME=~/workspace/android-apk/tools/jdk21
export JAVA_TOOL_OPTIONS="-Djava.net.preferIPv4Stack=true -Djava.net.preferIPv6Addresses=false"
# O Gradle NÃO pega o proxy do ambiente sozinho neste sandbox (erro
# "Unsupported or unrecognized SSL message" ao baixar dependência nova):
# passar host/porta/credenciais do proxy via -D, lidos do ambiente na hora
# (a senha gira — nunca gravar em arquivo).
read PH PP PU PW <<< $(python3 -c "
import os,urllib.parse
u=urllib.parse.urlparse(os.environ['https_proxy'])
print(u.hostname, u.port, u.username, u.password)")
cd ~/workspace/lenzframe-nativo
~/workspace/android-apk/tools/gradle-8.14.3/bin/gradle assembleDebug --no-daemon --max-workers=1 \
  -Dhttps.proxyHost=$PH -Dhttps.proxyPort=$PP -Dhttps.proxyUser=$PU -Dhttps.proxyPassword=$PW \
  -Dhttp.proxyHost=$PH -Dhttp.proxyPort=$PP -Dhttp.proxyUser=$PU -Dhttp.proxyPassword=$PW
# APK: app/build/outputs/apk/debug/app-debug.apk
```

**Variante otimizada (medição de FPS):** build type `optimized`
(release + R8 minify/shrink, `isDebuggable=false`, assinada com a
chave **debug** pra instalar por cima do nativo debug — não é
distribuição; ver comentário em `app/build.gradle.kts` e regras
mínimas em `app/proguard-rules.pro`). Mesma versão do debug da
vez. Regenerar trocando `assembleDebug` por
`assembleOptimized -x lintVitalAnalyzeOptimized -x lintVitalReportOptimized -x lintVitalOptimized`
(o lint vital baixa dependências do Maven Central, que o sandbox
recusa com 403; fora daqui ele pode rodar). APK em
`app/build/outputs/apk/optimized/app-optimized.apk`, entregue como
`your_files/lenzframe-nativo/LenzFrame-nativo-otimizado.apk`.
Baseline Profile do app de verdade exige geração em aparelho
(macrobenchmark) — o APK só traz os perfis das bibliotecas.

Versões: AGP 8.13.0, Kotlin 2.1.20 (plugin do Compose), Compose BOM 2025.06.01, Material3, Play Billing 8.3.0 (billing-ktx).

## Roteiro de fases (resumo do plano)

0. **Preparação** — lista de paridade, fotos de referência das 31 molduras, ponte de dados no app atual.
1. **Esqueleto que abre foto** — foto real + EXIF + prévia. ✅
2. **Motor de molduras** — 31 molduras no Canvas nativo + biblioteca de 45 logos. ✅ *31 molduras + 46 logos + Parâmetros/Assinatura editáveis prontos*
3. **Ajustes e Cor Pro** — filtros e cor, recorte com pinça, desfazer/refazer. ← *ajustes + 12 filtros + recorte + Cor Pro completa prontos; desfazer/refazer depois*
4. **Exportação, Cover e favoritos** — resolução original, EXIF preservado, dados migrados. ✅ *exportação (31 molduras) + favoritos/Home + ponte de migração prontos; falta o botão de exportar no app atual*
5. **Pro e Billing oficial** — Play Billing direto, card "Pro ativo" nascendo certo. ✅ *Billing + travas + i18n completa prontos; compra de verdade só no pacote oficial*
6. **Paridade final e troca** — checklist item a item, teste fechado, publicação como atualização.

## Ponte de dados (exportação no app atual → importação no nativo)

O nativo já importa; falta o botão **Exportar dados** no app atual
(fase futura lá, com revisão do Claude como sempre). O arquivo é um
JSON com as três chaves do localStorage:

```json
{
  "app": "lenzframe",
  "kind": "lenzframe-data-export",
  "version": 1,
  "exportedAt": "2026-12-13T13:38:00-03:00",
  "data": {
    "exifFramePrefsV1": { "inputs": {}, "checks": {}, "state": {} },
    "lenzFrameLangV1": "pt",
    "exifFrameProfilePhotoV1": "data:image/jpeg;base64,..."
  }
}
```

Trecho de referência pro lado do app atual (gera e compartilha/baixa o
arquivo; adaptar ao botão nas Configurações dele):

```js
function exportLenzFrameData() {
  savePrefs(); // garante o prefs atualizado no localStorage
  var prefs = null;
  try { prefs = JSON.parse(localStorage.getItem('exifFramePrefsV1')); } catch (e) {}
  var payload = {
    app: 'lenzframe',
    kind: 'lenzframe-data-export',
    version: 1,
    exportedAt: new Date().toISOString(),
    data: {
      exifFramePrefsV1: prefs,
      lenzFrameLangV1: localStorage.getItem('lenzFrameLangV1'),
      exifFrameProfilePhotoV1: localStorage.getItem('exifFrameProfilePhotoV1')
    }
  };
  var blob = new Blob([JSON.stringify(payload)], { type: 'application/json' });
  var file = new File([blob], 'lenzframe-dados.json', { type: 'application/json' });
  if (navigator.canShare && navigator.canShare({ files: [file] })) {
    navigator.share({ files: [file], title: 'Dados do LenzFrame' });
  } else {
    var a = document.createElement('a');
    a.href = URL.createObjectURL(blob);
    a.download = 'lenzframe-dados.json';
    a.click();
    setTimeout(function () { URL.revokeObjectURL(a.href); }, 4000);
  }
}
```

O importador também aceita o objeto de prefs cru
(`{inputs, checks, state}`) e o dump cru do localStorage (valores
como texto JSON). Mapeamento: `state.favorites` → favoritos por id;
`inputs.inAuthor`/`inCaption` → assinatura/legenda;
`exifFrameProfilePhotoV1` → foto de perfil; `state.logoBrand` +
`state.logoOp` → logo/opacidade; `state.lang`/`lenzFrameLangV1` →
idioma; `inputs.expFormat` → formato padrão; `checks.fixUse` +
`inputs.fix*` → EXIF fixo padrão; `checks.optShow*` → interruptores.
Não migra (sem equivalente ainda no nativo ou por foto): ajustes,
filtro, recorte, marca d'água, textos do Cover e estado da Cor Pro.

Regras que não mudam: foto nunca sai do aparelho, sem conta, sem anúncios, Pro é desbloqueio único, design igual ao atual (troca o motor, não a cara).

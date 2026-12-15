## Paleta grafite/prata/laranja incandescente + splash logo reveal (v0.68.0-nativo, versionCode 70)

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

Aprovado pelo Flavio (2026-12-15, prévia lado a lado + logo reveal do promo): paleta 60/30/10 — grafite #23272B nos fundos, prata névoa #D8DEE3 (textos secundários/bordas), laranja incandescente #FF5E00 (brilho #FF8A1E) só em ação/destaque. Tokens em Theme.kt (LenzGrafite/LenzPrataNevoa/LenzDeepBlack; LenzBlack virou alias do grafite) + 87 cores hardcoded da UI remapeadas pra escala grafite/prata; molduras/exportação intocadas, área da foto/fullscreen/curvas e splash seguem preto profundo. Contrastes WCAG conferidos: texto/grafite 12,4:1, prata/grafite 11,1:1, prata/superfície 9,0:1, laranja/grafite 4,9:1, grafite profundo sobre laranja 5,7:1 (onPrimary trocado; branco ficava 3,1:1). Splash vira logo reveal ~1,4s: selo ƒ laranja com overshoot elástico e glow, letras de "LenzFrame" subindo em cascata, linha laranja varrendo, linha EXIF mono no fim; movimento reduzido nasce pronto sem tempo forçado. Build assembleDebug+assembleOptimized OK (1ª tentativa caiu no lintVital por SSL sem flags de proxy; 2ª com proxy do ambiente, 5m17s), debug 15.647.342 bytes SHA-256 d6c85502…7ea, otimizado 5.770.660 bytes SHA-256 4894f359…738, aapt com.flavio.exifframe.native 0.68.0/70 compile/target 37 min 26, mesma chave debug fixada — instala por cima da v0.67. CA idêntica (53:C2:8B:2C…). Sem teste físico na VM — confirmar no vivo: paleta nas telas, splash reveal e legibilidade dos textos secundários.

## Configurações: assinatura simples, sem dados, Moldura sem VIP (v0.67.0-nativo, versionCode 69)

Pedidos do Flavio (2026-12-15, print): dentro de Moldura sai o layout de perfil (avatar f/, "Sua assinatura", lápis) — fica só a linha **Assinatura** com toggle igual à de Ativar marca d'água + campo do texto da assinatura (dados preservados em ParamsPreferences, avatar.jpg intacto, legenda segue editável na aba Assinatura do editor). Bloco de dados removido das Configurações: seção "Exportação e dados" vira só **Exportação** (formato/qualidade), sem Importar dados (importação por abrir o .json no app segue no MainActivity). Selo VIP sai do cabeçalho da seção **Moldura** (funções normais dentro; VIP só nos itens internos, ex. EXIF fixo). Build assembleDebug+assembleOptimized OK (14m5s; 1ª tentativa falhou — regex de limpeza levou o aboutTitle junto, restaurado), debug 15.647.342 bytes SHA-256 7f2ceaf4…688a, otimizado 5.770.660 bytes SHA-256 723fb530…7732, aapt com.flavio.exifframe.native 0.67.0/69 compile/target 37 min 26, mesma chave debug fixada — instala por cima da v0.66. CA do proxy tinha girado (53:C2:8B:2C…) e foi substituída no JDK 21. Sem teste físico na VM — confirmar no vivo: Moldura sem VIP/perfil, toggle de assinatura e seção Exportação sem dados.

# v0.65.0 — Princípios de animação + detalhes de design (v0.65.0-nativo, versionCode 67)

## Swipe de abas sem lag (v0.66.0-nativo, versionCode 68)

Feedback Flavio (2026-12-15): lags ao passar de aba pra aba na Home. Causas: (1) cada card compunha a Preview inteira da moldura (textos, logo SVG, pílulas) quando a página entrava — 8-16 previews no meio do arrasto; (2) o contador lia `pagerState.currentPage` no corpo da Home, recompondo Home/pager inteiros a cada troca de página no meio do swipe; (3) stagger rodava também na página vizinha pré-composta; (4) elástico horizontal no pager disputava cada delta (nested scroll + pointerInput). Correções: thumbs pré-renderizadas — cada card mostra uma imagem pronta (moldura+foto+EXIF+logo desenhados uma vez em IO pelo mesmo `renderExport`, largura 440px, cache estático LRU 40 por moldura+logo, prefetch página+vizinhas só ao assentar, 4 renders em paralelo; amostra decodificada software ≤480px); contador+edição em lote isolados em `HomeCounterRow`; stagger só na 1ª página/entrada; elástico fora do pager (vertical da grade fica); fade de página e beyondViewport=1 mantidos (agora baratos). Entrega dupla: debug e **otimizado** (R8, sem debuggable, mesma chave — o debug por si só derruba FPS; medir o lag no otimizado). Build assembleDebug+assembleOptimized OK (15m28s), debug 15.680.110 bytes SHA-256 baec135f…cdcc, otimizado 5.770.660 bytes SHA-256 fcdffccf…d7b, aapt com.flavio.exifframe.native 0.66.0/68 compile/target 37 min 26, mesma chave debug fixada — instala por cima da v0.65. CA do proxy tinha girado (AF:63:46:69…) e foi substituída no JDK 21. Sem teste físico na VM — confirmar no vivo: swipe entre abas (otimizado), thumbs iguais às previews de antes (inclusive Cápsula de Vidro e assinatura), primeira abertura sem cards vazios por muito tempo.


Passe de movimento a partir das referências do Flavio (2026-12-15), sem mudar o design aprovado, a Cápsula de Vidro nem o Billing; tudo transform/alpha em `graphicsLayer` (sem blur, sem relayout), movimento reduzido do sistema respeitado em tudo. Novo `ui/theme/Motion.kt`: curvas compartilhadas (slow-out entrada, slow-in saída, slow in/out troca de estado), `staggerIn` (entrada escalonada 28 ms/item, teto 8), `originIn` (painel nasce do canto do gatilho), `rubberBand` (elástico de overscroll com resistência crescente + mola na volta) e `edgeFadeHorizontal` (fade nas bordas de esteira). Aplicado: stagger nos cards da Home (só 1ª entrada), barra de ferramentas do editor, título/cards das Configurações e botões do sucesso; origem ciente no overflow ⋯ (topo-direita), folha Salvar (borda de baixo, agora animada entrando/saindo), diálogos (centro), troca Home↔Configurações (lado da pílula) e abertura do editor; squash/stretch no `pressSpring` (encolhe mais na vertical, magnitudes de antes) com overshoot na volta; elástico no pager e grade da Home, Configurações, conteúdo da folha e barra de abas do editor; antecipação no Salvar da folha (0,97 em 80 ms antes do progresso); progresso slow-out; selo ✓ do sucesso com follow-through (passa do tamanho e assenta), partículas sobem uma vez e assentam sumindo (sem loop); UI toda ≤300 ms (folha 450→280, painel 380→260, acordeão 420→280 etc. — exceções: progresso de renderização e partículas do peak-end); tudo interruptível (`animate*AsState`/mola/`Animatable`). Detalhes: raio concêntrico (arte do card Home 16−10=6, thumb da esteira 16/14, imagem do sucesso 24−12=12), bordas translúcidas sutis no lugar de contornos duros, fade nas bordas das esteiras de molduras/filtros/ajustes/categorias/barra de abas (grade de logos não rola na horizontal — sem fade), profundidade por superfície mais clara + sombras menores (pílula/folha/overflow), traço dos ícones do editor mais pesado casando com os rótulos ExtraBold. Build assembleDebug OK (10m14s, VM reiniciou no meio e a CA girou 2× — vigente 49:66:29:A6… substituída no JDK 21), APK 15.680.110 bytes, SHA-256 d786f709…bea72, aapt com.flavio.exifframe.native 0.65.0/67 compile/target 37 min 26, mesma chave debug fixada (cert 4404b881…) — instala por cima da v0.64. Sem teste físico na VM — confirmar no vivo: stagger/elástico sem engasgo, folha Salvar entrando, sucesso assentando.


# v0.62.0 — Sucesso ao Salvar

## Grade da Home nivelada + contador no canto (v0.63.0-nativo, versionCode 65)

Feedback Flavio (print 2026-12-15): Favoritos e Clássico não estavam na mesma linha ao deslizar. Causa: só Favoritos tinha o contador "N molduras" como item da grade, empurrando a primeira fileira pra baixo. Correção: grade única pra Favoritos e todas as categorias (mesmo topo 18dp, 2 colunas, gaps 14dp), cards de moldura e Adicionar com a mesma proporção fixa 100/137 e nome em altura fixa — fileiras niveladas e simétricas em todas as abas. Contador saiu da grade e virou pílula discreta no canto esquerdo da fileira superior, na mesma altura da pílula Edição em lote à direita (mostra a contagem da aba atual, incl. favoritos salvos), sem atrapalhar a rolagem. Build assembleDebug OK (1m22s), APK 15.647.342 bytes, SHA-256 f994231c…a98f1e, aapt com.flavio.exifframe.native 0.63.0/65 compile/target 37 min 26, mesma chave debug fixada (cert 4404b881…) — instala por cima da v0.62. CA idêntica (63:07:67:81…). Sem teste físico na VM — confirmar no vivo deslizando Favoritos↔Clássico.

Salvar: renderização tela cheia (prévia emoldurada + progresso até 92%, completa só com arquivo pronto) → sucesso com prévia do arquivo salvo, ✓, Salvo na galeria, dimensões/formato/qualidade original, partículas discretas (movimento reduzido respeitado), Compartilhar laranja em destaque logo abaixo da confirmação, depois Ver na galeria / Continuar criando (seletor da próxima foto). Mesmo estado reabre sucesso sem duplicar/contar. Compartilhar direto da folha inalterado. APK 15.663.726 bytes, SHA-256 a1d7fecb…f41e, aapt 0.62.0/64, mesma chave debug. Sem teste físico na VM.

# v0.61.0 — Cápsula: centro limpo, dobra só na borda
Feedback Flavio: nossa cápsula distorcia a imagem inteira; referência = centro limpo/nítido, distorção só na borda, suave sem bandas (mesmo Desfoque 0/Refração 20/Brilho 25/Dispersão 0). Causa: v0.60 banda 0,52×H (cápsula toda) + deslocamento até 1,25×H sublinear (Refração 20 deslocava ~0,15×H no meio centro→borda). Agora: faixa 0,20×H (60% centrais bend=0 exato), perfil smoothstep^1,5 (derivada zero nas pontas, sem degrau; bend 0,06 a 0,15×H do fio, 0,78 a 0,05×H, 1 no fio), forças lineares (refração máx 0,65×H, padrão 45≈0,29×H; dispersão máx 0,11×H na faixa; desfoque máx 0,10×H), especular u²+u⁸, gradiente de brilho nas faixas 0/0,22/0,82/1 também na exportação. Padrões 0/45/35/30 (data class = fallback prefs; salvos intactos). Cache margem 0,95×H, arrasto ≤360px latest-wins intacto, sem pow no bend/especular. Mesma fórmula prévia=exportação. APK 15.614.574 bytes, SHA-256 11db49c5…06c6, aapt 0.61.0/63, mesma chave debug (4404b881…). Sem teste físico na VM.

# v0.60.0 — Lente de vidro forte
Comparação do Flavio (2026-12-15): nossa cápsula era quase só contorno; a referência tem refração de lente grossa pela cápsula inteira, com dobra/compressão nas bordas e vidro limpo. Causa: deslocamento máximo 0,33× a altura (refração 68 × 0,48) com bend pow 2,2 concentrado na bordinha. Correção (mesma fórmula prévia=exportação): refração vira curva sublinear até 1,25× a altura (padrão 84 ≈ 1,09×; valor salvo 68 ≈ 0,92× — borda de cima amostra perto da parte de baixo e vice-versa, dobrando a imagem nas faixas), banda de lente = 0,52× a altura (perfil de espessura pela cápsula toda, independente do canto), bend pow 1,25 (efeito atravessa a cápsula, não só a borda), dispersão até 0,30× (padrão 62, franja RGB visível), desfoque contido 0,12× (padrão 10, limpo não fosco), véu mínimo, especular/borda mais fortes. Padrões novos 10/84/48/62 (salvos não mudam, forças novas valem pra eles). Margem da fonte em cache 0,90→1,75× a altura pra cobrir o deslocamento novo sem clamp; arrasto intacto (mapa/borrão em cache, interativo ≤360px latest-wins — mesmo nº de amostras por tick). Build assembleDebug OK (1m36s), APK 15.614.574 bytes, SHA-256 8e659129…a0ea, aapt com.flavio.exifframe.native 0.60.0/62 compile/target 37 min 26, mesma chave debug fixada — instala por cima da v0.59. CA idêntica (2F:06:55:37…). Sem teste físico na VM — confirmar no vivo: lente visível comparando com a referência e arrasto sem delay.


# v0.59.0 — Vidro sem delay no arrasto + visual limpo
Delay ao arrastar = cada tick abortava a passada interativa antes de publicar (tocar num valor era instantâneo). Agora interativo ≤360px imediato, sem debounce e sem abortar por geração nova: publica o quadro e o canal conflated entrega o valor mais novo; refinamento ≤1080px ~90 ms após parar. Mapa fatorado (refração/dispersão/brilho reusam), borrão em cache só da região+margem. Visual limpo/nítido: desfoque 0,18, véu/especular discretos, bend pow 2,2 (centro cristalino), refração 0,48/dispersão 0,13 de borda; padrões 16/68/32/48. APK 15.629.386 bytes, SHA-256 5b8be973…f840, aapt 0.59.0/61, mesma chave da v0.58. Sem teste físico na VM.

# v0.58.0 — Cápsula de Vidro sem engasgo nos sliders
Causa: prévia v0.57 síncrona na main thread a cada tick (escalar 1080px + blur da região 1 thread + SDF/pow por pixel + spawn de Threads). Agora latest-wins fora da main (canal conflated + geração), interativo ≤540px de fonte arrastando, refinamento ≤1080px ~120 ms após parar, caches de fonte escalada/borrada/mapa de amostragem, buffer duplo, PixelBufferPool/PixelWork, box blur paralelo idêntico. Exportação intocada. APK 15.614.574 bytes, SHA-256 e4fb4f5b…f73, aapt 0.58.0/60, mesma chave da v0.57. Sem teste físico na VM.

# v0.55.0 — toque imediato, tique háptico, auditoria
Atraso ao tocar nas ferramentas de Ajustes = `combinedClickable` segurando o clique ~300 ms pelo toque duplo; toque agora é imediato (2º toque ≤350 ms zera, mesmo resultado) e a régua aplica ao pressionar. Tique háptico (`Haptics.kt`): CLOCK_TICK por marca cruzada na régua/sliders, CONFIRM ao cruzar o zero, teto ~35/s, respeita feedback tátil do sistema. Auditoria: Billing lista parcial do fluxo não tranca comprador nem apaga cache; comparar/segurar libera em cancelamento/troca de foto; troca de foto valida antes (rollback com aviso). EXIF/snapshot/fila latest-wins/Redefinir conferidos sem defeito. Assinatura debug TROCOU (chave ~/.android sumiu no restart; nova 4404b881… fixada em `debug.keystore` do projeto) — desinstalar o nativo de testes antes de instalar esta. APK 15.581.806 bytes, SHA-256 05043c1f…ac0, aapt 0.55.0/57. Sem teste físico na VM.

# v0.50.0 — presets originais + AGSL nas miniaturas dos looks
Sugestões avaliadas: licenças na fonte (RawTherapee CC BY-SA 4.0, não domínio público; Film-Luts MIT não cobre LUTs de terceiros redistribuídos) → nenhum LUT externo novo. +6 presets paramétricos originais nomes genéricos (10+6 looks). Intensidade 0–100 já existia. AGSL trilinear HaldCLUT só nas miniaturas dos looks (API 33+; CPU abaixo); prévia/exportação motor CPU exato passada única. Sem GPUImage, sem IA upscale (estacionado).

# v0.48.0 — folha Salvar sem overflow + comparar na borda
Feedback Flavio (prints): na folha Salvar, "Compartilhar foto" quebrava/saía da pílula e "JPG — qualidade máxima" truncava (FormatSelector tinha teto de 158dp). Correções: rótulo curto "Compartilhar" nos 4 idiomas (Share/Compartir/Partager; título do chooser idem), seletor de formato em largura total da folha (44dp, sem teto que trunque — texto inteiro), botões Salvar/Compartilhar iguais (weight 1) com texto em linha única (maxLines 1, sem wrap) e padding interno. Antes/depois: círculo encostado na extrema direita da folha (CenterEnd + padding end 6; toque 44dp mantido), sem vão sobrando.

# v0.47.0 — Recortar primeiro + dithering próprio
Compartilhar removido do painel do editor (só na folha Salvar); antes/depois (comparar) encostado na borda direita; Recortar vira a primeira aba da barra inferior (ordem de exibição Recortar/Moldura/Ajustes/Filtros/Cor Pro/Assinatura/Logo/Parâmetros/Molduras; enum/ordinal intactos pros rótulos editorTabs). Dithering ordenado Bayer 4×4 recriado em código próprio (sem usar arquivos .frag externos): tile repetido ~2/255 sobre véus de vidro e véu de status + ±0,5 LSB no shader AGSL do vidro — dissolve banding de gradiente, custo ~zero, sem volta do blur.

# v0.46.0 — menu moderno + folha Salvar
Overflow ⋯ painel de vidro ícone+rótulo; Salvar abre folha (prévia + formato + Salvar/Compartilhar, como aba Salvar do web); nome da moldura inteiro (fonte encolhe). Export/travas/EXIF/stats/avaliação preservados.

# v0.44.0 — editor novo (prévias aprovadas)
Foto edge-to-edge, topo X/formato/Salvar, painel sempre visível, barra inferior ícone+rótulo, régua Ajustes + cards, curvas sobre a foto (histograma/canais), filtro nome no centro + morph Tom/Cor + pad 2D, VIP/estrela discretos. Funções/travas/export/EXIF/120Hz/sem blur preservados.

# Paridade visual — nativo × app atual

Checklist do loop autônomo de paridade — rodada A (v0.19.0-nativo),
rodada B (v0.20.0-nativo: aba Moldura, toast de vidro, wordmark-imagem,
animações de destaque/folha, ícones de linha dos Ajustes + Realçar),
rodada C (v0.21.0-nativo: filtros 20 + Tom/Cor, marca d'água, recorte
endireitar/espelhar, logo mostrar/nenhum, sair sem salvar, tela cheia)
e rodada D (v0.22.0-nativo, final: Brilho/Granulado/Vinheta/Gradiente/
Nitidez, tap-hint, selo VIP sobre a prévia, cantos amarelos do recorte
+ 4:3/3:2, Parâmetros remover GPS + dados lidos, Sobre mim e
auditoria de regressão).
Referência: CSS/HTML de `~/workspace/android-apk/exif-frame/www/index.html`
(valores finais, depois de todos os overrides) + prints do Flavio
(`1000306270`–`1000306275`: os três primeiros são o nativo pré-v0.18,
os três últimos o app atual). Regra: espelhar o atual, não inventar;
funcionalidade existente não some.

Legenda: ✅ igual · 🔧 corrigido nesta rodada · ⏳ restante (próximas rodadas)

## v0.43.0 — 120 Hz, estatísticas, avaliação, lote Pro (2026-12-14)

- 🔧 120 Hz: causa = nenhum pedido de taxa alta (OriginOS segura
  em 60). `DisplayRefresh` pede maior taxa na mesma resolução
  (preferredRefreshRate + preferredDisplayModeId seamless,
  onCreate/onResume, boost ao tocar API 35+); Diagnóstico mostra
  atual/máx./pedido. Sistema pode baixar parado/economia —
  verificar no vivo com contador de Hz + arrastando.
- ✨ Estatísticas (Configurações): card "Sua edição", total +
  esta semana + barras 8 semanas, contador local (EditingStats).
- ✨ Avaliação Play pós-exportação: review-ktx, só Play install,
  ≥3 exportações, 1 tentativa/90 dias.
- ✨ Edição em lote Pro: entrada VIP na Home, sem Pro = paywall;
  multi-picker, moldura escolhida, ajustes atuais persistidos
  (filtro/ajustes/Cor Pro/logo/marca/parâmetros), sem recorte,
  EXIF por foto, progresso, falhas contadas sem parar o lote.
- 📝 Preço: até R$ 15 no lançamento (decisão anotada; produto e
  preço atuais intocados).
- 🔧 Variante `optimized` (release+R8, chave debug, mesma
  0.43.0/45) pra medir FPS real do swipe — recomendação 8 da
  revisão do Claude. APK 5.737.892 bytes (debug: 15.532.654),
  dex único 3,2 MB, assets/fontes íntegros, sem debuggable.
  `LenzFrame-nativo-otimizado.apk` em your_files; regenerar no
  README. Baseline Profile próprio exige aparelho. Sem teste
  físico na VM: instalar por cima do debug e comparar o swipe.

## v0.42.0 — vidro sem blur (2026-12-14)

- 🔧 Decisão do Flavio: FPS melhorou na v0.41, mas o blur da
  pílula sumia/aparecia repentino (degradação no swipe) e fazia
  downgrade do visual. Remover blur de tudo, manter cor/design/
  bordas, app com fôlego pra vários aparelhos.
- 🔧 `glassBackdrop` (Haze) → `glassSurface`: véu translúcido
  simples nas MESMAS cores/alphas (pílula 0xB81C1C1E .72, barra
  0xB01E1E22 .69, toast/dica 0xD11C1C1E .82, folha 0xF016161A
  .94); botões do topo (branco 8% CSS) no piso .62 (era .55 —
  sem blur, .55 sobre branco dava ~4,4:1; .62 ≈ 5,1:1).
  `glassBorder` intocado (cores das bordas iguais), sombra e
  rim AGSL (`liquidGlass` + warmup) mantidos — baratos, só na
  área da superfície. Desvanecer de página mantido.
- 🔧 Véu de status: só gradiente preto .6→0 (inset+10), sem
  máscara/blur. Sem fonte amostrada, sem estado de degradação,
  sem callback de rolagem do pager.
- 🔧 Dependência `dev.chrisbanes.haze:haze:1.6.10` removida;
  −192 linhas nos 6 arquivos tocados (Glass.kt 536→409).
  Contraste texto branco sobre branco: pílula 6,8:1 (segmento
  ativo 5,3:1), barra 5,9:1, toast/dica 9,6:1, folha 15,5:1,
  botões do topo 5,1:1.
- Build assembleDebug OK (12m25s; 1ª tentativa interrompida por
  restart do runtime, refeita), APK 15.466.378 bytes
  (−121.510 vs v0.41), SHA-256 0c32a76a…f6fdd, aapt
  com.flavio.exifframe.native 0.42.0/44, compile/target 37,
  min 26. CA idêntica (03:F4:8B:28…). Sem teste físico na VM:
  conferir no vivo pílula sobre faixa branca, swipe sem pop de
  blur, editor (barra/folha/botões/toast) e véu do relógio.

## v0.41.0 — FPS do swipe, revisão do Claude (2026-12-14)

- 🔧 Causa provável (Claude): blur Haze da pílula/véu refazendo a
  cada quadro do swipe a 120 Hz + AGSL + clips dos cards; fade
  sozinho mascara e pode piorar sem ModulateAlpha. Resumo em
  `revisao-claude-fps.md`; API conferida no AAR 1.6.10 via javap
  (inputScale/blurEnabled/mask/fallbackTint disponíveis).
- 🔧 inputScale Fixed(0,66) em todas as superfícies de vidro
  (~44% dos pixels no passe de blur, sem diferença visual).
- 🔧 Degradação durante o swipe: pager isScrollInProgress ->
  GlassBackdrop.updateDegraded (HazeState.blurEnabled off, scrim com
  fallbackTint) + véu extra +0,16 animado 180ms lido na fase de
  desenho; reset ao trocar destino/abrir editor. Véu de status
  não ganha retângulo (gradiente segura).
- 🔧 Véu de status: máscara brush (branco->transparente, 55%)
  em vez de HazeProgressive.
- 🔧 Fonte Haze só no pager na Home (wordmark/abas fixos fora da
  amostragem); Configurações mantém tela toda como fonte.
- 🔧 Card sem clip externo (fundo+borda já têm forma; único clip
  é a arte interna). Card já era borda sem sombra e a grade já
  tinha key/contentType.
- 🔧 Warmup do AGSL na abertura (Dispatchers.Default, desenho
  4x4 descartável); shader segue remember por superfície.
- 🔧 Desvanecer (ideia do Flavio): página alpha 1->0,75 e escala
  1->0,97 pelo offset, lidos no graphicsLayer com
  ModulateAlpha; desligado com movimento reduzido.
- ⏳ Release/Baseline Profile: ganho real, exige assinatura —
  só nota, fora do escopo. Sem medição de FPS na VM: conferir
  fluidez e o desvanecer no vivo.

## v0.40.0 — Favoritos vazio, swipe, título do editor (2026-12-14)

- 🔧 Favoritos vazio igual ao web (feedback: sem texto ali): removidos
  o texto "Toque na estrela…" (no web ele fica ABAIXO da grade; no
  nativo tinha subido pra cima do card) e o rodapé "Mais modelos"
  de Favoritos (no web só entra nas categorias). Vazio = só o card
  Adicionar, com padding-top 18 da .home-page igual às categorias;
  contador sem padding-top duplicado.
- 🔧 Engasgo/FPS no swipe lateral: causas (1) currentPage mudava no
  meio do arrasto e disparava prefetch/decode+putAll, recompondo a
  Home durante o swipe; (2) fileira de abas lia pagerState na
  composição da Home inteira; (3) amostras ARGB_8888 até 700px com
  upload CPU->GPU por quadro; (4) LRU de 10 evictava amostras das
  vizinhas e re-decodificava ao voltar; (5) véu de status full-width
  inset+30 com blur Haze a cada quadro. Correções: prefetch só na
  página assentada (settledPage), fileira isolada (HomeTabRow lê o
  pager sozinha), amostras HARDWARE com teto 560px, LRU 24,
  contentType nos cards, véu inset+10. Sem medição em aparelho:
  conferir fluidez no vivo.
- 🔧 Título do editor desfocado: véu era inset+30 e cobria o título
  (web body::before = inset+10, máscara 55%). Véu agora inset+10
  progressivo; cabeçalho na geometria .lf-top (6+safe-area/8,
  botões 42); prévia com viés vertical 0,12 (foto limitada pela
  largura sobrava respiro embaixo); barra de ações no espaço do web
  (margin-top 10 + 68 + padding-bottom 28).
- Build assembleDebug OK (10m51s); APK 15.587.888 bytes,
  SHA-256 a0e81d8a…a781, aapt 0.40.0-nativo/42, compile/target 37,
  min 26. CA do proxy girada (03:F4:8B:28…) substituída no JDK 21.
  Sem teste físico na VM.

## v0.39.0 — latência da prévia + fonte EXIF (2026-12-14)

- 🔧 Latência (feedback: filtro/curvas/granulado com atraso, não ao vivo).
  Causas: (1) debounce delay(40) na prévia de pixels — arrastando slider/curva,
  cada tick cancelava o anterior e nada aparecia até pausar; (2) mutex em fila:
  passes obsoletos rodavam antes do atual; (3) recorte/rotação delay(16) igual;
  (4) thumbs Cor Pro regeneravam a cada tick competindo CPU; (5) threads novas
  por faixa a cada passe; (6) LUTs HSL/split refeitas a cada passe; (7) grão
  com 4 hashes Double por pixel. Correções: canal conflated latest-wins (só o
  estado mais novo roda, obsoleto aborta cooperativamente por geração), passe
  interativo imediato ≤720px (grão Float, <1 nível) + refinamento exato ~90ms
  após parar na resolução da tela, pool fixo de 4 threads compartilhado, LUTs
  HSL/split em cache, grão com lattice pré-computada por faixa (exportação
  exata Double intacta), thumbs Cor Pro esperam 250ms. Matriz pura (filtro/
  ajuste sem efeito de pixel) já era GPU ao vivo. Esperado: atualização visível
  em ~1–2 frames durante o arrasto; sem fila/backlog.
- 🔧 Fonte EXIF (Padrão/Mono/Serifada/Sistema + itálico/sublinhado) não aplicava:
  AutoFitText passava TextStyle.Default, anulando a herança — prévia ficava na
  fonte do sistema sem estilo; exportação tinha overrides serifada (Editorial,
  Minimal Branco) após a escolha. Agora resolução central (AutoFitText +
  applyExifFontStyle) nas 31 molduras, prévia e exportação, ao vivo; Padrão
  preserva o desenho (Manrope/Oxanium/serifada/mono) e decorativos (Cover,
  manuscrita, selo ƒ, wordmark) não mudam. Tela cheia/esteira ganharam o estilo.
- Sem teste físico nesta rodada; conferir no vivo: arrastar curvas/granulado/
  filtro (resposta imediata), trocar fonte EXIF em molduras variadas e exportar.

## v0.38.0 — esteira/estrela/granulado/Android 17 (2026-12-14)

- 🔧 Esteira Molduras: causa era preview width(92dp) espremido na caixa 76dp (faixa cortada). Valores web: gap 10, padding 2×4, card 92, thumb 92×76 raio 14, borda 2 sempre (transparente/accent), interno 88×72 #232323 raio 12, rótulo 11.5/600 lh1.3, VIP a 5. Cartão inteiro contain centrado (desvio deliberado do cover web p/ faixa visível), bitmap 256→384px.
- 🔧 Estrela favorito: glifo texto ★ desalinhava (baseline); vetor do SVG web 18dp centrado no círculo 36dp, translateY(-1px) óptico, contorno 2 / preenchida+1.5.
- ✅/🔧 Granulado: algoritmo/curva linear amp=(amt/100)*44/mono/tamanho/rugosidade/ordem/reset já idênticos ao web; corrigidos seed sem token de foto (agora Uri|grain|amt|size|rough), Float→Double e round-half-even (Uint8ClampedArray). Grão decorativo das thumbs Cor Pro portado (overlay, alpha min(.55,grain/100*.7), mulberry32 92×72).
- 🔧 Android 17: compile/target 37, minSdk 26, predictive back explícito, configChanges expandido; edge-to-edge/picker/16KB já ok. Bloqueio toolchain: AGP 8.13 não suporta oficialmente API 37 (pede AGP 9.1.1+/Gradle 9.3.1+/Kotlin 2.2.10+); suppressUnsupportedCompileSdk=37,37.0. Build OK com symlink platforms/android-37.0.
- Build assembleDebug OK (8m40s), APK 15.571.504 bytes sha256 903f8766…, aapt: 0.38.0/40, compile/target 37, min 26. CA proxy girada 97:9E:4C:0A substituída no JDK21. Sem teste físico.

## v0.37.0 — auditoria profunda final (2026-12-14)

- [x] P1: race da prévia serializada (sem recycle-under-use);
  exportação com snapshot imutável + dirtyKey do clique + bloqueio
  de voltar/trocar foto; importação com cap 10 MB + avatar cap.
- [x] P2: rememberSaveable (destino/foto/moldura/aba); EXIF fixo
  Priorizar (real vence sem ele) + import; modal Remover Cor Pro e
  exportar; backup exclui Pro/dev + gate de pacote no dev-unlock;
  acessibilidade núcleo (switch/tabs/alvos 48/descrições); thumbs
  Cor Pro crop-then-scale com OOM tratado.
- [x] P3: i18n de erros/share, contraste, share reusa exportação,
  nome com millis, paywall conectando, GPS 0,0 oculto, aba Cover
  oculta redireciona, estimativa de amostra com cartão, import
  marca d'água/logo/fixPriority, fallback AGSL, avatar limitado.
- Build assembleDebug OK (offline); APK 15.571.464 bytes,
  SHA-256 c39abc28…480e6, aapt versionCode 39 / 0.37.0-nativo.
- Restante honesto: confirmação no aparelho, compra real só no
  pacote oficial, ponte de dados (botão no app atual), aparelho
  fraco, release/R8 com a chave, a11y fina (curvas/HSV/recorte
  por gestos sem alternativa completa).

## v0.36.0 — folha de cor v86 completa + row3 + movimento (2026-12-14)

- [x] Folha de cor v86 (#v85ColorSheet): mini-prévia ao vivo
  104×70 da foto emoldurada (cover), rótulo "Prévia ao vivo",
  chip 30 + hex 96×34 mono ao lado, sugestões V85_SUGG (16) em
  fileira rolável 36 (ativa borda laranja + anel), aplicação AO
  VIVO nas barras/hex/sugestões (split toning e marca d'água),
  Cancelar/✕/fora restaura a cor original, Definir só fecha;
  títulos "Cor das sombras/realces/marca d'água" e ✕ 32 como lá.
  Gatilho do split virou círculo puro .v85-split-trig (sem ✎).
- [x] Assinatura .row3: Cor do texto (dot 26 + hex), Sombra e
  Repetir (mosaico) como gatilhos .v85-field-trig 48 abrindo
  folha de cor/dropdown v85 (.v85-opt 48, selecionada
  accent-soft + ✓); grade 1fr/1fr/auto, ≤420dp 1fr/1fr com o
  terceiro campo na linha seguinte. Amostras/botões de escolha
  antigos removidos. Auditoria fresca: formato de exportação
  saiu do menu Material pra mesma folha dropdown ("Formato",
  "PNG — sem perda"); press .93/.94 em posbtn/alinhamento.
- [x] Sem ripple em lugar nenhum (LocalRippleConfiguration nulo;
  feedback é a mola :active, como o web) e movimento reduzido
  respeitado (ANIMATOR/TRANSITION_ANIMATION_SCALE=0, o
  "Remover animações"): pressSpring/panelIn/toggle/toast/folha/
  acordeão/pílulas/abas/splash (sem tempo mínimo) e rolagens
  programáticas (pager/abas/esteira) saltam direto.
- Restante honesto: compra real só no pacote oficial, ponte de
  dados, aparelho fraco, release/R8 (chave), confirmação no
  aparelho (mini-prévia ao vivo e row3 em tela estreita).

## v0.35.0 — densidade das abas + acordeão + folha de cor (2026-12-14)

Fila do PARIDADE (itens 5–9, 11, 13, 14 e resto do 15) contra os
valores finais de `www/index.html`:
- [x] Assinatura/Parâmetros: `.section-title` final (13/600
  ls .08em maiúsculas muted, margem 18/10) nos títulos internos
  (antes ExtraBold branco); `.lf-sec-head` margem 2/8; campos
  13/700 margem 6 (`.p-label` 13.5/600 margem 7 mantido), input
  padding 12/borda --line2; grade de parâmetros gap horizontal 14;
  `.exif-box` line-height 1.9; marca d'água Tamanho/Opacidade em
  `.row2` lado a lado com output mono; `.posbtn` fundo surface3.
- [x] Ajustes/Filtros: cabeçalho margem 2/8, Redefinir min-height
  34, valor lh 1, selo Desligado dourado (.lf-off-tag), rótulo da
  esteira 10.5 lh 1.15 com quebra; categorias padding 6/2/10
  min-height 34 inativa muted; `.lf-belt-pill-filt` padding 10/8
  (Molduras/Filtros) vs 8/6/6 (Ajustes); rótulo filtro lh 1.3.
- [x] Cor Pro: `.pro-head` 16 ls -.01em margem 2/4, sub-abas
  padding 8/4, presets padding 4/2/8 gap 10 rótulo lh 1.3
  #bdbdbd, curvas wrap surface/raio 20/padding 10 + canvas 190,
  HSL dots padding 4/2/6 gap 8, split padding vertical 8,
  swatches 26 gap 6, hex mono 11.5, recuos 20→16 (conteúdo da
  folha), slider `.field` margem inferior 12, reset margem-topo
  20 fonte 15/600, dicas lh 1.55.
- [x] Folha de cor v86 (#v85ColorSheet): altura 66vh, fundo
  rgba(28,28,30,.78), raio 26, padding 10/18/18, grab 38×4.5,
  título 16.5, chip 44, hex mono 15, rótulos 13/600 margem 5
  output mono 12.5, barras `.v85-range` (trilho 4 + bolinha 22),
  botões 46 raio 14 fonte 14.5/800 primário texto branco.
  Segunda passada das auditorias: `.fx-panel` raio 20 padding
  12/12/4 título 800, sliders de painel `.field` (mb 6+12),
  dica `.lf-adj-hint` nos Ajustes, ferramenta 68 rótulo 10,
  inset de formulário 18, posbtn raio 12, anéis HSL/split,
  curva pad 8 pontos 4/5.5, belt-pill final 8/6/6 em todas.
- [x] Recortar: ícones de proporção do PE_CROPS (20, stroke 1.8,
  Livre tracejado) + chip ~62, valor Endireitar 19/700 branco
  gap 12, rótulo 12.5 #e8e8e8, Centralizar largura total 56
  (Redefinir/zoom do nativo na linha seguinte), botões #cfcfcf
  padding 13 com quebra, press .94, dica 12 #8a8a8a lh 1.5,
  slider na cascata final (bolinha branca 22, trilho 4 surface3).
- [x] Acordeão Configurações animado (.pf-body/.pf-arrow): abrir
  420ms / fechar 300ms cubic-bezier(.32,.72,.24,1), interno
  fade+translateY(-6dp) 340ms delay 60 (saída 180ms), seta gira
  nos mesmos tempos, gap título→VIP 10.
- [x] Toast 92vw: max-width 92vw, subida 20px, easing
  cubic-bezier(.32,.72,.24,1) .25s; lfPanelIn easing corrigido
  pra --lf-ease cubic-bezier(.22,1,.36,1).
- Build assembleDebug OK (CA 72:2C:8C:EA idêntica); APK
  15.987.426 bytes, SHA-256 2fa88a1f…246187, aapt
  com.flavio.exifframe.native versionCode 37 / 0.35.0-nativo.
  Sem teste em aparelho físico na VM. Restante honesto: press/
  ripple em linhas do acordeão e chips (web sem ripple), reduced
  motion, compra real só no pacote oficial, ponte de dados,
  aparelho fraco, release/R8 (chave).

## v0.34.0 — performance estrutural (2026-12-14)

- [x] Prévia por pixel em teto de exibição: passada processada
  limitada à largura da tela em px (antes até 2048 mesmo com a
  prévia exibida ~1080); exportação em resolução cheia intocada.
- [x] Buffer duplo reutilizável da prévia processada (alterna dois
  bitmaps; sem alocar/reciclar cópia a cada tick de slider; o
  bitmap exibido nunca é mutado).
- [x] `PixelBufferPool` (data/photo): IntArray/FloatArray
  reutilizáveis best-fit sincronizados pros motores por pixel
  (CorProEngine, AdjustFx, Enhance, HaldClut); retenção com tetos
  (8 MB/buffer, 32 MB total; buffer gigante de exportação nunca
  retido), `clear()` ao carregar foto e antes de exportar.
  Matemática idêntica; saída da exportação inalterada.
- [x] Animação lida fora da composição: folha/espaçador da prévia/
  toast/destaque das abas do editor e pílula inferior/toggle/
  pressSpring leem `State` em layout/draw (offset/layout/
  graphicsLayer) — mola não recompõe fileiras/pílula por quadro.
- [x] Cache de paths SVG: `Path`/estilo/transform/bounds/gradiente
  parseados uma vez por forma/logo (documentos em LRU 64
  sincronizado); `Paint` ThreadLocal; sem re-parse por desenho.
- [x] Alocações de desenho removidas: brush do véu de status e
  fallback do vidro memoizados, Stroke tracejado do card Adicionar.
- Auditoria lado a lado (15 itens vs CSS final) — corrigidos
  nesta rodada os de severidade alta/média: (1) Molduras sem
  filtro de categoria/estrela, esteira única ordem da Home +
  dica; (2) Cor Pro trancada vira prévia alpha .55 com toque →
  paywall + nota no cabeçalho; (3) `LenzSlider` nos 3 sabores do
  CSS (Ajustes 27/6, genérico 22/4, Recortar 22 laranja/3) nos
  12 usos, sem steps no Recortar; (4) Logo em grade fluindo na
  folha, sem botão "Nenhum logo"/sliders, anel no selecionado;
  (10) Home topo 40/aba 36/contador só Favoritos/vazio à
  esquerda; (12) paywall benefícios com negrito, status em caixa
  acima do botão, "Tentar de novo", subtítulo fixo; (15 parte)
  exit translúcido/pílulas, splash fade-in, import sem
  AlertDialog Material. Fila próxima: itens 5–9, 11, 13, 14 e
  resto do 15 (densidade Assinatura/Parâmetros/Ajustes/Filtros/
  Cor Pro, acordeão animado, folha de cor v86, Recortar, toast).
- Build assembleDebug OK (CA 72:2C:8C:EA idêntica); APK
  15.667.828 bytes, SHA-256 d56f3871…12e912c4, aapt
  com.flavio.exifframe.native versionCode 36 / 0.34.0-nativo.
  Sem teste em aparelho físico na VM. Restante: release/R8/
  Baseline Profile (chave, fora de escopo), compra real só no
  pacote oficial, ponte de dados, aparelho fraco.

## v0.33.0 — larguras web em tela larga + auditoria profunda (2026-12-14)

Larguras máximas do CSS final traduzidas (celular não muda):
`.layout`/`#view-editor.active` máx. 600 (640 em janela ≥700,
medido na janela como o @media, não na tela) centrados em
Home/Configurações/editor+botões do topo (`webLayoutWidth`);
`.lf-sheet` máx. 680 centrada; `.pro-sheet` máx. 430;
`.v85-sheet` (cor) máx. 560; exit/unsaved máx. 400.

Auditoria lado a lado (Home cards, Configurações, paywall, abas
do editor × www/index.html final) — corrigidos:
- [x] Exit: AlertDialog Material → card .exit-card (400, raio 24,
  título 18, corpo 13.5 muted, Cancelar/Sair laranja lado a lado).
- [x] Configurações: cards/grupo no token final (raio 20,
  --surface, borda branco 8%; antes #101010/#232323/18), fundo
  --bg2 #000, subtítulo de seção 13/600 ls .08em muted, fio
  #1e1e1e + padding 2/16/16 no corpo do acordeão.
- [x] Paywall: sem drag handle Material, ✕ 36 (.pro-x), padding-top,
  subtítulo #B3ACA0, "pagamento único" 13.5 #B5B5B5, respiro
  antes de Restaurar. Folha de cor: sem handle, raio 24, fundo
  rgba(28,28,30), grabber 38×4.5, título 16.5.
- [x] Cabeçalho da folha na geometria final: ferramentas em 20,
  abas em 66 (gap 5, desfazer/refazer 32×34, compartilhar/✕ 36,
  Redefinir 11.5 padding 8), borda topo 14%, conteúdo padding-top 10.
- [x] Home: aba inativa --muted #A1A1A6 (override final), grade
  respiro topo 18 / fim ~110. Unsaved: botões pill, título 700.

Performance:
- [x] Startup: pré-carga das Manrope fora da main (init no
  onCreate não carrega mais 4 TTFs antes da 1ª tela).
- [x] Swipe Home: decode das amostras página+vizinhas em paralelo
  (antes serializado num thread de IO).
- [x] Slider: editSnapshot/currentEditState/dirtyKey com remember
  (hash da máscara do pincel não recalcula a cada recomposição);
  strings (uiStrings/round*) cacheadas por idioma; AutoFitText
  com medição memoizada; saves de logo/parâmetros com debounce.
- [x] Vidro: shader topOnly só nos 30% superiores da folha,
  blur da folha 26→14 (véu 94%), brush da borda memoizado.
- ⏳ Perf estrutural restante (auditoria): build release/R8/
  Baseline Profile (exige chave — fora desta rodada), prévia
  por pixel em teto de exibição + buffers reutilizáveis,
  animação lida fora da composição, cache de paths SVG.

Restante/fila: confirmação no aparelho (tela larga/paisagem,
exit, paywall ✕), compra real só no pacote oficial, ponte de
dados, aparelho fraco. Build assembleDebug OK (CA 72:2C:8C:EA
idêntica); APK 15.926.380 bytes, SHA-256 8405f761…0d9a3,
aapt com.flavio.exifframe.native versionCode 35 / 0.33.0-nativo.
Sem teste em aparelho físico na VM.

## v0.32.0 — abas do editor alinhadas + auditoria P2/P3 (2026-12-14)

Abas da folha (`.lf-tabs`, CSS final linhas 1282–1289 + `.vip-badge`
linha 587 de www/index.html): cápsula branco 7%, borda 8% 1px,
raio 999, padding 4 (+borda = 5 até o conteúdo no Compose),
margem-topo 2, lateral 14 da folha; fileira gap 2; aba altura
38 exata (antes padding vertical 10 + line-height do Material
passava de 38 e o thumb de 38 desalinhava), padding 0 14,
fonte 12.5/700 line-height 15 sem font-padding, muted #A1A1A6/
branco, gap 5; selo VIP dourado #E8B34B 10/800 ls .18em
padding 4/7/3 raio 3 line-height 12 dentro da aba; thumb branco
16% + fio interno 25% deslizando; rolagem margem 8/respiro 14
por dentro da janela (aba inteira + selo visíveis), 2ª tentativa
se o toque cancelar a animação, respiro no fim pra Recortar;
FixedFontScale (CSS é px fixo — fontScale grande cortava o selo).
Auditadas as 9 abas (Moldura/Ajustes/Filtros/Cor Pro+VIP/
Assinatura/Logo/Parâmetros/Molduras/Recortar; Cover esconde
Logo/Parâmetros como lá).

Auditoria P2/P3 — corrigidos:
- [x] Insets completos: barra de ações/folha (union IME+nav, sem
  somar), respiros Home/Configurações +nav, paywall +nav, laterais
  safeDrawing (cutout/paisagem), topo safeDrawing (cutout).
- [x] Import recarrega estado velho: ImportRevision (favoritos/
  logo Home, perfil/avatar/logo Configurações, editor aberto) +
  import fora da main thread (compartilhar e Configurações).
- [x] Voltar nas Configurações → Home; na Home, confirmação de
  saída (hierarquia do atual).
- [x] Undo corrida: alvo de histórico por snapshot (flag presa
  engolia edição), edição no debounce entra antes de desfazer,
  refazer invalidado por edição pendente, botão acende com
  pendente, linha de base na pilha desde a abertura (editar nos
  primeiros 450ms não perde o estado inicial).
- [x] Cor Pro não ressuscita após Redefinir: resetEpoch avisa a aba
  (padrão intencional) + clear() com commit.
- [x] Bitmaps fora da main: recorte/rotação da prévia (Default,
  identidade síncrona), avatar (decode+picker), import.
- [x] Cache de amostras: LRU por acesso, trava só no mapa (decode
  paralelo), estado só página+vizinhas, falha não repete.
- [x] Scroll aninhado: Parâmetros/Assinatura sem rolagem/teto
  próprios — rolagem única da folha.
- [x] Toolbar FR/ES: Redefinir flexível com reticências, formato
  máx. 158 (CSS 118+padding/chev), rótulos da barra com reticências.
- [x] Paywall rolável (fonte grande/paisagem não corta botão/legal).
- [x] Billing: reconecta/reconcilia no resume (já havia) + guarda
  de conexão em andamento + Restaurar aguarda a conexão.

Restante/fila próxima rodada:
- ⏳ Confirmação no aparelho (sem teste físico na VM): abas com
  selo, insets com 3 botões/paisagem, voltar, undo rápido.
- ⏳ Folha máx. 680px centrada em tela larga (CSS) × largura total.
- ⏳ Compra real só no pacote oficial; ponte de dados aguarda
  botão no app atual; teste em aparelho fraco.
- Build assembleDebug OK (CA 72:2C:8C:EA idêntica, sem rotação);
  APK 15.477.727 bytes, aapt com.flavio.exifframe.native
  versionCode 34 / 0.32.0-nativo.

## v0.31.0 — paridade lado a lado + desempenho (feedback Flavio 2026-12-14)

Valores extraídos do CSS final de `www/index.html` (reciclados):

| Superfície | HTML (referência) | Nativo v0.30 | v0.31 |
|---|---|---|---|
| Pílula fundo | rgba(28,28,30,.55) blur20 sat180% | véu piso .62 | piso .55 (exato) |
| Pílula borda/sombra | branco .16 / 0 8 24 .35 | .14 / elev.12 | mantido, rim shader −30% |
| Destaque pílula | branco .20, inset 0 1px .4 | vidro claro+rim | rim mais sutil |
| Barra editor | rgba(30,30,34,.52) blur22 | piso .62 | piso .55 |
| Véu status | gradiente .6→0, blur14, máscara 55%, inset+10 | inset+10, gradiente .55/.25, tint preto | inset+30, .6→.28→.08→0, tint transparente (sem linha dura) |
| Folha | padding conteúdo 10/2/14, laterais 14 | sem padding lateral, scroll herdado entre abas | scroll reseta por aba (abas já têm padding 16 interno; não duplicar) (título não corta) |
| Pager Home | scroll-snap, páginas prontas | beyondViewport=0, decode só aba atual | beyond=1 + prefetch amostras vizinhas em IO |

- [x] Folha: título não fica cortado sob a cápsula de abas.
- [x] Véu status sem borda reta mais preta que o fundo.
- [x] Swipe categorias: página vizinha pré-composta + amostras pré-decodificadas.
- [x] Pílula/vidros com contraste do HTML (mais suave).
- [x] Autoauditoria (direção permanente do Flavio): flush do debounce
  ao sair, snapshot de opções na exportação, dev-unlock travado no
  pacote .native, splash/véu consomem toque, pílula soma inset de
  navegação, folha com imePadding. Restantes P2/P3 listados no
  relatório da rodada (insets completos, import recarregar estado,
  voltar nas Configurações, undo corrida, etc.).

## v0.30.0 — vidro líquido na GPU (feedback Flavio 2026-12-14)

- [x] Removido o gradiente branco sobre a superfície (aspecto
  "PNG esbranquiçado" da v0.29): reflexo agora é shader AGSL
  (API 33+) por pixel — SDF da borda arredondada, especular no
  topo, rim fresnel, contra-luz inferior, sombra interna de
  espessura e franja cromática sutil; centro limpo, shader antes
  do conteúdo.
- [x] Véu mais escuro (piso .62; pílula .72, barra .69): contraste
  do texto branco sobre faixa branca ≥ 4,5:1, desfoque visível.
- [x] Segmento ativo da pílula: vidro mais claro com rim, sem
  gradiente branco chapado.
- [x] Superfícies: pílula, barra do editor, borda superior da
  folha, toast, dica, botões do topo. Fallback < API 33: fio
  superior + borda em gradiente.

## v0.29.0 — abas sincronizadas + grade única (feedback Flavio 2026-12-14)

- [x] Fileira de abas acompanha o arrasto do pager (posição contínua
  interpola centros medidos; toque na aba também rola a fileira).
- [x] Categorias na mesma grade 2 colunas de Favoritos (padrão único,
  pedido do Flavio — substitui a coluna única .tpl-grid).
- [x] Rodapé "Mais modelos em breve ❤️" só texto, sem caixa, em
  todas as grades.
- [x] Prévia ao vivo em todos os controles da aba Moldura
  (FrameOptionsStore como estado snapshot).
- [x] Vidro com sombra + reflexo superior + borda em gradiente
  (pílula/barra/folha/toast/dica), contraste do HTML.
- [x] Configurações unificadas: 11 seções → 5 grupos.
- [x] Otimização: fontes sob demanda, debounce de persistência,
  remember nas seções, guardas de escrita de estado.

## v0.28.0 — desfoque do vidro via Haze (revisão com o Claude)

- 🔧 Pílula/véu da barra de status continuavam sem desfoque no
  aparelho (v0.27): causa provável cópia desfocada
  vazia/desalinhada/recortada no código próprio, não o véu.
  Backdrop blur trocado pra biblioteca **Haze 1.6.10**
  (`hazeSource`/`hazeEffect`, API conferida no AAR; 2.x pede
  Kotlin 2.4, 1.7.2 puxa deps que o proxy recusa). Véu piso
  0,45; saturação guardada (Haze 1.6 sem colorFilter). Mesmo
  mecanismo em pílula, folha, barra, toast/dica, botões do topo
  e véu da barra de status. Detalhes em `revisao-claude-blur.md`.
  ⏳ Confirmação visual no vivo do Flavio.

## v0.27.0 — feedback de aparelho (prints Configurações + Filtros)

- 🔧 Pílula sem desfoque aparente: véu piso 0,82 escondia o blur;
  piso 0,60 + raio ×1,6. Véu da barra de status (body::before)
  em Home/Configurações/editor, conteúdo rolando por baixo.
- 🔧 Configurações: toggle+rótulo da assinatura, cadeado/VIP à
  direita/brilho radial no card Pro, fundos #101010, "Idioma".
- 🔧 Folha do editor densa: grabber 16, espaçadores 2/8, slider
  Ajustes 30dp — Filtros cabe inteiro sem rolar.

## Tokens globais

- ✅ Cores `:root`: bg `#0A0A0A`, surface `#161616`, surface2 `#1C1C1E`,
  surface3 `#2A2A2E`, texto `#F5F5F5`, muted `#A1A1A6`, muted2 `#6E6E73`,
  accent `#FF7A00`, accent-hi `#FF8A2A`, dourado `#E8B34B`, linha branco 8%.
- ✅ Manrope na interface, IBM Plex Mono nos dados técnicos.
- 🔧 Interruptor (`.toggle`): 48×28, trilho surface3 → laranja, bolinha
  branca 22 (o nativo usava o Switch do Material, bolinha preta).
- 🔧 Campo de texto: fundo surface2, borda `--line`, raio 12, altura 48,
  padding 14, fonte 16, foco laranja (o nativo usava OutlinedTextField
  com rótulo flutuante e raio 14).
- 🔧 Toast de vidro (`.toast`: pílula `rgba(28,28,30,.82)`, borda branco
  12%, a 100px do fundo, sobe com fade, 2,6s) — substituiu o Snackbar
  do Material no editor (rodada B).
- 🔧 Wordmark-imagem (mesmo PNG do atual, `.home-wordmark` 23px /
  `.splash-wordmark` 28px) na Home e na splash; ƒ do selo em SVG
  (path do `.splash-seal`) (rodada B).
- 🔧 Animações: destaque da pílula inferior e das abas do editor
  deslizando com mola, folha subindo/descendo, grabber arrastável
  expandindo pra 80dvh (rodada B). 🔧 Mola de toque (scale
  .86–.92, `Modifier.pressSpring` em `ui/theme/Components.kt`,
  só observa o toque sem consumir — clique/acessibilidade intactos)
  nos cards/estrela/abas da Home, pílula inferior, barra de ações,
  abas da folha, esteiras (molduras/filtros/ajustes/logo/Cor Pro),
  linhas das Configurações e botões do paywall. ⏳ Restante:
  `lfPanelIn` nas seções.

## Splash (`.splash`)

- ✅ Preto, selo branco 54 com ƒ escuro, wordmark, linha EXIF mono 11px
  ls .18em `#999` com ponto `#F5820B`, ~1,4s + fade 250ms.
- 🔧 Wordmark-imagem e ƒ do selo em SVG (altura 31) (rodada B).

## Home

- 🔧 **Estrutura**: no atual só **Favoritos** é grade de 2 colunas; as
  outras 8 categorias são **coluna única de cards grandes**
  (`.tpl-grid` flex column, gap 34, card transparente, prévia largura
  total raio 20, nome 14/600 `#EEE` embaixo). O nativo usava a grade de
  Favoritos em todas as abas.
- 🔧 **Pager**: `.home-pager` com scroll-snap — deslizar troca de
  categoria e a aba acompanha. Nativo só trocava tocando no nome.
- 🔧 Contador "N molduras" (`.fav-count` 13.5/600 `#8A8A8A`) só em
  Favoritos; nas categorias a lista começa direto.
- 🔧 Topo: `.home-top` padding 10/6, wordmark 23px; abas `.home-tabs`
  padding 10/14, gap 22, fio `--line`, aba 16/600 `#8A8A8A` → branca
  (ativa não é mais bold que as outras no CSS final).
- 🔧 Card Favoritos: estrela 36 (era 38) com borda 1.5 branco 40%
  (`.fav-btn`), selo VIP padding 4/7/3, nome com padding-bottom 2.
- ✅ Card Favoritos: surface, borda `#262626`, raio 16, padding 10,
  arte 4/5 centrada raio 10, nome 13/600; estrela favoritada laranja
  cheia; card Adicionar tracejado `#333` raio 16, "+" laranja em
  círculo `#1A1A1A` 44, rótulo 13/600.
- ✅ Pílula inferior `.home-pill` (vidro, destaque branco 20% deslizando).
- 🔧 Amostras próprias: as 31 molduras têm arquivo próprio em
  `assets/samples/<id>.jpg` (as 11 que reutilizavam foto vizinha +
  Capsule ganharam variantes derivadas do pool — corte/flip/grade,
  700px, JPEG q80; originais mantidos).
- 🔧 Rodapé "Mais modelos em breve ♥️" (`.home-more-models`,
  4 idiomas) no fim de Favoritos e das categorias (v0.25).

## Editor — folha fechada

- 🔧 Prévia encosta nas bordas (fechada) e ganha margem 16 com a folha
  aberta, como nos prints; cantos da prévia.
- ✅ Barra `.lf-actionbar`: vidro `rgba(30,30,34,.52)`, raio 999,
  padding 8, itens ícone 23 + rótulo 10.5/700, Salvar branco `#F6F6F8`
  texto `#101013` 14/800 com download 19.
- 🔧 Toque na foto abre tela cheia (`.fs-modal`, ✕/toque fecha) e sair
  com alterações pede confirmação (`.lf-unsaved`: Continuar editando /
  Sair sem salvar; hierarquia do voltar igual à de lá — folha expandida
  recolhe, folha aberta fecha, depois confirma). Linha de base ao abrir
  a foto e após salvar (rodada C).
- 🔧 Selo VIP sobre a prévia no formato do atual (`.vip-badge`
  dourado, canto superior esquerdo do cartão, tocável pro paywall —
  lá a seleção da moldura VIP já abre o paywall; aqui a prévia é livre
  e a exportação trava) e dica "toque para tela cheia" (`.tap-hint`:
  pílula de vidro centrada, some em 2s, folha aberta esconde)
  (rodada D).

## Editor — folha aberta (`.lf-sheet`)

- 🔧 Altura `--lf-sheet-h: min(352px, 57dvh)` (o nativo passava de 53%
  da tela e espremia a prévia); padding 14 nas laterais.
- 🔧 Grabber 40×5 branco 30% centrado (faltava no nativo).
- ✅ Ferramentas: desfazer/refazer, Redefinir, formato, compartilhar, ✕.
- 🔧 **Ordem das abas** igual à do atual para as existentes:
  Ajustes · Filtros · Cor Pro (VIP) · Assinatura · Logo · Parâmetros ·
  Molduras · Recortar. (O nativo punha Molduras primeiro.)
- 🔧 Aba **Moldura** (opções) criada (rodada B), primeira da folha como
  lá, tudo persistido e valendo em prévia + exportação: fonte do texto
  EXIF (Padrão/Mono/Serifada/Sistema + itálico/sublinhado), cor da
  borda/fundo (Branco/Preto/Blur claro/Blur escuro; tocar de novo volta
  ao original; blur = foto borrada + véu adaptativo simplificado),
  controles Live Moment (variações, logo/cantos/parâmetros/modelo/
  gradiente, tamanho 65–165%, distância da base), fonte das L-Series
  (Padrão/Oxanium — nasce Oxanium aqui, visual já aprovado; lá nasce
  Padrão), lado da faixa (Painéis + Axis) e texto da capa (título/frase
  por moldura, sorteio de frase, lugar; Logo/Parâmetros somem nas
  Cover, como lá). Ressalvas: textos serifados de cabeçalho editorial
  mantêm a serifada mesmo com outra fonte EXIF escolhida; véu do blur
  é aproximação do adaptativo de lá.
- 🔧 Arrastar o grabber expande a folha (`.expanded` 80dvh) e recolhe/
  fecha pra baixo; destaque das abas deslizando (`.lf-tabs-thumb`)
  (rodada B).
- 🔧 Botão "?" do topo não volta mais pra Home (estava ligado no voltar);
  a ajuda de verdade fica pra rodada própria.

### Molduras (`.lf-frames-belt`)

- 🔧 Cabeçalho "Molduras · Nome" 14.5/800 + dica, esteira dentro da
  pílula `.lf-belt-pill` (branco 6%, borda 9%, raio 26).
- 🔧 Miniatura 92×76 raio 14 com a **moldura real sobre a foto do
  usuário** (o nativo mostrava um "ƒ" de placeholder).
- 🔧 Saiu a lista de EXIF embaixo da esteira (não existe lá).
- ✅ Categorias em texto 14.5/600 gap 20; selecionada com borda laranja
  2 e nome branco; selo VIP no canto da miniatura.
- 🔧 Engrenagem (`.pe-style-gear`, desenhada 8 dentes) na
  miniatura selecionada: Filtros abre Tom/Cor (como no atual);
  Molduras abre a aba Moldura (atalho — no atual só Filtros tem)
  (v0.25).

### Ajustes (`#peSecAdjust`)

- 🔧 Cabeçalho 14.5/800 "Ajustes · Brilho" + Redefinir pílula
  (`.lf-sec-reset` branco 7%, 12.5/700); valor 20/800 (era 28);
  esteira dentro da pílula de vidro; rótulo 10.5/700.
- ✅ Círculos 52 (`.pe-tool-circle` branco 8%/borda 13%, ativo laranja
  cheio), ponto dourado quando mexido, slider thumb branco 27/trilho
  branco 22% 6px, toque duplo zera.
- 🔧 **Realçar** como primeiro círculo (rodada B): liga em 55 ao tocar,
  slider 0–100 com selo "Desligado", painel com segurar-pra-comparar e
  motor por pixel (denoise de cor, auto-níveis, curva S, vibrance,
  clareza, nitidez) na prévia e na exportação, antes da Cor Pro.
  Ícones de linha desenhados em Compose espelhando os SVG de lá
  (Realçar/Exposição/Contraste/Saturação/Temperatura/Verde-Magenta;
  Sombras/Realces no mesmo traço).
- 🔧 **Brilho próprio** (-60..80, ganho (100+v)/100 na matriz, abre
  selecionado como lá), **Vinheta** (0..80, radial 35%→75%),
  **Granulado** (0..100 + painel Tamanho/Rugosidade, procedural
  determinístico ±44, célula relativa a 1400px; toque duplo zera os
  três) e **Nitidez** (0..100, unsharp na luminância k=1,4×, ±28) —
  prévia + exportação pelo pipeline único `PhotoPipeline` (matriz →
  vinheta → Realçar → Cor Pro → gradiente → nitidez → granulado →
  marca d'água), esteira na ordem do atual com Sombras/Realces do
  nativo no fim e Verde-Magenta com o nome de lá (rodada D).
- 🔧 **Gradiente linear** (rodada D): círculo + painel Intensidade
  (-100..100, mesmo slider grande)/Ângulo/Degradê, shader linear com
  as paradas do `__applyGradient`. Ressalva: arrastar na foto pra
  posicionar a transição (gradP) não existe — transição centrada.
- 🔧 **Desfoque seletivo (Total/Radial/Pincel)** implementado na
  v0.23 (máscara pintável, inverter, overlay alinhado na v0.24 e
  exato em Capsule/Centerpiece/Signature na v0.25).
- Realçar em foto gigante roda em buffer inteiro (sem faixas): se
  estourar memória, a exportação repete amostrada, como já fazia.
  Nitidez idem (pixels + luminância inteiros); Granulado em faixas.

### Filtros (`#peSecStyles`)

- 🔧 Cabeçalho "Filtros · Nome", esteira na pílula, miniatura 84×66
  raio 14, rótulo 11.5/600 `#BDBDBD`.
- 🔧 **20 filtros nas 5 categorias em texto** (Básico/Retrato/
  Paisagem/Momento/Mais, `.pe-style-cat` 14.5/600), ids/nomes/receitas
  CSS exatos do `FILTER_FX` convertidos pra ColorMatrix; abre na
  categoria do filtro ativo. **Painel Tom/Cor por filtro** (`.pe-tone`:
  grade arrastável 148px com pontos, sliders Tom/Cor -100..100, Zerar,
  ✕, dica), guardado por filtro, abre pela engrenagem 26px da
  miniatura selecionada ou tocando de novo nela; Tom = quente/frio
  por ganho de canal e Cor = saturate 0,78–1,22× com curva suave
  (v0.70, calibrado pela referência da galeria; antes era o
  hue-rotate ±35° + saturate 0,65–1,35× do web, exagerado nos
  extremos). Slider de intensidade do
  nativo **removido** (não existe lá). Miniaturas incluem o Tom/Cor
  guardado (rodada C).

### Cor Pro (`.lf-pro-tabs`)

- 🔧 Sub-abas: selecionada **dourada com texto `#111`** (era laranja/
  branco), fundo branco 6%, borda branco 14%, 12.5/700, altura 36.
- 🔧 Cabeçalho "Cor Pro" + selo VIP + selo "Cor Pro ativo" quando ativo;
  Redefinir Cor Pro largura total raio 12 altura 48 (`.pro-reset`).
- ✅ Presets 92×72 raio 12 borda laranja no ativo; chips de canal
  `.pro-chip`; pontos HSL 40 com borda branca 3 no ativo e nome 13/700;
  split com círculo 52 borda `#3A3A3A`, rótulo 13.5, hex mono 11.5.
- 🔧 Granulado dos presets paramétricos ligado ao controle Granulado
  dos Ajustes (aplicar grava 8/6/26/0, look/desligar/redefinir zera),
  como lá (rodada D).
- ⏳ Seletor de cor livre do split toning. 🔧 Estado da Cor Pro
  persistido entre sessões (v0.23) e, desde a v0.25, também
  ajustes/filtro+Tom/Cor/recorte (`EditStatePreferences`,
  Redefinir limpa; máscara do pincel não persiste, como lá).

### Assinatura / Parâmetros (`.pe-formpane`)

- 🔧 Cabeçalho de seção 14.5/800; linhas de interruptor com fio
  `--line` e rótulo 13.5; campos no padrão novo (acima).
- 🔧 Assinatura: **marca d'água sobre a foto** completa (rodada C) —
  ativar, texto, tamanho 14–110, opacidade 8–100%, cor, sombra
  Escura/Clara/Sem, repetir mosaico, alinhamento Esquerda/Centro/
  Direita e grade de posição 3×3 (`.posgrid`), persistida, desenhada
  depois da cor e antes da moldura na prévia e na exportação (mesma
  conta do `drawWatermark`: Manrope 700, escala iw/900, mosaico
  -0,32 rad com teto de 40%). Ressalva: cor por amostras (5 cores),
  sem o seletor livre de lá; nas molduras em que a foto não ocupa o
  cartão inteiro ela fica sobre a foto, como lá.
- 🔧 Parâmetros: **"Remover GPS ao exportar/compartilhar"**
  (persistido, padrão desligado; tira só as tags GPS do JPG
  exportado, moldura intacta; importador de dados mapeia
  `optRemoveGps`) e bloco **"Dados lidos da foto"** (`.exif-box` mono
  sobre surface2 com o EXIF como lido) (rodada D).
- 🔧 Campos com ícone (diafragma/relógio/olho/selo ISO, padrão
  `.p-label`) (v0.25). Sem botão "Aplicar na moldura": aqui
  aplica na hora ao digitar (diferença mantida de propósito).

### Logo (`#pane-logo`)

- 🔧 Cabeçalho "Logo" 14.5/800; quadradinho branco raio 14 proporção
  1.02 padding 9/7, gap 8, selecionado borda laranja + anel
  `rgba(255,122,0,.35)`; nome da selecionada 13.
- 🔧 Interruptor **"Mostrar logo"** no topo da aba e botão
  **"Nenhum logo"** com "Nenhum logo selecionado" (`.logo-none-row`),
  persistidos e valendo em prévia + exportação em todas as molduras
  (helpers centrais + Axis/Signature/Filme); escolher uma marca religa
  o mostrar, como lá (rodada C). **Posição do logo não existe mais no
  atual** (fixa por moldura desde a v98, `.logo-pos-row` é CSS morto) —
  nada a espelhar. Ressalva: em algumas molduras o vão do selo fica
  vazio com o logo oculto, em vez de o layout fechar.

### Recortar (`#peSecCrop`)

- 🔧 Proporções como cartões `.pe-crop` (surface2, raio 14, altura 56,
  12.5/600, ativo borda laranja) em vez de pílula laranja cheia.
- 🔧 **Endireitar** (slider -45..45°, como lá — não -15..15), **Girar
  -90°/+90°**, **Espelhar H/V** (ativo com borda laranja) e
  **Centralizar** (maior janela da proporção no centro + toast "Corte
  centralizado"), na ordem do atual; endireitar amplia pelo fator de
  cobertura pra não sobrar canto vazio, prévia = exportação (rodada C).
- 🔧 Cantos de recorte no estilo `.pe-handles` (borda 2px #FFC400,
  L de 18px nos cantos, tracinhos nos meios das bordas; arrastar
  continua só no Livre) e proporções **4:3 e 3:2**, cartões na ordem
  do atual (Livre, Original, 1:1, 3:4, 4:3, 4:5, 9:16, 3:2, 16:9)
  (rodada D).

## Configurações (`#view-profile`)

- 🔧 **Estrutura igual à do atual**: título 30/800, **card de perfil
  sempre visível** (`.pf-card`: avatar 60 em gradiente laranja com
  "f/" mono, nome 18/800, linha da assinatura 12.5, botão lápis 38),
  **card Pro sempre visível** (`.pro-card`: gradiente `#1B140D→#101010`,
  borda `#3A2A17`, raio 20, preço 27/800 + "pagamento único", botão
  **laranja texto `#111`** 50px — o nativo tinha botão dourado dentro
  de um acordeão "Benefícios Pro"), e só então o grupo acordeão
  (`.pf-group` raio 18, linhas 13/16 15/700, seta › 22 `#8A8A8A`
  girando 90°, corpo padding 2/16/16).
- 🔧 Ordem do acordeão espelhando o atual (EXIF fixo padrão VIP ·
  Idioma · Dicas de uso · Privacidade · Créditos · Diagnóstico), com as
  seções só-do-nativo mantidas depois (Exportação, Logo padrão,
  Importar dados) pra não perder função.
- 🔧 Idioma: linhas `.lang-item` 15/600 com ✓ laranja (era ●).
- 🔧 Selo VIP das Configurações dourado raio 3 (era laranja raio 6).
- 🔧 Rodapé de versão mono 12.5 muted2 centrado (`.pf-version`).
- 🔧 Seção **Marca d'água** primeira do acordeão, como lá (texto padrão
  espelhando o editor + ativar; posição/opacidade na aba Assinatura)
  (rodada C).
- 🔧 Seção **Sobre mim** entre Créditos e Diagnóstico (texto do
  Flavio + botão pro Instagram dele, 4 idiomas) (rodada D).
- 🔧 Foto de perfil com recorte circular (v0.23). ⏳ Diagnóstico
  com itens mono em caixinhas + limpar.

## Paywall (`.pro-sheet`)

- 🔧 Folha `#141414` raio 22, conteúdo **à esquerda** (era centrado com
  selo ƒ): título 17/800 "Desbloqueie o LenzFrame Pro", subtítulo
  13.5 `#B5B5B5`, benefícios `.pro-list` (círculo laranja 20 com ✓
  `#111`, texto 14 `#D9D9D9`, gap 11), linha de preço com fio `#262626`
  ("LenzFrame Pro" 15 × preço 20/800), botão laranja texto `#111`
  50px 15/800, restaurar/continuar grátis em texto muted, rodapé
  legal 11 `#6F6A61`.
- ✅ Preço da Play com reserva, compra pendente nunca desbloqueia,
  fora da Play vira link pra loja.

## Rodada A — resumo

Corrigidos os maiores desvios estruturais: Home (coluna única + pager),
ordem das abas do editor, altura/grabber da folha, miniaturas reais da
esteira de molduras, Configurações (cards de perfil/Pro + acordeão na
ordem do atual), paywall à esquerda, interruptor/campo no padrão do CSS
e os ajustes finos de tamanho/cor listados acima.

Restante pras próximas rodadas, em ordem de impacto: ferramentas de
Ajustes que faltam (Brilho/Desfoque/Gradiente/Granulado/Vinheta/
Nitidez), Filtros (categorias + Tom/Cor + 20 filtros), marca d'água
(Assinatura + Configurações), Recortar (endireitar/espelhar), Logo
(mostrar/posição/nenhum), Parâmetros (remover GPS, dados lidos),
mola de toque/`lfPanelIn`, toque na foto em tela cheia e confirmação
ao sair com alterações, engrenagem de opções na miniatura, amostras
próprias das 11 molduras e rodapé "mais modelos" da Home.

## Rodada B — resumo (v0.20.0-nativo)

Aba Moldura completa e ligada (fonte EXIF, fundo/blur, Live Moment,
fonte L-Series, lado da faixa, texto da capa), toast de vidro,
wordmark-imagem + ƒ em SVG, destaque deslizando (pílula e abas),
folha animada com grabber expansível, ícones de linha dos Ajustes e
Realçar funcional. CA do proxy conferida e idêntica, sem rotação.

## Rodada C — resumo (v0.21.0-nativo)

Filtros iguais aos do atual (20 looks, 5 categorias em texto, receitas
CSS exatas, painel Tom/Cor por filtro com grade + sliders, sem slider
de intensidade), marca d'água completa na Assinatura + seção nas
Configurações (prévia + exportação), Recortar com endireitar -45..45°,
girar ±90, espelhar H/V e centralizar, Logo com mostrar/ocultar e
"nenhum" (posição não existe mais no atual), confirmação ao sair com
alterações não salvas e toque na foto em tela cheia. Restante: ver ⏳
acima (ferramentas de Ajustes, seletor livre de cor, cantos amarelos
do recorte, Parâmetros GPS/dados lidos etc.).

## Rodada D — resumo (v0.22.0-nativo, final do loop)

Ferramentas de Ajustes que faltavam (Brilho próprio, Vinheta,
Granulado com painel, Gradiente linear com painel, Nitidez) em
prévia + exportação pelo pipeline único; tap-hint; selo VIP dourado
sobre a prévia; cantos amarelos do recorte + 4:3/3:2; Parâmetros
com remover GPS ao exportar + dados lidos; Sobre mim nas
Configurações; granulado dos presets da Cor Pro ligado.

**Auditoria de regressão (revisão de código)**: exportação JPG/PNG +
EXIF, travas Pro/paywall (13 molduras VIP = as do atual), favoritos
e configurações persistidos, desfazer/refazer e Cor Pro na
exportação conferidos. Dois defeitos reais achados e corrigidos:
(1) salvar qualquer configuração podia sobrescrever o cache da
compra Pro/desbloqueio de desenvolvimento gravado pelo Billing
(estado velho na tela) — agora esses campos vêm da leitura fresca;
(2) compartilhar no Android 8/9 usava uri `file://`
(FileUriExposedException) — agora vai por FileProvider.

## Diferenças restantes (honesto, pós-rodada D)

Funcionais, em ordem de impacto:
1. **Desfoque seletivo** (Total/Radial/Pincel) não existe.
2. Gradiente sem arrastar na foto pra posicionar a transição.
3. Cor Pro: sem seletor de cor livre (split/marca d'água só por
   amostras), estado não persiste entre sessões, sem caminho
   "remover Cor Pro e exportar" quando o Pro cai com Cor Pro ativa
   (o Redefinir da folha destrava, zerando tudo).
4. Ajustes/filtro/recorte não persistem entre sessões (no atual as
   preferências salvam); Sombras/Realces são aproximação afim e as
   faixas de Contraste/Saturação são -100..100 (lá -60..80/-100..120).
5. Parâmetros sem ícones nos campos nem botão "Aplicar na moldura"
   (aplica ao digitar); logo oculto deixa o vão do selo vazio em
   algumas molduras em vez de fechar o layout.
6. Home: 11 molduras reutilizam foto de amostra vizinha; sem rodapé
   "mais modelos". Engrenagem de opções na miniatura da esteira de
   molduras não existe (a aba Moldura cobre).
7. Configurações: foto de perfil sem recorte circular/zoom;
   diagnóstico sem caixinhas mono/limpar; seções só-do-nativo
   (Exportação, Logo padrão, Importar dados) mantidas no acordeão.
8. Animações: mola de toque e ajuda do "?" do editor (Dicas de uso
   do atual em diálogo, 4 idiomas) entraram depois desta rodada;
   falta `lfPanelIn`. Realçar/Nitidez em foto gigante usam
   buffer inteiro (exportação repete amostrada se estourar).
9. Compra de verdade só no pacote oficial (este é `.native`, com
   desbloqueio de desenvolvimento em Diagnóstico); ponte de dados
   aguarda o botão de exportar no app atual.


## Refinamento v0.23.0-nativo

- 🔧 Vidro com backdrop blur real (RenderEffect API 31+, véu abaixo):
  pílula inferior, barra de ações, folha sobreposta, toast.
- 🔧 Desfoque seletivo Total/Radial/Pincel + gradiente arrastável.
- 🔧 Cor Pro: cor livre do split + persistência entre sessões.
- 🔧 Recorte circular da foto de perfil (arrastar/pinça/zoom).
- 🔧 Toast nunca cobre controles; aba selecionada sempre visível.
- 🔧 Depois: amostras próprias das 31 molduras, mola de toque
  (`pressSpring` .86–.92) e ajuda do "?" (Dicas de uso em diálogo).
- Restante: compra real só no pacote oficial.

## Rodada autônoma v0.24.0-nativo

- 🔧 Overlay Desfoque/Gradiente alinhado ao retângulo da foto nas 31
  molduras (aproximação vertical residual só em Capsule/Centerpiece/
  Signature, cuja faixa varia com EXIF/logo).
- 🔧 Amostras próprias 31/31, mola de toque, ajuda do "?".
- 🔧 Proteções aparelho fraco (tetos de prévia/efeitos/exportação).
- Restante honesto: compra real só no pacote oficial; ponte de dados
  aguarda botão no app atual; rodapé "mais modelos"; engrenagem na
  miniatura da esteira; Parâmetros sem ícones/"Aplicar"; logo oculto
  deixa vão em algumas molduras; faixas Contraste/Saturação -100..100
  (lá -60..80/-100..120); ajustes/filtro/recorte não persistem entre
  sessões; teste em aparelho fraco pendente.


## Rodada E — resumo (v0.25.0-nativo, versionCode 26)

Fechou: rodapé "mais modelos", engrenagens das esteiras, ícones de
Parâmetros, logo oculto sem vão (prévia + exportação), Contraste
-60..80 / Saturação -100..120, persistência de ajustes/filtro/
recorte, overlay exato em Capsule/Centerpiece/Signature e
performance (tiles do Realçar por classe de memória, decode de
amostras fora da main thread, miniaturas/chaves nas esteiras).
Feedback de aparelho da v0.24: vidro com véu de contraste mínimo
+ blur reforçado (legível sobre faixa branca) e auto-fit de texto
em todas as molduras (prévia + exportação, sem reticências/corte;
faixas da Editorial Capa e Minimal Branco redimensionadas).

**Restante honesto**: seletor de cor livre (split toning/marca
d'água), `lfPanelIn` nas seções, botão "Aplicar na moldura"
(diferença deliberada), diagnóstico em caixinhas, compra real do
Pro só no pacote oficial (aqui, desbloqueio de desenvolvimento),
ponte de dados dependente do botão de exportação no app atual, e
teste em aparelho físico/fraco (não feito na VM). Diferenças
finas de altura de texto prévia × exportação podem restar mesmo
com contas compartilhadas.

## Rodada F — resumo (v0.26.0-nativo, versionCode 27)

- 🔧 Seletor de cor livre (HSV + hex) também na **marca d'água**
  (aba Assinatura): amostras + círculo ✎ com hex atual abrindo a
  mesma folha do split toning (que já tinha desde a v0.23).
- 🔧 **`lfPanelIn`** nas seções: `Modifier.panelIn` (opacity +
  translateX 18, .38s; sub-abas da Cor Pro .35s) na troca de aba
  do editor e de sub-aba da Cor Pro, como `.pe-sec/.lf-pro-sub`.
- 🔧 **Diagnóstico em caixinhas** (`.pf-diag-item`: mono 12/1.55,
  fundo branco 4%, borda #262626, raio 10) + "Limpar registros"
  (4 idiomas, `DiagnosticsLog.clear`).
- 🔧 **Auditoria altura de texto prévia × exportação**: a prévia
  usava sp dimensionado pela largura do cartão, então o fontScale
  do sistema inflava texto/faixas só na prévia. Agora todas as
  prévias de moldura (editor, esteira, Home) rodam com
  `FixedFontScale` (fontScale=1), igual à exportação em pixels.
- Build `assembleDebug` OK; CA idêntica, sem rotação; APK
  ~15,3 MB, aapt versionCode 27 / 0.26.0-nativo. Sem teste em
  aparelho físico na VM.
- **Restante honesto**: botão "Aplicar na moldura" (diferença
  deliberada), compra real só no pacote oficial, ponte de dados
  aguarda botão no app atual, teste em aparelho físico/fraco.

## Decisões Flavio 2026-12-14 (Framio study)
- Preço Pro até R$ 15 no lançamento (atual R$ 11,90; subir só no lançamento, decisão dele).
- Edição em lote = Pro.
- Configurações redesenhadas com estatísticas de edição.
- Pedir avaliação na Play após foto exportada.


## v0.45.0 (2026-12-14) — correções editor novo
Faixas = web exato (inBright/inContrast 40..180→−60..80, inSat 0..220→−100..120, inTemp/inTint −100..100, inVig 0..80, inGrain/inSharp 0..100). Filtro thumb raio 18 clipado, sem engrenagem; Tom/Cor sobe animado sobre o painel; undo/redo vetoriais; topo com overflow ⋯ (nome inteiro); Molduras card 104×92 simétrico sem vão; Redefinir folha só ícone.

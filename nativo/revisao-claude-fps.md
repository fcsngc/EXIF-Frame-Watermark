# Revisão do Claude — FPS do swipe lateral (Home)

Data: 2026-12-14 (tarde). Contexto: v0.40.0 melhorou o FPS do
arrasto lateral entre categorias, mas o Flavio ainda percebe a
queda no vivo (120 Hz). Ele sugeriu um efeito tipo "Desvanecer"
(transição do launcher) ou algo pra minimizar, e pediu ajuda do
Claude (regra permanente de segunda revisão).

## Diagnóstico provável (revisão)

A causa provável é o **vidro refazendo a cada quadro durante o
swipe**: desfoque Haze da pílula inferior + véu da barra de
status amostram o conteúdo que está deslizando, então o passe de
blur roda de novo a cada frame a 120 Hz — somado ao shader AGSL
das superfícies e a sombras/clips dos cards. Um fade de página
sozinho só **mascara** o engasgo e pode piorar (buffer
offscreen), a menos que use `CompositingStrategy.ModulateAlpha`.

## Recomendações (em ordem de custo/benefício)

1. **Haze `inputScale` 0,66** se a API 1.6 suportar: passe de
   blur com ~44% dos pixels, sem diferença visual com raios
   grandes.
2. **Degradar o blur durante a rolagem**: `blurEnabled =
   !scrolling` + véu mais grosso animado enquanto desliza; o
   desfoque volta ao assentar.
3. **Evitar blur progressivo**: trocar `HazeProgressive` por
   máscara (brush de alpha), caminho mais barato.
4. **Cards**: borda em vez de sombra, um único clip, `key` +
   `contentType` na grade (já havia key/contentType; card já era
   borda sem sombra — restou remover o clip externo redundante).
5. **Shader AGSL**: `remember` por superfície (já era) + warmup
   na abertura fora da main thread.
6. **`hazeSource` só no pager** na Home (wordmark/abas fixos não
   precisam ser amostrados); Configurações mantém a tela toda
   como fonte (a lista rola sob pílula e véu).
7. **Desvanecer sutil** (ideia do Flavio): fade/escala da página
   lendo o offset dentro do `graphicsLayer`, com
   `ModulateAlpha`, só se não custar recomposição/buffer.
8. **Release + Baseline Profile**: ganho real de FPS/startup,
   mas exige assinatura — fora do escopo desta rodada (só nota;
   compra/release seguem no pacote oficial com a chave).

## API conferida no AAR da Haze 1.6.10

`javap` em `HazeEffectScope`/`HazeState` do
`haze-release.aar` em cache: existem `inputScale`
(`HazeInputScale.Fixed(scale)`/`Auto`/`None`), `blurEnabled`
(no escopo e no `HazeState` — o do estado controla todos os
efeitos que não fixaram o próprio), `mask: Brush?` e
`fallbackTint` (scrim desenhado quando o blur está desligado).
Nada indisponível nesta rodada.

## Decisão tomada nesta rodada (v0.41.0)

Tudo acima aplicado, exceto release/Baseline Profile (nota):
inputScale fixo 0,66 em todas as superfícies de vidro;
degradação ligada ao `isScrollInProgress` do pager (blur off +
véu +0,16 animado em 180ms, lido na fase de desenho); véu de
status com máscara em vez de progressivo; clip externo do card
removido (fundo+borda já têm forma; único clip = arte interna);
warmup do AGSL na abertura; fonte Haze só no pager na Home;
desvanecer alpha 1→0,75 + escala 1→0,97 com ModulateAlpha
(desligado com movimento reduzido). Sem medição de FPS na VM —
conferir no vivo do Flavio.

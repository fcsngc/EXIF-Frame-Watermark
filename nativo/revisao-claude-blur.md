# Revisão do Claude — desfoque do vidro (backdrop blur) não aparece

Data: 2026-12-14 (madrugada). Contexto: Flavio testou a v0.27.0 no
vivo e o desfoque da pílula inferior e da área da barra de status
(relógio/bateria) não aparece — só o véu translúcido, com o texto
de trás legível através do vidro. Ele pediu revisão com o Claude
antes de corrigir (regra permanente de segunda revisão).

## Diagnóstico provável (revisão)

A causa provável **não é o véu** (alpha), e sim a **cópia desfocada
vazia, desalinhada ou recortada** — o vidro desenha só o véu porque
a camada amostrada não tem conteúdo na região dele. Suspeitos, em
ordem:

1. **`positionInWindow` × `positionInRoot`**: o alinhamento entre
   fonte e vidro usa coordenadas de janela; a Haze (referência de
   implementação) usa coordenadas da raiz (`positionInRoot`). Se a
   fonte não começa na origem da raiz (insets/padding/Scaffold), a
   translação sai errada e a cópia cai fora da camada — vazia.
2. **Tamanho/recorte da camada**: camada filha gravada sem tamanho
   explícito suficiente, ou recorte (clip da forma) aplicado antes
   da hora, cortando a cópia desfocada.
3. **Efeito encadeado**: `createColorFilterEffect(saturação, blur)`
   pode falhar/silenciar em alguns aparelhos; o caminho simples é o
   `BlurEffect` do Compose direto na camada.

## Recomendação

- **Preferido**: usar a biblioteca **Haze** (mantida; resolve
  alinhamento, recorte, invalidação ao rolar e fallback em APIs
  antigas) — conferir a assinatura da API na versão que resolver
  no ambiente (`hazeSource`/`hazeEffect` na linha 1.x;
  `hazeBlur`/`HazeInput` na 2.x).
- **Se a dependência não resolver**: corrigir o código próprio —
  `positionInRoot` na fonte e no vidro, `renderEffect =
  BlurEffect(raio, raio, TileMode.Clamp)` definido no desenho,
  gravação com tamanho explícito, translação (origem − posição),
  recorte da forma antes do vidro, véu ~0,35–0,55 e margem de
  ~3× o raio em volta da camada.
- O mesmo mecanismo vale pra pílula, folha do editor, barra de
  ações, toast/dica, botões do topo e véu da barra de status.
- Verificação: lógica conferida por revisão de código (matemática
  de alinhamento comentada, cópia não-vazia garantida) + teste no
  aparelho do Flavio (sem aparelho físico na VM).

## Decisão tomada nesta rodada (v0.28.0)

Resultado: **Haze adotada, versão 1.6.10**. A linha 2.x pede
Kotlin 2.4/Compose 1.12 (projeto: Kotlin 2.1.20/Compose BOM
2025.06); a 1.7.2 resolveu no Gradle mas puxa
activity-compose 1.12.2/lifecycle 2.9.4, que o proxy recusa
(403 no dl.google.com). A 1.6.10 (ago/2025) resolve, baixa e
compila. API conferida no AAR baixado (`javap` em
`HazeEffectScope`/`HazeStyle`/`HazeTint`): `hazeSource(state)` +
`hazeEffect(state) { blurRadius; tints = listOf(HazeTint(veil));
backgroundColor; progressive }` — sem `blurEffect {}`/
`colorEffects` (isso é da linha 2.x) e sem colorFilter de
saturação (parâmetro guardado). Véu com piso 0,45. Build
`assembleDebug` OK na v0.28.0 (versionCode 30); confirmação do
desfoque visível é no aparelho do Flavio.

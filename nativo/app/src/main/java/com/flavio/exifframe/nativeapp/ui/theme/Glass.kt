package com.flavio.exifframe.nativeapp.ui.theme

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint as AndroidPaint
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Vidro do LenzFrame nativo — material translúcido SEM desfoque
 * de fundo (decisão do Flavio, v0.42, 2026-12-14): o blur da
 * pílula sumia/voltava de forma repentina na degradação durante
 * o swipe e rebaixava o visual; sem blur o app ganha fôlego de
 * sobra pra rodar bem em vários aparelhos (referência citada por
 * ele: app bonito sem blur). Design mantido: mesma cor/véu de
 * cada superfície, mesmas bordas ([glassBorder] intocado),
 * sombra externa e reflexo de borda.
 *
 * Camadas, de trás pra frente:
 * 1. **Véu translúcido** ([glassSurface]): a mesma tinta escura
 *    de antes, desenhada como fundo simples — sem amostrar nem
 *    desfocar o que está atrás, custo zero por quadro. Piso de
 *    alpha 0,62: sobre faixa branca o texto branco mantém
 *    contraste ≥ 4,5:1 (pílula .72 ≈ 6,8:1; barra do editor
 *    .69 ≈ 6,3:1; toast/dica .82; folha .94; botões do topo,
 *    cujo branco 8% do CSS vira escuro no piso .62, ≈ 5,0:1).
 * 2. **Superfície do vidro** ([liquidGlass]): shader AGSL
 *    (RuntimeShader, API 33+) barato, só na área da superfície:
 *    fio especular no topo, rim fresnel nas laterais, contra-luz
 *    fraca embaixo, sombra interna de espessura e franja
 *    cromática sutil. Centro limpo, desenhado ANTES do conteúdo
 *    (texto/ícones por cima, nítidos). Abaixo da API 33, fallback
 *    com traços (fio superior + borda em gradiente).
 * 3. **Sombra externa** ([glassShadow]) e borda fina
 *    ([glassBorder]) pra separar o vidro do fundo — cores das
 *    bordas exatamente como estavam.
 *
 * Ordem de uso numa superfície:
 * `glassShadow(shape)` → `clip(shape)` → `glassSurface(tint)` →
 * `liquidGlass(raio)` → `glassBorder(shape)` → padding/conteúdo.
 *
 * Sem fonte amostrada, sem estado compartilhado e sem passe de
 * blur: rolar/arrastar não refaz nada do vidro.
 */

/**
 * Fundo de vidro sem desfoque: véu escuro translúcido [tint]
 * desenhado como fundo simples. Usar depois do `clip` da forma
 * e antes de [liquidGlass]/[glassBorder]/padding.
 *
 * Véu: escuro com piso [minVeilAlpha] (0,62) pra contraste do
 * texto branco sobre faixa branca; véu claro (botões do topo,
 * branco 8% no CSS) vira escuro no mesmo piso. Folha (0,94),
 * toast/dica (0,82), pílula (0,72) e barra do editor (0,69)
 * mantêm o alpha que já tinham com blur — a cor não muda.
 */
@Composable
fun Modifier.glassSurface(
    tint: Color,
    minVeilAlpha: Float = 0.62f,
): Modifier {
    val veil = remember(tint, minVeilAlpha) {
        val luminance = 0.299f * tint.red + 0.587f * tint.green +
            0.114f * tint.blue
        if (luminance > 0.5f) {
            Color(0xFF272D33).copy(alpha = maxOf(minVeilAlpha, 0.62f))
        } else {
            tint.copy(alpha = maxOf(tint.alpha, minVeilAlpha))
        }
    }
    return this.background(veil).ditherOverlay()
}

/**
 * Dithering ordenado (matriz de Bayer 4×4, técnica clássica
 * recriada aqui em código próprio — nenhum arquivo externo):
 * quebra as faixas (banding) dos gradientes/véus escuros em
 * telas de 8 bits com um ruído estático de no máximo ~2/255,
 * invisível como grão, mas suficiente pra dissolver o degrau
 * entre um tom e o próximo. Tile 4×4 repetido pela GPU: custo
 * praticamente zero, sem blur e sem amostrar o fundo.
 */
private val bayerTileBrush: Brush by lazy {
    // Valores de Bayer 4×4 (0..15) como alpha 0..2 de branco.
    val bayer = intArrayOf(
        0, 8, 2, 10,
        12, 4, 14, 6,
        3, 11, 1, 9,
        15, 7, 13, 5,
    )
    val pixels = IntArray(16) { i ->
        val a = (bayer[i] * 2 + 7) / 15 // 0..2, média ~1/255
        (a shl 24) or 0x00FFFFFF
    }
    val tile = Bitmap.createBitmap(pixels, 4, 4, Bitmap.Config.ARGB_8888)
    ShaderBrush(BitmapShader(tile, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT))
}

/** Aplica o tile de dithering sobre o fundo já desenhado. */
private fun Modifier.ditherOverlay(): Modifier = this.drawWithContent {
    drawRect(brush = bayerTileBrush)
    drawContent()
}

/**
 * Sombra externa do vidro (CSS: pílula 0 8 24 rgba(0,0,0,.35);
 * barra 0 18 40 .5; folha 0 -18 50 .55; toast 0 12 32 .5).
 * Aplicar ANTES do clip, com a mesma forma da superfície.
 */
fun Modifier.glassShadow(
    shape: Shape,
    elevation: Dp = 12.dp,
): Modifier = this.shadow(
    elevation = elevation,
    shape = shape,
    clip = false,
    ambientColor = Color.Black.copy(alpha = 0.55f),
    spotColor = Color.Black.copy(alpha = 0.55f),
)

/**
 * Shader AGSL da superfície do vidro. Por pixel:
 * - `d`: distância com sinal até a borda arredondada (SDF;
 *   negativo dentro, 0 na borda);
 * - normal da borda a partir do ponto mais próximo do retângulo
 *   interno (centros de arco) — direção pra fora do vidro;
 * - luz fixa vindo de cima, levemente da esquerda (mesma em
 *   todas as superfícies, como no app atual);
 * - especular = fresnel (perto da borda) × alinhamento da normal
 *   com a luz: fio brilhante no topo, some nas laterais de baixo;
 * - contra-luz fraca na borda inferior (reflexo do fundo);
 * - sombra interna logo dentro da borda (o vidro tem espessura:
 *   a luz "dobra" e escurece um fio antes do rim) — é o que dá
 *   leitura de refração sem amostrar o fundo;
 * - franja cromática: laterais ganham um toque quente de um lado
 *   e frio do outro, como vidro de verdade dispersando a luz;
 * - [selected]: segmento ativo — brilho central discreto +
 *   rim mais forte (vidro mais claro, sem lavar o texto: o
 *   brilho central é ≤ 0,05 de alpha e o véu por baixo é escuro);
 * - [topOnly]: folha do editor — só a borda superior e o começo
 *   das laterais refletem; o resto dissolve.
 * Saída pré-multiplicada (convenção do Skia): half4(rgb*a, a).
 */
private const val LIQUID_GLASS_AGSL = """
uniform float2 size;
uniform float radius;
uniform float intensity;
uniform float selected;
uniform float topOnly;

// Dithering ordenado de Bayer (recriado aqui): dissolve o
// banding do gradiente especular com +-0,5 LSB, sem grão visível.
float bayer2(float2 a) {
    a = floor(a);
    return fract(a.x * 0.5 + a.y * a.y * 0.75);
}
float bayer4(float2 a) {
    return bayer2(a * 0.5) * 0.25 + bayer2(a);
}

half4 main(float2 p) {
    float2 halfSize = size * 0.5;
    float r = min(radius, min(halfSize.x, halfSize.y));
    float2 center = halfSize;
    float2 inner = halfSize - float2(r);
    float2 q = abs(p - center) - inner;
    float d = length(max(q, float2(0.0))) + min(max(q.x, q.y), 0.0) - r;

    // Normal da borda: do ponto mais próximo do retângulo interno
    // até o pixel. No miolo o vetor zera — aí não há reflexo.
    float2 closest = clamp(p, center - inner, center + inner);
    float2 delta = p - closest;
    float deltaLen = length(delta);
    float2 normal = deltaLen > 0.001 ? delta / deltaLen : float2(0.0, -1.0);

    // Banda de borda onde o vidro reflete (px, proporcional ao raio).
    float band = clamp(r * 0.55, 6.0, 22.0);
    float edge = clamp(1.0 + d / band, 0.0, 1.0);   // 0 no miolo, 1 na borda
    float fresnel = pow(edge, 2.4);

    float2 lightDir = normalize(float2(-0.35, -1.0)); // luz de cima/esquerda
    float facing = max(dot(normal, lightDir), 0.0);
    float specular = pow(facing, 3.0) * fresnel;
    // Fio especular bem na borda (o "corte" da luz no vidro).
    float rimLine = pow(edge, 14.0) * (0.35 + 0.65 * facing);
    // Contra-luz inferior, bem mais fraca.
    float counter = pow(max(dot(normal, normalize(float2(0.25, 1.0))), 0.0), 4.0)
        * fresnel * 0.22;
    // Sombra interna: fio escuro logo dentro da borda (espessura).
    float innerShadow = smoothstep(0.25, 0.75, edge)
        * (1.0 - smoothstep(0.85, 1.0, edge)) * 0.16;

    float light = (specular * 0.38 + rimLine * 0.34 + counter * 0.7)
        * intensity * (1.0 + selected * 0.45);

    // Franja cromática nas laterais: quente à esquerda, fria à direita.
    float fringe = fresnel * normal.x * 0.05 * intensity;
    float3 rgb = float3(1.0, 0.99, 0.97) * light
        + float3(fringe, 0.0, -fringe);

    // Segmento ativo: brilho central discreto, sem lavar o texto.
    float2 uv = (p - center) / halfSize;
    float centerGlow = selected * 0.05
        * max(1.0 - dot(uv, uv), 0.0);

    float alpha = clamp(light + centerGlow, 0.0, 0.85);
    rgb += float3(centerGlow);

    // Folha: reflexo só no topo, dissolvendo pra baixo.
    float topMask = mix(1.0,
        1.0 - smoothstep(size.y * 0.04, size.y * 0.30, p.y), topOnly);
    alpha *= topMask;
    rgb *= topMask;

    // Sombra interna entra como preto translúcido sobre o véu.
    float shade = innerShadow * intensity * topMask;
    rgb = rgb * (1.0 - shade);
    alpha = clamp(alpha + shade, 0.0, 0.9);

    // Dither só onde há vidro desenhado (centro limpo intacto).
    float dither = (bayer4(p) - 0.46875) / 255.0
        * clamp(alpha * 8.0, 0.0, 1.0);
    rgb += float3(dither);
    alpha = clamp(alpha + dither, 0.0, 0.9);

    return half4(rgb, alpha);
}
"""

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun createLiquidGlassShader(): RuntimeShader =
    RuntimeShader(LIQUID_GLASS_AGSL)

/**
 * Aquece o programa AGSL do vidro fora da main thread na
 * abertura (revisão FPS): compila o SkSL e desenha 4×4px num
 * bitmap descartável, pra primeira pílula/folha não pagar a
 * compilação do shader no meio do primeiro gesto. O programa
 * compilado fica no cache do Skia e é reusado por todas as
 * superfícies (cada uma mantém seu RuntimeShader/uniforms).
 */
fun warmUpLiquidGlassShader() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    runCatching {
        val shader = createLiquidGlassShader()
        shader.setFloatUniform("size", 4f, 4f)
        shader.setFloatUniform("radius", 2f)
        shader.setFloatUniform("intensity", 1f)
        shader.setFloatUniform("selected", 0f)
        shader.setFloatUniform("topOnly", 0f)
        val bitmap = Bitmap.createBitmap(4, 4, Bitmap.Config.ARGB_8888)
        try {
            AndroidCanvas(bitmap).drawRect(
                0f, 0f, 4f, 4f,
                AndroidPaint().apply { this.shader = shader },
            )
        } finally {
            bitmap.recycle()
        }
    }
}

/**
 * Superfície de vidro líquido sobre o véu translúcido: reflexo
 * especular/rim calculado na GPU (AGSL, API 33+), desenhado
 * ANTES do conteúdo — texto e ícones ficam por cima, nítidos.
 * Abaixo da API 33: fallback com fio superior + borda em
 * gradiente (sem gradiente branco sobre a superfície inteira).
 *
 * [cornerRadius]: raio da forma (pílula/barra/toast: valor
 * grande, o shader limita à metade da menor dimensão; folha:
 * 30dp com [topOnly]; botões do topo: 21dp).
 * [intensity]: força do reflexo (folha mais discreta).
 * [selected]: segmento ativo da pílula (vidro mais claro + rim).
 *
 * Usar depois de `clip` + [glassSurface] e antes de
 * [glassBorder]/padding.
 */
@Composable
fun Modifier.liquidGlass(
    cornerRadius: Dp,
    intensity: Float = 1f,
    selected: Boolean = false,
    topOnly: Boolean = false,
): Modifier {
    val shader = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // AGSL pode falhar em GPU/driver específico mesmo na
            // API 33+: sem shader, cai no fallback desenhado abaixo
            // em vez de derrubar a tela.
            runCatching { createLiquidGlassShader() }.getOrNull()
        } else {
            null
        }
    }
    val shaderBrush = remember(shader) {
        shader?.let { ShaderBrush(it) }
    }
    // Fallback (< API 33): pincéis/cores/traço criados uma vez,
    // sem alocação por quadro no drawWithContent.
    val fallbackStroke = remember { Stroke(width = 1.5f) }
    val fallbackTopLight = remember(selected, intensity) {
        Color.White.copy(
            alpha = (if (selected) 0.40f else 0.25f) * intensity,
        )
    }
    val fallbackSelectedVeil = remember {
        Color.White.copy(alpha = 0.06f)
    }
    val fallbackBorder = remember(intensity) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.30f * intensity),
                Color.White.copy(alpha = 0.10f * intensity),
                Color.White.copy(alpha = 0.05f * intensity),
            ),
        )
    }
    return this.drawWithContent {
        if (shader != null && shaderBrush != null) {
            shader.setFloatUniform("size", size.width, size.height)
            shader.setFloatUniform("radius", cornerRadius.toPx())
            shader.setFloatUniform("intensity", intensity)
            shader.setFloatUniform("selected", if (selected) 1f else 0f)
            shader.setFloatUniform("topOnly", if (topOnly) 1f else 0f)
            // topOnly: shader só nos 30% superiores (saída idêntica,
            // ~70% menos pixels na folha).
            if (topOnly) {
                drawRect(
                    brush = shaderBrush,
                    size = Size(size.width, size.height * 0.30f),
                )
            } else {
                drawRect(brush = shaderBrush)
            }
        } else {
            // Sem AGSL: fio de luz no topo + borda em gradiente,
            // só na borda — o centro continua limpo.
            val r = minOf(
                cornerRadius.toPx(),
                size.minDimension / 2f,
            )
            drawRoundRect(
                brush = fallbackBorder,
                topLeft = Offset(0.75f, 0.75f),
                size = Size(size.width - 1.5f, size.height - 1.5f),
                cornerRadius = CornerRadius(r, r),
                style = fallbackStroke,
            )
            val topLightEnd = if (topOnly) size.width else size.width * 0.92f
            drawLine(
                color = fallbackTopLight,
                start = Offset(size.width * 0.08f, 1f),
                end = Offset(topLightEnd, 1f),
                strokeWidth = 1.5f,
            )
            if (selected) {
                drawRect(fallbackSelectedVeil)
            }
        }
        drawContent()
    }
}

/**
 * Borda fina do vidro em gradiente: topo um pouco mais claro que
 * a base. Discreta — quem faz o reflexo é o [liquidGlass]; a
 * borda só separa a superfície do fundo.
 */
@Composable
fun Modifier.glassBorder(shape: Shape, alpha: Float = 0.14f): Modifier {
    val brush = remember(alpha) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = (alpha * 1.6f).coerceAtMost(0.4f)),
                Color.White.copy(alpha = alpha),
                Color.White.copy(alpha = alpha * 0.6f),
            ),
        )
    }
    return this.then(Modifier.border(width = 1.dp, brush = brush, shape = shape))
}

/**
 * Véu da barra de status (body::before do app atual): faixa de
 * altura inset + 10dp EXATA sobre o conteúdo que rola por baixo
 * do relógio/bateria — só o gradiente preto .6→0 (forte até
 * 55%, some no fim), sem desfoque (v0.42: blur removido de
 * todas as superfícies). Não bloqueia toques.
 */
@Composable
fun StatusBarVeil(
    modifier: Modifier = Modifier,
) {
    val inset = WindowInsets.statusBars.asPaddingValues()
        .calculateTopPadding()
    // Gradiente do véu criado uma vez (antes: um Brush novo a
    // cada recomposição do véu).
    val veilBrush = remember {
        Brush.verticalGradient(
            0f to Color.Black.copy(alpha = 0.60f),
            0.55f to Color.Black.copy(alpha = 0.22f),
            1f to Color.Transparent,
        )
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(inset + 10.dp)
            .background(veilBrush)
            .ditherOverlay(),
    )
}

/**
 * Respiro do topo em dp: maior entre barra de status e cutout
 * (safeDrawing) — câmera em furo/gota não cobre o cabeçalho.
 */
@Composable
fun statusBarTopPadding(): Dp =
    WindowInsets.safeDrawing.asPaddingValues().calculateTopPadding()

/**
 * Altura da barra de navegação em dp (safe-area-inset-bottom do
 * atual): com gestos é pequena, com 3 botões ~48dp — pílula, barra
 * do editor, folha e respiros de fim de lista somam isto pra nada
 * ficar atrás dos botões do sistema.
 */
@Composable
fun navigationBarBottomPadding(): Dp =
    WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

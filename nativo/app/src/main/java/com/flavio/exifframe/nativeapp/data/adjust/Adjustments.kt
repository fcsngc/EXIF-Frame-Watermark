package com.flavio.exifframe.nativeapp.data.adjust

import kotlin.math.pow

/**
 * Ajustes de foto (aba Ajustes), na ordem da esteira do app atual
 * (PE_TOOLS): Realçar, Brilho, Contraste, Saturação, Temperatura,
 * Verde-Magenta, Vinheta, Desfoque, Granulado, Gradiente, Exposição,
 * Nitidez — mais Sombras/Realces do nativo no fim (função existente
 * não some).
 *
 * Faixas como lá: Brilho e Contraste -60..80 (inBright/inContrast
 * 40..180 exibidos como valor-100), Saturação -100..120 (inSat
 * 0..220, idem), Vinheta 0..80, Desfoque total 0..4 em passos de 0,5
 * (guardado ×10, 0..40), Granulado/Gradiente/Nitidez e Realçar
 * 0..100 (Gradiente -100..100); os demais -100..100.
 *
 * Pipeline único baseado em ColorMatrix 5×4: [toColorMatrixValues] compõe
 * todos os ajustes numa matriz só, usada IGUAL na prévia Compose
 * (`ColorFilter.colorMatrix`) e na exportação Canvas
 * (`ColorMatrixColorFilter` no Paint da foto) — mesma matemática dos dois
 * lados, o que se vê é o que sai.
 *
 * Ordem de aplicação: temperatura/matiz (escala de canais) → exposição
 * (ganho) → sombras/realces (aproximação afim, ver abaixo) → contraste
 * (ganho em torno do cinza médio) → saturação.
 *
 * Sombras/realces: uma curva dependente da luminância não cabe numa matriz
 * afim, então aqui é aproximação — sombras positivas levantam o preto
 * comprimindo a faixa (ganho menor + offset), sombras negativas aprofundam;
 * realces positivos expandem a partir de um pivô alto, negativos seguram o
 * branco. O efeito vaza um pouco pros meios-tons; a curva de verdade entra
 * com o Cor Pro (GPU) numa fase futura.
 *
 * Vinheta, Desfoque, Granulado, Gradiente e Nitidez não cabem em
 * matriz: rodam por pixel em [AdjustFxEngine], na ordem do atual —
 * matriz → desfoque total (o blur() do filtro CSS de lá, na base) →
 * vinheta → Realçar → Cor Pro → gradiente → desfoque seletivo →
 * nitidez → granulado → marca d'água (ver PhotoPipeline).
 */
data class Adjustments(
    /** Realçar (0–100, padrão 55 ao ligar): motor por pixel à parte. */
    val enhance: Int = 0,
    /** Brilho próprio (-60..80): ganho (100+v)/100, como o brightness() de lá. */
    val brightness: Int = 0,
    val contrast: Int = 0,
    val saturation: Int = 0,
    val temperature: Int = 0,
    val tint: Int = 0,
    /** Vinheta (0..80): gradiente radial escuro, como o inVig de lá. */
    val vignette: Int = 0,
    /**
     * Desfoque (ferramenta única, dois controles como lá — MOT-09):
     * [totalBlur] é o inBlur do modo Total, 0..4 em passos de 0,5
     * guardado ×10 (0..40); [selBlur] é a intensidade do seletivo
     * (Radial/Pincel, 0..30, padrão 12) com [selFeather] (suavidade
     * 0..100, padrão 50) e [selInvert]. Radial: centro normalizado
     * [radX]/[radY] (padrão 0,5/0,45) e raio [radR] como fração do
     * lado menor (0,10..0,85 pelo slider, padrão 0,32; o arraste na
     * borda aceita 0,08..0,90, como lá). Pincel: [brushSize] em %
     * da largura (3..35, padrão 12) e os traços da máscara em
     * [brushStrokes] (pontos normalizados, teto de 2000).
     */
    val blurMode: BlurMode = BlurMode.TOTAL,
    val totalBlur: Int = 0,
    val selBlur: Int = 12,
    val selFeather: Int = 50,
    val selInvert: Boolean = false,
    val radX: Float = 0.5f,
    val radY: Float = 0.45f,
    val radR: Float = 0.32f,
    val brushSize: Int = 12,
    val brushStrokes: List<BrushPoint> = emptyList(),
    /** Granulado (0..100) + painel Tamanho/Rugosidade (padrões 25/50 de lá). */
    val grain: Int = 0,
    val grainSize: Int = 25,
    val grainRoughness: Int = 50,
    /**
     * Gradiente linear: intensidade -100..100, ângulo 0..360, degradê
     * 0..100 e posição da transição [gradientPosition] 0..1 (o gradP
     * de lá, padrão 0,5 — arrastar na foto posiciona).
     */
    val gradient: Int = 0,
    val gradientAngle: Int = 180,
    val gradientFeather: Int = 50,
    val gradientPosition: Float = 0.5f,
    val exposure: Int = 0,
    /** Nitidez (0..100): unsharp só na luminância, como o inSharp de lá. */
    val sharpness: Int = 0,
    val shadows: Int = 0,
    val highlights: Int = 0,
) {
    /** Desfoque total ativo (modo Total com valor > 0)? */
    val hasTotalBlur: Boolean get() = totalBlur > 0

    /**
     * Desfoque seletivo ativo? Radial vale assim que o modo é
     * escolhido com intensidade > 0; Pincel só com máscara pintada
     * (algum traço que mantém nítido), como o __maskHas de lá.
     */
    val hasSelectiveBlur: Boolean
        get() = selBlur > 0 && when (blurMode) {
            BlurMode.TOTAL -> false
            BlurMode.RADIAL -> true
            BlurMode.BRUSH -> brushStrokes.any { !it.erase }
        }

    /** Algum efeito por pixel (fora da matriz) está ativo? */
    val hasPixelFx: Boolean
        get() = enhance > 0 || vignette > 0 || grain > 0 ||
            gradient != 0 || sharpness > 0 ||
            hasTotalBlur || hasSelectiveBlur

    val isIdentity: Boolean get() = this == Identity

    fun valueOf(kind: AdjustmentKind): Int = when (kind) {
        AdjustmentKind.ENHANCE -> enhance
        AdjustmentKind.BRIGHTNESS -> brightness
        AdjustmentKind.CONTRAST -> contrast
        AdjustmentKind.SATURATION -> saturation
        AdjustmentKind.TEMPERATURE -> temperature
        AdjustmentKind.TINT -> tint
        AdjustmentKind.VIGNETTE -> vignette
        AdjustmentKind.BLUR -> totalBlur
        AdjustmentKind.GRAIN -> grain
        AdjustmentKind.GRADIENT -> gradient
        AdjustmentKind.EXPOSURE -> exposure
        AdjustmentKind.SHARPNESS -> sharpness
        AdjustmentKind.SHADOWS -> shadows
        AdjustmentKind.HIGHLIGHTS -> highlights
    }

    fun with(kind: AdjustmentKind, value: Int): Adjustments {
        val v = value.coerceIn(kind.min, kind.max)
        return when (kind) {
            AdjustmentKind.ENHANCE -> copy(enhance = v)
            AdjustmentKind.BRIGHTNESS -> copy(brightness = v)
            AdjustmentKind.CONTRAST -> copy(contrast = v)
            AdjustmentKind.SATURATION -> copy(saturation = v)
            AdjustmentKind.TEMPERATURE -> copy(temperature = v)
            AdjustmentKind.TINT -> copy(tint = v)
            AdjustmentKind.VIGNETTE -> copy(vignette = v)
            AdjustmentKind.BLUR -> copy(totalBlur = v)
            AdjustmentKind.GRAIN -> copy(grain = v)
            AdjustmentKind.GRADIENT -> copy(gradient = v)
            AdjustmentKind.EXPOSURE -> copy(exposure = v)
            AdjustmentKind.SHARPNESS -> copy(sharpness = v)
            AdjustmentKind.SHADOWS -> copy(shadows = v)
            AdjustmentKind.HIGHLIGHTS -> copy(highlights = v)
        }
    }

    /** Matriz 5×4 (20 valores, linha a linha) com todos os ajustes compostos. */
    fun toColorMatrixValues(): FloatArray {
        var m = identityColorMatrix()

        // Temperatura: positivo esquenta (sobe vermelho, desce azul).
        if (temperature != 0) {
            val t = temperature / 100f
            m = multiplyColorMatrices(channelScaleMatrix(1f + 0.25f * t, 1f + 0.05f * t, 1f - 0.25f * t), m)
        }
        // Matiz: positivo puxa pro magenta (desce verde), negativo pro verde.
        if (tint != 0) {
            val t = tint / 100f
            m = multiplyColorMatrices(channelScaleMatrix(1f + 0.08f * t, 1f - 0.20f * t, 1f + 0.08f * t), m)
        }
        // Exposição: ganho multiplicativo, ±1 EV nos extremos.
        if (exposure != 0) {
            val gain = 2.0.pow(exposure / 100.0).toFloat()
            m = multiplyColorMatrices(channelScaleMatrix(gain, gain, gain), m)
        }
        // Sombras (aproximação afim): positivo levanta o preto comprimindo;
        // negativo aprofunda.
        if (shadows != 0) {
            val s = shadows / 100f
            val gain = 1f - 0.25f * s
            val offset = 42f * s
            m = multiplyColorMatrices(gainOffsetMatrix(gain, offset), m)
        }
        // Realces (aproximação afim): pivô alto — positivo expande o topo,
        // negativo segura o branco.
        if (highlights != 0) {
            val h = highlights / 100f
            val gain = 1f + 0.30f * h
            val offset = -58f * h
            m = multiplyColorMatrices(gainOffsetMatrix(gain, offset), m)
        }
        // Brilho: ganho direto (100+v)/100, como o brightness() do CSS
        // de lá (inBright 40..180) — ferramenta própria, separada da
        // Exposição em EV.
        if (brightness != 0) {
            val gain = (100 + brightness) / 100f
            m = multiplyColorMatrices(channelScaleMatrix(gain, gain, gain), m)
        }
        // Contraste: ganho em torno do cinza médio (127,5).
        if (contrast != 0) {
            val factor = 1f + contrast / 100f
            m = multiplyColorMatrices(gainOffsetMatrix(factor, 127.5f * (1f - factor)), m)
        }
        // Saturação: mesma matriz do ColorMatrix.setSaturation do Android.
        if (saturation != 0) {
            m = multiplyColorMatrices(saturationColorMatrix(1f + saturation / 100f), m)
        }
        return m
    }

    companion object {
        val Identity = Adjustments()
    }
}

/**
 * Ajustes exibidos na esteira da aba Ajustes, na ordem do app atual
 * (PE_TOOLS — Desfoque entre Vinheta e Granulado), com Sombras/Realces
 * do nativo no fim. [min]/[max] são a faixa do slider grande de cada
 * um (Desfoque: 0..40 = 0,0..4,0 ×10, passos de 5 = 0,5).
 */
enum class AdjustmentKind(
    val label: String,
    val glyph: String,
    val min: Int = -100,
    val max: Int = 100,
) {
    ENHANCE("Realçar", "✦", 0, 100),
    BRIGHTNESS("Brilho", "☀", -60, 80),
    // inContrast 40..180 e inSat 0..220 do atual, exibidos valor-100.
    CONTRAST("Contraste", "◐", -60, 80),
    SATURATION("Saturação", "◎", -100, 120),
    TEMPERATURE("Temperatura", "♨"),
    TINT("Verde-Magenta", "❀"),
    VIGNETTE("Vinheta", "▣", 0, 80),
    BLUR("Desfoque", "◌", 0, 40),
    GRAIN("Granulado", "⁚", 0, 100),
    GRADIENT("Gradiente", "◪"),
    EXPOSURE("Exposição", "◐"),
    SHARPNESS("Nitidez", "△", 0, 100),
    SHADOWS("Sombras", "☾"),
    HIGHLIGHTS("Realces", "☆"),
}

/** Modo do Desfoque (state.blurMode de lá: 'full'/'radial'/'brush'). */
enum class BlurMode { TOTAL, RADIAL, BRUSH }

/**
 * Um ponto da máscara do pincel, normalizado sobre a foto (0..1):
 * [radius] como fração da largura (brushSize/100/2 ao pintar, como o
 * rad = brushSize% × largura/2 de lá) e [erase] = traço "Desfocar"
 * (apaga máscara) em vez de "Manter nítido". Pontos consecutivos do
 * mesmo tipo são ligados por linha ao rasterizar, como o stroke de lá.
 */
data class BrushPoint(
    val x: Float,
    val y: Float,
    val radius: Float,
    val erase: Boolean,
) {
    companion object {
        /** Teto de pontos da máscara (histórico/memória sob controle). */
        const val MAX_POINTS = 2000
    }
}

// --- Álgebra de matrizes 5×4 (afim, última linha implícita 0 0 0 1 0) ---

internal fun identityColorMatrix(): FloatArray = floatArrayOf(
    1f, 0f, 0f, 0f, 0f,
    0f, 1f, 0f, 0f, 0f,
    0f, 0f, 1f, 0f, 0f,
    0f, 0f, 0f, 1f, 0f,
)

/** Compõe: resultado = [a] aplicado DEPOIS de [b]. */
internal fun multiplyColorMatrices(a: FloatArray, b: FloatArray): FloatArray {
    val out = FloatArray(20)
    for (row in 0 until 4) {
        for (col in 0 until 5) {
            var sum = if (col == 4) a[row * 5 + 4] else 0f
            for (k in 0 until 4) {
                sum += a[row * 5 + k] * b[k * 5 + col]
            }
            out[row * 5 + col] = sum
        }
    }
    return out
}

internal fun channelScaleMatrix(r: Float, g: Float, b: Float): FloatArray = floatArrayOf(
    r, 0f, 0f, 0f, 0f,
    0f, g, 0f, 0f, 0f,
    0f, 0f, b, 0f, 0f,
    0f, 0f, 0f, 1f, 0f,
)

internal fun gainOffsetMatrix(gain: Float, offset: Float): FloatArray = floatArrayOf(
    gain, 0f, 0f, 0f, offset,
    0f, gain, 0f, 0f, offset,
    0f, 0f, gain, 0f, offset,
    0f, 0f, 0f, 1f, 0f,
)

internal fun saturationColorMatrix(s: Float): FloatArray {
    val inv = 1f - s
    val r = 0.213f * inv
    val g = 0.715f * inv
    val b = 0.072f * inv
    return floatArrayOf(
        r + s, g, b, 0f, 0f,
        r, g + s, b, 0f, 0f,
        r, g, b + s, 0f, 0f,
        0f, 0f, 0f, 1f, 0f,
    )
}

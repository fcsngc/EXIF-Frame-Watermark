package com.flavio.exifframe.nativeapp.data.filter

import com.flavio.exifframe.nativeapp.data.adjust.Adjustments
import com.flavio.exifframe.nativeapp.data.adjust.channelScaleMatrix
import com.flavio.exifframe.nativeapp.data.adjust.gainOffsetMatrix
import com.flavio.exifframe.nativeapp.data.adjust.identityColorMatrix
import com.flavio.exifframe.nativeapp.data.adjust.multiplyColorMatrices
import com.flavio.exifframe.nativeapp.data.adjust.saturationColorMatrix
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

/**
 * Filtros de foto (aba Filtros), espelhando o app atual: 20 looks em 5
 * categorias (Básico/Retrato/Paisagem/Momento/Mais), cada um com a receita
 * CSS exata do `FILTER_FX` de lá convertida pra ColorMatrix 5×4 (matrizes
 * padrão do CSS Filter Effects: grayscale/sepia/saturate/hue-rotate).
 * Não há slider de intensidade lá — o ajuste por filtro é o painel
 * **Tom/Cor** ([FilterTone]), guardado por filtro.
 *
 * Ordem no pipeline de cor (igual lá): **filtro → Tom/Cor → ajustes
 * manuais**, compostos numa matriz só pra prévia e exportação
 * ([combinedColorMatrix]) — o que se vê é o que sai.
 */
enum class FilterCategory { BASICO, RETRATO, PAISAGEM, MOMENTO, MAIS }

/**
 * Tom/Cor de um filtro (-100..100 cada), guardado por filtro como o
 * `state.filterTC` do atual — mas calibrado pelo comportamento da
 * referência (galeria, 2026-12-15): **Tom é quente/frio** (balanço de
 * canais, positivo esquenta e negativo esfria) e **Cor é a força**
 * (saturação). Antes o Tom era hue-rotate de ±35° (herança do web) e
 * nos extremos a foto ficava rosa/ciano ou verde/amarela; agora mesmo
 * em ±100/±100 o resultado é um quente/frio sutil, sem girar matiz.
 * Curva suave (expoente 1,25): o meio do pad mexe pouco e a força só
 * aparece perto das bordas. Em 0/0 o filtro fica como é.
 */
data class FilterTone(val tone: Int = 0, val color: Int = 0) {
    val isZero: Boolean get() = tone == 0 && color == 0

    fun clamped(): FilterTone = FilterTone(
        tone.coerceIn(-100, 100),
        color.coerceIn(-100, 100),
    )

    companion object {
        val Zero = FilterTone()
    }
}

/**
 * Curva suave do Tom/Cor: -100..100 → -1..1 com expoente 1,25, pra o
 * meio do pad ser delicado e o extremo continuar sutil.
 */
private fun softCurve(value: Int): Float {
    val x = value.coerceIn(-100, 100) / 100f
    return sign(x) * abs(x).pow(1.25f)
}

class PhotoFilter(
    val id: String,
    val displayName: String,
    val category: FilterCategory,
    private val fullStrength: FloatArray,
) {
    val isOriginal: Boolean get() = id == ORIGINAL_ID

    /** Matriz do filtro com o Tom/Cor guardado dele aplicado depois. */
    fun matrixWith(tone: FilterTone): FloatArray {
        var m = fullStrength
        if (tone.tone != 0) {
            // Quente/frio por ganho de canal (sem hue-rotate): no
            // extremo, R ±14% e B ∓16% — quente dourado de um lado,
            // frio limpo do outro, sem rosa/verde.
            val t = softCurve(tone.tone)
            m = multiplyColorMatrices(
                channelScaleMatrix(1f + 0.14f * t, 1f + 0.03f * t, 1f - 0.16f * t),
                m,
            )
        }
        if (tone.color != 0) {
            // Força contida: saturação entre 0,78× e 1,22× (antes
            // 0,65×–1,35× estourava junto com o giro de matiz).
            val c = softCurve(tone.color)
            m = multiplyColorMatrices(saturationColorMatrix(1f + 0.22f * c), m)
        }
        return m
    }

    companion object {
        /** Id do Original no app atual (`filterPreset: 'none'`). */
        const val ORIGINAL_ID = "none"
    }
}

/** Matriz final da foto: filtro + Tom/Cor dele, depois ajustes manuais. */
fun combinedColorMatrix(
    filter: PhotoFilter,
    tone: FilterTone,
    adjustments: Adjustments,
): FloatArray = multiplyColorMatrices(
    adjustments.toColorMatrixValues(),
    filter.matrixWith(tone),
)

fun FloatArray.isIdentityColorMatrix(): Boolean =
    contentEquals(identityColorMatrix())

// --- Primitivas CSS (Filter Effects) como matrizes, na ordem escrita ---

private fun recipe(vararg steps: FloatArray): FloatArray {
    var m = identityColorMatrix()
    for (step in steps) m = multiplyColorMatrices(step, m)
    return m
}

private fun brightness(v: Float) = channelScaleMatrix(v, v, v)

private fun contrast(v: Float) = gainOffsetMatrix(v, 127.5f * (1f - v))

private fun saturate(v: Float) = saturationColorMatrix(v)

/** Interpola a identidade em direção a [target] por [amount] (0–1). */
private fun mixToIdentity(target: FloatArray, amount: Float): FloatArray {
    val identity = identityColorMatrix()
    return FloatArray(20) { i -> identity[i] + (target[i] - identity[i]) * amount }
}

/** grayscale(amount): luminância Rec. 709, como no CSS. */
private fun grayscale(amount: Float): FloatArray = mixToIdentity(
    floatArrayOf(
        0.2126f, 0.7152f, 0.0722f, 0f, 0f,
        0.2126f, 0.7152f, 0.0722f, 0f, 0f,
        0.2126f, 0.7152f, 0.0722f, 0f, 0f,
        0f, 0f, 0f, 1f, 0f,
    ),
    amount,
)

/** sepia(amount): matriz sépia do CSS Filter Effects. */
private fun sepia(amount: Float): FloatArray = mixToIdentity(
    floatArrayOf(
        0.393f, 0.769f, 0.189f, 0f, 0f,
        0.349f, 0.686f, 0.168f, 0f, 0f,
        0.272f, 0.534f, 0.131f, 0f, 0f,
        0f, 0f, 0f, 1f, 0f,
    ),
    amount,
)

/** hue-rotate(deg): matriz do CSS Filter Effects. */
internal fun hueRotateMatrix(degrees: Float): FloatArray {
    val rad = Math.toRadians(degrees.toDouble())
    val c = cos(rad).toFloat()
    val s = sin(rad).toFloat()
    return floatArrayOf(
        0.213f + c * 0.787f - s * 0.213f,
        0.715f - c * 0.715f - s * 0.715f,
        0.072f - c * 0.072f + s * 0.928f, 0f, 0f,
        0.213f - c * 0.213f + s * 0.143f,
        0.715f + c * 0.285f + s * 0.140f,
        0.072f - c * 0.072f - s * 0.283f, 0f, 0f,
        0.213f - c * 0.213f - s * 0.787f,
        0.715f - c * 0.715f + s * 0.715f,
        0.072f + c * 0.928f + s * 0.072f, 0f, 0f,
        0f, 0f, 0f, 1f, 0f,
    )
}

object FilterCatalog {
    /** Os 20 filtros do app atual, na ordem e nas categorias de lá. */
    val filters: List<PhotoFilter> = listOf(
        // Básico
        PhotoFilter(PhotoFilter.ORIGINAL_ID, "Original", FilterCategory.BASICO, identityColorMatrix()),
        PhotoFilter("bw", "Preto & Branco", FilterCategory.BASICO, recipe(grayscale(1f))),
        PhotoFilter(
            "vintage", "Vintage", FilterCategory.BASICO,
            recipe(sepia(0.45f), contrast(0.92f), brightness(1.05f)),
        ),
        PhotoFilter(
            "warm", "Quente", FilterCategory.BASICO,
            recipe(sepia(0.28f), saturate(1.25f), brightness(1.03f)),
        ),
        PhotoFilter(
            "cool", "Frio", FilterCategory.BASICO,
            recipe(hueRotateMatrix(-12f), saturate(1.1f), brightness(1.02f)),
        ),
        PhotoFilter(
            "drama", "Dramático", FilterCategory.BASICO,
            recipe(contrast(1.3f), saturate(1.2f), brightness(0.94f)),
        ),
        // Retrato
        PhotoFilter(
            "iluminado", "Iluminado", FilterCategory.RETRATO,
            recipe(brightness(1.13f), contrast(0.93f), saturate(1.14f), sepia(0.14f)),
        ),
        PhotoFilter(
            "porcelana", "Porcelana", FilterCategory.RETRATO,
            recipe(brightness(1.1f), contrast(0.88f), saturate(0.8f), sepia(0.07f)),
        ),
        PhotoFilter(
            "suave", "Suave", FilterCategory.RETRATO,
            recipe(brightness(1.06f), contrast(0.9f), saturate(0.94f)),
        ),
        PhotoFilter(
            "rose", "Rosé", FilterCategory.RETRATO,
            recipe(sepia(0.2f), saturate(1.18f), hueRotateMatrix(-10f), brightness(1.05f), contrast(0.97f)),
        ),
        // Paisagem
        PhotoFilter(
            "rico", "Rico", FilterCategory.PAISAGEM,
            recipe(saturate(1.48f), contrast(1.13f), brightness(1.02f)),
        ),
        PhotoFilter(
            "petroleo", "Azul-petróleo", FilterCategory.PAISAGEM,
            recipe(hueRotateMatrix(-16f), saturate(1.28f), contrast(1.09f), brightness(0.99f)),
        ),
        PhotoFilter(
            "cibernetico", "Cibernético", FilterCategory.PAISAGEM,
            recipe(saturate(1.55f), contrast(1.2f), hueRotateMatrix(14f), brightness(1.01f)),
        ),
        PhotoFilter(
            "esmeralda", "Esmeralda", FilterCategory.PAISAGEM,
            recipe(saturate(1.32f), contrast(1.06f), hueRotateMatrix(9f), brightness(1.03f)),
        ),
        // Momento
        PhotoFilter(
            "pretoouro", "Preto e Dourado", FilterCategory.MOMENTO,
            recipe(grayscale(0.5f), sepia(0.55f), contrast(1.16f), brightness(1.03f), saturate(1.25f)),
        ),
        PhotoFilter(
            "entardecer", "Entardecer", FilterCategory.MOMENTO,
            recipe(sepia(0.38f), saturate(1.32f), hueRotateMatrix(-12f), contrast(1.06f)),
        ),
        PhotoFilter(
            "neon", "Neon", FilterCategory.MOMENTO,
            recipe(saturate(1.62f), contrast(1.24f), brightness(0.95f), hueRotateMatrix(-8f)),
        ),
        // Mais
        PhotoFilter(
            "filme", "Filme", FilterCategory.MAIS,
            recipe(sepia(0.24f), contrast(0.94f), saturate(0.86f), brightness(1.04f)),
        ),
        PhotoFilter(
            "desbotado", "Desbotado", FilterCategory.MAIS,
            recipe(saturate(0.6f), contrast(0.89f), brightness(1.09f)),
        ),
        PhotoFilter(
            "monoazul", "Mono Azul", FilterCategory.MAIS,
            recipe(grayscale(1f), sepia(0.45f), hueRotateMatrix(182f), saturate(1.7f), contrast(1.04f), brightness(1.01f)),
        ),
    )

    val original: PhotoFilter get() = filters.first()

    fun byId(id: String): PhotoFilter =
        filters.firstOrNull { it.id == id } ?: original

    fun inCategory(category: FilterCategory): List<PhotoFilter> =
        filters.filter { it.category == category }
}

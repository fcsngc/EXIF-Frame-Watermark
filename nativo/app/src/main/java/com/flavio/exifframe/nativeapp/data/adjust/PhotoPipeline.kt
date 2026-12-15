package com.flavio.exifframe.nativeapp.data.adjust

import android.app.ActivityManager
import android.content.Context
import android.graphics.Bitmap
import com.flavio.exifframe.nativeapp.data.colorpro.CorProCatalog
import com.flavio.exifframe.nativeapp.data.colorpro.CorProEngine
import com.flavio.exifframe.nativeapp.data.colorpro.CorProState
import com.flavio.exifframe.nativeapp.data.colorpro.HaldClut
import com.flavio.exifframe.nativeapp.data.watermark.Watermark
import com.flavio.exifframe.nativeapp.data.watermark.drawOn
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Pipeline de cor/efeitos da foto, UMA implementação pra prévia e pra
 * exportação (o que se vê é o que sai), na ordem do app atual:
 *
 * matriz combinada (filtro → ajustes, incl. Brilho) → Desfoque
 * total (o blur() do filtro CSS de lá, na base) → Vinheta → Realçar
 * → Cor Pro → Gradiente linear → Desfoque seletivo → Nitidez →
 * Granulado → marca d'água → (moldura, fora daqui).
 *
 * É a ordem do atual: o inBlur entra no getFilterString da base
 * (antes de vinheta/Cor Pro) e o __applySelectiveBlur roda dentro do
 * __applyPhotoFx, depois do __applyGradient e antes do
 * __applySharpen/__applyGrain.
 *
 * Só roda quando algum efeito por pixel está ativo; sem nenhum, a
 * matriz vai direto no desenho da moldura (ColorFilter), como antes.
 * [bitmap] precisa ser mutável — quem chama garante a cópia.
 */
object PhotoPipeline {

    private val IDENTITY_MATRIX = floatArrayOf(
        1f, 0f, 0f, 0f, 0f,
        0f, 1f, 0f, 0f, 0f,
        0f, 0f, 1f, 0f, 0f,
        0f, 0f, 0f, 1f, 0f,
    )

    /** Precisa da passada por pixel? (senão a matriz basta) */
    fun needsPixelPass(
        adjustments: Adjustments,
        enhanceOverride: Int? = null,
        corPro: CorProState,
        watermark: Watermark,
    ): Boolean =
        (enhanceOverride ?: adjustments.enhance) > 0 ||
            adjustments.vignette > 0 || adjustments.gradient != 0 ||
            adjustments.sharpness > 0 || adjustments.grain > 0 ||
            adjustments.hasTotalBlur || adjustments.hasSelectiveBlur ||
            corPro.isActive || watermark.isActive

    /**
     * Prévia processada a partir de [source] (que NÃO é modificado):
     * devolve um bitmap novo, mutável, já com a passada por pixel —
     * quem chama é dono e recicla ao trocar, como hoje.
     *
     * [maxDimension] > 0 limita o lado maior do bitmap de trabalho
     * ao tamanho em que a foto é exibida (px reais da área da foto
     * no cartão): a redução acontece ANTES da passada, então todo
     * o trabalho por pixel (Cor Pro/Realçar/desfoque/nitidez/
     * granulado) roda na resolução de tela, não na do bitmap de
     * prévia (até 2048 px num aparelho forte, pra uma foto exibida
     * com ~1000 px de largura — ~4× menos pixels por tick).
     * Os efeitos são relativos à resolução por desenho (raios e
     * célula do grão escalam com a largura), então o visual se
     * mantém; nitidez/grão fino ficam na escala do pixel exibido,
     * que é o que o usuário vê. A exportação NÃO usa isto: continua
     * [processInPlace] em resolução original, saída idêntica.
     *
     * [maxDimension] = 0 (padrão) = comportamento atual: cópia em
     * tamanho cheio da prévia + [processInPlace].
     */
    fun processPreview(
        context: Context,
        source: Bitmap,
        colorMatrixValues: FloatArray,
        adjustments: Adjustments,
        enhanceOverride: Int? = null,
        corPro: CorProState,
        watermark: Watermark,
        maxDimension: Int = 0,
        photoToken: String = "",
    ): Bitmap {
        val work = previewWorkBitmap(source, maxDimension)
        try {
            processInPlace(
                context, work, colorMatrixValues, adjustments,
                enhanceOverride = enhanceOverride,
                corPro = corPro, watermark = watermark,
                photoToken = photoToken,
            )
        } catch (t: Throwable) {
            if (!work.isRecycled) work.recycle()
            throw t
        }
        return work
    }

    /** Cópia mutável de [source], reduzida pro teto se ele valer. */
    private fun previewWorkBitmap(source: Bitmap, maxDimension: Int): Bitmap {
        val maxSide = max(source.width, source.height)
        if (maxDimension <= 0 || maxSide <= maxDimension) {
            return source.copy(Bitmap.Config.ARGB_8888, true)
        }
        val scale = maxDimension.toFloat() / maxSide
        val scaled = Bitmap.createScaledBitmap(
            source,
            (source.width * scale).roundToInt().coerceAtLeast(1),
            (source.height * scale).roundToInt().coerceAtLeast(1),
            true,
        )
        if (scaled.isMutable) return scaled
        val copy = scaled.copy(Bitmap.Config.ARGB_8888, true)
        if (copy !== scaled) scaled.recycle()
        return copy
    }

    fun processInPlace(
        context: Context,
        bitmap: Bitmap,
        colorMatrixValues: FloatArray,
        adjustments: Adjustments,
        enhanceOverride: Int? = null,
        corPro: CorProState,
        watermark: Watermark,
        // Prévia interativa (arrasto): granulado em Float e abort
        // cooperativo quando uma passada mais nova já chegou. A
        // exportação nunca usa fastPreview — matemática exata.
        fastPreview: Boolean = false,
        shouldAbort: () -> Boolean = { false },
        // Identidade estável da foto (Uri) pro seed do Granulado,
        // o papel do __imgToken de lá: prévia e exportação da mesma
        // foto passam o mesmo token e têm o mesmo grão.
        photoToken: String = "",
    ) {
        fun abortIfStale() {
            if (shouldAbort()) {
                throw kotlinx.coroutines.CancellationException("passada velha")
            }
        }
        abortIfStale()
        val enhance = enhanceOverride ?: adjustments.enhance
        val cube = CorProCatalog.lookById(corPro.lookId)
            ?.let { HaldClut.cube(context, it) }
        val matrixIsIdentity = colorMatrixValues.contentEquals(IDENTITY_MATRIX)
        // Matriz primeiro (com a Cor Pro junto só quando nada entra
        // entre os dois — desfoque total/vinheta/Realçar alimentam a
        // Cor Pro, como lá).
        if (adjustments.vignette > 0 || enhance > 0 ||
            adjustments.hasTotalBlur
        ) {
            if (!matrixIsIdentity) {
                CorProEngine.processInPlace(
                    bitmap, colorMatrixValues, CorProState.Default, null,
                    shouldAbort = shouldAbort,
                )
            }
            AdjustFxEngine.totalBlurInPlace(bitmap, adjustments.totalBlur, shouldAbort)
            AdjustFxEngine.vignetteInPlace(bitmap, adjustments.vignette)
            EnhanceEngine.processInPlace(
                bitmap, enhance,
                maxTilePixels = enhanceTileCap(context),
                shouldAbort = shouldAbort,
            )
            if (corPro.isActive) {
                CorProEngine.processInPlace(
                    bitmap, IDENTITY_MATRIX, corPro, cube,
                    shouldAbort = shouldAbort,
                )
            }
        } else if (corPro.isActive || !matrixIsIdentity) {
            CorProEngine.processInPlace(
                bitmap, colorMatrixValues, corPro, cube,
                shouldAbort = shouldAbort,
            )
        }
        AdjustFxEngine.gradientInPlace(
            bitmap,
            adjustments.gradient,
            adjustments.gradientAngle,
            adjustments.gradientFeather,
            adjustments.gradientPosition,
        )
        // Desfoque seletivo depois do gradiente, antes da nitidez —
        // o __applyPhotoFx de lá (gradiente → seletivo → nitidez → grão).
        AdjustFxEngine.selectiveBlurInPlace(bitmap, adjustments, shouldAbort)
        AdjustFxEngine.sharpenInPlace(bitmap, adjustments.sharpness, shouldAbort)
        abortIfStale()
        AdjustFxEngine.grainInPlace(
            bitmap,
            adjustments.grain,
            adjustments.grainSize,
            adjustments.grainRoughness,
            photoToken,
            fastPreview = fastPreview,
            shouldAbort = shouldAbort,
        )
        // Marca d'água depois da cor, antes da moldura, como lá.
        watermark.drawOn(bitmap)
    }

    /**
     * Teto do tile do Realçar pela classe de memória (mesmo proxy
     * do teto de prévia do PhotoLoader): low-RAM/≤128 MB mantém a
     * proteção da v0.24 (~1,6 MP, buffers ~32 MB); ≤256 MB sobe
     * pra ~3,2 MP (~64 MB) e acima pra ~4,8 MP (~96 MB), com
     * núcleo maior e menos halo recalculado por pixel.
     */
    private fun enhanceTileCap(context: Context): Int {
        val am = context.getSystemService(ActivityManager::class.java)
        val memoryClass = am?.memoryClass ?: 256
        return when {
            am?.isLowRamDevice == true || memoryClass <= 128 -> 1_600_000
            memoryClass <= 256 -> 3_200_000
            else -> 4_800_000
        }
    }
}

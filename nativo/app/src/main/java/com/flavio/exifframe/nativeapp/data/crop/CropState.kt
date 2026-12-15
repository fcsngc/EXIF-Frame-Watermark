package com.flavio.exifframe.nativeapp.data.crop

import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.Canvas
import android.graphics.Paint
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/** Proporções do recorte, como no app atual. [ratio] = largura/altura. */
enum class CropAspect(val label: String, val ratio: Float?) {
    // Ordem dos cartões do atual (PE_CROPS).
    LIVRE("Livre", null),
    ORIGINAL("Original", null), // proporção da própria foto (já girada)
    SQUARE("1:1", 1f),
    PORTRAIT_3_4("3:4", 3f / 4f),
    LANDSCAPE_4_3("4:3", 4f / 3f),
    PORTRAIT_4_5("4:5", 4f / 5f),
    PORTRAIT_9_16("9:16", 9f / 16f),
    LANDSCAPE_3_2("3:2", 3f / 2f),
    LANDSCAPE_16_9("16:9", 16f / 9f),
}

/**
 * Recorte da foto: retângulo normalizado (0–1) no espaço da foto já girada
 * + rotação em quartos de volta (sentido horário). O mesmo retângulo vale
 * pra prévia (bitmap amostrado) e pra exportação (pixels em resolução
 * original) — o que se enquadra é o que sai.
 *
 * Ordem do pipeline: **recorte → filtro → ajustes → moldura**. O EXIF não
 * muda com o recorte; a resolução exportada é a da região recortada, na
 * densidade original.
 *
 * Zoom da pinça: 1× é o maior retângulo da proporção escolhida que cabe na
 * foto; o limite é 4×, como no app atual.
 */
data class CropState(
    val rotationQuarters: Int = 0,
    /** Endireitar fino em graus (-45..45, como o slider do atual). */
    val fineRotation: Int = 0,
    /** Espelhar horizontal/vertical, como os botões do atual. */
    val flipH: Boolean = false,
    val flipV: Boolean = false,
    val aspect: CropAspect = CropAspect.LIVRE,
    val left: Float = 0f,
    val top: Float = 0f,
    val width: Float = 1f,
    val height: Float = 1f,
) {
    val isIdentity: Boolean
        get() = rotationQuarters == 0 && fineRotation == 0 && !flipH && !flipV &&
            left == 0f && top == 0f && width == 1f && height == 1f

    /** Proporção (largura/altura) da foto depois da rotação. */
    fun rotatedAspect(photoAspect: Float): Float =
        if (rotationQuarters % 2 == 0) photoAspect else 1f / photoAspect

    /** Proporção alvo do retângulo; null = livre (mantém a forma atual). */
    private fun targetRatio(photoAspect: Float): Float? = when (aspect) {
        CropAspect.LIVRE -> null
        CropAspect.ORIGINAL -> rotatedAspect(photoAspect)
        else -> aspect.ratio
    }

    /**
     * Maior retângulo normalizado (largura, altura) com a proporção alvo que
     * cabe na foto girada. No Livre, o teto é a foto inteira.
     */
    private fun maxSize(photoAspect: Float): Pair<Float, Float> {
        val ratio = targetRatio(photoAspect) ?: return 1f to 1f
        // wn/hn = ratio / fotoAspect (coordenadas normalizadas).
        val k = ratio / rotatedAspect(photoAspect)
        return if (k >= 1f) 1f to (1f / k) else k to 1f
    }

    /** Zoom atual em relação ao maior retângulo da proporção (1–4×). */
    fun zoom(photoAspect: Float): Float {
        val (maxW, _) = maxSize(photoAspect)
        return (maxW / width).coerceIn(1f, MAX_ZOOM)
    }

    /** Mantém o retângulo dentro da foto e o tamanho dentro do zoom 1–4×. */
    private fun clamped(photoAspect: Float): CropState {
        val (maxW, maxH) = maxSize(photoAspect)
        val ratio = targetRatio(photoAspect)
        var w = width
        var h = height
        if (ratio != null) {
            // Proporção fixa: a largura manda, a altura acompanha.
            w = w.coerceIn(maxW / MAX_ZOOM, maxW)
            h = w * maxH / maxW
        } else {
            w = w.coerceIn(MIN_FRACTION, 1f)
            h = h.coerceIn(MIN_FRACTION, 1f)
        }
        return copy(
            width = w,
            height = h,
            left = left.coerceIn(0f, 1f - w),
            top = top.coerceIn(0f, 1f - h),
        )
    }

    /** Troca a proporção: maior retângulo dela, centrado no recorte atual. */
    fun withAspect(newAspect: CropAspect, photoAspect: Float): CropState {
        val cx = left + width / 2f
        val cy = top + height / 2f
        val changed = copy(aspect = newAspect)
        val (maxW, maxH) = changed.maxSize(photoAspect)
        return changed.copy(
            width = maxW,
            height = maxH,
            left = cx - maxW / 2f,
            top = cy - maxH / 2f,
        ).clamped(photoAspect)
    }

    /**
     * Gesto da prévia: pinça ([zoomFactor] > 1 aproxima) em volta do ponto
     * [centroidX]/[centroidY] normalizado, e arrasto da foto
     * ([panX]/[panY] normalizados — arrastar a foto pra direita move a
     * janela pra esquerda, como segurar a foto de verdade).
     */
    fun transformed(
        photoAspect: Float,
        centroidX: Float,
        centroidY: Float,
        panX: Float,
        panY: Float,
        zoomFactor: Float,
    ): CropState {
        val (maxW, maxH) = maxSize(photoAspect)
        // Nova largura pelo zoom, respeitando 1–4× (no Livre, o teto é a
        // forma atual crescer até encostar na borda da foto).
        val newWidth = if (targetRatio(photoAspect) != null) {
            (width / zoomFactor).coerceIn(maxW / MAX_ZOOM, maxW)
        } else {
            val scaleCap = minOf(1f / width, 1f / height)
            val scale = (1f / zoomFactor).coerceIn(
                maxOf(1f / MAX_ZOOM, MIN_FRACTION / width, MIN_FRACTION / height),
                scaleCap,
            )
            width * scale
        }
        val scale = newWidth / width
        val newHeight = height * scale
        // O ponto sob os dedos continua sob os dedos.
        val newLeft = centroidX - (centroidX - left) * scale - panX
        val newTop = centroidY - (centroidY - top) * scale - panY
        return copy(left = newLeft, top = newTop, width = newWidth, height = newHeight)
            .clamped(photoAspect)
    }

    /** Arrasta um canto (só no Livre): move as bordas daquele canto. */
    fun cornerDragged(
        photoAspect: Float,
        right: Boolean,
        bottom: Boolean,
        dx: Float,
        dy: Float,
    ): CropState {
        var l = left
        var t = top
        var r = left + width
        var b = top + height
        if (right) r = (r + dx).coerceIn(l + MIN_FRACTION, 1f)
        else l = (l + dx).coerceIn(0f, r - MIN_FRACTION)
        if (bottom) b = (b + dy).coerceIn(t + MIN_FRACTION, 1f)
        else t = (t + dy).coerceIn(0f, b - MIN_FRACTION)
        return copy(left = l, top = t, width = r - l, height = b - t)
            .clamped(photoAspect)
    }

    /** Gira a foto 90° no sentido horário, levando o recorte junto. */
    fun rotated(photoAspect: Float): CropState {
        // Ponto (x, y) da foto girada vira (1 - y, x) na nova orientação.
        val turned = copy(
            rotationQuarters = (rotationQuarters + 1) % 4,
            left = 1f - top - height,
            top = left,
            width = height,
            height = width,
        )
        // Proporção fixa continua valendo na nova orientação (recentraliza);
        // Livre/Original acompanham a forma girada.
        return if (turned.aspect.ratio != null) {
            turned.withAspect(turned.aspect, photoAspect)
        } else {
            turned.clamped(photoAspect)
        }
    }

    /** Gira a foto 90° no sentido anti-horário, levando o recorte junto. */
    fun rotatedCcw(photoAspect: Float): CropState {
        // Ponto (x, y) da foto girada vira (y, 1 - x) na nova orientação.
        val turned = copy(
            rotationQuarters = (rotationQuarters + 3) % 4,
            left = top,
            top = 1f - left - width,
            width = height,
            height = width,
        )
        return if (turned.aspect.ratio != null) {
            turned.withAspect(turned.aspect, photoAspect)
        } else {
            turned.clamped(photoAspect)
        }
    }

    /** Centralizar: maior janela da proporção, no centro (zoom 1×). */
    fun centered(photoAspect: Float): CropState {
        val (maxW, maxH) = maxSize(photoAspect)
        return copy(
            width = maxW,
            height = maxH,
            left = (1f - maxW) / 2f,
            top = (1f - maxH) / 2f,
        ).clamped(photoAspect)
    }

    fun reset(): CropState = CropState()

    /**
     * Aplica rotação + recorte num bitmap (prévia ou resolução original).
     * Devolve o próprio bitmap quando não há nada a fazer; quem chama é
     * dono do resultado e pode reciclá-lo se for outro objeto.
     */
    /**
     * Foto com quartos de volta + espelhos + endireitar aplicados, nas
     * mesmas dimensões da foto girada: o endireitar amplia a foto pelo
     * fator de cobertura (como o `cf` do atual) pra não sobrar canto
     * vazio. É o bitmap que a aba Recortar mostra sob a janela.
     */
    fun transformedBitmap(bitmap: Bitmap): Bitmap {
        var result = rotateBitmap(bitmap, rotationQuarters)
        if (flipH || flipV) {
            val matrix = Matrix().apply {
                postScale(if (flipH) -1f else 1f, if (flipV) -1f else 1f)
            }
            val flipped = Bitmap.createBitmap(
                result, 0, 0, result.width, result.height, matrix, true,
            )
            if (result !== bitmap && flipped !== result) result.recycle()
            result = flipped
        }
        if (fineRotation != 0) {
            val w = result.width.toFloat()
            val h = result.height.toFloat()
            val fa = abs(fineRotation) * Math.PI.toFloat() / 180f
            val fc = cos(fa)
            val fs = sin(fa)
            val cover = maxOf((w * fc + h * fs) / w, (w * fs + h * fc) / h)
            val straightened = Bitmap.createBitmap(
                result.width, result.height, Bitmap.Config.ARGB_8888,
            )
            val canvas = Canvas(straightened)
            canvas.translate(w / 2f, h / 2f)
            canvas.rotate(fineRotation.toFloat())
            canvas.scale(cover, cover)
            canvas.drawBitmap(
                result, -w / 2f, -h / 2f,
                Paint(Paint.FILTER_BITMAP_FLAG),
            )
            if (result !== bitmap) result.recycle()
            result = straightened
        }
        return result
    }

    /**
     * [maxDimension] > 0 limita o lado maior do resultado (uso:
     * prévia no tamanho de exibição — tudo que consome o recortado,
     * moldura e passada por pixel, trabalha menor). Padrão 0 =
     * comportamento atual, e é o que a exportação usa (resolução
     * original, saída idêntica). Cuidado: o recortado também
     * alimenta a foto em tela cheia; pra limitar só o trabalho por
     * pixel, prefira PhotoPipeline.processPreview(maxDimension).
     * O bitmap de entrada nunca é reciclado aqui.
     */
    fun applyTo(bitmap: Bitmap, maxDimension: Int = 0): Bitmap {
        val rotated = transformedBitmap(bitmap)
        val cropped = if (left == 0f && top == 0f && width == 1f && height == 1f) {
            rotated
        } else {
            val x = (left * rotated.width).roundToInt().coerceIn(0, rotated.width - 1)
            val y = (top * rotated.height).roundToInt().coerceIn(0, rotated.height - 1)
            val w = (width * rotated.width).roundToInt().coerceIn(1, rotated.width - x)
            val h = (height * rotated.height).roundToInt().coerceIn(1, rotated.height - y)
            val cut = Bitmap.createBitmap(rotated, x, y, w, h)
            if (rotated !== bitmap && cut !== rotated) rotated.recycle()
            cut
        }
        val maxSide = maxOf(cropped.width, cropped.height)
        if (maxDimension <= 0 || maxSide <= maxDimension) return cropped
        val scale = maxDimension.toFloat() / maxSide
        val scaled = Bitmap.createScaledBitmap(
            cropped,
            (cropped.width * scale).roundToInt().coerceAtLeast(1),
            (cropped.height * scale).roundToInt().coerceAtLeast(1),
            true,
        )
        if (scaled !== cropped && cropped !== bitmap) cropped.recycle()
        return scaled
    }

    companion object {
        const val MAX_ZOOM = 4f
        const val MIN_FRACTION = 0.1f

        /** Gira o bitmap em quartos de volta (sentido horário). */
        fun rotateBitmap(bitmap: Bitmap, quarters: Int): Bitmap {
            val q = ((quarters % 4) + 4) % 4
            if (q == 0) return bitmap
            val matrix = Matrix().apply { postRotate(q * 90f) }
            return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        }
    }
}

package com.flavio.exifframe.nativeapp.frames

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.RectF
import android.text.TextPaint
import com.flavio.exifframe.nativeapp.ui.theme.AppFonts
import com.flavio.exifframe.nativeapp.ui.theme.FrameFont

/**
 * Helpers do desenho de exportação (Canvas/Paint em resolução original).
 *
 * Cada moldura implementa `renderExport` espelhando as proporções da sua
 * prévia Compose: tudo é fração da largura do cartão, então o arquivo
 * exportado sai com o mesmo visual da prévia, em qualquer resolução.
 * Tamanhos de fonte da prévia (sp relativos à largura) viram px aqui com a
 * mesma fração — sem depender do tamanho de fonte do sistema, pra exportação
 * ser determinística.
 */

/**
 * Paint de texto da exportação com as fontes reais do app (Manrope por
 * padrão; Oxanium nas 5 VIP, Plex Mono nos dados técnicos, Permanent
 * Marker na manuscrita) — os mesmos arquivos da prévia Compose.
 */
internal fun textPaint(
    sizePx: Float,
    color: Int,
    bold: Boolean = false,
    medium: Boolean = false,
    font: FrameFont = FrameFont.MANROPE,
    exifText: Boolean = true,
    // Tinta sobre o fundo escolhido, separada da fonte: texto
    // decorativo no cartão (palavra-marca, painel da Elysian) não
    // segue a fonte EXIF, mas a tinta acompanha o fundo.
    remapInk: Boolean = exifText,
): TextPaint =
    TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = sizePx
        // Texto EXIF segue a aba Moldura: tinta sobre o fundo escolhido
        // e fonte/itálico/sublinhado (xf/ft do app atual). Texto sobre
        // a foto (capa, selo) passa exifText=false e não muda.
        this.color = if (remapInk) {
            remapInkInt(color, com.flavio.exifframe.nativeapp.data.frame.FrameOptionsStore.current.frameBg)
        } else {
            color
        }
        val weight = when {
            bold -> 700
            medium -> 500
            else -> 400
        }
        typeface = AppFonts.typeface(font, weight)
        if (exifText) applyExifFontStyle(font, weight)
    }

/**
 * Auto-fit de texto da exportação: se [text] passar de [maxWidth],
 * encolhe o tamanho da fonte do [paint] proporcionalmente até
 * caber — NUNCA corta com reticências (feedback de aparelho:
 * "vivo V…", "23m…" na Axis/Completa). Devolve o texto inteiro;
 * quem chama desenha com o mesmo [paint] já ajustado (e mede com
 * ele depois, se precisar da largura final). Sem piso de tamanho:
 * texto muito longo fica menor, mas inteiro e legível na
 * resolução original.
 */
internal fun fitText(text: String, paint: Paint, maxWidth: Float): String {
    if (text.isEmpty() || maxWidth <= 0f) return text
    val measured = paint.measureText(text)
    if (measured > maxWidth && measured > 0f) {
        paint.textSize = paint.textSize * (maxWidth / measured)
    }
    return text
}

/**
 * Desenha texto com o centro vertical em [centerY]; [x] é a borda
 * esquerda. Auto-fit de segurança: se o texto passaria da borda
 * direita do cartão, a fonte encolhe até caber (nunca clipa).
 * Quem já chamou [fitText] com largura menor não é afetado.
 */
internal fun Canvas.drawTextCenteredY(text: String, x: Float, centerY: Float, paint: Paint) {
    fitText(text, paint, (width - x.coerceAtLeast(0f)) * 0.99f)
    val fm = paint.fontMetrics
    val baseline = centerY - (fm.ascent + fm.descent) / 2f
    drawText(text, x, baseline, paint)
}

/**
 * Desenha texto centrado horizontalmente em [centerX] e
 * verticalmente em [centerY], com auto-fit pra não passar das
 * bordas do cartão (fonte encolhe, texto inteiro).
 */
internal fun Canvas.drawTextCentered(text: String, centerX: Float, centerY: Float, paint: Paint) {
    val room = 2f * minOf(centerX, width - centerX).coerceAtLeast(0f)
    fitText(text, paint, room * 0.98f)
    drawTextCenteredY(text, centerX - paint.measureText(text) / 2f, centerY, paint)
}

/** Selo LenzFrame: círculo preto com o ƒ branco, centrado em (cx, cy). */
internal fun Canvas.drawSeal(cx: Float, cy: Float, size: Float) {
    val circle = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF000000.toInt() }
    drawCircle(cx, cy, size / 2f, circle)
    val glyph = textPaint(size * 0.62f, 0xFFFFFFFF.toInt(), bold = true, exifText = false)
    drawTextCentered("ƒ", cx, cy, glyph)
}

/**
 * Cria o bitmap do cartão com fundo transparente e o cartão branco de cantos
 * arredondados desenhado. No JPG os cantos são achatados em branco; no PNG a
 * transparência dos cantos é preservada.
 */
internal fun newCardBitmap(
    widthPx: Int, heightPx: Int, cornerRadiusPx: Float,
    photo: Bitmap? = null,
): Pair<Bitmap, Canvas> {
    val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    // Fundo da aba Moldura: cor escolhida ou blur da foto; sem opção,
    // o branco original do cartão.
    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = effectiveCardBgInt(0xFFFFFFFF.toInt())
    }
    canvas.drawRoundRect(
        RectF(0f, 0f, widthPx.toFloat(), heightPx.toFloat()),
        cornerRadiusPx, cornerRadiusPx, bgPaint,
    )
    if (photo != null) {
        canvas.drawBlurCardBg(
            photo, widthPx.toFloat(), heightPx.toFloat(), cornerRadiusPx,
        )
    }
    return bitmap to canvas
}

/**
 * Desenha a foto ocupando exatamente o retângulo dado (sem distorcer: a
 * proporção já bate), com a matriz de cor combinada (filtro + ajustes)
 * aplicada — a mesma da prévia.
 */
internal fun Canvas.drawPhoto(
    photo: Bitmap,
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    colorMatrixValues: FloatArray,
) {
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    paint.colorFilter = ColorMatrixColorFilter(ColorMatrix(colorMatrixValues))
    drawBitmap(photo, null, RectF(left, top, left + width, top + height), paint)
}

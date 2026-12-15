package com.flavio.exifframe.nativeapp.data.watermark

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import com.flavio.exifframe.nativeapp.ui.theme.AppFonts
import com.flavio.exifframe.nativeapp.ui.theme.FrameFont

/** Sombra do texto da marca d'água (inWmShadow do atual). */
enum class WatermarkShadow { DARK, LIGHT, NONE }

/**
 * Marca d'água sobre a foto (aba Assinatura + Configurações), espelhando
 * os controles do app atual: ativar, texto, tamanho (14–110), opacidade
 * (8–100%), cor, sombra, repetir em mosaico, alinhamento e posição na
 * grade 3×3 ([position]: tl/tc/tr/ml/mc/mr/bl/bc/br, nasce br).
 * Persiste entre sessões, como lá.
 */
data class Watermark(
    val enabled: Boolean = true,
    val text: String = "",
    val size: Int = 42,
    val opacityPercent: Int = 72,
    val colorArgb: Int = 0xFFFFFFFF.toInt(),
    val shadow: WatermarkShadow = WatermarkShadow.DARK,
    val repeat: Boolean = false,
    val position: String = "br",
) {
    /** Só desenha com o interruptor ligado e texto preenchido, como lá. */
    val isActive: Boolean get() = enabled && text.isNotBlank()

    /** Coluna do alinhamento (l/c/r) derivada da posição. */
    val align: Char get() = position.getOrElse(1) { 'r' }

    /** Troca o alinhamento mantendo a linha (botões Esquerda/Centro/Direita). */
    fun withAlign(align: Char): Watermark =
        copy(position = "${position.firstOrNull() ?: 'b'}$align")
}

/** Persistência da marca d'água (SharedPreferences). */
object WatermarkPreferences {
    private const val PREFS = "lenzframe_watermark"

    fun load(context: Context): Watermark {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return Watermark(
            enabled = prefs.getBoolean("wm_on", true),
            text = prefs.getString("wm_text", "") ?: "",
            size = prefs.getInt("wm_size", 42).coerceIn(14, 110),
            opacityPercent = prefs.getInt("wm_opacity", 72).coerceIn(8, 100),
            colorArgb = prefs.getInt("wm_color", 0xFFFFFFFF.toInt()),
            shadow = runCatching {
                WatermarkShadow.valueOf(prefs.getString("wm_shadow", "DARK") ?: "DARK")
            }.getOrDefault(WatermarkShadow.DARK),
            repeat = prefs.getBoolean("wm_repeat", false),
            position = prefs.getString("wm_pos", "br") ?: "br",
        )
    }

    fun save(context: Context, watermark: Watermark) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean("wm_on", watermark.enabled)
            .putString("wm_text", watermark.text)
            .putInt("wm_size", watermark.size)
            .putInt("wm_opacity", watermark.opacityPercent)
            .putInt("wm_color", watermark.colorArgb)
            .putString("wm_shadow", watermark.shadow.name)
            .putBoolean("wm_repeat", watermark.repeat)
            .putString("wm_pos", watermark.position)
            .apply()
    }
}

/**
 * Desenha a marca d'água sobre a foto inteira do bitmap (o retângulo da
 * foto, como o drawWatermark do atual): Manrope 700, tamanho escalado
 * pela largura (referência 900px), margem de 0,7× o tamanho, mosaico
 * girado -0,32 rad com opacidade máxima de 40%. Chamado depois da cor
 * (filtro/ajustes/Cor Pro) e antes da moldura, na prévia e na
 * exportação — o texto não recebe o filtro, igual lá.
 */
fun Watermark.drawOn(bitmap: Bitmap) {
    if (!isActive) return
    val iw = bitmap.width.toFloat()
    val ih = bitmap.height.toFloat()
    val scaled = maxOf(12f, size * (iw / 900f))
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = AppFonts.typeface(FrameFont.MANROPE, 700)
        textSize = scaled
        color = colorArgb
        alpha = (opacityPercent.coerceIn(8, 100) * 255 / 100)
        when (shadow) {
            WatermarkShadow.DARK -> setShadowLayer(6f, 0f, 1f, 0x8C000000.toInt())
            WatermarkShadow.LIGHT -> setShadowLayer(6f, 0f, 1f, 0x99FFFFFF.toInt())
            WatermarkShadow.NONE -> clearShadowLayer()
        }
    }
    val canvas = Canvas(bitmap)
    val textWidth = paint.measureText(text)
    if (repeat) {
        paint.alpha = minOf(paint.alpha, (0.4f * 255).toInt())
        val stepX = textWidth + scaled * 2.2f
        val stepY = scaled * 4.5f
        canvas.save()
        canvas.clipRect(RectF(0f, 0f, iw, ih))
        canvas.translate(iw / 2f, ih / 2f)
        canvas.rotate(Math.toDegrees(-0.32).toFloat())
        var yy = -ih
        while (yy < ih) {
            var xx = -iw
            while (xx < iw) {
                canvas.drawText(text, xx, yy + scaled / 2f, paint)
                xx += stepX
            }
            yy += stepY
        }
        canvas.restore()
    } else {
        val margin = scaled * 0.7f
        val x = when {
            position.endsWith('r') -> iw - margin - textWidth
            position.endsWith('c') -> (iw - textWidth) / 2f
            else -> margin
        }
        // Baseline a partir do topo do texto (textBaseline='top' de lá).
        val top = when (position.firstOrNull()) {
            'm' -> ih / 2f - scaled / 2f
            'b' -> ih - margin - scaled
            else -> margin
        }
        val fm = paint.fontMetrics
        canvas.drawText(text, x, top - fm.ascent, paint)
    }
}

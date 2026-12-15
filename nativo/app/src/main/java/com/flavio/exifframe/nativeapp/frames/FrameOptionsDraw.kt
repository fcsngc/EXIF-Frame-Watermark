package com.flavio.exifframe.nativeapp.frames

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.text.TextPaint
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter as ComposeColorFilter
import androidx.compose.ui.graphics.ColorMatrix as ComposeColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.flavio.exifframe.nativeapp.data.frame.ExifFontChoice
import com.flavio.exifframe.nativeapp.data.frame.FrameBgChoice
import com.flavio.exifframe.nativeapp.data.frame.FrameOptions
import com.flavio.exifframe.nativeapp.data.frame.FrameOptionsStore
import com.flavio.exifframe.nativeapp.ui.theme.AppFonts
import com.flavio.exifframe.nativeapp.ui.theme.FrameFont
import com.flavio.exifframe.nativeapp.ui.theme.ManropeFamily
import com.flavio.exifframe.nativeapp.ui.theme.OxaniumFamily
import com.flavio.exifframe.nativeapp.ui.theme.PlexMonoFamily
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Ligação das opções da aba Moldura com o desenho das molduras.
 *
 * A prévia lê [LocalFrameOptions] (o editor fornece; a Home fica no
 * padrão, como as amostras do app atual) e a exportação/overlays leem
 * [FrameOptionsStore] — o mesmo papel do `state` global de lá, sem
 * mudar o contrato das 31 molduras.
 */
val LocalFrameOptions = compositionLocalOf { FrameOptions.Default }

private fun FrameBgChoice?.isDark(): Boolean =
    this == FrameBgChoice.BLACK || this == FrameBgChoice.BLUR_DARK

private fun FrameBgChoice?.isBlur(): Boolean =
    this == FrameBgChoice.BLUR_LIGHT || this == FrameBgChoice.BLUR_DARK

/** Cor sólida do fundo escolhido (blur usa a cor de reserva do atual). */
private fun FrameBgChoice.solidColor(): Int = when (this) {
    FrameBgChoice.WHITE -> 0xFFFFFFFF.toInt()
    FrameBgChoice.BLACK -> 0xFF141414.toInt()
    FrameBgChoice.BLUR_LIGHT -> 0xFFE8E6E2.toInt()
    FrameBgChoice.BLUR_DARK -> 0xFF141414.toInt()
}

private fun luminance(argb: Int): Float {
    val r = (argb shr 16 and 0xFF) / 255f
    val g = (argb shr 8 and 0xFF) / 255f
    val b = (argb and 0xFF) / 255f
    return 0.2126f * r + 0.7152f * g + 0.0722f * b
}

/**
 * Tinta do texto sobre o fundo escolhido, como no atual: fundo
 * preto/blur escuro → texto branco (sub em branco 78%); fundo
 * branco/blur claro → texto escuro. Sem opção, a cor original.
 * Cores de destaque (vermelho, dourado) ficam como estão.
 */
internal fun remapInkInt(color: Int, bg: FrameBgChoice?): Int {
    if (bg == null) return color
    val alpha = color ushr 24
    val lum = luminance(color)
    val r = color shr 16 and 0xFF
    val g = color shr 8 and 0xFF
    val b = color and 0xFF
    val spread = maxOf(r, g, b) - minOf(r, g, b)
    if (spread > 70) return color // destaque colorido não muda
    return if (bg.isDark()) {
        when {
            lum < 0.35f -> (alpha shl 24) or 0xFFFFFF
            lum < 0.72f -> (0xC7 shl 24) or 0xFFFFFF
            else -> color
        }
    } else {
        when {
            lum > 0.72f -> (alpha shl 24) or 0x191919
            else -> color
        }
    }
}

/** Fundo efetivo do cartão na exportação (sólido; blur é desenhado à parte). */
internal fun effectiveCardBgInt(default: Int): Int =
    FrameOptionsStore.current.frameBg?.solidColor() ?: default

@Composable
internal fun frameInk(default: Color): Color {
    val bg = LocalFrameOptions.current.frameBg ?: return default
    val argb = (default.alpha * 255).roundToInt() shl 24 or
        ((default.red * 255).roundToInt() shl 16) or
        ((default.green * 255).roundToInt() shl 8) or
        (default.blue * 255).roundToInt()
    return Color(remapInkInt(argb, bg))
}

/** Família do texto EXIF na prévia: escolha da aba Moldura ou a da moldura. */
@Composable
internal fun exifFontFamily(default: FontFamily?): FontFamily? =
    when (LocalFrameOptions.current.exifFont) {
        ExifFontChoice.PADRAO -> default
        ExifFontChoice.MONO -> PlexMonoFamily
        ExifFontChoice.SERIF -> FontFamily.Serif
        ExifFontChoice.SYSTEM -> FontFamily.Default
    }

/** Família das L-Series na prévia (Padrão = sistema; Oxanium = Oxanium). */
@Composable
internal fun lSeriesFontFamily(): FontFamily {
    val options = LocalFrameOptions.current
    return when (options.exifFont) {
        ExifFontChoice.MONO -> PlexMonoFamily
        ExifFontChoice.SERIF -> FontFamily.Serif
        ExifFontChoice.SYSTEM -> FontFamily.Default
        ExifFontChoice.PADRAO ->
            if (options.lSeriesOxanium) OxaniumFamily else ManropeFamily
    }
}

@Composable
internal fun exifFontStyle(default: FontStyle = FontStyle.Normal): FontStyle =
    if (LocalFrameOptions.current.exifItalic) FontStyle.Italic else default

@Composable
internal fun exifTextDecoration(): TextDecoration =
    if (LocalFrameOptions.current.exifUnderline) {
        TextDecoration.Underline
    } else {
        TextDecoration.None
    }

/**
 * Aplica fonte/itálico/sublinhado do texto EXIF num paint de
 * exportação, preservando o peso — o `xf()`/`ft()` do app atual.
 * [baseFont] é a família que a moldura usaria sem a escolha
 * (Padrão); [serifBase] marca moldura cuja padrão é a serifada do
 * sistema (Editorial, Minimal Branco — não há FrameFont pra ela);
 * [designedItalic] é itálico de desenho da moldura (vale mesmo com
 * o itálico da aba desligado, como o fontStyle da prévia).
 * Idempotente: quem já passou pelo `textPaint` pode reaplicar com
 * a base certa (serifPaint/oPaint) sem dobrar inclinação/sublinhado.
 */
internal fun TextPaint.applyExifFontStyle(
    baseFont: FrameFont,
    weight: Int,
    serifBase: Boolean = false,
    designedItalic: Boolean = false,
) {
    val options = FrameOptionsStore.current
    val italic = options.exifItalic || designedItalic
    val bold = weight >= 600
    // Serifada/sistema têm itálico de verdade: usa o estilo da
    // typeface (igual à prévia Compose) em vez de inclinar por cima.
    fun systemTypeface(family: Typeface): Typeface = Typeface.create(
        family,
        when {
            bold && italic -> Typeface.BOLD_ITALIC
            bold -> Typeface.BOLD
            italic -> Typeface.ITALIC
            else -> Typeface.NORMAL
        },
    )
    var skew = false
    typeface = when (options.exifFont) {
        ExifFontChoice.PADRAO -> when {
            serifBase -> systemTypeface(Typeface.SERIF)
            baseFont == FrameFont.OXANIUM && !options.lSeriesOxanium -> {
                skew = italic
                AppFonts.typeface(FrameFont.MANROPE, weight)
            }
            else -> {
                skew = italic
                AppFonts.typeface(baseFont, weight)
            }
        }
        ExifFontChoice.MONO -> {
            skew = italic
            AppFonts.typeface(FrameFont.PLEX_MONO, weight)
        }
        ExifFontChoice.SERIF -> systemTypeface(Typeface.SERIF)
        ExifFontChoice.SYSTEM -> systemTypeface(Typeface.DEFAULT)
    }
    // Manrope/Oxanium/Plex Mono não têm itálico real: inclina, como
    // a prévia Compose sintetiza. Reset antes: reaplicar não dobra.
    textSkewX = if (skew) -0.25f else 0f
    flags = if (options.exifUnderline) {
        flags or Paint.UNDERLINE_TEXT_FLAG
    } else {
        flags and Paint.UNDERLINE_TEXT_FLAG.inv()
    }
}

/** Miniatura bem pequena da foto: ampliada, vira o borrão do fundo blur. */
internal fun blurThumb(photo: Bitmap): Bitmap {
    val target = 28
    val scale = target.toFloat() / max(photo.width, photo.height)
    val w = max(2, (photo.width * scale).roundToInt())
    val h = max(2, (photo.height * scale).roundToInt())
    return Bitmap.createScaledBitmap(photo, w, h, true)
}

/** Véu de legibilidade sobre o blur (adaptativo simplificado, como lá). */
internal fun blurVeilAlpha(thumb: Bitmap, light: Boolean): Float {
    var sum = 0f
    var count = 0
    var y = 0
    while (y < thumb.height) {
        var x = 0
        while (x < thumb.width) {
            sum += luminance(thumb.getPixel(x, y))
            count++
            x += 2
        }
        y += 2
    }
    val avg = if (count > 0) sum / count else 0.5f
    return if (light) {
        (0.45f + (0.75f - avg) * 0.5f).coerceIn(0.45f, 0.77f)
    } else {
        (0.13f + (avg - 0.25f) * 0.7f).coerceIn(0.13f, 0.71f)
    }
}

private fun blurColorMatrix(light: Boolean): FloatArray {
    // saturate(0.75) brightness(1.55) no claro; saturate(1.32)
    // brightness(1.06) no escuro — os mesmos do drawBlurBg atual.
    val sat = if (light) 0.75f else 1.32f
    val bright = if (light) 1.55f else 1.06f
    val inv = 1f - sat
    val r = 0.213f * inv
    val g = 0.715f * inv
    val b = 0.072f * inv
    return floatArrayOf(
        (r + sat) * bright, g * bright, b * bright, 0f, 0f,
        r * bright, (g + sat) * bright, b * bright, 0f, 0f,
        r * bright, g * bright, (b + sat) * bright, 0f, 0f,
        0f, 0f, 0f, 1f, 0f,
    )
}

/**
 * Fundo blur do cartão na exportação: foto ampliada 1.18× e borrada
 * (miniatura ampliada = borrão suave, a reserva do atual sem filtro),
 * com véu de legibilidade. Recorta nos cantos arredondados do cartão.
 */
internal fun Canvas.drawBlurCardBg(
    photo: Bitmap, width: Float, height: Float, cornerRadius: Float,
) {
    val bg = FrameOptionsStore.current.frameBg ?: return
    if (!bg.isBlur()) return
    val light = bg == FrameBgChoice.BLUR_LIGHT
    val thumb = blurThumb(photo)
    save()
    val clip = android.graphics.Path().apply {
        addRoundRect(RectF(0f, 0f, width, height), cornerRadius, cornerRadius,
            android.graphics.Path.Direction.CW)
    }
    clipPath(clip)
    drawColor(bg.solidColor())
    val scale = max(width / thumb.width, height / thumb.height) * 1.18f
    val w = thumb.width * scale
    val h = thumb.height * scale
    val paint = Paint(Paint.FILTER_BITMAP_FLAG).apply {
        colorFilter = ColorMatrixColorFilter(ColorMatrix(blurColorMatrix(light)))
    }
    drawBitmap(
        thumb, null,
        RectF((width - w) / 2f, (height - h) / 2f, (width + w) / 2f, (height + h) / 2f),
        paint,
    )
    val veil = Paint().apply {
        color = if (light) 0xFFFFFFFF.toInt() else 0xFF000000.toInt()
        alpha = (blurVeilAlpha(thumb, light) * 255).roundToInt()
    }
    drawRect(0f, 0f, width, height, veil)
    restore()
    if (thumb !== photo) thumb.recycle()
}

/**
 * Fundo do cartão na prévia: cor original, cor escolhida ou blur da
 * foto (miniatura ampliada + véu, igual à exportação).
 */
@Composable
internal fun Modifier.frameCardBg(default: Color, bitmap: Bitmap?): Modifier {
    val bg = LocalFrameOptions.current.frameBg
    val thumb = remember(bitmap, bg) {
        if (bg.isBlur() && bitmap != null) blurThumb(bitmap) else null
    }
    if (bg == null) {
        return drawBehind { drawRect(default) }
    }
    if (!bg.isBlur() || thumb == null) {
        val color = Color(bg.solidColor())
        return drawBehind { drawRect(color) }
    }
    val light = bg == FrameBgChoice.BLUR_LIGHT
    val veilAlpha = remember(thumb, light) { blurVeilAlpha(thumb, light) }
    val filter = remember(light) {
        ComposeColorFilter.colorMatrix(ComposeColorMatrix(blurColorMatrix(light)))
    }
    val image = thumb.asImageBitmap()
    return drawBehind {
        drawRect(Color(bg.solidColor()))
        val scale = max(size.width / thumb.width, size.height / thumb.height) * 1.18f
        val w = thumb.width * scale
        val h = thumb.height * scale
        drawImage(
            image = image,
            dstOffset = IntOffset(
                ((size.width - w) / 2f).roundToInt(),
                ((size.height - h) / 2f).roundToInt(),
            ),
            dstSize = IntSize(w.roundToInt(), h.roundToInt()),
            colorFilter = filter,
        )
        drawRect(
            color = if (light) Color.White else Color.Black,
            alpha = veilAlpha,
            topLeft = Offset.Zero,
            size = Size(size.width, size.height),
        )
    }
}

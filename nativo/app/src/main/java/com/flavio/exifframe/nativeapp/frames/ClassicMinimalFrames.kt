package com.flavio.exifframe.nativeapp.frames

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flavio.exifframe.nativeapp.data.exif.ExifData
import com.flavio.exifframe.nativeapp.data.frame.FrameOptions
import com.flavio.exifframe.nativeapp.data.logo.LogoChoice

/**
 * Molduras Clássico + Minimalista do app atual (ids/nomes/categorias fiéis
 * ao código dele; todas grátis — VIP só Horizon/Centerpiece/Capsule/
 * Signature/Axis). Mesmas regras das outras: proporções relativas à largura
 * do cartão, prévia = exportação, logo selecionada colorida e legível no
 * lugar do selo (LenzFrame = selo preto com ƒ), campo EXIF ausente some.
 */

private val Ink = Color(0xFF191919)
private val Sub = Color(0xFF8A8178)
private const val INK = 0xFF191919.toInt()
private const val SUB = 0xFF8A8178.toInt()

@Composable
private fun Card(
    bitmap: Bitmap,
    name: String,
    colorFilter: ColorFilter?,
    side: Dp,
    top: Dp,
    band: @Composable (Dp) -> Unit,
) {
    BoxWithConstraints {
        val w = maxWidth
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(w * 0.03f))
                .frameCardBg(Color.White, bitmap)
                .padding(start = side, end = side, top = top),
        ) {
            FramePhoto(bitmap, name, colorFilter)
            band(w)
        }
    }
}

private class ExportCard(
    val bitmap: Bitmap,
    val canvas: Canvas,
    val w: Float,
    val bandTop: Float,
)

private fun exportCard(
    photo: Bitmap,
    exif: ExifData,
    matrix: FloatArray,
    sideFrac: Float,
    topFrac: Float,
    bandFrac: Float,
): ExportCard {
    val photoWfrac = 1f - sideFrac * 2
    val w = photo.width / photoWfrac
    val aspect = photo.width.toFloat() / photo.height.toFloat()
    val photoH = w * photoWfrac / aspect
    val h = w * topFrac + photoH + w * bandFrac
    val (bitmap, canvas) = newCardBitmap(w.toInt(), h.toInt(), w * 0.03f, photo)
    canvas.drawPhoto(photo, w * sideFrac, w * topFrac, w * photoWfrac, photoH, matrix)
    return ExportCard(bitmap, canvas, w, w * topFrac + photoH)
}

private fun Canvas.rightText(text: String, rightX: Float, centerY: Float, paint: Paint) {
    // Auto-fit: texto alinhado à direita nunca passa da borda
    // esquerda do cartão (fonte encolhe, texto inteiro).
    fitText(text, paint, rightX * 0.98f)
    drawTextCenteredY(text, rightX - paint.measureText(text), centerY, paint)
}

private fun bandFor(aspect: Float, fracOfPhotoH: Float, min: Float, max: Float): Float =
    (fracOfPhotoH / aspect).coerceIn(min, max)

/* ---------------- Clássico: foto de borda a borda + faixa branca ---------------- */

/** Parâmetros: modelo grande + parâmetros à esquerda, marca à direita. */
object ClassicParamsFrame : FrameRenderer {
    override val id = "classicparams"
    override val displayName = "Parâmetros"
    override val category = "Clássico"
    override fun photoRectInCard(photoAspect: Float, options: FrameOptions): PhotoRect =
        photoRectFromCardWidthUnits(photoAspect, 0f, 0f, 1f)
    override val isVip = false
    private fun band(aspect: Float) = bandFor(aspect, 0.114f, 0.13f, 0.22f)
    override fun cardHeightPerWidth(photoAspect: Float) = 1f / photoAspect + band(photoAspect)

    @Composable
    override fun Preview(bitmap: Bitmap, exif: ExifData, modifier: Modifier, colorFilter: ColorFilter?, logo: LogoChoice) {
        BoxWithConstraints(modifier = modifier) {
            val w = maxWidth
            val aspect = bitmap.width.toFloat() / bitmap.height.toFloat()
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(w * 0.03f)).frameCardBg(Color.White, bitmap)
            ) {
                FramePhoto(bitmap, displayName, colorFilter)
                Row(
                    Modifier.fillMaxWidth().height(w * band(aspect))
                        .padding(horizontal = w * 0.045f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        AutoFitText(
                            exif.deviceLabel ?: "LenzFrame", color = frameInk(Ink),
                            fontSize = (w.value * 0.052f).sp, fontWeight = FontWeight.Bold,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                        if (exif.paramsLine.isNotEmpty()) AutoFitText(
                            exif.paramsLine, color = frameInk(Sub),
                            fontSize = (w.value * 0.034f).sp, maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    BrandMark(logo, w * 0.085f, w * 0.30f)
                }
            }
        }
    }

    override fun renderExport(context: Context, photo: Bitmap, exif: ExifData, colorMatrixValues: FloatArray, logo: LogoChoice): Bitmap {
        val aspect = photo.width.toFloat() / photo.height.toFloat()
        val e = exportCard(photo, exif, colorMatrixValues, 0f, 0f, band(aspect))
        val w = e.w; val pad = w * 0.045f
        val centerY = e.bandTop + w * band(aspect) / 2f
        val markW = brandMarkWidth(logo, w * 0.085f, w * 0.30f)
        val devicePaint = textPaint(w * 0.052f, INK, bold = true)
        val device = fitText(
            exif.deviceLabel ?: "LenzFrame", devicePaint,
            w - pad * 2 - markW - if (logo.visible) w * 0.03f else 0f,
        )
        val hasParams = exif.paramsLine.isNotEmpty()
        e.canvas.drawTextCenteredY(device, pad, centerY - if (hasParams) w * 0.028f else 0f, devicePaint)
        if (hasParams) {
            val paramsPaint = textPaint(w * 0.034f, SUB)
            fitText(
                exif.paramsLine, paramsPaint,
                w - pad * 2 - markW - if (logo.visible) w * 0.03f else 0f,
            )
            e.canvas.drawTextCenteredY(
                exif.paramsLine, pad, centerY + w * 0.038f, paramsPaint,
            )
        }
        e.canvas.drawBrandMark(context, logo, w - pad - markW / 2f, centerY, w * 0.085f, w * 0.30f)
        return e.bitmap
    }
}

/** Assinatura: modelo + marca à esquerda, palavra-marca lenzframe à direita. */
object ClassicSignFrame : FrameRenderer {
    override val id = "classicsign"
    override val displayName = "Assinatura"
    override val category = "Clássico"
    override fun photoRectInCard(photoAspect: Float, options: FrameOptions): PhotoRect =
        photoRectFromCardWidthUnits(photoAspect, 0f, 0f, 1f)
    override val isVip = false
    private fun band(aspect: Float) = bandFor(aspect, 0.082f, 0.105f, 0.17f)
    override fun cardHeightPerWidth(photoAspect: Float) = 1f / photoAspect + band(photoAspect)

    @Composable
    override fun Preview(bitmap: Bitmap, exif: ExifData, modifier: Modifier, colorFilter: ColorFilter?, logo: LogoChoice) {
        BoxWithConstraints(modifier = modifier) {
            val w = maxWidth
            val aspect = bitmap.width.toFloat() / bitmap.height.toFloat()
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(w * 0.03f)).frameCardBg(Color.White, bitmap)
            ) {
                FramePhoto(bitmap, displayName, colorFilter)
                Row(
                    Modifier.fillMaxWidth().height(w * band(aspect))
                        .padding(horizontal = w * 0.045f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AutoFitText(
                        exif.deviceLabel ?: "LenzFrame", color = frameInk(Ink),
                        fontSize = (w.value * 0.044f).sp, fontWeight = FontWeight.Bold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (logo.visible) {
                        Spacer(Modifier.width(w * 0.03f))
                        BrandMark(logo, w * 0.07f, w * 0.26f)
                    }
                    Spacer(Modifier.weight(1f))
                    // Palavra-marca decorativa: fonte do sistema
                    // fixa (igual à exportação), fora da fonte EXIF;
                    // só a tinta acompanha o fundo (frameInk).
                    AutoFitText(
                        "lenzframe", color = frameInk(Ink),
                        fontFamily = FontFamily.Default,
                        fontSize = (w.value * 0.042f).sp, fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        exifText = false,
                    )
                }
            }
        }
    }

    override fun renderExport(context: Context, photo: Bitmap, exif: ExifData, colorMatrixValues: FloatArray, logo: LogoChoice): Bitmap {
        val aspect = photo.width.toFloat() / photo.height.toFloat()
        val e = exportCard(photo, exif, colorMatrixValues, 0f, 0f, band(aspect))
        val w = e.w; val pad = w * 0.045f
        val centerY = e.bandTop + w * band(aspect) / 2f
        // Palavra-marca decorativa: fora da fonte EXIF (sem
        // itálico/sublinhado da aba), tinta seguindo o fundo.
        val wordPaint = textPaint(
            w * 0.042f, INK, exifText = false, remapInk = true,
        ).apply {
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, 800, false)
        }
        val markW = brandMarkWidth(logo, w * 0.07f, w * 0.26f)
        val devicePaint = textPaint(w * 0.044f, INK, bold = true)
        val markGap = if (logo.visible) w * 0.03f else 0f
        val device = fitText(
            exif.deviceLabel ?: "LenzFrame", devicePaint,
            w - pad * 2 - markW - wordPaint.measureText("lenzframe") -
                markGap - w * 0.03f,
        )
        e.canvas.drawTextCenteredY(device, pad, centerY, devicePaint)
        e.canvas.drawBrandMark(
            context, logo, pad + devicePaint.measureText(device) + markGap + markW / 2f,
            centerY, w * 0.07f, w * 0.26f,
        )
        e.canvas.rightText("lenzframe", w - pad, centerY, wordPaint)
        return e.bitmap
    }
}

/** Completa: modelo + marca à esquerda; parâmetros + data à direita. */
object ClassicFullFrame : FrameRenderer {
    override val id = "classicfull"
    override val displayName = "Completa"
    override val category = "Clássico"
    override fun photoRectInCard(photoAspect: Float, options: FrameOptions): PhotoRect =
        photoRectFromCardWidthUnits(photoAspect, 0f, 0f, 1f)
    override val isVip = false
    private fun band(aspect: Float) = bandFor(aspect, 0.102f, 0.125f, 0.20f)
    override fun cardHeightPerWidth(photoAspect: Float) = 1f / photoAspect + band(photoAspect)

    @Composable
    override fun Preview(bitmap: Bitmap, exif: ExifData, modifier: Modifier, colorFilter: ColorFilter?, logo: LogoChoice) {
        BoxWithConstraints(modifier = modifier) {
            val w = maxWidth
            val aspect = bitmap.width.toFloat() / bitmap.height.toFloat()
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(w * 0.03f)).frameCardBg(Color.White, bitmap)
            ) {
                FramePhoto(bitmap, displayName, colorFilter)
                Row(
                    Modifier.fillMaxWidth().height(w * band(aspect))
                        .padding(horizontal = w * 0.045f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AutoFitText(
                        exif.deviceLabel ?: "LenzFrame", color = frameInk(Ink),
                        fontSize = (w.value * 0.044f).sp, fontWeight = FontWeight.Bold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (logo.visible) {
                        Spacer(Modifier.width(w * 0.03f))
                        BrandMark(logo, w * 0.07f, w * 0.24f)
                    }
                    Spacer(Modifier.weight(1f))
                    Column(horizontalAlignment = Alignment.End) {
                        if (exif.paramsLine.isNotEmpty()) AutoFitText(
                            exif.paramsLine, color = frameInk(Ink),
                            fontSize = (w.value * 0.036f).sp, fontWeight = FontWeight.Bold,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                        exif.dateLabel?.let {
                            AutoFitText(it, color = frameInk(Sub), fontSize = (w.value * 0.030f).sp, maxLines = 1)
                        }
                    }
                }
            }
        }
    }

    override fun renderExport(context: Context, photo: Bitmap, exif: ExifData, colorMatrixValues: FloatArray, logo: LogoChoice): Bitmap {
        val aspect = photo.width.toFloat() / photo.height.toFloat()
        val e = exportCard(photo, exif, colorMatrixValues, 0f, 0f, band(aspect))
        val w = e.w; val pad = w * 0.045f
        val centerY = e.bandTop + w * band(aspect) / 2f
        val paramsPaint = textPaint(w * 0.036f, INK, bold = true)
        val datePaint = textPaint(w * 0.030f, SUB)
        // Coluna da direita com teto: parâmetros/data longos
        // encolhem em vez de espremer o aparelho até truncar.
        if (exif.paramsLine.isNotEmpty()) {
            fitText(exif.paramsLine, paramsPaint, w * 0.44f)
        }
        exif.dateLabel?.let { fitText(it, datePaint, w * 0.44f) }
        val rightW = maxOf(
            if (exif.paramsLine.isNotEmpty()) paramsPaint.measureText(exif.paramsLine) else 0f,
            exif.dateLabel?.let { datePaint.measureText(it) } ?: 0f,
        )
        val markW = brandMarkWidth(logo, w * 0.07f, w * 0.24f)
        val devicePaint = textPaint(w * 0.044f, INK, bold = true)
        val markGap = if (logo.visible) w * 0.03f else 0f
        val device = fitText(
            exif.deviceLabel ?: "LenzFrame", devicePaint,
            w - pad * 2 - markW - rightW - markGap - w * 0.03f,
        )
        e.canvas.drawTextCenteredY(device, pad, centerY, devicePaint)
        e.canvas.drawBrandMark(
            context, logo, pad + devicePaint.measureText(device) + markGap + markW / 2f,
            centerY, w * 0.07f, w * 0.24f,
        )
        val twoLines = exif.paramsLine.isNotEmpty() && exif.dateLabel != null
        if (exif.paramsLine.isNotEmpty()) e.canvas.rightText(
            exif.paramsLine, w - pad, centerY - if (twoLines) w * 0.026f else 0f, paramsPaint,
        )
        exif.dateLabel?.let {
            e.canvas.rightText(it, w - pad, centerY + if (twoLines) w * 0.030f else 0f, datePaint)
        }
        return e.bitmap
    }
}

/* ---------------- Minimalista ---------------- */

/** Branco Minimal: logo à esquerda, modelo + parâmetros no centro, data à direita. */
object WhiteMinimalFrame : FrameRenderer {
    override val id = "white"
    override val displayName = "Branco Minimal"
    override val category = "Minimalista"
    override fun photoRectInCard(photoAspect: Float, options: FrameOptions): PhotoRect =
        photoRectFromCardWidthUnits(photoAspect, 0.035f, 0.035f, 0.93f)
    override val isVip = false
    override fun cardHeightPerWidth(photoAspect: Float) =
        0.035f + 0.93f / photoAspect + 0.19f

    @Composable
    override fun Preview(bitmap: Bitmap, exif: ExifData, modifier: Modifier, colorFilter: ColorFilter?, logo: LogoChoice) {
        BoxWithConstraints(modifier = modifier) {
            val w = maxWidth
            Card(bitmap, displayName, colorFilter, w * 0.035f, w * 0.035f) {
                Row(
                    Modifier.fillMaxWidth().height(w * 0.19f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.width(w * 0.22f), contentAlignment = Alignment.CenterStart) {
                        BrandMark(logo, w * 0.07f, w * 0.20f)
                    }
                    Column(
                        Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        AutoFitText(
                            exif.deviceLabel ?: "LenzFrame", color = frameInk(Ink),
                            fontSize = (w.value * 0.040f).sp, fontWeight = FontWeight.SemiBold,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                        if (exif.paramsLine.isNotEmpty()) AutoFitText(
                            exif.paramsLine, color = frameInk(Sub),
                            fontSize = (w.value * 0.030f).sp, maxLines = 1,
                            overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
                        )
                    }
                    Box(Modifier.width(w * 0.22f), contentAlignment = Alignment.CenterEnd) {
                        exif.dateLabel?.let {
                            AutoFitText(
                                it.substringBefore(" "), color = frameInk(Ink),
                                fontSize = (w.value * 0.030f).sp,
                                fontWeight = FontWeight.SemiBold, maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }

    override fun renderExport(context: Context, photo: Bitmap, exif: ExifData, colorMatrixValues: FloatArray, logo: LogoChoice): Bitmap {
        val e = exportCard(photo, exif, colorMatrixValues, 0.035f, 0.035f, 0.19f)
        val w = e.w
        val centerY = e.bandTop + w * 0.095f
        val markW = brandMarkWidth(logo, w * 0.07f, w * 0.20f)
        e.canvas.drawBrandMark(context, logo, w * 0.035f + markW / 2f, centerY, w * 0.07f, w * 0.20f)
        val devicePaint = textPaint(w * 0.040f, INK, medium = true)
        val hasParams = exif.paramsLine.isNotEmpty()
        e.canvas.drawTextCentered(
            fitText(exif.deviceLabel ?: "LenzFrame", devicePaint, w * 0.46f),
            w / 2f, centerY - if (hasParams) w * 0.028f else 0f, devicePaint,
        )
        if (hasParams) e.canvas.drawTextCentered(
            exif.paramsLine, w / 2f, centerY + w * 0.032f, textPaint(w * 0.030f, SUB),
        )
        exif.dateLabel?.let {
            e.canvas.rightText(
                it.substringBefore(" "), w * 0.965f, centerY,
                textPaint(w * 0.030f, INK, medium = true),
            )
        }
        return e.bitmap
    }
}

/** Minimal Branco: linhas centradas, modelo em serifada itálica, logo menor abaixo. */
object MinimalWhiteFrame : FrameRenderer {
    override val id = "minwhite"
    override val displayName = "Minimal Branco"
    override val category = "Minimalista"
    override fun photoRectInCard(photoAspect: Float, options: FrameOptions): PhotoRect =
        photoRectFromCardWidthUnits(photoAspect, 0.04f, 0.04f, 0.92f)
    override val isVip = false
    override fun cardHeightPerWidth(photoAspect: Float) =
        0.04f + 0.92f / photoAspect + 0.295f

    @Composable
    override fun Preview(bitmap: Bitmap, exif: ExifData, modifier: Modifier, colorFilter: ColorFilter?, logo: LogoChoice) {
        BoxWithConstraints(modifier = modifier) {
            val w = maxWidth
            Card(bitmap, displayName, colorFilter, w * 0.04f, w * 0.04f) {
                Column(
                    // 0,295: conteúdo soma ~0,276 (o 0,27 antigo
                    // encostava/cortava a logo embaixo).
                    Modifier.fillMaxWidth().height(w * 0.295f)
                        // Logo oculta: o conteúdo desce metade da
                        // linha da logo e centra na faixa, sem vão
                        // embaixo (faixa fixa, como no atual).
                        .padding(
                            top = w * if (logo.visible) 0.035f else 0.076f,
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    AutoFitText(
                        exif.deviceLabel ?: "LenzFrame", color = frameInk(Ink),
                        fontSize = (w.value * 0.044f).sp,
                        fontFamily = exifFontFamily(FontFamily.Serif), fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                    if (exif.paramsLine.isNotEmpty()) {
                        Spacer(Modifier.height(w * 0.022f))
                        AutoFitText(
                            exif.paramsLine.uppercase(), color = frameInk(Sub),
                            fontSize = (w.value * 0.028f).sp, letterSpacing = 2.sp,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                    }
                    exif.dateLabel?.let {
                        Spacer(Modifier.height(w * 0.018f))
                        AutoFitText(
                            it, color = frameInk(Sub), fontSize = (w.value * 0.026f).sp,
                            maxLines = 1, textAlign = TextAlign.Center,
                        )
                    }
                    if (logo.visible) {
                        Spacer(Modifier.height(w * 0.028f))
                        BrandMark(logo, w * 0.055f, w * 0.22f)
                    }
                }
            }
        }
    }

    override fun renderExport(context: Context, photo: Bitmap, exif: ExifData, colorMatrixValues: FloatArray, logo: LogoChoice): Bitmap {
        val e = exportCard(photo, exif, colorMatrixValues, 0.04f, 0.04f, 0.295f)
        val w = e.w
        var y = e.bandTop + w * (if (logo.visible) 0.035f else 0.076f) + w * 0.026f
        // Padrão = serifada itálica de desenho; fonte escolhida
        // na aba manda na família (antes o override apagava a
        // escolha e dobrava a inclinação com o itálico da aba).
        val serif = textPaint(w * 0.044f, INK, medium = true).apply {
            applyExifFontStyle(
                com.flavio.exifframe.nativeapp.ui.theme.FrameFont.MANROPE,
                500, serifBase = true, designedItalic = true,
            )
        }
        e.canvas.drawTextCentered(
            fitText(exif.deviceLabel ?: "LenzFrame", serif, w * 0.88f), w / 2f, y, serif,
        )
        y += w * 0.062f
        if (exif.paramsLine.isNotEmpty()) {
            val p = textPaint(w * 0.028f, SUB).apply { letterSpacing = 0.18f }
            e.canvas.drawTextCentered(exif.paramsLine.uppercase(), w / 2f, y, p)
            y += w * 0.052f
        }
        exif.dateLabel?.let {
            e.canvas.drawTextCentered(it, w / 2f, y, textPaint(w * 0.026f, SUB))
            y += w * 0.048f
        }
        e.canvas.drawBrandMark(context, logo, w / 2f, y + w * 0.028f, w * 0.055f, w * 0.22f)
        return e.bitmap
    }
}

/** Minimal Linha: fio fino, logo + modelo à esquerda, parâmetros/data à direita. */
object MinimalLineFrame : FrameRenderer {
    override val id = "minline"
    override val displayName = "Minimal Linha"
    override val category = "Minimalista"
    override fun photoRectInCard(photoAspect: Float, options: FrameOptions): PhotoRect =
        photoRectFromCardWidthUnits(photoAspect, 0.022f, 0.022f, 0.956f)
    override val isVip = false
    override fun cardHeightPerWidth(photoAspect: Float) =
        0.022f + 0.956f / photoAspect + 0.145f

    @Composable
    override fun Preview(bitmap: Bitmap, exif: ExifData, modifier: Modifier, colorFilter: ColorFilter?, logo: LogoChoice) {
        BoxWithConstraints(modifier = modifier) {
            val w = maxWidth
            Card(bitmap, displayName, colorFilter, w * 0.022f, w * 0.022f) {
                Column(Modifier.fillMaxWidth().height(w * 0.145f)) {
                    Spacer(Modifier.height(w * 0.018f))
                    Box(
                        Modifier.fillMaxWidth().height(1.dp)
                            .background(Sub.copy(alpha = 0.45f))
                    )
                    Row(
                        Modifier.fillMaxWidth().weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (logo.visible) {
                            BrandMark(logo, w * 0.06f, w * 0.20f)
                            Spacer(Modifier.width(w * 0.025f))
                        }
                        Column(Modifier.weight(1f)) {
                            AutoFitText(
                                (exif.deviceLabel ?: "LenzFrame").uppercase(), color = frameInk(Ink),
                                fontSize = (w.value * 0.030f).sp,
                                fontWeight = FontWeight.SemiBold, letterSpacing = 1.5.sp,
                                maxLines = 1, overflow = TextOverflow.Ellipsis,
                            )
                            exif.locationLabel?.let {
                                AutoFitText(
                                    it, color = frameInk(Sub), fontSize = (w.value * 0.026f).sp,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            if (exif.paramsLine.isNotEmpty()) AutoFitText(
                                exif.paramsLine.uppercase(), color = frameInk(Sub),
                                fontSize = (w.value * 0.030f).sp, letterSpacing = 1.5.sp,
                                maxLines = 1, overflow = TextOverflow.Ellipsis,
                            )
                            exif.dateLabel?.let {
                                AutoFitText(it, color = frameInk(Sub), fontSize = (w.value * 0.026f).sp, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }

    override fun renderExport(context: Context, photo: Bitmap, exif: ExifData, colorMatrixValues: FloatArray, logo: LogoChoice): Bitmap {
        val e = exportCard(photo, exif, colorMatrixValues, 0.022f, 0.022f, 0.145f)
        val w = e.w
        val lineY = e.bandTop + w * 0.018f
        val line = Paint().apply { color = SUB; alpha = 115 }
        e.canvas.drawRect(w * 0.022f, lineY, w * 0.978f, lineY + w * 0.0016f, line)
        val centerY = e.bandTop + w * 0.082f
        val markW = brandMarkWidth(logo, w * 0.06f, w * 0.20f)
        e.canvas.drawBrandMark(context, logo, w * 0.022f + markW / 2f, centerY, w * 0.06f, w * 0.20f)
        val leftX = w * 0.022f + markW +
            if (logo.visible) w * 0.025f else 0f
        val devicePaint = textPaint(w * 0.030f, INK, medium = true).apply { letterSpacing = 0.14f }
        val twoLeft = exif.locationLabel != null
        e.canvas.drawTextCenteredY(
            fitText((exif.deviceLabel ?: "LenzFrame").uppercase(), devicePaint, w * 0.42f),
            leftX, centerY - if (twoLeft) w * 0.024f else 0f, devicePaint,
        )
        exif.locationLabel?.let {
            e.canvas.drawTextCenteredY(it, leftX, centerY + w * 0.028f, textPaint(w * 0.026f, SUB))
        }
        val twoRight = exif.paramsLine.isNotEmpty() && exif.dateLabel != null
        if (exif.paramsLine.isNotEmpty()) {
            val p = textPaint(w * 0.030f, SUB).apply { letterSpacing = 0.14f }
            e.canvas.rightText(
                exif.paramsLine.uppercase(), w * 0.978f,
                centerY - if (twoRight) w * 0.024f else 0f, p,
            )
        }
        exif.dateLabel?.let {
            e.canvas.rightText(
                it, w * 0.978f, centerY + if (twoRight) w * 0.028f else 0f,
                textPaint(w * 0.026f, SUB),
            )
        }
        return e.bitmap
    }
}

/** Vivo Centro: logo grande centralizada, linha de informações e assinatura abaixo. */
object VivoCenterFrame : FrameRenderer {
    override val id = "vivocenter"
    override val displayName = "Vivo Centro"
    override val category = "Minimalista"
    override fun photoRectInCard(photoAspect: Float, options: FrameOptions): PhotoRect =
        photoRectFromCardWidthUnits(photoAspect, 0.07f, 0.04f, 0.86f)
    override val isVip = false
    override fun cardHeightPerWidth(photoAspect: Float) =
        0.04f + 0.86f / photoAspect + 0.34f

    private fun infoLine(exif: ExifData): String = listOfNotNull(
        exif.dateLabel?.substringBefore(" "),
        exif.deviceLabel,
        exif.paramsLine.takeIf { it.isNotEmpty() },
    ).joinToString("   |   ")

    @Composable
    override fun Preview(bitmap: Bitmap, exif: ExifData, modifier: Modifier, colorFilter: ColorFilter?, logo: LogoChoice) {
        BoxWithConstraints(modifier = modifier) {
            val w = maxWidth
            // Foto com sombra suave sobre o cartão, como no app atual.
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(w * 0.03f))
                    .frameCardBg(Color.White, bitmap)
                    .padding(start = w * 0.07f, end = w * 0.07f, top = w * 0.04f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(Modifier.graphicsLayer {
                    shadowElevation = 18f
                    shape = RoundedCornerShape(2.dp)
                    clip = true
                }) {
                    FramePhoto(bitmap, displayName, colorFilter)
                }
                Column(
                    Modifier.fillMaxWidth().height(w * 0.34f)
                        // Logo oculta: sem a linha protagonista, o
                        // conteúdo centra na faixa (faixa fixa).
                        .padding(
                            top = w * if (logo.visible) 0.035f else 0.11f,
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (logo.visible) {
                        BrandMark(logo, w * 0.085f, w * 0.52f)
                    }
                    val info = infoLine(exif)
                    if (info.isNotEmpty()) {
                        if (logo.visible) {
                            Spacer(Modifier.height(w * 0.030f))
                        }
                        AutoFitText(
                            info, color = frameInk(Ink), fontSize = (w.value * 0.032f).sp,
                            fontWeight = FontWeight.Medium, maxLines = 1,
                            overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
                        )
                    }
                    Spacer(Modifier.height(w * 0.020f))
                    AutoFitText(
                        exif.signatureLabel ?: "", color = frameInk(Sub), fontSize = (w.value * 0.028f).sp,
                        maxLines = 1, textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }

    override fun renderExport(context: Context, photo: Bitmap, exif: ExifData, colorMatrixValues: FloatArray, logo: LogoChoice): Bitmap {
        val e = exportCard(photo, exif, colorMatrixValues, 0.07f, 0.04f, 0.34f)
        val w = e.w
        var y = e.bandTop + w * 0.035f + w * 0.042f
        if (logo.visible) {
            e.canvas.drawBrandMark(context, logo, w / 2f, y, w * 0.085f, w * 0.52f)
            y += w * 0.085f
        } else {
            // Sem a linha da logo: desce pra centrar o resto.
            y += w * 0.045f
        }
        val info = infoLine(exif)
        if (info.isNotEmpty()) {
            val p = textPaint(w * 0.032f, INK, medium = true)
            e.canvas.drawTextCentered(fitText(info, p, w * 0.88f), w / 2f, y, p)
            y += w * 0.055f
        }
        e.canvas.drawTextCentered(exif.signatureLabel ?: "", w / 2f, y, textPaint(w * 0.028f, SUB))
        return e.bitmap
    }
}

/** Três Colunas: logo à esquerda, modelo + parâmetros no centro, data à direita. */
object ThreeColsFrame : FrameRenderer {
    override val id = "threecols"
    override val displayName = "Três Colunas"
    override val category = "Minimalista"
    override fun photoRectInCard(photoAspect: Float, options: FrameOptions): PhotoRect =
        photoRectFromCardWidthUnits(photoAspect, 0.03f, 0.03f, 0.94f)
    override val isVip = false
    override fun cardHeightPerWidth(photoAspect: Float) =
        0.03f + 0.94f / photoAspect + 0.20f

    @Composable
    override fun Preview(bitmap: Bitmap, exif: ExifData, modifier: Modifier, colorFilter: ColorFilter?, logo: LogoChoice) {
        BoxWithConstraints(modifier = modifier) {
            val w = maxWidth
            Card(bitmap, displayName, colorFilter, w * 0.03f, w * 0.03f) {
                Row(
                    Modifier.fillMaxWidth().height(w * 0.20f)
                        .padding(top = w * 0.025f),
                    verticalAlignment = Alignment.Top,
                ) {
                    Box(Modifier.width(w * 0.27f), contentAlignment = Alignment.CenterStart) {
                        BrandMark(logo, w * 0.075f, w * 0.25f)
                    }
                    Column(
                        Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        AutoFitText(
                            exif.deviceLabel ?: "LenzFrame", color = frameInk(Ink),
                            fontSize = (w.value * 0.042f).sp, fontWeight = FontWeight.Bold,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                        if (exif.paramsLine.isNotEmpty()) AutoFitText(
                            exif.paramsLine, color = frameInk(Ink),
                            fontSize = (w.value * 0.032f).sp, maxLines = 1,
                            overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
                        )
                        AutoFitText(
                            exif.signatureLabel ?: "", color = frameInk(Sub), fontSize = (w.value * 0.028f).sp,
                            maxLines = 1, textAlign = TextAlign.Center,
                        )
                    }
                    Box(Modifier.width(w * 0.27f), contentAlignment = Alignment.TopEnd) {
                        Column(horizontalAlignment = Alignment.End) {
                            exif.locationLabel?.let {
                                AutoFitText(
                                    it, color = frameInk(Ink), fontSize = (w.value * 0.030f).sp,
                                    fontWeight = FontWeight.Bold, maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            exif.dateLabel?.let {
                                AutoFitText(it, color = frameInk(Sub), fontSize = (w.value * 0.028f).sp, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }

    override fun renderExport(context: Context, photo: Bitmap, exif: ExifData, colorMatrixValues: FloatArray, logo: LogoChoice): Bitmap {
        val e = exportCard(photo, exif, colorMatrixValues, 0.03f, 0.03f, 0.20f)
        val w = e.w
        val topY = e.bandTop + w * 0.025f
        val markW = brandMarkWidth(logo, w * 0.075f, w * 0.25f)
        e.canvas.drawBrandMark(
            context, logo, w * 0.03f + markW / 2f, topY + w * 0.038f, w * 0.075f, w * 0.25f,
        )
        var y = topY + w * 0.028f
        val devicePaint = textPaint(w * 0.042f, INK, bold = true)
        e.canvas.drawTextCentered(
            fitText(exif.deviceLabel ?: "LenzFrame", devicePaint, w * 0.42f), w / 2f, y, devicePaint,
        )
        y += w * 0.058f
        if (exif.paramsLine.isNotEmpty()) {
            e.canvas.drawTextCentered(exif.paramsLine, w / 2f, y, textPaint(w * 0.032f, INK))
            y += w * 0.052f
        }
        e.canvas.drawTextCentered(exif.signatureLabel ?: "", w / 2f, y, textPaint(w * 0.028f, SUB))
        var ry = topY + w * 0.024f
        exif.locationLabel?.let {
            e.canvas.rightText(it, w * 0.97f, ry, textPaint(w * 0.030f, INK, bold = true))
            ry += w * 0.052f
        }
        exif.dateLabel?.let {
            e.canvas.rightText(it, w * 0.97f, ry, textPaint(w * 0.028f, SUB))
        }
        return e.bitmap
    }
}

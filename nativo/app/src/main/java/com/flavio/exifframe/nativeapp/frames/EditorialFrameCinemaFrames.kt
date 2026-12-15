package com.flavio.exifframe.nativeapp.frames

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.flavio.exifframe.nativeapp.ui.theme.AppFonts
import com.flavio.exifframe.nativeapp.ui.theme.FrameFont
import com.flavio.exifframe.nativeapp.ui.theme.PlexMonoFamily
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flavio.exifframe.nativeapp.data.exif.ExifData
import com.flavio.exifframe.nativeapp.data.frame.FrameOptions
import com.flavio.exifframe.nativeapp.data.logo.LogoChoice
import com.flavio.exifframe.nativeapp.data.logo.SvgLogoRenderer

/**
 * Molduras Editorial + Frame + Cinema do app atual (ids/nomes/categorias/
 * geometrias fiéis ao código dele). Editorial: Editorial Revista e
 * Editorial Capa grátis, Capa Letras VIP. Frame: Frame e Fina com
 * Assinatura grátis. Cinema: Letterbox e Filme 35mm grátis.
 *
 * Sem Perfil/legenda ainda no nativo: onde o app atual usa assinatura do
 * usuário entra o placeholder "Lenzframe" (mesmo padrão da Signature) e o
 * título da Capa Letras usa o aparelho; localização usa o GPS do EXIF.
 * Logo selecionada colorida/legível, EXIF ausente omitido, prévia=exportação.
 */

private val InkE = Color(0xFF141414)
private val SubE = Color(0xFF7D7666)
private val Cream = Color(0xFFF2EFE4)
private const val INK_E = 0xFF141414.toInt()
private const val SUB_E = 0xFF7D7666.toInt()
private const val CREAM = 0xFFF2EDE4.toInt()

private fun serifPaint(
    sizePx: Float, color: Int, bold: Boolean = false, exifText: Boolean = true,
): android.text.TextPaint =
    textPaint(sizePx, color, bold = bold, exifText = exifText).apply {
        if (exifText) {
            // Serifada é só o Padrão desta moldura: a fonte
            // escolhida na aba Moldura manda (antes o override
            // abaixo apagava a escolha na exportação).
            applyExifFontStyle(
                FrameFont.MANROPE, if (bold) 700 else 400, serifBase = true,
            )
        } else {
            // Decorativo sobre a foto (letras da Capa Letras):
            // serifada fixa, sem itálico/sublinhado da aba.
            typeface = Typeface.create(
                Typeface.SERIF, if (bold) Typeface.BOLD else Typeface.NORMAL,
            )
            textSkewX = 0f
            flags = flags and Paint.UNDERLINE_TEXT_FLAG.inv()
        }
    }

private fun monoPaint(sizePx: Float, color: Int, bold: Boolean = false): android.text.TextPaint =
    textPaint(sizePx, color, bold = bold, font = FrameFont.PLEX_MONO)

private class CardGeom(
    val bitmap: Bitmap, val canvas: Canvas, val w: Float,
    val photoX: Float, val photoY: Float, val photoW: Float, val photoH: Float,
)

/** Cartão genérico: fundo [bg], foto em (sideFrac, topFrac), faixas acima/abaixo. */
private fun exportGeom(
    photo: Bitmap, matrix: FloatArray,
    sideFrac: Float, topFrac: Float, bottomFrac: Float, bg: Int,
): CardGeom {
    val photoWfrac = 1f - sideFrac * 2
    val w = photo.width / photoWfrac
    val aspect = photo.width.toFloat() / photo.height.toFloat()
    val photoH = w * photoWfrac / aspect
    val h = w * topFrac + photoH + w * bottomFrac
    val bitmap = Bitmap.createBitmap(w.toInt(), h.toInt(), Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.drawRoundRect(
        RectF(0f, 0f, w, h), w * 0.03f, w * 0.03f,
        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = effectiveCardBgInt(bg) },
    )
    canvas.drawBlurCardBg(photo, w, h, w * 0.03f)
    canvas.drawPhoto(photo, w * sideFrac, w * topFrac, w * photoWfrac, photoH, matrix)
    return CardGeom(bitmap, canvas, w, w * sideFrac, w * topFrac, w * photoWfrac, photoH)
}

private fun Canvas.hairline(x0: Float, x1: Float, y: Float, thickness: Float, color: Int, alpha: Int = 128) {
    drawRect(x0, y, x1, y + thickness, Paint().apply { this.color = color; this.alpha = alpha })
}

private fun Canvas.rightTextE(text: String, rightX: Float, centerY: Float, paint: Paint) {
    // Auto-fit: texto alinhado à direita nunca passa da borda
    // esquerda do cartão (fonte encolhe, texto inteiro).
    fitText(text, paint, rightX * 0.98f)
    drawTextCenteredY(text, rightX - paint.measureText(text), centerY, paint)
}

/** Logo sem selo (só marca selecionada; LenzFrame = nada, como nas barras do app atual). */
@Composable
private fun LogoOnly(choice: LogoChoice, refH: Dp, maxW: Dp) {
    // Sem logo (ou LenzFrame): nada e nenhum vão reservado — quem
    // chama reflui/centra o conteúdo restante na faixa fixa.
    if (choice.logo.isLenzFrame || !choice.visible) return
    BrandMark(choice, refH, maxW)
}

/** A logo (só marca) aparece nesta moldura? */
private fun logoOnlyVisible(choice: LogoChoice): Boolean =
    choice.visible && !choice.logo.isLenzFrame

private fun Canvas.drawLogoOnly(
    context: Context, choice: LogoChoice, cx: Float, cy: Float, refH: Float, maxW: Float,
): Float = if (choice.logo.isLenzFrame || !choice.visible) 0f else drawBrandMark(context, choice, cx, cy, refH, maxW)

/* ---------------- Editorial ---------------- */

/** Editorial Revista: cabeçalho de revista + 3 colunas (CÂMERA/PARÂMETROS/AUTOR). */
object EditorialRevistaFrame : FrameRenderer {
    override val id = "editorial"
    override val displayName = "Editorial Revista"
    override val category = "Editorial"
    override fun photoRectInCard(photoAspect: Float, options: FrameOptions): PhotoRect =
        photoRectFromCardWidthUnits(photoAspect, 0.025f, top(photoAspect), 0.95f)
    override val isVip = false
    private fun top(aspect: Float) = (0.075f / aspect).coerceIn(0.09f, 0.16f)
    private fun band(aspect: Float) = (0.19f / aspect).coerceIn(0.24f, 0.40f)
    override fun cardHeightPerWidth(photoAspect: Float) =
        top(photoAspect) + 0.95f / photoAspect + band(photoAspect)

    @Composable
    override fun Preview(bitmap: Bitmap, exif: ExifData, modifier: Modifier, colorFilter: ColorFilter?, logo: LogoChoice) {
        BoxWithConstraints(modifier = modifier) {
            val w = maxWidth
            val aspect = bitmap.width.toFloat() / bitmap.height.toFloat()
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(w * 0.03f))
                    .frameCardBg(Color.White, bitmap).padding(horizontal = w * 0.025f),
            ) {
                Column(Modifier.fillMaxWidth().height(w * top(aspect))) {
                    Row(
                        Modifier.fillMaxWidth().padding(top = w * 0.018f),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AutoFitText(
                            "FOTOGRAFIA", color = frameInk(InkE), fontFamily = exifFontFamily(FontFamily.Serif),
                            fontSize = (w.value * 0.038f).sp, fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp, maxLines = 1,
                            modifier = Modifier.weight(1f),
                        )
                        exif.dateLabel?.let {
                            AutoFitText(it.substringBefore(" "), color = frameInk(SubE),
                                fontSize = (w.value * 0.026f).sp, maxLines = 1)
                        }
                    }
                    Spacer(Modifier.height(w * 0.016f))
                    Box(Modifier.fillMaxWidth().height(1.dp).background(SubE.copy(alpha = 0.5f)))
                    Spacer(Modifier.height(w * 0.006f))
                    Box(Modifier.fillMaxWidth().height(2.dp).background(SubE.copy(alpha = 0.5f)))
                }
                FramePhoto(bitmap, displayName, colorFilter)
                Column(Modifier.fillMaxWidth().height(w * band(aspect)).padding(top = w * 0.02f)) {
                    Box(Modifier.fillMaxWidth().height(1.dp).background(SubE.copy(alpha = 0.5f)))
                    Spacer(Modifier.height(w * 0.004f))
                    Box(Modifier.fillMaxWidth().height(2.dp).background(SubE.copy(alpha = 0.5f)))
                    Spacer(Modifier.height(w * 0.022f))
                    Row(Modifier.fillMaxWidth()) {
                        Column(Modifier.weight(1f)) {
                            AutoFitText("CÂMERA", color = frameInk(SubE), fontSize = (w.value * 0.022f).sp,
                                fontWeight = FontWeight.SemiBold, letterSpacing = 1.5.sp, maxLines = 1)
                            AutoFitText(exif.deviceLabel ?: "LenzFrame", color = frameInk(InkE),
                                fontFamily = exifFontFamily(FontFamily.Serif), fontWeight = FontWeight.Bold,
                                fontSize = (w.value * 0.036f).sp, maxLines = 1,
                                overflow = TextOverflow.Ellipsis)
                        }
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            AutoFitText("PARÂMETROS", color = frameInk(SubE), fontSize = (w.value * 0.022f).sp,
                                fontWeight = FontWeight.SemiBold, letterSpacing = 1.5.sp, maxLines = 1)
                            exif.focalLabel?.let {
                                AutoFitText(it, color = frameInk(InkE), fontFamily = exifFontFamily(FontFamily.Serif),
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = (w.value * 0.044f).sp, maxLines = 1)
                            }
                            val rest = listOfNotNull(exif.apertureLabel, exif.shutterLabel, exif.isoLabel)
                                .joinToString("  ")
                            if (rest.isNotEmpty()) AutoFitText(rest, color = frameInk(SubE),
                                fontFamily = exifFontFamily(PlexMonoFamily),
                                fontSize = (w.value * 0.026f).sp, maxLines = 1,
                                overflow = TextOverflow.Ellipsis)
                        }
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                            AutoFitText("AUTOR", color = frameInk(SubE), fontSize = (w.value * 0.022f).sp,
                                fontWeight = FontWeight.SemiBold, letterSpacing = 1.5.sp, maxLines = 1)
                            AutoFitText(exif.signatureLabel ?: "", color = frameInk(InkE),
                                fontSize = (w.value * 0.028f).sp,
                                fontWeight = FontWeight.SemiBold, maxLines = 1)
                            exif.dateLabel?.let {
                                AutoFitText(it, color = frameInk(SubE), fontSize = (w.value * 0.024f).sp, maxLines = 1)
                            }
                        }
                    }
                    Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                        LogoOnly(logo, w * 0.055f, w * 0.26f)
                    }
                }
            }
        }
    }

    override fun renderExport(context: Context, photo: Bitmap, exif: ExifData, colorMatrixValues: FloatArray, logo: LogoChoice): Bitmap {
        val aspect = photo.width.toFloat() / photo.height.toFloat()
        val g = exportGeom(photo, colorMatrixValues, 0.025f, top(aspect), band(aspect), 0xFFFFFFFF.toInt())
        val w = g.w; val pad = w * 0.025f; val c = g.canvas
        val titlePaint = serifPaint(w * 0.038f, INK_E, bold = true).apply { letterSpacing = 0.12f }
        c.drawTextCenteredY("FOTOGRAFIA", pad, w * 0.040f, titlePaint)
        exif.dateLabel?.let {
            c.rightTextE(it.substringBefore(" "), w - pad, w * 0.040f, textPaint(w * 0.026f, SUB_E))
        }
        val hy = g.photoY - w * 0.022f
        c.hairline(pad, w - pad, hy, w * 0.0016f, SUB_E)
        c.hairline(pad, w - pad, hy + w * 0.007f, w * 0.003f, SUB_E)
        val bandTop = g.photoY + g.photoH
        c.hairline(pad, w - pad, bandTop + w * 0.02f, w * 0.0016f, SUB_E)
        c.hairline(pad, w - pad, bandTop + w * 0.027f, w * 0.003f, SUB_E)
        val labelPaint = textPaint(w * 0.022f, SUB_E, medium = true).apply { letterSpacing = 0.16f }
        val ly = bandTop + w * 0.062f
        c.drawTextCenteredY("CÂMERA", pad, ly, labelPaint)
        c.drawTextCentered("PARÂMETROS", w / 2f, ly, labelPaint)
        c.rightTextE("AUTOR", w - pad, ly, labelPaint)
        val camPaint = serifPaint(w * 0.036f, INK_E, bold = true)
        c.drawTextCenteredY(
            fitText(exif.deviceLabel ?: "LenzFrame", camPaint, w * 0.32f),
            pad, ly + w * 0.042f, camPaint,
        )
        exif.focalLabel?.let {
            c.drawTextCentered(it, w / 2f, ly + w * 0.048f, serifPaint(w * 0.044f, INK_E, bold = true))
        }
        val rest = listOfNotNull(exif.apertureLabel, exif.shutterLabel, exif.isoLabel).joinToString("  ")
        if (rest.isNotEmpty()) c.drawTextCentered(rest, w / 2f, ly + w * 0.092f, monoPaint(w * 0.026f, SUB_E))
        c.rightTextE(exif.signatureLabel ?: "", w - pad, ly + w * 0.040f, textPaint(w * 0.028f, INK_E, medium = true))
        exif.dateLabel?.let {
            c.rightTextE(it, w - pad, ly + w * 0.078f, textPaint(w * 0.024f, SUB_E))
        }
        c.drawLogoOnly(context, logo, w / 2f, bandTop + w * band(aspect) - w * 0.045f, w * 0.055f, w * 0.26f)
        return g.bitmap
    }
}

/** Editorial Capa: cabeçalho centrado de revista + linha de informações embaixo. */
object EditorialCapaFrame : FrameRenderer {
    override val id = "cover"
    override val displayName = "Editorial Capa"
    override val category = "Editorial"
    override fun photoRectInCard(photoAspect: Float, options: FrameOptions): PhotoRect =
        photoRectFromCardWidthUnits(photoAspect, 0.025f, top(photoAspect), 0.95f)
    override val isVip = false
    private fun top(aspect: Float) = (0.155f / aspect).coerceIn(0.17f, 0.30f)
    // Faixa dimensionada pelo conteúdo (filete + respiro + logo +
    // duas linhas + respiro final ≈ 0,16 da largura): o mínimo
    // antigo (0,13) cortava a segunda linha em foto larga
    // (feedback de aparelho). Prévia e exportação usam a mesma.
    private fun band(aspect: Float) = (0.12f / aspect).coerceIn(0.175f, 0.24f)
    override fun cardHeightPerWidth(photoAspect: Float) =
        top(photoAspect) + 0.95f / photoAspect + band(photoAspect)

    @Composable
    override fun Preview(bitmap: Bitmap, exif: ExifData, modifier: Modifier, colorFilter: ColorFilter?, logo: LogoChoice) {
        BoxWithConstraints(modifier = modifier) {
            val w = maxWidth
            val aspect = bitmap.width.toFloat() / bitmap.height.toFloat()
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(w * 0.03f))
                    .frameCardBg(Color.White, bitmap).padding(horizontal = w * 0.025f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(
                    Modifier.fillMaxWidth().height(w * top(aspect)).padding(top = w * 0.02f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    AutoFitText("REVISTA DE FOTOGRAFIA", color = frameInk(SubE),
                        fontSize = (w.value * 0.024f).sp, fontWeight = FontWeight.SemiBold,
                        letterSpacing = 3.sp, maxLines = 1)
                    AutoFitText("FOTOGRAFIA", color = frameInk(InkE), fontFamily = exifFontFamily(FontFamily.Serif),
                        fontSize = (w.value * 0.062f).sp, fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp, maxLines = 1)
                    Spacer(Modifier.weight(1f))
                    Box(Modifier.fillMaxWidth().height(1.dp).background(SubE.copy(alpha = 0.5f)))
                    Spacer(Modifier.height(w * 0.012f))
                }
                FramePhoto(bitmap, displayName, colorFilter)
                Column(
                    Modifier.fillMaxWidth().height(w * band(aspect)).padding(top = w * 0.014f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(Modifier.fillMaxWidth().height(1.dp).background(SubE.copy(alpha = 0.5f)))
                    // Sem logo, metade da linha dela vira respiro
                    // e as linhas centram na faixa.
                    Spacer(
                        Modifier.height(
                            w * if (logoOnlyVisible(logo)) 0.02f else 0.042f,
                        ),
                    )
                    LogoOnly(logo, w * 0.045f, w * 0.24f)
                    val line1 = listOfNotNull(
                        exif.deviceLabel?.uppercase(),
                        exif.paramsLine.uppercase().takeIf { it.isNotEmpty() },
                    ).joinToString("    —    ")
                    if (line1.isNotEmpty()) AutoFitText(line1, color = frameInk(InkE),
                        fontSize = (w.value * 0.027f).sp, fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.5.sp, maxLines = 1,
                        overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                    val line2 = listOfNotNull(exif.signatureLabel, exif.dateLabel, exif.locationLabel)
                        .joinToString("   •   ")
                    AutoFitText(line2, color = frameInk(SubE), fontSize = (w.value * 0.024f).sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center)
                }
            }
        }
    }

    override fun renderExport(context: Context, photo: Bitmap, exif: ExifData, colorMatrixValues: FloatArray, logo: LogoChoice): Bitmap {
        val aspect = photo.width.toFloat() / photo.height.toFloat()
        val g = exportGeom(photo, colorMatrixValues, 0.025f, top(aspect), band(aspect), 0xFFFFFFFF.toInt())
        val w = g.w; val pad = w * 0.025f; val c = g.canvas
        val kickPaint = textPaint(w * 0.024f, SUB_E, medium = true).apply { letterSpacing = 0.28f }
        c.drawTextCentered("REVISTA DE FOTOGRAFIA", w / 2f, w * 0.038f, kickPaint)
        val titlePaint = serifPaint(w * 0.062f, INK_E, bold = true).apply { letterSpacing = 0.08f }
        c.drawTextCentered("FOTOGRAFIA", w / 2f, w * 0.095f, titlePaint)
        c.hairline(pad, w - pad, g.photoY - w * 0.014f, w * 0.0016f, SUB_E)
        val bandTop = g.photoY + g.photoH
        c.hairline(pad, w - pad, bandTop + w * 0.014f, w * 0.0016f, SUB_E)
        var y = bandTop + w * 0.055f
        c.drawLogoOnly(context, logo, w / 2f, y, w * 0.045f, w * 0.24f)
        y += if (logoOnlyVisible(logo)) w * 0.045f else w * 0.022f
        val line1 = listOfNotNull(
            exif.deviceLabel?.uppercase(),
            exif.paramsLine.uppercase().takeIf { it.isNotEmpty() },
        ).joinToString("    —    ")
        if (line1.isNotEmpty()) {
            val p = textPaint(w * 0.027f, INK_E, medium = true).apply { letterSpacing = 0.12f }
            c.drawTextCentered(fitText(line1, p, w * 0.92f), w / 2f, y, p)
            y += w * 0.042f
        }
        val line2 = listOfNotNull(exif.signatureLabel, exif.dateLabel, exif.locationLabel).joinToString("   •   ")
        val p2 = textPaint(w * 0.024f, SUB_E)
        c.drawTextCentered(fitText(line2, p2, w * 0.92f), w / 2f, y, p2)
        return g.bitmap
    }
}

/** Capa Letras (VIP): foto cheia, título serifado gigante na vertical sobre a foto. */
object CapaLetrasFrame : FrameRenderer {
    override val id = "coverbig"
    override val displayName = "Capa Letras"
    override val category = "Editorial"
    override fun photoRectInCard(photoAspect: Float, options: FrameOptions): PhotoRect =
        PhotoRect.Full
    override val isVip = true
    override fun cardHeightPerWidth(photoAspect: Float) = 1f / photoAspect

    private fun title(exif: ExifData): String =
        (exif.locationLabel ?: exif.authorLabel ?: exif.deviceLabel ?: "LENZFRAME").uppercase()

    @Composable
    override fun Preview(bitmap: Bitmap, exif: ExifData, modifier: Modifier, colorFilter: ColorFilter?, logo: LogoChoice) {
        BoxWithConstraints(modifier = modifier) {
            val w = maxWidth
            val aspect = bitmap.width.toFloat() / bitmap.height.toFloat()
            Box(
                Modifier.fillMaxWidth().height(w / aspect)
                    .clip(RoundedCornerShape(w * 0.03f)),
            ) {
                FramePhoto(bitmap, displayName, colorFilter)
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.22f),
                            0.45f to Color.Black.copy(alpha = 0.04f),
                            1f to Color.Black.copy(alpha = 0.48f),
                        )
                    )
                )
                Column(
                    Modifier.fillMaxSize().padding(top = w * 0.03f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    LogoOnly(logo, w * 0.06f, w * 0.34f)
                }
                val letters = title(exif).toList()
                val fsFrac = minOf(0.17f, 0.76f / aspect / maxOf(1, letters.size))
                Column(
                    Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                ) {
                    letters.forEach { ch ->
                        // Título decorativo sobre a foto: serifada
                        // fixa, fora da fonte EXIF (exportação idem).
                        AutoFitText(
                            ch.toString(), color = Color.White,
                            fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
                            fontSize = (w.value * fsFrac).sp,
                            style = TextStyle(shadow = Shadow(Color.Black.copy(alpha = 0.45f), Offset(0f, 2f), 12f)),
                            maxLines = 1,
                            exifText = false,
                        )
                    }
                }
                Column(
                    Modifier.fillMaxSize().padding(bottom = w * 0.03f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.Bottom,
                ) {
                    val line1 = listOfNotNull(
                        exif.deviceLabel,
                        exif.paramsLine.takeIf { it.isNotEmpty() },
                    ).joinToString("   •   ")
                    // Linhas sobre a foto: fora da fonte EXIF,
                    // como na exportação (exifText = false lá).
                    if (line1.isNotEmpty()) AutoFitText(line1, color = Color.White,
                        fontSize = (w.value * 0.028f).sp, fontWeight = FontWeight.SemiBold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center, exifText = false)
                    val line2 = listOfNotNull(exif.dateLabel?.substringBefore(" "), exif.locationLabel)
                        .joinToString("   •   ")
                    if (line2.isNotEmpty()) AutoFitText(line2, color = Color.White.copy(alpha = 0.85f),
                        fontSize = (w.value * 0.024f).sp, maxLines = 1,
                        overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
                        exifText = false)
                }
            }
        }
    }

    override fun renderExport(context: Context, photo: Bitmap, exif: ExifData, colorMatrixValues: FloatArray, logo: LogoChoice): Bitmap {
        val g = exportGeom(photo, colorMatrixValues, 0f, 0f, 0f, 0xFF000000.toInt())
        val w = g.w; val h = g.photoH; val c = g.canvas
        val grad = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, h,
                intArrayOf(0x38000000, 0x0A000000, 0x7A000000),
                floatArrayOf(0f, 0.45f, 1f), Shader.TileMode.CLAMP,
            )
        }
        c.drawRect(0f, 0f, w, h, grad)
        c.drawLogoOnly(context, logo, w / 2f, h * 0.08f, w * 0.06f, w * 0.34f)
        val letters = title(exif).toList()
        val fs = minOf(w * 0.17f, h * 0.76f / maxOf(1, letters.size)).coerceAtLeast(w * 0.03f)
        val paint = serifPaint(fs, 0xFFFFFFFF.toInt(), bold = true, exifText = false).apply {
            setShadowLayer(fs * 0.18f, 0f, 2f, 0x73000000)
        }
        val lh = fs * 1.14f
        var y = (h - (lh * letters.size - fs * 0.14f)) / 2f + fs * 0.5f - h * 0.035f
        letters.forEach { ch ->
            c.drawTextCentered(ch.toString(), w / 2f, y, paint)
            y += lh
        }
        val line1 = listOfNotNull(exif.deviceLabel, exif.paramsLine.takeIf { it.isNotEmpty() })
            .joinToString("   •   ")
        val line2 = listOfNotNull(exif.dateLabel?.substringBefore(" "), exif.locationLabel)
            .joinToString("   •   ")
        var yB = h - w * 0.035f
        if (line2.isNotEmpty()) {
            val p = textPaint(w * 0.024f, 0xD9FFFFFF.toInt(), exifText = false).apply {
                setShadowLayer(5f, 0f, 1f, 0x80000000.toInt())
            }
            c.drawTextCentered(fitText(line2, p, w * 0.92f), w / 2f, yB, p)
            yB -= w * 0.045f
        }
        if (line1.isNotEmpty()) {
            val p = textPaint(w * 0.028f, 0xFFFFFFFF.toInt(), medium = true, exifText = false).apply {
                setShadowLayer(5f, 0f, 1f, 0x80000000.toInt())
            }
            c.drawTextCentered(fitText(line1, p, w * 0.92f), w / 2f, yB, p)
        }
        return g.bitmap
    }
}

/* ---------------- Frame ---------------- */

/** Frame: borda branca ampla em volta da foto + legenda centrada embaixo. */
object FrameWideFrame : FrameRenderer {
    override val id = "framewide"
    override val displayName = "Frame"
    override val category = "Frame"
    override fun photoRectInCard(photoAspect: Float, options: FrameOptions): PhotoRect =
        border(photoAspect).let { b ->
            photoRectFromCardWidthUnits(photoAspect, b, b, 1f - b * 2)
        }
    override val isVip = false
    private fun border(aspect: Float) = 0.10f * maxOf(1f, 1f / aspect) / (1f + 0.20f * maxOf(1f, 1f / aspect))
    override fun cardHeightPerWidth(photoAspect: Float): Float {
        val b = border(photoAspect)
        return b + (1f - b * 2) / photoAspect + maxOf(b, 0.13f)
    }

    @Composable
    override fun Preview(bitmap: Bitmap, exif: ExifData, modifier: Modifier, colorFilter: ColorFilter?, logo: LogoChoice) {
        BoxWithConstraints(modifier = modifier) {
            val w = maxWidth
            val aspect = bitmap.width.toFloat() / bitmap.height.toFloat()
            val b = border(aspect)
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(w * 0.02f))
                    .frameCardBg(Color.White, bitmap)
                    .padding(start = w * b, end = w * b, top = w * b),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                FramePhoto(bitmap, displayName, colorFilter)
                Column(
                    Modifier.fillMaxWidth().height(w * maxOf(b, 0.13f)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                ) {
                    val l1 = listOfNotNull(exif.locationLabel, exif.dateLabel?.substringBefore(" "))
                        .joinToString("     ")
                    if (l1.isNotEmpty()) AutoFitText(l1, color = frameInk(InkE),
                        fontSize = (w.value * 0.028f).sp, fontWeight = FontWeight.Medium,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center)
                    AutoFitText(exif.signatureLabel ?: "", color = frameInk(SubE), fontSize = (w.value * 0.028f).sp,
                        maxLines = 1, textAlign = TextAlign.Center)
                }
            }
        }
    }

    override fun renderExport(context: Context, photo: Bitmap, exif: ExifData, colorMatrixValues: FloatArray, logo: LogoChoice): Bitmap {
        val aspect = photo.width.toFloat() / photo.height.toFloat()
        val b = border(aspect)
        val g = exportGeom(photo, colorMatrixValues, b, b, maxOf(b, 0.13f), 0xFFFFFFFF.toInt())
        val w = g.w; val c = g.canvas
        val bandTop = g.photoY + g.photoH
        val centerY = bandTop + w * maxOf(b, 0.13f) / 2f
        val l1 = listOfNotNull(exif.locationLabel, exif.dateLabel?.substringBefore(" ")).joinToString("     ")
        val p = textPaint(w * 0.028f, INK_E, medium = true)
        if (l1.isNotEmpty()) {
            c.drawTextCentered(fitText(l1, p, w * 0.9f), w / 2f, centerY - w * 0.024f, p)
            c.drawTextCentered(exif.signatureLabel ?: "", w / 2f, centerY + w * 0.028f, textPaint(w * 0.028f, SUB_E))
        } else {
            c.drawTextCentered(exif.signatureLabel ?: "", w / 2f, centerY, textPaint(w * 0.028f, SUB_E))
        }
        return g.bitmap
    }
}

/** Fina com Assinatura: borda fina creme uniforme + assinatura dentro da foto. */
object FrameThinFrame : FrameRenderer {
    override val id = "framethin"
    override val displayName = "Fina com Assinatura"
    override val category = "Frame"
    override fun photoRectInCard(photoAspect: Float, options: FrameOptions): PhotoRect =
        photoRectFromCardWidthUnits(photoAspect, 0.012f, 0.012f, 0.976f)
    override val isVip = false
    override fun cardHeightPerWidth(photoAspect: Float) =
        0.012f + 0.976f / photoAspect + 0.012f

    @Composable
    override fun Preview(bitmap: Bitmap, exif: ExifData, modifier: Modifier, colorFilter: ColorFilter?, logo: LogoChoice) {
        BoxWithConstraints(modifier = modifier) {
            val w = maxWidth
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(w * 0.015f))
                    .frameCardBg(Color(0xFFF2E9D8), bitmap).padding(w * 0.012f),
            ) {
                FramePhoto(bitmap, displayName, colorFilter)
                // Assinatura sobre a foto: fora da fonte EXIF,
                // como na exportação (exifText = false lá).
                AutoFitText(
                    exif.signatureLabel ?: "", color = Color.White.copy(alpha = 0.96f),
                    fontSize = (w.value * 0.028f).sp, fontWeight = FontWeight.SemiBold,
                    style = TextStyle(shadow = Shadow(Color.Black.copy(alpha = 0.5f), Offset(0f, 1f), 6f)),
                    maxLines = 1,
                    exifText = false,
                    modifier = Modifier.align(Alignment.BottomEnd)
                        .padding(end = w * 0.03f, bottom = w * 0.03f),
                )
            }
        }
    }

    override fun renderExport(context: Context, photo: Bitmap, exif: ExifData, colorMatrixValues: FloatArray, logo: LogoChoice): Bitmap {
        val g = exportGeom(photo, colorMatrixValues, 0.012f, 0.012f, 0.012f, 0xFFF2E9D8.toInt())
        val w = g.w
        val p = textPaint(w * 0.028f, 0xF5FFFFFF.toInt(), medium = true, exifText = false).apply {
            setShadowLayer(5f, 0f, 1f, 0x80000000.toInt())
        }
        g.canvas.rightTextE(
            exif.signatureLabel ?: "", g.photoX + g.photoW - w * 0.03f,
            g.photoY + g.photoH - w * 0.042f, p,
        )
        return g.bitmap
    }
}

/* ---------------- Cinema ---------------- */

/** Letterbox: barras pretas de cinema em cima/embaixo + parâmetros em mono. */
object LetterboxFrame : FrameRenderer {
    override val id = "letterbox"
    override val displayName = "Letterbox"
    override val category = "Cinema"
    override fun photoRectInCard(photoAspect: Float, options: FrameOptions): PhotoRect =
        photoRectFromCardWidthUnits(photoAspect, 0f, bar(photoAspect), 1f)
    override val isVip = false
    private fun bar(aspect: Float) = (0.085f / aspect).coerceIn(0.09f, 0.17f)
    override fun cardHeightPerWidth(photoAspect: Float) =
        bar(photoAspect) + 1f / photoAspect + bar(photoAspect) * 2

    @Composable
    override fun Preview(bitmap: Bitmap, exif: ExifData, modifier: Modifier, colorFilter: ColorFilter?, logo: LogoChoice) {
        BoxWithConstraints(modifier = modifier) {
            val w = maxWidth
            val aspect = bitmap.width.toFloat() / bitmap.height.toFloat()
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(w * 0.02f))
                    .frameCardBg(Color.Black, bitmap),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(w * bar(aspect)))
                FramePhoto(bitmap, displayName, colorFilter)
                Column(
                    Modifier.fillMaxWidth().height(w * bar(aspect) * 2)
                        .padding(horizontal = w * 0.04f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                ) {
                    LogoOnly(logo, w * 0.05f, w * 0.24f)
                    val lb = listOfNotNull(
                        exif.focalLabel, exif.apertureLabel, exif.shutterLabel,
                        exif.isoLabel?.let { "ISO " + it.removePrefix("ISO") },
                    ).joinToString("   •   ")
                    if (lb.isNotEmpty()) AutoFitText(lb, color = frameInk(Cream),
                        fontFamily = exifFontFamily(PlexMonoFamily),
                        fontSize = (w.value * 0.028f).sp, maxLines = 1,
                        overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                    val l2 = listOfNotNull(
                        exif.deviceLabel, exif.signatureLabel,
                        exif.dateLabel?.substringBefore(" "), exif.locationLabel,
                    ).joinToString("   •   ")
                    AutoFitText(l2, color = frameInk(Color(0xFF8F8A80)), fontFamily = exifFontFamily(PlexMonoFamily),
                        fontSize = (w.value * 0.024f).sp, maxLines = 1,
                        overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                }
            }
        }
    }

    override fun renderExport(context: Context, photo: Bitmap, exif: ExifData, colorMatrixValues: FloatArray, logo: LogoChoice): Bitmap {
        val aspect = photo.width.toFloat() / photo.height.toFloat()
        val g = exportGeom(photo, colorMatrixValues, 0f, bar(aspect), bar(aspect) * 2, 0xFF000000.toInt())
        val w = g.w; val c = g.canvas
        val bandTop = g.photoY + g.photoH
        var y = bandTop + w * bar(aspect) * 0.55f
        c.drawLogoOnly(context, logo, w / 2f, y, w * 0.05f, w * 0.24f)
        // Sem logo, as linhas sobem e centram na barra (a prévia
        // usa Arrangement.Center sem a linha da logo).
        y += if (logoOnlyVisible(logo)) w * 0.055f else w * 0.01f
        val lb = listOfNotNull(
            exif.focalLabel, exif.apertureLabel, exif.shutterLabel,
            exif.isoLabel?.let { "ISO " + it.removePrefix("ISO") },
        ).joinToString("   •   ")
        if (lb.isNotEmpty()) {
            val p = monoPaint(w * 0.028f, CREAM)
            c.drawTextCentered(fitText(lb, p, w * 0.92f), w / 2f, y, p)
            y += w * 0.048f
        }
        val l2 = listOfNotNull(
            exif.deviceLabel, exif.signatureLabel, exif.dateLabel?.substringBefore(" "), exif.locationLabel,
        ).joinToString("   •   ")
        val p2 = monoPaint(w * 0.024f, 0xFF8F8A80.toInt())
        c.drawTextCentered(fitText(l2, p2, w * 0.92f), w / 2f, y, p2)
        return g.bitmap
    }
}

/** Filme 35mm: tiras pretas com furos de filme + linha de códigos/EXIF em mono. */
object Film35Frame : FrameRenderer {
    override val id = "film35"
    override val displayName = "Filme 35mm"
    override val category = "Cinema"
    override fun photoRectInCard(photoAspect: Float, options: FrameOptions): PhotoRect =
        photoRectFromCardWidthUnits(photoAspect, 0.043f, strip, 0.914f)
    override val isVip = false
    private val strip = 0.078f
    override fun cardHeightPerWidth(photoAspect: Float) =
        strip + 0.914f / photoAspect + strip * 2.05f

    @Composable
    private fun Holes(w: Dp) {
        val holeColor = frameInk(Color(0xFFDDD6C4))
        ComposeCanvas(Modifier.fillMaxWidth().height(w * strip)) {
            val stripH = size.height
            val hw = stripH * 0.60f; val hh = stripH * 0.42f
            val step = hw + hw * 0.62f
            var x = -step * 0.35f
            while (x < size.width) {
                drawRoundRect(
                    color = holeColor,
                    topLeft = Offset(x, (stripH - hh) / 2f),
                    size = androidx.compose.ui.geometry.Size(hw, hh),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(minOf(6f, hh * 0.28f)),
                )
                x += step
            }
        }
    }

    @Composable
    override fun Preview(bitmap: Bitmap, exif: ExifData, modifier: Modifier, colorFilter: ColorFilter?, logo: LogoChoice) {
        BoxWithConstraints(modifier = modifier) {
            val w = maxWidth
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(w * 0.02f))
                    .frameCardBg(Color(0xFF0A0A0A), bitmap),
            ) {
                Holes(w)
                Box(Modifier.padding(horizontal = w * 0.043f)) {
                    FramePhoto(bitmap, displayName, colorFilter)
                }
                Holes(w)
                Row(
                    Modifier.fillMaxWidth().height(w * strip * 1.05f)
                        .padding(horizontal = w * 0.035f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (!logo.logo.isLenzFrame && logo.visible) {
                        BrandMark(logo, w * 0.045f, w * 0.18f)
                        Spacer(Modifier.width(w * 0.02f))
                    }
                    AutoFitText("▸ 24A", color = frameInk(Color(0xFFC9A86A)),
                        fontFamily = exifFontFamily(PlexMonoFamily),
                        fontSize = (w.value * 0.026f).sp, maxLines = 1)
                    val center = listOfNotNull(
                        exif.deviceLabel, exif.focalLabel, exif.apertureLabel,
                        exif.shutterLabel, exif.isoLabel?.let { "ISO " + it.removePrefix("ISO") },
                    ).joinToString("   ")
                    AutoFitText(center, color = frameInk(Cream), fontFamily = exifFontFamily(PlexMonoFamily),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = (w.value * 0.026f).sp, maxLines = 1,
                        overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f).padding(horizontal = w * 0.02f))
                    val right = listOfNotNull(
                        exif.dateLabel?.substringBefore(" "), exif.locationLabel,
                    ).joinToString("   ")
                    if (right.isNotEmpty()) AutoFitText(right, color = frameInk(Cream).copy(alpha = 0.75f),
                        fontFamily = exifFontFamily(PlexMonoFamily),
                        fontSize = (w.value * 0.026f).sp, maxLines = 1,
                        overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }

    override fun renderExport(context: Context, photo: Bitmap, exif: ExifData, colorMatrixValues: FloatArray, logo: LogoChoice): Bitmap {
        val g = exportGeom(photo, colorMatrixValues, 0.043f, strip, strip * 2.05f, 0xFF0A0A0A.toInt())
        val w = g.w; val c = g.canvas
        val stripH = w * strip
        fun holes(yCenter: Float) {
            val hw = stripH * 0.60f; val hh = stripH * 0.42f
            val step = hw + hw * 0.62f
            var x = -step * 0.35f
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = remapInkInt(0xFFDDD6C4.toInt(), com.flavio.exifframe.nativeapp.data.frame.FrameOptionsStore.current.frameBg) }
            while (x < w) {
                c.drawRoundRect(
                    RectF(x, yCenter - hh / 2f, x + hw, yCenter + hh / 2f),
                    minOf(6f, hh * 0.28f), minOf(6f, hh * 0.28f), p,
                )
                x += step
            }
        }
        holes(stripH / 2f)
        val botY = g.photoY + g.photoH
        holes(botY + stripH / 2f)
        val zoneCY = botY + stripH + stripH * 1.05f / 2f
        val fs = w * 0.026f
        var leftX = w * 0.035f
        if (!logo.logo.isLenzFrame && logo.visible) {
            val markW = brandMarkWidth(logo, w * 0.045f, w * 0.18f)
            c.drawBrandMark(context, logo, leftX + markW / 2f, zoneCY, w * 0.045f, w * 0.18f)
            leftX += markW + w * 0.02f
        }
        val codePaint = monoPaint(fs, 0xFFC9A86A.toInt())
        c.drawTextCenteredY("▸ 24A", leftX, zoneCY, codePaint)
        val leftEnd = leftX + codePaint.measureText("▸ 24A")
        val right = listOfNotNull(exif.dateLabel?.substringBefore(" "), exif.locationLabel)
            .joinToString("   ")
        var rightStart = w - w * 0.035f
        if (right.isNotEmpty()) {
            val rp = monoPaint(fs, 0xBFF2EDE4.toInt())
            rightStart -= rp.measureText(right)
            c.rightTextE(right, w - w * 0.035f, zoneCY, rp)
        }
        val center = listOfNotNull(
            exif.deviceLabel, exif.focalLabel, exif.apertureLabel,
            exif.shutterLabel, exif.isoLabel?.let { "ISO " + it.removePrefix("ISO") },
        ).joinToString("   ")
        if (center.isNotEmpty()) {
            val availL = leftEnd + w * 0.02f
            val availR = rightStart - w * 0.02f
            var cs = fs
            var cp = monoPaint(cs, CREAM, bold = true)
            while (cs > w * 0.012f && cp.measureText(center) > minOf(w * 0.52f, availR - availL)) {
                cs *= 0.94f; cp = monoPaint(cs, CREAM, bold = true)
            }
            val cw = cp.measureText(center)
            var cx = w / 2f
            if (cx - cw / 2f < availL || cx + cw / 2f > availR) cx = (availL + availR) / 2f
            c.drawTextCentered(center, cx, zoneCY, cp)
        }
        return g.bitmap
    }
}

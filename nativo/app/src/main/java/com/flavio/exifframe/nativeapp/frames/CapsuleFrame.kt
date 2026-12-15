package com.flavio.exifframe.nativeapp.frames

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Paint
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.ColorFilter
import com.flavio.exifframe.nativeapp.data.exif.ExifData
import com.flavio.exifframe.nativeapp.data.frame.FrameOptions
import com.flavio.exifframe.nativeapp.data.logo.LogoChoice
import com.flavio.exifframe.nativeapp.ui.theme.FrameFont
import com.flavio.exifframe.nativeapp.ui.theme.OxaniumFamily

/**
 * Moldura Capsule (Minimalista): cartão branco, foto, faixa inferior com o
 * aparelho centralizado ao lado do selo e, abaixo, as caixinhas de
 * parâmetros (valor dentro, rótulo embaixo): 1/100 S · 247 ISO · 23 mm ·
 * 1.75 F. Caixinha sem dado não aparece.
 */
object CapsuleFrame : FrameRenderer {
    override val id: String = "lseries03"
    override val displayName: String = "Capsule"
    override val category: String = "Minimalista"
    override fun photoRectInCard(photoAspect: Float, options: FrameOptions): PhotoRect =
        photoRectFromCardWidthUnits(photoAspect, 0.035f, 0.035f, 0.93f)

    override fun cardHeightPerWidth(photoAspect: Float): Float =
        0.035f + 0.93f / photoAspect + 0.30f

    // Altura exata da faixa abaixo da foto, em frações da largura:
    // respiro + linha aparelho/selo + caixinhas (se houver dado) +
    // respiro final. Logo oculta fecha o vão: a linha encolhe pra
    // altura do texto do aparelho (sem selo nem respiro lateral) e
    // o aparelho centra sozinho, como a brandRowCenter do atual
    // (sealW=0). A MESMA conta dimensiona prévia, exportação,
    // cardHeightPerWidth exata e o retângulo do overlay.
    private fun bandHeight(exif: ExifData, logo: LogoChoice): Float {
        val hasPills = exif.shutterValue != null || exif.isoValue != null ||
            exif.focalValue != null || exif.apertureValue != null
        return 0.04f + rowHeight(logo) +
            (if (hasPills) 0.035f + PILL_H + 0.012f + LABEL_H else 0f) +
            0.045f
    }

    private fun rowHeight(logo: LogoChoice): Float =
        maxOf(DEVICE_H, brandMarkHeight(logo, 0.055f, 0.4f))

    override fun cardHeightPerWidth(
        photoAspect: Float, exif: ExifData?, logo: LogoChoice?,
    ): Float = if (exif == null || logo == null) {
        cardHeightPerWidth(photoAspect)
    } else {
        0.035f + 0.93f / photoAspect + bandHeight(exif, logo)
    }

    override fun photoRectInCard(
        photoAspect: Float, options: FrameOptions,
        exif: ExifData?, logo: LogoChoice?,
    ): PhotoRect = photoRectFromExactCardHeight(
        photoAspect, 0.035f, 0.035f, 0.93f,
        cardHeightPerWidth(photoAspect, exif, logo),
    )

    // Alturas de texto da faixa (fonte × 1,2, a linha da prévia).
    private const val DEVICE_H = 0.042f * 1.2f
    private const val PILL_H = 0.014f * 2 + 0.034f * 1.2f
    private const val LABEL_H = 0.026f * 1.2f

    @Composable
    override fun Preview(bitmap: Bitmap, exif: ExifData, modifier: Modifier, colorFilter: ColorFilter?, logo: LogoChoice) {
        BoxWithConstraints(modifier = modifier) {
            val w = maxWidth
            val side = w * 0.035f
            val pills = listOfNotNull(
                exif.shutterValue?.let { it to "S" },
                exif.isoValue?.let { it to "ISO" },
                exif.focalValue?.let { it to "mm" },
                exif.apertureValue?.let { it to "F" },
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(w * 0.03f))
                    .frameCardBg(Color.White, bitmap)
                    .padding(start = side, end = side, top = side),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                FramePhoto(bitmap, displayName, colorFilter)
                Spacer(Modifier.height(w * 0.04f))

                // Aparelho centralizado com o selo ao lado; logo
                // oculta, sem respiro lateral e linha só do texto.
                Row(
                    modifier = Modifier.height(w * rowHeight(logo)),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AutoFitText(
                        text = exif.deviceLabel ?: "LenzFrame",
                        fontFamily = lSeriesFontFamily(),
                        color = frameInk(Color(0xFF111111)),
                        fontSize = (w.value * 0.042f).sp,
                        lineHeight = (w.value * 0.042f * 1.2f).sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (logo.visible) {
                        Spacer(Modifier.padding(horizontal = w * 0.015f))
                        BrandMark(logo, w * 0.055f, w * 0.4f)
                    }
                }

                if (pills.isNotEmpty()) {
                    Spacer(Modifier.height(w * 0.035f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        pills.forEachIndexed { index, (value, label) ->
                            if (index > 0) Spacer(Modifier.padding(horizontal = w * 0.012f))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .height(w * PILL_H)
                                        .clip(RoundedCornerShape(w * 0.02f))
                                        .border(
                                            1.dp,
                                            Color(0xFFBBBBBB),
                                            RoundedCornerShape(w * 0.02f),
                                        )
                                        .padding(
                                            horizontal = w * 0.035f,
                                            vertical = w * 0.014f,
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    AutoFitText(
                                        text = value,
                                        fontFamily = lSeriesFontFamily(),
                                        color = frameInk(Color(0xFF111111)),
                                        fontSize = (w.value * 0.034f).sp,
                                        lineHeight = (w.value * 0.034f * 1.2f).sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                    )
                                }
                                Spacer(Modifier.height(w * 0.012f))
                                AutoFitText(
                                    text = label,
                                    fontFamily = lSeriesFontFamily(),
                                    color = frameInk(Color(0xFF777777)),
                                    fontSize = (w.value * 0.026f).sp,
                                    lineHeight = (w.value * LABEL_H).sp,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(w * 0.045f))
            }
        }
    }

    override fun renderExport(context: Context, photo: Bitmap, exif: ExifData, colorMatrixValues: FloatArray, logo: LogoChoice): Bitmap {
        // Mesmas frações da prévia: margem 0.035, foto 0.93 da largura.
        val w = photo.width / 0.93f
        val aspect = photo.width.toFloat() / photo.height.toFloat()
        val photoH = w * 0.93f / aspect
        val pills = listOfNotNull(
            exif.shutterValue?.let { it to "S" },
            exif.isoValue?.let { it to "ISO" },
            exif.focalValue?.let { it to "mm" },
            exif.apertureValue?.let { it to "F" },
        )
        val pillH = w * PILL_H
        val rowH = w * rowHeight(logo)
        // Altura exata da faixa (mesma conta da prévia/overlay).
        val h = w * 0.035f + photoH + w * bandHeight(exif, logo)
        val (bitmap, canvas) = newCardBitmap(w.toInt(), h.toInt(), w * 0.03f, photo)

        canvas.drawPhoto(photo, w * 0.035f, w * 0.035f, w * 0.93f, photoH, colorMatrixValues)

        // Aparelho centralizado com o selo ao lado.
        val rowTop = w * 0.035f + photoH + w * 0.04f
        val devicePaint = textPaint(w * 0.042f, 0xFF111111.toInt(), font = FrameFont.OXANIUM, bold = true)
        val sealSize = w * 0.055f
        // Logo oculta: sem respiro nem largura reservada — o
        // aparelho centra sozinho (vão fechado, como na prévia).
        val gap = if (logo.visible) w * 0.03f else 0f
        val markW = brandMarkWidth(logo, sealSize, w * 0.4f)
        val device = fitText(
            exif.deviceLabel ?: "LenzFrame", devicePaint, w * 0.93f - gap - markW,
        )
        val deviceW = devicePaint.measureText(device)
        val startX = (w - (deviceW + gap + markW)) / 2f
        canvas.drawTextCenteredY(device, startX, rowTop + rowH / 2f, devicePaint)
        canvas.drawBrandMark(
            context, logo, startX + deviceW + gap + markW / 2f, rowTop + rowH / 2f,
            sealSize, w * 0.4f,
        )

        if (pills.isNotEmpty()) {
            val valuePaint = textPaint(w * 0.034f, 0xFF111111.toInt(), font = FrameFont.OXANIUM, medium = true)
            val labelPaint = textPaint(w * 0.026f, 0xFF777777.toInt(), font = FrameFont.OXANIUM)
            val pillGap = w * 0.024f
            val pillWidths = pills.map { (value, _) ->
                valuePaint.measureText(value) + w * 0.035f * 2
            }
            val totalW = pillWidths.sum() + pillGap * (pills.size - 1)
            var x = (w - totalW) / 2f
            val pillTop = rowTop + rowH + w * 0.035f
            val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFBBBBBB.toInt()
                style = Paint.Style.STROKE
                strokeWidth = w * 0.0028f
            }
            pills.forEachIndexed { index, (value, label) ->
                val pillW = pillWidths[index]
                canvas.drawRoundRect(
                    android.graphics.RectF(x, pillTop, x + pillW, pillTop + pillH),
                    w * 0.02f, w * 0.02f, border,
                )
                canvas.drawTextCentered(
                    value, x + pillW / 2f, pillTop + pillH / 2f, valuePaint,
                )
                canvas.drawTextCentered(
                    label, x + pillW / 2f,
                    pillTop + pillH + w * 0.012f + w * LABEL_H / 2f, labelPaint,
                )
                x += pillW + pillGap
            }
        }
        return bitmap
    }
}

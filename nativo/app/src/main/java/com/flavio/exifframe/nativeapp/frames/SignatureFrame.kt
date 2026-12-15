package com.flavio.exifframe.nativeapp.frames

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.ColorFilter
import com.flavio.exifframe.nativeapp.data.exif.ExifData
import com.flavio.exifframe.nativeapp.data.frame.FrameOptions
import com.flavio.exifframe.nativeapp.data.logo.LogoChoice
import com.flavio.exifframe.nativeapp.ui.theme.FrameFont
import com.flavio.exifframe.nativeapp.ui.theme.OxaniumFamily

/**
 * Moldura Signature (Minimalista): cartão branco, foto, e abaixo,
 * centralizados: aparelho + linha de parâmetros e a assinatura.
 * A assinatura por enquanto é o texto fixo "Lenzframe" — vira editável
 * quando o Perfil entrar no nativo.
 */
object SignatureFrame : FrameRenderer {
    override val id: String = "lseries04"
    override val displayName: String = "Signature"
    override val category: String = "Minimalista"
    override fun photoRectInCard(photoAspect: Float, options: FrameOptions): PhotoRect =
        photoRectFromCardWidthUnits(photoAspect, 0.06f, 0.06f, 0.88f)

    override fun cardHeightPerWidth(photoAspect: Float): Float =
        0.06f + 0.88f / photoAspect + 0.24f

    // Altura exata da faixa abaixo da foto (frações da largura):
    // respiro + aparelho + parâmetros (se houver) + assinatura/
    // logo (se houver) + respiro final. Logo oculta mostra a
    // assinatura no lugar (como antes); sem assinatura e sem logo
    // visível, a linha some com o respiro dela — vão fechado. A
    // MESMA conta dimensiona prévia, exportação, altura exata e
    // o retângulo do overlay.
    private fun signatureHeight(exif: ExifData, logo: LogoChoice): Float =
        if (logo.visible && !logo.logo.isLenzFrame) {
            brandMarkHeight(logo, 0.05f, 0.45f)
        } else if (exif.signatureLabel != null) {
            SIGNATURE_H
        } else {
            0f
        }

    private fun bandHeight(exif: ExifData, logo: LogoChoice): Float {
        val sigH = signatureHeight(exif, logo)
        return 0.05f + DEVICE_H +
            (if (exif.paramsLine.isNotEmpty()) 0.015f + PARAMS_H else 0f) +
            (if (sigH > 0f) 0.02f + sigH else 0f) +
            0.05f
    }

    override fun cardHeightPerWidth(
        photoAspect: Float, exif: ExifData?, logo: LogoChoice?,
    ): Float = if (exif == null || logo == null) {
        cardHeightPerWidth(photoAspect)
    } else {
        0.06f + 0.88f / photoAspect + bandHeight(exif, logo)
    }

    override fun photoRectInCard(
        photoAspect: Float, options: FrameOptions,
        exif: ExifData?, logo: LogoChoice?,
    ): PhotoRect = photoRectFromExactCardHeight(
        photoAspect, 0.06f, 0.06f, 0.88f,
        cardHeightPerWidth(photoAspect, exif, logo),
    )

    private const val DEVICE_H = 0.04f * 1.2f
    private const val PARAMS_H = 0.032f * 1.2f
    private const val SIGNATURE_H = 0.03f * 1.2f

    @Composable
    override fun Preview(bitmap: Bitmap, exif: ExifData, modifier: Modifier, colorFilter: ColorFilter?, logo: LogoChoice) {
        BoxWithConstraints(modifier = modifier) {
            val w = maxWidth
            val side = w * 0.06f
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(w * 0.03f))
                    .frameCardBg(Color.White, bitmap)
                    .padding(start = side, end = side, top = side),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                FramePhoto(bitmap, displayName, colorFilter)
                Spacer(Modifier.height(w * 0.05f))
                AutoFitText(
                    text = exif.deviceLabel ?: "LenzFrame",
                    fontFamily = lSeriesFontFamily(),
                    color = frameInk(Color(0xFF111111)),
                    fontSize = (w.value * 0.04f).sp,
                    lineHeight = (w.value * DEVICE_H).sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (exif.paramsLine.isNotEmpty()) {
                    Spacer(Modifier.height(w * 0.015f))
                    AutoFitText(
                        text = exif.paramsLine,
                        fontFamily = lSeriesFontFamily(),
                        color = frameInk(Color(0xFF555555)),
                        fontSize = (w.value * 0.032f).sp,
                        lineHeight = (w.value * PARAMS_H).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                // Assinatura/logo só com conteúdo: sem os dois, a
                // linha e o respiro dela somem (bandHeight).
                if (signatureHeight(exif, logo) > 0f) {
                    Spacer(Modifier.height(w * 0.02f))
                    if (logo.visible && !logo.logo.isLenzFrame) {
                        // Marca selecionada no lugar da assinatura, em cores.
                        BrandMark(logo, w * 0.05f, w * 0.45f)
                    } else {
                        AutoFitText(
                            text = exif.signatureLabel ?: "",
                            fontFamily = lSeriesFontFamily(),
                            color = frameInk(Color(0xFF999999)),
                            fontSize = (w.value * 0.03f).sp,
                            lineHeight = (w.value * SIGNATURE_H).sp,
                            maxLines = 1,
                        )
                    }
                }
                Spacer(Modifier.height(w * 0.05f))
            }
        }
    }

    override fun renderExport(context: Context, photo: Bitmap, exif: ExifData, colorMatrixValues: FloatArray, logo: LogoChoice): Bitmap {
        // Mesmas frações da prévia: laterais/topo 0.06, foto 0.88 da largura.
        val w = photo.width / 0.88f
        val aspect = photo.width.toFloat() / photo.height.toFloat()
        val photoH = w * 0.88f / aspect
        val hasParams = exif.paramsLine.isNotEmpty()
        val signatureH = w * signatureHeight(exif, logo)
        // Altura exata da faixa (mesma conta da prévia/overlay).
        val h = w * 0.06f + photoH + w * bandHeight(exif, logo)
        val (bitmap, canvas) = newCardBitmap(w.toInt(), h.toInt(), w * 0.03f, photo)

        canvas.drawPhoto(photo, w * 0.06f, w * 0.06f, w * 0.88f, photoH, colorMatrixValues)

        var y = w * 0.06f + photoH + w * 0.05f
        val devicePaint = textPaint(w * 0.04f, 0xFF111111.toInt(), font = FrameFont.OXANIUM, bold = true)
        val device = fitText(exif.deviceLabel ?: "LenzFrame", devicePaint, w * 0.88f)
        canvas.drawTextCentered(device, w / 2f, y + w * DEVICE_H / 2f, devicePaint)
        y += w * DEVICE_H

        if (hasParams) {
            y += w * 0.015f
            val paramsPaint = textPaint(w * 0.032f, 0xFF555555.toInt(), font = FrameFont.OXANIUM)
            val params = fitText(exif.paramsLine, paramsPaint, w * 0.88f)
            canvas.drawTextCentered(params, w / 2f, y + w * PARAMS_H / 2f, paramsPaint)
            y += w * PARAMS_H
        }

        if (signatureH > 0f) {
            y += w * 0.02f
            if (logo.visible && !logo.logo.isLenzFrame) {
                canvas.drawBrandMark(
                    context, logo, w / 2f, y + signatureH / 2f, w * 0.05f, w * 0.45f,
                )
            } else {
                val signaturePaint = textPaint(w * 0.03f, 0xFF999999.toInt(), font = FrameFont.OXANIUM)
                canvas.drawTextCentered(
                    exif.signatureLabel ?: "", w / 2f, y + signatureH / 2f, signaturePaint,
                )
            }
        }
        return bitmap
    }
}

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
 * Moldura Centerpiece (Parâmetros): cartão branco, aparelho pequeno no
 * canto superior direito, foto, e abaixo, centralizados, o selo preto e a
 * linha de parâmetros em vermelho ("23mm f/1.75 1/100s ISO247").
 */
object CenterpieceFrame : FrameRenderer {
    override val id: String = "lseries02"
    override val displayName: String = "Centerpiece"
    override val category: String = "Parâmetros"
    override fun photoRectInCard(photoAspect: Float, options: FrameOptions): PhotoRect =
        photoRectFromCardWidthUnits(photoAspect, 0.06f, 0.055f, 0.88f)

    override fun cardHeightPerWidth(photoAspect: Float): Float =
        0.055f + 0.88f / photoAspect + 0.235f

    // Altura exata da faixa abaixo da foto (frações da largura):
    // respiro + selo/logo (se visível) + parâmetros (se houver) +
    // respiro final. Logo oculta fecha o vão: sem a linha do selo
    // e sem o respiro extra entre selo e parâmetros — sobra um
    // respiro só, como as lines[] do atual (hasSeal=false). A
    // MESMA conta dimensiona prévia, exportação, altura exata e
    // o retângulo do overlay.
    private fun bandHeight(exif: ExifData, logo: LogoChoice): Float {
        val markH = brandMarkHeight(logo, 0.085f, 0.5f)
        val hasParams = exif.paramsLine.isNotEmpty()
        return when {
            markH > 0f -> 0.045f + markH +
                (if (hasParams) 0.025f + PARAMS_H else 0f) + 0.055f
            hasParams -> 0.045f + PARAMS_H + 0.055f
            else -> 0.06f
        }
    }

    override fun cardHeightPerWidth(
        photoAspect: Float, exif: ExifData?, logo: LogoChoice?,
    ): Float = if (exif == null || logo == null) {
        cardHeightPerWidth(photoAspect)
    } else {
        0.055f + 0.88f / photoAspect + bandHeight(exif, logo)
    }

    override fun photoRectInCard(
        photoAspect: Float, options: FrameOptions,
        exif: ExifData?, logo: LogoChoice?,
    ): PhotoRect = photoRectFromExactCardHeight(
        photoAspect, 0.06f, 0.055f, 0.88f,
        cardHeightPerWidth(photoAspect, exif, logo),
    )

    private const val PARAMS_H = 0.032f * 1.2f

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
                    .padding(start = side, end = side, top = w * 0.02f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Aparelho pequeno, canto superior direito do cartão.
                AutoFitText(
                    text = exif.deviceLabel ?: "",
                    fontFamily = lSeriesFontFamily(),
                    color = frameInk(Color(0xFF333333)),
                    fontSize = (w.value * 0.028f).sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.End)
                        .height(w * 0.035f),
                )
                FramePhoto(bitmap, displayName, colorFilter)
                // Faixa exata (bandHeight): logo oculta não deixa
                // linha vazia nem respiro dobrado.
                if (logo.visible) {
                    Spacer(Modifier.height(w * 0.045f))
                    BrandMark(logo, w * 0.085f, w * 0.5f)
                    if (exif.paramsLine.isNotEmpty()) {
                        Spacer(Modifier.height(w * 0.025f))
                    }
                } else if (exif.paramsLine.isNotEmpty()) {
                    Spacer(Modifier.height(w * 0.045f))
                }
                if (exif.paramsLine.isNotEmpty()) {
                    AutoFitText(
                        text = exif.paramsLine,
                        fontFamily = lSeriesFontFamily(),
                        color = frameInk(Color(0xFFC62828)),
                        fontSize = (w.value * 0.032f).sp,
                        lineHeight = (w.value * PARAMS_H).sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(w * 0.055f))
                } else if (logo.visible) {
                    Spacer(Modifier.height(w * 0.055f))
                } else {
                    Spacer(Modifier.height(w * 0.06f))
                }
            }
        }
    }

    override fun renderExport(context: Context, photo: Bitmap, exif: ExifData, colorMatrixValues: FloatArray, logo: LogoChoice): Bitmap {
        // Mesmas frações da prévia: laterais 0.06, foto 0.88 da largura.
        val w = photo.width / 0.88f
        val aspect = photo.width.toFloat() / photo.height.toFloat()
        val photoH = w * 0.88f / aspect
        val hasParams = exif.paramsLine.isNotEmpty()
        val markH = brandMarkHeight(logo, w * 0.085f, w * 0.5f)
        // Altura exata da faixa (mesma conta da prévia/overlay).
        val h = w * 0.02f + w * 0.035f + photoH + w * bandHeight(exif, logo)
        val (bitmap, canvas) = newCardBitmap(w.toInt(), h.toInt(), w * 0.03f, photo)

        // Aparelho pequeno, canto superior direito.
        val devicePaint = textPaint(w * 0.028f, 0xFF333333.toInt(), font = FrameFont.OXANIUM, bold = true)
        val device = fitText(exif.deviceLabel ?: "", devicePaint, w * 0.88f)
        if (device.isNotEmpty()) {
            val deviceW = devicePaint.measureText(device)
            canvas.drawTextCenteredY(
                device, w - w * 0.06f - deviceW, w * 0.02f + w * 0.035f / 2f, devicePaint,
            )
        }

        val photoTop = w * 0.02f + w * 0.035f
        canvas.drawPhoto(photo, w * 0.06f, photoTop, w * 0.88f, photoH, colorMatrixValues)

        var y = photoTop + photoH
        val sealSize = w * 0.085f
        if (markH > 0f) {
            y += w * 0.045f
            canvas.drawBrandMark(context, logo, w / 2f, y + markH / 2f, sealSize, w * 0.5f)
            y += markH
            if (hasParams) y += w * 0.025f
        } else if (hasParams) {
            y += w * 0.045f
        }
        if (hasParams) {
            val paramsPaint = textPaint(w * 0.032f, 0xFFC62828.toInt(), font = FrameFont.OXANIUM, medium = true)
            val params = fitText(exif.paramsLine, paramsPaint, w * 0.88f)
            canvas.drawTextCentered(params, w / 2f, y + w * PARAMS_H / 2f, paramsPaint)
        }
        return bitmap
    }
}

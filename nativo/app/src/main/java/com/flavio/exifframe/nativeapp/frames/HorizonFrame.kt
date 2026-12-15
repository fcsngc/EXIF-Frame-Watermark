package com.flavio.exifframe.nativeapp.frames

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Paint
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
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
 * Moldura Horizon (Clássico), primeira do nativo.
 *
 * Visual igual ao do app atual: cartão branco, foto com margem fina nas
 * laterais e no topo, faixa inferior branca com o aparelho à esquerda
 * ("vivo X90 Pro+"), selo circular preto, divisor e a linha de parâmetros
 * à direita ("23mm f/1.75 1/100s ISO247").
 *
 * Tudo escala com a largura do cartão (BoxWithConstraints), pra prévia e,
 * depois, exportação manterem as mesmas proporções em qualquer tamanho.
 */
object HorizonFrame : FrameRenderer {
    override val id: String = "lseries01"
    override val displayName: String = "Horizon"
    override val category: String = "Clássico"
    override fun photoRectInCard(photoAspect: Float, options: FrameOptions): PhotoRect =
        photoRectFromCardWidthUnits(photoAspect, 0.035f, 0.035f, 0.93f)

    override fun cardHeightPerWidth(photoAspect: Float): Float =
        0.035f + 0.93f / photoAspect + 0.145f

    @Composable
    override fun Preview(bitmap: Bitmap, exif: ExifData, modifier: Modifier, colorFilter: ColorFilter?, logo: LogoChoice) {
        BoxWithConstraints(modifier = modifier) {
            val cardWidth = maxWidth
            // Proporções relativas à largura do cartão.
            val sideMargin = cardWidth * 0.035f
            val bandHeight = cardWidth * 0.145f
            val deviceFont = (cardWidth.value * 0.042f).sp
            val paramsFont = (cardWidth.value * 0.036f).sp
            val sealSize = cardWidth * 0.075f

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(cardWidth * 0.03f))
                    .frameCardBg(Color.White, bitmap)
                    .padding(
                        start = sideMargin,
                        end = sideMargin,
                        top = sideMargin,
                    ),
            ) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Foto com moldura Horizon",
                    contentScale = ContentScale.Crop,
                    colorFilter = colorFilter,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(bitmap.width.toFloat() / bitmap.height.toFloat()),
                )

                // Faixa inferior: aparelho | selo | parâmetros
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(bandHeight),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AutoFitText(
                        text = exif.deviceLabel ?: "LenzFrame",
                        fontFamily = lSeriesFontFamily(),
                        color = frameInk(Color(0xFF111111)),
                        fontSize = deviceFont,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )

                    // Marca: selo ƒ (LenzFrame) ou logo selecionada
                    // em cores. Oculta, sem respiro: o divisor
                    // encosta no aparelho (sealW=0 no atual).
                    if (logo.visible) {
                        Spacer(Modifier.width(cardWidth * 0.03f))
                        BrandMark(logo, sealSize, cardWidth * 0.32f)
                    }

                    if (exif.paramsLine.isNotEmpty()) {
                        Spacer(Modifier.width(cardWidth * 0.03f))
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(bandHeight * 0.42f)
                                .background(Color(0xFFCCCCCC)),
                        )
                        Spacer(Modifier.width(cardWidth * 0.03f))
                        AutoFitText(
                            text = exif.paramsLine,
                            fontFamily = lSeriesFontFamily(),
                            color = frameInk(Color(0xFF333333)),
                            fontSize = paramsFont,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }

    override fun renderExport(context: Context, photo: Bitmap, exif: ExifData, colorMatrixValues: FloatArray, logo: LogoChoice): Bitmap {
        // Mesmas frações da prévia: margem 0.035, foto 0.93 da largura, faixa 0.145.
        val w = photo.width / 0.93f
        val aspect = photo.width.toFloat() / photo.height.toFloat()
        val h = w * cardHeightPerWidth(aspect)
        val (bitmap, canvas) = newCardBitmap(w.toInt(), h.toInt(), w * 0.03f, photo)

        val side = w * 0.035f
        val photoH = w * 0.93f / aspect
        canvas.drawPhoto(photo, side, side, w * 0.93f, photoH, colorMatrixValues)

        // Faixa inferior: aparelho | selo | divisor | parâmetros.
        val bandTop = side + photoH
        val bandH = w * 0.145f
        val centerY = bandTop + bandH / 2f
        val gap = w * 0.03f
        val sealSize = w * 0.075f

        val params = exif.paramsLine
        val paramsPaint = textPaint(w * 0.036f, 0xFF333333.toInt(), font = FrameFont.OXANIUM)
        val paramsW = if (params.isNotEmpty()) paramsPaint.measureText(params) else 0f
        val dividerW = if (params.isNotEmpty()) gap * 2 + w * 0.0028f else 0f

        val devicePaint = textPaint(w * 0.042f, 0xFF111111.toInt(), font = FrameFont.OXANIUM, bold = true)
        val markW = brandMarkWidth(logo, sealSize, w * 0.32f)
        val markGap = if (logo.visible) gap else 0f
        val deviceMaxW = w - side * 2 - markGap - markW - dividerW - paramsW
        val device = fitText(exif.deviceLabel ?: "LenzFrame", devicePaint, deviceMaxW)
        canvas.drawTextCenteredY(device, side, centerY, devicePaint)

        var x = side + devicePaint.measureText(device) + markGap
        canvas.drawBrandMark(context, logo, x + markW / 2f, centerY, sealSize, w * 0.32f)
        x += markW

        if (params.isNotEmpty()) {
            x += gap
            val divider = Paint().apply { color = 0xFFCCCCCC.toInt() }
            val dividerH = bandH * 0.42f
            canvas.drawRect(
                x, centerY - dividerH / 2f, x + w * 0.0028f, centerY + dividerH / 2f, divider,
            )
            x += w * 0.0028f + gap
            canvas.drawTextCenteredY(params, x, centerY, paramsPaint)
        }
        return bitmap
    }
}

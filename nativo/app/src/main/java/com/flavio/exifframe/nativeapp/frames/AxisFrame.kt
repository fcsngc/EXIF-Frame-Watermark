package com.flavio.exifframe.nativeapp.frames

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.ColorFilter
import com.flavio.exifframe.nativeapp.data.exif.ExifData
import com.flavio.exifframe.nativeapp.data.frame.FrameOptions
import com.flavio.exifframe.nativeapp.data.frame.FrameOptionsStore
import com.flavio.exifframe.nativeapp.data.frame.SideBand
import com.flavio.exifframe.nativeapp.data.logo.LogoChoice
import com.flavio.exifframe.nativeapp.ui.theme.FrameFont
import com.flavio.exifframe.nativeapp.ui.theme.OxaniumFamily

/**
 * Moldura Axis (Clássico): foto com faixa branca à direita. Na faixa, de
 * cima pra baixo: parâmetros na vertical, selo e aparelho na vertical —
 * como no app atual.
 */
object AxisFrame : FrameRenderer {
    override val id: String = "lseries05"
    override val displayName: String = "Axis"
    override val category: String = "Clássico"
    override fun photoRectInCard(photoAspect: Float, options: FrameOptions): PhotoRect =
        photoRectFromCardWidthUnits(
            photoAspect,
            left = if (options.sideBand == SideBand.LEFT) 0.09f else 0f,
            top = 0f,
            photoWidth = 0.91f,
        )

    // Foto ocupa 91% da largura; altura = foto na proporção dela.
    override fun cardHeightPerWidth(photoAspect: Float): Float = 0.91f / photoAspect

    @Composable
    override fun Preview(bitmap: Bitmap, exif: ExifData, modifier: Modifier, colorFilter: ColorFilter?, logo: LogoChoice) {
        BoxWithConstraints(modifier = modifier) {
            val w = maxWidth
            val stripWidth = w * 0.09f
            val cardHeight = w * cardHeightPerWidth(
                bitmap.width.toFloat() / bitmap.height.toFloat(),
            )
            val stripLeft =
                LocalFrameOptions.current.sideBand == SideBand.LEFT
            @Composable
            fun Strip() {
                Column(
                    modifier = Modifier
                        .width(stripWidth)
                        .fillMaxHeight()
                        .padding(vertical = w * 0.04f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    VerticalText(
                        text = exif.paramsLine,
                        // Sem logo no meio, os textos ganham o vão.
                        length = cardHeight *
                            if (logo.visible) 0.42f else 0.54f,
                        fontSize = w.value * 0.028f,
                        color = frameInk(Color(0xFF333333)),
                        bold = false,
                    )
                    // Logo oculta: nenhum vão reservado — parâmetros
                    // e aparelho ocupam as pontas da faixa (o
                    // SpaceBetween reflui com dois itens).
                    if (!logo.visible) {
                        // sem item do meio
                    } else if (logo.logo.isLenzFrame) {
                        Seal(stripWidth * 0.62f)
                    } else {
                        // Logo girada na faixa, legível e em cores.
                        Box(
                            modifier = Modifier.height(cardHeight * 0.3f),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(modifier = Modifier.rotate(-90f)) {
                                BrandMark(logo, stripWidth * 0.62f, cardHeight * 0.3f)
                            }
                        }
                    }
                    VerticalText(
                        text = exif.deviceLabel ?: "LenzFrame",
                        length = cardHeight *
                            if (logo.visible) 0.34f else 0.40f,
                        fontSize = w.value * 0.03f,
                        color = frameInk(Color(0xFF111111)),
                        bold = true,
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(cardHeight)
                    .clip(RoundedCornerShape(w * 0.03f))
                    .frameCardBg(Color.White, bitmap),
            ) {
                if (stripLeft) Strip()
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    FramePhoto(bitmap, displayName, colorFilter)
                }
                if (!stripLeft) Strip()
            }
        }
    }

    override fun renderExport(context: Context, photo: Bitmap, exif: ExifData, colorMatrixValues: FloatArray, logo: LogoChoice): Bitmap {
        // Foto ocupa 91% da largura e a altura inteira; faixa branca à direita.
        val w = photo.width / 0.91f
        val aspect = photo.width.toFloat() / photo.height.toFloat()
        val h = w * cardHeightPerWidth(aspect)
        val (bitmap, canvas) = newCardBitmap(w.toInt(), h.toInt(), w * 0.03f, photo)

        val stripLeft = FrameOptionsStore.current.sideBand == SideBand.LEFT
        canvas.drawPhoto(
            photo, if (stripLeft) w * 0.09f else 0f, 0f, w * 0.91f, h,
            colorMatrixValues,
        )

        val stripCenterX = if (stripLeft) w * 0.045f else w * 0.91f + w * 0.045f
        val padV = w * 0.04f
        val paramsLen = h * if (logo.visible) 0.42f else 0.54f
        val deviceLen = h * if (logo.visible) 0.34f else 0.40f
        val sealSize = w * 0.09f * 0.62f
        // SpaceBetween da prévia: parâmetros no topo, aparelho embaixo, selo no meio do vão.
        val gap = (h - padV * 2 - paramsLen - deviceLen - sealSize) / 2f

        if (exif.paramsLine.isNotEmpty()) {
            val paint = textPaint(w * 0.028f, 0xFF333333.toInt(), font = FrameFont.OXANIUM)
            val text = fitText(exif.paramsLine, paint, paramsLen)
            canvas.drawVerticalText(text, stripCenterX, padV + paramsLen / 2f, paint)
        }
        if (!logo.visible) {
            // Sem logo: nada desenhado nem reservado no meio da
            // faixa (parâmetros/aparelho nas pontas, como a prévia).
        } else if (logo.logo.isLenzFrame) {
            canvas.drawSeal(stripCenterX, padV + paramsLen + gap + sealSize / 2f, sealSize)
        } else {
            canvas.save()
            canvas.translate(stripCenterX, padV + paramsLen + gap + sealSize / 2f)
            canvas.rotate(-90f)
            canvas.drawBrandMark(context, logo, 0f, 0f, sealSize, h * 0.3f)
            canvas.restore()
        }
        val devicePaint = textPaint(w * 0.03f, 0xFF111111.toInt(), font = FrameFont.OXANIUM, bold = true)
        val device = fitText(exif.deviceLabel ?: "LenzFrame", devicePaint, deviceLen)
        canvas.drawVerticalText(device, stripCenterX, h - padV - deviceLen / 2f, devicePaint)
        return bitmap
    }
}

/** Texto girado -90° (lê de baixo pra cima), centrado em (cx, cy) — igual à prévia. */
private fun android.graphics.Canvas.drawVerticalText(
    text: String,
    cx: Float,
    cy: Float,
    paint: android.graphics.Paint,
) {
    save()
    translate(cx, cy)
    rotate(-90f)
    drawTextCentered(text, 0f, 0f, paint)
    restore()
}

/** Texto girado -90° (lê de baixo pra cima), centrado numa caixa alta e estreita. */
@Composable
private fun VerticalText(
    text: String,
    length: Dp,
    fontSize: Float,
    color: Color,
    bold: Boolean,
) {
    Box(
        modifier = Modifier.height(length),
        contentAlignment = Alignment.Center,
    ) {
        if (text.isNotEmpty()) {
            AutoFitText(
                text = text,
                fontFamily = lSeriesFontFamily(),
                color = color,
                fontSize = fontSize.sp,
                fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.width(length).rotate(-90f),
            )
        }
    }
}

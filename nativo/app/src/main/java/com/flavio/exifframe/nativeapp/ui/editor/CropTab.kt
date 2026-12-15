package com.flavio.exifframe.nativeapp.ui.editor

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flavio.exifframe.nativeapp.data.crop.CropAspect
import com.flavio.exifframe.nativeapp.data.crop.CropState
import com.flavio.exifframe.nativeapp.data.settings.AppLanguage
import com.flavio.exifframe.nativeapp.data.settings.UiStrings
import com.flavio.exifframe.nativeapp.data.settings.roundCStrings
import com.flavio.exifframe.nativeapp.data.settings.cropAspectLabel
import com.flavio.exifframe.nativeapp.ui.theme.LenzOrange
import com.flavio.exifframe.nativeapp.ui.theme.LenzSlider
import com.flavio.exifframe.nativeapp.ui.theme.LenzSliderFlavor
import com.flavio.exifframe.nativeapp.ui.theme.PlexMonoFamily
import com.flavio.exifframe.nativeapp.ui.theme.LenzSurfaceVariant
import com.flavio.exifframe.nativeapp.ui.theme.LenzTextSecondary
import com.flavio.exifframe.nativeapp.ui.theme.pressSpring
import kotlin.math.roundToInt

/**
 * Prévia do recorte (aba Recortar): a foto girada inteira, com a janela de
 * recorte por cima — fora escurece, grade dos terços dentro, borda e
 * cantos amarelos (`.pe-handles` #FFC400 do atual: L de 18px nos cantos,
 * tracinhos no meio das bordas). Pinça aproxima (1–4×), arrastar move a
 * foto sob a janela; no Livre, os cantos arrastam e mudam a forma.
 * Gestos nativos, janela sempre dentro da foto.
 */
@Composable
internal fun CropPreview(
    rotatedBitmap: Bitmap,
    photoAspect: Float,
    crop: CropState,
    colorFilter: ColorFilter?,
    onCropChange: (CropState) -> Unit,
) {
    val density = LocalDensity.current
    var boxSizePx by remember { mutableStateOf(Size.Zero) }
    // Gestos leem sempre o recorte mais recente, sem reiniciar o detector.
    val currentCrop by rememberUpdatedState(crop)
    val currentOnCropChange by rememberUpdatedState(onCropChange)

    BoxWithConstraints(contentAlignment = Alignment.Center) {
        val rotatedAspect = crop.rotatedAspect(photoAspect)
        val widthByHeight = maxHeight * rotatedAspect
        val displayWidth = minOf(maxWidth, widthByHeight)
        val displayHeight = displayWidth / rotatedAspect

        Box(
            modifier = Modifier
                .size(displayWidth, displayHeight)
                .onSizeChanged { boxSizePx = Size(it.width.toFloat(), it.height.toFloat()) }
                .pointerInput(photoAspect, crop.aspect) {
                    detectTransformGestures { centroid, pan, zoom, _ ->
                        if (size.width == 0 || size.height == 0) return@detectTransformGestures
                        currentOnCropChange(
                            currentCrop.transformed(
                                photoAspect = photoAspect,
                                centroidX = centroid.x / size.width,
                                centroidY = centroid.y / size.height,
                                panX = pan.x / size.width,
                                panY = pan.y / size.height,
                                zoomFactor = zoom,
                            ),
                        )
                    }
                },
        ) {
            Image(
                bitmap = rotatedBitmap.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                colorFilter = colorFilter,
                modifier = Modifier.fillMaxSize(),
            )

            // Escurece fora da janela + grade dos terços + borda.
            Canvas(modifier = Modifier.fillMaxSize()) {
                val rectLeft = crop.left * size.width
                val rectTop = crop.top * size.height
                val rectWidth = crop.width * size.width
                val rectHeight = crop.height * size.height

                val dim = Path().apply {
                    fillType = PathFillType.EvenOdd
                    addRect(androidx.compose.ui.geometry.Rect(Offset.Zero, size))
                    addRect(
                        androidx.compose.ui.geometry.Rect(
                            Offset(rectLeft, rectTop),
                            Size(rectWidth, rectHeight),
                        ),
                    )
                }
                drawPath(dim, Color.Black.copy(alpha = 0.55f))

                val gridColor = Color.White.copy(alpha = 0.45f)
                for (i in 1..2) {
                    val x = rectLeft + rectWidth * i / 3f
                    drawLine(gridColor, Offset(x, rectTop), Offset(x, rectTop + rectHeight), 1f)
                    val y = rectTop + rectHeight * i / 3f
                    drawLine(gridColor, Offset(rectLeft, y), Offset(rectLeft + rectWidth, y), 1f)
                }
                // .pe-handles: borda 2px #FFC400 + cantos em L
                // (18px, traço 3px) + meios de borda (tracinho 18×10).
                val yellow = Color(0xFFFFC400)
                val borderPx = 2.dp.toPx()
                val handleLen = 18.dp.toPx()
                val handleStroke = 3.dp.toPx()
                drawRect(
                    color = yellow,
                    topLeft = Offset(rectLeft, rectTop),
                    size = Size(rectWidth, rectHeight),
                    style = Stroke(width = borderPx),
                )
                val right = rectLeft + rectWidth
                val bottom = rectTop + rectHeight
                // Cantos em L.
                listOf(
                    Triple(rectLeft, rectTop, 1f to 1f),
                    Triple(right, rectTop, -1f to 1f),
                    Triple(rectLeft, bottom, 1f to -1f),
                    Triple(right, bottom, -1f to -1f),
                ).forEach { (cx, cy, dir) ->
                    drawLine(
                        yellow,
                        Offset(cx, cy),
                        Offset(cx + dir.first * handleLen, cy),
                        handleStroke,
                    )
                    drawLine(
                        yellow,
                        Offset(cx, cy),
                        Offset(cx, cy + dir.second * handleLen),
                        handleStroke,
                    )
                }
                // Meios das bordas.
                val midX = rectLeft + rectWidth / 2f
                val midY = rectTop + rectHeight / 2f
                drawLine(yellow, Offset(midX - handleLen / 2f, rectTop),
                    Offset(midX + handleLen / 2f, rectTop), handleStroke)
                drawLine(yellow, Offset(midX - handleLen / 2f, bottom),
                    Offset(midX + handleLen / 2f, bottom), handleStroke)
                drawLine(yellow, Offset(rectLeft, midY - handleLen / 2f),
                    Offset(rectLeft, midY + handleLen / 2f), handleStroke)
                drawLine(yellow, Offset(right, midY - handleLen / 2f),
                    Offset(right, midY + handleLen / 2f), handleStroke)
            }

            // Cantos arrastáveis, só no Livre (forma livre de verdade).
            if (crop.aspect == CropAspect.LIVRE && boxSizePx != Size.Zero) {
                val handleDp = 28.dp
                val corners = listOf(
                    false to false, true to false, false to true, true to true,
                )
                corners.forEach { (right, bottom) ->
                    val cx = (crop.left + if (right) crop.width else 0f) * boxSizePx.width
                    val cy = (crop.top + if (bottom) crop.height else 0f) * boxSizePx.height
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    (cx - with(density) { handleDp.toPx() } / 2f).roundToInt(),
                                    (cy - with(density) { handleDp.toPx() } / 2f).roundToInt(),
                                )
                            }
                            .size(handleDp)
                            .pointerInput(photoAspect, right, bottom) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    if (boxSizePx.width == 0f) return@detectDragGestures
                                    currentOnCropChange(
                                        currentCrop.cornerDragged(
                                            photoAspect = photoAspect,
                                            right = right,
                                            bottom = bottom,
                                            dx = dragAmount.x / boxSizePx.width,
                                            dy = dragAmount.y / boxSizePx.height,
                                        ),
                                    )
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        // Visual é o L amarelo desenhado no Canvas;
                        // aqui fica só a área de toque de 28dp.
                    }
                }
            }
        }
    }
}

/**
 * Folha da aba Recortar, na ordem do app atual: Endireitar (slider de
 * ângulo -45..45°), proporções como cartões, Girar ±90 / Espelhar H/V,
 * Centralizar e a dica. A janela em si se mexe na prévia (pinça/arrasto).
 */
@Composable
internal fun CropTabContent(
    strings: UiStrings,
    language: AppLanguage,
    crop: CropState,
    photoAspect: Float,
    onCropChange: (CropState) -> Unit,
    onCentered: () -> Unit = {},
) {
    val rc = roundCStrings(language)
    Text(
        strings.editorTabs[8],
        fontSize = 14.5.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.145).sp,
        color = Color.White,
        modifier = Modifier.padding(horizontal = 16.dp),
    )
    Spacer(Modifier.height(8.dp))

    // Endireitar (.lf-crop-label + .pe-rotrow): valor + slider.
    Text(
        rc.straighten,
        fontSize = 12.5.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFFE6EAED),
        modifier = Modifier.padding(horizontal = 16.dp),
    )
    Spacer(Modifier.height(2.dp))
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "${crop.fineRotation}°",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.width(44.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        Spacer(Modifier.width(12.dp))
        // Sem steps: o arredondamento no onValueChange já trava
        // nos graus inteiros, sem os tracinhos do Material.
        LenzSlider(
            value = crop.fineRotation.toFloat(),
            onValueChange = {
                onCropChange(crop.copy(fineRotation = it.roundToInt().coerceIn(-45, 45)))
            },
            modifier = Modifier.weight(1f),
            valueRange = -45f..45f,
            flavor = LenzSliderFlavor.Crop,
            label = rc.straighten,
            stateDescription = "${crop.fineRotation}°",
        )
    }

    Spacer(Modifier.height(8.dp))
    LazyRow(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(CropAspect.entries) { aspect ->
            val selected = aspect == crop.aspect
            Column(
                modifier = Modifier
                    .pressSpring(0.94f)
                    .height(62.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(LenzSurfaceVariant)
                    .border(
                        2.dp,
                        if (selected) LenzOrange else Color.Transparent,
                        RoundedCornerShape(14.dp),
                    )
                    .clickable { onCropChange(crop.withAspect(aspect, photoAspect)) }
                    .padding(horizontal = 13.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                CropAspectIcon(
                    aspect,
                    if (selected) Color.White else Color(0xFFD8DEE3),
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    cropAspectLabel(aspect, strings),
                    color = if (selected) Color.White else Color(0xFFD8DEE3),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp,
                )
            }
        }
    }

    Spacer(Modifier.height(12.dp))

    // .pe-orient: Girar -90 / +90 / Espelhar H / V.
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        CropActionButton(rc.rotateMinus90, Modifier.weight(1f)) {
            onCropChange(crop.rotatedCcw(photoAspect))
        }
        CropActionButton(rc.rotatePlus90, Modifier.weight(1f)) {
            onCropChange(crop.rotated(photoAspect))
        }
        CropActionButton(rc.flipH, Modifier.weight(1f)) {
            onCropChange(crop.copy(flipH = !crop.flipH))
        }
        CropActionButton(rc.flipV, Modifier.weight(1f)) {
            onCropChange(crop.copy(flipV = !crop.flipV))
        }
    }
    Spacer(Modifier.height(8.dp))
    // Centralizar: botão único largura total, min-height 56
    // (.pe-crop fora do .pe-orient). Redefinir/zoom são do nativo
    // e ficam na linha seguinte pra não perder função.
    CropActionButton(
        rc.centerCrop,
        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        height = 56.dp,
    ) {
        onCropChange(crop.centered(photoAspect))
        onCentered()
    }
    Spacer(Modifier.height(8.dp))
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CropActionButton(
            "↺ ${strings.reset}",
            Modifier.weight(1f),
            enabled = !crop.isIdentity,
        ) { onCropChange(crop.reset()) }
        Text(
            strings.zoomLabel(
                "%.1f".format(crop.zoom(photoAspect)).replace('.', ','),
            ),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = LenzOrange,
        )
    }

    Spacer(Modifier.height(10.dp))

    Text(
        rc.cropOrientHint +
            if (crop.aspect == CropAspect.LIVRE) strings.cropHintFree
            else "",
        fontSize = 12.sp,
        lineHeight = 18.sp,
        color = Color(0xFF9AA6AF),
        modifier = Modifier.padding(horizontal = 16.dp),
    )
}

@Composable
private fun CropActionButton(
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    active: Boolean = false,
    height: androidx.compose.ui.unit.Dp = 48.dp,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .pressSpring(0.94f, enabled = enabled)
            .height(height)
            .clip(RoundedCornerShape(14.dp))
            .background(LenzSurfaceVariant)
            .border(
                2.dp,
                if (active) LenzOrange else Color.Transparent,
                RoundedCornerShape(14.dp),
            )
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 13.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (enabled) Color(0xFFD8DEE3) else LenzTextSecondary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }
}

/**
 * Ícone de proporção do atual (PE_CROPS): retângulo stroke 1.8
 * num viewBox 24, desenhado em 20dp; Livre tracejado.
 */
@Composable
private fun CropAspectIcon(aspect: CropAspect, color: Color) {
    // x, y, w, h no viewBox 24 (valores do PE_CROPS).
    val (x, y, w, h) = when (aspect) {
        CropAspect.LIVRE -> listOf(4f, 4f, 16f, 16f)
        CropAspect.ORIGINAL -> listOf(3f, 6f, 18f, 12f)
        CropAspect.SQUARE -> listOf(5f, 5f, 14f, 14f)
        CropAspect.PORTRAIT_3_4, CropAspect.PORTRAIT_4_5 ->
            listOf(6f, 3.5f, 12f, 17f)
        CropAspect.LANDSCAPE_4_3 -> listOf(3.5f, 6f, 17f, 12f)
        CropAspect.PORTRAIT_9_16 -> listOf(7f, 3f, 10f, 18f)
        CropAspect.LANDSCAPE_3_2 -> listOf(3f, 6.5f, 18f, 11f)
        CropAspect.LANDSCAPE_16_9 -> listOf(2.5f, 7f, 19f, 10f)
    }
    Canvas(Modifier.size(20.dp)) {
        val scale = size.width / 24f
        drawRoundRect(
            color = color,
            topLeft = Offset(x * scale, y * scale),
            size = Size(w * scale, h * scale),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.5f * scale),
            style = Stroke(
                width = 1.8f * scale,
                pathEffect = if (aspect == CropAspect.LIVRE) {
                    androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                        floatArrayOf(3.5f * scale, 3f * scale),
                    )
                } else {
                    null
                },
            ),
        )
    }
}

package com.flavio.exifframe.nativeapp.frames

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.RectF
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flavio.exifframe.nativeapp.data.logo.LogoChoice
import com.flavio.exifframe.nativeapp.data.logo.SvgLogoRenderer
import com.flavio.exifframe.nativeapp.data.logo.logoFittedSize
import com.flavio.exifframe.nativeapp.ui.theme.ManropeFamily

/** Selo LenzFrame: círculo preto com o ƒ branco. Tamanho relativo ao cartão. */
@Composable
internal fun Seal(size: Dp) {
    Box(
        modifier = Modifier.size(size).clip(CircleShape).background(Color.Black),
        contentAlignment = Alignment.Center,
    ) {
        // Glifo decorativo: família/estilo fixos (Manrope, como o
        // drawSeal da exportação), fora da fonte EXIF escolhida —
        // sem isto ele herdava o LocalTextStyle da prévia principal.
        Text(
            text = "ƒ",
            color = Color.White,
            fontSize = (size.value * 0.62f).sp,
            fontWeight = FontWeight.Bold,
            fontFamily = ManropeFamily,
            fontStyle = FontStyle.Normal,
            style = TextStyle(textDecoration = TextDecoration.None),
        )
    }
}

/** Foto ocupando a largura disponível, na proporção original. */
@Composable
internal fun FramePhoto(bitmap: Bitmap, frameName: String, colorFilter: ColorFilter?) {
    Image(
        bitmap = bitmap.asImageBitmap(),
        contentDescription = "Foto com moldura $frameName",
        contentScale = ContentScale.Crop,
        colorFilter = colorFilter,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(bitmap.width.toFloat() / bitmap.height.toFloat()),
    )
}


/**
 * Marca da moldura: com a logo LenzFrame, o selo preto com ƒ; com uma
 * marca selecionada, a logo dela nas cores originais, legível, no lugar
 * do selo (nunca espremida sem cor dentro do círculo). [referenceHeight]
 * é a altura do selo; [maxWidth] limita wordmarks largas.
 */
@Composable
internal fun BrandMark(choice: LogoChoice, referenceHeight: Dp, maxWidth: Dp) {
    if (!choice.visible) return
    if (choice.logo.isLenzFrame) {
        Seal(referenceHeight)
        return
    }
    val context = LocalContext.current
    val (width, height) = logoFittedSize(choice, referenceHeight.value, maxWidth.value)
    ComposeCanvas(modifier = Modifier.size(width.dp, height.dp)) {
        drawContext.canvas.nativeCanvas.let { canvas ->
            SvgLogoRenderer.draw(
                context, canvas, choice.logo,
                RectF(0f, 0f, size.width, size.height), choice.alpha,
            )
        }
    }
}

/** Altura que a marca ocupa na moldura (pra dimensionar a faixa/slot). */
internal fun brandMarkHeight(choice: LogoChoice, referenceHeight: Float, maxWidth: Float): Float =
    if (!choice.visible) 0f
    else if (choice.logo.isLenzFrame) referenceHeight
    else logoFittedSize(choice, referenceHeight, maxWidth).second

/** Largura que a marca ocupa na moldura. */
internal fun brandMarkWidth(choice: LogoChoice, referenceHeight: Float, maxWidth: Float): Float =
    if (!choice.visible) 0f
    else if (choice.logo.isLenzFrame) referenceHeight
    else logoFittedSize(choice, referenceHeight, maxWidth).first

/**
 * Versão exportação do [BrandMark]: desenha centrado em (cx, cy) com o
 * mesmo tamanho relativo da prévia. Devolve a largura desenhada.
 */
internal fun Canvas.drawBrandMark(
    context: Context,
    choice: LogoChoice,
    cx: Float,
    cy: Float,
    referenceHeight: Float,
    maxWidth: Float,
): Float {
    if (!choice.visible) return 0f
    if (choice.logo.isLenzFrame) {
        drawSeal(cx, cy, referenceHeight)
        return referenceHeight
    }
    val (width, height) = logoFittedSize(choice, referenceHeight, maxWidth)
    SvgLogoRenderer.draw(
        context, this, choice.logo,
        RectF(cx - width / 2f, cy - height / 2f, cx + width / 2f, cy + height / 2f),
        choice.alpha,
    )
    return width
}

/**
 * Texto de moldura com auto-fit: mede o texto no tamanho nominal e,
 * se passar da largura disponível, encolhe a fonte (e o
 * letter-spacing/altura de linha) proporcionalmente até caber —
 * NUNCA corta com reticências nem clipa (feedback de aparelho:
 * aparelho/parâmetros truncados na Completa/Axis e afins). É o par
 * de prévia do `fitText` da exportação: mesmo texto inteiro dos
 * dois lados. Aceita os parâmetros que os Text das molduras já
 * usam (maxLines/overflow são ignorados: é sempre uma linha
 * inteira).
 *
 * Fonte EXIF (aba Moldura) resolvida AQUI, explicitamente, a partir
 * de [LocalFrameOptions] — nunca por herança de LocalTextStyle: o
 * Text do Material3 só lê o LocalTextStyle no valor padrão do
 * parâmetro `style`, e passar `style = TextStyle.Default` (como
 * era) anulava a herança, deixando família/itálico/sublinhado
 * fixos na prévia. Com a resolução explícita, a escolha vale ao
 * vivo em qualquer prévia (principal, tela cheia, esteira), igual
 * à exportação. [fontFamily] recebido: null = padrão da moldura
 * (Manrope, o mesmo do `textPaint`); não-nulo já vem de
 * `exifFontFamily(padrão)`/`lSeriesFontFamily()` — reaplicar a
 * escolha sobre ele é idempotente (Padrão devolve o padrão da
 * moldura: Manrope/Oxanium/serifada/mono como desenhado) e ainda
 * soma itálico/sublinhado. [fontStyle] de desenho (ex.: serifada
 * itálica do Minimal Branco) fica quando o itálico da aba está
 * desligado. Texto decorativo/sobre a foto (título da Capa
 * Letras, assinatura da Fina, palavra-marca) passa
 * [exifText] = false e nunca muda com a escolha, como na
 * exportação (`textPaint(exifText = false)`).
 */
@androidx.compose.runtime.Composable
internal fun AutoFitText(
    text: String,
    color: Color = Color.Unspecified,
    fontSize: androidx.compose.ui.unit.TextUnit =
        androidx.compose.ui.unit.TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    fontStyle: FontStyle? = null,
    letterSpacing: androidx.compose.ui.unit.TextUnit =
        androidx.compose.ui.unit.TextUnit.Unspecified,
    lineHeight: androidx.compose.ui.unit.TextUnit =
        androidx.compose.ui.unit.TextUnit.Unspecified,
    textAlign: androidx.compose.ui.text.style.TextAlign? = null,
    maxLines: Int = 1,
    overflow: androidx.compose.ui.text.style.TextOverflow =
        androidx.compose.ui.text.style.TextOverflow.Clip,
    style: TextStyle? = null,
    modifier: Modifier = Modifier,
    exifText: Boolean = true,
) {
    val options = LocalFrameOptions.current
    val resolvedFamily: FontFamily = if (exifText) {
        // exifFontFamily só devolve null se o padrão for null;
        // aqui o padrão nunca é null (Manrope no mínimo).
        exifFontFamily(fontFamily ?: ManropeFamily) ?: ManropeFamily
    } else {
        fontFamily ?: ManropeFamily
    }
    val resolvedStyle: FontStyle? = when {
        exifText && options.exifItalic -> FontStyle.Italic
        else -> fontStyle
    }
    val resolvedDecoration: TextDecoration? =
        if (exifText && options.exifUnderline) TextDecoration.Underline else null
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
    androidx.compose.foundation.layout.BoxWithConstraints(modifier = modifier) {
        val maxWidthPx = constraints.maxWidth
        // Medição memoizada: remedía cada texto a cada recomposição
        // do card/prévia (auditoria perf v0.33). As chaves incluem a
        // família/estilo/decoração resolvidos: trocar a fonte na
        // aba Moldura remede e o auto-fit acompanha ao vivo.
        val scale = androidx.compose.runtime.remember(
            text, fontSize, fontWeight, resolvedFamily, resolvedStyle,
            resolvedDecoration, letterSpacing, maxWidthPx, measurer,
        ) {
        if (maxWidthPx in 1 until Int.MAX_VALUE &&
            fontSize != androidx.compose.ui.unit.TextUnit.Unspecified &&
            text.isNotEmpty()
        ) {
            val measured = measurer.measure(
                text = text,
                style = TextStyle(
                    fontSize = fontSize,
                    fontWeight = fontWeight,
                    fontFamily = resolvedFamily,
                    fontStyle = resolvedStyle,
                    letterSpacing = letterSpacing,
                    textDecoration = resolvedDecoration,
                ),
                maxLines = 1,
                softWrap = false,
            ).size.width
            if (measured > maxWidthPx) {
                maxWidthPx.toFloat() / measured.toFloat()
            } else {
                1f
            }
        } else {
            1f
        }
        }
        fun scaled(unit: androidx.compose.ui.unit.TextUnit) =
            if (unit == androidx.compose.ui.unit.TextUnit.Unspecified ||
                scale >= 1f
            ) {
                unit
            } else {
                (unit.value * scale).sp
            }
        Text(
            text = text,
            color = color,
            fontSize = scaled(fontSize),
            fontWeight = fontWeight,
            fontFamily = resolvedFamily,
            fontStyle = resolvedStyle,
            letterSpacing = scaled(letterSpacing),
            lineHeight = scaled(lineHeight),
            textAlign = textAlign,
            maxLines = 1,
            softWrap = false,
            // Sublinhado vai no style (Text não tem parâmetro pra
            // ele), preservando sombra etc. de quem passou style.
            style = if (resolvedDecoration != null) {
                (style ?: TextStyle.Default).copy(textDecoration = resolvedDecoration)
            } else {
                style ?: TextStyle.Default
            },
        )
    }
}

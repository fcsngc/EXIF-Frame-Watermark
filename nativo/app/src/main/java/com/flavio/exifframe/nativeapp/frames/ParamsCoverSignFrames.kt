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
import android.text.TextPaint
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.flavio.exifframe.nativeapp.data.exif.ExifData
import com.flavio.exifframe.nativeapp.data.frame.FrameOptions
import com.flavio.exifframe.nativeapp.data.frame.FrameOptionsStore
import com.flavio.exifframe.nativeapp.data.frame.SideBand
import com.flavio.exifframe.nativeapp.data.logo.LogoChoice
import kotlin.math.max
import kotlin.math.min

/**
 * Molduras restantes do app atual: Parâmetros (Live Moment, Painel
 * Simples, Painel Detalhado, Só Parâmetros · Rodapé, Só Parâmetros ·
 * Canto, Parâmetros · Sobre a Foto, Ficha Técnica), Cover (Pure Wind,
 * Echo, Elysian) e Assinaturas (Assinatura Manuscrita). Com estas, as
 * 31 molduras estão no nativo.
 *
 * Geometrias fiéis ao código do app atual (frações da largura da foto).
 * Prévia e exportação usam o MESMO desenho ([OverlayFrame.drawOverlay]):
 * a prévia desenha a foto em Compose (com o filtro de cor) e o overlay
 * por cima em Canvas; a exportação desenha foto + overlay em resolução
 * original. O que se vê é o que sai.
 *
 * Textos de Cover usam os padrões do app atual (título/frase); autor é a
 * assinatura editável. Assinatura Manuscrita usa fonte cursiva do sistema
 * (a Permanent Marker do app atual não está empacotada ainda).
 */

class Geom(
    val dw: Float, val dh: Float,
    val photoX: Float, val photoY: Float,
    val cardW: Float, val cardH: Float,
)

abstract class OverlayFrame : FrameRenderer {
    /** Largura do cartão em relação à largura da foto (1 = foto cheia). */
    open val cardWPerPhotoW: Float = 1f
    open val bgColor: Int = 0xFF000000.toInt()
    open val cornerPerPhotoW: Float = 0.02f
    /** Assinatura Manuscrita ignora a cor da borda, como no atual. */
    open val applyFrameBg: Boolean = true

    abstract fun cardHPerPhotoW(photoAspect: Float): Float
    abstract fun photoXPerDw(): Float
    abstract fun photoYPerDw(): Float
    abstract fun drawOverlay(c: Canvas, g: Geom, exif: ExifData, logo: LogoChoice, context: Context)

    override fun cardHeightPerWidth(photoAspect: Float): Float =
        cardHPerPhotoW(photoAspect) / cardWPerPhotoW

    /**
     * Retângulo exato da foto: o Preview tem tamanho fixo
     * (largura × [cardHeightPerWidth]) e a foto entra em
     * ([photoXPerDw], [photoYPerDw]) × largura da foto — as mesmas
     * frações daqui, normalizadas pelo cartão. Vale pras 11
     * molduras desta base (foto cheia devolve [PhotoRect.Full];
     * Ficha Técnica/Elysian/HandSign/Painéis saem deslocadas).
     * Painéis sobrescrevem de novo porque [photoXPerDw] lê o lado
     * da faixa do store, e aqui vale o [options] recebido.
     */
    override fun photoRectInCard(
        photoAspect: Float,
        options: FrameOptions,
    ): PhotoRect {
        if (photoAspect <= 0f) return PhotoRect.Full
        val cardH = cardHPerPhotoW(photoAspect)
        if (cardH <= 0f) return PhotoRect.Full
        val left = photoXPerDw() / cardWPerPhotoW
        return PhotoRect(
            left = left,
            top = photoYPerDw() / cardH,
            right = left + 1f / cardWPerPhotoW,
            bottom = (photoYPerDw() + 1f / photoAspect) / cardH,
        )
    }

    @Composable
    override fun Preview(
        bitmap: Bitmap, exif: ExifData, modifier: Modifier,
        colorFilter: ColorFilter?, logo: LogoChoice,
    ) {
        val context = LocalContext.current
        // Opções da aba Moldura: a leitura aqui recompõe a prévia (e o
        // overlay lê o mesmo estado do store) quando algo muda.
        LocalFrameOptions.current
        BoxWithConstraints(modifier = modifier) {
            val w = maxWidth
            val aspect = bitmap.width.toFloat() / bitmap.height.toFloat()
            val photoW = w / cardWPerPhotoW
            val photoH = photoW / aspect
            Box(
                Modifier
                    .size(w, w * cardHeightPerWidth(aspect))
                    .clip(RoundedCornerShape(w * cornerPerPhotoW * cardWPerPhotoW))
                    .then(
                        if (applyFrameBg) {
                            Modifier.frameCardBg(Color(bgColor), bitmap)
                        } else {
                            Modifier.background(Color(bgColor))
                        },
                    ),
            ) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Foto com moldura $displayName",
                    contentScale = ContentScale.Crop,
                    colorFilter = colorFilter,
                    modifier = Modifier
                        .offset(x = photoW * photoXPerDw(), y = photoW * photoYPerDw())
                        .size(photoW, photoH),
                )
                ComposeCanvas(Modifier.fillMaxSize()) {
                    val dw = size.width / cardWPerPhotoW
                    val g = Geom(
                        dw = dw, dh = dw / aspect,
                        photoX = dw * photoXPerDw(), photoY = dw * photoYPerDw(),
                        cardW = size.width, cardH = size.height,
                    )
                    drawOverlay(drawContext.canvas.nativeCanvas, g, exif, logo, context)
                }
            }
        }
    }

    override fun renderExport(
        context: Context, photo: Bitmap, exif: ExifData,
        colorMatrixValues: FloatArray, logo: LogoChoice,
    ): Bitmap {
        val dw = photo.width.toFloat()
        val aspect = photo.width.toFloat() / photo.height.toFloat()
        val cardW = dw * cardWPerPhotoW
        val cardH = dw * cardHPerPhotoW(aspect)
        val bitmap = Bitmap.createBitmap(cardW.toInt(), cardH.toInt(), Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (applyFrameBg) effectiveCardBgInt(bgColor) else bgColor
        }
        canvas.drawRoundRect(
            RectF(0f, 0f, cardW, cardH),
            dw * cornerPerPhotoW, dw * cornerPerPhotoW, bgPaint,
        )
        if (applyFrameBg) {
            canvas.drawBlurCardBg(photo, cardW, cardH, dw * cornerPerPhotoW)
        }
        val g = Geom(
            dw = dw, dh = photo.height.toFloat(),
            photoX = dw * photoXPerDw(), photoY = dw * photoYPerDw(),
            cardW = cardW, cardH = cardH,
        )
        canvas.drawPhoto(photo, g.photoX, g.photoY, dw, g.dh, colorMatrixValues)
        drawOverlay(canvas, g, exif, logo, context)
        return bitmap
    }
}

/* ---------- helpers de texto ---------- */

internal fun oPaint(
    sizePx: Float, color: Int, bold: Boolean = false, medium: Boolean = false,
    serif: Boolean = false, mono: Boolean = false, italic: Boolean = false,
    letterSpacing: Float = 0f, exifText: Boolean = true,
    remapInk: Boolean = exifText,
): TextPaint = textPaint(
    sizePx, color, bold = bold, medium = medium, exifText = exifText,
    remapInk = remapInk,
).apply {
    // Fonte escolhida na aba Moldura manda no texto EXIF; sem escolha
    // (Padrão), vale o desenho da moldura (serifada/mono/itálico
    // dela). Texto decorativo/sobre a foto (capa/manuscrita/painel
    // da Elysian, exifText=false) nunca muda com a escolha.
    val weight = when {
        bold -> 700
        medium -> 500
        else -> 400
    }
    if (exifText) {
        applyExifFontStyle(
            baseFont = if (mono) FrameFont.PLEX_MONO else FrameFont.MANROPE,
            weight = weight,
            serifBase = serif,
            designedItalic = italic,
        )
    } else {
        typeface = when {
            serif -> Typeface.create(
                Typeface.SERIF,
                when {
                    bold && italic -> Typeface.BOLD_ITALIC
                    bold -> Typeface.BOLD
                    italic -> Typeface.ITALIC
                    else -> Typeface.NORMAL
                },
            )
            mono -> AppFonts.typeface(FrameFont.PLEX_MONO, weight)
            else -> AppFonts.typeface(FrameFont.MANROPE, weight)
        }
        // Sem itálico real (Manrope/Plex Mono): inclina, como a
        // prévia Compose sintetiza. Serifada já veio itálica acima.
        textSkewX = if (italic && !serif) -0.25f else 0f
        flags = flags and Paint.UNDERLINE_TEXT_FLAG.inv()
    }
    if (letterSpacing != 0f) this.letterSpacing = letterSpacing
}

/** oPaint de texto sobre a foto (capa/manuscrita): fora da aba Moldura. */
internal fun oPaintPhoto(
    sizePx: Float, color: Int, bold: Boolean = false, medium: Boolean = false,
    serif: Boolean = false, mono: Boolean = false, italic: Boolean = false,
    letterSpacing: Float = 0f,
): TextPaint = oPaint(
    sizePx, color, bold, medium, serif, mono, italic, letterSpacing,
    exifText = false,
)

/** Encolhe a fonte até o texto caber em [maxWidth]; devolve o tamanho usado. */
internal fun fitSize(
    text: String, startPx: Float, maxWidth: Float,
    make: (Float) -> TextPaint,
): Float {
    var px = startPx
    while (px > 8f && make(px).measureText(text) > maxWidth) px *= 0.94f
    return px
}

internal fun wrapWords(paint: TextPaint, words: List<String>, maxWidth: Float): List<String> {
    if (words.isEmpty()) return emptyList()
    val lines = mutableListOf<String>()
    var current = ""
    for (word in words) {
        val candidate = if (current.isEmpty()) word else "$current $word"
        if (current.isNotEmpty() && paint.measureText(candidate) > maxWidth) {
            lines += current
            current = word
        } else {
            current = candidate
        }
    }
    if (current.isNotEmpty()) lines += current
    return lines
}

internal fun Canvas.rightTextO(text: String, rightX: Float, centerY: Float, paint: Paint) {
    // Auto-fit: texto alinhado à direita nunca passa da borda
    // esquerda do cartão (fonte encolhe, texto inteiro).
    fitText(text, paint, rightX * 0.98f)
    drawTextCenteredY(text, rightX - paint.measureText(text), centerY, paint)
}

internal fun ExifData.paramTokens(): List<String> =
    listOfNotNull(focalLabel, apertureLabel, shutterLabel, isoLabel)

private const val WHITE = 0xFFFFFFFF.toInt()
private const val INK = 0xFF17171B.toInt()

/* ---------------- Parâmetros ---------------- */

/** Live Moment (VIP): foto cheia, degradê inferior, selo, título com cantos vermelhos. */
object LiveMomentFrame : OverlayFrame() {
    override val id = "livemoment"
    override val displayName = "Live Moment"
    override val category = "Parâmetros"
    override val isVip = true
    override fun cardHPerPhotoW(photoAspect: Float) = 1f / photoAspect
    override fun photoXPerDw() = 0f
    override fun photoYPerDw() = 0f

    override fun drawOverlay(c: Canvas, g: Geom, exif: ExifData, logo: LogoChoice, context: Context) {
        if (!exif.showExif) return
        val dw = g.dw; val dh = g.dh
        // Controles da aba Moldura (variação, logo, cantos, parâmetros,
        // modelo, gradiente, tamanho e distância da base).
        val lm = FrameOptionsStore.current.liveMoment
        val sc = lm.scale / 100f
        if (lm.shade) {
            val gh = dh * 0.42f
            val gradient = LinearGradient(
                0f, g.photoY + dh - gh, 0f, g.photoY + dh,
                intArrayOf(0x00000000, 0x6B000000, 0x8C000000.toInt()),
                floatArrayOf(0f, 0.78f, 1f), Shader.TileMode.CLAMP,
            )
            c.drawRect(g.photoX, g.photoY + dh - gh, g.photoX + dw, g.photoY + dh,
                Paint().apply { shader = gradient })
        }

        val sealH = if (lm.logo) dw * 0.064f * sc else 0f
        val markH = if (lm.logo) brandMarkHeight(logo, sealH, dw * 0.30f) else 0f
        val titlePx = dw * 0.0395f * sc
        val paramsPx = dw * 0.028f * sc
        val modelPx = dw * 0.0295f * sc
        val paramsTxt = if (lm.params) exif.paramTokens().joinToString("  ") else ""
        val modelTxt = if (lm.model) exif.deviceLabel ?: "" else ""
        val stackH = (if (markH > 0f) markH + dw * 0.026f * sc else 0f) +
            titlePx * 1.15f + dw * 0.018f * sc +
            (if (paramsTxt.isNotEmpty()) dw * 0.017f * sc + paramsPx * 1.2f else 0f) +
            (if (modelTxt.isNotEmpty()) dw * 0.011f * sc + modelPx * 1.2f else 0f)
        var y = g.photoY + dh - dh * (lm.bottom / 100f) - stackH
        val cx = g.cardW / 2f

        if (markH > 0f) {
            c.drawBrandMark(context, logo, cx, y + markH / 2f, sealH, dw * 0.30f)
            y += markH + dw * 0.026f * sc
        }

        val titlePaint = oPaint(titlePx, WHITE, bold = true).apply {
            setShadowLayer(max(2f, dw * 0.008f), 0f, 1f, 0x73000000.toInt())
        }
        val tw = titlePaint.measureText("Live Moment")
        c.drawTextCentered("Live Moment", cx, y + titlePx * 0.575f, titlePaint)
        // Cantos vermelhos do título (marca do Live Moment).
        val padX = dw * 0.024f * sc; val padY = dw * 0.009f * sc; val cs = dw * 0.019f * sc
        val bx = cx - tw / 2f - padX; val by = y - padY
        val bw = tw + padX * 2; val bh = titlePx * 1.15f + padY * 2
        val corner = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFE20612.toInt(); style = Paint.Style.STROKE
            strokeWidth = max(1.5f, dw * 0.0055f); strokeCap = Paint.Cap.SQUARE
        }
        if (lm.corners) {
            c.drawLine(bx + cs, by, bx, by, corner); c.drawLine(bx, by, bx, by + cs, corner)
            c.drawLine(bx + bw - cs, by + bh, bx + bw, by + bh, corner)
            c.drawLine(bx + bw, by + bh, bx + bw, by + bh - cs, corner)
        }
        y += titlePx * 1.15f + dw * 0.018f * sc

        if (paramsTxt.isNotEmpty()) {
            y += dw * 0.017f * sc
            val px = fitSize(paramsTxt, paramsPx, dw * 0.92f) {
                oPaint(it, WHITE, medium = true, letterSpacing = 0.06f)
            }
            val p = oPaint(px, WHITE, medium = true, letterSpacing = 0.06f).apply {
                setShadowLayer(max(2f, dw * 0.008f), 0f, 1f, 0x73000000.toInt())
            }
            c.drawTextCentered(paramsTxt, cx, y + paramsPx * 0.6f, p)
            y += paramsPx * 1.2f
        }
        if (modelTxt.isNotEmpty()) {
            y += dw * 0.011f * sc
            val px = fitSize(modelTxt, modelPx, dw * 0.92f) { oPaint(it, WHITE, bold = true) }
            val p = oPaint(px, WHITE, bold = true).apply {
                setShadowLayer(max(2f, dw * 0.008f), 0f, 1f, 0x73000000.toInt())
            }
            c.drawTextCentered(modelTxt, cx, y + modelPx * 0.6f, p)
        }
    }
}

/** Base dos Painéis: foto com margem e faixa lateral direita de texto. */
abstract class PanelFrame : OverlayFrame() {
    override val cardWPerPhotoW = 1f + 0.0279f * 2 + 0.303f
    override val bgColor = WHITE
    override fun cardHPerPhotoW(photoAspect: Float) = 1f / photoAspect + 0.0279f * 2
    // Lado da faixa (aba Moldura): esquerda empurra a foto pra direita.
    override fun photoXPerDw(): Float =
        if (FrameOptionsStore.current.sideBand == SideBand.LEFT) {
            0.0279f + 0.303f
        } else {
            0.0279f
        }
    override fun photoYPerDw() = 0.0279f

    // Mesmo retângulo da base, mas com o lado da faixa vindo das
    // opções recebidas (o photoXPerDw acima lê o store).
    override fun photoRectInCard(
        photoAspect: Float,
        options: FrameOptions,
    ): PhotoRect {
        if (photoAspect <= 0f) return PhotoRect.Full
        val cardH = cardHPerPhotoW(photoAspect)
        if (cardH <= 0f) return PhotoRect.Full
        val photoX = if (options.sideBand == SideBand.LEFT) {
            0.0279f + 0.303f
        } else {
            0.0279f
        }
        val left = photoX / cardWPerPhotoW
        return PhotoRect(
            left = left,
            top = photoYPerDw() / cardH,
            right = left + 1f / cardWPerPhotoW,
            bottom = (photoYPerDw() + 1f / photoAspect) / cardH,
        )
    }

    protected fun strip(g: Geom): Pair<Float, Float> =
        if (FrameOptionsStore.current.sideBand == SideBand.LEFT) {
            (g.dw * 0.0279f) to (g.dw * 0.303f)
        } else {
            (g.photoX + g.dw) to (g.dw * 0.303f)
        }
}

/** Painel Simples (VIP): faixa lateral com selo, modelo, parâmetros e data centrados. */
object PanelSimpleFrame : PanelFrame() {
    override val id = "panelsimple"
    override val displayName = "Painel Simples"
    override val category = "Parâmetros"
    override val isVip = true

    override fun drawOverlay(c: Canvas, g: Geom, exif: ExifData, logo: LogoChoice, context: Context) {
        if (!exif.showExif) return
        val dw = g.dw
        val (stripX, stripW) = strip(g)
        val cx = stripX + stripW / 2f
        val maxW = stripW * 0.88f
        val badgeH = dw * 0.0557f
        val markH = brandMarkHeight(logo, badgeH, stripW * 0.72f)
        var mPx = dw * 0.0317f
        val pPx = dw * 0.0166f
        val cam = exif.deviceLabel ?: ""
        var modelLines = wrapWords(oPaint(mPx, INK, bold = true), cam.split(Regex("\\s+")).filter { it.isNotEmpty() }, maxW)
        if (modelLines.any { oPaint(mPx, INK, bold = true).measureText(it) > maxW }) {
            mPx = fitSize(modelLines.maxByOrNull { it.length } ?: "", mPx, maxW) {
                oPaint(it, INK, bold = true)
            }
            modelLines = wrapWords(oPaint(mPx, INK, bold = true), cam.split(Regex("\\s+")).filter { it.isNotEmpty() }, maxW)
        }
        val paramLines = wrapWords(oPaint(pPx, INK, medium = true), exif.paramTokens(), maxW)
        val dateToks = exif.dateLabel?.let { d ->
            val date = d.substringBefore(" ")
            val time = d.substringAfter(" ", "")
            listOfNotNull(date, time.takeIf { it.isNotEmpty() })
        } ?: emptyList()
        val dateLines = wrapWords(oPaint(pPx, INK), dateToks, maxW)

        val markGap = if (markH > 0f) dw * 0.0489f else 0f
        val totalH = markH + markGap +
            modelLines.size * mPx * 1.15f +
            (if (paramLines.isNotEmpty()) dw * 0.0312f + paramLines.size * pPx * 1.35f else 0f) +
            (if (dateLines.isNotEmpty()) dw * 0.0244f + dateLines.size * pPx * 1.35f else 0f)
        var y = (g.cardH - totalH) / 2f
        c.drawBrandMark(context, logo, cx, y + markH / 2f, badgeH, stripW * 0.72f)
        y += markH + markGap
        val modelPaint = oPaint(mPx, INK, bold = true)
        modelLines.forEach { line ->
            c.drawTextCentered(line, cx, y + mPx * 0.575f, modelPaint); y += mPx * 1.15f
        }
        if (paramLines.isNotEmpty()) {
            y += dw * 0.0312f
            val p = oPaint(pPx, 0xB8000000.toInt(), medium = true)
            paramLines.forEach { line ->
                c.drawTextCentered(line, cx, y + pPx * 0.675f, p); y += pPx * 1.35f
            }
        }
        if (dateLines.isNotEmpty()) {
            y += dw * 0.0244f
            val p = oPaint(pPx, 0x9E000000.toInt())
            dateLines.forEach { line ->
                c.drawTextCentered(line, cx, y + pPx * 0.675f, p); y += pPx * 1.35f
            }
        }
    }
}

/** Painel Detalhado (VIP): faixa lateral com linhas ícone + valor e divisórias. */
object PanelDetailFrame : PanelFrame() {
    override val id = "paneldetail"
    override val displayName = "Painel Detalhado"
    override val category = "Parâmetros"
    override val isVip = true

    private data class Row(val icon: String, val text: String, val model: Boolean = false)

    override fun drawOverlay(c: Canvas, g: Geom, exif: ExifData, logo: LogoChoice, context: Context) {
        if (!exif.showExif) return
        val dw = g.dw
        val (stripX, stripW) = strip(g)
        val cx = stripX + stripW / 2f
        val maxW = stripW * 0.88f
        val badgeH = dw * 0.0417f
        val markH = brandMarkHeight(logo, badgeH, stripW * 0.72f)

        val groups = mutableListOf<List<Row>>()
        exif.deviceLabel?.let { groups += listOf(Row("phone", it, model = true)) }
        val params = listOfNotNull(
            exif.focalLabel?.let { Row("focal", it) },
            exif.apertureLabel?.let { Row("aperture", it) },
            exif.shutterLabel?.let { Row("clock", it) },
            exif.isoLabel?.let { Row("iso", it) },
        )
        if (params.isNotEmpty()) groups += params
        val tail = listOfNotNull(
            exif.dateLabel?.substringBefore(" ")?.let { Row("calendar", it) },
            exif.authorLabel?.let { Row("pen", it) },
        )
        if (tail.isNotEmpty()) groups += tail

        var rPx = dw * 0.0234f
        var modPx = dw * 0.031f
        var iconS = dw * 0.0204f
        var gapI = dw * 0.0231f
        fun rowPaint(row: Row) =
            if (row.model) oPaint(modPx, INK, bold = true) else oPaint(rPx, INK, medium = true)
        val maxText = groups.flatten().maxOfOrNull { rowPaint(it).measureText(it.text) } ?: 0f
        var blockW = iconS + gapI + maxText
        if (blockW > maxW && blockW > 0f) {
            val f = maxW / blockW
            rPx *= f; modPx *= f; iconS *= f; gapI *= f; blockW = maxW
        }
        fun rowH(row: Row) = (if (row.model) modPx else rPx) * 1.2f
        val markGap = if (markH > 0f) dw * 0.042f else 0f
        var total = markH + markGap
        groups.forEachIndexed { gi, group ->
            if (gi > 0) total += dw * 0.0258f * 2 + 1f
            group.forEachIndexed { ri, row ->
                if (ri > 0) total += dw * 0.0197f
                total += rowH(row)
            }
        }
        var y = (g.cardH - total) / 2f
        val x0 = cx - blockW / 2f
        c.drawBrandMark(context, logo, cx, y + markH / 2f, badgeH, stripW * 0.72f)
        y += markH + markGap
        groups.forEachIndexed { gi, group ->
            if (gi > 0) {
                y += dw * 0.0258f
                c.drawRect(x0, y, x0 + blockW, y + max(1f, dw * 0.0012f),
                    Paint().apply { color = 0x59000000 })
                y += 1f + dw * 0.0258f
            }
            group.forEachIndexed { ri, row ->
                if (ri > 0) y += dw * 0.0197f
                val rh = rowH(row)
                drawPanelIcon(c, row.icon, x0, y + (rh - iconS) / 2f, iconS, 0x9E000000.toInt())
                c.drawTextCenteredY(row.text, x0 + iconS + gapI, y + rh / 2f, rowPaint(row))
                y += rh
            }
        }
    }
}

/** Ícones de linha simples do Painel Detalhado. */
internal fun drawPanelIcon(c: Canvas, kind: String, x: Float, y: Float, s: Float, color: Int) {
    val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color; style = Paint.Style.STROKE
        strokeWidth = max(1f, s * 0.09f); strokeCap = Paint.Cap.ROUND
    }
    val cx = x + s / 2f; val cy = y + s / 2f
    when (kind) {
        "phone" -> {
            c.drawRoundRect(RectF(x + s * 0.22f, y + s * 0.05f, x + s * 0.78f, y + s * 0.95f),
                s * 0.12f, s * 0.12f, stroke)
            c.drawLine(cx - s * 0.12f, y + s * 0.84f, cx + s * 0.12f, y + s * 0.84f, stroke)
        }
        "clock" -> {
            c.drawCircle(cx, cy, s * 0.42f, stroke)
            c.drawLine(cx, cy, cx, y + s * 0.28f, stroke)
            c.drawLine(cx, cy, x + s * 0.68f, cy + s * 0.1f, stroke)
        }
        "calendar" -> {
            c.drawRoundRect(RectF(x + s * 0.08f, y + s * 0.16f, x + s * 0.92f, y + s * 0.9f),
                s * 0.1f, s * 0.1f, stroke)
            c.drawLine(x + s * 0.08f, y + s * 0.38f, x + s * 0.92f, y + s * 0.38f, stroke)
        }
        "pen" -> {
            c.drawLine(x + s * 0.18f, y + s * 0.82f, x + s * 0.72f, y + s * 0.28f, stroke)
            c.drawLine(x + s * 0.72f, y + s * 0.28f, x + s * 0.86f, y + s * 0.42f, stroke)
            c.drawLine(x + s * 0.18f, y + s * 0.82f, x + s * 0.32f, y + s * 0.68f, stroke)
        }
        "iso" -> {
            val p = oPaint(s * 0.42f, color, bold = true)
            c.drawTextCentered("ISO", cx, cy, p)
        }
        else -> { // focal / aperture: círculo com centro
            c.drawCircle(cx, cy, s * 0.42f, stroke)
            c.drawCircle(cx, cy, s * 0.16f, stroke)
        }
    }
}

/** Só Parâmetros · Rodapé: foto cheia, degradê e dados no rodapé sobre a foto. */
object ParamFootFrame : OverlayFrame() {
    override val id = "paramfoot"
    override val displayName = "Só Parâmetros · Rodapé"
    override val category = "Parâmetros"
    override val isVip = false
    override fun cardHPerPhotoW(photoAspect: Float) = 1f / photoAspect
    override fun photoXPerDw() = 0f
    override fun photoYPerDw() = 0f

    override fun drawOverlay(c: Canvas, g: Geom, exif: ExifData, logo: LogoChoice, context: Context) {
        if (!exif.showExif) return
        val dw = g.dw; val dh = g.dh
        val fs = max(10f, dw * 0.021f)
        val fsS = fs * 0.8f
        val h = max(dh * 0.22f, fs * 4.8f)
        val gradient = LinearGradient(
            0f, g.photoY + dh - h, 0f, g.photoY + dh,
            0x00000000, 0x9E000000.toInt(), Shader.TileMode.CLAMP,
        )
        c.drawRect(g.photoX, g.photoY + dh - h, g.photoX + dw, g.photoY + dh,
            Paint().apply { shader = gradient })
        val m = dw * 0.035f
        val base = g.photoY + dh - m
        val logoH = fs * 2.3f
        val logoW = brandMarkWidth(logo, logoH, dw * 0.34f)
        c.drawBrandMark(context, logo, g.photoX + m + logoW / 2f, base - fs * 0.95f, logoH, dw * 0.34f)
        // Logo oculta: texto encosta na margem, sem vão do selo.
        val tx = g.photoX + m + logoW + if (logo.visible) fs * 0.7f else 0f
        val shadow = { p: TextPaint -> p.apply { setShadowLayer(6f, 0f, 1f, 0x73000000.toInt()) } }
        exif.deviceLabel?.let {
            val p = shadow(oPaint(fs, WHITE, bold = true))
            c.drawTextCenteredY(fitText(it, p, dw * 0.55f), tx, base - fs * 1.9f + fs / 2f, p)
        }
        val settings = listOfNotNull(
            exif.paramTokens().joinToString("   ").takeIf { it.isNotEmpty() },
            exif.locationLabel,
        ).joinToString("   •   ")
        if (settings.isNotEmpty()) {
            val p = shadow(oPaint(fsS, WHITE, medium = true, mono = true))
            c.drawTextCenteredY(fitText(settings, p, dw * 0.62f), tx, base - fsS + fsS / 2f, p)
        }
        val rx = g.photoX + dw - m
        exif.authorLabel?.let {
            val p = shadow(oPaint(fsS, WHITE, bold = true))
            c.rightTextO(it, rx, base - fs * 1.5f + fsS / 2f, p)
        }
        exif.dateLabel?.let {
            val p = shadow(oPaint(fsS * 0.92f, 0xD1FFFFFF.toInt(), medium = true))
            c.rightTextO(it, rx, base - fsS + fsS / 2f, p)
        }
    }
}

/** Só Parâmetros · Canto: dados discretos no canto inferior esquerdo, sem degradê. */
object ParamCornerFrame : OverlayFrame() {
    override val id = "paramcorner"
    override val displayName = "Só Parâmetros · Canto"
    override val category = "Parâmetros"
    override val isVip = false
    override fun cardHPerPhotoW(photoAspect: Float) = 1f / photoAspect
    override fun photoXPerDw() = 0f
    override fun photoYPerDw() = 0f

    override fun drawOverlay(c: Canvas, g: Geom, exif: ExifData, logo: LogoChoice, context: Context) {
        if (!exif.showExif) return
        val dw = g.dw; val dh = g.dh
        val fs = max(10f, dw * 0.021f)
        val fsS = fs * 0.8f
        val m = dw * 0.03f
        val base = g.photoY + dh - m
        val logoH = fsS * 2.2f
        val logoW = brandMarkWidth(logo, logoH, dw * 0.34f)
        c.drawBrandMark(context, logo, g.photoX + m + logoW / 2f, base - fsS * 1.15f, logoH, dw * 0.34f)
        val tx = g.photoX + m + logoW + if (logo.visible) fsS * 0.7f else 0f
        val settings = exif.paramTokens().joinToString("   ")
        if (settings.isNotEmpty()) {
            val p = oPaint(fsS, 0xF0FFFFFF.toInt(), medium = true, mono = true).apply {
                setShadowLayer(5f, 0f, 1f, 0x99000000.toInt())
            }
            c.drawTextCenteredY(fitText(settings, p, dw * 0.7f), tx, base - fsS + fsS / 2f, p)
        }
        val line2 = listOfNotNull(
            exif.deviceLabel, exif.authorLabel, exif.dateLabel, exif.locationLabel,
        ).joinToString("   •   ")
        if (line2.isNotEmpty()) {
            val p = oPaint(fsS * 0.9f, 0xC7FFFFFF.toInt(), medium = true, mono = true).apply {
                setShadowLayer(5f, 0f, 1f, 0x99000000.toInt())
            }
            c.drawTextCenteredY(
                fitText(line2, p, dw * 0.7f), tx, base - fsS * 2.3f + fsS / 2f, p,
            )
        }
    }
}

/** Parâmetros · Sobre a Foto (VIP): logo no topo central, parâmetros em destaque na base. */
object ParamOverlayFrame : OverlayFrame() {
    override val id = "paramoverlay"
    override val displayName = "Parâmetros · Sobre a Foto"
    override val category = "Parâmetros"
    override val isVip = true
    override fun cardHPerPhotoW(photoAspect: Float) = 1f / photoAspect
    override fun photoXPerDw() = 0f
    override fun photoYPerDw() = 0f

    override fun drawOverlay(c: Canvas, g: Geom, exif: ExifData, logo: LogoChoice, context: Context) {
        if (!exif.showExif) return
        val dw = g.dw; val dh = g.dh
        val fs = max(11f, dw * 0.022f)
        val fsB = fs * 1.3f
        val cx = g.photoX + dw / 2f
        val logoH = dh * 0.085f
        c.drawBrandMark(context, logo, cx, g.photoY + dh * 0.06f, logoH, dw * 0.42f)
        val settings = exif.paramTokens().joinToString("   ")
        val dateSlash = exif.dateLabel?.substringBefore(" ")
        val topLine = listOfNotNull(
            exif.locationLabel ?: exif.captionLabel, dateSlash,
        ).joinToString("     ")
        val mB = dh * 0.05f
        if (settings.isNotEmpty()) {
            val p = oPaint(fsB, WHITE, bold = true).apply {
                setShadowLayer(6f, 0f, 1f, 0x80000000.toInt())
            }
            c.drawTextCentered(
                fitText(settings, p, dw * 0.92f), cx,
                g.photoY + dh - mB - fsB + fsB / 2f, p,
            )
        }
        if (topLine.isNotEmpty()) {
            val p = oPaint(fs, 0xEBFFFFFF.toInt(), medium = true, italic = true).apply {
                setShadowLayer(6f, 0f, 1f, 0x80000000.toInt())
            }
            val y = if (settings.isNotEmpty()) {
                g.photoY + dh - mB - fsB - fs * 1.6f
            } else {
                g.photoY + dh - mB - fs
            }
            c.drawTextCentered(fitText(topLine, p, dw * 0.92f), cx, y + fs / 2f, p)
        }
    }
}

/** Ficha Técnica: faixa lateral direita com rótulo/valor e logo na base. */
object TechSheetFrame : OverlayFrame() {
    override val id = "techsheet"
    override val displayName = "Ficha Técnica"
    override val category = "Parâmetros"
    override val isVip = false
    override val cardWPerPhotoW = 1.48f
    override val bgColor = WHITE
    override fun cardHPerPhotoW(photoAspect: Float) = 1f / photoAspect
    override fun photoXPerDw() = 0f
    override fun photoYPerDw() = 0f

    override fun drawOverlay(c: Canvas, g: Geom, exif: ExifData, logo: LogoChoice, context: Context) {
        val dw = g.dw; val dh = g.dh
        val stripX = g.photoX + dw
        val stripW = dw * 0.48f
        val fs = max(10f, stripW * 0.087f)
        val fsL = fs * 0.8f
        val cx = stripX + stripW / 2f
        val gap = fs * 0.55f
        val rows = if (!exif.showExif) emptyList() else listOfNotNull(
            exif.dateLabel?.substringBefore(" ")?.let { "TakenAt" to it },
            exif.locationLabel?.let { "Location" to it },
            exif.focalLabel?.let { "Focal" to it },
            exif.apertureLabel?.let { "Aperture" to it },
            exif.shutterLabel?.let { "Shutter" to it },
            exif.isoValue?.let { "ISO" to it },
            exif.authorLabel?.let { "PhotoBy" to it },
            exif.deviceLabel?.let { "ShotOn" to it },
        )
        // Logo oculta: a zona dela encolhe pra margem e as linhas
        // ganham a altura (vão fechado na faixa lateral).
        val logoZone = if (logo.visible) dh * 0.15f else dh * 0.04f
        val topM = fs * 0.7f
        val availH = max(0f, dh - logoZone - topM)
        val rowH = if (rows.isNotEmpty()) availH / rows.size else 0f
        val valX = cx + gap
        val maxVW = stripX + stripW - valX - stripW * 0.06f
        val fsMin = max(11f, fs * 0.5f)
        rows.forEachIndexed { i, (label, value) ->
            val ry = g.photoY + topM + i * rowH
            var vs = fs
            while (vs > fsMin && oPaint(vs, INK, bold = true).measureText(value) > maxVW) vs -= 1f
            var lines = listOf(value)
            if (oPaint(vs, INK, bold = true).measureText(value) > maxVW) {
                val words = value.split(" ")
                if (words.size > 1) {
                    var best: List<String>? = null
                    var bestW = Float.MAX_VALUE
                    for (wi in 1 until words.size) {
                        val l1 = words.subList(0, wi).joinToString(" ")
                        val l2 = words.subList(wi, words.size).joinToString(" ")
                        val mw = max(
                            oPaint(vs, INK, bold = true).measureText(l1),
                            oPaint(vs, INK, bold = true).measureText(l2),
                        )
                        if (mw < bestW) { bestW = mw; best = listOf(l1, l2) }
                    }
                    if (best != null) lines = best
                }
            }
            val lhV = vs * 1.18f
            val blockH = lines.size * lhV
            val ty = ry + max(0f, (rowH - blockH) / 2f)
            val labelPaint = oPaint(fsL, 0xFFA09A90.toInt(), medium = true)
            c.rightTextO(label, cx - gap, ty + vs / 2f, labelPaint)
            val valuePaint = oPaint(vs, 0xFF1A1714.toInt(), bold = true)
            lines.forEachIndexed { li, line ->
                c.drawTextCenteredY(
                    fitText(line, valuePaint, maxVW), valX, ty + li * lhV + vs / 2f, valuePaint,
                )
            }
            c.drawRect(
                stripX + stripW * 0.09f, ry + rowH - max(1f, fs * 0.05f),
                stripX + stripW * 0.91f, ry + rowH,
                Paint().apply { color = 0x4DA09A90 },
            )
        }
        val logoH = fs * 1.25f
        c.drawBrandMark(
            context, logo, cx, g.photoY + dh - logoZone * 0.48f, logoH, stripW * 0.58f,
        )
    }
}

/* ---------------- Cover ---------------- */

private fun coverGradient(c: Canvas, g: Geom, topAlpha: Int, bottomAlpha: Int) {
    val gradient = LinearGradient(
        0f, g.photoY, 0f, g.photoY + g.dh,
        intArrayOf(topAlpha shl 24, 0x00000000, bottomAlpha shl 24),
        floatArrayOf(0f, 0.48f, 1f), Shader.TileMode.CLAMP,
    )
    c.drawRect(g.photoX, g.photoY, g.photoX + g.dw, g.photoY + g.dh,
        Paint().apply { shader = gradient })
}

private fun coverShadow(p: TextPaint, dw: Float): TextPaint = p.apply {
    setShadowLayer(max(6f, dw * 0.014f), 0f, 2f, 0x6B000000.toInt())
}

/** Pure Wind (Cover VIP): título serifado vertical letra a letra + frase e autor. */
object CoverPureFrame : OverlayFrame() {
    override val id = "coverpure"
    override val displayName = "Pure Wind"
    override val category = "Cover"
    override val isVip = true
    override fun cardHPerPhotoW(photoAspect: Float) = 1f / photoAspect
    override fun photoXPerDw() = 0f
    override fun photoYPerDw() = 0f

    override fun drawOverlay(c: Canvas, g: Geom, exif: ExifData, logo: LogoChoice, context: Context) {
        val dw = g.dw; val dh = g.dh
        coverGradient(c, g, 0x29, 0x6B)
        val ct = FrameOptionsStore.current.coverTextFor(id)
        val title = ct.title.uppercase()
        val offs = listOf(-0.18f, 0.22f, -0.09f, 0.15f, -0.16f, 0.24f, -0.11f, 0.05f)
        var units = 0f
        title.forEach { units += if (it == ' ') 0.55f else 1.06f }
        var fs = dw * 0.118f
        if (units * fs > dh * 0.58f) fs = max(12f, fs * (dh * 0.58f) / (units * fs))
        val titlePaint = coverShadow(oPaintPhoto(fs, WHITE, medium = true, serif = true), dw)
        var y = g.photoY + dh * 0.055f
        var li = 0
        title.forEach { ch ->
            if (ch == ' ') {
                y += fs * 0.55f
            } else {
                c.drawTextCentered(
                    ch.toString(), g.photoX + dw / 2f + offs[li % offs.size] * fs,
                    y + fs / 2f, titlePaint,
                )
                y += fs * 1.06f; li++
            }
        }
        val quote = ct.quote.uppercase()
        val author = exif.authorLabel
        val fsQ = max(11f, dw * 0.036f)
        val quotePaint = coverShadow(
            oPaintPhoto(fsQ, WHITE, medium = true, serif = true, letterSpacing = 0.13f), dw,
        )
        val lines = wrapWords(quotePaint, quote.split(" "), dw * 0.86f)
        val lhQ = fsQ * 1.5f
        val fsA = fsQ * 1.05f
        val blockH = lines.size * lhQ + (if (author != null) fsQ * 0.55f + fsA * 1.3f else 0f)
        var yB = g.photoY + dh - dh * 0.065f - blockH
        lines.forEach { line ->
            c.drawTextCentered(line, g.photoX + dw / 2f, yB + fsQ / 2f, quotePaint)
            yB += lhQ
        }
        if (author != null) {
            yB += fsQ * 0.55f
            val byPaint = coverShadow(oPaintPhoto(fsA, WHITE, medium = true, serif = true), dw)
            val namePaint = coverShadow(oPaintPhoto(fsA, WHITE, bold = true, serif = true), dw)
            val w1 = byPaint.measureText("Photo by ")
            val w2 = namePaint.measureText(author)
            val startX = g.photoX + dw / 2f - (w1 + w2) / 2f
            c.drawTextCenteredY("Photo by ", startX, yB + fsA / 2f, byPaint)
            c.drawTextCenteredY(author, startX + w1, yB + fsA / 2f, namePaint)
        }
    }
}

/** Echo (Cover VIP): 4 letras gigantes nos cantos + frase com aspas. */
object CoverEchoFrame : OverlayFrame() {
    override val id = "coverecho"
    override val displayName = "Echo"
    override val category = "Cover"
    override val isVip = true
    override fun cardHPerPhotoW(photoAspect: Float) = 1f / photoAspect
    override fun photoXPerDw() = 0f
    override fun photoYPerDw() = 0f

    override fun drawOverlay(c: Canvas, g: Geom, exif: ExifData, logo: LogoChoice, context: Context) {
        val dw = g.dw; val dh = g.dh
        coverGradient(c, g, 0x24, 0x5C)
        val fsP = max(11f, dw * 0.037f)
        val rx = g.photoX + dw * 0.935f
        var yP = g.photoY + dh * 0.055f
        exif.locationLabel?.let { loc ->
            val p = coverShadow(oPaintPhoto(fsP, WHITE, medium = true), dw)
            c.rightTextO(fitText(loc, p, dw * 0.8f), rx, yP + fsP / 2f, p)
            yP += fsP * 1.4f
        }
        exif.authorLabel?.let { author ->
            val byPaint = coverShadow(oPaintPhoto(fsP, WHITE, medium = true, serif = true), dw)
            val namePaint = coverShadow(oPaintPhoto(fsP, WHITE, bold = true, serif = true), dw)
            val w1 = byPaint.measureText("Photo by ")
            val w2 = namePaint.measureText(author)
            c.drawTextCenteredY("Photo by ", rx - w1 - w2, yP + fsP / 2f, byPaint)
            c.drawTextCenteredY(author, rx - w2, yP + fsP / 2f, namePaint)
        }
        val ct = FrameOptionsStore.current.coverTextFor(id)
        val letters = ct.title.uppercase()
            .filter { it.isLetterOrDigit() }.take(4).toList()
        val fsL = dw * 0.21f
        val letterPaint = coverShadow(oPaintPhoto(fsL, WHITE, medium = true, serif = true), dw)
        val lxL = g.photoX + dw * 0.065f
        val lxR = g.photoX + dw * 0.925f
        val yBot = g.photoY + dh - dh * 0.045f - fsL
        letters.getOrNull(0)?.let {
            c.drawTextCenteredY(it.toString(), lxL, g.photoY + dh * 0.15f + fsL / 2f, letterPaint)
        }
        letters.getOrNull(1)?.let {
            c.rightTextO(it.toString(), lxR, g.photoY + dh * 0.175f + fsL / 2f, letterPaint)
        }
        letters.getOrNull(2)?.let {
            c.drawTextCenteredY(it.toString(), lxL, yBot + fsL / 2f, letterPaint)
        }
        letters.getOrNull(3)?.let {
            c.rightTextO(it.toString(), lxR, yBot + fsL / 2f, letterPaint)
        }

        val quote = ct.quote.uppercase()
        if (quote.isEmpty()) return
        val qx = g.photoX + dw * 0.065f
        val qw = dw * 0.62f
        var qy = g.photoY + dh * 0.56f
        val fsM = dw * 0.07f
        val markPaint = coverShadow(oPaintPhoto(fsM, WHITE, medium = true, serif = true), dw)
        c.drawTextCenteredY("“", qx, qy + fsM / 2f, markPaint)
        qy += fsM * 0.72f
        val fsQ = max(11f, dw * 0.037f)
        val quotePaint = coverShadow(
            oPaintPhoto(fsQ, WHITE, bold = true, letterSpacing = 0.05f), dw,
        )
        val lines = wrapWords(quotePaint, quote.split(" "), qw)
        val lhQ = fsQ * 1.45f
        lines.forEach { line ->
            c.drawTextCenteredY(line, qx, qy + fsQ / 2f, quotePaint)
            qy += lhQ
        }
        c.rightTextO("”", qx + qw, qy - lhQ * 0.35f + fsM / 2f, markPaint)
        qy += fsQ * 0.9f
        val livePaint = coverShadow(oPaintPhoto(fsQ * 0.96f, WHITE, bold = true), dw)
        c.drawTextCenteredY("• LIVE WHAT WE LOVE", qx, qy + fsQ / 2f, livePaint)
    }
}

/** Elysian (Cover VIP): painel creme à esquerda + foto à direita. */
object CoverElysianFrame : OverlayFrame() {
    override val id = "coverelysian"
    override val displayName = "Elysian"
    override val category = "Cover"
    override val isVip = true
    override val cardWPerPhotoW = 1.72f
    override val bgColor = 0xFFF6F4EF.toInt()
    override fun cardHPerPhotoW(photoAspect: Float) = 1f / photoAspect
    override fun photoXPerDw() = 0.72f
    override fun photoYPerDw() = 0f

    override fun drawOverlay(c: Canvas, g: Geom, exif: ExifData, logo: LogoChoice, context: Context) {
        val dw = g.dw; val dh = g.dh
        val panelW = dw * 0.72f
        val w = g.cardW
        c.drawRect(0f, g.photoY, panelW, g.photoY + dh,
            Paint().apply { color = effectiveCardBgInt(0xFFF6F4EF.toInt()) })
        val padL = panelW * 0.12f
        val padR = panelW * 0.15f
        val innerW = panelW - padL - padR
        val xR = panelW - padR
        // Painel da capa: título/frase/rótulo decorativos, fora da
        // fonte EXIF (como Pure Wind/Echo); só a tinta acompanha o
        // fundo do painel (remapInk).
        val fsS = max(10f, w * 0.027f)
        c.rightTextO(
            "[ series blockbuster ]", xR, g.photoY + dh * 0.075f + fsS / 2f,
            oPaint(fsS, 0xFF3D3D39.toInt(), bold = true, exifText = false, remapInk = true),
        )
        val ct = FrameOptionsStore.current.coverTextFor(id)
        val title = ct.title
        var fsT = w * 0.092f
        while (fsT > 12f && oPaint(
                fsT, INK, medium = true, serif = true,
                exifText = false, remapInk = true,
            ).measureText(title) > innerW
        ) fsT -= 2f
        val fsP = max(11f, w * 0.037f)
        val quotePaint = oPaint(fsP, 0xFF2C2C29.toInt(), exifText = false, remapInk = true)
        val lines = wrapWords(
            quotePaint, ct.quote.split(" ").filter { it.isNotEmpty() }, innerW,
        )
        val lhP = fsP * 1.5f
        val blockH = fsT * 1.12f + fsT * 0.26f + lines.size * lhP
        var yB = g.photoY + dh - dh * 0.075f - blockH
        c.rightTextO(
            title, xR, yB + fsT / 2f,
            oPaint(
                fsT, 0xFF141412.toInt(), medium = true, serif = true,
                exifText = false, remapInk = true,
            ),
        )
        yB += fsT * 1.12f + fsT * 0.26f
        lines.forEach { line ->
            c.rightTextO(line, xR, yB + fsP / 2f, quotePaint)
            yB += lhP
        }
    }
}

/* ---------------- Assinaturas ---------------- */

/** Assinatura Manuscrita: cartão de papel creme + assinatura cursiva abaixo da foto. */
object HandSignFrame : OverlayFrame() {
    override val id = "handsign"
    override val displayName = "Assinatura Manuscrita"
    override val category = "Assinaturas"
    override val isVip = false
    override val cardWPerPhotoW = 1f / 0.89f
    override val bgColor = 0xFFF2EFE8.toInt()
    override val applyFrameBg = false
    override fun cardHPerPhotoW(photoAspect: Float): Float {
        val cardW = cardWPerPhotoW
        val pad = cardW * 0.055f
        val startPx = cardW * 40f / 430f
        val barH = cardW * 0.07f + startPx * 1.15f + cardW * 0.015f + cardW * 0.065f
        return pad + 1f / photoAspect + barH
    }
    override fun photoXPerDw() = cardWPerPhotoW * 0.055f
    override fun photoYPerDw() = cardWPerPhotoW * 0.055f

    override fun drawOverlay(c: Canvas, g: Geom, exif: ExifData, logo: LogoChoice, context: Context) {
        val dw = g.dw; val dh = g.dh
        // Logo no canto superior esquerdo da foto, cores originais.
        val lgH = dw * 0.07f
        val lgW = brandMarkWidth(logo, lgH, dw * 0.36f)
        val markH = brandMarkHeight(logo, lgH, dw * 0.36f)
        c.drawBrandMark(
            context, logo,
            g.photoX + dw * 0.05f + lgW / 2f,
            g.photoY + dh * 0.045f + markH / 2f,
            lgH, dw * 0.36f,
        )
        val auth = exif.signatureLabel ?: return
        val startPx = g.cardW * 40f / 430f
        val floorPx = max(9f, g.cardW * 13f / 430f)
        val availW = (g.cardW - g.photoX * 2) * 0.96f
        fun cursive(px: Float) = oPaintPhoto(px, 0xFF141310.toInt()).apply {
            typeface = AppFonts.typeface(FrameFont.PERMANENT_MARKER)
        }
        var px = startPx
        while (px > floorPx && cursive(px).measureText(auth) > availW) px -= 1f
        val lineMidY = g.photoY + dh + g.cardW * 0.07f + startPx * 1.15f / 2f
        c.drawTextCentered(auth, g.cardW / 2f, lineMidY, cursive(px))
    }
}

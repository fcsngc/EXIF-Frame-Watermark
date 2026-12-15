package com.flavio.exifframe.nativeapp.data.adjust

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.Shader
import com.flavio.exifframe.nativeapp.data.photo.PixelBufferPool
import com.flavio.exifframe.nativeapp.data.photo.PixelWork
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.round
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Efeitos por pixel da aba Ajustes que não cabem em ColorMatrix —
 * Vinheta, Desfoque (Total/Radial/Pincel), Gradiente linear, Nitidez
 * e Granulado — portados das receitas do app atual (`__applyGradient`,
 * `__applySelectiveBlur`, `__applySharpen`, `__applyGrain`, o
 * gradiente radial do inVig e o blur() do filtro CSS do inBlur),
 * rodando in place num bitmap mutável, na prévia e na exportação com
 * a mesma matemática (tamanhos relativos à resolução, como lá).
 */
object AdjustFxEngine {

    /**
     * Vinheta (inVig 0..80): gradiente radial do centro — transparente
     * até 35% do lado menor, preto com alfa v/100 a 75% do lado maior.
     * SRC_ATOP preserva o alfa da foto (guarda MOT-11 do atual).
     */
    fun vignetteInPlace(bitmap: Bitmap, amount: Int) {
        if (amount <= 0) return
        val w = bitmap.width.toFloat()
        val h = bitmap.height.toFloat()
        if (w <= 0f || h <= 0f) return
        val inner = min(w, h) * 0.35f
        val outer = max(w, h) * 0.75f
        val alpha = (amount.coerceIn(0, 80) / 100f * 255f).roundToInt()
        val paint = Paint().apply {
            shader = RadialGradient(
                w / 2f, h / 2f, outer,
                intArrayOf(Color.TRANSPARENT, Color.TRANSPARENT, Color.argb(alpha, 0, 0, 0)),
                floatArrayOf(0f, (inner / outer).coerceIn(0f, 1f), 1f),
                Shader.TileMode.CLAMP,
            )
            xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP)
        }
        Canvas(bitmap).drawRect(0f, 0f, w, h, paint)
    }

    /**
     * Gradiente linear (`__applyGradient`): filtro graduado preto
     * (intensidade negativa) ou branco (positiva), alfa até 0,85,
     * transição centrada em [position] (o gradP 0..1 de lá, padrão
     * 0,5 — arrastar na foto posiciona) com largura pelo degradê.
     * Ângulo em graus, como lá: 180° escurece/clareia a partir da
     * direita... o vetor (cos, sin) aponta do lado forte pro lado
     * transparente.
     */
    fun gradientInPlace(
        bitmap: Bitmap,
        intensity: Int,
        angle: Int,
        feather: Int,
        position: Float = 0.5f,
    ) {
        if (intensity == 0) return
        val w = bitmap.width.toFloat()
        val h = bitmap.height.toFloat()
        if (w <= 0f || h <= 0f) return
        val ang = angle * Math.PI / 180.0
        val ux = cos(ang).toFloat()
        val uy = sin(ang).toFloat()
        val l = (abs(w * ux) + abs(h * uy)) / 2f
        if (l < 1f) return
        val cx = w / 2f
        val cy = h / 2f
        val f = 0.04f + (feather.coerceIn(0, 100) / 100f) * 0.96f
        val pos = position.coerceIn(0f, 1f)
        val p0 = (pos - f / 2f).coerceIn(0f, 1f)
        val p1 = (pos + f / 2f).coerceIn(0f, 1f)
        val alpha = (min(0.85f, abs(intensity) / 100f * 0.85f) * 255f).roundToInt()
        val strong = if (intensity < 0) {
            Color.argb(alpha, 0, 0, 0)
        } else {
            Color.argb(alpha, 255, 255, 255)
        }
        val clear = Color.argb(0, if (intensity < 0) 0 else 255,
            if (intensity < 0) 0 else 255, if (intensity < 0) 0 else 255)
        val paint = Paint().apply {
            shader = LinearGradient(
                cx - ux * l, cy - uy * l, cx + ux * l, cy + uy * l,
                intArrayOf(strong, strong, clear, clear),
                floatArrayOf(0f, max(0.001f, p0), min(0.999f, p1), 1f),
                Shader.TileMode.CLAMP,
            )
            xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP)
        }
        Canvas(bitmap).drawRect(0f, 0f, w, h, paint)
    }

    /**
     * Nitidez (`__applySharpen`): unsharp só na luminância (Rec. 709),
     * vizinhos cruzados, k = amt/100×1,4, delta limitado a ±28, bordas
     * intactas. Lê a foto inteira antes de escrever (o halo de cada
     * linha é o pixel original, nunca o já afiado do vizinho).
     */
    fun sharpenInPlace(
        bitmap: Bitmap,
        amount: Int,
        shouldAbort: () -> Boolean = { false },
    ) {
        if (amount <= 0 || bitmap.width < 3 || bitmap.height < 3) return
        val w = bitmap.width
        val h = bitmap.height
        val k = amount.coerceIn(0, 100) / 100f * 1.4f
        // Em faixas com 1 linha de halo (vizinhos cruzados): buffers
        // de no máximo ~262 mil px por thread (~2 MB), em vez de
        // pixels+luminância da foto inteira (8 B/px ≈ 400 MB em
        // 50 MP). Mesma matemática, bordas intactas. Lotes de até 4
        // faixas calculam em paralelo e só escrevem depois do lote
        // (senão a faixa vizinha leria o halo já afiado); a última
        // linha original de cada lote é guardada pro halo do próximo.
        val threads = PixelWork.threads
        val bandHeight = max(8, MAX_BAND_PIXELS / w)
        val bands = (0 until h step bandHeight).map { top ->
            top to min(h, top + bandHeight)
        }
        var prevHaloRow: IntArray? = null
        var next = 0
        try {
        while (next < bands.size) {
            val batch = bands.subList(next, min(bands.size, next + threads))
            val results = arrayOfNulls<IntArray>(batch.size)
            val readTops = IntArray(batch.size)
            val savedRows = arrayOfNulls<IntArray>(batch.size)
            val errors = arrayOfNulls<Throwable>(batch.size)
            // Lote no executor compartilhado (sem spawn por tick);
            // o corpo abaixo é o mesmo de antes, por índice.
            val runBatch = {
                PixelWork.runTasks(batch.size, shouldAbort) { index ->
                    val (top, bottom) = batch[index]
                    // Buffers de faixa do pool (podem vir maiores:
                    // acesso sempre limitado a w*rows).
                    var pixels: IntArray? = null
                    var lum: FloatArray? = null
                    try {
                        val readTop = max(0, top - 1)
                        val readBottom = min(h, bottom + 1)
                        val rows = readBottom - readTop
                        val px = PixelBufferPool.acquireInts(w * rows)
                        pixels = px
                        synchronized(bitmap) {
                            bitmap.getPixels(px, 0, w, 0, readTop, w, rows)
                        }
                        // Halo vindo do lote anterior já escrito:
                        // restaura a linha original guardada.
                        val halo = prevHaloRow
                        if (halo != null && index == 0 && readTop == top - 1) {
                            halo.copyInto(px, 0, 0, w)
                        }
                        if (index == batch.lastIndex && bottom - 1 >= readTop) {
                            val saved = PixelBufferPool.acquireInts(w)
                            px.copyInto(
                                saved, 0,
                                (bottom - 1 - readTop) * w,
                                (bottom - readTop) * w,
                            )
                            savedRows[index] = saved
                        }
                        val lumBuf = PixelBufferPool.acquireFloats(w * rows)
                        lum = lumBuf
                        for (i in 0 until w * rows) {
                            val p = px[i]
                            lumBuf[i] = 0.2126f * (p shr 16 and 0xFF) +
                                0.7152f * (p shr 8 and 0xFF) +
                                0.0722f * (p and 0xFF)
                        }
                        for (y in max(1, top) until min(h - 1, bottom)) {
                            if (((y - top) and 31) == 0 && shouldAbort()) {
                                throw kotlinx.coroutines.CancellationException(
                                    "passada velha",
                                )
                            }
                            val row = (y - readTop) * w
                            for (x in 1 until w - 1) {
                                val i = row + x
                                val blur = (lumBuf[i - 1] + lumBuf[i + 1] +
                                    lumBuf[i - w] + lumBuf[i + w]) * 0.25f
                                val delta = ((lumBuf[i] - blur) * k)
                                    .coerceIn(-28f, 28f)
                                val p = px[i]
                                px[i] = pack(
                                    p ushr 24,
                                    (p shr 16 and 0xFF) + delta,
                                    (p shr 8 and 0xFF) + delta,
                                    (p and 0xFF) + delta,
                                )
                            }
                        }
                        results[index] = px
                        readTops[index] = readTop
                    } catch (t: Throwable) {
                        errors[index] = t
                    } finally {
                        PixelBufferPool.releaseFloats(lum)
                        // pixels só volta aqui se não foi entregue
                        // em results (quem escreve devolve depois).
                        if (results[index] !== pixels) {
                            PixelBufferPool.releaseInts(pixels)
                        }
                    }
                }
            }
            try {
                runBatch()
            } catch (t: Throwable) {
                // Erro/abort do lote: devolve buffers entregues e a
                // linha guardada antes de propagar (sem vazar pool).
                results.forEach { PixelBufferPool.releaseInts(it) }
                savedRows.forEach { PixelBufferPool.releaseInts(it) }
                throw t
            }
            var batchOk = false
            try {
                errors.firstOrNull { it != null }?.let { throw it }
                batch.forEachIndexed { index, (top, bottom) ->
                    val pixels = results[index] ?: return@forEachIndexed
                    val writeTop = max(1, top)
                    val writeBottom = min(h - 1, bottom)
                    if (writeBottom > writeTop) {
                        synchronized(bitmap) {
                            bitmap.setPixels(
                                pixels, (writeTop - readTops[index]) * w, w,
                                0, writeTop, w, writeBottom - writeTop,
                            )
                        }
                    }
                }
                batchOk = true
            } finally {
                results.forEach { PixelBufferPool.releaseInts(it) }
                // A linha guardada da última faixa vira o halo do
                // próximo lote (posse transferida, sem devolver);
                // em erro, todas voltam pro pool.
                savedRows.forEachIndexed { index, row ->
                    if (!batchOk || index != batch.lastIndex) {
                        PixelBufferPool.releaseInts(row)
                    }
                }
            }
            PixelBufferPool.releaseInts(prevHaloRow)
            prevHaloRow = savedRows[batch.lastIndex]
            next += threads
        }
        } finally {
            PixelBufferPool.releaseInts(prevHaloRow)
        }
    }

    /**
     * Granulado procedural (`__applyGrain`): ruído monocromático por
     * hash inteiro das coordenadas, amplitude ±44 a 100, célula pelo
     * Tamanho (referência 1400 px de largura — mesmo tamanho relativo
     * na prévia e na exportação) e mistura fino/grosso pela
     * Rugosidade. Seed determinístico por (foto, Quantidade, Tamanho,
     * Rugosidade), como lá (`__imgToken|grain|amt|size|rough`): o
     * [photoToken] é a identidade estável da foto (Uri), então a
     * mesma foto com a mesma receita tem o mesmo grão em todo quadro,
     * na prévia e na exportação, e fotos diferentes não repetem o
     * mesmo padrão. A matemática roda em Double, como o JS de lá
     * (Float perdia bits do hash e da célula), e a quantização por
     * canal imita o Uint8ClampedArray de lá (clamp 0..255 e
     * arredondamento com empate pro par).
     */
    fun grainInPlace(
        bitmap: Bitmap,
        amount: Int,
        size: Int,
        roughness: Int,
        photoToken: String = "",
        fastPreview: Boolean = false,
        shouldAbort: () -> Boolean = { false },
    ) {
        if (amount <= 0) return
        val w = bitmap.width
        val h = bitmap.height
        if (w <= 0 || h <= 0) return
        val amt = amount.coerceIn(0, 100)
        val sizeC = size.coerceIn(0, 100)
        val roughC = roughness.coerceIn(0, 100)
        val cell = max(1.0, (1.2 + (sizeC / 100.0) * 4.8) * (w / 1400.0))
        val rf = roughC / 100.0
        val amp = (amt / 100.0) * 44.0
        val seed = grainHash("$photoToken|grain|$amt|$sizeC|$roughC")
        val s2 = seed xor 0x85EBCA6B.toInt()
        runBands(h, w, shouldAbort) { top, bottom ->
            val rows = bottom - top
            val pixels = PixelBufferPool.acquireInts(w * rows)
            try {
            synchronized(bitmap) {
                bitmap.getPixels(pixels, 0, w, 0, top, w, rows)
            }
            // Lattice grosso pré-computado por faixa: antes eram 4
            // hash2 Double por PIXEL pros cantos da célula (a mesma
            // célula repetida em dezenas de pixels). Agora cada
            // ponto do lattice é hasheado uma vez por faixa — mesma
            // matemática exata na exportação; na prévia rápida o
            // mesmo desenho em Float (diferença < 1 nível).
            val gridX0 = 0
            val gridY0 = kotlin.math.floor(top / cell).toInt()
            val gridW = kotlin.math.floor((w - 1) / cell).toInt() + 2 - gridX0
            val gridH = kotlin.math.floor((bottom - 1) / cell).toInt() + 2 - gridY0
            if (fastPreview) {
                val cellF = cell.toFloat()
                val rfF = rf.toFloat()
                val ampF = amp.toFloat()
                val lattice = FloatArray(gridW * gridH)
                for (gy in 0 until gridH) {
                    for (gx in 0 until gridW) {
                        lattice[gy * gridW + gx] =
                            hash2Float(gridX0 + gx, gridY0 + gy, seed)
                    }
                }
                val fineSeed = seed xor 0x9E3779B9.toInt()
                for (y in top until bottom) {
                    if (((y - top) and 31) == 0 && shouldAbort()) {
                        throw kotlinx.coroutines.CancellationException(
                            "passada velha",
                        )
                    }
                    val gy = y / cellF
                    val iy = kotlin.math.floor(gy).toInt()
                    val fy = gy - iy
                    val sy = fy * fy * (3f - 2f * fy)
                    val row = (y - top) * w
                    val latRow = (iy - gridY0) * gridW
                    for (x in 0 until w) {
                        val gx = x / cellF
                        val ix = kotlin.math.floor(gx).toInt()
                        val fx = gx - ix
                        val sx = fx * fx * (3f - 2f * fx)
                        val l00 = lattice[latRow + ix]
                        val l10 = lattice[latRow + ix + 1]
                        val l01 = lattice[latRow + gridW + ix]
                        val l11 = lattice[latRow + gridW + ix + 1]
                        val topV = l00 + (l10 - l00) * sx
                        val botV = l01 + (l11 - l01) * sx
                        val coarse = topV + (botV - topV) * sy
                        val fine = hash2Float(x, y, fineSeed)
                        val v = coarse * rfF + fine * (1f - rfF)
                        val g = (v + hash2Float(x + 7919, y + 104729, s2) - 1f) * ampF
                        val px = pixels[row + x]
                        pixels[row + x] = (px and 0xFF000000.toInt()) or
                            (clampRoundF((px shr 16 and 0xFF) + g) shl 16) or
                            (clampRoundF((px shr 8 and 0xFF) + g) shl 8) or
                            clampRoundF((px and 0xFF) + g)
                    }
                }
            } else {
                val lattice = DoubleArray(gridW * gridH)
                for (gy in 0 until gridH) {
                    for (gx in 0 until gridW) {
                        lattice[gy * gridW + gx] =
                            hash2(gridX0 + gx, gridY0 + gy, seed)
                    }
                }
                val fineSeed = seed xor 0x9E3779B9.toInt()
                for (y in top until bottom) {
                    if (((y - top) and 31) == 0 && shouldAbort()) {
                        throw kotlinx.coroutines.CancellationException(
                            "passada velha",
                        )
                    }
                    val gy = y / cell
                    val iy = kotlin.math.floor(gy).toInt()
                    val fy = gy - iy
                    val sy = smooth(fy)
                    val row = (y - top) * w
                    val latRow = (iy - gridY0) * gridW
                    for (x in 0 until w) {
                        val gx = x / cell
                        val ix = kotlin.math.floor(gx).toInt()
                        val fx = gx - ix
                        val sx = smooth(fx)
                        val l00 = lattice[latRow + ix]
                        val l10 = lattice[latRow + ix + 1]
                        val l01 = lattice[latRow + gridW + ix]
                        val l11 = lattice[latRow + gridW + ix + 1]
                        val topV = l00 + (l10 - l00) * sx
                        val botV = l01 + (l11 - l01) * sx
                        val coarse = topV + (botV - topV) * sy
                        val fine = hash2(x, y, fineSeed)
                        val v = coarse * rf + fine * (1.0 - rf)
                        val g = (v + hash2(x + 7919, y + 104729, s2) - 1.0) * amp
                        val px = pixels[row + x]
                        pixels[row + x] = (px and 0xFF000000.toInt()) or
                            (clampRound((px shr 16 and 0xFF) + g) shl 16) or
                            (clampRound((px shr 8 and 0xFF) + g) shl 8) or
                            clampRound((px and 0xFF) + g)
                    }
                }
            }
            synchronized(bitmap) {
                bitmap.setPixels(pixels, 0, w, 0, top, w, rows)
            }
            } finally {
                PixelBufferPool.releaseInts(pixels)
            }
        }
    }

    /**
     * Desfoque total (inBlur 0..4): o blur() do filtro CSS de lá,
     * raio escalado pela largura com referência de 1400 px (MOT-05:
     * px = valor × dw/1400), pra prévia e exportação desfocarem o
     * mesmo tanto relativo. Roda na base, logo depois da matriz e
     * antes de vinheta/Realçar/Cor Pro, como o filtro CSS de lá.
     * [totalBlur] vem ×10 (0..40).
     */
    fun totalBlurInPlace(
        bitmap: Bitmap,
        totalBlur: Int,
        shouldAbort: () -> Boolean = { false },
    ) {
        if (totalBlur <= 0) return
        val px = (totalBlur.coerceIn(0, 40) / 10f) * (bitmap.width / 1400f)
        if (px < 0.2f) return
        val blurred = blurredSmall(bitmap, px, shouldAbort)
        // Desenha ampliando do reduzido (bilinear soma suavidade):
        // sem materializar cópia desfocada em tamanho cheio.
        Canvas(bitmap).drawBitmap(
            blurred,
            android.graphics.Rect(0, 0, blurred.width, blurred.height),
            android.graphics.Rect(0, 0, bitmap.width, bitmap.height),
            Paint().apply { isFilterBitmap = true },
        )
        blurred.recycle()
    }

    /**
     * Desfoque seletivo (`__applySelectiveBlur`): cópia desfocada com
     * raio px = max(1, selBlur × dw/1100) composta sobre a foto só
     * onde a máscara NÃO marca nítido (invertido: só onde marca).
     * Máscara radial: gradiente do centro (radX, radY), raio
     * radR × lado menor, miolo nítido até r×(1-soft) com
     * soft = 0,15 + suavidade/100×0,85, caindo linear até 0 na borda
     * — o createRadialGradient de lá, calculado por pixel. Máscara
     * do pincel: traços rasterizados num alfa de no máximo 512 px de
     * largura (o canvas de máscara de lá vai até 1100; aqui 512 basta
     * porque a transição ainda é suavizada), com blur de
     * featherPx = suavidade/100 × lado menor × 0,06 sobre a máscara,
     * como lá, e amostragem bilinear na composição. Sem máscara
     * pintada o Pincel é no-op, como lá (__maskHas).
     */
    fun selectiveBlurInPlace(
        bitmap: Bitmap,
        adjustments: Adjustments,
        shouldAbort: () -> Boolean = { false },
    ) {
        if (!adjustments.hasSelectiveBlur) return
        val dw = bitmap.width
        val dh = bitmap.height
        if (dw <= 0 || dh <= 0) return
        val px = max(1f, adjustments.selBlur * (dw / 1100f))
        // Desfocada reduzida (teto ~1600 px no lado maior) amostrada
        // bilinear na composição — sem cópia cheia de 50 MP ao lado
        // do bitmap de trabalho. Em foto pequena ela é tamanho
        // cheio e a amostragem cai no pixel exato.
        val blurredBitmap = blurredSmall(bitmap, px, shouldAbort)
        val bw = blurredBitmap.width
        val bh = blurredBitmap.height
        // Do pool (leitura concorrente das faixas, devolvido no
        // fim): getPixels preenche bw*bh antes de qualquer leitura.
        val blurred = PixelBufferPool.acquireInts(bw * bh)
        blurredBitmap.getPixels(blurred, 0, bw, 0, 0, bw, bh)
        blurredBitmap.recycle()
        fun sampleBlurred(x: Int, y: Int): Int {
            val fx = ((x + 0.5f) * bw / dw - 0.5f).coerceIn(0f, bw - 1f)
            val fy = ((y + 0.5f) * bh / dh - 0.5f).coerceIn(0f, bh - 1f)
            val x0 = fx.toInt()
            val y0 = fy.toInt()
            val x1 = min(bw - 1, x0 + 1)
            val y1 = min(bh - 1, y0 + 1)
            val tx = fx - x0
            val ty = fy - y0
            val c00 = blurred[y0 * bw + x0]
            val c10 = blurred[y0 * bw + x1]
            val c01 = blurred[y1 * bw + x0]
            val c11 = blurred[y1 * bw + x1]
            return pack(
                bilinearChannel(c00, c10, c01, c11, 24, tx, ty).roundToInt(),
                bilinearChannel(c00, c10, c01, c11, 16, tx, ty),
                bilinearChannel(c00, c10, c01, c11, 8, tx, ty),
                bilinearChannel(c00, c10, c01, c11, 0, tx, ty),
            )
        }
        val mask = try {
            if (adjustments.blurMode == BlurMode.BRUSH) {
                brushMaskAlpha(adjustments, dw, dh)
            } else {
                null
            }
        } catch (t: Throwable) {
            PixelBufferPool.releaseInts(blurred)
            throw t
        }
        val cx = adjustments.radX * dw
        val cy = adjustments.radY * dh
        val r = adjustments.radR * min(dw, dh)
        val soft = 0.15f + (adjustments.selFeather.coerceIn(0, 100) / 100f) * 0.85f
        val inner = max(0f, r * (1f - soft))
        val span = max(1f, r - inner)
        val invert = adjustments.selInvert
        try {
        runBands(dh, dw, shouldAbort) { top, bottom ->
            val rows = bottom - top
            val orig = PixelBufferPool.acquireInts(dw * rows)
            try {
            synchronized(bitmap) {
                bitmap.getPixels(orig, 0, dw, 0, top, dw, rows)
            }
            for (y in top until bottom) {
                val row = (y - top) * dw
                for (x in 0 until dw) {
                    var sharp = if (mask != null) {
                        mask.sample(x.toFloat() / dw, y.toFloat() / dh)
                    } else {
                        val dx = x - cx
                        val dy = y - cy
                        val d = sqrt(dx * dx + dy * dy)
                        ((r - d) / span).coerceIn(0f, 1f)
                    }
                    if (invert) sharp = 1f - sharp
                    if (sharp >= 0.999f) continue
                    val i = row + x
                    val o = orig[i]
                    val b = sampleBlurred(x, y)
                    if (sharp <= 0.001f) {
                        orig[i] = b
                    } else {
                        val keep = sharp
                        val take = 1f - sharp
                        orig[i] = pack(
                            (o ushr 24),
                            (o shr 16 and 0xFF) * keep + (b shr 16 and 0xFF) * take,
                            (o shr 8 and 0xFF) * keep + (b shr 8 and 0xFF) * take,
                            (o and 0xFF) * keep + (b and 0xFF) * take,
                        )
                    }
                }
            }
            synchronized(bitmap) {
                bitmap.setPixels(orig, 0, dw, 0, top, dw, rows)
            }
            } finally {
                PixelBufferPool.releaseInts(orig)
            }
        }
        } finally {
            PixelBufferPool.releaseInts(blurred)
            PixelBufferPool.releaseFloats(mask?.alpha)
        }
    }

    /** Alfa da máscara do pincel (0..1 por texel) com amostragem bilinear. */
    private class MaskAlpha(val width: Int, val height: Int, val alpha: FloatArray) {
        fun sample(u: Float, v: Float): Float {
            val x = (u * width - 0.5f).coerceIn(0f, width - 1f)
            val y = (v * height - 0.5f).coerceIn(0f, height - 1f)
            val x0 = x.toInt()
            val y0 = y.toInt()
            val x1 = min(width - 1, x0 + 1)
            val y1 = min(height - 1, y0 + 1)
            val fx = x - x0
            val fy = y - y0
            val top = alpha[y0 * width + x0] * (1f - fx) +
                alpha[y0 * width + x1] * fx
            val bottom = alpha[y1 * width + x0] * (1f - fx) +
                alpha[y1 * width + x1] * fx
            return top * (1f - fy) + bottom * fy
        }
    }

    /**
     * Rasteriza os traços do pincel: "Manter nítido" pinta alfa,
     * "Desfocar" apaga (CLEAR), pontos consecutivos do mesmo tipo
     * ligados por linha de largura 2×raio com pontas redondas — o
     * paintAt de lá. Depois suaviza o alfa com box blur de raio
     * featherPx (escalado pra resolução da máscara).
     */
    private fun brushMaskAlpha(
        adjustments: Adjustments,
        dw: Int,
        dh: Int,
    ): MaskAlpha {
        // Teto 512×512 nos dois lados (foto muito alta gerava
        // máscara de 512×5120: bitmap+pixels+alfa ≈ 40 MB).
        val maskScale = min(1f, min(512f / dw, 512f / dh))
        val mw = max(16, (dw * maskScale).roundToInt())
        val mh = max(16, (dh * maskScale).roundToInt())
        val maskBitmap = Bitmap.createBitmap(mw, mh, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(maskBitmap)
        val paint = Paint().apply {
            color = Color.WHITE
            isAntiAlias = true
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        var prev: BrushPoint? = null
        for (point in adjustments.brushStrokes) {
            paint.xfermode = if (point.erase) {
                PorterDuffXfermode(PorterDuff.Mode.CLEAR)
            } else {
                null
            }
            val x = point.x * mw
            val y = point.y * mh
            val rad = max(1f, point.radius * mw)
            canvas.drawCircle(x, y, rad, paint)
            val p = prev
            if (p != null && p.erase == point.erase) {
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = rad * 2f
                canvas.drawLine(p.x * mw, p.y * mh, x, y, paint)
                paint.style = Paint.Style.FILL
            }
            prev = point
        }
        val pixels = PixelBufferPool.acquireInts(mw * mh)
        maskBitmap.getPixels(pixels, 0, mw, 0, 0, mw, mh)
        maskBitmap.recycle()
        // Alfa do pool (quem chama devolve depois da composição);
        // todas as mw*mh entradas são escritas aqui.
        var alpha = PixelBufferPool.acquireFloats(mw * mh)
        for (i in 0 until mw * mh) alpha[i] = (pixels[i] ushr 24) / 255f
        PixelBufferPool.releaseInts(pixels)
        val featherPx = (adjustments.selFeather.coerceIn(0, 100) / 100f) *
            min(dw, dh) * 0.06f * (mw.toFloat() / dw)
        if (featherPx >= 0.5f) {
            alpha = boxBlurAlpha(alpha, mw, mh, featherPx.roundToInt())
        }
        return MaskAlpha(mw, mh, alpha)
    }

    /**
     * Cópia desfocada de [src] com raio [radiusPx] (sigma ≈ raio):
     * box blur separável de 3 passadas (aproxima o gaussiano do
     * blur() CSS). Raio grande roda reduzido — reduz por
     * k ≈ raio/6, borra lá e quem chama amplia/amostra bilinear,
     * que soma suavidade.
     *
     * Teto de memória: foto acima de ~2,5 MP reduz sempre até o
     * lado maior ≤ ~1600 px, mesmo com raio pequeno (antes raio
     * pequeno em 50 MP = cópia cheia + 2 IntArray cheios ≈ 600 MB).
     * O raio no reduzido é radiusPx/k (mínimo 1) e a ampliação
     * bilinear completa o desfoque — em foto gigante com desfoque
     * mínimo o resultado pode ficar um pouco mais suave que o
     * cálculo em tamanho cheio; na prévia (≤2048 px) e em foto
     * pequena nada muda. Retorna bitmap possivelmente menor que
     * [src], representando o quadro inteiro.
     */
    private fun blurredSmall(
        src: Bitmap,
        radiusPx: Float,
        shouldAbort: () -> Boolean = { false },
    ): Bitmap {
        val w = src.width
        val h = src.height
        var k = max(1, (radiusPx / 6f).roundToInt())
        if (w.toLong() * h > 2_500_000L) {
            val kCap = (max(w, h) + 1599) / 1600
            k = max(k, kCap)
        }
        if (k == 1) {
            val copy = src.copy(Bitmap.Config.ARGB_8888, true)
            boxBlurInPlace(copy, radiusPx.roundToInt().coerceAtLeast(1), shouldAbort)
            return copy
        }
        val sw = max(8, w / k)
        val sh = max(8, h / k)
        val small = Bitmap.createScaledBitmap(src, sw, sh, true)
        val smallCopy = if (small.isMutable) {
            small
        } else {
            val c = small.copy(Bitmap.Config.ARGB_8888, true)
            small.recycle()
            c
        }
        boxBlurInPlace(
            smallCopy,
            (radiusPx / k).roundToInt().coerceAtLeast(1),
            shouldAbort,
        )
        return smallCopy
    }

    /**
     * Box blur separável in place, 3 passadas (horizontal+vertical
     * por passada), janela deslizante com bordas clampadas (sem
     * escurecer as bordas), canais ARGB somados separados. Passadas
     * Só roda em bitmap ≤ ~2,5 MP (ver [blurredSmall]): os dois
     * IntArray cheios ficam ≤ ~20 MB e vêm do [PixelBufferPool]
     * (src/tmp reaproveitados entre passadas/ticks em vez de
     * realocar 2×w×h a cada tick; acima do teto de retenção do
     * pool, o release só descarta). Passadas em faixas via
     * [runBands]: a horizontal é por linha;
     * a vertical lê a fonte inteira (só leitura) e escreve a faixa.
     */
    private fun boxBlurInPlace(
        bitmap: Bitmap,
        radius: Int,
        shouldAbort: () -> Boolean = { false },
    ) {
        if (radius < 1) return
        val w = bitmap.width
        val h = bitmap.height
        val src = PixelBufferPool.acquireInts(w * h)
        val tmp = PixelBufferPool.acquireInts(w * h)
        try {
            bitmap.getPixels(src, 0, w, 0, 0, w, h)
            var from = src
            var to = tmp
            repeat(3) {
                boxBlurHorizontal(from, to, w, h, radius, shouldAbort)
                boxBlurVertical(to, from, w, h, radius, shouldAbort)
            }
            bitmap.setPixels(from, 0, w, 0, 0, w, h)
        } finally {
            PixelBufferPool.releaseInts(src)
            PixelBufferPool.releaseInts(tmp)
        }
    }

    private fun boxBlurHorizontal(
        from: IntArray,
        to: IntArray,
        w: Int,
        h: Int,
        radius: Int,
        shouldAbort: () -> Boolean = { false },
    ) {
        val window = radius * 2 + 1
        runBands(h, w, shouldAbort) { top, bottom ->
            for (y in top until bottom) {
                val row = y * w
                var sa = 0; var sr = 0; var sg = 0; var sb = 0
                for (i in -radius..radius) {
                    val p = from[row + i.coerceIn(0, w - 1)]
                    sa += p ushr 24; sr += p shr 16 and 0xFF
                    sg += p shr 8 and 0xFF; sb += p and 0xFF
                }
                for (x in 0 until w) {
                    to[row + x] = (sa / window shl 24) or
                        (sr / window shl 16) or (sg / window shl 8) or
                        (sb / window)
                    val outP = from[row + (x - radius).coerceIn(0, w - 1)]
                    val inP = from[row + (x + radius + 1).coerceIn(0, w - 1)]
                    sa += (inP ushr 24) - (outP ushr 24)
                    sr += (inP shr 16 and 0xFF) - (outP shr 16 and 0xFF)
                    sg += (inP shr 8 and 0xFF) - (outP shr 8 and 0xFF)
                    sb += (inP and 0xFF) - (outP and 0xFF)
                }
            }
        }
    }

    private fun boxBlurVertical(
        from: IntArray,
        to: IntArray,
        w: Int,
        h: Int,
        radius: Int,
        shouldAbort: () -> Boolean = { false },
    ) {
        val window = radius * 2 + 1
        runBands(h, w, shouldAbort) { top, bottom ->
            // Somas por coluna da janela inicial da faixa (do pool,
            // zeradas: são acumuladores).
            val sa = PixelBufferPool.acquireInts(w)
            val sr = PixelBufferPool.acquireInts(w)
            val sg = PixelBufferPool.acquireInts(w)
            val sb = PixelBufferPool.acquireInts(w)
            sa.fill(0, 0, w); sr.fill(0, 0, w)
            sg.fill(0, 0, w); sb.fill(0, 0, w)
            try {
            for (i in -radius..radius) {
                val row = (top + i).coerceIn(0, h - 1) * w
                for (x in 0 until w) {
                    val p = from[row + x]
                    sa[x] += p ushr 24; sr[x] += p shr 16 and 0xFF
                    sg[x] += p shr 8 and 0xFF; sb[x] += p and 0xFF
                }
            }
            for (y in top until bottom) {
                val row = y * w
                for (x in 0 until w) {
                    to[row + x] = (sa[x] / window shl 24) or
                        (sr[x] / window shl 16) or (sg[x] / window shl 8) or
                        (sb[x] / window)
                }
                val outRow = (y - radius).coerceIn(0, h - 1) * w
                val inRow = (y + radius + 1).coerceIn(0, h - 1) * w
                for (x in 0 until w) {
                    val outP = from[outRow + x]
                    val inP = from[inRow + x]
                    sa[x] += (inP ushr 24) - (outP ushr 24)
                    sr[x] += (inP shr 16 and 0xFF) - (outP shr 16 and 0xFF)
                    sg[x] += (inP shr 8 and 0xFF) - (outP shr 8 and 0xFF)
                    sb[x] += (inP and 0xFF) - (outP and 0xFF)
                }
            }
            } finally {
                PixelBufferPool.releaseInts(sa)
                PixelBufferPool.releaseInts(sr)
                PixelBufferPool.releaseInts(sg)
                PixelBufferPool.releaseInts(sb)
            }
        }
    }

    /** Box blur de um canal alfa (máscara do pincel), 2 passadas. */
    private fun boxBlurAlpha(
        alpha: FloatArray,
        w: Int,
        h: Int,
        radius: Int,
    ): FloatArray {
        if (radius < 1) return alpha
        var from = alpha
        // Rascunho do pool: cada passada escreve w*h antes de ler.
        var to = PixelBufferPool.acquireFloats(w * h)
        val window = radius * 2 + 1
        repeat(2) {
            for (y in 0 until h) {
                val row = y * w
                var sum = 0f
                for (i in -radius..radius) {
                    sum += from[row + i.coerceIn(0, w - 1)]
                }
                for (x in 0 until w) {
                    to[row + x] = sum / window
                    sum += from[row + (x + radius + 1).coerceIn(0, w - 1)] -
                        from[row + (x - radius).coerceIn(0, w - 1)]
                }
            }
            val swap = from; from = to; to = swap
            for (x in 0 until w) {
                var sum = 0f
                for (i in -radius..radius) {
                    sum += from[i.coerceIn(0, h - 1) * w + x]
                }
                for (y in 0 until h) {
                    to[y * w + x] = sum / window
                    sum += from[(y + radius + 1).coerceIn(0, h - 1) * w + x] -
                        from[(y - radius).coerceIn(0, h - 1) * w + x]
                }
            }
            val swap2 = from; from = to; to = swap2
        }
        // `to` é o rascunho que não virou resultado: volta pro
        // pool. O resultado (`from`) continua de quem chamou.
        PixelBufferPool.releaseFloats(to)
        return from
    }

    /**
     * Faixas de linhas em paralelo (até 4 threads por vez, como a
     * Cor Pro). Teto de [MAX_BAND_PIXELS] por faixa: buffer de
     * ~1 MB por IntArray/thread mesmo em foto de 50 MP — antes a
     * faixa era altura/16 sem teto e TODAS as faixas rodavam ao
     * mesmo tempo (16 threads com buffer cheio da faixa).
     */
    private fun runBands(
        height: Int,
        width: Int,
        shouldAbort: () -> Boolean = { false },
        block: (top: Int, bottom: Int) -> Unit,
    ) {
        val threads = PixelWork.threads
        if (threads == 1 || height < 64) {
            if (shouldAbort()) {
                throw kotlinx.coroutines.CancellationException("passada velha")
            }
            block(0, height)
            return
        }
        val maxBandRows = max(8, MAX_BAND_PIXELS / max(1, width))
        val bandHeight = min(
            maxBandRows,
            max(32, (height + threads * 4 - 1) / (threads * 4)),
        )
        val bands = (0 until height step bandHeight).map { top ->
            top to min(height, top + bandHeight)
        }
        // Executor compartilhado: sem spawn de Thread por passada e
        // faixa velha ainda na fila nem começa (latest-wins).
        PixelWork.runTasks(bands.size, shouldAbort) { index ->
            val (top, bottom) = bands[index]
            block(top, bottom)
        }
    }

    /** Teto de pixels por faixa (IntArray de ~1 MB por thread). */
    private const val MAX_BAND_PIXELS = 262_144

    private fun bilinearChannel(
        c00: Int, c10: Int, c01: Int, c11: Int,
        shift: Int, tx: Float, ty: Float,
    ): Float {
        val topV = (c00 shr shift and 0xFF) * (1f - tx) +
            (c10 shr shift and 0xFF) * tx
        val botV = (c01 shr shift and 0xFF) * (1f - tx) +
            (c11 shr shift and 0xFF) * tx
        return topV * (1f - ty) + botV * ty
    }

    private fun pack(alpha: Int, r: Float, g: Float, b: Float): Int =
        (alpha shl 24) or
            (r.roundToInt().coerceIn(0, 255) shl 16) or
            (g.roundToInt().coerceIn(0, 255) shl 8) or
            b.roundToInt().coerceIn(0, 255)

    /** FNV-1a de 32 bits, o `__grainHash` do atual. */
    private fun grainHash(s: String): Int {
        var hash = 2166136261L.toInt()
        for (ch in s) {
            hash = hash xor ch.code
            hash *= 16777619
        }
        return hash
    }

    /** Hash 2D inteiro do atual (`__grainHash2`), resultado em 0..1. */
    private fun hash2(ix: Int, iy: Int, seed: Int): Double {
        var hash = seed
        hash = (hash xor (ix * 374761393)) * 668265263
        hash = (hash xor (iy * 2246822519L.toInt())) * 3266489917L.toInt()
        hash = hash xor (hash ushr 13)
        hash *= 1274126177
        hash = hash xor (hash ushr 16)
        return (hash.toLong() and 0xFFFFFFFFL) / 4294967296.0
    }

    private fun smooth(t: Double): Double = t * t * (3.0 - 2.0 * t)

    /** Mesmo hash inteiro do [hash2], resultado Float (prévia rápida). */
    private fun hash2Float(ix: Int, iy: Int, seed: Int): Float {
        var hash = seed
        hash = (hash xor (ix * 374761393)) * 668265263
        hash = (hash xor (iy * 2246822519L.toInt())) * 3266489917L.toInt()
        hash = hash xor (hash ushr 13)
        hash *= 1274126177
        hash = hash xor (hash ushr 16)
        return (hash.toLong() and 0xFFFFFFFFL).toFloat() / 4294967296f
    }

    private fun clampRoundF(v: Float): Int =
        round(v.coerceIn(0f, 255f).toDouble()).toInt()

    /**
     * Quantização do Uint8ClampedArray do atual: clamp 0..255 e
     * arredondamento pro inteiro mais próximo, empate pro par
     * (`round` do Kotlin), não o empate pra cima do `roundToInt`.
     */
    private fun clampRound(v: Double): Int =
        round(v.coerceIn(0.0, 255.0)).toInt()
}

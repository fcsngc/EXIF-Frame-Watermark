package com.flavio.exifframe.nativeapp.data.adjust

import android.graphics.Bitmap
import com.flavio.exifframe.nativeapp.data.photo.PixelBufferPool
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Realçar clássico (sem IA), porta simplificada do motor do app atual
 * (v105): estado on/off com intensidade k (0–100, padrão 55 ao ligar),
 * não cumulativo — reaplicar sobre a mesma base dá o mesmo resultado.
 * Passos, todos multiplicados por k: (1) denoise leve só de cor
 * (borra Cb/Cr, nunca a luminância); (2) auto-níveis sobre a
 * luminância (corte 0,5% nas pontas, movimento limitado a ~8%);
 * (3) curva S suave; (4) vibrance; (5) clareza (unsharp de raio
 * grande, só luminância); (6) nitidez (unsharp de raio pequeno).
 * Raios como fração do lado maior — prévia e exportação têm o mesmo
 * raio relativo. Roda in place num bitmap mutável, antes da Cor Pro.
 *
 * Memória (celular fraco): NÃO aloca mais buffers da foto inteira
 * (eram pixels + 4 FloatArray = 20 B/px ≈ 1 GB numa foto de 50 MP,
 * OOM garantido e exportação repetida amostrada). Processa em tiles
 * com halo = rDen+rCla+rShp ao redor do núcleo — cada blur lê só
 * dentro do halo, então o núcleo sai idêntico ao cálculo inteiro.
 * Teto por classe de memória do aparelho ([maxTilePixels], vindo
 * do PhotoPipeline): aparelho fraco/low-RAM mantém ~1,6 MP
 * (buffers ≤ ~32 MB, a proteção da v0.24); classes maiores sobem
 * pra ~3,2/4,8 MP (buffers ~64/96 MB), com núcleo maior e menos
 * halo recalculado por pixel — a recuperação de velocidade sem
 * voltar ao buffer inteiro. Mais as faixas originais de halo
 * guardadas (2×w×halo + esquerda; ~13 MB numa foto de 50 MP) em
 * qualquer resolução.
 *
 * O histograma dos auto-níveis é global, mas NÃO precisa da
 * passada de denoise que existia antes: o denoise de cor preserva
 * a luminância por construção (Cb/Cr borrados, Y intacto — os
 * coeficientes de reconstrução somam zero em Y), então o
 * histograma sai dos pixels originais numa leitura só dos núcleos
 * (sem blur nenhum; só o clamp 0–255 da reconstrução mexia em Y
 * de pixel saturado, diferença desprezível no corte de 0,5%).
 * Prévia e exportação usam o mesmo caminho.
 */
object EnhanceEngine {

    /** Teto padrão (aparelho fraco): tile expandido ~1,6 MP. */
    private const val MAX_TILE_PIXELS = 1_600_000

    fun processInPlace(
        bitmap: Bitmap,
        k: Int,
        maxTilePixels: Int = MAX_TILE_PIXELS,
        shouldAbort: () -> Boolean = { false },
    ) {
        if (k <= 0) return
        val w = bitmap.width
        val h = bitmap.height
        if (w == 0 || h == 0) return
        val k01 = k.coerceIn(0, 100) / 100f
        val maxSide = max(w, h)
        val rDen = max(1, (0.0025f * maxSide).roundToInt())
        val rCla = max(2, (0.02f * maxSide).roundToInt())
        val rShp = max(1, (0.0012f * maxSide).roundToInt())
        val halo = rDen + rCla + rShp

        // Núcleo do tile cresce com o teto da classe de memória
        // (menos halo recalculado) e encolhe se o halo (foto
        // gigante/panorâmica) empurrar o expandido acima do teto.
        val tileCap = maxTilePixels.coerceAtLeast(MAX_TILE_PIXELS)
        var coreW = min(w, if (tileCap >= 4_800_000) 3072 else if (tileCap >= 3_200_000) 2048 else 1536)
        var coreH = min(h, if (tileCap >= 4_800_000) 768 else if (tileCap >= 3_200_000) 512 else 384)
        while ((coreW + 2L * halo) * (coreH + 2L * halo) > tileCap &&
            (coreW > 128 || coreH > 64)
        ) {
            if (coreW >= coreH && coreW > 128) {
                coreW = max(128, coreW / 2)
            } else if (coreH > 64) {
                coreH = max(64, coreH / 2)
            } else {
                break
            }
        }
        // Núcleo pelo menos do tamanho do halo (quando há tile
        // vizinho): a montagem da passada 2 guarda as faixas
        // originais de topo/esquerda assumindo isso. Em panorâmica
        // extrema o tile pode passar um pouco do teto — raro e
        // ainda ordens de magnitude abaixo do buffer inteiro.
        if (w > coreW && coreW < halo) coreW = min(w, halo)
        if (h > coreH && coreH < halo) coreH = min(h, halo)
        val maxExpW = min(w, coreW + 2 * halo)
        val maxExpH = min(h, coreH + 2 * halo)
        val bufSize = maxExpW * maxExpH
        // Buffers do pool (podem vir maiores que bufSize: todo o
        // acesso abaixo é limitado a expW*expH/n, nunca a
        // array.size; e cada buffer é escrito antes de lido, então
        // o conteúdo sujo não importa). Na exportação o tile pode
        // passar do teto de retenção do pool — aí o release só
        // descarta, como a alocação de antes.
        val pixels = PixelBufferPool.acquireInts(bufSize)
        val a = PixelBufferPool.acquireFloats(bufSize)
        val b = PixelBufferPool.acquireFloats(bufSize)
        val c = PixelBufferPool.acquireFloats(bufSize)
        val d = PixelBufferPool.acquireFloats(bufSize)
        var histBuffer: IntArray? = null
        var lutBuffer: IntArray? = null
        var savedTop: IntArray? = null
        var nextTop: IntArray? = null
        var savedLeft: IntArray? = null
        try {

            fun lum(p: Int): Float {
                val r = p shr 16 and 0xFF
                val g = p shr 8 and 0xFF
                val bl = p and 0xFF
                return r * 0.299f + g * 0.587f + bl * 0.114f
            }

            // (1) Denoise só de cor num tile expandido: Cb=B-Y, Cr=R-Y
            // borrados e misturados. n = expW*expH (buffers são maiores).
            fun denoiseTile(expW: Int, expH: Int) {
                val n = expW * expH
                val denMix = 0.75f * k01
                // Y uma vez só (em c); Cb cru em a, Cr cru em d. Os
                // blurs devolvem Cb/Cr borrados em a/d e a mistura com
                // o cru é refeita no fechamento a partir do pixel
                // original — mesmo resultado, duas passadas a menos e
                // sem recalcular luminância três vezes por pixel.
                for (i in 0 until n) {
                    val p = pixels[i]
                    val y = lum(p)
                    c[i] = y
                    a[i] = (p and 0xFF) - y
                    d[i] = (p shr 16 and 0xFF) - y
                }
                blurH(a, b, expW, expH, rDen); blurV(b, a, expW, expH, rDen)
                blurH(d, b, expW, expH, rDen); blurV(b, d, expW, expH, rDen)
                for (i in 0 until n) {
                    val p = pixels[i]
                    val y = c[i]
                    val cbRaw = (p and 0xFF) - y
                    val crRaw = (p shr 16 and 0xFF) - y
                    val cb = cbRaw + (a[i] - cbRaw) * denMix
                    val cr = crRaw + (d[i] - crRaw) * denMix
                    pixels[i] = pack(
                        p ushr 24,
                        y + cr,
                        y - 0.19418f * cb - 0.50938f * cr,
                        y + cb,
                    )
                }
            }

            fun forEachTile(block: (coreLeft: Int, coreTop: Int, cw: Int, ch: Int,
                                     expLeft: Int, expTop: Int, expW: Int, expH: Int) -> Unit) {
                var coreTop = 0
                while (coreTop < h) {
                    if (shouldAbort()) {
                        throw kotlinx.coroutines.CancellationException(
                            "passada velha",
                        )
                    }
                    val ch = min(coreH, h - coreTop)
                    var coreLeft = 0
                    while (coreLeft < w) {
                        val cw = min(coreW, w - coreLeft)
                        val expLeft = max(0, coreLeft - halo)
                        val expTop = max(0, coreTop - halo)
                        val expW = min(w, coreLeft + cw + halo) - expLeft
                        val expH = min(h, coreTop + ch + halo) - expTop
                        block(coreLeft, coreTop, cw, ch, expLeft, expTop, expW, expH)
                        coreLeft += cw
                    }
                    coreTop += ch
                }
            }

            // Passada 1: histograma global da luminância (só núcleos,
            // sem contar halo duas vezes), direto dos pixels originais
            // — o denoise de cor preserva Y, então borrar aqui era
            // trabalho jogado fora (ver cabeçalho).
            val hist = PixelBufferPool.acquireInts(256)
            histBuffer = hist
            hist.fill(0, 0, 256)
            var total = 0
            forEachTile { coreLeft, coreTop, cw, ch, expLeft, expTop, expW, expH ->
                bitmap.getPixels(pixels, 0, expW, expLeft, expTop, expW, expH)
                val offX = coreLeft - expLeft
                val offY = coreTop - expTop
                for (y in 0 until ch) {
                    var i = (offY + y) * expW + offX
                    for (x in 0 until cw) {
                        val p = pixels[i++]
                        val yv = ((p shr 16 and 0xFF) * 77 +
                            (p shr 8 and 0xFF) * 150 +
                            (p and 0xFF) * 29) shr 8
                        hist[yv]++
                        total++
                    }
                }
            }
            val lut = enhanceLut(hist, total, k)
            lutBuffer = lut
            val vib = 0.45f * k01

            // Passada 2: denoise → LUT/vibrance → clareza → nitidez,
            // escrevendo só o núcleo de cada tile. Como a escrita é no
            // próprio bitmap, o halo de topo/esquerda do tile seguinte
            // já estaria processado se fosse lido do bitmap: as faixas
            // originais são guardadas antes de processar (topo: duas
            // faixas w×halo alternadas; esquerda: halo×altura do tile)
            // e remontadas na leitura. Direita/baixo ainda são originais
            // no bitmap. Sem isso haveria costura entre tiles.
            nextTop =
                if (h > coreH) PixelBufferPool.acquireInts(w * halo) else null
            savedLeft =
                if (w > coreW) PixelBufferPool.acquireInts(halo * maxExpH) else null
            val savedLeftBuf = savedLeft
            var coreTop = 0
            while (coreTop < h) {
                if (shouldAbort()) {
                    throw kotlinx.coroutines.CancellationException(
                        "passada velha",
                    )
                }
                val ch = min(coreH, h - coreTop)
                var hasSavedLeft = false
                var coreLeft = 0
                while (coreLeft < w) {
                    val cw = min(coreW, w - coreLeft)
                    val expLeft = max(0, coreLeft - halo)
                    val expTop = max(0, coreTop - halo)
                    val expW = min(w, coreLeft + cw + halo) - expLeft
                    val expH = min(h, coreTop + ch + halo) - expTop
                    bitmap.getPixels(pixels, 0, expW, expLeft, expTop, expW, expH)
                    // Remonta halo original de topo e esquerda.
                    val top = savedTop
                    if (top != null) {
                        for (y in 0 until coreTop - expTop) {
                            top.copyInto(
                                pixels, y * expW,
                                y * w + expLeft, y * w + expLeft + expW,
                            )
                        }
                    }
                    if (hasSavedLeft && savedLeftBuf != null) {
                        val leftW = coreLeft - expLeft
                        for (y in 0 until expH) {
                            savedLeftBuf.copyInto(
                                pixels, y * expW, y * halo, y * halo + leftW,
                            )
                        }
                    }
                    // Guarda as faixas originais pros próximos tiles
                    // (antes de processar/escrever qualquer coisa).
                    val nt = nextTop
                    if (nt != null && coreTop + ch < h) {
                        val rowStart = (coreTop + ch - halo) - expTop
                        for (y in 0 until halo) {
                            pixels.copyInto(
                                nt, y * w + expLeft,
                                (rowStart + y) * expW,
                                (rowStart + y) * expW + expW,
                            )
                        }
                    }
                    if (savedLeftBuf != null && coreLeft + cw < w) {
                        val colStart = (coreLeft + cw - halo) - expLeft
                        for (y in 0 until expH) {
                            pixels.copyInto(
                                savedLeftBuf, y * halo,
                                y * expW + colStart,
                                y * expW + colStart + halo,
                            )
                        }
                        hasSavedLeft = true
                    }
                    denoiseTile(expW, expH)
                    val n = expW * expH
                    for (i in 0 until n) {
                        val px = pixels[i]
                        var r = lut[px shr 16 and 0xFF].toFloat()
                        var g = lut[px shr 8 and 0xFF].toFloat()
                        var bl = lut[px and 0xFF].toFloat()
                        val mx = max(r, max(g, bl))
                        val mn = min(r, min(g, bl))
                        if (mx > mn && vib > 0f) {
                            val sat = (mx - mn) / mx
                            val f = 1f + vib * (1f - sat)
                            val l = 0.2126f * r + 0.7152f * g + 0.0722f * bl
                            r = l + (r - l) * f
                            g = l + (g - l) * f
                            bl = l + (bl - l) * f
                        }
                        pixels[i] = pack(px ushr 24, r, g, bl)
                    }
                    unsharp(pixels, a, b, c, expW, expH, rCla, 0.28f * k01, ::lum)
                    unsharp(pixels, a, b, c, expW, expH, rShp, 0.55f * k01, ::lum)
                    val offset = (coreTop - expTop) * expW + (coreLeft - expLeft)
                    bitmap.setPixels(pixels, offset, expW, coreLeft, coreTop, cw, ch)
                    coreLeft += cw
                }
                // Faixa de topo da próxima linha de tiles vira a atual;
                // a antiga é reaproveitada como próxima (sem realocar).
                val oldTop = savedTop
                savedTop = nextTop
                nextTop = oldTop
                    ?: if (h > coreH) PixelBufferPool.acquireInts(w * halo) else null
                coreTop += ch
            }
        } finally {
            PixelBufferPool.releaseInts(pixels)
            PixelBufferPool.releaseFloats(a)
            PixelBufferPool.releaseFloats(b)
            PixelBufferPool.releaseFloats(c)
            PixelBufferPool.releaseFloats(d)
            PixelBufferPool.releaseInts(histBuffer)
            PixelBufferPool.releaseInts(lutBuffer)
            PixelBufferPool.releaseInts(savedTop)
            PixelBufferPool.releaseInts(nextTop)
            PixelBufferPool.releaseInts(savedLeft)
        }
    }

    private fun unsharp(
        pixels: IntArray, a: FloatArray, b: FloatArray, c: FloatArray,
        w: Int, h: Int, radius: Int, amount: Float, lum: (Int) -> Float,
    ) {
        if (amount <= 0f) return
        val n = w * h
        for (i in 0 until n) a[i] = lum(pixels[i])
        blurH(a, b, w, h, radius); blurV(b, c, w, h, radius)
        for (i in 0 until n) {
            val p = pixels[i]
            val delta = (a[i] - c[i]) * amount
            pixels[i] = pack(
                p ushr 24,
                (p shr 16 and 0xFF) + delta,
                (p shr 8 and 0xFF) + delta,
                (p and 0xFF) + delta,
            )
        }
    }

    private fun enhanceLut(hist: IntArray, total: Int, k: Int): IntArray {
        var black = 0
        var white = 255
        if (total > 0) {
            val cut = max(1, (total * 0.005f).roundToInt())
            var acc = 0
            for (v in 0..255) {
                acc += hist[v]
                if (acc >= cut) { black = v; break }
            }
            acc = 0
            for (v in 255 downTo 0) {
                acc += hist[v]
                if (acc >= cut) { white = v; break }
            }
            if (black > 20) black = 20
            if (white < 235) white = 235
            if (white - black < 32) { black = 0; white = 255 }
        }
        // Do pool: todas as 256 entradas são escritas abaixo;
        // quem chama devolve no fim da passada.
        val lut = PixelBufferPool.acquireInts(256)
        val curve = 0.22f * (k / 100f)
        val span = max(1, white - black).toFloat()
        for (v in 0..255) {
            var x = (v - black) / span
            x = x.coerceIn(0f, 1f)
            var y = x + curve * x * (1f - x) * (x - 0.5f) * 4f
            y = y.coerceIn(0f, 1f)
            lut[v] = (y * 255f).roundToInt()
        }
        return lut
    }

    private fun pack(alpha: Int, r: Float, g: Float, b: Float): Int =
        (alpha shl 24) or
            (r.roundToInt().coerceIn(0, 255) shl 16) or
            (g.roundToInt().coerceIn(0, 255) shl 8) or
            b.roundToInt().coerceIn(0, 255)

    /** Box blur separável (bordas replicadas), como o do app atual. */
    private fun blurH(src: FloatArray, dst: FloatArray, w: Int, h: Int, r: Int) {
        val invDiv = 1f / (2 * r + 1)
        for (y in 0 until h) {
            val row = y * w
            var acc = 0f
            for (x in -r..r) acc += src[row + x.coerceIn(0, w - 1)]
            for (x in 0 until w) {
                dst[row + x] = acc * invDiv
                acc += src[row + (x + r + 1).coerceIn(0, w - 1)] -
                    src[row + (x - r).coerceIn(0, w - 1)]
            }
        }
    }

    private fun blurV(src: FloatArray, dst: FloatArray, w: Int, h: Int, r: Int) {
        val invDiv = 1f / (2 * r + 1)
        for (x in 0 until w) {
            var acc = 0f
            for (y in -r..r) acc += src[y.coerceIn(0, h - 1) * w + x]
            for (y in 0 until h) {
                dst[y * w + x] = acc * invDiv
                acc += src[(y + r + 1).coerceIn(0, h - 1) * w + x] -
                    src[(y - r).coerceIn(0, h - 1) * w + x]
            }
        }
    }
}

package com.flavio.exifframe.nativeapp.data.colorpro

import android.graphics.Bitmap
import com.flavio.exifframe.nativeapp.data.photo.PixelBufferPool
import com.flavio.exifframe.nativeapp.data.photo.PixelWork
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Motor por pixel da Cor Pro — porta fiel do motor do app atual
 * (`__applyProColor`), com as mesmas LUTs e a mesma ordem:
 * **look HaldCLUT → curvas → dessaturação → HSL → split toning**.
 *
 * Antes da Cor Pro entra a matriz combinada (filtro → ajustes), aplicada
 * aqui mesmo por pixel, então o pipeline inteiro de cor é uma passada só:
 * recorte → filtro → ajustes → Cor Pro → moldura. A mesma função roda na
 * prévia (bitmap amostrado) e na exportação (resolução original), em
 * faixas de linhas em paralelo — prévia = exportação, em qualquer
 * Android (minSdk 26 mantido, sem depender de AGSL/API 33).
 *
 * LUTs (funções puras do estado, como no app atual):
 * - Curvas: 256 posições/canal, interpolação cúbica monotônica
 *   (Fritsch–Carlson) — a curva nunca oscila entre dois pontos.
 * - HSL: pesos das 8 bandas por matiz (14.400 entradas, passo 0,025°),
 *   smoothstep sobre a distância ao matiz da banda; matiz e
 *   luminosidade ponderados pela saturação do pixel.
 * - Split toning: transformação afim por luminância (8.192 entradas).
 * O erro das LUTs vs. o cálculo exato é de no máximo ±1 nível/canal.
 *
 * [CorProState.intensity] mistura o resultado com o pixel de entrada
 * (pós-matriz), no fim da passada.
 */
object CorProEngine {

    private const val SPLIT_LUT_N = 8192
    private const val HUE_LUT_N = 14400

    /** Teto de pixels por faixa (IntArray de ~1 MB por thread). */
    private const val MAX_BAND_PIXELS = 262_144

    /**
     * Aplica matriz (filtro+ajustes) e Cor Pro **no próprio bitmap**
     * (que precisa ser mutável e de quem chama). Se a Cor Pro estiver
     * inativa, aplica só a matriz — quem chama decide se vale a pena
     * (na prévia inativa, o caminho continua sendo o ColorFilter).
     * [cube] é o cubo HaldCLUT do look ativo (ver [HaldClut]).
     */
    fun processInPlace(
        bitmap: Bitmap,
        colorMatrixValues: FloatArray,
        state: CorProState,
        cube: ByteArray?,
        shouldAbort: () -> Boolean = { false },
    ) {
        require(bitmap.isMutable) {
            "processInPlace precisa de bitmap mutável (decodificado é imutável)"
        }
        if (!state.isActive && isIdentity(colorMatrixValues)) return
        val plan = Plan(colorMatrixValues, state, cube)
        try {
            processWithPlan(bitmap, plan, shouldAbort)
        } finally {
            // LUTs do plano voltam pro pool (eram alocadas a cada
            // tick: curvas 3×256, HSL 43.200 floats, split 32.768).
            plan.release()
        }
    }

    private fun processWithPlan(
        bitmap: Bitmap,
        plan: Plan,
        shouldAbort: () -> Boolean,
    ) {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= 0 || height <= 0) return

        val threads = PixelWork.threads
        // Faixa limitada por pixels, não só por linhas: buffer de no
        // máximo ~1 MB por thread mesmo em foto de 50 MP (largura grande
        // com faixa alta estourava a memória junto dos bitmaps cheios).
        val maxBandRows = max(8, MAX_BAND_PIXELS / width)
        val bandHeight = min(
            maxBandRows,
            max(32, (height + threads * 4 - 1) / (threads * 4)),
        )
        val bands = (0 until height step bandHeight).map { top ->
            top to min(height, top + bandHeight)
        }
        if (bands.size == 1 || threads == 1) {
            processBand(bitmap, plan, 0, height, shouldAbort)
            return
        }
        // Faixas em paralelo no executor compartilhado (sem spawn de
        // Thread por tick): cada tarefa lê/processa/escreve suas
        // linhas, sem compartilhar buffer — memória limitada à
        // faixa, mesmo em foto de 50 MP na exportação. Faixa ainda
        // na fila nem começa se a passada ficou velha.
        PixelWork.runTasks(bands.size, shouldAbort) { index ->
            val (top, bottom) = bands[index]
            processBand(bitmap, plan, top, bottom, shouldAbort)
        }
    }

    private fun processBand(
        bitmap: Bitmap,
        plan: Plan,
        top: Int,
        bottom: Int,
        shouldAbort: () -> Boolean,
    ) {
        val width = bitmap.width
        val rows = bottom - top
        // Buffer de faixa do pool (pode vir maior que o pedido:
        // só os primeiros width*rows valem). getPixels preenche
        // tudo antes da leitura, então o conteúdo sujo não importa.
        val pixels = PixelBufferPool.acquireInts(width * rows)
        try {
            bitmap.getPixels(pixels, 0, width, 0, top, width, rows)
            plan.apply(pixels, width * rows, shouldAbort)
            bitmap.setPixels(pixels, 0, width, 0, top, width, rows)
        } finally {
            PixelBufferPool.releaseInts(pixels)
        }
    }

    /** LUTs e parâmetros pré-computados de uma passada. */
    private class Plan(
        matrix: FloatArray,
        state: CorProState,
        private val cube: ByteArray?,
    ) {
        private val m = matrix
        private val matrixIdentity = isIdentity(matrix)
        private val lookCube = if (state.lookId != null) cube else null
        private val curvesOn = !state.curves.isIdentity
        private val lutR: IntArray?
        private val lutG: IntArray?
        private val lutB: IntArray?
        private val desat = state.desat
        private val hueLut: FloatArray?
        private val splitLut: FloatArray?
        private val mix = state.intensity.coerceIn(0, 100) / 100f

        init {
            if (curvesOn) {
                // LUTs temporárias e finais do pool; as temporárias
                // voltam já, as finais voltam no release() do plano.
                val base = PixelBufferPool.acquireInts(256)
                val channel = PixelBufferPool.acquireInts(256)
                try {
                    curveLutInto(state.curves.rgb, base)
                    lutR = combineLut(base, state.curves.r, channel)
                    lutG = combineLut(base, state.curves.g, channel)
                    lutB = combineLut(base, state.curves.b, channel)
                } finally {
                    PixelBufferPool.releaseInts(base)
                    PixelBufferPool.releaseInts(channel)
                }
            } else {
                lutR = null; lutG = null; lutB = null
            }
            val bands = HslBand.entries.mapNotNull { band ->
                val v = state.hslOf(band)
                if (v.isZero) null
                else BandWeight(band.hue, v.h * 0.45f, v.s * 0.01f, v.l * 0.0035f)
            }
            // LUTs HSL/split cacheadas por estado: arrastar curva
            // não reconstrói 43.200 floats de HSL nem os 8.192×4 do
            // split (com pow) a cada tick — era trabalho invisível
            // antes do primeiro pixel da passada.
            hueLut = if (bands.isEmpty()) null else cachedHueLut(state, bands)
            splitLut = if (state.split.intensity > 0) {
                cachedSplitLut(state.split)
            } else {
                null
            }
        }

        /** Devolve as LUTs de curva pro pool (HSL/split são do cache). */
        fun release() {
            PixelBufferPool.releaseInts(lutR)
            PixelBufferPool.releaseInts(lutG)
            PixelBufferPool.releaseInts(lutB)
        }

        /** [count] = pixels válidos (o buffer do pool pode ser maior). */
        fun apply(
            pixels: IntArray,
            count: Int,
            shouldAbort: () -> Boolean = { false },
        ) {
            val cube = lookCube
            val lutR = lutR; val lutG = lutG; val lutB = lutB
            val hueLut = hueLut; val splitLut = splitLut
            val mix = mix
            // Caminhos especializados: filtro/ajuste puro (matriz) e
            // matriz+curvas não pagam os ramos de cube/HSL/split por
            // pixel. Mesma matemática do caminho geral.
            if (cube == null && desat <= 0f && hueLut == null &&
                splitLut == null && mix >= 1f
            ) {
                if (lutR == null || lutG == null || lutB == null) {
                    if (matrixIdentity) return
                    for (i in 0 until count) {
                        if ((i and 0xFFFF) == 0 && shouldAbort()) {
                            throw kotlinx.coroutines.CancellationException(
                                "passada velha",
                            )
                        }
                        val px = pixels[i]
                        val r = (px shr 16) and 0xFF
                        val g = (px shr 8) and 0xFF
                        val b = px and 0xFF
                        pixels[i] = (px and 0xFF000000.toInt()) or
                            (clamp255(
                                (m[0] * r + m[1] * g + m[2] * b + m[4])
                                    .roundToInt(),
                            ) shl 16) or
                            (clamp255(
                                (m[5] * r + m[6] * g + m[7] * b + m[9])
                                    .roundToInt(),
                            ) shl 8) or
                            clamp255(
                                (m[10] * r + m[11] * g + m[12] * b + m[14])
                                    .roundToInt(),
                            )
                    }
                    return
                }
                for (i in 0 until count) {
                    if ((i and 0xFFFF) == 0 && shouldAbort()) {
                        throw kotlinx.coroutines.CancellationException(
                            "passada velha",
                        )
                    }
                    val px = pixels[i]
                    var r = (px shr 16) and 0xFF
                    var g = (px shr 8) and 0xFF
                    var b = px and 0xFF
                    if (!matrixIdentity) {
                        val nr = m[0] * r + m[1] * g + m[2] * b + m[4]
                        val ng = m[5] * r + m[6] * g + m[7] * b + m[9]
                        val nb = m[10] * r + m[11] * g + m[12] * b + m[14]
                        r = clamp255(nr.roundToInt())
                        g = clamp255(ng.roundToInt())
                        b = clamp255(nb.roundToInt())
                    }
                    pixels[i] = (px and 0xFF000000.toInt()) or
                        (lutR[r] shl 16) or (lutG[g] shl 8) or lutB[b]
                }
                return
            }
            for (i in 0 until count) {
                if ((i and 0xFFFF) == 0 && shouldAbort()) {
                    throw kotlinx.coroutines.CancellationException("passada velha")
                }
                val px = pixels[i]
                var r = (px shr 16) and 0xFF
                var g = (px shr 8) and 0xFF
                var b = px and 0xFF

                // Filtro + ajustes (matriz combinada), com clamp como no
                // desenho em Canvas/CSS do app atual.
                if (!matrixIdentity) {
                    val nr = m[0] * r + m[1] * g + m[2] * b + m[4]
                    val ng = m[5] * r + m[6] * g + m[7] * b + m[9]
                    val nb = m[10] * r + m[11] * g + m[12] * b + m[14]
                    r = clamp255(nr.roundToInt())
                    g = clamp255(ng.roundToInt())
                    b = clamp255(nb.roundToInt())
                }
                val inR = r; val inG = g; val inB = b

                var fr = r.toFloat(); var fg = g.toFloat(); var fb = b.toFloat()

                if (cube != null) {
                    // HaldCLUT: interpolação trilinear no cubo 64³.
                    val lrf = r * 0.24705882352941178f
                    val lgf = g * 0.24705882352941178f
                    val lbf = b * 0.24705882352941178f
                    var lr0 = lrf.toInt(); var lg0 = lgf.toInt(); var lb0 = lbf.toInt()
                    if (lr0 > 62) lr0 = 62
                    if (lg0 > 62) lg0 = 62
                    if (lb0 > 62) lb0 = 62
                    val lfr = lrf - lr0; val lfg = lgf - lg0; val lfb = lbf - lb0
                    val base = ((lb0 * 64 + lg0) * 64 + lr0) * 3
                    val w000 = (1 - lfr) * (1 - lfg) * (1 - lfb)
                    val w100 = lfr * (1 - lfg) * (1 - lfb)
                    val w010 = (1 - lfr) * lfg * (1 - lfb)
                    val w110 = lfr * lfg * (1 - lfb)
                    val w001 = (1 - lfr) * (1 - lfg) * lfb
                    val w101 = lfr * (1 - lfg) * lfb
                    val w011 = (1 - lfr) * lfg * lfb
                    val w111 = lfr * lfg * lfb
                    fr = u(cube, base) * w000 + u(cube, base + 3) * w100 +
                        u(cube, base + 192) * w010 + u(cube, base + 195) * w110 +
                        u(cube, base + 12288) * w001 + u(cube, base + 12291) * w101 +
                        u(cube, base + 12480) * w011 + u(cube, base + 12483) * w111
                    fg = u(cube, base + 1) * w000 + u(cube, base + 4) * w100 +
                        u(cube, base + 193) * w010 + u(cube, base + 196) * w110 +
                        u(cube, base + 12289) * w001 + u(cube, base + 12292) * w101 +
                        u(cube, base + 12481) * w011 + u(cube, base + 12484) * w111
                    fb = u(cube, base + 2) * w000 + u(cube, base + 5) * w100 +
                        u(cube, base + 194) * w010 + u(cube, base + 197) * w110 +
                        u(cube, base + 12290) * w001 + u(cube, base + 12293) * w101 +
                        u(cube, base + 12482) * w011 + u(cube, base + 12485) * w111
                    // Arredonda antes das curvas (índice inteiro de LUT).
                    r = clamp255(fr.roundToInt())
                    g = clamp255(fg.roundToInt())
                    b = clamp255(fb.roundToInt())
                    fr = r.toFloat(); fg = g.toFloat(); fb = b.toFloat()
                }

                if (lutR != null && lutG != null && lutB != null) {
                    r = lutR[r]; g = lutG[g]; b = lutB[b]
                    fr = r.toFloat(); fg = g.toFloat(); fb = b.toFloat()
                }

                if (desat > 0f) {
                    val lum0 = 0.2126f * fr + 0.7152f * fg + 0.0722f * fb
                    fr += (lum0 - fr) * desat
                    fg += (lum0 - fg) * desat
                    fb += (lum0 - fb) * desat
                }

                if (hueLut != null) {
                    val mx = max(fr, max(fg, fb))
                    val mn = min(fr, min(fg, fb))
                    val dd = mx - mn
                    var li = (mx + mn) * 0.5f
                    var sa = if (dd == 0f) 0f
                    else if (li > 127.5f) dd / (510f - mx - mn)
                    else dd / (mx + mn)
                    var hu = 0f
                    if (dd != 0f) {
                        hu = when (mx) {
                            fr -> ((fg - fb) / dd) % 6f
                            fg -> (fb - fr) / dd + 2f
                            else -> (fr - fg) / dd + 4f
                        }
                        hu *= 60f
                        if (hu < 0f) hu += 360f
                    }
                    val hk = min(HUE_LUT_N - 1, (hu * 40f).toInt()) * 3
                    val hShift = hueLut[hk]
                    val sMul = hueLut[hk + 1]
                    val lAdd = hueLut[hk + 2]
                    if (hShift != 0f || sMul != 1f || lAdd != 0f) {
                        // Matiz e luminosidade ponderados pela saturação do
                        // pixel; saturação não é ponderada (MOT-03).
                        val saPx = sa
                        hu = (hu + hShift * saPx) % 360f
                        if (hu < 0f) hu += 360f
                        sa = (sa * sMul).coerceIn(0f, 1f)
                        li = (li + lAdd * 255f * saPx).coerceIn(0f, 255f)
                        val ch = (255f - abs(2f * li - 255f)) * sa
                        val s60 = hu * 0.016666666666666666f
                        val sec = s60.toInt()
                        val frac = s60 - sec
                        val xx = if (sec % 2 == 1) ch * (1f - frac) else ch * frac
                        val mm = li - ch * 0.5f
                        var rr = 0f; var gg = 0f; var bb = 0f
                        when (sec) {
                            0 -> { rr = ch; gg = xx }
                            1 -> { rr = xx; gg = ch }
                            2 -> { gg = ch; bb = xx }
                            3 -> { gg = xx; bb = ch }
                            4 -> { rr = xx; bb = ch }
                            else -> { rr = ch; bb = xx }
                        }
                        fr = rr + mm; fg = gg + mm; fb = bb + mm
                    }
                }

                if (splitLut != null) {
                    val lum = 0.2126f * fr + 0.7152f * fg + 0.0722f * fb
                    val sk = min(SPLIT_LUT_N - 1, (lum * 32.12156862745098f + 0.5f).toInt()) * 4
                    val a = splitLut[sk]
                    fr = fr * a + splitLut[sk + 1]
                    fg = fg * a + splitLut[sk + 2]
                    fb = fb * a + splitLut[sk + 3]
                }

                // Intensidade: mistura com o pixel de entrada da Cor Pro.
                if (mix < 1f) {
                    fr = inR + (fr - inR) * mix
                    fg = inG + (fg - inG) * mix
                    fb = inB + (fb - inB) * mix
                }

                pixels[i] = (px and 0xFF000000.toInt()) or
                    (clamp255(fr.roundToInt()) shl 16) or
                    (clamp255(fg.roundToInt()) shl 8) or
                    clamp255(fb.roundToInt())
            }
        }
    }

    private class BandWeight(val hue: Float, val hs: Float, val sm: Float, val la: Float)

    private fun u(cube: ByteArray, index: Int): Float = (cube[index].toInt() and 0xFF).toFloat()

    private fun clamp255(v: Int): Int = if (v < 0) 0 else if (v > 255) 255 else v

    private fun isIdentity(m: FloatArray): Boolean {
        val identity = floatArrayOf(
            1f, 0f, 0f, 0f, 0f,
            0f, 1f, 0f, 0f, 0f,
            0f, 0f, 1f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f,
        )
        return m.contentEquals(identity)
    }

    /**
     * LUT de curva (256) com Hermite cúbica monotônica
     * (Fritsch–Carlson). Esta versão aloca e quem chama é dono do
     * resultado (a aba Cor Pro guarda a LUT no remember) — o motor
     * usa [curveLutInto] com buffer do pool.
     */
    internal fun curveLut(points: List<CurvePoint>): IntArray {
        val lut = IntArray(256)
        curveLutInto(points, lut)
        return lut
    }

    /** Escreve a LUT de curva nos primeiros 256 elementos de [lut]. */
    private fun curveLutInto(points: List<CurvePoint>, lut: IntArray) {
        val sorted = points.sortedBy { it.x }
        val clean = ArrayList<CurvePoint>()
        for (p in sorted) {
            if (clean.isNotEmpty() && clean.last().x == p.x) {
                clean[clean.lastIndex] = p
            } else {
                clean.add(p)
            }
        }
        if (clean.size < 2) {
            for (x in 0 until 256) lut[x] = x
            return
        }
        val n = clean.size
        val dx = FloatArray(n - 1)
        val sl = FloatArray(n - 1)
        val m = FloatArray(n)
        for (j in 0 until n - 1) {
            dx[j] = (clean[j + 1].x - clean[j].x).toFloat()
            sl[j] = if (dx[j] != 0f) (clean[j + 1].y - clean[j].y) / dx[j] else 0f
        }
        m[0] = sl[0]
        m[n - 1] = sl[n - 2]
        for (k in 1 until n - 1) m[k] = (sl[k - 1] + sl[k]) / 2f
        for (q in 0 until n - 1) {
            if (sl[q] == 0f) {
                m[q] = 0f; m[q + 1] = 0f
            } else {
                var a = m[q] / sl[q]
                var b = m[q + 1] / sl[q]
                val s = a * a + b * b
                if (s > 9f) {
                    val t = 3f / sqrt(s)
                    a *= t; b *= t
                    m[q] = a * sl[q]; m[q + 1] = b * sl[q]
                }
            }
        }
        for (x in 0 until 256) {
            var seg = 0
            while (seg < n - 2 && x > clean[seg + 1].x) seg++
            val h = if (dx[seg] != 0f) dx[seg] else 1f
            val tt = (x - clean[seg].x) / h
            val tt2 = tt * tt
            val tt3 = tt2 * tt
            val h00 = 2 * tt3 - 3 * tt2 + 1
            val h10 = tt3 - 2 * tt2 + tt
            val h01 = -2 * tt3 + 3 * tt2
            val h11 = tt3 - tt2
            val y = h00 * clean[seg].y + h10 * h * m[seg] +
                h01 * clean[seg + 1].y + h11 * h * m[seg + 1]
            lut[x] = clamp255(y.roundToInt())
        }
    }

    /**
     * LUT combinada base→canal num buffer do pool (dono: o plano);
     * [channelScratch] é rascunho reutilizado entre os 3 canais.
     */
    private fun combineLut(
        base: IntArray,
        channelPoints: List<CurvePoint>,
        channelScratch: IntArray,
    ): IntArray {
        curveLutInto(channelPoints, channelScratch)
        val out = PixelBufferPool.acquireInts(256)
        for (i in 0 until 256) out[i] = channelScratch[base[i]]
        return out
    }

    // Cache LRU pequeno das LUTs HSL/split (chave = estado que as
    // gera). Arrays do cache NÃO voltam pro pool; quem usa só lê.
    private val hueLutCache = LinkedHashMap<String, FloatArray>(8, 0.75f, true)
    private val splitLutCache = LinkedHashMap<SplitToning, FloatArray>(8, 0.75f, true)

    private fun cachedHueLut(state: CorProState, bands: List<BandWeight>): FloatArray {
        val key = HslBand.entries.joinToString("|") { band ->
            val v = state.hslOf(band)
            "${v.h},${v.s},${v.l}"
        }
        synchronized(hueLutCache) {
            hueLutCache[key]?.let { return it }
            val lut = hueLut(bands)
            hueLutCache[key] = lut
            while (hueLutCache.size > 4) {
                hueLutCache.remove(hueLutCache.keys.first())
            }
            return lut
        }
    }

    private fun cachedSplitLut(split: SplitToning): FloatArray {
        synchronized(splitLutCache) {
            splitLutCache[split]?.let { return it }
            val lut = splitLut(split)
            splitLutCache[split] = lut
            while (splitLutCache.size > 4) {
                splitLutCache.remove(splitLutCache.keys.first())
            }
            return lut
        }
    }

    /** LUT dos pesos HSL por matiz: hShift/sMul/lAdd acumulados das bandas. */
    private fun hueLut(bands: List<BandWeight>): FloatArray {
        val lut = FloatArray(HUE_LUT_N * 3)
        for (k in 0 until HUE_LUT_N) {
            val hu = (k + 0.5f) * (360f / HUE_LUT_N)
            var hShift = 0f
            var sMul = 1f
            var lAdd = 0f
            for (band in bands) {
                var dist = abs(hu - band.hue)
                if (dist > 180f) dist = 360f - dist
                var w = 1f - dist / 55f
                if (w <= 0f) continue
                if (w > 1f) w = 1f
                w = w * w * (3f - 2f * w)
                hShift += band.hs * w
                sMul *= (1f + band.sm * w)
                lAdd += band.la * w
            }
            lut[k * 3] = hShift
            lut[k * 3 + 1] = sMul
            lut[k * 3 + 2] = lAdd
        }
        return lut
    }

    /**
     * LUT afim do split toning por luminância: por entrada A, BR, BG, BB,
     * tal que a saída é r' = r*A + BR (idem G/B) — composição exata dos
     * ramos sombra/realce do app atual, com a tinta escalada pela
     * luminância do pixel (limitada pra não desviar o matiz no clipping).
     */
    private fun splitLut(split: SplitToning): FloatArray {
        val shC = hexRgb(split.shadowHex)
        val hiC = hexRgb(split.highHex)
        val shLum = 0.2126f * shC[0] + 0.7152f * shC[1] + 0.0722f * shC[2]
        val hiLum = 0.2126f * hiC[0] + 0.7152f * hiC[1] + 0.0722f * hiC[2]
        val inten = split.intensity / 100f
        val bal = split.balance / 100f
        val shMul = 1f - bal * 0.55f
        val hiMul = 1f + bal * 0.55f
        val lut = FloatArray(SPLIT_LUT_N * 4)
        val step = 255f / (SPLIT_LUT_N - 1)
        for (k in 0 until SPLIT_LUT_N) {
            val lum = k * step
            val ln = lum / 255f
            var tS = ((ln - 0.35f) / 0.15f).coerceIn(0f, 1f)
            tS = tS * tS * (3f - 2f * tS)
            var tH = ((ln - 0.5f) / 0.15f).coerceIn(0f, 1f)
            tH = tH * tH * (3f - 2f * tH)
            val sw = ((1f - ln).toDouble().pow(1.6).toFloat() * (1f - tS) * shMul)
                .coerceIn(0f, 1f)
            val hw = (ln.toDouble().pow(1.6).toFloat() * tH * hiMul)
                .coerceIn(0f, 1f)
            val wS = if (sw > 0.003f) sw * inten * 0.85f else 0f
            val wH = if (hw > 0.003f) hw * inten * 0.85f else 0f
            val fs = min(
                lum / max(1f, shLum),
                255f / max(max(shC[0], shC[1]), max(shC[2], 1f)),
            )
            val fh = min(
                lum / max(1f, hiLum),
                255f / max(max(hiC[0], hiC[1]), max(hiC[2], 1f)),
            )
            val aS = 1f - wS
            val aH = 1f - wH
            lut[k * 4] = aS * aH
            for (c in 0 until 3) {
                lut[k * 4 + 1 + c] =
                    min(255f, shC[c] * fs) * wS * aH + min(255f, hiC[c] * fh) * wH
            }
        }
        return lut
    }

    private fun hexRgb(hex: String): FloatArray {
        val n = hex.removePrefix("#").toIntOrNull(16) ?: 0
        return floatArrayOf(
            ((n shr 16) and 0xFF).toFloat(),
            ((n shr 8) and 0xFF).toFloat(),
            (n and 0xFF).toFloat(),
        )
    }
}

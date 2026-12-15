package com.flavio.exifframe.nativeapp.frames

import android.content.Context
import android.graphics.Bitmap
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flavio.exifframe.nativeapp.data.exif.ExifData
import com.flavio.exifframe.nativeapp.data.frame.FrameOptionsStore
import com.flavio.exifframe.nativeapp.data.frame.GlassCapsuleOptions
import com.flavio.exifframe.nativeapp.data.logo.LogoChoice
import com.flavio.exifframe.nativeapp.data.photo.PixelBufferPool
import com.flavio.exifframe.nativeapp.data.photo.PixelWork
import com.flavio.exifframe.nativeapp.ui.theme.FrameFont
import com.flavio.exifframe.nativeapp.ui.theme.ManropeFamily
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Cápsula de Vidro (categoria Vidro, VIP): implementação ORIGINAL
 * do LenzFrame — pílula de vidro sobre a foto cheia com o aparelho
 * + logo à esquerda e os parâmetros EXIF à direita. O vidro é
 * matemática pública de computação gráfica escrita aqui: SDF do
 * retângulo arredondado, normal da borda deslocando a amostragem
 * (refração), canais R/G/B deslocados (dispersão), cópia borrada
 * (desfoque) e especular de borda (brilho). Prévia e exportação
 * rodam a MESMA fórmula em CPU só na região (AGSL não aparecia
 * no vivo; CPU garante efeito visível e paridade). Véu adaptativo
 * pela luminância atrás da cápsula garante legibilidade.
 *
 * Prévia (v0.59): fora da main thread, latest-wins (canal conflated
 * + geração). Arrastando slider, passe interativo imediato com fonte
 * ≤360px que NÃO é cancelado pelo tick seguinte: ele termina e
 * publica (quadro de poucos ticks atrás), e o worker pega em seguida
 * só o job mais novo do canal — antes cada tick novo abortava a
 * passada em voo antes de publicar, então arrastando o efeito só
 * aparecia ao pausar (tocar num valor era instantâneo porque não
 * havia tick seguinte pra abortar). ~90 ms depois de parar, um
 * refinamento único na qualidade de antes (fonte ≤1080px), esse sim
 * cancelável por geração. Fonte escalada, borrão só da região da
 * cápsula + margem máxima e mapa fatorado (normal + bend +
 * especular por pixel, sem as forças) ficam em cache: refração,
 * dispersão e brilho reusam mapa e borrão; desfoque reborra só a
 * região; geometria refaz o mapa. Exportação intocada: mesma
 * fórmula/constantes, resolução cheia, sem cache de prévia.
 */
object GlassCapsuleFrame : FrameRenderer {
    override val id: String = "glasscapsule"
    override val displayName: String = "Cápsula de Vidro"
    override val category: String = "Vidro"
    // VIP pelo padrão fail-closed do contrato.

    override fun cardHeightPerWidth(photoAspect: Float): Float =
        if (photoAspect > 0f) 1f / photoAspect else 1f

    /** Geometria da cápsula em px, dada a foto [photoW]×[photoH]. */
    internal data class Geom(
        val left: Float, val top: Float,
        val width: Float, val height: Float, val radius: Float,
    ) {
        val right get() = left + width
        val bottom get() = top + height
        val centerY get() = top + height / 2f
    }

    internal fun geometry(photoW: Float, photoH: Float, o: GlassCapsuleOptions): Geom {
        val w = (photoW * o.width / 100f).coerceIn(40f, photoW)
        val h = (photoW * o.height / 100f).coerceIn(24f, photoH)
        val cx = photoW * o.horizontal / 100f
        val cy = photoH * o.vertical / 100f
        val left = (cx - w / 2f).coerceIn(0f, max(0f, photoW - w))
        val top = (cy - h / 2f).coerceIn(0f, max(0f, photoH - h))
        val radius = (o.corner / 100f) * min(w, h) / 2f
        return Geom(left, top, w, h, radius)
    }

    /**
     * Forças físicas (px) derivadas dos controles 0..100 — uma
     * fórmula só. Visual v0.61 (comparação do Flavio): centro
     * limpo e nítido, intocado; a dobra forte mora só na faixa
     * da borda (ver perfil do bend em [renderGlassRegion]).
     */
    internal class Forces(o: GlassCapsuleOptions, capsuleH: Float) {
        // v0.61: a v0.60 deslocava a cápsula INTEIRA (banda de
        // 0,52× a altura + até 1,25× de deslocamento: mesmo com
        // Refração 20, o meio do caminho centro→borda já
        // deslocava ~0,15× a altura). Agora as forças são
        // lineares e moderadas — Refração 20 = 0,13× a altura SÓ
        // no fio da borda, padrão 45 ≈ 0,29×, 100 = 0,65× (dobra
        // forte de propósito no talo) — e o perfil zera o centro.
        // Dispersão idem (franja só na borda, via mesmo bend) e
        // desfoque contido (vidro limpo, não fosco; padrão 0).
        val blurPx = o.blur / 100f * capsuleH * 0.10f
        val refractionPx = o.refraction / 100f * capsuleH * 0.65f
        val dispersionPx = o.dispersion / 100f * capsuleH * 0.11f
        val highlight = o.highlight / 100f
    }

    /**
     * Luminância média (0..1) da região da cápsula, amostrada em
     * grade — decide véu/texto claros ou escuros. [bitmap] é a foto
     * (prévia reduzida ou exportação cheia); geometria em frações.
     */
    internal fun regionLuminance(bitmap: Bitmap, g: Geom, photoW: Float, photoH: Float): Float {
        // Bitmap HARDWARE (amostras da Home) não aceita getPixel:
        // era o crash ao deslizar até a aba Vidro. Sem leitura,
        // luminância neutra-escura (véu/texto claros, legível).
        if (bitmap.config == Bitmap.Config.HARDWARE || bitmap.isRecycled) return 0.35f
        val sx = bitmap.width / photoW
        val sy = bitmap.height / photoH
        var sum = 0.0
        var count = 0
        val stepsX = 24
        val stepsY = 6
        for (iy in 0 until stepsY) {
            val y = ((g.top + g.height * (iy + 0.5f) / stepsY) * sy)
                .toInt().coerceIn(0, bitmap.height - 1)
            for (ix in 0 until stepsX) {
                val x = ((g.left + g.width * (ix + 0.5f) / stepsX) * sx)
                    .toInt().coerceIn(0, bitmap.width - 1)
                val px = runCatching { bitmap.getPixel(x, y) }.getOrNull() ?: return 0.35f
                sum += (0.2126 * ((px shr 16) and 0xFF) +
                    0.7152 * ((px shr 8) and 0xFF) +
                    0.0722 * (px and 0xFF)) / 255.0
                count++
            }
        }
        return if (count == 0) 0.5f else (sum / count).toFloat()
    }

    @Composable
    override fun Preview(
        bitmap: Bitmap, exif: ExifData, modifier: Modifier,
        colorFilter: ColorFilter?, logo: LogoChoice,
    ) {
        val options = LocalFrameOptions.current.glassCapsule
        BoxWithConstraints(modifier = modifier) {
            val w = maxWidth
            val aspect = bitmap.width.toFloat() / bitmap.height.toFloat()
            val h = w / aspect
            val g = geometry(w.value, h.value, options)
            val lum = remember(bitmap, options.width, options.height, options.horizontal, options.vertical) {
                regionLuminance(bitmap, g, w.value, h.value)
            }
            val dark = lum < 0.55f
            val ink = if (dark) Color.White else Color(0xFF111111)
            val veil = if (dark) {
                Color.Black.copy(alpha = 0.02f + (0.55f - lum) * 0.08f)
            } else {
                Color.White.copy(alpha = 0.03f + (lum - 0.55f) * 0.10f)
            }
            val shape = RoundedCornerShape(g.radius.dp)

            // Prévia da cápsula fora da main thread: job latest-wins
            // em canal conflated, passe interativo imediato com fonte
            // ≤360px durante o arrasto (sem debounce/throttle e sem
            // abortar pelo tick seguinte — publica o quadro e o
            // próximo passe já é o valor mais novo) e refinamento
            // único ≤1080px ~90 ms depois de parar. Tetos também
            // limitados pela largura exibida (miniatura da
            // esteira/Home não precisa de 1080px).
            val displayWidthPx = with(LocalDensity.current) {
                maxWidth.roundToPx()
            }
            val interactiveCap = min(360, displayWidthPx).coerceAtLeast(120)
            val refineCap = min(1080, max(displayWidthPx, interactiveCap))
            val previewState = remember { CapsulePreviewState() }
            LaunchedEffect(bitmap, options, interactiveCap, refineCap) {
                val generation = previewState.generation.incrementAndGet()
                val sourceChanged = previewState.lastBitmap !== bitmap
                previewState.lastBitmap = bitmap
                previewState.jobs.trySend(
                    CapsuleJob(
                        generation = generation,
                        bitmap = bitmap,
                        options = options,
                        interactiveCap = interactiveCap,
                        refineCap = refineCap,
                        sourceChanged = sourceChanged,
                    ),
                )
            }
            LaunchedEffect(previewState) {
                fun publish(job: CapsuleJob, result: Bitmap?, refined: Boolean) {
                    if (result == null) return
                    // Interativo publica mesmo alguns ticks atrás
                    // (worker é serial: nunca sobrescreve quadro mais
                    // novo); refinado só se ainda for o estado atual.
                    // Foto trocou: quadro velho não entra.
                    if (job.generation < previewState.displayedGeneration) return
                    if (job.bitmap !== previewState.lastBitmap) return
                    if (refined &&
                        job.generation != previewState.generation.get()
                    ) return
                    previewState.displayed = result
                    previewState.displayedGeneration = job.generation
                }
                var job = previewState.jobs.receive()
                while (true) {
                    val current = job
                    publish(
                        current,
                        processCapsulePreview(
                            previewState, current,
                            current.interactiveCap, refined = false,
                        ),
                        refined = false,
                    )
                    // Refinamento só com o dedo parado: job novo em
                    // 90 ms acorda o receive na hora e volta pra
                    // interativa (sem espera no caminho do arrasto).
                    val next = withTimeoutOrNull(90) {
                        previewState.jobs.receive()
                    }
                    if (next != null) {
                        job = next
                        continue
                    }
                    if (current.refineCap > current.interactiveCap &&
                        current.generation == previewState.generation.get()
                    ) {
                        publish(
                            current,
                            processCapsulePreview(
                                previewState, current,
                                current.refineCap, refined = true,
                            ),
                            refined = true,
                        )
                    }
                    job = previewState.jobs.receive()
                }
            }
            DisposableEffect(previewState) {
                onDispose {
                    // Passada em voo aborta pela geração; bitmaps não
                    // são reciclados (o exibido pode estar num quadro
                    // em desenho) — soltar as referências basta.
                    previewState.disposed = true
                    previewState.generation.incrementAndGet()
                }
            }
            val capsuleBitmap = previewState.displayed

            Box(Modifier.size(w, h)) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Foto com moldura $displayName",
                    contentScale = ContentScale.Crop,
                    colorFilter = colorFilter,
                    modifier = Modifier.fillMaxSize(),
                )
                // Cápsula: região renderizada em CPU com a MESMA
                // fórmula da exportação (o AGSL não aparecia no
                // vivo do Flavio — sliders sem efeito visível), no
                // pipeline assíncrono acima. Sem bitmap ainda (1ª
                // passada) ou em falha, fica véu + brilho + borda.
                Box(
                    Modifier
                        .offset(x = g.left.dp, y = g.top.dp)
                        .size(g.width.dp, g.height.dp)
                        .shadow(10.dp, shape, clip = false)
                        .clip(shape),
                ) {
                    if (capsuleBitmap != null) {
                        Image(
                            bitmap = capsuleBitmap.asImageBitmap(),
                            contentDescription = null,
                            contentScale = ContentScale.FillBounds,
                            colorFilter = colorFilter,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    Box(Modifier.fillMaxSize().background(veil))
                    // Brilho só nas faixas de cima/baixo (centro
                    // limpo, v0.61) + borda. Mesmos stops/alphas
                    // do gradiente da exportação.
                    Box(
                        Modifier.fillMaxSize().background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0f to Color.White.copy(
                                        alpha = 0.16f * options.highlight / 100f,
                                    ),
                                    0.22f to Color.Transparent,
                                    0.82f to Color.Transparent,
                                    1f to Color.Black.copy(alpha = 0.04f),
                                ),
                            ),
                        ),
                    )
                    Box(
                        Modifier.fillMaxSize().border(
                            1.dp,
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.55f),
                                    Color.White.copy(alpha = 0.16f),
                                ),
                            ),
                            shape,
                        ),
                    )
                    Row(
                        Modifier.fillMaxSize()
                            .padding(horizontal = (g.width * 0.045f).dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f, fill = false),
                        ) {
                            AutoFitText(
                                text = exif.deviceLabel ?: "LenzFrame",
                                fontFamily = ManropeFamily,
                                color = ink,
                                fontSize = (g.height * 0.30f).sp,
                                lineHeight = (g.height * 0.36f).sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (logo.visible) {
                                Box(Modifier.padding(start = (g.width * 0.02f).dp)) {
                                    BrandMark(
                                        logo,
                                        (g.height * 0.44f).dp,
                                        (g.width * 0.20f).dp,
                                    )
                                }
                            }
                        }
                        if (exif.paramsLine.isNotEmpty()) {
                            AutoFitText(
                                text = exif.paramsLine,
                                fontFamily = ManropeFamily,
                                color = ink.copy(alpha = 0.92f),
                                fontSize = (g.height * 0.24f).sp,
                                lineHeight = (g.height * 0.29f).sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(start = (g.width * 0.03f).dp),
                            )
                        }
                    }
                }
            }
        }
    }


    /** Job da prévia: só o mais novo importa (canal conflated). */
    private class CapsuleJob(
        val generation: Int,
        val bitmap: Bitmap,
        val options: GlassCapsuleOptions,
        val interactiveCap: Int,
        val refineCap: Int,
        /** Bitmap trocou desde o job anterior (foto/edição nova). */
        val sourceChanged: Boolean,
    )

    /**
     * Estado da prévia de UMA instância (editor, tela cheia, folha
     * Salvar, esteira, card da Home têm o seu). [generation]/[jobs]/
     * [lastBitmap] são do produtor (main); os slots são confinados
     * ao worker único — nenhuma trava além da geração atômica.
     */
    private class CapsulePreviewState {
        val generation = AtomicInteger(0)
        val jobs = Channel<CapsuleJob>(Channel.CONFLATED)
        var displayed by mutableStateOf<Bitmap?>(null)
        /** Geração do quadro exibido (só o worker escreve). */
        var displayedGeneration = 0
        @Volatile var disposed = false
        @Volatile var lastBitmap: Bitmap? = null
        val interactive = CapsuleSlot()
        val refined = CapsuleSlot()
    }

    /** Cache de um nível de qualidade (interativo ou refinado). */
    private class CapsuleSlot {
        /** Fonte escalada reutilizável (software, nossa). */
        var scaled: Bitmap? = null
        /** Bitmap de origem já desenhado em [scaled]. */
        var drawnForBitmap: Bitmap? = null
        /** Sobe a cada redesenho de [scaled]: invalida o borrão. */
        var contentVersion = 0
        val cache = GlassRegionCache()
        /** Saída em buffer duplo: o exibido nunca é mutado. */
        val outputs = arrayOfNulls<Bitmap>(2)
    }

    /**
     * Caches da prévia (worker-confinados): borrão da região da
     * cápsula e mapa de amostragem fatorado. Buffers vêm do [PixelBufferPool] e voltam
     * pra ele ao serem substituídos; o que estiver aqui na saída da
     * composição é só solto (GC), sem reciclar nada exibido.
     */
    private class GlassRegionCache {
        var blurContentVersion = -1
        var blurRadius = -1
        var blurLeft = -1
        var blurTop = -1
        var blurWidth = 0
        var blurHeight = 0
        var blurred: IntArray? = null

        var mapKey: MapKey? = null
        /** 4 floats/pixel: nx, ny, bend, especular; nx NaN = fora. */
        var map: FloatArray? = null
    }

    /**
     * O que define o mapa: só geometria. As forças (refração/
     * dispersão/brilho) entram na amostragem a partir da normal e
     * do bend guardados — arrastar esses sliders reusa o mapa.
     */
    private data class MapKey(
        val dstLeft: Int, val dstTop: Int, val dstW: Int, val dstH: Int,
        val outOffsetX: Int, val outOffsetY: Int,
        val left: Float, val top: Float, val width: Float,
        val height: Float, val radius: Float,
    )

    /**
     * Uma passada da prévia em [Dispatchers.Default]: mesma fórmula
     * da exportação, só na região da pílula, com a fonte limitada a
     * [cap]px de largura (interativo também limita a altura a
     * 2×[cap] pra foto panorâmica vertical não estourar o passe).
     * Fonte escalada e saída são reutilizadas entre ticks. O passe
     * INTERATIVO não aborta por geração nova (era o delay do
     * arrasto: cada tick matava a passada antes de publicar); ele
     * termina, publica e o canal conflated entrega o valor mais
     * novo pro passe seguinte. Só aborta se a foto trocar ou a
     * tela sair. O REFINADO aborta por geração (ninguém espera por
     * ele com o dedo no slider). Qualquer falha devolve null e a
     * cápsula vira véu+borda — nunca crash. A matriz de cor entra
     * pelo colorFilter da Image que exibe este bitmap, como antes.
     */
    private suspend fun processCapsulePreview(
        state: CapsulePreviewState,
        job: CapsuleJob,
        cap: Int,
        refined: Boolean,
    ): Bitmap? {
        val shouldAbort = {
            state.disposed || state.lastBitmap !== job.bitmap ||
                (refined && job.generation != state.generation.get())
        }
        return try {
            withContext(Dispatchers.Default) {
                if (shouldAbort() || job.bitmap.isRecycled) return@withContext null
                val slot = if (refined) state.refined else state.interactive
                val scale = if (refined) {
                    min(1f, cap.toFloat() / job.bitmap.width)
                } else {
                    min(
                        min(1f, cap.toFloat() / job.bitmap.width),
                        (cap * 2).toFloat() / job.bitmap.height,
                    )
                }
                val targetW = max(1, (job.bitmap.width * scale).roundToInt())
                val targetH = max(1, (job.bitmap.height * scale).roundToInt())
                var scaled = slot.scaled
                if (scaled == null || scaled.isRecycled ||
                    scaled.width != targetW || scaled.height != targetH
                ) {
                    // Só o worker usa a fonte escalada (nunca exibida):
                    // reciclar a antiga é seguro aqui.
                    scaled?.takeIf { !it.isRecycled }?.recycle()
                    scaled = Bitmap.createBitmap(
                        targetW, targetH, Bitmap.Config.ARGB_8888,
                    )
                    slot.scaled = scaled
                    slot.drawnForBitmap = null
                }
                if (job.sourceChanged || slot.drawnForBitmap !== job.bitmap) {
                    // Snapshot próprio: a foto pode ser HARDWARE
                    // (Home) ou o buffer duplo da prévia de pixels
                    // do editor, que outra passada pode mutar depois.
                    android.graphics.Canvas(scaled).drawBitmap(
                        job.bitmap, null,
                        android.graphics.Rect(0, 0, targetW, targetH),
                        Paint(Paint.FILTER_BITMAP_FLAG),
                    )
                    slot.contentVersion++
                    slot.drawnForBitmap = job.bitmap
                    if (job.generation != state.generation.get()) {
                        // Snapshot pode ter lido a foto no meio de uma
                        // mutação: publica este quadro mesmo assim
                        // (arrasto não espera) e força redesenho na
                        // próxima passada.
                        slot.drawnForBitmap = null
                    }
                    if (shouldAbort()) return@withContext null
                }
                val g = geometry(
                    scaled.width.toFloat(), scaled.height.toFloat(), job.options,
                )
                val regionW = max(1, g.width.roundToInt())
                val regionH = max(1, g.height.roundToInt())
                // Escreve no slot que NÃO está exibido.
                val outIndex = if (slot.outputs[0] === state.displayed) 1 else 0
                var region = slot.outputs[outIndex]
                if (region == null || region.isRecycled ||
                    region.width != regionW || region.height != regionH
                ) {
                    // Sem reciclar: pode ter sido exibido no quadro
                    // anterior e ainda estar em desenho na GPU.
                    region = Bitmap.createBitmap(
                        regionW, regionH, Bitmap.Config.ARGB_8888,
                    )
                    slot.outputs[outIndex] = region
                }
                // Fundo da região = foto (cantos fora do SDF ficam
                // assim, recortados pela forma na exibição).
                android.graphics.Canvas(region).drawBitmap(
                    scaled,
                    android.graphics.Rect(
                        g.left.roundToInt(), g.top.roundToInt(),
                        min(scaled.width, g.left.roundToInt() + regionW),
                        min(scaled.height, g.top.roundToInt() + regionH),
                    ),
                    android.graphics.Rect(
                        0, 0,
                        min(regionW, scaled.width - g.left.roundToInt()),
                        min(regionH, scaled.height - g.top.roundToInt()),
                    ),
                    null,
                )
                renderGlassRegion(
                    scaled, region, g, job.options, FloatArray(0),
                    outOffsetX = -g.left.roundToInt(),
                    outOffsetY = -g.top.roundToInt(),
                    cache = slot.cache,
                    contentVersion = slot.contentVersion,
                    shouldAbort = shouldAbort,
                )
                if (shouldAbort() && refined) null else region
            }
        } catch (e: CancellationException) {
            // Abort de passada velha não é erro; cancelamento do
            // worker (sair da tela) propaga.
            if (shouldAbort()) null else throw e
        } catch (e: OutOfMemoryError) {
            null
        } catch (e: Exception) {
            null
        }
    }

    override fun renderExport(
        context: Context, photo: Bitmap, exif: ExifData,
        colorMatrixValues: FloatArray, logo: LogoChoice,
    ): Bitmap {
        val o = FrameOptionsStore.current.glassCapsule
        val photoW = photo.width.toFloat()
        val photoH = photo.height.toFloat()
        val g = geometry(photoW, photoH, o)
        val out = Bitmap.createBitmap(photo.width, photo.height, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(out)
        canvas.drawPhoto(photo, 0f, 0f, photoW, photoH, colorMatrixValues)

        // Região da cápsula em CPU, mesma fórmula do AGSL.
        renderGlassRegion(photo, out, g, o, colorMatrixValues)

        val lum = regionLuminance(photo, g, photoW, photoH)
        val dark = lum < 0.55f
        val veilColor = if (dark) {
            (0xFF000000).toInt()
        } else {
            (0xFFFFFFFF).toInt()
        }
        val veilAlpha = if (dark) {
            0.02f + (0.55f - lum) * 0.08f
        } else {
            0.03f + (lum - 0.55f) * 0.10f
        }
        val rect = RectF(g.left, g.top, g.right, g.bottom)
        canvas.drawRoundRect(rect, g.radius, g.radius, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = veilColor
            alpha = (veilAlpha * 255).roundToInt()
        })
        // Brilho só nas faixas de cima/baixo (centro limpo) —
        // mesmos stops/alphas do gradiente da prévia (paridade).
        canvas.drawRoundRect(rect, g.radius, g.radius, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, g.top, 0f, g.bottom,
                intArrayOf(
                    ((0.16f * o.highlight / 100f * 255).roundToInt() shl 24) or 0xFFFFFF,
                    0x00000000,
                    0x00000000,
                    ((0.04f * 255).roundToInt() shl 24),
                ),
                floatArrayOf(0f, 0.22f, 0.82f, 1f),
                Shader.TileMode.CLAMP,
            )
        })
        // Borda clara superior (fio de luz do vidro).
        canvas.drawRoundRect(rect, g.radius, g.radius, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = max(2f, photoW * 0.0022f)
            color = 0xFFFFFFFF.toInt()
            alpha = 115
        })

        val ink = if (dark) 0xFFFFFFFF.toInt() else 0xFF111111.toInt()
        val pad = g.width * 0.045f
        val devicePaint = textPaint(g.height * 0.30f, ink, bold = true, exifText = false).apply {
            setShadowLayer(g.height * 0.03f, 0f, g.height * 0.012f, if (dark) 0x66000000 else 0x33FFFFFF)
        }
        val paramsPaint = textPaint(g.height * 0.24f, ink, medium = true, exifText = false).apply {
            alpha = 235
            setShadowLayer(g.height * 0.03f, 0f, g.height * 0.012f, if (dark) 0x66000000 else 0x33FFFFFF)
        }
        val params = exif.paramsLine
        val paramsW = if (params.isEmpty()) 0f else {
            fitText(params, paramsPaint, g.width * 0.42f)
            paramsPaint.measureText(params)
        }
        val logoH = g.height * 0.44f
        val logoW = brandMarkWidth(logo, logoH, g.width * 0.20f)
        val deviceRoom = g.width - pad * 2 - paramsW -
            (if (logoW > 0f) logoW + g.width * 0.02f else 0f) -
            (if (paramsW > 0f) g.width * 0.03f else 0f)
        val device = fitText(exif.deviceLabel ?: "LenzFrame", devicePaint, deviceRoom)
        val deviceW = devicePaint.measureText(device)
        canvas.drawTextCenteredY(device, g.left + pad, g.centerY, devicePaint)
        if (logoW > 0f) {
            canvas.drawBrandMark(
                context, logo,
                g.left + pad + deviceW + g.width * 0.02f + logoW / 2f,
                g.centerY, logoH, g.width * 0.20f,
            )
        }
        if (params.isNotEmpty()) {
            canvas.drawTextCenteredY(
                params, g.right - pad - paramsW, g.centerY, paramsPaint,
            )
        }
        return out
    }

    /**
     * Núcleo CPU: para cada pixel da cápsula, SDF + normal deslocam
     * a amostragem da foto (já com a matriz de cor), canais com
     * deslocamento extra (dispersão), fonte pré-borrada (desfoque) e
     * especular de borda (brilho). Só o bounding box, em faixas
     * paralelas no pool compartilhado ([PixelWork], sem spawn de
     * Thread por passada); fora da cápsula nada muda. Fórmula e
     * constantes idênticas na prévia e na exportação — o que muda é
     * só resolução da fonte e, na prévia ([cache] != null), reuso:
     * borrão da região em cache (só reborra quando desfoque, foto
     * ou geometria mudam) e mapa fatorado em cache (só refaz quando
     * a geometria muda; refração/dispersão/brilho/desfoque reusam).
     * [shouldAbort] (geração velha) interrompe entre faixas/linhas.
     */
    private fun renderGlassRegion(
        photo: Bitmap, out: Bitmap, g: Geom,
        o: GlassCapsuleOptions, matrix: FloatArray,
        outOffsetX: Int = 0, outOffsetY: Int = 0,
        cache: GlassRegionCache? = null,
        contentVersion: Int = -1,
        shouldAbort: () -> Boolean = { false },
    ) {
        val f = Forces(o, g.height)
        val dstLeft = max(0, g.left.roundToInt() + outOffsetX)
        val dstTop = max(0, g.top.roundToInt() + outOffsetY)
        val dstRight = min(out.width, g.right.roundToInt() + outOffsetX)
        val dstBottom = min(out.height, g.bottom.roundToInt() + outOffsetY)
        val dstW = dstRight - dstLeft
        val dstH = dstBottom - dstTop
        if (dstW <= 0 || dstH <= 0) return

        // Fonte borrada. Na prévia, só a região da cápsula com a
        // margem MÁXIMA (0,95 da altura, acima da soma das forças
        // máximas 0,65 + 0,11 + 0,10 = 0,86) fica borrada em cache: dá o mesmo
        // pixel da foto inteira (o clamp de borda da região nunca
        // é alcançado), a margem fixa faz refração/dispersão/
        // brilho reusarem o borrão, e arrastar o desfoque reborra
        // só a região (~1/4 dos pixels da fonte interativa).
        // Região grande demais e exportação usam a margem exata
        // das forças atuais, sem cache, como antes.
        val blurRadius = if (f.blurPx > 0.5f) {
            f.blurPx.roundToInt().coerceIn(1, 64)
        } else {
            0
        }
        var releaseBlurred: IntArray? = null
        val blurred: IntArray
        val srcLeft: Int
        val srcTop: Int
        val srcW: Int
        val srcH: Int
        val cacheMargin = (g.height * 0.95f).roundToInt() + 4
        val cacheLeft = max(0, g.left.roundToInt() - cacheMargin)
        val cacheTop = max(0, g.top.roundToInt() - cacheMargin)
        val cacheRight = min(photo.width, g.right.roundToInt() + cacheMargin)
        val cacheBottom = min(photo.height, g.bottom.roundToInt() + cacheMargin)
        if (cache != null && matrix.size < 20 &&
            (cacheRight - cacheLeft).toLong() * (cacheBottom - cacheTop) <=
                MAX_CACHED_SOURCE_PIXELS
        ) {
            srcLeft = cacheLeft
            srcTop = cacheTop
            srcW = cacheRight - cacheLeft
            srcH = cacheBottom - cacheTop
            val cached = cache.blurred
            if (cached != null &&
                cache.blurContentVersion == contentVersion &&
                cache.blurRadius == blurRadius &&
                cache.blurLeft == srcLeft && cache.blurTop == srcTop &&
                cache.blurWidth == srcW && cache.blurHeight == srcH
            ) {
                blurred = cached
            } else {
                val raw = PixelBufferPool.acquireInts(srcW * srcH)
                try {
                    photo.getPixels(raw, 0, srcW, srcLeft, srcTop, srcW, srcH)
                    blurred = if (blurRadius > 0) {
                        boxBlur(raw, srcW, srcH, blurRadius, shouldAbort)
                    } else {
                        raw
                    }
                } catch (e: Throwable) {
                    if (blurRadius > 0) PixelBufferPool.releaseInts(raw)
                    throw e
                }
                if (blurRadius > 0) PixelBufferPool.releaseInts(raw)
                // Só troca o cache com o borrão pronto: abort no meio
                // não envenena o cache anterior.
                val old = cache.blurred
                cache.blurred = blurred
                cache.blurContentVersion = contentVersion
                cache.blurRadius = blurRadius
                cache.blurLeft = srcLeft
                cache.blurTop = srcTop
                cache.blurWidth = srcW
                cache.blurHeight = srcH
                if (old !== blurred) PixelBufferPool.releaseInts(old)
            }
        } else {
            val margin = (f.refractionPx + f.dispersionPx + f.blurPx + 4f)
                .roundToInt()
            srcLeft = max(0, g.left.roundToInt() - margin)
            srcTop = max(0, g.top.roundToInt() - margin)
            val srcRight = min(photo.width, g.right.roundToInt() + margin)
            val srcBottom = min(photo.height, g.bottom.roundToInt() + margin)
            srcW = srcRight - srcLeft
            srcH = srcBottom - srcTop
            if (srcW <= 0 || srcH <= 0) return
            val src = PixelBufferPool.acquireInts(srcW * srcH)
            try {
                photo.getPixels(src, 0, srcW, srcLeft, srcTop, srcW, srcH)
                // Matriz de cor na fonte (mesma da foto desenhada).
                applyMatrix(src, matrix, srcW * srcH)
                blurred = if (blurRadius > 0) {
                    boxBlur(src, srcW, srcH, blurRadius, shouldAbort)
                } else {
                    src
                }
            } catch (e: Throwable) {
                PixelBufferPool.releaseInts(src)
                throw e
            }
            if (blurRadius > 0) PixelBufferPool.releaseInts(src)
            releaseBlurred = blurred
        }

        val dst = PixelBufferPool.acquireInts(dstW * dstH)
        // Mapa de amostragem: acerto = só reamostrar; erro = calcular
        // e guardar. Sem cache (exportação) calcula direto, sem mapa.
        val mapKey = if (cache != null) {
            MapKey(
                dstLeft, dstTop, dstW, dstH, outOffsetX, outOffsetY,
                g.left, g.top, g.width, g.height, g.radius,
            )
        } else {
            null
        }
        val cachedMap = if (cache != null && cache.mapKey == mapKey) {
            cache.map
        } else {
            null
        }
        val buildingMap = if (cache != null && cachedMap == null) {
            PixelBufferPool.acquireFloats(dstW * dstH * 4)
        } else {
            null
        }
        try {
            out.getPixels(dst, 0, dstW, dstLeft, dstTop, dstW, dstH)
            // Faixa da borda (v0.61): só os 0,20× a altura junto
            // ao fio refratam — os ~60% centrais da altura (e o
            // miolo das pontas) têm bend EXATAMENTE 0, imagem
            // intocada e nítida. Era 0,52× (cápsula toda).
            val band = max(3f, g.height * 0.20f)
            val cx = g.left + g.width / 2f
            val cy = g.top + g.height / 2f
            val innerX = g.width / 2f - g.radius
            val innerY = g.height / 2f - g.radius
            val bands = min(PixelWork.threads, dstH)
            val chunk = (dstH + bands - 1) / bands
            PixelWork.runTasks(bands, shouldAbort) { t ->
                val y0 = t * chunk
                val y1 = min(dstH, y0 + chunk)
                for (dy in y0 until y1) {
                    if (shouldAbort()) {
                        throw CancellationException("passada velha")
                    }
                    val py = dstTop - outOffsetY + dy + 0.5f
                    for (dx in 0 until dstW) {
                        val i = dy * dstW + dx
                        val px = dstLeft - outOffsetX + dx + 0.5f
                        val nx: Float
                        val ny: Float
                        val bend: Float
                        val specFactor: Float
                        if (cachedMap != null) {
                            val m = i * 4
                            nx = cachedMap[m]
                            if (nx.isNaN()) continue
                            ny = cachedMap[m + 1]
                            bend = cachedMap[m + 2]
                            specFactor = cachedMap[m + 3]
                        } else {
                            // SDF do retângulo arredondado + normal
                            // externa (inline: sem Triple por pixel).
                            val qx = abs(px - cx) - innerX
                            val qy = abs(py - cy) - innerY
                            val ox = max(qx, 0f)
                            val oy = max(qy, 0f)
                            val d = sqrt(ox * ox + oy * oy) +
                                min(max(qx, qy), 0f) - g.radius
                            if (d > 0f) {
                                if (buildingMap != null) {
                                    buildingMap[i * 4] = Float.NaN
                                }
                                continue
                            }
                            val closestX = px.coerceIn(cx - innerX, cx + innerX)
                            val closestY = py.coerceIn(cy - innerY, cy + innerY)
                            var ux = px - closestX
                            var uy = py - closestY
                            val len = sqrt(ux * ux + uy * uy)
                            if (len > 0.001f) {
                                ux /= len; uy /= len
                            } else {
                                ux = 0f; uy = -1f
                            }
                            nx = ux
                            ny = uy
                            // u: 0 no limite interno da faixa (e em
                            // todo o centro), 1 no fio da borda.
                            val u = (1f + d / band).coerceIn(0f, 1f)
                            // Perfil do bend: smoothstep^1,5 —
                            // derivada ZERO nas duas pontas (sem
                            // degrau/linha onde a faixa começa nem
                            // no fio) e concentrado perto da borda:
                            // a 0,15×H do fio bend ≈ 0,06, a 0,10×H
                            // ≈ 0,35, a 0,05×H ≈ 0,78, no fio = 1.
                            // Transição suave, sem bandas; a dobra
                            // forte fica na faixa da borda. Polinômio
                            // + 1 sqrt (mais barato que os pow).
                            val s = u * u * (3f - 2f * u)
                            bend = s * sqrt(s)
                            // Especular na mesma faixa: fresnel × luz
                            // de cima/esquerda (fator sem o brilho:
                            // brilho entra na amostragem, então o
                            // mapa serve pra qualquer valor do
                            // slider). u² suave + u⁸ fio de luz.
                            val facing = max(0f, nx * -0.33f + ny * -0.94f)
                            val u2 = u * u
                            val u4 = u2 * u2
                            specFactor = u2 * facing * facing * 0.26f +
                                u4 * u4 * (0.35f + 0.65f * facing) * 0.30f
                            if (buildingMap != null) {
                                val m = i * 4
                                buildingMap[m] = nx
                                buildingMap[m + 1] = ny
                                buildingMap[m + 2] = bend
                                buildingMap[m + 3] = specFactor
                            }
                        }
                        // Forças aplicadas aqui (mapa fatorado):
                        // mesma fórmula de antes, sem refazer o mapa
                        // ao arrastar refração/dispersão.
                        val gx = px - nx * f.refractionPx * bend
                        val gy = py - ny * f.refractionPx * bend
                        val disp = f.dispersionPx * bend
                        val dispX = nx * disp
                        val dispY = ny * disp
                        val r = sample(blurred, srcW, srcH, srcLeft, srcTop,
                            gx + dispX, gy + dispY, 16)
                        val gg = sample(blurred, srcW, srcH, srcLeft, srcTop,
                            gx, gy, 8)
                        val b = sample(blurred, srcW, srcH, srcLeft, srcTop,
                            gx - dispX, gy - dispY, 0)
                        val add = (specFactor * f.highlight * 255f).roundToInt()
                        dst[i] = (0xFF shl 24) or
                            (min(255, r + add) shl 16) or
                            (min(255, gg + add) shl 8) or
                            min(255, b + add)
                    }
                }
            }
            out.setPixels(dst, 0, dstW, dstLeft, dstTop, dstW, dstH)
            if (cache != null && buildingMap != null) {
                val old = cache.map
                cache.map = buildingMap
                cache.mapKey = mapKey
                if (old !== buildingMap) PixelBufferPool.releaseFloats(old)
            }
        } catch (e: Throwable) {
            // Mapa pela metade não entra no cache.
            if (buildingMap != null && cache?.map !== buildingMap) {
                PixelBufferPool.releaseFloats(buildingMap)
            }
            throw e
        } finally {
            PixelBufferPool.releaseInts(dst)
            PixelBufferPool.releaseInts(releaseBlurred)
        }
    }

    /** Teto da fonte borrada em cache (2 MP = 8 MB por nível). */
    private const val MAX_CACHED_SOURCE_PIXELS = 2_000_000L

    /** Amostra bilinear de um canal da fonte deslocada. */
    private fun sample(
        src: IntArray, srcW: Int, srcH: Int,
        srcLeft: Int, srcTop: Int, x: Float, y: Float, shift: Int,
    ): Int {
        val fx = (x - srcLeft - 0.5f).coerceIn(0f, (srcW - 1).toFloat())
        val fy = (y - srcTop - 0.5f).coerceIn(0f, (srcH - 1).toFloat())
        val x0 = fx.toInt()
        val y0 = fy.toInt()
        val x1 = min(srcW - 1, x0 + 1)
        val y1 = min(srcH - 1, y0 + 1)
        val tx = fx - x0
        val ty = fy - y0
        val row0 = y0 * srcW
        val row1 = y1 * srcW
        val top = ((src[row0 + x0] shr shift) and 0xFF) * (1 - tx) +
            ((src[row0 + x1] shr shift) and 0xFF) * tx
        val bottom = ((src[row1 + x0] shr shift) and 0xFF) * (1 - tx) +
            ((src[row1 + x1] shr shift) and 0xFF) * tx
        return (top * (1 - ty) + bottom * ty).roundToInt()
    }

    private fun applyMatrix(pixels: IntArray, m: FloatArray, count: Int) {
        if (m.size < 20) return
        // Só os [count] primeiros: buffer do pool pode ser maior.
        for (i in 0 until count) {
            val px = pixels[i]
            val r = ((px shr 16) and 0xFF).toFloat()
            val g = ((px shr 8) and 0xFF).toFloat()
            val b = (px and 0xFF).toFloat()
            val a = ((px ushr 24) and 0xFF).toFloat()
            val nr = (m[0] * r + m[1] * g + m[2] * b + m[3] * a + m[4]).roundToInt().coerceIn(0, 255)
            val ng = (m[5] * r + m[6] * g + m[7] * b + m[8] * a + m[9]).roundToInt().coerceIn(0, 255)
            val nb = (m[10] * r + m[11] * g + m[12] * b + m[13] * a + m[14]).roundToInt().coerceIn(0, 255)
            pixels[i] = (0xFF shl 24) or (nr shl 16) or (ng shl 8) or nb
        }
    }

    /**
     * Box blur separável (2 passes ≈ gaussiano), mesmo algoritmo de
     * antes, agora em faixas paralelas (linhas no passe horizontal,
     * colunas no vertical — cada linha/coluna é independente, saída
     * idêntica) e com buffers do pool. [src] NÃO é consumido: quem
     * chama libera. O retorno é buffer do pool (quem chama libera
     * ou guarda em cache). Abort libera os intermediários.
     */
    private fun boxBlur(
        src: IntArray, w: Int, h: Int, radius: Int,
        shouldAbort: () -> Boolean = { false },
    ): IntArray {
        var current = src
        try {
            repeat(2) {
                val tmp = PixelBufferPool.acquireInts(w * h)
                try {
                    val rowBands = min(PixelWork.threads, h)
                    val rowChunk = (h + rowBands - 1) / rowBands
                    PixelWork.runTasks(rowBands, shouldAbort) { t ->
                        val y0 = t * rowChunk
                        val y1 = min(h, y0 + rowChunk)
                        for (y in y0 until y1) {
                            if (shouldAbort()) {
                                throw CancellationException("passada velha")
                            }
                            var sr = 0; var sg = 0; var sb = 0
                            val row = y * w
                            for (x in -radius..radius) {
                                val px = current[row + x.coerceIn(0, w - 1)]
                                sr += (px shr 16) and 0xFF
                                sg += (px shr 8) and 0xFF
                                sb += px and 0xFF
                            }
                            val n = radius * 2 + 1
                            for (x in 0 until w) {
                                tmp[row + x] = (0xFF shl 24) or
                                    ((sr / n) shl 16) or
                                    ((sg / n) shl 8) or (sb / n)
                                val outPx = current[
                                    row + (x - radius).coerceIn(0, w - 1)
                                ]
                                val inPx = current[
                                    row + (x + radius + 1).coerceIn(0, w - 1)
                                ]
                                sr += ((inPx shr 16) and 0xFF) -
                                    ((outPx shr 16) and 0xFF)
                                sg += ((inPx shr 8) and 0xFF) -
                                    ((outPx shr 8) and 0xFF)
                                sb += (inPx and 0xFF) - (outPx and 0xFF)
                            }
                        }
                    }
                    val outArr = PixelBufferPool.acquireInts(w * h)
                    try {
                        val colBands = min(PixelWork.threads, w)
                        val colChunk = (w + colBands - 1) / colBands
                        PixelWork.runTasks(colBands, shouldAbort) { t ->
                            val x0 = t * colChunk
                            val x1 = min(w, x0 + colChunk)
                            for (x in x0 until x1) {
                                if (shouldAbort()) {
                                    throw CancellationException("passada velha")
                                }
                                var sr = 0; var sg = 0; var sb = 0
                                for (y in -radius..radius) {
                                    val px = tmp[y.coerceIn(0, h - 1) * w + x]
                                    sr += (px shr 16) and 0xFF
                                    sg += (px shr 8) and 0xFF
                                    sb += px and 0xFF
                                }
                                val n = radius * 2 + 1
                                for (y in 0 until h) {
                                    outArr[y * w + x] = (0xFF shl 24) or
                                        ((sr / n) shl 16) or
                                        ((sg / n) shl 8) or (sb / n)
                                    val outPx = tmp[
                                        (y - radius).coerceIn(0, h - 1) * w + x
                                    ]
                                    val inPx = tmp[
                                        (y + radius + 1).coerceIn(0, h - 1) * w + x
                                    ]
                                    sr += ((inPx shr 16) and 0xFF) -
                                        ((outPx shr 16) and 0xFF)
                                    sg += ((inPx shr 8) and 0xFF) -
                                        ((outPx shr 8) and 0xFF)
                                    sb += (inPx and 0xFF) - (outPx and 0xFF)
                                }
                            }
                        }
                    } catch (e: Throwable) {
                        PixelBufferPool.releaseInts(outArr)
                        throw e
                    }
                    if (current !== src) PixelBufferPool.releaseInts(current)
                    current = outArr
                } finally {
                    PixelBufferPool.releaseInts(tmp)
                }
            }
            return current
        } catch (e: Throwable) {
            if (current !== src) PixelBufferPool.releaseInts(current)
            throw e
        }
    }

}

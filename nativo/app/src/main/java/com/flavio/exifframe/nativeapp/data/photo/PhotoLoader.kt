package com.flavio.exifframe.nativeapp.data.photo

import android.app.ActivityManager
import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import androidx.exifinterface.media.ExifInterface
import com.flavio.exifframe.nativeapp.data.exif.ExifData
import com.flavio.exifframe.nativeapp.data.exif.ExifReader

/** Foto carregada pra prévia: bitmap em tamanho de tela + EXIF lido. */
data class LoadedPhoto(
    val bitmap: Bitmap,
    val exif: ExifData,
)

/**
 * Falha ao abrir a foto, com código de diagnóstico no espírito do app
 * atual (F-DECODE, F-HEIC-...): o código vai pra tela e pro
 * Diagnóstico, pra falha ser identificável pelo print.
 */
class PhotoLoadException(val code: String, message: String, cause: Throwable? = null) :
    Exception("$message ($code)", cause)

/**
 * Carrega a foto escolhida: prévia amostrada (pra foto grande não estourar a
 * memória) e, na exportação, resolução original. Nos dois casos já girada
 * conforme a orientação EXIF, junto com os dados EXIF.
 *
 * HEIC/HEIF: o Android decodifica HEIF a partir da API 28 onde há codec
 * HEVC no aparelho. Foto HEIC vai pelo ImageDecoder (que já aplica a
 * orientação EXIF nos pixels — por isso esse caminho NÃO gira de novo),
 * com BitmapFactory de reserva (aí a orientação é aplicada aqui). Sem
 * codec (API 26/27 ou aparelho sem HEVC), a abertura falha com
 * F-HEIC-UNSUPPORTED e mensagem amigável, em vez de tela vazia. O EXIF
 * do HEIC é lido pelo androidx ExifInterface, que suporta HEIF — a
 * exportação JPG/PNG copia o EXIF como nas outras fotos.
 */
object PhotoLoader {

    /**
     * Tetos de memória (celular fraco): a prévia NUNCA passa de
     * [previewMaxDimension] no lado maior — decodifica amostrada
     * (potência de 2, resultado em [teto, 2×teto)) e depois reduz
     * exato pro teto. Antes só a amostragem valia e uma foto de
     * 6399 px virava prévia de 3199 px (~30 MB) + cópias girada/
     * recortada/processada em cima. Tetos por classe de memória do
     * aparelho (memoryClass = heap padrão em MB, proxy da RAM):
     * low-RAM ou ≤128 MB → 1280; ≤256 MB → 1600; acima → 2048.
     * Pior caso quadrado: 1280²×4 B ≈ 6,5 MB; 2048²×4 B ≈ 16,8 MB.
     */
    fun previewMaxDimension(context: Context): Int {
        val am = context.getSystemService(ActivityManager::class.java)
        val memoryClass = am?.memoryClass ?: 256
        return when {
            am?.isLowRamDevice == true || memoryClass <= 128 -> 1280
            memoryClass <= 256 -> 1600
            else -> 2048
        }
    }

    /**
     * Amostragem inicial da exportação em aparelho fraco: só
     * pré-reduz em low-RAM ou heap grande ≤256 MB (nos demais, tenta
     * resolução original e o retry por OOM do Exporter decide — não
     * reduzir resolução de quem aguenta). Estimativa de pico:
     * bitmap de trabalho (1× a foto recortada) + cartão
     * ([cardAreaFactor]× — faixa/capa deixam o cartão maior que a
     * foto) + 0,4× de margem (achatar JPG/cópias), + 32 MB de
     * reserva (prévia/amostras/app); orçamento = 60% do
     * largeMemoryClass (largeHeap ligado no manifest).
     */
    fun exportStartSample(
        context: Context,
        width: Int,
        height: Int,
        cropFraction: Float,
        cardAreaFactor: Float = 1.2f,
    ): Int {
        if (width <= 0 || height <= 0) return 1
        val am = context.getSystemService(ActivityManager::class.java)
            ?: return 1
        if (!am.isLowRamDevice && am.largeMemoryClass > 256) return 1
        val budgetBytes = am.largeMemoryClass.toLong() * 1024 * 1024 * 3 / 5
        val photoBytes = (width.toLong() * height * 4 *
            cropFraction.coerceIn(0.01f, 1f)).toLong()
        val peakFactor = 1.4f + cardAreaFactor.coerceIn(1f, 3f)
        for (sample in intArrayOf(1, 2, 4, 8, 16)) {
            val peak = (photoBytes * peakFactor).toLong() /
                (sample * sample) + 32L * 1024 * 1024
            if (peak <= budgetBytes) return sample
        }
        return 16
    }

    /** Dimensões da foto sem decodificar (null se o formato recusar). */
    fun bounds(contentResolver: ContentResolver, uri: Uri): Pair<Int, Int>? {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        runCatching {
            contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            }
        }
        return if (opts.outWidth > 0 && opts.outHeight > 0) {
            opts.outWidth to opts.outHeight
        } else {
            null
        }
    }

    /**
     * [maxDimension] > 0 aperta o teto da prévia pro tamanho de
     * exibição (lado maior, px reais), nunca acima do teto por
     * classe de memória. Padrão 0 = comportamento atual (só o teto
     * por memória: 1280/1600/2048). Atenção: o bitmap de prévia
     * também alimenta o zoom da aba Recortar e a foto em tela
     * cheia — apertar aqui pode borrar essas vistas; o teto de
     * trabalho por pixel sem esse efeito é o
     * PhotoPipeline.processPreview(maxDimension).
     */
    fun load(context: Context, uri: Uri, maxDimension: Int = 0): LoadedPhoto {
        // Foto nova: solta os buffers ociosos do pool antes do pico
        // de decodificação (os em uso não são tocados).
        PixelBufferPool.clear()
        val contentResolver = context.contentResolver
        val exif = ExifReader.read(contentResolver, uri)
        // OOM na prévia não derruba o app: repete com teto menor
        // (1280 → 1024 → 768) e só então falha com código F-*.
        var cap = previewMaxDimension(context)
        if (maxDimension > 0) cap = minOf(cap, maxDimension)
        while (true) {
            try {
                val bitmap = decode(
                    contentResolver, uri, preview = true, sample = 1,
                    previewCap = cap,
                )
                return LoadedPhoto(bitmap = bitmap, exif = exif)
            } catch (e: OutOfMemoryError) {
                // Desce um degrau por vez (1280 → 1024 → 768 → 512);
                // com maxDimension pequeno o teto já nasce baixo e
                // ainda assim ganha um retry menor antes de falhar.
                cap = when {
                    cap > 1024 -> 1024
                    cap > 768 -> 768
                    cap > 512 -> 512
                    else -> throw PhotoLoadException(
                        "F-DECODE-OOM",
                        "Não consegui abrir esta foto: memória insuficiente.",
                        e,
                    )
                }
                System.gc()
            }
        }
    }

    /**
     * Foto pra exportação, já girada, decodificada com [sample] (1 =
     * resolução original). Quem chama (Exporter) é dono do retry: se
     * qualquer etapa estourar a memória, repete a exportação inteira com
     * sample maior (metade, um quarto, um oitavo) em vez de falhar.
     * OutOfMemoryError propaga de propósito — nada de engolir e devolver
     * foto sem girar ou menor sem avisar.
     */
    fun loadFullRes(contentResolver: ContentResolver, uri: Uri, sample: Int = 1): Bitmap {
        // Exportação é o pico de memória: devolve os buffers
        // ociosos da prévia (até 32 MB retidos) antes de decodificar
        // em resolução original. A prévia seguinte realoca uma vez
        // e o pool volta a aquecer.
        PixelBufferPool.clear()
        return decode(contentResolver, uri, preview = false, sample = sample)
    }

    /** A foto é HEIC/HEIF? Pelo tipo do provedor ou pela assinatura ftyp. */
    fun isHeif(contentResolver: ContentResolver, uri: Uri): Boolean {
        val type = runCatching { contentResolver.getType(uri) }.getOrNull()
        if (type == "image/heic" || type == "image/heif" ||
            type == "image/heic-sequence" || type == "image/heif-sequence"
        ) {
            return true
        }
        // Assinatura ISOBMFF: bytes 4–8 "ftyp", marca maior em 8–12.
        return runCatching {
            contentResolver.openInputStream(uri)?.use { stream ->
                val header = ByteArray(12)
                val read = stream.read(header)
                if (read < 12) return@use false
                val box = String(header, 4, 4, Charsets.US_ASCII)
                val brand = String(header, 8, 4, Charsets.US_ASCII)
                box == "ftyp" && brand in HEIF_BRANDS
            } ?: false
        }.getOrDefault(false)
    }

    private val HEIF_BRANDS = setOf(
        "heic", "heix", "hevc", "hevx", "heim", "heis", "hevm", "hevs",
        "mif1", "mif2", "msf1",
    )

    private fun decode(
        contentResolver: ContentResolver,
        uri: Uri,
        preview: Boolean,
        sample: Int,
        previewCap: Int = 1600,
    ): Bitmap {
        val heif = isHeif(contentResolver, uri)
        if (heif && Build.VERSION.SDK_INT < 28) {
            throw PhotoLoadException(
                "F-HEIC-UNSUPPORTED",
                "Este aparelho não abre fotos HEIC. Converta pra JPG ou " +
                    "escolha outra foto.",
            )
        }
        var failure: Throwable? = null
        if (heif && Build.VERSION.SDK_INT >= 28) {
            // ImageDecoder: HEIF nativo + orientação EXIF já aplicada.
            try {
                return capPreview(
                    decodeWithImageDecoder(
                        contentResolver, uri, preview, sample, previewCap,
                    ),
                    preview, previewCap,
                )
            } catch (e: OutOfMemoryError) {
                throw e
            } catch (e: Exception) {
                failure = e
            }
        }
        // Caminho geral (JPEG/PNG/WebP e reserva do HEIC): BitmapFactory
        // não gira pela orientação — quem gira é o applyOrientation.
        val orientation = ExifReader.readOrientation(contentResolver, uri)
        val bitmap = try {
            if (preview) {
                decodeSampled(contentResolver, uri, previewCap)
            } else {
                decodeWithSample(contentResolver, uri, sample)
            }
        } catch (e: OutOfMemoryError) {
            throw e
        } catch (e: Exception) {
            failure = e
            null
        }
        if (bitmap != null) {
            return capPreview(
                applyOrientation(bitmap, orientation), preview, previewCap,
            )
        }
        // Última reserva pra qualquer formato que o BitmapFactory recusou
        // (ex.: HEIF 10-bit): ImageDecoder na API 28+.
        if (!heif && Build.VERSION.SDK_INT >= 28) {
            try {
                return capPreview(
                    decodeWithImageDecoder(
                        contentResolver, uri, preview, sample, previewCap,
                    ),
                    preview, previewCap,
                )
            } catch (e: OutOfMemoryError) {
                throw e
            } catch (e: Exception) {
                failure = e
            }
        }
        if (heif) {
            throw PhotoLoadException(
                "F-HEIC-DECODE",
                "Não consegui abrir esta foto HEIC neste aparelho. " +
                    "Converta pra JPG ou escolha outra foto.",
                failure,
            )
        }
        throw PhotoLoadException(
            "F-DECODE",
            "Não consegui abrir esta foto.",
            failure,
        )
    }

    private fun decodeWithImageDecoder(
        contentResolver: ContentResolver,
        uri: Uri,
        preview: Boolean,
        sample: Int,
        previewCap: Int,
    ): Bitmap {
        val source = ImageDecoder.createSource(contentResolver, uri)
        return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            // Bitmap de software: o pipeline escreve pixel (Cor Pro) e
            // desenha em Canvas — bitmap de hardware não aceita.
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            if (preview) {
                var targetSample = 1
                while (info.size.width / (targetSample * 2) >= previewCap ||
                    info.size.height / (targetSample * 2) >= previewCap
                ) {
                    targetSample *= 2
                }
                decoder.setTargetSampleSize(targetSample)
            } else if (sample > 1) {
                decoder.setTargetSampleSize(sample)
            }
        }
    }

    private fun decodeWithSample(
        contentResolver: ContentResolver,
        uri: Uri,
        sample: Int,
    ): Bitmap? {
        // inMutable: o pipeline escreve pixel no bitmap de trabalho;
        // decodificar já mutável evita a cópia cheia do ensureMutable
        // na exportação (dois bitmaps de 50 MP vivos = ~400 MB).
        val opts = BitmapFactory.Options().apply {
            inSampleSize = sample
            inMutable = true
        }
        return contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, opts)
        }
    }

    /** Reduz exato pro teto da prévia (no-op fora da prévia/dentro do teto). */
    private fun capPreview(bitmap: Bitmap, preview: Boolean, cap: Int): Bitmap {
        if (!preview) return bitmap
        val maxSide = maxOf(bitmap.width, bitmap.height)
        if (maxSide <= cap) return bitmap
        val scale = cap.toFloat() / maxSide
        val scaled = Bitmap.createScaledBitmap(
            bitmap,
            (bitmap.width * scale).toInt().coerceAtLeast(1),
            (bitmap.height * scale).toInt().coerceAtLeast(1),
            true,
        )
        if (scaled !== bitmap) bitmap.recycle()
        return scaled
    }

    private fun decodeSampled(
        contentResolver: ContentResolver,
        uri: Uri,
        previewCap: Int,
    ): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, bounds)
        }
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= previewCap ||
            bounds.outHeight / (sample * 2) >= previewCap
        ) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        return contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, opts)
        }
    }

    private fun applyOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.postRotate(90f); matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.postRotate(270f); matrix.postScale(-1f, 1f)
            }
            else -> return bitmap
        }
        // Só Exception cai pro bitmap sem girar; OutOfMemoryError sobe pra
        // exportação repetir amostrada (prévia amostrada quase nunca estoura).
        return try {
            val rotated = Bitmap.createBitmap(
                bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true,
            )
            if (rotated !== bitmap) bitmap.recycle()
            rotated
        } catch (e: Exception) {
            bitmap
        }
    }
}

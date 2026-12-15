package com.flavio.exifframe.nativeapp.data.export

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.exifinterface.media.ExifInterface
import androidx.core.content.FileProvider
import com.flavio.exifframe.nativeapp.data.colorpro.CorProState
import com.flavio.exifframe.nativeapp.data.adjust.Adjustments
import com.flavio.exifframe.nativeapp.data.adjust.PhotoPipeline
import com.flavio.exifframe.nativeapp.data.crop.CropState
import com.flavio.exifframe.nativeapp.data.exif.ExifData
import com.flavio.exifframe.nativeapp.data.photo.PhotoLoadException
import com.flavio.exifframe.nativeapp.data.photo.PhotoLoader
import com.flavio.exifframe.nativeapp.data.frame.FrameOptions
import com.flavio.exifframe.nativeapp.data.frame.FrameOptionsStore
import com.flavio.exifframe.nativeapp.data.watermark.Watermark
import com.flavio.exifframe.nativeapp.frames.FrameRenderer
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Formato de exportação, como no app atual ("JPG — qualidade máxima" / PNG). */
enum class ExportFormat(val label: String, val mimeType: String, val extension: String) {
    JPG("JPG — qualidade máxima", "image/jpeg", "jpg"),
    PNG("PNG", "image/png", "png"),
}

/**
 * Falha de exportação com código de diagnóstico (ex.: E-EXPORT-OOM,
 * E-EXPORT-CORPRO-IllegalStateException) — o código vai no aviso da tela
 * pra falha futura ser identificável pelo print, como os códigos do
 * app atual.
 */
class ExportException(val code: String, message: String, cause: Throwable? = null) :
    Exception("$message ($code)", cause)

data class ExportResult(
    val uri: Uri,
    val fileName: String,
    val width: Int,
    val height: Int,
    /** EXIF original copiado pro arquivo (só JPG; PNG não embute EXIF aqui). */
    val exifCopied: Boolean,
)

/**
 * Exportação em resolução original: decodifica a foto cheia, aplica o
 * recorte nos pixels originais (pipeline: recorte → filtro → ajustes →
 * Cor Pro → moldura), desenha a moldura em Canvas, salva na galeria
 * (Pictures/LenzFrame) via MediaStore —
 * sem permissão de armazenamento no Android moderno — e copia o EXIF
 * original pro JPG exportado.
 *
 * Limites conhecidos da cópia de EXIF:
 * - PNG não recebe EXIF (o formato até suporta, mas a biblioteca não grava).
 * - Miniatura embutida e MakerNote do fabricante não são copiados.
 * - GPS só vai se o seletor de fotos tiver liberado a localização na leitura.
 * - Orientação é gravada como normal (1), porque os pixels já saem girados;
 *   dimensões são as do cartão exportado, não as da foto original.
 */
object Exporter {

    /** Matriz identidade: cor já aplicada nos pixels (Cor Pro ativa). */
    private val IDENTITY_MATRIX = floatArrayOf(
        1f, 0f, 0f, 0f, 0f,
        0f, 1f, 0f, 0f, 0f,
        0f, 0f, 1f, 0f, 0f,
        0f, 0f, 0f, 1f, 0f,
    )

    /** Tags GPS (puladas quando "Remover GPS ao exportar" está ligado). */
    private val GPS_TAGS = setOf(
        ExifInterface.TAG_GPS_LATITUDE,
        ExifInterface.TAG_GPS_LATITUDE_REF,
        ExifInterface.TAG_GPS_LONGITUDE,
        ExifInterface.TAG_GPS_LONGITUDE_REF,
        ExifInterface.TAG_GPS_ALTITUDE,
        ExifInterface.TAG_GPS_ALTITUDE_REF,
        ExifInterface.TAG_GPS_TIMESTAMP,
        ExifInterface.TAG_GPS_DATESTAMP,
        ExifInterface.TAG_GPS_PROCESSING_METHOD,
    )

    /** Tags copiadas da foto original pro JPG exportado, quando existem. */
    private val COPIED_TAGS = listOf(
        ExifInterface.TAG_MAKE,
        ExifInterface.TAG_MODEL,
        ExifInterface.TAG_SOFTWARE,
        ExifInterface.TAG_IMAGE_DESCRIPTION,
        ExifInterface.TAG_ARTIST,
        ExifInterface.TAG_COPYRIGHT,
        ExifInterface.TAG_USER_COMMENT,
        ExifInterface.TAG_DATETIME,
        ExifInterface.TAG_DATETIME_ORIGINAL,
        ExifInterface.TAG_DATETIME_DIGITIZED,
        ExifInterface.TAG_OFFSET_TIME,
        ExifInterface.TAG_OFFSET_TIME_ORIGINAL,
        ExifInterface.TAG_OFFSET_TIME_DIGITIZED,
        ExifInterface.TAG_EXPOSURE_TIME,
        ExifInterface.TAG_F_NUMBER,
        ExifInterface.TAG_PHOTOGRAPHIC_SENSITIVITY,
        ExifInterface.TAG_ISO_SPEED_RATINGS,
        ExifInterface.TAG_ISO_SPEED,
        ExifInterface.TAG_FOCAL_LENGTH,
        ExifInterface.TAG_FOCAL_LENGTH_IN_35MM_FILM,
        ExifInterface.TAG_LENS_MAKE,
        ExifInterface.TAG_LENS_MODEL,
        ExifInterface.TAG_FLASH,
        ExifInterface.TAG_WHITE_BALANCE,
        ExifInterface.TAG_EXPOSURE_PROGRAM,
        ExifInterface.TAG_EXPOSURE_MODE,
        ExifInterface.TAG_METERING_MODE,
        ExifInterface.TAG_LIGHT_SOURCE,
        ExifInterface.TAG_COLOR_SPACE,
        ExifInterface.TAG_SCENE_CAPTURE_TYPE,
        ExifInterface.TAG_GPS_LATITUDE,
        ExifInterface.TAG_GPS_LATITUDE_REF,
        ExifInterface.TAG_GPS_LONGITUDE,
        ExifInterface.TAG_GPS_LONGITUDE_REF,
        ExifInterface.TAG_GPS_ALTITUDE,
        ExifInterface.TAG_GPS_ALTITUDE_REF,
        ExifInterface.TAG_GPS_TIMESTAMP,
        ExifInterface.TAG_GPS_DATESTAMP,
        ExifInterface.TAG_GPS_PROCESSING_METHOD,
    )

    /**
     * Exporta a foto com a moldura. Roda fora da thread principal (quem chama
     * decide o dispatcher). Memória: tenta resolução original; se qualquer
     * etapa estourar a memória (foto gigante + Cor Pro + cartão), repete a
     * exportação inteira amostrada (metade, um quarto, um oitavo) em vez de
     * falhar. Erro final vira [ExportException] com código de diagnóstico.
     */
    fun export(
        context: Context,
        photoUri: Uri,
        frame: FrameRenderer,
        exif: ExifData,
        colorMatrixValues: FloatArray,
        format: ExportFormat,
        logo: com.flavio.exifframe.nativeapp.data.logo.LogoChoice,
        crop: CropState = CropState(),
        corPro: CorProState = CorProState.Default,
        jpgQuality: Int = 100,
        adjustments: Adjustments = Adjustments.Identity,
        watermark: Watermark = Watermark(),
        removeGps: Boolean = false,
        // Opções da aba Moldura capturadas no clique: o desenho do
        // cartão lê ESTE snapshot (via override da thread), nunca o
        // estado global que pode mudar durante a exportação.
        frameOptions: FrameOptions = FrameOptionsStore.current,
    ): ExportResult {
        // Aparelho fraco (low-RAM/heap pequeno) já começa amostrado
        // pela estimativa de pico; nos demais, resolução original e
        // o retry por OOM abaixo (metade → um quarto → um oitavo →
        // um dezesseis avos) decide. Dimensões do EXIF ou dos bounds
        // sem decodificar (HEIC pode não dar bounds: aí vale o EXIF).
        val dims = if ((exif.imageWidth ?: 0) > 0 && (exif.imageHeight ?: 0) > 0) {
            exif.imageWidth!! to exif.imageHeight!!
        } else {
            PhotoLoader.bounds(context.contentResolver, photoUri)
        }
        val startSample = dims?.let { (w, h) ->
            // Área do cartão em relação à foto recortada: entra na
            // estimativa de pico (cartão com faixa/capa é maior que
            // a foto; ignorar isso subestimava o pico e a exportação
            // só descobria no OOM). Aspecto já recortado/girado.
            val quarterTurns = ((crop.rotationQuarters % 4) + 4) % 4
            val croppedW = w * crop.width
            val croppedH = h * crop.height
            val aspect = if (quarterTurns % 2 == 1) {
                croppedH / croppedW.coerceAtLeast(1f)
            } else {
                croppedW / croppedH.coerceAtLeast(1f)
            }
            val cardAreaFactor = (
                frame.cardHeightPerWidth(aspect, exif, logo) * aspect
                ).coerceIn(1f, 3f)
            PhotoLoader.exportStartSample(
                context, w, h, crop.width * crop.height,
                cardAreaFactor = cardAreaFactor,
            )
        } ?: 1
        var lastOom: OutOfMemoryError? = null
        for (sample in intArrayOf(1, 2, 4, 8, 16).filter { it >= startSample }) {
            try {
                return FrameOptionsStore.withExportOptions(frameOptions) {
                    exportOnce(
                        context, photoUri, frame, exif, colorMatrixValues,
                        format, logo, crop, corPro, sample, jpgQuality,
                        adjustments, watermark, removeGps,
                    )
                }
            } catch (e: OutOfMemoryError) {
                lastOom = e
                // Libera o que der antes de tentar menor.
                System.gc()
            }
        }
        throw ExportException(
            "E-EXPORT-OOM",
            "Não consegui exportar esta foto: memória insuficiente mesmo reduzindo.",
            lastOom,
        )
    }

    private fun exportOnce(
        context: Context,
        photoUri: Uri,
        frame: FrameRenderer,
        exif: ExifData,
        colorMatrixValues: FloatArray,
        format: ExportFormat,
        logo: com.flavio.exifframe.nativeapp.data.logo.LogoChoice,
        crop: CropState,
        corPro: CorProState,
        sample: Int,
        jpgQuality: Int,
        adjustments: Adjustments = Adjustments.Identity,
        watermark: Watermark = Watermark(),
        removeGps: Boolean = false,
    ): ExportResult {
        var stage = "ABRIR"
        var fullRes: Bitmap? = null
        var cropped: Bitmap? = null
        var work: Bitmap? = null
        var card: Bitmap? = null
        var toSave: Bitmap? = null
        try {
            fullRes = PhotoLoader.loadFullRes(context.contentResolver, photoUri, sample)
            // Recorte primeiro, nos pixels em resolução original: a região
            // recortada sai na densidade original, sem reamostrar.
            stage = "RECORTE"
            cropped = crop.applyTo(fullRes)
            // Com rotação/espelho/endireitar, o recortado deriva de
            // uma cópia girada independente: o fullRes pode sair já
            // (sem transformação ele pode compartilhar pixels com o
            // recorte — aí fica até depois da moldura, como antes).
            val croppedIndependent = cropped !== fullRes &&
                (crop.rotationQuarters % 4 != 0 || crop.fineRotation != 0 ||
                    crop.flipH || crop.flipV)
            if (croppedIndependent) {
                recycle(fullRes); fullRes = null
            }
            // Cor Pro ativa: matriz (filtro+ajustes) e Cor Pro são aplicados
            // por pixel no bitmap de trabalho (em faixas) e a moldura
            // desenha sem matriz. Inativa: matriz no desenho da moldura.
            // ATENÇÃO: bitmap decodificado/recortado é IMUTÁVEL — escrever
            // pixel nele (setPixels) lança IllegalStateException. Foi o bug
            // da v0.12.0: a prévia copiava mutável, a exportação não. Aqui a
            // cópia mutável substitui o recortado (original reciclado na
            // hora), então nunca há dois bitmaps cheios vivos além do cartão.
            stage = "CORPRO"
            // Efeito por pixel ativo (Realçar/Vinheta/Gradiente/Nitidez/
            // Granulado/Cor Pro/marca d'água) força a passada do
            // PhotoPipeline — a mesma da prévia, na ordem do atual.
            val frameMatrix = if (PhotoPipeline.needsPixelPass(
                    adjustments, corPro = corPro, watermark = watermark,
                )
            ) {
                work = ensureMutable(cropped)
                if (work !== cropped) {
                    recycle(cropped); cropped = null
                    recycle(fullRes); fullRes = null
                } else if (croppedIndependent) {
                    // fullRes já reciclado acima; nada a segurar.
                    fullRes = null
                }
                PhotoPipeline.processInPlace(
                    context, work, colorMatrixValues, adjustments,
                    corPro = corPro, watermark = watermark,
                    // Mesmo token da prévia (Uri da foto): mesmo grão.
                    photoToken = photoUri.toString(),
                )
                IDENTITY_MATRIX
            } else {
                work = cropped
                colorMatrixValues
            }
            stage = "MOLDURA"
            card = frame.renderExport(context, work, exif, frameMatrix, logo)
            recycle(work); work = null
            recycle(cropped); cropped = null
            recycle(fullRes); fullRes = null
            stage = "SALVAR"
            toSave = if (format == ExportFormat.JPG && needsFlatten(card)) {
                flattenOnWhite(card)
            } else {
                card
            }
            // Millis no nome: duas exportações no mesmo segundo não
            // colidem nem sobrescrevem na galeria.
            val stamp = SimpleDateFormat(
                "yyyyMMdd_HHmmss_SSS", Locale.US,
            ).format(Date())
            val fileName = "LenzFrame_$stamp.${format.extension}"
            val cardWidth = card.width
            val cardHeight = card.height
            val uri = saveToGallery(context, toSave, fileName, format, jpgQuality)
            // Achatar gerou cópia: o cartão original sai antes da
            // cópia de EXIF (um bitmap cheio a menos no pico).
            if (toSave !== card) {
                recycle(card); card = null
            }
            stage = "EXIF"
            val exifCopied = if (format == ExportFormat.JPG) {
                copyExif(context, photoUri, uri, cardWidth, cardHeight, removeGps)
            } else {
                false
            }
            return ExportResult(uri, fileName, cardWidth, cardHeight, exifCopied)
        } catch (e: OutOfMemoryError) {
            throw e // quem chama repete amostrado
        } catch (e: PhotoLoadException) {
            // Código F-* da abertura (ex.: F-HEIC-DECODE) vai direto
            // pro aviso, sem virar um E-EXPORT genérico.
            throw ExportException(e.code, e.message ?: "Não consegui abrir a foto.", e)
        } catch (e: ExportException) {
            throw e
        } catch (e: Exception) {
            throw ExportException(
                "E-EXPORT-$stage-${e.javaClass.simpleName}",
                "Não consegui exportar esta foto.",
                e,
            )
        } finally {
            recycle(toSave)
            recycle(card)
            recycle(work)
            recycle(cropped)
            recycle(fullRes)
        }
    }

    private fun recycle(bitmap: Bitmap?) {
        if (bitmap != null && !bitmap.isRecycled) bitmap.recycle()
    }

    /** Cópia mutável ARGB_8888 se o bitmap for imutável (decodificado). */
    private fun ensureMutable(bitmap: Bitmap): Bitmap {
        if (bitmap.isMutable && bitmap.config == Bitmap.Config.ARGB_8888) return bitmap
        return bitmap.copy(Bitmap.Config.ARGB_8888, true)
            ?: throw ExportException(
                "E-EXPORT-CORPRO-COPY",
                "Não consegui preparar a foto pra Cor Pro.",
            )
    }

    /**
     * JPG não tem transparência: só achata sobre branco se algum canto do
     * cartão for transparente (cantos arredondados) — evita uma cópia cheia
     * extra nas molduras de cartão opaco.
     */
    private fun needsFlatten(card: Bitmap): Boolean {
        if (!card.hasAlpha()) return false
        val w = card.width - 1
        val h = card.height - 1
        return listOf(0 to 0, w to 0, 0 to h, w to h).any { (x, y) ->
            Color.alpha(card.getPixel(x, y)) < 255
        }
    }

    /** JPG não tem transparência: cantos arredondados viram branco, como o cartão. */
    private fun flattenOnWhite(card: Bitmap): Bitmap {
        val flat = Bitmap.createBitmap(card.width, card.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(flat)
        canvas.drawColor(Color.WHITE)
        canvas.drawBitmap(card, 0f, 0f, null)
        return flat
    }

    private fun saveToGallery(
        context: Context,
        bitmap: Bitmap,
        fileName: String,
        format: ExportFormat,
        jpgQuality: Int = 100,
    ): Uri {
        // Qualidade das Configurações vale pro JPG; PNG ignora o valor.
        val quality = jpgQuality.coerceIn(80, 100)
        val compressFormat = when (format) {
            ExportFormat.JPG -> Bitmap.CompressFormat.JPEG
            ExportFormat.PNG -> Bitmap.CompressFormat.PNG
        }
        if (Build.VERSION.SDK_INT >= 29) {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, format.mimeType)
                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    "${Environment.DIRECTORY_PICTURES}/LenzFrame",
                )
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: throw IllegalStateException("A galeria recusou o arquivo.")
            try {
                resolver.openOutputStream(uri)?.use { out ->
                    check(bitmap.compress(compressFormat, quality, out)) {
                        "Falha ao gravar a imagem."
                    }
                } ?: throw IllegalStateException("Não consegui gravar na galeria.")
            } catch (t: Throwable) {
                // Inclui OOM do compress: sem isto sobra linha
                // IS_PENDING órfã na galeria a cada retry amostrado.
                runCatching { resolver.delete(uri, null, null) }
                throw t
            }
            // Libera o arquivo; a cópia de EXIF reabre em modo "rw" depois.
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            return uri
        }
        // Android 8/9: pasta do próprio app + aviso ao scanner de mídia.
        val dir = File(
            context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "LenzFrame",
        ).apply { mkdirs() }
        val file = File(dir, fileName)
        try {
            FileOutputStream(file).use { out ->
                check(bitmap.compress(compressFormat, quality, out)) {
                    "Falha ao gravar a imagem."
                }
            }
        } catch (t: Throwable) {
            runCatching { file.delete() }
            throw t
        }
        MediaScannerConnection.scanFile(context, arrayOf(file.absolutePath), null, null)
        return Uri.fromFile(file)
    }

    /**
     * Copia o EXIF da foto original pro JPG exportado. False se algo
     * impedir. OOM aqui NÃO derruba nem força retry amostrado: o arquivo em
     * resolução cheia já está salvo, só sai sem EXIF copiado
     * (exifCopied=false avisa na tela). Antes o runCatching engolia
     * o OOM sem deixar isso explícito.
     */
    private fun copyExif(
        context: Context,
        sourceUri: Uri,
        destUri: Uri,
        width: Int,
        height: Int,
        removeGps: Boolean = false,
    ): Boolean = runCatching {
        val resolver = context.contentResolver
        val source = resolver.openInputStream(sourceUri)?.use { ExifInterface(it) }
            ?: return false
        val dest = if (destUri.scheme == "file") {
            ExifInterface(destUri.path!!)
        } else {
            val pfd = resolver.openFileDescriptor(destUri, "rw") ?: return false
            // O fd fica aberto até saveAttributes; fechado no fim do bloco.
            pfd.use { fd ->
                val exif = ExifInterface(fd.fileDescriptor)
                writeTags(source, exif, width, height, removeGps)
                exif.saveAttributes()
            }
            return true
        }
        writeTags(source, dest, width, height, removeGps)
        dest.saveAttributes()
        true
    }.getOrElse { e ->
        if (e is OutOfMemoryError) System.gc()
        false
    }

    private fun writeTags(
        source: ExifInterface,
        dest: ExifInterface,
        width: Int,
        height: Int,
        removeGps: Boolean = false,
    ) {
        for (tag in COPIED_TAGS) {
            // "Remover GPS ao exportar/compartilhar": as tags de
            // localização simplesmente não são copiadas.
            if (removeGps && tag in GPS_TAGS) continue
            source.getAttribute(tag)?.let { dest.setAttribute(tag, it) }
        }
        // Pixels já girados: orientação normal e dimensões do cartão exportado.
        dest.setAttribute(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL.toString(),
        )
        dest.setAttribute(ExifInterface.TAG_PIXEL_X_DIMENSION, width.toString())
        dest.setAttribute(ExifInterface.TAG_PIXEL_Y_DIMENSION, height.toString())
        dest.setAttribute(ExifInterface.TAG_IMAGE_WIDTH, width.toString())
        dest.setAttribute(ExifInterface.TAG_IMAGE_LENGTH, height.toString())
    }

    /**
     * Abre a folha de compartilhamento do Android com a imagem
     * exportada. No Android 8/9 o arquivo mora na pasta do app e o
     * uri file:// estourava FileUriExposedException ao compartilhar —
     * vai pelo FileProvider (content://) nesses casos.
     */
    fun share(
        context: Context,
        result: ExportResult,
        format: ExportFormat,
        // Título da folha no idioma do app (strings.share de quem chama).
        title: String = "LenzFrame",
    ) {
        val uri = if (result.uri.scheme == "file") {
            val file = File(result.uri.path!!)
            FileProvider.getUriForFile(
                context, "${context.packageName}.fileprovider", file,
            )
        } else {
            result.uri
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = format.mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }
}

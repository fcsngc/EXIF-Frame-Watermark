package com.flavio.exifframe.nativeapp.data.exif

import android.content.ContentResolver
import android.net.Uri
import androidx.exifinterface.media.ExifInterface

/**
 * Leitura de EXIF com a biblioteca oficial do Android (androidx ExifInterface),
 * direto do fluxo da foto escolhida — a foto nunca sai do aparelho.
 *
 * Observação: pelo seletor de fotos do sistema, o Android pode esconder o GPS
 * do EXIF (proteção de localização). Nesse caso latitude/longitude vêm nulos
 * e a moldura simplesmente não mostra localização — sem erro.
 */
object ExifReader {

    fun read(contentResolver: ContentResolver, uri: Uri): ExifData {
        return runCatching {
            contentResolver.openInputStream(uri)?.use { stream ->
                fromExifInterface(ExifInterface(stream))
            } ?: ExifData.EMPTY
        }.getOrDefault(ExifData.EMPTY)
    }

    /** Orientação EXIF crua, pra girar a prévia do jeito certo. */
    fun readOrientation(contentResolver: ContentResolver, uri: Uri): Int {
        return runCatching {
            contentResolver.openInputStream(uri)?.use { stream ->
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL,
                )
            } ?: ExifInterface.ORIENTATION_NORMAL
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
    }

    /**
     * Double do EXIF saneado: NaN/infinito/≤0 vira null; valor
     * absurdo (arquivo adulterado/quebrado) é limitado ao teto
     * plausível em vez de ir pra moldura como está.
     */
    private fun clampedDouble(value: Double, max: Double): Double? =
        value.takeIf { it.isFinite() && it > 0 }?.coerceAtMost(max)

    private fun fromExifInterface(exif: ExifInterface): ExifData {
        val latLong = exif.latLong
        // GPS 0,0 é o "sem localização" de muito fabricante (e o que
        // sobra quando o seletor esconde o GPS): não é um lugar de
        // verdade pra moldura. Fora do intervalo válido também some.
        val latitude = latLong?.getOrNull(0)
            ?.takeIf { it.isFinite() && it in -90.0..90.0 }
        val longitude = latLong?.getOrNull(1)
            ?.takeIf { it.isFinite() && it in -180.0..180.0 }
        val hasGps = latitude != null && longitude != null &&
            !(latitude == 0.0 && longitude == 0.0)
        return ExifData(
            make = exif.getAttribute(ExifInterface.TAG_MAKE),
            model = exif.getAttribute(ExifInterface.TAG_MODEL),
            lensModel = exif.getAttribute(ExifInterface.TAG_LENS_MODEL),
            focalLengthMm = clampedDouble(
                exif.getAttributeDouble(ExifInterface.TAG_FOCAL_LENGTH, 0.0),
                max = 3000.0,
            ),
            focalLength35mm = exif.getAttributeInt(
                ExifInterface.TAG_FOCAL_LENGTH_IN_35MM_FILM, 0,
            ).takeIf { it > 0 }?.coerceAtMost(3000),
            aperture = clampedDouble(
                exif.getAttributeDouble(ExifInterface.TAG_F_NUMBER, 0.0),
                max = 64.0,
            ),
            exposureTimeSec = clampedDouble(
                exif.getAttributeDouble(ExifInterface.TAG_EXPOSURE_TIME, 0.0),
                max = 3600.0,
            ),
            iso = isoOf(exif),
            dateTimeOriginal = exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL)
                ?: exif.getAttribute(ExifInterface.TAG_DATETIME),
            latitude = if (hasGps) latitude else null,
            longitude = if (hasGps) longitude else null,
            imageWidth = exif.getAttributeInt(ExifInterface.TAG_PIXEL_X_DIMENSION, 0)
                .takeIf { it > 0 }
                ?: exif.getAttributeInt(ExifInterface.TAG_IMAGE_WIDTH, 0).takeIf { it > 0 },
            imageHeight = exif.getAttributeInt(ExifInterface.TAG_PIXEL_Y_DIMENSION, 0)
                .takeIf { it > 0 }
                ?: exif.getAttributeInt(ExifInterface.TAG_IMAGE_LENGTH, 0).takeIf { it > 0 },
        )
    }

    /** ISO mora em tags diferentes conforme o fabricante. */
    private fun isoOf(exif: ExifInterface): Int? {
        val candidates = listOf(
            ExifInterface.TAG_PHOTOGRAPHIC_SENSITIVITY,
            ExifInterface.TAG_ISO_SPEED_RATINGS,
            ExifInterface.TAG_ISO_SPEED,
        )
        for (tag in candidates) {
            val value = exif.getAttributeInt(tag, 0)
            if (value > 0) return value.coerceAtMost(409600)
        }
        return null
    }
}

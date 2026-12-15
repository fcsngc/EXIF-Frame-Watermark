package com.flavio.exifframe.nativeapp.data.exif

import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Dados EXIF de uma foto, já normalizados. Todos os campos são opcionais:
 * foto sem EXIF (print, imagem baixada, edição que apagou os dados) gera um
 * ExifData vazio e as molduras mostram só o que existe — nunca inventam.
 *
 * Este modelo é a base de todas as molduras: cada moldura lê daqui e decide
 * o que exibir e como.
 */
data class ExifData(
    val make: String? = null,
    val model: String? = null,
    val lensModel: String? = null,
    /** Distância focal real da lente, em mm (ex.: 6.7). */
    val focalLengthMm: Double? = null,
    /** Equivalente em 35mm, quando a foto traz (ex.: 23). É o que as molduras mostram. */
    val focalLength35mm: Int? = null,
    val aperture: Double? = null,
    /** Tempo de exposição em segundos (ex.: 0.01 = 1/100s). */
    val exposureTimeSec: Double? = null,
    val iso: Int? = null,
    /** Data/hora da captura no formato EXIF cru: "yyyy:MM:dd HH:mm:ss". */
    val dateTimeOriginal: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val imageWidth: Int? = null,
    val imageHeight: Int? = null,
    // --- Campos editáveis (aba Parâmetros/Assinatura) ---
    // Textos manuais têm prioridade sobre o EXIF lido; texto vazio
    // (não-nulo) esconde o campo na moldura. Null = usa o EXIF.
    val deviceText: String? = null,
    val focalText: String? = null,
    val apertureText: String? = null,
    val shutterText: String? = null,
    val isoText: String? = null,
    val dateText: String? = null,
    /** Localização digitada (nome do lugar); sem ela, vale o GPS. */
    val locationText: String? = null,
    /** Assinatura do usuário (aba Assinatura); vazia = placeholder. */
    val signature: String? = null,
    /** Legenda opcional digitada na aba Assinatura. */
    val caption: String? = null,
    val showExif: Boolean = true,
    val showDate: Boolean = true,
    val showLocation: Boolean = true,
    val showAuthor: Boolean = true,
) {
    val isEmpty: Boolean
        get() = this == EMPTY

    /** Nome do aparelho pra moldura: "vivo X90 Pro+", sem repetir a marca. */
    val deviceLabel: String?
        get() {
            if (deviceText != null) return deviceText.trim().takeIf { it.isNotEmpty() }
            val mk = make?.trim()?.takeIf { it.isNotEmpty() }
            val md = model?.trim()?.takeIf { it.isNotEmpty() }
            return when {
                mk != null && md != null ->
                    if (md.startsWith(mk, ignoreCase = true)) md else "$mk $md"
                else -> md ?: mk
            }
        }

    /** Focal exibida: equivalente 35mm quando existe, senão a real arredondada. */
    val focalLabel: String?
        get() = when {
            focalText != null -> focalText.trim().takeIf { it.isNotEmpty() }
                ?.let { if (it.endsWith("mm", true)) it else "${it}mm" }
            focalLength35mm != null && focalLength35mm > 0 -> "${focalLength35mm}mm"
            focalLengthMm != null && focalLengthMm > 0 ->
                "${trimNumber(focalLengthMm)}mm"
            else -> null
        }

    val apertureLabel: String?
        get() = if (apertureText != null) {
            apertureText.trim().takeIf { it.isNotEmpty() }
                ?.let { if (it.startsWith("f/", true)) it else "f/$it" }
        } else {
            aperture?.takeIf { it > 0 }?.let { "f/${trimNumber(it)}" }
        }

    /** Velocidade no estilo das molduras: "1/100s", "2s", "0.5s". */
    val shutterLabel: String?
        get() {
            if (shutterText != null) {
                return shutterText.trim().takeIf { it.isNotEmpty() }
                    ?.let { if (it.endsWith("s", true)) it else "${it}s" }
            }
            val t = exposureTimeSec?.takeIf { it > 0 } ?: return null
            return when {
                t >= 1.0 -> "${trimNumber(t)}s"
                t >= 0.25 -> "${trimNumber(t)}s"
                else -> "1/${(1.0 / t).roundToInt()}s"
            }
        }

    /** Valores crus pras caixinhas da Capsule: "1/100", "247", "23", "1.75". */
    val shutterValue: String? get() = shutterLabel?.removeSuffix("s")
    val isoValue: String?
        get() = if (isoText != null) {
            isoText.trim().removePrefix("ISO").trim().takeIf { it.isNotEmpty() }
        } else {
            iso?.takeIf { it > 0 }?.toString()
        }
    val focalValue: String? get() = focalLabel?.removeSuffix("mm")
    val apertureValue: String? get() = apertureLabel?.removePrefix("f/")

    val isoLabel: String?
        get() = isoValue?.let { "ISO$it" }

    /**
     * Linha de parâmetros no estilo do app atual: "23mm f/1.75 1/100s ISO247".
     * Só entram os campos que existem; vazia quando a foto não tem EXIF.
     */
    val paramsLine: String
        get() = listOfNotNull(focalLabel, apertureLabel, shutterLabel, isoLabel)
            .joinToString(" ")

    /** Data formatada pra exibição: "13/12/2026 10:33". */
    val dateLabel: String?
        get() {
            if (!showDate) return null
            if (dateText != null) return dateText.trim().takeIf { it.isNotEmpty() }
            val raw = dateTimeOriginal?.trim()?.takeIf { it.isNotEmpty() } ?: return null
            return runCatching {
                val parsed = SimpleDateFormat("yyyy:MM:dd HH:mm:ss", Locale.US).parse(raw)
                SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR")).format(parsed!!)
            }.getOrNull() ?: raw
        }

    val gpsLabel: String?
        get() {
            if (!showLocation) return null
            val lat = latitude ?: return null
            val lon = longitude ?: return null
            // 0,0 = sem localização (não mostrar); fora do intervalo
            // válido ou não-finito também não vai pra moldura.
            if (!lat.isFinite() || !lon.isFinite()) return null
            if (lat == 0.0 && lon == 0.0) return null
            if (lat !in -90.0..90.0 || lon !in -180.0..180.0) return null
            return String.format(Locale.US, "%.5f, %.5f", lat, lon)
        }

    /** Localização pra moldura: texto digitado, senão coordenadas GPS. */
    val locationLabel: String?
        get() = if (!showLocation) null
        else locationText?.trim()?.takeIf { it.isNotEmpty() } ?: gpsLabel

    /**
     * Assinatura pra moldura: texto do usuário; sem texto, o placeholder
     * "Lenzframe" (mesmo padrão das molduras já portadas). Interruptor
     * "Mostrar assinatura" desligado esconde.
     */
    val signatureLabel: String?
        get() = if (!showAuthor) null
        else signature?.trim()?.takeIf { it.isNotEmpty() } ?: "Lenzframe"

    /** Autor "de verdade" (sem placeholder), pras molduras que só mostram se existir. */
    val authorLabel: String?
        get() = if (!showAuthor) null
        else signature?.trim()?.takeIf { it.isNotEmpty() }?.removePrefix("@")

    val captionLabel: String?
        get() = caption?.trim()?.takeIf { it.isNotEmpty() }

    val dimensionsLabel: String?
        get() {
            val w = imageWidth?.takeIf { it > 0 } ?: return null
            val h = imageHeight?.takeIf { it > 0 } ?: return null
            return "$w × $h"
        }

    companion object {
        val EMPTY = ExifData()
    }
}

/** 1.75 -> "1.75", 2.80 -> "2.8", 8.0 -> "8". */
internal fun trimNumber(value: Double): String {
    // Valor não-finito/gigante não pode estourar o roundToInt.
    val safe = if (value.isFinite()) value.coerceIn(-1e6, 1e6) else 0.0
    val rounded = (safe * 100).roundToInt() / 100.0
    return if (rounded == rounded.toLong().toDouble()) {
        rounded.toLong().toString()
    } else {
        String.format(Locale.US, "%.2f", rounded).trimEnd('0').trimEnd('.')
    }
}

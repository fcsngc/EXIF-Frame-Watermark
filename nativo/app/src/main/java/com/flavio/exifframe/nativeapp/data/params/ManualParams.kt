package com.flavio.exifframe.nativeapp.data.params

import android.content.Context
import com.flavio.exifframe.nativeapp.data.exif.ExifData

/**
 * Parâmetros editáveis da moldura (abas Parâmetros e Assinatura), como no
 * app atual: mostrar/esconder EXIF, data, localização e assinatura, e
 * editar manualmente aparelho, focal, abertura, velocidade, ISO, data,
 * localização, assinatura e legenda.
 *
 * Os campos de texto da foto (aparelho/focal/...) nascem preenchidos com
 * o EXIF lido; editar muda a moldura na hora (prévia e exportação),
 * apagar esconde o campo e o ↺ de cada campo volta ao valor do EXIF.
 * Assinatura, legenda e interruptores são do perfil do usuário e
 * persistem entre sessões (SharedPreferences).
 */
data class ManualParams(
    val device: String = "",
    val focal: String = "",
    val aperture: String = "",
    val shutter: String = "",
    val iso: String = "",
    val date: String = "",
    val location: String = "",
    val signature: String = "",
    val caption: String = "",
    val showExif: Boolean = true,
    val showDate: Boolean = true,
    val showLocation: Boolean = true,
    val showAuthor: Boolean = true,
    /**
     * "Remover GPS ao exportar/compartilhar" (optRemoveGps do atual,
     * padrão desligado): só tira as tags GPS do arquivo exportado —
     * a localização exibida na moldura não muda.
     */
    val removeGpsOnExport: Boolean = false,
) {
    /** Preenche os campos da foto com o EXIF lido (mantém perfil/interruptores). */
    fun filledFrom(exif: ExifData): ManualParams = copy(
        device = exif.deviceLabel ?: "",
        focal = exif.focalValue ?: "",
        aperture = exif.apertureValue ?: "",
        shutter = exif.shutterValue ?: "",
        iso = exif.isoValue ?: "",
        date = exif.dateLabel?.substringBefore(" ") ?: "",
        location = "",
    )

    /**
     * EXIF efetivo pras molduras: campo igual ao lido = usa o EXIF;
     * campo diferente (inclusive vazio) = texto manual tem prioridade.
     * "Mostrar dados EXIF" desligado esvazia os dados da foto nas
     * molduras (a faixa/selo continuam, sem textos de parâmetros).
     */
    fun effectiveExif(original: ExifData): ExifData {
        fun override(text: String, originalText: String?): String? =
            if (text.trim() == (originalText ?: "")) null else text
        val base = original.copy(
            deviceText = override(device, original.deviceLabel),
            focalText = override(focal, original.focalValue),
            apertureText = override(aperture, original.apertureValue),
            shutterText = override(shutter, original.shutterValue),
            isoText = override(iso, original.isoValue),
            dateText = override(date, original.dateLabel?.substringBefore(" ")),
            locationText = location.trim().takeIf { it.isNotEmpty() },
            signature = signature,
            caption = caption,
            showExif = showExif,
            showDate = showDate,
            showLocation = showLocation,
            showAuthor = showAuthor,
        )
        return if (showExif) base else base.copy(
            deviceText = "", focalText = "", apertureText = "",
            shutterText = "", isoText = "", dateText = "",
            locationText = null, latitude = null, longitude = null,
        )
    }
}

/** Persistência do perfil (assinatura, legenda e interruptores). */
object ParamsPreferences {
    private const val PREFS = "lenzframe_params"

    fun load(context: Context): ManualParams {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return ManualParams(
            signature = prefs.getString("signature", "") ?: "",
            caption = prefs.getString("caption", "") ?: "",
            showExif = prefs.getBoolean("show_exif", true),
            showDate = prefs.getBoolean("show_date", true),
            showLocation = prefs.getBoolean("show_location", true),
            showAuthor = prefs.getBoolean("show_author", true),
            removeGpsOnExport = prefs.getBoolean("remove_gps_on_export", false),
        )
    }

    fun save(context: Context, params: ManualParams) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("signature", params.signature)
            .putString("caption", params.caption)
            .putBoolean("show_exif", params.showExif)
            .putBoolean("show_date", params.showDate)
            .putBoolean("show_location", params.showLocation)
            .putBoolean("show_author", params.showAuthor)
            .putBoolean("remove_gps_on_export", params.removeGpsOnExport)
            .apply()
    }
}

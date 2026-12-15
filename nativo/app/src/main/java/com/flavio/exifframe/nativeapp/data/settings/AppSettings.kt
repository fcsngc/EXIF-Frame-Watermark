package com.flavio.exifframe.nativeapp.data.settings

import android.content.Context
import com.flavio.exifframe.nativeapp.data.export.ExportFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Idiomas do app, como no atual (PT/EN/ES/FR). */
enum class AppLanguage(val code: String, val label: String) {
    PT("pt", "Português"),
    EN("en", "English"),
    ES("es", "Español"),
    FR("fr", "Français"),
    ;

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: PT

        /**
         * Primeira abertura: detecta pelo idioma do aparelho, como no
         * app atual (pt/es/fr/en; qualquer outro cai em português).
         * A escolha manual em Configurações persiste e manda depois.
         */
        fun detectFromDevice(): AppLanguage =
            when (Locale.getDefault().language.lowercase()) {
                "en" -> EN
                "es" -> ES
                "fr" -> FR
                else -> PT
            }
    }
}

/**
 * Configurações do app (tela Configurações): formato/qualidade padrão de
 * exportação, idioma, EXIF fixo padrão e estado Pro.
 *
 * [proActive] é o cache local da compra (lenzframe_pro): o app abre
 * desbloqueado por ele e o Billing reconcilia em segundo plano — o card
 * "Benefícios Pro" tem os dois estados ("Pro ativo" × preço +
 * "Desbloquear benefícios"), corrigindo o bug conhecido do app atual.
 * Não existe desbloqueio de desenvolvimento (removido na troca
 * oficial 2.0.0): Pro só via compra confirmada pela Play.
 * [fixedExifEnabled] é benefício Pro.
 */
data class AppSettings(
    val defaultFormat: ExportFormat = ExportFormat.JPG,
    val jpgQuality: Int = 100,
    val language: AppLanguage = AppLanguage.PT,
    val proActive: Boolean = false,
    val fixedExifEnabled: Boolean = false,
    /**
     * "Priorizar EXIF fixo" (fixPriority do atual): ligado, os valores
     * fixos sobrepõem o EXIF lido; desligado, só preenchem os campos
     * que a foto não tem. Só vale junto de [fixedExifEnabled] + Pro.
     */
    val fixedExifPriority: Boolean = false,
    val fixedDevice: String = "",
    val fixedFocal: String = "",
    val fixedAperture: String = "",
    val fixedShutter: String = "",
    val fixedIso: String = "",
)

object SettingsPreferences {
    private const val PREFS = "lenzframe_settings"

    /**
     * Cache da compra mora num arquivo próprio, EXCLUÍDO do
     * backup/transferência
     * (res/xml/backup_rules.xml + data_extraction_rules.xml): restaurar
     * um backup não pode ressuscitar Pro em outro aparelho — quem
     * manda é a reconciliação com a Play. As regras do Android excluem
     * por arquivo, não por chave, daí o arquivo separado.
     */
    private const val PRO_PREFS = "lenzframe_pro_state"

    fun load(context: Context): AppSettings {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        // Primeira abertura: sem idioma salvo, detecta do aparelho e
        // grava — a partir daí a escolha (detectada ou manual) persiste.
        if (!prefs.contains("language")) {
            prefs.edit()
                .putString("language", AppLanguage.detectFromDevice().code)
                .apply()
        }
        val proPrefs = context.getSharedPreferences(
            PRO_PREFS, Context.MODE_PRIVATE,
        )
        return AppSettings(
            defaultFormat = if (prefs.getString("default_format", "JPG") == "PNG") {
                ExportFormat.PNG
            } else {
                ExportFormat.JPG
            },
            jpgQuality = prefs.getInt("jpg_quality", 100).coerceIn(80, 100),
            language = AppLanguage.fromCode(prefs.getString("language", null)),
            // Fallback nas chaves antigas (mesmo arquivo das demais
            // configurações) pra quem já tinha o cache gravado lá; o
            // próximo save migra e apaga as antigas.
            proActive = proPrefs.getBoolean(
                "pro_active", prefs.getBoolean("pro_active", false),
            ),
            fixedExifEnabled = prefs.getBoolean("fixed_exif_enabled", false),
            fixedExifPriority = prefs.getBoolean(
                "fixed_exif_priority", false,
            ),
            fixedDevice = prefs.getString("fixed_device", "") ?: "",
            fixedFocal = prefs.getString("fixed_focal", "") ?: "",
            fixedAperture = prefs.getString("fixed_aperture", "") ?: "",
            fixedShutter = prefs.getString("fixed_shutter", "") ?: "",
            fixedIso = prefs.getString("fixed_iso", "") ?: "",
        )
    }

    fun save(context: Context, settings: AppSettings) {
        // Cache Pro no arquivo excluído do backup (ver PRO_PREFS); a
        // chave antiga no arquivo principal é apagada aqui.
        context.getSharedPreferences(PRO_PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean("pro_active", settings.proActive)
            .apply()
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .remove("pro_active")
            .putString("default_format", settings.defaultFormat.name)
            .putInt("jpg_quality", settings.jpgQuality)
            .putString("language", settings.language.code)
            .putBoolean("fixed_exif_enabled", settings.fixedExifEnabled)
            .putBoolean("fixed_exif_priority", settings.fixedExifPriority)
            .putString("fixed_device", settings.fixedDevice)
            .putString("fixed_focal", settings.fixedFocal)
            .putString("fixed_aperture", settings.fixedAperture)
            .putString("fixed_shutter", settings.fixedShutter)
            .putString("fixed_iso", settings.fixedIso)
            .apply()
    }
}

/**
 * Diagnóstico local: últimos erros registrados no aparelho (nada sai do
 * telefone), mostrados em Configurações › Diagnóstico — mesmo espírito
 * do app atual, que achou os bugs de Billing por esse caminho.
 */
object DiagnosticsLog {
    private const val PREFS = "lenzframe_diagnostics"
    private const val KEY = "entries"
    private const val MAX = 20

    fun record(context: Context, message: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val stamp = SimpleDateFormat("dd/MM HH:mm", Locale.US).format(Date())
        val entries = load(context).toMutableList()
        entries.add(0, "$stamp · $message")
        prefs.edit()
            .putString(KEY, entries.take(MAX).joinToString("\n"))
            .apply()
    }

    fun clear(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().remove(KEY).apply()
    }

    fun load(context: Context): List<String> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY, "") ?: ""
        return raw.lines().filter { it.isNotBlank() }
    }
}

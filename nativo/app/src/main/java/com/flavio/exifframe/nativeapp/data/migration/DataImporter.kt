package com.flavio.exifframe.nativeapp.data.migration

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.flavio.exifframe.nativeapp.data.export.ExportFormat
import com.flavio.exifframe.nativeapp.data.favorites.FavoritesPreferences
import com.flavio.exifframe.nativeapp.data.logo.LogoCatalog
import com.flavio.exifframe.nativeapp.data.logo.LogoPreferences
import com.flavio.exifframe.nativeapp.data.params.ParamsPreferences
import com.flavio.exifframe.nativeapp.data.settings.auditStrings
import com.flavio.exifframe.nativeapp.data.watermark.WatermarkPreferences
import com.flavio.exifframe.nativeapp.data.settings.AppLanguage
import com.flavio.exifframe.nativeapp.data.settings.SettingsPreferences
import com.flavio.exifframe.nativeapp.data.settings.UiStrings
import com.flavio.exifframe.nativeapp.frames.FrameCatalog
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import org.json.JSONObject

/**
 * Ponte de migração dos dados do LenzFrame atual (HTML/Capacitor) pro
 * nativo. O app atual guarda tudo no localStorage do WebView:
 *
 * - `exifFramePrefsV1`: JSON `{inputs, checks, state}` — assinatura
 *   (`inputs.inAuthor`), legenda (`inputs.inCaption`), interruptores
 *   (`checks.optShow*`, `checks.fixUse`), EXIF fixo (`inputs.fix*`),
 *   formato (`inputs.expFormat`), favoritos (`state.favorites`, ids
 *   internos das molduras), logo (`state.logoBrand`, `state.logoOp`) e
 *   idioma (`state.lang`).
 * - `lenzFrameLangV1`: idioma ("pt"/"en"/"es"/"fr").
 * - `exifFrameProfilePhotoV1`: foto de perfil em data URL base64.
 *
 * Formato do arquivo de exportação (o lado do app atual gera este JSON;
 * especificação completa no README do projeto):
 *
 * ```json
 * {
 *   "app": "lenzframe",
 *   "kind": "lenzframe-data-export",
 *   "version": 1,
 *   "exportedAt": "2026-12-13T13:31:00-03:00",
 *   "data": {
 *     "exifFramePrefsV1": { "inputs": {}, "checks": {}, "state": {} },
 *     "lenzFrameLangV1": "pt",
 *     "exifFrameProfilePhotoV1": "data:image/jpeg;base64,..."
 *   }
 * }
 * ```
 *
 * O importador também aceita o objeto de prefs cru
 * (`{inputs, checks, state}`) e o dump cru do localStorage (valores
 * como texto JSON), pra ponte funcionar mesmo com exportação manual.
 *
 * Regras: favorito entra por união (nada do que já existe aqui some);
 * assinatura/legenda/logo/idioma/formato/EXIF fixo só são
 * sobrescritos quando o arquivo traz valor; campo ausente ou inválido
 * é ignorado sem derrubar o resto. Nada sai do aparelho.
 */
class ImportException(message: String, cause: Throwable? = null) :
    Exception(message, cause)

/** O que a importação aplicou, pra montar o resumo na tela. */
data class ImportResult(
    val favorites: Int = 0,
    val ignoredFavorites: Int = 0,
    val signature: Boolean = false,
    val caption: Boolean = false,
    val avatar: Boolean = false,
    val logo: Boolean = false,
    val language: Boolean = false,
    val format: Boolean = false,
    val fixedExif: Boolean = false,
    val toggles: Boolean = false,
    val watermark: Boolean = false,
) {
    val appliedAnything: Boolean
        get() = favorites > 0 || signature || caption || avatar || logo ||
            language || format || fixedExif || toggles || watermark

    /** Resumo curto no idioma da interface (ex.: "3 favoritos, assinatura, logo"). */
    fun summary(
        strings: UiStrings,
        uiLanguage: com.flavio.exifframe.nativeapp.data.settings
            .AppLanguage =
            com.flavio.exifframe.nativeapp.data.settings.AppLanguage.PT,
    ): String {
        val parts = mutableListOf<String>()
        if (favorites > 0) {
            parts += if (favorites == 1) {
                "1 ${strings.favorites.lowercase().removeSuffix("s")}"
            } else {
                "$favorites ${strings.favorites.lowercase()}"
            }
        }
        if (signature) parts += strings.signature.lowercase()
        if (caption) parts += strings.caption.lowercase()
        if (avatar) parts += strings.avatar.lowercase()
        if (logo) parts += "logo"
        if (language) parts += strings.language.substringBefore(" /").lowercase()
        if (format) parts += strings.defaultFormat.lowercase()
        if (fixedExif) parts += strings.fixedExif.lowercase()
        if (watermark) parts += auditStrings(uiLanguage).watermarkSummary
        return parts.joinToString(", ")
    }
}

/**
 * Revisão dos dados importados: sobe a cada importação que aplicou
 * algo. As telas que guardam estado lido das preferências em
 * `remember` (favoritos/logo da Home, perfil/logo das
 * Configurações, editor aberto) usam isto como chave ou efeito pra
 * recarregar na hora — sem precisar sair e voltar, nem reiniciar.
 * Mesmo padrão do FrameOptionsStore (estado snapshot na camada de
 * dados).
 */
object ImportRevision {
    var value by mutableIntStateOf(0)
        private set

    fun bump() {
        value++
    }
}

object DataImporter {

    /** Teto do arquivo de dados: exportação de verdade tem KBs. */
    private const val MAX_IMPORT_BYTES = 10 * 1024 * 1024

    /** Teto do avatar em base64 (~1,5 MB decodificado). */
    private const val MAX_AVATAR_BASE64_CHARS = 2_000_000

    /** Lê o arquivo escolhido/compartilhado e aplica os dados. */
    fun importFrom(context: Context, uri: Uri): ImportResult {
        val text = try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                // Leitura em fluxo com teto: arquivo gigante/
                // adulterado não é lido inteiro pra memória (o
                // readBytes() antigo estourava antes de qualquer
                // validação).
                val out = ByteArrayOutputStream()
                val buffer = ByteArray(8192)
                var total = 0
                while (true) {
                    val read = stream.read(buffer)
                    if (read < 0) break
                    total += read
                    if (total > MAX_IMPORT_BYTES) {
                        throw ImportException("F-IMPORT-TOO-LARGE")
                    }
                    out.write(buffer, 0, read)
                }
                if (total == 0) throw ImportException("F-IMPORT-EMPTY")
                out.toString(Charsets.UTF_8.name())
            } ?: throw ImportException("F-IMPORT-EMPTY")
        } catch (e: ImportException) {
            throw e
        } catch (e: OutOfMemoryError) {
            throw ImportException("F-IMPORT-OOM", e)
        } catch (e: Exception) {
            throw ImportException("F-IMPORT-READ", e)
        }
        return importFromJson(context, text)
    }

    fun importFromJson(context: Context, text: String): ImportResult {
        if (text.length > MAX_IMPORT_BYTES) {
            throw ImportException("F-IMPORT-TOO-LARGE")
        }
        val root = try {
            JSONObject(text)
        } catch (e: OutOfMemoryError) {
            throw ImportException("F-IMPORT-OOM", e)
        } catch (e: Exception) {
            throw ImportException("F-IMPORT-JSON", e)
        }
        // Três formas aceitas: arquivo de exportação (data.*), dump cru
        // do localStorage (chaves no topo) ou prefs cru (inputs/checks/state).
        val data = root.optJSONObject("data") ?: root
        val prefs = prefsObject(data) ?: root.takeIf {
            it.has("inputs") || it.has("checks") || it.has("state")
        } ?: throw ImportException("F-IMPORT-UNRECOGNIZED")
        val inputs = prefs.optJSONObject("inputs") ?: JSONObject()
        val checks = prefs.optJSONObject("checks") ?: JSONObject()
        val state = prefs.optJSONObject("state") ?: JSONObject()

        var result = ImportResult()

        // Favoritos: ids internos estáveis, união com os daqui.
        val favoritesArray = state.optJSONArray("favorites")
        if (favoritesArray != null) {
            val known = FrameCatalog.frames.map { it.id }.toSet()
            val imported = mutableSetOf<String>()
            var ignored = 0
            for (i in 0 until favoritesArray.length()) {
                val id = favoritesArray.optString(i)
                if (id in known) imported += id else ignored++
            }
            if (imported.isNotEmpty()) {
                val current = FavoritesPreferences.load(context)
                FavoritesPreferences.save(context, current + imported)
            }
            result = result.copy(
                favorites = imported.size,
                ignoredFavorites = ignored,
            )
        }

        // Perfil: assinatura (inAuthor; setAuthor é o campo antigo),
        // legenda e interruptores mostrar/esconder.
        val profile = ParamsPreferences.load(context)
        val signature = inputs.optString("inAuthor")
            .ifBlank { inputs.optString("setAuthor") }
        val caption = inputs.optString("inCaption")
        val hasToggles = listOf(
            "optShowExif", "optShowDate", "optShowLoc", "optShowAuthor",
            "optRemoveGps",
        ).any { checks.has(it) }
        ParamsPreferences.save(
            context,
            profile.copy(
                signature = signature.ifBlank { profile.signature },
                caption = caption.ifBlank { profile.caption },
                showExif = checks.optBoolean("optShowExif", profile.showExif),
                showDate = checks.optBoolean("optShowDate", profile.showDate),
                showLocation = checks.optBoolean(
                    "optShowLoc", profile.showLocation,
                ),
                showAuthor = checks.optBoolean(
                    "optShowAuthor", profile.showAuthor,
                ),
                removeGpsOnExport = checks.optBoolean(
                    "optRemoveGps", profile.removeGpsOnExport,
                ),
            ),
        )
        result = result.copy(
            signature = signature.isNotBlank(),
            caption = caption.isNotBlank(),
            toggles = hasToggles,
        )

        // Foto de perfil (data URL base64) -> avatar.jpg, como no Perfil.
        val avatarData = data.optString("exifFrameProfilePhotoV1")
        if (avatarData.isNotBlank() && saveAvatar(context, avatarData)) {
            result = result.copy(avatar = true)
        }

        // Logo: marca, opacidade, tamanho, mostrar/esconder e
        // "nenhum logo". No atual: state.logoBrand (null = nenhum),
        // state.logoOp, checks.optShowLogo; tamanho aceita as chaves
        // logoSize/inLogoSize/logoSizePercent quando presentes.
        val logoBrandPresent = state.has("logoBrand")
        val logoBrand = state.optString("logoBrand")
        val logoNone = logoBrandPresent &&
            (state.isNull("logoBrand") || logoBrand.isBlank() ||
                logoBrand.equals("none", ignoreCase = true))
        val logoOpacity = when {
            state.has("logoOp") -> state.optDouble("logoOp", -1.0)
            inputs.has("inLogoOp") ->
                inputs.optString("inLogoOp").toDoubleOrNull() ?: -1.0
            else -> -1.0
        }
        val logoSize = when {
            state.has("logoSize") -> state.optDouble("logoSize", -1.0)
            state.has("logoSizePercent") ->
                state.optDouble("logoSizePercent", -1.0)
            inputs.has("inLogoSize") ->
                inputs.optString("inLogoSize").toDoubleOrNull() ?: -1.0
            else -> -1.0
        }
        val logoShow = if (checks.has("optShowLogo")) {
            checks.optBoolean("optShowLogo", true)
        } else {
            null
        }
        if (logoBrandPresent || logoOpacity >= 0 || logoSize >= 0 ||
            logoShow != null
        ) {
            val current = LogoPreferences.load(context)
            LogoPreferences.save(
                context,
                current.copy(
                    logo = if (logoBrand.isNotBlank() && !logoNone) {
                        LogoCatalog.byId(logoBrand)
                    } else {
                        current.logo
                    },
                    sizePercent = if (logoSize >= 0) {
                        logoSize.toInt().coerceIn(50, 150)
                    } else {
                        current.sizePercent
                    },
                    opacityPercent = if (logoOpacity >= 0) {
                        logoOpacity.toInt().coerceIn(20, 100)
                    } else {
                        current.opacityPercent
                    },
                    showLogo = logoShow ?: current.showLogo,
                    noneSelected = when {
                        logoNone -> true
                        logoBrand.isNotBlank() -> false
                        else -> current.noneSelected
                    },
                ),
            )
            result = result.copy(logo = true)
        }

        // Marca d'água: texto (inWmText, espelhado em setWmText nas
        // Configurações do atual) + ativar (optWmOn).
        val watermarkText = inputs.optString("inWmText")
            .ifBlank { inputs.optString("setWmText") }
        val watermarkOn = if (checks.has("optWmOn")) {
            checks.optBoolean("optWmOn", true)
        } else {
            null
        }
        if (watermarkText.isNotBlank() || watermarkOn != null) {
            val current = WatermarkPreferences.load(context)
            WatermarkPreferences.save(
                context,
                current.copy(
                    text = watermarkText.ifBlank { current.text },
                    enabled = watermarkOn ?: current.enabled,
                ),
            )
            result = result.copy(watermark = true)
        }

        // Idioma, formato padrão e EXIF fixo padrão.
        val settings = SettingsPreferences.load(context)
        val languageCode = state.optString("lang")
            .ifBlank { data.optString("lenzFrameLangV1") }
        val language = AppLanguage.entries
            .firstOrNull { it.code == languageCode }
        val formatValue = inputs.optString("expFormat")
        val format = when (formatValue) {
            "image/png", "png", "PNG" -> ExportFormat.PNG
            "image/jpeg", "jpg", "jpeg", "JPG" -> ExportFormat.JPG
            else -> null
        }
        val fixedValues = listOf("fixAperture", "fixShutter", "fixIso", "fixFocal")
            .any { inputs.optString(it).isNotBlank() }
        val hasFixed = checks.has("fixUse") ||
            checks.has("fixPriority") || fixedValues
        SettingsPreferences.save(
            context,
            settings.copy(
                language = language ?: settings.language,
                defaultFormat = format ?: settings.defaultFormat,
                fixedExifEnabled = if (checks.has("fixUse")) {
                    checks.optBoolean("fixUse", settings.fixedExifEnabled)
                } else {
                    settings.fixedExifEnabled
                },
                fixedExifPriority = if (checks.has("fixPriority")) {
                    checks.optBoolean(
                        "fixPriority", settings.fixedExifPriority,
                    )
                } else {
                    settings.fixedExifPriority
                },
                fixedAperture = inputs.optString("fixAperture")
                    .ifBlank { settings.fixedAperture },
                fixedShutter = inputs.optString("fixShutter")
                    .ifBlank { settings.fixedShutter },
                fixedIso = inputs.optString("fixIso")
                    .ifBlank { settings.fixedIso },
                fixedFocal = inputs.optString("fixFocal")
                    .ifBlank { settings.fixedFocal },
            ),
        )
        result = result.copy(
            language = language != null,
            format = format != null,
            fixedExif = hasFixed,
        )
        // Avisa as telas vivas pra recarregarem o que leem das
        // preferências (favoritos, perfil/avatar, logo, idioma...).
        if (result.appliedAnything) ImportRevision.bump()
        return result
    }

    /** Prefs dentro de data/topo, como objeto ou texto JSON do localStorage. */
    private fun prefsObject(data: JSONObject): JSONObject? {
        data.optJSONObject("exifFramePrefsV1")?.let { return it }
        val raw = data.optString("exifFramePrefsV1")
        if (raw.isNotBlank()) {
            return runCatching { JSONObject(raw) }.getOrNull()
        }
        return null
    }

    private fun saveAvatar(context: Context, dataUrl: String): Boolean {
        return try {
            val base64 = dataUrl.substringAfter("base64,", dataUrl)
            // Teto antes de decodificar: base64 gigante não vira
            // bytes gigantes na memória. Avatar é opcional — acima
            // do teto ele é pulado e o resto da importação vale.
            if (base64.length > MAX_AVATAR_BASE64_CHARS) return false
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            // Bounds + amostragem pro teto de 512: avatar importado
            // gigante/adulterado não decodifica em tamanho cheio.
            val bounds = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0 ||
                bounds.outWidth > 20000 || bounds.outHeight > 20000
            ) {
                return false
            }
            var sample = 1
            while (maxOf(bounds.outWidth, bounds.outHeight) /
                (sample * 2) >= 512
            ) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            val decoded = BitmapFactory.decodeByteArray(
                bytes, 0, bytes.size, opts,
            ) ?: return false
            val scale = 512f / maxOf(decoded.width, decoded.height)
            val scaled = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    decoded,
                    (decoded.width * scale).toInt().coerceAtLeast(1),
                    (decoded.height * scale).toInt().coerceAtLeast(1),
                    true,
                )
            } else {
                decoded
            }
            FileOutputStream(File(context.filesDir, "avatar.jpg")).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            if (scaled !== decoded) decoded.recycle()
            scaled.recycle()
            true
        } catch (e: OutOfMemoryError) {
            // Avatar opcional: OOM aqui pula o avatar, não derruba
            // a importação inteira nem o app.
            System.gc()
            false
        } catch (e: Exception) {
            false
        }
    }
}

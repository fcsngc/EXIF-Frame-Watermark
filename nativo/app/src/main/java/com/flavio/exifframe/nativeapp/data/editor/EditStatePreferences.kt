package com.flavio.exifframe.nativeapp.data.editor

import android.content.Context
import com.flavio.exifframe.nativeapp.data.adjust.AdjustmentKind
import com.flavio.exifframe.nativeapp.data.adjust.Adjustments
import com.flavio.exifframe.nativeapp.data.adjust.BlurMode
import com.flavio.exifframe.nativeapp.data.crop.CropAspect
import com.flavio.exifframe.nativeapp.data.crop.CropState
import com.flavio.exifframe.nativeapp.data.filter.FilterCatalog
import com.flavio.exifframe.nativeapp.data.filter.FilterTone
import com.flavio.exifframe.nativeapp.data.filter.PhotoFilter
import org.json.JSONObject

/**
 * Estado de edição persistido entre sessões (ajustes + filtro/Tom-Cor
 * + recorte), espelhando as preferências do app atual
 * (`exifFramePrefsV1`: PREF_INPUT_IDS com inBright/inContrast/inSat/
 * inTemp/inTint/inVig/inBlur/inGrain/inEnhance/inExposure/inSharp e
 * state.filterPreset/filterTC/crop/cropOff/cropZoom/rotation/
 * fineRot/flipH/flipV/grad/grainSize/grainRough/blurMode/selBlur/
 * selFeather/selInvert/rad/brushSize). Como lá, trocar de foto NÃO
 * zera a edição: o estado restaurado vale pra foto nova, e o
 * Redefinir da folha volta tudo ao zero e limpa o persistido.
 *
 * A máscara pintada do pincel não persiste (lá também não — só o
 * modo/intensidade/tamanho), então o Desfoque Pincel restaurado
 * nasce sem máscara, inativo até pintar de novo.
 *
 * Mesmo padrão da Cor Pro ([com.flavio.exifframe.nativeapp.data
 * .colorpro.CorProPreferences]): JSON em SharedPreferences, estado
 * padrão apaga a chave, leitura defensiva com clamp de todos os
 * valores (faixas novas de Contraste/Saturação incluídas — valor
 * salvo fora da faixa é preso nela, nunca quebra a abertura).
 */
data class PersistedEditState(
    val adjustments: Adjustments = Adjustments.Identity,
    val filter: PhotoFilter = FilterCatalog.original,
    val filterTones: Map<String, FilterTone> = emptyMap(),
    val crop: CropState = CropState(),
) {
    val isDefault: Boolean
        get() = adjustments == Adjustments.Identity &&
            filter.isOriginal && filterTones.isEmpty() &&
            crop == CropState()
}

object EditStatePreferences {
    private const val PREFS = "lenzframe_edit_state"
    private const val KEY = "state_json"
    private const val VERSION = 1

    fun load(context: Context): PersistedEditState {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY, null) ?: return PersistedEditState()
        return runCatching { fromJson(JSONObject(raw)) }
            .getOrDefault(PersistedEditState())
    }

    /** Estado padrão apaga a chave (Redefinir limpa o persistido). */
    fun save(context: Context, state: PersistedEditState) {
        val editor = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
        if (state.isDefault) {
            editor.remove(KEY)
        } else {
            editor.putString(KEY, toJson(state).toString())
        }
        editor.apply()
    }

    fun clear(context: Context) {
        // commit (não apply): Redefinir precisa sobreviver a um
        // fechamento imediato do app, senão o estado zerado
        // ressuscita na próxima abertura.
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().remove(KEY).commit()
    }

    fun toJson(state: PersistedEditState): JSONObject {
        val adj = state.adjustments
        val adjustments = JSONObject()
            .put("enhance", adj.enhance)
            .put("brightness", adj.brightness)
            .put("contrast", adj.contrast)
            .put("saturation", adj.saturation)
            .put("temperature", adj.temperature)
            .put("tint", adj.tint)
            .put("vignette", adj.vignette)
            .put("blurMode", adj.blurMode.name)
            .put("totalBlur", adj.totalBlur)
            .put("selBlur", adj.selBlur)
            .put("selFeather", adj.selFeather)
            .put("selInvert", adj.selInvert)
            .put("radX", adj.radX.toDouble())
            .put("radY", adj.radY.toDouble())
            .put("radR", adj.radR.toDouble())
            .put("brushSize", adj.brushSize)
            // brushStrokes (máscara) fora, como no atual.
            .put("grain", adj.grain)
            .put("grainSize", adj.grainSize)
            .put("grainRoughness", adj.grainRoughness)
            .put("gradient", adj.gradient)
            .put("gradientAngle", adj.gradientAngle)
            .put("gradientFeather", adj.gradientFeather)
            .put("gradientPosition", adj.gradientPosition.toDouble())
            .put("exposure", adj.exposure)
            .put("sharpness", adj.sharpness)
            .put("shadows", adj.shadows)
            .put("highlights", adj.highlights)
        val tones = JSONObject()
        state.filterTones.forEach { (id, tone) ->
            if (!tone.isZero) {
                tones.put(
                    id,
                    JSONObject().put("t", tone.tone).put("c", tone.color),
                )
            }
        }
        val crop = state.crop
        return JSONObject()
            .put("v", VERSION)
            .put("adjustments", adjustments)
            .put("filterId", state.filter.id)
            .put("filterTones", tones)
            .put(
                "crop",
                JSONObject()
                    .put("rotationQuarters", crop.rotationQuarters)
                    .put("fineRotation", crop.fineRotation)
                    .put("flipH", crop.flipH)
                    .put("flipV", crop.flipV)
                    .put("aspect", crop.aspect.name)
                    .put("left", crop.left.toDouble())
                    .put("top", crop.top.toDouble())
                    .put("width", crop.width.toDouble())
                    .put("height", crop.height.toDouble()),
            )
    }

    fun fromJson(json: JSONObject): PersistedEditState {
        val a = json.optJSONObject("adjustments") ?: JSONObject()
        fun adjInt(key: String, kind: AdjustmentKind): Int =
            a.optInt(key, 0).coerceIn(kind.min, kind.max)
        val adjustments = Adjustments(
            enhance = adjInt("enhance", AdjustmentKind.ENHANCE),
            brightness = adjInt("brightness", AdjustmentKind.BRIGHTNESS),
            contrast = adjInt("contrast", AdjustmentKind.CONTRAST),
            saturation = adjInt("saturation", AdjustmentKind.SATURATION),
            temperature = adjInt("temperature", AdjustmentKind.TEMPERATURE),
            tint = adjInt("tint", AdjustmentKind.TINT),
            vignette = adjInt("vignette", AdjustmentKind.VIGNETTE),
            blurMode = runCatching {
                BlurMode.valueOf(a.optString("blurMode", BlurMode.TOTAL.name))
            }.getOrDefault(BlurMode.TOTAL),
            totalBlur = adjInt("totalBlur", AdjustmentKind.BLUR),
            selBlur = a.optInt("selBlur", 12).coerceIn(0, 30),
            selFeather = a.optInt("selFeather", 50).coerceIn(0, 100),
            selInvert = a.optBoolean("selInvert", false),
            radX = a.optDouble("radX", 0.5).toFloat().coerceIn(0f, 1f),
            radY = a.optDouble("radY", 0.45).toFloat().coerceIn(0f, 1f),
            radR = a.optDouble("radR", 0.32).toFloat().coerceIn(0.08f, 0.90f),
            brushSize = a.optInt("brushSize", 12).coerceIn(3, 35),
            grain = adjInt("grain", AdjustmentKind.GRAIN),
            grainSize = a.optInt("grainSize", 25).coerceIn(0, 100),
            grainRoughness = a.optInt("grainRoughness", 50).coerceIn(0, 100),
            gradient = adjInt("gradient", AdjustmentKind.GRADIENT),
            gradientAngle = a.optInt("gradientAngle", 180).coerceIn(0, 360),
            gradientFeather = a.optInt("gradientFeather", 50).coerceIn(0, 100),
            gradientPosition = a.optDouble("gradientPosition", 0.5)
                .toFloat().coerceIn(0f, 1f),
            exposure = adjInt("exposure", AdjustmentKind.EXPOSURE),
            sharpness = adjInt("sharpness", AdjustmentKind.SHARPNESS),
            shadows = adjInt("shadows", AdjustmentKind.SHADOWS),
            highlights = adjInt("highlights", AdjustmentKind.HIGHLIGHTS),
        )
        val tonesJson = json.optJSONObject("filterTones") ?: JSONObject()
        val tones = mutableMapOf<String, FilterTone>()
        tonesJson.keys().forEach { id ->
            // Só filtros que existem; Tom/Cor preso a -100..100.
            if (FilterCatalog.filters.any { it.id == id }) {
                val t = tonesJson.optJSONObject(id) ?: return@forEach
                val tone = FilterTone(
                    t.optInt("t", 0), t.optInt("c", 0),
                ).clamped()
                if (!tone.isZero) tones[id] = tone
            }
        }
        val c = json.optJSONObject("crop") ?: JSONObject()
        val cropWidth = c.optDouble("width", 1.0).toFloat()
            .coerceIn(CropState.MIN_FRACTION, 1f)
        val cropHeight = c.optDouble("height", 1.0).toFloat()
            .coerceIn(CropState.MIN_FRACTION, 1f)
        val crop = CropState(
            rotationQuarters = ((c.optInt("rotationQuarters", 0) % 4) + 4) % 4,
            fineRotation = c.optInt("fineRotation", 0).coerceIn(-45, 45),
            flipH = c.optBoolean("flipH", false),
            flipV = c.optBoolean("flipV", false),
            aspect = runCatching {
                CropAspect.valueOf(c.optString("aspect", CropAspect.LIVRE.name))
            }.getOrDefault(CropAspect.LIVRE),
            left = c.optDouble("left", 0.0).toFloat()
                .coerceIn(0f, 1f - cropWidth),
            top = c.optDouble("top", 0.0).toFloat()
                .coerceIn(0f, 1f - cropHeight),
            width = cropWidth,
            height = cropHeight,
        )
        return PersistedEditState(
            adjustments = adjustments,
            filter = FilterCatalog.byId(json.optString("filterId", "none")),
            filterTones = tones,
            crop = crop,
        )
    }
}

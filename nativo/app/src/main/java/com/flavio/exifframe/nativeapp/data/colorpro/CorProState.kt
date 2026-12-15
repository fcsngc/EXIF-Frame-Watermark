package com.flavio.exifframe.nativeapp.data.colorpro

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Cor Pro (aba Cor Pro): presets de filme, curvas, HSL e split toning,
 * com as mesmas definições do app atual (HTML/Capacitor).
 *
 * Ordem do pipeline de cor: **recorte → filtro → ajustes → Cor Pro →
 * moldura**. Dentro da Cor Pro, a ordem é a do motor atual:
 * look HaldCLUT → curvas → dessaturação do preset → HSL → split toning.
 *
 * Presets de filme são de dois tipos, numa esteira só (como no app atual):
 * - 10 presets paramétricos ([FilmPreset]): receita de curvas + HSL +
 *   split toning + dessaturação + granulado. Os 4 primeiros são fiéis
 *   ao app atual; os 6 últimos são receitas ORIGINAIS do LenzFrame
 *   (v0.50, nomes genéricos, sem asset de terceiro) — expansão do
 *   catálogo sem depender de LUT externa cuja licença não cobre o
 *   arquivo (ex.: repositório MIT que redistribui coleção CC BY-SA
 *   sem ser dono dela).
 * - 6 looks clássicos ([FilmLook]): HaldCLUTs nível 8 (cubo 64³) sob
 *   licença CC BY-SA 4.0, fonte NatronGitHub/clut — créditos: Pat David
 *   (Retrato 400/Kodak Portra 400 NC, Cromo Vivo/Fuji Velvia 50,
 *   Slide/Kodak Ektachrome 100 VS, Instantâneo/Polaroid PX-680,
 *   P&B Clássico/Ilford HP5 Plus 400) e Juan Melara (Impressão/Kodak
 *   2383). Os PNGs 512×512 vivem em `assets/haldclut/`.
 *
 * Aplicar um preset/look grava a receita no estado (zerando o resto);
 * tocar de novo no ativo desliga tudo, como no app atual. Editar
 * curvas/HSL/split depois mantém o preset marcado, igual lá.
 *
 * [intensity] (0–100) é novo no nativo: mistura o resultado da Cor Pro
 * com a foto de entrada (0 = sem Cor Pro, 100 = efeito completo).
 * Vale pra Cor Pro inteira, não só pro preset.
 */

/** Ponto de curva: x/y em 0–255. Pontas sempre em x=0 e x=255. */
data class CurvePoint(val x: Int, val y: Int)

/** Curvas por canal: RGB (base) + R/G/B individuais. */
data class ProCurves(
    val rgb: List<CurvePoint> = IdentityPoints,
    val r: List<CurvePoint> = IdentityPoints,
    val g: List<CurvePoint> = IdentityPoints,
    val b: List<CurvePoint> = IdentityPoints,
) {
    fun pointsOf(channel: CurveChannel): List<CurvePoint> = when (channel) {
        CurveChannel.RGB -> rgb
        CurveChannel.R -> r
        CurveChannel.G -> g
        CurveChannel.B -> b
    }

    fun with(channel: CurveChannel, points: List<CurvePoint>): ProCurves = when (channel) {
        CurveChannel.RGB -> copy(rgb = points)
        CurveChannel.R -> copy(r = points)
        CurveChannel.G -> copy(g = points)
        CurveChannel.B -> copy(b = points)
    }

    val isIdentity: Boolean
        get() = CurveChannel.entries.all { curveIsIdentity(pointsOf(it)) }

    companion object {
        val IdentityPoints = listOf(CurvePoint(0, 0), CurvePoint(255, 255))
    }
}

enum class CurveChannel(val label: String, val colorArgb: Long) {
    RGB("RGB", 0xFFE8E8E8),
    R("R", 0xFFFF5A4D),
    G("G", 0xFF57D977),
    B("B", 0xFF4D8DFF),
}

/** Identidade com tolerância, como no app atual (pontos na diagonal). */
fun curveIsIdentity(points: List<CurvePoint>): Boolean {
    if (points.size < 2) return false
    if (points.first().x != 0 || points.last().x != 255) return false
    return points.all { kotlin.math.abs(it.y - it.x) <= 0 }
}

/** Curva que desce em algum trecho (solariza os meios-tons). */
fun curveIsInverted(points: List<CurvePoint>): Boolean =
    points.zipWithNext().any { (a, b) -> b.y < a.y }

/** Banda de cor do HSL (8 cores, mesmos matizes/cores do app atual). */
enum class HslBand(val id: String, val label: String, val hue: Float, val colorArgb: Long) {
    RED("red", "Vermelho", 0f, 0xFFE5484D),
    ORANGE("orange", "Laranja", 30f, 0xFFF76B15),
    YELLOW("yellow", "Amarelo", 60f, 0xFFFFD60A),
    GREEN("green", "Verde", 120f, 0xFF46A758),
    CYAN("cyan", "Ciano", 180f, 0xFF12B5C9),
    BLUE("blue", "Azul", 240f, 0xFF3E63DD),
    PURPLE("purple", "Roxo", 275f, 0xFF8E4EC6),
    MAGENTA("magenta", "Magenta", 315f, 0xFFD6409F),
}

/** Ajuste de uma banda HSL: matiz/saturação/luminosidade, -100 a 100. */
data class HslAdjust(val h: Int = 0, val s: Int = 0, val l: Int = 0) {
    val isZero: Boolean get() = h == 0 && s == 0 && l == 0
}

/** Split toning: cor das sombras/realces + intensidade/equilíbrio. */
data class SplitToning(
    val shadowHex: String = "#2b4a5e",
    val highHex: String = "#f2b879",
    val intensity: Int = 0,
    val balance: Int = 0,
)

/** Estado completo da Cor Pro (equivalente ao `state.pro` do app atual). */
data class CorProState(
    /** Id do preset paramétrico ativo, ou null. */
    val presetId: String? = null,
    /** Id do look HaldCLUT ativo, ou null. */
    val lookId: String? = null,
    /** Dessaturação do preset paramétrico (0–1). */
    val desat: Float = 0f,
    val curves: ProCurves = ProCurves(),
    val hsl: Map<HslBand, HslAdjust> = emptyMap(),
    val split: SplitToning = SplitToning(),
    /** Mistura do efeito (0–100); novo no nativo. */
    val intensity: Int = 100,
) {
    fun hslOf(band: HslBand): HslAdjust = hsl[band] ?: HslAdjust()

    fun withHsl(band: HslBand, adjust: HslAdjust): CorProState =
        copy(hsl = hsl + (band to adjust))

    /**
     * Cor Pro ativa? Mesmo predicado do app atual: look ligado,
     * dessaturação, split com intensidade, curvas não-identidade ou
     * alguma banda HSL mexida — e intensidade acima de zero.
     */
    val isActive: Boolean
        get() = intensity > 0 && (
            lookId != null || desat > 0.001f || split.intensity > 0 ||
                !curves.isIdentity || hsl.values.any { !it.isZero }
            )

    /** Aplica a receita de um preset paramétrico (zerando o resto). */
    fun applyingPreset(preset: FilmPreset): CorProState = CorProState(
        presetId = preset.id,
        desat = preset.desat,
        curves = preset.curves,
        hsl = preset.hsl,
        split = preset.split,
        intensity = intensity,
    )

    /** Ativa um look HaldCLUT (parâmetros zerados, como no app atual). */
    fun applyingLook(look: FilmLook): CorProState = CorProState(
        lookId = look.id,
        intensity = intensity,
    )

    companion object {
        val Default = CorProState()
    }
}

/** Preset paramétrico: receita de curvas + HSL + split + dessaturação. */
class FilmPreset(
    val id: String,
    val name: String,
    /** Granulado do preset: vai pro controle Granulado dos Ajustes, como lá. */
    val grain: Int,
    val desat: Float,
    val curves: ProCurves,
    val hsl: Map<HslBand, HslAdjust>,
    val split: SplitToning,
)

/** Look clássico de filme (HaldCLUT nível 8 em assets/haldclut/). */
class FilmLook(
    val id: String,
    val name: String,
    val assetFile: String,
)

private fun pts(vararg pairs: Pair<Int, Int>): List<CurvePoint> =
    pairs.map { CurvePoint(it.first, it.second) }

object CorProCatalog {
    /** 10 presets paramétricos: 4 fiéis ao app atual + 6 originais. */
    val presets: List<FilmPreset> = listOf(
        FilmPreset(
            id = "retrato", name = "Retrato quente", grain = 8, desat = 0.08f,
            curves = ProCurves(rgb = pts(0 to 14, 64 to 58, 192 to 198, 255 to 246)),
            hsl = mapOf(
                HslBand.ORANGE to HslAdjust(s = 10, l = 12),
                HslBand.RED to HslAdjust(s = 6, l = 2),
                HslBand.YELLOW to HslAdjust(s = -6),
            ),
            split = SplitToning("#3a2e22", "#ffc98a", intensity = 38, balance = 15),
        ),
        FilmPreset(
            id = "cinema", name = "Cinema", grain = 6, desat = 0f,
            curves = ProCurves(rgb = pts(0 to 4, 64 to 52, 192 to 205, 255 to 252)),
            hsl = mapOf(
                HslBand.ORANGE to HslAdjust(s = 14),
                HslBand.CYAN to HslAdjust(s = 10),
                HslBand.BLUE to HslAdjust(s = 8),
            ),
            split = SplitToning("#0f4c4c", "#ff9a3c", intensity = 58, balance = 5),
        ),
        FilmPreset(
            id = "vintage", name = "Vintage", grain = 26, desat = 0.22f,
            curves = ProCurves(rgb = pts(0 to 22, 80 to 74, 180 to 182, 255 to 238)),
            hsl = mapOf(
                HslBand.YELLOW to HslAdjust(s = -10),
                HslBand.GREEN to HslAdjust(s = -14),
                HslBand.BLUE to HslAdjust(s = -12),
            ),
            split = SplitToning("#4a3421", "#f7dcae", intensity = 42, balance = 10),
        ),
        FilmPreset(
            id = "verao", name = "Verão", grain = 0, desat = 0f,
            curves = ProCurves(rgb = pts(0 to 0, 64 to 60, 192 to 200, 255 to 255)),
            hsl = mapOf(
                HslBand.ORANGE to HslAdjust(s = 24, l = 4),
                HslBand.YELLOW to HslAdjust(s = 18),
                HslBand.GREEN to HslAdjust(s = 16),
                HslBand.CYAN to HslAdjust(s = 14),
                HslBand.BLUE to HslAdjust(s = 10),
            ),
            split = SplitToning("#274b63", "#ffd9a3", intensity = 30, balance = 20),
        ),
        // --- Receitas originais LenzFrame (v0.50), nomes genéricos ---
        FilmPreset(
            id = "dourado", name = "Dourado", grain = 10, desat = 0.05f,
            curves = ProCurves(rgb = pts(0 to 10, 64 to 60, 192 to 202, 255 to 250)),
            hsl = mapOf(
                HslBand.ORANGE to HslAdjust(s = 18, l = 6),
                HslBand.YELLOW to HslAdjust(h = -8, s = 14),
                HslBand.BLUE to HslAdjust(s = -18),
            ),
            split = SplitToning("#33241a", "#ffcf8f", intensity = 46, balance = 18),
        ),
        FilmPreset(
            id = "verde-filme", name = "Verde Filme", grain = 14, desat = 0.12f,
            curves = ProCurves(rgb = pts(0 to 16, 64 to 58, 192 to 196, 255 to 242)),
            hsl = mapOf(
                HslBand.GREEN to HslAdjust(h = 10, s = -8, l = -4),
                HslBand.CYAN to HslAdjust(s = -12),
                HslBand.ORANGE to HslAdjust(s = 8),
            ),
            split = SplitToning("#1e3328", "#e8e3c8", intensity = 40, balance = 0),
        ),
        FilmPreset(
            id = "azul-noturno", name = "Azul Noturno", grain = 18, desat = 0.15f,
            curves = ProCurves(rgb = pts(0 to 6, 64 to 50, 192 to 190, 255 to 240)),
            hsl = mapOf(
                HslBand.BLUE to HslAdjust(s = 20, l = -6),
                HslBand.CYAN to HslAdjust(s = 12),
                HslBand.ORANGE to HslAdjust(s = -10),
            ),
            split = SplitToning("#16283f", "#b9cbe8", intensity = 52, balance = -12),
        ),
        FilmPreset(
            id = "rose-suave", name = "Rosé Suave", grain = 8, desat = 0.18f,
            curves = ProCurves(rgb = pts(0 to 24, 64 to 68, 192 to 204, 255 to 248)),
            hsl = mapOf(
                HslBand.RED to HslAdjust(s = -6, l = 8),
                HslBand.MAGENTA to HslAdjust(s = 10, l = 6),
                HslBand.GREEN to HslAdjust(s = -16),
            ),
            split = SplitToning("#3a2630", "#ffd9dc", intensity = 38, balance = 12),
        ),
        FilmPreset(
            id = "pb-contraste", name = "P&B Contraste", grain = 22, desat = 1f,
            curves = ProCurves(rgb = pts(0 to 2, 64 to 46, 128 to 128, 192 to 212, 255 to 254)),
            hsl = emptyMap(),
            split = SplitToning("#222222", "#f2f2f2", intensity = 18, balance = 0),
        ),
        FilmPreset(
            id = "desbotado-frio", name = "Desbotado Frio", grain = 20, desat = 0.3f,
            curves = ProCurves(rgb = pts(0 to 30, 64 to 74, 192 to 196, 255 to 236)),
            hsl = mapOf(
                HslBand.ORANGE to HslAdjust(s = -18),
                HslBand.BLUE to HslAdjust(s = 8, l = 4),
                HslBand.GREEN to HslAdjust(s = -12),
            ),
            split = SplitToning("#26333d", "#dfe9ee", intensity = 42, balance = -6),
        ),
    )

    /**
     * 6 looks HaldCLUT (CC BY-SA 4.0, NatronGitHub/clut). Créditos:
     * Pat David — Retrato 400, Cromo Vivo, P&B Clássico, Instantâneo,
     * Slide; Juan Melara — Impressão.
     */
    val looks: List<FilmLook> = listOf(
        FilmLook("look-retrato400", "Retrato 400", "kodak_portra_400_nc.png"),
        FilmLook("look-cromo", "Cromo Vivo", "fuji_velvia_50.png"),
        FilmLook("look-pb", "P&B Clássico", "ilford_hp5_plus_400.png"),
        FilmLook("look-instantaneo", "Instantâneo", "polaroid_px-680.png"),
        FilmLook("look-slide", "Slide", "kodak_ektachrome_100_vs.png"),
        FilmLook("look-impressao", "Impressão", "kodak2383_constlclip.png"),
    )

    fun presetById(id: String?): FilmPreset? = presets.firstOrNull { it.id == id }
    fun lookById(id: String?): FilmLook? = looks.firstOrNull { it.id == id }

    /** Amostras de cor do split toning, as mesmas do app atual. */
    val shadowSwatches = listOf("#0f4c4c", "#2b4a5e", "#274b63", "#3a2e4a", "#402e24", "#1e3a2f")
    val highSwatches = listOf("#ff9a3c", "#f2b879", "#ffd9a3", "#f7dcae", "#f5c6a0", "#e8ecf2")
}

/**
 * Persistência da Cor Pro entre sessões (como o `state.pro` salvo do
 * app atual): preset/look, curvas, HSL, split toning (incl. cor livre
 * do seletor) e intensidade, em JSON nas SharedPreferences.
 *
 * Quem liga: a aba Cor Pro restaura ao abrir (se o estado ainda é o
 * padrão) e salva com debounce a cada mudança — Redefinir grava o
 * padrão, o que apaga a chave. O EditorScreen pode ligar direto
 * depois: inicializar o estado com [load] e chamar [clear] no
 * Redefinir da folha (ver relatório da rodada).
 *
 * Leitura defensiva: JSON velho/corrompido, preset/look que não
 * existe mais, curva torta ou hex inválido caem no padrão campo a
 * campo, sem derrubar o resto.
 */
object CorProPreferences {
    private const val PREFS = "lenzframe_corpro"
    private const val KEY = "state_json"
    private const val VERSION = 1

    fun load(context: Context): CorProState {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY, null) ?: return CorProState.Default
        return runCatching { fromJson(JSONObject(raw)) }
            .getOrDefault(CorProState.Default)
    }

    /** Estado padrão apaga a chave (Redefinir limpa o persistido). */
    fun save(context: Context, state: CorProState) {
        val editor = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
        if (state == CorProState.Default) {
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

    fun toJson(state: CorProState): JSONObject {
        fun pointsJson(points: List<CurvePoint>): JSONArray {
            val arr = JSONArray()
            points.forEach { arr.put(JSONArray().put(it.x).put(it.y)) }
            return arr
        }
        val curves = JSONObject()
            .put("rgb", pointsJson(state.curves.rgb))
            .put("r", pointsJson(state.curves.r))
            .put("g", pointsJson(state.curves.g))
            .put("b", pointsJson(state.curves.b))
        val hsl = JSONObject()
        state.hsl.forEach { (band, adjust) ->
            if (!adjust.isZero) {
                hsl.put(
                    band.id,
                    JSONArray().put(adjust.h).put(adjust.s).put(adjust.l),
                )
            }
        }
        return JSONObject()
            .put("v", VERSION)
            .put("presetId", state.presetId ?: JSONObject.NULL)
            .put("lookId", state.lookId ?: JSONObject.NULL)
            .put("desat", state.desat.toDouble())
            .put("intensity", state.intensity)
            .put("curves", curves)
            .put("hsl", hsl)
            .put(
                "split",
                JSONObject()
                    .put("shadow", state.split.shadowHex)
                    .put("high", state.split.highHex)
                    .put("intensity", state.split.intensity)
                    .put("balance", state.split.balance),
            )
    }

    fun fromJson(json: JSONObject): CorProState {
        fun pointsOf(arr: JSONArray?): List<CurvePoint> {
            if (arr == null) return ProCurves.IdentityPoints
            val points = ArrayList<CurvePoint>()
            for (i in 0 until arr.length()) {
                val pair = arr.optJSONArray(i) ?: continue
                if (pair.length() < 2) continue
                points.add(
                    CurvePoint(
                        pair.optInt(0).coerceIn(0, 255),
                        pair.optInt(1).coerceIn(0, 255),
                    ),
                )
            }
            // Mesmas regras do editor de curvas: 2–12 pontos, pontas
            // em x=0/x=255, x crescente. Fora disso, identidade.
            val sorted = points.distinctBy { it.x }.sortedBy { it.x }
            if (sorted.size !in 2..12) return ProCurves.IdentityPoints
            if (sorted.first().x != 0 || sorted.last().x != 255) {
                return ProCurves.IdentityPoints
            }
            return sorted
        }
        val curvesJson = json.optJSONObject("curves")
        val curves = ProCurves(
            rgb = pointsOf(curvesJson?.optJSONArray("rgb")),
            r = pointsOf(curvesJson?.optJSONArray("r")),
            g = pointsOf(curvesJson?.optJSONArray("g")),
            b = pointsOf(curvesJson?.optJSONArray("b")),
        )
        val hsl = HashMap<HslBand, HslAdjust>()
        val hslJson = json.optJSONObject("hsl")
        if (hslJson != null) {
            HslBand.entries.forEach { band ->
                val arr = hslJson.optJSONArray(band.id) ?: return@forEach
                if (arr.length() < 3) return@forEach
                val adjust = HslAdjust(
                    h = arr.optInt(0).coerceIn(-100, 100),
                    s = arr.optInt(1).coerceIn(-100, 100),
                    l = arr.optInt(2).coerceIn(-100, 100),
                )
                if (!adjust.isZero) hsl[band] = adjust
            }
        }
        val splitJson = json.optJSONObject("split")
        val split = SplitToning(
            shadowHex = normalizeHex(splitJson?.optString("shadow"))
                ?: SplitToning().shadowHex,
            highHex = normalizeHex(splitJson?.optString("high"))
                ?: SplitToning().highHex,
            intensity = (splitJson?.optInt("intensity", 0) ?: 0)
                .coerceIn(0, 100),
            balance = (splitJson?.optInt("balance", 0) ?: 0)
                .coerceIn(-100, 100),
        )
        // Preset/look que não existe mais no catálogo não volta.
        val presetId = json.optString("presetId").takeIf {
            CorProCatalog.presetById(it) != null
        }
        val lookId = json.optString("lookId").takeIf {
            CorProCatalog.lookById(it) != null
        }
        return CorProState(
            presetId = presetId,
            lookId = lookId,
            desat = json.optDouble("desat", 0.0).toFloat().coerceIn(0f, 1f),
            curves = curves,
            hsl = hsl,
            split = split,
            intensity = json.optInt("intensity", 100).coerceIn(0, 100),
        )
    }

    /**
     * Normaliza uma cor livre pra "#rrggbb" minúsculo (o formato que
     * o motor lê); aceita com/sem "#", 3 ou 6 dígitos. Inválida → null.
     */
    fun normalizeHex(raw: String?): String? {
        val digits = raw?.trim()?.removePrefix("#") ?: return null
        val expanded = when {
            digits.length == 6 -> digits
            digits.length == 3 -> digits.map { "$it$it" }.joinToString("")
            else -> return null
        }
        if (!expanded.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }) {
            return null
        }
        return "#" + expanded.lowercase()
    }
}

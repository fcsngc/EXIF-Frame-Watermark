package com.flavio.exifframe.nativeapp.data.frame

import android.content.Context
import androidx.compose.runtime.mutableStateOf

/**
 * Opções da aba Moldura, espelhadas do app atual (`#pane-frame`):
 * fonte do texto EXIF (Padrão/Mono/Serifada/Sistema + itálico/
 * sublinhado), cor da borda/fundo (Branco/Preto/Blur claro/Blur
 * escuro; tocar de novo na ativa volta ao fundo original), controles
 * da Live Moment, fonte das L-Series (Padrão/Oxanium), lado da faixa
 * lateral (Painéis e Axis) e texto das capas Cover (título/frase por
 * moldura, com sorteio de frase). Tudo persiste, como lá
 * (`state.exifFont/frameBg/lm/lFont/sideBand/coverText`).
 *
 * Diferença consciente: a fonte das L-Series nasce em Oxanium aqui
 * (é o visual já aprovado no nativo); no atual nasce em Padrão.
 * Trocar pra Padrão usa a fonte do sistema/Manrope nos textos delas.
 */
enum class ExifFontChoice { PADRAO, MONO, SERIF, SYSTEM }

enum class FrameBgChoice { WHITE, BLACK, BLUR_LIGHT, BLUR_DARK }

enum class SideBand { LEFT, RIGHT }

data class LiveMomentOptions(
    val logo: Boolean = true,
    val corners: Boolean = true,
    val params: Boolean = true,
    val model: Boolean = true,
    val shade: Boolean = true,
    val scale: Int = 100,
    val bottom: Float = 4.2f,
    val variant: String = "completa",
)

data class CoverText(val title: String, val quote: String)

/**
 * Cápsula de Vidro (moldura VIP original do nativo): vidro sobre a
 * foto com desfoque/refração/brilho/dispersão e geometria ajustável.
 * Todos 0..100, exceto largura/altura (percentuais) e posição
 * (percentual do centro). Persistido como as demais opções.
 */
data class GlassCapsuleOptions(
    // v0.61: vidro limpo/nítido — sem desfoque de fábrica, refração
    // moderada concentrada na borda (centro intocado), brilho e
    // dispersão discretos na faixa da borda.
    val blur: Int = 0,
    val refraction: Int = 45,
    val highlight: Int = 35,
    val dispersion: Int = 30,
    /** Largura da cápsula, % da largura da foto. */
    val width: Int = 88,
    /** Altura da cápsula, % da largura da foto. */
    val height: Int = 12,
    /** Raio do canto, % de metade da altura (100 = pílula). */
    val corner: Int = 100,
    /** Centro horizontal, % da largura. */
    val horizontal: Int = 50,
    /** Centro vertical, % da altura da foto. */
    val vertical: Int = 88,
)

data class FrameOptions(
    val exifFont: ExifFontChoice = ExifFontChoice.PADRAO,
    val exifItalic: Boolean = false,
    val exifUnderline: Boolean = false,
    /** Null = fundo original da moldura. */
    val frameBg: FrameBgChoice? = null,
    val liveMoment: LiveMomentOptions = LiveMomentOptions(),
    /** true = Oxanium; false = Padrão (sistema/Manrope). */
    val lSeriesOxanium: Boolean = true,
    val sideBand: SideBand = SideBand.RIGHT,
    val coverText: Map<String, CoverText> = DefaultCoverText,
    val glassCapsule: GlassCapsuleOptions = GlassCapsuleOptions(),
) {
    fun coverTextFor(frameId: String): CoverText =
        coverText[frameId] ?: DefaultCoverText[frameId] ?: CoverText("", "")

    fun withCoverText(frameId: String, text: CoverText): FrameOptions =
        copy(coverText = coverText + (frameId to text))

    companion object {
        val Default = FrameOptions()
        val CoverFrameIds = setOf("coverpure", "coverecho", "coverelysian")
        val SideBandFrameIds = setOf("panelsimple", "paneldetail", "lseries05")
        const val GlassCapsuleFrameId = "glasscapsule"
        val LSeriesFrameIds = setOf(
            "lseries01", "lseries02", "lseries03", "lseries04", "lseries05",
        )
    }
}

val DefaultCoverText: Map<String, CoverText> = mapOf(
    "coverpure" to CoverText(
        "PURE WIND", "I do not want to earn my living. I want to live.",
    ),
    "coverecho" to CoverText(
        "ECHO", "Creativity is a wild mind and a disciplined eye.",
    ),
    "coverelysian" to CoverText(
        "Elysian", "New green in woods, like my youth.",
    ),
)

/** Frases do sorteio da capa (COVER_QUOTES do app atual). */
val CoverQuotes: List<String> = listOf(
    "I do not want to earn my living. I want to live.",
    "Creativity is a wild mind and a disciplined eye.",
    "New green in woods, like my youth.",
    "The earth has music for those who listen.",
    "Wherever you go, go with all your heart.",
    "A photograph is a secret about a secret.",
    "We take photos as a return ticket to a moment otherwise gone.",
    "The best camera is the one that is with you.",
    "Every moment is a fresh beginning.",
    "Wander often, wonder always.",
    "Collect moments, not things.",
    "Light makes photography — embrace light.",
)

/**
 * Opções vigentes pro desenho fora de composição (exportação Canvas e
 * overlays, que não recebem parâmetro novo sem mudar o contrato das 31
 * molduras) — o equivalente ao `state` global do app atual. O editor
 * sincroniza a cada mudança e volta ao padrão ao sair, pra Home
 * continuar mostrando as amostras como lá.
 */
object FrameOptionsStore {
    // Estado snapshot (não var comum): a prévia lê `current` na fase
    // de desenho (drawOverlay das molduras) — com var comum, mudar
    // Modelo/Gradiente/Tamanho na aba Moldura não invalidava o
    // desenho e a prévia só atualizava ao sair da aba (bug Flavio
    // 2026-12-14). Como estado, toda leitura em composição/desenho
    // assina a invalidação e a prévia redesenha na hora.
    private val state = mutableStateOf(FrameOptions.Default)

    // Snapshot da exportação: a thread que desenha o cartão lê as
    // opções capturadas no clique, não o estado global que o usuário
    // pode estar mudando na tela ao mesmo tempo. ThreadLocal porque
    // as 31 molduras leem `current` direto no desenho Canvas (sem
    // parâmetro no contrato) e a exportação roda síncrona numa
    // thread só — o override nunca vaza pra prévia (outra thread) e
    // é restaurado no fim, mesmo com erro/OOM/retry amostrado.
    private val exportOverride = ThreadLocal<FrameOptions?>()

    var current: FrameOptions
        get() = exportOverride.get() ?: state.value
        set(value) {
            state.value = value
        }

    /** Roda [block] com [options] valendo como `current` nesta thread. */
    fun <T> withExportOptions(options: FrameOptions, block: () -> T): T {
        val previous = exportOverride.get()
        exportOverride.set(options)
        try {
            return block()
        } finally {
            if (previous == null) {
                exportOverride.remove()
            } else {
                exportOverride.set(previous)
            }
        }
    }
}

/** Persistência das opções da aba Moldura (SharedPreferences). */
object FrameOptionsPreferences {
    private const val PREFS = "lenzframe_frame_options"

    fun load(context: Context): FrameOptions {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        fun enumOrNull(name: String?): FrameBgChoice? =
            FrameBgChoice.entries.firstOrNull { it.name == name }
        val cover = DefaultCoverText.mapValues { (id, def) ->
            CoverText(
                title = prefs.getString("cover_${id}_t", def.title) ?: def.title,
                quote = prefs.getString("cover_${id}_q", def.quote) ?: def.quote,
            )
        }
        return FrameOptions(
            exifFont = ExifFontChoice.entries.firstOrNull {
                it.name == prefs.getString("exif_font", null)
            } ?: ExifFontChoice.PADRAO,
            exifItalic = prefs.getBoolean("exif_italic", false),
            exifUnderline = prefs.getBoolean("exif_underline", false),
            frameBg = enumOrNull(prefs.getString("frame_bg", null)),
            liveMoment = LiveMomentOptions(
                logo = prefs.getBoolean("lm_logo", true),
                corners = prefs.getBoolean("lm_corners", true),
                params = prefs.getBoolean("lm_params", true),
                model = prefs.getBoolean("lm_model", true),
                shade = prefs.getBoolean("lm_shade", true),
                scale = prefs.getInt("lm_scale", 100).coerceIn(65, 165),
                bottom = prefs.getFloat("lm_bottom", 4.2f).coerceIn(1f, 14f),
                variant = prefs.getString("lm_variant", "completa") ?: "completa",
            ),
            lSeriesOxanium = prefs.getBoolean("lseries_oxanium", true),
            sideBand = if (prefs.getString("side_band", "right") == "left") {
                SideBand.LEFT
            } else {
                SideBand.RIGHT
            },
            coverText = cover,
            glassCapsule = GlassCapsuleOptions(
                blur = prefs.getInt("gc_blur", 0).coerceIn(0, 100),
                refraction = prefs.getInt("gc_refraction", 45).coerceIn(0, 100),
                highlight = prefs.getInt("gc_highlight", 35).coerceIn(0, 100),
                dispersion = prefs.getInt("gc_dispersion", 30).coerceIn(0, 100),
                width = prefs.getInt("gc_width", 88).coerceIn(40, 98),
                height = prefs.getInt("gc_height", 12).coerceIn(7, 22),
                corner = prefs.getInt("gc_corner", 100).coerceIn(0, 100),
                horizontal = prefs.getInt("gc_horizontal", 50).coerceIn(0, 100),
                vertical = prefs.getInt("gc_vertical", 88).coerceIn(0, 100),
            ),
        )
    }

    fun save(context: Context, options: FrameOptions) {
        val editor = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("exif_font", options.exifFont.name)
            .putBoolean("exif_italic", options.exifItalic)
            .putBoolean("exif_underline", options.exifUnderline)
            .putBoolean("lm_logo", options.liveMoment.logo)
            .putBoolean("lm_corners", options.liveMoment.corners)
            .putBoolean("lm_params", options.liveMoment.params)
            .putBoolean("lm_model", options.liveMoment.model)
            .putBoolean("lm_shade", options.liveMoment.shade)
            .putInt("lm_scale", options.liveMoment.scale)
            .putFloat("lm_bottom", options.liveMoment.bottom)
            .putString("lm_variant", options.liveMoment.variant)
            .putBoolean("lseries_oxanium", options.lSeriesOxanium)
            .putInt("gc_blur", options.glassCapsule.blur)
            .putInt("gc_refraction", options.glassCapsule.refraction)
            .putInt("gc_highlight", options.glassCapsule.highlight)
            .putInt("gc_dispersion", options.glassCapsule.dispersion)
            .putInt("gc_width", options.glassCapsule.width)
            .putInt("gc_height", options.glassCapsule.height)
            .putInt("gc_corner", options.glassCapsule.corner)
            .putInt("gc_horizontal", options.glassCapsule.horizontal)
            .putInt("gc_vertical", options.glassCapsule.vertical)
            .putString(
                "side_band",
                if (options.sideBand == SideBand.LEFT) "left" else "right",
            )
        if (options.frameBg == null) {
            editor.remove("frame_bg")
        } else {
            editor.putString("frame_bg", options.frameBg.name)
        }
        options.coverText.forEach { (id, text) ->
            editor.putString("cover_${id}_t", text.title)
            editor.putString("cover_${id}_q", text.quote)
        }
        editor.apply()
    }
}

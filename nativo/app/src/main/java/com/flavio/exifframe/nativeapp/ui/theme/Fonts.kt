package com.flavio.exifframe.nativeapp.ui.theme

import android.content.Context
import android.graphics.Typeface
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.core.content.res.ResourcesCompat
import com.flavio.exifframe.nativeapp.R

/**
 * Fontes reais do LenzFrame, as mesmas do app atual, empacotadas offline
 * (nunca CDN — o app funciona sem internet):
 *
 * - **Manrope** (SIL OFL 1.1): interface inteira, como no app atual.
 * - **IBM Plex Mono** (SIL OFL 1.1): dados técnicos/mono das molduras
 *   (Letterbox, Filme 35mm, painéis) e linhas EXIF da UI.
 * - **Oxanium** (SIL OFL 1.1, Severin Meyer): parâmetros das 5 molduras
 *   VIP (Horizon, Centerpiece, Capsule, Signature, Axis).
 * - **Permanent Marker** (Apache License 2.0): assinatura da moldura
 *   Assinatura Manuscrita.
 *
 * Origem: os woff2 vendorizados do app atual (`www/fonts/` + Oxanium
 * embutida no index.html), convertidos pra TTF (latin + latin-ext
 * juntados; Manrope/Oxanium são variáveis lá — aqui viraram pesos
 * estáticos 400–800). A serifada editorial continua a do sistema
 * (Georgia no app atual também é fonte do sistema, não empacotada).
 *
 * Prévia (Compose) e exportação (Canvas) usam os mesmos arquivos:
 * [FontFamily]s abaixo pra prévia, [AppFonts.typeface] pro Canvas.
 */
val ManropeFamily = FontFamily(
    Font(R.font.manrope_400, FontWeight.Normal),
    Font(R.font.manrope_500, FontWeight.Medium),
    Font(R.font.manrope_600, FontWeight.SemiBold),
    Font(R.font.manrope_700, FontWeight.Bold),
    Font(R.font.manrope_800, FontWeight.ExtraBold),
)

val OxaniumFamily = FontFamily(
    Font(R.font.oxanium_400, FontWeight.Normal),
    Font(R.font.oxanium_500, FontWeight.Medium),
    Font(R.font.oxanium_600, FontWeight.SemiBold),
    Font(R.font.oxanium_700, FontWeight.Bold),
    Font(R.font.oxanium_800, FontWeight.ExtraBold),
)

val PlexMonoFamily = FontFamily(
    Font(R.font.ibmplexmono_400, FontWeight.Normal),
    Font(R.font.ibmplexmono_500, FontWeight.Medium),
    Font(R.font.ibmplexmono_600, FontWeight.SemiBold),
)

val PermanentMarkerFamily = FontFamily(
    Font(R.font.permanentmarker_400, FontWeight.Normal),
)

/** Famílias disponíveis pro desenho em Canvas (exportação e overlays). */
enum class FrameFont { MANROPE, OXANIUM, PLEX_MONO, PERMANENT_MARKER }

/**
 * Typefaces do Canvas, carregadas uma vez na abertura ([init] na
 * MainActivity) e cacheadas — o desenho de exportação não recebe
 * Context em todo helper. Sem init (não deve acontecer), cai na fonte
 * padrão do sistema em vez de quebrar.
 */
object AppFonts {
    private val cache = mutableMapOf<Int, Typeface>()
    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
        // Abertura leve (otimização 2026-12-14): só a Manrope da
        // interface carrega na largada; Oxanium/Plex
        // Mono/Permanent Marker carregam sob demanda no primeiro
        // desenho que pede (typeface abaixo), fora do caminho da
        // primeira tela.
        val ids = listOf(
            R.font.manrope_400, R.font.manrope_600,
            R.font.manrope_700, R.font.manrope_800,
        )
        // Pré-carga fora da main: init roda no onCreate, antes da
        // primeira tela — carregar 4 TTFs ali atrasava a abertura.
        // typeface() carrega sob demanda com trava se chegar antes.
        Thread {
            for (id in ids) {
                val loaded = ResourcesCompat.getFont(context, id)
                if (loaded != null) {
                    synchronized(cache) { cache.putIfAbsent(id, loaded) }
                }
            }
        }.start()
    }

    /** Typeface da família no peso pedido (400/500/600/700/800). */
    fun typeface(font: FrameFont, weight: Int = 400): Typeface {
        val id = when (font) {
            FrameFont.MANROPE -> when {
                weight >= 800 -> R.font.manrope_800
                weight >= 700 -> R.font.manrope_700
                weight >= 600 -> R.font.manrope_600
                weight >= 500 -> R.font.manrope_500
                else -> R.font.manrope_400
            }
            FrameFont.OXANIUM -> when {
                weight >= 800 -> R.font.oxanium_800
                weight >= 700 -> R.font.oxanium_700
                weight >= 600 -> R.font.oxanium_600
                weight >= 500 -> R.font.oxanium_500
                else -> R.font.oxanium_400
            }
            FrameFont.PLEX_MONO -> when {
                weight >= 600 -> R.font.ibmplexmono_600
                weight >= 500 -> R.font.ibmplexmono_500
                else -> R.font.ibmplexmono_400
            }
            FrameFont.PERMANENT_MARKER -> R.font.permanentmarker_400
        }
        synchronized(cache) {
            cache[id]?.let { return it }
            val loaded = appContext?.let {
                ResourcesCompat.getFont(it, id)
            }
            if (loaded != null) cache[id] = loaded
            return loaded ?: Typeface.DEFAULT
        }
    }
}

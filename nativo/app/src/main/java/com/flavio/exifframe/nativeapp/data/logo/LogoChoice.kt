package com.flavio.exifframe.nativeapp.data.logo

import android.content.Context

/**
 * Escolha de logo do usuário: marca, tamanho e opacidade.
 *
 * Decisão de desenho (documentada): a logo selecionada ocupa o lugar do
 * selo circular nas molduras que têm selo (Horizon, Centerpiece, Capsule,
 * Axis) e o lugar da assinatura na Signature — sempre nas cores originais
 * e em tamanho legível, nunca espremida sem cor dentro do círculo (o bug
 * conhecido do app atual). Com a logo LenzFrame selecionada (padrão), o
 * visual é o selo preto com o ƒ, como hoje.
 *
 * [sizePercent] escala a altura de referência do selo (50–150);
 * [opacityPercent] é a opacidade do desenho (20–100). Logos largas
 * (wordmarks) são limitadas pela largura máxima de cada moldura, então
 * nunca estouram a faixa — só ficam mais baixas.
 */
data class LogoChoice(
    val logo: BrandLogo = LogoCatalog.default,
    val sizePercent: Int = 100,
    val opacityPercent: Int = 100,
    /** Interruptor "Mostrar logo" da aba Logo (optShowLogo do atual). */
    val showLogo: Boolean = true,
    /** "Nenhum logo selecionado": sem marca nenhuma nas molduras. */
    val noneSelected: Boolean = false,
) {
    /** A marca aparece na moldura? (mostrar ligado e alguma selecionada) */
    val visible: Boolean get() = showLogo && !noneSelected
    val sizeScale: Float get() = sizePercent / 100f
    val alpha: Int get() = (opacityPercent * 255 / 100).coerceIn(0, 255)
}

/**
 * Tamanho desenhado da logo: altura = [referenceHeight] × escala, largura
 * pela proporção; se passar de [maxWidth], encolhe mantendo a proporção.
 * Mesma conta na prévia (dp) e na exportação (px) — só muda a unidade.
 */
fun logoFittedSize(
    choice: LogoChoice,
    referenceHeight: Float,
    maxWidth: Float,
): Pair<Float, Float> {
    var height = referenceHeight * choice.sizeScale
    var width = height * choice.logo.aspect
    if (width > maxWidth) {
        width = maxWidth
        height = width / choice.logo.aspect
    }
    return width to height
}

/** Persistência simples da escolha (SharedPreferences, sem dependência nova). */
object LogoPreferences {
    private const val PREFS = "lenzframe_logo"
    private const val KEY_ID = "logo_id"
    private const val KEY_SIZE = "logo_size"
    private const val KEY_OPACITY = "logo_opacity"
    private const val KEY_SHOW = "logo_show"
    private const val KEY_NONE = "logo_none"

    fun load(context: Context): LogoChoice {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return LogoChoice(
            logo = LogoCatalog.byId(prefs.getString(KEY_ID, null)),
            sizePercent = prefs.getInt(KEY_SIZE, 100).coerceIn(50, 150),
            opacityPercent = prefs.getInt(KEY_OPACITY, 100).coerceIn(20, 100),
            showLogo = prefs.getBoolean(KEY_SHOW, true),
            noneSelected = prefs.getBoolean(KEY_NONE, false),
        )
    }

    fun save(context: Context, choice: LogoChoice) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_ID, choice.logo.id)
            .putInt(KEY_SIZE, choice.sizePercent)
            .putInt(KEY_OPACITY, choice.opacityPercent)
            .putBoolean(KEY_SHOW, choice.showLogo)
            .putBoolean(KEY_NONE, choice.noneSelected)
            .apply()
    }
}

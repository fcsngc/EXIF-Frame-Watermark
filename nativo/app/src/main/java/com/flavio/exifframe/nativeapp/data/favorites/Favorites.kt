package com.flavio.exifframe.nativeapp.data.favorites

import android.content.Context

/**
 * Molduras favoritas do usuário, guardadas pelos IDs internos estáveis
 * (os mesmos do app atual — renomear a moldura não quebra o favorito).
 * SharedPreferences, sem dependência nova, como logo/perfil.
 */
object FavoritesPreferences {
    private const val PREFS = "lenzframe_favorites"
    private const val KEY_IDS = "favorite_frame_ids"

    fun load(context: Context): Set<String> =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getStringSet(KEY_IDS, emptySet())
            ?.toSet()
            ?: emptySet()

    fun save(context: Context, ids: Set<String>) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putStringSet(KEY_IDS, ids)
            .apply()
    }

    /** Alterna o favorito e devolve o conjunto novo (já persistido). */
    fun toggle(context: Context, current: Set<String>, frameId: String): Set<String> {
        val next = if (frameId in current) current - frameId else current + frameId
        save(context, next)
        return next
    }
}

package com.flavio.exifframe.nativeapp.data.review

import android.app.Activity
import android.content.Context
import android.os.Build
import com.flavio.exifframe.nativeapp.data.stats.EditingStats
import com.google.android.play.core.review.ReviewManagerFactory

/**
 * Avaliação na Play (decisão do Flavio 2026-12-14): pede depois de
 * exportar foto, com freio próprio além da cota da Google —
 * só instalação da Play, só depois de algumas exportações (a
 * pessoa já viu valor), no máximo 1 tentativa a cada 90 dias.
 * A Google decide se a folha aparece; sem callback de resultado.
 */
object InAppReview {

    private const val PREFS = "lenzframe_review"
    private const val KEY_LAST_ASK = "last_ask_ms"
    private const val MIN_EXPORTS = 3
    private const val MIN_INTERVAL_MS = 90L * 24 * 60 * 60 * 1000

    fun maybeAskAfterExport(activity: Activity) {
        if (!installedFromPlay(activity)) return
        if (EditingStats.snapshot(activity).total < MIN_EXPORTS) return
        val prefs = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        if (now - prefs.getLong(KEY_LAST_ASK, 0L) < MIN_INTERVAL_MS) return
        // Marca antes de pedir: mesmo se a folha não aparecer
        // (cota da Google), não fica tentando a cada exportação.
        prefs.edit().putLong(KEY_LAST_ASK, now).apply()
        runCatching {
            val manager = ReviewManagerFactory.create(activity)
            manager.requestReviewFlow().addOnCompleteListener { task ->
                if (task.isSuccessful && !activity.isFinishing) {
                    runCatching {
                        manager.launchReviewFlow(activity, task.result)
                    }
                }
            }
        }
    }

    private fun installedFromPlay(context: Context): Boolean =
        runCatching {
            val installer = if (Build.VERSION.SDK_INT >= 30) {
                context.packageManager
                    .getInstallSourceInfo(context.packageName)
                    .installingPackageName
            } else {
                @Suppress("DEPRECATION")
                context.packageManager
                    .getInstallerPackageName(context.packageName)
            }
            installer == "com.android.vending"
        }.getOrDefault(false)
}

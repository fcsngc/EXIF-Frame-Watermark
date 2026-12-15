package com.flavio.exifframe.nativeapp.data.stats

import android.content.Context
import java.util.Calendar

/**
 * Estatísticas de edição locais (decisão do Flavio 2026-12-14):
 * total exportado + atividade das últimas semanas, só no aparelho
 * (SharedPreferences próprias, nada sai daqui). Contagem por dia
 * (chave yyyyMMdd local), podada pra ~10 semanas; o total é um
 * contador separado que nunca poda.
 */
object EditingStats {

    private const val PREFS = "lenzframe_stats"
    private const val KEY_TOTAL = "total_exported"
    private const val KEY_DAYS = "per_day"
    private const val KEEP_DAYS = 70

    data class Snapshot(
        val total: Int,
        /** Exportações por semana, da mais antiga pra atual (8). */
        val lastWeeks: List<Int>,
        val thisWeek: Int,
    )

    private fun dayKey(cal: Calendar): Int =
        cal.get(Calendar.YEAR) * 10000 +
            (cal.get(Calendar.MONTH) + 1) * 100 +
            cal.get(Calendar.DAY_OF_MONTH)

    @Synchronized
    fun recordExport(context: Context, count: Int = 1) {
        if (count <= 0) return
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val days = parseDays(prefs.getString(KEY_DAYS, null)).toMutableMap()
        val today = dayKey(Calendar.getInstance())
        days[today] = (days[today] ?: 0) + count
        // Poda: mantém só os últimos KEEP_DAYS dias.
        val cutoff = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -KEEP_DAYS)
        }
        val cutoffKey = dayKey(cutoff)
        days.keys.removeAll { it < cutoffKey }
        prefs.edit()
            .putInt(KEY_TOTAL, prefs.getInt(KEY_TOTAL, 0) + count)
            .putString(
                KEY_DAYS,
                days.entries.joinToString(",") { "${it.key}:${it.value}" },
            )
            .apply()
    }

    fun snapshot(context: Context): Snapshot {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val days = parseDays(prefs.getString(KEY_DAYS, null))
        // Semanas de 7 dias terminando hoje (janela móvel, simples
        // e honesta — sem depender do dia da semana do locale).
        val weeks = MutableList(8) { 0 }
        val cal = Calendar.getInstance()
        for (offset in 0 until 56) {
            val c = cal.clone() as Calendar
            c.add(Calendar.DAY_OF_YEAR, -offset)
            val n = days[dayKey(c)] ?: 0
            weeks[7 - offset / 7] += n
        }
        return Snapshot(
            total = prefs.getInt(KEY_TOTAL, 0),
            lastWeeks = weeks,
            thisWeek = weeks.last(),
        )
    }

    private fun parseDays(raw: String?): Map<Int, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return raw.split(",").mapNotNull { part ->
            val kv = part.split(":")
            if (kv.size != 2) return@mapNotNull null
            val k = kv[0].toIntOrNull() ?: return@mapNotNull null
            val v = kv[1].toIntOrNull() ?: return@mapNotNull null
            k to v
        }.toMap()
    }
}

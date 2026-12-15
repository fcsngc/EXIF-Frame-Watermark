package com.flavio.exifframe.nativeapp.ui.theme

import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import kotlin.math.floor

/**
 * Tique háptico sutil ao deslizar ajustes (pedido do Flavio
 * 2026-12-15): vibra ao CRUZAR cada marca da régua/slider — nunca
 * contínuo a cada pixel — e um tique mais firme ao cruzar o zero
 * (detente central das faixas simétricas, ex.: Brilho -60..80).
 *
 * Respeita o ajuste do sistema ("feedback tátil" desligado = sem
 * tique; conferido aqui e também pelo próprio
 * [View.performHapticFeedback]). Não há ajuste dentro do app.
 * Sem permissão VIBRATE: feedback tátil de view não precisa.
 *
 * Uso: um [TickHaptics] por controle (remember com a faixa/rótulo,
 * pra trocar de ferramenta não herdar a marca anterior) e chamar
 * [onValue] a cada mudança vinda do dedo.
 */
class TickHaptics internal constructor(
    private val view: View,
    private val systemEnabled: Boolean,
) {
    private var lastTickIndex: Int? = null
    private var lastValue: Float? = null
    private var lastTickAtMs: Long = 0L

    /**
     * [value] novo do controle em [range]. A régua de Ajustes tem
     * 41 marcas (40 intervalos) — o tique segue a mesma divisão em
     * qualquer slider, então a sensação é igual em todos.
     */
    fun onValue(value: Float, range: ClosedFloatingPointRange<Float>) {
        val span = range.endInclusive - range.start
        if (span <= 0f || !systemEnabled) {
            lastValue = value
            return
        }
        val previous = lastValue
        lastValue = value
        val step = span / TICKS
        val index = floor(((value - range.start) / step).toDouble()).toInt()
        val previousIndex = lastTickIndex
        lastTickIndex = index
        if (previous == null || previousIndex == null) return

        // Detente do zero: cruzar o 0 numa faixa que o contém por
        // dentro (não nas pontas 0..100) dá o tique firme, e ele
        // vence o tique comum do mesmo movimento.
        val zeroInside = range.start < 0f && range.endInclusive > 0f
        val crossedZero = zeroInside &&
            ((previous < 0f && value >= 0f) || (previous > 0f && value <= 0f))
        val now = SystemClock.uptimeMillis()
        if (crossedZero) {
            lastTickAtMs = now
            view.performHapticFeedback(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    HapticFeedbackConstants.CONFIRM
                } else {
                    HapticFeedbackConstants.CLOCK_TICK
                },
            )
            return
        }
        if (index == previousIndex) return
        // Arrastada rápida cruza muitas marcas de uma vez: teto de
        // ~35 tiques/s pra não virar zumbido contínuo.
        if (now - lastTickAtMs < MIN_TICK_INTERVAL_MS) return
        lastTickAtMs = now
        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
    }

    /** Tique firme do ímã central (pad Tom/Cor). */
    fun snap() {
        if (!systemEnabled) return
        view.performHapticFeedback(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                HapticFeedbackConstants.CONFIRM
            } else {
                HapticFeedbackConstants.CLOCK_TICK
            },
        )
    }

    private companion object {
        const val TICKS = 40
        const val MIN_TICK_INTERVAL_MS = 28L
    }
}

/**
 * [TickHaptics] lembrado por [key] (faixa/rótulo do controle):
 * trocar de ferramenta/slider zera a marca de referência, então o
 * primeiro movimento não tica por herança do controle anterior.
 */
@Composable
fun rememberTickHaptics(key: Any? = Unit): TickHaptics {
    val view = LocalView.current
    val context = LocalContext.current
    return remember(view, key) {
        val systemEnabled = runCatching {
            Settings.System.getInt(
                context.contentResolver,
                Settings.System.HAPTIC_FEEDBACK_ENABLED,
                1,
            ) == 1
        }.getOrDefault(true)
        TickHaptics(view, systemEnabled)
    }
}

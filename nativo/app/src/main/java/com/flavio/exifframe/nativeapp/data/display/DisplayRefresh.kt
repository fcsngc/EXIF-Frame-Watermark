package com.flavio.exifframe.nativeapp.data.display

import android.app.Activity
import android.content.Context
import android.os.Build
import android.view.Display
import kotlin.math.roundToInt

/**
 * Taxa de atualização da tela (120 Hz etc.).
 *
 * Sem nenhum pedido, vários aparelhos (OriginOS incluso) seguram
 * apps "desconhecidos" em 60 Hz mesmo com a tela em 120 Hz — era o
 * que o Flavio via ao entrar no app. O pedido correto é um voto,
 * não uma ordem: [android.view.WindowManager.LayoutParams
 * .preferredRefreshRate] + `preferredDisplayModeId` do modo de
 * maior taxa **na mesma resolução atual** (sem trocar resolução,
 * sem piscar a tela). Equivale a `Surface.setFrameRate` com
 * `CHANGE_FRAME_RATE_ONLY_IF_SEAMLESS`: o sistema sobe pra taxa
 * pedida quando dá pra trocar sem corte e continua podendo baixar
 * com a tela parada/economia de bateria — fluidez no gesto sem
 * travar o painel em 120 Hz o tempo todo.
 */
object DisplayRefresh {

    data class Info(
        val currentHz: Float,
        val maxHz: Float,
        val requestedHz: Float,
    )

    private fun displayOf(activity: Activity): Display? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            activity.display
        } else {
            @Suppress("DEPRECATION")
            activity.windowManager.defaultDisplay
        }

    /** Modo de maior taxa na mesma resolução do modo atual. */
    private fun bestMode(display: Display): Display.Mode? {
        val modes = display.supportedModes ?: return null
        if (modes.isEmpty()) return null
        val current = display.mode
        val sameResolution = modes.filter {
            it.physicalWidth == current.physicalWidth &&
                it.physicalHeight == current.physicalHeight
        }
        return (sameResolution.ifEmpty { modes.toList() })
            .maxByOrNull { it.refreshRate }
    }

    /**
     * Pede a maior taxa do display pra janela do app. Chamar na
     * criação e ao voltar pra frente (display/modo pode ter mudado).
     * Devolve o que foi pedido, ou null sem display/modos.
     */
    fun requestHighest(activity: Activity): Info? {
        val display = displayOf(activity) ?: return null
        val best = bestMode(display) ?: return null
        val window = activity.window
        val attrs = window.attributes
        // Os dois pedidos apontando pra mesma taxa: o modeId é o que
        // alguns OEMs honram; o preferredRefreshRate é o caminho
        // recomendado pelo Android. Com modeId presente o segundo é
        // ignorado pelo framework — sem contradição (ambos 120 Hz).
        attrs.preferredDisplayModeId = best.modeId
        attrs.preferredRefreshRate = best.refreshRate
        window.attributes = attrs
        if (Build.VERSION.SDK_INT >= 35) {
            // Boost de taxa ao tocar explicitamente ligado (padrão,
            // mas garante que economia de energia não desligou).
            window.setFrameRateBoostOnTouchEnabled(true)
        }
        return Info(
            currentHz = display.refreshRate,
            maxHz = best.refreshRate,
            requestedHz = best.refreshRate,
        )
    }

    /** Leitura pra tela de Diagnóstico (sem pedir nada de novo). */
    fun info(context: Context): Info? {
        val activity = context as? Activity ?: return null
        val display = displayOf(activity) ?: return null
        val best = bestMode(display) ?: return null
        return Info(
            currentHz = display.refreshRate,
            maxHz = best.refreshRate,
            requestedHz = activity.window.attributes.preferredRefreshRate,
        )
    }

    fun formatHz(hz: Float): String = "${hz.roundToInt()} Hz"
}

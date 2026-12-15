package com.flavio.exifframe.nativeapp.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Sistema de movimento do LenzFrame (passe v0.65): curvas e
 * modificadores compartilhados pra toda a interface falar a mesma
 * língua — entrada desacelerando (slow-out), saída acelerando
 * (slow-in), troca de estado com slow in/out dos dois lados.
 * Tudo aqui anima só transform/alpha (graphicsLayer), sem blur e
 * sem relayout: nenhum quadro recompõe a tela, só invalida a
 * layer. Animações de UI ficam abaixo de 300 ms; as únicas
 * exceções são o progresso de renderização (trabalho real) e as
 * partículas do sucesso, que assentam e somem (peak-end).
 * Movimento reduzido do sistema desliga tudo (salto direto),
 * como no resto do app.
 */

/** Entrada: rápido no começo, assenta suave no fim. */
val LenzEaseOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

/** Saída: sai devagar e acelera pra fora. */
val LenzEaseIn = CubicBezierEasing(0.55f, 0f, 0.85f, 0.36f)

/** Slow in/out: acelera e desacelera (trocas de estado). */
val LenzEaseInOut = CubicBezierEasing(0.42f, 0f, 0.24f, 1f)

/**
 * Entrada escalonada (stagger): cada item sobe 14dp, cresce de
 * 0,97 e aparece, atrasado [index] × 28 ms (teto no 8º item pra
 * lista longa não demorar). [enabled] desligado = sem animação
 * (ex.: cards da Home depois da primeira entrada, pra rolar de
 * volta não repetir o efeito). Interruptível: é um Animatable,
 * trocar de tela no meio só cancela a corrotina.
 */
@Composable
fun Modifier.staggerIn(
    index: Int,
    enabled: Boolean = true,
    key: Any? = Unit,
): Modifier {
    val reducedMotion = LocalReducedMotion.current
    val progress = remember(key) {
        Animatable(if (reducedMotion || !enabled) 1f else 0f)
    }
    LaunchedEffect(key, enabled, reducedMotion) {
        if (reducedMotion || !enabled) {
            progress.snapTo(1f)
        } else if (progress.value < 1f) {
            delay(index.coerceIn(0, 8) * 28L)
            progress.animateTo(1f, tween(240, easing = LenzEaseOut))
        }
    }
    return this.graphicsLayer {
        val p = progress.value
        alpha = p
        translationY = (1f - p) * 14.dp.toPx()
        val scale = 0.97f + 0.03f * p
        scaleX = scale
        scaleY = scale
        transformOrigin = TransformOrigin(0.5f, 0.85f)
    }
}

/**
 * Entrada ciente da origem: o painel nasce do canto onde fica o
 * gatilho que o abriu ([originX]/[originY] 0..1) — escala de
 * 0,92 com a origem naquele canto + fade, 260 ms slow-out.
 * Usado no overflow ⋯ (origem topo-direita), diálogos (centro)
 * e troca Home↔Configurações (origem no lado da pílula).
 */
@Composable
fun Modifier.originIn(
    originX: Float = 0.5f,
    originY: Float = 0.5f,
    key: Any? = Unit,
    slideXDp: Float = 0f,
    slideYDp: Float = 0f,
): Modifier {
    val reducedMotion = LocalReducedMotion.current
    val progress = remember(key) {
        Animatable(if (reducedMotion) 1f else 0f)
    }
    LaunchedEffect(key, reducedMotion) {
        if (reducedMotion) progress.snapTo(1f)
        else if (progress.value < 1f) {
            progress.animateTo(1f, tween(260, easing = LenzEaseOut))
        }
    }
    return this.graphicsLayer {
        val p = progress.value
        alpha = p
        val scale = 0.92f + 0.08f * p
        scaleX = scale
        scaleY = scale
        translationX = (1f - p) * slideXDp.dp.toPx()
        translationY = (1f - p) * slideYDp.dp.toPx()
        transformOrigin = TransformOrigin(originX, originY)
    }
}

/**
 * Elástico de overscroll (rubber banding): arrastar além da
 * borda desloca o conteúdo com resistência crescente (teto
 * [maxDp]) e soltar volta com mola — o gesto nunca bate numa
 * parede seca. Aplicar FORA do rolável na cadeia (antes de
 * verticalScroll/LazyGrid/pager). Só consome o que o filho não
 * consumiu (onPostScroll) e devolve primeiro ao reverter
 * (onPreScroll), então rolagem normal e pager não mudam.
 * Transform puro; movimento reduzido = sem efeito.
 */
@Composable
fun Modifier.rubberBand(
    vertical: Boolean = true,
    maxDp: Dp = 56.dp,
): Modifier {
    val reducedMotion = LocalReducedMotion.current
    if (reducedMotion) return this
    val maxPx = with(LocalDensity.current) { maxDp.toPx() }
    var offsetPx by remember { mutableFloatStateOf(0f) }
    val scope = rememberCoroutineScope()
    var springJob by remember { androidx.compose.runtime.mutableStateOf<Job?>(null) }

    fun springBack() {
        if (offsetPx == 0f) return
        springJob?.cancel()
        springJob = scope.launch {
            animate(
                initialValue = offsetPx,
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = 0.72f,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            ) { value, _ -> offsetPx = value }
        }
    }

    val connection = remember(vertical, maxPx) {
        object : NestedScrollConnection {
            override fun onPreScroll(
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                val delta = if (vertical) available.y else available.x
                val current = offsetPx
                // Revertendo o elástico: consome o arrasto de
                // volta antes de rolar o conteúdo (o dedo anda
                // 1/0,38 do que o conteúdo andou na ida).
                if (current == 0f || delta == 0f ||
                    (current > 0f) == (delta > 0f)
                ) {
                    return Offset.Zero
                }
                springJob?.cancel()
                val consumedDelta = delta.coerceIn(
                    -abs(current) / 0.38f, abs(current) / 0.38f,
                )
                offsetPx = current + consumedDelta * 0.38f
                return if (vertical) {
                    Offset(0f, consumedDelta)
                } else {
                    Offset(consumedDelta, 0f)
                }
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                val delta = if (vertical) available.y else available.x
                if (delta == 0f) return Offset.Zero
                springJob?.cancel()
                // Resistência crescente: quanto mais esticado,
                // menos cada pixel do dedo desloca.
                val stretch = (abs(offsetPx) / maxPx).coerceIn(0f, 1f)
                val factor = 0.38f * (1f - 0.75f * stretch)
                offsetPx = (offsetPx + delta * factor)
                    .coerceIn(-maxPx, maxPx)
                return if (vertical) {
                    Offset(0f, delta)
                } else {
                    Offset(delta, 0f)
                }
            }

            override suspend fun onPreFling(
                available: Velocity,
            ): Velocity {
                springBack()
                return Velocity.Zero
            }
        }
    }
    return this
        .nestedScroll(connection)
        .graphicsLayer {
            if (vertical) translationY = offsetPx
            else translationX = offsetPx
        }
        // Soltar sem fling (devagar) também volta: observa o
        // toque sem consumir, como o pressSpring.
        .pointerInput(vertical) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    if (event.changes.none { it.pressed }) springBack()
                }
            }
        }
}

/**
 * Fade nas bordas de esteira/carrossel rolável: o conteúdo some
 * gradualmente nos [fadeWidth] das pontas em vez de cortar seco,
 * sinalizando que há mais pra rolar. Máscara DstIn sobre layer
 * offscreen do tamanho da esteira (altura pequena, custo baixo);
 * o fundo atrás (pílula/folha) aparece pelo fade. Aplicar no
 * próprio rolável (LazyRow/Row com horizontalScroll).
 */
@Composable
fun Modifier.edgeFadeHorizontal(fadeWidth: Dp = 28.dp): Modifier {
    val fadePx = with(LocalDensity.current) { fadeWidth.toPx() }
    return this
        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .drawWithContent {
            drawContent()
            if (size.width <= fadePx * 2f) return@drawWithContent
            val stops = arrayOf(
                0f to Color.Transparent,
                (fadePx / size.width) to Color.Black,
                (1f - fadePx / size.width) to Color.Black,
                1f to Color.Transparent,
            )
            drawRect(
                brush = Brush.horizontalGradient(
                    colorStops = stops,
                    startX = 0f,
                    endX = size.width,
                ),
                blendMode = BlendMode.DstIn,
            )
        }
}

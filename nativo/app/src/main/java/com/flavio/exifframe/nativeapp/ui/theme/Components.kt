package com.flavio.exifframe.nativeapp.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp


/**
 * Mola de toque do app atual (`:active{transform:scale(.86–.92)}`
 * com transição curta): encolhe pra [pressedScale] enquanto o dedo
 * está em cima e volta com mola ao soltar. Só OBSERVA o toque na
 * passagem inicial, sem consumir nada — o `clickable` de quem chama
 * continua dono do clique, do ripple e da acessibilidade (TalkBack/
 * teclado clicam igual, só sem o encolhimento). Aplicar no início da
 * cadeia (antes de clip/background/clickable) pra escalar o elemento
 * inteiro, como o transform do CSS. [enabled] desligado = sem efeito
 * (botão desabilitado não encolhe).
 */
@Composable
fun Modifier.pressSpring(
    pressedScale: Float = 0.92f,
    enabled: Boolean = true,
): Modifier {
    val reducedMotion = LocalReducedMotion.current
    var pressed by remember { mutableStateOf(false) }
    // State (sem `by`): a leitura fica DENTRO do graphicsLayer
    // (fase de layer/desenho) — a animação da mola não recompõe
    // quem chama a cada quadro, só invalida a layer.
    val scale = animateFloatAsState(
        targetValue = if (pressed && enabled && !reducedMotion) {
            pressedScale
        } else {
            1f
        },
        // Mola interruptível com leve overshoot na volta
        // (follow-through): soltar passa um fio de 1 e assenta.
        animationSpec = spring(
            dampingRatio = 0.55f,
            stiffness = Spring.StiffnessMediumLow * 3.5f,
        ),
        label = "pressSpring",
    )
    return this
        .graphicsLayer {
            // Squash/stretch sutil: encolhe mais na vertical que
            // na horizontal (botão/chip "amassa" em vez de só
            // diminuir) — magnitudes de antes, só a proporção.
            val s = scale.value
            scaleY = s
            scaleX = 1f - (1f - s) * 0.72f
        }
        .pointerInput(enabled, reducedMotion) {
            if (!enabled || reducedMotion) return@pointerInput
            awaitPointerEventScope {
                var downPosition: androidx.compose.ui.geometry.Offset? = null
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val change = event.changes.firstOrNull { it.pressed }
                    if (change == null) {
                        pressed = false
                        downPosition = null
                    } else {
                        val down = downPosition ?: change.position
                        downPosition = down
                        // Arrastou além do slop = rolagem/pager, não
                        // toque: solta a mola (o :active de lá também
                        // cancela ao rolar).
                        pressed = (change.position - down).getDistance() <=
                            viewConfiguration.touchSlop
                    }
                }
            }
        }
}

/**
 * Interruptor espelhado do `.toggle` do app atual: 48×28, trilho
 * surface3 → laranja quando ligado, bolinha branca de 22 deslizando.
 */
@Composable
fun LenzToggle(
    checked: Boolean,
    contentDescription: String? = null,
    onCheckedChange: (Boolean) -> Unit,
) {
    // State (sem `by`): lido no offset{} (fase de layout), a
    // bolinha desliza sem recompor o interruptor a cada quadro.
    val reducedMotion = LocalReducedMotion.current
    val thumbOffset = animateDpAsState(
        targetValue = if (checked) 23.dp else 3.dp,
        animationSpec = if (reducedMotion) {
            androidx.compose.animation.core.snap()
        } else {
            // Follow-through: a bolinha passa um fio do destino
            // e assenta, em vez de parar seca.
            androidx.compose.animation.core.spring(
                dampingRatio = 0.68f,
                stiffness = Spring.StiffnessMediumLow * 2.2f,
            )
        },
        label = "toggleThumb",
    )
    Box(
        modifier = Modifier
            .pressSpring(0.88f)
            .size(width = 48.dp, height = 28.dp)
            .clip(RoundedCornerShape(50))
            .background(if (checked) LenzOrange else LenzSurface3)
            // Semântica de interruptor de verdade (TalkBack anuncia
            // ligado/desligado e alterna), não um clique genérico.
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .then(
                if (contentDescription != null) {
                    Modifier.semantics {
                        this.contentDescription = contentDescription
                    }
                } else {
                    Modifier
                },
            ),
    ) {
        Box(
            modifier = Modifier
                .offset {
                    androidx.compose.ui.unit.IntOffset(
                        thumbOffset.value.roundToPx(),
                        3.dp.roundToPx(),
                    )
                }
                .size(22.dp)
                .clip(CircleShape)
                .background(Color.White),
        )
    }
}

/**
 * Linha de interruptor (`.switchrow`): rótulo 13.5 à esquerda,
 * interruptor à direita, fio `--line` embaixo.
 */
@Composable
fun LenzSwitchRow(
    label: String,
    checked: Boolean,
    showDivider: Boolean = true,
    note: String? = null,
    onCheckedChange: (Boolean) -> Unit,
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    label,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                if (note != null) {
                    Text(
                        note,
                        fontSize = 12.sp,
                        color = LenzTextSecondary,
                        lineHeight = 17.sp,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
            LenzToggle(checked, contentDescription = label) {
                onCheckedChange(it)
            }
        }
        if (showDivider) {
            Box(
                Modifier.fillMaxWidth().height(1.dp).background(LenzLine),
            )
        }
    }
}

/**
 * Campo de texto espelhado do CSS (`input[type=text]`): fundo surface2,
 * borda `--line`, raio 12, altura 48, padding 14, fonte 16; foco com
 * borda laranja. Rótulo pequeno acima, como nos `.field` do atual.
 */
@Composable
fun LenzTextField(
    label: String,
    value: String,
    placeholder: String = "",
    onValueChange: (String) -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    Column {
        if (label.isNotEmpty()) {
            Text(
                label,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = LenzTextPrimary,
            )
            Spacer(Modifier.height(6.dp))
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(LenzSurfaceVariant)
                .border(
                    1.dp,
                    if (focused) LenzOrange.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.14f),
                    RoundedCornerShape(12.dp),
                )
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (value.isEmpty() && placeholder.isNotEmpty()) {
                Text(placeholder, fontSize = 16.sp, color = LenzTextMuted2)
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = LenzTextPrimary,
                    fontSize = 16.sp,
                    fontFamily = ManropeFamily,
                ),
                cursorBrush = SolidColor(LenzOrange),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focused = it.isFocused },
            )
        }
    }
}

/** Selo VIP dourado (`.vip-badge`): 10px/800, ls .18em, padding 4/7/3, raio 3. */
@Composable
fun VipBadge() {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(LenzGold.copy(alpha = 0.92f))
            .padding(start = 5.dp, end = 5.dp, top = 2.5.dp, bottom = 2.dp),
    ) {
        Text(
            "VIP",
            fontSize = 8.5.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.1.sp,
            // .vip-badge: line-height 1.2 (12px), sem o respiro
            // extra de fonte do Android — o selo fica com a altura
            // do CSS (12 + padding 4/3 = 19) e centrado na aba.
            lineHeight = 10.sp,
            style = TextStyle(
                platformStyle = androidx.compose.ui.text.PlatformTextStyle(
                    includeFontPadding = false,
                ),
            ),
            color = Color(0xFF171A1D),
        )
    }
}

/** Cabeçalho de seção da folha (`.lf-sec-head h3`): 14.5/800, resto muted. */
@Composable
fun SectionHead(title: String, suffix: String? = null) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            title,
            fontSize = 14.5.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.145).sp,
            color = Color.White,
        )
        if (suffix != null) {
            Text(
                " · $suffix",
                fontSize = 14.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = LenzTextSecondary,
            )
        }
    }
}

/** Pílula de vidro que envolve as esteiras (`.lf-belt-pill`). */
@Composable
fun BeltPill(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(26.dp))
            .padding(horizontal = 8.dp, vertical = 10.dp),
    ) {
        content()
    }
}

/**
 * Wordmark do LenzFrame como imagem, o mesmo PNG do app atual
 * (`.home-wordmark` 23px, `.splash-wordmark` 28px, `.pf-wordmark`
 * 20px) — extraído do index.html pra `res/drawable-nodpi/wordmark.png`.
 */
@androidx.compose.runtime.Composable
fun Wordmark(height: androidx.compose.ui.unit.Dp) {
    androidx.compose.foundation.Image(
        painter = androidx.compose.ui.res.painterResource(
            com.flavio.exifframe.nativeapp.R.drawable.wordmark,
        ),
        contentDescription = "LenzFrame",
        modifier = Modifier.height(height),
        contentScale = androidx.compose.ui.layout.ContentScale.FillHeight,
    )
}

/**
 * Toast de vidro do app atual (`.toast`): pílula
 * `rgba(28,28,30,.82)` com borda branca 12%, texto 13.5/700, sobe
 * 20px com fade em .25s e some em 2,6s — substitui o Snackbar do
 * Material. [message] null = escondido; trocar a mensagem reinicia
 * o tempo. Sem desfoque de fundo (v0.42): só o véu translúcido +
 * reflexo de borda, mesma cor de antes.
 * A posição (a 100px do fundo, ou acima da folha do editor) é de
 * quem chama, via [modifier] — o toast nunca cobre os controles.
 */
@androidx.compose.runtime.Composable
fun GlassToast(
    message: String?,
    modifier: Modifier = Modifier,
) {
    var visible by androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateOf(false)
    }
    var shown by androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateOf("")
    }
    androidx.compose.runtime.LaunchedEffect(message) {
        if (message != null) {
            shown = message
            visible = true
            kotlinx.coroutines.delay(2600)
            visible = false
        }
    }
    // .toast final: transition .25s cubic-bezier(.32,.72,.24,1),
    // translateY(20px) -> 0, width max-content com max-width 92vw.
    val toastEasing = CubicBezierEasing(0.32f, 0.72f, 0.24f, 1f)
    val toastRisePx = with(androidx.compose.ui.platform.LocalDensity.current) {
        20.dp.roundToPx()
    }
    val toastMaxWidth = (
        androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp * 0.92f
        ).dp
    val reducedMotion = LocalReducedMotion.current
    androidx.compose.animation.AnimatedVisibility(
        visible = visible,
        enter = if (reducedMotion) {
            androidx.compose.animation.EnterTransition.None
        } else androidx.compose.animation.fadeIn(
            androidx.compose.animation.core.tween(250, easing = toastEasing),
        ) + androidx.compose.animation.slideInVertically(
            androidx.compose.animation.core.tween(250, easing = toastEasing),
        ) { toastRisePx },
        exit = if (reducedMotion) {
            androidx.compose.animation.ExitTransition.None
        } else androidx.compose.animation.fadeOut(
            androidx.compose.animation.core.tween(250, easing = toastEasing),
        ) + androidx.compose.animation.slideOutVertically(
            androidx.compose.animation.core.tween(250, easing = toastEasing),
        ) { toastRisePx },
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = toastMaxWidth)
                .glassShadow(RoundedCornerShape(50), elevation = 16.dp)
                .clip(RoundedCornerShape(50))
                .glassSurface(tint = Color(0xD123272B))
                .liquidGlass(cornerRadius = 999.dp, intensity = 0.85f)
                .glassBorder(RoundedCornerShape(50), alpha = 0.12f)
                .padding(horizontal = 18.dp, vertical = 11.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                shown,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = LenzTextPrimary,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }
    }
}

/**
 * Entrada de painel do app atual (`lfPanelIn`: opacity 0 +
 * translateX(18px) → normal, .38s var(--lf-ease); sub-abas da
 * Cor Pro .35s). Reexecuta quando [key] muda (troca de aba).
 */
@Composable
fun Modifier.panelIn(key: Any?, durationMillis: Int = 260): Modifier {
    val reducedMotion = LocalReducedMotion.current
    val progress = remember(key) { Animatable(0f) }
    LaunchedEffect(key, reducedMotion) {
        if (reducedMotion) {
            progress.snapTo(1f)
        } else {
            progress.animateTo(
                1f,
                tween(durationMillis, easing = LenzEaseOut),
            )
        }
    }
    return this.graphicsLayer {
        alpha = progress.value
        translationX = (1f - progress.value) * 18.dp.toPx()
        // Nasce levemente menor, crescendo da esquerda (de onde
        // o painel desliza) — origem ciente, sem relayout.
        val scale = 0.99f + 0.01f * progress.value
        scaleX = scale
        scaleY = scale
        transformOrigin =
            androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f)
    }
}

/**
 * Prévia de moldura com fontScale = 1: o texto do cartão é
 * dimensionado pela largura do cartão (como na exportação, que
 * desenha em pixels), então o tamanho de fonte do sistema não pode
 * inflar a prévia nem mudar alturas de faixa — prévia = exportação
 * em qualquer ajuste de acessibilidade.
 */
@Composable
fun FixedFontScale(content: @Composable () -> Unit) {
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(density.density, fontScale = 1f),
    ) { content() }
}

/** Sabores do slider espelhados dos `input[type=range]` do app atual. */
enum class LenzSliderFlavor {
    /** Ajustes: bolinha branca de 27, trilho de 6 branco 22% dos dois lados, altura 30. */
    Adjust,

    /** Genérico: bolinha branca de 22, trilho de 4 surface3, altura 36. */
    Generic,

    /** Recorte: cascata final do CSS vence o .pe-slider — bolinha branca 22, trilho 4 surface3, altura 36 (igual ao genérico). */
    Crop,
}

/**
 * Slider espelhado do app atual, nos três sabores de [LenzSliderFlavor]:
 * o trilho é uma barra única arredondada (sem preenchimento ativo, como
 * o range do CSS) e a bolinha é um círculo cheio. A altura do sabor é a
 * área de toque inteira; [modifier] de quem chama (largura, padding,
 * weight) entra antes dela. Desabilitado esmaece bolinha e trilho.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LenzSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    flavor: LenzSliderFlavor = LenzSliderFlavor.Generic,
    enabled: Boolean = true,
    onValueChangeFinished: (() -> Unit)? = null,
    /** Rótulo acessível (nome do controle); null = só o valor. */
    label: String? = null,
    /** Valor falado pelo TalkBack; null = valor arredondado. */
    stateDescription: String? = null,
) {
    val thumbSize: androidx.compose.ui.unit.Dp
    val thumbColor: Color
    val trackHeight: androidx.compose.ui.unit.Dp
    val trackColor: Color
    val height: androidx.compose.ui.unit.Dp
    when (flavor) {
        LenzSliderFlavor.Adjust -> {
            thumbSize = 27.dp
            thumbColor = Color.White
            trackHeight = 6.dp
            trackColor = Color.White.copy(alpha = 0.22f)
            height = 30.dp
        }
        LenzSliderFlavor.Generic -> {
            thumbSize = 22.dp
            thumbColor = Color.White
            trackHeight = 4.dp
            trackColor = LenzSurface3
            height = 36.dp
        }
        LenzSliderFlavor.Crop -> {
            thumbSize = 22.dp
            thumbColor = Color.White
            trackHeight = 4.dp
            trackColor = LenzSurface3
            height = 36.dp
        }
    }
    val shownThumb = if (enabled) thumbColor
        else thumbColor.copy(alpha = thumbColor.alpha * 0.38f)
    val shownTrack = if (enabled) trackColor
        else trackColor.copy(alpha = trackColor.alpha * 0.38f)
    // Tique háptico ao cruzar as marcas (zero = detente firme),
    // respeitando o feedback tátil do sistema.
    val tickHaptics = rememberTickHaptics(valueRange to label)
    Slider(
        value = value,
        onValueChange = { newValue ->
            tickHaptics.onValue(newValue, valueRange)
            onValueChange(newValue)
        },
        modifier = modifier.height(height).semantics {
            if (label != null) contentDescription = label
            this.stateDescription = stateDescription
                ?: kotlin.math.round(value).toInt().toString()
        },
        enabled = enabled,
        onValueChangeFinished = onValueChangeFinished,
        valueRange = valueRange,
        colors = SliderDefaults.colors(
            thumbColor = shownThumb,
            activeTrackColor = shownTrack,
            inactiveTrackColor = shownTrack,
            disabledThumbColor = shownThumb,
            disabledActiveTrackColor = shownTrack,
            disabledInactiveTrackColor = shownTrack,
        ),
        thumb = {
            Box(
                modifier = Modifier
                    .size(thumbSize)
                    .clip(CircleShape)
                    .background(shownThumb),
            )
        },
        track = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(trackHeight)
                    .clip(RoundedCornerShape(50))
                    .background(shownTrack),
            )
        },
    )
}

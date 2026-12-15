package com.flavio.exifframe.nativeapp.ui.theme

import android.provider.Settings
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// Paleta grafite / prata névoa / laranja incandescente (60/30/10,
// aprovada pelo Flavio 2026-12-15 a partir da prévia lado a lado):
// grafite #23272B domina os fundos, prata névoa #D8DEE3 é o respiro
// frio (textos secundários/bordas) e o laranja incandescente
// #FF5E00 (brilho #FF8A1E) fica só na ação/destaque. A área da
// foto e a splash seguem preto profundo pra foto ser a estrela.
// Contrastes conferidos (WCAG): texto #E6EAED/grafite 12,4:1,
// prata/grafite 11,1:1, prata/superfície 9,0:1,
// laranja/grafite 4,9:1, grafite profundo/laranja 5,7:1.
val LenzGrafite = Color(0xFF23272B)
val LenzGrafiteDeep = Color(0xFF171A1D)
val LenzPrataNevoa = Color(0xFFD8DEE3)
val LenzDeepBlack = Color(0xFF050505)
// Nome histórico do fundo do app (243 usos): agora é o grafite.
val LenzBlack = LenzGrafite
val LenzSurface = Color(0xFF30363C)
val LenzSurfaceVariant = Color(0xFF343B42)
val LenzSurface3 = Color(0xFF3E454C)
val LenzOrange = Color(0xFFFF5E00)
val LenzOrangeHi = Color(0xFFFF8A1E)
val LenzGold = Color(0xFFE8B34B)
val LenzLine = LenzPrataNevoa.copy(alpha = 0.12f)
val LenzTextPrimary = Color(0xFFE6EAED)
val LenzTextSecondary = LenzPrataNevoa
// Abaixo da prata na hierarquia, ainda ≥4,5:1 sobre grafite e
// superfície (4,9:1 sobre #30363C) em texto pequeno.
val LenzTextMuted2 = Color(0xFF9AA6AF)

private val LenzColorScheme = darkColorScheme(
    primary = LenzOrange,
    // Grafite profundo sobre o laranja (5,7:1); branco ficava 3,1:1.
    onPrimary = LenzGrafiteDeep,
    background = LenzBlack,
    onBackground = LenzTextPrimary,
    surface = LenzSurface,
    onSurface = LenzTextPrimary,
    surfaceVariant = LenzSurfaceVariant,
    onSurfaceVariant = LenzTextSecondary,
)

// Manrope na interface inteira, como no app atual.
private val LenzTypography = Typography().let { base ->
    Typography(
        displayLarge = base.displayLarge.copy(fontFamily = ManropeFamily),
        displayMedium = base.displayMedium.copy(fontFamily = ManropeFamily),
        displaySmall = base.displaySmall.copy(fontFamily = ManropeFamily),
        headlineLarge = base.headlineLarge.copy(fontFamily = ManropeFamily),
        headlineMedium = base.headlineMedium.copy(fontFamily = ManropeFamily),
        headlineSmall = base.headlineSmall.copy(fontFamily = ManropeFamily),
        titleLarge = base.titleLarge.copy(fontFamily = ManropeFamily),
        titleMedium = base.titleMedium.copy(fontFamily = ManropeFamily),
        titleSmall = base.titleSmall.copy(fontFamily = ManropeFamily),
        bodyLarge = base.bodyLarge.copy(fontFamily = ManropeFamily),
        bodyMedium = base.bodyMedium.copy(fontFamily = ManropeFamily),
        bodySmall = base.bodySmall.copy(fontFamily = ManropeFamily),
        labelLarge = base.labelLarge.copy(fontFamily = ManropeFamily),
        labelMedium = base.labelMedium.copy(fontFamily = ManropeFamily),
        labelSmall = base.labelSmall.copy(fontFamily = ManropeFamily),
    )
}

/** Movimento reduzido do sistema ("Remover animações" do Android),
 * equivalente ao `@media (prefers-reduced-motion: reduce)` do web,
 * que zera animações/transições. Lido uma vez por composição do
 * tema; quem anima consulta [LocalReducedMotion] e troca a
 * animação por salto direto (snap / sem transição). */
val LocalReducedMotion = staticCompositionLocalOf { false }

@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        val resolver = context.contentResolver
        val animator = Settings.Global.getFloat(
            resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f,
        )
        val transition = Settings.Global.getFloat(
            resolver, Settings.Global.TRANSITION_ANIMATION_SCALE, 1f,
        )
        animator == 0f || transition == 0f
    }
}

/** Spec de animação respeitando movimento reduzido: salto direto. */
@Composable
fun <T> motionSpec(spec: AnimationSpec<T>): AnimationSpec<T> =
    if (LocalReducedMotion.current) snap() else spec

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LenzFrameTheme(content: @Composable () -> Unit) {
    // Sem ripple em lugar nenhum: o web não tem ripple — o feedback
    // de toque é a mola de escala (:active) + pressSpring. O
    // LocalRippleConfiguration nulo desliga a indicação padrão de
    // todos os clickable/botões Material de uma vez.
    CompositionLocalProvider(
        LocalRippleConfiguration provides null,
        LocalReducedMotion provides rememberReducedMotion(),
    ) {
        MaterialTheme(
            colorScheme = LenzColorScheme,
            typography = LenzTypography,
            content = content,
        )
    }
}

/**
 * Largura máxima do layout web traduzida (www/index.html):
 * `.layout` e `#view-editor.active` têm max-width 600px e, em
 * telas ≥700px, 640px — conteúdo centrado, fundo de ponta a
 * ponta. Em celular (<600dp) não muda nada.
 */
@Composable
fun Modifier.webLayoutWidth(): Modifier {
    // Janela, não tela: @media(min-width:700px) mede o viewport
    // (split-screen/foldable semiaberto divergiam).
    val density = androidx.compose.ui.platform.LocalDensity.current
    val windowWidthDp = with(density) {
        androidx.compose.ui.platform.LocalWindowInfo.current
            .containerSize.width.toDp()
    }
    val max = if (windowWidthDp >= 700.dp) 640.dp else 600.dp
    return this.widthIn(max = max)
}

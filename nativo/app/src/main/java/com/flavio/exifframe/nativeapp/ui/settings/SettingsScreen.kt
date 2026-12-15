package com.flavio.exifframe.nativeapp.ui.settings

import android.graphics.Bitmap
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.exifinterface.media.ExifInterface
import com.flavio.exifframe.nativeapp.data.billing.ProActionResult
import com.flavio.exifframe.nativeapp.data.billing.ProBilling
import com.flavio.exifframe.nativeapp.data.billing.ProState
import com.flavio.exifframe.nativeapp.data.export.ExportFormat
import com.flavio.exifframe.nativeapp.data.logo.BrandLogo
import com.flavio.exifframe.nativeapp.data.logo.LogoCatalog
import com.flavio.exifframe.nativeapp.data.logo.LogoPreferences
import com.flavio.exifframe.nativeapp.data.logo.SvgLogoRenderer
import com.flavio.exifframe.nativeapp.data.migration.DataImporter
import com.flavio.exifframe.nativeapp.data.migration.ImportRevision
import com.flavio.exifframe.nativeapp.ui.theme.navigationBarBottomPadding
import com.flavio.exifframe.nativeapp.data.migration.ImportException
import com.flavio.exifframe.nativeapp.data.params.ParamsPreferences
import com.flavio.exifframe.nativeapp.data.settings.AppLanguage
import com.flavio.exifframe.nativeapp.data.settings.AppSettings
import com.flavio.exifframe.nativeapp.data.settings.DiagnosticsLog
import com.flavio.exifframe.nativeapp.data.settings.SettingsPreferences
import com.flavio.exifframe.nativeapp.data.settings.UiStrings
import com.flavio.exifframe.nativeapp.data.settings.auditStrings
import com.flavio.exifframe.nativeapp.data.settings.pickerCropStrings
import com.flavio.exifframe.nativeapp.data.settings.roundCStrings
import com.flavio.exifframe.nativeapp.data.settings.roundDStrings
import com.flavio.exifframe.nativeapp.data.settings.uiStrings
import com.flavio.exifframe.nativeapp.data.watermark.WatermarkPreferences
import com.flavio.exifframe.nativeapp.ui.theme.LenzBlack
import com.flavio.exifframe.nativeapp.ui.theme.LenzGold
import com.flavio.exifframe.nativeapp.ui.theme.LenzLine
import com.flavio.exifframe.nativeapp.ui.theme.LenzOrange
import com.flavio.exifframe.nativeapp.ui.theme.LenzSlider
import com.flavio.exifframe.nativeapp.ui.theme.LenzSliderFlavor
import com.flavio.exifframe.nativeapp.ui.theme.LenzSurface
import com.flavio.exifframe.nativeapp.ui.theme.LenzSurfaceVariant
import com.flavio.exifframe.nativeapp.ui.theme.LenzTextSecondary
import com.flavio.exifframe.nativeapp.ui.theme.LenzTextMuted2
import com.flavio.exifframe.nativeapp.ui.theme.LenzToggle
import com.flavio.exifframe.nativeapp.ui.theme.LenzTextField
import com.flavio.exifframe.nativeapp.ui.theme.VipBadge
import com.flavio.exifframe.nativeapp.ui.theme.PlexMonoFamily
import com.flavio.exifframe.nativeapp.ui.theme.pressSpring
import com.flavio.exifframe.nativeapp.ui.theme.LenzEaseInOut
import com.flavio.exifframe.nativeapp.ui.theme.rubberBand
import com.flavio.exifframe.nativeapp.ui.theme.staggerIn
import com.flavio.exifframe.nativeapp.ui.theme.LocalReducedMotion
import com.flavio.exifframe.nativeapp.ui.theme.webLayoutWidth
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.ui.graphics.Brush
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Configurações: título 30/800, estatísticas + card Pro no topo
 * (card de perfil removido 2026-12-15; assinatura dentro de Moldura),
 * (.pro-card) e grupo acordeão (.pf-group) na ordem de lá — EXIF fixo
 * padrão, Idioma, Dicas de uso, Privacidade, Créditos, Diagnóstico —
 * com as seções só-do-nativo depois (Exportação, Logo padrão, Importar
 * dados) pra não perder função.
 */
@Composable
fun SettingsScreen(
    settings: AppSettings,
    proState: ProState,
    billing: ProBilling,
    onSettingsChange: (AppSettings) -> Unit,
    onRequestPro: (String?) -> Unit,
) {
    val context = LocalContext.current
    val strings = uiStrings(settings.language)
    var expanded by remember { mutableIntStateOf(-1) }

    fun update(newSettings: AppSettings) {
        // O Billing grava proActive direto nas prefs (compra) sem
        // passar por este estado — salvar o objeto daqui, possivelmente
        // velho nesse campo, apagava o cache da compra. Ele sempre vem
        // da leitura fresca; o resto vem da tela.
        val fresh = SettingsPreferences.load(context)
        val merged = newSettings.copy(
            proActive = fresh.proActive,
        )
        onSettingsChange(merged)
        SettingsPreferences.save(context, merged)
    }

    // Configurações unificadas (pedido do Flavio 2026-12-14: o
    // nativo tem funções que o HTML não tem — bom — mas sem
    // poluir): 11 seções viram 5 grupos, mesma funcionalidade,
    // subtítulo interno em cada bloco juntado.
    //  - Moldura: marca d'água + logo padrão + EXIF fixo (VIP)
    //  - Idioma
    //  - Exportação e dados: exportação + importar dados
    //  - Sobre: dicas + privacidade + créditos + sobre mim
    //  - Diagnóstico
    // remember: a lista (e as lambdas de conteúdo) só recria quando
    // settings/pro mudam — expandir/recolher não recompõe o resto.
    val sections: List<Triple<String, Boolean, @Composable () -> Unit>> =
        remember(settings, proState.proActive) {
            listOf(
                Triple(strings.frameSection, false) {
                    // Assinatura migrou do card de perfil do topo
                    // pra cá (pedido do Flavio 2026-12-15): mesmos
                    // dados/controles (ParamsPreferences + avatar),
                    // sem perder nada.
                    SettingsSubhead(strings.signature)
                    SignatureSection(strings)
                    SettingsSubhead(
                        roundCStrings(settings.language).watermarkTitle,
                    )
                    WatermarkSection(settings.language)
                    SettingsSubhead(strings.defaultLogo)
                    DefaultLogoSection(strings)
                    SettingsSubhead(strings.fixedExif, vip = true)
                    FixedExifSection(
                        settings, strings, settings.language,
                        proState.proActive, onRequestPro,
                    ) { update(it) }
                },
                Triple(strings.language, false) {
                    LanguageSection(settings) { update(it) }
                },
                Triple(strings.exportSection, false) {
                    ExportSection(settings, strings) { update(it) }
                },
                Triple(aboutTitle(settings.language), false) {
                    SettingsSubhead(strings.tips)
                    TipsSection(settings.language)
                    SettingsSubhead(strings.privacy)
                    PrivacySection(settings.language, strings)
                    SettingsSubhead(strings.credits)
                    CreditsSection(settings.language, strings)
                    SettingsSubhead(roundDStrings(settings.language).aboutMe)
                    AboutMeSection(settings.language)
                },
                Triple(strings.diagnostics, false) {
                    DiagnosticsSection(strings, proState)
                },
            )
        }

    // .layout do atual: máx. 600 (640 em tela ≥700), centrado.
    Box(modifier = Modifier.fillMaxSize().background(LenzBlack), contentAlignment = Alignment.TopCenter) { // fundo grafite da paleta
    Column(
        modifier = Modifier
            .webLayoutWidth()
            .fillMaxSize()
            // Teclado aberto encolhe a área rolável (campo focado
            // sobe pra vista) em vez de cobrir os campos de baixo.
            .imePadding()
            .rubberBand()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 10.dp),
    ) {
        // .pf-top: padding calc(10px + safe-area-inset-top) 0 4px —
        // o título rola por baixo do véu da barra de status.
        Spacer(
            Modifier.height(
                com.flavio.exifframe.nativeapp.ui.theme.statusBarTopPadding() + 10.dp,
            ),
        )
        Text(
            strings.settings,
            modifier = Modifier.staggerIn(0),
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.9).sp,
            color = Color.White,
        )
        Spacer(Modifier.height(18.dp))
        // Sem card de perfil no topo (2026-12-15): estatísticas e
        // Benefícios Pro sobem; assinatura vive em Moldura.
        Box(Modifier.staggerIn(1)) { StatsCard(settings.language) }
        Spacer(Modifier.height(12.dp))
        Box(Modifier.staggerIn(2)) {
            ProCard(strings, proState, onRequestPro)
        }
        Spacer(Modifier.height(12.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .staggerIn(3)
                .clip(RoundedCornerShape(20.dp))
                .background(LenzSurface)
                .border(1.dp, LenzLine, RoundedCornerShape(20.dp)),
        ) {
            sections.forEachIndexed { index, (title, vip, content) ->
                if (index > 0) {
                    HorizontalDivider(color = LenzLine)
                }
                Row(
                    modifier = Modifier
                        .pressSpring(0.92f)
                        .fillMaxWidth()
                        .clickable {
                            expanded = if (expanded == index) -1 else index
                        }
                        .padding(horizontal = 16.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                    if (vip) {
                        Spacer(Modifier.width(10.dp))
                        VipBadge()
                    }
                    Spacer(Modifier.weight(1f))
                    // .pf-arrow: rotate 90, .42s abrindo / .3s
                    // fechando, cubic-bezier(.32,.72,.24,1).
                    val arrowRotation by animateFloatAsState(
                        targetValue = if (expanded == index) 90f else 0f,
                        animationSpec = com.flavio.exifframe.nativeapp.ui.theme.motionSpec(tween(
                            durationMillis = if (expanded == index) 260 else 220,
                            easing = LenzEaseInOut,
                        )),
                        label = "pfArrow",
                    )
                    Text(
                        text = "›",
                        color = Color(0xFF9AA6AF),
                        fontSize = 22.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.Normal,
                        modifier = Modifier.rotate(arrowRotation),
                    )
                }
                // .pf-body: grid 0fr->1fr .42s abrindo / .3s
                // fechando cubic-bezier(.32,.72,.24,1); .pf-body-in
                // opacity/translateY(-6px) .34s com delay .06s
                // (saída .18s). Fio #1e1e1e + padding 2/16/16.
                val pfSlidePx = with(androidx.compose.ui.platform.LocalDensity.current) {
                    (-6).dp.roundToPx()
                }
                val reducedMotion = LocalReducedMotion.current
                AnimatedVisibility(
                    visible = expanded == index,
                    enter = if (reducedMotion) {
                        androidx.compose.animation.EnterTransition.None
                    } else expandVertically(
                        tween(280, easing = LenzEaseInOut),
                    ) + fadeIn(tween(220, delayMillis = 40, easing = LenzEaseInOut)) +
                        slideInVertically(
                            tween(220, delayMillis = 40, easing = LenzEaseInOut),
                        ) { pfSlidePx },
                    exit = if (reducedMotion) {
                        androidx.compose.animation.ExitTransition.None
                    } else shrinkVertically(
                        tween(240, easing = LenzEaseInOut),
                    ) + fadeOut(
                        tween(180, easing = LenzEaseInOut),
                    ) + slideOutVertically(
                        tween(180, easing = LenzEaseInOut),
                    ) { pfSlidePx },
                ) {
                    Column {
                        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF30363C)))
                        Column(
                            modifier = Modifier.padding(
                                start = 16.dp, end = 16.dp, top = 2.dp, bottom = 16.dp,
                            ),
                        ) {
                            content()
                        }
                    }
                }
            }
        }
        // .pf-version: mono 12.5 muted2 centrado.
        val versionName = remember {
            runCatching {
                context.packageManager
                    .getPackageInfo(context.packageName, 0).versionName
            }.getOrNull() ?: "—"
        }
        Text(
            "${strings.version} $versionName",
            fontSize = 12.5.sp,
            fontFamily = PlexMonoFamily,
            color = LenzTextMuted2,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 26.dp, bottom = 10.dp),
        )
        // Respiro final: pílula + barra de navegação (com 3
        // botões, 72dp fixos prendiam o fim atrás dela).
        Spacer(Modifier.height(72.dp + navigationBarBottomPadding()))
    }
    }
}


/** Subtítulo de bloco dentro de seção unificada das Configurações. */
@Composable
private fun SettingsSubhead(title: String, vip: Boolean = false) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(top = 18.dp, bottom = 10.dp),
    ) {
        Text(
            // .section-title final: 13/600 ls .08em muted.
            title.uppercase(),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.04.sp,
            color = LenzTextSecondary,
        )
        if (vip) {
            Spacer(Modifier.width(8.dp))
            VipBadge()
        }
    }
}


private fun aboutTitle(language: AppLanguage): String =
    when (language) {
        AppLanguage.PT -> "Sobre"
        AppLanguage.EN -> "About"
        AppLanguage.ES -> "Acerca de"
        AppLanguage.FR -> "À propos"
    }

/**
 * Assinatura em Moldura, simples como a marca d'água (pedido do
 * Flavio 2026-12-15): só a linha com toggle + campo do texto.
 * Sem layout de perfil/avatar aqui; dados preservados
 * (ParamsPreferences, avatar.jpg intacto).
 */
@Composable
private fun SignatureSection(strings: UiStrings) {
    val context = LocalContext.current
    val importRevision = ImportRevision.value
    var profile by remember(importRevision) {
        mutableStateOf(ParamsPreferences.load(context))
    }
    fun save(newProfile: com.flavio.exifframe.nativeapp.data.params.ManualParams) {
        profile = newProfile
        ParamsPreferences.save(context, newProfile)
    }
    Spacer(Modifier.height(4.dp))
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            strings.signature,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.weight(1f),
        )
        LenzToggle(
            profile.showAuthor,
            contentDescription = strings.showSignature,
        ) { save(profile.copy(showAuthor = it)) }
    }
    Spacer(Modifier.height(8.dp))
    SettingsTextField(
        label = strings.yourSignature,
        value = profile.signature,
        onValueChange = { save(profile.copy(signature = it)) },
    )
}

// ---------------------------------------------------------- Benefícios Pro

/**
 * Card Pro (.pro-card): gradiente quente, borda #3A2A17, raio 20,
 * preço 27/800 + "pagamento único", botão laranja com texto #111.
 * Com o Pro ativo mostra o selo "Pro ativo" (nasceu corrigido).
 */
@Composable
private fun ProCard(
    strings: UiStrings,
    proState: ProState,
    onRequestPro: (String?) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF1B140D), LenzSurface),
                ),
            )
            .border(1.dp, Color(0xFFFF5E00).copy(alpha = 0.14f), RoundedCornerShape(20.dp)),
    ) {
        // .pro-card::before: brilho radial laranja no canto
        // superior direito (130px, rgba(255,122,0,.28)).
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 46.dp, y = (-46).dp)
                .size(130.dp)
                .background(
                    Brush.radialGradient(
                        listOf(
                            Color(0x47FF5E00),
                            Color.Transparent,
                        ),
                    ),
                    CircleShape,
                ),
        )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // .pro-lock: cadeado em quadrado arredondado 34,
            // fundo accent-soft, borda laranja 40%.
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0x24FF5E00))
                    .border(
                        1.dp, Color(0x66FF5E00),
                        RoundedCornerShape(10.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                LockIcon()
            }
            Spacer(Modifier.width(10.dp))
            Text(
                strings.proBenefits,
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.2).sp,
                color = Color.White,
            )
            Spacer(Modifier.weight(1f))
            VipBadge()
            if (proState.proActive) {
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .border(
                            1.dp, LenzGold.copy(alpha = 0.65f),
                            RoundedCornerShape(50),
                        )
                        .padding(horizontal = 9.dp, vertical = 3.dp),
                ) {
                    Text(
                        strings.proActive,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = LenzGold,
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            if (proState.proActive) strings.proActiveNote else strings.proCardDesc,
            fontSize = 13.5.sp,
            color = Color(0xFFC9C9C9),
            lineHeight = 20.sp,
        )
        if (!proState.proActive) {
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    proState.priceFormatted ?: strings.proPrice,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.5).sp,
                    color = Color.White,
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    strings.proOnce.substringBefore(","),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = LenzTextSecondary,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
            }
            if (proState.pendingPurchase) {
                Spacer(Modifier.height(10.dp))
                Text(
                    strings.pendingNote,
                    fontSize = 13.sp,
                    color = LenzOrange,
                )
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = { onRequestPro(null) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = LenzOrange,
                    contentColor = Color(0xFF171A1D),
                ),
                shape = RoundedCornerShape(50),
                modifier = Modifier.pressSpring(0.92f).fillMaxWidth().height(50.dp),
            ) {
                Text(
                    strings.unlockBenefits,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.5.sp,
                )
            }
        }
    }
    }
}

/** Cadeado do .pro-lock, desenhado como o SVG do app atual. */
@Composable
private fun LockIcon() {
    androidx.compose.foundation.Canvas(Modifier.size(17.dp)) {
        val w = size.width
        val h = size.height
        val color = Color(0xFFFF8A1E)
        val stroke = androidx.compose.ui.graphics.drawscope.Stroke(
            width = w * 0.09f,
            cap = androidx.compose.ui.graphics.StrokeCap.Round,
        )
        drawRoundRect(
            color,
            topLeft = androidx.compose.ui.geometry.Offset(w * 0.125f, h * 0.46f),
            size = androidx.compose.ui.geometry.Size(w * 0.75f, h * 0.46f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.08f),
            style = stroke,
        )
        drawArc(
            color,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = androidx.compose.ui.geometry.Offset(w * 0.29f, h * 0.08f),
            size = androidx.compose.ui.geometry.Size(w * 0.42f, h * 0.62f),
            style = stroke,
        )
    }
}

// -------------------------------------------------------------- Exportação

@Composable
private fun ExportSection(
    settings: AppSettings,
    strings: UiStrings,
    onChange: (AppSettings) -> Unit,
) {
    Text(strings.defaultFormat, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(10.dp))
    Row {
        FormatChip("JPG", settings.defaultFormat == ExportFormat.JPG) {
            onChange(settings.copy(defaultFormat = ExportFormat.JPG))
        }
        Spacer(Modifier.width(10.dp))
        FormatChip("PNG", settings.defaultFormat == ExportFormat.PNG) {
            onChange(settings.copy(defaultFormat = ExportFormat.PNG))
        }
    }
    Spacer(Modifier.height(16.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            strings.jpgQuality,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f),
        )
        Text(
            "${settings.jpgQuality}",
            fontFamily = PlexMonoFamily,
            fontSize = 12.sp,
            color = LenzTextSecondary,
        )
    }
    LenzSlider(
        value = settings.jpgQuality.toFloat(),
        onValueChange = { onChange(settings.copy(jpgQuality = it.roundToInt())) },
        valueRange = 80f..100f,
        flavor = LenzSliderFlavor.Generic,
        label = strings.jpgQuality,
        stateDescription = "${settings.jpgQuality}",
    )
}

@Composable
private fun FormatChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .pressSpring(0.88f)
            .clip(RoundedCornerShape(50))
            .background(if (selected) LenzOrange else LenzSurfaceVariant)
            .selectable(selected = selected, role = Role.RadioButton) {
                onClick()
            }
            .padding(horizontal = 22.dp, vertical = 10.dp),
    ) {
        Text(
            label,
            // Texto escuro sobre o laranja (contraste), como nos
            // demais botões laranja do app.
            color = if (selected) Color(0xFF171A1D) else LenzTextSecondary,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
        )
    }
}

// ---------------------------------------------------------------- Moldura

/**
 * Marca d'água nas Configurações: texto padrão (espelha o editor, como
 * o setWmText do atual) + ativar. Posição/opacidade/tamanho ficam na
 * aba Assinatura do editor.
 */
@Composable
private fun WatermarkSection(language: AppLanguage) {
    val context = LocalContext.current
    val rc = roundCStrings(language)
    var watermark by remember { mutableStateOf(WatermarkPreferences.load(context)) }
    fun update(newWatermark: com.flavio.exifframe.nativeapp.data.watermark.Watermark) {
        watermark = newWatermark
        WatermarkPreferences.save(context, newWatermark)
    }
    Spacer(Modifier.height(4.dp))
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            rc.watermarkEnable,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.weight(1f),
        )
        LenzToggle(
            watermark.enabled,
            contentDescription = rc.watermarkEnable,
        ) { update(watermark.copy(enabled = it)) }
    }
    Spacer(Modifier.height(8.dp))
    LenzTextField(
        label = rc.watermarkText,
        value = watermark.text,
        placeholder = rc.watermarkPlaceholder,
        onValueChange = { update(watermark.copy(text = it)) },
    )
}

@Composable
private fun DefaultLogoSection(strings: UiStrings) {
    val context = LocalContext.current
    var logoChoice by remember(ImportRevision.value) {
        mutableStateOf(LogoPreferences.load(context))
    }

    Spacer(Modifier.height(4.dp))
    Text(
        logoChoice.logo.name,
        fontSize = 13.sp,
        color = LenzTextSecondary,
    )
    Spacer(Modifier.height(10.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
    ) {
        LogoCatalog.logos.forEach { logo ->
            val selected = logo.id == logoChoice.logo.id && !logoChoice.noneSelected
            Box(
                modifier = Modifier
                    .padding(end = 8.dp)
                    .pressSpring(0.88f)
                    .size(width = 56.dp, height = 55.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
                    .border(
                        width = if (selected) 3.dp else 0.dp,
                        color = if (selected) LenzOrange else Color.Transparent,
                        shape = RoundedCornerShape(14.dp),
                    )
                    .semantics { contentDescription = logo.name }
                    .selectable(selected = selected, role = Role.RadioButton) {
                        logoChoice = logoChoice.copy(
                            logo = logo, noneSelected = false, showLogo = true,
                        )
                        LogoPreferences.save(context, logoChoice)
                    }
                    .padding(7.dp),
            ) {
                SettingsLogoImage(logo)
            }
        }
    }
}

@Composable
private fun FixedExifSection(
    settings: AppSettings,
    strings: UiStrings,
    language: AppLanguage,
    proActive: Boolean,
    onRequestPro: (String?) -> Unit,
    onChange: (AppSettings) -> Unit,
) {
    val audit = auditStrings(language)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            strings.fixedExif,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.weight(1f),
        )
        LenzToggle(
            checked = settings.fixedExifEnabled && proActive,
            contentDescription = strings.fixedExif,
            onCheckedChange = { enabled ->
                if (proActive) {
                    onChange(settings.copy(fixedExifEnabled = enabled))
                } else {
                    onRequestPro(strings.fixedExif)
                }
            },
        )
    }
    Text(
        strings.fixedExifNote,
        fontSize = 13.sp,
        color = LenzTextSecondary,
    )
    if (settings.fixedExifEnabled && proActive) {
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    audit.fixedPriority,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Text(
                    audit.fixedPriorityNote,
                    fontSize = 12.sp,
                    color = LenzTextSecondary,
                    lineHeight = 17.sp,
                    modifier = Modifier.padding(top = 2.dp, end = 8.dp),
                )
            }
            LenzToggle(
                checked = settings.fixedExifPriority,
                contentDescription = audit.fixedPriority,
                onCheckedChange = { priority ->
                    onChange(settings.copy(fixedExifPriority = priority))
                },
            )
        }
        Spacer(Modifier.height(14.dp))
        SettingsTextField(
            label = strings.device,
            value = settings.fixedDevice,
            onValueChange = { onChange(settings.copy(fixedDevice = it)) },
        )
        Spacer(Modifier.height(10.dp))
        Row {
            Box(Modifier.weight(1f)) {
                SettingsTextField(
                    label = strings.focalLength,
                    value = settings.fixedFocal,
                    onValueChange = { onChange(settings.copy(fixedFocal = it)) },
                )
            }
            Spacer(Modifier.width(10.dp))
            Box(Modifier.weight(1f)) {
                SettingsTextField(
                    label = strings.aperture,
                    value = settings.fixedAperture,
                    onValueChange = { onChange(settings.copy(fixedAperture = it)) },
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Row {
            Box(Modifier.weight(1f)) {
                SettingsTextField(
                    label = strings.shutterSpeed,
                    value = settings.fixedShutter,
                    onValueChange = { onChange(settings.copy(fixedShutter = it)) },
                )
            }
            Spacer(Modifier.width(10.dp))
            Box(Modifier.weight(1f)) {
                SettingsTextField(
                    label = "ISO",
                    value = settings.fixedIso,
                    onValueChange = { onChange(settings.copy(fixedIso = it)) },
                )
            }
        }
    }
}

@Composable
private fun SettingsLogoImage(logo: BrandLogo) {
    val context = LocalContext.current
    ComposeCanvas(modifier = Modifier.fillMaxSize()) {
        SvgLogoRenderer.draw(
            context,
            drawContext.canvas.nativeCanvas,
            logo,
            android.graphics.RectF(0f, 0f, size.width, size.height),
        )
    }
}

// ----------------------------------------------------------------- Idioma

@Composable
private fun LanguageSection(
    settings: AppSettings,
    onChange: (AppSettings) -> Unit,
) {
    AppLanguage.entries.forEach { language ->
        val selected = language == settings.language
        Row(
            modifier = Modifier
                .pressSpring(0.92f)
                .fillMaxWidth()
                .selectable(selected = selected, role = Role.RadioButton) {
                    onChange(settings.copy(language = language))
                }
                .padding(vertical = 13.dp, horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                language.label,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) Color.White else Color(0xFFE6EAED),
                modifier = Modifier.weight(1f),
            )
            if (selected) {
                Text("✓", color = LenzOrange, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ------------------------------------------------------------------ Dicas

@Composable
private fun TipsSection(language: AppLanguage) {
    val tips = when (language) {
        AppLanguage.PT -> listOf(
            "Toque numa moldura na Home pra abrir a foto já com ela.",
            "Na estrela dos cards você monta sua aba Favoritos.",
            "Recortar: pinça aproxima até 4× e os cantos mudam a forma no modo Livre.",
            "Parâmetros: edite qualquer dado da foto; o ↺ volta ao EXIF lido.",
            "Exporte em JPG pra manter o EXIF da foto no arquivo.",
        )
        AppLanguage.ES -> listOf(
            "Toca un marco en el inicio para abrir la foto ya con él.",
            "Con la estrella de las tarjetas armas tu pestaña Favoritos.",
            "Recortar: pellizca hasta 4× y las esquinas cambian la forma en modo Libre.",
            "Parámetros: edita cualquier dato; el ↺ vuelve al EXIF leído.",
            "Exporta en JPG para mantener el EXIF en el archivo.",
        )
        AppLanguage.FR -> listOf(
            "Touchez un cadre à l'accueil pour ouvrir la photo directement avec.",
            "L'étoile des cartes compose votre onglet Favoris.",
            "Recadrer : pincez jusqu'à 4×, les coins changent la forme en mode Libre.",
            "Paramètres : modifiez chaque donnée ; ↺ revient à l'EXIF lu.",
            "Exportez en JPG pour garder l'EXIF dans le fichier.",
        )
        AppLanguage.EN -> listOf(
            "Tap a frame on Home to open your photo with it right away.",
            "Star the cards to build your Favorites tab.",
            "Crop: pinch zooms up to 4× and corners reshape in Free mode.",
            "Parameters: edit any photo data; ↺ returns to the read EXIF.",
            "Export as JPG to keep the photo EXIF in the file.",
        )
    }
    tips.forEach { tip ->
        Text("•  $tip", fontSize = 14.sp, modifier = Modifier.padding(vertical = 3.dp))
    }
}

// ------------------------------------------------------------------ Sobre

@Composable
private fun PrivacySection(language: AppLanguage, strings: UiStrings) {
    val lines = when (language) {
        AppLanguage.PT -> listOf(
            "Tudo é processado no seu aparelho: suas fotos não saem do celular e não são enviadas para nenhum servidor. Sem conta, sem coleta de dados pessoais e sem rastreamento. Suas preferências ficam salvas só neste aparelho.",
            "Pagamentos do LenzFrame Pro são processados pela Google Play.",
        )
        AppLanguage.ES -> listOf(
            "Todo se procesa en tu dispositivo: tus fotos no salen del celular ni se envían a ningún servidor. Sin cuenta, sin recolección de datos personales y sin rastreo. Tus preferencias quedan guardadas solo en este dispositivo.",
            "Los pagos de LenzFrame Pro los procesa Google Play.",
        )
        AppLanguage.FR -> listOf(
            "Tout est traité sur votre appareil : vos photos ne quittent pas le téléphone et ne sont envoyées à aucun serveur. Sans compte, sans collecte de données personnelles et sans suivi. Vos préférences restent sur cet appareil.",
            "Les paiements LenzFrame Pro sont traités par Google Play.",
        )
        AppLanguage.EN -> listOf(
            "Everything is processed on your device: your photos never leave the phone and are not sent to any server. No account, no personal data collection, no tracking. Your preferences stay on this device only.",
            "LenzFrame Pro payments are processed by Google Play.",
        )
    }
    lines.forEach { line ->
        Text(
            line,
            fontSize = 13.5.sp,
            color = LenzTextSecondary,
            lineHeight = 22.sp,
            modifier = Modifier.padding(vertical = 3.dp),
        )
    }
}


@Composable
private fun CreditsSection(language: AppLanguage, strings: UiStrings) {
    val context = LocalContext.current
    val versionName = remember {
        runCatching {
            context.packageManager
                .getPackageInfo(context.packageName, 0).versionName
        }.getOrNull() ?: "—"
    }
    val lines = when (language) {
        AppLanguage.PT -> listOf(
            "Suas fotos nunca saem do aparelho: sem conta, sem nuvem, sem anúncios.",
            "Looks de filme: Pat David e Juan Melara (CC BY-SA 4.0, via NatronGitHub/clut).",
            "Fontes: Manrope, IBM Plex Mono e Oxanium (SIL OFL 1.1) e Permanent Marker (Apache 2.0).",
            "Bibliotecas de código aberto: AndroidX/Jetpack Compose e Google Play Billing (Apache 2.0).",
            "As marcas e logos exibidos pertencem aos seus donos. O LenzFrame não é afiliado nem endossado por nenhuma delas; a logo aparece só quando você escolhe.",
        )
        AppLanguage.ES -> listOf(
            "Tus fotos nunca salen del dispositivo: sin cuenta, sin nube, sin anuncios.",
            "Looks de película: Pat David y Juan Melara (CC BY-SA 4.0, vía NatronGitHub/clut).",
            "Fuentes: Manrope, IBM Plex Mono y Oxanium (SIL OFL 1.1) y Permanent Marker (Apache 2.0).",
            "Bibliotecas de código abierto: AndroidX/Jetpack Compose y Google Play Billing (Apache 2.0).",
            "Las marcas y logos mostrados pertenecen a sus dueños. LenzFrame no está afiliado ni respaldado por ninguna; el logo aparece solo cuando tú lo eliges.",
        )
        AppLanguage.FR -> listOf(
            "Vos photos ne quittent jamais l'appareil : sans compte, sans cloud, sans publicité.",
            "Looks film : Pat David et Juan Melara (CC BY-SA 4.0, via NatronGitHub/clut).",
            "Polices : Manrope, IBM Plex Mono et Oxanium (SIL OFL 1.1) et Permanent Marker (Apache 2.0).",
            "Bibliothèques open source : AndroidX/Jetpack Compose et Google Play Billing (Apache 2.0).",
            "Les marques et logos affichés appartiennent à leurs propriétaires. LenzFrame n'est affilié ni approuvé par aucune d'elles ; le logo n'apparaît que si vous le choisissez.",
        )
        AppLanguage.EN -> listOf(
            "Your photos never leave the device: no account, no cloud, no ads.",
            "Film looks: Pat David and Juan Melara (CC BY-SA 4.0, via NatronGitHub/clut).",
            "Fonts: Manrope, IBM Plex Mono and Oxanium (SIL OFL 1.1) and Permanent Marker (Apache 2.0).",
            "Open-source libraries: AndroidX/Jetpack Compose and Google Play Billing (Apache 2.0).",
            "Brand names and logos shown belong to their owners. LenzFrame is not affiliated with or endorsed by any of them; a logo appears only when you choose it.",
        )
    }
    lines.forEach { line ->
        Text(
            line,
            fontSize = 14.sp,
            color = LenzTextSecondary,
            modifier = Modifier.padding(vertical = 3.dp),
        )
    }
}

// -------------------------------------------------------------- Sobre mim

/**
 * Sobre mim (pfMe do atual, entre Créditos e Diagnóstico): o texto do
 * Flavio e o botão pro Instagram dele.
 */
@Composable
private fun AboutMeSection(language: AppLanguage) {
    val rd = roundDStrings(language)
    val context = LocalContext.current
    rd.aboutMeBody.forEach { line ->
        Text(
            line,
            fontSize = 13.5.sp,
            color = Color(0xFFC3CCD3),
            lineHeight = 22.sp,
            modifier = Modifier.padding(top = 10.dp),
        )
    }
    Box(
        modifier = Modifier
            .padding(top = 12.dp)
            .pressSpring(0.92f)
            .clip(RoundedCornerShape(50))
            .background(Color(0xFF30363C))
            .border(1.dp, Color(0xFF3E454C), RoundedCornerShape(50))
            .clickable {
                runCatching {
                    context.startActivity(
                        Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("https://www.instagram.com/flavio_photosx"),
                        ),
                    )
                }
            }
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Text(
            rd.aboutMeInstagram,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        )
    }
}

// ------------------------------------------------- Estatísticas de edição

/**
 * Card de estatísticas (decisão do Flavio 2026-12-14): total
 * exportado + atividade das últimas 8 semanas, contador só local.
 * Design da casa: card surface raio 20, número grande branco,
 * barras laranja (semana atual cheia, anteriores esmaecidas).
 */
@Composable
private fun StatsCard(language: AppLanguage) {
    val context = LocalContext.current
    val stats = remember {
        com.flavio.exifframe.nativeapp.data.stats.EditingStats
            .snapshot(context)
    }
    val (title, totalLabel, weekLabel, emptyLabel) = when (language) {
        AppLanguage.PT -> listOf(
            "Sua edição", "fotos exportadas", "esta semana",
            "Exporte sua primeira foto pra começar a contar.",
        )
        AppLanguage.EN -> listOf(
            "Your editing", "photos exported", "this week",
            "Export your first photo to start counting.",
        )
        AppLanguage.ES -> listOf(
            "Tu edición", "fotos exportadas", "esta semana",
            "Exporta tu primera foto para empezar a contar.",
        )
        AppLanguage.FR -> listOf(
            "Votre édition", "photos exportées", "cette semaine",
            "Exportez votre première photo pour commencer.",
        )
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(LenzSurface)
            .border(1.dp, LenzLine, RoundedCornerShape(20.dp))
            .padding(16.dp),
    ) {
        Text(
            title,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            color = LenzTextSecondary,
        )
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                "${stats.total}",
                fontSize = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
            )
            Spacer(Modifier.width(8.dp))
            Text(
                totalLabel,
                fontSize = 13.5.sp,
                color = LenzTextSecondary,
                modifier = Modifier.padding(bottom = 6.dp),
            )
            Spacer(Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "${stats.thisWeek}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = LenzOrange,
                )
                Text(
                    weekLabel,
                    fontSize = 12.sp,
                    color = LenzTextSecondary,
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        if (stats.total == 0) {
            Text(emptyLabel, fontSize = 13.sp, color = LenzTextSecondary)
        } else {
            val maxWeek = stats.lastWeeks.max().coerceAtLeast(1)
            Row(
                modifier = Modifier.fillMaxWidth().height(56.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                stats.lastWeeks.forEachIndexed { index, count ->
                    val fraction = count.toFloat() / maxWeek
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height((6 + 50 * fraction).dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                if (index == stats.lastWeeks.lastIndex) {
                                    LenzOrange
                                } else {
                                    LenzOrange.copy(alpha = 0.35f)
                                },
                            ),
                    )
                }
            }
        }
    }
}

// ------------------------------------------------------------- Diagnóstico

@Composable
private fun DiagnosticsSection(
    strings: UiStrings,
    proState: ProState,
) {
    val context = LocalContext.current
    val versionName = remember {
        runCatching {
            context.packageManager
                .getPackageInfo(context.packageName, 0).versionName
        }.getOrNull() ?: "—"
    }
    var errors by remember { mutableStateOf(DiagnosticsLog.load(context)) }
    Text(
        "${strings.version}: $versionName",
        fontSize = 14.sp,
        modifier = Modifier.padding(vertical = 2.dp),
    )
    Text(
        "${strings.device}: ${Build.MANUFACTURER} ${Build.MODEL} · " +
            "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
        fontSize = 14.sp,
        modifier = Modifier.padding(vertical = 2.dp),
    )
    // Taxa da tela: atual × máxima do painel × pedida pelo app
    // (120 Hz). Leitura do momento em que o Diagnóstico abre —
    // com a tela parada o sistema pode baixar a atual (LTPO).
    val displayInfo = remember {
        com.flavio.exifframe.nativeapp.data.display.DisplayRefresh
            .info(context)
    }
    if (displayInfo != null) {
        val fmt = com.flavio.exifframe.nativeapp.data.display
            .DisplayRefresh::formatHz
        Text(
            "${strings.display}: ${fmt(displayInfo.currentHz)} · " +
                "máx. ${fmt(displayInfo.maxHz)} · " +
                "pedido ${fmt(displayInfo.requestedHz)}",
            fontSize = 14.sp,
            modifier = Modifier.padding(vertical = 2.dp),
        )
    }
    Text(
        "${strings.installer}: " +
            if (proState.installedFromPlay) {
                strings.installerPlay
            } else {
                strings.installerOther +
                    (proState.installerPackage?.let { " ($it)" } ?: "")
            },
        fontSize = 14.sp,
        modifier = Modifier.padding(vertical = 2.dp),
    )
    Spacer(Modifier.height(14.dp))
    // Sem desbloqueio de desenvolvimento (removido na troca oficial
    // 2.0.0): Diagnóstico é só leitura (versão/aparelho/instalador/
    // últimos erros locais).
    Text(strings.lastErrors, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(6.dp))
    // Caixinhas mono como o .pf-diag-item do atual: fundo branco 4%,
    // borda #262626, raio 10, IBM Plex Mono 12/1.55, código em branco.
    if (errors.isEmpty()) {
        Text(
            strings.noErrors,
            fontSize = 13.5.sp,
            color = Color(0xFF8F8F8F),
            modifier = Modifier.padding(top = 6.dp),
        )
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            errors.forEach { error ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.04f))
                        .border(1.dp, Color(0xFF363D44), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    Text(
                        error,
                        fontSize = 12.sp,
                        lineHeight = 18.6.sp,
                        fontFamily = PlexMonoFamily,
                        color = Color(0xFFC3CCD3),
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                strings.clearRecords,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF8D867A),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable {
                        DiagnosticsLog.clear(context)
                        errors = emptyList()
                    }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            )
        }
    }
}

// ----------------------------------------------------------------- Peças

@Composable
private fun SettingsTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
) {
    LenzTextField(label = label, value = value, onValueChange = onValueChange)
}


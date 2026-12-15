package com.flavio.exifframe.nativeapp

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.flavio.exifframe.nativeapp.data.billing.ProBilling
import com.flavio.exifframe.nativeapp.data.display.DisplayRefresh
import com.flavio.exifframe.nativeapp.data.migration.DataImporter
import com.flavio.exifframe.nativeapp.data.migration.ImportException
import com.flavio.exifframe.nativeapp.data.settings.DiagnosticsLog
import com.flavio.exifframe.nativeapp.data.settings.AppLanguage
import com.flavio.exifframe.nativeapp.data.settings.SettingsPreferences
import com.flavio.exifframe.nativeapp.data.settings.uiStrings
import com.flavio.exifframe.nativeapp.ui.editor.EditorScreen
import com.flavio.exifframe.nativeapp.ui.home.HomeScreen
import com.flavio.exifframe.nativeapp.ui.pro.PaywallSheet
import com.flavio.exifframe.nativeapp.ui.settings.SettingsScreen
import com.flavio.exifframe.nativeapp.ui.theme.LenzBlack
import com.flavio.exifframe.nativeapp.ui.theme.AppFonts
import com.flavio.exifframe.nativeapp.ui.theme.LenzFrameTheme
import com.flavio.exifframe.nativeapp.ui.theme.LenzOrange
import com.flavio.exifframe.nativeapp.ui.theme.PlexMonoFamily
import com.flavio.exifframe.nativeapp.ui.theme.LenzSurfaceVariant
import com.flavio.exifframe.nativeapp.ui.theme.LenzTextSecondary
import com.flavio.exifframe.nativeapp.ui.theme.glassSurface
import com.flavio.exifframe.nativeapp.ui.theme.glassBorder
import com.flavio.exifframe.nativeapp.ui.theme.glassShadow
import com.flavio.exifframe.nativeapp.ui.theme.liquidGlass
import com.flavio.exifframe.nativeapp.ui.theme.StatusBarVeil
import com.flavio.exifframe.nativeapp.ui.theme.warmUpLiquidGlassShader
import com.flavio.exifframe.nativeapp.ui.theme.pressSpring
import com.flavio.exifframe.nativeapp.ui.theme.LenzEaseOut
import com.flavio.exifframe.nativeapp.ui.theme.originIn
import com.flavio.exifframe.nativeapp.ui.theme.LocalReducedMotion

class MainActivity : ComponentActivity() {
    // Arquivo de dados compartilhado/aberto com o app (importação).
    private val pendingImport = mutableStateOf<Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pendingImport.value = importUriFrom(intent)
        // Fontes reais (Manrope/Oxanium/Plex Mono/Permanent Marker)
        // cacheadas pro desenho em Canvas da exportação.
        AppFonts.init(this)
        // 120 Hz: sem pedir, o OriginOS segura o app em 60 Hz.
        // Pedido seamless da maior taxa na resolução atual —
        // o sistema ainda baixa com a tela parada (bateria).
        DisplayRefresh.requestHighest(this)
        enableEdgeToEdge()
        setContent {
            LenzFrameTheme {
                LenzFrameApp(pendingImport)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Display/modo pode ter mudado com o app em segundo plano
        // (troca de resolução, economia de bateria): repede a
        // maior taxa ao voltar pra frente.
        DisplayRefresh.requestHighest(this)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingImport.value = importUriFrom(intent)
    }

    private fun importUriFrom(intent: Intent?): Uri? = when (intent?.action) {
        Intent.ACTION_SEND -> if (Build.VERSION.SDK_INT >= 33) {
            intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(Intent.EXTRA_STREAM) as? Uri
        }
        Intent.ACTION_VIEW -> intent.data
        else -> null
    }
}

private enum class Destination { HOME, SETTINGS }

@Composable
private fun LenzFrameApp(
    pendingImport: androidx.compose.runtime.MutableState<Uri?>,
) {
    val context = LocalContext.current
    // Configurações no topo: idioma muda pílula, Home e Configurações na hora.
    var settings by remember { mutableStateOf(SettingsPreferences.load(context)) }
    val strings = uiStrings(settings.language)
    // rememberSaveable: rotação/morte do processo não joga a pessoa
    // de volta pra Home nem perde a foto/moldura abertas no editor.
    var destinationName by rememberSaveable {
        mutableStateOf(Destination.HOME.name)
    }
    val destination = Destination.entries.firstOrNull {
        it.name == destinationName
    } ?: Destination.HOME
    var editorPhoto by rememberSaveable { mutableStateOf<Uri?>(null) }
    // Moldura tocada na Home: o editor abre já com ela selecionada.
    var editorFrameId by rememberSaveable { mutableStateOf<String?>(null) }

    // Billing oficial: abre pelo cache local, reconcilia em segundo
    // plano na abertura e a cada volta ao app (compra feita fora,
    // pagamento pendente confirmado etc.).
    val billing = remember { ProBilling(context) }
    val proState by billing.state.collectAsState()
    LaunchedEffect(billing) { billing.start() }
    val activity = context as? ComponentActivity
    DisposableEffect(activity, billing) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) billing.start()
        }
        activity?.lifecycle?.addObserver(observer)
        onDispose { activity?.lifecycle?.removeObserver(observer) }
    }
    // Paywall global: qualquer trava (moldura VIP, Cor Pro, EXIF fixo,
    // card das Configurações) abre a mesma folha, com o motivo.
    var paywallNote by remember { mutableStateOf<String?>(null) }
    var paywallOpen by remember { mutableStateOf(false) }
    fun openPaywall(note: String?) {
        paywallNote = note
        paywallOpen = true
    }
    // Warmup do shader AGSL fora da main (revisão FPS): primeira
    // pílula não paga compilação no primeiro gesto.
    LaunchedEffect(Unit) {
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            warmUpLiquidGlassShader()
        }
    }
    Scaffold(
        containerColor = LenzBlack,
        // Conteúdo até embaixo da barra de status (como o atual):
        // o véu em gradiente cobre a faixa do relógio/bateria e as
        // telas põem o respiro do cabeçalho por dentro da rolagem.
        contentWindowInsets =
            androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
    ) { _ ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(LenzBlack)
                // Insets laterais (cutout/nav em paisagem): fundo
                // continua de ponta a ponta, conteúdo não fica
                // atrás da câmera/barra lateral.
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal),
                ),
        ) {
            val photo = editorPhoto
            when {
                photo != null -> androidx.compose.runtime.key(
                    photo, editorFrameId,
                ) {
                  Box(
                    Modifier.fillMaxSize().originIn(
                        originY = 1f, slideYDp = 20f,
                    ),
                  ) {
                    EditorScreen(
                    photoUri = photo,
                    initialFrameId = editorFrameId,
                    language = settings.language,
                    proActive = proState.proActive,
                    onRequestPro = { note -> openPaywall(note) },
                    onBack = {
                        editorPhoto = null
                        // O editor grava direto nas preferências
                        // (formato padrão): recarrega pra
                        // Configurações não mostrar — nem regravar
                        // por cima — o valor velho.
                        settings = SettingsPreferences.load(context)
                    },
                    )
                  }
                }
                else -> {
                    // Conteúdo até embaixo da pílula (position:fixed no
                    // atual): as listas já têm respiro no fim (Home
                    // 96dp, Configurações 72dp) pra nada ficar preso
                    // atrás dela.
                    // Troca ciente da origem: a tela nasce do
                    // lado da pílula que foi tocado (Molduras à
                    // esquerda, Configurações à direita).
                    Box(
                        Modifier.fillMaxSize().originIn(
                            originX = if (
                                destination == Destination.SETTINGS
                            ) 0.75f else 0.25f,
                            originY = 1f,
                            key = destination,
                            slideXDp = if (
                                destination == Destination.SETTINGS
                            ) 18f else -18f,
                        ),
                    ) {
                    if (destination == Destination.HOME) {
                        HomeScreen(
                            language = settings.language,
                            proActive = proState.proActive,
                            onRequestPro = { note -> openPaywall(note) },
                            onPhotoPicked = { uri, frameId ->
                                editorFrameId = frameId
                                editorPhoto = uri
                            },
                        )
                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            SettingsScreen(
                                settings = settings,
                                proState = proState,
                                billing = billing,
                                onSettingsChange = { settings = it },
                                onRequestPro = { note -> openPaywall(note) },
                            )
                        }
                    }
                    }
                    // Editor ocupa a tela toda; a pílula some nele,
                    // como no app atual.
                    // Véu da barra de status (body::before do
                    // atual): gradiente sobre o conteúdo que rola
                    // por baixo do relógio/bateria, sem desfoque.
                    StatusBarVeil(
                        modifier = Modifier.align(Alignment.TopCenter),
                    )
                    BottomPill(
                        destination = destination,
                        framesLabel = strings.frames,
                        settingsLabel = strings.settings,
                        onSelect = {
                            if (it == Destination.SETTINGS) {
                                settings = SettingsPreferences.load(context)
                            }
                            destinationName = it.name
                        },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 16.dp)
                            .padding(bottom = androidx.compose.foundation.layout.WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()),
                    )
                }
            }
        }
    }

    // Importação via compartilhamento/abertura do arquivo .json:
    // aplica na hora e mostra o resumo (mesma ponte das Configurações).
    var importMessage by remember { mutableStateOf<String?>(null) }
    val importUri = pendingImport.value
    LaunchedEffect(importUri) {
        if (importUri != null) {
            pendingImport.value = null
            importMessage = try {
                // Fora da main: import decodifica avatar e lê arquivo.
                val result = kotlinx.coroutines.withContext(
                    kotlinx.coroutines.Dispatchers.IO,
                ) { DataImporter.importFrom(context, importUri) }
                settings = SettingsPreferences.load(context)
                if (result.appliedAnything) {
                    uiStrings(settings.language)
                        .importDone(
                            result.summary(
                                uiStrings(settings.language),
                                settings.language,
                            ),
                        )
                } else {
                    strings.importNothing
                }
            } catch (e: ImportException) {
                DiagnosticsLog.record(context, "F-IMPORT-${e.message}")
                strings.importFailed
            } catch (e: Exception) {
                DiagnosticsLog.record(
                    context, "F-IMPORT-${e.javaClass.simpleName}",
                )
                strings.importFailed
            }
        }
    }
    if (importMessage != null) {
        // Mesmo card translúcido do .exit-card (antes AlertDialog
        // do Material, fora da identidade); comportamento igual:
        // tocar fora/voltar fecha, botão fecha.
        LenzCardDialog(
            onDismiss = { importMessage = null },
            title = strings.importData,
            body = importMessage!!,
        ) {
            DialogPillButton(
                text = strings.close,
                primary = false,
                modifier = Modifier.fillMaxWidth(),
                onClick = { importMessage = null },
            )
        }
    }

    // Splash logo reveal (inspirada no promo aprovado): fundo
    // preto profundo, selo ƒ laranja incandescente com overshoot
    // elástico e glow, letras de "LenzFrame" subindo em cascata,
    // linha laranja varrendo por baixo e linha EXIF mono no fim.
    // ~1,4s no total (reveal ~0,95s + respiro + fade-out 250ms).
    // Movimento reduzido: tudo nasce pronto, sem tempo forçado.
    var showSplash by remember { mutableStateOf(true) }
    val reducedMotion = LocalReducedMotion.current
    val splashT = remember { Animatable(0f) }
    LaunchedEffect(reducedMotion) {
        if (reducedMotion) splashT.snapTo(1f)
        else splashT.animateTo(1f, tween(950, easing = LenzEaseOut))
    }
    LaunchedEffect(reducedMotion) {
        if (!reducedMotion) delay(1150)
        showSplash = false
    }
    AnimatedVisibility(
        visible = showSplash,
        exit = if (reducedMotion) {
            androidx.compose.animation.ExitTransition.None
        } else {
            fadeOut(tween(250))
        },
    ) {
        // Progresso 0..1 do reveal; cada elemento recorta a sua
        // janela dele (só transform/alpha, sem relayout).
        val t = splashT.value
        fun window(start: Float, span: Float): Float =
            ((t - start) / span).coerceIn(0f, 1f)
        Box(
            modifier = Modifier.fillMaxSize()
                .background(com.flavio.exifframe.nativeapp.ui.theme.LenzDeepBlack)
                .clickable(interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, indication = null) {},
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Selo: nasce 0,6 e passa de 1 (overshoot elástico)
                // antes de assentar, com glow laranja atrás.
                val sealP = window(0f, 0.38f)
                val sealScale = 0.6f + 0.4f * sealP +
                    0.10f * kotlin.math.sin(sealP * Math.PI.toFloat()) * sealP
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        Modifier.size(92.dp).clip(CircleShape)
                            .background(
                                androidx.compose.ui.graphics.Brush.radialGradient(
                                    listOf(
                                        LenzOrange.copy(alpha = 0.38f * sealP),
                                        Color.Transparent,
                                    ),
                                ),
                            ),
                    )
                    Box(
                        modifier = Modifier.size(54.dp)
                            .graphicsLayer {
                                scaleX = sealScale; scaleY = sealScale
                                alpha = sealP
                            }
                            .clip(CircleShape)
                            .background(
                                androidx.compose.ui.graphics.Brush.linearGradient(
                                    listOf(
                                        com.flavio.exifframe.nativeapp.ui.theme.LenzOrangeHi,
                                        LenzOrange,
                                        Color(0xFFFF3D00),
                                    ),
                                ),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        // ƒ do selo em SVG, branco sobre o laranja.
                        androidx.compose.foundation.Image(
                            painter = androidx.compose.ui.res.painterResource(
                                R.drawable.seal_f,
                            ),
                            contentDescription = null,
                            colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(
                                Color.White,
                            ),
                            modifier = Modifier.height(31.dp)
                                .offset(x = 0.5.dp, y = 1.dp),
                            contentScale =
                                androidx.compose.ui.layout.ContentScale.FillHeight,
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
                // Letras em cascata: cada uma sobe 14dp e aparece,
                // 45ms de atraso entre vizinhas (janela de 0,32).
                Row {
                    "LenzFrame".forEachIndexed { i, ch ->
                        val p = window(0.16f + i * 0.045f, 0.32f)
                        Text(
                            ch.toString(),
                            fontFamily = com.flavio.exifframe.nativeapp.ui.theme.ManropeFamily,
                            fontSize = 34.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFE6EAED),
                            modifier = Modifier.graphicsLayer {
                                alpha = p
                                translationY = (1f - p) * 14.dp.toPx()
                            },
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                // Linha laranja varrendo sob o nome.
                val lineP = window(0.55f, 0.30f)
                Box(
                    Modifier.width(148.dp).height(3.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.10f)),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Box(
                        Modifier.fillMaxWidth(lineP).height(3.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                androidx.compose.ui.graphics.Brush.horizontalGradient(
                                    listOf(
                                        com.flavio.exifframe.nativeapp.ui.theme.LenzOrangeHi,
                                        LenzOrange,
                                    ),
                                ),
                            ),
                    )
                }
                Spacer(Modifier.height(14.dp))
                val exifP = window(0.72f, 0.28f)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.graphicsLayer { alpha = exifP },
                ) {
                    Text(
                        "50MM · F/1.8",
                        fontFamily = PlexMonoFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 2.sp,
                        color = Color(0xFF9AA6AF),
                    )
                    Spacer(Modifier.width(12.dp))
                    Box(
                        Modifier.size(6.dp).clip(CircleShape)
                            .background(LenzOrange),
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "ISO 100",
                        fontFamily = PlexMonoFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 2.sp,
                        color = Color(0xFF9AA6AF),
                    )
                }
            }
        }
    }

    // Voltar, hierarquia do app atual (__handleBack): fora da Home
    // volta pra Home (Configurações não fecha o app); na Home pede
    // confirmação de saída (.exit-modal). Editor, paywall e diálogos
    // têm o voltar próprio e este fica desligado pra eles.
    var showExit by remember { mutableStateOf(false) }
    BackHandler(
        enabled = editorPhoto == null && !paywallOpen &&
            importMessage == null && !showExit,
    ) {
        if (destination == Destination.SETTINGS) {
            destinationName = Destination.HOME.name
        } else {
            showExit = true
        }
    }
    if (showExit) {
        // .exit-modal/.exit-card do atual: card translúcido
        // rgba(28,28,30,.82), máx. 400, raio 24, título 18/700,
        // corpo 13.5 muted, dois botões pílula lado a lado.
        val exitStrings = exitDialogStrings(settings.language)
        LenzCardDialog(
            onDismiss = { showExit = false },
            title = exitStrings.first,
            body = exitStrings.second,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                DialogPillButton(
                    text = exitStrings.third,
                    primary = false,
                    modifier = Modifier.weight(1f),
                    onClick = { showExit = false },
                )
                DialogPillButton(
                    text = exitStrings.fourth,
                    primary = true,
                    modifier = Modifier.weight(1f),
                    onClick = { activity?.finish() },
                )
            }
        }
    }

    if (paywallOpen) {
        PaywallSheet(
            strings = strings,
            proState = proState,
            billing = billing,
            note = paywallNote,
            onDismiss = { paywallOpen = false },
            language = settings.language,
        )
    }
}

/**
 * Card de diálogo no estilo do .exit-card do app atual: fundo
 * translúcido rgba(28,28,30,.82), borda branca 12%, raio 24,
 * máx. 400, padding 22/20/18, título 18/700 e corpo 13.5 muted
 * lh ~1.55. Usado na confirmação de saída e no resumo da
 * importação. (Sem desfoque de fundo, como todo o vidro desde
 * a v0.42.)
 */
@Composable
private fun LenzCardDialog(
    onDismiss: () -> Unit,
    title: String,
    body: String,
    actions: @Composable () -> Unit,
) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .widthIn(max = 400.dp)
                .fillMaxWidth()
                .originIn()
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xD123272B)) // rgba(28,28,30,.82)
                .border(
                    1.dp, Color.White.copy(alpha = 0.10f),
                    RoundedCornerShape(24.dp),
                )
                .padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 18.dp),
        ) {
            Text(
                title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.18).sp,
                color = Color.White,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                body,
                fontSize = 13.5.sp,
                lineHeight = 21.sp,
                color = LenzTextSecondary,
            )
            Spacer(Modifier.height(18.dp))
            actions()
        }
    }
}

/**
 * Botão dos cards de diálogo (.exit-actions .btn do atual):
 * pílula raio 999, altura 48, texto 15/600; o secundário é
 * --surface2 com borda --line2, o principal é laranja com borda
 * laranja (.exit-go).
 */
@Composable
private fun DialogPillButton(
    text: String,
    primary: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .pressSpring(0.97f)
            .height(48.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(if (primary) LenzOrange else LenzSurfaceVariant)
            .border(
                1.dp,
                if (primary) LenzOrange
                else Color.White.copy(alpha = 0.10f),
                RoundedCornerShape(999.dp),
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
        )
    }
}

/**
 * Pílula inferior espelhada do app atual (.home-pill): vidro
 * translúcido sem desfoque de fundo (v0.42, decisão do Flavio —
 * cor mantida, véu .72), borda branca 16%,
 * padding 4, destaque branco 20% deslizando atrás dos botões
 * (.home-pill-hl, .4s com mola), texto branco 14px/600, flutuando
 * a 16dp do fundo sobre a Home/Configurações.
 */
@Composable
private fun BottomPill(
    destination: Destination,
    framesLabel: String,
    settingsLabel: String,
    onSelect: (Destination) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Larguras medidas dos dois rótulos pro destaque deslizar exato.
    var framesWidth by remember { mutableStateOf(0.dp) }
    var settingsWidth by remember { mutableStateOf(0.dp) }
    val density = androidx.compose.ui.platform.LocalDensity.current
    // State (sem `by`): offset/largura do destaque são lidos nas
    // fases de layout/layer abaixo — a mola da pílula não recompõe
    // a pílula (nem os rótulos) a cada quadro da animação.
    val highlightOffset = animateDpAsState(
        targetValue = if (destination == Destination.HOME) {
            0.dp
        } else {
            framesWidth + 2.dp
        },
        // Mola do .home-pill-hl (.4s cubic-bezier(.3,1.25,.5,1)).
        animationSpec = com.flavio.exifframe.nativeapp.ui.theme.motionSpec(androidx.compose.animation.core.spring(
            dampingRatio = 0.72f, stiffness = 380f,
        )),
        label = "pillHighlight",
    )
    val highlightWidth = animateDpAsState(
        targetValue = if (destination == Destination.HOME) {
            framesWidth
        } else {
            settingsWidth
        },
        animationSpec = com.flavio.exifframe.nativeapp.ui.theme.motionSpec(androidx.compose.animation.core.spring(
            dampingRatio = 0.72f, stiffness = 380f,
        )),
        label = "pillHighlightWidth",
    )
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .glassShadow(RoundedCornerShape(50), elevation = 8.dp)
                .clip(RoundedCornerShape(50))
                // Véu mais escuro que o CSS (.55 -> .72): contraste
                    // do texto sobre faixa branca sem lavar o vidro.

                .glassSurface(tint = Color(0xB823272B))
                .liquidGlass(cornerRadius = 999.dp)
                .glassBorder(RoundedCornerShape(50), alpha = 0.10f)
                .padding(4.dp),
        ) {
            // Sempre composto (largura 0 + alpha 0 antes da 1ª
            // medida, como o `if` de antes): ler highlightWidth em
            // composição recompunha a pílula inteira por quadro.
            Box(
                modifier = Modifier
                    .offset {
                        androidx.compose.ui.unit.IntOffset(
                            highlightOffset.value.roundToPx(), 0,
                        )
                    }
                    .layout { measurable, constraints ->
                        // Mesmo clamp do Modifier.width de
                        // antes (não passa da largura interna).
                        val widthPx = highlightWidth.value
                            .roundToPx().coerceIn(0, constraints.maxWidth)
                        val placeable = measurable.measure(
                            constraints.copy(
                                minWidth = widthPx,
                                maxWidth = widthPx,
                            ),
                        )
                        layout(placeable.width, placeable.height) {
                            placeable.placeRelative(0, 0)
                        }
                    }
                    .graphicsLayer {
                        alpha = if (highlightWidth.value > 0.dp) {
                            1f
                        } else {
                            0f
                        }
                    }
                    .height(36.dp)
                    .clip(RoundedCornerShape(50))
                    // Segmento ativo: vidro mais claro com rim
                    // (shader), base branca discreta — sem o
                    // gradiente branco chapado que lavava a
                    // pílula. Véu escuro por baixo mantém o
                    // contraste do rótulo >= 4,5:1.
                    .background(Color.White.copy(alpha = 0.13f))
                    .liquidGlass(cornerRadius = 999.dp, selected = true)
                    .glassBorder(RoundedCornerShape(50), alpha = 0.12f),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                PillItem(
                    label = framesLabel,
                    selected = destination == Destination.HOME,
                    onClick = { onSelect(Destination.HOME) },
                    onWidth = {
                        val w = with(density) { it.toDp() }
                        if (framesWidth != w) framesWidth = w
                    },
                )
                PillItem(
                    label = settingsLabel,
                    selected = destination == Destination.SETTINGS,
                    onClick = { onSelect(Destination.SETTINGS) },
                    onWidth = {
                        val w = with(density) { it.toDp() }
                        if (settingsWidth != w) settingsWidth = w
                    },
                )
            }
        }
    }
}

@Composable
private fun PillItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    onWidth: (Int) -> Unit,
) {
    Box(
        modifier = Modifier
            .pressSpring(0.88f)
            .onSizeChanged { onWidth(it.width) }
            .clip(RoundedCornerShape(50))
            // Aba de verdade pro TalkBack (selecionada ou não).
            .selectable(selected = selected, role = Role.Tab) { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .height(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
        )
    }
}

/** Textos do .exit-modal do app atual (título, corpo, cancelar, sair). */
private fun exitDialogStrings(
    language: AppLanguage,
): QuadrupleStrings = when (language) {
    AppLanguage.PT -> QuadrupleStrings(
        "Deseja sair do LenzFrame?",
        "A foto carregada e os ajustes que ainda não foram salvos " +
            "ficam como estão quando você voltar.",
        "Cancelar", "Sair",
    )
    AppLanguage.EN -> QuadrupleStrings(
        "Leave LenzFrame?",
        "The loaded photo and any adjustments not yet saved stay " +
            "as they are when you come back.",
        "Cancel", "Exit",
    )
    AppLanguage.ES -> QuadrupleStrings(
        "¿Quieres salir de LenzFrame?",
        "La foto cargada y los ajustes aún no guardados quedan " +
            "como están cuando vuelvas.",
        "Cancelar", "Salir",
    )
    AppLanguage.FR -> QuadrupleStrings(
        "Quitter LenzFrame ?",
        "La photo chargée et les réglages non enregistrés " +
            "restent tels quels à votre retour.",
        "Annuler", "Quitter",
    )
}

private data class QuadrupleStrings(
    val first: String,
    val second: String,
    val third: String,
    val fourth: String,
)

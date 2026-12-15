package com.flavio.exifframe.nativeapp.ui.editor

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Paint as ComposePaint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.material3.LocalTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flavio.exifframe.nativeapp.data.adjust.AdjustmentKind
import com.flavio.exifframe.nativeapp.data.adjust.BlurMode
import com.flavio.exifframe.nativeapp.data.adjust.BrushPoint
import com.flavio.exifframe.nativeapp.data.adjust.PhotoPipeline
import com.flavio.exifframe.nativeapp.data.frame.FrameOptions
import com.flavio.exifframe.nativeapp.data.frame.FrameOptionsPreferences
import com.flavio.exifframe.nativeapp.data.frame.FrameOptionsStore
import com.flavio.exifframe.nativeapp.data.colorpro.CorProPreferences
import com.flavio.exifframe.nativeapp.data.colorpro.CorProState
import com.flavio.exifframe.nativeapp.data.colorpro.CurveChannel
import com.flavio.exifframe.nativeapp.data.crop.CropState
import com.flavio.exifframe.nativeapp.data.editor.EditStatePreferences
import com.flavio.exifframe.nativeapp.data.editor.PersistedEditState
import com.flavio.exifframe.nativeapp.data.adjust.Adjustments
import com.flavio.exifframe.nativeapp.data.exif.ExifData
import com.flavio.exifframe.nativeapp.data.export.ExportFormat
import com.flavio.exifframe.nativeapp.data.export.ExportException
import com.flavio.exifframe.nativeapp.data.export.ExportResult
import com.flavio.exifframe.nativeapp.data.export.Exporter
import com.flavio.exifframe.nativeapp.data.filter.FilterCatalog
import com.flavio.exifframe.nativeapp.data.filter.FilterCategory
import com.flavio.exifframe.nativeapp.data.filter.FilterTone
import com.flavio.exifframe.nativeapp.data.filter.PhotoFilter
import com.flavio.exifframe.nativeapp.data.filter.combinedColorMatrix
import com.flavio.exifframe.nativeapp.data.filter.isIdentityColorMatrix
import com.flavio.exifframe.nativeapp.data.photo.LoadedPhoto
import com.flavio.exifframe.nativeapp.data.photo.PhotoLoadException
import com.flavio.exifframe.nativeapp.data.photo.PhotoLoader
import com.flavio.exifframe.nativeapp.data.logo.BrandLogo
import com.flavio.exifframe.nativeapp.data.logo.LogoCatalog
import com.flavio.exifframe.nativeapp.data.logo.LogoChoice
import com.flavio.exifframe.nativeapp.data.logo.LogoPreferences
import com.flavio.exifframe.nativeapp.data.logo.SvgLogoRenderer
import com.flavio.exifframe.nativeapp.data.params.ManualParams
import com.flavio.exifframe.nativeapp.data.params.ParamsPreferences
import com.flavio.exifframe.nativeapp.data.settings.AppLanguage
import com.flavio.exifframe.nativeapp.data.settings.DiagnosticsLog
import com.flavio.exifframe.nativeapp.data.settings.UiStrings
import com.flavio.exifframe.nativeapp.data.settings.adjustmentLabel
import com.flavio.exifframe.nativeapp.data.settings.blurStrings
import com.flavio.exifframe.nativeapp.data.settings.categoryName
import com.flavio.exifframe.nativeapp.data.settings.filterDisplayName
import com.flavio.exifframe.nativeapp.data.settings.frameDisplayName
import com.flavio.exifframe.nativeapp.data.settings.logoCategoryName
import com.flavio.exifframe.nativeapp.data.settings.roundCStrings
import com.flavio.exifframe.nativeapp.data.settings.pickerCropStrings
import com.flavio.exifframe.nativeapp.data.settings.roundDStrings
import com.flavio.exifframe.nativeapp.data.settings.roundEStrings
import com.flavio.exifframe.nativeapp.data.watermark.Watermark
import com.flavio.exifframe.nativeapp.data.watermark.WatermarkPreferences
import com.flavio.exifframe.nativeapp.data.watermark.WatermarkShadow
import com.flavio.exifframe.nativeapp.data.settings.auditStrings
import com.flavio.exifframe.nativeapp.data.settings.uiStrings
import com.flavio.exifframe.nativeapp.data.settings.SettingsPreferences
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import com.flavio.exifframe.nativeapp.frames.FrameCatalog
import com.flavio.exifframe.nativeapp.frames.LocalFrameOptions
import com.flavio.exifframe.nativeapp.frames.exifFontFamily
import com.flavio.exifframe.nativeapp.frames.exifFontStyle
import com.flavio.exifframe.nativeapp.frames.exifTextDecoration
import com.flavio.exifframe.nativeapp.frames.FrameRenderer
import com.flavio.exifframe.nativeapp.ui.theme.LenzOrange
import com.flavio.exifframe.nativeapp.ui.theme.ManropeFamily
import com.flavio.exifframe.nativeapp.ui.theme.LenzSlider
import com.flavio.exifframe.nativeapp.ui.theme.LenzSliderFlavor
import com.flavio.exifframe.nativeapp.ui.theme.webLayoutWidth
import com.flavio.exifframe.nativeapp.ui.theme.FixedFontScale
import com.flavio.exifframe.nativeapp.ui.theme.panelIn
import com.flavio.exifframe.nativeapp.ui.theme.LenzSurface
import com.flavio.exifframe.nativeapp.ui.theme.LenzSurfaceVariant
import com.flavio.exifframe.nativeapp.ui.theme.LenzTextSecondary
import com.flavio.exifframe.nativeapp.ui.theme.BeltPill
import com.flavio.exifframe.nativeapp.ui.theme.GlassToast
import com.flavio.exifframe.nativeapp.ui.theme.glassSurface
import com.flavio.exifframe.nativeapp.ui.theme.glassBorder
import com.flavio.exifframe.nativeapp.ui.theme.glassShadow
import com.flavio.exifframe.nativeapp.ui.theme.liquidGlass
import com.flavio.exifframe.nativeapp.data.migration.ImportRevision
import com.flavio.exifframe.nativeapp.ui.theme.StatusBarVeil
import com.flavio.exifframe.nativeapp.ui.theme.navigationBarBottomPadding
import com.flavio.exifframe.nativeapp.ui.theme.LenzSwitchRow
import com.flavio.exifframe.nativeapp.ui.theme.LenzTextField
import com.flavio.exifframe.nativeapp.ui.theme.SectionHead
import com.flavio.exifframe.nativeapp.ui.theme.VipBadge
import com.flavio.exifframe.nativeapp.ui.theme.PlexMonoFamily
import com.flavio.exifframe.nativeapp.ui.theme.pressSpring
import com.flavio.exifframe.nativeapp.ui.theme.LenzEaseIn
import com.flavio.exifframe.nativeapp.ui.theme.LenzEaseInOut
import com.flavio.exifframe.nativeapp.ui.theme.LenzEaseOut
import com.flavio.exifframe.nativeapp.ui.theme.edgeFadeHorizontal
import com.flavio.exifframe.nativeapp.ui.theme.originIn
import com.flavio.exifframe.nativeapp.ui.theme.rubberBand
import com.flavio.exifframe.nativeapp.ui.theme.staggerIn
import com.flavio.exifframe.nativeapp.ui.theme.rememberTickHaptics
import com.flavio.exifframe.nativeapp.ui.theme.LocalReducedMotion
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.withContext

/**
 * Editor nativo: foto real com EXIF lido e as 5 molduras VIP
 * (Horizon, Centerpiece, Capsule, Signature, Axis) trocáveis na esteira,
 * com exportação em resolução original (JPG qualidade máxima com EXIF
 * preservado, ou PNG) e compartilhamento. A folha inferior lista os valores
 * EXIF lidos, pra conferir a leitura contra a foto de verdade.
 */
/** Abas da folha na ordem do app atual (Moldura primeiro). */
private enum class EditorTab {
    FRAME, ADJUST, FILTERS, PRO, SIGNATURE, LOGO, PARAMS, FRAMES, CROP
}

/** Snapshot de uma passada de prévia por pixel (worker latest-wins). */
private class PreviewJob(
    val generation: Int,
    val source: Bitmap,
    val matrix: FloatArray,
    val adjustments: Adjustments,
    val enhance: Int,
    val corPro: CorProState,
    val watermark: com.flavio.exifframe.nativeapp.data.watermark.Watermark,
    val photoToken: String,
)

@Composable
fun EditorScreen(
    photoUri: Uri,
    initialFrameId: String? = null,
    language: AppLanguage,
    proActive: Boolean,
    onRequestPro: (String?) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val strings = uiStrings(language)
    // Foto atual: o botão Foto da barra troca a foto sem sair do editor,
    // como no app atual (pickPhoto). rememberSaveable: morte do
    // processo/rotação volta pra mesma foto (a sessão do editor é
    // chaveada por foto+moldura em quem chama, então abrir outra
    // foto pela Home não restaura a anterior).
    var currentUriText by rememberSaveable {
        mutableStateOf(photoUri.toString())
    }
    val currentUri = Uri.parse(currentUriText)
    var photo by remember(currentUri) { mutableStateOf<LoadedPhoto?>(null) }
    var loadError by remember(currentUri) { mutableStateOf<String?>(null) }
    // Abrir foto cai direto no Recortar (pedido do Flavio
    // 2026-12-15: recorte é a primeira coisa que se usa; antes
    // abria em Molduras). A sessão é chaveada por foto+moldura em
    // quem chama, então cada foto nova começa no Recortar.
    var selectedTabName by rememberSaveable {
        mutableStateOf(EditorTab.CROP.name)
    }
    val selectedTab: EditorTab = EditorTab.entries
        .firstOrNull { it.name == selectedTabName } ?: EditorTab.CROP
    fun setSelectedTab(tab: EditorTab) {
        selectedTabName = tab.name
    }
    // Folha expandida arrastando o grabber (.expanded 80dvh do atual).
    var sheetExpanded by remember { mutableStateOf(false) }
    // Folha fechada = prévia grande + barra Molduras/Foto/Editar/Salvar,
    // como no app atual; Molduras/Editar abrem a folha na aba certa.
    var sheetOpen by remember { mutableStateOf(true) }
    // Comparar (segurar): prévia sem filtro/ajustes/Cor Pro.
    var compareOriginal by remember { mutableStateOf(false) }
    // Estados transitórios de gesto não atravessam troca de foto:
    // comparar/segurar preso ou tela cheia da foto anterior não
    // podem vazar pra próxima (prévia original ≠ exportação).
    LaunchedEffect(currentUri) {
        compareOriginal = false
    }
    DisposableEffect(Unit) {
        onDispose { compareOriginal = false }
    }
    // Nome do filtro no centro da foto, some sozinho (vídeo do Flavio).
    var filterFlash by remember { mutableStateOf<Pair<String, Int>?>(null) }
    // Cor Pro: sub-aba/canal aqui pra curva ficar sobre a foto.
    var corProSubTab by remember { mutableStateOf(0) }
    var curveChannel by remember { mutableStateOf(CurveChannel.RGB) }
    // Moldura tocada na Home já vem selecionada; sem toque, a primeira.
    // O id é rememberSaveable (morte do processo volta na mesma).
    var selectedFrameId by rememberSaveable {
        mutableStateOf(
            FrameCatalog.frames.firstOrNull { it.id == initialFrameId }?.id
                ?: FrameCatalog.frames.first().id,
        )
    }
    val selectedFrame: FrameRenderer = FrameCatalog.frames
        .firstOrNull { it.id == selectedFrameId }
        ?: FrameCatalog.frames.first()
    fun setSelectedFrame(frame: FrameRenderer) {
        selectedFrameId = frame.id
    }
    // Nas Cover, Logo e Parâmetros somem da folha: se a aba atual é
    // uma das escondidas, a efetiva cai pra Moldura na hora (sem um
    // quadro mostrando a aba escondida) e o redirect persiste.
    val isCoverFrame = selectedFrame.id in FrameOptions.CoverFrameIds
    val effectiveTab = if (
        isCoverFrame &&
        (selectedTab == EditorTab.LOGO || selectedTab == EditorTab.PARAMS)
    ) {
        EditorTab.FRAME
    } else {
        selectedTab
    }
    LaunchedEffect(selectedFrame.id, selectedTab) {
        if (effectiveTab != selectedTab) setSelectedTab(effectiveTab)
    }
    // Opções da aba Moldura: persistem e alimentam prévia (via
    // LocalFrameOptions) e exportação/overlays (via FrameOptionsStore,
    // o equivalente ao state global do app atual).
    var frameOptions by remember {
        mutableStateOf(FrameOptionsPreferences.load(context))
    }
    fun updateFrameOptions(newOptions: FrameOptions) {
        frameOptions = newOptions
        FrameOptionsStore.current = newOptions
    }
    // Persistência com debounce: arrastar slider (Tamanho da Live
    // Moment) não grava SharedPreferences a cada passo — a prévia
    // atualiza na hora pelo estado, o disco espera 400ms de pausa.
    LaunchedEffect(frameOptions) {
        FrameOptionsStore.current = frameOptions
        delay(400)
        FrameOptionsPreferences.save(context, frameOptions)
    }
    val latestFrameOptions = androidx.compose.runtime.rememberUpdatedState(frameOptions)
    DisposableEffect(Unit) {
        onDispose {
            // Flush do debounce: sair rápido não perde o último ajuste.
            FrameOptionsPreferences.save(context, latestFrameOptions.value)
            FrameOptionsStore.current = FrameOptions.Default
        }
    }
    // Formato padrão vem das Configurações; trocar aqui vira o novo padrão.
    var appSettings by remember { mutableStateOf(SettingsPreferences.load(context)) }
    var exportFormat by remember { mutableStateOf(appSettings.defaultFormat) }
    // Ajustes/filtro/recorte persistem entre sessões, como as
    // preferências do app atual (EditStatePreferences): restauram ao
    // abrir o editor e continuam valendo ao trocar de foto.
    val restoredEdit = remember(currentUri) { EditStatePreferences.load(context) }
    var adjustments by remember(currentUri) {
        mutableStateOf(restoredEdit.adjustments)
    }
    // Segurar pra comparar (painel do Realçar): prévia com k=0.
    var enhanceComparing by remember { mutableStateOf(false) }
    LaunchedEffect(currentUri) { enhanceComparing = false }
    val effectiveEnhance = if (enhanceComparing) 0 else adjustments.enhance
    var selectedAdjustment by remember { mutableStateOf(AdjustmentKind.BRIGHTNESS) }
    // Pincel do Desfoque: "Desfocar" apaga máscara, "Manter nítido"
    // pinta — estado da ferramenta, fora do histórico (o __brushErase
    // do atual também não entra no snapshot).
    var brushErase by remember(currentUri) { mutableStateOf(false) }
    var selectedFilter by remember(currentUri) {
        mutableStateOf(restoredEdit.filter)
    }
    // Logo selecionada persiste entre sessões (preferência do usuário).
    var logoChoice by remember { mutableStateOf(LogoPreferences.load(context)) }
    fun updateLogo(choice: LogoChoice) {
        logoChoice = choice
    }
    // Debounce+flush como marca d'água/opções: slider de tamanho/
    // opacidade não grava SharedPreferences a cada tick.
    LaunchedEffect(logoChoice) {
        delay(400)
        LogoPreferences.save(context, logoChoice)
    }
    val latestLogo = androidx.compose.runtime.rememberUpdatedState(logoChoice)
    DisposableEffect(Unit) {
        onDispose { LogoPreferences.save(context, latestLogo.value) }
    }
    // Tom/Cor guardado por filtro (state.filterTC do atual); sem slider
    // de intensidade, como lá.
    var filterTones by remember(currentUri) {
        mutableStateOf(restoredEdit.filterTones)
    }
    fun updateFilterTone(filterId: String, tone: FilterTone) {
        val clamped = tone.clamped()
        filterTones = if (clamped.isZero) {
            filterTones - filterId
        } else {
            filterTones + (filterId to clamped)
        }
    }
    // Marca d'água sobre a foto: persiste, vale em prévia e exportação.
    var watermark by remember { mutableStateOf(WatermarkPreferences.load(context)) }
    fun updateWatermark(newWatermark: Watermark) {
        watermark = newWatermark
    }
    LaunchedEffect(watermark) {
        delay(400)
        WatermarkPreferences.save(context, watermark)
    }
    val latestWatermark = androidx.compose.runtime.rememberUpdatedState(watermark)
    DisposableEffect(Unit) {
        onDispose { WatermarkPreferences.save(context, latestWatermark.value) }
    }
    // Toque na foto = tela cheia; sair com alterações pede confirmação.
    var showFullscreen by remember { mutableStateOf(false) }
    // Dica "toque para tela cheia" (.tap-hint): aparece ao abrir a
    // foto e some em 2s, como no atual; folha aberta esconde.
    var showTapHint by remember(currentUri) { mutableStateOf(true) }
    LaunchedEffect(currentUri, photo != null) {
        if (photo != null) {
            showTapHint = true
            delay(2000)
            showTapHint = false
        }
    }
    var showUnsaved by remember { mutableStateOf(false) }
    // Ajuda do botão "?" do topo: folha com as Dicas de uso
    // (no atual o "?" leva ao perfil, onde as dicas moram).
    var showHelp by remember { mutableStateOf(false) }
    // Parâmetros editáveis: perfil (assinatura/legenda/interruptores)
    // persiste; campos da foto nascem do EXIF lido.
    var params by remember(currentUri) { mutableStateOf(ParamsPreferences.load(context)) }
    fun updateParams(newParams: ManualParams) {
        params = newParams
    }
    LaunchedEffect(params) {
        delay(400)
        ParamsPreferences.save(context, params)
    }
    val latestParams = androidx.compose.runtime.rememberUpdatedState(params)
    DisposableEffect(Unit) {
        onDispose { ParamsPreferences.save(context, latestParams.value) }
    }
    val effectiveExif = remember(photo, params) {
        photo?.let { params.effectiveExif(it.exif) }
    }
    // Recorte (janela + rotação): vale pra prévia e pra exportação.
    var crop by remember(currentUri) { mutableStateOf(restoredEdit.crop) }
    // Salva ajustes/filtro/recorte com debounce (arrastar slider/
    // pinça não grava a cada passo); sair antes do debounce não
    // perde a última mudança. Estado padrão apaga o persistido —
    // é assim que o Redefinir limpa, como a Cor Pro.
    val currentEditState = remember(
        adjustments, selectedFilter, filterTones, crop,
    ) {
        PersistedEditState(
            adjustments = adjustments,
            filter = selectedFilter,
            filterTones = filterTones,
            crop = crop,
        )
    }
    val latestEditState by rememberUpdatedState(currentEditState)
    LaunchedEffect(currentEditState) {
        delay(400)
        EditStatePreferences.save(context, currentEditState)
    }
    DisposableEffect(Unit) {
        onDispose { EditStatePreferences.save(context, latestEditState) }
    }
    // Foto girada (aba Recortar) e foto recortada (molduras/filtros).
    // Worker latest-wins (canal conflated, SEM debounce): o delay de
    // 16 ms de antes cancelava cada tick da pinça/slider e a prévia
    // só mexia quando o dedo parava — o mesmo defeito da passada por
    // pixel. Agora cada mudança entra na hora; se uma passada ainda
    // roda, só a mais recente espera (nunca uma fila de velhas).
    var rotatedBitmap by remember(currentUri) { mutableStateOf<Bitmap?>(null) }
    val rotatedJobs = remember(currentUri) {
        Channel<Pair<Bitmap, CropState>?>(Channel.CONFLATED)
    }
    LaunchedEffect(
        photo, crop.rotationQuarters, crop.fineRotation, crop.flipH, crop.flipV,
    ) {
        val loaded = photo
        if (loaded == null) {
            rotatedJobs.trySend(null)
        } else if (crop.rotationQuarters == 0 && crop.fineRotation == 0 &&
            !crop.flipH && !crop.flipV
        ) {
            rotatedBitmap = loaded.bitmap
        } else {
            rotatedJobs.trySend(loaded.bitmap to crop)
        }
    }
    LaunchedEffect(currentUri) {
        for (job in rotatedJobs) {
            if (job == null) {
                rotatedBitmap = null
                continue
            }
            val (source, cropSnapshot) = job
            val result = withContext(Dispatchers.Default) {
                cropSnapshot.transformedBitmap(source)
            }
            // Só publica se nenhum pedido mais novo já chegou.
            if (rotatedJobs.isEmpty) rotatedBitmap = result
        }
    }
    var croppedBitmap by remember(currentUri) { mutableStateOf<Bitmap?>(null) }
    val croppedJobs = remember(currentUri) {
        Channel<Pair<Bitmap, CropState>?>(Channel.CONFLATED)
    }
    LaunchedEffect(photo, crop) {
        val loaded = photo
        when {
            loaded == null -> croppedJobs.trySend(null)
            crop.isIdentity -> croppedBitmap = loaded.bitmap
            else -> croppedJobs.trySend(loaded.bitmap to crop)
        }
    }
    LaunchedEffect(currentUri) {
        for (job in croppedJobs) {
            if (job == null) {
                croppedBitmap = null
                continue
            }
            val (source, cropSnapshot) = job
            val result = withContext(Dispatchers.Default) {
                cropSnapshot.applyTo(source)
            }
            if (croppedJobs.isEmpty) croppedBitmap = result
        }
    }
    // Matriz combinada (filtro → ajustes): a mesma da exportação.
    val selectedTone = filterTones[selectedFilter.id] ?: FilterTone.Zero
    val combinedMatrix = remember(selectedFilter, selectedTone, adjustments) {
        combinedColorMatrix(selectedFilter, selectedTone, adjustments)
    }
    val photoColorFilter = remember(combinedMatrix) {
        if (combinedMatrix.isIdentityColorMatrix()) null
        else ColorFilter.colorMatrix(ColorMatrix(combinedMatrix))
    }
    // Cor Pro (presets/curvas/HSL/split): pipeline por pixel depois da
    // matriz (recorte → filtro → ajustes → Cor Pro → moldura). Com a
    // Cor Pro ativa, a prévia usa o bitmap já processado (mesma passada
    // da exportação); inativa, continua o ColorFilter de sempre.
    var corPro by remember(currentUri) {
        mutableStateOf(CorProPreferences.load(context))
    }
    // Persiste aqui no editor, não só com a aba Cor Pro aberta:
    // desfazer até o padrão (ou trocar de foto) sem abrir a aba
    // deixava o estado ativo velho gravado e ele ressuscitava na
    // próxima sessão. Mesmo debounce+flush da marca d'água.
    LaunchedEffect(corPro) {
        delay(400)
        CorProPreferences.save(context, corPro)
    }
    val latestCorPro = androidx.compose.runtime.rememberUpdatedState(corPro)
    DisposableEffect(Unit) {
        onDispose { CorProPreferences.save(context, latestCorPro.value) }
    }
    // Redefinir da folha: avisa a aba Cor Pro que o padrão é
    // intencional, pra restauração do persistido nunca ressuscitar
    // o estado zerado (ex.: bitmap muda no mesmo quadro do reset).
    var corProResetEpoch by remember { mutableStateOf(0) }
    var processedPreview by remember(currentUri) { mutableStateOf<Bitmap?>(null) }
    // Tetos da passada por pixel: interativa (durante o arrasto) com
    // lado maior de 720 px — visível em 1–2 quadros — e refinamento
    // na largura da tela ~90 ms depois que o dedo para. Antes era
    // debounce de 40 ms (cada tick cancelava o anterior: a prévia
    // NÃO mexia durante o arrasto, só ao pausar) + Mutex enfileirando
    // passadas velhas em resolução de tela. Exportação em resolução
    // cheia, intocada.
    val previewDisplayCapPx = with(LocalDensity.current) {
        maxOf(
            LocalConfiguration.current.screenWidthDp,
            (LocalConfiguration.current.screenHeightDp * 0.72f).toInt(),
        ).dp.roundToPx()
    }.coerceAtLeast(720)
    // Buffer duplo reutilizável: alterna dois bitmaps em vez de
    // alocar+reciclar uma cópia por tick (o exibido nunca é mutado).
    // Só o worker abaixo escreve nos slots (um de cada vez).
    val previewBuffers = remember(currentUri) { arrayOfNulls<Bitmap>(2) }
    val previewDisplayedSlot = remember(currentUri) { AtomicInteger(0) }
    // Passada por pixel necessária? (Realçar/Vinheta/Gradiente/Nitidez/
    // Granulado/Cor Pro/marca d'água — senão a matriz basta e o
    // ColorFilter da GPU já é ao vivo.)
    val needsPixelPass = PhotoPipeline.needsPixelPass(
        adjustments, enhanceOverride = effectiveEnhance,
        corPro = corPro, watermark = watermark,
    )
    val previewGeneration = remember(currentUri) { AtomicInteger(0) }
    val previewJobs = remember(currentUri) {
        Channel<PreviewJob?>(Channel.CONFLATED)
    }
    // Produtor: cada mudança vira um job NA HORA (sem debounce). O
    // canal conflated guarda só o mais recente — arrastar o slider
    // nunca acumula fila de passadas velhas.
    LaunchedEffect(
        croppedBitmap, combinedMatrix, adjustments, effectiveEnhance,
        corPro, watermark,
    ) {
        val generation = previewGeneration.incrementAndGet()
        val source = croppedBitmap
        if (source == null || !needsPixelPass) {
            previewJobs.trySend(null)
        } else {
            previewJobs.trySend(
                PreviewJob(
                    generation = generation,
                    source = source,
                    matrix = combinedMatrix.copyOf(),
                    adjustments = adjustments,
                    enhance = effectiveEnhance,
                    corPro = corPro,
                    watermark = watermark,
                    photoToken = currentUri.toString(),
                ),
            )
        }
    }
    // Worker único latest-wins: processa o job mais recente em
    // resolução interativa, publica, e só refina em resolução de
    // tela se nenhum job novo chegar em 90 ms. Passada que ficou
    // velha no meio aborta nas faixas (shouldAbort por geração).
    LaunchedEffect(currentUri) {
        suspend fun process(
            job: PreviewJob,
            maxDimension: Int,
            fast: Boolean,
        ): Pair<Bitmap, Int>? {
            val shouldAbort = {
                job.generation != previewGeneration.get()
            }
            return try {
                withContext(Dispatchers.Default) {
                    if (job.source.isRecycled) {
                        throw IllegalStateException("fonte reciclada")
                    }
                    val scale = minOf(
                        1f,
                        maxDimension.toFloat() /
                            maxOf(job.source.width, job.source.height),
                    )
                    val targetW = (job.source.width * scale)
                        .roundToInt().coerceAtLeast(1)
                    val targetH = (job.source.height * scale)
                        .roundToInt().coerceAtLeast(1)
                    val slot = 1 - previewDisplayedSlot.get()
                    val pooled = previewBuffers[slot]
                    val copy = if (pooled != null && !pooled.isRecycled &&
                        pooled.width == targetW &&
                        pooled.height == targetH && pooled.isMutable
                    ) {
                        android.graphics.Canvas(pooled).drawBitmap(
                            job.source, null,
                            android.graphics.Rect(0, 0, targetW, targetH),
                            null,
                        )
                        pooled
                    } else {
                        pooled?.takeIf { !it.isRecycled }?.recycle()
                        val fresh = if (targetW == job.source.width &&
                            targetH == job.source.height
                        ) {
                            job.source.copy(Bitmap.Config.ARGB_8888, true)
                                ?: throw IllegalStateException(
                                    "cópia da prévia falhou",
                                )
                        } else {
                            Bitmap.createScaledBitmap(
                                job.source, targetW, targetH, true,
                            ).let {
                                if (it.isMutable) it else it.copy(
                                    Bitmap.Config.ARGB_8888, true,
                                )?.also { m ->
                                    if (m !== it) it.recycle()
                                } ?: throw IllegalStateException(
                                    "cópia da prévia falhou",
                                )
                            }
                        }
                        previewBuffers[slot] = fresh
                        fresh
                    }
                    PhotoPipeline.processInPlace(
                        context, copy, job.matrix, job.adjustments,
                        enhanceOverride = job.enhance,
                        corPro = job.corPro,
                        watermark = job.watermark,
                        fastPreview = fast,
                        shouldAbort = shouldAbort,
                        photoToken = job.photoToken,
                    )
                    copy to slot
                }
            } catch (e: CancellationException) {
                // Abort de passada velha não é erro; cancelamento do
                // próprio worker (troca de foto/saída) propaga.
                if (shouldAbort()) null else throw e
            } catch (e: OutOfMemoryError) {
                DiagnosticsLog.record(context, "F-PREVIEW-OOM")
                null
            } catch (e: IllegalStateException) {
                DiagnosticsLog.record(context, "F-PREVIEW-RECYCLED")
                null
            }
        }
        fun publish(job: PreviewJob, result: Pair<Bitmap, Int>?) {
            if (result == null) return
            if (job.generation != previewGeneration.get()) return
            previewDisplayedSlot.set(result.second)
            processedPreview = result.first
        }
        var job = previewJobs.receive()
        while (true) {
            if (job == null) {
                processedPreview = null
                job = previewJobs.receive()
                continue
            }
            val current = job
            publish(current, process(current, 720, fast = true))
            // Refinamento só com o dedo parado: job novo em 90 ms
            // cancela o refinamento e volta pra interativa.
            val next = withTimeoutOrNull(90) { previewJobs.receive() }
            if (next != null) {
                job = next
                continue
            }
            val needsRefine =
                maxOf(current.source.width, current.source.height) > 720 ||
                    current.adjustments.grain > 0
            if (needsRefine &&
                current.generation == previewGeneration.get()
            ) {
                publish(
                    current,
                    process(current, previewDisplayCapPx, fast = false),
                )
            }
            job = previewJobs.receive()
        }
    }
    DisposableEffect(currentUri) {
        onDispose {
            // NÃO recicla aqui: uma passada pode estar usando o
            // buffer em outra thread, e o exibido pode estar num
            // quadro em desenho. Soltar as referências basta.
            previewBuffers.fill(null)
            previewGeneration.incrementAndGet()
        }
    }
    var exporting by remember { mutableStateOf(false) }
    // Toast de vidro (.toast do atual) no lugar do Snackbar.
    var toastMessage by remember { mutableStateOf<String?>(null) }
    var toastKey by remember { mutableStateOf(0) }
    fun showToast(message: String) {
        toastKey++
        toastMessage = message
    }
    val scope = rememberCoroutineScope()
    // Foto trocada pelo botão Foto é validada ANTES de virar a foto
    // atual (ver photoPicker): se a nova não abre, a atual e a
    // edição ficam intactas (rollback) e só um aviso aparece. A
    // foto já decodificada na validação é reaproveitada aqui.
    var preloadedPhoto by remember {
        mutableStateOf<Pair<String, LoadedPhoto>?>(null)
    }
    var photoSwapToken by remember { mutableIntStateOf(0) }

    LaunchedEffect(currentUri) {
        val preloaded = preloadedPhoto
            ?.takeIf { it.first == currentUriText }?.second
        if (preloaded != null) preloadedPhoto = null
        val loaded = preloaded ?: try {
            withContext(Dispatchers.IO) {
                PhotoLoader.load(context, currentUri)
            }
        } catch (e: CancellationException) {
            // Troca de foto/saída no meio da carga: não é erro de
            // abertura e não pode virar loadError da foto seguinte.
            throw e
        } catch (e: PhotoLoadException) {
            // Código F-* (ex.: F-HEIC-UNSUPPORTED) no Diagnóstico e na
            // tela, com a mensagem amigável no idioma do app.
            DiagnosticsLog.record(context, e.message ?: e.code)
            loadError = (if (e.code.startsWith("F-HEIC")) {
                strings.heicUnsupported
            } else {
                strings.openPhotoFailed
            }) + " (${e.code})"
            null
        } catch (e: OutOfMemoryError) {
            DiagnosticsLog.record(context, "F-DECODE-OOM")
            loadError = strings.openPhotoFailed + " (F-DECODE-OOM)"
            null
        } catch (e: Exception) {
            DiagnosticsLog.record(context, "F-DECODE-${e.javaClass.simpleName}")
            loadError = strings.openPhotoFailed
            null
        }
        if (loaded != null) {
            photo = loaded
            params = params.filledFrom(loaded.exif)
            // EXIF fixo padrão (Configurações › Moldura), como no
            // atual: sem "Priorizar", o fixo só preenche o campo que
            // a foto não tem; com Priorizar, sobrepõe o lido. A
            // mesma regra vale pra todos os campos, aparelho
            // incluído (antes ele sempre sobrepunha).
            if (appSettings.fixedExifEnabled && proActive) {
                fun mergeFixed(fixed: String, current: String): String =
                    when {
                        fixed.isBlank() -> current
                        appSettings.fixedExifPriority -> fixed
                        current.isBlank() -> fixed
                        else -> current
                    }
                params = params.copy(
                    device = mergeFixed(
                        appSettings.fixedDevice, params.device,
                    ),
                    focal = mergeFixed(appSettings.fixedFocal, params.focal),
                    aperture = mergeFixed(
                        appSettings.fixedAperture, params.aperture,
                    ),
                    shutter = mergeFixed(
                        appSettings.fixedShutter, params.shutter,
                    ),
                    iso = mergeFixed(appSettings.fixedIso, params.iso),
                )
            }
        }
    }

    // Importação de dados com o editor aberto (arquivo
    // compartilhado): recarrega o que vem das preferências sem
    // atropelar a edição — campos da foto nos Parâmetros ficam,
    // só assinatura/legenda/interruptores vêm do perfil importado.
    val importRevision = ImportRevision.value
    var seenImportRevision by remember { mutableIntStateOf(importRevision) }
    LaunchedEffect(importRevision) {
        if (importRevision != seenImportRevision) {
            seenImportRevision = importRevision
            logoChoice = LogoPreferences.load(context)
            watermark = WatermarkPreferences.load(context)
            val profile = ParamsPreferences.load(context)
            params = params.copy(
                signature = profile.signature,
                caption = profile.caption,
                showExif = profile.showExif,
                showDate = profile.showDate,
                showLocation = profile.showLocation,
                showAuthor = profile.showAuthor,
                removeGpsOnExport = profile.removeGpsOnExport,
            )
            appSettings = SettingsPreferences.load(context)
            exportFormat = appSettings.defaultFormat
        }
    }

    // Desfazer/refazer da folha (peUndo/peRedo do app atual): retratos do
    // estado de edição, com debounce pra arrastar slider virar um passo só.
    val editSnapshot = remember(
        selectedFrame.id, adjustments, selectedFilter.id, filterTones,
        watermark, corPro, crop, frameOptions,
    ) {
        EditSnapshot(
            frameId = selectedFrame.id,
            adjustments = adjustments,
            filterId = selectedFilter.id,
            filterTones = filterTones,
            watermark = watermark,
            corPro = corPro,
            crop = crop,
            frameOptions = frameOptions,
        )
    }
    // Linha de base já na pilha: editar dentro dos primeiros
    // 450ms não pode perder o estado inicial (antes só o retrato
    // editado entrava e o primeiro desfazer não tinha pra onde ir).
    var undoStack by remember(currentUri) {
        mutableStateOf(listOf(editSnapshot))
    }
    var redoStack by remember(currentUri) {
        mutableStateOf<List<EditSnapshot>>(emptyList())
    }
    // Snapshot que o desfazer/refazer está aplicando: o efeito de
    // histórico só ignora a mudança se ela for exatamente esse
    // snapshot. A flag booleana antiga ficava presa ligada quando
    // o snapshot aplicado era igual ao atual (efeito não relançava)
    // e engolia a próxima edição de verdade.
    var historyTarget by remember { mutableStateOf<EditSnapshot?>(null) }
    LaunchedEffect(editSnapshot) {
        if (editSnapshot == historyTarget) {
            historyTarget = null
            return@LaunchedEffect
        }
        historyTarget = null
        delay(450)
        if (undoStack.lastOrNull() != editSnapshot) {
            undoStack = (undoStack + editSnapshot).takeLast(50)
            redoStack = emptyList()
        }
    }
    fun applySnapshot(snapshot: EditSnapshot) {
        historyTarget = snapshot
        FrameCatalog.frames.firstOrNull { it.id == snapshot.frameId }
            ?.let { setSelectedFrame(it) }
        adjustments = snapshot.adjustments
        FilterCatalog.filters.firstOrNull { it.id == snapshot.filterId }
            ?.let { selectedFilter = it }
        filterTones = snapshot.filterTones
        updateWatermark(snapshot.watermark)
        corPro = snapshot.corPro
        crop = snapshot.crop
        updateFrameOptions(snapshot.frameOptions)
    }
    fun undo() {
        // Edição ainda no debounce (450ms) entra no histórico antes
        // de desfazer: senão o desfazer pulava ela e o refazer
        // restaurava o estado errado.
        val stack = if (editSnapshot != undoStack.lastOrNull()) {
            (undoStack + editSnapshot).takeLast(50)
        } else {
            undoStack
        }
        if (stack.size < 2) return
        val current = stack.last()
        val previous = stack[stack.size - 2]
        undoStack = stack.dropLast(1)
        redoStack = redoStack + current
        applySnapshot(previous)
    }
    fun redo() {
        // Edição nova ainda no debounce invalida o refazer, como
        // qualquer edição nova: empilha ela e limpa o redo.
        if (editSnapshot != undoStack.lastOrNull()) {
            undoStack = (undoStack + editSnapshot).takeLast(50)
            redoStack = emptyList()
            return
        }
        val next = redoStack.lastOrNull() ?: return
        redoStack = redoStack.dropLast(1)
        undoStack = undoStack + next
        applySnapshot(next)
    }
    // Redefinir da folha (peResetEdits): zera as edições, mantém
    // moldura, logo e parâmetros.
    fun resetEdits() {
        adjustments = Adjustments.Identity
        selectedFilter = FilterCatalog.original
        filterTones = emptyMap()
        corPro = CorProState.Default
        corProResetEpoch++
        CorProPreferences.clear(context)
        // Redefinir também limpa o estado de edição persistido
        // (o salvamento com debounce gravaria o padrão e apagaria
        // a chave do mesmo jeito; limpar já é imediato).
        EditStatePreferences.clear(context)
        crop = CropState()
        // Como lá: Redefinir volta o texto das capas ao padrão.
        updateFrameOptions(
            frameOptions.copy(
                coverText = com.flavio.exifframe.nativeapp.data.frame.DefaultCoverText,
            ),
        )
    }
    // Alterações não salvas (.lf-unsaved do atual): linha de base ao
    // abrir a foto e depois de salvar; qualquer edição depois disso
    // pede confirmação ao sair.
    var savedKey by remember(currentUri) { mutableStateOf<String?>(null) }
    // Hash, não toString: a máscara do pincel tem até 2000 pontos e
    // viraria uma string gigante a cada quadro do arraste.
    val dirtyKey = remember(editSnapshot, params, logoChoice) {
        "${editSnapshot.hashCode()}|${params.hashCode()}|" +
            "${logoChoice.hashCode()}"
    }
    LaunchedEffect(photo) {
        if (photo != null && savedKey == null) savedKey = dirtyKey
    }
    val isDirty = savedKey != null && savedKey != dirtyKey
    // Modal "Remover Cor Pro e exportar": Cor Pro ativa sem Pro não
    // cai direto no paywall — a pessoa pode tirar os ajustes e
    // exportar agora (decisão registrada do app atual).
    var showRemoveCorPro by remember { mutableStateOf(false) }
    var showSaveSheet by remember { mutableStateOf(false) }
    // Antecipação do Salvar: o botão encolhe um fio (0,97) antes
    // do progresso assumir — o toque "prepara" a ação.
    val saveAnticipation = remember { Animatable(1f) }
    // Fluxo Salvar (v0.62): renderização com progresso e tela de
    // sucesso própria. Compartilhar mantém o fluxo anterior
    // (folha + seletor do sistema + toast), sem tela intermediária.
    var saveRenderActive by remember { mutableStateOf(false) }
    var saveSuccess by remember {
        mutableStateOf<Pair<ExportResult, ExportFormat>?>(null)
    }
    var showOverflow by remember { mutableStateOf(false) }
    var pendingShareAfter by remember { mutableStateOf(false) }
    // Última exportação desta foto, pra compartilhar de novo sem
    // gerar arquivo duplicado na galeria (mesma chave = mesmo estado).
    var lastExport by remember(currentUri) {
        mutableStateOf<Pair<String, ExportResult>?>(null)
    }
    fun handleBack() {
        // Exportando: voltar fica bloqueado até terminar (sair no
        // meio deixava o arquivo órfão e o estado inconsistente).
        if (exporting) return
        when {
            saveSuccess != null -> saveSuccess = null
            showOverflow -> showOverflow = false
            showSaveSheet -> showSaveSheet = false
            showRemoveCorPro -> showRemoveCorPro = false
            showHelp -> showHelp = false
            showFullscreen -> showFullscreen = false
            showUnsaved -> showUnsaved = false
            sheetExpanded -> sheetExpanded = false
            isDirty -> showUnsaved = true
            else -> onBack()
        }
    }
    BackHandler { handleBack() }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        // Trocar de foto durante a exportação é bloqueado: o arquivo
        // em andamento é da foto atual (snapshot já capturado).
        if (uri == null || exporting) return@rememberLauncherForActivityResult
        if (uri.toString() == currentUriText) return@rememberLauncherForActivityResult
        // Valida a foto nova antes de trocar: foto que não abre
        // (HEIC sem codec, arquivo corrompido, OOM) não derruba a
        // foto atual nem a edição — aviso e segue como estava.
        // Token: escolher outra foto no meio invalida a validação
        // anterior (só a última escolha vale).
        val token = ++photoSwapToken
        scope.launch {
            try {
                val loaded = withContext(Dispatchers.IO) {
                    PhotoLoader.load(context, uri)
                }
                if (token != photoSwapToken || exporting) return@launch
                preloadedPhoto = uri.toString() to loaded
                currentUriText = uri.toString()
            } catch (e: CancellationException) {
                throw e
            } catch (e: PhotoLoadException) {
                DiagnosticsLog.record(context, e.message ?: e.code)
                if (token == photoSwapToken) {
                    showToast(
                        (if (e.code.startsWith("F-HEIC")) {
                            strings.heicUnsupported
                        } else {
                            strings.openPhotoFailed
                        }) + " (${e.code})",
                    )
                }
            } catch (e: OutOfMemoryError) {
                DiagnosticsLog.record(context, "F-DECODE-OOM")
                if (token == photoSwapToken) {
                    showToast(strings.openPhotoFailed + " (F-DECODE-OOM)")
                }
            } catch (e: Exception) {
                DiagnosticsLog.record(
                    context, "F-DECODE-${e.javaClass.simpleName}",
                )
                if (token == photoSwapToken) {
                    showToast(strings.openPhotoFailed)
                }
            }
        }
    }

    fun runExport(shareAfter: Boolean) {
        val loaded = photo ?: return
        if (exporting) return
        // Travas Pro na exportação (a prévia é livre, como no app
        // atual): moldura VIP/Cover só exporta com o Pro — sem ele,
        // abre o paywall com o motivo. Cor Pro ativa sem Pro abre o
        // modal com a saída "Remover Cor Pro e exportar".
        if (!proActive && selectedFrame.isVip) {
            onRequestPro(strings.lockedFrameNote)
            return
        }
        if (!proActive && corPro.isActive) {
            pendingShareAfter = shareAfter
            showRemoveCorPro = true
            return
        }
        // Snapshot imutável capturado no clique: mudar controles,
        // moldura ou parâmetros durante a exportação não altera o
        // arquivo, e o savedKey marcado é o DESTE estado — edição
        // feita durante a exportação continua "não salva".
        val request = ExportRequest(
            photoUri = currentUri,
            frame = selectedFrame,
            exif = effectiveExif ?: loaded.exif,
            colorMatrix = combinedMatrix.copyOf(),
            format = exportFormat,
            logo = logoChoice,
            crop = crop,
            corPro = corPro,
            jpgQuality = appSettings.jpgQuality,
            adjustments = adjustments,
            watermark = watermark,
            removeGps = params.removeGpsOnExport,
            frameOptions = frameOptions,
            dirtyKey = dirtyKey,
            shareAfter = shareAfter,
        )
        val exportKey = "${request.dirtyKey}|${request.format}|" +
            "${request.jpgQuality}|${request.photoUri}"
        // Compartilhar o mesmo estado de novo reusa o arquivo já
        // exportado, sem duplicar na galeria.
        val reusable = lastExport?.takeIf { it.first == exportKey }?.second
        if (shareAfter && reusable != null) {
            Exporter.share(context, reusable, request.format, strings.share)
            return
        }
        if (!shareAfter && reusable != null) {
            // Mesmo estado já salvo: mostra o sucesso sem duplicar
            // o arquivo na galeria nem contar exportação de novo.
            showSaveSheet = false
            saveSuccess = reusable to request.format
            return
        }
        exporting = true
        if (!shareAfter) {
            saveRenderActive = true
            showSaveSheet = false
        }
        scope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    Exporter.export(
                        context, request.photoUri, request.frame,
                        request.exif, request.colorMatrix, request.format,
                        request.logo, request.crop, request.corPro,
                        jpgQuality = request.jpgQuality,
                        adjustments = request.adjustments,
                        watermark = request.watermark,
                        removeGps = request.removeGps,
                        frameOptions = request.frameOptions,
                    )
                }
                val exifNote = when {
                    request.format == ExportFormat.JPG &&
                        result.exifCopied -> strings.exifPreserved
                    request.format == ExportFormat.JPG ->
                        strings.exifNotCopied
                    else -> ""
                }
                savedKey = request.dirtyKey
                lastExport = exportKey to result
                // Estatísticas locais + avaliação na Play (com freio
                // próprio, só instalação da Play).
                com.flavio.exifframe.nativeapp.data.stats.EditingStats
                    .recordExport(context)
                (context as? android.app.Activity)?.let { act ->
                    com.flavio.exifframe.nativeapp.data.review.InAppReview
                        .maybeAskAfterExport(act)
                }
                if (request.shareAfter) {
                    Exporter.share(
                        context, result, request.format, strings.share,
                    )
                    showToast(
                        strings.savedMessage(
                            result.width, result.height, exifNote,
                        ),
                    )
                } else {
                    saveSuccess = result to request.format
                }
            } catch (e: OutOfMemoryError) {
                DiagnosticsLog.record(context, "E-EXPORT-OOM")
                showToast(strings.exportFailed + " (E-EXPORT-OOM)")
            } catch (e: ExportException) {
                // Mensagem no idioma do app + código de diagnóstico;
                // a mensagem interna (PT) fica só no Diagnóstico.
                DiagnosticsLog.record(context, e.code)
                showToast(strings.exportFailed + " (${e.code})")
            } catch (e: Exception) {
                val code = "E-EXPORT-${e.javaClass.simpleName}"
                DiagnosticsLog.record(context, code)
                showToast(strings.exportFailed + " ($code)")
            } finally {
                exporting = false
                saveRenderActive = false
            }
        }
    }

    // Bitmap/filtro da prévia: processado por pixel quando Cor Pro,
    // Realçar ou marca d'água estão ativos; senão ColorFilter direto.
    fun previewBitmap(loaded: LoadedPhoto): Bitmap =
        if (compareOriginal) {
            croppedBitmap ?: loaded.bitmap
        } else if (needsPixelPass) {
            processedPreview ?: croppedBitmap ?: loaded.bitmap
        } else {
            croppedBitmap ?: loaded.bitmap
        }
    fun previewFilter(): ColorFilter? =
        if (compareOriginal) {
            null
        } else if (needsPixelPass && processedPreview != null) {
            null
        } else {
            photoColorFilter
        }

    // Mini-prévia da folha de cor v86: espelha a prévia emoldurada
    // atual (com a cor ao vivo) em 104×70 com recorte cover, como o
    // paintMini do web espelha o #peCanvas.
    val colorMiniPreview: @Composable () -> Unit = {
        val loaded = photo
        if (loaded != null) {
            Box(
                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Box(modifier = Modifier.requiredSize(208.dp, 140.dp)) {
                    CompositionLocalProvider(
                        LocalFrameOptions provides frameOptions,
                    ) {
                        CompositionLocalProvider(
                            LocalTextStyle provides TextStyle(
                                fontFamily = exifFontFamily(null),
                                fontStyle = exifFontStyle(),
                                textDecoration = exifTextDecoration(),
                            ),
                        ) {
                            FramedPreview(
                                loaded, selectedFrame,
                                previewFilter(),
                                logoChoice,
                                photoBitmap = previewBitmap(loaded),
                                exif = effectiveExif ?: loaded.exif,
                            )
                        }
                    }
                }
            }
        }
    }

    // Vidro translúcido sem desfoque (v0.42): barra de ações,
    // folha, toast, dica e botões do topo são overlays sobre a
    // prévia. A folha é overlay embaixo, como a .lf-sheet
    // position:fixed de lá.
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        // --lf-sheet-h: min(352px, 57dvh); expandida min(80dvh, 680px).
        val sheetHeight = minOf(430.dp, maxHeight * 0.48f)
        val expandedSheetHeight = minOf(680.dp, maxHeight * 0.80f)
        val animatedSheetHeight = animateDpAsState(
            targetValue = if (sheetExpanded) {
                expandedSheetHeight
            } else {
                sheetHeight
            },
            animationSpec = com.flavio.exifframe.nativeapp.ui.theme.motionSpec(spring(dampingRatio = 0.85f, stiffness = 300f)),
            label = "sheetHeight",
        )
        // Espaço reservado da barra de ações nos valores do web:
        // margin-top 10 + pílula 68 + padding-bottom 28 do
        // #view-editor (+ inset de navegação). Antes 92 centrado
        // deixava respiro maior entre foto e pílula.
        val actionBarSpace = 0.dp
        // .sheet-open .workspace{padding-bottom:calc(var(--lf-sheet-h)
        // - 84px)}: a prévia encolhe pra área visível acima da folha
        // (~44-48% da tela) e a folha sobrepõe o resto; expandida, a
        // folha sobrepõe a prévia sem empurrá-la.
        val previewBottomSpacer = animateDpAsState(
            targetValue = if (sheetOpen) sheetHeight else 0.dp,
            animationSpec = com.flavio.exifframe.nativeapp.ui.theme.motionSpec(tween(280, easing = LenzEaseInOut)),
            label = "previewBottomSpacer",
        )
    // #view-editor.active: máx. 600 (640 em tela ≥700), centrado;
    // a folha (.lf-sheet) é fixed à parte, máx. 680 (abaixo).
    Column(
        modifier = Modifier
            .align(Alignment.TopCenter)
            .webLayoutWidth()
            .fillMaxSize(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
        // Topo mínimo do editor novo (prévia aprovada): X, trocar
        // foto, ajuda, formato e Salvar laranja. Nome da moldura
        // discreto ao lado do X.
        Row(
            modifier = Modifier.fillMaxWidth().padding(
                start = 12.dp, end = 12.dp,
                top = com.flavio.exifframe.nativeapp.ui.theme.statusBarTopPadding() + 6.dp,
                bottom = 8.dp,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier.size(44.dp)
                    .semantics { contentDescription = auditStrings(language).back }
                    .clickable { handleBack() },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier.pressSpring(0.86f).size(38.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.09f))
                        .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) { Text("✕", fontSize = 15.sp, color = Color.White) }
            }
            Column(modifier = Modifier.weight(1f)) {
                val frameName = frameDisplayName(selectedFrame, language)
                Text(
                    frameName,
                    // Nome inteiro sempre: fonte encolhe em nomes
                    // longos (Live Moment, Painel Detalhado) em vez
                    // de truncar com reticências.
                    fontSize = when {
                        frameName.length > 18 -> 11.5.sp
                        frameName.length > 13 -> 12.5.sp
                        else -> 14.sp
                    },
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White, maxLines = 1, softWrap = false,
                )
                Text(
                    categoryName(selectedFrame.category, language),
                    fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold,
                    color = LenzTextSecondary, maxLines = 1,
                )
            }
            // Overflow discreto: trocar foto + ajuda fora do topo,
            // nome da moldura/categoria inteiro.
            Box {
                Box(
                    modifier = Modifier.size(40.dp)
                        .semantics { contentDescription = strings.helpButtonDesc }
                        .clickable { showOverflow = !showOverflow },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier.pressSpring(0.86f).size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.09f))
                            .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("⋯", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
            Box(
                modifier = Modifier.pressSpring(0.92f, enabled = photo != null && !exporting)
                    .height(40.dp).clip(RoundedCornerShape(50))
                    .background(if (photo != null && !exporting) LenzOrange else LenzSurfaceVariant)
                    .clickable(enabled = photo != null && !exporting) {
                        showSaveSheet = true
                    }
                    .padding(horizontal = 18.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (exporting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = Color(0xFF171A1D), strokeWidth = 2.dp,
                    )
                } else {
                    Text(
                        strings.save, fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF171A1D), maxLines = 1,
                    )
                }
            }
        }

        // Prévia GRANDE, como no app atual: enche a largura e a altura
        // que sobra (com a folha fechada, ~60% da tela), cantos
        // arredondados. Com a folha aberta a área visível fica acima
        // dela (previewBottomSpacer), igual ao padding-bottom de lá.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 0.dp),
            // Levemente abaixo do centro: foto limitada pela
            // largura sobrava respiro maior embaixo (feedback
            // Flavio); viés 0,12 equilibra topo/base como o web.
            contentAlignment = Alignment.Center,
        ) {
            val loaded = photo
            val rotated = rotatedBitmap
            when {
                loaded != null && sheetOpen && effectiveTab == EditorTab.CROP &&
                    rotated != null -> CropPreview(
                    rotatedBitmap = rotated,
                    photoAspect = loaded.bitmap.width.toFloat() / loaded.bitmap.height.toFloat(),
                    crop = crop,
                    colorFilter = photoColorFilter,
                    onCropChange = { crop = it },
                )
                loaded != null -> Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(0.dp))
                        .then(
                            // Com gesto de ferramenta ativo (Desfoque
                            // Radial/Pincel ou arraste do Gradiente) o
                            // toque na prévia é da ferramenta, não abre
                            // a tela cheia — como no palco do atual.
                            if (fxGestureActive(
                                    sheetOpen, effectiveTab,
                                    selectedAdjustment, adjustments,
                                )
                            ) {
                                Modifier
                            } else {
                                Modifier.clickable { showFullscreen = true }
                            },
                        ),
                ) {
                    CompositionLocalProvider(
                        LocalFrameOptions provides frameOptions,
                    ) {
                        // Fonte/itálico/sublinhado do EXIF pros textos
                        // sem família própria da moldura.
                        CompositionLocalProvider(
                            LocalTextStyle provides TextStyle(
                                fontFamily = exifFontFamily(null),
                                fontStyle = exifFontStyle(),
                                textDecoration = exifTextDecoration(),
                            ),
                        ) {
                            FramedPreview(
                                loaded, selectedFrame,
                                previewFilter(),
                                logoChoice,
                                photoBitmap = previewBitmap(loaded),
                                exif = effectiveExif ?: loaded.exif,
                                vipLocked = selectedFrame.isVip && !proActive,
                                onVipLockedClick = {
                                    onRequestPro(strings.lockedFrameNote)
                                },
                                contentDescription =
                                    frameDisplayName(selectedFrame, language) +
                                        ", " + categoryName(
                                            selectedFrame.category, language,
                                        ),
                            )
                        }
                    }
                    // Overlay + gesto da ferramenta sobre a prévia
                    // (círculo radial, máscara do pincel, linha do
                    // gradiente), como o peFxCanvas do atual. As
                    // coordenadas normalizadas do efeito valem sobre
                    // a FOTO; a moldura expõe o retângulo dela no
                    // cartão (photoRectInCard) e o overlay converte
                    // gesto/desenho entre cartão e foto, então em
                    // moldura com faixa o círculo/máscara/linha caem
                    // sobre a foto, não sobre o cartão inteiro. O
                    // aspecto é o do bitmap emoldurado (recortado),
                    // o mesmo que dimensiona a prévia.
                    if (fxGestureActive(
                            sheetOpen, effectiveTab,
                            selectedAdjustment, adjustments,
                        )
                    ) {
                        FxPreviewOverlay(
                            adjustments = adjustments,
                            selected = selectedAdjustment,
                            brushErase = brushErase,
                            frame = selectedFrame,
                            photoAspect = previewBitmap(loaded).let {
                                it.width.toFloat() / it.height.toFloat()
                            },
                            frameOptions = frameOptions,
                            exif = effectiveExif ?: loaded.exif,
                            logoChoice = logoChoice,
                            onAdjustmentsChange = { adjustments = it },
                        )
                    }
                    // Curvas sobre a foto (estilo Lightroom): gráfico
                    // translúcido + histograma, arrastar vendo ao vivo.
                    if (effectiveTab == EditorTab.PRO && corProSubTab == 1) {
                        Box(
                            modifier = Modifier.matchParentSize()
                                .padding(horizontal = 28.dp, vertical = 18.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier.fillMaxWidth()
                                    .aspectRatio(1f)
                                    .then(
                                        if (proActive) Modifier
                                        else Modifier.clickable {
                                            onRequestPro(strings.corProLockedNote)
                                        },
                                    ),
                            ) {
                                CurveEditor(
                                    points = corPro.curves.pointsOf(curveChannel),
                                    channelColor = Color(curveChannel.colorArgb),
                                    photoBitmap = croppedBitmap,
                                    onPointsChange = { newPoints ->
                                        if (proActive) {
                                            corPro = corPro.copy(
                                                curves = corPro.curves.with(
                                                    curveChannel, newPoints,
                                                ),
                                            )
                                        }
                                    },
                                    overlay = true,
                                )
                            }
                        }
                    }
                    // Nome do filtro no centro, some sozinho.
                    val flash = filterFlash
                    if (flash != null) {
                        androidx.compose.runtime.key(flash.second) {
                            var flashVisible by remember { mutableStateOf(true) }
                            LaunchedEffect(Unit) {
                                delay(900)
                                flashVisible = false
                            }
                            val flashAlpha by animateFloatAsState(
                                targetValue = if (flashVisible) 1f else 0f,
                                animationSpec = tween(280, easing = LenzEaseOut),
                                label = "filterFlash",
                            )
                            if (flashAlpha > 0f) {
                                Box(
                                    modifier = Modifier.matchParentSize(),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        flash.first,
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White.copy(alpha = flashAlpha),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color.Black.copy(alpha = 0.35f * flashAlpha))
                                            .padding(horizontal = 18.dp, vertical = 8.dp),
                                    )
                                }
                            }
                        }
                    }
                }
                loadError != null -> Text(loadError!!, color = Color.White)
                else -> Text(strings.openingPhoto, color = LenzTextSecondary)
            }
        }
        // Respiro que a folha ocupa ao abrir (ver previewBottomSpacer):
        // a prévia fica grande na área visível acima da folha.
        // Altura lida na fase de layout: animar a folha não
        // recompõe a coluna da prévia a cada quadro.
        Spacer(
            Modifier.layout { measurable, constraints ->
                val h = previewBottomSpacer.value.roundToPx()
                val placeable = measurable.measure(
                    constraints.copy(minHeight = h, maxHeight = h),
                )
                layout(placeable.width, h) { placeable.place(0, 0) }
            },
        )
        }

    }

    // Botões de vidro do topo (.lf-glass-btn, 42dp; véu escuro
    // no piso .62, sem desfoque desde a v0.42).
    // Véu da barra de status também no editor (body::before).
    StatusBarVeil(
        modifier = Modifier.align(Alignment.TopCenter),
    )
    // .tap-hint: pílula de vidro centrada sobre a foto
    // (rgba(28,28,30,.82), sem desfoque), some sozinha; com a
    // folha aberta não aparece (CSS de lá). Centrada na área da
    // prévia.
    val tapHintAlpha by animateFloatAsState(
        targetValue = if (photo != null && showTapHint && !sheetOpen) {
            1f
        } else {
            0f
        },
        animationSpec = com.flavio.exifframe.nativeapp.ui.theme.motionSpec(tween(240, easing = LenzEaseInOut)),
        label = "tapHint",
    )
    if (tapHintAlpha > 0f) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 58.dp, bottom = actionBarSpace),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 320.dp)
                    .graphicsLayer { alpha = tapHintAlpha }
                    .glassShadow(RoundedCornerShape(14.dp), elevation = 14.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .glassSurface(tint = Color(0xD123272B))
                    .liquidGlass(cornerRadius = 14.dp, intensity = 0.8f)
                    .glassBorder(RoundedCornerShape(14.dp), alpha = 0.12f)
                    .padding(horizontal = 22.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    roundCStrings(language).tapFullscreen,
                    fontSize = 15.sp,
                    color = Color(0xFFF5F2EE),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    lineHeight = 22.sp,
                )
            }
        }
    }

    // .lf-sheet: folha de vidro escuro sobreposta embaixo
    // (rgba(22,22,26,.94), sem desfoque, raio 30 no topo),
    // altura min(352px, 57dvh); arrastar o grabber expande pra
    // min(80dvh, 680px) (.expanded), como no app atual. A prévia
    // continua atrás dela (expandida sobrepõe a prévia).
    val reducedMotion = LocalReducedMotion.current
    AnimatedVisibility(
        visible = sheetOpen,
        modifier = Modifier.align(Alignment.BottomCenter),
        enter = if (reducedMotion) {
            androidx.compose.animation.EnterTransition.None
        } else {
            slideInVertically(tween(280, easing = LenzEaseOut)) { it } + fadeIn(tween(200))
        },
        exit = if (reducedMotion) {
            androidx.compose.animation.ExitTransition.None
        } else {
            slideOutVertically(tween(220, easing = LenzEaseIn)) { it } + fadeOut(tween(160))
        },
    ) {
            Column(
                modifier = Modifier
                    // .lf-sheet: max-width 680px, centrada em tela larga.
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
                    .layout { measurable, constraints ->
                        val h = animatedSheetHeight.value.roundToPx()
                        val placeable = measurable.measure(
                            constraints.copy(minHeight = h, maxHeight = h),
                        )
                        layout(placeable.width, h) {
                            placeable.place(0, 0)
                        }
                    }
                    .glassShadow(
                        RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
                        elevation = 24.dp,
                    )
                    .clip(RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                    .glassSurface(tint = Color(0xF016161A))
                    // Reflexo só na borda superior da folha.
                    .liquidGlass(
                        cornerRadius = 30.dp,
                        intensity = 0.7f,
                        topOnly = true,
                    )
                    .glassBorder(
                        RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
                        alpha = 0.14f, // borda topo branco 14% do CSS
                    )
                    // CSS final: padding-top 20 com grabber absoluto;
                    // aqui 4 + grabber 16 em fluxo = mesma geometria
                    // (ferramentas começam em 20, abas em 66).
                    // CSS: padding 6/14/calc(12 + safe-area-inset-bottom);
                    // teclado aberto, vale o maior entre IME e nav
                    // (union, sem somar os dois).
                    .padding(top = 4.dp, bottom = 12.dp)
                    .windowInsetsPadding(
                        WindowInsets.ime.union(WindowInsets.navigationBars)
                            .only(WindowInsetsSides.Bottom),
                    ),
            ) {
                // .lf-grabber: 40×5 branco 30% centrado; arrastar
                // pra cima expande a folha, pra baixo recolhe/fecha.
                var grabDrag by remember { mutableStateOf(0f) }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(16.dp)
                        .pointerInput(sheetExpanded) {
                            detectVerticalDragGestures(
                                onDragStart = { grabDrag = 0f },
                                onVerticalDrag = { change, dragAmount ->
                                    change.consume()
                                    grabDrag += dragAmount
                                },
                                onDragEnd = {
                                    when {
                                        grabDrag < -60f -> sheetExpanded = true
                                        grabDrag > 60f ->
                                            sheetExpanded = false
                                    }
                                    grabDrag = 0f
                                },
                            )
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        Modifier.size(width = 40.dp, height = 5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.3f)),
                    )
                }
                // .lf-sheet-tools: desfazer/refazer, Redefinir e
                // comparar (antes/depois) encostado na direita.
                // Compartilhar saiu daqui: só na folha Salvar.
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .padding(start = 14.dp, end = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp), // .lf-sheet-tools gap 5 final
                ) {
                    SheetToolButton(
                        "undo",
                        enabled = undoStack.size >= 2 ||
                            (undoStack.size == 1 &&
                                editSnapshot != undoStack.last()),
                    ) { undo() }
                    SheetToolButton("redo", enabled = redoStack.isNotEmpty()) { redo() }
                    // Flexível com reticências: "Réinitialiser"/
                    // "Restablecer" + formato longo não podem empurrar
                    // compartilhar/fechar pra fora da folha.
                    Box(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .height(38.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.08f))
                            .semantics { contentDescription = strings.reset }
                            .clickable { resetEdits() }
                            .padding(horizontal = 10.dp), // reset só ícone: sem truncar
                        contentAlignment = Alignment.Center,
                    ) {
                        EditorIcon("reset", Color.White, Modifier.size(17.dp))
                    }
                    Spacer(Modifier.weight(1f))
                    // Comparar: segurar mostra a foto sem
                    // filtro/ajustes/Cor Pro (prévia da referência).
                    Box(
                        modifier = Modifier.size(width = 36.dp, height = 44.dp)
                            .semantics { contentDescription = strings.enhanceCompare }
                            .pointerInput(Unit) {
                                detectTapGestures(onPress = {
                                    compareOriginal = true
                                    try {
                                        tryAwaitRelease()
                                    } finally {
                                        // Cancelamento (troca de aba/foto,
                                        // gesto roubado) também libera:
                                        // sem isto o comparar ficava preso
                                        // e a prévia mostrava o original
                                        // enquanto a exportação saía editada.
                                        compareOriginal = false
                                    }
                                })
                            },
                        // Círculo encostado na borda direita (toque
                        // de 44dp mantido, sem vão sobrando).
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        Box(
                            modifier = Modifier.size(36.dp).clip(CircleShape)
                                .background(
                                    if (compareOriginal) LenzOrange
                                    else Color.White.copy(alpha = 0.08f),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            EditorIcon(
                                "compare",
                                if (compareOriginal) Color(0xFF171A1D) else Color.White,
                                Modifier.size(18.dp),
                            )
                        }
                    }
                }

                Spacer(Modifier.height(2.dp))

                CompositionLocalProvider(
                    LocalFrameOptions provides frameOptions,
                ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .rubberBand()
                        .verticalScroll(androidx.compose.runtime.remember(effectiveTab) { androidx.compose.foundation.ScrollState(0) }),
                ) {
                  // Column (não Box): cada aba emite vários filhos
                  // irmãos esperando empilhamento vertical; Box os
                  // sobrepunha (bug visual v0.26).
                  Column(
                      modifier = Modifier
                          .fillMaxWidth()
                          .panelIn(effectiveTab),
                  ) {
                    when (effectiveTab) {
                        EditorTab.FRAME -> FrameOptionsTabContent(
                            strings = strings,
                            frameId = selectedFrame.id,
                            options = frameOptions,
                            location = params.location,
                            onOptionsChange = { updateFrameOptions(it) },
                            onLocationChange = {
                                updateParams(params.copy(location = it))
                            },
                        )
                        EditorTab.ADJUST -> AdjustmentsTabContent(
                            strings = strings,
                            language = language,
                            adjustments = adjustments,
                            selected = selectedAdjustment,
                            onSelectedChange = { selectedAdjustment = it },
                            onAdjustmentsChange = { adjustments = it },
                            onReset = { adjustments = Adjustments.Identity },
                            onEnhanceComparing = { enhanceComparing = it },
                            brushErase = brushErase,
                            onBrushEraseChange = { brushErase = it },
                            onToast = { showToast(it) },
                        )
                        EditorTab.FILTERS -> FiltersTabContent(
                            strings = strings,
                            language = language,
                            photoBitmap = croppedBitmap,
                            selectedFilter = selectedFilter,
                            tones = filterTones,
                            onFilterSelected = {
                                selectedFilter = it
                                filterFlash = filterDisplayName(
                                    it.id, it.displayName, language,
                                ) to ((filterFlash?.second ?: 0) + 1)
                            },
                            onToneChange = { id, tone ->
                                updateFilterTone(id, tone)
                            },
                        )
                        EditorTab.PRO -> {
                            // Cor Pro sem o Pro, como no app atual
                            // (.lf-pro-locked + guarda na seção): a
                            // prévia fica liberada pra ver — sub-abas,
                            // conteúdo e Redefinir a 55% — e qualquer
                            // toque num controle abre o paywall sem
                            // alterar nada. As sub-abas continuam
                            // tocáveis pra navegar entre as ferramentas
                            // (a guarda de lá isenta .lf-pro-tabs); a
                            // trava de exportação segue em runExport.
                            val proLocked = !proActive
                            if (proLocked) {
                                Text(
                                    strings.corProTools,
                                    fontSize = 12.sp,
                                    color = LenzTextSecondary,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp),
                                )
                                Spacer(Modifier.height(8.dp))
                            }
                            // Geometria do topo da CorProTabContent:
                            // cabeçalho (linha de 24sp; 30 com o selo
                            // "ativo", que tem padding vertical) +
                            // Spacer 8 + sub-abas de 36. O véu de
                            // 55% começa no meio do Spacer (cabeçalho
                            // fica opaco, como lá) e a guarda de
                            // toque começa abaixo das sub-abas.
                            val fontScale = LocalDensity.current.fontScale
                            val proHeaderDp =
                                (if (corPro.isActive) 30f else 24f) * fontScale
                            val proDimTopPx = with(LocalDensity.current) {
                                (proHeaderDp + 4f).dp.toPx()
                            }
                            Box {
                                Column(
                                    modifier = if (proLocked) {
                                        Modifier.lockedProDim(proDimTopPx)
                                    } else {
                                        Modifier
                                    },
                                ) {
                                    CorProTabContent(
                                        strings = strings,
                                        language = language,
                                        state = corPro,
                                        onStateChange = { corPro = it },
                                        photoBitmap = croppedBitmap,
                                        combinedMatrix = combinedMatrix,
                                        onPresetGrain = { grain ->
                                            adjustments =
                                                adjustments.copy(grain = grain)
                                        },
                                        resetEpoch = corProResetEpoch,
                                        miniPreview = colorMiniPreview,
                                        subTab = corProSubTab,
                                        onSubTabChange = { corProSubTab = it },
                                        curveChannel = curveChannel,
                                        onCurveChannelChange = { curveChannel = it },
                                        curvesOnPhoto = true,
                                    )
                                }
                                if (proLocked) {
                                    // Guarda de toque sobre conteúdo e
                                    // Redefinir: consome o toque (os
                                    // controles embaixo não recebem) e
                                    // abre o paywall; arrastar continua
                                    // rolando a folha, como lá.
                                    Box(
                                        modifier = Modifier
                                            .matchParentSize()
                                            .padding(
                                                top = (proHeaderDp + 8f + 36f).dp,
                                            )
                                            .semantics {
                                                contentDescription =
                                                    strings.corProLockedNote
                                            }
                                            .clickable(
                                                interactionSource = remember {
                                                    androidx.compose.foundation.interaction.MutableInteractionSource()
                                                },
                                                indication = null,
                                            ) {
                                                onRequestPro(
                                                    strings.corProLockedNote,
                                                )
                                            },
                                    )
                                }
                            }
                        }
                        EditorTab.SIGNATURE -> SignatureTabContent(
                            strings = strings,
                            language = language,
                            params = params,
                            onParamsChange = { updateParams(it) },
                            watermark = watermark,
                            onWatermarkChange = { updateWatermark(it) },
                            miniPreview = colorMiniPreview,
                        )
                        EditorTab.LOGO -> LogoTabContent(
                            strings = strings,
                            language = language,
                            choice = logoChoice,
                            onChoiceChange = { updateLogo(it) },
                        )
                        EditorTab.PARAMS -> ParamsTabContent(
                            strings = strings,
                            language = language,
                            params = params,
                            originalExif = photo?.exif,
                            onParamsChange = { updateParams(it) },
                        )
                        EditorTab.FRAMES -> MoldurasTabContent(
                            strings = strings,
                            language = language,
                            selectedFrame = selectedFrame,
                            onFrameSelected = { setSelectedFrame(it) },
                            photoBitmap = croppedBitmap,
                            exif = effectiveExif ?: photo?.exif,
                            logoChoice = logoChoice,
                            onOpenFrameOptions = {
                                setSelectedTab(EditorTab.FRAME)
                            },
                        )
                        EditorTab.CROP -> CropTabContent(
                            strings = strings,
                            language = language,
                            crop = crop,
                            photoAspect = photo?.let {
                                it.bitmap.width.toFloat() / it.bitmap.height.toFloat()
                            } ?: 1f,
                            onCropChange = { crop = it },
                            onCentered = {
                                showToast(roundCStrings(language).cropCentered)
                            },
                        )
                    }
                  }
                    Spacer(Modifier.height(16.dp))
                }
                }
                // Barra inferior ícone+rótulo (editor novo).
                EditorTabsRow(
                    strings = strings,
                    selectedTab = effectiveTab,
                    hideLogoParams = isCoverFrame,
                    onTabSelected = { setSelectedTab(it) },
                )
            }
    }

    // Tela cheia (.fs-modal): toque na foto abre, ✕ ou toque fecha.
    val loadedPhoto = photo
    if (showFullscreen && loadedPhoto != null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .clickable { showFullscreen = false }
                .padding(12.dp),
            contentAlignment = Alignment.Center,
        ) {
            CompositionLocalProvider(LocalFrameOptions provides frameOptions) {
                FramedPreview(
                    loadedPhoto, selectedFrame,
                    previewFilter(),
                    logoChoice,
                    photoBitmap = previewBitmap(loadedPhoto),
                    exif = effectiveExif ?: loadedPhoto.exif,
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(48.dp)
                    .semantics { contentDescription = strings.close }
                    .clickable { showFullscreen = false },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("✕", fontSize = 16.sp, color = Color.White)
                }
            }
        }
    }


    // Overflow moderno (v0.46): painel de vidro arredondado com
    // ícone+rótulo — nada de menu Material antigo.
    AnimatedVisibility(
        visible = showOverflow,
        enter = if (reducedMotion) {
            androidx.compose.animation.EnterTransition.None
        } else fadeIn(tween(180)) + scaleIn(
            tween(260, easing = LenzEaseOut),
            initialScale = 0.92f,
            transformOrigin =
                androidx.compose.ui.graphics.TransformOrigin(1f, 0f),
        ),
        exit = if (reducedMotion) {
            androidx.compose.animation.ExitTransition.None
        } else fadeOut(tween(160)) + scaleOut(
            tween(180, easing = LenzEaseIn),
            targetScale = 0.95f,
            transformOrigin =
                androidx.compose.ui.graphics.TransformOrigin(1f, 0f),
        ),
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
                .clickable(
                    interactionSource = remember {
                        androidx.compose.foundation.interaction.MutableInteractionSource()
                    },
                    indication = null,
                ) { showOverflow = false },
        ) {
            Column(
                modifier = Modifier.align(Alignment.TopEnd)
                    .padding(
                        top = com.flavio.exifframe.nativeapp.ui.theme.statusBarTopPadding() + 62.dp,
                        end = 12.dp,
                    )
                    .width(264.dp)
                    .glassShadow(RoundedCornerShape(24.dp), elevation = 14.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .glassSurface(tint = Color(0xF2272D33))
                    .liquidGlass(cornerRadius = 24.dp, intensity = 0.8f)
                    .glassBorder(RoundedCornerShape(24.dp), alpha = 0.10f)
                    .clickable(
                        interactionSource = remember {
                            androidx.compose.foundation.interaction.MutableInteractionSource()
                        },
                        indication = null,
                    ) {}
                    .padding(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (exporting) Color.Transparent else Color.White.copy(alpha = 0.05f))
                        .clickable(enabled = !exporting) {
                            showOverflow = false
                            photoPicker.launch(
                                PickVisualMediaRequest(
                                    ActivityResultContracts.PickVisualMedia.ImageOnly,
                                ),
                            )
                        }
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        Modifier.size(38.dp).clip(CircleShape)
                            .background(LenzOrange.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) { EditorIcon("photo", LenzOrange, Modifier.size(19.dp)) }
                    Text(
                        strings.photo, fontSize = 15.sp,
                        fontWeight = FontWeight.Bold, color = Color.White,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .clickable { showOverflow = false; showHelp = true }
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        Modifier.size(38.dp).clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.09f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "?", fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold, color = Color.White,
                        )
                    }
                    Text(
                        strings.helpButtonDesc, fontSize = 15.sp,
                        fontWeight = FontWeight.Bold, color = Color.White,
                    )
                }
            }
        }
    }

    // Salvar (v0.46, como a aba Salvar do web): folha com prévia
    // da foto embaixo do título, formato, Salvar e Compartilhar
    // juntos. Exportação/travas/estatísticas/avaliação são as
    // mesmas de runExport.
    val sheetPhoto = loadedPhoto
    AnimatedVisibility(
        visible = showSaveSheet && sheetPhoto != null,
        // Folha nasce da borda de baixo (sua âncora), slow-out;
        // sai acelerando. Interruptível: fechar no meio reverte.
        enter = if (reducedMotion) {
            androidx.compose.animation.EnterTransition.None
        } else slideInVertically(tween(280, easing = LenzEaseOut)) { it } +
            fadeIn(tween(200)),
        exit = if (reducedMotion) {
            androidx.compose.animation.ExitTransition.None
        } else slideOutVertically(tween(220, easing = LenzEaseIn)) { it } +
            fadeOut(tween(160)),
    ) {
      if (sheetPhoto != null) {
        Box(
            modifier = Modifier.fillMaxSize()
                .background(Color.Black.copy(alpha = 0.55f))
                .clickable(
                    interactionSource = remember {
                        androidx.compose.foundation.interaction.MutableInteractionSource()
                    },
                    indication = null,
                ) { if (!exporting) showSaveSheet = false },
            contentAlignment = Alignment.BottomCenter,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth()
                    .glassShadow(
                        RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
                        elevation = 18.dp,
                    )
                    .clip(RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                    .glassSurface(tint = Color(0xF2272D33))
                    .liquidGlass(cornerRadius = 30.dp, intensity = 0.7f, topOnly = true)
                    .glassBorder(
                        RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
                        alpha = 0.10f,
                    )
                    .clickable(
                        interactionSource = remember {
                            androidx.compose.foundation.interaction.MutableInteractionSource()
                        },
                        indication = null,
                    ) {}
                    .padding(horizontal = 18.dp, vertical = 14.dp)
                    .windowInsetsPadding(
                        WindowInsets.navigationBars.only(WindowInsetsSides.Bottom),
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier.size(width = 40.dp, height = 5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.3f)),
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            strings.save, fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold, color = Color.White,
                        )
                        Text(
                            frameDisplayName(selectedFrame, language) +
                                " · " + categoryName(selectedFrame.category, language),
                            fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                            color = LenzTextSecondary, maxLines = 1,
                        )
                    }
                    Box(
                        Modifier.size(44.dp)
                            .semantics { contentDescription = strings.close }
                            .clickable(enabled = !exporting) { showSaveSheet = false },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            Modifier.size(36.dp).clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.09f)),
                            contentAlignment = Alignment.Center,
                        ) { Text("✕", fontSize = 14.sp, color = Color.White) }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Box(
                    Modifier.fillMaxWidth().height(300.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.Black.copy(alpha = 0.35f))
                        .padding(10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CompositionLocalProvider(LocalFrameOptions provides frameOptions) {
                        CompositionLocalProvider(
                            LocalTextStyle provides TextStyle(
                                fontFamily = exifFontFamily(null),
                                fontStyle = exifFontStyle(),
                                textDecoration = exifTextDecoration(),
                            ),
                        ) {
                            FramedPreview(
                                sheetPhoto, selectedFrame,
                                previewFilter(), logoChoice,
                                photoBitmap = previewBitmap(sheetPhoto),
                                exif = effectiveExif ?: sheetPhoto.exif,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                FormatSelector(
                    strings = strings, language = language,
                    format = exportFormat,
                    enabled = !exporting,
                    modifier = Modifier.fillMaxWidth(),
                    onFormatChange = { format ->
                        exportFormat = format
                        SettingsPreferences.save(
                            context,
                            SettingsPreferences.load(context)
                                .copy(defaultFormat = format),
                        )
                    },
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier.weight(1f).height(52.dp)
                            .graphicsLayer {
                                scaleX = saveAnticipation.value
                                scaleY = saveAnticipation.value
                            }
                            .pressSpring(0.96f, enabled = !exporting)
                            .clip(RoundedCornerShape(50))
                            .background(if (exporting) LenzSurfaceVariant else LenzOrange)
                            .clickable(enabled = !exporting) {
                                // Antecipação: encolhe 0,97 em
                                // 80 ms e só então o progresso
                                // assume (sem travar: exportação
                                // segue em seguida; movimento
                                // reduzido pula direto).
                                scope.launch {
                                    if (!reducedMotion) {
                                        saveAnticipation.animateTo(
                                            0.97f,
                                            tween(80, easing = LenzEaseIn),
                                        )
                                    }
                                    runExport(shareAfter = false)
                                    saveAnticipation.snapTo(1f)
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (exporting) {
                            CircularProgressIndicator(
                                Modifier.size(18.dp),
                                color = Color(0xFF171A1D), strokeWidth = 2.dp,
                            )
                        } else {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp),
                            ) {
                                EditorIcon("download", Color(0xFF171A1D), Modifier.size(17.dp))
                                Text(
                                    strings.save, fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF171A1D),
                                    maxLines = 1, softWrap = false,
                                )
                            }
                        }
                    }
                    Box(
                        modifier = Modifier.weight(1f).height(52.dp)
                            .pressSpring(0.96f, enabled = !exporting)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.10f))
                            .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(50))
                            .clickable(enabled = !exporting) {
                                runExport(shareAfter = true)
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            EditorIcon("share", Color.White, Modifier.size(16.dp))
                            Text(
                                strings.share, fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold, color = Color.White,
                                maxLines = 1, softWrap = false,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
        }
    }
    }

    // Sair sem salvar (.lf-unsaved): card central sobre véu escuro.
    if (showUnsaved) {
        val rc = roundCStrings(language)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.72f))
                .clickable(interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, indication = null) {}
                .padding(22.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 400.dp)
                    .fillMaxWidth()
                    .originIn()
                    .clip(RoundedCornerShape(22.dp))
                    .background(LenzSurfaceVariant)
                    .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(22.dp))
                    .padding(22.dp),
            ) {
                Text(
                    rc.unsavedTitle,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    rc.unsavedBody,
                    fontSize = 13.5.sp,
                    color = LenzTextSecondary,
                    lineHeight = 21.sp,
                )
                Spacer(Modifier.height(18.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(LenzSurfaceVariant)
                        .clickable { showUnsaved = false },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        rc.keepEditing,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(
                            1.dp, Color(0x73FF8A7A), RoundedCornerShape(14.dp),
                        )
                        .clickable {
                            showUnsaved = false
                            onBack()
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        rc.leaveWithoutSaving,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFF8A7A),
                    )
                }
            }
        }
    }

    // Cor Pro ativa sem Pro: modal com "Remover Cor Pro e exportar"
    // (mesmo card do sair-sem-salvar), desbloquear ou continuar
    // editando. Remover zera só a Cor Pro e exporta em seguida.
    if (showRemoveCorPro) {
        val audit = auditStrings(language)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.72f))
                .clickable(
                    interactionSource = remember {
                        androidx.compose.foundation.interaction
                            .MutableInteractionSource()
                    },
                    indication = null,
                ) { showRemoveCorPro = false }
                .padding(22.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 400.dp)
                    .fillMaxWidth()
                    .originIn()
                    .clip(RoundedCornerShape(22.dp))
                    .background(LenzSurfaceVariant)
                    .border(
                        1.dp, Color.White.copy(alpha = 0.10f),
                        RoundedCornerShape(22.dp),
                    )
                    .clickable(
                        interactionSource = remember {
                            androidx.compose.foundation.interaction
                                .MutableInteractionSource()
                        },
                        indication = null,
                    ) {}
                    .padding(22.dp),
            ) {
                Text(
                    strings.corProLockedNote,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    lineHeight = 23.sp,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    audit.removeCorProBody,
                    fontSize = 13.5.sp,
                    color = LenzTextSecondary,
                    lineHeight = 21.sp,
                )
                Spacer(Modifier.height(18.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(LenzOrange)
                        .clickable {
                            showRemoveCorPro = false
                            corPro = CorProState.Default
                            corProResetEpoch++
                            CorProPreferences.clear(context)
                            runExport(pendingShareAfter)
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        audit.removeCorProExport,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF171A1D),
                    )
                }
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(LenzSurfaceVariant)
                        .clickable {
                            showRemoveCorPro = false
                            onRequestPro(strings.corProLockedNote)
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        strings.unlockBenefits,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showRemoveCorPro = false },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        roundCStrings(language).keepEditing,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = LenzTextSecondary,
                    )
                }
            }
        }
    }


    // Renderização ao Salvar: progresso sobre a prévia emoldurada.
    // A barra avança até perto do fim e só completa com o arquivo
    // pronto (a tela de sucesso assume) — sem prometer percentual
    // exato de um trabalho que o Exporter não reporta por etapas.
    if (saveRenderActive && loadedPhoto != null) {
        SaveRenderOverlay(language = language) {
            CompositionLocalProvider(LocalFrameOptions provides frameOptions) {
                FramedPreview(
                    loadedPhoto, selectedFrame,
                    previewFilter(), logoChoice,
                    photoBitmap = previewBitmap(loadedPhoto),
                    exif = effectiveExif ?: loadedPhoto.exif,
                )
            }
        }
    }

    // Sucesso ao Salvar: prévia do arquivo salvo, confirmação,
    // Compartilhar em destaque logo abaixo e, depois, galeria /
    // continuar criando.
    saveSuccess?.let { (result, format) ->
        SaveSuccessOverlay(
            result = result,
            format = format,
            language = language,
            shareLabel = strings.share,
            onShare = {
                Exporter.share(context, result, format, strings.share)
            },
            onViewGallery = {
                val view = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(result.uri, format.mimeType)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                runCatching { context.startActivity(view) }
                    .onFailure {
                        runCatching {
                            context.startActivity(
                                Intent(
                                    Intent.ACTION_VIEW,
                                    android.provider.MediaStore.Images.Media
                                        .EXTERNAL_CONTENT_URI,
                                ),
                            )
                        }
                    }
            },
            onContinueCreating = {
                saveSuccess = null
                photoPicker.launch(
                    PickVisualMediaRequest(
                        ActivityResultContracts.PickVisualMedia.ImageOnly,
                    ),
                )
            },
            onDismiss = { saveSuccess = null },
        )
    }

    // Ajuda ("?" do topo): Dicas de uso do app atual em diálogo.
    if (showHelp) {
        EditorHelpDialog(strings) { showHelp = false }
    }

    // Toast de vidro (.toast do atual): a 100px do fundo com a folha
    // fechada; com a folha aberta, acima dela — nunca sobre o slider
    // ou os controles da folha. Acompanha expandir/recolher.
    val toastBottom = animateDpAsState(
        targetValue = if (sheetOpen) {
            (if (sheetExpanded) expandedSheetHeight else sheetHeight) + 12.dp
        } else {
            100.dp
        },
        animationSpec = com.flavio.exifframe.nativeapp.ui.theme.motionSpec(tween(260, easing = LenzEaseInOut)),
        label = "toastBottom",
    )
    if (toastMessage != null) {
        androidx.compose.runtime.key(toastKey) {
            GlassToast(
                message = toastMessage,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset { androidx.compose.ui.unit.IntOffset(0, -toastBottom.value.roundToPx()) },
            )
        }
    }
    }
}


private data class SaveFlowStrings(
    val rendering: String,
    val renderingNote: String,
    val savedTitle: String,
    val savedGallery: String,
    val originalQuality: String,
    val viewGallery: String,
    val continueCreating: String,
)

private fun saveFlowStrings(language: AppLanguage): SaveFlowStrings =
    when (language) {
        AppLanguage.PT -> SaveFlowStrings(
            rendering = "Renderizando sua foto…",
            renderingNote = "Aplicando a moldura em qualidade original",
            savedTitle = "Salvo!",
            savedGallery = "Salvo na galeria",
            originalQuality = "Qualidade original",
            viewGallery = "Ver na galeria",
            continueCreating = "Continuar criando",
        )
        AppLanguage.EN -> SaveFlowStrings(
            rendering = "Rendering your photo…",
            renderingNote = "Applying the frame at original quality",
            savedTitle = "Saved!",
            savedGallery = "Saved to gallery",
            originalQuality = "Original quality",
            viewGallery = "View in gallery",
            continueCreating = "Keep creating",
        )
        AppLanguage.ES -> SaveFlowStrings(
            rendering = "Renderizando tu foto…",
            renderingNote = "Aplicando el marco en calidad original",
            savedTitle = "¡Guardado!",
            savedGallery = "Guardado en la galería",
            originalQuality = "Calidad original",
            viewGallery = "Ver en la galería",
            continueCreating = "Seguir creando",
        )
        AppLanguage.FR -> SaveFlowStrings(
            rendering = "Rendu de votre photo…",
            renderingNote = "Application du cadre en qualité d'origine",
            savedTitle = "Enregistré !",
            savedGallery = "Enregistré dans la galerie",
            originalQuality = "Qualité d'origine",
            viewGallery = "Voir dans la galerie",
            continueCreating = "Continuer à créer",
        )
    }

@Composable
private fun SaveRenderOverlay(
    language: AppLanguage,
    preview: @Composable () -> Unit,
) {
    val copy = saveFlowStrings(language)
    val reducedMotion = LocalReducedMotion.current
    val progress = remember { Animatable(0.04f) }
    LaunchedEffect(Unit) {
        if (reducedMotion) {
            progress.snapTo(0.65f)
        } else {
            // Slow-out: avança rápido no começo e rasteja perto
            // do fim, como renderização de verdade (só completa
            // com o arquivo pronto, na tela de sucesso).
            progress.animateTo(
                0.92f,
                animationSpec = tween(
                    2600,
                    easing = androidx.compose.animation.core
                        .CubicBezierEasing(0.16f, 1f, 0.3f, 1f),
                ),
            )
        }
    }
    Box(
        modifier = Modifier.fillMaxSize().background(Color(0xFF050505))
            .clickable(
                interactionSource = remember {
                    androidx.compose.foundation.interaction
                        .MutableInteractionSource()
                },
                indication = null,
            ) {}
            .padding(horizontal = 24.dp, vertical = 28.dp)
            .windowInsetsPadding(
                WindowInsets.navigationBars.only(WindowInsetsSides.Bottom),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth()
                .originIn(slideYDp = 16f),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                Modifier.fillMaxWidth().height(430.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.04f))
                    .border(
                        1.dp, Color.White.copy(alpha = 0.10f),
                        RoundedCornerShape(24.dp),
                    )
                    .padding(14.dp),
                contentAlignment = Alignment.Center,
            ) { preview() }
            Spacer(Modifier.height(26.dp))
            Text(
                copy.rendering, fontSize = 21.sp,
                fontWeight = FontWeight.ExtraBold, color = Color.White,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                copy.renderingNote, fontSize = 13.5.sp,
                color = LenzTextSecondary,
            )
            Spacer(Modifier.height(20.dp))
            Box(
                Modifier.fillMaxWidth().height(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.12f)),
            ) {
                Box(
                    Modifier.fillMaxWidth(progress.value).fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(LenzOrange),
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "${(progress.value * 100).roundToInt()}%",
                fontSize = 13.sp, fontWeight = FontWeight.Bold,
                color = LenzOrange,
            )
        }
    }
}

@Composable
private fun SaveSuccessOverlay(
    result: ExportResult,
    format: ExportFormat,
    language: AppLanguage,
    shareLabel: String,
    onShare: () -> Unit,
    onViewGallery: () -> Unit,
    onContinueCreating: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val copy = saveFlowStrings(language)
    val reducedMotion = LocalReducedMotion.current
    // Prévia do arquivo realmente salvo (amostrada pra tela), não
    // uma re-renderização: o que aparece é o que foi pra galeria.
    var savedBitmap by remember(result.uri) {
        mutableStateOf<Bitmap?>(null)
    }
    LaunchedEffect(result.uri) {
        savedBitmap = withContext(Dispatchers.IO) {
            runCatching {
                val bounds = BitmapFactory.Options().apply {
                    inJustDecodeBounds = true
                }
                context.contentResolver.openInputStream(result.uri)
                    ?.use { BitmapFactory.decodeStream(it, null, bounds) }
                var sample = 1
                while (
                    max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= 900
                ) {
                    sample *= 2
                }
                val options = BitmapFactory.Options().apply {
                    inSampleSize = sample
                }
                context.contentResolver.openInputStream(result.uri)
                    ?.use { BitmapFactory.decodeStream(it, null, options) }
            }.getOrNull()
        }
    }
    val appear = remember { Animatable(if (reducedMotion) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (!reducedMotion) {
            appear.animateTo(1f, animationSpec = tween(300, easing = LenzEaseOut))
        }
    }
    Box(
        modifier = Modifier.fillMaxSize().background(Color(0xFF050505))
            .clickable(
                interactionSource = remember {
                    androidx.compose.foundation.interaction
                        .MutableInteractionSource()
                },
                indication = null,
            ) {}
            .padding(horizontal = 24.dp, vertical = 24.dp)
            .windowInsetsPadding(
                WindowInsets.navigationBars.only(WindowInsetsSides.Bottom),
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (!reducedMotion) SaveSuccessParticles(appear.value)
        Column(
            modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .graphicsLayer {
                    alpha = appear.value
                    scaleX = 0.97f + 0.03f * appear.value
                    scaleY = 0.97f + 0.03f * appear.value
                },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                Box(
                    Modifier.fillMaxWidth().height(400.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White.copy(alpha = 0.04f))
                        .border(
                            1.dp, Color.White.copy(alpha = 0.10f),
                            RoundedCornerShape(24.dp),
                        )
                        .padding(12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    val bitmap = savedBitmap
                    if (bitmap != null && !bitmap.isRecycled) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = copy.savedGallery,
                            modifier = Modifier.fillMaxSize()
                                // Raio concêntrico: 24 − padding 12 = 12.
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Fit,
                        )
                    } else {
                        CircularProgressIndicator(
                            Modifier.size(26.dp), color = LenzOrange,
                            strokeWidth = 2.5.dp,
                        )
                    }
                }
                Box(
                    Modifier.offset(x = (-14).dp, y = (-14).dp)
                        .graphicsLayer {
                            // Follow-through do selo: nasce
                            // pequeno, passa do tamanho e assenta
                            // (mola com overshoot, atraso curto
                            // depois da prévia — peak-end).
                            val p = appear.value
                            val scale = if (reducedMotion) 1f else {
                                val t = ((p - 0.35f) / 0.65f)
                                    .coerceIn(0f, 1f)
                                0.6f + 0.48f * t - 0.08f * t * t
                            }
                            scaleX = scale
                            scaleY = scale
                            alpha = if (reducedMotion) 1f else
                                ((p - 0.3f) / 0.4f).coerceIn(0f, 1f)
                        }
                        .size(54.dp).clip(CircleShape)
                        .background(LenzOrange)
                        .border(3.dp, Color(0xFF050505), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "✓", fontSize = 27.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF171A1D),
                    )
                }
            }
            Spacer(Modifier.height(22.dp))
            Text(
                copy.savedTitle, fontSize = 27.sp,
                fontWeight = FontWeight.ExtraBold, color = Color.White,
            )
            Spacer(Modifier.height(5.dp))
            Text(
                copy.savedGallery, fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold, color = Color.White,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "${result.width} × ${result.height} · " +
                    "${format.extension.uppercase()} · " +
                    copy.originalQuality,
                fontSize = 13.sp, color = LenzTextSecondary,
            )
            Spacer(Modifier.height(24.dp))
            // Compartilhar em destaque, logo abaixo da confirmação.
            Box(
                modifier = Modifier.fillMaxWidth().height(56.dp)
                    .staggerIn(2)
                    .pressSpring(0.97f)
                    .clip(RoundedCornerShape(50))
                    .background(LenzOrange)
                    .clickable { onShare() },
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                    EditorIcon(
                        "share", Color(0xFF171A1D), Modifier.size(19.dp),
                    )
                    Text(
                        shareLabel, fontSize = 16.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF171A1D),
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.fillMaxWidth().staggerIn(3),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier.weight(1f).height(52.dp)
                        .pressSpring(0.97f)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.10f))
                        .border(
                            1.dp, Color.White.copy(alpha = 0.10f),
                            RoundedCornerShape(50),
                        )
                        .clickable { onViewGallery() },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        copy.viewGallery, fontSize = 14.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White, maxLines = 1,
                        softWrap = false,
                    )
                }
                Box(
                    modifier = Modifier.weight(1f).height(52.dp)
                        .pressSpring(0.97f)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.10f))
                        .border(
                            1.dp, Color.White.copy(alpha = 0.10f),
                            RoundedCornerShape(50),
                        )
                        .clickable { onContinueCreating() },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        copy.continueCreating, fontSize = 14.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White, maxLines = 1,
                        softWrap = false,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier.size(44.dp)
                    .clickable { onDismiss() },
                contentAlignment = Alignment.Center,
            ) {
                Text("✕", fontSize = 16.sp, color = LenzTextSecondary)
            }
        }
    }
}

@Composable
private fun SaveSuccessParticles(appear: Float) {
    // Follow-through/peak-end: as partículas sobem uma vez,
    // desacelerando, e assentam sumindo — nada de loop infinito
    // competindo com os botões depois do sucesso.
    val driftAnim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        driftAnim.animateTo(
            1f,
            animationSpec = tween(1500, easing = LenzEaseOut),
        )
    }
    val drift = driftAnim.value
    ComposeCanvas(Modifier.fillMaxSize()) {
        // Partículas discretas e determinísticas (sem aleatório a
        // cada quadro): sobem devagar e somem, em laranja/ouro/branco.
        val colors = listOf(
            Color(0xFFFF5E00), Color(0xFFE8B34B), Color.White,
        )
        repeat(34) { index ->
            val seedX = ((index * 37) % 100) / 100f
            val seedY = ((index * 53) % 100) / 100f
            val cycle = (seedY + drift) % 1f
            val x = size.width * (0.06f + 0.88f * seedX) +
                sin(((cycle * 6.28f) + index).toDouble()).toFloat() * 10f
            val y = size.height * (0.96f - 0.82f * cycle)
            val alpha = (1f - cycle) * (1f - drift) * 0.34f * appear
            drawCircle(
                color = colors[index % colors.size].copy(alpha = alpha),
                radius = 1.6f + (index % 4) * 0.9f,
                center = Offset(x, y),
            )
        }
    }
}

/**
 * Ajuda do editor (botão "?" do topo): as Dicas de uso do app atual
 * (pfTips) em diálogo — título em negrito + texto, rolável, fecha no
 * ✕, no botão Fechar, tocando fora ou no voltar. No app atual o "?"
 * abre o perfil onde as dicas moram; aqui elas abrem sem sair da foto.
 */
@Composable
private fun EditorHelpDialog(strings: UiStrings, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .heightIn(max = 620.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF272D33))
                .border(
                    1.dp, Color.White.copy(alpha = 0.14f),
                    RoundedCornerShape(22.dp),
                )
                .padding(22.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    strings.tips,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .semantics { contentDescription = strings.close }
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .pressSpring(0.86f)
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("✕", fontSize = 14.sp, color = Color.White)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
            ) {
                strings.helpTips.forEach { tip ->
                    // "Título: texto" — título em negrito, como o <b>
                    // das dicas do app atual.
                    val title = tip.substringBefore(":").trim()
                    val body = tip.substringAfter(":", "").trim()
                    Text(
                        buildAnnotatedString {
                            append("•  ")
                            withStyle(
                                SpanStyle(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                ),
                            ) { append("$title:") }
                            if (body.isNotEmpty()) append(" $body")
                        },
                        fontSize = 14.sp,
                        color = LenzTextSecondary,
                        lineHeight = 21.sp,
                        modifier = Modifier.padding(vertical = 5.dp),
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .pressSpring(0.92f)
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(LenzSurfaceVariant)
                    .clickable { onDismiss() },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    strings.close,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }
        }
    }
}

/**
 * Pedido de exportação congelado no clique: tudo que o arquivo
 * precisa, capturado uma vez. A exportação roda em IO lendo só
 * isto (opções da moldura inclusive, via override da thread no
 * FrameOptionsStore) — mexer nos controles durante não muda o
 * arquivo nem marca edição nova como salva.
 */
private data class ExportRequest(
    val photoUri: Uri,
    val frame: FrameRenderer,
    val exif: ExifData,
    val colorMatrix: FloatArray,
    val format: ExportFormat,
    val logo: LogoChoice,
    val crop: CropState,
    val corPro: CorProState,
    val jpgQuality: Int,
    val adjustments: Adjustments,
    val watermark: Watermark,
    val removeGps: Boolean,
    val frameOptions: FrameOptions,
    val dirtyKey: String,
    val shareAfter: Boolean,
)

/** Retrato do estado de edição pro desfazer/refazer da folha. */
private data class EditSnapshot(
    val frameId: String,
    val adjustments: Adjustments,
    val filterId: String,
    val filterTones: Map<String, FilterTone>,
    val watermark: Watermark,
    val corPro: CorProState,
    val crop: CropState,
    val frameOptions: FrameOptions,
)


/**
 * Fileira de abas da folha (`.lf-tabs`, valores exatos do CSS final
 * do app atual, linhas 1282–1289 de www/index.html):
 * cápsula `rgba(255,255,255,.07)`, borda branca 8% de 1px, raio 999,
 * padding 4 (aqui 5: o border-box de lá soma borda+padding = 5 até
 * o conteúdo; o border do Compose desenha por dentro sem ocupar
 * layout), margem superior 2 (Spacer de quem chama, dentro do
 * padding lateral de 14 da folha); fileira interna gap 2; aba
 * min-height 38, padding 0 14, fonte 12.5/700, cor muted #A1A1A6
 * (branca na selecionada), gap 5 até o selo; selo `.vip-badge`
 * dourado #E8B34B, texto #111 10/800, ls .18em, padding 4/7/3,
 * raio 3, line-height 1.2 — dentro da aba, sem margem própria.
 * Destaque `.lf-tabs-thumb`: branco 16%, raio 999, fio interno
 * superior branco 25%, deslizando com a mola do `--lf-spring`.
 * Rolagem até a selecionada como o `__lfSyncTabsThumb` (margem 8,
 * respiro 14), com o respiro medido por dentro da janela de
 * rolagem pra aba inteira — selo incluído — ficar visível, e uma
 * segunda tentativa se o gesto do toque cancelar a animação.
 * Nas molduras Cover, Logo e Parâmetros somem, como no atual.
 * Fonte sem escala do sistema (FixedFontScale): o CSS é em px
 * fixos; com fontScale grande o selo estourava a altura da aba.
 */
@Composable
private fun EditorTabsRow(
    strings: UiStrings,
    selectedTab: EditorTab,
    hideLogoParams: Boolean,
    onTabSelected: (EditorTab) -> Unit,
) {
    // Barra inferior do editor novo: ícone + rótulo, selecionada
    // laranja, rolável (9 abas), selo VIP discreto sobre o ícone.
    // Recortar primeiro (é a primeira coisa que se usa — Flavio);
    // a ordem é só de exibição: o enum/ordinal segue o do web,
    // porque os rótulos editorTabs são indexados por ele.
    val tabs = listOf(
        EditorTab.CROP, EditorTab.FRAME, EditorTab.ADJUST,
        EditorTab.FILTERS, EditorTab.PRO, EditorTab.SIGNATURE,
        EditorTab.LOGO, EditorTab.PARAMS, EditorTab.FRAMES,
    ).filter {
        !hideLogoParams || (it != EditorTab.LOGO && it != EditorTab.PARAMS)
    }
    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    var positions by remember { mutableStateOf<Map<EditorTab, Pair<Float, Float>>>(emptyMap()) }
    var viewportWidth by remember { mutableStateOf(0) }
    val reducedMotion = LocalReducedMotion.current
    LaunchedEffect(selectedTab, positions[selectedTab], viewportWidth) {
        val pos = positions[selectedTab] ?: return@LaunchedEffect
        if (viewportWidth <= 0) return@LaunchedEffect
        val margin = with(density) { 12.dp.toPx() }
        val left = pos.first; val right = pos.first + pos.second
        val scroll = scrollState.value.toFloat()
        val target = when {
            left < scroll + margin -> (left - margin).coerceAtLeast(0f)
            right > scroll + viewportWidth - margin ->
                right - viewportWidth + margin
            else -> null
        } ?: return@LaunchedEffect
        runCatching {
            if (reducedMotion) scrollState.scrollTo(target.roundToInt())
            else scrollState.animateScrollTo(target.roundToInt())
        }
    }
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            Modifier.fillMaxWidth().height(1.dp)
                .background(Color.White.copy(alpha = 0.08f)),
        )
        Row(
            modifier = Modifier.fillMaxWidth()
                .rubberBand(vertical = false)
                .edgeFadeHorizontal(20.dp)
                .horizontalScroll(scrollState)
                .onGloballyPositioned { viewportWidth = it.size.width }
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            tabs.forEachIndexed { index, tab ->
                val selected = tab == selectedTab
                val color = if (selected) LenzOrange else LenzTextSecondary
                Column(
                    modifier = Modifier.width(72.dp)
                        .staggerIn(index)
                        .onGloballyPositioned { coords ->
                            val entry = coords.positionInParent().x to
                                coords.size.width.toFloat()
                            if (positions[tab] != entry) {
                                positions = positions + (tab to entry)
                            }
                        }
                        .pressSpring(0.90f)
                        .clip(RoundedCornerShape(14.dp))
                        .selectable(selected = selected, role = Role.Tab) {
                            onTabSelected(tab)
                        }
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(contentAlignment = Alignment.TopEnd) {
                        EditorIcon(
                            when (tab) {
                                EditorTab.FRAME -> "frameoptions"
                                EditorTab.ADJUST -> "edit"
                                EditorTab.FILTERS -> "filters"
                                EditorTab.PRO -> "corpro"
                                EditorTab.SIGNATURE -> "signature"
                                EditorTab.LOGO -> "logo"
                                EditorTab.PARAMS -> "params"
                                EditorTab.FRAMES -> "frames"
                                EditorTab.CROP -> "crop"
                            },
                            color, Modifier.size(22.dp),
                        )
                        if (tab == EditorTab.PRO) {
                            Box(modifier = Modifier.offset(x = 14.dp, y = (-4).dp)) {
                                VipBadge()
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        strings.editorTabs[tab.ordinal],
                        color = color,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                        fontSize = 10.5.sp, lineHeight = 12.sp,
                        maxLines = 1, softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}


/** Item da barra inferior (.lf-actionbar): ícone 23px + rótulo 10.5px. */
@Composable
private fun ActionBarItem(
    icon: String,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Column(
        modifier = modifier
            .pressSpring(0.88f, enabled = enabled)
            .height(52.dp)
            .clip(RoundedCornerShape(50))
            .clickable(enabled = enabled) { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        EditorIcon(icon, Color(0xFFF0F0F3), Modifier.size(23.dp))
        Spacer(Modifier.height(3.dp))
        Text(
            label,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFF0F0F3),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 2.dp),
        )
    }
}

/** Desfazer/refazer refinados: seta curva vetorial em círculo sutil. */
@Composable
private fun SheetToolButton(
    kind: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .pressSpring(0.86f, enabled = enabled)
            .size(40.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier.size(34.dp).clip(CircleShape)
                .background(Color.White.copy(alpha = if (enabled) 0.08f else 0.04f))
                .border(1.dp, Color.White.copy(alpha = if (enabled) 0.10f else 0.05f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            EditorIcon(
                kind,
                if (enabled) Color.White else Color.White.copy(alpha = 0.28f),
                Modifier.size(18.dp),
            )
        }
    }
}

/** Ícones de linha do editor, desenhados como os SVG do app atual. */
@Composable
private fun EditorIcon(kind: String, color: Color, modifier: Modifier = Modifier) {
    ComposeCanvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(
            width = w * 0.098f,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        fun line(x1: Float, y1: Float, x2: Float, y2: Float) =
            drawLine(color, androidx.compose.ui.geometry.Offset(w * x1, h * y1),
                androidx.compose.ui.geometry.Offset(w * x2, h * y2), stroke.width, StrokeCap.Round)
        when (kind) {
            "frames" -> {
                drawRoundRect(color, androidx.compose.ui.geometry.Offset(w * .15f, h * .15f),
                    androidx.compose.ui.geometry.Size(w * .7f, h * .7f),
                    androidx.compose.ui.geometry.CornerRadius(w * .1f), style = stroke)
                drawRoundRect(color, androidx.compose.ui.geometry.Offset(w * .32f, h * .32f),
                    androidx.compose.ui.geometry.Size(w * .36f, h * .36f),
                    androidx.compose.ui.geometry.CornerRadius(w * .06f), style = stroke)
            }
            "photo" -> {
                drawRoundRect(color, androidx.compose.ui.geometry.Offset(w * .1f, h * .18f),
                    androidx.compose.ui.geometry.Size(w * .8f, h * .64f),
                    androidx.compose.ui.geometry.CornerRadius(w * .12f), style = stroke)
                drawCircle(color, w * .07f,
                    androidx.compose.ui.geometry.Offset(w * .36f, h * .42f), style = stroke)
                val path = Path().apply {
                    moveTo(w * .1f, h * .72f); lineTo(w * .32f, h * .55f)
                    lineTo(w * .5f, h * .68f); lineTo(w * .62f, h * .58f)
                    lineTo(w * .9f, h * .72f)
                }
                drawPath(path, color, style = stroke)
            }
            "edit" -> {
                line(.15f, .3f, .55f, .3f); line(.78f, .3f, .88f, .3f)
                drawCircle(color, w * .1f,
                    androidx.compose.ui.geometry.Offset(w * .66f, h * .3f), style = stroke)
                line(.15f, .72f, .3f, .72f); line(.52f, .72f, .88f, .72f)
                drawCircle(color, w * .1f,
                    androidx.compose.ui.geometry.Offset(w * .41f, h * .72f), style = stroke)
            }
            "download" -> {
                line(.5f, .14f, .5f, .62f)
                line(.3f, .44f, .5f, .64f); line(.7f, .44f, .5f, .64f)
                line(.16f, .86f, .84f, .86f)
            }
            "compare" -> {
                drawRoundRect(color, Offset(w*.12f,h*.16f), androidx.compose.ui.geometry.Size(w*.34f,h*.68f), androidx.compose.ui.geometry.CornerRadius(w*.06f), style=stroke)
                drawRoundRect(color, Offset(w*.54f,h*.16f), androidx.compose.ui.geometry.Size(w*.34f,h*.68f), androidx.compose.ui.geometry.CornerRadius(w*.06f), style=stroke)
            }
            "filters" -> {
                drawCircle(color, w*.30f, Offset(w*.5f,h*.5f), style=stroke)
                val path=Path().apply{ moveTo(w*.5f,h*.2f); lineTo(w*.5f,h*.8f); arcTo(androidx.compose.ui.geometry.Rect(w*.2f,h*.2f,w*.8f,h*.8f),90f,180f,false); close() }
                drawPath(path,color)
            }
            "corpro" -> {
                val path=Path().apply{ moveTo(w*.5f,h*.12f); lineTo(w*.88f,h*.5f); lineTo(w*.5f,h*.88f); lineTo(w*.12f,h*.5f); close() }
                drawPath(path,color,style=stroke)
                drawCircle(color,w*.09f,Offset(w*.5f,h*.5f))
            }
            "signature" -> {
                line(.18f,.82f,.82f,.82f)
                val path=Path().apply{ moveTo(w*.2f,h*.66f); cubicTo(w*.38f,h*.2f,w*.5f,h*.72f,w*.64f,h*.34f); lineTo(w*.8f,h*.58f) }
                drawPath(path,color,style=stroke)
            }
            "logo" -> {
                drawCircle(color,w*.34f,Offset(w*.5f,h*.5f),style=stroke)
                line(.5f,.3f,.5f,.7f); line(.34f,.44f,.66f,.44f)
            }
            "params" -> {
                line(.2f,.3f,.8f,.3f); line(.2f,.52f,.8f,.52f); line(.2f,.74f,.8f,.74f)
                drawCircle(color,w*.08f,Offset(w*.62f,h*.3f)); drawCircle(color,w*.08f,Offset(w*.38f,h*.52f)); drawCircle(color,w*.08f,Offset(w*.68f,h*.74f))
            }
            "frameoptions" -> {
                drawRoundRect(color,Offset(w*.14f,h*.14f),androidx.compose.ui.geometry.Size(w*.72f,h*.72f),androidx.compose.ui.geometry.CornerRadius(w*.1f),style=stroke)
                line(.14f,.68f,.86f,.68f)
            }
            "crop" -> {
                line(.3f,.12f,.3f,.7f); line(.3f,.7f,.88f,.7f)
                line(.12f,.3f,.7f,.3f); line(.7f,.3f,.7f,.88f)
            }
            "undo", "redo", "reset" -> {
                val dir = if (kind == "redo") -1f else 1f
                fun x(v: Float) = if (dir > 0) v else 1f - v
                val arc = Path().apply {
                    moveTo(w * x(.30f), h * .28f)
                    cubicTo(w * x(.55f), h * .14f, w * x(.84f), h * .34f, w * x(.84f), h * .58f)
                    cubicTo(w * x(.84f), h * .80f, w * x(.66f), h * .88f, w * x(.42f), h * .86f)
                }
                drawPath(arc, color, style = stroke)
                // Ponta da seta.
                line(x(.30f), .14f, x(.30f), .32f)
                line(x(.30f), .32f, x(.48f), .32f)
                if (kind == "reset") {
                    drawCircle(color, w * .07f, Offset(w * .5f, h * .55f))
                }
            }
            "share" -> {
                line(.5f, .62f, .5f, .16f)
                line(.32f, .34f, .5f, .16f); line(.68f, .34f, .5f, .16f)
                val path = Path().apply {
                    moveTo(w * .2f, h * .5f); lineTo(w * .2f, h * .84f)
                    lineTo(w * .8f, h * .84f); lineTo(w * .8f, h * .5f)
                }
                drawPath(path, color, style = stroke)
            }
        }
    }
}

/** Seletor de formato da folha: gatilho + folha dropdown v85
 * (título "Formato", JPG qualidade máxima / PNG sem perda), como
 * o #v85TrigExpFormat do web — sem menu Material. */
@Composable
private fun FormatSelector(
    strings: UiStrings,
    language: AppLanguage,
    format: ExportFormat,
    enabled: Boolean,
    compact: Boolean = false,
    modifier: Modifier = Modifier,
    onFormatChange: (ExportFormat) -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val pickerStrings = pickerCropStrings(language)
    fun label(option: ExportFormat): String =
        if (option == ExportFormat.JPG) {
            strings.jpgMaxQuality
        } else {
            pickerStrings.pngLossless
        }
    Box(
        modifier = modifier
            .pressSpring(0.99f, enabled = enabled)
            .height(if (compact) 40.dp else 44.dp)
            // Sem teto de largura: "JPG — qualidade máxima ▾"
            // entra inteiro, sem reticências.
            .widthIn(max = if (compact) 96.dp else 560.dp)
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.08f))
            .clickable(enabled = enabled) { menuOpen = true }
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            if (compact) "${format.name} ▾" else "${label(format)} ▾",
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            color = if (enabled) Color.White else LenzTextSecondary,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
    if (menuOpen) {
        V85DropSheet(
            title = pickerStrings.formatTitle,
            options = ExportFormat.entries.map { label(it) },
            selectedIndex = ExportFormat.entries.indexOf(format),
            onDismiss = { menuOpen = false },
            onSelect = { index ->
                onFormatChange(ExportFormat.entries[index])
            },
            closeDescription = strings.close,
        )
    }
}

/** Dimensiona o cartão da moldura pra caber inteiro na área da prévia. */
@Composable
private fun FramedPreview(
    loaded: LoadedPhoto,
    frame: FrameRenderer,
    colorFilter: ColorFilter?,
    logo: LogoChoice,
    photoBitmap: Bitmap = loaded.bitmap,
    exif: ExifData = loaded.exif,
    vipLocked: Boolean = false,
    onVipLockedClick: () -> Unit = {},
    contentDescription: String? = null,
) {
    val bitmap = photoBitmap
    // Lê as opções da aba Moldura aqui: qualquer mudança (Modelo,
    // Gradiente, Tamanho, fonte, fundo...) recompõe a prévia na
    // hora, mesmo nas molduras que só leem as opções no desenho.
    @Suppress("UNUSED_VARIABLE")
    val frameOptions = LocalFrameOptions.current
    BoxWithConstraints(
        modifier = if (contentDescription != null) {
            Modifier.semantics {
                this.contentDescription = contentDescription
            }
        } else {
            Modifier
        },
        contentAlignment = Alignment.Center,
    ) {
        val photoAspect = bitmap.width.toFloat() / bitmap.height.toFloat()
        // Altura exata da faixa (EXIF/logo) nas molduras de faixa
        // de conteúdo; nominal nas demais.
        val widthByHeight = maxHeight /
            frame.cardHeightPerWidth(photoAspect, exif, logo)
        val cardWidth = minOf(maxWidth, widthByHeight)
        Box {
            // Fonte EXIF da aba Moldura aplicada aqui dentro: toda
            // superfície que usa FramedPreview (editor, tela cheia,
            // mini-prévia da folha de cor) recebe família/itálico/
            // sublinhado, sem depender de quem chama lembrar do
            // provider. Padrão = Manrope (o desenho das molduras);
            // textos com família própria explícita seguem a escolha
            // via exifFontFamily(default) dentro de cada moldura.
            CompositionLocalProvider(
                LocalTextStyle provides TextStyle(
                    fontFamily = exifFontFamily(ManropeFamily),
                    fontStyle = exifFontStyle(),
                    textDecoration = exifTextDecoration(),
                ),
            ) {
            FixedFontScale {
            frame.Preview(
                bitmap = bitmap,
                exif = exif,
                modifier = Modifier.width(cardWidth),
                colorFilter = colorFilter,
                logo = logo,
            )
            }
            }
            // Selo de trava sobre a prévia no formato do atual:
            // .vip-badge dourado no canto superior esquerdo do cartão
            // (top/left 10, como nos cards), tocável pro paywall. A
            // prévia continua livre; a exportação é que trava.
            if (vipLocked) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .clickable { onVipLockedClick() },
                ) {
                    VipBadge()
                }
            }
        }
    }
}

/** Lista arrumada dos valores EXIF — só os campos que a foto realmente tem. */
@Composable
private fun ExifList(strings: UiStrings, exif: ExifData?) {
    if (exif == null) {
        Text(strings.readingExif, fontSize = 13.sp, color = LenzTextSecondary)
        return
    }
    val rows = listOfNotNull(
        exif.deviceLabel?.let { strings.exifDevice to it },
        exif.lensModel?.takeIf { it.isNotBlank() }?.let { strings.exifLens to it },
        exif.focalLabel?.let { strings.exifFocal to it },
        exif.apertureLabel?.let { strings.exifAperture to it },
        exif.shutterLabel?.let { strings.exifShutter to it },
        exif.isoLabel?.let { "ISO" to it.removePrefix("ISO") },
        exif.dateLabel?.let { strings.exifDate to it },
        exif.gpsLabel?.let { strings.exifLocation to it },
        exif.dimensionsLabel?.let { strings.exifDimensions to it },
    )
    if (rows.isEmpty()) {
        Text(
            strings.noExif,
            fontSize = 13.sp,
            color = LenzTextSecondary,
        )
        return
    }
    rows.forEach { (label, value) ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                label, fontSize = 12.sp, lineHeight = 22.8.sp, fontFamily = PlexMonoFamily,
                color = LenzTextSecondary, modifier = Modifier.weight(1f),
            )
            Text(
                value, fontSize = 12.sp, lineHeight = 22.8.sp, fontFamily = PlexMonoFamily,
                fontWeight = FontWeight.Bold, color = Color.White,
            )
        }
    }
    Spacer(Modifier.height(6.dp))
}

/**
 * Engrenagem de opções (.pe-style-gear do atual: círculo escuro
 * 26px, borda branca 70%, desenho branco) — desenhada em Canvas
 * com o mesmo desenho do SVG inline de lá (8 dentes + anel + furo),
 * sem depender do glifo ⚙ da fonte do aparelho.
 */
@Composable
private fun GearBadge(
    contentDescription: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .pressSpring(0.90f)
            .size(26.dp)
            .clip(CircleShape)
            .background(Color(0xCC080A0C))
            .border(1.5.dp, Color.White.copy(alpha = 0.7f), CircleShape)
            .semantics { this.contentDescription = contentDescription }
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        ComposeCanvas(modifier = Modifier.size(15.dp)) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val u = size.width / 24f
            // 8 dentes: retângulos 2,3×4,8 girados de 45° em 45°.
            for (i in 0 until 8) {
                with(drawContext.canvas.nativeCanvas) {
                    save()
                    rotate(i * 45f, cx, cy)
                    drawRect(
                        color = Color.White,
                        topLeft = Offset(cx - 1.15f * u, cy - 9.9f * u),
                        size = androidx.compose.ui.geometry.Size(
                            2.3f * u, 4.8f * u,
                        ),
                    )
                    restore()
                }
            }
            drawCircle(Color.White, radius = 6.2f * u, center = Offset(cx, cy))
            drawCircle(Color(0xFF080A0C), radius = 2.5f * u, center = Offset(cx, cy))
        }
    }
}

/**
 * Ordem dos cards da Home no app atual (HOME_CARD_ORDER: a ordem do
 * DOM do #homeGrid, de onde o lfBuildFramesBelt monta a esteira).
 * Difere da ordem por categoria do FrameCatalog — a esteira de
 * Molduras segue esta, com todas as molduras numa esteira só.
 */
private val HomeCardOrder = listOf(
    "white", "classicparams", "classicsign", "classicfull",
    "lseries01", "lseries05", "minwhite", "minline", "editorial",
    "cover", "coverbig", "letterbox", "film35", "livemoment",
    "panelsimple", "paneldetail", "lseries02", "paramfoot",
    "paramcorner", "framewide", "framethin", "paramoverlay",
    "techsheet", "lseries03", "vivocenter", "threecols",
    "lseries04", "coverpure", "coverecho", "coverelysian",
    "handsign",
)

/**
 * Dica sob a esteira de molduras (.lf-adj-hint do app atual). Ainda
 * não existe em Strings.kt; fica local, com as traduções de lá, até
 * ganhar campo próprio.
 */
private fun framesBeltHint(language: AppLanguage): String = when (language) {
    AppLanguage.PT -> "Role a esteira para ver todas as molduras"
    AppLanguage.EN -> "Scroll the belt to see every frame"
    AppLanguage.ES -> "Desliza la cinta para ver todos los marcos"
    AppLanguage.FR -> "Faites défiler pour voir tous les cadres"
}

/**
 * Aba Molduras (.lf-frames-belt): cabeçalho "Molduras · Nome" e uma
 * esteira só na pílula de vidro, com TODAS as molduras na ordem da
 * Home (sem filtro de categoria e sem estrela, como lá) e a moldura
 * real sobre a foto do usuário. Geometria do CSS de lá: esteira
 * gap 10 e padding 2×4, card 92, miniatura 92×76 raio 14 com borda
 * de 2 (transparente; laranja --accent na selecionada — o conteúdo
 * mora nos 88×72 de dentro da borda, box-sizing: border-box),
 * rótulo 11,5/600 lh 1,3 #bdbdbd (branco na selecionada) a 6 da
 * miniatura, selo VIP a 5 do canto interno. O cartão emoldurado
 * entra INTEIRO (contain) nos 88×72: antes a prévia ia com largura
 * 92 dentro da caixa de 76 de altura e as constraints espremiam/
 * cortavam o cartão — a faixa da moldura sumia e a miniatura
 * parecia menor que a do app atual, onde o canvas 184×152 mostra a
 * arte da moldura legível. Fundo da área da miniatura é o #232323
 * que o lfPaintFramesBelt pinta no canvas.
 */
@Composable
private fun MoldurasTabContent(
    strings: UiStrings,
    language: AppLanguage,
    selectedFrame: FrameRenderer,
    onFrameSelected: (FrameRenderer) -> Unit,
    photoBitmap: Bitmap?,
    exif: ExifData?,
    logoChoice: LogoChoice,
    onOpenFrameOptions: () -> Unit = {},
) {
    val re = roundEStrings(language)
    // Miniatura leve da esteira: a prévia de cada moldura desenha
    // sobre uma cópia reduzida (384px — a miniatura tem 88dp de
    // largura útil, ~264px físicos num aparelho 3x; 256px já
    // ampliava a foto e borrava a arte), não sobre o bitmap de
    // prévia inteiro — rolagem da esteira sem escalar foto grande
    // em cada card. Mesmo aspecto, mesma arte.
    val thumbBitmap = remember(photoBitmap) {
        photoBitmap?.let { bmp ->
            val targetWidth = 384
            if (bmp.width <= targetWidth) bmp
            else Bitmap.createScaledBitmap(
                bmp, targetWidth,
                (bmp.height.toFloat() * targetWidth / bmp.width)
                    .roundToInt().coerceAtLeast(1),
                true,
            )
        }
    }
    // Todas as molduras, na ordem da Home; uma moldura nova fora da
    // lista entra no fim em vez de sumir da esteira.
    val frames = remember {
        val byId = FrameCatalog.frames.associateBy { it.id }
        HomeCardOrder.mapNotNull { byId[it] } +
            FrameCatalog.frames.filter { it.id !in HomeCardOrder }
    }
    val selectedIndex = frames.indexOfFirst { it.id == selectedFrame.id }
    // Abre já na selecionada (sem voar a esteira inteira) e centra.
    val reducedMotionBelt = LocalReducedMotion.current
    val beltState = rememberLazyListState(
        initialFirstVisibleItemIndex = selectedIndex.coerceAtLeast(0),
    )
    val density = LocalDensity.current
    // Selecionada centrada na esteira, como o __lfSyncFramesBelt de
    // lá (ao abrir a aba e ao trocar de moldura).
    LaunchedEffect(selectedFrame.id, frames) {
        val index = selectedIndex
        if (index >= 0) {
            val viewport = beltState.layoutInfo.viewportSize.width
            val itemPx = with(density) { 104.dp.roundToPx() }
            val offset = if (viewport > itemPx) {
                -(viewport / 2 - itemPx / 2)
            } else {
                0
            }
            if (reducedMotionBelt) {
                beltState.scrollToItem(index, offset)
            } else {
                beltState.animateScrollToItem(index, offset)
            }
        }
    }
    SectionHead(
        strings.editorTabs[7],
        frameDisplayName(selectedFrame, language),
    )
    Spacer(Modifier.height(10.dp))
    BeltPill {
        LazyRow(
            state = beltState,
            modifier = Modifier.fillMaxWidth().edgeFadeHorizontal(),
            // .lf-frames-belt: padding 2px 4px, gap 10.
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                horizontal = 4.dp, vertical = 2.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(frames, key = { it.id }) { frame ->
                val selected = frame.id == selectedFrame.id
                Column(
                    modifier = Modifier
                        .width(104.dp)
                        .pressSpring(0.92f)
                        .semantics {
                            contentDescription =
                                frameDisplayName(frame, language) + ", " +
                                    categoryName(frame.category, language)
                        }
                        .selectable(
                            selected = selected,
                            role = Role.RadioButton,
                        ) { onFrameSelected(frame) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // .lf-frame-thumb: 92×76, raio 14, fundo --surface,
                    // borda de 2 sempre presente (transparente fora da
                    // selecionada) com o conteúdo nos 88×72 internos.
                    Box(
                        modifier = Modifier
                            .size(width = 104.dp, height = 92.dp)
                            // Concêntrico com a BeltPill
                            // (26 − 8 de padding ≈ 18; 16 mantém
                            // o respiro visual aprovado).
                            .clip(RoundedCornerShape(16.dp))
                            .background(LenzSurface)
                            .border(
                                2.dp,
                                if (selected) LenzOrange else Color.Transparent,
                                RoundedCornerShape(16.dp),
                            )
                            .padding(2.dp),
                    ) {
                        // Área do canvas de lá (184×152 pintado de
                        // #232323): o cartão emoldurado inteiro,
                        // centrado, sem corte — faixa, selo e textos
                        // da moldura sempre visíveis, no maior tamanho
                        // que cabe nos 88×72 (mesma conta de contain
                        // do FramedPreview e dos cards da Home).
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                // Concêntrico: 16 − padding 2 = 14.
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF171A1D)),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (thumbBitmap != null && exif != null) {
                                val photoAspect = thumbBitmap.width.toFloat() /
                                    thumbBitmap.height.toFloat()
                                val cardHeightPerWidth = frame
                                    .cardHeightPerWidth(
                                        photoAspect, exif, logoChoice,
                                    )
                                    .coerceAtLeast(0.01f)
                                val cardWidth = minOf(
                                    100.dp, 88.dp / cardHeightPerWidth,
                                )
                                CompositionLocalProvider(
                                    LocalTextStyle provides TextStyle(
                                        fontFamily = exifFontFamily(
                                            ManropeFamily,
                                        ),
                                        fontStyle = exifFontStyle(),
                                        textDecoration = exifTextDecoration(),
                                    ),
                                ) {
                                FixedFontScale {
                                frame.Preview(
                                    bitmap = thumbBitmap,
                                    exif = exif,
                                    modifier = Modifier.width(cardWidth),
                                    colorFilter = null,
                                    logo = logoChoice,
                                )
                                }
                                }
                            } else {
                                Text(
                                    "ƒ",
                                    fontSize = 22.sp,
                                    color = if (selected) {
                                        LenzOrange
                                    } else {
                                        LenzTextSecondary
                                    },
                                )
                            }
                            if (frame.isVip) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(5.dp),
                                ) { VipBadge() }
                            }
                            // Engrenagem (.pe-style-gear) na selecionada:
                            // abre a aba Moldura (opções da moldura). No
                            // atual a engrenagem mora na esteira de
                            // filtros (Tom/Cor, abaixo); aqui ela é o
                            // atalho pras opções desta moldura. Canto
                            // inferior pra não brigar com o selo VIP.
                            if (selected) {
                                GearBadge(
                                    contentDescription = re.frameOptionsDesc,
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(4.dp),
                                    onClick = onOpenFrameOptions,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        frameDisplayName(frame, language),
                        fontSize = 11.5.sp,
                        // .lf-frame-label: line-height 1.3.
                        lineHeight = 14.95.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (selected) Color.White else Color(0xFFD8DEE3),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
    // .lf-adj-hint: 11.5, muted, centrada, margin-top 8.
    Spacer(Modifier.height(8.dp))
    Text(
        framesBeltHint(language),
        fontSize = 11.5.sp,
        lineHeight = 16.sp,
        color = LenzTextSecondary,
        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
    )
    Spacer(Modifier.height(6.dp))
}

/**
 * Aba Ajustes espelhada do app atual: cabeçalho "Ajustes · Brilho" com
 * Redefinir à direita, valor grande centrado, slider de thumb branco
 * (.pe-slider) e esteira de círculos 52px (.pe-tool-circle — ativo
 * laranja cheio com ícone branco, ponto dourado quando mexido).
 * Toque duplo num círculo zera aquele ajuste.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AdjustmentsTabContent(
    strings: UiStrings,
    language: AppLanguage,
    adjustments: Adjustments,
    selected: AdjustmentKind,
    onSelectedChange: (AdjustmentKind) -> Unit,
    onAdjustmentsChange: (Adjustments) -> Unit,
    onReset: () -> Unit,
    onEnhanceComparing: (Boolean) -> Unit = {},
    brushErase: Boolean = false,
    onBrushEraseChange: (Boolean) -> Unit = {},
    onToast: (String) -> Unit = {},
) {
    val selectedValue = adjustments.valueOf(selected)
    val isEnhance = selected == AdjustmentKind.ENHANCE
    val isBlur = selected == AdjustmentKind.BLUR
    val rd = roundDStrings(language)
    val bs = blurStrings(language)
    Row(
        modifier = Modifier.fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "${strings.editorTabs[1]} · ",
            fontSize = 14.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
        )
        Text(
            adjustmentLabel(selected, language),
            fontSize = 14.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = LenzTextSecondary,
        )
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.07f))
                .clickable(enabled = !adjustments.isIdentity) { onReset() }
                .heightIn(min = 34.dp)
                .padding(horizontal = 13.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                strings.reset,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (adjustments.isIdentity) {
                    LenzTextSecondary
                } else {
                    Color.White
                },
            )
        }
    }

    Spacer(Modifier.height(8.dp))

    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 24.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            when {
                // Desfoque total: 0,0..4,0 com uma casa (guardado ×10).
                isBlur -> String.format(
                    java.util.Locale.US, "%.1f", selectedValue / 10f,
                )
                selected.min < 0 && selectedValue > 0 -> "+$selectedValue"
                else -> "$selectedValue"
            },
            fontSize = 20.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        if (isEnhance && selectedValue == 0) {
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFFE8B34B))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            ) {
                Text(
                    strings.enhanceOff.uppercase(),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.63.sp,
                    color = Color(0xFF171A1D),
                )
            }
        }
    }

    RulerSlider(
        value = selectedValue.toFloat(),
        onValueChange = {
            // Desfoque total anda de 0,5 em 0,5 (passo do inBlur).
            val v = if (isBlur) {
                (it / 5f).roundToInt() * 5
            } else {
                it.roundToInt()
            }
            onAdjustmentsChange(adjustments.with(selected, v))
        },
        valueRange = selected.min.toFloat()..selected.max.toFloat(),
        modifier = Modifier.fillMaxWidth().height(36.dp)
            .padding(horizontal = 16.dp),
        label = adjustmentLabel(selected, language),
        stateDescription = if (isBlur) {
            String.format(java.util.Locale.US, "%.1f", selectedValue / 10f)
        } else if (selected.min < 0 && selectedValue > 0) {
            "+$selectedValue"
        } else {
            "$selectedValue"
        },
    )

    Spacer(Modifier.height(2.dp))

    LazyRow(
        modifier = Modifier.fillMaxWidth().edgeFadeHorizontal(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(AdjustmentKind.entries) { kind ->
            val isSelected = kind == selected
            val value = adjustments.valueOf(kind)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(78.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        if (isSelected) Color(0xFF272D33)
                        else Color.White.copy(alpha = 0.06f),
                    )
                    .border(
                        if (isSelected) 2.dp else 1.dp,
                        if (isSelected) LenzOrange
                        else Color.White.copy(alpha = 0.08f),
                        RoundedCornerShape(18.dp),
                    )
                    .padding(vertical = 10.dp),
            ) {
                // Toque IMEDIATO (sem combinedClickable): com
                // onDoubleClick o Compose segura o clique simples
                // por ~300 ms esperando um possível segundo toque —
                // era o atraso ao tocar nas ferramentas. Aqui o
                // primeiro toque já seleciona/liga, e um segundo
                // toque em até 350 ms faz o papel do toque duplo
                // (zera), com o mesmo resultado final.
                var lastToolTapMs by remember(kind) { mutableLongStateOf(0L) }
                Box(
                    modifier = Modifier
                        .pressSpring(0.86f)
                        .size(52.dp)
                        .clip(CircleShape)
                        .clickable {
                            val now = android.os.SystemClock.uptimeMillis()
                            val isDoubleTap = now - lastToolTapMs in 1..350
                            lastToolTapMs = if (isDoubleTap) 0L else now
                            if (!isDoubleTap) {
                                onSelectedChange(kind)
                                // Realçar desligado liga em 55 ao tocar,
                                // como no app atual.
                                if (kind == AdjustmentKind.ENHANCE &&
                                    adjustments.enhance == 0
                                ) {
                                    onAdjustmentsChange(
                                        adjustments.with(kind, 55),
                                    )
                                }
                            } else {
                                onSelectedChange(kind)
                                onAdjustmentsChange(
                                    when (kind) {
                                        // Granulado: toque duplo também
                                        // volta Tamanho/Rugosidade ao
                                        // padrão, como lá.
                                        AdjustmentKind.GRAIN ->
                                            adjustments.copy(
                                                grain = 0, grainSize = 25,
                                                grainRoughness = 50,
                                            )
                                        // Desfoque (MOT-09 de lá): se o
                                        // Total já está em 0 e só o
                                        // seletivo está aplicado, zera
                                        // só o seletivo; senão zera os
                                        // dois controles.
                                        AdjustmentKind.BLUR ->
                                            if (adjustments.totalBlur == 0 &&
                                                adjustments.selBlur != 0
                                            ) {
                                                adjustments.copy(selBlur = 0)
                                            } else {
                                                adjustments.copy(
                                                    totalBlur = 0, selBlur = 0,
                                                )
                                            }
                                        else -> adjustments.with(kind, 0)
                                    },
                                )
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    AdjustmentIcon(
                        kind = kind,
                        color = if (isSelected) {
                            LenzOrange
                        } else {
                            Color(0xFFE8E8EC)
                        },
                        modifier = Modifier.size(23.dp),
                    )
                    // Ponto dourado de "mexido": no Desfoque vale
                    // também o seletivo ativo (lá o ponto só olha o
                    // inBlur — o MOT-09 mostra que o seletivo sozinho
                    // é estado real, então aqui ele acende o ponto).
                    val modified = if (kind == AdjustmentKind.BLUR) {
                        adjustments.totalBlur != 0 ||
                            adjustments.hasSelectiveBlur
                    } else {
                        value != 0
                    }
                    if (modified) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 2.dp, end = 2.dp)
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE8B34B))
                                .border(2.dp, Color(0xFF272D33), CircleShape),
                        )
                    }
                }
                Spacer(Modifier.height(5.dp))
                Text(
                    adjustmentLabel(kind, language),
                    fontSize = 10.sp,
                    lineHeight = 11.5.sp,
                    letterSpacing = (-0.1).sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) Color.White else LenzTextSecondary,
                )
            }
        }
    }
    // .lf-adj-hint sob a esteira de Ajustes.
    Spacer(Modifier.height(8.dp))
    Text(
        strings.doubleTapResetHint,
        fontSize = 11.5.sp,
        lineHeight = 16.1.sp,
        color = LenzTextSecondary,
        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
    )
    if (isEnhance) {
        // Painel do Realçar (#peEnhancePanel): segurar pra comparar.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 10.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(LenzSurface)
                .border(
                    1.dp, Color.White.copy(alpha = 0.08f),
                    RoundedCornerShape(20.dp),
                )
                .padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 4.dp),
        ) {
            Text(
                strings.enhancePanelTitle,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
            )
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(
                        1.dp, Color.White.copy(alpha = 0.16f),
                        RoundedCornerShape(12.dp),
                    )
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                onEnhanceComparing(true)
                                try {
                                    tryAwaitRelease()
                                } finally {
                                    // Cancelamento também libera (ver
                                    // comparar da folha).
                                    onEnhanceComparing(false)
                                }
                            },
                        )
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    strings.enhanceCompare,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }
        }
    }
    if (selected == AdjustmentKind.BLUR) {
        // Painel do Desfoque seletivo (#peBlurPanel): modos
        // Total/Radial/Pincel; no Total a quantidade é o slider
        // grande acima (0..4) e os controles do seletivo somem,
        // como lá. Radial/Pincel mostram intensidade, suavidade,
        // tamanho do círculo/pincel, manter/desfocar/limpar e
        // inverter, com a dica de arrastar/pintar na foto.
        FxPanel(
            title = bs.panelTitle,
            note = if (adjustments.blurMode == BlurMode.TOTAL) {
                ""
            } else {
                bs.hint
            },
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FxModeButton(
                    bs.modeTotal,
                    active = adjustments.blurMode == BlurMode.TOTAL,
                    modifier = Modifier.weight(1f),
                ) {
                    onAdjustmentsChange(
                        adjustments.copy(blurMode = BlurMode.TOTAL),
                    )
                }
                FxModeButton(
                    bs.modeRadial,
                    active = adjustments.blurMode == BlurMode.RADIAL,
                    modifier = Modifier.weight(1f),
                ) {
                    onAdjustmentsChange(
                        adjustments.copy(blurMode = BlurMode.RADIAL),
                    )
                }
                FxModeButton(
                    bs.modeBrush,
                    active = adjustments.blurMode == BlurMode.BRUSH,
                    modifier = Modifier.weight(1f),
                ) {
                    onAdjustmentsChange(
                        adjustments.copy(blurMode = BlurMode.BRUSH),
                    )
                }
            }
            if (adjustments.blurMode != BlurMode.TOTAL) {
                Spacer(Modifier.height(6.dp))
                FxSliderRow(bs.intensity, adjustments.selBlur, 0..30) {
                    onAdjustmentsChange(adjustments.copy(selBlur = it))
                }
                FxSliderRow(bs.feather, adjustments.selFeather, 0..100) {
                    onAdjustmentsChange(adjustments.copy(selFeather = it))
                }
                if (adjustments.blurMode == BlurMode.RADIAL) {
                    FxSliderRow(
                        bs.circleSize,
                        // Arraste na borda aceita 8..90% (como lá);
                        // o slider mostra clampado na faixa dele.
                        (adjustments.radR * 100).roundToInt()
                            .coerceIn(10, 85),
                        10..85,
                        suffix = "%",
                    ) {
                        onAdjustmentsChange(
                            adjustments.copy(radR = it / 100f),
                        )
                    }
                }
                if (adjustments.blurMode == BlurMode.BRUSH) {
                    FxSliderRow(
                        bs.brushSize, adjustments.brushSize, 3..35,
                        suffix = "%",
                    ) {
                        onAdjustmentsChange(
                            adjustments.copy(brushSize = it),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        FxModeButton(
                            bs.keepSharp,
                            active = !brushErase,
                            modifier = Modifier.weight(1f),
                        ) { onBrushEraseChange(false) }
                        FxModeButton(
                            bs.brushBlur,
                            active = brushErase,
                            modifier = Modifier.weight(1f),
                        ) { onBrushEraseChange(true) }
                        FxModeButton(
                            bs.clear,
                            active = false,
                            modifier = Modifier.weight(1f),
                        ) {
                            onAdjustmentsChange(
                                adjustments.copy(
                                    brushStrokes = emptyList(),
                                ),
                            )
                            onToast(bs.maskCleared)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    FxModeButton(
                        bs.invert,
                        active = adjustments.selInvert,
                        modifier = Modifier.weight(1f),
                    ) {
                        onAdjustmentsChange(
                            adjustments.copy(
                                selInvert = !adjustments.selInvert,
                            ),
                        )
                    }
                }
            }
        }
    }
    if (selected == AdjustmentKind.GRAIN) {
        // Painel do Granulado (#peGrainPanel): Tamanho + Rugosidade;
        // a quantidade é o slider grande acima, como lá.
        FxPanel(title = rd.grainPanelTitle, note = rd.grainPanelNote) {
            FxSliderRow(rd.grainSize, adjustments.grainSize, 0..100) {
                onAdjustmentsChange(adjustments.copy(grainSize = it))
            }
            FxSliderRow(rd.grainRoughness, adjustments.grainRoughness, 0..100) {
                onAdjustmentsChange(adjustments.copy(grainRoughness = it))
            }
        }
    }
    if (selected == AdjustmentKind.GRADIENT) {
        // Painel do Gradiente linear (#peGradPanel): intensidade (o
        // mesmo do slider grande), ângulo e degradê.
        FxPanel(title = rd.gradientPanelTitle, note = rd.gradientPanelNote) {
            FxSliderRow(rd.gradientIntensity, adjustments.gradient, -100..100) {
                onAdjustmentsChange(adjustments.copy(gradient = it))
            }
            FxSliderRow(
                rd.gradientAngle, adjustments.gradientAngle, 0..360,
                suffix = "°",
            ) {
                onAdjustmentsChange(adjustments.copy(gradientAngle = it))
            }
            FxSliderRow(rd.gradientFeather, adjustments.gradientFeather, 0..100) {
                onAdjustmentsChange(adjustments.copy(gradientFeather = it))
            }
        }
    }
    Spacer(Modifier.height(6.dp))
}

/**
 * Botão de modo dos painéis de efeito (.fx-mode do atual): borda de
 * 2px, ativo com borda laranja e fundo laranja a 13%, raio 11,
 * altura mínima 42.
 */
@Composable
private fun FxModeButton(
    text: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .heightIn(min = 42.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(
                if (active) {
                    LenzOrange.copy(alpha = 0.13f)
                } else {
                    Color.White.copy(alpha = 0.08f)
                },
            )
            .border(
                2.dp,
                if (active) LenzOrange else Color.White.copy(alpha = 0.16f),
                RoundedCornerShape(11.dp),
            )
            .clickable { onClick() }
            .padding(horizontal = 9.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            color = if (active) Color.White else Color(0xFFD8DEE3),
            maxLines = 1,
        )
    }
}

/**
 * Gesto de ferramenta sobre a prévia está ativo? Folha aberta, aba
 * Ajustes e (Desfoque Radial/Pincel, ou Gradiente ligado com outra
 * ferramenta selecionada) — o fxMode() do palco do atual.
 */
private fun fxGestureActive(
    sheetOpen: Boolean,
    tab: EditorTab,
    selected: AdjustmentKind,
    adjustments: Adjustments,
): Boolean = sheetOpen && tab == EditorTab.ADJUST && (
    (selected == AdjustmentKind.BLUR &&
        adjustments.blurMode != BlurMode.TOTAL) ||
        (selected != AdjustmentKind.BLUR && adjustments.gradient != 0)
    )

/**
 * Overlay + gesto da ferramenta sobre a prévia (o peFxCanvas + os
 * gestos do palco do atual): círculo laranja do Radial (miolo branco
 * tracejado pela suavidade, ponto central e alça na borda — arrastar
 * perto da borda redimensiona, no resto move o centro), máscara do
 * Pincel em laranja a 0,32 (pintar mantém nítido, "Desfocar" apaga)
 * e linha tracejada branca do Gradiente com ponto laranja (arrastar
 * posiciona a transição, gradP 0..1).
 *
 * As coordenadas normalizadas do efeito valem sobre a FOTO, mas o
 * overlay cobre o cartão emoldurado inteiro — em moldura com faixa
 * (topo/base/lateral/capa) os dois não coincidem. A moldura expõe o
 * retângulo da foto no cartão ([FrameRenderer.photoRectInCard],
 * com o lado da faixa vindo de [frameOptions]): o gesto converte
 * cartão → foto (com clamp onde o estado é clampado) e o desenho
 * converte foto → cartão, então círculo/máscara/linha caem sobre a
 * foto. Em moldura de foto cheia o retângulo é o cartão inteiro e
 * o comportamento é o de antes, idêntico.
 */
@Composable
private fun BoxScope.FxPreviewOverlay(
    adjustments: Adjustments,
    selected: AdjustmentKind,
    brushErase: Boolean,
    frame: FrameRenderer,
    photoAspect: Float,
    frameOptions: FrameOptions,
    exif: ExifData?,
    logoChoice: LogoChoice,
    onAdjustmentsChange: (Adjustments) -> Unit,
) {
    // O gesto lê sempre o estado mais novo sem reiniciar o
    // pointerInput a cada movimento (senão o arraste cancelaria).
    val current by rememberUpdatedState(adjustments)
    val modeKey = when {
        selected == AdjustmentKind.BLUR &&
            adjustments.blurMode == BlurMode.RADIAL -> "radial"
        selected == AdjustmentKind.BLUR -> "brush"
        else -> "gradient"
    }
    // Retângulo da foto no cartão (frações do cartão); muda com a
    // moldura, o recorte (aspecto), o lado da faixa e — nas
    // molduras de faixa de conteúdo (Capsule/Centerpiece/
    // Signature) — com EXIF/logo, pela altura exata da faixa.
    // Entra na chave do gesto abaixo.
    val photoRect = frame.photoRectInCard(
        photoAspect, frameOptions, exif, logoChoice,
    )
    ComposeCanvas(
        modifier = Modifier
            // matchParentSize: cobre o cartão sem empurrar o tamanho
            // da caixa da prévia.
            .matchParentSize()
            .pointerInput(modeKey, brushErase, photoRect) {
                var radialResize = false
                var lastBrush: Offset? = null
                // Tamanho da foto em px dentro do cartão (largura,
                // altura) — base de raio/projeção, como o efeito.
                fun photoDimsPx(w: Float, h: Float): Offset =
                    Offset(photoRect.width * w, photoRect.height * h)
                // Posição do toque em coordenadas normalizadas da
                // foto (sem clamp; quem usa decide), ou null se a
                // foto não tem tamanho na tela.
                fun toPhoto(pos: Offset, w: Float, h: Float): Offset? {
                    val dims = photoDimsPx(w, h)
                    if (dims.x <= 0f || dims.y <= 0f) return null
                    return Offset(
                        (pos.x - photoRect.left * w) / dims.x,
                        (pos.y - photoRect.top * h) / dims.y,
                    )
                }
                fun paint(pos: Offset) {
                    val a = current
                    val raw = toPhoto(
                        pos, size.width.toFloat(), size.height.toFloat(),
                    ) ?: return
                    // Raio como fração da largura da foto, como o
                    // efeito rasteriza a máscara.
                    val radius = a.brushSize / 100f / 2f
                    val target = Offset(
                        raw.x.coerceIn(0f, 1f),
                        raw.y.coerceIn(0f, 1f),
                    )
                    val from = lastBrush ?: target
                    // Interpola entre o último ponto e este, pra
                    // traço rápido não virar pontilhado.
                    val dist = hypot(
                        target.x - from.x, target.y - from.y,
                    )
                    val step = max(0.004f, radius * 0.5f)
                    val count = max(1, (dist / step).roundToInt())
                    var strokes = a.brushStrokes
                    for (i in 1..count) {
                        if (strokes.size >= BrushPoint.MAX_POINTS) break
                        val t = i.toFloat() / count
                        strokes = strokes + BrushPoint(
                            x = from.x + (target.x - from.x) * t,
                            y = from.y + (target.y - from.y) * t,
                            radius = radius,
                            erase = brushErase,
                        )
                    }
                    lastBrush = target
                    if (strokes !== a.brushStrokes) {
                        onAdjustmentsChange(a.copy(brushStrokes = strokes))
                    }
                }
                fun applyDrag(pos: Offset) {
                    val a = current
                    val w = size.width.toFloat()
                    val h = size.height.toFloat()
                    val f = toPhoto(pos, w, h) ?: return
                    val dims = photoDimsPx(w, h)
                    val pw = dims.x
                    val ph = dims.y
                    val fx = f.x
                    val fy = f.y
                    when (modeKey) {
                        "radial" -> onAdjustmentsChange(
                            if (radialResize) {
                                // Raio como fração do lado menor da
                                // foto, como o efeito calcula.
                                val rr = hypot(
                                    (fx - a.radX) * pw, (fy - a.radY) * ph,
                                ) / min(pw, ph)
                                a.copy(radR = rr.coerceIn(0.08f, 0.9f))
                            } else {
                                a.copy(
                                    radX = fx.coerceIn(0f, 1f),
                                    radY = fy.coerceIn(0f, 1f),
                                )
                            },
                        )
                        "brush" -> paint(pos)
                        else -> {
                            // Gradiente: projeta o toque no eixo
                            // (cos, sin) sobre as dimensões da foto —
                            // a conta do gesto de lá.
                            val ang = a.gradientAngle * Math.PI / 180.0
                            val ux = cos(ang).toFloat()
                            val uy = sin(ang).toFloat()
                            val t = ((fx - 0.5f) * ux * pw +
                                (fy - 0.5f) * uy * ph) /
                                max(1f, abs(pw * ux) + abs(ph * uy)) + 0.5f
                            onAdjustmentsChange(
                                a.copy(
                                    gradientPosition = t.coerceIn(0f, 1f),
                                ),
                            )
                        }
                    }
                }
                detectDragGestures(
                    onDragStart = { offset ->
                        val a = current
                        if (modeKey == "radial") {
                            val w = size.width.toFloat()
                            val h = size.height.toFloat()
                            val f = toPhoto(offset, w, h)
                            if (f != null) {
                                // Perto da borda (26px de lá)
                                // redimensiona; no resto, move o
                                // centro. Distância em px da foto.
                                val dims = photoDimsPx(w, h)
                                val dEdge = abs(
                                    hypot(
                                        (f.x - a.radX) * dims.x,
                                        (f.y - a.radY) * dims.y,
                                    ) - a.radR * min(dims.x, dims.y),
                                )
                                radialResize = dEdge < 28.dp.toPx()
                            }
                        }
                        if (modeKey == "brush") {
                            lastBrush = null
                            paint(offset)
                        }
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        applyDrag(change.position)
                    },
                    onDragEnd = { lastBrush = null },
                    onDragCancel = { lastBrush = null },
                )
            },
    ) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@ComposeCanvas
        // Retângulo da foto em px dentro do cartão; todo desenho
        // abaixo converte foto → cartão por ele.
        val px0 = photoRect.left * w
        val py0 = photoRect.top * h
        val pw = photoRect.width * w
        val ph = photoRect.height * h
        if (pw <= 0f || ph <= 0f) return@ComposeCanvas
        fun photoPoint(x: Float, y: Float): Offset =
            Offset(px0 + x * pw, py0 + y * ph)
        when (modeKey) {
            "radial" -> {
                val center = photoPoint(adjustments.radX, adjustments.radY)
                val r = adjustments.radR * min(pw, ph)
                val soft = 0.15f +
                    (adjustments.selFeather / 100f) * 0.85f
                drawCircle(
                    LenzOrange, r, center,
                    style = Stroke(width = max(2f, w * 0.004f)),
                )
                drawCircle(
                    Color.White.copy(alpha = 0.75f),
                    r * (1f - soft / 2f), center,
                    style = Stroke(width = 1f),
                )
                drawCircle(
                    LenzOrange, max(3f, w * 0.006f), center,
                )
                drawCircle(
                    LenzOrange, max(4f, w * 0.009f),
                    Offset(center.x + r, center.y),
                )
            }
            "brush" -> {
                if (adjustments.brushStrokes.isNotEmpty()) {
                    // Camada própria pra o traço "Desfocar" apagar a
                    // máscara desenhada (BlendMode.Clear), como o
                    // destination-out de lá.
                    with(drawContext.canvas) {
                        // Alfa 0,32 na camada inteira (o globalAlpha
                        // de lá): traços opacos dentro dela saturam
                        // sem escurecer onde se sobrepõem.
                        saveLayer(
                            Rect(0f, 0f, w, h),
                            ComposePaint().apply { alpha = 0.32f },
                        )
                    }
                    var prev: BrushPoint? = null
                    for (point in adjustments.brushStrokes) {
                        val center = photoPoint(point.x, point.y)
                        // Raio como fração da largura da foto.
                        val radiusPx = max(1f, point.radius * pw)
                        val blend = if (point.erase) {
                            BlendMode.Clear
                        } else {
                            BlendMode.SrcOver
                        }
                        val p = prev
                        if (p != null && p.erase == point.erase) {
                            drawLine(
                                LenzOrange,
                                photoPoint(p.x, p.y), center,
                                strokeWidth = radiusPx * 2f,
                                cap = StrokeCap.Round,
                                blendMode = blend,
                            )
                        }
                        drawCircle(
                            LenzOrange,
                            radiusPx, center, blendMode = blend,
                        )
                        prev = point
                    }
                    drawContext.canvas.restore()
                }
            }
            else -> {
                val ang = adjustments.gradientAngle * Math.PI / 180.0
                val ux = cos(ang).toFloat()
                val uy = sin(ang).toFloat()
                // Eixo e ponto sobre a foto (não o cartão): mesmo
                // l/centro que o efeito usa no bitmap da foto.
                val l = (abs(pw * ux) + abs(ph * uy)) / 2f
                val pos = adjustments.gradientPosition
                val px = px0 + pw / 2f + ux * l * (2f * pos - 1f)
                val py = py0 + ph / 2f + uy * l * (2f * pos - 1f)
                drawLine(
                    Color.White.copy(alpha = 0.9f),
                    Offset(px - (-uy) * l, py - ux * l),
                    Offset(px + (-uy) * l, py + ux * l),
                    strokeWidth = max(1.5f, w * 0.003f),
                    pathEffect = PathEffect.dashPathEffect(
                        floatArrayOf(8.dp.toPx(), 6.dp.toPx()),
                    ),
                )
                drawCircle(
                    LenzOrange, max(4f, w * 0.009f), Offset(px, py),
                )
            }
        }
    }
}

/** Painel de efeito (.fx-panel) sob a esteira de Ajustes. */
@Composable
private fun FxPanel(
    title: String,
    note: String,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 10.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(LenzSurface)
            .border(
                1.dp, Color.White.copy(alpha = 0.08f),
                RoundedCornerShape(20.dp),
            )
            .padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 4.dp),
    ) {
        Text(
            title,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
        )
        Spacer(Modifier.height(10.dp))
        content()
        if (note.isNotEmpty()) {
            Text(
                note,
                fontSize = 12.sp,
                lineHeight = 18.6.sp,
                color = LenzTextSecondary,
                modifier = Modifier.padding(top = 2.dp, bottom = 10.dp),
            )
        }
    }
}

/** Linha rótulo + valor + slider dos painéis de efeito. */
@Composable
private fun FxSliderRow(
    label: String,
    value: Int,
    range: IntRange,
    suffix: String = "",
    onValueChange: (Int) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.weight(1f),
        )
        Text(
            "$value$suffix",
            fontSize = 12.sp,
            fontFamily = PlexMonoFamily,
            fontWeight = FontWeight.Medium,
            color = LenzTextSecondary,
        )
    }
    Spacer(Modifier.height(6.dp))
    LenzSlider(
        value = value.toFloat(),
        onValueChange = { onValueChange(it.roundToInt()) },
        valueRange = range.first.toFloat()..range.last.toFloat(),
        modifier = Modifier.fillMaxWidth(),
        label = label,
        stateDescription = "$value$suffix",
    )
    Spacer(Modifier.height(12.dp))
}

/**
 * Ícones de linha da esteira de Ajustes, desenhados como os SVG do
 * app atual (PE_TOOLS): Realçar (faíscas), Brilho (sol), Contraste,
 * Saturação (gota), Temperatura (termômetro), Verde-Magenta (dois
 * círculos), Vinheta (retângulos), Granulado (pontos), Gradiente
 * (triângulo cheio), Exposição (círculo meio-cheio), Nitidez
 * (triângulo); Sombras/Realces no mesmo traço.
 */
@Composable
private fun AdjustmentIcon(
    kind: AdjustmentKind,
    color: Color,
    modifier: Modifier = Modifier,
) {
    ComposeCanvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(
            width = w * 0.088f,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        fun pt(x: Float, y: Float) =
            androidx.compose.ui.geometry.Offset(w * x / 24f, h * y / 24f)
        fun line(x1: Float, y1: Float, x2: Float, y2: Float) =
            drawLine(color, pt(x1, y1), pt(x2, y2), stroke.width, StrokeCap.Round)
        fun circle(cx: Float, cy: Float, r: Float, filled: Boolean = false) =
            drawCircle(
                color, w * r / 24f, pt(cx, cy),
                style = if (filled) {
                    androidx.compose.ui.graphics.drawscope.Fill
                } else {
                    stroke
                },
            )
        fun halfCircle(right: Boolean) {
            val path = Path().apply {
                moveTo(w / 2f, h * 3.5f / 24f)
                arcTo(
                    androidx.compose.ui.geometry.Rect(
                        pt(3.5f, 3.5f), pt(20.5f, 20.5f),
                    ),
                    startAngleDegrees = -90f,
                    sweepAngleDegrees = if (right) 180f else -180f,
                    forceMoveTo = false,
                )
                close()
            }
            drawPath(path, color, style = androidx.compose.ui.graphics.drawscope.Fill)
        }
        when (kind) {
            AdjustmentKind.ENHANCE -> {
                val star = Path().apply {
                    moveTo(w * 12f / 24f, h * 3f / 24f)
                    lineTo(w * 13.9f / 24f, h * 8.1f / 24f)
                    lineTo(w * 19f / 24f, h * 10f / 24f)
                    lineTo(w * 13.9f / 24f, h * 11.9f / 24f)
                    lineTo(w * 12f / 24f, h * 17f / 24f)
                    lineTo(w * 10.1f / 24f, h * 11.9f / 24f)
                    lineTo(w * 5f / 24f, h * 10f / 24f)
                    lineTo(w * 10.1f / 24f, h * 8.1f / 24f)
                    close()
                }
                drawPath(star, color, style = stroke)
                val small = Path().apply {
                    moveTo(w * 18.5f / 24f, h * 15.5f / 24f)
                    lineTo(w * 19.3f / 24f, h * 17.7f / 24f)
                    lineTo(w * 21.5f / 24f, h * 18.5f / 24f)
                    lineTo(w * 19.3f / 24f, h * 19.3f / 24f)
                    lineTo(w * 18.5f / 24f, h * 21.5f / 24f)
                    lineTo(w * 17.7f / 24f, h * 19.3f / 24f)
                    lineTo(w * 15.5f / 24f, h * 18.5f / 24f)
                    lineTo(w * 17.7f / 24f, h * 17.7f / 24f)
                    close()
                }
                drawPath(small, color, style = stroke)
            }
            AdjustmentKind.EXPOSURE -> {
                circle(12f, 12f, 8.5f)
                halfCircle(right = false)
                line(12f, 7.5f, 12f, 16.5f)
            }
            AdjustmentKind.CONTRAST -> {
                circle(12f, 12f, 8.5f)
                halfCircle(right = true)
            }
            AdjustmentKind.SATURATION -> {
                val drop = Path().apply {
                    moveTo(w * 12f / 24f, h * 3f / 24f)
                    cubicTo(
                        w * 15.2f / 24f, h * 7.1f / 24f,
                        w * 18f / 24f, h * 10.3f / 24f,
                        w * 18f / 24f, h * 13.2f / 24f,
                    )
                    arcTo(
                        androidx.compose.ui.geometry.Rect(
                            pt(6f, 7.2f), pt(18f, 19.2f),
                        ),
                        startAngleDegrees = 0f,
                        sweepAngleDegrees = 180f,
                        forceMoveTo = false,
                    )
                    cubicTo(
                        w * 6f / 24f, h * 10.3f / 24f,
                        w * 8.8f / 24f, h * 7.1f / 24f,
                        w * 12f / 24f, h * 3f / 24f,
                    )
                    close()
                }
                drawPath(drop, color, style = stroke)
            }
            AdjustmentKind.TEMPERATURE -> {
                val thermo = Path().apply {
                    moveTo(w * 10f / 24f, h * 13.3f / 24f)
                    lineTo(w * 10f / 24f, h * 4f / 24f)
                    arcTo(
                        androidx.compose.ui.geometry.Rect(
                            pt(10f, 2f), pt(14f, 6f),
                        ),
                        startAngleDegrees = 180f,
                        sweepAngleDegrees = 180f,
                        forceMoveTo = false,
                    )
                    lineTo(w * 14f / 24f, h * 13.3f / 24f)
                    arcTo(
                        androidx.compose.ui.geometry.Rect(
                            pt(7.5f, 13f), pt(16.5f, 22f),
                        ),
                        startAngleDegrees = -50f,
                        sweepAngleDegrees = 280f,
                        forceMoveTo = false,
                    )
                    close()
                }
                drawPath(thermo, color, style = stroke)
                circle(12f, 17.5f, 1.4f, filled = true)
            }
            AdjustmentKind.TINT -> {
                circle(9f, 12f, 6.5f)
                circle(15f, 12f, 6.5f)
            }
            AdjustmentKind.SHADOWS -> {
                circle(12f, 12f, 8.5f)
                val moon = Path().apply {
                    moveTo(w * 15.5f / 24f, h * 5.5f / 24f)
                    arcTo(
                        androidx.compose.ui.geometry.Rect(
                            pt(6f, 5.5f), pt(19f, 18.5f),
                        ),
                        startAngleDegrees = -60f,
                        sweepAngleDegrees = 240f,
                        forceMoveTo = false,
                    )
                    arcTo(
                        androidx.compose.ui.geometry.Rect(
                            pt(9f, 3.5f), pt(22f, 20.5f),
                        ),
                        startAngleDegrees = 120f,
                        sweepAngleDegrees = -240f,
                        forceMoveTo = false,
                    )
                    close()
                }
                drawPath(moon, color, style = stroke)
            }
            AdjustmentKind.BRIGHTNESS -> {
                circle(12f, 12f, 4f)
                line(12f, 2f, 12f, 4.5f); line(12f, 19.5f, 12f, 22f)
                line(2f, 12f, 4.5f, 12f); line(19.5f, 12f, 22f, 12f)
                line(4.9f, 4.9f, 6.7f, 6.7f); line(17.3f, 17.3f, 19.1f, 19.1f)
                line(19.1f, 4.9f, 17.3f, 6.7f); line(6.7f, 17.3f, 4.9f, 19.1f)
            }
            AdjustmentKind.VIGNETTE -> {
                drawRect(
                    color, pt(3.5f, 5f),
                    androidx.compose.ui.geometry.Size(w * 17f / 24f, h * 14f / 24f),
                    style = stroke,
                )
                // Retângulo interno tracejado, como o SVG de lá.
                val dash = androidx.compose.ui.graphics.PathEffect
                    .dashPathEffect(floatArrayOf(w * 2.5f / 24f, w * 2.5f / 24f))
                drawRect(
                    color, pt(7.5f, 8.5f),
                    androidx.compose.ui.geometry.Size(w * 9f / 24f, h * 7f / 24f),
                    style = Stroke(
                        width = stroke.width, cap = StrokeCap.Round,
                        pathEffect = dash,
                    ),
                )
            }
            AdjustmentKind.BLUR -> {
                // Pontos esparsos do SVG de lá, com opacidades.
                listOf(
                    Triple(8f, 9f, 1f), Triple(15f, 8f, 0.65f),
                    Triple(12f, 14f, 0.8f), Triple(18f, 14.5f, 0.4f),
                    Triple(6f, 16f, 0.5f),
                ).forEach { (x, y, a) ->
                    drawCircle(
                        color.copy(alpha = a), w * 1.3f / 24f, pt(x, y),
                        style = androidx.compose.ui.graphics.drawscope.Fill,
                    )
                }
            }
            AdjustmentKind.GRAIN -> {
                listOf(
                    5f to 5f, 12f to 4f, 19f to 5f, 8f to 10f, 16f to 11f,
                    5f to 16f, 12f to 15f, 19f to 17f, 8f to 20f, 16f to 20f,
                ).forEach { (x, y) -> circle(x, y, 1.1f, filled = true) }
            }
            AdjustmentKind.GRADIENT -> {
                val tri = Path().apply {
                    moveTo(w * 4f / 24f, h * 4f / 24f)
                    lineTo(w * 4f / 24f, h * 20f / 24f)
                    lineTo(w * 20f / 24f, h * 20f / 24f)
                    close()
                }
                drawPath(
                    tri, color.copy(alpha = 0.85f),
                    style = androidx.compose.ui.graphics.drawscope.Fill,
                )
                drawPath(tri, color, style = stroke)
            }
            AdjustmentKind.SHARPNESS -> {
                line(4f, 20f, 12f, 4f)
                line(12f, 4f, 20f, 20f)
                line(7.5f, 14f, 16.5f, 14f)
            }
            AdjustmentKind.HIGHLIGHTS -> {
                val star = Path().apply {
                    moveTo(w * 12f / 24f, h * 3.5f / 24f)
                    lineTo(w * 14.6f / 24f, h * 9.2f / 24f)
                    lineTo(w * 20.5f / 24f, h * 9.8f / 24f)
                    lineTo(w * 16f / 24f, h * 13.8f / 24f)
                    lineTo(w * 17.4f / 24f, h * 19.5f / 24f)
                    lineTo(w * 12f / 24f, h * 16.4f / 24f)
                    lineTo(w * 6.6f / 24f, h * 19.5f / 24f)
                    lineTo(w * 8f / 24f, h * 13.8f / 24f)
                    lineTo(w * 3.5f / 24f, h * 9.8f / 24f)
                    lineTo(w * 9.4f / 24f, h * 9.2f / 24f)
                    close()
                }
                drawPath(star, color, style = stroke)
            }
        }
    }
}

/**
 * Aba Filtros, como no app atual: categorias em texto
 * (Básico/Retrato/Paisagem/Momento/Mais), esteira de miniaturas com a
 * própria foto já filtrada (incluindo o Tom/Cor guardado de cada um) e
 * painel **Tom/Cor** sob demanda — abre tocando de novo na miniatura selecionada, fecha no ✕, ao trocar de filtro
 * ou de categoria. Sem slider de intensidade, como lá.
 */
@Composable
private fun FiltersTabContent(
    strings: UiStrings,
    language: AppLanguage,
    photoBitmap: Bitmap?,
    selectedFilter: PhotoFilter,
    tones: Map<String, FilterTone>,
    onFilterSelected: (PhotoFilter) -> Unit,
    onToneChange: (String, FilterTone) -> Unit,
) {
    val rc = roundCStrings(language)
    // Abre já na categoria do filtro ativo, como lá.
    var category by remember(selectedFilter.id) {
        mutableStateOf(selectedFilter.category)
    }
    var toneOpen by remember(selectedFilter.id) { mutableStateOf(false) }
    val thumbnail = remember(photoBitmap) {
        photoBitmap?.let { bmp ->
            val targetWidth = 192
            if (bmp.width <= targetWidth) bmp
            else Bitmap.createScaledBitmap(
                bmp, targetWidth,
                (bmp.height.toFloat() * targetWidth / bmp.width).roundToInt().coerceAtLeast(1),
                true,
            )
        }
    }
    val thumbFilters = remember(tones) {
        FilterCatalog.filters.associate { filter ->
            val matrix = filter.matrixWith(tones[filter.id] ?: FilterTone.Zero)
            filter.id to if (matrix.isIdentityColorMatrix()) null
            else ColorFilter.colorMatrix(ColorMatrix(matrix))
        }
    }

    SectionHead(
        strings.editorTabs[2],
        filterDisplayName(
            selectedFilter.id, selectedFilter.displayName, language,
        ),
    )
    // Tom/Cor aberto sobe sobre o painel (vídeo/Apple/Xiaomi):
    // categorias+esteira saem, pad entra deslizando — sem rolar.
    AnimatedVisibility(
        visible = !toneOpen,
        enter = fadeIn(tween(200)) + expandVertically(tween(260, easing = LenzEaseInOut)),
        exit = fadeOut(tween(150)) + shrinkVertically(tween(250)),
    ) {
    Column {
    // Categorias em texto (.pe-style-cats).
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .edgeFadeHorizontal(20.dp)
            .horizontalScroll(rememberScrollState())
            .padding(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        FilterCategory.entries.forEachIndexed { index, cat ->
            Text(
                rc.filterCategories[index],
                fontSize = 14.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (cat == category) Color.White else LenzTextSecondary,
                modifier = Modifier
                    .pressSpring(0.92f)
                    .clickable {
                        category = cat
                        toneOpen = false
                    }
                    .heightIn(min = 34.dp)
                    .padding(vertical = 4.dp),
            )
        }
    }
    BeltPill {
    LazyRow(
        modifier = Modifier.fillMaxWidth().edgeFadeHorizontal(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            horizontal = 4.dp, vertical = 2.dp,
        ),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(FilterCatalog.inCategory(category), key = { it.id }) { filter ->
            val selected = filter.id == selectedFilter.id
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(84.dp),
            ) {
                Box(
                    modifier = Modifier
                        .pressSpring(0.92f)
                        .size(width = 84.dp, height = 66.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(LenzSurfaceVariant)
                        .then(
                            if (selected) Modifier.border(
                                2.dp, LenzOrange, RoundedCornerShape(18.dp),
                            ) else Modifier,
                        )
                        .clickable {
                            if (selected) toneOpen = true
                            else onFilterSelected(filter)
                        },
                ) {
                    if (thumbnail != null) {
                        Image(
                            bitmap = thumbnail.asImageBitmap(),
                            contentDescription = filterDisplayName(filter.id, filter.displayName, language),
                            contentScale = ContentScale.Crop,
                            colorFilter = thumbFilters[filter.id],
                            modifier = Modifier.fillMaxSize()
                                .clip(RoundedCornerShape(18.dp)),
                        )
                    }
                    if (selected) {
                        // Morph (vídeo do Flavio): o filtro ativo vira
                        // botão de ajustes — faixa com sliders; tocar
                        // de novo abre o Tom/Cor 2D.
                        Row(
                            modifier = Modifier.align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp))
                                .background(Color.Black.copy(alpha = 0.55f))
                                .padding(vertical = 3.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            EditorIcon("edit", LenzOrange, Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "${rc.tone}/${rc.color}",
                                fontSize = 9.5.sp, fontWeight = FontWeight.Bold,
                                color = Color.White, maxLines = 1,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    filterDisplayName(filter.id, filter.displayName, language),
                    fontSize = 11.5.sp,
                    lineHeight = 14.95.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (selected) Color.White else Color(0xFFD8DEE3),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
    }
    }
    }

    AnimatedVisibility(
        visible = toneOpen,
        enter = slideInVertically(tween(280, easing = LenzEaseOut)) { it / 2 } +
            fadeIn(tween(220)) + expandVertically(tween(280, easing = LenzEaseInOut)),
        exit = slideOutVertically(tween(220, easing = LenzEaseIn)) { it / 2 } +
            fadeOut(tween(160)) + shrinkVertically(tween(220, easing = LenzEaseInOut)),
    ) {
    if (toneOpen) {
        val tone = tones[selectedFilter.id] ?: FilterTone.Zero
        Spacer(Modifier.height(8.dp))
        // Painel Tom/Cor (.pe-tone): grade arrastável + sliders.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF0E151A))
                .border(1.dp, Color(0xFF22303A), RoundedCornerShape(20.dp))
                .padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 6.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    filterDisplayName(
                        selectedFilter.id, selectedFilter.displayName, language,
                    ),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    "${rc.tone} ${tone.tone} · ${rc.color} ${tone.color}",
                    fontSize = 12.5.sp,
                    color = Color(0xFF9FB4C0),
                )
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF1D2A33))
                        .border(1.dp, Color(0xFF2E4350), RoundedCornerShape(50))
                        .clickable {
                            onToneChange(selectedFilter.id, FilterTone.Zero)
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(
                        rc.zero,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFDBE7EE),
                    )
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1D2A33))
                        .border(1.dp, Color(0xFF2E4350), CircleShape)
                        .clickable { toneOpen = false },
                    contentAlignment = Alignment.Center,
                ) {
                    Text("✕", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDBE7EE))
                }
            }
            Spacer(Modifier.height(10.dp))
            // Pad Tom/Cor imersivo (conceito do Flavio 2026-12-15):
            // gradiente teal, grade de pontos, pontos acesos em
            // máscara radial ao redor do thumb, crosshair, thumb
            // que cresce no arrasto e ímã no centro com háptico.
            // Eixos preservados: horizontal = Cor, vertical = Tom.
            var padDragging by remember { mutableStateOf(false) }
            var padSnapped by remember { mutableStateOf(tone.isZero) }
            val padHaptics = rememberTickHaptics("tone-pad" to selectedFilter.id)
            val thumbScale by animateFloatAsState(
                targetValue = if (padDragging) 1.35f else 1f,
                animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
                label = "toneThumbScale",
            )
            fun emitPad(x: Float, y: Float, w: Int, h: Int) {
                if (w == 0 || h == 0) return
                var fx = (x / w).coerceIn(0f, 1f)
                var fy = (y / h).coerceIn(0f, 1f)
                // Ímã no centro (valor 0): raio ~10dp.
                val dx = (fx - 0.5f) * w
                val dy = (fy - 0.5f) * h
                val near = kotlin.math.hypot(dx, dy) < 28f
                if (near) { fx = 0.5f; fy = 0.5f }
                if (near && !padSnapped) padHaptics.snap()
                padSnapped = near
                onToneChange(
                    selectedFilter.id,
                    FilterTone(
                        tone = ((0.5f - fy) * 200).roundToInt(),
                        color = ((fx - 0.5f) * 200).roundToInt(),
                    ),
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            listOf(Color(0xFF68B0C0), Color(0xFF245060)),
                        ),
                    )
                    .pointerInput(selectedFilter.id) {
                        detectTapGestures(
                            onPress = { offset ->
                                padDragging = true
                                emitPad(offset.x, offset.y, size.width, size.height)
                                tryAwaitRelease()
                                padDragging = false
                            },
                        )
                    }
                    .pointerInput(selectedFilter.id) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                padDragging = true
                                emitPad(offset.x, offset.y, size.width, size.height)
                            },
                            onDragEnd = { padDragging = false },
                            onDragCancel = { padDragging = false },
                        ) { change, _ ->
                            change.consume()
                            emitPad(
                                change.position.x, change.position.y,
                                size.width, size.height,
                            )
                        }
                    },
            ) {
                ComposeCanvas(modifier = Modifier.fillMaxSize()) {
                    val thumbX = (tone.color + 100) / 200f * size.width
                    val thumbY = (100 - tone.tone) / 200f * size.height
                    val spacing = 27.dp.toPx() / 2.2f
                    val litRadius = 80.dp.toPx()
                    var gx = spacing / 2
                    while (gx < size.width) {
                        var gy = spacing / 2
                        while (gy < size.height) {
                            val d = kotlin.math.hypot(gx - thumbX, gy - thumbY)
                            val lit = (1f - d / litRadius).coerceIn(0f, 1f)
                            val alpha = 0.35f + 0.65f * lit * lit
                            val r = (1.1f + 1.1f * lit).dp.toPx() / 2
                            drawCircle(
                                Color.White.copy(alpha = alpha),
                                r,
                                androidx.compose.ui.geometry.Offset(gx, gy),
                            )
                            gy += spacing
                        }
                        gx += spacing
                    }
                    // Crosshair central.
                    drawLine(
                        Color.White.copy(alpha = 0.5f),
                        androidx.compose.ui.geometry.Offset(size.width / 2, 0f),
                        androidx.compose.ui.geometry.Offset(size.width / 2, size.height),
                        1f,
                    )
                    drawLine(
                        Color.White.copy(alpha = 0.5f),
                        androidx.compose.ui.geometry.Offset(0f, size.height / 2),
                        androidx.compose.ui.geometry.Offset(size.width, size.height / 2),
                        1f,
                    )
                    // Halo + thumb.
                    drawCircle(
                        Color.White.copy(alpha = 0.18f),
                        26.dp.toPx() * thumbScale,
                        androidx.compose.ui.geometry.Offset(thumbX, thumbY),
                    )
                    drawCircle(
                        Color.White.copy(alpha = 0.35f),
                        13.dp.toPx() * thumbScale,
                        androidx.compose.ui.geometry.Offset(thumbX, thumbY),
                    )
                    drawCircle(
                        Color.White,
                        13.dp.toPx() * thumbScale,
                        androidx.compose.ui.geometry.Offset(thumbX, thumbY),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(
                            width = 3.dp.toPx(),
                        ),
                    )
                }
            }
            ToneSliderRow(rc.tone, tone.tone) {
                onToneChange(selectedFilter.id, tone.copy(tone = it))
            }
            ToneSliderRow(rc.color, tone.color) {
                onToneChange(selectedFilter.id, tone.copy(color = it))
            }
            Text(
                rc.toneHint,
                fontSize = 12.sp,
                color = LenzTextSecondary,
                modifier = Modifier.padding(bottom = 6.dp),
            )
        }
    }
    }
    Spacer(Modifier.height(6.dp))
}

/**
 * Régua do editor novo (referência galeria): marcas verticais,
 * marca central/valor em laranja, arrastar ou tocar ajusta.
 * Valor mapeado linearmente na faixa; centro da faixa = marca
 * laranja quando a faixa é simétrica.
 */
@Composable
private fun RulerSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
    label: String? = null,
    stateDescription: String? = null,
) {
    val currentOnChange by rememberUpdatedState(onValueChange)
    // Tique háptico ao cruzar as 41 marcas da régua (zero = detente
    // firme), respeitando o feedback tátil do sistema. Chaveado por
    // faixa+rótulo: trocar de ferramenta não herda a marca anterior.
    val tickHaptics = rememberTickHaptics(valueRange to label)
    fun emitValue(newValue: Float) {
        tickHaptics.onValue(newValue, valueRange)
        currentOnChange(newValue)
    }
    Box(
        modifier = modifier
            .semantics {
                if (label != null) contentDescription = label
                this.stateDescription = stateDescription ?: value.roundToInt().toString()
            }
            .pointerInput(valueRange, label) {
                fun emit(x: Float) {
                    val f = (x / size.width).coerceIn(0f, 1f)
                    emitValue(
                        valueRange.start + f * (valueRange.endInclusive - valueRange.start),
                    )
                }
                // Aplica ao PRESSIONAR, não ao soltar: tocar na régua
                // respondia só no fim do toque (sensação de atraso).
                detectTapGestures(onPress = {
                    emit(it.x)
                    tryAwaitRelease()
                })
            }
            .pointerInput(valueRange, label) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val f = (change.position.x / size.width).coerceIn(0f, 1f)
                    emitValue(
                        valueRange.start + f * (valueRange.endInclusive - valueRange.start),
                    )
                }
            },
    ) {
        ComposeCanvas(modifier = Modifier.fillMaxSize()) {
            val span = valueRange.endInclusive - valueRange.start
            val frac = if (span == 0f) 0f else
                ((value - valueRange.start) / span).coerceIn(0f, 1f)
            val ticks = 41
            for (i in 0 until ticks) {
                val x = size.width * i / (ticks - 1)
                val major = i % 5 == 0
                val h = if (major) size.height * 0.62f else size.height * 0.38f
                val y0 = (size.height - h) / 2f
                drawLine(
                    Color.White.copy(alpha = if (major) 0.55f else 0.28f),
                    Offset(x, y0), Offset(x, y0 + h),
                    strokeWidth = if (major) 2f else 1.4f,
                    cap = StrokeCap.Round,
                )
            }
            // Indicador do valor: marca laranja alta.
            val vx = size.width * frac
            drawLine(
                LenzOrange, Offset(vx, 0f), Offset(vx, size.height),
                strokeWidth = 3f, cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun ToneSliderRow(label: String, value: Int, onValueChange: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFFE8EEF1),
            modifier = Modifier.width(44.dp),
        )
        LenzSlider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.roundToInt()) },
            valueRange = -100f..100f,
            modifier = Modifier.weight(1f),
            label = label,
            stateDescription = "$value",
        )
        Text(
            "$value",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.width(36.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.End,
        )
    }
}


/**
 * Aba Logo: grade de marcas (LenzFrame primeiro, depois smartphones e
 * câmeras) em quadradinhos brancos como no app atual (.logo-grid:
 * 4 colunas, gap 8, sem teto de altura — quem rola é a folha),
 * selecionada com borda laranja e anel rgba(255,122,0,.35). Sem
 * botão "nenhum logo" e sem sliders de tamanho/opacidade, como lá:
 * desligar é no interruptor "Mostrar logo" e os valores persistidos
 * de tamanho/opacidade seguem valendo no desenho. A logo entra nas
 * molduras nas cores originais, no lugar do selo — e a escolha persiste.
 */
@Composable
private fun LogoTabContent(
    strings: UiStrings,
    language: AppLanguage,
    choice: LogoChoice,
    onChoiceChange: (LogoChoice) -> Unit,
) {
    val rc = roundCStrings(language)
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        SwitchRow(rc.showLogo, choice.showLogo) {
            onChoiceChange(choice.copy(showLogo = it))
        }
    }
    SectionHead(strings.editorTabs[5])
    Spacer(Modifier.height(10.dp))
    // Linhas de 4 fluindo na rolagem da folha (nada de grade com
    // altura fixa prendendo o gesto, como a LazyVerticalGrid fazia).
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        LogoCatalog.logos.chunked(4).forEach { rowLogos ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowLogos.forEach { logo ->
                    val selected =
                        logo.id == choice.logo.id && !choice.noneSelected
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .pressSpring(0.90f)
                            .aspectRatio(1.02f)
                            .drawBehind {
                                // box-shadow: 0 0 0 2px
                                // rgba(255,122,0,.35) da selecionada:
                                // retângulo arredondado 2dp maior
                                // atrás do tile, sem mexer no layout.
                                if (selected) {
                                    val ring = 2.dp.toPx()
                                    drawRoundRect(
                                        color = LenzOrange.copy(alpha = 0.35f),
                                        topLeft = Offset(-ring, -ring),
                                        size = androidx.compose.ui.geometry.Size(
                                            size.width + ring * 2,
                                            size.height + ring * 2,
                                        ),
                                        cornerRadius =
                                            androidx.compose.ui.geometry.CornerRadius(
                                                16.dp.toPx(),
                                            ),
                                    )
                                }
                            }
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White)
                            .border(
                                2.dp,
                                if (selected) LenzOrange else Color.Transparent,
                                RoundedCornerShape(14.dp),
                            )
                            .clickable {
                                // Escolher uma marca religa o mostrar,
                                // como lá. Tamanho/opacidade
                                // persistidos ficam como estão.
                                onChoiceChange(
                                    choice.copy(
                                        logo = logo,
                                        noneSelected = false,
                                        showLogo = true,
                                    ),
                                )
                            }
                            .padding(horizontal = 7.dp, vertical = 9.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        LogoImage(logo)
                    }
                }
                // Última linha incompleta: espaços vazios mantêm o
                // tamanho dos tiles das outras linhas.
                repeat(4 - rowLogos.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }

    Spacer(Modifier.height(12.dp))

    // Nome do selecionado (.logo-none-row, sem botão, como lá).
    Text(
        if (choice.noneSelected) {
            rc.noLogoSelected
        } else {
            rc.logoSelectedName(choice.logo.name)
        },
        fontSize = 13.sp,
        color = LenzTextSecondary,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
    )
    Spacer(Modifier.height(6.dp))
}

/** Desenha a logo (SVG fiel, cores originais) cabendo no quadradinho. */
@Composable
private fun LogoImage(logo: BrandLogo) {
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

@Composable
private fun LogoSliderRow(
    label: String,
    value: Int,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Int) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.weight(1f))
        Text("$value%", fontSize = 15.sp, color = LenzOrange, fontWeight = FontWeight.Bold)
    }
    LenzSlider(
        value = value.toFloat(),
        onValueChange = { onValueChange(it.roundToInt()) },
        valueRange = valueRange,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
        label = label,
        stateDescription = "$value%",
    )
}

/**
 * Aba Parâmetros: interruptores (EXIF/data/localização) e edição manual
 * dos dados da foto, como no app atual. Campo igual ao EXIF usa o EXIF;
 * editar muda a moldura na hora, apagar esconde e o ↺ volta ao EXIF.
 */
@Composable
private fun ParamsTabContent(
    strings: UiStrings,
    language: AppLanguage,
    params: ManualParams,
    originalExif: ExifData?,
    onParamsChange: (ManualParams) -> Unit,
) {
    val rd = roundDStrings(language)
    // Sem rolagem própria: quem rola é a folha (scroll único, que
    // reseta por aba). A rolagem aninhada com teto de 360 prendia
    // o gesto e cortava o conteúdo com a folha expandida.
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
    ) {
        SectionHeadInline(strings.editorTabs[6])
        SwitchRow(strings.showExif, params.showExif) {
            onParamsChange(params.copy(showExif = it))
        }
        SwitchRow(strings.showDate, params.showDate) {
            onParamsChange(params.copy(showDate = it))
        }
        SwitchRow(strings.showLocation, params.showLocation) {
            onParamsChange(params.copy(showLocation = it))
        }
        SectionTitleWeb(strings.editManually)
        ParamField(
            label = strings.deviceModel, value = params.device,
            placeholder = "Ex: vivo X90 Pro+",
            exifValue = originalExif?.deviceLabel ?: "",
            onValueChange = { onParamsChange(params.copy(device = it)) },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(Modifier.weight(1f)) {
                ParamField(
                    label = strings.focalLength, icon = ParamIcon.FOCAL,
                    value = params.focal,
                    placeholder = "50",
                    exifValue = originalExif?.focalValue ?: "",
                    onValueChange = { onParamsChange(params.copy(focal = it)) },
                )
            }
            Box(Modifier.weight(1f)) {
                ParamField(
                    label = strings.aperture, icon = ParamIcon.APERTURE,
                    value = params.aperture,
                    placeholder = "2.8",
                    exifValue = originalExif?.apertureValue ?: "",
                    onValueChange = { onParamsChange(params.copy(aperture = it)) },
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(Modifier.weight(1f)) {
                ParamField(
                    label = strings.shutterSpeed, icon = ParamIcon.SHUTTER,
                    value = params.shutter,
                    placeholder = "1/250",
                    exifValue = originalExif?.shutterValue ?: "",
                    onValueChange = { onParamsChange(params.copy(shutter = it)) },
                )
            }
            Box(Modifier.weight(1f)) {
                ParamField(
                    label = "ISO", icon = ParamIcon.ISO, value = params.iso,
                    placeholder = "100",
                    exifValue = originalExif?.isoValue ?: "",
                    onValueChange = { onParamsChange(params.copy(iso = it)) },
                )
            }
        }
        ParamField(
            label = strings.photoDate, value = params.date,
            placeholder = "05/12/2026",
            exifValue = originalExif?.dateLabel?.substringBefore(" ") ?: "",
            onValueChange = { onParamsChange(params.copy(date = it)) },
        )
        ParamField(
            label = strings.locationOnFrame, value = params.location,
            placeholder = originalExif?.gpsLabel ?: "Ex: Paris, France",
            exifValue = "",
            onValueChange = { onParamsChange(params.copy(location = it)) },
        )
        // Remover GPS ao exportar/compartilhar (optRemoveGps): só o
        // arquivo exportado perde as tags GPS; a moldura não muda.
        LenzSwitchRow(
            label = rd.removeGps,
            checked = params.removeGpsOnExport,
            note = rd.removeGpsNote,
        ) { onParamsChange(params.copy(removeGpsOnExport = it)) }
        // Dados lidos da foto (.exif-box): o EXIF como foi lido, em
        // mono sobre surface2 — conferir contra a foto de verdade.
        SectionTitleWeb(rd.readData)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(LenzSurfaceVariant)
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                .padding(14.dp),
        ) {
            Column {
                ExifList(strings, originalExif)
            }
        }
        Text(
            strings.paramsHint,
            fontSize = 12.sp,
            color = LenzTextSecondary,
            modifier = Modifier.padding(vertical = 8.dp),
        )
    }
}

/**
 * Aba Assinatura: mostrar/esconder, texto da assinatura, legenda e a
 * marca d'água sobre a foto (ativar, texto, tamanho, opacidade, cor,
 * sombra, mosaico, alinhamento e posição 3×3), como no app atual.
 */
@Composable
private fun SignatureTabContent(
    strings: UiStrings,
    language: AppLanguage,
    params: ManualParams,
    onParamsChange: (ManualParams) -> Unit,
    watermark: Watermark,
    onWatermarkChange: (Watermark) -> Unit,
    miniPreview: (@Composable () -> Unit)? = null,
) {
    val rc = roundCStrings(language)
    var pickingWatermarkColor by remember { mutableStateOf(false) }
    var pickingShadow by remember { mutableStateOf(false) }
    var pickingRepeat by remember { mutableStateOf(false) }
    // Idem Parâmetros: rolagem única da folha, sem teto interno.
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
    ) {
        SectionHeadInline(strings.editorTabs[4])
        SwitchRow(strings.showSignature, params.showAuthor) {
            onParamsChange(params.copy(showAuthor = it))
        }
        Spacer(Modifier.height(12.dp))
        ParamField(
            label = strings.signatureText, value = params.signature,
            placeholder = strings.yourNameOrAt,
            exifValue = null,
            onValueChange = { onParamsChange(params.copy(signature = it)) },
        )
        ParamField(
            label = strings.captionOptional, value = params.caption,
            placeholder = strings.captionPlaceholder,
            exifValue = null,
            onValueChange = { onParamsChange(params.copy(caption = it)) },
        )

        SectionTitleWeb(rc.watermarkSection)
        LenzSwitchRow(
            label = rc.watermarkEnable,
            checked = watermark.enabled,
            note = rc.watermarkEnableNote,
        ) { onWatermarkChange(watermark.copy(enabled = it)) }
        Spacer(Modifier.height(12.dp))
        ParamField(
            label = rc.watermarkText, value = watermark.text,
            placeholder = rc.watermarkPlaceholder,
            exifValue = null,
            onValueChange = { onWatermarkChange(watermark.copy(text = it)) },
        )
        // .row2: Tamanho/Opacidade lado a lado, gap 10.
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.weight(1f)) {
                WatermarkSliderField(
                    label = strings.size,
                    value = watermark.size,
                    valueText = "${watermark.size}",
                    valueRange = 14f..110f,
                ) { onWatermarkChange(watermark.copy(size = it)) }
            }
            Box(Modifier.weight(1f)) {
                WatermarkSliderField(
                    label = strings.opacity,
                    value = watermark.opacityPercent,
                    valueText = "${watermark.opacityPercent}%",
                    valueRange = 8f..100f,
                ) { onWatermarkChange(watermark.copy(opacityPercent = it)) }
            }
        }

        // .row3 do web: Cor do texto / Sombra / Repetir (mosaico)
        // como gatilhos .v85-field-trig (48, surface2, borda line2,
        // raio 12) abrindo a folha de cor v86 / dropdown v85.
        // Em tela ≤420 a grade vira 1fr 1fr e o terceiro campo
        // desce pra linha seguinte, como o @media de lá.
        val row3Narrow =
            androidx.compose.ui.platform.LocalConfiguration.current
                .screenWidthDp <= 420
        val shadowLabel = when (watermark.shadow) {
            WatermarkShadow.DARK -> rc.shadowDark
            WatermarkShadow.LIGHT -> rc.shadowLight
            WatermarkShadow.NONE -> rc.shadowNone
        }
        @Composable
        fun ColorField(modifier: Modifier) {
            Column(modifier = modifier) {
                Text(
                    rc.watermarkColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .pressSpring(0.99f)
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(LenzSurfaceVariant)
                        .border(
                            1.dp, Color.White.copy(alpha = 0.14f),
                            RoundedCornerShape(12.dp),
                        )
                        .clickable { pickingWatermarkColor = true }
                        .padding(horizontal = 12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(Color(watermark.colorArgb))
                            .border(
                                1.dp,
                                Color.White.copy(alpha = 0.25f),
                                CircleShape,
                            ),
                    )
                    Text(
                        "#%06X".format(watermark.colorArgb and 0xFFFFFF),
                        fontSize = 13.sp,
                        fontFamily = PlexMonoFamily,
                        color = Color.White,
                        maxLines = 1,
                    )
                }
            }
        }
        @Composable
        fun DropField(
            label: String,
            value: String,
            modifier: Modifier,
            onClick: () -> Unit,
        ) {
            Column(modifier = modifier) {
                Text(
                    label,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .pressSpring(0.99f)
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(LenzSurfaceVariant)
                        .border(
                            1.dp, Color.White.copy(alpha = 0.14f),
                            RoundedCornerShape(12.dp),
                        )
                        .clickable { onClick() }
                        .padding(horizontal = 12.dp),
                ) {
                    Text(
                        value,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        "⌄",
                        fontSize = 18.sp,
                        color = LenzTextSecondary,
                    )
                }
            }
        }
        if (row3Narrow) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ColorField(Modifier.weight(1f))
                DropField(
                    rc.watermarkShadow, shadowLabel, Modifier.weight(1f),
                ) { pickingShadow = true }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DropField(
                    rc.watermarkRepeat,
                    if (watermark.repeat) rc.repeatYes else rc.repeatNo,
                    Modifier.weight(1f),
                ) { pickingRepeat = true }
                Spacer(Modifier.weight(1f))
            }
        } else {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                ColorField(Modifier.weight(1f))
                DropField(
                    rc.watermarkShadow, shadowLabel, Modifier.weight(1f),
                ) { pickingShadow = true }
                DropField(
                    rc.watermarkRepeat,
                    if (watermark.repeat) rc.repeatYes else rc.repeatNo,
                    Modifier.weight(0.8f),
                ) { pickingRepeat = true }
            }
        }
        if (pickingWatermarkColor) {
            SplitColorPickerSheet(
                strings = strings,
                language = language,
                title = pickerCropStrings(language).watermarkColorTitle,
                initialHex = "#%06x".format(watermark.colorArgb and 0xFFFFFF),
                onDismiss = { pickingWatermarkColor = false },
                onLivePick = { hex ->
                    val n = hex.removePrefix("#").toIntOrNull(16) ?: 0
                    onWatermarkChange(
                        watermark.copy(
                            colorArgb = (0xFF000000L or n.toLong()).toInt(),
                        ),
                    )
                },
                miniPreview = miniPreview,
            )
        }
        if (pickingShadow) {
            V85DropSheet(
                title = rc.watermarkShadow,
                options = listOf(rc.shadowDark, rc.shadowLight, rc.shadowNone),
                selectedIndex = when (watermark.shadow) {
                    WatermarkShadow.DARK -> 0
                    WatermarkShadow.LIGHT -> 1
                    WatermarkShadow.NONE -> 2
                },
                onDismiss = { pickingShadow = false },
                onSelect = { index ->
                    onWatermarkChange(
                        watermark.copy(
                            shadow = listOf(
                                WatermarkShadow.DARK,
                                WatermarkShadow.LIGHT,
                                WatermarkShadow.NONE,
                            )[index],
                        ),
                    )
                },
                closeDescription = strings.close,
            )
        }
        if (pickingRepeat) {
            V85DropSheet(
                title = rc.watermarkRepeat,
                options = listOf(rc.repeatNo, rc.repeatYes),
                selectedIndex = if (watermark.repeat) 1 else 0,
                onDismiss = { pickingRepeat = false },
                onSelect = { index ->
                    onWatermarkChange(watermark.copy(repeat = index == 1))
                },
                closeDescription = strings.close,
            )
        }
        SectionTitleWeb(rc.watermarkAlign)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf('l' to rc.alignLeft, 'c' to rc.alignCenter, 'r' to rc.alignRight)
                .forEach { (align, label) ->
                    WatermarkChoiceButton(
                        label = label,
                        selected = watermark.align == align,
                        modifier = Modifier.weight(1f),
                    ) { onWatermarkChange(watermark.withAlign(align)) }
                }
        }
        SectionTitleWeb(rc.position)
        // Grade de posição 3×3 (.posgrid/.posbtn).
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("tl", "tc", "tr", "ml", "mc", "mr", "bl", "bc", "br")
                .chunked(3)
                .forEach { rowPositions ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        rowPositions.forEach { pos ->
                            val selected = watermark.position == pos
                            Box(
                                modifier = Modifier
                                    .pressSpring(0.93f)
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (selected) LenzOrange
                                        else Color(0xFF3E454C),
                                    )
                                    .border(
                                        1.dp,
                                        if (selected) LenzOrange
                                        else Color.White.copy(alpha = 0.14f),
                                        RoundedCornerShape(12.dp),
                                    )
                                    .clickable {
                                        onWatermarkChange(
                                            watermark.copy(position = pos),
                                        )
                                    },
                            )
                        }
                    }
                }
        }
        Text(
            strings.signatureHint,
            fontSize = 12.sp,
            color = LenzTextSecondary,
            modifier = Modifier.padding(vertical = 8.dp),
        )
    }
}

/** Campo slider da marca d'água (.field + output mono 12 muted). */
@Composable
private fun WatermarkSliderField(
    label: String,
    value: Int,
    valueText: String,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Int) -> Unit,
) {
    Column(modifier = Modifier.padding(bottom = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                label, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                color = Color.White, modifier = Modifier.weight(1f),
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            Text(
                valueText, fontSize = 12.sp, fontFamily = PlexMonoFamily,
                fontWeight = FontWeight.Medium, color = LenzTextSecondary,
            )
        }
        Spacer(Modifier.height(6.dp))
        LenzSlider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.roundToInt()) },
            valueRange = valueRange,
            modifier = Modifier.fillMaxWidth(),
            label = label,
            stateDescription = valueText,
        )
    }
}

@Composable
private fun WatermarkChoiceButton(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .pressSpring(0.94f)
            .height(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (selected) Color(0x21FF5E00)
                else Color.White.copy(alpha = 0.06f),
            )
            .border(
                2.dp,
                if (selected) LenzOrange else Color.White.copy(alpha = 0.18f),
                RoundedCornerShape(12.dp),
            )
            .clickable { onClick() }
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1,
        )
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    LenzSwitchRow(label, checked, onCheckedChange = onCheckedChange)
}

/** Cabeçalho de seção sem margem lateral (dentro de coluna já recuada). */
@Composable
private fun SectionHeadInline(title: String) {
    Text(
        title,
        fontSize = 14.5.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.145).sp,
        color = Color.White,
        modifier = Modifier.padding(top = 2.dp, bottom = 8.dp),
    )
}

/** .section-title final: 13/600 ls .08em maiúsculas muted, margem 18/10. */
@Composable
private fun SectionTitleWeb(title: String) {
    Text(
        title.uppercase(),
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.04.sp,
        color = LenzTextSecondary,
        modifier = Modifier.padding(top = 18.dp, bottom = 10.dp),
    )
}

/**
 * Ícones dos campos de Parâmetros (.p-label do atual, 17px, traço
 * branco 1.8): abertura (diafragma), velocidade (relógio), distância
 * focal (olho) e ISO (selo .iso-badge). Desenhados em Canvas com os
 * mesmos caminhos dos SVG de lá.
 */
private enum class ParamIcon { APERTURE, SHUTTER, FOCAL, ISO }

@Composable
private fun ParamFieldIcon(icon: ParamIcon) {
    if (icon == ParamIcon.ISO) {
        // .iso-badge: selo com borda branca, texto 8,5/800.
        Box(
            modifier = Modifier
                .border(1.5.dp, Color.White, RoundedCornerShape(3.dp))
                .padding(horizontal = 3.dp, vertical = 1.5.dp),
        ) {
            Text(
                "ISO",
                fontSize = 8.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                maxLines = 1,
            )
        }
        return
    }
    ComposeCanvas(modifier = Modifier.size(17.dp)) {
        val u = size.width / 24f
        fun pt(x: Float, y: Float) = Offset(x * u, y * u)
        val stroke = Stroke(
            width = 1.8f * u,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        when (icon) {
            ParamIcon.APERTURE -> {
                drawCircle(
                    Color.White, radius = 8.5f * u,
                    center = pt(12f, 12f), style = stroke,
                )
                // Lâminas do diafragma (path do SVG do atual).
                val blades = listOf(
                    12f to 3.5f, 19.5f to 8.5f, 19.5f to 15.5f,
                    12f to 20.5f, 4.5f to 15.5f, 4.5f to 8.5f,
                )
                val inner = listOf(
                    12f to 8.5f, 15f to 11.1f, 14.5f to 14.9f,
                    12f to 15.5f, 9f to 12.9f, 9.5f to 9.1f,
                )
                blades.zip(inner).forEach { (a, b) ->
                    drawLine(Color.White, pt(a.first, a.second), pt(b.first, b.second), 1.8f * u, StrokeCap.Round)
                }
            }
            ParamIcon.SHUTTER -> {
                drawCircle(
                    Color.White, radius = 8f * u,
                    center = pt(12f, 13f), style = stroke,
                )
                drawLine(Color.White, pt(12f, 9f), pt(12f, 13f), 1.8f * u, StrokeCap.Round)
                drawLine(Color.White, pt(12f, 13f), pt(14.8f, 14.8f), 1.8f * u, StrokeCap.Round)
                drawLine(Color.White, pt(9.5f, 2.8f), pt(14.5f, 2.8f), 1.8f * u, StrokeCap.Round)
            }
            ParamIcon.FOCAL -> {
                // Olho: dois arcos + pupila (path do SVG do atual,
                // aproximado por curvas quadráticas).
                val eye = Path().apply {
                    moveTo(3f * u, 12f * u)
                    quadraticBezierTo(7.5f * u, 4f * u, 12f * u, 4f * u)
                    quadraticBezierTo(16.5f * u, 4f * u, 21f * u, 12f * u)
                    quadraticBezierTo(16.5f * u, 20f * u, 12f * u, 20f * u)
                    quadraticBezierTo(7.5f * u, 20f * u, 3f * u, 12f * u)
                    close()
                }
                drawPath(eye, Color.White, style = stroke)
                drawCircle(
                    Color.White, radius = 3f * u,
                    center = pt(12f, 12f), style = stroke,
                )
            }
            ParamIcon.ISO -> Unit // selo acima
        }
    }
}

/** Campo de texto com ↺ pra voltar ao valor do EXIF (quando difere). */
@Composable
private fun ParamField(
    label: String,
    value: String,
    placeholder: String,
    exifValue: String?,
    onValueChange: (String) -> Unit,
    icon: ParamIcon? = null,
) {
    Column(modifier = Modifier.padding(bottom = 12.dp)) {
        // .p-label: ícone + rótulo 13,5/600 branco, gap 7.
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                ParamFieldIcon(icon)
                Spacer(Modifier.width(7.dp))
            }
            Text(
                label,
                fontSize = if (icon != null) 13.5.sp else 13.sp,
                fontWeight = if (icon != null) FontWeight.SemiBold else FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            if (exifValue != null && value.trim() != exifValue) {
                Spacer(Modifier.weight(1f))
                Text(
                    "↺ EXIF",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = LenzOrange,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onValueChange(exifValue) }
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                )
            }
        }
        Spacer(Modifier.height(if (icon != null) 7.dp else 6.dp))
        LenzTextField(
            label = "",
            value = value,
            placeholder = placeholder,
            onValueChange = onValueChange,
        )
    }
}

/**
 * Véu da Cor Pro travada (.lf-pro-locked): sub-abas, conteúdo e
 * Redefinir a 55% de opacidade, cabeçalho opaco. Como o cabeçalho
 * mora dentro da CorProTabContent, o alpha é seletivo: a camada
 * offscreen é mascarada (DstIn) só abaixo de [dimTopPx] — o corte
 * cai no Spacer entre cabeçalho e sub-abas, onde não há desenho.
 */
private fun Modifier.lockedProDim(dimTopPx: Float): Modifier =
    this
        .graphicsLayer {
            compositingStrategy = CompositingStrategy.Offscreen
        }
        .drawWithContent {
            drawContent()
            if (size.height > dimTopPx) {
                drawRect(
                    color = Color.Black.copy(alpha = 0.55f),
                    topLeft = Offset(0f, dimTopPx),
                    size = androidx.compose.ui.geometry.Size(
                        size.width,
                        size.height - dimTopPx,
                    ),
                    blendMode = BlendMode.DstIn,
                )
            }
        }

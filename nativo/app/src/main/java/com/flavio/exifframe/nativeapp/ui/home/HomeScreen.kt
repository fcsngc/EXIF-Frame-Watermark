package com.flavio.exifframe.nativeapp.ui.home

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlinx.coroutines.withContext
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flavio.exifframe.nativeapp.data.exif.ExifData
import com.flavio.exifframe.nativeapp.data.favorites.FavoritesPreferences
import com.flavio.exifframe.nativeapp.data.logo.LogoChoice
import com.flavio.exifframe.nativeapp.data.logo.LogoPreferences
import com.flavio.exifframe.nativeapp.data.migration.ImportRevision
import com.flavio.exifframe.nativeapp.ui.theme.navigationBarBottomPadding
import com.flavio.exifframe.nativeapp.data.settings.AppLanguage
import com.flavio.exifframe.nativeapp.data.settings.auditStrings
import com.flavio.exifframe.nativeapp.data.settings.UiStrings
import com.flavio.exifframe.nativeapp.data.settings.categoryName
import com.flavio.exifframe.nativeapp.data.settings.frameDisplayName
import com.flavio.exifframe.nativeapp.data.settings.roundEStrings
import com.flavio.exifframe.nativeapp.data.settings.uiStrings
import com.flavio.exifframe.nativeapp.frames.FrameCatalog
import com.flavio.exifframe.nativeapp.frames.FrameRenderer
import com.flavio.exifframe.nativeapp.ui.theme.LenzOrange
import com.flavio.exifframe.nativeapp.ui.theme.LenzSurface
import com.flavio.exifframe.nativeapp.ui.theme.LenzTextSecondary
import com.flavio.exifframe.nativeapp.ui.theme.pressSpring
import com.flavio.exifframe.nativeapp.ui.theme.rubberBand
import com.flavio.exifframe.nativeapp.ui.theme.staggerIn
import com.flavio.exifframe.nativeapp.ui.theme.LocalReducedMotion
import com.flavio.exifframe.nativeapp.ui.theme.webLayoutWidth
import kotlin.math.abs

// Abas: as 9 do app atual + Vidro (categoria nativa das marcas de vidro).
private val FrameTabs = listOf(
    "Favoritos", "Clássico", "Minimalista", "Vidro", "Editorial", "Frame",
    "Cinema", "Parâmetros", "Cover", "Assinaturas",
)

/**
 * Foto de amostra de cada moldura nos cards: cada uma das 31 tem
 * arquivo próprio em assets/samples/<id>.jpg — as 20 fotos reais do
 * app atual mais variantes derivadas delas (corte/flip/grade, ~700px,
 * JPEG q80) pras 11 que reutilizavam foto vizinha e pra Capsule
 * (lseries03, era vivopills). A arte é sempre o Preview real da
 * moldura sobre a foto, como nos canvas .tpl-sample de lá.
 */
private val SamplePhotoByFrame = mapOf(
    "classicparams" to "classicparams",
    "classicsign" to "classicsign",
    "classicfull" to "classicfull",
    "lseries01" to "lseries01",
    "lseries05" to "lseries05",
    "white" to "white",
    "minwhite" to "minwhite",
    "minline" to "minline",
    "lseries03" to "lseries03",
    "vivocenter" to "vivocenter",
    "threecols" to "threecols",
    "lseries04" to "lseries04",
    "editorial" to "editorial",
    "cover" to "cover",
    "coverbig" to "coverbig",
    "framewide" to "framewide",
    "framethin" to "framethin",
    "letterbox" to "letterbox",
    "film35" to "film35",
    "livemoment" to "livemoment",
    "panelsimple" to "panelsimple",
    "paneldetail" to "paneldetail",
    "lseries02" to "lseries02",
    "paramfoot" to "paramfoot",
    "paramcorner" to "paramcorner",
    "paramoverlay" to "paramoverlay",
    "techsheet" to "techsheet",
    "coverpure" to "coverpure",
    "coverecho" to "coverecho",
    "coverelysian" to "coverelysian",
    "handsign" to "handsign",
    "glasscapsule" to "lseries03",
)

/**
 * Home espelhada do app atual: wordmark pequeno centrado (sem linha
 * EXIF, sem botão laranja — tocar num card escolhe a foto), abas de
 * TEXTO (.home-tabs) e pager com deslize entre as 9 categorias
 * (.home-pager). A fileira de abas acompanha o arrasto do pager
 * (posição contínua página+offset interpola os centros das abas).
 * Todas as categorias usam a MESMA grade de 2 colunas de Favoritos
 * (pedido do Flavio 2026-12-14: padrão único).
 */
@Composable
fun HomeScreen(
    language: AppLanguage,
    proActive: Boolean,
    onRequestPro: (String?) -> Unit,
    onPhotoPicked: (Uri, String?) -> Unit,
) {
    val context = LocalContext.current
    val strings = uiStrings(language)
    // Favoritos abre primeiro, como lá; deslizar troca de categoria.
    val pagerState = rememberPagerState(pageCount = { FrameTabs.size })
    val scope = rememberCoroutineScope()
    // Chave = revisão de importação: importar dados com a Home aberta
    // (arquivo compartilhado) recarrega favoritos/logo na hora.
    val importRevision = ImportRevision.value
    var favorites by remember(importRevision) {
        mutableStateOf(FavoritesPreferences.load(context))
    }
    val logoChoice = remember(importRevision) { LogoPreferences.load(context) }
    // Respiro de fim de grade: pílula (16 + ~44) + barra de
    // navegação — com 3 botões, 96dp fixos deixavam o rodapé
    // atrás da pílula/botões do sistema.
    val bottomSpacer = 54.dp + navigationBarBottomPadding() // .home-page padding-bottom 110 com o rodapé
    // Fotos de amostra decodificadas FORA da main thread: antes o
    // decode rodava na composição do card (jank ao rolar/paginar a
    // Home). Agora cada página pré-carrega as amostras dela em IO
    // e os cards só leem o mapa de estado; cache estático LRU 10
    // (~10 MB) sobrevive à navegação, como antes.
    val sampleCache = SampleBitmapCache.cache
    val sampleBitmaps = remember { mutableStateMapOf<String, Bitmap?>() }
    // Amostra que falhou não tenta de novo a cada troca de aba.
    val failedSamples = remember { mutableSetOf<String>() }
    fun sampleName(frameId: String): String =
        SamplePhotoByFrame[frameId] ?: "white"
    fun decodeSample(name: String): Bitmap? {
        // Sem segurar a trava durante o decode: antes as amostras
        // da página decodificavam uma de cada vez, serializadas.
        synchronized(sampleCache) { sampleCache[name]?.let { return it } }
        // Bounds + amostragem com teto de 720 px no lado maior:
        // as amostras atuais têm ≤640 px (nada muda visualmente),
        // mas um asset trocado por foto grande não estoura a
        // Home. OOM aqui vira card sem arte, não crash.
        val decoded = runCatching {
            val bounds = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            context.assets.open("samples/$name.jpg").use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            // Card exibe ~160dp (~480px em 3x): teto de 480px no
            // lado maior basta. Software (ARGB_8888): a amostra é
            // a fonte do pré-render da thumb (Canvas CPU), que
            // não aceita bitmap HARDWARE.
            val longest = maxOf(bounds.outWidth, bounds.outHeight)
            val opts = BitmapFactory.Options().apply {
                inPreferredConfig = Bitmap.Config.ARGB_8888
                if (longest > 480) {
                    inScaled = true
                    inDensity = longest
                    inTargetDensity = 480
                }
            }
            context.assets.open("samples/$name.jpg").use {
                BitmapFactory.decodeStream(it, null, opts)
            }
        }.getOrNull()
        if (decoded != null) {
            // Put-if-absent: duas decodificações da mesma amostra em
            // paralelo (troca de aba rápida) não sobrescrevem o
            // bitmap que já pode estar composto num card — a cópia
            // perdedora, nunca exibida, é reciclada aqui.
            var winner: Bitmap = decoded
            synchronized(sampleCache) {
                val existing = sampleCache[name]
                if (existing != null && !existing.isRecycled) {
                    winner = existing
                } else {
                    sampleCache[name] = decoded
                    // LRU (ordem de acesso): até 24 amostras (página +
                    // vizinhas cabem; 10 evictava e re-decodificava
                    // ao voltar de aba, engasgando o swipe)
                    // no cache. Evictar só solta a referência (sem
                    // recycle: o bitmap pode estar composto).
                    while (sampleCache.size > 24) {
                        val eldest = sampleCache.keys
                            .firstOrNull { it != name } ?: break
                        sampleCache.remove(eldest)
                    }
                }
            }
            if (winner !== decoded && !decoded.isRecycled) {
                decoded.recycle()
            }
            return winner
        }
        return decoded
    }
    // Thumbs pré-renderizadas (v0.66, lag de swipe): cada card
    // mostra UMA imagem pronta (moldura+foto+EXIF+logo desenhados
    // uma vez em IO pelo mesmo renderExport da exportação) em vez
    // de compor a Preview inteira da moldura (textos, logo SVG,
    // pílulas) a cada página que entra — compor 8-16 previews no
    // meio do arrasto era o engasgo. Cache estático LRU por
    // moldura+logo sobrevive à navegação; prefetch só quando a
    // página ASSENTA (página + vizinhas), 4 renders em paralelo.
    val thumbBitmaps = remember { mutableStateMapOf<String, Bitmap>() }
    val failedThumbs = remember { mutableSetOf<String>() }
    fun thumbKey(frameId: String) = frameId + "|" + logoChoice.hashCode()
    fun renderThumb(frame: FrameRenderer): Bitmap? {
        val key = thumbKey(frame.id)
        synchronized(ThumbBitmapCache.cache) {
            ThumbBitmapCache.cache[key]?.let { return it }
        }
        val sample = decodeSample(sampleName(frame.id)) ?: return null
        val rendered = runCatching {
            val full = frame.renderExport(
                context, sample, SampleExif, IdentityColorMatrix, logoChoice,
            )
            // Card exibe ~160dp: 440px de largura sobra em 3x e
            // corta memória/upload da textura.
            if (full.width > 440) {
                val scaled = Bitmap.createScaledBitmap(
                    full, 440,
                    (full.height * 440f / full.width).roundToInt()
                        .coerceAtLeast(1),
                    true,
                )
                if (scaled !== full) full.recycle()
                scaled
            } else {
                full
            }
        }.getOrNull() ?: return null
        var winner: Bitmap = rendered
        synchronized(ThumbBitmapCache.cache) {
            val existing = ThumbBitmapCache.cache[key]
            if (existing != null && !existing.isRecycled) {
                winner = existing
            } else {
                ThumbBitmapCache.cache[key] = rendered
                while (ThumbBitmapCache.cache.size > 40) {
                    val eldest = ThumbBitmapCache.cache.keys
                        .firstOrNull { it != key } ?: break
                    ThumbBitmapCache.cache.remove(eldest)
                }
            }
        }
        if (winner !== rendered && !rendered.isRecycled) {
            rendered.recycle()
        }
        return winner
    }
    LaunchedEffect(pagerState, favorites, logoChoice) {
      snapshotFlow { pagerState.settledPage }.collect { selectedTab ->
        fun framesOf(tabIndex: Int): List<FrameRenderer> {
            val t = FrameTabs[tabIndex]
            return if (t == "Favoritos") {
                FrameCatalog.frames.filter { it.id in favorites }
            } else {
                FrameCatalog.framesIn(t)
            }
        }
        val wanted = (framesOf(selectedTab) +
            listOf(selectedTab - 1, selectedTab + 1)
                .filter { it in FrameTabs.indices }
                .flatMap { framesOf(it) })
            .distinctBy { it.id }
        thumbBitmaps.keys.retainAll(wanted.map { thumbKey(it.id) }.toSet())
        val missing = wanted.filter {
            thumbKey(it.id) !in thumbBitmaps &&
                thumbKey(it.id) !in failedThumbs
        }
        if (missing.isNotEmpty()) {
            @OptIn(ExperimentalCoroutinesApi::class)
            val renderDispatcher = Dispatchers.IO.limitedParallelism(4)
            val rendered = withContext(renderDispatcher) {
                kotlinx.coroutines.coroutineScope {
                    missing.map { frame ->
                        async { thumbKey(frame.id) to renderThumb(frame) }
                    }.awaitAll()
                }
            }
            rendered.forEach { (key, bitmap) ->
                if (bitmap == null) failedThumbs += key
                else thumbBitmaps[key] = bitmap
            }
        }
      }
    }
    fun thumbBitmap(frameId: String): Bitmap? =
        thumbBitmaps[thumbKey(frameId)]

    val reducedMotion = LocalReducedMotion.current
    // Entrada escalonada dos cards só na primeira composição da
    // Home: depois de ~600 ms, card que entra rolando/de outra
    // aba não repete o efeito (nada de piscar ao rolar de volta).
    var homeEntranceDone by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(650)
        homeEntranceDone = true
    }
    var pendingFrameId by remember { mutableStateOf<String?>(null) }
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) onPhotoPicked(uri, pendingFrameId)
        pendingFrameId = null
    }
    fun pickPhoto(frameId: String?) {
        pendingFrameId = frameId
        photoPicker.launch(
            PickVisualMediaRequest(
                ActivityResultContracts.PickVisualMedia.ImageOnly,
            ),
        )
    }

    // Edição em lote (Pro): várias fotos, uma moldura, exporta
    // todas. Sem Pro, o toque abre o paywall (trava na entrada).
    var batchUris by androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateOf<List<Uri>>(emptyList())
    }
    val batchPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(),
    ) { uris -> if (uris.isNotEmpty()) batchUris = uris }
    fun pickBatch() {
        if (!proActive) {
            onRequestPro(
                when (language) {
                    AppLanguage.PT ->
                        "A edição em lote faz parte dos Benefícios Pro."
                    AppLanguage.EN ->
                        "Batch editing is part of Pro benefits."
                    AppLanguage.ES ->
                        "La edición por lotes es parte de los beneficios Pro."
                    AppLanguage.FR ->
                        "L'édition par lot fait partie des avantages Pro."
                },
            )
            return
        }
        batchPicker.launch(
            PickVisualMediaRequest(
                ActivityResultContracts.PickVisualMedia.ImageOnly,
            ),
        )
    }
    if (batchUris.isNotEmpty()) {
        BatchEditDialog(
            uris = batchUris,
            language = language,
            onDismiss = { batchUris = emptyList() },
        )
    }

    // .layout do atual: máx. 600 (640 em tela ≥700), centrado.
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.webLayoutWidth().fillMaxSize()) {
        // .home-top: fileira de 40px (o .home-top-spacer do atual),
        // wordmark de 23px centrado nela, padding 10+safe-area / 6.
        Box(
            modifier = Modifier.fillMaxWidth()
                .padding(
                    top = com.flavio.exifframe.nativeapp.ui.theme.statusBarTopPadding() + 10.dp,
                    bottom = 6.dp,
                )
                .height(40.dp),
            contentAlignment = Alignment.Center,
        ) {
            // Wordmark-imagem do app atual (.home-wordmark 23px).
            com.flavio.exifframe.nativeapp.ui.theme.Wordmark(23.dp)
        }

        HomeTabRow(
            pagerState = pagerState,
            language = language,
            reducedMotion = reducedMotion,
            onTabClick = { index ->
                scope.launch {
                    if (reducedMotion) pagerState.scrollToPage(index)
                    else pagerState.animateScrollToPage(index)
                }
            },
        )

        // Contador da aba no canto esquerdo e edição em lote no
        // direito, na mesma fileira/altura: fora da grade, não
        // desloca Favoritos nem atrapalha a rolagem dos cards.
        // Contador isolado: currentPage muda no meio do swipe e
        // NÃO pode recompor a Home/pager inteiros (lag v0.65).
        HomeCounterRow(
            pagerState = pagerState,
            favorites = favorites,
            strings = strings,
            language = language,
            onBatch = { pickBatch() },
        )

        HorizontalPager(
            state = pagerState,
            // Sem pré-compor páginas vizinhas: abertura e rolagem
            // mais leves (cards grandes com prévia de moldura).
            beyondViewportPageCount = 1,
            // Sem elástico no pager (v0.66): a cadeia nested
            // scroll + pointerInput disputava cada delta do
            // arrasto; o elástico vertical da grade fica.
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            val tab = FrameTabs[page]
            val frames = if (tab == "Favoritos") {
                FrameCatalog.frames.filter { it.id in favorites }
            } else {
                FrameCatalog.framesIn(tab)
            }
            // Desvanecer sutil da página (ideia do Flavio, revisão
            // FPS): alpha/escala lidos DENTRO do graphicsLayer
            // (fase de layer, sem recomposição por quadro) e
            // ModulateAlpha pra não pagar buffer offscreen — fade
            // comum mascararia o engasgo e ainda custaria mais.
            val pageModifier = if (reducedMotion) {
                Modifier.fillMaxSize()
            } else {
                Modifier.fillMaxSize().graphicsLayer {
                    val offset = abs(
                        (pagerState.currentPage - page) +
                            pagerState.currentPageOffsetFraction,
                    ).coerceIn(0f, 1f)
                    alpha = 1f - 0.25f * offset
                    val scale = 1f - 0.03f * offset
                    scaleX = scale
                    scaleY = scale
                    compositingStrategy = CompositingStrategy.ModulateAlpha
                }
            }
            // Uma única grade pra Favoritos e categorias: mesmo
            // topo, colunas, gaps e altura de card em todas as abas.
            LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = pageModifier.rubberBand()
                        .padding(horizontal = 16.dp),
                    // .home-page padding-top 18, igual às categorias.
                    contentPadding = PaddingValues(top = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    itemsIndexed(
                        frames,
                        key = { _, frame -> frame.id },
                        contentType = { _, _ -> "frame" },
                    ) { index, frame ->
                        FrameCard(
                            staggerIndex = index,
                            staggerEnabled = page == 0 && !homeEntranceDone,
                            language = language,
                            frame = frame,
                            thumbBitmap = thumbBitmap(frame.id),
                            isFavorite = frame.id in favorites,
                            onToggleFavorite = {
                                favorites = FavoritesPreferences.toggle(
                                    context, favorites, frame.id,
                                )
                            },
                            onClick = { pickPhoto(frame.id) },
                        )
                    }
                    if (tab == "Favoritos") {
                        item(key = "add-favorite") {
                            AddFavoriteCard(
                                strings,
                                staggerIndex = frames.size,
                                staggerEnabled = page == 0 && !homeEntranceDone,
                                onClick = {
                                scope.launch { if (reducedMotion) pagerState.scrollToPage(1) else pagerState.animateScrollToPage(1) }
                            })
                        }
                    } else {
                        item(span = { GridItemSpan(2) }, key = "more-models") {
                            MoreModelsFooter(language)
                        }
                    }
                    item(span = { GridItemSpan(2) }) {
                        Spacer(Modifier.height(bottomSpacer))
                    }
                }
        }
    }
    }
}




/**
 * Fileira contador + edição em lote isolada: lê currentPage aqui
 * dentro — trocar de aba recompõe só esta fileira, não a
 * Home/pager (antes o contador na Home recompunha tudo no meio
 * do swipe).
 */
@Composable
private fun HomeCounterRow(
    pagerState: PagerState,
    favorites: Set<String>,
    strings: UiStrings,
    language: AppLanguage,
    onBatch: () -> Unit,
) {
    val currentTab = FrameTabs[pagerState.currentPage]
    val currentFrameCount = if (currentTab == "Favoritos") {
        FrameCatalog.frames.count { it.id in favorites }
    } else {
        FrameCatalog.framesIn(currentTab).size
    }
    Row(
        modifier = Modifier.fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(LenzSurface)
                .border(
                    1.dp, Color.White.copy(alpha = 0.10f),
                    RoundedCornerShape(50),
                )
                .padding(horizontal = 14.dp, vertical = 8.dp),
        ) {
            Text(
                strings.framesCount(currentFrameCount),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF9AA6AF),
                maxLines = 1,
            )
        }
        Row(
            modifier = Modifier
                .pressSpring(0.92f)
                .clip(RoundedCornerShape(50))
                .background(LenzSurface)
                .border(
                    1.dp, Color.White.copy(alpha = 0.10f),
                    RoundedCornerShape(50),
                )
                .clickable { onBatch() }
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                when (language) {
                    AppLanguage.PT -> "Edição em lote"
                    AppLanguage.EN -> "Batch editing"
                    AppLanguage.ES -> "Edición por lotes"
                    AppLanguage.FR -> "Édition par lot"
                },
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
            )
            com.flavio.exifframe.nativeapp.ui.theme.VipBadge()
        }
    }
}

/**
 * Fileira de abas isolada: lê pagerState (página atual + fração)
 * na própria composição — o swipe recompõe só a fileira, não a
 * Home inteira (cards/pager). A rolagem da fileira acompanha a
 * posição contínua do pager interpolando os centros medidos.
 */
@Composable
private fun HomeTabRow(
    pagerState: PagerState,
    language: AppLanguage,
    reducedMotion: Boolean,
    onTabClick: (Int) -> Unit,
) {
    val selectedTab = pagerState.currentPage
    val tabScrollState = rememberScrollState()
    val tabWidths = remember {
        mutableStateListOf<Int>().apply { repeat(FrameTabs.size) { add(0) } }
    }
    var tabViewportWidth by remember { mutableIntStateOf(0) }
    var tabChromePx by remember { mutableStateOf(0f to 0f) }
    LaunchedEffect(pagerState) {
        snapshotFlow {
            pagerState.currentPage + pagerState.currentPageOffsetFraction
        }.collect { continuous ->
            if (tabViewportWidth <= 0 || tabWidths.any { it <= 0 }) {
                return@collect
            }
            val centers = tabCentersPx(tabWidths, tabChromePx)
            val clamped = continuous.coerceIn(0f, (FrameTabs.size - 1).toFloat())
            val lower = floor(clamped).toInt()
            val upper = minOf(lower + 1, FrameTabs.size - 1)
            val frac = clamped - lower
            val center = centers[lower] +
                (centers[upper] - centers[lower]) * frac
            val maxScroll = tabScrollState.maxValue
            if (maxScroll == Int.MAX_VALUE) return@collect
            val target = (center - tabViewportWidth / 2f).roundToInt()
                .coerceIn(0, maxScroll)
            if (target != tabScrollState.value) {
                tabScrollState.scrollTo(target)
            }
        }
    }
    Column {
        val density = androidx.compose.ui.platform.LocalDensity.current
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .onSizeChanged { size ->
                    if (tabViewportWidth != size.width) {
                        tabViewportWidth = size.width
                    }
                    with(density) {
                        val chrome = 16.dp.toPx() to 22.dp.toPx()
                        if (tabChromePx != chrome) tabChromePx = chrome
                    }
                }
                .horizontalScroll(tabScrollState)
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            FrameTabs.forEachIndexed { index, name ->
                val selected = index == selectedTab
                Box(
                    modifier = Modifier
                        .onSizeChanged {
                            if (tabWidths[index] != it.width) {
                                tabWidths[index] = it.width
                            }
                        }
                        .pressSpring(0.92f)
                        .selectable(selected = selected, role = Role.Tab) {
                            onTabClick(index)
                        }
                        .heightIn(min = 36.dp)
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        text = categoryName(name, language),
                        color = if (selected) Color.White else LenzTextSecondary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        letterSpacing = (-0.2).sp,
                    )
                }
            }
        }
        Box(
            Modifier.fillMaxWidth().height(1.dp)
                .background(Color.White.copy(alpha = 0.08f)),
        )
    }
}

/** Centros (px) de cada aba na fileira: padding inicial + larguras + gaps. */
private fun tabCentersPx(widths: List<Int>, chromePx: Pair<Float, Float>): List<Float> {
    val (startPadding, gap) = chromePx
    var x = startPadding
    return widths.map { width ->
        val center = x + width / 2f
        x += width + gap
        center
    }
}

/**
 * Rodapé da Home (.home-more-models do atual): SÓ texto centrado
 * 13,5/600 muted — sem caixa, borda ou fundo (destaque do Flavio
 * 2026-12-14) — padding 30 em cima e 8 embaixo, no fim de cada
 * grade (Favoritos e categorias).
 */
@Composable
private fun MoreModelsFooter(language: AppLanguage) {
    Text(
        text = roundEStrings(language).moreModels,
        fontSize = 13.5.sp,
        fontWeight = FontWeight.SemiBold,
        color = LenzTextSecondary,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 30.dp, bottom = 8.dp),
    )
}

/**
 * Card de moldura (.tpl-card de Favoritos): fundo escuro uniforme,
 * borda #262626, raio 16, padding 10, arte 4/5 centrada sem distorcer
 * (moldura real sobre a foto de amostra), nome 13px dentro do card,
 * selo VIP dourado no canto superior esquerdo e estrela no direito —
 * favoritada é círculo LARANJA cheio com estrela branca (.fav-btn.on).
 */
@Composable
private fun FrameCard(
    staggerIndex: Int = 0,
    staggerEnabled: Boolean = false,
    language: AppLanguage,
    frame: FrameRenderer,
    thumbBitmap: Bitmap?,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
) {
    val audit = auditStrings(language)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(100f / 137f)
            .staggerIn(staggerIndex, enabled = staggerEnabled)
            .pressSpring(0.92f)
            // Sem clip externo (revisão FPS): fundo+borda já têm a
            // forma; o único clip do card é o da arte interna.
            // Borda translúcida sutil em vez de contorno duro.
            .background(LenzSurface, RoundedCornerShape(16.dp))
            .border(
                1.dp, Color.White.copy(alpha = 0.07f),
                RoundedCornerShape(16.dp),
            )
            .semantics {
                contentDescription = frameDisplayName(frame, language) +
                    ", " + categoryName(frame.category, language)
            }
            .clickable { onClick() }
            .padding(10.dp),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                if (thumbBitmap != null) {
                    // Thumb pré-renderizada: uma imagem só, sem
                    // compor a moldura inteira no swipe.
                    val heightPerWidth =
                        thumbBitmap.height.toFloat() / thumbBitmap.width
                    val widthByHeight = maxHeight / heightPerWidth
                    val cardWidth = minOf(maxWidth, widthByHeight)
                    Image(
                        bitmap = thumbBitmap.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier
                            .width(cardWidth)
                            .aspectRatio(1f / heightPerWidth)
                            // Raio concêntrico: externo 16 −
                            // padding 10 = 6.
                            .clip(RoundedCornerShape(6.dp)),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                frameDisplayName(frame, language),
                modifier = Modifier.height(18.dp),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFE6EAED),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (frame.isVip) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 6.dp, top = 6.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFFE8B34B).copy(alpha = 0.92f))
                    .padding(start = 5.dp, end = 5.dp, top = 2.5.dp, bottom = 2.dp),
            ) {
                Text(
                    "VIP",
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.1.sp,
                    color = Color(0xFF171A1D),
                )
            }
        }
        // Toque de 48dp (a11y) com o círculo visual de 36 no canto;
        // semântica de favorito alternável com nome da moldura.
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(48.dp)
                .semantics {
                    contentDescription = if (isFavorite) {
                        audit.removeFavoriteDesc(
                            frameDisplayName(frame, language),
                        )
                    } else {
                        audit.addFavoriteDesc(
                            frameDisplayName(frame, language),
                        )
                    }
                }
                .toggleable(
                    value = isFavorite,
                    role = Role.Checkbox,
                    onValueChange = { onToggleFavorite() },
                ),
            contentAlignment = Alignment.TopEnd,
        ) {
            Box(
                modifier = Modifier
                    .pressSpring(0.92f)
                    .padding(top = 4.dp, end = 4.dp)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(
                        if (isFavorite) LenzOrange else Color(0xE00C0B0A),
                    )
                    .border(
                        1.2.dp,
                        if (isFavorite) LenzOrange
                        else Color.White.copy(alpha = 0.28f),
                        CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                FavoriteStar(isFavorite)
            }
        }
    }
}


/**
 * Estrela de favorito desenhada como o SVG do app atual
 * (FAV_ICON_STAR / FAV_ICON_STAR_ON, viewBox 24): 18×18 centrada no
 * círculo de 36 com translateY(-1px) óptico, contorno branco de 2
 * quando não favoritada e preenchida com contorno de 1,5 quando
 * favoritada. Antes era o glifo de texto ★/☆, cujo ascent/baseline
 * da fonte desalinhava a estrela do centro do círculo laranja.
 */
@Composable
private fun FavoriteStar(isFavorite: Boolean) {
    ComposeCanvas(
        modifier = Modifier
            .size(14.dp)
            .offset(y = (-1).dp),
    ) {
        val u = size.width / 24f
        val star = Path().apply {
            moveTo(12f * u, 2f * u)
            lineTo(15.09f * u, 8.26f * u)
            lineTo(22f * u, 9.27f * u)
            lineTo(17f * u, 14.14f * u)
            lineTo(18.18f * u, 21.02f * u)
            lineTo(12f * u, 17.77f * u)
            lineTo(5.82f * u, 21.02f * u)
            lineTo(7f * u, 14.14f * u)
            lineTo(2f * u, 9.27f * u)
            lineTo(8.91f * u, 8.26f * u)
            close()
        }
        if (isFavorite) {
            drawPath(star, Color.White)
        }
        drawPath(
            star,
            Color.White,
            style = Stroke(
                width = (if (isFavorite) 1.5f else 2f) * u,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )
    }
}

/**
 * Card de adicionar favorito (.fav-add-card): tracejado #333, raio 16,
 * "+" laranja em círculo escuro 44px e "Adicionar" centrados.
 */
@Composable
private fun AddFavoriteCard(
    strings: UiStrings,
    staggerIndex: Int = 0,
    staggerEnabled: Boolean = false,
    onClick: () -> Unit,
) {
    // Traço tracejado + raio criados uma vez: antes o Canvas
    // alocava Stroke/PathEffect/floatArray a cada desenho.
    val density = androidx.compose.ui.platform.LocalDensity.current
    val dashedStroke = remember(density) {
        Stroke(
            width = with(density) { 1.5.dp.toPx() },
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
        )
    }
    val cardCorner = remember(density) {
        CornerRadius(with(density) { 16.dp.toPx() })
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(100f / 137f)
            .staggerIn(staggerIndex, enabled = staggerEnabled)
            .pressSpring(0.92f)
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        ComposeCanvas(modifier = Modifier.fillMaxSize()) {
            drawRoundRect(
                color = Color(0xFF454E57),
                cornerRadius = cardCorner,
                style = dashedStroke,
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF30363C)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "+",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Light,
                    color = LenzOrange,
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                strings.addFavorite,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFE6EAED),
                maxLines = 1,
            )
        }
    }
}

/** EXIF de exemplo pras miniaturas, no estilo das fotos do Flavio. */
private val SampleExif = ExifData(
    make = "vivo",
    model = "X90 Pro+",
    focalLength35mm = 23,
    aperture = 1.75,
    exposureTimeSec = 0.01,
    iso = 247,
    dateTimeOriginal = "2026:12:13 10:33:00",
)

/** Matriz identidade (sem ajuste) pro pré-render das thumbs. */
private val IdentityColorMatrix = floatArrayOf(
    1f, 0f, 0f, 0f, 0f,
    0f, 1f, 0f, 0f, 0f,
    0f, 0f, 1f, 0f, 0f,
    0f, 0f, 0f, 1f, 0f,
)

/** Cache estático das thumbs pré-renderizadas dos cards. */
private object ThumbBitmapCache {
    val cache: MutableMap<String, Bitmap> =
        LinkedHashMap(16, 0.75f, true)
}

/** Cache estático das amostras da Home (31 fotos pequenas). */
private object SampleBitmapCache {
    // accessOrder=true: LRU de verdade (quem é usado fica).
    val cache: MutableMap<String, Bitmap?> =
        LinkedHashMap(16, 0.75f, true)
}

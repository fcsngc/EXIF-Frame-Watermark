package com.flavio.exifframe.nativeapp.ui.editor

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flavio.exifframe.nativeapp.data.colorpro.CorProCatalog
import com.flavio.exifframe.nativeapp.data.colorpro.CorProEngine
import com.flavio.exifframe.nativeapp.data.colorpro.CorProPreferences
import com.flavio.exifframe.nativeapp.data.colorpro.CorProState
import com.flavio.exifframe.nativeapp.data.colorpro.CurveChannel
import com.flavio.exifframe.nativeapp.data.colorpro.CurvePoint
import com.flavio.exifframe.nativeapp.data.colorpro.HaldClut
import com.flavio.exifframe.nativeapp.data.colorpro.HslBand
import com.flavio.exifframe.nativeapp.data.colorpro.curveIsInverted
import com.flavio.exifframe.nativeapp.data.settings.AppLanguage
import com.flavio.exifframe.nativeapp.data.settings.UiStrings
import com.flavio.exifframe.nativeapp.data.settings.corProPresetName
import com.flavio.exifframe.nativeapp.data.settings.hslBandLabel
import com.flavio.exifframe.nativeapp.data.settings.pickerCropStrings
import com.flavio.exifframe.nativeapp.ui.theme.LenzOrange
import com.flavio.exifframe.nativeapp.ui.theme.LenzSlider
import com.flavio.exifframe.nativeapp.ui.theme.LenzSliderFlavor
import com.flavio.exifframe.nativeapp.ui.theme.panelIn
import com.flavio.exifframe.nativeapp.ui.theme.LenzSurface
import com.flavio.exifframe.nativeapp.ui.theme.LenzSurfaceVariant
import com.flavio.exifframe.nativeapp.ui.theme.PlexMonoFamily
import com.flavio.exifframe.nativeapp.ui.theme.LenzTextSecondary
import com.flavio.exifframe.nativeapp.ui.theme.LenzTextMuted2
import com.flavio.exifframe.nativeapp.data.settings.DiagnosticsLog
import com.flavio.exifframe.nativeapp.ui.theme.LenzGold
import com.flavio.exifframe.nativeapp.ui.theme.VipBadge
import com.flavio.exifframe.nativeapp.ui.theme.pressSpring
import java.util.Locale
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * Aba Cor Pro: sub-abas na ordem do app atual (Presets de filme →
 * Curvas → HSL → Split toning) e "Redefinir Cor Pro" zerando só a
 * Cor Pro — filtro, ajustes, recorte e moldura ficam como estão.
 * A foto continua fixa no topo; os controles ficam na folha inferior.
 */
@Composable
fun CorProTabContent(
    strings: UiStrings,
    language: AppLanguage,
    state: CorProState,
    onStateChange: (CorProState) -> Unit,
    photoBitmap: Bitmap?,
    combinedMatrix: FloatArray,
    // Granulado do preset mora no controle Granulado dos Ajustes,
    // como no atual (inGrain): aplicar preset grava, desligar zera.
    onPresetGrain: (Int) -> Unit = {},
    // Redefinir da folha (fora desta aba): o padrão é intencional.
    resetEpoch: Int = 0,
    // Mini-prévia emoldurada pra folha de cor v86.
    miniPreview: (@Composable () -> Unit)? = null,
    // Editor novo: sub-aba/canal controlados de fora pra curva
    // morar sobre a foto (overlay estilo Lightroom).
    subTab: Int = 0,
    onSubTabChange: (Int) -> Unit = {},
    curveChannel: CurveChannel = CurveChannel.RGB,
    onCurveChannelChange: (CurveChannel) -> Unit = {},
    curvesOnPhoto: Boolean = false,
) {

    // Persistência da Cor Pro entre sessões (CorProPreferences): o
    // EditorScreen inicializa o estado zerado por foto, então a aba
    // restaura ao abrir — só se o estado ainda é o padrão, pra nunca
    // atropelar edição/desfazer da sessão — e salva com debounce a
    // cada mudança. Redefinir grava o padrão, que apaga o persistido.
    val context = LocalContext.current
    var restored by remember { mutableStateOf(false) }
    // Redefinir tocado aqui: o padrão que vem dele é intencional e
    // não pode disparar restauração (ex.: trocar de foto logo depois,
    // antes do debounce limpar o persistido).
    var intentionalDefault by remember { mutableStateOf(false) }
    LaunchedEffect(resetEpoch) {
        if (resetEpoch > 0) intentionalDefault = true
    }
    val currentState by rememberUpdatedState(state)
    val currentOnStateChange by rememberUpdatedState(onStateChange)
    val currentOnPresetGrain by rememberUpdatedState(onPresetGrain)

    fun restorePersisted() {
        val loaded = CorProPreferences.load(context)
        if (loaded != CorProState.Default) {
            // Granulado do preset restaurado volta pro controle dos
            // Ajustes, como ao aplicar o preset na esteira.
            CorProCatalog.presetById(loaded.presetId)?.let {
                currentOnPresetGrain(it.grain)
            }
            currentOnStateChange(loaded)
        }
    }

    LaunchedEffect(Unit) {
        if (currentState == CorProState.Default) restorePersisted()
        restored = true
    }
    // Trocar de foto com a aba aberta zera o estado lá no editor e a
    // foto (bitmap) muda: restaura o persistido pra foto nova. Sem
    // troca de foto, voltar ao padrão é Redefinir/desfazer e fica.
    var lastPhotoBitmap by remember { mutableStateOf(photoBitmap) }
    LaunchedEffect(photoBitmap) {
        if (photoBitmap !== lastPhotoBitmap) {
            lastPhotoBitmap = photoBitmap
            if (restored && !intentionalDefault &&
                currentState == CorProState.Default
            ) {
                restorePersisted()
            }
        }
    }
    LaunchedEffect(state) {
        if (state != CorProState.Default) intentionalDefault = false
        if (!restored) return@LaunchedEffect
        // Debounce: arrastar curva/slider não grava a cada passo.
        delay(400)
        CorProPreferences.save(context, state)
    }
    // Sair da aba/editor antes do debounce não perde a última mudança.
    DisposableEffect(Unit) {
        onDispose {
            if (restored) CorProPreferences.save(context, currentState)
        }
    }
    // Mudança vinda dos controles da aba: voltar ao padrão por aqui
    // (Redefinir, desligar preset, zerar tudo) é intencional.
    val handleStateChange: (CorProState) -> Unit = { newState ->
        if (newState == CorProState.Default) intentionalDefault = true
        onStateChange(newState)
    }

    // Cabeçalho .pro-head: "Cor Pro" + selo VIP (+ selo ativo).
    Row(
        modifier = Modifier.fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            strings.editorTabs[3],
            fontSize = 16.sp,
            letterSpacing = (-0.16).sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
        )
        Spacer(Modifier.width(8.dp))
        VipBadge()
        if (state.isActive) {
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
                    strings.corProActive,
                    fontSize = 11.sp,
                    lineHeight = 14.3.sp,
                    letterSpacing = 0.22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = LenzGold,
                )
            }
        }
    }
    Spacer(Modifier.height(12.dp))

    LazyRow(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        items(strings.corProSubTabs.indices.toList()) { index ->
            val selected = index == subTab
            Box(
                modifier = Modifier
                    .pressSpring(0.92f)
                    .height(64.dp).width(84.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (selected) Color(0xFF272D33)
                        else Color.White.copy(alpha = 0.06f),
                    )
                    .border(
                        if (selected) 2.dp else 1.dp,
                        if (selected) LenzOrange
                        else Color.White.copy(alpha = 0.08f),
                        RoundedCornerShape(16.dp),
                    )
                    .selectable(selected = selected, role = Role.Tab) {
                        onSubTabChange(index)
                    }
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        when (index) { 0 -> "▤"; 1 -> "∿"; 2 -> "◎"; else -> "◐" },
                        color = if (selected) LenzOrange else LenzTextSecondary,
                        fontSize = 18.sp, fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        strings.corProSubTabs[index],
                        color = if (selected) Color.White else LenzTextSecondary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp, maxLines = 1,
                    )
                }
            }
        }
    }

    Spacer(Modifier.height(4.dp))

    // Column (não Box): as sub-abas emitem filhos irmãos; Box os
    // sobrepunha (bug visual v0.26).
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .panelIn(subTab, durationMillis = 260),
    ) {
    when (subTab) {
        0 -> PresetsContent(strings, language, state, handleStateChange, photoBitmap, combinedMatrix, onPresetGrain)
        1 -> CurvesContent(
            strings, state, handleStateChange, photoBitmap,
            channel = curveChannel,
            onChannelChange = onCurveChannelChange,
            graphOnPhoto = curvesOnPhoto,
        )
        2 -> HslContent(strings, language, state, handleStateChange)
        else -> SplitContent(strings, language, state, handleStateChange, miniPreview)
    }
    }

    Spacer(Modifier.height(20.dp))

    // .pro-reset: largura total, raio 12, altura 48.
    val canReset = state != CorProState.Default
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.07f))
            .border(
                1.dp, Color.White.copy(alpha = 0.22f),
                RoundedCornerShape(12.dp),
            )
            .clickable(enabled = canReset) {
                intentionalDefault = true
                // Redefinir zera também o granulado que o preset/look
                // tinha aplicado, como o proResetAll de lá.
                if (state.presetId != null || state.lookId != null) {
                    onPresetGrain(0)
                }
                onStateChange(CorProState.Default)
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            "↺ ${strings.resetCorPro}",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (canReset) Color.White else LenzTextSecondary,
        )
    }
    Spacer(Modifier.height(6.dp))
}

// --- Presets de filme -------------------------------------------------------

/**
 * Esteira única: 10 presets paramétricos + 6 looks HaldCLUT, miniaturas
 * com a própria foto (filtro + ajustes já aplicados, como no app atual).
 * Tocar no ativo desliga; slider de intensidade mistura o efeito.
 */
@Composable
private fun PresetsContent(
    strings: UiStrings,
    language: AppLanguage,
    state: CorProState,
    onStateChange: (CorProState) -> Unit,
    photoBitmap: Bitmap?,
    combinedMatrix: FloatArray,
    onPresetGrain: (Int) -> Unit = {},
) {
    val context = LocalContext.current
    var thumbs by remember { mutableStateOf<Map<String, Bitmap>>(emptyMap()) }

    // Miniaturas geradas uma vez por foto/matriz, fora da thread
    // principal. OOM/fonte reciclada mantém as miniaturas anteriores
    // (ou o fundo do card) em vez de derrubar o editor; as trocadas
    // são recicladas depois que as novas entram.
    LaunchedEffect(photoBitmap, combinedMatrix) {
        // Miniaturas NÃO são a prévia: regenerar as 10 a cada tick
        // de slider disputava CPU com a passada da prévia e somava
        // latência ao arrasto. Espera o dedo parar (250 ms); a
        // prévia principal continua ao vivo, sem debounce.
        delay(250)
        val source = photoBitmap ?: return@LaunchedEffect
        val generated = try {
            withContext(Dispatchers.Default) {
                if (source.isRecycled) {
                    throw IllegalStateException("fonte reciclada")
                }
                val base = centerCropThumb(source, 184, 144)
                val result = HashMap<String, Bitmap>()
                try {
                    // Token da foto pro seed do grão decorativo (o
                    // __imgToken de lá): hash do conteúdo da base,
                    // antes da matriz — estável quando filtro/ajustes
                    // mudam e as miniaturas são regeradas, diferente
                    // por foto.
                    val photoToken = proThumbPhotoToken(base)
                    for (preset in CorProCatalog.presets) {
                        val bmp = base.copy(Bitmap.Config.ARGB_8888, true)
                        CorProEngine.processInPlace(
                            bmp, combinedMatrix,
                            CorProState.Default.applyingPreset(preset), null,
                        )
                        // Grão do preset na miniatura, como lá; os
                        // looks não têm grão (def.grain indefinido).
                        applyPresetThumbGrain(
                            bmp, preset.id, preset.grain, photoToken,
                        )
                        result[preset.id] = bmp
                    }
                    for (look in CorProCatalog.looks) {
                        val bmp = base.copy(Bitmap.Config.ARGB_8888, true)
                        if (Build.VERSION.SDK_INT >= 33) {
                            // GPU (AGSL) aplica o look na exibição da
                            // miniatura; aqui só a matriz. A prévia
                            // principal e a exportação seguem no motor
                            // CPU exato — prévia = exportação intacto.
                            CorProEngine.processInPlace(
                                bmp, combinedMatrix,
                                CorProState.Default, null,
                            )
                        } else {
                            CorProEngine.processInPlace(
                                bmp, combinedMatrix,
                                CorProState.Default.applyingLook(look),
                                HaldClut.cube(context, look),
                            )
                        }
                        result[look.id] = bmp
                    }
                } catch (t: Throwable) {
                    // Geração parcial/cancelada não vaza bitmaps.
                    result.values.forEach {
                        if (!it.isRecycled) it.recycle()
                    }
                    throw t
                } finally {
                    if (!base.isRecycled) base.recycle()
                }
                result
            }
        } catch (e: OutOfMemoryError) {
            DiagnosticsLog.record(context, "F-CORPRO-THUMB-OOM")
            null
        } catch (e: IllegalStateException) {
            DiagnosticsLog.record(context, "F-CORPRO-THUMB-RECYCLED")
            null
        }
        if (generated != null) {
            val replaced = thumbs
            thumbs = generated
            // Só recicla as antigas que não estão no conjunto novo
            // (a troca já aconteceu na composição).
            replaced.values.forEach { old ->
                if (generated.values.none { it === old } &&
                    !old.isRecycled
                ) {
                    old.recycle()
                }
            }
        }
    }
    // Ao sair da aba, as miniaturas vivas são recicladas.
    val latestThumbs = rememberUpdatedState(thumbs)
    DisposableEffect(Unit) {
        onDispose {
            latestThumbs.value.values.forEach {
                if (!it.isRecycled) it.recycle()
            }
        }
    }

    val entries: List<Pair<String, String>> =
        CorProCatalog.presets.map {
            it.id to corProPresetName(it.id, it.name, language)
        } + CorProCatalog.looks.map {
            it.id to corProPresetName(it.id, it.name, language)
        }

    LazyRow(
        modifier = Modifier.fillMaxWidth()
            .padding(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(entries) { (id, name) ->
            val selected = id == state.presetId || id == state.lookId
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(92.dp),
            ) {
                Box(
                    modifier = Modifier
                        .pressSpring(0.93f)
                        .size(width = 92.dp, height = 72.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(LenzSurface)
                        .then(
                            if (selected) Modifier.border(
                                2.dp, LenzOrange, RoundedCornerShape(12.dp),
                            ) else Modifier,
                        )
                        .semantics { contentDescription = name }
                        .selectable(selected = selected, role = Role.RadioButton) {
                            // Granulado do preset vai pro controle dos
                            // Ajustes; look/desligar zera, como lá.
                            onPresetGrain(
                                if (selected) {
                                    0
                                } else {
                                    CorProCatalog.presetById(id)?.grain ?: 0
                                },
                            )
                            onStateChange(
                                when {
                                    selected -> CorProState(intensity = state.intensity)
                                    CorProCatalog.presetById(id) != null ->
                                        state.applyingPreset(CorProCatalog.presetById(id)!!)
                                    else ->
                                        state.applyingLook(CorProCatalog.lookById(id)!!)
                                },
                            )
                        },
                ) {
                    // remember incondicional (slot estável): null
                    // pra preset paramétrico ou API < 33.
                    val gpuEffect = rememberLookShaderEffect(
                        CorProCatalog.lookById(id),
                    )
                    thumbs[id]?.let { thumb ->
                        Image(
                            bitmap = thumb.asImageBitmap(),
                            // Nome já vai na semântica do card.
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().then(
                                if (gpuEffect != null) {
                                    Modifier.graphicsLayer {
                                        renderEffect = gpuEffect
                                    }
                                } else {
                                    Modifier
                                },
                            ),
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    name,
                    fontSize = 11.5.sp,
                    lineHeight = 14.95.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    color = if (selected) Color.White else Color(0xFFD8DEE3),
                )
            }
        }
    }

    if (state.presetId != null || state.lookId != null || state.isActive) {
        CorProSliderRow(
            label = strings.intensity,
            value = state.intensity,
            valueRange = 0f..100f,
            onValueChange = { onStateChange(state.copy(intensity = it)) },
        )
    } else {
        Text(
            strings.presetHint,
            fontSize = 12.sp,
            lineHeight = 18.6.sp,
            color = LenzTextSecondary,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
        )
    }
}

/**
 * Efeito AGSL (API 33+) que aplica o HaldCLUT do look na miniatura,
 * na GPU: interpolação trilinear no cubo 64³ amostrando o PNG
 * 512×512 (mesmo mapeamento do motor CPU: entrada (r,g,b) mora no
 * pixel x=(g%8)*64+r, y=b*8+g/8). Só miniatura — prévia principal
 * e exportação continuam no motor CPU exato (prévia = exportação).
 * Abaixo da API 33 a miniatura já vem com o look aplicado na CPU.
 */
@Composable
private fun rememberLookShaderEffect(
    look: com.flavio.exifframe.nativeapp.data.colorpro.FilmLook?,
): androidx.compose.ui.graphics.RenderEffect? {
    val context = LocalContext.current
    return remember(look?.id) {
        if (look == null || Build.VERSION.SDK_INT < 33) {
            null
        } else {
            runCatching {
                val lut = HaldClut.lutBitmap(context, look)
                    ?: return@runCatching null
                val shader = RuntimeShader(HALD_CLUT_AGSL)
                shader.setInputShader(
                    "lut",
                    BitmapShader(lut, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP),
                )
                RenderEffect.createRuntimeShaderEffect(shader, "input")
                    .asComposeRenderEffect()
            }.getOrNull()
        }
    }
}

private const val HALD_CLUT_AGSL = """
uniform shader input;
uniform shader lut;

half3 lutTexel(float r, float g, float b) {
    float x = mod(g, 8.0) * 64.0 + r;
    float y = b * 8.0 + floor(g / 8.0);
    return lut.eval(float2(x + 0.5, y + 0.5)).rgb;
}

half4 main(float2 coord) {
    half4 c = input.eval(coord);
    float3 p = clamp(float3(c.rgb), 0.0, 1.0) * 63.0;
    float3 i = min(floor(p), 62.0);
    float3 f = p - i;
    half3 c000 = lutTexel(i.r, i.g, i.b);
    half3 c100 = lutTexel(i.r + 1.0, i.g, i.b);
    half3 c010 = lutTexel(i.r, i.g + 1.0, i.b);
    half3 c110 = lutTexel(i.r + 1.0, i.g + 1.0, i.b);
    half3 c001 = lutTexel(i.r, i.g, i.b + 1.0);
    half3 c101 = lutTexel(i.r + 1.0, i.g, i.b + 1.0);
    half3 c011 = lutTexel(i.r, i.g + 1.0, i.b + 1.0);
    half3 c111 = lutTexel(i.r + 1.0, i.g + 1.0, i.b + 1.0);
    half3 lo = mix(mix(c000, c100, half(f.r)), mix(c010, c110, half(f.r)), half(f.g));
    half3 hi = mix(mix(c001, c101, half(f.r)), mix(c011, c111, half(f.r)), half(f.g));
    return half4(mix(lo, hi, half(f.b)), c.a);
}
"""

private fun centerCropThumb(source: Bitmap, targetW: Int, targetH: Int): Bitmap {
    // Recorta (retângulo central com o aspecto do alvo) e escala num
    // desenho só: escalar primeiro criava um intermediário gigante
    // em foto panorâmica (ex.: 10000×100 -> 14400×144).
    val targetAspect = targetW.toFloat() / targetH
    val sourceAspect = source.width.toFloat() / source.height
    val cropW: Int
    val cropH: Int
    if (sourceAspect > targetAspect) {
        cropH = source.height
        cropW = (cropH * targetAspect).roundToInt()
            .coerceIn(1, source.width)
    } else {
        cropW = source.width
        cropH = (cropW / targetAspect).roundToInt()
            .coerceIn(1, source.height)
    }
    val left = (source.width - cropW) / 2
    val top = (source.height - cropH) / 2
    val thumb = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
    android.graphics.Canvas(thumb).drawBitmap(
        source,
        android.graphics.Rect(left, top, left + cropW, top + cropH),
        android.graphics.Rect(0, 0, targetW, targetH),
        android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG),
    )
    return thumb
}

/**
 * Grão decorativo da miniatura do preset, fiel ao atual
 * (proPaintPresetThumbs): ruído cinza determinístico de 92×72
 * (mulberry32, seed foto+preset+grão, amplitude ±44 em torno de
 * 128) ampliado pra miniatura inteira (184×144, bilinear) em
 * overlay, com alpha min(0,55, grão/100×0,7). É só a prévia do
 * granulado que o preset aplica de verdade pelo controle dos
 * Ajustes — não entra no pipeline da foto.
 */
private fun applyPresetThumbGrain(
    thumb: Bitmap,
    presetId: String,
    grain: Int,
    photoToken: Int,
) {
    if (grain <= 0) return
    val noiseW = 92
    val noiseH = 72
    val rng = Mulberry32(
        proThumbGrainHash("$photoToken|prothumb|$presetId|$grain"),
    )
    val pixels = IntArray(noiseW * noiseH)
    for (i in pixels.indices) {
        // Math.round de lá: empate pra cima, como o roundToInt.
        val v = 128 + ((rng.next() * 2 - 1) * 44).roundToInt()
        pixels[i] = (0xFF shl 24) or (v shl 16) or (v shl 8) or v
    }
    val noise = Bitmap.createBitmap(
        pixels, noiseW, noiseH, Bitmap.Config.ARGB_8888,
    )
    try {
        val paint = android.graphics.Paint(
            android.graphics.Paint.FILTER_BITMAP_FLAG,
        ).apply {
            alpha = (minOf(0.55, grain / 100.0 * 0.7) * 255).roundToInt()
            xfermode = android.graphics.PorterDuffXfermode(
                android.graphics.PorterDuff.Mode.OVERLAY,
            )
        }
        android.graphics.Canvas(thumb).drawBitmap(
            noise,
            android.graphics.Rect(0, 0, noiseW, noiseH),
            android.graphics.Rect(0, 0, thumb.width, thumb.height),
            paint,
        )
    } finally {
        noise.recycle()
    }
}

/** FNV-1a de 32 bits, o `__grainHash` do atual. */
private fun proThumbGrainHash(s: String): Int {
    var hash = 2166136261L.toInt()
    for (ch in s) {
        hash = hash xor ch.code
        hash *= 16777619
    }
    return hash
}

/** Hash FNV-1a do conteúdo da miniatura base (token da foto). */
private fun proThumbPhotoToken(base: Bitmap): Int {
    val pixels = IntArray(base.width * base.height)
    base.getPixels(pixels, 0, base.width, 0, 0, base.width, base.height)
    var hash = 2166136261L.toInt()
    for (pixel in pixels) {
        hash = (hash xor pixel) * 16777619
    }
    return hash
}

/** mulberry32 do atual (`__grainRand`): resultado em 0..1. */
private class Mulberry32(seed: Int) {
    private var a = seed

    fun next(): Double {
        a += 0x6D2B79F5
        var t = (a xor (a ushr 15)) * (1 or a)
        t = (t + (t xor (t ushr 7)) * (61 or t)) xor t
        return ((t xor (t ushr 14)).toLong() and 0xFFFFFFFFL) /
            4294967296.0
    }
}

// --- Curvas -----------------------------------------------------------------

/**
 * Editor de curvas: chips de canal (RGB/R/G/B), gráfico com grade,
 * histograma de luminância ao fundo e pontos arrastáveis. Toque na
 * linha cria um ponto; toque duplo num ponto apaga (pontas ficam).
 */
@Composable
private fun CurvesContent(
    strings: UiStrings,
    state: CorProState,
    onStateChange: (CorProState) -> Unit,
    photoBitmap: Bitmap?,
    channel: CurveChannel = CurveChannel.RGB,
    onChannelChange: (CurveChannel) -> Unit = {},
    graphOnPhoto: Boolean = false,
) {
    val points = state.curves.pointsOf(channel)
    val inverted = CurveChannel.entries.filter {
        curveIsInverted(state.curves.pointsOf(it))
    }

    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        CurveChannel.entries.forEach { ch ->
            val selected = ch == channel
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (selected) LenzOrange.copy(alpha = 0.13f)
                        else LenzSurfaceVariant,
                    )
                    .border(
                        2.dp,
                        if (selected) LenzOrange
                        else Color.White.copy(alpha = 0.14f),
                        RoundedCornerShape(50),
                    )
                    .clickable { onChannelChange(ch) },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(Color(ch.colorArgb)),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    ch.label,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) Color.White else Color(0xFFD8DEE3),
                )
            }
        }
    }

    Spacer(Modifier.height(10.dp))

    if (!graphOnPhoto) CurveEditor(
        points = points,
        channelColor = Color(channel.colorArgb),
        photoBitmap = photoBitmap,
        onPointsChange = { newPoints ->
            onStateChange(state.copy(curves = state.curves.with(channel, newPoints)))
        },
    )

    if (inverted.isNotEmpty()) {
        Text(
            strings.curveInverted(
                inverted.joinToString(", ") { it.label },
            ),
            fontSize = 12.sp,
            lineHeight = 18.6.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFFFFB340),
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
        )
    }

    Text(
        strings.curveHint,
        fontSize = 12.sp,
        lineHeight = 18.6.sp,
        color = LenzTextSecondary,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
    )
}

@Composable
fun CurveEditor(
    points: List<CurvePoint>,
    channelColor: Color,
    photoBitmap: Bitmap?,
    onPointsChange: (List<CurvePoint>) -> Unit,
    overlay: Boolean = false,
) {
    // Histograma de luminância (64 faixas), amostrado da prévia.
    val histogram = remember(photoBitmap) {
        val bmp = photoBitmap ?: return@remember FloatArray(64)
        val bins = FloatArray(64)
        val stepX = maxOf(1, bmp.width / 256)
        val stepY = maxOf(1, bmp.height / 256)
        val row = IntArray(bmp.width)
        var y = 0
        while (y < bmp.height) {
            bmp.getPixels(row, 0, bmp.width, 0, y, bmp.width, 1)
            var x = 0
            while (x < bmp.width) {
                val px = row[x]
                val lum = 0.2126f * ((px shr 16) and 0xFF) +
                    0.7152f * ((px shr 8) and 0xFF) +
                    0.0722f * (px and 0xFF)
                bins[(lum / 4f).toInt().coerceIn(0, 63)] += 1f
                x += stepX
            }
            y += stepY
        }
        val maxBin = bins.maxOrNull() ?: 1f
        if (maxBin > 0f) for (i in bins.indices) bins[i] /= maxBin
        bins
    }
    val lut = remember(points) { CorProEngine.curveLut(points) }
    var dragIndex by remember { mutableStateOf(-1) }
    // O detector de gesto não pode reiniciar quando os pontos mudam no
    // meio do arrasto: lê sempre o estado mais recente via updatedState.
    val currentPoints by androidx.compose.runtime.rememberUpdatedState(points)
    val currentOnPointsChange by androidx.compose.runtime.rememberUpdatedState(onPointsChange)

    // .pro-curve-wrap: surface, borda --line, raio 20, padding 10;
    // canvas 190, fundo --bg, raio 8.
    Box(
        modifier = if (overlay) {
            Modifier.fillMaxSize()
                .clip(RoundedCornerShape(18.dp))
                .background(Color.Black.copy(alpha = 0.45f))
                .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(18.dp))
                .padding(8.dp)
        } else {
            Modifier.fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(LenzSurface)
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
                .padding(10.dp)
        },
    ) {
    Box(
        modifier = if (overlay) {
            Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp))
        } else {
            Modifier.fillMaxWidth().height(190.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF0A0A0A))
        },
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    val pad = 8.dp.toPx()
                    val pw = size.width - pad * 2
                    val ph = size.height - pad * 2
                    fun pointPx(p: CurvePoint) = Offset(
                        pad + pw * p.x / 255f,
                        pad + ph * (1f - p.y / 255f),
                    )
                    fun toValue(offset: Offset): Pair<Int, Int> {
                        val vx = ((offset.x - pad) / pw * 255f).roundToInt()
                            .coerceIn(0, 255)
                        val vy = ((1f - (offset.y - pad) / ph) * 255f).roundToInt()
                            .coerceIn(0, 255)
                        return vx to vy
                    }
                    fun hitIndex(offset: Offset): Int {
                        var hit = -1
                        var best = Float.MAX_VALUE
                        currentPoints.forEachIndexed { i, p ->
                            val pp = pointPx(p)
                            val d = hypot(pp.x - offset.x, pp.y - offset.y)
                            if (d < 64f && d < best) {
                                best = d
                                hit = i
                            }
                        }
                        return hit
                    }
                    var lastTapTime = 0L
                    var lastTapPos = Offset.Zero
                    awaitPointerEventScope {
                        while (true) {
                            val down = awaitFirstDown()
                            val now = down.uptimeMillis
                            var hit = hitIndex(down.position)
                            val isDoubleTap = now - lastTapTime < 350 &&
                                hypot(
                                    down.position.x - lastTapPos.x,
                                    down.position.y - lastTapPos.y,
                                ) < 64f
                            lastTapTime = now
                            lastTapPos = down.position
                            if (isDoubleTap && hit > 0 && hit < currentPoints.lastIndex) {
                                // Toque duplo apaga o ponto (pontas ficam).
                                currentOnPointsChange(currentPoints.filterIndexed { i, _ -> i != hit })
                                dragIndex = -1
                                waitForUpOrCancellation()
                                continue
                            }
                            var current = currentPoints
                            if (hit < 0) {
                                if (currentPoints.size >= 12) {
                                    waitForUpOrCancellation()
                                    continue
                                }
                                val (vx, vy) = toValue(down.position)
                                val nx = vx.coerceIn(2, 253)
                                current = (currentPoints + CurvePoint(nx, vy))
                                    .sortedBy { it.x }
                                hit = current.indexOfFirst { it.x == nx }
                                currentOnPointsChange(current)
                            }
                            dragIndex = hit
                            // Arrasto: pontas com x travado; meio entre vizinhos.
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id }
                                    ?: break
                                if (!change.pressed) break
                                if (change.positionChange() != Offset.Zero) {
                                    change.consume()
                                    val (vx, vy) = toValue(change.position)
                                    val idx = dragIndex
                                    if (idx in current.indices) {
                                        val newX = when {
                                            idx == 0 -> 0
                                            idx == current.lastIndex -> 255
                                            else -> vx.coerceIn(
                                                current[idx - 1].x + 3,
                                                current[idx + 1].x - 3,
                                            )
                                        }
                                        current = current.mapIndexed { i, p ->
                                            if (i == idx) CurvePoint(newX, vy) else p
                                        }
                                        currentOnPointsChange(current)
                                    }
                                }
                            }
                            dragIndex = -1
                        }
                    }
                },
        ) {
            val pad = 8.dp.toPx()
            val pw = size.width - pad * 2
            val ph = size.height - pad * 2

            // Histograma ao fundo.
            val binW = pw / 64f
            for (i in 0 until 64) {
                val h = histogram[i] * ph
                if (h > 0f) {
                    drawRect(
                        color = Color.White.copy(alpha = 0.14f),
                        topLeft = Offset(pad + i * binW, pad + ph - h),
                        size = androidx.compose.ui.geometry.Size(binW, h),
                    )
                }
            }
            // Grade 4×4 + diagonal.
            for (i in 0..4) {
                val gx = pad + pw * i / 4f
                val gy = pad + ph * i / 4f
                drawLine(
                    Color.White.copy(alpha = 0.13f),
                    Offset(gx, pad), Offset(gx, pad + ph), strokeWidth = 1f,
                )
                drawLine(
                    Color.White.copy(alpha = 0.13f),
                    Offset(pad, gy), Offset(pad + pw, gy), strokeWidth = 1f,
                )
            }
            drawLine(
                Color.White.copy(alpha = 0.28f),
                Offset(pad, pad + ph), Offset(pad + pw, pad), strokeWidth = 1f,
            )
            // Curva (LUT a cada 2 níveis, como no app atual).
            val path = Path()
            var v = 0
            while (v < 256) {
                val px = pad + pw * v / 255f
                val py = pad + ph * (1f - lut[v] / 255f)
                if (v == 0) path.moveTo(px, py) else path.lineTo(px, py)
                v += 2
            }
            drawPath(path, channelColor, style = Stroke(width = 3f))
            // Pontos.
            points.forEachIndexed { i, p ->
                val center = Offset(
                    pad + pw * p.x / 255f,
                    pad + ph * (1f - p.y / 255f),
                )
                val radius = if (overlay) {
                    if (i == dragIndex) 8.dp.toPx() else 6.5.dp.toPx()
                } else if (i == dragIndex) 5.5.dp.toPx() else 4.dp.toPx()
                drawCircle(if (overlay) LenzOrange else Color(0xFF272D33), radius, center)
                drawCircle(channelColor, radius, center, style = Stroke(width = 3f))
            }
        }
    }
    }
}

// --- HSL --------------------------------------------------------------------

/** HSL: 8 cores + Matiz/Saturação/Luminosidade (-100 a 100). */
@Composable
private fun HslContent(
    strings: UiStrings,
    language: AppLanguage,
    state: CorProState,
    onStateChange: (CorProState) -> Unit,
) {
    var band by remember { mutableStateOf(HslBand.RED) }
    val adjust = state.hslOf(band)

    LazyRow(
        modifier = Modifier.fillMaxWidth()
            .padding(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(HslBand.entries) { b ->
            val selected = b == band
            Box(
                contentAlignment = Alignment.Center,
                modifier = if (selected) {
                    Modifier.border(2.dp, LenzOrange, CircleShape).padding(2.dp)
                } else {
                    Modifier.padding(2.dp)
                },
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(b.colorArgb))
                        .then(
                            if (selected) Modifier.border(3.dp, Color.White, CircleShape)
                            else Modifier,
                        )
                        .clickable { band = b },
                )
                if (!state.hslOf(b).isZero) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                    )
                }
            }
        }
    }

    Spacer(Modifier.height(4.dp))
    Text(
        hslBandLabel(band, language),
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        modifier = Modifier.padding(horizontal = 16.dp),
    )
    Spacer(Modifier.height(6.dp))

    CorProSliderRow(strings.hue, adjust.h, -100f..100f) {
        onStateChange(state.withHsl(band, adjust.copy(h = it)))
    }
    CorProSliderRow(strings.saturation, adjust.s, -100f..100f) {
        onStateChange(state.withHsl(band, adjust.copy(s = it)))
    }
    CorProSliderRow(strings.luminosity, adjust.l, -100f..100f) {
        onStateChange(state.withHsl(band, adjust.copy(l = it)))
    }
}

// --- Split toning -----------------------------------------------------------

/**
 * Split toning: cor das sombras/realces (amostras do app atual; tocar
 * numa amostra com intensidade zerada já liga em 45, como lá),
 * intensidade e equilíbrio. Tocar no círculo grande abre o seletor
 * de cor livre (HSV + hex), como a folha de cor do app atual; a cor
 * escolhida entra no mesmo hex que o motor já lê.
 */
@Composable
private fun SplitContent(
    strings: UiStrings,
    language: AppLanguage,
    state: CorProState,
    onStateChange: (CorProState) -> Unit,
    miniPreview: (@Composable () -> Unit)? = null,
) {
    val split = state.split
    // Qual círculo está com o seletor aberto: "shadow", "high" ou null.
    var picking by remember { mutableStateOf<String?>(null) }

    fun pickShadow(hex: String) {
        onStateChange(
            state.copy(
                split = split.copy(
                    shadowHex = hex,
                    intensity = if (split.intensity > 0) split.intensity else 45,
                ),
            ),
        )
    }
    fun pickHigh(hex: String) {
        onStateChange(
            state.copy(
                split = split.copy(
                    highHex = hex,
                    intensity = if (split.intensity > 0) split.intensity else 45,
                ),
            ),
        )
    }

    SplitRow(
        label = strings.shadows,
        hex = split.shadowHex,
        swatches = CorProCatalog.shadowSwatches,
        onPick = ::pickShadow,
        onOpenPicker = { picking = "shadow" },
    )
    SplitRow(
        label = strings.highlights,
        hex = split.highHex,
        swatches = CorProCatalog.highSwatches,
        onPick = ::pickHigh,
        onOpenPicker = { picking = "high" },
    )

    CorProSliderRow(strings.intensity, split.intensity, 0f..100f) {
        onStateChange(state.copy(split = split.copy(intensity = it)))
    }
    CorProSliderRow(strings.balance, split.balance, -100f..100f) {
        onStateChange(state.copy(split = split.copy(balance = it)))
    }
    Text(
        pickerCropStrings(language).chooseColorHint,
        fontSize = 12.sp,
        lineHeight = 18.6.sp,
        color = LenzTextSecondary,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
    )
    Text(
        strings.splitHint,
        fontSize = 12.sp,
        lineHeight = 18.6.sp,
        color = LenzTextSecondary,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
    )

    when (picking) {
        "shadow" -> SplitColorPickerSheet(
            strings = strings,
            language = language,
            title = pickerCropStrings(language).shadowColorTitle,
            initialHex = split.shadowHex,
            onDismiss = { picking = null },
            onLivePick = { hex -> pickShadow(hex) },
            miniPreview = miniPreview,
        )
        "high" -> SplitColorPickerSheet(
            strings = strings,
            language = language,
            title = pickerCropStrings(language).highlightColorTitle,
            initialHex = split.highHex,
            onDismiss = { picking = null },
            onLivePick = { hex -> pickHigh(hex) },
            miniPreview = miniPreview,
        )
    }
}

@Composable
private fun SplitRow(
    label: String,
    hex: String,
    swatches: List<String>,
    onPick: (String) -> Unit,
    onOpenPicker: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // .v85-split-trig: círculo puro da cor, sem glifo.
        Box(
            modifier = Modifier
                .pressSpring(0.94f)
                .size(52.dp)
                .clip(CircleShape)
                .background(hexColor(hex))
                .border(2.dp, Color(0xFF454E57), CircleShape)
                .clickable { onOpenPicker() },
        )
        Spacer(Modifier.width(14.dp))
        Column {
            Text(label, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(
                hex.uppercase(),
                fontSize = 11.5.sp,
                fontFamily = PlexMonoFamily,
                color = LenzTextSecondary,
            )
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                swatches.forEach { swatch ->
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(hexColor(swatch))
                            .then(
                                if (swatch.equals(hex, ignoreCase = true)) {
                                    Modifier
                                        .border(2.dp, LenzOrange, CircleShape)
                                        .padding(2.dp)
                                        .border(2.dp, Color.White, CircleShape)
                                } else {
                                    Modifier
                                },
                            )
                            .clickable { onPick(swatch) },
                    )
                }
            }
        }
    }
}

private fun hexColor(hex: String): Color {
    val n = hex.removePrefix("#").toLongOrNull(16) ?: 0L
    return Color(0xFF000000L or n)
}

// --- Compartilhado ----------------------------------------------------------

@Composable
private fun CorProSliderRow(
    label: String,
    value: Int,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Int) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(Modifier.weight(1f))
        Text(
            if (value > 0 && valueRange.start < 0f) "+$value" else "$value",
            fontFamily = PlexMonoFamily,
            fontSize = 12.sp,
            color = LenzTextSecondary,
        )
    }
    LenzSlider(
        value = value.toFloat(),
        onValueChange = { onValueChange(it.roundToInt()) },
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        valueRange = valueRange,
        flavor = LenzSliderFlavor.Generic,
        label = label,
        stateDescription = if (value > 0 && valueRange.start < 0f) {
            "+$value"
        } else {
            "$value"
        },
    )
    Spacer(Modifier.height(12.dp))
}

// --- Seletor de cor livre do split toning -----------------------------------

/**
 * Folha de cor v86 do app atual (#v85ColorSheet, Opção C):
 * mini-prévia ao vivo da foto emoldurada (104×70), chip + hex ao
 * lado, barras HSV, cores sugeridas em fileira rolável e aplicação
 * AO VIVO — cada mudança já vale na prévia (o 'input' de lá);
 * Cancelar/✕/fora restaura a cor original, Definir só fecha (o
 * 'change' de lá). [miniPreview] é a prévia emoldurada atual,
 * fornecida pelo editor; sem ela, caixa #111 como o canvas vazio.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SplitColorPickerSheet(
    strings: UiStrings,
    language: AppLanguage,
    title: String,
    initialHex: String,
    onDismiss: () -> Unit,
    onLivePick: (String) -> Unit,
    miniPreview: (@Composable () -> Unit)? = null,
) {
    val pickerStrings = pickerCropStrings(language)
    // Original congelado na abertura: a aplicação ao vivo muda a
    // cor no pai, então initialHex muda — remember sem chave.
    val originalHex = remember {
        CorProPreferences.normalizeHex(initialHex) ?: "#000000"
    }
    val initialHsv = remember { hexToHsv(originalHex) }
    var hue by remember { mutableFloatStateOf(initialHsv[0]) }
    var saturation by remember { mutableFloatStateOf(initialHsv[1]) }
    var value by remember { mutableFloatStateOf(initialHsv[2]) }
    var hexText by remember { mutableStateOf(originalHex.uppercase()) }
    val currentHex = hsvToHex(hue, saturation, value)
    val currentOnLivePick by rememberUpdatedState(onLivePick)

    fun applyLive(h: Float, sat: Float, v: Float) {
        hue = h.coerceIn(0f, 360f)
        saturation = sat.coerceIn(0f, 1f)
        value = v.coerceIn(0f, 1f)
        val hex = hsvToHex(hue, saturation, value)
        hexText = hex.uppercase()
        currentOnLivePick(hex)
    }
    fun cancel() {
        // Cancelar reverte a prévia só se algo mudou, como lá.
        if (!currentHex.equals(originalHex, ignoreCase = true)) {
            currentOnLivePick(originalHex)
        }
        onDismiss()
    }

    ModalBottomSheet(
        onDismissRequest = { cancel() },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        sheetMaxWidth = 560.dp,
        containerColor = Color(0xC723272B), // rgba(28,28,30,.78)
        scrimColor = Color.Black.copy(alpha = 0.45f),
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.66f)
                .padding(horizontal = 18.dp)
                .padding(top = 10.dp, bottom = 18.dp),
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier.size(width = 38.dp, height = 4.5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.28f)),
                )
            }
            // .v85-sheet-head: título 16.5 + ✕ 32 em círculo --line.
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 8.dp),
            ) {
                Text(
                    title,
                    fontSize = 16.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .semantics { contentDescription = strings.close }
                        .clickable { cancel() },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .pressSpring(0.94f)
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("✕", fontSize = 15.sp, color = Color.White)
                    }
                }
            }
            // .v86-mini-row: mini-prévia 104×70 + meta (rótulo,
            // chip 30 e hex 96×34 mono).
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(bottom = 10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 104.dp, height = 70.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF171A1D))
                        .border(
                            1.dp, Color.White.copy(alpha = 0.16f),
                            RoundedCornerShape(12.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    miniPreview?.invoke()
                }
                Column(
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        pickerStrings.livePreview.uppercase(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.1.sp,
                        color = LenzTextMuted2,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(hexColor(currentHex))
                                .border(
                                    2.dp,
                                    Color.White.copy(alpha = 0.25f),
                                    CircleShape,
                                ),
                        )
                        Box(
                            modifier = Modifier
                                .size(width = 96.dp, height = 34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.Black.copy(alpha = 0.45f))
                                .border(
                                    1.dp,
                                    Color.White.copy(alpha = 0.09f),
                                    RoundedCornerShape(10.dp),
                                )
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            androidx.compose.foundation.text.BasicTextField(
                                value = hexText,
                                onValueChange = { typed ->
                                    val cleaned = typed.filter {
                                        it == '#' || it in '0'..'9' ||
                                            it in 'a'..'f' || it in 'A'..'F'
                                    }.take(7)
                                    hexText = cleaned
                                    // Só hex fechado de 6 dígitos
                                    // aplica, como lá.
                                    if (cleaned.removePrefix("#").length == 6) {
                                        CorProPreferences
                                            .normalizeHex(cleaned)
                                            ?.let { valid ->
                                                val hsv = hexToHsv(valid)
                                                applyLive(
                                                    hsv[0], hsv[1], hsv[2],
                                                )
                                            }
                                    }
                                },
                                singleLine = true,
                                textStyle = androidx.compose.ui.text.TextStyle(
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontFamily = PlexMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.52.sp,
                                ),
                                cursorBrush = androidx.compose.ui.graphics
                                    .SolidColor(LenzOrange),
                            )
                        }
                    }
                }
            }
            PickerBarLabel(strings.hue, "${hue.roundToInt()}°")
            ColorGradientBar(
                colors = (0..6).map { hsvColor(it * 60f, 1f, 1f) },
                fraction = hue / 360f,
                onFractionChange = { applyLive(it * 360f, saturation, value) },
            )
            Spacer(Modifier.height(9.dp))
            PickerBarLabel(
                strings.saturation,
                "${(saturation * 100).roundToInt()}%",
            )
            ColorGradientBar(
                colors = listOf(
                    hsvColor(hue, 0f, value),
                    hsvColor(hue, 1f, value),
                ),
                fraction = saturation,
                onFractionChange = { applyLive(hue, it, value) },
            )
            Spacer(Modifier.height(9.dp))
            PickerBarLabel(
                pickerStrings.brightness,
                "${(value * 100).roundToInt()}%",
            )
            ColorGradientBar(
                colors = listOf(
                    hsvColor(hue, saturation, 0f),
                    hsvColor(hue, saturation, 1f),
                ),
                fraction = value,
                onFractionChange = { applyLive(hue, saturation, it) },
            )
            // .v85-sugg: fileira rolável de sugestões 36, ativa com
            // borda laranja + anel rgba(255,122,0,.35).
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = androidx.compose.foundation.layout
                    .PaddingValues(horizontal = 2.dp, vertical = 6.dp),
                modifier = Modifier.padding(top = 4.dp, bottom = 8.dp),
            ) {
                items(V85Suggestions) { suggestion ->
                    val active = suggestion.equals(
                        currentHex, ignoreCase = true,
                    )
                    Box(
                        modifier = Modifier
                            .pressSpring(0.92f)
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(hexColor(suggestion))
                            .border(
                                2.dp,
                                if (active) LenzOrange
                                else Color.Transparent,
                                CircleShape,
                            )
                            .then(
                                if (active) {
                                    Modifier.padding(2.dp).border(
                                        2.dp,
                                        LenzOrange.copy(alpha = 0.35f),
                                        CircleShape,
                                    )
                                } else {
                                    Modifier
                                },
                            )
                            .clickable {
                                val hsv = hexToHsv(suggestion)
                                applyLive(hsv[0], hsv[1], hsv[2])
                            },
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(top = 10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .pressSpring(0.98f)
                        .weight(1f)
                        .height(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.06f))
                        .border(
                            1.dp, Color.White.copy(alpha = 0.09f),
                            RoundedCornerShape(14.dp),
                        )
                        .clickable { cancel() },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        pickerStrings.cancel,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                    )
                }
                Box(
                    modifier = Modifier
                        .pressSpring(0.98f)
                        .weight(1f)
                        .height(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(LenzOrange)
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        pickerStrings.defineColor,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        // Escuro sobre o laranja (contraste), como os
                        // outros botões laranja; branco ficava ~2,7:1.
                        color = Color(0xFF171A1D),
                    )
                }
            }
        }
    }
}

/** Cores sugeridas da folha v86 (V85_SUGG do web, na ordem). */
private val V85Suggestions = listOf(
    "#2e4a5e", "#e8b07d", "#ff8c42", "#f5d5a8", "#efc39a", "#d89a6a",
    "#4a90d9", "#87ceeb", "#0f5e5c", "#274b63", "#3a2e22", "#7a4a21",
    "#b03a2e", "#5b2a86", "#ffffff", "#000000",
)

/**
 * Folha dropdown v85 do web (#v85DropSheet): título + ✕, opções
 * .v85-opt (48, raio 12; selecionada fundo accent-soft, borda
 * laranja 45% e ✓ laranja). Tocar na já selecionada só fecha.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun V85DropSheet(
    title: String,
    options: List<String>,
    selectedIndex: Int,
    onDismiss: () -> Unit,
    onSelect: (Int) -> Unit,
    closeDescription: String = "Fechar",
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        sheetMaxWidth = 560.dp,
        containerColor = Color(0xD923272B), // rgba(28,28,30,.85)
        scrimColor = Color.Black.copy(alpha = 0.55f),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 10.dp, bottom = 20.dp),
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier.size(width = 36.dp, height = 4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.28f)),
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 14.dp),
            ) {
                Text(
                    title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .semantics {
                            contentDescription = closeDescription
                        }
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .pressSpring(0.94f)
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("✕", fontSize = 18.sp, color = Color.White)
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                options.forEachIndexed { index, label ->
                    val selected = index == selectedIndex
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .pressSpring(0.99f)
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (selected) {
                                    LenzOrange.copy(alpha = 0.14f)
                                } else {
                                    Color.Transparent
                                },
                            )
                            .border(
                                1.dp,
                                if (selected) {
                                    LenzOrange.copy(alpha = 0.45f)
                                } else {
                                    Color.White.copy(alpha = 0.08f)
                                },
                                RoundedCornerShape(12.dp),
                            )
                            .selectable(
                                selected = selected,
                                role = Role.RadioButton,
                            ) {
                                if (!selected) onSelect(index)
                                onDismiss()
                            }
                            .padding(horizontal = 14.dp),
                    ) {
                        Text(
                            label,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            modifier = Modifier.weight(1f),
                        )
                        if (selected) {
                            Text(
                                "✓",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = LenzOrange,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PickerBarLabel(label: String, valueText: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
        )
        Spacer(Modifier.weight(1f))
        Text(
            valueText,
            fontSize = 12.5.sp,
            fontFamily = PlexMonoFamily,
            fontWeight = FontWeight.Medium,
            color = LenzTextSecondary,
        )
    }
}

/**
 * Barra em gradiente arrastável (tocar já move): o "slider" HSV da
 * folha de cor, com o degradê mostrando o que cada posição faz.
 */
@Composable
private fun ColorGradientBar(
    colors: List<Color>,
    fraction: Float,
    onFractionChange: (Float) -> Unit,
) {
    val currentOnFractionChange by rememberUpdatedState(onFractionChange)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(22.dp),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val down = awaitFirstDown()
                            currentOnFractionChange(
                                (down.position.x / size.width).coerceIn(0f, 1f),
                            )
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes
                                    .firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) break
                                if (change.positionChange() != Offset.Zero) {
                                    change.consume()
                                    currentOnFractionChange(
                                        (change.position.x / size.width)
                                            .coerceIn(0f, 1f),
                                    )
                                }
                            }
                        }
                    }
                },
        ) {
            // .v85-range: trilho 4px em gradiente, bolinha branca 22.
            val radius = size.height / 2f
            val trackH = 4.dp.toPx()
            drawRoundRect(
                brush = Brush.horizontalGradient(colors),
                topLeft = Offset(0f, radius - trackH / 2f),
                size = androidx.compose.ui.geometry.Size(size.width, trackH),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                    trackH / 2f, trackH / 2f,
                ),
            )
            val thumbX = (fraction.coerceIn(0f, 1f) * size.width)
                .coerceIn(radius, size.width - radius)
            drawCircle(
                color = Color.Black.copy(alpha = 0.55f),
                radius = radius,
                center = Offset(thumbX, radius + 1.dp.toPx()),
            )
            drawCircle(
                color = Color.White,
                radius = radius,
                center = Offset(thumbX, radius),
            )
        }
    }
}

private fun hsvColor(hue: Float, saturation: Float, value: Float): Color =
    Color(
        android.graphics.Color.HSVToColor(
            floatArrayOf(
                hue.coerceIn(0f, 360f),
                saturation.coerceIn(0f, 1f),
                value.coerceIn(0f, 1f),
            ),
        ),
    )

private fun hexToHsv(hex: String): FloatArray {
    val normalized = CorProPreferences.normalizeHex(hex) ?: "#000000"
    val n = normalized.removePrefix("#").toInt(16)
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(
        (0xFF000000L or n.toLong()).toInt(), hsv,
    )
    return hsv
}

private fun hsvToHex(hue: Float, saturation: Float, value: Float): String {
    val argb = android.graphics.Color.HSVToColor(
        floatArrayOf(
            hue.coerceIn(0f, 360f),
            saturation.coerceIn(0f, 1f),
            value.coerceIn(0f, 1f),
        ),
    )
    return String.format(
        Locale.US, "#%02x%02x%02x",
        (argb shr 16) and 0xFF, (argb shr 8) and 0xFF, argb and 0xFF,
    )
}

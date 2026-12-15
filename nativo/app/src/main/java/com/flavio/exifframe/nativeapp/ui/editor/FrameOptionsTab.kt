package com.flavio.exifframe.nativeapp.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flavio.exifframe.nativeapp.data.frame.CoverQuotes
import com.flavio.exifframe.nativeapp.data.frame.ExifFontChoice
import com.flavio.exifframe.nativeapp.data.frame.FrameBgChoice
import com.flavio.exifframe.nativeapp.data.frame.FrameOptions
import com.flavio.exifframe.nativeapp.data.frame.SideBand
import com.flavio.exifframe.nativeapp.data.settings.UiStrings
import com.flavio.exifframe.nativeapp.ui.theme.LenzOrange
import com.flavio.exifframe.nativeapp.ui.theme.LenzSlider
import com.flavio.exifframe.nativeapp.ui.theme.LenzSliderFlavor
import com.flavio.exifframe.nativeapp.ui.theme.LenzSwitchRow
import com.flavio.exifframe.nativeapp.ui.theme.LenzTextField
import com.flavio.exifframe.nativeapp.ui.theme.LenzTextSecondary
import com.flavio.exifframe.nativeapp.ui.theme.ManropeFamily
import com.flavio.exifframe.nativeapp.ui.theme.OxaniumFamily
import com.flavio.exifframe.nativeapp.ui.theme.PlexMonoFamily
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Aba Moldura (opções), espelhada do `#pane-frame` do app atual:
 * fonte do texto EXIF + itálico/sublinhado, cor da borda/fundo
 * (Branco/Preto/Blur claro/Blur escuro, tocar de novo volta ao
 * original) e, conforme a moldura, controles da Live Moment, fonte
 * das L-Series, lado da faixa e texto da capa. Tudo vale na prévia e
 * na exportação e persiste.
 */
@Composable
internal fun FrameOptionsTabContent(
    strings: UiStrings,
    frameId: String,
    options: FrameOptions,
    location: String,
    onOptionsChange: (FrameOptions) -> Unit,
    onLocationChange: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
    ) {
        Text(
            strings.editorTabs[0],
            fontSize = 14.5.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.15).sp,
            color = Color.White,
            modifier = Modifier.padding(bottom = 4.dp),
        )

        SectionTitle(strings.exifFontTitle, first = true)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FontOption(
                label = strings.fontDefault,
                family = ManropeFamily,
                selected = options.exifFont == ExifFontChoice.PADRAO,
                modifier = Modifier.weight(1f),
            ) { onOptionsChange(options.copy(exifFont = ExifFontChoice.PADRAO)) }
            FontOption(
                label = strings.fontMono,
                family = PlexMonoFamily,
                selected = options.exifFont == ExifFontChoice.MONO,
                modifier = Modifier.weight(1f),
            ) { onOptionsChange(options.copy(exifFont = ExifFontChoice.MONO)) }
            FontOption(
                label = strings.fontSerif,
                family = FontFamily.Serif,
                selected = options.exifFont == ExifFontChoice.SERIF,
                modifier = Modifier.weight(1f),
            ) { onOptionsChange(options.copy(exifFont = ExifFontChoice.SERIF)) }
            FontOption(
                label = strings.fontSystem,
                family = FontFamily.Default,
                selected = options.exifFont == ExifFontChoice.SYSTEM,
                modifier = Modifier.weight(1f),
            ) { onOptionsChange(options.copy(exifFont = ExifFontChoice.SYSTEM)) }
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StyleButton(
                label = "I",
                italic = true,
                underline = false,
                selected = options.exifItalic,
            ) { onOptionsChange(options.copy(exifItalic = !options.exifItalic)) }
            StyleButton(
                label = "U",
                italic = false,
                underline = true,
                selected = options.exifUnderline,
            ) {
                onOptionsChange(options.copy(exifUnderline = !options.exifUnderline))
            }
        }

        SectionTitle(strings.frameBgTitle)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BgOption(
                label = strings.bgWhite,
                brush = Brush.linearGradient(listOf(Color.White, Color.White)),
                selected = options.frameBg == FrameBgChoice.WHITE,
                modifier = Modifier.weight(1f),
            ) { onOptionsChange(options.toggleBg(FrameBgChoice.WHITE)) }
            BgOption(
                label = strings.bgBlack,
                brush = Brush.linearGradient(
                    listOf(Color(0xFF272D33), Color(0xFF272D33)),
                ),
                selected = options.frameBg == FrameBgChoice.BLACK,
                modifier = Modifier.weight(1f),
            ) { onOptionsChange(options.toggleBg(FrameBgChoice.BLACK)) }
            BgOption(
                label = strings.bgBlurLight,
                brush = Brush.linearGradient(
                    listOf(
                        Color(0xFFD7E6F2), Color(0xFFF2E3D3), Color(0xFFCFDCC9),
                    ),
                ),
                selected = options.frameBg == FrameBgChoice.BLUR_LIGHT,
                modifier = Modifier.weight(1f),
            ) { onOptionsChange(options.toggleBg(FrameBgChoice.BLUR_LIGHT)) }
            BgOption(
                label = strings.bgBlurDark,
                brush = Brush.linearGradient(
                    listOf(
                        Color(0xFF33506E), Color(0xFF5E3D24), Color(0xFF1D2B1A),
                    ),
                ),
                selected = options.frameBg == FrameBgChoice.BLUR_DARK,
                modifier = Modifier.weight(1f),
            ) { onOptionsChange(options.toggleBg(FrameBgChoice.BLUR_DARK)) }
        }
        Text(
            strings.frameBgNote,
            fontSize = 12.5.sp,
            color = LenzTextSecondary,
            lineHeight = 19.sp,
            modifier = Modifier.padding(top = 10.dp),
        )

        if (frameId == FrameOptions.GlassCapsuleFrameId) {
            GlassCapsuleControls(strings, options, onOptionsChange)
        }

        if (frameId == "livemoment") {
            LiveMomentControls(strings, options, onOptionsChange)
        }

        if (frameId in FrameOptions.LSeriesFrameIds) {
            SectionTitle(strings.lSeriesFontTitle)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FontOption(
                    label = strings.fontDefault,
                    family = FontFamily.Default,
                    selected = !options.lSeriesOxanium,
                    modifier = Modifier.weight(1f),
                ) { onOptionsChange(options.copy(lSeriesOxanium = false)) }
                FontOption(
                    label = "Oxanium",
                    family = OxaniumFamily,
                    selected = options.lSeriesOxanium,
                    modifier = Modifier.weight(1f),
                ) { onOptionsChange(options.copy(lSeriesOxanium = true)) }
            }
        }

        if (frameId in FrameOptions.SideBandFrameIds) {
            SectionTitle(strings.sideBandTitle)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FontOption(
                    label = strings.sideLeft,
                    family = ManropeFamily,
                    selected = options.sideBand == SideBand.LEFT,
                    modifier = Modifier.weight(1f),
                ) { onOptionsChange(options.copy(sideBand = SideBand.LEFT)) }
                FontOption(
                    label = strings.sideRight,
                    family = ManropeFamily,
                    selected = options.sideBand == SideBand.RIGHT,
                    modifier = Modifier.weight(1f),
                ) { onOptionsChange(options.copy(sideBand = SideBand.RIGHT)) }
            }
        }

        if (frameId in FrameOptions.CoverFrameIds) {
            val cover = options.coverTextFor(frameId)
            SectionTitle(strings.coverTextTitle)
            LenzTextField(
                label = strings.coverTitle,
                value = cover.title,
                placeholder = "Ex: PURE WIND",
                onValueChange = {
                    onOptionsChange(
                        options.withCoverText(
                            frameId, cover.copy(title = it.take(24)),
                        ),
                    )
                },
            )
            Spacer(Modifier.height(12.dp))
            LenzTextField(
                label = strings.coverQuote,
                value = cover.quote,
                placeholder = strings.coverQuotePlaceholder,
                onValueChange = {
                    onOptionsChange(
                        options.withCoverText(
                            frameId, cover.copy(quote = it.take(140)),
                        ),
                    )
                },
            )
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.07f))
                    .border(
                        1.dp, Color.White.copy(alpha = 0.22f),
                        RoundedCornerShape(12.dp),
                    )
                    .clickable {
                        var next = cover.quote
                        var guard = 0
                        while (next == cover.quote && guard < 12) {
                            next = CoverQuotes[Random.nextInt(CoverQuotes.size)]
                            guard++
                        }
                        onOptionsChange(
                            options.withCoverText(
                                frameId, cover.copy(quote = next),
                            ),
                        )
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    strings.coverDice,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                )
            }
            Spacer(Modifier.height(16.dp))
            LenzTextField(
                label = strings.coverPlace,
                value = location,
                placeholder = "Ex: Paris, France",
                onValueChange = onLocationChange,
            )
            Text(
                strings.coverNote,
                fontSize = 12.5.sp,
                color = LenzTextSecondary,
                lineHeight = 19.sp,
                modifier = Modifier.padding(top = 10.dp),
            )
        }
        Spacer(Modifier.height(6.dp))
    }
}

private fun FrameOptions.toggleBg(choice: FrameBgChoice): FrameOptions =
    copy(frameBg = if (frameBg == choice) null else choice)

/** Título de seção (`.section-title`): mono 11, ls .12em, maiúsculas. */
@Composable
private fun SectionTitle(text: String, first: Boolean = false) {
    Text(
        text.uppercase(),
        fontFamily = PlexMonoFamily,
        fontSize = 11.sp,
        letterSpacing = 1.3.sp,
        color = LenzTextSecondary,
        modifier = Modifier.padding(top = if (first) 14.dp else 18.dp, bottom = 10.dp),
    )
}

/** Opção de fonte/lado (`.font-opt`/`.lf-opt`/`.side-opt`). */
@Composable
private fun FontOption(
    label: String,
    family: FontFamily,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (selected) {
                    LenzOrange.copy(alpha = 0.13f)
                } else {
                    Color.White.copy(alpha = 0.06f)
                },
            )
            .border(
                2.dp,
                if (selected) LenzOrange else Color.White.copy(alpha = 0.18f),
                RoundedCornerShape(12.dp),
            )
            .clickable { onClick() }
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            fontFamily = family,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}

/** Botão itálico/sublinhado (`.font-style-btn` 48×48). */
@Composable
private fun StyleButton(
    label: String,
    italic: Boolean,
    underline: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (selected) {
                    LenzOrange.copy(alpha = 0.16f)
                } else {
                    Color.White.copy(alpha = 0.06f)
                },
            )
            .border(
                2.dp,
                if (selected) LenzOrange else Color.White.copy(alpha = 0.18f),
                RoundedCornerShape(12.dp),
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            fontFamily = FontFamily.Serif,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal,
            textDecoration = if (underline) {
                TextDecoration.Underline
            } else {
                TextDecoration.None
            },
            color = Color.White,
        )
    }
}

/** Opção de cor da borda (`.framebg-opt`): bolinha 26 + rótulo. */
@Composable
private fun BgOption(
    label: String,
    brush: Brush,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Column(
        modifier = modifier
            .height(76.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (selected) {
                    LenzOrange.copy(alpha = 0.13f)
                } else {
                    Color.White.copy(alpha = 0.06f)
                },
            )
            .border(
                2.dp,
                if (selected) LenzOrange else Color.White.copy(alpha = 0.18f),
                RoundedCornerShape(14.dp),
            )
            .clickable { onClick() }
            .padding(horizontal = 6.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(brush)
                .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
        )
        Spacer(Modifier.height(7.dp))
        Text(
            label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center,
            lineHeight = 16.sp,
        )
    }
}

/** Controles da Live Moment (`#lmControls`), só nessa moldura. */
@Composable
private fun LiveMomentControls(
    strings: UiStrings,
    options: FrameOptions,
    onOptionsChange: (FrameOptions) -> Unit,
) {
    val lm = options.liveMoment
    fun update(newLm: com.flavio.exifframe.nativeapp.data.frame.LiveMomentOptions) =
        onOptionsChange(options.copy(liveMoment = newLm))

    SectionTitle("Live Moment")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FontOption(
            label = strings.lmComplete,
            family = ManropeFamily,
            selected = lm.variant == "completa",
            modifier = Modifier.weight(1f),
        ) {
            update(
                lm.copy(
                    logo = true, corners = true, params = true, model = true,
                    variant = "completa",
                ),
            )
        }
        FontOption(
            label = strings.lmNoLogo,
            family = ManropeFamily,
            selected = lm.variant == "semlogo",
            modifier = Modifier.weight(1f),
        ) {
            update(
                lm.copy(
                    logo = false, corners = true, params = true, model = true,
                    variant = "semlogo",
                ),
            )
        }
        FontOption(
            label = strings.lmSignature,
            family = ManropeFamily,
            selected = lm.variant == "assinatura",
            modifier = Modifier.weight(1f),
        ) {
            update(
                lm.copy(
                    logo = true, corners = true, params = false, model = true,
                    variant = "assinatura",
                ),
            )
        }
    }
    Spacer(Modifier.height(6.dp))
    LenzSwitchRow(strings.lmLogo, lm.logo, note = strings.lmLogoNote) {
        update(lm.copy(logo = it, variant = ""))
    }
    LenzSwitchRow(strings.lmCorners, lm.corners, note = strings.lmCornersNote) {
        update(lm.copy(corners = it, variant = ""))
    }
    LenzSwitchRow(strings.lmParams, lm.params, note = strings.lmParamsNote) {
        update(lm.copy(params = it, variant = ""))
    }
    LenzSwitchRow(strings.lmModel, lm.model, note = strings.lmModelNote) {
        update(lm.copy(model = it, variant = ""))
    }
    LenzSwitchRow(strings.lmShade, lm.shade, note = strings.lmShadeNote) {
        update(lm.copy(shade = it, variant = ""))
    }
    Spacer(Modifier.height(14.dp))
    LmSlider(
        label = strings.lmScale,
        valueText = "${lm.scale}%",
        value = lm.scale.toFloat(),
        range = 65f..165f,
    ) { update(lm.copy(scale = (it / 5f).roundToInt() * 5)) }
    LmSlider(
        label = strings.lmBottom,
        valueText = "${lm.bottom.roundToInt()}%",
        value = lm.bottom,
        range = 1f..14f,
    ) { update(lm.copy(bottom = (it * 2f).roundToInt() / 2f)) }
}

@Composable
private fun LmSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE6EAED))
        Spacer(Modifier.weight(1f))
        Text(
            valueText,
            fontFamily = PlexMonoFamily,
            fontSize = 12.sp,
            color = LenzTextSecondary,
        )
    }
    LenzSlider(
        value = value,
        onValueChange = onValueChange,
        valueRange = range,
        flavor = LenzSliderFlavor.Generic,
        label = label,
        stateDescription = valueText,
    )
}

/**
 * Controles da Cápsula de Vidro (categoria Vidro): desfoque,
 * refração, brilho, dispersão + geometria (largura/altura/canto/
 * posição). Sliders com tique háptico via LenzSlider, ao vivo na
 * prévia e persistidos nas opções da moldura.
 */
@Composable
private fun GlassCapsuleControls(
    strings: UiStrings,
    options: FrameOptions,
    onOptionsChange: (FrameOptions) -> Unit,
) {
    val gc = options.glassCapsule
    val labels = strings.glassLabels
    fun update(newGc: com.flavio.exifframe.nativeapp.data.frame.GlassCapsuleOptions) =
        onOptionsChange(options.copy(glassCapsule = newGc))

    SectionTitle(labels[0])
    LmSlider(labels[1], "${gc.blur}", gc.blur.toFloat(), 0f..100f) {
        update(gc.copy(blur = it.roundToInt()))
    }
    LmSlider(labels[2], "${gc.refraction}", gc.refraction.toFloat(), 0f..100f) {
        update(gc.copy(refraction = it.roundToInt()))
    }
    LmSlider(labels[3], "${gc.highlight}", gc.highlight.toFloat(), 0f..100f) {
        update(gc.copy(highlight = it.roundToInt()))
    }
    LmSlider(labels[4], "${gc.dispersion}", gc.dispersion.toFloat(), 0f..100f) {
        update(gc.copy(dispersion = it.roundToInt()))
    }
    LmSlider(labels[5], "${gc.width}%", gc.width.toFloat(), 40f..98f) {
        update(gc.copy(width = it.roundToInt()))
    }
    LmSlider(labels[6], "${gc.height}%", gc.height.toFloat(), 7f..22f) {
        update(gc.copy(height = it.roundToInt()))
    }
    LmSlider(labels[7], "${gc.corner}%", gc.corner.toFloat(), 0f..100f) {
        update(gc.copy(corner = it.roundToInt()))
    }
    LmSlider(labels[8], "${gc.horizontal}%", gc.horizontal.toFloat(), 0f..100f) {
        update(gc.copy(horizontal = it.roundToInt()))
    }
    LmSlider(labels[9], "${gc.vertical}%", gc.vertical.toFloat(), 0f..100f) {
        update(gc.copy(vertical = it.roundToInt()))
    }
}

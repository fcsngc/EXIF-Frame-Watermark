package com.flavio.exifframe.nativeapp.frames

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import com.flavio.exifframe.nativeapp.data.exif.ExifData
import com.flavio.exifframe.nativeapp.data.frame.FrameOptions
import com.flavio.exifframe.nativeapp.data.frame.FrameOptionsStore
import com.flavio.exifframe.nativeapp.data.logo.LogoChoice

/**
 * Retângulo da foto dentro do cartão emoldurado, em frações
 * normalizadas do cartão: [left]/[right] são frações da largura do
 * cartão e [top]/[bottom] frações da altura dele (0..1). É o mapa
 * entre as coordenadas normalizadas da foto (onde vivem o desfoque
 * seletivo e o gradiente) e o cartão inteiro que a prévia mostra —
 * sem ele, o círculo/máscara/linha do overlay ficam deslocados da
 * foto nas molduras com faixa.
 */
data class PhotoRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
) {
    val width: Float get() = right - left
    val height: Float get() = bottom - top

    companion object {
        /** Foto de borda a borda: ocupa o cartão inteiro. */
        val Full = PhotoRect(0f, 0f, 1f, 1f)
    }
}

/**
 * Contrato de uma moldura. Cada uma das molduras implementa esta
 * interface: recebe a foto e o EXIF e desenha a prévia (Compose) e a
 * exportação (Canvas em resolução original), com as mesmas proporções —
 * o que se vê é o que sai.
 */
interface FrameRenderer {
    /** Identificador interno estável (o mesmo que favoritos/molduras salvas guardam). */
    val id: String

    /** Nome exibido, ex.: "Horizon". */
    val displayName: String

    /** Aba/categoria, ex.: "Clássico". */
    val category: String

    /**
     * Moldura VIP/Pro (selo na esteira). O padrão é TRUE de
     * propósito (fail-closed): moldura nova que esquecer de declarar
     * nasce travada, nunca liberada por acidente — as gratuitas
     * declaram `override val isVip = false` explicitamente.
     */
    val isVip: Boolean get() = true

    /**
     * Altura do cartão em relação à largura, dada a proporção da foto
     * (largura/altura). A prévia usa pra caber inteira na tela; a
     * exportação usará a mesma conta em resolução original.
     */
    fun cardHeightPerWidth(photoAspect: Float): Float

    /**
     * Onde a foto fica dentro do cartão (ver [PhotoRect]), dada a
     * proporção da foto (largura/altura) — a mesma conta de geometria
     * do [Preview], pra o overlay de desfoque/gradiente desenhar e
     * ler o gesto sobre a foto, não sobre o cartão. O padrão é foto
     * cheia (Live Moment, Só Parâmetros, Cover Pure/Echo, Capa
     * Letras); moldura com faixa sobrescreve. [options] entra porque
     * o lado da faixa lateral (Painéis e Axis, aba Moldura) move a
     * foto; quem chama passa as opções vigentes (o padrão lê o
     * [FrameOptionsStore], como a exportação).
     */
    fun photoRectInCard(
        photoAspect: Float,
        options: FrameOptions = FrameOptionsStore.current,
    ): PhotoRect = PhotoRect.Full

    /**
     * Altura do cartão levando em conta o conteúdo real da faixa
     * (EXIF presente/ausente e logo visível/oculta). Nas molduras de
     * faixa fixa é a mesma de [cardHeightPerWidth]; em
     * Capsule/Centerpiece/Signature a faixa é conteúdo (pílulas,
     * parâmetros, selo/logo, assinatura) e a altura exata sai da
     * mesma conta que dimensiona prévia e exportação — é ela que
     * dimensiona a prévia no editor/Home e ancora o overlay.
     * [exif]/[logo] nulos = altura nominal.
     */
    fun cardHeightPerWidth(
        photoAspect: Float,
        exif: ExifData?,
        logo: LogoChoice?,
    ): Float = cardHeightPerWidth(photoAspect)

    /**
     * [photoRectInCard] com a altura exata da faixa (ver acima):
     * top/bottom normalizados pela altura real do cartão, sem a
     * aproximação das molduras de faixa de conteúdo. O padrão
     * delega pra versão nominal; Capsule/Centerpiece/Signature
     * sobrescrevem com a conta exata.
     */
    fun photoRectInCard(
        photoAspect: Float,
        options: FrameOptions,
        exif: ExifData?,
        logo: LogoChoice?,
    ): PhotoRect = photoRectInCard(photoAspect, options)

    /**
     * Prévia da moldura. [colorFilter] traz os ajustes de foto já compostos
     * (null = sem ajuste) e é aplicado só na foto, nunca no cartão/textos.
     */
    @Composable
    fun Preview(bitmap: Bitmap, exif: ExifData, modifier: Modifier, colorFilter: ColorFilter?, logo: LogoChoice)

    /**
     * Desenha o cartão completo em resolução original: [photo] já vem
     * decodificada em tamanho cheio e girada; o cartão é dimensionado a
     * partir dela (a foto ocupa a mesma fração da largura que na prévia).
     * Fundo transparente fora dos cantos arredondados. [colorMatrixValues]
     * (filtro + ajustes combinados) é aplicado na foto com a mesma matriz
     * da prévia, antes de emoldurar. [logo] é a marca selecionada na aba
     * Logo (cores originais, no lugar do selo); [context] lê o SVG dela.
     */
    fun renderExport(context: Context, photo: Bitmap, exif: ExifData, colorMatrixValues: FloatArray, logo: LogoChoice): Bitmap
}

/**
 * [PhotoRect] a partir da geometria que as molduras já usam no
 * Preview: [left], [top] e [photoWidth] em frações da LARGURA do
 * cartão (a altura da foto sai da proporção dela) e a altura do
 * cartão vindo de [FrameRenderer.cardHeightPerWidth] — a mesma
 * altura nominal que dimensiona a prévia. Nas molduras de faixa com
 * altura fixa isso é exato; Capsule/Centerpiece/Signature usam
 * [photoRectFromExactCardHeight] com a altura real da faixa
 * (conteúdo EXIF/logo), também exata.
 */
internal fun FrameRenderer.photoRectFromCardWidthUnits(
    photoAspect: Float,
    left: Float,
    top: Float,
    photoWidth: Float,
): PhotoRect {
    if (photoAspect <= 0f) return PhotoRect.Full
    val cardH = cardHeightPerWidth(photoAspect)
    if (cardH <= 0f) return PhotoRect.Full
    return PhotoRect(
        left = left,
        top = top / cardH,
        right = left + photoWidth,
        bottom = (top + photoWidth / photoAspect) / cardH,
    )
}

/**
 * [PhotoRect] com a altura EXATA do cartão ([cardHeight] em frações
 * da largura, já incluindo a faixa de conteúdo conforme EXIF/logo):
 * [left]/[top]/[photoWidth] em frações da largura, como em
 * [photoRectFromCardWidthUnits], mas top/bottom normalizados pela
 * altura real — o overlay de Desfoque/Gradiente cai exatamente
 * sobre a foto, sem aproximação vertical.
 */
internal fun photoRectFromExactCardHeight(
    photoAspect: Float,
    left: Float,
    top: Float,
    photoWidth: Float,
    cardHeight: Float,
): PhotoRect {
    if (photoAspect <= 0f || cardHeight <= 0f) return PhotoRect.Full
    return PhotoRect(
        left = left,
        top = top / cardHeight,
        right = left + photoWidth,
        bottom = (top + photoWidth / photoAspect) / cardHeight,
    )
}

/** Molduras já implementadas no nativo, agrupadas por categoria. Cresce fase a fase. */
object FrameCatalog {
    val frames: List<FrameRenderer> = listOf(
        // Clássico
        ClassicParamsFrame,
        ClassicSignFrame,
        ClassicFullFrame,
        HorizonFrame,
        AxisFrame,
        // Minimalista
        WhiteMinimalFrame,
        MinimalWhiteFrame,
        MinimalLineFrame,
        CapsuleFrame,
        VivoCenterFrame,
        ThreeColsFrame,
        SignatureFrame,
        // Vidro (categoria própria: marcas d'água de vidro)
        GlassCapsuleFrame,
        // Editorial
        EditorialRevistaFrame,
        EditorialCapaFrame,
        CapaLetrasFrame,
        // Frame
        FrameWideFrame,
        FrameThinFrame,
        // Cinema
        LetterboxFrame,
        Film35Frame,
        // Parâmetros
        LiveMomentFrame,
        PanelSimpleFrame,
        PanelDetailFrame,
        CenterpieceFrame,
        ParamFootFrame,
        ParamCornerFrame,
        ParamOverlayFrame,
        TechSheetFrame,
        // Cover
        CoverPureFrame,
        CoverEchoFrame,
        CoverElysianFrame,
        // Assinaturas
        HandSignFrame,
    )

    /** Categorias já com molduras no nativo, na ordem das abas do app atual. */
    val categories: List<String> = frames.map { it.category }.distinct()

    fun framesIn(category: String): List<FrameRenderer> =
        frames.filter { it.category == category }
}

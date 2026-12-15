package com.flavio.exifframe.nativeapp.data.settings

import com.flavio.exifframe.nativeapp.data.adjust.AdjustmentKind
import com.flavio.exifframe.nativeapp.data.colorpro.HslBand
import com.flavio.exifframe.nativeapp.data.crop.CropAspect
import com.flavio.exifframe.nativeapp.frames.FrameRenderer

/**
 * Textos de TODA a interface (pílula, Home, editor, Configurações e
 * paywall) nos 4 idiomas — i18n completa, como no app atual. As
 * traduções seguem as tabelas I18N_EN/ES/FR do app atual onde elas
 * existem; o resto foi traduzido no mesmo tom. Nomes de moldura são
 * nomes próprios: só traduzem os que o app atual traduz (Completa,
 * Painéis, Assinatura Manuscrita) — o resto fica como está, igual lá.
 */
data class UiStrings(
    // Pílula / Home
    val frames: String,
    val settings: String,
    val choosePhoto: String,
    val framesCount: (Int) -> String,
    val favorites: String,
    val favoritesEmpty: String,
    val addFavorite: String,
    // Configurações
    val profile: String,
    val signature: String,
    val caption: String,
    val avatar: String,
    val changeAvatar: String,
    val removeAvatar: String,
    val proBenefits: String,
    val proActive: String,
    val proActiveNote: String,
    val proPrice: String,
    val proOnce: String,
    val unlockBenefits: String,
    val restorePurchase: String,
    val tryAgain: String,
    val benefits: List<String>,
    val proCardDesc: String,
    val unlockProTitle: String,
    val proSubtitle: String,
    val continueFree: String,
    val paymentLegal: String,
    val yourSignature: String,
    val signatureActive: String,
    val signatureInactive: String,
    val privacy: String,
    val credits: String,
    val exportSection: String,
    val defaultFormat: String,
    val jpgQuality: String,
    val frameSection: String,
    val defaultLogo: String,
    val fixedExif: String,
    val fixedExifNote: String,
    val language: String,
    val tips: String,
    val about: String,
    val diagnostics: String,
    val version: String,
    val device: String,
    val display: String,
    val noErrors: String,
    val lastErrors: String,
    val clearRecords: String,
    val installer: String,
    val installerPlay: String,
    val installerOther: String,
    // Importação de dados do app atual
    val importData: String,
    val importDataNote: String,
    val importChooseFile: String,
    val importDone: (String) -> String,
    val importFailed: String,
    val importNothing: String,
    // Editor (geral)
    val editorTabs: List<String>,
    val photo: String,
    val edit: String,
    val save: String,
    val export: String,
    val jpgMaxQuality: String,
    val exporting: String,
    val share: String,
    val savedMessage: (Int, Int, String) -> String,
    val exifPreserved: String,
    val exifNotCopied: String,
    val exportFailed: String,
    val openPhotoFailed: String,
    val heicUnsupported: String,
    val openingPhoto: String,
    val readingExif: String,
    val noExif: String,
    val exifDevice: String,
    val exifLens: String,
    val exifFocal: String,
    val exifAperture: String,
    val exifShutter: String,
    val exifDate: String,
    val exifLocation: String,
    val exifDimensions: String,
    val reset: String,
    // Ajustes / Filtros
    val doubleTapResetHint: String,
    val intensity: String,
    val intensityOf: (String) -> String,
    val filterOriginalHint: String,
    // Logo
    val logoSelected: (String, String) -> String,
    val size: String,
    val opacity: String,
    // Parâmetros / Assinatura
    val showExif: String,
    val showDate: String,
    val showLocation: String,
    val editManually: String,
    val deviceModel: String,
    val focalLength: String,
    val aperture: String,
    val shutterSpeed: String,
    val photoDate: String,
    val locationOnFrame: String,
    val paramsHint: String,
    val showSignature: String,
    val signatureText: String,
    val captionOptional: String,
    val yourNameOrAt: String,
    val captionPlaceholder: String,
    val signatureHint: String,
    // Recortar
    val cropFree: String,
    val cropOriginal: String,
    val rotate90: String,
    val zoomLabel: (String) -> String,
    val cropHint: String,
    val cropHintFree: String,
    val cropPhotoDesc: String,
    // Cor Pro
    val corProSubTabs: List<String>,
    val corProActive: String,
    val corProTools: String,
    val resetCorPro: String,
    val presetHint: String,
    val curveInverted: (String) -> String,
    val curveHint: String,
    val hue: String,
    val saturation: String,
    val luminosity: String,
    val shadows: String,
    val highlights: String,
    val balance: String,
    val splitHint: String,
    // Paywall / travas Pro
    val unlockOnPlay: String,
    val playNote: String,
    val pendingNote: String,
    val proUnlocked: String,
    val restoreNone: String,
    val restoreDone: String,
    val purchaseUnavailable: String,
    val lockedFrameNote: String,
    val corProLockedNote: String,
    val close: String,
    // Aba Moldura (opções)
    val exifFontTitle: String,
    val fontDefault: String,
    val fontMono: String,
    val fontSerif: String,
    val fontSystem: String,
    val frameBgTitle: String,
    val bgWhite: String,
    val bgBlack: String,
    val bgBlurLight: String,
    val bgBlurDark: String,
    val frameBgNote: String,
    val lmComplete: String,
    val lmNoLogo: String,
    val lmSignature: String,
    val lmLogo: String,
    val lmLogoNote: String,
    val lmCorners: String,
    val lmCornersNote: String,
    val lmParams: String,
    val lmParamsNote: String,
    val lmModel: String,
    val lmModelNote: String,
    val lmShade: String,
    val lmShadeNote: String,
    val lmScale: String,
    val lmBottom: String,
    /** Rótulos da Cápsula de Vidro: título + 9 controles. */
    val glassLabels: List<String>,
    val lSeriesFontTitle: String,
    val sideBandTitle: String,
    val sideLeft: String,
    val sideRight: String,
    val coverTextTitle: String,
    val coverTitle: String,
    val coverQuote: String,
    val coverQuotePlaceholder: String,
    val coverDice: String,
    val coverPlace: String,
    val coverNote: String,
    val enhancePanelTitle: String,
    val enhanceCompare: String,
    val enhanceOff: String,
    // Ajuda do editor (botão "?"): as Dicas de uso do app atual,
    // cada item "Título: texto" (o título sai em negrito na folha).
    val helpButtonDesc: String,
    val helpTips: List<String>,
)

private val uiStringsCache = mutableMapOf<AppLanguage, UiStrings>()
/** Cache por idioma: reconstruir ~150 campos a cada recomposição
 *  amplificava cada tick de slider (auditoria perf v0.33). */
fun uiStrings(language: AppLanguage): UiStrings =
    synchronized(uiStringsCache) {
        uiStringsCache.getOrPut(language) { buildUiStrings(language) }
    }

private fun buildUiStrings(language: AppLanguage): UiStrings = when (language) {
    AppLanguage.PT -> UiStrings(
        frames = "Molduras", settings = "Configurações",
        choosePhoto = "Escolher foto",
        framesCount = { n -> if (n == 1) "1 moldura" else "$n molduras" },
        favorites = "Favoritos",
        favoritesEmpty = "Toque na estrela de uma moldura pra ela aparecer aqui.",
        addFavorite = "Adicionar",
        profile = "Perfil",
        signature = "Assinatura", caption = "Legenda",
        avatar = "Foto de perfil", changeAvatar = "Trocar foto",
        removeAvatar = "Remover",
        proBenefits = "Benefícios Pro", proActive = "Pro ativo",
        proActiveNote = "Todos os benefícios desbloqueados neste aparelho.",
        proPrice = "R$ 11,90", proOnce = "pagamento único, sem mensalidade",
        unlockBenefits = "Desbloquear benefícios",
        restorePurchase = "Restaurar compra",
        tryAgain = "Tentar de novo",
        benefits = listOf(
            "Cápsula de Vidro — moldura de vidro com refração, brilho e dispersão ajustáveis",
            "Edição em lote — aplique seus ajustes e exporte várias fotos de uma vez",
            "Cor Pro — curvas, HSL, split toning e ajustes finos de cor",
            "Presets de filme — looks clássicos prontos pra aplicar",
            "Molduras exclusivas — Cover, Capa Letras, Live Moment, Painéis, Horizon, Centerpiece, Capsule, Signature e Axis",
            "EXIF fixo padrão — seus dados salvos pra fotos sem EXIF",
        ),
        proCardDesc = "Cápsula de Vidro, edição em lote, Cor Pro, presets de filme, molduras exclusivas e EXIF fixo padrão — tudo liberado de uma vez.",
        unlockProTitle = "Desbloqueie o LenzFrame Pro",
        proSubtitle = "Todas as ferramentas avançadas, liberadas para sempre.",
        continueFree = "Continuar com a versão grátis",
        paymentLegal = "Pagamento processado pela Google Play.",
        yourSignature = "Sua assinatura", signatureActive = "Assinatura ativa", signatureInactive = "Assinatura desativada",
        privacy = "Privacidade", credits = "Créditos",
        exportSection = "Exportação", defaultFormat = "Formato padrão",
        jpgQuality = "Qualidade do JPG",
        frameSection = "Moldura", defaultLogo = "Logo padrão",
        fixedExif = "EXIF fixo padrão",
        fixedExifNote = "Preenche os campos que a foto não tem. Com Priorizar, sobrepõe o EXIF lido.",
        language = "Idioma", tips = "Dicas de uso",
        about = "Sobre e créditos", diagnostics = "Diagnóstico",
        version = "Versão", device = "Aparelho", display = "Tela",
        noErrors = "Nenhum erro registrado.",
        lastErrors = "Últimos erros registrados neste aparelho",
        clearRecords = "Limpar registros",
        installer = "Instalado por",
        installerPlay = "Google Play",
        installerOther = "fora da Google Play",
        importData = "Importar dados do LenzFrame",
        importDataNote = "Traz favoritos, assinatura, logo e preferências do app atual. Escolha o arquivo de exportação (.json) gerado nele — nada sai do aparelho.",
        importChooseFile = "Escolher arquivo de dados",
        importDone = { "Dados importados: $it." },
        importFailed = "Não consegui ler esse arquivo de dados. Confira se é a exportação do LenzFrame (.json).",
        importNothing = "Nenhum dado reconhecido nesse arquivo.",
        editorTabs = listOf(
            "Moldura", "Ajustes", "Filtros", "Cor Pro", "Assinatura",
            "Logo", "Parâmetros", "Molduras", "Recortar",
        ),
        photo = "Foto", edit = "Editar", save = "Salvar",
        export = "Exportar", jpgMaxQuality = "JPG — qualidade máxima",
        exporting = "Exportando…",
        share = "Compartilhar",
        savedMessage = { w, h, note ->
            "Salvo em Pictures/LenzFrame · $w × $h$note"
        },
        exifPreserved = " · EXIF preservado",
        exifNotCopied = " · EXIF não copiado",
        exportFailed = "Não consegui exportar esta foto.",
        openPhotoFailed = "Não consegui abrir esta foto.",
        heicUnsupported = "Não consegui abrir esta foto HEIC neste aparelho. Converta pra JPG ou escolha outra foto.",
        openingPhoto = "Abrindo foto…",
        readingExif = "Lendo EXIF…",
        noExif = "Esta foto não tem dados EXIF (print, imagem baixada ou " +
            "editada). A moldura mostra só o que existe.",
        exifDevice = "Aparelho", exifLens = "Lente",
        exifFocal = "Distância focal", exifAperture = "Abertura",
        exifShutter = "Velocidade", exifDate = "Data",
        exifLocation = "Localização", exifDimensions = "Dimensões",
        reset = "Redefinir",
        doubleTapResetHint = "Role a esteira · toque 2x no círculo para desligar",
        intensity = "Intensidade",
        intensityOf = { name -> "Intensidade · $name" },
        filterOriginalHint = "Foto original, sem filtro. Toque num visual pra aplicar.",
        logoSelected = { name, category -> "Logo selecionada: $name · $category" },
        size = "Tamanho", opacity = "Opacidade",
        showExif = "Mostrar dados EXIF", showDate = "Mostrar data",
        showLocation = "Mostrar localização",
        editManually = "Editar manualmente",
        deviceModel = "Modelo do aparelho",
        focalLength = "Distância focal", aperture = "Abertura",
        shutterSpeed = "Velocidade", photoDate = "Data da foto",
        locationOnFrame = "Localização (aparece na moldura)",
        paramsHint = "Editar muda a moldura na hora; apagar o campo " +
            "esconde o dado e o ↺ volta ao valor lido da foto.",
        showSignature = "Mostrar assinatura",
        signatureText = "Texto da assinatura",
        captionOptional = "Legenda opcional (aparece na moldura)",
        yourNameOrAt = "Seu nome ou @",
        captionPlaceholder = "Ex: Rio de Janeiro — pôr do sol",
        signatureHint = "A assinatura entra nas molduras com autor " +
            "(Signature, Vivo Centro, Fina com Assinatura, manuscrita, " +
            "Cover...) e fica salva no aparelho.",
        cropFree = "Livre", cropOriginal = "Original",
        rotate90 = "Girar 90°",
        zoomLabel = { z -> "Zoom ${z}×" },
        cropHint = "Pinça pra aproximar (até 4×) e arraste pra enquadrar.",
        cropHintFree = " No Livre, arraste os cantos pra mudar a forma.",
        cropPhotoDesc = "Foto para recortar",
        corProSubTabs = listOf("Presets de filme", "Curvas", "HSL", "Split toning"),
        corProActive = "Cor Pro ativo",
        corProTools = "Ferramentas profissionais de cor.",
        resetCorPro = "Redefinir Cor Pro",
        presetHint = "Toque num preset pra aplicar; toque de novo pra desligar.",
        curveInverted = { channels ->
            "⚠ Curva invertida ($channels) — os meios-tons solarizam. " +
                "Arraste os pontos pra voltar a subir, ou mantenha assim de propósito."
        },
        curveHint = "Toque na linha pra criar um ponto; toque duas vezes num ponto pra apagar.",
        hue = "Matiz", saturation = "Saturação", luminosity = "Luminosidade",
        shadows = "Sombras", highlights = "Realces", balance = "Equilíbrio",
        splitHint = "Negativo pesa pras sombras; positivo, pros realces.",
        unlockOnPlay = "Desbloquear na Google Play",
        playNote = "Esta cópia não foi instalada pela Google Play, então a " +
            "compra acontece na versão da loja. O app continua funcionando " +
            "normalmente sem o Pro.",
        pendingNote = "Pagamento pendente: o Pro libera assim que a Google " +
            "Play confirmar o pagamento.",
        proUnlocked = "Benefícios Pro desbloqueados. Obrigado!",
        restoreNone = "Nenhuma compra encontrada nesta conta.",
        restoreDone = "Compra restaurada: Pro ativo.",
        purchaseUnavailable = "Compra indisponível agora. Tente de novo em instantes.",
        lockedFrameNote = "Moldura VIP: a prévia é livre, exportar é benefício Pro.",
        corProLockedNote = "Presets de filme, curvas, HSL e split toning são benefício Pro.",
        close = "Fechar",
        exifFontTitle = "Fonte do texto EXIF",
        fontDefault = "Padrão", fontMono = "Mono",
        fontSerif = "Serifada", fontSystem = "Sistema",
        frameBgTitle = "Cor da borda / fundo da moldura",
        bgWhite = "Branco", bgBlack = "Preto",
        bgBlurLight = "Blur claro", bgBlurDark = "Blur escuro",
        frameBgNote = "Toque de novo na opção ativa pra voltar ao fundo original da moldura.",
        lmComplete = "Completa", lmNoLogo = "Sem logo", lmSignature = "Assinatura",
        lmLogo = "Logo do selo", lmLogoNote = "Usa o logo selecionado na aba Logo",
        lmCorners = "Cantos vermelhos", lmCornersNote = "Cantos de foco em volta do título",
        lmParams = "Parâmetros", lmParamsNote = "Focal, abertura, velocidade e ISO",
        lmModel = "Modelo", lmModelNote = "Nome do aparelho em negrito na base",
        lmShade = "Gradiente de legibilidade",
        lmShadeNote = "Escurece o rodapé da foto pra marca ler melhor",
        lmScale = "Tamanho da marca", lmBottom = "Distância da base",
        glassLabels = listOf("Cápsula de Vidro", "Desfoque", "Refração", "Brilho", "Dispersão", "Largura", "Altura", "Canto", "Horizontal", "Vertical"),
        lSeriesFontTitle = "Fonte destas molduras",
        sideBandTitle = "Lado da faixa",
        sideLeft = "Esquerda", sideRight = "Direita",
        coverTextTitle = "Texto da capa",
        coverTitle = "Título", coverQuote = "Frase",
        coverQuotePlaceholder = "Escreva uma frase ou sorteie uma",
        coverDice = "∞  Sortear outra frase",
        coverPlace = "Lugar (aparece na capa)",
        coverNote = "Logo, modelo, parâmetros e data não entram na capa.",
        enhancePanelTitle = "Realçar — ajuste automático, só na foto",
        enhanceCompare = "Segurar para comparar",
        enhanceOff = "Desligado",
        helpButtonDesc = "Ajuda e dicas de uso",
        helpTips = listOf(
            "Qualidade máxima: a exportação sai na resolução original da foto, com o EXIF preservado — nada de foto reduzida.",
            "EXIF real vence: o EXIF fixo só preenche fotos sem dados. Com o Priorizar ligado, os valores fixos valem sempre.",
            "Logo é opcional: desligue em \u201cMostrar logo\u201d no editor, ou troque a marca na aba Logo — cada logo mantém a cor original.",
            "Cor Pro: curvas, HSL e split toning ficam na aba Cor Pro do Editar, junto dos presets de filme.",
            "Molduras Cover: título e frase são desenhados sobre a foto, em estilo editorial — ótimo pra capa de post.",
            "Deslize entre as abas: da tela inicial pra trocar de categoria sem tocar nos nomes.",
            "Favorite com a estrela: no card da moldura — ela aparece na aba Favoritos pra você achar rápido.",
            "Toque na foto: no editor pra ver em tela cheia antes de exportar.",
        ),
    )
    AppLanguage.EN -> UiStrings(
        frames = "Frames", settings = "Settings",
        choosePhoto = "Choose photo",
        framesCount = { n -> if (n == 1) "1 frame" else "$n frames" },
        favorites = "Favorites",
        favoritesEmpty = "Tap the star on a frame and it will show up here.",
        addFavorite = "Add",
        profile = "Profile",
        signature = "Signature", caption = "Caption",
        avatar = "Profile photo", changeAvatar = "Change photo",
        removeAvatar = "Remove",
        proBenefits = "Pro Benefits", proActive = "Pro active",
        proActiveNote = "All benefits unlocked on this device.",
        proPrice = "R$ 11.90", proOnce = "one-time payment, no subscription",
        unlockBenefits = "Unlock benefits",
        restorePurchase = "Restore purchase",
        tryAgain = "Try again",
        benefits = listOf(
            "Glass Capsule — glass frame with adjustable refraction, highlight and dispersion",
            "Batch editing — apply your adjustments and export several photos at once",
            "Pro Color — curves, HSL, split toning and fine color adjustments",
            "Film presets — classic looks ready to apply",
            "Exclusive frames — Cover, Big Letters, Live Moment, Panels, Horizon, Centerpiece, Capsule, Signature and Axis",
            "Default fixed EXIF — your saved data for photos without EXIF",
        ),
        proCardDesc = "Glass Capsule, batch editing, Pro Color, film presets, exclusive frames and default fixed EXIF — everything unlocked at once.",
        unlockProTitle = "Unlock LenzFrame Pro",
        proSubtitle = "All the advanced tools, unlocked forever.",
        continueFree = "Continue with the free version",
        paymentLegal = "Payment processed by Google Play.",
        yourSignature = "Your signature", signatureActive = "Signature active", signatureInactive = "Signature off",
        privacy = "Privacy", credits = "Credits",
        exportSection = "Export", defaultFormat = "Default format",
        jpgQuality = "JPG quality",
        frameSection = "Frame", defaultLogo = "Default logo",
        fixedExif = "Default fixed EXIF",
        fixedExifNote = "Fills in the fields the photo is missing. With Prioritize on, it overrides the read EXIF.",
        language = "Language", tips = "Usage tips",
        about = "About & credits", diagnostics = "Diagnostics",
        version = "Version", device = "Device", display = "Display",
        noErrors = "No errors recorded.",
        lastErrors = "Latest errors recorded on this device",
        clearRecords = "Clear records",
        installer = "Installed by",
        installerPlay = "Google Play",
        installerOther = "outside Google Play",
        importData = "Import LenzFrame data",
        importDataNote = "Brings favorites, signature, logo and preferences from the current app. Choose the export file (.json) generated there — nothing leaves the device.",
        importChooseFile = "Choose data file",
        importDone = { "Imported data: $it." },
        importFailed = "Couldn't read that data file. Make sure it is the LenzFrame export (.json).",
        importNothing = "No recognized data in that file.",
        editorTabs = listOf(
            "Frame", "Adjustments", "Filters", "Color Pro", "Signature",
            "Logo", "Parameters", "Frames", "Crop",
        ),
        photo = "Photo", edit = "Edit", save = "Save",
        export = "Export", jpgMaxQuality = "JPG — maximum quality",
        exporting = "Exporting…",
        share = "Share",
        savedMessage = { w, h, note ->
            "Saved to Pictures/LenzFrame · $w × $h$note"
        },
        exifPreserved = " · EXIF preserved",
        exifNotCopied = " · EXIF not copied",
        exportFailed = "Couldn't export this photo.",
        openPhotoFailed = "Couldn't open this photo.",
        heicUnsupported = "Couldn't open this HEIC photo on this device. Convert it to JPG or choose another photo.",
        openingPhoto = "Opening photo…",
        readingExif = "Reading EXIF…",
        noExif = "This photo has no EXIF data (screenshot, downloaded or " +
            "edited image). The frame shows only what exists.",
        exifDevice = "Device", exifLens = "Lens",
        exifFocal = "Focal length", exifAperture = "Aperture",
        exifShutter = "Shutter speed", exifDate = "Date",
        exifLocation = "Location", exifDimensions = "Dimensions",
        reset = "Reset",
        doubleTapResetHint = "Scroll the belt · double-tap a circle to turn it off",
        intensity = "Intensity",
        intensityOf = { name -> "Intensity · $name" },
        filterOriginalHint = "Original photo, no filter. Tap a look to apply it.",
        logoSelected = { name, category -> "Selected logo: $name · $category" },
        size = "Size", opacity = "Opacity",
        showExif = "Show EXIF data", showDate = "Show date",
        showLocation = "Show location",
        editManually = "Edit manually",
        deviceModel = "Device model",
        focalLength = "Focal length", aperture = "Aperture",
        shutterSpeed = "Shutter speed", photoDate = "Photo date",
        locationOnFrame = "Location (shown on the frame)",
        paramsHint = "Editing updates the frame right away; clearing a " +
            "field hides the data and ↺ returns to the value read from the photo.",
        showSignature = "Show signature",
        signatureText = "Signature text",
        captionOptional = "Optional caption (shown on the frame)",
        yourNameOrAt = "Your name or @",
        captionPlaceholder = "E.g.: Rio de Janeiro — sunset",
        signatureHint = "The signature goes on frames with an author " +
            "(Signature, Vivo Centro, Fina com Assinatura, handwritten, " +
            "Cover...) and stays saved on the device.",
        cropFree = "Free", cropOriginal = "Original",
        rotate90 = "Rotate 90°",
        zoomLabel = { z -> "Zoom ${z}×" },
        cropHint = "Pinch to zoom (up to 4×) and drag to frame it.",
        cropHintFree = " In Free mode, drag the corners to reshape.",
        cropPhotoDesc = "Photo to crop",
        corProSubTabs = listOf("Film presets", "Curves", "HSL", "Split toning"),
        corProActive = "Color Pro active",
        corProTools = "Professional color tools.",
        resetCorPro = "Reset Color Pro",
        presetHint = "Tap a preset to apply it; tap again to turn it off.",
        curveInverted = { channels ->
            "⚠ Inverted curve ($channels) — midtones solarize. Drag the " +
                "points back up, or keep it on purpose."
        },
        curveHint = "Tap the line to add a point; double-tap a point to delete it.",
        hue = "Hue", saturation = "Saturation", luminosity = "Luminosity",
        shadows = "Shadows", highlights = "Highlights", balance = "Balance",
        splitHint = "Negative leans to the shadows; positive, to the highlights.",
        unlockOnPlay = "Unlock on Google Play",
        playNote = "This copy wasn't installed from Google Play, so the " +
            "purchase happens in the store version. The app keeps working " +
            "normally without Pro.",
        pendingNote = "Payment pending: Pro unlocks as soon as Google Play " +
            "confirms the payment.",
        proUnlocked = "Pro Benefits unlocked. Thank you!",
        restoreNone = "No purchase found on this account.",
        restoreDone = "Purchase restored: Pro active.",
        purchaseUnavailable = "Purchase unavailable right now. Try again in a moment.",
        lockedFrameNote = "VIP frame: preview is free, exporting is a Pro benefit.",
        corProLockedNote = "Film presets, curves, HSL and split toning are a Pro benefit.",
        close = "Close",
        exifFontTitle = "EXIF text font",
        fontDefault = "Default", fontMono = "Mono",
        fontSerif = "Serif", fontSystem = "System",
        frameBgTitle = "Frame border / background color",
        bgWhite = "White", bgBlack = "Black",
        bgBlurLight = "Light blur", bgBlurDark = "Dark blur",
        frameBgNote = "Tap the active option again to go back to the frame's original background.",
        lmComplete = "Complete", lmNoLogo = "No logo", lmSignature = "Signature",
        lmLogo = "Seal logo", lmLogoNote = "Uses the logo selected in the Logo tab",
        lmCorners = "Red corners", lmCornersNote = "Focus corners around the title",
        lmParams = "Parameters", lmParamsNote = "Focal, aperture, shutter and ISO",
        lmModel = "Model", lmModelNote = "Device name in bold at the base",
        lmShade = "Readability gradient",
        lmShadeNote = "Darkens the photo footer so the mark reads better",
        lmScale = "Mark size", lmBottom = "Distance from base",
        glassLabels = listOf("Glass Capsule", "Blur", "Refraction", "Highlight", "Dispersion", "Width", "Height", "Corner", "Horizontal", "Vertical"),
        lSeriesFontTitle = "Font for these frames",
        sideBandTitle = "Band side",
        sideLeft = "Left", sideRight = "Right",
        coverTextTitle = "Cover text",
        coverTitle = "Title", coverQuote = "Phrase",
        coverQuotePlaceholder = "Write a phrase or draw one",
        coverDice = "∞  Draw another phrase",
        coverPlace = "Place (shown on the cover)",
        coverNote = "Logo, model, parameters and date don't go on the cover.",
        enhancePanelTitle = "Enhance — automatic adjustment, photo only",
        enhanceCompare = "Hold to compare",
        enhanceOff = "Off",
        helpButtonDesc = "Help and usage tips",
        helpTips = listOf(
            "Maximum quality: the export comes out at the photo's original resolution, with the EXIF preserved — no downscaled photo.",
            "Real EXIF wins: the fixed EXIF only fills in photos without data. With Prioritize on, the fixed values always apply.",
            "Logo is optional: turn it off under \u201cShow logo\u201d in the editor, or change the brand in the Logo tab — each logo keeps its original color.",
            "Color Pro: curves, HSL and split toning live in the Color Pro tab of Edit, next to the film presets.",
            "Cover frames: title and phrase are drawn over the photo, in editorial style — great for a post cover.",
            "Swipe between the tabs: on the home screen to switch categories without tapping the names.",
            "Favorite with the star: on the frame card — it shows up in the Favorites tab so you can find it fast.",
            "Tap the photo: in the editor to see it full screen before exporting.",
        ),
    )
    AppLanguage.ES -> UiStrings(
        frames = "Marcos", settings = "Ajustes",
        choosePhoto = "Elegir foto",
        framesCount = { n -> if (n == 1) "1 marco" else "$n marcos" },
        favorites = "Favoritos",
        favoritesEmpty = "Toca la estrella de un marco para que aparezca aquí.",
        addFavorite = "Añadir",
        profile = "Perfil",
        signature = "Firma", caption = "Leyenda",
        avatar = "Foto de perfil", changeAvatar = "Cambiar foto",
        removeAvatar = "Quitar",
        proBenefits = "Beneficios Pro", proActive = "Pro activo",
        proActiveNote = "Todos los beneficios desbloqueados en este dispositivo.",
        proPrice = "R$ 11,90", proOnce = "pago único, sin suscripción",
        unlockBenefits = "Desbloquear beneficios",
        restorePurchase = "Restaurar compra",
        tryAgain = "Intentar de nuevo",
        benefits = listOf(
            "Cápsula de Vidrio — marco de vidrio con refracción, brillo y dispersión ajustables",
            "Edición por lotes — aplica tus ajustes y exporta varias fotos de una vez",
            "Color Pro — curvas, HSL, split toning y ajustes finos de color",
            "Presets de película — looks clásicos listos para aplicar",
            "Marcos exclusivos — Cover, Letras Grandes, Live Moment, Paneles, Horizon, Centerpiece, Capsule, Signature y Axis",
            "EXIF fijo predeterminado — tus datos guardados para fotos sin EXIF",
        ),
        proCardDesc = "Cápsula de Vidrio, edición por lotes, Color Pro, presets de película, marcos exclusivos y EXIF fijo predeterminado — todo desbloqueado de una vez.",
        unlockProTitle = "Desbloquea LenzFrame Pro",
        proSubtitle = "Todas las herramientas avanzadas, desbloqueadas para siempre.",
        continueFree = "Continuar con la versión gratis",
        paymentLegal = "Pago procesado por Google Play.",
        yourSignature = "Tu firma", signatureActive = "Firma activa", signatureInactive = "Firma desactivada",
        privacy = "Privacidad", credits = "Créditos",
        exportSection = "Exportación", defaultFormat = "Formato predeterminado",
        jpgQuality = "Calidad JPG",
        frameSection = "Marco", defaultLogo = "Logo predeterminado",
        fixedExif = "EXIF fijo predeterminado",
        fixedExifNote = "Completa los campos que faltan en la foto. Con Priorizar, reemplaza el EXIF leído.",
        language = "Idioma", tips = "Consejos de uso",
        about = "Acerca de y créditos", diagnostics = "Diagnóstico",
        version = "Versión", device = "Dispositivo", display = "Pantalla",
        noErrors = "Ningún error registrado.",
        lastErrors = "Últimos errores registrados en este dispositivo",
        clearRecords = "Borrar registros",
        installer = "Instalado por",
        installerPlay = "Google Play",
        installerOther = "fuera de Google Play",
        importData = "Importar datos de LenzFrame",
        importDataNote = "Trae favoritos, firma, logo y preferencias de la app actual. Elige el archivo de exportación (.json) generado allí — nada sale del dispositivo.",
        importChooseFile = "Elegir archivo de datos",
        importDone = { "Datos importados: $it." },
        importFailed = "No pude leer ese archivo de datos. Verifica que sea la exportación de LenzFrame (.json).",
        importNothing = "Ningún dato reconocido en ese archivo.",
        editorTabs = listOf(
            "Marco", "Ajustes", "Filtros", "Color Pro", "Firma",
            "Logo", "Parámetros", "Marcos", "Recortar",
        ),
        photo = "Foto", edit = "Editar", save = "Guardar",
        export = "Exportar", jpgMaxQuality = "JPG — calidad máxima",
        exporting = "Exportando…", share = "Compartir",
        savedMessage = { w, h, note ->
            "Guardado en Pictures/LenzFrame · $w × $h$note"
        },
        exifPreserved = " · EXIF conservado",
        exifNotCopied = " · EXIF no copiado",
        exportFailed = "No pude exportar esta foto.",
        openPhotoFailed = "No pude abrir esta foto.",
        heicUnsupported = "No pude abrir esta foto HEIC en este dispositivo. Conviértela a JPG o elige otra foto.",
        openingPhoto = "Abriendo foto…",
        readingExif = "Leyendo EXIF…",
        noExif = "Esta foto no tiene datos EXIF (captura, imagen descargada " +
            "o editada). El marco muestra solo lo que existe.",
        exifDevice = "Dispositivo", exifLens = "Lente",
        exifFocal = "Distancia focal", exifAperture = "Apertura",
        exifShutter = "Velocidad", exifDate = "Fecha",
        exifLocation = "Ubicación", exifDimensions = "Dimensiones",
        reset = "Restablecer",
        doubleTapResetHint = "Desliza la cinta · toca 2 veces un círculo para apagarlo",
        intensity = "Intensidad",
        intensityOf = { name -> "Intensidad · $name" },
        filterOriginalHint = "Foto original, sin filtro. Toca un visual para aplicarlo.",
        logoSelected = { name, category -> "Logo seleccionado: $name · $category" },
        size = "Tamaño", opacity = "Opacidad",
        showExif = "Mostrar datos EXIF", showDate = "Mostrar fecha",
        showLocation = "Mostrar ubicación",
        editManually = "Editar manualmente",
        deviceModel = "Modelo del dispositivo",
        focalLength = "Distancia focal", aperture = "Apertura",
        shutterSpeed = "Velocidad", photoDate = "Fecha de la foto",
        locationOnFrame = "Ubicación (aparece en el marco)",
        paramsHint = "Editar cambia el marco al instante; borrar el campo " +
            "oculta el dato y el ↺ vuelve al valor leído de la foto.",
        showSignature = "Mostrar firma",
        signatureText = "Texto de la firma",
        captionOptional = "Leyenda opcional (aparece en el marco)",
        yourNameOrAt = "Tu nombre o @",
        captionPlaceholder = "Ej.: Río de Janeiro — atardecer",
        signatureHint = "La firma entra en los marcos con autor (Signature, " +
            "Vivo Centro, Fina com Assinatura, manuscrita, Cover...) y " +
            "queda guardada en el dispositivo.",
        cropFree = "Libre", cropOriginal = "Original",
        rotate90 = "Girar 90°",
        zoomLabel = { z -> "Zoom ${z}×" },
        cropHint = "Pellizca para acercar (hasta 4×) y arrastra para encuadrar.",
        cropHintFree = " En Libre, arrastra las esquinas para cambiar la forma.",
        cropPhotoDesc = "Foto para recortar",
        corProSubTabs = listOf("Presets de película", "Curvas", "HSL", "Split toning"),
        corProActive = "Color Pro activo",
        corProTools = "Herramientas profesionales de color.",
        resetCorPro = "Restablecer Color Pro",
        presetHint = "Toca un preset para aplicarlo; toca de nuevo para apagarlo.",
        curveInverted = { channels ->
            "⚠ Curva invertida ($channels) — los medios tonos se solarizan. " +
                "Arrastra los puntos para que vuelva a subir, o déjala así a propósito."
        },
        curveHint = "Toca la línea para crear un punto; toca dos veces un punto para borrarlo.",
        hue = "Matiz", saturation = "Saturación", luminosity = "Luminosidad",
        shadows = "Sombras", highlights = "Luces", balance = "Equilibrio",
        splitHint = "Negativo pesa hacia las sombras; positivo, hacia las luces.",
        unlockOnPlay = "Desbloquear en Google Play",
        playNote = "Esta copia no se instaló desde Google Play, así que la " +
            "compra se hace en la versión de la tienda. La app sigue " +
            "funcionando normalmente sin el Pro.",
        pendingNote = "Pago pendiente: el Pro se libera en cuanto Google " +
            "Play confirme el pago.",
        proUnlocked = "Beneficios Pro desbloqueados. ¡Gracias!",
        restoreNone = "No se encontró ninguna compra en esta cuenta.",
        restoreDone = "Compra restaurada: Pro activo.",
        purchaseUnavailable = "Compra no disponible ahora. Inténtalo en unos instantes.",
        lockedFrameNote = "Marco VIP: la vista previa es libre, exportar es beneficio Pro.",
        corProLockedNote = "Presets de película, curvas, HSL y split toning son beneficio Pro.",
        close = "Cerrar",
        exifFontTitle = "Fuente del texto EXIF",
        fontDefault = "Predeterminada", fontMono = "Mono",
        fontSerif = "Serif", fontSystem = "Sistema",
        frameBgTitle = "Color del borde / fondo del marco",
        bgWhite = "Blanco", bgBlack = "Negro",
        bgBlurLight = "Blur claro", bgBlurDark = "Blur oscuro",
        frameBgNote = "Toca de nuevo la opción activa para volver al fondo original del marco.",
        lmComplete = "Completa", lmNoLogo = "Sin logo", lmSignature = "Firma",
        lmLogo = "Logo del sello", lmLogoNote = "Usa el logo elegido en la pestaña Logo",
        lmCorners = "Esquinas rojas", lmCornersNote = "Esquinas de enfoque alrededor del título",
        lmParams = "Parámetros", lmParamsNote = "Focal, apertura, velocidad e ISO",
        lmModel = "Modelo", lmModelNote = "Nombre del dispositivo en negrita en la base",
        lmShade = "Gradiente de legibilidad",
        lmShadeNote = "Oscurece el pie de la foto para leer mejor la marca",
        lmScale = "Tamaño de la marca", lmBottom = "Distancia de la base",
        glassLabels = listOf("Cápsula de Vidrio", "Desenfoque", "Refracción", "Brillo", "Dispersión", "Ancho", "Alto", "Esquina", "Horizontal", "Vertical"),
        lSeriesFontTitle = "Fuente de estos marcos",
        sideBandTitle = "Lado de la franja",
        sideLeft = "Izquierda", sideRight = "Derecha",
        coverTextTitle = "Texto de la portada",
        coverTitle = "Título", coverQuote = "Frase",
        coverQuotePlaceholder = "Escribe una frase o sortea una",
        coverDice = "∞  Sortear otra frase",
        coverPlace = "Lugar (aparece en la portada)",
        coverNote = "Logo, modelo, parámetros y fecha no van en la portada.",
        enhancePanelTitle = "Realzar — ajuste automático, solo en la foto",
        enhanceCompare = "Mantén para comparar",
        enhanceOff = "Apagado",
        helpButtonDesc = "Ayuda y consejos de uso",
        helpTips = listOf(
            "Calidad máxima: la exportación sale en la resolución original de la foto, con el EXIF conservado: nada de foto reducida.",
            "El EXIF real gana: el EXIF fijo solo completa fotos sin datos. Con Priorizar activado, los valores fijos valen siempre.",
            "El logo es opcional: desactívalo en «Mostrar logo» en el editor, o cambia la marca en la pestaña Logo: cada logo mantiene su color original.",
            "Color Pro: las curvas, el HSL y el split toning están en la pestaña Color Pro de Editar, junto a los presets de película.",
            "Marcos Cover: el título y la frase se dibujan sobre la foto, en estilo editorial: perfectos para la portada de una publicación.",
            "Desliza entre las pestañas: de la pantalla inicial para cambiar de categoría sin tocar los nombres.",
            "Marca como favorito con la estrella: en la tarjeta del marco: aparece en la pestaña Favoritos para encontrarla rápido.",
            "Toca la foto: en el editor para verla a pantalla completa antes de exportar.",
        ),
    )
    AppLanguage.FR -> UiStrings(
        frames = "Cadres", settings = "Réglages",
        choosePhoto = "Choisir une photo",
        framesCount = { n -> if (n == 1) "1 cadre" else "$n cadres" },
        favorites = "Favoris",
        favoritesEmpty = "Touchez l'étoile d'un cadre pour le voir apparaître ici.",
        addFavorite = "Ajouter",
        profile = "Profil",
        signature = "Signature", caption = "Légende",
        avatar = "Photo de profil", changeAvatar = "Changer la photo",
        removeAvatar = "Retirer",
        proBenefits = "Avantages Pro", proActive = "Pro actif",
        proActiveNote = "Tous les avantages débloqués sur cet appareil.",
        proPrice = "R$ 11,90", proOnce = "paiement unique, sans abonnement",
        unlockBenefits = "Débloquer les avantages",
        restorePurchase = "Restaurer l'achat",
        tryAgain = "Réessayer",
        benefits = listOf(
            "Capsule de Verre — cadre en verre avec réfraction, reflet et dispersion réglables",
            "Édition par lot — appliquez vos réglages et exportez plusieurs photos à la fois",
            "Couleur Pro — courbes, HSL, split toning et réglages fins de couleur",
            "Presets film — des looks classiques prêts à appliquer",
            "Cadres exclusifs — Cover, Grandes Lettres, Live Moment, Panneaux, Horizon, Centerpiece, Capsule, Signature et Axis",
            "EXIF fixe par défaut — vos données enregistrées pour les photos sans EXIF",
        ),
        proCardDesc = "Capsule de Verre, édition par lot, Couleur Pro, presets film, cadres exclusifs et EXIF fixe par défaut — tout débloqué en une fois.",
        unlockProTitle = "Débloquez LenzFrame Pro",
        proSubtitle = "Tous les outils avancés, débloqués pour toujours.",
        continueFree = "Continuer avec la version gratuite",
        paymentLegal = "Paiement traité par Google Play.",
        yourSignature = "Votre signature", signatureActive = "Signature active", signatureInactive = "Signature désactivée",
        privacy = "Confidentialité", credits = "Crédits",
        exportSection = "Exportation", defaultFormat = "Format par défaut",
        jpgQuality = "Qualité JPG",
        frameSection = "Cadre", defaultLogo = "Logo par défaut",
        fixedExif = "EXIF fixe par défaut",
        fixedExifNote = "Complète les champs absents de la photo. Avec Prioriser, remplace l'EXIF lu.",
        language = "Langue", tips = "Conseils d'utilisation",
        about = "À propos et crédits", diagnostics = "Diagnostic",
        version = "Version", device = "Appareil", display = "Écran",
        noErrors = "Aucune erreur enregistrée.",
        lastErrors = "Dernières erreurs enregistrées sur cet appareil",
        clearRecords = "Effacer les enregistrements",
        installer = "Installé par",
        installerPlay = "Google Play",
        installerOther = "hors Google Play",
        importData = "Importer les données LenzFrame",
        importDataNote = "Apporte favoris, signature, logo et préférences de l'app actuelle. Choisissez le fichier d'export (.json) généré là-bas — rien ne quitte l'appareil.",
        importChooseFile = "Choisir le fichier de données",
        importDone = { "Données importées : $it." },
        importFailed = "Impossible de lire ce fichier de données. Vérifiez qu'il s'agit de l'export LenzFrame (.json).",
        importNothing = "Aucune donnée reconnue dans ce fichier.",
        editorTabs = listOf(
            "Cadre", "Réglages", "Filtres", "Couleur Pro", "Signature",
            "Logo", "Paramètres", "Cadres", "Recadrer",
        ),
        photo = "Photo", edit = "Modifier", save = "Enregistrer",
        export = "Exporter", jpgMaxQuality = "JPG — qualité maximale",
        exporting = "Exportation…",
        share = "Partager",
        savedMessage = { w, h, note ->
            "Enregistré dans Pictures/LenzFrame · $w × $h$note"
        },
        exifPreserved = " · EXIF conservé",
        exifNotCopied = " · EXIF non copié",
        exportFailed = "Impossible d'exporter cette photo.",
        openPhotoFailed = "Impossible d'ouvrir cette photo.",
        heicUnsupported = "Impossible d'ouvrir cette photo HEIC sur cet appareil. Convertissez-la en JPG ou choisissez une autre photo.",
        openingPhoto = "Ouverture de la photo…",
        readingExif = "Lecture de l'EXIF…",
        noExif = "Cette photo n'a pas de données EXIF (capture, image " +
            "téléchargée ou modifiée). Le cadre ne montre que ce qui existe.",
        exifDevice = "Appareil", exifLens = "Objectif",
        exifFocal = "Distance focale", exifAperture = "Ouverture",
        exifShutter = "Vitesse", exifDate = "Date",
        exifLocation = "Localisation", exifDimensions = "Dimensions",
        reset = "Réinitialiser",
        doubleTapResetHint = "Faites défiler la bande · double-tapez un cercle pour l'éteindre",
        intensity = "Intensité",
        intensityOf = { name -> "Intensité · $name" },
        filterOriginalHint = "Photo originale, sans filtre. Touchez un look pour l'appliquer.",
        logoSelected = { name, category -> "Logo sélectionné : $name · $category" },
        size = "Taille", opacity = "Opacité",
        showExif = "Afficher les données EXIF", showDate = "Afficher la date",
        showLocation = "Afficher la localisation",
        editManually = "Modifier manuellement",
        deviceModel = "Modèle de l'appareil",
        focalLength = "Distance focale", aperture = "Ouverture",
        shutterSpeed = "Vitesse", photoDate = "Date de la photo",
        locationOnFrame = "Localisation (affichée sur le cadre)",
        paramsHint = "Modifier met le cadre à jour aussitôt ; effacer le " +
            "champ masque la donnée et ↺ revient à la valeur lue sur la photo.",
        showSignature = "Afficher la signature",
        signatureText = "Texte de la signature",
        captionOptional = "Légende facultative (affichée sur le cadre)",
        yourNameOrAt = "Votre nom ou @",
        captionPlaceholder = "Ex. : Rio de Janeiro — coucher de soleil",
        signatureHint = "La signature entre dans les cadres avec auteur " +
            "(Signature, Vivo Centro, Fina com Assinatura, manuscrite, " +
            "Cover...) et reste enregistrée sur l'appareil.",
        cropFree = "Libre", cropOriginal = "Original",
        rotate90 = "Pivoter 90°",
        zoomLabel = { z -> "Zoom ${z}×" },
        cropHint = "Pincez pour zoomer (jusqu'à 4×) et glissez pour cadrer.",
        cropHintFree = " En Libre, glissez les coins pour changer la forme.",
        cropPhotoDesc = "Photo à recadrer",
        corProSubTabs = listOf("Presets de film", "Courbes", "HSL", "Split toning"),
        corProActive = "Couleur Pro actif",
        corProTools = "Outils de couleur professionnels.",
        resetCorPro = "Réinitialiser Couleur Pro",
        presetHint = "Touchez un preset pour l'appliquer ; touchez encore pour l'éteindre.",
        curveInverted = { channels ->
            "⚠ Courbe inversée ($channels) — les tons moyens se solarisent. " +
                "Glissez les points pour la faire remonter, ou gardez-la exprès."
        },
        curveHint = "Touchez la ligne pour créer un point ; touchez deux fois un point pour le supprimer.",
        hue = "Teinte", saturation = "Saturation", luminosity = "Luminosité",
        shadows = "Ombres", highlights = "Hautes lumières", balance = "Équilibre",
        splitHint = "Négatif penche vers les ombres ; positif, vers les hautes lumières.",
        unlockOnPlay = "Débloquer sur Google Play",
        playNote = "Cette copie n'a pas été installée depuis Google Play, " +
            "l'achat se fait donc dans la version de la boutique. L'app " +
            "continue de fonctionner normalement sans le Pro.",
        pendingNote = "Paiement en attente : le Pro se débloque dès que " +
            "Google Play confirme le paiement.",
        proUnlocked = "Avantages Pro débloqués. Merci !",
        restoreNone = "Aucun achat trouvé sur ce compte.",
        restoreDone = "Achat restauré : Pro actif.",
        purchaseUnavailable = "Achat indisponible pour le moment. Réessayez dans un instant.",
        lockedFrameNote = "Cadre VIP : l'aperçu est libre, l'export est un avantage Pro.",
        corProLockedNote = "Presets de film, courbes, HSL et split toning sont un avantage Pro.",
        close = "Fermer",
        exifFontTitle = "Police du texte EXIF",
        fontDefault = "Par défaut", fontMono = "Mono",
        fontSerif = "Serif", fontSystem = "Système",
        frameBgTitle = "Couleur de bordure / fond du cadre",
        bgWhite = "Blanc", bgBlack = "Noir",
        bgBlurLight = "Flou clair", bgBlurDark = "Flou sombre",
        frameBgNote = "Touchez à nouveau l'option active pour revenir au fond d'origine du cadre.",
        lmComplete = "Complète", lmNoLogo = "Sans logo", lmSignature = "Signature",
        lmLogo = "Logo du sceau", lmLogoNote = "Utilise le logo choisi dans l'onglet Logo",
        lmCorners = "Coins rouges", lmCornersNote = "Coins de mise au point autour du titre",
        lmParams = "Paramètres", lmParamsNote = "Focale, ouverture, vitesse et ISO",
        lmModel = "Modèle", lmModelNote = "Nom de l'appareil en gras à la base",
        lmShade = "Dégradé de lisibilité",
        lmShadeNote = "Assombrit le bas de la photo pour mieux lire la marque",
        lmScale = "Taille de la marque", lmBottom = "Distance de la base",
        glassLabels = listOf("Capsule de Verre", "Flou", "Réfraction", "Reflet", "Dispersion", "Largeur", "Hauteur", "Coin", "Horizontal", "Vertical"),
        lSeriesFontTitle = "Police de ces cadres",
        sideBandTitle = "Côté de la bande",
        sideLeft = "Gauche", sideRight = "Droite",
        coverTextTitle = "Texte de la couverture",
        coverTitle = "Titre", coverQuote = "Phrase",
        coverQuotePlaceholder = "Écrivez une phrase ou tirez-en une",
        coverDice = "∞  Tirer une autre phrase",
        coverPlace = "Lieu (affiché sur la couverture)",
        coverNote = "Logo, modèle, paramètres et date ne vont pas sur la couverture.",
        enhancePanelTitle = "Rehausser — réglage automatique, photo seulement",
        enhanceCompare = "Maintenir pour comparer",
        enhanceOff = "Désactivé",
        helpButtonDesc = "Aide et conseils d'utilisation",
        helpTips = listOf(
            "Qualité maximale : l'export sort à la résolution d'origine de la photo, avec l'EXIF conservé — aucune photo réduite.",
            "Le vrai EXIF l'emporte : l'EXIF fixe ne complète que les photos sans données. Avec Prioriser activé, les valeurs fixes s'appliquent toujours.",
            "Le logo est facultatif : désactivez-le sous « Afficher le logo » dans l'éditeur, ou changez de marque dans l'onglet Logo — chaque logo garde sa couleur d'origine.",
            "Couleur Pro : les courbes, le TSL et le split toning sont dans l'onglet Couleur Pro d'Éditer, avec les presets de film.",
            "Cadres Cover : le titre et la phrase sont dessinés sur la photo, en style éditorial — idéal pour une couverture de publication.",
            "Glissez entre les onglets : de l'écran d'accueil pour changer de catégorie sans toucher les noms.",
            "Mettez en favori avec l'étoile : sur la carte du cadre — il apparaît dans l'onglet Favoris pour le retrouver vite.",
            "Touchez la photo : dans l'éditeur pour la voir en plein écran avant d'exporter.",
        ),
    )
}

/** Nome da categoria no idioma (a identidade interna continua em PT). */
fun categoryName(category: String, language: AppLanguage): String {
    if (language == AppLanguage.PT) return category
    val table = when (language) {
        AppLanguage.EN -> mapOf(
            "Favoritos" to "Favorites", "Clássico" to "Classic",
            "Minimalista" to "Minimalist", "Parâmetros" to "Parameters",
            "Assinaturas" to "Signatures", "Vidro" to "Glass",
        )
        AppLanguage.ES -> mapOf(
            "Clássico" to "Clásico", "Parâmetros" to "Parámetros",
            "Assinaturas" to "Firmas", "Vidro" to "Vidrio",
        )
        AppLanguage.FR -> mapOf(
            "Favoritos" to "Favoris", "Clássico" to "Classique",
            "Minimalista" to "Minimaliste", "Parâmetros" to "Paramètres",
            "Assinaturas" to "Signatures", "Vidro" to "Verre",
        )
        AppLanguage.PT -> emptyMap()
    }
    return table[category] ?: category
}

/** Nome da moldura: só traduz os que o app atual traduz. */
fun frameDisplayName(frame: FrameRenderer, language: AppLanguage): String {
    if (language == AppLanguage.PT) return frame.displayName
    val table = when (language) {
        AppLanguage.EN -> mapOf(
            "classicfull" to "Complete",
            "panelsimple" to "Simple Panel",
            "paneldetail" to "Detailed Panel",
            "handsign" to "Handwritten Signature",
            "glasscapsule" to "Glass Capsule",
        )
        AppLanguage.ES -> mapOf(
            "panelsimple" to "Panel simple",
            "paneldetail" to "Panel detallado",
            "handsign" to "Firma manuscrita",
            "glasscapsule" to "Cápsula de Vidrio",
        )
        AppLanguage.FR -> mapOf(
            "classicfull" to "Complète",
            "panelsimple" to "Panneau simple",
            "paneldetail" to "Panneau détaillé",
            "handsign" to "Signature manuscrite",
            "glasscapsule" to "Capsule de Verre",
        )
        AppLanguage.PT -> emptyMap()
    }
    return table[frame.id] ?: frame.displayName
}

fun adjustmentLabel(kind: AdjustmentKind, language: AppLanguage): String =
    when (language) {
        AppLanguage.PT -> kind.label
        AppLanguage.EN -> when (kind) {
            AdjustmentKind.ENHANCE -> "Enhance"
            AdjustmentKind.BRIGHTNESS -> "Brightness"
            AdjustmentKind.CONTRAST -> "Contrast"
            AdjustmentKind.SATURATION -> "Saturation"
            AdjustmentKind.TEMPERATURE -> "Temperature"
            AdjustmentKind.TINT -> "Green-Magenta"
            AdjustmentKind.VIGNETTE -> "Vignette"
            AdjustmentKind.BLUR -> "Blur"
            AdjustmentKind.GRAIN -> "Grain"
            AdjustmentKind.GRADIENT -> "Gradient"
            AdjustmentKind.EXPOSURE -> "Exposure"
            AdjustmentKind.SHARPNESS -> "Sharpness"
            AdjustmentKind.SHADOWS -> "Shadows"
            AdjustmentKind.HIGHLIGHTS -> "Highlights"
        }
        AppLanguage.ES -> when (kind) {
            AdjustmentKind.ENHANCE -> "Realzar"
            AdjustmentKind.BRIGHTNESS -> "Brillo"
            AdjustmentKind.CONTRAST -> "Contraste"
            AdjustmentKind.SATURATION -> "Saturación"
            AdjustmentKind.TEMPERATURE -> "Temperatura"
            AdjustmentKind.TINT -> "Verde-magenta"
            AdjustmentKind.VIGNETTE -> "Viñeta"
            AdjustmentKind.BLUR -> "Desenfoque"
            AdjustmentKind.GRAIN -> "Grano"
            AdjustmentKind.GRADIENT -> "Degradado"
            AdjustmentKind.EXPOSURE -> "Exposición"
            AdjustmentKind.SHARPNESS -> "Nitidez"
            AdjustmentKind.SHADOWS -> "Sombras"
            AdjustmentKind.HIGHLIGHTS -> "Luces"
        }
        AppLanguage.FR -> when (kind) {
            AdjustmentKind.ENHANCE -> "Rehausser"
            AdjustmentKind.BRIGHTNESS -> "Luminosité"
            AdjustmentKind.CONTRAST -> "Contraste"
            AdjustmentKind.SATURATION -> "Saturation"
            AdjustmentKind.TEMPERATURE -> "Température"
            AdjustmentKind.TINT -> "Vert-magenta"
            AdjustmentKind.VIGNETTE -> "Vignette"
            AdjustmentKind.BLUR -> "Blur"
            AdjustmentKind.GRAIN -> "Grain"
            AdjustmentKind.GRADIENT -> "Dégradé"
            AdjustmentKind.EXPOSURE -> "Exposition"
            AdjustmentKind.SHARPNESS -> "Netteté"
            AdjustmentKind.SHADOWS -> "Ombres"
            AdjustmentKind.HIGHLIGHTS -> "Hautes lumières"
        }
    }

/** Nome do filtro pelo id (os 12 looks do nativo). */
fun filterDisplayName(id: String, ptName: String, language: AppLanguage): String {
    if (language == AppLanguage.PT) return ptName
    val table = when (language) {
        AppLanguage.EN -> mapOf(
            "bw" to "Black & White", "vintage" to "Vintage",
            "warm" to "Warm", "cool" to "Cool", "drama" to "Dramatic",
            "iluminado" to "Bright", "porcelana" to "Porcelain",
            "suave" to "Soft", "rose" to "Rosé", "rico" to "Rich",
            "petroleo" to "Teal", "cibernetico" to "Cybernetic",
            "esmeralda" to "Emerald", "pretoouro" to "Black & Gold",
            "entardecer" to "Dusk", "neon" to "Neon", "filme" to "Film",
            "desbotado" to "Faded", "monoazul" to "Blue Mono",
        )
        AppLanguage.ES -> mapOf(
            "bw" to "Blanco y negro", "vintage" to "Vintage",
            "warm" to "Cálido", "cool" to "Frío", "drama" to "Dramático",
            "iluminado" to "Iluminado", "porcelana" to "Porcelana",
            "suave" to "Suave", "rose" to "Rosé", "rico" to "Rico",
            "petroleo" to "Azul petróleo", "cibernetico" to "Cibernético",
            "esmeralda" to "Esmeralda", "pretoouro" to "Negro y dorado",
            "entardecer" to "Atardecer", "neon" to "Neón", "filme" to "Película",
            "desbotado" to "Desvanecido", "monoazul" to "Mono azul",
        )
        AppLanguage.FR -> mapOf(
            "bw" to "Noir et blanc", "vintage" to "Vintage",
            "warm" to "Chaud", "cool" to "Froid", "drama" to "Dramatique",
            "iluminado" to "Lumineux", "porcelana" to "Porcelaine",
            "suave" to "Doux", "rose" to "Rosé", "rico" to "Riche",
            "petroleo" to "Bleu pétrole", "cibernetico" to "Cybernétique",
            "esmeralda" to "Émeraude", "pretoouro" to "Noir et doré",
            "entardecer" to "Crépuscule", "neon" to "Néon", "filme" to "Film",
            "desbotado" to "Fanée", "monoazul" to "Mono bleu",
        )
        AppLanguage.PT -> emptyMap()
    }
    return table[id] ?: ptName
}

/** Nome do preset/look da Cor Pro pelo id, como no app atual. */
fun corProPresetName(id: String, ptName: String, language: AppLanguage): String {
    if (language == AppLanguage.PT) return ptName
    val table = when (language) {
        AppLanguage.EN -> mapOf(
            "retrato" to "Warm Portrait", "verao" to "Summer",
            "dourado" to "Golden", "verde-filme" to "Film Green",
            "azul-noturno" to "Night Blue", "rose-suave" to "Soft Rosé",
            "pb-contraste" to "Contrast B&W", "desbotado-frio" to "Cool Faded",
            "look-cromo" to "Vivid Chrome", "look-pb" to "Classic B&W",
            "look-instantaneo" to "Instant", "look-impressao" to "Print",
        )
        AppLanguage.ES -> mapOf(
            "retrato" to "Retrato cálido", "verao" to "Verano",
            "dourado" to "Dorado", "verde-filme" to "Verde película",
            "azul-noturno" to "Azul nocturno", "rose-suave" to "Rosé suave",
            "pb-contraste" to "B/N contraste", "desbotado-frio" to "Desvanecido frío",
            "look-cromo" to "Cromo vivo", "look-pb" to "B/N clásico",
            "look-instantaneo" to "Instantánea", "look-impressao" to "Impresión",
        )
        AppLanguage.FR -> mapOf(
            "retrato" to "Portrait chaud", "verao" to "Été",
            "dourado" to "Doré", "verde-filme" to "Vert film",
            "azul-noturno" to "Bleu nuit", "rose-suave" to "Rosé doux",
            "pb-contraste" to "N&B contraste", "desbotado-frio" to "Fanée froide",
            "look-cromo" to "Chrome vif", "look-pb" to "N&B classique",
            "look-instantaneo" to "Instantané", "look-impressao" to "Tirage",
        )
        AppLanguage.PT -> emptyMap()
    }
    return table[id] ?: ptName
}

fun hslBandLabel(band: HslBand, language: AppLanguage): String =
    when (language) {
        AppLanguage.PT -> band.label
        AppLanguage.EN -> when (band) {
            HslBand.RED -> "Red"; HslBand.ORANGE -> "Orange"
            HslBand.YELLOW -> "Yellow"; HslBand.GREEN -> "Green"
            HslBand.CYAN -> "Cyan"; HslBand.BLUE -> "Blue"
            HslBand.PURPLE -> "Purple"; HslBand.MAGENTA -> "Magenta"
        }
        AppLanguage.ES -> when (band) {
            HslBand.RED -> "Rojo"; HslBand.ORANGE -> "Naranja"
            HslBand.YELLOW -> "Amarillo"; HslBand.GREEN -> "Verde"
            HslBand.CYAN -> "Cian"; HslBand.BLUE -> "Azul"
            HslBand.PURPLE -> "Morado"; HslBand.MAGENTA -> "Magenta"
        }
        AppLanguage.FR -> when (band) {
            HslBand.RED -> "Rouge"; HslBand.ORANGE -> "Orange"
            HslBand.YELLOW -> "Jaune"; HslBand.GREEN -> "Vert"
            HslBand.CYAN -> "Cyan"; HslBand.BLUE -> "Bleu"
            HslBand.PURPLE -> "Violet"; HslBand.MAGENTA -> "Magenta"
        }
    }

fun cropAspectLabel(aspect: CropAspect, strings: UiStrings): String =
    when (aspect) {
        CropAspect.LIVRE -> strings.cropFree
        CropAspect.ORIGINAL -> strings.cropOriginal
        else -> aspect.label
    }

/** Categoria da logo (Smartphones/Câmeras) no idioma. */
fun logoCategoryName(category: String, language: AppLanguage): String =
    when (category) {
        "Câmeras" -> when (language) {
            AppLanguage.EN -> "Cameras"
            AppLanguage.ES -> "Cámaras"
            AppLanguage.FR -> "Appareils photo"
            AppLanguage.PT -> category
        }
        else -> category
    }

/**
 * Textos da rodada C de paridade (filtros Tom/Cor, marca d'água, recorte
 * endireitar/espelhar, logo mostrar/nenhum, sair sem salvar, tela cheia)
 * nos 4 idiomas, seguindo as tabelas do app atual onde elas existem.
 */
data class RoundCStrings(
    val filterCategories: List<String>,
    val tone: String,
    val color: String,
    val zero: String,
    val toneHint: String,
    val toneConfigure: (String) -> String,
    val watermarkSection: String,
    val watermarkTitle: String,
    val watermarkEnable: String,
    val watermarkEnableNote: String,
    val watermarkText: String,
    val watermarkPlaceholder: String,
    val watermarkColor: String,
    val watermarkShadow: String,
    val shadowDark: String,
    val shadowLight: String,
    val shadowNone: String,
    val watermarkRepeat: String,
    val repeatNo: String,
    val repeatYes: String,
    val watermarkAlign: String,
    val alignLeft: String,
    val alignCenter: String,
    val alignRight: String,
    val position: String,
    val showLogo: String,
    val noLogo: String,
    val noLogoSelected: String,
    val logoSelectedName: (String) -> String,
    val straighten: String,
    val rotateMinus90: String,
    val rotatePlus90: String,
    val flipH: String,
    val flipV: String,
    val centerCrop: String,
    val cropCentered: String,
    val cropOrientHint: String,
    val unsavedTitle: String,
    val unsavedBody: String,
    val keepEditing: String,
    val leaveWithoutSaving: String,
    val tapFullscreen: String,
)

private val roundCStringsCache = mutableMapOf<AppLanguage, RoundCStrings>()
/** Cache por idioma: reconstruir ~150 campos a cada recomposição
 *  amplificava cada tick de slider (auditoria perf v0.33). */
fun roundCStrings(language: AppLanguage): RoundCStrings =
    synchronized(roundCStringsCache) {
        roundCStringsCache.getOrPut(language) { buildRoundCStrings(language) }
    }

private fun buildRoundCStrings(language: AppLanguage): RoundCStrings = when (language) {
    AppLanguage.PT -> RoundCStrings(
        filterCategories = listOf("Básico", "Retrato", "Paisagem", "Momento", "Mais"),
        tone = "Tom", color = "Cor", zero = "Zerar",
        toneHint = "Tom esquenta ou esfria o filtro; Cor, a força das cores. Cada filtro guarda seu ajuste.",
        toneConfigure = { "Configurar tonalidade de $it" },
        watermarkSection = "Marca d'água sobre a foto", watermarkTitle = "Marca d'água",
        watermarkEnable = "Ativar marca d'água",
        watermarkEnableNote = "Sobre a foto, separada da moldura",
        watermarkText = "Texto da marca d'água",
        watermarkPlaceholder = "Ex: © Seu nome",
        watermarkColor = "Cor do texto",
        watermarkShadow = "Sombra",
        shadowDark = "Escura", shadowLight = "Clara", shadowNone = "Sem sombra",
        watermarkRepeat = "Repetir (mosaico)",
        repeatNo = "Não", repeatYes = "Sim — proteção",
        watermarkAlign = "Alinhamento da marca d'água",
        alignLeft = "Esquerda", alignCenter = "Centro", alignRight = "Direita",
        position = "Posição",
        showLogo = "Mostrar logo",
        noLogo = "Nenhum logo",
        noLogoSelected = "Nenhum logo selecionado",
        logoSelectedName = { "Logo selecionado: $it" },
        straighten = "Endireitar",
        rotateMinus90 = "↺ Girar -90°", rotatePlus90 = "↻ Girar +90°",
        flipH = "⇋ Espelhar H", flipV = "⇅ Espelhar V",
        centerCrop = "◎ Centralizar",
        cropCentered = "Corte centralizado",
        cropOrientHint = "Arraste a foto pra posicionar e use a pinça pra aproximar.",
        unsavedTitle = "Sair sem salvar?",
        unsavedBody = "Você fez alterações nesta foto que ainda não foram salvas.",
        keepEditing = "Continuar editando",
        leaveWithoutSaving = "Sair sem salvar",
        tapFullscreen = "Toque na imagem para ver em tela cheia",
    )
    AppLanguage.EN -> RoundCStrings(
        filterCategories = listOf("Basic", "Portrait", "Landscape", "Moment", "More"),
        tone = "Tone", color = "Color", zero = "Reset",
        toneHint = "Tone warms or cools the filter; Color, the strength of its colors. Each filter keeps its own adjustment.",
        toneConfigure = { "Configure tone of $it" },
        watermarkSection = "Watermark on the photo", watermarkTitle = "Watermark",
        watermarkEnable = "Enable watermark",
        watermarkEnableNote = "On the photo, separate from the frame",
        watermarkText = "Watermark text",
        watermarkPlaceholder = "E.g.: © Your name",
        watermarkColor = "Text color",
        watermarkShadow = "Shadow",
        shadowDark = "Dark", shadowLight = "Light", shadowNone = "No shadow",
        watermarkRepeat = "Repeat (mosaic)",
        repeatNo = "No", repeatYes = "Yes — protection",
        watermarkAlign = "Watermark alignment",
        alignLeft = "Left", alignCenter = "Center", alignRight = "Right",
        position = "Position",
        showLogo = "Show logo",
        noLogo = "No logo",
        noLogoSelected = "No logo selected",
        logoSelectedName = { "Selected logo: $it" },
        straighten = "Straighten",
        rotateMinus90 = "↺ Rotate -90°", rotatePlus90 = "↻ Rotate +90°",
        flipH = "⇋ Flip H", flipV = "⇅ Flip V",
        centerCrop = "◎ Center",
        cropCentered = "Crop centered",
        cropOrientHint = "Drag the photo to position it and pinch to zoom in.",
        unsavedTitle = "Leave without saving?",
        unsavedBody = "You made changes to this photo that haven't been saved yet.",
        keepEditing = "Keep editing",
        leaveWithoutSaving = "Leave without saving",
        tapFullscreen = "Tap the image to view full screen",
    )
    AppLanguage.ES -> RoundCStrings(
        filterCategories = listOf("Básico", "Retrato", "Paisaje", "Momento", "Más"),
        tone = "Tono", color = "Color", zero = "Restablecer",
        toneHint = "El Tono calienta o enfría el filtro; el Color, la fuerza de sus colores. Cada filtro guarda su ajuste.",
        toneConfigure = { "Configurar tono de $it" },
        watermarkSection = "Marca de agua sobre la foto", watermarkTitle = "Marca de agua",
        watermarkEnable = "Activar marca de agua",
        watermarkEnableNote = "Sobre la foto, separada del marco",
        watermarkText = "Texto de la marca de agua",
        watermarkPlaceholder = "Ej.: © Tu nombre",
        watermarkColor = "Color del texto",
        watermarkShadow = "Sombra",
        shadowDark = "Oscura", shadowLight = "Clara", shadowNone = "Sin sombra",
        watermarkRepeat = "Repetir (mosaico)",
        repeatNo = "No", repeatYes = "Sí — protección",
        watermarkAlign = "Alineación de la marca de agua",
        alignLeft = "Izquierda", alignCenter = "Centro", alignRight = "Derecha",
        position = "Posición",
        showLogo = "Mostrar logo",
        noLogo = "Ningún logo",
        noLogoSelected = "Ningún logo seleccionado",
        logoSelectedName = { "Logo seleccionado: $it" },
        straighten = "Enderezar",
        rotateMinus90 = "↺ Girar -90°", rotatePlus90 = "↻ Girar +90°",
        flipH = "⇋ Espejo H", flipV = "⇅ Espejo V",
        centerCrop = "◎ Centrar",
        cropCentered = "Recorte centrado",
        cropOrientHint = "Arrastra la foto para posicionarla y usa el pellizco para acercar.",
        unsavedTitle = "¿Salir sin guardar?",
        unsavedBody = "Hiciste cambios en esta foto que aún no se guardaron.",
        keepEditing = "Seguir editando",
        leaveWithoutSaving = "Salir sin guardar",
        tapFullscreen = "Toca la imagen para verla a pantalla completa",
    )
    AppLanguage.FR -> RoundCStrings(
        filterCategories = listOf("Basique", "Portrait", "Paysage", "Moment", "Plus"),
        tone = "Ton", color = "Couleur", zero = "Réinitialiser",
        toneHint = "Le Ton réchauffe ou refroidit le filtre ; la Couleur, la force de ses couleurs. Chaque filtre garde son réglage.",
        toneConfigure = { "Configurer la tonalité de $it" },
        watermarkSection = "Filigrane sur la photo", watermarkTitle = "Filigrane",
        watermarkEnable = "Activer le filigrane",
        watermarkEnableNote = "Sur la photo, séparé du cadre",
        watermarkText = "Texte du filigrane",
        watermarkPlaceholder = "Ex. : © Votre nom",
        watermarkColor = "Couleur du texte",
        watermarkShadow = "Ombre",
        shadowDark = "Foncée", shadowLight = "Claire", shadowNone = "Sans ombre",
        watermarkRepeat = "Répéter (mosaïque)",
        repeatNo = "Non", repeatYes = "Oui — protection",
        watermarkAlign = "Alignement du filigrane",
        alignLeft = "Gauche", alignCenter = "Centre", alignRight = "Droite",
        position = "Position",
        showLogo = "Afficher le logo",
        noLogo = "Aucun logo",
        noLogoSelected = "Aucun logo sélectionné",
        logoSelectedName = { "Logo sélectionné : $it" },
        straighten = "Redresser",
        rotateMinus90 = "↺ Pivoter -90°", rotatePlus90 = "↻ Pivoter +90°",
        flipH = "⇋ Miroir H", flipV = "⇅ Miroir V",
        centerCrop = "◎ Centrer",
        cropCentered = "Recadrage centré",
        cropOrientHint = "Faites glisser la photo pour la positionner et pincez pour zoomer.",
        unsavedTitle = "Quitter sans enregistrer ?",
        unsavedBody = "Vous avez apporté des modifications à cette photo qui n'ont pas encore été enregistrées.",
        keepEditing = "Continuer l'édition",
        leaveWithoutSaving = "Quitter sans enregistrer",
        tapFullscreen = "Touchez l'image pour voir en plein écran",
    )
}

/**
 * Textos da rodada D de paridade (Granulado/Gradiente, remover GPS,
 * dados lidos, Sobre mim) nos 4 idiomas, seguindo as tabelas do app
 * atual onde elas existem.
 */
data class RoundDStrings(
    val grainPanelTitle: String,
    val grainSize: String,
    val grainRoughness: String,
    val grainPanelNote: String,
    val gradientPanelTitle: String,
    val gradientIntensity: String,
    val gradientAngle: String,
    val gradientFeather: String,
    val gradientPanelNote: String,
    val removeGps: String,
    val removeGpsNote: String,
    val readData: String,
    val aboutMe: String,
    val aboutMeBody: List<String>,
    val aboutMeInstagram: String,
)

private val roundDStringsCache = mutableMapOf<AppLanguage, RoundDStrings>()
/** Cache por idioma: reconstruir ~150 campos a cada recomposição
 *  amplificava cada tick de slider (auditoria perf v0.33). */
fun roundDStrings(language: AppLanguage): RoundDStrings =
    synchronized(roundDStringsCache) {
        roundDStringsCache.getOrPut(language) { buildRoundDStrings(language) }
    }

private fun buildRoundDStrings(language: AppLanguage): RoundDStrings = when (language) {
    AppLanguage.PT -> RoundDStrings(
        grainPanelTitle = "Granulado — grão de filme, só na foto",
        grainSize = "Tamanho",
        grainRoughness = "Rugosidade",
        grainPanelNote = "A quantidade do grão está no slider grande acima.",
        gradientPanelTitle = "Gradiente linear — filtro graduado, só na foto",
        gradientIntensity = "Intensidade",
        gradientAngle = "Ângulo",
        gradientFeather = "Degradê (suavidade)",
        gradientPanelNote = "Negativo escurece, positivo clareia. Arraste na foto pra posicionar a transição.",
        removeGps = "Remover GPS ao exportar/compartilhar",
        removeGpsNote = "Desligado, o GPS original fica no arquivo exportado.",
        readData = "Dados lidos da foto",
        aboutMe = "Sobre mim",
        aboutMeBody = listOf(
            "Criei esse aplicativo no intuito de cada um poder expressar sua paixão pela fotografia, assim como eu sou ♥️",
            "Feito por um fotógrafo, para fotógrafos.",
        ),
        aboutMeInstagram = "@flavio_photosx no Instagram",
    )
    AppLanguage.EN -> RoundDStrings(
        grainPanelTitle = "Grain — film grain, on the photo only",
        grainSize = "Size",
        grainRoughness = "Roughness",
        grainPanelNote = "The grain amount is on the big slider above.",
        gradientPanelTitle = "Linear gradient — graduated filter, on the photo only",
        gradientIntensity = "Intensity",
        gradientAngle = "Angle",
        gradientFeather = "Feather (softness)",
        gradientPanelNote = "Negative darkens, positive brightens. Drag on the photo to position the transition.",
        removeGps = "Remove GPS when exporting/sharing",
        removeGpsNote = "Off, the original GPS stays in the exported file.",
        readData = "Data read from the photo",
        aboutMe = "About me",
        aboutMeBody = listOf(
            "I created this app so everyone can express their passion for photography, just like I do ♥️",
            "Made by a photographer, for photographers.",
        ),
        aboutMeInstagram = "@flavio_photosx on Instagram",
    )
    AppLanguage.ES -> RoundDStrings(
        grainPanelTitle = "Grano — grano de película, solo en la foto",
        grainSize = "Tamaño",
        grainRoughness = "Rugosidad",
        grainPanelNote = "La cantidad del grano está en el control grande de arriba.",
        gradientPanelTitle = "Degradado lineal — filtro graduado, solo en la foto",
        gradientIntensity = "Intensidad",
        gradientAngle = "Ángulo",
        gradientFeather = "Degradado (suavidad)",
        gradientPanelNote = "Negativo oscurece, positivo aclara. Arrastra en la foto para ubicar la transición.",
        removeGps = "Quitar el GPS al exportar/compartir",
        removeGpsNote = "Apagado, el GPS original queda en el archivo exportado.",
        readData = "Datos leídos de la foto",
        aboutMe = "Sobre mí",
        aboutMeBody = listOf(
            "Creé esta aplicación para que cada uno pueda expresar su pasión por la fotografía, como yo ♥️",
            "Hecho por un fotógrafo, para fotógrafos.",
        ),
        aboutMeInstagram = "@flavio_photosx en Instagram",
    )
    AppLanguage.FR -> RoundDStrings(
        grainPanelTitle = "Grain — grain de film, sur la photo uniquement",
        grainSize = "Taille",
        grainRoughness = "Rugosité",
        grainPanelNote = "La quantité de grain est sur le grand curseur ci-dessus.",
        gradientPanelTitle = "Dégradé linéaire — filtre gradué, sur la photo uniquement",
        gradientIntensity = "Intensité",
        gradientAngle = "Angle",
        gradientFeather = "Dégradé (douceur)",
        gradientPanelNote = "Négatif assombrit, positif éclaircit. Glissez sur la photo pour placer la transition.",
        removeGps = "Retirer le GPS à l'export/partage",
        removeGpsNote = "Désactivé, le GPS d'origine reste dans le fichier exporté.",
        readData = "Données lues de la photo",
        aboutMe = "À propos de moi",
        aboutMeBody = listOf(
            "J'ai créé cette application pour que chacun puisse exprimer sa passion pour la photographie, comme moi ♥️",
            "Fait par un photographe, pour les photographes.",
        ),
        aboutMeInstagram = "@flavio_photosx sur Instagram",
    )
}

/**
 * Textos do seletor de cor livre do split toning e do recorte
 * circular da foto de perfil (rodada v0.22), nos 4 idiomas — classe
 * separada, como RoundC/RoundD, pra não mexer nas construções
 * grandes do [UiStrings].
 */
data class PickerCropStrings(
    val chooseColor: String,
    val chooseColorHint: String,
    val brightness: String,
    val cancel: String,
    val useColor: String,
    val livePreview: String,
    val defineColor: String,
    val formatTitle: String,
    val pngLossless: String,
    val shadowColorTitle: String,
    val highlightColorTitle: String,
    val watermarkColorTitle: String,
    val cropPhotoTitle: String,
    val cropPhotoHint: String,
    val zoom: String,
    val usePhoto: String,
)

fun pickerCropStrings(language: AppLanguage): PickerCropStrings =
    when (language) {
        AppLanguage.PT -> PickerCropStrings(
            chooseColor = "Escolher cor",
            chooseColorHint = "Toque no círculo pra escolher uma cor livre.",
            brightness = "Brilho",
            cancel = "Cancelar",
            useColor = "Usar cor",
            livePreview = "Prévia ao vivo",
            defineColor = "Definir",
            formatTitle = "Formato",
            pngLossless = "PNG — sem perda",
            shadowColorTitle = "Cor das sombras",
            highlightColorTitle = "Cor dos realces",
            watermarkColorTitle = "Cor do texto da marca d'água",
            cropPhotoTitle = "Recortar foto",
            cropPhotoHint = "Arraste pra posicionar; pinça ou slider pra aproximar.",
            zoom = "Zoom",
            usePhoto = "Usar foto",
        )
        AppLanguage.EN -> PickerCropStrings(
            chooseColor = "Choose color",
            chooseColorHint = "Tap the circle to pick a custom color.",
            brightness = "Brightness",
            cancel = "Cancel",
            useColor = "Use color",
            livePreview = "Live preview",
            defineColor = "Set",
            formatTitle = "Format",
            pngLossless = "PNG — lossless",
            shadowColorTitle = "Shadow color",
            highlightColorTitle = "Highlight color",
            watermarkColorTitle = "Watermark text color",
            cropPhotoTitle = "Crop photo",
            cropPhotoHint = "Drag to position; pinch or use the slider to zoom.",
            zoom = "Zoom",
            usePhoto = "Use photo",
        )
        AppLanguage.ES -> PickerCropStrings(
            chooseColor = "Elegir color",
            chooseColorHint = "Toca el círculo para elegir un color personalizado.",
            brightness = "Brillo",
            cancel = "Cancelar",
            useColor = "Usar color",
            livePreview = "Vista previa en vivo",
            defineColor = "Definir",
            formatTitle = "Formato",
            pngLossless = "PNG — sin pérdida",
            shadowColorTitle = "Color de las sombras",
            highlightColorTitle = "Color de las luces",
            watermarkColorTitle = "Color del texto de la marca de agua",
            cropPhotoTitle = "Recortar foto",
            cropPhotoHint = "Arrastra para posicionar; pellizca o usa el control para acercar.",
            zoom = "Zoom",
            usePhoto = "Usar foto",
        )
        AppLanguage.FR -> PickerCropStrings(
            chooseColor = "Choisir une couleur",
            chooseColorHint = "Touchez le cercle pour choisir une couleur personnalisée.",
            brightness = "Luminosité",
            cancel = "Annuler",
            useColor = "Utiliser",
            livePreview = "Aperçu en direct",
            defineColor = "Définir",
            formatTitle = "Format",
            pngLossless = "PNG — sans perte",
            shadowColorTitle = "Couleur des ombres",
            highlightColorTitle = "Couleur des hautes lumières",
            watermarkColorTitle = "Couleur du texte du filigrane",
            cropPhotoTitle = "Recadrer la photo",
            cropPhotoHint = "Glissez pour positionner ; pincez ou utilisez le curseur pour zoomer.",
            zoom = "Zoom",
            usePhoto = "Utiliser la photo",
        )
    }

/**
 * Textos do Desfoque seletivo (painel Total/Radial/Pincel) nos 4
 * idiomas, das tabelas do app atual — classe separada, como
 * RoundC/RoundD/PickerCrop.
 */
data class BlurStrings(
    val panelTitle: String,
    val modeTotal: String,
    val modeRadial: String,
    val modeBrush: String,
    val intensity: String,
    val feather: String,
    val circleSize: String,
    val brushSize: String,
    val keepSharp: String,
    val brushBlur: String,
    val clear: String,
    val invert: String,
    val hint: String,
    val maskCleared: String,
)

fun blurStrings(language: AppLanguage): BlurStrings = when (language) {
    AppLanguage.PT -> BlurStrings(
        panelTitle = "Desfoque seletivo — fundo desfocado, assunto nítido",
        modeTotal = "Total",
        modeRadial = "Radial",
        modeBrush = "Pincel",
        intensity = "Intensidade do desfoque",
        feather = "Suavidade da transição",
        circleSize = "Tamanho do círculo",
        brushSize = "Tamanho do pincel",
        keepSharp = "Manter nítido",
        brushBlur = "Desfocar",
        clear = "Limpar",
        invert = "⇄ Inverter",
        hint = "Radial: arraste na foto pra mover o círculo nítido. " +
            "Pincel: pinte a área que fica nítida.",
        maskCleared = "Máscara limpa",
    )
    AppLanguage.EN -> BlurStrings(
        panelTitle = "Selective blur — blurred background, sharp subject",
        modeTotal = "Full",
        modeRadial = "Radial",
        modeBrush = "Brush",
        intensity = "Blur intensity",
        feather = "Transition softness",
        circleSize = "Circle size",
        brushSize = "Brush size",
        keepSharp = "Keep sharp",
        brushBlur = "Blur",
        clear = "Clear",
        invert = "⇄ Invert",
        hint = "Radial: drag on the photo to move the sharp circle. " +
            "Brush: paint the area that stays sharp.",
        maskCleared = "Mask cleared",
    )
    AppLanguage.ES -> BlurStrings(
        panelTitle = "Desenfoque selectivo — fondo desenfocado, sujeto nítido",
        modeTotal = "Total",
        modeRadial = "Radial",
        modeBrush = "Pincel",
        intensity = "Intensidad del desenfoque",
        feather = "Suavidad de la transición",
        circleSize = "Tamaño del círculo",
        brushSize = "Tamaño del pincel",
        keepSharp = "Mantener nítido",
        brushBlur = "Desenfocar",
        clear = "Limpiar",
        invert = "⇄ Invertir",
        hint = "Radial: arrastra en la foto para mover el círculo nítido. " +
            "Pincel: pinta el área que queda nítida.",
        maskCleared = "Máscara limpia",
    )
    AppLanguage.FR -> BlurStrings(
        panelTitle = "Flou sélectif — arrière-plan flou, sujet net",
        modeTotal = "Total",
        modeRadial = "Radial",
        modeBrush = "Pinceau",
        intensity = "Intensité du flou",
        feather = "Douceur de la transition",
        circleSize = "Taille du cercle",
        brushSize = "Taille du pinceau",
        keepSharp = "Garder net",
        brushBlur = "Flouter",
        clear = "Effacer",
        invert = "⇄ Inverser",
        hint = "Radial : glissez sur la photo pour déplacer le cercle net. " +
            "Pinceau : peignez la zone qui reste nette.",
        maskCleared = "Masque effacé",
    )
}

/**
 * Textos da rodada v0.25: rodapé "mais modelos" da Home
 * (.home-more-models do atual, traduções de lá) e descrições das
 * engrenagens das esteiras (molduras/filtros), nos 4 idiomas.
 */
data class RoundEStrings(
    val moreModels: String,
    val frameOptionsDesc: String,
    val toneOptionsDesc: String,
)

private val roundEStringsCache = mutableMapOf<AppLanguage, RoundEStrings>()
/** Cache por idioma: reconstruir ~150 campos a cada recomposição
 *  amplificava cada tick de slider (auditoria perf v0.33). */
fun roundEStrings(language: AppLanguage): RoundEStrings =
    synchronized(roundEStringsCache) {
        roundEStringsCache.getOrPut(language) { buildRoundEStrings(language) }
    }

private fun buildRoundEStrings(language: AppLanguage): RoundEStrings = when (language) {
    AppLanguage.PT -> RoundEStrings(
        moreModels = "Mais modelos em breve ♥️",
        frameOptionsDesc = "Opções da moldura",
        toneOptionsDesc = "Configurar tonalidade do filtro",
    )
    AppLanguage.EN -> RoundEStrings(
        moreModels = "More frames coming soon ♥️",
        frameOptionsDesc = "Frame options",
        toneOptionsDesc = "Configure filter tone",
    )
    AppLanguage.ES -> RoundEStrings(
        moreModels = "Más modelos próximamente ♥️",
        frameOptionsDesc = "Opciones del marco",
        toneOptionsDesc = "Configurar la tonalidad del filtro",
    )
    AppLanguage.FR -> RoundEStrings(
        moreModels = "Plus de modèles bientôt ♥️",
        frameOptionsDesc = "Options du cadre",
        toneOptionsDesc = "Configurer la tonalité du filtre",
    )
}

/**
 * Textos da auditoria v0.36: EXIF fixo prioritário, modal de remover a
 * Cor Pro pra exportar, paywall conectando, favoritos (a11y) e erro do
 * seletor de foto de perfil, nos 4 idiomas.
 */
data class AuditStrings(
    val fixedPriority: String,
    val fixedPriorityNote: String,
    val removeCorProExport: String,
    val removeCorProBody: String,
    val connectingPlay: String,
    val addFavoriteDesc: (String) -> String,
    val removeFavoriteDesc: (String) -> String,
    val profilePhotoFailed: String,
    val watermarkSummary: String,
    val back: String,
)

private val auditStringsCache = mutableMapOf<AppLanguage, AuditStrings>()

fun auditStrings(language: AppLanguage): AuditStrings =
    synchronized(auditStringsCache) {
        auditStringsCache.getOrPut(language) { buildAuditStrings(language) }
    }

private fun buildAuditStrings(language: AppLanguage): AuditStrings = when (language) {
    AppLanguage.PT -> AuditStrings(
        fixedPriority = "Priorizar EXIF fixo",
        fixedPriorityNote = "Sobrepõe o EXIF lido da foto. Sem priorizar, " +
            "o fixo só preenche os campos vazios.",
        removeCorProExport = "Remover Cor Pro e exportar",
        removeCorProBody = "A Cor Pro ativa é benefício Pro. Você pode " +
            "desbloquear o Pro ou remover os ajustes da Cor Pro e " +
            "exportar agora, sem eles.",
        connectingPlay = "Conectando à Google Play…",
        addFavoriteDesc = { "Adicionar $it aos favoritos" },
        removeFavoriteDesc = { "Remover $it dos favoritos" },
        profilePhotoFailed = "Não consegui abrir essa foto de perfil. " +
            "Escolha outra imagem.",
        watermarkSummary = "marca d'água",
        back = "Voltar",
    )
    AppLanguage.EN -> AuditStrings(
        fixedPriority = "Prioritize fixed EXIF",
        fixedPriorityNote = "Overrides the EXIF read from the photo. " +
            "Without it, fixed values only fill empty fields.",
        removeCorProExport = "Remove Color Pro and export",
        removeCorProBody = "Active Color Pro adjustments are a Pro " +
            "benefit. Unlock Pro, or remove the Color Pro adjustments " +
            "and export now without them.",
        connectingPlay = "Connecting to Google Play…",
        addFavoriteDesc = { "Add $it to favorites" },
        removeFavoriteDesc = { "Remove $it from favorites" },
        profilePhotoFailed = "Couldn't open that profile photo. " +
            "Choose another image.",
        watermarkSummary = "watermark",
        back = "Back",
    )
    AppLanguage.ES -> AuditStrings(
        fixedPriority = "Priorizar EXIF fijo",
        fixedPriorityNote = "Reemplaza el EXIF leído de la foto. Sin " +
            "priorizar, lo fijo solo completa los campos vacíos.",
        removeCorProExport = "Quitar Color Pro y exportar",
        removeCorProBody = "Los ajustes activos de Color Pro son un " +
            "beneficio Pro. Desbloquea Pro o quita los ajustes de " +
            "Color Pro y exporta ahora sin ellos.",
        connectingPlay = "Conectando con Google Play…",
        addFavoriteDesc = { "Añadir $it a favoritos" },
        removeFavoriteDesc = { "Quitar $it de favoritos" },
        profilePhotoFailed = "No pude abrir esa foto de perfil. " +
            "Elige otra imagen.",
        watermarkSummary = "marca de agua",
        back = "Volver",
    )
    AppLanguage.FR -> AuditStrings(
        fixedPriority = "Prioriser l'EXIF fixe",
        fixedPriorityNote = "Remplace l'EXIF lu de la photo. Sans " +
            "prioriser, les valeurs fixes ne complètent que les " +
            "champs vides.",
        removeCorProExport = "Retirer Couleur Pro et exporter",
        removeCorProBody = "Les réglages Couleur Pro actifs sont un " +
            "avantage Pro. Débloquez Pro, ou retirez les réglages " +
            "Couleur Pro et exportez maintenant sans eux.",
        connectingPlay = "Connexion à Google Play…",
        addFavoriteDesc = { "Ajouter $it aux favoris" },
        removeFavoriteDesc = { "Retirer $it des favoris" },
        profilePhotoFailed = "Impossible d'ouvrir cette photo de " +
            "profil. Choisissez une autre image.",
        watermarkSummary = "filigrane",
        back = "Retour",
    )
}

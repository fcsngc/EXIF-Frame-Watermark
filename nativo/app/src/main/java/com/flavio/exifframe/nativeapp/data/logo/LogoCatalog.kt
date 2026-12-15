package com.flavio.exifframe.nativeapp.data.logo

/**
 * Logo de marca da biblioteca (aba Logo). O desenho em si é o SVG fiel
 * extraído da biblioteca do app atual (assets/logos/<id>.svg — logotipos
 * reais, cores originais, nada redesenhado); aqui ficam só os metadados.
 * [aspect] é largura/altura do viewBox, pra dimensionar sem distorcer.
 */
data class BrandLogo(
    val id: String,
    val name: String,
    val category: String,
    val viewBoxWidth: Float,
    val viewBoxHeight: Float,
) {
    val aspect: Float get() = viewBoxWidth / viewBoxHeight
    val isLenzFrame: Boolean get() = id == "lenzframe"
}

/**
 * Biblioteca de logos: LenzFrame em primeiro, depois smartphones e
 * câmeras — mesma ordem e mesmos ids estáveis do app atual, pra seleção
 * salva nunca deslocar.
 */
object LogoCatalog {
    val logos: List<BrandLogo> = listOf(
        BrandLogo("lenzframe", "LenzFrame", "App", 180.0f, 359.0f),
        BrandLogo("vivo", "Vivo", "Smartphones", 3912.0f, 1024.0f),
        BrandLogo("xiaomi", "Xiaomi", "Smartphones", 52.9f, 52.9f),
        BrandLogo("redmi", "Redmi", "Smartphones", 1000.0f, 232.0f),
        BrandLogo("poco", "POCO", "Smartphones", 106.0f, 60.0f),
        BrandLogo("huawei", "Huawei", "Smartphones", 2000.0f, 324.0f),
        BrandLogo("honor", "Honor", "Smartphones", 109.2f, 21.0f),
        BrandLogo("oppo", "OPPO", "Smartphones", 161.8f, 25.2f),
        BrandLogo("oneplus", "OnePlus", "Smartphones", 24.0f, 24.0f),
        BrandLogo("samsung", "Samsung", "Smartphones", 7051.4f, 1080.0f),
        BrandLogo("apple", "Apple", "Smartphones", 814.0f, 1000.0f),
        BrandLogo("pixel", "Google Pixel", "Smartphones", 47.1f, 18.8f),
        BrandLogo("realme", "Realme", "Smartphones", 81.4f, 25.4f),
        BrandLogo("motorola", "Motorola", "Smartphones", 24.0f, 24.0f),
        BrandLogo("meizu", "Meizu", "Smartphones", 24.0f, 24.0f),
        BrandLogo("nubia", "nubia", "Smartphones", 55.0f, 14.47f),
        BrandLogo("iqoo", "iQOO", "Smartphones", 268.5f, 63.5f),
        BrandLogo("infinix", "Infinix", "Smartphones", 664.7f, 144.6f),
        BrandLogo("itel", "itel", "Smartphones", 60.0f, 30.0f),
        BrandLogo("tecno", "TECNO", "Smartphones", 149.0f, 30.0f),
        BrandLogo("sony", "Sony", "Câmeras", 1280.0f, 225.3f),
        BrandLogo("canon", "Canon", "Câmeras", 118.0f, 25.0f),
        BrandLogo("nikon", "Nikon", "Câmeras", 400.0f, 400.0f),
        BrandLogo("fujifilm", "Fujifilm", "Câmeras", 1028.9f, 171.2f),
        BrandLogo("leica", "Leica", "Câmeras", 28.3f, 28.3f),
        BrandLogo("zeiss", "Zeiss", "Câmeras", 566.929f, 566.929f),
        BrandLogo("hasselblad", "Hasselblad", "Câmeras", 201.0f, 19.0f),
        BrandLogo("lumix", "Panasonic Lumix", "Câmeras", 500.0f, 114.0f),
        BrandLogo("omsystem", "OM System", "Câmeras", 850.0f, 850.0f),
        BrandLogo("ricoh", "Ricoh", "Câmeras", 200.0f, 36.0933f),
        BrandLogo("pentax", "Pentax", "Câmeras", 800.0f, 152.2f),
        BrandLogo("polaroid", "Polaroid", "Câmeras", 224.825f, 59.227276f),
        BrandLogo("kodak", "Kodak", "Câmeras", 24.0f, 24.0f),
        BrandLogo("sigma", "Sigma", "Câmeras", 240.0f, 53.0653f),
        BrandLogo("tamron", "Tamron", "Câmeras", 1078.2f, 242.7f),
        BrandLogo("mamiya", "Mamiya", "Câmeras", 563.0f, 171.0f),
        BrandLogo("agfa", "Agfa", "Câmeras", 185.0f, 46.25f),
        BrandLogo("rollei", "Rollei", "Câmeras", 677.56f, 186.722f),
        BrandLogo("yashica", "Yashica", "Câmeras", 728.722f, 132.226f),
        BrandLogo("contax", "Contax", "Câmeras", 500.0f, 61.0f),
        BrandLogo("linhof", "Linhof", "Câmeras", 954.921f, 434.055f),
        BrandLogo("sinar", "Sinar", "Câmeras", 283.465f, 99.213f),
        BrandLogo("alpa", "ALPA", "Câmeras", 576.8671094f, 171.6728194f),
        BrandLogo("casio", "Casio", "Câmeras", 298.0f, 56.4f),
        BrandLogo("epson", "Epson", "Câmeras", 24.0f, 24.0f),
        BrandLogo("dji", "DJI", "Câmeras", 24.0f, 24.0f),
    )

    val default: BrandLogo = logos.first()

    fun byId(id: String?): BrandLogo = logos.firstOrNull { it.id == id } ?: default
}

package com.flavio.exifframe.nativeapp.data.colorpro

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.flavio.exifframe.nativeapp.data.photo.PixelBufferPool

/**
 * Looks de filme HaldCLUT nível 8: cubo 64×64×64 (262.144 entradas,
 * 64 níveis/canal) guardado num PNG 512×512 em `assets/haldclut/`,
 * extraído fielmente do app atual (CC BY-SA 4.0, NatronGitHub/clut —
 * créditos em [CorProCatalog.looks]).
 *
 * Mapeamento do PNG (o mesmo do app atual): o pixel (x, y) é a entrada
 * r = x % 64, g = 8 * (y % 8) + x / 64, b = y / 8. O cubo decodificado
 * é um ByteArray de 64³×3 (786 KB), cacheado por look — decodifica uma
 * vez, na primeira vez que o look é usado.
 */
object HaldClut {

    // LRU de no máximo 3 cubos (~2,4 MB) em vez dos 6 looks
    // (~4,7 MB) segurados pra sempre; evictar só solta a referência
    // (quem está usando o cubo segura a dele).
    private val cache = LinkedHashMap<String, ByteArray>(8, 0.75f, true)

    /** Cubo do look (decodifica e cacheia), ou null se o asset falhar. */
    @Synchronized
    fun cube(context: Context, look: FilmLook): ByteArray? {
        cache[look.id]?.let { return it }
        val bitmap = runCatching {
            context.assets.open("haldclut/${look.assetFile}").use {
                BitmapFactory.decodeStream(it)
            }
        }.getOrNull() ?: return null
        if (bitmap.width != 512 || bitmap.height != 512) {
            bitmap.recycle()
            return null
        }
        // Rascunho do pool (262 mil px): getPixels preenche tudo.
        val pixels = PixelBufferPool.acquireInts(512 * 512)
        bitmap.getPixels(pixels, 0, 512, 0, 0, 512, 512)
        bitmap.recycle()
        val cube = ByteArray(64 * 64 * 64 * 3)
        for (y in 0 until 512) {
            for (x in 0 until 512) {
                val r = x % 64
                val g = 8 * (y % 8) + x / 64
                val b = y / 8
                val ci = ((b * 64 + g) * 64 + r) * 3
                val px = pixels[y * 512 + x]
                cube[ci] = (px shr 16).toByte()
                cube[ci + 1] = (px shr 8).toByte()
                cube[ci + 2] = px.toByte()
            }
        }
        PixelBufferPool.releaseInts(pixels)
        cache[look.id] = cube
        while (cache.size > 3) {
            val eldest = cache.keys.firstOrNull { it != look.id } ?: break
            cache.remove(eldest)
        }
        return cube
    }

    // PNGs 512×512 decodificados pro caminho GPU (AGSL, API 33+)
    // das miniaturas dos looks. Cache dos 6 (~1 MB cada em ARGB);
    // quem usa não recicla — o cache é dono.
    private val bitmapCache = HashMap<String, Bitmap>()

    /** Bitmap do HaldCLUT (512×512) pro shader, ou null se falhar. */
    @Synchronized
    fun lutBitmap(context: Context, look: FilmLook): Bitmap? {
        bitmapCache[look.id]?.let { if (!it.isRecycled) return it }
        val bitmap = runCatching {
            context.assets.open("haldclut/${look.assetFile}").use {
                BitmapFactory.decodeStream(it)
            }
        }.getOrNull() ?: return null
        if (bitmap.width != 512 || bitmap.height != 512) {
            bitmap.recycle()
            return null
        }
        bitmapCache[look.id] = bitmap
        return bitmap
    }
}

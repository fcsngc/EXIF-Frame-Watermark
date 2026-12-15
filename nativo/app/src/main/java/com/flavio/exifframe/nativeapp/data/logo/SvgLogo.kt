package com.flavio.exifframe.nativeapp.data.logo

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.util.Xml
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan
import org.xmlpull.v1.XmlPullParser

/**
 * Renderizador SVG mínimo e fiel para a biblioteca de logos
 * (assets/logos/<id>.svg, extraídos da biblioteca do app atual).
 *
 * Suporta o que os 46 arquivos realmente usam: path (gramática completa,
 * incluindo arcos), rect/circle/ellipse/line/polyline/polygon, grupos com
 * transform (matrix/translate/scale/rotate/skew), fill/stroke com herança,
 * style inline, opacity/fill-opacity/stroke-opacity, fill-rule evenodd,
 * clipPath e linearGradient (objectBoundingBox e userSpaceOnUse, com
 * gradientTransform). Sem dependência nova: desenha direto no Canvas do
 * Android — o mesmo código serve pra prévia Compose (via drawIntoCanvas)
 * e pra exportação em resolução original, então prévia = exportação.
 *
 * As cores são sempre as originais do arquivo: nada de tingir a logo
 * (era o bug do app atual, logo sem cor dentro do círculo do selo).
 */
object SvgLogoRenderer {

    // LRU limitado (ordem de acesso) e thread-safe: a prévia desenha
    // na main thread e a exportação em thread de fundo, ao mesmo
    // tempo — o HashMap de antes não era seguro pra isso. Os Path
    // interpretados vivem dentro dos nós do documento (cache por nó,
    // ver SvgNode.path), então evictar o documento libera os paths.
    // 64 > 46 logos da biblioteca: na prática nada é evictado, mas o
    // teto existe se a biblioteca crescer. Path em coordenadas do
    // viewBox não depende do tamanho de destino (o Canvas escala),
    // então não há bucket por tamanho: um path por forma serve pra
    // prévia e pra exportação em qualquer resolução.
    private const val MAX_CACHED_DOCUMENTS = 64
    private val cache = LinkedHashMap<String, SvgDocument>(16, 0.75f, true)

    /** Desenha a logo [logo] cabendo em [dest] (sem distorcer), com [alpha] 0–255. */
    fun draw(context: Context, canvas: Canvas, logo: BrandLogo, dest: RectF, alpha: Int = 255) {
        val doc = document(context, logo) ?: return
        doc.draw(canvas, dest, alpha)
    }

    private fun document(context: Context, logo: BrandLogo): SvgDocument? {
        synchronized(cache) { cache[logo.id]?.let { return it } }
        // Parse fora da trava (leitura de asset não bloqueia quem
        // está desenhando outra logo); corrida de parse duplo é
        // inofensiva — o primeiro a entrar no cache vence e todos
        // passam a usar a mesma instância (e os mesmos paths).
        val parsed = try {
            context.assets.open("logos/${logo.id}.svg").use { input ->
                SvgParser.parse(input.readBytes().decodeToString())
            }
        } catch (e: Exception) {
            null
        } ?: return null
        synchronized(cache) {
            cache[logo.id]?.let { return it }
            cache[logo.id] = parsed
            while (cache.size > MAX_CACHED_DOCUMENTS) {
                cache.remove(cache.keys.first())
            }
        }
        return parsed
    }
}

/** Documento SVG já interpretado: árvore de nós + gradientes/clips por id. */
internal class SvgDocument(
    private val viewBox: RectF,
    private val root: SvgNode,
    private val gradients: Map<String, SvgGradient>,
    private val clips: Map<String, List<SvgNode>>,
) {
    fun draw(canvas: Canvas, dest: RectF, alpha: Int) {
        if (viewBox.width() <= 0f || viewBox.height() <= 0f) return
        val scale = minOf(dest.width() / viewBox.width(), dest.height() / viewBox.height())
        val drawnW = viewBox.width() * scale
        val drawnH = viewBox.height() * scale
        canvas.save()
        canvas.translate(
            dest.left + (dest.width() - drawnW) / 2f,
            dest.top + (dest.height() - drawnH) / 2f,
        )
        canvas.scale(scale, scale)
        canvas.translate(-viewBox.left, -viewBox.top)
        root.draw(canvas, SvgStyle(), alpha / 255f, gradients, clips)
        canvas.restore()
    }
}

/** Estilo herdável de um nó SVG (fill/stroke/opacidade). */
internal data class SvgStyle(
    val fill: SvgPaint = SvgPaint.Color(0xFF000000.toInt()),
    val fillOpacity: Float = 1f,
    val fillRuleEvenOdd: Boolean = false,
    val stroke: SvgPaint = SvgPaint.None,
    val strokeOpacity: Float = 1f,
    val strokeWidth: Float = 1f,
    val opacity: Float = 1f,
)

internal sealed interface SvgPaint {
    data object None : SvgPaint
    data class Color(val argb: Int) : SvgPaint
    data class GradientRef(val id: String) : SvgPaint
}

internal class SvgGradient(
    val x1: Float, val y1: Float, val x2: Float, val y2: Float,
    val userSpace: Boolean,
    val transform: Matrix?,
    val stops: List<Pair<Float, Int>>,
) {
    // Arrays de stops uma vez (antes: map+toArray a cada desenho).
    private val positions = stops.map { it.first }.toFloatArray()
    private val colors = stops.map { it.second }.toIntArray()

    // Último shader criado + bounds dele: os bounds de uma forma são
    // fixos (path em coordenadas do viewBox), então o mesmo shader
    // serve todo desenho; bounds diferentes recriam (correto, só sem
    // reuso). Shader é imutável depois de criado (matriz local
    // aplicada uma vez) — compartilhar entre Paints/threads é seguro.
    @Volatile private var cachedShader: Shader? = null
    @Volatile private var cachedBounds: RectF? = null

    // synchronized: leitura bounds+shader precisa ser atômica (sem
    // isso, uma thread podia ver bounds novos com o shader velho).
    // Trava sem contenção na prática (1 forma por gradiente/desenho).
    @Synchronized
    fun shader(bounds: RectF): Shader {
        cachedShader?.let { shader ->
            if (cachedBounds == bounds) return shader
        }
        val ax: Float; val ay: Float; val bx: Float; val by: Float
        if (userSpace) {
            ax = x1; ay = y1; bx = x2; by = y2
        } else {
            ax = bounds.left + x1 * bounds.width()
            ay = bounds.top + y1 * bounds.height()
            bx = bounds.left + x2 * bounds.width()
            by = bounds.top + y2 * bounds.height()
        }
        val gradient = LinearGradient(ax, ay, bx, by, colors, positions, Shader.TileMode.CLAMP)
        if (transform != null) gradient.setLocalMatrix(transform)
        cachedBounds = RectF(bounds)
        cachedShader = gradient
        return gradient
    }
}

internal class SvgNode(
    val tag: String,
    val attrs: Map<String, String>,
    val children: List<SvgNode>,
) {
    // Caches por nó (o documento é cacheado por logo, então isto é
    // "uma vez por logo"): antes, TODO desenho re-interpretava o
    // atributo d (tokenize+parse), reconstruía as formas, re-lia o
    // style (split+parse de cor) e a transform (regex) — na prévia
    // isso rodava a cada recomposição/quadro com logo visível.
    // @Volatile + double-checked locking: prévia (main) e exportação
    // (fundo) podem desenhar a mesma logo ao mesmo tempo.
    @Volatile private var pathComputed = false
    @Volatile private var cachedPath: Path? = null
    @Volatile private var cachedBounds: RectF? = null
    @Volatile private var cachedTransform: Matrix? = null
    @Volatile private var transformComputed = false
    // Estilo resolvido pro último pai visto (o pai de um nó na árvore
    // é sempre o mesmo, então acerta sempre depois da 1ª vez).
    @Volatile private var cachedStyleParent: SvgStyle? = null
    @Volatile private var cachedStyle: SvgStyle? = null
    @Volatile private var cachedCap: Paint.Cap? = null
    @Volatile private var cachedJoin: Paint.Join? = null

    fun draw(
        canvas: Canvas,
        parentStyle: SvgStyle,
        parentAlpha: Float,
        gradients: Map<String, SvgGradient>,
        clips: Map<String, List<SvgNode>>,
    ) {
        if (tag == "defs" || tag == "title" || tag == "desc" || tag == "text" || tag == "tspan") return
        val style = cachedStyle?.takeIf { cachedStyleParent == parentStyle }
            ?: styleFrom(attrs, parentStyle).also {
                cachedStyleParent = parentStyle
                cachedStyle = it
            }
        val alpha = parentAlpha * style.opacity
        if (alpha <= 0f) return

        canvas.save()
        transform()?.let { canvas.concat(it) }
        attrs["clip-path"]?.let { clipRef ->
            val id = clipRef.substringAfter("url(#").substringBefore(")")
            clips[id]?.forEach { clipNode ->
                clipNode.path()?.let { canvas.clipPath(it) }
            }
        }

        when (tag) {
            "svg", "g", "a" -> children.forEach { it.draw(canvas, style, alpha, gradients, clips) }
            else -> path()?.let { drawShape(canvas, it, style, alpha, gradients) }
        }
        canvas.restore()
    }

    private fun transform(): Matrix? {
        if (!transformComputed) {
            synchronized(this) {
                if (!transformComputed) {
                    cachedTransform = attrs["transform"]?.let { parseTransform(it) }
                    transformComputed = true
                }
            }
        }
        return cachedTransform
    }

    /**
     * Path da forma, interpretado uma vez e reutilizado em todo
     * desenho (Canvas.drawPath/clipPath não alteram o Path; o único
     * campo mutado é fillType em drawShape, sempre com o mesmo valor
     * pra este nó — o estilo herdado dele não muda).
     */
    fun path(): Path? {
        if (!pathComputed) {
            synchronized(this) {
                if (!pathComputed) {
                    cachedPath = buildPath()
                    pathComputed = true
                }
            }
        }
        return cachedPath
    }

    /** Bounds do path cacheado (fixos: coordenadas do viewBox). */
    private fun bounds(path: Path): RectF {
        cachedBounds?.let { return it }
        val computed = RectF().also { path.computeBounds(it, true) }
        cachedBounds = computed
        return computed
    }

    private fun buildPath(): Path? = when (tag) {
        "path" -> attrs["d"]?.let { SvgPathParser.parse(it) }
        "rect" -> {
            val x = attrs.float("x"); val y = attrs.float("y")
            val w = attrs.float("width"); val h = attrs.float("height")
            val rx = attrs["rx"]?.toFloatOrNull() ?: attrs["ry"]?.toFloatOrNull() ?: 0f
            val ry = attrs["ry"]?.toFloatOrNull() ?: rx
            if (w <= 0f || h <= 0f) null else Path().apply {
                if (rx > 0f || ry > 0f) {
                    addRoundRect(RectF(x, y, x + w, y + h), rx, ry, Path.Direction.CW)
                } else {
                    addRect(x, y, x + w, y + h, Path.Direction.CW)
                }
            }
        }
        "circle" -> Path().apply {
            addCircle(attrs.float("cx"), attrs.float("cy"), attrs.float("r"), Path.Direction.CW)
        }
        "ellipse" -> {
            val cx = attrs.float("cx"); val cy = attrs.float("cy")
            val rx = attrs.float("rx"); val ry = attrs.float("ry")
            Path().apply { addOval(RectF(cx - rx, cy - ry, cx + rx, cy + ry), Path.Direction.CW) }
        }
        "line" -> Path().apply {
            moveTo(attrs.float("x1"), attrs.float("y1"))
            lineTo(attrs.float("x2"), attrs.float("y2"))
        }
        "polyline", "polygon" -> {
            val pts = parseNumbers(attrs["points"] ?: "")
            if (pts.size < 4) null else Path().apply {
                moveTo(pts[0], pts[1])
                var i = 2
                while (i + 1 < pts.size) { lineTo(pts[i], pts[i + 1]); i += 2 }
                if (tag == "polygon") close()
            }
        }
        else -> null
    }

    private fun drawShape(
        canvas: Canvas,
        path: Path,
        style: SvgStyle,
        alpha: Float,
        gradients: Map<String, SvgGradient>,
    ) {
        path.fillType = if (style.fillRuleEvenOdd) Path.FillType.EVEN_ODD else Path.FillType.WINDING
        val bounds = bounds(path)

        paintFor(style.fill, style.fillOpacity * alpha, gradients, bounds)?.let { paint ->
            paint.style = Paint.Style.FILL
            canvas.drawPath(path, paint)
        }
        paintFor(style.stroke, style.strokeOpacity * alpha, gradients, bounds)?.let { paint ->
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = style.strokeWidth
            paint.strokeCap = cachedCap ?: when (
                attrs["stroke-linecap"] ?: styleAttr("stroke-linecap")
            ) {
                "round" -> Paint.Cap.ROUND
                "square" -> Paint.Cap.SQUARE
                else -> Paint.Cap.BUTT
            }.also { cachedCap = it }
            paint.strokeJoin = cachedJoin ?: when (
                attrs["stroke-linejoin"] ?: styleAttr("stroke-linejoin")
            ) {
                "round" -> Paint.Join.ROUND
                "bevel" -> Paint.Join.BEVEL
                else -> Paint.Join.MITER
            }.also { cachedJoin = it }
            canvas.drawPath(path, paint)
        }
    }

    private fun paintFor(
        paint: SvgPaint,
        alpha: Float,
        gradients: Map<String, SvgGradient>,
        bounds: RectF,
    ): Paint? {
        if (paint is SvgPaint.None || alpha <= 0f) return null
        // Paint reutilizado por thread (antes: um Paint novo por
        // forma por desenho). drawShape usa e descarta antes de
        // qualquer recursão, então reusar é seguro; reset() + todos
        // os campos redefinidos aqui e em drawShape (style, largura,
        // cap, join) = mesmo estado do Paint recém-criado de antes.
        return threadPaint.get()!!.apply {
            reset()
            flags = Paint.ANTI_ALIAS_FLAG
            when (paint) {
                is SvgPaint.Color -> color = paint.argb
                is SvgPaint.GradientRef -> {
                    val gradient = gradients[paint.id]
                    if (gradient != null) shader = gradient.shader(bounds)
                    else color = 0xFF000000.toInt()
                }
                SvgPaint.None -> Unit
            }
            this.alpha = (alpha * 255f).toInt().coerceIn(0, 255)
        }
    }

    private companion object {
        val threadPaint: ThreadLocal<Paint> =
            ThreadLocal.withInitial { Paint(Paint.ANTI_ALIAS_FLAG) }
    }

    private fun styleAttr(name: String): String? =
        attrs["style"]?.split(';')?.firstNotNullOfOrNull { decl ->
            val parts = decl.split(':', limit = 2)
            if (parts.size == 2 && parts[0].trim() == name) parts[1].trim() else null
        }

    private fun styleFrom(attrs: Map<String, String>, parent: SvgStyle): SvgStyle {
        val inline = HashMap<String, String>()
        attrs["style"]?.split(';')?.forEach { decl ->
            val parts = decl.split(':', limit = 2)
            if (parts.size == 2) inline[parts[0].trim()] = parts[1].trim()
        }
        fun prop(name: String): String? = inline[name] ?: attrs[name]
        return SvgStyle(
            fill = prop("fill")?.let { parsePaint(it) } ?: parent.fill,
            fillOpacity = prop("fill-opacity")?.toFloatOrNull() ?: parent.fillOpacity,
            fillRuleEvenOdd = prop("fill-rule")?.let { it == "evenodd" } ?: parent.fillRuleEvenOdd,
            stroke = prop("stroke")?.let { parsePaint(it) } ?: parent.stroke,
            strokeOpacity = prop("stroke-opacity")?.toFloatOrNull() ?: parent.strokeOpacity,
            strokeWidth = prop("stroke-width")?.let {
                it.removeSuffix("px").toFloatOrNull()
            } ?: parent.strokeWidth,
            opacity = prop("opacity")?.toFloatOrNull() ?: 1f,
        )
    }
}

private fun Map<String, String>.float(name: String): Float =
    this[name]?.removeSuffix("px")?.toFloatOrNull() ?: 0f

private fun parsePaint(value: String): SvgPaint {
    val v = value.trim()
    return when {
        v == "none" || v == "transparent" -> SvgPaint.None
        v.startsWith("url(#") -> SvgPaint.GradientRef(v.substringAfter("url(#").substringBefore(")"))
        else -> parseColor(v)?.let { SvgPaint.Color(it) } ?: SvgPaint.None
    }
}

// Antes: mapa + regex recriados a cada chamada (parse de cor roda
// no style de cada nó; com o cache de estilo é raro, mas de graça).
private val NamedColors = mapOf(
    "black" to 0xFF000000.toInt(), "white" to 0xFFFFFFFF.toInt(),
    "red" to 0xFFFF0000.toInt(), "green" to 0xFF008000.toInt(),
    "blue" to 0xFF0000FF.toInt(), "yellow" to 0xFFFFFF00.toInt(),
    "orange" to 0xFFFFA500.toInt(), "gray" to 0xFF808080.toInt(),
    "grey" to 0xFF808080.toInt(),
)

private fun parseColor(value: String): Int? {
    val v = value.trim().lowercase()
    NamedColors[v]?.let { return it }
    if (v.startsWith("#")) {
        val hex = v.drop(1)
        return try {
            when (hex.length) {
                3 -> {
                    val r = hex[0].digitToInt(16) * 17
                    val g = hex[1].digitToInt(16) * 17
                    val b = hex[2].digitToInt(16) * 17
                    (0xFF shl 24) or (r shl 16) or (g shl 8) or b
                }
                6 -> (0xFF shl 24) or hex.toInt(16)
                8 -> hex.toLong(16).toInt()
                else -> null
            }
        } catch (e: NumberFormatException) {
            null
        }
    }
    if (v.startsWith("rgb")) {
        val nums = parseNumbers(v)
        if (nums.size >= 3) {
            val a = if (nums.size >= 4) (nums[3] * 255).toInt() else 255
            return (a shl 24) or (nums[0].toInt() shl 16) or (nums[1].toInt() shl 8) or nums[2].toInt()
        }
    }
    return null
}

/** Números de um atributo SVG (separados por espaço, vírgula ou sinal). */
private val NumberRegex =
    Regex("""[-+]?(?:\d+\.?\d*|\.\d+)(?:[eE][-+]?\d+)?""")

internal fun parseNumbers(text: String): List<Float> =
    NumberRegex.findAll(text).map { it.value.toFloat() }.toList()

/** transform="matrix(...) translate(...) scale(...) rotate(...) skewX/Y(...)". */
private val TransformRegex =
    Regex("""(matrix|translate|scale|rotate|skewX|skewY)\s*\(([^)]*)\)""")

internal fun parseTransform(text: String): Matrix {
    val result = Matrix()
    for (match in TransformRegex.findAll(text)) {
        val args = parseNumbers(match.groupValues[2])
        val m = Matrix()
        when (match.groupValues[1]) {
            "matrix" -> if (args.size >= 6) {
                m.setValues(
                    floatArrayOf(
                        args[0], args[2], args[4],
                        args[1], args[3], args[5],
                        0f, 0f, 1f,
                    ),
                )
            }
            "translate" -> m.setTranslate(args.getOrElse(0) { 0f }, args.getOrElse(1) { 0f })
            "scale" -> m.setScale(args.getOrElse(0) { 1f }, args.getOrElse(1) { args.getOrElse(0) { 1f } })
            "rotate" -> if (args.size >= 3) {
                m.setRotate(args[0], args[1], args[2])
            } else {
                m.setRotate(args.getOrElse(0) { 0f })
            }
            "skewX" -> m.setSkew(tan(args.getOrElse(0) { 0f } * PI.toFloat() / 180f), 0f)
            "skewY" -> m.setSkew(0f, tan(args.getOrElse(0) { 0f } * PI.toFloat() / 180f))
        }
        result.preConcat(m)
    }
    return result
}

/** Parser XML do SVG (XmlPullParser do Android, sem dependência nova). */
internal object SvgParser {

    fun parse(xml: String): SvgDocument? {
        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        parser.setInput(xml.reader())
        val gradients = HashMap<String, SvgGradient>()
        val clips = HashMap<String, List<SvgNode>>()
        var viewBox: RectF? = null
        var root: SvgNode? = null

        // Pilha de nós abertos; cada entrada acumula os filhos.
        val stack = ArrayDeque<Pair<SvgNode, MutableList<SvgNode>>>()
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    val tag = parser.name.substringAfter(':')
                    val attrs = HashMap<String, String>()
                    for (i in 0 until parser.attributeCount) {
                        attrs[parser.getAttributeName(i).substringAfter(':')] =
                            parser.getAttributeValue(i)
                    }
                    if (tag == "svg" && viewBox == null) {
                        val vb = parseNumbers(attrs["viewBox"] ?: "")
                        viewBox = if (vb.size >= 4) {
                            RectF(vb[0], vb[1], vb[0] + vb[2], vb[1] + vb[3])
                        } else {
                            RectF(
                                0f, 0f,
                                attrs["width"]?.removeSuffix("px")?.toFloatOrNull() ?: 0f,
                                attrs["height"]?.removeSuffix("px")?.toFloatOrNull() ?: 0f,
                            )
                        }
                    }
                    stack.addLast(SvgNode(tag, attrs, emptyList()) to mutableListOf())
                }
                XmlPullParser.END_TAG -> {
                    val (node, children) = stack.removeLast()
                    val finished = SvgNode(node.tag, node.attrs, children)
                    when (finished.tag) {
                        "linearGradient" -> finished.attrs["id"]?.let { id ->
                            gradients[id] = gradientFrom(finished)
                        }
                        "clipPath" -> finished.attrs["id"]?.let { id ->
                            clips[id] = finished.children
                        }
                    }
                    if (stack.isEmpty()) root = finished
                    else stack.last().second.add(finished)
                }
            }
            event = parser.next()
        }
        val vb = viewBox ?: return null
        val r = root ?: return null
        return SvgDocument(vb, r, gradients, clips)
    }

    private fun gradientFrom(node: SvgNode): SvgGradient {
        val a = node.attrs
        fun num(name: String, fallback: Float): Float {
            val raw = a[name] ?: return fallback
            return if (raw.endsWith("%")) {
                raw.dropLast(1).toFloatOrNull()?.div(100f) ?: fallback
            } else {
                raw.toFloatOrNull() ?: fallback
            }
        }
        val stops = node.children.filter { it.tag == "stop" }.map { stop ->
            val offsetRaw = stop.attrs["offset"] ?: "0"
            val offset = if (offsetRaw.endsWith("%")) {
                offsetRaw.dropLast(1).toFloatOrNull()?.div(100f) ?: 0f
            } else {
                offsetRaw.toFloatOrNull() ?: 0f
            }
            val inline = HashMap<String, String>()
            stop.attrs["style"]?.split(';')?.forEach { decl ->
                val parts = decl.split(':', limit = 2)
                if (parts.size == 2) inline[parts[0].trim()] = parts[1].trim()
            }
            val colorValue = inline["stop-color"] ?: stop.attrs["stop-color"] ?: "#000000"
            val opacity = (inline["stop-opacity"] ?: stop.attrs["stop-opacity"])
                ?.toFloatOrNull() ?: 1f
            val base = parseColor(colorValue) ?: 0xFF000000.toInt()
            val argb = ((opacity * 255).toInt().coerceIn(0, 255) shl 24) or (base and 0x00FFFFFF)
            offset.coerceIn(0f, 1f) to argb
        }.ifEmpty { listOf(0f to 0xFF000000.toInt(), 1f to 0xFF000000.toInt()) }
        return SvgGradient(
            x1 = num("x1", 0f), y1 = num("y1", 0f),
            x2 = num("x2", 1f), y2 = num("y2", 0f),
            userSpace = a["gradientUnits"] == "userSpaceOnUse",
            transform = a["gradientTransform"]?.let { parseTransform(it) },
            stops = stops,
        )
    }
}

/**
 * Gramática completa do atributo d: M/L/H/V/C/S/Q/T/A/Z, maiúsculas e
 * minúsculas, repetições implícitas e números colados ("1.5.5", "10-20").
 * Arcos viram cúbicas (conversão padrão endpoint → centro).
 */
internal object SvgPathParser {

    fun parse(d: String): Path {
        val path = Path()
        val tokens = tokenize(d)
        var i = 0
        var cmd = ' '
        var cx = 0f; var cy = 0f          // ponto atual
        var sx = 0f; var sy = 0f          // início do subpath
        var pcx: Float? = null; var pcy: Float? = null  // controle anterior (C/S)
        var pqx: Float? = null; var pqy: Float? = null  // controle anterior (Q/T)

        fun num(): Float = (tokens.getOrNull(i++) as? Float) ?: 0f
        fun hasNum(): Boolean = tokens.getOrNull(i) is Float

        while (i < tokens.size) {
            val token = tokens[i]
            if (token is Char) {
                cmd = token
                i++
                if (cmd == 'Z' || cmd == 'z') {
                    path.close()
                    cx = sx; cy = sy
                    pcx = null; pqx = null
                    continue
                }
            } else if (cmd == ' ') {
                i++
                continue
            }
            val rel = cmd.isLowerCase()
            when (cmd.uppercaseChar()) {
                'M' -> {
                    var first = true
                    while (hasNum()) {
                        var x = num(); var y = num()
                        if (rel) { x += cx; y += cy }
                        if (first) {
                            path.moveTo(x, y); sx = x; sy = y; first = false
                        } else {
                            path.lineTo(x, y)
                        }
                        cx = x; cy = y
                    }
                    pcx = null; pqx = null
                }
                'L' -> while (hasNum()) {
                    var x = num(); var y = num()
                    if (rel) { x += cx; y += cy }
                    path.lineTo(x, y); cx = x; cy = y
                    pcx = null; pqx = null
                }
                'H' -> while (hasNum()) {
                    var x = num()
                    if (rel) x += cx
                    path.lineTo(x, cy); cx = x
                    pcx = null; pqx = null
                }
                'V' -> while (hasNum()) {
                    var y = num()
                    if (rel) y += cy
                    path.lineTo(cx, y); cy = y
                    pcx = null; pqx = null
                }
                'C' -> while (hasNum()) {
                    var x1 = num(); var y1 = num()
                    var x2 = num(); var y2 = num()
                    var x = num(); var y = num()
                    if (rel) { x1 += cx; y1 += cy; x2 += cx; y2 += cy; x += cx; y += cy }
                    path.cubicTo(x1, y1, x2, y2, x, y)
                    pcx = x2; pcy = y2; pqx = null
                    cx = x; cy = y
                }
                'S' -> while (hasNum()) {
                    val x1 = if (pcx != null) 2 * cx - pcx!! else cx
                    val y1 = if (pcy != null) 2 * cy - pcy!! else cy
                    var x2 = num(); var y2 = num()
                    var x = num(); var y = num()
                    if (rel) { x2 += cx; y2 += cy; x += cx; y += cy }
                    path.cubicTo(x1, y1, x2, y2, x, y)
                    pcx = x2; pcy = y2; pqx = null
                    cx = x; cy = y
                }
                'Q' -> while (hasNum()) {
                    var x1 = num(); var y1 = num()
                    var x = num(); var y = num()
                    if (rel) { x1 += cx; y1 += cy; x += cx; y += cy }
                    path.quadTo(x1, y1, x, y)
                    pqx = x1; pqy = y1; pcx = null
                    cx = x; cy = y
                }
                'T' -> while (hasNum()) {
                    val x1 = if (pqx != null) 2 * cx - pqx!! else cx
                    val y1 = if (pqy != null) 2 * cy - pqy!! else cy
                    var x = num(); var y = num()
                    if (rel) { x += cx; y += cy }
                    path.quadTo(x1, y1, x, y)
                    pqx = x1; pqy = y1; pcx = null
                    cx = x; cy = y
                }
                'A' -> while (hasNum()) {
                    val rx = abs(num()); val ry = abs(num())
                    val rotation = num()
                    val largeArc = num() != 0f
                    val sweep = num() != 0f
                    var x = num(); var y = num()
                    if (rel) { x += cx; y += cy }
                    arcTo(path, cx, cy, rx, ry, rotation, largeArc, sweep, x, y)
                    pcx = null; pqx = null
                    cx = x; cy = y
                }
                else -> i++
            }
        }
        return path
    }

    private fun tokenize(d: String): List<Any> {
        val tokens = mutableListOf<Any>()
        var i = 0
        while (i < d.length) {
            val c = d[i]
            when {
                c.isWhitespace() || c == ',' -> i++
                c.isLetter() -> { tokens.add(c); i++ }
                else -> {
                    var j = i
                    if (d[j] == '+' || d[j] == '-') j++
                    var seenDot = false
                    while (j < d.length && (d[j].isDigit() || (d[j] == '.' && !seenDot))) {
                        if (d[j] == '.') seenDot = true
                        j++
                    }
                    if (j < d.length && (d[j] == 'e' || d[j] == 'E')) {
                        var k = j + 1
                        if (k < d.length && (d[k] == '+' || d[k] == '-')) k++
                        if (k < d.length && d[k].isDigit()) {
                            while (k < d.length && d[k].isDigit()) k++
                            j = k
                        }
                    }
                    tokens.add(d.substring(i, j).toFloatOrNull() ?: 0f)
                    i = j
                }
            }
        }
        return tokens
    }

    /** Arco elíptico (endpoint → centro) aproximado por cúbicas de até 90°. */
    private fun arcTo(
        path: Path,
        x1: Float, y1: Float,
        rxIn: Float, ryIn: Float,
        rotationDeg: Float,
        largeArc: Boolean, sweep: Boolean,
        x2: Float, y2: Float,
    ) {
        if (rxIn == 0f || ryIn == 0f || (x1 == x2 && y1 == y2)) {
            path.lineTo(x2, y2)
            return
        }
        var rx = rxIn; var ry = ryIn
        val phi = rotationDeg * PI.toFloat() / 180f
        val cosPhi = cos(phi); val sinPhi = sin(phi)
        val dx = (x1 - x2) / 2f; val dy = (y1 - y2) / 2f
        val x1p = cosPhi * dx + sinPhi * dy
        val y1p = -sinPhi * dx + cosPhi * dy
        val lambda = (x1p * x1p) / (rx * rx) + (y1p * y1p) / (ry * ry)
        if (lambda > 1f) {
            val s = sqrt(lambda)
            rx *= s; ry *= s
        }
        val num = rx * rx * ry * ry - rx * rx * y1p * y1p - ry * ry * x1p * x1p
        val den = rx * rx * y1p * y1p + ry * ry * x1p * x1p
        var co = if (den == 0f) 0f else sqrt(max(0f, num / den))
        if (largeArc == sweep) co = -co
        val cxp = co * rx * y1p / ry
        val cyp = -co * ry * x1p / rx
        val centerX = cosPhi * cxp - sinPhi * cyp + (x1 + x2) / 2f
        val centerY = sinPhi * cxp + cosPhi * cyp + (y1 + y2) / 2f

        fun angle(ux: Float, uy: Float, vx: Float, vy: Float): Float {
            val dot = ux * vx + uy * vy
            val len = sqrt((ux * ux + uy * uy) * (vx * vx + vy * vy))
            var a = kotlin.math.acos((dot / len).coerceIn(-1f, 1f))
            if (ux * vy - uy * vx < 0f) a = -a
            return a
        }
        val startAngle = angle(1f, 0f, (x1p - cxp) / rx, (y1p - cyp) / ry)
        var delta = angle(
            (x1p - cxp) / rx, (y1p - cyp) / ry,
            (-x1p - cxp) / rx, (-y1p - cyp) / ry,
        )
        if (!sweep && delta > 0f) delta -= 2f * PI.toFloat()
        if (sweep && delta < 0f) delta += 2f * PI.toFloat()

        val segments = max(1, ceil(abs(delta) / (PI.toFloat() / 2f)).toInt())
        val step = delta / segments
        val k = 4f / 3f * tan(step / 4f)
        var theta = startAngle
        var px = x1; var py = y1
        repeat(segments) {
            val next = theta + step
            fun point(t: Float): Pair<Float, Float> {
                val ex = rx * cos(t); val ey = ry * sin(t)
                return (centerX + cosPhi * ex - sinPhi * ey) to
                    (centerY + sinPhi * ex + cosPhi * ey)
            }
            fun deriv(t: Float): Pair<Float, Float> {
                val ex = -rx * sin(t); val ey = ry * cos(t)
                return (cosPhi * ex - sinPhi * ey) to (sinPhi * ex + cosPhi * ey)
            }
            val (ex2, ey2) = point(next)
            val (d1x, d1y) = deriv(theta)
            val (d2x, d2y) = deriv(next)
            path.cubicTo(
                px + k * d1x, py + k * d1y,
                ex2 - k * d2x, ey2 - k * d2y,
                ex2, ey2,
            )
            px = ex2; py = ey2
            theta = next
        }
        // Garante o ponto final exato.
        path.lineTo(x2, y2)
    }
}

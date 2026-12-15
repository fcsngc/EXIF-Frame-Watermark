package com.flavio.exifframe.nativeapp.data.photo

/**
 * Pool de buffers de pixel reutilizáveis (IntArray/FloatArray) pros
 * motores por pixel (Cor Pro, Ajustes, Realçar).
 *
 * Por quê: cada passada da prévia (a cada tick de slider, com o
 * debounce de 40 ms do editor) alocava buffers novos de faixa/tile
 * — ex.: faixa de 262 mil px = 1 MB por thread, tile do Realçar de
 * até ~1,8 M px × 5 buffers — e o GC tinha que recolher tudo na
 * passada seguinte, além do custo de zerar cada array novo. Com o
 * pool, depois da primeira passada os buffers são reaproveitados e
 * a alocação por tick cai a ~zero nos caminhos quentes.
 *
 * Por que NÃO ThreadLocal: as faixas rodam em `Thread {}` novos a
 * cada passada (CorProEngine/AdjustFxEngine), então um buffer
 * ThreadLocal morreria com a thread e nunca seria reaproveitado no
 * tick seguinte. O pool é compartilhado e sincronizado; o lock só
 * cobre a busca/entrega do array (microssegundos), nunca o trabalho
 * por pixel.
 *
 * Contrato de uso (importante):
 * - [acquireInts]/[acquireFloats] devolvem array com tamanho
 *   **>=** o pedido (best-fit com teto de folga), com conteúdo
 *   **sujo** (não zerado). Quem chama usa só os primeiros
 *   `minSize` elementos, escreve antes de ler (ou zera a faixa que
 *   vai acumular) e nunca assume `array.size == minSize`.
 * - O array adquirido é de uso exclusivo de quem adquiriu até
 *   [releaseInts]/[releaseFloats]. Liberar duas vezes o mesmo
 *   array é proibido (ele poderia ser entregue a dois donos).
 * - Quem guarda referência além da passada (ex.: LUT devolvida pra
 *   UI) NÃO usa o pool — só buffers internos de passada.
 *
 * Tetos de retenção (não segurar buffer gigante de exportação):
 * - array com mais de [MAX_RETAIN_PER_ARRAY] elementos (8 MB) nunca
 *   é retido — tile de exportação do Realçar (3,2/4,8 MP) e faixa
 *   larga de foto gigante são alocados e descartados como antes;
 * - o total retido (ints + floats somados) não passa de
 *   [MAX_RETAINED_ELEMENTS] elementos (32 MB). Ao liberar um buffer
 *   que não cabe, o pool despeja buffers retidos **maiores** que o
 *   que está entrando (buffer de prévia, reutilizado a cada tick,
 *   desloca buffer grande de exportação; o contrário não acontece
 *   — se nada maior puder sair, o que entra é descartado).
 * - [clear] solta tudo que está ocioso (buffers em uso não são
 *   afetados): chamado ao carregar foto nova e antes da
 *   exportação em resolução original, pra devolver a memória nos
 *   picos de decodificação.
 */
object PixelBufferPool {

    /** Maior array retido: 2 M elementos = 8 MB por buffer. */
    private const val MAX_RETAIN_PER_ARRAY = 2_097_152

    /** Total retido (ints + floats): 8 M elementos = 32 MB. */
    private const val MAX_RETAINED_ELEMENTS = 8_388_608

    /** Teto de buffers retidos por tipo (busca best-fit continua curta). */
    private const val MAX_RETAINED_PER_TYPE = 32

    private val lock = Any()
    private val intBuffers = ArrayList<IntArray>()
    private val floatBuffers = ArrayList<FloatArray>()
    private var retainedElements = 0

    fun acquireInts(minSize: Int): IntArray {
        require(minSize >= 0) { "minSize negativo: $minSize" }
        synchronized(lock) {
            val index = bestFitIndex(intBuffers, minSize) { it.size }
            if (index >= 0) {
                val buffer = intBuffers.removeAt(index)
                retainedElements -= buffer.size
                return buffer
            }
        }
        return IntArray(minSize)
    }

    fun acquireFloats(minSize: Int): FloatArray {
        require(minSize >= 0) { "minSize negativo: $minSize" }
        synchronized(lock) {
            val index = bestFitIndex(floatBuffers, minSize) { it.size }
            if (index >= 0) {
                val buffer = floatBuffers.removeAt(index)
                retainedElements -= buffer.size
                return buffer
            }
        }
        return FloatArray(minSize)
    }

    fun releaseInts(buffer: IntArray?) {
        if (buffer == null) return
        synchronized(lock) {
            if (makeRoomLocked(buffer.size, isInt = true)) {
                intBuffers.add(buffer)
                retainedElements += buffer.size
            }
        }
    }

    fun releaseFloats(buffer: FloatArray?) {
        if (buffer == null) return
        synchronized(lock) {
            if (makeRoomLocked(buffer.size, isInt = false)) {
                floatBuffers.add(buffer)
                retainedElements += buffer.size
            }
        }
    }

    /** Solta todos os buffers ociosos (em uso não são tocados). */
    fun clear() {
        synchronized(lock) {
            intBuffers.clear()
            floatBuffers.clear()
            retainedElements = 0
        }
    }

    /**
     * Menor buffer retido que serve pro pedido, com folga máxima de
     * 2× (ou +4 mil elementos pros buffers pequenos de LUT): sem o
     * teto de folga, pedir uma LUT de 256 roubaria a faixa de
     * 262 mil px que a próxima passada precisa.
     */
    private fun <T> bestFitIndex(
        buffers: List<T>,
        minSize: Int,
        sizeOf: (T) -> Int,
    ): Int {
        val maxAcceptable = minSize + maxOf(minSize, 4096)
        var best = -1
        var bestSize = Int.MAX_VALUE
        for (i in buffers.indices) {
            val size = sizeOf(buffers[i])
            if (size in minSize..maxAcceptable && size < bestSize) {
                best = i
                bestSize = size
                if (size == minSize) break
            }
        }
        return best
    }

    /**
     * Cabe um buffer de [size] elementos? Despeja retidos maiores
     * que ele (do maior pro menor) até caber; se não der, devolve
     * false e quem chama descarta o buffer. Chamado com [lock].
     */
    private fun makeRoomLocked(size: Int, isInt: Boolean): Boolean {
        if (size == 0 || size > MAX_RETAIN_PER_ARRAY) return false
        while (retainedElements + size > MAX_RETAINED_ELEMENTS ||
            (if (isInt) intBuffers.size else floatBuffers.size) >=
            MAX_RETAINED_PER_TYPE
        ) {
            // Maior retido (qualquer tipo) estritamente maior que o
            // que entra: buffer de prévia desloca buffer grande de
            // exportação, nunca o contrário.
            var evictInts = -1
            var evictSize = size
            for (i in intBuffers.indices) {
                if (intBuffers[i].size > evictSize) {
                    evictSize = intBuffers[i].size
                    evictInts = i
                }
            }
            var evictFloats = -1
            for (i in floatBuffers.indices) {
                if (floatBuffers[i].size > evictSize) {
                    evictSize = floatBuffers[i].size
                    evictFloats = i
                    evictInts = -1
                }
            }
            when {
                evictInts >= 0 -> {
                    retainedElements -= intBuffers.removeAt(evictInts).size
                }
                evictFloats >= 0 -> {
                    retainedElements -= floatBuffers.removeAt(evictFloats).size
                }
                else -> return false
            }
        }
        return true
    }
}

/**
 * Executor compartilhado das faixas por pixel (Cor Pro/Ajustes).
 *
 * Antes cada passada criava até 16 objetos Thread (4 por lote) e
 * pagava spawn/join a cada tick de slider — milissegundos só de
 * overhead antes do primeiro pixel, somados ao debounce da prévia.
 * Agora 4 threads daemon vivem pelo processo e as faixas são
 * tarefas enfileiradas: no máximo [threads] buffers de faixa em
 * uso ao mesmo tempo (o teto de memória continua o mesmo) e
 * tarefa ainda na fila nem começa se [shouldAbort] disser que a
 * passada já ficou velha (latest-wins da prévia).
 */
object PixelWork {

    val threads: Int =
        minOf(4, maxOf(1, Runtime.getRuntime().availableProcessors()))

    private val executor by lazy {
        java.util.concurrent.Executors.newFixedThreadPool(threads) { runnable ->
            Thread(runnable, "lenz-pixel").apply { isDaemon = true }
        }
    }

    /**
     * Roda [block] para cada índice em 0 until [tasks], em
     * paralelo, e espera todos. Erro de qualquer tarefa é
     * relançado (desembrulhado) depois que as demais terminam.
     */
    fun runTasks(
        tasks: Int,
        shouldAbort: () -> Boolean = { false },
        block: (Int) -> Unit,
    ) {
        if (tasks <= 0) return
        if (tasks == 1 || threads == 1) {
            if (shouldAbort()) {
                throw kotlinx.coroutines.CancellationException("passada velha")
            }
            block(0)
            return
        }
        val futures = (0 until tasks).map { index ->
            executor.submit {
                if (shouldAbort()) {
                    throw kotlinx.coroutines.CancellationException("passada velha")
                }
                block(index)
            }
        }
        var failure: Throwable? = null
        for (future in futures) {
            try {
                future.get()
            } catch (e: java.util.concurrent.ExecutionException) {
                if (failure == null) failure = e.cause ?: e
            } catch (e: InterruptedException) {
                Thread.currentThread().interrupt()
                if (failure == null) failure = e
            }
        }
        failure?.let { throw it }
    }
}

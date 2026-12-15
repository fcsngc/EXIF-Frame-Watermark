package com.flavio.exifframe.nativeapp.ui.home

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.flavio.exifframe.nativeapp.data.colorpro.CorProPreferences
import com.flavio.exifframe.nativeapp.data.editor.EditStatePreferences
import com.flavio.exifframe.nativeapp.data.exif.ExifReader
import com.flavio.exifframe.nativeapp.data.export.Exporter
import com.flavio.exifframe.nativeapp.data.filter.FilterTone
import com.flavio.exifframe.nativeapp.data.filter.combinedColorMatrix
import com.flavio.exifframe.nativeapp.data.frame.FrameOptionsStore
import com.flavio.exifframe.nativeapp.data.logo.LogoPreferences
import com.flavio.exifframe.nativeapp.data.params.ParamsPreferences
import com.flavio.exifframe.nativeapp.data.settings.AppLanguage
import com.flavio.exifframe.nativeapp.data.settings.DiagnosticsLog
import com.flavio.exifframe.nativeapp.data.settings.SettingsPreferences
import com.flavio.exifframe.nativeapp.data.stats.EditingStats
import com.flavio.exifframe.nativeapp.data.watermark.WatermarkPreferences
import com.flavio.exifframe.nativeapp.frames.FrameCatalog
import com.flavio.exifframe.nativeapp.frames.FrameRenderer
import com.flavio.exifframe.nativeapp.ui.theme.LenzLine
import com.flavio.exifframe.nativeapp.ui.theme.LenzOrange
import com.flavio.exifframe.nativeapp.ui.theme.LenzSurface
import com.flavio.exifframe.nativeapp.ui.theme.LenzTextSecondary
import com.flavio.exifframe.nativeapp.ui.theme.VipBadge
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Edição em lote (Pro, decisão do Flavio 2026-12-14): escolhe
 * várias fotos, uma moldura, e exporta todas com os ajustes
 * atuais persistidos (filtro/ajustes/Cor Pro/logo/marca d'água/
 * parâmetros), EXIF de cada foto preservado. Sem recorte — o
 * recorte é por foto, aplicar o mesmo em todas cortaria errado.
 * Trava: quem chama só abre com Pro (sem Pro, paywall).
 */
@Composable
fun BatchEditDialog(
    uris: List<Uri>,
    language: AppLanguage,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var frame by remember { mutableStateOf<FrameRenderer>(FrameCatalog.frames.first()) }
    var running by remember { mutableStateOf(false) }
    var done by remember { mutableIntStateOf(0) }
    var failed by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    val t = when (language) {
        AppLanguage.PT -> BatchStrings(
            "Edição em lote", "fotos selecionadas",
            "Usa seus ajustes atuais (filtro, Cor Pro, logo e marca " +
                "d'água), sem recorte. EXIF de cada foto preservado.",
            "Exportar todas", "Exportando", "Pronto",
            "exportadas", "falharam", "Fechar",
        )
        AppLanguage.EN -> BatchStrings(
            "Batch editing", "photos selected",
            "Uses your current adjustments (filter, Color Pro, logo " +
                "and watermark), no crop. Each photo's EXIF preserved.",
            "Export all", "Exporting", "Done",
            "exported", "failed", "Close",
        )
        AppLanguage.ES -> BatchStrings(
            "Edición por lotes", "fotos seleccionadas",
            "Usa tus ajustes actuales (filtro, Color Pro, logo y " +
                "marca de agua), sin recorte. EXIF de cada foto.",
            "Exportar todas", "Exportando", "Listo",
            "exportadas", "fallaron", "Cerrar",
        )
        AppLanguage.FR -> BatchStrings(
            "Édition par lot", "photos sélectionnées",
            "Utilise vos réglages actuels (filtre, Couleur Pro, " +
                "logo et filigrane), sans recadrage. EXIF préservé.",
            "Tout exporter", "Exportation", "Terminé",
            "exportées", "échouées", "Fermer",
        )
    }

    fun runBatch() {
        if (running) return
        running = true
        done = 0
        failed = 0
        scope.launch {
            val settings = SettingsPreferences.load(context)
            val edit = EditStatePreferences.load(context)
            val tone = edit.filterTones[edit.filter.id] ?: FilterTone.Zero
            val matrix = combinedColorMatrix(edit.filter, tone, edit.adjustments)
            val corPro = CorProPreferences.load(context)
            val logo = LogoPreferences.load(context)
            val watermark = WatermarkPreferences.load(context)
            val params = ParamsPreferences.load(context)
            val frameOptions = FrameOptionsStore.current
            var ok = 0
            for (uri in uris) {
                try {
                    withContext(Dispatchers.IO) {
                        val exif = ExifReader.read(context.contentResolver, uri)
                        Exporter.export(
                            context, uri, frame, params.effectiveExif(exif),
                            matrix.copyOf(), settings.defaultFormat, logo,
                            corPro = corPro,
                            jpgQuality = settings.jpgQuality,
                            adjustments = edit.adjustments,
                            watermark = watermark,
                            removeGps = params.removeGpsOnExport,
                            frameOptions = frameOptions,
                        )
                    }
                    ok++
                } catch (e: Exception) {
                    DiagnosticsLog.record(
                        context, "E-BATCH-${e.javaClass.simpleName}",
                    )
                    failed++
                } catch (e: OutOfMemoryError) {
                    DiagnosticsLog.record(context, "E-BATCH-OOM")
                    failed++
                }
                done++
            }
            if (ok > 0) EditingStats.recordExport(context, ok)
            running = false
            finished = true
        }
    }

    Dialog(onDismissRequest = { if (!running) onDismiss() }) {
        Column(
            modifier = Modifier
                .widthIn(max = 430.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xF223272B))
                .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(24.dp))
                .padding(20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    t.title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Spacer(Modifier.padding(horizontal = 5.dp))
                VipBadge()
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "${uris.size} ${t.selected}",
                fontSize = 13.5.sp,
                color = LenzTextSecondary,
            )
            Spacer(Modifier.height(12.dp))
            // Escolha da moldura: esteira de nomes, selecionada laranja.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FrameCatalog.frames.forEach { candidate ->
                    val selected = candidate.id == frame.id
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (selected) LenzOrange else LenzSurface,
                            )
                            .border(
                                1.dp,
                                if (selected) LenzOrange else LenzLine,
                                RoundedCornerShape(50),
                            )
                            .clickable(enabled = !running) { frame = candidate }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                    ) {
                        Text(
                            candidate.displayName,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(t.note, fontSize = 13.sp, color = LenzTextSecondary)
            Spacer(Modifier.height(16.dp))
            if (running || finished) {
                val fraction = if (uris.isEmpty()) 0f
                    else done.toFloat() / uris.size
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.12f)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction)
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(LenzOrange),
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    if (finished) {
                        "${t.doneTitle}: ${done - failed} ${t.exported}" +
                            if (failed > 0) " · $failed ${t.failed}" else ""
                    } else {
                        "${t.exporting} $done/${uris.size}…"
                    },
                    fontSize = 13.5.sp,
                    color = Color.White,
                )
                Spacer(Modifier.height(12.dp))
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (running) LenzSurface else LenzOrange)
                    .clickable(enabled = !running) {
                        if (finished) onDismiss() else runBatch()
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    if (finished) t.close else t.exportAll,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                )
            }
        }
    }
}

private data class BatchStrings(
    val title: String,
    val selected: String,
    val note: String,
    val exportAll: String,
    val exporting: String,
    val doneTitle: String,
    val exported: String,
    val failed: String,
    val close: String,
)

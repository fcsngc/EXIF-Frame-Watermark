package com.flavio.exifframe.nativeapp.ui.pro

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flavio.exifframe.nativeapp.data.billing.ProActionResult
import com.flavio.exifframe.nativeapp.data.billing.ProBilling
import com.flavio.exifframe.nativeapp.data.billing.ProState
import com.flavio.exifframe.nativeapp.data.settings.AppLanguage
import com.flavio.exifframe.nativeapp.data.settings.UiStrings
import com.flavio.exifframe.nativeapp.data.settings.auditStrings
import com.flavio.exifframe.nativeapp.ui.theme.LenzOrange
import com.flavio.exifframe.nativeapp.ui.theme.LenzSurface
import com.flavio.exifframe.nativeapp.ui.theme.LenzTextSecondary
import com.flavio.exifframe.nativeapp.ui.theme.pressSpring

/**
 * Folha dos Benefícios Pro: benefícios, preço (da Play, com reserva),
 * "pagamento único, sem mensalidade", botão de desbloquear e
 * Restaurar compra. Instalado fora da Play, o botão vira o link
 * "Desbloquear na Google Play" — nunca bloqueia o uso do app.
 * [note] é o motivo da abertura (moldura VIP, Cor Pro...), quando há.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaywallSheet(
    strings: UiStrings,
    proState: ProState,
    billing: ProBilling,
    note: String?,
    onDismiss: () -> Unit,
    language: AppLanguage = AppLanguage.PT,
) {
    val context = LocalContext.current
    val audit = auditStrings(language)
    var message by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    // Abrir a folha tenta (re)conectar: se a conexão caiu, o estado
    // "conectando" abaixo tem chance de resolver sem sair da tela.
    LaunchedEffect(billing) { billing.start() }
    // Busy nunca fica preso: fechar a folha ou voltar ao app (fluxo
    // da Play cancelado por fora, callback perdido) libera os botões.
    fun dismiss() {
        busy = false
        onDismiss()
    }
    val activity = context as? androidx.activity.ComponentActivity
    DisposableEffect(activity) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                busy = false
            }
        }
        activity?.lifecycle?.addObserver(observer)
        onDispose {
            activity?.lifecycle?.removeObserver(observer)
        }
    }
    // Última ação que falhou (true = restaurar, false = comprar):
    // mostra o "Tentar de novo" (.sheet-retry do atual) repetindo
    // a MESMA ação. Cancelar/pendente/sucesso limpam.
    var failedFromRestore by remember { mutableStateOf<Boolean?>(null) }

    fun handleResult(result: ProActionResult, fromRestore: Boolean) {
        busy = false
        failedFromRestore = when (result) {
            ProActionResult.UNAVAILABLE,
            ProActionResult.NONE_FOUND,
            -> fromRestore
            else -> null
        }
        message = when (result) {
            ProActionResult.UNLOCKED ->
                if (fromRestore) strings.restoreDone else strings.proUnlocked
            ProActionResult.PENDING -> strings.pendingNote
            ProActionResult.NONE_FOUND -> strings.restoreNone
            ProActionResult.UNAVAILABLE -> strings.purchaseUnavailable
            ProActionResult.CANCELED -> null
        }
        if (result == ProActionResult.UNLOCKED) dismiss()
    }

    fun startPurchase() {
        val activity = context as? Activity
        if (activity != null && !busy) {
            busy = true
            failedFromRestore = null
            billing.launchPurchase(activity) { result ->
                handleResult(result, fromRestore = false)
            }
        }
    }

    fun startRestore() {
        if (!busy) {
            busy = true
            failedFromRestore = null
            billing.restore { result ->
                handleResult(result, fromRestore = true)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = { dismiss() },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        // .pro-sheet: max-width 430px centrado.
        sheetMaxWidth = 430.dp,
        containerColor = Color(0xFF272D33),
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        // .pro-sheet não tem grabber: só o ✕ (.pro-x).
        dragHandle = null,
    ) {
        // Rolável: fonte grande/paisagem/tela baixa cortava preço,
        // botão e rodapé legal sem jeito de alcançar.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 14.dp)
                .padding(
                    bottom = 20.dp + com.flavio.exifframe.nativeapp
                        .ui.theme.navigationBarBottomPadding(),
                ),
        ) {
            // .pro-xrow/.pro-x: ✕ 36 círculo branco 8% no canto.
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                // Toque de 48dp (a11y) com o círculo visual de 36.
                Box(
                    modifier = Modifier.size(48.dp)
                        .semantics { contentDescription = strings.close }
                        .clickable { dismiss() },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier.size(36.dp).clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("✕", fontSize = 15.sp, color = Color(0xFFCFC9BD))
                    }
                }
            }
            // .pro-sheet: título 17/800, subtítulo 13.5 #B3ACA0.
            Text(
                strings.unlockProTitle,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
            )
            Spacer(Modifier.height(4.dp))
            // Subtítulo SEMPRE o fixo (.pro-sub do atual); o motivo
            // da abertura, quando há, é uma linha separada embaixo
            // — nunca substitui o subtítulo.
            Text(
                strings.proSubtitle,
                fontSize = 13.5.sp,
                color = Color(0xFFB3ACA0), // .pro-sub
                lineHeight = 21.sp,
            )
            if (!note.isNullOrBlank() && note != strings.proSubtitle) {
                Spacer(Modifier.height(4.dp))
                Text(
                    note,
                    fontSize = 13.5.sp,
                    color = Color(0xFFB3ACA0),
                    lineHeight = 21.sp,
                )
            }
            Spacer(Modifier.height(14.dp))
            // .pro-list: círculo laranja 20 com ✓ #111, texto 14
            // lh 1.45 #D9D9D9 com o trecho antes do " — " em
            // negrito branco (.pro-list li b do atual).
            strings.benefits.forEach { benefit ->
                Row(
                    modifier = Modifier.padding(vertical = 5.5.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 1.dp)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(LenzOrange),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "✓",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF171A1D),
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = buildAnnotatedString {
                            val lead = benefit.substringBefore(" — ")
                            withStyle(
                                SpanStyle(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                ),
                            ) { append(lead) }
                            if (lead.length < benefit.length) {
                                append(benefit.substring(lead.length))
                            }
                        },
                        fontSize = 14.sp,
                        color = Color(0xFFD9D9D9),
                        lineHeight = 20.3.sp, // 14 x 1.45
                    )
                }
            }
            // .sheet-price: fio #262626, nome 15 × preço 20/800.
            Spacer(Modifier.height(16.dp))
            Box(
                Modifier.fillMaxWidth().height(1.dp)
                    .background(Color(0xFF363D44)),
            )
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically, // baseline aprox.
            ) {
                Text(
                    "LenzFrame Pro",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    proState.priceFormatted ?: strings.proPrice,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                strings.proOnce,
                fontSize = 13.5.sp,
                color = Color(0xFFC3CCD3),
            )
            // .pro-status do atual: caixa accent-soft com borda
            // laranja 40%, raio 12, padding 12/14, texto #FFB066
            // 700 — ACIMA do botão principal. Vale pra mensagem de
            // resultado, pagamento pendente e cópia fora da Play.
            val connecting = proState.installedFromPlay &&
                !proState.billingReady
            val statusMessage = message
                ?: if (proState.pendingPurchase) {
                    strings.pendingNote
                } else if (!proState.installedFromPlay) {
                    strings.playNote
                } else if (connecting) {
                    audit.connectingPlay
                } else {
                    null
                }
            if (statusMessage != null) {
                Spacer(Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(LenzOrange.copy(alpha = 0.14f))
                        .border(
                            1.dp, LenzOrange.copy(alpha = 0.4f),
                            RoundedCornerShape(12.dp),
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    Text(
                        statusMessage,
                        fontSize = 13.5.sp,
                        lineHeight = 20.9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFB066),
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            if (proState.installedFromPlay) {
                Button(
                    onClick = { startPurchase() },
                    // Sem conexão com a Play o botão espera (estado
                    // "conectando" acima), em vez de falhar na hora.
                    enabled = !busy && proState.billingReady,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LenzOrange,
                        contentColor = Color(0xFF171A1D),
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.pressSpring(
                        0.92f, enabled = !busy && proState.billingReady,
                    ).fillMaxWidth().height(50.dp),
                ) {
                    Text(
                        if (connecting) audit.connectingPlay
                        else strings.unlockBenefits,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                    )
                }
            } else {
                Button(
                    onClick = {
                        val intent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse(
                                "https://play.google.com/store/apps/details" +
                                    "?id=com.flavio.exifframe",
                            ),
                        )
                        runCatching { context.startActivity(intent) }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LenzOrange,
                        contentColor = Color(0xFF171A1D),
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.pressSpring(0.92f, enabled = !busy).fillMaxWidth().height(50.dp),
                ) {
                    Text(
                        strings.unlockOnPlay,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                    )
                }
            }
            // .sheet-retry: pílula vazada centrada (borda branca
            // 28%, raio 999, min-height 42, padding 8/20, 14/700
            // #E8E8E8) quando comprar/restaurar falha, repetindo a
            // ação que falhou. Rótulo: Strings ainda NÃO tem
            // "Tentar de novo" (tryAgain) — usa o rótulo existente
            // da própria ação até a string entrar (PT/EN/ES/FR no
            // web: Tentar de novo / Try again / Intentar de nuevo /
            // Réessayer).
            if (failedFromRestore != null) {
                val fromRestore = failedFromRestore == true
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .pressSpring(0.92f, enabled = !busy)
                            .heightIn(min = 42.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .border(
                                1.dp, Color.White.copy(alpha = 0.28f),
                                RoundedCornerShape(999.dp),
                            )
                            .clickable(enabled = !busy) {
                                if (fromRestore) startRestore()
                                else startPurchase()
                            }
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            strings.tryAgain,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE6EAED),
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp)) // .sheet-cancel margin-top 8
            // Restaurar / continuar grátis: texto muted centrado.
            Text(
                strings.restorePurchase,
                color = LenzTextSecondary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .pressSpring(0.92f, enabled = !busy)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .clickable(enabled = !busy) { startRestore() }
                    .padding(vertical = 10.dp),
            )
            Text(
                strings.continueFree,
                color = Color(0xFF8D867A),
                fontSize = 13.5.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .pressSpring(0.92f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .clickable { dismiss() }
                    .padding(vertical = 8.dp),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                strings.paymentLegal,
                fontSize = 11.sp,
                // Clareado p/ contraste >= 4,5:1 no fundo da folha
                // (o #6F6A61 original ficava em ~3,3:1 em 11sp).
                color = Color(0xFFB0A89B),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

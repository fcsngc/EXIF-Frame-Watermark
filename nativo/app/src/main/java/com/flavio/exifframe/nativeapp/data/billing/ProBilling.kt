package com.flavio.exifframe.nativeapp.data.billing

import android.app.Activity
import android.content.Context
import android.os.Build
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.flavio.exifframe.nativeapp.data.settings.DiagnosticsLog
import com.flavio.exifframe.nativeapp.data.settings.SettingsPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Estado do Pro pra interface inteira.
 *
 * [proActive] é o estado efetivo (só compra confirmada pela Play).
 * [priceFormatted] vem da Play
 * quando o produto responde; null = usar o preço de reserva da tela.
 * [installedFromPlay] decide o paywall: fora da Play mostra o link
 * "Desbloquear na Google Play" em vez do botão de compra — e nunca
 * bloqueia o uso do app. [pendingPurchase] = pagamento pendente, que
 * NUNCA desbloqueia sozinho.
 */
data class ProState(
    val proActive: Boolean = false,
    val purchased: Boolean = false,
    val priceFormatted: String? = null,
    val installedFromPlay: Boolean = false,
    val installerPackage: String? = null,
    val pendingPurchase: Boolean = false,
    val billingReady: Boolean = false,
)

/** Resultado de uma ação de compra/restauração, pra tela avisar. */
enum class ProActionResult { UNLOCKED, PENDING, CANCELED, UNAVAILABLE, NONE_FOUND }

/**
 * Play Billing oficial (billing-ktx 8.3.0), produto único
 * [PRODUCT_ID] — desbloqueio único, sem mensalidade, sem servidor.
 *
 * Regras, as mesmas aprendidas no app atual:
 * - Abre desbloqueado pelo cache local e reconcilia em segundo plano;
 *   só uma resposta OK da Play pode ligar/desligar a compra (erro de
 *   rede nunca tranca quem já comprou).
 * - Compra pendente nunca desbloqueia; quando a Play confirma, o
 *   listener recebe a compra e aí sim libera.
 * - Toda compra confirmada é reconhecida (acknowledge) na hora.
 * - Preço vem da Play; sem resposta, a tela usa o de reserva.
 * - Erros ganham código B-* no Diagnóstico local (foi assim que os
 *   bugs de Billing do app atual foram achados).
 *
 * Pacote oficial (com.flavio.exifframe, 2.0.0): o produto
 * lenzframe_pro vale pra este applicationId. Não existe nenhum
 * desbloqueio de desenvolvimento — Pro só via compra/restauração
 * confirmada pela Play (removido na troca oficial, 2026-12-15).
 */
class ProBilling(context: Context) {

    private val appContext = context.applicationContext

    private val _state = MutableStateFlow(initialState())
    val state: StateFlow<ProState> = _state.asStateFlow()

    private var productDetails: ProductDetails? = null
    private var onActionResult: ((ProActionResult) -> Unit)? = null
    // Códigos repetidos a cada abertura encheriam o Diagnóstico (20
    // linhas): produto vazio e pendente logam uma vez por processo.
    private var loggedProductEmpty = false
    // Conexão em andamento: start() no resume + abertura + restaurar
    // não podem empilhar startConnection (a Play recusa/loga erro).
    private var connecting = false
    // Restaurar pedido enquanto conectava: responde ao conectar,
    // em vez de UNAVAILABLE imediato.
    private var pendingRestore: ((ProActionResult) -> Unit)? = null

    private val purchasesListener = PurchasesUpdatedListener { result, purchases ->
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                val handled = handlePurchases(purchases.orEmpty(), fromFlow = true)
                onActionResult?.invoke(handled)
                onActionResult = null
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                onActionResult?.invoke(ProActionResult.CANCELED)
                onActionResult = null
            }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                // Já tem: reconcilia e libera.
                queryPurchases { found ->
                    onActionResult?.invoke(
                        if (found) ProActionResult.UNLOCKED
                        else ProActionResult.UNAVAILABLE,
                    )
                    onActionResult = null
                }
            }
            else -> {
                log("B-PURCHASE-${result.responseCode}")
                onActionResult?.invoke(ProActionResult.UNAVAILABLE)
                onActionResult = null
            }
        }
    }

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(purchasesListener)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder().enableOneTimeProducts().build(),
        )
        .enableAutoServiceReconnection()
        .build()

    private fun initialState(): ProState {
        val settings = SettingsPreferences.load(appContext)
        val installer = installerPackage(appContext)
        return ProState(
            proActive = settings.proActive,
            purchased = settings.proActive,
            installedFromPlay = installer == PLAY_PACKAGE,
            installerPackage = installer,
        )
    }

    /** Conecta e reconcilia (preço + compras). Chamar na abertura. */
    fun start() {
        if (billingClient.isReady) {
            queryProduct()
            queryPurchases()
            return
        }
        if (connecting) return
        connecting = true
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                connecting = false
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    _state.update { it.copy(billingReady = true) }
                    queryProduct()
                    val restore = pendingRestore
                    pendingRestore = null
                    if (restore != null) {
                        queryPurchases { found ->
                            restore(
                                when {
                                    found -> ProActionResult.UNLOCKED
                                    _state.value.pendingPurchase ->
                                        ProActionResult.PENDING
                                    else -> ProActionResult.NONE_FOUND
                                },
                            )
                        }
                    } else {
                        queryPurchases()
                    }
                } else {
                    log("B-CONNECT-${result.responseCode}")
                    // Falhou: próximo resume/restore tenta de novo
                    // (connecting já liberado acima).
                    pendingRestore?.invoke(ProActionResult.UNAVAILABLE)
                    pendingRestore = null
                }
            }

            override fun onBillingServiceDisconnected() {
                connecting = false
                _state.update { it.copy(billingReady = false) }
                log("B-DISCONNECTED")
                // enableAutoServiceReconnection religa sozinho; ao voltar,
                // onBillingSetupFinished reconcilia de novo.
            }
        })
    }

    /** Reconcilia compras (volta ao app / botão Restaurar). */
    fun restore(onResult: (ProActionResult) -> Unit) {
        if (!billingClient.isReady) {
            pendingRestore = onResult
            start()
            return
        }
        queryPurchases { found ->
            onResult(
                when {
                    found -> ProActionResult.UNLOCKED
                    _state.value.pendingPurchase -> ProActionResult.PENDING
                    else -> ProActionResult.NONE_FOUND
                },
            )
        }
    }

    /**
     * Abre a folha de compra da Play. Sem produto carregado (sem
     * rede, produto indisponível), avisa UNAVAILABLE com código no Diagnóstico —
     * nunca trava a tela.
     */
    fun launchPurchase(activity: Activity, onResult: (ProActionResult) -> Unit) {
        val details = productDetails
        if (details == null || !billingClient.isReady) {
            log("B-NOPRODUCT")
            start()
            onResult(ProActionResult.UNAVAILABLE)
            return
        }
        val paramsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        // Produto com opção de compra (lenzframe-pro): a oferta traz o
        // token que a folha exige no Billing 8.
        val offerToken = details.oneTimePurchaseOfferDetailsList
            ?.firstOrNull()?.offerToken
            ?: details.oneTimePurchaseOfferDetails?.offerToken
        if (!offerToken.isNullOrBlank()) {
            paramsBuilder.setOfferToken(offerToken)
        }
        onActionResult = onResult
        val result = billingClient.launchBillingFlow(
            activity,
            BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(listOf(paramsBuilder.build()))
                .build(),
        )
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            log("B-LAUNCH-${result.responseCode}")
            onActionResult = null
            onResult(ProActionResult.UNAVAILABLE)
        }
    }

    private fun queryProduct() {
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(PRODUCT_ID)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build(),
                ),
            )
            .build()
        billingClient.queryProductDetailsAsync(params) { result, queryResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                val details = queryResult.productDetailsList.firstOrNull()
                productDetails = details
                val price = details?.oneTimePurchaseOfferDetailsList
                    ?.firstOrNull()?.formattedPrice
                    ?: details?.oneTimePurchaseOfferDetails?.formattedPrice
                if (price != null) {
                    _state.update { it.copy(priceFormatted = price) }
                } else if (!loggedProductEmpty) {
                    // Produto não respondeu: preço de
                    // reserva na tela, código aqui pra saber o porquê.
                    loggedProductEmpty = true
                    log("B-PRODUCT-EMPTY")
                }
            } else {
                log("B-PRODUCT-${result.responseCode}")
            }
        }
    }

    private fun queryPurchases(onDone: ((Boolean) -> Unit)? = null) {
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
        billingClient.queryPurchasesAsync(params) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                val found = handlePurchases(purchases, fromFlow = false)
                onDone?.invoke(found == ProActionResult.UNLOCKED)
            } else {
                // Erro na reconciliação NÃO tranca quem já comprou:
                // o cache local continua valendo.
                log("B-PURCHASES-${result.responseCode}")
                onDone?.invoke(_state.value.purchased)
            }
        }
    }

    /**
     * Aplica a lista de compras da Play ao estado. Só compra CONFIRMADA
     * (PURCHASED) do produto libera; pendente só marca o aviso.
     * Retorna o resultado pra quem chamou (fluxo de compra/restaurar).
     */
    private fun handlePurchases(
        purchases: List<Purchase>,
        fromFlow: Boolean,
    ): ProActionResult {
        val ours = purchases.filter { PRODUCT_ID in it.products }
        val confirmed = ours.firstOrNull {
            it.purchaseState == Purchase.PurchaseState.PURCHASED
        }
        val pending = ours.any {
            it.purchaseState == Purchase.PurchaseState.PENDING
        }
        if (confirmed != null && !confirmed.isAcknowledged) {
            acknowledge(confirmed)
        }
        // A lista do listener de compra (fromFlow) é PARCIAL — só a
        // compra nova, não tudo que a conta tem. Se ela vem sem o
        // nosso produto confirmado (ex.: fluxo de outro produto,
        // resposta vazia), ela NÃO é prova de que o Pro acabou:
        // manter o estado/cache atuais em vez de trancar quem já
        // comprou e apagar o cache. Só a reconciliação completa
        // (queryPurchases, fromFlow=false) pode desligar a compra,
        // e só com resposta OK (erro já é tratado em queryPurchases).
        if (fromFlow && confirmed == null) {
            if (pending && !_state.value.pendingPurchase) {
                log("B-PENDING")
            }
            _state.update {
                it.copy(pendingPurchase = pending && !it.purchased)
            }
            return if (pending) {
                ProActionResult.PENDING
            } else {
                ProActionResult.UNAVAILABLE
            }
        }
        val purchasedNow = confirmed != null
        val wasPurchased = _state.value.purchased
        if (purchasedNow != wasPurchased) {
            val settings = SettingsPreferences.load(appContext)
            SettingsPreferences.save(
                appContext,
                settings.copy(proActive = purchasedNow),
            )
            log(if (purchasedNow) "B-UNLOCKED" else "B-LOCKED")
        }
        if (pending && !purchasedNow && !_state.value.pendingPurchase) {
            log("B-PENDING")
        }
        _state.update {
            it.copy(
                purchased = purchasedNow,
                proActive = purchasedNow,
                pendingPurchase = pending && !purchasedNow,
            )
        }
        return when {
            purchasedNow -> ProActionResult.UNLOCKED
            pending -> ProActionResult.PENDING
            fromFlow -> ProActionResult.UNAVAILABLE
            else -> ProActionResult.NONE_FOUND
        }
    }

    private fun acknowledge(purchase: Purchase) {
        val params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        billingClient.acknowledgePurchase(params) { result ->
            if (result.responseCode != BillingClient.BillingResponseCode.OK) {
                // Sem reconhecer em 3 dias a Play estorna: o código fica
                // no Diagnóstico e a próxima reconciliação tenta de novo.
                log("B-ACK-${result.responseCode}")
            }
        }
    }

    private fun log(code: String) {
        DiagnosticsLog.record(appContext, code)
    }

    companion object {
        const val PRODUCT_ID = "lenzframe_pro"
        const val PLAY_PACKAGE = "com.android.vending"

        /** Quem instalou o app (null = desconhecido, ex.: APK por fora). */
        fun installerPackage(context: Context): String? = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                context.packageManager
                    .getInstallSourceInfo(context.packageName)
                    .installingPackageName
            } else {
                @Suppress("DEPRECATION")
                context.packageManager
                    .getInstallerPackageName(context.packageName)
            }
        }.getOrNull()
    }
}

package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.RequestQuote
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.SupportedCurrency
import com.example.model.Product
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientButton
import com.example.ui.components.NexoraImage
import com.example.ui.components.NexoraTopBar
import com.example.ui.components.StatusPill
import com.example.ui.theme.NexoraTheme
import com.example.viewmodel.NexoraViewModel

@Composable
fun WholesaleScreen(
    vm: NexoraViewModel,
    currency: SupportedCurrency,
    onBack: () -> Unit,
    onOpenCart: () -> Unit
) {
    val products by vm.marketplaceProducts.collectAsStateWithLifecycle()
    val buyerRfqs by vm.buyerRfqs.collectAsStateWithLifecycle()
    val cart by vm.cart.collectAsStateWithLifecycle()

    val wholesaleItems = remember(products) { products.filter { it.wholesaleEnabled } }
    var tab by remember { mutableIntStateOf(0) }
    var rfqTarget by remember { mutableStateOf<Product?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NexoraTopBar(
            title = "Wholesale B2B",
            subtitle = "BULK ORDERS • MOQ PRICING • RFQs",
            onBack = onBack,
            cartCount = cart.sumOf { it.quantity },
            onCartClick = onOpenCart
        )

        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Suppliers (${wholesaleItems.size})") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("My RFQs (${buyerRfqs.size})") })
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (tab == 0) {
                items(wholesaleItems, key = { it.id }) { prod ->
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            NexoraImage(
                                imageKey = prod.imageKey,
                                contentDescription = prod.title,
                                modifier = Modifier
                                    .width(108.dp)
                                    .aspectRatio(4f / 3f)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                StatusPill("MOQ: ${prod.moq} UNITS", NexoraTheme.extras.cyan)
                                Spacer(Modifier.height(4.dp))
                                Text(prod.title, style = MaterialTheme.typography.titleMedium, maxLines = 2)
                                Text("${prod.sellerName} • ${prod.originCountry}", style = MaterialTheme.typography.bodySmall, color = NexoraTheme.extras.subtleText)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Wholesale / Unit", style = MaterialTheme.typography.labelSmall, color = NexoraTheme.extras.subtleText)
                                Text(
                                    currency.formatFromUsd(if (prod.wholesalePriceUsd > 0) prod.wholesalePriceUsd else prod.priceUsd * 0.7),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = NexoraTheme.extras.emerald,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Retail Price", style = MaterialTheme.typography.labelSmall, color = NexoraTheme.extras.subtleText)
                                Text(currency.formatFromUsd(prod.priceUsd), style = MaterialTheme.typography.titleMedium)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GradientButton(
                                text = "Request Quote",
                                icon = Icons.Filled.RequestQuote,
                                onClick = { rfqTarget = prod },
                                modifier = Modifier.weight(1f).height(46.dp),
                                testTag = "rfq_btn_${prod.id}"
                            )
                            OutlinedButton(
                                onClick = { vm.addToCart(prod, prod.moq.toInt().coerceAtLeast(1), true) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.height(46.dp)
                            ) {
                                Text("Order MOQ")
                            }
                        }
                    }
                }
            } else {
                if (buyerRfqs.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Filled.Inventory2,
                            title = "No RFQ requests yet",
                            subtitle = "Request custom bulk pricing from any verified wholesale supplier."
                        )
                    }
                } else {
                    items(buyerRfqs, key = { it.id }) { rfq ->
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(rfq.productTitle, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                StatusPill(
                                    rfq.status,
                                    when (rfq.status) {
                                        "QUOTED" -> NexoraTheme.extras.cyan
                                        "ACCEPTED" -> NexoraTheme.extras.emerald
                                        "DECLINED" -> NexoraTheme.extras.rose
                                        else -> NexoraTheme.extras.amber
                                    }
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Qty: ${rfq.quantity} • Target: ${currency.formatFromUsd(rfq.targetPriceUsd)}/unit",
                                style = MaterialTheme.typography.bodySmall
                            )
                            if (rfq.quotedPriceUsd > 0) {
                                Text(
                                    "Supplier Quote: ${currency.formatFromUsd(rfq.quotedPriceUsd)}/unit",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = NexoraTheme.extras.emerald
                                )
                            }
                            if (rfq.notes.isNotBlank()) {
                                Text(rfq.notes, style = MaterialTheme.typography.bodySmall, color = NexoraTheme.extras.subtleText)
                            }
                            if (rfq.status == "QUOTED") {
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { vm.respondRfq(rfq.id, true) }, modifier = Modifier.weight(1f)) {
                                        Text("Accept Quote")
                                    }
                                    OutlinedButton(onClick = { vm.respondRfq(rfq.id, false) }, modifier = Modifier.weight(1f)) {
                                        Text("Decline")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    rfqTarget?.let { target ->
        RfqDialog(
            product = target,
            onDismiss = { rfqTarget = null },
            onSubmit = { qty, targetUsd, notes ->
                vm.submitRfq(target, qty, targetUsd, notes) {
                    rfqTarget = null
                    tab = 1
                }
            }
        )
    }
}

@Composable
private fun RfqDialog(
    product: Product,
    onDismiss: () -> Unit,
    onSubmit: (Long, Double, String) -> Unit
) {
    var qtyText by remember { mutableStateOf(product.moq.toString()) }
    var priceText by remember {
        mutableStateOf(
            if (product.wholesalePriceUsd > 0) product.wholesalePriceUsd.toString()
            else "%.2f".format(product.priceUsd * 0.65)
        )
    }
    var notes by remember { mutableStateOf("Include shipping estimate to Pakistan / UAE / UK.") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Request Wholesale Quotation") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(product.title, style = MaterialTheme.typography.titleSmall, color = NexoraTheme.extras.cyan)
                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { qtyText = it },
                    label = { Text("Quantity (MOQ ${product.moq})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    label = { Text("Target Unit Price (USD)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Negotiation Notes / Destination") },
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val qty = qtyText.toLongOrNull()?.coerceAtLeast(1L) ?: product.moq
                    val price = priceText.toDoubleOrNull()?.coerceAtLeast(0.01) ?: 10.0
                    onSubmit(qty, price, notes)
                },
                modifier = Modifier.testTag("rfq_submit_button")
            ) {
                Text("Send RFQ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

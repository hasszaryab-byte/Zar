package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.AppStrings
import com.example.core.GlobalMarkets
import com.example.core.SupportedCurrency
import com.example.model.PaymentMethod
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientButton
import com.example.ui.components.NexoraImage
import com.example.ui.components.NexoraTopBar
import com.example.ui.components.StatusPill
import com.example.ui.theme.NexoraTheme
import com.example.viewmodel.NexoraViewModel

@Composable
fun CartScreen(
    vm: NexoraViewModel,
    strings: AppStrings,
    currency: SupportedCurrency,
    onBack: () -> Unit,
    onBrowseMarket: () -> Unit,
    onProceedCheckout: () -> Unit
) {
    val cart by vm.cart.collectAsStateWithLifecycle()
    val appliedCoupon by vm.appliedCoupon.collectAsStateWithLifecycle()
    var couponInput by remember { mutableStateOf(appliedCoupon) }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        NexoraTopBar(title = strings.cart, subtitle = "${cart.sumOf { it.quantity }} ITEMS", onBack = onBack)

        if (cart.isEmpty()) {
            Column(Modifier.padding(16.dp)) {
                EmptyStateCard(
                    icon = Icons.Filled.ShoppingCart,
                    title = "Your cart is empty",
                    subtitle = "Explore retail products or wholesale MOQ packs to get started.",
                    actionLabel = "Browse Market",
                    onAction = onBrowseMarket
                )
            }
            return
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(cart, key = { "${it.product.id}_${it.wholesaleUnit}" }) { item ->
                GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        NexoraImage(
                            item.product.imageKey,
                            item.product.title,
                            modifier = Modifier.size(72.dp).clip(RoundedCornerShape(10.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(item.product.title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                            if (item.wholesaleUnit) StatusPill("WHOLESALE MOQ", NexoraTheme.extras.violet)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                currency.formatFromUsd(item.lineTotalUsd),
                                style = MaterialTheme.typography.titleMedium,
                                color = NexoraTheme.extras.cyan
                            )
                        }
                        IconButton(
                            onClick = { vm.removeCartItem(item.product.id, item.wholesaleUnit) }
                        ) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove", tint = NexoraTheme.extras.rose)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        IconButton(onClick = { vm.updateCartQty(item.product.id, item.wholesaleUnit, -1) }) {
                            Icon(Icons.Filled.Remove, contentDescription = "Decrease quantity")
                        }
                        Text("${item.quantity}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(horizontal = 8.dp))
                        IconButton(onClick = { vm.updateCartQty(item.product.id, item.wholesaleUnit, 1) }) {
                            Icon(Icons.Filled.Add, contentDescription = "Increase quantity")
                        }
                    }
                }
            }

            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Coupon Code (Try NEXORA10 or GLOBAL20)", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = couponInput,
                            onValueChange = { couponInput = it },
                            placeholder = { Text("NEXORA10") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("coupon_input")
                        )
                        Button(onClick = { vm.applyCoupon(couponInput) }, modifier = Modifier.height(52.dp).testTag("apply_coupon_button")) {
                            Text("Apply")
                        }
                    }
                    if (appliedCoupon.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = NexoraTheme.extras.emerald, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Applied: $appliedCoupon", style = MaterialTheme.typography.labelLarge, color = NexoraTheme.extras.emerald)
                        }
                    }
                }
            }

            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    SummaryRow("Subtotal", currency.formatFromUsd(vm.cartSubtotalUsd))
                    SummaryRow("Discount", "-${currency.formatFromUsd(vm.cartDiscountUsd)}")
                    HorizontalDivider(Modifier.padding(vertical = 8.dp))
                    SummaryRow("Total (${currency.code})", currency.formatFromUsd(vm.cartTotalUsd), bold = true)
                    Spacer(Modifier.height(12.dp))
                    GradientButton(
                        text = "Proceed to Checkout",
                        onClick = onProceedCheckout,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "proceed_checkout_button"
                    )
                }
            }
        }
    }
}

@Composable
fun CheckoutScreen(
    vm: NexoraViewModel,
    strings: AppStrings,
    currency: SupportedCurrency,
    onBack: () -> Unit,
    onOrderPlaced: () -> Unit
) {
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    var address by remember { mutableStateOf("") }
    var selectedCountry by remember { mutableStateOf(prefs.marketCountry) }
    var selectedPayment by remember { mutableStateOf(PaymentMethod.JAZZCASH) }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        NexoraTopBar(title = strings.checkout, subtitle = "TEST MODE ARCHITECTURE", onBack = onBack)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = NexoraTheme.extras.amber.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, NexoraTheme.extras.amber.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = NexoraTheme.extras.amber)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            strings.testModeNotice,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Shipping Destination", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Street Address / City / Postal Code") },
                        modifier = Modifier.fillMaxWidth().testTag("checkout_address_input")
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("Market / Country", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(4.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        GlobalMarkets.chunked(2).forEach { pair ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                pair.forEach { c ->
                                    FilterChip(
                                        selected = selectedCountry == c,
                                        onClick = { selectedCountry = c },
                                        label = { Text(c, maxLines = 1) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Payment Method (Pakistan & Global)", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Gateway integration slots ready for live merchant credentials.",
                        style = MaterialTheme.typography.bodySmall,
                        color = NexoraTheme.extras.subtleText
                    )
                    Spacer(Modifier.height(8.dp))
                    PaymentMethod.entries.forEach { method ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selectedPayment == method) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (selectedPayment == method) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable { selectedPayment = method }
                                .testTag("payment_method_${method.code.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = selectedPayment == method, onClick = { selectedPayment = method })
                                Column(Modifier.weight(1f)) {
                                    Text(method.label, style = MaterialTheme.typography.titleSmall)
                                    Text(method.detail, style = MaterialTheme.typography.labelSmall, color = NexoraTheme.extras.subtleText)
                                }
                                StatusPill(method.region.uppercase(), NexoraTheme.extras.cyan)
                            }
                        }
                    }
                }
            }

            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    SummaryRow("Total Due (${currency.code})", currency.formatFromUsd(vm.cartTotalUsd), bold = true)
                    SummaryRow("Mode", "TEST_MODE (No Real Charge)")
                    Spacer(Modifier.height(12.dp))
                    GradientButton(
                        text = "Record Test Order",
                        onClick = {
                            vm.placeCartOrder(
                                shippingAddress = address,
                                country = selectedCountry,
                                paymentMethod = selectedPayment.code,
                                onSuccess = { onOrderPlaced() }
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "place_order_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, bold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium)
        Text(
            value,
            style = if (bold) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = if (bold) NexoraTheme.extras.cyan else MaterialTheme.colorScheme.onSurface
        )
    }
}

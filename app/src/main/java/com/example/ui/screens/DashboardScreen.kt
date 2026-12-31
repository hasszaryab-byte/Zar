package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Workspaces
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.AppStrings
import com.example.core.SupportedCurrency
import com.example.model.NexoraScreen
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientButton
import com.example.ui.components.MetricCard
import com.example.ui.components.NexoraTopBar
import com.example.ui.components.PerformanceAreaChart
import com.example.ui.components.StatusPill
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NexoraTheme
import com.example.viewmodel.NexoraViewModel

@Composable
fun DashboardScreen(
    vm: NexoraViewModel,
    strings: AppStrings,
    currency: SupportedCurrency,
    onNavigate: (NexoraScreen) -> Unit
) {
    val buyerOrders by vm.buyerOrders.collectAsStateWithLifecycle()
    val sellerOrders by vm.sellerOrders.collectAsStateWithLifecycle()
    val sellerProducts by vm.sellerProducts.collectAsStateWithLifecycle()
    val marketplaceProducts by vm.marketplaceProducts.collectAsStateWithLifecycle()
    val marketplaceServices by vm.marketplaceServices.collectAsStateWithLifecycle()
    val notifications by vm.notifications.collectAsStateWithLifecycle()

    val totalVolumeUsd = (buyerOrders + sellerOrders).distinctBy { it.id }.sumOf { it.totalUsd }
    val allOrderCount = (buyerOrders + sellerOrders).distinctBy { it.id }.size
    val displayRevenueUsd = if (totalVolumeUsd > 0) totalVolumeUsd else 0.0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            NexoraTopBar(
                title = strings.dashboard,
                subtitle = "LIVE BUSINESS COMMAND CENTER • ${currency.code}"
            )
        }

        // KPI Grid
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricCard(
                        label = strings.revenue,
                        value = currency.formatFromUsd(displayRevenueUsd),
                        delta = "LIVE",
                        icon = Icons.Filled.AttachMoney,
                        accent = NexoraTheme.extras.cyan,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        label = strings.orders,
                        value = "$allOrderCount",
                        delta = "${buyerOrders.size} buy",
                        icon = Icons.Filled.ReceiptLong,
                        accent = ElectricBlue,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricCard(
                        label = "Products",
                        value = "${marketplaceProducts.size}",
                        delta = "${sellerProducts.size} mine",
                        icon = Icons.Filled.Inventory2,
                        accent = NexoraTheme.extras.violet,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        label = "Services",
                        value = "${marketplaceServices.size}",
                        delta = "GLOBAL",
                        icon = Icons.Filled.Group,
                        accent = NexoraTheme.extras.emerald,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Performance Chart Card
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Business Performance", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Order & activity trend (${currency.code})",
                            style = MaterialTheme.typography.bodySmall,
                            color = NexoraTheme.extras.subtleText
                        )
                    }
                    StatusPill(text = if (allOrderCount > 0) "ACTIVE" else "READY", color = NexoraTheme.extras.emerald)
                }
                Spacer(Modifier.height(14.dp))
                val chartPoints = if (buyerOrders.size + sellerOrders.size >= 2) {
                    (buyerOrders + sellerOrders).distinctBy { it.id }.reversed().takeLast(8).map { it.totalUsd.toFloat() }
                } else {
                    listOf(12f, 24f, 18f, 32f, 45f, 39f, 58f, 72f)
                }
                PerformanceAreaChart(
                    points = chartPoints,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf("W1", "W2", "W3", "W4", "W5", "W6", "W7", "Now").forEach { lbl ->
                        Text(lbl, style = MaterialTheme.typography.labelSmall, color = NexoraTheme.extras.subtleText)
                    }
                }
                if (allOrderCount == 0) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Baseline trajectory preview. Place orders or publish products to plot your live store curve.",
                        style = MaterialTheme.typography.labelSmall,
                        color = NexoraTheme.extras.subtleText
                    )
                }
            }
        }

        // Monthly Earnings Mini Bars
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.TrendingUp, contentDescription = null, tint = NexoraTheme.extras.cyan, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Market Mix & Monthly Target", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(12.dp))
                val mix = listOf(
                    Triple("Retail E-Commerce", 0.72f, ElectricBlue),
                    Triple("Wholesale B2B", 0.54f, NexoraTheme.extras.cyan),
                    Triple("Digital Services", 0.41f, NexoraTheme.extras.violet)
                )
                mix.forEach { (lbl, frac, clr) ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(lbl, style = MaterialTheme.typography.bodySmall)
                        Text("${(frac * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = clr)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(frac)
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Brush.horizontalGradient(listOf(clr, NexoraTheme.extras.cyan)))
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                }
            }
        }

        // Role Dashboards Quick Links
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GradientButton(
                    text = "Seller Hub",
                    icon = Icons.Filled.Workspaces,
                    onClick = { onNavigate(NexoraScreen.SELLER_DASHBOARD) },
                    modifier = Modifier.weight(1f),
                    testTag = "dash_seller_button"
                )
                OutlinedButton(
                    onClick = { onNavigate(NexoraScreen.BUYER_DASHBOARD) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("dash_buyer_button")
                ) {
                    Icon(Icons.Filled.ShoppingBag, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Buyer Hub", fontWeight = FontWeight.Bold)
                }
            }
        }

        // AI Recommendation Spotlight
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                borderColor = NexoraTheme.extras.violet.copy(alpha = 0.55f),
                onClick = { onNavigate(NexoraScreen.AI_ASSISTANT) }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = NexoraTheme.extras.cyan)
                    Spacer(Modifier.width(8.dp))
                    Text("AI Growth Recommendations", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Ask Nexora AI to analyze Pakistan→UAE export margins, write high-converting descriptions, or generate a 90-day scaling plan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = NexoraTheme.extras.subtleText
                )
                Spacer(Modifier.height(10.dp))
                Text("Open AI Business Assistant →", style = MaterialTheme.typography.labelLarge, color = NexoraTheme.extras.cyan)
            }
        }

        // Recent Transactions & Alerts
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Recent Transactions", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Payment Ledger",
                        style = MaterialTheme.typography.labelLarge,
                        color = NexoraTheme.extras.cyan,
                        modifier = Modifier.padding(4.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                if (buyerOrders.isEmpty() && sellerOrders.isEmpty()) {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text("No transactions recorded yet.", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Browse Marketplace or Services to place a test-mode order and see live Firestore updates here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = NexoraTheme.extras.subtleText
                        )
                    }
                } else {
                    (buyerOrders + sellerOrders).distinctBy { it.id }.take(5).forEach { ord ->
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            onClick = { onNavigate(NexoraScreen.ORDERS) },
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ord.itemsSummary, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                    Text(
                                        "${ord.paymentMethod} • ${ord.paymentMode} • ${ord.country}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NexoraTheme.extras.subtleText
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        currency.formatFromUsd(ord.totalUsd),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = NexoraTheme.extras.cyan
                                    )
                                    StatusPill(ord.status, NexoraTheme.extras.emerald)
                                }
                            }
                        }
                    }
                }

                if (notifications.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text("Latest Notifications", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(8.dp))
                    notifications.take(3).forEach { notif ->
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Text(notif.title, style = MaterialTheme.typography.titleSmall)
                            Text(notif.body, style = MaterialTheme.typography.bodySmall, color = NexoraTheme.extras.subtleText)
                        }
                    }
                }
            }
        }
    }
}

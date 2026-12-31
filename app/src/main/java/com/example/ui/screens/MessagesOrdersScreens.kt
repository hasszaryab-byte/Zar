package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.AppStrings
import com.example.core.SupportedCurrency
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlassCard
import com.example.ui.components.NexoraTopBar
import com.example.ui.components.StatusPill
import com.example.ui.theme.NexoraTheme
import com.example.viewmodel.NexoraViewModel

@Composable
fun MessagesScreen(
    vm: NexoraViewModel,
    strings: AppStrings,
    onBack: () -> Unit
) {
    val conversations by vm.conversations.collectAsStateWithLifecycle()
    val notifications by vm.notifications.collectAsStateWithLifecycle()
    val activeConv by vm.activeConversation.collectAsStateWithLifecycle()
    val activeMsgs by vm.activeMessages.collectAsStateWithLifecycle()
    var tab by remember { mutableIntStateOf(0) }
    var draft by remember { mutableStateOf("") }

    val conv = activeConv
    if (conv != null) {
        Column(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .imePadding()
        ) {
            NexoraTopBar(
                title = conv.otherPartyName,
                subtitle = conv.subject,
                onBack = { vm.closeConversation() }
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(activeMsgs, key = { it.id }) { m ->
                    val mine = m.senderId == vm.currentUserId
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (mine) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            modifier = Modifier.widthIn(max = 290.dp)
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Text(m.text, color = if (mine) Color.White else MaterialTheme.colorScheme.onSurface)
                                Text(m.senderName, style = MaterialTheme.typography.labelSmall, color = if (mine) Color.White.copy(alpha = 0.7f) else NexoraTheme.extras.subtleText)
                            }
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Write a message...") },
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (draft.isNotBlank()) {
                            vm.sendChatMessage(draft)
                            draft = ""
                        }
                    },
                    modifier = Modifier.testTag("chat_send_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = NexoraTheme.extras.cyan)
                }
            }
        }
        return
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        NexoraTopBar(title = strings.messages, subtitle = "CHATS & ALERTS", onBack = onBack)
        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Inbox (${conversations.size})") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Alerts (${notifications.size})") })
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (tab == 0) {
                if (conversations.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Filled.ChatBubbleOutline,
                            title = "No conversations yet",
                            subtitle = "Message any product seller or service provider directly from their detail page."
                        )
                    }
                } else {
                    items(conversations, key = { it.id }) { c ->
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { vm.openConversation(c) }
                        ) {
                            Text(c.otherPartyName, style = MaterialTheme.typography.titleMedium)
                            Text(c.subject, style = MaterialTheme.typography.labelSmall, color = NexoraTheme.extras.cyan)
                            Spacer(Modifier.height(4.dp))
                            Text(c.lastMessage, style = MaterialTheme.typography.bodySmall, color = NexoraTheme.extras.subtleText, maxLines = 1)
                        }
                    }
                }
            } else {
                if (notifications.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Filled.Notifications,
                            title = "All caught up",
                            subtitle = "Order, payment, account, and business alerts appear here."
                        )
                    }
                } else {
                    items(notifications, key = { it.id }) { n ->
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            borderColor = if (!n.readFlag) NexoraTheme.extras.cyan else MaterialTheme.colorScheme.outline,
                            onClick = { if (!n.readFlag) vm.markNotificationRead(n.id) }
                        ) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(n.title, style = MaterialTheme.typography.titleSmall)
                                StatusPill(n.category, if (n.readFlag) NexoraTheme.extras.subtleText else NexoraTheme.extras.cyan)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(n.body, style = MaterialTheme.typography.bodySmall, color = NexoraTheme.extras.subtleText)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OrdersScreen(
    vm: NexoraViewModel,
    strings: AppStrings,
    currency: SupportedCurrency,
    onBack: () -> Unit,
    onOpenPayments: () -> Unit
) {
    val orders by vm.buyerOrders.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        NexoraTopBar(
            title = strings.orders,
            subtitle = "ORDER TRACKING & TIMELINE",
            onBack = onBack,
            trailing = {
                IconButton(onClick = onOpenPayments, modifier = Modifier.testTag("orders_payments_button")) {
                    Icon(Icons.Filled.CreditCard, contentDescription = "Payment History")
                }
            }
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (orders.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.LocalShipping,
                        title = "No orders placed yet",
                        subtitle = "Orders from Retail, Wholesale, or Services appear here with live status tracking."
                    )
                }
            } else {
                items(orders, key = { it.id }) { ord ->
                    val steps = listOf("PLACED", "CONFIRMED", "SHIPPED", "DELIVERED")
                    val currentIdx = steps.indexOf(ord.status).coerceAtLeast(0)
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            StatusPill("${ord.orderType} • #${ord.id.take(6).uppercase()}", NexoraTheme.extras.cyan)
                            StatusPill(
                                ord.status,
                                when (ord.status) {
                                    "DELIVERED" -> NexoraTheme.extras.emerald
                                    "CANCELLED" -> NexoraTheme.extras.rose
                                    else -> NexoraTheme.extras.amber
                                }
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(ord.itemsSummary, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${ord.shippingAddress} • ${ord.country}",
                            style = MaterialTheme.typography.bodySmall,
                            color = NexoraTheme.extras.subtleText
                        )
                        Text(
                            "${ord.paymentMethod} (${ord.paymentMode}) • ${currency.formatFromUsd(ord.totalUsd)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = NexoraTheme.extras.emerald
                        )
                        if (ord.status != "CANCELLED") {
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                steps.forEachIndexed { idx, step ->
                                    val done = idx <= currentIdx
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(
                                            Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(if (done) NexoraTheme.extras.cyan else MaterialTheme.colorScheme.surfaceVariant)
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            step.take(4),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (done) NexoraTheme.extras.cyan else NexoraTheme.extras.subtleText
                                        )
                                    }
                                }
                            }
                        }
                        if (ord.status == "PLACED") {
                            Spacer(Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = { vm.updateOrderStatus(ord.id, "CANCELLED") },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Cancel Order")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PaymentHistoryScreen(
    vm: NexoraViewModel,
    currency: SupportedCurrency,
    onBack: () -> Unit
) {
    val orders by vm.buyerOrders.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        NexoraTopBar(title = "Payment History", subtitle = "TEST MODE TRANSACTION LEDGER", onBack = onBack)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = NexoraTheme.extras.amber.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, NexoraTheme.extras.amber.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Supported gateways: JazzCash, Easypaisa, Pakistani Bank Transfer, Visa, Mastercard, PayPal. All entries below are recorded in TEST_MODE with no real funds moved.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
            if (orders.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.CreditCard,
                        title = "No payment records yet",
                        subtitle = "Checkout in test mode to log transactions across PK and global gateways."
                    )
                }
            } else {
                items(orders, key = { it.id }) { o ->
                    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(o.paymentMethod, style = MaterialTheme.typography.titleSmall)
                                Text("Ref #${o.id.take(8).uppercase()} • ${o.currency}", style = MaterialTheme.typography.labelSmall, color = NexoraTheme.extras.subtleText)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(currency.formatFromUsd(o.totalUsd), style = MaterialTheme.typography.titleMedium, color = NexoraTheme.extras.cyan)
                                StatusPill("TEST_MODE", NexoraTheme.extras.amber)
                            }
                        }
                    }
                }
            }
        }
    }
}

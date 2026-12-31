package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.GlobalMarkets
import com.example.core.SampleCatalog
import com.example.core.SupportedCurrency
import com.example.model.NexoraScreen
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientButton
import com.example.ui.components.NexoraImage
import com.example.ui.components.NexoraTopBar
import com.example.ui.components.StatusPill
import com.example.ui.theme.NexoraTheme
import com.example.viewmodel.NexoraViewModel

@Composable
fun SellerDashboardScreen(
    vm: NexoraViewModel,
    currency: SupportedCurrency,
    onBack: () -> Unit
) {
    val myProducts by vm.sellerProducts.collectAsStateWithLifecycle()
    val myServices by vm.sellerServices.collectAsStateWithLifecycle()
    val sellerOrders by vm.sellerOrders.collectAsStateWithLifecycle()
    val sellerRfqs by vm.sellerRfqs.collectAsStateWithLifecycle()

    var tab by remember { mutableIntStateOf(0) }
    var showCreateProduct by remember { mutableStateOf(false) }
    var showCreateService by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        NexoraTopBar(
            title = "Seller Dashboard",
            subtitle = "STORE, B2B & SERVICES STUDIO",
            onBack = onBack
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GradientButton(
                text = "New Product",
                icon = Icons.Filled.Add,
                onClick = { showCreateProduct = true },
                modifier = Modifier.weight(1f).height(46.dp),
                testTag = "seller_new_product_button"
            )
            OutlinedButton(
                onClick = { showCreateService = true },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f).height(46.dp).testTag("seller_new_service_button")
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("New Service")
            }
        }

        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Products (${myProducts.size})") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Services (${myServices.size})") })
            Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("Orders (${sellerOrders.size})") })
            Tab(selected = tab == 3, onClick = { tab = 3 }, text = { Text("RFQs (${sellerRfqs.size})") })
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (tab) {
                0 -> {
                    if (myProducts.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Filled.Inventory2,
                                title = "Launch your first product",
                                subtitle = "List retail or wholesale export products directly to Nexora Cloud.",
                                actionLabel = "Create Product",
                                onAction = { showCreateProduct = true }
                            )
                        }
                    } else {
                        items(myProducts, key = { it.id }) { p ->
                            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    NexoraImage(p.imageKey, p.title, Modifier.size(64.dp).clip(RoundedCornerShape(10.dp)))
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(p.title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                        Text(
                                            "${currency.formatFromUsd(p.priceUsd)} • Stock: ${p.stock}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = NexoraTheme.extras.subtleText
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        StatusPill(
                                            p.approvalStatus,
                                            when (p.approvalStatus) {
                                                "APPROVED" -> NexoraTheme.extras.emerald
                                                "REJECTED" -> NexoraTheme.extras.rose
                                                else -> NexoraTheme.extras.amber
                                            }
                                        )
                                    }
                                    IconButton(onClick = { vm.deleteProduct(p.id) }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete", tint = NexoraTheme.extras.rose)
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    if (myServices.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Filled.Inventory2,
                                title = "Offer a professional service",
                                subtitle = "Sell web development, marketing, export consulting, or design worldwide.",
                                actionLabel = "Create Service",
                                onAction = { showCreateService = true }
                            )
                        }
                    } else {
                        items(myServices, key = { it.id }) { s ->
                            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column(Modifier.weight(1f)) {
                                        Text(s.title, style = MaterialTheme.typography.titleSmall)
                                        Text("${currency.formatFromUsd(s.priceUsd)} • ${s.deliveryDays}d", style = MaterialTheme.typography.bodySmall, color = NexoraTheme.extras.subtleText)
                                    }
                                    StatusPill(
                                        s.approvalStatus,
                                        if (s.approvalStatus == "APPROVED") NexoraTheme.extras.emerald else NexoraTheme.extras.amber
                                    )
                                }
                            }
                        }
                    }
                }
                2 -> {
                    if (sellerOrders.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Filled.ShoppingBag,
                                title = "No incoming seller orders yet",
                                subtitle = "Orders placed against your listings will appear here for fulfillment."
                            )
                        }
                    } else {
                        items(sellerOrders, key = { it.id }) { ord ->
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(ord.itemsSummary, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                    StatusPill(ord.status, NexoraTheme.extras.cyan)
                                }
                                Text("Buyer: ${ord.buyerName} • ${currency.formatFromUsd(ord.totalUsd)}", style = MaterialTheme.typography.bodySmall)
                                if (ord.status !in listOf("DELIVERED", "CANCELLED")) {
                                    Spacer(Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        val nextStatus = when (ord.status) {
                                            "PLACED" -> "CONFIRMED"
                                            "CONFIRMED" -> "SHIPPED"
                                            else -> "DELIVERED"
                                        }
                                        Button(onClick = { vm.updateOrderStatus(ord.id, nextStatus) }) {
                                            Text("Mark $nextStatus")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                3 -> {
                    if (sellerRfqs.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Filled.Inventory2,
                                title = "No incoming RFQs",
                                subtitle = "Bulk buyers requesting quotes on your wholesale products appear here."
                            )
                        }
                    } else {
                        items(sellerRfqs, key = { it.id }) { rfq ->
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Text(rfq.productTitle, style = MaterialTheme.typography.titleSmall)
                                Text("Buyer: ${rfq.buyerName} • Qty ${rfq.quantity} • Target ${currency.formatFromUsd(rfq.targetPriceUsd)}", style = MaterialTheme.typography.bodySmall)
                                if (rfq.status == "REQUESTED") {
                                    Spacer(Modifier.height(8.dp))
                                    Button(onClick = { vm.quoteRfq(rfq.id, rfq.targetPriceUsd, "Ready to ship within 7 days.") }) {
                                        Text("Send Quote (${currency.formatFromUsd(rfq.targetPriceUsd)}/u)")
                                    }
                                } else {
                                    StatusPill(rfq.status, NexoraTheme.extras.emerald)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateProduct) {
        CreateProductDialog(
            onDismiss = { showCreateProduct = false },
            onCreate = { title, desc, cat, price, whPrice, moq, disc, stock, whEnabled, origin ->
                vm.createProductListing(
                    title = title,
                    description = desc,
                    category = cat,
                    priceUsd = price,
                    wholesalePriceUsd = whPrice,
                    moq = moq,
                    discountPercent = disc,
                    stock = stock,
                    wholesaleEnabled = whEnabled,
                    imageKey = if (whEnabled) "wholesale_logistics" else "product_tech",
                    originCountry = origin
                ) { showCreateProduct = false }
            }
        )
    }

    if (showCreateService) {
        CreateServiceDialog(
            onDismiss = { showCreateService = false },
            onCreate = { title, desc, cat, price, days ->
                vm.createServiceListing(title, desc, cat, price, days) {
                    showCreateService = false
                }
            }
        )
    }
}

@Composable
fun BuyerDashboardScreen(
    vm: NexoraViewModel,
    currency: SupportedCurrency,
    onBack: () -> Unit,
    onNavigate: (NexoraScreen) -> Unit
) {
    val orders by vm.buyerOrders.collectAsStateWithLifecycle()
    val wishlist by vm.wishlist.collectAsStateWithLifecycle()
    val rfqs by vm.buyerRfqs.collectAsStateWithLifecycle()
    val totalSpent = orders.sumOf { it.totalUsd }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        NexoraTopBar(title = "Buyer Dashboard", subtitle = "ORDERS, WISHLIST & RFQs", onBack = onBack)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Total Activity (Test Mode)", style = MaterialTheme.typography.labelMedium, color = NexoraTheme.extras.subtleText)
                    Text(currency.formatFromUsd(totalSpent), style = MaterialTheme.typography.displayMedium, color = NexoraTheme.extras.cyan)
                    Spacer(Modifier.height(6.dp))
                    Text("${orders.size} Orders • ${wishlist.size} Saved • ${rfqs.size} RFQs", style = MaterialTheme.typography.bodySmall)
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GradientButton("My Orders", onClick = { onNavigate(NexoraScreen.ORDERS) }, modifier = Modifier.weight(1f).height(46.dp))
                    OutlinedButton(onClick = { onNavigate(NexoraScreen.WHOLESALE) }, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f).height(46.dp)) {
                        Text("My RFQs")
                    }
                }
            }

            item {
                Text("Saved Wishlist (${wishlist.size})", style = MaterialTheme.typography.titleLarge)
            }

            if (wishlist.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.Favorite,
                        title = "No saved items yet",
                        subtitle = "Tap the heart icon on any product to build your buying wishlist.",
                        actionLabel = "Shop Now",
                        onAction = { onNavigate(NexoraScreen.MARKETPLACE) }
                    )
                }
            } else {
                items(wishlist, key = { it.id }) { item ->
                    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            NexoraImage(item.imageKey, item.title, Modifier.size(56.dp).clip(RoundedCornerShape(10.dp)))
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(item.title, style = MaterialTheme.typography.titleSmall)
                                Text(currency.formatFromUsd(item.priceUsd), style = MaterialTheme.typography.bodySmall, color = NexoraTheme.extras.cyan)
                            }
                            IconButton(
                                onClick = { vm.toggleWishlist(item.itemId, item.itemType, item.title, item.priceUsd, item.imageKey) }
                            ) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove", tint = NexoraTheme.extras.rose)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateProductDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String, Double, Double, Long, Long, Long, Boolean, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var cat by remember { mutableStateOf("Electronics") }
    var price by remember { mutableStateOf("49.00") }
    var whPrice by remember { mutableStateOf("32.00") }
    var moq by remember { mutableStateOf("20") }
    var stock by remember { mutableStateOf("100") }
    var whEnabled by remember { mutableStateOf(true) }
    var origin by remember { mutableStateOf(GlobalMarkets.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Product Listing") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.height(320.dp)) {
                item {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Product Title") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, maxLines = 3)
                    OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Retail Price (USD)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                    OutlinedTextField(value = stock, onValueChange = { stock = it }, label = { Text("Stock Quantity") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = whEnabled, onCheckedChange = { whEnabled = it })
                        Text("Enable Wholesale B2B Pricing")
                    }
                    if (whEnabled) {
                        OutlinedTextField(value = whPrice, onValueChange = { whPrice = it }, label = { Text("Wholesale Unit Price (USD)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                        OutlinedTextField(value = moq, onValueChange = { moq = it }, label = { Text("MOQ") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                    }
                    Text("Category", style = MaterialTheme.typography.labelSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SampleCatalog.productCategories.drop(1).take(3).forEach { c ->
                            FilterChip(selected = cat == c, onClick = { cat = c }, label = { Text(c) })
                        }
                    }
                    Text("Origin", style = MaterialTheme.typography.labelSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Pakistan", "United Arab Emirates", "United Kingdom").forEach { c ->
                            FilterChip(selected = origin == c, onClick = { origin = c }, label = { Text(c.take(10)) })
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.trim().length >= 2) {
                        onCreate(
                            title, desc, cat,
                            price.toDoubleOrNull() ?: 49.0,
                            whPrice.toDoubleOrNull() ?: 32.0,
                            moq.toLongOrNull() ?: 20L,
                            0L,
                            stock.toLongOrNull() ?: 100L,
                            whEnabled, origin
                        )
                    }
                },
                modifier = Modifier.testTag("create_product_confirm_button")
            ) { Text("Publish") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun CreateServiceDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String, Double, Long) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var cat by remember { mutableStateOf("Development") }
    var price by remember { mutableStateOf("199.00") }
    var days by remember { mutableStateOf("5") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Service Listing") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Service Title") }, singleLine = true)
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description & Deliverables") }, maxLines = 3)
                OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Price (USD)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                OutlinedTextField(value = days, onValueChange = { days = it }, label = { Text("Delivery Days") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SampleCatalog.serviceCategories.drop(1).take(3).forEach { c ->
                        FilterChip(selected = cat == c, onClick = { cat = c }, label = { Text(c) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.trim().length >= 2) {
                        onCreate(title, desc, cat, price.toDoubleOrNull() ?: 199.0, days.toLongOrNull() ?: 5L)
                    }
                },
                modifier = Modifier.testTag("create_service_confirm_button")
            ) { Text("Publish") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

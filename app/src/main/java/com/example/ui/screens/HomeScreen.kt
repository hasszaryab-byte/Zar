package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DesignServices
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Workspaces
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.AppStrings
import com.example.core.SupportedCurrency
import com.example.model.NexoraScreen
import com.example.model.Product
import com.example.model.ServiceListing
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientButton
import com.example.ui.components.NexoraImage
import com.example.ui.components.StatusPill
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NavyVoid
import com.example.ui.theme.NexoraTheme
import com.example.viewmodel.NexoraViewModel

@Composable
fun HomeScreen(
    vm: NexoraViewModel,
    strings: AppStrings,
    currency: SupportedCurrency,
    onNavigate: (NexoraScreen) -> Unit,
    onOpenProduct: (Product) -> Unit,
    onOpenService: (ServiceListing) -> Unit
) {
    val products by vm.marketplaceProducts.collectAsStateWithLifecycle()
    val services by vm.marketplaceServices.collectAsStateWithLifecycle()
    val cart by vm.cart.collectAsStateWithLifecycle()
    val notifications by vm.notifications.collectAsStateWithLifecycle()
    val settings by vm.platformSettings.collectAsStateWithLifecycle()
    val unreadCount = notifications.count { !it.readFlag }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Top Brand Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${strings.welcomeBack},",
                        style = MaterialTheme.typography.bodySmall,
                        color = NexoraTheme.extras.subtleText
                    )
                    Text(
                        text = vm.currentUserDisplayName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Unread notifications
                Box(contentAlignment = Alignment.TopEnd) {
                    IconButton(
                        onClick = { onNavigate(NexoraScreen.MESSAGES) },
                        modifier = Modifier.testTag("home_notifications_button")
                    ) {
                        Icon(
                            Icons.Filled.Notifications,
                            contentDescription = "Notifications",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    if (unreadCount > 0) {
                        Box(
                            modifier = Modifier
                                .padding(top = 8.dp, end = 8.dp)
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(NexoraTheme.extras.rose)
                        )
                    }
                }

                // Cart Icon
                Box(contentAlignment = Alignment.TopEnd) {
                    IconButton(
                        onClick = { onNavigate(NexoraScreen.CART) },
                        modifier = Modifier.testTag("home_cart_button")
                    ) {
                        Icon(
                            Icons.Filled.ShoppingCart,
                            contentDescription = "Shopping Cart",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    if (cart.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .padding(top = 6.dp, end = 6.dp)
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(NexoraTheme.extras.cyan),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = cart.sumOf { it.quantity }.takeIf { it < 10 }?.toString() ?: "9+",
                                style = MaterialTheme.typography.labelSmall,
                                color = NavyVoid
                            )
                        }
                    }
                }
            }
        }

        // Announcement Banner
        if (settings.announcement.isNotBlank()) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = NexoraTheme.extras.cyan.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, NexoraTheme.extras.cyan.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = NexoraTheme.extras.cyan, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            settings.announcement,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Hero Banner Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(22.dp))
                    .clickable { onNavigate(NexoraScreen.AI_ASSISTANT) }
                    .testTag("home_hero_card")
            ) {
                NexoraImage(
                    imageKey = "hero_ecosystem",
                    contentDescription = "Nexora Global Ecosystem",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(NexoraTheme.extras.heroOverlay)
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    StatusPill(text = "NEXORA GLOBAL • LIVE", color = NexoraTheme.extras.cyan)
                    Column(modifier = Modifier.fillMaxWidth(0.75f)) {
                        Text(
                            text = "Launch Global Trade\nwith Nexora AI",
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Retail • B2B Wholesale • Pro Services • ${currency.code}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFCBD5E1)
                        )
                        Spacer(Modifier.height(10.dp))
                        GradientButton(
                            text = "Ask AI Strategist",
                            icon = Icons.Filled.AutoAwesome,
                            onClick = { onNavigate(NexoraScreen.AI_ASSISTANT) },
                            testTag = "home_ask_ai_button",
                            modifier = Modifier.height(44.dp)
                        )
                    }
                }
            }
        }

        // Quick Currency Switcher Rail
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Currency:",
                    style = MaterialTheme.typography.labelMedium,
                    color = NexoraTheme.extras.subtleText
                )
                SupportedCurrency.entries.forEach { curr ->
                    val active = curr == currency
                    Surface(
                        onClick = { vm.setCurrency(curr.code) },
                        shape = RoundedCornerShape(50),
                        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier.testTag("currency_chip_${curr.code.lowercase()}")
                    ) {
                        Text(
                            text = "${curr.symbol} ${curr.code}",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        // Ecosystem Command Grid (All modules accessible directly)
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text("Ecosystem Hub", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickHubTile("Marketplace", Icons.Filled.Storefront, ElectricBlue, Modifier.weight(1f)) {
                        onNavigate(NexoraScreen.MARKETPLACE)
                    }
                    QuickHubTile("Wholesale", Icons.Filled.Inventory2, NexoraTheme.extras.cyan, Modifier.weight(1f)) {
                        onNavigate(NexoraScreen.WHOLESALE)
                    }
                    QuickHubTile("Services", Icons.Filled.DesignServices, NexoraTheme.extras.violet, Modifier.weight(1f)) {
                        onNavigate(NexoraScreen.SERVICES)
                    }
                    QuickHubTile("Seller Hub", Icons.Filled.Workspaces, NexoraTheme.extras.emerald, Modifier.weight(1f)) {
                        onNavigate(NexoraScreen.SELLER_DASHBOARD)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickHubTile("Buyer Hub", Icons.Filled.ShoppingBag, NexoraTheme.extras.amber, Modifier.weight(1f)) {
                        onNavigate(NexoraScreen.BUYER_DASHBOARD)
                    }
                    QuickHubTile("Orders", Icons.Filled.LocalShipping, ElectricBlue, Modifier.weight(1f)) {
                        onNavigate(NexoraScreen.ORDERS)
                    }
                    QuickHubTile("Messages", Icons.Filled.ChatBubbleOutline, NexoraTheme.extras.cyan, Modifier.weight(1f)) {
                        onNavigate(NexoraScreen.MESSAGES)
                    }
                    if (vm.isAdminUser) {
                        QuickHubTile("Admin", Icons.Filled.AdminPanelSettings, NexoraTheme.extras.rose, Modifier.weight(1f)) {
                            onNavigate(NexoraScreen.ADMIN_DASHBOARD)
                        }
                    } else {
                        QuickHubTile("Analytics", Icons.Filled.Dashboard, NexoraTheme.extras.violet, Modifier.weight(1f)) {
                            onNavigate(NexoraScreen.DASHBOARD)
                        }
                    }
                }
            }
        }

        // Featured Products Horizontal Rail
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Trending Products", style = MaterialTheme.typography.titleLarge)
                Text(
                    "View All",
                    style = MaterialTheme.typography.labelLarge,
                    color = NexoraTheme.extras.cyan,
                    modifier = Modifier
                        .clickable { onNavigate(NexoraScreen.MARKETPLACE) }
                        .padding(8.dp)
                )
            }
            Spacer(Modifier.height(6.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(products.take(6), key = { it.id }) { prod ->
                    GlassCard(
                        modifier = Modifier
                            .width(210.dp)
                            .testTag("home_product_${prod.id}"),
                        onClick = { onOpenProduct(prod) },
                        contentPadding = PaddingValues(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                                .clip(RoundedCornerShape(12.dp))
                        ) {
                            NexoraImage(prod.imageKey, prod.title, Modifier.fillMaxSize())
                            if (prod.discountPercent > 0) {
                                Surface(
                                    color = NexoraTheme.extras.rose,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.padding(8.dp).align(Alignment.TopStart)
                                ) {
                                    Text(
                                        "-${prod.discountPercent}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(prod.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = NexoraTheme.extras.cyan)
                        Text(prod.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                currency.formatFromUsd(prod.priceUsd * (1.0 - prod.discountPercent / 100.0)),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Star, contentDescription = null, tint = NexoraTheme.extras.amber, modifier = Modifier.size(14.dp))
                                Text("${prod.rating}", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }

        // Wholesale Spotlight Banner
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                onClick = { onNavigate(NexoraScreen.WHOLESALE) },
                borderColor = NexoraTheme.extras.violet.copy(alpha = 0.6f),
                contentPadding = PaddingValues(0.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NexoraImage(
                        imageKey = "wholesale_logistics",
                        contentDescription = "B2B Wholesale Logistics",
                        modifier = Modifier
                            .width(126.dp)
                            .height(106.dp)
                    )
                    Column(modifier = Modifier.padding(14.dp).weight(1f)) {
                        StatusPill("B2B EXPORT HUB", NexoraTheme.extras.violet)
                        Spacer(Modifier.height(6.dp))
                        Text("Wholesale & Bulk Orders", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Direct factory MOQs & RFQ quotations from Pakistan to GCC, UK & US.",
                            style = MaterialTheme.typography.bodySmall,
                            color = NexoraTheme.extras.subtleText,
                            maxLines = 2
                        )
                    }
                }
            }
        }

        // Top Services Rail
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Professional Services", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Explore",
                    style = MaterialTheme.typography.labelLarge,
                    color = NexoraTheme.extras.violet,
                    modifier = Modifier
                        .clickable { onNavigate(NexoraScreen.SERVICES) }
                        .padding(8.dp)
                )
            }
            Spacer(Modifier.height(6.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(services, key = { it.id }) { svc ->
                    GlassCard(
                        modifier = Modifier.width(230.dp),
                        onClick = { onOpenService(svc) },
                        borderColor = NexoraTheme.extras.violet.copy(alpha = 0.45f),
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        NexoraImage(
                            svc.imageKey,
                            svc.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(svc.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = NexoraTheme.extras.violet)
                        Text(svc.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(4.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(currency.formatFromUsd(svc.priceUsd), style = MaterialTheme.typography.titleMedium, color = NexoraTheme.extras.cyan)
                            Text("${svc.deliveryDays}d delivery", style = MaterialTheme.typography.labelSmall, color = NexoraTheme.extras.subtleText)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickHubTile(
    label: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier
            .height(82.dp)
            .testTag("hub_tile_${label.lowercase().replace(" ", "_")}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(accent.copy(alpha = 0.14f), Color.Transparent))
                )
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

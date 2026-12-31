package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.AppStrings
import com.example.core.SampleCatalog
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
fun MarketplaceScreen(
    vm: NexoraViewModel,
    strings: AppStrings,
    currency: SupportedCurrency,
    onOpenCart: () -> Unit,
    onOpenProduct: (Product) -> Unit
) {
    val products by vm.marketplaceProducts.collectAsStateWithLifecycle()
    val wishlist by vm.wishlist.collectAsStateWithLifecycle()
    val cart by vm.cart.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    val filtered = remember(products, searchQuery, selectedCategory) {
        products.filter { p ->
            val matchesCat = selectedCategory == "All" || p.category.equals(selectedCategory, ignoreCase = true)
            val matchesQuery = searchQuery.isBlank() ||
                p.title.contains(searchQuery, ignoreCase = true) ||
                p.description.contains(searchQuery, ignoreCase = true) ||
                p.originCountry.contains(searchQuery, ignoreCase = true)
            matchesCat && matchesQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NexoraTopBar(
            title = "Marketplace",
            subtitle = "GLOBAL E-COMMERCE • ${currency.code}",
            cartCount = cart.sumOf { it.quantity },
            onCartClick = onOpenCart
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text(strings.searchPlaceholder) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("marketplace_search_input")
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SampleCatalog.productCategories.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat) },
                    modifier = Modifier.testTag("market_cat_${cat.lowercase().replace(" ", "_")}")
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.Search,
                        title = "No matching products",
                        subtitle = "Try clearing your search or choosing another category."
                    )
                }
            } else {
                items(filtered, key = { it.id }) { prod ->
                    val saved = wishlist.any { it.itemId == prod.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120) }
                    val discounted = prod.priceUsd * (1.0 - prod.discountPercent / 100.0)
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("market_product_card_${prod.id}"),
                        onClick = { onOpenProduct(prod) },
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clip(RoundedCornerShape(14.dp))
                        ) {
                            NexoraImage(prod.imageKey, prod.title, Modifier.fillMaxSize())
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (prod.discountPercent > 0) {
                                        StatusPill("-${prod.discountPercent}% OFF", NexoraTheme.extras.rose)
                                    }
                                    StatusPill(
                                        if (prod.demoCatalogFlag) "DEMO CATALOG" else "VERIFIED LIVE",
                                        if (prod.demoCatalogFlag) NexoraTheme.extras.cyan else NexoraTheme.extras.emerald
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xAA070E26),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                                ) {
                                    IconButton(
                                        onClick = {
                                            vm.toggleWishlist(prod.id, "PRODUCT", prod.title, discounted, prod.imageKey)
                                        },
                                        modifier = Modifier.testTag("wishlist_btn_${prod.id}")
                                    ) {
                                        Icon(
                                            if (saved) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                            contentDescription = "Wishlist",
                                            tint = if (saved) NexoraTheme.extras.rose else Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${prod.category.uppercase()} • ${prod.originCountry}",
                                style = MaterialTheme.typography.labelSmall,
                                color = NexoraTheme.extras.cyan
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Star, contentDescription = null, tint = NexoraTheme.extras.amber, modifier = Modifier.size(14.dp))
                                Text(" ${prod.rating} (${prod.reviewCount})", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(prod.title, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(prod.sellerName, style = MaterialTheme.typography.bodySmall, color = NexoraTheme.extras.subtleText)
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    currency.formatFromUsd(discounted),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                if (prod.discountPercent > 0) {
                                    Text(
                                        currency.formatFromUsd(prod.priceUsd),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NexoraTheme.extras.subtleText,
                                        textDecoration = TextDecoration.LineThrough
                                    )
                                }
                            }
                            GradientButton(
                                text = "Add to Cart",
                                icon = Icons.Filled.AddShoppingCart,
                                onClick = { vm.addToCart(prod, 1, false) },
                                testTag = "add_cart_${prod.id}",
                                modifier = Modifier.height(44.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

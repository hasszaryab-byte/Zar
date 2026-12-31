package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.AppStrings
import com.example.core.SupportedCurrency
import com.example.model.PaymentMethod
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientButton
import com.example.ui.components.NexoraImage
import com.example.ui.components.NexoraTopBar
import com.example.ui.components.StatusPill
import com.example.ui.theme.NexoraTheme
import com.example.viewmodel.NexoraViewModel

@Composable
fun ProductDetailScreen(
    vm: NexoraViewModel,
    currency: SupportedCurrency,
    onBack: () -> Unit,
    onOpenCart: () -> Unit,
    onOpenMessages: () -> Unit
) {
    val product by vm.selectedProduct.collectAsStateWithLifecycle()
    val reviews by vm.selectedProductReviews.collectAsStateWithLifecycle()
    val cart by vm.cart.collectAsStateWithLifecycle()
    val wishlist by vm.wishlist.collectAsStateWithLifecycle()

    val prod = product
    if (prod == null) {
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            NexoraTopBar(title = "Product Details", onBack = onBack)
            Text("No product selected.", modifier = Modifier.padding(16.dp))
        }
        return
    }

    val safeId = prod.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
    val saved = wishlist.any { it.itemId == safeId }
    val discounted = prod.priceUsd * (1.0 - prod.discountPercent / 100.0)
    var reviewText by remember { mutableStateOf("") }
    var reviewRating by remember { mutableIntStateOf(5) }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        NexoraTopBar(
            title = "Product Details",
            subtitle = prod.category.uppercase(),
            onBack = onBack,
            cartCount = cart.sumOf { it.quantity },
            onCartClick = onOpenCart,
            trailing = {
                IconButton(
                    onClick = { vm.toggleWishlist(prod.id, "PRODUCT", prod.title, discounted, prod.imageKey) }
                ) {
                    Icon(
                        if (saved) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Save to wishlist",
                        tint = if (saved) NexoraTheme.extras.rose else MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                        .clip(RoundedCornerShape(18.dp))
                ) {
                    NexoraImage(prod.imageKey, prod.title, Modifier.fillMaxSize())
                }
            }

            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    StatusPill("ORIGIN: ${prod.originCountry.uppercase()}", NexoraTheme.extras.cyan)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Star, contentDescription = null, tint = NexoraTheme.extras.amber, modifier = Modifier.size(16.dp))
                        Text(" ${prod.rating} (${prod.reviewCount} reviews)", style = MaterialTheme.typography.labelLarge)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(prod.title, style = MaterialTheme.typography.headlineLarge)
                Text("Sold by ${prod.sellerName}", style = MaterialTheme.typography.bodySmall, color = NexoraTheme.extras.subtleText)
                Spacer(Modifier.height(10.dp))
                Text(
                    currency.formatFromUsd(discounted),
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                if (prod.wholesaleEnabled) {
                    Text(
                        "Wholesale available: ${currency.formatFromUsd(prod.wholesalePriceUsd)}/unit (MOQ ${prod.moq})",
                        style = MaterialTheme.typography.bodySmall,
                        color = NexoraTheme.extras.emerald
                    )
                }
            }

            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Description", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(prod.description, style = MaterialTheme.typography.bodyMedium, color = NexoraTheme.extras.subtleText)
                    Spacer(Modifier.height(10.dp))
                    Text("In Stock: ${prod.stock} units", style = MaterialTheme.typography.labelMedium, color = NexoraTheme.extras.cyan)
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GradientButton(
                        text = "Add to Cart",
                        icon = Icons.Filled.AddShoppingCart,
                        onClick = { vm.addToCart(prod, 1, false) },
                        modifier = Modifier.weight(1f),
                        testTag = "detail_add_cart_button"
                    )
                    OutlinedButton(
                        onClick = {
                            vm.startConversationWith(
                                otherUid = prod.sellerId,
                                otherName = prod.sellerName,
                                subject = "Inquiry: ${prod.title}",
                                text = "Hi, I'm interested in ${prod.title}. Is international shipping available?",
                                onOpened = onOpenMessages
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(50.dp)
                    ) {
                        Icon(Icons.Filled.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Message")
                    }
                }
            }

            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Customer Reviews", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(8.dp))
                    if (prod.demoCatalogFlag) {
                        Text(
                            "Publish or open a live Firestore listing to submit real cloud-synced reviews.",
                            style = MaterialTheme.typography.bodySmall,
                            color = NexoraTheme.extras.subtleText
                        )
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            (1..5).forEach { star ->
                                FilterChip(
                                    selected = reviewRating == star,
                                    onClick = { reviewRating = star },
                                    label = { Text("$star★") }
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = reviewText,
                            onValueChange = { reviewText = it },
                            label = { Text("Share your review") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = {
                                if (reviewText.isNotBlank()) {
                                    vm.submitReview(prod.id, reviewRating, reviewText)
                                    reviewText = ""
                                }
                            },
                            modifier = Modifier.testTag("submit_review_button")
                        ) {
                            Text("Post Review")
                        }
                    }
                }
            }

            items(reviews, key = { it.id }) { rev ->
                GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(rev.authorName, style = MaterialTheme.typography.titleSmall)
                        Text("${"★".repeat(rev.rating.toInt().coerceIn(1, 5))}", color = NexoraTheme.extras.amber)
                    }
                    Text(rev.comment, style = MaterialTheme.typography.bodySmall, color = NexoraTheme.extras.subtleText)
                }
            }
        }
    }
}

@Composable
fun ServiceDetailScreen(
    vm: NexoraViewModel,
    strings: AppStrings,
    currency: SupportedCurrency,
    onBack: () -> Unit,
    onBooked: () -> Unit,
    onOpenMessages: () -> Unit
) {
    val service by vm.selectedService.collectAsStateWithLifecycle()
    val svc = service
    if (svc == null) {
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            NexoraTopBar(title = "Service Details", onBack = onBack)
            Text("No service selected.", modifier = Modifier.padding(16.dp))
        }
        return
    }

    var requirements by remember { mutableStateOf("") }
    var selectedPay by remember { mutableStateOf(PaymentMethod.JAZZCASH) }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        NexoraTopBar(title = "Service Details", subtitle = svc.category.uppercase(), onBack = onBack)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                NexoraImage(
                    svc.imageKey,
                    svc.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(16.dp))
                )
            }
            item {
                Text(svc.title, style = MaterialTheme.typography.headlineLarge)
                Text("By ${svc.sellerName} • ${svc.deliveryDays} days delivery", style = MaterialTheme.typography.bodySmall, color = NexoraTheme.extras.cyan)
                Spacer(Modifier.height(8.dp))
                Text(currency.formatFromUsd(svc.priceUsd), style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
                Text(svc.description, style = MaterialTheme.typography.bodyMedium, color = NexoraTheme.extras.subtleText)
            }
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Book This Service", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        color = NexoraTheme.extras.amber.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, NexoraTheme.extras.amber.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            strings.testModeNotice,
                            style = MaterialTheme.typography.labelSmall,
                            color = NexoraTheme.extras.amber,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = requirements,
                        onValueChange = { requirements = it },
                        label = { Text("Project Scope / Requirements") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("Payment Method (Test Mode)", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        PaymentMethod.entries.chunked(2).forEach { pair ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                pair.forEach { method ->
                                    FilterChip(
                                        selected = selectedPay == method,
                                        onClick = { selectedPay = method },
                                        label = { Text(method.label, maxLines = 1) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GradientButton(
                            text = "Book Now (Test)",
                            onClick = {
                                vm.bookService(svc, requirements, selectedPay.code, onBooked)
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "book_service_button"
                        )
                        OutlinedButton(
                            onClick = {
                                vm.startConversationWith(
                                    svc.sellerId,
                                    svc.sellerName,
                                    "Service: ${svc.title}",
                                    "Hello, I would like to discuss booking ${svc.title}.",
                                    onOpened = onOpenMessages
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.height(50.dp)
                        ) {
                            Text("Chat")
                        }
                    }
                }
            }
        }
    }
}

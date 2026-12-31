package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AccountRole(val label: String, val subtitle: String) {
    BUYER("Buyer", "Shop retail, request B2B quotes & book services"),
    SELLER("Seller", "List products, manage orders & grow globally"),
    BUSINESS("Business", "Full wholesale exports, retail & service hub");

    companion object {
        fun safeValueOf(raw: String?): AccountRole =
            entries.firstOrNull { it.name == raw } ?: BUYER
    }
}

enum class PaymentMethod(
    val code: String,
    val label: String,
    val region: String,
    val detail: String
) {
    JAZZCASH("JAZZCASH", "JazzCash", "Pakistan", "Mobile wallet checkout architecture"),
    EASYPAISA("EASYPAISA", "Easypaisa", "Pakistan", "Instant wallet & QR test integration"),
    BANK_TRANSFER_PK("BANK_TRANSFER_PK", "Pakistani Bank Transfer", "Pakistan", "IBFT / Raast reference flow"),
    VISA("VISA", "Visa", "International", "Card gateway test-mode slot"),
    MASTERCARD("MASTERCARD", "Mastercard", "International", "Card gateway test-mode slot"),
    PAYPAL("PAYPAL", "PayPal", "International", "Cross-border checkout test slot")
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val businessName: String = "",
    val role: String = "BUYER",
    val country: String = "Pakistan",
    val currency: String = "PKR",
    val language: String = "en",
    val bio: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Product(
    @DocumentId val id: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "",
    val priceUsd: Double = 0.0,
    val wholesalePriceUsd: Double = 0.0,
    val moq: Long = 10L,
    val discountPercent: Long = 0L,
    val stock: Long = 0L,
    val wholesaleEnabled: Boolean = false,
    val imageKey: String = "product_tech",
    val rating: Double = 0.0,
    val reviewCount: Long = 0L,
    val approvalStatus: String = "PENDING",
    val originCountry: String = "Pakistan",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    val demoCatalogFlag: Boolean = false
)

@Keep
@IgnoreExtraProperties
data class Review(
    @DocumentId val id: String = "",
    val userId: String = "",
    val authorName: String = "",
    val rating: Long = 5L,
    val comment: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ServiceListing(
    @DocumentId val id: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "",
    val priceUsd: Double = 0.0,
    val deliveryDays: Long = 5L,
    val imageKey: String = "ai_services",
    val rating: Double = 0.0,
    val reviewCount: Long = 0L,
    val approvalStatus: String = "PENDING",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    val demoCatalogFlag: Boolean = false
)

@Keep
@IgnoreExtraProperties
data class OrderRecord(
    @DocumentId val id: String = "",
    val buyerId: String = "",
    val buyerName: String = "",
    val sellerId: String = "",
    val orderType: String = "RETAIL",
    val itemsSummary: String = "",
    val itemCount: Long = 1L,
    val totalUsd: Double = 0.0,
    val currency: String = "USD",
    val displayTotal: Double = 0.0,
    val couponCode: String = "",
    val discountUsd: Double = 0.0,
    val shippingAddress: String = "",
    val country: String = "Pakistan",
    val paymentMethod: String = "JAZZCASH",
    val paymentMode: String = "TEST_MODE",
    val status: String = "PLACED",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WholesaleRfq(
    @DocumentId val id: String = "",
    val buyerId: String = "",
    val buyerName: String = "",
    val sellerId: String = "",
    val productTitle: String = "",
    val quantity: Long = 50L,
    val targetPriceUsd: Double = 0.0,
    val quotedPriceUsd: Double = 0.0,
    val notes: String = "",
    val status: String = "REQUESTED",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Conversation(
    @DocumentId val id: String = "",
    val participantUids: List<String> = emptyList(),
    val subject: String = "",
    val lastMessage: String = "",
    val otherPartyName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    val participantUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AiMessage(
    @DocumentId val id: String = "",
    val role: String = "user",
    val text: String = "",
    val topic: String = "General",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WishlistItem(
    @DocumentId val id: String = "",
    val itemId: String = "",
    val itemType: String = "PRODUCT",
    val title: String = "",
    val priceUsd: Double = 0.0,
    val imageKey: String = "product_tech",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "BUSINESS",
    val readFlag: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SupportTicket(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val subject: String = "",
    val message: String = "",
    val status: String = "OPEN",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PlatformSettings(
    @DocumentId val id: String = "",
    val commissionPercent: Double = 5.0,
    val maintenanceMode: Boolean = false,
    val announcement: String = "Welcome to Nexora AI Global Ecosystem — Test mode active for payments.",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class CartItem(
    val product: Product,
    val quantity: Int = 1,
    val wholesaleUnit: Boolean = false
) {
    val unitPriceUsd: Double
        get() = if (wholesaleUnit && product.wholesalePriceUsd > 0.0) {
            product.wholesalePriceUsd
        } else {
            product.priceUsd * (1.0 - product.discountPercent / 100.0)
        }
    val lineTotalUsd: Double get() = unitPriceUsd * quantity
}

sealed interface DataUiState<out T> {
    data object Loading : DataUiState<Nothing>
    data class Success<T>(val data: T) : DataUiState<T>
    data class Error(val message: String) : DataUiState<Nothing>
}

sealed interface AiStreamState {
    data object Idle : AiStreamState
    data object Loading : AiStreamState
    data class Streaming(val text: String) : AiStreamState
    data class Error(val message: String) : AiStreamState
}

enum class NexoraScreen(val route: String) {
    HOME("home"),
    DASHBOARD("dashboard"),
    MARKETPLACE("marketplace"),
    PRODUCT_DETAIL("product_detail"),
    CART("cart"),
    CHECKOUT("checkout"),
    WHOLESALE("wholesale"),
    SERVICES("services"),
    SERVICE_DETAIL("service_detail"),
    SELLER_DASHBOARD("seller_dashboard"),
    BUYER_DASHBOARD("buyer_dashboard"),
    AI_ASSISTANT("ai_assistant"),
    MESSAGES("messages"),
    ORDERS("orders"),
    PAYMENT_HISTORY("payment_history"),
    PROFILE("profile"),
    ADMIN_DASHBOARD("admin_dashboard"),
    SETTINGS("settings"),
    HELP_SUPPORT("help_support"),
    REGISTRATION("registration")
}

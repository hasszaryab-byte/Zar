package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.SampleCatalog
import com.example.core.SupportedCurrency
import com.example.data.BOOTSTRAPPED_ADMIN_EMAIL
import com.example.data.NexoraAiRepository
import com.example.data.NexoraRepository
import com.example.data.PreferencesStore
import com.example.model.AiMessage
import com.example.model.AiStreamState
import com.example.model.AppNotification
import com.example.model.CartItem
import com.example.model.ChatMessage
import com.example.model.Conversation
import com.example.model.OrderRecord
import com.example.model.PlatformSettings
import com.example.model.Product
import com.example.model.Review
import com.example.model.ServiceListing
import com.example.model.SupportTicket
import com.example.model.UserProfile
import com.example.model.WholesaleRfq
import com.example.model.WishlistItem
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NexoraViewModel(
    val currentUserId: String,
    private val repository: NexoraRepository,
    private val aiRepository: NexoraAiRepository,
    private val prefsStore: PreferencesStore
) : ViewModel() {

    val isAdminUser: Boolean
        get() {
            val u = Firebase.auth.currentUser ?: return false
            return u.email.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true) && u.isEmailVerified
        }

    val currentUserDisplayName: String
        get() = profile.value?.displayName?.ifBlank { null }
            ?: Firebase.auth.currentUser?.displayName?.ifBlank { null }
            ?: "Nexora Founder"

    val currentUserEmail: String
        get() = Firebase.auth.currentUser?.email ?: ""

    private fun <T> kotlinx.coroutines.flow.Flow<T>.safeState(initial: T): StateFlow<T> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            _toastMessage.value = firestoreError?.message ?: error.message ?: "Cloud sync warning"
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), initial)

    // Feedback toast / snackbar message
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()
    fun clearToast() { _toastMessage.value = null }
    fun showMessage(msg: String) { _toastMessage.value = msg }

    // Preferences (Dark mode, currency, language, market)
    val prefs = prefsStore.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), com.example.data.LocalPrefs())

    val currency: StateFlow<SupportedCurrency> = prefs.let { flow ->
        kotlinx.coroutines.flow.MutableStateFlow(SupportedCurrency.PKR).also { target ->
            viewModelScope.launch {
                flow.collect { target.value = SupportedCurrency.fromCode(it.currency) }
            }
        }
    }

    fun setDarkMode(enabled: Boolean) { viewModelScope.launch { prefsStore.setDarkMode(enabled) } }
    fun setCurrency(code: String) {
        viewModelScope.launch {
            prefsStore.setCurrency(code)
            _toastMessage.value = "Display currency updated to $code"
        }
    }
    fun setLanguage(lang: String) {
        viewModelScope.launch {
            prefsStore.setLanguage(lang)
            _toastMessage.value = if (lang == "ur") "زبان اردو منتخب کی گئی" else "Language switched to English"
        }
    }
    fun setMarketCountry(country: String) { viewModelScope.launch { prefsStore.setMarketCountry(country) } }

    // User profile
    val profile: StateFlow<UserProfile?> = repository.observeUserProfile(currentUserId).safeState(null)

    // Live Firestore products combined with curated demo catalog
    private val approvedProducts = repository.observeApprovedProducts(currentUserId).safeState(emptyList())
    val sellerProducts: StateFlow<List<Product>> = repository.observeSellerProducts(currentUserId).safeState(emptyList())
    val adminProducts: StateFlow<List<Product>> =
        if (isAdminUser) repository.observeAllProductsForAdmin(currentUserId).safeState(emptyList())
        else MutableStateFlow(emptyList())

    val marketplaceProducts: StateFlow<List<Product>> = combine(
        approvedProducts,
        MutableStateFlow(SampleCatalog.starterProducts)
    ) { live, demo ->
        (live + demo).distinctBy { it.id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SampleCatalog.starterProducts)

    // Live Services combined with starter catalog
    private val approvedServices = repository.observeApprovedServices(currentUserId).safeState(emptyList())
    val sellerServices: StateFlow<List<ServiceListing>> = repository.observeSellerServices(currentUserId).safeState(emptyList())
    val adminServices: StateFlow<List<ServiceListing>> =
        if (isAdminUser) repository.observeAllServicesForAdmin(currentUserId).safeState(emptyList())
        else MutableStateFlow(emptyList())

    val marketplaceServices: StateFlow<List<ServiceListing>> = combine(
        approvedServices,
        MutableStateFlow(SampleCatalog.starterServices)
    ) { live, demo ->
        (live + demo).distinctBy { it.id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SampleCatalog.starterServices)

    // Orders & RFQs
    val buyerOrders: StateFlow<List<OrderRecord>> = repository.observeBuyerOrders(currentUserId).safeState(emptyList())
    val sellerOrders: StateFlow<List<OrderRecord>> = repository.observeSellerOrders(currentUserId).safeState(emptyList())
    val adminOrders: StateFlow<List<OrderRecord>> =
        if (isAdminUser) repository.observeAllOrdersForAdmin(currentUserId).safeState(emptyList())
        else MutableStateFlow(emptyList())

    val buyerRfqs: StateFlow<List<WholesaleRfq>> = repository.observeBuyerRfqs(currentUserId).safeState(emptyList())
    val sellerRfqs: StateFlow<List<WholesaleRfq>> = repository.observeSellerRfqs(currentUserId).safeState(emptyList())

    // Messaging, Wishlist, Notifications, Support
    val conversations: StateFlow<List<Conversation>> = repository.observeConversations(currentUserId).safeState(emptyList())
    val wishlist: StateFlow<List<WishlistItem>> = repository.observeWishlist(currentUserId).safeState(emptyList())
    val notifications: StateFlow<List<AppNotification>> = repository.observeNotifications(currentUserId).safeState(emptyList())
    val supportTickets: StateFlow<List<SupportTicket>> = repository.observeSupportTickets(currentUserId, isAdminUser).safeState(emptyList())
    val platformSettings: StateFlow<PlatformSettings> = repository.observePlatformSettings(currentUserId).safeState(PlatformSettings())
    val adminUsers: StateFlow<List<UserProfile>> =
        if (isAdminUser) repository.observeAllUsersForAdmin(currentUserId).safeState(emptyList())
        else MutableStateFlow(emptyList())

    // Selected detail items
    private val _selectedProduct = MutableStateFlow<Product?>(null)
    val selectedProduct: StateFlow<Product?> = _selectedProduct.asStateFlow()
    private val _selectedProductReviews = MutableStateFlow<List<Review>>(emptyList())
    val selectedProductReviews: StateFlow<List<Review>> = _selectedProductReviews.asStateFlow()

    fun selectProduct(product: Product) {
        _selectedProduct.value = product
        if (!product.demoCatalogFlag && product.id.isNotBlank()) {
            viewModelScope.launch {
                repository.observeProductReviews(currentUserId, product.id)
                    .catch { /* Ignore missing reviews on demo items */ }
                    .collect { _selectedProductReviews.value = it }
            }
        } else {
            _selectedProductReviews.value = emptyList()
        }
    }

    private val _selectedService = MutableStateFlow<ServiceListing?>(null)
    val selectedService: StateFlow<ServiceListing?> = _selectedService.asStateFlow()
    fun selectService(service: ServiceListing) { _selectedService.value = service }

    // Shopping Cart & Coupons
    private val _cart = MutableStateFlow<List<CartItem>>(emptyList())
    val cart: StateFlow<List<CartItem>> = _cart.asStateFlow()

    private val _appliedCoupon = MutableStateFlow("")
    val appliedCoupon: StateFlow<String> = _appliedCoupon.asStateFlow()

    val cartSubtotalUsd: Double get() = _cart.value.sumOf { it.lineTotalUsd }
    val cartDiscountUsd: Double
        get() = when (_appliedCoupon.value.uppercase()) {
            "NEXORA10" -> cartSubtotalUsd * 0.10
            "GLOBAL20" -> cartSubtotalUsd * 0.20
            else -> 0.0
        }
    val cartTotalUsd: Double get() = (cartSubtotalUsd - cartDiscountUsd).coerceAtLeast(0.0)

    fun addToCart(product: Product, qty: Int = 1, wholesaleUnit: Boolean = false) {
        val current = _cart.value.toMutableList()
        val index = current.indexOfFirst { it.product.id == product.id && it.wholesaleUnit == wholesaleUnit }
        if (index >= 0) {
            val existing = current[index]
            current[index] = existing.copy(quantity = existing.quantity + qty)
        } else {
            current.add(CartItem(product = product, quantity = qty, wholesaleUnit = wholesaleUnit))
        }
        _cart.value = current
        _toastMessage.value = "Added ${product.title} to cart"
    }

    fun updateCartQty(productId: String, wholesaleUnit: Boolean, delta: Int) {
        _cart.value = _cart.value.mapNotNull { item ->
            if (item.product.id == productId && item.wholesaleUnit == wholesaleUnit) {
                val next = item.quantity + delta
                if (next <= 0) null else item.copy(quantity = next)
            } else item
        }
    }

    fun removeCartItem(productId: String, wholesaleUnit: Boolean) {
        _cart.value = _cart.value.filterNot { it.product.id == productId && it.wholesaleUnit == wholesaleUnit }
    }

    fun applyCoupon(code: String) {
        val upper = code.trim().uppercase()
        when (upper) {
            "NEXORA10" -> {
                _appliedCoupon.value = upper
                _toastMessage.value = "Coupon NEXORA10 applied (10% off)"
            }
            "GLOBAL20" -> {
                _appliedCoupon.value = upper
                _toastMessage.value = "Coupon GLOBAL20 applied (20% off)"
            }
            else -> _toastMessage.value = "Invalid coupon. Try NEXORA10 or GLOBAL20"
        }
    }

    // Checkout
    fun placeCartOrder(
        shippingAddress: String,
        country: String,
        paymentMethod: String,
        onSuccess: (String) -> Unit
    ) {
        val items = _cart.value
        if (items.isEmpty()) {
            _toastMessage.value = "Your cart is empty"
            return
        }
        val curr = currency.value
        val totalUsd = cartTotalUsd
        val discountUsd = cartDiscountUsd
        val summary = items.joinToString(", ") { "${it.quantity}x ${it.product.title}" }.take(490)
        val firstSeller = items.first().product.sellerId
        val orderType = if (items.any { it.wholesaleUnit }) "WHOLESALE" else "RETAIL"
        val displayTotal = curr.convertFromUsd(totalUsd)

        viewModelScope.launch {
            val result = repository.createOrder(
                buyerName = currentUserDisplayName,
                sellerId = firstSeller,
                orderType = orderType,
                itemsSummary = summary,
                itemCount = items.sumOf { it.quantity }.toLong(),
                totalUsd = totalUsd,
                currency = curr.code,
                displayTotal = displayTotal,
                couponCode = _appliedCoupon.value,
                discountUsd = discountUsd,
                shippingAddress = shippingAddress.ifBlank { "Standard Delivery — $country" },
                country = country,
                paymentMethod = paymentMethod
            )
            result.onSuccess { orderId ->
                _cart.value = emptyList()
                _appliedCoupon.value = ""
                _toastMessage.value = "Order recorded in TEST MODE — no real payment charged."
                onSuccess(orderId)
            }.onFailure { err ->
                _toastMessage.value = err.message ?: "Failed to place order"
            }
        }
    }

    fun bookService(
        service: ServiceListing,
        requirements: String,
        paymentMethod: String,
        onSuccess: () -> Unit
    ) {
        val curr = currency.value
        val displayTotal = curr.convertFromUsd(service.priceUsd)
        viewModelScope.launch {
            val result = repository.createOrder(
                buyerName = currentUserDisplayName,
                sellerId = service.sellerId,
                orderType = "SERVICE",
                itemsSummary = "${service.title} (${service.deliveryDays}d delivery)",
                itemCount = 1L,
                totalUsd = service.priceUsd,
                currency = curr.code,
                displayTotal = displayTotal,
                couponCode = "",
                discountUsd = 0.0,
                shippingAddress = requirements.ifBlank { "Remote digital delivery" }.take(280),
                country = prefs.value.marketCountry,
                paymentMethod = paymentMethod
            )
            result.onSuccess {
                _toastMessage.value = "Service booking placed in TEST MODE!"
                onSuccess()
            }.onFailure {
                _toastMessage.value = it.message ?: "Booking failed"
            }
        }
    }

    // Profile CRUD
    fun saveProfile(
        displayName: String,
        businessName: String,
        role: String,
        country: String,
        currencyCode: String,
        language: String,
        bio: String,
        isNew: Boolean = false,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val res = repository.upsertUserProfile(
                displayName = displayName,
                businessName = businessName,
                role = role,
                country = country,
                currency = currencyCode,
                language = language,
                bio = bio,
                isNew = isNew
            )
            res.onSuccess {
                prefsStore.setCurrency(currencyCode)
                prefsStore.setLanguage(language)
                prefsStore.setMarketCountry(country)
                _toastMessage.value = "Profile saved successfully"
                onComplete()
            }.onFailure {
                _toastMessage.value = it.message ?: "Could not save profile"
            }
        }
    }

    // Product / Service creation (Seller)
    fun createProductListing(
        title: String,
        description: String,
        category: String,
        priceUsd: Double,
        wholesalePriceUsd: Double,
        moq: Long,
        discountPercent: Long,
        stock: Long,
        wholesaleEnabled: Boolean,
        imageKey: String,
        originCountry: String,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            val sellerName = profile.value?.businessName?.ifBlank { null } ?: currentUserDisplayName
            repository.createProduct(
                sellerName, title, description, category, priceUsd, wholesalePriceUsd,
                moq, discountPercent, stock, wholesaleEnabled, imageKey, originCountry
            ).onSuccess {
                _toastMessage.value = if (isAdminUser) "Product published live!" else "Product submitted for admin approval!"
                onDone()
            }.onFailure {
                _toastMessage.value = it.message ?: "Failed to create listing"
            }
        }
    }

    fun createServiceListing(
        title: String,
        description: String,
        category: String,
        priceUsd: Double,
        deliveryDays: Long,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            val sellerName = profile.value?.businessName?.ifBlank { null } ?: currentUserDisplayName
            repository.createService(sellerName, title, description, category, priceUsd, deliveryDays)
                .onSuccess {
                    _toastMessage.value = if (isAdminUser) "Service published live!" else "Service submitted for admin approval!"
                    onDone()
                }.onFailure {
                    _toastMessage.value = it.message ?: "Failed to create service"
                }
        }
    }

    fun deleteProduct(id: String) {
        viewModelScope.launch {
            repository.deleteProduct(id).onSuccess { _toastMessage.value = "Listing deleted" }
        }
    }

    fun submitReview(productId: String, rating: Int, comment: String) {
        viewModelScope.launch {
            repository.submitReview(productId, currentUserDisplayName, rating, comment)
                .onSuccess { _toastMessage.value = "Review published!" }
                .onFailure { _toastMessage.value = it.message ?: "Could not submit review" }
        }
    }

    // Wishlist
    fun toggleWishlist(itemId: String, itemType: String, title: String, priceUsd: Double, imageKey: String) {
        val safeId = itemId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        val exists = wishlist.value.any { it.itemId == safeId }
        viewModelScope.launch {
            repository.toggleWishlist(itemId, itemType, title, priceUsd, imageKey, exists)
                .onSuccess { _toastMessage.value = if (exists) "Removed from wishlist" else "Saved to wishlist" }
        }
    }

    fun isWishlisted(itemId: String): Boolean {
        val safeId = itemId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        return wishlist.value.any { it.itemId == safeId }
    }

    // RFQs
    fun submitRfq(product: Product, qty: Long, targetPriceUsd: Double, notes: String, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.createRfq(
                buyerName = currentUserDisplayName,
                sellerId = product.sellerId,
                productTitle = product.title,
                quantity = qty,
                targetPriceUsd = targetPriceUsd,
                notes = notes
            ).onSuccess {
                _toastMessage.value = "Quotation request sent!"
                onDone()
            }.onFailure {
                _toastMessage.value = it.message ?: "RFQ failed"
            }
        }
    }

    fun quoteRfq(rfqId: String, quotedPriceUsd: Double, notes: String) {
        viewModelScope.launch {
            repository.quoteRfq(rfqId, quotedPriceUsd, notes)
                .onSuccess { _toastMessage.value = "Quotation sent to buyer!" }
        }
    }

    fun respondRfq(rfqId: String, accept: Boolean) {
        viewModelScope.launch {
            repository.respondRfq(rfqId, accept)
                .onSuccess { _toastMessage.value = if (accept) "Quote accepted" else "Quote declined" }
        }
    }

    // Orders & Notifications
    fun updateOrderStatus(orderId: String, newStatus: String) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, newStatus)
                .onSuccess { _toastMessage.value = "Order updated to $newStatus" }
                .onFailure { _toastMessage.value = it.message ?: "Status update failed" }
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch { repository.markNotificationRead(id) }
    }

    // Messaging
    private val _activeConversation = MutableStateFlow<Conversation?>(null)
    val activeConversation: StateFlow<Conversation?> = _activeConversation.asStateFlow()
    private val _activeMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val activeMessages: StateFlow<List<ChatMessage>> = _activeMessages.asStateFlow()

    fun openConversation(conv: Conversation) {
        _activeConversation.value = conv
        viewModelScope.launch {
            repository.observeMessages(currentUserId, conv.id)
                .catch { /* Handled safely */ }
                .collect { _activeMessages.value = it }
        }
    }

    fun closeConversation() {
        _activeConversation.value = null
        _activeMessages.value = emptyList()
    }

    fun startConversationWith(otherUid: String, otherName: String, subject: String, text: String, onOpened: () -> Unit = {}) {
        viewModelScope.launch {
            repository.startOrSendConversation(otherUid, otherName, subject, text, currentUserDisplayName)
                .onSuccess {
                    _toastMessage.value = "Message sent to $otherName"
                    onOpened()
                }.onFailure {
                    _toastMessage.value = it.message ?: "Failed to start chat"
                }
        }
    }

    fun sendChatMessage(text: String) {
        val conv = _activeConversation.value ?: return
        viewModelScope.launch {
            repository.sendMessage(conv.id, conv.participantUids, currentUserDisplayName, text)
        }
    }

    // Support
    fun submitSupportTicket(subject: String, message: String, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.submitSupportTicket(currentUserDisplayName, subject, message)
                .onSuccess {
                    _toastMessage.value = "Support ticket submitted"
                    onDone()
                }.onFailure {
                    _toastMessage.value = it.message ?: "Ticket failed"
                }
        }
    }

    fun updateTicketStatus(ticketId: String, status: String) {
        viewModelScope.launch { repository.updateTicketStatus(ticketId, status) }
    }

    // Admin actions
    fun approveProduct(productId: String, approve: Boolean) {
        viewModelScope.launch {
            repository.updateProductApproval(productId, if (approve) "APPROVED" else "REJECTED")
                .onSuccess { _toastMessage.value = if (approve) "Product approved" else "Product rejected" }
        }
    }

    fun approveService(serviceId: String, approve: Boolean) {
        viewModelScope.launch {
            repository.updateServiceApproval(serviceId, if (approve) "APPROVED" else "REJECTED")
                .onSuccess { _toastMessage.value = if (approve) "Service approved" else "Service rejected" }
        }
    }

    fun savePlatformSettings(commission: Double, maintenance: Boolean, announcement: String) {
        viewModelScope.launch {
            repository.updatePlatformSettings(commission, maintenance, announcement)
                .onSuccess { _toastMessage.value = "Platform settings updated" }
                .onFailure { _toastMessage.value = it.message ?: "Settings update failed" }
        }
    }

    // --- AI Business Assistant ---
    val aiHistory: StateFlow<List<AiMessage>> = repository.observeAiHistory(currentUserId).safeState(emptyList())
    private val _aiStreamState = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val aiStreamState: StateFlow<AiStreamState> = _aiStreamState.asStateFlow()

    fun askAi(prompt: String, topic: String = "Business Strategy") {
        val trimmed = prompt.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            _aiStreamState.value = AiStreamState.Loading
            val priorHistory = aiHistory.value
            repository.saveAiMessage("user", trimmed, topic)
            try {
                val reply = aiRepository.streamChatReply(
                    history = priorHistory,
                    userPrompt = trimmed,
                    onChunk = { partial ->
                        _aiStreamState.value = AiStreamState.Streaming(partial)
                    }
                )
                if (reply.isNotBlank()) {
                    repository.saveAiMessage("model", reply, topic)
                    _aiStreamState.value = AiStreamState.Idle
                } else {
                    _aiStreamState.value = AiStreamState.Error("Nexora AI returned an empty response. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                _aiStreamState.value = AiStreamState.Error("AI request timed out. Please try a shorter prompt.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _aiStreamState.value = AiStreamState.Error(e.localizedMessage ?: "AI request failed. Check App Check / network.")
            }
        }
    }

    fun clearAiConversation() {
        viewModelScope.launch {
            repository.clearAiHistory().onSuccess {
                _aiStreamState.value = AiStreamState.Idle
                _toastMessage.value = "AI conversation cleared"
            }
        }
    }
}

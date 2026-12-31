package com.example.data

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.model.AiMessage
import com.example.model.AppNotification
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
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class NexoraRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google before accessing Nexora Cloud.")

    private fun isCurrentUserAdmin(): Boolean {
        val u = auth.currentUser ?: return false
        return u.email.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true) && u.isEmailVerified
    }

    private fun <T> Flow<T>.logAndRethrow(uid: String, op: OperationType, path: String): Flow<T> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val toLog = firestoreError ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(toLog, op, path)
            }
            throw error
        }

    // --- User Profile ---
    fun observeUserProfile(uid: String): Flow<UserProfile?> = flow {
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    else null
                }
                .logAndRethrow(uid, OperationType.GET, path)
        )
    }

    suspend fun upsertUserProfile(
        displayName: String,
        businessName: String,
        role: String,
        country: String,
        currency: String,
        language: String,
        bio: String,
        isNew: Boolean
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            require(displayName.trim().length in 1..80) { "Display name must be 1-80 characters." }
            require(role in listOf("BUYER", "SELLER", "BUSINESS")) { "Invalid role." }
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists() || isNew && !snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to displayName.trim().take(80),
                    "email" to (auth.currentUser?.email ?: "").take(160),
                    "businessName" to businessName.trim().take(100),
                    "role" to role,
                    "country" to country.take(40),
                    "currency" to currency,
                    "language" to language,
                    "bio" to bio.trim().take(300),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val updates = mapOf(
                    "displayName" to displayName.trim().take(80),
                    "email" to (auth.currentUser?.email ?: "").take(160),
                    "businessName" to businessName.trim().take(100),
                    "role" to role,
                    "country" to country.take(40),
                    "currency" to currency,
                    "language" to language,
                    "bio" to bio.trim().take(300),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Products ---
    fun observeApprovedProducts(uid: String): Flow<List<Product>> = flow {
        val path = "products"
        emitAll(
            db.collection(path)
                .whereEqualTo("approvalStatus", "APPROVED")
                .snapshots()
                .map { it.toObjects(Product::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    fun observeSellerProducts(uid: String): Flow<List<Product>> = flow {
        val path = "products"
        emitAll(
            db.collection(path)
                .whereEqualTo("sellerId", uid)
                .snapshots()
                .map { it.toObjects(Product::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    fun observeAllProductsForAdmin(uid: String): Flow<List<Product>> = flow {
        val path = "products"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { it.toObjects(Product::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    suspend fun createProduct(
        sellerName: String,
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
        originCountry: String
    ): Result<Unit> {
        var path = "products"
        return try {
            val uid = requireUserId()
            require(title.trim().length in 2..120) { "Product title must be 2-120 characters." }
            require(priceUsd >= 0.01) { "Price must be positive." }
            val docRef = db.collection("products").document()
            path = docRef.path
            val initialApproval = if (isCurrentUserAdmin()) "APPROVED" else "PENDING"
            val payload = mapOf<String, Any?>(
                "sellerId" to uid,
                "sellerName" to sellerName.trim().ifBlank { "Nexora Seller" }.take(80),
                "title" to title.trim().take(120),
                "description" to description.trim().take(1500),
                "category" to category.take(50),
                "priceUsd" to priceUsd,
                "wholesalePriceUsd" to if (wholesaleEnabled) wholesalePriceUsd.coerceAtLeast(0.0) else null,
                "moq" to if (wholesaleEnabled) moq.coerceIn(1L, 100000L) else null,
                "discountPercent" to discountPercent.coerceIn(0L, 90L),
                "stock" to stock.coerceIn(0L, 1000000L),
                "wholesaleEnabled" to wholesaleEnabled,
                "imageKey" to imageKey.take(60),
                "rating" to 0.0,
                "reviewCount" to 0L,
                "approvalStatus" to initialApproval,
                "originCountry" to originCountry.take(40),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            addNotificationInternal(
                uid,
                "Listing Submitted",
                if (initialApproval == "APPROVED") "\"${title.trim()}\" is now live on the Marketplace."
                else "\"${title.trim()}\" was submitted for admin approval.",
                "BUSINESS"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProductApproval(productId: String, status: String): Result<Unit> {
        val path = "products/$productId"
        return try {
            requireUserId()
            require(status in listOf("PENDING", "APPROVED", "REJECTED")) { "Invalid status." }
            db.document(path).update(
                mapOf("approvalStatus" to status, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteProduct(productId: String): Result<Unit> {
        val path = "products/$productId"
        return try {
            requireUserId()
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Reviews ---
    fun observeProductReviews(uid: String, productId: String): Flow<List<Review>> = flow {
        val path = "products/$productId/reviews"
        emitAll(
            db.collection("products").document(productId).collection("reviews")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { it.toObjects(Review::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    suspend fun submitReview(productId: String, authorName: String, rating: Int, comment: String): Result<Unit> {
        var path = "products/$productId/reviews"
        return try {
            val uid = requireUserId()
            require(comment.isNotBlank()) { "Please enter a review comment." }
            val ref = db.collection("products").document(productId).collection("reviews").document()
            path = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "authorName" to authorName.trim().ifBlank { "Verified Buyer" }.take(80),
                    "rating" to rating.coerceIn(1, 5).toLong(),
                    "comment" to comment.trim().take(500),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- Services ---
    fun observeApprovedServices(uid: String): Flow<List<ServiceListing>> = flow {
        val path = "services"
        emitAll(
            db.collection(path)
                .whereEqualTo("approvalStatus", "APPROVED")
                .snapshots()
                .map { it.toObjects(ServiceListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    fun observeSellerServices(uid: String): Flow<List<ServiceListing>> = flow {
        val path = "services"
        emitAll(
            db.collection(path)
                .whereEqualTo("sellerId", uid)
                .snapshots()
                .map { it.toObjects(ServiceListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    fun observeAllServicesForAdmin(uid: String): Flow<List<ServiceListing>> = flow {
        val path = "services"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { it.toObjects(ServiceListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    suspend fun createService(
        sellerName: String,
        title: String,
        description: String,
        category: String,
        priceUsd: Double,
        deliveryDays: Long
    ): Result<Unit> {
        var path = "services"
        return try {
            val uid = requireUserId()
            require(title.trim().length in 2..120) { "Service title must be 2-120 characters." }
            require(priceUsd >= 1.0) { "Minimum service price is $1." }
            val ref = db.collection("services").document()
            path = ref.path
            val initialApproval = if (isCurrentUserAdmin()) "APPROVED" else "PENDING"
            ref.set(
                mapOf(
                    "sellerId" to uid,
                    "sellerName" to sellerName.trim().ifBlank { "Nexora Pro" }.take(80),
                    "title" to title.trim().take(120),
                    "description" to description.trim().take(1500),
                    "category" to category.take(50),
                    "priceUsd" to priceUsd,
                    "deliveryDays" to deliveryDays.coerceIn(1L, 365L),
                    "imageKey" to "ai_services",
                    "rating" to 0.0,
                    "reviewCount" to 0L,
                    "approvalStatus" to initialApproval,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateServiceApproval(serviceId: String, status: String): Result<Unit> {
        val path = "services/$serviceId"
        return try {
            requireUserId()
            db.document(path).update(
                mapOf("approvalStatus" to status, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Orders ---
    fun observeBuyerOrders(uid: String): Flow<List<OrderRecord>> = flow {
        val path = "orders"
        emitAll(
            db.collection(path)
                .whereEqualTo("buyerId", uid)
                .snapshots()
                .map { list ->
                    list.toObjects(OrderRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    fun observeSellerOrders(uid: String): Flow<List<OrderRecord>> = flow {
        val path = "orders"
        emitAll(
            db.collection(path)
                .whereEqualTo("sellerId", uid)
                .snapshots()
                .map { list ->
                    list.toObjects(OrderRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    fun observeAllOrdersForAdmin(uid: String): Flow<List<OrderRecord>> = flow {
        val path = "orders"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { list ->
                    list.toObjects(OrderRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    suspend fun createOrder(
        buyerName: String,
        sellerId: String,
        orderType: String,
        itemsSummary: String,
        itemCount: Long,
        totalUsd: Double,
        currency: String,
        displayTotal: Double,
        couponCode: String,
        discountUsd: Double,
        shippingAddress: String,
        country: String,
        paymentMethod: String
    ): Result<String> {
        var path = "orders"
        return try {
            val uid = requireUserId()
            val ref = db.collection("orders").document()
            path = ref.path
            val payload = mapOf<String, Any?>(
                "buyerId" to uid,
                "buyerName" to buyerName.trim().ifBlank { "Nexora Buyer" }.take(80),
                "sellerId" to sellerId.ifBlank { "nexora_official_store" }.take(128),
                "orderType" to orderType,
                "itemsSummary" to itemsSummary.trim().take(500),
                "itemCount" to itemCount.coerceIn(1L, 100000L),
                "totalUsd" to totalUsd.coerceAtLeast(0.01),
                "currency" to currency,
                "displayTotal" to displayTotal.coerceAtLeast(0.01),
                "couponCode" to couponCode.trim().take(30).ifBlank { null },
                "discountUsd" to discountUsd.coerceAtLeast(0.0),
                "shippingAddress" to shippingAddress.trim().take(300),
                "country" to country.take(40),
                "paymentMethod" to paymentMethod,
                "paymentMode" to "TEST_MODE",
                "status" to "PLACED",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            ref.set(payload).await()
            addNotificationInternal(
                uid,
                "Order Placed (Test Mode)",
                "Order #${ref.id.take(6).uppercase()} recorded via $paymentMethod (Test Mode — no real charge).",
                "ORDER"
            )
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateOrderStatus(orderId: String, status: String): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            requireUserId()
            db.document(path).update(
                mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Wholesale RFQs ---
    fun observeBuyerRfqs(uid: String): Flow<List<WholesaleRfq>> = flow {
        val path = "rfqs"
        emitAll(
            db.collection(path)
                .whereEqualTo("buyerId", uid)
                .snapshots()
                .map { it.toObjects(WholesaleRfq::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    fun observeSellerRfqs(uid: String): Flow<List<WholesaleRfq>> = flow {
        val path = "rfqs"
        emitAll(
            db.collection(path)
                .whereEqualTo("sellerId", uid)
                .snapshots()
                .map { it.toObjects(WholesaleRfq::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    suspend fun createRfq(
        buyerName: String,
        sellerId: String,
        productTitle: String,
        quantity: Long,
        targetPriceUsd: Double,
        notes: String
    ): Result<Unit> {
        var path = "rfqs"
        return try {
            val uid = requireUserId()
            val ref = db.collection("rfqs").document()
            path = ref.path
            ref.set(
                mapOf(
                    "buyerId" to uid,
                    "buyerName" to buyerName.trim().ifBlank { "Nexora Buyer" }.take(80),
                    "sellerId" to sellerId.ifBlank { "nexora_official_store" }.take(128),
                    "productTitle" to productTitle.trim().take(120),
                    "quantity" to quantity.coerceIn(1L, 1000000L),
                    "targetPriceUsd" to targetPriceUsd.coerceAtLeast(0.01),
                    "notes" to notes.trim().take(600),
                    "status" to "REQUESTED",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            addNotificationInternal(
                uid,
                "Wholesale RFQ Sent",
                "Quotation request sent for $quantity x ${productTitle.trim()}.",
                "BUSINESS"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun quoteRfq(rfqId: String, quotedPriceUsd: Double, notes: String): Result<Unit> {
        val path = "rfqs/$rfqId"
        return try {
            requireUserId()
            db.document(path).update(
                mapOf(
                    "quotedPriceUsd" to quotedPriceUsd.coerceAtLeast(0.01),
                    "notes" to notes.trim().take(600),
                    "status" to "QUOTED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun respondRfq(rfqId: String, accept: Boolean): Result<Unit> {
        val path = "rfqs/$rfqId"
        return try {
            requireUserId()
            db.document(path).update(
                mapOf(
                    "status" to if (accept) "ACCEPTED" else "DECLINED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Messaging ---
    fun observeConversations(uid: String): Flow<List<Conversation>> = flow {
        val path = "conversations"
        emitAll(
            db.collection(path)
                .whereArrayContains("participantUids", uid)
                .snapshots()
                .map { list ->
                    list.toObjects(Conversation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    fun observeMessages(uid: String, convId: String): Flow<List<ChatMessage>> = flow {
        val path = "conversations/$convId/messages"
        emitAll(
            db.collection("conversations").document(convId).collection("messages")
                .whereArrayContains("participantUids", uid)
                .snapshots()
                .map { list ->
                    list.toObjects(ChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    suspend fun startOrSendConversation(
        otherPartyUid: String,
        otherPartyName: String,
        subject: String,
        firstMessage: String,
        senderName: String
    ): Result<String> {
        var path = "conversations"
        return try {
            val uid = requireUserId()
            val participants = listOf(uid, otherPartyUid.ifBlank { "nexora_official_store" })
            val convRef = db.collection("conversations").document()
            path = convRef.path
            convRef.set(
                mapOf(
                    "participantUids" to participants,
                    "subject" to subject.trim().ifBlank { "Business Inquiry" }.take(100),
                    "lastMessage" to firstMessage.trim().take(300),
                    "otherPartyName" to otherPartyName.trim().ifBlank { "Nexora Partner" }.take(80),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            convRef.collection("messages").document().set(
                mapOf(
                    "senderId" to uid,
                    "senderName" to senderName.trim().ifBlank { "Me" }.take(80),
                    "text" to firstMessage.trim().take(1000),
                    "participantUids" to participants,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(convRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendMessage(
        convId: String,
        participants: List<String>,
        senderName: String,
        text: String
    ): Result<Unit> {
        val path = "conversations/$convId/messages"
        return try {
            val uid = requireUserId()
            require(text.isNotBlank()) { "Message cannot be empty." }
            db.collection("conversations").document(convId).collection("messages").document().set(
                mapOf(
                    "senderId" to uid,
                    "senderName" to senderName.trim().ifBlank { "Me" }.take(80),
                    "text" to text.trim().take(1000),
                    "participantUids" to participants,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            db.collection("conversations").document(convId).update(
                mapOf("lastMessage" to text.trim().take(300), "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- AI Messages History ---
    fun observeAiHistory(uid: String): Flow<List<AiMessage>> = flow {
        val path = "users/$uid/ai_messages"
        emitAll(
            db.collection("users").document(uid).collection("ai_messages")
                .snapshots()
                .map { list ->
                    list.toObjects(AiMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    suspend fun saveAiMessage(role: String, text: String, topic: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/ai_messages"
        return try {
            db.collection("users").document(uid).collection("ai_messages").document().set(
                mapOf(
                    "role" to role,
                    "text" to text.trim().take(12000),
                    "topic" to topic.take(60),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun clearAiHistory(): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/ai_messages"
        return try {
            val snaps = db.collection("users").document(uid).collection("ai_messages").get().await()
            val batch = db.batch()
            snaps.documents.forEach { batch.delete(it.reference) }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Wishlist ---
    fun observeWishlist(uid: String): Flow<List<WishlistItem>> = flow {
        val path = "users/$uid/wishlist"
        emitAll(
            db.collection("users").document(uid).collection("wishlist")
                .snapshots()
                .map { it.toObjects(WishlistItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    suspend fun toggleWishlist(
        itemId: String,
        itemType: String,
        title: String,
        priceUsd: Double,
        imageKey: String,
        currentlySaved: Boolean
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeDocId = itemId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        val path = "users/$uid/wishlist/$safeDocId"
        return try {
            val ref = db.document(path)
            if (currentlySaved) {
                ref.delete().await()
            } else {
                ref.set(
                    mapOf(
                        "itemId" to safeDocId,
                        "itemType" to itemType,
                        "title" to title.take(120),
                        "priceUsd" to priceUsd.coerceAtLeast(0.01),
                        "imageKey" to imageKey.take(60),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Notifications ---
    fun observeNotifications(uid: String): Flow<List<AppNotification>> = flow {
        val path = "users/$uid/notifications"
        emitAll(
            db.collection("users").document(uid).collection("notifications")
                .snapshots()
                .map { list ->
                    list.toObjects(AppNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    suspend fun markNotificationRead(notifId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/notifications/$notifId"
        return try {
            db.document(path).update("readFlag", true).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private suspend fun addNotificationInternal(uid: String, title: String, body: String, category: String) {
        try {
            db.collection("users").document(uid).collection("notifications").document().set(
                mapOf(
                    "title" to title.take(120),
                    "body" to body.take(500),
                    "category" to category,
                    "readFlag" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (_: Exception) {
            // Non-fatal notification write
        }
    }

    // --- Support Tickets ---
    fun observeSupportTickets(uid: String, admin: Boolean): Flow<List<SupportTicket>> = flow {
        val path = "support_tickets"
        val query = if (admin) db.collection(path) else db.collection(path).whereEqualTo("userId", uid)
        emitAll(
            query.snapshots()
                .map { list ->
                    list.toObjects(SupportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    suspend fun submitSupportTicket(userName: String, subject: String, message: String): Result<Unit> {
        var path = "support_tickets"
        return try {
            val uid = requireUserId()
            require(subject.trim().length >= 2 && message.trim().length >= 5) {
                "Please enter a subject and detailed message."
            }
            val ref = db.collection("support_tickets").document()
            path = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "userName" to userName.trim().ifBlank { "Nexora Member" }.take(80),
                    "subject" to subject.trim().take(120),
                    "message" to message.trim().take(1500),
                    "status" to "OPEN",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateTicketStatus(ticketId: String, status: String): Result<Unit> {
        val path = "support_tickets/$ticketId"
        return try {
            requireUserId()
            db.document(path).update(
                mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Admin ---
    fun observeAllUsersForAdmin(uid: String): Flow<List<UserProfile>> = flow {
        val path = "users"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { it.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    fun observePlatformSettings(uid: String): Flow<PlatformSettings> = flow {
        val path = "platform_settings/global"
        emitAll(
            db.document(path)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) snap.toObject(PlatformSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: PlatformSettings()
                    else PlatformSettings()
                }
                .logAndRethrow(uid, OperationType.GET, path)
        )
    }

    suspend fun updatePlatformSettings(
        commissionPercent: Double,
        maintenanceMode: Boolean,
        announcement: String
    ): Result<Unit> {
        val path = "platform_settings/global"
        return try {
            requireUserId()
            db.document(path).set(
                mapOf(
                    "commissionPercent" to commissionPercent.coerceIn(0.0, 50.0),
                    "maintenanceMode" to maintenanceMode,
                    "announcement" to announcement.trim().take(300),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}

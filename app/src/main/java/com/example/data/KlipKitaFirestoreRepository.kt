package com.example.data

import android.content.Context
import com.example.R
import com.example.model.CartItem
import com.example.model.ProductItem
import com.example.model.UserProfile
import com.example.model.UserSettings
import com.example.model.VideoPost
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class KlipKitaFirestoreRepository(
    private val db: FirebaseFirestore,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Pengguna harus masuk dengan Google sebelum mengakses Firestore.")
    }

    private fun sanitizeId(raw: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        return cleaned.ifEmpty { "doc_${System.currentTimeMillis()}" }
    }

    fun observeProfile(): Flow<UserProfileDoc?> = flow {
        val uid = requireUserId()
        val docRef = db.collection("users").document(uid)
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(UserProfileDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, docRef.path)
                    }
                    throw error
                }
        )
    }

    fun observeCart(): Flow<List<CartItemDoc>> = flow {
        val uid = requireUserId()
        val colRef = db.collection("users").document(uid).collection("cart")
        emitAll(
            colRef.snapshots()
                .map { snap ->
                    snap.toObjects(CartItemDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, colRef.path)
                    }
                    throw error
                }
        )
    }

    fun observeUserVideos(): Flow<List<UserVideoDoc>> = flow {
        val uid = requireUserId()
        val colRef = db.collection("users").document(uid).collection("videos")
        emitAll(
            colRef.snapshots()
                .map { snap ->
                    snap.toObjects(UserVideoDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, colRef.path)
                    }
                    throw error
                }
        )
    }

    fun observeNotifications(): Flow<List<NotificationDoc>> = flow {
        val uid = requireUserId()
        val colRef = db.collection("users").document(uid).collection("notifications")
        emitAll(
            colRef.snapshots()
                .map { snap ->
                    snap.toObjects(NotificationDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, colRef.path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfileInitialized(
        displayName: String?,
        email: String?,
        defaultProfile: UserProfile,
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = (displayName?.takeIf { it.isNotBlank() } ?: defaultProfile.name).take(80)
                val safeHandle = "@" + safeName.lowercase().replace(Regex("[^a-z0-9]"), "").take(20).ifEmpty { "klipkreator" }
                val payload = mapOf(
                    "userId" to uid,
                    "name" to safeName,
                    "handle" to safeHandle,
                    "bio" to defaultProfile.bio.take(300),
                    "link" to "klipkita.app/$safeHandle".take(200),
                    "email" to email?.take(160),
                    "phone" to defaultProfile.phone.take(40),
                    "userPointsBalance" to 2_500_000L,
                    "followers" to 48_200L,
                    "totalLikes" to 1_200_000L,
                    "liveHours" to 47.5,
                    "giftIdr" to 5_569_600L,
                    "productCommissionIdr" to 1_840_000L,
                    "soldProductsCount" to 342L,
                    "darkTheme" to true,
                    "autoPlay" to defaultProfile.settings.autoPlay,
                    "allowComments" to defaultProfile.settings.allowComments,
                    "notifOrders" to defaultProfile.settings.notifOrders,
                    "privateAccount" to defaultProfile.settings.privateAccount,
                    "language" to defaultProfile.settings.language.take(40),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfileFields(fields: Map<String, Any?>): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val safeUpdates = fields.filterValues { it != null }.toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.update(safeUpdates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateSettings(settings: UserSettings, darkTheme: Boolean): Result<Unit> {
        return updateProfileFields(
            mapOf(
                "darkTheme" to darkTheme,
                "autoPlay" to settings.autoPlay,
                "allowComments" to settings.allowComments,
                "notifOrders" to settings.notifOrders,
                "privateAccount" to settings.privateAccount,
                "language" to settings.language.take(40),
            )
        )
    }

    suspend fun upsertCartItem(product: ProductItem, quantity: Int): Result<Unit> {
        val pid = sanitizeId(product.id)
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/cart/$pid"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("cart").document(pid)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "quantity" to quantity.coerceIn(1, 999).toLong(),
                        "priceIdr" to product.priceIdr.coerceAtLeast(0L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "productId" to pid,
                        "name" to product.name.take(160),
                        "priceIdr" to product.priceIdr.coerceAtLeast(0L),
                        "originalPriceIdr" to product.originalPriceIdr.coerceAtLeast(0L),
                        "discountPercent" to product.discountPercent.coerceIn(0, 99).toLong(),
                        "emoji" to product.emoji.take(16),
                        "sellerHandle" to product.sellerHandle.take(60),
                        "quantity" to quantity.coerceIn(1, 999).toLong(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCartItem(productId: String): Result<Unit> {
        val pid = sanitizeId(productId)
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/cart/$pid"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("cart").document(pid)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordOrderAndClearCart(
        cart: List<CartItem>,
        totalIdr: Long,
        itemCount: Int,
        paymentMethod: String,
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/orders"
        return try {
            val uid = requireUserId()
            val orderRef = db.collection("users").document(uid).collection("orders").document()
            docPath = orderRef.path
            val batch = db.batch()
            batch.set(
                orderRef,
                mapOf(
                    "userId" to uid,
                    "totalIdr" to totalIdr.coerceAtLeast(0L),
                    "itemCount" to itemCount.coerceIn(1, 9999).toLong(),
                    "paymentMethod" to paymentMethod.take(60).ifEmpty { "Google Play" },
                    "status" to "completed",
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            )
            cart.forEach { item ->
                val pid = sanitizeId(item.product.id)
                batch.delete(db.collection("users").document(uid).collection("cart").document(pid))
            }
            val notifRef = db.collection("users").document(uid).collection("notifications").document()
            batch.set(
                notifRef,
                mapOf(
                    "userId" to uid,
                    "title" to "Pesanan Berhasil!",
                    "subtitle" to "$itemCount produk via $paymentMethod".take(300),
                    "emoji" to "🛍️",
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveUserVideo(video: VideoPost): Result<Unit> {
        val vid = sanitizeId(video.id)
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/videos/$vid"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("videos").document(vid)
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "author" to video.author.take(80).ifEmpty { "Kreator" },
                "handle" to video.handle.take(40).ifEmpty { "@klipkreator" },
                "caption" to video.caption.take(500).ifEmpty { "Video KlipKita" },
                "category" to video.category.take(60).ifEmpty { "Produk Video" },
                "audio" to video.audio.take(120),
                "visualEmoji" to video.visualEmoji.take(16),
                "visualTag" to video.visualTag.take(60),
                "likes" to video.likes.coerceAtLeast(0).toLong(),
                "liked" to video.liked,
                "bookmarked" to video.bookmarked,
                "liveFlag" to video.isLive,
                "productName" to (video.product?.name ?: "").take(160),
                "productPriceIdr" to (video.product?.priceIdr ?: 0L).coerceAtLeast(0L),
                "productDiscountPercent" to (video.product?.discountPercent ?: 0).coerceIn(0, 99).toLong(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateUserVideoEngagement(
        videoId: String,
        likes: Long,
        liked: Boolean,
        bookmarked: Boolean,
    ): Result<Unit> {
        val vid = sanitizeId(videoId)
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/videos/$vid"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("videos").document(vid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "likes" to likes.coerceAtLeast(0L),
                    "liked" to liked,
                    "bookmarked" to bookmarked,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveComment(videoId: String, authorHandle: String, text: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/comments"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("comments").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "videoId" to sanitizeId(videoId),
                "authorHandle" to authorHandle.take(40).ifEmpty { "@klipkreator" },
                "text" to text.take(500),
                "createdAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }
}

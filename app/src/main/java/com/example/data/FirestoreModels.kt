package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    val userId: String = "",
    val name: String = "Andi Pratama",
    val handle: String = "@andikreator",
    val bio: String = "Kreator KlipKita • Review Gadget, Kopi & Live Jualan Seru 🇮🇩",
    val link: String = "klipkita.app/@andikreator",
    val email: String? = null,
    val phone: String? = null,
    val userPointsBalance: Long = 2_500_000L,
    val followers: Long = 48_200L,
    val totalLikes: Long = 1_200_000L,
    val liveHours: Double = 47.5,
    val giftIdr: Long = 5_569_600L,
    val productCommissionIdr: Long = 1_840_000L,
    val soldProductsCount: Long = 342L,
    val darkTheme: Boolean = true,
    val autoPlay: Boolean = true,
    val allowComments: Boolean = true,
    val notifOrders: Boolean = true,
    val privateAccount: Boolean = false,
    val language: String = "Bahasa Indonesia",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CartItemDoc(
    @DocumentId val docId: String = "",
    val productId: String = "",
    val name: String = "",
    val priceIdr: Long = 0L,
    val originalPriceIdr: Long = 0L,
    val discountPercent: Long = 0L,
    val emoji: String = "🛍️",
    val sellerHandle: String = "",
    val quantity: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class OrderDoc(
    @DocumentId val docId: String = "",
    val userId: String = "",
    val totalIdr: Long = 0L,
    val itemCount: Long = 1L,
    val paymentMethod: String = "Google Play",
    val status: String = "completed",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class UserVideoDoc(
    @DocumentId val docId: String = "",
    val userId: String = "",
    val author: String = "",
    val handle: String = "",
    val caption: String = "",
    val category: String = "Produk Video",
    val audio: String = "",
    val visualEmoji: String = "🛍️",
    val visualTag: String = "BARU DIUNGGAH",
    val likes: Long = 1L,
    val liked: Boolean = false,
    val bookmarked: Boolean = false,
    val liveFlag: Boolean = false,
    val productName: String = "",
    val productPriceIdr: Long = 0L,
    val productDiscountPercent: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class NotificationDoc(
    @DocumentId val docId: String = "",
    val userId: String = "",
    val title: String = "",
    val subtitle: String = "",
    val emoji: String = "🔔",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SavedCommentDoc(
    @DocumentId val docId: String = "",
    val userId: String = "",
    val videoId: String = "",
    val authorHandle: String = "",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

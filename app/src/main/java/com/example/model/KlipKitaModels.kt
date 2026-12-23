package com.example.model

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

enum class AppScreen {
    FOR_YOU,
    FOLLOWING,
    EXPLORE,
    LIVE_HUB,
    PROFILE,
}

enum class ProfileTab {
    MY_VIDEOS,
    PRODUCTS,
    LIKED,
    SAVED,
    ACCOUNT,
}

enum class FeedFilterMode {
    FOR_YOU,
    FOLLOWING,
    SHOP_VIDEO,
    LIVE_ONLY,
}

@Immutable
data class ProductItem(
    val id: String,
    val name: String,
    val priceIdr: Long,
    val originalPriceIdr: Long,
    val discountPercent: Int,
    val soldCount: Int,
    val stockLeft: Int,
    val rating: Float,
    val emoji: String,
    val category: String,
    val sellerHandle: String,
    val sellerName: String,
    val gradientColors: List<Color>,
    val badge: String = "FLASH SALE",
    val description: String = "",
)

@Immutable
data class CartItem(
    val product: ProductItem,
    val quantity: Int,
)

@Immutable
data class CommentItem(
    val id: String,
    val user: String,
    val text: String,
    val time: String,
    val likes: Int = 0,
)

@Immutable
data class VideoPost(
    val id: String,
    val author: String,
    val handle: String,
    val verified: Boolean,
    val initials: String,
    val avatarColors: List<Color>,
    val caption: String,
    val category: String,
    val subCategory: String? = null,
    val audio: String,
    val gradientColors: List<Color>,
    val likes: Int,
    val liked: Boolean,
    val bookmarked: Boolean,
    val followed: Boolean,
    val isLive: Boolean,
    val liveViewers: Int = 0,
    val isMine: Boolean,
    val comments: List<CommentItem>,
    val visualEmoji: String,
    val visualTag: String,
    val product: ProductItem? = null,
    val liveProducts: List<ProductItem> = emptyList(),
)

@Immutable
data class SuggestedAccount(
    val id: String,
    val name: String,
    val handle: String,
    val initials: String,
    val avatarColors: List<Color>,
    val verified: Boolean,
    val followed: Boolean,
    val specialty: String,
)

@Immutable
data class LiveSeat(
    val index: Int,
    val name: String,
    val role: String,
    val emoji: String,
    val isMuted: Boolean = false,
)

@Immutable
data class LiveChatMessage(
    val id: String,
    val user: String,
    val text: String,
    val isSystem: Boolean = false,
    val isGift: Boolean = false,
    val isOrder: Boolean = false,
)

@Immutable
data class LiveGift(
    val id: Int,
    val icon: String,
    val name: String,
    val pricePoints: Long,
)

@Immutable
data class EarningsState(
    val followers: Int = 48_200,
    val totalLikes: Int = 1_200_000,
    val liveHours: Double = 47.5,
    val giftIdr: Long = 5_569_600L,
    val productCommissionIdr: Long = 1_840_000L,
    val soldProductsCount: Int = 342,
    val followPer16k: Int = 1_000,
    val likePer16k: Int = 20_000,
    val liveHoursPer16k: Double = 5.0,
    val unitRateIdr: Long = 16_000L,
) {
    val followIdr: Long get() = ((followers.toDouble() / followPer16k) * unitRateIdr).toLong()
    val likeIdr: Long get() = ((totalLikes.toDouble() / likePer16k) * unitRateIdr).toLong()
    val liveIdr: Long get() = ((liveHours / liveHoursPer16k) * unitRateIdr).toLong()
    val totalIdr: Long get() = followIdr + likeIdr + liveIdr + giftIdr + productCommissionIdr
}

@Immutable
data class UserSettings(
    val privateAccount: Boolean = false,
    val allowComments: Boolean = true,
    val activityStatus: Boolean = true,
    val notifLikes: Boolean = true,
    val notifComments: Boolean = true,
    val notifFollowers: Boolean = true,
    val notifLive: Boolean = true,
    val notifOrders: Boolean = true,
    val autoPlay: Boolean = true,
    val language: String = "Bahasa Indonesia",
)

@Immutable
data class UserProfile(
    val name: String = "Andi Pratama",
    val handle: String = "@andikreator",
    val bio: String = "Kreator KlipKita • Review Gadget, Kopi & Live Jualan Seru 🇮🇩",
    val link: String = "klipkita.app/@andikreator",
    val email: String = "andi.pratama@klipkita.app",
    val phone: String = "+62 812-3456-7890",
    val settings: UserSettings = UserSettings(),
)

@Immutable
data class NotificationItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val time: String,
    val emoji: String,
)

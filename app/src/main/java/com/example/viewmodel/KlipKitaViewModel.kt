package com.example.viewmodel

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CartItemDoc
import com.example.data.KlipKitaFirestoreRepository
import com.example.data.KlipKitaSampleData
import com.example.data.NotificationDoc
import com.example.data.UserProfileDoc
import com.example.data.UserVideoDoc
import com.example.model.AppScreen
import com.example.model.CartItem
import com.example.model.CommentItem
import com.example.model.EarningsState
import com.example.model.FeedFilterMode
import com.example.model.LiveChatMessage
import com.example.model.LiveGift
import com.example.model.LiveSeat
import com.example.model.NotificationItem
import com.example.model.ProductItem
import com.example.model.ProfileTab
import com.example.model.SuggestedAccount
import com.example.model.UserProfile
import com.example.model.UserSettings
import com.example.model.VideoPost
import com.example.ui.theme.ThemePalettePresets
import com.example.ui.util.formatIdr
import com.example.ui.util.formatPoints
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

@Immutable
data class LiveRoomState(
    val isOpen: Boolean = false,
    val videoId: String? = null,
    val title: String = "LIVE Bersama KlipKita",
    val hostHandle: String = "@andikreator",
    val viewers: Int = 1_240,
    val tapCount: Int = 0,
    val seats: List<LiveSeat> = emptyList(),
    val chatMessages: List<LiveChatMessage> = emptyList(),
    val pinnedProducts: List<ProductItem> = emptyList(),
    val activeProductIndex: Int = 0,
    val giftBannerText: String? = null,
    val giftBannerEmoji: String? = null,
    val showGiftSheet: Boolean = false,
    val showShopSheet: Boolean = false,
)

@Immutable
data class KlipKitaUiState(
    val isDarkTheme: Boolean = true,
    val currentScreen: AppScreen = AppScreen.FOR_YOU,
    val feedFilterMode: FeedFilterMode = FeedFilterMode.FOR_YOU,
    val selectedExploreCategory: String = "Semua",
    val selectedCeramahSub: String = "Semua",
    val selectedProfileTab: ProfileTab = ProfileTab.MY_VIDEOS,
    val searchQuery: String = "",
    val isMuted: Boolean = true,
    val videos: List<VideoPost> = KlipKitaSampleData.initialVideos,
    val products: List<ProductItem> = KlipKitaSampleData.sampleProducts,
    val suggestedAccounts: List<SuggestedAccount> = KlipKitaSampleData.suggestedAccounts,
    val notifications: List<NotificationItem> = KlipKitaSampleData.initialNotifications,
    val cart: List<CartItem> = listOf(
        CartItem(KlipKitaSampleData.sampleProducts[0], 1),
    ),
    val userProfile: UserProfile = UserProfile(),
    val earnings: EarningsState = EarningsState(),
    val userPointsBalance: Long = 2_500_000L,
    val selectedPaymentMethod: String = "Google Play",
    val activeCommentVideoId: String? = null,
    val activeProductDetail: ProductItem? = null,
    val showUploadModal: Boolean = false,
    val showCartSheet: Boolean = false,
    val showTopUpModal: Boolean = false,
    val showNotificationsSheet: Boolean = false,
    val scrollToVideoId: String? = null,
    val liveRoom: LiveRoomState = LiveRoomState(),
    val toastMessage: String? = null,
) {
    val totalCartItems: Int get() = cart.sumOf { it.quantity }
    val cartSubtotalIdr: Long get() = cart.sumOf { it.product.priceIdr * it.quantity }

    val filteredFeedVideos: List<VideoPost>
        get() {
            var list = videos
            list = when (currentScreen) {
                AppScreen.FOLLOWING -> list.filter { it.followed }
                AppScreen.LIVE_HUB -> list.filter { it.isLive }
                else -> when (feedFilterMode) {
                    FeedFilterMode.FOR_YOU -> list
                    FeedFilterMode.FOLLOWING -> list.filter { it.followed }
                    FeedFilterMode.SHOP_VIDEO -> list.filter { it.product != null }
                    FeedFilterMode.LIVE_ONLY -> list.filter { it.isLive }
                }
            }
            if (searchQuery.isNotBlank()) {
                val q = searchQuery.trim().lowercase()
                list = list.filter {
                    it.caption.lowercase().contains(q) ||
                        it.handle.lowercase().contains(q) ||
                        it.author.lowercase().contains(q) ||
                        it.category.lowercase().contains(q) ||
                        (it.product?.name?.lowercase()?.contains(q) == true)
                }
            }
            return list
        }

    val filteredExploreVideos: List<VideoPost>
        get() {
            var list = videos
            if (selectedExploreCategory != "Semua") {
                list = list.filter {
                    if (selectedExploreCategory == "Produk Video") {
                        it.product != null || it.category == "Produk Video"
                    } else {
                        it.category == selectedExploreCategory
                    }
                }
            }
            if (selectedExploreCategory == "Ruang Ceramah" && selectedCeramahSub != "Semua") {
                list = list.filter { it.subCategory == selectedCeramahSub }
            }
            if (searchQuery.isNotBlank()) {
                val q = searchQuery.trim().lowercase()
                list = list.filter {
                    it.caption.lowercase().contains(q) ||
                        it.handle.lowercase().contains(q) ||
                        it.author.lowercase().contains(q) ||
                        (it.product?.name?.lowercase()?.contains(q) == true)
                }
            }
            return list
        }

    val filteredProducts: List<ProductItem>
        get() {
            if (searchQuery.isBlank()) return products
            val q = searchQuery.trim().lowercase()
            return products.filter {
                it.name.lowercase().contains(q) ||
                    it.category.lowercase().contains(q) ||
                    it.sellerHandle.lowercase().contains(q)
            }
        }
}

class KlipKitaViewModel(
    private val repository: KlipKitaFirestoreRepository? = null,
    private val authDisplayName: String? = null,
    private val authEmail: String? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        KlipKitaUiState(
            cart = if (repository != null) emptyList() else listOf(CartItem(KlipKitaSampleData.sampleProducts[0], 1)),
            userProfile = if (authDisplayName != null || authEmail != null) {
                UserProfile(
                    name = authDisplayName?.takeIf { it.isNotBlank() } ?: UserProfile().name,
                    email = authEmail?.takeIf { it.isNotBlank() } ?: UserProfile().email,
                )
            } else {
                UserProfile()
            },
        )
    )
    val uiState: StateFlow<KlipKitaUiState> = _uiState.asStateFlow()

    @Volatile
    private var profileInitialized = false

    init {
        if (repository != null) {
            startFirestoreSync(repository)
        }
    }

    private fun startFirestoreSync(repo: KlipKitaFirestoreRepository) {
        viewModelScope.launch {
            val initResult = repo.ensureUserProfileInitialized(
                displayName = authDisplayName,
                email = authEmail,
                defaultProfile = _uiState.value.userProfile,
            )
            profileInitialized = initResult.isSuccess
            if (initResult.isFailure) {
                _uiState.update { it.copy(toastMessage = "Gagal memuat profil cloud. Periksa koneksi.") }
            }
        }

        viewModelScope.launch {
            repo.observeProfile()
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    _uiState.update {
                        it.copy(toastMessage = "Sinkronisasi profil terkendala: ${firestoreError?.code ?: "Coba lagi"}")
                    }
                }
                .collect { doc ->
                    if (doc != null) {
                        profileInitialized = true
                        applyProfileDoc(doc)
                    }
                }
        }

        viewModelScope.launch {
            repo.observeCart()
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    _uiState.update {
                        it.copy(toastMessage = "Sinkronisasi keranjang terkendala")
                    }
                }
                .collect { docs ->
                    applyCartDocs(docs)
                }
        }

        viewModelScope.launch {
            repo.observeUserVideos()
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    _uiState.update {
                        it.copy(toastMessage = "Sinkronisasi video terkendala")
                    }
                }
                .collect { docs ->
                    applyUserVideoDocs(docs)
                }
        }

        viewModelScope.launch {
            repo.observeNotifications()
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                }
                .collect { docs ->
                    applyNotificationDocs(docs)
                }
        }
    }

    private fun applyProfileDoc(doc: UserProfileDoc) {
        _uiState.update { state ->
            state.copy(
                isDarkTheme = doc.darkTheme,
                userPointsBalance = doc.userPointsBalance.coerceAtLeast(0L),
                userProfile = state.userProfile.copy(
                    name = doc.name.ifBlank { state.userProfile.name },
                    handle = doc.handle.ifBlank { state.userProfile.handle },
                    bio = doc.bio,
                    link = doc.link,
                    email = doc.email?.takeIf { it.isNotBlank() } ?: state.userProfile.email,
                    phone = doc.phone?.takeIf { it.isNotBlank() } ?: state.userProfile.phone,
                    settings = state.userProfile.settings.copy(
                        autoPlay = doc.autoPlay,
                        allowComments = doc.allowComments,
                        notifOrders = doc.notifOrders,
                        privateAccount = doc.privateAccount,
                        language = doc.language.ifBlank { "Bahasa Indonesia" },
                    ),
                ),
                earnings = state.earnings.copy(
                    followers = doc.followers.coerceIn(0L, Int.MAX_VALUE.toLong()).toInt(),
                    totalLikes = doc.totalLikes.coerceIn(0L, Int.MAX_VALUE.toLong()).toInt(),
                    liveHours = doc.liveHours.coerceAtLeast(0.0),
                    giftIdr = doc.giftIdr.coerceAtLeast(0L),
                    productCommissionIdr = doc.productCommissionIdr.coerceAtLeast(0L),
                    soldProductsCount = doc.soldProductsCount.coerceIn(0L, Int.MAX_VALUE.toLong()).toInt(),
                ),
            )
        }
    }

    private fun applyCartDocs(docs: List<CartItemDoc>) {
        _uiState.update { state ->
            val mapped = docs.map { doc ->
                val resolvedId = doc.productId.ifBlank { doc.docId }
                val existingProduct = state.products.find { it.id == resolvedId }
                val product = existingProduct ?: ProductItem(
                    id = resolvedId,
                    name = doc.name.ifBlank { "Produk KlipKita" },
                    priceIdr = doc.priceIdr.coerceAtLeast(0L),
                    originalPriceIdr = doc.originalPriceIdr.coerceAtLeast(doc.priceIdr),
                    discountPercent = doc.discountPercent.coerceIn(0L, 99L).toInt(),
                    soldCount = 0,
                    stockLeft = 99,
                    rating = 5.0f,
                    emoji = doc.emoji.ifBlank { "🛍️" },
                    category = "Produk Video",
                    sellerHandle = doc.sellerHandle,
                    sellerName = doc.sellerHandle.removePrefix("@").ifBlank { "Penjual" },
                    gradientColors = ThemePalettePresets.first().take(2),
                    badge = if (doc.discountPercent > 0) "PROMO ${doc.discountPercent}%" else "CLOUD",
                )
                CartItem(
                    product = product,
                    quantity = doc.quantity.coerceIn(1L, 999L).toInt(),
                )
            }
            state.copy(cart = mapped)
        }
    }

    private fun applyUserVideoDocs(docs: List<UserVideoDoc>) {
        if (docs.isEmpty()) return
        _uiState.update { state ->
            val existingById = state.videos.associateBy { it.id }
            val userVideos = docs
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
                .map { doc ->
                    val vid = doc.docId.ifBlank { "v_cloud_${doc.hashCode()}" }
                    val existing = existingById[vid]
                    val attachedProduct = if (doc.productName.isNotBlank()) {
                        val prodId = existing?.product?.id ?: "p_$vid"
                        val price = doc.productPriceIdr.coerceAtLeast(0L)
                        val discount = doc.productDiscountPercent.coerceIn(0L, 90L).toInt()
                        val original = if (discount > 0 && discount < 100) (price * 100L) / (100L - discount) else price
                        existing?.product ?: ProductItem(
                            id = prodId,
                            name = doc.productName,
                            priceIdr = price,
                            originalPriceIdr = original,
                            discountPercent = discount,
                            soldCount = 0,
                            stockLeft = 50,
                            rating = 5.0f,
                            emoji = doc.visualEmoji.ifBlank { "🛍️" },
                            category = doc.category,
                            sellerHandle = doc.handle,
                            sellerName = doc.author,
                            gradientColors = ThemePalettePresets.first().take(2),
                            badge = if (discount > 0) "PROMO $discount%" else "BARU",
                            description = doc.caption,
                        )
                    } else null
                    VideoPost(
                        id = vid,
                        author = doc.author.ifBlank { state.userProfile.name },
                        handle = doc.handle.ifBlank { state.userProfile.handle },
                        verified = true,
                        initials = doc.author.take(2).uppercase().ifBlank { "KK" },
                        avatarColors = existing?.avatarColors ?: listOf(Color(0xFFFE2C55), Color(0xFFFF8A00)),
                        caption = doc.caption,
                        category = doc.category.ifBlank { "Produk Video" },
                        audio = doc.audio.ifBlank { "Suara asli - ${doc.handle}" },
                        gradientColors = existing?.gradientColors ?: ThemePalettePresets.first(),
                        likes = doc.likes.coerceIn(0L, Int.MAX_VALUE.toLong()).toInt(),
                        liked = doc.liked,
                        bookmarked = doc.bookmarked,
                        followed = true,
                        isLive = doc.liveFlag,
                        liveViewers = if (doc.liveFlag) (existing?.liveViewers?.takeIf { it > 0 } ?: 42) else 0,
                        isMine = true,
                        comments = existing?.comments ?: emptyList(),
                        visualEmoji = doc.visualEmoji.ifBlank { "🛍️" },
                        visualTag = doc.visualTag.ifBlank { "BARU DIUNGGAH" },
                        product = attachedProduct,
                        liveProducts = if (attachedProduct != null) listOf(attachedProduct) else emptyList(),
                    )
                }
            val userIds = userVideos.map { it.id }.toSet()
            val mergedVideos = userVideos + state.videos.filterNot { it.id in userIds }
            val existingProdIds = state.products.map { it.id }.toSet()
            val newProducts = userVideos.mapNotNull { it.product }.filterNot { it.id in existingProdIds }
            state.copy(
                videos = mergedVideos,
                products = if (newProducts.isNotEmpty()) newProducts + state.products else state.products,
            )
        }
    }

    private fun applyNotificationDocs(docs: List<NotificationDoc>) {
        if (docs.isEmpty()) return
        _uiState.update { state ->
            val cloudItems = docs
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
                .map { doc ->
                    NotificationItem(
                        id = doc.docId.ifBlank { "n_cloud_${doc.hashCode()}" },
                        title = doc.title,
                        subtitle = doc.subtitle,
                        time = "Cloud",
                        emoji = doc.emoji.ifBlank { "🔔" },
                    )
                }
            val cloudIds = cloudItems.map { it.id }.toSet()
            val baseItems = KlipKitaSampleData.initialNotifications.filterNot { it.id in cloudIds }
            state.copy(notifications = cloudItems + baseItems)
        }
    }

    private fun persistProfileFields(fields: Map<String, Any?>) {
        val repo = repository ?: return
        if (!profileInitialized) return
        viewModelScope.launch {
            val res = repo.updateProfileFields(fields)
            if (res.isFailure) {
                _uiState.update { it.copy(toastMessage = "Gagal menyimpan perubahan ke cloud.") }
            }
        }
    }

    fun navigateTo(screen: AppScreen) {
        _uiState.update {
            it.copy(
                currentScreen = screen,
                feedFilterMode = when (screen) {
                    AppScreen.FOLLOWING -> FeedFilterMode.FOLLOWING
                    AppScreen.LIVE_HUB -> FeedFilterMode.LIVE_ONLY
                    AppScreen.FOR_YOU -> FeedFilterMode.FOR_YOU
                    else -> it.feedFilterMode
                },
            )
        }
    }

    fun setFeedFilterMode(mode: FeedFilterMode) {
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.FOR_YOU,
                feedFilterMode = mode,
            )
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun applyHashtag(tag: String) {
        _uiState.update {
            it.copy(
                searchQuery = tag,
                toastMessage = "Menampilkan hasil untuk $tag",
            )
        }
    }

    fun resetSearchAndGoForYou() {
        _uiState.update {
            it.copy(
                searchQuery = "",
                currentScreen = AppScreen.FOR_YOU,
                feedFilterMode = FeedFilterMode.FOR_YOU,
            )
        }
    }

    fun toggleTheme() {
        var nextTheme = true
        var currentSettings = UserSettings()
        _uiState.update {
            nextTheme = !it.isDarkTheme
            currentSettings = it.userProfile.settings
            it.copy(
                isDarkTheme = nextTheme,
                toastMessage = if (nextTheme) "Mode Gelap Aurora diaktifkan" else "Mode Terang diaktifkan",
            )
        }
        val repo = repository
        if (repo != null && profileInitialized) {
            viewModelScope.launch { repo.updateSettings(currentSettings, nextTheme) }
        }
    }

    fun toggleMute() {
        _uiState.update {
            val next = !it.isMuted
            it.copy(
                isMuted = next,
                toastMessage = if (next) "Audio dibisukan" else "Audio dinyalakan",
            )
        }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    fun toggleLike(videoId: String) {
        var mineVideo: VideoPost? = null
        var newTotalLikes = 0L
        _uiState.update { state ->
            var deltaLikes = 0
            val updated = state.videos.map { v ->
                if (v.id == videoId) {
                    val nowLiked = !v.liked
                    deltaLikes = if (nowLiked) 1 else -1
                    val nextV = v.copy(liked = nowLiked, likes = (v.likes + deltaLikes).coerceAtLeast(0))
                    if (nextV.isMine) mineVideo = nextV
                    nextV
                } else {
                    v
                }
            }
            val updatedTotalLikes = (state.earnings.totalLikes + deltaLikes).coerceAtLeast(0)
            newTotalLikes = updatedTotalLikes.toLong()
            state.copy(
                videos = updated,
                earnings = state.earnings.copy(totalLikes = updatedTotalLikes),
            )
        }
        val repo = repository
        val mv = mineVideo
        if (repo != null && mv != null) {
            viewModelScope.launch {
                repo.updateUserVideoEngagement(mv.id, mv.likes.toLong(), mv.liked, mv.bookmarked)
            }
        }
        persistProfileFields(mapOf("totalLikes" to newTotalLikes))
    }

    fun ensureLiked(videoId: String) {
        var mineVideo: VideoPost? = null
        var newTotalLikes: Long? = null
        _uiState.update { state ->
            var changed = false
            val updated = state.videos.map { v ->
                if (v.id == videoId && !v.liked) {
                    changed = true
                    val nextV = v.copy(liked = true, likes = v.likes + 1)
                    if (nextV.isMine) mineVideo = nextV
                    nextV
                } else {
                    v
                }
            }
            if (!changed) state
            else {
                val updatedTotalLikes = state.earnings.totalLikes + 1
                newTotalLikes = updatedTotalLikes.toLong()
                state.copy(
                    videos = updated,
                    earnings = state.earnings.copy(totalLikes = updatedTotalLikes),
                )
            }
        }
        val repo = repository
        val mv = mineVideo
        if (repo != null && mv != null) {
            viewModelScope.launch {
                repo.updateUserVideoEngagement(mv.id, mv.likes.toLong(), mv.liked, mv.bookmarked)
            }
        }
        newTotalLikes?.let { persistProfileFields(mapOf("totalLikes" to it)) }
    }

    fun toggleBookmark(videoId: String) {
        var mineVideo: VideoPost? = null
        _uiState.update { state ->
            var saved = false
            val updated = state.videos.map { v ->
                if (v.id == videoId) {
                    saved = !v.bookmarked
                    val nextV = v.copy(bookmarked = saved)
                    if (nextV.isMine) mineVideo = nextV
                    nextV
                } else {
                    v
                }
            }
            state.copy(
                videos = updated,
                toastMessage = if (saved) "Disimpan ke Favorit" else "Dihapus dari Favorit",
            )
        }
        val repo = repository
        val mv = mineVideo
        if (repo != null && mv != null) {
            viewModelScope.launch {
                repo.updateUserVideoEngagement(mv.id, mv.likes.toLong(), mv.liked, mv.bookmarked)
            }
        }
    }

    fun toggleFollowVideo(videoId: String) {
        _uiState.update { state ->
            var nowFollowed = false
            var handle = ""
            val updated = state.videos.map { v ->
                if (v.id == videoId) {
                    nowFollowed = !v.followed
                    handle = v.handle
                    v.copy(followed = nowFollowed)
                } else {
                    v
                }
            }
            state.copy(
                videos = updated,
                toastMessage = if (nowFollowed) "Mulai mengikuti $handle" else "Berhenti mengikuti $handle",
            )
        }
    }

    fun toggleSuggestedFollow(accountId: String) {
        _uiState.update { state ->
            var msg = ""
            val updated = state.suggestedAccounts.map { acc ->
                if (acc.id == accountId) {
                    val nowFollowed = !acc.followed
                    msg = if (nowFollowed) "Mulai mengikuti ${acc.handle}" else "Berhenti mengikuti ${acc.handle}"
                    acc.copy(followed = nowFollowed)
                } else {
                    acc
                }
            }
            state.copy(suggestedAccounts = updated, toastMessage = msg)
        }
    }

    fun openComments(videoId: String) {
        _uiState.update { it.copy(activeCommentVideoId = videoId) }
    }

    fun closeComments() {
        _uiState.update { it.copy(activeCommentVideoId = null) }
    }

    fun submitComment(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        var videoIdForSync: String? = null
        var handleForSync: String? = null
        _uiState.update { state ->
            val vidId = state.activeCommentVideoId ?: return@update state
            videoIdForSync = vidId
            handleForSync = state.userProfile.handle
            val newComment = CommentItem(
                id = "c_${System.currentTimeMillis()}",
                user = state.userProfile.handle,
                text = trimmed,
                time = "Baru saja",
            )
            val updated = state.videos.map { v ->
                if (v.id == vidId) v.copy(comments = listOf(newComment) + v.comments) else v
            }
            state.copy(videos = updated, toastMessage = "Komentar terkirim!")
        }
        val repo = repository
        val vid = videoIdForSync
        val h = handleForSync
        if (repo != null && vid != null && h != null) {
            viewModelScope.launch {
                val res = repo.saveComment(vid, h, trimmed)
                if (res.isFailure) {
                    _uiState.update { it.copy(toastMessage = "Gagal menyimpan komentar ke cloud.") }
                }
            }
        }
    }

    fun setExploreCategory(category: String) {
        _uiState.update {
            it.copy(
                selectedExploreCategory = category,
                selectedCeramahSub = if (category == "Ruang Ceramah") it.selectedCeramahSub else "Semua",
            )
        }
    }

    fun setCeramahSub(sub: String) {
        _uiState.update { it.copy(selectedCeramahSub = sub) }
    }

    fun openVideoFromCard(videoId: String) {
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.FOR_YOU,
                feedFilterMode = FeedFilterMode.FOR_YOU,
                scrollToVideoId = videoId,
            )
        }
    }

    fun clearScrollTarget() {
        _uiState.update { it.copy(scrollToVideoId = null) }
    }

    // ==========================================
    // SHOPPING & CART
    // ==========================================
    fun openProductDetail(product: ProductItem) {
        _uiState.update { it.copy(activeProductDetail = product) }
    }

    fun closeProductDetail() {
        _uiState.update { it.copy(activeProductDetail = null) }
    }

    fun openCartSheet() {
        _uiState.update { it.copy(showCartSheet = true) }
    }

    fun closeCartSheet() {
        _uiState.update { it.copy(showCartSheet = false) }
    }

    fun addToCart(product: ProductItem, openCartAfter: Boolean = false) {
        var qtyToPersist = 1
        _uiState.update { state ->
            val existing = state.cart.find { it.product.id == product.id }
            val newCart = if (existing != null) {
                state.cart.map {
                    if (it.product.id == product.id) {
                        val nextQty = (it.quantity + 1).coerceAtMost(product.stockLeft.coerceAtLeast(1))
                        qtyToPersist = nextQty
                        it.copy(quantity = nextQty)
                    } else it
                }
            } else {
                qtyToPersist = 1
                state.cart + CartItem(product, 1)
            }
            val liveRoomUpdated = if (state.liveRoom.isOpen) {
                state.liveRoom.copy(
                    chatMessages = state.liveRoom.chatMessages + LiveChatMessage(
                        id = "lm_${System.currentTimeMillis()}",
                        user = state.userProfile.handle,
                        text = "menambahkan ${product.emoji} ${product.name} ke keranjang!",
                        isOrder = true,
                    )
                )
            } else state.liveRoom

            state.copy(
                cart = newCart,
                liveRoom = liveRoomUpdated,
                activeProductDetail = if (openCartAfter) null else state.activeProductDetail,
                showCartSheet = openCartAfter || state.showCartSheet,
                toastMessage = "${product.name} masuk keranjang! 🛒",
            )
        }
        val repo = repository
        if (repo != null) {
            viewModelScope.launch {
                val res = repo.upsertCartItem(product, qtyToPersist)
                if (res.isFailure) {
                    _uiState.update { it.copy(toastMessage = "Gagal menyimpan keranjang ke cloud.") }
                }
            }
        }
    }

    fun updateCartQuantity(productId: String, delta: Int) {
        var deleted = false
        var updatedItem: CartItem? = null
        _uiState.update { state ->
            val updated = state.cart.mapNotNull { item ->
                if (item.product.id == productId) {
                    val nextQty = item.quantity + delta
                    if (nextQty <= 0) {
                        deleted = true
                        null
                    } else {
                        val nextItem = item.copy(quantity = nextQty.coerceAtMost(item.product.stockLeft.coerceAtLeast(1)))
                        updatedItem = nextItem
                        nextItem
                    }
                } else {
                    item
                }
            }
            state.copy(cart = updated)
        }
        val repo = repository ?: return
        viewModelScope.launch {
            if (deleted) {
                repo.deleteCartItem(productId)
            } else {
                updatedItem?.let { repo.upsertCartItem(it.product, it.quantity) }
            }
        }
    }

    fun removeFromCart(productId: String) {
        _uiState.update { state ->
            state.copy(
                cart = state.cart.filterNot { it.product.id == productId },
                toastMessage = "Produk dihapus dari keranjang",
            )
        }
        val repo = repository ?: return
        viewModelScope.launch {
            repo.deleteCartItem(productId)
        }
    }

    fun checkoutCart() {
        val snapshot = _uiState.value
        if (snapshot.cart.isEmpty()) return
        val cartCopy = snapshot.cart
        val total = snapshot.cartSubtotalIdr
        val itemCount = snapshot.totalCartItems
        val paymentMethod = snapshot.selectedPaymentMethod
        val commissionEarned = (total * 0.1).toLong()
        val newCommission = snapshot.earnings.productCommissionIdr + commissionEarned
        val newSoldCount = snapshot.earnings.soldProductsCount + itemCount

        _uiState.update { state ->
            if (state.cart.isEmpty()) return@update state
            val newNotif = NotificationItem(
                id = "n_${System.currentTimeMillis()}",
                title = "Pesanan Berhasil! 🎉",
                subtitle = "$itemCount produk (${formatIdr(total)}) via $paymentMethod",
                time = "Baru saja",
                emoji = "🛍️",
            )
            state.copy(
                cart = emptyList(),
                showCartSheet = false,
                notifications = listOf(newNotif) + state.notifications,
                earnings = state.earnings.copy(
                    productCommissionIdr = newCommission,
                    soldProductsCount = newSoldCount,
                ),
                toastMessage = "Checkout ${formatIdr(total)} via $paymentMethod berhasil! 🚀",
            )
        }
        val repo = repository ?: return
        viewModelScope.launch {
            val res = repo.recordOrderAndClearCart(cartCopy, total, itemCount, paymentMethod)
            if (res.isSuccess) {
                persistProfileFields(
                    mapOf(
                        "productCommissionIdr" to newCommission,
                        "soldProductsCount" to newSoldCount.toLong(),
                    )
                )
            } else {
                _uiState.update { it.copy(toastMessage = "Gagal mencatat pesanan ke cloud.") }
            }
        }
    }

    // ==========================================
    // UPLOAD VIDEO + OPTIONAL PRODUCT OFFER
    // ==========================================
    fun openUploadModal() {
        _uiState.update { it.copy(showUploadModal = true) }
    }

    fun closeUploadModal() {
        _uiState.update { it.copy(showUploadModal = false) }
    }

    fun submitUploadVideo(
        caption: String,
        category: String,
        audio: String,
        gradientColors: List<Color>,
        visualEmoji: String,
        includeProduct: Boolean,
        productName: String,
        productPriceText: String,
        productDiscountText: String,
        isLiveNow: Boolean,
    ) {
        val cleanCaption = caption.trim()
        if (cleanCaption.isEmpty()) return

        var createdVideo: VideoPost? = null
        _uiState.update { state ->
            val createdProduct = if (includeProduct && productName.isNotBlank()) {
                val price = productPriceText.filter { it.isDigit() }.toLongOrNull() ?: 99_000L
                val discount = (productDiscountText.filter { it.isDigit() }.toIntOrNull() ?: 20).coerceIn(0, 90)
                val originalPrice = if (discount > 0) (price * 100L) / (100L - discount) else price
                ProductItem(
                    id = "p_${System.currentTimeMillis()}",
                    name = productName.trim(),
                    priceIdr = price,
                    originalPriceIdr = originalPrice,
                    discountPercent = discount,
                    soldCount = 0,
                    stockLeft = 50,
                    rating = 5.0f,
                    emoji = visualEmoji,
                    category = category,
                    sellerHandle = state.userProfile.handle,
                    sellerName = state.userProfile.name,
                    gradientColors = gradientColors.take(2),
                    badge = if (discount > 0) "PROMO $discount%" else "BARU",
                    description = cleanCaption,
                )
            } else null

            val newVideo = VideoPost(
                id = "v_${System.currentTimeMillis()}",
                author = state.userProfile.name,
                handle = state.userProfile.handle,
                verified = true,
                initials = state.userProfile.name.take(2).uppercase(),
                avatarColors = listOf(Color(0xFFFE2C55), Color(0xFFFF8A00)),
                caption = cleanCaption,
                category = category,
                audio = audio.ifBlank { "Suara asli - ${state.userProfile.handle}" },
                gradientColors = gradientColors.ifEmpty { ThemePalettePresets.first() },
                likes = 1,
                liked = false,
                bookmarked = false,
                followed = true,
                isLive = isLiveNow,
                liveViewers = if (isLiveNow) 42 else 0,
                isMine = true,
                comments = emptyList(),
                visualEmoji = visualEmoji,
                visualTag = if (createdProduct != null) "PENAWARAN PRODUK BARU" else "BARU DIUNGGAH",
                product = createdProduct,
                liveProducts = if (createdProduct != null) listOf(createdProduct) else emptyList(),
            )
            createdVideo = newVideo

            state.copy(
                videos = listOf(newVideo) + state.videos,
                products = if (createdProduct != null) listOf(createdProduct) + state.products else state.products,
                showUploadModal = false,
                currentScreen = AppScreen.FOR_YOU,
                feedFilterMode = FeedFilterMode.FOR_YOU,
                scrollToVideoId = newVideo.id,
                toastMessage = if (createdProduct != null) {
                    "Video & produk jualan berhasil diposting! 🛍️"
                } else {
                    "Video berhasil diposting ke Untuk Anda! 🚀"
                },
            )
        }
        val repo = repository
        val toSave = createdVideo
        if (repo != null && toSave != null) {
            viewModelScope.launch {
                val res = repo.saveUserVideo(toSave)
                if (res.isFailure) {
                    _uiState.update { it.copy(toastMessage = "Gagal menyimpan video ke cloud.") }
                }
            }
        }
    }

    // ==========================================
    // LIVE BERSAMA & LIVE SHOPPING
    // ==========================================
    fun openLiveRoom(videoId: String?) {
        _uiState.update { state ->
            val v = state.videos.find { it.id == videoId }
                ?: state.videos.firstOrNull { it.isLive }
            val hostHandle = v?.handle ?: state.userProfile.handle
            val roomTitle = if (v != null) "${v.author} • ${v.visualTag}" else "LIVE Bersama & Jualan"
            val initialViewers = v?.liveViewers?.takeIf { it > 0 } ?: 1_240
            val products = when {
                v != null && v.liveProducts.isNotEmpty() -> v.liveProducts
                v?.product != null -> listOf(v.product) + state.products.take(2)
                else -> state.products.take(4)
            }.distinctBy { it.id }

            state.copy(
                liveRoom = LiveRoomState(
                    isOpen = true,
                    videoId = v?.id,
                    title = roomTitle,
                    hostHandle = hostHandle,
                    viewers = initialViewers,
                    tapCount = 0,
                    seats = listOf(
                        LiveSeat(0, "Host: $hostHandle", "HOST", v?.visualEmoji ?: "👑"),
                        LiveSeat(1, "@sintaasmr", "TAMU 1", "🎧"),
                        LiveSeat(2, "@dinalaras", "TAMU 2", "🛍️"),
                    ),
                    chatMessages = listOf(
                        LiveChatMessage(
                            id = "sys_1",
                            user = "Sistem",
                            text = "Selamat datang di LIVE Bersama! Tap layar sebagai Magnet Pengunjung & cek etalase promo ✨",
                            isSystem = true,
                        ),
                        LiveChatMessage(
                            id = "ch_1",
                            user = "@dinalaras",
                            text = "Halo semuanya! Produk promo tinggal sedikit nih, buruan CO!",
                        ),
                    ),
                    pinnedProducts = products,
                    activeProductIndex = 0,
                )
            )
        }
    }

    fun closeLiveRoom() {
        _uiState.update { it.copy(liveRoom = it.liveRoom.copy(isOpen = false, showGiftSheet = false, showShopSheet = false)) }
    }

    fun inviteGuestToLive() {
        _uiState.update { state ->
            val room = state.liveRoom
            if (room.seats.size >= 10) {
                return@update state.copy(toastMessage = "Room LIVE sudah penuh (maksimal 10 pengunjung)!")
            }
            val nextIdx = room.seats.size
            val nextHandle = KlipKitaSampleData.guestNamePool[nextIdx % KlipKitaSampleData.guestNamePool.size]
            val guestEmojis = listOf("😄", "😎", "🤩", "🥳", "🎤", "🎮", "☕", "🚀", "✨")
            val newSeat = LiveSeat(
                index = nextIdx,
                name = nextHandle,
                role = "TAMU $nextIdx",
                emoji = guestEmojis[Random.nextInt(guestEmojis.size)],
            )
            state.copy(
                liveRoom = room.copy(
                    seats = room.seats + newSeat,
                    viewers = room.viewers + 18,
                    chatMessages = room.chatMessages + LiveChatMessage(
                        id = "lm_${System.currentTimeMillis()}",
                        user = "Sistem",
                        text = "$nextHandle naik ke kursi LIVE Bersama! 🎉",
                        isSystem = true,
                    ),
                ),
                toastMessage = "$nextHandle berhasil bergabung ke LIVE!",
            )
        }
    }

    fun removeLiveGuest(seatIndex: Int) {
        _uiState.update { state ->
            val room = state.liveRoom
            val target = room.seats.find { it.index == seatIndex && it.role != "HOST" } ?: return@update state
            val remaining = room.seats.filterNot { it.index == seatIndex }.mapIndexed { i, seat ->
                if (seat.role == "HOST") seat.copy(index = 0) else seat.copy(index = i, role = "TAMU $i")
            }
            state.copy(
                liveRoom = room.copy(
                    seats = remaining,
                    chatMessages = room.chatMessages + LiveChatMessage(
                        id = "lm_${System.currentTimeMillis()}",
                        user = "Sistem",
                        text = "${target.name} turun dari kursi LIVE.",
                        isSystem = true,
                    ),
                )
            )
        }
    }

    fun tapLiveMagnet() {
        _uiState.update { state ->
            val room = state.liveRoom
            val nextTaps = room.tapCount + 1
            val bonusViewers = if (nextTaps % 3 == 0) Random.nextInt(1, 5) else 0
            state.copy(
                liveRoom = room.copy(
                    tapCount = nextTaps,
                    viewers = room.viewers + bonusViewers,
                )
            )
        }
    }

    fun sendLiveChat(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        _uiState.update { state ->
            state.copy(
                liveRoom = state.liveRoom.copy(
                    chatMessages = state.liveRoom.chatMessages + LiveChatMessage(
                        id = "lm_${System.currentTimeMillis()}",
                        user = state.userProfile.handle,
                        text = clean,
                    )
                )
            )
        }
    }

    fun cycleLivePinnedProduct() {
        _uiState.update { state ->
            val room = state.liveRoom
            if (room.pinnedProducts.isEmpty()) return@update state
            val nextIdx = (room.activeProductIndex + 1) % room.pinnedProducts.size
            state.copy(liveRoom = room.copy(activeProductIndex = nextIdx))
        }
    }

    fun setLiveGiftSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(liveRoom = it.liveRoom.copy(showGiftSheet = visible)) }
    }

    fun setLiveShopSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(liveRoom = it.liveRoom.copy(showShopSheet = visible)) }
    }

    fun sendGift(gift: LiveGift) {
        var newPoints: Long? = null
        var newGiftIdr: Long? = null
        _uiState.update { state ->
            if (state.userPointsBalance < gift.pricePoints) {
                return@update state.copy(
                    showTopUpModal = true,
                    liveRoom = state.liveRoom.copy(showGiftSheet = false),
                    toastMessage = "Poin tidak cukup! Silakan Top Up terlebih dahulu.",
                )
            }
            val updatedBalance = state.userPointsBalance - gift.pricePoints
            val updatedGift = state.earnings.giftIdr + (gift.pricePoints / 2L).coerceAtLeast(100L)
            newPoints = updatedBalance
            newGiftIdr = updatedGift
            state.copy(
                userPointsBalance = updatedBalance,
                earnings = state.earnings.copy(giftIdr = updatedGift),
                liveRoom = state.liveRoom.copy(
                    showGiftSheet = false,
                    giftBannerEmoji = gift.icon,
                    giftBannerText = "${state.userProfile.handle} mengirim ${gift.name}!",
                    chatMessages = state.liveRoom.chatMessages + LiveChatMessage(
                        id = "gift_${System.currentTimeMillis()}",
                        user = state.userProfile.handle,
                        text = "mengirim ${gift.icon} ${gift.name} (${formatPoints(gift.pricePoints)} poin)!",
                        isGift = true,
                    ),
                ),
            )
        }
        val np = newPoints
        val ng = newGiftIdr
        if (np != null && ng != null) {
            persistProfileFields(mapOf("userPointsBalance" to np, "giftIdr" to ng))
        }
    }

    fun clearGiftBanner() {
        _uiState.update { it.copy(liveRoom = it.liveRoom.copy(giftBannerEmoji = null, giftBannerText = null)) }
    }

    fun openTopUpModal() {
        _uiState.update { it.copy(showTopUpModal = true) }
    }

    fun closeTopUpModal() {
        _uiState.update { it.copy(showTopUpModal = false) }
    }

    fun selectPaymentMethod(method: String) {
        _uiState.update { it.copy(selectedPaymentMethod = method) }
    }

    fun buyPoints(amount: Long) {
        var newBalance = 0L
        _uiState.update { state ->
            newBalance = state.userPointsBalance + amount
            state.copy(
                userPointsBalance = newBalance,
                showTopUpModal = false,
                toastMessage = "Top Up +${formatPoints(amount)} poin via ${state.selectedPaymentMethod} berhasil! 🎉",
            )
        }
        persistProfileFields(mapOf("userPointsBalance" to newBalance))
    }

    // ==========================================
    // NOTIFICATIONS & PROFILE
    // ==========================================
    fun toggleNotificationsSheet(visible: Boolean) {
        _uiState.update { it.copy(showNotificationsSheet = visible) }
    }

    fun setProfileTab(tab: ProfileTab) {
        _uiState.update { it.copy(selectedProfileTab = tab) }
    }

    fun updateProfileInfo(name: String, handle: String, bio: String, link: String) {
        var savedName = ""
        var savedHandle = ""
        var savedBio = ""
        var savedLink = ""
        _uiState.update { state ->
            savedName = name.trim().ifBlank { state.userProfile.name }.take(80)
            savedHandle = handle.trim().ifBlank { state.userProfile.handle }.take(40)
            savedBio = bio.trim().take(300)
            savedLink = link.trim().take(200)
            state.copy(
                userProfile = state.userProfile.copy(
                    name = savedName,
                    handle = savedHandle,
                    bio = savedBio,
                    link = savedLink,
                ),
                toastMessage = "Profil berhasil diperbarui! ✨",
            )
        }
        persistProfileFields(
            mapOf(
                "name" to savedName,
                "handle" to savedHandle,
                "bio" to savedBio,
                "link" to savedLink,
            )
        )
    }

    fun updateUserSettings(transform: (UserSettings) -> UserSettings) {
        var nextSettings = UserSettings()
        var dark = true
        _uiState.update { state ->
            nextSettings = transform(state.userProfile.settings)
            dark = state.isDarkTheme
            state.copy(
                userProfile = state.userProfile.copy(settings = nextSettings),
                toastMessage = "Pengaturan disimpan!",
            )
        }
        val repo = repository
        if (repo != null && profileInitialized) {
            viewModelScope.launch { repo.updateSettings(nextSettings, dark) }
        }
    }

    fun withdrawEarnings() {
        _uiState.update { state ->
            state.copy(
                toastMessage = "Permintaan tarik saldo ${formatIdr(state.earnings.totalIdr)} berhasil dikirim! 💰",
            )
        }
    }
}

package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.KlipKitaFirestoreRepository
import com.example.model.AppScreen
import com.example.ui.components.AdaptiveSidebarRail
import com.example.ui.components.AuroraBackground
import com.example.ui.components.AuthScreen
import com.example.ui.components.CartCheckoutSheet
import com.example.ui.components.CommentsBottomSheet
import com.example.ui.components.ExploreScreen
import com.example.ui.components.FloatingBottomNavBar
import com.example.ui.components.FloatingGlassHeader
import com.example.ui.components.LiveRoomOverlay
import com.example.ui.components.NotificationsSheet
import com.example.ui.components.ProductDetailSheet
import com.example.ui.components.ProfileScreen
import com.example.ui.components.TopUpPointsDialog
import com.example.ui.components.UploadVideoDialog
import com.example.ui.components.VideoFeedScreen
import com.example.ui.components.signOutUser
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandPink
import com.example.ui.theme.KlipKitaTheme
import com.example.viewmodel.KlipKitaViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay

@Composable
fun KlipKitaApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        KlipKitaTheme(darkTheme = true) {
            AuthScreen(
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            )
        }
        return
    }

    val uid = user.uid
    key(uid) {
        val viewModel: KlipKitaViewModel = viewModel(
            key = uid,
            factory = viewModelFactory {
                initializer {
                    KlipKitaViewModel(
                        repository = KlipKitaFirestoreRepository(context),
                        authDisplayName = user.displayName,
                        authEmail = user.email,
                    )
                }
            },
        )
        KlipKitaAuthenticatedContent(
            viewModel = viewModel,
            onSignOut = {
                signOutUser(
                    credentialManager = credentialManager,
                    scope = scope,
                    onSignOutComplete = { currentUser = null },
                )
            },
        )
    }
}

@Composable
private fun KlipKitaAuthenticatedContent(
    viewModel: KlipKitaViewModel,
    onSignOut: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    BackHandler(enabled = state.currentScreen != AppScreen.FOR_YOU && !state.liveRoom.isOpen) {
        viewModel.navigateTo(AppScreen.FOR_YOU)
    }

    LaunchedEffect(state.toastMessage) {
        if (state.toastMessage != null) {
            delay(2_400)
            viewModel.clearToast()
        }
    }

    KlipKitaTheme(darkTheme = state.isDarkTheme) {
        AuroraBackground {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWideScreen = maxWidth >= 720.dp

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.statusBars),
                ) {
                    FloatingGlassHeader(
                        searchQuery = state.searchQuery,
                        cartCount = state.totalCartItems,
                        notifCount = state.notifications.size,
                        onLogoClick = { viewModel.resetSearchAndGoForYou() },
                        onSearchChange = viewModel::updateSearchQuery,
                        onCartClick = viewModel::openCartSheet,
                        onNotifClick = { viewModel.toggleNotificationsSheet(true) },
                    )

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    ) {
                        if (isWideScreen) {
                            AdaptiveSidebarRail(
                                currentScreen = state.currentScreen,
                                isDarkTheme = state.isDarkTheme,
                                suggestedAccounts = state.suggestedAccounts,
                                onNavigate = viewModel::navigateTo,
                                onUploadClick = viewModel::openUploadModal,
                                onToggleTheme = viewModel::toggleTheme,
                                onToggleSuggestedFollow = viewModel::toggleSuggestedFollow,
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize(),
                        ) {
                            AnimatedContent(
                                targetState = state.currentScreen,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "mainScreenSwitch",
                            ) { screen ->
                                when (screen) {
                                    AppScreen.FOR_YOU,
                                    AppScreen.FOLLOWING,
                                    AppScreen.LIVE_HUB -> VideoFeedScreen(
                                        videos = state.filteredFeedVideos,
                                        activeMode = state.feedFilterMode,
                                        isMuted = state.isMuted,
                                        scrollToVideoId = state.scrollToVideoId,
                                        onScrollHandled = viewModel::clearScrollTarget,
                                        onModeSelected = viewModel::setFeedFilterMode,
                                        onResetSearch = viewModel::resetSearchAndGoForYou,
                                        onToggleMute = viewModel::toggleMute,
                                        onToggleLike = viewModel::toggleLike,
                                        onDoubleTapLike = viewModel::ensureLiked,
                                        onToggleBookmark = viewModel::toggleBookmark,
                                        onToggleFollow = viewModel::toggleFollowVideo,
                                        onOpenComments = viewModel::openComments,
                                        onShare = { handle ->
                                            copyToClipboard(context, "https://klipkita.app/$handle")
                                            viewModel.showToast("Tautan $handle berhasil disalin! 🔗")
                                        },
                                        onHashtagClick = viewModel::applyHashtag,
                                        onOpenLiveRoom = viewModel::openLiveRoom,
                                        onOpenProductDetail = viewModel::openProductDetail,
                                        onAddToCart = { product -> viewModel.addToCart(product) },
                                        modifier = Modifier.padding(bottom = if (isWideScreen) 10.dp else 82.dp),
                                    )

                                    AppScreen.EXPLORE -> ExploreScreen(
                                        videos = state.filteredExploreVideos,
                                        products = state.filteredProducts,
                                        selectedCategory = state.selectedExploreCategory,
                                        selectedCeramahSub = state.selectedCeramahSub,
                                        onSelectCategory = viewModel::setExploreCategory,
                                        onSelectCeramahSub = viewModel::setCeramahSub,
                                        onVideoClick = viewModel::openVideoFromCard,
                                        onProductClick = viewModel::openProductDetail,
                                        onAddToCart = { product -> viewModel.addToCart(product) },
                                    )

                                    AppScreen.PROFILE -> ProfileScreen(
                                        profile = state.userProfile,
                                        earnings = state.earnings,
                                        videos = state.videos,
                                        products = state.products,
                                        selectedTab = state.selectedProfileTab,
                                        isDarkTheme = state.isDarkTheme,
                                        onSelectTab = viewModel::setProfileTab,
                                        onOpenUpload = viewModel::openUploadModal,
                                        onWithdrawEarnings = viewModel::withdrawEarnings,
                                        onShareProfile = {
                                            copyToClipboard(context, "https://${state.userProfile.link}")
                                            viewModel.showToast("Tautan profil berhasil disalin!")
                                        },
                                        onToggleTheme = viewModel::toggleTheme,
                                        onSaveProfile = viewModel::updateProfileInfo,
                                        onUpdateSettings = viewModel::updateUserSettings,
                                        onVideoClick = viewModel::openVideoFromCard,
                                        onProductClick = viewModel::openProductDetail,
                                        onShowToast = viewModel::showToast,
                                        onSignOut = onSignOut,
                                    )
                                }
                            }
                        }
                    }
                }

                // Floating Glass Bottom Navigation Bar (Phones)
                if (!isWideScreen && !state.liveRoom.isOpen) {
                    FloatingBottomNavBar(
                        currentScreen = state.currentScreen,
                        onNavigate = viewModel::navigateTo,
                        onUploadClick = viewModel::openUploadModal,
                        modifier = Modifier.align(Alignment.BottomCenter),
                    )
                }

                // Full-screen LIVE Bersama & Live Jualan Room Overlay
                AnimatedVisibility(
                    visible = state.liveRoom.isOpen,
                    enter = fadeIn() + slideInVertically { it / 6 },
                    exit = fadeOut() + slideOutVertically { it / 6 },
                ) {
                    LiveRoomOverlay(
                        liveRoom = state.liveRoom,
                        userPointsBalance = state.userPointsBalance,
                        onClose = viewModel::closeLiveRoom,
                        onInviteGuest = viewModel::inviteGuestToLive,
                        onRemoveGuest = viewModel::removeLiveGuest,
                        onTapMagnet = viewModel::tapLiveMagnet,
                        onSendChat = viewModel::sendLiveChat,
                        onCyclePinnedProduct = viewModel::cycleLivePinnedProduct,
                        onAddToCart = { product -> viewModel.addToCart(product) },
                        onOpenGiftSheet = { viewModel.setLiveGiftSheetVisible(true) },
                        onCloseGiftSheet = { viewModel.setLiveGiftSheetVisible(false) },
                        onSendGift = viewModel::sendGift,
                        onClearGiftBanner = viewModel::clearGiftBanner,
                        onOpenShopSheet = { viewModel.setLiveShopSheetVisible(true) },
                        onCloseShopSheet = { viewModel.setLiveShopSheetVisible(false) },
                        onOpenTopUp = viewModel::openTopUpModal,
                    )
                }

                // Dynamic Toast Notification Banner
                AnimatedVisibility(
                    visible = state.toastMessage != null,
                    enter = fadeIn() + slideInVertically { it },
                    exit = fadeOut() + slideOutVertically { it },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(
                            bottom = if (state.liveRoom.isOpen) 86.dp else if (isWideScreen) 24.dp else 94.dp,
                            start = 16.dp,
                            end = 16.dp,
                        ),
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Brush.horizontalGradient(listOf(BrandBlue, BrandPink)))
                            .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(50))
                            .padding(horizontal = 18.dp, vertical = 10.dp),
                    ) {
                        Text(
                            text = state.toastMessage.orEmpty(),
                            color = Color.White,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }

            // Bottom Sheets & Dialogs
            val commentVideo = state.videos.find { it.id == state.activeCommentVideoId }
            if (commentVideo != null) {
                CommentsBottomSheet(
                    video = commentVideo,
                    onDismiss = viewModel::closeComments,
                    onSubmitComment = viewModel::submitComment,
                )
            }

            if (state.activeProductDetail != null) {
                ProductDetailSheet(
                    product = state.activeProductDetail!!,
                    onDismiss = viewModel::closeProductDetail,
                    onAddToCart = { viewModel.addToCart(it, openCartAfter = false) },
                    onBuyNow = { viewModel.addToCart(it, openCartAfter = true) },
                )
            }

            if (state.showCartSheet) {
                CartCheckoutSheet(
                    cart = state.cart,
                    subtotalIdr = state.cartSubtotalIdr,
                    selectedPaymentMethod = state.selectedPaymentMethod,
                    onDismiss = viewModel::closeCartSheet,
                    onUpdateQty = viewModel::updateCartQuantity,
                    onRemoveItem = viewModel::removeFromCart,
                    onSelectPayment = viewModel::selectPaymentMethod,
                    onCheckout = viewModel::checkoutCart,
                )
            }

            if (state.showUploadModal) {
                UploadVideoDialog(
                    onDismiss = viewModel::closeUploadModal,
                    onSubmit = viewModel::submitUploadVideo,
                )
            }

            if (state.showTopUpModal) {
                TopUpPointsDialog(
                    selectedPayment = state.selectedPaymentMethod,
                    onSelectPayment = viewModel::selectPaymentMethod,
                    onBuyPoints = viewModel::buyPoints,
                    onDismiss = viewModel::closeTopUpModal,
                )
            }

            if (state.showNotificationsSheet) {
                NotificationsSheet(
                    notifications = state.notifications,
                    onDismiss = { viewModel.toggleNotificationsSheet(false) },
                )
            }
        }
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("KlipKita Link", text))
}

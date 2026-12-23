package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.FeedFilterMode
import com.example.model.ProductItem
import com.example.model.VideoPost
import com.example.ui.theme.BrandAqua
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandPink
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.DiscountBg
import com.example.ui.theme.KlipKitaThemeTokens
import com.example.ui.theme.StarYellow
import com.example.ui.theme.VideoGlassOverlay
import com.example.ui.theme.VideoGlassStroke
import com.example.ui.theme.VideoScrimDark
import com.example.ui.util.formatCompactNumber
import com.example.ui.util.formatIdr
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun VideoFeedScreen(
    videos: List<VideoPost>,
    activeMode: FeedFilterMode,
    isMuted: Boolean,
    scrollToVideoId: String?,
    onScrollHandled: () -> Unit,
    onModeSelected: (FeedFilterMode) -> Unit,
    onResetSearch: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleLike: (String) -> Unit,
    onDoubleTapLike: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onToggleFollow: (String) -> Unit,
    onOpenComments: (String) -> Unit,
    onShare: (String) -> Unit,
    onHashtagClick: (String) -> Unit,
    onOpenLiveRoom: (String) -> Unit,
    onOpenProductDetail: (ProductItem) -> Unit,
    onAddToCart: (ProductItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        // KlipKita Dynamic Mode Switcher Chips (distinct from plain TikTok tabs)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FeedModePill("✨ Untuk Anda", activeMode == FeedFilterMode.FOR_YOU, "mode_foryou") {
                onModeSelected(FeedFilterMode.FOR_YOU)
            }
            FeedModePill("🛍️ Belanja Video", activeMode == FeedFilterMode.SHOP_VIDEO, "mode_shop") {
                onModeSelected(FeedFilterMode.SHOP_VIDEO)
            }
            FeedModePill("🔴 LIVE Jualan", activeMode == FeedFilterMode.LIVE_ONLY, "mode_live") {
                onModeSelected(FeedFilterMode.LIVE_ONLY)
            }
            FeedModePill("👥 Mengikuti", activeMode == FeedFilterMode.FOLLOWING, "mode_following") {
                onModeSelected(FeedFilterMode.FOLLOWING)
            }
        }

        if (videos.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                GlassSurface(shape = RoundedCornerShape(26.dp)) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text("🎬", fontSize = 48.sp)
                        Text(
                            text = "Belum ada video ditemukan",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = "Coba kata kunci lain atau jelajahi tab Untuk Anda.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = KlipKitaThemeTokens.extra.mutedText,
                        )
                        Spacer(Modifier.height(4.dp))
                        Button(
                            onClick = onResetSearch,
                            colors = ButtonDefaults.buttonColors(containerColor = BrandPink),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.testTag("empty_reset_button"),
                        ) {
                            Text("Kembali ke Untuk Anda", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            val pagerState = rememberPagerState(pageCount = { videos.size })
            LaunchedEffect(scrollToVideoId, videos) {
                if (scrollToVideoId != null) {
                    val idx = videos.indexOfFirst { it.id == scrollToVideoId }
                    if (idx >= 0) {
                        pagerState.scrollToPage(idx)
                    }
                    onScrollHandled()
                }
            }

            VerticalPager(
                state = pagerState,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                pageSpacing = 12.dp,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("video_vertical_pager"),
            ) { page ->
                val video = videos[page]
                KlipVideoCard(
                    video = video,
                    isMuted = isMuted,
                    onToggleMute = onToggleMute,
                    onToggleLike = { onToggleLike(video.id) },
                    onDoubleTapLike = { onDoubleTapLike(video.id) },
                    onToggleBookmark = { onToggleBookmark(video.id) },
                    onToggleFollow = { onToggleFollow(video.id) },
                    onOpenComments = { onOpenComments(video.id) },
                    onShare = { onShare(video.handle) },
                    onHashtagClick = onHashtagClick,
                    onOpenLiveRoom = { onOpenLiveRoom(video.id) },
                    onOpenProductDetail = onOpenProductDetail,
                    onAddToCart = onAddToCart,
                )
            }
        }
    }
}

@Composable
private fun FeedModePill(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
) {
    val extra = KlipKitaThemeTokens.extra
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .background(
                if (selected) Brush.horizontalGradient(listOf(BrandBlue, BrandViolet, BrandPink))
                else Brush.horizontalGradient(listOf(extra.glassSurface, extra.glassSurface))
            )
            .border(
                width = 1.dp,
                color = if (selected) Color.White.copy(alpha = 0.45f) else extra.glassBorder,
                shape = RoundedCornerShape(50),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
        )
    }
}

@Composable
private fun KlipVideoCard(
    video: VideoPost,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onToggleLike: () -> Unit,
    onDoubleTapLike: () -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleFollow: () -> Unit,
    onOpenComments: () -> Unit,
    onShare: () -> Unit,
    onHashtagClick: (String) -> Unit,
    onOpenLiveRoom: () -> Unit,
    onOpenProductDetail: (ProductItem) -> Unit,
    onAddToCart: (ProductItem) -> Unit,
) {
    var isPlaying by remember(video.id) { mutableStateOf(true) }
    var showBigHeart by remember(video.id) { mutableStateOf(false) }
    val heartScale = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    val bgTransition = androidx.compose.animation.core.rememberInfiniteTransition(label = "orb${video.id}")
    val orbShift by bgTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "orbShift",
    )

    LaunchedEffect(showBigHeart) {
        if (showBigHeart) {
            delay(720)
            showBigHeart = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .shadow(18.dp, RoundedCornerShape(30.dp), ambientColor = video.gradientColors.last().copy(alpha = 0.45f))
            .clip(RoundedCornerShape(30.dp))
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.35f), Color.White.copy(alpha = 0.08f), BrandCyan.copy(alpha = 0.35f))
                ),
                shape = RoundedCornerShape(30.dp),
            )
            .background(Brush.linearGradient(video.gradientColors))
            .pointerInput(video.id) {
                detectTapGestures(
                    onTap = { isPlaying = !isPlaying },
                    onDoubleTap = {
                        onDoubleTapLike()
                        showBigHeart = true
                    },
                )
            },
    ) {
        // Dynamic Ambient Orbs & Radial Glow Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.16f),
                radius = size.minDimension * 0.44f,
                center = Offset(size.width * (0.18f + orbShift * 0.08f), size.height * 0.16f),
            )
            drawCircle(
                color = BrandAqua.copy(alpha = 0.14f),
                radius = size.minDimension * 0.52f,
                center = Offset(size.width * (0.86f - orbShift * 0.08f), size.height * 0.52f),
            )
            drawCircle(
                color = Color.Black.copy(alpha = 0.24f),
                radius = size.minDimension * 0.6f,
                center = Offset(size.width * 0.2f, size.height * 0.85f),
            )
        }

        // Top Bar inside Video Card: LIVE join pill / Category + Mute button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp)
                .align(Alignment.TopCenter),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            if (video.isLive) {
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFFDC2626), BrandPink)))
                        .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenLiveRoom)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("live_join_badge_${video.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    LivePulseDot(size = 7.dp)
                    Text(
                        text = "LIVE • ${formatCompactNumber(video.liveViewers)} • Masuk Room",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(VideoGlassOverlay)
                        .border(1.dp, VideoGlassStroke, RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = video.category,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(VideoGlassOverlay)
                    .border(1.dp, VideoGlassStroke, CircleShape)
                    .clickable(onClick = onToggleMute)
                    .testTag("video_mute_button_${video.id}"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = stringResource(R.string.cd_mute),
                    tint = Color.White,
                    modifier = Modifier.size(19.dp),
                )
            }
        }

        // Center Showcase Artwork & Equalizer
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-42).dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(128.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(Color.White.copy(alpha = 0.28f), Color.White.copy(alpha = 0.05f))
                        )
                    )
                    .border(1.5.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = video.visualEmoji,
                    fontSize = 68.sp,
                    modifier = Modifier.graphicsLayer {
                        val pulseScale = if (isPlaying) 1f + orbShift * 0.07f else 0.96f
                        scaleX = pulseScale
                        scaleY = pulseScale
                    },
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.34f))
                    .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 5.dp),
            ) {
                Text(
                    text = video.visualTag,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.1.sp,
                )
            }
            AnimatedEqualizer(isPlaying = isPlaying)
        }

        // Pause Indicator Overlay
        AnimatedVisibility(
            visible = !isPlaying,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut(),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.55f))
                    .border(1.5.dp, Color.White.copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "Putar",
                    tint = Color.White,
                    modifier = Modifier.size(40.dp),
                )
            }
        }

        // Double-Tap Big Heart Overlay
        AnimatedVisibility(
            visible = showBigHeart,
            enter = fadeIn() + scaleIn(initialScale = 0.4f, animationSpec = spring(dampingRatio = 0.45f)),
            exit = fadeOut() + scaleOut(targetScale = 1.4f),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Text(text = "❤️", fontSize = 96.sp)
        }

        // Bottom Scrim
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(290.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(listOf(Color.Transparent, VideoScrimDark))
                ),
        )

        // Bottom Left Stack: Shoppable Product Card + Floating Glass Caption Card
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(start = 12.dp, end = 78.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (video.product != null) {
                ShoppableVideoProductCard(
                    product = video.product,
                    onClick = { onOpenProductDetail(video.product) },
                    onAddToCart = { onAddToCart(video.product) },
                )
            }

            // Glass Caption Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(VideoGlassOverlay)
                    .border(1.dp, VideoGlassStroke, RoundedCornerShape(20.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = video.handle,
                        color = Color.White,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (video.verified) {
                        VerifiedBadge(size = 14.dp)
                    }
                    Spacer(Modifier.weight(1f))
                    val firstTag = Regex("#[a-zA-Z0-9_]+").find(video.caption)?.value
                    if (firstTag != null) {
                        Text(
                            text = firstTag,
                            color = BrandAqua,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onHashtagClick(firstTag) }
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                        )
                    }
                }

                Text(
                    text = video.caption,
                    color = Color.White.copy(alpha = 0.94f),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 17.sp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.MusicNote,
                        contentDescription = null,
                        tint = BrandCyan,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = video.audio,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        modifier = Modifier.basicMarquee(),
                    )
                }
            }
        }

        // Right Floating Glass Pill Action Dock
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 10.dp, bottom = 14.dp)
                .clip(RoundedCornerShape(50))
                .background(VideoGlassOverlay)
                .border(1.dp, VideoGlassStroke, RoundedCornerShape(50))
                .padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            // Avatar + Follow Plus
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onToggleFollow)
                    .padding(bottom = 8.dp)
                    .testTag("video_follow_button_${video.id}"),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(video.avatarColors))
                        .border(2.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(video.initials, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = 7.dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(if (video.followed) Color.White else BrandPink)
                        .border(1.5.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (video.followed) Icons.Filled.Check else Icons.Filled.Add,
                        contentDescription = "Ikuti",
                        tint = if (video.followed) BrandPink else Color.White,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }

            // Like Button with Spring Pop
            DockActionButton(
                label = formatCompactNumber(video.likes),
                testTag = "video_like_button_${video.id}",
                onClick = {
                    onToggleLike()
                    scope.launch {
                        heartScale.snapTo(1f)
                        heartScale.animateTo(1.36f, spring(dampingRatio = 0.4f))
                        heartScale.animateTo(1f, spring(dampingRatio = 0.55f))
                    }
                },
            ) {
                Icon(
                    imageVector = if (video.liked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = stringResource(R.string.cd_like),
                    tint = if (video.liked) BrandPink else Color.White,
                    modifier = Modifier.size(25.dp).scale(heartScale.value),
                )
            }

            // Comment Button
            DockActionButton(
                label = video.comments.size.toString(),
                testTag = "video_comment_button_${video.id}",
                onClick = onOpenComments,
            ) {
                Icon(
                    imageVector = Icons.Filled.ChatBubble,
                    contentDescription = stringResource(R.string.cd_comment),
                    tint = Color.White,
                    modifier = Modifier.size(23.dp),
                )
            }

            // Bookmark Button
            DockActionButton(
                label = "Simpan",
                testTag = "video_bookmark_button_${video.id}",
                onClick = onToggleBookmark,
            ) {
                Icon(
                    imageVector = if (video.bookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                    contentDescription = stringResource(R.string.cd_bookmark),
                    tint = if (video.bookmarked) StarYellow else Color.White,
                    modifier = Modifier.size(23.dp),
                )
            }

            // Share Button
            DockActionButton(
                label = "Bagi",
                testTag = "video_share_button_${video.id}",
                onClick = onShare,
            ) {
                Icon(
                    imageVector = Icons.Filled.Share,
                    contentDescription = stringResource(R.string.cd_share),
                    tint = Color.White,
                    modifier = Modifier.size(22.dp),
                )
            }

            // Live Button Shortcut when live
            if (video.isLive) {
                DockActionButton(
                    label = "LIVE",
                    testTag = "video_live_shortcut_${video.id}",
                    onClick = onOpenLiveRoom,
                ) {
                    Icon(
                        imageVector = Icons.Filled.LiveTv,
                        contentDescription = "Masuk LIVE",
                        tint = BrandAqua,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            SpinningVinylDisc(
                avatarColors = video.avatarColors,
                isPlaying = isPlaying,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}

@Composable
private fun DockActionButton(
    label: String,
    testTag: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 4.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        icon()
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
    }
}

@Composable
fun ShoppableVideoProductCard(
    product: ProductItem,
    onClick: () -> Unit,
    onAddToCart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xD90E172A), Color(0xD91E293B))
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(listOf(StarYellow.copy(alpha = 0.8f), BrandPink.copy(alpha = 0.6f))),
                shape = RoundedCornerShape(18.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag("shoppable_product_card_${product.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(product.gradientColors)),
            contentAlignment = Alignment.Center,
        ) {
            Text(product.emoji, fontSize = 24.sp)
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.ShoppingBag,
                    contentDescription = stringResource(R.string.cd_product_bag),
                    tint = StarYellow,
                    modifier = Modifier.size(12.dp),
                )
                Text(
                    text = product.badge,
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .background(DiscountBg)
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                )
                Icon(Icons.Filled.Star, contentDescription = null, tint = StarYellow, modifier = Modifier.size(11.dp))
                Text(
                    text = product.rating.toString(),
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = product.name,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = formatIdr(product.priceIdr),
                    color = BrandAqua,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                if (product.originalPriceIdr > product.priceIdr) {
                    Text(
                        text = formatIdr(product.originalPriceIdr),
                        color = Color.White.copy(alpha = 0.55f),
                        fontSize = 10.sp,
                        textDecoration = TextDecoration.LineThrough,
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.linearGradient(listOf(StarYellow, Color(0xFFF97316))))
                .clickable(onClick = onAddToCart)
                .testTag("video_add_cart_${product.id}"),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.AddShoppingCart,
                contentDescription = stringResource(R.string.action_add_cart),
                tint = Color(0xFF0F172A),
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

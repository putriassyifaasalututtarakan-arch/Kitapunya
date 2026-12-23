package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.KlipKitaSampleData
import com.example.model.LiveGift
import com.example.model.LiveSeat
import com.example.model.ProductItem
import com.example.ui.theme.BrandAmber
import com.example.ui.theme.BrandAqua
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandEmerald
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandPink
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.StarYellow
import com.example.ui.util.formatIdr
import com.example.ui.util.formatIntId
import com.example.ui.util.formatPoints
import com.example.viewmodel.LiveRoomState
import kotlinx.coroutines.delay

@Composable
fun LiveRoomOverlay(
    liveRoom: LiveRoomState,
    userPointsBalance: Long,
    onClose: () -> Unit,
    onInviteGuest: () -> Unit,
    onRemoveGuest: (Int) -> Unit,
    onTapMagnet: () -> Unit,
    onSendChat: (String) -> Unit,
    onCyclePinnedProduct: () -> Unit,
    onAddToCart: (ProductItem) -> Unit,
    onOpenGiftSheet: () -> Unit,
    onCloseGiftSheet: () -> Unit,
    onSendGift: (LiveGift) -> Unit,
    onClearGiftBanner: () -> Unit,
    onOpenShopSheet: () -> Unit,
    onCloseShopSheet: () -> Unit,
    onOpenTopUp: () -> Unit,
) {
    BackHandler(enabled = liveRoom.isOpen) {
        when {
            liveRoom.showGiftSheet -> onCloseGiftSheet()
            liveRoom.showShopSheet -> onCloseShopSheet()
            else -> onClose()
        }
    }

    var chatDraft by remember { mutableStateOf("") }
    var magnetBurstVisible by remember { mutableStateOf(false) }
    val chatListState = rememberLazyListState()

    LaunchedEffect(liveRoom.chatMessages.size) {
        if (liveRoom.chatMessages.isNotEmpty()) {
            chatListState.animateScrollToItem(liveRoom.chatMessages.size - 1)
        }
    }

    LaunchedEffect(liveRoom.giftBannerText) {
        if (liveRoom.giftBannerText != null) {
            delay(2_600)
            onClearGiftBanner()
        }
    }

    LaunchedEffect(magnetBurstVisible) {
        if (magnetBurstVisible) {
            delay(450)
            magnetBurstVisible = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1A1040), Color(0xFF0A0D18), Color(0xFF07090E))
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar LIVE
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LivePillBadge(text = "LIVE")
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = liveRoom.title,
                        color = Color.White,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            Icon(Icons.Filled.Visibility, contentDescription = null, tint = BrandAqua, modifier = Modifier.size(13.dp))
                            Text(
                                text = formatIntId(liveRoom.viewers),
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Text(
                            text = "🪙 ${formatPoints(userPointsBalance)}",
                            color = StarYellow,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onOpenTopUp)
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .background(BrandEmerald)
                        .clickable(onClick = onOpenTopUp)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("live_topup_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("+ Top Up", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("live_close_button"),
                ) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cd_close), tint = Color.White)
                }
            }

            // Stage Info Bar: Magnet Counter & 10 Guest Slots
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.12f))
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text("✨ Magnet Pengunjung:", color = Color.White.copy(alpha = 0.9f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Text("${liveRoom.tapCount} tap", color = BrandAqua, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                }
                Text(
                    text = "Slot Tamu: ${liveRoom.seats.size}/10",
                    color = Color(0xFFF9A8D4),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(BrandPink.copy(alpha = 0.22f))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }

            // 10 Kursi Pengunjung LIVE Bersama (2 rows x 5 cols)
            LazyVerticalGrid(
                columns = GridCells.Fixed(5),
                contentPadding = PaddingValues(horizontal = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .testTag("live_seats_grid"),
            ) {
                items(10) { idx ->
                    val seat = liveRoom.seats.getOrNull(idx)
                    if (seat != null) {
                        LiveSeatTile(
                            seat = seat,
                            onRemove = { onRemoveGuest(seat.index) },
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .height(84.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.06f))
                                .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(14.dp))
                                .clickable(onClick = onInviteGuest),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Filled.Add, contentDescription = "Undang tamu", tint = Color.White.copy(alpha = 0.65f), modifier = Modifier.size(18.dp))
                                Text("#${idx + 1}", color = Color.White.copy(alpha = 0.55f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Pinned Live Shopping Product Card
            val activeProduct = liveRoom.pinnedProducts.getOrNull(liveRoom.activeProductIndex)
            if (activeProduct != null) {
                Box(modifier = Modifier.padding(horizontal = 10.dp)) {
                    ShoppableVideoProductCard(
                        product = activeProduct,
                        onClick = onOpenShopSheet,
                        onAddToCart = { onAddToCart(activeProduct) },
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Etalase LIVE (${liveRoom.pinnedProducts.size} produk)",
                        color = StarYellow,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable(onClick = onOpenShopSheet)
                            .padding(vertical = 2.dp),
                    )
                    Text(
                        text = "Ganti Produk ▸",
                        color = BrandAqua,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable(onClick = onCyclePinnedProduct)
                            .padding(vertical = 2.dp),
                    )
                }
            }

            // Live Stage Action Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LiveActionPill(
                    label = "Undang (${liveRoom.seats.size}/10)",
                    icon = Icons.Filled.PersonAdd,
                    colors = listOf(BrandBlue, Color(0xFF3B82F6)),
                    testTag = "live_invite_button",
                    onClick = onInviteGuest,
                )
                LiveActionPill(
                    label = "Tap Magnet",
                    icon = Icons.Filled.Favorite,
                    colors = listOf(BrandPink, Color(0xFFF43F5E)),
                    testTag = "live_magnet_button",
                    onClick = {
                        onTapMagnet()
                        magnetBurstVisible = true
                    },
                )
                LiveActionPill(
                    label = "Etalase (${liveRoom.pinnedProducts.size})",
                    icon = Icons.Filled.ShoppingBag,
                    colors = listOf(BrandEmerald, Color(0xFF0D9488)),
                    testTag = "live_shop_button",
                    onClick = onOpenShopSheet,
                )
                LiveActionPill(
                    label = "Gift (30)",
                    icon = Icons.Filled.CardGiftcard,
                    colors = listOf(BrandAmber, BrandOrange),
                    textColor = Color(0xFF0F172A),
                    testTag = "live_gift_button",
                    onClick = onOpenGiftSheet,
                )
            }

            // Live Chat List
            LazyColumn(
                state = chatListState,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                items(liveRoom.chatMessages, key = { it.id }) { msg ->
                    val bgColor = when {
                        msg.isGift -> BrandAmber.copy(alpha = 0.22f)
                        msg.isOrder -> BrandEmerald.copy(alpha = 0.22f)
                        msg.isSystem -> BrandBlue.copy(alpha = 0.18f)
                        else -> Color.White.copy(alpha = 0.08f)
                    }
                    Text(
                        text = buildAnnotatedString {
                            withStyle(
                                SpanStyle(
                                    color = when {
                                        msg.isGift -> StarYellow
                                        msg.isOrder -> Color(0xFF6EE7B7)
                                        msg.isSystem -> BrandAqua
                                        else -> Color(0xFF7DD3FC)
                                    },
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            ) {
                                append("${msg.user}: ")
                            }
                            withStyle(SpanStyle(color = Color.White)) {
                                append(msg.text)
                            }
                        },
                        fontSize = 12.5.sp,
                        lineHeight = 17.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(bgColor)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }

            // Emote Lucu Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.35f))
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                KlipKitaSampleData.liveEmotes.forEach { emote ->
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.12f))
                            .clickable { onSendChat(emote) }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(emote, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Chat Input Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.6f))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = chatDraft,
                    onValueChange = { chatDraft = it },
                    placeholder = { Text("Tulis komentar seru atau tanya produk...", fontSize = 12.sp, color = Color.White.copy(alpha = 0.5f)) },
                    singleLine = true,
                    shape = RoundedCornerShape(50),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = BrandPink,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
                        focusedContainerColor = Color.White.copy(alpha = 0.08f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.06f),
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("live_chat_input"),
                )
                IconButton(
                    onClick = {
                        if (chatDraft.isNotBlank()) {
                            onSendChat(chatDraft)
                            chatDraft = ""
                        }
                    },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(BrandPink)
                        .testTag("live_chat_send_button"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Kirim", tint = Color.White)
                }
            }
        }

        // Animated Gift Banner
        AnimatedVisibility(
            visible = liveRoom.giftBannerText != null,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 66.dp),
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(BrandAmber, BrandPink, BrandViolet)))
                    .border(1.5.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(50))
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(liveRoom.giftBannerEmoji.orEmpty(), fontSize = 24.sp)
                Text(
                    text = liveRoom.giftBannerText.orEmpty(),
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                )
            }
        }

        // Magnet Heart Burst
        AnimatedVisibility(
            visible = magnetBurstVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Text("🧲❤️✨", fontSize = 54.sp)
        }

        // 30 Unique Gifts Picker Overlay
        AnimatedVisibility(
            visible = liveRoom.showGiftSheet,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            LiveGiftPickerPanel(
                userPointsBalance = userPointsBalance,
                onSelectGift = onSendGift,
                onOpenTopUp = onOpenTopUp,
                onClose = onCloseGiftSheet,
            )
        }

        // Live Etalase Shop Overlay
        AnimatedVisibility(
            visible = liveRoom.showShopSheet,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            LiveShopEtalasePanel(
                products = liveRoom.pinnedProducts,
                onAddToCart = onAddToCart,
                onClose = onCloseShopSheet,
            )
        }
    }
}

@Composable
private fun LiveSeatTile(
    seat: LiveSeat,
    onRemove: () -> Unit,
) {
    val isHost = seat.role == "HOST"
    Box(
        modifier = Modifier
            .height(84.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = if (isHost) 0.16f else 0.1f))
            .border(
                width = if (isHost) 1.5.dp else 1.dp,
                color = if (isHost) StarYellow else Color.White.copy(alpha = 0.2f),
                shape = RoundedCornerShape(14.dp),
            )
            .padding(4.dp),
    ) {
        Text(
            text = if (isHost) "HOST" else "T${seat.index}",
            color = if (isHost) Color(0xFF0F172A) else Color.White,
            fontSize = 8.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier
                .align(Alignment.TopStart)
                .clip(RoundedCornerShape(4.dp))
                .background(if (isHost) StarYellow else BrandBlue)
                .padding(horizontal = 4.dp, vertical = 1.dp),
        )
        if (!isHost) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.55f))
                    .clickable(onClick = onRemove),
                contentAlignment = Alignment.Center,
            ) {
                Text("✕", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            }
        }
        Column(
            modifier = Modifier.align(Alignment.Center).padding(top = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(seat.emoji, fontSize = 24.sp)
            Text(
                text = seat.name.removePrefix("Host: "),
                color = Color.White,
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun LiveActionPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    colors: List<Color>,
    testTag: String,
    onClick: () -> Unit,
    textColor: Color = Color.White,
) {
    Row(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .background(Brush.horizontalGradient(colors))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(icon, contentDescription = label, tint = textColor, modifier = Modifier.size(16.dp))
        Text(label, color = textColor, fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
    }
}

@Composable
private fun LiveGiftPickerPanel(
    userPointsBalance: Long,
    onSelectGift: (LiveGift) -> Unit,
    onOpenTopUp: () -> Unit,
    onClose: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(420.dp)
            .navigationBarsPadding(),
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        color = Color(0xFF141826),
        tonalElevation = 8.dp,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text("🎁 Pilih Gift Unik (30 Item)", color = Color.White, style = MaterialTheme.typography.titleMedium)
                    Text("Saldo: 🪙 ${formatPoints(userPointsBalance)} poin", color = StarYellow, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        onClick = onOpenTopUp,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandEmerald),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text("Top Up", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = onClose) {
                        Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cd_close), tint = Color.White)
                    }
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(KlipKitaSampleData.liveGifts, key = { it.id }) { gift ->
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.07f))
                            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
                            .clickable { onSelectGift(gift) }
                            .padding(vertical = 10.dp, horizontal = 6.dp)
                            .testTag("gift_item_${gift.id}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(gift.icon, fontSize = 26.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = gift.name,
                            color = Color.White,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "🪙 ${formatPoints(gift.pricePoints)}",
                            color = StarYellow,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveShopEtalasePanel(
    products: List<ProductItem>,
    onAddToCart: (ProductItem) -> Unit,
    onClose: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(360.dp)
            .navigationBarsPadding(),
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        color = Color(0xFF141826),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("🛍️ Etalase Promo LIVE (${products.size})", color = Color.White, style = MaterialTheme.typography.titleMedium)
                IconButton(onClick = onClose) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cd_close), tint = Color.White)
                }
            }
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(products, key = { it.id }) { p ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Brush.linearGradient(p.gradientColors)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(p.emoji, fontSize = 26.sp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(p.name, color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("Stok sisa ${p.stockLeft} • Terjual ${p.soldCount}", color = Color.White.copy(alpha = 0.65f), fontSize = 10.5.sp)
                            Text(formatIdr(p.priceIdr), color = BrandAqua, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Button(
                            onClick = { onAddToCart(p) },
                            colors = ButtonDefaults.buttonColors(containerColor = StarYellow),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Icon(Icons.Filled.AddShoppingCart, contentDescription = null, tint = Color(0xFF0F172A), modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("CO", color = Color(0xFF0F172A), fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

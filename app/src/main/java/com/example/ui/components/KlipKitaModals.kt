package com.example.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.KlipKitaSampleData
import com.example.model.CartItem
import com.example.model.NotificationItem
import com.example.model.ProductItem
import com.example.model.VideoPost
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandEmerald
import com.example.ui.theme.BrandPink
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.DiscountBg
import com.example.ui.theme.KlipKitaThemeTokens
import com.example.ui.theme.StarYellow
import com.example.ui.theme.ThemePalettePresets
import com.example.ui.util.formatIdr
import com.example.ui.util.formatPoints

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsBottomSheet(
    video: VideoPost,
    onDismiss: () -> Unit,
    onSubmitComment: (String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var draft by remember { mutableStateOf("") }
    val extra = KlipKitaThemeTokens.extra

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 320.dp, max = 520.dp)
                .imePadding()
                .padding(horizontal = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("${video.comments.size} Komentar", style = MaterialTheme.typography.titleLarge)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cd_close))
                }
            }
            HorizontalDivider(color = extra.glassBorder)

            if (video.comments.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Belum ada komentar. Jadilah yang pertama! 💬",
                        style = MaterialTheme.typography.bodyMedium,
                        color = extra.mutedText,
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    items(video.comments, key = { it.id }) { c ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(BrandViolet, BrandPink))),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    c.user.removePrefix("@").take(2).uppercase(),
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(c.user, style = MaterialTheme.typography.labelLarge)
                                    Text(c.time, style = MaterialTheme.typography.labelSmall, color = extra.mutedText)
                                }
                                Text(c.text, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Tulis komentar seru...") },
                    singleLine = true,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f).testTag("comment_input"),
                )
                IconButton(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onSubmitComment(draft)
                            draft = ""
                        }
                    },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(BrandPink)
                        .testTag("comment_send_button"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Kirim komentar", tint = Color.White)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailSheet(
    product: ProductItem,
    onDismiss: () -> Unit,
    onAddToCart: (ProductItem) -> Unit,
    onBuyNow: (ProductItem) -> Unit,
) {
    val extra = KlipKitaThemeTokens.extra
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(product.gradientColors)),
                contentAlignment = Alignment.Center,
            ) {
                Text(product.emoji, fontSize = 72.sp)
                Text(
                    text = product.badge,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(DiscountBg)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
                Text(
                    text = "Stok sisa ${product.stockLeft}",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.55f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = formatIdr(product.priceIdr),
                    style = MaterialTheme.typography.headlineSmall,
                    color = extra.brandCyan,
                )
                Text(
                    text = formatIdr(product.originalPriceIdr),
                    style = MaterialTheme.typography.bodyMedium,
                    color = extra.mutedText,
                    textDecoration = TextDecoration.LineThrough,
                )
                Text(
                    text = "-${product.discountPercent}%",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(DiscountBg)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }

            Text(product.name, style = MaterialTheme.typography.titleLarge)

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Filled.Star, contentDescription = null, tint = StarYellow, modifier = Modifier.size(16.dp))
                Text("${product.rating}", fontWeight = FontWeight.Bold)
                Text("• ${product.soldCount} terjual", color = extra.mutedText, fontSize = 12.sp)
                Text("• ${product.sellerName}", color = extra.brandCyan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }

            Text(
                text = product.description.ifBlank { "Produk pilihan kreator KlipKita dengan garansi kualitas & pengiriman cepat." },
                style = MaterialTheme.typography.bodyMedium,
                color = extra.mutedText,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = { onAddToCart(product) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).testTag("detail_add_cart_button"),
                ) {
                    Icon(Icons.Filled.AddShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("+ Keranjang", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { onBuyNow(product) },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPink),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).testTag("detail_buy_now_button"),
                ) {
                    Text("Beli Sekarang", color = Color.White, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartCheckoutSheet(
    cart: List<CartItem>,
    subtotalIdr: Long,
    selectedPaymentMethod: String,
    onDismiss: () -> Unit,
    onUpdateQty: (String, Int) -> Unit,
    onRemoveItem: (String) -> Unit,
    onSelectPayment: (String) -> Unit,
    onCheckout: () -> Unit,
) {
    val extra = KlipKitaThemeTokens.extra
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 320.dp, max = 560.dp)
                .padding(horizontal = 16.dp)
                .padding(bottom = 20.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("🛒 Keranjang Belanja (${cart.sumOf { it.quantity }})", style = MaterialTheme.typography.titleLarge)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cd_close))
                }
            }
            HorizontalDivider(color = extra.glassBorder)

            if (cart.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🛍️", fontSize = 48.sp)
                        Spacer(Modifier.height(6.dp))
                        Text("Keranjangmu masih kosong", style = MaterialTheme.typography.titleMedium)
                        Text("Yuk belanja produk promo di video & LIVE!", style = MaterialTheme.typography.bodySmall, color = extra.mutedText)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    items(cart, key = { it.product.id }) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Brush.linearGradient(item.product.gradientColors)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(item.product.emoji, fontSize = 26.sp)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    item.product.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(formatIdr(item.product.priceIdr), color = extra.brandCyan, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.surface)
                                            .clickable { onUpdateQty(item.product.id, -1) },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(Icons.Filled.Remove, contentDescription = "Kurang", modifier = Modifier.size(16.dp))
                                    }
                                    Text("${item.quantity}", fontWeight = FontWeight.ExtraBold)
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.surface)
                                            .clickable { onUpdateQty(item.product.id, 1) },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = "Tambah", modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                            IconButton(onClick = { onRemoveItem(item.product.id) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Hapus", tint = BrandPink)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))
                Text("Metode Pembayaran", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    KlipKitaSampleData.paymentMethods.forEach { method ->
                        val selected = method == selectedPaymentMethod
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) BrandEmerald.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant)
                                .border(
                                    width = 1.dp,
                                    color = if (selected) BrandEmerald else extra.glassBorder,
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .clickable { onSelectPayment(method) }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = method,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) BrandEmerald else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text("Total Bayar", style = MaterialTheme.typography.labelSmall, color = extra.mutedText)
                        Text(formatIdr(subtotalIdr), style = MaterialTheme.typography.titleLarge, color = extra.brandCyan)
                    }
                    Button(
                        onClick = onCheckout,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPink),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("checkout_submit_button"),
                    ) {
                        Text("Checkout Sekarang", color = Color.White, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
fun UploadVideoDialog(
    onDismiss: () -> Unit,
    onSubmit: (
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
    ) -> Unit,
) {
    val extra = KlipKitaThemeTokens.extra
    var caption by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Produk Video") }
    var audio by remember { mutableStateOf("Suara asli - @andikreator") }
    var selectedPaletteIndex by remember { mutableIntStateOf(0) }
    var selectedEmoji by remember { mutableStateOf("🛍️") }
    var includeProduct by remember { mutableStateOf(true) }
    var productName by remember { mutableStateOf("") }
    var productPrice by remember { mutableStateOf("125000") }
    var productDiscount by remember { mutableStateOf("25") }
    var isLiveNow by remember { mutableStateOf(false) }

    val emojis = listOf("🛍️", "☕", "🎧", "🧥", "📱", "🍜", "🎮", "✨", "🌿", "📚")
    val quickCategories = listOf("Produk Video", "Kuliner", "Teknologi", "Gaya Hidup", "Musik", "Komedi", "Ruang Game", "Tabiat Unik")

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 20.dp),
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text("Unggah Video & Produk", style = MaterialTheme.typography.titleLarge)
                        Text("Langsung tampil di feed Untuk Anda & Etalase", style = MaterialTheme.typography.labelSmall, color = extra.mutedText)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cd_close))
                    }
                }

                // Preview & Theme Picker
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.linearGradient(ThemePalettePresets[selectedPaletteIndex])),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(selectedEmoji, fontSize = 44.sp)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    ThemePalettePresets.forEachIndexed { idx, colors ->
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(colors))
                                .border(
                                    width = if (idx == selectedPaletteIndex) 3.dp else 1.dp,
                                    color = if (idx == selectedPaletteIndex) Color.White else Color.Transparent,
                                    shape = CircleShape,
                                )
                                .clickable { selectedPaletteIndex = idx },
                        )
                    }
                }

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    emojis.forEach { em ->
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (em == selectedEmoji) BrandBlue.copy(alpha = 0.25f)
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .clickable { selectedEmoji = em },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(em, fontSize = 20.sp)
                        }
                    }
                }

                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    label = { Text("Caption & Hashtag") },
                    placeholder = { Text("Ceritakan video / promo produkmu... #klipkita") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("upload_caption_input"),
                )

                Text("Kategori", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    quickCategories.forEach { cat ->
                        val selected = cat == category
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .background(if (selected) BrandViolet else MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { category = cat }
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(cat, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }

                OutlinedTextField(
                    value = audio,
                    onValueChange = { audio = it },
                    label = { Text("Audio / Lagu") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                // Toggle Tautkan Produk Jualan
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Tautkan Produk Jualan 🛍️", style = MaterialTheme.typography.titleSmall)
                        Text("Tampilkan kartu harga & tombol keranjang", style = MaterialTheme.typography.labelSmall, color = extra.mutedText)
                    }
                    Switch(
                        checked = includeProduct,
                        onCheckedChange = { includeProduct = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = BrandPink),
                    )
                }

                if (includeProduct) {
                    OutlinedTextField(
                        value = productName,
                        onValueChange = { productName = it },
                        label = { Text("Nama Produk") },
                        placeholder = { Text("Contoh: Tumbler Aurora LED 500ml") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("upload_product_name_input"),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = productPrice,
                            onValueChange = { productPrice = it },
                            label = { Text("Harga (Rp)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = productDiscount,
                            onValueChange = { productDiscount = it },
                            label = { Text("Diskon (%)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(0.7f),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Tandai sebagai LIVE Jualan", style = MaterialTheme.typography.titleSmall)
                    Switch(
                        checked = isLiveNow,
                        onCheckedChange = { isLiveNow = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = BrandPink),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)) {
                        Text("Batal", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            if (caption.isNotBlank()) {
                                onSubmit(
                                    caption,
                                    category,
                                    audio,
                                    ThemePalettePresets[selectedPaletteIndex],
                                    selectedEmoji,
                                    includeProduct,
                                    productName,
                                    productPrice,
                                    productDiscount,
                                    isLiveNow,
                                )
                            }
                        },
                        enabled = caption.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPink),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1.4f).testTag("upload_submit_button"),
                    ) {
                        Text("Posting Sekarang", color = Color.White, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
fun TopUpPointsDialog(
    selectedPayment: String,
    onSelectPayment: (String) -> Unit,
    onBuyPoints: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF141826),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("💳 Top Up Poin Gift", color = Color.White, style = MaterialTheme.typography.titleLarge)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cd_close), tint = Color.White)
                    }
                }

                Text("Pilih Metode Pembayaran", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                val methods = KlipKitaSampleData.paymentMethods
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    methods.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            pair.forEach { method ->
                                val selected = method == selectedPayment
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (selected) BrandEmerald.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.08f))
                                        .border(1.dp, if (selected) BrandEmerald else Color.White.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                                        .clickable { onSelectPayment(method) }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        method,
                                        color = if (selected) Color(0xFF6EE7B7) else Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }
                }

                Text("Pilih Paket Poin", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                val bundles = listOf(
                    1_000L to "Rp1.000",
                    50_000L to "Rp49.000",
                    1_000_000L to "Rp950.000",
                    10_000_000L to "Rp9.000.000",
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    bundles.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            pair.forEach { (pts, price) ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color.White.copy(alpha = 0.08f))
                                        .border(1.dp, StarYellow.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                                        .clickable { onBuyPoints(pts) }
                                        .padding(10.dp),
                                ) {
                                    Text("${formatPoints(pts)} Poin", color = StarYellow, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                                    Text(price, color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsSheet(
    notifications: List<NotificationItem>,
    onDismiss: () -> Unit,
) {
    val extra = KlipKitaThemeTokens.extra
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Notifikasi & Pesanan", style = MaterialTheme.typography.titleLarge)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cd_close))
                }
            }
            notifications.forEach { n ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(n.emoji, fontSize = 24.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(n.title, style = MaterialTheme.typography.titleSmall)
                        Text(n.subtitle, style = MaterialTheme.typography.bodySmall, color = extra.mutedText)
                    }
                    Text(n.time, style = MaterialTheme.typography.labelSmall, color = extra.brandCyan)
                }
            }
        }
    }
}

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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.EarningsState
import com.example.model.ProductItem
import com.example.model.ProfileTab
import com.example.model.UserProfile
import com.example.model.UserSettings
import com.example.model.VideoPost
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandEmerald
import com.example.ui.theme.BrandPink
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.KlipKitaThemeTokens
import com.example.ui.theme.StarYellow
import com.example.ui.util.formatCompactNumber
import com.example.ui.util.formatIdr

@Composable
fun ProfileScreen(
    profile: UserProfile,
    earnings: EarningsState,
    videos: List<VideoPost>,
    products: List<ProductItem>,
    selectedTab: ProfileTab,
    isDarkTheme: Boolean,
    onSelectTab: (ProfileTab) -> Unit,
    onOpenUpload: () -> Unit,
    onWithdrawEarnings: () -> Unit,
    onShareProfile: () -> Unit,
    onToggleTheme: () -> Unit,
    onSaveProfile: (String, String, String, String) -> Unit,
    onUpdateSettings: ((UserSettings) -> UserSettings) -> Unit,
    onVideoClick: (String) -> Unit,
    onProductClick: (ProductItem) -> Unit,
    onShowToast: (String) -> Unit,
    onSignOut: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val extra = KlipKitaThemeTokens.extra

    LazyColumn(
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        // Profile Header Card
        item {
            GlassSurface(shape = RoundedCornerShape(26.dp)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(listOf(BrandBlue, BrandCyan, BrandViolet))
                            )
                            .padding(3.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        BluePhoenixLogo(size = 84.dp)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(profile.handle, style = MaterialTheme.typography.headlineSmall)
                        VerifiedBadge(size = 18.dp)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = profile.bio,
                        style = MaterialTheme.typography.bodyMedium,
                        color = extra.mutedText,
                    )
                    Text(
                        text = profile.link,
                        style = MaterialTheme.typography.labelLarge,
                        color = extra.brandCyan,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    Spacer(Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        ProfileStatColumn("12", "Mengikuti")
                        ProfileStatColumn(formatCompactNumber(earnings.followers), "Pengikut")
                        ProfileStatColumn(formatCompactNumber(earnings.totalLikes), "Suka")
                        ProfileStatColumn("${earnings.soldProductsCount}", "Terjual")
                    }

                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = onOpenUpload,
                            colors = ButtonDefaults.buttonColors(containerColor = BrandPink),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).testTag("profile_upload_button"),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Unggah Video", fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { onSelectTab(ProfileTab.ACCOUNT) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).testTag("profile_edit_button"),
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Edit Profil", fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onShareProfile,
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = "Bagikan profil", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // KlipKita Creator Earnings Card (Rp)
        item {
            GlassSurface(shape = RoundedCornerShape(24.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Brush.linearGradient(listOf(BrandEmerald, Color(0xFF059669)))),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("Rp", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Hasil Poin & Penghasilan", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "1.000 follow = Rp16rb • 20rb like = Rp16rb • 5 jam live = Rp16rb",
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.mutedText,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text("Total Estimasi", style = MaterialTheme.typography.labelMedium, color = extra.mutedText)
                            Text(
                                text = formatIdr(earnings.totalIdr),
                                style = MaterialTheme.typography.headlineSmall,
                                color = extra.brandEmerald,
                            )
                        }
                        Button(
                            onClick = onWithdrawEarnings,
                            colors = ButtonDefaults.buttonColors(containerColor = BrandEmerald),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("profile_withdraw_button"),
                        ) {
                            Text("Tarik Rp", color = Color.White, fontWeight = FontWeight.ExtraBold)
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            EarningMiniCard(
                                label = "Poin Follow",
                                value = formatIdr(earnings.followIdr),
                                subtitle = "${formatCompactNumber(earnings.followers)} follow",
                                modifier = Modifier.weight(1f),
                            )
                            EarningMiniCard(
                                label = "Poin Like",
                                value = formatIdr(earnings.likeIdr),
                                subtitle = "${formatCompactNumber(earnings.totalLikes)} like",
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            EarningMiniCard(
                                label = "Durasi LIVE",
                                value = formatIdr(earnings.liveIdr),
                                subtitle = "${earnings.liveHours} jam live",
                                modifier = Modifier.weight(1f),
                            )
                            EarningMiniCard(
                                label = "Gift & Komisi",
                                value = formatIdr(earnings.giftIdr + earnings.productCommissionIdr),
                                subtitle = "Gift + ${earnings.soldProductsCount} jualan",
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }

        // Profile Tabs
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ProfileTabChip("Video Saya", selectedTab == ProfileTab.MY_VIDEOS) { onSelectTab(ProfileTab.MY_VIDEOS) }
                ProfileTabChip("Produk Toko", selectedTab == ProfileTab.PRODUCTS) { onSelectTab(ProfileTab.PRODUCTS) }
                ProfileTabChip("Disukai", selectedTab == ProfileTab.LIKED) { onSelectTab(ProfileTab.LIKED) }
                ProfileTabChip("Tersimpan", selectedTab == ProfileTab.SAVED) { onSelectTab(ProfileTab.SAVED) }
                ProfileTabChip("Akun & Tema", selectedTab == ProfileTab.ACCOUNT) { onSelectTab(ProfileTab.ACCOUNT) }
            }
        }

        // Tab Body
        item {
            when (selectedTab) {
                ProfileTab.MY_VIDEOS -> ProfileVideoGrid(
                    list = videos.filter { it.isMine },
                    emptyText = "Belum ada video unggahanmu.",
                    onVideoClick = onVideoClick,
                )
                ProfileTab.LIKED -> ProfileVideoGrid(
                    list = videos.filter { it.liked },
                    emptyText = "Belum ada video yang kamu sukai.",
                    onVideoClick = onVideoClick,
                )
                ProfileTab.SAVED -> ProfileVideoGrid(
                    list = videos.filter { it.bookmarked },
                    emptyText = "Belum ada video tersimpan.",
                    onVideoClick = onVideoClick,
                )
                ProfileTab.PRODUCTS -> ProfileProductGrid(
                    products = products,
                    onProductClick = onProductClick,
                )
                ProfileTab.ACCOUNT -> ProfileAccountSettingsSection(
                    profile = profile,
                    isDarkTheme = isDarkTheme,
                    onSaveProfile = onSaveProfile,
                    onUpdateSettings = onUpdateSettings,
                    onToggleTheme = onToggleTheme,
                    onShowToast = onShowToast,
                    onSignOut = onSignOut,
                )
            }
        }
    }
}

@Composable
private fun ProfileStatColumn(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = KlipKitaThemeTokens.extra.mutedText)
    }
}

@Composable
private fun EarningMiniCard(
    label: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    val extra = KlipKitaThemeTokens.extra
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
            .border(1.dp, extra.glassBorder, RoundedCornerShape(16.dp))
            .padding(12.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = extra.mutedText)
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, maxLines = 1)
        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = extra.brandEmerald, maxLines = 1)
    }
}

@Composable
private fun ProfileTabChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val extra = KlipKitaThemeTokens.extra
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .background(
                if (selected) Brush.horizontalGradient(listOf(BrandPink, BrandViolet))
                else Brush.horizontalGradient(listOf(extra.glassSurface, extra.glassSurface))
            )
            .border(1.dp, extra.glassBorder, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun ProfileVideoGrid(
    list: List<VideoPost>,
    emptyText: String,
    onVideoClick: (String) -> Unit,
) {
    if (list.isEmpty()) {
        GlassSurface(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = emptyText,
                style = MaterialTheme.typography.bodyMedium,
                color = KlipKitaThemeTokens.extra.mutedText,
                modifier = Modifier.padding(24.dp),
            )
        }
        return
    }
    val rows = (list.size + 2) / 3
    val gridHeight = (rows * 154).dp
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        userScrollEnabled = false,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth().height(gridHeight),
    ) {
        items(list, key = { it.id }) { v ->
            Box(
                modifier = Modifier
                    .aspectRatio(0.76f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(v.gradientColors))
                    .clickable { onVideoClick(v.id) },
            ) {
                Text(v.visualEmoji, fontSize = 36.sp, modifier = Modifier.align(Alignment.Center))
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.Black.copy(alpha = 0.55f))
                        .padding(horizontal = 5.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Icon(Icons.Filled.Favorite, contentDescription = null, tint = BrandPink, modifier = Modifier.size(10.dp))
                    Text(formatCompactNumber(v.likes), color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ProfileProductGrid(
    products: List<ProductItem>,
    onProductClick: (ProductItem) -> Unit,
) {
    val rows = (products.size + 1) / 2
    val gridHeight = (rows * 164).dp
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        userScrollEnabled = false,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth().height(gridHeight),
    ) {
        items(products, key = { it.id }) { p ->
            GlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(154.dp)
                    .clickable { onProductClick(p) },
                shape = RoundedCornerShape(18.dp),
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(74.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.linearGradient(p.gradientColors)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(p.emoji, fontSize = 32.sp)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(p.name, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Filled.ShoppingBag, contentDescription = null, tint = StarYellow, modifier = Modifier.size(12.dp))
                        Text(formatIdr(p.priceIdr), color = KlipKitaThemeTokens.extra.brandCyan, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Text("Stok ${p.stockLeft} • Terjual ${p.soldCount}", fontSize = 10.sp, color = KlipKitaThemeTokens.extra.mutedText)
                }
            }
        }
    }
}

@Composable
private fun ProfileAccountSettingsSection(
    profile: UserProfile,
    isDarkTheme: Boolean,
    onSaveProfile: (String, String, String, String) -> Unit,
    onUpdateSettings: ((UserSettings) -> UserSettings) -> Unit,
    onToggleTheme: () -> Unit,
    onShowToast: (String) -> Unit,
    onSignOut: () -> Unit,
) {
    var name by remember(profile.name) { mutableStateOf(profile.name) }
    var handle by remember(profile.handle) { mutableStateOf(profile.handle) }
    var bio by remember(profile.bio) { mutableStateOf(profile.bio) }
    var link by remember(profile.link) { mutableStateOf(profile.link) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GlassSurface(shape = RoundedCornerShape(22.dp)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Edit Profil", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Tampilan") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = handle, onValueChange = { handle = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = link, onValueChange = { link = it }, label = { Text("Tautan Toko / Sosial") }, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = { onSaveProfile(name, handle, bio, link) },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPink),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.align(Alignment.End).testTag("save_profile_button"),
                ) {
                    Text("Simpan Perubahan", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        GlassSurface(shape = RoundedCornerShape(22.dp)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Tampilan & Preferensi", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(if (isDarkTheme) Icons.Filled.DarkMode else Icons.Filled.LightMode, contentDescription = null, tint = BrandViolet)
                        Column {
                            Text("Tema Aurora Gelap", style = MaterialTheme.typography.titleSmall)
                            Text("Beralih mode gelap & terang", style = MaterialTheme.typography.labelSmall, color = KlipKitaThemeTokens.extra.mutedText)
                        }
                    }
                    Switch(
                        checked = isDarkTheme,
                        onCheckedChange = { onToggleTheme() },
                        colors = SwitchDefaults.colors(checkedTrackColor = BrandPink),
                        modifier = Modifier.testTag("theme_switch"),
                    )
                }
                HorizontalDivider(color = KlipKitaThemeTokens.extra.glassBorder)
                SettingToggleRow(
                    title = "Putar Otomatis Feed",
                    desc = "Video langsung aktif saat digulir",
                    checked = profile.settings.autoPlay,
                    onChange = { onUpdateSettings { s -> s.copy(autoPlay = !s.autoPlay) } },
                )
                SettingToggleRow(
                    title = "Izinkan Komentar",
                    desc = "Penonton bisa berkomentar & tanya produk",
                    checked = profile.settings.allowComments,
                    onChange = { onUpdateSettings { s -> s.copy(allowComments = !s.allowComments) } },
                )
                SettingToggleRow(
                    title = "Notifikasi Pesanan",
                    desc = "Info instan saat ada checkout masuk",
                    checked = profile.settings.notifOrders,
                    onChange = { onUpdateSettings { s -> s.copy(notifOrders = !s.notifOrders) } },
                )
                SettingToggleRow(
                    title = "Akun Privat",
                    desc = "Hanya pengikut yang melihat videomu",
                    checked = profile.settings.privateAccount,
                    onChange = { onUpdateSettings { s -> s.copy(privateAccount = !s.privateAccount) } },
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = { onShowToast("Cache aplikasi dibersihkan (24 MB)") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Bersihkan Cache", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onSignOut,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPink.copy(alpha = 0.16f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("sign_out_button"),
                    ) {
                        Text("Keluar", color = BrandPink, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    desc: String,
    checked: Boolean,
    onChange: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(desc, style = MaterialTheme.typography.labelSmall, color = KlipKitaThemeTokens.extra.mutedText)
        }
        Switch(
            checked = checked,
            onCheckedChange = { onChange() },
            colors = SwitchDefaults.colors(checkedTrackColor = BrandPink),
        )
    }
}

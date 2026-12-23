package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppScreen
import com.example.model.SuggestedAccount
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandLiveRed
import com.example.ui.theme.BrandPink
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.KlipKitaThemeTokens

@Composable
fun FloatingGlassHeader(
    searchQuery: String,
    cartCount: Int,
    notifCount: Int,
    onLogoClick: () -> Unit,
    onSearchChange: (String) -> Unit,
    onCartClick: () -> Unit,
    onNotifClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = KlipKitaThemeTokens.extra
    GlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .shadow(12.dp, RoundedCornerShape(22.dp), ambientColor = BrandBlue.copy(alpha = 0.25f)),
        shape = RoundedCornerShape(22.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onLogoClick)
                    .padding(horizontal = 4.dp, vertical = 4.dp)
                    .testTag("header_logo_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                BluePhoenixLogo(size = 34.dp)
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        brush = Brush.horizontalGradient(
                            if (extra.isDark) listOf(BrandCyan, BrandBlue, Color.White)
                            else listOf(BrandBlue, BrandViolet, BrandPink)
                        ),
                    ),
                    maxLines = 1,
                )
            }

            // Compact Search Bar
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.78f))
                    .border(1.dp, extra.glassBorder, RoundedCornerShape(50))
                    .padding(start = 12.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = stringResource(R.string.cd_search),
                    tint = extra.brandCyan,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = stringResource(R.string.search_placeholder),
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.mutedText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                        ),
                        cursorBrush = SolidColor(extra.brandCyan),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_input"),
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(32.dp)
                            .clip(CircleShape)
                            .clickable { onSearchChange("") }
                            .testTag("search_clear_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.cd_clear_search),
                            tint = extra.mutedText,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }

            // Shopping Cart button with badge
            Box(contentAlignment = Alignment.Center) {
                IconButton(
                    onClick = onCartClick,
                    modifier = Modifier.testTag("header_cart_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.ShoppingCart,
                        contentDescription = stringResource(R.string.cd_cart),
                        tint = extra.brandAmber,
                        modifier = Modifier.size(22.dp),
                    )
                }
                if (cartCount > 0) {
                    BadgeCount(
                        count = cartCount,
                        color = BrandPink,
                        modifier = Modifier.align(Alignment.TopEnd).offset(x = (-6).dp, y = 6.dp),
                    )
                }
            }

            // Notification Bell with badge
            Box(contentAlignment = Alignment.Center) {
                IconButton(
                    onClick = onNotifClick,
                    modifier = Modifier.testTag("header_notif_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Notifications,
                        contentDescription = stringResource(R.string.cd_notifications),
                        tint = extra.brandCyan,
                        modifier = Modifier.size(22.dp),
                    )
                }
                if (notifCount > 0) {
                    BadgeCount(
                        count = notifCount,
                        color = BrandLiveRed,
                        modifier = Modifier.align(Alignment.TopEnd).offset(x = (-6).dp, y = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun BadgeCount(
    count: Int,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .height(17.dp)
            .clip(CircleShape)
            .background(color)
            .border(1.dp, MaterialTheme.colorScheme.surface, CircleShape)
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (count > 99) "99+" else count.toString(),
            color = Color.White,
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

@Composable
fun FloatingBottomNavBar(
    currentScreen: AppScreen,
    onNavigate: (AppScreen) -> Unit,
    onUploadClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        GlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(16.dp, RoundedCornerShape(28.dp), ambientColor = BrandBlue.copy(alpha = 0.35f)),
            shape = RoundedCornerShape(28.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround,
            ) {
                BottomNavItem(
                    label = stringResource(R.string.nav_for_you),
                    selected = currentScreen == AppScreen.FOR_YOU || currentScreen == AppScreen.FOLLOWING,
                    selectedIcon = Icons.Filled.Home,
                    unselectedIcon = Icons.Outlined.Home,
                    onClick = { onNavigate(AppScreen.FOR_YOU) },
                    testTag = "nav_home_button",
                    modifier = Modifier.weight(1f),
                )
                BottomNavItem(
                    label = stringResource(R.string.nav_explore),
                    selected = currentScreen == AppScreen.EXPLORE,
                    selectedIcon = Icons.Filled.Explore,
                    unselectedIcon = Icons.Outlined.Explore,
                    onClick = { onNavigate(AppScreen.EXPLORE) },
                    testTag = "nav_explore_button",
                    modifier = Modifier.weight(1f),
                )

                // Signature KlipKita Center Create / Jual Button
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .padding(horizontal = 4.dp)
                        .height(48.dp)
                        .width(58.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(listOf(BrandCyan, BrandBlue, BrandViolet, BrandPink))
                        )
                        .border(1.5.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                        .clickable(onClick = onUploadClick)
                        .testTag("nav_upload_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = stringResource(R.string.nav_upload),
                        tint = Color.White,
                        modifier = Modifier.size(28.dp),
                    )
                }

                BottomNavItem(
                    label = stringResource(R.string.nav_live),
                    selected = currentScreen == AppScreen.LIVE_HUB,
                    selectedIcon = Icons.Filled.LiveTv,
                    unselectedIcon = Icons.Outlined.LiveTv,
                    showLiveDot = true,
                    onClick = { onNavigate(AppScreen.LIVE_HUB) },
                    testTag = "nav_live_button",
                    modifier = Modifier.weight(1f),
                )
                BottomNavItem(
                    label = stringResource(R.string.nav_profile),
                    selected = currentScreen == AppScreen.PROFILE,
                    selectedIcon = Icons.Filled.Person,
                    unselectedIcon = Icons.Outlined.Person,
                    onClick = { onNavigate(AppScreen.PROFILE) },
                    testTag = "nav_profile_button",
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    showLiveDot: Boolean = false,
) {
    val extra = KlipKitaThemeTokens.extra
    val iconColor by animateColorAsState(
        targetValue = if (selected) extra.brandCyan else extra.mutedText,
        animationSpec = spring(),
        label = "navIconColor",
    )

    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (selected) Brush.linearGradient(
                    listOf(BrandBlue.copy(alpha = 0.24f), BrandViolet.copy(alpha = 0.16f))
                ) else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
            )
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 2.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box {
            Icon(
                imageVector = if (selected) selectedIcon else unselectedIcon,
                contentDescription = label,
                tint = iconColor,
                modifier = Modifier.size(22.dp),
            )
            if (showLiveDot) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 3.dp, y = (-2).dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(BrandLiveRed)
                        .border(1.dp, MaterialTheme.colorScheme.surface, CircleShape),
                )
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = iconColor,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun AdaptiveSidebarRail(
    currentScreen: AppScreen,
    isDarkTheme: Boolean,
    suggestedAccounts: List<SuggestedAccount>,
    onNavigate: (AppScreen) -> Unit,
    onUploadClick: () -> Unit,
    onToggleTheme: () -> Unit,
    onToggleSuggestedFollow: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = KlipKitaThemeTokens.extra
    GlassSurface(
        modifier = modifier
            .width(228.dp)
            .fillMaxHeight()
            .padding(start = 10.dp, top = 6.dp, bottom = 10.dp),
        shape = RoundedCornerShape(24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            SidebarNavItem(
                label = stringResource(R.string.nav_for_you),
                icon = Icons.Filled.Home,
                accent = BrandPink,
                selected = currentScreen == AppScreen.FOR_YOU,
                onClick = { onNavigate(AppScreen.FOR_YOU) },
            )
            SidebarNavItem(
                label = stringResource(R.string.nav_following),
                icon = Icons.Filled.People,
                accent = BrandCyan,
                selected = currentScreen == AppScreen.FOLLOWING,
                onClick = { onNavigate(AppScreen.FOLLOWING) },
            )
            SidebarNavItem(
                label = stringResource(R.string.nav_explore),
                icon = Icons.Filled.Explore,
                accent = extra.brandEmerald,
                selected = currentScreen == AppScreen.EXPLORE,
                onClick = { onNavigate(AppScreen.EXPLORE) },
            )
            SidebarNavItem(
                label = stringResource(R.string.nav_live),
                icon = Icons.Filled.LiveTv,
                accent = BrandLiveRed,
                selected = currentScreen == AppScreen.LIVE_HUB,
                trailingBadge = "ON",
                onClick = { onNavigate(AppScreen.LIVE_HUB) },
            )
            SidebarNavItem(
                label = stringResource(R.string.nav_upload),
                icon = Icons.Filled.Add,
                accent = BrandBlue,
                selected = false,
                onClick = onUploadClick,
            )
            SidebarNavItem(
                label = stringResource(R.string.nav_profile),
                icon = Icons.Filled.Person,
                accent = extra.brandAmber,
                selected = currentScreen == AppScreen.PROFILE,
                onClick = { onNavigate(AppScreen.PROFILE) },
            )
            SidebarNavItem(
                label = if (isDarkTheme) "Tema: Gelap" else "Tema: Terang",
                icon = if (isDarkTheme) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                accent = BrandViolet,
                selected = false,
                onClick = onToggleTheme,
            )

            Box(
                modifier = Modifier
                    .padding(vertical = 8.dp)
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(extra.glassBorder),
            )

            Text(
                text = "Akun yang disarankan",
                style = MaterialTheme.typography.labelMedium,
                color = extra.mutedText,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )

            suggestedAccounts.take(4).forEach { acc ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onToggleSuggestedFollow(acc.id) }
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(acc.avatarColors)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(acc.initials, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = acc.handle,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = acc.specialty,
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.mutedText,
                            maxLines = 1,
                        )
                    }
                    Text(
                        text = if (acc.followed) "✓" else "+",
                        color = if (acc.followed) extra.brandEmerald else BrandPink,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun SidebarNavItem(
    label: String,
    icon: ImageVector,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit,
    trailingBadge: String? = null,
) {
    val extra = KlipKitaThemeTokens.extra
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (selected) Brush.horizontalGradient(
                    listOf(BrandBlue.copy(alpha = 0.28f), BrandViolet.copy(alpha = 0.2f))
                ) else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
            )
            .border(
                width = if (selected) 1.dp else 0.dp,
                color = if (selected) BrandCyan.copy(alpha = 0.35f) else Color.Transparent,
                shape = RoundedCornerShape(16.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(18.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = if (selected) extra.brandCyan else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (trailingBadge != null) {
            Text(
                text = trailingBadge,
                color = BrandLiveRed,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(BrandLiveRed.copy(alpha = 0.18f))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            )
        }
    }
}

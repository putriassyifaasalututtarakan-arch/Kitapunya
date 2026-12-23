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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KlipKitaSampleData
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
import com.example.ui.util.formatCompactNumber
import com.example.ui.util.formatIdr

@Composable
fun ExploreScreen(
    videos: List<VideoPost>,
    products: List<ProductItem>,
    selectedCategory: String,
    selectedCeramahSub: String,
    onSelectCategory: (String) -> Unit,
    onSelectCeramahSub: (String) -> Unit,
    onVideoClick: (String) -> Unit,
    onProductClick: (ProductItem) -> Unit,
    onAddToCart: (ProductItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = KlipKitaThemeTokens.extra

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 158.dp),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 104.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Jelajahi KlipKita",
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    text = "Temukan video tren, ruang interaksi & flash sale live setiap hari",
                    style = MaterialTheme.typography.bodyMedium,
                    color = extra.mutedText,
                )
            }
        }

        // Category Filter Pills
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                KlipKitaSampleData.categories.forEach { cat ->
                    val selected = cat == selectedCategory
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
                                color = if (selected) Color.White.copy(alpha = 0.4f) else extra.glassBorder,
                                shape = RoundedCornerShape(50),
                            )
                            .clickable { onSelectCategory(cat) }
                            .padding(horizontal = 14.dp, vertical = 9.dp)
                            .testTag("explore_cat_$cat"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = cat,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        // Sub-Filter for Ruang Ceramah (6 Religions + Spiritual)
        if (selectedCategory == "Ruang Ceramah") {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    KlipKitaSampleData.ceramahSubCategories.forEach { sub ->
                        val selected = sub == selectedCeramahSub
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .background(if (selected) BrandBlue else extra.cardElevated)
                                .border(1.dp, extra.glassBorder, RoundedCornerShape(50))
                                .clickable { onSelectCeramahSub(sub) }
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = sub,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        // Featured Flash Sale Video Product Showcase Carousel
        if (products.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = null,
                            tint = BrandPink,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "Etalase Penawaran Video",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = "FLASH LIVE",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(DiscountBg)
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(products, key = { it.id }) { prod ->
                            ExploreProductCard(
                                product = prod,
                                onClick = { onProductClick(prod) },
                                onAddToCart = { onAddToCart(prod) },
                            )
                        }
                    }
                }
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Text(
                text = "Video Pilihan (${videos.size})",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        if (videos.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                GlassSurface(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("🔍", fontSize = 36.sp)
                        Spacer(Modifier.height(6.dp))
                        Text("Tidak ada video pada kategori ini", style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
        } else {
            items(videos, key = { it.id }) { v ->
                ExploreVideoGridCard(
                    video = v,
                    onClick = { onVideoClick(v.id) },
                )
            }
        }
    }
}

@Composable
private fun ExploreProductCard(
    product: ProductItem,
    onClick: () -> Unit,
    onAddToCart: () -> Unit,
) {
    val extra = KlipKitaThemeTokens.extra
    GlassSurface(
        modifier = Modifier
            .width(164.dp)
            .clickable(onClick = onClick)
            .testTag("explore_product_${product.id}"),
        shape = RoundedCornerShape(20.dp),
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(product.gradientColors)),
                contentAlignment = Alignment.Center,
            ) {
                Text(product.emoji, fontSize = 40.sp)
                Text(
                    text = "-${product.discountPercent}%",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(DiscountBg)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = product.name,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                minLines = 2,
            )
            Spacer(Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Icon(Icons.Filled.Star, contentDescription = null, tint = StarYellow, modifier = Modifier.size(12.dp))
                Text("${product.rating}", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text("• ${formatCompactNumber(product.soldCount)} terjual", fontSize = 10.sp, color = extra.mutedText, maxLines = 1)
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = formatIdr(product.priceIdr),
                        color = extra.brandCyan,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = formatIdr(product.originalPriceIdr),
                        color = extra.mutedText,
                        fontSize = 9.5.sp,
                        textDecoration = TextDecoration.LineThrough,
                    )
                }
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Brush.linearGradient(listOf(StarYellow, Color(0xFFF97316))))
                        .clickable(onClick = onAddToCart),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.AddShoppingCart,
                        contentDescription = "Tambah ke keranjang",
                        tint = Color(0xFF0F172A),
                        modifier = Modifier.size(17.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ExploreVideoGridCard(
    video: VideoPost,
    onClick: () -> Unit,
) {
    val extra = KlipKitaThemeTokens.extra
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("explore_video_${video.id}"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.75f)
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.linearGradient(video.gradientColors))
                .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(18.dp)),
        ) {
            Text(
                text = video.visualEmoji,
                fontSize = 52.sp,
                modifier = Modifier.align(Alignment.Center),
            )
            if (video.isLive) {
                LivePillBadge(
                    text = "LIVE",
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                )
            } else if (video.product != null) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.55f))
                        .padding(horizontal = 6.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(Icons.Filled.ShoppingBag, contentDescription = null, tint = StarYellow, modifier = Modifier.size(11.dp))
                    Text(
                        text = formatIdr(video.product.priceIdr),
                        color = BrandAqua,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.82f)))
                    )
                    .padding(horizontal = 8.dp, vertical = 8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(Icons.Filled.Favorite, contentDescription = null, tint = BrandPink, modifier = Modifier.size(12.dp))
                        Text(
                            text = formatCompactNumber(video.likes),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Text(
                        text = video.subCategory ?: video.category,
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.Black.copy(alpha = 0.45f))
                            .padding(horizontal = 5.dp, vertical = 2.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = video.caption,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = video.handle,
            style = MaterialTheme.typography.labelSmall,
            color = extra.mutedText,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

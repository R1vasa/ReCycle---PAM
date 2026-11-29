package com.example.recycle.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.recycle.core.data.model.EducationTip
import com.example.recycle.ui.theme.OutlineLight
import com.example.recycle.ui.theme.Primary700
import com.example.recycle.ui.theme.Primary800
import com.example.recycle.ui.theme.SurfaceGreen
import com.example.recycle.ui.theme.TextPrimary
import com.example.recycle.ui.theme.TextSecondary
import com.example.recycle.ui.theme.WarmCream
import com.example.recycle.ui.theme.WarningSurface
import com.example.recycle.ui.components.ErrorView

// Model data ringkasan untuk katalog dan pengajuan aktif
data class CatalogItemSummary(
    val id: String,
    val name: String,
    val category: String,
    val priceFormatted: String,
    val description: String,
    val imageUrl: String? = null
)

data class ActivePickupSummary(
    val id: String = "1",
    val wasteType: String = "Botol PET Bening",
    val weightAndPrice: String = "3,5 kg · ±Rp 15.750",
    val dateAndCode: String = "12 Nov 2026 · RC-261112-0041",
    val status: String = "Menunggu",
    val imageUrl: String? = "https://images.unsplash.com/photo-1528323273322-d81458248d40?w=400&q=80"
)

@Composable
fun HomeScreen(
    userName: String = "Rina",
    userGreeting: String = "Selamat siang,",
    userInitials: String = "RW",
    totalWeightFormatted: String = "3,6 kg",
    totalEstimatedIncome: String = "Rp 30.000",
    totalCompletedPickups: Int = 2,
    activePickup: ActivePickupSummary? = ActivePickupSummary(),
    educationTips: List<EducationTip>,
    catalogItems: List<CatalogItemSummary>,
    isOffline: Boolean = false,
    onRetry: () -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onAjukanJemputClick: () -> Unit = {},
    onPricesClick: () -> Unit = {},
    onLocationClick: () -> Unit = {},
    onEducationClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onActivePickupClick: (ActivePickupSummary) -> Unit = {},
    onSeeAllEducationClick: () -> Unit,
    onEducationItemClick: (EducationTip) -> Unit,
    onSeeAllCatalogClick: () -> Unit,
    onCatalogItemClick: (CatalogItemSummary) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF7F8F5)),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Header Pengguna & Notifikasi (Avatar Inisial, Sapaan, Lonceng)
        item {
            UserGreetingHeader(
                userName = userName,
                greeting = userGreeting,
                initials = userInitials,
                onNotificationClick = onNotificationClick
            )
        }

        if (isOffline) {
            item {
                ErrorView(
                    title = "Gagal memuat data",
                    message = "Data belum dapat dimuat. Periksa koneksi lalu coba lagi.",
                    onRetry = onRetry
                )
            }
        } else {
            // 2. Kartu Hijau: Total Setoran Selesai & Estimasi Pendapatan
            item {
                ImpactMetricCard(
                    totalCompletedPickups = totalCompletedPickups,
                    weightFormatted = totalWeightFormatted,
                    incomeFormatted = totalEstimatedIncome
                )
            }

            // 3. Banner CTA: "Sampah menumpuk di rumah? Ajukan Jemput"
            item {
                PickupCtaBanner(
                    onAjukanJemputClick = onAjukanJemputClick
                )
            }

            // 4. Baris 4 Shortcut Menu (Harga Sampah, Lokasi, Edukasi, Riwayat)
            item {
                ShortcutActionsRow(
                    onPricesClick = onPricesClick,
                    onLocationClick = onLocationClick,
                    onEducationClick = onEducationClick,
                    onHistoryClick = onHistoryClick
                )
            }

            // 5. Section: Pengajuan aktif
            if (activePickup != null) {
                item {
                    ActivePickupSection(
                        pickup = activePickup,
                        onHistoryClick = onHistoryClick,
                        onPickupClick = { onActivePickupClick(activePickup) }
                    )
                }
            }

            // 6. Section: Sorotan Edukasi (LazyRow Horizontal)
            item {
                EducationHighlightSection(
                    tips = educationTips,
                    onSeeAllClick = onSeeAllEducationClick,
                    onTipClick = onEducationItemClick
                )
            }

            // 7. Section: Harga Sampah Terkini (Grid 2 Kolom)
            catalogGridSection(
                items = catalogItems,
                onSeeAllClick = onSeeAllCatalogClick,
                onItemClick = onCatalogItemClick
            )
        }
    }
}

// =========================================================================
// SUB-KOMPONEN SESUAI PROTOTIPE FIGMA
// =========================================================================

@Composable
private fun UserGreetingHeader(
    userName: String,
    greeting: String,
    initials: String,
    onNotificationClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(Primary800, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
            }
            Column {
                Text(
                    text = greeting,
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                )
                Text(
                    text = userName,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                )
            }
        }

        Box(
            modifier = Modifier.size(42.dp),
            contentAlignment = Alignment.Center
        ) {
            IconButton(onClick = onNotificationClick) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = "Notifikasi",
                    tint = TextPrimary
                )
            }
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .align(Alignment.TopEnd)
                    .offset(x = (-8).dp, y = 8.dp)
                    .background(Color(0xFFE53935), CircleShape)
            )
        }
    }
}

@Composable
private fun ImpactMetricCard(
    totalCompletedPickups: Int,
    weightFormatted: String,
    incomeFormatted: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(16.dp),
        color = Primary800
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total setoran selesai",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color.White.copy(alpha = 0.9f)
                    )
                )
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.2f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(Color(0xFFA5D6A7), CircleShape)
                        )
                        Text(
                            text = "$totalCompletedPickups setoran",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = weightFormatted,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                    Text(
                        text = "sampah terselamatkan dari TPA",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(44.dp)
                        .background(Color.White.copy(alpha = 0.25f))
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 16.dp)
                ) {
                    Text(
                        text = incomeFormatted,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                    Text(
                        text = "estimasi pendapatan",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun PickupCtaBanner(
    onAjukanJemputClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(16.dp),
        color = WarmCream,
        border = BorderStroke(1.dp, Color(0xFFFFE082).copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Sampah menumpuk di rumah?",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                )
                Text(
                    text = "Foto sampahmu, petugas bank sampah terdekat akan menjemput.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextSecondary
                    )
                )
                Button(
                    onClick = onAjukanJemputClick,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Primary800),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocalShipping,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Ajukan Jemput",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }

            // Ilustrasi Tempat Sampah & Kamera
            Box(
                modifier = Modifier.size(76.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .background(Color(0xFFFFF0B8), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = null,
                        tint = Primary800,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .align(Alignment.BottomEnd)
                        .background(Color.White, CircleShape)
                        .padding(2.dp)
                        .background(Color(0xFFF1F8E9), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PhotoCamera,
                        contentDescription = null,
                        tint = Primary800,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ShortcutActionsRow(
    onPricesClick: () -> Unit,
    onLocationClick: () -> Unit,
    onEducationClick: () -> Unit,
    onHistoryClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        ShortcutActionItem(
            icon = Icons.Outlined.Sell,
            label = "Harga Sampah",
            onClick = onPricesClick
        )
        ShortcutActionItem(
            icon = Icons.Outlined.LocationOn,
            label = "Lokasi",
            onClick = onLocationClick
        )
        ShortcutActionItem(
            icon = Icons.Outlined.MenuBook,
            label = "Edukasi",
            onClick = onEducationClick
        )
        ShortcutActionItem(
            icon = Icons.Outlined.History,
            label = "Riwayat",
            onClick = onHistoryClick
        )
    }
}

@Composable
private fun ShortcutActionItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            border = BorderStroke(1.dp, OutlineLight),
            modifier = Modifier.size(56.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Primary800,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
        )
    }
}

@Composable
private fun ActivePickupSection(
    pickup: ActivePickupSummary,
    onHistoryClick: () -> Unit,
    onPickupClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SectionHeader(
            title = "Pengajuan aktif",
            actionText = "Riwayat",
            onActionClick = onHistoryClick
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onPickupClick),
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            border = BorderStroke(1.dp, OutlineLight)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceGreen),
                    contentAlignment = Alignment.Center
                ) {
                    if (!pickup.imageUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = pickup.imageUrl,
                            contentDescription = pickup.wasteType,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Eco,
                            contentDescription = null,
                            tint = Primary700,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = pickup.wasteType,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = pickup.weightAndPrice,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Medium,
                            color = Primary700
                        )
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "📅 ${pickup.dateAndCode}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextSecondary
                            )
                        )
                    }
                }

                // Chip Status Menunggu
                Surface(
                    shape = CircleShape,
                    color = WarningSurface
                ) {
                    Text(
                        text = "● ${pickup.status}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF8A5300)
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EducationHighlightSection(
    tips: List<EducationTip>,
    onSeeAllClick: () -> Unit,
    onTipClick: (EducationTip) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(modifier = Modifier.padding(horizontal = 20.dp)) {
            SectionHeader(
                title = "Sorotan Edukasi",
                actionText = "Lihat semua",
                onActionClick = onSeeAllClick
            )
        }

        if (tips.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(90.dp)
                    .background(Color(0xFFF6F8F5), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Memuat edukasi atau belum ada artikel...",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(tips, key = { it.id }) { tip ->
                    EducationHighlightCard(
                        tip = tip,
                        onClick = { onTipClick(tip) }
                    )
                }
            }
        }
    }
}

@Composable
private fun EducationHighlightCard(
    tip: EducationTip,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(230.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, OutlineLight)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(124.dp)
                    .background(SurfaceGreen),
                contentAlignment = Alignment.Center
            ) {
                if (!tip.imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = tip.imageUrl,
                        contentDescription = tip.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.Eco,
                        contentDescription = null,
                        tint = Primary700,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFFF1F3F4)
                ) {
                    Text(
                        text = tip.category,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF5F6368)
                        )
                    )
                }

                Text(
                    text = tip.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = Color(0xFF80868B),
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "${tip.getReadTimeMinutes()} menit baca",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color(0xFF80868B)
                        )
                    )
                }
            }
        }
    }
}

// =========================================================================
// BAGIAN A3: CatalogGridSection (Grid 2 Kolom)
// =========================================================================
fun LazyListScope.catalogGridSection(
    items: List<CatalogItemSummary>,
    onSeeAllClick: () -> Unit,
    onItemClick: (CatalogItemSummary) -> Unit
) {
    item {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SectionHeader(
                title = "Harga Sampah Terkini",
                actionText = "Lihat semua",
                onActionClick = onSeeAllClick
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = Color(0xFF80868B),
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Harga estimasi, dapat berbeda di tiap bank sampah.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color(0xFF5F6368)
                    )
                )
            }
        }
    }

    items(items.chunked(2)) { rowItems ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            rowItems.forEach { catalogItem ->
                CatalogGridCard(
                    item = catalogItem,
                    onClick = { onItemClick(catalogItem) },
                    modifier = Modifier.weight(1f)
                )
            }
            if (rowItems.size == 1) {
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun CatalogGridCard(
    item: CatalogItemSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, OutlineLight)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .background(SurfaceGreen),
                contentAlignment = Alignment.Center
            ) {
                if (!item.imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = item.imageUrl,
                        contentDescription = item.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.Eco,
                        contentDescription = null,
                        tint = Primary700,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Eco,
                        contentDescription = null,
                        tint = Primary700,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = item.category,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = Primary700
                        )
                    )
                }
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = item.priceFormatted,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Primary800
                        )
                    )
                    Text(
                        text = " /kg",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color(0xFF5F6368)
                        )
                    )
                }
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color(0xFF5F6368)
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionText: String,
    onActionClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onActionClick)
                .padding(vertical = 4.dp, horizontal = 2.dp)
        ) {
            Text(
                text = actionText,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = Primary700
                )
            )
            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = Primary700,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
